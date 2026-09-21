package com.rainbowphone89.asra.search

import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class PlaceCandidate(
    val id: String,
    val name: String,
    val address: String,
    val roadAddress: String,
    val longitude: Double,
    val latitude: Double,
    val distanceMeters: Int?,
    val categoryName: String = "",
    val categoryGroupCode: String = "",
    val categoryGroupName: String = "",
    val providerRank: Int = Int.MAX_VALUE,
)

data class AdministrativeArea(
    val region1: String,
    val region2: String,
    val region3: String,
    val regionType: String,
) {
    val label: String
        get() = listOf(region1, region2, region3)
            .filter { it.isNotBlank() }
            .joinToString(" ")
}

object KakaoLocalSearchClient {
    private const val KEYWORD_ENDPOINT = "https://dapi.kakao.com/v2/local/search/keyword.json"
    private const val ADDRESS_ENDPOINT = "https://dapi.kakao.com/v2/local/search/address.json"
    private const val COORD_TO_REGION_ENDPOINT =
        "https://dapi.kakao.com/v2/local/geo/coord2regioncode.json"
    private const val KEYWORD_SIZE = 15
    private const val RETURN_SIZE = 5

    private val PUBLIC_TOILET_QUERIES = listOf(
        "공중화장실",
        "개방화장실",
        "공용화장실",
        "화장실",
    )

    private val PUBLIC_TOILET_TOKENS = listOf(
        "공중화장실",
        "개방화장실",
        "공용화장실",
        "공공화장실",
        "화장실",
    )

    private val PRIVATE_ACCESS_TOKENS = listOf(
        "모텔",
        "호텔",
        "숙박",
        "펜션",
        "게스트하우스",
        "여관",
        "음식점",
        "카페",
        "주점",
        "술집",
        "노래방",
        "마사지",
        "미용",
        "학원",
        "병원",
        "의원",
    )

    fun search(
        query: String,
        originLongitude: Double,
        originLatitude: Double,
        restApiKey: String,
    ): List<PlaceCandidate> {
        require(query.isNotBlank()) { "검색어가 비어 있습니다." }
        require(restApiKey.isNotBlank()) { "Kakao REST API 키가 비어 있습니다." }

        val trimmed = query.trim()

        // Address-looking input should prefer the exact address endpoint before fuzzy POI matching.
        if (looksLikeAddress(trimmed)) {
            val addressResults = searchAddress(trimmed, restApiKey)
            if (addressResults.isNotEmpty()) return addressResults.take(RETURN_SIZE)
        }

        // Normal destination search is relevance-first. Kakao's default/accuracy order is used,
        // while x/y are still supplied so each result includes distance for local tie-breaking.
        val keywordResults = searchKeyword(
            query = trimmed,
            originLongitude = originLongitude,
            originLatitude = originLatitude,
            restApiKey = restApiKey,
        )

        if (keywordResults.isNotEmpty()) {
            return rerankKeywordResults(trimmed, keywordResults).take(RETURN_SIZE)
        }

        return searchAddress(trimmed, restApiKey).take(RETURN_SIZE)
    }

    fun resolveAdministrativeArea(
        originLongitude: Double,
        originLatitude: Double,
        restApiKey: String,
    ): AdministrativeArea {
        require(restApiKey.isNotBlank()) { "Kakao REST API 키가 비어 있습니다." }

        val url = buildString {
            append(COORD_TO_REGION_ENDPOINT)
            append("?x=").append(originLongitude)
            append("&y=").append(originLatitude)
        }
        val documents = getJson(url, restApiKey).getJSONArray("documents")
        if (documents.length() == 0) {
            throw IOException("Kakao coordinate-to-region returned no administrative area.")
        }

        val selected = (0 until documents.length())
            .map { documents.getJSONObject(it) }
            .firstOrNull { it.optString("region_type") == "H" }
            ?: documents.getJSONObject(0)

        return AdministrativeArea(
            region1 = selected.optString("region_1depth_name").trim(),
            region2 = selected.optString("region_2depth_name").trim(),
            region3 = selected.optString("region_3depth_name").trim(),
            regionType = selected.optString("region_type").trim(),
        )
    }

