/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useEffect, useRef, useState } from 'react';
import { ArrowLeft, Volume2, VolumeX } from 'lucide-react';
import { APP_ICON_PATH, WORLD_IMAGES } from './data/curriculum';
import { formatSessionTimer, resolveAgeCheckDestination, type LandingPhase } from './lib/toddlerRules';
import { setVoiceStatusListener, stopSpeech } from './lib/sound';
import {
  loadProgress,
  loadSettings,
  saveProgress,
  saveSettings,
} from './lib/storage';
import { LandingExperience } from './components/LandingExperience';
import { SleepyWindDown } from './components/SleepyWindDown';
import { MatchWorldGraphic } from './components/ToddlerArtwork';
import { VoiceLabPanel } from './components/VoiceLabPanel';
import { AlphabetWorld } from './components/worlds/AlphabetWorld';
import { ColorsShapesWorld } from './components/worlds/ColorsShapesWorld';
import { CountingWorld } from './components/worlds/CountingWorld';
import { FirstWordsWorld } from './components/worlds/FirstWordsWorld';
import { PeekabooWorld } from './components/worlds/PeekabooWorld';
import { TapMatchWorld } from './components/worlds/TapMatchWorld';
import type { AppSettings, ProgressLog, WorldId } from './types';

const WORLDS: Array<{
  id: Exclude<WorldId, 'home'>;
  title: string;
  subtitle: string;
  bgTint: string;
  image?: string;
}> = [
  {
    id: 'alphabet',
    title: 'A–Z Alphabet',
    subtitle: 'Letters, sounds & words',
    bgTint: '#F4EDE4',
    image: WORLD_IMAGES.alphabet,
  },
  {
    id: 'counting',
    title: 'Count 1 to 10',
    subtitle: 'Beads & musical notes',
    bgTint: '#FBF3E4',
    image: WORLD_IMAGES.counting,
  },
  {
    id: 'words',
    title: 'First Words',
    subtitle: 'Animals, fruits & sounds',
    bgTint: '#EEF2EA',
    image: WORLD_IMAGES.words,
  },
  {
    id: 'colors',
    title: 'Colors & Shapes',
    subtitle: 'Calm wooden blocks',
    bgTint: '#F2ECE1',
    image: WORLD_IMAGES.colors,
  },
  {
    id: 'match',
    title: 'Tap & Match',
    subtitle: 'Gentle discovery game',
    bgTint: '#F4EFE6',
  },
  {
    id: 'peekaboo',
    title: 'Peekaboo Friends',
    subtitle: 'Tap to lift & smile',
    bgTint: '#EDF2F4',
    image: WORLD_IMAGES.peekaboo,
  },
];

function isVoiceLabRoute(): boolean {
  if (typeof window === 'undefined') return false;
  return new URLSearchParams(window.location.search).get('voicelab') === '1';
}

