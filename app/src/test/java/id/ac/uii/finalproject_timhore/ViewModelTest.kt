package id.ac.uii.finalproject_timhore

import id.ac.uii.finalproject_timhore.data.DoseStatus
import id.ac.uii.finalproject_timhore.data.RiskLevel
import id.ac.uii.finalproject_timhore.data.SymptomSeverity
import id.ac.uii.finalproject_timhore.data.TbCareRepositoryMemori
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.ui.auth.LoginViewModel
import id.ac.uii.finalproject_timhore.ui.auth.RegisterViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.ChatViewModel
import id.ac.uii.finalproject_timhore.ui.bersama.NotifikasiViewModel
import id.ac.uii.finalproject_timhore.ui.pasien.BerandaViewModel
import id.ac.uii.finalproject_timhore.ui.pasien.DialogBeranda
import id.ac.uii.finalproject_timhore.ui.pasien.GejalaUiState
import id.ac.uii.finalproject_timhore.ui.pasien.GejalaViewModel
import id.ac.uii.finalproject_timhore.ui.petugas.DaftarPasienViewModel
import id.ac.uii.finalproject_timhore.ui.petugas.DetailPasienViewModel
import id.ac.uii.finalproject_timhore.ui.petugas.SaringanPasien
import id.ac.uii.finalproject_timhore.ui.pmo.DashboardPmoViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Uji aturan di ViewModel tanpa menjalankan aplikasi (materi P15:
 * "menguji ViewModel cukup memanggil fungsinya"). Jalankan: ./gradlew test
 */
class ViewModelTest {

    private lateinit var repository: TbCareRepositoryMemori
    private val jamPalsu = { "07.05" }

    @Before
    fun siapkan() {
        repository = TbCareRepositoryMemori()
    }

    // ---------- Login ----------

    @Test
    fun login_identitasKosong_ditolak() {
        val vm = LoginViewModel(repository)
        assertNull(vm.masuk())
        assertEquals("Nomor HP belum diisi.", vm.uiState.pesanKesalahan)
    }

    @Test
    fun login_sandiPendek_ditolak() {
        val vm = LoginViewModel(repository)
        vm.onIdentitasBerubah("0812")
        vm.onKataSandiBerubah("12")
        assertNull(vm.masuk())
        assertNotNull(vm.uiState.pesanKesalahan)
    }

    @Test
    fun login_mengetikMembersihkanPesanKesalahan() {
        val vm = LoginViewModel(repository)
        vm.masuk()
        vm.onIdentitasBerubah("0")
        assertNull(vm.uiState.pesanKesalahan)
    }

    @Test
    fun login_valid_menyimpanPeranDiRepository() {
        val vm = LoginViewModel(repository)
        vm.onPeranBerubah(UserRole.PETUGAS)
        vm.onIdentitasBerubah("rina@puskesmas.id")
        vm.onKataSandiBerubah("rahasia")
        assertEquals(UserRole.PETUGAS, vm.masuk())
        assertEquals(UserRole.PETUGAS, repository.peranAktif())
        assertEquals("", vm.uiState.kataSandi)
    }

    @Test
    fun login_labelIdentitasMengikutiPeran() {
        val vm = LoginViewModel(repository)
        vm.onPeranBerubah(UserRole.PETUGAS)
        assertEquals("NIP / Email", vm.uiState.labelIdentitas)
    }

    // ---------- Daftar ----------

    @Test
    fun daftar_tombolPadamSampaiSemuaTerisi() {
        val vm = RegisterViewModel()
        assertFalse(vm.uiState.bisaDaftar)
        vm.onNamaBerubah("Agus")
        vm.onNomorHpBerubah("081234567890")
        vm.onIdTbBerubah("TB-1")
        vm.onKataSandiBerubah("rahasia")
        assertFalse(vm.uiState.bisaDaftar)
        vm.onSetujuDiubah(true)
        assertTrue(vm.uiState.bisaDaftar)
    }

    @Test
    fun daftar_nomorHpPendek_ditolak() {
        val vm = RegisterViewModel()
        vm.onNamaBerubah("Agus")
        vm.onNomorHpBerubah("0812")
        vm.daftar()
        assertEquals("Nomor HP minimal 10 digit.", vm.uiState.pesanKesalahan)
        assertFalse(vm.uiState.berhasil)
    }

    @Test
    fun daftar_nomorHpHanyaMenerimaAngka() {
        val vm = RegisterViewModel()
        vm.onNomorHpBerubah("08ab12")
        assertEquals("0812", vm.uiState.nomorHp)
    }

    // ---------- Beranda ----------

    @Test
    fun beranda_konfirmasiMinum_mencatatJamDanMenutupDialog() {
        val vm = BerandaViewModel(repository, jamPalsu)
        vm.onBukaKonfirmasi()
        assertEquals(DialogBeranda.KONFIRMASI_MINUM, vm.uiState.dialog)
        vm.konfirmasiMinum()
        assertTrue(vm.uiState.sudahMinum)
        assertEquals("07.05", vm.uiState.jamMinumHariIni)
        assertNull(vm.uiState.dialog)
        assertNotNull(vm.uiState.pesanInfo)
    }

    @Test
    fun beranda_konfirmasiDuaKali_streakHanyaBertambahSekali() {
        val vm = BerandaViewModel(repository, jamPalsu)
        val streakAwal = vm.uiState.pasien!!.streakDays
        vm.konfirmasiMinum()
        vm.konfirmasiMinum()
        assertEquals(streakAwal + 1, vm.uiState.pasien!!.streakDays)
    }

