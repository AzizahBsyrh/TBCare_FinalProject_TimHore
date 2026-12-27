package id.ac.uii.finalproject_timhore.data

import id.ac.uii.finalproject_timhore.data.lokal.BarisLokal
import id.ac.uii.finalproject_timhore.data.lokal.DosisEntity
import id.ac.uii.finalproject_timhore.data.lokal.SesiEntity
import id.ac.uii.finalproject_timhore.data.lokal.SumberLokal
import id.ac.uii.finalproject_timhore.data.lokal.keDomain
import id.ac.uii.finalproject_timhore.data.lokal.keEntitas
import id.ac.uii.finalproject_timhore.data.remote.DaftarBody
import id.ac.uii.finalproject_timhore.data.remote.MasukBody
import id.ac.uii.finalproject_timhore.data.remote.SumberJauh
import id.ac.uii.finalproject_timhore.data.remote.keDto
import id.ac.uii.finalproject_timhore.data.remote.keEntitas
import id.ac.uii.finalproject_timhore.data.sinkron.PenjadwalSinkron
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Repository sungguhan: berisi ATURAN (policy), sedangkan cara menyimpan & mengambil data (mechanism)
 * ada di dua sumber yang diterima dari luar (materi sesi 19):
 *  - [SumberLokal] = Room di HP (SumberLokalRoom), satu-satunya sumber data layar;
 *  - [SumberJauh]  = server Supabase lewat Retrofit (SumberJauhRetrofit), dipakai bersama PMO & petugas.
 * Kelas ini tidak mengimpor Room, Retrofit, atau android.*, jadi aturannya bisa diuji di JVM dengan
 * sumber palsu (lihat RepositoryGabunganTest).
 *
 * Alur offline-first (materi sesi 19–21):
 *  - Semua BACAAN adalah Flow dari sumber lokal. Layar tetap berisi walau jaringan mati, dan otomatis
 *    diperbarui setiap kali tabel berubah.
 *  - Setiap TULISAN disimpan dulu ke lokal dengan tersinkron = false, lalu PenjadwalSinkron
 *    (WorkManager) diminta mengirimnya begitu ada internet, walaupun aplikasi sudah ditutup.
 *  - sinkronkan() mengirim yang tertunda lalu mengganti data lokal dengan data terbaru server,
 *    sehingga PMO & petugas di HP lain melihat data pasien yang sama.
 *
 * Aturan konflik: baris yang belum terkirim (tersinkron = false) tidak pernah ditimpa data server;
 * setelah terkirim, versi server yang dipakai ("server menang"). Foto blister hanya ada di HP ini,
 * jadi lokasinya dipertahankan saat data diganti.
 */
