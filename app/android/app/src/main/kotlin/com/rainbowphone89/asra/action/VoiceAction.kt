package com.rainbowphone89.asra.action

enum class VoiceActionType {
    NAVIGATE_TO,
    RESOLVE_SCENARIO,
}

data class VoiceAction(
    val schemaVersion: String = "1.3",
    val type: VoiceActionType,
    val destinationQuery: String,
    val localityHint: String? = null,
    val scenarioPlan: ScenarioPlan? = null,
    val rawTranscript: String,
    val interpreterSource: String = "LOCAL_DETERMINISTIC",
    val interpreterModel: String? = null,
    val interpreterEscalated: Boolean = false,
    val interpreterTotalTokens: Int? = null,
)

object LocalVoiceActionParser {
    private val navigateSuffix = Regex(
        """\s*(?:으로|로|까지)?\s*(?:가자|가줘|가 줘|가주세요|가 주세요|안내해줘|안내해 줘|안내해주세요|안내해 주세요|길안내해줘|길 안내해줘|길안내해 줘|길 안내해 줘|길안내해주세요|길 안내해주세요)\s*[.!?~]*$"""
    )

    private val leadingFillers = Regex(
        """^(?:(?:음+|어+|응+|그|저기|있잖아|그러니까|그니까|뭐랄까)(?:[\s,.!?~…]+|$))+"""
    )

    private val localityQualifiedDestination = Regex(
        """^(.+?)(?:에|에서|쪽에|근처에)\s*있는\s+(.+)$"""
    )

    fun parse(transcript: String): VoiceAction? {
        val normalized = transcript
            .trim()
            .replace(Regex("""\s+"""), " ")

        if (normalized.isEmpty()) return null

        val commandText = leadingFillers
            .replace(normalized, "")
            .trim()

        if (commandText.isEmpty()) return null

        val rawDestination = navigateSuffix
            .replace(commandText, "")
            .trim()
            .trimEnd(',', '.', '!', '?', '~', '…')

        if (rawDestination.isEmpty() || rawDestination == commandText) return null

        val qualified = localityQualifiedDestination.matchEntire(rawDestination)
        val localityHint = qualified
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        val destination = qualified
            ?.groupValues
            ?.getOrNull(2)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: rawDestination

        return VoiceAction(
            type = VoiceActionType.NAVIGATE_TO,
            destinationQuery = destination,
            localityHint = localityHint,
            rawTranscript = transcript.trim(),
        )
    }
}
