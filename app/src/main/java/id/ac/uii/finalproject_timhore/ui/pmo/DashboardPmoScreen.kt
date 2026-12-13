package id.ac.uii.finalproject_timhore.ui.pmo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import id.ac.uii.finalproject_timhore.data.DataAwal
import id.ac.uii.finalproject_timhore.data.namaDepan
import id.ac.uii.finalproject_timhore.ui.components.AvatarInisial
import id.ac.uii.finalproject_timhore.ui.components.JudulBagian
import id.ac.uii.finalproject_timhore.ui.components.KartuBagian
import id.ac.uii.finalproject_timhore.ui.components.KartuStatistik
import id.ac.uii.finalproject_timhore.ui.components.KotakInfo
import id.ac.uii.finalproject_timhore.ui.components.PilKeparahan
import id.ac.uii.finalproject_timhore.ui.components.PilStatus
import id.ac.uii.finalproject_timhore.ui.components.PreviewTablet
import id.ac.uii.finalproject_timhore.ui.components.PreviewTbCare
import id.ac.uii.finalproject_timhore.ui.components.ProgresBulat
import id.ac.uii.finalproject_timhore.ui.components.TataLetakDuaKolom
import id.ac.uii.finalproject_timhore.ui.components.TeksKosong
import id.ac.uii.finalproject_timhore.ui.components.TrackerMingguan
import id.ac.uii.finalproject_timhore.ui.theme.FinalProject_TimHoreTheme
import id.ac.uii.finalproject_timhore.ui.theme.Jarak
import id.ac.uii.finalproject_timhore.ui.theme.Nada
import id.ac.uii.finalproject_timhore.ui.theme.Ukuran

/*
 * Kebutuhan PMO (laporan slide 5): tahu pasien sudah minum obat tanpa harus selalu mendampingi.
 * -> Kepatuhan & dosis terlewat paling atas, peringatan ramah di bawahnya, kirim semangat sekali ketuk.
 */

@Composable
fun DashboardPmoScreen(
    uiState: DashboardPmoUiState,
    lebar: WindowWidthSizeClass,
    onKirimTemplate: (String) -> Unit,
    onBukaPesan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pasien = uiState.pasien
    if (pasien == null) {
        TeksKosong("Belum ada pasien yang didampingi.", modifier)
        return
    }
    TataLetakDuaKolom(
        lebar = lebar,
        modifier = modifier,
        kolomUtama = {
            item(key = "identitas") {
                KartuBagian {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            AvatarInisial(pasien.name, size = Ukuran.avatar)
                            if (uiState.sudahMinumHariIni) {
                                Box(
                                    Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(Jarak.sedang)
                                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                                )
                            }
                        }
                        Spacer(Modifier.width(Jarak.sedang))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                            Text(pasien.namaDepan, style = MaterialTheme.typography.titleLarge)
                            Text("ID TB: ${pasien.tbId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                            PilStatus(pasien.phase.label, ikon = Icons.Rounded.Verified)
                            Text(pasien.puskesmas, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item(key = "statistik") {
                Row(horizontalArrangement = Arrangement.spacedBy(Jarak.sedang)) {
                    KartuStatistik(
                        label = "Kepatuhan", nilai = "${uiState.jumlahMinumMinggu}/${uiState.mingguan.size}", satuan = "hari",
                        keterangan = "Tingkat minum ${uiState.persenMinggu}%",
                        ikon = Icons.Rounded.CheckCircle, nada = Nada.AMAN, modifier = Modifier.weight(1f)
                    ) {
                        Spacer(Modifier.height(Jarak.kecil))
                        ProgresBulat(uiState.persenMinggu / 100f)
                    }
                    KartuStatistik(
                        label = "Dosis Terlewat", nilai = "${uiState.jumlahTerlewatMinggu}", satuan = "dosis",
                        keterangan = "Perlu perhatian PMO",
                        ikon = Icons.Rounded.PriorityHigh, nada = Nada.BAHAYA, modifier = Modifier.weight(1f)
                    )
                }
            }
            val hariTerlewat = uiState.hariTerlewat
            if (hariTerlewat != null) {
                item(key = "peringatan") {
                    KotakInfo(
                        judul = "Peringatan Ramah PMO",
                        teks = "Hari $hariTerlewat ada dosis yang belum terkonfirmasi. Segera berikan semangat agar tidak terulang.",
                        nada = Nada.PERINGATAN,
                        ikon = Icons.Rounded.NotificationsActive
                    )
                }
            }
            item(key = "tracker") {
                KartuBagian {
                    JudulBagian("Tracker Kepatuhan 7 Hari", ikon = Icons.AutoMirrored.Rounded.TrendingUp)
                    Spacer(Modifier.height(Jarak.sedang))
                    TrackerMingguan(uiState.mingguan)
                }
            }
        },
        kolomPendamping = {
            item(key = "gejala") {
                KartuBagian {
                    JudulBagian("Ringkasan Catatan Gejala", ikon = Icons.Rounded.Healing)
                    Spacer(Modifier.height(Jarak.sedang))
                    val laporan = uiState.laporanTerbaru
                    if (laporan == null) {
                        Text("Belum ada laporan gejala.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
                                .padding(Jarak.sedang),
                            verticalArrangement = Arrangement.spacedBy(Jarak.kecil)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(Ukuran.ikonKecil))
                                Spacer(Modifier.width(Jarak.kecil))
                                Text("Laporan Terbaru", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Text(laporan.dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("\"${laporan.note}\"", style = MaterialTheme.typography.bodyMedium)
                            PilKeparahan(laporan.severity)
                        }
                    }
                }
            }
            item(key = "dukungan") {
                KartuBagian {
                    JudulBagian("Pesan Dukungan PMO", ikon = Icons.AutoMirrored.Rounded.Chat)
                    Spacer(Modifier.height(Jarak.kecil))
                    Text(
                        "Ketuk salah satu untuk langsung mengirim ke ${pasien.namaDepan}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Jarak.kecil))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(Jarak.kecil),
                        contentPadding = PaddingValues(end = Jarak.sedang)
                    ) {
                        items(uiState.template) { template ->
                            AssistChip(onClick = { onKirimTemplate(template) }, label = { Text(template) })
                        }
                    }
                    TextButton(onClick = onBukaPesan) { Text("Buka percakapan") }
                }
            }
        }
    )
}

private val contohDashboard = DashboardPmoUiState(
    pasien = DataAwal.pasien.first(),
    mingguan = DataAwal.trackerPasienAktif + DataAwal.trackerPasienAktif.first().copy(dayLabel = "Min"),
    laporanTerbaru = DataAwal.laporanGejala.first(),
    template = DataAwal.templatePesan,
)

@PreviewTbCare
@Composable
private fun DashboardPmoPreview() {
    FinalProject_TimHoreTheme {
        DashboardPmoScreen(contohDashboard, WindowWidthSizeClass.Compact, onKirimTemplate = {}, onBukaPesan = {})
    }
}

@PreviewTablet
@Composable
private fun DashboardPmoTabletPreview() {
    FinalProject_TimHoreTheme {
        DashboardPmoScreen(contohDashboard, WindowWidthSizeClass.Expanded, onKirimTemplate = {}, onBukaPesan = {})
    }
}
