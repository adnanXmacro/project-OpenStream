# Troubleshooting (symptom -> likely cause -> exact fix)

Collect logs first (device with USB debugging):
    adb logcat | grep -iE "python|openstream|chromium|AndroidRuntime"
Python prints show up under tags containing "python". Test the backend from a PC with
    adb forward tcp:8000 tcp:8000   then open http://127.0.0.1:8000/health and /home
(`adb forward tcp:3000 tcp:3000` for the static site.)

| Symptom | Likely cause | Fix |
|---|---|---|
| Plain unstyled HTML, stuck on "Synchronizing Catalog" | aapt dropped `_next/` (folders starting with `_`) from APK assets | Keep `androidResources.ignoreAssetsPattern` in `app/build.gradle.kts`. Verify `unzip -l app-debug.apk \| grep assets/www/_next` lists files. Clean rebuild. |
| Error text "assets/www/_next is missing" | Same as above | Same fix |
| Styled page but no data / empty rows / spinner forever | Dashboard cannot reach the API. Usual causes: built with the wrong API base, or CORS | `grep -rl "127.0.0.1:8000" dashboard/out/_next` must match; it must NOT contain `localhost:8000`. Rebuild with `scripts/build_web.sh`. Page and API must both use `127.0.0.1` (localhost vs 127.0.0.1 are different sites, which breaks cookies). `launcher.py` sets CORS to `http://127.0.0.1:3000` and `http://localhost:3000`. |
| Login works then logs out / never sticks | Cookie blocked or host mismatch | Same 127.0.0.1 rule above; confirm `CookieManager.setAcceptCookie(true)` in `MainActivity` |
| Screen says "The on-device backend did not start" | Python import/start failure | Read the traceback in logcat. `ImportError` on `pydantic_core`/`httpx` etc. -> package has no Android wheel: change the pin in `chaquopy { pip { } }`. "Address already in use" -> something holds port 8000/3000; change `API_PORT`/`WEB_PORT` in `launcher.py`, `BackendRuntime.kt`, and rebuild the web with the new API base. |
| White page with `ERR_CLEARTEXT_NOT_PERMITTED` | Network security config not applied | Manifest must have `android:networkSecurityConfig="@xml/network_security_config"`; the XML must allow cleartext for `127.0.0.1` and `localhost` |
| App crashes instantly on launch | ABI mismatch or Python start failure | `abiFilters` only has `arm64-v8a` and `x86_64`; a 32-bit-only device needs `armeabi-v7a` added (and wheels for it). Check `AndroidRuntime` lines in logcat. |
| Gradle: "Upstream backend not found" | Submodule missing | `git submodule add <UPSTREAM_REPO_URL> backend/upstream` (`git submodule update --init` after clone) |
| Gradle: "Dashboard build not found" | Web not built | `scripts/build_web.sh` first |
| Gradle: pip install fails | No Android wheel for a pinned package | Open the failing package in the log; check Chaquopy's wheel index for your Chaquopy/Python version; loosen or change the pin (pydantic-core is the usual one) |
| Gradle: plugin/AGP/Kotlin version errors | Version set mismatch | Bump AGP, Kotlin, Gradle wrapper and Chaquopy to a combination Chaquopy's docs list as compatible |
| Video never plays | Player scripts load from jsDelivr (needs internet) or stream/ffmpeg endpoint failing | Check device is online; read logcat `chromium` console errors; `/download` and transcoding need ffmpeg (not on Android) |
| Fullscreen video stuck / back button exits app | WebChromeClient custom view handling | See `MainActivity.kt` (`onShowCustomView`, back-press callback) |
| No update prompt | `UPDATE_JSON_URL` empty, `versionCode` in `version.json` not higher, or `downloadUrl` not https | Fix in `app/build.gradle.kts` / `version.json` |

## Permissions
The app only declares INTERNET and ACCESS_NETWORK_STATE. Both are "normal" permissions
that Android grants automatically at install, so no permission prompt is expected.
Add more only when a feature needs them (e.g. notifications on Android 13+, storage for
downloads).
