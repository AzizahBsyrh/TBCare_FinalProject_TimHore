package id.ac.uii.finalproject_timhore.data.remote

import id.ac.uii.finalproject_timhore.data.ServerBermasalahException
import id.ac.uii.finalproject_timhore.data.ServerMenolakException
import retrofit2.HttpException

/** Isi lengkap server yang diambil saat sinkronisasi. */
data class DataServer(
    val pasien: List<PasienDto>,
    val dosis: List<DosisDto>,
    val laporan: List<LaporanDto>,
    val pesan: List<PesanDto>,
    val notifikasi: List<NotifikasiDto>,
)

/**
 * Sumber data JAUH (RemoteSource, materi sesi 19): APA yang bisa diminta dari server.
 * Repository hanya mengenal interface ini, tidak tahu bahwa di baliknya ada Retrofit & Supabase,
 * sehingga aturan sinkron bisa diuji dengan server palsu ("jaringan mati" = palsu yang selalu melempar).
 *
 * Kegagalan yang mungkin:
 *  - IOException (termasuk [ServerBermasalahException] untuk 5xx): jaringan/server bermasalah, boleh diulang.
 *  - [ServerMenolakException] (4xx): permintaannya ditolak, tidak diulang.
 *  - Kesalahan JSON (SerializationException) sengaja dibiarkan lolos, karena itu bug, bukan gangguan jaringan.
 */
interface SumberJauh {
    /** Akun yang cocok, atau null bila identitas/kata sandi salah. */
    suspend fun masuk(body: MasukBody): AkunDto?

    /** true bila akun baru dibuat; false bila nomor HP sudah terdaftar. */
    suspend fun daftarPasien(body: DaftarBody): Boolean

    suspend fun ambilSemua(): DataServer

    suspend fun kirimPasien(pasien: List<PasienDto>)
    suspend fun kirimDosis(dosis: List<DosisDto>)
    suspend fun kirimLaporan(laporan: List<LaporanDto>)
    suspend fun kirimPesan(pesan: List<PesanDto>)
    suspend fun kirimNotifikasi(notifikasi: List<NotifikasiDto>)
}

/** Sumber jauh sungguhan: Supabase lewat Retrofit. */
class SumberJauhRetrofit(private val api: SupabaseApi) : SumberJauh {

    /**
     * Membedakan kegagalan server (materi sesi 18):
     *  - 5xx: masalah di server, layak dicoba lagi -> ServerBermasalahException (turunan IOException).
     *  - 4xx: permintaannya ditolak -> ServerMenolakException, tidak diulang.
     * Jaringan putus sudah berupa IOException dari OkHttp, jadi tidak perlu diubah.
     */
    private suspend fun <T> keServer(blok: suspend () -> T): T = try {
        blok()
    } catch (e: HttpException) {
        if (e.code() >= 500) throw ServerBermasalahException(e.code(), e)
        throw ServerMenolakException(e.code())
    }

    override suspend fun masuk(body: MasukBody): AkunDto? = keServer { api.masuk(body) }.firstOrNull()

    override suspend fun daftarPasien(body: DaftarBody): Boolean = keServer { api.daftarPasien(body) }.isNotEmpty()

    override suspend fun ambilSemua(): DataServer = keServer {
        DataServer(
            pasien = api.ambilPasien(),
            dosis = api.ambilDosis(),
            laporan = api.ambilLaporan(),
            pesan = api.ambilPesan(),
            notifikasi = api.ambilNotifikasi(),
        )
    }

    override suspend fun kirimPasien(pasien: List<PasienDto>) = keServer { api.simpanPasien(pasien) }
    override suspend fun kirimDosis(dosis: List<DosisDto>) = keServer { api.simpanDosis(dosis) }
    override suspend fun kirimLaporan(laporan: List<LaporanDto>) = keServer { api.simpanLaporan(laporan) }
    override suspend fun kirimPesan(pesan: List<PesanDto>) = keServer { api.simpanPesan(pesan) }
    override suspend fun kirimNotifikasi(notifikasi: List<NotifikasiDto>) = keServer { api.simpanNotifikasi(notifikasi) }
}
