package id.ac.uii.finalproject_timhore.ui.bersama

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.uii.finalproject_timhore.data.ChatMessage
import id.ac.uii.finalproject_timhore.data.DataAwal
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.ui.components.AvatarInisial
import id.ac.uii.finalproject_timhore.ui.components.IsiDenganStatus
import id.ac.uii.finalproject_timhore.ui.components.PreviewTbCare
import id.ac.uii.finalproject_timhore.ui.components.TeksKosong
import id.ac.uii.finalproject_timhore.ui.theme.FinalProject_TimHoreTheme
import id.ac.uii.finalproject_timhore.ui.theme.Jarak
import id.ac.uii.finalproject_timhore.ui.theme.Ukuran

/** Isi percakapan (dipakai di tab maupun layar penuh). Stateless. */
@Composable
fun ChatContent(
    uiState: ChatUiState,
    onDrafBerubah: (String) -> Unit,
    onTemplateDipilih: (String) -> Unit,
    onKirim: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    // Efek samping UI murni (gulir ke pesan terakhir) boleh di composable.
    LaunchedEffect(uiState.pesan.size) {
        if (uiState.pesan.isNotEmpty()) listState.animateScrollToItem(uiState.pesan.lastIndex)
    }

    Column(modifier.fillMaxSize().imePadding()) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            if (uiState.pesan.isEmpty()) {
                TeksKosong("Belum ada pesan. Mulai percakapan dengan semangat!")
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.widthIn(max = Ukuran.lebarIsiMaks).fillMaxSize(),
                contentPadding = PaddingValues(Jarak.sedang),
                verticalArrangement = Arrangement.spacedBy(Jarak.kecil)
            ) {
                items(uiState.pesan, key = { it.id }) { pesan ->
                    Box(Modifier.animateItem()) {
                        GelembungPesan(pesan, milikSaya = pesan.senderRole == uiState.peranSaya)
                    }
                }
            }
        }

        if (uiState.tampilkanTemplate) {
            // LazyRow untuk deretan chip (materi P10).
            LazyRow(
                contentPadding = PaddingValues(horizontal = Jarak.sedang),
                horizontalArrangement = Arrangement.spacedBy(Jarak.kecil)
            ) {
                items(uiState.template, key = { it }) { template ->
                    AssistChip(onClick = { onTemplateDipilih(template) }, label = { Text(template) })
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
            Row(Modifier.fillMaxWidth().padding(Jarak.kecil), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = uiState.draf,
                    onValueChange = onDrafBerubah,
                    placeholder = { Text("Tulis pesan…") },
                    isError = uiState.drafTerlaluPanjang,
                    shape = MaterialTheme.shapes.extraLarge,
                    maxLines = 4,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(Jarak.kecil))
                FilledIconButton(onClick = onKirim, enabled = uiState.bisaKirim) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Kirim pesan")
                }
            }
        }
    }
}

@Composable
private fun GelembungPesan(pesan: ChatMessage, milikSaya: Boolean) {
    val besar = Jarak.besar
    val kecil = Jarak.rapat
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (milikSaya) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!milikSaya) {
            AvatarInisial(pesan.senderName, size = Ukuran.avatarKecil)
            Spacer(Modifier.width(Jarak.kecil))
        }
        Column(
            Modifier
                .widthIn(max = 280.dp)
                .background(
                    if (milikSaya) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    RoundedCornerShape(
                        topStart = besar, topEnd = besar,
                        bottomStart = if (milikSaya) besar else kecil,
                        bottomEnd = if (milikSaya) kecil else besar
                    )
                )
                .padding(horizontal = Jarak.sedang, vertical = Jarak.kecil),
            verticalArrangement = Arrangement.spacedBy(Jarak.rapat)
        ) {
            if (!milikSaya) {
                Text(
                    "${pesan.senderName} • ${pesan.senderRole.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                pesan.text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (milikSaya) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                pesan.time,
                style = MaterialTheme.typography.labelSmall,
                color = if (milikSaya) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

/** Layar chat penuh dengan tombol kembali (dibuka dari detail pasien). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    uiState: ChatUiState,
    onDrafBerubah: (String) -> Unit,
    onTemplateDipilih: (String) -> Unit,
    onKirim: () -> Unit,
    onKembali: () -> Unit,
    onCobaLagi: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(uiState.pasien?.name.orEmpty(), style = MaterialTheme.typography.titleMedium)
                        Text(
                            "PMO: ${uiState.pasien?.pmoName.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onKembali) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        IsiDenganStatus(
            memuat = uiState.memuat,
            pesanGagal = uiState.pesanGagal,
            adaData = uiState.pasien != null,
            onCobaLagi = onCobaLagi,
            modifier = Modifier.padding(padding),
        ) {
            ChatContent(uiState, onDrafBerubah, onTemplateDipilih, onKirim)
        }
    }
}

@PreviewTbCare
@Composable
private fun ChatPreview() {
    FinalProject_TimHoreTheme {
        ChatContent(
            uiState = ChatUiState(
                pasien = DataAwal.pasien.first(),
                peranSaya = UserRole.PMO,
                pesan = DataAwal.pesan().filter { it.patientId == "p1" },
                template = DataAwal.templatePesan,
                draf = "Semangat ya!",
                memuat = false,
            ),
            onDrafBerubah = {}, onTemplateDipilih = {}, onKirim = {}
        )
    }
}
