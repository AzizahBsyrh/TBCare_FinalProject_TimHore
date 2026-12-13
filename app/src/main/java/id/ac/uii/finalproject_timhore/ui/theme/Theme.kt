package id.ac.uii.finalproject_timhore.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/*
 * Pemetaan peran warna TBCare:
 *  primary/primaryContainer       -> aksi utama, status aman (sudah minum, wajar)
 *  secondary/secondaryContainer   -> informasi
 *  tertiary/tertiaryContainer     -> peringatan (perlu dipantau, stok menipis)
 *  error/errorContainer           -> bahaya (dosis terlewat, gejala berat)
 */
private val SkemaTerang = lightColorScheme(
    primary = HijauTua,
    onPrimary = Color.White,
    primaryContainer = Mint,
    onPrimaryContainer = HijauTuaGelap,
    secondary = BiruInfo,
    onSecondary = Color.White,
    secondaryContainer = BiruInfoMuda,
    onSecondaryContainer = BiruInfoTua,
    tertiary = Jingga,
    onTertiary = Color.White,
    tertiaryContainer = JinggaMuda,
    onTertiaryContainer = JinggaTua,
    error = Merah,
    onError = Color.White,
    errorContainer = MerahMuda,
    onErrorContainer = MerahTua,
    background = LatarTerang,
    onBackground = TeksTerang,
    surface = PermukaanTerang,
    onSurface = TeksTerang,
    surfaceVariant = PermukaanVarianTerang,
    onSurfaceVariant = TeksSekunderTerang,
    surfaceContainer = PermukaanTerang,
    surfaceContainerLow = PermukaanTerang,
    surfaceContainerHigh = PermukaanVarianTerang,
    outline = GarisTerang,
    outlineVariant = GarisHalusTerang,
)

private val SkemaGelap = darkColorScheme(
    primary = HijauMudaGelap,
    onPrimary = HijauPadaGelap,
    primaryContainer = HijauTua,
    onPrimaryContainer = Mint,
    secondary = BiruGelap,
    onSecondary = BiruInfoTua,
    secondaryContainer = BiruWadahGelap,
    onSecondaryContainer = BiruInfoMuda,
    tertiary = JinggaGelap,
    onTertiary = JinggaTua,
    tertiaryContainer = JinggaWadahGelap,
    onTertiaryContainer = JinggaMuda,
    error = MerahGelap,
    onError = MerahTua,
    errorContainer = MerahWadahGelap,
    onErrorContainer = MerahPadaWadahGelap,
    background = LatarGelap,
    onBackground = TeksGelap,
    surface = PermukaanGelap,
    onSurface = TeksGelap,
    surfaceVariant = PermukaanVarianGelap,
    onSurfaceVariant = TeksSekunderGelap,
    surfaceContainer = PermukaanGelap,
    surfaceContainerLow = PermukaanGelap,
    surfaceContainerHigh = PermukaanVarianGelap,
    outline = GarisGelap,
    outlineVariant = GarisHalusGelap,
)

private val BentukTbCare = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * Tema TBCare. Mengikuti mode gelap sistem; dynamic color sengaja tidak dipakai
 * agar warna brand konsisten (sama seperti saran modul Langkah 0).
 */
@Composable
fun FinalProject_TimHoreTheme(
    gelap: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (gelap) SkemaGelap else SkemaTerang,
        typography = Typography,
        shapes = BentukTbCare,
        content = content,
    )
}
