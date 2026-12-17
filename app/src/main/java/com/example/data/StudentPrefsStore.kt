package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kuizeDataStore: DataStore<Preferences> by preferencesDataStore(name = "kuize_student_extras")

enum class ShopCategory(val label: String, val emoji: String) {
    HAT("Kapele & Kurora", "🎩"),
    GLASSES("Syze & Aksesorë", "🕶️"),
    COMPANION("Shoku Virtual", "🐾"),
    BACKGROUND("Sfonde Magjike", "🌈")
}

data class MascotShopItem(
    val id: String,
    val title: String,
    val emoji: String,
    val costStars: Long,
    val category: ShopCategory,
    val bgHexStart: Long = 0L,
    val bgHexEnd: Long = 0L
)

enum class PetCareAction(val label: String, val emoji: String) {
    FEED("Ushqe", "🍎"),
    PLAY("Luaj", "⚽"),
    PET("Përkëdhel", "💖")
}

data class PetCareResult(
    val newHappiness: Int,
    val newEnergy: Int,
    val newCareXp: Int,
    val bonusStarsAwarded: Long
)

data class StudentExtrasState(
    val spentStars: Long = 0L,
    val unlockedItemIds: Set<String> = emptySet(),
    val equippedHatId: String = "",
    val equippedGlassesId: String = "",
    val equippedCompanionId: String = "",
    val equippedBackgroundId: String = "",
    val blitzHighScore: Int = 0,
    val claimedMapStopIds: Set<String> = emptySet(),
    val solvedLabIds: Set<String> = emptySet(),
    val petName: String = "Miku",
    val petHappiness: Int = 72,
    val petEnergy: Int = 76,
    val petCareXp: Int = 0,
    val petBonusMilestones: Int = 0,
    val autoReadQuestions: Boolean = false,
    val ownedStickerIds: Set<String> = emptySet(),
    val favoriteStickerId: String = "",
    val claimedStickerSetIds: Set<String> = emptySet(),
    val wordGameBestScore: Int = 0,
    val claimedTimeEraIds: Set<String> = emptySet(),
    val exploredPlanetIds: Set<String> = emptySet(),
    val ecoCityPlacements: Set<String> = emptySet(),
    val solvedEcoQuizIds: Set<String> = emptySet(),
    val fractionGeoBestScore: Int = 0,
    val solvedTreasureIslandIds: Set<String> = emptySet(),
    val storyTheaterCreations: Int = 0,
    val dailyQuestsDate: String = "",
    val dailyQuizDone: Boolean = false,
    val dailyExploreDone: Boolean = false,
    val dailyPlayDone: Boolean = false,
    val dailyRewardClaimedDate: String = "",
    val appThemeId: String = AppThemeStyle.SKY.id,
    val activeStudyDates: Set<String> = emptySet(),
    val weeklyActivityEntries: Set<String> = emptySet(),
    val weeklyClaimedKey: String = "",
    val mistakeQuestionKeys: Set<String> = emptySet(),
    val savedArtworksJson: String = "[]",
    val savedTheaterScenesJson: String = "[]",
    val dailyLessonGoal: Int = 2,
    val clearedCodingLevels: Set<String> = emptySet(),
    val mathShopSolvedCount: Int = 0,
    val dictationSolvedCount: Int = 0
)

data class StickerPurchaseResult(
    val success: Boolean,
    val alreadyOwned: Boolean = false,
    val newlyCompletedSet: StickerSet? = null
)

data class MysteryPackResult(
    val success: Boolean,
    val sticker: StickerItem? = null,
    val allCollected: Boolean = false,
    val newlyCompletedSet: StickerSet? = null
)

