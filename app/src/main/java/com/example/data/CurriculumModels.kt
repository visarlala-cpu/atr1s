package com.example.data

import androidx.compose.ui.graphics.Color

data class RawSubject(
    val id: String,
    val emri: String,
    val emoji: String,
    val ngjyraHex: Long,
    val bgLightHex: Long,
    val pershkrimi: String,
    val periudhat: List<RawPeriod>
)

data class RawPeriod(
    val numri: Int,
    val titulli: String,
    val temat: List<List<String>>
)

data class Subject(
    val id: String,
    val emri: String,
    val emoji: String,
    val color: Color,
    val bgLight: Color,
    val pershkrimi: String,
    val periudhat: List<Period>
) {
    val totalLessons: Int get() = periudhat.sumOf { it.mesimet.size }
    val allLessons: List<Lesson> get() = periudhat.flatMap { it.mesimet }
}

data class Period(
    val numri: Int,
    val titulli: String,
    val mesimet: List<Lesson>
)

data class QuizQuestion(
    val pyetja: String,
    val alternativat: List<String>,
    val indeksSakte: Int,
    val shpjegimi: String
)

data class MatchPair(
    val left: String,
    val right: String
)

data class TrueFalseItem(
    val text: String,
    val isTrue: Boolean
)

data class GameData(
    val pairs: List<MatchPair>,
    val trueFalseItems: List<TrueFalseItem>,
    val steps: List<String>
)

data class TopicModule(
    val summary: List<String>,
    val task: String,
    val quiz: List<QuizQuestion>,
    val pairs: List<MatchPair>,
    val trueFalseItems: List<TrueFalseItem>,
    val steps: List<String>
)

data class Lesson(
    val id: String,
    val subjectId: String,
    val numriMesimit: Int,
    val periudhaNum: Int,
    val kapitulli: String,
    val titulli: String,
    val permbledhja: List<String>,
    val kuriozitet: String,
    val detyra: String,
    val kuizi: List<QuizQuestion>,
    val gameData: GameData
)

enum class MiniGameType(
    val id: String,
    val title: String,
    val emoji: String,
    val subtitle: String
) {
    SPEED_QUIZ("speed_quiz", "Gjej Përgjigjen", "⚡", "Sfido veten me pyetje të shpejta"),
    MATCH_PAIRS("match_pairs", "Lidh Çiftet", "🔗", "Bashko konceptet që lidhen"),
    TRUE_FALSE("true_false", "E Vërtetë / E Gabuar", "✅", "Vendos shpejt nëse është e saktë"),
    ORDER_STEPS("order_steps", "Rendit Hapat", "🧩", "Vendos hapat në radhën e duhur"),
    MEMORY_FLIP("memory_flip", "Kartat e Kujtesës", "🃏", "Kthe dhe gjej çiftet binjake")
}

enum class AssessmentKind(val label: String, val emoji: String) {
    CHAPTER_FINAL("Test Përfundimtar i Kapitullit", "📝"),
    PERIOD_TEST("Test i Periudhës", "🎓")
}

data class SubjectAssessment(
    val id: String,
    val subjectId: String,
    val periodNum: Int,
    val chapterTitle: String?,
    val kind: AssessmentKind,
    val title: String,
    val subtitle: String,
    val questions: List<QuizQuestion>
)

enum class TrophyCategory(val label: String, val emoji: String) {
    QUIZ("Kuize", "🎯"),
    GAME("Mini-Lojëra", "🎮"),
    MASTERY("Yje & Lëndë", "⭐")
}

data class Trophy(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String,
    val requirementLabel: String,
    val category: TrophyCategory,
    val tierLabel: String,
    val progressFraction: (totalStars: Int, completedLessonsCount: Int, quizzesCompleted: Int, gamesCompleted: Int, subjectsTouched: Int) -> Float,
    val progressText: (totalStars: Int, completedLessonsCount: Int, quizzesCompleted: Int, gamesCompleted: Int, subjectsTouched: Int) -> String,
    val isUnlocked: (totalStars: Int, completedLessonsCount: Int, quizzesCompleted: Int, gamesCompleted: Int, subjectsTouched: Int) -> Boolean
)
