package id.ac.uii.finalproject_timhore.data.remote

import id.ac.uii.finalproject_timhore.data.lokal.DosisEntity
import id.ac.uii.finalproject_timhore.data.lokal.LaporanEntity
import id.ac.uii.finalproject_timhore.data.lokal.NotifikasiEntity
import id.ac.uii.finalproject_timhore.data.lokal.PasienEntity
import id.ac.uii.finalproject_timhore.data.lokal.PesanEntity

/* Konversi baris server (DTO) <-> baris Room (entity). */

fun PasienDto.keEntitas() = PasienEntity(
    id, nama, idTb, umur, jenisKelamin, telepon, alamat, puskesmas, tanggalMulai, totalHari, regimen,
    jamMinum, stokObat, keluhanTerakhir, namaPmo, perluDihubungi, tersinkron = true,
)

fun PasienEntity.keDto() = PasienDto(
    id, nama, idTb, umur, jenisKelamin, telepon, alamat, puskesmas, tanggalMulai, totalHari, regimen,
    jamMinum, stokObat, keluhanTerakhir, namaPmo, perluDihubungi,
)

fun DosisDto.keEntitas(fotoLokal: String?) = DosisEntity(id, pasienId, tanggal, jam, adaFoto, fotoLokal, tersinkron = true)

fun DosisEntity.keDto() = DosisDto(id, pasienId, tanggal, jam, adaFoto)

fun LaporanDto.keEntitas() =
    LaporanEntity(id, pasienId, dibuat, gejala.joinToString("\n"), catatan, keparahan, tersinkron = true)

fun LaporanEntity.keDto() =
    LaporanDto(id, pasienId, dibuat, gejala.split("\n").filter { it.isNotBlank() }, catatan, keparahan)

fun PesanDto.keEntitas() = PesanEntity(id, pasienId, namaPengirim, peranPengirim, teks, dibuat, tersinkron = true)

fun PesanEntity.keDto() = PesanDto(id, pasienId, namaPengirim, peranPengirim, teks, dibuat)

fun NotifikasiDto.keEntitas() =
    NotifikasiEntity(id, judul, isi, dibuat, tipe, untukPeran, pasienId, dibaca, tersinkron = true)

fun NotifikasiEntity.keDto() = NotifikasiDto(id, judul, isi, dibuat, tipe, untukPeran, pasienId, dibaca)
