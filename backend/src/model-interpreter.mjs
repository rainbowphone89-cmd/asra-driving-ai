const OPENAI_RESPONSES_URL = "https://api.openai.com/v1/responses";
const DEFAULT_LUNA_MODEL = "gpt-5.6-luna";
const DEFAULT_TERRA_MODEL = "gpt-5.6-terra";

export const MODEL_ACTION_SCHEMA_VERSION = "1.2";

class InterpreterError extends Error {
  constructor(code, message) {
    super(message);
    this.code = code;
  }
}

export function safeInterpreterError(error) {
  return error instanceof InterpreterError
    ? { code: error.code, message: error.message }
    : { code: "interpretation_failed", message: "Model interpretation failed. Please retry." };
}

const structuredOutputSchema = {
  type: "object",
  additionalProperties: false,
  required: [
    "schema_version",
    "action_type",
    "destination_query",
    "locality_hint",
    "needs_terra",
    "reason_code",
  ],
  properties: {
    schema_version: {
      type: "string",
      enum: [MODEL_ACTION_SCHEMA_VERSION],
    },
    action_type: {
      type: "string",
      enum: ["NAVIGATE_TO", "FIND_TOILET", "UNSUPPORTED"],
    },
    destination_query: {
      anyOf: [{ type: "string" }, { type: "null" }],
    },
    locality_hint: {
      anyOf: [{ type: "string" }, { type: "null" }],
    },
    needs_terra: {
      type: "boolean",
    },
    reason_code: {
      type: "string",
      enum: [
        "SIMPLE_NAVIGATION",
        "TOILET_REQUEST",
        "COMPLEX_NAVIGATION",
        "AMBIGUOUS_REFERENCE",
        "UNSUPPORTED_INTENT",
      ],
    },
  },
};

function systemInstructions(role) {
  const common = [
    "You are the natural-language interpreter for ASRA, a Korean voice-first driving assistant.",
    "You ONLY propose a structured action. You never execute navigation, choose coordinates, authorize confirmation, or claim a provider candidate exists.",
    "Never fabricate a destination. Extract only a destination the user actually said or clearly referred to in the same utterance.",
    "Remove ordinary Korean discourse fillers and softeners when they are not part of the place name, e.g. 음, 어, 그, 저기, 있잖아, 좀.",
    "For a phrase like '풍기에 있는 풍기역', destination_query is '풍기역' and locality_hint is '풍기'.",
    "For '영주역 좀 가줘', destination_query is '영주역'.",
    "For a current-driving-context request to find a toilet/restroom, such as '화장실 가고 싶어', '화장실 급해', or '근처 화장실 찾아줘', return FIND_TOILET with destination_query=null, locality_hint=null, needs_terra=false, reason_code=TOILET_REQUEST. Never invent or name a toilet; the device will resolve real provider candidates and driving ETA.",
    "For unclear references such as '거기로 가자' without usable context, return UNSUPPORTED and AMBIGUOUS_REFERENCE.",
    "Do not place Kakao/provider data, coordinates, confirmation state, or execution state in the output.",
  ];

  if (role === "luna") {
    common.push(
      "Use NAVIGATE_TO only for a simple single-destination navigation request.",
      "Use FIND_TOILET for a simple current-location toilet/restroom need. Do not escalate that simple scenario just because the user sounds urgent.",
      "If the request has multiple conditions, waypoints, route-option reasoning, or other nontrivial planning, set action_type=UNSUPPORTED, needs_terra=true, reason_code=COMPLEX_NAVIGATION.",
    );
  } else {
    common.push(
      "You are the escalation interpreter for more complex Korean phrasing.",
      "If one clear final destination can still be safely extracted, return NAVIGATE_TO.",
      "If the request cannot be represented as the current single-destination NAVIGATE_TO contract, return UNSUPPORTED.",
      "Never silently discard a requested waypoint, route option, or other constraint just to extract the final destination. Such requests are UNSUPPORTED in this contract.",
      "Set needs_terra=false because this is already the Terra escalation.",
    );
  }

  return common.join("\n");
}

function normalizeInterpretation(value, modelUsed, escalated) {
  const required = structuredOutputSchema.required;
  if (!value || typeof value !== "object" || Array.isArray(value) ||
      Object.keys(value).length !== required.length ||
      !required.every((key) => Object.hasOwn(value, key)) ||
      value.schema_version !== MODEL_ACTION_SCHEMA_VERSION ||
      typeof value.needs_terra !== "boolean" ||
      !structuredOutputSchema.properties.reason_code.enum.includes(value.reason_code) ||
      !["string", "object"].includes(typeof value.destination_query) ||
      (typeof value.destination_query === "object" && value.destination_query !== null) ||
      !["string", "object"].includes(typeof value.locality_hint) ||
      (typeof value.locality_hint === "object" && value.locality_hint !== null)) {
    throw new InterpreterError("invalid_action_schema", "Model output failed the action schema.");
  }

  const actionType = value.action_type;
  if (!["NAVIGATE_TO", "FIND_TOILET", "UNSUPPORTED"].includes(actionType)) {
    throw new Error("Model interpreter returned an unsupported action_type.");
  }

  const destinationQuery =
    typeof value.destination_query === "string"
      ? value.destination_query.trim()
      : null;

  const localityHint =
    typeof value.locality_hint === "string"
      ? value.locality_hint.trim()
      : null;

  if (actionType === "NAVIGATE_TO" && !destinationQuery) {
    throw new Error("NAVIGATE_TO requires a non-empty destination_query.");
  }

  if (
    actionType === "FIND_TOILET" &&
    (destinationQuery !== null ||
      localityHint !== null ||
      value.needs_terra !== false ||
      value.reason_code !== "TOILET_REQUEST")
  ) {
    throw new InterpreterError(
      "invalid_action_schema",
      "FIND_TOILET must not contain a fabricated destination or location hint.",
    );
  }

  return {
    schema_version: MODEL_ACTION_SCHEMA_VERSION,
    action_type: actionType,
    destination_query: destinationQuery || null,
    locality_hint: localityHint || null,
    needs_terra: Boolean(value.needs_terra),
    reason_code: String(value.reason_code || "UNSUPPORTED_INTENT"),
    model_used: modelUsed,
    escalated,
  };
}

