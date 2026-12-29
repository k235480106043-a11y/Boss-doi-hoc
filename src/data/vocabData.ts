import { VocabWord } from '../types';

export const CUSTOM_VOCAB_STORAGE_KEY = 'boss_doi_hoc_custom_vocab_v1';

const FALLBACK_STARTER_WORDS: VocabWord[] = [
  { id: 1, hanzi: '你好', pinyin: 'nǐ hǎo', meaning: 'Xin chào', hskLevel: 1, topic: 'HSK 1' },
  { id: 2, hanzi: '谢谢', pinyin: 'xièxie', meaning: 'Cảm ơn', hskLevel: 1, topic: 'HSK 1' },
  { id: 3, hanzi: '爱', pinyin: 'ài', meaning: 'yêu', hskLevel: 1, topic: 'HSK 1' },
  { id: 4, hanzi: '学习', pinyin: 'xuéxí', meaning: 'học tập', hskLevel: 1, topic: 'HSK 1' },
  { id: 5, hanzi: '猫', pinyin: 'māo', meaning: 'con mèo', hskLevel: 1, topic: 'HSK 1' },
  { id: 6, hanzi: '狗', pinyin: 'gǒu', meaning: 'con chó', hskLevel: 1, topic: 'HSK 1' },
];

export let VOCAB_WORDS: VocabWord[] = loadCustomVocab() ?? FALLBACK_STARTER_WORDS;
let usingCustomVocab = loadCustomVocab() !== null;
let defaultVocabCache: VocabWord[] | null = null;

function clampHskLevel(raw: unknown): 1 | 2 | 3 | 4 | 5 {
  const n = typeof raw === 'number' ? raw : parseInt(String(raw ?? '').replace(/[^0-9]/g, ''), 10);
  if (n === 1 || n === 2 || n === 3 || n === 4 || n === 5) return n;
  return 1;
}

function normalizeWord(raw: Record<string, unknown>, fallbackId: number): VocabWord | null {
  const hanzi = String(raw.hanzi ?? raw.word ?? raw.chinese ?? raw.chữ_hán ?? '').trim();
  const meaning = String(raw.meaning ?? raw.nghĩa ?? raw.vi ?? raw.definition ?? '').trim();
  if (!hanzi || !meaning) return null;

  const pinyin = String(raw.pinyin ?? raw.phiên_âm ?? '').trim();
  const hskLevel = clampHskLevel(raw.hskLevel ?? raw.hsk_level ?? raw.hsk ?? raw.level);
  const rawTopic = String(raw.topic ?? raw.chủ_đề ?? '').trim();
  const topic = rawTopic || `HSK ${hskLevel}`;
  const rawId = typeof raw.id === 'number' ? raw.id : parseInt(String(raw.id ?? ''), 10);
  const id = Number.isFinite(rawId) && rawId > 0 ? Math.floor(rawId) : fallbackId;

  const exampleHanzi = String(raw.exampleHanzi ?? raw.example_hanzi ?? raw.example ?? '').trim();
  const examplePinyin = String(raw.examplePinyin ?? raw.example_pinyin ?? '').trim();
  const exampleMeaning = String(raw.exampleMeaning ?? raw.example_meaning ?? '').trim();

  return {
    id,
    hanzi,
    pinyin,
    meaning,
    hskLevel,
    topic,
    ...(exampleHanzi ? { exampleHanzi } : {}),
    ...(examplePinyin ? { examplePinyin } : {}),
    ...(exampleMeaning ? { exampleMeaning } : {}),
  };
}

export function isUsingCustomVocab(): boolean {
  return usingCustomVocab;
}

