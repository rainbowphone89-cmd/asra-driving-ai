package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ModelInterpretation(
    val schemaVersion: String,
    val actionType: String,
    val destinationQuery: String?,
    val localityHint: String?,
    val scenarioPlan: ScenarioPlan?,
    val modelUsed: String,
    val escalated: Boolean,
    val reasonCode: String,
    val attempts: Int,
    val inputTokens: Int,
    val outputTokens: Int,
    val totalTokens: Int,
)

class ModelInterpreterClient {
    fun isConfigured(): Boolean =
        BuildConfig.MODEL_INTERPRETER_URL.isNotBlank() &&
            BuildConfig.MODEL_INTERPRETER_DEV_TOKEN.isNotBlank()

    fun interpret(transcript: String): Result<ModelInterpretation> =
        runCatching {
            val baseUrl = BuildConfig.MODEL_INTERPRETER_URL.trim().trimEnd('/')
            val devToken = BuildConfig.MODEL_INTERPRETER_DEV_TOKEN.trim()

            require(baseUrl.startsWith("https://")) {
                "Model Interpreter URL must use HTTPS."
            }

            require(transcript.isNotBlank()) {
                "Transcript is empty."
            }

            val connection = (URL("$baseUrl/v1/interpret").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 5_000
                readTimeout = 12_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $devToken")
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
            }

            try {
                val requestBody = JSONObject()
                    .put("transcript", transcript.trim())
                    .toString()
                    .toByteArray(Charsets.UTF_8)

                connection.outputStream.use { it.write(requestBody) }

                val status = connection.responseCode
                val stream =
                    if (status in 200..299) connection.inputStream
                    else connection.errorStream

                val body = stream
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                    .orEmpty()

                if (status !in 200..299) {
                    val message = runCatching {
                        JSONObject(body).optString("message").ifBlank {
                            JSONObject(body).optString("error")
                        }
                    }.getOrNull().orEmpty()

                    error(
                        "Model Interpreter HTTP $status" +
                            if (message.isNotBlank()) ": $message" else "",
                    )
                }

                val json = JSONObject(body)
                val usage = json.optJSONObject("usage")

                ModelInterpretation(
                    schemaVersion = json.getString("schema_version"),
                    actionType = json.getString("action_type"),
                    destinationQuery = nullableTrimmedString(json, "destination_query"),
                    localityHint = nullableTrimmedString(json, "locality_hint"),
                    scenarioPlan = parseScenarioPlan(json.optJSONObject("scenario")),
                    modelUsed = json.getString("model_used"),
                    escalated = json.optBoolean("escalated", false),
                    reasonCode = json.optString("reason_code", "UNSUPPORTED_INTENT"),
                    attempts = json.optInt("attempts", 1),
                    inputTokens = usage?.optInt("input_tokens", 0) ?: 0,
                    outputTokens = usage?.optInt("output_tokens", 0) ?: 0,
                    totalTokens = usage?.optInt("total_tokens", 0) ?: 0,
                )
            } finally {
                connection.disconnect()
            }
        }

    private fun nullableTrimmedString(
        json: JSONObject,
        key: String,
    ): String? {
        if (!json.has(key) || json.isNull(key)) return null
        return json.optString(key).trim().takeIf { it.isNotEmpty() }
    }

    private fun parseScenarioPlan(json: JSONObject?): ScenarioPlan? {
        if (json == null) return null

        val features = json.optJSONArray("features").toStringList()
        val evidence = json.optJSONArray("evidence_required")
            .toStringList()
            .mapNotNull { value ->
                runCatching { ScenarioEvidenceRequirement.valueOf(value) }.getOrNull()
            }
            .toSet()
        val ranking = json.optJSONArray("ranking")
            .toStringList()
            .mapNotNull { value ->
                runCatching { ScenarioRanking.valueOf(value) }.getOrNull()
            }

        val accessPolicy = runCatching {
            ScenarioAccessPolicy.valueOf(json.getString("access_policy"))
        }.getOrElse {
            error("Unsupported scenario access_policy.")
        }

        return ScenarioPlan(
            goal = json.getString("goal"),
            need = json.getString("need"),
            placeQuery = nullableTrimmedString(json, "place_query"),
            features = features,
            accessPolicy = accessPolicy,
            openNowRequired = json.getBoolean("open_now_required"),
            nearCurrentLocation = json.getBoolean("near_current_location"),
            evidenceRequired = evidence,
            ranking = ranking,
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (index in 0 until length()) {
                val value = optString(index).trim()
                if (value.isNotEmpty()) add(value)
            }
        }
    }
}
