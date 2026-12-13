package id.ac.uii.finalproject_timhore.ui.pasien

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Home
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
import androidx.compose.foundation.layout.padding
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.uii.finalproject_timhore.ui.bersama.ChatContent
import id.ac.uii.finalproject_timhore.ui.bersama.ChatViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.NotifikasiViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.ProfilScreen
import id.ac.uii.finalproject_timhore.ui.bersama.ProfilViewModel
import id.ac.uii.finalproject_timhore.ui.components.TbCareScaffold
import id.ac.uii.finalproject_timhore.ui.components.TujuanNavigasi

private val tabPasien = listOf(
    TujuanNavigasi("Beranda", Icons.Rounded.Home) to "Teman Sembuh TBC",
    TujuanNavigasi("Riwayat", Icons.Rounded.CalendarMonth) to "Riwayat kepatuhan minum obat",
    TujuanNavigasi("Gejala", Icons.Rounded.Healing) to "Catat efek samping harian",
    TujuanNavigasi("Pesan", Icons.AutoMirrored.Rounded.Chat) to "Pesan dari PMO & petugas",
    TujuanNavigasi("Profil", Icons.Rounded.Person) to "Profil & pengaturan",
)

private const val TAB_BERANDA = 0
private const val TAB_RIWAYAT = 1
private const val TAB_GEJALA = 2
private const val TAB_PESAN = 3

/**
 * Penyambung peran Pasien. HANYA berkas ini (dan AppNavHost) yang mengenal ViewModel;
 * layar-layar di bawahnya cukup menerima uiState dan lambda (materi P15, Langkah 4).
 */
@Composable
fun PasienApp(
    lebar: WindowWidthSizeClass,
    onBukaNotifikasi: () -> Unit,
    onBukaEdukasi: () -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    berandaViewModel: BerandaViewModel = viewModel(factory = BerandaViewModel.Factory),
    riwayatViewModel: RiwayatViewModel = viewModel(factory = RiwayatViewModel.Factory),
    gejalaViewModel: GejalaViewModel = viewModel(factory = GejalaViewModel.Factory),
    chatViewModel: ChatViewModel = viewModel(factory = ChatViewModel.FactoryPasienAktif),
    profilViewModel: ProfilViewModel = viewModel(factory = ProfilViewModel.Factory),
    notifikasiViewModel: NotifikasiViewModel = viewModel(factory = NotifikasiViewModel.Factory),
) {
    // Tab terpilih = state UI kecil -> rememberSaveable (bertahan saat layar diputar).
    var tab by rememberSaveable { mutableIntStateOf(TAB_BERANDA) }
    val snackbar = remember { SnackbarHostState() }

    // Baca ulang data saat kembali ke layar ini atau berpindah tab.
    LaunchedEffect(tab) {
        notifikasiViewModel.muatUlang()
        when (tab) {
            TAB_BERANDA -> berandaViewModel.muatUlang()
            TAB_RIWAYAT -> riwayatViewModel.muatUlang()
            TAB_PESAN -> chatViewModel.muatUlang()
        }
    }

    // Pesan sekali-tampil dari ViewModel -> snackbar.
    val pesanBeranda = berandaViewModel.uiState.pesanInfo
    LaunchedEffect(pesanBeranda) {
        if (pesanBeranda != null) {
            snackbar.showSnackbar(pesanBeranda)
            berandaViewModel.onPesanInfoDitampilkan()
        }
    }
    val pesanGejala = gejalaViewModel.uiState.pesanInfo
    LaunchedEffect(pesanGejala) {
        if (pesanGejala != null) {
            snackbar.showSnackbar(pesanGejala)
            gejalaViewModel.onPesanInfoDitampilkan()
        }
    }

    TbCareScaffold(
        lebar = lebar,
        tujuan = tabPasien.map { it.first },
        terpilih = tab,
        onPilih = { tab = it },
        subjudul = tabPasien[tab].second,
        jumlahBelumDibaca = notifikasiViewModel.uiState.jumlahBelumDibaca,
        onBukaNotifikasi = onBukaNotifikasi,
        snackbarHostState = snackbar,
        modifier = modifier,
    ) { padding ->
        val isi = Modifier.padding(padding)
        when (tab) {
            TAB_BERANDA -> BerandaScreen(
                uiState = berandaViewModel.uiState,
                lebar = lebar,
                onBukaKonfirmasi = berandaViewModel::onBukaKonfirmasi,
                onKonfirmasi = berandaViewModel::konfirmasiMinum,
                onBukaFotoBlister = berandaViewModel::onBukaFotoBlister,
                onTutupDialog = berandaViewModel::onTutupDialog,
                onBukaRiwayat = { tab = TAB_RIWAYAT },
                onBukaGejala = { tab = TAB_GEJALA },
                onBukaPesan = { tab = TAB_PESAN },
                onHubungi = berandaViewModel::onHubungiKontak,
                onBukaEdukasi = onBukaEdukasi,
                modifier = isi,
            )
            TAB_RIWAYAT -> RiwayatScreen(riwayatViewModel.uiState, lebar, isi)
            TAB_GEJALA -> GejalaScreen(
                uiState = gejalaViewModel.uiState,
                lebar = lebar,
                onGejalaDiubah = gejalaViewModel::onGejalaDiubah,
                onCatatanBerubah = gejalaViewModel::onCatatanBerubah,
                onKirim = gejalaViewModel::kirimLaporan,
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
