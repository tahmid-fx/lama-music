import { config } from "./config.ts";
import { handleRequest } from "./app.ts";

const server = Bun.serve({
  port: config.port,
  hostname: config.hostname,
  fetch: handleRequest,
});

console.log(`${config.service} v${config.version} listening on http://${config.hostname}:${server.port}`);
console.log(`docs: http://${config.hostname}:${server.port}/  ·  spec: /openapi.json`);
