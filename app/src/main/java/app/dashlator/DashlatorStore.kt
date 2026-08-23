package app.dashlator

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.dashlator.data.Corpus
import app.dashlator.data.HistoryEntry
import app.dashlator.data.Language
import app.dashlator.data.Phrase
import app.dashlator.data.Turn
import app.dashlator.speech.SpeakOutcome

/**
 * The nine destinations. Voice and language picking are overlays, not screens.
 *
 * Camera, Onboarding and Reader render nothing in the content slot and paint
 * full-bleed over the shell instead.
 */
enum class Screen {
    Onboarding, Translate, Conversation, Camera, Reader, Phrasebook, Packs, History, Settings
}

/** Which half of the pair bar the language sheet was opened for. */
enum class PickFor(val title: String) { Src("I speak"), Tgt("They read") }

/** The Settings segmented control, and what each step does to the engine. */
enum class SpeechRate(val label: String, val multiplier: Float) {
    Slow("Slow", .7f),
    Normal("Normal", 1f),
    Fast("Fast", 1.25f),
}

/** The three Reading switches. */
data class Toggles(
    val roman: Boolean = true,
    val large: Boolean = false,
    val autodetect: Boolean = true,
)

/**
 * Why the last Speak / Play / Replay produced no sound, and in which language.
 *
 * Only failures are held: a successful utterance clears it, so the strip that
 * renders this is absent whenever speech is working.
 */
data class SpeechNotice(val outcome: SpeakOutcome, val languageCode: String)

/** Where a scan of the frame stands. */
enum class ScanState { Scanning, Found, Empty }

/** What reader mode is holding up, whoever put it there. */
data class ReaderPayload(
    val text: String,
    val roman: String?,
    val languageCode: String,
    /** The kicker line: where this text came from, in the design's own voice. */
    val sourceLabel: String,
)

/**
 * Every piece of state the Dashlator canvas holds, and the transitions between
 * them, kept in one place so the screens stay declarative.
 *
 * This mirrors the prototype's component state one field at a time — including
 * the seeded history and the two-turn opening conversation — so behaviour can
 * be diffed against the design directly.
 *
 * State lives in the composition, not a `ViewModel`: none of it is persisted by
 * design (history is explicitly session-scoped, and there is no account), and
 * the activity handles its own configuration changes.
 */
@Stable
class DashlatorStore(initialScreen: Screen) {

    var screen by mutableStateOf(initialScreen)
        private set
    var src by mutableStateOf("en")
        private set
    var tgt by mutableStateOf("ar")
        private set
    var phraseIndex by mutableIntStateOf(0)
        private set

    /** Null means "showing the selected phrase"; a string means the user typed. */
    var typed by mutableStateOf<String?>(null)
        private set

    /** The `Aa` control on the output plate, separate from the Settings switch. */
    var romanOn by mutableStateOf(true)
        private set

    var saved by mutableStateOf(listOf(1, 2))
        private set
    var pickFor by mutableStateOf<PickFor?>(null)
        private set
    var listening by mutableStateOf(false)
        private set
    var category by mutableStateOf(Corpus.categories.first())
        private set

    /** The phrasebook search box. Session-scoped like everything else here. */
    var query by mutableStateOf("")
        private set
    var rate by mutableStateOf(SpeechRate.Normal)
        private set
    var toggles by mutableStateOf(Toggles())
        private set
    var history by mutableStateOf(Corpus.seedHistory)
        private set
    var conversation by mutableStateOf(Corpus.openingConversation)
        private set

    /** Set only when speech failed; cleared by anything that changes context. */
    var speechNotice by mutableStateOf<SpeechNotice?>(null)
        private set

    var scanState by mutableStateOf(ScanState.Scanning)
        private set

    /** Bumped on every fresh look at the frame, to restart the settling delay. */
    var scanNonce by mutableIntStateOf(0)
        private set

    var reader by mutableStateOf<ReaderPayload?>(null)
        private set

    /**
     * Whether the "leave Dashlator?" sheet is up.
     *
     * Back on the home screen would otherwise drop straight out of the app, and
     * this one has something to lose: history, the conversation and every
     * starred phrase live in memory only, so leaving clears them. Worth one tap
     * of confirmation.
     */
    var confirmingExit by mutableStateOf(false)
        private set

    private var queueIndex = 0
    private var scanRun = 0
    private var readerReturn = Screen.Translate

    /* ------------------------------------------------------------ derived */

    val srcLang: Language get() = Corpus.language(src)
    val tgtLang: Language get() = Corpus.language(tgt)
    val currentPhrase: Phrase get() = Corpus.phrases[phraseIndex]

