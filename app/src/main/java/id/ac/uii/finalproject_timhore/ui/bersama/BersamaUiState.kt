package id.ac.uii.finalproject_timhore.ui.bersama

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
) {
    val jumlahBelumDibaca: Int get() = daftar.count { !it.isRead }
}

/** Satu baris info label-nilai di halaman profil. */
data class BarisProfil(val label: String, val nilai: String)

data class ProfilUiState(
    val peran: UserRole = UserRole.PASIEN,
    val nama: String = "",
    val subjudul: String = "",
    val dataPengobatan: List<BarisProfil> = emptyList(),
    val kontak: List<BarisProfil> = emptyList(),
    val pengingatAktif: Boolean = true,
    val notifikasiPentingAktif: Boolean = true,
) {
    val judulPengingat: String
        get() = if (peran == UserRole.PASIEN) "Alarm pengingat minum obat" else "Notifikasi dosis terlewat"
    val judulNotifikasiPenting: String
        get() = if (peran == UserRole.PASIEN) "Bagikan progres ke PMO" else "Notifikasi gejala berbahaya"
}

data class EdukasiUiState(val topik: List<TopikEdukasi> = emptyList())
