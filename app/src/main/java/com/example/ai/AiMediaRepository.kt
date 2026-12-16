package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.QuizQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

enum class StoryVisualTheme(val badgeEmoji: String, val label: String) {
    FRACTIONS_PIZZA("🍕", "Pica e Thyesave"),
    SOLAR_SYSTEM("🪐", "Sistemi Diellor"),
    WATER_CYCLE("🌧️", "Cikli i Ujit"),
    GEOMETRY_SHAPES("📐", "Figurat Gjeometrike"),
    NUMBER_BLOCKS("🔢", "Blloqet e Numrave"),
    HISTORY_CASTLE("🏰", "Kalaja e Historisë"),
    NATURE_PLANT("🌱", "Bota e Bimëve"),
    GRAMMAR_BOOK("📖", "Libri Magjik"),
    ENERGY_SPARK("⚡", "Energjia & Shkëndija")
}

data class StoryScene(
    val sceneTitle: String,
    val narration: String,
    val keyFact: String,
    val visualTheme: StoryVisualTheme,
    val durationSeconds: Int
)

data class AnimatedLessonStory(
    val videoTitle: String,
    val scenes: List<StoryScene>,
    val checkpointQuestion: QuizQuestion
)

data class SynthesizedAiAudio(
    val bytes: ByteArray,
    val mimeType: String
)

class AiMediaRepository {

    private val storySystemInstruction = content {
        text(
            "Ti je regjisor dhe mësues kreativ për fëmijë të klasës së 4-t (9–10 vjeç) në Shqipëri. " +
                "Krijo një mini-video mësimore me 4 skena të shkurtra e të qarta në gjuhën shqipe dhe 1 pyetje kontrolli në mes të videos."
        )
    }

    private val storySchema = Schema.obj(
        properties = mapOf(
            "videoTitle" to Schema.string(description = "Titulli argëtues i mini-videos në shqip"),
            "scenes" to Schema.array(
                description = "Ekzaktësisht 4 skena të njëpasnjëshme mësimore",
                items = Schema.obj(
                    properties = mapOf(
                        "sceneTitle" to Schema.string(description = "Titulli i shkurtër i skenës"),
                        "narration" to Schema.string(description = "Teksti i shkurtër që lexohet me zë për fëmijë, 1-2 fjali"),
                        "keyFact" to Schema.string(description = "Formula, rregulli ose fakti kryesor i skenës, max 65 karaktere"),
                        "visualTheme" to Schema.enumeration(
                            values = StoryVisualTheme.entries.map { it.name },
                            description = "Tema vizuale e animacionit"
                        ),
                        "durationSeconds" to Schema.integer(description = "Kohëzgjatja e skenës në sekonda, nga 6 në 10")
                    )
                )
            ),
            "checkpointQuestion" to Schema.obj(
                properties = mapOf(
                    "pyetja" to Schema.string(description = "Pyetje e shkurtër kontrolli bazuar te 2 skenat e para"),
                    "alternativat" to Schema.array(
                        items = Schema.string(),
                        description = "Ekzaktësisht 4 alternativa përgjigjeje"
                    ),
                    "indeksSakte" to Schema.integer(description = "Indeksi i saktë 0..3"),
                    "shpjegimi" to Schema.string(description = "Shpjegim i shkurtër inkurajues në shqip")
                )
            )
        )
    )

