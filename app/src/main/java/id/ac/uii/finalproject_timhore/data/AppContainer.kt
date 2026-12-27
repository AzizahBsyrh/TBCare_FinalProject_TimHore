package id.ac.uii.finalproject_timhore.data

import android.content.Context
import id.ac.uii.finalproject_timhore.data.lokal.SumberLokalRoom
import id.ac.uii.finalproject_timhore.data.lokal.TbCareDatabase
import id.ac.uii.finalproject_timhore.data.pengingat.PenjadwalPengingat
import id.ac.uii.finalproject_timhore.data.pengingat.PenjadwalPengingatAlarm
import id.ac.uii.finalproject_timhore.data.pengingat.PenjadwalPengingatPalsu
import id.ac.uii.finalproject_timhore.data.remote.SumberJauhRetrofit
import id.ac.uii.finalproject_timhore.data.remote.SupabaseApi
import id.ac.uii.finalproject_timhore.data.sinkron.PenjadwalSinkron
import id.ac.uii.finalproject_timhore.data.sinkron.PenjadwalSinkronPalsu
import id.ac.uii.finalproject_timhore.data.sinkron.PenjadwalSinkronWorkManager

/**
 * Tempat dependensi dibuat satu kali untuk seluruh aplikasi (manual dependency injection, materi sesi 19).
 * Hanya berkas ini yang mengenal kelas konkret (SumberLokalRoom, SumberJauhRetrofit, AlarmManager,
 * WorkManager); repository hanya menerima interface SumberLokal & SumberJauh.
 * Semua ViewModel dan SinkronWorker menerima repository yang SAMA.
 */
interface AppContainer {
    val repository: TbCareRepository
    val penjadwalPengingat: PenjadwalPengingat
    val penjadwalSinkron: PenjadwalSinkron
}

/** Container aplikasi sungguhan: Room + Supabase + AlarmManager + WorkManager. */
class AppContainerRoom(context: Context) : AppContainer {
    private val appContext = context.applicationContext

    /** by lazy = dibuat saat pertama dipakai, dan hanya sekali (satu database untuk seluruh aplikasi). */
    private val database: TbCareDatabase by lazy { TbCareDatabase.buat(appContext) }

    override val penjadwalSinkron: PenjadwalSinkron by lazy { PenjadwalSinkronWorkManager(appContext) }

    override val repository: TbCareRepository by lazy {
        TbCareRepositoryRoom(
            lokal = SumberLokalRoom(database),
            jauh = SumberJauhRetrofit(SupabaseApi.buat()),
            penjadwalSinkron = penjadwalSinkron,
        )
    }

    override val penjadwalPengingat: PenjadwalPengingat by lazy { PenjadwalPengingatAlarm(appContext) }
}

/** Container data di memori (tanpa server) untuk percobaan atau uji instrumentasi. */
class AppContainerMemori : AppContainer {
    override val repository: TbCareRepository by lazy { TbCareRepositoryMemori(sesiAwal = null) }
    override val penjadwalPengingat: PenjadwalPengingat by lazy { PenjadwalPengingatPalsu() }
    override val penjadwalSinkron: PenjadwalSinkron by lazy { PenjadwalSinkronPalsu() }
}
