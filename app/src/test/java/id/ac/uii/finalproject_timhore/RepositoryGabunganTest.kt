package id.ac.uii.finalproject_timhore

import id.ac.uii.finalproject_timhore.data.ServerBermasalahException
import id.ac.uii.finalproject_timhore.data.ServerMenolakException
import id.ac.uii.finalproject_timhore.data.TbCareRepositoryRoom
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.data.lokal.BarisLokal
import id.ac.uii.finalproject_timhore.data.lokal.DosisEntity
import id.ac.uii.finalproject_timhore.data.lokal.LaporanEntity
import id.ac.uii.finalproject_timhore.data.lokal.NotifikasiEntity
import id.ac.uii.finalproject_timhore.data.lokal.PasienEntity
import id.ac.uii.finalproject_timhore.data.lokal.PesanEntity
import id.ac.uii.finalproject_timhore.data.lokal.SesiEntity
import id.ac.uii.finalproject_timhore.data.lokal.SumberLokal
import id.ac.uii.finalproject_timhore.data.remote.AkunDto
import id.ac.uii.finalproject_timhore.data.remote.DaftarBody
import id.ac.uii.finalproject_timhore.data.remote.DataServer
import id.ac.uii.finalproject_timhore.data.remote.DosisDto
import id.ac.uii.finalproject_timhore.data.remote.LaporanDto
import id.ac.uii.finalproject_timhore.data.remote.MasukBody
import id.ac.uii.finalproject_timhore.data.remote.NotifikasiDto
import id.ac.uii.finalproject_timhore.data.remote.PasienDto
import id.ac.uii.finalproject_timhore.data.remote.PesanDto
import id.ac.uii.finalproject_timhore.data.remote.SumberJauh
import id.ac.uii.finalproject_timhore.data.remote.SumberJauhRetrofit
import id.ac.uii.finalproject_timhore.data.remote.SupabaseApi
import id.ac.uii.finalproject_timhore.data.sinkron.PenjadwalSinkronPalsu
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Aturan offline-first repository diuji TANPA emulator, Room, atau internet (materi sesi 19):
 * sumber lokal diganti versi di memori, server diganti versi palsu yang sehat atau "mati".
 */
class RepositoryGabunganTest {

    private val hari = "2026-12-27"
    private val pasienAgus = PasienEntity(
        "p1", "Agus", "TB-1", 40, "L", "0812", "", "Puskesmas Melati", "2026-11-01", 180, "2RHZE/4RH",
        "07.00", 30, "", "Ibu Siti", perluDihubungi = false, tersinkron = true,
    )

    private fun repo(lokal: SumberLokalMemori, jauh: SumberJauh, waktu: Long = 100_000L) =
        TbCareRepositoryRoom(lokal, jauh, PenjadwalSinkronPalsu(), hariIni = { hari }, sekarang = { waktu })

    private suspend fun SumberLokalMemori.masukSebagaiPasien() =
        simpanSesi(SesiEntity(akunId = "a1", peran = UserRole.PASIEN.name, nama = "Agus", pasienId = "p1"))

    @Test
    fun jaringanSehat_dosisOfflineTerkirimLaluDataServerDipakai() = runTest {
        val lokal = SumberLokalMemori(pasien = listOf(pasienAgus))
        lokal.masukSebagaiPasien()
        val server = ServerSehat(pasien = listOf(PasienDto("p1", "Agus S.", "TB-1", 40, "L", "0812", "", "Puskesmas Melati", "2026-11-01", 180, "2RHZE/4RH", "07.00", 30, "", "Ibu Siti", false)))
        val repo = repo(lokal, server)

        repo.konfirmasiMinumObat("07.05")   // dicatat di HP, belum terkirim
        assertFalse(lokal.ambilTertunda().kosong)

        repo.sinkronkan()

        assertEquals(listOf("p1_$hari"), server.dosisDiterima.map { it.id })
        assertTrue("semua tertunda sudah terkirim", lokal.ambilTertunda().kosong)
        assertEquals("Agus S.", lokal.ambilPasien("p1")?.nama) // versi server menang setelah terkirim
    }

    @Test
    fun jaringanMati_dataLokalTetapAdaDanMasihTertunda() = runTest {
        val lokal = SumberLokalMemori(pasien = listOf(pasienAgus))
        lokal.masukSebagaiPasien()
        val repo = repo(lokal, ServerMati())

        repo.konfirmasiMinumObat("07.05")
        val gagal = runCatching { repo.sinkronkan() }.exceptionOrNull()

        assertTrue(gagal is IOException)
        assertNotNull("dosis tetap tersimpan di HP", lokal.ambilDosis("p1", hari))
        assertEquals(1, lokal.ambilTertunda().dosis.size) // dikirim lagi pada percobaan berikutnya
    }

