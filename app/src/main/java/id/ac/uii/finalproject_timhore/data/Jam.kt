package id.ac.uii.finalproject_timhore.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/*
 * Fungsi bantu tanggal & jam. Semua tanggal disimpan sebagai teks "yyyy-MM-dd" dan jam sebagai "HH.mm",
 * sehingga mudah dibandingkan, disimpan di Room, dan dikirim ke Supabase.
 * Memakai Calendar/SimpleDateFormat karena minSdk 24 (java.time baru ada di API 26).
 */

private val lokalId: Locale = Locale.forLanguageTag("id")
private const val SATU_HARI = 24L * 60 * 60 * 1000

private fun formatTanggal() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

/** Jam sekarang dalam format "HH.mm". Dipisah agar ViewModel bisa diuji dengan jam palsu. */
fun jamSekarang(): String = SimpleDateFormat("HH.mm", lokalId).format(Date())

/** Tanggal hari ini, "yyyy-MM-dd". */
fun tanggalHariIni(): String = formatTanggal().format(Date())

/** Tanggal [hari] hari setelah (positif) atau sebelum (negatif) [tanggal]. */
fun geserTanggal(tanggal: String, hari: Int): String {
    val kalender = Calendar.getInstance()
    kalender.time = formatTanggal().parse(tanggal) ?: Date()
    kalender.add(Calendar.DAY_OF_MONTH, hari)
    return formatTanggal().format(kalender.time)
}

/** Selisih hari dari [dari] sampai [sampai]. Contoh: kemarin -> hari ini = 1. */
fun selisihHari(dari: String, sampai: String): Int {
    val a = formatTanggal().parse(dari)?.time ?: return 0
    val b = formatTanggal().parse(sampai)?.time ?: return 0
    // Dibulatkan agar pergantian jam musim panas (bila ada) tidak menggeser hasil.
    return Math.round((b - a).toDouble() / SATU_HARI).toInt()
}

private val namaHariPendek = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

/** "Sen", "Sel", ... untuk tanggal yyyy-MM-dd. */
fun namaHari(tanggal: String): String {
    val kalender = Calendar.getInstance()
    kalender.time = formatTanggal().parse(tanggal) ?: Date()
    return namaHariPendek[kalender.get(Calendar.DAY_OF_WEEK) - 1]
}

/** "08.30" dari epoch millis. */
fun labelJam(millis: Long): String = SimpleDateFormat("HH.mm", lokalId).format(Date(millis))

/** "Hari ini, 08.30", "Kemarin, 19.45", "3 hari lalu", atau "12 Des". */
fun labelWaktu(millis: Long, sekarang: Long = System.currentTimeMillis()): String {
    val tanggal = formatTanggal().format(Date(millis))
    val hariIni = formatTanggal().format(Date(sekarang))
    return when (val selisih = selisihHari(tanggal, hariIni)) {
        0 -> "Hari ini, ${labelJam(millis)}"
        1 -> "Kemarin, ${labelJam(millis)}"
        in 2..6 -> "$selisih hari lalu"
        else -> SimpleDateFormat("d MMM", lokalId).format(Date(millis))
    }
}

/** Id unik untuk baris baru yang dibuat di HP (tidak bentrok antar-perangkat). */
fun idBaru(awalan: String): String = awalan + "-" + java.util.UUID.randomUUID().toString().replace("-", "")
