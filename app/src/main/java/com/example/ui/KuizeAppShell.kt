package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppThemeStyle
import com.example.data.CurriculumRepository
import com.example.data.StudentExtrasState
import com.example.data.StudentProfile
import com.example.ui.auth.signOutUser
import com.example.ui.components.BadgeUnlockedDialog
import com.example.ui.components.FlyingStarsOverlay
import com.example.ui.components.ProfileDialog
import com.example.ui.screens.AlbaniaQuestMapScreen
import com.example.ui.screens.ArenaHubScreen
import com.example.ui.screens.ArtDrawingScreen
import com.example.ui.screens.AssessmentPlayScreen
import com.example.ui.screens.BlitzChallengeScreen
import com.example.ui.screens.CertificatesScreen
import com.example.ui.screens.CodingBlocksScreen
import com.example.ui.screens.CreationGalleryScreen
import com.example.ui.screens.DictationAndVoiceScreen
import com.example.ui.screens.DuelScreen
import com.example.ui.screens.EcoCityScreen
import com.example.ui.screens.ExploreHubScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.FractionGeoScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IllustratedDictionaryScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.MascotShopScreen
import com.example.ui.screens.MathRocketScreen
import com.example.ui.screens.MathShopCashierScreen
import com.example.ui.screens.MiniGamePlayScreen
import com.example.ui.screens.MistakeReviewScreen
import com.example.ui.screens.MusicPianoScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.PetGardenScreen
import com.example.ui.screens.PlanetariumScreen
import com.example.ui.screens.QuizPlayScreen
import com.example.ui.screens.ScienceLabScreen
import com.example.ui.screens.SmartTutorScreen
import com.example.ui.screens.StickerShopScreen
import com.example.ui.screens.StoryTheaterScreen
import com.example.ui.screens.StudentBackpackScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.TimeMachineScreen
import com.example.ui.screens.TreasureIslandScreen
import com.example.ui.screens.TrophiesScreen
import com.example.ui.screens.VideoQuizStudioScreen
import com.example.ui.screens.WordGameScreen
import com.example.ui.theme.KuizeKlasa4Theme
import kotlinx.coroutines.delay

