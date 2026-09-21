const OPENAI_RESPONSES_URL = "https://api.openai.com/v1/responses";
const DEFAULT_LUNA_MODEL = "gpt-5.6-luna";
const DEFAULT_TERRA_MODEL = "gpt-5.6-terra";

export const MODEL_ACTION_SCHEMA_VERSION = "1.3";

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
    "scenario",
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
      enum: ["NAVIGATE_TO", "RESOLVE_SCENARIO", "UNSUPPORTED"],
    },
    destination_query: {
      anyOf: [{ type: "string" }, { type: "null" }],
    },
    locality_hint: {
      anyOf: [{ type: "string" }, { type: "null" }],
    },
    scenario: {
      anyOf: [
        { type: "null" },
        {
          type: "object",
          additionalProperties: false,
          required: [
            "goal",
            "need",
            "place_query",
            "features",
            "access_policy",
            "open_now_required",
            "near_current_location",
            "evidence_required",
            "ranking",
          ],
          properties: {
            goal: {
              type: "string",
              enum: ["FIND_PLACE_AND_NAVIGATE", "SATISFY_NEED"],
            },
            need: {
              type: "string",
              minLength: 1,
              maxLength: 80,
            },
            place_query: {
              anyOf: [
                { type: "string", minLength: 1, maxLength: 80 },
                { type: "null" },
              ],
            },
            features: {
              type: "array",
              maxItems: 8,
              items: {
                type: "string",
                minLength: 1,
                maxLength: 40,
              },
            },
            access_policy: {
              type: "string",
              enum: ["ANY", "CUSTOMER_ACCESS", "PUBLIC_PERMISSION_FREE"],
            },
            open_now_required: { type: "boolean" },
            near_current_location: { type: "boolean" },
            evidence_required: {
              type: "array",
              maxItems: 8,
              items: {
                type: "string",
                enum: [
                  "REAL_PLACE",
                  "ACCESS_POLICY",
                  "OPEN_NOW",
                  "FEATURE_MATCH",
                  "DRIVING_ETA",
                  "QUALITY",
                ],
              },
            },
            ranking: {
              type: "array",
              maxItems: 4,
              items: {
                type: "string",
                enum: ["DRIVING_ETA", "QUALITY", "DISTANCE"],
              },
            },
          },
        },
      ],
    },
    needs_terra: {
      type: "boolean",
    },
    reason_code: {
      type: "string",
      enum: [
        "SIMPLE_NAVIGATION",
        "SCENARIO_REQUEST",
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
    "For a situational need, return RESOLVE_SCENARIO with destination_query=null and locality_hint=null. The scenario is a generic goal/constraint/evidence plan, not an executed destination.",
    "Never invent a specific venue inside scenario.place_query. place_query may contain only a category, cuisine, facility type, or other search phrase implied by the user.",
    "Example: '화장실 급해' => goal=SATISFY_NEED, need=restroom, place_query=공중화장실, features=[toilet], access_policy=PUBLIC_PERMISSION_FREE, open_now_required=true, near_current_location=true, evidence_required=[REAL_PLACE,ACCESS_POLICY,OPEN_NOW,FEATURE_MATCH,DRIVING_ETA], ranking=[DRIVING_ETA].",
    "Example: '손 씻고 싶어' => goal=SATISFY_NEED, need=hand_washing, place_query=null, features=[sink,running_water], access_policy=PUBLIC_PERMISSION_FREE, open_now_required=true, near_current_location=true, evidence_required=[REAL_PLACE,ACCESS_POLICY,OPEN_NOW,FEATURE_MATCH,DRIVING_ETA], ranking=[DRIVING_ETA].",
    "Example: '근처에 감자탕 잘하는 곳 없냐' => goal=FIND_PLACE_AND_NAVIGATE, need=food, place_query=감자탕, features=[restaurant,gamjatang], access_policy=CUSTOMER_ACCESS, open_now_required=true, near_current_location=true, evidence_required=[REAL_PLACE,OPEN_NOW,FEATURE_MATCH,DRIVING_ETA,QUALITY], ranking=[QUALITY,DRIVING_ETA].",
    "For unclear references such as '거기로 가자' without usable context, return UNSUPPORTED and AMBIGUOUS_REFERENCE.",
    "Do not place Kakao/provider data, coordinates, confirmation state, or execution state in the output.",
  ];

  if (role === "luna") {
    common.push(
      "Use NAVIGATE_TO only for a simple single-destination navigation request.",
      "Use RESOLVE_SCENARIO for simple situational needs or place discovery requests that can be represented by the generic scenario object. Do not escalate just because the wording sounds urgent.",
      "If the request contains multiple navigation mutations, waypoints, route-option reasoning, or planning that does not fit one generic scenario, set action_type=UNSUPPORTED, needs_terra=true, reason_code=COMPLEX_NAVIGATION.",
    );
  } else {
    common.push(
      "You are the escalation interpreter for more complex Korean phrasing.",
      "If one clear final destination can still be safely extracted, return NAVIGATE_TO.",
      "If a complex need/place request can be represented safely by the generic scenario object, return RESOLVE_SCENARIO.",
      "If the request cannot be represented as NAVIGATE_TO or one generic scenario, return UNSUPPORTED.",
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
  if (!["NAVIGATE_TO", "RESOLVE_SCENARIO", "UNSUPPORTED"].includes(actionType)) {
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

  const scenario = value.scenario;

  if (actionType === "NAVIGATE_TO") {
    if (!destinationQuery || scenario !== null) {
      throw new InterpreterError(
        "invalid_action_schema",
        "NAVIGATE_TO requires a destination and no scenario plan.",
      );
    }
  }

  if (actionType === "RESOLVE_SCENARIO") {
    if (
      destinationQuery !== null ||
      localityHint !== null ||
      !scenario ||
      typeof scenario !== "object" ||
      Array.isArray(scenario) ||
      value.reason_code !== "SCENARIO_REQUEST"
    ) {
      throw new InterpreterError(
        "invalid_action_schema",
        "RESOLVE_SCENARIO requires a generic scenario plan and no resolved destination.",
      );
    }

    const scenarioKeys = [
      "goal",
      "need",
      "place_query",
      "features",
      "access_policy",
      "open_now_required",
      "near_current_location",
      "evidence_required",
      "ranking",
    ];

    if (
      Object.keys(scenario).length !== scenarioKeys.length ||
      !scenarioKeys.every((key) => Object.hasOwn(scenario, key))
    ) {
      throw new InterpreterError(
        "invalid_action_schema",
        "Scenario plan fields do not match the contract.",
      );
    }

    if (
      !Array.isArray(scenario.features) ||
      !Array.isArray(scenario.evidence_required) ||
      !Array.isArray(scenario.ranking) ||
      new Set(scenario.features).size !== scenario.features.length ||
      new Set(scenario.evidence_required).size !== scenario.evidence_required.length ||
      new Set(scenario.ranking).size !== scenario.ranking.length
    ) {
      throw new InterpreterError(
        "invalid_action_schema",
        "Scenario plan arrays must contain unique values.",
      );
    }
  }

  if (actionType === "UNSUPPORTED" && scenario !== null) {
    throw new InterpreterError(
      "invalid_action_schema",
      "UNSUPPORTED must not contain an executable scenario plan.",
    );
  }

  return {
    schema_version: MODEL_ACTION_SCHEMA_VERSION,
    action_type: actionType,
    destination_query: destinationQuery || null,
    locality_hint: localityHint || null,
    scenario: scenario || null,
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
