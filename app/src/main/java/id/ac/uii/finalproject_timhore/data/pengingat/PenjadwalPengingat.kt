package id.ac.uii.finalproject_timhore.data.pengingat

/**
 * Kontrak alarm pengingat minum obat (F-01). ViewModel hanya mengenal interface ini,
 * sehingga bisa diuji dengan versi palsu tanpa AlarmManager dan DataStore.
 * Fungsinya suspend karena status pengingat disimpan di DataStore (materi sesi 21).
 */
interface PenjadwalPengingat {
    /** Apakah pengingat sedang aktif. */
    suspend fun aktif(): Boolean

    /** Menyalakan alarm harian pada [jam] ("HH.mm"). */
    suspend fun jadwalkan(jam: String)

    /** Mematikan alarm. */
    suspend fun batalkan()
}

/** Versi tanpa alarm untuk unit test dan preview. */
class PenjadwalPengingatPalsu(aktifAwal: String? = null) : PenjadwalPengingat {
    var jamTerjadwal: String? = aktifAwal
        private set

    override suspend fun aktif(): Boolean = jamTerjadwal != null
    override suspend fun jadwalkan(jam: String) {
        jamTerjadwal = jam
    }
    override suspend fun batalkan() {
        jamTerjadwal = null
    }
}
