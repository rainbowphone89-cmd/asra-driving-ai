package com.rainbowphone89.asra.search

import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

data class DrivingEtaCandidate(
    val candidate: PlaceCandidate,
    val durationSeconds: Int,
    val routeDistanceMeters: Int,
)

object KakaoDrivingEtaClient {
    private const val MULTI_DESTINATION_ENDPOINT =
        "https://apis-navi.kakaomobility.com/v1/destinations/directions"

    fun rankByDrivingEta(
        originLongitude: Double,
        originLatitude: Double,
        candidates: List<PlaceCandidate>,
        restApiKey: String,
        radiusMeters: Int = 10_000,
    ): List<DrivingEtaCandidate> {
        require(restApiKey.isNotBlank()) { "Kakao REST API 키가 비어 있습니다." }
        require(candidates.isNotEmpty()) { "ETA 비교 후보가 없습니다." }
        require(candidates.size <= 30) { "ETA 비교 후보는 최대 30개입니다." }
        require(radiusMeters in 1..10_000) { "길찾기 반경은 1~10000m 범위여야 합니다." }

        val destinations = JSONArray()
        candidates.forEachIndexed { index, candidate ->
            destinations.put(
                JSONObject()
                    .put("x", candidate.longitude)
                    .put("y", candidate.latitude)
                    .put("key", index.toString()),
            )
        }

        val requestBody = JSONObject()
            .put(
                "origin",
                JSONObject()
                    .put("x", originLongitude)
                    .put("y", originLatitude),
            )
            .put("destinations", destinations)
            .put("radius", radiusMeters)
            .put("priority", "TIME")

        val root = postJson(MULTI_DESTINATION_ENDPOINT, requestBody, restApiKey)
        val routes = root.optJSONArray("routes") ?: JSONArray()
        val scored = mutableListOf<DrivingEtaCandidate>()

        for (index in 0 until routes.length()) {
            val route = routes.optJSONObject(index) ?: continue
            if (route.optInt("result_code", -1) != 0) continue

            val candidateIndex = route.optString("key").toIntOrNull() ?: continue
            val candidate = candidates.getOrNull(candidateIndex) ?: continue
            val summary = route.optJSONObject("summary") ?: continue
            val duration = summary.optInt("duration", -1)
            val distance = summary.optInt("distance", -1)

            if (duration < 0 || distance < 0) continue

            scored += DrivingEtaCandidate(
                candidate = candidate,
                durationSeconds = duration,
                routeDistanceMeters = distance,
            )
        }

        return scored.sortedWith(
            compareBy<DrivingEtaCandidate> { it.durationSeconds }
                .thenBy { it.routeDistanceMeters }
                .thenBy { it.candidate.providerRank },
        )
    }

    private fun postJson(
        url: String,
        body: JSONObject,
        restApiKey: String,
    ): JSONObject {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Authorization", "KakaoAK $restApiKey")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }

        return try {
            connection.outputStream.bufferedWriter(StandardCharsets.UTF_8).use {
                it.write(body.toString())
            }

            val status = connection.responseCode
            val stream =
                if (status in 200..299) connection.inputStream
                else connection.errorStream

            val responseBody = stream
                ?.bufferedReader(StandardCharsets.UTF_8)
                ?.use { it.readText() }
                .orEmpty()

            if (status !in 200..299) {
                val message = runCatching {
                    JSONObject(responseBody).optString("msg").ifBlank {
                        JSONObject(responseBody).optString("message").ifBlank { responseBody }
                    }
                }.getOrDefault(responseBody)

                throw IOException("Kakao multi-destination HTTP $status: $message")
            }

            JSONObject(responseBody)
        } finally {
            connection.disconnect()
        }
    }
}
