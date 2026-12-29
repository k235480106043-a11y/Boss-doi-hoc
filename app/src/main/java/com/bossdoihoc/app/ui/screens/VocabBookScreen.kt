package com.bossdoihoc.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bossdoihoc.app.data.VocabData
import com.bossdoihoc.app.ui.theme.AmberPrimary
import com.bossdoihoc.app.ui.theme.CocoaInk
import com.bossdoihoc.app.ui.theme.CreamBg
import com.bossdoihoc.app.ui.theme.JadeBg
import com.bossdoihoc.app.ui.theme.JadeSuccess
import com.bossdoihoc.app.ui.theme.MutedCocoa
import com.bossdoihoc.app.ui.theme.PeachPrimary
import com.bossdoihoc.app.ui.theme.WarmBorder

@Composable
fun VocabBookScreen(
    vocabVersion: Int,
    masteredWordIds: Set<Int>,
    onImportVocab: () -> Unit,
    onResetVocab: () -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedLevel by remember { mutableIntStateOf(0) } // 0 = Tất cả
    var searchQuery by remember { mutableStateOf("") }

    val allWords = remember(vocabVersion) { VocabData.allWords }
    val isCustom = remember(vocabVersion) { VocabData.isUsingCustomVocab }
    val filteredWords = remember(allWords, selectedLevel, searchQuery) {
        val q = searchQuery.trim().lowercase()
        allWords.filter { w ->
            val levelMatch = selectedLevel == 0 || w.hskLevel == selectedLevel
            val searchMatch = q.isEmpty() ||
                w.hanzi.lowercase().contains(q) ||
                w.pinyin.lowercase().contains(q) ||
                w.meaning.lowercase().contains(q) ||
                w.topic.lowercase().contains(q)
            levelMatch && searchMatch
        }
    }
    val masteredInFilter = remember(filteredWords, masteredWordIds) {
        filteredWords.count { it.id in masteredWordIds }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại", tint = CocoaInk)
                }
                Column {
                    Text(
                        text = "Sổ từ vựng",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = CocoaInk
                    )
                    if (isCustom) {
                        Text(
                            text = "Đang dùng bộ tùy chỉnh",
                            fontSize = 11.sp,
                            color = MutedCocoa
                        )
                    }
                }
            }
            Text(
                text = "Đã thuộc $masteredInFilter/${filteredWords.size}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = JadeSuccess,
                modifier = Modifier.padding(end = 12.dp)
            )
        }

        // Nút nhập file từ vựng (.json / .csv)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onImportVocab,
                colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Nhập bộ từ vựng (.json / .csv)",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (isCustom) {
                OutlinedButton(
                    onClick = onResetVocab,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Mặc định", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Thanh tìm kiếm
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Tìm chữ Hán, pinyin hoặc nghĩa...", fontSize = 13.sp) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Bộ lọc HSK 1 -> HSK 5
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0, 1, 2, 3, 4, 5).forEach { lvl ->
                val count = if (lvl == 0) allWords.size else allWords.count { it.hskLevel == lvl }
                FilterChip(
                    selected = selectedLevel == lvl,
                    onClick = { selectedLevel = lvl },
                    label = {
                        Text(
                            text = if (lvl == 0) "Tất cả ($count)" else "HSK $lvl ($count)",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmberPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredWords, key = { it.id }) { word ->
                val isMastered = word.id in masteredWordIds
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            width = 1.dp,
                            color = if (isMastered) Color(0xFFB5DFCA) else WarmBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onSpeak(word.hanzi) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.width(88.dp)) {
                            Text(
                                text = word.hanzi,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = CocoaInk
                            )
                            Text(
                                text = word.pinyin,
                                fontSize = 12.sp,
                                color = AmberPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = word.meaning,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CocoaInk
                            )
                            if (!word.exampleHanzi.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = buildString {
                                        append(word.exampleHanzi)
                                        if (!word.exampleMeaning.isNullOrBlank()) {
                                            append(" — ")
                                            append(word.exampleMeaning)
                                        }
                                    },
                                    fontSize = 11.sp,
                                    color = Color(0xFF6D5846)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "HSK ${word.hskLevel} · ${word.topic}",
                                fontSize = 12.sp,
                                color = MutedCocoa
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "🔊",
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isMastered) "Đã thuộc" else "Chưa thuộc",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMastered) JadeSuccess else MutedCocoa,
                                modifier = if (isMastered) {
                                    Modifier
                                        .background(JadeBg, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                } else {
                                    Modifier
                                }
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }
}
