import type { NextConfig } from "next";

// Static export: `npm run build` writes a self-contained site to `out/`.
// It is hosted from the Android app (and works on Cloudflare Pages / GitHub Pages).
// Dynamic routes were converted to query params (/detail?id=..., /watch?id=...)
// because a static export cannot pre-render unknown ids.
const nextConfig: NextConfig = {
  output: "export",
  trailingSlash: true,
  images: { unoptimized: true },
};

export default nextConfig;
