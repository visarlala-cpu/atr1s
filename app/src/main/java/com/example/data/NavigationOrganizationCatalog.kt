package com.example.data

import com.example.ui.AppScreen

enum class ToolCategory(val title: String, val emoji: String) {
    QUICK_GAMES("Lojëra Shpejtësie & Shokë", "⚡"),
    SUBJECT_GAMES("Lojëra sipas Lëndëve", "🎮"),
    WORLD_LABS("Laboratorë & Botë Eksplorimi", "🔬"),
    CREATIVE_AI("Studio Krijuese & Ndihmësi AI", "🎨")
}

enum class AppToolId {
    DUEL,
    BLITZ,
    LEADERBOARD,
    MATH_ROCKET,
    FRACTION_GEO,
    WORD_GAME,
    TREASURE_ISLAND,
    FLASHCARDS,
    SCIENCE_LAB,
    PLANETARIUM,
    ECO_CITY,
    TIME_MACHINE,
    ALBANIA_MAP,
    STORY_THEATER,
    MUSIC_PIANO,
    ART_DRAWING,
    SMART_TUTOR,
    VIDEO_STUDIO,
    PET_GARDEN,
    STICKER_SHOP,
    MASCOT_SHOP,
    DICTATION_VOICE,
    MATH_SHOP,
    CODING_BLOCKS,
    ILLUSTRATED_DICTIONARY
}

data class AppToolItem(
    val id: AppToolId,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val subjectBadge: String,
    val subjectIds: Set<String>,
    val category: ToolCategory,
    val containerHex: Long,
    val accentHex: Long,
    val screen: AppScreen
)

object AppToolsCatalog {

