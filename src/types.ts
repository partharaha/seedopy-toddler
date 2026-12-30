export type SupportedLanguage = 'en' | 'es' | 'hi' | 'fr';

export type AgeMode = '18-24' | '24-36';

export type WorldId = 'home' | 'words' | 'alphabet' | 'colors' | 'counting' | 'peekaboo' | 'match';

export type ParentTab = 'settings' | 'voicelab' | 'progress' | 'listing' | 'launch';

export type LetterCaseMode = 'both' | 'upper' | 'lower';

export interface AlphabetCard {
  letter: string;
  lower: string;
  word: string;
  phonics: string;
  speechPhrase: string;
  illustrationId?: string;
  bgTint: string;
  accentColor: string;
  noteFreq: number;
}

export interface LocalizedLabel {
  en: string;
  es: string;
  hi: string;
  fr: string;
}

export interface WordCard {
  id: string;
  category: 'animals' | 'everyday' | 'fruits' | 'vehicles';
  label: LocalizedLabel;
  soundCue: LocalizedLabel;
  phrase: LocalizedLabel;
  bgTint: string;
  accentColor: string;
  noteFreq: number;
}

export interface ColorShapeItem {
  id: string;
  kind: 'color' | 'shape';
  label: LocalizedLabel;
  hex: string;
  softBg: string;
  shapeType?: 'circle' | 'square' | 'triangle' | 'star' | 'heart' | 'oval';
  noteFreq: number;
}

export interface PeekabooSpot {
  id: string;
  coverLabel: LocalizedLabel;
  coverType: 'barn' | 'bush' | 'cloud' | 'box' | 'shell' | 'leaf';
  coverColor: string;
  hiddenId: string;
  hiddenLabel: LocalizedLabel;
  soundCue: LocalizedLabel;
  bgTint: string;
  noteFreq: number;
}

export type VoiceName = 'Kore' | 'Zephyr' | 'Puck';

export type VoiceStyle = 'motherly' | 'whisper' | 'smiling';

export type VoiceSource = 'offline' | 'cloud';

export interface AppSettings {
  language: SupportedLanguage;
  ageMode: AgeMode;
  soundEnabled: boolean;
  speechEnabled: boolean;
  speechRate: number;
  voiceName: VoiceName;
  voiceStyle: VoiceStyle;
  voiceSource: VoiceSource;
  sessionLimitMinutes: 0 | 5 | 10 | 15;
  showWordLabels: boolean;
  childName: string;
}

export interface ProgressLog {
  tapsByWorld: Record<Exclude<WorldId, 'home'>, number>;
  discoveredWords: string[];
  discoveredLetters: string[];
  highestCount: number;
  matchesCompleted: number;
  peekaboosFound: number;
  lastPlayedAt: string | null;
}

export interface PlayStoreListing {
  title: string;
  shortDescription: string;
  fullDescription: string;
  packageName: string;
  versionName: string;
  targetAgeLabel: string;
  privacyPolicyUrl: string;
  supportEmail: string;
}

export interface LaunchChecklistItem {
  id: string;
  category: 'Policy & Safety' | 'Assets & Listing' | 'Testing & Build' | 'Launch';
  title: string;
  detail: string;
  required: boolean;
  completed: boolean;
}

export interface TesterEntry {
  id: string;
  name: string;
  email: string;
  optedIn: boolean;
}

export interface LaunchPlanState {
  accountType: 'personal' | 'organization';
  testingStartDate: string | null;
  testers: TesterEntry[];
  checklist: LaunchChecklistItem[];
  listing: PlayStoreListing;
}

export interface ParentChallenge {
  a: number;
  b: number;
  prompt: string;
  answer: number;
  options: number[];
}

export interface ValidationIssue {
  field: string;
  level: 'error' | 'warning';
  message: string;
}
