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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dashlator.DashlatorStore
import app.dashlator.ScanState
import app.dashlator.Screen
import app.dashlator.data.Corpus
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.components.GhostIconButton
import app.dashlator.ui.components.NoticeStrip
import app.dashlator.ui.components.NoticeTone
import app.dashlator.ui.components.PrimaryButton
import app.dashlator.ui.components.SpeechNoticeStrip
import app.dashlator.ui.kicker
import app.dashlator.ui.textDirection
import kotlinx.coroutines.delay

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

    // The frame takes a moment to resolve. With no camera behind it the wait
    // is the only honest part of the scan, and it is what makes "reading the
    // frame" and "nothing in the frame" two states a person can tell apart.
    LaunchedEffect(store.scanNonce) {
        delay(SETTLE_MILLIS)
        store.settleScan()
    }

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
                when (store.scanState) {
                    ScanState.Scanning -> DashText(
                        text = "Reading the frame".uppercase(),
                        style = kicker(size = 11f, color = DashColors.PaperOnDark50, tracking = .16f),
                        align = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    ScanState.Found -> {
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

                    // Nothing recognised. Said plainly, with the three things
                    // that actually fix it — and with the reassurance that a
                    // failed scan is not a failed upload, because there was
                    // never an upload.
                    ScanState.Empty -> NoticeStrip(
                        headline = "No text in the frame",
                        copy = "Nothing was recognised. Hold the phone steadier, move closer " +
                            "to the sign, or find more light. Nothing was sent anywhere — " +
                            "there is nowhere for it to go.",
                        tone = NoticeTone.Dark,
                    )
                }
            }
        }

        store.speechNotice?.let { notice ->
            SpeechNoticeStrip(
                notice = notice,
                onDismiss = store::dismissSpeechNotice,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                tone = NoticeTone.Dark,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (store.scanState) {
                ScanState.Found -> {
                    // A scan that resolved is still a scan of one moment; the
                    // sign moves, the light changes, and looking again has to
                    // be possible from here rather than only from the empty
                    // state.
                    GhostIconButton(
                        icon = DashIcons.Rescan,
                        onClick = { store.rescan() },
                        contentDescription = "Scan again",
                        size = 44.dp,
                        iconSize = 18.dp,
                        tint = DashColors.Bg,
                        border = DashColors.PaperOnDark35,
                    )
                    GhostIconButton(
                        icon = DashIcons.Speaker1,
                        onClick = { speak(helmet, store.tgt) },
                        contentDescription = "Read the scan aloud",
                        size = 44.dp,
                        iconSize = 18.dp,
                        tint = DashColors.Bg,
                        border = DashColors.PaperOnDark35,
                    )
                    // "Freeze and hold up" now means it: the scanned line goes
                    // straight to reader mode, at the size the person the sign
                    // is being explained to can read.
                    PrimaryButton(
                        label = "Freeze & hold up",
                        onClick = {
                            store.openReader(
                                text = helmet,
                                roman = null,
                                languageCode = store.tgt,
                                sourceLabel = "Scanned sign",
                            )
                        },
                        height = 48.dp,
                        fontSize = 15f,
                        tracking = .04f,
                        horizontalPadding = 26.dp,
                    )
                }

                ScanState.Empty -> PrimaryButton(
                    label = "Scan again",
                    onClick = { store.rescan() },
                    icon = DashIcons.Rescan,
                    height = 48.dp,
                    fontSize = 15f,
                    tracking = .04f,
                    horizontalPadding = 26.dp,
                )

                // Nothing to press yet; the row keeps its height so the frame
                // above does not resize under the scan.
                ScanState.Scanning -> Box(modifier = Modifier.height(48.dp))
            }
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

/** How long the frame is given to resolve before it reports. */
private const val SETTLE_MILLIS = 700L
