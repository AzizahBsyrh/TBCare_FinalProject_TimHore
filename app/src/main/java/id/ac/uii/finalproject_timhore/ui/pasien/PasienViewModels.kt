package id.ac.uii.finalproject_timhore.ui.pasien

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.uii.finalproject_timhore.data.TbCareRepository
import id.ac.uii.finalproject_timhore.data.jamSekarang
import id.ac.uii.finalproject_timhore.ui.repositoryTbCare

/*
 * ViewModel untuk peran Pasien. Pola yang sama di setiap kelas (materi P15):
 *  - repository diterima lewat konstruktor
 *  - satu properti uiState dengan private set
 *  - setiap aksi: validasi -> ubah lewat repository -> baca ulang -> copy() state baru
 *  - Factory di companion object
 */

class BerandaViewModel(
    private val repository: TbCareRepository,
    private val jam: () -> String = ::jamSekarang,
) : ViewModel() {

    var uiState by mutableStateOf(bacaState())
        private set

    private fun bacaState(dialog: DialogBeranda? = null, pesanInfo: String? = null) = BerandaUiState(
        pasien = repository.ambilPasien(repository.idPasienAktif()),
        kontak = repository.ambilKontak(),
        jamMinumHariIni = repository.jamMinumHariIni(),
        dialog = dialog,
        pesanInfo = pesanInfo,
    )

    fun muatUlang() {
        uiState = bacaState(uiState.dialog, uiState.pesanInfo)
    }

    fun onBukaKonfirmasi() {
        if (uiState.sudahMinum) return
        uiState = uiState.copy(dialog = DialogBeranda.KONFIRMASI_MINUM)
    }

    fun onBukaFotoBlister() {
        uiState = uiState.copy(dialog = DialogBeranda.FOTO_BLISTER)
    }

    fun onTutupDialog() {
        uiState = uiState.copy(dialog = null)
    }

    fun konfirmasiMinum() {
        if (uiState.sudahMinum) return
        repository.konfirmasiMinumObat(jam())
        uiState = bacaState(pesanInfo = "Hebat! Dosis hari ini tercatat. 🎉")
    }

    fun onHubungiKontak(telepon: String) {
        uiState = uiState.copy(pesanInfo = "Menelepon $telepon (demo)")
    }

    fun onPesanInfoDitampilkan() {
        uiState = uiState.copy(pesanInfo = null)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { BerandaViewModel(repositoryTbCare()) }
        }
    }
}

class RiwayatViewModel(private val repository: TbCareRepository) : ViewModel() {

    var uiState by mutableStateOf(bacaState())
        private set

    private fun bacaState(): RiwayatUiState {
        val id = repository.idPasienAktif()
        return RiwayatUiState(
            pasien = repository.ambilPasien(id),
            mingguan = repository.ambilTrackerMingguan(id),
            bulanan = repository.ambilRiwayatBulanan(id),
        )
    }

    fun muatUlang() {
        uiState = bacaState()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { RiwayatViewModel(repositoryTbCare()) }
        }
    }
}

class GejalaViewModel(private val repository: TbCareRepository) : ViewModel() {

    var uiState by mutableStateOf(
        GejalaUiState(
            pasien = repository.ambilPasien(repository.idPasienAktif()),
            opsi = repository.ambilOpsiGejala(),
            riwayat = repository.ambilLaporanGejala(repository.idPasienAktif()),
        )
    )
        private set

    fun onGejalaDiubah(id: String) {
        val baru = if (id in uiState.terpilih) uiState.terpilih - id else uiState.terpilih + id
        uiState = uiState.copy(terpilih = baru, pesanKesalahan = null)
    }

    fun onCatatanBerubah(nilai: String) {
        uiState = uiState.copy(catatan = nilai, pesanKesalahan = null)
    }

    fun kirimLaporan() {
        val s = uiState
        // 1. Validasi
        val kesalahan = when {
            s.terpilih.isEmpty() -> "Pilih minimal satu gejala."
            s.catatanTerlaluPanjang -> "Catatan maksimal ${GejalaUiState.MAKS_CATATAN} karakter."
            else -> null
        }
        if (kesalahan != null) {
            uiState = s.copy(pesanKesalahan = kesalahan)
            return
        }
        // 2. Simpan lewat repository
        val idPasien = repository.idPasienAktif()
        repository.kirimLaporanGejala(idPasien, s.terpilih, s.catatan.trim())
        // 3. Baca ulang & kosongkan draf
        uiState = s.copy(
            terpilih = emptySet(),
            catatan = "",
            riwayat = repository.ambilLaporanGejala(idPasien),
            pesanKesalahan = null,
            pesanInfo = if (s.adaGejalaBahaya) "Laporan dikirim & petugas sudah diberi tahu."
            else "Laporan gejala tersimpan. Terima kasih!",
        )
    }

    fun onPesanInfoDitampilkan() {
        uiState = uiState.copy(pesanInfo = null)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { GejalaViewModel(repositoryTbCare()) }
        }
    }
}
