package com.bossdoihoc.app

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.bossdoihoc.app.audio.TtsHelper
import com.bossdoihoc.app.data.GameStorage
import com.bossdoihoc.app.data.QuizGenerator
import com.bossdoihoc.app.data.VocabData
import com.bossdoihoc.app.model.EvolutionStage
import com.bossdoihoc.app.model.FoodItem
import com.bossdoihoc.app.model.GameState
import com.bossdoihoc.app.model.QuizQuestion
import com.bossdoihoc.app.ui.components.FeedingPhase
import com.bossdoihoc.app.ui.components.FoodBagDialog
import com.bossdoihoc.app.ui.components.SettingsDialog
import com.bossdoihoc.app.ui.components.WardrobeDialog
import com.bossdoihoc.app.ui.screens.HomeScreen
import com.bossdoihoc.app.ui.screens.OnboardingScreen
import com.bossdoihoc.app.ui.screens.QuizScreen
import com.bossdoihoc.app.ui.screens.ShopScreen
import com.bossdoihoc.app.ui.screens.VocabBookScreen
import com.bossdoihoc.app.ui.theme.BossDoiHocTheme
import com.bossdoihoc.app.ui.theme.CreamBg
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

private enum class AppScreen {
    ONBOARDING,
    HOME,
    QUIZ,
    SHOP,
    VOCAB_BOOK
}

class MainActivity : ComponentActivity() {
    private lateinit var storage: GameStorage
    private lateinit var ttsHelper: TtsHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        VocabData.init(this)
        storage = GameStorage(this)
        ttsHelper = TtsHelper(this)

