# TinySprout — Google Play Store Packaging & Launch Guide

## Package Identity
- **App Name:** TinySprout
- **Application ID (Package Name):** `com.tinysprout.toddlerlearn`
- **Version:** `1.0.0` (`versionCode 1`)
- **Android Target / Min SDK:** `targetSdkVersion 35` / `minSdkVersion 23`
- **Offline Assets:** All fonts, worlds, SVG illustrations, and sound chimes are bundled directly inside `android/app/src/main/assets/public`. Zero ads, zero tracking SDKs, zero network calls required during play.

## Store Listing Copy
- **Title (28/30 chars):** `TinySprout: Calm Toddler Learn`
- **Short Description (74/80 chars):** `Calm, ad-free A-Z, counting, words & peekaboo built for toddlers aged 2-3.`
- **Category:** Education (Families / Designed for Ages Under 5)
- **Privacy Policy:** Included locally at `/privacy.html` (host publicly over HTTPS for Play Console).

## Full Description
TinySprout is a calm, ad-free early learning app thoughtfully designed for toddlers aged 2 to 3.

Built like a gentle wooden picture book with soft cream colors, large touch targets, and on-device spoken words—without loud sounds, popups, or external trackers:

• **A–Z Alphabet** — One letter, one familiar everyday word, and one matching picture with uppercase, lowercase, and paired letter modes.
• **Count 1 to 10** — Tactile wooden beads and apples showing 1–10 items that flip to reveal bold numbers and play calm marimba notes.
• **First Words** — Animals, fruits, and everyday objects with friendly spoken words and playful sounds.
• **Colors & Shapes** — Calm Montessori blocks and shapes with soft visual ripples.
• **Tap & Match** — Gentle discovery game that asks the question first with zero penalties.
• **Peekaboo Friends** — Warm interactive flaps to lift and smile.

## How to Generate the Signed `.aab` for Google Play Console

### Option 1: Android Studio (Visual)
1. Run `npm run android:sync`
2. Run `npm run android:open` (opens `android/` in Android Studio)
3. Choose **Build → Generate Signed App Bundle / APK → Android App Bundle**
4. Create or select your upload keystore, build `release`, and upload `android/app/build/outputs/bundle/release/app-release.aab` to Play Console.

### Option 2: Command Line (JDK 21 + Android SDK installed)
1. Generate an upload keystore once (keep safe outside git):
   ```bash
   keytool -genkey -v -keystore tinysprout-upload.jks -keyalg RSA -keysize 2048 -validity 10000 -alias tinysprout
   ```
2. Export signing env vars and build:
   ```bash
   export ANDROID_KEYSTORE_PATH="$(pwd)/tinysprout-upload.jks"
   export ANDROID_KEYSTORE_PASSWORD="your-store-password"
   export ANDROID_KEY_ALIAS="tinysprout"
   export ANDROID_KEY_PASSWORD="your-key-password"
   npm run android:bundle
   ```
   Output: `android/app/build/outputs/bundle/release/app-release.aab`

### Option 3: GitHub Actions CI
Push the repo to GitHub with `ANDROID_KEYSTORE_*` secrets configured (`.github/workflows/play-store-aab.yml` builds the `.aab` automatically).
