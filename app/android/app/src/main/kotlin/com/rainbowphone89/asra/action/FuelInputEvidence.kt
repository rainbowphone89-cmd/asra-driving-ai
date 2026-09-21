package com.rainbowphone89.asra.action

import java.util.Locale

enum class FuelRangeUnit(
    val metersPerUnit: Double,
    val label: String,
) {
    KILOMETERS(1000.0, "km"),
    METERS(1.0, "m"),
}

enum class FuelProduct(
    val label: String,
) {
    REGULAR_GASOLINE("휘발유"),
    PREMIUM_GASOLINE("고급휘발유"),
    DIESEL("경유"),
    AUTOMOTIVE_LPG("자동차 LPG"),
}

data class FuelInputDraft(
    val revision: Long,
    val reportedValue: Double,
    val originalUnit: FuelRangeUnit,
    val normalizedMeters: Double,
    val fuelProduct: FuelProduct,
    val observedAtEpochMillis: Long,
    val observationEarliestElapsedRealtimeMillis: Long? = null,
    val stagedAtElapsedRealtimeMillis: Long? = null,
    val clockSessionId: String? = null,
)

data class FuelInputSnapshot(
    val revision: Long,
    val reportedValue: Double,
    val originalUnit: FuelRangeUnit,
    val normalizedMeters: Double,
    val fuelProduct: FuelProduct,
    val source: String = "USER_REPORTED",
    val observedAtEpochMillis: Long,
    val confirmedAtEpochMillis: Long,
    val expiresAtEpochMillis: Long? = null,
    val observationEarliestElapsedRealtimeMillis: Long? = null,
    val stagedAtElapsedRealtimeMillis: Long? = null,
    val confirmedAtElapsedRealtimeMillis: Long? = null,
    val clockSessionId: String? = null,
) {
    fun isCurrent(nowEpochMillis: Long): Boolean =
        expiresAtEpochMillis?.let { nowEpochMillis < it } ?: true
}

data class FuelInputStageResult(
    val valid: Boolean,
    val draft: FuelInputDraft? = null,
    val error: String? = null,
)

data class FuelInputConfirmResult(
    val confirmed: Boolean,
    val snapshot: FuelInputSnapshot? = null,
    val error: String? = null,
)

class FuelInputSession {
    private var revisionCounter: Long = 0L

    var draft: FuelInputDraft? = null
        private set

    var confirmedSnapshot: FuelInputSnapshot? = null
        private set

    fun stage(
        rangeValueText: String,
        rangeUnitText: String,
        fuelTypeText: String,
        nowEpochMillis: Long = System.currentTimeMillis(),
        observationEarliestElapsedRealtimeMillis: Long? = null,
        nowElapsedRealtimeMillis: Long? = null,
        clockSessionId: String? = null,
    ): FuelInputStageResult {
        val parsedValue = rangeValueText.trim().toDoubleOrNull()
            ?: return invalid("남은 주행가능거리는 숫자로 입력해 주세요.")

        if (!parsedValue.isFinite() || parsedValue <= 0.0) {
            return invalid("남은 주행가능거리는 0보다 큰 유한한 값이어야 합니다.")
        }

        val unit = parseUnit(rangeUnitText)
            ?: return invalid("거리 단위는 km 또는 m만 사용할 수 있습니다.")

        val product = parseFuelProduct(fuelTypeText)
            ?: return invalid("유종을 휘발유/고급휘발유/경유/LPG 중 하나로 입력해 주세요.")

        val normalizedMeters = parsedValue * unit.metersPerUnit
        if (!normalizedMeters.isFinite() || normalizedMeters <= 0.0) {
            return invalid("정규화된 주행가능거리가 올바르지 않습니다.")
        }

        revisionCounter += 1L
        confirmedSnapshot = null
        val next = FuelInputDraft(
            revision = revisionCounter,
            reportedValue = parsedValue,
            originalUnit = unit,
            normalizedMeters = normalizedMeters,
            fuelProduct = product,
            observedAtEpochMillis = nowEpochMillis,
            observationEarliestElapsedRealtimeMillis =
                observationEarliestElapsedRealtimeMillis,
            stagedAtElapsedRealtimeMillis = nowElapsedRealtimeMillis,
            clockSessionId = clockSessionId,
        )
        draft = next

        return FuelInputStageResult(
            valid = true,
            draft = next,
        )
    }

