package app.dashlator.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dashlator.DashlatorStore
import app.dashlator.PickFor
import app.dashlator.data.Corpus
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcon
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.buttonLabel
import app.dashlator.ui.cond
import app.dashlator.ui.kicker
import app.dashlator.ui.textDirection

/** The scrim and the sheet that rises from the bottom edge, shared by both sheets. */
@Composable
private fun BottomSheet(
    modifier: Modifier = Modifier,
    padding: PaddingValues,
    content: @Composable () -> Unit,
) {
    val blocker = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DashColors.Scrim)
            // Swallows taps so nothing behind the scrim can be reached.
            .clickable(interactionSource = blocker, indication = null, onClick = {}),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DashColors.Bg)
                .topRule(DashColors.Line)
                .navigationBarsPadding()
                .padding(padding),
        ) {
            content()
        }
    }
}

/**
 * The voice sheet.
 *
 * PROTOTYPE. The meter animates and the heard text is the selected phrase —
 * no `SpeechRecognizer` is started and no microphone permission is declared.
 * "Translate this" accepts what is shown; "Cancel" drops it.
 *
 * [available] is real, though: a device with no on-device recogniser gets the
 * empty state instead of a meter that would be lying twice over.
 */
@Composable
fun ListeningSheet(
    store: DashlatorStore,
    available: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!available) {
        NoRecognizerSheet(store = store, modifier = modifier)
        return
    }

    BottomSheet(
        modifier = modifier,
        padding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 26.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DashText(
                text = "Listening · ${store.srcLang.name} · on-device".uppercase(),
                style = kicker(size = 10f, color = DashColors.AccentDeep, tracking = .14f),
            )

            LevelMeter()

            DashText(
                text = store.currentPhrase.text(store.src),
                style = body(
                    size = 20f,
                    color = DashColors.Ink,
                    lineHeight = 20f * 1.35f,
                    direction = textDirection(store.srcLang.rtl),
                ),
                align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DashSurface(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    onClick = { store.cancelListening() },
                    border = DashColors.Line,
                    hoverBackground = DashColors.Hover,
                    pressBackground = DashColors.SelectTint,
                    contentAlignment = Alignment.Center,
                ) {
                    DashText(text = "Cancel", style = buttonLabel(14f, DashColors.Ink))
                }
                PrimaryButton(
                    label = "Translate this",
                    onClick = { store.acceptListening() },
                    modifier = Modifier.weight(2f),
                    height = 42.dp,
                    tracking = null,
                )
            }
        }
    }
}

/**
 * "Leave Dashlator?"
 *
 * Back on the home screen used to leave the app outright. Nothing here is
 * persisted — history, the conversation and every starred phrase are in memory
 * — so a mis-swipe at the bottom of the screen threw all of it away silently.
 * The sheet says what is lost rather than just asking twice.
 */
@Composable
fun ExitConfirmSheet(
    store: DashlatorStore,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BottomSheet(
        modifier = modifier,
        padding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DashText(
                text = "Leave Dashlator?".uppercase(),
                style = kicker(size = 10f, color = DashColors.AccentDeep, tracking = .14f),
            )

            DashText(
                text = "This session is not saved anywhere — your history, the conversation " +
                    "and any starred phrases are cleared when the app closes. The language " +
                    "packs stay installed.",
                style = body(13f, DashColors.Ink65, lineHeight = 13f * 1.55f),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DashSurface(
                    modifier = Modifier
                        .weight(2f)
                        .height(42.dp),
                    onClick = { store.cancelExit() },
                    border = DashColors.Line,
                    hoverBackground = DashColors.Hover,
                    pressBackground = DashColors.SelectTint,
                    contentAlignment = Alignment.Center,
                ) {
                    DashText(text = "Stay", style = buttonLabel(14f, DashColors.Ink))
                }
                PrimaryButton(
                    label = "Leave",
                    onClick = onLeave,
                    modifier = Modifier.weight(1f),
                    height = 42.dp,
                    tracking = null,
                )
            }
        }
    }
}

