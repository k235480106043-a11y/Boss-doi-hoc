import React, { useState } from 'react';
import { getDefaultName, PetType } from '../types';
import { PetAvatarSvg } from './BossRoomSvg';

interface OnboardingViewProps {
  onComplete: (petType: PetType, name: string, hskLevel: number) => void;
}

export const OnboardingView: React.FC<OnboardingViewProps> = ({ onComplete }) => {
  const [petType, setPetType] = useState<PetType>('cat');
  const [petName, setPetName] = useState<string>('Boss Mèo');
  const [nameEdited, setNameEdited] = useState(false);
  const [selectedHsk, setSelectedHsk] = useState<number>(1);
  const [isJumping, setIsJumping] = useState(false);

  const handleSelectPet = (type: PetType) => {
    setPetType(type);
    setIsJumping(false);
    requestAnimationFrame(() => setIsJumping(true));
    setTimeout(() => setIsJumping(false), 540);
    if (!nameEdited) {
      setPetName(getDefaultName(type));
    }
  };

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 py-5 sm:py-10 pb-24 md:pb-10">
      <div className="grid lg:grid-cols-12 gap-5 sm:gap-7 items-stretch">
        {/* Left: Cute Chibi Preview */}
        <div className="lg:col-span-5 bg-gradient-to-b from-[#ffe9cb] to-[#ffdcb2] border-[3px] border-[#f2c89c] border-b-[6px] rounded-[30px] p-5 sm:p-8 flex flex-col items-center justify-center text-center">
          <PetAvatarSvg
            petType={petType}
            mood="happy"
            evolutionLevel={1}
            isJumping={isJumping}
            onTap={() => handleSelectPet(petType)}
            className="w-44 h-44 sm:w-56 sm:h-56"
          />
          <h2 className="text-2xl font-bold text-[#3a2618] mt-1">
            {petName.trim() || getDefaultName(petType)}
          </h2>
          <p className="text-xs sm:text-sm text-[#6a4c35] mt-1 max-w-xs leading-relaxed">
            Cấp 1 · {petType === 'cat' ? 'Mèo con' : 'Chó con'} · Sẵn sàng cùng bạn chinh phục bộ từ vựng HSK 1–5!
          </p>
        </div>

        {/* Right: Setup Form */}
        <div className="lg:col-span-7 bg-white border-[3px] border-[#f2d2ab] border-b-[6px] rounded-[30px] p-5 sm:p-8 flex flex-col justify-between">
          <div>
            <h1 className="text-2xl sm:text-3xl font-bold text-[#3a2618] tracking-tight" style={{ textWrap: 'balance' }}>
              Chào mừng đến với Boss Đòi Học!
            </h1>
            <p className="text-sm text-[#7c614c] mt-1.5 leading-relaxed">
              Chọn người bạn đồng hành và cấp độ HSK khởi đầu để bắt đầu nuôi Boss ngay.
            </p>

            <div className="mt-5 space-y-5">
              <div>
                <p className="text-sm font-bold text-[#3a2618] mb-2">1. Chọn Boss đồng hành</p>
                <div className="grid grid-cols-2 gap-3">
                  {(['cat', 'dog'] as PetType[]).map((type) => {
                    const active = petType === type;
                    return (
                      <button
                        key={type}
                        type="button"
                        onClick={() => handleSelectPet(type)}
                        className={`btn-game min-h-[52px] px-4 py-2.5 rounded-2xl border-2 text-base font-bold flex items-center justify-center gap-2 ${
                          active
                            ? 'bg-[#ffe9cb] border-[#ff8647] border-b-[5px] border-b-[#d65a1f] text-[#3a2618]'
                            : 'bg-[#fffaf3] border-[#f2d2ab] border-b-[4px] text-[#7c614c] hover:bg-[#fff3e2]'
                        }`}
                      >
                        <span className="text-2xl">{type === 'cat' ? '🐱' : '🐶'}</span>
                        <span>{type === 'cat' ? 'Mèo' : 'Chó'}</span>
                      </button>
                    );
                  })}
                </div>
              </div>

              <div>
                <label htmlFor="onboard-name" className="block text-sm font-bold text-[#3a2618] mb-1.5">
                  2. Đặt tên cho Boss
                </label>
                <input
                  id="onboard-name"
                  type="text"
                  maxLength={20}
                  value={petName}
                  onChange={(e) => {
                    setPetName(e.target.value);
                    setNameEdited(true);
                  }}
                  placeholder={getDefaultName(petType)}
                  className="w-full px-4 py-3 rounded-2xl border-2 border-[#f2d2ab] bg-[#fffaf3] text-[#3a2618] text-sm font-semibold focus:outline-none focus:ring-2 focus:ring-[#ff8647]/40 focus:border-[#ff8647]"
                />
              </div>

              <div>
                <p className="text-sm font-bold text-[#3a2618] mb-2">3. Cấp độ HSK mặc định</p>
                <div className="flex flex-wrap gap-2">
                  {[1, 2, 3, 4, 5].map((lvl) => {
                    const active = selectedHsk === lvl;
                    return (
                      <button
                        key={lvl}
                        type="button"
                        onClick={() => setSelectedHsk(lvl)}
                        className={`btn-game min-h-[42px] px-4 rounded-xl text-sm font-bold whitespace-nowrap shrink-0 ${
                          active
                            ? 'bg-[#2ec49a] border-b-[4px] border-[#1d9473] text-white'
                            : 'bg-[#fffaf3] border-2 border-[#f2d2ab] border-b-[4px] text-[#5a4230] hover:bg-[#fff0dc]'
                        }`}
                      >
                        HSK {lvl}
                      </button>
                    );
                  })}
                </div>
              </div>
            </div>
          </div>

          <button
            type="button"
            onClick={() => onComplete(petType, petName.trim() || getDefaultName(petType), selectedHsk)}
            className="btn-game mt-6 w-full min-h-[54px] px-6 rounded-2xl bg-[#ff8647] hover:bg-[#f57636] border-b-[5px] border-[#d65a1f] text-white font-bold text-base"
          >
            Bắt đầu nuôi Boss!
          </button>
        </div>
      </div>
    </div>
  );
};