@Composable
fun AuthenticatedKuizeShell(viewModel: KuizeViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val extrasState by viewModel.extrasState.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedPeriod by viewModel.selectedPeriod.collectAsStateWithLifecycle()
    val showProfileDialog by viewModel.showProfileDialog.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val pendingUnlockedBadges by viewModel.pendingUnlockedBadges.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2600L)
            viewModel.clearToast()
        }
    }

    val activeTheme = AppThemeStyle.fromId(extrasState.appThemeId)
    KuizeKlasa4Theme(themeStyle = activeTheme) {
        when (val state = profileState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Po ngarkohen mësimet dhe yjet...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "⚠️", fontSize = 40.sp)
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(onClick = { viewModel.retryConnection() }) {
                            Text("Provo përsëri")
                        }
                        OutlinedButton(
                            onClick = {
                                signOutUser(credentialManager = credentialManager, scope = scope)
                            }
                        ) {
                            Text(stringResource(R.string.sign_out_label))
                        }
                    }
                }
            }

            is UiState.Success -> {
                val profile = state.data
                MainAdaptiveContent(
                    profile = profile,
                    extras = extrasState,
                    currentScreen = currentScreen,
                    searchQuery = searchQuery,
                    selectedPeriod = selectedPeriod,
                    toastMessage = toastMessage,
                    viewModel = viewModel
                )

                if (showProfileDialog) {
                    ProfileDialog(
                        profile = profile,
                        currentTheme = activeTheme,
                        onSelectTheme = { style -> viewModel.setAppTheme(style) },
                        onDismiss = { viewModel.closeProfileDialog() },
                        onSave = { name, avatar -> viewModel.saveProfile(name, avatar) },
                        onOpenParentDashboard = { viewModel.openParentDashboard() },
                        onResetProgress = { viewModel.resetProgress() },
                        onSignOut = {
                            viewModel.closeProfileDialog()
                            signOutUser(credentialManager = credentialManager, scope = scope)
                        }
                    )
                }

                val nextBadge = pendingUnlockedBadges.firstOrNull()
                if (nextBadge != null) {
                    BadgeUnlockedDialog(
                        trophy = nextBadge,
                        remainingCount = pendingUnlockedBadges.size,
                        soundManager = viewModel.soundManager,
                        onContinue = { viewModel.dismissNextUnlockedBadge() },
                        onViewCollection = {
                            viewModel.clearAllUnlockedBadges()
                            viewModel.navigateTrophies()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainAdaptiveContent(
    profile: StudentProfile,
    extras: StudentExtrasState,
    currentScreen: AppScreen,
    searchQuery: String,
    selectedPeriod: Int?,
    toastMessage: String?,
    viewModel: KuizeViewModel
) {
    val isRootTab = currentScreen is AppScreen.Home ||
        currentScreen is AppScreen.ArenaHub ||
        currentScreen is AppScreen.ExploreHub ||
        currentScreen is AppScreen.Backpack

    val showNavigationChrome = isRootTab ||
        currentScreen is AppScreen.Trophies ||
        currentScreen is AppScreen.SubjectDetail

    val (topTitle, topSubtitle) = remember(currentScreen, profile.studentName, profile.totalStars) {
        when (currentScreen) {
            is AppScreen.Home -> "KuizeKlasa4" to "Klasa e 4-t • ${profile.studentName}"
            is AppScreen.ArenaHub -> "🎮 Arena e Lojërave" to "Sfida shpejtësie & lojëra lëndore"
            is AppScreen.ExploreHub -> "🔬 Zbulo & Krijo" to "Laboratorë, botë shkencore & studio"
            is AppScreen.Backpack -> "🎒 Çanta Ime" to "Krijimet, stikerat & medaljet e ${profile.studentName}"
            is AppScreen.Trophies -> "Medaljet" to "${profile.totalStars} ⭐ yje të fituara"
            is AppScreen.SubjectDetail -> {
                val subj = CurriculumRepository.findSubject(currentScreen.subjectId)
                (subj?.emri ?: "Lënda") to "Periudhat 1–3"
            }
            is AppScreen.LessonDetail -> {
                val found = CurriculumRepository.findLesson(currentScreen.lessonId)
                (found?.first?.emri ?: "Mësimi") to "Mësimi ${found?.second?.numriMesimit ?: ""}"
            }
            is AppScreen.QuizPlay -> {
                val found = CurriculumRepository.findLesson(currentScreen.lessonId)
                "Kuizi" to (found?.second?.titulli ?: "")
            }
            is AppScreen.AssessmentPlay -> {
                val found = CurriculumRepository.findAssessment(currentScreen.assessmentId)
                (found?.second?.kind?.label ?: "Test Përfundimtar") to (found?.first?.emri ?: "")
            }
            is AppScreen.Duel -> "⚔️ Duel me Shokun" to "Sfido një shok në të njëjtin ekran"
            is AppScreen.BlitzChallenge -> "⚡ 60 Sekonda Rrufe" to "Sa pyetje zgjidh para se koha të mbarojë?"
            is AppScreen.Flashcards -> "🃏 Karta Kujtese 3D" to "Kthe kartat dhe mëso shpejt"
            is AppScreen.MascotShop -> "🛍️ Dyqani i Maskotës" to "Personalizo mikun tënd të mësimit"
            is AppScreen.SmartTutor -> "🤖 Ndihmësi i Zgjuar" to "Mësuesi yt me inteligjencë artificiale"
            is AppScreen.VideoStudio -> "🎥 Studio Video + Kuiz" to "Mini-video të animuara dhe video MP4 me kontrolle"
            is AppScreen.AlbaniaMap -> "🗺️ Harta e Shqipërisë" to "Udhëto nga Shkodra në Butrint dhe hap thesare"
            is AppScreen.ScienceLab -> "🧪 Laboratori Virtual" to "Eksperimento me fizikë dhe biologji"
            is AppScreen.PetGarden -> "🐾 Kopshti i Kafshëve" to "Ushqe, luaj dhe rrit mikun tënd"
            is AppScreen.Leaderboard -> "🏆 Renditja e Klasës" to "Kampionët e Klasës së 4-t në kohë reale"
            is AppScreen.MusicPiano -> "🎹 Piano & Ritmi" to "Luaj notat dhe mëso melodi"
            is AppScreen.ArtDrawing -> "🎨 Studio e Vizatimit" to "Ngjyros dhe krijo kryevepra"
            is AppScreen.MathRocket -> "🚀 Raketa e Matematikës" to "Zgjidh ushtrime dhe ngjitu në hapësirë"
            is AppScreen.StickerShop -> "🎟️ Albumi & Dyqani i Stikerave" to "Mblidh stikerë me yjet e kuizeve"
            is AppScreen.WordGame -> "🔤 Gara e Fjalëve" to "Formo fjalë dhe qëllo misterin me yje"
            is AppScreen.TimeMachine -> "⏳ Makina e Kohës" to "Udhëto nëpër 5 epoka historike"
            is AppScreen.Planetarium -> "🌌 Planetariumi" to "Eksploro Sistemi Diellor në orbitë"
            is AppScreen.EcoCity -> "🌿 Qyteti Ekologjik" to "Ndërto qytetin e gjelbër dhe pastro ajrin"
            is AppScreen.FractionGeo -> "⚖️ Thyesat & Gjeometria" to "Barazo peshoren dhe zgjidh figura"
            is AppScreen.TreasureIsland -> "🧭 Ishulli i Thesarit" to "Lundro me busull dhe koordinata (X, Y)"
            is AppScreen.StoryTheater -> "🎭 Teatri i Përrallave" to "Krijo skena të animuara dhe dëgjo me zë"
            is AppScreen.MistakeReview -> "🔄 Përsërit Gabimet" to "Ushtro pyetjet e vështira dhe fito +3 ⭐"
            is AppScreen.CreationGallery -> "🖼️ Galeria e Krijimeve" to "Pikturat dhe përrallat e tua të ruajtura"
            is AppScreen.ParentDashboard -> "👨‍👩‍👧 Këndi i Prindit" to "Raporti i progresit dhe objektivi ditor"
            is AppScreen.Certificates -> "🎓 Certifikatat Zyrtare" to "Diplomat dhe arritjet e ${profile.studentName}"
            is AppScreen.DictationVoice -> "🎙️ Diktim & Shqiptim" to "Dëgjo, shkruaj dhe fol me mikrofon"
            is AppScreen.CodingBlocks -> "🧩 Mini-Lab i Kodimit" to "Programo robotin hap pas hapi (TIK)"
            is AppScreen.MathShop -> "🛒 Dyqani me Kusur" to "Llogarit shumat dhe kthe kusurin në Lekë"
            is AppScreen.IllustratedDictionary -> "📖 Fjalori i Ilustruar" to "Fjalë e terma kyç të 9 lëndëve"
            is AppScreen.MiniGamePlay -> {
                currentScreen.gameType.title to currentScreen.gameType.subtitle
            }
        }
    }

    var starBurstTrigger by remember { mutableIntStateOf(0) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && showNavigationChrome) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Home || currentScreen is AppScreen.SubjectDetail,
                        onClick = { viewModel.navigateHome() },
                        icon = { Icon(Icons.Rounded.Book, contentDescription = stringResource(R.string.nav_subjects)) },
                        label = { Text(stringResource(R.string.nav_subjects)) },
                        modifier = Modifier.testTag("nav_home_rail")
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.ArenaHub,
                        onClick = { viewModel.navigateArenaHub() },
                        icon = { Icon(Icons.Rounded.SportsEsports, contentDescription = stringResource(R.string.nav_arena)) },
                        label = { Text(stringResource(R.string.nav_arena)) },
                        modifier = Modifier.testTag("nav_arena_rail")
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.ExploreHub,
                        onClick = { viewModel.navigateExploreHub() },
                        icon = { Icon(Icons.Rounded.Explore, contentDescription = stringResource(R.string.nav_explore)) },
                        label = { Text(stringResource(R.string.nav_explore)) },
                        modifier = Modifier.testTag("nav_explore_rail")
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Backpack || currentScreen is AppScreen.Trophies,
                        onClick = { viewModel.navigateBackpack() },
                        icon = { Icon(Icons.Rounded.Backpack, contentDescription = stringResource(R.string.nav_backpack)) },
                        label = { Text(stringResource(R.string.nav_backpack)) },
                        modifier = Modifier.testTag("nav_backpack_rail")
                    )
                    NavigationRailItem(
                        selected = false,
                        onClick = { viewModel.openProfileDialog() },
                        icon = { Icon(Icons.Rounded.Person, contentDescription = stringResource(R.string.nav_profile)) },
                        label = { Text(stringResource(R.string.nav_profile)) },
                        modifier = Modifier.testTag("nav_profile_rail")
                    )
                }
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    Column {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            navigationIcon = {
                                if (!isRootTab) {
                                    IconButton(
                                        onClick = { viewModel.navigateBack() },
                                        modifier = Modifier.testTag("top_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = stringResource(R.string.back_button_desc)
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier
                                            .padding(start = 8.dp)
                                            .minimumInteractiveComponentSize()
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .clickable { viewModel.openProfileDialog() }
                                            .testTag("top_avatar_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(text = profile.avatarEmoji, fontSize = 20.sp)
                                        }
                                    }
                                }
                            },
                            title = {
                                Column {
                                    Text(
                                        text = topTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = topSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { viewModel.toggleSound() },
                                    modifier = Modifier.testTag("sound_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (profile.soundEnabled) {
                                            Icons.AutoMirrored.Rounded.VolumeUp
                                        } else {
                                            Icons.AutoMirrored.Rounded.VolumeOff
                                        },
                                        contentDescription = stringResource(R.string.sound_toggle_desc),
                                        tint = if (profile.soundEnabled) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }

                                val animatedStars by animateIntAsState(
                                    targetValue = profile.totalStars.toInt(),
                                    label = "star_counter_anim"
                                )
                                var lastStars by remember { mutableIntStateOf(profile.totalStars.toInt()) }
                                var isPulsing by remember { mutableStateOf(false) }
                                LaunchedEffect(profile.totalStars) {
                                    val now = profile.totalStars.toInt()
                                    if (now > lastStars) {
                                        starBurstTrigger += 1
                                        viewModel.soundManager.playStarPop()
                                        isPulsing = true
                                        delay(240L)
                                        isPulsing = false
                                    }
                                    lastStars = now
                                }
                                val badgeScale by animateFloatAsState(
                                    targetValue = if (isPulsing) 1.18f else 1.0f,
                                    animationSpec = spring(dampingRatio = 0.45f),
                                    label = "star_scale"
                                )

                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier
                                        .padding(end = 10.dp)
                                        .heightIn(min = 36.dp)
                                        .graphicsLayer {
                                            scaleX = badgeScale
                                            scaleY = badgeScale
                                        }
                                        .testTag("star_counter_badge")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(text = "⭐", fontSize = 14.sp)
                                        Text(
                                            text = "$animatedStars",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    }
                },
                bottomBar = {
                    if (!useRail && showNavigationChrome) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            NavigationBarItem(
                                selected = currentScreen is AppScreen.Home || currentScreen is AppScreen.SubjectDetail,
                                onClick = { viewModel.navigateHome() },
                                icon = { Icon(Icons.Rounded.Book, contentDescription = stringResource(R.string.nav_subjects)) },
                                label = { Text(stringResource(R.string.nav_subjects)) },
                                modifier = Modifier.testTag("nav_home_bar")
                            )
                            NavigationBarItem(
                                selected = currentScreen is AppScreen.ArenaHub,
                                onClick = { viewModel.navigateArenaHub() },
                                icon = { Icon(Icons.Rounded.SportsEsports, contentDescription = stringResource(R.string.nav_arena)) },
                                label = { Text(stringResource(R.string.nav_arena)) },
                                modifier = Modifier.testTag("nav_arena_bar")
                            )
                            NavigationBarItem(
                                selected = currentScreen is AppScreen.ExploreHub,
                                onClick = { viewModel.navigateExploreHub() },
                                icon = { Icon(Icons.Rounded.Explore, contentDescription = stringResource(R.string.nav_explore)) },
                                label = { Text(stringResource(R.string.nav_explore)) },
                                modifier = Modifier.testTag("nav_explore_bar")
                            )
                            NavigationBarItem(
                                selected = currentScreen is AppScreen.Backpack || currentScreen is AppScreen.Trophies,
                                onClick = { viewModel.navigateBackpack() },
                                icon = { Icon(Icons.Rounded.Backpack, contentDescription = stringResource(R.string.nav_backpack)) },
                                label = { Text(stringResource(R.string.nav_backpack)) },
                                modifier = Modifier.testTag("nav_backpack_bar")
                            )
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val completedSet = remember(profile.completedLessonIds) {
                        profile.completedLessonIds.toSet()
                    }

                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(150))
                        },
                        label = "kuize_screen_transition"
                    ) { screen ->
                    when (screen) {
                        is AppScreen.Home -> HomeScreen(
                            profile = profile,
                            extras = extras,
                            todayDate = viewModel.currentTodayDate(),
                            soundManager = viewModel.soundManager,
                            onSubjectClick = { subjectId -> viewModel.openSubject(subjectId) },
                            onAdventureLessonClick = { subjectId, lessonId ->
                                viewModel.openLesson(subjectId, lessonId)
                            },
                            onOpenScreen = { nextScreen -> viewModel.openScreen(nextScreen) },
                            onClaimDailyChest = { viewModel.claimDailyQuestChest() },
                            onClaimWeeklyChallenge = { viewModel.claimWeeklyChallenge() },
                            onMascotCheer = {
                                viewModel.showToast("🌟 Vazhdo kështu, ${profile.studentName}! Çdo mësim të afron te medalja!")
                            }
                        )

                        is AppScreen.ArenaHub -> ArenaHubScreen(
                            profile = profile,
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onOpenScreen = { nextScreen -> viewModel.openScreen(nextScreen) },
                            onBack = { viewModel.navigateHome() }
                        )

                        is AppScreen.ExploreHub -> ExploreHubScreen(
                            profile = profile,
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onOpenScreen = { nextScreen -> viewModel.openScreen(nextScreen) },
                            onBack = { viewModel.navigateHome() }
                        )

                        is AppScreen.Backpack -> StudentBackpackScreen(
                            profile = profile,
                            extras = extras,
                            subjectsTouched = viewModel.subjectsTouchedCount(profile.completedLessonIds),
                            soundManager = viewModel.soundManager,
                            onSelectTheme = { style -> viewModel.setAppTheme(style) },
                            onOpenScreen = { nextScreen -> viewModel.openScreen(nextScreen) },
                            onBack = { viewModel.navigateHome() }
                        )

                        is AppScreen.Trophies -> TrophiesScreen(
                            profile = profile,
                            subjectsTouched = viewModel.subjectsTouchedCount(profile.completedLessonIds),
                            soundManager = viewModel.soundManager,
                            aiMediaRepository = viewModel.aiMediaRepository,
                            onTrophyTap = { msg -> viewModel.showToast(msg) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.SubjectDetail -> {
                            val subject = CurriculumRepository.findSubject(screen.subjectId)
                            if (subject != null) {
                                SubjectDetailScreen(
                                    subject = subject,
                                    completedLessonIds = completedSet,
                                    searchQuery = searchQuery,
                                    selectedPeriod = selectedPeriod,
                                    onSearchChange = { viewModel.setSearchQuery(it) },
                                    onPeriodSelect = { viewModel.setSelectedPeriod(it) },
                                    onLessonClick = { lessonId ->
                                        viewModel.openLesson(subject.id, lessonId)
                                    },
                                    onAssessmentClick = { assessmentId ->
                                        viewModel.openAssessment(subject.id, assessmentId)
                                    },
                                    onOpenScreen = { nextScreen -> viewModel.openScreen(nextScreen) },
                                    onBack = { viewModel.navigateBack() }
                                )
                            } else {
                                EmptyFallbackScreen(onBack = { viewModel.navigateHome() })
                            }
                        }

                        is AppScreen.LessonDetail -> {
                            val found = CurriculumRepository.findLesson(screen.lessonId)
                            if (found != null) {
                                val (subject, lesson) = found
                                LessonDetailScreen(
                                    subject = subject,
                                    lesson = lesson,
                                    isCompleted = lesson.id in completedSet,
                                    soundManager = viewModel.soundManager,
                                    aiMediaRepository = viewModel.aiMediaRepository,
                                    onBonusStarsEarned = { stars ->
                                        viewModel.recordVideoCheckpointStars(stars)
                                    },
                                    onStartQuiz = { viewModel.openQuiz(subject.id, lesson.id) },
                                    onStartMiniGame = { gameType ->
                                        viewModel.openMiniGame(subject.id, lesson.id, gameType)
                                    },
                                    onBack = { viewModel.navigateBack() }
                                )
                            } else {
                                EmptyFallbackScreen(onBack = { viewModel.navigateHome() })
                            }
                        }

                        is AppScreen.QuizPlay -> {
                            val found = CurriculumRepository.findLesson(screen.lessonId)
                            if (found != null) {
                                val (subject, lesson) = found
                                QuizPlayScreen(
                                    subject = subject,
                                    lesson = lesson,
                                    soundManager = viewModel.soundManager,
                                    tutorRepository = viewModel.smartTutorRepository,
                                    autoReadQuestions = extras.autoReadQuestions,
                                    onToggleAutoRead = { viewModel.toggleAutoReadQuestions() },
                                    onAnswerEvaluated = { qIdx, isCorrect ->
                                        viewModel.recordQuizAnswer("quiz", lesson.id, qIdx, isCorrect)
                                    },
                                    onQuizCompleted = { starsEarned ->
                                        viewModel.recordQuizCompletion(lesson.id, starsEarned)
                                    },
                                    onBack = { viewModel.navigateBack() },
                                    onReturnToLesson = { viewModel.navigateBack() }
                                )
                            } else {
                                EmptyFallbackScreen(onBack = { viewModel.navigateHome() })
                            }
                        }

                        is AppScreen.AssessmentPlay -> {
                            val found = CurriculumRepository.findAssessment(screen.assessmentId)
                            if (found != null) {
                                val (subject, assessment) = found
                                AssessmentPlayScreen(
                                    subject = subject,
                                    assessment = assessment,
                                    soundManager = viewModel.soundManager,
                                    tutorRepository = viewModel.smartTutorRepository,
                                    autoReadQuestions = extras.autoReadQuestions,
                                    onToggleAutoRead = { viewModel.toggleAutoReadQuestions() },
                                    onAnswerEvaluated = { qIdx, isCorrect ->
                                        viewModel.recordQuizAnswer("assess", assessment.id, qIdx, isCorrect)
                                    },
                                    onAssessmentCompleted = { starsEarned ->
                                        viewModel.recordAssessmentCompletion(assessment.id, starsEarned)
                                    },
                                    onBack = { viewModel.navigateBack() },
                                    onReturnToSubject = { viewModel.navigateBack() }
                                )
                            } else {
                                EmptyFallbackScreen(onBack = { viewModel.navigateHome() })
                            }
                        }

                        is AppScreen.Duel -> DuelScreen(
                            defaultPlayerOneName = profile.studentName,
                            soundManager = viewModel.soundManager,
                            autoReadQuestions = extras.autoReadQuestions,
                            onToggleAutoRead = { viewModel.toggleAutoReadQuestions() },
                            onDuelCompleted = { stars -> viewModel.recordDuelFinish(stars) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.BlitzChallenge -> BlitzChallengeScreen(
                            personalHighScore = extras.blitzHighScore,
                            soundManager = viewModel.soundManager,
                            autoReadQuestions = extras.autoReadQuestions,
                            onToggleAutoRead = { viewModel.toggleAutoReadQuestions() },
                            onBlitzFinished = { score, stars -> viewModel.recordBlitzFinish(score, stars) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.Flashcards -> FlashcardsScreen(
                            soundManager = viewModel.soundManager,
                            onDeckCompleted = { deckId, stars -> viewModel.recordFlashcardFinish(deckId, stars) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.MascotShop -> MascotShopScreen(
                            profile = profile,
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onBuyOrEquip = { viewModel.buyOrEquipShopItem(it) },
                            onUnequip = { viewModel.unequipShopItem(it) },
                            onOpenStickerShop = { viewModel.openStickerShop() },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.SmartTutor -> {
                            val mistakeSamples = remember(extras.mistakeQuestionKeys) {
                                viewModel.resolveMistakeSamples(extras.mistakeQuestionKeys)
                            }
                            SmartTutorScreen(
                                studentName = profile.studentName,
                                soundManager = viewModel.soundManager,
                                tutorRepository = viewModel.smartTutorRepository,
                                aiMediaRepository = viewModel.aiMediaRepository,
                                mistakeSamples = mistakeSamples,
                                onPracticeQuizCompleted = { stars -> viewModel.recordSmartTutorQuiz(stars) },
                                onStoryQuestCompleted = { stars -> viewModel.recordAiStoryQuestStars(stars) },
                                onBack = { viewModel.navigateBack() }
                            )
                        }

                        is AppScreen.VideoStudio -> VideoQuizStudioScreen(
                            soundManager = viewModel.soundManager,
                            aiMediaRepository = viewModel.aiMediaRepository,
                            onCheckpointStarsEarned = { stars -> viewModel.recordVideoCheckpointStars(stars) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.AlbaniaMap -> AlbaniaQuestMapScreen(
                            profile = profile,
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onClaimTreasure = { stop -> viewModel.claimMapTreasure(stop) },
                            onOpenRecommendedLesson = { subjectId, lessonId ->
                                viewModel.openLesson(subjectId, lessonId)
                            },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.ScienceLab -> ScienceLabScreen(
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onExperimentSolved = { expId, stars ->
                                viewModel.recordScienceLabDiscovery(expId, stars)
                            },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.PetGarden -> PetGardenScreen(
                            profile = profile,
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onPetAction = { action -> viewModel.interactWithPet(action) },
                            onRenamePet = { newName -> viewModel.renamePet(newName) },
                            onSelectCompanion = { item -> viewModel.selectCompanionFromGarden(item) },
                            onOpenShop = { viewModel.openMascotShop() },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.Leaderboard -> {
                            val lbState by viewModel.leaderboardState.collectAsStateWithLifecycle()
                            LeaderboardScreen(
                                currentProfile = profile,
                                leaderboardState = lbState,
                                onOpenDuel = { viewModel.openDuel() },
                                onOpenSubject = { subjectId -> viewModel.openSubject(subjectId) },
                                onRetry = { viewModel.retryLeaderboard() },
                                onBack = { viewModel.navigateBack() }
                            )
                        }

                        is AppScreen.MusicPiano -> MusicPianoScreen(
                            soundManager = viewModel.soundManager,
                            onMelodyCompleted = { melodyId, stars ->
                                viewModel.recordPianoMelody(melodyId, stars)
                            },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.ArtDrawing -> ArtDrawingScreen(
                            soundManager = viewModel.soundManager,
                            onArtworkCompleted = { templateId, stars ->
                                viewModel.recordArtworkDone(templateId, stars)
                            },
                            onSaveArtwork = { artwork -> viewModel.saveArtwork(artwork) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.MathRocket -> MathRocketScreen(
                            soundManager = viewModel.soundManager,
                            autoReadQuestions = extras.autoReadQuestions,
                            onToggleAutoRead = { viewModel.toggleAutoReadQuestions() },
                            onMissionFinished = { stars ->
                                viewModel.recordMathRocketFinish(stars)
                            },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.StickerShop -> {
                            val revealedSticker by viewModel.revealedMysterySticker.collectAsStateWithLifecycle()
                            StickerShopScreen(
                                profile = profile,
                                extras = extras,
                                soundManager = viewModel.soundManager,
                                revealedMysterySticker = revealedSticker,
                                onBuySticker = { viewModel.buySticker(it) },
                                onOpenMysteryPack = { viewModel.openMysteryStickerPack() },
                                onDismissMysteryReveal = { viewModel.dismissMysterySticker() },
                                onToggleFavoriteSticker = { viewModel.toggleFavoriteSticker(it) },
                                onOpenMascotShop = { viewModel.openMascotShop() },
                                onBack = { viewModel.navigateBack() }
                            )
                        }

                        is AppScreen.WordGame -> WordGameScreen(
                            bestScore = extras.wordGameBestScore,
                            soundManager = viewModel.soundManager,
                            onWordRoundFinished = { score, stars ->
                                viewModel.recordWordGameFinish(score, stars)
                            },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.TimeMachine -> TimeMachineScreen(
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onClaimEra = { era -> viewModel.claimTimeEra(era) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.Planetarium -> PlanetariumScreen(
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onPlanetQuizSolved = { planet -> viewModel.recordPlanetQuizSolved(planet) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.EcoCity -> EcoCityScreen(
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onPlaceStructure = { slot, structureId ->
                                viewModel.placeEcoStructure(slot, structureId)
                            },
                            onSolveEcoQuiz = { challenge -> viewModel.solveEcoQuiz(challenge) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.FractionGeo -> FractionGeoScreen(
                            bestScore = extras.fractionGeoBestScore,
                            soundManager = viewModel.soundManager,
                            onChallengeSolved = { score, stars ->
                                viewModel.recordFractionGeoSolved(score, stars)
                            },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.TreasureIsland -> TreasureIslandScreen(
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onClaimIsland = { quest -> viewModel.claimTreasureIsland(quest) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.StoryTheater -> {
                            val editingScene by viewModel.editingTheaterScene.collectAsStateWithLifecycle()
                            StoryTheaterScreen(
                                extras = extras,
                                soundManager = viewModel.soundManager,
                                initialScene = editingScene,
                                onSaveScene = { scene -> viewModel.saveTheaterScene(scene) },
                                onPlayCreatedStory = { viewModel.recordStoryTheaterPlay() },
                                onBack = { viewModel.navigateBack() }
                            )
                        }

                        is AppScreen.MistakeReview -> MistakeReviewScreen(
                            mistakeKeys = extras.mistakeQuestionKeys,
                            soundManager = viewModel.soundManager,
                            tutorRepository = viewModel.smartTutorRepository,
                            onMistakeSolved = { key, stars ->
                                viewModel.solveMistakeQuestion(key, stars)
                            },
                            onAiPracticeCompleted = { stars ->
                                viewModel.recordAiMistakePracticeStars(stars)
                            },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.CreationGallery -> CreationGalleryScreen(
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onDeleteArtwork = { viewModel.deleteArtwork(it) },
                            onDeleteTheaterScene = { viewModel.deleteTheaterScene(it) },
                            onOpenArtStudio = { viewModel.openArtDrawing() },
                            onOpenStoryTheater = { scene -> viewModel.openStoryTheater(scene) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.ParentDashboard -> ParentDashboardScreen(
                            profile = profile,
                            extras = extras,
                            soundManager = viewModel.soundManager,
                            onSetDailyGoal = { goal -> viewModel.setDailyLessonGoal(goal) },
                            onToggleAutoRead = { viewModel.toggleAutoReadQuestions() },
                            onOpenCertificates = { viewModel.openCertificates() },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.Certificates -> CertificatesScreen(
                            profile = profile,
                            subjectsTouched = viewModel.subjectsTouchedCount(profile.completedLessonIds),
                            soundManager = viewModel.soundManager,
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.DictationVoice -> DictationAndVoiceScreen(
                            solvedCount = extras.dictationSolvedCount,
                            soundManager = viewModel.soundManager,
                            onExerciseSolved = { stars -> viewModel.recordDictationSolved(stars) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.CodingBlocks -> CodingBlocksScreen(
                            clearedLevelIds = extras.clearedCodingLevels,
                            soundManager = viewModel.soundManager,
                            onLevelCleared = { levelId, stars ->
                                viewModel.recordCodingLevelCleared(levelId, stars)
                            },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.MathShop -> MathShopCashierScreen(
                            solvedCount = extras.mathShopSolvedCount,
                            soundManager = viewModel.soundManager,
                            onOrderServed = { stars -> viewModel.recordMathShopSolved(stars) },
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.IllustratedDictionary -> IllustratedDictionaryScreen(
                            soundManager = viewModel.soundManager,
                            onBack = { viewModel.navigateBack() }
                        )

                        is AppScreen.MiniGamePlay -> {
                            val found = CurriculumRepository.findLesson(screen.lessonId)
                            if (found != null) {
                                val (subject, lesson) = found
                                MiniGamePlayScreen(
                                    subject = subject,
                                    lesson = lesson,
                                    gameType = screen.gameType,
                                    soundManager = viewModel.soundManager,
                                    autoReadQuestions = extras.autoReadQuestions,
                                    onToggleAutoRead = { viewModel.toggleAutoReadQuestions() },
                                    onGameCompleted = { starsEarned ->
                                        viewModel.recordMiniGameCompletion(lesson.id, starsEarned)
                                    },
                                    onBack = { viewModel.navigateBack() },
                                    onReturnToLesson = { viewModel.navigateBack() }
                                )
                            } else {
                                EmptyFallbackScreen(onBack = { viewModel.navigateHome() })
                            }
                        }
                    }
                    }

                    ToastOverlay(
                        toastMessage = toastMessage,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    )
                }
            }
        }

        FlyingStarsOverlay(
            burstTrigger = starBurstTrigger,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun ToastOverlay(
    toastMessage: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = toastMessage != null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.inverseSurface,
            shadowElevation = 6.dp
        ) {
            Text(
                text = toastMessage.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun EmptyFallbackScreen(onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Mësimi nuk u gjet.", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onBack) {
                Text("Kthehu te Lëndët")
            }
        }
    }
}
