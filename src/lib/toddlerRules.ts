import type {
  AgeMode,
  LaunchPlanState,
  ParentChallenge,
  PlayStoreListing,
  ValidationIssue,
} from '../types';

export const PLAY_LIMITS = {
  titleMax: 30,
  shortDescriptionMax: 80,
  fullDescriptionMax: 4000,
  minPersonalTesters: 12,
  minTestingDays: 14,
} as const;

const PROMO_SPAM_WORDS = ['#1', 'best app', 'top rated', 'free download', 'download now', 'buy now'];

const PACKAGE_NAME_REGEX = /^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*){2,}$/;

export function generateParentChallenge(seed?: number): ParentChallenge {
  const base = typeof seed === 'number' ? Math.abs(Math.floor(seed)) : Math.floor(Math.random() * 10000);
  const a = 4 + (base % 6); // 4..9
  const b = 3 + ((base * 7) % 6); // 3..8
  const answer = a + b;
  const candidateSet = new Set<number>([answer]);
  const offsets = [-2, 1, 3, -1, 2];
  let idx = 0;
  while (candidateSet.size < 4 && idx < offsets.length) {
    const val = answer + offsets[(idx + base) % offsets.length];
    if (val > 0) candidateSet.add(val);
    idx += 1;
  }
  const options = Array.from(candidateSet).sort((x, y) => x - y);
  return {
    a,
    b,
    prompt: `What is ${a} + ${b}?`,
    answer,
    options,
  };
}

export function verifyParentAnswer(challenge: ParentChallenge, input: number | string): boolean {
  const parsed = typeof input === 'number' ? input : Number(String(input).trim());
  if (!Number.isFinite(parsed)) return false;
  return parsed === challenge.answer;
}

export function getMatchChoiceCount(ageMode: AgeMode): number {
  return ageMode === '18-24' ? 2 : 3;
}

export function getMatchChoices<T extends { id: string }>(
  pool: T[],
  targetId: string,
  ageMode: AgeMode,
  seed: number = 0,
): T[] {
  const target = pool.find((item) => item.id === targetId);
  if (!target) return [];
  const desired = Math.min(getMatchChoiceCount(ageMode), pool.length);
  const distractors = pool.filter((item) => item.id !== targetId);

  const selected: T[] = [target];
  const startOffset = Math.abs(Math.floor(seed)) % Math.max(1, distractors.length);
  for (let i = 0; i < distractors.length && selected.length < desired; i += 1) {
    selected.push(distractors[(startOffset + i) % distractors.length]);
  }

  // Deterministic rotation so target isn't always first
  const rotateBy = Math.abs(Math.floor(seed)) % selected.length;
  return [...selected.slice(rotateBy), ...selected.slice(0, rotateBy)];
}

export function validatePackageName(pkg: string): ValidationIssue | null {
  const trimmed = pkg.trim();
  if (!trimmed) {
    return {
      field: 'packageName',
      level: 'error',
      message: 'Package name is required (e.g. com.yourstudio.tinysprout).',
    };
  }
  if (!PACKAGE_NAME_REGEX.test(trimmed)) {
    return {
      field: 'packageName',
      level: 'error',
      message: 'Use lowercase reverse-domain format with at least 3 segments (e.g. com.yourstudio.tinysprout).',
    };
  }
  return null;
}

