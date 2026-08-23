package app.dashlator

import app.dashlator.data.Corpus
import app.dashlator.speech.SpeakOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The store holds every transition in the app, so these are the app's rules
 * written down: what typing resolves to, when a pair pivots, what a scan does,
 * and what clears a notice. It runs on the JVM — Compose's snapshot state needs
 * no device.
 */
class DashlatorStoreTest {

    private fun store() = DashlatorStore(Screen.Translate)

    /* ---------------------------------------------------------- matching */

    @Test
    fun `a selected phrase always matches`() {
        val s = store()
        assertTrue(s.matched)
        assertEquals(s.currentPhrase.text("ar"), s.outputText)
        assertTrue(s.latency.isNotEmpty())
    }

    @Test
    fun `typing a word from the middle of a phrase finds it`() {
        val s = store()
        s.onType("paid")
        assertTrue(s.matched)
        assertTrue(s.currentPhrase.en.contains("paid"))
        assertEquals(s.currentPhrase.text("ar"), s.outputText)
    }

    @Test
    fun `typing the start of a phrase prefers the phrase that starts that way`() {
        val s = store()
        s.onType("Where is the hosp")
        assertEquals("Where is the hospital?", s.currentPhrase.en)
    }

    @Test
    fun `text that matches nothing produces no output and says so`() {
        val s = store()
        s.onType("qqqqzzzz")
        assertFalse(s.matched)
        assertEquals("", s.outputText)
        assertEquals("", s.latency)
        assertFalse(s.showRoman)
    }

    @Test
    fun `two characters are too few to look anything up`() {
        val s = store()
        s.onType("wh")
        assertFalse(s.matched)
    }

    @Test
    fun `matching ignores case and terminal punctuation`() {
        val s = store()
        s.onType("THANK YOU")
        assertTrue(s.matched)
        assertEquals("Thank you.", s.currentPhrase.en)
    }

    @Test
    fun `clearing the input empties the plate rather than restoring the phrase`() {
        val s = store()
        s.onType("thank you")
        s.clearInput()
        assertEquals("", s.inputText)
        assertFalse(s.matched)
    }

    /* ------------------------------------------------------------- pairs */

    @Test
    fun `a pair with English on one side does not pivot`() {
        val s = store()
        assertFalse(s.pivots)
    }

    @Test
    fun `a pair with English on neither side pivots through it`() {
        val s = store()
        s.pickLanguage(PickFor.Src, "ur")
        s.pickLanguage(PickFor.Tgt, "tl")
        assertTrue(s.pivots)
        assertEquals("Urdu → English → Tagalog", s.pivotRoute)
    }

    @Test
    fun `swapping exchanges the two sides and drops what was typed`() {
        val s = store()
        s.onType("thank you")
        s.swapLanguages()
        assertEquals("ar", s.src)
        assertEquals("en", s.tgt)
        assertNull(s.typed)
    }

    @Test
    fun `picking the language the other side already holds swaps instead of doubling it`() {
        val s = store()
        s.pickLanguage(PickFor.Src, "ar")
        assertEquals("ar", s.src)
        assertEquals("en", s.tgt)
    }

    /* ---------------------------------------------------------- phrases */

    @Test
    fun `choosing a phrase logs it at the head of history`() {
        val s = store()
        val index = Corpus.phrases.indexOfFirst { it.en == "I need medicine." }
        s.choosePhrase(index)
        assertEquals(index, s.history.first().phraseIndex)
        assertEquals("Just now", s.history.first().whenLabel)
        assertEquals(index, s.phraseIndex)
    }

    @Test
    fun `history does not grow without bound`() {
        val s = store()
        repeat(30) { s.choosePhrase(it % Corpus.phrases.size) }
        assertTrue(s.history.size <= 8)
    }

    @Test
    fun `starring a phrase adds it and starring again removes it`() {
        val s = store()
        val index = Corpus.phrases.indexOfFirst { it.en == "The door is locked from the outside." }
        s.toggleSaved(index)
        assertTrue(s.saved.contains(index))
        s.toggleSaved(index)
        assertFalse(s.saved.contains(index))
    }

    /* -------------------------------------------------------- phrasebook */

    @Test
    fun `the category filter narrows to that category`() {
        val s = store()
        s.selectCategory("Work")
        assertTrue(s.filteredPhraseIndices.isNotEmpty())
        assertTrue(s.filteredPhraseIndices.all { Corpus.phrases[it].category == "Work" })
    }

    @Test
    fun `search finds a phrase by its romanization, not just its script`() {
        val s = store()
        s.onSearch("paasport")
        val hits = s.filteredPhraseIndices.map { Corpus.phrases[it].en }
        assertTrue(hits.any { it.contains("passport") })
    }

    @Test
    fun `search finds a phrase typed in a script the user is not translating into`() {
        val s = store()
        s.onSearch("المستشفى") // al-mustashfa
        assertEquals(listOf("Where is the hospital?"), s.filteredPhraseIndices.map {
            Corpus.phrases[it].en
        })
    }

    @Test
    fun `search and category narrow together`() {
        val s = store()
        s.selectCategory("Market")
        s.onSearch("passport")
        assertTrue(s.phrasebookEmpty)
        s.clearSearch()
        assertFalse(s.phrasebookEmpty)
    }

    /* ------------------------------------------------------------ speech */