    val allTools: List<AppToolItem> = listOf(
        // Quick & Social Games (Arena)
        AppToolItem(
            id = AppToolId.DUEL,
            title = "Duel me Shokun",
            subtitle = "2 lojtarë në një telefon",
            emoji = "⚔️",
            subjectBadge = "Të gjitha",
            subjectIds = emptySet(),
            category = ToolCategory.QUICK_GAMES,
            containerHex = 0xFFFFE4E6,
            accentHex = 0xFFBE123C,
            screen = AppScreen.Duel
        ),
        AppToolItem(
            id = AppToolId.BLITZ,
            title = "60 Sekonda Rrufe",
            subtitle = "Sfido veten me kohë",
            emoji = "⚡",
            subjectBadge = "Matematikë & Dituri",
            subjectIds = setOf("matematike"),
            category = ToolCategory.QUICK_GAMES,
            containerHex = 0xFFFEF3C7,
            accentHex = 0xFFB45309,
            screen = AppScreen.BlitzChallenge
        ),
        AppToolItem(
            id = AppToolId.LEADERBOARD,
            title = "Renditja Live",
            subtitle = "Kampionët e Klasës së 4-t",
            emoji = "🏆",
            subjectBadge = "Klasa 4",
            subjectIds = emptySet(),
            category = ToolCategory.QUICK_GAMES,
            containerHex = 0xFFEDE9FE,
            accentHex = 0xFF5B21B6,
            screen = AppScreen.Leaderboard
        ),
        AppToolItem(
            id = AppToolId.ILLUSTRATED_DICTIONARY,
            title = "Fjalori i Ilustruar",
            subtitle = "Fjalë e terma kyç të 9 lëndëve",
            emoji = "📖",
            subjectBadge = "Të gjitha",
            subjectIds = emptySet(),
            category = ToolCategory.QUICK_GAMES,
            containerHex = 0xFFFEF9C3,
            accentHex = 0xFFB45309,
            screen = AppScreen.IllustratedDictionary
        ),

        // Subject-linked Games (Arena)
        AppToolItem(
            id = AppToolId.MATH_ROCKET,
            title = "Raketa Matematike",
            subtitle = "Shumëzim & thyesa në hapësirë",
            emoji = "🚀",
            subjectBadge = "Matematikë",
            subjectIds = setOf("matematike"),
            category = ToolCategory.SUBJECT_GAMES,
            containerHex = 0xFFE0E7FF,
            accentHex = 0xFF3730A3,
            screen = AppScreen.MathRocket
        ),
        AppToolItem(
            id = AppToolId.MATH_SHOP,
            title = "Dyqani me Kusur",
            subtitle = "Llogarit blerjet me Lekë",
            emoji = "🛒",
            subjectBadge = "Matematikë",
            subjectIds = setOf("matematike"),
            category = ToolCategory.SUBJECT_GAMES,
            containerHex = 0xFFFEF9C3,
            accentHex = 0xFFA16207,
            screen = AppScreen.MathShop
        ),
        AppToolItem(
            id = AppToolId.FRACTION_GEO,
            title = "Peshorja & Gjeometria",
            subtitle = "Barazo thyesat dhe mat figura",
            emoji = "⚖️",
            subjectBadge = "Matematikë",
            subjectIds = setOf("matematike"),
            category = ToolCategory.SUBJECT_GAMES,
            containerHex = 0xFFDBEAFE,
            accentHex = 0xFF1D4ED8,
            screen = AppScreen.FractionGeo
        ),
        AppToolItem(
            id = AppToolId.WORD_GAME,
            title = "Gara e Fjalëve",
            subtitle = "Shkronja të përziera & tollumbace",
            emoji = "🔤",
            subjectBadge = "Gjuhë & Anglisht",
            subjectIds = setOf("gjuhe_shqipe", "anglisht"),
            category = ToolCategory.SUBJECT_GAMES,
            containerHex = 0xFFDCFCE7,
            accentHex = 0xFF15803D,
            screen = AppScreen.WordGame
        ),
        AppToolItem(
            id = AppToolId.DICTATION_VOICE,
            title = "Diktim & Shqiptim",
            subtitle = "Dëgjo, shkruaj dhe fol me mikrofon",
            emoji = "🎙️",
            subjectBadge = "Gjuhë & Anglisht",
            subjectIds = setOf("gjuhe_shqipe", "anglisht"),
            category = ToolCategory.SUBJECT_GAMES,
            containerHex = 0xFFFCE7F3,
            accentHex = 0xFFBE185D,
            screen = AppScreen.DictationVoice
        ),
        AppToolItem(
            id = AppToolId.TREASURE_ISLAND,
            title = "Ishulli i Thesarit",
            subtitle = "Lundro me busull & koordinata",
            emoji = "🧭",
            subjectBadge = "Histori & Qytetari",
            subjectIds = setOf("histori", "qytetari"),
            category = ToolCategory.SUBJECT_GAMES,
            containerHex = 0xFFFEF3C7,
            accentHex = 0xFFB45309,
            screen = AppScreen.TreasureIsland
        ),
        AppToolItem(
            id = AppToolId.FLASHCARDS,
            title = "Karta Kujtese 3D",
            subtitle = "Përsërit fjalë e formula shpejt",
            emoji = "🃏",
            subjectBadge = "Gjuhë & Anglisht",
            subjectIds = setOf("anglisht", "gjuhe_shqipe", "matematike"),
            category = ToolCategory.SUBJECT_GAMES,
            containerHex = 0xFFE0F2FE,
            accentHex = 0xFF0369A1,
            screen = AppScreen.Flashcards
        ),

        // World & Labs (Explore Hub)
        AppToolItem(
            id = AppToolId.SCIENCE_LAB,
            title = "Laboratori Virtual",
            subtitle = "Qarku, magneti, uji & bimët",
            emoji = "🧪",
            subjectBadge = "Dituri Natyre",
            subjectIds = setOf("dituri_natyre"),
            category = ToolCategory.WORLD_LABS,
            containerHex = 0xFFE0F2FE,
            accentHex = 0xFF0369A1,
            screen = AppScreen.ScienceLab
        ),
        AppToolItem(
            id = AppToolId.PLANETARIUM,
            title = "Planetariumi",
            subtitle = "8 planetët në orbita të animuara",
            emoji = "🌌",
            subjectBadge = "Dituri Natyre",
            subjectIds = setOf("dituri_natyre"),
            category = ToolCategory.WORLD_LABS,
            containerHex = 0xFFE0E7FF,
            accentHex = 0xFF312E81,
            screen = AppScreen.Planetarium
        ),
        AppToolItem(
            id = AppToolId.ECO_CITY,
            title = "Qyteti Ekologjik",
            subtitle = "Ndërto qytetin e gjelbër",
            emoji = "🌿",
            subjectBadge = "Natyrë & Qytetari",
            subjectIds = setOf("dituri_natyre", "qytetari"),
            category = ToolCategory.WORLD_LABS,
            containerHex = 0xFFDCFCE7,
            accentHex = 0xFF047857,
            screen = AppScreen.EcoCity
        ),
        AppToolItem(
            id = AppToolId.TIME_MACHINE,
            title = "Makina e Kohës",
            subtitle = "5 epoka nga Iliria në Shqipëri",
            emoji = "⏳",
            subjectBadge = "Histori & Qytetari",
            subjectIds = setOf("histori", "qytetari"),
            category = ToolCategory.WORLD_LABS,
            containerHex = 0xFFEDE9FE,
            accentHex = 0xFF4338CA,
            screen = AppScreen.TimeMachine
        ),
        AppToolItem(
            id = AppToolId.ALBANIA_MAP,
            title = "Harta e Shqipërisë",
            subtitle = "Qytetet dhe thesaret tona",
            emoji = "🗺️",
            subjectBadge = "Histori",
            subjectIds = setOf("histori"),
            category = ToolCategory.WORLD_LABS,
            containerHex = 0xFFCCFBF1,
            accentHex = 0xFF0F766E,
            screen = AppScreen.AlbaniaMap
        ),
        AppToolItem(
            id = AppToolId.CODING_BLOCKS,
            title = "Mini-Lab i Kodimit",
            subtitle = "Programo robotin me blloqe",
            emoji = "🧩",
            subjectBadge = "TIK",
            subjectIds = setOf("tik"),
            category = ToolCategory.WORLD_LABS,
            containerHex = 0xFFE0E7FF,
            accentHex = 0xFF4338CA,
            screen = AppScreen.CodingBlocks
        ),

        // Creative Studios & AI (Explore Hub)
        AppToolItem(
            id = AppToolId.STORY_THEATER,
            title = "Teatri i Përrallave",
            subtitle = "Krijo skena & dëgjo me zë",
            emoji = "🎭",
            subjectBadge = "Gjuhë, Anglisht & TIK",
            subjectIds = setOf("gjuhe_shqipe", "anglisht", "tik"),
            category = ToolCategory.CREATIVE_AI,
            containerHex = 0xFFFCE7F3,
            accentHex = 0xFFBE185D,
            screen = AppScreen.StoryTheater
        ),
        AppToolItem(
            id = AppToolId.MUSIC_PIANO,
            title = "Piano & Ritmi",
            subtitle = "Luaj notat dhe melodi",
            emoji = "🎹",
            subjectBadge = "Muzikë",
            subjectIds = setOf("muzike"),
            category = ToolCategory.CREATIVE_AI,
            containerHex = 0xFFF3E8FF,
            accentHex = 0xFF7E22CE,
            screen = AppScreen.MusicPiano
        ),
        AppToolItem(
            id = AppToolId.ART_DRAWING,
            title = "Studio e Vizatimit",
            subtitle = "Pikturo dhe ngjyros lirisht",
            emoji = "🎨",
            subjectBadge = "Art Pamor",
            subjectIds = setOf("art_pamor"),
            category = ToolCategory.CREATIVE_AI,
            containerHex = 0xFFFCE7F3,
            accentHex = 0xFFBE185D,
            screen = AppScreen.ArtDrawing
        ),
        AppToolItem(
            id = AppToolId.SMART_TUTOR,
            title = "Ndihmësi i Zgjuar AI",
            subtitle = "Pyet & gjenero shpjegime",
            emoji = "🤖",
            subjectBadge = "TIK & Të gjitha",
            subjectIds = setOf("tik"),
            category = ToolCategory.CREATIVE_AI,
            containerHex = 0xFFEDE9FE,
            accentHex = 0xFF6D28D9,
            screen = AppScreen.SmartTutor
        ),
        AppToolItem(
            id = AppToolId.VIDEO_STUDIO,
            title = "Studio Video + Kuiz",
            subtitle = "Mini-video të animuara",
            emoji = "🎥",
            subjectBadge = "TIK & Të gjitha",
            subjectIds = setOf("tik"),
            category = ToolCategory.CREATIVE_AI,
            containerHex = 0xFFE0F2FE,
            accentHex = 0xFF0369A1,
            screen = AppScreen.VideoStudio
        )
    )

