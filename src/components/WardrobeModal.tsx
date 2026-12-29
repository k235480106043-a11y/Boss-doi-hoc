import React, { useState } from 'react';
import { X, Shirt, Home, ShoppingBag } from 'lucide-react';
import { ACCESSORY_ITEMS, DECOR_ITEMS } from '../data/shopData';
import { ShopItemSvg } from './ShopItemSvg';

interface WardrobeModalProps {
  petName: string;
  ownedAccessories: string[];
  equippedAccessories: string[];
  ownedDecor: string[];
  activeDecor: string[];
  onToggleAccessory: (id: string, name: string) => void;
  onToggleDecor: (id: string, name: string) => void;
  onGoShop: () => void;
  onClose: () => void;
}

export const WardrobeModal: React.FC<WardrobeModalProps> = ({
  petName,
  ownedAccessories,
  equippedAccessories,
  ownedDecor,
  activeDecor,
  onToggleAccessory,
  onToggleDecor,
  onGoShop,
  onClose,
}) => {
  const [tab, setTab] = useState<'accessory' | 'decor'>('accessory');
  const myAccessories = ACCESSORY_ITEMS.filter((item) => ownedAccessories.includes(item.id));
  const myDecor = DECOR_ITEMS.filter((item) => ownedDecor.includes(item.id));

  return (
    <div
      className="fixed inset-0 z-50 bg-[#2b1a10]/45 backdrop-blur-[2px] flex items-center justify-center p-4"
      onClick={onClose}
    >
      <div
        className="w-full max-w-md bg-[#fff9ef] border-[3px] border-[#f2c89c] border-b-[6px] rounded-[28px] overflow-hidden shadow-2xl animate-pop-in"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="px-5 pt-4 pb-3 border-b-2 border-[#f2e2ce] flex items-center justify-between bg-[#fff3e2]">
          <div>
            <h2 className="text-lg font-bold text-[#3a2618]">Tủ đồ của {petName}</h2>
            <p className="text-xs text-[#7c614c] tabular-nums">
              Đã sở hữu: {myAccessories.length} phụ kiện · {myDecor.length} đồ trang trí
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Đóng tủ đồ"
            className="w-9 h-9 rounded-full bg-white border-2 border-[#f2d2ab] flex items-center justify-center text-[#5a3b26] hover:bg-[#ffecd2]"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* 2 Tabs */}
        <div className="px-4 pt-3">
          <div className="grid grid-cols-2 gap-2 bg-[#ffe8ca] p-1 rounded-2xl border-2 border-[#f2d2ab]">
            <button
              type="button"
              onClick={() => setTab('accessory')}
              className={`btn-game min-h-[38px] rounded-xl text-xs sm:text-sm font-bold flex items-center justify-center gap-1.5 ${
                tab === 'accessory'
                  ? 'bg-[#ff8647] border-b-[3px] border-[#d65a1f] text-white'
                  : 'text-[#6a4c35] hover:bg-[#fff3e2]'
              }`}
            >
              <Shirt className="w-4 h-4" />
              <span>Quần áo &amp; Phụ kiện</span>
            </button>
            <button
              type="button"
              onClick={() => setTab('decor')}
              className={`btn-game min-h-[38px] rounded-xl text-xs sm:text-sm font-bold flex items-center justify-center gap-1.5 ${
                tab === 'decor'
                  ? 'bg-[#2ec49a] border-b-[3px] border-[#1d9473] text-white'
                  : 'text-[#6a4c35] hover:bg-[#fff3e2]'
              }`}
            >
              <Home className="w-4 h-4" />
              <span>Trang trí phòng</span>
            </button>
          </div>
        </div>

        {/* Owned items list */}
        <div className="p-4 max-h-[55vh] overflow-y-auto space-y-2.5">
          {tab === 'accessory' && myAccessories.length === 0 && (
            <div className="bg-white border-2 border-dashed border-[#f2d2ab] rounded-2xl p-6 text-center">
              <p className="text-sm font-semibold text-[#5a3b26]">
                Bạn chưa mua phụ kiện nào cho {petName}.
              </p>
              <p className="text-xs text-[#8a6f59] mt-1">
                Ghé Cửa hàng để sắm mũ len, vương miện, kính râm, khăn quàng, nơ cổ hoặc áo choàng nhé!
              </p>
            </div>
          )}

          {tab === 'accessory' &&
            myAccessories.map((item) => {
              const equipped = equippedAccessories.includes(item.id);
              return (
                <div
                  key={item.id}
                  className={`bg-white rounded-2xl p-3 flex items-center gap-3 border-2 ${
                    equipped ? 'border-[#2ec49a]' : 'border-[#f2d2ab]'
                  }`}
                >
                  <div
                    className={`w-14 h-14 rounded-xl flex items-center justify-center shrink-0 ${
                      equipped ? 'bg-[#e3f9f2]' : 'bg-[#fff4e3]'
                    }`}
                  >
                    <ShopItemSvg id={item.id} className="w-11 h-11" />
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-1.5">
                      <h3 className="text-sm font-bold text-[#3a2618] truncate">{item.name}</h3>
                      {equipped && (
                        <span className="text-[10px] font-bold px-1.5 py-0.5 rounded-md bg-[#e3f9f2] text-[#1d8567] shrink-0">
                          Đang mặc
                        </span>
                      )}
                    </div>
                    <p className="text-[11px] text-[#7c614c] line-clamp-2 mt-0.5">{item.description}</p>
                  </div>
                  <button
                    type="button"
                    onClick={() => onToggleAccessory(item.id, item.name)}
                    className={`btn-game min-h-[38px] px-3.5 rounded-xl text-xs font-bold whitespace-nowrap shrink-0 ${
                      equipped
                        ? 'bg-[#fff3e2] border-2 border-[#f2d2ab] border-b-[3px] text-[#5a3b26]'
                        : 'bg-[#2ec49a] border-b-[3px] border-[#1d9473] text-white hover:bg-[#27b58d]'
                    }`}
                  >
                    {equipped ? 'Tháo' : 'Mặc'}
                  </button>
                </div>
              );
            })}

          {tab === 'decor' && myDecor.length === 0 && (
            <div className="bg-white border-2 border-dashed border-[#f2d2ab] rounded-2xl p-6 text-center">
              <p className="text-sm font-semibold text-[#5a3b26]">
                Chưa có đồ trang trí nào trong Tủ đồ.
              </p>
              <p className="text-xs text-[#8a6f59] mt-1">
                Ghé Cửa hàng để mua chậu cây, đèn lồng, đèn ngủ, bóng đồ chơi, thảm lông hoặc tranh thư pháp nhé!
              </p>
            </div>
          )}

          {tab === 'decor' &&
            myDecor.map((item) => {
              const active = activeDecor.includes(item.id);
              return (
                <div
                  key={item.id}
                  className={`bg-white rounded-2xl p-3 flex items-center gap-3 border-2 ${
                    active ? 'border-[#2ec49a]' : 'border-[#f2d2ab]'
                  }`}
                >
                  <div
                    className={`w-14 h-14 rounded-xl flex items-center justify-center shrink-0 ${
                      active ? 'bg-[#e3f9f2]' : 'bg-[#fff4e3]'
                    }`}
                  >
                    <ShopItemSvg id={item.id} className="w-11 h-11" />
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-1.5">
                      <h3 className="text-sm font-bold text-[#3a2618] truncate">{item.name}</h3>
                      {active && (
                        <span className="text-[10px] font-bold px-1.5 py-0.5 rounded-md bg-[#e3f9f2] text-[#1d8567] shrink-0">
                          Đang đặt
                        </span>
                      )}
                    </div>
                    <p className="text-[11px] text-[#7c614c] line-clamp-2 mt-0.5">{item.description}</p>
                  </div>
                  <button
                    type="button"
                    onClick={() => onToggleDecor(item.id, item.name)}
                    className={`btn-game min-h-[38px] px-3 rounded-xl text-xs font-bold whitespace-nowrap shrink-0 ${
                      active
                        ? 'bg-[#fff3e2] border-2 border-[#f2d2ab] border-b-[3px] text-[#5a3b26]'
                        : 'bg-[#2ec49a] border-b-[3px] border-[#1d9473] text-white hover:bg-[#27b58d]'
                    }`}
                  >
                    {active ? 'Cất đi' : 'Đặt vào phòng'}
                  </button>
                </div>
              );
            })}
        </div>

        {/* Footer */}
        <div className="px-4 py-3 border-t-2 border-[#f2e2ce] bg-[#fff3e2] flex items-center justify-between gap-2">
          <button
            type="button"
            onClick={onClose}
            className="btn-game min-h-[42px] px-4 rounded-xl bg-white border-2 border-[#f2d2ab] border-b-[3px] text-sm font-bold text-[#5a3b26]"
          >
            Đóng
          </button>
          <button
            type="button"
            onClick={onGoShop}
            className="btn-game min-h-[42px] px-4 rounded-xl bg-[#ff8647] border-b-[4px] border-[#d65a1f] text-sm font-bold text-white flex items-center gap-1.5"
          >
            <ShoppingBag className="w-4 h-4" />
            <span>Mua thêm ở Cửa hàng</span>
          </button>
        </div>
      </div>
    </div>
  );
};
