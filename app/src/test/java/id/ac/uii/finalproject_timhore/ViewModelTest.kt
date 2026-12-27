package id.ac.uii.finalproject_timhore

import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.data.DoseStatus
import id.ac.uii.finalproject_timhore.data.NotificationType
import id.ac.uii.finalproject_timhore.data.RiskLevel
import id.ac.uii.finalproject_timhore.data.SymptomSeverity
import id.ac.uii.finalproject_timhore.data.TbCareRepositoryMemori
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.data.pengingat.PenjadwalPengingatPalsu
import id.ac.uii.finalproject_timhore.ui.auth.LoginViewModel
import id.ac.uii.finalproject_timhore.ui.auth.RegisterViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.ChatViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.NotifikasiViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.PeringatanIzin
import id.ac.uii.finalproject_timhore.ui.bersama.ProfilViewModel
import id.ac.uii.finalproject_timhore.ui.pasien.BerandaViewModel
import id.ac.uii.finalproject_timhore.ui.pasien.DialogBeranda
import id.ac.uii.finalproject_timhore.ui.pasien.GejalaUiState
import id.ac.uii.finalproject_timhore.ui.pasien.GejalaViewModel
import id.ac.uii.finalproject_timhore.ui.pasien.RiwayatViewModel
import id.ac.uii.finalproject_timhore.ui.petugas.DaftarPasienViewModel
import id.ac.uii.finalproject_timhore.ui.petugas.DetailPasienViewModel
import id.ac.uii.finalproject_timhore.ui.petugas.KeluhanViewModel
import id.ac.uii.finalproject_timhore.ui.petugas.SaringanPasien
import id.ac.uii.finalproject_timhore.ui.pmo.DashboardPmoViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Uji aturan di ViewModel tanpa menjalankan aplikasi (materi sesi 24).
 * Repository memori dipakai sebagai pengganti Room + Supabase; ViewModel tidak memegang Context,
 * jadi berjalan di JVM biasa.
 *
 * Pola setiap test: runTest(mainDispatcherRule.dispatcher) { buat ViewModel -> aksi -> advanceUntilIdle()
 * -> periksa vm.uiState.value }. advanceUntilIdle() menjalankan semua coroutine yang tertunda,
 * termasuk Flow yang diamati ViewModel.
 * Jalankan: ./gradlew testDebugUnitTest
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: TbCareRepositoryMemori
    private val jamPalsu = { "07.05" }

    @Before
    fun siapkan() {
        repository = TbCareRepositoryMemori()
    }

    private fun uji(blok: suspend kotlinx.coroutines.test.TestScope.() -> Unit) =
        runTest(mainDispatcherRule.dispatcher) { blok() }

    // ---------- Login ----------

    @Test
    fun login_identitasKosong_ditolak() = uji {
        val vm = LoginViewModel(repository)
        vm.masuk()
        assertNull(vm.uiState.value.berhasilSebagai)
        assertEquals(Teks(R.string.login_belum_diisi, Teks(R.string.label_nomor_hp)), vm.uiState.value.pesanKesalahan)
    }

    @Test
    fun login_sandiPendek_ditolak() = uji {
        val vm = LoginViewModel(repository)
        vm.onIdentitasBerubah("0812")
        vm.onKataSandiBerubah("12")
        vm.masuk()
        assertNull(vm.uiState.value.berhasilSebagai)
        assertNotNull(vm.uiState.value.pesanKesalahan)
    }

    @Test
    fun login_mengetikMembersihkanPesanKesalahan() = uji {
        val vm = LoginViewModel(repository)
        vm.masuk()
        vm.onIdentitasBerubah("0")
        assertNull(vm.uiState.value.pesanKesalahan)
    }

    @Test
    fun login_sedangMasuk_sebelumServerMenjawab() = uji {
        val vm = LoginViewModel(repository)
        vm.onIdentitasBerubah("081234567890")
        vm.onKataSandiBerubah("1234")
        vm.masuk()
        // StandardTestDispatcher: coroutine belum jalan, jadi tombol sedang dalam keadaan memuat.
        assertTrue(vm.uiState.value.sedangMasuk)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.sedangMasuk)
        assertEquals(UserRole.PASIEN, vm.uiState.value.berhasilSebagai)
    }

    @Test
    fun login_sandiSalah_ditolakServer() = uji {
        val vm = LoginViewModel(repository)
        vm.onIdentitasBerubah("081234567890")
        vm.onKataSandiBerubah("salah123")
        vm.masuk()
        advanceUntilIdle()
        assertNull(vm.uiState.value.berhasilSebagai)
        assertEquals(Teks(R.string.login_salah, Teks(R.string.label_nomor_hp)), vm.uiState.value.pesanKesalahan)
        assertFalse(vm.uiState.value.sedangMasuk)
    }

    @Test
    fun login_valid_menyimpanSesiDiRepository() = uji {
        val vm = LoginViewModel(repository)
        vm.onPeranBerubah(UserRole.PETUGAS)
        vm.onIdentitasBerubah(" Rina@Puskesmas.id ")
        vm.onKataSandiBerubah("1234")
        vm.masuk()
        advanceUntilIdle()
        assertEquals(UserRole.PETUGAS, vm.uiState.value.berhasilSebagai)
        assertEquals(UserRole.PETUGAS, repository.peranAktif())
        assertEquals("", vm.uiState.value.kataSandi)
    }

    @Test
    fun login_jaringanMati_pesanTidakTerhubung() = uji {
        repository.simulasiGagal = true
        val vm = LoginViewModel(repository)
        vm.onIdentitasBerubah("081234567890")
        vm.onKataSandiBerubah("1234")
        vm.masuk()
        advanceUntilIdle()
        assertNull(vm.uiState.value.berhasilSebagai)
        assertEquals(Teks(R.string.login_tidak_terhubung), vm.uiState.value.pesanKesalahan)
    }

    @Test
    fun login_labelIdentitasMengikutiPeran() = uji {
        val vm = LoginViewModel(repository)
        vm.onPeranBerubah(UserRole.PETUGAS)
        assertEquals(R.string.label_nip_email, vm.uiState.value.labelIdentitas)
    }

    // ---------- Daftar ----------

    @Test
    fun daftar_tombolPadamSampaiSemuaTerisi() = uji {
        val vm = RegisterViewModel(repository)
        assertFalse(vm.uiState.value.bisaDaftar)
        vm.onNamaBerubah("Agus")
        vm.onNomorHpBerubah("081299998888")
        vm.onIdTbBerubah("TB-1")
        vm.onKataSandiBerubah("rahasia")
        assertFalse(vm.uiState.value.bisaDaftar)
        vm.onSetujuDiubah(true)
        assertTrue(vm.uiState.value.bisaDaftar)
    }

    @Test
    fun daftar_nomorHpPendek_ditolak() = uji {
        val vm = RegisterViewModel(repository)
        vm.onNamaBerubah("Agus")
        vm.onNomorHpBerubah("0812")
        vm.daftar()
        assertEquals(Teks(R.string.daftar_hp_pendek), vm.uiState.value.pesanKesalahan)
        assertFalse(vm.uiState.value.berhasil)
    }

    @Test
    fun daftar_nomorHpHanyaMenerimaAngka() = uji {
        val vm = RegisterViewModel(repository)
        vm.onNomorHpBerubah("08ab12")
        assertEquals("0812", vm.uiState.value.nomorHp)
    }

    private fun isiFormDaftar(vm: RegisterViewModel, nomorHp: String) {
        vm.onNamaBerubah("Budi Baru")
        vm.onNomorHpBerubah(nomorHp)
        vm.onIdTbBerubah("TB-99")
        vm.onKataSandiBerubah("rahasia")
        vm.onSetujuDiubah(true)
    }

    @Test
    fun daftar_berhasil_laluBisaMasuk() = uji {
        val vm = RegisterViewModel(repository)
        isiFormDaftar(vm, "0811-2222-3333")
        vm.daftar()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.berhasil)
        assertTrue(repository.masuk(UserRole.PASIEN, "081122223333", "rahasia"))
    }

    @Test
    fun daftar_nomorSudahTerdaftar_ditolak() = uji {
        val vm = RegisterViewModel(repository)
        isiFormDaftar(vm, "081234567890")
        vm.daftar()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.berhasil)
        assertEquals(Teks(R.string.daftar_hp_terdaftar), vm.uiState.value.pesanKesalahan)
    }

    // ---------- Beranda ----------

    @Test
    fun beranda_memuatDataPasienSesi() = uji {
        val vm = BerandaViewModel(repository, jamPalsu)
        assertTrue("sebelum coroutine jalan, layar memuat", vm.uiState.value.memuat)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.memuat)
        assertEquals("p1", vm.uiState.value.pasien?.id)
        assertNull(vm.uiState.value.pesanGagal)
    }

    @Test
    fun beranda_konfirmasiMinum_mencatatJamDanMenutupDialog() = uji {
        val vm = BerandaViewModel(repository, jamPalsu)
        advanceUntilIdle()
        vm.onBukaKonfirmasi()
        assertEquals(DialogBeranda.KONFIRMASI_MINUM, vm.uiState.value.dialog)
        vm.konfirmasiMinum()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.sudahMinum)
        assertEquals("07.05", vm.uiState.value.jamMinumHariIni)
        assertNull(vm.uiState.value.dialog)
        assertNotNull(vm.uiState.value.pesanInfo)
    }

    @Test
    fun beranda_konfirmasiDuaKali_stokHanyaBerkurangSekali() = uji {
        val vm = BerandaViewModel(repository, jamPalsu)
        advanceUntilIdle()
        val stokAwal = vm.uiState.value.pasien!!.pillStockDays
        vm.konfirmasiMinum()
        vm.konfirmasiMinum()
        advanceUntilIdle()
        assertEquals(stokAwal - 1, vm.uiState.value.pasien!!.pillStockDays)
    }

    @Test
    fun beranda_konfirmasi_menambahStreakLewatFlow() = uji {
        val vm = BerandaViewModel(repository, jamPalsu)
        advanceUntilIdle()
        val streakAwal = vm.uiState.value.pasien!!.streakDays
        vm.konfirmasiMinum()
        advanceUntilIdle()
        // Tidak ada muatUlang(): pasien baru datang sendiri dari Flow repository.
        assertEquals(streakAwal + 1, vm.uiState.value.pasien!!.streakDays)
    }

    @Test
    fun beranda_sudahMinum_dialogKonfirmasiTidakDibuka() = uji {
        val vm = BerandaViewModel(repository, jamPalsu)
        advanceUntilIdle()
        vm.konfirmasiMinum()
        advanceUntilIdle()
        vm.onBukaKonfirmasi()
        assertNull(vm.uiState.value.dialog)
    }

    @Test
    fun beranda_fotoBlister_sekaligusMencatatDosis() = uji {
        val vm = BerandaViewModel(repository, jamPalsu)
        advanceUntilIdle()
        vm.onBukaFotoBlister()
        vm.onFotoBlisterDiambil("/data/blister.jpg")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.sudahMinum)
        assertEquals("/data/blister.jpg", vm.uiState.value.fotoBlister)
        assertNull(vm.uiState.value.dialog)
    }

    @Test
    fun beranda_konfirmasi_dashboardPmoYangTerbukaIkutBerubah() = uji {
        val pmo = DashboardPmoViewModel(repository)
        val beranda = BerandaViewModel(repository, jamPalsu)
        advanceUntilIdle()
        assertFalse(pmo.uiState.value.sudahMinumHariIni)
        beranda.konfirmasiMinum()
        advanceUntilIdle()
        // Dashboard PMO sudah terbuka sebelumnya dan tidak dimuat ulang: Flow yang memperbaruinya.
        assertTrue(pmo.uiState.value.sudahMinumHariIni)
        assertEquals(DoseStatus.DIMINUM, pmo.uiState.value.mingguan.last().status)
    }

    @Test
    fun beranda_konfirmasi_memberiNotifikasiPmo() = uji {
        BerandaViewModel(repository, jamPalsu).konfirmasiMinum()
        advanceUntilIdle()
        val notifPmo = repository.pantauNotifikasi(UserRole.PMO, "p1").first()
        assertTrue(notifPmo.first().title.contains("sudah minum obat"))
    }

    // ---------- Keadaan gagal + Coba lagi ----------

    @Test
    fun gagalSinkron_dataTerakhirTetapTampil_tanpaTeksExceptionMentah() = uji {
        repository.simulasiGagal = true
        val vm = BerandaViewModel(repository, jamPalsu)
        advanceUntilIdle()
        val pesan = vm.uiState.value.pesanGagal
        assertNotNull(pesan)
        // Yang disimpan hanya id kalimat ramah dari strings.xml, bukan teks exception.
        assertEquals(Teks(R.string.gagal_memuat), pesan)
        assertNotNull("data terakhir tetap ada", vm.uiState.value.pasien)
        assertFalse(vm.uiState.value.memuat)
    }

    @Test
    fun cobaLagi_setelahJaringanPulih_pesanGagalHilang() = uji {
        repository.simulasiGagal = true
        val vm = RiwayatViewModel(repository)
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.pesanGagal)
        repository.simulasiGagal = false
        vm.muatUlang()
        advanceUntilIdle()
        assertNull(vm.uiState.value.pesanGagal)
        assertEquals(30, vm.uiState.value.bulanan.size)
    }

    // ---------- Riwayat ----------

    @Test
    fun riwayat_hariIniBelumMinum_statusMenunggu() = uji {
        val vm = RiwayatViewModel(repository)
        advanceUntilIdle()
        assertEquals(7, vm.uiState.value.mingguan.size)
        assertEquals(DoseStatus.MENUNGGU, vm.uiState.value.mingguan.last().status)
        assertEquals(DoseStatus.MENUNGGU, vm.uiState.value.bulanan.last())
    }

    // ---------- Gejala ----------

    @Test
    fun gejala_kirimTanpaPilihan_ditolak() = uji {
        val vm = GejalaViewModel(repository)
        vm.kirimLaporan()
        assertEquals(Teks(R.string.gejala_pilih_minimal), vm.uiState.value.pesanKesalahan)
    }

    @Test
    fun gejala_pilihDuaKali_kembaliTidakTerpilih() = uji {
        val vm = GejalaViewModel(repository)
        vm.onGejalaDiubah("mual")
        vm.onGejalaDiubah("mual")
        assertEquals(0, vm.uiState.value.jumlahTerpilih)
    }

    @Test
    fun gejala_catatanTerlaluPanjang_tidakBisaKirim() = uji {
        val vm = GejalaViewModel(repository)
        vm.onGejalaDiubah("mual")
        vm.onCatatanBerubah("a".repeat(GejalaUiState.MAKS_CATATAN + 1))
        assertFalse(vm.uiState.value.bisaKirim)
    }

    @Test
    fun gejala_kirimGejalaBahaya_masukRiwayatDanDrafKosong() = uji {
        val vm = GejalaViewModel(repository)
        advanceUntilIdle()
        val jumlahAwal = vm.uiState.value.riwayat.size
        vm.onGejalaDiubah("kuning")
        assertTrue(vm.uiState.value.adaGejalaBahaya)
        vm.onCatatanBerubah("Mata kuning")
        vm.kirimLaporan()
        advanceUntilIdle()
        assertEquals(jumlahAwal + 1, vm.uiState.value.riwayat.size)
        assertEquals(SymptomSeverity.BAHAYA, vm.uiState.value.riwayat.first().severity)
        assertTrue(vm.uiState.value.terpilih.isEmpty())
        assertEquals("", vm.uiState.value.catatan)
    }

    @Test
    fun gejala_bahaya_munculDiKeluhanDanNotifikasiPetugas() = uji {
        val keluhan = KeluhanViewModel(repository)
        val vm = GejalaViewModel(repository)
        advanceUntilIdle()
        vm.onGejalaDiubah("sesak")
        vm.kirimLaporan()
        advanceUntilIdle()
        assertEquals("p1", keluhan.uiState.value.daftarUrut.first { it.laporan.symptoms == listOf("Sesak Napas Berat") }.pasien.id)
        val notifPetugas = repository.pantauNotifikasi(UserRole.PETUGAS, "").first()
        assertTrue(notifPetugas.any { it.type == NotificationType.GEJALA && it.body.contains("Agus") })
    }

    // ---------- Petugas ----------

    @Test
    fun daftarPasien_saringanRisikoTinggi() = uji {
        val vm = DaftarPasienViewModel(repository)
        advanceUntilIdle()
        vm.onSaringanBerubah(SaringanPasien.TINGGI)
        assertTrue(vm.uiState.value.pasienTampil.isNotEmpty())
        assertTrue(vm.uiState.value.pasienTampil.all { it.risk == RiskLevel.TINGGI })
    }

    @Test
    fun daftarPasien_pencarianTidakPekaHurufBesar() = uji {
        val vm = DaftarPasienViewModel(repository)
        advanceUntilIdle()
        vm.onKataKunciBerubah("dedi")
        assertEquals(listOf("p3"), vm.uiState.value.pasienTampil.map { it.id })
    }

    @Test
    fun daftarPasien_diurutkanDariRisikoTertinggi() = uji {
        val vm = DaftarPasienViewModel(repository)
        advanceUntilIdle()
        assertEquals(RiskLevel.TINGGI, vm.uiState.value.pasienTampil.first().risk)
        assertEquals(RiskLevel.RENDAH, vm.uiState.value.pasienTampil.last().risk)
    }

    @Test
    fun detailPasien_tandaPerluDihubungi_daftarIkutBerubahTanpaMuatUlang() = uji {
        val daftar = DaftarPasienViewModel(repository)
        val detail = DetailPasienViewModel(repository, "p1")
        advanceUntilIdle()
        daftar.onSaringanBerubah(SaringanPasien.HUBUNGI)
        assertFalse(daftar.uiState.value.pasienTampil.any { it.id == "p1" })
        detail.ubahTandaPerluDihubungi()
        advanceUntilIdle()
        assertTrue(detail.uiState.value.pasien!!.needsContact)
        assertTrue(daftar.uiState.value.pasienTampil.any { it.id == "p1" })
    }

    // ---------- Pesan & notifikasi ----------

    @Test
    fun chat_drafKosong_tidakTerkirim() = uji {
        val vm = ChatViewModel(repository, "p1")
        advanceUntilIdle()
        val jumlahAwal = vm.uiState.value.pesan.size
        vm.onDrafBerubah("   ")
        vm.kirim()
        advanceUntilIdle()
        assertEquals(jumlahAwal, vm.uiState.value.pesan.size)
    }

    @Test
    fun chat_kirimPesanSebagaiPmo_masukDaftarDanDrafKosong() = uji {
        repository.masuk(UserRole.PMO, "081200001111", "1234")
        val vm = ChatViewModel(repository, pasienId = null)
        advanceUntilIdle()
        val jumlahAwal = vm.uiState.value.pesan.size
        vm.onTemplateDipilih("Semangat!")
        vm.kirim()
        assertEquals("draf dikosongkan seketika", "", vm.uiState.value.draf)
        advanceUntilIdle()
        assertEquals(jumlahAwal + 1, vm.uiState.value.pesan.size)
        assertEquals(UserRole.PMO, vm.uiState.value.pesan.last().senderRole)
    }

    @Test
    fun notifikasi_tandaiSemuaDibaca() = uji {
        val vm = NotifikasiViewModel(repository)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.jumlahBelumDibaca > 0)
        vm.tandaiSemuaDibaca()
        advanceUntilIdle()
        assertEquals(0, vm.uiState.value.jumlahBelumDibaca)
    }

    // ---------- Profil, alarm pengingat & izin ----------

    @Test
    fun profil_pengingatTidakMenyalaSendiri_sebelumPasienMemilih() = uji {
        val penjadwal = PenjadwalPengingatPalsu()
        val vm = ProfilViewModel(repository, penjadwal)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.pengingatAktif)
        assertNull(penjadwal.jamTerjadwal)
        assertEquals("07.00", vm.uiState.value.jamPengingat)
    }

    @Test
    fun profil_nyalakanPengingat_alarmSesuaiJamMinum() = uji {
        val penjadwal = PenjadwalPengingatPalsu()
        val vm = ProfilViewModel(repository, penjadwal)
        advanceUntilIdle()
        vm.onPengingatDiubah(true)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.pengingatAktif)
        assertEquals("07.00", penjadwal.jamTerjadwal)
    }

    @Test
    fun profil_matikanPengingat_alarmDibatalkan() = uji {
        val penjadwal = PenjadwalPengingatPalsu(aktifAwal = "07.00")
        val vm = ProfilViewModel(repository, penjadwal)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.pengingatAktif)
        vm.onPengingatDiubah(false)
        advanceUntilIdle()
        assertFalse(penjadwal.aktif())
        assertFalse(vm.uiState.value.pengingatAktif)
    }

    @Test
    fun profil_izinDitolak_alarmMatiDanAdaPenjelasan() = uji {
        val penjadwal = PenjadwalPengingatPalsu()
        val vm = ProfilViewModel(repository, penjadwal)
        advanceUntilIdle()
        vm.onIzinNotifikasiDitolak(permanen = false)
        assertFalse(vm.uiState.value.pengingatAktif)
        assertEquals(PeringatanIzin.DITOLAK, vm.uiState.value.peringatanIzin)
        assertFalse(vm.uiState.value.tampilkanTombolPengaturan)
        assertNull(penjadwal.jamTerjadwal)
    }

    @Test
    fun profil_izinDitolakPermanen_tawarkanPengaturan_laluHilangSetelahDiizinkan() = uji {
        val vm = ProfilViewModel(repository, PenjadwalPengingatPalsu())
        advanceUntilIdle()
        vm.onIzinNotifikasiDitolak(permanen = true)
        assertTrue(vm.uiState.value.tampilkanTombolPengaturan)
        assertNotNull(vm.uiState.value.teksPeringatanIzin)
        vm.onPengingatDiubah(true)
        advanceUntilIdle()
        assertNull(vm.uiState.value.peringatanIzin)
        assertTrue(vm.uiState.value.pengingatAktif)
    }

    @Test
    fun profil_keluar_menghapusSesiDanAlarm() = uji {
        val penjadwal = PenjadwalPengingatPalsu(aktifAwal = "07.00")
        val vm = ProfilViewModel(repository, penjadwal)
        advanceUntilIdle()
        vm.keluar()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.sudahKeluar)
        assertNull(repository.sesiAktif())
        assertNull(penjadwal.jamTerjadwal)
    }
}
