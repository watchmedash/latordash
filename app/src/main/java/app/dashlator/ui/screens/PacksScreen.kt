package app.dashlator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import app.dashlator.data.Corpus
import app.dashlator.data.Language
import app.dashlator.speech.Speaker
import app.dashlator.speech.VoiceStatus
import app.dashlator.ui.Corner
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.cond
import app.dashlator.ui.kicker
import app.dashlator.ui.screenTitle

/**
 * The pack manager that never downloads anything.
 *
 * Every pack ships inside the APK, so this screen manages voices and states
 * rather than transfers — the design's point that offline is a property of the
 * build, not a mode you switch on.
 */
@Composable
fun PacksScreen(
    speaker: Speaker,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        DashText(text = "Language packs", style = screenTitle(tracking = 0f))

        DashSurface(
            modifier = Modifier.fillMaxWidth(),
            border = DashColors.Line,
            marks = DashColors.Mark,
            markCorners = Corner.DIAGONAL,
            padding = PaddingValues(13.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    DashText(
                        text = "Bundled with install".uppercase(),
                        style = kicker(size = 10f, color = DashColors.Ink50),
                    )
                    DashText(
                        text = Corpus.BUNDLE_SIZE,
                        style = cond(30f, DashColors.Ink, lineHeight = 33f),
                    )
                }
                DashText(
                    text = "${Corpus.languages.size} of ${Corpus.languages.size} packs\n" +
                        "0 downloads pending",
                    style = body(12f, DashColors.Ink60, lineHeight = 12f * 1.4f),
                    align = TextAlign.End,
                )
            }
        }

        Corpus.languages.forEach { language ->
            PackRow(language = language, speaker = speaker)
        }

        DashText(
            text = "Every pack ships inside the APK. Dashlator declares no INTERNET " +
                "permission, so nothing here can be fetched, metered or expired. Voice packs " +
                "come from the system TTS engine; where a device has none, Dashlator falls " +
                "back to romanized text.",
            style = body(12f, DashColors.Ink55, lineHeight = 12f * 1.5f),
        )
    }
}

@Composable
private fun PackRow(language: Language, speaker: Speaker) {
    // The canvas prints "Voice installed" for all five. The engine is real here,
    // so the row reports what this device can actually say — which is the whole
    // reason Urdu replaced Nepali.
    val voice = when (speaker.voiceStatus(language.code)) {
        VoiceStatus.Installed -> "Voice installed"
        VoiceStatus.MissingData -> "Voice needs data"
        VoiceStatus.Missing -> "No voice — romanized"
        VoiceStatus.Unknown -> "Checking voice"
    }

    DashSurface(
        modifier = Modifier.fillMaxWidth(),
        border = DashColors.Line,
        padding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                DashText(
                    text = "${language.native} · ${language.name}",
                    style = cond(19f, DashColors.Ink),
                )
                DashText(
                    text = "$voice · text + speech",
                    style = body(11f, DashColors.Ink55),
                )
            }
            DashSurface(
                background = DashColors.SelectTintStrong,
                padding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
            ) {
                DashText(
                    text = "Bundled".uppercase(),
                    style = cond(11f, DashColors.TagFg, letterSpacing = .08f.em),
                )
            }
            DashText(
                text = language.size,
                style = body(12f, DashColors.Ink60).copy(fontFeatureSettings = "tnum"),
                align = TextAlign.End,
                modifier = Modifier.width(46.dp),
            )
        }
    }
}
