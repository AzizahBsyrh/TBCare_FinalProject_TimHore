package id.ac.uii.finalproject_timhore.data

/**
 * Aturan bisnis yang sama untuk semua repository: bentuk laporan gejala dan notifikasi
 * yang dibuat ketika pasien/PMO/petugas melakukan sesuatu. Fungsi murni, mudah diuji.
 */
object AturanTbCare {

    /** Membuat laporan dari id gejala terpilih, atau null bila tidak ada gejala yang dikenali. */
    fun buatLaporan(pasienId: String, idGejala: Set<String>, catatan: String, sekarang: Long): SymptomReport? {
        val dipilih = DataAwal.opsiGejala.filter { it.id in idGejala }
        if (dipilih.isEmpty()) return null
        return SymptomReport(
            id = idBaru("r"),
            patientId = pasienId,
            dibuat = sekarang,
            symptoms = dipilih.map { it.name },
            note = catatan.ifBlank { "-" },
            severity = dipilih.maxOf { it.severity },
        )
    }

    /** Notifikasi untuk PMO saat pasien mengonfirmasi minum obat. */
    fun notifikasiSudahMinum(pasien: ProfilPasien, jam: String, sekarang: Long) = AppNotification(
        id = idBaru("n"),
        title = "${pasien.name.substringBefore(" ")} sudah minum obat",
        body = "Dikonfirmasi pukul $jam hari ini.",
        dibuat = sekarang,
        type = NotificationType.DOSIS,
        forRole = UserRole.PMO,
        patientId = pasien.id,
    )

    /** Laporan gejala memberi tahu PMO; bila berbahaya, petugas juga diberi tahu. */
    fun notifikasiGejala(pasien: ProfilPasien, laporan: SymptomReport): List<AppNotification> {
        val ringkas = laporan.symptoms.joinToString(", ").lowercase()
        val untukPmo = AppNotification(
            id = idBaru("n"),
            title = if (laporan.severity == SymptomSeverity.BAHAYA) "Gejala berbahaya" else "Laporan gejala baru",
            body = "${pasien.name.substringBefore(" ")} melaporkan $ringkas.",
            dibuat = laporan.dibuat,
            type = NotificationType.GEJALA,
            forRole = UserRole.PMO,
            patientId = pasien.id,
        )
        if (laporan.severity != SymptomSeverity.BAHAYA) return listOf(untukPmo)
        return listOf(
            untukPmo,
            untukPmo.copy(id = idBaru("n"), body = "${pasien.name} melaporkan $ringkas.", forRole = UserRole.PETUGAS),
        )
    }

    /** Pesan baru memberi tahu peran lain dalam percakapan pasien itu. */
    fun notifikasiPesan(pesan: ChatMessage): List<AppNotification> =
        UserRole.entries.filter { it != pesan.senderRole }.map { peran ->
            AppNotification(
                id = idBaru("n"),
                title = "Pesan dari ${pesan.senderName}",
                body = pesan.text,
                dibuat = pesan.dibuat,
                type = NotificationType.PESAN,
                forRole = peran,
                patientId = pesan.patientId,
            )
        }

    /** Notifikasi yang terlihat oleh sesi: petugas melihat semua, pasien & PMO hanya pasiennya. */
    fun terlihatOleh(notifikasi: AppNotification, peran: UserRole, pasienId: String): Boolean =
        notifikasi.forRole == peran &&
            (peran == UserRole.PETUGAS || notifikasi.patientId == null || notifikasi.patientId == pasienId)

    /** Nomor HP disimpan hanya angka, email/NIP huruf kecil tanpa spasi. */
    fun normalkanIdentitas(peran: UserRole, identitas: String): String =
        if (peran == UserRole.PETUGAS) identitas.filterNot { it.isWhitespace() }.lowercase()
        else identitas.filter { it.isDigit() }
}
