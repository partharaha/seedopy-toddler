import React, { useState } from 'react';
import { ChevronLeft, ChevronRight, Volume2 } from 'lucide-react';
import { ALPHABET_CARDS } from '../../data/alphabet';
import {
  formatAlphabetText,
  formatLetterDisplay,
  getNextAlphabetIndex,
} from '../../lib/toddlerRules';
import { playChime, speakWord } from '../../lib/sound';
import type { AlphabetCard, AppSettings, LetterCaseMode } from '../../types';
import { AlphabetIllustration } from '../AlphabetArtwork';

interface AlphabetWorldProps {
  settings: AppSettings;
  discoveredLetters: string[];
  onLetterTapped: (letter: string) => void;
}

const CASE_MODES: Array<{ id: LetterCaseMode; label: string }> = [
  { id: 'both', label: 'Aa' },
  { id: 'upper', label: 'ABC' },
  { id: 'lower', label: 'abc' },
];

export const AlphabetWorld: React.FC<AlphabetWorldProps> = ({
  settings,
  discoveredLetters,
  onLetterTapped,
}) => {
  const [activeIndex, setActiveIndex] = useState(0);
  const [caseMode, setCaseMode] = useState<LetterCaseMode>('both');
  const [bouncingLetter, setBouncingLetter] = useState<string | null>(null);

  const activeCard = ALPHABET_CARDS[activeIndex];

  const announceCard = (card: AlphabetCard, idx: number) => {
    setActiveIndex(idx);
    setBouncingLetter(card.letter);
    window.setTimeout(
      () => setBouncingLetter((curr) => (curr === card.letter ? null : curr)),
      420,
    );
    playChime(card.noteFreq, settings.soundEnabled);
    speakWord(card.speechPhrase, { ...settings, language: 'en' });
    onLetterTapped(card.letter);
  };

  const stepLetter = (delta: number) => {
    const nextIdx = getNextAlphabetIndex(activeIndex, delta, ALPHABET_CARDS.length);
    announceCard(ALPHABET_CARDS[nextIdx], nextIdx);
  };

  return (
    <div className="space-y-6">
      {/* Case selector + subtle exploration count */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div
          className="flex items-center gap-1.5 p-1.5 bg-[#EFEAE2] rounded-full"
          role="tablist"
          aria-label="Letter case style"
        >
          {CASE_MODES.map((mode) => {
            const active = caseMode === mode.id;
            return (
              <button
                key={mode.id}
                type="button"
                role="tab"
                aria-selected={active}
                onClick={() => setCaseMode(mode.id)}
                className={`min-h-[44px] px-5 rounded-full text-sm font-semibold transition-colors cursor-pointer whitespace-nowrap ${
                  active ? 'bg-[#FFFDF9] text-[#292524]' : 'text-[#57534E] hover:text-[#292524]'
                }`}
              >
                {mode.label}
              </button>
            );
          })}
        </div>

        <p className="text-sm font-medium text-[#78716C] tabular-nums">
          {discoveredLetters.length} of 26 letters explored
        </p>
      </div>

      {/* Big Calm Letter Spotlight — Tappable Picture + One Simple Phrase */}
      <div
        className="rounded-3xl p-6 sm:p-8 border border-[#E6DFD3] flex flex-col md:flex-row items-center gap-6 transition-colors"
        style={{ backgroundColor: activeCard.bgTint }}
        aria-live="polite"
      >
        <button
          type="button"
          onClick={() => announceCard(activeCard, activeIndex)}
          aria-label={`Tap ${activeCard.word} picture to hear ${activeCard.letter} is for ${activeCard.word}`}
          className={`w-36 h-36 sm:w-40 sm:h-40 rounded-3xl bg-[#FFFDF9] border border-[#EAE2D6] flex items-center justify-center shrink-0 transition-transform active:scale-[0.96] cursor-pointer ${
            bouncingLetter === activeCard.letter ? 'animate-gentle-bounce' : ''
          }`}
        >
          <AlphabetIllustration
            id={activeCard.illustrationId || activeCard.lower}
            className="w-28 h-28 sm:w-32 sm:h-32"
          />
        </button>

        <div className="flex-1 text-center md:text-left min-w-0">
          <div className="flex items-baseline justify-center md:justify-start gap-3 flex-wrap">
            <span
              className="font-display text-5xl sm:text-6xl font-bold tracking-tight"
              style={{ color: activeCard.accentColor }}
            >
              {formatLetterDisplay(activeCard.letter, activeCard.lower, caseMode)}
            </span>
            <span className="font-display text-3xl sm:text-4xl font-bold text-[#292524]">
              {formatAlphabetText(activeCard.word, caseMode)}
            </span>
          </div>
          <p className="text-base sm:text-lg font-medium text-[#57534E] mt-1.5">
            {formatAlphabetText(activeCard.phonics, caseMode)}
          </p>
        </div>

        <div className="flex items-center gap-2.5 shrink-0">
          <button
            type="button"
            onClick={() => stepLetter(-1)}
            aria-label="Previous letter"
            className="min-h-[52px] min-w-[52px] rounded-full bg-[#FFFDF9] border border-[#DFD6C7] text-[#292524] flex items-center justify-center hover:bg-[#F7F2EA] active:scale-[0.96] transition-transform cursor-pointer"
          >
            <ChevronLeft className="w-6 h-6" />
          </button>

          <button
            type="button"
            onClick={() => announceCard(activeCard, activeIndex)}
            aria-label={`Say ${activeCard.letter} is for ${activeCard.word}`}
            className="min-h-[52px] px-5 rounded-full bg-[#3F6E5B] text-[#FAF7F2] font-semibold text-sm flex items-center gap-2 hover:bg-[#355E4D] active:scale-[0.96] transition-transform cursor-pointer whitespace-nowrap"
          >
            <Volume2 className="w-5 h-5" />
            <span>Say it</span>
          </button>

          <button
            type="button"
            onClick={() => stepLetter(1)}
            aria-label="Next letter"
            className="min-h-[52px] min-w-[52px] rounded-full bg-[#FFFDF9] border border-[#DFD6C7] text-[#292524] flex items-center justify-center hover:bg-[#F7F2EA] active:scale-[0.96] transition-transform cursor-pointer"
          >
            <ChevronRight className="w-6 h-6" />
          </button>
        </div>
      </div>

      {/* Forgiving A-Z Grid */}
      <div
        className="grid grid-cols-4 sm:grid-cols-6 lg:grid-cols-7 gap-3 sm:gap-4"
        aria-label="A to Z alphabet tiles"
      >
        {ALPHABET_CARDS.map((card, idx) => {
          const isActive = idx === activeIndex;
          const isBouncing = bouncingLetter === card.letter;
          const isSeen = discoveredLetters.includes(card.letter);

          return (
            <button
              key={card.letter}
              type="button"
              onClick={() => announceCard(card, idx)}
              aria-label={`Letter ${card.letter} for ${card.word}`}
              aria-pressed={isActive}
              className={`rounded-2xl sm:rounded-3xl p-3 min-h-[88px] sm:min-h-[96px] flex flex-col items-center justify-center gap-1 border-2 transition-transform active:scale-[0.95] cursor-pointer ${
                isActive
                  ? 'border-[#3F6E5B]'
                  : isSeen
                  ? 'border-[#C9D7CE] hover:border-[#9EB5A7]'
                  : 'border-[#E9E2D7] hover:border-[#C9C0B1]'
              } ${isBouncing ? 'animate-gentle-bounce' : ''}`}
              style={{ backgroundColor: card.bgTint }}
            >
              <span
                className="font-display text-2xl sm:text-3xl font-bold leading-none"
                style={{ color: card.accentColor }}
              >
                {formatLetterDisplay(card.letter, card.lower, caseMode)}
              </span>
              {settings.showWordLabels && (
                <span className="text-[11px] sm:text-xs font-medium text-[#57534E] truncate max-w-full">
                  {formatAlphabetText(card.word, caseMode)}
                </span>
              )}
            </button>
          );
        })}
      </div>
    </div>
  );
};
