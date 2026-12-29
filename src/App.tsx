import React, { useEffect, useRef, useState } from 'react';
import { BookOpen, Code2, Flame, Home, Play, Settings, ShoppingBag, Sparkles } from 'lucide-react';
import {
  AppScreen,
  computeNextStreak,
  FoodItem,
  GameState,
  getEvolutionStage,
  getPetMood,
  getTotalFoodCount,
  getXpProgress,
  PetType,
  QuizQuestion,
  QuizResult,
} from './types';
import {
  importVocabFileContent,
  isUsingCustomVocab,
  loadInitialVocab,
  resetToDefaultVocab,
  VOCAB_WORDS,
} from './data/vocabData';
import { VocabWord } from './types';
import { generateQuiz } from './utils/quiz';
import { clearGameState, DEFAULT_GAME_STATE, loadGameState, saveGameState } from './utils/storage';
import { BossRoom, FeedingPhase } from './components/BossRoomSvg';
import { FoodBagModal } from './components/FoodBagModal';
import { WardrobeModal } from './components/WardrobeModal';
import { OnboardingView } from './components/OnboardingView';
import { QuizView } from './components/QuizView';
import { ShopView } from './components/ShopView';
import { VocabBookView } from './components/VocabBookView';
import { SettingsModal } from './components/SettingsModal';
import { AndroidSourceViewer } from './components/AndroidSourceViewer';

