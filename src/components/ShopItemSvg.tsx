import React from 'react';

interface ShopItemSvgProps {
  id: string;
  className?: string;
}

export const ShopItemSvg: React.FC<ShopItemSvgProps> = ({ id, className = 'w-16 h-16' }) => {
  const stroke = '#4A3326';

  switch (id) {
    case 'dry_food':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <ellipse cx="40" cy="64" rx="26" ry="7" fill="rgba(74,51,38,0.14)" />
          <path d="M16 44 Q18 62 40 62 Q62 62 64 44 Z" fill="#FF8647" stroke={stroke} strokeWidth="2.8" />
          <ellipse cx="40" cy="44" rx="24" ry="8.5" fill="#FFB26B" stroke={stroke} strokeWidth="2.6" />
          {/* Crunchy kibble pellets */}
          <circle cx="29" cy="41" r="5" fill="#8C5027" stroke={stroke} strokeWidth="1.7" />
          <circle cx="38" cy="36" r="5.2" fill="#A86231" stroke={stroke} strokeWidth="1.7" />
          <circle cx="48" cy="38" r="5" fill="#7D431E" stroke={stroke} strokeWidth="1.7" />
          <circle cx="44" cy="44" r="4.5" fill="#B56E38" stroke={stroke} strokeWidth="1.6" />
          <circle cx="34" cy="44" r="4.5" fill="#7D431E" stroke={stroke} strokeWidth="1.6" />
          <circle cx="54" cy="42" r="4.2" fill="#9E592B" stroke={stroke} strokeWidth="1.6" />
          {/* Little paw print on bowl */}
          <circle cx="40" cy="54" r="3" fill="#FFF3DC" />
          <circle cx="35.5" cy="51" r="1.4" fill="#FFF3DC" />
          <circle cx="44.5" cy="51" r="1.4" fill="#FFF3DC" />
        </svg>
      );
    case 'salmon_bone':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <ellipse cx="40" cy="65" rx="26" ry="6" fill="rgba(74,51,38,0.12)" />
          {/* Fresh salmon fillet */}
          <g transform="rotate(-12 40 30)">
            <path d="M16 32 Q34 12 62 24 L66 36 Q38 46 16 32 Z" fill="#FF8C6B" stroke={stroke} strokeWidth="2.6" strokeLinejoin="round" />
            <path d="M26 29 Q32 22 36 33" fill="none" stroke="#FFE1D6" strokeWidth="2.8" strokeLinecap="round" />
            <path d="M38 26 Q44 19 48 31" fill="none" stroke="#FFE1D6" strokeWidth="2.8" strokeLinecap="round" />
            <path d="M50 24 Q55 20 58 29" fill="none" stroke="#FFE1D6" strokeWidth="2.8" strokeLinecap="round" />
          </g>
          {/* Cute chew bone */}
          <g transform="translate(0, 12)">
            <rect x="24" y="36" width="32" height="12" rx="4" fill="#FFF7E8" stroke={stroke} strokeWidth="2.4" />
            <circle cx="22" cy="36" r="6" fill="#FFF7E8" stroke={stroke} strokeWidth="2.4" />
            <circle cx="22" cy="48" r="6" fill="#FFF7E8" stroke={stroke} strokeWidth="2.4" />
            <circle cx="58" cy="36" r="6" fill="#FFF7E8" stroke={stroke} strokeWidth="2.4" />
            <circle cx="58" cy="48" r="6" fill="#FFF7E8" stroke={stroke} strokeWidth="2.4" />
            <rect x="22" y="37.5" width="36" height="9" fill="#FFF7E8" />
          </g>
        </svg>
      );
    case 'chicken_pate':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <ellipse cx="40" cy="66" rx="24" ry="6" fill="rgba(74,51,38,0.14)" />
          {/* Tin can body */}
          <path d="M18 32 L18 56 Q40 65 62 56 L62 32 Z" fill="#F29F3D" stroke={stroke} strokeWidth="2.8" strokeLinejoin="round" />
          <path d="M18 39 L18 51 Q40 59 62 51 L62 39 Q40 47 18 39 Z" fill="#FFF5E2" stroke={stroke} strokeWidth="2" />
          {/* Heart/chicken emblem on label */}
          <text x="40" y="51" textAnchor="middle" fill="#D65A1F" fontSize="11" fontWeight="bold">PATE</text>
          {/* Open tin rim + yummy pate */}
          <ellipse cx="40" cy="32" rx="22" ry="9" fill="#D9D9D9" stroke={stroke} strokeWidth="2.6" />
          <ellipse cx="40" cy="32" rx="18" ry="6.8" fill="#C97F52" />
          <circle cx="34" cy="31" r="2.2" fill="#E39D6F" />
          <circle cx="46" cy="32" r="2" fill="#E39D6F" />
          {/* Popped metal lid */}
          <path d="M22 25 Q30 6 54 12 L52 24" fill="#ECECEC" stroke={stroke} strokeWidth="2.2" strokeLinejoin="round" />
          <circle cx="52" cy="18" r="2.5" fill="#B5B5B5" stroke={stroke} strokeWidth="1.4" />
        </svg>
      );
    case 'creamy_treat':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <ellipse cx="40" cy="68" rx="20" ry="5" fill="rgba(74,51,38,0.12)" />
          <g transform="rotate(20 40 40)">
            {/* Creamy lickable treat sachet */}
            <rect x="28" y="18" width="24" height="46" rx="4" fill="#FF7997" stroke={stroke} strokeWidth="2.6" />
            <rect x="31" y="28" width="18" height="24" rx="3" fill="#FFF6EA" />
            <text x="40" y="43" textAnchor="middle" fill="#E04367" fontSize="9.5" fontWeight="bold">SUP</text>
            {/* Crimped ends */}
            <line x1="28" y1="60" x2="52" y2="60" stroke={stroke} strokeWidth="2" />
            <path d="M28 18 L52 18 L48 11 Q40 8 32 11 Z" fill="#FFF2DC" stroke={stroke} strokeWidth="2.4" />
            {/* Creamy swirl drop on top */}
            <path d="M40 10 Q36 3 43 2 Q48 6 40 10 Z" fill="#FFE7BA" stroke={stroke} strokeWidth="1.8" />
          </g>
          {/* Sparkles for mood boost! */}
          <text x="16" y="28" fontSize="14">✨</text>
          <text x="58" y="54" fontSize="12">💖</text>
        </svg>
      );
    case 'gold_collar':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <ellipse cx="40" cy="64" rx="22" ry="5" fill="rgba(74,51,38,0.12)" />
          {/* Golden collar band */}
          <ellipse cx="40" cy="36" rx="26" ry="12" fill="none" stroke="#B87D14" strokeWidth="9" />
          <ellipse cx="40" cy="36" rx="26" ry="12" fill="none" stroke="#FFD147" strokeWidth="5.5" />
          <ellipse cx="40" cy="36" rx="26" ry="12" fill="none" stroke={stroke} strokeWidth="1.8" />
          {/* Inner highlight */}
          <path d="M22 42 Q40 50 58 42" fill="none" stroke="#FFF2A8" strokeWidth="2.2" strokeLinecap="round" />
          {/* Clasp ring */}
          <circle cx="40" cy="48" r="3.6" fill="#E6A91A" stroke={stroke} strokeWidth="1.8" />
          {/* Golden jingle bell */}
          <circle cx="40" cy="58" r="9.5" fill="#FFD147" stroke={stroke} strokeWidth="2.6" />
          <path d="M32 57 Q40 61 48 57" fill="none" stroke="#C98A10" strokeWidth="2" strokeLinecap="round" />
          <circle cx="40" cy="61.5" r="2.2" fill={stroke} />
          <circle cx="36.5" cy="53.5" r="2.2" fill="#FFF7C8" />
        </svg>
      );
    case 'bowtie':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <path d="M38 40 L16 24 Q10 40 16 56 Z" fill="#FF6B8B" stroke={stroke} strokeWidth="2.8" strokeLinejoin="round" />
          <path d="M42 40 L64 24 Q70 40 64 56 Z" fill="#FF6B8B" stroke={stroke} strokeWidth="2.8" strokeLinejoin="round" />
          <path d="M26 36 L19 32" stroke="#FFA4B8" strokeWidth="2.4" strokeLinecap="round" />
          <path d="M54 36 L61 32" stroke="#FFA4B8" strokeWidth="2.4" strokeLinecap="round" />
          <rect x="33" y="31" width="14" height="18" rx="6" fill="#E04367" stroke={stroke} strokeWidth="2.6" />
          <circle cx="40" cy="40" r="2.2" fill="#FFE07D" />
        </svg>
      );
    case 'crown':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <path
            d="M14 54 L18 24 L31 38 L40 16 L49 38 L62 24 L66 54 Z"
            fill="#FFD147"
            stroke={stroke}
            strokeWidth="2.8"
            strokeLinejoin="round"
          />
          <rect x="14" y="50" width="52" height="11" rx="4" fill="#F2B420" stroke={stroke} strokeWidth="2.6" />
          <circle cx="18" cy="23" r="4.2" fill="#FFE999" stroke={stroke} strokeWidth="2" />
          <circle cx="40" cy="15" r="5" fill="#FF6B8B" stroke={stroke} strokeWidth="2" />
          <circle cx="62" cy="23" r="4.2" fill="#FFE999" stroke={stroke} strokeWidth="2" />
          <circle cx="40" cy="55.5" r="3" fill="#5CC8FF" />
        </svg>
      );
    case 'sunglasses':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <rect x="10" y="30" width="26" height="20" rx="8" fill="#232024" stroke={stroke} strokeWidth="2.6" />
          <rect x="44" y="30" width="26" height="20" rx="8" fill="#232024" stroke={stroke} strokeWidth="2.6" />
          <line x1="36" y1="38" x2="44" y2="38" stroke={stroke} strokeWidth="4" />
          <line x1="17" y1="35" x2="24" y2="45" stroke="rgba(255,255,255,0.45)" strokeWidth="2.6" strokeLinecap="round" />
          <line x1="51" y1="35" x2="58" y2="45" stroke="rgba(255,255,255,0.45)" strokeWidth="2.6" strokeLinecap="round" />
        </svg>
      );
    case 'scarf':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <path d="M44 36 L58 36 L60 66 Q51 70 42 66 Z" fill="#D63B3B" stroke={stroke} strokeWidth="2.6" strokeLinejoin="round" />
          <rect x="12" y="26" width="56" height="16" rx="8" fill="#EE5253" stroke={stroke} strokeWidth="2.8" />
          <line x1="20" y1="34" x2="56" y2="34" stroke="#FF8787" strokeWidth="2.6" strokeLinecap="round" />
        </svg>
      );
    case 'earrings':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <ellipse cx="40" cy="66" rx="22" ry="5" fill="rgba(74,51,38,0.10)" />
          {/* Left golden hoop + pearl gem drop */}
          <g transform="translate(24, 34)">
            <circle cx="0" cy="-6" r="10" fill="none" stroke={stroke} strokeWidth="5.5" />
            <circle cx="0" cy="-6" r="10" fill="none" stroke="#FFD147" strokeWidth="3" />
            <line x1="0" y1="4" x2="0" y2="11" stroke="#E6A91A" strokeWidth="2.5" />
            <polygon points="0,10 8,19 0,28 -8,19" fill="#63D9FF" stroke={stroke} strokeWidth="2.2" strokeLinejoin="round" />
            <polygon points="0,13 4,18 0,21 -4,18" fill="#D4F5FF" opacity="0.85" />
          </g>
          {/* Right golden hoop + pearl gem drop */}
          <g transform="translate(56, 34)">
            <circle cx="0" cy="-6" r="10" fill="none" stroke={stroke} strokeWidth="5.5" />
            <circle cx="0" cy="-6" r="10" fill="none" stroke="#FFD147" strokeWidth="3" />
            <line x1="0" y1="4" x2="0" y2="11" stroke="#E6A91A" strokeWidth="2.5" />
            <polygon points="0,10 8,19 0,28 -8,19" fill="#63D9FF" stroke={stroke} strokeWidth="2.2" strokeLinejoin="round" />
            <polygon points="0,13 4,18 0,21 -4,18" fill="#D4F5FF" opacity="0.85" />
          </g>
        </svg>
      );
    case 'toy_ball':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <ellipse cx="40" cy="65" rx="22" ry="6" fill="rgba(74,51,38,0.14)" />
          <circle cx="40" cy="40" r="24" fill="#FF8647" stroke={stroke} strokeWidth="2.8" />
          <path d="M18 32 Q40 44 62 32" fill="none" stroke="#FFD147" strokeWidth="6" />
          <path d="M19 50 Q40 36 61 50" fill="none" stroke="#FFF8EE" strokeWidth="5" />
          <circle cx="40" cy="40" r="24" fill="none" stroke={stroke} strokeWidth="2.8" />
          <circle cx="31" cy="28" r="4" fill="rgba(255,255,255,0.45)" />
        </svg>
      );
    case 'night_lamp':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <circle cx="40" cy="30" r="24" fill="#FFE680" opacity="0.4" />
          <ellipse cx="40" cy="65" rx="18" ry="5" fill="rgba(74,51,38,0.14)" />
          <rect x="36" y="42" width="8" height="21" rx="3" fill="#B97E4B" stroke={stroke} strokeWidth="2.4" />
          <ellipse cx="40" cy="63" rx="14" ry="5" fill="#9E6A3E" stroke={stroke} strokeWidth="2.4" />
          <path d="M26 18 L54 18 L60 42 L20 42 Z" fill="#FFE999" stroke={stroke} strokeWidth="2.6" strokeLinejoin="round" />
          <line x1="23" y1="31" x2="57" y2="31" stroke="#F2C138" strokeWidth="2" />
        </svg>
      );
    case 'plant':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <ellipse cx="28" cy="28" rx="11" ry="18" fill="#2EC49A" stroke="#1E7B61" strokeWidth="2" transform="rotate(-24 28 28)" />
          <ellipse cx="52" cy="30" rx="10" ry="16" fill="#26AD87" stroke="#1E7B61" strokeWidth="2" transform="rotate(24 52 30)" />
          <ellipse cx="40" cy="22" rx="11" ry="20" fill="#46D6AE" stroke="#1E7B61" strokeWidth="2" />
          <path d="M24 44 L56 44 L51 68 L29 68 Z" fill="#FF8647" stroke={stroke} strokeWidth="2.5" strokeLinejoin="round" />
          <rect x="21" y="39" width="38" height="8" rx="4" fill="#FFA473" stroke={stroke} strokeWidth="2.2" />
        </svg>
      );
    case 'lantern':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <line x1="40" y1="6" x2="40" y2="18" stroke={stroke} strokeWidth="2.5" />
          <ellipse cx="40" cy="38" rx="22" ry="18" fill="#EE5253" stroke={stroke} strokeWidth="2.6" />
          <rect x="30" y="17" width="20" height="6" rx="2.5" fill="#FFD147" stroke={stroke} strokeWidth="1.8" />
          <rect x="30" y="54" width="20" height="6" rx="2.5" fill="#FFD147" stroke={stroke} strokeWidth="1.8" />
          <line x1="40" y1="60" x2="40" y2="73" stroke="#FFD147" strokeWidth="3.5" strokeLinecap="round" />
          <text x="40" y="44" textAnchor="middle" fill="#FFE793" fontSize="16" fontWeight="bold">福</text>
        </svg>
      );
    case 'rug':
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <ellipse cx="40" cy="42" rx="32" ry="18" fill="#FFFDF8" stroke="#F0A8B8" strokeWidth="3.5" />
          <ellipse cx="40" cy="42" rx="23" ry="12" fill="#FFE6EE" stroke="#F5C0CF" strokeWidth="2" strokeDasharray="5 4" />
        </svg>
      );
    case 'calligraphy':
    default:
      return (
        <svg viewBox="0 0 80 80" className={className} aria-hidden="true">
          <rect x="20" y="10" width="40" height="60" rx="4" fill="#FFFDF5" stroke="#7A4F2C" strokeWidth="3" />
          <rect x="16" y="8" width="48" height="6" rx="3" fill="#B97E4B" />
          <rect x="16" y="66" width="48" height="6" rx="3" fill="#B97E4B" />
          <text x="40" y="48" textAnchor="middle" fill="#3A2618" fontSize="28" fontWeight="bold">学</text>
        </svg>
      );
  }
};
