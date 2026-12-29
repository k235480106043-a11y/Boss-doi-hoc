import React, { useEffect, useState } from 'react';
import { Moon, Shirt, Sun, Utensils } from 'lucide-react';
import { FoodItem, PetMood, PetType } from '../types';
import { ACCESSORY_ITEMS } from '../data/shopData';
import { ShopItemSvg } from './ShopItemSvg';

export type FeedingPhase = 'idle' | 'dropping' | 'chewing' | 'refusing';

export type BossPoseKey =
  | 'dog_happy'
  | 'dog_curious'
  | 'dog_hungry'
  | 'dog_angry'
  | 'dog_playful'
  | 'dog_sleep'
  | 'cat_happy'
  | 'cat_curious'
  | 'cat_excited'
  | 'cat_hungry'
  | 'cat_angry'
  | 'cat_sleep';

export function resolveBossPose(
  petType: PetType,
  mood: PetMood = 'happy',
  options?: {
    isExcited?: boolean;
    isJumping?: boolean;
    feedingPhase?: FeedingPhase;
  }
): BossPoseKey {
  const { isExcited = false, isJumping = false, feedingPhase = 'idle' } = options || {};

  if (petType === 'dog') {
    if (mood === 'sleepy' && !isExcited && feedingPhase === 'idle') return 'dog_sleep';
    if (feedingPhase === 'refusing' || (mood === 'sad' && !isExcited && feedingPhase === 'idle')) {
      return 'dog_angry';
    }
    if (feedingPhase === 'dropping') return 'dog_curious';
    if (feedingPhase === 'chewing' || isExcited || isJumping) return 'dog_playful';
    if (mood === 'hungry') return 'dog_hungry';
    return 'dog_happy';
  }

  if (mood === 'sleepy' && !isExcited && feedingPhase === 'idle') return 'cat_sleep';
  if (feedingPhase === 'refusing' || (mood === 'sad' && !isExcited && feedingPhase === 'idle')) {
    return 'cat_angry';
  }
  if (feedingPhase === 'dropping') return 'cat_curious';
  if (feedingPhase === 'chewing' || isExcited || isJumping) return 'cat_excited';
  if (mood === 'hungry') return 'cat_hungry';
  return 'cat_happy';
}

export function getPetImageSrc(
  petType: PetType,
  mood: PetMood = 'happy',
  options?: {
    isExcited?: boolean;
    isJumping?: boolean;
    feedingPhase?: FeedingPhase;
  }
): string {
  return `/assets/boss/${resolveBossPose(petType, mood, options)}.png`;
}

interface AccessoryAnchor {
  headX: number; // % of image container width
  headY: number; // % from top
  headW: number; // % width
  eyeX: number;
  eyeY: number;
  eyeW: number;
  neckX: number;
  neckY: number;
  neckW: number;
  leftEarX: number;
  leftEarY: number;
  rightEarX: number;
  rightEarY: number;
  earSize: number;
  tiltDeg: number;
  isSleeping: boolean;
}

function getAccessoryAnchor(pose: BossPoseKey): AccessoryAnchor {
  switch (pose) {
    case 'dog_happy':
      return { headX: 40, headY: 8, headW: 40, eyeX: 39, eyeY: 25, eyeW: 36, neckX: 40, neckY: 50, neckW: 36, leftEarX: 19, leftEarY: 32, rightEarX: 54, rightEarY: 28, earSize: 13, tiltDeg: -4, isSleeping: false };
    case 'dog_curious':
      return { headX: 50, headY: 7, headW: 38, eyeX: 50, eyeY: 24, eyeW: 34, neckX: 50, neckY: 49, neckW: 34, leftEarX: 25, leftEarY: 30, rightEarX: 75, rightEarY: 30, earSize: 13, tiltDeg: 0, isSleeping: false };
    case 'dog_hungry':
      return { headX: 44, headY: 8, headW: 39, eyeX: 44, eyeY: 28, eyeW: 34, neckX: 45, neckY: 55, neckW: 35, leftEarX: 21, leftEarY: 34, rightEarX: 67, rightEarY: 34, earSize: 13, tiltDeg: 0, isSleeping: false };
    case 'dog_angry':
      return { headX: 50, headY: 8, headW: 40, eyeX: 50, eyeY: 27, eyeW: 36, neckX: 50, neckY: 55, neckW: 36, leftEarX: 26, leftEarY: 34, rightEarX: 74, rightEarY: 34, earSize: 13, tiltDeg: 0, isSleeping: false };
    case 'dog_playful':
      return { headX: 36, headY: 24, headW: 36, eyeX: 35, eyeY: 41, eyeW: 32, neckX: 38, neckY: 62, neckW: 32, leftEarX: 16, leftEarY: 46, rightEarX: 49, rightEarY: 42, earSize: 12, tiltDeg: -6, isSleeping: false };
    case 'dog_sleep':
      return { headX: 70, headY: 16, headW: 30, eyeX: 73, eyeY: 36, eyeW: 24, neckX: 63, neckY: 58, neckW: 26, leftEarX: 60, leftEarY: 41, rightEarX: 85, rightEarY: 39, earSize: 11, tiltDeg: 6, isSleeping: true };
    case 'cat_happy':
      return { headX: 52, headY: 10, headW: 42, eyeX: 52, eyeY: 30, eyeW: 36, neckX: 50, neckY: 52, neckW: 40, leftEarX: 31, leftEarY: 21, rightEarX: 66, rightEarY: 17, earSize: 12, tiltDeg: -6, isSleeping: false };
    case 'cat_curious':
      return { headX: 48, headY: 12, headW: 42, eyeX: 49, eyeY: 30, eyeW: 35, neckX: 48, neckY: 53, neckW: 38, leftEarX: 25, leftEarY: 24, rightEarX: 61, rightEarY: 16, earSize: 12, tiltDeg: -10, isSleeping: false };
    case 'cat_excited':
      return { headX: 46, headY: 11, headW: 42, eyeX: 46, eyeY: 28, eyeW: 37, neckX: 46, neckY: 49, neckW: 38, leftEarX: 26, leftEarY: 19, rightEarX: 66, rightEarY: 19, earSize: 12, tiltDeg: 0, isSleeping: false };
    case 'cat_hungry':
      return { headX: 51, headY: 11, headW: 44, eyeX: 51, eyeY: 35, eyeW: 37, neckX: 51, neckY: 58, neckW: 40, leftEarX: 28, leftEarY: 22, rightEarX: 74, rightEarY: 22, earSize: 12, tiltDeg: 0, isSleeping: false };
    case 'cat_angry':
      return { headX: 51, headY: 11, headW: 44, eyeX: 51, eyeY: 34, eyeW: 38, neckX: 51, neckY: 58, neckW: 40, leftEarX: 25, leftEarY: 30, rightEarX: 77, rightEarY: 29, earSize: 12, tiltDeg: 0, isSleeping: false };
    case 'cat_sleep':
    default:
      return { headX: 35, headY: 18, headW: 34, eyeX: 36, eyeY: 42, eyeW: 26, neckX: 38, neckY: 64, neckW: 30, leftEarX: 24, leftEarY: 36, rightEarX: 47, rightEarY: 31, earSize: 11, tiltDeg: -8, isSleeping: true };
  }
}

