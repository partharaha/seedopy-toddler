import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowLeft,
  Check,
  Download,
  Plus,
  RotateCcw,
  Trash2,
  Volume2,
  Wand2,
} from 'lucide-react';
import { APP_ICON_PATH, LANGUAGE_META, WORD_CARDS, WORLD_IMAGES } from '../data/curriculum';
import { clearCachedVoiceClips, getCachedVoiceClipCount, speakWord } from '../lib/sound';
import { PWAInstallButton } from './PWAInstallButton';
import { VoiceLabPanel } from './VoiceLabPanel';
import {
  calculateLaunchReadiness,
  calculateTestingReadiness,
  generateLaunchMarkdownBrief,
  PLAY_LIMITS,
  validatePlayStoreListing,
} from '../lib/toddlerRules';
import type {
  AppSettings,
  LaunchPlanState,
  ParentTab,
  ProgressLog,
  SupportedLanguage,
  VoiceName,
  VoiceSource,
  VoiceStyle,
} from '../types';

interface ParentHubProps {
  settings: AppSettings;
  progress: ProgressLog;
  launchPlan: LaunchPlanState;
  onUpdateSettings: (next: AppSettings) => void;
  onResetProgress: () => void;
  onUpdateLaunchPlan: (next: LaunchPlanState) => void;
  onBackToPlay: () => void;
}

interface WordIdeaResponse {
  packTitle: string;
  parentTip: string;
  items: Array<{ word: string; soundOrAction: string; talkPrompt: string }>;
}

const TABS: Array<{ id: ParentTab; label: string }> = [
  { id: 'settings', label: 'Controls' },
  { id: 'voicelab', label: 'Voice Lab' },
  { id: 'progress', label: 'Progress' },
  { id: 'listing', label: 'Play Store Listing' },
  { id: 'launch', label: 'Launch Checklist' },
];

