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
 * What happened when something was handed to the engine.
 *
 * The canvas lists "no TTS voice" among its empty states, which needs the
 * failure to travel: every Speak / Play / Replay in the app reads this back so
 * the screen can say why nothing was heard instead of appearing to work.
 */
enum class SpeakOutcome {
    /** Handed to the engine. */
    Spoke,

    /** Nothing to say — free text this build cannot translate, or an empty plate. */
    NothingToSay,

    /** The engine has not bound yet, or the device has none at all. */
    NoEngine,

    /** The engine knows this language but its voice data is not installed. */
    VoiceNeedsData,

    /** The engine has no voice for this language on this device. */
    NoVoice,
}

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

    /**
     * Speaks [text] in [code], cancelling anything already in flight, and
     * reports what became of it so the caller can draw the empty state.
     */
    fun speak(text: String, code: String, rate: Float): SpeakOutcome {
        if (text.isBlank()) return SpeakOutcome.NothingToSay
        val e = engine ?: return SpeakOutcome.NoEngine
        if (!ready) return SpeakOutcome.NoEngine
        val tag = Corpus.language(code).ttsTag
        when (e.setLanguage(Locale.forLanguageTag(tag))) {
            TextToSpeech.LANG_MISSING_DATA -> {
                statusCache[code] = VoiceStatus.MissingData
                return SpeakOutcome.VoiceNeedsData
            }
            TextToSpeech.LANG_NOT_SUPPORTED -> {
                statusCache[code] = VoiceStatus.Missing
                return SpeakOutcome.NoVoice
            }
        }
        e.setSpeechRate(rate)
        e.stop()
        val queued = e.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
        return if (queued == TextToSpeech.SUCCESS) SpeakOutcome.Spoke else SpeakOutcome.NoEngine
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