const WearableOverlaySvg: React.FC<{
  id: 'gold_collar' | 'crown' | 'sunglasses' | 'scarf' | 'bowtie' | 'earring';
  className?: string;
}> = ({ id, className = 'w-full h-full' }) => {
  const s = '#4A3326';
  switch (id) {
    case 'gold_collar':
      return (
        <svg viewBox="0 0 110 56" className={className} aria-hidden="true">
          {/* Golden curved collar strap */}
          <path d="M10 14 Q55 38 100 14" fill="none" stroke={s} strokeWidth="14" strokeLinecap="round" />
          <path d="M10 14 Q55 38 100 14" fill="none" stroke="#FFD147" strokeWidth="9" strokeLinecap="round" />
          <path d="M22 19 Q55 36 88 19" fill="none" stroke="#FFF2A8" strokeWidth="2.4" strokeLinecap="round" />
          {/* Little jingle bell hanging at center */}
          <circle cx="55" cy="30" r="3" fill="#E6A91A" stroke={s} strokeWidth="1.8" />
          <circle cx="55" cy="41" r="10.5" fill="#FFD147" stroke={s} strokeWidth="2.8" />
          <path d="M46.5 40 Q55 44 63.5 40" fill="none" stroke="#C98A10" strokeWidth="2" strokeLinecap="round" />
          <circle cx="55" cy="45" r="2.3" fill={s} />
          <circle cx="51" cy="36.5" r="2.4" fill="#FFF7C8" />
        </svg>
      );
    case 'crown':
      return (
        <svg viewBox="0 0 100 68" className={className} aria-hidden="true">
          <path d="M12 56 L16 20 L34 38 L50 10 L66 38 L84 20 L88 56 Z" fill="#FFD147" stroke={s} strokeWidth="3.4" strokeLinejoin="round" />
          <rect x="12" y="50" width="76" height="13" rx="5" fill="#F2B420" stroke={s} strokeWidth="3.2" />
          <circle cx="16" cy="18" r="5" fill="#FFF2A8" stroke={s} strokeWidth="2.4" />
          <circle cx="50" cy="9" r="6" fill="#FF6B8B" stroke={s} strokeWidth="2.4" />
          <circle cx="84" cy="18" r="5" fill="#FFF2A8" stroke={s} strokeWidth="2.4" />
          <circle cx="50" cy="56.5" r="3.6" fill="#5CC8FF" />
        </svg>
      );
    case 'sunglasses':
      return (
        <svg viewBox="0 0 120 46" className={className} aria-hidden="true">
          <path d="M4 16 Q16 8 52 12 L52 30 Q36 42 14 36 Q6 32 4 16 Z" fill="#1F1C22" stroke={s} strokeWidth="3.5" />
          <path d="M116 16 Q104 8 68 12 L68 30 Q84 42 106 36 Q114 32 116 16 Z" fill="#1F1C22" stroke={s} strokeWidth="3.5" />
          <path d="M52 17 Q60 12 68 17" fill="none" stroke={s} strokeWidth="5.5" strokeLinecap="round" />
          <line x1="16" y1="16" x2="26" y2="29" stroke="rgba(255,255,255,0.5)" strokeWidth="3.5" strokeLinecap="round" />
          <line x1="25" y1="14" x2="32" y2="23" stroke="rgba(255,255,255,0.35)" strokeWidth="2.4" strokeLinecap="round" />
          <line x1="80" y1="16" x2="90" y2="29" stroke="rgba(255,255,255,0.5)" strokeWidth="3.5" strokeLinecap="round" />
        </svg>
      );
    case 'scarf':
      return (
        <svg viewBox="0 0 110 64" className={className} aria-hidden="true">
          <path d="M62 24 L82 22 L88 58 Q74 63 60 56 Z" fill="#D63B3B" stroke={s} strokeWidth="3.2" strokeLinejoin="round" />
          <line x1="65" y1="49" x2="84" y2="48" stroke="#FFD147" strokeWidth="3.5" />
          <path d="M10 14 Q55 34 100 14 Q104 26 94 34 Q55 48 16 34 Q6 26 10 14 Z" fill="#EE5253" stroke={s} strokeWidth="3.4" strokeLinejoin="round" />
          <path d="M22 24 Q55 36 88 24" fill="none" stroke="#FF9B9B" strokeWidth="3" strokeLinecap="round" />
        </svg>
      );
    case 'bowtie':
      return (
        <svg viewBox="0 0 88 50" className={className} aria-hidden="true">
          <path d="M40 25 L12 8 Q4 25 12 42 Z" fill="#FF5D80" stroke={s} strokeWidth="3.2" strokeLinejoin="round" />
          <path d="M48 25 L76 8 Q84 25 76 42 Z" fill="#FF5D80" stroke={s} strokeWidth="3.2" strokeLinejoin="round" />
          <path d="M26 20 L17 15" stroke="#FFB3C3" strokeWidth="3" strokeLinecap="round" />
          <path d="M62 20 L71 15" stroke="#FFB3C3" strokeWidth="3" strokeLinecap="round" />
          <rect x="35" y="15" width="18" height="20" rx="7" fill="#D9385C" stroke={s} strokeWidth="3.2" />
          <circle cx="44" cy="25" r="2.6" fill="#FFE07D" />
        </svg>
      );
    case 'earring':
      return (
        <svg viewBox="0 0 36 48" className={className} aria-hidden="true">
          <circle cx="18" cy="14" r="10" fill="none" stroke={s} strokeWidth="6" />
          <circle cx="18" cy="14" r="10" fill="none" stroke="#FFD147" strokeWidth="3.2" />
          <line x1="18" y1="24" x2="18" y2="29" stroke="#E6A91A" strokeWidth="2.8" />
          <polygon points="18,26 28,36 18,46 8,36" fill="#63D9FF" stroke={s} strokeWidth="2.4" strokeLinejoin="round" />
          <polygon points="18,30 23,35 18,39 13,35" fill="#D9F6FF" />
        </svg>
      );
  }
};

