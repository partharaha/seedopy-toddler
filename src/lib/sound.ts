import { LANGUAGE_META } from '../data/curriculum';
import { LruCache } from './cache';
import { concatFloat32Chunks, int16PcmChunkToFloat32 } from './pcm';
import { buildTtsCacheKey, normalizeVoiceName, selectWarmOfflineVoice } from './toddlerRules';
import type { AppSettings, VoiceSource } from '../types';

const SAMPLE_RATE = 24000;
const MIN_VOICE_LEAD_MS = 140;
const IDB_NAME = 'tinysprout-voice-cache';
const IDB_STORE = 'clips';
const MAX_CLIENT_PCM_CACHE = 80;
const COOLDOWN_MS = 5 * 60 * 1000;

let audioCtx: AudioContext | null = null;
let activeSources: AudioBufferSourceNode[] = [];
let currentRequestId = 0;
let activeRequestKey: string | null = null;
let currentAbortController: AbortController | null = null;
let pendingTimer: number | null = null;

// Cooldown prevents repeated failed cloud TTS calls after 402/403/429 responses
let cooldownMessage: string | null = null;
let cooldownUntil = 0;

// Bounded LRU keeps RAM low on older tablets
const clientPcmCache = new LruCache<string, Float32Array>(MAX_CLIENT_PCM_CACHE);

// Reuse a single IndexedDB connection instead of opening it per read/write
let voiceDbPromise: Promise<IDBDatabase | null> | null = null;

type VoiceStatusListener = (status: { loading: boolean; error: string | null }) => void;
let statusListener: VoiceStatusListener | null = null;
let lastNotifiedLoading = false;
let lastNotifiedError: string | null = null;

export interface SpeakOptions {
  /** Bypasses cooldown for explicit parent retries (e.g., Preview Voice button). */
  forceRetry?: boolean;
}

export function setVoiceStatusListener(listener: VoiceStatusListener | null): void {
  statusListener = listener;
  lastNotifiedLoading = false;
  lastNotifiedError = null;
}

function notifyStatus(loading: boolean, error: string | null): void {
  if (loading === lastNotifiedLoading && error === lastNotifiedError) return;
  lastNotifiedLoading = loading;
  lastNotifiedError = error;
  statusListener?.({ loading, error });
}

function getActiveCooldownMessage(): string | null {
  if (cooldownMessage && Date.now() < cooldownUntil) {
    return cooldownMessage;
  }
  if (cooldownMessage) {
    cooldownMessage = null;
    cooldownUntil = 0;
  }
  return null;
}

function openVoiceDb(): Promise<IDBDatabase | null> {
  if (typeof window === 'undefined' || !('indexedDB' in window)) return Promise.resolve(null);
  if (voiceDbPromise) return voiceDbPromise;

  voiceDbPromise = new Promise((resolve) => {
    try {
      const req = window.indexedDB.open(IDB_NAME, 1);
      req.onupgradeneeded = () => {
        if (!req.result.objectStoreNames.contains(IDB_STORE)) {
          req.result.createObjectStore(IDB_STORE);
        }
      };
      req.onsuccess = () => {
        const db = req.result;
        db.onclose = () => {
          voiceDbPromise = null;
        };
        db.onversionchange = () => {
          db.close();
          voiceDbPromise = null;
        };
        resolve(db);
      };
      req.onerror = () => {
        voiceDbPromise = null;
        resolve(null);
      };
    } catch {
      voiceDbPromise = null;
      resolve(null);
    }
  });

  return voiceDbPromise;
}

async function readPersistentClip(key: string): Promise<Float32Array | null> {
  const db = await openVoiceDb();
  if (!db) return null;
  return new Promise((resolve) => {
    try {
      const tx = db.transaction(IDB_STORE, 'readonly');
      const req = tx.objectStore(IDB_STORE).get(key);
      req.onsuccess = () => {
        const val = req.result;
        if (val instanceof ArrayBuffer) {
          resolve(new Float32Array(val));
        } else {
          resolve(null);
        }
      };
      req.onerror = () => resolve(null);
    } catch {
      resolve(null);
    }
  });
}

