package id.ac.uii.finalproject_timhore.ui.petugas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.uii.finalproject_timhore.data.TbCareRepository
import id.ac.uii.finalproject_timhore.ui.repositoryTbCare

class DaftarPasienViewModel(private val repository: TbCareRepository) : ViewModel() {

    var uiState by mutableStateOf(DaftarPasienUiState(semuaPasien = repository.ambilSemuaPasien()))
        private set

    fun muatUlang() {
        uiState = uiState.copy(semuaPasien = repository.ambilSemuaPasien())
    }

    fun onKataKunciBerubah(nilai: String) {
        uiState = uiState.copy(kataKunci = nilai)
    }

    fun onSaringanBerubah(pilihan: SaringanPasien) {
        uiState = uiState.copy(saringan = pilihan)
    }

    fun onTampilanDiubah() {
        uiState = uiState.copy(tampilanPetak = !uiState.tampilanPetak)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { DaftarPasienViewModel(repositoryTbCare()) }
        }
    }
}

class KeluhanViewModel(private val repository: TbCareRepository) : ViewModel() {

    var uiState by mutableStateOf(bacaState())
        private set

    private fun bacaState() = KeluhanUiState(
        daftar = repository.ambilSemuaLaporanGejala().mapNotNull { laporan ->
            repository.ambilPasien(laporan.patientId)?.let { LaporanPasien(laporan, it) }
        }
    )

    fun muatUlang() {
        uiState = bacaState()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { KeluhanViewModel(repositoryTbCare()) }
        }
    }
}

class DetailPasienViewModel(
    private val repository: TbCareRepository,
    private val pasienId: String,
) : ViewModel() {

    var uiState by mutableStateOf(bacaState())
        private set

    private fun bacaState(pesanInfo: String? = null) = DetailPasienUiState(
        pasien = repository.ambilPasien(pasienId),
        mingguan = repository.ambilTrackerMingguan(pasienId),
        laporan = repository.ambilLaporanGejala(pasienId),
        pesanInfo = pesanInfo,
    )

    fun muatUlang() {
        uiState = bacaState(uiState.pesanInfo)
    }

    fun ubahTandaPerluDihubungi() {
        val sebelum = uiState.pasien ?: return
        repository.ubahTandaPerluDihubungi(pasienId)
        uiState = bacaState(
            pesanInfo = if (sebelum.needsContact) "Tanda perlu dihubungi dihapus" else "Pasien ditandai perlu dihubungi"
        )
    }

    fun onTelepon() {
        val pasien = uiState.pasien ?: return
        uiState = uiState.copy(pesanInfo = "Menelepon ${pasien.phone} (demo)")
    }

    fun onPesanInfoDitampilkan() {
        uiState = uiState.copy(pesanInfo = null)
    }

    companion object {
        fun factory(pasienId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { DetailPasienViewModel(repositoryTbCare(), pasienId) }
        }
    }
}
