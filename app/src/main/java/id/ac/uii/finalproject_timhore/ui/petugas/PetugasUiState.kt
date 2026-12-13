package id.ac.uii.finalproject_timhore.ui.petugas

import id.ac.uii.finalproject_timhore.data.DayDose
import id.ac.uii.finalproject_timhore.data.Patient
import id.ac.uii.finalproject_timhore.data.RiskLevel
import id.ac.uii.finalproject_timhore.data.SymptomReport
import id.ac.uii.finalproject_timhore.data.SymptomSeverity

/** Pilihan saringan daftar pasien. Setiap pilihan membawa aturannya sendiri (lambda, materi P5). */
enum class SaringanPasien(val label: String, val cocok: (Patient) -> Boolean) {
    SEMUA("Semua", { true }),
    TINGGI("Risiko Tinggi", { it.risk == RiskLevel.TINGGI }),
    SEDANG("Risiko Sedang", { it.risk == RiskLevel.SEDANG }),
    RENDAH("Risiko Rendah", { it.risk == RiskLevel.RENDAH }),
    HUBUNGI("Perlu Dihubungi", { it.needsContact }),
}

/** Keadaan Daftar Pasien. pasienTampil adalah nilai TURUNAN, tidak disimpan (materi P15). */
data class DaftarPasienUiState(
    val semuaPasien: List<Patient> = emptyList(),
    val kataKunci: String = "",
    val saringan: SaringanPasien = SaringanPasien.SEMUA,
    val tampilanPetak: Boolean = false,
) {
    val pasienTampil: List<Patient>
        get() = semuaPasien
            .filter { it.name.contains(kataKunci.trim(), ignoreCase = true) || it.tbId.contains(kataKunci.trim(), ignoreCase = true) }
            .filter(saringan.cocok)
            .sortedWith(compareByDescending<Patient> { it.risk }.thenBy { it.adherencePercent })

    val jumlahBerisikoTinggi: Int get() = semuaPasien.count { it.risk == RiskLevel.TINGGI }
    val jumlahPerluDihubungi: Int get() = semuaPasien.count { it.needsContact }
}

/** Satu laporan gejala lengkap dengan pasiennya. */
data class LaporanPasien(val laporan: SymptomReport, val pasien: Patient)

data class KeluhanUiState(
    val daftar: List<LaporanPasien> = emptyList(),
) {
    /** Gejala berbahaya selalu di atas. */
    val daftarUrut: List<LaporanPasien> get() = daftar.sortedByDescending { it.laporan.severity }
    val jumlahBahaya: Int get() = daftar.count { it.laporan.severity == SymptomSeverity.BAHAYA }
}

data class DetailPasienUiState(
    val pasien: Patient? = null,
    val mingguan: List<DayDose> = emptyList(),
    val laporan: List<SymptomReport> = emptyList(),
    val pesanInfo: String? = null,
)
