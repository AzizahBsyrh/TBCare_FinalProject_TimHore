package id.ac.uii.finalproject_timhore

import id.ac.uii.finalproject_timhore.data.AturanTbCare
import id.ac.uii.finalproject_timhore.data.CatatanDosis
import id.ac.uii.finalproject_timhore.data.DataAwal
import id.ac.uii.finalproject_timhore.data.DoseStatus
import id.ac.uii.finalproject_timhore.data.Kepatuhan
import id.ac.uii.finalproject_timhore.data.RiskLevel
import id.ac.uii.finalproject_timhore.data.TreatmentPhase
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.data.geserTanggal
import id.ac.uii.finalproject_timhore.data.namaHari
import id.ac.uii.finalproject_timhore.data.pengingat.PenjadwalPengingatAlarm
import id.ac.uii.finalproject_timhore.data.selisihHari
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/** Uji aturan kepatuhan & tanggal (fungsi murni di lapisan data). */
class KepatuhanTest {

    private val hariIni = "2026-12-21" // Senin

    @Test
    fun tanggal_geserDanSelisih() {
        assertEquals("2026-12-20", geserTanggal(hariIni, -1))
        assertEquals("2027-01-01", geserTanggal(hariIni, 11))
        assertEquals(11, selisihHari(hariIni, "2027-01-01"))
        assertEquals("Sen", namaHari(hariIni))
    }

    @Test
    fun dataAwal_kepatuhanSamaDenganLaporan() {
        val dosis = DataAwal.dosisAwal(hariIni)
        val pasien = DataAwal.profilPasien(hariIni).associate { it.id to Kepatuhan.buatPatient(it, dosis, hariIni) }
        assertEquals(86, pasien.getValue("p1").adherencePercent)
        assertEquals(43, pasien.getValue("p3").adherencePercent)
        assertEquals(RiskLevel.SEDANG, pasien.getValue("p1").risk)
        assertEquals(RiskLevel.TINGGI, pasien.getValue("p6").risk)
        assertEquals(RiskLevel.RENDAH, pasien.getValue("p5").risk)
        assertEquals(90, pasien.getValue("p1").treatmentDay)
        assertEquals(TreatmentPhase.LANJUTAN, pasien.getValue("p1").phase)
        assertEquals(TreatmentPhase.INTENSIF, pasien.getValue("p3").phase)
    }

    @Test
    fun streak_dihitungMundurSampaiHariTerlewat() {
        val dosis = listOf(1, 2, 3).map { CatatanDosis("d$it", "p1", geserTanggal(hariIni, -it), "07.00") }
        val profil = DataAwal.profilPasien(hariIni).first()
        assertEquals(3, Kepatuhan.buatPatient(profil, dosis, hariIni).streakDays)
        val denganHariIni = dosis + CatatanDosis("d0", "p1", hariIni, "07.00")
        assertEquals(4, Kepatuhan.buatPatient(profil, denganHariIni, hariIni).streakDays)
    }

    @Test
    fun tracker_hariLaluTanpaCatatanTerlewat() {
        val tracker = Kepatuhan.trackerMingguan(emptyList(), hariIni)
        assertEquals(7, tracker.size)
        assertTrue(tracker.dropLast(1).all { it.status == DoseStatus.TERLEWAT })
        assertEquals(DoseStatus.MENUNGGU, tracker.last().status)
        assertEquals("Sen", tracker.last().dayLabel)
    }

    @Test
    fun identitas_dinormalkan() {
        assertEquals("081234567890", AturanTbCare.normalkanIdentitas(UserRole.PASIEN, "0812-3456 7890"))
        assertEquals("rina@puskesmas.id", AturanTbCare.normalkanIdentitas(UserRole.PETUGAS, " Rina@Puskesmas.ID "))
    }

    @Test
    fun alarm_jamSudahLewat_dijadwalkanBesok() {
        val kalender = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 21, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val sekarang = kalender.timeInMillis
        val besok = PenjadwalPengingatAlarm.waktuBerikutnya("07.00", sekarang)
        assertEquals(23L * 60 * 60 * 1000, besok - sekarang)
        val nanti = PenjadwalPengingatAlarm.waktuBerikutnya("20.00", sekarang)
        assertEquals(12L * 60 * 60 * 1000, nanti - sekarang)
    }
}
