package app.dashlator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import app.dashlator.DashlatorStore
import app.dashlator.Screen
import app.dashlator.data.Corpus
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.components.GhostIconButton
import app.dashlator.ui.components.PrimaryButton
import app.dashlator.ui.kicker
import app.dashlator.ui.textDirection

/**
 * Camera scan — the one screen that reverses out of the paper ground onto the
 * deep accent field, so translated signs read like a heads-up overlay.
 *
 * PROTOTYPE. No camera is opened and no permission is declared: the two boxes
 * carry the canned site-sign strings from the design. Replacing this with
 * CameraX plus ML Kit text recognition is the seam — the chrome, the boxes and
 * the freeze action all stay.
 */
@Composable
fun CameraScanScreen(
    store: DashlatorStore,
    speak: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val helmet = Corpus.scanHelmet(store.tgt, store.currentPhrase, store.phraseIndex)
    val report = Corpus.scanReport(store.tgt)

    Column(
        modifier = modifier
            .fillMaxSize()
            // The deep field paints edge to edge, including under a cutout;
            // only the chrome is inset from it.
            .background(DashColors.AccentDark)
            .displayCutoutPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            GhostIconButton(
                icon = DashIcons.Close,
                onClick = { store.go(Screen.Translate) },
                contentDescription = "Close scan",
                size = 32.dp,
                iconSize = 15.dp,
                tint = DashColors.Bg,
                border = DashColors.PaperOnDark35,
            )
            DashText(
                text = "Scan · ${store.srcLang.name} → ${store.tgtLang.name}".uppercase(),
                style = kicker(size = 11f, color = DashColors.Bg, tracking = .14f),
            )
            // Balances the close button so the title stays optically centred.
            Box(modifier = Modifier.width(32.dp))
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, DashColors.PaperOnDark30)
                .clipToBounds()
                .hatching(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
            ) {
                ScanBox(
                    original = "SAFETY HELMET REQUIRED",
                    translated = helmet,
                    rtl = store.tgtLang.rtl,
                    modifier = Modifier.fillMaxWidth(),
                )
                ScanBox(
                    original = "REPORT TO SITE OFFICE",
                    translated = report,
                    rtl = store.tgtLang.rtl,
                    modifier = Modifier.fillMaxWidth(.8f),
                )
                DashText(
                    text = "Text recognition and translation both run on-device. " +
                        "Nothing leaves the phone.",
                    style = body(11f, DashColors.PaperOnDark50),
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GhostIconButton(
                icon = DashIcons.Speaker1,
                onClick = { speak(helmet, store.tgt) },
                contentDescription = "Read the scan aloud",
                size = 44.dp,
                iconSize = 18.dp,
                tint = DashColors.Bg,
                border = DashColors.PaperOnDark35,
            )
            PrimaryButton(
                label = "Freeze & hold up",
                onClick = { store.go(Screen.Translate) },
                height = 48.dp,
                fontSize = 15f,
                tracking = .04f,
                horizontalPadding = 26.dp,
            )
        }
    }
}

/** One recognised sign: the source line small, the translation large. */
@Composable
private fun ScanBox(
    original: String,
    translated: String,
    rtl: Boolean,
    modifier: Modifier = Modifier,
) {
    DashSurface(
        modifier = modifier,
        background = DashColors.ScanBoxFill,
        border = DashColors.ScanBox,
        padding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Column {
            DashText(
                text = original,
                style = body(12f, DashColors.PaperOnDark50),
                modifier = Modifier.padding(bottom = 3.dp),
            )
            DashText(
                text = translated,
                style = body(20f, DashColors.Bg, direction = textDirection(rtl)),
            )
        }
    }
}

/**
 * The 45° hatch standing in for a live preview — the canvas's
 * `repeating-linear-gradient(135deg, …)` at 8px on, 8px off.
 */
private fun Modifier.hatching(): Modifier = drawBehind {
    val period = 16.dp.toPx()
    val stroke = 8.dp.toPx()
    // A 135° CSS gradient runs top-left to bottom-right; the stripes it produces
    // are perpendicular to that, so the lines are drawn on the other diagonal.
    val span = size.width + size.height
    var offset = -size.height
    while (offset < span) {
        drawLine(
            color = DashColors.PaperOnDark05,
            start = Offset(offset, 0f),
            end = Offset(offset + size.height, size.height),
            strokeWidth = stroke,
            cap = StrokeCap.Butt,
        )
        offset += period
    }
}
