package app.dashlator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.dashlator.Screen
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcon
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.kicker

private data class Tab(val screen: Screen, val label: String, val icon: ImageVector)

private val TABS = listOf(
    Tab(Screen.Translate, "Translate", DashIcons.TabTranslate),
    Tab(Screen.Conversation, "Talk", DashIcons.TabTalk),
    Tab(Screen.Phrasebook, "Phrases", DashIcons.TabPhrases),
    Tab(Screen.Packs, "Packs", DashIcons.TabPacks),
)

/** A rule drawn along the element's top edge, the way the canvas uses `border-top`. */
private fun Modifier.topRule(color: Color, width: Dp): Modifier = drawBehind {
    val stroke = width.toPx()
    drawRect(color, topLeft = Offset(0f, 0f), size = Size(size.width, stroke))
}

/**
 * The four-tab bar. The active tab is marked by a 2dp accent rule along its top
 * edge — this system marks selection with a rule, never a filled pill.
 */
@Composable
fun TabBar(
    active: Screen?,
    onSelect: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .topRule(DashColors.Line, 1.dp)
            .navigationBarsPadding(),
    ) {
        TABS.forEach { tab ->
            TabButton(
                tab = tab,
                selected = active == tab.screen,
                onSelect = { onSelect(tab.screen) },
            )
        }
    }
}

@Composable
private fun RowScope.TabButton(
    tab: Tab,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val foreground = if (selected) DashColors.AccentDeep else DashColors.Ink55
    DashSurface(
        modifier = Modifier.weight(1f),
        onClick = onSelect,
        hoverBackground = DashColors.HoverSoft,
        pressBackground = DashColors.Hover,
        contentDescription = tab.label,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (selected) Modifier.topRule(DashColors.Accent, 2.dp) else Modifier)
                .padding(top = 9.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            DashIcon(icon = tab.icon, size = 19.dp, tint = foreground)
            DashText(
                text = tab.label.uppercase(),
                style = kicker(size = 11f, color = foreground, tracking = .06f),
            )
        }
    }
}
