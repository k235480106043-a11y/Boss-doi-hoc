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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bossdoihoc.app.data.ShopData
import com.bossdoihoc.app.ui.theme.CocoaInk
import com.bossdoihoc.app.ui.theme.MintBg
import com.bossdoihoc.app.ui.theme.MintDark
import com.bossdoihoc.app.ui.theme.MintPrimary
import com.bossdoihoc.app.ui.theme.MutedCocoa
import com.bossdoihoc.app.ui.theme.PeachDark
import com.bossdoihoc.app.ui.theme.PeachPrimary
import com.bossdoihoc.app.ui.theme.WarmBorder

@Composable
fun WardrobeDialog(
    petName: String,
    ownedAccessories: Set<String>,
    equippedAccessories: Set<String>,
    ownedDecor: Set<String>,
    activeDecor: Set<String>,
    onToggleAccessory: (String, String) -> Unit,
    onToggleDecor: (String, String) -> Unit,
    onGoShop: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val myAccessories = ShopData.accessories.filter { it.id in ownedAccessories }
    val myDecor = ShopData.decorItems.filter { it.id in ownedDecor }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = Color(0xFFFFF9EF),
        title = {
            Column {
                Text("Tủ đồ của $petName", fontWeight = FontWeight.Bold, color = CocoaInk)
                Text(
                    text = "Đã mua: ${myAccessories.size} phụ kiện · ${myDecor.size} đồ trang trí",
                    fontSize = 12.sp,
                    color = MutedCocoa
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color(0xFFFFF3E2),
                    contentColor = PeachPrimary
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                text = "Phụ kiện",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 0) PeachDark else MutedCocoa
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = "Trang trí phòng",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 1) MintDark else MutedCocoa
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selectedTab == 0) {
                        if (myAccessories.isEmpty()) {
                            Text(
                                text = "Chưa có quần áo/phụ kiện nào. Hãy ghé Cửa hàng để sắm đồ cho $petName nhé!",
                                fontSize = 12.sp,
                                color = MutedCocoa,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            myAccessories.forEach { item ->
                                val equipped = item.id in equippedAccessories
                                WardrobeItemRow(
                                    emoji = item.emoji,
                                    name = item.name,
                                    description = item.description,
                                    isActive = equipped,
                                    activeLabel = "Tháo",
                                    inactiveLabel = "Mặc",
                                    onClick = { onToggleAccessory(item.id, item.name) }
                                )
                            }
                        }
                    } else {
                        if (myDecor.isEmpty()) {
                            Text(
                                text = "Chưa có đồ trang trí nào. Hãy ghé Cửa hàng để mua đồ trang trí phòng nhé!",
                                fontSize = 12.sp,
                                color = MutedCocoa,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            myDecor.forEach { item ->
                                val active = item.id in activeDecor
                                WardrobeItemRow(
                                    emoji = item.emoji,
                                    name = item.name,
                                    description = item.description,
                                    isActive = active,
                                    activeLabel = "Cất đi",
                                    inactiveLabel = "Đặt vào",
                                    onClick = { onToggleDecor(item.id, item.name) }
                                )
                            }
                        }
                    }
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

@Composable
private fun WardrobeItemRow(
    emoji: String,
    name: String,
    description: String,
    isActive: Boolean,
    activeLabel: String,
    inactiveLabel: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.8.dp,
                color = if (isActive) MintPrimary else WarmBorder,
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(if (isActive) MintBg else Color(0xFFFFF4E3), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 22.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CocoaInk)
                Text(description, fontSize = 10.sp, color = MutedCocoa, maxLines = 2)
            }
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) Color(0xFFFFF3E2) else MintPrimary
                )
            ) {
                Text(
                    text = if (isActive) activeLabel else inactiveLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) CocoaInk else Color.White
                )
            }
        }
    }
}