object MascotShopCatalog {
    val items: List<MascotShopItem> = listOf(
        // Hats
        MascotShopItem("hat_cap", "Kapele Sportive", "🧢", 10L, ShopCategory.HAT),
        MascotShopItem("hat_grad", "Kapele Dijetari", "🎓", 20L, ShopCategory.HAT),
        MascotShopItem("hat_top", "Kapele Magjike", "🎩", 25L, ShopCategory.HAT),
        MascotShopItem("hat_crown", "Kurorë Mbretërore", "👑", 40L, ShopCategory.HAT),
        MascotShopItem("hat_bow", "Fjongo Ylli", "🎀", 15L, ShopCategory.HAT),
        // Glasses & Accessories
        MascotShopItem("acc_cool", "Syze Dielli", "🕶️", 12L, ShopCategory.GLASSES),
        MascotShopItem("acc_nerd", "Syze Shkencëtari", "🤓", 18L, ShopCategory.GLASSES),
        MascotShopItem("acc_headset", "Kufje Muzike", "🎧", 24L, ShopCategory.GLASSES),
        MascotShopItem("acc_sparkle", "Aura Yjesh", "✨", 35L, ShopCategory.GLASSES),
        // Companions
        MascotShopItem("comp_chick", "Zogu i Artë", "🐣", 15L, ShopCategory.COMPANION),
        MascotShopItem("comp_dog", "Këlyshi Besnik", "🐶", 22L, ShopCategory.COMPANION),
        MascotShopItem("comp_butterfly", "Flutura Blu", "🦋", 26L, ShopCategory.COMPANION),
        MascotShopItem("comp_unicorn", "Njëbrirëshi", "🦄", 45L, ShopCategory.COMPANION),
        MascotShopItem("comp_dragon", "Dragoi Miqësor", "🐉", 55L, ShopCategory.COMPANION),
        // Backgrounds
        MascotShopItem("bg_ocean", "Oqeani Blu", "🌊", 15L, ShopCategory.BACKGROUND, 0xFFE0F2FE, 0xFFBAE6FD),
        MascotShopItem("bg_jungle", "Xhungla e Gjelbër", "🌿", 20L, ShopCategory.BACKGROUND, 0xFFDCFCE7, 0xFFBBF7D0),
        MascotShopItem("bg_sunset", "Perëndimi i Artë", "🌅", 30L, ShopCategory.BACKGROUND, 0xFFFFEDD5, 0xFFFDE68A),
        MascotShopItem("bg_galaxy", "Galaktika Magjike", "🌌", 45L, ShopCategory.BACKGROUND, 0xFFEDE9FE, 0xFFFCE7F3)
    )

    fun findById(id: String): MascotShopItem? = items.firstOrNull { it.id == id }
}

class StudentPrefsStore(private val context: Context) {

    private fun spentKey(userId: String) = longPreferencesKey("spent_stars_$userId")
    private fun unlockedKey(userId: String) = stringSetPreferencesKey("unlocked_shop_$userId")
    private fun hatKey(userId: String) = stringPreferencesKey("equipped_hat_$userId")
    private fun glassesKey(userId: String) = stringPreferencesKey("equipped_glasses_$userId")
    private fun companionKey(userId: String) = stringPreferencesKey("equipped_companion_$userId")
    private fun bgKey(userId: String) = stringPreferencesKey("equipped_bg_$userId")
    private fun blitzBestKey(userId: String) = intPreferencesKey("blitz_high_score_$userId")
    private fun mapClaimsKey(userId: String) = stringSetPreferencesKey("claimed_map_stops_$userId")
    private fun solvedLabKey(userId: String) = stringSetPreferencesKey("solved_labs_$userId")
    private fun petNameKey(userId: String) = stringPreferencesKey("pet_name_$userId")
    private fun petHappinessKey(userId: String) = intPreferencesKey("pet_happiness_$userId")
    private fun petEnergyKey(userId: String) = intPreferencesKey("pet_energy_$userId")
    private fun petXpKey(userId: String) = intPreferencesKey("pet_care_xp_$userId")
    private fun petMilestonesKey(userId: String) = intPreferencesKey("pet_milestones_$userId")
    private fun autoReadKey(userId: String) = booleanPreferencesKey("auto_read_questions_$userId")
    private fun ownedStickersKey(userId: String) = stringSetPreferencesKey("owned_stickers_$userId")
    private fun favoriteStickerKey(userId: String) = stringPreferencesKey("favorite_sticker_$userId")
    private fun claimedStickerSetsKey(userId: String) = stringSetPreferencesKey("claimed_sticker_sets_$userId")
    private fun wordGameBestKey(userId: String) = intPreferencesKey("word_game_best_$userId")
    private fun claimedTimeErasKey(userId: String) = stringSetPreferencesKey("claimed_time_eras_$userId")
    private fun exploredPlanetsKey(userId: String) = stringSetPreferencesKey("explored_planets_$userId")
    private fun ecoPlacementsKey(userId: String) = stringSetPreferencesKey("eco_placements_$userId")
    private fun solvedEcoQuizzesKey(userId: String) = stringSetPreferencesKey("solved_eco_quizzes_$userId")
    private fun fractionGeoBestKey(userId: String) = intPreferencesKey("fraction_geo_best_$userId")
    private fun solvedTreasureIslandsKey(userId: String) = stringSetPreferencesKey("solved_treasure_islands_$userId")
    private fun storyTheaterCountKey(userId: String) = intPreferencesKey("story_theater_count_$userId")
    private fun dailyDateKey(userId: String) = stringPreferencesKey("daily_quests_date_$userId")
    private fun dailyQuizKey(userId: String) = booleanPreferencesKey("daily_quiz_done_$userId")
    private fun dailyExploreKey(userId: String) = booleanPreferencesKey("daily_explore_done_$userId")
    private fun dailyPlayKey(userId: String) = booleanPreferencesKey("daily_play_done_$userId")
    private fun dailyClaimedKey(userId: String) = stringPreferencesKey("daily_reward_claimed_date_$userId")
    private fun appThemeKey(userId: String) = stringPreferencesKey("app_theme_id_$userId")
    private fun activeStudyDatesKey(userId: String) = stringSetPreferencesKey("active_study_dates_$userId")
    private fun weeklyActivityKey(userId: String) = stringSetPreferencesKey("weekly_activity_entries_$userId")
    private fun weeklyClaimedPrefKey(userId: String) = stringPreferencesKey("weekly_claimed_key_$userId")
    private fun mistakeKeysPref(userId: String) = stringSetPreferencesKey("mistake_question_keys_$userId")
    private fun savedArtworksKey(userId: String) = stringPreferencesKey("saved_artworks_json_$userId")
    private fun savedTheaterScenesKey(userId: String) = stringPreferencesKey("saved_theater_scenes_json_$userId")
    private fun dailyGoalKey(userId: String) = intPreferencesKey("daily_lesson_goal_$userId")
    private fun codingLevelsKey(userId: String) = stringSetPreferencesKey("cleared_coding_levels_$userId")
    private fun mathShopKey(userId: String) = intPreferencesKey("math_shop_solved_$userId")
    private fun dictationCountKey(userId: String) = intPreferencesKey("dictation_solved_$userId")

