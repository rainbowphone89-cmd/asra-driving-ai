import test from "node:test";
import assert from "node:assert/strict";
import { interpretVoiceTranscript, safeInterpreterError } from "../src/model-interpreter.mjs";

function fakeResponse(value, usage = { input_tokens: 20, output_tokens: 10, total_tokens: 30 }) {
  return {
    ok: true,
    async json() {
      return {
        status: "completed",
        output: [
          {
            type: "message",
            content: [
              {
                type: "output_text",
                text: JSON.stringify(value),
              },
            ],
          },
        ],
        usage,
      };
    },
  };
}

test("simple Luna NAVIGATE_TO stays on Luna", async () => {
  let calls = 0;
  const result = await interpretVoiceTranscript({
    transcript: "영주역 좀 가줘",
    apiKey: "test",
    fetchImpl: async () => {
      calls += 1;
      return fakeResponse({
        schema_version: "1.2",
        action_type: "NAVIGATE_TO",
        destination_query: "영주역",
        locality_hint: null,
        needs_terra: false,
        reason_code: "SIMPLE_NAVIGATION",
      });
    },
  });

  assert.equal(calls, 1);
  assert.equal(result.action_type, "NAVIGATE_TO");
  assert.equal(result.destination_query, "영주역");
  assert.equal(result.model_used, "gpt-5.6-luna");
  assert.equal(result.escalated, false);
});

test("simple Luna FIND_TOILET stays destination-free", async () => {
  let calls = 0;
  const result = await interpretVoiceTranscript({
    transcript: "화장실 급해",
    apiKey: "test",
    fetchImpl: async () => {
      calls += 1;
      return fakeResponse({
        schema_version: "1.2",
        action_type: "FIND_TOILET",
        destination_query: null,
        locality_hint: null,
        needs_terra: false,
        reason_code: "TOILET_REQUEST",
      });
    },
  });

  assert.equal(calls, 1);
  assert.equal(result.action_type, "FIND_TOILET");
  assert.equal(result.destination_query, null);
  assert.equal(result.locality_hint, null);
  assert.equal(result.model_used, "gpt-5.6-luna");
  assert.equal(result.escalated, false);
});

test("FIND_TOILET with fabricated destination fails closed", async () => {
  await assert.rejects(
    interpretVoiceTranscript({
      transcript: "화장실 가고 싶어",
      apiKey: "test",
      fetchImpl: async () => fakeResponse({
        schema_version: "1.2",
        action_type: "FIND_TOILET",
        destination_query: "영주공중화장실",
        locality_hint: null,
        needs_terra: false,
        reason_code: "TOILET_REQUEST",
      }),
    }),
    /FIND_TOILET/,
  );
});

test("Luna escalation routes to Terra", async () => {
  const responses = [
    {
      schema_version: "1.2",
      action_type: "UNSUPPORTED",
      destination_query: null,
      locality_hint: null,
      needs_terra: true,
      reason_code: "COMPLEX_NAVIGATION",
    },
    {
      schema_version: "1.2",
      action_type: "NAVIGATE_TO",
      destination_query: "풍기역",
      locality_hint: "풍기",
      needs_terra: false,
      reason_code: "SIMPLE_NAVIGATION",
    },
  ];

  let calls = 0;
  const result = await interpretVoiceTranscript({
    transcript: "음 그 풍기에 있는 풍기역으로 좀 가자",
    apiKey: "test",
    fetchImpl: async () => {
      const value = responses[calls];
      calls += 1;
      return fakeResponse(value);
    },
  });

  assert.equal(calls, 2);
  assert.equal(result.action_type, "NAVIGATE_TO");
  assert.equal(result.destination_query, "풍기역");
  assert.equal(result.locality_hint, "풍기");
  assert.equal(result.model_used, "gpt-5.6-terra");
  assert.equal(result.escalated, true);
  assert.equal(result.attempts, 2);
});

test("model refusal fails closed", async () => {
  await assert.rejects(
    interpretVoiceTranscript({
      transcript: "영주역으로 가자",
      apiKey: "test",
      fetchImpl: async () => ({
        ok: true,
        async json() {
          return {
            status: "completed",
            output: [
              {
                type: "message",
                content: [{ type: "refusal", refusal: "cannot comply" }],
              },
            ],
            usage: { input_tokens: 1, output_tokens: 1, total_tokens: 2 },
          };
        },
      }),
    }),
    /refused/,
  );
});

test("provider errors never expose provider messages or credential fragments", async () => {
  try {
    await interpretVoiceTranscript({
      transcript: "영주역으로 가자",
      apiKey: "test",
      fetchImpl: async () => ({
        ok: false, status: 401,
        json: async () => ({ error: { code: "invalid_api_key", message: "secret-fragment and private transcript" } }),
      }),
    });
    assert.fail("Expected provider error");
  } catch (error) {
    assert.deepEqual(safeInterpreterError(error), {
      code: "openai_invalid_api_key",
      message: "OpenAI Responses API request failed (invalid_api_key).",
    });
  }
  assert.equal(safeInterpreterError(new Error("private transcript")).code, "interpretation_failed");
});

test("unexpected model fields and incorrect schema version fail closed", async () => {
  const valid = { schema_version: "1.2", action_type: "NAVIGATE_TO", destination_query: "영주역", locality_hint: null, needs_terra: false, reason_code: "SIMPLE_NAVIGATION" };
  for (const value of [{ ...valid, execute: true }, { ...valid, schema_version: "9.9" }]) {
    await assert.rejects(interpretVoiceTranscript({ transcript: "영주역 좀 가줘", apiKey: "test", fetchImpl: async () => fakeResponse(value) }), /action schema/);
  }
});

test("actual provider model and content-free usage telemetry are preserved", async () => {
  const metadata = [];
  const result = await interpretVoiceTranscript({
    transcript: "영주역 좀 가줘", apiKey: "test", onModelCall: (value) => metadata.push(value),
    fetchImpl: async (_url, init) => {
      const request = JSON.parse(init.body);
      assert.equal(request.store, false);
      assert.deepEqual(request.input[1], { role: "user", content: [{ type: "input_text", text: "영주역 좀 가줘" }] });
      const response = fakeResponse({ schema_version: "1.2", action_type: "NAVIGATE_TO", destination_query: "영주역", locality_hint: null, needs_terra: false, reason_code: "SIMPLE_NAVIGATION" });
      return { ok: true, json: async () => ({ ...await response.json(), model: "gpt-5.6-luna-2026-09-01" }) };
    },
  });
  assert.equal(result.model_used, "gpt-5.6-luna-2026-09-01");
  assert.equal(metadata[0].total_tokens, 30);
  assert.equal(metadata[0].retry_count, 0);
  assert.equal(JSON.stringify(metadata).includes("영주역"), false);
});
