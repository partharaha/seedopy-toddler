import test from 'node:test';
import assert from 'node:assert/strict';
import {
  calculateLaunchReadiness,
  calculateTestingReadiness,
  formatSessionTimer,
  generateLaunchMarkdownBrief,
  generateParentChallenge,
  getMatchChoices,
  PLAY_LIMITS,
  validatePackageName,
  validatePlayStoreListing,
  verifyParentAnswer,
} from './toddlerRules';
import type { LaunchPlanState } from '../types';

test('parent gate generates solvable addition challenge and validates answer strictly', () => {
  const challenge = generateParentChallenge(17);
  assert.equal(challenge.answer, challenge.a + challenge.b);
  assert.equal(challenge.options.length, 4);
  assert.ok(challenge.options.includes(challenge.answer));
  assert.equal(verifyParentAnswer(challenge, challenge.answer), true);
  assert.equal(verifyParentAnswer(challenge, String(challenge.answer)), true);
  assert.equal(verifyParentAnswer(challenge, challenge.answer + 1), false);
  assert.equal(verifyParentAnswer(challenge, 'abc'), false);
});

test('getMatchChoices respects age mode and always includes target without duplicates', () => {
  const pool = [
    { id: 'dog' },
    { id: 'cat' },
    { id: 'cow' },
    { id: 'duck' },
  ];

  const young = getMatchChoices(pool, 'cow', '18-24', 5);
  assert.equal(young.length, 2);
  assert.ok(young.some((item) => item.id === 'cow'));
  assert.equal(new Set(young.map((item) => item.id)).size, 2);

  const older = getMatchChoices(pool, 'duck', '24-36', 9);
  assert.equal(older.length, 3);
  assert.ok(older.some((item) => item.id === 'duck'));
  assert.equal(new Set(older.map((item) => item.id)).size, 3);
});

test('validatePackageName accepts valid Android reverse-domain IDs and rejects invalid ones', () => {
  assert.equal(validatePackageName('com.tinysprout.learn'), null);
  assert.equal(validatePackageName('org.family_lab.toddler_app'), null);
  assert.ok(validatePackageName('TinySprout')?.level === 'error');
  assert.ok(validatePackageName('com.onlytwo')?.level === 'error');
  assert.ok(validatePackageName('com.Bad.App')?.level === 'error');
});

test('validatePlayStoreListing flags over-limit title, short desc, and promo spam', () => {
  const issues = validatePlayStoreListing({
    title: 'Best App Ever For Toddlers And Babies Learning Fun',
    shortDescription: 'A'.repeat(PLAY_LIMITS.shortDescriptionMax + 5),
    fullDescription: 'Calm learning for little ones.',
    packageName: 'com.tinysprout.app',
    versionName: '1.0.0',
    targetAgeLabel: 'Ages 0–5',
    privacyPolicyUrl: 'http://example.com/privacy',
    supportEmail: 'hello@tinysprout.example',
  });

  assert.ok(issues.some((i) => i.field === 'title' && i.level === 'error'));
  assert.ok(issues.some((i) => i.field === 'title' && i.level === 'warning'));
  assert.ok(issues.some((i) => i.field === 'shortDescription' && i.level === 'error'));
  assert.ok(issues.some((i) => i.field === 'privacyPolicyUrl' && i.level === 'warning'));
});

test('calculateTestingReadiness checks 12 opted-in testers and 14 days for personal accounts', () => {
  const now = new Date('2026-12-30T00:00:00Z');
  const start15DaysAgo = '2026-12-15T00:00:00Z';
  const testers = Array.from({ length: 12 }, (_, idx) => ({
    id: `t-${idx}`,
    name: `Tester ${idx}`,
    email: `tester${idx}@example.com`,
    optedIn: true,
  }));

  const ready = calculateTestingReadiness(
    { accountType: 'personal', testingStartDate: start15DaysAgo, testers },
    now,
  );
  assert.equal(ready.optedInCount, 12);
  assert.equal(ready.daysCompleted, 14);
  assert.equal(ready.isReady, true);

  const notReady = calculateTestingReadiness(
    { accountType: 'personal', testingStartDate: '2026-12-25T00:00:00Z', testers: testers.slice(0, 8) },
    now,
  );
  assert.equal(notReady.optedInCount, 8);
  assert.equal(notReady.daysCompleted, 5);
  assert.equal(notReady.isReady, false);

  const org = calculateTestingReadiness(
    { accountType: 'organization', testingStartDate: null, testers: [] },
    now,
  );
  assert.equal(org.required, false);
  assert.equal(org.isReady, true);
});