    /** What sits in the input plate: the typed text, or the selected phrase. */
    val inputText: String get() = typed ?: currentPhrase.text(src)

    /**
     * Whether the input still resolves to a phrase this build can translate.
     * Free text that matches nothing in the corpus produces no output — the
     * app states that plainly rather than faking a result.
     *
     * The test is "contains", not "starts with": someone typing `paid` should
     * land on "I have not been paid this month" rather than have to open with
     * the pronoun. Below three characters nothing is looked up at all, since
     * every short string matches something and the plate would flicker.
     */
    val matched: Boolean
        get() {
            val t = typed ?: return true
            val n = normalize(t)
            return n.length > 2 && normalize(currentPhrase.text(src)).contains(n)
        }

    val outputText: String get() = if (matched) currentPhrase.text(tgt) else ""
    val outputRoman: String? get() = currentPhrase.roman(tgt)

    /** Romanization shows only when both the plate control and the switch agree. */
    val showRoman: Boolean
        get() = outputText.isNotEmpty() &&
            !outputRoman.isNullOrEmpty() &&
            toggles.roman &&
            romanOn

    val latency: String get() = if (matched) "38 ms · offline" else ""

    val isCurrentSaved: Boolean get() = saved.contains(phraseIndex)

    /**
     * The phrasebook list under the active category filter and search.
     *
     * Search reads every script at once, plus the romanizations: someone who
     * can type `paasport` but not `پاسپورٹ` still finds the passport line, and
     * so does someone typing Arabic into an English-facing phone.
     */
    val filteredPhraseIndices: List<Int>
        get() {
            val needle = normalize(query)
            return Corpus.phrases.indices.filter { index ->
                val phrase = Corpus.phrases[index]
                val inCategory =
                    category == Corpus.categories.first() || phrase.category == category
                val hit = needle.isEmpty() || normalize(phrase.searchable).contains(needle)
                inCategory && hit
            }
        }

    /** True when a search is on and nothing came back — the phrasebook's empty state. */
    val phrasebookEmpty: Boolean
        get() = filteredPhraseIndices.isEmpty()

    val conversationPair: String get() = "${srcLang.name} ↔ ${tgtLang.name}"

    /**
     * Whether this pair has to go through English on the way.
     *
     * The packs are trained against English, not against each other, so
     * Urdu → Tagalog is really Urdu → English → Tagalog and every wobble in the
     * first leg is carried into the second. The canvas calls for warning copy
     * on exactly this, and the rule generalises: any pair with English on
     * neither side pivots.
     */
    val pivots: Boolean get() = src != PIVOT_CODE && tgt != PIVOT_CODE

    /** "Urdu → Tagalog goes through English" — the pair, spelled out. */
    val pivotRoute: String
        get() = "${srcLang.name} → ${Corpus.language(PIVOT_CODE).name} → ${tgtLang.name}"

    /** The tab to mark, or null while the voice sheet is up. */
    val activeTab: Screen? get() = if (listening) null else screen

    /* ------------------------------------------------------------ actions */

    fun go(destination: Screen) {
        confirmingExit = false
        if (destination != Screen.Reader) reader = null
        // Every arrival at the camera is a fresh look at the frame.
        if (destination == Screen.Camera) {
            scanState = ScanState.Scanning
            scanRun = 0
            scanNonce++
        }
        screen = destination
        listening = false
        pickFor = null
        speechNotice = null
    }

    /** Picks a quick phrase or a history row, and logs it. */
    fun choosePhrase(index: Int) {
        history = (listOf(HistoryEntry(index, src, tgt, "Just now")) + history).take(HISTORY_LIMIT)
        phraseIndex = index
        typed = null
        screen = Screen.Translate
        listening = false
        speechNotice = null
    }

    /**
     * Typing looks for a phrase the input is a prefix of, so the output plate
     * keeps up as you type. Below three characters everything matches, so the
     * lookup waits.
     */
    fun onType(value: String) {
        typed = value
        speechNotice = null
        val n = normalize(value)
        if (n.length <= 2) return
        // A line that starts with what was typed is the better answer, so it
        // wins; a line that merely contains it is the fallback rather than the
        // first thing tried.
        val prefix = Corpus.phrases.indexOfFirst { normalize(it.text(src)).startsWith(n) }
        val hit = if (prefix >= 0) {
            prefix
        } else {
            Corpus.phrases.indexOfFirst { normalize(it.text(src)).contains(n) }
        }
        if (hit >= 0) phraseIndex = hit
    }

    fun clearInput() {
        typed = ""
    }

    fun swapLanguages() {
        val previousSrc = src
        src = tgt
        tgt = previousSrc
        typed = null
        speechNotice = null
    }

    fun toggleRoman() {
        romanOn = !romanOn
    }

