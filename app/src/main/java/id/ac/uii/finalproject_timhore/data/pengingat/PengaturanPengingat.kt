package id.ac.uii.finalproject_timhore.data.pengingat

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Satu DataStore untuk seluruh aplikasi (delegasi di tingkat atas menjamin hanya satu instance).
 * Isi lama dari SharedPreferences "pengingat_obat" (versi sebelumnya) dipindahkan otomatis sekali.
 */
private val Context.dataStorePengingat: DataStore<Preferences> by preferencesDataStore(
    name = "pengingat",
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, "pengingat_obat")) },
)

/** Status pengingat yang tersimpan. jam null = belum pernah diatur. */
data class StatusPengingat(val aktif: Boolean = false, val jam: String? = null)

/**
 * Pengaturan kecil pengingat minum obat, disimpan dengan DataStore (materi sesi 21):
 * dua nilai sederhana, jadi tidak perlu tabel Room. Baca lewat Flow, tulis lewat suspend edit
 * yang atomik dan aman bila aplikasi tertutup di tengah jalan.
 */
class PengaturanPengingat(context: Context) {

    private val dataStore = context.applicationContext.dataStorePengingat

    val status: Flow<StatusPengingat> = dataStore.data.map { pref ->
        StatusPengingat(aktif = pref[KUNCI_AKTIF] ?: false, jam = pref[KUNCI_JAM])
    }

    suspend fun ambil(): StatusPengingat = status.first()

    suspend fun simpan(aktif: Boolean, jam: String? = null) {
        dataStore.edit { pref ->
            pref[KUNCI_AKTIF] = aktif
            if (jam != null) pref[KUNCI_JAM] = jam
        }
    }

    private companion object {
        // Nama kunci sama dengan versi SharedPreferences agar migrasinya langsung terbaca.
        val KUNCI_AKTIF = booleanPreferencesKey("aktif")
        val KUNCI_JAM = stringPreferencesKey("jam")
    }
}
