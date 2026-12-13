package id.ac.uii.finalproject_timhore.ui.bersama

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

/** Percakapan satu pasien. pasienId diterima lewat konstruktor, jadi Factory-nya berupa fungsi. */
class ChatViewModel(
    private val repository: TbCareRepository,
    private val pasienId: String,
    private val jam: () -> String = ::jamSekarang,
) : ViewModel() {

    var uiState by mutableStateOf(
        ChatUiState(
            pasien = repository.ambilPasien(pasienId),
            peranSaya = repository.peranAktif(),
            pesan = repository.ambilPesan(pasienId),
            template = repository.ambilTemplatePesan(),
        )
    )
        private set

    fun muatUlang() {
        uiState = uiState.copy(pesan = repository.ambilPesan(pasienId), peranSaya = repository.peranAktif())
    }

    fun onDrafBerubah(nilai: String) {
        uiState = uiState.copy(draf = nilai)
    }

    fun onTemplateDipilih(template: String) {
        uiState = uiState.copy(draf = template)
    }

    fun kirim() {
        val teks = uiState.draf.trim()
        if (teks.isEmpty() || uiState.drafTerlaluPanjang) return
        repository.kirimPesan(pasienId, teks, uiState.peranSaya, jam())
        uiState = uiState.copy(draf = "", pesan = repository.ambilPesan(pasienId))
    }

    companion object {
        fun factory(pasienId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { ChatViewModel(repositoryTbCare(), pasienId) }
        }

        /** Percakapan milik pasien yang sedang aktif (tab Pesan pasien & PMO). */
        val FactoryPasienAktif: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = repositoryTbCare()
                ChatViewModel(repository, repository.idPasienAktif())
            }
        }
    }
}

class NotifikasiViewModel(private val repository: TbCareRepository) : ViewModel() {

    private val peran: UserRole = repository.peranAktif()

    var uiState by mutableStateOf(NotifikasiUiState(repository.ambilNotifikasi(peran)))
        private set

    fun muatUlang() {
        uiState = NotifikasiUiState(repository.ambilNotifikasi(repository.peranAktif()))
    }

    fun tandaiSemuaDibaca() {
        repository.tandaiSemuaDibaca(peran)
        uiState = NotifikasiUiState(repository.ambilNotifikasi(peran))
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { NotifikasiViewModel(repositoryTbCare()) }
        }
    }
}

class ProfilViewModel(private val repository: TbCareRepository) : ViewModel() {

    var uiState by mutableStateOf(bacaState())
        private set

    private fun bacaState(): ProfilUiState {
        val peran = repository.peranAktif()
        val pasien = repository.ambilPasien(repository.idPasienAktif())
        val kontak = repository.ambilKontak()
        return when (peran) {
            UserRole.PASIEN -> ProfilUiState(
                peran = peran,
                nama = pasien?.name.orEmpty(),
                subjudul = "ID TB: ${pasien?.tbId.orEmpty()}",
                dataPengobatan = listOfNotNull(
                    pasien?.let { BarisProfil("Fase", it.phase.label) },
                    pasien?.let { BarisProfil("Regimen", it.regimen) },
                    pasien?.let { BarisProfil("Jam minum obat", "${it.doseTime} WIB") },
                    pasien?.let { BarisProfil("Faskes", it.puskesmas) },
                    pasien?.let { BarisProfil("PMO", it.pmoName) },
                ),
                kontak = listOfNotNull(
                    pasien?.let { BarisProfil("Nomor HP", it.phone) },
                    pasien?.let { BarisProfil("Alamat", it.address) },
                ),
            )
            UserRole.PMO -> ProfilUiState(
                peran = peran,
                nama = repository.namaPengguna(peran),
                subjudul = "PMO untuk ${pasien?.name.orEmpty()}",
                kontak = listOf(
                    BarisProfil("Nomor HP", kontak.firstOrNull()?.phone.orEmpty()),
                    BarisProfil("Hubungan", "Keluarga"),
                ),
            )
            UserRole.PETUGAS -> ProfilUiState(
                peran = peran,
                nama = repository.namaPengguna(peran),
                subjudul = "Petugas TB • ${pasien?.puskesmas.orEmpty()}",
                kontak = listOf(
                    BarisProfil("Telepon", kontak.getOrNull(1)?.phone.orEmpty()),
                    BarisProfil("Unit", pasien?.puskesmas.orEmpty()),
                ),
            )
        }
    }

    fun onPengingatDiubah(aktif: Boolean) {
        uiState = uiState.copy(pengingatAktif = aktif)
    }

    fun onNotifikasiPentingDiubah(aktif: Boolean) {
        uiState = uiState.copy(notifikasiPentingAktif = aktif)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfilViewModel(repositoryTbCare()) }
        }
    }
}

class EdukasiViewModel(repository: TbCareRepository) : ViewModel() {
    var uiState by mutableStateOf(EdukasiUiState(repository.ambilTopikEdukasi()))
        private set

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { EdukasiViewModel(repositoryTbCare()) }
        }
    }
}
