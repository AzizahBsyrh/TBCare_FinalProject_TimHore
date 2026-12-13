package id.ac.uii.finalproject_timhore.data

/**
 * Data contoh (dummy) selama backend belum ada.
 * Hanya dibaca oleh TbCareRepositoryMemori dan oleh preview/test, tidak oleh layar.
 */
object DataAwal {

    const val ID_PASIEN_AKTIF = "p1"
    const val NAMA_PMO = "Ibu Siti"
    const val NAMA_PETUGAS = "Bidan Rina, S.Tr.Keb"

    val pasien = listOf(
        Patient(
            id = "p1", name = "Agus Santoso", tbId = "#TB-MLT-2023-0", age = 42, gender = "Laki-laki",
            phone = "0812-3456-7890", address = "Jl. Melati No. 12, Sleman", puskesmas = "Puskesmas Melati",
            phase = TreatmentPhase.LANJUTAN, treatmentDay = 45, regimen = "2 KDT (Isoniazid & Rifampisin)",
            doseTime = "07.00", pillStockDays = 12, takenLast7 = 6, adherencePercent = 86, missedDoses = 1,
            streakDays = 45, lastSymptom = "Pusing ringan & urine kemerahan", risk = RiskLevel.SEDANG,
            pmoName = "Ibu Siti",
        ),
        Patient(
            id = "p2", name = "Sri Wahyuni", tbId = "#TB-MLT-2023-1", age = 35, gender = "Perempuan",
            phone = "0813-1111-2222", address = "Jl. Kenanga No. 4, Sleman", puskesmas = "Puskesmas Melati",
            phase = TreatmentPhase.INTENSIF, treatmentDay = 20, regimen = "4 KDT (RHZE)",
            doseTime = "06.30", pillStockDays = 9, takenLast7 = 7, adherencePercent = 100, missedDoses = 0,
            streakDays = 20, lastSymptom = "Mual ringan", risk = RiskLevel.RENDAH, pmoName = "Pak Budi",
        ),
        Patient(
            id = "p3", name = "Dedi Kurniawan", tbId = "#TB-MLT-2023-2", age = 51, gender = "Laki-laki",
            phone = "0857-3333-4444", address = "Jl. Anggrek No. 9, Sleman", puskesmas = "Puskesmas Melati",
            phase = TreatmentPhase.INTENSIF, treatmentDay = 33, regimen = "4 KDT (RHZE)",
            doseTime = "07.30", pillStockDays = 3, takenLast7 = 3, adherencePercent = 43, missedDoses = 4,
            streakDays = 0, lastSymptom = "Kulit & mata menguning", risk = RiskLevel.TINGGI,
            pmoName = "Ibu Ani", needsContact = true,
        ),
        Patient(
            id = "p4", name = "Rahmat Hidayat", tbId = "#TB-MLT-2023-3", age = 28, gender = "Laki-laki",
            phone = "0821-5555-6666", address = "Jl. Mawar No. 21, Sleman", puskesmas = "Puskesmas Melati",
            phase = TreatmentPhase.LANJUTAN, treatmentDay = 120, regimen = "2 KDT (Isoniazid & Rifampisin)",
            doseTime = "20.00", pillStockDays = 15, takenLast7 = 5, adherencePercent = 71, missedDoses = 2,
            streakDays = 2, lastSymptom = "Kesemutan di kaki", risk = RiskLevel.SEDANG, pmoName = "Ibu Lastri",
        ),
        Patient(
            id = "p5", name = "Nur Aini", tbId = "#TB-MLT-2023-4", age = 23, gender = "Perempuan",
            phone = "0819-7777-8888", address = "Jl. Dahlia No. 2, Sleman", puskesmas = "Puskesmas Melati",
            phase = TreatmentPhase.LANJUTAN, treatmentDay = 160, regimen = "2 KDT (Isoniazid & Rifampisin)",
            doseTime = "07.00", pillStockDays = 20, takenLast7 = 7, adherencePercent = 100, missedDoses = 0,
            streakDays = 160, lastSymptom = "Tidak ada keluhan", risk = RiskLevel.RENDAH, pmoName = "Pak Joko",
        ),
        Patient(
            id = "p6", name = "Bambang Purnomo", tbId = "#TB-MLT-2023-5", age = 60, gender = "Laki-laki",
            phone = "0878-9999-0000", address = "Jl. Cempaka No. 7, Sleman", puskesmas = "Puskesmas Melati",
            phase = TreatmentPhase.INTENSIF, treatmentDay = 10, regimen = "4 KDT (RHZE)",
            doseTime = "08.00", pillStockDays = 4, takenLast7 = 4, adherencePercent = 57, missedDoses = 3,
            streakDays = 1, lastSymptom = "Sesak napas", risk = RiskLevel.TINGGI, pmoName = "Ibu Wati",
        ),
    )

