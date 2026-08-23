package app.dashlator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import app.dashlator.DashlatorStore
import app.dashlator.data.Corpus
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashIcon
import app.dashlator.ui.DashIcons
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.cond
import app.dashlator.ui.screenTitle
import app.dashlator.ui.textDirection

/**
 * Saved and browsable phrases, filtered by category. Work and health lead,
 * because the audience skews to migrant workers in the Gulf.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhrasebookScreen(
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
        DashText(text = "Phrasebook", style = screenTitle(tracking = 0f))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Corpus.categories.forEach { category ->
                val selected = store.category == category
                DashSurface(
                    onClick = { store.setCategory(category) },
                    background = if (selected) DashColors.AccentTint18 else Color.Transparent,
                    hoverBackground = DashColors.SelectTint,
                    pressBackground = DashColors.SelectTintStrong,
                    border = DashColors.Line,
                    padding = PaddingValues(horizontal = 11.dp, vertical = 5.dp),
                ) {
                    DashText(
                        text = category.uppercase(),
                        style = cond(
                            size = 12f,
                            color = if (selected) DashColors.AccentDeep else DashColors.Ink,
                            letterSpacing = .06f.em,
                        ),
                    )
                }
            }
        }

        store.filteredPhraseIndices.forEach { index ->
            PhraseCard(store = store, index = index, speak = speak)
        }
    }
}

@Composable
private fun PhraseCard(store: DashlatorStore, index: Int, speak: (String, String) -> Unit) {
    val phrase = Corpus.phrases[index]
    val saved = store.saved.contains(index)
    val roman = phrase.roman(store.tgt).orEmpty()

    DashSurface(
        modifier = Modifier.fillMaxWidth(),
        border = DashColors.Line,
        padding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                DashText(
                    text = phrase.text(store.src),
                    style = body(
                        size = 14f,
                        color = DashColors.Ink70,
                        direction = textDirection(store.srcLang.rtl),
                    ),
                    modifier = Modifier.weight(1f),
                )
                DashSurface(
                    modifier = Modifier.size(28.dp),
                    onClick = { store.toggleSaved(index) },
                    hoverBackground = DashColors.Hover,
                    pressBackground = DashColors.SelectTint,
                    contentAlignment = Alignment.Center,
                    contentDescription =
                        if (saved) "Remove from phrasebook" else "Save to phrasebook",
                ) {
                    DashIcon(
                        icon = if (saved) DashIcons.StarFilled else DashIcons.Star,
                        size = 15.dp,
                        tint = if (saved) DashColors.Accent else DashColors.Ink35,
                    )
                }
            }

            DashText(
                text = phrase.text(store.tgt),
                style = body(
                    size = 19f,
                    color = DashColors.Ink,
                    lineHeight = 19f * 1.35f,
                    direction = textDirection(store.tgtLang.rtl),
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DashText(
                    text = roman,
                    style = body(11f, DashColors.Ink50, italic = true),
                    modifier = Modifier.weight(1f),
                )
                DashSurface(
                    onClick = { speak(phrase.text(store.tgt), store.tgt) },
                    border = DashColors.Line,
                    hoverBackground = DashColors.SelectTint,
                    pressBackground = DashColors.AccentTint18,
                    padding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                    contentDescription = "Play this phrase",
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        DashIcon(DashIcons.Speaker1, 13.dp, DashColors.AccentDeep)
                        DashText(text = "Play", style = body(11f, DashColors.AccentDeep))
                    }
                }
            }
        }
    }
}
