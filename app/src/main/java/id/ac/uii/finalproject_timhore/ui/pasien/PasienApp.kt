package id.ac.uii.finalproject_timhore.ui.pasien

import id.ac.uii.finalproject_timhore.ui.resourcesSaatIni
import id.ac.uii.finalproject_timhore.ui.tampil
import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.R
import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import id.ac.uii.finalproject_timhore.data.PenyimpanFotoBlister
import id.ac.uii.finalproject_timhore.ui.components.IsiDenganStatus
import id.ac.uii.finalproject_timhore.ui.components.rememberPembukaTelepon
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
    // Membaca StateFlow dengan sadar-lifecycle: berhenti saat layar tidak terlihat (materi sesi 13).
    val berandaState by berandaViewModel.uiState.collectAsStateWithLifecycle()
    val riwayatState by riwayatViewModel.uiState.collectAsStateWithLifecycle()
    val gejalaState by gejalaViewModel.uiState.collectAsStateWithLifecycle()
    val chatState by chatViewModel.uiState.collectAsStateWithLifecycle()
    val profilState by profilViewModel.uiState.collectAsStateWithLifecycle()
    val notifikasiState by notifikasiViewModel.uiState.collectAsStateWithLifecycle()

    // Baca ulang data saat kembali ke layar ini atau berpindah tab.
    LaunchedEffect(tab) {
        notifikasiViewModel.muatUlang()
        when (tab) {
            TAB_BERANDA -> berandaViewModel.muatUlang()
            TAB_RIWAYAT -> riwayatViewModel.muatUlang()
            TAB_GEJALA -> gejalaViewModel.muatUlang()
            TAB_PESAN -> chatViewModel.muatUlang()
        }
    }

    // Setelah sesi dihapus di ViewModel, baru pindah ke layar Masuk.
    LaunchedEffect(profilState.sudahKeluar) {
        if (profilState.sudahKeluar) onKeluar()
    }

    // ----- Izin notifikasi (Android 13+) untuk alarm pengingat minum obat (F-01) -----
    // Materi sesi 22: izin diminta TEPAT saat pasien menyalakan sakelar pengingat, bukan saat aplikasi
    // dibuka; statusnya dicek ulang setiap kali; aplikasi tetap bisa dipakai bila ditolak.
    val konteks = LocalContext.current
    val aktivitas = LocalActivity.current
    val mintaIzinNotifikasi = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { diberikan ->
        if (diberikan) {
            profilViewModel.onPengingatDiubah(true)
        } else {
            // Setelah ditolak, "rationale" false berarti Android tidak akan menampilkan dialog lagi.
            val permanen = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && aktivitas != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(aktivitas, Manifest.permission.POST_NOTIFICATIONS)
            profilViewModel.onIzinNotifikasiDitolak(permanen)
        }
    }
    val ubahPengingat: (Boolean) -> Unit = { aktif ->
        val perluIzin = aktif && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(konteks, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (perluIzin) mintaIzinNotifikasi.launch(Manifest.permission.POST_NOTIFICATIONS)
        else profilViewModel.onPengingatDiubah(aktif)
    }
    val bukaPengaturanNotifikasi = {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, konteks.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", konteks.packageName, null))
        }
        try {
            konteks.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            berandaViewModel.tampilkanPesan(Teks(R.string.pengaturan_manual))
        }
    }

    // ----- Kamera untuk foto blister (F-02) -----
    // TakePicturePreview mengembalikan gambar kecil langsung (tanpa FileProvider & tanpa izin CAMERA).
    val ambilFoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { foto ->
        if (foto != null) {
            val lokasi = PenyimpanFotoBlister(konteks).simpan(foto)
            berandaViewModel.onFotoBlisterDiambil(lokasi)
        }
    }
    val bukaKamera = {
        try {
            ambilFoto.launch(null)
        } catch (e: ActivityNotFoundException) {
            berandaViewModel.tampilkanPesan(Teks(R.string.kamera_tidak_ada))
        }
    }
    val telepon = rememberPembukaTelepon(onGagal = berandaViewModel::tampilkanPesan)

    // Pesan sekali-tampil dari ViewModel -> snackbar.
    val resources = resourcesSaatIni()
    val pesanBeranda = berandaState.pesanInfo
    LaunchedEffect(pesanBeranda) {
        if (pesanBeranda != null) {
            snackbar.showSnackbar(pesanBeranda.tampil(resources))
            berandaViewModel.onPesanInfoDitampilkan()
        }
    }
    val pesanGejala = gejalaState.pesanInfo
    LaunchedEffect(pesanGejala) {
        if (pesanGejala != null) {
            snackbar.showSnackbar(pesanGejala.tampil(resources))
            gejalaViewModel.onPesanInfoDitampilkan()
        }
    }

    TbCareScaffold(
        lebar = lebar,
        tujuan = tabPasien.map { it.first },
        terpilih = tab,
        onPilih = { tab = it },
        subjudul = tabPasien[tab].second,
        jumlahBelumDibaca = notifikasiState.jumlahBelumDibaca,
        onBukaNotifikasi = onBukaNotifikasi,
        snackbarHostState = snackbar,
        modifier = modifier,
    ) { padding ->
        val isi = Modifier.padding(padding)
        when (tab) {
            TAB_BERANDA -> {
                val state = berandaState
                IsiDenganStatus(state.memuat, state.pesanGagal, state.pasien != null, berandaViewModel::muatUlang, isi) {
                    BerandaScreen(
                        uiState = state,
                        lebar = lebar,
                        onBukaKonfirmasi = berandaViewModel::onBukaKonfirmasi,
                        onKonfirmasi = berandaViewModel::konfirmasiMinum,
                        onBukaFotoBlister = berandaViewModel::onBukaFotoBlister,
                        onAmbilFoto = bukaKamera,
                        onTutupDialog = berandaViewModel::onTutupDialog,
                        onBukaRiwayat = { tab = TAB_RIWAYAT },
                        onBukaGejala = { tab = TAB_GEJALA },
                        onBukaPesan = { tab = TAB_PESAN },
                        onHubungi = telepon,
                        onBukaEdukasi = onBukaEdukasi,
                    )
                }
            }
            TAB_RIWAYAT -> {
                val state = riwayatState
                IsiDenganStatus(state.memuat, state.pesanGagal, state.pasien != null, riwayatViewModel::muatUlang, isi) {
                    RiwayatScreen(state, lebar)
                }
            }
            TAB_GEJALA -> {
                val state = gejalaState
                IsiDenganStatus(state.memuat, state.pesanGagal, state.pasien != null, gejalaViewModel::muatUlang, isi) {
                    GejalaScreen(
                        uiState = state,
                        lebar = lebar,
                        onGejalaDiubah = gejalaViewModel::onGejalaDiubah,
                        onCatatanBerubah = gejalaViewModel::onCatatanBerubah,
                        onKirim = gejalaViewModel::kirimLaporan,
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
                onPengingatDiubah = ubahPengingat,
                onNotifikasiPentingDiubah = profilViewModel::onNotifikasiPentingDiubah,
                onKeluar = profilViewModel::keluar,
                modifier = isi,
                onBukaPengaturan = bukaPengaturanNotifikasi,
            )
        }
    }
}
