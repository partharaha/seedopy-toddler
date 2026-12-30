import React, { useEffect, useMemo, useRef, useState } from 'react';
import { Check, Download, KeyRound, Play, RefreshCw, Square, Volume2 } from 'lucide-react';

interface ElevenLabsVoice {
  id: string;
  name: string;
  accent: string;
  character: string;
  source: string;
}

interface AuditionSample {
  id: string;
  category: string;
  filename: string;
  text: string;
}

const DEFAULT_SAMPLES: AuditionSample[] = [
  {
    id: 'greeting',
    category: 'Welcome',
    filename: 'welcome_greeting.mp3',
    text: "Hello, sweetie. Let's learn and play together.",
  },
  {
    id: 'cow',
    category: 'First Words',
    filename: 'word_cow.mp3',
    text: 'Cow. Moo! What a gentle cow.',
  },
  {
    id: 'alphabet_a',
    category: 'A–Z Alphabet',
    filename: 'letter_a.mp3',
    text: 'A is for Apple. Ah, ah, apple.',
  },
  {
    id: 'counting',
    category: 'Count 1 to 10',
    filename: 'count_three.mp3',
    text: 'One, two, three little stars.',
  },
  {
    id: 'peekaboo',
    category: 'Peekaboo',
    filename: 'peekaboo_bunny.mp3',
    text: 'Peekaboo! I see little bunny!',
  },
];

const APPROVAL_STORAGE_KEY = 'tinysprout.elevenlabs.approvals.v1';

