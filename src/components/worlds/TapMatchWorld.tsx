import React, { useEffect, useMemo, useRef, useState } from 'react';
import { Volume2, ArrowRight } from 'lucide-react';
import { pickLabel, WORD_CARDS } from '../../data/curriculum';
import { buildTapMatchPrompts, getMatchChoices } from '../../lib/toddlerRules';
import { playGentleCelebration, playSoftNudge, speakWord, stopSpeech } from '../../lib/sound';
import type { AppSettings } from '../../types';
import { WordIllustration } from '../ToddlerArtwork';

interface TapMatchWorldProps {
  settings: AppSettings;
  onMatchSolved: () => void;
}

export const TapMatchWorld: React.FC<TapMatchWorldProps> = ({ settings, onMatchSolved }) => {
  const [round, setRound] = useState(0);
  const [solved, setSolved] = useState(false);
  const [gentleHintId, setGentleHintId] = useState<string | null>(null);
  const [promptText, setPromptText] = useState<string | null>(null);

  const target = WORD_CARDS[(round * 3) % WORD_CARDS.length];
  const choices = useMemo(
    () => getMatchChoices(WORD_CARDS, target.id, settings.ageMode, round * 5 + 2),
    [target.id, settings.ageMode, round],
  );

  const targetName = pickLabel(target.label, settings.language);
  const targetSoundCue = pickLabel(target.soundCue, settings.language);
  const prompts = useMemo(
    () => buildTapMatchPrompts(targetName, targetSoundCue),
    [targetName, targetSoundCue],
  );

  const settingsRef = useRef(settings);
  settingsRef.current = settings;

  // Ask the question automatically when entering Tap & Match or advancing to each new round
  useEffect(() => {
    speakWord(prompts.question, settingsRef.current);
    return () => {
      stopSpeech();
    };
  }, [round, prompts.question]);

  const handleListen = () => {
    speakWord(solved ? prompts.celebration : prompts.question, settings);
  };

  const handlePick = (choiceId: string) => {
    if (solved) return;
    if (choiceId === target.id) {
      setSolved(true);
      setGentleHintId(null);
      setPromptText(`Yay! You found ${targetName}!`);
      playGentleCelebration(settings.soundEnabled);
      speakWord(prompts.celebration, settings);
      onMatchSolved();
    } else {
      // Gentle toddler-safe nudge — no red buzzer, no penalties
      setGentleHintId(choiceId);
      setPromptText(prompts.nudge);
      playSoftNudge(settings.soundEnabled);
      speakWord(prompts.nudge, settings);
      window.setTimeout(() => setGentleHintId((curr) => (curr === choiceId ? null : curr)), 500);
    }
  };

  const nextRound = () => {
    setRound((prev) => prev + 1);
    setSolved(false);
    setGentleHintId(null);
    setPromptText(null);
  };

  return (
    <div className="space-y-6">
      <div className="rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 sm:p-8 flex flex-col sm:flex-row items-center justify-between gap-4">
        <div className="text-center sm:text-left">
          <p className="text-sm font-medium text-[#78716C]">
            {settings.ageMode === '18-24' ? '2-choice mode · 18–24 mo' : '3-choice mode · 2–3 yrs'}
          </p>
          <h2 className="font-display text-3xl sm:text-4xl font-bold text-[#292524] mt-1" aria-live="polite">
            {promptText ?? prompts.question}
          </h2>
        </div>

        <div className="flex items-center gap-3 shrink-0">
          <button
            type="button"
            onClick={handleListen}
            className="min-h-[52px] px-5 rounded-full bg-[#EFEAE2] text-[#292524] font-semibold text-sm flex items-center gap-2 hover:bg-[#E4DDD1] cursor-pointer whitespace-nowrap"
          >
            <Volume2 className="w-5 h-5" />
            <span>{solved ? 'Say Again' : 'Hear Question'}</span>
          </button>

          {solved && (
            <button
              type="button"
              onClick={nextRound}
              className="min-h-[52px] px-6 rounded-full bg-[#3F6E5B] text-[#FAF7F2] font-semibold text-sm flex items-center gap-2 hover:bg-[#355E4D] cursor-pointer whitespace-nowrap"
            >
              <span>Next</span>
              <ArrowRight className="w-5 h-5" />
            </button>
          )}
        </div>
      </div>

      {/* Big forgiving choices */}
      <div
        className={`grid gap-5 ${
          choices.length === 2 ? 'grid-cols-1 sm:grid-cols-2' : 'grid-cols-1 sm:grid-cols-3'
        }`}
      >
        {choices.map((card) => {
          const isMatch = solved && card.id === target.id;
          const isNudged = gentleHintId === card.id;
          return (
            <button
              key={card.id}
              type="button"
              onClick={() => handlePick(card.id)}
              aria-label={`Choose ${pickLabel(card.label, settings.language)}`}
              className={`rounded-3xl min-h-[240px] p-8 border-2 flex flex-col items-center justify-center gap-4 transition-all active:scale-[0.96] cursor-pointer ${
                isMatch
                  ? 'border-[#3F6E5B] animate-gentle-bounce'
                  : isNudged
                  ? 'border-[#D49A3A] opacity-80'
                  : 'border-[#E6DFD3] hover:border-[#C2B7A5]'
              }`}
              style={{ backgroundColor: card.bgTint }}
            >
              <WordIllustration id={card.id} className="w-32 h-32" />
              {settings.showWordLabels && (
                <span className="font-display font-bold text-2xl text-[#292524]">
                  {pickLabel(card.label, settings.language)}
                </span>
              )}
              {isMatch && (
                <span className="text-base font-semibold text-[#3F6E5B]">
                  {targetSoundCue}
                </span>
              )}
            </button>
          );
        })}
      </div>
    </div>
  );
};
