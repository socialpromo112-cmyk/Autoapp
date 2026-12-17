import http from "node:http";\nimport { timingSafeEqual } from "node:crypto";

const PORT = Number(process.env.PORT || 8080);
const API_BASE = "https://api.pr.social/api/v1";
const API_TOKEN = process.env.PR_SOCIAL_API_TOKEN || "";\nconst APP_ACCESS_KEY = process.env.APP_ACCESS_KEY || "";
const WINDOW_MS = 60_000;
const MAX_REQUESTS = 60;
const requests = new Map();

function send(res, status, body) {
  res.writeHead(status, {
    "content-type": "application/json; charset=utf-8",
    "cache-control": "no-store",
    "x-content-type-options": "nosniff"
  });
  res.end(JSON.stringify(body));
}

function allowed(req) {
  const key = req.socket.remoteAddress || "unknown";
  const now = Date.now();
  const old = requests.get(key);
  if (!old || now - old.start >= WINDOW_MS) {
    requests.set(key, { start: now, count: 1 });
    return true;
  }
  old.count += 1;
  return old.count <= MAX_REQUESTS;
}

async function upstream(path) {
  if (!API_TOKEN.startsWith("prsa_")) {
    throw new Error("PR.SOCIAL API token is not configured on the server.");
  }
  const url = new URL(API_BASE + path);
  url.searchParams.set("api_token", API_TOKEN);
  const response = await fetch(url, {
    method: "GET",
    headers: { "accept": "application/json" },
    signal: AbortSignal.timeout(15_000)
  });
  const raw = await response.text();
  let data;
  try { data = JSON.parse(raw); }
  catch { throw new Error("PR.SOCIAL returned a non-JSON response."); }
  if (!response.ok) {
    throw new Error("PR.SOCIAL request failed (HTTP " + response.status + ").");
  }
  if (data && typeof data === "object" && data.error) {
    throw new Error(String(data.error));
  }
  return data;
}

const server = http.createServer(async (req, res) => {
  if (req.method !== "GET") return send(res, 405, { error: "Method not allowed" });
  if (!allowed(req)) return send(res, 429, { error: "Too many requests. Try again shortly." });

  const path = new URL(req.url, "http://localhost").pathname;
  if (path === "/health") {
    return send(res, 200, { ok: true, service: "pr-social-autotasker-backend", apiConfigured: API_TOKEN.startsWith("prsa_") });
  }

  if (path !== "/api/dashboard") {
    return send(res, 404, { error: "Not found" });
  }

  try {
    const [health, services, accounts] = await Promise.all([
      upstream("/health"),
      upstream("/services"),
      upstream("/accounts")
    ]);
    return send(res, 200, { ok: true, health, services, accounts, updatedAt: new Date().toISOString() });
  } catch (error) {
    return send(res, 502, { error: error instanceof Error ? error.message : "Upstream request failed" });
  }
});

server.listen(PORT, "0.0.0.0", () => {
  console.log("PR.SOCIAL backend listening on " + PORT);
});
