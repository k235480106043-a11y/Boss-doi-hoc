package com.bossdoihoc.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bossdoihoc.app.model.PetType
import com.bossdoihoc.app.ui.theme.AmberPrimary
import com.bossdoihoc.app.ui.theme.CrimsonError
import com.bossdoihoc.app.ui.theme.MintDark
import com.bossdoihoc.app.ui.theme.MutedCocoa
import com.bossdoihoc.app.ui.theme.SoftPeach

@Composable
fun SettingsDialog(
    currentName: String,
    currentPetType: PetType,
    isSleeping: Boolean,
    fullness: Int,
    vocabCount: Int,
    isCustomVocab: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, PetType) -> Unit,
    onImportVocab: () -> Unit,
    onResetVocab: () -> Unit,
    onTestAddCoins: () -> Unit,
    onTestReduceFullness: () -> Unit,
    onToggleSleep: () -> Unit,
    onSimulateOneDay: () -> Unit,
    onResetGame: () -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var petType by remember { mutableStateOf(currentPetType) }
    var confirmReset by remember { mutableStateOf(false) }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Chơi lại từ đầu?", fontWeight = FontWeight.Bold) },
            text = { Text("Toàn bộ xu, từ đã thuộc, quần áo và đồ trang trí sẽ bị xóa sạch.") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmReset = false
                        onResetGame()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) {
                    Text("Xác nhận xóa")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("Hủy")
                }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Cài đặt Boss", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 20) name = it },
                    label = { Text("Tên của Boss") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Chọn thú cưng", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PetType.entries.forEach { type ->
                        FilterChip(
                            selected = petType == type,
                            onClick = { petType = type },
                            label = { Text(if (type == PetType.CAT) "🐱 Mèo" else "🐶 Chó") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftPeach
                            )
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Dữ liệu từ vựng", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(
                        text = "$vocabCount từ" + if (isCustomVocab) " (tùy chỉnh)" else " (mặc định)",
                        fontSize = 12.sp,
                        color = MutedCocoa
                    )
                }
                OutlinedButton(
                    onClick = onImportVocab,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MintDark)
                ) {
                    Text("Nhập bộ từ vựng (.json / .csv)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                if (isCustomVocab) {
                    TextButton(onClick = onResetVocab, modifier = Modifier.fillMaxWidth()) {
                        Text("Khôi phục bộ từ vựng mặc định")
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Chế độ thử nghiệm", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(
                        text = "No $fullness% · ${if (isSleeping) "Đang ngủ" else "Đang thức"}",
                        fontSize = 11.sp,
                        color = MutedCocoa
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onTestAddCoins,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("🪙 +100 xu", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onTestReduceFullness,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Giảm no -25%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = onToggleSleep,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (isSleeping) "☀️ Đánh thức Boss" else "🌙 Cho Boss ngủ",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = {
                        onSimulateOneDay()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Giả lập qua 1 ngày (Test đói/dỗi)", fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(2.dp))

                OutlinedButton(
                    onClick = { confirmReset = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError)
                ) {
                    Text("Chơi lại từ đầu")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = name.trim().ifEmpty { petType.defaultName }
                    onSave(clean, petType)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
            ) {
                Text("Lưu thay đổi", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}