        setContent {
            BossDoiHocTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CreamBg
                ) {
                    BossDoiHocApp(
                        initialState = storage.load(),
                        onSaveState = { storage.save(it) },
                        onResetStorage = { storage.reset() },
                        onSpeak = { ttsHelper.speak(it) },
                        onShowMessage = { msg ->
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsHelper.shutdown()
    }
}

@Composable
private fun BossDoiHocApp(
    initialState: GameState,
    onSaveState: (GameState) -> Unit,
    onResetStorage: () -> Unit,
    onSpeak: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var gameState by remember { mutableStateOf(initialState) }
    var vocabVersion by remember { mutableIntStateOf(0) }
    var currentScreen by remember {
        mutableStateOf(if (initialState.onboarded) AppScreen.HOME else AppScreen.ONBOARDING)
    }
    var activeQuizQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var showSettings by remember { mutableStateOf(false) }
    var showFoodBag by remember { mutableStateOf(false) }
    var showWardrobe by remember { mutableStateOf(false) }
    var excitedTrigger by remember { mutableIntStateOf(0) }
    var feedingPhase by remember { mutableStateOf(FeedingPhase.IDLE) }
    var feedingItem by remember { mutableStateOf<FoodItem?>(null) }
    val scope = rememberCoroutineScope()

    val importVocabLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            var fileName = "vocab.json"
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) fileName = cursor.getString(idx) ?: fileName
                }
            }
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            if (content.isNullOrBlank()) {
                onShowMessage("Không đọc được nội dung file đã chọn.")
                return@rememberLauncherForActivityResult
            }
            val result = VocabData.parseAndSaveImport(context, fileName, content)
            result.onSuccess { count ->
                vocabVersion++
                onShowMessage("Đã nạp thành công $count từ vựng từ \"$fileName\"!")
            }.onFailure { err ->
                onShowMessage("Lỗi nhập file: ${err.message ?: "Định dạng không hợp lệ"}")
            }
        } catch (e: Exception) {
            onShowMessage("Không thể mở file: ${e.message ?: "Lỗi không xác định"}")
        }
    }

    val launchVocabImport = {
        importVocabLauncher.launch(arrayOf("application/json", "text/csv", "text/comma-separated-values", "text/plain", "*/*"))
    }

    val resetVocabToDefault = {
        val count = VocabData.resetToDefault(context)
        vocabVersion++
        onShowMessage("Đã khôi phục bộ từ vựng mặc định ($count từ)!")
    }

    fun updateState(newState: GameState) {
        gameState = newState
        onSaveState(newState)
    }

    fun feedFromBag(food: FoodItem) {
        val qty = gameState.foodInventory[food.id] ?: 0
        if (qty <= 0) {
            onShowMessage("Túi đồ đã hết ${food.name}! Hãy mua thêm ở Cửa hàng.")
            return
        }
        if (feedingPhase != FeedingPhase.IDLE) return

        // Từ chối khi đã no 100%, không mất đồ
        if (gameState.fullness >= 100) {
            showFoodBag = false
            feedingPhase = FeedingPhase.REFUSING
            updateState(
                gameState.copy(
                    isSleeping = false,
                    lastReactionMessage = "No căng 100% rồi, ta không ăn nổi nữa đâu!"
                )
            )
            onShowMessage("${gameState.petName} đã no 100%, không mất ${food.name}!")
            scope.launch {
                delay(650)
                feedingPhase = FeedingPhase.IDLE
            }
            return
        }

        // Hoạt cảnh: Rơi vào bát -> Boss nhai -> Tăng độ no & trừ số lượng
        showFoodBag = false
        feedingItem = food
        feedingPhase = FeedingPhase.DROPPING
        gameState = gameState.copy(
            isSleeping = false,
            lastReactionMessage = "Oa! ${food.name} rơi vào bát rồi!"
        )
        scope.launch {
            delay(620)
            feedingPhase = FeedingPhase.CHEWING
            gameState = gameState.copy(
                lastReactionMessage = "Măm măm măm... ${food.name} ngon tuyệt!"
            )
            delay(950)
            val currentQty = gameState.foodInventory[food.id] ?: 0
            if (currentQty > 0) {
                val nextFullness = (gameState.fullness + food.fullnessGain).coerceAtMost(100)
                val clearSulk = food.clearsSulk || nextFullness >= 60
                val nextInventory = gameState.foodInventory.toMutableMap()
                if (currentQty - 1 <= 0) nextInventory.remove(food.id) else nextInventory[food.id] = currentQty - 1

                val xpGain = if (food.moodBoost) 15 else 5
                updateState(
                    gameState.copy(
                        foodInventory = nextInventory,
                        fullness = nextFullness,
                        xp = gameState.xp + xpGain,
                        isSulking = if (clearSulk) false else gameState.isSulking,
                        isSleeping = false,
                        lastActiveTimestamp = System.currentTimeMillis(),
                        lastReactionMessage = when {
                            food.moodBoost -> "Oa! ${food.name} ngon ngất ngây! Tâm trạng ta phấn chấn hẳn lên! 💖✨"
                            food.clearsSulk -> "Ngon quá đi! Ăn ${food.name} là hết dỗi ngay! 💖"
                            else -> "Ăn xong rồi! Độ no tăng lên $nextFullness% nè!"
                        }
                    )
                )
                excitedTrigger++
                onShowMessage("${gameState.petName} đã ăn ${food.name} (+${food.fullnessGain}% no, +$xpGain XP)!")
            }
            feedingItem = null
            feedingPhase = FeedingPhase.IDLE
        }
    }

    when (currentScreen) {
        AppScreen.ONBOARDING -> {
            OnboardingScreen(
                onComplete = { petType, name, hskLevel ->
                    val newState = GameState(
                        onboarded = true,
                        petType = petType,
                        petName = name,
                        selectedHskFilter = hskLevel,
                        coins = 0,
                        fullness = 35,
                        isSulking = false,
                        isSleeping = false,
                        foodInventory = emptyMap(),
                        lastActiveTimestamp = System.currentTimeMillis(),
                        lastReactionMessage = "Bụng ta đói rồi (35%)! Học 10 câu kiếm xu mua đồ ăn cất túi nhé!"
                    )
                    updateState(newState)
                    currentScreen = AppScreen.HOME
                }
            )
        }

        AppScreen.HOME -> {
            HomeScreen(
                state = gameState,
                excitedTrigger = excitedTrigger,
                feedingPhase = feedingPhase,
                feedingItem = feedingItem,
                onSelectHsk = { level ->
                    updateState(gameState.copy(selectedHskFilter = level, lastReactionMessage = null))
                },
                onStartQuiz = {
                    activeQuizQuestions = QuizGenerator.generateQuiz(gameState.selectedHskFilter, 10)
                    currentScreen = AppScreen.QUIZ
                },
                onOpenShop = { currentScreen = AppScreen.SHOP },
                onOpenVocabBook = { currentScreen = AppScreen.VOCAB_BOOK },
                onOpenFoodBag = { showFoodBag = true },
                onOpenWardrobe = { showWardrobe = true },
                onOpenSettings = { showSettings = true },
                onToggleSleep = {
                    val nextSleep = !gameState.isSleeping
                    updateState(
                        gameState.copy(
                            isSleeping = nextSleep,
                            lastReactionMessage = if (nextSleep) {
                                "Zzz... Ta chợp mắt xíu nha!"
                            } else {
                                "Chào chủ nhân! Học bài thôi nào!"
                            }
                        )
                    )
                },
                onPetTap = {
                    val message = when {
                        gameState.isSleeping -> "Oáp... chủ nhân đánh thức ta rồi nè! 💖"
                        gameState.isSulking -> "Hứ... vuốt ve thế này thì bớt dỗi một chút thôi đó..."
                        else -> "Hihi nhột quá à! Yêu chủ nhân nhiều! 💖"
                    }
                    updateState(gameState.copy(isSleeping = false, lastReactionMessage = message))
                    excitedTrigger++
                }
            )
        }

        AppScreen.QUIZ -> {
            QuizScreen(
                questions = activeQuizQuestions,
                hskFilter = gameState.selectedHskFilter,
                petType = gameState.petType,
                petName = gameState.petName,
                previousMasteredCount = gameState.masteredWordIds.size,
                onSpeak = onSpeak,
                onFinish = { result ->
                    val oldStage = gameState.evolutionStage
                    val newMastered = gameState.masteredWordIds + result.masteredWordIds
                    val newStage = EvolutionStage.fromMasteredCount(newMastered.size)
                    val evolvedTo = if (newStage.level > oldStage.level) newStage.level else null
                    val xpGain = result.correctCount * 10 + if (result.bonusCoins > 0) 25 else 0
                    val (nextStreak, today) = GameStorage.computeNextStreak(
                        gameState.studyStreak,
                        gameState.lastStudyDate
                    )

                    val reaction = when {
                        evolvedTo != null ->
                            "Oa! Ta vừa tiến hóa lên Cấp $evolvedTo (${newStage.titleFor(gameState.petType)})!"
                        result.bonusCoins > 0 ->
                            "Đỉnh quá! Đúng 10/10 câu, ghé Cửa hàng mua đồ ăn cho ta đi!"
                        else ->
                            "Xong nhiệm vụ! Nhận +${result.coinsEarned} xu và +$xpGain XP nè!"
                    }

                    updateState(
                        gameState.copy(
                            coins = gameState.coins + result.coinsEarned,
                            xp = gameState.xp + xpGain,
                            studyStreak = nextStreak,
                            lastStudyDate = today,
                            masteredWordIds = newMastered,
                            isSulking = false,
                            isSleeping = false,
                            lastActiveTimestamp = System.currentTimeMillis(),
                            justEvolvedTo = evolvedTo,
                            lastReactionMessage = reaction
                        )
                    )
                    excitedTrigger++
                    currentScreen = AppScreen.HOME
                },
                onCancel = { currentScreen = AppScreen.HOME }
            )
        }

        AppScreen.SHOP -> {
            ShopScreen(
                state = gameState,
                onBuyFood = { food ->
                    // CHỈ mua cất vào Túi đồ, KHÔNG tự ăn và KHÔNG tăng độ no!
                    if (gameState.coins < food.price) {
                        val missing = food.price - gameState.coins
                        onShowMessage("Chưa đủ xu! Cần thêm $missing xu để mua ${food.name}.")
                    } else {
                        val nextQty = (gameState.foodInventory[food.id] ?: 0) + 1
                        val nextInv = gameState.foodInventory.toMutableMap().apply {
                            put(food.id, nextQty)
                        }
                        updateState(
                            gameState.copy(
                                coins = gameState.coins - food.price,
                                foodInventory = nextInv,
                                lastReactionMessage = "Yay! Đã có ${food.name} trong Túi đồ! Về phòng cho ta ăn nha!"
                            )
                        )
                        excitedTrigger++
                        onShowMessage("Đã mua ${food.name} cất vào Túi đồ (đang có x$nextQty)!")
                    }
                },
                onBuyOrToggleAccessory = { id, price, name ->
                    if (id in gameState.ownedAccessories) {
                        val removing = id in gameState.equippedAccessories
                        val nextEquipped = if (removing) {
                            gameState.equippedAccessories - id
                        } else {
                            gameState.equippedAccessories + id
                        }
                        updateState(gameState.copy(equippedAccessories = nextEquipped))
                        if (!removing) excitedTrigger++
                        onShowMessage(if (removing) "Đã tháo $name." else "Đã mặc $name cho ${gameState.petName}!")
                    } else if (gameState.coins >= price) {
                        updateState(
                            gameState.copy(
                                coins = gameState.coins - price,
                                ownedAccessories = gameState.ownedAccessories + id,
                                equippedAccessories = gameState.equippedAccessories + id,
                                lastReactionMessage = "Ồ, $name đẹp quá! Ta thích mê!"
                            )
                        )
                        excitedTrigger++
                        onShowMessage("Đã mua và mặc $name!")
                    } else {
                        val missing = price - gameState.coins
                        onShowMessage("Chưa đủ xu! Cần thêm $missing xu để mua $name.")
                    }
                },
                onBuyOrToggleDecor = { id, price, name ->
                    if (id in gameState.ownedDecor) {
                        val removing = id in gameState.activeDecor
                        val nextDecor = if (removing) {
                            gameState.activeDecor - id
                        } else {
                            gameState.activeDecor + id
                        }
                        updateState(gameState.copy(activeDecor = nextDecor))
                        if (!removing) excitedTrigger++
                        onShowMessage(if (removing) "Đã cất $name." else "Đã đặt $name vào phòng!")
                    } else if (gameState.coins >= price) {
                        updateState(
                            gameState.copy(
                                coins = gameState.coins - price,
                                ownedDecor = gameState.ownedDecor + id,
                                activeDecor = gameState.activeDecor + id,
                                lastReactionMessage = "Phòng có $name xinh hẳn lên luôn nè!"
                            )
                        )
                        excitedTrigger++
                        onShowMessage("Đã mua và đặt $name vào phòng Boss!")
                    } else {
                        val missing = price - gameState.coins
                        onShowMessage("Chưa đủ xu! Cần thêm $missing xu để mua $name.")
                    }
                },
                onBack = { currentScreen = AppScreen.HOME }
            )
        }

        AppScreen.VOCAB_BOOK -> {
            VocabBookScreen(
                vocabVersion = vocabVersion,
                masteredWordIds = gameState.masteredWordIds,
                onImportVocab = launchVocabImport,
                onResetVocab = resetVocabToDefault,
                onSpeak = onSpeak,
                onBack = { currentScreen = AppScreen.HOME }
            )
        }
    }

    if (showFoodBag) {
        FoodBagDialog(
            petName = gameState.petName,
            fullness = gameState.fullness,
            foodInventory = gameState.foodInventory,
            onDismiss = { showFoodBag = false },
            onFeed = { food -> feedFromBag(food) },
            onGoShop = {
                showFoodBag = false
                currentScreen = AppScreen.SHOP
            }
        )
    }

    if (showWardrobe) {
        WardrobeDialog(
            petName = gameState.petName,
            ownedAccessories = gameState.ownedAccessories,
            equippedAccessories = gameState.equippedAccessories,
            ownedDecor = gameState.ownedDecor,
            activeDecor = gameState.activeDecor,
            onToggleAccessory = { id, name ->
                val removing = id in gameState.equippedAccessories
                val nextEquipped = if (removing) gameState.equippedAccessories - id else gameState.equippedAccessories + id
                updateState(gameState.copy(equippedAccessories = nextEquipped))
                if (!removing) excitedTrigger++
                onShowMessage(if (removing) "Đã tháo $name." else "Đã mặc $name cho ${gameState.petName}!")
            },
            onToggleDecor = { id, name ->
                val removing = id in gameState.activeDecor
                val nextDecor = if (removing) gameState.activeDecor - id else gameState.activeDecor + id
                updateState(gameState.copy(activeDecor = nextDecor))
                if (!removing) excitedTrigger++
                onShowMessage(if (removing) "Đã cất $name." else "Đã đặt $name vào phòng!")
            },
            onGoShop = {
                showWardrobe = false
                currentScreen = AppScreen.SHOP
            },
            onDismiss = { showWardrobe = false }
        )
    }

    if (showSettings) {
        val currentVocabCount = remember(vocabVersion) { VocabData.allWords.size }
        val customVocabActive = remember(vocabVersion) { VocabData.isUsingCustomVocab }
        SettingsDialog(
            currentName = gameState.petName,
            currentPetType = gameState.petType,
            isSleeping = gameState.isSleeping,
            fullness = gameState.fullness,
            vocabCount = currentVocabCount,
            isCustomVocab = customVocabActive,
            onDismiss = { showSettings = false },
            onSave = { newName, newType ->
                updateState(gameState.copy(petName = newName, petType = newType))
                onShowMessage("Đã lưu thông tin Boss!")
            },
            onImportVocab = launchVocabImport,
            onResetVocab = resetVocabToDefault,
            onTestAddCoins = {
                val nextCoins = gameState.coins + 100
                updateState(
                    gameState.copy(
                        coins = nextCoins,
                        lastReactionMessage = "Woa! +100 xu thử nghiệm, mua đồ ăn ngon thôi nào!"
                    )
                )
                excitedTrigger++
                onShowMessage("Đã cộng +100 xu (hiện có $nextCoins xu)!")
            },
            onTestReduceFullness = {
                val nextFullness = (gameState.fullness - 25).coerceAtLeast(0)
                val nextSulking = if (nextFullness == 0) true else gameState.isSulking
                updateState(
                    gameState.copy(
                        fullness = nextFullness,
                        isSulking = nextSulking,
                        isSleeping = false,
                        lastReactionMessage = if (nextFullness < 30) {
                            "Bụng đói rồi ($nextFullness%)... cho ta ăn đi chủ nhân!"
                        } else {
                            "Độ no giảm xuống còn $nextFullness% rồi nè!"
                        }
                    )
                )
                onShowMessage("Đã giảm độ no xuống $nextFullness%!")
            },
            onToggleSleep = {
                val nextSleep = !gameState.isSleeping
                updateState(
                    gameState.copy(
                        isSleeping = nextSleep,
                        lastReactionMessage = if (nextSleep) {
                            "Zzz... Ta chợp mắt xíu nha!"
                        } else {
                            "Chào chủ nhân! Học bài thôi nào!"
                        }
                    )
                )
            },
            onSimulateOneDay = {
                updateState(
                    gameState.copy(
                        fullness = 20,
                        isSulking = true,
                        isSleeping = false,
                        lastActiveTimestamp = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(24),
                        lastReactionMessage = "Hứ! Qua cả ngày rồi không cho ăn, ta dỗi quay lưng đây!"
                    )
                )
                onShowMessage("Đã giả lập qua 1 ngày: Độ no 20%, Boss dỗi quay lưng!")
            },
            onResetGame = {
                onResetStorage()
                gameState = GameState()
                currentScreen = AppScreen.ONBOARDING
                showSettings = false
                showFoodBag = false
                showWardrobe = false
                onShowMessage("Đã đặt lại toàn bộ dữ liệu.")
            }
        )
    }
}
