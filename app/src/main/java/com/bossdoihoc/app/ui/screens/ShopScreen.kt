package com.bossdoihoc.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bossdoihoc.app.data.ShopData
import com.bossdoihoc.app.model.FoodItem
import com.bossdoihoc.app.model.GameState
import com.bossdoihoc.app.model.ShopTab
import com.bossdoihoc.app.ui.theme.CocoaInk
import com.bossdoihoc.app.ui.theme.CreamBg
import com.bossdoihoc.app.ui.theme.GoldBg
import com.bossdoihoc.app.ui.theme.MintBg
import com.bossdoihoc.app.ui.theme.MintDark
import com.bossdoihoc.app.ui.theme.MintPrimary
import com.bossdoihoc.app.ui.theme.MutedCocoa
import com.bossdoihoc.app.ui.theme.PeachDark
import com.bossdoihoc.app.ui.theme.PeachPrimary
import com.bossdoihoc.app.ui.theme.SunnyYellow
import com.bossdoihoc.app.ui.theme.WarmBorder

private data class ShopGridEntry(
    val id: String,
    val emoji: String,
    val title: String,
    val description: String,
    val badgeText: String,
    val actionLabel: String,
    val highlightColor: Color,
    val shadowColor: Color,
    val textColor: Color,
    val isActive: Boolean,
    val isOwned: Boolean,
    val onAction: () -> Unit
)

@Composable
fun ShopScreen(
    state: GameState,
    onBuyFood: (FoodItem) -> Unit,
    onBuyOrToggleAccessory: (String, Int, String) -> Unit,
    onBuyOrToggleDecor: (String, Int, String) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(ShopTab.FOOD) }

    val entries: List<ShopGridEntry> = when (selectedTab) {
        ShopTab.FOOD -> ShopData.foodItems.map { item ->
            val canAfford = state.coins >= item.price
            val qty = state.foodInventory[item.id] ?: 0
            ShopGridEntry(
                id = item.id,
                emoji = item.emoji,
                title = item.name,
                description = item.description,
                badgeText = "🪙 ${item.price} xu · Túi: $qty",
                actionLabel = "Mua cất túi",
                highlightColor = if (canAfford) PeachPrimary else Color(0xFFEFE3D2),
                shadowColor = if (canAfford) PeachDark else Color(0xFFD3C0A8),
                textColor = if (canAfford) Color.White else MutedCocoa,
                isActive = false,
                isOwned = qty > 0,
                onAction = { onBuyFood(item) }
            )
        }
        ShopTab.ACCESSORY -> ShopData.accessories.map { item ->
            val owned = item.id in state.ownedAccessories
            val equipped = item.id in state.equippedAccessories
            val canAfford = state.coins >= item.price
            ShopGridEntry(
                id = item.id,
                emoji = item.emoji,
                title = item.name,
                description = item.description,
                badgeText = when {
                    equipped -> "Đang mặc"
                    owned -> "Đã sở hữu"
                    else -> "🪙 ${item.price} xu"
                },
                actionLabel = when {
                    !owned -> "Mua"
                    equipped -> "Đang mặc"
                    else -> "Mặc ngay"
                },
                highlightColor = when {
                    equipped -> Color(0xFFFFF3E2)
                    owned -> MintPrimary
                    canAfford -> PeachPrimary
                    else -> Color(0xFFEFE3D2)
                },
                shadowColor = when {
                    equipped -> WarmBorder
                    owned -> MintDark
                    canAfford -> PeachDark
                    else -> Color(0xFFD3C0A8)
                },
                textColor = when {
                    equipped -> CocoaInk
                    owned || canAfford -> Color.White
                    else -> MutedCocoa
                },
                isActive = equipped,
                isOwned = owned,
                onAction = { onBuyOrToggleAccessory(item.id, item.price, item.name) }
            )
        }
        ShopTab.DECOR -> ShopData.decorItems.map { item ->
            val owned = item.id in state.ownedDecor
            val active = item.id in state.activeDecor
            val canAfford = state.coins >= item.price
            ShopGridEntry(
                id = item.id,
                emoji = item.emoji,
                title = item.name,
                description = item.description,
                badgeText = when {
                    active -> "Đang trưng bày"
                    owned -> "Đã sở hữu"
                    else -> "🪙 ${item.price} xu"
                },
                actionLabel = when {
                    !owned -> "Mua"
                    active -> "Đang trưng bày"
                    else -> "Đặt ngay"
                },
                highlightColor = when {
                    active -> Color(0xFFFFF3E2)
                    owned -> MintPrimary
                    canAfford -> PeachPrimary
                    else -> Color(0xFFEFE3D2)
                },
                shadowColor = when {
                    active -> WarmBorder
                    owned -> MintDark
                    canAfford -> PeachDark
                    else -> Color(0xFFD3C0A8)
                },
                textColor = when {
                    active -> CocoaInk
                    owned || canAfford -> Color.White
                    else -> MutedCocoa
                },
                isActive = active,
                isOwned = owned,
                onAction = { onBuyOrToggleDecor(item.id, item.price, item.name) }
            )
        }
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
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = CocoaInk
                    )
                }
                Text(
                    text = "Cửa hàng & Tủ đồ",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = CocoaInk
                )
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GoldBg,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .border(2.dp, SunnyYellow, RoundedCornerShape(14.dp))
            ) {
                Text(
                    text = "🪙 ${state.coins} xu",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF7A4B00),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = CreamBg,
            contentColor = PeachPrimary
        ) {
            ShopTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = {
                        Text(
                            text = tab.label,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == tab) PeachDark else MutedCocoa
                        )
                    }
                )
            }
        }

        // Lưới thẻ 2 cột dễ thương, nút luôn bấm được để báo thiếu xu!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Độ no của ${state.petName}: ${state.fullness}% · ${state.mood.label}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MutedCocoa
            )

            entries.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { entry ->
                        ShopGridCard(
                            entry = entry,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ShopGridCard(
    entry: ShopGridEntry,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        modifier = modifier.border(
            width = 2.dp,
            color = if (entry.isActive) MintPrimary else WarmBorder,
            shape = RoundedCornerShape(22.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .background(
                        if (entry.isActive) MintBg else Color(0xFFFFF4E3),
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = entry.emoji, fontSize = 34.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = entry.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = CocoaInk,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = entry.description,
                fontSize = 11.sp,
                color = MutedCocoa,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(30.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (entry.isOwned) MintBg else GoldBg, RoundedCornerShape(10.dp))
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.badgeText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (entry.isOwned) MintDark else Color(0xFF9C6100)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(entry.shadowColor, RoundedCornerShape(14.dp))
                    .padding(bottom = 3.dp)
            ) {
                Button(
                    onClick = entry.onAction, // Luôn cho bấm để hiển thị thông báo khi chưa đủ xu
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = entry.highlightColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                ) {
                    Text(
                        text = entry.actionLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = entry.textColor
                    )
                }
            }
        }
    }
}
