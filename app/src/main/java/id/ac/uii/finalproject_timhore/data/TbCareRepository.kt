package id.ac.uii.finalproject_timhore.data

/**
 * Kontrak lapisan data (materi P15 MVVM, Langkah 1).
 * Interface menyebut APA yang bisa dilakukan, bukan DI MANA datanya disimpan.
 * Hari ini isinya daftar di memori; nanti bisa diganti Room/Retrofit tanpa menyentuh ViewModel.
 * Tidak ada satu pun import Compose di berkas ini.
 */
interface TbCareRepository {

    // ----- Sesi -----
    fun masuk(peran: UserRole)
    fun peranAktif(): UserRole
    fun namaPengguna(peran: UserRole): String
    fun idPasienAktif(): String

    // ----- Pasien -----
    fun ambilSemuaPasien(): List<Patient>
    fun ambilPasien(id: String): Patient?
    fun ubahTandaPerluDihubungi(id: String)

    // ----- Minum obat -----
    fun sudahMinumHariIni(): Boolean
    fun jamMinumHariIni(): String?
    fun konfirmasiMinumObat(jam: String)
    fun ambilTrackerMingguan(pasienId: String): List<DayDose>
    fun ambilRiwayatBulanan(pasienId: String): List<DoseStatus>

    // ----- Gejala -----
    fun ambilOpsiGejala(): List<SymptomOption>
    fun ambilSemuaLaporanGejala(): List<SymptomReport>
    fun ambilLaporanGejala(pasienId: String): List<SymptomReport>
    fun kirimLaporanGejala(pasienId: String, idGejala: Set<String>, catatan: String)

    // ----- Pesan -----
    fun ambilPesan(pasienId: String): List<ChatMessage>
    fun kirimPesan(pasienId: String, teks: String, pengirim: UserRole, jam: String)
    fun ambilTemplatePesan(): List<String>
    fun ambilKontak(): List<Contact>

    // ----- Notifikasi & edukasi -----
    fun ambilNotifikasi(peran: UserRole): List<AppNotification>
    fun tandaiSemuaDibaca(peran: UserRole)
    fun ambilTopikEdukasi(): List<TopikEdukasi>
}
