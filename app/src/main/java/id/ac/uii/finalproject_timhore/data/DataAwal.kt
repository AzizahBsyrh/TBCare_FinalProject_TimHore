package id.ac.uii.finalproject_timhore.data

/**
 * Data contoh. Isinya sama dengan data demo di Supabase (fungsi reset_data_demo).
 * Dibaca oleh TbCareRepositoryMemori, preview, dan unit test. Opsi gejala, template pesan,
 * kontak, dan topik edukasi adalah konten tetap aplikasi, jadi juga dibaca oleh repository Room.
 */
object DataAwal {

    const val ID_PASIEN_AKTIF = "p1"
    const val NAMA_PMO = "Ibu Siti"
    const val NAMA_PETUGAS = "Bidan Rina, S.Tr.Keb"

    /** Akun demo yang sama dengan di Supabase (kata sandi semua akun: 1234). */
    const val SANDI_DEMO = "1234"
    const val HP_PASIEN_DEMO = "081234567890"
    const val HP_PMO_DEMO = "081200001111"
    const val EMAIL_PETUGAS_DEMO = "rina@puskesmas.id"

    /** Profil pasien contoh. Tanggal mulai dihitung mundur dari [hariIni] agar hari ke- selalu sama. */
    fun profilPasien(hariIni: String = tanggalHariIni()) = listOf(
        ProfilPasien(
            id = "p1", name = "Agus Santoso", tbId = "#TB-MLT-2023-0", age = 42, gender = "Laki-laki",
            phone = "0812-3456-7890", address = "Jl. Melati No. 12, Sleman", puskesmas = "Puskesmas Melati",
            tanggalMulai = geserTanggal(hariIni, -89), regimen = "2 KDT (Isoniazid & Rifampisin)",
            doseTime = "07.00", pillStockDays = 12, lastSymptom = "Pusing ringan & urine kemerahan",
            pmoName = "Ibu Siti",
        ),
        ProfilPasien(
            id = "p2", name = "Sri Wahyuni", tbId = "#TB-MLT-2023-1", age = 35, gender = "Perempuan",
            phone = "0813-1111-2222", address = "Jl. Kenanga No. 4, Sleman", puskesmas = "Puskesmas Melati",
            tanggalMulai = geserTanggal(hariIni, -19), regimen = "4 KDT (RHZE)",
            doseTime = "06.30", pillStockDays = 9, lastSymptom = "Mual ringan", pmoName = "Pak Budi",
        ),
        ProfilPasien(
            id = "p3", name = "Dedi Kurniawan", tbId = "#TB-MLT-2023-2", age = 51, gender = "Laki-laki",
            phone = "0857-3333-4444", address = "Jl. Anggrek No. 9, Sleman", puskesmas = "Puskesmas Melati",
            tanggalMulai = geserTanggal(hariIni, -32), regimen = "4 KDT (RHZE)",
            doseTime = "07.30", pillStockDays = 3, lastSymptom = "Kulit & mata menguning",
            pmoName = "Ibu Ani", needsContact = true,
        ),
        ProfilPasien(
            id = "p4", name = "Rahmat Hidayat", tbId = "#TB-MLT-2023-3", age = 28, gender = "Laki-laki",
            phone = "0821-5555-6666", address = "Jl. Mawar No. 21, Sleman", puskesmas = "Puskesmas Melati",
            tanggalMulai = geserTanggal(hariIni, -119), regimen = "2 KDT (Isoniazid & Rifampisin)",
            doseTime = "20.00", pillStockDays = 15, lastSymptom = "Kesemutan di kaki", pmoName = "Ibu Lastri",
        ),
        ProfilPasien(
            id = "p5", name = "Nur Aini", tbId = "#TB-MLT-2023-4", age = 23, gender = "Perempuan",
            phone = "0819-7777-8888", address = "Jl. Dahlia No. 2, Sleman", puskesmas = "Puskesmas Melati",
            tanggalMulai = geserTanggal(hariIni, -159), regimen = "2 KDT (Isoniazid & Rifampisin)",
            doseTime = "07.00", pillStockDays = 20, lastSymptom = "Tidak ada keluhan", pmoName = "Pak Joko",
        ),
        ProfilPasien(
            id = "p6", name = "Bambang Purnomo", tbId = "#TB-MLT-2023-5", age = 60, gender = "Laki-laki",
            phone = "0878-9999-0000", address = "Jl. Cempaka No. 7, Sleman", puskesmas = "Puskesmas Melati",
            tanggalMulai = geserTanggal(hariIni, -9), regimen = "4 KDT (RHZE)",
            doseTime = "08.00", pillStockDays = 4, lastSymptom = "Sesak napas", pmoName = "Ibu Wati",
        ),
    )

    /** Hari terlewat tiap pasien, dihitung mundur dari hari ini (1 = kemarin). Sama dengan seed Supabase. */
    private val hariTerlewat = mapOf(
        "p1" to setOf(5, 18, 25),
        "p2" to emptySet(),
        "p3" to setOf(1, 2, 4, 6, 12, 15),
        "p4" to setOf(3, 6, 20),
        "p5" to emptySet(),
        "p6" to setOf(1, 3, 5),
    )

