package com.rainbowphone89.asra.evidence

import com.rainbowphone89.asra.action.ScenarioEvidenceRecord
import com.rainbowphone89.asra.action.ScenarioEvidenceRequirement
import com.rainbowphone89.asra.action.ScenarioEvidenceStatus
import com.rainbowphone89.asra.search.AdministrativeArea
import com.rainbowphone89.asra.search.PlaceCandidate
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

data class PublicRestroomEvidenceResult(
    val matched: Boolean,
    val officialName: String? = null,
    val officialType: String? = null,
    val openTimeCategory: String? = null,
    val openTimeDetail: String? = null,
    val records: List<ScenarioEvidenceRecord> = emptyList(),
)

data class OfficialPublicRestroomCandidate(
    val officialId: String,
    val officialName: String,
    val officialType: String,
    val roadAddress: String,
    val lotAddress: String,
    val openTimeCategory: String,
    val openTimeDetail: String,
    val evidence: PublicRestroomEvidenceResult,
)

data class PublicRestroomDiscoveryResult(
    val localityLabel: String,
    val localRowCount: Int,
    val openEligibleRowCount: Int,
    val candidates: List<OfficialPublicRestroomCandidate>,
)

object PublicRestroomEvidenceProvider {
    private const val DOWNLOAD_ENDPOINT =
        "https://file.localdata.go.kr/file/download/public_restroom_info/info"
    private const val INFO_PAGE =
        "https://file.localdata.go.kr/file/public_restroom_info/info"
    private const val CACHE_TTL_MILLIS = 60L * 60L * 1000L
    private val seoulZone = ZoneId.of("Asia/Seoul")

    private val regionCodes = listOf(
        Region("서울특별시", "6110000_ALL", listOf("서울특별시", "서울")),
        Region("부산광역시", "6260000_ALL", listOf("부산광역시", "부산")),
        Region("대구광역시", "6270000_ALL", listOf("대구광역시", "대구")),
        Region("인천광역시", "6280000_ALL", listOf("인천광역시", "인천")),
        Region("광주광역시", "6290000_ALL", listOf("광주광역시", "광주")),
        Region("대전광역시", "6300000_ALL", listOf("대전광역시", "대전")),
        Region("울산광역시", "6310000_ALL", listOf("울산광역시", "울산")),
        Region("세종특별자치시", "5690000_ALL", listOf("세종특별자치시", "세종")),
        Region("경기도", "6410000_ALL", listOf("경기도", "경기")),
        Region("강원특별자치도", "6530000_ALL", listOf("강원특별자치도", "강원도", "강원")),
        Region("충청북도", "6430000_ALL", listOf("충청북도", "충북")),
        Region("충청남도", "6440000_ALL", listOf("충청남도", "충남")),
        Region("전북특별자치도", "6540000_ALL", listOf("전북특별자치도", "전라북도", "전북")),
        Region("전라남도", "6460000_ALL", listOf("전라남도", "전남")),
        Region("경상북도", "6470000_ALL", listOf("경상북도", "경북")),
        Region("경상남도", "6480000_ALL", listOf("경상남도", "경남")),
        Region("제주특별자치도", "6500000_ALL", listOf("제주특별자치도", "제주도", "제주")),
    )

    private val cache = mutableMapOf<String, CachedRows>()

    fun verify(
        candidate: PlaceCandidate,
        now: ZonedDateTime = ZonedDateTime.now(seoulZone),
    ): PublicRestroomEvidenceResult {
        val candidateAddress = candidate.roadAddress.ifBlank { candidate.address }
        val region = inferRegion(candidateAddress)
            ?: return unverified("공식 공중화장실 데이터 지역을 결정하지 못했습니다.")

        val rows = loadRegionRows(region.code)
        val matched = findStrongMatch(candidate, rows)
            ?: return unverified("공식 공중화장실 데이터에서 강한 이름+주소 일치를 찾지 못했습니다.")

        return evidenceForRow(matched, now)
    }

