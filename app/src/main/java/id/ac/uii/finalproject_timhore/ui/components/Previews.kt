package id.ac.uii.finalproject_timhore.ui.components

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/**
 * Multipreview: satu anotasi menampilkan tiga keadaan sekaligus
 * (terang, gelap, dan huruf 2x untuk uji aksesibilitas, materi P11).
 */
@Preview(name = "Terang", showBackground = true, heightDp = 900)
@Preview(name = "Gelap", showBackground = true, heightDp = 900, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Huruf besar", showBackground = true, heightDp = 1400, fontScale = 2f)
annotation class PreviewTbCare

/** Pratinjau layar lebar (kelas Medium/Expanded) untuk tata letak adaptif. */
@Preview(name = "Tablet", showBackground = true, widthDp = 900, heightDp = 700)
annotation class PreviewTablet