    /** Catatan dosis 30 hari terakhir sampai kemarin. */
    fun dosisAwal(hariIni: String = tanggalHariIni()): List<CatatanDosis> =
        profilPasien(hariIni).flatMap { p ->
            (1..30)
                .filter { it !in hariTerlewat[p.id].orEmpty() }
                .map { geserTanggal(hariIni, -it) }
                .filter { selisihHari(p.tanggalMulai, it) >= 0 }
                .map { CatatanDosis("${p.id}_$it", p.id, it, p.doseTime) }
        }

    /** Pasien contoh dalam bentuk siap tampil (untuk preview). */
    val pasien: List<Patient>
        get() {
            val hariIni = tanggalHariIni()
            val dosis = dosisAwal(hariIni)
            return profilPasien(hariIni).map { Kepatuhan.buatPatient(it, dosis, hariIni) }
        }

    /** Tracker 7 hari contoh (untuk preview). */
    fun trackerContoh(pasienId: String = ID_PASIEN_AKTIF): List<DayDose> =
        Kepatuhan.trackerMingguan(dosisAwal().filter { it.pasienId == pasienId }, tanggalHariIni())

    /** Kalender 30 hari contoh (untuk preview). */
    fun bulananContoh(pasienId: String = ID_PASIEN_AKTIF): List<DoseStatus> =
        Kepatuhan.riwayatBulanan(dosisAwal().filter { it.pasienId == pasienId }, tanggalHariIni())

    private const val JAM = 60L * 60 * 1000

    val opsiGejala = listOf(
        SymptomOption("mual", "Mual", "Sensasi perut tidak nyaman atau mual ringan", SymptomSeverity.WAJAR,
            "Minum air hangat, konsumsi obat sebelum tidur, atau minum bersama sedikit camilan ringan (biskuit/pisang)."),
        SymptomOption("gatal", "Kulit Gatal", "Rasa gatal ringan atau bintik kemerahan di badan", SymptomSeverity.WAJAR,
            "Gunakan bedak/lotion calamine, kenakan pakaian longgar berbahan katun lembut, dan hindari menggaruk kulit."),
        SymptomOption("urine", "Urine Kemerahan", "Air seni berwarna oranye atau kemerahan", SymptomSeverity.WAJAR,
            "Normal & tidak berbahaya! Warna kemerahan adalah reaksi wajar efek metabolisme obat Rifampisin. Tetap teruskan minum obat rutin!"),
        SymptomOption("pusing", "Pusing", "Rasa melayang ringan atau pegal pada persendian", SymptomSeverity.PANTAU,
            "Istirahat cukup dan perbanyak minum air putih. Laporkan bila pusing tidak membaik dalam 3 hari."),
        SymptomOption("kesemutan", "Kesemutan", "Rasa kesemutan atau kebas di tangan/kaki", SymptomSeverity.PANTAU,
            "Bisa terkait obat Isoniazid. Sampaikan ke petugas, biasanya perlu tambahan vitamin B6."),
        SymptomOption("kuning", "Kulit / Mata Kuning", "Kulit atau bagian putih mata menguning", SymptomSeverity.BAHAYA,
            "Tanda gangguan hati. Hentikan sementara obat dan segera periksa ke puskesmas hari ini."),
        SymptomOption("sesak", "Sesak Napas Berat", "Napas terasa berat atau nyeri dada hebat", SymptomSeverity.BAHAYA,
            "Segera ke IGD atau puskesmas terdekat dan hubungi petugas TB."),
        SymptomOption("penglihatan", "Gangguan Penglihatan", "Pandangan kabur atau sulit membedakan warna", SymptomSeverity.BAHAYA,
            "Bisa terkait obat Etambutol. Segera periksakan ke puskesmas."),
    )

    fun laporanGejala(sekarang: Long = System.currentTimeMillis()) = listOf(
        SymptomReport("r1", "p1", sekarang - 2 * JAM, listOf("Pusing", "Urine Kemerahan"),
            "Keluhan pusing ringan dan urine kemerahan", SymptomSeverity.WAJAR),
        SymptomReport("r2", "p3", sekarang - 3 * JAM, listOf("Kulit / Mata Kuning"),
            "Mata terlihat kuning sejak kemarin", SymptomSeverity.BAHAYA),
        SymptomReport("r3", "p6", sekarang - 20 * JAM, listOf("Sesak Napas Berat"),
            "Sesak saat naik tangga", SymptomSeverity.BAHAYA),
        SymptomReport("r4", "p4", sekarang - 26 * JAM, listOf("Kesemutan"),
            "Kaki sering kebas", SymptomSeverity.PANTAU),
        SymptomReport("r5", "p2", sekarang - 50 * JAM, listOf("Mual"),
            "Mual setelah minum obat pagi", SymptomSeverity.WAJAR),
        SymptomReport("r6", "p1", sekarang - 9 * 24 * JAM, listOf("Mual"),
            "Mual ringan setelah sarapan", SymptomSeverity.WAJAR),
    )

