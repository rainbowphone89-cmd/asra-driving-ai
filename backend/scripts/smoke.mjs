import { interpretVoiceTranscript } from "../src/model-interpreter.mjs";

const transcript = process.argv.slice(2).join(" ").trim();
if (!transcript) {
  console.error("Usage: node backend/scripts/smoke.mjs <Korean transcript>");
  process.exit(2);
}

const apiKey = process.env.OPENAI_API_KEY || "";
if (!apiKey) {
  console.error("OPENAI_API_KEY is required.");
  process.exit(2);
}

const result = await interpretVoiceTranscript({
  transcript,
  apiKey,
});

console.log(
  JSON.stringify(
    {
      schema_version: result.schema_version,
      action_type: result.action_type,
      destination_query: result.destination_query,
      locality_hint: result.locality_hint,
      model_used: result.model_used,
      escalated: result.escalated,
      reason_code: result.reason_code,
      attempts: result.attempts,
      usage: result.usage,
    },
    null,
    2,
  ),
);
