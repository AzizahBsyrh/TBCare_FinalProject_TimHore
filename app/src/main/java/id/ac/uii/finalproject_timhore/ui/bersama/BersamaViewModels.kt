package id.ac.uii.finalproject_timhore.ui.bersama

import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.ui.teksMentah
import id.ac.uii.finalproject_timhore.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.uii.finalproject_timhore.data.Patient
import id.ac.uii.finalproject_timhore.data.TbCareRepository
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.data.pengingat.PenjadwalPengingat
import id.ac.uii.finalproject_timhore.ui.cobaSinkronkan
import id.ac.uii.finalproject_timhore.ui.penjadwalPengingat
import id.ac.uii.finalproject_timhore.ui.repositoryTbCare
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Percakapan satu pasien. pasienId diterima lewat konstruktor, jadi Factory-nya berupa fungsi.
 * pasienId null = percakapan milik pasien sesi aktif (tab Pesan pasien & PMO).
 */
class ChatViewModel(
    private val repository: TbCareRepository,
    private val pasienId: String?,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState(template = repository.ambilTemplatePesan()))
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val peran = repository.peranAktif()
            _uiState.update { it.copy(peranSaya = peran) }
            val id = idPasien()
            combine(repository.pantauPasien(id), repository.pantauPesan(id)) { pasien, pesan -> pasien to pesan }
                .collect { (pasien, pesan) -> _uiState.update { it.copy(pasien = pasien, pesan = pesan) } }
        }
        muatUlang()
    }

    private suspend fun idPasien(): String = pasienId ?: repository.idPasienAktif()

    fun muatUlang() {
        viewModelScope.launch {
            _uiState.update { it.copy(memuat = true, pesanGagal = null) }
            val gagal = repository.cobaSinkronkan()
            _uiState.update { it.copy(memuat = false, pesanGagal = gagal) }
        }
    }

    fun onDrafBerubah(nilai: String) {
        _uiState.update { it.copy(draf = nilai) }
    }

    fun onTemplateDipilih(template: String) {
        _uiState.update { it.copy(draf = template) }
    }

    fun kirim() {
        val s = _uiState.value
        val teks = s.draf.trim()
        if (teks.isEmpty() || s.drafTerlaluPanjang) return
        // Draf dikosongkan dulu agar ketukan ganda tidak mengirim dua kali.
        // Pesan baru muncul di daftar lewat Flow setelah tersimpan di Room.
        _uiState.update { it.copy(draf = "") }
        viewModelScope.launch {
            repository.kirimPesan(idPasien(), teks, s.peranSaya)
        }
    }

    companion object {
        fun factory(pasienId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { ChatViewModel(repositoryTbCare(), pasienId) }
        }

        /** Percakapan milik pasien yang sedang aktif (tab Pesan pasien & PMO). */
        val FactoryPasienAktif: ViewModelProvider.Factory = viewModelFactory {
            initializer { ChatViewModel(repositoryTbCare(), pasienId = null) }
        }
    }
}

class NotifikasiViewModel(private val repository: TbCareRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(NotifikasiUiState())
    val uiState: StateFlow<NotifikasiUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.pantauNotifikasi(repository.peranAktif(), repository.idPasienAktif())
                .collect { daftar -> _uiState.update { it.copy(daftar = daftar) } }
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

    fun tandaiSemuaDibaca() {
        viewModelScope.launch {
            repository.tandaiSemuaDibaca(repository.peranAktif())
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { NotifikasiViewModel(repositoryTbCare()) }
        }
    }
}

/**
 * Profil & pengaturan. Sakelar pengingat pasien menyalakan/mematikan alarm harian (F-01)
 * lewat PenjadwalPengingat, sehingga ViewModel tetap bisa diuji tanpa AlarmManager.
 *
 * Izin notifikasi diminta oleh lapisan App TEPAT saat pasien menyalakan sakelar (materi sesi 22),
 * lalu hasilnya dilaporkan ke sini lewat onPengingatDiubah(true) atau onIzinNotifikasiDitolak().
 */
