package app.dashlator.speech

import android.content.Context
import android.os.Build
import android.speech.SpeechRecognizer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Whether this device could listen at all.
 *
 * Dashlator does not open a microphone yet — the voice sheet plays the canvas's
 * scripted turns — but "no speech recogniser" is one of the empty states the
 * design lists, and it is a real property of the device rather than something
 * to fake. Asking the platform now means the sheet already says the true thing
 * on a device that cannot listen, and keeps saying it once a real recogniser
 * replaces the script.
 *
 * On API 31+ the on-device check is the one that matters: an app with no
 * INTERNET permission cannot use a recogniser that resolves in the cloud, so a
 * device that only offers the network service is, for Dashlator, a device that
 * cannot listen.
 */
fun recognitionAvailable(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
    } else {
        SpeechRecognizer.isRecognitionAvailable(context)
    }

/** The availability, resolved once per composition — it is a device property. */
@Composable
fun rememberRecognitionAvailable(): Boolean {
    val context = LocalContext.current
    return remember(context) { recognitionAvailable(context) }
}
