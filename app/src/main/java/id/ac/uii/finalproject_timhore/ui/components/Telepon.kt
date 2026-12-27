package id.ac.uii.finalproject_timhore.ui.components

import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.R
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler

/**
 * Membuka aplikasi telepon dengan nomor sudah terisi (tanpa izin CALL_PHONE, pengguna tetap
 * menekan tombol panggil sendiri). Dipakai di lapisan *App, bukan di ViewModel, karena butuh Android.
 */
@Composable
fun rememberPembukaTelepon(onGagal: (Teks) -> Unit): (String) -> Unit {
    val uriHandler = LocalUriHandler.current
    return { nomor ->
        val angka = nomor.filter { it.isDigit() || it == '+' }
        try {
            uriHandler.openUri("tel:$angka")
        } catch (e: Exception) {
            // Mis. tablet tanpa aplikasi telepon.
            onGagal(Teks(R.string.telepon_tidak_ada, nomor))
        }
    }
}
