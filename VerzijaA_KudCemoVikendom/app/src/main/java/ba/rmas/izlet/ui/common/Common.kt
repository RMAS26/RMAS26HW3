package ba.rmas.izlet.ui.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ba.rmas.izlet.logic.DayRating
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IzletTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) {
        darkColorScheme(primary = Color(0xFF8FD3A8), secondary = Color(0xFF9CC4E4))
    } else {
        lightColorScheme(primary = Color(0xFF2E6B45), secondary = Color(0xFF35658A))
    }
    MaterialTheme(colorScheme = colors, content = content)
}

fun formatTimestamp(millis: Long): String =
    SimpleDateFormat("dd.MM. 'u' HH:mm", Locale.forLanguageTag("bs")).format(Date(millis))

@Composable
fun OfflineBanner(fetchedAt: Long?, modifier: Modifier = Modifier) {
    val text = if (fetchedAt != null) {
        "Nema interneta – prognoza od ${formatTimestamp(fetchedAt)}"
    } else {
        "Nema interneta"
    }
    Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = modifier.fillMaxWidth()) {
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

@Composable
fun RatingChip(rating: DayRating, modifier: Modifier = Modifier) {
    val (bg, fg) = when (rating) {
        DayRating.EXCELLENT -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        DayRating.GOOD -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        DayRating.BAD -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(color = bg, shape = MaterialTheme.shapes.small, modifier = modifier) {
        Text(
            text = rating.label,
            color = fg,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
