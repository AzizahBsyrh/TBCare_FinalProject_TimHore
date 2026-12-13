package id.ac.uii.finalproject_timhore.data

/**
 * Tempat repository dibuat satu kali untuk seluruh aplikasi.
 * Semua ViewModel menerima repository yang SAMA, sehingga konfirmasi minum obat
 * oleh pasien langsung terbaca di dashboard PMO.
 */
interface AppContainer {
    val repository: TbCareRepository
}

class AppContainerMemori : AppContainer {
    override val repository: TbCareRepository by lazy { TbCareRepositoryMemori() }
}
