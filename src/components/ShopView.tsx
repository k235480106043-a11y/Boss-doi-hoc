import React, { useState } from 'react';
import { ArrowLeft } from 'lucide-react';
import { ACCESSORY_ITEMS, DECOR_ITEMS, FOOD_ITEMS } from '../data/shopData';
import { FoodItem, GameState, getPetMood, ShopTab } from '../types';
import { ShopItemSvg } from './ShopItemSvg';

interface ShopViewProps {
  state: GameState;
  onBuyFood: (food: FoodItem) => void;
  onBuyOrToggleAccessory: (id: string, price: number, name: string) => void;
  onBuyOrToggleDecor: (id: string, price: number, name: string) => void;
  onBack: () => void;
}

export const ShopView: React.FC<ShopViewProps> = ({
  state,
  onBuyFood,
  onBuyOrToggleAccessory,
  onBuyOrToggleDecor,
  onBack,
}) => {
  const [tab, setTab] = useState<ShopTab>('food');
  const mood = getPetMood(state.fullness, state.isSulking, state.isSleeping);

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 py-4 sm:py-6 pb-24 md:pb-8">
      {/* Header */}
      <div className="flex items-center justify-between gap-3">
        <div className="flex items-center gap-3 min-w-0">
          <button
            type="button"
            onClick={onBack}
            aria-label="Quay lại phòng Boss"
            className="btn-game w-11 h-11 rounded-2xl bg-white border-2 border-[#f2d2ab] border-b-[4px] flex items-center justify-center text-[#3a2618] hover:bg-[#fff3e2] shrink-0"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <div className="min-w-0">
            <h1 className="text-xl sm:text-2xl font-bold text-[#3a2618] truncate">Cửa hàng & Tủ đồ</h1>
            <p className="text-xs text-[#7c614c] tabular-nums truncate">
              {state.petName} · No {state.fullness}% · {mood.label}
            </p>
          </div>
        </div>
        <div className="text-sm font-bold text-[#7a4b00] bg-[#fff0a8] border-2 border-[#f2c138] border-b-[4px] px-3.5 py-1.5 rounded-2xl tabular-nums whitespace-nowrap shrink-0">
          🪙 {state.coins} xu
        </div>
      </div>

      {/* Vibrant Tactile Tabs */}
      <div className="mt-4 grid grid-cols-3 gap-2 bg-[#ffe8ca] p-1.5 rounded-2xl border-2 border-[#f2d2ab]">
        {(
          [
            { id: 'food', label: 'Đồ ăn' },
            { id: 'accessory', label: 'Phụ kiện' },
            { id: 'decor', label: 'Trang trí' },
          ] as { id: ShopTab; label: string }[]
        ).map((t) => {
          const active = tab === t.id;
          return (
            <button
              key={t.id}
              type="button"
              onClick={() => setTab(t.id)}
              className={`btn-game min-h-[42px] rounded-xl text-sm font-bold transition-colors whitespace-nowrap px-2 ${
                active
                  ? 'bg-[#ff8647] border-b-[3px] border-[#d65a1f] text-white'
                  : 'text-[#6a4c35] hover:bg-[#fff3e2]'
              }`}
            >
              {t.label}
            </button>
          );
        })}
      </div>

      {/* Card Grid */}
      <div className="mt-5 grid grid-cols-2 md:grid-cols-3 gap-3 sm:gap-4">
        {tab === 'food' &&
          FOOD_ITEMS.map((item) => {
            const canAfford = state.coins >= item.price;
            const qty = state.foodInventory[item.id] ?? 0;
            return (
              <div
                key={item.id}
                className="bg-white border-2 border-[#f2d2ab] border-b-[5px] rounded-[24px] p-3.5 sm:p-4 flex flex-col items-center text-center justify-between"
              >
                <div className="relative w-20 h-20 rounded-2xl bg-[#fff4e3] flex items-center justify-center mb-2">
                  <ShopItemSvg id={item.id} className="w-16 h-16" />
                  {qty > 0 && (
                    <span className="absolute -top-1.5 -right-1.5 bg-[#2ec49a] text-white text-[11px] font-bold px-2 py-0.5 rounded-xl border-2 border-white tabular-nums">
                      x{qty}
                    </span>
                  )}
                </div>
                <div className="w-full">
                  <h3 className="text-sm sm:text-base font-bold text-[#3a2618] leading-tight">
                    {item.name}
                  </h3>
                  <p className="text-[11px] sm:text-xs text-[#7c614c] mt-1 leading-snug line-clamp-2">
                    {item.description}
                  </p>
                </div>
                <div className="w-full mt-3 space-y-2">
                  <div className="text-xs font-bold text-[#9c6100] bg-[#fff4c2] py-1 rounded-xl tabular-nums">
                    🪙 {item.price} xu · Túi: {qty}
                  </div>
                  <button
                    type="button"
                    onClick={() => onBuyFood(item)}
                    className={`btn-game w-full min-h-[42px] px-3 rounded-xl text-sm font-bold whitespace-nowrap ${
                      canAfford
                        ? 'bg-[#ff8647] border-b-[4px] border-[#d65a1f] text-white hover:bg-[#f57636]'
                        : 'bg-[#efe3d2] border-b-[4px] border-[#d3c0a8] text-[#7c614c]'
                    }`}
                  >
                    Mua cất túi
                  </button>
                </div>
              </div>
            );
          })}

        {tab === 'accessory' &&
          ACCESSORY_ITEMS.map((item) => {
            const owned = state.ownedAccessories.includes(item.id);
            const equipped = state.equippedAccessories.includes(item.id);
            const canAfford = state.coins >= item.price;
            return (
              <div
                key={item.id}
                className={`bg-white rounded-[24px] p-3.5 sm:p-4 flex flex-col items-center text-center justify-between border-2 border-b-[5px] ${
                  equipped ? 'border-[#2ec49a]' : 'border-[#f2d2ab]'
                }`}
              >
                <div className={`w-20 h-20 rounded-2xl flex items-center justify-center mb-2 ${equipped ? 'bg-[#e3f9f2]' : 'bg-[#fff4e3]'}`}>
                  <ShopItemSvg id={item.id} className="w-16 h-16" />
                </div>
                <div className="w-full">
                  <h3 className="text-sm sm:text-base font-bold text-[#3a2618] leading-tight">
                    {item.name}
                  </h3>
                  <p className="text-[11px] sm:text-xs text-[#7c614c] mt-1 leading-snug line-clamp-2">
                    {item.description}
                  </p>
                </div>
                <div className="w-full mt-3 space-y-2">
                  <div
                    className={`text-xs font-bold py-1 rounded-xl tabular-nums ${
                      owned ? 'bg-[#e3f9f2] text-[#1d8567]' : 'bg-[#fff4c2] text-[#9c6100]'
                    }`}
                  >
                    {owned ? (equipped ? 'Đang mặc' : 'Đã sở hữu') : `🪙 ${item.price} xu`}
                  </div>
                  <button
                    type="button"
                    onClick={() => onBuyOrToggleAccessory(item.id, item.price, item.name)}
                    className={`btn-game w-full min-h-[42px] px-3 rounded-xl text-sm font-bold whitespace-nowrap ${
                      equipped
                        ? 'bg-[#fff3e2] border-2 border-[#f2d2ab] border-b-[4px] text-[#3a2618]'
                        : owned
                        ? 'bg-[#2ec49a] border-b-[4px] border-[#1d9473] text-white hover:bg-[#27b58d]'
                        : canAfford
                        ? 'bg-[#ff8647] border-b-[4px] border-[#d65a1f] text-white hover:bg-[#f57636]'
                        : 'bg-[#efe3d2] border-b-[4px] border-[#d3c0a8] text-[#7c614c]'
                    }`}
                  >
                    {!owned ? 'Mua' : equipped ? 'Đang mặc' : 'Mặc ngay'}
                  </button>
                </div>
              </div>
            );
          })}

        {tab === 'decor' &&
          DECOR_ITEMS.map((item) => {
            const owned = state.ownedDecor.includes(item.id);
            const active = state.activeDecor.includes(item.id);
            const canAfford = state.coins >= item.price;
            return (
              <div
                key={item.id}
                className={`bg-white rounded-[24px] p-3.5 sm:p-4 flex flex-col items-center text-center justify-between border-2 border-b-[5px] ${
                  active ? 'border-[#2ec49a]' : 'border-[#f2d2ab]'
                }`}
              >
                <div className={`w-20 h-20 rounded-2xl flex items-center justify-center mb-2 ${active ? 'bg-[#e3f9f2]' : 'bg-[#fff4e3]'}`}>
                  <ShopItemSvg id={item.id} className="w-16 h-16" />
                </div>
                <div className="w-full">
                  <h3 className="text-sm sm:text-base font-bold text-[#3a2618] leading-tight">
                    {item.name}
                  </h3>
                  <p className="text-[11px] sm:text-xs text-[#7c614c] mt-1 leading-snug line-clamp-2">
                    {item.description}
                  </p>
                </div>
                <div className="w-full mt-3 space-y-2">
                  <div
                    className={`text-xs font-bold py-1 rounded-xl tabular-nums ${
                      owned ? 'bg-[#e3f9f2] text-[#1d8567]' : 'bg-[#fff4c2] text-[#9c6100]'
                    }`}
                  >
                    {owned ? (active ? 'Đang trưng bày' : 'Đã sở hữu') : `🪙 ${item.price} xu`}
                  </div>
                  <button
                    type="button"
                    onClick={() => onBuyOrToggleDecor(item.id, item.price, item.name)}
                    className={`btn-game w-full min-h-[42px] px-3 rounded-xl text-sm font-bold whitespace-nowrap ${
                      active
                        ? 'bg-[#fff3e2] border-2 border-[#f2d2ab] border-b-[4px] text-[#3a2618]'
                        : owned
                        ? 'bg-[#2ec49a] border-b-[4px] border-[#1d9473] text-white hover:bg-[#27b58d]'
                        : canAfford
                        ? 'bg-[#ff8647] border-b-[4px] border-[#d65a1f] text-white hover:bg-[#f57636]'
                        : 'bg-[#efe3d2] border-b-[4px] border-[#d3c0a8] text-[#7c614c]'
                    }`}
                  >
                    {!owned ? 'Mua' : active ? 'Đang trưng bày' : 'Đặt ngay'}
                  </button>
                </div>
              </div>
            );
          })}
      </div>
    </div>
  );
};
