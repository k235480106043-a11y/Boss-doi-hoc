package com.bossdoihoc.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bossdoihoc.app.data.VocabData
import com.bossdoihoc.app.model.EvolutionStage
import com.bossdoihoc.app.model.FoodItem
import com.bossdoihoc.app.model.GameState
import com.bossdoihoc.app.model.PetMood
import com.bossdoihoc.app.ui.components.BossRoomView
import com.bossdoihoc.app.ui.components.FeedingPhase
import com.bossdoihoc.app.ui.theme.CocoaInk
import com.bossdoihoc.app.ui.theme.CreamBg
import com.bossdoihoc.app.ui.theme.CrimsonError
import com.bossdoihoc.app.ui.theme.GoldBg
import com.bossdoihoc.app.ui.theme.MintBg
import com.bossdoihoc.app.ui.theme.MintDark
import com.bossdoihoc.app.ui.theme.MintPrimary
import com.bossdoihoc.app.ui.theme.MutedCocoa
import com.bossdoihoc.app.ui.theme.PeachDark
import com.bossdoihoc.app.ui.theme.PeachPrimary
import com.bossdoihoc.app.ui.theme.SunnyYellow
import com.bossdoihoc.app.ui.theme.WarmBorder

@Composable
fun HomeScreen(
    state: GameState,
    excitedTrigger: Int,
    feedingPhase: FeedingPhase,
    feedingItem: FoodItem?,
    onSelectHsk: (Int) -> Unit,
    onStartQuiz: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenVocabBook: () -> Unit,
    onOpenFoodBag: () -> Unit,
    onOpenWardrobe: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSleep: () -> Unit,
    onPetTap: () -> Unit
) {
    val totalWords = VocabData.allWords.size
    val mastered = state.masteredWordIds.size
    val stage = state.evolutionStage
    val mood = state.mood

    val speechText = state.lastReactionMessage ?: when {
        state.justEvolvedTo != null ->
            "Oa! Ta vừa tiến hóa lên Cấp ${state.justEvolvedTo} (${stage.titleFor(state.petType)})!"
        mood == PetMood.SLEEPY -> "Zzz... Ngủ ngon mơ về chữ Hán!"
        mood == PetMood.SAD -> "Huhu... Lâu rồi chưa học, ta buồn lắm đấy!"
        mood == PetMood.HUNGRY -> "Bụng đói rồi! Học 10 câu kiếm xu mua đồ ăn nha!"
        else -> "Vui quá! Chạm vào ta hoặc bấm Học ngay nha!"
    }

    val fullnessColor = when {
        state.fullness < 30 -> CrimsonError
        state.fullness < 60 -> SunnyYellow
        else -> MintPrimary
    }

    // Bố cục gọn vừa khung điện thoại để luôn thấy Boss + nút "Học ngay" mà KHÔNG cần cuộn!
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top HUD: Số xu, Chuỗi ngày học, Cài đặt
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GoldBg,
                        modifier = Modifier.border(2.dp, SunnyYellow, RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = "🪙 ${state.coins}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7A4B00),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFE6D6),
                        modifier = Modifier.border(2.dp, Color(0xFFFF9D6B), RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = "🔥 ${state.studyStreak} ngày",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9C3E12),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Cài đặt",
                        tint = CocoaInk
                    )
                }
            }

            // Hai thanh trạng thái trên cùng: Độ no & Kinh nghiệm (XP)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "No ${state.fullness}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CocoaInk
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { state.fullness / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = fullnessColor,
                        trackColor = Color(0xFFF2E2CE)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "XP ${state.xpInLevel}/100",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MintDark
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { state.xpInLevel / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = MintPrimary,
                        trackColor = MintBg
                    )
                }
            }

            // Phòng Boss ấm cúng (luôn thấy trọn vẹn không cần cuộn)
            BossRoomView(
                petType = state.petType,
                mood = mood,
                stage = stage,
                fullness = state.fullness,
                foodCount = state.totalFoodCount,
                ownedGearCount = state.ownedAccessories.size + state.ownedDecor.size,
                equippedAccessories = state.equippedAccessories,
                activeDecor = state.activeDecor,
                speechText = speechText,
                isSleeping = state.isSleeping,
                excitedTrigger = excitedTrigger,
                feedingPhase = feedingPhase,
                feedingItem = feedingItem,
                onOpenFoodBag = onOpenFoodBag,
                onOpenWardrobe = onOpenWardrobe,
                onToggleSleep = onToggleSleep,
                onPetTap = onPetTap
            )

            // Dòng thông tin ngắn dưới phòng
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, start = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${state.petName} · Cấp ${stage.level} (${stage.titleFor(state.petType)})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CocoaInk
                )
                Text(
                    text = "${mood.emoji} ${mood.label} · $mastered/$totalWords từ",
                    fontSize = 12.sp,
                    color = MutedCocoa
                )
            }
        }

        // Vùng thao tác dưới ngón cái (HSK chips + Nút Học ngay nổi khối + 2 nút phụ)
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(1, 2, 3, 4, 5, 0).forEach { lvl ->
                    val label = if (lvl == 0) "Trộn" else "HSK $lvl"
                    FilterChip(
                        selected = state.selectedHskFilter == lvl,
                        onClick = { onSelectHsk(lvl) },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MintPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Nút "Học ngay" nổi khối 3D
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PeachDark, RoundedCornerShape(18.dp))
                    .padding(bottom = 4.dp)
            ) {
                Button(
                    onClick = onStartQuiz,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Học ngay (10 câu)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GoldBg,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .border(2.dp, SunnyYellow, RoundedCornerShape(16.dp))
                ) {
                    Button(
                        onClick = onOpenShop,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = Color(0xFF7A4B00))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Cửa hàng", color = Color(0xFF7A4B00), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MintBg,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .border(2.dp, Color(0xFF5CD4B2), RoundedCornerShape(16.dp))
                ) {
                    Button(
                        onClick = onOpenVocabBook,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text("📖 Sổ từ vựng", color = MintDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