async function savePersistentClip(key: string, samples: Float32Array): Promise<void> {
  const db = await openVoiceDb();
  if (!db) return;
  try {
    const copy = samples.slice().buffer;
    const tx = db.transaction(IDB_STORE, 'readwrite');
    tx.objectStore(IDB_STORE).put(copy, key);
  } catch {
    // Ignore storage quota errors
  }
}

export async function getCachedVoiceClipCount(): Promise<number> {
  const db = await openVoiceDb();
  if (!db) return clientPcmCache.size;
  return new Promise((resolve) => {
    try {
      const tx = db.transaction(IDB_STORE, 'readonly');
      const req = tx.objectStore(IDB_STORE).count();
      req.onsuccess = () => resolve(typeof req.result === 'number' ? req.result : 0);
      req.onerror = () => resolve(clientPcmCache.size);
    } catch {
      resolve(clientPcmCache.size);
    }
  });
}

export async function clearCachedVoiceClips(): Promise<void> {
  clientPcmCache.clear();
  const db = await openVoiceDb();
  if (!db) return;
  return new Promise((resolve) => {
    try {
      const tx = db.transaction(IDB_STORE, 'readwrite');
      tx.objectStore(IDB_STORE).clear();
      tx.oncomplete = () => resolve();
      tx.onerror = () => resolve();
    } catch {
      resolve();
    }
  });
}

function getAudioContext(): AudioContext | null {
  if (typeof window === 'undefined') return null;
  const Ctx =
    window.AudioContext ||
    (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
  if (!Ctx) return null;
  if (!audioCtx) {
    audioCtx = new Ctx();
  }
  if (audioCtx.state === 'suspended') {
    audioCtx.resume().catch(() => {});
  }
  return audioCtx;
}

/** Plays a soft wooden marimba tone safe for sensitive toddler ears. */
export function playChime(freq: number = 392, enabled: boolean = true, durationSec: number = 0.28): void {
  if (!enabled) return;
  try {
    const ctx = getAudioContext();
    if (!ctx) return;

    const now = ctx.currentTime;
    const osc = ctx.createOscillator();
    const overtone = ctx.createOscillator();
    const gain = ctx.createGain();
    const overtoneGain = ctx.createGain();

    osc.type = 'sine';
    osc.frequency.setValueAtTime(freq, now);

    overtone.type = 'triangle';
    overtone.frequency.setValueAtTime(freq * 2, now);

    gain.gain.setValueAtTime(0.001, now);
    gain.gain.exponentialRampToValueAtTime(0.14, now + 0.015);
    gain.gain.exponentialRampToValueAtTime(0.001, now + durationSec);

    overtoneGain.gain.setValueAtTime(0.001, now);
    overtoneGain.gain.exponentialRampToValueAtTime(0.03, now + 0.012);
    overtoneGain.gain.exponentialRampToValueAtTime(0.001, now + durationSec * 0.5);

    osc.connect(gain);
    overtone.connect(overtoneGain);
    overtoneGain.connect(gain);
    gain.connect(ctx.destination);

    osc.start(now);
    overtone.start(now);
    osc.stop(now + durationSec + 0.04);
    overtone.stop(now + durationSec + 0.04);
  } catch {
    // Ignore audio context errors on restricted devices
  }
}

export function playGentleCelebration(enabled: boolean = true): void {
  if (!enabled) return;
  const notes = [392.0, 493.88, 587.33];
  notes.forEach((n, idx) => {
    window.setTimeout(() => playChime(n, true, 0.34), idx * 90);
  });
}

export function playSoftNudge(enabled: boolean = true): void {
  if (!enabled) return;
  playChime(246.94, true, 0.2);
}

export function stopSpeech(): void {
  currentRequestId += 1;
  activeRequestKey = null;
  if (pendingTimer !== null) {
    window.clearTimeout(pendingTimer);
    pendingTimer = null;
  }
  if (currentAbortController) {
    currentAbortController.abort();
    currentAbortController = null;
  }
  for (const src of activeSources) {
    try {
      src.stop();
      src.disconnect();
    } catch {
      // Source may have already finished
    }
  }
  activeSources = [];
  if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
    try {
      window.speechSynthesis.cancel();
    } catch {
      // Ignore synthesis cancel errors
    }
  }
  if (!getActiveCooldownMessage()) {
    notifyStatus(false, null);
  }
}

