package id.ac.uii.finalproject_timhore.ui.pasien

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import id.ac.uii.finalproject_timhore.data.DataAwal
import id.ac.uii.finalproject_timhore.data.DoseStatus
import id.ac.uii.finalproject_timhore.ui.components.JudulBagian
import id.ac.uii.finalproject_timhore.ui.components.KartuBagian
import id.ac.uii.finalproject_timhore.ui.components.KartuStatistik
import id.ac.uii.finalproject_timhore.ui.components.PilStatus
import id.ac.uii.finalproject_timhore.ui.components.PreviewTbCare
import id.ac.uii.finalproject_timhore.ui.components.ProgresBulat
import id.ac.uii.finalproject_timhore.ui.components.TataLetakDuaKolom
import id.ac.uii.finalproject_timhore.ui.components.TeksKosong
import id.ac.uii.finalproject_timhore.ui.components.TrackerMingguan
import id.ac.uii.finalproject_timhore.ui.theme.FinalProject_TimHoreTheme
import id.ac.uii.finalproject_timhore.ui.theme.Jarak
import id.ac.uii.finalproject_timhore.ui.theme.Nada
import id.ac.uii.finalproject_timhore.ui.theme.Ukuran
import id.ac.uii.finalproject_timhore.ui.theme.nada
import id.ac.uii.finalproject_timhore.ui.theme.warna

/** Riwayat kepatuhan: ringkasan, tracker 7 hari, kalender 30 hari, dan tahapan fase. */
@Composable
fun RiwayatScreen(
    uiState: RiwayatUiState,
    lebar: WindowWidthSizeClass,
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
                    Text("Riwayat Kepatuhan", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "30 hari terakhir pengobatanmu",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item(key = "statistik") {
                Row(horizontalArrangement = Arrangement.spacedBy(Jarak.sedang)) {
                    KartuStatistik(
                        label = "Diminum", nilai = "${uiState.jumlahDiminum}", satuan = "dosis",
                        keterangan = "dari ${uiState.bulanan.size} hari", ikon = Icons.Rounded.Check,
                        nada = Nada.AMAN, modifier = Modifier.weight(1f)
                    )
                    KartuStatistik(
                        label = "Terlewat", nilai = "${uiState.jumlahTerlewat}", satuan = "dosis",
                        keterangan = "segera kejar jadwal", ikon = Icons.Rounded.Close,
                        nada = Nada.BAHAYA, modifier = Modifier.weight(1f)
                    )
                }
            }
            item(key = "minggu") {
                KartuBagian {
                    JudulBagian("Minggu Ini", ikon = Icons.Rounded.DateRange) {
                        PilStatus("${uiState.persenMinggu}% patuh")
                    }
                    Spacer(Modifier.height(Jarak.sedang))
                    TrackerMingguan(uiState.mingguan)
                }
            }
        },
        kolomPendamping = {
            item(key = "kalender") {
                KartuBagian {
                    JudulBagian("Kalender 30 Hari", ikon = Icons.Rounded.CalendarMonth)
                    Spacer(Modifier.height(Jarak.sedang))
                    KalenderBulan(uiState.bulanan)
                    Spacer(Modifier.height(Jarak.sedang))
                    Row(horizontalArrangement = Arrangement.spacedBy(Jarak.sedang)) {
                        Legenda(Nada.AMAN, "Diminum")
                        Legenda(Nada.BAHAYA, "Terlewat")
                        Legenda(Nada.NETRAL, "Menunggu")
                    }
                }
            }
            item(key = "tahapan") {
                KartuBagian {
                    JudulBagian("Tahapan Pengobatan", ikon = Icons.Rounded.Flag)
                    Spacer(Modifier.height(Jarak.kecil))
                    LangkahFase("Fase Intensif", "Hari 1–60 • 4 KDT setiap hari", selesai = pasien.treatmentDay > 60, sekarang = pasien.treatmentDay <= 60)
                    LangkahFase("Fase Lanjutan", "Hari 61–180 • 2 KDT", selesai = false, sekarang = pasien.treatmentDay in 61..180)
                    LangkahFase("Evaluasi Akhir", "Pemeriksaan dahak & dinyatakan sembuh", selesai = false, sekarang = false)
                    Spacer(Modifier.height(Jarak.kecil))
                    ProgresBulat(pasien.progress)
                    Spacer(Modifier.height(Jarak.kecil))
                    Text(
                        "${pasien.sisaHari} hari lagi menuju sembuh total",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    )
}

/** Kalender 30 sel; setiap sel punya keterangan untuk TalkBack, bukan hanya warna. */
@Composable
private fun KalenderBulan(hari: List<DoseStatus>) {
    Column(verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
        hari.chunked(7).forEachIndexed { baris, minggu ->
            Row(horizontalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                minggu.forEachIndexed { kolom, status ->
                    val nomor = baris * 7 + kolom + 1
                    val w = status.nada().warna()
                    val label = when (status) {
                        DoseStatus.DIMINUM -> "diminum"
                        DoseStatus.TERLEWAT -> "terlewat"
                        DoseStatus.MENUNGGU -> "belum dikonfirmasi"
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(w.wadah, MaterialTheme.shapes.small)
                            .semantics { contentDescription = "Hari $nomor, $label" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$nomor", style = MaterialTheme.typography.labelMedium, color = w.isi)
                    }
                }
                repeat(7 - minggu.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Legenda(nada: Nada, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(Jarak.kecil).background(nada.warna().tegas, CircleShape))
        Spacer(Modifier.width(Jarak.rapat))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LangkahFase(judul: String, subjudul: String, selesai: Boolean, sekarang: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = Jarak.kecil), verticalAlignment = Alignment.CenterVertically) {
        val nada = when {
            selesai -> Nada.AMAN
            sekarang -> Nada.INFO
            else -> Nada.NETRAL
        }
        Box(
            Modifier
                .size(Ukuran.ikon)
                .background(nada.warna().tegas, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selesai) {
                Icon(Icons.Rounded.Verified, contentDescription = "Selesai", tint = MaterialTheme.colorScheme.surface, modifier = Modifier.size(Ukuran.ikonKecil))
            }
        }
        Spacer(Modifier.width(Jarak.sedang))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
            Text(judul, style = MaterialTheme.typography.titleSmall)
            Text(subjudul, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (sekarang) PilStatus("Sekarang", nada = Nada.INFO)
    }
}

@PreviewTbCare
@Composable
private fun RiwayatPreview() {
    FinalProject_TimHoreTheme {
        RiwayatScreen(
            uiState = RiwayatUiState(
                pasien = DataAwal.pasien.first(),
                mingguan = DataAwal.trackerPasienAktif,
                bulanan = List(30) { if (it in DataAwal.hariTerlewatBulanIni) DoseStatus.TERLEWAT else DoseStatus.DIMINUM },
            ),
            lebar = WindowWidthSizeClass.Compact
        )
    }
}
