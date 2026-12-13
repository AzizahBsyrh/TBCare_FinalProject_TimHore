package id.ac.uii.finalproject_timhore.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import id.ac.uii.finalproject_timhore.ui.theme.Jarak
import id.ac.uii.finalproject_timhore.ui.theme.Ukuran

/*
 * Tata letak adaptif (materi P11).
 * Keputusan diambil dari KELAS LEBAR JENDELA, bukan dari orientasi atau jenis perangkat:
 *  - Compact  (< 600 dp)  : bottom navigation, satu kolom
 *  - Medium/Expanded      : navigation rail di kiri, dua kolom / list-detail
 */

/** Satu tujuan navigasi utama (tab). */
data class TujuanNavigasi(val label: String, val ikon: ImageVector)

/** Extension kecil agar keputusan "lebar atau tidak" ditulis di satu tempat. */
val WindowWidthSizeClass.layarLebar: Boolean get() = this != WindowWidthSizeClass.Compact

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TbCareTopBar(
    subjudul: String,
    jumlahBelumDibaca: Int,
    onBukaNotifikasi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TbCareLogo()
                Spacer(Modifier.width(Jarak.kecil))
                Column {
                    Text("TBCare", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(subjudul, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        actions = {
            // IconButton memberi target sentuh 48 dp walau ikonnya 24 dp.
            IconButton(onClick = onBukaNotifikasi) {
                BadgedBox(badge = { if (jumlahBelumDibaca > 0) Badge { Text("$jumlahBelumDibaca") } }) {
                    Icon(
                        Icons.Rounded.Notifications,
                        contentDescription = if (jumlahBelumDibaca > 0) "Notifikasi, $jumlahBelumDibaca belum dibaca" else "Notifikasi"
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

/**
 * Kerangka utama setiap peran. Layar sempit memakai NavigationBar di bawah,
 * layar lebar memakai NavigationRail di kiri. Isi tab tidak perlu tahu bedanya.
 */
@Composable
fun TbCareScaffold(
    lebar: WindowWidthSizeClass,
    tujuan: List<TujuanNavigasi>,
    terpilih: Int,
    onPilih: (Int) -> Unit,
    subjudul: String,
    jumlahBelumDibaca: Int,
    onBukaNotifikasi: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    val pakaiRail = lebar.layarLebar
    Row(modifier.fillMaxSize()) {
        if (pakaiRail) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                header = { TbCareLogo(Modifier.padding(vertical = Jarak.kecil)) }
            ) {
                tujuan.forEachIndexed { i, t ->
                    NavigationRailItem(
                        selected = i == terpilih,
                        onClick = { onPilih(i) },
                        icon = { Icon(t.ikon, contentDescription = null) },
                        label = { Text(t.label) },
                        colors = NavigationRailItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer)
                    )
                }
            }
        }
        Scaffold(
            modifier = Modifier.weight(1f),
            topBar = { TbCareTopBar(subjudul, jumlahBelumDibaca, onBukaNotifikasi) },
            bottomBar = {
                if (!pakaiRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        tujuan.forEachIndexed { i, t ->
                            NavigationBarItem(
                                selected = i == terpilih,
                                onClick = { onPilih(i) },
                                icon = { Icon(t.ikon, contentDescription = null) },
                                label = { Text(t.label) },
                                colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer)
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
        ) { padding -> content(padding) }
    }
}

/**
 * Satu kolom di layar sempit, dua kolom berdampingan di layar lebar.
 * Isi kolom ditulis sekali saja sebagai item LazyList, lalu disusun sesuai lebar.
 */
@Composable
fun TataLetakDuaKolom(
    lebar: WindowWidthSizeClass,
    modifier: Modifier = Modifier,
    kolomUtama: LazyListScope.() -> Unit,
    kolomPendamping: LazyListScope.() -> Unit,
) {
    if (!lebar.layarLebar) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(Jarak.sedang),
            verticalArrangement = Arrangement.spacedBy(Jarak.sedang)
        ) {
            kolomUtama()
            kolomPendamping()
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = Jarak.sedang),
            horizontalArrangement = Arrangement.spacedBy(Jarak.sedang)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = PaddingValues(vertical = Jarak.sedang),
                verticalArrangement = Arrangement.spacedBy(Jarak.sedang),
                content = kolomUtama
            )
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = PaddingValues(vertical = Jarak.sedang),
                verticalArrangement = Arrangement.spacedBy(Jarak.sedang),
                content = kolomPendamping
            )
        }
    }
}

/** Daftar satu kolom yang lebarnya dibatasi dan diletakkan di tengah pada layar lebar. */
@Composable
fun DaftarBerpusat(
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = Ukuran.lebarIsiMaks)
                .fillMaxWidth()
                .fillMaxHeight(),
            contentPadding = PaddingValues(Jarak.sedang),
            verticalArrangement = Arrangement.spacedBy(Jarak.sedang),
            content = content
        )
    }
}
