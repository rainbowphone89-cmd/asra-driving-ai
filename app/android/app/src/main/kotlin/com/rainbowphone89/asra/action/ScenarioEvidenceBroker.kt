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
)

data class ScenarioEvidenceBundle(
    val required: Set<ScenarioEvidenceRequirement>,
    val records: List<ScenarioEvidenceRecord>,
) {
    val verified: Set<ScenarioEvidenceRequirement>
        get() = records
            .filter { it.status == ScenarioEvidenceStatus.VERIFIED }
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
    ): ScenarioEvidenceBundle {
        val now = System.currentTimeMillis()

        val records = scenario.evidenceRequired.map { requirement ->
            val verified = when (requirement) {
                ScenarioEvidenceRequirement.REAL_PLACE -> realPlaceVerified
                ScenarioEvidenceRequirement.DRIVING_ETA -> drivingEtaVerified
                ScenarioEvidenceRequirement.FEATURE_MATCH -> featureMatchVerified
                ScenarioEvidenceRequirement.ACCESS_POLICY -> accessPolicyVerified
                ScenarioEvidenceRequirement.OPEN_NOW -> openNowVerified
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
            )
        }

        return ScenarioEvidenceBundle(
            required = scenario.evidenceRequired,
            records = records,
        )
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
            ScenarioEvidenceRequirement.QUALITY -> "QUALITY_EVIDENCE_PROVIDER"
        }
    }
}
