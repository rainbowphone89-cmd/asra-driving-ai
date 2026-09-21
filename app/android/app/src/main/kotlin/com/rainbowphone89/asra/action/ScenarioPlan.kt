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
    OPEN_AT_ARRIVAL,
    FEATURE_MATCH,
    DRIVING_ETA,
    RANGE_INPUT,
    REACHABILITY,
    PRICE,
    DETOUR,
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
    FUEL,
    GENERIC_PLACE_SEARCH,
}

data class ScenarioExecutionPlan(
    val adapter: ScenarioAdapter?,
    val requiredEvidence: Set<ScenarioEvidenceRequirement>,
)

object ScenarioExecutionPlanner {
    val FUEL_REQUIRED_FLOOR: Set<ScenarioEvidenceRequirement> = setOf(
        ScenarioEvidenceRequirement.REAL_PLACE,
        ScenarioEvidenceRequirement.FEATURE_MATCH,
        ScenarioEvidenceRequirement.RANGE_INPUT,
        ScenarioEvidenceRequirement.OPEN_NOW,
        ScenarioEvidenceRequirement.OPEN_AT_ARRIVAL,
        ScenarioEvidenceRequirement.DRIVING_ETA,
        ScenarioEvidenceRequirement.REACHABILITY,
    )

    fun plan(scenario: ScenarioPlan): ScenarioExecutionPlan {
        val normalizedNeed = scenario.need
            .trim()
            .lowercase()
            .replace(" ", "_")
        val normalizedFeatures = scenario.features
            .map { it.lowercase().replace(" ", "_") }
            .toSet()

        val adapter = when {
            normalizedNeed == "fuel" ||
                normalizedFeatures.any {
                    it in setOf("fuel", "refuel", "gas_station", "fuel_station")
                } ->
                ScenarioAdapter.FUEL

            scenario.accessPolicy == ScenarioAccessPolicy.PUBLIC_PERMISSION_FREE &&
                normalizedFeatures.any { it in setOf("toilet", "restroom", "public_toilet") } ->
                ScenarioAdapter.PUBLIC_RESTROOM

            !scenario.placeQuery.isNullOrBlank() ->
                ScenarioAdapter.GENERIC_PLACE_SEARCH

            else -> null
        }

        val requiredEvidence =
            if (adapter == ScenarioAdapter.FUEL) {
                scenario.evidenceRequired + FUEL_REQUIRED_FLOOR
            } else {
                scenario.evidenceRequired
            }

        return ScenarioExecutionPlan(
            adapter = adapter,
            requiredEvidence = requiredEvidence,
        )
    }
}