interface FloatingHeart {
  id: number;
  x: number;
  y: number;
  size: number;
  emoji: string;
  delay: number;
}

interface PetAvatarPhotoProps {
  petType: PetType;
  mood: PetMood;
  evolutionLevel: number;
  equippedAccessories?: string[];
  isJumping?: boolean;
  isExcited?: boolean;
  feedingPhase?: FeedingPhase;
  showGroundShadow?: boolean;
  className?: string;
  onTap?: () => void;
}

export const PetAvatarSvg: React.FC<PetAvatarPhotoProps> = ({
  petType,
  mood,
  evolutionLevel,
  equippedAccessories = [],
  isJumping = false,
  isExcited = false,
  feedingPhase = 'idle',
  showGroundShadow = true,
  className = 'w-44 h-44',
  onTap,
}) => {
  const isCat = petType === 'cat';
  const pose = resolveBossPose(petType, mood, { isExcited, isJumping, feedingPhase });
  const isSleepPose = pose === 'dog_sleep' || pose === 'cat_sleep';
  const src = `/assets/boss/${pose}.png`;
  const anchor = getAccessoryAnchor(pose);
  const scale = evolutionLevel === 1 ? 0.96 : evolutionLevel === 2 ? 1.0 : 1.04;

  const hasGoldCollar = equippedAccessories.includes('gold_collar');
  const hasEarrings = equippedAccessories.includes('earrings');
  const hasCrown = equippedAccessories.includes('crown');
  const hasSunglasses = equippedAccessories.includes('sunglasses');
  const hasScarf = equippedAccessories.includes('scarf');
  const hasBowtie = equippedAccessories.includes('bowtie');
  const showAutoStageCrown = evolutionLevel === 3 && !isSleepPose && !hasCrown;

  const isSulking = mood === 'sad' && !isExcited && feedingPhase === 'idle';
  const animClass =
    feedingPhase === 'refusing'
      ? 'animate-boss-refuse'
      : feedingPhase === 'chewing'
      ? 'animate-boss-chew'
      : isJumping
      ? 'animate-boss-jump'
      : isExcited
      ? 'animate-boss-excited'
      : isSleepPose
      ? 'animate-breathe-sleep'
      : 'animate-breathe';

  return (
    <div
      className={`relative flex items-end justify-center ${className} ${onTap ? 'cursor-pointer' : ''}`}
      onClick={onTap}
      role={onTap ? 'button' : undefined}
      aria-label={isCat ? 'Boss Mèo' : 'Boss Chó'}
    >
      {/* Royal Aura for Stage 3 (soft glow behind character) */}
      {evolutionLevel === 3 && !isSleepPose && (
        <div
          className="absolute inset-0 rounded-full animate-aura pointer-events-none"
          style={{
            background:
              'radial-gradient(circle, rgba(255,225,105,0.52) 0%, rgba(255,209,71,0.16) 52%, transparent 72%)',
          }}
        />
      )}

      {/* Soft Blurry Oval Ground Contact Shadow directly under paws */}
      {showGroundShadow && (
        <div
          className="pointer-events-none absolute left-1/2 transition-all duration-200"
          style={{
            bottom: isSleepPose ? '2px' : '-2px',
            width: isJumping ? '48%' : isSleepPose ? '88%' : '76%',
            height: isJumping ? '9px' : isSleepPose ? '13px' : '15px',
            borderRadius: '9999px',
            background:
              'radial-gradient(ellipse at center, rgba(74,47,28,0.34) 0%, rgba(74,47,28,0.18) 48%, rgba(74,47,28,0) 76%)',
            transform: `translateX(-50%) scale(${isJumping ? 0.85 : 1})`,
          }}
        />
      )}

      {/* Scale + Animation Wrapper (keeps accessories locked onto Boss during breathe/jump/chew/refuse!) */}
      <div
        className="relative w-full h-full flex items-end justify-center transition-transform duration-500 ease-out"
        style={{
          transform: `scale(${scale})`,
          transformOrigin: 'bottom center',
        }}
      >
        <div
          className={`relative w-full h-full ${animClass}`}
          style={{ transformOrigin: 'bottom center' }}
        >
          {/* Pure transparent PNG Boss sprite — NO frame, NO background, NO rectangular shadow */}
          <img
            src={src}
            alt={isCat ? 'Boss Mèo' : 'Boss Chó'}
            draggable={false}
            className="relative z-10 w-full h-full object-contain object-bottom select-none pointer-events-none"
          />

          {/* Layer 3: Khăn quàng cổ (ngay dưới cằm, rộng 22% ảnh Boss) */}
          {hasScarf && (
            <div
              className="pointer-events-none absolute z-20"
              style={{
                left: isCat ? '65%' : '34%',
                top: '49%',
                width: '22%',
                aspectRatio: '110 / 64',
                transform: `translate(-50%, -50%) rotate(${isCat ? -20 : 15}deg)`,
              }}
            >
              <WearableOverlaySvg id="scarf" />
            </div>
          )}

          {/* Layer 3b: Nơ cổ xinh (ngay dưới cằm, không che miệng, rộng 22% ảnh Boss) */}
          {hasBowtie && (
            <div
              className="pointer-events-none absolute z-20"
              style={{
                left: isCat ? '65%' : '34%',
                top: `${hasScarf ? 51 : 49}%`,
                width: '22%',
                aspectRatio: '88 / 50',
                transform: `translate(-50%, -50%) rotate(${isCat ? -20 : 15}deg)`,
              }}
            >
              <WearableOverlaySvg id="bowtie" />
            </div>
          )}

          {/* Layer 4: Kính râm (across eyes, hidden while eyes are closed sleeping) */}
          {hasSunglasses && !anchor.isSleeping && (
            <div
              className="pointer-events-none absolute z-20"
              style={{
                left: `${anchor.eyeX}%`,
                top: `${anchor.eyeY}%`,
                width: `${anchor.eyeW}%`,
                aspectRatio: '120 / 46',
                transform: `translate(-50%, -35%) rotate(${anchor.tiltDeg}deg)`,
              }}
            >
              <WearableOverlaySvg id="sunglasses" />
            </div>
          )}

          {/* Layer 4b: Vòng cổ vàng (curved around neck with dangling golden bell) */}
          {hasGoldCollar && (
            <div
              className="pointer-events-none absolute z-20"
              style={{
                left: `${anchor.neckX}%`,
                top: `${anchor.neckY + (hasScarf ? 3 : 0)}%`,
                width: `${anchor.neckW * 0.98}%`,
                aspectRatio: '110 / 56',
                transform: `translate(-50%, -26%) rotate(${anchor.tiltDeg}deg)`,
              }}
            >
              <WearableOverlaySvg id="gold_collar" />
            </div>
          )}

          {/* Layer 5: Khuyên tai (pair of sparkling golden hoops on both ears) */}
          {hasEarrings && (
            <>
              <div
                className="pointer-events-none absolute z-30"
                style={{
                  left: `${anchor.leftEarX}%`,
                  top: `${anchor.leftEarY}%`,
                  width: `${anchor.earSize}%`,
                  aspectRatio: '36 / 48',
                  transform: `translate(-50%, -18%) rotate(${anchor.tiltDeg - 8}deg)`,
                }}
              >
                <WearableOverlaySvg id="earring" />
              </div>
              <div
                className="pointer-events-none absolute z-30"
                style={{
                  left: `${anchor.rightEarX}%`,
                  top: `${anchor.rightEarY}%`,
                  width: `${anchor.earSize}%`,
                  aspectRatio: '36 / 48',
                  transform: `translate(-50%, -18%) rotate(${anchor.tiltDeg + 8}deg)`,
                }}
              >
                <WearableOverlaySvg id="earring" />
              </div>
            </>
          )}

          {/* Layer 5b: Vương miện vàng (on top of head) */}
          {(hasCrown || showAutoStageCrown) && (
            <div
              className="pointer-events-none absolute z-30"
              style={{
                left: `${anchor.headX}%`,
                top: `${anchor.headY}%`,
                width: `${anchor.headW * 0.78}%`,
                aspectRatio: '100 / 68',
                transform: `translate(-50%, -78%) rotate(${anchor.tiltDeg}deg)`,
              }}
            >
              <WearableOverlaySvg id="crown" />
            </div>
          )}
        </div>
      </div>

      {/* Mood Overlay Indicators */}
      {isSulking && (
        <span
          className="absolute top-1 right-0 z-30 text-xl pointer-events-none select-none"
          aria-hidden="true"
        >
          💢
        </span>
      )}
      {mood === 'hungry' && !isExcited && feedingPhase === 'idle' && (
        <span
          className="absolute top-2 left-0 z-30 text-lg pointer-events-none select-none"
          aria-hidden="true"
        >
          🍽️
        </span>
      )}
      {isSleepPose && (
        <div className="pointer-events-none absolute -top-3 right-1 z-30 text-[#5b7db1] font-extrabold select-none">
          <span className="inline-block text-base animate-zzz">Z</span>
          <span className="inline-block text-xs animate-zzz" style={{ animationDelay: '0.6s' }}>
            z
          </span>
          <span className="inline-block text-[10px] animate-zzz" style={{ animationDelay: '1.2s' }}>
            z
          </span>
        </div>
      )}
    </div>
  );
};

