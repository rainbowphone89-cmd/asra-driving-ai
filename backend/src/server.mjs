import http from "node:http";
import { interpretVoiceTranscript, safeInterpreterError } from "./model-interpreter.mjs";
import { createLiveService } from './live-session.mjs';
import { FileLiveLedger } from './live-ledger.mjs';

const port = Number(process.env.PORT || 8787);
const host = process.env.HOST || "127.0.0.1";
const apiKey = process.env.OPENAI_API_KEY || "";
const devToken = process.env.ASRA_BACKEND_DEV_TOKEN || "";
const live = createLiveService({ apiKey, devToken, ledger: new FileLiveLedger(process.env.ASRA_C1_LEDGER_FILE) });

function sendJson(res, status, body) {
  const payload = JSON.stringify(body);
  res.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "Content-Length": Buffer.byteLength(payload),
    "Cache-Control": "no-store",
  });
  res.end(payload);
}

async function readJson(req) {
  const chunks = [];
  let bytes = 0;

  for await (const chunk of req) {
    bytes += chunk.length;
    if (bytes > 98_304) {
      throw new Error("Request body too large.");
    }
    chunks.push(chunk);
  }

  if (chunks.length === 0) return {};
  return JSON.parse(Buffer.concat(chunks).toString("utf8"));
}

function isAuthorized(req) {
  if (!devToken) return false;
  return req.headers.authorization === `Bearer ${devToken}`;
}

const server = http.createServer(async (req, res) => {
  const url = new URL(req.url || "/", `http://${req.headers.host || "localhost"}`);

  if (req.method === "GET" && url.pathname === "/health") {
    sendJson(res, 200, {
      ok: true,
      service: "asra-model-interpreter",
      openai_configured: Boolean(apiKey),
    });
    return;
  }

  const livePath = ['/v1/live/session', '/v1/live/session/finish'].includes(url.pathname);
  if (req.method !== "POST" || (url.pathname !== "/v1/interpret" && !livePath)) {
    sendJson(res, 404, { error: "not_found" });
    return;
  }

  if (!isAuthorized(req)) {
    sendJson(res, 401, { error: "unauthorized" });
    return;
  }

  if (livePath) {
    try {
      const result = await live.handle({ path: url.pathname, authorization: req.headers.authorization, body: await readJson(req) });
      sendJson(res, result.status, result.body);
    } catch { sendJson(res, 503, { error: 'live_service_unavailable' }); }
    return;
  }

  if (!apiKey) {
    sendJson(res, 503, { error: "openai_not_configured" });
    return;
  }

  try {
    const body = await readJson(req);
    const transcript = typeof body.transcript === "string" ? body.transcript : "";

    const result = await interpretVoiceTranscript({
      transcript,
      apiKey,
    });

    // Do not log transcript, location, address, or provider candidate data here.
    console.log(
      JSON.stringify({
        event: "model_interpretation",
        model: result.model_used,
        escalated: result.escalated,
        action_type: result.action_type,
        input_tokens: result.usage.input_tokens,
        output_tokens: result.usage.output_tokens,
        total_tokens: result.usage.total_tokens,
      }),
    );

    sendJson(res, 200, result);
  } catch (error) {
    const safe = safeInterpreterError(error);
    console.error(
      JSON.stringify({
        event: "model_interpretation_error",
        code: safe.code,
      }),
    );
    sendJson(res, 400, {
      error: "interpretation_failed",
      code: safe.code,
      message: safe.message,
    });
  }
});

server.listen(port, host, () => {
  console.log(
    JSON.stringify({
      event: "server_started",
      host,
      port,
      service: "asra-model-interpreter",
    }),
  );
});
