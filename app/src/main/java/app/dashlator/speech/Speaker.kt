package app.dashlator.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import app.dashlator.data.Corpus
import java.util.Locale

/** What the device's TTS engine can actually do for one language. */
enum class VoiceStatus { Unknown, Installed, MissingData, Missing }

/**
 * The real platform speech engine — the one part of this build that is not
 * prototype data.
 *
 * Everything spoken here is on-device: [TextToSpeech] resolves to whatever
 * engine the phone has installed, and Dashlator has no network permission to
 * fall back to a cloud voice even if one were offered.
 */
class Speaker(context: Context) {

    private val appContext = context.applicationContext
    private var engine: TextToSpeech? = null

    /** Flips once the engine has bound; drives recomposition of voice labels. */
    var ready by mutableStateOf(false)
        private set

    private val statusCache = mutableMapOf<String, VoiceStatus>()

    init {
        engine = TextToSpeech(appContext) { status ->
            ready = status == TextToSpeech.SUCCESS
        }
    }

    /**
     * Whether this device can read [code] aloud.
     *
     * Probed lazily rather than in the init callback: the callback can in
     * principle run before the constructor has returned, and by the time
     * anything asks for a status the field is safely assigned. Results are
     * cached — `isLanguageAvailable` is a binder round trip.
     */
    fun voiceStatus(code: String): VoiceStatus {
        if (!ready) return VoiceStatus.Unknown
        statusCache[code]?.let { return it }
        val e = engine ?: return VoiceStatus.Unknown
        val tag = Corpus.language(code).ttsTag
        val status = when (e.isLanguageAvailable(Locale.forLanguageTag(tag))) {
            TextToSpeech.LANG_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> VoiceStatus.Installed
            TextToSpeech.LANG_MISSING_DATA -> VoiceStatus.MissingData
            else -> VoiceStatus.Missing
        }
        statusCache[code] = status
        return status
    }

    /** Speaks [text] in [code], cancelling anything already in flight. */
    fun speak(text: String, code: String, rate: Float) {
        val e = engine ?: return
        if (!ready || text.isBlank()) return
        val tag = Corpus.language(code).ttsTag
        val result = e.setLanguage(Locale.forLanguageTag(tag))
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            // No voice for this language on this device. The canvas lists the
            // "no TTS voice" empty state under Next steps, so nothing is drawn
            // here yet — the Packs screen reports the real per-language status.
            statusCache[code] = VoiceStatus.Missing
            return
        }
        e.setSpeechRate(rate)
        e.stop()
        e.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
    }

    fun stop() {
        engine?.stop()
    }

    fun shutdown() {
        engine?.stop()
        engine?.shutdown()
        engine = null
        ready = false
        statusCache.clear()
    }

    private companion object {
        const val UTTERANCE_ID = "dashlator"
    }
}

/** Binds a [Speaker] to the composition and shuts the engine down with it. */
@Composable
fun rememberSpeaker(): Speaker {
    val context = LocalContext.current
    val speaker = remember(context) { Speaker(context) }
    DisposableEffect(speaker) {
        onDispose { speaker.shutdown() }
    }
    return speaker
}