    fun toggleSaved(index: Int) {
        saved = if (saved.contains(index)) saved.filterNot { it == index } else listOf(index) + saved
    }

    fun openPicker(which: PickFor) {
        pickFor = which
    }

    fun closePicker() {
        pickFor = null
    }

    /**
     * Choosing a language for one side. Picking the language the other side
     * already holds swaps them rather than pointing both halves at one pack.
     */
    fun pickLanguage(which: PickFor, code: String) {
        val previousSrc = src
        val previousTgt = tgt
        when (which) {
            PickFor.Src -> {
                src = code
                tgt = if (previousTgt == code) previousSrc else previousTgt
            }
            PickFor.Tgt -> {
                tgt = code
                src = if (previousSrc == code) previousTgt else previousSrc
            }
        }
        typed = null
        pickFor = null
        speechNotice = null
    }

    fun startListening() {
        listening = true
    }

    fun cancelListening() {
        listening = false
    }

    /** Accepting what was heard drops back to the selected phrase. */
    fun acceptListening() {
        listening = false
        typed = null
    }

    fun selectCategory(value: String) {
        category = value
    }

    fun onSearch(value: String) {
        query = value
    }

    fun clearSearch() {
        query = ""
    }

    fun selectRate(value: SpeechRate) {
        rate = value
    }

    fun updateToggles(value: Toggles) {
        toggles = value
    }

    /**
     * Appends the next scripted turn and hands it back so the caller can read
     * the translation aloud.
     */
    fun nextTurn(mine: Boolean): Turn {
        val queue = Corpus.conversationQueue
        val turn = queue[queueIndex % queue.size].copy(mine = mine)
        conversation = conversation + turn
        queueIndex++
        return turn
    }

    fun openHistoryEntry(entry: HistoryEntry) {
        phraseIndex = entry.phraseIndex
        src = entry.src
        tgt = entry.tgt
        typed = null
        screen = Screen.Translate
    }

    /* --------------------------------------------------------------- exit */

    fun askExit() {
        confirmingExit = true
    }

    fun cancelExit() {
        confirmingExit = false
    }

    /* ------------------------------------------------------------- speech */

    /**
     * Records what the engine did with the last utterance. Success clears the
     * strip; failure replaces it, so only the most recent reason is on screen.
     */
    fun reportSpeech(outcome: SpeakOutcome, languageCode: String) {
        speechNotice = if (outcome == SpeakOutcome.Spoke) {
            null
        } else {
            SpeechNotice(outcome, languageCode)
        }
    }

    fun dismissSpeechNotice() {
        speechNotice = null
    }

    /* --------------------------------------------------------------- scan */

    /**
     * The frame stops moving and the recogniser reports.
     *
     * PROTOTYPE. No camera is open, so what a scan "finds" alternates: the
     * first look at the frame carries the canvas's site signs, the next comes
     * back empty, and so on. That is the only way to reach the empty state in
     * a build with no sensor — the branch it exercises is the one ML Kit's
     * empty result will land in.
     */
    fun settleScan() {
        if (scanState != ScanState.Scanning) return
        scanState = if (scanRun % 2 == 0) ScanState.Found else ScanState.Empty
        scanRun++
    }

    fun rescan() {
        scanState = ScanState.Scanning
        scanNonce++
    }

    /* ------------------------------------------------------------- reader */

    /**
     * Holds [text] up at reading-across-a-counter size. Blank text has nothing
     * to hold up, so it posts the empty state instead of opening on a void.
     */
    fun openReader(text: String, roman: String?, languageCode: String, sourceLabel: String) {
        if (text.isBlank()) {
            speechNotice = SpeechNotice(SpeakOutcome.NothingToSay, languageCode)
            return
        }
        readerReturn = if (screen == Screen.Reader) readerReturn else screen
        screen = Screen.Reader
        listening = false
        pickFor = null
        speechNotice = null
        reader = ReaderPayload(text, roman, languageCode, sourceLabel)
    }

    /** Reader mode returns to whatever opened it, not to a fixed screen. */
    fun closeReader() {
        go(readerReturn)
    }

    private companion object {
        const val HISTORY_LIMIT = 8

        /** The language every pack is trained against, and so the pivot. */
        const val PIVOT_CODE = "en"

        /**
         * Matching ignores case, surrounding space and terminal punctuation in
         * Latin, Arabic and Urdu. The Devanagari danda is left in place — the
         * canvas leaves it in too, and it never falls at a prefix boundary.
         */
        val PUNCTUATION = Regex("[.?!،؛]")
    }

    private fun normalize(value: String): String =
        value.lowercase().replace(PUNCTUATION, "").trim()
}
