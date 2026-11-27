# AI handoff - read before changing anything

## Project state
- Done: rebrand to **OpenStream**, backend base URL in one config, static-export
  routing, and an **Android project** (`android/`) that bundles the upstream backend
  and the dashboard so everything runs on the phone. NO visual/UI redesign has been
  made yet - the owner is doing the design. Do not restyle pages unless asked.
- Nothing has been compiled or run yet. Jobs in order: (1) `npm ci && npm run build`
  in `dashboard/` and fix errors; (2) follow `docs/ANDROID_BUILD.md`; (3) fix the
  risks listed there; (4) test on a device: home loads, search, detail, playback.

## Stack
Next.js 16.2.1 (App Router), React 19.2.4, Tailwind CSS 4, TypeScript 5, axios,
artplayer, hls.js, dashjs, lucide-react. `dashboard/AGENTS.md` warns this Next.js
version has breaking changes: read `dashboard/node_modules/next/dist/docs/` before
writing Next-specific code.

## First steps (compile)
    cd dashboard && npm install && npm run lint && npm run build
Needs Node 18+ (use a current LTS if the build asks for newer). Report/fix real errors;
do not silence them with `any` or eslint-disable unless unavoidable.

## What was changed from upstream's dashboard
1. Brand: title/description in `app/layout.tsx`, header text and component name in
   `app/page.tsx` (now "OpenStream"), package name `openstream-dashboard`.
2. `lib/config.ts` (new): `API_BASE_URL` from `NEXT_PUBLIC_API_BASE_URL`, default
   http://localhost:8000. Replaced every hardcoded `http://localhost:8000` in
   `lib/api.ts`, `app/watch/[id]/page.tsx`, `app/detail/[id]/page.tsx`; the player URL
   check in `components/VideoPlayer.tsx` now also matches the base URL.
3. Removed unused create-next-app sample SVGs from `public/`.
4. Static export (`next.config.ts`: `output: 'export'`). Dynamic routes became query
   routes: `app/detail/[id]` -> `app/detail?id=`, `app/watch/[id]` -> `app/watch?id=&s=&e=`
   (Suspense wrappers added). Navigation in `app/page.tsx` and `CollectionGrid.tsx`
   updated. Verify no other code builds `/detail/...` or `/watch/...` paths.
5. `android/`: Kotlin WebView shell + Chaquopy + `launcher.py` (see ANDROID_BUILD.md).
   `scripts/` has build helpers; `version.json` is the updater template.

## When something fails
Use `docs/TROUBLESHOOTING.md` (symptom -> cause -> exact fix) before guessing.

## Placeholders
See `docs/PLACEHOLDERS.md` for every value the owner must supply and the exact file
and line for each. Do not guess them.

## Rules
- Do NOT change endpoint paths, params, or response handling in `lib/api.ts` unless the
  backend changed (see `docs/BACKEND_CONTRACT.md`, `docs/UPSTREAM_SYNC.md`).
- Do NOT edit anything under `backend/` or the copies of upstream files Gradle puts in
  `android/app/src/main/python/` (only `launcher.py` there is ours). Do not add request-signing, auth-spoofing or
  upstream-service code to this repo; the frontend only calls the backend over HTTP.
- Keep `LICENSE` and `NOTICE.md`; fill the two placeholders (original copyright line,
  upstream URL/author) from the upstream repo before the first public push.
- Make UI changes in small commits: tokens -> Home (`app/page.tsx`) -> Detail -> Watch
  -> Profile. Extract components from the large pages (page.tsx ~750 lines) as you go.

## Known cleanup candidates (not done on purpose)
- `app/layout.tsx` loads hls.js and dash.js from jsDelivr at `@latest` while both are
  also npm deps; prefer the npm packages (pinned) to avoid surprise upgrades.
- `app/globals.css` is still create-next-app defaults (Arial body font, unused vars).
- `app/favicon.ico` is the default; replace with the OpenStream icon (also add the
  app icon under `dashboard/app/icon.png` or `public/`).
- `.env.local` is git-ignored; only `.env.example` is committed.

## Done checklist for any change
`npm run lint` and `npm run build` pass; endpoints in BACKEND_CONTRACT.md untouched;
docs updated if behavior changed.
