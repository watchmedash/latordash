package app.dashlator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.dashlator.SpeechNotice
import app.dashlator.data.Corpus
import app.dashlator.speech.SpeakOutcome
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.kicker

/**
 * The palette one notice draws itself in — paper by default, reversed out for
 * the camera's deep field.
 */
data class NoticeTone(
    val fill: Color,
    val border: Color,
    val headline: Color,
    val copy: Color,
    val action: Color,
) {
    companion object {
        val Paper = NoticeTone(
            fill = DashColors.LockTint,
            border = DashColors.LineAccent,
            headline = DashColors.AccentDeep,
            copy = DashColors.Ink65,
            action = DashColors.AccentDeep,
        )

        val Dark = NoticeTone(
            fill = DashColors.ScanBoxFill,
            border = DashColors.PaperOnDark30,
            headline = DashColors.Bg,
            copy = DashColors.PaperOnDark50,
            action = DashColors.Bg,
        )
    }
}

/**
 * A stated fact, framed: an uppercase headline over a sentence of plain copy,
 * with at most one thing to do about it.
 *
 * This is the shape the Settings screen's offline lock already uses — a
 * hairline box rather than a banner or a toast, because the system has no
 * elevated surfaces and nothing here is transient enough to slide away on its
 * own. Every empty and error state in the app is one of these.
 */
@Composable
fun NoticeStrip(
    headline: String,
    copy: String,
    modifier: Modifier = Modifier,
    tone: NoticeTone = NoticeTone.Paper,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    DashSurface(
        modifier = modifier.fillMaxWidth(),
        background = tone.fill,
        border = tone.border,
        padding = PaddingValues(horizontal = 11.dp, vertical = 9.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DashText(
                    text = headline.uppercase(),
                    style = kicker(size = 10f, color = tone.headline, tracking = .12f),
                )
                if (onDismiss != null) {
                    GhostIconButton(
                        icon = DashIcons.Close,
                        onClick = onDismiss,
                        contentDescription = "Dismiss: $headline",
                        size = 22.dp,
                        iconSize = 11.dp,
                        tint = tone.headline,
                        border = null,
                    )
                }
            }

            DashText(text = copy, style = body(12f, tone.copy, lineHeight = 12f * 1.5f))

            if (actionLabel != null && onAction != null) {
                DashSurface(
                    onClick = onAction,
                    hoverBackground = DashColors.AccentTint14,
                    pressBackground = DashColors.AccentTint18,
                    border = tone.border,
                    padding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    DashText(text = actionLabel, style = body(12f, tone.action))
                }
            }
        }
    }
}

/**
 * The "no voice" family, in the language it actually failed in.
 *
 * A missing voice is not an error the user caused and not one they can fix
 * from inside an app with no network permission, so every line here ends
 * somewhere they can still go: the written translation, the romanization, or
 * the Packs screen that lists what this device can say.
 */
@Composable
fun SpeechNoticeStrip(
    notice: SpeechNotice,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    tone: NoticeTone = NoticeTone.Paper,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val language = Corpus.language(notice.languageCode).name

    val headline: String
    val copy: String
    when (notice.outcome) {
        SpeakOutcome.NothingToSay -> {
            headline = "Nothing to read aloud"
            copy = "There is no translation on the plate yet. Pick a phrase, or type one " +
                "this build carries."
        }
        SpeakOutcome.NoEngine -> {
            headline = "No speech engine"
            copy = "This device has no working text-to-speech engine, so nothing can be " +
                "read aloud. The written translation is unaffected — hold the phone up instead."
        }
        SpeakOutcome.VoiceNeedsData -> {
            headline = "$language voice needs data"
            copy = "The speech engine lists a $language voice but has not installed its " +
                "data. Dashlator declares no network permission and cannot fetch it; install " +
                "it from the system's speech settings, or read the romanization instead."
        }
        SpeakOutcome.NoVoice -> {
            headline = "No $language voice"
            copy = "This device's speech engine cannot say $language. Language packs lists " +
                "what it can say; until one is installed, hold the phone up or show the " +
                "romanization."
        }
        // Success never reaches the strip — the store clears the notice instead.
        SpeakOutcome.Spoke -> return
    }

    NoticeStrip(
        headline = headline,
        copy = copy,
        modifier = modifier,
        tone = tone,
        actionLabel = actionLabel,
        onAction = onAction,
        onDismiss = onDismiss,
    )
}

/**
 * The pivot warning the canvas asks for: this pair has no direct route, so the
 * meaning goes through English and can lose a turn of nuance on the way.
 *
 * Stated once, above the output, and never dismissible — it is a property of
 * the pair, not an event, and it stops being true the moment either side is
 * English.
 */
@Composable
fun PivotNotice(
    route: String,
    modifier: Modifier = Modifier,
    tone: NoticeTone = NoticeTone.Paper,
) {
    NoticeStrip(
        headline = "Goes through English",
        copy = "$route. There is no direct pack for this pair, so it is translated twice " +
            "and small errors carry. For anything that matters — money, hours, medicine — " +
            "put English on one side.",
        modifier = modifier,
        tone = tone,
    )
}
