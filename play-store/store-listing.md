# Seedopy - For Toddlers — Google Play Store Packaging & Launch Guide

## Package Identity
- **App Name:** Seedopy - For Toddlers
- **Application ID (Package Name):** `com.seedopy.toddlers`
- **Version:** `1.0.0` (`versionCode 1`)
- **Android SDK Levels:** `compileSdk = 36` / `targetSdk = 36` (exceeds Google Play's API 35 requirement) / `minSdk = 24`
- **Build Stack:** Native Kotlin + Jetpack Compose + Gradle (Kotlin DSL)
- **Release Optimization:** R8 code shrinking (`isMinifyEnabled = true`) & resource shrinking (`isShrinkResources = true`)
- **Offline Assets:** All learning worlds, audio clips (`.ogg`), intro video (`.mp4`), fonts, and WebP illustrations are bundled in `app/src/main/res/` and `app/src/main/assets/`. Zero ads and zero tracking SDKs. Network access is used only for parent/guardian Google Sign-In (Firebase Auth) and sending the minimal parental consent notification.

## Store Listing Copy
- **Title (22/30 chars):** `Seedopy - For Toddlers`
- **Short Description (70/80 chars):** `Calm, ad-free A–Z, counting, words & peekaboo for toddlers aged 1.5–3.`
- **Category:** Education (Families / Designed for Ages Under 5)
- **Privacy Policy:** Included locally at `/privacy.html` (host publicly over HTTPS and paste the public URL in Google Play Console).
- **Support / Privacy Contact:** `end-user@seedopy.com`

## Full Description
Seedopy - For Toddlers is a calm, ad-free early learning app thoughtfully designed for toddlers aged 1.5 to 3.

Built like a gentle wooden picture book with soft cream colors, large touch targets, and friendly spoken words—without loud sounds, ads, popups, or third-party trackers:

• **A–Z Alphabet** — One letter, one familiar everyday word, and one matching picture with uppercase, lowercase, and paired letter modes.
• **Count 1 to 10** — Tactile wooden beads and apples showing 1–10 items that flip to reveal bold numbers and play gentle marimba notes.
• **First Words** — Animals, fruits, vehicles, and everyday objects with friendly spoken words and playful sounds.
• **Colors & Shapes** — Calm Montessori blocks and shapes with soft visual ripples.
• **Tap & Match** — Gentle discovery game that asks the question first with zero penalties.
• **Peekaboo Friends** — Warm interactive flaps to lift and smile.

Parent/guardian verification keeps play safe, co-viewed, and COPPA / GDPR-K aware, and all learning activities work offline once set up.

## Store Assets (`play-store/`)
- `play-store/icon-512x512.png` — 512×512 hi-res store icon (full-bleed warm cream background featuring the smiling Seedopy seed mascot)
- `play-store/feature-graphic.png` — 1024×500 Play Store banner aligned to **Seedopy - For Toddlers** with the smiling Seedopy seed mascot

## How to Generate the Private Upload Keystore
Run this once on your own computer and keep the `.jks` file and passwords **safely backed up outside Git**:

```bash
keytool -genkey -v \
  -keystore seedopy-upload.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias seedopy-upload
```

Print your SHA-1 and SHA-256 fingerprints:

```bash
keytool -list -v -keystore seedopy-upload.jks -alias seedopy-upload
```

## How to Update Firebase for `com.seedopy.toddlers`
1. Open **Firebase Console** → select your project → **Project settings** → **General** → **Your apps**.
2. Click **Add app → Android**, enter package name **`com.seedopy.toddlers`**, and nickname **`Seedopy - For Toddlers`**.
3. Paste the **SHA-1** and **SHA-256** fingerprints from:
   - Your **upload keystore** (`seedopy-upload.jks`)
   - Your **Google Play App Signing key** (Play Console → *Setup → App integrity → App signing key certificate*, after first upload)
   - Your local debug keystore if testing debug builds
4. Download the updated **`google-services.json`** and replace `app/google-services.json` in this repository.
5. Confirm **Google** sign-in is enabled under **Authentication → Sign-in method**.

## How to Build the Signed `.aab` for Google Play Console
This is a native Kotlin/Gradle project (not npm/Capacitor), so use Gradle directly:

### Option 1: Android Studio
1. Open this project root in Android Studio.
2. Choose **Build → Generate Signed App Bundle / APK → Android App Bundle**.
3. Select `seedopy-upload.jks`, enter your passwords/alias, select **`release`**, and upload `app/build/outputs/bundle/release/app-release.aab` to Play Console.

### Option 2: Command Line (JDK 21 + Android SDK)
```bash
./gradlew :app:bundleRelease
```
(When building locally for Play upload, sign the release build using Android Studio's signing wizard or inject your upload keystore properties locally—never commit your `.jks` or passwords.)

### Option 3: GitHub Actions CI
See `.github/workflows/play-store-aab.yml` (configure repository secrets `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`, plus `CONSENT_EMAIL_API_URL` and `CONSENT_EMAIL_API_KEY`).
