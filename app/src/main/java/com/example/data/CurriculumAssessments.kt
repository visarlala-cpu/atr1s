package com.example.data

internal fun buildAllAssessments(
    subjects: List<Subject>,
    optionShuffler: (QuizQuestion, String) -> QuizQuestion
): List<SubjectAssessment> {
    val result = mutableListOf<SubjectAssessment>()

    for (subject in subjects) {
        for (period in subject.periudhat) {
            val chapters = period.mesimet.groupBy { it.kapitulli }.entries.toList()
            chapters.forEachIndexed { chapterIndex, (chapterTitle, lessonsInChapter) ->
                val assessmentId = "test_chapter_${subject.id}_p${period.numri}_c${chapterIndex + 1}"
                val targetCount = (lessonsInChapter.size * 2).coerceIn(5, 10)
                val questions = sampleQuestionsFromLessons(
                    lessons = lessonsInChapter,
                    targetCount = targetCount,
                    assessmentId = assessmentId,
                    optionShuffler = optionShuffler
                )
                result += SubjectAssessment(
                    id = assessmentId,
                    subjectId = subject.id,
                    periodNum = period.numri,
                    chapterTitle = chapterTitle,
                    kind = AssessmentKind.CHAPTER_FINAL,
                    title = "Test Përfundimtar • $chapterTitle",
                    subtitle = "${lessonsInChapter.size} mësime • ${questions.size} pyetje kontrolli",
                    questions = questions
                )
            }

            val periodAssessmentId = "test_period_${subject.id}_p${period.numri}"
            val periodTargetCount = period.mesimet.size.coerceIn(8, 15)
            val periodQuestions = sampleQuestionsFromLessons(
                lessons = period.mesimet,
                targetCount = periodTargetCount,
                assessmentId = periodAssessmentId,
                optionShuffler = optionShuffler
            )
            result += SubjectAssessment(
                id = periodAssessmentId,
                subjectId = subject.id,
                periodNum = period.numri,
                chapterTitle = null,
                kind = AssessmentKind.PERIOD_TEST,
                title = "Testi i Periudhës ${period.numri} • ${subject.emri}",
                subtitle = "${period.titulli} • ${periodQuestions.size} pyetje përmbledhëse",
                questions = periodQuestions
            )
        }
    }

    return result
}

private fun sampleQuestionsFromLessons(
    lessons: List<Lesson>,
    targetCount: Int,
    assessmentId: String,
    optionShuffler: (QuizQuestion, String) -> QuizQuestion
): List<QuizQuestion> {
    if (lessons.isEmpty()) return emptyList()
    val maxQuestionsPerLesson = lessons.maxOfOrNull { it.kuizi.size } ?: 0
    val seenTexts = HashSet<String>()
    val picked = mutableListOf<QuizQuestion>()

    for (qIdx in 0 until maxQuestionsPerLesson) {
        for (lesson in lessons) {
            val candidate = lesson.kuizi.getOrNull(qIdx) ?: continue
            if (seenTexts.add(candidate.pyetja)) {
                picked += optionShuffler(candidate, "${assessmentId}_q${picked.size}")
                if (picked.size >= targetCount) return picked
            }
        }
    }

    return picked
}
