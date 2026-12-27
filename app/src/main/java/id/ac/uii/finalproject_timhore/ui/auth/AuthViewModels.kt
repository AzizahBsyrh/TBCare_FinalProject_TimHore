package id.ac.uii.finalproject_timhore.ui.auth

import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.uii.finalproject_timhore.data.ServerMenolakException
import id.ac.uii.finalproject_timhore.data.TbCareRepository
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.ui.repositoryTbCare
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/** Splash: tampil sebentar sambil membaca sesi tersimpan di Room. */
class SplashViewModel(
    private val repository: TbCareRepository,
    private val jedaMs: Long = 1200,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            delay(jedaMs)
            val peran = repository.sesiAktif()?.peran
            _uiState.update { it.copy(selesai = true, peranTersimpan = peran) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { SplashViewModel(repositoryTbCare()) }
        }
    }
}

/**
 * ViewModel layar Masuk. Validasi ditulis di sini, bukan di composable.
 * Kata sandi diperiksa di server (Supabase) lewat repository.
 */
class LoginViewModel(private val repository: TbCareRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onPeranBerubah(peran: UserRole) {
        _uiState.update { it.copy(peran = peran, pesanKesalahan = null) }
    }

    fun onIdentitasBerubah(nilai: String) {
        _uiState.update { it.copy(identitas = nilai, pesanKesalahan = null) }
    }

    fun onKataSandiBerubah(nilai: String) {
        _uiState.update { it.copy(kataSandi = nilai, pesanKesalahan = null) }
    }

    fun onTampilkanSandiDiubah() {
        _uiState.update { it.copy(tampilkanSandi = !it.tampilkanSandi) }
    }

    fun masuk() {
        val s = _uiState.value
        if (s.sedangMasuk) return
        // 1. Validasi dulu. Kalau gagal, terbitkan pesan lalu berhenti.
        val kesalahan = when {
            s.identitas.isBlank() -> Teks(R.string.login_belum_diisi, Teks(s.labelIdentitas))
            s.kataSandi.length < MIN_SANDI_LOGIN -> Teks(R.string.sandi_minimal, MIN_SANDI_LOGIN)
            else -> null
        }
        if (kesalahan != null) {
            _uiState.update { it.copy(pesanKesalahan = kesalahan) }
            return
        }
        // 2. Periksa ke server lewat repository (di coroutine, layar tidak membeku).
        _uiState.update { it.copy(sedangMasuk = true, pesanKesalahan = null) }
        viewModelScope.launch {
            // Panggilan jaringan dilakukan DI LUAR update { }, karena lambda update bisa dijalankan
            // lebih dari sekali (materi sesi 13). Hasilnya baru dimasukkan ke state.
            val pesan: Teks? = try {
                if (repository.masuk(s.peran, s.identitas, s.kataSandi)) null
                else Teks(R.string.login_salah, Teks(s.labelIdentitas))
            } catch (e: IOException) {
                Teks(R.string.login_tidak_terhubung)
            } catch (e: ServerMenolakException) {
                Teks(R.string.login_ditolak)
            }
            _uiState.update {
                if (pesan == null) {
                    // 3. Berhasil: kata sandi tidak disimpan lagi di state.
                    it.copy(sedangMasuk = false, kataSandi = "", berhasilSebagai = s.peran)
                } else {
                    it.copy(sedangMasuk = false, pesanKesalahan = pesan)
                }
            }
        }
    }

    /** Dipanggil setelah AppNavHost berpindah halaman, agar tidak berpindah dua kali. */
    fun onPerpindahanSelesai() {
        _uiState.update { it.copy(berhasilSebagai = null) }
    }

    companion object {
        const val MIN_SANDI_LOGIN = 4

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { LoginViewModel(repositoryTbCare()) }
        }
    }
}

/** ViewModel layar Daftar. Akun pasien baru dibuat di server. */
class RegisterViewModel(private val repository: TbCareRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNamaBerubah(nilai: String) {
        _uiState.update { it.copy(nama = nilai, pesanKesalahan = null) }
    }

    fun onNomorHpBerubah(nilai: String) {
        // Hanya angka, spasi, dan tanda hubung yang diterima.
        val bersih = nilai.filter { c -> c.isDigit() || c == '-' || c == ' ' }
        _uiState.update { it.copy(nomorHp = bersih, pesanKesalahan = null) }
    }

    fun onIdTbBerubah(nilai: String) {
        _uiState.update { it.copy(idTb = nilai, pesanKesalahan = null) }
    }

    fun onKataSandiBerubah(nilai: String) {
        _uiState.update { it.copy(kataSandi = nilai, pesanKesalahan = null) }
    }

    fun onSetujuDiubah(nilai: Boolean) {
        _uiState.update { it.copy(setuju = nilai) }
    }

    fun daftar() {
        val s = _uiState.value
        if (s.sedangMengirim) return
        val kesalahan = when {
            s.nama.isBlank() -> Teks(R.string.daftar_nama_kosong)
            s.nomorHp.count { it.isDigit() } < 10 -> Teks(R.string.daftar_hp_pendek)
            s.idTb.isBlank() -> Teks(R.string.daftar_idtb_kosong)
            s.kataSandi.length < RegisterUiState.MIN_SANDI -> Teks(R.string.sandi_minimal, RegisterUiState.MIN_SANDI)
            !s.setuju -> Teks(R.string.daftar_belum_setuju)
            else -> null
        }
        if (kesalahan != null) {
            _uiState.update { it.copy(pesanKesalahan = kesalahan) }
            return
        }
        _uiState.update { it.copy(sedangMengirim = true, pesanKesalahan = null) }
        viewModelScope.launch {
            val pesan: Teks? = try {
                if (repository.daftarPasien(s.nama, s.nomorHp, s.idTb, s.kataSandi)) null
                else Teks(R.string.daftar_hp_terdaftar)
            } catch (e: IOException) {
                Teks(R.string.daftar_tidak_terhubung)
            } catch (e: ServerMenolakException) {
                Teks(R.string.daftar_ditolak)
            }
            _uiState.update {
                if (pesan == null) it.copy(sedangMengirim = false, berhasil = true)
                else it.copy(sedangMengirim = false, pesanKesalahan = pesan)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { RegisterViewModel(repositoryTbCare()) }
        }
    }
}
