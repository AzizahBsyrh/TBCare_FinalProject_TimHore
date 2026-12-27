package id.ac.uii.finalproject_timhore.data.sinkron

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

/**
 * Penjadwal sungguhan dengan WorkManager (materi sesi 23).
 * WorkManager menjamin pekerjaan tetap berjalan walau aplikasi ditutup atau HP dinyalakan ulang,
 * tetapi tidak menjamin waktunya; cocok untuk mengirim data, tidak untuk alarm minum obat.
 */
class PenjadwalSinkronWorkManager(context: Context) : PenjadwalSinkron {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    /** Hanya berjalan saat ada internet, agar tidak "jalan, gagal, ulangi" tanpa guna. */
    private val syaratJaringan = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    override fun kirimTertunda() {
        val permintaan = OneTimeWorkRequestBuilder<SinkronWorker>()
            .setConstraints(syaratJaringan)
            .setInputData(workDataOf(SinkronWorker.KUNCI_TARIK to false))
            .build()
        // APPEND_OR_REPLACE: tulisan baru saat pengiriman sedang berjalan diantrekan di belakangnya,
        // sehingga baris yang ditulis belakangan tidak terlewat.
        workManager.enqueueUniqueWork(NAMA_KIRIM, ExistingWorkPolicy.APPEND_OR_REPLACE, permintaan)
    }

    override fun jadwalkanBerkala() {
        val permintaan = PeriodicWorkRequestBuilder<SinkronWorker>(15, TimeUnit.MINUTES) // minimum WorkManager
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .setInputData(workDataOf(SinkronWorker.KUNCI_TARIK to true))
            .build()
        // KEEP: aplikasi sering dibuka; REPLACE akan mengulang jadwal terus sehingga tidak pernah jalan.
        workManager.enqueueUniquePeriodicWork(NAMA_BERKALA, ExistingPeriodicWorkPolicy.KEEP, permintaan)
    }

    override fun hentikanBerkala() {
        workManager.cancelUniqueWork(NAMA_BERKALA)
    }

    private companion object {
        const val NAMA_KIRIM = "tbcare_kirim_tertunda"
        const val NAMA_BERKALA = "tbcare_sinkron_berkala"
    }
}
