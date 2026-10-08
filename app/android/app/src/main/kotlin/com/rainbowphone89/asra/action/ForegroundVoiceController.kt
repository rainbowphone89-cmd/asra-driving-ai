package com.rainbowphone89.asra.action

/** Foreground orchestration only. Readiness/confirmation authority stays in the Activity's
 * canonical action and MvpVoiceNavigationSession. Tokens fence queued callbacks, not SDK access. */
class ForegroundVoiceController {
    enum class State {
        DISABLED, WAITING_PERMISSIONS, PREPARING_MAP, WAKE_LISTENING,
        COMMAND_LISTENING, INTERPRETING, WAITING_CONFIRMATION,
        CONFIRMATION_LISTENING, GUIDANCE_ACTIVE, SUSPENDED_FOR_NAV_VOICE,
    }
    enum class Mode { WAKE, COMMAND, CONFIRMATION }
    class Session internal constructor(val generation: Any, val mode: Mode)
    class Turn internal constructor(val generation: Any)
    class Audio internal constructor(val generation: Any, val next: Mode?)
    sealed class Utterance {
        object Ignore : Utterance()
        object AcknowledgeWake : Utterance()
        data class Command(val text: String) : Utterance()
        data class Confirmation(val hypotheses: List<String>) : Utterance()
    }

    var state = State.DISABLED
        private set
    @Volatile var generation: Any? = null
        private set
    var session: Session? = null
        private set
    @Volatile var turn: Turn? = null
        private set
    var audio: Audio? = null
        private set
    var permissionRequestPending = false
        private set
    private var permissionAsked = false
    private var bootstrapClaimed = false
    private var nextMode: Mode? = null
    private var errors = 0

    /** Called once by the actual accepted onResume tail. No synthetic lifecycle. */
    fun resumed(): Any {
        suspend()
        return Any().also {
            generation = it
            bootstrapClaimed = false
            state = if (permissionRequestPending) State.WAITING_PERMISSIONS else State.PREPARING_MAP
        }
    }

    fun suspend() {
        generation = null
        session = null
        turn = null
        audio = null
        nextMode = null
        errors = 0
        state = State.DISABLED
        // An Android permission request may settle after its pause/resume pair.
    }

    fun waitingPermissions() { if (generation != null) state = State.WAITING_PERMISSIONS }
    fun claimPermissionRequest(): Boolean {
        waitingPermissions()
        if (generation == null || permissionAsked || permissionRequestPending) return false
        permissionAsked = true
        permissionRequestPending = true
        return true
    }
    fun permissionSettled() { permissionRequestPending = false }
    fun retryPermissionSetup() { if (!permissionRequestPending) permissionAsked = false }

    fun claimBootstrap(): Boolean {
        if (generation == null || permissionRequestPending || bootstrapClaimed) return false
        bootstrapClaimed = true
        state = State.PREPARING_MAP
        return true
    }

    fun mapReady(guidance: Boolean) {
        if (generation == null || permissionRequestPending || state == State.SUSPENDED_FOR_NAV_VOICE) return
        if (state == State.PREPARING_MAP || state == State.WAITING_PERMISSIONS) {
            state = if (guidance) State.GUIDANCE_ACTIVE else State.WAKE_LISTENING
            nextMode = Mode.WAKE
        }
    }

    fun claimListening(canonicalReady: Boolean, navigationSpeaking: Boolean): Session? {
        val original = generation ?: return null
        val mode = nextMode ?: return null
        if (!canonicalReady || navigationSpeaking || permissionRequestPending || session != null || audio != null ||
            state == State.DISABLED || state == State.SUSPENDED_FOR_NAV_VOICE) return null
        nextMode = null
        state = when (mode) {
            Mode.WAKE -> State.WAKE_LISTENING
            Mode.COMMAND -> State.COMMAND_LISTENING
            Mode.CONFIRMATION -> State.CONFIRMATION_LISTENING
        }
        return Session(original, mode).also { session = it }
    }
    fun owns(value: Session): Boolean = session === value && generation === value.generation
    fun current(value: Turn): Boolean = turn === value && generation === value.generation

