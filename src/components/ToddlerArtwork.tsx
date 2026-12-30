import React from 'react';

interface ArtworkProps {
  id: string;
  className?: string;
}

/**
 * Hand-crafted, warm Montessori wooden-toy SVG illustrations for toddler cards.
 * Keeps visual consistency, crisp rendering at any DPI, and zero external requests.
 */
export const WordIllustration: React.FC<ArtworkProps> = ({ id, className = 'w-24 h-24' }) => {
  switch (id) {
    case 'dog':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <ellipse cx="32" cy="54" rx="14" ry="24" transform="rotate(14 32 54)" fill="#8B5A3C" />
          <ellipse cx="88" cy="54" rx="14" ry="24" transform="rotate(-14 88 54)" fill="#8B5A3C" />
          <circle cx="60" cy="60" r="32" fill="#C9966B" />
          <ellipse cx="60" cy="70" rx="18" ry="14" fill="#F5E6D3" />
          <circle cx="48" cy="54" r="4.5" fill="#2D241E" />
          <circle cx="72" cy="54" r="4.5" fill="#2D241E" />
          <circle cx="49.5" cy="52.5" r="1.4" fill="#FFFFFF" />
          <circle cx="73.5" cy="52.5" r="1.4" fill="#FFFFFF" />
          <ellipse cx="60" cy="65" rx="6.5" ry="4.8" fill="#3A2C23" />
          <path d="M53 74c3.5 4.5 10.5 4.5 14 0" fill="none" stroke="#3A2C23" strokeWidth="2.8" strokeLinecap="round" />
          <path d="M57 76c0 5 6 5 6 0" fill="#D97B73" />
        </svg>
      );
    case 'cat':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M31 48L28 20L52 36Z" fill="#8C837E" />
          <path d="M89 48L92 20L68 36Z" fill="#8C837E" />
          <path d="M34 44L33 27L47 37Z" fill="#E3B6B1" />
          <path d="M86 44L87 27L73 37Z" fill="#E3B6B1" />
          <ellipse cx="60" cy="63" rx="34" ry="29" fill="#A59B95" />
          <ellipse cx="60" cy="72" rx="14" ry="11" fill="#F1ECE8" />
          <circle cx="47" cy="58" r="4.5" fill="#2D241E" />
          <circle cx="73" cy="58" r="4.5" fill="#2D241E" />
          <circle cx="48.5" cy="56.5" r="1.4" fill="#FFFFFF" />
          <circle cx="74.5" cy="56.5" r="1.4" fill="#FFFFFF" />
          <path d="M55 66h10l-5 5z" fill="#D48B8B" />
          <path d="M52 75c4 3 12 3 16 0" fill="none" stroke="#3B332F" strokeWidth="2.4" strokeLinecap="round" />
          <path d="M24 63h16M25 70h15M80 63h16M80 70h15" stroke="#5A504B" strokeWidth="2" strokeLinecap="round" />
        </svg>
      );
    case 'cow':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <ellipse cx="26" cy="48" rx="14" ry="8" transform="rotate(-15 26 48)" fill="#E9E3DA" stroke="#6E655D" strokeWidth="2" />
          <ellipse cx="94" cy="48" rx="14" ry="8" transform="rotate(15 94 48)" fill="#E9E3DA" stroke="#6E655D" strokeWidth="2" />
          <path d="M40 32c-2-10 4-14 6-8M80 32c2-10-4-14-6-8" stroke="#C59B6D" strokeWidth="5" strokeLinecap="round" />
          <rect x="28" y="30" width="64" height="58" rx="28" fill="#F8F4EE" stroke="#D8D0C6" strokeWidth="2" />
          <circle cx="44" cy="44" r="12" fill="#4B4642" />
          <circle cx="76" cy="49" r="9" fill="#4B4642" />
          <circle cx="48" cy="57" r="4" fill="#2D241E" />
          <circle cx="72" cy="57" r="4" fill="#2D241E" />
          <rect x="35" y="67" width="50" height="26" rx="13" fill="#E8B9B3" />
          <circle cx="49" cy="79" r="3.5" fill="#7D504B" />
          <circle cx="71" cy="79" r="3.5" fill="#7D504B" />
        </svg>
      );
    case 'duck':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <ellipse cx="56" cy="76" rx="34" ry="22" fill="#F0C75E" />
          <circle cx="76" cy="46" r="21" fill="#F0C75E" />
          <ellipse cx="96" cy="49" rx="12" ry="6.5" fill="#D98245" />
          <circle cx="79" cy="41" r="3.8" fill="#2D241E" />
          <circle cx="80.2" cy="39.8" r="1.2" fill="#FFFFFF" />
          <path d="M35 72c12-10 26-4 30 6-10 10-24 8-30-6z" fill="#DFB042" />
          <path d="M30 68l-10-8 4 14z" fill="#F0C75E" />
          <circle cx="73" cy="50" r="4" fill="#E79B84" opacity="0.55" />
        </svg>
      );
    case 'elephant':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <ellipse cx="29" cy="58" rx="19" ry="24" fill="#9BB1BD" />
          <ellipse cx="91" cy="58" rx="19" ry="24" fill="#9BB1BD" />
          <ellipse cx="29" cy="58" rx="11" ry="15" fill="#DCC4C7" />
          <ellipse cx="91" cy="58" rx="11" ry="15" fill="#DCC4C7" />
          <circle cx="60" cy="56" r="30" fill="#A9BECA" />
          <path d="M52 64h16v22c0 8-6 12-11 10-3-1-4-4-2-7 2-2 5-1 5 1" fill="#A9BECA" stroke="#859BA8" strokeWidth="2" strokeLinecap="round" />
          <circle cx="48" cy="50" r="4" fill="#2D241E" />
          <circle cx="72" cy="50" r="4" fill="#2D241E" />
          <circle cx="42" cy="60" r="4.5" fill="#E3B3B3" opacity="0.65" />
          <circle cx="78" cy="60" r="4.5" fill="#E3B3B3" opacity="0.65" />
        </svg>
      );
    case 'frog':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <circle cx="40" cy="39" r="14" fill="#689B75" />
          <circle cx="80" cy="39" r="14" fill="#689B75" />
          <circle cx="40" cy="39" r="8" fill="#FFFFFF" />
          <circle cx="80" cy="39" r="8" fill="#FFFFFF" />
          <circle cx="40" cy="39" r="4" fill="#2D241E" />
          <circle cx="80" cy="39" r="4" fill="#2D241E" />
          <ellipse cx="60" cy="68" rx="37" ry="27" fill="#689B75" />
          <ellipse cx="60" cy="79" rx="22" ry="13" fill="#B9D7B2" />
          <path d="M40 65c10 10 30 10 40 0" fill="none" stroke="#2D4A35" strokeWidth="3" strokeLinecap="round" />
          <circle cx="34" cy="62" r="5" fill="#DF9993" opacity="0.6" />
          <circle cx="86" cy="62" r="5" fill="#DF9993" opacity="0.6" />
        </svg>
      );
    case 'apple':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M60 32c0-10 4-14 8-17" fill="none" stroke="#6E4F3A" strokeWidth="5" strokeLinecap="round" />
          <path d="M62 24c12-10 24-4 22 8-12 4-22-1-22-8z" fill="#5D8C63" />
          <path d="M60 38c-12-10-32-4-34 20-2 22 14 40 28 38 4-.5 5-2 6-2s2 1.5 6 2c14 2 30-16 28-38-2-24-22-30-34-20z" fill="#C9594A" />
          <ellipse cx="44" cy="54" rx="5.5" ry="11" transform="rotate(20 44 54)" fill="#FFFFFF" opacity="0.32" />
        </svg>
      );
    case 'banana':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M84 26c6 26-2 54-24 68-14 9-30 9-38 2 14-2 26-10 34-24 9-14 14-31 15-48 4-2 10 0 13 2z" fill="#ECC352" stroke="#D2A634" strokeWidth="2.5" strokeLinejoin="round" />
          <path d="M77 23l8 3-2 7-8-2z" fill="#7D5E3C" />
          <circle cx="24" cy="94" r="4" fill="#7D5E3C" />
        </svg>
      );
    case 'orange':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M60 28c10-12 24-8 24 2-10 8-20 4-24-2z" fill="#5A8B61" />
          <circle cx="60" cy="64" r="34" fill="#DC8345" />
          <circle cx="60" cy="29" r="3.5" fill="#6E5238" />
          <circle cx="48" cy="52" r="2" fill="#FFFFFF" opacity="0.45" />
          <circle cx="42" cy="62" r="1.5" fill="#FFFFFF" opacity="0.4" />
          <circle cx="72" cy="70" r="1.8" fill="#B86228" opacity="0.45" />
          <circle cx="58" cy="78" r="1.6" fill="#B86228" opacity="0.45" />
        </svg>
      );
    case 'bus':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <rect x="16" y="34" width="88" height="48" rx="12" fill="#E8BD55" />
          <rect x="24" y="42" width="18" height="18" rx="4" fill="#CFE2EC" />
          <rect x="46" y="42" width="18" height="18" rx="4" fill="#CFE2EC" />
          <rect x="68" y="42" width="26" height="18" rx="4" fill="#CFE2EC" />
          <rect x="16" y="66" width="88" height="6" fill="#CE9B34" />
          <circle cx="36" cy="84" r="11" fill="#3C3936" />
          <circle cx="36" cy="84" r="4.5" fill="#E8E3DB" />
          <circle cx="84" cy="84" r="11" fill="#3C3936" />
          <circle cx="84" cy="84" r="4.5" fill="#E8E3DB" />
        </svg>
      );
    case 'train':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <circle cx="38" cy="24" r="7" fill="#DCE4E8" />
          <circle cx="48" cy="18" r="5" fill="#E6ECF0" />
          <rect x="30" y="30" width="12" height="22" rx="3" fill="#4A7C9B" />
          <rect x="58" y="32" width="38" height="48" rx="7" fill="#C46652" />
          <rect x="24" y="48" width="42" height="32" rx="6" fill="#4A7C9B" />
          <rect x="66" y="40" width="22" height="18" rx="4" fill="#D9E7EE" />
          <circle cx="36" cy="84" r="10" fill="#3B3936" />
          <circle cx="36" cy="84" r="4" fill="#E5DFD5" />
          <circle cx="62" cy="84" r="10" fill="#3B3936" />
          <circle cx="62" cy="84" r="4" fill="#E5DFD5" />
          <circle cx="86" cy="84" r="10" fill="#3B3936" />
          <circle cx="86" cy="84" r="4" fill="#E5DFD5" />
        </svg>
      );
    case 'boat':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <rect x="58" y="24" width="4" height="46" rx="2" fill="#7D5A40" />
          <path d="M62 26L92 64H62Z" fill="#FBF8F3" stroke="#D9D1C5" strokeWidth="2" />
          <path d="M58 34L36 64H58Z" fill="#E7C26B" />
          <path d="M18 70h84l-12 20H30L18 70z" fill="#C46652" />
          <path d="M14 96c10-6 20 6 30 0s20 6 30 0 20 6 30 0" fill="none" stroke="#5E8CA8" strokeWidth="5" strokeLinecap="round" />
        </svg>
      );
    case 'sun':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          {[0, 45, 90, 135, 180, 225, 270, 315].map((angle) => (
            <rect
              key={angle}
              x="56"
              y="12"
              width="8"
              height="16"
              rx="4"
              fill="#E5B14A"
              transform={`rotate(${angle} 60 60)`}
            />
          ))}
          <circle cx="60" cy="60" r="27" fill="#F1C962" />
          <circle cx="51" cy="56" r="3.4" fill="#3D3122" />
          <circle cx="69" cy="56" r="3.4" fill="#3D3122" />
          <path d="M50 66c5 6 15 6 20 0" fill="none" stroke="#3D3122" strokeWidth="2.8" strokeLinecap="round" />
          <circle cx="44" cy="64" r="4" fill="#E3976F" opacity="0.55" />
          <circle cx="76" cy="64" r="4" fill="#E3976F" opacity="0.55" />
        </svg>
      );
    case 'moon':
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M76 22a38 38 0 1 0 18 68 30 30 0 1 1-18-68z" fill="#E8CF84" stroke="#D1B563" strokeWidth="2" />
          <circle cx="88" cy="36" r="4" fill="#D4C9E5" />
          <circle cx="96" cy="52" r="2.8" fill="#D4C9E5" />
          <circle cx="74" cy="24" r="2.2" fill="#D4C9E5" />
        </svg>
      );
    case 'flower':
    default:
      return (
        <svg viewBox="0 0 120 120" className={className} aria-hidden="true">
          <path d="M60 66v36" stroke="#5A8A65" strokeWidth="6" strokeLinecap="round" />
          <path d="M60 88c-12-8-22-4-22 4 10 6 20 2 22-4z" fill="#6F9E78" />
          <path d="M60 82c12-8 22-4 22 4-10 6-20 2-22-4z" fill="#6F9E78" />
          {[0, 72, 144, 216, 288].map((deg) => (
            <ellipse
              key={deg}
              cx="60"
              cy="34"
              rx="13"
              ry="16"
              fill="#D98B98"
              transform={`rotate(${deg} 60 50)`}
            />
          ))}
          <circle cx="60" cy="50" r="13" fill="#F0C862" />
        </svg>
      );
  }
};

