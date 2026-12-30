import React, { useState } from 'react';
import { RotateCcw } from 'lucide-react';
import { PEEKABOO_SPOTS, pickLabel } from '../../data/curriculum';
import { playChime, playGentleCelebration, speakWord } from '../../lib/sound';
import type { AppSettings } from '../../types';
import { PeekabooCoverArt, WordIllustration } from '../ToddlerArtwork';

interface PeekabooWorldProps {
  settings: AppSettings;
  onFound: () => void;
}

export const PeekabooWorld: React.FC<PeekabooWorldProps> = ({ settings, onFound }) => {
  const [revealedIds, setRevealedIds] = useState<string[]>([]);
  const [message, setMessage] = useState<string>('Tap a cozy spot to play peekaboo!');

  const toggleSpot = (spotId: string) => {
    const spot = PEEKABOO_SPOTS.find((s) => s.id === spotId);
    if (!spot) return;
    const isOpen = revealedIds.includes(spotId);

    if (isOpen) {
      setRevealedIds((prev) => prev.filter((id) => id !== spotId));
      playChime(261.63, settings.soundEnabled, 0.2);
      setMessage(`Bye-bye, ${pickLabel(spot.hiddenLabel, settings.language)}!`);
    } else {
      setRevealedIds((prev) => [...prev, spotId]);
      playGentleCelebration(settings.soundEnabled);
      const cue = pickLabel(spot.soundCue, settings.language);
      setMessage(cue);
      speakWord(cue, settings);
      onFound();
    }
  };

  const hideAll = () => {
    setRevealedIds([]);
    setMessage('Everyone is hiding again! Tap to find them.');
    playChime(293.66, settings.soundEnabled, 0.2);
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4 rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] px-6 py-4">
        <p className="font-display text-xl sm:text-2xl font-semibold text-[#292524]" aria-live="polite">
          {message}
        </p>
        <button
          type="button"
          onClick={hideAll}
          className="min-h-[44px] px-5 rounded-full bg-[#EFEAE2] text-[#44403C] text-sm font-semibold flex items-center gap-2 hover:bg-[#E4DDD1] cursor-pointer whitespace-nowrap"
        >
          <RotateCcw className="w-4 h-4" />
          <span>Hide All</span>
        </button>
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-3 gap-4 sm:gap-5">
        {PEEKABOO_SPOTS.map((spot) => {
          const isOpen = revealedIds.includes(spot.id);
          return (
            <button
              key={spot.id}
              type="button"
              onClick={() => toggleSpot(spot.id)}
              aria-expanded={isOpen}
              aria-label={
                isOpen
                  ? `${pickLabel(spot.hiddenLabel, settings.language)} revealed. Tap to hide.`
                  : `Tap ${pickLabel(spot.coverLabel, settings.language)} to play peekaboo`
              }
              className={`rounded-3xl min-h-[210px] p-6 border-2 flex flex-col items-center justify-center gap-3 transition-transform active:scale-[0.96] cursor-pointer ${
                isOpen
                  ? 'border-[#3F6E5B] animate-gentle-pop'
                  : 'border-[#E6DFD3] bg-[#F5EFE6] hover:border-[#C9BFA9]'
              }`}
              style={isOpen ? { backgroundColor: spot.bgTint } : undefined}
            >
              {isOpen ? (
                <>
                  <WordIllustration id={spot.hiddenId} className="w-28 h-28" />
                  <span className="font-display font-bold text-2xl text-[#292524]">
                    {pickLabel(spot.hiddenLabel, settings.language)}
                  </span>
                </>
              ) : (
                <>
                  <div className="animate-gentle-float">
                    <PeekabooCoverArt type={spot.coverType} color={spot.coverColor} />
                  </div>
                  <span className="font-display font-semibold text-lg text-[#57534E]">
                    {pickLabel(spot.coverLabel, settings.language)}
                  </span>
                </>
              )}
            </button>
          );
        })}
      </div>
    </div>
  );
};
