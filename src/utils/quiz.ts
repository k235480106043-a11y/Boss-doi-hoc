import { QuestionType, QuizQuestion, VocabWord } from '../types';
import { getWordsByLevel, VOCAB_WORDS } from '../data/vocabData';

function shuffle<T>(arr: T[]): T[] {
  const copy = [...arr];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

export function generateQuiz(hskFilter: number, totalQuestions = 10): QuizQuestion[] {
  const pool = shuffle(getWordsByLevel(hskFilter));
  if (pool.length === 0) return [];
  const count = Math.min(totalQuestions, pool.length);
  const chosen = pool.slice(0, count);
  const types: QuestionType[] = shuffle(
    Array.from({ length: count }, (_, idx) =>
      idx % 3 === 0 ? 'pick_meaning' : idx % 3 === 1 ? 'pick_hanzi' : 'odd_one_out'
    )
  );

  return chosen.map((word, idx) => {
    const type = types[idx];
    if (type === 'pick_meaning') return buildPickMeaning(idx, word, pool);
    if (type === 'pick_hanzi') return buildPickHanzi(idx, word, pool);
    return buildOddOneOut(idx, word, pool);
  });
}

function buildPickMeaning(index: number, target: VocabWord, pool: VocabWord[]): QuizQuestion {
  const distractors = shuffle(
    pool.filter((w) => w.id !== target.id && w.meaning !== target.meaning)
  ).slice(0, 3);
  if (distractors.length < 3) {
    const extras = shuffle(
      VOCAB_WORDS.filter(
        (w) =>
          w.id !== target.id &&
          w.meaning !== target.meaning &&
          !distractors.some((d) => d.id === w.id)
      )
    ).slice(0, 3 - distractors.length);
    distractors.push(...extras);
  }
  const optionsWords = shuffle([...distractors, target]);
  return {
    index,
    type: 'pick_meaning',
    prompt: target.hanzi,
    promptPinyin: target.pinyin,
    hskLevel: target.hskLevel,
    topic: target.topic,
    options: optionsWords.map((w) => w.meaning),
    correctIndex: optionsWords.findIndex((w) => w.id === target.id),
    targetWord: target,
    explanation: `${target.hanzi} (${target.pinyin}) nghĩa là "${target.meaning}" — ${target.topic}.`,
  };
}

function buildPickHanzi(index: number, target: VocabWord, pool: VocabWord[]): QuizQuestion {
  const distractors = shuffle(
    pool.filter((w) => w.id !== target.id && w.hanzi !== target.hanzi)
  ).slice(0, 3);
  if (distractors.length < 3) {
    const extras = shuffle(
      VOCAB_WORDS.filter(
        (w) =>
          w.id !== target.id &&
          w.hanzi !== target.hanzi &&
          !distractors.some((d) => d.id === w.id)
      )
    ).slice(0, 3 - distractors.length);
    distractors.push(...extras);
  }
  const optionsWords = shuffle([...distractors, target]);
  return {
    index,
    type: 'pick_hanzi',
    prompt: target.meaning,
    hskLevel: target.hskLevel,
    topic: target.topic,
    options: optionsWords.map((w) => w.hanzi),
    optionSubtitles: optionsWords.map((w) => w.pinyin),
    correctIndex: optionsWords.findIndex((w) => w.id === target.id),
    targetWord: target,
    explanation: `"${target.meaning}" viết là ${target.hanzi} (${target.pinyin}).`,
  };
}

function buildOddOneOut(index: number, oddTarget: VocabWord, pool: VocabWord[]): QuizQuestion {
  const distinctTopicsInPool = Array.from(new Set(pool.map((w) => w.topic))).filter(
    (topic) => topic !== oddTarget.topic && pool.filter((w) => w.topic === topic).length >= 3
  );
  const distinctTopicsAll = Array.from(new Set(VOCAB_WORDS.map((w) => w.topic))).filter(
    (topic) => topic !== oddTarget.topic && VOCAB_WORDS.filter((w) => w.topic === topic).length >= 3
  );

  const groupTopic =
    distinctTopicsInPool.length > 0
      ? distinctTopicsInPool[Math.floor(Math.random() * distinctTopicsInPool.length)]
      : distinctTopicsAll.length > 0
      ? distinctTopicsAll[Math.floor(Math.random() * distinctTopicsAll.length)]
      : null;

  if (groupTopic) {
    const sameTopicPool = pool.filter((w) => w.topic === groupTopic);
    const groupSource =
      sameTopicPool.length >= 3 ? sameTopicPool : VOCAB_WORDS.filter((w) => w.topic === groupTopic);
    const groupWords = shuffle(groupSource).slice(0, 3);
    const optionsWords = shuffle([...groupWords, oddTarget]);

    const isHskGroup = /^HSK\s*\d$/i.test(groupTopic);
    return {
      index,
      type: 'odd_one_out',
      prompt: isHskGroup
        ? 'Tìm từ khác cấp độ HSK với 3 từ còn lại'
        : 'Tìm từ khác chủ đề với 3 từ còn lại',
      hskLevel: oddTarget.hskLevel,
      topic: groupTopic,
      options: optionsWords.map((w) => w.hanzi),
      optionSubtitles: optionsWords.map((w) => `${w.pinyin} · ${w.meaning}`),
      correctIndex: optionsWords.findIndex((w) => w.id === oddTarget.id),
      targetWord: oddTarget,
      explanation: isHskGroup
        ? `3 từ kia thuộc nhóm ${groupTopic}. Riêng ${oddTarget.hanzi} (${oddTarget.meaning}) thuộc HSK ${oddTarget.hskLevel}.`
        : `3 từ kia thuộc chủ đề "${groupTopic}". Riêng ${oddTarget.hanzi} (${oddTarget.meaning}) thuộc chủ đề "${oddTarget.topic}".`,
    };
  }

  // Fallback when custom vocab only has a single topic & level
  return buildPickMeaning(index, oddTarget, pool);
}
