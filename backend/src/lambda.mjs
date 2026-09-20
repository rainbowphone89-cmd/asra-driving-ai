import { timingSafeEqual } from "node:crypto";
import { GetSecretValueCommand, SecretsManagerClient } from "@aws-sdk/client-secrets-manager";
import { interpretVoiceTranscript } from "./model-interpreter.mjs";

const secrets = new SecretsManagerClient({});
let cachedSecret = null;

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

async function loadSecret() {
  if (cachedSecret) return cachedSecret;
  const secretArn = process.env.ASRA_SECRET_ARN || "";
  if (!secretArn) throw new Error("ASRA_SECRET_ARN is not configured.");
  const response = await secrets.send(new GetSecretValueCommand({ SecretId: secretArn }));
  if (!response.SecretString) throw new Error("ASRA model-interpreter secret has no SecretString.");
  const parsed = JSON.parse(response.SecretString);
  const apiKey = String(parsed.OPENAI_API_KEY || "").trim();
  const devToken = String(parsed.ASRA_BACKEND_DEV_TOKEN || "").trim();
  if (!apiKey || !devToken) throw new Error("Secret must contain OPENAI_API_KEY and ASRA_BACKEND_DEV_TOKEN.");
  cachedSecret = { apiKey, devToken };
  return cachedSecret;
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

  if (method !== "POST" || path !== "/v1/interpret") {
    return jsonResponse(404, { error: "not_found" });
  }

  try {
    const secret = await loadSecret();
    if (!sameToken(secret.devToken, bearerToken(event))) {
      return jsonResponse(401, { error: "unauthorized" });
    }
    const body = JSON.parse(event?.body || "{}");
    const transcript = typeof body.transcript === "string" ? body.transcript.trim() : "";
    const result = await interpretVoiceTranscript({ transcript, apiKey: secret.apiKey });
    console.log(JSON.stringify({
      event: "model_interpretation",
      model: result.model_used,
      escalated: result.escalated,
      action_type: result.action_type,
      input_tokens: result.usage.input_tokens,
      output_tokens: result.usage.output_tokens,
      total_tokens: result.usage.total_tokens,
    }));
    return jsonResponse(200, result);
  } catch (error) {
    console.error(JSON.stringify({
      event: "model_interpretation_error",
      message: error instanceof Error ? error.message : String(error),
    }));
    return jsonResponse(400, {
      error: "interpretation_failed",
      message: error instanceof Error ? error.message : String(error),
    });
  }
}
