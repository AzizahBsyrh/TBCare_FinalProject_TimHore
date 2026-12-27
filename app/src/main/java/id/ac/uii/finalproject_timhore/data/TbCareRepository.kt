package id.ac.uii.finalproject_timhore.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Kontrak lapisan data (materi sesi 12 & 19).
 * Interface menyebut APA yang bisa dilakukan, bukan DI MANA datanya disimpan.
 *
 * Ada dua implementasi:
 *  - TbCareRepositoryMemori: daftar di memori, untuk unit test dan preview.
 *  - TbCareRepositoryRoom: Room sebagai sumber data layar + Supabase (Retrofit) sebagai server.
 *
 * Aturan bentuk fungsi (materi sesi 20 & 21, sama seperti DAO Room):
 *  - BACAAN berupa Flow (pantau...). Layar mengamati Flow ini; setiap kali data lokal berubah
 *    (karena pengguna menyimpan atau sinkron dengan server), Flow memancarkan nilai baru sendiri.
 *    Jadi tidak ada "simpan lalu baca ulang".
 *  - TULISAN berupa suspend fun, dipanggil ViewModel dari viewModelScope.
 *  - Kegagalan jaringan dilempar sebagai IOException dan ditangkap di ViewModel.
 * Tidak ada satu pun import Compose atau Android di berkas ini.
 */
interface TbCareRepository {

    // ----- Sesi & akun -----
    /** true bila berhasil, false bila identitas/kata sandi salah. Melempar IOException bila server tak terjangkau. */
    suspend fun masuk(peran: UserRole, identitas: String, kataSandi: String): Boolean
    /** true bila akun dibuat, false bila nomor HP sudah terdaftar. */
    suspend fun daftarPasien(nama: String, nomorHp: String, idTb: String, kataSandi: String): Boolean
    suspend fun keluar()
    /** Sesi yang tersimpan (tetap ada setelah aplikasi ditutup), atau null bila belum masuk. */
    suspend fun sesiAktif(): Sesi?
    suspend fun peranAktif(): UserRole = sesiAktif()?.peran ?: UserRole.PASIEN
    suspend fun namaPengguna(): String = sesiAktif()?.nama.orEmpty()
    /** Pasien milik sesi ini (pasien sendiri atau pasien dampingan PMO). Kosong untuk petugas. */
    suspend fun idPasienAktif(): String = sesiAktif()?.pasienId.orEmpty()

    // ----- Sinkronisasi -----
    /** Kirim perubahan yang tertunda lalu ambil data terbaru dari server. Melempar IOException bila gagal. */
    suspend fun sinkronkan()
    /** Hanya mengirim perubahan yang tertunda (dipakai SinkronWorker). Melempar IOException bila gagal. */
    suspend fun kirimTertunda()

    // ----- Pasien -----
    fun pantauSemuaPasien(): Flow<List<Patient>>
    fun pantauPasien(id: String): Flow<Patient?>
    suspend fun ubahTandaPerluDihubungi(id: String)

    // ----- Minum obat -----
    /** null = pasien belum minum obat hari ini. */
    fun pantauDosisHariIni(pasienId: String): Flow<DosisHariIni?>
    suspend fun sudahMinumHariIni(): Boolean = pantauDosisHariIni(idPasienAktif()).first() != null
    /** Mencatat dosis hari ini milik pasien sesi aktif. Tidak berbuat apa-apa bila sudah tercatat. */
    suspend fun konfirmasiMinumObat(jam: String)
    /** Menyimpan foto blister sebagai bukti minum hari ini (sekaligus konfirmasi bila belum). */
    suspend fun simpanFotoBlister(jam: String, lokasiFoto: String)
    fun pantauTrackerMingguan(pasienId: String): Flow<List<DayDose>>
    fun pantauRiwayatBulanan(pasienId: String): Flow<List<DoseStatus>>

    // ----- Gejala -----
    fun ambilOpsiGejala(): List<SymptomOption>
    fun pantauSemuaLaporanGejala(): Flow<List<SymptomReport>>
    fun pantauLaporanGejala(pasienId: String): Flow<List<SymptomReport>>
    suspend fun kirimLaporanGejala(pasienId: String, idGejala: Set<String>, catatan: String)

    // ----- Pesan -----
    fun pantauPesan(pasienId: String): Flow<List<ChatMessage>>
    suspend fun kirimPesan(pasienId: String, teks: String, pengirim: UserRole)
    fun ambilTemplatePesan(): List<String>
    fun ambilKontak(): List<Contact>

    // ----- Notifikasi & edukasi -----
    /** Notifikasi untuk [peran]; [pasienId] menyaring notifikasi pasien/PMO agar hanya milik pasiennya. */
    fun pantauNotifikasi(peran: UserRole, pasienId: String): Flow<List<AppNotification>>
    suspend fun tandaiSemuaDibaca(peran: UserRole)
    fun ambilTopikEdukasi(): List<TopikEdukasi>
}
