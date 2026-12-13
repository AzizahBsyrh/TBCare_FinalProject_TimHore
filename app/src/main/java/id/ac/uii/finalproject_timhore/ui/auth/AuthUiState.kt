package id.ac.uii.finalproject_timhore.ui.auth

import id.ac.uii.finalproject_timhore.data.UserRole

/** Seluruh keadaan layar Masuk dalam satu objek (materi P15: UI state). */
data class LoginUiState(
    val peran: UserRole = UserRole.PASIEN,
    val identitas: String = "",
    val kataSandi: String = "",
    val tampilkanSandi: Boolean = false,
    val pesanKesalahan: String? = null,
) {
    /** Nilai turunan: label kolom pertama mengikuti peran. */
    val labelIdentitas: String
        get() = if (peran == UserRole.PETUGAS) "NIP / Email" else "Nomor HP"
}

/** Keadaan layar Daftar akun pasien. */
data class RegisterUiState(
    val nama: String = "",
    val nomorHp: String = "",
    val idTb: String = "",
    val kataSandi: String = "",
    val setuju: Boolean = false,
    val pesanKesalahan: String? = null,
    val berhasil: Boolean = false,
) {
    /** Nilai turunan: tombol Daftar hanya menyala bila semua syarat terpenuhi. */
    val bisaDaftar: Boolean
        get() = setuju && nama.isNotBlank() && nomorHp.isNotBlank() && idTb.isNotBlank() &&
            kataSandi.length >= MIN_SANDI

    companion object {
        const val MIN_SANDI = 6
    }
}
