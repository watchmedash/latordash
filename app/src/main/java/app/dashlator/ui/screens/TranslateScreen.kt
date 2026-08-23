package app.dashlator.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import app.dashlator.DashlatorStore
import app.dashlator.PickFor
import app.dashlator.Screen
import app.dashlator.data.Corpus
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcon
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.cond
import app.dashlator.ui.components.GhostIconButton
import app.dashlator.ui.components.OutlineButton
import app.dashlator.ui.components.PivotNotice
import app.dashlator.ui.components.PrimaryButton
import app.dashlator.ui.components.SpeechNoticeStrip
import app.dashlator.ui.editorDirection
import app.dashlator.ui.kicker
import app.dashlator.ui.screenTitle
import app.dashlator.ui.textDirection

/**
 * The screen that does the work: pair bar, input plate, output plate and the
 * quick phrases, stacked in one column so the phone can be held out one-handed
 * and the other person reads the bottom half.
 */
@Composable
fun TranslateScreen(
    store: DashlatorStore,
    speak: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            DashText(text = "Translate", style = screenTitle())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GhostIconButton(
                    icon = DashIcons.Clock,
                    onClick = { store.go(Screen.History) },
                    contentDescription = "History",
                )
                GhostIconButton(
                    icon = DashIcons.Sliders,
                    onClick = { store.go(Screen.Settings) },
                    contentDescription = "Settings",
                )
            }
        }

        PairBar(store)
        InputPlate(store, speak)
        OutputPlate(store, speak)
        QuickPhrases(store)
    }
}

/** "I speak" / swap / "They read" — one framed row, three targets. */
@Composable
private fun PairBar(store: DashlatorStore) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .border(1.dp, DashColors.Line),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PairHalf(
            modifier = Modifier.weight(1f),
            label = PickFor.Src.title,
            language = store.srcLang.name,
            align = TextAlign.Start,
            onClick = { store.openPicker(PickFor.Src) },
        )
        DashSurface(
            modifier = Modifier
                .width(46.dp)
                .fillMaxHeight()
                .sideRules(DashColors.Line),
            onClick = { store.swapLanguages() },
            hoverBackground = DashColors.SelectTint,
            pressBackground = DashColors.AccentTint18,
            contentAlignment = Alignment.Center,
            contentDescription = "Swap languages",
        ) {
            DashIcon(DashIcons.Swap, 18.dp, DashColors.Accent)
        }
        PairHalf(
            modifier = Modifier.weight(1f),
            label = PickFor.Tgt.title,
            language = store.tgtLang.name,
            align = TextAlign.End,
            onClick = { store.openPicker(PickFor.Tgt) },
        )
    }
}