    fun discoverCurrentlyOpen(
        locality: AdministrativeArea,
        now: ZonedDateTime = ZonedDateTime.now(seoulZone),
        maxRows: Int = 40,
    ): PublicRestroomDiscoveryResult {
        require(maxRows in 1..100) { "공식 화장실 후보 제한은 1~100 범위여야 합니다." }

        val region = inferRegion(locality.region1)
            ?: return PublicRestroomDiscoveryResult(
                localityLabel = locality.label,
                localRowCount = 0,
                openEligibleRowCount = 0,
                candidates = emptyList(),
            )

        val localRows = loadRegionRows(region.code)
            .filter { rowMatchesLocality(it, locality) }
            .sortedWith(
                compareBy<OfficialRestroomRow> {
                    if (rowMatchesRegion3(it, locality.region3)) 0 else 1
                }.thenBy { it.name },
            )

        val eligible = localRows.mapNotNull { row ->
            val evidence = evidenceForRow(row, now)
            val accessVerified = evidence.records.any {
                it.requirement == ScenarioEvidenceRequirement.ACCESS_POLICY &&
                    it.status == ScenarioEvidenceStatus.VERIFIED &&
                    it.satisfied == true
            }
            val openVerified = evidence.records.any {
                it.requirement == ScenarioEvidenceRequirement.OPEN_NOW &&
                    it.status == ScenarioEvidenceStatus.VERIFIED &&
                    it.satisfied == true
            }

            if (!accessVerified || !openVerified) return@mapNotNull null

            OfficialPublicRestroomCandidate(
                officialId = row.id,
                officialName = row.name,
                officialType = row.type,
                roadAddress = row.roadAddress,
                lotAddress = row.lotAddress,
                openTimeCategory = row.openTimeCategory,
                openTimeDetail = row.openTimeDetail,
                evidence = evidence,
            )
        }

        return PublicRestroomDiscoveryResult(
            localityLabel = locality.label,
            localRowCount = localRows.size,
            openEligibleRowCount = eligible.size,
            candidates = eligible.take(maxRows),
        )
    }

    @Synchronized
    private fun loadRegionRows(orgCode: String): List<OfficialRestroomRow> {
        val now = System.currentTimeMillis()
        cache[orgCode]?.let { cached ->
            if (now - cached.fetchedAtEpochMillis < CACHE_TTL_MILLIS) {
                return cached.rows
            }
        }

        val url = "$DOWNLOAD_ENDPOINT?orgCode=$orgCode"
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 20_000
            setRequestProperty("Accept", "text/csv,text/plain,*/*")
            setRequestProperty("Referer", INFO_PAGE)
            setRequestProperty("User-Agent", "ASRA-Android/0.5.10")
        }

        val bytes = try {
            val status = connection.responseCode
            if (status !in 200..299) {
                error("Official restroom CSV HTTP $status")
            }
            connection.inputStream.use { it.readBytes() }
        } finally {
            connection.disconnect()
        }