    fun confirm(
        expectedRevision: Long,
        nowEpochMillis: Long = System.currentTimeMillis(),
        expiresAtEpochMillis: Long? = null,
        nowElapsedRealtimeMillis: Long? = null,
        clockSessionId: String? = null,
    ): FuelInputConfirmResult {
        val current = draft
            ?: return FuelInputConfirmResult(
                confirmed = false,
                error = "확인할 연료 입력이 없습니다.",
            )

        if (current.revision != expectedRevision) {
            return FuelInputConfirmResult(
                confirmed = false,
                error = "입력이 변경되어 다시 확인해야 합니다.",
            )
        }

        if (expiresAtEpochMillis != null && expiresAtEpochMillis <= nowEpochMillis) {
            return FuelInputConfirmResult(
                confirmed = false,
                error = "입력 만료시각이 현재보다 늦어야 합니다.",
            )
        }

        val snapshot = FuelInputSnapshot(
            revision = current.revision,
            reportedValue = current.reportedValue,
            originalUnit = current.originalUnit,
            normalizedMeters = current.normalizedMeters,
            fuelProduct = current.fuelProduct,
            observedAtEpochMillis = current.observedAtEpochMillis,
            confirmedAtEpochMillis = nowEpochMillis,
            expiresAtEpochMillis = expiresAtEpochMillis,
            observationEarliestElapsedRealtimeMillis =
                current.observationEarliestElapsedRealtimeMillis,
            stagedAtElapsedRealtimeMillis = current.stagedAtElapsedRealtimeMillis,
            confirmedAtElapsedRealtimeMillis = nowElapsedRealtimeMillis,
            clockSessionId = current.clockSessionId ?: clockSessionId,
        )
        confirmedSnapshot = snapshot

        return FuelInputConfirmResult(
            confirmed = true,
            snapshot = snapshot,
        )
    }

    fun currentConfirmed(
        nowEpochMillis: Long = System.currentTimeMillis(),
    ): FuelInputSnapshot? =
        confirmedSnapshot?.takeIf { it.isCurrent(nowEpochMillis) }

    fun reset() {
        revisionCounter += 1L
        draft = null
        confirmedSnapshot = null
    }

    private fun invalid(message: String): FuelInputStageResult {
        revisionCounter += 1L
        draft = null
        confirmedSnapshot = null
        return FuelInputStageResult(
            valid = false,
            error = message,
        )
    }

    companion object {
        fun parseUnit(value: String): FuelRangeUnit? =
            when (
                value.trim()
                    .lowercase(Locale.ROOT)
                    .replace(" ", "")
            ) {
                "km", "킬로미터", "키로미터", "킬로" -> FuelRangeUnit.KILOMETERS
                "m", "미터" -> FuelRangeUnit.METERS
                else -> null
            }

        fun parseFuelProduct(value: String): FuelProduct? =
            when (
                value.trim()
                    .lowercase(Locale.ROOT)
                    .replace(" ", "")
                    .replace("-", "")
            ) {
                "휘발유", "보통휘발유", "일반휘발유", "gasoline", "regular" ->
                    FuelProduct.REGULAR_GASOLINE

                "고급휘발유", "premium", "premiumgasoline" ->
                    FuelProduct.PREMIUM_GASOLINE

                "경유", "디젤", "diesel" ->
                    FuelProduct.DIESEL

                "lpg", "자동차lpg", "차량용lpg" ->
                    FuelProduct.AUTOMOTIVE_LPG

                else -> null
            }
    }
}

