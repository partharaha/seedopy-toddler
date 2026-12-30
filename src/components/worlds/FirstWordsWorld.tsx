import React, { useState } from 'react';
import { Volume2 } from 'lucide-react';
import { pickLabel, WORD_CARDS } from '../../data/curriculum';
import { playChime, speakWord } from '../../lib/sound';
import type { AppSettings, WordCard } from '../../types';
import { WordIllustration } from '../ToddlerArtwork';

interface FirstWordsWorldProps {
  settings: AppSettings;
  onWordTapped: (wordId: string) => void;
}

const CATEGORIES: Array<{ id: 'all' | WordCard['category']; label: string }> = [
  { id: 'all', label: 'All' },
  { id: 'animals', label: 'Animals' },
  { id: 'fruits', label: 'Fruits' },
  { id: 'vehicles', label: 'Vehicles' },
  { id: 'everyday', label: 'Sky & Garden' },
];

export const FirstWordsWorld: React.FC<FirstWordsWorldProps> = ({ settings, onWordTapped }) => {
  const [category, setCategory] = useState<'all' | WordCard['category']>('all');
  const [activeCard, setActiveCard] = useState<WordCard | null>(WORD_CARDS[0]);
  const [bouncingId, setBouncingId] = useState<string | null>(null);

  const visibleCards =
    category === 'all' ? WORD_CARDS : WORD_CARDS.filter((card) => card.category === category);

  const handleTap = (card: WordCard) => {
    setActiveCard(card);
    setBouncingId(card.id);
    window.setTimeout(() => setBouncingId((curr) => (curr === card.id ? null : curr)), 430);

    const word = pickLabel(card.label, settings.language);
    const sound = pickLabel(card.soundCue, settings.language);
    playChime(card.noteFreq, settings.soundEnabled);
    speakWord(`${word}. ${sound}`, settings);
    onWordTapped(card.id);
  };

  return (
    <div className="space-y-6">
      {/* Gentle Category Filter */}
      <div className="flex flex-wrap items-center gap-2" role="group" aria-label="Word categories">
        {CATEGORIES.map((cat) => {
          const isActive = category === cat.id;
          return (
            <button
              key={cat.id}
              type="button"
              onClick={() => setCategory(cat.id)}
              className={`min-h-[44px] px-5 py-2.5 rounded-full text-sm font-semibold transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                isActive
                  ? 'bg-[#3F6E5B] text-[#FAF7F2]'
                  : 'bg-[#EFEAE2] text-[#44403C] hover:bg-[#E5DEC3]'
              }`}
            >
              {cat.label}
            </button>
          );
        })}
      </div>

      {/* Spotlight Banner for the Last Tapped Word */}
      {activeCard && (
        <div
          className="rounded-3xl p-5 sm:p-6 flex flex-col sm:flex-row items-center gap-5 border border-[#E6DFD3] transition-colors"
          style={{ backgroundColor: activeCard.bgTint }}
          aria-live="polite"
        >
          <div className="shrink-0 bg-[#FFFDF9] rounded-2xl p-3 border border-[#EAE2D6]">
            <WordIllustration id={activeCard.id} className="w-24 h-24 sm:w-28 sm:h-28" />
          </div>
          <div className="text-center sm:text-left flex-1 min-w-0">
            <p className="text-3xl sm:text-4xl font-display font-bold tracking-tight text-[#292524]">
              {pickLabel(activeCard.label, settings.language)}
            </p>
            <p className="text-lg sm:text-xl font-medium mt-1" style={{ color: activeCard.accentColor }}>
              {pickLabel(activeCard.soundCue, settings.language)}
            </p>
            {settings.language !== 'en' && (
              <p className="text-sm text-[#78716C] mt-1">
                English: {activeCard.label.en}
              </p>
            )}
          </div>
          <button
            type="button"
            onClick={() => handleTap(activeCard)}
            aria-label={`Say ${pickLabel(activeCard.label, settings.language)} again`}
            className="min-h-[52px] min-w-[52px] px-5 rounded-full bg-[#FFFDF9] border border-[#DFD6C7] text-[#292524] font-semibold text-sm flex items-center gap-2 hover:bg-[#F7F2EA] active:scale-[0.97] transition-transform cursor-pointer shrink-0 whitespace-nowrap"
          >
            <Volume2 className="w-5 h-5" />
            <span>Say it</span>
          </button>
        </div>
      )}

      {/* Big Forgiving Word Card Grid */}
      <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-4 sm:gap-5">
        {visibleCards.map((card) => {
          const isSelected = activeCard?.id === card.id;
          const isBouncing = bouncingId === card.id;
          return (
            <button
              key={card.id}
              type="button"
              onClick={() => handleTap(card)}
              className={`group rounded-3xl p-4 sm:p-5 flex flex-col items-center justify-center gap-3 min-h-[164px] border-2 transition-transform active:scale-[0.96] cursor-pointer ${
                isSelected ? 'border-[#3F6E5B]' : 'border-[#E9E2D7] hover:border-[#C9C0B1]'
              } ${isBouncing ? 'animate-gentle-bounce' : ''}`}
              style={{ backgroundColor: card.bgTint }}
            >
              <WordIllustration
                id={card.id}
                className="w-20 h-20 sm:w-24 sm:h-24 transition-transform group-hover:scale-105"
              />
              {settings.showWordLabels && (
                <span className="font-display font-semibold text-lg text-[#292524] leading-tight">
                  {pickLabel(card.label, settings.language)}
                </span>
              )}
            </button>
          );
        })}
      </div>
    </div>
  );
};
