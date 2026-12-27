package id.ac.uii.finalproject_timhore.ui.pasien

import id.ac.uii.finalproject_timhore.ui.theme.Gerak
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedVisibility
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import id.ac.uii.finalproject_timhore.data.DataAwal
import id.ac.uii.finalproject_timhore.data.namaDepan
import id.ac.uii.finalproject_timhore.ui.components.AvatarInisial
import id.ac.uii.finalproject_timhore.ui.components.BarisDaftar
import id.ac.uii.finalproject_timhore.ui.components.JudulBagian
import id.ac.uii.finalproject_timhore.ui.components.KartuBagian
import id.ac.uii.finalproject_timhore.ui.components.KotakInfo
import id.ac.uii.finalproject_timhore.ui.components.PilStatus
import id.ac.uii.finalproject_timhore.ui.components.PreviewTablet
import id.ac.uii.finalproject_timhore.ui.components.PreviewTbCare
import id.ac.uii.finalproject_timhore.ui.components.ProgresBulat
import id.ac.uii.finalproject_timhore.ui.components.TataLetakDuaKolom
import id.ac.uii.finalproject_timhore.ui.components.TeksKosong
import id.ac.uii.finalproject_timhore.ui.theme.FinalProject_TimHoreTheme
import id.ac.uii.finalproject_timhore.ui.theme.Jarak
import id.ac.uii.finalproject_timhore.ui.theme.Nada
import id.ac.uii.finalproject_timhore.ui.theme.Ukuran

/*
 * Kebutuhan pengguna (materi P11) -> keputusan rancangan:
 *  - Pasien membuka aplikasi sekilas tiap pagi -> status hari ini & tombol konfirmasi di paling atas.
 *  - Aksi tersering = "Sudah Minum" -> satu-satunya tombol filled, lebar penuh, minimal 48 dp.
 *  - Banyak pasien berusia lanjut -> tidak ada tinggi teks yang dipaku, diuji dengan fontScale 2.
 */

