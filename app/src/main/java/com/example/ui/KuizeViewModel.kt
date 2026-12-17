package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiMediaRepository
import com.example.ai.SmartTutorRepository
import com.example.audio.SoundManager
import com.example.data.AlbaniaMapStop
import com.example.data.AppThemeStyle
import com.example.data.CurriculumRepository
import com.example.data.EcoQuizChallenge
import com.example.data.LeaderboardEntry
import com.example.data.MascotShopItem
import com.example.data.MiniGameType
import com.example.data.PetCareAction
import com.example.data.PlanetInfo
import com.example.data.SavedArtwork
import com.example.data.SavedTheaterScene
import com.example.data.StickerCatalog
import com.example.data.StickerItem
import com.example.data.StreakAndWeeklyHelper
import com.example.data.StudentExtrasState
import com.example.data.StudentPrefsStore
import com.example.data.StudentProfile
import com.example.data.StudentProgressRepository
import com.example.data.TimeEraStop
import com.example.data.TreasureIslandQuest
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AppScreen {
    data object Home : AppScreen
    data object ArenaHub : AppScreen
    data object ExploreHub : AppScreen
    data object Backpack : AppScreen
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
    data object AlbaniaMap : AppScreen
    data object ScienceLab : AppScreen
    data object PetGarden : AppScreen
    data object Leaderboard : AppScreen
    data object MusicPiano : AppScreen
    data object ArtDrawing : AppScreen
    data object MathRocket : AppScreen
    data object StickerShop : AppScreen
    data object WordGame : AppScreen
    data object TimeMachine : AppScreen
    data object Planetarium : AppScreen
    data object EcoCity : AppScreen
    data object FractionGeo : AppScreen
    data object TreasureIsland : AppScreen
    data object StoryTheater : AppScreen
    data object MistakeReview : AppScreen
    data object CreationGallery : AppScreen
    data object ParentDashboard : AppScreen
    data object Certificates : AppScreen
    data object DictationVoice : AppScreen
    data object CodingBlocks : AppScreen
    data object MathShop : AppScreen
    data object IllustratedDictionary : AppScreen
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

    private val leaderboardRetryTrigger = MutableSharedFlow<Unit>(replay = 1).apply {
        tryEmit(Unit)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = leaderboardRetryTrigger
        .flatMapLatest {
            repository.observeLeaderboard()
                .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { entries ->
                    UiState.Success(entries)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing leaderboard", rootError)
                    emit(UiState.Error(rootError.message ?: "Nuk u ngarkua renditja e klasës."))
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

    private val _revealedMysterySticker = MutableStateFlow<StickerItem?>(null)
    val revealedMysterySticker: StateFlow<StickerItem?> = _revealedMysterySticker.asStateFlow()

    private val _editingTheaterScene = MutableStateFlow<SavedTheaterScene?>(null)
    val editingTheaterScene: StateFlow<SavedTheaterScene?> = _editingTheaterScene.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.Default) {
            CurriculumRepository.totalLessonCount
        }
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, defaultStudentName)
        }
    }

    private var toolReturnScreen: AppScreen = AppScreen.Home

    fun currentTodayDate(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun retryConnection() {
        soundManager.playTap()
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, defaultStudentName)
            retryTrigger.tryEmit(Unit)
        }
    }

    fun navigateHome() {
        soundManager.playTap()
        toolReturnScreen = AppScreen.Home
        _currentScreen.value = AppScreen.Home
    }

    fun navigateArenaHub() {
        soundManager.playTap()
        toolReturnScreen = AppScreen.ArenaHub
        _currentScreen.value = AppScreen.ArenaHub
    }

    fun navigateExploreHub() {
        soundManager.playTap()
        toolReturnScreen = AppScreen.ExploreHub
        _currentScreen.value = AppScreen.ExploreHub
    }

    fun navigateBackpack() {
        soundManager.playTap()
        toolReturnScreen = AppScreen.Backpack
        _currentScreen.value = AppScreen.Backpack
    }

    fun openScreen(screen: AppScreen) {
        soundManager.playTap()
        if (screen is AppScreen.StoryTheater) {
            _editingTheaterScene.value = null
        }
        val current = _currentScreen.value
        when (screen) {
            is AppScreen.Home,
            is AppScreen.ArenaHub,
            is AppScreen.ExploreHub,
            is AppScreen.Backpack -> toolReturnScreen = screen
            else -> {
                if (current is AppScreen.Home ||
                    current is AppScreen.ArenaHub ||
                    current is AppScreen.ExploreHub ||
                    current is AppScreen.Backpack ||
                    current is AppScreen.SubjectDetail
                ) {
                    toolReturnScreen = current
                }
            }
        }
        _currentScreen.value = screen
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

    fun openAlbaniaMap() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.AlbaniaMap
    }

    fun openScienceLab() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.ScienceLab
    }

    fun openPetGarden() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.PetGarden
    }

    fun openLeaderboard() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.Leaderboard
    }

    fun retryLeaderboard() {
        soundManager.playTap()
        leaderboardRetryTrigger.tryEmit(Unit)
    }

    fun openMusicPiano() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.MusicPiano
    }

    fun openArtDrawing() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.ArtDrawing
    }

    fun openMathRocket() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.MathRocket
    }

    fun openStickerShop() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.StickerShop
    }

    fun openIllustratedDictionary() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.IllustratedDictionary
    }

    fun openWordGame() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.WordGame
    }

    fun openTimeMachine() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.TimeMachine
    }

    fun openPlanetarium() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.Planetarium
    }

    fun openEcoCity() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.EcoCity
    }

    fun openFractionGeo() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.FractionGeo
    }

    fun openTreasureIsland() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.TreasureIsland
    }

    fun openStoryTheater(scene: SavedTheaterScene? = null) {
        soundManager.playTap()
        _editingTheaterScene.value = scene
        _currentScreen.value = AppScreen.StoryTheater
    }

    fun openMistakeReview() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.MistakeReview
    }

    fun openCreationGallery() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.CreationGallery
    }

    fun openParentDashboard() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.ParentDashboard
    }

    fun openCertificates() {
        soundManager.playTap()
        _currentScreen.value = AppScreen.Certificates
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
            is AppScreen.ArenaHub -> AppScreen.Home
            is AppScreen.ExploreHub -> AppScreen.Home
            is AppScreen.Backpack -> AppScreen.Home
            is AppScreen.Trophies -> toolReturnScreen
            is AppScreen.Duel,
            is AppScreen.BlitzChallenge,
            is AppScreen.Flashcards,
            is AppScreen.MascotShop,
            is AppScreen.SmartTutor,
            is AppScreen.VideoStudio,
            is AppScreen.AlbaniaMap,
            is AppScreen.ScienceLab,
            is AppScreen.PetGarden,
            is AppScreen.Leaderboard,
            is AppScreen.MusicPiano,
            is AppScreen.ArtDrawing,
            is AppScreen.MathRocket,
            is AppScreen.StickerShop,
            is AppScreen.WordGame,
            is AppScreen.TimeMachine,
            is AppScreen.Planetarium,
            is AppScreen.EcoCity,
            is AppScreen.FractionGeo,
            is AppScreen.TreasureIsland,
            is AppScreen.StoryTheater,
            is AppScreen.MistakeReview,
            is AppScreen.CreationGallery,
            is AppScreen.ParentDashboard,
            is AppScreen.Certificates,
            is AppScreen.DictationVoice,
            is AppScreen.CodingBlocks,
            is AppScreen.MathShop,
            is AppScreen.IllustratedDictionary -> toolReturnScreen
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
            if (!lessonId.startsWith("test_")) {
                val today = currentTodayDate()
                val weekKey = StreakAndWeeklyHelper.currentWeekKey()
                prefsStore.markDailyQuestStep(currentUserId, today, "quiz")
                prefsStore.recordStudyActivity(currentUserId, today, weekKey, "quiz:$lessonId")
            }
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
            val isChestOrBonus = lessonId.startsWith("test_daily_chest") ||
                lessonId.startsWith("test_weekly_") ||
                lessonId.startsWith("test_mistake_") ||
                lessonId.startsWith("test_sticker_set_")
            if (!isChestOrBonus) {
                val today = currentTodayDate()
                val weekKey = StreakAndWeeklyHelper.currentWeekKey()
                prefsStore.markDailyQuestStep(currentUserId, today, "play")
                prefsStore.recordStudyActivity(currentUserId, today, weekKey, "game:$lessonId")
            }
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

    fun claimMapTreasure(stop: AlbaniaMapStop) {
        viewModelScope.launch {
            val today = currentTodayDate()
            val weekKey = StreakAndWeeklyHelper.currentWeekKey()
            prefsStore.markDailyQuestStep(currentUserId, today, "explore")
            val claimedNow = prefsStore.claimMapStop(currentUserId, stop.id)
            if (claimedNow) {
                prefsStore.recordStudyActivity(currentUserId, today, weekKey, "explore:map_${stop.id}")
                recordQuizCompletion("test_${stop.id}", stop.treasureStars)
                showToast("🎁 Urime! Hape thesarin e ${stop.city} (+${stop.treasureStars} ⭐)!")
            }
        }
    }

    fun recordScienceLabDiscovery(experimentId: String, starsEarned: Long) {
        viewModelScope.launch {
            prefsStore.markDailyQuestStep(currentUserId, currentTodayDate(), "explore")
            val newlySolved = prefsStore.markLabSolved(currentUserId, experimentId)
            if (newlySolved) {
                recordMiniGameCompletion("test_lab_$experimentId", starsEarned)
                showToast("🧪 Zbulim shkencor i shkëlqyer! +$starsEarned ⭐")
            }
        }
    }

    fun interactWithPet(action: PetCareAction) {
        viewModelScope.launch {
            prefsStore.markDailyQuestStep(currentUserId, currentTodayDate(), "play")
            val result = prefsStore.interactWithPet(currentUserId, action)
            val petName = extrasState.value.petName
            if (result.bonusStarsAwarded > 0L) {
                recordMiniGameCompletion("test_pet_care_bonus", result.bonusStarsAwarded)
                showToast("🐾 $petName është super i lumtur! +${result.bonusStarsAwarded} ⭐ bonus!")
            } else {
                val msg = when (action) {
                    PetCareAction.FEED -> "🍎 $petName u ushqye me kënaqësi! (+XP)"
                    PetCareAction.PLAY -> "⚽ $petName po argëtohet me topin! (+XP)"
                    PetCareAction.PET -> "💖 $petName të do shumë! (+XP)"
                }
                showToast(msg)
            }
        }
    }

    fun renamePet(newName: String) {
        viewModelScope.launch {
            prefsStore.renamePet(currentUserId, newName)
            showToast("🐾 Emri i shokut u ruajt!")
        }
    }

    fun selectCompanionFromGarden(item: MascotShopItem) {
        viewModelScope.launch {
            val totalStars = (profileState.value as? UiState.Success)?.data?.totalStars ?: 0L
            prefsStore.purchaseAndEquip(currentUserId, item, totalStars)
            showToast("${item.emoji} ${item.title} erdhi në kopsht!")
        }
    }

    fun recordPianoMelody(melodyId: String, starsEarned: Long) {
        if (starsEarned > 0L) {
            recordMiniGameCompletion("test_piano_$melodyId", starsEarned)
            showToast("🎹 Melodia u luajt saktë! +$starsEarned ⭐")
        }
    }

    fun recordArtworkDone(templateId: String, starsEarned: Long) {
        if (starsEarned > 0L) {
            recordMiniGameCompletion("test_art_$templateId", starsEarned)
            showToast("🎨 Pikturë e mrekullueshme! +$starsEarned ⭐")
        } else {
            showToast("🎨 Kryevepra u ruajt në kujtesë!")
        }
    }

    fun recordMathRocketFinish(starsEarned: Long) {
        if (starsEarned > 0L) {
            recordMiniGameCompletion("test_math_rocket", starsEarned)
        }
    }

    fun recordWordGameFinish(score: Int, starsEarned: Long) {
        viewModelScope.launch {
            prefsStore.recordWordGameScore(currentUserId, score)
        }
        recordMiniGameCompletion("test_word_game", starsEarned)
    }

    fun claimTimeEra(era: TimeEraStop) {
        viewModelScope.launch {
            val today = currentTodayDate()
            val weekKey = StreakAndWeeklyHelper.currentWeekKey()
            prefsStore.markDailyQuestStep(currentUserId, today, "explore")
            val claimedNow = prefsStore.claimTimeEra(currentUserId, era.id)
            if (claimedNow) {
                prefsStore.recordStudyActivity(currentUserId, today, weekKey, "explore:era_${era.id}")
                recordQuizCompletion("test_${era.id}", era.rewardStars)
                showToast("⏳ Epoka \"${era.title}\" u zbulua! +${era.rewardStars} ⭐")
            }
        }
    }

    fun recordPlanetQuizSolved(planet: PlanetInfo) {
        viewModelScope.launch {
            val today = currentTodayDate()
            val weekKey = StreakAndWeeklyHelper.currentWeekKey()
            prefsStore.markDailyQuestStep(currentUserId, today, "explore")
            val newlySolved = prefsStore.markPlanetExplored(currentUserId, planet.id)
            if (newlySolved) {
                prefsStore.recordStudyActivity(currentUserId, today, weekKey, "explore:planet_${planet.id}")
                recordQuizCompletion("test_planet_${planet.id}", planet.rewardStars)
                showToast("🌌 Zbulove planetin ${planet.name}! +${planet.rewardStars} ⭐")
            }
        }
    }

    fun placeEcoStructure(slotIndex: Int, structureId: String) {
        viewModelScope.launch {
            prefsStore.markDailyQuestStep(currentUserId, currentTodayDate(), "explore")
            prefsStore.setEcoCityPlacement(currentUserId, slotIndex, structureId)
        }
    }

    fun solveEcoQuiz(challenge: EcoQuizChallenge) {
        viewModelScope.launch {
            val today = currentTodayDate()
            val weekKey = StreakAndWeeklyHelper.currentWeekKey()
            prefsStore.markDailyQuestStep(currentUserId, today, "explore")
            val newlySolved = prefsStore.markEcoQuizSolved(currentUserId, challenge.id)
            if (newlySolved) {
                prefsStore.recordStudyActivity(currentUserId, today, weekKey, "explore:eco_${challenge.id}")
                recordQuizCompletion("test_${challenge.id}", challenge.rewardStars)
                showToast("🌿 Sfida ekologjike u fitua! +${challenge.rewardStars} ⭐")
            }
        }
    }

    fun recordFractionGeoSolved(score: Int, starsEarned: Long) {
        viewModelScope.launch {
            prefsStore.recordFractionGeoScore(currentUserId, score)
        }
        recordMiniGameCompletion("test_fraction_geo", starsEarned)
    }

    fun claimTreasureIsland(quest: TreasureIslandQuest) {
        viewModelScope.launch {
            val claimedNow = prefsStore.claimTreasureIsland(currentUserId, quest.id)
            if (claimedNow) {
                recordMiniGameCompletion("test_${quest.id}", quest.rewardStars)
                showToast("🧭 E gjete thesarin te ${quest.title}! +${quest.rewardStars} ⭐")
            }
        }
    }

    fun recordStoryTheaterPlay() {
        viewModelScope.launch {
            val count = prefsStore.incrementStoryTheaterCreations(currentUserId)
            recordMiniGameCompletion("test_story_theater_$count", 5L)
            showToast("🎭 Përralla u shfaq me sukses! +5 ⭐")
        }
    }

    fun claimDailyQuestChest() {
        val today = currentTodayDate()
        viewModelScope.launch {
            val claimed = prefsStore.claimDailyQuestChest(currentUserId, today)
            if (claimed) {
                recordMiniGameCompletion("test_daily_chest_$today", 12L)
                soundManager.playVictoryFanfare(highScore = true)
                showToast("🎁 Urime! Hape Arkën Ditore! +12 ⭐")
            }
        }
    }

    fun setAppTheme(style: AppThemeStyle) {
        viewModelScope.launch {
            prefsStore.setAppTheme(currentUserId, style.id)
            showToast("${style.emoji} Tema \"${style.title}\" u aktivizua!")
        }
    }

    fun claimWeeklyChallenge() {
        val weekKey = StreakAndWeeklyHelper.currentWeekKey()
        viewModelScope.launch {
            val claimed = prefsStore.claimWeeklyChallenge(currentUserId, weekKey)
            if (claimed) {
                recordMiniGameCompletion("test_weekly_$weekKey", 15L)
                soundManager.playVictoryFanfare(highScore = true)
                showToast("🏆 Urime! Fituat Sfidën e Javës! +15 ⭐")
            }
        }
    }

    fun recordQuizAnswer(prefix: String, sourceId: String, questionIndex: Int, isCorrect: Boolean) {
        val key = "$prefix:$sourceId:$questionIndex"
        viewModelScope.launch {
            if (isCorrect) {
                prefsStore.removeMistakeKey(currentUserId, key)
            } else {
                prefsStore.addMistakeKey(currentUserId, key)
            }
        }
    }

    fun solveMistakeQuestion(questionKey: String, bonusStars: Long) {
        viewModelScope.launch {
            prefsStore.removeMistakeKey(currentUserId, questionKey)
            recordQuizCompletion("test_mistake_${questionKey.hashCode().toUInt()}", bonusStars)
            showToast("🔄 Pyetja u zgjidh saktë! +$bonusStars ⭐")
        }
    }

    fun saveArtwork(artwork: SavedArtwork) {
        viewModelScope.launch {
            prefsStore.saveArtwork(currentUserId, artwork)
            showToast("🖼️ Piktura u ruajt në Galerinë tënde!")
        }
    }

    fun deleteArtwork(artworkId: String) {
        viewModelScope.launch {
            prefsStore.deleteArtwork(currentUserId, artworkId)
            showToast("Piktura u hoq nga galeria.")
        }
    }

    fun saveTheaterScene(scene: SavedTheaterScene) {
        viewModelScope.launch {
            prefsStore.saveTheaterScene(currentUserId, scene)
            showToast("🎭 Skena u ruajt te Galeria e Krijimeve!")
        }
    }

    fun deleteTheaterScene(sceneId: String) {
        viewModelScope.launch {
            prefsStore.deleteTheaterScene(currentUserId, sceneId)
            showToast("Skena u hoq nga galeria.")
        }
    }

    fun toggleAutoReadQuestions() {
        val next = !extrasState.value.autoReadQuestions
        soundManager.playTap()
        viewModelScope.launch {
            prefsStore.setAutoReadQuestions(currentUserId, next)
        }
        showToast(
            if (next) "🔊 Leximi automatik i pyetjeve u aktivizua!"
            else "🔇 Leximi automatik u çaktivizua."
        )
    }

    fun setDailyLessonGoal(goal: Int) {
        soundManager.playTap()
        viewModelScope.launch {
            prefsStore.setDailyLessonGoal(currentUserId, goal)
            showToast("🎯 Objektivi ditor u vendos: $goal mësime/ditë")
        }
    }

    fun recordCodingLevelCleared(levelId: String, starsEarned: Long) {
        viewModelScope.launch {
            val today = currentTodayDate()
            val weekKey = StreakAndWeeklyHelper.currentWeekKey()
            prefsStore.markDailyQuestStep(currentUserId, today, "explore")
            val newlyCleared = prefsStore.markCodingLevelCleared(currentUserId, levelId)
            if (newlyCleared) {
                prefsStore.recordStudyActivity(currentUserId, today, weekKey, "coding:$levelId")
                recordMiniGameCompletion("test_coding_$levelId", starsEarned)
                showToast("🧩 Niveli i kodimit u zgjidh! +$starsEarned ⭐")
            } else {
                showToast("🤖 Roboti e kreu saktë rrugën!")
            }
        }
    }

    fun recordMathShopSolved(starsEarned: Long) {
        viewModelScope.launch {
            val count = prefsStore.incrementMathShopSolved(currentUserId)
            recordMiniGameCompletion("test_math_shop_$count", starsEarned)
            showToast("🛒 Kusuri saktë! +$starsEarned ⭐")
        }
    }

    fun recordDictationSolved(starsEarned: Long) {
        viewModelScope.launch {
            val count = prefsStore.incrementDictationSolved(currentUserId)
            recordMiniGameCompletion("test_dictation_$count", starsEarned)
            showToast("🎙️ Bravo! Ushtrimi i zërit u vlerësua +$starsEarned ⭐")
        }
    }

    fun recordAiStoryQuestStars(starsEarned: Long) {
        recordQuizCompletion("test_ai_story_quest", starsEarned)
        showToast("📖 Përralla AI u kompletua! +$starsEarned ⭐")
    }

    fun recordAiMistakePracticeStars(starsEarned: Long) {
        recordQuizCompletion("test_ai_mistake_practice", starsEarned)
        showToast("🤖 Stërvitja AI mbi gabimet u krye! +$starsEarned ⭐")
    }

    fun resolveMistakeSamples(keys: Set<String>): List<Pair<String, String>> {
        return keys.sorted().take(4).mapNotNull { key ->
            val parts = key.split(":")
            if (parts.size != 3) return@mapNotNull null
            val kind = parts[0]
            val itemId = parts[1]
            val qIdx = parts[2].toIntOrNull() ?: return@mapNotNull null
            when (kind) {
                "quiz" -> {
                    val found = CurriculumRepository.findLesson(itemId) ?: return@mapNotNull null
                    val q = found.second.kuizi.getOrNull(qIdx) ?: return@mapNotNull null
                    found.first.emri to q.pyetja
                }
                "assess" -> {
                    val found = CurriculumRepository.findAssessment(itemId) ?: return@mapNotNull null
                    val q = found.second.questions.getOrNull(qIdx) ?: return@mapNotNull null
                    found.first.emri to q.pyetja
                }
                else -> null
            }
        }
    }

    fun buySticker(sticker: StickerItem) {
        val totalStars = (profileState.value as? UiState.Success)?.data?.totalStars ?: return
        viewModelScope.launch {
            val result = prefsStore.buySticker(currentUserId, sticker, totalStars)
            if (result.success) {
                if (result.alreadyOwned) {
                    soundManager.playTap()
                    showToast("${sticker.emoji} Ky stiker është tashmë në albumin tënd!")
                } else {
                    val completedSet = result.newlyCompletedSet
                    if (completedSet != null) {
                        recordMiniGameCompletion(
                            "test_sticker_set_${completedSet.id}",
                            StickerCatalog.SET_COMPLETION_BONUS
                        )
                        soundManager.playVictoryFanfare(highScore = true)
                        showToast(
                            "🎉 Kompletove setin \"${completedSet.title}\"! +${StickerCatalog.SET_COMPLETION_BONUS} ⭐ bonus!"
                        )
                    } else {
                        soundManager.playCelebration()
                        showToast("${sticker.emoji} \"${sticker.title}\" u shtua në album!")
                    }
                }
            } else {
                soundManager.playWrong()
                showToast("Të duhen ${sticker.costStars} ⭐ të lira për këtë stiker!")
            }
        }
    }

    fun openMysteryStickerPack() {
        val totalStars = (profileState.value as? UiState.Success)?.data?.totalStars ?: return
        viewModelScope.launch {
            val result = prefsStore.openMysteryStickerPack(currentUserId, totalStars)
            when {
                result.allCollected -> {
                    soundManager.playStarPop()
                    showToast("🏆 I ke mbledhur të gjithë ${StickerCatalog.stickers.size} stikerat!")
                }
                result.success && result.sticker != null -> {
                    _revealedMysterySticker.value = result.sticker
                    val completedSet = result.newlyCompletedSet
                    if (completedSet != null) {
                        recordMiniGameCompletion(
                            "test_sticker_set_${completedSet.id}",
                            StickerCatalog.SET_COMPLETION_BONUS
                        )
                        soundManager.playVictoryFanfare(highScore = true)
                        showToast(
                            "🎉 Seti \"${completedSet.title}\" u kompletua! +${StickerCatalog.SET_COMPLETION_BONUS} ⭐ bonus!"
                        )
                    } else {
                        soundManager.playVictoryFanfare(highScore = true)
                    }
                }
                else -> {
                    soundManager.playWrong()
                    showToast("Të duhen ${StickerCatalog.MYSTERY_PACK_COST} ⭐ të lira për Pakon Surprizë!")
                }
            }
        }
    }

    fun dismissMysterySticker() {
        soundManager.playTap()
        _revealedMysterySticker.value = null
    }

    fun toggleFavoriteSticker(sticker: StickerItem) {
        val isCurrentlyFav = extrasState.value.favoriteStickerId == sticker.id
        soundManager.playStarPop()
        viewModelScope.launch {
            prefsStore.setFavoriteSticker(currentUserId, sticker.id)
            showToast(
                if (isCurrentlyFav) "Stikeri favorit u hoq."
                else "${sticker.emoji} \"${sticker.title}\" u vendos si Stikeri yt Favorit!"
            )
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
