package id.ac.uii.finalproject_timhore.data

/*
 * Model data TBCare.
 * Semua properti memakai val: satu objek tidak pernah diubah isinya,
 * perubahan selalu lewat copy() (materi P4 Data Class & P15 MVVM).
 */

/** Peran pengguna sesuai laporan: Pasien TBC, PMO/Keluarga, Petugas Puskesmas. */
enum class UserRole(val label: String, val description: String) {
    PASIEN("Pasien TBC", "Konfirmasi minum obat & catat gejala"),
    PMO("PMO / Keluarga", "Pantau pasien & kirim semangat"),
    PETUGAS("Petugas Puskesmas", "Pantau kepatuhan banyak pasien"),
}

enum class TreatmentPhase(val label: String) {
    INTENSIF("Fase Intensif"),
    LANJUTAN("Fase Lanjutan"),
}

/** Urutan enum dipakai untuk mengurutkan: RENDAH < SEDANG < TINGGI. */
enum class RiskLevel(val label: String) {
    RENDAH("Risiko Rendah"),
    SEDANG("Risiko Sedang"),
    TINGGI("Risiko Tinggi"),
}

enum class DoseStatus { DIMINUM, TERLEWAT, MENUNGGU }

/** Urutan enum dipakai untuk mencari gejala terparah: WAJAR < PANTAU < BAHAYA. */
enum class SymptomSeverity(val label: String) {
    WAJAR("Wajar / Ringan"),
    PANTAU("Perlu Dipantau"),
    BAHAYA("Segera ke Faskes"),
}

data class Patient(
    val id: String,
    val name: String,
    val tbId: String,
    val age: Int,
    val gender: String,
    val phone: String,
    val address: String,
    val puskesmas: String,
    val phase: TreatmentPhase,
    val treatmentDay: Int,
    val totalDays: Int = 180,
    val regimen: String,
    val doseTime: String,
    val pillStockDays: Int,
    val takenLast7: Int,
    val adherencePercent: Int,
    val missedDoses: Int,
    val streakDays: Int,
    val lastSymptom: String,
    val risk: RiskLevel,
    val pmoName: String,
    val needsContact: Boolean = false,
) {
    /** Nilai turunan: dihitung, tidak disimpan. */
    val progress: Float get() = treatmentDay.toFloat() / totalDays
    val progressPercent: Int get() = (progress * 100).toInt()
    val sisaHari: Int get() = totalDays - treatmentDay
    val stokMenipis: Boolean get() = pillStockDays <= 5
}

/** Extension function (materi P4): nama depan untuk sapaan. */
val Patient.namaDepan: String get() = name.substringBefore(" ")

data class DayDose(
    val dayLabel: String,
    val time: String?,
    val status: DoseStatus,
)

data class SymptomOption(
    val id: String,
    val name: String,
    val description: String,
    val severity: SymptomSeverity,
    val tip: String,
)

data class SymptomReport(
    val id: String,
    val patientId: String,
    /** Waktu dibuat (epoch millis). Label tanggal adalah nilai turunan. */
    val dibuat: Long,
    val symptoms: List<String>,
    val note: String,
    val severity: SymptomSeverity,
) {
    val dateLabel: String get() = labelWaktu(dibuat)
}

data class ChatMessage(
    val id: String,
    val patientId: String,
    val senderName: String,
    val senderRole: UserRole,
    val text: String,
    val dibuat: Long,
) {
    val time: String get() = labelJam(dibuat)
}

enum class NotificationType { DOSIS, GEJALA, PESAN, SISTEM }

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val dibuat: Long,
    val type: NotificationType,
    val forRole: UserRole,
    val patientId: String? = null,
    val isRead: Boolean = false,
) {
    val time: String get() = labelWaktu(dibuat)
}

/**
 * Data pasien yang DISIMPAN (di Room dan Supabase).
 * Patient di atas adalah hasil olahan: hari ke-, fase, kepatuhan, dan risiko dihitung dari
 * ProfilPasien + catatan dosis (lihat Kepatuhan.kt), jadi tidak mungkin saling bertentangan.
 */
data class ProfilPasien(
    val id: String,
    val name: String,
    val tbId: String,
    val age: Int,
    val gender: String,
    val phone: String,
    val address: String,
    val puskesmas: String,
    /** Tanggal mulai pengobatan, format yyyy-MM-dd. */
    val tanggalMulai: String,
    val totalDays: Int = 180,
    val regimen: String,
    val doseTime: String,
    val pillStockDays: Int,
    val lastSymptom: String,
    val pmoName: String,
    val needsContact: Boolean = false,
)

/** Satu dosis yang sudah diminum. Hari tanpa catatan dianggap terlewat. */
data class CatatanDosis(
    val id: String,
    val pasienId: String,
    /** yyyy-MM-dd */
    val tanggal: String,
    /** HH.mm */
    val jam: String,
    val adaFoto: Boolean = false,
)

/** Dosis hari ini milik satu pasien: jam minum + lokasi foto blister (bila ada, hanya di HP ini). */
data class DosisHariIni(
    val jam: String,
    val fotoBlister: String? = null,
)

/** Pengguna yang sedang masuk. pasienId null untuk petugas. */
data class Sesi(
    val akunId: String,
    val peran: UserRole,
    val nama: String,
    val pasienId: String?,
)

data class Contact(
    val name: String,
    val role: String,
    val phone: String,
)

data class TopikEdukasi(
    val judul: String,
    val isi: String,
)