/** Layar Beranda pasien. Stateless: menerima BerandaUiState dan lambda. */
@Composable
fun BerandaScreen(
    uiState: BerandaUiState,
    lebar: WindowWidthSizeClass,
    onBukaKonfirmasi: () -> Unit,
    onKonfirmasi: () -> Unit,
    onBukaFotoBlister: () -> Unit,
    onAmbilFoto: () -> Unit,
    onTutupDialog: () -> Unit,
    onBukaRiwayat: () -> Unit,
    onBukaGejala: () -> Unit,
    onBukaPesan: () -> Unit,
    onHubungi: (String) -> Unit,
    onBukaEdukasi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pasien = uiState.pasien
    if (pasien == null) {
        TeksKosong("Data pasien belum tersedia.", modifier)
        return
    }

    TataLetakDuaKolom(
        lebar = lebar,
        modifier = modifier,
        kolomUtama = {
            item(key = "sapaan") {
                Column(verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Semangat Pagi, Pejuang Sehat!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        PilStatus("Streak ${pasien.streakDays} Hari", ikon = Icons.Rounded.LocalFireDepartment)
                    }
                    Text("Halo, Pak ${pasien.namaDepan}", style = MaterialTheme.typography.headlineMedium)
                }
            }
            item(key = "hari-ini") {
                KartuBagian {
                    JudulBagian("Beranda Hari Ini", ikon = Icons.AutoMirrored.Rounded.EventNote) {
                        PilStatus(pasien.phase.label)
                    }
                    Spacer(Modifier.height(Jarak.sedang))

                    // Kelompok 1: perjalanan pengobatan
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
                            .padding(Jarak.sedang),
                        verticalArrangement = Arrangement.spacedBy(Jarak.rapat)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Perjalanan Pengobatan", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text("${pasien.progressPercent}%", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            "Hari ke-${pasien.treatmentDay} dari ${pasien.totalDays}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        ProgresBulat(pasien.progress, Modifier.padding(vertical = Jarak.rapat))
                        Text(
                            "Kombinasi ${pasien.regimen}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(Jarak.kecil))
                    UbinInfo(
                        ikon = if (uiState.sudahMinum) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                        label = "Jadwal Minum OAT",
                        nilai = "${pasien.doseTime} Obat TBC",
                    ) {
                        // Crossfade: "Belum" memudar menjadi "Sudah" setelah konfirmasi (materi sesi 25).
                        Crossfade(uiState.sudahMinum, animationSpec = tween(Gerak.singkat), label = "status minum") { sudah ->
                            if (sudah) PilStatus("Sudah", nada = Nada.AMAN, ikon = Icons.Rounded.CheckCircle)
                            else PilStatus("Belum", nada = Nada.PERINGATAN, ikon = Icons.Rounded.Schedule)
                        }
                    }
                    AnimatedVisibility(uiState.fotoBlister != null, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                        Column {
                            Spacer(Modifier.height(Jarak.kecil))
                            PilStatus("Bukti foto blister tersimpan", nada = Nada.AMAN, ikon = Icons.Rounded.PhotoCamera)
                        }
                    }
                    Spacer(Modifier.height(Jarak.kecil))
                    UbinInfo(
                        ikon = Icons.Rounded.Inventory2,
                        label = "Persediaan Obat",
                        nilai = "Sisa obat: ${pasien.pillStockDays} hari",
                    ) {
                        if (pasien.stokMenipis) PilStatus("Menipis", nada = Nada.PERINGATAN)
                    }

                    Spacer(Modifier.height(Jarak.sedang))
                    // Hierarki tombol: satu filled (aksi utama), dua tonal (pendamping).
                    Button(
                        onClick = onBukaKonfirmasi,
                        enabled = !uiState.sudahMinum,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = Ukuran.targetSentuh),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(Jarak.kecil))
                        Text(
                            if (uiState.sudahMinum) "Sudah Diminum • ${uiState.jamMinumHariIni}"
                            else "Sudah Minum Hari Ini"
                        )
                    }
                    Spacer(Modifier.height(Jarak.kecil))
                    Row(horizontalArrangement = Arrangement.spacedBy(Jarak.kecil)) {
                        FilledTonalButton(onClick = onBukaFotoBlister, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(Ukuran.ikonKecil))
                            Spacer(Modifier.width(Jarak.kecil))
                            Text("Foto Blister")
                        }
                        FilledTonalButton(onClick = onBukaRiwayat, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(Ukuran.ikonKecil))
                            Spacer(Modifier.width(Jarak.kecil))
                            Text("Riwayat Minum")
                        }
                    }
                }
            }
        },
        kolomPendamping = {
            item(key = "ajak-gejala") {
                KartuNavigasi(
                    ikon = Icons.Rounded.Healing,
                    judul = "Ada keluhan hari ini?",
                    subjudul = "Catat efek samping agar PMO & petugas bisa membantu.",
                    nada = Nada.AMAN,
                    onClick = onBukaGejala
                )
            }
            item(key = "pmo") {
                KartuBagian {
                    JudulBagian("Pengawas Menelan Obat (PMO)", ikon = Icons.Rounded.SupervisorAccount) {
                        Text(
                            "${uiState.kontak.size} Terhubung",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(Jarak.sedang))
                    Column(verticalArrangement = Arrangement.spacedBy(Jarak.kecil)) {
                        uiState.kontak.forEachIndexed { index, kontak ->
                            BarisDaftar(
                                judul = kontak.name,
                                subjudul = kontak.role,
                                leading = { AvatarInisial(kontak.name, size = Ukuran.avatarKecil) },
                                trailing = {
                                    if (index == 0) {
                                        IconButton(onClick = onBukaPesan) {
                                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "Kirim pesan ke ${kontak.name}", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    } else {
                                        IconButton(onClick = { onHubungi(kontak.phone) }) {
                                            Icon(Icons.Rounded.Phone, contentDescription = "Telepon ${kontak.name}", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
            item(key = "edukasi") {
                KartuNavigasi(
                    ikon = Icons.AutoMirrored.Rounded.MenuBook,
                    judul = "Edukasi TBC",
                    subjudul = "Kenali fase pengobatan & efek samping obat",
                    onClick = onBukaEdukasi
                )
            }
        }
    )

    when (uiState.dialog) {
        DialogBeranda.KONFIRMASI_MINUM -> AlertDialog(
            onDismissRequest = onTutupDialog,
            icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Konfirmasi Minum Obat") },
            text = { Text("Pastikan kamu sudah menelan semua tablet OAT dosis hari ini. PMO akan menerima notifikasi konfirmasi.") },
            confirmButton = { Button(onClick = onKonfirmasi) { Text("Ya, sudah minum") } },
            dismissButton = { TextButton(onClick = onTutupDialog) { Text("Batal") } }
        )
        DialogBeranda.FOTO_BLISTER -> AlertDialog(
            onDismissRequest = onTutupDialog,
            icon = { Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Foto Blister Obat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Jarak.sedang)) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        val foto = uiState.fotoBlister?.let { lokasi ->
                            remember(lokasi) { BitmapFactory.decodeFile(lokasi)?.asImageBitmap() }
                        }
                        if (foto != null) {
                            Image(
                                foto,
                                contentDescription = "Foto blister obat hari ini",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                Icons.Rounded.PhotoCamera,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(Ukuran.avatar)
                            )
                        }
                    }
                    KotakInfo(
                        if (uiState.fotoBlister != null) "Foto hari ini sudah tersimpan. Ambil ulang bila kurang jelas."
                        else "Foto bungkus (blister) obat yang sudah kosong sebagai bukti minum obat. " +
                            "Bila belum dikonfirmasi, dosis hari ini ikut tercatat."
                    )
                }
            },
            confirmButton = {
                Button(onClick = onAmbilFoto) {
                    Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(Ukuran.ikonKecil))
                    Spacer(Modifier.width(Jarak.kecil))
                    Text(if (uiState.fotoBlister != null) "Ambil Ulang" else "Buka Kamera")
                }
            },
            dismissButton = { TextButton(onClick = onTutupDialog) { Text("Tutup") } }
        )
        null -> Unit
    }
}

@Composable
private fun UbinInfo(
    ikon: ImageVector,
    label: String,
    nilai: String,
    trailing: @Composable () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            .padding(Jarak.sedang),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(Ukuran.logo)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(ikon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
        Spacer(Modifier.width(Jarak.sedang))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(nilai, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
        trailing()
    }
}

/** Kartu yang membawa ke layar lain: ikon + judul + subjudul + panah. */
@Composable
fun KartuNavigasi(
    ikon: ImageVector,
    judul: String,
    subjudul: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    nada: Nada? = null,
) {
    KartuBagian(modifier = modifier, nada = nada, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(ikon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(Jarak.sedang))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                Text(judul, style = MaterialTheme.typography.titleSmall)
                Text(subjudul, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
        }
    }
}

// ===================== Preview (tanpa ViewModel) =====================

private val contohBeranda = BerandaUiState(
    pasien = DataAwal.pasien.first(),
    kontak = DataAwal.kontak,
    memuat = false,
)

@PreviewTbCare
@Composable
private fun BerandaPreview() {
    FinalProject_TimHoreTheme {
        BerandaScreen(
            uiState = contohBeranda, lebar = WindowWidthSizeClass.Compact,
            onBukaKonfirmasi = {}, onKonfirmasi = {}, onBukaFotoBlister = {}, onAmbilFoto = {}, onTutupDialog = {},
            onBukaRiwayat = {}, onBukaGejala = {}, onBukaPesan = {}, onHubungi = {}, onBukaEdukasi = {}
        )
    }
}

@PreviewTablet
@Composable
private fun BerandaTabletPreview() {
    FinalProject_TimHoreTheme {
        BerandaScreen(
            uiState = contohBeranda.copy(jamMinumHariIni = "07.05"), lebar = WindowWidthSizeClass.Expanded,
            onBukaKonfirmasi = {}, onKonfirmasi = {}, onBukaFotoBlister = {}, onAmbilFoto = {}, onTutupDialog = {},
            onBukaRiwayat = {}, onBukaGejala = {}, onBukaPesan = {}, onHubungi = {}, onBukaEdukasi = {}
        )
    }
}
