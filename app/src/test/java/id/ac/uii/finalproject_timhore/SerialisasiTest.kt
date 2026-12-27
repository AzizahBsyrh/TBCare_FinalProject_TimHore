package id.ac.uii.finalproject_timhore

import id.ac.uii.finalproject_timhore.data.remote.AkunDto
import id.ac.uii.finalproject_timhore.data.remote.DosisDto
import id.ac.uii.finalproject_timhore.data.remote.NotifikasiDto
import id.ac.uii.finalproject_timhore.data.remote.SupabaseApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Aturan JSON kotlinx.serialization yang dipakai Retrofit (materi sesi 18), tanpa internet. */
class SerialisasiTest {

    private val json = SupabaseApi.json

    @Test
    fun kolomSnakeCase_dipetakanLewatSerialName() {
        val dosis = json.decodeFromString<DosisDto>(
            """{"id":"p1_2026-12-27","pasien_id":"p1","tanggal":"2026-12-27","jam":"07.05","ada_foto":true}"""
        )
        assertEquals("p1", dosis.pasienId)
        assertTrue(dosis.adaFoto)
    }

    @Test
    fun kolomBaruDariServer_dilewati() {
        // Server menambah kolom "dibuat_oleh": aplikasi lama tidak boleh rusak (ignoreUnknownKeys).
        val akun = json.decodeFromString<AkunDto>(
            """{"id":"a1","peran":"PMO","nama":"Ibu Siti","pasien_id":null,"dibuat_oleh":"admin"}"""
        )
        assertEquals("Ibu Siti", akun.nama)
        assertNull(akun.pasienId)
    }

    @Test(expected = SerializationException::class) // tepatnya MissingFieldException
    fun kolomWajibHilang_gagalDenganJelas() {
        json.decodeFromString<DosisDto>("""{"id":"x","tanggal":"2026-12-27","jam":"07.00","ada_foto":false}""")
    }

    @Test
    fun pasienIdKosong_tetapDikirimSebagaiNull() {
        // PostgREST meminta semua baris dalam satu kiriman punya kolom yang sama.
        val teks = json.encodeToString(NotifikasiDto("n1", "Judul", "Isi", 1L, "INFO", "PETUGAS", null, false))
        assertTrue(teks.contains("\"pasien_id\":null"))
    }
}
