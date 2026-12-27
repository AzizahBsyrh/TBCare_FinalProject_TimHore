package id.ac.uii.finalproject_timhore.ui.navigation

import id.ac.uii.finalproject_timhore.ui.resourcesSaatIni
import id.ac.uii.finalproject_timhore.ui.tampil
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.ui.auth.LoginScreen
import id.ac.uii.finalproject_timhore.ui.auth.LoginViewModel
import id.ac.uii.finalproject_timhore.ui.auth.RegisterScreen
import id.ac.uii.finalproject_timhore.ui.auth.RegisterViewModel
import id.ac.uii.finalproject_timhore.ui.auth.SplashScreen
import id.ac.uii.finalproject_timhore.ui.auth.SplashViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.ChatScreen
import id.ac.uii.finalproject_timhore.ui.bersama.ChatViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.EdukasiScreen
import id.ac.uii.finalproject_timhore.ui.bersama.EdukasiViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.NotifikasiScreen
import id.ac.uii.finalproject_timhore.ui.bersama.NotifikasiViewModel
import id.ac.uii.finalproject_timhore.ui.components.rememberPembukaTelepon
import id.ac.uii.finalproject_timhore.ui.pasien.PasienApp
import id.ac.uii.finalproject_timhore.ui.petugas.DetailPasienScreen
import id.ac.uii.finalproject_timhore.ui.petugas.DetailPasienViewModel
import id.ac.uii.finalproject_timhore.ui.petugas.PetugasApp
import id.ac.uii.finalproject_timhore.ui.pmo.PmoApp

/**
 * Peta navigasi aplikasi. Setiap tujuan mengambil ViewModel-nya lewat viewModel(factory = ...),
 * lalu meneruskan uiState & referensi fungsi ke layar yang stateless.
 * ViewModel terikat pada entri back stack, jadi bertahan saat layar diputar.
 */
@Composable
fun AppNavHost(
    lebar: WindowWidthSizeClass,
    navController: NavHostController = rememberNavController(),
) {
    val keluar: () -> Unit = {
        navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
    }
    val bukaNotifikasi: () -> Unit = { navController.navigate(Routes.NOTIFICATIONS) }
    val halamanPeran: (UserRole) -> String = { peran ->
        when (peran) {
            UserRole.PASIEN -> Routes.PASIEN_MAIN
            UserRole.PMO -> Routes.PMO_MAIN
            UserRole.PETUGAS -> Routes.PETUGAS_MAIN
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            val vm: SplashViewModel = viewModel(factory = SplashViewModel.Factory)
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            // Sesi tersimpan di Room -> langsung ke halaman peran; tanpa sesi -> layar Masuk.
            LaunchedEffect(uiState.selesai) {
                if (uiState.selesai) {
                    val tujuan = uiState.peranTersimpan?.let(halamanPeran) ?: Routes.LOGIN
                    navController.navigate(tujuan) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            }
            SplashScreen()
        }

        composable(Routes.LOGIN) {
            val vm: LoginViewModel = viewModel(factory = LoginViewModel.Factory)
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            val peranBerhasil = uiState.berhasilSebagai
            LaunchedEffect(peranBerhasil) {
                if (peranBerhasil != null) {
                    vm.onPerpindahanSelesai()
                    navController.navigate(halamanPeran(peranBerhasil)) { popUpTo(Routes.LOGIN) { inclusive = true } }
                }
            }
            LoginScreen(
                uiState = uiState,
                onPeranBerubah = vm::onPeranBerubah,
                onIdentitasBerubah = vm::onIdentitasBerubah,
                onKataSandiBerubah = vm::onKataSandiBerubah,
                onTampilkanSandiDiubah = vm::onTampilkanSandiDiubah,
                onMasuk = vm::masuk,
                onDaftar = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            val vm: RegisterViewModel = viewModel(factory = RegisterViewModel.Factory)
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(uiState.berhasil) {
                if (uiState.berhasil) navController.popBackStack()
            }
            RegisterScreen(
                uiState = uiState,
                onNamaBerubah = vm::onNamaBerubah,
                onNomorHpBerubah = vm::onNomorHpBerubah,
                onIdTbBerubah = vm::onIdTbBerubah,
                onKataSandiBerubah = vm::onKataSandiBerubah,
                onSetujuDiubah = vm::onSetujuDiubah,
                onDaftar = vm::daftar,
                onKembali = { navController.popBackStack() }
            )
        }

        composable(Routes.PASIEN_MAIN) {
            PasienApp(
                lebar = lebar,
                onBukaNotifikasi = bukaNotifikasi,
                onBukaEdukasi = { navController.navigate(Routes.EDUCATION) },
                onKeluar = keluar
            )
        }
        composable(Routes.PMO_MAIN) {
            PmoApp(lebar = lebar, onBukaNotifikasi = bukaNotifikasi, onKeluar = keluar)
        }
        composable(Routes.PETUGAS_MAIN) {
            PetugasApp(
                lebar = lebar,
                onBukaNotifikasi = bukaNotifikasi,
                onBukaDetail = { id -> navController.navigate(Routes.patientDetail(id)) },
                onBukaChat = { id -> navController.navigate(Routes.chat(id)) },
                onKeluar = keluar
            )
        }

        composable(Routes.NOTIFICATIONS) {
            val vm: NotifikasiViewModel = viewModel(factory = NotifikasiViewModel.Factory)
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            NotifikasiScreen(
                uiState = uiState,
                onTandaiSemuaDibaca = vm::tandaiSemuaDibaca,
                onKembali = { navController.popBackStack() },
                onCobaLagi = vm::muatUlang,
            )
        }

        composable(Routes.EDUCATION) {
            val vm: EdukasiViewModel = viewModel(factory = EdukasiViewModel.Factory)
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            EdukasiScreen(uiState = uiState, onKembali = { navController.popBackStack() })
        }

        composable(
            Routes.PATIENT_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_PATIENT_ID) { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString(Routes.ARG_PATIENT_ID).orEmpty()
            val vm: DetailPasienViewModel = viewModel(factory = DetailPasienViewModel.factory(id))
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            val snackbar = remember { SnackbarHostState() }
            val telepon = rememberPembukaTelepon(onGagal = vm::tampilkanPesan)
            val resources = resourcesSaatIni()
            val pesanInfo = uiState.pesanInfo
            LaunchedEffect(pesanInfo) {
                if (pesanInfo != null) {
                    snackbar.showSnackbar(pesanInfo.tampil(resources))
                    vm.onPesanInfoDitampilkan()
                }
            }
            DetailPasienScreen(
                uiState = uiState,
                snackbarHostState = snackbar,
                onUbahTanda = vm::ubahTandaPerluDihubungi,
                onTelepon = { uiState.pasien?.let { telepon(it.phone) } },
                onKirimPesan = { navController.navigate(Routes.chat(id)) },
                onKembali = { navController.popBackStack() },
                onCobaLagi = vm::muatUlang,
            )
        }

        composable(
            Routes.CHAT,
            arguments = listOf(navArgument(Routes.ARG_PATIENT_ID) { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString(Routes.ARG_PATIENT_ID).orEmpty()
            val vm: ChatViewModel = viewModel(factory = ChatViewModel.factory(id))
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            ChatScreen(
                uiState = uiState,
                onDrafBerubah = vm::onDrafBerubah,
                onTemplateDipilih = vm::onTemplateDipilih,
                onKirim = vm::kirim,
                onKembali = { navController.popBackStack() },
                onCobaLagi = vm::muatUlang,
            )
        }
    }
}
