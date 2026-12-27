package id.ac.uii.finalproject_timhore.ui.petugas

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.uii.finalproject_timhore.data.DataAwal
import id.ac.uii.finalproject_timhore.data.Patient
import id.ac.uii.finalproject_timhore.ui.components.AvatarInisial
import id.ac.uii.finalproject_timhore.ui.components.IsiDenganStatus
import id.ac.uii.finalproject_timhore.ui.components.DaftarBerpusat
import id.ac.uii.finalproject_timhore.ui.components.JudulBagian
import id.ac.uii.finalproject_timhore.ui.components.KartuBagian
import id.ac.uii.finalproject_timhore.ui.components.KartuStatistik
import id.ac.uii.finalproject_timhore.ui.components.KotakInfo
import id.ac.uii.finalproject_timhore.ui.components.PilKeparahan
import id.ac.uii.finalproject_timhore.ui.components.PilRisiko
import id.ac.uii.finalproject_timhore.ui.components.PilStatus
import id.ac.uii.finalproject_timhore.ui.components.PreviewTablet
import id.ac.uii.finalproject_timhore.ui.components.PreviewTbCare
import id.ac.uii.finalproject_timhore.ui.components.ProgresBulat
import id.ac.uii.finalproject_timhore.ui.components.TeksKosong
import id.ac.uii.finalproject_timhore.ui.components.TrackerMingguan
import id.ac.uii.finalproject_timhore.ui.theme.FinalProject_TimHoreTheme
import id.ac.uii.finalproject_timhore.ui.theme.Jarak
import id.ac.uii.finalproject_timhore.ui.theme.Nada
import id.ac.uii.finalproject_timhore.ui.theme.Ukuran
import id.ac.uii.finalproject_timhore.ui.theme.nada

/*
 * Kebutuhan petugas (laporan slide 5): cepat mengetahui pasien yang berisiko putus obat.
 * -> Daftar diurutkan dari risiko tertinggi, jumlah berisiko tampil paling atas,
 *    tampilan petak untuk memindai banyak pasien di layar lebar.
 */

// ===================== Daftar Pasien (List & Grid) =====================

@Composable
fun DaftarPasienScreen(
    uiState: DaftarPasienUiState,
    onKataKunciBerubah: (String) -> Unit,
    onSaringanBerubah: (SaringanPasien) -> Unit,
    onTampilanDiubah: () -> Unit,
    onPilihPasien: (String) -> Unit,
    modifier: Modifier = Modifier,
    idTerpilih: String? = null,
) {
    // GridCells.Adaptive menyebut UKURAN MINIMUM kolom, bukan jumlah kolom (materi P10).
    LazyVerticalGrid(
        columns = if (uiState.tampilanPetak) GridCells.Adaptive(minSize = 240.dp) else GridCells.Fixed(1),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Jarak.sedang),
        horizontalArrangement = Arrangement.spacedBy(Jarak.sedang),
        verticalArrangement = Arrangement.spacedBy(Jarak.sedang),
    ) {
        item(key = "statistik", span = { GridItemSpan(maxLineSpan) }) {
            Row(horizontalArrangement = Arrangement.spacedBy(Jarak.sedang)) {
                KartuStatistik(
                    label = "Total Pasien", nilai = "${uiState.semuaPasien.size}", satuan = "orang",
                    keterangan = "Puskesmas Melati", ikon = Icons.Rounded.Groups, nada = Nada.AMAN,
                    modifier = Modifier.weight(1f)
                )
                KartuStatistik(
                    label = "Berisiko Tinggi", nilai = "${uiState.jumlahBerisikoTinggi}", satuan = "orang",
                    keterangan = "${uiState.jumlahPerluDihubungi} perlu dihubungi", ikon = Icons.Rounded.PriorityHigh,
                    nada = Nada.BAHAYA, modifier = Modifier.weight(1f)
                )
            }
        }
        item(key = "cari", span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(Jarak.kecil)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = uiState.kataKunci,
                        onValueChange = onKataKunciBerubah,
                        placeholder = { Text("Cari nama atau ID TB") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onTampilanDiubah) {
                        Icon(
                            if (uiState.tampilanPetak) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                            contentDescription = if (uiState.tampilanPetak) "Tampilan daftar" else "Tampilan petak"
                        )
                    }
                }
                // Saringan dengan LazyRow berisi FilterChip (materi P10).
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Jarak.kecil)) {
                    items(SaringanPasien.entries, key = { it.name }) { pilihan ->
                        FilterChip(
                            selected = uiState.saringan == pilihan,
                            onClick = { onSaringanBerubah(pilihan) },
                            label = { Text(stringResource(pilihan.label)) }
                        )
                    }
                }
            }
        }
        if (uiState.pasienTampil.isEmpty()) {
            item(key = "kosong", span = { GridItemSpan(maxLineSpan) }) { TeksKosong("Tidak ada pasien yang cocok.") }
        }
        // items untuk grid berasal dari paket lazy.grid, berbeda dengan items untuk LazyColumn.
        items(uiState.pasienTampil, key = { it.id }) { pasien ->
            // animateItem: kartu bergeser halus saat saringan/pencarian mengubah urutan (materi sesi 25).
            Box(Modifier.animateItem()) {
                KartuPasien(pasien, terpilih = pasien.id == idTerpilih, onClick = { onPilihPasien(pasien.id) })
            }
        }
    }
}

