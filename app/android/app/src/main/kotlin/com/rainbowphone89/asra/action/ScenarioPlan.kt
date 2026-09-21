package com.rainbowphone89.asra.action

enum class ScenarioAccessPolicy {
    ANY,
    CUSTOMER_ACCESS,
    PUBLIC_PERMISSION_FREE,
}

enum class ScenarioEvidenceRequirement {
    REAL_PLACE,
    ACCESS_POLICY,
    OPEN_NOW,
    FEATURE_MATCH,
    DRIVING_ETA,
    QUALITY,
}

enum class ScenarioRanking {
    DRIVING_ETA,
    QUALITY,
    DISTANCE,
}

data class ScenarioPlan(
    val goal: String,
    val need: String,
    val placeQuery: String?,
    val features: List<String>,
    val accessPolicy: ScenarioAccessPolicy,
    val openNowRequired: Boolean,
    val nearCurrentLocation: Boolean,
    val evidenceRequired: Set<ScenarioEvidenceRequirement>,
    val ranking: List<ScenarioRanking>,
)

enum class ScenarioAdapter {
    PUBLIC_RESTROOM,
    GENERIC_PLACE_SEARCH,
}

data class ScenarioExecutionPlan(
    val adapter: ScenarioAdapter?,
    val locallyVerifiableEvidence: Set<ScenarioEvidenceRequirement>,
    val missingEvidence: Set<ScenarioEvidenceRequirement>,
) {
    val executable: Boolean
        get() = adapter != null && missingEvidence.isEmpty()
}

object ScenarioExecutionPlanner {
    private val publicRestroomCapabilities = setOf(
        ScenarioEvidenceRequirement.REAL_PLACE,
        ScenarioEvidenceRequirement.FEATURE_MATCH,
        ScenarioEvidenceRequirement.DRIVING_ETA,
    )

    private val genericPlaceCapabilities = setOf(
        ScenarioEvidenceRequirement.REAL_PLACE,
        ScenarioEvidenceRequirement.DRIVING_ETA,
    )

    fun plan(scenario: ScenarioPlan): ScenarioExecutionPlan {
        val normalizedFeatures = scenario.features
            .map { it.lowercase().replace(" ", "_") }
            .toSet()

        val adapter = when {
            scenario.accessPolicy == ScenarioAccessPolicy.PUBLIC_PERMISSION_FREE &&
                normalizedFeatures.any { it in setOf("toilet", "restroom", "public_toilet") } ->
                ScenarioAdapter.PUBLIC_RESTROOM

            !scenario.placeQuery.isNullOrBlank() ->
                ScenarioAdapter.GENERIC_PLACE_SEARCH

            else -> null
        }

        val capabilities = when (adapter) {
            ScenarioAdapter.PUBLIC_RESTROOM -> publicRestroomCapabilities
            ScenarioAdapter.GENERIC_PLACE_SEARCH -> genericPlaceCapabilities
            null -> emptySet()
        }

        val missing = scenario.evidenceRequired - capabilities

        return ScenarioExecutionPlan(
            adapter = adapter,
            locallyVerifiableEvidence = capabilities,
            missingEvidence = missing,
        )
    }
}
