export type PetType = 'cat' | 'dog';

export type PetMood = 'happy' | 'hungry' | 'sad' | 'sleepy';

export type AppScreen = 'onboarding' | 'home' | 'quiz' | 'shop' | 'vocab' | 'source';

export type QuestionType = 'pick_meaning' | 'pick_hanzi' | 'odd_one_out';

export type ShopTab = 'food' | 'accessory' | 'decor';

export interface VocabWord {
  id: number;
  hanzi: string;
  pinyin: string;
  meaning: string;
  hskLevel: 1 | 2 | 3 | 4 | 5;
  topic: string;
  exampleHanzi?: string;
  examplePinyin?: string;
  exampleMeaning?: string;
}

export interface QuizQuestion {
  index: number;
  type: QuestionType;
  prompt: string;
  promptPinyin?: string;
  hskLevel: number;
  topic: string;
  options: string[];
  optionSubtitles?: string[];
  correctIndex: number;
  targetWord: VocabWord;
  explanation: string;
}

export interface FoodItem {
  id: string;
  name: string;
  description: string;
  price: number;
  fullnessGain: number;
  clearsSulk?: boolean;
  moodBoost?: boolean;
  emoji: string;
}

export interface WearableItem {
  id: string;
  name: string;
  description: string;
  price: number;
  emoji: string;
}

export interface DecorItem {
  id: string;
  name: string;
  description: string;
  price: number;
  emoji: string;
}

export interface GameState {
  onboarded: boolean;
  petType: PetType;
  petName: string;
  selectedHskFilter: number; // 1..5 or 0 = mixed
  coins: number;
  fullness: number;
  isSulking: boolean;
  isSleeping: boolean;
  xp: number;
  studyStreak: number;
  lastStudyDate: string | null; // YYYY-MM-DD
  foodInventory: Record<string, number>;
  masteredWordIds: number[];
  ownedAccessories: string[];
  equippedAccessories: string[];
  ownedDecor: string[];
  activeDecor: string[];
  lastActiveTimestamp: number;
  justEvolvedTo: number | null;
  lastReactionMessage: string | null;
}

export interface QuizResult {
  correctCount: number;
  totalCount: number;
  masteredWordIds: number[];
  coinsEarned: number;
  bonusCoins: number;
}

export function getTotalFoodCount(inventory: Record<string, number>): number {
  return Object.values(inventory).reduce((sum, qty) => sum + Math.max(0, qty || 0), 0);
}

export function getEvolutionStage(masteredCount: number) {
  if (masteredCount >= 50) {
    return { level: 3, min: 50, max: 150, catTitle: 'Mèo Hoàng Gia', dogTitle: 'Chó Hoàng Gia' };
  }
  if (masteredCount >= 20) {
    return { level: 2, min: 20, max: 50, catTitle: 'Mèo lớn', dogTitle: 'Chó lớn' };
  }
  return { level: 1, min: 0, max: 20, catTitle: 'Mèo con', dogTitle: 'Chó con' };
}

export function getXpProgress(xp: number) {
  const level = Math.floor(xp / 100) + 1;
  const current = xp % 100;
  return { level, current, max: 100, percent: Math.min(100, current) };
}

export function getPetMood(
  fullness: number,
  isSulking: boolean,
  isSleeping: boolean
): { id: PetMood; label: string } {
  if (isSleeping) return { id: 'sleepy', label: 'Ngủ' };
  if (isSulking) return { id: 'sad', label: 'Dỗi' };
  if (fullness < 30) return { id: 'hungry', label: 'Đói' };
  return { id: 'happy', label: 'Vui' };
}

export function getDefaultName(petType: PetType): string {
  return petType === 'cat' ? 'Boss Mèo' : 'Boss Chó';
}

export function getTodayDateString(): string {
  const now = new Date();
  const y = now.getFullYear();
  const m = String(now.getMonth() + 1).padStart(2, '0');
  const d = String(now.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function computeNextStreak(currentStreak: number, lastStudyDate: string | null): { streak: number; today: string } {
  const today = getTodayDateString();
  if (!lastStudyDate) {
    return { streak: 1, today };
  }
  if (lastStudyDate === today) {
    return { streak: Math.max(1, currentStreak), today };
  }
  const prev = new Date(`${lastStudyDate}T00:00:00`);
  const curr = new Date(`${today}T00:00:00`);
  const diffDays = Math.round((curr.getTime() - prev.getTime()) / (1000 * 60 * 60 * 24));
  if (diffDays === 1) {
    return { streak: Math.max(1, currentStreak) + 1, today };
  }
  return { streak: 1, today };
}
