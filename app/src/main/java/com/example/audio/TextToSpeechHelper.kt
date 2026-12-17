package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

class TextToSpeechHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var pendingSpeech: Pair<String, String>? = null

    var isReady by mutableStateOf(false)
        private set

    var isSpeaking by mutableStateOf(false)
        private set

    var currentUtteranceTag by mutableStateOf<String?>(null)
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val sqLocale = Locale.Builder().setLanguage("sq").setRegion("AL").build()
                val res = engine.setLanguage(sqLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val genericSq = Locale.forLanguageTag("sq")
                    val res2 = engine.setLanguage(genericSq)
                    if (res2 == TextToSpeech.LANG_MISSING_DATA || res2 == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.language = Locale.getDefault()
                    }
                }
                engine.setSpeechRate(0.95f)
                engine.setPitch(1.06f)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        isSpeaking = true
                    }

                    override fun onDone(utteranceId: String?) {
                        isSpeaking = false
                        currentUtteranceTag = null
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        isSpeaking = false
                        currentUtteranceTag = null
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        isSpeaking = false
                        currentUtteranceTag = null
                    }
                })
                isReady = true
                pendingSpeech?.let { (queuedText, queuedTag) ->
                    pendingSpeech = null
                    speak(queuedText, queuedTag)
                }
            }
        }
    }

    fun speak(text: String, tag: String = "default") {
        val clean = prepareForSpeech(text)
        if (clean.isBlank()) return
        val engine = tts ?: return
        if (!isReady) {
            pendingSpeech = clean to tag
            return
        }
        currentUtteranceTag = tag
        isSpeaking = true
        engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "kuize_tts_${System.currentTimeMillis()}")
    }

    fun speakOrStop(text: String, tag: String = "default") {
        val clean = prepareForSpeech(text)
        if (clean.isBlank()) return
        if (isSpeaking && (currentUtteranceTag == tag || tag == "default")) {
            stop()
            return
        }
        speak(clean, tag)
    }

    fun speakStyled(
        text: String,
        tag: String = "styled",
        speechRate: Float = 0.95f,
        languageTag: String? = null
    ) {
        val clean = prepareForSpeech(text)
        if (clean.isBlank()) return
        val engine = tts ?: return
        if (!isReady) {
            pendingSpeech = clean to tag
            return
        }
        runCatching {
            val targetLocale = if (!languageTag.isNullOrBlank()) {
                Locale.forLanguageTag(languageTag)
            } else {
                Locale.Builder().setLanguage("sq").setRegion("AL").build()
            }
            engine.language = targetLocale
            engine.setSpeechRate(speechRate.coerceIn(0.55f, 1.3f))
        }
        currentUtteranceTag = tag
        isSpeaking = true
        engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "kuize_tts_${System.currentTimeMillis()}")
    }

    fun isSpeakingTag(tag: String): Boolean = isSpeaking && currentUtteranceTag == tag

    fun stop() {
        pendingSpeech = null
        isSpeaking = false
        currentUtteranceTag = null
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        pendingSpeech = null
        isSpeaking = false
        currentUtteranceTag = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }

    companion object {
        private val DIVISION_COLON_REGEX = Regex("(?<=\\d)\\s*:\\s*(?=\\d)")
        private val SPACES_REGEX = Regex("\\s+")

        fun buildQuestionSpeechText(
            question: String,
            options: List<String> = emptyList()
        ): String {
            val cleanQuestion = prepareForSpeech(question)
            if (options.isEmpty()) return cleanQuestion
            val optsText = options.mapIndexedNotNull { idx, opt ->
                val cleanOpt = prepareForSpeech(opt)
                if (cleanOpt.isBlank()) null else "Alternativa ${idx + 1}: $cleanOpt"
            }.joinToString(". ")
            return if (optsText.isBlank()) cleanQuestion else "$cleanQuestion. $optsText"
        }

        fun prepareForSpeech(rawText: String): String {
            val noEmojiBuilder = StringBuilder(rawText.length)
            var i = 0
            while (i < rawText.length) {
                val cp = rawText.codePointAt(i)
                val charCount = Character.charCount(cp)
                val type = Character.getType(cp)
                val isEmojiOrSymbol = type == Character.OTHER_SYMBOL.toInt() ||
                    type == Character.FORMAT.toInt() ||
                    cp == 0xFE0F ||
                    cp == 0x200D
                if (!isEmojiOrSymbol) {
                    noEmojiBuilder.appendCodePoint(cp)
                } else {
                    noEmojiBuilder.append(' ')
                }
                i += charCount
            }

            return noEmojiBuilder.toString()
                .replace("×", " herë ")
                .replace("÷", " pjesëtuar me ")
                .replace(DIVISION_COLON_REGEX, " pjesëtuar me ")
                .replace("−", " minus ")
                .replace("+", " plus ")
                .replace("=", " barabartë me ")
                .replace("°C", " gradë Celsius")
                .replace("cm²", " centimetra katrorë")
                .replace("O₂", "oksigjen")
                .replace("CO₂", "dioksid karboni")
                .replace("H₂O", "ujë")
                .replace(SPACES_REGEX, " ")
                .trim()
        }
    }
}

@Composable
fun rememberTextToSpeechHelper(): TextToSpeechHelper {
    val context = LocalContext.current
    val helper = remember(context.applicationContext) {
        TextToSpeechHelper(context)
    }
    DisposableEffect(helper) {
        onDispose {
            helper.shutdown()
        }
    }
    return helper
}