    @Test
    fun `a failed utterance raises a notice naming the language`() {
        val s = store()
        s.reportSpeech(SpeakOutcome.NoVoice, "ur")
        assertEquals(SpeakOutcome.NoVoice, s.speechNotice?.outcome)
        assertEquals("ur", s.speechNotice?.languageCode)
    }

    @Test
    fun `a successful utterance clears the notice`() {
        val s = store()
        s.reportSpeech(SpeakOutcome.NoVoice, "ur")
        s.reportSpeech(SpeakOutcome.Spoke, "ur")
        assertNull(s.speechNotice)
    }

    @Test
    fun `changing the pair clears a notice about the old one`() {
        val s = store()
        s.reportSpeech(SpeakOutcome.NoVoice, "ar")
        s.swapLanguages()
        assertNull(s.speechNotice)
    }

    @Test
    fun `navigating clears a notice`() {
        val s = store()
        s.reportSpeech(SpeakOutcome.NoEngine, "en")
        s.go(Screen.Packs)
        assertNull(s.speechNotice)
    }

    /* -------------------------------------------------------------- scan */

    @Test
    fun `arriving at the camera starts a fresh scan`() {
        val s = store()
        s.go(Screen.Camera)
        assertEquals(ScanState.Scanning, s.scanState)
    }

    @Test
    fun `the first scan finds text and the next one comes back empty`() {
        val s = store()
        s.go(Screen.Camera)
        s.settleScan()
        assertEquals(ScanState.Found, s.scanState)

        s.rescan()
        assertEquals(ScanState.Scanning, s.scanState)
        s.settleScan()
        assertEquals(ScanState.Empty, s.scanState)

        s.rescan()
        s.settleScan()
        assertEquals(ScanState.Found, s.scanState)
    }

    @Test
    fun `settling a scan that is not running changes nothing`() {
        val s = store()
        s.go(Screen.Camera)
        s.settleScan()
        s.settleScan()
        assertEquals(ScanState.Found, s.scanState)
    }

    @Test
    fun `leaving and returning to the camera starts from a scan that finds text`() {
        val s = store()
        s.go(Screen.Camera)
        s.settleScan()
        s.rescan()
        s.settleScan()
        assertEquals(ScanState.Empty, s.scanState)

        s.go(Screen.Translate)
        s.go(Screen.Camera)
        s.settleScan()
        assertEquals(ScanState.Found, s.scanState)
    }

    /* ------------------------------------------------------------ reader */

    @Test
    fun `reader mode holds up what it was given`() {
        val s = store()
        s.openReader("شكراً.", "shukran.", "ar", "Translation")
        assertEquals(Screen.Reader, s.screen)
        assertEquals("shukran.", s.reader?.roman)
        assertEquals("Translation", s.reader?.sourceLabel)
    }

    @Test
    fun `reader mode returns to whatever opened it`() {
        val s = store()
        s.go(Screen.Camera)
        s.openReader("Safety helmet required", null, "en", "Scanned sign")
        s.closeReader()
        assertEquals(Screen.Camera, s.screen)
        assertNull(s.reader)
    }

    @Test
    fun `reader mode refuses to open on nothing and says why`() {
        val s = store()
        s.openReader("   ", null, "ar", "Translation")
        assertEquals(Screen.Translate, s.screen)
        assertNull(s.reader)
        assertEquals(SpeakOutcome.NothingToSay, s.speechNotice?.outcome)
    }

    @Test
    fun `navigating away drops what reader mode was holding`() {
        val s = store()
        s.openReader("Thank you.", null, "en", "Translation")
        s.go(Screen.History)
        assertNull(s.reader)
    }

    /* -------------------------------------------------------------- exit */

    @Test
    fun `leaving asks first`() {
        val s = store()
        assertFalse(s.confirmingExit)
        s.askExit()
        assertTrue(s.confirmingExit)
        s.cancelExit()
        assertFalse(s.confirmingExit)
    }

    @Test
    fun `navigating dismisses the exit question`() {
        val s = store()
        s.askExit()
        s.go(Screen.Packs)
        assertFalse(s.confirmingExit)
    }

    /* ------------------------------------------------------------ sheets */

    @Test
    fun `the voice sheet closes on navigation`() {
        val s = store()
        s.startListening()
        assertTrue(s.listening)
        assertNull(s.activeTab)
        s.go(Screen.Phrasebook)
        assertFalse(s.listening)
        assertEquals(Screen.Phrasebook, s.activeTab)
    }

    @Test
    fun `accepting what was heard returns to the selected phrase`() {
        val s = store()
        s.onType("something typed")
        s.startListening()
        s.acceptListening()
        assertFalse(s.listening)
        assertNull(s.typed)
        assertTrue(s.matched)
    }

    @Test
    fun `opening a history entry restores its pair as well as its phrase`() {
        val s = store()
        val entry = Corpus.seedHistory[1]
        s.openHistoryEntry(entry)
        assertEquals(entry.phraseIndex, s.phraseIndex)
        assertEquals(entry.src, s.src)
        assertEquals(entry.tgt, s.tgt)
        assertEquals(Screen.Translate, s.screen)
    }

    @Test
    fun `each turn of the conversation queue is appended and handed back`() {
        val s = store()
        val before = s.conversation.size
        val turn = s.nextTurn(mine = true)
        assertEquals(before + 1, s.conversation.size)
        assertTrue(turn.mine)
        assertNotNull(turn.translation)
        assertEquals(turn, s.conversation.last())
    }
}
