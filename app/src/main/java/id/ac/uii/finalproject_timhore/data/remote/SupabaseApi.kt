package id.ac.uii.finalproject_timhore.data.remote

import id.ac.uii.finalproject_timhore.BuildConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/*
 * Akses ke Supabase lewat REST API (PostgREST) memakai Retrofit.
 * JSON dibaca dengan kotlinx.serialization (materi sesi 18): DTO ditandai @Serializable dan nama kolom
 * snake_case di server dipetakan dengan @SerialName, jadi nama di Kotlin tetap camelCase.
 * Login & daftar memakai fungsi RPC di server sehingga hash kata sandi tidak pernah dikirim ke HP.
 */

@Serializable
data class PasienDto(
    val id: String,
    val nama: String,
    @SerialName("id_tb") val idTb: String,
    val umur: Int,
    @SerialName("jenis_kelamin") val jenisKelamin: String,
    val telepon: String,
    val alamat: String,
    val puskesmas: String,
    @SerialName("tanggal_mulai") val tanggalMulai: String,
    @SerialName("total_hari") val totalHari: Int,
    val regimen: String,
    @SerialName("jam_minum") val jamMinum: String,
    @SerialName("stok_obat") val stokObat: Int,
    @SerialName("keluhan_terakhir") val keluhanTerakhir: String,
    @SerialName("nama_pmo") val namaPmo: String,
    @SerialName("perlu_dihubungi") val perluDihubungi: Boolean,
)

@Serializable
data class DosisDto(
    val id: String,
    @SerialName("pasien_id") val pasienId: String,
    val tanggal: String,
    val jam: String,
    @SerialName("ada_foto") val adaFoto: Boolean,
)

@Serializable
data class LaporanDto(
    val id: String,
    @SerialName("pasien_id") val pasienId: String,
    val dibuat: Long,
    val gejala: List<String>,
    val catatan: String,
    val keparahan: String,
)

@Serializable
data class PesanDto(
    val id: String,
    @SerialName("pasien_id") val pasienId: String,
    @SerialName("nama_pengirim") val namaPengirim: String,
    @SerialName("peran_pengirim") val peranPengirim: String,
    val teks: String,
    val dibuat: Long,
)

@Serializable
data class NotifikasiDto(
    val id: String,
    val judul: String,
    val isi: String,
    val dibuat: Long,
    val tipe: String,
    @SerialName("untuk_peran") val untukPeran: String,
    @SerialName("pasien_id") val pasienId: String?, // tanpa nilai bawaan: null tetap dikirim, semua baris punya kolom yang sama
    val dibaca: Boolean,
)

@Serializable
data class AkunDto(
    val id: String,
    val peran: String,
    val nama: String,
    @SerialName("pasien_id") val pasienId: String? = null,
)

@Serializable
data class MasukBody(
    @SerialName("p_peran") val peran: String,
    @SerialName("p_identitas") val identitas: String,
    @SerialName("p_sandi") val sandi: String,
)

@Serializable
data class DaftarBody(
    @SerialName("p_nama") val nama: String,
    @SerialName("p_nomor_hp") val nomorHp: String,
    @SerialName("p_id_tb") val idTb: String,
    @SerialName("p_sandi") val sandi: String,
    @SerialName("p_tanggal") val tanggal: String,
)

private const val SIMPAN = "Prefer: resolution=merge-duplicates,return=minimal"

interface SupabaseApi {
    @GET("rest/v1/pasien?select=*")
    suspend fun ambilPasien(): List<PasienDto>

    @GET("rest/v1/dosis?select=*")
    suspend fun ambilDosis(): List<DosisDto>

    @GET("rest/v1/laporan_gejala?select=*")
    suspend fun ambilLaporan(): List<LaporanDto>

    @GET("rest/v1/pesan?select=*")
    suspend fun ambilPesan(): List<PesanDto>

    @GET("rest/v1/notifikasi?select=*")
    suspend fun ambilNotifikasi(): List<NotifikasiDto>

    // POST + "merge-duplicates" = upsert: baris baru ditambah, baris lama (id sama) diperbarui.
    @Headers(SIMPAN)
    @POST("rest/v1/pasien")
    suspend fun simpanPasien(@Body pasien: List<PasienDto>)

    @Headers(SIMPAN)
    @POST("rest/v1/dosis")
    suspend fun simpanDosis(@Body dosis: List<DosisDto>)

    @Headers(SIMPAN)
    @POST("rest/v1/laporan_gejala")
    suspend fun simpanLaporan(@Body laporan: List<LaporanDto>)

    @Headers(SIMPAN)
    @POST("rest/v1/pesan")
    suspend fun simpanPesan(@Body pesan: List<PesanDto>)

    @Headers(SIMPAN)
    @POST("rest/v1/notifikasi")
    suspend fun simpanNotifikasi(@Body notifikasi: List<NotifikasiDto>)

    @POST("rest/v1/rpc/masuk")
    suspend fun masuk(@Body body: MasukBody): List<AkunDto>

    @POST("rest/v1/rpc/daftar_pasien")
    suspend fun daftarPasien(@Body body: DaftarBody): List<AkunDto>

    companion object {
        /**
         * Aturan membaca JSON. ignoreUnknownKeys: bila server menambah kolom baru, aplikasi lama
         * tetap jalan (kolom yang tidak dikenal dilewati). Kolom wajib yang hilang tetap gagal dengan
         * MissingFieldException, dan kesalahan itu sengaja tidak disamarkan (materi sesi 19).
         */
        val json = Json { ignoreUnknownKeys = true }

        /** Membuat klien Retrofit. Alamat & kunci publik Supabase ada di BuildConfig (app/build.gradle.kts). */
        fun buat(): SupabaseApi {
            val klien = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    chain.proceed(
                        chain.request().newBuilder()
                            .header("apikey", BuildConfig.SUPABASE_KEY)
                            .header("Content-Type", "application/json")
                            .build()
                    )
                }
                .build()
            return Retrofit.Builder()
                .baseUrl(BuildConfig.SUPABASE_URL)
                .client(klien)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(SupabaseApi::class.java)
        }
    }
}
