package com.bossdoihoc.app.data

import com.bossdoihoc.app.model.DecorItem
import com.bossdoihoc.app.model.FoodItem
import com.bossdoihoc.app.model.WearableItem

object ShopData {
    val foodItems = listOf(
        FoodItem(
            id = "dry_food",
            name = "Hạt dinh dưỡng",
            description = "Giòn thơm giàu đạm cho chó/mèo, +20% độ no.",
            price = 3,
            fullnessGain = 20,
            clearsSulk = false,
            moodBoost = false,
            emoji = "🥣"
        ),
        FoodItem(
            id = "salmon_bone",
            name = "Xương gặm / Cá hồi tươi",
            description = "Món khoái khẩu chắc khỏe, +35% độ no.",
            price = 5,
            fullnessGain = 35,
            clearsSulk = false,
            moodBoost = false,
            emoji = "🐟"
        ),
        FoodItem(
            id = "chicken_pate",
            name = "Pate thịt gà cao cấp",
            description = "Mềm mịn béo ngậy, +55% độ no và hết dỗi ngay!",
            price = 8,
            fullnessGain = 55,
            clearsSulk = true,
            moodBoost = false,
            emoji = "🥫"
        ),
        FoodItem(
            id = "creamy_treat",
            name = "Súp thưởng dinh dưỡng",
            description = "Siêu ngon, +80% độ no, hết dỗi và tăng mạnh tâm trạng!",
            price = 12,
            fullnessGain = 80,
            clearsSulk = true,
            moodBoost = true,
            emoji = "🍗"
        )
    )

    val accessories = listOf(
        WearableItem(
            id = "gold_collar",
            name = "Vòng cổ vàng",
            description = "Vòng cổ mạ vàng kèm chuông nhỏ xinh ngay cổ Boss.",
            price = 10,
            emoji = "🔔"
        ),
        WearableItem(
            id = "bowtie",
            name = "Nơ cổ xinh",
            description = "Chiếc nơ đỏ chúm chím ngay cổ Boss.",
            price = 12,
            emoji = "🎀"
        ),
        WearableItem(
            id = "sunglasses",
            name = "Kính râm",
            description = "Đeo ngang mắt, phong cách học bá cực ngầu.",
            price = 15,
            emoji = "🕶️"
        ),
        WearableItem(
            id = "scarf",
            name = "Khăn quàng cổ",
            description = "Đỏ rực rỡ giữ ấm cổ cho Boss.",
            price = 16,
            emoji = "🧣"
        ),
        WearableItem(
            id = "earrings",
            name = "Khuyên tai",
            description = "Cặp khuyên tai vàng lấp lánh gắn hai bên tai Boss.",
            price = 20,
            emoji = "💎"
        ),
        WearableItem(
            id = "crown",
            name = "Vương miện vàng",
            description = "Tỏa sáng lấp lánh trên đỉnh đầu Boss.",
            price = 22,
            emoji = "👑"
        )
    )

    val decorItems = listOf(
        DecorItem(
            id = "toy_ball",
            name = "Bóng đồ chơi",
            description = "Quả bóng sọc màu sắc đặt cạnh giường ngủ.",
            price = 10,
            emoji = "⚽"
        ),
        DecorItem(
            id = "plant",
            name = "Chậu cây xanh",
            description = "Đặt góc trái phòng cho không gian tươi mát.",
            price = 12,
            emoji = "🪴"
        ),
        DecorItem(
            id = "night_lamp",
            name = "Đèn ngủ ấm áp",
            description = "Đèn bàn ánh vàng đặt ngay cạnh giường Boss.",
            price = 14,
            emoji = "🛋️"
        ),
        DecorItem(
            id = "lantern",
            name = "Đèn lồng đỏ",
            description = "Treo góc trần phải mang nét Á Đông ấm áp.",
            price = 15,
            emoji = "🏮"
        ),
        DecorItem(
            id = "rug",
            name = "Thảm lông êm",
            description = "Nâng cấp thảm mây hồng êm ái nơi Boss ngồi.",
            price = 20,
            emoji = "☁️"
        ),
        DecorItem(
            id = "calligraphy",
            name = "Tranh thư pháp \"Học\"",
            description = "Chữ 学 treo tường nhắc nhở chăm chỉ mỗi ngày.",
            price = 25,
            emoji = "📜"
        )
    )
}