export const ShapeGraphic: React.FC<{
  shapeType: 'circle' | 'square' | 'triangle' | 'star' | 'heart' | 'oval';
  color: string;
  className?: string;
}> = ({ shapeType, color, className = 'w-24 h-24' }) => {
  switch (shapeType) {
    case 'circle':
      return (
        <svg viewBox="0 0 100 100" className={className} aria-hidden="true">
          <circle cx="50" cy="50" r="38" fill={color} />
        </svg>
      );
    case 'square':
      return (
        <svg viewBox="0 0 100 100" className={className} aria-hidden="true">
          <rect x="14" y="14" width="72" height="72" rx="14" fill={color} />
        </svg>
      );
    case 'triangle':
      return (
        <svg viewBox="0 0 100 100" className={className} aria-hidden="true">
          <path d="M50 14L88 82H12Z" fill={color} stroke={color} strokeWidth="8" strokeLinejoin="round" />
        </svg>
      );
    case 'star':
      return (
        <svg viewBox="0 0 100 100" className={className} aria-hidden="true">
          <path
            d="M50 12L61 36L88 39L68 57L73 84L50 71L27 84L32 57L12 39L39 36Z"
            fill={color}
            stroke={color}
            strokeWidth="5"
            strokeLinejoin="round"
          />
        </svg>
      );
    case 'heart':
      return (
        <svg viewBox="0 0 100 100" className={className} aria-hidden="true">
          <path
            d="M50 84C50 84 14 60 14 35C14 22 24 14 36 14C43 14 48 18 50 23C52 18 57 14 64 14C76 14 86 22 86 35C86 60 50 84 50 84Z"
            fill={color}
          />
        </svg>
      );
    case 'oval':
      return (
        <svg viewBox="0 0 100 100" className={className} aria-hidden="true">
          <ellipse cx="50" cy="50" rx="40" ry="27" fill={color} />
        </svg>
      );
  }
};

