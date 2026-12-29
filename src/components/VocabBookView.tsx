import React, { useMemo, useRef, useState } from 'react';
import { ArrowLeft, RotateCcw, Search, Upload, Volume2 } from 'lucide-react';
import { VocabWord } from '../types';
import { speakChinese } from '../utils/tts';

interface VocabBookViewProps {
  allWords: VocabWord[];
  isCustomVocab: boolean;
  masteredWordIds: number[];
  onImportFile: (file: File) => void;
  onResetVocab: () => void;
  onBack: () => void;
  onNotify: (msg: string) => void;
}

const PAGE_SIZE = 60;

export const VocabBookView: React.FC<VocabBookViewProps> = ({
  allWords,
  isCustomVocab,
  masteredWordIds,
  onImportFile,
  onResetVocab,
  onBack,
  onNotify,
}) => {
  const [selectedLevel, setSelectedLevel] = useState<number>(0);
  const [searchQuery, setSearchQuery] = useState('');
  const [visibleCount, setVisibleCount] = useState(PAGE_SIZE);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const filteredWords = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return allWords.filter((w) => {
      if (selectedLevel !== 0 && w.hskLevel !== selectedLevel) return false;
      if (!q) return true;
      return (
        w.hanzi.toLowerCase().includes(q) ||
        w.pinyin.toLowerCase().includes(q) ||
        w.meaning.toLowerCase().includes(q) ||
        w.topic.toLowerCase().includes(q)
      );
    });
  }, [allWords, selectedLevel, searchQuery]);

  const masteredSet = useMemo(() => new Set(masteredWordIds), [masteredWordIds]);
  const masteredCount = useMemo(
    () => filteredWords.filter((w) => masteredSet.has(w.id)).length,
    [filteredWords, masteredSet]
  );

  const levelCounts = useMemo(() => {
    const counts: Record<number, number> = { 0: allWords.length, 1: 0, 2: 0, 3: 0, 4: 0, 5: 0 };
    for (const w of allWords) {
      counts[w.hskLevel] = (counts[w.hskLevel] ?? 0) + 1;
    }
    return counts;
  }, [allWords]);

  const visibleWords = filteredWords.slice(0, visibleCount);
  const remainingCount = Math.max(0, filteredWords.length - visibleWords.length);

  const handleSpeak = (hanzi: string) => {
    const res = speakChinese(hanzi);
    if (!res.ok && res.message) {
      onNotify(res.message);
    }
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      onImportFile(file);
    }
    e.target.value = '';
  };

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 py-4 sm:py-6 pb-24 md:pb-8">
      <input
        ref={fileInputRef}
        type="file"
        accept=".json,.csv,application/json,text/csv"
        className="hidden"
        onChange={handleFileChange}
      />

      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onBack}
            aria-label="Quay lại phòng Boss"
            className="btn-game w-11 h-11 rounded-2xl bg-white border-2 border-[#f2d2ab] border-b-[4px] flex items-center justify-center text-[#3a2618] hover:bg-[#fff3e2] shrink-0"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <div>
            <h1 className="text-xl sm:text-2xl font-bold text-[#3a2618]">
              Sổ từ vựng HSK 1–5
            </h1>
            <p className="text-xs text-[#7c614c] tabular-nums">
              Đã thuộc {masteredCount} / {filteredWords.length} từ
              {isCustomVocab ? ' · Bộ tùy chỉnh' : ' · Bộ chuẩn offline'} · Chạm vào từng từ để nghe phát âm
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => fileInputRef.current?.click()}
            className="btn-game min-h-[42px] px-3.5 rounded-xl bg-[#ff8647] hover:bg-[#f57636] border-b-[3px] border-[#d65a1f] text-white text-xs sm:text-sm font-bold flex items-center gap-1.5 whitespace-nowrap"
          >
            <Upload className="w-4 h-4" />
            <span>Nhập bộ từ vựng (.json / .csv)</span>
          </button>
          {isCustomVocab && (
            <button
              type="button"
              onClick={onResetVocab}
              title="Khôi phục bộ từ vựng mặc định"
              className="btn-game min-h-[42px] px-3 rounded-xl bg-white border-2 border-[#f2d2ab] border-b-[3px] text-[#5a4230] hover:bg-[#fff3e2] text-xs font-bold flex items-center gap-1 whitespace-nowrap"
            >
              <RotateCcw className="w-3.5 h-3.5" />
              <span>Mặc định</span>
            </button>
          )}
        </div>
      </div>

      {/* Search bar */}
      <div className="mt-4 relative">
        <Search className="w-4 h-4 text-[#9b8a7b] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
        <input
          type="text"
          value={searchQuery}
          onChange={(e) => {
            setSearchQuery(e.target.value);
            setVisibleCount(PAGE_SIZE);
          }}
          placeholder="Tìm theo chữ Hán, phiên âm pinyin hoặc nghĩa tiếng Việt..."
          className="w-full pl-10 pr-4 py-2.5 rounded-2xl border-2 border-[#f2d2ab] bg-white text-sm font-medium text-[#3a2618] placeholder:text-[#a89584] focus:outline-none focus:ring-2 focus:ring-[#2ec49a]/40 focus:border-[#2ec49a]"
        />
      </div>

      {/* Filter Bar */}
      <div className="mt-3 flex items-center gap-2 overflow-x-auto pb-1">
        {[0, 1, 2, 3, 4, 5].map((lvl) => {
          const active = selectedLevel === lvl;
          return (
            <button
              key={lvl}
              type="button"
              onClick={() => {
                setSelectedLevel(lvl);
                setVisibleCount(PAGE_SIZE);
              }}
              className={`btn-game min-h-[40px] px-3.5 rounded-xl text-xs sm:text-sm font-bold whitespace-nowrap shrink-0 tabular-nums ${
                active
                  ? 'bg-[#2ec49a] border-b-[3px] border-[#1d9473] text-white'
                  : 'bg-white border-2 border-[#f2d2ab] border-b-[3px] text-[#5a4230] hover:bg-[#fff3e2]'
              }`}
            >
              {lvl === 0 ? `Tất cả (${levelCounts[0]})` : `HSK ${lvl} (${levelCounts[lvl] ?? 0})`}
            </button>
          );
        })}
      </div>

      {/* Grid of Words */}
      {visibleWords.length === 0 ? (
        <div className="mt-8 bg-white rounded-3xl border-2 border-dashed border-[#f2d2ab] p-10 text-center">
          <p className="text-sm font-semibold text-[#7c614c]">
            Không tìm thấy từ vựng phù hợp với bộ lọc hiện tại.
          </p>
        </div>
      ) : (
        <div className="mt-4 grid sm:grid-cols-2 lg:grid-cols-3 gap-3">
          {visibleWords.map((word) => {
            const isMastered = masteredSet.has(word.id);
            return (
              <button
                key={word.id}
                type="button"
                onClick={() => handleSpeak(word.hanzi)}
                className={`text-left bg-white rounded-2xl p-4 border transition-colors hover:bg-[#fffaf3] flex items-start justify-between gap-3 ${
                  isMastered ? 'border-[#b4dec8]' : 'border-[#eadcc9]'
                }`}
              >
                <div className="min-w-0 flex-1">
                  <div className="flex items-baseline gap-2.5 flex-wrap">
                    <span className="text-2xl font-bold text-[#2e2118]">{word.hanzi}</span>
                    <span className="text-xs font-medium text-[#d97724]">{word.pinyin}</span>
                  </div>
                  <p className="text-sm font-semibold text-[#2e2118] mt-1">{word.meaning}</p>
                  {word.exampleHanzi && (
                    <p className="text-[11px] text-[#6d5846] mt-1.5 leading-snug">
                      <span className="font-semibold text-[#4a3326]">{word.exampleHanzi}</span>
                      {word.exampleMeaning ? ` — ${word.exampleMeaning}` : ''}
                    </p>
                  )}
                  <p className="text-[11px] text-[#8a7564] mt-1">
                    HSK {word.hskLevel} · {word.topic}
                  </p>
                </div>
                <div className="flex flex-col items-end gap-2 shrink-0">
                  <Volume2 className="w-4 h-4 text-[#756050]" />
                  <span
                    className={`text-[11px] font-bold whitespace-nowrap ${
                      isMastered ? 'text-[#2d8a5e]' : 'text-[#9b8a7b]'
                    }`}
                  >
                    {isMastered ? 'Đã thuộc' : 'Chưa thuộc'}
                  </span>
                </div>
              </button>
            );
          })}
        </div>
      )}

      {remainingCount > 0 && (
        <div className="mt-5 flex justify-center">
          <button
            type="button"
            onClick={() => setVisibleCount((prev) => prev + PAGE_SIZE)}
            className="btn-game min-h-[44px] px-6 rounded-2xl bg-white border-2 border-[#f2d2ab] border-b-[4px] text-sm font-bold text-[#5a3b26] hover:bg-[#fff3e2] tabular-nums"
          >
            Xem thêm (còn {remainingCount} từ)
          </button>
        </div>
      )}
    </div>
  );
};
