package id.ac.uii.finalproject_timhore.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import id.ac.uii.finalproject_timhore.data.DoseStatus
import id.ac.uii.finalproject_timhore.data.RiskLevel
import id.ac.uii.finalproject_timhore.data.SymptomSeverity

/** Nada makna sebuah status. Warnanya selalu diambil dari peran colorScheme, jadi ikut mode gelap. */
enum class Nada { AMAN, INFO, PERINGATAN, BAHAYA, NETRAL }

data class WarnaNada(val wadah: Color, val isi: Color, val tegas: Color)

@Composable
fun Nada.warna(): WarnaNada {
    val c = MaterialTheme.colorScheme
    return when (this) {
        Nada.AMAN -> WarnaNada(c.primaryContainer, c.onPrimaryContainer, c.primary)
        Nada.INFO -> WarnaNada(c.secondaryContainer, c.onSecondaryContainer, c.secondary)
        Nada.PERINGATAN -> WarnaNada(c.tertiaryContainer, c.onTertiaryContainer, c.tertiary)
        Nada.BAHAYA -> WarnaNada(c.errorContainer, c.onErrorContainer, c.error)
        Nada.NETRAL -> WarnaNada(c.surfaceVariant, c.onSurfaceVariant, c.outline)
    }
}

/* Extension function (materi P4) untuk memetakan status data ke nada tampilan. */

fun RiskLevel.nada(): Nada = when (this) {
    RiskLevel.RENDAH -> Nada.AMAN
    RiskLevel.SEDANG -> Nada.PERINGATAN
    RiskLevel.TINGGI -> Nada.BAHAYA
}

fun SymptomSeverity.nada(): Nada = when (this) {
    SymptomSeverity.WAJAR -> Nada.AMAN
    SymptomSeverity.PANTAU -> Nada.PERINGATAN
    SymptomSeverity.BAHAYA -> Nada.BAHAYA
}

fun DoseStatus.nada(): Nada = when (this) {
    DoseStatus.DIMINUM -> Nada.AMAN
    DoseStatus.TERLEWAT -> Nada.BAHAYA
    DoseStatus.MENUNGGU -> Nada.NETRAL
}
