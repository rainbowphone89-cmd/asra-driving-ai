import { loadRuntimeSecret } from "../src/runtime-secret.mjs";

// Deploy only as a temporary IAM-invoked Lambda. Never attach an HTTP route.
// The token is consumed inside the AWS application runtime, never returned.
const BASE_URL = String(process.env.ASRA_API_BASE_URL || "").replace(/\/$/, "");
const cases = {
  luna_simple: "영주역 좀 가줘",
  luna_context: "음 그 저기 있잖아 그 풍기에 있는 풍기역으로 가자",
  terra_constraint: "영주역 들렀다가 풍기역으로 가자",
};

export async function handler(event) {
  if (!BASE_URL.startsWith("https://")) return { error: "api_base_url_not_configured" };
  const transcript = cases[event?.test_case];
  if (!transcript) return { error: "unknown_test_case" };
  try {
    const { devToken } = await loadRuntimeSecret();
    const started = performance.now();
    const response = await fetch(`${BASE_URL}/v1/interpret`, {
      method: "POST",
      headers: { "content-type": "application/json", authorization: `Bearer ${devToken}` },
      body: JSON.stringify({ transcript }),
      redirect: "error",
      signal: AbortSignal.timeout(28_000),
    });
    const payload = await response.json();
    const keys = ["schema_version", "action_type", "destination_query", "locality_hint", "needs_terra", "reason_code", "model_used", "escalated", "attempts", "usage", "error", "code"];
    const result = Object.fromEntries(keys.filter((key) => Object.hasOwn(payload, key)).map((key) => [key, payload[key]]));
    // The fixed test corpus is non-personal; only its structured proposal is returned.
    return { test_case: event.test_case, http_status: response.status, latency_ms: Math.round(performance.now() - started), result };
  } catch {
    return { test_case: event.test_case, error: "smoke_runtime_failed" };
  }
}
