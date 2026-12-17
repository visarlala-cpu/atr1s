package com.example.ai

import android.util.Log
import com.example.data.QuizQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class TutorChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)

data class InteractiveStoryQuest(
    val title: String,
    val storyText: String,
    val moralLesson: String,
    val questions: List<QuizQuestion>
)

class SmartTutorRepository {

    private val tutorSystemInstruction = content {
        text(
            "Ti je një mësues i dashur, i durueshëm dhe inkurajues për nxënësit e klasës së 4-t (9–10 vjeç) në Shqipëri. " +
                "Shpjego gjërat në gjuhën shqipe të pastër, me fjali të thjeshta, shembuj konkretë nga jeta e përditshme dhe hapa të qartë 1-2-3. " +
                "Kur nxënësi gabon një pyetje, jep një sugjerim hap pas hapi dhe trego arsyen pse përgjigjja e saktë funksionon."
        )
    }

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = tutorSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTextModel by lazy {
        createTextModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackTextModel by lazy {
        createTextModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val practiceQuizSchema = Schema.obj(
        properties = mapOf(
            "topicTitle" to Schema.string(description = "Titulli i shkurtër i ushtrimit në shqip"),
            "questions" to Schema.array(
                description = "Lista me 3 pyetje praktike për klasën e 4-t",
                items = Schema.obj(
                    properties = mapOf(
                        "pyetja" to Schema.string(description = "Teksti i pyetjes në shqip"),
                        "alternativat" to Schema.array(
                            items = Schema.string(),
                            description = "Ekzaktësisht 4 alternativa përgjigjeje në shqip"
                        ),
                        "indeksSakte" to Schema.integer(description = "Indeksi nga 0 deri në 3 i përgjigjes së saktë"),
                        "shpjegimi" to Schema.string(description = "Shpjegim i shkurtër e i qartë për fëmijë")
                    )
                )
            )
        )
    )

    private fun createQuizJsonModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = tutorSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = practiceQuizSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryQuizModel by lazy {
        createQuizJsonModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackQuizModel by lazy {
        createQuizJsonModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val interactiveStorySchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Titulli tërheqës i përrallës në shqip"),
            "storyText" to Schema.string(description = "Përrallë edukative prej 2-3 paragrafësh të shkurtër në shqip për fëmijë 9-10 vjeç"),
            "moralLesson" to Schema.string(description = "Mesazhi ose njohuria kryesore në 1 fjali"),
            "questions" to Schema.array(
                description = "2 pyetje të kuptimit rreth përrallës",
                items = Schema.obj(
                    properties = mapOf(
                        "pyetja" to Schema.string(),
                        "alternativat" to Schema.array(items = Schema.string()),
                        "indeksSakte" to Schema.integer(),
                        "shpjegimi" to Schema.string()
                    )
                )
            )
        )
    )

    private val primaryStoryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            systemInstruction = tutorSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = interactiveStorySchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            }
        )
    }

    private val fallbackStoryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            systemInstruction = tutorSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = interactiveStorySchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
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
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTutorChat(
        history: List<TutorChatMessage>,
        userMessage: String,
        subjectFocus: String,
        onPartialUpdate: (String) -> Unit
    ): String {
        val chatHistory: List<Content> = history
            .takeLast(8)
            .map { msg ->
                content(if (msg.isUser) "user" else "model") { text(msg.text) }
            }
        val contextualPrompt = if (subjectFocus.isBlank()) {
            userMessage
        } else {
            "[Lënda e zgjedhur: $subjectFocus]\nNxënësi pyet: $userMessage"
        }
        val reply = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(contextualPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialUpdate(accumulated.toString())
                }
            }
            accumulated.toString()
        }
        if (reply.isBlank()) {
            throw IllegalStateException("Asistenti nuk ktheu përgjigje. Provo përsëri.")
        }
        return reply
    }

    suspend fun streamQuestionHint(
        subjectName: String,
        questionText: String,
        options: List<String>,
        wrongChoiceText: String?,
        correctAnswerText: String,
        onPartialUpdate: (String) -> Unit
    ): String {
        val prompt = buildString {
            appendLine("Lënda: $subjectName (Klasa 4).")
            appendLine("Pyetja: $questionText")
            appendLine("Alternativat: ${options.joinToString(" | ")}")
            if (!wrongChoiceText.isNullOrBlank()) {
                appendLine("Nxënësi zgjodhi gabimisht: \"$wrongChoiceText\". Përgjigjja e saktë është: \"$correctAnswerText\".")
                appendLine("Shpjego në 3 hapa të shkurtër e të thjeshtë për një fëmijë pse \"$correctAnswerText\" është e saktë dhe si ta gjejë lehtë herën tjetër.")
            } else {
                appendLine("Nxënësi kërkon një ndihmë të shpejtë pa ia zbuluar menjëherë fjalën e fundit nëse është e mundur, me 2-3 hapa të thjeshtë arsyetimi.")
            }
        }
        val hintText = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialUpdate(accumulated.toString())
                }
            }
            accumulated.toString()
        }
        if (hintText.isBlank()) {
            throw IllegalStateException("Nuk u gjenerua shpjegimi.")
        }
        return hintText
    }

    suspend fun generateCustomPracticeQuiz(
        subjectName: String,
        topicFocus: String
    ): Pair<String, List<QuizQuestion>> {
        val cleanTopic = topicFocus.trim().ifBlank { "Përsëritje e përgjithshme" }
        val prompt = "Gjenero ekzaktësisht 3 pyetje praktike të reja dhe argëtuese për klasën e 4-t në lëndën \"$subjectName\", " +
            "për temën: \"$cleanTopic\". Çdo pyetje të ketë 4 alternativa të qarta, indeksSakte nga 0 në 3, dhe shpjegim të thjeshtë."

        val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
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
            throw IllegalStateException("Nuk u gjeneruan ushtrimet shtesë.")
        }

        val root = JSONObject(jsonString)
        val title = root.optString("topicTitle", "$subjectName • $cleanTopic")
        val arr = root.getJSONArray("questions")
        val parsed = (0 until arr.length()).mapNotNull { i ->
            val item = arr.getJSONObject(i)
            val pyetja = item.optString("pyetja").trim()
            val altArr = item.optJSONArray("alternativat") ?: return@mapNotNull null
            val alternativat = (0 until altArr.length()).map { altArr.getString(it) }
            if (pyetja.isEmpty() || alternativat.size < 2) return@mapNotNull null
            val idx = item.optInt("indeksSakte", 0).coerceIn(0, alternativat.lastIndex)
            val shpjegimi = item.optString("shpjegimi", "Bravo për përpjekjen!").trim()
            QuizQuestion(
                pyetja = pyetja,
                alternativat = alternativat,
                indeksSakte = idx,
                shpjegimi = shpjegimi
            )
        }
        if (parsed.isEmpty()) {
            throw IllegalStateException("Ushtrimet e gjeneruara nuk ishin të vlefshme. Provo përsëri.")
        }
        return title to parsed
    }

    suspend fun generateMistakeBasedPractice(
        mistakeSamples: List<Pair<String, String>>
    ): Pair<String, List<QuizQuestion>> {
        val summary = mistakeSamples.take(4).joinToString("; ") { (subj, q) ->
            "[$subj] $q"
        }.ifBlank { "Matematikë dhe Gjuhë Shqipe Klasa 4" }
        val prompt = "Nxënësi i klasës së 4-t gaboi këto pyetje: $summary. " +
            "Gjenero ekzaktësisht 3 pyetje TË REJA të ngjashme për t'u ushtruar mbi këto koncepte (pa kopjuar të njëjtat numra/fjalë), " +
            "me nga 4 alternativa, indeksSakte 0..3 dhe shpjegim inkurajues në shqip."

        val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("Nuk u gjeneruan ushtrimet e reja.")
        }

        val root = JSONObject(jsonString)
        val title = root.optString("topicTitle", "Ushtrime AI mbi Gabimet")
        val arr = root.getJSONArray("questions")
        val parsed = (0 until arr.length()).mapNotNull { i ->
            val item = arr.getJSONObject(i)
            val pyetja = item.optString("pyetja").trim()
            val altArr = item.optJSONArray("alternativat") ?: return@mapNotNull null
            val alternativat = (0 until altArr.length()).map { altArr.getString(it) }
            if (pyetja.isEmpty() || alternativat.size < 2) return@mapNotNull null
            val idx = item.optInt("indeksSakte", 0).coerceIn(0, alternativat.lastIndex)
            val shpjegimi = item.optString("shpjegimi", "Bravo!").trim()
            QuizQuestion(pyetja, alternativat, idx, shpjegimi)
        }
        if (parsed.isEmpty()) {
            throw IllegalStateException("Ushtrimet nuk u lexuan dot. Provo përsëri.")
        }
        return title to parsed
    }

    suspend fun generateInteractiveStory(
        subjectName: String,
        heroOrTheme: String
    ): InteractiveStoryQuest {
        val cleanTheme = heroOrTheme.trim().ifBlank { "Një aventurë në klasën e 4-t" }
        val prompt = "Krijo një përrallë të shkurtër edukative dhe argëtuese në gjuhën shqipe për nxënës të klasës së 4-t " +
            "që lidhet me lëndën \"$subjectName\" dhe temën/personazhin: \"$cleanTheme\". " +
            "Shto ekzaktësisht 2 pyetje të kuptimit me 4 alternativa secila."

        val jsonString = runWithFallback(primaryStoryModel, fallbackStoryModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("Nuk u gjenerua përralla.")
        }
        val root = JSONObject(jsonString)
        val title = root.optString("title", "Aventura e Diturisë")
        val storyText = root.optString("storyText").trim()
        val moral = root.optString("moralLesson", "Dituria është thesari më i bukur!")
        val arr = root.optJSONArray("questions")
        val parsedQuestions = if (arr != null) {
            (0 until arr.length()).mapNotNull { i ->
                val item = arr.getJSONObject(i)
                val pyetja = item.optString("pyetja").trim()
                val altArr = item.optJSONArray("alternativat") ?: return@mapNotNull null
                val alts = (0 until altArr.length()).map { altArr.getString(it) }
                if (pyetja.isEmpty() || alts.size < 2) return@mapNotNull null
                val idx = item.optInt("indeksSakte", 0).coerceIn(0, alts.lastIndex)
                val shpj = item.optString("shpjegimi", "Të lumtë!").trim()
                QuizQuestion(pyetja, alts, idx, shpj)
            }
        } else emptyList()

        if (storyText.isEmpty() || parsedQuestions.isEmpty()) {
            throw IllegalStateException("Përralla nuk ishte e plotë. Provo përsëri.")
        }
        return InteractiveStoryQuest(title, storyText, moral, parsedQuestions)
    }

    private companion object {
        const val TAG = "SmartTutorRepository"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L

        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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
