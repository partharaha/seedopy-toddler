import type { AlphabetCard } from '../types';

const PALETTE = [
  { bgTint: '#F7E7E2', accentColor: '#B64F3E' },
  { bgTint: '#E6EFF4', accentColor: '#4A7C9B' },
  { bgTint: '#FAF3DC', accentColor: '#B5842A' },
  { bgTint: '#E7EFE6', accentColor: '#3F6E5B' },
  { bgTint: '#F4EAE0', accentColor: '#9C6644' },
  { bgTint: '#EFEBF5', accentColor: '#7D6A96' },
] as const;

const SCALE = [261.63, 293.66, 329.63, 349.23, 392.0, 440.0, 493.88, 523.25];

/**
 * Toddler-first A–Z set:
 * - One letter, one familiar noun, one clear picture for all 26 letters.
 * - One short, calm spoken phrase ("A is for Apple.") with zero jargon,
 *   zero repeated letters, and zero garbled TTS phonics syllables.
 */
const RAW_LETTERS: Array<{
  letter: string;
  word: string;
  phonics: string;
  speechPhrase: string;
  illustrationId: string;
}> = [
  { letter: 'A', word: 'Apple', phonics: 'A is for Apple', speechPhrase: 'A is for Apple.', illustrationId: 'apple' },
  { letter: 'B', word: 'Bus', phonics: 'B is for Bus', speechPhrase: 'B is for Bus.', illustrationId: 'bus' },
  { letter: 'C', word: 'Cat', phonics: 'C is for Cat', speechPhrase: 'C is for Cat.', illustrationId: 'cat' },
  { letter: 'D', word: 'Duck', phonics: 'D is for Duck', speechPhrase: 'D is for Duck.', illustrationId: 'duck' },
  { letter: 'E', word: 'Elephant', phonics: 'E is for Elephant', speechPhrase: 'E is for Elephant.', illustrationId: 'elephant' },
  { letter: 'F', word: 'Frog', phonics: 'F is for Frog', speechPhrase: 'F is for Frog.', illustrationId: 'frog' },
  { letter: 'G', word: 'Grapes', phonics: 'G is for Grapes', speechPhrase: 'G is for Grapes.', illustrationId: 'grapes' },
  { letter: 'H', word: 'Hat', phonics: 'H is for Hat', speechPhrase: 'H is for Hat.', illustrationId: 'hat' },
  { letter: 'I', word: 'Igloo', phonics: 'I is for Igloo', speechPhrase: 'I is for Igloo.', illustrationId: 'igloo' },
  { letter: 'J', word: 'Juice', phonics: 'J is for Juice', speechPhrase: 'J is for Juice.', illustrationId: 'juice' },
  { letter: 'K', word: 'Kite', phonics: 'K is for Kite', speechPhrase: 'K is for Kite.', illustrationId: 'kite' },
  { letter: 'L', word: 'Leaf', phonics: 'L is for Leaf', speechPhrase: 'L is for Leaf.', illustrationId: 'leaf' },
  { letter: 'M', word: 'Moon', phonics: 'M is for Moon', speechPhrase: 'M is for Moon.', illustrationId: 'moon' },
  { letter: 'N', word: 'Nest', phonics: 'N is for Nest', speechPhrase: 'N is for Nest.', illustrationId: 'nest' },
  { letter: 'O', word: 'Octopus', phonics: 'O is for Octopus', speechPhrase: 'O is for Octopus.', illustrationId: 'octopus' },
  { letter: 'P', word: 'Puppy', phonics: 'P is for Puppy', speechPhrase: 'P is for Puppy.', illustrationId: 'dog' },
  { letter: 'Q', word: 'Queen', phonics: 'Q is for Queen', speechPhrase: 'Q is for Queen.', illustrationId: 'queen' },
  { letter: 'R', word: 'Rainbow', phonics: 'R is for Rainbow', speechPhrase: 'R is for Rainbow.', illustrationId: 'rainbow' },
  { letter: 'S', word: 'Sun', phonics: 'S is for Sun', speechPhrase: 'S is for Sun.', illustrationId: 'sun' },
  { letter: 'T', word: 'Train', phonics: 'T is for Train', speechPhrase: 'T is for Train.', illustrationId: 'train' },
  { letter: 'U', word: 'Umbrella', phonics: 'U is for Umbrella', speechPhrase: 'U is for Umbrella.', illustrationId: 'umbrella' },
  { letter: 'V', word: 'Van', phonics: 'V is for Van', speechPhrase: 'V is for Van.', illustrationId: 'van' },
  { letter: 'W', word: 'Watermelon', phonics: 'W is for Watermelon', speechPhrase: 'W is for Watermelon.', illustrationId: 'watermelon' },
  { letter: 'X', word: 'X-ray', phonics: 'X is for X-ray', speechPhrase: 'X is for X-ray.', illustrationId: 'xray' },
  { letter: 'Y', word: 'Yo-yo', phonics: 'Y is for Yo-yo', speechPhrase: 'Y is for Yo-yo.', illustrationId: 'yoyo' },
  { letter: 'Z', word: 'Zebra', phonics: 'Z is for Zebra', speechPhrase: 'Z is for Zebra.', illustrationId: 'zebra' },
];

export const ALPHABET_CARDS: AlphabetCard[] = RAW_LETTERS.map((item, idx) => ({
  ...item,
  lower: item.letter.toLowerCase(),
  bgTint: PALETTE[idx % PALETTE.length].bgTint,
  accentColor: PALETTE[idx % PALETTE.length].accentColor,
  noteFreq: SCALE[idx % SCALE.length],
}));
