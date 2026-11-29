/**
 * Runtime configuration. Everything has a safe default so the service starts
 * with zero setup; override through environment variables.
 */

const pkg = { name: "lama-music-api", version: "1.0.0" };

/**
 * Environment overrides. Bun provides `process.env`; Workers may not, so this
 * stays optional and every setting below has a working default.
 */
const env: Record<string, string | undefined> =
  (globalThis as { process?: { env?: Record<string, string | undefined> } }).process?.env ?? {};

export const config = {
  service: "lama-music-api",
  version: pkg.version,
  port: Number(env.PORT ?? 8788),
  hostname: env.HOST ?? "127.0.0.1",

  /** MusicBrainz asks every client for a descriptive User-Agent with contact info. */
  userAgent:
    env.MB_USER_AGENT ??
    `LamaMusicAPI/${pkg.version} ( https://github.com/tahmid-fx/lama-music )`,

  /** MusicBrainz allows ~1 request/second per IP; we queue globally to stay polite. */
  musicbrainzBase: env.MUSICBRAINZ_BASE ?? "https://musicbrainz.org/ws/2",
  musicbrainzMinGapMs: Number(env.MB_MIN_GAP_MS ?? 1100),

  itunesBase: env.ITUNES_BASE ?? "https://itunes.apple.com",

  upstreamTimeoutMs: Number(env.UPSTREAM_TIMEOUT_MS ?? 9000),

  /** Shared response cache. Catalog data changes slowly, so 10 minutes is safe. */
  cacheTtlMs: Number(env.CACHE_TTL_MS ?? 10 * 60 * 1000),
  cacheMaxEntries: Number(env.CACHE_MAX_ENTRIES ?? 500),

  /** Simple per-IP limiter to keep the public deployment healthy. */
  rateLimit: {
    windowMs: Number(env.RATE_LIMIT_WINDOW_MS ?? 60_000),
    max: Number(env.RATE_LIMIT_MAX ?? 120),
  },

  corsOrigin: env.CORS_ORIGIN ?? "*",
  defaultLimit: 20,
  maxLimit: 50,
} as const;