export const PeekabooCoverArt: React.FC<{
  type: 'barn' | 'bush' | 'cloud' | 'box' | 'shell' | 'leaf';
  color: string;
}> = ({ type, color }) => {
  switch (type) {
    case 'barn':
      return (
        <svg viewBox="0 0 120 120" className="w-24 h-24" aria-hidden="true">
          <path d="M16 56L60 22L104 56V98H16Z" fill={color} />
          <path d="M36 58h48v40H36z" fill="#A9553E" />
          <path d="M36 58l48 40M84 58L36 98" stroke="#F6EDE4" strokeWidth="3.5" strokeLinecap="round" />
          <circle cx="74" cy="78" r="3" fill="#F6EDE4" />
        </svg>
      );
    case 'bush':
      return (
        <svg viewBox="0 0 120 120" className="w-24 h-24" aria-hidden="true">
          <circle cx="38" cy="72" r="24" fill={color} />
          <circle cx="82" cy="72" r="24" fill={color} />
          <circle cx="60" cy="54" r="28" fill="#5D8F70" />
          <circle cx="48" cy="68" r="4" fill="#F2C862" />
          <circle cx="74" cy="60" r="4" fill="#E3979C" />
        </svg>
      );
    case 'cloud':
      return (
        <svg viewBox="0 0 120 120" className="w-24 h-24" aria-hidden="true">
          <circle cx="42" cy="66" r="20" fill="#FFFFFF" />
          <circle cx="78" cy="66" r="20" fill="#FFFFFF" />
          <circle cx="60" cy="52" r="24" fill="#FFFFFF" />
          <rect x="34" y="62" width="52" height="24" rx="12" fill="#FFFFFF" />
          <path d="M32 82h56" stroke={color} strokeWidth="2.5" strokeLinecap="round" opacity="0.25" />
        </svg>
      );
    case 'box':
      return (
        <svg viewBox="0 0 120 120" className="w-24 h-24" aria-hidden="true">
          <rect x="24" y="46" width="72" height="50" rx="8" fill={color} />
          <rect x="18" y="34" width="84" height="16" rx="6" fill="#C9964D" />
          <rect x="53" y="34" width="14" height="62" fill="#F4E4C8" opacity="0.85" />
        </svg>
      );
    case 'leaf':
      return (
        <svg viewBox="0 0 120 120" className="w-24 h-24" aria-hidden="true">
          <path d="M22 92C22 46 56 22 98 22C98 64 74 92 22 92Z" fill={color} />
          <path d="M22 92L82 36" stroke="#D8E5D7" strokeWidth="4" strokeLinecap="round" />
        </svg>
      );
    case 'shell':
      return (
        <svg viewBox="0 0 120 120" className="w-24 h-24" aria-hidden="true">
          <rect x="20" y="34" width="80" height="56" rx="22" fill={color} />
          <path d="M36 62c14 10 34 10 48 0" fill="none" stroke="#EFEAF5" strokeWidth="3.5" strokeLinecap="round" />
        </svg>
      );
  }
};

