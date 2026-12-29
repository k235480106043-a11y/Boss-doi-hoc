package com.bossdoihoc.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bossdoihoc.app.data.ShopData
import com.bossdoihoc.app.model.FoodItem
import com.bossdoihoc.app.ui.theme.CocoaInk
import com.bossdoihoc.app.ui.theme.MintBg
import com.bossdoihoc.app.ui.theme.MintDark
import com.bossdoihoc.app.ui.theme.MintPrimary
import com.bossdoihoc.app.ui.theme.MutedCocoa
import com.bossdoihoc.app.ui.theme.PeachPrimary
import com.bossdoihoc.app.ui.theme.WarmBorder

@Composable
fun FoodBagDialog(
    petName: String,
    fullness: Int,
    foodInventory: Map<String, Int>,
    onDismiss: () -> Unit,
    onFeed: (FoodItem) -> Unit,
    onGoShop: () -> Unit
) {
    val totalFood = foodInventory.values.sum()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = Color(0xFFFFF9EF),
        title = {
            Column {
                Text("Túi đồ ăn", fontWeight = FontWeight.Bold, color = CocoaInk)
                Text(
                    text = "Độ no của $petName: $fullness% · Còn $totalFood món",
                    fontSize = 12.sp,
                    color = MutedCocoa
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ShopData.foodItems.forEach { item ->
                    val qty = foodInventory[item.id] ?: 0
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, WarmBorder, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color(0xFFFFF4E3), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.emoji, fontSize = 24.sp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CocoaInk
                                    )
                                    Text(
                                        text = "x$qty",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (qty > 0) MintDark else MutedCocoa,
                                        modifier = Modifier
                                            .background(
                                                if (qty > 0) MintBg else Color(0xFFF3E9DC),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                                Text(
                                    text = "+${item.fullnessGain}% no${if (item.clearsSulk) " · Hết dỗi" else ""}${if (item.moodBoost) " · Vui cực" else ""}",
                                    fontSize = 11.sp,
                                    color = MutedCocoa
                                )
                            }
                            Button(
                                onClick = { onFeed(item) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (qty > 0) MintPrimary else Color(0xFFEFE3D2)
                                )
                            ) {
                                Text(
                                    text = if (qty > 0) "Cho ăn" else "Hết",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (qty > 0) Color.White else MutedCocoa
                                )
                            }
                        }
                    }
                }
                if (totalFood == 0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Túi đồ đang trống! Hãy ghé Cửa hàng để mua đồ ăn cho $petName nhé.",
                        fontSize = 12.sp,
                        color = Color(0xFF9C3E12)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onGoShop,
                colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Mua thêm", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = CocoaInk)
            }
        }
    )
}
