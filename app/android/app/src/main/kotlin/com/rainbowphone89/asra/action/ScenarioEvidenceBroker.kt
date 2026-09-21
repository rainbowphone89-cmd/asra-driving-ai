package com.rainbowphone89.asra.action

enum class ScenarioEvidenceStatus {
    VERIFIED,
    UNVERIFIED,
    STALE,
    CONFLICT,
}

data class ScenarioEvidenceRecord(
    val requirement: ScenarioEvidenceRequirement,
    val status: ScenarioEvidenceStatus,
    val source: String,
    val observedAtEpochMillis: Long? = null,
    val satisfied: Boolean? = null,
    val detail: String? = null,
)

data class ScenarioEvidenceBundle(
    val required: Set<ScenarioEvidenceRequirement>,
    val records: List<ScenarioEvidenceRecord>,
) {
    val verified: Set<ScenarioEvidenceRequirement>
        get() = records
            .filter {
                it.status == ScenarioEvidenceStatus.VERIFIED &&
                    it.satisfied == true
            }
            .map { it.requirement }
            .toSet()

    val unsatisfied: Set<ScenarioEvidenceRequirement>
        get() = records
            .filter {
                it.status == ScenarioEvidenceStatus.VERIFIED &&
                    it.satisfied == false
            }
            .map { it.requirement }
            .toSet()

    val missingRequired: Set<ScenarioEvidenceRequirement>
        get() = required - verified

    val executable: Boolean
        get() = missingRequired.isEmpty()
}

object ScenarioEvidenceBroker {
    fun assess(
        scenario: ScenarioPlan,
        adapter: ScenarioAdapter,
        realPlaceVerified: Boolean,
        drivingEtaVerified: Boolean,
        featureMatchVerified: Boolean = false,
        accessPolicyVerified: Boolean = false,
        openNowVerified: Boolean = false,
        qualityVerified: Boolean = false,
        providerRecords: List<ScenarioEvidenceRecord> = emptyList(),
    ): ScenarioEvidenceBundle {
        val now = System.currentTimeMillis()
        val providerByRequirement = providerRecords
            .groupBy { it.requirement }
            .mapValues { (_, records) -> selectProviderRecord(records) }

        val records = scenario.evidenceRequired.map { requirement ->
            providerByRequirement[requirement] ?: run {
                val verified = when (requirement) {
                    ScenarioEvidenceRequirement.REAL_PLACE -> realPlaceVerified
                    ScenarioEvidenceRequirement.DRIVING_ETA -> drivingEtaVerified
                    ScenarioEvidenceRequirement.FEATURE_MATCH -> featureMatchVerified
                    ScenarioEvidenceRequirement.ACCESS_POLICY -> accessPolicyVerified
                    ScenarioEvidenceRequirement.OPEN_NOW -> openNowVerified
                    ScenarioEvidenceRequirement.OPEN_AT_ARRIVAL -> false
                    ScenarioEvidenceRequirement.RANGE_INPUT -> false
                    ScenarioEvidenceRequirement.REACHABILITY -> false
                    ScenarioEvidenceRequirement.PRICE -> false
                    ScenarioEvidenceRequirement.DETOUR -> false
                    ScenarioEvidenceRequirement.QUALITY -> qualityVerified
                }

                ScenarioEvidenceRecord(
                    requirement = requirement,
                    status = if (verified) {
                        ScenarioEvidenceStatus.VERIFIED
                    } else {
                        ScenarioEvidenceStatus.UNVERIFIED
                    },
                    source = evidenceSource(
                        adapter = adapter,
                        requirement = requirement,
                        verified = verified,
                    ),
                    observedAtEpochMillis = if (verified) now else null,
                    satisfied = if (verified) true else null,
                )
            }
        }

        return ScenarioEvidenceBundle(
            required = scenario.evidenceRequired,
            records = records,
        )
    }

    private fun selectProviderRecord(
        records: List<ScenarioEvidenceRecord>,
    ): ScenarioEvidenceRecord {
        val rank = mapOf(
            ScenarioEvidenceStatus.CONFLICT to 4,
            ScenarioEvidenceStatus.STALE to 3,
            ScenarioEvidenceStatus.VERIFIED to 2,
            ScenarioEvidenceStatus.UNVERIFIED to 1,
        )

        return records.maxWithOrNull(
            compareBy<ScenarioEvidenceRecord> { rank[it.status] ?: 0 }
                .thenBy { it.observedAtEpochMillis ?: Long.MIN_VALUE },
        ) ?: error("Provider evidence record list is empty.")
    }

    private fun evidenceSource(
        adapter: ScenarioAdapter,
        requirement: ScenarioEvidenceRequirement,
        verified: Boolean,
    ): String {
        if (!verified) return "NONE"

        return when (requirement) {
            ScenarioEvidenceRequirement.REAL_PLACE -> "KAKAO_LOCAL"
            ScenarioEvidenceRequirement.DRIVING_ETA -> "KAKAO_MOBILITY_ETA"
            ScenarioEvidenceRequirement.FEATURE_MATCH ->
                if (adapter == ScenarioAdapter.PUBLIC_RESTROOM) {
                    "ASRA_PUBLIC_RESTROOM_FILTER"
                } else {
                    "GENERIC_PROVIDER_MATCH"
                }

            ScenarioEvidenceRequirement.ACCESS_POLICY -> "ACCESS_EVIDENCE_PROVIDER"
            ScenarioEvidenceRequirement.OPEN_NOW -> "OPEN_NOW_EVIDENCE_PROVIDER"
            ScenarioEvidenceRequirement.OPEN_AT_ARRIVAL -> "OPEN_AT_ARRIVAL_EVIDENCE_PROVIDER"
            ScenarioEvidenceRequirement.RANGE_INPUT -> "USER_REPORTED"
            ScenarioEvidenceRequirement.REACHABILITY -> "FUEL_REACHABILITY_POLICY"
            ScenarioEvidenceRequirement.PRICE -> "FUEL_PRICE_PROVIDER"
            ScenarioEvidenceRequirement.DETOUR -> "ROUTE_DETOUR_EVIDENCE_PROVIDER"
            ScenarioEvidenceRequirement.QUALITY -> "QUALITY_EVIDENCE_PROVIDER"
        }
    }
}
