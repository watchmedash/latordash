package app.dashlator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.dashlator.DashlatorStore
import app.dashlator.data.Corpus
import app.dashlator.data.Turn
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcon
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.components.PivotNotice
import app.dashlator.ui.components.SpeechNoticeStrip
import app.dashlator.ui.buttonLabel
import app.dashlator.ui.kicker
import app.dashlator.ui.screenTitle
import app.dashlator.ui.textDirection

/**
 * Two-sided conversation: each turn carries the original above the translation,
 * so both people see the line they need without the phone changing hands.
 *
 * The two mic buttons play the scripted queue rather than opening a recogniser
 * — this build declares no microphone permission.
 */
@Composable
fun ConversationScreen(
    store: DashlatorStore,
    speak: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(store.conversation.size) {
        if (store.conversation.isNotEmpty()) {
            listState.animateScrollToItem(store.conversation.lastIndex)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
        ) {
            DashText(text = "Conversation", style = screenTitle(tracking = 0f))
            DashText(
                text = "${store.conversationPair} · both sides on-device",
                style = body(12f, DashColors.Ink55),
            )
        }

        // A conversation is where a pivot does the most damage — each turn is
        // translated twice and answered against the result — so the warning
        // sits above the transcript rather than inside a single turn.
        if (store.pivots) {
            PivotNotice(
                route = store.pivotRoute,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(store.conversation.size) { index ->
                TurnBubble(turn = store.conversation[index], speak = speak)
            }
        }

        // Above the turn buttons: a turn that could not be read out is worth
        // knowing about before the phone is turned around, not after.
        store.speechNotice?.let { notice ->
            SpeechNoticeStrip(
                notice = notice,
                onDismiss = store::dismissSpeechNotice,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .topRule(DashColors.Line)
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TurnButton(
                label = store.srcLang.name,
                primary = true,
                onClick = {
                    val turn = store.nextTurn(mine = true)
                    speak(turn.translation, turn.translationLang)
                },
            )
            TurnButton(
                label = store.tgtLang.name,
                primary = false,
                onClick = {
                    val turn = store.nextTurn(mine = false)
                    speak(turn.translation, turn.translationLang)
                },
            )
        }
    }
}

@Composable
private fun TurnBubble(turn: Turn, speak: (String, String) -> Unit) {
    val language = Corpus.language(turn.lang)
    val who = if (turn.mine) "${language.name} · you" else language.name

    // The canvas caps a bubble at 80% of the column and lets it shrink to its
    // content, so the cap is read off the real constraints rather than forced.
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val bubbleMax = maxWidth * .8f
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = if (turn.mine) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            DashSurface(
                modifier = Modifier.widthIn(max = bubbleMax),
                background = if (turn.mine) DashColors.TurnTint else Color.Transparent,
                border = if (turn.mine) DashColors.ChipBorder else DashColors.Line,
                padding = PaddingValues(horizontal = 11.dp, vertical = 9.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    DashText(
                        text = who.uppercase(),
                        style = kicker(size = 9.5f, color = DashColors.Ink50),
                    )
                    DashText(
                        text = turn.text,
                        style = body(
                            size = 17f,
                            color = DashColors.Ink,
                            lineHeight = 17f * 1.35f,
                            direction = textDirection(language.rtl),
                        ),
                    )
                    DashText(
                        text = turn.translation,
                        style = body(
                            size = 14f,
                            color = DashColors.AccentDeep,
                            lineHeight = 14f * 1.35f,
                            direction = textDirection(Corpus.language(turn.translationLang).rtl),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .topRule(DashColors.LineSoft)
                            .padding(top = 5.dp),
                    )
                    DashSurface(
                        onClick = { speak(turn.text, turn.lang) },
                        hoverBackground = DashColors.AccentTint14,
                        pressBackground = DashColors.AccentTint18,
                        padding = PaddingValues(vertical = 2.dp),
                        contentDescription = "Replay this turn",
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            DashIcon(DashIcons.Speaker1, 13.dp, DashColors.AccentDeep)
                            DashText(text = "Replay", style = body(11f, DashColors.AccentDeep))
                        }
                    }
                }
            }
        }
    }
}

/** One of the two "who is speaking now" buttons. */
@Composable
private fun RowScope.TurnButton(label: String, primary: Boolean, onClick: () -> Unit) {
    val foreground = if (primary) DashColors.OnAccent else DashColors.Ink
    DashSurface(
        modifier = Modifier.weight(1f),
        onClick = onClick,
        background = if (primary) DashColors.Accent else Color.Transparent,
        hoverBackground = if (primary) DashColors.AccentHover else DashColors.Hover,
        pressBackground = if (primary) DashColors.AccentDeep else DashColors.SelectTint,
        border = if (primary) DashColors.Accent else DashColors.Line,
        padding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
        contentDescription = "Speak $label",
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            DashIcon(icon = DashIcons.MicShort, size = 19.dp, tint = foreground)
            DashText(text = label, style = buttonLabel(14f, foreground))
        }
    }
}

private fun Modifier.topRule(color: Color): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    drawRect(color, Offset(0f, 0f), Size(size.width, stroke))
}
