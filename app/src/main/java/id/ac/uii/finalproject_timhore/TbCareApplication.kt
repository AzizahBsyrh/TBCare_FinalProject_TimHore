package id.ac.uii.finalproject_timhore

import android.app.Application
import id.ac.uii.finalproject_timhore.data.AppContainer
import id.ac.uii.finalproject_timhore.data.AppContainerRoom
import id.ac.uii.finalproject_timhore.data.pengingat.PengingatReceiver

/** Lapisan aplikasi: pemilik AppContainer, didaftarkan di AndroidManifest (android:name). */
class TbCareApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainerRoom(this)
        PengingatReceiver.buatKanal(this)
        // Data yang dicatat saat offline sebelum aplikasi ditutup tetap dikirim begitu ada internet.
        container.penjadwalSinkron.kirimTertunda()
    }
}
