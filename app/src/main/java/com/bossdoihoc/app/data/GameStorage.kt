package com.bossdoihoc.app.data

import android.content.Context
import android.content.SharedPreferences
import com.bossdoihoc.app.model.GameState
import com.bossdoihoc.app.model.PetType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class GameStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun load(): GameState {
        val onboarded = prefs.getBoolean(KEY_ONBOARDED, false)
        val petType = PetType.fromId(prefs.getString(KEY_PET_TYPE, PetType.CAT.id))
        val petName = prefs.getString(KEY_PET_NAME, petType.defaultName) ?: petType.defaultName
        val selectedHsk = prefs.getInt(KEY_SELECTED_HSK, 1)
        val coins = prefs.getInt(KEY_COINS, 0)
        var fullness = prefs.getInt(KEY_FULLNESS, 35)
        var isSulking = prefs.getBoolean(KEY_SULKING, false)
        val isSleeping = prefs.getBoolean(KEY_SLEEPING, false)
        val masteredIds = prefs.getStringSet(KEY_MASTERED, emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
        val xp = prefs.getInt(KEY_XP, masteredIds.size * 10)
        val streak = prefs.getInt(KEY_STREAK, 0)
        val lastStudyDate = prefs.getString(KEY_LAST_STUDY_DATE, null)
        val foodInventory = mutableMapOf<String, Int>()
        ShopData.foodItems.forEach { item ->
            val qty = prefs.getInt(KEY_FOOD_PREFIX + item.id, 0)
            if (qty > 0) foodInventory[item.id] = qty
        }
        fun migrateAcc(raw: Set<String>?): Set<String> =
            raw?.map {
                when (it) {
                    "beanie" -> "gold_collar"
                    "cape" -> "earrings"
                    else -> it
                }
            }?.toSet() ?: emptySet()
        val ownedAcc = migrateAcc(prefs.getStringSet(KEY_OWNED_ACC, emptySet()))
        val equippedAcc = migrateAcc(prefs.getStringSet(KEY_EQUIPPED_ACC, emptySet()))
        val ownedDecor = prefs.getStringSet(KEY_OWNED_DECOR, emptySet())?.toSet() ?: emptySet()
        val activeDecor = prefs.getStringSet(KEY_ACTIVE_DECOR, emptySet())?.toSet() ?: emptySet()
        val now = System.currentTimeMillis()
        val lastActive = prefs.getLong(KEY_LAST_ACTIVE, now)

        if (onboarded) {
            val elapsedMs = (now - lastActive).coerceAtLeast(0L)
            val elapsedHours = elapsedMs / TimeUnit.HOURS.toMillis(1).toFloat()
            if (elapsedHours >= 1f) {
                val decay = (elapsedHours * 3.5f).toInt()
                fullness = (fullness - decay).coerceIn(0, 100)
            }
            if (elapsedHours >= 12f) {
                isSulking = true
            }
        }

        return GameState(
            onboarded = onboarded,
            petType = petType,
            petName = petName,
            selectedHskFilter = selectedHsk,
            coins = coins,
            fullness = fullness,
            isSulking = isSulking,
            isSleeping = isSleeping,
            xp = xp,
            studyStreak = streak,
            lastStudyDate = lastStudyDate,
            foodInventory = foodInventory,
            masteredWordIds = masteredIds,
            ownedAccessories = ownedAcc,
            equippedAccessories = equippedAcc,
            ownedDecor = ownedDecor,
            activeDecor = activeDecor,
            lastActiveTimestamp = lastActive
        )
    }

    fun save(state: GameState) {
        val editor = prefs.edit()
            .putBoolean(KEY_ONBOARDED, state.onboarded)
            .putString(KEY_PET_TYPE, state.petType.id)
            .putString(KEY_PET_NAME, state.petName)
            .putInt(KEY_SELECTED_HSK, state.selectedHskFilter)
            .putInt(KEY_COINS, state.coins)
            .putInt(KEY_FULLNESS, state.fullness)
            .putBoolean(KEY_SULKING, state.isSulking)
            .putBoolean(KEY_SLEEPING, state.isSleeping)
            .putInt(KEY_XP, state.xp)
            .putInt(KEY_STREAK, state.studyStreak)
            .putString(KEY_LAST_STUDY_DATE, state.lastStudyDate)
            .putStringSet(KEY_MASTERED, state.masteredWordIds.map { it.toString() }.toSet())
            .putStringSet(KEY_OWNED_ACC, state.ownedAccessories)
            .putStringSet(KEY_EQUIPPED_ACC, state.equippedAccessories)
            .putStringSet(KEY_OWNED_DECOR, state.ownedDecor)
            .putStringSet(KEY_ACTIVE_DECOR, state.activeDecor)
            .putLong(KEY_LAST_ACTIVE, state.lastActiveTimestamp)

        ShopData.foodItems.forEach { item ->
            editor.putInt(KEY_FOOD_PREFIX + item.id, state.foodInventory[item.id] ?: 0)
        }
        editor.apply()
    }

    fun reset() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREF_NAME = "boss_doi_hoc_prefs"
        private const val KEY_ONBOARDED = "onboarded"
        private const val KEY_PET_TYPE = "pet_type"
        private const val KEY_PET_NAME = "pet_name"
        private const val KEY_SELECTED_HSK = "selected_hsk"
        private const val KEY_COINS = "coins"
        private const val KEY_FULLNESS = "fullness"
        private const val KEY_SULKING = "is_sulking"
        private const val KEY_SLEEPING = "is_sleeping"
        private const val KEY_XP = "xp"
        private const val KEY_STREAK = "study_streak"
        private const val KEY_LAST_STUDY_DATE = "last_study_date"
        private const val KEY_FOOD_PREFIX = "food_qty_"
        private const val KEY_MASTERED = "mastered_ids"
        private const val KEY_OWNED_ACC = "owned_acc"
        private const val KEY_EQUIPPED_ACC = "equipped_acc"
        private const val KEY_OWNED_DECOR = "owned_decor"
        private const val KEY_ACTIVE_DECOR = "active_decor"
        private const val KEY_LAST_ACTIVE = "last_active"

        fun computeNextStreak(currentStreak: Int, lastDate: String?): Pair<Int, String> {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val today = fmt.format(Date())
            if (lastDate == null) return 1 to today
            if (lastDate == today) return currentStreak.coerceAtLeast(1) to today
            return try {
                val prevMs = fmt.parse(lastDate)?.time ?: return 1 to today
                val currMs = fmt.parse(today)?.time ?: return 1 to today
                val diffDays = TimeUnit.MILLISECONDS.toDays(currMs - prevMs)
                if (diffDays == 1L) (currentStreak.coerceAtLeast(1) + 1) to today else 1 to today
            } catch (_: Exception) {
                1 to today
            }
        }
    }
}
