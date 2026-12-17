package com.example.ui.screens

import androidx.compose.runtime.Composable
import com.example.ai.SmartTutorRepository
import com.example.audio.SoundManager
import com.example.data.Subject
import com.example.data.SubjectAssessment

@Composable
fun AssessmentPlayScreen(
    subject: Subject,
    assessment: SubjectAssessment,
    soundManager: SoundManager,
    tutorRepository: SmartTutorRepository? = null,
    autoReadQuestions: Boolean = false,
    onToggleAutoRead: (() -> Unit)? = null,
    onAnswerEvaluated: (questionIndex: Int, isCorrect: Boolean) -> Unit = { _, _ -> },
    onAssessmentCompleted: (starsEarned: Long) -> Unit,
    onBack: () -> Unit,
    onReturnToSubject: () -> Unit
) {
    QuizSessionView(
        subject = subject,
        sessionId = assessment.id,
        headerTitle = "${assessment.kind.emoji} ${assessment.title}",
        questions = assessment.questions,
        finishButtonLabel = "Kthehu te Lënda",
        bonusStarsAmount = 10L,
        soundManager = soundManager,
        tutorRepository = tutorRepository,
        autoReadQuestions = autoReadQuestions,
        onToggleAutoRead = onToggleAutoRead,
        onAnswerEvaluated = onAnswerEvaluated,
        onCompleted = onAssessmentCompleted,
        onBack = onBack,
        onFinish = onReturnToSubject
    )
}
