/** @type {import('next').NextConfig} */

// URL du backend Spring Boot. Les appels /api/* du navigateur sont relayés vers lui,
// ce qui évite toute configuration CORS côté backend.
const BACKEND_URL = process.env.BACKEND_URL ?? "http://localhost:8081";

const nextConfig = {
  cacheComponents: true,
  partialPrefetching: true,
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
  images: {
    // Photos de démonstration Unsplash (voir data/content.js pour les remplacer)
    remotePatterns: [{ protocol: "https", hostname: "images.unsplash.com", pathname: "/**" }],
  },
  async rewrites() {
    return [{ source: "/api/:path*", destination: `${BACKEND_URL}/api/:path*` }];
  },
};

export default nextConfig;
