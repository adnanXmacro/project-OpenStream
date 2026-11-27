# Placeholders to fill (exact locations)

Search the repo for `<UPSTREAM_REPO_URL>`, `<UPSTREAM_AUTHOR>`, `<YOU>`, `ORIGINAL AUTHOR`
to find them all. Ask the owner for any value you do not have; never invent one.

| # | What | Where | Value |
|---|------|-------|-------|
| 1 | Upstream repo URL (the MIT backend repo, `moviebox-internal-api`) | `NOTICE.md` line 6; the `git submodule add` command in `backend/README.md`, `docs/UPSTREAM_SYNC.md`, `docs/ANDROID_BUILD.md` | Owner provides. Run `git submodule add <URL> backend/upstream` once. |
| 2 | Upstream author name | `NOTICE.md` line 7 | From the upstream repo |
| 3 | Original copyright line | `LICENSE` line 3 | Copy the exact "Copyright (c) ..." line from the upstream repo's LICENSE file. Keep the OpenStream line below it. |
| 4 | App name | `android/app/src/main/res/values/strings.xml` (`app_name`); web title in `dashboard/app/layout.tsx` and header text in `dashboard/app/page.tsx` | Currently "OpenStream" |
| 5 | Package id | `android/app/build.gradle.kts`: `applicationId` and `namespace`; rename folder `android/app/src/main/java/com/openstream/app` and the `package` lines in the 3 Kotlin files to match | Owner's id, e.g. `com.<name>.openstream` |
| 6 | App icon | Replace `android/app/src/main/res/drawable/ic_launcher_foreground.xml` (placeholder triangle) and keep/adjust `res/mipmap-anydpi-v26/ic_launcher*.xml`; replace `dashboard/app/favicon.ico` | Owner's icon |
| 7 | Updater URL | `android/app/build.gradle.kts`: `UPDATE_JSON_URL` (empty = updater off) | Raw GitHub URL of this repo's `version.json` |
| 8 | Release download link | `version.json`: `downloadUrl` (`<YOU>/<REPO>`) | Owner's GitHub release APK URL; bump `versionCode`/`versionName` each release, matching `app/build.gradle.kts` |
| 9 | Release signing key | Create a keystore, add a signing config; NEVER commit it (`.gitignore` blocks `*.jks`/`*.keystore`) | Owner generates |

Checks after filling: `grep -rn "<UPSTREAM\|<YOU>\|ORIGINAL AUTHOR" .` returns nothing.
