package com.rainbowphone89.asra.action

data class VoiceActionValidation(
    val valid: Boolean,
    val reason: String? = null,
)

object VoiceActionValidator {
    private val ambiguousQueries = setOf(
        "거기",
        "저기",
        "여기",
        "아무데나",
        "아무 곳",
        "근처",
    )

    fun validate(action: VoiceAction): VoiceActionValidation =
        when (action.type) {
            VoiceActionType.NAVIGATE_TO -> validateNavigation(action)
            VoiceActionType.RESOLVE_SCENARIO -> validateScenario(action)
        }

    private fun validateNavigation(action: VoiceAction): VoiceActionValidation {
        val query = action.destinationQuery.trim()

        if (action.scenarioPlan != null) {
            return VoiceActionValidation(false, "직접 길안내 Action에는 시나리오 계획이 포함될 수 없습니다.")
        }

        if (query.length < 2) {
            return VoiceActionValidation(false, "목적지가 너무 짧거나 불명확합니다.")
        }

        if (query.length > 80) {
            return VoiceActionValidation(false, "목적지 표현이 너무 깁니다.")
        }

        if (query in ambiguousQueries) {
            return VoiceActionValidation(false, "목적지를 특정할 수 없습니다.")
        }

        return VoiceActionValidation(true)
    }

    private fun validateScenario(action: VoiceAction): VoiceActionValidation {
        val scenario = action.scenarioPlan
            ?: return VoiceActionValidation(false, "시나리오 계획이 없습니다.")

        if (scenario.need.isBlank() || scenario.need.length > 80) {
            return VoiceActionValidation(false, "시나리오 need가 비어 있거나 너무 깁니다.")
        }

        if (scenario.features.size > 8 || scenario.features.any { it.isBlank() || it.length > 40 }) {
            return VoiceActionValidation(false, "시나리오 feature 계약을 위반했습니다.")
        }

        if (scenario.placeQuery?.length?.let { it > 80 } == true) {
            return VoiceActionValidation(false, "장소 검색어가 너무 깁니다.")
        }

        if (scenario.evidenceRequired.isEmpty()) {
            return VoiceActionValidation(false, "시나리오에 필요한 근거가 정의되지 않았습니다.")
        }

        if (ScenarioEvidenceRequirement.REAL_PLACE !in scenario.evidenceRequired) {
            return VoiceActionValidation(false, "실제 장소 존재 확인이 필수입니다.")
        }

        if (ScenarioEvidenceRequirement.DRIVING_ETA !in scenario.evidenceRequired) {
            return VoiceActionValidation(false, "실제 운전 ETA 확인이 필수입니다.")
        }

        if (!scenario.nearCurrentLocation) {
            return VoiceActionValidation(false, "현재 Phase5 시나리오는 현재 위치 기반 요청만 실행합니다.")
        }

        return VoiceActionValidation(true)
    }
}
