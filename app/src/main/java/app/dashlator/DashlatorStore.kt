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

/** The eight destinations. Voice and language picking are overlays, not screens. */
enum class Screen { Onboarding, Translate, Conversation, Camera, Phrasebook, Packs, History, Settings }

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
    var rate by mutableStateOf(SpeechRate.Normal)
        private set
    var toggles by mutableStateOf(Toggles())
        private set
    var history by mutableStateOf(Corpus.seedHistory)
        private set
    var conversation by mutableStateOf(Corpus.openingConversation)
        private set

    private var queueIndex = 0

    /* ------------------------------------------------------------ derived */

    val srcLang: Language get() = Corpus.language(src)
    val tgtLang: Language get() = Corpus.language(tgt)
    val currentPhrase: Phrase get() = Corpus.phrases[phraseIndex]

    /** What sits in the input plate: the typed text, or the selected phrase. */
    val inputText: String get() = typed ?: currentPhrase.text(src)

    /**
     * Whether the input still resolves to a phrase this build can translate.
     * Free text that is not a prefix of one of the seven phrases produces no
     * output — the prototype states that plainly rather than faking a result.
     */
    val matched: Boolean
        get() {
            val t = typed ?: return true
            val n = normalize(t)
            return n.length > 2 && normalize(currentPhrase.text(src)).startsWith(n)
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

    /** The phrasebook list under the active category filter. */
    val filteredPhraseIndices: List<Int>
        get() = Corpus.phrases.indices.filter {
            category == Corpus.categories.first() || Corpus.phrases[it].category == category
        }

    val conversationPair: String get() = "${srcLang.name} ↔ ${tgtLang.name}"

    /** The tab to mark, or null while the voice sheet is up. */
    val activeTab: Screen? get() = if (listening) null else screen

    /* ------------------------------------------------------------ actions */

    fun go(destination: Screen) {
        screen = destination
        listening = false
        pickFor = null
    }

    /** Picks a quick phrase or a history row, and logs it. */
    fun choosePhrase(index: Int) {
        history = (listOf(HistoryEntry(index, src, tgt, "Just now")) + history).take(HISTORY_LIMIT)
        phraseIndex = index
        typed = null
        screen = Screen.Translate
        listening = false
    }

    /**
     * Typing looks for a phrase the input is a prefix of, so the output plate
     * keeps up as you type. Below three characters everything matches, so the
     * lookup waits.
     */
    fun onType(value: String) {
        typed = value
        val n = normalize(value)
        if (n.length > 2) {
            val hit = Corpus.phrases.indexOfFirst { normalize(it.text(src)).startsWith(n) }
            if (hit >= 0) phraseIndex = hit
        }
    }

    fun clearInput() {
        typed = ""
    }

    fun swapLanguages() {
        val previousSrc = src
        src = tgt
        tgt = previousSrc
        typed = null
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

    fun setCategory(value: String) {
        category = value
    }

    fun setRate(value: SpeechRate) {
        rate = value
    }

    fun setToggles(value: Toggles) {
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

    private companion object {
        const val HISTORY_LIMIT = 8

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
