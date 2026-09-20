package com.rainbowphone89.asra.action

enum class VoiceActionType {
    NAVIGATE_TO,
}

data class VoiceAction(
    val schemaVersion: String = "1.0",
    val type: VoiceActionType,
    val destinationQuery: String,
    val rawTranscript: String,
)

object LocalVoiceActionParser {
    private val navigateSuffix = Regex(
        """\s*(?:으로|로|까지)?\s*(?:가자|가줘|가 줘|가주세요|가 주세요|안내해줘|안내해 줘|안내해주세요|안내해 주세요|길안내해줘|길 안내해줘|길안내해 줘|길 안내해 줘|길안내해주세요|길 안내해주세요)\s*[.!?~]*$"""
    )

    fun parse(transcript: String): VoiceAction? {
        val normalized = transcript
            .trim()
            .replace(Regex("""\s+"""), " ")

        if (normalized.isEmpty()) return null

        val destination = navigateSuffix
            .replace(normalized, "")
            .trim()
            .trimEnd(',', '.', '!', '?', '~')

        if (destination.isEmpty() || destination == normalized) return null

        return VoiceAction(
            type = VoiceActionType.NAVIGATE_TO,
            destinationQuery = destination,
            rawTranscript = transcript.trim(),
        )
    }
}
