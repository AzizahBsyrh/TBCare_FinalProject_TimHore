package id.ac.uii.finalproject_timhore.ui.bersama

import id.ac.uii.finalproject_timhore.ui.teksMentah
import androidx.compose.ui.res.stringResource
import id.ac.uii.finalproject_timhore.ui.tampil
import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import id.ac.uii.finalproject_timhore.data.AppNotification
import id.ac.uii.finalproject_timhore.data.DataAwal
import id.ac.uii.finalproject_timhore.data.NotificationType
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.ui.components.AvatarInisial
import id.ac.uii.finalproject_timhore.ui.components.DaftarBerpusat
import id.ac.uii.finalproject_timhore.ui.components.JudulBagian
import id.ac.uii.finalproject_timhore.ui.components.IsiDenganStatus
import id.ac.uii.finalproject_timhore.ui.components.KartuBagian
import id.ac.uii.finalproject_timhore.ui.components.KotakInfo
import id.ac.uii.finalproject_timhore.ui.components.PilStatus
import id.ac.uii.finalproject_timhore.ui.components.PreviewTbCare
import id.ac.uii.finalproject_timhore.ui.components.TeksKosong
import id.ac.uii.finalproject_timhore.ui.theme.FinalProject_TimHoreTheme
import id.ac.uii.finalproject_timhore.ui.theme.Jarak
import id.ac.uii.finalproject_timhore.ui.theme.Nada
import id.ac.uii.finalproject_timhore.ui.theme.Ukuran
import id.ac.uii.finalproject_timhore.ui.theme.warna

// ===================== Notifikasi =====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotifikasiScreen(
    uiState: NotifikasiUiState,
    onTandaiSemuaDibaca: () -> Unit,
    onKembali: () -> Unit,
    onCobaLagi: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifikasi") },
                navigationIcon = {
                    IconButton(onClick = onKembali) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali") }
                },
                actions = {
                    TextButton(onClick = onTandaiSemuaDibaca, enabled = uiState.jumlahBelumDibaca > 0) { Text("Tandai dibaca") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        IsiDenganStatus(
            memuat = uiState.memuat,
            pesanGagal = uiState.pesanGagal,
            adaData = !uiState.memuat || uiState.daftar.isNotEmpty(),
            onCobaLagi = onCobaLagi,
            modifier = Modifier.padding(padding),
        ) {
            DaftarBerpusat {
                if (uiState.daftar.isEmpty()) item(key = "kosong") { TeksKosong("Belum ada notifikasi.") }
                items(uiState.daftar, key = { it.id }) { Box(Modifier.animateItem()) { ItemNotifikasi(it) } }
            }
        }
    }
}

@Composable
private fun ItemNotifikasi(item: AppNotification) {
    val (ikon, nada) = when (item.type) {
        NotificationType.DOSIS -> Icons.Rounded.Medication to Nada.AMAN
        NotificationType.GEJALA -> Icons.Rounded.Healing to Nada.BAHAYA
        NotificationType.PESAN -> Icons.AutoMirrored.Rounded.Chat to Nada.INFO
        NotificationType.SISTEM -> Icons.Rounded.Info to Nada.PERINGATAN
    }
    val w = nada.warna()
    KartuBagian(nada = if (item.isRead) null else Nada.NETRAL) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.size(Ukuran.logo).background(w.wadah, CircleShape), contentAlignment = Alignment.Center) {
                Icon(ikon, contentDescription = null, tint = w.isi)
            }
            Spacer(Modifier.width(Jarak.sedang))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    Text(item.time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(item.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                // "Belum dibaca" ditulis sebagai teks, bukan hanya titik warna.
                if (!item.isRead) PilStatus("Baru", nada = Nada.INFO)
            }
        }
    }
}

// ===================== Profil =====================

