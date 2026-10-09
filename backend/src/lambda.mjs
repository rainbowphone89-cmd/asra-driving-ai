import { timingSafeEqual } from "node:crypto";
import { interpretVoiceTranscript, safeInterpreterError } from "./model-interpreter.mjs";
import { loadRuntimeSecret } from "./runtime-secret.mjs";
import { createHash } from 'node:crypto';
import { createLiveService, liveVerificationConfig } from './live-session.mjs';
import { DynamoLiveLedger } from './live-ledger.mjs';

let dynamo;
async function liveService(secret) {
  if (!process.env.ASRA_C1_BUDGET_TABLE || !process.env.ASRA_C1_SMOKE_ID) throw new Error('live_not_configured');
  const verification = liveVerificationConfig(process.env);
  const sdk = await import('@aws-sdk/client-dynamodb');
  dynamo ||= new sdk.DynamoDBClient({ region: process.env.AWS_REGION, maxAttempts: 3 });
  const key = createHash('sha256').update(secret.devToken).digest('hex') + ':' + verification.smokeId;
  return createLiveService({ apiKey: secret.apiKey, devToken: secret.devToken,
    repairVerification: verification.repairVerification,
    productMvp: verification.productMvp === true,
    productRepair: verification.productRepair === true,
    ledger: new DynamoLiveLedger(dynamo, sdk, process.env.ASRA_C1_BUDGET_TABLE, key) });
}

function jsonResponse(statusCode, body) {
  return {
    statusCode,
    headers: {
      "content-type": "application/json; charset=utf-8",
      "cache-control": "no-store",
    },
    body: JSON.stringify(body),
  };
}

function sameToken(expected, supplied) {
  const a = Buffer.from(String(expected || ""), "utf8");
  const b = Buffer.from(String(supplied || ""), "utf8");
  return a.length > 0 && a.length === b.length && timingSafeEqual(a, b);
}

function requestPath(event) {
  const path = event?.rawPath || event?.requestContext?.http?.path || "/";
  const stage = String(event?.requestContext?.stage || "");
  const stagePrefix = stage && stage !== "$default" ? `/${stage}` : "";

  if (
    stagePrefix &&
    (path === stagePrefix || path.startsWith(`${stagePrefix}/`))
  ) {
    return path.slice(stagePrefix.length) || "/";
  }

  return path;
}

function requestMethod(event) {
  return String(event?.requestContext?.http?.method || "").toUpperCase();
}

function bearerToken(event) {
  const headers = event?.headers || {};
  const authorization = headers.authorization || headers.Authorization || "";
  return authorization.startsWith("Bearer ") ? authorization.slice("Bearer ".length).trim() : "";
}

export async function handler(event) {
  const path = requestPath(event);
  const method = requestMethod(event);

  if (method === "GET" && path === "/health") {
    return jsonResponse(200, {
      ok: true,
      service: "asra-model-interpreter",
      runtime: "aws-lambda",
      secret_configured: Boolean(process.env.ASRA_SECRET_ARN),
    });
  }

  const livePath = ['/v1/live/session', '/v1/live/session/finish', '/v1/brain/delegate', '/v1/brain/information'].includes(path);
  if (method !== "POST" || (path !== "/v1/interpret" && !livePath)) {
    return jsonResponse(404, { error: "not_found" });
  }

  try {
    const secret = await loadRuntimeSecret();
    if (!sameToken(secret.devToken, bearerToken(event))) {
      return jsonResponse(401, { error: "unauthorized" });
    }
    if (livePath) {
      try {
        const raw = event?.isBase64Encoded ? Buffer.from(event.body || '', 'base64').toString('utf8') : (event?.body || '{}');
        if (Buffer.byteLength(raw) > (path.startsWith('/v1/brain/') ? 200000 : 98304)) return jsonResponse(400, { error: 'invalid_live_request' });
        let body;
        try { body = JSON.parse(raw); } catch { return jsonResponse(400, { error: 'invalid_live_request' }); }
        const live = await liveService(secret);
        const result = await live.handle({ path, authorization: `Bearer ${bearerToken(event)}`, body });
        return jsonResponse(result.status, result.body);
      } catch { return jsonResponse(503, { error: 'live_service_unavailable' }); }
    }
    const body = JSON.parse(event?.body || "{}");
    const transcript = typeof body.transcript === "string" ? body.transcript.trim() : "";
    const started = performance.now();
    const result = await interpretVoiceTranscript({
      transcript,
      apiKey: secret.apiKey,
      onModelCall: (metadata) => console.log(JSON.stringify({ event: "model_call", ...metadata })),
    });
    console.log(JSON.stringify({
      event: "model_interpretation",
      model: result.model_used,
      escalated: result.escalated,
      action_type: result.action_type,
      input_tokens: result.usage.input_tokens,
      output_tokens: result.usage.output_tokens,
      total_tokens: result.usage.total_tokens,
      attempts: result.attempts,
      latency_ms: Math.round(performance.now() - started),
    }));
    return jsonResponse(200, result);
  } catch (error) {
    const safe = safeInterpreterError(error);
    console.error(JSON.stringify({
      event: "model_interpretation_error",
      code: safe.code,
    }));
    return jsonResponse(400, {
      error: "interpretation_failed",
      code: safe.code,
      message: safe.message,
    });
  }
}

