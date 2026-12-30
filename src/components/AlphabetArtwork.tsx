import React from 'react';
import { WordIllustration } from './ToddlerArtwork';

interface AlphabetArtworkProps {
  id: string;
  className?: string;
}

/**
 * Warm Montessori picture-book SVG illustrations so every single A–Z letter
 * shows a clear, recognizable everyday picture with zero external requests.
 */
export const AlphabetIllustration: React.FC<AlphabetArtworkProps> = ({
  id,
  className = 'w-24 h-24',
}) => {
  switch (id) {
    case 'grapes':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M60 32 C60 22 70 18 76 18" stroke="#6B4E37" strokeWidth="5" strokeLinecap="round" fill="none" />
          <ellipse cx="48" cy="24" rx="13" ry="7" transform="rotate(-24 48 24)" fill="#6B9E78" />
          <circle cx="44" cy="44" r="12" fill="#8B6DA8" />
          <circle cx="60" cy="44" r="12" fill="#7B5D99" />
          <circle cx="76" cy="44" r="12" fill="#8B6DA8" />
          <circle cx="51" cy="60" r="12" fill="#7B5D99" />
          <circle cx="69" cy="60" r="12" fill="#8B6DA8" />
          <circle cx="60" cy="76" r="12" fill="#7B5D99" />
          <circle cx="60" cy="91" r="10.5" fill="#8B6DA8" />
          <circle cx="40" cy="40" r="3" fill="#B9A2CF" />
          <circle cx="72" cy="40" r="3" fill="#B9A2CF" />
          <circle cx="47" cy="56" r="2.6" fill="#B9A2CF" />
          <circle cx="65" cy="56" r="2.6" fill="#B9A2CF" />
        </svg>
      );
    case 'hat':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <ellipse cx="60" cy="78" rx="46" ry="15" fill="#D9A05B" />
          <path d="M30 76 C30 42 42 32 60 32 C78 32 90 42 90 76 Z" fill="#E6B87A" />
          <path d="M31 64 C44 70 76 70 89 64 L90 74 C76 80 44 80 30 74 Z" fill="#B64F3E" />
          <circle cx="60" cy="30" r="6" fill="#FAF3DC" />
        </svg>
      );
    case 'igloo':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <ellipse cx="60" cy="86" rx="48" ry="12" fill="#DCE8EE" />
          <path d="M20 86 A40 42 0 0 1 100 86 Z" fill="#F7FBFC" stroke="#B7CEDB" strokeWidth="3" />
          <line x1="25" y1="68" x2="95" y2="68" stroke="#CFE0E9" strokeWidth="2.5" />
          <line x1="36" y1="53" x2="84" y2="53" stroke="#CFE0E9" strokeWidth="2.5" />
          <line x1="60" y1="44" x2="60" y2="68" stroke="#CFE0E9" strokeWidth="2.5" />
          <path d="M46 86 A14 18 0 0 1 74 86 Z" fill="#7FA4B8" />
          <path d="M50 86 A10 14 0 0 1 70 86 Z" fill="#46687A" />
        </svg>
      );
    case 'juice':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M68 42 L80 20 L92 22" stroke="#D97254" strokeWidth="5.5" strokeLinecap="round" strokeLinejoin="round" fill="none" />
          <path d="M36 42 L84 42 L78 96 C77 100 74 102 70 102 L50 102 C46 102 43 100 42 96 Z" fill="#EAF2F6" stroke="#C0D3DC" strokeWidth="3" />
          <path d="M40 56 L80 56 L76 94 C75.5 97 73 99 70 99 L50 99 C47 99 44.5 97 44 94 Z" fill="#E8923A" />
          <circle cx="52" cy="70" r="3" fill="#F6C37B" opacity="0.8" />
          <circle cx="67" cy="80" r="2.5" fill="#F6C37B" opacity="0.8" />
          <circle cx="44" cy="40" r="14" fill="#F29F3D" />
          <circle cx="44" cy="40" r="9.5" fill="#F8CB7E" />
        </svg>
      );
    case 'kite':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M60 80 C52 94 74 96 66 108" stroke="#8A7A68" strokeWidth="3" fill="none" strokeLinecap="round" />
          <polygon points="60,16 90,48 60,82 30,48" fill="#E07A5F" />
          <polygon points="60,16 90,48 60,48" fill="#F2C14E" />
          <polygon points="30,48 60,48 60,82" fill="#6894A8" />
          <line x1="60" y1="16" x2="60" y2="82" stroke="#FAF7F2" strokeWidth="2.5" />
          <line x1="30" y1="48" x2="90" y2="48" stroke="#FAF7F2" strokeWidth="2.5" />
          <polygon points="56,92 64,90 64,96 56,94" fill="#81B29A" />
          <polygon points="64,100 72,98 72,104 64,102" fill="#E07A5F" />
        </svg>
      );
    case 'leaf':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path
            d="M30 92 C24 48 56 22 94 24 C96 64 70 94 30 92 Z"
            fill="#6B9E78"
          />
          <path d="M26 96 C44 74 66 52 84 34" stroke="#3F6E5B" strokeWidth="4.5" strokeLinecap="round" fill="none" />
          <path d="M52 68 L48 52" stroke="#3F6E5B" strokeWidth="3" strokeLinecap="round" />
          <path d="M62 58 L76 62" stroke="#3F6E5B" strokeWidth="3" strokeLinecap="round" />
          <path d="M66 48 L64 38" stroke="#3F6E5B" strokeWidth="2.5" strokeLinecap="round" />
        </svg>
      );
    case 'nest':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <ellipse cx="48" cy="54" rx="11" ry="14" transform="rotate(-12 48 54)" fill="#89B6CB" />
          <ellipse cx="66" cy="52" rx="11" ry="14" transform="rotate(10 66 52)" fill="#A8CCE0" />
          <ellipse cx="58" cy="60" rx="11" ry="13" fill="#78A6BD" />
          <path d="M18 62 C22 92 98 92 102 62 C88 70 32 70 18 62 Z" fill="#9C6B43" />
          <path d="M24 68 C42 78 78 78 96 68" stroke="#7A4F2F" strokeWidth="4" fill="none" strokeLinecap="round" />
          <path d="M30 78 C48 86 72 86 90 78" stroke="#B6875B" strokeWidth="3.5" fill="none" strokeLinecap="round" />
          <path d="M20 62 L100 62" stroke="#6B4426" strokeWidth="3.5" strokeLinecap="round" />
        </svg>
      );
    case 'octopus':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M34 72 C24 80 20 94 28 98" stroke="#D97B66" strokeWidth="10" strokeLinecap="round" fill="none" />
          <path d="M46 76 C40 88 38 100 44 102" stroke="#D97B66" strokeWidth="10" strokeLinecap="round" fill="none" />
          <path d="M60 76 C60 88 60 100 60 102" stroke="#D97B66" strokeWidth="10" strokeLinecap="round" fill="none" />
          <path d="M74 76 C80 88 82 100 76 102" stroke="#D97B66" strokeWidth="10" strokeLinecap="round" fill="none" />
          <path d="M86 72 C96 80 100 94 92 98" stroke="#D97B66" strokeWidth="10" strokeLinecap="round" fill="none" />
          <circle cx="60" cy="52" r="30" fill="#E38A75" />
          <circle cx="48" cy="38" r="5" fill="#F0AA99" opacity="0.7" />
          <circle cx="49" cy="54" r="4.5" fill="#2D241E" />
          <circle cx="71" cy="54" r="4.5" fill="#2D241E" />
          <circle cx="50.5" cy="52.5" r="1.4" fill="#FFFFFF" />
          <circle cx="72.5" cy="52.5" r="1.4" fill="#FFFFFF" />
          <path d="M52 64 Q60 71 68 64" stroke="#7A3628" strokeWidth="3.5" fill="none" strokeLinecap="round" />
        </svg>
      );
    case 'queen':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M22 86 L26 42 L46 60 L60 32 L74 60 L94 42 L98 86 Z" fill="#E8B949" stroke="#C69428" strokeWidth="2.5" strokeLinejoin="round" />
          <rect x="22" y="80" width="76" height="12" rx="6" fill="#D9A331" />
          <circle cx="26" cy="38" r="6" fill="#F2CB6B" />
          <circle cx="60" cy="27" r="7" fill="#F2CB6B" />
          <circle cx="94" cy="38" r="6" fill="#F2CB6B" />
          <circle cx="60" cy="68" r="6" fill="#B64F3E" />
          <circle cx="40" cy="70" r="4.5" fill="#5D8FA8" />
          <circle cx="80" cy="70" r="4.5" fill="#5D8FA8" />
        </svg>
      );
    case 'rainbow':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M18 82 A42 42 0 0 1 102 82" stroke="#D96857" strokeWidth="10" fill="none" strokeLinecap="round" />
          <path d="M28 82 A32 32 0 0 1 92 82" stroke="#EAB44A" strokeWidth="10" fill="none" strokeLinecap="round" />
          <path d="M38 82 A22 22 0 0 1 82 82" stroke="#6B9E78" strokeWidth="10" fill="none" strokeLinecap="round" />
          <path d="M48 82 A12 12 0 0 1 72 82" stroke="#6492AD" strokeWidth="10" fill="none" strokeLinecap="round" />
          <circle cx="22" cy="86" r="12" fill="#FFFDF9" />
          <circle cx="34" cy="88" r="10" fill="#FFFDF9" />
          <circle cx="98" cy="86" r="12" fill="#FFFDF9" />
          <circle cx="86" cy="88" r="10" fill="#FFFDF9" />
        </svg>
      );
    case 'umbrella':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M60 22 L60 88 C60 98 46 98 46 88" stroke="#7A5638" strokeWidth="5.5" strokeLinecap="round" fill="none" />
          <path d="M16 62 A44 40 0 0 1 104 62 Q90 54 78 62 Q69 54 60 62 Q51 54 42 62 Q30 54 16 62 Z" fill="#5D8FA8" />
          <path d="M38 62 Q49 26 60 24 Q71 26 82 62 Q71 54 60 62 Q49 54 38 62 Z" fill="#89B4C9" />
          <circle cx="60" cy="21" r="4" fill="#7A5638" />
        </svg>
      );
    case 'van':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M16 78 L16 48 C16 40 22 34 30 34 L72 34 C80 34 86 38 92 48 L102 58 C105 61 106 64 106 68 L106 78 Z" fill="#7BA08C" />
          <rect x="24" y="42" width="24" height="20" rx="4" fill="#DCECF2" />
          <path d="M54 42 L74 42 C78 42 82 44 85 48 L92 62 L54 62 Z" fill="#DCECF2" />
          <rect x="14" y="72" width="94" height="10" rx="5" fill="#577867" />
          <circle cx="34" cy="84" r="12" fill="#3D3731" />
          <circle cx="34" cy="84" r="5" fill="#E8E1D5" />
          <circle cx="84" cy="84" r="12" fill="#3D3731" />
          <circle cx="84" cy="84" r="5" fill="#E8E1D5" />
        </svg>
      );
    case 'watermelon':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <g transform="rotate(-8 60 62)">
            <path d="M10 38 A50 50 0 0 0 110 38 Z" fill="#3F6E5B" />
            <path d="M19 38 A41 41 0 0 0 101 38 Z" fill="#EEF3EC" />
            <path d="M24 38 A36 36 0 0 0 96 38 Z" fill="#DC6B63" />
            <ellipse cx="42" cy="52" rx="3" ry="4.6" transform="rotate(-14 42 52)" fill="#3B2E26" />
            <ellipse cx="60" cy="60" rx="3" ry="4.6" fill="#3B2E26" />
            <ellipse cx="78" cy="52" rx="3" ry="4.6" transform="rotate(14 78 52)" fill="#3B2E26" />
            <ellipse cx="50" cy="45" rx="2.6" ry="4" transform="rotate(-8 50 45)" fill="#3B2E26" />
            <ellipse cx="70" cy="45" rx="2.6" ry="4" transform="rotate(8 70 45)" fill="#3B2E26" />
          </g>
        </svg>
      );
    case 'xray':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <rect x="24" y="18" width="72" height="84" rx="12" fill="#2E3D47" />
          <rect x="30" y="24" width="60" height="72" rx="8" fill="#3E5260" />
          <rect x="55" y="34" width="10" height="52" rx="5" fill="#DCECF2" />
          <path d="M39 46 C44 40 76 40 81 46" stroke="#DCECF2" strokeWidth="6" strokeLinecap="round" fill="none" />
          <path d="M37 59 C44 53 76 53 83 59" stroke="#DCECF2" strokeWidth="6" strokeLinecap="round" fill="none" />
          <path d="M40 72 C46 66 74 66 80 72" stroke="#DCECF2" strokeWidth="5.5" strokeLinecap="round" fill="none" />
        </svg>
      );
    case 'yoyo':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M60 14 C60 28 74 34 74 48" stroke="#A69580" strokeWidth="3.5" strokeLinecap="round" fill="none" />
          <circle cx="60" cy="70" r="32" fill="#D96E5B" />
          <circle cx="60" cy="70" r="22" fill="#FAF3DC" />
          <circle cx="60" cy="70" r="11" fill="#5D8FA8" />
          <circle cx="60" cy="70" r="4" fill="#FAF3DC" />
        </svg>
      );
    case 'zebra':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <ellipse cx="40" cy="34" rx="9" ry="15" transform="rotate(-18 40 34)" fill="#F7F5F0" stroke="#3B3530" strokeWidth="3" />
          <ellipse cx="80" cy="34" rx="9" ry="15" transform="rotate(18 80 34)" fill="#F7F5F0" stroke="#3B3530" strokeWidth="3" />
          <path d="M51 35 L60 19 L69 35 Z" fill="#3B3530" />
          <ellipse cx="60" cy="64" rx="28" ry="34" fill="#F7F5F0" stroke="#D8D2C7" strokeWidth="2.5" />
          <path d="M50 36 Q60 32 70 36" stroke="#3B3530" strokeWidth="4.5" strokeLinecap="round" fill="none" />
          <path d="M34 54 L42 54" stroke="#3B3530" strokeWidth="4.5" strokeLinecap="round" />
          <path d="M86 54 L78 54" stroke="#3B3530" strokeWidth="4.5" strokeLinecap="round" />
          <path d="M34 67 L45 66" stroke="#3B3530" strokeWidth="4.5" strokeLinecap="round" />
          <path d="M86 67 L75 66" stroke="#3B3530" strokeWidth="4.5" strokeLinecap="round" />
          <circle cx="49" cy="59" r="4.2" fill="#2D241E" />
          <circle cx="71" cy="59" r="4.2" fill="#2D241E" />
          <circle cx="50.5" cy="57.5" r="1.4" fill="#FFFFFF" />
          <circle cx="72.5" cy="57.5" r="1.4" fill="#FFFFFF" />
          <ellipse cx="60" cy="82" rx="18" ry="13" fill="#5A5049" />
          <circle cx="53" cy="80" r="2.2" fill="#2A2420" />
          <circle cx="67" cy="80" r="2.2" fill="#2A2420" />
          <path d="M53 87 Q60 92 67 87" stroke="#2A2420" strokeWidth="2.4" strokeLinecap="round" fill="none" />
        </svg>
      );
    default:
      return <WordIllustration id={id} className={className} />;
  }
};