@Composable
fun ProfilScreen(
    uiState: ProfilUiState,
    onPengingatDiubah: (Boolean) -> Unit,
    onNotifikasiPentingDiubah: (Boolean) -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    onBukaPengaturan: () -> Unit = {},
) {
    DaftarBerpusat(modifier) {
        item(key = "kepala") {
            KartuBagian {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarInisial(uiState.nama, size = Ukuran.avatarBesar)
                    Spacer(Modifier.width(Jarak.sedang))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                        Text(uiState.nama, style = MaterialTheme.typography.titleLarge)
                        Text(uiState.subjudul?.tampil().orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        PilStatus(uiState.peran.label)
                    }
                }
            }
        }
        if (uiState.dataPengobatan.isNotEmpty()) {
            item(key = "pengobatan") {
                KartuBagian {
                    JudulBagian("Data Pengobatan", ikon = Icons.Rounded.Medication)
                    Spacer(Modifier.padding(top = Jarak.kecil))
                    uiState.dataPengobatan.forEachIndexed { i, baris ->
                        BarisInfo(baris, garisBawah = i < uiState.dataPengobatan.lastIndex)
                    }
                }
            }
        }
        item(key = "kontak") {
            KartuBagian {
                JudulBagian("Kontak", ikon = Icons.Rounded.Phone)
                Spacer(Modifier.padding(top = Jarak.kecil))
                uiState.kontak.forEachIndexed { i, baris ->
                    BarisInfo(baris, garisBawah = i < uiState.kontak.lastIndex)
                }
            }
        }
        item(key = "pengaturan") {
            KartuBagian {
                JudulBagian("Pengaturan", ikon = Icons.Rounded.Notifications)
                Spacer(Modifier.padding(top = Jarak.kecil))
                BarisSakelar(stringResource(uiState.judulPengingat), uiState.pengingatAktif, onPengingatDiubah, uiState.keteranganPengingat?.tampil().orEmpty())
                // Izin ditolak: jelaskan, dan beri jalan ke Pengaturan bila dialog izin tidak akan muncul lagi.
                uiState.teksPeringatanIzin?.let { teks ->
                    Text(
                        teks.tampil(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = Jarak.kecil),
                    )
                    if (uiState.tampilkanTombolPengaturan) {
                        TextButton(onClick = onBukaPengaturan) { Text("Buka Pengaturan") }
                    }
                }
                HorizontalDivider()
                BarisSakelar(stringResource(uiState.judulNotifikasiPenting), uiState.notifikasiPentingAktif, onNotifikasiPentingDiubah)
            }
        }
        item(key = "info") {
            KotakInfo(
                "TBCare versi 1.0. Data tersimpan di HP (Room) dan disinkronkan ke server puskesmas, " +
                    "jadi tetap bisa dibuka walau sedang tidak ada internet.",
                ikon = Icons.Rounded.Info
            )
        }
        item(key = "keluar") {
            // Hierarki tombol: aksi yang jarang & berisiko memakai OutlinedButton, bukan filled.
            OutlinedButton(
                onClick = onKeluar,
                modifier = Modifier.fillMaxWidth().heightIn(min = Ukuran.targetSentuh),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(Jarak.kecil))
                Text("Keluar", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun BarisInfo(baris: BarisProfil, garisBawah: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = Jarak.kecil), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(baris.label),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(baris.nilai.tampil(), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1.4f))
    }
    if (garisBawah) HorizontalDivider()
}

/** Seluruh baris bisa disentuh, sakelar hanya penanda (target sentuh besar). */
@Composable
private fun BarisSakelar(judul: String, aktif: Boolean, onUbah: (Boolean) -> Unit, keterangan: String = "") {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = Ukuran.targetSentuh)
            .toggleable(value = aktif, onValueChange = onUbah, role = Role.Switch)
            .padding(vertical = Jarak.kecil),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
            Text(judul, style = MaterialTheme.typography.titleSmall)
            if (keterangan.isNotBlank() && aktif) {
                Text(keterangan, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = aktif, onCheckedChange = null)
    }
}

// ===================== Edukasi =====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EdukasiScreen(uiState: EdukasiUiState, onKembali: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edukasi TBC") },
                navigationIcon = {
                    IconButton(onClick = onKembali) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        DaftarBerpusat(Modifier.padding(padding)) {
            items(uiState.topik, key = { it.judul }) { topik ->
                KartuBagian {
                    Text(topik.judul, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.padding(top = Jarak.kecil))
                    Text(topik.isi, style = MaterialTheme.typography.bodyMedium)
                }
            }
            item(key = "sumber") {
                KotakInfo("Materi perlu diverifikasi dengan pedoman Kemenkes / petugas puskesmas sebelum rilis.", nada = Nada.NETRAL)
            }
        }
    }
}

// ===================== Preview =====================

@PreviewTbCare
@Composable
private fun NotifikasiPreview() {
    FinalProject_TimHoreTheme {
        NotifikasiScreen(
            NotifikasiUiState(DataAwal.notifikasi().filter { it.forRole == UserRole.PASIEN }, memuat = false),
            onTandaiSemuaDibaca = {}, onKembali = {}
        )
    }
}

@PreviewTbCare
@Composable
private fun ProfilPreview() {
    FinalProject_TimHoreTheme {
        ProfilScreen(
            ProfilUiState(
                peran = UserRole.PASIEN, nama = "Agus Santoso", subjudul = Teks(R.string.profil_id_tb, "#TB-MLT-2023-0"),
                dataPengobatan = listOf(BarisProfil(R.string.profil_fase, teksMentah("Fase Lanjutan")), BarisProfil(R.string.profil_jam_minum, Teks(R.string.profil_jam_wib, "07.00"))),
                kontak = listOf(BarisProfil(R.string.profil_nomor_hp, teksMentah("0812-3456-7890"))),
            ),
            onPengingatDiubah = {}, onNotifikasiPentingDiubah = {}, onKeluar = {}
        )
    }
}