    val templatePesan = listOf(
        "Semangat ya, sudah setengah jalan! 💪",
        "Jangan lupa minum obat pagi ini ya.",
        "Kalau ada keluhan, langsung cerita ya.",
        "Bangga sama kamu, terus lanjutkan sampai sembuh!",
    )

    fun pesan(sekarang: Long = System.currentTimeMillis()) = listOf(
        ChatMessage("m1", "p1", NAMA_PMO, UserRole.PMO, "Pagi Pak, jangan lupa obatnya jam 7 ya 😊", sekarang - 5 * JAM),
        ChatMessage("m2", "p1", "Agus Santoso", UserRole.PASIEN, "Siap Bu, sudah saya siapkan.", sekarang - 5 * JAM + 300_000),
        ChatMessage("m3", "p1", NAMA_PETUGAS, UserRole.PETUGAS,
            "Pak Agus, urine kemerahan itu wajar karena Rifampisin. Tetap lanjutkan obatnya ya.", sekarang - 2 * JAM),
        ChatMessage("m4", "p3", NAMA_PETUGAS, UserRole.PETUGAS,
            "Pak Dedi, mohon datang ke puskesmas hari ini untuk cek fungsi hati.", sekarang - 3 * JAM),
    )

    val kontak = listOf(
        Contact(NAMA_PMO, "PMO Utama • Keluarga", "0812-0000-1111"),
        Contact(NAMA_PETUGAS, "Nakes TB Puskesmas Melati", "0274-123456"),
    )

    fun notifikasi(sekarang: Long = System.currentTimeMillis()) = listOf(
        AppNotification("n1", "Waktunya minum obat", "Jadwal OAT pukul 07.00. Jangan lupa konfirmasi ya!", sekarang - 6 * JAM, NotificationType.DOSIS, UserRole.PASIEN, "p1"),
        AppNotification("n2", "Pesan dari Ibu Siti", "Pagi Pak, jangan lupa obatnya jam 7 ya 😊", sekarang - 5 * JAM, NotificationType.PESAN, UserRole.PASIEN, "p1"),
        AppNotification("n3", "Stok obat menipis", "Sisa obat 12 hari. Jadwalkan ambil obat ke puskesmas.", sekarang - 24 * JAM, NotificationType.SISTEM, UserRole.PASIEN, "p1", isRead = true),
        AppNotification("n4", "Dosis terlewat", "Agus belum mengonfirmasi minum obat 5 hari lalu.", sekarang - 5 * 24 * JAM, NotificationType.DOSIS, UserRole.PMO, "p1"),
        AppNotification("n5", "Laporan gejala baru", "Agus melaporkan pusing ringan dan urine kemerahan.", sekarang - 2 * JAM, NotificationType.GEJALA, UserRole.PMO, "p1"),
        AppNotification("n7", "Gejala berbahaya", "Dedi Kurniawan melaporkan kulit & mata menguning.", sekarang - 3 * JAM, NotificationType.GEJALA, UserRole.PETUGAS, "p3"),
        AppNotification("n8", "Risiko putus obat", "Bambang Purnomo melewatkan 3 dosis minggu ini.", sekarang - 24 * JAM, NotificationType.DOSIS, UserRole.PETUGAS, "p6"),
        AppNotification("n9", "Stok obat pasien menipis", "Dedi Kurniawan: sisa obat 3 hari.", sekarang - 24 * JAM, NotificationType.SISTEM, UserRole.PETUGAS, "p3", isRead = true),
    )

    val topikEdukasi = listOf(
        TopikEdukasi("Apa itu TBC?",
            "Tuberkulosis (TBC) adalah penyakit menular yang disebabkan bakteri Mycobacterium tuberculosis. TBC bisa disembuhkan dengan minum obat secara teratur sampai tuntas."),
        TopikEdukasi("Fase Intensif (2 bulan pertama)",
            "Obat diminum setiap hari untuk membunuh sebagian besar kuman dengan cepat. Biasanya keluhan batuk mulai membaik di fase ini."),
        TopikEdukasi("Fase Lanjutan (4 bulan berikutnya)",
            "Obat tetap diminum untuk membunuh kuman yang tersisa. Jangan berhenti walau sudah merasa sehat, agar tidak menjadi TBC resisten obat (TBC RO)."),
        TopikEdukasi("Efek samping yang wajar",
            "Urine kemerahan, mual ringan, dan gatal ringan umumnya wajar. Tetap minum obat dan catat di menu Gejala."),
        TopikEdukasi("Kapan harus segera ke faskes?",
            "Bila kulit/mata menguning, sesak napas berat, gangguan penglihatan, atau muntah terus-menerus, segera hubungi petugas puskesmas."),
        TopikEdukasi("Peran PMO",
            "Pengawas Menelan Obat memastikan pasien minum obat setiap hari, memberi semangat, dan mengingatkan jadwal kontrol ke puskesmas."),
    )
}
