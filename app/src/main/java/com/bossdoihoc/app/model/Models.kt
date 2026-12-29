package com.bossdoihoc.app.model

enum class PetType(val id: String, val label: String, val defaultName: String) {
    CAT("cat", "Mèo", "Boss Mèo"),
    DOG("dog", "Chó", "Boss Chó");

    companion object {
        fun fromId(id: String?): PetType =
            entries.find { it.id == id } ?: CAT
    }
}

enum class PetMood(val label: String, val emoji: String) {
    HAPPY("Vui", "😄"),
    HUNGRY("Đói", "🥺"),
    SAD("Dỗi", "😤"),
    SLEEPY("Ngủ", "😴")
}

enum class EvolutionStage(
    val level: Int,
    val minWords: Int,
    val maxWords: Int?,
    val catTitle: String,
    val dogTitle: String
) {
    STAGE_1(1, 0, 19, "Mèo con", "Chó con"),
    STAGE_2(2, 20, 49, "Mèo lớn", "Chó lớn"),
    STAGE_3(3, 50, null, "Mèo Hoàng Gia", "Chó Hoàng Gia");

    fun titleFor(petType: PetType): String =
        if (petType == PetType.CAT) catTitle else dogTitle

    companion object {
        fun fromMasteredCount(count: Int): EvolutionStage = when {
            count >= 50 -> STAGE_3
            count >= 20 -> STAGE_2
            else -> STAGE_1
        }
    }
}

data class VocabWord(
    val id: Int,
    val hanzi: String,
    val pinyin: String,
    val meaning: String,
    val hskLevel: Int,
    val topic: String,
    val exampleHanzi: String? = null,
    val examplePinyin: String? = null,
    val exampleMeaning: String? = null
)

enum class QuestionType(val label: String) {
    PICK_MEANING("Chọn nghĩa"),
    PICK_HANZI("Chọn chữ"),
    ODD_ONE_OUT("Kẻ lạc loài")
}

data class QuizQuestion(
    val index: Int,
    val type: QuestionType,
    val prompt: String,
    val promptPinyin: String? = null,
    val hskLevel: Int,
    val topic: String,
    val options: List<String>,
    val optionSubtitles: List<String> = emptyList(),
    val correctIndex: Int,
    val targetWord: VocabWord,
    val explanation: String
)

enum class ShopTab(val label: String) {
    FOOD("Đồ ăn"),
    ACCESSORY("Phụ kiện"),
    DECOR("Trang trí")
}

data class FoodItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val fullnessGain: Int,
    val clearsSulk: Boolean = false,
    val moodBoost: Boolean = false,
    val emoji: String
)

data class WearableItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val emoji: String
)

data class DecorItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val emoji: String
)

data class GameState(
    val onboarded: Boolean = false,
    val petType: PetType = PetType.CAT,
    val petName: String = PetType.CAT.defaultName,
    val selectedHskFilter: Int = 1, // 1..5, hoặc 0 = Trộn tất cả
    val coins: Int = 0,
    val fullness: Int = 35,
    val isSulking: Boolean = false,
    val isSleeping: Boolean = false,
    val xp: Int = 0,
    val studyStreak: Int = 0,
    val lastStudyDate: String? = null, // yyyy-MM-dd
    val foodInventory: Map<String, Int> = emptyMap(),
    val masteredWordIds: Set<Int> = emptySet(),
    val ownedAccessories: Set<String> = emptySet(),
    val equippedAccessories: Set<String> = emptySet(),
    val ownedDecor: Set<String> = emptySet(),
    val activeDecor: Set<String> = emptySet(),
    val lastActiveTimestamp: Long = System.currentTimeMillis(),
    val justEvolvedTo: Int? = null,
    val lastReactionMessage: String? = null
) {
    val evolutionStage: EvolutionStage
        get() = EvolutionStage.fromMasteredCount(masteredWordIds.size)

    val xpInLevel: Int
        get() = xp % 100

    val totalFoodCount: Int
        get() = foodInventory.values.sum()

    val mood: PetMood
        get() = when {
            isSleeping -> PetMood.SLEEPY
            isSulking -> PetMood.SAD
            fullness < 30 -> PetMood.HUNGRY
            else -> PetMood.HAPPY
        }
}