@Composable
private fun KartuPasien(pasien: Patient, terpilih: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (terpilih) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            if (terpilih) 2.dp else 1.dp,
            if (terpilih) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(Jarak.sedang), verticalArrangement = Arrangement.spacedBy(Jarak.kecil)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarInisial(pasien.name)
                Spacer(Modifier.width(Jarak.sedang))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                    Text(pasien.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${pasien.tbId} • Hari ke-${pasien.treatmentDay}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Kepatuhan ${pasien.adherencePercent}%", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                Text(
                    "${pasien.missedDoses} dosis terlewat",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (pasien.missedDoses > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ProgresBulat(pasien.adherencePercent / 100f, nada = pasien.risk.nada())
            Row(horizontalArrangement = Arrangement.spacedBy(Jarak.kecil)) {
                PilRisiko(pasien.risk)
                if (pasien.needsContact) PilStatus("Perlu Dihubungi", nada = Nada.BAHAYA, ikon = Icons.Rounded.Flag)
            }
        }
    }
}

// ===================== Keluhan =====================

@Composable
fun KeluhanScreen(
    uiState: KeluhanUiState,
    onPilihPasien: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    DaftarBerpusat(modifier) {
        if (uiState.jumlahBahaya > 0) {
            item(key = "peringatan") {
                KotakInfo(
                    judul = "${uiState.jumlahBahaya} laporan gejala berbahaya",
                    teks = "Hubungi pasien hari ini dan arahkan untuk pemeriksaan di puskesmas.",
                    nada = Nada.BAHAYA,
                    ikon = Icons.Rounded.Warning
                )
            }
        }
        if (uiState.daftar.isEmpty()) item(key = "kosong") { TeksKosong("Belum ada keluhan dari pasien.") }
        items(uiState.daftarUrut, key = { it.laporan.id }) { (laporan, pasien) ->
            KartuBagian(onClick = { onPilihPasien(pasien.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarInisial(pasien.name, size = Ukuran.avatarKecil)
                    Spacer(Modifier.width(Jarak.kecil))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                        Text(pasien.name, style = MaterialTheme.typography.titleSmall)
                        Text(laporan.dateLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    PilKeparahan(laporan.severity)
                }
                Spacer(Modifier.height(Jarak.kecil))
                Text(laporan.symptoms.joinToString(", "), style = MaterialTheme.typography.titleSmall)
                Text(laporan.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ===================== Detail Pasien =====================

/** Isi detail pasien. Dipakai di layar penuh (ponsel) maupun panel kanan (tablet). */
@Composable
fun DetailPasienContent(
    uiState: DetailPasienUiState,
    onUbahTanda: () -> Unit,
    onTelepon: () -> Unit,
    onKirimPesan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pasien = uiState.pasien
    if (pasien == null) {
        TeksKosong("Pasien tidak ditemukan.", modifier)
        return
    }
    DaftarBerpusat(modifier) {
        item(key = "identitas") {
            KartuBagian {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarInisial(pasien.name, size = Ukuran.avatarBesar)
                    Spacer(Modifier.width(Jarak.sedang))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                        Text(pasien.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${pasien.tbId} • ${pasien.gender}, ${pasien.age} th",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(Jarak.kecil)) {
                            PilStatus(pasien.phase.label)
                            PilRisiko(pasien.risk)
                        }
                    }
                }
                Spacer(Modifier.height(Jarak.sedang))
                Text("Hari ke-${pasien.treatmentDay} dari ${pasien.totalDays}", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(Jarak.kecil))
                ProgresBulat(pasien.progress)
            }
        }
        item(key = "statistik") {
            Row(horizontalArrangement = Arrangement.spacedBy(Jarak.sedang)) {
                KartuStatistik(
                    label = "Kepatuhan", nilai = "${pasien.adherencePercent}%", satuan = "",
                    keterangan = "${pasien.takenLast7}/7 hari terakhir", ikon = Icons.Rounded.Medication,
                    nada = pasien.risk.nada(), modifier = Modifier.weight(1f)
                )
                KartuStatistik(
                    label = "Stok Obat", nilai = "${pasien.pillStockDays}", satuan = "hari",
                    keterangan = if (pasien.stokMenipis) "Segera ambil obat" else "Masih cukup",
                    ikon = Icons.Rounded.Inventory2,
                    nada = if (pasien.stokMenipis) Nada.PERINGATAN else Nada.AMAN,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item(key = "tracker") {
            KartuBagian {
                JudulBagian("Kepatuhan 7 Hari", ikon = Icons.Rounded.Medication)
                Spacer(Modifier.height(Jarak.sedang))
                TrackerMingguan(uiState.mingguan)
            }
        }
        item(key = "keluhan") {
            KartuBagian {
                JudulBagian("Keluhan & Gejala", ikon = Icons.Rounded.Healing)
                Spacer(Modifier.height(Jarak.kecil))
                if (uiState.laporan.isEmpty()) {
                    Text(
                        "Belum ada laporan. Keluhan terakhir: ${pasien.lastSymptom}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                uiState.laporan.forEach { laporan ->
                    Row(Modifier.fillMaxWidth().padding(vertical = Jarak.kecil), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                            Text(laporan.symptoms.joinToString(", "), style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${laporan.dateLabel} • ${laporan.note}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        PilKeparahan(laporan.severity)
                    }
                }
            }
        }
        item(key = "kontak") {
            KartuBagian {
                JudulBagian("Kontak", ikon = Icons.Rounded.Person)
                Spacer(Modifier.height(Jarak.kecil))
                Text("PMO: ${pasien.pmoName}", style = MaterialTheme.typography.bodyMedium)
                Text("HP: ${pasien.phone}", style = MaterialTheme.typography.bodyMedium)
                Text(pasien.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item(key = "aksi") {
            Column(verticalArrangement = Arrangement.spacedBy(Jarak.kecil)) {
                Button(
                    onClick = onUbahTanda,
                    modifier = Modifier.fillMaxWidth().heightIn(min = Ukuran.targetSentuh),
                    shape = MaterialTheme.shapes.medium,
                    colors = if (pasien.needsContact) {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    } else ButtonDefaults.buttonColors()
                ) {
                    Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(Ukuran.ikonKecil))
                    Spacer(Modifier.width(Jarak.kecil))
                    Text(if (pasien.needsContact) "Hapus Tanda Perlu Dihubungi" else "Tandai Perlu Dihubungi")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Jarak.kecil)) {
                    OutlinedButton(
                        onClick = onTelepon,
                        modifier = Modifier.weight(1f).heightIn(min = Ukuran.targetSentuh),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(Ukuran.ikonKecil))
                        Spacer(Modifier.width(Jarak.kecil))
                        Text("Telepon")
                    }
                    OutlinedButton(
                        onClick = onKirimPesan,
                        modifier = Modifier.weight(1f).heightIn(min = Ukuran.targetSentuh),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(Ukuran.ikonKecil))
                        Spacer(Modifier.width(Jarak.kecil))
                        Text("Kirim Pesan")
                    }
                }
            }
        }
    }
}

/** Layar penuh detail pasien (dipakai pada layar sempit). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPasienScreen(
    uiState: DetailPasienUiState,
    snackbarHostState: SnackbarHostState,
    onUbahTanda: () -> Unit,
    onTelepon: () -> Unit,
    onKirimPesan: () -> Unit,
    onKembali: () -> Unit,
    onCobaLagi: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Pasien") },
                navigationIcon = {
                    IconButton(onClick = onKembali) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        IsiDenganStatus(
            memuat = uiState.memuat,
            pesanGagal = uiState.pesanGagal,
            adaData = uiState.pasien != null,
            onCobaLagi = onCobaLagi,
            modifier = Modifier.padding(padding),
        ) {
            DetailPasienContent(uiState, onUbahTanda, onTelepon, onKirimPesan)
        }
    }
}

/** Panel kanan saat belum ada pasien yang dipilih (layar lebar). */
@Composable
fun PanelBelumDipilih(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(Jarak.sangatBesar),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Rounded.TouchApp,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(Ukuran.avatarBesar)
        )
        Spacer(Modifier.height(Jarak.sedang))
        Text(
            "Pilih pasien di sebelah kiri untuk melihat detailnya.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ===================== Preview =====================

@PreviewTbCare
@Composable
private fun DaftarPasienPreview() {
    FinalProject_TimHoreTheme {
        DaftarPasienScreen(
            DaftarPasienUiState(semuaPasien = DataAwal.pasien),
            onKataKunciBerubah = {}, onSaringanBerubah = {}, onTampilanDiubah = {}, onPilihPasien = {}
        )
    }
}

@PreviewTablet
@Composable
private fun DaftarPasienPetakPreview() {
    FinalProject_TimHoreTheme {
        DaftarPasienScreen(
            DaftarPasienUiState(semuaPasien = DataAwal.pasien, tampilanPetak = true),
            onKataKunciBerubah = {}, onSaringanBerubah = {}, onTampilanDiubah = {}, onPilihPasien = {}
        )
    }
}

@PreviewTbCare
@Composable
private fun DetailPasienPreview() {
    FinalProject_TimHoreTheme {
        DetailPasienContent(
            DetailPasienUiState(
                pasien = DataAwal.pasien[2],
                mingguan = DataAwal.trackerContoh("p3"),
                laporan = DataAwal.laporanGejala().filter { it.patientId == "p3" }
            ),
            onUbahTanda = {}, onTelepon = {}, onKirimPesan = {}
        )
    }
}
