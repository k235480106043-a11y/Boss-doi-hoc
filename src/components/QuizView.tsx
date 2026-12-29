import React, { useState } from 'react';
import { Volume2, X } from 'lucide-react';
import { getEvolutionStage, PetType, QuizQuestion, QuizResult } from '../types';
import { speakChinese } from '../utils/tts';

interface QuizViewProps {
  questions: QuizQuestion[];
  hskFilter: number;
  petType: PetType;
  petName: string;
  previousMasteredCount: number;
  onFinish: (result: QuizResult) => void;
  onCancel: () => void;
  onNotify: (msg: string) => void;
}

export const QuizView: React.FC<QuizViewProps> = ({
  questions,
  hskFilter,
  petType,
  petName,
  previousMasteredCount,
  onFinish,
  onCancel,
  onNotify,
}) => {
  const [currentIndex, setCurrentIndex] = useState(0);
  const [selectedOption, setSelectedOption] = useState<number | null>(null);
  const [showPinyin, setShowPinyin] = useState(true);
  const [correctCount, setCorrectCount] = useState(0);
  const [newlyMastered, setNewlyMastered] = useState<number[]>([]);
  const [finished, setFinished] = useState(false);

  const handleSpeak = (text: string) => {
    const res = speakChinese(text);
    if (!res.ok && res.message) {
      onNotify(res.message);
    }
  };

  if (finished || questions.length === 0) {
    const total = questions.length;
    const bonus = correctCount === total && total > 0 ? 5 : 0;
    const totalCoins = correctCount + bonus;
    const uniqueNew = Array.from(new Set(newlyMastered));
    const oldStage = getEvolutionStage(previousMasteredCount);
    const newStage = getEvolutionStage(previousMasteredCount + uniqueNew.length);
    const evolved = newStage.level > oldStage.level;

    return (
      <div className="max-w-lg mx-auto px-4 py-8 sm:py-12">
        <div className="bg-white border border-[#eadcc9] rounded-3xl p-6 sm:p-8 text-center animate-pop-in">
          <div className="text-5xl mb-3">{bonus > 0 ? '🎉' : '✨'}</div>
          <h2 className="text-2xl sm:text-3xl font-bold text-[#2e2118]">
            {bonus > 0 ? 'Xuất sắc tuyệt đối!' : 'Hoàn thành nhiệm vụ!'}
          </h2>
          <p className="text-sm text-[#756050] mt-2 leading-relaxed">
            {petName} đã hết dỗi và vui mừng khôn xiết vì bạn vừa hoàn thành 10 câu hỏi!
          </p>

          <div className="mt-6 bg-[#fffaf3] border border-[#eadcc9] rounded-2xl p-5 space-y-3 text-sm tabular-nums">
            <div className="flex items-center justify-between">
              <span className="text-[#756050]">Số câu trả lời đúng</span>
              <span className="font-bold text-[#2e2118]">
                {correctCount} / {total} câu
              </span>
            </div>
            <div className="flex items-center justify-between">
              <span className="text-[#756050]">Xu từ câu đúng</span>
              <span className="font-bold text-[#2e2118]">+{correctCount} xu</span>
            </div>
            {bonus > 0 && (
              <div className="flex items-center justify-between">
                <span className="text-[#756050]">Thưởng hoàn hảo (10/10)</span>
                <span className="font-bold text-[#2d8a5e]">+{bonus} xu</span>
              </div>
            )}
            <div className="pt-2.5 border-t border-[#eadcc9] flex items-center justify-between text-base">
              <span className="font-semibold text-[#2e2118]">Tổng xu nhận được</span>
              <span className="font-bold text-[#d97724]">+{totalCoins} xu</span>
            </div>
            <div className="flex items-center justify-between">
              <span className="text-[#756050]">Chế độ học</span>
              <span className="font-semibold text-[#2e2118]">
                {hskFilter === 0 ? 'Trộn HSK 1–5' : `HSK ${hskFilter}`}
              </span>
            </div>
          </div>

          {evolved && (
            <div className="mt-4 bg-[#fff4d6] border border-[#f0c75a] rounded-2xl p-4">
              <p className="font-bold text-[#7d5300] text-base">
                👑 Chúc mừng Boss tiến hóa!
              </p>
              <p className="text-sm text-[#2e2118] mt-1">
                {petName} đã lên Cấp {newStage.level}:{' '}
                {petType === 'cat' ? newStage.catTitle : newStage.dogTitle}
              </p>
            </div>
          )}

          <button
            type="button"
            onClick={() =>
              onFinish({
                correctCount,
                totalCount: total,
                masteredWordIds: uniqueNew,
                coinsEarned: totalCoins,
                bonusCoins: bonus,
              })
            }
            className="mt-7 w-full min-h-[52px] rounded-2xl bg-[#d97724] hover:bg-[#bd6318] text-white font-bold text-base transition-colors"
          >
            Về phòng của Boss
          </button>
        </div>
      </div>
    );
  }

  const q = questions[currentIndex];
  const answered = selectedOption !== null;
  const isCorrect = selectedOption === q.correctIndex;
  const typeLabel =
    q.type === 'pick_meaning'
      ? 'Chọn nghĩa'
      : q.type === 'pick_hanzi'
      ? 'Chọn chữ'
      : 'Kẻ lạc loài';

  const handleChoose = (idx: number) => {
    if (answered) return;
    setSelectedOption(idx);
    if (idx === q.correctIndex) {
      setCorrectCount((c) => c + 1);
      setNewlyMastered((prev) => [...prev, q.targetWord.id]);
    }
    if (q.type !== 'pick_meaning') {
      handleSpeak(q.targetWord.hanzi);
    }
  };

  const handleNext = () => {
    if (currentIndex + 1 < questions.length) {
      setCurrentIndex((i) => i + 1);
      setSelectedOption(null);
    } else {
      setFinished(true);
    }
  };

  return (
    <div className="max-w-2xl mx-auto px-4 py-5 sm:py-8 pb-24 md:pb-8">
      {/* Progress Bar */}
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={onCancel}
          aria-label="Thoát bài học"
          className="btn-game w-11 h-11 flex items-center justify-center rounded-2xl bg-white border-2 border-[#f2d2ab] border-b-[4px] text-[#3a2618] hover:bg-[#fff3e2] shrink-0"
        >
          <X className="w-5 h-5" />
        </button>
        <div className="flex-1">
          <div className="flex items-center justify-between text-xs mb-1.5 tabular-nums">
            <span className="font-bold text-[#3a2618]">
              Câu {currentIndex + 1} / {questions.length}
            </span>
            <span className="text-[#7c614c]">
              {typeLabel} · HSK {q.hskLevel}
            </span>
          </div>
          <div className="h-3 w-full bg-[#f2e2ce] rounded-full overflow-hidden border border-[#e3c9a8]">
            <div
              className="h-full bg-[#ff8647] rounded-full transition-all duration-200"
              style={{ width: `${((currentIndex + 1) / questions.length) * 100}%` }}
            />
          </div>
        </div>
      </div>

      {/* Prompt Card */}
      <div className="mt-5 bg-white border border-[#eadcc9] rounded-3xl p-6 sm:p-8 text-center">
        <p className="text-xs font-semibold text-[#756050]">
          {q.type === 'pick_meaning'
            ? 'Từ này có nghĩa là gì?'
            : q.type === 'pick_hanzi'
            ? 'Chữ Hán nào đúng với nghĩa tiếng Việt sau?'
            : 'Kẻ lạc loài · Phân loại chủ đề'}
        </p>

        <div
          className={`mt-3 font-bold text-[#2e2118] ${
            q.type === 'pick_meaning' ? 'text-5xl sm:text-6xl leading-tight' : 'text-xl sm:text-2xl'
          }`}
        >
          {q.prompt}
        </div>

        {q.type === 'pick_meaning' && (
          <div className="mt-4 flex flex-col items-center gap-3">
            {showPinyin && q.promptPinyin && (
              <p className="text-lg font-medium text-[#d97724]">{q.promptPinyin}</p>
            )}
            <div className="flex items-center justify-center gap-3 flex-wrap">
              <button
                type="button"
                onClick={() => handleSpeak(q.targetWord.hanzi)}
                className="min-h-[44px] px-4 py-2 rounded-xl border border-[#dfd0bc] bg-[#fffaf3] hover:bg-[#ffefe0] text-sm font-semibold text-[#2e2118] flex items-center gap-2 transition-colors whitespace-nowrap"
              >
                <Volume2 className="w-4 h-4 text-[#d97724]" />
                <span>Nghe phát âm</span>
              </button>
              <button
                type="button"
                role="switch"
                aria-checked={showPinyin}
                onClick={() => setShowPinyin((v) => !v)}
                className={`min-h-[44px] px-4 py-2 rounded-xl border text-sm font-semibold transition-colors whitespace-nowrap ${
                  showPinyin
                    ? 'bg-[#ffefe0] border-[#d97724] text-[#2e2118]'
                    : 'bg-white border-[#eadcc9] text-[#756050]'
                }`}
              >
                Pinyin: {showPinyin ? 'Bật' : 'Tắt'}
              </button>
            </div>
          </div>
        )}
      </div>

      {/* 4 Options */}
      <div className="mt-4 grid gap-3">
        {q.options.map((opt, idx) => {
          const isSelected = selectedOption === idx;
          const isRight = idx === q.correctIndex;

          let cardClass = 'bg-white border-[#eadcc9] text-[#2e2118] hover:bg-[#fff8ee]';
          if (answered) {
            if (isRight) {
              cardClass = 'bg-[#e7f6ee] border-[#2d8a5e] text-[#1d6341]';
            } else if (isSelected) {
              cardClass = 'bg-[#fdeceb] border-[#c9443a] text-[#9b2f27]';
            } else {
              cardClass = 'bg-white border-[#efe4d4] text-[#9b8a7b]';
            }
          }

          return (
            <button
              key={`${q.index}-${idx}`}
              type="button"
              disabled={answered}
              onClick={() => handleChoose(idx)}
              className={`w-full min-h-[58px] px-5 py-3.5 rounded-2xl border-2 text-left flex items-center justify-between gap-3 transition-colors ${cardClass}`}
            >
              <div>
                <div className={q.type === 'pick_meaning' ? 'text-base font-bold' : 'text-2xl font-bold'}>
                  {opt}
                </div>
                {answered && q.optionSubtitles && q.optionSubtitles[idx] && (
                  <div className="text-xs text-[#756050] mt-0.5">{q.optionSubtitles[idx]}</div>
                )}
              </div>
              {answered && isRight && (
                <span className="text-xs font-bold text-[#2d8a5e] whitespace-nowrap">✓ Đúng</span>
              )}
              {answered && isSelected && !isRight && (
                <span className="text-xs font-bold text-[#c9443a] whitespace-nowrap">✗ Sai</span>
              )}
            </button>
          );
        })}
      </div>

      {/* Feedback Box */}
      {answered && (
        <div className="mt-4 space-y-3 animate-pop-in">
          <div
            className={`rounded-2xl border p-4 ${
              isCorrect
                ? 'bg-[#e7f6ee] border-[#2d8a5e]/40 text-[#1e5c3e]'
                : 'bg-[#fdeceb] border-[#c9443a]/40 text-[#8e2922]'
            }`}
          >
            <p className="text-sm font-bold">
              {isCorrect ? 'Chính xác! (+1 xu & đánh dấu đã thuộc)' : 'Chưa đúng rồi!'}
            </p>
            <p className="text-sm text-[#2e2118] mt-1 leading-relaxed">{q.explanation}</p>
          </div>
          <button
            type="button"
            onClick={handleNext}
            className="w-full min-h-[52px] rounded-2xl bg-[#d97724] hover:bg-[#bd6318] text-white font-bold text-base transition-colors"
          >
            {currentIndex + 1 < questions.length ? 'Câu tiếp theo' : 'Xem tổng kết'}
          </button>
        </div>
      )}
    </div>
  );
};