    @Test
    fun fotoBlister_dipertahankanSaatDataDigantiServer() = runTest {
        val dosisBerfoto = DosisEntity("p1_$hari", "p1", hari, "07.05", true, "/data/foto.jpg", tersinkron = true)
        val lokal = SumberLokalMemori(pasien = listOf(pasienAgus), dosis = listOf(dosisBerfoto))
        val server = ServerSehat(dosis = listOf(DosisDto("p1_$hari", "p1", hari, "07.05", true)))

        repo(lokal, server).sinkronkan()

        assertEquals("/data/foto.jpg", lokal.ambilDosis("p1", hari)?.fotoLokal)
    }

    @Test
    fun server5xx_menjadiServerBermasalah_4xxMenjadiServerMenolak() = runTest {
        val gagal500 = runCatching { SumberJauhRetrofit(ApiGagal(500)).ambilSemua() }.exceptionOrNull()
        val gagal403 = runCatching { SumberJauhRetrofit(ApiGagal(403)).ambilSemua() }.exceptionOrNull()

        assertTrue("5xx boleh diulang (IOException)", gagal500 is ServerBermasalahException && gagal500 is IOException)
        assertEquals(403, (gagal403 as ServerMenolakException).kode)
    }
}

// ---------- Sumber palsu ----------

/** Server yang selalu menjawab. Mencatat apa saja yang dikirim aplikasi. */
private class ServerSehat(
    val pasien: List<PasienDto> = emptyList(),
    val dosis: List<DosisDto> = emptyList(),
) : SumberJauh {
    val dosisDiterima = mutableListOf<DosisDto>()
    override suspend fun masuk(body: MasukBody): AkunDto? = null
    override suspend fun daftarPasien(body: DaftarBody) = false
    override suspend fun ambilSemua() = DataServer(pasien, dosis + dosisDiterima, emptyList(), emptyList(), emptyList())
    override suspend fun kirimPasien(pasien: List<PasienDto>) {}
    override suspend fun kirimDosis(dosis: List<DosisDto>) { dosisDiterima += dosis }
    override suspend fun kirimLaporan(laporan: List<LaporanDto>) {}
    override suspend fun kirimPesan(pesan: List<PesanDto>) {}
    override suspend fun kirimNotifikasi(notifikasi: List<NotifikasiDto>) {}
}

/** "Jaringan mati": setiap permintaan gagal, hasilnya sama di setiap percobaan. */
private class ServerMati : SumberJauh {
    private fun mati(): Nothing = throw IOException("Simulasi jaringan mati")
    override suspend fun masuk(body: MasukBody): AkunDto? = mati()
    override suspend fun daftarPasien(body: DaftarBody): Boolean = mati()
    override suspend fun ambilSemua(): DataServer = mati()
    override suspend fun kirimPasien(pasien: List<PasienDto>) = mati()
    override suspend fun kirimDosis(dosis: List<DosisDto>) = mati()
    override suspend fun kirimLaporan(laporan: List<LaporanDto>) = mati()
    override suspend fun kirimPesan(pesan: List<PesanDto>) = mati()
    override suspend fun kirimNotifikasi(notifikasi: List<NotifikasiDto>) = mati()
}

/** API Retrofit palsu yang selalu membalas kode HTTP [kode]. */
private class ApiGagal(private val kode: Int) : SupabaseApi {
    private fun gagal(): Nothing = throw HttpException(Response.error<Any>(kode, "{}".toResponseBody()))
    override suspend fun ambilPasien(): List<PasienDto> = gagal()
    override suspend fun ambilDosis(): List<DosisDto> = gagal()
    override suspend fun ambilLaporan(): List<LaporanDto> = gagal()
    override suspend fun ambilPesan(): List<PesanDto> = gagal()
    override suspend fun ambilNotifikasi(): List<NotifikasiDto> = gagal()
    override suspend fun simpanPasien(pasien: List<PasienDto>) = gagal()
    override suspend fun simpanDosis(dosis: List<DosisDto>) = gagal()
    override suspend fun simpanLaporan(laporan: List<LaporanDto>) = gagal()
    override suspend fun simpanPesan(pesan: List<PesanDto>) = gagal()
    override suspend fun simpanNotifikasi(notifikasi: List<NotifikasiDto>) = gagal()
    override suspend fun masuk(body: MasukBody): List<AkunDto> = gagal()
    override suspend fun daftarPasien(body: DaftarBody): List<AkunDto> = gagal()
}

