package id.ac.uii.finalproject_timhore.data.lokal

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

/** Kumpulan baris lokal (semua tabel). Dipakai untuk data tertunda dan untuk data pengganti dari server. */
data class BarisLokal(
    val pasien: List<PasienEntity> = emptyList(),
    val dosis: List<DosisEntity> = emptyList(),
    val laporan: List<LaporanEntity> = emptyList(),
    val pesan: List<PesanEntity> = emptyList(),
    val notifikasi: List<NotifikasiEntity> = emptyList(),
) {
    val kosong: Boolean
        get() = pasien.isEmpty() && dosis.isEmpty() && laporan.isEmpty() && pesan.isEmpty() && notifikasi.isEmpty()
}

/**
 * Sumber data LOKAL (LocalSource, materi sesi 19): APA yang bisa dibaca & disimpan di HP.
 * Repository hanya mengenal interface ini, tidak tahu bahwa di baliknya ada Room, sehingga aturan
 * offline-first bisa diuji di JVM dengan sumber lokal di memori.
 *
 * Bacaan untuk layar berupa Flow (berubah sendiri saat tabel berubah); sisanya suspend.
 */
interface SumberLokal {
    // Sesi
    suspend fun ambilSesi(): SesiEntity?
    suspend fun simpanSesi(sesi: SesiEntity)
    suspend fun hapusSesi()

    // Pasien
    fun pantauSemuaPasien(): Flow<List<PasienEntity>>
    fun pantauPasien(id: String): Flow<PasienEntity?>
    suspend fun ambilPasien(id: String): PasienEntity?
    suspend fun simpanPasien(pasien: List<PasienEntity>)

    // Dosis
    fun pantauSemuaDosis(): Flow<List<DosisEntity>>
    fun pantauDosisMilik(pasienId: String): Flow<List<DosisEntity>>
    fun pantauDosisHari(pasienId: String, tanggal: String): Flow<DosisEntity?>
    suspend fun ambilDosis(pasienId: String, tanggal: String): DosisEntity?
    suspend fun simpanDosis(dosis: List<DosisEntity>)

    // Laporan gejala, pesan, notifikasi
    fun pantauSemuaLaporan(): Flow<List<LaporanEntity>>
    fun pantauLaporanMilik(pasienId: String): Flow<List<LaporanEntity>>
    suspend fun simpanLaporan(laporan: List<LaporanEntity>)
    fun pantauPesanMilik(pasienId: String): Flow<List<PesanEntity>>
    suspend fun simpanPesan(pesan: List<PesanEntity>)
    fun pantauNotifikasiUntuk(peran: String): Flow<List<NotifikasiEntity>>
    suspend fun notifikasiBelumDibaca(peran: String): List<NotifikasiEntity>
    suspend fun simpanNotifikasi(notifikasi: List<NotifikasiEntity>)

    // Sinkronisasi
    /** Semua baris yang dibuat/diubah di HP ini dan belum terkirim (tersinkron = false). */
    suspend fun ambilTertunda(): BarisLokal

    /** Menandai baris yang sudah diterima server. */
    suspend fun tandaiTersinkron(terkirim: BarisLokal)

    /**
     * Mengganti semua baris yang sudah tersinkron dengan [dariServer], dalam SATU transaksi.
     * Baris yang belum terkirim tidak disentuh. Lokasi foto blister (hanya ada di HP ini) dipertahankan.
     */
    suspend fun gantiDenganDataServer(dariServer: BarisLokal)

    /** Menjalankan beberapa tulisan sebagai satu kesatuan (semua berhasil atau tidak sama sekali). */
    suspend fun <T> transaksi(blok: suspend () -> T): T
}

/** Sumber lokal sungguhan: database Room. */
class SumberLokalRoom(private val db: TbCareDatabase) : SumberLokal {
    private val pasienDao = db.pasienDao()
    private val dosisDao = db.dosisDao()
    private val laporanDao = db.laporanDao()
    private val pesanDao = db.pesanDao()
    private val notifikasiDao = db.notifikasiDao()
    private val sesiDao = db.sesiDao()