    fun toolsForSubject(subjectId: String): List<AppToolItem> =
        allTools.filter { subjectId in it.subjectIds }

    fun toolsByCategory(category: ToolCategory): List<AppToolItem> =
        allTools.filter { it.category == category }
}

data class HomeSearchResults(
    val matchingTools: List<AppToolItem>,
    val matchingLessons: List<Pair<Subject, Lesson>>
)

object SmartCurriculumHelper {
    fun findNextRecommendedLesson(completedIds: Set<String>): Pair<Subject, Lesson>? {
        for (subject in CurriculumRepository.subjects) {
            val next = subject.allLessons.firstOrNull { it.id !in completedIds }
            if (next != null) return subject to next
        }
        val firstSubj = CurriculumRepository.subjects.firstOrNull()
        val firstLesson = firstSubj?.allLessons?.firstOrNull()
        return if (firstSubj != null && firstLesson != null) firstSubj to firstLesson else null
    }

    fun searchAll(query: String): HomeSearchResults {
        val q = query.trim().lowercase()
        if (q.length < 2) return HomeSearchResults(emptyList(), emptyList())

        val matchedTools = AppToolsCatalog.allTools.filter { tool ->
            tool.title.lowercase().contains(q) ||
                tool.subtitle.lowercase().contains(q) ||
                tool.subjectBadge.lowercase().contains(q)
        }

        val matchedLessons = CurriculumRepository.subjects.flatMap { subject ->
            subject.allLessons.filter { lesson ->
                lesson.titulli.lowercase().contains(q) ||
                    lesson.kapitulli.lowercase().contains(q) ||
                    subject.emri.lowercase().contains(q)
            }.map { lesson -> subject to lesson }
        }.take(8)

        return HomeSearchResults(matchedTools, matchedLessons)
    }
}
