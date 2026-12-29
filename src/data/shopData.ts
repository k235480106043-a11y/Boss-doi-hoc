import { DecorItem, FoodItem, WearableItem } from '../types';

export const FOOD_ITEMS: FoodItem[] = [
  {
    id: 'dry_food',
    name: 'Hạt dinh dưỡng',
    description: 'Giòn thơm giàu đạm cho chó/mèo, +20% độ no.',
    price: 3,
    fullnessGain: 20,
    emoji: '🥣',
  },
  {
    id: 'salmon_bone',
    name: 'Xương gặm / Cá hồi tươi',
    description: 'Món khoái khẩu chắc khỏe, +35% độ no.',
    price: 5,
    fullnessGain: 35,
    emoji: '🐟',
  },
  {
    id: 'chicken_pate',
    name: 'Pate thịt gà cao cấp',
    description: 'Mềm mịn béo ngậy, +55% độ no và hết dỗi ngay!',
    price: 8,
    fullnessGain: 55,
    clearsSulk: true,
    emoji: '🥫',
  },
  {
    id: 'creamy_treat',
    name: 'Súp thưởng dinh dưỡng',
    description: 'Siêu ngon, +80% độ no, hết dỗi và tăng mạnh tâm trạng!',
    price: 12,
    fullnessGain: 80,
    clearsSulk: true,
    moodBoost: true,
    emoji: '🍗',
  },
];

export const ACCESSORY_ITEMS: WearableItem[] = [
  {
    id: 'gold_collar',
    name: 'Vòng cổ vàng',
    description: 'Vòng cổ mạ vàng kèm chuông nhỏ xinh ngay cổ Boss.',
    price: 10,
    emoji: '🔔',
  },
  {
    id: 'bowtie',
    name: 'Nơ cổ xinh',
    description: 'Chiếc nơ đỏ chúm chím ngay cổ Boss.',
    price: 12,
    emoji: '🎀',
  },
  {
    id: 'sunglasses',
    name: 'Kính râm',
    description: 'Đeo ngang mắt, phong cách học bá cực ngầu.',
    price: 15,
    emoji: '🕶️',
  },
  {
    id: 'scarf',
    name: 'Khăn quàng cổ',
    description: 'Đỏ rực rỡ giữ ấm cổ cho Boss.',
    price: 16,
    emoji: '🧣',
  },
  {
    id: 'earrings',
    name: 'Khuyên tai',
    description: 'Cặp khuyên tai vàng lấp lánh gắn hai bên tai Boss.',
    price: 20,
    emoji: '💎',
  },
  {
    id: 'crown',
    name: 'Vương miện vàng',
    description: 'Tỏa sáng lấp lánh trên đỉnh đầu Boss.',
    price: 22,
    emoji: '👑',
  },
];

export const DECOR_ITEMS: DecorItem[] = [
  {
    id: 'toy_ball',
    name: 'Bóng đồ chơi',
    description: 'Quả bóng sọc màu sắc đặt cạnh giường ngủ.',
    price: 10,
    emoji: '⚽',
  },
  {
    id: 'plant',
    name: 'Chậu cây xanh',
    description: 'Đặt góc trái phòng cho không gian tươi mát.',
    price: 12,
    emoji: '🪴',
  },
  {
    id: 'night_lamp',
    name: 'Đèn ngủ ấm áp',
    description: 'Đèn bàn ánh vàng đặt ngay cạnh giường Boss.',
    price: 14,
    emoji: '🛋️',
  },
  {
    id: 'lantern',
    name: 'Đèn lồng đỏ',
    description: 'Treo góc trần phải mang nét Á Đông ấm áp.',
    price: 15,
    emoji: '🏮',
  },
  {
    id: 'rug',
    name: 'Thảm lông êm',
    description: 'Nâng cấp thảm mây hồng êm ái nơi Boss ngồi.',
    price: 20,
    emoji: '☁️',
  },
  {
    id: 'calligraphy',
    name: 'Tranh thư pháp "Học"',
    description: 'Chữ 学 treo tường nhắc nhở chăm chỉ mỗi ngày.',
    price: 25,
    emoji: '📜',
  },
];
