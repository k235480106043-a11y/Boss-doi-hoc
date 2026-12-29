import { GameState } from '../types';

const STORAGE_KEY = 'boss_doi_hoc_state_v1';

export const DEFAULT_GAME_STATE: GameState = {
  onboarded: false,
  petType: 'cat',
  petName: 'Boss Mèo',
  selectedHskFilter: 1,
  coins: 0,
  fullness: 35,
  isSulking: false,
  isSleeping: false,
  xp: 0,
  studyStreak: 0,
  lastStudyDate: null,
  foodInventory: {},
  masteredWordIds: [],
  ownedAccessories: [],
  equippedAccessories: [],
  ownedDecor: [],
  activeDecor: [],
  lastActiveTimestamp: Date.now(),
  justEvolvedTo: null,
  lastReactionMessage: null,
};

export function loadGameState(): GameState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return DEFAULT_GAME_STATE;
    const parsed = JSON.parse(raw) as Partial<GameState>;
    const now = Date.now();
    const lastActive = parsed.lastActiveTimestamp ?? now;
    let fullness = typeof parsed.fullness === 'number' ? parsed.fullness : 35;
    let isSulking = Boolean(parsed.isSulking);

    if (parsed.onboarded) {
      const elapsedHours = Math.max(0, (now - lastActive) / (1000 * 60 * 60));
      if (elapsedHours >= 1) {
        const decay = Math.floor(elapsedHours * 3.5);
        fullness = Math.max(0, Math.min(100, fullness - decay));
      }
      if (elapsedHours >= 12) {
        isSulking = true;
      }
    }

    const masteredWordIds = Array.isArray(parsed.masteredWordIds) ? parsed.masteredWordIds : [];
    const xp = typeof parsed.xp === 'number' ? parsed.xp : masteredWordIds.length * 10;
    const rawInv = parsed.foodInventory && typeof parsed.foodInventory === 'object' ? parsed.foodInventory : {};
    const foodInventory: Record<string, number> = {};
    for (const [k, v] of Object.entries(rawInv)) {
      if (typeof v === 'number' && v > 0) {
        foodInventory[k] = Math.floor(v);
      }
    }

    const migrateAccessoryIds = (arr: unknown): string[] => {
      if (!Array.isArray(arr)) return [];
      const mapped = arr
        .map((id) => {
          if (id === 'beanie') return 'gold_collar';
          if (id === 'cape') return 'earrings';
          return typeof id === 'string' ? id : '';
        })
        .filter(Boolean);
      return Array.from(new Set(mapped));
    };

    return {
      ...DEFAULT_GAME_STATE,
      ...parsed,
      fullness,
      isSulking,
      isSleeping: Boolean(parsed.isSleeping),
      xp,
      studyStreak: typeof parsed.studyStreak === 'number' ? parsed.studyStreak : 0,
      lastStudyDate: typeof parsed.lastStudyDate === 'string' ? parsed.lastStudyDate : null,
      foodInventory,
      masteredWordIds,
      ownedAccessories: migrateAccessoryIds(parsed.ownedAccessories),
      equippedAccessories: migrateAccessoryIds(parsed.equippedAccessories),
      ownedDecor: Array.isArray(parsed.ownedDecor) ? parsed.ownedDecor : [],
      activeDecor: Array.isArray(parsed.activeDecor) ? parsed.activeDecor : [],
    };
  } catch {
    return DEFAULT_GAME_STATE;
  }
}

export function saveGameState(state: GameState): void {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // Ignore storage quota errors
  }
}

export function clearGameState(): void {
  try {
    localStorage.removeItem(STORAGE_KEY);
  } catch {
    // Ignore
  }
}
