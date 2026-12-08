# Radhe Radhe – Naam Jaap

Google Play phone listing assets for `com.skysoftsolutions.localaiapp`, version 2.0.0 (14). Use `branding/`, `screenshots/en-US/`, `screenshots/hi-IN/` and the matching files in `listing/` in Play Console. Open `preview/store_listing_preview.html` locally to review both listings.

Before submitting, confirm the developer details and legacy EduElite disclosures in the privacy policy, publish it at a public URL, clear the artwork and audio rights, and complete the EduElite transition checks in `compliance/`. The asset validation report covers the supplied files.

## Project and feature mapping

| View | Implemented flow |
| --- | --- |
| Splash and Welcome | Splash routes to onboarding or Home. Onboarding introduces the mala, goal and progress. |
| Home | Daily count, completed malas, streak, goal progress and shortcuts. |
| Jaap | Touch counter, 108-bead mala, target selection, undo, reset, save and feedback controls. |
| Sankalp | Preset and custom daily goals and a shortcut to reminders. |
| Progress and History | Analytics, daily/session history and calendar tabs backed by local records. |
| Reminders | Enable, add, edit or remove reminder times. Android permissions affect delivery. |
| Radha Naam | Bundled chant playback, with offline audio controls. |
| Bhajan and Pravachan | Android document-picker audio import, playback and favourites. |
| My Sadhana | Settings and statistics, English/Hindi, theme and feedback controls, JSON backup and restore, and local practice reset. |

The Android app uses Compose Material 3 with a devotional palette and system sans-serif text. The primary colours are deep purple `#310B45`, magenta `#C21875`, rose `#920B64`, gold `#FFC65C`, lotus pink `#F8C7D8`, and cream `#FFF4E5`. The store art adapts the packaged mala, lotus and halo. In-app portraits and recordings have separate clearance items.

## Refresh the screenshots

Use a fresh emulator with synthetic practice data, a light theme and the app's built-in language selector, with a portrait screen and standard text scaling. To capture Welcome again in a second language, use a fresh emulator profile set to the intended language or switch the build’s local language preference while leaving onboarding incomplete. Verify the locale and visible content on each screen. Avoid personal data, notification banners and overlays.

```powershell
& .\playstore_assets\scripts\capture_screenshots.ps1 -Serial emulator-5554 -Locale en-US
& .\playstore_assets\scripts\capture_screenshots.ps1 -Serial emulator-5554 -Locale hi-IN
python .\playstore_assets\scripts\generate_assets.py
```

The capture script prompts for each screen. Use `-Screen 03-jaap` for a single screen on the foreground app. Use `-ApkPath` to install and open a built debug APK on a disposable emulator. The generator requires Python and Pillow plus Windows PowerShell and Nirmala UI for Devanagari shaping. Use `--validate-only` to verify an extracted package and rewrite the preview, validation report, manifest and ZIP without needing project artwork.

The promotional panels add typography and decoration outside the captured UI. Each source frame stays uncropped and scales proportionally for the 1080 × 1920 canvas. Store copy reflects the code paths above. See the validation report for file results and the separate release gates.
