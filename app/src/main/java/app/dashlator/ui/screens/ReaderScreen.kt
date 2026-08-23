package app.dashlator.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import app.dashlator.DashlatorStore
import app.dashlator.ReaderPayload
import app.dashlator.data.Corpus
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.components.GhostIconButton
import app.dashlator.ui.components.OutlineButton
import app.dashlator.ui.components.SpeechNoticeStrip
import app.dashlator.ui.kicker
import app.dashlator.ui.textDirection

/**
 * Reader mode — the canvas's "hold it up" step.
 *
 * The whole point of the product is the moment the phone is turned around, and
 * the output plate is sized for the person holding it. This is the same
 * translation at the size the other person reads it at: one line of ink on the
 * paper ground, nothing else on screen competing for it, and the screen kept
 * awake while it is up.
 *
 * Full-bleed over the shell, like the camera view — the tab bar is not
 * something to offer someone who is being handed a phone to read.
 */
@Composable
fun ReaderScreen(
    store: DashlatorStore,
    payload: ReaderPayload,
    speak: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val language = Corpus.language(payload.languageCode)

    // Held out to be read, so it should not go dark mid-sentence. Cleared on
    // the way out rather than left set on the window.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DashColors.Bg)
            .displayCutoutPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            DashText(
                text = "${payload.sourceLabel} · ${language.name}".uppercase(),
                style = kicker(size = 10.5f, color = DashColors.AccentDeep, tracking = .14f),
            )
            GhostIconButton(
                icon = DashIcons.Close,
                onClick = { store.closeReader() },
                contentDescription = "Close reader",
                size = 32.dp,
                iconSize = 15.dp,
            )
        }

        // The one framed object, given the whole column: marks in the accent,
        // like the output plate it was opened from.
        DashSurface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            border = DashColors.Line,
            marks = DashColors.MarkAccent,
            padding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
            ) {
                val size = readerTextSize(payload.text.length)
                DashText(
                    text = payload.text,
                    style = body(
                        size = size,
                        color = DashColors.Ink,
                        weight = FontWeight.Medium,
                        lineHeight = size * 1.25f,
                        direction = textDirection(language.rtl),
                    ),
                    align = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (!payload.roman.isNullOrEmpty()) {
                    // Romanization is Latin whatever the line above is, so it
                    // is pinned left-to-right rather than inheriting the
                    // language's direction.
                    DashText(
                        text = payload.roman,
                        style = body(
                            size = 15f,
                            color = DashColors.Ink55,
                            italic = true,
                            direction = TextDirection.Ltr,
                        ),
                        align = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        store.speechNotice?.let { notice ->
            SpeechNoticeStrip(notice = notice, onDismiss = store::dismissSpeechNotice)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlineButton(
                label = "Play aloud",
                onClick = { speak(payload.text, payload.languageCode) },
                modifier = Modifier.weight(1f),
                icon = DashIcons.Speaker2,
                height = 46.dp,
                fontSize = 15f,
            )
            Box(modifier = Modifier.width(4.dp))
            DashText(
                text = "Screen stays\nawake",
                style = body(11f, DashColors.Ink50, lineHeight = 11f * 1.35f),
                align = TextAlign.End,
            )
        }
    }
}

/**
 * How big the line can be set and still fit without scrolling.
 *
 * Fixed steps rather than a measured fit: the sizes are the design's own scale
 * carried upward, and a phrase that changes length by a word should not change
 * type size under the reader's eyes. Anything longer than the last step scrolls.
 */
private fun readerTextSize(length: Int): Float = when {
    length <= 12 -> 62f
    length <= 24 -> 50f
    length <= 44 -> 40f
    length <= 80 -> 32f
    else -> 26f
}