    fun observeExtras(userId: String): Flow<StudentExtrasState> =
        context.kuizeDataStore.data.map { prefs ->
            StudentExtrasState(
                spentStars = prefs[spentKey(userId)] ?: 0L,
                unlockedItemIds = prefs[unlockedKey(userId)] ?: emptySet(),
                equippedHatId = prefs[hatKey(userId)] ?: "",
                equippedGlassesId = prefs[glassesKey(userId)] ?: "",
                equippedCompanionId = prefs[companionKey(userId)] ?: "",
                equippedBackgroundId = prefs[bgKey(userId)] ?: "",
                blitzHighScore = prefs[blitzBestKey(userId)] ?: 0,
                claimedMapStopIds = prefs[mapClaimsKey(userId)] ?: emptySet(),
                solvedLabIds = prefs[solvedLabKey(userId)] ?: emptySet(),
                petName = prefs[petNameKey(userId)] ?: "Miku",
                petHappiness = prefs[petHappinessKey(userId)] ?: 72,
                petEnergy = prefs[petEnergyKey(userId)] ?: 76,
                petCareXp = prefs[petXpKey(userId)] ?: 0,
                petBonusMilestones = prefs[petMilestonesKey(userId)] ?: 0,
                autoReadQuestions = prefs[autoReadKey(userId)] ?: false,
                ownedStickerIds = prefs[ownedStickersKey(userId)] ?: emptySet(),
                favoriteStickerId = prefs[favoriteStickerKey(userId)] ?: "",
                claimedStickerSetIds = prefs[claimedStickerSetsKey(userId)] ?: emptySet(),
                wordGameBestScore = prefs[wordGameBestKey(userId)] ?: 0,
                claimedTimeEraIds = prefs[claimedTimeErasKey(userId)] ?: emptySet(),
                exploredPlanetIds = prefs[exploredPlanetsKey(userId)] ?: emptySet(),
                ecoCityPlacements = prefs[ecoPlacementsKey(userId)] ?: emptySet(),
                solvedEcoQuizIds = prefs[solvedEcoQuizzesKey(userId)] ?: emptySet(),
                fractionGeoBestScore = prefs[fractionGeoBestKey(userId)] ?: 0,
                solvedTreasureIslandIds = prefs[solvedTreasureIslandsKey(userId)] ?: emptySet(),
                storyTheaterCreations = prefs[storyTheaterCountKey(userId)] ?: 0,
                dailyQuestsDate = prefs[dailyDateKey(userId)] ?: "",
                dailyQuizDone = prefs[dailyQuizKey(userId)] ?: false,
                dailyExploreDone = prefs[dailyExploreKey(userId)] ?: false,
                dailyPlayDone = prefs[dailyPlayKey(userId)] ?: false,
                dailyRewardClaimedDate = prefs[dailyClaimedKey(userId)] ?: "",
                appThemeId = prefs[appThemeKey(userId)] ?: AppThemeStyle.SKY.id,
                activeStudyDates = prefs[activeStudyDatesKey(userId)] ?: emptySet(),
                weeklyActivityEntries = prefs[weeklyActivityKey(userId)] ?: emptySet(),
                weeklyClaimedKey = prefs[weeklyClaimedPrefKey(userId)] ?: "",
                mistakeQuestionKeys = prefs[mistakeKeysPref(userId)] ?: emptySet(),
                savedArtworksJson = prefs[savedArtworksKey(userId)] ?: "[]",
                savedTheaterScenesJson = prefs[savedTheaterScenesKey(userId)] ?: "[]",
                dailyLessonGoal = prefs[dailyGoalKey(userId)] ?: 2,
                clearedCodingLevels = prefs[codingLevelsKey(userId)] ?: emptySet(),
                mathShopSolvedCount = prefs[mathShopKey(userId)] ?: 0,
                dictationSolvedCount = prefs[dictationCountKey(userId)] ?: 0
            )
        }

