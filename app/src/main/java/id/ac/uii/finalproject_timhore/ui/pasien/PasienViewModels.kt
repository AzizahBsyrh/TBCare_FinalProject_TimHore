package id.ac.uii.finalproject_timhore.ui.pasien

import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.uii.finalproject_timhore.data.TbCareRepository
import id.ac.uii.finalproject_timhore.data.jamSekarang
import id.ac.uii.finalproject_timhore.ui.cobaSinkronkan
import id.ac.uii.finalproject_timhore.ui.repositoryTbCare
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/*
 * ViewModel untuk peran Pasien. Pola yang sama di setiap kelas (materi sesi 12, 13, 17, 20):
 *  - repository diterima lewat konstruktor (interface, jadi bisa diganti versi palsu saat test)
 *  - _uiState = MutableStateFlow (privat), uiState = _uiState.asStateFlow() (hanya-baca untuk layar)
 *  - setiap perubahan lewat _uiState.update { it.copy(...) }, dengan lambda tanpa efek samping
 *  - init: mengamati Flow dari repository, sehingga data di layar ikut berubah setiap kali
 *    Room berubah (tidak ada "simpan lalu baca ulang")
 *  - muatUlang(): hanya menarik data terbaru dari server; hasilnya masuk lewat Flow di atas.
 *    Bila server gagal, pesanGagal diisi dan data terakhir tetap ditampilkan.
 *  - Factory di companion object
 */

class BerandaViewModel(
    private val repository: TbCareRepository,
    private val jam: () -> String = ::jamSekarang,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BerandaUiState(kontak = repository.ambilKontak()))
    val uiState: StateFlow<BerandaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val id = repository.idPasienAktif()
            combine(repository.pantauPasien(id), repository.pantauDosisHariIni(id)) { pasien, dosis -> pasien to dosis }
                .collect { (pasien, dosis) ->
                    _uiState.update {
                        it.copy(pasien = pasien, jamMinumHariIni = dosis?.jam, fotoBlister = dosis?.fotoBlister)
                    }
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

    fun onBukaKonfirmasi() {
        _uiState.update { if (it.sudahMinum) it else it.copy(dialog = DialogBeranda.KONFIRMASI_MINUM) }
    }

    fun onBukaFotoBlister() {
        _uiState.update { it.copy(dialog = DialogBeranda.FOTO_BLISTER) }
    }

    fun onTutupDialog() {
        _uiState.update { it.copy(dialog = null) }
    }

    fun konfirmasiMinum() {
        if (_uiState.value.sudahMinum) return
        val jamMinum = jam()
        // State diubah dulu (dialog tertutup, jam terisi) agar ketukan ganda tidak mencatat dua kali.
        _uiState.update { it.copy(dialog = null, jamMinumHariIni = jamMinum) }
        viewModelScope.launch {
            repository.konfirmasiMinumObat(jamMinum)
            _uiState.update { it.copy(pesanInfo = Teks(R.string.dosis_tercatat)) }
        }
    }

    /** Foto dari kamera sudah disimpan di [lokasi]; catat sebagai bukti minum hari ini. */
    fun onFotoBlisterDiambil(lokasi: String) {
        val sebelumnya = _uiState.value.sudahMinum
        _uiState.update { it.copy(dialog = null) }
        viewModelScope.launch {
            repository.simpanFotoBlister(jam(), lokasi)
            _uiState.update {
                it.copy(pesanInfo = if (sebelumnya) Teks(R.string.foto_tersimpan_bukti) else Teks(R.string.foto_tersimpan_dosis))
            }
        }
    }

    /** Pesan dari lapisan App, mis. kamera tidak tersedia atau aplikasi telepon tidak ada. */
    fun tampilkanPesan(pesan: Teks) {
        _uiState.update { it.copy(pesanInfo = pesan, dialog = null) }
    }

    /** Pesan sekali-tampil sudah muncul di snackbar; kosongkan agar tidak tampil dua kali. */
    fun onPesanInfoDitampilkan() {
        _uiState.update { it.copy(pesanInfo = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { BerandaViewModel(repositoryTbCare()) }
        }
    }
}

class RiwayatViewModel(private val repository: TbCareRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RiwayatUiState())
    val uiState: StateFlow<RiwayatUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val id = repository.idPasienAktif()
            combine(
                repository.pantauPasien(id),
                repository.pantauTrackerMingguan(id),
                repository.pantauRiwayatBulanan(id),
            ) { pasien, mingguan, bulanan -> Triple(pasien, mingguan, bulanan) }
                .collect { (pasien, mingguan, bulanan) ->
                    _uiState.update { it.copy(pasien = pasien, mingguan = mingguan, bulanan = bulanan) }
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

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { RiwayatViewModel(repositoryTbCare()) }
        }
    }
}

class GejalaViewModel(private val repository: TbCareRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(GejalaUiState(opsi = repository.ambilOpsiGejala()))
    val uiState: StateFlow<GejalaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val id = repository.idPasienAktif()
            // Draf (terpilih & catatan) tidak disentuh saat data baru masuk.
            combine(repository.pantauPasien(id), repository.pantauLaporanGejala(id)) { pasien, riwayat -> pasien to riwayat }
                .collect { (pasien, riwayat) -> _uiState.update { it.copy(pasien = pasien, riwayat = riwayat) } }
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

    fun onGejalaDiubah(id: String) {
        _uiState.update {
            val baru = if (id in it.terpilih) it.terpilih - id else it.terpilih + id
            it.copy(terpilih = baru, pesanKesalahan = null)
        }
    }

    fun onCatatanBerubah(nilai: String) {
        _uiState.update { it.copy(catatan = nilai, pesanKesalahan = null) }
    }

    fun kirimLaporan() {
        val s = _uiState.value
        if (s.sedangMengirim) return
        // 1. Validasi di ViewModel, bukan di composable (materi sesi 24: bisa diuji tanpa UI)
        val kesalahan = when {
            s.terpilih.isEmpty() -> Teks(R.string.gejala_pilih_minimal)
            s.catatanTerlaluPanjang -> Teks(R.string.gejala_catatan_maksimal, GejalaUiState.MAKS_CATATAN)
            else -> null
        }
        if (kesalahan != null) {
            _uiState.update { it.copy(pesanKesalahan = kesalahan) }
            return
        }
        // 2. Simpan lewat repository. Riwayat ikut bertambah sendiri lewat Flow.
        _uiState.update { it.copy(sedangMengirim = true, pesanKesalahan = null) }
        viewModelScope.launch {
            repository.kirimLaporanGejala(repository.idPasienAktif(), s.terpilih, s.catatan.trim())
            // 3. Kosongkan draf
            _uiState.update {
                it.copy(
                    terpilih = emptySet(),
                    catatan = "",
                    sedangMengirim = false,
                    pesanInfo = if (s.adaGejalaBahaya) Teks(R.string.gejala_terkirim_bahaya)
                    else Teks(R.string.gejala_terkirim),
                )
            }
        }
    }

    fun onPesanInfoDitampilkan() {
        _uiState.update { it.copy(pesanInfo = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { GejalaViewModel(repositoryTbCare()) }
        }
    }
}