function schedulePcmSamples(
  ctx: AudioContext,
  samples: Float32Array,
  startAt: number,
  playbackRate: number,
): number {
  const rate = Math.max(0.75, Math.min(1.15, playbackRate));
  const buffer = ctx.createBuffer(1, samples.length, SAMPLE_RATE);
  const channel = buffer.getChannelData(0);
  channel.set(samples);

  const source = ctx.createBufferSource();
  source.buffer = buffer;
  source.playbackRate.value = rate;

  const gain = ctx.createGain();
  gain.gain.value = 0.95;

  source.connect(gain);
  gain.connect(ctx.destination);

  activeSources.push(source);
  source.onended = () => {
    activeSources = activeSources.filter((s) => s !== source);
  };

  source.start(startAt);
  return startAt + buffer.duration / rate;
}

function playCachedSamples(
  samples: Float32Array,
  playbackRate: number,
  reqId: number,
  delayMs: number = MIN_VOICE_LEAD_MS,
): void {
  const launch = () => {
    if (reqId !== currentRequestId) return;
    const ctx = getAudioContext();
    if (!ctx) return;
    const startAt = ctx.currentTime + 0.02;
    schedulePcmSamples(ctx, samples, startAt, playbackRate);
  };
  if (delayMs > 0) {
    pendingTimer = window.setTimeout(() => {
      pendingTimer = null;
      launch();
    }, delayMs);
  } else {
    launch();
  }
}

function speakOfflineOnDevice(
  text: string,
  language: string,
  speechRate: number,
  voiceStyle: AppSettings['voiceStyle'],
  reqId: number,
): void {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
    notifyStatus(false, null);
    return;
  }

  pendingTimer = window.setTimeout(() => {
    pendingTimer = null;
    if (reqId !== currentRequestId) return;
    try {
      const synth = window.speechSynthesis;
      synth.cancel();

      const utterance = new SpeechSynthesisUtterance(text);
      utterance.lang = language;
      utterance.rate = Math.max(0.75, Math.min(1.0, speechRate * 0.95));
      utterance.pitch = voiceStyle === 'whisper' ? 1.02 : voiceStyle === 'smiling' ? 1.09 : 1.05;
      utterance.volume = voiceStyle === 'whisper' ? 0.78 : 0.92;

      const voices = synth.getVoices();
      const chosen = selectWarmOfflineVoice(voices, language);
      if (chosen) {
        utterance.voice = chosen;
      }

      notifyStatus(false, null);
      synth.speak(utterance);
    } catch {
      notifyStatus(false, null);
    }
  }, MIN_VOICE_LEAD_MS);
}

/**
 * Speaks a phrase using local/internal audio only by default (zero external API calls):
 * 1. In-memory LRU or persistent IndexedDB cached clip
 * 2. On-device speech engine (Android TextToSpeech / Web Speech API)
 * 3. Optional cloud streaming TTS ONLY when parent explicitly enables voiceSource: 'cloud'
 */
