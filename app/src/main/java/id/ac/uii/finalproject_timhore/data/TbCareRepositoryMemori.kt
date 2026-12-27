package id.ac.uii.finalproject_timhore.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.IOException

/**
 * Implementasi repository di memori (materi sesi 12 & 19: "fake" untuk test dan preview).
 * Setiap tabel disimpan dalam MutableStateFlow berisi daftar yang tidak bisa diubah.
 * Menulis = update { daftar lama -> daftar baru }, sehingga semua Flow pantau...() ikut
 * memancarkan nilai baru, persis seperti Flow dari Room.
 *
 * [simulasiGagal] = true membuat sinkronkan(), kirimTertunda(), dan masuk() gagal seperti
 * saat jaringan mati, untuk menguji keadaan gagal + tombol Coba lagi.
 */
class TbCareRepositoryMemori(
    sesiAwal: Sesi? = SESI_PASIEN_DEMO,
    private val hariIni: () -> String = ::tanggalHariIni,
    private val sekarang: () -> Long = System::currentTimeMillis,
) : TbCareRepository {

    var simulasiGagal = false

    private data class AkunMemori(val peran: UserRole, val identitas: String, val sandi: String, val sesi: Sesi)

    private val sesi = MutableStateFlow(sesiAwal)
    private val profil = MutableStateFlow(DataAwal.profilPasien(hariIni()))
    private val dosis = MutableStateFlow(DataAwal.dosisAwal(hariIni()))
    private val laporan = MutableStateFlow(DataAwal.laporanGejala(sekarang()))
    private val pesan = MutableStateFlow(DataAwal.pesan(sekarang()))
    private val notifikasi = MutableStateFlow(DataAwal.notifikasi(sekarang()))
    /** id dosis -> lokasi foto blister. */
    private val foto = MutableStateFlow(emptyMap<String, String>())
    private val akun = MutableStateFlow(
        listOf(
            AkunMemori(UserRole.PASIEN, DataAwal.HP_PASIEN_DEMO, DataAwal.SANDI_DEMO, SESI_PASIEN_DEMO),
            AkunMemori(UserRole.PMO, DataAwal.HP_PMO_DEMO, DataAwal.SANDI_DEMO, SESI_PMO_DEMO),
            AkunMemori(UserRole.PETUGAS, DataAwal.EMAIL_PETUGAS_DEMO, DataAwal.SANDI_DEMO, SESI_PETUGAS_DEMO),
        )
    )

    private fun periksaJaringan() {
        if (simulasiGagal) throw IOException("Simulasi jaringan mati")
    }

    // ----- Sesi & akun -----
    override suspend fun masuk(peran: UserRole, identitas: String, kataSandi: String): Boolean {
        periksaJaringan()
        val id = AturanTbCare.normalkanIdentitas(peran, identitas)
        val cocok = akun.value.find { it.peran == peran && it.identitas == id && it.sandi == kataSandi } ?: return false
        sesi.value = cocok.sesi
        return true
    }

    override suspend fun daftarPasien(nama: String, nomorHp: String, idTb: String, kataSandi: String): Boolean {
        periksaJaringan()
        val hp = AturanTbCare.normalkanIdentitas(UserRole.PASIEN, nomorHp)
        if (akun.value.any { it.peran == UserRole.PASIEN && it.identitas == hp }) return false
        val baru = ProfilPasien(
            id = idBaru("p"), name = nama.trim(), tbId = idTb.trim(), age = 0, gender = "", phone = nomorHp,
            address = "", puskesmas = "Puskesmas Melati", tanggalMulai = hariIni(), regimen = "4 KDT (RHZE)",
            doseTime = "07.00", pillStockDays = 28, lastSymptom = "Tidak ada keluhan", pmoName = "-",
        )
        profil.update { it + baru }
        akun.update { it + AkunMemori(UserRole.PASIEN, hp, kataSandi, Sesi(idBaru("a"), UserRole.PASIEN, baru.name, baru.id)) }
        return true
    }

    override suspend fun keluar() {
        sesi.value = null
    }

    override suspend fun sesiAktif(): Sesi? = sesi.value

    override suspend fun sinkronkan() = periksaJaringan()

    override suspend fun kirimTertunda() = periksaJaringan()

    // ----- Pasien -----
    override fun pantauSemuaPasien(): Flow<List<Patient>> =
        combine(profil, dosis) { p, d -> p.map { Kepatuhan.buatPatient(it, d, hariIni()) } }

    override fun pantauPasien(id: String): Flow<Patient?> =
        combine(profil, dosis) { p, d -> p.find { it.id == id }?.let { Kepatuhan.buatPatient(it, d, hariIni()) } }

    override suspend fun ubahTandaPerluDihubungi(id: String) {
        profil.update { daftar -> daftar.map { if (it.id == id) it.copy(needsContact = !it.needsContact) else it } }
    }

    // ----- Minum obat -----
    override fun pantauDosisHariIni(pasienId: String): Flow<DosisHariIni?> =
        combine(dosis, foto) { d, f ->
            d.find { it.pasienId == pasienId && it.tanggal == hariIni() }?.let { DosisHariIni(it.jam, f[it.id]) }
        }

    override suspend fun konfirmasiMinumObat(jam: String) {
        val id = idPasienAktif()
        val p = profil.value.find { it.id == id } ?: return
        if (dosis.value.any { it.pasienId == id && it.tanggal == hariIni() }) return
        dosis.update { it + CatatanDosis("${id}_${hariIni()}", id, hariIni(), jam) }
        profil.update { daftar ->
            daftar.map { if (it.id == id) it.copy(pillStockDays = (it.pillStockDays - 1).coerceAtLeast(0)) else it }
        }
        notifikasi.update { listOf(AturanTbCare.notifikasiSudahMinum(p, jam, sekarang())) + it }
    }

    override suspend fun simpanFotoBlister(jam: String, lokasiFoto: String) {
        konfirmasiMinumObat(jam)
        val idDosis = "${idPasienAktif()}_${hariIni()}"
        dosis.update { daftar -> daftar.map { if (it.id == idDosis) it.copy(adaFoto = true) else it } }
        foto.update { it + (idDosis to lokasiFoto) }
    }

    override fun pantauTrackerMingguan(pasienId: String): Flow<List<DayDose>> =
        dosis.map { d -> Kepatuhan.trackerMingguan(d.filter { it.pasienId == pasienId }, hariIni()) }

    override fun pantauRiwayatBulanan(pasienId: String): Flow<List<DoseStatus>> =
        dosis.map { d -> Kepatuhan.riwayatBulanan(d.filter { it.pasienId == pasienId }, hariIni()) }

    // ----- Gejala -----
    override fun ambilOpsiGejala(): List<SymptomOption> = DataAwal.opsiGejala

    override fun pantauSemuaLaporanGejala(): Flow<List<SymptomReport>> =
        laporan.map { daftar -> daftar.sortedByDescending { it.dibuat } }

    override fun pantauLaporanGejala(pasienId: String): Flow<List<SymptomReport>> =
        laporan.map { daftar -> daftar.filter { it.patientId == pasienId }.sortedByDescending { it.dibuat } }

    override suspend fun kirimLaporanGejala(pasienId: String, idGejala: Set<String>, catatan: String) {
        val baru = AturanTbCare.buatLaporan(pasienId, idGejala, catatan, sekarang()) ?: return
        laporan.update { it + baru }
        val p = profil.value.find { it.id == pasienId } ?: return
        profil.update { daftar ->
            daftar.map { if (it.id == pasienId) it.copy(lastSymptom = baru.symptoms.joinToString(" & ")) else it }
        }
        notifikasi.update { AturanTbCare.notifikasiGejala(p, baru) + it }
    }

    // ----- Pesan -----
    override fun pantauPesan(pasienId: String): Flow<List<ChatMessage>> =
        pesan.map { daftar -> daftar.filter { it.patientId == pasienId }.sortedBy { it.dibuat } }

    override suspend fun kirimPesan(pasienId: String, teks: String, pengirim: UserRole) {
        val p = profil.value.find { it.id == pasienId }
        val nama = when (pengirim) {
            UserRole.PASIEN -> p?.name.orEmpty()
            UserRole.PMO -> p?.pmoName ?: DataAwal.NAMA_PMO
            UserRole.PETUGAS -> DataAwal.NAMA_PETUGAS
        }
        val baru = ChatMessage(idBaru("m"), pasienId, nama, pengirim, teks, sekarang())
        pesan.update { it + baru }
        notifikasi.update { AturanTbCare.notifikasiPesan(baru) + it }
    }

    override fun ambilTemplatePesan(): List<String> = DataAwal.templatePesan

    override fun ambilKontak(): List<Contact> = DataAwal.kontak

    // ----- Notifikasi & edukasi -----
    override fun pantauNotifikasi(peran: UserRole, pasienId: String): Flow<List<AppNotification>> =
        notifikasi.map { daftar ->
            daftar.filter { AturanTbCare.terlihatOleh(it, peran, pasienId) }.sortedByDescending { it.dibuat }
        }

    override suspend fun tandaiSemuaDibaca(peran: UserRole) {
        val pasienId = idPasienAktif()
        notifikasi.update { daftar ->
            daftar.map { if (AturanTbCare.terlihatOleh(it, peran, pasienId)) it.copy(isRead = true) else it }
        }
    }

    override fun ambilTopikEdukasi(): List<TopikEdukasi> = DataAwal.topikEdukasi

    companion object {
        val SESI_PASIEN_DEMO = Sesi("a-p1", UserRole.PASIEN, "Agus Santoso", "p1")
        val SESI_PMO_DEMO = Sesi("a-pmo1", UserRole.PMO, DataAwal.NAMA_PMO, "p1")
        val SESI_PETUGAS_DEMO = Sesi("a-ptg1", UserRole.PETUGAS, DataAwal.NAMA_PETUGAS, null)
    }
}
