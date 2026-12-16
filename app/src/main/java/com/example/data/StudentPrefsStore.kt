package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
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

data class StudentExtrasState(
    val spentStars: Long = 0L,
    val unlockedItemIds: Set<String> = emptySet(),
    val equippedHatId: String = "",
    val equippedGlassesId: String = "",
    val equippedCompanionId: String = "",
    val equippedBackgroundId: String = "",
    val blitzHighScore: Int = 0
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

    fun observeExtras(userId: String): Flow<StudentExtrasState> =
        context.kuizeDataStore.data.map { prefs ->
            StudentExtrasState(
                spentStars = prefs[spentKey(userId)] ?: 0L,
                unlockedItemIds = prefs[unlockedKey(userId)] ?: emptySet(),
                equippedHatId = prefs[hatKey(userId)] ?: "",
                equippedGlassesId = prefs[glassesKey(userId)] ?: "",
                equippedCompanionId = prefs[companionKey(userId)] ?: "",
                equippedBackgroundId = prefs[bgKey(userId)] ?: "",
                blitzHighScore = prefs[blitzBestKey(userId)] ?: 0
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

    suspend fun resetExtras(userId: String) {
        context.kuizeDataStore.edit { prefs ->
            prefs.remove(spentKey(userId))
            prefs.remove(unlockedKey(userId))
            prefs.remove(hatKey(userId))
            prefs.remove(glassesKey(userId))
            prefs.remove(companionKey(userId))
            prefs.remove(bgKey(userId))
            prefs.remove(blitzBestKey(userId))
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