    suspend fun purchaseAndEquip(
        userId: String,
        item: MascotShopItem,
        totalStars: Long
    ): Boolean {
        var success = false
        context.kuizeDataStore.edit { prefs ->
            val currentUnlocked = prefs[unlockedKey(userId)] ?: emptySet()
            val currentSpent = prefs[spentKey(userId)] ?: 0L
            val available = (totalStars - currentSpent).coerceAtLeast(0L)

            if (item.id in currentUnlocked) {
                setEquippedPref(prefs, userId, item.category, item.id)
                success = true
            } else if (available >= item.costStars) {
                prefs[spentKey(userId)] = currentSpent + item.costStars
                prefs[unlockedKey(userId)] = currentUnlocked + item.id
                setEquippedPref(prefs, userId, item.category, item.id)
                success = true
            }
        }
        return success
    }

    suspend fun toggleEquip(userId: String, item: MascotShopItem) {
        context.kuizeDataStore.edit { prefs ->
            val key = categoryKey(userId, item.category)
            val current = prefs[key] ?: ""
            prefs[key] = if (current == item.id) "" else item.id
        }
    }

    suspend fun recordBlitzScore(userId: String, score: Int): Boolean {
        var isNewRecord = false
        context.kuizeDataStore.edit { prefs ->
            val prev = prefs[blitzBestKey(userId)] ?: 0
            if (score > prev) {
                prefs[blitzBestKey(userId)] = score
                isNewRecord = true
            }
        }
        return isNewRecord
    }

    suspend fun claimMapStop(userId: String, stopId: String): Boolean {
        var newlyClaimed = false
        context.kuizeDataStore.edit { prefs ->
            val existing = prefs[mapClaimsKey(userId)] ?: emptySet()
            if (stopId !in existing) {
                prefs[mapClaimsKey(userId)] = existing + stopId
                newlyClaimed = true
            }
        }
        return newlyClaimed
    }

    suspend fun markLabSolved(userId: String, experimentId: String): Boolean {
        var newlySolved = false
        context.kuizeDataStore.edit { prefs ->
            val existing = prefs[solvedLabKey(userId)] ?: emptySet()
            if (experimentId !in existing) {
                prefs[solvedLabKey(userId)] = existing + experimentId
                newlySolved = true
            }
        }
        return newlySolved
    }

    suspend fun renamePet(userId: String, newName: String) {
        val clean = newName.trim().ifBlank { "Miku" }.take(20)
        context.kuizeDataStore.edit { prefs ->
            prefs[petNameKey(userId)] = clean
        }
    }

