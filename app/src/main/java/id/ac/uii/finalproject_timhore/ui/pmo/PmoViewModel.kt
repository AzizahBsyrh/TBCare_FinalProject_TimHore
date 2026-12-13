package id.ac.uii.finalproject_timhore.ui.pmo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.uii.finalproject_timhore.data.TbCareRepository
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.data.jamSekarang
import id.ac.uii.finalproject_timhore.ui.repositoryTbCare

class DashboardPmoViewModel(
    private val repository: TbCareRepository,
    private val jam: () -> String = ::jamSekarang,
) : ViewModel() {

    var uiState by mutableStateOf(bacaState())
        private set

    private fun bacaState(pesanInfo: String? = null): DashboardPmoUiState {
        val id = repository.idPasienAktif()
        return DashboardPmoUiState(
            pasien = repository.ambilPasien(id),
            mingguan = repository.ambilTrackerMingguan(id),
            laporanTerbaru = repository.ambilLaporanGejala(id).firstOrNull(),
            template = repository.ambilTemplatePesan(),
            pesanInfo = pesanInfo,
        )
    }

    fun muatUlang() {
        uiState = bacaState(uiState.pesanInfo)
    }

    fun kirimTemplate(template: String) {
        val pasien = uiState.pasien ?: return
        repository.kirimPesan(pasien.id, template, UserRole.PMO, jam())
        uiState = bacaState(pesanInfo = "Pesan semangat terkirim 💚")
    }

    fun onPesanInfoDitampilkan() {
        uiState = uiState.copy(pesanInfo = null)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { DashboardPmoViewModel(repositoryTbCare()) }
        }
    }
}