export default function App() {
  const [state, setState] = useState<GameState>(() => loadGameState());
  const [screen, setScreen] = useState<AppScreen>(() =>
    state.onboarded ? 'home' : 'onboarding'
  );
  const [quizQuestions, setQuizQuestions] = useState<QuizQuestion[]>([]);
  const [showSettings, setShowSettings] = useState(false);
  const [showFoodBag, setShowFoodBag] = useState(false);
  const [showWardrobe, setShowWardrobe] = useState(false);
  const [toast, setToast] = useState<string | null>(null);
  const [excitedTrigger, setExcitedTrigger] = useState(0);
  const [feedingPhase, setFeedingPhase] = useState<FeedingPhase>('idle');
  const [feedingItem, setFeedingItem] = useState<FoodItem | null>(null);
  const [vocabWords, setVocabWords] = useState<VocabWord[]>(() => VOCAB_WORDS);
  const [isCustomVocab, setIsCustomVocab] = useState<boolean>(() => isUsingCustomVocab());
  const feedTimers = useRef<number[]>([]);

  useEffect(() => {
    let active = true;
    loadInitialVocab().then(({ words, isCustom }) => {
      if (!active) return;
      setVocabWords(words);
      setIsCustomVocab(isCustom);
    });
    return () => {
      active = false;
      feedTimers.current.forEach((id) => window.clearTimeout(id));
    };
  }, []);

  // Periodic background hunger decay check based on elapsed time
  useEffect(() => {
    const interval = window.setInterval(() => {
      setState((prev) => {
        if (!prev.onboarded) return prev;
        const elapsedHours = Math.max(0, (Date.now() - prev.lastActiveTimestamp) / (1000 * 60 * 60));
        if (elapsedHours < 1) return prev;
        const decay = Math.floor(elapsedHours * 3.5);
        const nextFullness = Math.max(0, Math.min(100, prev.fullness - decay));
        const nextSulking = prev.isSulking || elapsedHours >= 12;
        if (nextFullness === prev.fullness && nextSulking === prev.isSulking) return prev;
        const updated = {
          ...prev,
          fullness: nextFullness,
          isSulking: nextSulking,
          lastActiveTimestamp: Date.now(),
        };
        saveGameState(updated);
        return updated;
      });
    }, 60000);
    return () => window.clearInterval(interval);
  }, []);

  useEffect(() => {
    if (!toast) return;
    const t = setTimeout(() => setToast(null), 2600);
    return () => clearTimeout(t);
  }, [toast]);

  const notify = (message: string) => setToast(message);

  const updateState = (next: GameState) => {
    setState(next);
    saveGameState(next);
  };

  const triggerExcited = () => setExcitedTrigger((c) => c + 1);

  const ensureOnboardedForTab = (target: AppScreen) => {
    if (!state.onboarded && (target === 'shop' || target === 'vocab' || target === 'home')) {
      updateState({
        ...DEFAULT_GAME_STATE,
        ...state,
        onboarded: true,
        fullness: state.fullness || 35,
        lastActiveTimestamp: Date.now(),
      });
    }
    setScreen(target);
  };

  const startQuiz = () => {
    if (!state.onboarded) {
      updateState({
        ...DEFAULT_GAME_STATE,
        ...state,
        onboarded: true,
        lastActiveTimestamp: Date.now(),
      });
    }
    setQuizQuestions(generateQuiz(state.selectedHskFilter, 10));
    setScreen('quiz');
  };

  const handleOnboardingComplete = (petType: PetType, name: string, hskLevel: number) => {
    updateState({
      ...DEFAULT_GAME_STATE,
      onboarded: true,
      petType,
      petName: name,
      selectedHskFilter: hskLevel,
      coins: 0,
      fullness: 35,
      isSulking: false,
      isSleeping: false,
      foodInventory: {},
      lastActiveTimestamp: Date.now(),
      lastReactionMessage: 'Bụng ta đói rồi (35%)! Học 10 câu kiếm xu mua đồ ăn cất túi nhé!',
    });
    setScreen('home');
  };

  const handleQuizFinish = (result: QuizResult) => {
    const oldStage = getEvolutionStage(state.masteredWordIds.length);
    const mergedMastered = Array.from(new Set([...state.masteredWordIds, ...result.masteredWordIds]));
    const newStage = getEvolutionStage(mergedMastered.length);
    const evolvedTo = newStage.level > oldStage.level ? newStage.level : null;
    const xpGain = result.correctCount * 10 + (result.bonusCoins > 0 ? 25 : 0);
    const { streak, today } = computeNextStreak(state.studyStreak, state.lastStudyDate);
    const title = state.petType === 'cat' ? newStage.catTitle : newStage.dogTitle;

    const reaction = evolvedTo
      ? `Oa! Ta vừa tiến hóa lên Cấp ${evolvedTo} (${title}) rồi nè!`
      : result.bonusCoins > 0
      ? 'Đỉnh quá! Đúng 10/10 câu luôn, ghé Cửa hàng mua đồ ăn cho ta đi!'
      : `Xong nhiệm vụ! Nhận +${result.coinsEarned} xu và +${xpGain} XP nè!`;

    updateState({
      ...state,
      coins: state.coins + result.coinsEarned,
      xp: state.xp + xpGain,
      studyStreak: streak,
      lastStudyDate: today,
      masteredWordIds: mergedMastered,
      isSulking: false,
      isSleeping: false,
      lastActiveTimestamp: Date.now(),
      justEvolvedTo: evolvedTo,
      lastReactionMessage: reaction,
    });
    triggerExcited();
    setScreen('home');
  };

  // BUY FOOD -> ONLY stores in Túi đồ (does NOT auto-eat or increase fullness!)
  const handleBuyFood = (food: FoodItem) => {
    if (state.coins < food.price) {
      const missing = food.price - state.coins;
      notify(`Chưa đủ xu! Cần thêm ${missing} xu để mua ${food.name}.`);
      return;
    }
    const nextQty = (state.foodInventory[food.id] ?? 0) + 1;
    updateState({
      ...state,
      coins: state.coins - food.price,
      foodInventory: {
        ...state.foodInventory,
        [food.id]: nextQty,
      },
      lastReactionMessage: `Yay! Đã có thêm ${food.name} trong Túi đồ! Về phòng cho ta ăn nha!`,
    });
    triggerExcited();
    notify(`Đã mua ${food.name} cất vào Túi đồ (đang có x${nextQty})!`);
  };

  // FEED FROM BAG -> Refuse at 100%, otherwise Drop -> Chew -> Increase fullness & decrement quantity!
  const handleFeedFromBag = (food: FoodItem) => {
    const qty = state.foodInventory[food.id] ?? 0;
    if (qty <= 0) {
      notify(`Túi đồ đã hết ${food.name}! Hãy mua thêm ở Cửa hàng.`);
      return;
    }
    if (feedingPhase !== 'idle') {
      return;
    }

    // Refuse when already 100% full (do NOT lose food!)
    if (state.fullness >= 100) {
      setShowFoodBag(false);
      setFeedingPhase('refusing');
      updateState({
        ...state,
        isSleeping: false,
        lastReactionMessage: 'No căng 100% rồi, ta không ăn nổi nữa đâu! Cất lại túi nha!',
      });
      notify(`${state.petName} đã no 100%, không mất ${food.name}!`);
      const t = window.setTimeout(() => setFeedingPhase('idle'), 650);
      feedTimers.current.push(t);
      return;
    }

    // Start Drop -> Chew -> Apply effect sequence
    setShowFoodBag(false);
    setFeedingItem(food);
    setFeedingPhase('dropping');
    setState((prev) => ({
      ...prev,
      isSleeping: false,
      lastReactionMessage: `Oa! ${food.name} rơi vào bát rồi!`,
    }));

    const t1 = window.setTimeout(() => {
      setFeedingPhase('chewing');
      setState((prev) => ({
        ...prev,
        lastReactionMessage: `Măm măm măm... ${food.name} ngon tuyệt!`,
      }));
    }, 620);

    const t2 = window.setTimeout(() => {
      setFeedingPhase('idle');
      setFeedingItem(null);
      setState((prev) => {
        const currentQty = prev.foodInventory[food.id] ?? 0;
        if (currentQty <= 0) return prev;
        const nextFullness = Math.min(100, prev.fullness + food.fullnessGain);
        const clearSulk = Boolean(food.clearsSulk) || nextFullness >= 60;
        const nextInventory = { ...prev.foodInventory, [food.id]: currentQty - 1 };
        if (nextInventory[food.id] <= 0) delete nextInventory[food.id];

        const xpBonus = food.moodBoost ? 15 : 5;
        const updated: GameState = {
          ...prev,
          foodInventory: nextInventory,
          fullness: nextFullness,
          xp: prev.xp + xpBonus,
          isSulking: clearSulk ? false : prev.isSulking,
          isSleeping: false,
          lastActiveTimestamp: Date.now(),
          lastReactionMessage: food.moodBoost
            ? `Oa! ${food.name} ngon ngất ngây! Tâm trạng ta phấn chấn hẳn lên! 💖✨`
            : food.clearsSulk
            ? `Ngon quá đi! Ăn ${food.name} là hết dỗi ngay! 💖`
            : `Ăn xong rồi! Độ no tăng lên ${nextFullness}% nè!`,
        };
        saveGameState(updated);
        return updated;
      });
      triggerExcited();
      notify(
        `${state.petName} đã ăn ${food.name} (+${food.fullnessGain}% no, +${food.moodBoost ? 15 : 5} XP)!`
      );
    }, 1580);

    feedTimers.current.push(t1, t2);
  };

  const handleBuyOrToggleAccessory = (id: string, price: number, name: string) => {
    if (state.ownedAccessories.includes(id)) {
      const isRemoving = state.equippedAccessories.includes(id);
      const nextEquipped = isRemoving
        ? state.equippedAccessories.filter((x) => x !== id)
        : [...state.equippedAccessories, id];
      updateState({ ...state, equippedAccessories: nextEquipped });
      if (!isRemoving) triggerExcited();
      notify(isRemoving ? `Đã tháo ${name}.` : `Đã mặc ${name} cho ${state.petName}!`);
      return;
    }
    if (state.coins < price) {
      const missing = price - state.coins;
      notify(`Chưa đủ xu! Cần thêm ${missing} xu để mua ${name}.`);
      return;
    }
    updateState({
      ...state,
      coins: state.coins - price,
      ownedAccessories: [...state.ownedAccessories, id],
      equippedAccessories: [...state.equippedAccessories, id],
      lastReactionMessage: `Ồ! ${name} đẹp quá, ta thích mê luôn!`,
    });
    triggerExcited();
    notify(`Đã mua và mặc ${name} cho ${state.petName}!`);
  };

  const handleBuyOrToggleDecor = (id: string, price: number, name: string) => {
    if (state.ownedDecor.includes(id)) {
      const isRemoving = state.activeDecor.includes(id);
      const nextActive = isRemoving
        ? state.activeDecor.filter((x) => x !== id)
        : [...state.activeDecor, id];
      updateState({ ...state, activeDecor: nextActive });
      if (!isRemoving) triggerExcited();
      notify(isRemoving ? `Đã cất ${name}.` : `Đã đặt ${name} vào phòng!`);
      return;
    }
    if (state.coins < price) {
      const missing = price - state.coins;
      notify(`Chưa đủ xu! Cần thêm ${missing} xu để mua ${name}.`);
      return;
    }
    updateState({
      ...state,
      coins: state.coins - price,
      ownedDecor: [...state.ownedDecor, id],
      activeDecor: [...state.activeDecor, id],
      lastReactionMessage: `Phòng có ${name} xinh hẳn lên luôn nè!`,
    });
    triggerExcited();
    notify(`Đã mua và đặt ${name} vào phòng Boss!`);
  };

  const handleToggleSleep = () => {
    const nextSleep = !state.isSleeping;
    updateState({
      ...state,
      isSleeping: nextSleep,
      lastReactionMessage: nextSleep
        ? 'Zzz... Ta chợp mắt chút xíu nha!'
        : 'Chào buổi sáng chủ nhân! Học bài thôi nào!',
    });
  };

  const handlePetTap = () => {
    const messages = state.isSleeping
      ? ['Oáp... chủ nhân đánh thức ta rồi nè! 💖']
      : state.isSulking
      ? ['Hứ... vuốt ve thế này thì ta bớt dỗi một chút thôi đó...']
      : [
          'Hihi nhột quá à! Yêu chủ nhân nhiều! 💖',
          'Được vuốt ve thích quá đi, mình học thêm 10 câu nha!',
          'Meow / Gâu! Hôm nay chủ nhân giỏi lắm!',
        ];
    const picked = messages[Math.floor(Math.random() * messages.length)];
    updateState({
      ...state,
      isSleeping: false,
      lastReactionMessage: picked,
    });
    triggerExcited();
  };

  const handleSaveSettings = (newName: string, newType: PetType) => {
    updateState({ ...state, petName: newName, petType: newType });
    notify('Đã lưu thông tin Boss!');
  };

  const handleSimulateOneDay = () => {
    updateState({
      ...state,
      fullness: 20,
      isSulking: true,
      isSleeping: false,
      lastActiveTimestamp: Date.now() - 24 * 60 * 60 * 1000,
      lastReactionMessage: 'Hứ! Qua cả ngày rồi không cho ăn, ta dỗi quay lưng đây!',
    });
    notify('Đã giả lập qua 1 ngày: Độ no 20%, Boss đang dỗi quay lưng!');
  };

  const handleImportVocabFile = (file: File) => {
    const reader = new FileReader();
    reader.onload = () => {
      try {
        const text = String(reader.result ?? '');
        const words = importVocabFileContent(file.name, text);
        setVocabWords(words);
        setIsCustomVocab(true);
        notify(`Đã nạp thành công ${words.length} từ vựng từ "${file.name}"!`);
      } catch (err) {
        const msg = err instanceof Error ? err.message : 'Định dạng file không hợp lệ.';
        notify(`Lỗi nhập file: ${msg}`);
      }
    };
    reader.onerror = () => notify('Không đọc được file đã chọn.');
    reader.readAsText(file, 'utf-8');
  };

  const handleResetVocab = () => {
    resetToDefaultVocab().then((words) => {
      setVocabWords(words);
      setIsCustomVocab(false);
      notify(`Đã khôi phục bộ từ vựng mặc định (${words.length} từ)!`);
    });
  };

  const handleTestAddCoins = () => {
    const nextCoins = state.coins + 100;
    updateState({
      ...state,
      coins: nextCoins,
      lastReactionMessage: 'Woa! +100 xu thử nghiệm, mua đồ ăn ngon thôi nào!',
    });
    triggerExcited();
    notify(`Đã cộng +100 xu (hiện có ${nextCoins} xu)!`);
  };

  const handleTestReduceFullness = () => {
    const nextFullness = Math.max(0, state.fullness - 25);
    const nextSulking = nextFullness === 0 ? true : state.isSulking;
    updateState({
      ...state,
      fullness: nextFullness,
      isSulking: nextSulking,
      isSleeping: false,
      lastReactionMessage:
        nextFullness < 30
          ? `Bụng đói rồi (${nextFullness}%)... cho ta ăn đi chủ nhân!`
          : `Độ no giảm xuống còn ${nextFullness}% rồi nè!`,
    });
    notify(`Đã giảm độ no xuống ${nextFullness}%!`);
  };

  const handleResetGame = () => {
    clearGameState();
    setState({ ...DEFAULT_GAME_STATE, lastActiveTimestamp: Date.now() });
    setShowSettings(false);
    setShowFoodBag(false);
    setShowWardrobe(false);
    setScreen('onboarding');
    notify('Đã đặt lại toàn bộ dữ liệu.');
  };

  const masteredCount = state.masteredWordIds.length;
  const totalWords = vocabWords.length;
  const totalFoodCount = getTotalFoodCount(state.foodInventory);
  const ownedGearCount = state.ownedAccessories.length + state.ownedDecor.length;
  const stage = getEvolutionStage(masteredCount);
  const stageTitle = state.petType === 'cat' ? stage.catTitle : stage.dogTitle;
  const mood = getPetMood(state.fullness, state.isSulking, state.isSleeping);
  const xpInfo = getXpProgress(state.xp);

  const fullnessBarColor =
    state.fullness < 30 ? '#ee5253' : state.fullness < 60 ? '#ffb703' : '#2ec49a';

  const speechText =
    state.lastReactionMessage ??
    (state.justEvolvedTo
      ? `Oa! Ta vừa tiến hóa lên Cấp ${state.justEvolvedTo} (${stageTitle}) rồi nè!`
      : mood.id === 'sleepy'
      ? 'Zzz... Ngủ ngon mơ về chữ Hán!'
      : mood.id === 'sad'
      ? 'Hứ! Dỗi rồi, không thèm nhìn đâu!'
      : mood.id === 'hungry'
      ? 'Bụng đói meo rồi... bấm nút Cho ăn đi chủ nhân!'
      : 'Vui quá! Chạm vào ta hoặc bấm Học ngay để chơi nhé!');

  return (
    <div className="min-h-screen bg-[#fff6e8] text-[#3a2618] flex flex-col">
      {/* Compact Game Top HUD: Coins, Streak, Fullness, XP */}
      <header className="sticky top-0 z-30 bg-[#fff9ef]/95 backdrop-blur-sm border-b-2 border-[#f2d2ab]">
        <div className="max-w-6xl mx-auto px-3 sm:px-6 py-2 flex items-center justify-between gap-3">
          <div className="flex items-center gap-5 min-w-0">
            <button
              type="button"
              onClick={() => ensureOnboardedForTab('home')}
              className="text-lg sm:text-xl font-bold tracking-tight text-[#3a2618] font-display whitespace-nowrap shrink-0"
            >
              Boss Đòi Học
            </button>

            <nav className="hidden md:flex items-center gap-4 text-sm font-semibold text-[#7c614c]">
              <button
                type="button"
                onClick={() => ensureOnboardedForTab('home')}
                className={`whitespace-nowrap shrink-0 py-1 ${
                  screen === 'home' ? 'text-[#d65a1f] border-b-2 border-[#ff8647]' : 'hover:text-[#3a2618]'
                }`}
              >
                Phòng Boss
              </button>
              <button
                type="button"
                onClick={() => ensureOnboardedForTab('shop')}
                className={`whitespace-nowrap shrink-0 py-1 ${
                  screen === 'shop' ? 'text-[#d65a1f] border-b-2 border-[#ff8647]' : 'hover:text-[#3a2618]'
                }`}
              >
                Cửa hàng
              </button>
              <button
                type="button"
                onClick={() => ensureOnboardedForTab('vocab')}
                className={`whitespace-nowrap shrink-0 py-1 ${
                  screen === 'vocab' ? 'text-[#d65a1f] border-b-2 border-[#ff8647]' : 'hover:text-[#3a2618]'
                }`}
              >
                Sổ từ vựng
              </button>
              <button
                type="button"
                onClick={() => setScreen('source')}
                className={`whitespace-nowrap shrink-0 py-1 ${
                  screen === 'source' ? 'text-[#d65a1f] border-b-2 border-[#ff8647]' : 'hover:text-[#3a2618]'
                }`}
              >
                Mã nguồn Android
              </button>
            </nav>
          </div>

          <div className="flex items-center gap-1.5 sm:gap-2 shrink-0 tabular-nums">
            <div className="bg-[#fff0a8] border-2 border-[#f2c138] rounded-xl px-2.5 py-1 text-xs sm:text-sm font-bold text-[#7a4b00] flex items-center gap-1 whitespace-nowrap">
              <span>🪙</span>
              <span>{state.coins}</span>
            </div>
            <div
              title="Chuỗi ngày học liên tiếp"
              className="bg-[#ffe6d6] border-2 border-[#ff9d6b] rounded-xl px-2.5 py-1 text-xs sm:text-sm font-bold text-[#9c3e12] flex items-center gap-1 whitespace-nowrap"
            >
              <Flame className="w-3.5 h-3.5 fill-[#ff6b35] text-[#ff6b35]" />
              <span>{state.studyStreak} ngày</span>
            </div>
            <button
              type="button"
              onClick={() => setShowSettings(true)}
              aria-label="Cài đặt"
              className="btn-game w-9 h-9 rounded-xl bg-white border-2 border-[#f2d2ab] border-b-[3px] flex items-center justify-center text-[#5a3b26] hover:bg-[#fff3e2] shrink-0"
            >
              <Settings className="w-4 h-4" />
            </button>
          </div>
        </div>

        <div className="max-w-6xl mx-auto px-3 sm:px-6 pb-2 grid grid-cols-2 gap-3 tabular-nums">
          <div className="flex items-center gap-2">
            <span className="text-[11px] font-bold text-[#5a3b26] whitespace-nowrap">
              No {state.fullness}%
            </span>
            <div className="flex-1 h-2.5 bg-[#f2e2ce] rounded-full overflow-hidden border border-[#e3c9a8]">
              <div
                className="h-full rounded-full transition-all duration-300"
                style={{ width: `${state.fullness}%`, backgroundColor: fullnessBarColor }}
              />
            </div>
          </div>
          <div className="flex items-center gap-2">
            <span className="text-[11px] font-bold text-[#1b7a5e] whitespace-nowrap flex items-center gap-1">
              <Sparkles className="w-3 h-3 text-[#2ec49a]" />
              XP {xpInfo.current}/{xpInfo.max}
            </span>
            <div className="flex-1 h-2.5 bg-[#dff5ed] rounded-full overflow-hidden border border-[#a9e4d0]">
              <div
                className="h-full rounded-full bg-[#2ec49a] transition-all duration-300"
                style={{ width: `${xpInfo.percent}%` }}
              />
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1">
        {screen === 'onboarding' && (
          <OnboardingView onComplete={handleOnboardingComplete} />
        )}

        {screen === 'home' && (
          <div className="max-w-6xl mx-auto px-3 sm:px-6 py-3 sm:py-6 pb-24 md:pb-8">
            <div className="grid lg:grid-cols-12 gap-4 sm:gap-6 items-stretch">
              {/* Left: Cozy Boss Room with real attached image & "Cho ăn" bag button */}
              <div className="lg:col-span-7 flex flex-col">
                <BossRoom
                  petType={state.petType}
                  mood={mood.id}
                  evolutionLevel={stage.level}
                  fullness={state.fullness}
                  foodCount={totalFoodCount}
                  ownedGearCount={ownedGearCount}
                  equippedAccessories={state.equippedAccessories}
                  activeDecor={state.activeDecor}
                  speechText={speechText}
                  isSleeping={state.isSleeping}
                  excitedTrigger={excitedTrigger}
                  feedingPhase={feedingPhase}
                  feedingItem={feedingItem}
                  onOpenFoodBag={() => setShowFoodBag(true)}
                  onOpenWardrobe={() => setShowWardrobe(true)}
                  onToggleSleep={handleToggleSleep}
                  onPetTap={handlePetTap}
                  compact
                />
                <div className="mt-2.5 px-1 flex items-center justify-between text-xs sm:text-sm tabular-nums">
                  <span className="font-bold text-[#3a2618]">
                    {state.petName} · Cấp {stage.level} ({stageTitle})
                  </span>
                  <span className="font-semibold text-[#7c614c]">
                    {mood.label} · {masteredCount}/{totalWords} từ
                  </span>
                </div>
              </div>

              {/* Right: Study Selector + Prominent "Học ngay" CTA */}
              <div className="lg:col-span-5 bg-white border-[3px] border-[#f2d2ab] border-b-[6px] rounded-[26px] p-4 sm:p-6 flex flex-col justify-between gap-4">
                <div>
                  <div className="flex items-center justify-between">
                    <h2 className="text-base sm:text-lg font-bold text-[#3a2618]">Chọn cấp độ HSK</h2>
                    <span className="text-xs font-bold text-[#1b7a5e]">
                      {stage.level === 1
                        ? `${masteredCount}/20 từ lên Cấp 2`
                        : stage.level === 2
                        ? `${masteredCount}/50 từ Hoàng Gia`
                        : 'Hoàng Gia tối đa'}
                    </span>
                  </div>

                  <div className="mt-2.5 flex gap-1.5 overflow-x-auto pb-1 sm:flex-wrap">
                    {[1, 2, 3, 4, 5, 0].map((lvl) => {
                      const active = state.selectedHskFilter === lvl;
                      return (
                        <button
                          key={lvl}
                          type="button"
                          onClick={() =>
                            updateState({
                              ...state,
                              selectedHskFilter: lvl,
                              lastReactionMessage: null,
                            })
                          }
                          className={`btn-game min-h-[38px] px-3 sm:px-3.5 rounded-xl text-xs sm:text-sm font-bold whitespace-nowrap shrink-0 ${
                            active
                              ? 'bg-[#2ec49a] border-b-[3px] border-[#1d9473] text-white'
                              : 'bg-[#fff6e8] border-2 border-[#f2d2ab] border-b-[3px] text-[#5a4230] hover:bg-[#ffecd2]'
                          }`}
                        >
                          {lvl === 0 ? 'Trộn' : `HSK ${lvl}`}
                        </button>
                      );
                    })}
                  </div>
                </div>

                <div className="space-y-2.5">
                  <button
                    type="button"
                    onClick={startQuiz}
                    className="btn-game w-full min-h-[52px] px-6 rounded-2xl bg-[#ff8647] hover:bg-[#f57636] border-b-[5px] border-[#d65a1f] text-white text-base font-bold flex items-center justify-center gap-2"
                  >
                    <Play className="w-5 h-5 fill-current" />
                    <span>Học ngay (10 câu)</span>
                  </button>

                  <div className="hidden sm:grid grid-cols-2 gap-2.5">
                    <button
                      type="button"
                      onClick={() => ensureOnboardedForTab('shop')}
                      className="btn-game min-h-[46px] px-3 rounded-2xl bg-[#fff8d6] border-2 border-[#f2c138] border-b-[4px] text-sm font-bold text-[#7a4b00] flex items-center justify-center gap-2 whitespace-nowrap hover:bg-[#fff0a8]"
                    >
                      <ShoppingBag className="w-4 h-4" />
                      <span>Cửa hàng</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => ensureOnboardedForTab('vocab')}
                      className="btn-game min-h-[46px] px-3 rounded-2xl bg-[#e3f9f2] border-2 border-[#5cd4b2] border-b-[4px] text-sm font-bold text-[#197258] flex items-center justify-center gap-2 whitespace-nowrap hover:bg-[#cdf4e7]"
                    >
                      <BookOpen className="w-4 h-4" />
                      <span>Sổ từ vựng</span>
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        )}

        {screen === 'quiz' && (
          <QuizView
            questions={quizQuestions}
            hskFilter={state.selectedHskFilter}
            petType={state.petType}
            petName={state.petName}
            previousMasteredCount={state.masteredWordIds.length}
            onFinish={handleQuizFinish}
            onCancel={() => setScreen('home')}
            onNotify={notify}
          />
        )}

        {screen === 'shop' && (
          <ShopView
            state={state}
            onBuyFood={handleBuyFood}
            onBuyOrToggleAccessory={handleBuyOrToggleAccessory}
            onBuyOrToggleDecor={handleBuyOrToggleDecor}
            onBack={() => ensureOnboardedForTab('home')}
          />
        )}

        {screen === 'vocab' && (
          <VocabBookView
            allWords={vocabWords}
            isCustomVocab={isCustomVocab}
            masteredWordIds={state.masteredWordIds}
            onImportFile={handleImportVocabFile}
            onResetVocab={handleResetVocab}
            onBack={() => ensureOnboardedForTab('home')}
            onNotify={notify}
          />
        )}

        {screen === 'source' && (
          <AndroidSourceViewer onBack={() => ensureOnboardedForTab('home')} />
        )}
      </main>

      {/* Mobile Bottom Navigation */}
      <nav className="md:hidden fixed bottom-0 left-0 right-0 z-30 bg-[#fff9ef]/95 backdrop-blur-sm border-t-2 border-[#f2d2ab] grid grid-cols-4 h-16 px-1">
        {[
          { id: 'home' as AppScreen, label: 'Phòng', icon: Home },
          { id: 'shop' as AppScreen, label: 'Cửa hàng', icon: ShoppingBag },
          { id: 'vocab' as AppScreen, label: 'Sổ từ', icon: BookOpen },
          { id: 'source' as AppScreen, label: 'Android', icon: Code2 },
        ].map((item) => {
          const active = screen === item.id || (item.id === 'home' && screen === 'onboarding');
          const Icon = item.icon;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => (item.id === 'source' ? setScreen('source') : ensureOnboardedForTab(item.id))}
              className={`flex flex-col items-center justify-center gap-0.5 text-[11px] font-bold transition-colors ${
                active ? 'text-[#d65a1f]' : 'text-[#8a6f59]'
              }`}
            >
              <Icon className={`w-5 h-5 ${active ? 'text-[#ff8647]' : 'text-[#8a6f59]'}`} />
              <span>{item.label}</span>
            </button>
          );
        })}
      </nav>

      <footer className="hidden md:block border-t border-[#f2d2ab] py-3.5 px-4 text-center text-xs text-[#7c614c] tabular-nums">
        Boss Đòi Học · Dự án Android Kotlin &amp; Jetpack Compose (com.bossdoihoc.app) · {totalWords} từ vựng HSK 1–5 offline
      </footer>

      {/* Túi đồ ăn Modal */}
      {showFoodBag && (
        <FoodBagModal
          petName={state.petName}
          fullness={state.fullness}
          foodInventory={state.foodInventory}
          onClose={() => setShowFoodBag(false)}
          onFeed={handleFeedFromBag}
          onGoShop={() => {
            setShowFoodBag(false);
            ensureOnboardedForTab('shop');
          }}
        />
      )}

      {/* Tủ đồ Modal */}
      {showWardrobe && (
        <WardrobeModal
          petName={state.petName}
          ownedAccessories={state.ownedAccessories}
          equippedAccessories={state.equippedAccessories}
          ownedDecor={state.ownedDecor}
          activeDecor={state.activeDecor}
          onToggleAccessory={(id, name) => handleBuyOrToggleAccessory(id, 0, name)}
          onToggleDecor={(id, name) => handleBuyOrToggleDecor(id, 0, name)}
          onGoShop={() => {
            setShowWardrobe(false);
            ensureOnboardedForTab('shop');
          }}
          onClose={() => setShowWardrobe(false)}
        />
      )}

      {/* Settings Modal */}
      {showSettings && (
        <SettingsModal
          currentName={state.petName}
          currentPetType={state.petType}
          isSleeping={state.isSleeping}
          fullness={state.fullness}
          vocabCount={totalWords}
          isCustomVocab={isCustomVocab}
          onClose={() => setShowSettings(false)}
          onSave={handleSaveSettings}
          onImportVocabFile={handleImportVocabFile}
          onResetVocab={handleResetVocab}
          onTestAddCoins={handleTestAddCoins}
          onTestReduceFullness={handleTestReduceFullness}
          onToggleSleep={handleToggleSleep}
          onSimulateOneDay={handleSimulateOneDay}
          onResetGame={handleResetGame}
        />
      )}

      {toast && (
        <div
          role="status"
          className="fixed bottom-20 md:bottom-6 left-1/2 -translate-x-1/2 z-50 bg-[#3a2618] text-white text-sm font-semibold px-5 py-3 rounded-2xl shadow-xl animate-pop-in max-w-[90vw] text-center"
        >
          {toast}
        </div>
      )}
    </div>
  );
}
