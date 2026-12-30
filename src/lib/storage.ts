import { DEFAULT_LAUNCH_PLAN, DEFAULT_PROGRESS, DEFAULT_SETTINGS } from '../data/curriculum';
import { createDebouncedWriter } from './cache';
import type { AppSettings, LaunchPlanState, ProgressLog } from '../types';

const KEYS = {
  settings: 'tinysprout.settings.v1',
  progress: 'tinysprout.progress.v1',
  launchPlan: 'tinysprout.launchPlan.v1',
} as const;

const writer = createDebouncedWriter((key, serialized) => {
  if (typeof window === 'undefined') return;
  try {
    window.localStorage.setItem(key, serialized);
  } catch {
    // Ignore storage quota errors
  }
}, 300);

let flushListenersRegistered = false;

function ensureFlushListeners(): void {
  if (flushListenersRegistered || typeof window === 'undefined') return;
  flushListenersRegistered = true;
  window.addEventListener('pagehide', () => writer.flushAll());
  document.addEventListener('visibilitychange', () => {
    if (document.visibilityState === 'hidden') {
      writer.flushAll();
    }
  });
}

function safeRead<T>(key: string, fallback: T): T {
  if (typeof window === 'undefined') return fallback;
  try {
    const raw = window.localStorage.getItem(key);
    if (!raw) return fallback;
    writer.prime(key, raw);
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function safeWrite(key: string, value: unknown): void {
  if (typeof window === 'undefined') return;
  ensureFlushListeners();
  try {
    writer.schedule(key, JSON.stringify(value));
  } catch {
    // Ignore serialization errors
  }
}

export function loadSettings(): AppSettings {
  const saved = safeRead<Partial<AppSettings>>(KEYS.settings, {});
  return { ...DEFAULT_SETTINGS, ...saved };
}

export function saveSettings(settings: AppSettings): void {
  safeWrite(KEYS.settings, settings);
}

export function loadProgress(): ProgressLog {
  const saved = safeRead<Partial<ProgressLog>>(KEYS.progress, {});
  return {
    ...DEFAULT_PROGRESS,
    ...saved,
    tapsByWorld: {
      ...DEFAULT_PROGRESS.tapsByWorld,
      ...(saved.tapsByWorld ?? {}),
    },
    discoveredWords: Array.isArray(saved.discoveredWords) ? saved.discoveredWords : [],
    discoveredLetters: Array.isArray(saved.discoveredLetters) ? saved.discoveredLetters : [],
  };
}

export function saveProgress(progress: ProgressLog): void {
  safeWrite(KEYS.progress, progress);
}

export function loadLaunchPlan(): LaunchPlanState {
  const saved = safeRead<Partial<LaunchPlanState>>(KEYS.launchPlan, {});
  return {
    ...DEFAULT_LAUNCH_PLAN,
    ...saved,
    listing: {
      ...DEFAULT_LAUNCH_PLAN.listing,
      ...(saved.listing ?? {}),
    },
    testers: Array.isArray(saved.testers) ? saved.testers : DEFAULT_LAUNCH_PLAN.testers,
    checklist: Array.isArray(saved.checklist) ? saved.checklist : DEFAULT_LAUNCH_PLAN.checklist,
  };
}

export function saveLaunchPlan(plan: LaunchPlanState): void {
  safeWrite(KEYS.launchPlan, plan);
}