export const MatchWorldGraphic: React.FC = () => (
  <svg viewBox="0 0 320 240" className="w-full h-full object-cover" aria-hidden="true">
    <rect width="320" height="240" fill="#F4EFE6" />
    <g transform="translate(48, 36) rotate(-6)">
      <rect width="108" height="136" rx="20" fill="#FFFDF9" stroke="#E4DDD2" strokeWidth="3" />
      <circle cx="54" cy="56" r="24" fill="#F0C75E" />
      <rect x="28" y="96" width="52" height="12" rx="6" fill="#E8DFD2" />
    </g>
    <g transform="translate(158, 52) rotate(7)">
      <rect width="108" height="136" rx="20" fill="#FFFDF9" stroke="#D9E4DC" strokeWidth="3" />
      <path d="M54 36L78 76H30Z" fill="#5C8A6D" stroke="#5C8A6D" strokeWidth="8" strokeLinejoin="round" />
      <rect x="28" y="96" width="52" height="12" rx="6" fill="#DCE6DF" />
    </g>
    <circle cx="268" cy="40" r="10" fill="#D98B7A" opacity="0.7" />
    <circle cx="42" cy="198" r="14" fill="#9BB1BD" opacity="0.55" />
    <circle cx="152" cy="206" r="7" fill="#E5B14A" opacity="0.8" />
  </svg>
);
