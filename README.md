# Study Timer

A small, fully-offline Android app to track how long you study.

- **Start / Stop timer.** Tap once to begin studying, tap again to stop. The
  running timer survives the app being closed or the phone restarting (it stores
  the start timestamp, so it keeps counting correctly).
- **Calendar.** Each day is shaded by how much you studied and shows the total.
  Tap any day to see its individual sessions (and delete one if you mis-logged).
- **Total over a period.** Pick a start and end date to get the summed study
  time for that range, plus a per-day average.

All data is stored locally on the device (Room/SQLite). No internet permission,
no accounts, no ads.

---

## How to turn this into an installable APK

You cannot run the app from source directly — Android source has to be compiled
into an `.apk`. There are two ways to do that. **Option A needs nothing installed
on your computer.**

### Option A — Build in the cloud with GitHub Actions (recommended, no setup)

1. Create a free account at https://github.com and create a new **empty** repository
   (it can be private).
2. Upload this whole project to it. Easiest way without git:
   - On the new repo page, click **"uploading an existing file"**.
   - Drag in all the files and folders from this project (keep the folder
     structure intact — the `.github`, `app`, and `gradle` folders matter).
   - Commit.
   *(Or, if you use git: `git init && git add . && git commit -m "init" &&
   git remote add origin <your-repo-url> && git push -u origin main`.)*
3. Go to the **Actions** tab of your repo. A workflow called **"Build APK"**
   runs automatically. Wait ~3–5 minutes for the green check.
4. Click into the finished run, scroll to **Artifacts**, and download
   **`study-timer-apk`**. Unzip it to get `app-debug.apk`.
5. Copy that APK to your phone and install it (see "Installing" below).

### Option B — Build locally with Android Studio

1. Install Android Studio (https://developer.android.com/studio).
2. **File ▸ Open** and select this project folder. Let it sync (it will
   download the SDK/dependencies the first time).
3. **Build ▸ Build App Bundle(s) / APK(s) ▸ Build APK(s)**.
4. When it finishes, click **locate** to find `app-debug.apk` under
   `app/build/outputs/apk/debug/`.

### Building from the command line (if you already have the Android SDK)

```bash
./gradlew assembleDebug
# output: app/build/outputs/apk/debug/app-debug.apk
```

---

## Installing the APK on your phone

1. Copy `app-debug.apk` to the phone (USB, Google Drive, email to yourself, etc.).
2. Open it with the phone's file manager.
3. Android will ask permission to "install unknown apps" — allow it for the app
   you're installing from (e.g. Files or your browser). This is normal for APKs
   that don't come from the Play Store.
4. Tap **Install**.

This is a **debug** build, which is fine for personal use. It is not signed for
the Play Store, but it installs and runs normally.

---

## Notes / design choices

- **Minimum Android version:** 8.0 (API 26). Covers virtually all phones in use.
- A session that crosses midnight is counted on the day it **started**.
- "Discard this session" on the timer screen throws away the current run without
  saving it (useful if you started by accident).
- Tech stack: Kotlin, Jetpack Compose (Material 3), Room. Gradle 8.7 / AGP 8.5.2.