export const ParentHub: React.FC<ParentHubProps> = ({
  settings,
  progress,
  launchPlan,
  onUpdateSettings,
  onResetProgress,
  onUpdateLaunchPlan,
  onBackToPlay,
}) => {
  const [activeTab, setActiveTab] = useState<ParentTab>('settings');

  // Tester form state
  const [testerName, setTesterName] = useState('');
  const [testerEmail, setTesterEmail] = useState('');
  const [testerError, setTesterError] = useState<string | null>(null);

  // AI Store Listing state
  const [aiFocus, setAiFocus] = useState('calm Montessori learning, no ads, offline ready, bilingual words');
  const [isDraftingListing, setIsDraftingListing] = useState(false);
  const [listingAiError, setListingAiError] = useState<string | null>(null);
  const [listingPolicyNote, setListingPolicyNote] = useState<string | null>(null);

  // AI Word Pack state
  const [ideaTheme, setIdeaTheme] = useState('bathtime routine');
  const [isLoadingIdeas, setIsLoadingIdeas] = useState(false);
  const [ideaError, setIdeaError] = useState<string | null>(null);
  const [wordIdeaPack, setWordIdeaPack] = useState<WordIdeaResponse | null>(null);

  const [exportNotice, setExportNotice] = useState<string | null>(null);
  const [cachedClipCount, setCachedClipCount] = useState<number>(0);

  const listingCacheRef = useRef(new Map<string, { title: string; shortDescription: string; fullDescription: string; policyNote?: string }>());
  const wordIdeasCacheRef = useRef(new Map<string, WordIdeaResponse>());
  const aiAbortRef = useRef<{ listing?: AbortController; ideas?: AbortController }>({});

  useEffect(() => {
    let active = true;
    void getCachedVoiceClipCount().then((n) => {
      if (active) setCachedClipCount(n);
    });
    const controllers = aiAbortRef.current;
    return () => {
      active = false;
      controllers.listing?.abort();
      controllers.ideas?.abort();
    };
  }, []);

  const listingIssues = useMemo(() => validatePlayStoreListing(launchPlan.listing), [launchPlan.listing]);
  const readiness = useMemo(() => calculateLaunchReadiness(launchPlan), [launchPlan]);
  const testing = useMemo(() => calculateTestingReadiness(launchPlan), [launchPlan]);

  const totalTaps = Object.values(progress.tapsByWorld).reduce((sum, n) => sum + n, 0);

  const handleToggleChecklist = (id: string) => {
    onUpdateLaunchPlan({
      ...launchPlan,
      checklist: launchPlan.checklist.map((item) =>
        item.id === id ? { ...item, completed: !item.completed } : item,
      ),
    });
  };

  const handleAddTester = (e: React.FormEvent) => {
    e.preventDefault();
    const cleanEmail = testerEmail.trim();
    const cleanName = testerName.trim() || cleanEmail.split('@')[0] || 'Family Tester';
    if (!cleanEmail || !cleanEmail.includes('@')) {
      setTesterError('Please enter a valid Google account email for Play Console testing.');
      return;
    }
    setTesterError(null);
    onUpdateLaunchPlan({
      ...launchPlan,
      testers: [
        ...launchPlan.testers,
        { id: `t-${Date.now()}`, name: cleanName, email: cleanEmail, optedIn: false },
      ],
    });
    setTesterName('');
    setTesterEmail('');
  };

  const handleToggleTester = (id: string) => {
    onUpdateLaunchPlan({
      ...launchPlan,
      testers: launchPlan.testers.map((t) => (t.id === id ? { ...t, optedIn: !t.optedIn } : t)),
    });
  };

  const handleDeleteTester = (id: string) => {
    onUpdateLaunchPlan({
      ...launchPlan,
      testers: launchPlan.testers.filter((t) => t.id !== id),
    });
  };

  const handleDraftListingWithAi = async () => {
    if (isDraftingListing) return;
    const appName = launchPlan.listing.title.split(':')[0] || 'TinySprout';
    const focus = aiFocus.trim();
    const cacheKey = `${appName.toLowerCase()}::${focus.toLowerCase()}`;
    const cached = listingCacheRef.current.get(cacheKey);
    if (cached) {
      setListingAiError(null);
      onUpdateLaunchPlan({
        ...launchPlan,
        listing: {
          ...launchPlan.listing,
          title: cached.title,
          shortDescription: cached.shortDescription,
          fullDescription: cached.fullDescription,
        },
      });
      setListingPolicyNote(cached.policyNote || null);
      return;
    }

    aiAbortRef.current.listing?.abort();
    const controller = new AbortController();
    aiAbortRef.current.listing = controller;

    setIsDraftingListing(true);
    setListingAiError(null);
    setListingPolicyNote(null);
    try {
      const response = await fetch('/api/ai/store-listing', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          appName,
          focus,
          languages: 'English, Spanish, Hindi, French',
        }),
        signal: controller.signal,
      });
      const data = await response.json();
      if (!response.ok) {
        throw new Error(data.error || 'Could not draft listing.');
      }
      const nextListing = {
        title: String(data.title || launchPlan.listing.title).slice(0, 60),
        shortDescription: String(data.shortDescription || launchPlan.listing.shortDescription).slice(0, 140),
        fullDescription: String(data.fullDescription || launchPlan.listing.fullDescription),
        policyNote: data.policyNote ? String(data.policyNote) : undefined,
      };
      listingCacheRef.current.set(cacheKey, nextListing);
      onUpdateLaunchPlan({
        ...launchPlan,
        listing: {
          ...launchPlan.listing,
          title: nextListing.title,
          shortDescription: nextListing.shortDescription,
          fullDescription: nextListing.fullDescription,
        },
      });
      if (nextListing.policyNote) setListingPolicyNote(nextListing.policyNote);
    } catch (err) {
      if (err instanceof DOMException && err.name === 'AbortError') return;
      setListingAiError(err instanceof Error ? err.message : 'Unable to reach the listing assistant right now.');
    } finally {
      if (aiAbortRef.current.listing === controller) {
        aiAbortRef.current.listing = undefined;
      }
      setIsDraftingListing(false);
    }
  };

  const handleGenerateWordIdeas = async (e: React.FormEvent) => {
    e.preventDefault();
    const cleanTheme = ideaTheme.trim();
    if (!cleanTheme || isLoadingIdeas) return;

    const cacheKey = cleanTheme.toLowerCase();
    const cached = wordIdeasCacheRef.current.get(cacheKey);
    if (cached) {
      setIdeaError(null);
      setWordIdeaPack(cached);
      return;
    }

    aiAbortRef.current.ideas?.abort();
    const controller = new AbortController();
    aiAbortRef.current.ideas = controller;

    setIsLoadingIdeas(true);
    setIdeaError(null);
    try {
      const response = await fetch('/api/ai/word-ideas', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ theme: cleanTheme }),
        signal: controller.signal,
      });
      const data = await response.json();
      if (!response.ok) {
        throw new Error(data.error || 'Could not generate ideas.');
      }
      const pack = data as WordIdeaResponse;
      wordIdeasCacheRef.current.set(cacheKey, pack);
      setWordIdeaPack(pack);
    } catch (err) {
      if (err instanceof DOMException && err.name === 'AbortError') return;
      setIdeaError(err instanceof Error ? err.message : 'Unable to reach the idea helper right now.');
    } finally {
      if (aiAbortRef.current.ideas === controller) {
        aiAbortRef.current.ideas = undefined;
      }
      setIsLoadingIdeas(false);
    }
  };

  const handleDownloadBrief = () => {
    const markdown = generateLaunchMarkdownBrief(launchPlan);
    const blob = new Blob([markdown], { type: 'text/markdown;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'tinysprout-google-play-launch-brief.md';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
    setExportNotice('Downloaded tinysprout-google-play-launch-brief.md');
    window.setTimeout(() => setExportNotice(null), 3500);
  };

  const updateListingField = <K extends keyof LaunchPlanState['listing']>(
    key: K,
    value: LaunchPlanState['listing'][K],
  ) => {
    onUpdateLaunchPlan({
      ...launchPlan,
      listing: { ...launchPlan.listing, [key]: value },
    });
  };

  const checklistGroups = Array.from(new Set(launchPlan.checklist.map((i) => i.category)));

  return (
    <div className="space-y-6">
      {/* Header Row */}
      <div className="flex flex-wrap items-center justify-between gap-4 pb-5 border-b border-[#E5DDD0]">
        <div className="space-y-1">
          <button
            type="button"
            onClick={onBackToPlay}
            className="min-h-[44px] -ml-2 px-2 rounded-full text-sm font-medium text-[#57534E] hover:text-[#292524] flex items-center gap-1.5 cursor-pointer"
          >
            <ArrowLeft className="w-4 h-4" />
            <span>Back to toddler play</span>
          </button>
          <h1 className="font-display text-3xl sm:text-4xl font-bold text-[#292524] tracking-tight">
            Grown-Ups &amp; Play Store Hub
          </h1>
          <p className="text-sm text-[#78716C]">
            Parent controls · {readiness.percent}% launch ready ({readiness.completedCount}/{readiness.totalCount} steps) · Stored on device only
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5 shrink-0">
          <PWAInstallButton />
          <button
            type="button"
            onClick={handleDownloadBrief}
            className="min-h-[44px] px-5 rounded-full bg-[#3F6E5B] text-[#FAF7F2] text-sm font-semibold flex items-center gap-2 hover:bg-[#355E4D] cursor-pointer whitespace-nowrap shrink-0"
          >
            <Download className="w-4 h-4" />
            <span>Export Launch Brief</span>
          </button>
        </div>
      </div>

      {exportNotice && (
        <p className="text-sm font-medium text-[#2F5B48] bg-[#E8F1EC] border border-[#CBE0D4] rounded-2xl px-4 py-3" role="status">
          {exportNotice}
        </p>
      )}

      {/* Segmented Tabs */}
      <div
        className="flex flex-wrap items-center gap-1.5 p-1.5 bg-[#EFEAE2] rounded-2xl w-fit"
        role="tablist"
        aria-label="Grown-ups sections"
      >
        {TABS.map((tab) => {
          const isActive = activeTab === tab.id;
          return (
            <button
              key={tab.id}
              type="button"
              role="tab"
              aria-selected={isActive}
              onClick={() => setActiveTab(tab.id)}
              className={`min-h-[44px] px-5 rounded-xl text-sm font-semibold transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                isActive ? 'bg-[#FFFDF9] text-[#292524]' : 'text-[#57534E] hover:text-[#292524]'
              }`}
            >
              {tab.label}
            </button>
          );
        })}
      </div>

      {/* TAB: VOICE LAB */}
      {activeTab === 'voicelab' && <VoiceLabPanel />}

      {/* TAB 1: CONTROLS */}
      {activeTab === 'settings' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <section className="rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 space-y-6">
            <h2 className="font-display text-2xl font-semibold text-[#292524]">Learning Experience</h2>

            <div className="space-y-2">
              <label htmlFor="child-name-input" className="block text-sm font-medium text-[#44403C]">
                Child&apos;s first name (optional, stays only on this device)
              </label>
              <input
                id="child-name-input"
                type="text"
                value={settings.childName}
                onChange={(e) => onUpdateSettings({ ...settings, childName: e.target.value })}
                placeholder="e.g. Maya or Aarav"
                maxLength={24}
                className="w-full min-h-[48px] px-4 rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] text-[#292524] placeholder:text-[#A8A29E] focus:outline-none focus:border-[#3F6E5B]"
              />
            </div>

            <div className="space-y-2">
              <p className="text-sm font-medium text-[#44403C]">Age pacing</p>
              <div className="grid grid-cols-2 gap-3">
                {(
                  [
                    { id: '18-24', title: '18–24 months', desc: '2 big choices in matching' },
                    { id: '24-36', title: '2–3 years', desc: '3 choices in matching' },
                  ] as const
                ).map((mode) => {
                  const active = settings.ageMode === mode.id;
                  return (
                    <button
                      key={mode.id}
                      type="button"
                      onClick={() => onUpdateSettings({ ...settings, ageMode: mode.id })}
                      className={`min-h-[68px] p-4 rounded-2xl border-2 text-left transition-colors cursor-pointer ${
                        active
                          ? 'bg-[#EBF2EE] border-[#3F6E5B] text-[#292524]'
                          : 'bg-[#FAF7F2] border-[#E5DDD0] text-[#57534E] hover:border-[#CFC5B4]'
                      }`}
                    >
                      <span className="block font-semibold text-sm">{mode.title}</span>
                      <span className="block text-xs text-[#78716C] mt-0.5">{mode.desc}</span>
                    </button>
                  );
                })}
              </div>
            </div>

            <div className="space-y-2">
              <p className="text-sm font-medium text-[#44403C]">Spoken word language</p>
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5">
                {(Object.keys(LANGUAGE_META) as SupportedLanguage[]).map((lang) => {
                  const active = settings.language === lang;
                  return (
                    <button
                      key={lang}
                      type="button"
                      onClick={() => onUpdateSettings({ ...settings, language: lang })}
                      className={`min-h-[48px] px-3 rounded-xl border text-sm font-semibold cursor-pointer ${
                        active
                          ? 'bg-[#3F6E5B] text-[#FAF7F2] border-[#3F6E5B]'
                          : 'bg-[#FAF7F2] text-[#44403C] border-[#DDD5C7] hover:border-[#B9B0A0]'
                      }`}
                    >
                      {LANGUAGE_META[lang].native}
                    </button>
                  );
                })}
              </div>
            </div>
          </section>

          <section className="rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 space-y-6">
            <h2 className="font-display text-2xl font-semibold text-[#292524]">Audio &amp; Screen Time</h2>

            <div className="space-y-4">
              <label className="flex items-center justify-between gap-4 min-h-[44px] cursor-pointer">
                <div>
                  <span className="block text-sm font-semibold text-[#292524]">Gentle marimba chimes</span>
                  <span className="block text-xs text-[#78716C]">Soft wooden tone feedback on taps</span>
                </div>
                <input
                  type="checkbox"
                  checked={settings.soundEnabled}
                  onChange={(e) => onUpdateSettings({ ...settings, soundEnabled: e.target.checked })}
                  className="w-5 h-5 accent-[#3F6E5B]"
                />
              </label>

              <label className="flex items-center justify-between gap-4 min-h-[44px] cursor-pointer">
                <div>
                  <span className="block text-sm font-semibold text-[#292524]">Soothing spoken voice</span>
                  <span className="block text-xs text-[#78716C]">
                    {settings.voiceSource === 'offline'
                      ? 'Plays internally on-device with zero external calls'
                      : 'Optional online voice, cached permanently on device after first play'}
                  </span>
                </div>
                <input
                  type="checkbox"
                  checked={settings.speechEnabled}
                  onChange={(e) => onUpdateSettings({ ...settings, speechEnabled: e.target.checked })}
                  className="w-5 h-5 accent-[#3F6E5B]"
                />
              </label>

              <label className="flex items-center justify-between gap-4 min-h-[44px] cursor-pointer">
                <div>
                  <span className="block text-sm font-semibold text-[#292524]">Show printed word labels</span>
                  <span className="block text-xs text-[#78716C]">Helps toddlers connect spoken sounds to text</span>
                </div>
                <input
                  type="checkbox"
                  checked={settings.showWordLabels}
                  onChange={(e) => onUpdateSettings({ ...settings, showWordLabels: e.target.checked })}
                  className="w-5 h-5 accent-[#3F6E5B]"
                />
              </label>
            </div>

            <div className="space-y-3 pt-3 border-t border-[#EEE7DC]">
              <div className="flex items-center justify-between gap-3">
                <p className="text-sm font-medium text-[#44403C]">Voice source (APK offline mode)</p>
                <span className="text-xs font-mono text-[#78716C] tabular-nums">
                  {cachedClipCount} cached
                </span>
              </div>
              <div className="grid grid-cols-2 gap-2">
                {(
                  [
                    { id: 'offline', label: 'On-Device (Offline)' },
                    { id: 'cloud', label: 'Cloud Studio (Optional)' },
                  ] as Array<{ id: VoiceSource; label: string }>
                ).map((src) => {
                  const active = (settings.voiceSource || 'offline') === src.id;
                  return (
                    <button
                      key={src.id}
                      type="button"
                      onClick={() => onUpdateSettings({ ...settings, voiceSource: src.id })}
                      className={`min-h-[44px] px-3 rounded-xl border text-xs font-semibold cursor-pointer ${
                        active
                          ? 'bg-[#3F6E5B] text-[#FAF7F2] border-[#3F6E5B]'
                          : 'bg-[#FAF7F2] text-[#44403C] border-[#DDD5C7] hover:border-[#B9B0A0]'
                      }`}
                    >
                      {src.label}
                    </button>
                  );
                })}
              </div>
              {cachedClipCount > 0 && (
                <button
                  type="button"
                  onClick={async () => {
                    await clearCachedVoiceClips();
                    setCachedClipCount(0);
                  }}
                  className="text-xs font-medium text-[#78716C] underline hover:text-[#292524] cursor-pointer"
                >
                  Clear cached voice clips
                </button>
              )}
            </div>

            <div className="space-y-4 pt-3 border-t border-[#EEE7DC]">
              <div className="flex items-center justify-between gap-3">
                <p className="text-sm font-medium text-[#44403C]">Voice warmth &amp; persona</p>
                <button
                  type="button"
                  onClick={() =>
                    speakWord(
                      settings.language === 'es'
                        ? 'Hola, cariño. ¡Vamos a jugar juntos!'
                        : settings.language === 'hi'
                        ? 'नमस्ते प्यारे बच्चे। चलो साथ में सीखें!'
                        : settings.language === 'fr'
                        ? 'Bonjour mon petit trésor. Jouons doucement ensemble.'
                        : 'Hello, sweetie. Look at the gentle cow. Moo!',
                      { ...settings, speechEnabled: true },
                      { forceRetry: true },
                    )
                  }
                  className="min-h-[40px] px-4 rounded-full bg-[#EFEAE2] text-[#292524] text-xs font-semibold flex items-center gap-1.5 hover:bg-[#E4DDD1] cursor-pointer whitespace-nowrap"
                >
                  <Volume2 className="w-3.5 h-3.5" />
                  <span>Preview Voice</span>
                </button>
              </div>

              <div className="grid grid-cols-3 gap-2">
                {(
                  [
                    { id: 'Kore', label: 'Warm Mama' },
                    { id: 'Zephyr', label: 'Soft Airy' },
                    { id: 'Puck', label: 'Gentle Play' },
                  ] as Array<{ id: VoiceName; label: string }>
                ).map((v) => {
                  const active = settings.voiceName === v.id;
                  return (
                    <button
                      key={v.id}
                      type="button"
                      onClick={() => onUpdateSettings({ ...settings, voiceName: v.id })}
                      className={`min-h-[44px] px-2 rounded-xl border text-xs font-semibold cursor-pointer ${
                        active
                          ? 'bg-[#3F6E5B] text-[#FAF7F2] border-[#3F6E5B]'
                          : 'bg-[#FAF7F2] text-[#44403C] border-[#DDD5C7] hover:border-[#B9B0A0]'
                      }`}
                    >
                      {v.label}
                    </button>
                  );
                })}
              </div>

              <div className="grid grid-cols-3 gap-2">
                {(
                  [
                    { id: 'motherly', label: 'Calm & Loving' },
                    { id: 'whisper', label: 'Bedtime Soft' },
                    { id: 'smiling', label: 'Gently Smiling' },
                  ] as Array<{ id: VoiceStyle; label: string }>
                ).map((st) => {
                  const active = settings.voiceStyle === st.id;
                  return (
                    <button
                      key={st.id}
                      type="button"
                      onClick={() => onUpdateSettings({ ...settings, voiceStyle: st.id })}
                      className={`min-h-[44px] px-2 rounded-xl border text-xs font-semibold cursor-pointer ${
                        active
                          ? 'bg-[#EBF2EE] text-[#292524] border-[#3F6E5B]'
                          : 'bg-[#FAF7F2] text-[#57534E] border-[#DDD5C7] hover:border-[#B9B0A0]'
                      }`}
                    >
                      {st.label}
                    </button>
                  );
                })}
              </div>
            </div>

            <div className="space-y-2 pt-2 border-t border-[#EEE7DC]">
              <div className="flex items-center justify-between text-sm">
                <label htmlFor="speech-rate-range" className="font-medium text-[#44403C]">
                  Voice speaking pace
                </label>
                <span className="font-mono text-[#57534E] tabular-nums">{settings.speechRate.toFixed(2)}x</span>
              </div>
              <input
                id="speech-rate-range"
                type="range"
                min="0.75"
                max="1.15"
                step="0.05"
                value={settings.speechRate}
                onChange={(e) => onUpdateSettings({ ...settings, speechRate: Number(e.target.value) })}
                className="w-full accent-[#3F6E5B]"
              />
            </div>

            <div className="space-y-2 pt-2 border-t border-[#EEE7DC]">
              <p className="text-sm font-medium text-[#44403C]">Gentle wind-down timer</p>
              <div className="grid grid-cols-4 gap-2">
                {([0, 5, 10, 15] as const).map((mins) => {
                  const active = settings.sessionLimitMinutes === mins;
                  return (
                    <button
                      key={mins}
                      type="button"
                      onClick={() => onUpdateSettings({ ...settings, sessionLimitMinutes: mins })}
                      className={`min-h-[44px] rounded-xl border text-sm font-semibold tabular-nums cursor-pointer ${
                        active
                          ? 'bg-[#3F6E5B] text-[#FAF7F2] border-[#3F6E5B]'
                          : 'bg-[#FAF7F2] text-[#44403C] border-[#DDD5C7]'
                      }`}
                    >
                      {mins === 0 ? 'Off' : `${mins} min`}
                    </button>
                  );
                })}
              </div>
            </div>
          </section>
        </div>
      )}

      {/* TAB 2: PROGRESS & CURRICULUM BRAINSTORMER */}
      {activeTab === 'progress' && (
        <div className="space-y-6">
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
            {[
              { label: 'Words explored', value: `${progress.discoveredWords.length}/${WORD_CARDS.length}` },
              { label: 'Letters explored', value: `${progress.discoveredLetters.length}/26` },
              { label: 'Highest count', value: `${progress.highestCount}/10` },
              { label: 'Peekaboos found', value: String(progress.peekaboosFound) },
            ].map((stat) => (
              <div
                key={stat.label}
                className="rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-5"
              >
                <p className="text-sm text-[#78716C]">{stat.label}</p>
                <p className="font-display text-3xl font-bold text-[#292524] mt-1 tabular-nums">
                  {stat.value}
                </p>
              </div>
            ))}
          </div>

          <section className="rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div>
                <h2 className="font-display text-2xl font-semibold text-[#292524]">
                  Device-only discovery log
                </h2>
                <p className="text-sm text-[#78716C]">
                  No cloud account, zero tracking — matches Google Play Families Data Safety standards.
                </p>
              </div>
              <button
                type="button"
                onClick={onResetProgress}
                className="min-h-[44px] px-4 rounded-full bg-[#EFEAE2] text-[#44403C] text-sm font-semibold flex items-center gap-2 hover:bg-[#E4DDD1] cursor-pointer"
              >
                <RotateCcw className="w-4 h-4" />
                <span>Reset log</span>
              </button>
            </div>

            {progress.discoveredWords.length === 0 ? (
              <p className="text-sm text-[#78716C] py-6 text-center rounded-2xl bg-[#FAF7F2] border border-dashed border-[#DFD7C8]">
                No words tapped yet. Open First Words with your toddler to see their discoveries appear here.
              </p>
            ) : (
              <div className="flex flex-wrap gap-2 text-sm text-[#44403C]">
                {progress.discoveredWords.map((id, index) => {
                  const card = WORD_CARDS.find((c) => c.id === id);
                  if (!card) return null;
                  return (
                    <span key={id} className="inline-flex items-center gap-2">
                      <span>{card.label.en}</span>
                      {index < progress.discoveredWords.length - 1 && (
                        <span aria-hidden="true" className="text-[#C7BEB0]">·</span>
                      )}
                    </span>
                  );
                })}
              </div>
            )}
          </section>

          {/* AI Word Pack Brainstormer for Parents */}
          <section className="rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 space-y-4">
            <div>
              <h2 className="font-display text-2xl font-semibold text-[#292524]">
                Plan your next word pack
              </h2>
              <p className="text-sm text-[#78716C]">
                Brainstorm age-appropriate vocabulary and parent talk prompts for future Google Play updates.
              </p>
            </div>
            <form onSubmit={handleGenerateWordIdeas} className="flex flex-col sm:flex-row gap-3">
              <label htmlFor="word-theme-input" className="sr-only">
                Vocabulary pack theme
              </label>
              <input
                id="word-theme-input"
                type="text"
                value={ideaTheme}
                onChange={(e) => setIdeaTheme(e.target.value)}
                placeholder="e.g. kitchen tools, rainy day, bedtime"
                className="flex-1 min-h-[48px] px-4 rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] text-[#292524] focus:outline-none focus:border-[#3F6E5B]"
              />
              <button
                type="submit"
                disabled={isLoadingIdeas}
                className="min-h-[48px] px-5 rounded-full bg-[#3F6E5B] text-[#FAF7F2] text-sm font-semibold flex items-center justify-center gap-2 hover:bg-[#355E4D] disabled:opacity-60 cursor-pointer whitespace-nowrap"
              >
                <Wand2 className="w-4 h-4" />
                <span>{isLoadingIdeas ? 'Thinking…' : 'Suggest Words'}</span>
              </button>
            </form>

            {ideaError && (
              <p className="text-sm text-[#9A3412] bg-[#FEF2F2] border border-[#FECACA] rounded-xl px-4 py-3" role="alert">
                {ideaError}
              </p>
            )}

            {wordIdeaPack && (
              <div className="pt-4 border-t border-[#EEE7DC] space-y-3">
                <div>
                  <h3 className="font-display text-xl font-semibold text-[#292524]">
                    {wordIdeaPack.packTitle}
                  </h3>
                  <p className="text-sm text-[#57534E] mt-1">{wordIdeaPack.parentTip}</p>
                </div>
                <div className="divide-y divide-[#EEE7DC]">
                  {wordIdeaPack.items.map((item) => (
                    <div key={item.word} className="py-3 flex flex-col sm:flex-row sm:items-baseline justify-between gap-2">
                      <span className="font-semibold text-[#292524]">{item.word}</span>
                      <span className="text-sm text-[#3F6E5B]">{item.soundOrAction}</span>
                      <span className="text-sm text-[#78716C] sm:text-right">{item.talkPrompt}</span>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </section>
        </div>
      )}

      {/* TAB 3: PLAY STORE LISTING EDITOR + LIVE PREVIEW */}
      {activeTab === 'listing' && (
        <div className="grid grid-cols-1 xl:grid-cols-12 gap-6 items-start">
          <section className="xl:col-span-7 rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 space-y-5">
            <div className="flex flex-wrap items-start justify-between gap-3">
              <div>
                <h2 className="font-display text-2xl font-semibold text-[#292524]">
                  Store Listing Draft
                </h2>
                <p className="text-sm text-[#78716C]">
                  Live Google Play character limits and Families Policy checks.
                </p>
              </div>
            </div>

            {/* AI Draft Bar */}
            <div className="pb-5 border-b border-[#EEE7DC] space-y-2.5">
              <label htmlFor="ai-focus-input" className="block text-xs font-semibold text-[#57534E]">
                Refine listing with Gemini (focus areas)
              </label>
              <div className="flex flex-col sm:flex-row gap-2.5">
                <input
                  id="ai-focus-input"
                  type="text"
                  value={aiFocus}
                  onChange={(e) => setAiFocus(e.target.value)}
                  className="flex-1 min-h-[44px] px-3.5 rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] text-sm text-[#292524] focus:outline-none focus:border-[#3F6E5B]"
                />
                <button
                  type="button"
                  onClick={handleDraftListingWithAi}
                  disabled={isDraftingListing}
                  className="min-h-[44px] px-5 rounded-full bg-[#3F6E5B] text-[#FAF7F2] text-sm font-semibold flex items-center justify-center gap-2 hover:bg-[#355E4D] disabled:opacity-60 cursor-pointer whitespace-nowrap"
                >
                  <Wand2 className="w-4 h-4" />
                  <span>{isDraftingListing ? 'Drafting…' : 'Draft Copy'}</span>
                </button>
              </div>
              {listingAiError && (
                <p className="text-xs text-[#9A3412]" role="alert">{listingAiError}</p>
              )}
              {listingPolicyNote && (
                <p className="text-xs text-[#2F5B48]">{listingPolicyNote}</p>
              )}
            </div>

            <div className="space-y-4">
              <div>
                <div className="flex justify-between text-sm mb-1.5">
                  <label htmlFor="play-title" className="font-medium text-[#44403C]">App Title</label>
                  <span
                    className={`font-mono text-xs tabular-nums ${
                      launchPlan.listing.title.length > PLAY_LIMITS.titleMax
                        ? 'text-[#B91C1C] font-semibold'
                        : 'text-[#78716C]'
                    }`}
                  >
                    {launchPlan.listing.title.length}/{PLAY_LIMITS.titleMax}
                  </span>
                </div>
                <input
                  id="play-title"
                  type="text"
                  value={launchPlan.listing.title}
                  onChange={(e) => updateListingField('title', e.target.value)}
                  className="w-full min-h-[48px] px-4 rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] text-[#292524] focus:outline-none focus:border-[#3F6E5B]"
                />
              </div>

              <div>
                <div className="flex justify-between text-sm mb-1.5">
                  <label htmlFor="play-short" className="font-medium text-[#44403C]">Short Description</label>
                  <span
                    className={`font-mono text-xs tabular-nums ${
                      launchPlan.listing.shortDescription.length > PLAY_LIMITS.shortDescriptionMax
                        ? 'text-[#B91C1C] font-semibold'
                        : 'text-[#78716C]'
                    }`}
                  >
                    {launchPlan.listing.shortDescription.length}/{PLAY_LIMITS.shortDescriptionMax}
                  </span>
                </div>
                <input
                  id="play-short"
                  type="text"
                  value={launchPlan.listing.shortDescription}
                  onChange={(e) => updateListingField('shortDescription', e.target.value)}
                  className="w-full min-h-[48px] px-4 rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] text-[#292524] focus:outline-none focus:border-[#3F6E5B]"
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label htmlFor="play-package" className="block text-sm font-medium text-[#44403C] mb-1.5">
                    Android Package Name
                  </label>
                  <input
                    id="play-package"
                    type="text"
                    value={launchPlan.listing.packageName}
                    onChange={(e) => updateListingField('packageName', e.target.value)}
                    className="w-full min-h-[48px] px-4 rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] font-mono text-sm text-[#292524] focus:outline-none focus:border-[#3F6E5B]"
                  />
                </div>
                <div>
                  <label htmlFor="play-privacy" className="block text-sm font-medium text-[#44403C] mb-1.5">
                    Privacy Policy URL
                  </label>
                  <input
                    id="play-privacy"
                    type="url"
                    value={launchPlan.listing.privacyPolicyUrl}
                    onChange={(e) => updateListingField('privacyPolicyUrl', e.target.value)}
                    className="w-full min-h-[48px] px-4 rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] text-sm text-[#292524] focus:outline-none focus:border-[#3F6E5B]"
                  />
                </div>
              </div>

              <div>
                <div className="flex justify-between text-sm mb-1.5">
                  <label htmlFor="play-full" className="font-medium text-[#44403C]">Full Description</label>
                  <span className="font-mono text-xs text-[#78716C] tabular-nums">
                    {launchPlan.listing.fullDescription.length}/{PLAY_LIMITS.fullDescriptionMax}
                  </span>
                </div>
                <textarea
                  id="play-full"
                  rows={8}
                  value={launchPlan.listing.fullDescription}
                  onChange={(e) => updateListingField('fullDescription', e.target.value)}
                  className="w-full p-4 rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] text-sm text-[#292524] leading-relaxed focus:outline-none focus:border-[#3F6E5B]"
                />
              </div>

              {listingIssues.length > 0 && (
                <div className="rounded-2xl bg-[#FEF7ED] border border-[#F3D4B2] p-4 space-y-1.5" role="alert">
                  <p className="text-xs font-semibold text-[#9A3412]">Listing checks to address</p>
                  {listingIssues.map((issue, idx) => (
                    <p key={idx} className="text-xs text-[#7C2D12]">
                      {issue.level === 'error' ? 'Error: ' : 'Note: '}
                      {issue.message}
                    </p>
                  ))}
                </div>
              )}
            </div>
          </section>

          {/* Realistic Google Play Store Preview */}
          <aside className="xl:col-span-5 rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 space-y-5">
            <p className="text-xs font-semibold text-[#78716C]">Google Play phone preview</p>

            <div className="rounded-[2rem] border-2 border-[#E2DAD0] bg-[#FFFFFF] overflow-hidden p-5 space-y-5">
              <div className="flex items-start gap-4">
                <img
                  src={APP_ICON_PATH}
                  alt="TinySprout app icon preview"
                  referrerPolicy="no-referrer"
                  className="w-16 h-16 rounded-2xl object-cover border border-[#E6DFD3] shrink-0"
                />
                <div className="min-w-0 flex-1">
                  <h3 className="font-display text-lg font-bold text-[#1C1917] leading-snug break-words">
                    {launchPlan.listing.title || 'App Title'}
                  </h3>
                  <p className="text-xs font-medium text-[#01875F] mt-0.5">
                    {launchPlan.listing.targetAgeLabel}
                  </p>
                  <p className="text-[11px] text-[#78716C] font-mono mt-0.5 truncate">
                    {launchPlan.listing.packageName}
                  </p>
                </div>
              </div>

              <div className="flex items-center justify-between text-center py-2 border-y border-[#F1EDE7] text-xs text-[#57534E]">
                <div>
                  <span className="block font-semibold text-[#1C1917]">No ads</span>
                  <span className="text-[11px] text-[#78716C]">Child safe</span>
                </div>
                <div>
                  <span className="block font-semibold text-[#1C1917]">E</span>
                  <span className="text-[11px] text-[#78716C]">Everyone</span>
                </div>
                <div>
                  <span className="block font-semibold text-[#1C1917]">Offline</span>
                  <span className="text-[11px] text-[#78716C]">Ready</span>
                </div>
              </div>

              <div className="w-full h-10 rounded-full bg-[#01875F] text-white text-sm font-semibold flex items-center justify-center">
                Install
              </div>

              <div className="flex gap-2.5 overflow-x-auto pb-1">
                {[WORLD_IMAGES.words, WORLD_IMAGES.alphabet, WORLD_IMAGES.colors, WORLD_IMAGES.counting, WORLD_IMAGES.peekaboo].map(
                  (src, idx) => (
                    <img
                      key={src}
                      src={src}
                      alt={`TinySprout preview screenshot ${idx + 1}`}
                      referrerPolicy="no-referrer"
                      className="w-36 h-24 rounded-xl object-cover border border-[#E6DFD3] shrink-0"
                    />
                  ),
                )}
              </div>

              <div className="space-y-1.5">
                <p className="text-sm font-semibold text-[#1C1917]">About this app</p>
                <p className="text-xs text-[#57534E] leading-relaxed">
                  {launchPlan.listing.shortDescription}
                </p>
              </div>
            </div>
          </aside>
        </div>
      )}

      {/* TAB 4: LAUNCH CHECKLIST, 12-TESTER TRACKER & ANDROID PATH */}
      {activeTab === 'launch' && (
        <div className="space-y-6">
          {/* Closed Testing Tracker (Personal vs Org) */}
          <section className="rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 space-y-5">
            <div className="flex flex-wrap items-start justify-between gap-4">
              <div>
                <h2 className="font-display text-2xl font-semibold text-[#292524]">
                  Closed Testing Tracker
                </h2>
                <p className="text-sm text-[#78716C]">
                  New personal Google Play developer accounts require 12 opted-in testers continuously for 14 days.
                </p>
              </div>

              <div className="flex items-center gap-1 p-1 bg-[#EFEAE2] rounded-xl">
                {(['personal', 'organization'] as const).map((type) => (
                  <button
                    key={type}
                    type="button"
                    onClick={() => onUpdateLaunchPlan({ ...launchPlan, accountType: type })}
                    className={`min-h-[40px] px-4 rounded-lg text-xs font-semibold capitalize cursor-pointer ${
                      launchPlan.accountType === type ? 'bg-[#FFFDF9] text-[#292524]' : 'text-[#57534E]'
                    }`}
                  >
                    {type}
                  </button>
                ))}
              </div>
            </div>

            {testing.required && (
              <>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 py-3 border-y border-[#EEE7DC]">
                  <div>
                    <p className="text-xs text-[#78716C]">Opted-in testers</p>
                    <p className="font-display text-2xl font-bold text-[#292524] tabular-nums mt-0.5">
                      {testing.optedInCount} / {testing.requiredTesters}
                    </p>
                  </div>
                  <div>
                    <p className="text-xs text-[#78716C]">Days elapsed</p>
                    <p className="font-display text-2xl font-bold text-[#292524] tabular-nums mt-0.5">
                      {testing.daysCompleted} / {testing.requiredDays}
                    </p>
                  </div>
                  <div>
                    <label htmlFor="testing-start" className="block text-xs text-[#78716C]">
                      Closed test start date
                    </label>
                    <input
                      id="testing-start"
                      type="date"
                      value={launchPlan.testingStartDate ? launchPlan.testingStartDate.slice(0, 10) : ''}
                      onChange={(e) =>
                        onUpdateLaunchPlan({
                          ...launchPlan,
                          testingStartDate: e.target.value ? `${e.target.value}T00:00:00Z` : null,
                        })
                      }
                      className="mt-1 min-h-[40px] px-3 rounded-lg bg-[#FAF7F2] border border-[#DDD5C7] text-sm text-[#292524]"
                    />
                  </div>
                </div>

                <form onSubmit={handleAddTester} className="grid grid-cols-1 sm:grid-cols-12 gap-2.5">
                  <input
                    type="text"
                    placeholder="Name (e.g. Aunt Priya)"
                    value={testerName}
                    onChange={(e) => setTesterName(e.target.value)}
                    aria-label="Tester name"
                    className="sm:col-span-4 min-h-[44px] px-3.5 rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] text-sm text-[#292524]"
                  />
                  <input
                    type="email"
                    placeholder="Google Play email"
                    value={testerEmail}
                    onChange={(e) => setTesterEmail(e.target.value)}
                    aria-label="Tester email"
                    className="sm:col-span-5 min-h-[44px] px-3.5 rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] text-sm text-[#292524]"
                  />
                  <button
                    type="submit"
                    className="sm:col-span-3 min-h-[44px] px-4 rounded-xl bg-[#3F6E5B] text-[#FAF7F2] text-sm font-semibold flex items-center justify-center gap-1.5 hover:bg-[#355E4D] cursor-pointer"
                  >
                    <Plus className="w-4 h-4" />
                    <span>Add Tester</span>
                  </button>
                </form>
                {testerError && (
                  <p className="text-xs text-[#9A3412]" role="alert">{testerError}</p>
                )}

                <div className="divide-y divide-[#EEE7DC]">
                  {launchPlan.testers.map((tester) => (
                    <div key={tester.id} className="py-3 flex items-center justify-between gap-3">
                      <label className="flex items-center gap-3 min-w-0 flex-1 cursor-pointer">
                        <input
                          type="checkbox"
                          checked={tester.optedIn}
                          onChange={() => handleToggleTester(tester.id)}
                          className="w-4 h-4 accent-[#3F6E5B] shrink-0"
                        />
                        <span className="text-sm font-medium text-[#292524] truncate">
                          {tester.name}
                        </span>
                        <span className="text-xs text-[#78716C] truncate hidden sm:inline">
                          {tester.email || 'Add email'}
                        </span>
                      </label>
                      <button
                        type="button"
                        onClick={() => handleDeleteTester(tester.id)}
                        aria-label={`Remove ${tester.name}`}
                        className="min-h-[40px] min-w-[40px] rounded-full flex items-center justify-center text-[#78716C] hover:text-[#9A3412] hover:bg-[#F5EFE6] cursor-pointer"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  ))}
                </div>
              </>
            )}
          </section>

          {/* Families Policy Checklist */}
          <section className="rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 space-y-5">
            <div className="flex flex-wrap items-center justify-between gap-4">
              <div>
                <h2 className="font-display text-2xl font-semibold text-[#292524]">
                  Families Policy &amp; Release Checklist
                </h2>
                <p className="text-sm text-[#78716C]">
                  {readiness.completedCount} of {readiness.totalCount} steps complete
                </p>
              </div>
              <span className="font-display text-3xl font-bold text-[#3F6E5B] tabular-nums">
                {readiness.percent}%
              </span>
            </div>

            <div className="w-full h-2.5 rounded-full bg-[#EFEAE2] overflow-hidden">
              <div
                className="h-full bg-[#3F6E5B] rounded-full transition-all duration-300"
                style={{ width: `${readiness.percent}%` }}
              />
            </div>

            <div className="space-y-6 pt-2">
              {checklistGroups.map((group) => (
                <div key={group} className="space-y-2">
                  <h3 className="text-xs font-semibold text-[#78716C]">{group}</h3>
                  <div className="divide-y divide-[#EEE7DC]">
                    {launchPlan.checklist
                      .filter((item) => item.category === group)
                      .map((item) => (
                        <button
                          key={item.id}
                          type="button"
                          onClick={() => handleToggleChecklist(item.id)}
                          aria-pressed={item.completed}
                          className="w-full py-3.5 flex items-start gap-3.5 text-left hover:bg-[#FAF7F2] rounded-xl px-2 -mx-2 transition-colors cursor-pointer"
                        >
                          <span
                            className={`mt-0.5 w-6 h-6 rounded-lg border-2 flex items-center justify-center shrink-0 ${
                              item.completed
                                ? 'bg-[#3F6E5B] border-[#3F6E5B] text-[#FAF7F2]'
                                : 'bg-[#FFFDF9] border-[#CFC5B4]'
                            }`}
                          >
                            {item.completed && <Check className="w-4 h-4" />}
                          </span>
                          <span className="flex-1 min-w-0">
                            <span
                              className={`block text-sm font-semibold ${
                                item.completed ? 'text-[#78716C] line-through' : 'text-[#292524]'
                              }`}
                            >
                              {item.title}
                            </span>
                            <span className="block text-xs text-[#78716C] mt-0.5 leading-relaxed">
                              {item.detail}
                            </span>
                          </span>
                        </button>
                      ))}
                  </div>
                </div>
              ))}
            </div>
          </section>

          {/* How to ship to Google Play */}
          <section className="rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 space-y-4">
            <h2 className="font-display text-2xl font-semibold text-[#292524]">
              Packaging TinySprout for Google Play (.aab)
            </h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-5 pt-2">
              <div className="space-y-1.5">
                <h3 className="font-semibold text-sm text-[#292524]">Fastest: Capacitor / TWA</h3>
                <p className="text-xs text-[#57534E] leading-relaxed">
                  Wrap this exact web app with Capacitor (`npx cap add android`) to get a native Android App Bundle with offline caching, native TTS, and zero ads.
                </p>
              </div>
              <div className="space-y-1.5">
                <h3 className="font-semibold text-sm text-[#292524]">Native: Kotlin + Compose</h3>
                <p className="text-xs text-[#57534E] leading-relaxed">
                  Best for custom recorded parent voices, haptic feedback, and minimal APK size using Jetpack Compose + `MediaPlayer`.
                </p>
              </div>
              <div className="space-y-1.5">
                <h3 className="font-semibold text-sm text-[#292524]">Cross-platform: Flutter</h3>
                <p className="text-xs text-[#57534E] leading-relaxed">
                  Strong choice if you also plan to ship on iOS later with smooth 60fps Lottie/Rive picture-book animations.
                </p>
              </div>
            </div>
          </section>
        </div>
      )}
    </div>
  );
};