export function validatePlayStoreListing(listing: PlayStoreListing): ValidationIssue[] {
  const issues: ValidationIssue[] = [];
  const title = listing.title.trim();
  const shortDesc = listing.shortDescription.trim();
  const fullDesc = listing.fullDescription.trim();

  if (!title) {
    issues.push({ field: 'title', level: 'error', message: 'App title is required.' });
  } else if (title.length > PLAY_LIMITS.titleMax) {
    issues.push({
      field: 'title',
      level: 'error',
      message: `Title exceeds ${PLAY_LIMITS.titleMax} characters (${title.length}/${PLAY_LIMITS.titleMax}).`,
    });
  }

  const lowerTitle = title.toLowerCase();
  const lowerShort = shortDesc.toLowerCase();
  for (const phrase of PROMO_SPAM_WORDS) {
    if (lowerTitle.includes(phrase) || lowerShort.includes(phrase)) {
      issues.push({
        field: lowerTitle.includes(phrase) ? 'title' : 'shortDescription',
        level: 'warning',
        message: `Avoid promotional phrase "${phrase}" in Google Play metadata.`,
      });
      break;
    }
  }

  if (!shortDesc) {
    issues.push({
      field: 'shortDescription',
      level: 'error',
      message: 'Short description is required.',
    });
  } else if (shortDesc.length > PLAY_LIMITS.shortDescriptionMax) {
    issues.push({
      field: 'shortDescription',
      level: 'error',
      message: `Short description exceeds ${PLAY_LIMITS.shortDescriptionMax} characters (${shortDesc.length}/${PLAY_LIMITS.shortDescriptionMax}).`,
    });
  }

  if (!fullDesc) {
    issues.push({
      field: 'fullDescription',
      level: 'error',
      message: 'Full description is required.',
    });
  } else if (fullDesc.length > PLAY_LIMITS.fullDescriptionMax) {
    issues.push({
      field: 'fullDescription',
      level: 'error',
      message: `Full description exceeds ${PLAY_LIMITS.fullDescriptionMax} characters.`,
    });
  }

  const pkgIssue = validatePackageName(listing.packageName);
  if (pkgIssue) issues.push(pkgIssue);

  if (!listing.privacyPolicyUrl.trim().startsWith('https://')) {
    issues.push({
      field: 'privacyPolicyUrl',
      level: 'warning',
      message: 'Families apps must link to a public HTTPS privacy policy URL.',
    });
  }

  return issues;
}

export interface TestingReadiness {
  required: boolean;
  optedInCount: number;
  requiredTesters: number;
  daysCompleted: number;
  requiredDays: number;
  isReady: boolean;
}

export function calculateTestingReadiness(
  plan: Pick<LaunchPlanState, 'accountType' | 'testingStartDate' | 'testers'>,
  now: Date = new Date(),
): TestingReadiness {
  const required = plan.accountType === 'personal';
  const optedInCount = plan.testers.filter((t) => t.optedIn && t.email.trim().length > 0).length;
  let daysCompleted = 0;

  if (plan.testingStartDate) {
    const start = new Date(plan.testingStartDate);
    if (!Number.isNaN(start.getTime())) {
      const diffMs = now.getTime() - start.getTime();
      daysCompleted = Math.max(0, Math.min(PLAY_LIMITS.minTestingDays, Math.floor(diffMs / 86_400_000)));
    }
  }

  const isReady =
    !required ||
    (optedInCount >= PLAY_LIMITS.minPersonalTesters && daysCompleted >= PLAY_LIMITS.minTestingDays);

  return {
    required,
    optedInCount,
    requiredTesters: PLAY_LIMITS.minPersonalTesters,
    daysCompleted,
    requiredDays: PLAY_LIMITS.minTestingDays,
    isReady,
  };
}

export function calculateLaunchReadiness(plan: LaunchPlanState): {
  completedCount: number;
  totalCount: number;
  percent: number;
  errorCount: number;
} {
  const totalCount = plan.checklist.length;
  const completedCount = plan.checklist.filter((item) => item.completed).length;
  const percent = totalCount === 0 ? 0 : Math.round((completedCount / totalCount) * 100);
  const errorCount = validatePlayStoreListing(plan.listing).filter((i) => i.level === 'error').length;
  return { completedCount, totalCount, percent, errorCount };
}

export function formatSessionTimer(remainingSeconds: number): string {
  const safe = Math.max(0, Math.floor(remainingSeconds));
  const mins = Math.floor(safe / 60);
  const secs = safe % 60;
  return `${mins}:${secs.toString().padStart(2, '0')}`;
}

export const VOICE_STYLE_PROMPTS: Record<'motherly' | 'whisper' | 'smiling', string> = {
  motherly:
    'Warm, soothing, gentle motherly voice speaking softly, lovingly, and unhurriedly to a 2-year-old toddler, with calm clear pronunciation',
  whisper:
    'Very soft, tender, comforting lullaby-like motherly voice, calm and slow, gentle bedtime warmth for a little toddler',
  smiling:
    'Warm, affectionate, gently smiling motherly voice with calm joyful curiosity for a 2-year-old learning first words, never loud or hyper',
};

const ALLOWED_VOICES = ['Kore', 'Zephyr', 'Puck'] as const;

