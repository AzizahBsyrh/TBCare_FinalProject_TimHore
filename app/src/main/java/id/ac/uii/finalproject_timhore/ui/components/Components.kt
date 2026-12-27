package id.ac.uii.finalproject_timhore.ui.components

import id.ac.uii.finalproject_timhore.ui.theme.Gerak
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.ac.uii.finalproject_timhore.data.DayDose
import id.ac.uii.finalproject_timhore.data.DoseStatus
import id.ac.uii.finalproject_timhore.data.RiskLevel
import id.ac.uii.finalproject_timhore.data.SymptomSeverity
import id.ac.uii.finalproject_timhore.ui.theme.Jarak
import id.ac.uii.finalproject_timhore.ui.theme.Nada
import id.ac.uii.finalproject_timhore.ui.theme.Ukuran
import id.ac.uii.finalproject_timhore.ui.theme.nada
import id.ac.uii.finalproject_timhore.ui.theme.warna

/*
 * Komponen bersama TBCare. Semuanya STATELESS: menerima nilai lewat parameter,
 * melaporkan kejadian lewat lambda, dan meneruskan modifier ke komponen terluar.
 * Warna dari colorScheme, huruf dari typography, jarak dari object Jarak.
 */

/** Logo bulat TBCare (ikon sementara sampai ada aset logo resmi). Hiasan, jadi tanpa keterangan. */
@Composable
fun TbCareLogo(modifier: Modifier = Modifier, size: Dp = Ukuran.logo) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Rounded.LocalHospital,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

/** Kartu dasar: permukaan + garis halus. Bisa diklik bila onClick diisi. */
@Composable
fun KartuBagian(
    modifier: Modifier = Modifier,
    nada: Nada? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val warnaNada = nada?.warna()
    val colors = CardDefaults.cardColors(
        containerColor = warnaNada?.wadah ?: MaterialTheme.colorScheme.surface,
        contentColor = warnaNada?.isi ?: MaterialTheme.colorScheme.onSurface,
    )
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val shape = MaterialTheme.shapes.large
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = shape, colors = colors, border = border) {
            Column(Modifier.padding(Jarak.sedang), content = content)
        }
    } else {
        Card(modifier = modifier.fillMaxWidth(), shape = shape, colors = colors, border = border) {
            Column(Modifier.padding(Jarak.sedang), content = content)
        }
    }
}

/** Judul bagian dengan ikon di kiri dan slot aksi di kanan. */
@Composable
fun JudulBagian(
    judul: String,
    modifier: Modifier = Modifier,
    ikon: ImageVector? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (ikon != null) {
            Box(
                Modifier
                    .size(Ukuran.avatarKecil)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(ikon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(Ukuran.ikonKecil))
            }
            Spacer(Modifier.width(Jarak.kecil))
        }
        Text(judul, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        trailing()
    }
}

/** Label pil kecil. Makna tidak hanya lewat warna: selalu ada teksnya, ikon opsional. */
@Composable
fun PilStatus(
    teks: String,
    modifier: Modifier = Modifier,
    nada: Nada = Nada.AMAN,
    ikon: ImageVector? = null,
) {
    val w = nada.warna()
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(w.wadah)
            .padding(horizontal = Jarak.kecil, vertical = Jarak.rapat),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (ikon != null) {
            Icon(ikon, contentDescription = null, tint = w.isi, modifier = Modifier.size(Ukuran.ikonKecil))
            Spacer(Modifier.width(Jarak.rapat))
        }
        Text(teks, style = MaterialTheme.typography.labelMedium, color = w.isi)
    }
}

@Composable
fun PilRisiko(risiko: RiskLevel, modifier: Modifier = Modifier) =
    PilStatus(risiko.label, modifier, risiko.nada())

@Composable
fun PilKeparahan(keparahan: SymptomSeverity, modifier: Modifier = Modifier) =
    PilStatus(keparahan.label, modifier, keparahan.nada())

/** Progress bar membulat. */
@Composable
fun ProgresBulat(
    progres: Float,
    modifier: Modifier = Modifier,
    nada: Nada = Nada.AMAN,
) {
    // animateFloatAsState: batang bergerak halus ke nilai baru, mis. setelah konfirmasi minum (materi sesi 25).
    val progresAnimasi by animateFloatAsState(
        targetValue = progres.coerceIn(0f, 1f),
        animationSpec = tween(Gerak.sedang),
        label = "progres",
    )
    LinearProgressIndicator(
        progress = { progresAnimasi },
        modifier = modifier
            .fillMaxWidth()
            .height(Jarak.kecil)
            .clip(CircleShape),
        color = nada.warna().tegas,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
    )
}

