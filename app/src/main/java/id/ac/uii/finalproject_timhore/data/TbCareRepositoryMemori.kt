package id.ac.uii.finalproject_timhore.data

/**
 * Implementasi repository di memori (materi P15 MVVM, Langkah 2).
 * Daftar internal boleh mutable, tetapi setiap fungsi ambil...() mengembalikan salinan (toList),
 * dan setiap objek diganti lewat copy(), bukan diubah isinya.
 */
class TbCareRepositoryMemori : TbCareRepository {

    private var peran = UserRole.PASIEN
    private val pasien = DataAwal.pasien.toMutableList()
    private val laporan = DataAwal.laporanGejala.toMutableList()
    private val pesan = DataAwal.pesan.toMutableList()
    private val notifikasi = DataAwal.notifikasi.toMutableList()
    private var jamMinum: String? = null
    private var idLaporanBaru = laporan.size + 1
    private var idPesanBaru = pesan.size + 1

    // ----- Sesi -----
    override fun masuk(peran: UserRole) {
        this.peran = peran
    }

    override fun peranAktif(): UserRole = peran

    override fun namaPengguna(peran: UserRole): String = when (peran) {
        UserRole.PASIEN -> ambilPasien(idPasienAktif())?.name.orEmpty()
        UserRole.PMO -> DataAwal.NAMA_PMO
        UserRole.PETUGAS -> DataAwal.NAMA_PETUGAS
    }

    override fun idPasienAktif(): String = DataAwal.ID_PASIEN_AKTIF

    // ----- Pasien -----
    override fun ambilSemuaPasien(): List<Patient> = pasien.toList()

    override fun ambilPasien(id: String): Patient? = pasien.find { it.id == id }

    override fun ubahTandaPerluDihubungi(id: String) {
        val i = pasien.indexOfFirst { it.id == id }
        if (i < 0) return
        val p = pasien[i]
        pasien[i] = p.copy(needsContact = !p.needsContact)
    }

    // ----- Minum obat -----
    override fun sudahMinumHariIni(): Boolean = jamMinum != null

    override fun jamMinumHariIni(): String? = jamMinum

    override fun konfirmasiMinumObat(jam: String) {
        if (jamMinum != null) return
        jamMinum = jam
        val i = pasien.indexOfFirst { it.id == idPasienAktif() }
        if (i >= 0) {
            val p = pasien[i]
            pasien[i] = p.copy(streakDays = p.streakDays + 1)
        }
    }

    override fun ambilTrackerMingguan(pasienId: String): List<DayDose> {
        if (pasienId == idPasienAktif()) {
            val hariIni = jamMinum?.let { DayDose("Min", it, DoseStatus.DIMINUM) }
                ?: DayDose("Min", null, DoseStatus.MENUNGGU)
            return DataAwal.trackerPasienAktif + hariIni
        }
        // Pasien lain: sebar dosis terlewat agar tracker terlihat realistis.
        val p = ambilPasien(pasienId) ?: return emptyList()
        val hariTerlewat = listOf(1, 4, 2, 5, 0, 3, 6).take(7 - p.takenLast7)
        return DataAwal.namaHari.mapIndexed { i, hari ->
            if (i in hariTerlewat) DayDose(hari, null, DoseStatus.TERLEWAT)
            else DayDose(hari, p.doseTime, DoseStatus.DIMINUM)
        }
    }

    override fun ambilRiwayatBulanan(pasienId: String): List<DoseStatus> = List(30) { i ->
        when {
            i == 29 -> if (jamMinum != null) DoseStatus.DIMINUM else DoseStatus.MENUNGGU
            i in DataAwal.hariTerlewatBulanIni -> DoseStatus.TERLEWAT
            else -> DoseStatus.DIMINUM
        }
    }

    // ----- Gejala -----
    override fun ambilOpsiGejala(): List<SymptomOption> = DataAwal.opsiGejala

    override fun ambilSemuaLaporanGejala(): List<SymptomReport> = laporan.toList()

    override fun ambilLaporanGejala(pasienId: String): List<SymptomReport> =
        laporan.filter { it.patientId == pasienId }

    override fun kirimLaporanGejala(pasienId: String, idGejala: Set<String>, catatan: String) {
        val dipilih = DataAwal.opsiGejala.filter { it.id in idGejala }
        if (dipilih.isEmpty()) return
        laporan.add(
            0,
            SymptomReport(
                id = "r${idLaporanBaru++}",
                patientId = pasienId,
                dateLabel = "Baru saja",
                symptoms = dipilih.map { it.name },
                note = catatan.ifBlank { "-" },
                severity = dipilih.maxOf { it.severity },
            )
        )
    }

    // ----- Pesan -----
    override fun ambilPesan(pasienId: String): List<ChatMessage> =
        pesan.filter { it.patientId == pasienId }

    override fun kirimPesan(pasienId: String, teks: String, pengirim: UserRole, jam: String) {
        val nama = when (pengirim) {
            UserRole.PASIEN -> ambilPasien(pasienId)?.name.orEmpty()
            else -> namaPengguna(pengirim)
        }
        pesan.add(ChatMessage("m${idPesanBaru++}", pasienId, nama, pengirim, teks, jam))
    }

    override fun ambilTemplatePesan(): List<String> = DataAwal.templatePesan

    override fun ambilKontak(): List<Contact> = DataAwal.kontak

    // ----- Notifikasi & edukasi -----
    override fun ambilNotifikasi(peran: UserRole): List<AppNotification> =
        notifikasi.filter { it.forRole == peran }

    override fun tandaiSemuaDibaca(peran: UserRole) {
        notifikasi.replaceAll { if (it.forRole == peran) it.copy(isRead = true) else it }
    }

    override fun ambilTopikEdukasi(): List<TopikEdukasi> = DataAwal.topikEdukasi
}
