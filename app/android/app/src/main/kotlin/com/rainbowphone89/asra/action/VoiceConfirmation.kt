package com.rainbowphone89.asra.action

enum class VoiceConfirmationDecision {
    CONFIRM,
    CANCEL,
    UNKNOWN,
}

object LocalVoiceConfirmationParser {
    private val confirmPhrases = setOf(
        "네",
        "예",
        "응",
        "어",
        "맞아",
        "그래",
        "좋아",
        "가자",
        "시작",
        "시작해",
        "진행해",
        "안내해줘",
        "안내해주세요",
        "네안내해줘",
        "네안내해주세요",
        "출발해",
        "거기로가자",
        "그곳으로가자",
        "그걸로",
        "그걸로가자",
    )

    private val cancelPhrases = setOf(
        "아니",
        "아니야",
        "취소",
        "취소해",
        "그만",
        "다시",
        "다시찾아",
        "다른곳",
        "다른데",
    )

    fun parse(transcript: String): VoiceConfirmationDecision {
        val normalized = transcript
            .trim()
            .lowercase()
            .replace(Regex("""\s+"""), "")
            .trimEnd('.', ',', '!', '?', '~')

        return when (normalized) {
            in confirmPhrases -> VoiceConfirmationDecision.CONFIRM
            in cancelPhrases -> VoiceConfirmationDecision.CANCEL
            else -> VoiceConfirmationDecision.UNKNOWN
        }
    }
}
