package app.dashlator.ui.components

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcon
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.kicker
import kotlinx.coroutines.delay
import java.util.Date

/**
 * The app's own status row.
 *
 * The design draws the offline chip *inside* the status bar, between the clock
 * and the battery — which no app can do to the system bar. So Dashlator hides
 * the system bar and draws this row itself, with the real clock and the real
 * battery level rather than the canvas's 9:41 / 86%. Layout is the canvas's.
 */
@Composable
fun StatusRow(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    var clock by remember { mutableStateOf(DateFormat.getTimeFormat(context).format(Date())) }
    var battery by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(context) {
        while (true) {
            clock = DateFormat.getTimeFormat(context).format(Date())
            // Reading the sticky battery broadcast: no receiver registered, so
            // no lifecycle to unwind and no export flag to reason about.
            val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = status?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = status?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (level >= 0 && scale > 0) battery = level.toFloat() / scale
            delay(10_000)
        }
    }

    // `tnum` keeps the clock and the percentage from jittering as digits change.
    val tabular = body(11f, DashColors.Ink60, letterSpacing = .04f.em)
        .copy(fontFeatureSettings = "tnum")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        DashText(text = clock, style = tabular)

        OfflineChip()

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DashText(text = "${(battery * 100).toInt()}%", style = tabular)
            BatteryGlyph(level = battery)
        }
    }
}

/**
 * "Offline is stated, not implied." The chip is never conditional — there is no
 * network permission for it to reflect, so it cannot say anything else.
 */
@Composable
private fun OfflineChip() {
    Row(
        modifier = Modifier
            .border(1.dp, DashColors.ChipBorder)
            .padding(horizontal = 7.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        DashIcon(
            icon = DashIcons.Offline,
            size = 10.dp,
            tint = DashColors.AccentDeep,
            contentDescription = null,
        )
        DashText(
            text = "OFFLINE",
            style = kicker(size = 10f, color = DashColors.AccentDeep),
        )
    }
}

/** The 20×10 battery cell, filled in proportion to the real charge. */
@Composable
private fun BatteryGlyph(level: Float) {
    Box(
        modifier = Modifier
            .size(width = 20.dp, height = 10.dp)
            .border(1.dp, DashColors.Ink45),
    ) {
        Box(
            modifier = Modifier
                .padding(1.5.dp)
                .fillMaxHeight()
                .fillMaxWidth(level.coerceIn(0f, 1f))
                .background(DashColors.Ink60),
        )
    }
}