export function normalizeVoiceName(voice: string | undefined): 'Kore' | 'Zephyr' | 'Puck' {
  return ALLOWED_VOICES.includes(voice as (typeof ALLOWED_VOICES)[number])
    ? (voice as 'Kore' | 'Zephyr' | 'Puck')
    : 'Kore';
}

export function buildTtsCacheKey(
  text: string,
  language: string,
  voice: string,
  style: string,
): string {
  return `${language}::${voice}::${style}::${text.trim().toLowerCase()}`;
}

export interface OfflineVoiceCandidate {
  name: string;
  lang: string;
  localService?: boolean;
}

const WARM_VOICE_HINTS =
  /samantha|karen|moira|tessa|ava|allison|susan|aria|jenny|sonia|veena|lekha|amelie|amélie|audrey|paulina|monica|mónica|lucia|lucía|natural|neural|female|woman/i;

/**
 * Picks the calmest, warmest matching local voice available on-device for zero-network speech.
 * Strongly prefers localService voices in the requested language with natural/warm naming cues.
 */
export function selectWarmOfflineVoice<T extends OfflineVoiceCandidate>(
  voices: T[],
  langCode: string,
): T | null {
  if (!voices.length) return null;
  const target = langCode.toLowerCase();
  const prefix = target.split('-')[0];

  let best: T | null = null;
  let bestScore = -1;

  for (const voice of voices) {
    const vLang = (voice.lang || '').toLowerCase();
    let score = 0;
    if (vLang === target) score += 60;
    else if (vLang.startsWith(prefix)) score += 40;
    else continue;

    if (voice.localService) score += 25;
    if (WARM_VOICE_HINTS.test(voice.name)) score += 20;
    if (/compact|espeak|festival|robot/i.test(voice.name)) score -= 30;

    if (score > bestScore) {
      bestScore = score;
      best = voice;
    }
  }

  return best ?? voices.find((v) => v.localService) ?? voices[0];
}

export function getNextAlphabetIndex(current: number, delta: number, total: number = 26): number {
  if (total <= 0) return 0;
  return ((current + delta) % total + total) % total;
}

export function formatLetterDisplay(
  upper: string,
  lower: string,
  mode: 'both' | 'upper' | 'lower',
): string {
  if (mode === 'upper') return upper;
  if (mode === 'lower') return lower;
  return `${upper}${lower}`;
}

export function formatAlphabetText(
  text: string,
  mode: 'both' | 'upper' | 'lower',
): string {
  return mode === 'lower' ? text.toLowerCase() : text;
}

export interface CountTileToggleResult {
  flipped: number[];
  selected: number;
  action: 'reveal' | 'hide';
}

/**
 * Toggles a single counting tile (1..10) without modifying or highlighting any other numbers.
 */
export function toggleCountTile(
  flipped: number[],
  selected: number,
  target: number,
): CountTileToggleResult {
  const isAlreadyFlipped = flipped.includes(target);
  if (isAlreadyFlipped) {
    return {
      flipped: flipped.filter((num) => num !== target),
      selected: selected === target ? 0 : selected,
      action: 'hide',
    };
  }
  return {
    flipped: [...flipped, target],
    selected: target,
    action: 'reveal',
  };
}

export interface TokenLayout {
  radius: number;
  points: ReadonlyArray<{ x: number; y: number }>;
}