    fun recognize(value: Session, hypotheses: List<String>): Utterance {
        if (!owns(value)) return Utterance.Ignore
        session = null
        errors = 0
        val text = hypotheses.firstOrNull().orEmpty().trim()
        if (text.isEmpty()) { idle(); return Utterance.Ignore }
        return when (value.mode) {
            Mode.WAKE -> {
                val command = stripWakePrefix(text)
                if (command == null) { idle(); Utterance.Ignore }
                else {
                    turn = Turn(value.generation)
                    if (command.isEmpty()) {
                        state = State.COMMAND_LISTENING
                        Utterance.AcknowledgeWake
                    } else {
                        state = State.INTERPRETING
                        Utterance.Command(command)
                    }
                }
            }
            Mode.COMMAND -> {
                if (turn == null) turn = Turn(value.generation)
                state = State.INTERPRETING
                Utterance.Command(text)
            }
            Mode.CONFIRMATION -> {
                state = State.WAITING_CONFIRMATION
                Utterance.Confirmation(hypotheses)
            }
        }
    }

    fun recognitionError(value: Session, transient: Boolean): Boolean {
        if (!owns(value)) return false
        session = null
        errors++
        if ((!transient && errors >= 3) || (value.mode != Mode.WAKE && errors >= 3)) {
            stopVoice()
            return false
        }
        nextMode = value.mode
        return true
    }

    fun prompt(next: Mode?): Audio? {
        val original = generation ?: return null
        if (state == State.SUSPENDED_FOR_NAV_VOICE) return null
        session = null
        nextMode = null
        state = if (next == Mode.CONFIRMATION) State.WAITING_CONFIRMATION else State.COMMAND_LISTENING
        return Audio(original, next).also { audio = it }
    }
    fun finishPrompt(value: Audio): Boolean {
        if (audio !== value || generation !== value.generation) return false
        audio = null
        nextMode = value.next
        if (value.next == Mode.WAKE) idle()
        return true
    }

    fun manual(mode: Mode): Boolean {
        if (generation == null || state == State.INTERPRETING || state == State.SUSPENDED_FOR_NAV_VOICE) return false
        session = null
        audio = null
        nextMode = mode
        if (mode == Mode.COMMAND) turn = Turn(requireNotNull(generation))
        state = if (mode == Mode.CONFIRMATION) State.WAITING_CONFIRMATION else State.COMMAND_LISTENING
        errors = 0
        return true
    }
    fun interpretingConfirmation() { if (generation != null) { state = State.INTERPRETING; nextMode = null } }
    fun guidanceStarted() { if (generation != null) { idle(); state = State.GUIDANCE_ACTIVE } }
    fun idle() {
        if (generation == null || state == State.SUSPENDED_FOR_NAV_VOICE) return
        session = null
        turn = null
        audio = null
        nextMode = Mode.WAKE
        state = State.WAKE_LISTENING
    }
    fun stopVoice() {
        session = null; turn = null; audio = null; nextMode = null
        state = State.DISABLED
    }
    fun navigationStarted() {
        if (generation == null) return
        session = null; turn = null; audio = null; nextMode = null
        state = State.SUSPENDED_FOR_NAV_VOICE
    }
    fun navigationFinished(guidance: Boolean) {
        if (generation == null || state != State.SUSPENDED_FOR_NAV_VOICE) return
        state = if (guidance) State.GUIDANCE_ACTIVE else State.WAKE_LISTENING
        nextMode = Mode.WAKE
    }

    companion object {
        private val wake = Regex("^아스라\\s*야(?=\\s|$|[,!?。])")
        fun stripWakePrefix(text: String): String? {
            val normalized = text.trim()
            val match = wake.find(normalized) ?: return null
            return normalized.substring(match.range.last + 1).trimStart(' ', '\t', '\n', ',', '!', '?', '。').trim()
        }
    }
}