function usageFromResponse(response) {
  const usage = response?.usage ?? {};
  return {
    input_tokens: Number(usage.input_tokens || 0),
    output_tokens: Number(usage.output_tokens || 0),
    total_tokens: Number(usage.total_tokens || 0),
  };
}

function addUsage(a, b) {
  return {
    input_tokens: a.input_tokens + b.input_tokens,
    output_tokens: a.output_tokens + b.output_tokens,
    total_tokens: a.total_tokens + b.total_tokens,
  };
}

function outputTextFromResponse(payload) {
  if (typeof payload?.output_text === "string" && payload.output_text.trim()) {
    return payload.output_text;
  }

  for (const item of Array.isArray(payload?.output) ? payload.output : []) {
    if (item?.type !== "message") continue;

    for (const content of Array.isArray(item.content) ? item.content : []) {
      if (content?.type === "refusal") {
        throw new Error("OpenAI model refused the interpretation request.");
      }
      if (content?.type === "output_text" && typeof content.text === "string") {
        const text = content.text.trim();
        if (text) return text;
      }
    }
  }

  throw new Error("OpenAI response did not contain structured output text.");
}

async function callInterpreterModel({
  model,
  role,
  transcript,
  apiKey,
  fetchImpl,
  onModelCall,
}) {
  const started = performance.now();
  const response = await fetchImpl(OPENAI_RESPONSES_URL, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${apiKey}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      model,
      store: false,
      reasoning: {
        effort: role === "luna" ? "low" : "medium",
      },
      max_output_tokens: 300,
      input: [
        {
          role: "system",
          content: [
            {
              type: "input_text",
              text: systemInstructions(role),
            },
          ],
        },
        {
          role: "user",
          content: [
            {
              type: "input_text",
              text: transcript,
            },
          ],
        },
      ],
      text: {
        format: {
          type: "json_schema",
          name: "asra_model_action",
          strict: true,
          schema: structuredOutputSchema,
        },
      },
    }),
  });

  const payload = await response.json().catch(() => null);

  if (!response.ok) {
    const allowedCodes = ["invalid_api_key", "insufficient_quota", "rate_limit_exceeded", "model_not_found", "invalid_json_schema", "unsupported_parameter", "invalid_value"];
    const code = allowedCodes.includes(payload?.error?.code) ? payload.error.code : `http_${response.status}`;
    // Provider error messages may contain request text or credential fragments.
    throw new InterpreterError(`openai_${code}`, `OpenAI Responses API request failed (${code}).`);
  }

  if (payload?.status !== "completed") {
    const reason = payload?.incomplete_details?.reason === "max_output_tokens" ? "max_output_tokens" : "incomplete";
    throw new InterpreterError(`openai_${reason}`, `OpenAI response did not complete (${reason}).`);
  }

  const outputText = outputTextFromResponse(payload);

  let parsed;
  try {
    parsed = JSON.parse(outputText);
  } catch {
    throw new Error("OpenAI structured output was not valid JSON.");
  }

  const actualModel = typeof payload.model === "string" && /^[A-Za-z0-9._:-]{1,100}$/.test(payload.model) ? payload.model : model;
  const usage = usageFromResponse(payload);
  onModelCall({ model: actualModel, requested_model: model, role, ...usage, latency_ms: Math.round(performance.now() - started), retry_count: 0 });
  return {
    value: parsed,
    usage,
    model_used: actualModel,
  };
}

export async function interpretVoiceTranscript({
  transcript,
  apiKey,
  fetchImpl = globalThis.fetch,
  lunaModel = process.env.ASRA_LUNA_MODEL || DEFAULT_LUNA_MODEL,
  terraModel = process.env.ASRA_TERRA_MODEL || DEFAULT_TERRA_MODEL,
  onModelCall = () => {},
}) {
  if (typeof fetchImpl !== "function") {
    throw new Error("fetch implementation is unavailable.");
  }

  if (!apiKey || typeof apiKey !== "string") {
    throw new Error("OPENAI_API_KEY is required.");
  }

  const normalizedTranscript = String(transcript || "").trim();
  if (normalizedTranscript.length < 1 || normalizedTranscript.length > 500) {
    throw new Error("Transcript length must be between 1 and 500 characters.");
  }

  const luna = await callInterpreterModel({
    model: lunaModel,
    role: "luna",
    transcript: normalizedTranscript,
    apiKey,
    fetchImpl,
    onModelCall,
  });

  const lunaValue = normalizeInterpretation(luna.value, luna.model_used, false);

  if (!lunaValue.needs_terra) {
    return {
      ...lunaValue,
      usage: luna.usage,
      attempts: 1,
    };
  }

  const terra = await callInterpreterModel({
    model: terraModel,
    role: "terra",
    transcript: normalizedTranscript,
    apiKey,
    fetchImpl,
    onModelCall,
  });

  return {
    ...normalizeInterpretation(terra.value, terra.model_used, true),
    usage: addUsage(luna.usage, terra.usage),
    attempts: 2,
  };
}
