package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.CurriculumRepository
import com.example.data.MiniGameType
import com.example.data.StudentProfile
import com.example.data.StudentProgressRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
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
    data class MiniGamePlay(
        val subjectId: String,
        val lessonId: String,
        val gameType: MiniGameType
    ) : AppScreen
}

class KuizeViewModel(
    private val repository: StudentProgressRepository,
    private val currentUserId: String,
    private val defaultStudentName: String
) : ViewModel() {

    val soundManager = SoundManager()

    val profileState: StateFlow<UiState<StudentProfile>> = repository.observeProfile(currentUserId)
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
            emit(UiState.Error(rootError.message ?: "Nuk u ngarkua profili i nxënësit."))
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

    init {
        viewModelScope.launch(Dispatchers.Default) {
            CurriculumRepository.totalLessonCount
        }
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, defaultStudentName)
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

    fun openMiniGame(subjectId: String, lessonId: String, gameType: MiniGameType) {
        soundManager.playTap()
        _currentScreen.value = AppScreen.MiniGamePlay(subjectId, lessonId, gameType)
    }

    fun navigateBack() {
        soundManager.playTap()
        _currentScreen.value = when (val screen = _currentScreen.value) {
            is AppScreen.QuizPlay -> AppScreen.LessonDetail(screen.subjectId, screen.lessonId)
            is AppScreen.MiniGamePlay -> AppScreen.LessonDetail(screen.subjectId, screen.lessonId)
            is AppScreen.LessonDetail -> AppScreen.SubjectDetail(screen.subjectId)
            is AppScreen.SubjectDetail -> AppScreen.Home
            is AppScreen.Trophies -> AppScreen.Home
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

    fun resetProgress() {
        viewModelScope.launch {
            val result = repository.resetProgress(currentUserId)
            if (result.isSuccess) {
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
            subj.allLessons.any { it.id in set }
        }
    }

    private companion object {
        const val TAG = "KuizeViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
