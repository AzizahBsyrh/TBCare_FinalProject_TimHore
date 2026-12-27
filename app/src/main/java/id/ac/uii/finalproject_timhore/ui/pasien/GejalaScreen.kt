package id.ac.uii.finalproject_timhore.ui.pasien

import androidx.compose.foundation.layout.Box
import id.ac.uii.finalproject_timhore.ui.tampil
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import id.ac.uii.finalproject_timhore.data.DataAwal
import id.ac.uii.finalproject_timhore.data.SymptomOption
import id.ac.uii.finalproject_timhore.data.SymptomSeverity
import id.ac.uii.finalproject_timhore.ui.components.KartuBagian
import id.ac.uii.finalproject_timhore.ui.components.KotakInfo
import id.ac.uii.finalproject_timhore.ui.components.PilKeparahan
import id.ac.uii.finalproject_timhore.ui.components.PilStatus
import id.ac.uii.finalproject_timhore.ui.components.PreviewTablet
import id.ac.uii.finalproject_timhore.ui.components.PreviewTbCare
import id.ac.uii.finalproject_timhore.ui.components.TataLetakDuaKolom
import id.ac.uii.finalproject_timhore.ui.components.TeksKosong
import id.ac.uii.finalproject_timhore.ui.theme.FinalProject_TimHoreTheme
import id.ac.uii.finalproject_timhore.ui.theme.Jarak
import id.ac.uii.finalproject_timhore.ui.theme.Nada
import id.ac.uii.finalproject_timhore.ui.theme.Ukuran
import id.ac.uii.finalproject_timhore.ui.theme.nada
import id.ac.uii.finalproject_timhore.ui.theme.warna

