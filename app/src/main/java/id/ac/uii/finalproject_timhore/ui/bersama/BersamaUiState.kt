package id.ac.uii.finalproject_timhore.ui.bersama

import androidx.annotation.StringRes
import id.ac.uii.finalproject_timhore.R
import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.data.AppNotification
import id.ac.uii.finalproject_timhore.data.ChatMessage
import id.ac.uii.finalproject_timhore.data.Patient
import id.ac.uii.finalproject_timhore.data.TopikEdukasi
import id.ac.uii.finalproject_timhore.data.UserRole

/** Keadaan layar percakapan pasien–PMO–petugas. */
data class ChatUiState(
    val pasien: Patient? = null,
    val peranSaya: UserRole = UserRole.PASIEN,
    val pesan: List<ChatMessage> = emptyList(),
    val template: List<String> = emptyList(),
    val draf: String = "",
    val memuat: Boolean = true,
    val pesanGagal: Teks? = null,
) {
    val drafTerlaluPanjang: Boolean get() = draf.length > MAKS_PESAN
    val bisaKirim: Boolean get() = draf.isNotBlank() && !drafTerlaluPanjang
    /** Template cepat hanya untuk PMO & petugas. */
    val tampilkanTemplate: Boolean get() = peranSaya != UserRole.PASIEN

    companion object {
        const val MAKS_PESAN = 500
    }
}

data class NotifikasiUiState(
    val daftar: List<AppNotification> = emptyList(),
    val memuat: Boolean = true,
    val pesanGagal: Teks? = null,
) {
    val jumlahBelumDibaca: Int get() = daftar.count { !it.isRead }
}

/** Satu baris info label-nilai di halaman profil. */
data class BarisProfil(@StringRes val label: Int, val nilai: Teks)

/** Alasan alarm tidak bisa dinyalakan karena izin notifikasi ditolak (materi sesi 22). */
enum class PeringatanIzin { DITOLAK, DITOLAK_PERMANEN }

data class ProfilUiState(
    val peran: UserRole = UserRole.PASIEN,
    val nama: String = "",
    val subjudul: Teks? = null,
    val dataPengobatan: List<BarisProfil> = emptyList(),
    val kontak: List<BarisProfil> = emptyList(),
    val pengingatAktif: Boolean = false,
    /** Jam alarm pengingat (jam minum obat pasien). */
    val jamPengingat: String = "",
    val notifikasiPentingAktif: Boolean = true,
    /** Diisi bila pasien menolak izin notifikasi saat menyalakan pengingat. */
    val peringatanIzin: PeringatanIzin? = null,
    val memuat: Boolean = true,
    /** true setelah sesi dihapus; lapisan navigasi lalu kembali ke layar Masuk. */
    val sudahKeluar: Boolean = false,
) {
    @get:StringRes
    val judulPengingat: Int
        get() = if (peran == UserRole.PASIEN) R.string.pengingat_judul_pasien else R.string.pengingat_judul_lain
    val keteranganPengingat: Teks?
        get() = if (peran == UserRole.PASIEN && jamPengingat.isNotBlank()) Teks(R.string.pengingat_keterangan, jamPengingat) else null
    val teksPeringatanIzin: Teks?
        get() = when (peringatanIzin) {
            PeringatanIzin.DITOLAK -> Teks(R.string.izin_ditolak)
            PeringatanIzin.DITOLAK_PERMANEN -> Teks(R.string.izin_ditolak_permanen)
            null -> null
        }
    /** Tombol "Buka Pengaturan" hanya bila Android tidak mau menampilkan dialog izin lagi. */
    val tampilkanTombolPengaturan: Boolean get() = peringatanIzin == PeringatanIzin.DITOLAK_PERMANEN
    @get:StringRes
    val judulNotifikasiPenting: Int
        get() = if (peran == UserRole.PASIEN) R.string.notif_penting_pasien else R.string.notif_penting_lain
}

data class EdukasiUiState(val topik: List<TopikEdukasi> = emptyList())