    @Test
    fun beranda_sudahMinum_dialogKonfirmasiTidakDibuka() {
        val vm = BerandaViewModel(repository, jamPalsu)
        vm.konfirmasiMinum()
        vm.onBukaKonfirmasi()
        assertNull(vm.uiState.dialog)
    }

    @Test
    fun beranda_konfirmasi_terlihatDiDashboardPmo() {
        BerandaViewModel(repository, jamPalsu).konfirmasiMinum()
        val pmo = DashboardPmoViewModel(repository, jamPalsu)
        assertTrue(pmo.uiState.sudahMinumHariIni)
        assertEquals(DoseStatus.DIMINUM, pmo.uiState.mingguan.last().status)
    }

    // ---------- Gejala ----------

    @Test
    fun gejala_kirimTanpaPilihan_ditolak() {
        val vm = GejalaViewModel(repository)
        vm.kirimLaporan()
        assertEquals("Pilih minimal satu gejala.", vm.uiState.pesanKesalahan)
    }

    @Test
    fun gejala_pilihDuaKali_kembaliTidakTerpilih() {
        val vm = GejalaViewModel(repository)
        vm.onGejalaDiubah("mual")
        vm.onGejalaDiubah("mual")
        assertEquals(0, vm.uiState.jumlahTerpilih)
    }

    @Test
    fun gejala_catatanTerlaluPanjang_tidakBisaKirim() {
        val vm = GejalaViewModel(repository)
        vm.onGejalaDiubah("mual")
        vm.onCatatanBerubah("a".repeat(GejalaUiState.MAKS_CATATAN + 1))
        assertFalse(vm.uiState.bisaKirim)
    }

    @Test
    fun gejala_kirimGejalaBahaya_masukRiwayatDanDrafKosong() {
        val vm = GejalaViewModel(repository)
        val jumlahAwal = vm.uiState.riwayat.size
        vm.onGejalaDiubah("kuning")
        assertTrue(vm.uiState.adaGejalaBahaya)
        vm.onCatatanBerubah("Mata kuning")
        vm.kirimLaporan()
        assertEquals(jumlahAwal + 1, vm.uiState.riwayat.size)
        assertEquals(SymptomSeverity.BAHAYA, vm.uiState.riwayat.first().severity)
        assertTrue(vm.uiState.terpilih.isEmpty())
        assertEquals("", vm.uiState.catatan)
    }

    // ---------- Petugas ----------

    @Test
    fun daftarPasien_saringanRisikoTinggi() {
        val vm = DaftarPasienViewModel(repository)
        vm.onSaringanBerubah(SaringanPasien.TINGGI)
        assertTrue(vm.uiState.pasienTampil.isNotEmpty())
        assertTrue(vm.uiState.pasienTampil.all { it.risk == RiskLevel.TINGGI })
    }

    @Test
    fun daftarPasien_pencarianTidakPekaHurufBesar() {
        val vm = DaftarPasienViewModel(repository)
        vm.onKataKunciBerubah("dedi")
        assertEquals(listOf("p3"), vm.uiState.pasienTampil.map { it.id })
    }

    @Test
    fun daftarPasien_diurutkanDariRisikoTertinggi() {
        val vm = DaftarPasienViewModel(repository)
        assertEquals(RiskLevel.TINGGI, vm.uiState.pasienTampil.first().risk)
        assertEquals(RiskLevel.RENDAH, vm.uiState.pasienTampil.last().risk)
    }

    @Test
    fun detailPasien_tandaPerluDihubungi_terbacaDiDaftar() {
        val detail = DetailPasienViewModel(repository, "p1")
        assertFalse(detail.uiState.pasien!!.needsContact)
        detail.ubahTandaPerluDihubungi()
        assertTrue(detail.uiState.pasien!!.needsContact)
        val daftar = DaftarPasienViewModel(repository)
        daftar.onSaringanBerubah(SaringanPasien.HUBUNGI)
        assertTrue(daftar.uiState.pasienTampil.any { it.id == "p1" })
    }

    // ---------- Pesan & notifikasi ----------

    @Test
    fun chat_drafKosong_tidakTerkirim() {
        val vm = ChatViewModel(repository, "p1", jamPalsu)
        val jumlahAwal = vm.uiState.pesan.size
        vm.onDrafBerubah("   ")
        vm.kirim()
        assertEquals(jumlahAwal, vm.uiState.pesan.size)
    }

    @Test
    fun chat_kirimPesan_masukDaftarDanDrafKosong() {
        repository.masuk(UserRole.PMO)
        val vm = ChatViewModel(repository, "p1", jamPalsu)
        val jumlahAwal = vm.uiState.pesan.size
        vm.onTemplateDipilih("Semangat!")
        vm.kirim()
        assertEquals(jumlahAwal + 1, vm.uiState.pesan.size)
        assertEquals(UserRole.PMO, vm.uiState.pesan.last().senderRole)
        assertEquals("", vm.uiState.draf)
    }

    @Test
    fun notifikasi_tandaiSemuaDibaca() {
        repository.masuk(UserRole.PASIEN)
        val vm = NotifikasiViewModel(repository)
        assertTrue(vm.uiState.jumlahBelumDibaca > 0)
        vm.tandaiSemuaDibaca()
        assertEquals(0, vm.uiState.jumlahBelumDibaca)
    }
}