export async function speakWord(
  text: string,
  settings: Pick<
    AppSettings,
    'speechEnabled' | 'language' | 'speechRate' | 'voiceName' | 'voiceStyle'
  > & { voiceSource?: VoiceSource },
  options?: SpeakOptions,
): Promise<void> {
  if (!settings.speechEnabled || typeof window === 'undefined') return;
  const trimmed = text.trim();
  if (!trimmed) return;

  const language = LANGUAGE_META[settings.language].speechCode;
  const voice = normalizeVoiceName(settings.voiceName);
  const style = settings.voiceStyle || 'motherly';
  const voiceSource: VoiceSource = settings.voiceSource === 'cloud' ? 'cloud' : 'offline';
  const cacheKey = buildTtsCacheKey(trimmed, language, voice, style);

  // If the exact same cloud clip is already streaming in-flight, keep it running instead of aborting & double-billing
  if (voiceSource === 'cloud' && activeRequestKey === cacheKey && currentAbortController) {
    return;
  }

  stopSpeech();
  const reqId = currentRequestId;

  // 1. Instant in-memory LRU cache (always offline, zero I/O)
  const memCached = clientPcmCache.get(cacheKey);
  if (memCached) {
    notifyStatus(false, null);
    playCachedSamples(memCached, settings.speechRate, reqId, MIN_VOICE_LEAD_MS);
    return;
  }

  // 2. Persistent IndexedDB cache (always offline, survives app restarts)
  const diskCached = await readPersistentClip(cacheKey);
  if (reqId !== currentRequestId) return;
  if (diskCached && diskCached.length > 0) {
    clientPcmCache.set(cacheKey, diskCached);
    notifyStatus(false, null);
    playCachedSamples(diskCached, settings.speechRate, reqId, MIN_VOICE_LEAD_MS);
    return;
  }

  // 3. Default Offline / APK Mode: speak locally on-device with zero external network calls
  if (voiceSource === 'offline') {
    speakOfflineOnDevice(trimmed, language, settings.speechRate, style, reqId);
    return;
  }

  // 4. Optional Cloud Studio Voice (parent explicitly opted in)
  if (options?.forceRetry) {
    cooldownMessage = null;
    cooldownUntil = 0;
  } else {
    const activeCooldown = getActiveCooldownMessage();
    if (activeCooldown) {
      notifyStatus(false, activeCooldown);
      return;
    }
  }

  const controller = new AbortController();
  currentAbortController = controller;
  activeRequestKey = cacheKey;
  notifyStatus(true, null);

  try {
    const response = await fetch('/api/ai/tts/stream', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        text: trimmed,
        language,
        voice,
        style,
      }),
      signal: controller.signal,
    });

    if (reqId !== currentRequestId) return;

    if (!response.ok || !response.body) {
      let msg = 'Could not generate soothing voice audio.';
      try {
        const errJson = await response.json();
        if (errJson?.error) msg = String(errJson.error);
      } catch {
        // ignore JSON parse errors
      }
      if (response.status === 429 || response.status === 403 || response.status === 402) {
        cooldownMessage = msg;
        cooldownUntil = Date.now() + COOLDOWN_MS;
      }
      throw new Error(msg);
    }

    const ctx = getAudioContext();
    const reader = response.body.getReader();
    let carry: Uint8Array | null = null;
    const collectedChunks: Float32Array[] = [];
    let nextStartTime = 0;
    let startedPlayback = false;
    const tapTime = performance.now();

    while (true) {
      const { value, done } = await reader.read();
      if (reqId !== currentRequestId) {
        reader.cancel().catch(() => {});
        return;
      }
      if (done) break;
      if (!value || value.length === 0) continue;

      const decoded = int16PcmChunkToFloat32(value, carry);
      carry = decoded.carry;
      if (decoded.samples.length === 0) continue;

      collectedChunks.push(decoded.samples);

      if (ctx) {
        if (!startedPlayback) {
          const elapsed = performance.now() - tapTime;
          const leadSec = elapsed < MIN_VOICE_LEAD_MS ? (MIN_VOICE_LEAD_MS - elapsed) / 1000 : 0.02;
          nextStartTime = ctx.currentTime + leadSec;
          startedPlayback = true;
          notifyStatus(false, null);
        } else if (nextStartTime < ctx.currentTime + 0.01) {
          nextStartTime = ctx.currentTime + 0.015;
        }
        nextStartTime = schedulePcmSamples(ctx, decoded.samples, nextStartTime, settings.speechRate);
      }
    }

    notifyStatus(false, null);
    if (collectedChunks.length > 0) {
      const fullSamples = concatFloat32Chunks(collectedChunks);
      clientPcmCache.set(cacheKey, fullSamples);
      void savePersistentClip(cacheKey, fullSamples);
    }
  } catch (err) {
    if (err instanceof DOMException && err.name === 'AbortError') return;
    if (reqId !== currentRequestId) return;
    const message = err instanceof Error ? err.message : 'Unable to play voice right now.';
    notifyStatus(false, message);
  } finally {
    if (currentAbortController === controller) {
      currentAbortController = null;
    }
    if (activeRequestKey === cacheKey) {
      activeRequestKey = null;
    }
  }
}
