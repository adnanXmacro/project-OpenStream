# Running and updating the backend

1. Add upstream once (replace the URL; see NOTICE.md):
       git submodule add <UPSTREAM_REPO_URL> backend/upstream
2. Follow the upstream README to install and start its backend (Python 3.10+, FFmpeg
   on PATH per upstream docs). Default address: http://localhost:8000
3. Point the UI at it: `dashboard/.env.local` -> NEXT_PUBLIC_API_BASE_URL=<address>
   (no trailing slash). Restart/rebuild the dashboard; this value is build-time.

## When upstream changes
    git submodule update --remote backend/upstream
    git add backend/upstream && git commit -m "chore: bump upstream backend"
Then diff upstream `dashboard/lib/api.ts` against ours:
- Same endpoints/shapes -> nothing else to do.
- Changed endpoints/shapes -> edit ONLY `dashboard/lib/api.ts` (and `lib/config.ts`),
  update `docs/BACKEND_CONTRACT.md`, run `npm run build`.
Upstream UI changes (pages/components) are intentionally NOT merged; OpenStream owns
its UI.

## Hot swapping
Changing the backend address needs no code change, only the env var (rebuild for
production builds). Changing response shapes needs a code change in lib/api.ts.

## Android
The Android build bundles whatever is in `backend/upstream` at build time (Gradle copies
`moviebox_api_server.py` and `moviebox_api/`). Updating upstream therefore means:
bump the submodule -> check `lib/api.ts` still matches -> bump `versionCode` and
`version.json` -> rebuild and publish a new APK release.
