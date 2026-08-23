package app.dashlator

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import app.dashlator.speech.rememberRecognitionAvailable
import app.dashlator.speech.rememberSpeaker
import app.dashlator.ui.DashColors
import app.dashlator.ui.components.LanguagePickerSheet
import app.dashlator.ui.components.ExitConfirmSheet
import app.dashlator.ui.components.ListeningSheet
import app.dashlator.ui.components.StatusRow
import app.dashlator.ui.components.TabBar
import app.dashlator.ui.screens.CameraScanScreen
import app.dashlator.ui.screens.ConversationScreen
import app.dashlator.ui.screens.HistoryScreen
import app.dashlator.ui.screens.OnboardingScreen
import app.dashlator.ui.screens.PacksScreen
import app.dashlator.ui.screens.PhrasebookScreen
import app.dashlator.ui.screens.ReaderScreen
import app.dashlator.ui.screens.SettingsScreen
import app.dashlator.ui.screens.TranslateScreen

/**
 * The whole app: status row, the screen, the tab bar, and the overlays that
 * cover all three.
 *
 * The canvas stacks the voice sheet, the language sheet, the camera view and
 * onboarding on top of the phone frame rather than routing to them, and this
 * keeps that: overlays are drawn over the shell, not instead of it.
 */
@Composable
fun DashlatorApp(
    startOnboarding: Boolean,
    onOnboardingComplete: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val store = remember {
        DashlatorStore(if (startOnboarding) Screen.Onboarding else Screen.Translate)
    }
    var onboarded by remember { mutableStateOf(!startOnboarding) }

    val speaker = rememberSpeaker()
    val recognitionAvailable = rememberRecognitionAvailable()

    // Every Speak / Play / Replay in the app goes through here, so this is
    // where a silent failure becomes something a screen can say out loud.
    val speak: (String, String) -> Unit = { text, code ->
        store.reportSpeech(speaker.speak(text, code, store.rate.multiplier), code)
    }

    // System back unwinds one layer at a time: overlays, then pushed screens,
    // then secondary tabs, then home. At home it asks before leaving, because
    // nothing here is persisted and an accidental back throws the session away.
    // Onboarding is the one place back does nothing — there is no app behind it.
    val onboardingUp = store.screen == Screen.Onboarding && !onboarded

    // Every overlay in this app covers the shell completely, but covering it
    // visually is not covering it for a screen reader: without this the tab bar
    // and the screen underneath stay in the traversal order, so a reader lands
    // on "Packs" while the camera is up. The shell keeps its own semantics only
    // while nothing is over it.
    val overlayUp = store.listening ||
        store.pickFor != null ||
        store.confirmingExit ||
        store.screen == Screen.Camera ||
        store.screen == Screen.Reader ||
        store.screen == Screen.Onboarding

    BackHandler(enabled = true) {
        when {
            // Onboarding cannot go "back" to anything, but trapping someone in
            // it is worse than leaving, so it asks the same question.
            onboardingUp -> store.askExit()
            store.confirmingExit -> store.cancelExit()
            store.listening -> store.cancelListening()
            store.pickFor != null -> store.closePicker()
            // Reader mode was opened from somewhere, and back goes there.
            store.screen == Screen.Reader -> store.closeReader()
            store.screen != Screen.Translate -> store.go(Screen.Translate)
            else -> store.askExit()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DashColors.Bg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (overlayUp) Modifier.clearAndSetSemantics {} else Modifier)
                .displayCutoutPadding()
                // Drawing edge to edge means the keyboard does not resize the
                // window for us; this lifts the shell above it so the output
                // plate stays reachable while typing.
                .imePadding(),
        ) {
            StatusRow()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when (store.screen) {
                    Screen.Translate -> Scrollable {
                        TranslateScreen(store = store, speak = speak)
                    }
                    // Manages its own scrolling: the transcript scrolls, the
                    // turn buttons stay pinned.
                    Screen.Conversation -> ConversationScreen(store = store, speak = speak)
                    Screen.Phrasebook -> Scrollable {
                        PhrasebookScreen(store = store, speak = speak)
                    }
                    Screen.Packs -> Scrollable {
                        PacksScreen(speaker = speaker)
                    }
                    Screen.History -> Scrollable {
                        HistoryScreen(store = store)
                    }
                    Screen.Settings -> Scrollable {
                        SettingsScreen(store = store)
                    }
                    // All three are full-bleed overlays, drawn below.
                    Screen.Camera, Screen.Onboarding, Screen.Reader -> Unit
                }
            }

            TabBar(active = store.activeTab, onSelect = store::go)
        }

        if (store.listening) {
            ListeningSheet(store = store, available = recognitionAvailable)
        }

        store.pickFor?.let { which ->
            LanguagePickerSheet(store = store, which = which)
        }

        // All three cover the shell entirely, status row and tab bar included,
        // and handle their own insets so their fields reach the screen edge.
        if (store.screen == Screen.Camera) {
            CameraScanScreen(store = store, speak = speak)
        }

        store.reader?.let { payload ->
            ReaderScreen(store = store, payload = payload, speak = speak)
        }

        if (store.screen == Screen.Onboarding) {
            OnboardingScreen(
                store = store,
                onDone = {
                    onboarded = true
                    onOnboardingComplete()
                    store.go(Screen.Translate)
                },
            )
        }

        // Last, so it covers everything else — including onboarding, which is
        // itself full-bleed and would otherwise hide the question.
        if (store.confirmingExit) {
            ExitConfirmSheet(store = store, onLeave = onExit)
        }
    }
}

/** The scroll container the canvas gives its content area. */
@Composable
private fun Scrollable(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        content()
    }
}