    fun resolveOfficialRestroomCandidate(
        officialId: String,
        officialName: String,
        roadAddress: String,
        lotAddress: String,
        originLongitude: Double,
        originLatitude: Double,
        restApiKey: String,
    ): PlaceCandidate? {
        require(officialName.isNotBlank()) { "공식 화장실명이 비어 있습니다." }
        require(restApiKey.isNotBlank()) { "Kakao REST API 키가 비어 있습니다." }

        val officialAddresses = listOf(roadAddress, lotAddress)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

        officialAddresses.forEach { address ->
            val resolved = searchAddress(address, restApiKey)
                .firstOrNull { candidate ->
                    val actualAddresses = listOf(candidate.roadAddress, candidate.address)
                        .filter { it.isNotBlank() }
                    actualAddresses.any { actual ->
                        officialAddresses.any { expected ->
                            addressesCompatible(actual, expected)
                        }
                    }
                }

            if (resolved != null) {
                return resolved.withOfficialRestroomIdentity(
                    officialId = officialId,
                    officialName = officialName,
                    originLongitude = originLongitude,
                    originLatitude = originLatitude,
                )
            }
        }

        val keywordCandidates = searchKeyword(
            query = officialName,
            originLongitude = originLongitude,
            originLatitude = originLatitude,
            restApiKey = restApiKey,
            sort = "distance",
            radiusMeters = 20_000,
            size = KEYWORD_SIZE,
        )

        val strongKeywordMatch = keywordCandidates.firstOrNull { candidate ->
            namesCompatible(candidate.name, officialName) &&
                listOf(candidate.roadAddress, candidate.address)
                    .filter { it.isNotBlank() }
                    .any { actual ->
                        officialAddresses.any { expected ->
                            addressesCompatible(actual, expected)
                        }
                    }
        }

        return strongKeywordMatch?.withOfficialRestroomIdentity(
            officialId = officialId,
            officialName = officialName,
            originLongitude = originLongitude,
            originLatitude = originLatitude,
        )
    }

    fun searchNearbyKeyword(
        query: String,
        originLongitude: Double,
        originLatitude: Double,
        radiusMeters: Int,
        restApiKey: String,
    ): List<PlaceCandidate> {
        require(query.isNotBlank()) { "검색어가 비어 있습니다." }
        require(restApiKey.isNotBlank()) { "Kakao REST API 키가 비어 있습니다." }
        require(radiusMeters in 1..20_000) { "검색 반경은 1~20000m 범위여야 합니다." }

        return searchKeyword(
            query = query.trim(),
            originLongitude = originLongitude,
            originLatitude = originLatitude,
            restApiKey = restApiKey,
            sort = "distance",
            radiusMeters = radiusMeters,
            size = KEYWORD_SIZE,
        )
    }

    fun searchPublicToiletCandidates(
        originLongitude: Double,
        originLatitude: Double,
        radiusMeters: Int,
        restApiKey: String,
    ): List<PlaceCandidate> {
        require(restApiKey.isNotBlank()) { "Kakao REST API 키가 비어 있습니다." }
        require(radiusMeters in 1..20_000) { "검색 반경은 1~20000m 범위여야 합니다." }

        val deduped = linkedMapOf<String, PlaceCandidate>()

        PUBLIC_TOILET_QUERIES.forEach { query ->
            searchKeyword(
                query = query,
                originLongitude = originLongitude,
                originLatitude = originLatitude,
                restApiKey = restApiKey,
                sort = "distance",
                radiusMeters = radiusMeters,
                size = KEYWORD_SIZE,
            )
                .filter(::isExplicitPublicToiletCandidate)
                .forEach { candidate ->
                    deduped.putIfAbsent(candidate.id, candidate)
                }
        }

        return deduped.values
            .sortedWith(
                compareBy<PlaceCandidate> { it.distanceMeters ?: Int.MAX_VALUE }
                    .thenBy { it.providerRank },
            )
            .take(KEYWORD_SIZE)
    }

