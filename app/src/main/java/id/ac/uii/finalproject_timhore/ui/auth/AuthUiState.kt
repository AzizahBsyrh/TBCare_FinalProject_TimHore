package id.ac.uii.finalproject_timhore.ui.auth

import androidx.annotation.StringRes
import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.R
import id.ac.uii.finalproject_timhore.data.UserRole

/** Keadaan layar Splash: memeriksa apakah masih ada sesi tersimpan. */
data class SplashUiState(
    val selesai: Boolean = false,
    /** Peran sesi tersimpan, atau null bila harus masuk dulu. */
    val peranTersimpan: UserRole? = null,
)

/** Seluruh keadaan layar Masuk dalam satu objek (materi P15: UI state). */
data class LoginUiState(
    val peran: UserRole = UserRole.PASIEN,
    val identitas: String = "",
    val kataSandi: String = "",
    val tampilkanSandi: Boolean = false,
    val pesanKesalahan: Teks? = null,
    /** true selama menunggu jawaban server. */
    val sedangMasuk: Boolean = false,
    /** Terisi setelah berhasil masuk; AppNavHost lalu berpindah ke halaman peran ini. */
    val berhasilSebagai: UserRole? = null,
) {
    /** Nilai turunan: label kolom pertama mengikuti peran. */
    @get:StringRes
    val labelIdentitas: Int
        get() = if (peran == UserRole.PETUGAS) R.string.label_nip_email else R.string.label_nomor_hp
}

/** Keadaan layar Daftar akun pasien. */
data class RegisterUiState(
    val nama: String = "",
    val nomorHp: String = "",
    val idTb: String = "",
    val kataSandi: String = "",
    val setuju: Boolean = false,
    val pesanKesalahan: Teks? = null,
    val sedangMengirim: Boolean = false,
    val berhasil: Boolean = false,
) {
    /** Nilai turunan: tombol Daftar hanya menyala bila semua syarat terpenuhi. */
    val bisaDaftar: Boolean
        get() = !sedangMengirim && setuju && nama.isNotBlank() && nomorHp.isNotBlank() && idTb.isNotBlank() &&
            kataSandi.length >= MIN_SANDI

    companion object {
        const val MIN_SANDI = 6
    }
}