    /** Tracker pasien aktif untuk Sen–Sab; hari ini (Min) ditambahkan repository sesuai status konfirmasi. */
    val trackerPasienAktif = listOf(
        DayDose("Sen", "07.15", DoseStatus.DIMINUM),
        DayDose("Sel", null, DoseStatus.TERLEWAT),
        DayDose("Rab", "07.05", DoseStatus.DIMINUM),
        DayDose("Kam", "07.10", DoseStatus.DIMINUM),
        DayDose("Jum", "07.30", DoseStatus.DIMINUM),
        DayDose("Sab", "07.12", DoseStatus.DIMINUM),
    )

    val namaHari = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    /** Hari ke berapa (0..29) dalam 30 hari terakhir yang terlewat. */
    val hariTerlewatBulanIni = setOf(4, 17, 24)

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

    val laporanGejala = listOf(
        SymptomReport("r1", "p1", "Hari ini, 08.30", listOf("Pusing", "Urine Kemerahan"),
            "Keluhan pusing ringan dan urine kemerahan", SymptomSeverity.WAJAR),
        SymptomReport("r2", "p3", "Hari ini, 07.10", listOf("Kulit / Mata Kuning"),
            "Mata terlihat kuning sejak kemarin", SymptomSeverity.BAHAYA),
        SymptomReport("r3", "p6", "Kemarin, 19.45", listOf("Sesak Napas Berat"),
            "Sesak saat naik tangga", SymptomSeverity.BAHAYA),
        SymptomReport("r4", "p4", "Kemarin, 10.00", listOf("Kesemutan"),
            "Kaki sering kebas", SymptomSeverity.PANTAU),
        SymptomReport("r5", "p2", "2 hari lalu", listOf("Mual"),
            "Mual setelah minum obat pagi", SymptomSeverity.WAJAR),
        SymptomReport("r6", "p1", "10 Nov", listOf("Mual"),
            "Mual ringan setelah sarapan", SymptomSeverity.WAJAR),
    )

    val templatePesan = listOf(
        "Semangat ya, sudah setengah jalan! 💪",
        "Jangan lupa minum obat pagi ini ya.",
        "Kalau ada keluhan, langsung cerita ya.",
        "Bangga sama kamu, terus lanjutkan sampai sembuh!",
    )

    val pesan = listOf(
        ChatMessage("m1", "p1", NAMA_PMO, UserRole.PMO, "Pagi Pak, jangan lupa obatnya jam 7 ya 😊", "06.45"),
        ChatMessage("m2", "p1", "Agus Santoso", UserRole.PASIEN, "Siap Bu, sudah saya siapkan.", "06.50"),
        ChatMessage("m3", "p1", NAMA_PETUGAS, UserRole.PETUGAS,
            "Pak Agus, urine kemerahan itu wajar karena Rifampisin. Tetap lanjutkan obatnya ya.", "09.10"),
        ChatMessage("m4", "p3", NAMA_PETUGAS, UserRole.PETUGAS,
            "Pak Dedi, mohon datang ke puskesmas hari ini untuk cek fungsi hati.", "08.00"),
    )

    val kontak = listOf(
        Contact(NAMA_PMO, "PMO Utama • Keluarga", "0812-0000-1111"),
        Contact(NAMA_PETUGAS, "Nakes TB Puskesmas Melati", "0274-123456"),
    )

    val notifikasi = listOf(
        AppNotification("n1", "Waktunya minum obat", "Jadwal OAT pukul 07.00. Jangan lupa konfirmasi ya!", "06.55", NotificationType.DOSIS, UserRole.PASIEN),
        AppNotification("n2", "Pesan dari Ibu Siti", "Pagi Pak, jangan lupa obatnya jam 7 ya 😊", "06.45", NotificationType.PESAN, UserRole.PASIEN),
        AppNotification("n3", "Stok obat menipis", "Sisa obat 12 hari. Jadwalkan ambil obat ke puskesmas.", "Kemarin", NotificationType.SISTEM, UserRole.PASIEN, isRead = true),
        AppNotification("n4", "Dosis terlewat", "Agus belum mengonfirmasi minum obat hari Selasa, 15 Nov.", "15 Nov", NotificationType.DOSIS, UserRole.PMO),
        AppNotification("n5", "Laporan gejala baru", "Agus melaporkan pusing ringan dan urine kemerahan.", "08.30", NotificationType.GEJALA, UserRole.PMO),
        AppNotification("n6", "Agus sudah minum obat", "Dikonfirmasi pukul 07.12 hari Sabtu.", "Sab", NotificationType.DOSIS, UserRole.PMO, isRead = true),
        AppNotification("n7", "Gejala berbahaya", "Dedi Kurniawan melaporkan kulit & mata menguning.", "07.10", NotificationType.GEJALA, UserRole.PETUGAS),
        AppNotification("n8", "Risiko putus obat", "Bambang Purnomo melewatkan 3 dosis minggu ini.", "Kemarin", NotificationType.DOSIS, UserRole.PETUGAS),
        AppNotification("n9", "Stok obat pasien menipis", "Dedi Kurniawan: sisa obat 3 hari.", "Kemarin", NotificationType.SISTEM, UserRole.PETUGAS, isRead = true),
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