/** Tracker kepatuhan 7 hari (Sen–Min) seperti pada rancangan Dashboard. */
@Composable
fun TrackerMingguan(hari: List<DayDose>, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
        hari.forEachIndexed { index, h ->
            val hariIni = index == hari.lastIndex
            val w = h.status.nada().warna()
            // animateColorAsState: kotak hari ini berubah warna perlahan saat status berganti (materi sesi 25).
            val warnaWadah by animateColorAsState(w.wadah, tween(Gerak.sedang), label = "wadah ${h.dayLabel}")
            val warnaTegas by animateColorAsState(w.tegas, tween(Gerak.sedang), label = "tanda ${h.dayLabel}")
            val ikon = when {
                h.status == DoseStatus.DIMINUM && hariIni -> Icons.Rounded.DoneAll
                h.status == DoseStatus.DIMINUM -> Icons.Rounded.Check
                h.status == DoseStatus.TERLEWAT -> Icons.Rounded.Close
                else -> Icons.Rounded.Schedule
            }
            val keterangan = when (h.status) {
                DoseStatus.DIMINUM -> "${h.dayLabel}: diminum pukul ${h.time}"
                DoseStatus.TERLEWAT -> "${h.dayLabel}: terlewat"
                DoseStatus.MENUNGGU -> "${h.dayLabel}: belum dikonfirmasi"
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(warnaWadah)
                    .then(
                        if (hariIni) Modifier.border(BorderStroke(1.5.dp, warnaTegas), MaterialTheme.shapes.small)
                        else Modifier
                    )
                    .padding(vertical = Jarak.kecil)
                    .semantics(mergeDescendants = true) { contentDescription = keterangan },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(h.dayLabel, style = MaterialTheme.typography.labelSmall, color = w.isi)
                Spacer(Modifier.height(Jarak.rapat))
                Box(
                    Modifier
                        .size(Ukuran.ikon)
                        .clip(CircleShape)
                        .background(warnaTegas),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(ikon, contentDescription = null, tint = MaterialTheme.colorScheme.surface, modifier = Modifier.size(Ukuran.ikonKecil))
                }
                Spacer(Modifier.height(Jarak.rapat))
                Text(
                    h.time ?: if (h.status == DoseStatus.TERLEWAT) "Lewat" else "-",
                    style = MaterialTheme.typography.labelSmall,
                    color = w.isi,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Kotak info berwarna (tips, peringatan, dsb). */
@Composable
fun KotakInfo(
    teks: String,
    modifier: Modifier = Modifier,
    judul: String? = null,
    nada: Nada = Nada.INFO,
    ikon: ImageVector? = null,
) {
    val w = nada.warna()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(w.wadah)
            .padding(Jarak.sedang),
        verticalAlignment = Alignment.Top
    ) {
        if (ikon != null) {
            Icon(ikon, contentDescription = null, tint = w.isi, modifier = Modifier.size(Ukuran.ikon))
            Spacer(Modifier.width(Jarak.kecil))
        }
        Column(verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
            if (judul != null) Text(judul, style = MaterialTheme.typography.titleSmall, color = w.isi)
            Text(teks, style = MaterialTheme.typography.bodySmall, color = w.isi)
        }
    }
}

/** Kartu statistik kecil: angka besar + satuan + keterangan. */
@Composable
fun KartuStatistik(
    label: String,
    nilai: String,
    satuan: String,
    keterangan: String,
    ikon: ImageVector,
    nada: Nada,
    modifier: Modifier = Modifier,
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    val w = nada.warna()
    KartuBagian(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Box(
                Modifier
                    .size(Ukuran.ikon)
                    .clip(CircleShape)
                    .background(w.wadah),
                contentAlignment = Alignment.Center
            ) { Icon(ikon, contentDescription = null, tint = w.isi, modifier = Modifier.size(Ukuran.ikonKecil)) }
        }
        Spacer(Modifier.height(Jarak.kecil))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
            Text(nilai, style = MaterialTheme.typography.headlineMedium, color = w.tegas)
            if (satuan.isNotEmpty()) {
                Text(satuan, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = Jarak.rapat))
            }
        }
        Text(keterangan, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        footer()
    }
}

/** Avatar inisial nama. */
@Composable
fun AvatarInisial(nama: String, modifier: Modifier = Modifier, size: Dp = Ukuran.avatar) {
    val inisial = nama.split(" ")
        .filter { it.isNotBlank() && it.first().isLetter() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(inisial, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

/** Baris berisi judul + subjudul + slot kiri/kanan (untuk kontak, info, dsb). */
@Composable
fun BarisDaftar(
    judul: String,
    modifier: Modifier = Modifier,
    subjudul: String? = null,
    leading: @Composable (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = Jarak.sedang, vertical = Jarak.kecil),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(Jarak.sedang))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
            Text(judul, style = MaterialTheme.typography.titleSmall)
            if (subjudul != null) {
                Text(subjudul, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (trailing != null) trailing()
    }
}

/** Teks kosong yang ramah untuk daftar tanpa isi. */
@Composable
fun TeksKosong(teks: String, modifier: Modifier = Modifier) {
    Text(
        teks,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(Jarak.besar)
    )
}
