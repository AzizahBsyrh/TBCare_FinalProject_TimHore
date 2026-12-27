package id.ac.uii.finalproject_timhore

import id.ac.uii.finalproject_timhore.data.remote.MasukBody
import id.ac.uii.finalproject_timhore.data.remote.PesanDto
import id.ac.uii.finalproject_timhore.data.remote.SupabaseApi
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test

/**
 * Uji integrasi ke server Supabase sungguhan (butuh internet).
 * Tidak ikut berjalan pada ./gradlew test biasa. Jalankan dengan:
 *   TBCARE_UJI_SERVER=1 ./gradlew test --tests "*SupabaseApiIntegrasiTest*"
 */
class SupabaseApiIntegrasiTest {

    private val api = SupabaseApi.buat()

    @Before
    fun hanyaBilaDiminta() {
        assumeTrue(System.getenv("TBCARE_UJI_SERVER") == "1")
    }

    @Test
    fun masuk_akunDemo_berhasilDanSandiSalahDitolak() = runBlocking {
        val akun = api.masuk(MasukBody("PASIEN", "081234567890", "1234"))
        assertEquals("p1", akun.single().pasienId)
        assertTrue(api.masuk(MasukBody("PASIEN", "081234567890", "salah")).isEmpty())
    }

    @Test
    fun ambilData_semuaTabelTerbaca() = runBlocking {
        assertTrue(api.ambilPasien().size >= 6)
        assertTrue(api.ambilDosis().isNotEmpty())
        assertTrue(api.ambilLaporan().any { it.gejala.isNotEmpty() })
        assertTrue(api.ambilPesan().isNotEmpty())
        assertTrue(api.ambilNotifikasi().isNotEmpty())
    }

    @Test
    fun simpanPesan_upsertDuaKaliTidakGanda() = runBlocking {
        val pesan = PesanDto("uji-integrasi", "p1", "Uji", "PMO", "Pesan uji integrasi", 1L)
        api.simpanPesan(listOf(pesan))
        api.simpanPesan(listOf(pesan.copy(teks = "Pesan uji integrasi (diubah)")))
        val hasil = api.ambilPesan().filter { it.id == "uji-integrasi" }
        assertEquals(1, hasil.size)
        assertEquals("Pesan uji integrasi (diubah)", hasil.single().teks)
    }
}
