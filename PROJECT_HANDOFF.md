# TinySprout — Project Ideation, Decisions & Handoff Context

Use this handoff file when moving **TinySprout** to another Google AI Studio account, GitHub repository, or local Android Studio setup so all product context, toddler-UX refinements, and packaging details stay intact alongside the code.

## 1. Product Vision & Target Audience
- **Name:** TinySprout (`com.tinysprout.toddlerlearn`)
- **Audience:** Toddlers aged **2–3 years** (`18–24 mo` and `2–3 yrs` calm modes).
- **Design Principles:** Warm cream-linen picture-book aesthetic (`#FAF7F2` background, `#3F6E5B` sage green, `#292524` charcoal, Bricolage Grotesque + DM Sans bundled locally), zero ads, zero tracking SDKs, zero harsh fail buzzers, and **100% offline/APK-ready** operation.

## 2. Core User Flow & Implemented Refinements
1. **Landing Sequence (`src/components/LandingExperience.tsx`)**
   - Plays a calm **5-second storybook animation** introducing TinySprout's purpose (growing sprout surrounded by Letters, 1–10 Counting, Shapes, and Peekaboo).
   - Follows with **"Is your toddler aged 2–3?"**:
     - **Yes** → enters the 6-world Home Page.
     - **No** → shows *"Our app for grown-up is still under development. Check back after few days."* with a **Back** button.
2. **Home Screen World Order (`src/App.tsx`)**
   - Exact order: **A–Z Alphabet**, **Count 1 to 10**, **First Words**, **Colors & Shapes**, **Tap & Match**, **Peekaboo Friends**.
   - **Grown-Ups button removed** from the toddler UI (`?voicelab=1` remains parked and unlinked for optional offline MP3 auditioning later).
3. **A–Z Alphabet (`src/data/alphabet.ts`, `src/components/AlphabetArtwork.tsx`, `src/components/worlds/AlphabetWorld.tsx`)**
   - Simplified for toddlers after testing: **one letter → one familiar everyday noun → one matching tappable SVG picture → one spoken phrase** (`"A is for Apple."` through `"Z is for Zebra."`).
   - Removed adult IPA symbols, linguistics jargon, repeated letter announcements, and extra secondary words.
   - Switching to lowercase (**abc**) lowercases the letter, spotlight word, subtitle, and grid labels consistently.
4. **Count 1 to 10 (`src/components/worlds/CountingWorld.tsx`)**
   - Each tile shows **N wooden beads or N apples** matching its numeral (`1` item up to `10` items) in spaced subitizing layouts (`getTokenLayout`).
   - Tapping a tile flips **only that tile** (with 3D flip animation) to display an extra-large numeral and highlights only the tapped selection; tapping again flips it back.
5. **Tap & Match (`src/components/worlds/TapMatchWorld.tsx`)**
   - Automatically speaks the question first (`"Where is the Dog?"`) on entry and on each new round, nudges gently on wrong taps, and celebrates (`"Yay! You found the Dog! Woof woof!"`) only after solving.
6. **100% Offline Readiness & Noise Fixes**
   - Fonts (`@fontsource/*`), world photography (`src/assets/images/*`), SVG artwork, and PWA icons (`public/`) are bundled locally with `vite-plugin-pwa`.
   - Voiceover defaults to **on-device speech synthesis** (`voiceSource: 'offline'`) with zero external API calls needed during play.
   - Vite HMR WebSocket error in proxied previews is suppressed cleanly in `server.ts`.

## 3. Google Play Store Packaging Assets Included
- **Capacitor Android Project (`android/`, `capacitor.config.json`):** Configured for `com.tinysprout.toddlerlearn`, `targetSdkVersion 35`, `versionName "1.0.0"`, `WebView.MetricsOptOut = true`, TinySprout adaptive/round launcher icons (`mipmap-*`), and `#FAF7F2` splash screens (`drawable*/splash.png`).
- **Play Store Kit (`play-store/`):** `icon-512x512.png`, `feature-graphic.png` (`1024×500`), and `store-listing.md` (Play Console metadata + keystore `.aab` signing instructions).
- **Privacy & Verification (`public/privacy.html`, `public/.well-known/assetlinks.json`):** Ready Families Policy privacy page and Digital Asset Links template.
- **CI Workflow (`.github/workflows/play-store-aab.yml`):** Automated GitHub Actions build for `.aab` and debug `.apk`.

## 4. Prompt to Bootstrap a New Account Session
If you continue development in a new AI Studio account after remixing or importing from GitHub, paste this as your first message:
> *Read `PROJECT_HANDOFF.md` and `play-store/store-listing.md` first to load full context on TinySprout before making any changes.*