    suspend fun interactWithPet(userId: String, action: PetCareAction): PetCareResult {
        var result = PetCareResult(72, 76, 0, 0L)
        context.kuizeDataStore.edit { prefs ->
            val curHappy = prefs[petHappinessKey(userId)] ?: 72
            val curEnergy = prefs[petEnergyKey(userId)] ?: 76
            val curXp = prefs[petXpKey(userId)] ?: 0
            val curMilestones = prefs[petMilestonesKey(userId)] ?: 0

            val (dHappy, dEnergy, baseXp) = when (action) {
                PetCareAction.FEED -> Triple(8, 18, 8)
                PetCareAction.PLAY -> Triple(16, -6, 10)
                PetCareAction.PET -> Triple(14, 4, 6)
            }

            val nextHappy = (curHappy + dHappy).coerceIn(20, 100)
            val nextEnergy = (curEnergy + dEnergy).coerceIn(20, 100)
            val effectiveXp = if (curHappy >= 98 && curEnergy >= 98 && action != PetCareAction.PLAY) 2 else baseXp
            val nextXp = curXp + effectiveXp

            val reachedMilestone = nextXp / 30
            val bonusStars = if (reachedMilestone > curMilestones && curMilestones < 12) {
                prefs[petMilestonesKey(userId)] = curMilestones + 1
                5L
            } else {
                0L
            }

            prefs[petHappinessKey(userId)] = nextHappy
            prefs[petEnergyKey(userId)] = nextEnergy
            prefs[petXpKey(userId)] = nextXp
            result = PetCareResult(nextHappy, nextEnergy, nextXp, bonusStars)
        }
        return result
    }

    suspend fun setAutoReadQuestions(userId: String, enabled: Boolean) {
        context.kuizeDataStore.edit { prefs ->
            prefs[autoReadKey(userId)] = enabled
        }
    }

    suspend fun buySticker(
        userId: String,
        sticker: StickerItem,
        totalStars: Long
    ): StickerPurchaseResult {
        var result = StickerPurchaseResult(success = false)
        context.kuizeDataStore.edit { prefs ->
            val owned = prefs[ownedStickersKey(userId)] ?: emptySet()
            if (sticker.id in owned) {
                result = StickerPurchaseResult(success = true, alreadyOwned = true)
                return@edit
            }
            val currentSpent = prefs[spentKey(userId)] ?: 0L
            val available = (totalStars - currentSpent).coerceAtLeast(0L)
            if (available >= sticker.costStars) {
                val nextOwned = owned + sticker.id
                prefs[spentKey(userId)] = currentSpent + sticker.costStars
                prefs[ownedStickersKey(userId)] = nextOwned
                if ((prefs[favoriteStickerKey(userId)] ?: "").isBlank()) {
                    prefs[favoriteStickerKey(userId)] = sticker.id
                }
                val claimedSets = prefs[claimedStickerSetsKey(userId)] ?: emptySet()
                val completedSet = checkNewlyCompletedSet(sticker.set, nextOwned, claimedSets)
                if (completedSet != null) {
                    prefs[claimedStickerSetsKey(userId)] = claimedSets + completedSet.id
                }
                result = StickerPurchaseResult(
                    success = true,
                    alreadyOwned = false,
                    newlyCompletedSet = completedSet
                )
            }
        }
        return result
    }

    suspend fun openMysteryStickerPack(
        userId: String,
        totalStars: Long
    ): MysteryPackResult {
        var result = MysteryPackResult(success = false)
        context.kuizeDataStore.edit { prefs ->
            val owned = prefs[ownedStickersKey(userId)] ?: emptySet()
            val unowned = StickerCatalog.stickers.filter { it.id !in owned }
            if (unowned.isEmpty()) {
                result = MysteryPackResult(success = false, allCollected = true)
                return@edit
            }
            val currentSpent = prefs[spentKey(userId)] ?: 0L
            val available = (totalStars - currentSpent).coerceAtLeast(0L)
            if (available < StickerCatalog.MYSTERY_PACK_COST) {
                result = MysteryPackResult(success = false, allCollected = false)
                return@edit
            }

            val picked = unowned.random()
            val nextOwned = owned + picked.id
            prefs[spentKey(userId)] = currentSpent + StickerCatalog.MYSTERY_PACK_COST
            prefs[ownedStickersKey(userId)] = nextOwned
            if ((prefs[favoriteStickerKey(userId)] ?: "").isBlank()) {
                prefs[favoriteStickerKey(userId)] = picked.id
            }
            val claimedSets = prefs[claimedStickerSetsKey(userId)] ?: emptySet()
            val completedSet = checkNewlyCompletedSet(picked.set, nextOwned, claimedSets)
            if (completedSet != null) {
                prefs[claimedStickerSetsKey(userId)] = claimedSets + completedSet.id
            }
            result = MysteryPackResult(
                success = true,
                sticker = picked,
                allCollected = false,
                newlyCompletedSet = completedSet
            )
        }
        return result
    }