class ProfilViewModel(
    private val repository: TbCareRepository,
    private val penjadwal: PenjadwalPengingat,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val peran = repository.peranAktif()
            val nama = repository.namaPengguna()
            val aktif = penjadwal.aktif()
            _uiState.update { it.copy(peran = peran, pengingatAktif = aktif) }
            repository.pantauPasien(repository.idPasienAktif()).collect { pasien ->
                _uiState.update { isiDariPasien(it, peran, nama, pasien) }
            }
        }
    }

    /** Fungsi murni: menyusun baris-baris profil dari data pasien (dipanggil di dalam update). */
    private fun isiDariPasien(s: ProfilUiState, peran: UserRole, nama: String, pasien: Patient?): ProfilUiState {
        val kontak = repository.ambilKontak()
        val dasar = s.copy(
            nama = nama.ifBlank { pasien?.name.orEmpty() },
            jamPengingat = pasien?.doseTime.orEmpty(),
            memuat = false,
        )
        return when (peran) {
            UserRole.PASIEN -> dasar.copy(
                subjudul = Teks(R.string.profil_id_tb, pasien?.tbId.orEmpty()),
                dataPengobatan = listOfNotNull(
                    pasien?.let { BarisProfil(R.string.profil_fase, teksMentah(it.phase.label)) },
                    pasien?.let { BarisProfil(R.string.profil_regimen, teksMentah(it.regimen)) },
                    pasien?.let { BarisProfil(R.string.profil_jam_minum, Teks(R.string.profil_jam_wib, it.doseTime)) },
                    pasien?.let { BarisProfil(R.string.profil_faskes, teksMentah(it.puskesmas)) },
                    pasien?.let { BarisProfil(R.string.profil_pmo, teksMentah(it.pmoName)) },
                ),
                kontak = listOfNotNull(
                    pasien?.let { BarisProfil(R.string.profil_nomor_hp, teksMentah(it.phone)) },
                    pasien?.let { p -> p.address.takeIf { it.isNotBlank() }?.let { BarisProfil(R.string.profil_alamat, teksMentah(it)) } },
                ),
            )
            UserRole.PMO -> dasar.copy(
                subjudul = Teks(R.string.profil_pmo_untuk, pasien?.name.orEmpty()),
                kontak = listOf(
                    BarisProfil(R.string.profil_nomor_hp, teksMentah(kontak.firstOrNull()?.phone.orEmpty())),
                    BarisProfil(R.string.profil_hubungan, Teks(R.string.profil_keluarga)),
                ),
            )
            UserRole.PETUGAS -> dasar.copy(
                subjudul = Teks(R.string.profil_petugas, PUSKESMAS),
                kontak = listOf(
                    BarisProfil(R.string.profil_telepon, teksMentah(kontak.getOrNull(1)?.phone.orEmpty())),
                    BarisProfil(R.string.profil_unit, teksMentah(PUSKESMAS)),
                ),
            )
        }
    }

    /** Dipanggil setelah izin notifikasi tersedia (atau tidak diperlukan), atau saat sakelar dimatikan. */
    fun onPengingatDiubah(aktif: Boolean) {
        val s = _uiState.value
        _uiState.update { it.copy(pengingatAktif = aktif, peringatanIzin = null) }
        if (s.peran != UserRole.PASIEN) return
        viewModelScope.launch {
            if (aktif && s.jamPengingat.isNotBlank()) penjadwal.jadwalkan(s.jamPengingat)
            if (!aktif) penjadwal.batalkan()
        }
    }

    /**
     * Pasien menolak izin notifikasi. Alarm tidak dinyalakan (tanpa notifikasi alarm tidak berguna),
     * tetapi aplikasi tetap bisa dipakai. [permanen] = Android tidak akan menampilkan dialog izin lagi,
     * jadi layar menawarkan jalan ke Pengaturan.
     */
    fun onIzinNotifikasiDitolak(permanen: Boolean) {
        _uiState.update {
            it.copy(
                pengingatAktif = false,
                peringatanIzin = if (permanen) PeringatanIzin.DITOLAK_PERMANEN else PeringatanIzin.DITOLAK,
            )
        }
    }

    fun onNotifikasiPentingDiubah(aktif: Boolean) {
        _uiState.update { it.copy(notifikasiPentingAktif = aktif) }
    }

    /** Menghapus sesi tersimpan dan mematikan alarm milik pengguna ini. */
    fun keluar() {
        viewModelScope.launch {
            penjadwal.batalkan()
            repository.keluar()
            _uiState.update { it.copy(sudahKeluar = true) }
        }
    }

    companion object {
        /** Nama faskes demo (satu puskesmas untuk semua akun petugas). */
        private const val PUSKESMAS = "Puskesmas Melati"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfilViewModel(repositoryTbCare(), penjadwalPengingat()) }
        }
    }
}

class EdukasiViewModel(repository: TbCareRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(EdukasiUiState(repository.ambilTopikEdukasi()))
    val uiState: StateFlow<EdukasiUiState> = _uiState.asStateFlow()

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { EdukasiViewModel(repositoryTbCare()) }
        }
    }
}
