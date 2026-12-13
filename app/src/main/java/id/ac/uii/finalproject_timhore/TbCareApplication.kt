package id.ac.uii.finalproject_timhore

import android.app.Application
import id.ac.uii.finalproject_timhore.data.AppContainer
import id.ac.uii.finalproject_timhore.data.AppContainerMemori

/** Lapisan aplikasi: pemilik AppContainer, didaftarkan di AndroidManifest (android:name). */
class TbCareApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainerMemori()
    }
}