    suspend fun setFavoriteSticker(userId: String, stickerId: String) {
        context.kuizeDataStore.edit { prefs ->
            val current = prefs[favoriteStickerKey(userId)] ?: ""
            prefs[favoriteStickerKey(userId)] = if (current == stickerId) "" else stickerId
        }
    }

    private fun checkNewlyCompletedSet(
        set: StickerSet,
        ownedIds: Set<String>,
        claimedSets: Set<String>
    ): StickerSet? {
        if (set.id in claimedSets) return null
        val setStickers = StickerCatalog.bySet(set)
        return if (setStickers.isNotEmpty() && setStickers.all { it.id in ownedIds }) set else null
    }

    suspend fun recordWordGameScore(userId: String, score: Int): Boolean {
        var isNewRecord = false
        context.kuizeDataStore.edit { prefs ->
            val prev = prefs[wordGameBestKey(userId)] ?: 0
            if (score > prev) {
                prefs[wordGameBestKey(userId)] = score
                isNewRecord = true
            }
        }
        return isNewRecord
    }

    suspend fun claimTimeEra(userId: String, eraId: String): Boolean {
        var newlyClaimed = false
        context.kuizeDataStore.edit { prefs ->
            val existing = prefs[claimedTimeErasKey(userId)] ?: emptySet()
            if (eraId !in existing) {
                prefs[claimedTimeErasKey(userId)] = existing + eraId
                newlyClaimed = true
            }
        }
        return newlyClaimed
    }

    suspend fun markPlanetExplored(userId: String, planetId: String): Boolean {
        var newlySolved = false
        context.kuizeDataStore.edit { prefs ->
            val existing = prefs[exploredPlanetsKey(userId)] ?: emptySet()
            if (planetId !in existing) {
                prefs[exploredPlanetsKey(userId)] = existing + planetId
                newlySolved = true
            }
        }
        return newlySolved
    }

    suspend fun setEcoCityPlacement(userId: String, slotIndex: Int, structureId: String) {
        context.kuizeDataStore.edit { prefs ->
            val existing = (prefs[ecoPlacementsKey(userId)] ?: emptySet())
                .filterNot { it.startsWith("$slotIndex:") }
                .toSet()
            prefs[ecoPlacementsKey(userId)] = existing + "$slotIndex:$structureId"
        }
    }

    suspend fun markEcoQuizSolved(userId: String, quizId: String): Boolean {
        var newlySolved = false
        context.kuizeDataStore.edit { prefs ->
            val existing = prefs[solvedEcoQuizzesKey(userId)] ?: emptySet()
            if (quizId !in existing) {
                prefs[solvedEcoQuizzesKey(userId)] = existing + quizId
                newlySolved = true
            }
        }
        return newlySolved
    }

    suspend fun recordFractionGeoScore(userId: String, score: Int): Boolean {
        var isNewRecord = false
        context.kuizeDataStore.edit { prefs ->
            val prev = prefs[fractionGeoBestKey(userId)] ?: 0
            if (score > prev) {
                prefs[fractionGeoBestKey(userId)] = score
                isNewRecord = true
            }
        }
        return isNewRecord
    }

    suspend fun claimTreasureIsland(userId: String, islandId: String): Boolean {
        var newlyClaimed = false
        context.kuizeDataStore.edit { prefs ->
            val existing = prefs[solvedTreasureIslandsKey(userId)] ?: emptySet()
            if (islandId !in existing) {
                prefs[solvedTreasureIslandsKey(userId)] = existing + islandId
                newlyClaimed = true
            }
        }
        return newlyClaimed
    }

    suspend fun incrementStoryTheaterCreations(userId: String): Int {
        var count = 0
        context.kuizeDataStore.edit { prefs ->
            val next = (prefs[storyTheaterCountKey(userId)] ?: 0) + 1
            prefs[storyTheaterCountKey(userId)] = next
            count = next
        }
        return count
    }

    suspend fun markDailyQuestStep(userId: String, todayDate: String, step: String) {
        context.kuizeDataStore.edit { prefs ->
            val storedDate = prefs[dailyDateKey(userId)] ?: ""
            if (storedDate != todayDate) {
                prefs[dailyDateKey(userId)] = todayDate
                prefs[dailyQuizKey(userId)] = false
                prefs[dailyExploreKey(userId)] = false
                prefs[dailyPlayKey(userId)] = false
            }
            when (step) {
                "quiz" -> prefs[dailyQuizKey(userId)] = true
                "explore" -> prefs[dailyExploreKey(userId)] = true
                "play" -> prefs[dailyPlayKey(userId)] = true
            }
        }
    }

