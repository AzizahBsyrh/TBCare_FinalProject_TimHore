package id.ac.uii.finalproject_timhore.data.lokal

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/*
 * DAO (Data Access Object): daftar perintah SQL yang boleh dijalankan pada tiap tabel (materi sesi 20).
 *  - Bacaan untuk layar mengembalikan Flow TANPA suspend. Room menjalankan ulang query itu sendiri
 *    (InvalidationTracker) setiap kali tabelnya berubah, jadi layar tidak perlu memuat ulang manual.
 *  - Tulisan dan bacaan sekali-ambil (dipakai saat menyimpan & sinkron) ditandai suspend,
 *    karena Room menolak menjalankannya di main thread.
 */

@Dao
interface PasienDao {
    @Query("SELECT * FROM pasien ORDER BY nama")
    fun pantauSemua(): Flow<List<PasienEntity>>

    @Query("SELECT * FROM pasien WHERE id = :id")
    fun pantau(id: String): Flow<PasienEntity?>

    @Query("SELECT * FROM pasien WHERE id = :id")
    suspend fun ambil(id: String): PasienEntity?

    @Query("SELECT * FROM pasien WHERE tersinkron = 0")
    suspend fun belumTersinkron(): List<PasienEntity>

    @Upsert
    suspend fun simpan(pasien: List<PasienEntity>)

    @Query("UPDATE pasien SET tersinkron = 1 WHERE id IN (:id)")
    suspend fun tandaiTersinkron(id: List<String>)

    @Query("DELETE FROM pasien WHERE tersinkron = 1")
    suspend fun hapusYangTersinkron()
}

@Dao
interface DosisDao {
    @Query("SELECT * FROM dosis")
    fun pantauSemua(): Flow<List<DosisEntity>>

    @Query("SELECT * FROM dosis WHERE pasienId = :pasienId")
    fun pantauMilik(pasienId: String): Flow<List<DosisEntity>>

    @Query("SELECT * FROM dosis WHERE pasienId = :pasienId AND tanggal = :tanggal")
    fun pantauHari(pasienId: String, tanggal: String): Flow<DosisEntity?>

    @Query("SELECT * FROM dosis WHERE fotoLokal IS NOT NULL")
    suspend fun yangBerfoto(): List<DosisEntity>

    @Query("SELECT * FROM dosis WHERE pasienId = :pasienId AND tanggal = :tanggal")
    suspend fun ambil(pasienId: String, tanggal: String): DosisEntity?

    @Query("SELECT * FROM dosis WHERE tersinkron = 0")
    suspend fun belumTersinkron(): List<DosisEntity>

    @Upsert
    suspend fun simpan(dosis: List<DosisEntity>)

    @Query("UPDATE dosis SET tersinkron = 1 WHERE id IN (:id)")
    suspend fun tandaiTersinkron(id: List<String>)

    @Query("DELETE FROM dosis WHERE tersinkron = 1")
    suspend fun hapusYangTersinkron()
}

@Dao
interface LaporanDao {
    @Query("SELECT * FROM laporan_gejala ORDER BY dibuat DESC")
    fun pantauSemua(): Flow<List<LaporanEntity>>

    @Query("SELECT * FROM laporan_gejala WHERE pasienId = :pasienId ORDER BY dibuat DESC")
    fun pantauMilik(pasienId: String): Flow<List<LaporanEntity>>

    @Query("SELECT * FROM laporan_gejala WHERE tersinkron = 0")
    suspend fun belumTersinkron(): List<LaporanEntity>

    @Upsert
    suspend fun simpan(laporan: List<LaporanEntity>)

    @Query("UPDATE laporan_gejala SET tersinkron = 1 WHERE id IN (:id)")
    suspend fun tandaiTersinkron(id: List<String>)

    @Query("DELETE FROM laporan_gejala WHERE tersinkron = 1")
    suspend fun hapusYangTersinkron()
}

@Dao
interface PesanDao {
    @Query("SELECT * FROM pesan WHERE pasienId = :pasienId ORDER BY dibuat")
    fun pantauMilik(pasienId: String): Flow<List<PesanEntity>>

    @Query("SELECT * FROM pesan WHERE tersinkron = 0")
    suspend fun belumTersinkron(): List<PesanEntity>

    @Upsert
    suspend fun simpan(pesan: List<PesanEntity>)

    @Query("UPDATE pesan SET tersinkron = 1 WHERE id IN (:id)")
    suspend fun tandaiTersinkron(id: List<String>)

    @Query("DELETE FROM pesan WHERE tersinkron = 1")
    suspend fun hapusYangTersinkron()
}

@Dao
interface NotifikasiDao {
    @Query("SELECT * FROM notifikasi WHERE untukPeran = :peran ORDER BY dibuat DESC")
    fun pantauUntuk(peran: String): Flow<List<NotifikasiEntity>>

    @Query("SELECT * FROM notifikasi WHERE untukPeran = :peran AND dibaca = 0")
    suspend fun belumDibaca(peran: String): List<NotifikasiEntity>

    @Query("SELECT * FROM notifikasi WHERE tersinkron = 0")
    suspend fun belumTersinkron(): List<NotifikasiEntity>

    @Upsert
    suspend fun simpan(notifikasi: List<NotifikasiEntity>)

    @Query("UPDATE notifikasi SET tersinkron = 1 WHERE id IN (:id)")
    suspend fun tandaiTersinkron(id: List<String>)

    @Query("DELETE FROM notifikasi WHERE tersinkron = 1")
    suspend fun hapusYangTersinkron()
}

@Dao
interface SesiDao {
    @Query("SELECT * FROM sesi WHERE id = 0")
    suspend fun ambil(): SesiEntity?

    @Upsert
    suspend fun simpan(sesi: SesiEntity)

    @Query("DELETE FROM sesi")
    suspend fun hapus()
}

/**
 * Database lokal TBCare.
 *
 * Aturan migrasi (materi sesi 20): setiap kali skema berubah (kolom/tabel baru, tipe berubah),
 * naikkan [version] dan daftarkan Migration(lama, baru) lewat addMigrations(...).
 * fallbackToDestructiveMigration SENGAJA tidak dipakai, karena diam-diam menghapus data pengguna,
 * termasuk dosis yang dicatat saat offline dan belum terkirim ke server.
 */
@Database(
    entities = [
        PasienEntity::class, DosisEntity::class, LaporanEntity::class,
        PesanEntity::class, NotifikasiEntity::class, SesiEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class TbCareDatabase : RoomDatabase() {
    abstract fun pasienDao(): PasienDao
    abstract fun dosisDao(): DosisDao
    abstract fun laporanDao(): LaporanDao
    abstract fun pesanDao(): PesanDao
    abstract fun notifikasiDao(): NotifikasiDao
    abstract fun sesiDao(): SesiDao

    companion object {
        /** Dibuat satu kali oleh AppContainerRoom (by lazy), dengan applicationContext agar tidak bocor. */
        fun buat(context: Context): TbCareDatabase =
            Room.databaseBuilder(context.applicationContext, TbCareDatabase::class.java, "tbcare.db").build()
    }
}
