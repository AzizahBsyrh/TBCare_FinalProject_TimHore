package id.ac.uii.finalproject_timhore.data.sinkron

/**
 * Kontrak penjadwal sinkronisasi di latar belakang (materi sesi 23).
 * Repository hanya mengenal interface ini, jadi tetap bebas dari kelas Android dan bisa diuji.
 */
interface PenjadwalSinkron {
    /**
     * Minta perubahan yang tertunda dikirim secepatnya begitu ada internet,
     * walaupun aplikasi sudah ditutup. Dipanggil repository setiap kali menyimpan data.
     */
    fun kirimTertunda()

    /** Sinkron berkala (tarik data terbaru) selama pengguna masuk. */
    fun jadwalkanBerkala()

    /** Menghentikan sinkron berkala, mis. setelah keluar. */
    fun hentikanBerkala()
}

/** Versi palsu untuk unit test: hanya menghitung berapa kali diminta. */
class PenjadwalSinkronPalsu : PenjadwalSinkron {
    var jumlahPermintaanKirim = 0
        private set
    var berkalaAktif = false
        private set

    override fun kirimTertunda() {
        jumlahPermintaanKirim++
    }

    override fun jadwalkanBerkala() {
        berkalaAktif = true
    }

    override fun hentikanBerkala() {
        berkalaAktif = false
    }
}
