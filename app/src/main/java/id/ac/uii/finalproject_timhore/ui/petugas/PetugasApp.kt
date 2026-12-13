package id.ac.uii.finalproject_timhore.ui.petugas

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.uii.finalproject_timhore.ui.bersama.NotifikasiViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.ProfilScreen
import id.ac.uii.finalproject_timhore.ui.bersama.ProfilViewModel
import id.ac.uii.finalproject_timhore.ui.components.TbCareScaffold
import id.ac.uii.finalproject_timhore.ui.components.TujuanNavigasi
import id.ac.uii.finalproject_timhore.ui.components.layarLebar

private val tabPetugas = listOf(
    TujuanNavigasi("Pasien", Icons.Rounded.Groups) to "Daftar kepatuhan pasien",
    TujuanNavigasi("Keluhan", Icons.Rounded.Healing) to "Laporan gejala dari pasien",
    TujuanNavigasi("Profil", Icons.Rounded.Person) to "Profil & pengaturan",
)

private const val TAB_PASIEN = 0
private const val TAB_KELUHAN = 1

/**
 * Penyambung peran Petugas.
 * Layar sempit: pilih pasien -> pindah ke layar Detail.
 * Layar lebar : daftar dan detail berdampingan (list-detail, materi P11).
 */
@Composable
fun PetugasApp(
    lebar: WindowWidthSizeClass,
    onBukaNotifikasi: () -> Unit,
    onBukaDetail: (String) -> Unit,
    onBukaChat: (String) -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    daftarViewModel: DaftarPasienViewModel = viewModel(factory = DaftarPasienViewModel.Factory),
    keluhanViewModel: KeluhanViewModel = viewModel(factory = KeluhanViewModel.Factory),
    profilViewModel: ProfilViewModel = viewModel(factory = ProfilViewModel.Factory),
    notifikasiViewModel: NotifikasiViewModel = viewModel(factory = NotifikasiViewModel.Factory),
) {
    var tab by rememberSaveable { mutableIntStateOf(TAB_PASIEN) }
    // Pasien terpilih untuk panel kanan; String? kecil -> aman disimpan rememberSaveable.
    var idTerpilih by rememberSaveable { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(tab) {
        notifikasiViewModel.muatUlang()
        daftarViewModel.muatUlang()
        keluhanViewModel.muatUlang()
    }

    val pilihPasien: (String) -> Unit = { id ->
        if (lebar.layarLebar) {
            idTerpilih = id
            tab = TAB_PASIEN
        } else {
            onBukaDetail(id)
        }
    }

    TbCareScaffold(
        lebar = lebar,
        tujuan = tabPetugas.map { it.first },
        terpilih = tab,
        onPilih = { tab = it },
        subjudul = tabPetugas[tab].second,
        jumlahBelumDibaca = notifikasiViewModel.uiState.jumlahBelumDibaca,
        onBukaNotifikasi = onBukaNotifikasi,
        snackbarHostState = snackbar,
        modifier = modifier,
    ) { padding ->
        val isi = Modifier.padding(padding)
        when (tab) {
            TAB_PASIEN -> {
                val daftar: @Composable (Modifier) -> Unit = { m ->
                    DaftarPasienScreen(
                        uiState = daftarViewModel.uiState,
                        onKataKunciBerubah = daftarViewModel::onKataKunciBerubah,
                        onSaringanBerubah = daftarViewModel::onSaringanBerubah,
                        onTampilanDiubah = daftarViewModel::onTampilanDiubah,
                        onPilihPasien = pilihPasien,
                        idTerpilih = if (lebar.layarLebar) idTerpilih else null,
                        modifier = m,
                    )
                }
                if (!lebar.layarLebar) {
                    daftar(isi)
                } else {
                    Row(isi) {
                        daftar(Modifier.weight(1f))
                        VerticalDivider()
                        PanelDetail(
                            idPasien = idTerpilih,
                            snackbar = snackbar,
                            onBukaChat = onBukaChat,
                            onDataBerubah = daftarViewModel::muatUlang,
                            modifier = Modifier.weight(1.3f).fillMaxHeight()
                        )
                    }
                }
            }
            TAB_KELUHAN -> KeluhanScreen(keluhanViewModel.uiState, onPilihPasien = pilihPasien, modifier = isi)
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

/** Panel kanan list-detail. Setiap pasien mendapat ViewModel sendiri (dibedakan lewat key). */
@Composable
private fun PanelDetail(
    idPasien: String?,
    snackbar: SnackbarHostState,
    onBukaChat: (String) -> Unit,
    onDataBerubah: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (idPasien == null) {
        PanelBelumDipilih(modifier)
        return
    }
    val detailViewModel: DetailPasienViewModel = viewModel(
        key = "detail-$idPasien",
        factory = DetailPasienViewModel.factory(idPasien)
    )
    val pesanInfo = detailViewModel.uiState.pesanInfo
    LaunchedEffect(pesanInfo) {
        if (pesanInfo != null) {
            snackbar.showSnackbar(pesanInfo)
            detailViewModel.onPesanInfoDitampilkan()
        }
    }
    DetailPasienContent(
        uiState = detailViewModel.uiState,
        onUbahTanda = {
            detailViewModel.ubahTandaPerluDihubungi()
            onDataBerubah()
        },
        onTelepon = detailViewModel::onTelepon,
        onKirimPesan = { onBukaChat(idPasien) },
        modifier = modifier,
    )
}
