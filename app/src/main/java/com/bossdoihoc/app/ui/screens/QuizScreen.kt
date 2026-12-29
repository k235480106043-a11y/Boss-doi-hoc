package com.bossdoihoc.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bossdoihoc.app.model.EvolutionStage
import com.bossdoihoc.app.model.PetType
import com.bossdoihoc.app.model.QuestionType
import com.bossdoihoc.app.model.QuizQuestion
import com.bossdoihoc.app.ui.theme.AmberPrimary
import com.bossdoihoc.app.ui.theme.CocoaInk
import com.bossdoihoc.app.ui.theme.CreamBg
import com.bossdoihoc.app.ui.theme.CrimsonBg
import com.bossdoihoc.app.ui.theme.CrimsonError
import com.bossdoihoc.app.ui.theme.GoldBg
import com.bossdoihoc.app.ui.theme.JadeBg
import com.bossdoihoc.app.ui.theme.JadeSuccess
import com.bossdoihoc.app.ui.theme.MutedCocoa
import com.bossdoihoc.app.ui.theme.WarmBorder

data class QuizResult(
    val correctCount: Int,
    val totalCount: Int,
    val masteredWordIds: Set<Int>,
    val coinsEarned: Int,
    val bonusCoins: Int
)

@Composable
fun QuizScreen(
    questions: List<QuizQuestion>,
    hskFilter: Int,
    petType: PetType,
    petName: String,
    previousMasteredCount: Int,
    onSpeak: (String) -> Unit,
    onFinish: (QuizResult) -> Unit,
    onCancel: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var showPinyin by remember { mutableStateOf(true) }
    var correctCount by remember { mutableIntStateOf(0) }
    val newlyMastered = remember { mutableStateListOf<Int>() }
    var finished by remember { mutableStateOf(false) }

    if (finished || questions.isEmpty()) {
        val total = questions.size
        val bonus = if (correctCount == total && total > 0) 5 else 0
        val totalCoins = correctCount + bonus
        val totalMasteredAfter = previousMasteredCount + newlyMastered.distinct().size
        val oldStage = EvolutionStage.fromMasteredCount(previousMasteredCount)
        val newStage = EvolutionStage.fromMasteredCount(totalMasteredAfter)
        val evolved = newStage.level > oldStage.level

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamBg)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (bonus > 0) "🎉" else "✨",
                fontSize = 54.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (bonus > 0) "Xuất sắc tuyệt đối!" else "Hoàn thành nhiệm vụ!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = CocoaInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$petName đã hết dỗi và rất vui vì bạn chăm chỉ học bài!",
                fontSize = 14.sp,
                color = MutedCocoa,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, WarmBorder, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryRow("Số câu trả lời đúng", "$correctCount / $total câu")
                    SummaryRow("Xu từ câu đúng", "+$correctCount xu")
                    if (bonus > 0) {
                        SummaryRow("Thưởng hoàn hảo (10/10)", "+$bonus xu", JadeSuccess)
                    }
                    SummaryRow("Tổng xu nhận được", "+$totalCoins xu", AmberPrimary)
                    SummaryRow(
                        "Chế độ học",
                        if (hskFilter == 0) "Trộn HSK 1–5" else "HSK $hskFilter"
                    )
                }
            }

            if (evolved) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GoldBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, Color(0xFFF3C85D), RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "👑 Chúc mừng Boss tiến hóa!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF7D5300)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$petName đã lên Cấp ${newStage.level}: ${newStage.titleFor(petType)}",
                            fontSize = 14.sp,
                            color = CocoaInk
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = {
                    onFinish(
                        QuizResult(
                            correctCount = correctCount,
                            totalCount = total,
                            masteredWordIds = newlyMastered.toSet(),
                            coinsEarned = totalCoins,
                            bonusCoins = bonus
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
            ) {
                Text(
                    text = "Về phòng của Boss",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        return
    }

    val question = questions[currentIndex]
    val answered = selectedOption != null
    val isCorrect = selectedOption == question.correctIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Header tiến độ câu hỏi
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCancel) {
                Icon(Icons.Rounded.Close, contentDescription = "Thoát", tint = CocoaInk)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Câu ${currentIndex + 1} / ${questions.size}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CocoaInk
                    )
                    Text(
                        text = "${question.type.label} · HSK ${question.hskLevel}",
                        fontSize = 12.sp,
                        color = MutedCocoa
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (currentIndex + 1) / questions.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = AmberPrimary,
                    trackColor = Color(0xFFF3E9DA)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Thẻ câu hỏi
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, WarmBorder, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = when (question.type) {
                        QuestionType.PICK_MEANING -> "Từ này có nghĩa là gì?"
                        QuestionType.PICK_HANZI -> "Chữ Hán nào đúng với nghĩa sau?"
                        QuestionType.ODD_ONE_OUT -> "Kẻ lạc loài · Chủ đề"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MutedCocoa
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = question.prompt,
                    fontSize = if (question.type == QuestionType.PICK_MEANING) 40.sp else 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = CocoaInk,
                    textAlign = TextAlign.Center,
                    lineHeight = if (question.type == QuestionType.PICK_MEANING) 48.sp else 28.sp
                )

                if (question.type == QuestionType.PICK_MEANING) {
                    if (showPinyin && question.promptPinyin != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = question.promptPinyin,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = AmberPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSpeak(question.targetWord.hanzi) },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("🔊 Nghe phát âm", color = CocoaInk, fontWeight = FontWeight.SemiBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Pinyin", fontSize = 13.sp, color = MutedCocoa)
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = showPinyin,
                                onCheckedChange = { showPinyin = it }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4 đáp án
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.options.forEachIndexed { idx, option ->
                val isSelected = selectedOption == idx
                val isRightOption = idx == question.correctIndex

                val bgColor = when {
                    !answered -> Color.White
                    isRightOption -> JadeBg
                    isSelected && !isRightOption -> CrimsonBg
                    else -> Color.White
                }
                val borderColor = when {
                    !answered -> WarmBorder
                    isRightOption -> JadeSuccess
                    isSelected && !isRightOption -> CrimsonError
                    else -> WarmBorder
                }
                val textColor = when {
                    !answered -> CocoaInk
                    isRightOption -> JadeSuccess
                    isSelected && !isRightOption -> CrimsonError
                    else -> MutedCocoa
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bgColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            width = if (answered && (isRightOption || isSelected)) 2.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable(enabled = !answered) {
                            selectedOption = idx
                            if (idx == question.correctIndex) {
                                correctCount++
                                newlyMastered.add(question.targetWord.id)
                            }
                            if (question.type == QuestionType.ODD_ONE_OUT || question.type == QuestionType.PICK_HANZI) {
                                onSpeak(question.targetWord.hanzi)
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option,
                                fontSize = if (question.type == QuestionType.PICK_MEANING) 15.sp else 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            if (answered && idx < question.optionSubtitles.size) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = question.optionSubtitles[idx],
                                    fontSize = 12.sp,
                                    color = MutedCocoa
                                )
                            }
                        }
                        if (answered && isRightOption) {
                            Text("✓ Đúng", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = JadeSuccess)
                        } else if (answered && isSelected && !isRightOption) {
                            Text("✗ Sai", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CrimsonError)
                        }
                    }
                }
            }
        }

        // Phản hồi ngay sau khi trả lời
        if (answered) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isCorrect) JadeBg else CrimsonBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (isCorrect) JadeSuccess else CrimsonError,
                        RoundedCornerShape(18.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isCorrect) "Chính xác! (+1 xu)" else "Chưa đúng rồi!",
                        fontWeight = FontWeight.Bold,
                        color = if (isCorrect) JadeSuccess else CrimsonError,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = question.explanation,
                        fontSize = 13.sp,
                        color = CocoaInk,
                        lineHeight = 19.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (currentIndex + 1 < questions.size) {
                        currentIndex++
                        selectedOption = null
                    } else {
                        finished = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
            ) {
                Text(
                    text = if (currentIndex + 1 < questions.size) "Câu tiếp theo" else "Xem tổng kết",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color = CocoaInk) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, color = MutedCocoa)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}