class TbCareRepositoryRoom(
    private val lokal: SumberLokal,
    private val jauh: SumberJauh,
    private val penjadwalSinkron: PenjadwalSinkron,
    private val hariIni: () -> String = ::tanggalHariIni,
    private val sekarang: () -> Long = System::currentTimeMillis,
) : TbCareRepository {

    /** Mencegah dua sinkronisasi berjalan bersamaan (mis. layar dan SinkronWorker). */
    private val kunciSinkron = Mutex()
    private var terakhirSinkron = 0L

    // ----- Sesi & akun -----
    override suspend fun masuk(peran: UserRole, identitas: String, kataSandi: String): Boolean {
        val akun = jauh.masuk(MasukBody(peran.name, AturanTbCare.normalkanIdentitas(peran, identitas), kataSandi))
            ?: return false
        lokal.simpanSesi(SesiEntity(akunId = akun.id, peran = akun.peran, nama = akun.nama, pasienId = akun.pasienId))
        terakhirSinkron = 0L
        penjadwalSinkron.jadwalkanBerkala()
        return true
    }

    override suspend fun daftarPasien(nama: String, nomorHp: String, idTb: String, kataSandi: String): Boolean =
        jauh.daftarPasien(DaftarBody(nama.trim(), nomorHp, idTb.trim(), kataSandi, hariIni()))

    override suspend fun keluar() {
        lokal.hapusSesi()
        penjadwalSinkron.hentikanBerkala()
    }

    override suspend fun sesiAktif(): Sesi? = lokal.ambilSesi()?.keDomain()

    // ----- Sinkronisasi -----
    override suspend fun sinkronkan() = kunciSinkron.withLock {
        // Beberapa layar memuat ulang hampir bersamaan; cukup satu kali dalam 3 detik.
        if (sekarang() - terakhirSinkron < JEDA_SINKRON) return@withLock
        kirimTertundaTanpaKunci()
        val server = jauh.ambilSemua()
        // Baris yang dibuat SETELAH pengiriman di atas (mis. pasien mengetuk konfirmasi saat sinkron)
        // belum ada di server: jangan ditimpa versi server.
        val tertunda = lokal.ambilTertunda()
        fun <T> List<T>.kecuali(id: Set<String>, kunci: (T) -> String) = filter { kunci(it) !in id }
        lokal.gantiDenganDataServer(
            BarisLokal(
                pasien = server.pasien.map { it.keEntitas() }.kecuali(tertunda.pasien.map { it.id }.toSet()) { it.id },
                dosis = server.dosis.map { it.keEntitas(fotoLokal = null) }.kecuali(tertunda.dosis.map { it.id }.toSet()) { it.id },
                laporan = server.laporan.map { it.keEntitas() }.kecuali(tertunda.laporan.map { it.id }.toSet()) { it.id },
                pesan = server.pesan.map { it.keEntitas() }.kecuali(tertunda.pesan.map { it.id }.toSet()) { it.id },
                notifikasi = server.notifikasi.map { it.keEntitas() }.kecuali(tertunda.notifikasi.map { it.id }.toSet()) { it.id },
            )
        )
        terakhirSinkron = sekarang()
    }

    override suspend fun kirimTertunda() = kunciSinkron.withLock { kirimTertundaTanpaKunci() }

    /**
     * Mengirim semua baris yang belum tersinkron, tabel demi tabel. Tabel yang sudah diterima server
     * langsung ditandai, jadi bila jaringan putus di tengah jalan, sisanya dikirim pada percobaan berikutnya.
     * Melempar IOException bila server tak terjangkau.
     */
    private suspend fun kirimTertundaTanpaKunci() {
        val t = lokal.ambilTertunda()
        if (t.kosong) return
        if (t.pasien.isNotEmpty()) {
            jauh.kirimPasien(t.pasien.map { it.keDto() }); lokal.tandaiTersinkron(BarisLokal(pasien = t.pasien))
        }
        if (t.dosis.isNotEmpty()) {
            jauh.kirimDosis(t.dosis.map { it.keDto() }); lokal.tandaiTersinkron(BarisLokal(dosis = t.dosis))
        }
        if (t.laporan.isNotEmpty()) {
            jauh.kirimLaporan(t.laporan.map { it.keDto() }); lokal.tandaiTersinkron(BarisLokal(laporan = t.laporan))
        }
        if (t.pesan.isNotEmpty()) {
            jauh.kirimPesan(t.pesan.map { it.keDto() }); lokal.tandaiTersinkron(BarisLokal(pesan = t.pesan))
        }
        if (t.notifikasi.isNotEmpty()) {
            jauh.kirimNotifikasi(t.notifikasi.map { it.keDto() }); lokal.tandaiTersinkron(BarisLokal(notifikasi = t.notifikasi))
        }
    }

    // ----- Pasien -----
    override fun pantauSemuaPasien(): Flow<List<Patient>> =
        combine(lokal.pantauSemuaPasien(), lokal.pantauSemuaDosis()) { pasien, dosis ->
            val catatan = dosis.map { it.keDomain() }
            pasien.map { Kepatuhan.buatPatient(it.keDomain(), catatan, hariIni()) }
        }.flowOn(Dispatchers.Default) // menghitung kepatuhan semua pasien di luar main thread

    override fun pantauPasien(id: String): Flow<Patient?> =
        combine(lokal.pantauPasien(id), lokal.pantauDosisMilik(id)) { pasien, dosis ->
            pasien?.let { Kepatuhan.buatPatient(it.keDomain(), dosis.map { d -> d.keDomain() }, hariIni()) }
        }.flowOn(Dispatchers.Default)

    override suspend fun ubahTandaPerluDihubungi(id: String) {
        val p = lokal.ambilPasien(id) ?: return
        lokal.simpanPasien(listOf(p.copy(perluDihubungi = !p.perluDihubungi, tersinkron = false)))
        penjadwalSinkron.kirimTertunda()
    }

    // ----- Minum obat -----
    override fun pantauDosisHariIni(pasienId: String): Flow<DosisHariIni?> =
        lokal.pantauDosisHari(pasienId, hariIni()).map { it?.let { d -> DosisHariIni(d.jam, d.fotoLokal) } }

    override suspend fun konfirmasiMinumObat(jam: String) {
        catatDosis(jam, lokasiFoto = null)
        penjadwalSinkron.kirimTertunda()
    }

    private suspend fun catatDosis(jam: String, lokasiFoto: String?) {
        val pasienId = idPasienAktif()
        val pasien = lokal.ambilPasien(pasienId) ?: return
        lokal.transaksi {
            val ada = lokal.ambilDosis(pasienId, hariIni())
            if (ada == null) {
                lokal.simpanDosis(
                    listOf(
                        DosisEntity(
                            id = "${pasienId}_${hariIni()}", pasienId = pasienId, tanggal = hariIni(), jam = jam,
                            adaFoto = lokasiFoto != null, fotoLokal = lokasiFoto, tersinkron = false,
                        )
                    )
                )
                lokal.simpanPasien(listOf(pasien.copy(stokObat = (pasien.stokObat - 1).coerceAtLeast(0), tersinkron = false)))
                lokal.simpanNotifikasi(
                    listOf(AturanTbCare.notifikasiSudahMinum(pasien.keDomain(), jam, sekarang()).keEntitas(tersinkron = false))
                )
            } else if (lokasiFoto != null) {
                lokal.simpanDosis(listOf(ada.copy(adaFoto = true, fotoLokal = lokasiFoto, tersinkron = false)))
            }
        }
    }

    override suspend fun simpanFotoBlister(jam: String, lokasiFoto: String) {
        catatDosis(jam, lokasiFoto)
        penjadwalSinkron.kirimTertunda()
    }

    override fun pantauTrackerMingguan(pasienId: String): Flow<List<DayDose>> =
        lokal.pantauDosisMilik(pasienId).map { dosis -> Kepatuhan.trackerMingguan(dosis.map { it.keDomain() }, hariIni()) }

    override fun pantauRiwayatBulanan(pasienId: String): Flow<List<DoseStatus>> =
        lokal.pantauDosisMilik(pasienId).map { dosis -> Kepatuhan.riwayatBulanan(dosis.map { it.keDomain() }, hariIni()) }

    // ----- Gejala -----
    override fun ambilOpsiGejala(): List<SymptomOption> = DataAwal.opsiGejala

    override fun pantauSemuaLaporanGejala(): Flow<List<SymptomReport>> =
        lokal.pantauSemuaLaporan().map { daftar -> daftar.map { it.keDomain() } }

    override fun pantauLaporanGejala(pasienId: String): Flow<List<SymptomReport>> =
        lokal.pantauLaporanMilik(pasienId).map { daftar -> daftar.map { it.keDomain() } }

    override suspend fun kirimLaporanGejala(pasienId: String, idGejala: Set<String>, catatan: String) {
        val laporan = AturanTbCare.buatLaporan(pasienId, idGejala, catatan, sekarang()) ?: return
        val pasien = lokal.ambilPasien(pasienId)
        lokal.transaksi {
            lokal.simpanLaporan(listOf(laporan.keEntitas(tersinkron = false)))
            if (pasien != null) {
                lokal.simpanPasien(listOf(pasien.copy(keluhanTerakhir = laporan.symptoms.joinToString(" & "), tersinkron = false)))
                lokal.simpanNotifikasi(AturanTbCare.notifikasiGejala(pasien.keDomain(), laporan).map { it.keEntitas(false) })
            }
        }
        penjadwalSinkron.kirimTertunda()
    }

    // ----- Pesan -----
    override fun pantauPesan(pasienId: String): Flow<List<ChatMessage>> =
        lokal.pantauPesanMilik(pasienId).map { daftar -> daftar.map { it.keDomain() } }

    override suspend fun kirimPesan(pasienId: String, teks: String, pengirim: UserRole) {
        val nama = sesiAktif()?.takeIf { it.peran == pengirim }?.nama
            ?: lokal.ambilPasien(pasienId)?.let { if (pengirim == UserRole.PMO) it.namaPmo else it.nama }
            ?: DataAwal.NAMA_PETUGAS
        val pesan = ChatMessage(idBaru("m"), pasienId, nama, pengirim, teks, sekarang())
        lokal.transaksi {
            lokal.simpanPesan(listOf(pesan.keEntitas(tersinkron = false)))
            lokal.simpanNotifikasi(AturanTbCare.notifikasiPesan(pesan).map { it.keEntitas(false) })
        }
        penjadwalSinkron.kirimTertunda()
    }

    override fun ambilTemplatePesan(): List<String> = DataAwal.templatePesan

    override fun ambilKontak(): List<Contact> = DataAwal.kontak

    // ----- Notifikasi & edukasi -----
    override fun pantauNotifikasi(peran: UserRole, pasienId: String): Flow<List<AppNotification>> =
        lokal.pantauNotifikasiUntuk(peran.name).map { daftar ->
            daftar.map { it.keDomain() }.filter { AturanTbCare.terlihatOleh(it, peran, pasienId) }
        }

    override suspend fun tandaiSemuaDibaca(peran: UserRole) {
        val pasienId = idPasienAktif()
        val belumDibaca = lokal.notifikasiBelumDibaca(peran.name)
            .filter { AturanTbCare.terlihatOleh(it.keDomain(), peran, pasienId) }
        if (belumDibaca.isEmpty()) return
        lokal.simpanNotifikasi(belumDibaca.map { it.copy(dibaca = true, tersinkron = false) })
        penjadwalSinkron.kirimTertunda()
    }

    override fun ambilTopikEdukasi(): List<TopikEdukasi> = DataAwal.topikEdukasi

    private companion object {
        const val JEDA_SINKRON = 3_000L
    }
}
