package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiMediaRepository
import com.example.ai.SmartTutorRepository
import com.example.audio.SoundManager
import com.example.data.CurriculumRepository
import com.example.data.MascotShopItem
import com.example.data.MiniGameType
import com.example.data.StudentExtrasState
import com.example.data.StudentPrefsStore
import com.example.data.StudentProfile
import com.example.data.StudentProgressRepository
import com.example.data.Trophy
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AppScreen {
    data object Home : AppScreen
    data object Trophies : AppScreen
    data class SubjectDetail(val subjectId: String) : AppScreen
    data class LessonDetail(val subjectId: String, val lessonId: String) : AppScreen
    data class QuizPlay(val subjectId: String, val lessonId: String) : AppScreen
    data class AssessmentPlay(val subjectId: String, val assessmentId: String) : AppScreen
    data object Duel : AppScreen
    data object BlitzChallenge : AppScreen
    data object Flashcards : AppScreen
    data object MascotShop : AppScreen
    data object SmartTutor : AppScreen
    data object VideoStudio : AppScreen
    data class MiniGamePlay(
        val subjectId: String,
        val lessonId: String,
        val gameType: MiniGameType
    ) : AppScreen
}

class KuizeViewModel(
    private val repository: StudentProgressRepository,
    private val prefsStore: StudentPrefsStore,
    private val currentUserId: String,
    private val defaultStudentName: String
) : ViewModel() {

    val soundManager = SoundManager()
    val smartTutorRepository = SmartTutorRepository()
    val aiMediaRepository = AiMediaRepository()

    val extrasState: StateFlow<StudentExtrasState> = prefsStore
        .observeExtras(currentUserId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StudentExtrasState()
        )

    private val retryTrigger = MutableSharedFlow<Unit>(replay = 1).apply {
        tryEmit(Unit)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val profileState: StateFlow<UiState<StudentProfile>> = retryTrigger
        .flatMapLatest {
            repository.observeProfile(currentUserId)
                .map<StudentProfile?, UiState<StudentProfile>> { profile ->
                    val resolved = profile ?: StudentProfile(
                        id = currentUserId,
                        userId = currentUserId,
                        studentName = defaultStudentName.trim().ifBlank { "Atris" }.take(30)
                    )
                    UiState.Success(resolved)
                }
                .onEach { state ->
                    if (state is UiState.Success) {
                        soundManager.enabled = state.data.soundEnabled
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing student profile", rootError)
                    val friendlyMsg = when (firestoreError?.code) {
                        FirebaseFirestoreException.Code.UNAVAILABLE,
                        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                            "Lidhja me serverin dështoi. Kontrollo internetin dhe provo përsëri."
                        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                            "Sesioni ka skaduar ose nuk ke leje. Dil dhe hyr përsëri me Google."
                        else -> rootError.message ?: "Nuk u ngarkua profili i nxënësit."
                    }
                    emit(UiState.Error(friendlyMsg))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedPeriod = MutableStateFlow<Int?>(null)
    val selectedPeriod: StateFlow<Int?> = _selectedPeriod.asStateFlow()

    private val _showProfileDialog = MutableStateFlow(false)
    val showProfileDialog: StateFlow<Boolean> = _showProfileDialog.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _pendingUnlockedBadges = MutableStateFlow<List<Trophy>>(emptyList())
    val pendingUnlockedBadges: StateFlow<List<Trophy>> = _pendingUnlockedBadges.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.Default) {
            CurriculumRepository.totalLessonCount
        }
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, defaultStudentName)
        }
    }

    fun retryConnection() {
        soundManager.playTap()
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, defaultStudentName)
            retryTrigger.tryEmit(Unit)
        }
    }

    fun navigateHome() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.Home
    }

    fun navigateTrophies() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.Trophies
    }

    fun openSubject(subjectId: String) {
        soundManager.playTap()
        _searchQuery.value = ""
        _selectedPeriod.value = null
        _currentScreen.value = AppScreen.SubjectDetail(subjectId)
    }

    fun openLesson(subjectId: String, lessonId: String) {
        soundManager.playTap()
        _currentScreen.value = AppScreen.LessonDetail(subjectId, lessonId)
    }

    fun openQuiz(subjectId: String, lessonId: String) {
        soundManager.playTap()
        _currentScreen.value = AppScreen.QuizPlay(subjectId, lessonId)
    }

    fun openAssessment(subjectId: String, assessmentId: String) {
        soundManager.playTap()
        _currentScreen.value = AppScreen.AssessmentPlay(subjectId, assessmentId)
    }

    fun openDuel() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.Duel
    }

    fun openBlitz() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.BlitzChallenge
    }

    fun openFlashcards() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.Flashcards
    }

    fun openMascotShop() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.MascotShop
    }

    fun openSmartTutor() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.SmartTutor
    }

    fun openVideoStudio() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.VideoStudio
    }

    fun openMiniGame(subjectId: String, lessonId: String, gameType: MiniGameType) {
        soundManager.playTap()
        _currentScreen.value = AppScreen.MiniGamePlay(subjectId, lessonId, gameType)
    }

    fun navigateBack() {
        soundManager.playTap()
        _currentScreen.value = when (val screen = _currentScreen.value) {
            is AppScreen.QuizPlay -> AppScreen.LessonDetail(screen.subjectId, screen.lessonId)
            is AppScreen.AssessmentPlay -> AppScreen.SubjectDetail(screen.subjectId)
            is AppScreen.MiniGamePlay -> AppScreen.LessonDetail(screen.subjectId, screen.lessonId)
            is AppScreen.LessonDetail -> AppScreen.SubjectDetail(screen.subjectId)
            is AppScreen.SubjectDetail -> AppScreen.Home
            is AppScreen.Trophies -> AppScreen.Home
            is AppScreen.Duel -> AppScreen.Home
            is AppScreen.BlitzChallenge -> AppScreen.Home
            is AppScreen.Flashcards -> AppScreen.Home
            is AppScreen.MascotShop -> AppScreen.Home
            is AppScreen.SmartTutor -> AppScreen.Home
            is AppScreen.VideoStudio -> AppScreen.Home
            is AppScreen.Home -> AppScreen.Home
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedPeriod(period: Int?) {
        soundManager.playTap()
        _selectedPeriod.value = period
    }

    fun openProfileDialog() {
        soundManager.playTap()
        _showProfileDialog.value = true
    }

    fun closeProfileDialog() {
        _showProfileDialog.value = false
    }

    fun toggleSound() {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        val nextEnabled = !current.soundEnabled
        soundManager.enabled = nextEnabled
        if (nextEnabled) soundManager.playTap()
        viewModelScope.launch {
            val result = repository.updateProfileSettings(
                userId = currentUserId,
                studentName = current.studentName,
                avatarEmoji = current.avatarEmoji,
                soundEnabled = nextEnabled
            )
            if (result.isSuccess) {
                showToast(if (nextEnabled) "Zëri u aktivizua!" else "Zëri u çaktivizua.")
            }
        }
    }

    fun saveProfile(name: String, avatarEmoji: String) {
        val current = (profileState.value as? UiState.Success)?.data
        val soundEnabled = current?.soundEnabled ?: true
        viewModelScope.launch {
            val result = repository.updateProfileSettings(
                userId = currentUserId,
                studentName = name,
                avatarEmoji = avatarEmoji,
                soundEnabled = soundEnabled
            )
            if (result.isSuccess) {
                _showProfileDialog.value = false
                soundManager.playCorrect()
                showToast("Profili u ruajt me sukses!")
            } else {
                showToast("Nuk u ruajt profili. Provo përsëri.")
            }
        }
    }

    fun recordQuizCompletion(lessonId: String, starsEarned: Long) {
        queueNewlyUnlockedBadges(
            lessonId = lessonId,
            starsEarned = starsEarned,
            isQuiz = true,
            isGame = false
        )
        viewModelScope.launch {
            val result = repository.recordProgress(
                userId = currentUserId,
                starsEarned = starsEarned,
                lessonId = lessonId,
                isQuiz = true,
                isGame = false
            )
            if (result.isFailure) {
                showToast("Progresi u ruajt lokalisht në pritje të rrjetit.")
            }
        }
    }

    fun recordMiniGameCompletion(lessonId: String, starsEarned: Long) {
        queueNewlyUnlockedBadges(
            lessonId = lessonId,
            starsEarned = starsEarned,
            isQuiz = false,
            isGame = true
        )
        viewModelScope.launch {
            val result = repository.recordProgress(
                userId = currentUserId,
                starsEarned = starsEarned,
                lessonId = lessonId,
                isQuiz = false,
                isGame = true
            )
            if (result.isFailure) {
                showToast("Progresi u ruajt lokalisht në pritje të rrjetit.")
            }
        }
    }

    fun recordAssessmentCompletion(assessmentId: String, starsEarned: Long) {
        recordQuizCompletion(lessonId = assessmentId, starsEarned = starsEarned)
    }

    private fun queueNewlyUnlockedBadges(
        lessonId: String,
        starsEarned: Long,
        isQuiz: Boolean,
        isGame: Boolean
    ) {
        val prev = (profileState.value as? UiState.Success)?.data ?: return
        val prevLessonsCount = prev.completedLessonIds.toSet().count { !CurriculumRepository.isAssessmentId(it) }
        val prevSubjects = subjectsTouchedCount(prev.completedLessonIds)
        val prevUnlockedIds = CurriculumRepository.trophies
            .filter {
                it.isUnlocked(
                    prev.totalStars.toInt(),
                    prevLessonsCount,
                    prev.quizzesCompleted.toInt(),
                    prev.gamesCompleted.toInt(),
                    prevSubjects
                )
            }
            .map { it.id }
            .toSet()

        val nextLessonsList = (prev.completedLessonIds + lessonId).distinct()
        val nextLessonsCount = nextLessonsList.count { !CurriculumRepository.isAssessmentId(it) }
        val nextStars = (prev.totalStars + starsEarned).toInt()
        val nextQuizzes = (prev.quizzesCompleted + if (isQuiz) 1L else 0L).toInt()
        val nextGames = (prev.gamesCompleted + if (isGame) 1L else 0L).toInt()
        val nextSubjects = subjectsTouchedCount(nextLessonsList)

        val newlyUnlocked = CurriculumRepository.trophies.filter { trophy ->
            trophy.id !in prevUnlockedIds && trophy.isUnlocked(
                nextStars,
                nextLessonsCount,
                nextQuizzes,
                nextGames,
                nextSubjects
            )
        }
        if (newlyUnlocked.isNotEmpty()) {
            val existingIds = _pendingUnlockedBadges.value.map { it.id }.toSet()
            val toAppend = newlyUnlocked.filter { it.id !in existingIds }
            if (toAppend.isNotEmpty()) {
                _pendingUnlockedBadges.value = _pendingUnlockedBadges.value + toAppend
            }
        }
    }

    fun dismissNextUnlockedBadge() {
        soundManager.playTap()
        val current = _pendingUnlockedBadges.value
        if (current.isNotEmpty()) {
            _pendingUnlockedBadges.value = current.drop(1)
        }
    }

    fun clearAllUnlockedBadges() {
        _pendingUnlockedBadges.value = emptyList()
    }

    fun buyOrEquipShopItem(item: MascotShopItem) {
        val totalStars = (profileState.value as? UiState.Success)?.data?.totalStars ?: return
        viewModelScope.launch {
            val wasUnlocked = item.id in extrasState.value.unlockedItemIds
            val ok = prefsStore.purchaseAndEquip(currentUserId, item, totalStars)
            if (ok) {
                if (wasUnlocked) {
                    soundManager.playTap()
                    showToast("${item.emoji} \"${item.title}\" u vesh!")
                } else {
                    soundManager.playCelebration()
                    showToast("🎉 Urime! Bleve dhe veshe \"${item.title}\"!")
                }
            } else {
                soundManager.playWrong()
                showToast("Nuk ke mjaftueshëm yje të lira për këtë artikull.")
            }
        }
    }

    fun unequipShopItem(item: MascotShopItem) {
        viewModelScope.launch {
            prefsStore.toggleEquip(currentUserId, item)
        }
    }

    fun recordBlitzFinish(score: Int, starsEarned: Long) {
        viewModelScope.launch {
            prefsStore.recordBlitzScore(currentUserId, score)
        }
        recordMiniGameCompletion("test_blitz_60s", starsEarned)
    }

    fun recordDuelFinish(starsEarned: Long) {
        recordMiniGameCompletion("test_duel_2p", starsEarned)
    }

    fun recordFlashcardFinish(deckId: String, starsEarned: Long) {
        recordMiniGameCompletion("test_$deckId", starsEarned)
    }

    fun recordSmartTutorQuiz(starsEarned: Long) {
        recordQuizCompletion("test_ai_practice", starsEarned)
    }

    fun recordVideoCheckpointStars(starsEarned: Long) {
        if (starsEarned > 0L) {
            recordQuizCompletion("test_video_checkpoint", starsEarned)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            val result = repository.resetProgress(currentUserId)
            if (result.isSuccess) {
                prefsStore.resetExtras(currentUserId)
                _pendingUnlockedBadges.value = emptyList()
                _showProfileDialog.value = false
                showToast("Pikët dhe progresi u rifilluan.")
            } else {
                showToast("Gabim gjatë rifillimit të pikëve.")
            }
        }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun subjectsTouchedCount(completedLessonIds: List<String>): Int {
        val set = completedLessonIds.toSet()
        return CurriculumRepository.subjects.count { subj ->
            subj.allLessons.any { it.id in set } ||
                CurriculumRepository.assessments.any { it.subjectId == subj.id && it.id in set }
        }
    }

    private companion object {
        const val TAG = "KuizeViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
