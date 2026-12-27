package id.ac.uii.finalproject_timhore.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import id.ac.uii.finalproject_timhore.TbCareApplication
import id.ac.uii.finalproject_timhore.data.AppContainer
import id.ac.uii.finalproject_timhore.R
import id.ac.uii.finalproject_timhore.data.ServerBermasalahException
import id.ac.uii.finalproject_timhore.data.ServerMenolakException
import id.ac.uii.finalproject_timhore.data.TbCareRepository
import id.ac.uii.finalproject_timhore.data.pengingat.PenjadwalPengingat
import java.io.IOException

/**
 * Dipakai di dalam initializer { } pada Factory setiap ViewModel.
 * Repository diambil dari lapisan aplikasi, bukan dibuat di ViewModel (materi P15, slide Factory).
 */
private fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TbCareApplication).container

fun CreationExtras.repositoryTbCare(): TbCareRepository = container().repository

fun CreationExtras.penjadwalPengingat(): PenjadwalPengingat = container().penjadwalPengingat

/**
 * Pesan ramah untuk keadaan gagal, berupa id strings.xml (materi sesi 12). Teks exception mentah
 * tidak pernah ditampilkan (materi sesi 24). Data terakhir dari Room tetap ditampilkan.
 */
fun pesanGagal(e: Exception): Teks = when (e) {
    is ServerMenolakException -> Teks(R.string.gagal_server_menolak, e.kode)
    is ServerBermasalahException -> Teks(R.string.gagal_server_bermasalah, e.kode)
    else -> Teks(R.string.gagal_memuat)
}

/**
 * Mengambil data terbaru dari server. Mengembalikan null bila berhasil, atau pesan gagal.
 * Layar tidak perlu membaca ulang apa pun: Flow dari Room memancarkan data baru sendiri.
 * Hanya kegagalan yang dikenal yang ditangkap (materi sesi 17), sehingga CancellationException
 * tetap diteruskan dan pembatalan coroutine bekerja normal.
 */
suspend fun TbCareRepository.cobaSinkronkan(): Teks? = try {
    sinkronkan()
    null
} catch (e: IOException) {
    pesanGagal(e)
} catch (e: ServerMenolakException) {
    pesanGagal(e)
}
