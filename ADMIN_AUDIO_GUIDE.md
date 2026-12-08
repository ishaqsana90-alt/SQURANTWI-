# SQuranTwi Administrator Audio Packaging & APK Release Guide

SQuranTwi uses a **100% non-cloud, hybrid offline architecture**. Only the application owner/administrator can add, update, or remove central Quran recitations and Twi translations by packaging audio recordings into updated APK / AAB releases (or companion offline audio packs).

Listeners **never** have upload access to the central library, and listener data (**Listening History**, **Downloaded Audio**, and **Saved A-B Extracts**) is strictly preserved across APK upgrades via Room Database migrations.

---

## 1. Adding New Audio Recordings to an APK Release

### Step 1: Prepare & Compress Audio
- Recommended formats:
  - **Twi translations / speech**: `.m4a` (AAC-LC, 48–64 kbps mono/stereo) or `.mp3` (64–96 kbps).
  - **Arabic Quran recitations**: `.m4a` (AAC-LC, 96–128 kbps) or `.mp3` (128 kbps).
- Organize files cleanly inside `app/src/main/assets/audio/`:
  ```text
  app/src/main/assets/audio/
  ├── catalog.json
  ├── twi/
  │   ├── surah_001_al_fatihah_twi.m4a
  │   └── surah_002_al_baqarah_twi.m4a
  └── arabic/
      ├── surah_001_al_fatihah_ar.m4a
      └── surah_002_al_baqarah_ar.m4a
  ```

### Step 2: Update `app/src/main/assets/audio/catalog.json`
Add each recording entry under `"tracks"`. `AudioCatalogLoader` automatically verifies that each `assetPath` exists in the APK before marking `isAvailable = true`.

Example `catalog.json`:
```json
{
  "libraryVersion": "1.1.0",
  "releaseDate": "2026-12-20",
  "releaseNotes": "Added Surah Al-Fatihah and Al-Baqarah Twi translations.",
  "tracks": [
    {
      "id": "twi_001_full",
      "surahNumber": 1,
      "surahName": "Al-Fātiḥah",
      "juzNumber": 1,
      "ayahNumber": null,
      "title": "Surah Al-Fatihah (Twi Translation)",
      "description": "Complete Twi audio translation",
      "language": "TWI",
      "reciterOrTranslator": "Sheikh Ishaq Sanaullah Frimpong",
      "durationMs": 145000,
      "assetPath": "audio/twi/surah_001_al_fatihah_twi.m4a",
      "format": "M4A",
      "fileSizeBytes": 1160000
    }
  ]
}
```
Supported `language` values: `"TWI"`, `"ARABIC"`, `"COMBINED"`.
Supported `format` values: `"MP3"`, `"M4A"`, `"AAC"`, `"WAV"`.

---

## 2. APK Size Limits & Companion Offline Audio Pack Strategy

- **Google Play / Android APK practical limits**:
  - Standard universal `.apk` files should ideally stay under **100–150 MB** for reliable sharing over WhatsApp/mobile data in Ghana.
  - Android App Bundles (`.aab`) support **Install-Time Asset Delivery** up to **1 GB** via Play Asset Delivery.
- **When the full 114-Surah Twi + Arabic library exceeds practical APK size**:
  1. Bundle lightweight/core Surahs (e.g., Juz Amma & Al-Fatihah) inside `app/src/main/assets/audio/`.
  2. Package remaining Surah audio files into a compressed **Offline Audio Pack (`.zip`)** named with Surah numbers (e.g., `surah_002_baqarah_twi.mp3`, `surah_018_kahf_twi.mp3`) and distribute that `.zip` alongside the APK (SD card, USB, WhatsApp, or direct offline transfer).
  3. Listeners can open **Downloaded Audio Library -> Import Offline Audio / Pack** (using zero-permission Android SAF) to load the pack straight into offline storage.

---

## 3. Versioning & Preserving User Data Across Updates

Before releasing an update in `app/build.gradle.kts`:
1. Increment `versionCode` (e.g., `1` -> `2`).
2. Update `versionName` (e.g., `"1.0.0"` -> `"1.1.0"`).
3. Update `AUDIO_LIBRARY_VERSION` and `RELEASE_DATE` `buildConfigField` values to match `catalog.json`.
4. **Database Schema Changes**: If you ever modify Room `@Entity` tables, increment `QuranDatabase` `version` and add a concrete `Migration(old, new)` in `QuranDatabase.kt`. Never use `fallbackToDestructiveMigration()`, so `listening_history`, `audio_tracks` (downloaded/imported), and `extracted_audio` (A-B clips) are always preserved.
5. Sign the updated APK with the **same release keystore** so Android installs it as an in-place upgrade over previous versions.
