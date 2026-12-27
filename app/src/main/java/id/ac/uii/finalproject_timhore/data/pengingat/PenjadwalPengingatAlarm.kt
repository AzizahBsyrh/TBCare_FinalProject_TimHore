package id.ac.uii.finalproject_timhore.data.pengingat

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Alarm harian dengan AlarmManager. Setelah berbunyi, PengingatReceiver menjadwalkan hari berikutnya.
 * Status (aktif & jam) disimpan di DataStore (PengaturanPengingat) agar alarm bisa dipasang ulang
 * setelah HP dinyalakan ulang.
 *
 * Mengapa AlarmManager, bukan WorkManager? Modul sesi 23: WorkManager menjamin pekerjaan selesai,
 * tetapi tidak menjamin WAKTUNYA. Pengingat minum obat harus berbunyi pada jam yang dipilih pasien.
 */
class PenjadwalPengingatAlarm(context: Context) : PenjadwalPengingat {

    private val appContext = context.applicationContext
    private val pengaturan = PengaturanPengingat(appContext)
    private val alarmManager = appContext.getSystemService(AlarmManager::class.java)

    override suspend fun aktif(): Boolean = pengaturan.ambil().aktif

    /** Status tersimpan, dipakai receiver untuk menjadwalkan besok atau setelah HP menyala. */
    suspend fun statusTersimpan(): StatusPengingat = pengaturan.ambil()

    override suspend fun jadwalkan(jam: String) {
        pengaturan.simpan(aktif = true, jam = jam)
        pasangAlarm(jam)
    }

    override suspend fun batalkan() {
        pengaturan.simpan(aktif = false)
        alarmManager.cancel(intentAlarm())
    }

    /** Memasang alarm berikutnya pada jam itu (hari ini bila belum lewat, selain itu besok). */
    fun pasangAlarm(jam: String) {
        val waktu = waktuBerikutnya(jam, System.currentTimeMillis())
        val intent = intentAlarm()
        val bolehTepat = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (bolehTepat) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, waktu, intent)
        } else {
            // Tanpa izin alarm tepat, Android boleh menggeser beberapa menit. Masih cukup untuk pengingat.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, waktu, intent)
        }
    }

    private fun intentAlarm(): PendingIntent = PendingIntent.getBroadcast(
        appContext,
        KODE_ALARM,
        Intent(appContext, PengingatReceiver::class.java).setAction(PengingatReceiver.AKSI_ALARM),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    companion object {
        private const val KODE_ALARM = 1001

        /** Epoch millis untuk jam "HH.mm" berikutnya setelah [sekarang]. Fungsi murni, mudah diuji. */
        fun waktuBerikutnya(jam: String, sekarang: Long): Long {
            val (j, m) = jam.split('.', ':').map { it.trim().toIntOrNull() ?: 0 } + listOf(0, 0)
            val kalender = Calendar.getInstance().apply {
                timeInMillis = sekarang
                set(Calendar.HOUR_OF_DAY, j)
                set(Calendar.MINUTE, m)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (kalender.timeInMillis <= sekarang) kalender.add(Calendar.DAY_OF_MONTH, 1)
            return kalender.timeInMillis
        }
    }
}
