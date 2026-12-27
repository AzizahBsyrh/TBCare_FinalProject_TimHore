package id.ac.uii.finalproject_timhore.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.ui.tampil
import id.ac.uii.finalproject_timhore.ui.theme.FinalProject_TimHoreTheme
import id.ac.uii.finalproject_timhore.ui.theme.Gerak
import id.ac.uii.finalproject_timhore.ui.theme.Jarak
import id.ac.uii.finalproject_timhore.ui.theme.Nada
import id.ac.uii.finalproject_timhore.ui.theme.Ukuran

/** Tiga keadaan utama layar, dipakai sebagai target Crossfade. */
private enum class KeadaanIsi { MEMUAT, GAGAL, BERISI }

/**
 * Pembungkus keadaan memuat, gagal, dan berisi untuk setiap layar yang membaca data (rubrik 80%).
 *
 *  - Belum ada data + memuat  -> indikator berputar di tengah.
 *  - Belum ada data + gagal   -> pesan gagal + tombol "Coba lagi".
 *  - Sudah ada data           -> isi layar; bila sinkronisasi gagal, isi tetap tampil (data terakhir
 *                                dari Room) dengan pita peringatan + "Coba lagi" di atasnya.
 *
 * Perpindahan antar keadaan memakai Crossfade, pita & garis memuat memakai AnimatedVisibility
 * (materi sesi 25), dengan durasi singkat [Gerak.singkat] agar tidak mengganggu.
 */
@Composable
fun IsiDenganStatus(
    memuat: Boolean,
    pesanGagal: Teks?,
    adaData: Boolean,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier,
    isi: @Composable () -> Unit,
) {
    val keadaan = when {
        adaData -> KeadaanIsi.BERISI
        pesanGagal != null -> KeadaanIsi.GAGAL
        else -> KeadaanIsi.MEMUAT
    }
    val teksGagal = pesanGagal?.tampil()
    Crossfade(keadaan, modifier, animationSpec = tween(Gerak.singkat), label = "keadaan isi") { k ->
        when (k) {
            KeadaanIsi.GAGAL -> LayarGagal(teksGagal.orEmpty(), onCobaLagi)
            KeadaanIsi.MEMUAT -> LayarMemuat()
            KeadaanIsi.BERISI -> Column(Modifier.fillMaxSize()) {
                AnimatedVisibility(memuat, enter = fadeIn(tween(Gerak.singkat)), exit = fadeOut(tween(Gerak.singkat))) {
                    LinearProgressIndicator(
                        Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "Memperbarui data" }
                    )
                }
                AnimatedVisibility(teksGagal != null, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    PitaGagal(teksGagal.orEmpty(), onCobaLagi)
                }
                Box(Modifier.weight(1f)) { isi() }
            }
        }
    }
}

@Composable
fun LayarMemuat(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = "Memuat data" })
    }
}

@Composable
fun LayarGagal(pesan: String, onCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(Jarak.besar), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Jarak.sedang),
            modifier = Modifier.widthIn(max = Ukuran.lebarIsiMaks)
        ) {
            Icon(
                Icons.Rounded.CloudOff, contentDescription = null,
                tint = MaterialTheme.colorScheme.error, modifier = Modifier.padding(Jarak.kecil)
            )
            Text("Gagal memuat", style = MaterialTheme.typography.titleMedium)
            Text(
                pesan, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onCobaLagi, modifier = Modifier.heightIn(min = Ukuran.targetSentuh)) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Text("Coba lagi", modifier = Modifier.padding(start = Jarak.kecil))
            }
        }
    }
}

/** Pita di atas isi layar saat data terbaru gagal diambil tetapi data terakhir masih ada. */
@Composable
private fun PitaGagal(pesan: String, onCobaLagi: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Jarak.sedang, vertical = Jarak.kecil),
        verticalArrangement = Arrangement.spacedBy(Jarak.kecil)
    ) {
        KotakInfo(
            teks = "$pesan Menampilkan data terakhir yang tersimpan di HP.",
            nada = Nada.PERINGATAN,
            ikon = Icons.Rounded.CloudOff,
        )
        OutlinedButton(
            onClick = onCobaLagi,
            modifier = Modifier
                .align(Alignment.End)
                .heightIn(min = Ukuran.targetSentuh)
        ) { Text("Coba lagi") }
    }
}

@Preview(showBackground = true)
@Composable
private fun LayarGagalPreview() {
    FinalProject_TimHoreTheme {
        LayarGagal("Gagal memuat data terbaru. Periksa koneksi internet lalu coba lagi.", onCobaLagi = {})
    }
}
