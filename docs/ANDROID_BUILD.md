# Android build (on-device backend)

## What the APK contains
- Kotlin shell (`android/`): a WebView + `BackendRuntime` + optional `UpdateChecker`.
- Chaquopy (Python 3.11) running the UNMODIFIED upstream backend on `127.0.0.1:8000`.
- The static dashboard (`dashboard/out`) served from private storage on `127.0.0.1:3000`
  by `launcher.py` (stdlib server). Same host => same-site => login cookies work.
- Everything (sessions, `local_history.json`) lives in the app's private storage.

## Prerequisites (build machine)
JDK 17, Android SDK (API 34), Node 20+/npm, Python 3.x on PATH (Chaquopy runs pip with
it), Gradle (or Android Studio, which can create the wrapper), internet for the first build.

## Steps
1. `git submodule add <UPSTREAM_REPO_URL> backend/upstream` (once; see UPSTREAM_SYNC.md).
2. `scripts/build_web.sh`   -> `dashboard/out` (API base baked as http://127.0.0.1:8000).
3. `cd android && gradle wrapper` (once), then `./gradlew assembleDebug`.
   Gradle copies `backend/upstream/{moviebox_api_server.py,moviebox_api/}` into
   `android/app/src/main/python/` and `dashboard/out` into `assets/www/` automatically.
   Or just run `scripts/build_android.sh`.
4. Install `android/app/build/outputs/apk/debug/app-debug.apk`.
Release: add a signing config with your own keystore (never commit it).

## Branding / identity (edit these)
- App name: `res/values/strings.xml` (`app_name`).
- Package id: `applicationId` + `namespace` in `app/build.gradle.kts`, and the Kotlin
  package/directory `com/openstream/app` (rename consistently).
- Icon: replace `res/drawable/ic_launcher_foreground.xml` / `res/mipmap-anydpi-v26/*`
  (placeholder), or generate with Android Studio's Image Asset tool.
- Updater: set `UPDATE_JSON_URL` in `app/build.gradle.kts` to the raw URL of your
  `version.json` (template at repo root). Bump `versionCode` each release and publish the
  APK as a GitHub Release matching `downloadUrl`.

## Known risks (NOTHING here has been built or run yet)
1. Python deps on Android: `pydantic-core` is a native (Rust) wheel. Check Chaquopy's
   wheel index for your Chaquopy/Python version; adjust pins if pip fails. Plain
   `uvicorn` is used on purpose (no uvloop/httptools).
2. Gradle/AGP/Kotlin/Chaquopy versions are a starting set; bump to the current
   compatible combination if Gradle complains.
3. `ffmpeg`/`ffprobe` are called by upstream (`/download`, duration probing, some
   transcoding). They do not exist on Android, so those endpoints will fail unless a
   binary is bundled. Core browse/search/detail/stream should not need them.
4. `/launch-player` (mpv/VLC) is desktop-only and meaningless here.
5. The player loads hls.js/dash.js from jsDelivr (`app/layout.tsx`), so playback needs
   internet. Bundling pinned copies is a good later improvement.
6. Ports 8000/3000 are fixed; a port clash makes the backend fail to start.
7. The backend runs as a thread in the app process; Android may kill it in the
   background. A foreground service is a possible later step (not needed for v1).
8. Web is single-user by design (one local history file), which suits one phone.

## Debug checklist: "unstyled page stuck on Synchronizing Catalog"
Symptom: plain black-on-white HTML, no styling, loading text never goes away.
Cause (fixed in `app/build.gradle.kts`): aapt drops asset folders starting with `_`, so
`_next/` (all CSS/JS) never reached the APK. Verify with:
    unzip -l app-debug.apk | grep "assets/www/_next"      # must list files
If the page is styled but still empty, test the backend instead: open
`http://127.0.0.1:8000/health` and `/home` inside the WebView (or via `adb forward`),
and read `adb logcat -s python`.
