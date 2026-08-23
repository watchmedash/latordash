package app.dashlator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dashlator.DashlatorStore
import app.dashlator.PickFor
import app.dashlator.data.Corpus
import app.dashlator.data.Language
import app.dashlator.ui.DashColors
import app.dashlator.ui.DashSurface
import app.dashlator.ui.DashText
import app.dashlator.ui.body
import app.dashlator.ui.components.PrimaryButton
import app.dashlator.ui.kicker
import app.dashlator.ui.screenTitle
import app.dashlator.ui.textDirection

/**
 * First run: no account, no network, nothing to download. The only decision is
 * which two of the five bundled packs to point the pair bar at.
 */
@Composable
fun OnboardingScreen(
    store: DashlatorStore,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DashColors.Bg)
            .displayCutoutPadding()
            .navigationBarsPadding()
            .padding(start = 22.dp, end = 22.dp, top = 34.dp, bottom = 26.dp),
    ) {
        // The canvas pushes the call to action to the bottom edge with
        // `margin-top:auto`; the weight does that here, and lets the choices
        // above scroll instead of clipping on a short screen.
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            DashText(
                text = "First run · no account, no network".uppercase(),
                style = kicker(size = 10f, color = DashColors.Accent, tracking = .16f),
            )
            DashText(
                text = "Dashlator",
                style = screenTitle(44f, tracking = -.02f),
                modifier = Modifier.padding(top = 8.dp, bottom = 6.dp),
            )
            DashText(
                text = "Five languages, ${Corpus.BUNDLE_SIZE}, already installed. " +
                    "Pick the two you need most — you can change them any time.",
                style = body(14f, DashColors.Ink65, lineHeight = 14f * 1.5f),
                modifier = Modifier.padding(bottom = 20.dp),
            )

            LanguageGrid(
                label = "I speak",
                selected = store.src,
                onPick = { store.pickLanguage(PickFor.Src, it) },
            )

            Spacer(modifier = Modifier.height(18.dp))

            LanguageGrid(
                label = "They speak",
                selected = store.tgt,
                onPick = { store.pickLanguage(PickFor.Tgt, it) },
            )
        }

        Column(modifier = Modifier.padding(top = 20.dp)) {
            PrimaryButton(
                label = "Start translating",
                onClick = onDone,
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp,
                fontSize = 16f,
                tracking = .04f,
            )
            DashText(
                // True of the build, not just of the product: this APK declares
                // no permissions at all, and the microphone and camera entries
                // are commented out until the real sensors arrive.
                text = "Dashlator requests no permissions and has no network access.",
                style = body(11f, DashColors.Ink50),
                align = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 9.dp),
            )
        }
    }
}

/** The five packs in two columns, the way the canvas lays them out. */
@Composable
private fun LanguageGrid(label: String, selected: String, onPick: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        DashText(
            text = label.uppercase(),
            style = kicker(size = 10f, color = DashColors.Ink50),
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Corpus.languages.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    pair.forEach { language ->
                        LanguageCell(
                            modifier = Modifier.weight(1f),
                            language = language,
                            selected = language.code == selected,
                            onPick = { onPick(language.code) },
                        )
                    }
                    // Keeps the fifth cell one column wide instead of stretching it.
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LanguageCell(
    modifier: Modifier,
    language: Language,
    selected: Boolean,
    onPick: () -> Unit,
) {
    DashSurface(
        modifier = modifier,
        onClick = onPick,
        background = if (selected) DashColors.SelectTint else Color.Transparent,
        hoverBackground = DashColors.AccentTint14,
        pressBackground = DashColors.AccentTint18,
        border = if (selected) DashColors.Accent else DashColors.Line,
        padding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
        contentAlignment = Alignment.CenterStart,
        contentDescription = language.name,
    ) {
        Column {
            DashText(
                text = language.native,
                style = body(
                    size = 17f,
                    color = DashColors.Ink,
                    direction = textDirection(language.rtl),
                ),
            )
            DashText(text = language.name, style = body(11f, DashColors.Ink55))
        }
    }
}
