package id.ac.uii.finalproject_timhore.data

/**
 * Server membalas dengan kode 4xx: permintaannya yang salah (mis. ditolak aturan keamanan),
 * jadi mengulang tidak akan menolong (materi sesi 18). Berbeda dengan IOException
 * (jaringan putus atau server 5xx), yang layak dicoba lagi nanti.
 */
class ServerMenolakException(val kode: Int) : Exception("Server menolak permintaan (kode $kode).")

/**
 * Server membalas dengan kode 5xx: masalahnya di server, jadi boleh dicoba lagi. Turunan IOException
 * agar diperlakukan sama seperti jaringan putus (SinkronWorker -> retry, layar -> "Coba lagi").
 */
class ServerBermasalahException(val kode: Int, sebab: Throwable? = null) :
    java.io.IOException("Server sedang bermasalah (kode $kode).", sebab)