/** Sumber lokal di memori, meniru perilaku SumberLokalRoom (upsert berdasarkan id). */
private class SumberLokalMemori(
    pasien: List<PasienEntity> = emptyList(),
    dosis: List<DosisEntity> = emptyList(),
) : SumberLokal {
    private val sesi = MutableStateFlow<SesiEntity?>(null)
    private val tPasien = MutableStateFlow(pasien)
    private val tDosis = MutableStateFlow(dosis)
    private val tLaporan = MutableStateFlow(emptyList<LaporanEntity>())
    private val tPesan = MutableStateFlow(emptyList<PesanEntity>())
    private val tNotifikasi = MutableStateFlow(emptyList<NotifikasiEntity>())

    private fun <T> MutableStateFlow<List<T>>.upsert(baru: List<T>, id: (T) -> String) =
        update { lama -> lama.filter { l -> baru.none { id(it) == id(l) } } + baru }

    override suspend fun ambilSesi() = sesi.value
    override suspend fun simpanSesi(sesi: SesiEntity) { this.sesi.value = sesi }
    override suspend fun hapusSesi() { sesi.value = null }

    override fun pantauSemuaPasien() = tPasien
    override fun pantauPasien(id: String): Flow<PasienEntity?> = tPasien.map { d -> d.find { it.id == id } }
    override suspend fun ambilPasien(id: String) = tPasien.value.find { it.id == id }
    override suspend fun simpanPasien(pasien: List<PasienEntity>) = tPasien.upsert(pasien) { it.id }

    override fun pantauSemuaDosis() = tDosis
    override fun pantauDosisMilik(pasienId: String) = tDosis.map { d -> d.filter { it.pasienId == pasienId } }
    override fun pantauDosisHari(pasienId: String, tanggal: String) =
        tDosis.map { d -> d.find { it.pasienId == pasienId && it.tanggal == tanggal } }
    override suspend fun ambilDosis(pasienId: String, tanggal: String) = pantauDosisHari(pasienId, tanggal).first()
    override suspend fun simpanDosis(dosis: List<DosisEntity>) = tDosis.upsert(dosis) { it.id }

    override fun pantauSemuaLaporan() = tLaporan
    override fun pantauLaporanMilik(pasienId: String) = tLaporan.map { d -> d.filter { it.pasienId == pasienId } }
    override suspend fun simpanLaporan(laporan: List<LaporanEntity>) = tLaporan.upsert(laporan) { it.id }
    override fun pantauPesanMilik(pasienId: String) = tPesan.map { d -> d.filter { it.pasienId == pasienId } }
    override suspend fun simpanPesan(pesan: List<PesanEntity>) = tPesan.upsert(pesan) { it.id }
    override fun pantauNotifikasiUntuk(peran: String) = tNotifikasi.map { d -> d.filter { it.untukPeran == peran } }
    override suspend fun notifikasiBelumDibaca(peran: String) = tNotifikasi.value.filter { it.untukPeran == peran && !it.dibaca }
    override suspend fun simpanNotifikasi(notifikasi: List<NotifikasiEntity>) = tNotifikasi.upsert(notifikasi) { it.id }

    override suspend fun ambilTertunda() = BarisLokal(
        tPasien.value.filter { !it.tersinkron }, tDosis.value.filter { !it.tersinkron },
        tLaporan.value.filter { !it.tersinkron }, tPesan.value.filter { !it.tersinkron },
        tNotifikasi.value.filter { !it.tersinkron },
    )

    override suspend fun tandaiTersinkron(terkirim: BarisLokal) {
        tPasien.update { d -> d.map { if (terkirim.pasien.any { t -> t.id == it.id }) it.copy(tersinkron = true) else it } }
        tDosis.update { d -> d.map { if (terkirim.dosis.any { t -> t.id == it.id }) it.copy(tersinkron = true) else it } }
        tLaporan.update { d -> d.map { if (terkirim.laporan.any { t -> t.id == it.id }) it.copy(tersinkron = true) else it } }
        tPesan.update { d -> d.map { if (terkirim.pesan.any { t -> t.id == it.id }) it.copy(tersinkron = true) else it } }
        tNotifikasi.update { d -> d.map { if (terkirim.notifikasi.any { t -> t.id == it.id }) it.copy(tersinkron = true) else it } }
    }

    override suspend fun gantiDenganDataServer(dariServer: BarisLokal) {
        val foto = tDosis.value.filter { it.fotoLokal != null }.associate { it.id to it.fotoLokal }
        tPasien.update { d -> d.filter { !it.tersinkron } }; tPasien.upsert(dariServer.pasien) { it.id }
        tDosis.update { d -> d.filter { !it.tersinkron } }
        tDosis.upsert(dariServer.dosis.map { it.copy(fotoLokal = it.fotoLokal ?: foto[it.id]) }) { it.id }
        tLaporan.update { d -> d.filter { !it.tersinkron } }; tLaporan.upsert(dariServer.laporan) { it.id }
        tPesan.update { d -> d.filter { !it.tersinkron } }; tPesan.upsert(dariServer.pesan) { it.id }
        tNotifikasi.update { d -> d.filter { !it.tersinkron } }; tNotifikasi.upsert(dariServer.notifikasi) { it.id }
    }

    override suspend fun <T> transaksi(blok: suspend () -> T): T = blok()
}