export default function App() {
  const [settings, setSettings] = useState<AppSettings>(() => loadSettings());
  const [progress, setProgress] = useState<ProgressLog>(() => loadProgress());

  const [activeWorld, setActiveWorld] = useState<WorldId>('home');
  const [voiceLabMode, setVoiceLabMode] = useState<boolean>(() => isVoiceLabRoute());
  const [landingPhase, setLandingPhase] = useState<LandingPhase>(() =>
    isVoiceLabRoute() ? 'home' : 'intro',
  );
  const [voiceError, setVoiceError] = useState<string | null>(null);

  const [remainingSeconds, setRemainingSeconds] = useState<number | null>(() =>
    settings.sessionLimitMinutes > 0 ? settings.sessionLimitMinutes * 60 : null,
  );

  const didMountRef = useRef({ settings: false, progress: false });

  useEffect(() => {
    setVoiceStatusListener(({ error }) => setVoiceError(error));
    return () => setVoiceStatusListener(null);
  }, []);

  // Persist to localStorage only after actual updates (debounced in storage.ts)
  useEffect(() => {
    if (!didMountRef.current.settings) {
      didMountRef.current.settings = true;
      return;
    }
    saveSettings(settings);
  }, [settings]);

  useEffect(() => {
    if (!didMountRef.current.progress) {
      didMountRef.current.progress = true;
      return;
    }
    saveProgress(progress);
  }, [progress]);

  // Gentle session wind-down timer
  useEffect(() => {
    if (settings.sessionLimitMinutes === 0 || voiceLabMode || landingPhase !== 'home') return;
    const id = window.setInterval(() => {
      setRemainingSeconds((prev) => {
        if (prev === null) return settings.sessionLimitMinutes * 60;
        return prev > 0 ? prev - 1 : 0;
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [settings.sessionLimitMinutes, voiceLabMode, landingPhase]);

  const isWoundDown =
    !voiceLabMode && landingPhase === 'home' && settings.sessionLimitMinutes > 0 && remainingSeconds === 0;

  const handleRecordWorldTap = (world: Exclude<WorldId, 'home'>, wordId?: string) => {
    setProgress((prev) => {
      const discovered =
        wordId && !prev.discoveredWords.includes(wordId)
          ? [...prev.discoveredWords, wordId]
          : prev.discoveredWords;
      return {
        ...prev,
        tapsByWorld: {
          ...prev.tapsByWorld,
          [world]: (prev.tapsByWorld[world] || 0) + 1,
        },
        discoveredWords: discovered,
        lastPlayedAt: new Date().toISOString(),
      };
    });
  };

  const handleCountChange = (val: number) => {
    setProgress((prev) => ({
      ...prev,
      tapsByWorld: { ...prev.tapsByWorld, counting: prev.tapsByWorld.counting + 1 },
      highestCount: Math.max(prev.highestCount, val),
      lastPlayedAt: new Date().toISOString(),
    }));
  };

  const handlePeekabooFound = () => {
    setProgress((prev) => ({
      ...prev,
      tapsByWorld: { ...prev.tapsByWorld, peekaboo: prev.tapsByWorld.peekaboo + 1 },
      peekaboosFound: prev.peekaboosFound + 1,
      lastPlayedAt: new Date().toISOString(),
    }));
  };

  const handleMatchSolved = () => {
    setProgress((prev) => ({
      ...prev,
      tapsByWorld: { ...prev.tapsByWorld, match: prev.tapsByWorld.match + 1 },
      matchesCompleted: prev.matchesCompleted + 1,
      lastPlayedAt: new Date().toISOString(),
    }));
  };

  const handleToggleMute = () => {
    const turningOn = !settings.soundEnabled;
    if (!turningOn) stopSpeech();
    setSettings((prev) => ({ ...prev, soundEnabled: turningOn, speechEnabled: turningOn }));
  };

  const handleResetTimer = () => {
    if (settings.sessionLimitMinutes > 0) {
      setRemainingSeconds(settings.sessionLimitMinutes * 60);
    }
    setActiveWorld('home');
  };

  const handleLetterTapped = (letter: string) => {
    setProgress((prev) => ({
      ...prev,
      tapsByWorld: {
        ...prev.tapsByWorld,
        alphabet: (prev.tapsByWorld.alphabet || 0) + 1,
      },
      discoveredLetters: prev.discoveredLetters.includes(letter)
        ? prev.discoveredLetters
        : [...prev.discoveredLetters, letter],
      lastPlayedAt: new Date().toISOString(),
    }));
  };

  const currentWorldMeta = WORLDS.find((w) => w.id === activeWorld);

  return (
    <div className="min-h-screen bg-[#FAF7F2] text-[#292524] flex flex-col">
      {/* Compact, Calm Top Bar */}
      <header className="sticky top-0 z-30 bg-[#FAF7F2]/92 backdrop-blur-md border-b border-[#EAE2D6]">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between gap-4">
          <div className="flex items-center gap-3 min-w-0">
            {(activeWorld !== 'home' || voiceLabMode) ? (
              <button
                type="button"
                onClick={() => {
                  setVoiceLabMode(false);
                  setActiveWorld('home');
                  if (window.location.search.includes('voicelab')) {
                    window.history.replaceState({}, '', window.location.pathname);
                  }
                }}
                aria-label="Back to home worlds"
                className="min-h-[44px] px-3 rounded-full bg-[#EFEAE2] text-[#292524] font-semibold text-sm flex items-center gap-1.5 hover:bg-[#E4DDD1] cursor-pointer whitespace-nowrap shrink-0"
              >
                <ArrowLeft className="w-4 h-4" />
                <span>Home</span>
              </button>
            ) : (
              <button
                type="button"
                onClick={() => setActiveWorld('home')}
                className="flex items-center gap-2.5 min-h-[44px] cursor-pointer whitespace-nowrap shrink-0"
              >
                <img
                  src={APP_ICON_PATH}
                  alt="TinySprout icon"
                  referrerPolicy="no-referrer"
                  className="w-9 h-9 rounded-xl object-cover border border-[#E5DDD0]"
                />
                <span className="font-display text-xl font-bold tracking-tight text-[#292524]">
                  TinySprout
                </span>
              </button>
            )}
          </div>

          <div className="hidden sm:flex items-center gap-3 text-xs font-medium text-[#78716C]">
            {voiceLabMode ? (
              <span className="font-display text-base font-semibold text-[#44403C]">
                ElevenLabs Voice Lab
              </span>
            ) : currentWorldMeta ? (
              <span className="font-display text-base font-semibold text-[#44403C]">
                {currentWorldMeta.title}
              </span>
            ) : landingPhase !== 'home' ? (
              <span>No ads · Calm play</span>
            ) : settings.sessionLimitMinutes > 0 && remainingSeconds !== null ? (
              <span className="font-mono tabular-nums">
                {formatSessionTimer(remainingSeconds)} left
              </span>
            ) : (
              <span>No ads · Calm play</span>
            )}
          </div>

          <div className="flex items-center gap-2 shrink-0">
            <button
              type="button"
              onClick={handleToggleMute}
              aria-label={settings.soundEnabled ? 'Mute sound' : 'Turn sound on'}
              aria-pressed={!settings.soundEnabled}
              className="min-h-[44px] min-w-[44px] rounded-full bg-[#EFEAE2] text-[#44403C] flex items-center justify-center hover:bg-[#E4DDD1] cursor-pointer"
            >
              {settings.soundEnabled ? <Volume2 className="w-5 h-5" /> : <VolumeX className="w-5 h-5" />}
            </button>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 max-w-6xl w-full mx-auto px-4 sm:px-6 py-6 sm:py-10">
        {voiceError && !voiceLabMode && (
          <div
            role="alert"
            className="mb-5 rounded-2xl bg-[#FEF7ED] border border-[#F3D4B2] px-4 py-3 flex items-center justify-between gap-4 text-sm text-[#7C2D12]"
          >
            <span>{voiceError}</span>
            <button
              type="button"
              onClick={() => setVoiceError(null)}
              className="text-xs font-semibold underline cursor-pointer shrink-0"
            >
              Dismiss
            </button>
          </div>
        )}
        {voiceLabMode ? (
          <div className="space-y-6">
            <div className="space-y-1">
              <h1 className="font-display text-3xl sm:text-4xl font-bold tracking-tight text-[#292524]">
                ElevenLabs Voice Lab
              </h1>
              <p className="text-sm text-[#57534E]">
                Audition warm toddler voice samples, refine stability &amp; speed, and download approved MP3 clips for your offline APK.
              </p>
            </div>
            <VoiceLabPanel />
          </div>
        ) : landingPhase !== 'home' ? (
          <LandingExperience
            phase={landingPhase}
            onIntroComplete={() => setLandingPhase('ageCheck')}
            onSelectAgeResponse={(isToddler) => setLandingPhase(resolveAgeCheckDestination(isToddler))}
            onReturnToAgeCheck={() => setLandingPhase('ageCheck')}
          />
        ) : isWoundDown ? (
          <SleepyWindDown
            childName={settings.childName}
            onRequestMoreTime={handleResetTimer}
          />
        ) : activeWorld === 'home' ? (
          <div className="space-y-8 sm:space-y-10">
            <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
              <div className="space-y-1.5">
                <h1 className="font-display text-4xl sm:text-5xl font-bold tracking-tight text-[#292524]">
                  {settings.childName ? `Hello, ${settings.childName}!` : 'Hello, little explorer!'}
                </h1>
                <p className="text-lg text-[#57534E]">
                  Tap a picture book world to listen, count, and play.
                </p>
              </div>
              <p className="text-sm text-[#78716C] whitespace-nowrap">
                {settings.ageMode === '18-24' ? '18–24 mo mode' : '2–3 yrs mode'} · Zero ads
              </p>
            </div>

            {/* Symmetric 3×2 Storybook World Grid */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
              {WORLDS.map((world) => (
                <button
                  key={world.id}
                  type="button"
                  onClick={() => setActiveWorld(world.id)}
                  className="group rounded-3xl overflow-hidden border border-[#E5DDD0] text-left flex flex-col transition-transform hover:-translate-y-0.5 active:scale-[0.98] cursor-pointer"
                  style={{ backgroundColor: world.bgTint }}
                >
                  <div className="aspect-[4/3] lg:h-48 w-full overflow-hidden bg-[#F3EDE2] shrink-0">
                    {world.image ? (
                      <img
                        src={world.image}
                        alt={world.title}
                        referrerPolicy="no-referrer"
                        className="w-full h-full object-cover transition-transform duration-300 group-hover:scale-[1.03]"
                      />
                    ) : (
                      <MatchWorldGraphic />
                    )}
                  </div>
                  <div className="p-5 flex flex-col justify-center">
                    <h2 className="font-display text-2xl font-bold text-[#292524]">
                      {world.title}
                    </h2>
                    <p className="text-sm text-[#57534E] mt-1">{world.subtitle}</p>
                  </div>
                </button>
              ))}
            </div>
          </div>
        ) : activeWorld === 'words' ? (
          <FirstWordsWorld
            settings={settings}
            onWordTapped={(wordId) => handleRecordWorldTap('words', wordId)}
          />
        ) : activeWorld === 'alphabet' ? (
          <AlphabetWorld
            settings={settings}
            discoveredLetters={progress.discoveredLetters}
            onLetterTapped={handleLetterTapped}
          />
        ) : activeWorld === 'colors' ? (
          <ColorsShapesWorld
            settings={settings}
            onExplore={() => handleRecordWorldTap('colors')}
          />
        ) : activeWorld === 'counting' ? (
          <CountingWorld settings={settings} onCountChange={handleCountChange} />
        ) : activeWorld === 'peekaboo' ? (
          <PeekabooWorld settings={settings} onFound={handlePeekabooFound} />
        ) : (
          <TapMatchWorld settings={settings} onMatchSolved={handleMatchSolved} />
        )}
      </main>

      <footer className="py-5 px-4 text-center text-xs text-[#8C847A]">
        TinySprout · Calm early learning with zero ads
      </footer>
    </div>
  );
}
