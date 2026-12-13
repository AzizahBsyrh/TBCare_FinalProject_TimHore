package id.ac.uii.finalproject_timhore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import id.ac.uii.finalproject_timhore.ui.auth.LoginScreen
import id.ac.uii.finalproject_timhore.ui.auth.LoginUiState
import id.ac.uii.finalproject_timhore.ui.components.PreviewTbCare
import id.ac.uii.finalproject_timhore.ui.navigation.AppNavHost
import id.ac.uii.finalproject_timhore.ui.theme.FinalProject_TimHoreTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinalProject_TimHoreTheme {
                // Kelas lebar jendela dibaca sekali di sini, lalu diturunkan (materi P11).
                val ukuran = calculateWindowSizeClass(this)
                AppNavHost(lebar = ukuran.widthSizeClass)
            }
        }
    }
}

/**
 * Pratinjau layar pertama aplikasi (Masuk) supaya panel Preview MainActivity tidak kosong.
 * Preview tidak memakai ViewModel/NavHost, cukup UiState contoh (materi P15).
 * Pratinjau layar lain ada di file layarnya masing-masing (mis. BerandaScreen.kt).
 */
@PreviewTbCare
@Composable
private fun TbCareAppPreview() {
    FinalProject_TimHoreTheme {
        LoginScreen(
            uiState = LoginUiState(),
            onPeranBerubah = {}, onIdentitasBerubah = {}, onKataSandiBerubah = {},
            onTampilkanSandiDiubah = {}, onMasuk = {}, onDaftar = {}
        )
    }
}
