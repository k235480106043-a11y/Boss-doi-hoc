package com.bossdoihoc.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bossdoihoc.app.R
import com.bossdoihoc.app.model.EvolutionStage
import com.bossdoihoc.app.model.FoodItem
import com.bossdoihoc.app.model.PetMood
import com.bossdoihoc.app.model.PetType
import com.bossdoihoc.app.ui.theme.CocoaInk
import com.bossdoihoc.app.ui.theme.LanternRed
import com.bossdoihoc.app.ui.theme.MintDark
import com.bossdoihoc.app.ui.theme.MintPrimary
import com.bossdoihoc.app.ui.theme.OutlineBrown
import com.bossdoihoc.app.ui.theme.PeachDark
import com.bossdoihoc.app.ui.theme.PeachPrimary
import com.bossdoihoc.app.ui.theme.SunnyYellow
import kotlin.math.roundToInt

enum class FeedingPhase {
    IDLE,
    DROPPING,
    CHEWING,
    REFUSING
}

private data class BossAnchor(
    val headX: Float, val headY: Float, val headW: Float,
    val eyeX: Float, val eyeY: Float, val eyeW: Float,
    val neckX: Float, val neckY: Float, val neckW: Float,
    val leftEarX: Float, val leftEarY: Float,
    val rightEarX: Float, val rightEarY: Float,
    val earSize: Float,
    val tiltDeg: Float,
    val isSleep: Boolean
)

private fun resolveBossPoseKey(
    petType: PetType,
    mood: PetMood,
    feedingPhase: FeedingPhase,
    isExcited: Boolean
): String {
    return if (petType == PetType.DOG) {
        when {
            mood == PetMood.SLEEPY && !isExcited && feedingPhase == FeedingPhase.IDLE -> "dog_sleep"
            feedingPhase == FeedingPhase.REFUSING || (mood == PetMood.SAD && !isExcited && feedingPhase == FeedingPhase.IDLE) -> "dog_angry"
            feedingPhase == FeedingPhase.DROPPING -> "dog_curious"
            feedingPhase == FeedingPhase.CHEWING || isExcited -> "dog_playful"
            mood == PetMood.HUNGRY -> "dog_hungry"
            else -> "dog_happy"
        }
    } else {
        when {
            mood == PetMood.SLEEPY && !isExcited && feedingPhase == FeedingPhase.IDLE -> "cat_sleep"
            feedingPhase == FeedingPhase.REFUSING || (mood == PetMood.SAD && !isExcited && feedingPhase == FeedingPhase.IDLE) -> "cat_angry"
            feedingPhase == FeedingPhase.DROPPING -> "cat_curious"
            feedingPhase == FeedingPhase.CHEWING || isExcited -> "cat_excited"
            mood == PetMood.HUNGRY -> "cat_hungry"
            else -> "cat_happy"
        }
    }
}

@DrawableRes
private fun poseDrawable(pose: String): Int = when (pose) {
    "dog_sleep" -> R.drawable.boss_dog_sleep
    "dog_angry" -> R.drawable.boss_dog_angry
    "dog_curious" -> R.drawable.boss_dog_curious
    "dog_playful" -> R.drawable.boss_dog_playful
    "dog_hungry" -> R.drawable.boss_dog_hungry
    "dog_happy" -> R.drawable.boss_dog_happy
    "cat_sleep" -> R.drawable.boss_cat_sleep
    "cat_angry" -> R.drawable.boss_cat_angry
    "cat_curious" -> R.drawable.boss_cat_curious
    "cat_excited" -> R.drawable.boss_cat_excited
    "cat_hungry" -> R.drawable.boss_cat_hungry
    else -> R.drawable.boss_cat_happy
}

private fun anchorForPose(pose: String): BossAnchor = when (pose) {
    "dog_happy" -> BossAnchor(0.40f, 0.08f, 0.40f, 0.39f, 0.25f, 0.36f, 0.40f, 0.50f, 0.36f, 0.19f, 0.32f, 0.54f, 0.28f, 0.12f, -4f, false)
    "dog_curious" -> BossAnchor(0.50f, 0.07f, 0.38f, 0.50f, 0.24f, 0.34f, 0.50f, 0.49f, 0.34f, 0.25f, 0.30f, 0.75f, 0.30f, 0.12f, 0f, false)
    "dog_hungry" -> BossAnchor(0.44f, 0.08f, 0.39f, 0.44f, 0.28f, 0.34f, 0.45f, 0.55f, 0.35f, 0.21f, 0.34f, 0.67f, 0.34f, 0.12f, 0f, false)
    "dog_angry" -> BossAnchor(0.50f, 0.08f, 0.40f, 0.50f, 0.27f, 0.36f, 0.50f, 0.55f, 0.36f, 0.26f, 0.34f, 0.74f, 0.34f, 0.12f, 0f, false)
    "dog_playful" -> BossAnchor(0.36f, 0.24f, 0.36f, 0.35f, 0.41f, 0.32f, 0.38f, 0.62f, 0.32f, 0.16f, 0.46f, 0.49f, 0.42f, 0.11f, -6f, false)
    "dog_sleep" -> BossAnchor(0.70f, 0.16f, 0.30f, 0.73f, 0.36f, 0.24f, 0.63f, 0.58f, 0.26f, 0.60f, 0.41f, 0.85f, 0.39f, 0.10f, 6f, true)
    "cat_happy" -> BossAnchor(0.52f, 0.10f, 0.42f, 0.52f, 0.30f, 0.36f, 0.50f, 0.52f, 0.40f, 0.31f, 0.21f, 0.66f, 0.17f, 0.11f, -6f, false)
    "cat_curious" -> BossAnchor(0.48f, 0.12f, 0.42f, 0.49f, 0.30f, 0.35f, 0.48f, 0.53f, 0.38f, 0.25f, 0.24f, 0.61f, 0.16f, 0.11f, -10f, false)
    "cat_excited" -> BossAnchor(0.46f, 0.11f, 0.42f, 0.46f, 0.28f, 0.37f, 0.46f, 0.49f, 0.38f, 0.26f, 0.19f, 0.66f, 0.19f, 0.11f, 0f, false)
    "cat_hungry" -> BossAnchor(0.51f, 0.11f, 0.44f, 0.51f, 0.35f, 0.37f, 0.51f, 0.58f, 0.40f, 0.28f, 0.22f, 0.74f, 0.22f, 0.11f, 0f, false)
    "cat_angry" -> BossAnchor(0.51f, 0.11f, 0.44f, 0.51f, 0.34f, 0.38f, 0.51f, 0.58f, 0.40f, 0.25f, 0.30f, 0.77f, 0.29f, 0.11f, 0f, false)
    else -> BossAnchor(0.35f, 0.18f, 0.34f, 0.36f, 0.42f, 0.26f, 0.38f, 0.64f, 0.30f, 0.24f, 0.36f, 0.47f, 0.31f, 0.10f, -8f, true)
}

