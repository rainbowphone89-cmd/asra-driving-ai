package com.rainbowphone89.asra.search

import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class PlaceCandidate(
    val id: String,
    val name: String,
    val address: String,
    val roadAddress: String,
    val longitude: Double,
    val latitude: Double,
    val distanceMeters: Int?,
)

object KakaoLocalSearchClient {
    private const val KEYWORD_ENDPOINT = "https://dapi.kakao.com/v2/local/search/keyword.json"
    private const val ADDRESS_ENDPOINT = "https://dapi.kakao.com/v2/local/search/address.json"

    fun search(
        query: String,
        originLongitude: Double,
        originLatitude: Double,
        restApiKey: String,
    ): List<PlaceCandidate> {
        require(query.isNotBlank()) { "검색어가 비어 있습니다." }
        require(restApiKey.isNotBlank()) { "Kakao REST API 키가 비어 있습니다." }

        val keywordResults = searchKeyword(query, originLongitude, originLatitude, restApiKey)
        if (keywordResults.isNotEmpty()) return keywordResults
        return searchAddress(query, restApiKey)
    }

    private fun searchKeyword(
        query: String,
        originLongitude: Double,
        originLatitude: Double,
        restApiKey: String,
    ): List<PlaceCandidate> {
        val url = KEYWORD_ENDPOINT +
            "?query=" + encode(query) +
            "&x=" + originLongitude +
            "&y=" + originLatitude +
            "&sort=distance&size=5"

        val root = getJson(url, restApiKey)
        val documents = root.getJSONArray("documents")
        val results = mutableListOf<PlaceCandidate>()

        for (index in 0 until documents.length()) {
            val item = documents.getJSONObject(index)
            val longitude = item.optString("x").toDoubleOrNull() ?: continue
            val latitude = item.optString("y").toDoubleOrNull() ?: continue
            val name = item.optString("place_name")
                .ifBlank { item.optString("address_name").ifBlank { "검색 결과" } }

            results += PlaceCandidate(
                id = item.optString("id").ifBlank { "keyword:$longitude:$latitude" },
                name = name,
                address = item.optString("address_name"),
                roadAddress = item.optString("road_address_name"),
                longitude = longitude,
                latitude = latitude,
                distanceMeters = item.optString("distance").toIntOrNull(),
            )
        }
        return results
    }

    private fun searchAddress(
        query: String,
        restApiKey: String,
    ): List<PlaceCandidate> {
        val url = ADDRESS_ENDPOINT + "?query=" + encode(query) + "&size=5"
        val root = getJson(url, restApiKey)
        val documents = root.getJSONArray("documents")
        val results = mutableListOf<PlaceCandidate>()

        for (index in 0 until documents.length()) {
            val item = documents.getJSONObject(index)
            val longitude = item.optString("x").toDoubleOrNull() ?: continue
            val latitude = item.optString("y").toDoubleOrNull() ?: continue
            val addressName = item.optString("address_name")
            val road = item.optJSONObject("road_address")
            val roadAddress = road?.optString("address_name").orEmpty()
            val buildingName = road?.optString("building_name").orEmpty()

            results += PlaceCandidate(
                id = "address:$longitude:$latitude",
                name = buildingName.ifBlank { roadAddress.ifBlank { addressName } },
                address = addressName,
                roadAddress = roadAddress,
                longitude = longitude,
                latitude = latitude,
                distanceMeters = null,
            )
        }
        return results
    }

    private fun getJson(url: String, restApiKey: String): JSONObject {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Authorization", "KakaoAK $restApiKey")
            setRequestProperty("Accept", "application/json")
        }

        return try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream
                ?.bufferedReader(StandardCharsets.UTF_8)
                ?.use { it.readText() }
                .orEmpty()

            if (status !in 200..299) {
                val message = runCatching {
                    JSONObject(body).optString("message").ifBlank { body }
                }.getOrDefault(body)
                throw IOException("Kakao Local HTTP $status: $message")
            }

            JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name())
}
