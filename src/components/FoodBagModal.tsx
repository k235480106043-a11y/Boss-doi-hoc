import React from 'react';
import { ShoppingBag, X } from 'lucide-react';
import { FOOD_ITEMS } from '../data/shopData';
import { FoodItem } from '../types';
import { ShopItemSvg } from './ShopItemSvg';

interface FoodBagModalProps {
  petName: string;
  fullness: number;
  foodInventory: Record<string, number>;
  onClose: () => void;
  onFeed: (food: FoodItem) => void;
  onGoShop: () => void;
}

export const FoodBagModal: React.FC<FoodBagModalProps> = ({
  petName,
  fullness,
  foodInventory,
  onClose,
  onFeed,
  onGoShop,
}) => {
  const totalFood = FOOD_ITEMS.reduce((sum, item) => sum + (foodInventory[item.id] ?? 0), 0);

  return (
    <div className="fixed inset-0 z-50 bg-black/45 backdrop-blur-[2px] flex items-end sm:items-center justify-center p-0 sm:p-4">
      <div className="w-full sm:max-w-md bg-[#fff9ef] rounded-t-[30px] sm:rounded-[30px] p-5 border-t-[3px] sm:border-[3px] border-[#f2d2ab] shadow-2xl animate-pop-in">
        <div className="flex items-center justify-between gap-3">
          <div>
            <h3 className="text-xl font-bold text-[#3a2618]">Túi đồ ăn</h3>
            <p className="text-xs text-[#7c614c] tabular-nums">
              Độ no của {petName}: {fullness}% · Tổng còn {totalFood} món
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Đóng túi đồ"
            className="w-10 h-10 rounded-xl bg-white border-2 border-[#f2d2ab] flex items-center justify-center text-[#5a3b26]"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="mt-4 space-y-2.5">
          {FOOD_ITEMS.map((item) => {
            const qty = foodInventory[item.id] ?? 0;
            const hasStock = qty > 0;
            return (
              <div
                key={item.id}
                className="bg-white border-2 border-[#f2d2ab] rounded-2xl p-3 flex items-center gap-3"
              >
                <div className="w-14 h-14 rounded-xl bg-[#fff4e3] flex items-center justify-center shrink-0">
                  <ShopItemSvg id={item.id} className="w-12 h-12" />
                </div>
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2">
                    <span className="text-sm font-bold text-[#3a2618] truncate">{item.name}</span>
                    <span
                      className={`text-xs font-bold px-2 py-0.5 rounded-lg tabular-nums shrink-0 ${
                        hasStock
                          ? 'bg-[#e3f9f2] text-[#1d8567]'
                          : 'bg-[#f3e9dc] text-[#9b8a7b]'
                      }`}
                    >
                      x{qty}
                    </span>
                  </div>
                  <p className="text-xs text-[#7c614c] mt-0.5 truncate">
                    +{item.fullnessGain}% độ no{item.clearsSulk ? ' · Hết dỗi ngay' : ''}{item.moodBoost ? ' · Vui cực' : ''}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => onFeed(item)}
                  className={`btn-game min-h-[42px] px-3.5 rounded-xl text-xs font-bold whitespace-nowrap shrink-0 ${
                    hasStock
                      ? 'bg-[#2ec49a] border-b-[4px] border-[#1d9473] text-white hover:bg-[#27b58d]'
                      : 'bg-[#efe3d2] border-b-[4px] border-[#d3c0a8] text-[#7c614c]'
                  }`}
                >
                  {hasStock ? 'Cho ăn' : 'Hết'}
                </button>
              </div>
            );
          })}
        </div>

        {totalFood === 0 && (
          <p className="text-xs text-center text-[#9c3e12] bg-[#ffe6d6] border border-[#ff9d6b] rounded-xl p-2.5 mt-3 font-medium">
            Túi đồ đang trống! Ghé Cửa hàng mua thêm đồ ăn cho {petName} nhé.
          </p>
        )}

        <div className="mt-4 flex gap-2.5">
          <button
            type="button"
            onClick={onClose}
            className="btn-game flex-1 min-h-[46px] rounded-2xl bg-white border-2 border-[#f2d2ab] border-b-[4px] text-sm font-bold text-[#5a3b26]"
          >
            Đóng
          </button>
          <button
            type="button"
            onClick={onGoShop}
            className="btn-game flex-1 min-h-[46px] rounded-2xl bg-[#ff8647] border-b-[4px] border-[#d65a1f] text-sm font-bold text-white flex items-center justify-center gap-1.5"
          >
            <ShoppingBag className="w-4 h-4" />
            <span>Mua thêm</span>
          </button>
        </div>
      </div>
    </div>
  );
};
