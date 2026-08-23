package app.dashlator.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.dashlator.DashlatorStore
import app.dashlator.Screen
import app.dashlator.SpeechRate
import app.dashlator.Toggles
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcon
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.cond
import app.dashlator.ui.components.ScreenHeader
import app.dashlator.ui.kicker

private data class ToggleSpec(
    val label: String,
    val note: String,
    val get: (Toggles) -> Boolean,
    val set: (Toggles, Boolean) -> Toggles,
)

private val TOGGLES = listOf(
    ToggleSpec(
        label = "Show romanization",
        note = "Latin reading under Devanagari and Arabic",
        get = { it.roman },
        set = { t, v -> t.copy(roman = v) },
    ),
    ToggleSpec(
        label = "Large output text",
        note = "For holding the phone out to someone",
        get = { it.large },
        set = { t, v -> t.copy(large = v) },
    ),
    ToggleSpec(
        label = "Detect spoken language",
        // Kept live rather than shown dead: it holds the preference a
        // recogniser will read the day one is wired in, and the note says
        // plainly that speech input is what it steers.
        note = "Picks between your two packs once speech input is on",
        get = { it.autodetect },
        set = { t, v -> t.copy(autodetect = v) },
    ),
)

@Composable
fun SettingsScreen(store: DashlatorStore, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(title = "Settings", onBack = { store.go(Screen.Translate) })

        Column(modifier = Modifier.fillMaxWidth()) {
            SectionLabel("Reading")
            TOGGLES.forEach { spec ->
                ToggleRow(
                    spec = spec,
                    value = spec.get(store.toggles),
                    onChange = { store.updateToggles(spec.set(store.toggles, it)) },
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            SectionLabel("Speech rate")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DashColors.Line),
            ) {
                SpeechRate.entries.forEach { rate ->
                    RateOption(
                        rate = rate,
                        selected = store.rate == rate,
                        onSelect = { store.selectRate(rate) },
                    )
                }
            }
        }

        OfflineLockNote()

        DashSurface(
            onClick = { store.go(Screen.Onboarding) },
            border = DashColors.Line,
            hoverBackground = DashColors.Hover,
            pressBackground = DashColors.SelectTint,
            padding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        ) {
            DashText(text = "Replay first-run setup", style = cond(14f, DashColors.Ink))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    DashText(
        text = text.uppercase(),
        style = kicker(size = 10f, color = DashColors.Ink50),
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun ToggleRow(spec: ToggleSpec, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bottomRule(DashColors.LineSoft)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            DashText(text = spec.label, style = body(14f, DashColors.Ink))
            DashText(text = spec.note, style = body(11f, DashColors.Ink55))
        }
        Switch(checked = value, onToggle = { onChange(!value) }, label = spec.label)
    }
}

/** The system's switch: a square 44×24 cell with a square 16×16 knob. No pill. */
@Composable
private fun Switch(checked: Boolean, onToggle: () -> Unit, label: String) {
    val knobOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = tween(durationMillis = 160),
        label = "knob",
    )

    DashSurface(
        modifier = Modifier.size(width = 44.dp, height = 24.dp),
        onClick = onToggle,
        background = if (checked) DashColors.Accent else Color.Transparent,
        hoverBackground = if (checked) DashColors.AccentHover else DashColors.Hover,
        pressBackground = if (checked) DashColors.AccentDeep else DashColors.SelectTint,
        border = if (checked) DashColors.Accent else DashColors.Ink28,
        role = Role.Switch,
        contentDescription = label,
    ) {
        Box(
            modifier = Modifier
                .offset(x = knobOffset, y = 2.dp)
                .size(16.dp)
                .background(if (checked) DashColors.Bg else DashColors.Ink45),
        )
    }
}

@Composable
private fun RowScope.RateOption(rate: SpeechRate, selected: Boolean, onSelect: () -> Unit) {
    DashSurface(
        modifier = Modifier
            .weight(1f)
            .leftRule(DashColors.Line),
        onClick = onSelect,
        background = if (selected) DashColors.Accent else Color.Transparent,
        hoverBackground = if (selected) DashColors.AccentHover else DashColors.Hover,
        pressBackground = if (selected) DashColors.AccentDeep else DashColors.SelectTint,
        padding = PaddingValues(vertical = 8.dp),
        contentAlignment = Alignment.Center,
        contentDescription = "Speech rate ${rate.label}",
    ) {
        DashText(
            text = rate.label,
            style = body(13f, if (selected) DashColors.Bg else DashColors.Ink),
        )
    }
}

/** Not a setting — a statement. There is no switch because there is no network. */
@Composable
private fun OfflineLockNote() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DashColors.LockTint)
            .border(1.dp, DashColors.ChipBorder)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        DashIcon(
            icon = DashIcons.Lock,
            size = 18.dp,
            tint = DashColors.AccentDeep,
            modifier = Modifier.padding(top = 2.dp),
        )
        Column {
            DashText(
                text = "Offline lock — permanent",
                style = cond(15f, DashColors.AccentDark),
            )
            DashText(
                text = "No network permission is declared in the manifest. " +
                    "There is nothing to switch off.",
                style = body(12f, DashColors.Ink65, lineHeight = 12f * 1.5f),
            )
        }
    }
}

private fun Modifier.bottomRule(color: Color): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    drawRect(color, Offset(0f, size.height - stroke), Size(size.width, stroke))
}

private fun Modifier.leftRule(color: Color): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    drawRect(color, Offset(0f, 0f), Size(stroke, size.height))
}
