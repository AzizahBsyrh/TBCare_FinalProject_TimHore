package id.ac.uii.finalproject_timhore.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Satu skala jarak untuk seluruh aplikasi (materi P11 UI/UX).
 * Hanya kelipatan empat; angka jarak tidak ditulis langsung di layar.
 */
object Jarak {
    /** Di dalam satu kelompok, mis. judul dan subjudul. */
    val rapat = 4.dp
    /** Antarunsur yang berdekatan, mis. ikon dan teks. */
    val kecil = 8.dp
    /** Padding di dalam kartu, jarak antarkelompok. */
    val sedang = 16.dp
    /** Pemisah bagian besar. */
    val besar = 24.dp
    /** Pemisah bagian sangat besar / layar kosong. */
    val sangatBesar = 32.dp
}

/** Ukuran komponen (bukan jarak). */
object Ukuran {
    /** Target sentuh minimal 48 dp (aksesibilitas). */
    val targetSentuh = 48.dp
    val ikonKecil = 16.dp
    val ikon = 24.dp
    val avatarKecil = 32.dp
    val avatar = 44.dp
    val avatarBesar = 64.dp
    val logo = 40.dp
    val logoBesar = 96.dp
    /** Lebar maksimum isi agar baris teks tidak terlalu panjang di layar lebar. */
    val lebarIsiMaks = 720.dp
}

/**
 * Durasi animasi (materi sesi 25): perubahan kecil cukup 150–300 ms.
 * Semua animasi memakai angka dari sini agar terasa seragam.
 */
object Gerak {
    /** Muncul/hilang, ganti keadaan layar. */
    const val singkat = 200
    /** Perubahan warna atau ukuran yang ingin diperhatikan pengguna. */
    const val sedang = 300
}
