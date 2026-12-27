package id.ac.uii.finalproject_timhore.ui.petugas

import id.ac.uii.finalproject_timhore.ui.resourcesSaatIni
import id.ac.uii.finalproject_timhore.ui.tampil
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import id.ac.uii.finalproject_timhore.ui.components.IsiDenganStatus
import id.ac.uii.finalproject_timhore.ui.components.TbCareScaffold
import id.ac.uii.finalproject_timhore.ui.components.rememberPembukaTelepon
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
    // Membaca StateFlow dengan sadar-lifecycle: berhenti saat layar tidak terlihat (materi sesi 13).
    val daftarState by daftarViewModel.uiState.collectAsStateWithLifecycle()
    val keluhanState by keluhanViewModel.uiState.collectAsStateWithLifecycle()
    val profilState by profilViewModel.uiState.collectAsStateWithLifecycle()
    val notifikasiState by notifikasiViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(tab) {
        notifikasiViewModel.muatUlang()
        when (tab) {
            TAB_PASIEN -> daftarViewModel.muatUlang()
            TAB_KELUHAN -> keluhanViewModel.muatUlang()
        }
    }
    LaunchedEffect(profilState.sudahKeluar) {
        if (profilState.sudahKeluar) onKeluar()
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
        jumlahBelumDibaca = notifikasiState.jumlahBelumDibaca,
        onBukaNotifikasi = onBukaNotifikasi,
        snackbarHostState = snackbar,
        modifier = modifier,
    ) { padding ->
        val isi = Modifier.padding(padding)
        when (tab) {
            TAB_PASIEN -> {
                val daftar: @Composable (Modifier) -> Unit = { m ->
                    DaftarPasienScreen(
                        uiState = daftarState,
                        onKataKunciBerubah = daftarViewModel::onKataKunciBerubah,
                        onSaringanBerubah = daftarViewModel::onSaringanBerubah,
                        onTampilanDiubah = daftarViewModel::onTampilanDiubah,
                        onPilihPasien = pilihPasien,
                        idTerpilih = if (lebar.layarLebar) idTerpilih else null,
                        modifier = m,
                    )
                }
                val state = daftarState
                IsiDenganStatus(state.memuat, state.pesanGagal, state.semuaPasien.isNotEmpty() || !state.memuat, daftarViewModel::muatUlang, isi) {
                    if (!lebar.layarLebar) {
                        daftar(Modifier)
                    } else {
                        Row {
                            daftar(Modifier.weight(1f))
                            VerticalDivider()
                            PanelDetail(
                                idPasien = idTerpilih,
                                snackbar = snackbar,
                                onBukaChat = onBukaChat,
                                modifier = Modifier.weight(1.3f).fillMaxHeight()
                            )
                        }
                    }
                }
            }
            TAB_KELUHAN -> {
                val state = keluhanState
                IsiDenganStatus(state.memuat, state.pesanGagal, state.daftar.isNotEmpty() || !state.memuat, keluhanViewModel::muatUlang, isi) {
                    KeluhanScreen(state, onPilihPasien = pilihPasien)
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

/** Panel kanan list-detail. Setiap pasien mendapat ViewModel sendiri (dibedakan lewat key). */
@Composable
private fun PanelDetail(
    idPasien: String?,
    snackbar: SnackbarHostState,
    onBukaChat: (String) -> Unit,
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
    // Tidak perlu memuat ulang daftar di kiri saat tanda berubah: keduanya mengamati Flow yang sama.
    val state by detailViewModel.uiState.collectAsStateWithLifecycle()
    val telepon = rememberPembukaTelepon(onGagal = detailViewModel::tampilkanPesan)
    val resources = resourcesSaatIni()
    val pesanInfo = state.pesanInfo
    LaunchedEffect(pesanInfo) {
        if (pesanInfo != null) {
            snackbar.showSnackbar(pesanInfo.tampil(resources))
            detailViewModel.onPesanInfoDitampilkan()
        }
    }
    IsiDenganStatus(state.memuat, state.pesanGagal, state.pasien != null, detailViewModel::muatUlang, modifier) {
        DetailPasienContent(
            uiState = state,
            onUbahTanda = detailViewModel::ubahTandaPerluDihubungi,
            onTelepon = { state.pasien?.let { telepon(it.phone) } },
            onKirimPesan = { onBukaChat(idPasien) },
        )
    }
}
