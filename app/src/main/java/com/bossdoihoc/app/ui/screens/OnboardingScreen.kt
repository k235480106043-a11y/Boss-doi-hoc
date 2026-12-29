package com.bossdoihoc.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.bossdoihoc.app.model.PetMood
import com.bossdoihoc.app.model.PetType
import com.bossdoihoc.app.ui.components.PetAvatarCanvas
import com.bossdoihoc.app.ui.theme.AmberPrimary
import com.bossdoihoc.app.ui.theme.CocoaInk
import com.bossdoihoc.app.ui.theme.CreamBg
import com.bossdoihoc.app.ui.theme.MutedCocoa
import com.bossdoihoc.app.ui.theme.SoftPeach
import com.bossdoihoc.app.ui.theme.WarmBorder

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onComplete: (PetType, String, Int) -> Unit
) {
    var selectedPet by remember { mutableStateOf(PetType.CAT) }
    var petName by remember { mutableStateOf(PetType.CAT.defaultName) }
    var nameEdited by remember { mutableStateOf(false) }
    var selectedHsk by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Boss Đòi Học",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = CocoaInk
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Học từ vựng HSK 1–5 mỗi ngày để nuôi Boss no căng và tiến hóa Hoàng Gia!",
            fontSize = 14.sp,
            color = MutedCocoa,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Xem trước Boss
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFFFFEFE0),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, WarmBorder, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PetAvatarCanvas(
                    petType = selectedPet,
                    mood = PetMood.HAPPY,
                    stage = EvolutionStage.STAGE_1,
                    equippedAccessories = emptySet(),
                    modifier = Modifier.size(160.dp)
                )
                Text(
                    text = petName.ifBlank { selectedPet.defaultName },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CocoaInk
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Chọn Mèo / Chó
        Text(
            text = "1. Chọn Boss đồng hành",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = CocoaInk,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PetType.entries.forEach { type ->
                val isSelected = selectedPet == type
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) SoftPeach else Color.White,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) AmberPrimary else WarmBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable {
                            selectedPet = type
                            if (!nameEdited) {
                                petName = type.defaultName
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = if (type == PetType.CAT) "🐱" else "🐶", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = type.label,
                            fontWeight = FontWeight.Bold,
                            color = CocoaInk
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Đặt tên Boss
        Text(
            text = "2. Đặt tên cho Boss",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = CocoaInk,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = petName,
            onValueChange = {
                if (it.length <= 20) {
                    petName = it
                    nameEdited = true
                }
            },
            placeholder = { Text(selectedPet.defaultName) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Chọn cấp độ HSK mặc định
        Text(
            text = "3. Cấp độ HSK mặc định",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = CocoaInk,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { level ->
                FilterChip(
                    selected = selectedHsk == level,
                    onClick = { selectedHsk = level },
                    label = { Text("HSK $level", fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmberPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Button(
            onClick = {
                val finalName = petName.trim().ifEmpty { selectedPet.defaultName }
                onComplete(selectedPet, finalName, selectedHsk)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
        ) {
            Text(
                text = "Bắt đầu nuôi Boss!",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