    private fun createStoryModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = storySystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = storySchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryStoryModel by lazy {
        createStoryModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackStoryModel by lazy {
        createStoryModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    @OptIn(PublicPreviewAPI::class)
    private val ttsModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.1-flash-tts-preview",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(voice = Voice("Aoede"))
            }
        )
    }

    private val posterImageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary story model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary story model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateAnimatedLessonStory(
        subjectName: String,
        lessonTitle: String,
        summaryPoints: List<String>
    ): AnimatedLessonStory {
        val summary = summaryPoints.take(4).joinToString(" | ")
        val prompt = """
            Krijo një mini-video mësimore me 4 skena të animuara për nxënësit e klasës së 4-t.
            Lënda: $subjectName
            Mësimi: $lessonTitle
            Pikat kryesore: $summary
            Sigurohu që çdo skenë të ketë një temë vizuale (visualTheme) që i përshtatet më së miri përmbajtjes.
        """.trimIndent()

        val jsonString = runWithFallback(primaryStoryModel, fallbackStoryModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("Asistenti nuk ktheu skenarin e videos.")
        }

        val root = JSONObject(jsonString)
        val videoTitle = root.optString("videoTitle", lessonTitle).trim().ifBlank { lessonTitle }
        val scenesArr = root.getJSONArray("scenes")
        val scenes = (0 until scenesArr.length()).mapNotNull { idx ->
            val obj = scenesArr.getJSONObject(idx)
            val title = obj.optString("sceneTitle").trim()
            val narration = obj.optString("narration").trim()
            val keyFact = obj.optString("keyFact").trim()
            val themeName = obj.optString("visualTheme").trim()
            val theme = StoryVisualTheme.entries.firstOrNull { it.name == themeName }
                ?: StoryVisualTheme.GRAMMAR_BOOK
            val duration = obj.optInt("durationSeconds", 7).coerceIn(5, 12)
            if (title.isBlank() || narration.isBlank()) null
            else StoryScene(
                sceneTitle = title,
                narration = narration,
                keyFact = keyFact.ifBlank { title },
                visualTheme = theme,
                durationSeconds = duration
            )
        }
        if (scenes.isEmpty()) {
            throw IllegalStateException("Skenat e mini-videos ishin bosh. Provo përsëri.")
        }

        val cp = root.getJSONObject("checkpointQuestion")
        val altArr = cp.getJSONArray("alternativat")
        val options = (0 until altArr.length()).map { altArr.getString(it) }
        val checkpoint = QuizQuestion(
            pyetja = cp.optString("pyetja").ifBlank { "Çfarë mësuam nga skenat e para?" },
            alternativat = options.ifEmpty { listOf("Po", "Jo") },
            indeksSakte = cp.optInt("indeksSakte", 0).coerceIn(0, (options.size - 1).coerceAtLeast(0)),
            shpjegimi = cp.optString("shpjegimi", "Bravo! Vëmendja jote u shpërblye.")
        )
        return AnimatedLessonStory(
            videoTitle = videoTitle,
            scenes = scenes,
            checkpointQuestion = checkpoint
        )
    }

    suspend fun synthesizeNaturalSpeech(textToRead: String): SynthesizedAiAudio = withContext(Dispatchers.IO) {
        val cleanText = textToRead.trim().take(600)
        if (cleanText.isBlank()) {
            throw IllegalArgumentException("Teksti për t'u lexuar është bosh.")
        }
        val prompt = "Lexo me zë të ngrohtë, të gëzueshëm dhe të qartë për një fëmijë në gjuhën shqipe: $cleanText"
        val response = withTimeout(TTS_TIMEOUT_MS) {
            ttsModel.generateContent(prompt)
        }
        val audioPart = response.candidates.firstOrNull()
            ?.content?.parts
            ?.filterIsInstance<InlineDataPart>()
            ?.firstOrNull { it.mimeType.startsWith("audio/", ignoreCase = true) || it.inlineData.isNotEmpty() }
            ?: throw IllegalStateException("Modeli i zërit nuk ktheu audio.")

        SynthesizedAiAudio(
            bytes = audioPart.inlineData,
            mimeType = audioPart.mimeType
        )
    }

    suspend fun generateVictoryPoster(promptText: String): Bitmap = withContext(Dispatchers.IO) {
        val cleanPrompt = promptText.trim()
        if (cleanPrompt.isBlank()) {
            throw IllegalArgumentException("Shkruaj një ide për posterin.")
        }
        val styledPrompt =
            "Vibrant joyful 3D children's storybook celebration illustration, bright friendly pastel colors, cute educational theme, crisp composition, no disturbing elements: $cleanPrompt"

        val response = withTimeout(IMAGE_TIMEOUT_MS) {
            posterImageModel.generateContent(styledPrompt)
        }
        val imagePart = response.candidates.firstOrNull()
            ?.content?.parts
            ?.filterIsInstance<ImagePart>()
            ?.firstOrNull()

        imagePart?.image ?: throw IllegalStateException("Modeli nuk ktheu imazh. Provo një përshkrim tjetër.")
    }

    private companion object {
        const val TAG = "AiMediaRepository"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        const val TTS_TIMEOUT_MS = 30_000L
        const val IMAGE_TIMEOUT_MS = 60_000L

        val TRANSIENT_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }
}
