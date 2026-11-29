/**
 * Cloudflare Worker entry. `bun run build:worker` bundles this into dist/worker.js;
 * the same handler runs locally under Bun (src/server.ts).
 */
import { handleRequest } from "../src/app.ts";

export default {
  fetch: handleRequest,
};
