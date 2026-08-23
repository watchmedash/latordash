package app.dashlator.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The corpus is data, and data rots quietly: a phrase added with one language
 * left blank, a category that no filter shows, a fixed index pointing at the
 * wrong line after a reorder. None of that fails the build, and none of it is
 * obvious on screen until someone holds the phone up and there is nothing in it.
 */
class CorpusTest {

    private val latinCodes = listOf("en", "tl")
    private val scriptCodes = listOf("hi", "ar", "ur")
    private val allCodes = latinCodes + scriptCodes

    @Test
    fun `every phrase carries every language`() {
        Corpus.phrases.forEach { phrase ->
            allCodes.forEach { code ->
                assertTrue(
                    "\"${phrase.en}\" has no $code text",
                    phrase.text(code).isNotBlank(),
                )
            }
        }
    }

    @Test
    fun `every non-Latin script carries a romanization`() {
        Corpus.phrases.forEach { phrase ->
            scriptCodes.forEach { code ->
                val roman = phrase.roman(code)
                assertNotNull("\"${phrase.en}\" has no $code romanization", roman)
                assertTrue("\"${phrase.en}\" has a blank $code romanization", roman!!.isNotBlank())
            }
        }
    }

    @Test
    fun `Latin scripts have no romanization to show`() {
        Corpus.phrases.forEach { phrase ->
            latinCodes.forEach { code ->
                assertNull(phrase.roman(code))
            }
        }
    }

    @Test
    fun `an unknown language code falls back to English rather than blank`() {
        val phrase = Corpus.phrases.first()
        assertEquals(phrase.en, phrase.text("xx"))
    }

    @Test
    fun `every phrase sits in a category the phrasebook can filter to`() {
        val filters = Corpus.categories.drop(1).toSet()
        Corpus.phrases.forEach { phrase ->
            assertTrue(
                "\"${phrase.en}\" is in ${phrase.category}, which no filter shows",
                phrase.category in filters,
            )
        }
    }

    @Test
    fun `every category has at least one phrase behind it`() {
        Corpus.categories.drop(1).forEach { category ->
            assertTrue(
                "$category is an empty filter",
                Corpus.phrases.any { it.category == category },
            )
        }
    }

    @Test
    fun `no phrase is in the corpus twice`() {
        val english = Corpus.phrases.map { it.en }
        assertEquals(english.size, english.distinct().size)
    }

    @Test
    fun `the quick phrases are real, distinct phrases`() {
        assertEquals(Corpus.quickPhraseIndices, Corpus.quickPhraseIndices.distinct())
        Corpus.quickPhraseIndices.forEach { index ->
            assertTrue(index in Corpus.phrases.indices)
        }
        // Few enough to stay a shortcut rather than becoming the list itself.
        assertTrue(Corpus.quickPhraseIndices.size <= 8)
    }

    @Test
    fun `the seeded history points at phrases that exist`() {
        Corpus.seedHistory.forEach { entry ->
            assertTrue(entry.phraseIndex in Corpus.phrases.indices)
            assertTrue(Corpus.language(entry.src).code == entry.src)
            assertTrue(Corpus.language(entry.tgt).code == entry.tgt)
        }
    }

    @Test
    fun `search looks at every script and every romanization`() {
        val phrase = Corpus.phrases.first { it.en == "My passport is with my employer." }
        listOf(phrase.en, phrase.hi, phrase.ar, phrase.ur, phrase.tl, phrase.romanUr)
            .forEach { assertTrue(phrase.searchable.contains(it)) }
    }

    @Test
    fun `every language has a TTS tag and a pack size`() {
        Corpus.languages.forEach { language ->
            assertTrue(language.ttsTag.contains("-"))
            assertTrue(language.size.endsWith("MB"))
            assertTrue(language.native.isNotBlank())
        }
    }

    @Test
    fun `an unknown language code resolves to English rather than crashing`() {
        assertEquals("en", Corpus.language("zz").code)
    }

    @Test
    fun `the scan strings exist for every target language`() {
        Corpus.languages.forEach { language ->
            assertTrue(Corpus.scanReport(language.code).isNotBlank())
            assertTrue(
                Corpus.scanHelmet(language.code, Corpus.phrases[1], phraseIndex = 1).isNotBlank(),
            )
        }
    }
}