    private fun searchKeyword(
        query: String,
        originLongitude: Double,
        originLatitude: Double,
        restApiKey: String,
        sort: String = "accuracy",
        radiusMeters: Int? = null,
        size: Int = KEYWORD_SIZE,
    ): List<PlaceCandidate> {
        val url = buildString {
            append(KEYWORD_ENDPOINT)
            append("?query=").append(encode(query))
            append("&x=").append(originLongitude)
            append("&y=").append(originLatitude)
            append("&sort=").append(sort)
            append("&size=").append(size.coerceIn(1, KEYWORD_SIZE))
            radiusMeters?.let { append("&radius=").append(it.coerceIn(1, 20_000)) }
        }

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
                categoryName = item.optString("category_name"),
                categoryGroupCode = item.optString("category_group_code"),
                categoryGroupName = item.optString("category_group_name"),
                providerRank = index,
            )
        }
        return results
    }

    private fun rerankKeywordResults(
        query: String,
        candidates: List<PlaceCandidate>,
    ): List<PlaceCandidate> {
        val normalizedQuery = normalize(query)
        val stationIntent = normalizedQuery.endsWith("역")

        return candidates.sortedWith(
            compareByDescending<PlaceCandidate> { candidate ->
                val normalizedName = normalize(candidate.name)
                var score = 0

                when {
                    normalizedName == normalizedQuery -> score += 100_000
                    normalizedName.startsWith(normalizedQuery) -> score += 60_000
                    normalizedName.contains(normalizedQuery) -> score += 35_000
                    normalizedQuery.contains(normalizedName) && normalizedName.length >= 2 -> score += 10_000
                }

                // A user typing a full station name usually means the transport facility itself,
                // not a nearby store whose business name happens to contain "역".
                if (stationIntent) {
                    val category = candidate.categoryName
                    val stationLike =
                        candidate.categoryGroupCode == "SW8" ||
                            category.contains("기차역") ||
                            category.contains("철도역") ||
                            category.contains("지하철역") ||
                            category.contains("교통,수송") ||
                            category.contains("교통 >")

                    if (stationLike) score += 25_000

                    val obsolete =
                        candidate.name.contains("폐역") ||
                            category.contains("폐역")
                    if (obsolete) score -= 50_000

                    val clearlyNonTransport =
                        candidate.categoryGroupCode in setOf("FD6", "CE7", "CS2", "AD5") ||
                            category.contains("음식점") ||
                            category.contains("카페") ||
                            category.contains("편의점") ||
                            category.contains("숙박")
                    if (clearlyNonTransport) score -= 20_000
                }

                // Kakao accuracy rank remains meaningful, but is weaker than exact semantic match.
                score += (KEYWORD_SIZE - candidate.providerRank).coerceAtLeast(0) * 100
                score
            }.thenBy { it.distanceMeters ?: Int.MAX_VALUE }
        )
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
                categoryName = "주소",
                providerRank = index,
            )
        }
        return results
    }

    private fun looksLikeAddress(query: String): Boolean {
        val compact = query.replace(" ", "")
        val hasNumber = compact.any(Char::isDigit)
        val hasAddressToken =
            compact.contains("로") ||
                compact.contains("길") ||
                compact.contains("동") ||
                compact.contains("읍") ||
                compact.contains("면") ||
                compact.contains("리")
        return hasNumber && hasAddressToken
    }

    private fun PlaceCandidate.withOfficialRestroomIdentity(
        officialId: String,
        officialName: String,
        originLongitude: Double,
        originLatitude: Double,
    ): PlaceCandidate =
        copy(
            id = "official:" + officialId.ifBlank { id },
            name = officialName,
            distanceMeters = straightLineDistanceMeters(
                originLongitude = originLongitude,
                originLatitude = originLatitude,
                destinationLongitude = longitude,
                destinationLatitude = latitude,
            ),
            categoryName = listOf("행안부 공식 공중화장실", categoryName)
                .filter { it.isNotBlank() }
                .joinToString(" · "),
        )

    private fun namesCompatible(left: String, right: String): Boolean {
        val normalizedLeft = normalizeFacility(left)
        val normalizedRight = normalizeFacility(right)
        if (normalizedLeft == normalizedRight) return true
        if (minOf(normalizedLeft.length, normalizedRight.length) < 5) return false
        return normalizedLeft.contains(normalizedRight) ||
            normalizedRight.contains(normalizedLeft)
    }

    private fun addressesCompatible(left: String, right: String): Boolean {
        val normalizedLeft = normalizeAddress(left)
        val normalizedRight = normalizeAddress(right)
        if (normalizedLeft == normalizedRight) return true
        val shorter = minOf(normalizedLeft.length, normalizedRight.length)
        if (shorter < 12) return false
        return normalizedLeft.contains(normalizedRight) ||
            normalizedRight.contains(normalizedLeft)
    }

    private fun normalizeFacility(value: String): String =
        value.lowercase()
            .replace(Regex("[^가-힣a-z0-9]"), "")

    private fun normalizeAddress(value: String): String {
        var normalized = value.trim()
        ADDRESS_ALIASES.forEach { (short, full) ->
            if (normalized.startsWith(short)) {
                normalized = full + normalized.removePrefix(short)
                return@forEach
            }
        }

        return normalized.lowercase()
            .replace(Regex("[^가-힣a-z0-9]"), "")
    }

    private fun straightLineDistanceMeters(
        originLongitude: Double,
        originLatitude: Double,
        destinationLongitude: Double,
        destinationLatitude: Double,
    ): Int {
        val earthRadiusMeters = 6_371_000.0
        val lat1 = Math.toRadians(originLatitude)
        val lat2 = Math.toRadians(destinationLatitude)
        val deltaLat = Math.toRadians(destinationLatitude - originLatitude)
        val deltaLon = Math.toRadians(destinationLongitude - originLongitude)
        val sinLat = sin(deltaLat / 2.0)
        val sinLon = sin(deltaLon / 2.0)
        val a = sinLat * sinLat + cos(lat1) * cos(lat2) * sinLon * sinLon
        val c = 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        return (earthRadiusMeters * c).roundToInt()
    }

    private fun isExplicitPublicToiletCandidate(candidate: PlaceCandidate): Boolean {
        val combined = (candidate.name + " " + candidate.categoryName).lowercase()

        if (PRIVATE_ACCESS_TOKENS.any(combined::contains)) return false

        return PUBLIC_TOILET_TOKENS.any(combined::contains)
    }

    private fun normalize(value: String): String =
        value.lowercase()
            .replace(" ", "")
            .replace("(", "")
            .replace(")", "")
            .replace("-", "")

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

    private val ADDRESS_ALIASES = linkedMapOf(
        "서울 " to "서울특별시 ",
        "부산 " to "부산광역시 ",
        "대구 " to "대구광역시 ",
        "인천 " to "인천광역시 ",
        "광주 " to "광주광역시 ",
        "대전 " to "대전광역시 ",
        "울산 " to "울산광역시 ",
        "세종 " to "세종특별자치시 ",
        "경기 " to "경기도 ",
        "강원도 " to "강원특별자치도 ",
        "강원 " to "강원특별자치도 ",
        "충북 " to "충청북도 ",
        "충남 " to "충청남도 ",
        "전라북도 " to "전북특별자치도 ",
        "전북 " to "전북특별자치도 ",
        "전남 " to "전라남도 ",
        "경북 " to "경상북도 ",
        "경남 " to "경상남도 ",
        "제주도 " to "제주특별자치도 ",
        "제주 " to "제주특별자치도 ",
    )
}
