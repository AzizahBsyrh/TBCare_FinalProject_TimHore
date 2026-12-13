package id.ac.uii.finalproject_timhore.ui.pmo

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.uii.finalproject_timhore.ui.bersama.ChatContent
import id.ac.uii.finalproject_timhore.ui.bersama.ChatViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.NotifikasiViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.ProfilScreen
import id.ac.uii.finalproject_timhore.ui.bersama.ProfilViewModel
import id.ac.uii.finalproject_timhore.ui.components.TbCareScaffold
import id.ac.uii.finalproject_timhore.ui.components.TujuanNavigasi

private val tabPmo = listOf(
    TujuanNavigasi("Dashboard", Icons.Rounded.Dashboard) to "Pantau kepatuhan pasien",
    TujuanNavigasi("Pesan", Icons.AutoMirrored.Rounded.Chat) to "Kirim semangat untuk pasien",
    TujuanNavigasi("Profil", Icons.Rounded.Person) to "Profil & pengaturan",
)

private const val TAB_DASHBOARD = 0
private const val TAB_PESAN = 1

/** Penyambung peran PMO / Keluarga: satu-satunya berkas PMO yang mengenal ViewModel. */
@Composable
fun PmoApp(
    lebar: WindowWidthSizeClass,
    onBukaNotifikasi: () -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    dashboardViewModel: DashboardPmoViewModel = viewModel(factory = DashboardPmoViewModel.Factory),
    chatViewModel: ChatViewModel = viewModel(factory = ChatViewModel.FactoryPasienAktif),
    profilViewModel: ProfilViewModel = viewModel(factory = ProfilViewModel.Factory),
    notifikasiViewModel: NotifikasiViewModel = viewModel(factory = NotifikasiViewModel.Factory),
) {
    var tab by rememberSaveable { mutableIntStateOf(TAB_DASHBOARD) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(tab) {
        notifikasiViewModel.muatUlang()
        when (tab) {
            TAB_DASHBOARD -> dashboardViewModel.muatUlang()
            TAB_PESAN -> chatViewModel.muatUlang()
        }
    }
    val pesanInfo = dashboardViewModel.uiState.pesanInfo
    LaunchedEffect(pesanInfo) {
        if (pesanInfo != null) {
            snackbar.showSnackbar(pesanInfo)
            dashboardViewModel.onPesanInfoDitampilkan()
        }
    }

    TbCareScaffold(
        lebar = lebar,
        tujuan = tabPmo.map { it.first },
        terpilih = tab,
        onPilih = { tab = it },
        subjudul = tabPmo[tab].second,
        jumlahBelumDibaca = notifikasiViewModel.uiState.jumlahBelumDibaca,
        onBukaNotifikasi = onBukaNotifikasi,
        snackbarHostState = snackbar,
        modifier = modifier,
    ) { padding ->
        val isi = Modifier.padding(padding)
        when (tab) {
            TAB_DASHBOARD -> DashboardPmoScreen(
                uiState = dashboardViewModel.uiState,
                lebar = lebar,
                onKirimTemplate = dashboardViewModel::kirimTemplate,
                onBukaPesan = { tab = TAB_PESAN },
                modifier = isi,
            )
            TAB_PESAN -> ChatContent(
                uiState = chatViewModel.uiState,
                onDrafBerubah = chatViewModel::onDrafBerubah,
                onTemplateDipilih = chatViewModel::onTemplateDipilih,
                onKirim = chatViewModel::kirim,
                modifier = isi,
            )
            else -> ProfilScreen(
                uiState = profilViewModel.uiState,
                onPengingatDiubah = profilViewModel::onPengingatDiubah,
                onNotifikasiPentingDiubah = profilViewModel::onNotifikasiPentingDiubah,
                onKeluar = onKeluar,
                modifier = isi,
            )
        }
    }
}
