package app.dashlator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.dashlator.DashlatorStore
import app.dashlator.Screen
import app.dashlator.data.Corpus
import app.dashlator.data.HistoryEntry
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.components.ScreenHeader
import app.dashlator.ui.kicker
import app.dashlator.ui.textDirection

/**
 * Everything translated this session, newest first. Nothing is written to disk
 * — there is no account and nothing leaves the phone, so the log lives and dies
 * with the app.
 */
@Composable
fun HistoryScreen(store: DashlatorStore, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHeader(title = "History", onBack = { store.go(Screen.Translate) })

        store.history.forEach { entry ->
            HistoryRow(entry = entry, onOpen = { store.openHistoryEntry(entry) })
        }
    }
}

@Composable
private fun HistoryRow(entry: HistoryEntry, onOpen: () -> Unit) {
    val phrase = Corpus.phrases[entry.phraseIndex]
    val target = Corpus.language(entry.tgt)
    val source = Corpus.language(entry.src)

    DashSurface(
        modifier = Modifier
            .fillMaxWidth()
            .bottomRule(DashColors.LineSoft),
        onClick = onOpen,
        hoverBackground = DashColors.HoverSoft,
        pressBackground = DashColors.Hover,
        padding = PaddingValues(horizontal = 2.dp, vertical = 10.dp),
        contentDescription = "Open this translation",
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DashText(
                    text = "${source.name} → ${target.name}".uppercase(),
                    style = kicker(size = 10f, color = DashColors.Ink45, tracking = .1f),
                )
                DashText(
                    text = entry.whenLabel.uppercase(),
                    style = kicker(size = 10f, color = DashColors.Ink45, tracking = .1f),
                )
            }
            DashText(
                text = phrase.text(entry.src),
                style = body(14f, DashColors.Ink70, direction = textDirection(source.rtl)),
            )
            DashText(
                text = phrase.text(entry.tgt),
                style = body(17f, DashColors.Ink, direction = textDirection(target.rtl)),
            )
        }
    }
}

/** The hairline under each row — the canvas's `border-bottom`. */
private fun Modifier.bottomRule(color: Color): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    drawRect(color, Offset(0f, size.height - stroke), Size(size.width, stroke))
}
