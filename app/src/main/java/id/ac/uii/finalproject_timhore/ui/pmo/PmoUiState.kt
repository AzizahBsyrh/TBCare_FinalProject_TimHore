package id.ac.uii.finalproject_timhore.ui.pmo

import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.data.DayDose
import id.ac.uii.finalproject_timhore.data.DoseStatus
import id.ac.uii.finalproject_timhore.data.Patient
import id.ac.uii.finalproject_timhore.data.SymptomReport

/** Keadaan Dashboard PMO. */
data class DashboardPmoUiState(
    val pasien: Patient? = null,
    val mingguan: List<DayDose> = emptyList(),
    val laporanTerbaru: SymptomReport? = null,
    val template: List<String> = emptyList(),
    val pesanInfo: Teks? = null,
    val memuat: Boolean = true,
    val pesanGagal: Teks? = null,
) {
    val jumlahMinumMinggu: Int get() = mingguan.count { it.status == DoseStatus.DIMINUM }
    val jumlahTerlewatMinggu: Int get() = mingguan.count { it.status == DoseStatus.TERLEWAT }
    val persenMinggu: Int get() = if (mingguan.isEmpty()) 0 else jumlahMinumMinggu * 100 / mingguan.size
    /** Hari terlewat pertama minggu ini, untuk kalimat peringatan. */
    val hariTerlewat: String? get() = mingguan.firstOrNull { it.status == DoseStatus.TERLEWAT }?.dayLabel
    val sudahMinumHariIni: Boolean get() = mingguan.lastOrNull()?.status == DoseStatus.DIMINUM
}