@Composable
fun BossRoomView(
    petType: PetType,
    mood: PetMood,
    stage: EvolutionStage,
    fullness: Int,
    foodCount: Int,
    ownedGearCount: Int,
    equippedAccessories: Set<String>,
    activeDecor: Set<String>,
    speechText: String,
    isSleeping: Boolean,
    excitedTrigger: Int,
    feedingPhase: FeedingPhase,
    feedingItem: FoodItem?,
    onOpenFoodBag: () -> Unit,
    onOpenWardrobe: () -> Unit,
    onToggleSleep: () -> Unit,
    onPetTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "boss_real_anim")
    val breathe by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )
    val auraPulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura"
    )

    var tapTrigger by remember { mutableIntStateOf(0) }
    val jumpOffsetY = remember { Animatable(0f) }
    val refuseOffsetX = remember { Animatable(0f) }
    val heartProgress = remember { Animatable(0f) }
    val foodDropY = remember { Animatable(-110f) }

    val isSleepPose = mood == PetMood.SLEEPY && feedingPhase == FeedingPhase.IDLE
    val isSulking = mood == PetMood.SAD && feedingPhase == FeedingPhase.IDLE
    val isExcitedAnim = jumpOffsetY.value < -2f || feedingPhase == FeedingPhase.CHEWING

    LaunchedEffect(tapTrigger, excitedTrigger) {
        if (tapTrigger > 0 || excitedTrigger > 0) {
            jumpOffsetY.snapTo(0f)
            heartProgress.snapTo(0f)
            jumpOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 520
                    0f at 0
                    5f at 90
                    -34f at 240
                    3f at 390
                    0f at 520
                }
            )
        }
    }

    LaunchedEffect(tapTrigger, excitedTrigger) {
        if (tapTrigger > 0 || excitedTrigger > 0) {
            heartProgress.animateTo(1f, animationSpec = tween(900))
        }
    }

    LaunchedEffect(feedingPhase) {
        when (feedingPhase) {
            FeedingPhase.DROPPING -> {
                foodDropY.snapTo(-115f)
                foodDropY.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 600
                        -115f at 0
                        6f at 420
                        -8f at 510
                        0f at 600
                    }
                )
            }
            FeedingPhase.REFUSING -> {
                refuseOffsetX.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 480
                        0f at 0
                        -16f at 90
                        16f at 200
                        -12f at 320
                        12f at 410
                        0f at 480
                    }
                )
            }
            else -> Unit
        }
    }

    val hasFoodInBowl = fullness >= 30 || feedingPhase == FeedingPhase.CHEWING

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(294.dp)
            .clip(RoundedCornerShape(28.dp))
            .border(3.dp, Color(0xFFF2C89C), RoundedCornerShape(28.dp))
            .background(if (isSleeping) Color(0xFFE6E2F0) else Color(0xFFFFF4E2))
    ) {
        val roomW = maxWidth
        val roomH = maxHeight
        val bossAwakeHDp = roomH * 0.44f
        val bossAwakeWDp = bossAwakeHDp
        val bossSleepWDp = bossAwakeWDp * 0.84f
        val bossSleepHDp = bossAwakeHDp * 0.60f
        val bedWDp = bossSleepWDp * 1.40f
        val bedHDp = bedWDp * 0.42f
        val bedCenterXFrac = 0.30f
        val bedCenterYFrac = 0.76f
        val awakeCenterXFrac = 0.62f

        // Căn phòng đồng bộ 100% với bản Web — mọi kích thước tính theo % phòng và % khung Boss
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val floorY = h * 0.67f
            val bossAwakeH = h * 0.44f
            val bossAwakeW = bossAwakeH
            val bossSleepW = bossAwakeW * 0.84f
            val bedW = bossSleepW * 1.40f
            val bedH = bedW * 0.42f
            val strokeUnit = (w / 360f).coerceAtLeast(1f)

            // Tường sọc
            drawRect(if (isSleeping) Color(0xFFE6E2F0) else Color(0xFFFFF4E2), size = Size(w, floorY))
            val stripeW = w * 0.06f
            var sx = 0f
            while (sx < w) {
                drawRect(
                    color = if (isSleeping) Color(0xFFDDD8EC) else Color(0xFFFFECD1),
                    topLeft = Offset(sx, 0f),
                    size = Size(stripeW * 0.5f, floorY),
                    alpha = 0.68f
                )
                sx += stripeW
            }

            // Len chân tường
            val baseboardH = h * 0.072f
            drawRect(if (isSleeping) Color(0xFFCFC8DC) else Color(0xFFFFE4BF), Offset(0f, floorY - baseboardH), Size(w, baseboardH))
            drawLine(if (isSleeping) Color(0xFF9F96B0) else Color(0xFFE4B883), Offset(0f, floorY - baseboardH), Offset(w, floorY - baseboardH), 2.2f * strokeUnit)
            drawLine(Color(0xFF9B6E47), Offset(0f, floorY), Offset(w, floorY), 2f * strokeUnit)

            // Sàn gỗ
            drawRect(
                brush = Brush.verticalGradient(
                    colors = if (isSleeping) listOf(Color(0xFFA98E76), Color(0xFF8A7059))
                    else listOf(Color(0xFFE8BC88), Color(0xFFD0975D)),
                    startY = floorY,
                    endY = h
                ),
                topLeft = Offset(0f, floorY),
                size = Size(w, h - floorY)
            )
            val plankLine = Color(0x557A4F2C)
            drawLine(plankLine, Offset(0f, floorY + (h - floorY) * 0.30f), Offset(w, floorY + (h - floorY) * 0.30f), 1.4f * strokeUnit)
            drawLine(plankLine, Offset(0f, floorY + (h - floorY) * 0.62f), Offset(w, floorY + (h - floorY) * 0.62f), 1.4f * strokeUnit)

            // Kệ sách
            val shX = w * 0.67f
            val shY = h * 0.38f
            val shW = w * 0.25f
            val shH = h * 0.026f
            drawRoundRect(Color(0xFFC9925B), Offset(shX, shY), Size(shW, shH), CornerRadius(3f * strokeUnit, 3f * strokeUnit))
            drawRoundRect(Color(0xFF7A4F2C), Offset(shX, shY), Size(shW, shH), CornerRadius(3f * strokeUnit, 3f * strokeUnit), style = Stroke(1.4f * strokeUnit))
            drawRect(PeachPrimary, Offset(shX + shW * 0.10f, shY - h * 0.095f), Size(shW * 0.11f, h * 0.095f))
            drawRect(MintPrimary, Offset(shX + shW * 0.24f, shY - h * 0.078f), Size(shW * 0.10f, h * 0.078f))
            drawRect(SunnyYellow, Offset(shX + shW * 0.37f, shY - h * 0.088f), Size(shW * 0.10f, h * 0.088f))

            // Cửa sổ có rèm
            val winX = w * 0.08f
            val winY = h * 0.13f
            val winW = w * 0.22f
            val winH = h * 0.28f
            if (!isSleeping) {
                val beam = Path().apply {
                    moveTo(winX + winW * 0.06f, winY + winH)
                    lineTo(winX + winW * 0.96f, winY + winH)
                    lineTo(winX + winW * 1.65f, h * 0.88f)
                    lineTo(winX + winW * 0.24f, h * 0.88f)
                    close()
                }
                drawPath(beam, Color(0x36FFF7C2))
            }
            drawRoundRect(Color(0xFFD59A62), Offset(winX - 4f * strokeUnit, winY - 4f * strokeUnit), Size(winW + 8f * strokeUnit, winH + 8f * strokeUnit), CornerRadius(9f * strokeUnit, 9f * strokeUnit))
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = if (isSleeping) listOf(Color(0xFF2E3A6B), Color(0xFF546199))
                    else listOf(Color(0xFF9EDBFF), Color(0xFFDEF4FF)),
                    startY = winY,
                    endY = winY + winH
                ),
                topLeft = Offset(winX, winY),
                size = Size(winW, winH),
                cornerRadius = CornerRadius(7f * strokeUnit, 7f * strokeUnit)
            )
            if (isSleeping) {
                drawCircle(Color(0xFFFFE680), winW * 0.11f, Offset(winX + winW * 0.72f, winY + winH * 0.26f))
                drawCircle(Color(0xFF2E3A6B), winW * 0.095f, Offset(winX + winW * 0.78f, winY + winH * 0.22f))
            } else {
                drawCircle(Color(0xFFFFD952), winW * 0.11f, Offset(winX + winW * 0.72f, winY + winH * 0.26f))
                drawOval(Color(0xEEFFFFFF), Offset(winX + winW * 0.10f, winY + winH * 0.22f), Size(winW * 0.34f, winH * 0.15f))
            }
            drawLine(Color(0xFFD59A62), Offset(winX + winW / 2f, winY), Offset(winX + winW / 2f, winY + winH), 3.2f * strokeUnit)
            drawLine(Color(0xFFD59A62), Offset(winX, winY + winH / 2f), Offset(winX + winW, winY + winH / 2f), 3.2f * strokeUnit)
            val curtainLeft = Path().apply {
                moveTo(winX - winW * 0.06f, winY - winH * 0.06f)
                quadraticBezierTo(winX + winW * 0.16f, winY + winH * 0.35f, winX + winW * 0.05f, winY + winH * 1.08f)
                lineTo(winX - winW * 0.14f, winY + winH * 1.08f)
                lineTo(winX - winW * 0.14f, winY - winH * 0.06f)
                close()
            }
            val curtainRight = Path().apply {
                moveTo(winX + winW * 1.06f, winY - winH * 0.06f)
                quadraticBezierTo(winX + winW * 0.84f, winY + winH * 0.35f, winX + winW * 0.95f, winY + winH * 1.08f)
                lineTo(winX + winW * 1.14f, winY + winH * 1.08f)
                lineTo(winX + winW * 1.14f, winY - winH * 0.06f)
                close()
            }
            drawPath(curtainLeft, Color(0xFF63D2B2))
            drawPath(curtainRight, Color(0xFF63D2B2))
            drawRoundRect(Color(0xFF9E6A3E), Offset(winX - winW * 0.18f, winY - winH * 0.10f), Size(winW * 1.36f, winH * 0.065f), CornerRadius(3f * strokeUnit, 3f * strokeUnit))

            // Decor: Đèn lồng đỏ (góc trên phải)
            if ("lantern" in activeDecor) {
                val lx = w * 0.88f
                val lW = bossAwakeW * 0.34f
                val lH = lW * 0.80f
                val topY = h * 0.09f
                drawLine(Color(0xFF7A4B2A), Offset(lx, 0f), Offset(lx, topY), 2.4f * strokeUnit)
                drawOval(LanternRed, Offset(lx - lW * 0.5f, topY), Size(lW, lH))
                drawOval(Color(0xFF8C2626), Offset(lx - lW * 0.5f, topY), Size(lW, lH), style = Stroke(1.8f * strokeUnit))
                drawRect(SunnyYellow, Offset(lx - lW * 0.22f, topY - lH * 0.10f), Size(lW * 0.44f, lH * 0.16f))
                drawRect(SunnyYellow, Offset(lx - lW * 0.22f, topY + lH * 0.94f), Size(lW * 0.44f, lH * 0.16f))
                drawLine(SunnyYellow, Offset(lx, topY + lH * 1.10f), Offset(lx, topY + lH * 1.55f), 2.4f * strokeUnit)
            }

            // Decor: Chậu cây xanh (cao ~80% chiều cao Boss, đặt trên sàn góc trái, không bị che)
            if ("plant" in activeDecor) {
                val plantH = bossAwakeH * 0.80f
                val px = w * 0.095f
                val py = floorY + (h - floorY) * 0.16f
                val potW = plantH * 0.40f
                val potH = plantH * 0.36f
                val rimH = plantH * 0.09f

                // Bóng dưới chậu
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x384A2F1C), Color.Transparent),
                        center = Offset(px, py + plantH * 0.02f),
                        radius = potW * 0.72f
                    ),
                    topLeft = Offset(px - potW * 0.65f, py - plantH * 0.03f),
                    size = Size(potW * 1.30f, plantH * 0.10f)
                )

                // Lá trái, phải, giữa (tỉ lệ theo plantH)
                rotate(degrees = -24f, pivot = Offset(px - potW * 0.36f, py - potH - plantH * 0.22f)) {
                    drawOval(
                        Color(0xFF2EC49A),
                        Offset(px - potW * 0.68f, py - potH - plantH * 0.48f),
                        Size(plantH * 0.26f, plantH * 0.52f)
                    )
                    drawOval(
                        Color(0xFF1E7B61),
                        Offset(px - potW * 0.68f, py - potH - plantH * 0.48f),
                        Size(plantH * 0.26f, plantH * 0.52f),
                        style = Stroke(1.6f * strokeUnit)
                    )
                }
                rotate(degrees = 24f, pivot = Offset(px + potW * 0.36f, py - potH - plantH * 0.19f)) {
                    drawOval(
                        Color(0xFF26AD87),
                        Offset(px + potW * 0.06f, py - potH - plantH * 0.43f),
                        Size(plantH * 0.24f, plantH * 0.46f)
                    )
                    drawOval(
                        Color(0xFF1E7B61),
                        Offset(px + potW * 0.06f, py - potH - plantH * 0.43f),
                        Size(plantH * 0.24f, plantH * 0.46f),
                        style = Stroke(1.6f * strokeUnit)
                    )
                }
                drawOval(
                    Color(0xFF46D6AE),
                    Offset(px - plantH * 0.15f, py - plantH),
                    Size(plantH * 0.30f, plantH * 0.60f)
                )
                drawOval(
                    Color(0xFF1E7B61),
                    Offset(px - plantH * 0.15f, py - plantH),
                    Size(plantH * 0.30f, plantH * 0.60f),
                    style = Stroke(1.6f * strokeUnit)
                )

                // Thân chậu & miệng chậu
                val potPath = Path().apply {
                    moveTo(px - potW * 0.50f, py - potH)
                    lineTo(px + potW * 0.50f, py - potH)
                    lineTo(px + potW * 0.37f, py)
                    lineTo(px - potW * 0.37f, py)
                    close()
                }
                drawPath(potPath, PeachPrimary)
                drawPath(potPath, Color(0xFF8E4721), style = Stroke(1.8f * strokeUnit, join = StrokeJoin.Round))
                drawRoundRect(
                    Color(0xFFFF9E6B),
                    Offset(px - potW * 0.58f, py - potH - rimH * 0.65f),
                    Size(potW * 1.16f, rimH),
                    CornerRadius(rimH * 0.45f, rimH * 0.45f)
                )
                drawRoundRect(
                    Color(0xFF8E4721),
                    Offset(px - potW * 0.58f, py - potH - rimH * 0.65f),
                    Size(potW * 1.16f, rimH),
                    CornerRadius(rimH * 0.45f, rimH * 0.45f),
                    style = Stroke(1.6f * strokeUnit)
                )
            }

            // Decor: Đèn ngủ ấm áp (cạnh giường ngủ Boss)
            if ("night_lamp" in activeDecor) {
                val lx = w * 0.48f
                val ly = floorY + (h - floorY) * 0.10f
                val lampScale = bossAwakeH * 0.36f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(if (isSleeping) 0x99FFE675 else 0x55FFE675), Color.Transparent),
                        center = Offset(lx, ly - lampScale * 0.7f),
                        radius = lampScale * 1.1f
                    ),
                    radius = lampScale * 1.1f,
                    center = Offset(lx, ly - lampScale * 0.7f)
                )
                drawRoundRect(Color(0xFFC9925B), Offset(lx - lampScale * 0.34f, ly - lampScale * 0.22f), Size(lampScale * 0.68f, lampScale * 0.12f), CornerRadius(2f * strokeUnit, 2f * strokeUnit))
                drawLine(Color(0xFF7A4F2C), Offset(lx - lampScale * 0.22f, ly - lampScale * 0.10f), Offset(lx - lampScale * 0.26f, ly + lampScale * 0.20f), 2f * strokeUnit)
                drawLine(Color(0xFF7A4F2C), Offset(lx + lampScale * 0.22f, ly - lampScale * 0.10f), Offset(lx + lampScale * 0.26f, ly + lampScale * 0.20f), 2f * strokeUnit)
                drawRect(Color(0xFFB97E4B), Offset(lx - lampScale * 0.07f, ly - lampScale * 0.48f), Size(lampScale * 0.14f, lampScale * 0.26f))
                val shade = Path().apply {
                    moveTo(lx - lampScale * 0.25f, ly - lampScale * 0.86f)
                    lineTo(lx + lampScale * 0.25f, ly - lampScale * 0.86f)
                    lineTo(lx + lampScale * 0.35f, ly - lampScale * 0.48f)
                    lineTo(lx - lampScale * 0.35f, ly - lampScale * 0.48f)
                    close()
                }
                drawPath(shade, Color(0xFFFFE999))
                drawPath(shade, Color(0xFFC98B20), style = Stroke(1.6f * strokeUnit))
            }

            // Giường ngủ lớn — LỚP SAU (rộng đúng 1.4x chiều rộng Boss khi ngủ, vẽ phía sau Boss)
            val bedX = w * bedCenterXFrac
            val bedY = h * bedCenterYFrac
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x464A2F1C), Color.Transparent),
                    center = Offset(bedX, bedY + bedH * 0.44f),
                    radius = bedW * 0.56f
                ),
                topLeft = Offset(bedX - bedW * 0.56f, bedY + bedH * 0.16f),
                size = Size(bedW * 1.12f, bedH * 0.46f)
            )
            drawOval(Color(0xFFF29463), Offset(bedX - bedW / 2f, bedY - bedH / 2f), Size(bedW, bedH))
            drawOval(Color(0xFF9B512B), Offset(bedX - bedW / 2f, bedY - bedH / 2f), Size(bedW, bedH), style = Stroke(2.2f * strokeUnit))
            drawOval(Color(0xFFFFF4DE), Offset(bedX - bedW * 0.41f, bedY - bedH * 0.36f), Size(bedW * 0.82f, bedH * 0.70f))
            drawOval(Color(0xFFE4B883), Offset(bedX - bedW * 0.41f, bedY - bedH * 0.36f), Size(bedW * 0.82f, bedH * 0.70f), style = Stroke(1.4f * strokeUnit))
            drawOval(Color(0xFFFFE6C2), Offset(bedX - bedW * 0.33f, bedY - bedH * 0.24f), Size(bedW * 0.66f, bedH * 0.48f))

            // Decor: Bóng đồ chơi (cạnh giường ngủ)
            if ("toy_ball" in activeDecor) {
                val tx = w * 0.47f
                val ty = h * 0.87f
                val ballR = bossAwakeW * 0.095f
                drawCircle(Color(0xFF4A2F1C).copy(alpha = 0.22f), ballR * 0.85f, Offset(tx, ty + ballR * 0.85f))
                drawCircle(PeachPrimary, ballR, Offset(tx, ty))
                drawArc(SunnyYellow, 20f, 140f, false, Offset(tx - ballR * 0.85f, ty - ballR * 0.85f), Size(ballR * 1.7f, ballR * 1.7f), style = Stroke(2.4f * strokeUnit))
                drawCircle(Color(0xFF6B3D24), ballR, Offset(tx, ty), style = Stroke(1.6f * strokeUnit))
            }

            // Thảm tròn giữa-phải (tỉ lệ theo chiều rộng Boss)
            val rugX = w * awakeCenterXFrac
            val rugY = h * 0.855f
            val rugW = bossAwakeW * if ("rug" in activeDecor) 1.24f else 1.12f
            val rugH = rugW * 0.25f
            if ("rug" in activeDecor) {
                drawOval(Color(0xFFFFFDF8), Offset(rugX - rugW * 0.5f, rugY - rugH * 0.5f), Size(rugW, rugH))
                drawOval(Color(0xFFF0A8B8), Offset(rugX - rugW * 0.5f, rugY - rugH * 0.5f), Size(rugW, rugH), style = Stroke(2.4f * strokeUnit))
                drawOval(Color(0xFFFFE6EE), Offset(rugX - rugW * 0.39f, rugY - rugH * 0.36f), Size(rugW * 0.78f, rugH * 0.72f))
            } else {
                drawOval(Color(0xFFFFE1B8), Offset(rugX - rugW * 0.5f, rugY - rugH * 0.5f), Size(rugW, rugH))
                drawOval(Color(0xFFE0A96E), Offset(rugX - rugW * 0.5f, rugY - rugH * 0.5f), Size(rugW, rugH), style = Stroke(2f * strokeUnit))
                drawOval(Color(0xFFFFF2DC), Offset(rugX - rugW * 0.38f, rugY - rugH * 0.34f), Size(rugW * 0.76f, rugH * 0.68f))
            }

            // Bát ăn bên cạnh Boss (rộng đúng ~45% chiều rộng Boss, thấy rõ thức ăn bên trong)
            val bowlW = bossAwakeW * 0.45f
            val bowlH = bowlW * 0.42f
            val bx = w * 0.855f
            val by = h * 0.825f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x404A2F1C), Color.Transparent),
                    center = Offset(bx, by + bowlH * 0.62f),
                    radius = bowlW * 0.58f
                ),
                topLeft = Offset(bx - bowlW * 0.56f, by + bowlH * 0.34f),
                size = Size(bowlW * 1.12f, bowlH * 0.48f)
            )
            val bowlPath = Path().apply {
                moveTo(bx - bowlW * 0.50f, by)
                quadraticBezierTo(bx - bowlW * 0.45f, by + bowlH * 0.72f, bx, by + bowlH * 0.72f)
                quadraticBezierTo(bx + bowlW * 0.45f, by + bowlH * 0.72f, bx + bowlW * 0.50f, by)
                close()
            }
            drawPath(bowlPath, MintPrimary)
            drawPath(bowlPath, Color(0xFF1A6E57), style = Stroke(1.9f * strokeUnit))
            drawOval(
                color = if (hasFoodInBowl) Color(0xFF6DE0BE) else Color(0xFFDDF7EF),
                topLeft = Offset(bx - bowlW * 0.50f, by - bowlH * 0.28f),
                size = Size(bowlW, bowlH * 0.56f)
            )
            drawOval(
                Color(0xFF1A6E57),
                Offset(bx - bowlW * 0.50f, by - bowlH * 0.28f),
                Size(bowlW, bowlH * 0.56f),
                style = Stroke(1.9f * strokeUnit)
            )
            drawOval(
                color = if (hasFoodInBowl) Color(0xFF7A4728) else Color(0xFFBDECE0),
                topLeft = Offset(bx - bowlW * 0.37f, by - bowlH * 0.18f),
                size = Size(bowlW * 0.74f, bowlH * 0.36f)
            )
            if (hasFoodInBowl) {
                val kr = bowlW * 0.068f
                drawOval(Color(0xFF9C5E34), Offset(bx - bowlW * 0.33f, by - bowlH * 0.30f), Size(bowlW * 0.66f, bowlH * 0.38f))
                val kibbles = listOf(
                    Triple(bx - bowlW * 0.19f, by - bowlH * 0.14f, Color(0xFFD98B43)),
                    Triple(bx - bowlW * 0.06f, by - bowlH * 0.26f, Color(0xFFE8A258)),
                    Triple(bx + bowlW * 0.09f, by - bowlH * 0.23f, Color(0xFFD47E35)),
                    Triple(bx + bowlW * 0.20f, by - bowlH * 0.12f, Color(0xFFE8A258)),
                    Triple(bx, by - bowlH * 0.08f, Color(0xFFF2B86B)),
                    Triple(bx - bowlW * 0.12f, by - bowlH * 0.03f, Color(0xFFC97932)),
                    Triple(bx + bowlW * 0.12f, by - bowlH * 0.03f, Color(0xFFC97932))
                )
                kibbles.forEach { (kx, ky, col) ->
                    drawCircle(col, kr, Offset(kx, ky))
                    drawCircle(Color(0xFF6B3D24), kr, Offset(kx, ky), style = Stroke(1.0f * strokeUnit))
                }
            }

            if (isSleeping) {
                drawRect(Color(0x261F2442), size = Size(w, h))
            }
        }

        // Decor: Tranh thư pháp "学" (treo trên tường giữa cửa sổ và kệ sách)
        if ("calligraphy" in activeDecor) {
            Box(
                modifier = Modifier
                    .offset(x = roomW * 0.45f, y = roomH * 0.16f)
                    .size(width = roomW * 0.11f, height = roomH * 0.18f)
                    .background(Color(0xFFFFFDF5), RoundedCornerShape(5.dp))
                    .border(2.dp, Color(0xFF7A4F2C), RoundedCornerShape(5.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("学", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CocoaInk)
                    Text("Học", fontSize = 8.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF8A6A52))
                }
            }
        }

        // Boss PNG trong suốt + Phụ kiện vẽ trực tiếp lên người Boss (kích thước & vị trí hoàn toàn theo %)
        val bossSizeW by animateDpAsState(
            targetValue = if (isSleepPose) bossSleepWDp else bossAwakeWDp,
            animationSpec = tween(420),
            label = "boss_w"
        )
        val bossSizeH by animateDpAsState(
            targetValue = if (isSleepPose) bossSleepHDp else bossAwakeHDp,
            animationSpec = tween(420),
            label = "boss_h"
        )
        val bossTargetX by animateDpAsState(
            targetValue = if (isSleepPose) (roomW * bedCenterXFrac - bossSizeW / 2) else (roomW * awakeCenterXFrac - bossSizeW / 2),
            animationSpec = tween(480),
            label = "boss_x"
        )
        val bossTargetY by animateDpAsState(
            targetValue = if (isSleepPose) {
                // Nằm gọn sâu trong lòng giường ngủ, viền trước giường che phần chân
                roomH * bedCenterYFrac + bedHDp * 0.25f - bossSizeH
            } else {
                roomH * 0.875f - bossSizeH
            },
            animationSpec = tween(480),
            label = "boss_y"
        )

        Box(
            modifier = Modifier
                .offset(x = bossTargetX, y = bossTargetY)
                .width(bossSizeW)
                .height(bossSizeH)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    tapTrigger++
                    onPetTap()
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            // Bóng mờ hình bầu dục dưới chân Boss (ẩn khi đang nằm trong lòng giường mềm)
            if (!isSleepPose) {
                Canvas(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .width(bossSizeW * 0.74f)
                        .height(bossSizeH * 0.11f)
                ) {
                    val shadowScale = (1f + jumpOffsetY.value / 120f).coerceIn(0.65f, 1.0f)
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x524A2F1C), Color(0x284A2F1C), Color.Transparent),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.width * 0.5f * shadowScale
                        ),
                        topLeft = Offset(size.width * (1f - shadowScale) / 2f, 0f),
                        size = Size(size.width * shadowScale, size.height)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset {
                        IntOffset(
                            refuseOffsetX.value.roundToInt(),
                            jumpOffsetY.value.roundToInt()
                        )
                    }
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        scaleX = 1f + breathe * if (feedingPhase == FeedingPhase.CHEWING) 0.05f else 0.022f
                        scaleY = 1f - breathe * if (feedingPhase == FeedingPhase.CHEWING) 0.04f else 0.018f
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                PetAvatarCanvas(
                    petType = petType,
                    mood = mood,
                    stage = stage,
                    equippedAccessories = equippedAccessories,
                    feedingPhase = feedingPhase,
                    isExcited = isExcitedAnim,
                    auraPulse = auraPulse,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (isSleepPose) {
                Text(
                    text = "Zzz",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5B7DB1),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-10).dp)
                )
            } else if (isSulking) {
                Text(
                    text = "💢",
                    fontSize = 18.sp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = 2.dp)
                )
            }
        }

        // Giường ngủ — LỚP VIỀN TRƯỚC (vẽ ĐÈ LÊN phần chân Boss khi Boss nằm ngủ trong giường!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bossAwakeH = h * 0.44f
            val bossSleepW = bossAwakeH * 0.84f
            val bedW = bossSleepW * 1.40f
            val bedH = bedW * 0.42f
            val bedX = w * bedCenterXFrac
            val bedY = h * bedCenterYFrac
            val strokeUnit = (w / 360f).coerceAtLeast(1f)

            val bedLip = Path().apply {
                moveTo(bedX - bedW / 2f, bedY)
                quadraticBezierTo(bedX - bedW * 0.46f, bedY + bedH * 0.52f, bedX, bedY + bedH * 0.52f)
                quadraticBezierTo(bedX + bedW * 0.46f, bedY + bedH * 0.52f, bedX + bedW / 2f, bedY)
                quadraticBezierTo(bedX + bedW * 0.40f, bedY + bedH * 0.28f, bedX, bedY + bedH * 0.28f)
                quadraticBezierTo(bedX - bedW * 0.40f, bedY + bedH * 0.28f, bedX - bedW / 2f, bedY)
                close()
            }
            drawPath(bedLip, Color(0xFFFF9E6B))
            drawPath(bedLip, Color(0xFF9B512B), style = Stroke(2.0f * strokeUnit, join = StrokeJoin.Round))
            val pawR = bedH * 0.06f
            drawCircle(Color(0xFFFFF3DC), pawR, Offset(bedX, bedY + bedH * 0.40f))
            drawCircle(Color(0xFFFFF3DC), pawR * 0.52f, Offset(bedX - pawR * 1.7f, bedY + bedH * 0.34f))
            drawCircle(Color(0xFFFFF3DC), pawR * 0.52f, Offset(bedX + pawR * 1.7f, bedY + bedH * 0.34f))
        }

        // Hoạt cảnh món ăn rơi vào bát ăn
        if ((feedingPhase == FeedingPhase.DROPPING || feedingPhase == FeedingPhase.CHEWING) && feedingItem != null) {
            Text(
                text = feedingItem.emoji,
                fontSize = 28.sp,
                modifier = Modifier
                    .offset(x = roomW * 0.855f - 14.dp, y = roomH * 0.72f)
                    .offset {
                        IntOffset(
                            0,
                            if (feedingPhase == FeedingPhase.DROPPING) foodDropY.value.roundToInt() else 6
                        )
                    }
            )
        }

        // Tim bay lên
        if (heartProgress.value > 0f && heartProgress.value < 1f) {
            val p = heartProgress.value
            val alpha = (1f - p).coerceIn(0f, 1f)
            val rise = (p * 74f).roundToInt()
            Text(
                text = "💖",
                fontSize = 22.sp,
                modifier = Modifier
                    .offset(x = bossTargetX + bossSizeW * 0.25f, y = bossTargetY + 10.dp)
                    .offset { IntOffset(0, -rise) }
                    .alpha(alpha)
            )
            Text(
                text = "✨",
                fontSize = 18.sp,
                modifier = Modifier
                    .offset(x = bossTargetX + bossSizeW * 0.70f, y = bossTargetY - 4.dp)
                    .offset { IntOffset(0, -rise) }
                    .alpha(alpha)
            )
        }

        // Bong bóng thoại phía trên giữa
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White.copy(alpha = 0.96f),
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp, start = 52.dp, end = 52.dp)
                .widthIn(max = 240.dp)
                .border(2.dp, Color(0xFFF2C89C), RoundedCornerShape(18.dp))
        ) {
            Text(
                text = speechText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CocoaInk,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        // Nút Ngủ / Thức (góc trên phải)
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(38.dp)
                .border(2.dp, Color(0xFFF2C89C), CircleShape)
                .clickable { onToggleSleep() }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(if (isSleeping) "☀️" else "🌙", fontSize = 16.sp)
            }
        }

        // Thanh nút dưới trái: "Cho ăn" + "Tủ đồ"
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(MintDark, RoundedCornerShape(14.dp))
                    .padding(bottom = 3.dp)
                    .clickable { onOpenFoodBag() }
            ) {
                Surface(shape = RoundedCornerShape(14.dp), color = MintPrimary) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("🍽 Cho ăn", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Surface(shape = RoundedCornerShape(8.dp), color = Color.White.copy(alpha = 0.28f)) {
                            Text(
                                text = "$foodCount",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .background(PeachDark, RoundedCornerShape(14.dp))
                    .padding(bottom = 3.dp)
                    .clickable { onOpenWardrobe() }
            ) {
                Surface(shape = RoundedCornerShape(14.dp), color = PeachPrimary) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("👕 Tủ đồ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Surface(shape = RoundedCornerShape(8.dp), color = Color.White.copy(alpha = 0.28f)) {
                            Text(
                                text = "$ownedGearCount",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PetAvatarCanvas(
    petType: PetType,
    mood: PetMood,
    stage: EvolutionStage,
    equippedAccessories: Set<String> = emptySet(),
    feedingPhase: FeedingPhase = FeedingPhase.IDLE,
    isExcited: Boolean = false,
    auraPulse: Float = 1f,
    modifier: Modifier = Modifier
) {
    val pose = resolveBossPoseKey(petType, mood, feedingPhase, isExcited)
    val anchor = anchorForPose(pose)
    val hasGoldCollar = "gold_collar" in equippedAccessories
    val hasEarrings = "earrings" in equippedAccessories
    val hasScarf = "scarf" in equippedAccessories
    val hasBowtie = "bowtie" in equippedAccessories
    val hasSunglasses = "sunglasses" in equippedAccessories
    val hasCrown = "crown" in equippedAccessories || (stage == EvolutionStage.STAGE_3 && !anchor.isSleep)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter
    ) {
        // Hào quang hoàng gia Cấp 3
        if (stage == EvolutionStage.STAGE_3 && !anchor.isSleep) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x88FFE169), Color(0x28FFD147), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.55f),
                        radius = size.minDimension * 0.48f * auraPulse
                    ),
                    radius = size.minDimension * 0.48f * auraPulse,
                    center = Offset(size.width / 2f, size.height * 0.55f)
                )
            }
        }

        // Ảnh PNG nền trong suốt giữ nguyên tỉ lệ, KHÔNG khung/nền/viền
        Image(
            painter = painterResource(id = poseDrawable(pose)),
            contentDescription = if (petType == PetType.CAT) "Boss Mèo" else "Boss Chó",
            contentScale = ContentScale.Fit,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxSize()
        )

        // Layer 3: Phụ kiện vẽ trực tiếp theo % khung ảnh Boss (đồng bộ 100% bản Web)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val strokeW = (w * 0.014f).coerceAtLeast(1.5f)
            val isCat = petType == PetType.CAT
            val neckCenterX = w * if (isCat) 0.65f else 0.34f
            val neckCenterY = h * 0.49f
            val neckTiltDeg = if (isCat) -20f else 15f
            val neckItemW = w * 0.22f

            // Khăn quàng cổ (ngay dưới cằm, không che miệng, rộng 22% ảnh Boss)
            if (hasScarf) {
                val nx = neckCenterX
                val ny = neckCenterY
                val nw = neckItemW
                val nh = nw * (64f / 110f)
                rotate(degrees = neckTiltDeg, pivot = Offset(nx, ny)) {
                    val tail = Path().apply {
                        moveTo(nx + nw * 0.11f, ny - nh * 0.08f)
                        lineTo(nx + nw * 0.30f, ny - nh * 0.12f)
                        lineTo(nx + nw * 0.36f, ny + nh * 0.44f)
                        quadraticBezierTo(nx + nw * 0.22f, ny + nh * 0.52f, nx + nw * 0.09f, ny + nh * 0.40f)
                        close()
                    }
                    drawPath(tail, Color(0xFFD63B3B))
                    drawPath(tail, OutlineBrown, style = Stroke(strokeW, join = StrokeJoin.Round))
                    drawLine(
                        SunnyYellow,
                        Offset(nx + nw * 0.14f, ny + nh * 0.28f),
                        Offset(nx + nw * 0.32f, ny + nh * 0.26f),
                        strokeW * 1.1f
                    )
                    val wrap = Path().apply {
                        moveTo(nx - nw * 0.46f, ny - nh * 0.26f)
                        quadraticBezierTo(nx, ny + nh * 0.06f, nx + nw * 0.46f, ny - nh * 0.26f)
                        quadraticBezierTo(nx + nw * 0.50f, ny - nh * 0.04f, nx + nw * 0.40f, ny + nh * 0.08f)
                        quadraticBezierTo(nx, ny + nh * 0.30f, nx - nw * 0.40f, ny + nh * 0.08f)
                        quadraticBezierTo(nx - nw * 0.50f, ny - nh * 0.04f, nx - nw * 0.46f, ny - nh * 0.26f)
                        close()
                    }
                    drawPath(wrap, Color(0xFFEE5253))
                    drawPath(wrap, OutlineBrown, style = Stroke(strokeW, join = StrokeJoin.Round))
                }
            }

            // Nơ cổ xinh (ngay dưới cằm, không che miệng, rộng 22% ảnh Boss)
            if (hasBowtie) {
                val bx = neckCenterX
                val by = neckCenterY + if (hasScarf) h * 0.02f else 0f
                val bw = neckItemW
                val bh = bw * (50f / 88f)
                rotate(degrees = neckTiltDeg, pivot = Offset(bx, by)) {
                    val leftWing = Path().apply {
                        moveTo(bx - bw * 0.04f, by)
                        lineTo(bx - bw * 0.38f, by - bh * 0.36f)
                        quadraticBezierTo(bx - bw * 0.50f, by, bx - bw * 0.38f, by + bh * 0.36f)
                        close()
                    }
                    val rightWing = Path().apply {
                        moveTo(bx + bw * 0.04f, by)
                        lineTo(bx + bw * 0.38f, by - bh * 0.36f)
                        quadraticBezierTo(bx + bw * 0.50f, by, bx + bw * 0.38f, by + bh * 0.36f)
                        close()
                    }
                    drawPath(leftWing, Color(0xFFFF5D80))
                    drawPath(leftWing, OutlineBrown, style = Stroke(strokeW, join = StrokeJoin.Round))
                    drawPath(rightWing, Color(0xFFFF5D80))
                    drawPath(rightWing, OutlineBrown, style = Stroke(strokeW, join = StrokeJoin.Round))
                    drawLine(Color(0xFFFFB3C3), Offset(bx - bw * 0.20f, by - bh * 0.10f), Offset(bx - bw * 0.30f, by - bh * 0.20f), strokeW * 0.85f, cap = StrokeCap.Round)
                    drawLine(Color(0xFFFFB3C3), Offset(bx + bw * 0.20f, by - bh * 0.10f), Offset(bx + bw * 0.30f, by - bh * 0.20f), strokeW * 0.85f, cap = StrokeCap.Round)
                    drawRoundRect(
                        Color(0xFFD9385C),
                        Offset(bx - bw * 0.11f, by - bh * 0.22f),
                        Size(bw * 0.22f, bh * 0.44f),
                        CornerRadius(bw * 0.08f, bw * 0.08f)
                    )
                    drawRoundRect(
                        OutlineBrown,
                        Offset(bx - bw * 0.11f, by - bh * 0.22f),
                        Size(bw * 0.22f, bh * 0.44f),
                        CornerRadius(bw * 0.08f, bw * 0.08f),
                        style = Stroke(strokeW)
                    )
                    drawCircle(Color(0xFFFFE07D), bw * 0.032f, Offset(bx, by))
                }
            }

            // Kính râm ngang mắt (ẩn khi Boss nhắm mắt ngủ)
            if (hasSunglasses && !anchor.isSleep) {
                val ex = w * anchor.eyeX
                val ey = h * anchor.eyeY
                val ew = w * anchor.eyeW
                val lensW = ew * 0.43f
                val lensH = lensW * 0.72f
                rotate(degrees = anchor.tiltDeg, pivot = Offset(ex, ey)) {
                    drawRoundRect(
                        Color(0xFF1F1C22),
                        Offset(ex - ew * 0.5f, ey - lensH * 0.45f),
                        Size(lensW, lensH),
                        CornerRadius(lensH * 0.4f, lensH * 0.4f)
                    )
                    drawRoundRect(
                        Color(0xFF1F1C22),
                        Offset(ex + ew * 0.5f - lensW, ey - lensH * 0.45f),
                        Size(lensW, lensH),
                        CornerRadius(lensH * 0.4f, lensH * 0.4f)
                    )
                    drawLine(
                        Color(0xFF1F1C22),
                        Offset(ex - ew * 0.09f, ey - lensH * 0.10f),
                        Offset(ex + ew * 0.09f, ey - lensH * 0.10f),
                        4f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        Color.White.copy(alpha = 0.5f),
                        Offset(ex - ew * 0.36f, ey - lensH * 0.22f),
                        Offset(ex - ew * 0.26f, ey + lensH * 0.08f),
                        2.5f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Vòng cổ vàng kèm chuông nhỏ ngay cổ Boss
            if (hasGoldCollar) {
                val nx = w * anchor.neckX
                val ny = h * anchor.neckY + if (hasScarf) h * 0.03f else 0f
                val nw = w * anchor.neckW * 0.94f
                rotate(degrees = anchor.tiltDeg, pivot = Offset(nx, ny)) {
                    val strap = Path().apply {
                        moveTo(nx - nw * 0.48f, ny - nw * 0.08f)
                        quadraticBezierTo(nx, ny + nw * 0.16f, nx + nw * 0.48f, ny - nw * 0.08f)
                    }
                    drawPath(strap, OutlineBrown, style = Stroke(width = nw * 0.14f, cap = StrokeCap.Round))
                    drawPath(strap, SunnyYellow, style = Stroke(width = nw * 0.085f, cap = StrokeCap.Round))
                    val bellR = nw * 0.115f
                    val bellCy = ny + nw * 0.17f
                    drawCircle(SunnyYellow, bellR, Offset(nx, bellCy))
                    drawCircle(OutlineBrown, bellR, Offset(nx, bellCy), style = Stroke(2f))
                    drawCircle(OutlineBrown, bellR * 0.22f, Offset(nx, bellCy + bellR * 0.35f))
                }
            }

            // Khuyên tai vàng gắn hai bên tai Boss
            if (hasEarrings) {
                val er = w * anchor.earSize * 0.28f
                val drawEarring = { ex: Float, ey: Float, tilt: Float ->
                    rotate(degrees = anchor.tiltDeg + tilt, pivot = Offset(ex, ey)) {
                        drawCircle(OutlineBrown, er, Offset(ex, ey), style = Stroke(width = er * 0.55f))
                        drawCircle(SunnyYellow, er, Offset(ex, ey), style = Stroke(width = er * 0.28f))
                        val gem = Path().apply {
                            moveTo(ex, ey + er * 0.85f)
                            lineTo(ex + er * 0.85f, ey + er * 1.85f)
                            lineTo(ex, ey + er * 2.85f)
                            lineTo(ex - er * 0.85f, ey + er * 1.85f)
                            close()
                        }
                        drawPath(gem, Color(0xFF63D9FF))
                        drawPath(gem, OutlineBrown, style = Stroke(1.8f, join = StrokeJoin.Round))
                    }
                }
                drawEarring(w * anchor.leftEarX, h * anchor.leftEarY, -8f)
                drawEarring(w * anchor.rightEarX, h * anchor.rightEarY, 8f)
            }

            // Vương miện vàng trên đỉnh đầu
            if (hasCrown) {
                val hx = w * anchor.headX
                val hy = h * anchor.headY
                val cw = w * anchor.headW * 0.72f
                val ch = cw * 0.58f
                rotate(degrees = anchor.tiltDeg, pivot = Offset(hx, hy)) {
                    val crown = Path().apply {
                        moveTo(hx - cw * 0.46f, hy - ch * 0.12f)
                        lineTo(hx - cw * 0.42f, hy - ch * 0.84f)
                        lineTo(hx - cw * 0.16f, hy - ch * 0.46f)
                        lineTo(hx, hy - ch)
                        lineTo(hx + cw * 0.16f, hy - ch * 0.46f)
                        lineTo(hx + cw * 0.42f, hy - ch * 0.84f)
                        lineTo(hx + cw * 0.46f, hy - ch * 0.12f)
                        close()
                    }
                    drawPath(crown, SunnyYellow)
                    drawPath(crown, OutlineBrown, style = Stroke(2.2f, join = StrokeJoin.Round))
                    drawCircle(Color(0xFFFF6B8B), cw * 0.065f, Offset(hx, hy - ch))
                    drawCircle(Color(0xFF5CC8FF), cw * 0.05f, Offset(hx, hy - ch * 0.28f))
                }
            }
        }
    }
}