        val csvText = decodeCsv(bytes)
        val rows = parseCsv(csvText).mapNotNull(::toOfficialRow)
        cache[orgCode] = CachedRows(now, rows)
        return rows
    }

    private fun decodeCsv(bytes: ByteArray): String {
        val utf8 = String(bytes, StandardCharsets.UTF_8).removePrefix("\uFEFF")
        if (utf8.contains("화장실명") && utf8.contains("개방시간")) {
            return utf8
        }

        return String(bytes, Charset.forName("EUC-KR")).removePrefix("\uFEFF")
    }

    private fun parseCsv(text: String): List<Map<String, String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val value = StringBuilder()
        var inQuotes = false
        var index = 0

        while (index < text.length) {
            val current = text[index]

            if (inQuotes) {
                if (current == '"' && index + 1 < text.length && text[index + 1] == '"') {
                    value.append('"')
                    index += 2
                    continue
                }

                if (current == '"') {
                    inQuotes = false
                } else {
                    value.append(current)
                }
                index += 1
                continue
            }

            when (current) {
                '"' -> inQuotes = true
                ',' -> {
                    row.add(value.toString())
                    value.setLength(0)
                }
                '\n' -> {
                    row.add(value.toString().trimEnd('\r'))
                    value.setLength(0)
                    if (row.any { it.isNotBlank() }) rows.add(row)
                    row = mutableListOf()
                }
                else -> value.append(current)
            }
            index += 1
        }

        if (value.isNotEmpty() || row.isNotEmpty()) {
            row.add(value.toString().trimEnd('\r'))
            if (row.any { it.isNotBlank() }) rows.add(row)
        }

        val header = rows.firstOrNull() ?: return emptyList()
        return rows.drop(1).map { cells ->
            buildMap {
                header.forEachIndexed { headerIndex, key ->
                    put(key.trim(), cells.getOrElse(headerIndex) { "" }.trim())
                }
            }
        }
    }

    private fun toOfficialRow(row: Map<String, String>): OfficialRestroomRow? {
        val name = row["화장실명"].orEmpty().trim()
        if (name.isBlank()) return null

        return OfficialRestroomRow(
            id = row["관리번호"].orEmpty(),
            name = name,
            type = row["구분명"].orEmpty(),
            roadAddress = row["소재지도로명주소"].orEmpty(),
            lotAddress = row["소재지지번주소"].orEmpty(),
            managementAgency = row["관리기관명"].orEmpty(),
            openTimeCategory = row["개방시간"].orEmpty(),
            openTimeDetail = row["개방시간상세"].orEmpty(),
            dataReferenceDate = row["데이터기준일자"].orEmpty(),
        )
    }

    private fun evidenceForRow(
        row: OfficialRestroomRow,
        now: ZonedDateTime,
    ): PublicRestroomEvidenceResult {
        val observedAt = System.currentTimeMillis()
        val accessSatisfied = isPublicAccessType(row.type)

        val accessRecord = ScenarioEvidenceRecord(
            requirement = ScenarioEvidenceRequirement.ACCESS_POLICY,
            status = if (accessSatisfied) {
                ScenarioEvidenceStatus.VERIFIED
            } else {
                ScenarioEvidenceStatus.UNVERIFIED
            },
            source = "MOIS_PUBLIC_RESTROOM_CSV",
            observedAtEpochMillis = observedAt,
            satisfied = if (accessSatisfied) true else null,
            detail = buildString {
                append("구분명=").append(row.type.ifBlank { "UNKNOWN" })
                row.managementAgency.takeIf { it.isNotBlank() }?.let {
                    append(";관리기관=").append(it)
                }
                row.dataReferenceDate.takeIf { it.isNotBlank() }?.let {
                    append(";데이터기준일자=").append(it)
                }
            },
        )

        val openEvaluation = evaluateOpenNow(
            category = row.openTimeCategory,
            detail = row.openTimeDetail,
            now = now,
        )
        val openRecord = ScenarioEvidenceRecord(
            requirement = ScenarioEvidenceRequirement.OPEN_NOW,
            status = openEvaluation.status,
            source = "MOIS_PUBLIC_RESTROOM_CSV",
            observedAtEpochMillis = observedAt,
            satisfied = openEvaluation.satisfied,
            detail = openEvaluation.detail,
        )

        return PublicRestroomEvidenceResult(
            matched = true,
            officialName = row.name,
            officialType = row.type,
            openTimeCategory = row.openTimeCategory,
            openTimeDetail = row.openTimeDetail,
            records = listOf(accessRecord, openRecord),
        )
    }

    private fun isPublicAccessType(type: String): Boolean =
        type.contains("공중화장실") ||
            type.contains("개방화장실") ||
            type.contains("공용화장실")

    private fun rowMatchesLocality(
        row: OfficialRestroomRow,
        locality: AdministrativeArea,
    ): Boolean {
        val addresses = listOf(row.roadAddress, row.lotAddress)
            .filter { it.isNotBlank() }
            .map(::normalizeAddress)
        if (addresses.isEmpty()) return false

        val region1 = normalizeAddress(locality.region1)
        val region2 = normalizeAddress(locality.region2)

        return addresses.any { address ->
            (region1.isBlank() || address.contains(region1)) &&
                (region2.isBlank() || address.contains(region2))
        }
    }

    private fun rowMatchesRegion3(
        row: OfficialRestroomRow,
        region3: String,
    ): Boolean {
        if (region3.isBlank()) return false
        val normalizedRegion3 = normalizeAddress(region3)
        return listOf(row.roadAddress, row.lotAddress)
            .filter { it.isNotBlank() }
            .map(::normalizeAddress)
            .any { it.contains(normalizedRegion3) }
    }

    private fun findStrongMatch(
        candidate: PlaceCandidate,
        rows: List<OfficialRestroomRow>,
    ): OfficialRestroomRow? {
        val candidateName = normalizeName(candidate.name)
        val candidateAddresses = listOf(candidate.roadAddress, candidate.address)
            .filter { it.isNotBlank() }
            .map(::normalizeAddress)

        val scored = rows.mapNotNull { row ->
            val officialName = normalizeName(row.name)
            val nameExact = candidateName == officialName
            val nameCompatible =
                nameExact ||
                    (
                        minOf(candidateName.length, officialName.length) >= 5 &&
                            (candidateName.contains(officialName) || officialName.contains(candidateName))
                        )

            if (!nameCompatible) return@mapNotNull null

            val officialAddresses = listOf(row.roadAddress, row.lotAddress)
                .filter { it.isNotBlank() }
                .map(::normalizeAddress)
            val addressCompatible = candidateAddresses.any { candidateAddress ->
                officialAddresses.any { officialAddress ->
                    addressesCompatible(candidateAddress, officialAddress)
                }
            }

            if (!addressCompatible) return@mapNotNull null

            val exactAddress = candidateAddresses.any { it in officialAddresses }
            val score = (if (nameExact) 100 else 50) + (if (exactAddress) 100 else 50)

            row to score
        }

        return scored
            .sortedByDescending { it.second }
            .firstOrNull()
            ?.first
    }

    private fun addressesCompatible(left: String, right: String): Boolean {
        if (left == right) return true
        val shorter = minOf(left.length, right.length)
        if (shorter < 12) return false
        return left.contains(right) || right.contains(left)
    }

    private fun normalizeName(value: String): String =
        value
            .lowercase(Locale.KOREAN)
            .replace(Regex("[^가-힣a-z0-9]"), "")

    private fun normalizeAddress(value: String): String {
        var normalized = value.trim()
        ADDRESS_ALIASES.forEach { (short, full) ->
            if (normalized.startsWith(short)) {
                normalized = full + normalized.removePrefix(short)
                return@forEach
            }
        }
        return normalized
            .lowercase(Locale.KOREAN)
            .replace(Regex("[^가-힣a-z0-9]"), "")
    }

    private fun inferRegion(address: String): Region? {
        val trimmed = address.trim()
        return regionCodes.firstOrNull { region ->
            region.aliases.any { alias -> trimmed.startsWith(alias) }
        }
    }

    private fun evaluateOpenNow(
        category: String,
        detail: String,
        now: ZonedDateTime,
    ): OpenEvaluation {
        val combined = "$category $detail".trim()
        if (combined.isBlank()) {
            return OpenEvaluation(
                ScenarioEvidenceStatus.UNVERIFIED,
                null,
                "공식 데이터에 개방시간이 없습니다.",
            )
        }

        val compact = combined.replace(" ", "")
        if (
            compact.contains("24시간") ||
            compact.contains("상시") ||
            compact.contains("연중무휴")
        ) {
            return OpenEvaluation(
                ScenarioEvidenceStatus.VERIFIED,
                true,
                "개방시간=$combined",
            )
        }

        val isWeekday = now.dayOfWeek !in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
        val hasWeekdayQualifier = combined.contains("평일")
        val hasWeekendQualifier =
            combined.contains("주말") ||
                combined.contains("토요일") ||
                combined.contains("일요일")

        if (hasWeekdayQualifier && !isWeekday && !hasWeekendQualifier) {
            return OpenEvaluation(
                ScenarioEvidenceStatus.UNVERIFIED,
                null,
                "오늘 적용되는 주말 개방시간을 확인할 수 없습니다: $combined",
            )
        }

        if (hasWeekendQualifier && isWeekday && !hasWeekdayQualifier) {
            return OpenEvaluation(
                ScenarioEvidenceStatus.UNVERIFIED,
                null,
                "오늘 적용되는 평일 개방시간을 확인할 수 없습니다: $combined",
            )
        }

        val ranges = TIME_RANGE_REGEX.findAll(combined)
            .mapNotNull { match ->
                val start = parseClock(match.groupValues[1], match.groupValues[2])
                val end = parseClock(match.groupValues[3], match.groupValues[4])
                if (start == null || end == null) null else start to end
            }
            .toList()

        if (ranges.isEmpty()) {
            return OpenEvaluation(
                ScenarioEvidenceStatus.UNVERIFIED,
                null,
                "개방시간 형식을 안전하게 해석하지 못했습니다: $combined",
            )
        }

        val currentMinutes = now.toLocalTime().hour * 60 + now.toLocalTime().minute
        val open = ranges.any { (start, end) ->
            if (end > start) {
                currentMinutes in start until end
            } else {
                currentMinutes >= start || currentMinutes < end
            }
        }

        return OpenEvaluation(
            ScenarioEvidenceStatus.VERIFIED,
            open,
            "개방시간=$combined;판정시각=${now.toLocalTime().withSecond(0).withNano(0)}",
        )
    }

    private fun parseClock(hourText: String, minuteText: String): Int? {
        val hour = hourText.toIntOrNull() ?: return null
        val minute = minuteText.toIntOrNull() ?: return null
        if (minute !in 0..59 || hour !in 0..24) return null
        if (hour == 24 && minute != 0) return null
        return hour * 60 + minute
    }

    private fun unverified(detail: String): PublicRestroomEvidenceResult =
        PublicRestroomEvidenceResult(
            matched = false,
            records = listOf(
                ScenarioEvidenceRecord(
                    requirement = ScenarioEvidenceRequirement.ACCESS_POLICY,
                    status = ScenarioEvidenceStatus.UNVERIFIED,
                    source = "MOIS_PUBLIC_RESTROOM_CSV",
                    satisfied = null,
                    detail = detail,
                ),
                ScenarioEvidenceRecord(
                    requirement = ScenarioEvidenceRequirement.OPEN_NOW,
                    status = ScenarioEvidenceStatus.UNVERIFIED,
                    source = "MOIS_PUBLIC_RESTROOM_CSV",
                    satisfied = null,
                    detail = detail,
                ),
            ),
        )

    private data class Region(
        val name: String,
        val code: String,
        val aliases: List<String>,
    )

    private data class CachedRows(
        val fetchedAtEpochMillis: Long,
        val rows: List<OfficialRestroomRow>,
    )

    private data class OfficialRestroomRow(
        val id: String,
        val name: String,
        val type: String,
        val roadAddress: String,
        val lotAddress: String,
        val managementAgency: String,
        val openTimeCategory: String,
        val openTimeDetail: String,
        val dataReferenceDate: String,
    )

    private data class OpenEvaluation(
        val status: ScenarioEvidenceStatus,
        val satisfied: Boolean?,
        val detail: String,
    )

    private val TIME_RANGE_REGEX =
        Regex("""(\d{1,2}):(\d{2})\s*[~\-–]\s*(\d{1,2}):(\d{2})""")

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
        "강원 " to "강원특별자치도 ",
        "충북 " to "충청북도 ",
        "충남 " to "충청남도 ",
        "전북 " to "전북특별자치도 ",
        "전남 " to "전라남도 ",
        "경북 " to "경상북도 ",
        "경남 " to "경상남도 ",
        "제주 " to "제주특별자치도 ",
    )
}