/**
 * What the voice sheet is when the device cannot listen.
 *
 * Same sheet, same place, no meter: a struck-through microphone, the reason,
 * and the two ways in that do not need one. Dashlator has no network
 * permission, so a cloud recogniser is not a fallback it could reach even if
 * one were installed — which is why the check asks specifically for the
 * on-device one.
 */
@Composable
private fun NoRecognizerSheet(store: DashlatorStore, modifier: Modifier = Modifier) {
    BottomSheet(
        modifier = modifier,
        padding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 26.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DashText(
                text = "Cannot listen on this device".uppercase(),
                style = kicker(size = 10f, color = DashColors.AccentDeep, tracking = .14f),
            )

            DashSurface(
                modifier = Modifier.size(56.dp),
                border = DashColors.Line,
                contentAlignment = Alignment.Center,
            ) {
                DashIcon(DashIcons.MicOff, 26.dp, DashColors.Ink45)
            }

            DashText(
                text = "This device has no on-device speech recogniser, so nothing can be " +
                    "heard. Dashlator declares no network permission, so there is no cloud " +
                    "recogniser to fall back to — type the phrase, or pick one from the " +
                    "quick phrases and the phrasebook.",
                style = body(13f, DashColors.Ink65, lineHeight = 13f * 1.55f),
                align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            DashSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                onClick = { store.cancelListening() },
                border = DashColors.Line,
                hoverBackground = DashColors.Hover,
                pressBackground = DashColors.SelectTint,
                contentAlignment = Alignment.Center,
            ) {
                DashText(text = "Close", style = buttonLabel(14f, DashColors.Ink))
            }
        }
    }
}

/** Seven bars breathing on a staggered one-second cycle. */
@Composable
private fun LevelMeter() {
    val transition = rememberInfiniteTransition(label = "level")
    val easeInOut = remember { CubicBezierEasing(.42f, 0f, .58f, 1f) }

    Row(
        modifier = Modifier.height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        repeat(7) { index ->
            val scale by transition.animateFloat(
                initialValue = .25f,
                targetValue = .25f,
                animationSpec = infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = 1000
                        .25f at 0 using easeInOut
                        1f at 500 using easeInOut
                        .25f at 1000
                    },
                    initialStartOffset = StartOffset(index * 120),
                ),
                label = "bar$index",
            )
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(44.dp)
                    .graphicsLayer { scaleY = scale }
                    .background(DashColors.Accent),
            )
        }
    }
}

/** Choosing a language for one half of the pair bar. */
@Composable
fun LanguagePickerSheet(
    store: DashlatorStore,
    which: PickFor,
    modifier: Modifier = Modifier,
) {
    val selected = if (which == PickFor.Src) store.src else store.tgt

    BottomSheet(
        modifier = modifier,
        padding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 22.dp),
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
                DashText(text = which.title, style = cond(19f, DashColors.Ink))
                GhostIconButton(
                    icon = DashIcons.Close,
                    onClick = { store.closePicker() },
                    contentDescription = "Close language picker",
                    size = 30.dp,
                    iconSize = 14.dp,
                )
            }

            Corpus.languages.forEach { language ->
                val isSelected = language.code == selected
                DashSurface(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { store.pickLanguage(which, language.code) },
                    background = if (isSelected) DashColors.SelectTint else Color.Transparent,
                    hoverBackground = DashColors.AccentTint14,
                    pressBackground = DashColors.AccentTint18,
                    border = if (isSelected) DashColors.Accent else DashColors.Line,
                    padding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    contentDescription = "${which.title}: ${language.name}",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DashText(
                            text = language.native,
                            style = body(
                                size = 19f,
                                color = DashColors.Ink,
                                direction = textDirection(language.rtl),
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        DashText(
                            text = "${language.name} · ${language.size}",
                            style = body(12f, DashColors.Ink55),
                        )
                        DashText(
                            text = if (isSelected) "✓" else "",
                            style = body(12f, DashColors.AccentDeep),
                            modifier = Modifier.width(16.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.topRule(color: Color): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    drawRect(color, Offset(0f, 0f), Size(size.width, stroke))
}
