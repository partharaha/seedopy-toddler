import React, { useState } from 'react';
import { RotateCcw, Plus, Volume2 } from 'lucide-react';
import { NUMBER_WORDS } from '../../data/curriculum';
import { getTokenLayout, toggleCountTile } from '../../lib/toddlerRules';
import { playChime, playGentleCelebration, speakWord } from '../../lib/sound';
import type { AppSettings } from '../../types';

interface CountingWorldProps {
  settings: AppSettings;
  onCountChange: (value: number) => void;
}

const SCALE_NOTES = [261.63, 293.66, 329.63, 349.23, 392.0, 440.0, 493.88, 523.25, 587.33, 659.25];
const BEAD_COLORS = [
  '#C45B4B',
  '#DC8345',
  '#D49A3A',
  '#4B7F62',
  '#4A7C9B',
  '#7D6A96',
  '#C06C52',
  '#5C8A6D',
  '#6D95AE',
  '#B96473',
];

const APPLE_COLOR = '#C9594A';

export const CountingWorld: React.FC<CountingWorldProps> = ({ settings, onCountChange }) => {
  const [selected, setSelected] = useState(0);
  const [flipped, setFlipped] = useState<number[]>([]);
  const [tokenStyle, setTokenStyle] = useState<'beads' | 'apples'>('beads');
  const words = NUMBER_WORDS[settings.language];
  const maxCount = 10;

  const announceNumber = (num: number) => {
    if (num === maxCount) {
      playGentleCelebration(settings.soundEnabled);
    } else {
      playChime(SCALE_NOTES[num - 1], settings.soundEnabled);
    }
    speakWord(words[num], settings);
  };

  const handleTileTap = (num: number) => {
    const result = toggleCountTile(flipped, selected, num);
    setFlipped(result.flipped);
    setSelected(result.selected);

    if (result.action === 'reveal') {
      onCountChange(num);
      announceNumber(num);
    } else {
      playChime(235, settings.soundEnabled, 0.18);
      onCountChange(result.selected);
    }
  };

  const handleStartOver = () => {
    setFlipped([]);
    setSelected(0);
    onCountChange(0);
    playChime(220, settings.soundEnabled, 0.22);
  };

  const handleStepButton = () => {
    const next = selected < maxCount ? selected + 1 : 0;
    if (next === 0) {
      handleStartOver();
      return;
    }
    setFlipped((prev) => (prev.includes(next) ? prev : [...prev, next]));
    setSelected(next);
    onCountChange(next);
    announceNumber(next);
  };

  const activeAccent =
    selected > 0
      ? tokenStyle === 'beads'
        ? BEAD_COLORS[selected - 1]
        : APPLE_COLOR
      : '#292524';

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div
          className="flex items-center gap-2 p-1.5 bg-[#EFEAE2] rounded-full"
          role="tablist"
          aria-label="Counting object style"
        >
          <button
            type="button"
            role="tab"
            aria-selected={tokenStyle === 'beads'}
            onClick={() => setTokenStyle('beads')}
            className={`min-h-[44px] px-5 rounded-full text-sm font-semibold cursor-pointer ${
              tokenStyle === 'beads' ? 'bg-[#FFFDF9] text-[#292524]' : 'text-[#57534E]'
            }`}
          >
            Wooden Beads
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={tokenStyle === 'apples'}
            onClick={() => setTokenStyle('apples')}
            className={`min-h-[44px] px-5 rounded-full text-sm font-semibold cursor-pointer ${
              tokenStyle === 'apples' ? 'bg-[#FFFDF9] text-[#292524]' : 'text-[#57534E]'
            }`}
          >
            Apples
          </button>
        </div>

        <button
          type="button"
          onClick={handleStartOver}
          className="min-h-[44px] px-5 rounded-full bg-[#EFEAE2] text-[#44403C] text-sm font-semibold flex items-center gap-2 hover:bg-[#E4DDD1] cursor-pointer whitespace-nowrap"
        >
          <RotateCcw className="w-4 h-4" />
          <span>Start Over</span>
        </button>
      </div>

      {/* Big Numeral + Flip Tray */}
      <div className="rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 sm:p-8 space-y-6">
        <div className="flex items-center justify-between gap-4">
          <div>
            <p
              className="font-display text-6xl sm:text-7xl font-bold tabular-nums leading-none transition-colors"
              style={{ color: activeAccent }}
              aria-live="polite"
            >
              {selected > 0 ? selected : '–'}
            </p>
            <p className="text-xl sm:text-2xl font-medium text-[#3F6E5B] mt-2">
              {selected > 0
                ? `${words[selected]}${selected === maxCount ? ' — Hooray!' : ''}`
                : tokenStyle === 'beads'
                ? 'Tap a bead to flip'
                : 'Tap an apple to flip'}
            </p>
          </div>
          {selected > 0 && (
            <button
              type="button"
              onClick={() => speakWord(words[selected], settings)}
              aria-label={`Say ${words[selected]}`}
              className="min-h-[52px] min-w-[52px] rounded-full bg-[#F5F0E7] border border-[#E2D9C9] flex items-center justify-center text-[#292524] hover:bg-[#ECE4D7] cursor-pointer shrink-0"
            >
              <Volume2 className="w-6 h-6" />
            </button>
          )}
        </div>

        {/* 10 Tactile Flip Tiles */}
        <div
          className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-3 sm:gap-4"
          aria-label="Counting tray from 1 to 10"
        >
          {Array.from({ length: maxCount }, (_, idx) => {
            const num = idx + 1;
            const isFlipped = flipped.includes(num);
            const isSelected = selected === num;
            const accent = tokenStyle === 'beads' ? BEAD_COLORS[idx] : APPLE_COLOR;
            const { radius, points } = getTokenLayout(num);

            return (
              <button
                key={num}
                type="button"
                onClick={() => handleTileTap(num)}
                aria-label={
                  isFlipped
                    ? `Number ${num}, tap to flip back`
                    : `${num} ${tokenStyle === 'beads' ? 'wooden beads' : 'apples'}, tap to show number`
                }
                aria-pressed={isFlipped}
                data-selected={isSelected ? 'true' : 'false'}
                className="flip-card aspect-square min-h-[112px] cursor-pointer focus:outline-none focus-visible:ring-2 focus-visible:ring-[#3F6E5B] rounded-2xl sm:rounded-3xl active:scale-[0.95] transition-transform"
              >
                <span className={`flip-card-inner block ${isFlipped ? 'is-flipped' : ''}`}>
                  {/* Front: N Wooden Beads or N Apples */}
                  <span className="flip-card-face rounded-2xl sm:rounded-3xl bg-[#F7F3EC] border-2 border-[#E3DACB] hover:border-[#C9BEA9] flex items-center justify-center p-2">
                    <svg
                      viewBox="0 0 120 120"
                      className="w-full h-full"
                      data-item-count={points.length}
                      aria-hidden="true"
                    >
                      {tokenStyle === 'beads'
                        ? points.map((pt, itemIdx) => (
                            <g key={itemIdx}>
                              <circle cx={pt.x} cy={pt.y} r={radius} fill={BEAD_COLORS[idx]} />
                              <ellipse
                                cx={pt.x - radius * 0.28}
                                cy={pt.y - radius * 0.3}
                                rx={radius * 0.36}
                                ry={radius * 0.22}
                                transform={`rotate(-24 ${pt.x - radius * 0.28} ${pt.y - radius * 0.3})`}
                                fill="#FFFDF9"
                                opacity="0.24"
                              />
                              <circle
                                cx={pt.x}
                                cy={pt.y}
                                r={radius * 0.24}
                                fill="#3B2E26"
                                opacity="0.24"
                              />
                            </g>
                          ))
                        : points.map((pt, itemIdx) => (
                            <g key={itemIdx}>
                              <path
                                d={`M ${pt.x} ${pt.y - radius * 0.85} Q ${pt.x + radius * 0.14} ${pt.y - radius * 1.25} ${pt.x + radius * 0.32} ${pt.y - radius * 1.32}`}
                                stroke="#6E4F3A"
                                strokeWidth={Math.max(1.8, radius * 0.18)}
                                strokeLinecap="round"
                                fill="none"
                              />
                              <ellipse
                                cx={pt.x + radius * 0.38}
                                cy={pt.y - radius * 1.08}
                                rx={radius * 0.34}
                                ry={radius * 0.17}
                                transform={`rotate(-22 ${pt.x + radius * 0.38} ${pt.y - radius * 1.08})`}
                                fill="#5D8C63"
                              />
                              <circle cx={pt.x} cy={pt.y} r={radius} fill={APPLE_COLOR} />
                              <ellipse
                                cx={pt.x - radius * 0.3}
                                cy={pt.y - radius * 0.28}
                                rx={radius * 0.28}
                                ry={radius * 0.18}
                                transform={`rotate(-24 ${pt.x - radius * 0.3} ${pt.y - radius * 0.28})`}
                                fill="#FFFDF9"
                                opacity="0.24"
                              />
                            </g>
                          ))}
                    </svg>
                  </span>

                  {/* Back: Extra-Large Crisp Number */}
                  <span
                    className={`flip-card-face flip-card-back rounded-2xl sm:rounded-3xl bg-[#FFFDF9] flex items-center justify-center ${
                      isSelected ? 'border-[3px]' : 'border-2'
                    }`}
                    style={{
                      borderColor: isSelected ? accent : '#E3DACB',
                    }}
                  >
                    <span
                      className={`font-display font-bold leading-none tabular-nums ${
                        num === 10
                          ? 'text-[64px] sm:text-[82px] lg:text-[88px]'
                          : 'text-[76px] sm:text-[96px] lg:text-[112px]'
                      }`}
                      style={{ color: accent }}
                    >
                      {num}
                    </span>
                  </span>
                </span>
              </button>
            );
          })}
        </div>

        {/* Gentle Primary Button */}
        <button
          type="button"
          onClick={handleStepButton}
          className="w-full min-h-[68px] rounded-full bg-[#3F6E5B] text-[#FAF7F2] font-display font-semibold text-xl sm:text-2xl flex items-center justify-center gap-3 hover:bg-[#355E4D] active:scale-[0.98] transition-transform cursor-pointer"
        >
          {selected < maxCount ? (
            <>
              <Plus className="w-7 h-7" />
              <span>Tap to Count ({selected + 1})</span>
            </>
          ) : (
            <>
              <RotateCcw className="w-6 h-6" />
              <span>Flip All Back</span>
            </>
          )}
        </button>
      </div>
    </div>
  );
};
