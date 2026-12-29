import React, { useRef, useState } from 'react';
import { Moon, RotateCcw, Sun, Upload, X } from 'lucide-react';
import { getDefaultName, PetType } from '../types';

interface SettingsModalProps {
  currentName: string;
  currentPetType: PetType;
  isSleeping: boolean;
  fullness: number;
  vocabCount: number;
  isCustomVocab: boolean;
  onClose: () => void;
  onSave: (name: string, petType: PetType) => void;
  onImportVocabFile: (file: File) => void;
  onResetVocab: () => void;
  onTestAddCoins: () => void;
  onTestReduceFullness: () => void;
  onToggleSleep: () => void;
  onSimulateOneDay: () => void;
  onResetGame: () => void;
}

export const SettingsModal: React.FC<SettingsModalProps> = ({
  currentName,
  currentPetType,
  isSleeping,
  fullness,
  vocabCount,
  isCustomVocab,
  onClose,
  onSave,
  onImportVocabFile,
  onResetVocab,
  onTestAddCoins,
  onTestReduceFullness,
  onToggleSleep,
  onSimulateOneDay,
  onResetGame,
}) => {
  const [name, setName] = useState(currentName);
  const [petType, setPetType] = useState<PetType>(currentPetType);
  const [confirmReset, setConfirmReset] = useState(false);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  if (confirmReset) {
    return (
      <div className="fixed inset-0 z-50 bg-black/45 backdrop-blur-[2px] flex items-center justify-center p-4">
        <div className="w-full max-w-sm bg-white rounded-[28px] p-6 border-[3px] border-[#f2d2ab] shadow-xl animate-pop-in">
          <h3 className="text-lg font-bold text-[#3a2618]">Chơi lại từ đầu?</h3>
          <p className="text-sm text-[#7c614c] mt-2 leading-relaxed">
            Toàn bộ xu, XP, chuỗi ngày học, từ đã thuộc, phụ kiện và đồ trang trí sẽ bị xóa sạch.
          </p>
          <div className="flex items-center justify-end gap-2 mt-6">
            <button
              type="button"
              onClick={() => setConfirmReset(false)}
              className="btn-game px-4 py-2.5 text-sm font-bold text-[#5a4230] bg-[#fff4e3] rounded-xl"
            >
              Hủy
            </button>
            <button
              type="button"
              onClick={() => {
                setConfirmReset(false);
                onResetGame();
              }}
              className="btn-game px-4 py-2.5 text-sm font-bold text-white bg-[#ee5253] border-b-[4px] border-[#b83233] rounded-xl"
            >
              Xác nhận xóa
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/45 backdrop-blur-[2px] flex items-center justify-center p-4">
      <input
        ref={fileInputRef}
        type="file"
        accept=".json,.csv,application/json,text/csv"
        className="hidden"
        onChange={(e) => {
          const file = e.target.files?.[0];
          if (file) onImportVocabFile(file);
          e.target.value = '';
        }}
      />

      <div className="w-full max-w-md max-h-[90vh] overflow-y-auto bg-white rounded-[28px] p-6 border-[3px] border-[#f2d2ab] shadow-xl animate-pop-in">
        <div className="flex items-center justify-between">
          <h3 className="text-xl font-bold text-[#3a2618]">Cài đặt Boss</h3>
          <button
            type="button"
            onClick={onClose}
            aria-label="Đóng"
            className="w-10 h-10 flex items-center justify-center rounded-xl hover:bg-[#fff3e2] text-[#5a4230]"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="mt-5 space-y-5">
          <div>
            <label htmlFor="boss-name-input" className="block text-sm font-bold text-[#3a2618] mb-1.5">
              Tên của Boss
            </label>
            <input
              id="boss-name-input"
              type="text"
              maxLength={20}
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder={getDefaultName(petType)}
              className="w-full px-4 py-2.5 rounded-2xl border-2 border-[#f2d2ab] bg-[#fffaf3] text-[#3a2618] text-sm font-semibold focus:outline-none focus:ring-2 focus:ring-[#ff8647]/40 focus:border-[#ff8647]"
            />
          </div>

          <div>
            <span className="block text-sm font-bold text-[#3a2618] mb-2">Chọn thú cưng</span>
            <div className="grid grid-cols-2 gap-3">
              {(['cat', 'dog'] as PetType[]).map((type) => {
                const active = petType === type;
                return (
                  <button
                    key={type}
                    type="button"
                    onClick={() => setPetType(type)}
                    className={`btn-game py-3 px-4 rounded-2xl border-2 text-sm font-bold ${
                      active
                        ? 'bg-[#ffe9cb] border-[#ff8647] border-b-[4px] border-b-[#d65a1f] text-[#3a2618]'
                        : 'bg-[#fffaf3] border-[#f2d2ab] border-b-[4px] text-[#7c614c]'
                    }`}
                  >
                    {type === 'cat' ? '🐱 Mèo' : '🐶 Chó'}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Vocabulary Import Section */}
          <div className="pt-3 border-t border-[#f2e2ce] space-y-2">
            <div className="flex items-center justify-between">
              <span className="text-sm font-bold text-[#3a2618]">Dữ liệu từ vựng</span>
              <span className="text-xs font-semibold text-[#7c614c] tabular-nums">
                {vocabCount} từ {isCustomVocab ? '(tùy chỉnh)' : '(mặc định)'}
              </span>
            </div>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => fileInputRef.current?.click()}
                className="btn-game flex-1 py-2.5 px-3 rounded-2xl border-2 border-[#5cd4b2] border-b-[4px] bg-[#e3f9f2] hover:bg-[#cdf4e7] text-xs sm:text-sm font-bold text-[#197258] flex items-center justify-center gap-1.5"
              >
                <Upload className="w-4 h-4" />
                <span>Nhập bộ từ vựng (.json / .csv)</span>
              </button>
              {isCustomVocab && (
                <button
                  type="button"
                  onClick={onResetVocab}
                  title="Khôi phục bộ từ vựng mặc định"
                  className="btn-game py-2.5 px-3 rounded-2xl border-2 border-[#f2d2ab] border-b-[4px] bg-[#fffaf3] hover:bg-[#fff3e2] text-xs font-bold text-[#5a4230] flex items-center gap-1"
                >
                  <RotateCcw className="w-3.5 h-3.5" />
                </button>
              )}
            </div>
          </div>

          {/* Test Mode Section */}
          <div className="pt-3 border-t border-[#f2e2ce] space-y-2.5">
            <div className="flex items-center justify-between">
              <span className="text-sm font-bold text-[#3a2618]">Chế độ thử nghiệm</span>
              <span className="text-[11px] font-semibold text-[#9b8a7b] tabular-nums">
                No: {fullness}% · {isSleeping ? 'Đang ngủ' : 'Đang thức'}
              </span>
            </div>
            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={onTestAddCoins}
                className="btn-game py-2.5 px-3 rounded-2xl border-2 border-[#f2c138] border-b-[4px] bg-[#fff5c7] hover:bg-[#ffec9c] text-xs sm:text-sm font-bold text-[#7a4b00]"
              >
                🪙 +100 xu
              </button>
              <button
                type="button"
                onClick={onTestReduceFullness}
                className="btn-game py-2.5 px-3 rounded-2xl border-2 border-[#ffb285] border-b-[4px] bg-[#fff0e6] hover:bg-[#ffe1cc] text-xs sm:text-sm font-bold text-[#a84312]"
              >
                🍽 Giảm độ no (-25%)
              </button>
            </div>
            <button
              type="button"
              onClick={onToggleSleep}
              className="btn-game w-full py-2.5 px-4 rounded-2xl border-2 border-[#b4c8ea] border-b-[4px] bg-[#edf3fc] hover:bg-[#dde8fa] text-xs sm:text-sm font-bold text-[#2f4e82] flex items-center justify-center gap-2"
            >
              {isSleeping ? <Sun className="w-4 h-4 text-[#e39a19]" /> : <Moon className="w-4 h-4 text-[#5b7db1]" />}
              <span>{isSleeping ? 'Đánh thức Boss' : 'Cho Boss ngủ'}</span>
            </button>
            <button
              type="button"
              onClick={() => {
                onSimulateOneDay();
                onClose();
              }}
              className="btn-game w-full py-2.5 px-4 rounded-2xl border-2 border-[#e8cfa8] border-b-[4px] bg-[#fffaf3] hover:bg-[#fff0dc] text-xs sm:text-sm font-bold text-[#6e4a2b]"
            >
              Giả lập qua 1 ngày (Test đói/dỗi)
            </button>
          </div>

          <div className="pt-2 border-t border-[#f2e2ce]">
            <button
              type="button"
              onClick={() => setConfirmReset(true)}
              className="btn-game w-full py-2.5 px-4 rounded-2xl border-2 border-[#f5b7b6] border-b-[4px] bg-[#fdeceb] text-sm font-bold text-[#c9443a]"
            >
              Chơi lại từ đầu
            </button>
          </div>
        </div>

        <div className="flex items-center justify-end gap-2 mt-6">
          <button
            type="button"
            onClick={onClose}
            className="btn-game px-4 py-2.5 text-sm font-bold text-[#7c614c] bg-[#fff4e3] rounded-xl"
          >
            Đóng
          </button>
          <button
            type="button"
            onClick={() => {
              onSave(name.trim() || getDefaultName(petType), petType);
              onClose();
            }}
            className="btn-game px-5 py-2.5 text-sm font-bold text-white bg-[#ff8647] border-b-[4px] border-[#d65a1f] rounded-xl"
          >
            Lưu thay đổi
          </button>
        </div>
      </div>
    </div>
  );
};
