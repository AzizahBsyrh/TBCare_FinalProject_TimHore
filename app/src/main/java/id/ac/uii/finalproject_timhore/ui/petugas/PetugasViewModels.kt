package id.ac.uii.finalproject_timhore.ui.petugas

import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.uii.finalproject_timhore.data.TbCareRepository
import id.ac.uii.finalproject_timhore.ui.cobaSinkronkan
import id.ac.uii.finalproject_timhore.ui.repositoryTbCare
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DaftarPasienViewModel(private val repository: TbCareRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DaftarPasienUiState())
    val uiState: StateFlow<DaftarPasienUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Kata kunci, saringan, dan mode tampilan dipertahankan saat daftar berubah.
            repository.pantauSemuaPasien().collect { pasien -> _uiState.update { it.copy(semuaPasien = pasien) } }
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

    fun onKataKunciBerubah(nilai: String) {
        _uiState.update { it.copy(kataKunci = nilai) }
    }

    fun onSaringanBerubah(pilihan: SaringanPasien) {
        _uiState.update { it.copy(saringan = pilihan) }
    }

    fun onTampilanDiubah() {
        _uiState.update { it.copy(tampilanPetak = !it.tampilanPetak) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { DaftarPasienViewModel(repositoryTbCare()) }
        }
    }
}

class KeluhanViewModel(private val repository: TbCareRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(KeluhanUiState())
    val uiState: StateFlow<KeluhanUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(repository.pantauSemuaPasien(), repository.pantauSemuaLaporanGejala()) { pasien, laporan ->
                val perId = pasien.associateBy { it.id }
                laporan.mapNotNull { l -> perId[l.patientId]?.let { LaporanPasien(l, it) } }
            }.collect { daftar -> _uiState.update { it.copy(daftar = daftar) } }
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

    private val _uiState = MutableStateFlow(DetailPasienUiState())
    val uiState: StateFlow<DetailPasienUiState> = _uiState.asStateFlow()

    init {
        // Data dimuat sendiri dari repository berdasarkan id dari rute (materi sesi 15).
        viewModelScope.launch {
            combine(
                repository.pantauPasien(pasienId),
                repository.pantauTrackerMingguan(pasienId),
                repository.pantauLaporanGejala(pasienId),
            ) { pasien, mingguan, laporan -> Triple(pasien, mingguan, laporan) }
                .collect { (pasien, mingguan, laporan) ->
                    _uiState.update { it.copy(pasien = pasien, mingguan = mingguan, laporan = laporan) }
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

    fun ubahTandaPerluDihubungi() {
        val sebelum = _uiState.value.pasien ?: return
        viewModelScope.launch {
            repository.ubahTandaPerluDihubungi(pasienId)
            _uiState.update {
                it.copy(pesanInfo = if (sebelum.needsContact) Teks(R.string.tanda_hubungi_dihapus) else Teks(R.string.tanda_hubungi_dipasang))
            }
        }
    }

    /** Pesan dari lapisan App, mis. aplikasi telepon tidak tersedia. */
    fun tampilkanPesan(pesan: Teks) {
        _uiState.update { it.copy(pesanInfo = pesan) }
    }

    fun onPesanInfoDitampilkan() {
        _uiState.update { it.copy(pesanInfo = null) }
    }

    companion object {
        fun factory(pasienId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { DetailPasienViewModel(repositoryTbCare(), pasienId) }
        }
    }
}
