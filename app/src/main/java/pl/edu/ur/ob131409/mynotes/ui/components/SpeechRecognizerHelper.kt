package pl.edu.ur.ob131409.mynotes.ui.components

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

class SpeechRecognizerHelper(private val context: Context) {

    fun createSpeechIntent(): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "pl-PL"
            )
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
                "pl-PL"
            )
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Powiedz coś..."
            )
        }
    }

    fun checkSpeechRecognitionAvailability(): Boolean {
        val packageManager = context.packageManager
        return SpeechRecognizer.isRecognitionAvailable(context) &&
                packageManager.queryIntentActivities(
                    createSpeechIntent(),
                    0
                ).isNotEmpty()
    }
}