@Composable
private fun PairHalf(
    modifier: Modifier,
    label: String,
    language: String,
    align: TextAlign,
    onClick: () -> Unit,
) {
    DashSurface(
        modifier = modifier,
        onClick = onClick,
        hoverBackground = DashColors.HoverPair,
        pressBackground = DashColors.Hover,
        padding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
        contentDescription = "$label: $language",
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            DashText(
                text = label.uppercase(),
                style = kicker(size = 9.5f, color = DashColors.Ink50),
                align = align,
                modifier = Modifier.fillMaxWidth(),
            )
            DashText(
                text = language,
                style = cond(19f, DashColors.Ink),
                align = align,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** What you say: the editable plate, the mic, read-back and the scan shortcut. */
@Composable
private fun InputPlate(store: DashlatorStore, speak: (String, String) -> Unit) {
    DashSurface(
        modifier = Modifier.fillMaxWidth(),
        border = DashColors.Line,
        marks = DashColors.Mark,
        padding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DashText(
                    text = store.srcLang.name.uppercase(),
                    style = kicker(size = 10f, color = DashColors.Ink50),
                )
                DashSurface(
                    onClick = { store.clearInput() },
                    hoverBackground = DashColors.AccentTint14,
                    pressBackground = DashColors.AccentTint18,
                    padding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    contentDescription = "Clear input",
                ) {
                    DashText(text = "Clear", style = body(11f, DashColors.AccentDeep))
                }
            }

            BasicTextField(
                value = store.inputText,
                onValueChange = store::onType,
                modifier = Modifier.fillMaxWidth(),
                // Typing is the one place direction is resolved from content
                // rather than declared: an Arabic field still opens at the
                // right edge, but a Latin run typed into it — a site name, a
                // number — keeps its own punctuation on its own end.
                textStyle = body(
                    size = 21f,
                    color = DashColors.Ink,
                    lineHeight = 21f * 1.35f,
                    direction = editorDirection(store.srcLang.rtl),
                ).copy(textAlign = TextAlign.Start),
                minLines = 2,
                cursorBrush = SolidColor(DashColors.Accent),
                decorationBox = { inner ->
                    // Placeholder and field share one box so they overlay
                    // rather than stacking.
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (store.inputText.isEmpty()) {
                            // The placeholder sits on the reading edge too, so
                            // an Arabic field does not start with grey text on
                            // the wrong side of the plate.
                            DashText(
                                text = "Type, speak or scan",
                                style = body(
                                    size = 21f,
                                    color = DashColors.Ink35,
                                    lineHeight = 21f * 1.35f,
                                    direction = editorDirection(store.srcLang.rtl),
                                ),
                                align = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        inner()
                    }
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PrimaryButton(
                    label = "Speak to translate",
                    onClick = { store.startListening() },
                    modifier = Modifier.weight(1f),
                    icon = DashIcons.Mic,
                )
                GhostIconButton(
                    icon = DashIcons.Speaker1,
                    onClick = { speak(store.inputText, store.src) },
                    contentDescription = "Read input aloud",
                    size = 40.dp,
                    iconSize = 17.dp,
                )
                GhostIconButton(
                    icon = DashIcons.Camera,
                    onClick = { store.go(Screen.Camera) },
                    contentDescription = "Scan text",
                    size = 40.dp,
                    iconSize = 17.dp,
                )
            }
        }
    }
}

/** What they read: the accent-tinted plate, romanization, and the save star. */
@Composable
private fun OutputPlate(store: DashlatorStore, speak: (String, String) -> Unit) {
    // The Settings switch the canvas declares but never wires: "Large output
    // text — for holding the phone out to someone". Given an unambiguous
    // intent, wiring it beats shipping a dead control.
    val outputSize = if (store.toggles.large) 34f else 26f

    DashSurface(
        modifier = Modifier.fillMaxWidth(),
        background = DashColors.PlateTint,
        border = DashColors.Line,
        marks = DashColors.MarkAccent,
        padding = PaddingValues(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DashText(
                    text = "${store.tgtLang.name} · on-device".uppercase(),
                    style = kicker(size = 10f, color = DashColors.AccentDeep),
                )
                DashText(
                    text = store.latency,
                    style = body(10f, DashColors.Ink50).copy(fontFeatureSettings = "tnum"),
                )
            }

            if (store.pivots) {
                PivotNotice(route = store.pivotRoute)
            }

            DashText(
                text = store.outputText,
                style = body(
                    size = outputSize,
                    color = DashColors.Ink,
                    lineHeight = outputSize * 1.4f,
                    direction = textDirection(store.tgtLang.rtl),
                ),
                align = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 36.dp),
            )

            if (store.showRoman) {
                // Latin whatever the line above it is: pinned left-to-right so
                // it does not swing to the right edge under an Arabic output.
                DashText(
                    text = store.outputRoman.orEmpty(),
                    style = body(
                        size = 13f,
                        color = DashColors.Ink60,
                        italic = true,
                        direction = TextDirection.Ltr,
                    ),
                    align = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            store.speechNotice?.let { notice ->
                SpeechNoticeStrip(
                    notice = notice,
                    onDismiss = store::dismissSpeechNotice,
                    // Every reason speech failed still leaves the written
                    // translation, so the way out is to hold it up.
                    actionLabel = if (store.outputText.isNotEmpty()) "Hold it up" else null,
                    onAction = if (store.outputText.isNotEmpty()) {
                        { store.openReader(
                            text = store.outputText,
                            roman = store.outputRoman.takeIf { store.showRoman },
                            languageCode = store.tgt,
                            sourceLabel = "Translation",
                        ) }
                    } else {
                        null
                    },
                )
            }

            if (!store.matched) {
                DashText(
                    text = "Nothing in the phrasebook matches that. Dashlator carries " +
                        "${Corpus.phrases.size} phrases in all five languages — tap one below, or " +
                        "search the phrasebook.",
                    style = body(12f, DashColors.Ink55, lineHeight = 12f * 1.5f),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .topRule(DashColors.LineAccent)
                    .padding(top = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlineButton(
                    label = "Play aloud",
                    onClick = { speak(store.outputText, store.tgt) },
                    modifier = Modifier.weight(1f),
                    icon = DashIcons.Speaker2,
                )
                DashSurface(
                    modifier = Modifier.height(38.dp),
                    onClick = { store.toggleRoman() },
                    background = if (store.romanOn) DashColors.AccentTint18 else Color.Transparent,
                    hoverBackground = DashColors.AccentTint14,
                    pressBackground = DashColors.SelectTintStrong,
                    border = DashColors.Line,
                    padding = PaddingValues(horizontal = 11.dp),
                    contentAlignment = Alignment.Center,
                    contentDescription =
                        if (store.romanOn) "Hide romanization" else "Show romanization",
                ) {
                    DashText(
                        text = "Aa",
                        style = cond(
                            size = 13f,
                            color = if (store.romanOn) DashColors.AccentDeep else DashColors.Ink55,
                            letterSpacing = .04f.em,
                        ),
                    )
                }
                // The other half of "Play aloud": when it cannot be heard, or
                // when the room is too loud for it, it gets held up instead.
                GhostIconButton(
                    icon = DashIcons.Expand,
                    onClick = {
                        store.openReader(
                            text = store.outputText,
                            roman = store.outputRoman.takeIf { store.showRoman },
                            languageCode = store.tgt,
                            sourceLabel = "Translation",
                        )
                    },
                    contentDescription = "Hold up at reading size",
                    size = 38.dp,
                    tint = DashColors.Ink50,
                )
                GhostIconButton(
                    icon = if (store.isCurrentSaved) DashIcons.StarFilled else DashIcons.Star,
                    onClick = { store.toggleSaved(store.phraseIndex) },
                    contentDescription =
                        if (store.isCurrentSaved) "Remove from phrasebook" else "Save to phrasebook",
                    size = 38.dp,
                    tint = if (store.isCurrentSaved) DashColors.Accent else DashColors.Ink50,
                )
            }
        }
    }
}

/**
 * The short list, in the language you speak.
 *
 * The canvas showed the whole corpus here because the whole corpus was seven
 * phrases. It is forty now, so this is the handful worth one tap — a starred
 * phrase joins them, since starring one is exactly the statement that it should
 * be near to hand. The rest live in the phrasebook, and the row says so rather
 * than leaving the shorter list looking like the whole of it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickPhrases(store: DashlatorStore) {
    val shown = remember(store.saved) {
        (store.saved + Corpus.quickPhraseIndices).distinct().take(QUICK_PHRASE_LIMIT)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            DashText(
                text = "Quick phrases".uppercase(),
                style = kicker(size = 10f, color = DashColors.Ink50),
            )
            DashSurface(
                onClick = { store.go(Screen.Phrasebook) },
                hoverBackground = DashColors.AccentTint14,
                pressBackground = DashColors.AccentTint18,
                padding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                contentDescription = "Open the phrasebook",
            ) {
                DashText(
                    text = "All ${Corpus.phrases.size} in Phrasebook",
                    style = body(11f, DashColors.AccentDeep),
                )
            }
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            shown.forEach { index ->
                val phrase = Corpus.phrases[index]
                val selected = index == store.phraseIndex && store.typed == null
                DashSurface(
                    onClick = { store.choosePhrase(index) },
                    background = if (selected) DashColors.SelectTintStrong else Color.Transparent,
                    hoverBackground = DashColors.SelectTint,
                    pressBackground = DashColors.AccentTint18,
                    border = DashColors.Line,
                    padding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    DashText(
                        text = phrase.text(store.src),
                        style = body(
                            size = 12f,
                            color = if (selected) DashColors.AccentDeep else DashColors.Ink,
                            direction = textDirection(store.srcLang.rtl),
                        ),
                    )
                }
            }
        }
    }
}

/** Eight chips is two or three rows on a phone — past that it is a list, not a shortcut. */
private const val QUICK_PHRASE_LIMIT = 8

/* ------------------------------------------------------------- local rules */

/** Left and right hairlines only — the swap cell's dividers. */
private fun Modifier.sideRules(color: Color): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    drawRect(color, Offset(0f, 0f), Size(stroke, size.height))
    drawRect(color, Offset(size.width - stroke, 0f), Size(stroke, size.height))
}

/** A hairline along the top edge — the divider above the plate's actions. */
private fun Modifier.topRule(color: Color): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    drawRect(color, Offset(0f, 0f), Size(size.width, stroke))
}