test('formatSessionTimer and launch brief work accurately', () => {
  assert.equal(formatSessionTimer(125), '2:05');
  assert.equal(formatSessionTimer(0), '0:00');
  assert.equal(formatSessionTimer(-12), '0:00');

  const plan: LaunchPlanState = {
    accountType: 'personal',
    testingStartDate: null,
    testers: [],
    checklist: [
      { id: '1', category: 'Policy & Safety', title: 'No Ads', detail: 'Zero ad SDKs', required: true, completed: true },
      { id: '2', category: 'Launch', title: 'Upload AAB', detail: 'Signed release bundle', required: true, completed: false },
    ],
    listing: {
      title: 'TinySprout',
      shortDescription: 'Calm, ad-free learning for curious 2-year-olds.',
      fullDescription: 'Built for little hands with gentle colors and spoken words.',
      packageName: 'com.tinysprout.learn',
      versionName: '1.0.0',
      targetAgeLabel: 'Ages 0–5',
      privacyPolicyUrl: 'https://tinysprout.example/privacy',
      supportEmail: 'parents@tinysprout.example',
    },
  };

  const readiness = calculateLaunchReadiness(plan);
  assert.equal(readiness.completedCount, 1);
  assert.equal(readiness.totalCount, 2);
  assert.equal(readiness.percent, 50);
  assert.equal(readiness.errorCount, 0);

  const brief = generateLaunchMarkdownBrief(plan);
  assert.match(brief, /TinySprout — Google Play Launch Brief/);
  assert.match(brief, /\[x\] \*\*No Ads\*\*/);
});

test('voice configuration normalizes safely and generates deterministic cache keys', async () => {
  const { normalizeVoiceName, buildTtsCacheKey, VOICE_STYLE_PROMPTS } = await import('./toddlerRules');
  assert.equal(normalizeVoiceName('Kore'), 'Kore');
  assert.equal(normalizeVoiceName('Zephyr'), 'Zephyr');
  assert.equal(normalizeVoiceName('InvalidVoice'), 'Kore');
  assert.equal(normalizeVoiceName(undefined), 'Kore');
  assert.equal(
    buildTtsCacheKey('  Cow. Moo! ', 'en-US', 'Kore', 'motherly'),
    'en-US::Kore::motherly::cow. moo!',
  );
  assert.match(VOICE_STYLE_PROMPTS.motherly, /motherly/i);
  assert.match(VOICE_STYLE_PROMPTS.whisper, /soft/i);
});

test('alphabet helpers wrap cleanly A-Z and Z-A and format letter case', async () => {
  const { getNextAlphabetIndex, formatLetterDisplay, formatAlphabetText } = await import('./toddlerRules');
  assert.equal(getNextAlphabetIndex(0, -1, 26), 25);
  assert.equal(getNextAlphabetIndex(25, 1, 26), 0);
  assert.equal(getNextAlphabetIndex(3, 2, 26), 5);
  assert.equal(formatLetterDisplay('A', 'a', 'both'), 'Aa');
  assert.equal(formatLetterDisplay('A', 'a', 'upper'), 'A');
  assert.equal(formatLetterDisplay('A', 'a', 'lower'), 'a');
  assert.equal(formatAlphabetText('Apple', 'both'), 'Apple');
  assert.equal(formatAlphabetText('Apple', 'upper'), 'Apple');
  assert.equal(formatAlphabetText('Apple', 'lower'), 'apple');
  assert.equal(formatAlphabetText('X-ray', 'lower'), 'x-ray');
  assert.equal(formatAlphabetText('A is for Apple', 'lower'), 'a is for apple');
});