export function loadCustomVocab(): VocabWord[] | null {
  try {
    const raw = localStorage.getItem(CUSTOM_VOCAB_STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (!Array.isArray(parsed) || parsed.length === 0) return null;
    const normalized = parsed
      .map((item, idx) =>
        item && typeof item === 'object' ? normalizeWord(item as Record<string, unknown>, idx + 1) : null
      )
      .filter((w): w is VocabWord => w !== null);
    return normalized.length > 0 ? normalized : null;
  } catch {
    return null;
  }
}

export async function loadInitialVocab(): Promise<{ words: VocabWord[]; isCustom: boolean }> {
  const custom = loadCustomVocab();
  if (custom) {
    VOCAB_WORDS = custom;
    usingCustomVocab = true;
    return { words: custom, isCustom: true };
  }

  try {
    const res = await fetch('/hsk_vocab.json', { cache: 'no-cache' });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    const words = parseVocabJsonObject(data);
    if (words.length > 0) {
      defaultVocabCache = words;
      VOCAB_WORDS = words;
      usingCustomVocab = false;
      return { words, isCustom: false };
    }
  } catch {
    // Keep starter fallback when offline/unavailable
  }

  return { words: VOCAB_WORDS, isCustom: false };
}

export function parseVocabJsonObject(data: unknown): VocabWord[] {
  const arr = Array.isArray(data)
    ? data
    : data && typeof data === 'object' && Array.isArray((data as { words?: unknown }).words)
    ? (data as { words: unknown[] }).words
    : null;
  if (!arr) {
    throw new Error('File JSON phải là mảng từ vựng (hoặc object có trường "words").');
  }

  const seenIds = new Set<number>();
  let nextFallbackId = 1;
  const result: VocabWord[] = [];
  for (const item of arr) {
    if (!item || typeof item !== 'object') continue;
    while (seenIds.has(nextFallbackId)) nextFallbackId++;
    const word = normalizeWord(item as Record<string, unknown>, nextFallbackId);
    if (!word) continue;
    let finalId = word.id;
    if (seenIds.has(finalId)) {
      finalId = nextFallbackId;
      while (seenIds.has(finalId)) finalId++;
    }
    seenIds.add(finalId);
    result.push({ ...word, id: finalId });
  }
  return result;
}

export function parseVocabJson(text: string): VocabWord[] {
  const clean = text.replace(/^\uFEFF/, '').trim();
  if (!clean) throw new Error('File JSON trống.');
  const parsed = JSON.parse(clean);
  const words = parseVocabJsonObject(parsed);
  if (words.length === 0) {
    throw new Error('Không tìm thấy từ vựng hợp lệ trong file JSON.');
  }
  return words;
}

function parseCsvRows(text: string): string[][] {
  const rows: string[][] = [];
  let row: string[] = [];
  let field = '';
  let inQuotes = false;

  for (let i = 0; i < text.length; i++) {
    const ch = text[i];
    const next = text[i + 1];

    if (inQuotes) {
      if (ch === '"' && next === '"') {
        field += '"';
        i++;
      } else if (ch === '"') {
        inQuotes = false;
      } else {
        field += ch;
      }
    } else if (ch === '"') {
      inQuotes = true;
    } else if (ch === ',') {
      row.push(field.trim());
      field = '';
    } else if (ch === '\r' && next === '\n') {
      row.push(field.trim());
      if (row.some((c) => c.length > 0)) rows.push(row);
      row = [];
      field = '';
      i++;
    } else if (ch === '\n' || ch === '\r') {
      row.push(field.trim());
      if (row.some((c) => c.length > 0)) rows.push(row);
      row = [];
      field = '';
    } else {
      field += ch;
    }
  }

  row.push(field.trim());
  if (row.some((c) => c.length > 0)) rows.push(row);
  return rows;
}

export function parseVocabCsv(text: string): VocabWord[] {
  const clean = text.replace(/^\uFEFF/, '').trim();
  if (!clean) throw new Error('File CSV trống.');
  const rows = parseCsvRows(clean);
  if (rows.length < 2) {
    throw new Error('File CSV cần có dòng tiêu đề và ít nhất 1 dòng từ vựng.');
  }

  const headers = rows[0].map((h) => h.trim().toLowerCase());
  const findCol = (candidates: string[]) => headers.findIndex((h) => candidates.includes(h));

  const idCol = findCol(['id']);
  const hanziCol = findCol(['hanzi', 'word', 'chinese', 'chữ hán', 'chu_han']);
  const pinyinCol = findCol(['pinyin', 'phiên âm', 'phien_am']);
  const meaningCol = findCol(['meaning', 'nghĩa', 'nghia', 'vi', 'definition']);
  const hskCol = findCol(['hsklevel', 'hsk_level', 'hsk', 'level', 'cap_do']);
  const topicCol = findCol(['topic', 'chủ đề', 'chu_de']);
  const exHanziCol = findCol(['examplehanzi', 'example_hanzi', 'example']);
  const exPinyinCol = findCol(['examplepinyin', 'example_pinyin']);
  const exMeaningCol = findCol(['examplemeaning', 'example_meaning']);

  if (hanziCol === -1 || meaningCol === -1) {
    throw new Error('File CSV phải có ít nhất 2 cột "hanzi" và "meaning".');
  }

  const seenIds = new Set<number>();
  let nextFallbackId = 1;
  const words: VocabWord[] = [];

  for (let i = 1; i < rows.length; i++) {
    const r = rows[i];
    const hanzi = (r[hanziCol] ?? '').trim();
    const meaning = (r[meaningCol] ?? '').trim();
    if (!hanzi || !meaning) continue;

    while (seenIds.has(nextFallbackId)) nextFallbackId++;
    const rawId = idCol >= 0 ? parseInt(r[idCol] ?? '', 10) : NaN;
    let id = Number.isFinite(rawId) && rawId > 0 ? Math.floor(rawId) : nextFallbackId;
    if (seenIds.has(id)) {
      id = nextFallbackId;
      while (seenIds.has(id)) id++;
    }
    seenIds.add(id);

    const hskLevel = hskCol >= 0 ? clampHskLevel(r[hskCol]) : 1;
    const pinyin = pinyinCol >= 0 ? (r[pinyinCol] ?? '').trim() : '';
    const topic = (topicCol >= 0 ? (r[topicCol] ?? '').trim() : '') || `HSK ${hskLevel}`;
    const exampleHanzi = exHanziCol >= 0 ? (r[exHanziCol] ?? '').trim() : '';
    const examplePinyin = exPinyinCol >= 0 ? (r[exPinyinCol] ?? '').trim() : '';
    const exampleMeaning = exMeaningCol >= 0 ? (r[exMeaningCol] ?? '').trim() : '';

    words.push({
      id,
      hanzi,
      pinyin,
      meaning,
      hskLevel,
      topic,
      ...(exampleHanzi ? { exampleHanzi } : {}),
      ...(examplePinyin ? { examplePinyin } : {}),
      ...(exampleMeaning ? { exampleMeaning } : {}),
    });
  }

  if (words.length === 0) {
    throw new Error('Không tìm thấy từ vựng hợp lệ trong file CSV.');
  }
  return words;
}

export function importVocabFileContent(fileName: string, content: string): VocabWord[] {
  const lower = fileName.toLowerCase();
  const trimmed = content.replace(/^\uFEFF/, '').trim();
  const words =
    lower.endsWith('.json') || (!lower.endsWith('.csv') && (trimmed.startsWith('[') || trimmed.startsWith('{')))
      ? parseVocabJson(content)
      : parseVocabCsv(content);

  VOCAB_WORDS = words;
  usingCustomVocab = true;
  try {
    localStorage.setItem(CUSTOM_VOCAB_STORAGE_KEY, JSON.stringify(words));
  } catch {
    // Even if storage quota is exceeded for huge files, keep in active memory
  }
  return words;
}

export async function resetToDefaultVocab(): Promise<VocabWord[]> {
  try {
    localStorage.removeItem(CUSTOM_VOCAB_STORAGE_KEY);
  } catch {
    // Ignore
  }
  usingCustomVocab = false;

  if (defaultVocabCache && defaultVocabCache.length > 0) {
    VOCAB_WORDS = defaultVocabCache;
    return defaultVocabCache;
  }

  try {
    const res = await fetch('/hsk_vocab.json', { cache: 'no-cache' });
    if (res.ok) {
      const data = await res.json();
      const words = parseVocabJsonObject(data);
      if (words.length > 0) {
        defaultVocabCache = words;
        VOCAB_WORDS = words;
        return words;
      }
    }
  } catch {
    // Ignore
  }

  VOCAB_WORDS = FALLBACK_STARTER_WORDS;
  return VOCAB_WORDS;
}

export function getWordsByLevel(hskLevel: number, source: VocabWord[] = VOCAB_WORDS): VocabWord[] {
  return hskLevel === 0 ? source : source.filter((w) => w.hskLevel === hskLevel);
}
