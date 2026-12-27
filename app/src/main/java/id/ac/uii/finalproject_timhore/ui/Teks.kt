package id.ac.uii.finalproject_timhore.ui

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import id.ac.uii.finalproject_timhore.R

/**
 * Teks yang akan tampil di layar, disimpan sebagai id `strings.xml` + argumennya (materi sesi 12).
 *
 * ViewModel tidak memegang Context, jadi ViewModel tidak bisa memanggil getString(). Yang disimpan
 * di UiState hanyalah id-nya; kalimatnya baru dibaca di composable lewat [tampil] (stringResource).
 * Argumen boleh berupa [Teks] lain, mis. "%1$s belum diisi." dengan argumen label kolom.
 *
 * Karena data class, dua Teks dengan id & argumen sama dianggap sama, sehingga mudah diuji:
 * `assertEquals(Teks(R.string.gejala_pilih_minimal), state.pesanKesalahan)`.
 */
data class Teks(@StringRes val id: Int, val argumen: List<Any>) {
    constructor(@StringRes id: Int, vararg argumen: Any) : this(id, argumen.toList())
}

/** Teks dari data (nama, nomor HP, dsb.) yang tidak perlu diterjemahkan. */
fun teksMentah(nilai: String): Teks = Teks(R.string.teks_apa_adanya, nilai)

/** Membaca kalimat dari strings.xml. Dipanggil di composable. */
@Composable
fun Teks.tampil(): String {
    val argumenTeks = argumen.map { if (it is Teks) it.tampil() else it }
    return stringResource(id, *argumenTeks.toTypedArray())
}

/** Versi non-composable, untuk tempat yang memegang Resources (mis. snackbar di LaunchedEffect). */
fun Teks.tampil(resources: Resources): String {
    val argumenTeks = argumen.map { if (it is Teks) it.tampil(resources) else it }
    return resources.getString(id, *argumenTeks.toTypedArray())
}

/** Pintasan: membaca Resources dari composable saat ini. */
@Composable
fun resourcesSaatIni(): Resources = LocalResources.current
