package id.ac.uii.finalproject_timhore.ui.pasien

import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.data.Contact
import id.ac.uii.finalproject_timhore.data.DayDose
import id.ac.uii.finalproject_timhore.data.DoseStatus
import id.ac.uii.finalproject_timhore.data.Patient
import id.ac.uii.finalproject_timhore.data.SymptomOption
import id.ac.uii.finalproject_timhore.data.SymptomReport
import id.ac.uii.finalproject_timhore.data.SymptomSeverity

/** Dialog yang sedang terbuka di Beranda (null = tidak ada). */
enum class DialogBeranda { KONFIRMASI_MINUM, FOTO_BLISTER }

/** Keadaan layar Beranda pasien. */
data class BerandaUiState(
    val pasien: Patient? = null,
    val kontak: List<Contact> = emptyList(),
    val jamMinumHariIni: String? = null,
    /** Lokasi file foto blister hari ini (bukti minum), bila ada. */
    val fotoBlister: String? = null,
    val dialog: DialogBeranda? = null,
    val pesanInfo: Teks? = null,
    val memuat: Boolean = true,
    val pesanGagal: Teks? = null,
) {
    /** Nilai turunan: tidak disimpan terpisah agar tidak mungkin bertentangan dengan jamMinumHariIni. */
    val sudahMinum: Boolean get() = jamMinumHariIni != null
}

/** Keadaan layar Riwayat kepatuhan. */
data class RiwayatUiState(
    val pasien: Patient? = null,
    val mingguan: List<DayDose> = emptyList(),
    val bulanan: List<DoseStatus> = emptyList(),
    val memuat: Boolean = true,
    val pesanGagal: Teks? = null,
) {
    val jumlahDiminum: Int get() = bulanan.count { it == DoseStatus.DIMINUM }
    val jumlahTerlewat: Int get() = bulanan.count { it == DoseStatus.TERLEWAT }
    val persenMinggu: Int
        get() = if (mingguan.isEmpty()) 0 else mingguan.count { it.status == DoseStatus.DIMINUM } * 100 / mingguan.size
}

/**
 * Keadaan layar Catat Gejala.
 * terpilih dan catatan adalah DRAF; baru menjadi data setelah Kirim (materi P10 State Management).
 */
data class GejalaUiState(
    val pasien: Patient? = null,
    val opsi: List<SymptomOption> = emptyList(),
    val terpilih: Set<String> = emptySet(),
    val catatan: String = "",
    val riwayat: List<SymptomReport> = emptyList(),
    val pesanKesalahan: Teks? = null,
    val pesanInfo: Teks? = null,
    val memuat: Boolean = true,
    val sedangMengirim: Boolean = false,
    val pesanGagal: Teks? = null,
) {
    val jumlahTerpilih: Int get() = terpilih.size
    val adaGejalaBahaya: Boolean
        get() = opsi.any { it.id in terpilih && it.severity == SymptomSeverity.BAHAYA }
    val catatanTerlaluPanjang: Boolean get() = catatan.length > MAKS_CATATAN
    val penghitungCatatan: String get() = "${catatan.length}/$MAKS_CATATAN"
    val bisaKirim: Boolean get() = terpilih.isNotEmpty() && !catatanTerlaluPanjang && !sedangMengirim

    companion object {
        const val MAKS_CATATAN = 200
    }
}
