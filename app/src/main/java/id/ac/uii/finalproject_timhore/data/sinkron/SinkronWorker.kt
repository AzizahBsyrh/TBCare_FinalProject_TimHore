package id.ac.uii.finalproject_timhore.data.sinkron

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import id.ac.uii.finalproject_timhore.TbCareApplication
import java.io.IOException

/**
 * Pekerjaan latar belakang yang mengirim data tertunda ke Supabase (dan, untuk jadwal berkala,
 * menarik data terbaru). CoroutineWorker dipakai agar bisa memanggil fungsi suspend repository.
 *
 * Hasil (materi sesi 23):
 *  - success: selesai (penarikan data dilewati bila tidak ada pengguna yang masuk).
 *  - retry: jaringan putus (IOException). WorkManager yang mengulang dengan jeda bertahap;
 *    tidak ada perulangan di dalam doWork().
 *  - Kesalahan lain (mis. balasan server tidak bisa dibaca) tidak akan sembuh dengan diulang,
 *    jadi dibiarkan menjadi failure oleh WorkManager.
 */
class SinkronWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Repository yang SAMA dengan yang dipakai layar, diambil dari container aplikasi.
        val repository = (applicationContext as TbCareApplication).container.repository
        val tarik = inputData.getBoolean(KUNCI_TARIK, false)
        return try {
            if (tarik && repository.sesiAktif() != null) repository.sinkronkan() else repository.kirimTertunda()
            Result.success()
        } catch (e: IOException) {
            Result.retry()
        }
    }

    companion object {
        const val KUNCI_TARIK = "tarik_data"
    }
}