    suspend fun claimDailyQuestChest(userId: String, todayDate: String): Boolean {
        var claimedNow = false
        context.kuizeDataStore.edit { prefs ->
            val storedDate = prefs[dailyDateKey(userId)] ?: ""
            val claimedDate = prefs[dailyClaimedKey(userId)] ?: ""
            val allDone = storedDate == todayDate &&
                (prefs[dailyQuizKey(userId)] ?: false) &&
                (prefs[dailyExploreKey(userId)] ?: false) &&
                (prefs[dailyPlayKey(userId)] ?: false)
            if (allDone && claimedDate != todayDate) {
                prefs[dailyClaimedKey(userId)] = todayDate
                claimedNow = true
            }
        }
        return claimedNow
    }

    suspend fun setAppTheme(userId: String, themeId: String) {
        context.kuizeDataStore.edit { prefs ->
            prefs[appThemeKey(userId)] = themeId
        }
    }

    suspend fun recordStudyActivity(
        userId: String,
        todayDate: String,
        weekKey: String,
        activityTag: String
    ) {
        context.kuizeDataStore.edit { prefs ->
            val dates = (prefs[activeStudyDatesKey(userId)] ?: emptySet()).toMutableSet()
            dates.add(todayDate)
            if (dates.size > 45) {
                val sorted = dates.sortedDescending().take(45).toSet()
                prefs[activeStudyDatesKey(userId)] = sorted
            } else {
                prefs[activeStudyDatesKey(userId)] = dates
            }

            val weekEntries = (prefs[weeklyActivityKey(userId)] ?: emptySet())
                .filter { it.startsWith("$weekKey:") }
                .toMutableSet()
            weekEntries.add("$weekKey:$activityTag")
            prefs[weeklyActivityKey(userId)] = weekEntries
        }
    }

    suspend fun claimWeeklyChallenge(userId: String, weekKey: String): Boolean {
        var claimedNow = false
        context.kuizeDataStore.edit { prefs ->
            val weekEntries = prefs[weeklyActivityKey(userId)] ?: emptySet()
            val count = weekEntries.count { it.startsWith("$weekKey:") }
            val alreadyClaimed = prefs[weeklyClaimedPrefKey(userId)] == weekKey
            if (count >= 3 && !alreadyClaimed) {
                prefs[weeklyClaimedPrefKey(userId)] = weekKey
                claimedNow = true
            }
        }
        return claimedNow
    }

    suspend fun addMistakeKey(userId: String, questionKey: String) {
        context.kuizeDataStore.edit { prefs ->
            val existing = prefs[mistakeKeysPref(userId)] ?: emptySet()
            if (questionKey !in existing) {
                prefs[mistakeKeysPref(userId)] = existing + questionKey
            }
        }
    }

    suspend fun removeMistakeKey(userId: String, questionKey: String) {
        context.kuizeDataStore.edit { prefs ->
            val existing = prefs[mistakeKeysPref(userId)] ?: emptySet()
            if (questionKey in existing) {
                prefs[mistakeKeysPref(userId)] = existing - questionKey
            }
        }
    }

    suspend fun saveArtwork(userId: String, artwork: SavedArtwork) {
        context.kuizeDataStore.edit { prefs ->
            val current = CreationsJsonCodec.decodeArtworks(prefs[savedArtworksKey(userId)] ?: "[]")
            val updated = listOf(artwork) + current.filterNot { it.id == artwork.id }
            prefs[savedArtworksKey(userId)] = CreationsJsonCodec.encodeArtworks(updated)
        }
    }

    suspend fun deleteArtwork(userId: String, artworkId: String) {
        context.kuizeDataStore.edit { prefs ->
            val current = CreationsJsonCodec.decodeArtworks(prefs[savedArtworksKey(userId)] ?: "[]")
            val updated = current.filterNot { it.id == artworkId }
            prefs[savedArtworksKey(userId)] = CreationsJsonCodec.encodeArtworks(updated)
        }
    }

    suspend fun saveTheaterScene(userId: String, scene: SavedTheaterScene) {
        context.kuizeDataStore.edit { prefs ->
            val current = CreationsJsonCodec.decodeTheaterScenes(prefs[savedTheaterScenesKey(userId)] ?: "[]")
            val updated = listOf(scene) + current.filterNot { it.id == scene.id }
            prefs[savedTheaterScenesKey(userId)] = CreationsJsonCodec.encodeTheaterScenes(updated)
        }
    }