    override suspend fun ambilSesi() = sesiDao.ambil()
    override suspend fun simpanSesi(sesi: SesiEntity) = sesiDao.simpan(sesi)
    override suspend fun hapusSesi() = sesiDao.hapus()

    override fun pantauSemuaPasien() = pasienDao.pantauSemua()
    override fun pantauPasien(id: String) = pasienDao.pantau(id)
    override suspend fun ambilPasien(id: String) = pasienDao.ambil(id)
    override suspend fun simpanPasien(pasien: List<PasienEntity>) = pasienDao.simpan(pasien)

    override fun pantauSemuaDosis() = dosisDao.pantauSemua()
    override fun pantauDosisMilik(pasienId: String) = dosisDao.pantauMilik(pasienId)
    override fun pantauDosisHari(pasienId: String, tanggal: String) = dosisDao.pantauHari(pasienId, tanggal)
    override suspend fun ambilDosis(pasienId: String, tanggal: String) = dosisDao.ambil(pasienId, tanggal)
    override suspend fun simpanDosis(dosis: List<DosisEntity>) = dosisDao.simpan(dosis)

    override fun pantauSemuaLaporan() = laporanDao.pantauSemua()
    override fun pantauLaporanMilik(pasienId: String) = laporanDao.pantauMilik(pasienId)
    override suspend fun simpanLaporan(laporan: List<LaporanEntity>) = laporanDao.simpan(laporan)
    override fun pantauPesanMilik(pasienId: String) = pesanDao.pantauMilik(pasienId)
    override suspend fun simpanPesan(pesan: List<PesanEntity>) = pesanDao.simpan(pesan)
    override fun pantauNotifikasiUntuk(peran: String) = notifikasiDao.pantauUntuk(peran)
    override suspend fun notifikasiBelumDibaca(peran: String) = notifikasiDao.belumDibaca(peran)
    override suspend fun simpanNotifikasi(notifikasi: List<NotifikasiEntity>) = notifikasiDao.simpan(notifikasi)

    override suspend fun ambilTertunda() = BarisLokal(
        pasien = pasienDao.belumTersinkron(),
        dosis = dosisDao.belumTersinkron(),
        laporan = laporanDao.belumTersinkron(),
        pesan = pesanDao.belumTersinkron(),
        notifikasi = notifikasiDao.belumTersinkron(),
    )

    override suspend fun tandaiTersinkron(terkirim: BarisLokal) = db.withTransaction {
        if (terkirim.pasien.isNotEmpty()) pasienDao.tandaiTersinkron(terkirim.pasien.map { it.id })
        if (terkirim.dosis.isNotEmpty()) dosisDao.tandaiTersinkron(terkirim.dosis.map { it.id })
        if (terkirim.laporan.isNotEmpty()) laporanDao.tandaiTersinkron(terkirim.laporan.map { it.id })
        if (terkirim.pesan.isNotEmpty()) pesanDao.tandaiTersinkron(terkirim.pesan.map { it.id })
        if (terkirim.notifikasi.isNotEmpty()) notifikasiDao.tandaiTersinkron(terkirim.notifikasi.map { it.id })
    }

    override suspend fun gantiDenganDataServer(dariServer: BarisLokal) {
        val fotoLokal = dosisDao.yangBerfoto().associate { it.id to it.fotoLokal }
        // Satu transaksi = Flow di layar hanya memancarkan sekali, setelah semua tabel terisi.
        db.withTransaction {
            pasienDao.hapusYangTersinkron()
            dosisDao.hapusYangTersinkron()
            laporanDao.hapusYangTersinkron()
            pesanDao.hapusYangTersinkron()
            notifikasiDao.hapusYangTersinkron()
            pasienDao.simpan(dariServer.pasien)
            dosisDao.simpan(dariServer.dosis.map { it.copy(fotoLokal = it.fotoLokal ?: fotoLokal[it.id]) })
            laporanDao.simpan(dariServer.laporan)
            pesanDao.simpan(dariServer.pesan)
            notifikasiDao.simpan(dariServer.notifikasi)
        }
    }

    override suspend fun <T> transaksi(blok: suspend () -> T): T = db.withTransaction { blok() }
}