/** Layar Catat Gejala: pilih efek samping, lihat tips, tulis catatan, kirim laporan. */
@Composable
fun GejalaScreen(
    uiState: GejalaUiState,
    lebar: WindowWidthSizeClass,
    onGejalaDiubah: (String) -> Unit,
    onCatatanBerubah: (String) -> Unit,
    onKirim: () -> Unit,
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
            item(key = "judul") {
                Column(verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "CATAT GEJALA",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        PilStatus("Hari ke-${pasien.treatmentDay} / ${pasien.totalDays}")
                    }
                    Text("Catat Gejala", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Pantau efek samping harian setelah minum obat OAT",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.padding(top = Jarak.kecil))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Pilih Gejala yang Dirasakan", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text(
                            "${uiState.jumlahTerpilih} dipilih",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            // LazyColumn dengan key stabil (materi P10): identitas item = id gejala, bukan posisinya.
            items(uiState.opsi, key = { it.id }) { opsi ->
                KartuGejala(
                    opsi = opsi,
                    terpilih = opsi.id in uiState.terpilih,
                    onUbah = { onGejalaDiubah(opsi.id) }
                )
            }
        },
        kolomPendamping = {
            item(key = "catatan") {
                OutlinedTextField(
                    value = uiState.catatan,
                    onValueChange = onCatatanBerubah,
                    label = { Text("Catatan tambahan (opsional)") },
                    placeholder = { Text("Contoh: mual muncul 1 jam setelah minum obat") },
                    isError = uiState.catatanTerlaluPanjang,
                    supportingText = { Text(uiState.penghitungCatatan) },
                    minLines = 3,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (uiState.adaGejalaBahaya) {
                item(key = "peringatan") {
                    // animateItem: peringatan muncul memudar & daftar di bawahnya bergeser halus.
                    Box(Modifier.animateItem()) {
                        KotakInfo(
                            judul = "Gejala berbahaya terdeteksi",
                            teks = "Laporan akan ditandai merah dan langsung diteruskan ke petugas puskesmas. Segera periksakan diri ke faskes terdekat.",
                            nada = Nada.BAHAYA,
                            ikon = Icons.Rounded.Warning
                        )
                    }
                }
            }
            item(key = "kirim") {
                Column(verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                    Button(
                        onClick = onKirim,
                        enabled = uiState.bisaKirim,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = Ukuran.targetSentuh),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(Ukuran.ikonKecil))
                        Spacer(Modifier.width(Jarak.kecil))
                        Text("Kirim Laporan Gejala")
                    }
                    if (uiState.pesanKesalahan != null) {
                        Text(uiState.pesanKesalahan.tampil(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item(key = "riwayat-judul") {
                Text("Riwayat Laporan", style = MaterialTheme.typography.titleMedium)
            }
            if (uiState.riwayat.isEmpty()) {
                item(key = "riwayat-kosong") { TeksKosong("Belum ada laporan gejala.") }
            }
            items(uiState.riwayat, key = { it.id }) { laporan ->
                KartuBagian {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            laporan.dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        PilKeparahan(laporan.severity)
                    }
                    Spacer(Modifier.padding(top = Jarak.kecil))
                    Text(laporan.symptoms.joinToString(", "), style = MaterialTheme.typography.titleSmall)
                    Text(laporan.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    )
}

/** Kartu satu gejala. Seluruh kartu bisa disentuh (toggleable), kotak centang hanya penanda. */
@Composable
private fun KartuGejala(opsi: SymptomOption, terpilih: Boolean, onUbah: () -> Unit) {
    val ikonTips = when (opsi.severity) {
        SymptomSeverity.WAJAR -> Icons.Rounded.Info
        SymptomSeverity.PANTAU -> Icons.Rounded.Lightbulb
        SymptomSeverity.BAHAYA -> Icons.Rounded.Warning
    }
    val w = opsi.severity.nada().warna()
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            if (terpilih) 2.dp else 1.dp,
            if (terpilih) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = terpilih, onValueChange = { onUbah() }, role = Role.Checkbox)
    ) {
        Column(Modifier.padding(Jarak.sedang)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = terpilih, onCheckedChange = null)
                Spacer(Modifier.width(Jarak.kecil))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                    Text(opsi.name, style = MaterialTheme.typography.titleMedium)
                    Text(opsi.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.padding(top = Jarak.kecil))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(w.wadah, MaterialTheme.shapes.medium)
                    .padding(Jarak.kecil),
                verticalArrangement = Arrangement.spacedBy(Jarak.rapat)
            ) {
                PilKeparahan(opsi.severity)
                Row {
                    Icon(ikonTips, contentDescription = null, tint = w.isi, modifier = Modifier.size(Ukuran.ikonKecil))
                    Spacer(Modifier.width(Jarak.kecil))
                    Text(opsi.tip, style = MaterialTheme.typography.bodySmall, color = w.isi)
                }
            }
        }
    }
}

// ===================== Preview =====================

private val contohGejala = GejalaUiState(
    pasien = DataAwal.pasien.first(),
    opsi = DataAwal.opsiGejala,
    riwayat = DataAwal.laporanGejala().filter { it.patientId == "p1" },
)

@PreviewTbCare
@Composable
private fun GejalaPreview() {
    FinalProject_TimHoreTheme {
        GejalaScreen(contohGejala, WindowWidthSizeClass.Compact, onGejalaDiubah = {}, onCatatanBerubah = {}, onKirim = {})
    }
}

@PreviewTbCare
@Composable
private fun GejalaBahayaPreview() {
    FinalProject_TimHoreTheme {
        GejalaScreen(
            contohGejala.copy(terpilih = setOf("kuning"), pesanKesalahan = null),
            WindowWidthSizeClass.Compact, onGejalaDiubah = {}, onCatatanBerubah = {}, onKirim = {}
        )
    }
}

@PreviewTablet
@Composable
private fun GejalaTabletPreview() {
    FinalProject_TimHoreTheme {
        GejalaScreen(contohGejala, WindowWidthSizeClass.Medium, onGejalaDiubah = {}, onCatatanBerubah = {}, onKirim = {})
    }
}