const TOKEN_LAYOUTS: Record<number, TokenLayout> = {
  1: {
    radius: 26,
    points: [{ x: 60, y: 62 }],
  },
  2: {
    radius: 17,
    points: [
      { x: 38, y: 62 },
      { x: 82, y: 62 },
    ],
  },
  3: {
    radius: 15,
    points: [
      { x: 60, y: 38 },
      { x: 36, y: 80 },
      { x: 84, y: 80 },
    ],
  },
  4: {
    radius: 14,
    points: [
      { x: 39, y: 40 },
      { x: 81, y: 40 },
      { x: 39, y: 82 },
      { x: 81, y: 82 },
    ],
  },
  5: {
    radius: 12.5,
    points: [
      { x: 34, y: 36 },
      { x: 86, y: 36 },
      { x: 60, y: 61 },
      { x: 34, y: 86 },
      { x: 86, y: 86 },
    ],
  },
  6: {
    radius: 11.5,
    points: [
      { x: 29, y: 43 },
      { x: 60, y: 43 },
      { x: 91, y: 43 },
      { x: 29, y: 81 },
      { x: 60, y: 81 },
      { x: 91, y: 81 },
    ],
  },
  7: {
    radius: 10.5,
    points: [
      { x: 29, y: 32 },
      { x: 60, y: 32 },
      { x: 91, y: 32 },
      { x: 60, y: 62 },
      { x: 29, y: 91 },
      { x: 60, y: 91 },
      { x: 91, y: 91 },
    ],
  },
  8: {
    radius: 10.5,
    points: [
      { x: 29, y: 32 },
      { x: 60, y: 32 },
      { x: 91, y: 32 },
      { x: 43, y: 62 },
      { x: 77, y: 62 },
      { x: 29, y: 91 },
      { x: 60, y: 91 },
      { x: 91, y: 91 },
    ],
  },
  9: {
    radius: 10.5,
    points: [
      { x: 29, y: 32 },
      { x: 60, y: 32 },
      { x: 91, y: 32 },
      { x: 29, y: 62 },
      { x: 60, y: 62 },
      { x: 91, y: 62 },
      { x: 29, y: 91 },
      { x: 60, y: 91 },
      { x: 91, y: 91 },
    ],
  },
  10: {
    radius: 9.5,
    points: [
      { x: 34, y: 32 },
      { x: 60, y: 32 },
      { x: 86, y: 32 },
      { x: 21, y: 62 },
      { x: 47, y: 62 },
      { x: 73, y: 62 },
      { x: 99, y: 62 },
      { x: 34, y: 92 },
      { x: 60, y: 92 },
      { x: 86, y: 92 },
    ],
  },
};

export function getTokenLayout(count: number): TokenLayout {
  const clamped = Math.max(1, Math.min(10, Math.round(count)));
  return TOKEN_LAYOUTS[clamped];
}

export function buildTapMatchPrompts(
  targetName: string,
  soundCue?: string,
): {
  question: string;
  nudge: string;
  celebration: string;
} {
  const cleanName = targetName.trim();
  const cleanCue = soundCue?.trim();
  return {
    question: `Where is the ${cleanName}?`,
    nudge: `Let's look for the ${cleanName}.`,
    celebration: cleanCue
      ? `Yay! You found the ${cleanName}! ${cleanCue}`
      : `Yay! You found the ${cleanName}!`,
  };
}

export const LANDING_INTRO_DURATION_MS = 5000;

export type LandingPhase = 'intro' | 'ageCheck' | 'underDevelopment' | 'home';

export function resolveAgeCheckDestination(isToddlerTwoToThree: boolean): Extract<LandingPhase, 'home' | 'underDevelopment'> {
  return isToddlerTwoToThree ? 'home' : 'underDevelopment';
}

export function generateLaunchMarkdownBrief(plan: LaunchPlanState): string {
  const stats = calculateLaunchReadiness(plan);
  const testing = calculateTestingReadiness(plan);
  const lines: string[] = [
    `# ${plan.listing.title} — Google Play Launch Brief`,
    '',
    `- **Package ID:** \`${plan.listing.packageName}\``,
    `- **Version:** ${plan.listing.versionName}`,
    `- **Target Age:** ${plan.listing.targetAgeLabel}`,
    `- **Checklist Progress:** ${stats.completedCount}/${stats.totalCount} (${stats.percent}%)`,
    `- **Account Type:** ${plan.accountType === 'personal' ? 'Personal (12 testers / 14 days required)' : 'Organization'}`,
    testing.required
      ? `- **Closed Testing:** ${testing.optedInCount}/${testing.requiredTesters} opted in · ${testing.daysCompleted}/${testing.requiredDays} days`
      : '- **Closed Testing:** Recommended before production rollout',
    '',
    '## Store Listing',
    '',
    `**Short Description (${plan.listing.shortDescription.length}/80):**`,
    plan.listing.shortDescription,
    '',
    '**Full Description:**',
    plan.listing.fullDescription,
    '',
    '## Compliance & Launch Checklist',
    '',
    ...plan.checklist.map(
      (item) => `- [${item.completed ? 'x' : ' '}] **${item.title}** (${item.category}) — ${item.detail}`,
    ),
    '',
    `Privacy Policy: ${plan.listing.privacyPolicyUrl || 'TBD'}`,
    `Support Email: ${plan.listing.supportEmail || 'TBD'}`,
  ];
  return lines.join('\n');
}