    suspend fun deleteTheaterScene(userId: String, sceneId: String) {
        context.kuizeDataStore.edit { prefs ->
            val current = CreationsJsonCodec.decodeTheaterScenes(prefs[savedTheaterScenesKey(userId)] ?: "[]")
            val updated = current.filterNot { it.id == sceneId }
            prefs[savedTheaterScenesKey(userId)] = CreationsJsonCodec.encodeTheaterScenes(updated)
        }
    }

    suspend fun setDailyLessonGoal(userId: String, goal: Int) {
        context.kuizeDataStore.edit { prefs ->
            prefs[dailyGoalKey(userId)] = goal.coerceIn(1, 10)
        }
    }

    suspend fun markCodingLevelCleared(userId: String, levelId: String): Boolean {
        var newlyCleared = false
        context.kuizeDataStore.edit { prefs ->
            val existing = prefs[codingLevelsKey(userId)] ?: emptySet()
            if (levelId !in existing) {
                prefs[codingLevelsKey(userId)] = existing + levelId
                newlyCleared = true
            }
        }
        return newlyCleared
    }

    suspend fun incrementMathShopSolved(userId: String): Int {
        var next = 0
        context.kuizeDataStore.edit { prefs ->
            next = (prefs[mathShopKey(userId)] ?: 0) + 1
            prefs[mathShopKey(userId)] = next
        }
        return next
    }

    suspend fun incrementDictationSolved(userId: String): Int {
        var next = 0
        context.kuizeDataStore.edit { prefs ->
            next = (prefs[dictationCountKey(userId)] ?: 0) + 1
            prefs[dictationCountKey(userId)] = next
        }
        return next
    }

    suspend fun resetExtras(userId: String) {
        context.kuizeDataStore.edit { prefs ->
            prefs.remove(spentKey(userId))
            prefs.remove(unlockedKey(userId))
            prefs.remove(hatKey(userId))
            prefs.remove(glassesKey(userId))
            prefs.remove(companionKey(userId))
            prefs.remove(bgKey(userId))
            prefs.remove(blitzBestKey(userId))
            prefs.remove(mapClaimsKey(userId))
            prefs.remove(solvedLabKey(userId))
            prefs.remove(petNameKey(userId))
            prefs.remove(petHappinessKey(userId))
            prefs.remove(petEnergyKey(userId))
            prefs.remove(petXpKey(userId))
            prefs.remove(petMilestonesKey(userId))
            prefs.remove(autoReadKey(userId))
            prefs.remove(ownedStickersKey(userId))
            prefs.remove(favoriteStickerKey(userId))
            prefs.remove(claimedStickerSetsKey(userId))
            prefs.remove(wordGameBestKey(userId))
            prefs.remove(claimedTimeErasKey(userId))
            prefs.remove(exploredPlanetsKey(userId))
            prefs.remove(ecoPlacementsKey(userId))
            prefs.remove(solvedEcoQuizzesKey(userId))
            prefs.remove(fractionGeoBestKey(userId))
            prefs.remove(solvedTreasureIslandsKey(userId))
            prefs.remove(storyTheaterCountKey(userId))
            prefs.remove(dailyDateKey(userId))
            prefs.remove(dailyQuizKey(userId))
            prefs.remove(dailyExploreKey(userId))
            prefs.remove(dailyPlayKey(userId))
            prefs.remove(dailyClaimedKey(userId))
            prefs.remove(appThemeKey(userId))
            prefs.remove(activeStudyDatesKey(userId))
            prefs.remove(weeklyActivityKey(userId))
            prefs.remove(weeklyClaimedPrefKey(userId))
            prefs.remove(mistakeKeysPref(userId))
            prefs.remove(savedArtworksKey(userId))
            prefs.remove(savedTheaterScenesKey(userId))
            prefs.remove(dailyGoalKey(userId))
            prefs.remove(codingLevelsKey(userId))
            prefs.remove(mathShopKey(userId))
            prefs.remove(dictationCountKey(userId))
        }
    }

    private fun categoryKey(userId: String, category: ShopCategory) = when (category) {
        ShopCategory.HAT -> hatKey(userId)
        ShopCategory.GLASSES -> glassesKey(userId)
        ShopCategory.COMPANION -> companionKey(userId)
        ShopCategory.BACKGROUND -> bgKey(userId)
    }

    private fun setEquippedPref(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        userId: String,
        category: ShopCategory,
        itemId: String
    ) {
        prefs[categoryKey(userId, category)] = itemId
    }
}
