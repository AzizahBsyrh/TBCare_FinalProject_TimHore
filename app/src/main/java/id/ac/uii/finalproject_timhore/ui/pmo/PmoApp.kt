package id.ac.uii.finalproject_timhore.ui.pmo

import id.ac.uii.finalproject_timhore.ui.resourcesSaatIni
import id.ac.uii.finalproject_timhore.ui.tampil
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import id.ac.uii.finalproject_timhore.ui.components.IsiDenganStatus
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
    // Membaca StateFlow dengan sadar-lifecycle: berhenti saat layar tidak terlihat (materi sesi 13).
    val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
    val chatState by chatViewModel.uiState.collectAsStateWithLifecycle()
    val profilState by profilViewModel.uiState.collectAsStateWithLifecycle()
    val notifikasiState by notifikasiViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(tab) {
        notifikasiViewModel.muatUlang()
        when (tab) {
            TAB_DASHBOARD -> dashboardViewModel.muatUlang()
            TAB_PESAN -> chatViewModel.muatUlang()
        }
    }
    // Setelah sesi dihapus di ViewModel, baru pindah ke layar Masuk.
    LaunchedEffect(profilState.sudahKeluar) {
        if (profilState.sudahKeluar) onKeluar()
    }
    val resources = resourcesSaatIni()
    val pesanInfo = dashboardState.pesanInfo
    LaunchedEffect(pesanInfo) {
        if (pesanInfo != null) {
            snackbar.showSnackbar(pesanInfo.tampil(resources))
            dashboardViewModel.onPesanInfoDitampilkan()
        }
    }

    TbCareScaffold(
        lebar = lebar,
        tujuan = tabPmo.map { it.first },
        terpilih = tab,
        onPilih = { tab = it },
        subjudul = tabPmo[tab].second,
        jumlahBelumDibaca = notifikasiState.jumlahBelumDibaca,
        onBukaNotifikasi = onBukaNotifikasi,
        snackbarHostState = snackbar,
        modifier = modifier,
    ) { padding ->
        val isi = Modifier.padding(padding)
        when (tab) {
            TAB_DASHBOARD -> {
                val state = dashboardState
                IsiDenganStatus(state.memuat, state.pesanGagal, state.pasien != null, dashboardViewModel::muatUlang, isi) {
                    DashboardPmoScreen(
                        uiState = state,
                        lebar = lebar,
                        onKirimTemplate = dashboardViewModel::kirimTemplate,
                        onBukaPesan = { tab = TAB_PESAN },
                    )
                }
            }
            TAB_PESAN -> {
                val state = chatState
                IsiDenganStatus(state.memuat, state.pesanGagal, state.pasien != null, chatViewModel::muatUlang, isi) {
                    ChatContent(
                        uiState = state,
                        onDrafBerubah = chatViewModel::onDrafBerubah,
                        onTemplateDipilih = chatViewModel::onTemplateDipilih,
                        onKirim = chatViewModel::kirim,
                    )
                }
            }
            else -> ProfilScreen(
                uiState = profilState,
                onPengingatDiubah = profilViewModel::onPengingatDiubah,
                onNotifikasiPentingDiubah = profilViewModel::onNotifikasiPentingDiubah,
                onKeluar = profilViewModel::keluar,
                modifier = isi,
            )
        }
    }
}