test('selectWarmOfflineVoice prefers local warm female voices in matching language', async () => {
  const { selectWarmOfflineVoice } = await import('./toddlerRules');
  const voices = [
    { name: 'eSpeak en-US', lang: 'en-US', localService: true },
    { name: 'Google US English', lang: 'en-US', localService: false },
    { name: 'Samantha', lang: 'en-US', localService: true },
    { name: 'Amélie', lang: 'fr-FR', localService: true },
  ];
  assert.equal(selectWarmOfflineVoice(voices, 'en-US')?.name, 'Samantha');
  assert.equal(selectWarmOfflineVoice(voices, 'fr-FR')?.name, 'Amélie');
  assert.equal(selectWarmOfflineVoice([], 'en-US'), null);
});

test('A-Z alphabet cards each have a picture, call out each letter once, and stay toddler-simple', async () => {
  const { ALPHABET_CARDS } = await import('../data/alphabet');
  assert.equal(ALPHABET_CARDS.length, 26);

  for (const card of ALPHABET_CARDS) {
    assert.ok(card.illustrationId, `Missing illustrationId on ${card.letter}`);
    assert.equal(card.speechPhrase, `${card.letter} is for ${card.word}.`);
    assert.equal(card.phonics, `${card.letter} is for ${card.word}`);
  }
});

test('toggleCountTile flips only the selected tile and toggles it back on repeat tap', async () => {
  const { toggleCountTile } = await import('./toddlerRules');

  const first = toggleCountTile([], 0, 5);
  assert.deepEqual(first, { flipped: [5], selected: 5, action: 'reveal' });

  const second = toggleCountTile(first.flipped, first.selected, 3);
  assert.deepEqual(second, { flipped: [5, 3], selected: 3, action: 'reveal' });

  const hideThree = toggleCountTile(second.flipped, second.selected, 3);
  assert.deepEqual(hideThree, { flipped: [5], selected: 0, action: 'hide' });

  const hideFive = toggleCountTile(hideThree.flipped, hideThree.selected, 5);
  assert.deepEqual(hideFive, { flipped: [], selected: 0, action: 'hide' });
});

test('getTokenLayout returns exact non-overlapping positions for numbers 1 to 10', async () => {
  const { getTokenLayout } = await import('./toddlerRules');
  for (let n = 1; n <= 10; n += 1) {
    const layout = getTokenLayout(n);
    assert.equal(layout.points.length, n);
    for (let i = 0; i < layout.points.length; i += 1) {
      for (let j = i + 1; j < layout.points.length; j += 1) {
        const dx = layout.points[i].x - layout.points[j].x;
        const dy = layout.points[i].y - layout.points[j].y;
        const dist = Math.hypot(dx, dy);
        assert.ok(dist > layout.radius * 2, `Overlap at count=${n} indices ${i},${j}`);
      }
    }
  }
});

test('buildTapMatchPrompts asks a clear question first and celebrates after solving', async () => {
  const { buildTapMatchPrompts } = await import('./toddlerRules');
  const prompts = buildTapMatchPrompts('Dog', 'Woof woof!');
  assert.equal(prompts.question, 'Where is the Dog?');
  assert.equal(prompts.nudge, "Let's look for the Dog.");
  assert.equal(prompts.celebration, 'Yay! You found the Dog! Woof woof!');
});

test('age check routes Yes (aged 2-3) to home and No to underDevelopment after 5s intro', async () => {
  const { LANDING_INTRO_DURATION_MS, resolveAgeCheckDestination } = await import('./toddlerRules');
  assert.equal(LANDING_INTRO_DURATION_MS, 5000);
  assert.equal(resolveAgeCheckDestination(true), 'home');
  assert.equal(resolveAgeCheckDestination(false), 'underDevelopment');
});


