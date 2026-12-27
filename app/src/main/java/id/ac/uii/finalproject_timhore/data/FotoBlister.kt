package id.ac.uii.finalproject_timhore.data

import android.content.Context
import android.graphics.Bitmap
import java.io.File

/**
 * Menyimpan foto blister obat (F-02) ke penyimpanan internal aplikasi.
 * File hanya bisa dibaca aplikasi ini dan ikut terhapus bila aplikasi dihapus.
 */
class PenyimpanFotoBlister(context: Context) {

    private val folder = File(context.applicationContext.filesDir, "blister").apply { mkdirs() }

    /** Menyimpan foto hari ini sebagai JPEG dan mengembalikan lokasinya. */
    fun simpan(foto: Bitmap, tanggal: String = tanggalHariIni()): String {
        val file = File(folder, "blister_$tanggal.jpg")
        file.outputStream().use { foto.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return file.absolutePath
    }
}
