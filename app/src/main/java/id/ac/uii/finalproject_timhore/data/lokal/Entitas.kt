package id.ac.uii.finalproject_timhore.data.lokal

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import id.ac.uii.finalproject_timhore.data.AppNotification
import id.ac.uii.finalproject_timhore.data.CatatanDosis
import id.ac.uii.finalproject_timhore.data.ChatMessage
import id.ac.uii.finalproject_timhore.data.NotificationType
import id.ac.uii.finalproject_timhore.data.ProfilPasien
import id.ac.uii.finalproject_timhore.data.Sesi
import id.ac.uii.finalproject_timhore.data.SymptomReport
import id.ac.uii.finalproject_timhore.data.SymptomSeverity
import id.ac.uii.finalproject_timhore.data.UserRole

/*
 * Tabel Room. Setiap entity punya kolom tersinkron:
 *  true  = sama dengan server,
 *  false = diubah di HP dan belum terkirim (dikirim ulang saat sinkronkan()).
 * Enum disimpan sebagai teks (name) supaya mudah dibaca di Database Inspector.
 * Fungsi keDomain()/keEntitas() memisahkan bentuk tabel dari model yang dipakai layar.
 */

@Entity(tableName = "pasien")
data class PasienEntity(
    @PrimaryKey val id: String,
    val nama: String,
    val idTb: String,
    val umur: Int,
    val jenisKelamin: String,
    val telepon: String,
    val alamat: String,
    val puskesmas: String,
    val tanggalMulai: String,
    val totalHari: Int,
    val regimen: String,
    val jamMinum: String,
    val stokObat: Int,
    val keluhanTerakhir: String,
    val namaPmo: String,
    val perluDihubungi: Boolean,
    val tersinkron: Boolean = true,
)

@Entity(tableName = "dosis", indices = [Index("pasienId")])
data class DosisEntity(
    @PrimaryKey val id: String,
    val pasienId: String,
    val tanggal: String,
    val jam: String,
    val adaFoto: Boolean,
    /** Lokasi file foto blister di HP ini. Tidak dikirim ke server. */
    val fotoLokal: String? = null,
    val tersinkron: Boolean = true,
)

@Entity(tableName = "laporan_gejala", indices = [Index("pasienId")])
data class LaporanEntity(
    @PrimaryKey val id: String,
    val pasienId: String,
    val dibuat: Long,
    /** Nama gejala dipisah baris baru. */
    val gejala: String,
    val catatan: String,
    val keparahan: String,
    val tersinkron: Boolean = true,
)

@Entity(tableName = "pesan", indices = [Index("pasienId")])
data class PesanEntity(
    @PrimaryKey val id: String,
    val pasienId: String,
    val namaPengirim: String,
    val peranPengirim: String,
    val teks: String,
    val dibuat: Long,
    val tersinkron: Boolean = true,
)

@Entity(tableName = "notifikasi")
data class NotifikasiEntity(
    @PrimaryKey val id: String,
    val judul: String,
    val isi: String,
    val dibuat: Long,
    val tipe: String,
    val untukPeran: String,
    val pasienId: String?,
    val dibaca: Boolean,
    val tersinkron: Boolean = true,
)

/** Hanya satu baris (id = 0): pengguna yang sedang masuk. Tetap ada setelah aplikasi ditutup. */
@Entity(tableName = "sesi")
data class SesiEntity(
    @PrimaryKey val id: Int = 0,
    val akunId: String,
    val peran: String,
    val nama: String,
    val pasienId: String?,
)

// ----- Konversi entity <-> model domain -----

fun PasienEntity.keDomain() = ProfilPasien(
    id = id, name = nama, tbId = idTb, age = umur, gender = jenisKelamin, phone = telepon, address = alamat,
    puskesmas = puskesmas, tanggalMulai = tanggalMulai, totalDays = totalHari, regimen = regimen,
    doseTime = jamMinum, pillStockDays = stokObat, lastSymptom = keluhanTerakhir, pmoName = namaPmo,
    needsContact = perluDihubungi,
)

fun ProfilPasien.keEntitas(tersinkron: Boolean) = PasienEntity(
    id = id, nama = name, idTb = tbId, umur = age, jenisKelamin = gender, telepon = phone, alamat = address,
    puskesmas = puskesmas, tanggalMulai = tanggalMulai, totalHari = totalDays, regimen = regimen,
    jamMinum = doseTime, stokObat = pillStockDays, keluhanTerakhir = lastSymptom, namaPmo = pmoName,
    perluDihubungi = needsContact, tersinkron = tersinkron,
)

fun DosisEntity.keDomain() = CatatanDosis(id, pasienId, tanggal, jam, adaFoto)

fun LaporanEntity.keDomain() = SymptomReport(
    id = id, patientId = pasienId, dibuat = dibuat, symptoms = gejala.split("\n").filter { it.isNotBlank() },
    note = catatan, severity = SymptomSeverity.valueOf(keparahan),
)

fun SymptomReport.keEntitas(tersinkron: Boolean) = LaporanEntity(
    id = id, pasienId = patientId, dibuat = dibuat, gejala = symptoms.joinToString("\n"), catatan = note,
    keparahan = severity.name, tersinkron = tersinkron,
)

fun PesanEntity.keDomain() = ChatMessage(id, pasienId, namaPengirim, UserRole.valueOf(peranPengirim), teks, dibuat)

fun ChatMessage.keEntitas(tersinkron: Boolean) =
    PesanEntity(id, patientId, senderName, senderRole.name, text, dibuat, tersinkron)

fun NotifikasiEntity.keDomain() = AppNotification(
    id = id, title = judul, body = isi, dibuat = dibuat, type = NotificationType.valueOf(tipe),
    forRole = UserRole.valueOf(untukPeran), patientId = pasienId, isRead = dibaca,
)

fun AppNotification.keEntitas(tersinkron: Boolean) = NotifikasiEntity(
    id = id, judul = title, isi = body, dibuat = dibuat, tipe = type.name, untukPeran = forRole.name,
    pasienId = patientId, dibaca = isRead, tersinkron = tersinkron,
)

fun SesiEntity.keDomain() = Sesi(akunId, UserRole.valueOf(peran), nama, pasienId)
