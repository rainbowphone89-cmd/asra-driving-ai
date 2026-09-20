import { GetSecretValueCommand, SecretsManagerClient } from "@aws-sdk/client-secrets-manager";

const secrets = new SecretsManagerClient({});
let cachedSecret;
let expiresAt = 0;

// Application runtime only: never return these values through an API or a log.
export async function loadRuntimeSecret() {
  if (cachedSecret && Date.now() < expiresAt) return cachedSecret;
  const secretArn = process.env.ASRA_SECRET_ARN;
  if (!secretArn) throw new Error("Secret configuration is unavailable.");
  const response = await secrets.send(new GetSecretValueCommand({ SecretId: secretArn }));
  const parsed = JSON.parse(response.SecretString || "{}");
  const apiKey = typeof parsed.OPENAI_API_KEY === "string" ? parsed.OPENAI_API_KEY.trim() : "";
  const devToken = typeof parsed.ASRA_BACKEND_DEV_TOKEN === "string" ? parsed.ASRA_BACKEND_DEV_TOKEN.trim() : "";
  if (!apiKey || !devToken) throw new Error("Secret configuration is incomplete.");
  cachedSecret = { apiKey, devToken };
  expiresAt = Date.now() + 300_000;
  return cachedSecret;
}
