package id.ac.uii.finalproject_timhore.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.uii.finalproject_timhore.data.TbCareRepository
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.ui.repositoryTbCare

/**
 * ViewModel layar Masuk. Validasi ditulis di sini, bukan di composable.
 * Belum ada backend: login berhasil bila kolom terisi sesuai aturan.
 */
class LoginViewModel(private val repository: TbCareRepository) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onPeranBerubah(peran: UserRole) {
        uiState = uiState.copy(peran = peran, pesanKesalahan = null)
    }

    fun onIdentitasBerubah(nilai: String) {
        uiState = uiState.copy(identitas = nilai, pesanKesalahan = null)
    }

    fun onKataSandiBerubah(nilai: String) {
        uiState = uiState.copy(kataSandi = nilai, pesanKesalahan = null)
    }

    fun onTampilkanSandiDiubah() {
        uiState = uiState.copy(tampilkanSandi = !uiState.tampilkanSandi)
    }

    /** Mengembalikan peran bila berhasil masuk, atau null bila validasi gagal. */
    fun masuk(): UserRole? {
        val s = uiState
        // 1. Validasi dulu. Kalau gagal, terbitkan pesan lalu berhenti.
        if (s.identitas.isBlank()) {
            uiState = s.copy(pesanKesalahan = "${s.labelIdentitas} belum diisi.")
            return null
        }
        if (s.kataSandi.length < MIN_SANDI_LOGIN) {
            uiState = s.copy(pesanKesalahan = "Kata sandi minimal $MIN_SANDI_LOGIN karakter.")
            return null
        }
        // 2. Baru ubah data lewat repository.
        repository.masuk(s.peran)
        // 3. Terbitkan state baru (kata sandi tidak disimpan setelah masuk).
        uiState = s.copy(kataSandi = "", pesanKesalahan = null)
        return s.peran
    }

    companion object {
        const val MIN_SANDI_LOGIN = 4

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { LoginViewModel(repositoryTbCare()) }
        }
    }
}

/** ViewModel layar Daftar. */
class RegisterViewModel : ViewModel() {

    var uiState by mutableStateOf(RegisterUiState())
        private set

    fun onNamaBerubah(nilai: String) {
        uiState = uiState.copy(nama = nilai, pesanKesalahan = null)
    }

    fun onNomorHpBerubah(nilai: String) {
        // Hanya angka, spasi, dan tanda hubung yang diterima.
        uiState = uiState.copy(nomorHp = nilai.filter { it.isDigit() || it == '-' || it == ' ' }, pesanKesalahan = null)
    }

    fun onIdTbBerubah(nilai: String) {
        uiState = uiState.copy(idTb = nilai, pesanKesalahan = null)
    }

    fun onKataSandiBerubah(nilai: String) {
        uiState = uiState.copy(kataSandi = nilai, pesanKesalahan = null)
    }

    fun onSetujuDiubah(nilai: Boolean) {
        uiState = uiState.copy(setuju = nilai)
    }

    fun daftar() {
        val s = uiState
        val kesalahan = when {
            s.nama.isBlank() -> "Nama lengkap belum diisi."
            s.nomorHp.count { it.isDigit() } < 10 -> "Nomor HP minimal 10 digit."
            s.idTb.isBlank() -> "ID TB belum diisi."
            s.kataSandi.length < RegisterUiState.MIN_SANDI -> "Kata sandi minimal ${RegisterUiState.MIN_SANDI} karakter."
            !s.setuju -> "Centang persetujuan terlebih dahulu."
            else -> null
        }
        uiState = if (kesalahan != null) s.copy(pesanKesalahan = kesalahan)
        else s.copy(pesanKesalahan = null, berhasil = true)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { RegisterViewModel() }
        }
    }
}
