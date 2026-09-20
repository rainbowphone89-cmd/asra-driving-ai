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

    fun validate(action: VoiceAction): VoiceActionValidation {
        val query = action.destinationQuery.trim()

        return when (action.type) {
            VoiceActionType.FIND_TOILET -> {
                if (query == "화장실") {
                    VoiceActionValidation(true)
                } else {
                    VoiceActionValidation(false, "화장실 시나리오 파라미터가 올바르지 않습니다.")
                }
            }

            VoiceActionType.NAVIGATE_TO -> {
                if (query.length < 2) {
                    return VoiceActionValidation(false, "목적지가 너무 짧거나 불명확합니다.")
                }

                if (query.length > 80) {
                    return VoiceActionValidation(false, "목적지 표현이 너무 깁니다.")
                }

                if (query in ambiguousQueries) {
                    return VoiceActionValidation(false, "목적지를 특정할 수 없습니다.")
                }

                VoiceActionValidation(true)
            }
        }
    }
}