interface BossRoomProps {
  petType: PetType;
  mood: PetMood;
  evolutionLevel: number;
  fullness: number;
  foodCount: number;
  ownedGearCount: number;
  equippedAccessories: string[];
  activeDecor: string[];
  speechText: string;
  isSleeping: boolean;
  excitedTrigger: number;
  feedingPhase: FeedingPhase;
  feedingItem: FoodItem | null;
  onOpenFoodBag: () => void;
  onOpenWardrobe: () => void;
  onToggleSleep: () => void;
  onPetTap: () => void;
  compact?: boolean;
}

export const BossRoom: React.FC<BossRoomProps> = ({
  petType,
  mood,
  evolutionLevel,
  fullness,
  foodCount,
  ownedGearCount,
  equippedAccessories,
  activeDecor,
  speechText,
  isSleeping,
  excitedTrigger,
  feedingPhase,
  feedingItem,
  onOpenFoodBag,
  onOpenWardrobe,
  onToggleSleep,
  onPetTap,
  compact = false,
}) => {
  const [isJumping, setIsJumping] = useState(false);
  const [isExcited, setIsExcited] = useState(false);
  const [hearts, setHearts] = useState<FloatingHeart[]>([]);
  const hasDecor = (id: string) => activeDecor.includes(id);

  const spawnBurst = (emojiList: string[] = ['💖', '💗', '✨']) => {
    const now = Date.now();
    const burst: FloatingHeart[] = emojiList.map((emoji, i) => ({
      id: now + i,
      x: (isSleeping ? 28 : 54) + i * 8 + (Math.random() * 4 - 2),
      y: isSleeping ? 46 : 36 + (Math.random() * 6 - 3),
      size: i === 1 ? 24 : 18,
      emoji,
      delay: i * 90,
    }));
    setHearts((prev) => [...prev.slice(-6), ...burst]);
    setTimeout(() => {
      setHearts((prev) => prev.filter((h) => !burst.some((b) => b.id === h.id)));
    }, 1050);
  };

  useEffect(() => {
    if (excitedTrigger <= 0) return;
    setIsExcited(true);
    spawnBurst(['✨', '💖', '🎉']);
    const t = setTimeout(() => setIsExcited(false), 1550);
    return () => clearTimeout(t);
  }, [excitedTrigger]);

  const handleTapPet = () => {
    setIsJumping(false);
    requestAnimationFrame(() => setIsJumping(true));
    spawnBurst(['💖', '💕', '💗']);
    setTimeout(() => setIsJumping(false), 540);
    onPetTap();
  };

  const isSleepPose = mood === 'sleepy' && !isExcited && feedingPhase === 'idle';
  const hasFoodInBowl = fullness >= 30 || feedingPhase === 'chewing';
  const equippedLabels = ACCESSORY_ITEMS.filter((a) => equippedAccessories.includes(a.id));

  return (
    <div
      className={`relative w-full ${
        compact ? 'h-[296px] sm:h-[364px]' : 'h-[324px] sm:h-[380px]'
      } rounded-[28px] overflow-hidden border-[3px] border-[#f2c89c] bg-[#fff5e4] shadow-[0_8px_24px_rgba(217,119,36,0.12)] select-none`}
    >
      {/* Seamless full-width wall & wood floor backdrop */}
      <svg
        viewBox="0 0 600 360"
        preserveAspectRatio="xMidYMax slice"
        className="absolute inset-0 w-full h-full pointer-events-none"
      >
        <defs>
          <pattern id="bgWallStripes" width="36" height="36" patternUnits="userSpaceOnUse">
            <rect width="36" height="36" fill={isSleeping ? '#E6E2F0' : '#FFF4E2'} />
            <rect x="0" y="0" width="18" height="36" fill={isSleeping ? '#DDD8EC' : '#FFEDD4'} opacity="0.65" />
          </pattern>
          <linearGradient id="bgFloorGrad" x1="0%" y1="0%" x2="0%" y2="100%">
            <stop offset="0%" stopColor={isSleeping ? '#A98E76' : '#E8BC88'} />
            <stop offset="100%" stopColor={isSleeping ? '#8A7059' : '#D0975D'} />
          </linearGradient>
        </defs>
        <rect x="0" y="0" width="600" height="242" fill="url(#bgWallStripes)" />
        <rect x="0" y="216" width="600" height="26" fill={isSleeping ? '#CFC8DC' : '#FFE4BF'} />
        <line x1="0" y1="216" x2="600" y2="216" stroke={isSleeping ? '#9F96B0' : '#E4B883'} strokeWidth="3" />
        <line x1="0" y1="242" x2="600" y2="242" stroke="#9B6E47" strokeWidth="2.5" />
        <rect x="0" y="242" width="600" height="118" fill="url(#bgFloorGrad)" />
        <g stroke="#9B6E47" strokeWidth="1.5" strokeOpacity="0.40">
          <line x1="0" y1="274" x2="600" y2="274" />
          <line x1="0" y1="308" x2="600" y2="308" />
          <line x1="0" y1="342" x2="600" y2="342" />
        </g>
        {isSleeping && <rect x="0" y="0" width="600" height="360" fill="#1F2442" opacity="0.16" />}
      </svg>

      {/* Pixel-locked 600x360 center stage */}
      <div className="absolute bottom-0 left-1/2 -translate-x-1/2 h-full aspect-[600/360] pointer-events-none">
        <svg viewBox="0 0 600 360" className="absolute inset-0 w-full h-full">
          <defs>
            <linearGradient id="skyGrad" x1="0%" y1="0%" x2="0%" y2="100%">
              <stop offset="0%" stopColor={isSleeping ? '#2E3A6B' : '#9EDBFF'} />
              <stop offset="100%" stopColor={isSleeping ? '#546199' : '#DEF4FF'} />
            </linearGradient>
            <radialGradient id="petShadowGrad" cx="50%" cy="50%" r="50%">
              <stop offset="0%" stopColor="#4A2F1C" stopOpacity="0.32" />
              <stop offset="60%" stopColor="#4A2F1C" stopOpacity="0.14" />
              <stop offset="100%" stopColor="#4A2F1C" stopOpacity="0" />
            </radialGradient>
            <radialGradient id="lampGlowGrad" cx="50%" cy="50%" r="50%">
              <stop offset="0%" stopColor="#FFE675" stopOpacity={isSleeping ? '0.62' : '0.35'} />
              <stop offset="100%" stopColor="#FFE675" stopOpacity="0" />
            </radialGradient>
          </defs>

          {/* Wood plank vertical seams */}
          <g stroke="#9B6E47" strokeWidth="1.5" strokeOpacity="0.36">
            <line x1="120" y1="242" x2="96" y2="274" />
            <line x1="290" y1="242" x2="298" y2="274" />
            <line x1="468" y1="242" x2="486" y2="274" />
            <line x1="210" y1="274" x2="195" y2="308" />
            <line x1="418" y1="274" x2="432" y2="308" />
            <line x1="150" y1="308" x2="132" y2="342" />
            <line x1="362" y1="308" x2="372" y2="342" />
          </g>

          {/* Bookshelf on right wall */}
          <g transform="translate(384, 134)">
            <path d="M12 8 L12 20 L24 8 Z" fill="#A06B3E" />
            <path d="M104 8 L104 20 L92 8 Z" fill="#A06B3E" />
            <rect x="0" y="0" width="116" height="9" rx="4" fill="#C9925B" stroke="#7A4F2C" strokeWidth="1.8" />
            <rect x="12" y="-34" width="13" height="34" rx="2" fill="#FF8647" stroke="#8E4721" strokeWidth="1.4" />
            <rect x="27" y="-28" width="11" height="28" rx="2" fill="#2EC49A" stroke="#1A6E57" strokeWidth="1.4" />
            <rect x="40" y="-32" width="12" height="32" rx="2" fill="#FFD147" stroke="#9C6100" strokeWidth="1.4" />
            <rect x="54" y="-24" width="11" height="24" rx="2" fill="#89B4FA" stroke="#365A99" strokeWidth="1.4" transform="rotate(8 59 0)" />
            <rect x="82" y="-14" width="18" height="14" rx="3" fill="#E88B68" stroke="#8E4721" strokeWidth="1.3" />
            <ellipse cx="91" cy="-19" rx="9" ry="7" fill="#32C89D" stroke="#1A6E57" strokeWidth="1.2" />
            <ellipse cx="85" cy="-17" rx="5" ry="5" fill="#4DD9B1" />
            <ellipse cx="97" cy="-17" rx="5" ry="5" fill="#25A882" />
          </g>

          {/* Framed Window with Mint Curtains */}
          <g transform="translate(96, 42)">
            {!isSleeping && (
              <polygon points="6,108 100,108 188,266 36,266" fill="#FFF7C2" opacity="0.22" />
            )}
            <rect x="-5" y="-5" width="112" height="110" rx="13" fill="#D59A62" stroke="#7A4F2C" strokeWidth="2.4" />
            <rect x="0" y="0" width="102" height="100" rx="9" fill="url(#skyGrad)" />
            {isSleeping ? (
              <g>
                <circle cx="74" cy="25" r="12" fill="#FFE680" />
                <circle cx="80" cy="21" r="10.5" fill="#2E3A6B" />
                <circle cx="24" cy="22" r="2.2" fill="#FFF4B8" />
                <circle cx="42" cy="38" r="1.8" fill="#FFF4B8" />
              </g>
            ) : (
              <g>
                <circle cx="72" cy="25" r="12" fill="#FFD952" />
                <g fill="#FFFFFF" opacity="0.92">
                  <ellipse cx="32" cy="33" rx="16" ry="8.5" />
                  <ellipse cx="20" cy="37" rx="10" ry="6.5" />
                  <ellipse cx="44" cy="37" rx="9.5" ry="6" />
                </g>
              </g>
            )}
            <line x1="51" y1="0" x2="51" y2="100" stroke="#D59A62" strokeWidth="4.5" />
            <line x1="0" y1="50" x2="102" y2="50" stroke="#D59A62" strokeWidth="4.5" />
            <path d="M-7 -7 Q18 24 6 112 L-15 112 L-15 -7 Z" fill="#63D2B2" stroke="#2D8B70" strokeWidth="2" />
            <path d="M109 -7 Q84 24 96 112 L117 112 L117 -7 Z" fill="#63D2B2" stroke="#2D8B70" strokeWidth="2" />
            <rect x="-20" y="-11" width="142" height="7" rx="3.5" fill="#9E6A3E" />
          </g>

          {/* Decor Slot 1: Tranh thư pháp "学" (fixed wall position between window & bookshelf) */}
          {hasDecor('calligraphy') && (
            <g transform="translate(278, 60)">
              <rect x="-4" y="-3" width="56" height="6" rx="3" fill="#B97E4B" stroke="#7A4F2C" strokeWidth="1.6" />
              <rect x="0" y="3" width="48" height="62" rx="3" fill="#FFFDF5" stroke="#7A4F2C" strokeWidth="2.4" />
              <rect x="-4" y="63" width="56" height="6" rx="3" fill="#B97E4B" stroke="#7A4F2C" strokeWidth="1.6" />
              <text x="24" y="42" textAnchor="middle" fill="#3A2618" fontSize="28" fontWeight="bold">学</text>
              <text x="24" y="57" textAnchor="middle" fill="#8A6A52" fontSize="9.5" fontWeight="bold">Học</text>
            </g>
          )}

          {/* Decor Slot 2: Đèn lồng đỏ (fixed hanging ceiling top-right) */}
          {hasDecor('lantern') && (
            <g className="animate-sway" style={{ transformOrigin: '506px 0px' }}>
              <line x1="506" y1="0" x2="506" y2="36" stroke="#7A4B2A" strokeWidth="3.5" />
              <ellipse cx="506" cy="60" rx="26" ry="21" fill="#EE5253" stroke="#8C2626" strokeWidth="2.2" />
              <rect x="494" y="35" width="24" height="6.5" rx="2" fill="#FFD147" stroke="#8C5810" strokeWidth="1.3" />
              <rect x="494" y="79" width="24" height="6.5" rx="2" fill="#FFD147" stroke="#8C5810" strokeWidth="1.3" />
              <line x1="506" y1="85.5" x2="506" y2="112" stroke="#FFD147" strokeWidth="3.5" strokeLinecap="round" />
              <text x="506" y="67" textAnchor="middle" fill="#FFE793" fontSize="17" fontWeight="bold">福</text>
            </g>
          )}

          {/* Decor Slot 3: Chậu cây xanh (cao ~80% chiều cao Boss = ~121px, đặt trên sàn góc trái, không bị che) */}
          {hasDecor('plant') && (
            <g transform="translate(56, 266)">
              <ellipse cx="0" cy="4" rx="28" ry="8" fill="url(#petShadowGrad)" />
              <ellipse cx="-20" cy="-76" rx="17" ry="34" fill="#2EC49A" stroke="#1E7B61" strokeWidth="2.2" transform="rotate(-24 -20 -76)" />
              <ellipse cx="20" cy="-72" rx="16" ry="30" fill="#26AD87" stroke="#1E7B61" strokeWidth="2.2" transform="rotate(24 20 -72)" />
              <ellipse cx="0" cy="-86" rx="19" ry="38" fill="#46D6AE" stroke="#1E7B61" strokeWidth="2.2" />
              <path d="M-24 -44 L24 -44 L18 4 L-18 4 Z" fill="#FF8647" stroke="#8E4721" strokeWidth="2.4" />
              <rect x="-28" y="-52" width="56" height="11" rx="5" fill="#FF9E6B" stroke="#8E4721" strokeWidth="2.2" />
            </g>
          )}

          {/* Decor Slot 4: Đèn ngủ ấm áp (fixed bedside stool right next to Boss's bed) */}
          {hasDecor('night_lamp') && (
            <g transform="translate(292, 244)">
              <circle cx="0" cy="-22" r="46" fill="url(#lampGlowGrad)" />
              <ellipse cx="0" cy="18" rx="20" ry="6" fill="url(#petShadowGrad)" />
              {/* Small bedside wooden stool */}
              <rect x="-15" y="-2" width="30" height="5" rx="2" fill="#C9925B" stroke="#7A4F2C" strokeWidth="1.6" />
              <line x1="-10" y1="3" x2="-12" y2="18" stroke="#7A4F2C" strokeWidth="2.6" strokeLinecap="round" />
              <line x1="10" y1="3" x2="12" y2="18" stroke="#7A4F2C" strokeWidth="2.6" strokeLinecap="round" />
              {/* Cozy table lamp */}
              <rect x="-3" y="-14" width="6" height="12" rx="2" fill="#B97E4B" stroke="#7A4F2C" strokeWidth="1.5" />
              <path d="M-12 -32 L12 -32 L16 -14 L-16 -14 Z" fill="#FFE999" stroke="#C98B20" strokeWidth="2" strokeLinejoin="round" />
              <line x1="-14" y1="-22" x2="14" y2="-22" stroke="#F2C138" strokeWidth="1.8" />
            </g>
          )}

          {/* Oversized Plush Boss Pet Bed — BACK LAYER (1.4x Boss width = 188px, Boss lies snugly inside!) */}
          <g transform="translate(186, 276)">
            <ellipse cx="0" cy="34" rx="102" ry="20" fill="url(#petShadowGrad)" />
            <ellipse cx="0" cy="-4" rx="94" ry="38" fill="#F29463" stroke="#9B512B" strokeWidth="2.8" />
            <ellipse cx="0" cy="0" rx="78" ry="27" fill="#FFF4DE" stroke="#E4B883" strokeWidth="2.2" />
            <ellipse cx="0" cy="3" rx="64" ry="19" fill="#FFE6C2" opacity="0.88" />
            <path d="M-42 -6 Q0 8 42 -6" fill="none" stroke="#E8BA84" strokeWidth="1.6" strokeDasharray="5 4" />
          </g>

          {/* Decor Slot 5: Bóng đồ chơi (right beside Boss's bed on the floor!) */}
          {hasDecor('toy_ball') && (
            <g transform="translate(284, 312)">
              <ellipse cx="0" cy="14" rx="16" ry="5" fill="url(#petShadowGrad)" />
              <circle cx="0" cy="0" r="14" fill="#FF8647" stroke="#6B3D24" strokeWidth="2.2" />
              <path d="M-12 -5 Q0 5 12 -5" fill="none" stroke="#FFD147" strokeWidth="3.8" />
              <path d="M-12 6 Q0 -4 12 6" fill="none" stroke="#FFF8EE" strokeWidth="3" />
              <circle cx="0" cy="0" r="14" fill="none" stroke="#6B3D24" strokeWidth="2.2" />
            </g>
          )}

          {/* Decor Slot 6: Cozy Rug in center-right (upgraded to plush pink rug when bought) */}
          {hasDecor('rug') ? (
            <g>
              <ellipse cx="372" cy="312" rx="108" ry="27" fill="#FFFDF8" stroke="#F0A8B8" strokeWidth="3.5" />
              <ellipse cx="372" cy="312" rx="86" ry="20" fill="#FFE6EE" stroke="#F5C0CF" strokeWidth="2" strokeDasharray="8 6" />
            </g>
          ) : (
            <g>
              <ellipse cx="372" cy="312" rx="98" ry="24" fill="#FFE1B8" stroke="#E0A96E" strokeWidth="2.8" />
              <ellipse cx="372" cy="312" rx="74" ry="17" fill="#FFF2DC" />
            </g>
          )}

          {/* Food Bowl right beside Boss (rộng ~45% chiều rộng Boss = 70px, thấy rõ thức ăn bên trong) */}
          <g transform="translate(502, 298)">
            <ellipse cx="0" cy="21" rx="40" ry="10" fill="url(#petShadowGrad)" />
            <path d="M-35 0 Q-32 24 0 24 Q32 24 35 0 Z" fill="#2EC49A" stroke="#1A6E57" strokeWidth="2.6" />
            <ellipse
              cx="0"
              cy="0"
              rx="35"
              ry="11"
              fill={hasFoodInBowl ? '#6DE0BE' : '#DDF7EF'}
              stroke="#1A6E57"
              strokeWidth="2.6"
            />
            <ellipse cx="0" cy="0" rx="26" ry="7" fill={hasFoodInBowl ? '#7A4728' : '#BDECE0'} opacity="0.95" />
            {hasFoodInBowl ? (
              <g>
                <ellipse cx="0" cy="-3" rx="23" ry="8" fill="#9C5E34" />
                <circle cx="-13" cy="-5" r="4.8" fill="#D98B43" stroke="#6B3D24" strokeWidth="1.2" />
                <circle cx="-4" cy="-9" r="5.2" fill="#E8A258" stroke="#6B3D24" strokeWidth="1.2" />
                <circle cx="6" cy="-8" r="5" fill="#D47E35" stroke="#6B3D24" strokeWidth="1.2" />
                <circle cx="14" cy="-4" r="4.5" fill="#E8A258" stroke="#6B3D24" strokeWidth="1.2" />
                <circle cx="0" cy="-3" r="4.6" fill="#F2B86B" stroke="#6B3D24" strokeWidth="1.2" />
                <circle cx="-8" cy="-1" r="4.2" fill="#C97932" stroke="#6B3D24" strokeWidth="1.2" />
                <circle cx="9" cy="-1" r="4.2" fill="#C97932" stroke="#6B3D24" strokeWidth="1.2" />
              </g>
            ) : (
              <text x="0" y="16" textAnchor="middle" fill="#FFFFFF" fontSize="9.5" fontWeight="bold">
                ĐÓI
              </text>
            )}
          </g>

          {isSleeping && <rect x="0" y="0" width="600" height="360" fill="#1F2442" opacity="0.16" />}
        </svg>

        {/* Dropping / Chewing Food Animation directly above Food Bowl (x=502 -> 83.6%) */}
        {(feedingPhase === 'dropping' || feedingPhase === 'chewing') && feedingItem && (
          <div
            className={`pointer-events-none absolute z-30 ${
              feedingPhase === 'dropping' ? 'animate-food-drop' : ''
            }`}
            style={{
              left: '83.6%',
              bottom: '18%',
              transform: feedingPhase === 'chewing' ? 'translate(-50%, 4px) scale(0.72)' : undefined,
            }}
          >
            <ShopItemSvg id={feedingItem.id} className="w-11 h-11 sm:w-12 sm:h-12 drop-shadow-md" />
          </div>
        )}

        {/* Transparent PNG Boss + Anatomical Accessories: sits ON rug (awake) or snugly INSIDE oversized bed (asleep) */}
        <div
          className="absolute z-20 pointer-events-auto transition-all duration-700 ease-in-out flex items-end justify-center"
          style={
            isSleepPose
              ? {
                  left: '31%',
                  bottom: '18.5%',
                  width: '22.4%',
                  height: '25%',
                  transform: 'translateX(-50%)',
                }
              : {
                  left: '62%',
                  bottom: '11.5%',
                  width: '26%',
                  height: '42%',
                  transform: 'translateX(-50%)',
                }
          }
        >
          <PetAvatarSvg
            petType={petType}
            mood={mood}
            evolutionLevel={evolutionLevel}
            equippedAccessories={equippedAccessories}
            isJumping={isJumping}
            isExcited={isExcited}
            feedingPhase={feedingPhase}
            showGroundShadow={!isSleepPose}
            onTap={handleTapPet}
            className="w-full h-full"
          />
        </div>

        {/* Bed FRONT RIM overlay (z-25): covers Boss's lower paws when sleeping! */}
        <svg viewBox="0 0 600 360" className="absolute inset-0 w-full h-full z-[25] pointer-events-none">
          <g transform="translate(186, 276)">
            <path
              d="M-94 0 Q-90 36 0 36 Q90 36 94 0 Q76 21 0 21 Q-76 21 -94 0 Z"
              fill="#FF9E6B"
              stroke="#9B512B"
              strokeWidth="2.6"
            />
            <circle cx="0" cy="28" r="4" fill="#FFF3DC" opacity="0.95" />
            <circle cx="-7" cy="24.5" r="2" fill="#FFF3DC" opacity="0.95" />
            <circle cx="7" cy="24.5" r="2" fill="#FFF3DC" opacity="0.95" />
          </g>
        </svg>
      </div>

      {/* Speech Bubble floating near top center */}
      <div className="absolute top-3 left-1/2 -translate-x-1/2 z-30 w-[calc(100%-108px)] max-w-[270px] pointer-events-none flex justify-center">
        <div className="bg-white/95 border-2 border-[#f2c89c] rounded-2xl px-3 py-1.5 shadow-sm text-center">
          <p className="text-xs sm:text-[13px] font-semibold text-[#3a2618] leading-snug">
            {speechText}
          </p>
        </div>
      </div>

      {/* Sleep / Wake button (top right) */}
      <button
        type="button"
        onClick={onToggleSleep}
        aria-label={isSleeping ? 'Đánh thức Boss' : 'Cho Boss ngủ'}
        title={isSleeping ? 'Đánh thức Boss' : 'Cho Boss ngủ'}
        className="absolute top-3 right-3 z-30 w-10 h-10 rounded-full bg-white/92 hover:bg-white border-2 border-[#f2c89c] flex items-center justify-center text-[#5a3b26] shadow-sm transition-transform active:scale-95"
      >
        {isSleeping ? <Sun className="w-4 h-4 text-[#e39a19]" /> : <Moon className="w-4 h-4 text-[#5b7db1]" />}
      </button>

      {/* Equipped Accessories compact indicator (top left) */}
      {equippedLabels.length > 0 && (
        <div
          className="hidden sm:flex absolute top-3 left-3 z-30 items-center gap-1 bg-white/90 border-2 border-[#f2c89c] rounded-xl px-2 py-1 shadow-sm"
          title="Phụ kiện Boss đang mặc"
        >
          {equippedLabels.map((item) => (
            <span key={item.id} className="text-sm leading-none" title={item.name}>
              {item.emoji}
            </span>
          ))}
        </div>
      )}

      {/* Room Action Bar (bottom left): "Cho ăn" + "Tủ đồ" */}
      <div className="absolute bottom-3 left-3 z-30 flex items-center gap-2">
        <button
          type="button"
          onClick={onOpenFoodBag}
          className="btn-game min-h-[40px] px-3 rounded-2xl bg-[#2ec49a] hover:bg-[#27b58d] border-b-[4px] border-[#1d9473] text-white text-xs sm:text-sm font-bold flex items-center gap-1.5 shadow-md whitespace-nowrap"
        >
          <Utensils className="w-3.5 h-3.5" />
          <span>Cho ăn</span>
          <span className="bg-white/25 px-1.5 py-0.5 rounded-lg text-[11px] tabular-nums">
            {foodCount}
          </span>
        </button>
        <button
          type="button"
          onClick={onOpenWardrobe}
          className="btn-game min-h-[40px] px-3 rounded-2xl bg-[#ff8647] hover:bg-[#f57636] border-b-[4px] border-[#d65a1f] text-white text-xs sm:text-sm font-bold flex items-center gap-1.5 shadow-md whitespace-nowrap"
        >
          <Shirt className="w-3.5 h-3.5" />
          <span>Tủ đồ</span>
          <span className="bg-white/25 px-1.5 py-0.5 rounded-lg text-[11px] tabular-nums">
            {ownedGearCount}
          </span>
        </button>
      </div>

      {/* Floating Hearts / Sparkles */}
      {hearts.map((heart) => (
        <span
          key={heart.id}
          className="pointer-events-none absolute z-30 animate-heart-float select-none"
          style={{
            left: `${heart.x}%`,
            top: `${heart.y}%`,
            fontSize: `${heart.size}px`,
            animationDelay: `${heart.delay}ms`,
          }}
        >
          {heart.emoji}
        </span>
      ))}
    </div>
  );
};
