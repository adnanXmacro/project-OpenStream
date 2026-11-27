# Backend contract (what the UI calls)

Source of truth: `dashboard/lib/api.ts` (axios instance, `withCredentials: true`,
base URL from `lib/config.ts`). Verified by reading the code, not by running it.

GET  /home?page, /movies?page, /search?q&page, /search-suggestions?q
GET  /detail/{id}, /episodes/{id}?page, /stream/{id}?season&episode&quality&resource_id
GET  /subtitles/{id}?se&ep, /rankings?tabId, /tab/{tabId}?page
GET  /anime /short-tv /kids /education /music /asian /western /nollywood /game  (?page)
GET  /history?page, /watchlist?page, /user-info, /history/position?subject_id&resource_id
GET  /post/count/{id}, /post/list/{subjectId}?page, /groups/trending, /groups/interactive
POST /request-otp, /login, /register, /logout
POST /watchlist/toggle, /history/add/{subjectId}, /history/delete/{id}, /history/progress,
     /history/position, /history/seen, /post/create, /launch-player

UI routes (static export): `/`, `/detail?id=`, `/watch?id=&s=&e=`, `/profile`.

Used directly by pages (not via axios helpers), all relative to the base URL:
  /sub-proxy?u=   /play-compat/{id}?season&episode&quality   /download/{id}?...&title
Player also special-cases URLs that start with the base URL or contain localhost.

Rule: UI work must not change these paths, params or response shapes.
