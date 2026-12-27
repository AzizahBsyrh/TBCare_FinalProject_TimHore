package id.ac.uii.finalproject_timhore.ui.pmo

import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.uii.finalproject_timhore.data.TbCareRepository
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.ui.cobaSinkronkan
import id.ac.uii.finalproject_timhore.ui.repositoryTbCare
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Dashboard PMO: mengamati konfirmasi minum & gejala pasien dampingan dari server bersama. */
class DashboardPmoViewModel(private val repository: TbCareRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardPmoUiState(template = repository.ambilTemplatePesan()))
    val uiState: StateFlow<DashboardPmoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val id = repository.idPasienAktif()
            combine(
                repository.pantauPasien(id),
                repository.pantauTrackerMingguan(id),
                repository.pantauLaporanGejala(id),
            ) { pasien, mingguan, laporan -> Triple(pasien, mingguan, laporan.firstOrNull()) }
                .collect { (pasien, mingguan, terbaru) ->
                    _uiState.update { it.copy(pasien = pasien, mingguan = mingguan, laporanTerbaru = terbaru) }
                }
        }
        muatUlang()
    }

    fun muatUlang() {
        viewModelScope.launch {
            _uiState.update { it.copy(memuat = true, pesanGagal = null) }
            val gagal = repository.cobaSinkronkan()
            _uiState.update { it.copy(memuat = false, pesanGagal = gagal) }
        }
    }

    fun kirimTemplate(template: String) {
        val pasien = _uiState.value.pasien ?: return
        viewModelScope.launch {
            repository.kirimPesan(pasien.id, template, UserRole.PMO)
            _uiState.update { it.copy(pesanInfo = Teks(R.string.semangat_terkirim)) }
        }
    }

    fun onPesanInfoDitampilkan() {
        _uiState.update { it.copy(pesanInfo = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { DashboardPmoViewModel(repositoryTbCare()) }
        }
    }
}