export const VoiceLabPanel: React.FC = () => {
  const [configured, setConfigured] = useState<boolean | null>(null);
  const [voices, setVoices] = useState<ElevenLabsVoice[]>([]);
  const [loadingStatus, setLoadingStatus] = useState(true);
  const [loadingAccountVoices, setLoadingAccountVoices] = useState(false);

  const [selectedVoiceId, setSelectedVoiceId] = useState('EXAVITQu4vr4xnSDxMaL');
  const [modelId, setModelId] = useState<'eleven_multilingual_v2' | 'eleven_flash_v2_5'>(
    'eleven_multilingual_v2',
  );
  const [outputFormat, setOutputFormat] = useState<'mp3_44100_64' | 'mp3_22050_32'>('mp3_44100_64');
  const [stability, setStability] = useState(0.72);
  const [similarityBoost, setSimilarityBoost] = useState(0.75);
  const [style, setStyle] = useState(0.18);
  const [speed, setSpeed] = useState(0.88);

  const [customText, setCustomText] = useState('Good job, little explorer! You found the red apple.');
  const [generatingId, setGeneratingId] = useState<string | null>(null);
  const [playingId, setPlayingId] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const [clipUrls, setClipUrls] = useState<Record<string, { url: string; bytes: number }>>({});
  const [approvedIds, setApprovedIds] = useState<string[]>(() => {
    try {
      const raw = window.localStorage.getItem(APPROVAL_STORAGE_KEY);
      return raw ? (JSON.parse(raw) as string[]) : [];
    } catch {
      return [];
    }
  });

  const audioRef = useRef<HTMLAudioElement | null>(null);
  const urlsRef = useRef<string[]>([]);

  useEffect(() => {
    return () => {
      audioRef.current?.pause();
      for (const u of urlsRef.current) {
        URL.revokeObjectURL(u);
      }
    };
  }, []);

  useEffect(() => {
    try {
      window.localStorage.setItem(APPROVAL_STORAGE_KEY, JSON.stringify(approvedIds));
    } catch {
      // ignore storage errors
    }
  }, [approvedIds]);

  const checkStatus = async () => {
    setLoadingStatus(true);
    setError(null);
    try {
      const res = await fetch('/api/elevenlabs/status');
      const data = (await res.json()) as { configured?: boolean; voices?: ElevenLabsVoice[] };
      setConfigured(Boolean(data.configured));
      if (Array.isArray(data.voices) && data.voices.length > 0) {
        setVoices(data.voices);
        setSelectedVoiceId((prev) =>
          data.voices!.some((v) => v.id === prev) ? prev : data.voices![0].id,
        );
      }
    } catch {
      setConfigured(false);
      setError('Could not check ElevenLabs connection status.');
    } finally {
      setLoadingStatus(false);
    }
  };

  useEffect(() => {
    void checkStatus();
  }, []);

  const handleLoadAccountVoices = async () => {
    setLoadingAccountVoices(true);
    setError(null);
    try {
      const res = await fetch('/api/elevenlabs/voices');
      const data = (await res.json()) as { voices?: ElevenLabsVoice[]; error?: string };
      if (!res.ok) {
        throw new Error(data.error || 'Could not load account voices.');
      }
      if (Array.isArray(data.voices) && data.voices.length > 0) {
        setVoices(data.voices);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to fetch voices.');
    } finally {
      setLoadingAccountVoices(false);
    }
  };

  const settingsKey = useMemo(
    () => `${selectedVoiceId}::${modelId}::${outputFormat}::${stability}::${similarityBoost}::${style}::${speed}`,
    [selectedVoiceId, modelId, outputFormat, stability, similarityBoost, style, speed],
  );

  const selectedVoice = voices.find((v) => v.id === selectedVoiceId);

  const stopAudio = () => {
    if (audioRef.current) {
      audioRef.current.pause();
      audioRef.current.currentTime = 0;
    }
    setPlayingId(null);
  };

  const playUrl = (id: string, url: string) => {
    stopAudio();
    const audio = new Audio(url);
    audioRef.current = audio;
    audio.onended = () => setPlayingId((curr) => (curr === id ? null : curr));
    audio.onerror = () => setPlayingId((curr) => (curr === id ? null : curr));
    setPlayingId(id);
    audio.play().catch(() => setPlayingId(null));
  };

  const handlePlaySample = async (sample: AuditionSample) => {
    const cleanText = sample.text.trim();
    if (!cleanText) return;

    if (playingId === sample.id) {
      stopAudio();
      return;
    }

    const cacheKey = `${settingsKey}::${cleanText}`;
    const cached = clipUrls[cacheKey];
    if (cached) {
      playUrl(sample.id, cached.url);
      return;
    }

    setGeneratingId(sample.id);
    setError(null);
    try {
      const res = await fetch('/api/elevenlabs/tts', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          text: cleanText,
          voiceId: selectedVoiceId,
          modelId,
          outputFormat,
          stability,
          similarityBoost,
          style,
          speed,
        }),
      });

      if (!res.ok) {
        let msg = 'Could not generate sample audio.';
        try {
          const errJson = (await res.json()) as { error?: string };
          if (errJson?.error) msg = errJson.error;
        } catch {
          // ignore JSON parse error
        }
        throw new Error(msg);
      }

      const blob = await res.blob();
      const url = URL.createObjectURL(blob);
      urlsRef.current.push(url);
      setClipUrls((prev) => ({ ...prev, [cacheKey]: { url, bytes: blob.size } }));
      playUrl(sample.id, url);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to generate ElevenLabs sample.');
    } finally {
      setGeneratingId(null);
    }
  };

  const toggleApprove = (id: string) => {
    setApprovedIds((prev) => (prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]));
  };

  const handleDownload = (sample: AuditionSample, url: string) => {
    const link = document.createElement('a');
    link.href = url;
    link.download = `${(selectedVoice?.name || 'voice').toLowerCase()}_${sample.filename}`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  const allSamples: AuditionSample[] = [
    ...DEFAULT_SAMPLES,
    {
      id: 'custom',
      category: 'Custom Phrase',
      filename: 'custom_sample.mp3',
      text: customText,
    },
  ];

  return (
    <div className="space-y-6">
      {/* Status / Setup Banner */}
      {!loadingStatus && !configured && (
        <section className="rounded-3xl bg-[#FEF7ED] border border-[#F3D4B2] p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="space-y-1.5">
            <h2 className="font-display text-lg font-bold text-[#7C2D12] flex items-center gap-2">
              <KeyRound className="w-4 h-4 shrink-0" />
              <span>Connect your ElevenLabs key to generate samples</span>
            </h2>
            <p className="text-sm text-[#7C2D12]/90 max-w-2xl">
              Add <span className="font-mono font-semibold">ELEVENLABS_API_KEY</span> in{' '}
              <strong>Settings &gt; Secrets</strong>. Once saved, click Recheck to audition soothing
              voices below and download approved MP3 files for your offline APK.
            </p>
          </div>
          <button
            type="button"
            onClick={checkStatus}
            className="min-h-[44px] px-5 rounded-full bg-[#7C2D12] text-[#FFFDF9] text-sm font-semibold flex items-center gap-2 hover:bg-[#6B2510] cursor-pointer shrink-0"
          >
            <RefreshCw className="w-4 h-4" />
            <span>Recheck</span>
          </button>
        </section>
      )}

      {error && (
        <div
          role="alert"
          className="rounded-2xl bg-[#FEF2F2] border border-[#FECACA] px-4 py-3 text-sm text-[#991B1B]"
        >
          {error}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Voice & Refinement Controls */}
        <section className="lg:col-span-5 rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 space-y-5">
          <div className="flex items-center justify-between gap-3">
            <div>
              <h2 className="font-display text-2xl font-semibold text-[#292524]">Voice &amp; Tone</h2>
              <p className="text-xs text-[#78716C] mt-0.5">
                {configured ? 'ElevenLabs connected (cached server-side)' : 'Preview curated presets below'}
              </p>
            </div>
            {configured && (
              <button
                type="button"
                onClick={handleLoadAccountVoices}
                disabled={loadingAccountVoices}
                className="min-h-[38px] px-3 rounded-full bg-[#EFEAE2] text-[#292524] text-xs font-semibold hover:bg-[#E4DDD1] cursor-pointer disabled:opacity-60 whitespace-nowrap"
              >
                {loadingAccountVoices ? 'Loading...' : 'Sync Account Voices'}
              </button>
            )}
          </div>

          <div className="space-y-2">
            {voices.map((voice) => {
              const active = voice.id === selectedVoiceId;
              return (
                <button
                  key={voice.id}
                  type="button"
                  onClick={() => setSelectedVoiceId(voice.id)}
                  className={`w-full text-left rounded-2xl border px-4 py-3 transition-colors cursor-pointer ${
                    active
                      ? 'bg-[#EBF2EE] border-[#3F6E5B]'
                      : 'bg-[#FAF7F2] border-[#E5DDD0] hover:border-[#C7BDAE]'
                  }`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-semibold text-sm text-[#292524]">{voice.name}</span>
                    <span className="text-[11px] font-medium text-[#78716C]">{voice.accent}</span>
                  </div>
                  <p className="text-xs text-[#57534E] mt-0.5">{voice.character}</p>
                </button>
              );
            })}
          </div>

          <div className="space-y-4 pt-3 border-t border-[#EEE7DC]">
            <div className="grid grid-cols-2 gap-2">
              <label className="space-y-1 text-xs font-medium text-[#44403C]">
                <span>Model</span>
                <select
                  value={modelId}
                  onChange={(e) =>
                    setModelId(e.target.value as 'eleven_multilingual_v2' | 'eleven_flash_v2_5')
                  }
                  className="w-full min-h-[40px] rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] px-2.5 text-xs text-[#292524]"
                >
                  <option value="eleven_multilingual_v2">Multilingual v2 (Warmest)</option>
                  <option value="eleven_flash_v2_5">Flash v2.5 (Fast/Light)</option>
                </select>
              </label>
              <label className="space-y-1 text-xs font-medium text-[#44403C]">
                <span>Export Quality</span>
                <select
                  value={outputFormat}
                  onChange={(e) =>
                    setOutputFormat(e.target.value as 'mp3_44100_64' | 'mp3_22050_32')
                  }
                  className="w-full min-h-[40px] rounded-xl bg-[#FAF7F2] border border-[#DDD5C7] px-2.5 text-xs text-[#292524]"
                >
                  <option value="mp3_44100_64">64 kbps (Audition)</option>
                  <option value="mp3_22050_32">32 kbps (Tiny APK)</option>
                </select>
              </label>
            </div>

            <label className="block space-y-1">
              <div className="flex justify-between text-xs font-medium text-[#44403C]">
                <span>Calm stability</span>
                <span className="font-mono tabular-nums text-[#78716C]">{stability.toFixed(2)}</span>
              </div>
              <input
                type="range"
                min={0.3}
                max={0.95}
                step={0.01}
                value={stability}
                onChange={(e) => setStability(Number(e.target.value))}
                className="w-full accent-[#3F6E5B]"
              />
            </label>

            <label className="block space-y-1">
              <div className="flex justify-between text-xs font-medium text-[#44403C]">
                <span>Voice clarity</span>
                <span className="font-mono tabular-nums text-[#78716C]">{similarityBoost.toFixed(2)}</span>
              </div>
              <input
                type="range"
                min={0.3}
                max={1}
                step={0.01}
                value={similarityBoost}
                onChange={(e) => setSimilarityBoost(Number(e.target.value))}
                className="w-full accent-[#3F6E5B]"
              />
            </label>

            <label className="block space-y-1">
              <div className="flex justify-between text-xs font-medium text-[#44403C]">
                <span>Warm expressiveness</span>
                <span className="font-mono tabular-nums text-[#78716C]">{style.toFixed(2)}</span>
              </div>
              <input
                type="range"
                min={0}
                max={0.65}
                step={0.01}
                value={style}
                onChange={(e) => setStyle(Number(e.target.value))}
                className="w-full accent-[#3F6E5B]"
              />
            </label>

            <label className="block space-y-1">
              <div className="flex justify-between text-xs font-medium text-[#44403C]">
                <span>Speaking speed</span>
                <span className="font-mono tabular-nums text-[#78716C]">{speed.toFixed(2)}x</span>
              </div>
              <input
                type="range"
                min={0.7}
                max={1.1}
                step={0.01}
                value={speed}
                onChange={(e) => setSpeed(Number(e.target.value))}
                className="w-full accent-[#3F6E5B]"
              />
            </label>
          </div>
        </section>

        {/* Audition Samples */}
        <section className="lg:col-span-7 rounded-3xl bg-[#FFFDF9] border border-[#E6DFD3] p-6 space-y-5">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <h2 className="font-display text-2xl font-semibold text-[#292524]">
                Approval Samples
              </h2>
              <p className="text-xs text-[#78716C] mt-0.5">
                Cached per setting so replays use zero credits · Approved clips stay marked locally
              </p>
            </div>
            <span className="text-xs font-semibold text-[#2F5B48] bg-[#E8F1EC] px-3 py-1 rounded-full">
              {approvedIds.length} approved
            </span>
          </div>

          <div className="space-y-3">
            {allSamples.map((sample) => {
              const cacheKey = `${settingsKey}::${sample.text.trim()}`;
              const clip = clipUrls[cacheKey];
              const isPlaying = playingId === sample.id;
              const isGenerating = generatingId === sample.id;
              const isApproved = approvedIds.includes(sample.id);

              return (
                <div
                  key={sample.id}
                  className={`rounded-2xl border p-4 space-y-3 ${
                    isApproved
                      ? 'bg-[#F3F8F5] border-[#B8D4C4]'
                      : 'bg-[#FAF7F2] border-[#E5DDD0]'
                  }`}
                >
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div className="space-y-1 flex-1 min-w-[200px]">
                      <div className="flex items-center gap-2">
                        <span className="text-xs font-semibold uppercase tracking-wide text-[#78716C]">
                          {sample.category}
                        </span>
                        {clip && (
                          <span className="text-[11px] font-mono text-[#57534E]">
                            {(clip.bytes / 1024).toFixed(0)} KB
                          </span>
                        )}
                      </div>
                      {sample.id === 'custom' ? (
                        <input
                          type="text"
                          value={customText}
                          onChange={(e) => setCustomText(e.target.value)}
                          maxLength={220}
                          className="w-full min-h-[40px] rounded-xl bg-[#FFFDF9] border border-[#DDD5C7] px-3 text-sm text-[#292524]"
                          placeholder="Type any toddler phrase to audition..."
                        />
                      ) : (
                        <p className="text-sm font-medium text-[#292524]">“{sample.text}”</p>
                      )}
                    </div>

                    <div className="flex items-center gap-2 shrink-0">
                      <button
                        type="button"
                        onClick={() => void handlePlaySample(sample)}
                        disabled={isGenerating || !configured}
                        className="min-h-[40px] px-4 rounded-full bg-[#3F6E5B] text-[#FAF7F2] text-xs font-semibold flex items-center gap-1.5 hover:bg-[#355E4D] cursor-pointer disabled:opacity-50 whitespace-nowrap"
                      >
                        {isGenerating ? (
                          <RefreshCw className="w-3.5 h-3.5 animate-spin" />
                        ) : isPlaying ? (
                          <Square className="w-3.5 h-3.5" />
                        ) : clip ? (
                          <Play className="w-3.5 h-3.5" />
                        ) : (
                          <Volume2 className="w-3.5 h-3.5" />
                        )}
                        <span>
                          {isGenerating ? 'Generating...' : isPlaying ? 'Stop' : clip ? 'Replay' : 'Audition'}
                        </span>
                      </button>

                      {clip && (
                        <button
                          type="button"
                          onClick={() => handleDownload(sample, clip.url)}
                          aria-label={`Download ${sample.filename}`}
                          className="min-h-[40px] min-w-[40px] rounded-full bg-[#EFEAE2] text-[#292524] flex items-center justify-center hover:bg-[#E4DDD1] cursor-pointer"
                        >
                          <Download className="w-4 h-4" />
                        </button>
                      )}

                      <button
                        type="button"
                        onClick={() => toggleApprove(sample.id)}
                        className={`min-h-[40px] px-3 rounded-full border text-xs font-semibold flex items-center gap-1 cursor-pointer whitespace-nowrap ${
                          isApproved
                            ? 'bg-[#3F6E5B] text-[#FAF7F2] border-[#3F6E5B]'
                            : 'bg-[#FFFDF9] text-[#57534E] border-[#DDD5C7] hover:border-[#B9B0A0]'
                        }`}
                      >
                        <Check className="w-3.5 h-3.5" />
                        <span>{isApproved ? 'Approved' : 'Approve'}</span>
                      </button>
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </section>
      </div>
    </div>
  );
};
