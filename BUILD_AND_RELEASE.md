# SQuranTwi Build, Testing & APK Release Instructions

## Project Overview
- **Application Name**: SQuranTwi
- **Package / Application ID**: `com.squrantwi.app`
- **Minimum SDK**: Android 7.0 (API 24)
- **Target / Compile SDK**: API 36
- **Architecture**: Hybrid Offline MVVM (Jetpack Compose, Room, DataStore, Media3 ExoPlayer & MediaSession, Media3 Transformer / lossless stream-copy audio extractor, WorkManager, Android SAF)
- **Cloud Dependencies**: None (no Firebase, no cloud auth, no cloud database)

## Building & Running Tests

### Run Offline Unit & Robolectric Tests
```bash
./gradlew :app:testDebugUnitTest
```
Tests verify:
- All 114 Surahs and 30 Juz divisions seeded offline in Room.
- Room migration (`MIGRATION_1_2`) preserving listening history, downloaded tracks, and saved A-B audio extracts across app updates.
- Offline search matching Surah name, Surah number, Juz number, reciter, and translator.
- Lossless A-B audio slicing for WAV and MP3 files (`AudioExtractorEngine`) producing independent playable files.
- Playback speed range (0.5x–2.0x) and A-B timestamp validation.
- App metadata, WhatsApp `wa.me` & `tel:` dialer intent formatting, and Ghanaian MoMo details.

### Build Debug APK
```bash
./gradlew :app:assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

### Build Release APK / AAB
Configure signing environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) or AI Studio release signing, then run:
```bash
./gradlew :app:assembleRelease
./gradlew :app:bundleRelease
```

### Donation Checkout Configuration
Update `DONATION_CHECKOUT_BASE_URL` in `app/build.gradle.kts` to your live Paystack or Hubtel hosted payment page URL. Payment credentials are never embedded in the APK.
