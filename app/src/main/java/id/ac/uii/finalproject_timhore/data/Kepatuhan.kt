package id.ac.uii.finalproject_timhore.data

/*
 * Aturan kepatuhan minum obat, ditulis sebagai fungsi murni (tanpa Android, tanpa database),
 * sehingga dipakai bersama oleh repository Room maupun repository memori, dan mudah diuji.
 */
object Kepatuhan {

    /** Batas hari fase intensif (2 bulan pertama). */
    const val HARI_FASE_INTENSIF = 56
    private const val JENDELA_HARI = 7

    /** Hari ke- pengobatan: hari pertama = 1. */
    fun hariKe(tanggalMulai: String, hariIni: String): Int = selisihHari(tanggalMulai, hariIni) + 1

    /**
     * Status setiap hari dari [dari] sampai [hariIni] (inklusif).
     * Hari ini yang belum diminum = MENUNGGU, hari lalu tanpa catatan = TERLEWAT.
     */
    fun statusHarian(dosis: List<CatatanDosis>, hariIni: String, jumlahHari: Int): List<Pair<String, CatatanDosis?>> {
        val perTanggal = dosis.associateBy { it.tanggal }
        return (jumlahHari - 1 downTo 0).map { mundur ->
            val tanggal = geserTanggal(hariIni, -mundur)
            tanggal to perTanggal[tanggal]
        }
    }

    private fun status(tanggal: String, catatan: CatatanDosis?, hariIni: String): DoseStatus = when {
        catatan != null -> DoseStatus.DIMINUM
        tanggal == hariIni -> DoseStatus.MENUNGGU
        else -> DoseStatus.TERLEWAT
    }

    /** Tracker 7 hari terakhir, hari ini paling kanan. */
    fun trackerMingguan(dosis: List<CatatanDosis>, hariIni: String): List<DayDose> =
        statusHarian(dosis, hariIni, JENDELA_HARI).map { (tanggal, catatan) ->
            DayDose(namaHari(tanggal), catatan?.jam, status(tanggal, catatan, hariIni))
        }

    /** Kalender 30 hari terakhir, hari ini paling akhir. */
    fun riwayatBulanan(dosis: List<CatatanDosis>, hariIni: String): List<DoseStatus> =
        statusHarian(dosis, hariIni, 30).map { (tanggal, catatan) -> status(tanggal, catatan, hariIni) }

    /** Risiko putus obat dari persentase kepatuhan 7 hari terakhir. */
    fun risiko(persenKepatuhan: Int): RiskLevel = when {
        persenKepatuhan < 60 -> RiskLevel.TINGGI
        persenKepatuhan < 90 -> RiskLevel.SEDANG
        else -> RiskLevel.RENDAH
    }

    /**
     * Menggabungkan profil yang disimpan dengan catatan dosis menjadi Patient untuk layar.
     * Kepatuhan dihitung dari 7 hari SEBELUM hari ini, supaya pagi hari (belum minum) tidak
     * langsung menurunkan persentase.
     */
    fun buatPatient(profil: ProfilPasien, dosis: List<CatatanDosis>, hariIni: String): Patient {
        val milikPasien = dosis.filter { it.pasienId == profil.id }
        val tanggalDiminum = milikPasien.map { it.tanggal }.toSet()
        val hariKe = hariKe(profil.tanggalMulai, hariIni).coerceAtLeast(1)

        // Jendela 7 hari sebelum hari ini, tetapi tidak sebelum tanggal mulai.
        val jendela = (1..JENDELA_HARI).map { geserTanggal(hariIni, -it) }
            .filter { selisihHari(profil.tanggalMulai, it) >= 0 }
        val diminum = jendela.count { it in tanggalDiminum }
        val persen = if (jendela.isEmpty()) 100 else Math.round(diminum * 100f / jendela.size)

        // Beruntun: hitung mundur dari hari ini (bila sudah minum) atau kemarin.
        var tanggal = if (hariIni in tanggalDiminum) hariIni else geserTanggal(hariIni, -1)
        var beruntun = 0
        while (tanggal in tanggalDiminum) {
            beruntun++
            tanggal = geserTanggal(tanggal, -1)
        }

        return Patient(
            id = profil.id,
            name = profil.name,
            tbId = profil.tbId,
            age = profil.age,
            gender = profil.gender,
            phone = profil.phone,
            address = profil.address,
            puskesmas = profil.puskesmas,
            phase = if (hariKe <= HARI_FASE_INTENSIF) TreatmentPhase.INTENSIF else TreatmentPhase.LANJUTAN,
            treatmentDay = hariKe.coerceAtMost(profil.totalDays),
            totalDays = profil.totalDays,
            regimen = profil.regimen,
            doseTime = profil.doseTime,
            pillStockDays = profil.pillStockDays,
            takenLast7 = diminum,
            adherencePercent = persen,
            missedDoses = jendela.size - diminum,
            streakDays = beruntun,
            lastSymptom = profil.lastSymptom,
            risk = risiko(persen),
            pmoName = profil.pmoName,
            needsContact = profil.needsContact,
        )
    }
}
