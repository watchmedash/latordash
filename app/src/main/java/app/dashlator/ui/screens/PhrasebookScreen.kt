package app.dashlator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import app.dashlator.ui.components.GhostIconButton
import app.dashlator.ui.components.NoticeStrip
import app.dashlator.ui.cond
import app.dashlator.ui.editorDirection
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            DashText(text = "Phrasebook", style = screenTitle(tracking = 0f))
            DashText(
                text = "${store.filteredPhraseIndices.size} of ${Corpus.phrases.size}",
                style = body(11f, DashColors.Ink50).copy(fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }

        SearchField(store)

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Corpus.categories.forEach { category ->
                val selected = store.category == category
                DashSurface(
                    onClick = { store.selectCategory(category) },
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

        if (store.phrasebookEmpty) {
            // "Nothing in All matches" reads like a bug, so the unfiltered case
            // names the phrasebook and a filtered one names the filter.
            val where = if (store.category == Corpus.categories.first()) {
                "the phrasebook"
            } else {
                store.category
            }
            NoticeStrip(
                headline = "No phrase matches",
                copy = "Nothing in $where matches \"${store.query}\". Search runs over every " +
                    "language at once, romanization included, so a shorter word usually " +
                    "finds more.",
                actionLabel = "Clear the search",
                onAction = store::clearSearch,
            )
        }

        store.filteredPhraseIndices.forEach { index ->
            PhraseCard(store = store, index = index, speak = speak)
        }
    }
}

/**
 * The search box.
 *
 * Not in the canvas, because seven phrases needed no searching. Forty do, and
 * the box is the input plate's field at a smaller size rather than a new kind
 * of object: one hairline frame, one rule, no rounded pill.
 */
@Composable
private fun SearchField(store: DashlatorStore) {
    DashSurface(
        modifier = Modifier.fillMaxWidth(),
        border = DashColors.Line,
        padding = PaddingValues(start = 11.dp, end = 6.dp, top = 3.dp, bottom = 3.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicTextField(
                value = store.query,
                onValueChange = store::onSearch,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 9.dp),
                textStyle = body(
                    size = 14f,
                    color = DashColors.Ink,
                    direction = editorDirection(store.srcLang.rtl),
                ),
                singleLine = true,
                cursorBrush = SolidColor(DashColors.Accent),
                decorationBox = { inner ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (store.query.isEmpty()) {
                            DashText(
                                text = "Search every language",
                                style = body(14f, DashColors.Ink35),
                            )
                        }
                        inner()
                    }
                },
            )
            if (store.query.isNotEmpty()) {
                GhostIconButton(
                    icon = DashIcons.Close,
                    onClick = store::clearSearch,
                    contentDescription = "Clear the search",
                    size = 28.dp,
                    iconSize = 13.dp,
                    tint = DashColors.Ink50,
                    border = null,
                )
            }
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