object FuelInputEvidenceGate {
    fun assess(
        scenario: ScenarioPlan,
        requiredEvidence: Set<ScenarioEvidenceRequirement>,
        snapshot: FuelInputSnapshot?,
        nowEpochMillis: Long = System.currentTimeMillis(),
        reachabilityEvaluation: FuelReachabilityEvaluation? = null,
    ): ScenarioEvidenceBundle {
        val currentSnapshot = snapshot?.takeIf { it.isCurrent(nowEpochMillis) }

        val records = mutableListOf<ScenarioEvidenceRecord>()

        if (currentSnapshot != null) {
            records += ScenarioEvidenceRecord(
                requirement = ScenarioEvidenceRequirement.RANGE_INPUT,
                status = ScenarioEvidenceStatus.VERIFIED,
                source = "USER_REPORTED",
                observedAtEpochMillis = currentSnapshot.confirmedAtEpochMillis,
                satisfied = true,
                detail = buildString {
                    append("revision=").append(currentSnapshot.revision)
                    append(";reported=").append(currentSnapshot.reportedValue)
                    append(currentSnapshot.originalUnit.label)
                    append(";normalized_m=").append(currentSnapshot.normalizedMeters)
                    append(";fuel=").append(currentSnapshot.fuelProduct.name)
                    append(";vehicle_sensor_verified=false")
                },
            )
        } else {
            records += ScenarioEvidenceRecord(
                requirement = ScenarioEvidenceRequirement.RANGE_INPUT,
                status = ScenarioEvidenceStatus.UNVERIFIED,
                source = "NONE",
                satisfied = null,
                detail = "USER_REPORTED_RANGE_NOT_CONFIRMED",
            )
        }

        records += reachabilityEvaluation?.toEvidenceRecord(
            observedAtEpochMillis = nowEpochMillis,
        ) ?: ScenarioEvidenceRecord(
            requirement = ScenarioEvidenceRequirement.REACHABILITY,
            status = ScenarioEvidenceStatus.UNVERIFIED,
            source = "FUEL_REACHABILITY_POLICY",
            satisfied = null,
            detail = "UNCERTAINTY_RESERVE_FRESHNESS_POLICY_UNSET",
        )
        records += ScenarioEvidenceRecord(
            requirement = ScenarioEvidenceRequirement.REAL_PLACE,
            status = ScenarioEvidenceStatus.UNVERIFIED,
            source = "FUEL_01_PROVIDER_DISABLED",
            satisfied = null,
            detail = "NO_LIVE_STATION_PROVIDER",
        )
        records += ScenarioEvidenceRecord(
            requirement = ScenarioEvidenceRequirement.FEATURE_MATCH,
            status = ScenarioEvidenceStatus.UNVERIFIED,
            source = "FUEL_01_PROVIDER_DISABLED",
            satisfied = null,
            detail = "NO_STATION_PRODUCT_EVIDENCE",
        )
        records += ScenarioEvidenceRecord(
            requirement = ScenarioEvidenceRequirement.OPEN_NOW,
            status = ScenarioEvidenceStatus.UNVERIFIED,
            source = "FUEL_01_PROVIDER_DISABLED",
            satisfied = null,
            detail = "NO_AUTHORITATIVE_OPENING_PROVIDER",
        )
        records += ScenarioEvidenceRecord(
            requirement = ScenarioEvidenceRequirement.OPEN_AT_ARRIVAL,
            status = ScenarioEvidenceStatus.UNVERIFIED,
            source = "FUEL_01_PROVIDER_DISABLED",
            satisfied = null,
            detail = "NO_AUTHORITATIVE_ARRIVAL_OPENING_PROVIDER",
        )
        records += ScenarioEvidenceRecord(
            requirement = ScenarioEvidenceRequirement.DRIVING_ETA,
            status = ScenarioEvidenceStatus.UNVERIFIED,
            source = "FUEL_01_ROUTING_DISABLED",
            satisfied = null,
            detail = "NO_FUEL_CANDIDATE_ROUTING_IN_FUEL_01",
        )

        val normalizedScenario = scenario.copy(
            evidenceRequired = requiredEvidence,
        )

        return ScenarioEvidenceBroker.assess(
            scenario = normalizedScenario,
            adapter = ScenarioAdapter.FUEL,
            realPlaceVerified = false,
            drivingEtaVerified = false,
            featureMatchVerified = false,
            accessPolicyVerified = false,
            openNowVerified = false,
            qualityVerified = false,
            providerRecords = records,
        )
    }
}
