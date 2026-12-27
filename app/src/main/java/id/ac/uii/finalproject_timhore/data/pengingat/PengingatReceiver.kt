package id.ac.uii.finalproject_timhore.data.pengingat

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import id.ac.uii.finalproject_timhore.MainActivity
import id.ac.uii.finalproject_timhore.R
import id.ac.uii.finalproject_timhore.TbCareApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Menerima alarm harian dan siaran "HP selesai dinyalakan".
 *  - AKSI_ALARM: tampilkan notifikasi bila pasien belum minum obat hari ini, lalu jadwalkan besok.
 *  - BOOT_COMPLETED: alarm hilang saat HP mati, jadi dipasang ulang bila pengingat aktif.
 */
class PengingatReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Status pengingat dibaca dari DataStore (suspend), jadi dikerjakan di coroutine.
        // goAsync() memberi waktu sampai hasil.finish() dipanggil.
        val hasil = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                tangani(context, intent.action)
            } finally {
                hasil.finish()
            }
        }
    }

    private suspend fun tangani(context: Context, aksi: String?) {
        val penjadwal = PenjadwalPengingatAlarm(context)
        val status = penjadwal.statusTersimpan()
        val jam = status.jam
        if (!status.aktif || jam == null) return

        when (aksi) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> penjadwal.pasangAlarm(jam)
            AKSI_ALARM -> {
                penjadwal.pasangAlarm(jam) // jadwal besok
                val repository = (context.applicationContext as TbCareApplication).container.repository
                val sesi = repository.sesiAktif()
                if (sesi?.pasienId != null && !repository.sudahMinumHariIni()) {
                    tampilkanNotifikasi(context, jam)
                }
            }
        }
    }

    companion object {
        const val AKSI_ALARM = "id.ac.uii.finalproject_timhore.PENGINGAT_OBAT"
        const val ID_KANAL = "pengingat_obat"
        private const val ID_NOTIFIKASI = 7

        /** Kanal notifikasi wajib ada sejak Android 8. Dipanggil sekali dari TbCareApplication. */
        fun buatKanal(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val kanal = NotificationChannel(ID_KANAL, "Pengingat minum obat", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Alarm harian sesuai jam minum obat TBC" }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(kanal)
        }

        fun tampilkanNotifikasi(context: Context, jam: String) {
            val izinAda = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!izinAda) return
            val buka = PendingIntent.getActivity(
                context, 0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE,
            )
            val notifikasi = NotificationCompat.Builder(context, ID_KANAL)
                .setSmallIcon(R.drawable.ic_stat_obat)
                .setContentTitle("Waktunya minum obat 💊")
                .setContentText("Jadwal OAT pukul $jam. Setelah minum, konfirmasi di TBCare ya.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(buka)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(context).notify(ID_NOTIFIKASI, notifikasi)
        }
    }
}
