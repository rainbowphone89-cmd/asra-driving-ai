package com.rainbowphone89.asra.action

/**
 * Dormant, SDK-free bookkeeping for a future process-wide legacy factory boundary.
 * No production caller closes admission or consumes its reservation in this build.
 * A terminal callback in this model is explicit test evidence, not an SDK completion contract.
 */
internal class AppWideFactoryAdmission private constructor() {
    enum class State { LEGACY_ALLOWED, CLOSING, QUIESCENT_RESERVED, CLOSED_UNAVAILABLE }
    enum class RootKind { G4_CHAIN, ORDINARY_LAUNCH }
    enum class StepStage {
        G4_AROUND_SEARCH, G4_FIRST_FACTORY, G4_BASELINE_ROUTE,
        G4_SECOND_FACTORY, G4_FINAL_DIAGNOSTIC,
        ORDINARY_WORKER, ORDINARY_ROUTE, ORDINARY_GUIDANCE_EFFECT,
    }
    enum class CallPhase { ENTERING, IN_FLIGHT, RETURNED, CALLBACK_CLAIMED, HANDLER_FINISHED, UNCERTAIN }
    enum class InvalidationReason { HOST_INVALIDATED, EXPERIMENT_FINISHED, EXPERIMENT_FAILED, LINEAGE_INVALIDATED }

    class LegacyRoot private constructor(private val process: Any, private val epoch: Any, val kind: RootKind) {
        companion object { internal fun new(process: Any, epoch: Any, kind: RootKind) = LegacyRoot(process, epoch, kind) }
    }
    class WorkStep private constructor(private val process: Any, private val epoch: Any, val stage: StepStage) {
        companion object { internal fun new(process: Any, epoch: Any, stage: StepStage) = WorkStep(process, epoch, stage) }
    }
    class CallRecord private constructor(private val process: Any, private val epoch: Any, val kind: StepStage) {
        companion object { internal fun new(process: Any, epoch: Any, kind: StepStage) = CallRecord(process, epoch, kind) }
    }
    class Exclusion private constructor(private val process: Any, private val epoch: Any) {
        companion object { internal fun new(process: Any, epoch: Any) = Exclusion(process, epoch) }
    }
    class QuiescentExperimentReservation private constructor(private val process: Any, private val epoch: Any) {
        companion object { internal fun new(process: Any, epoch: Any) = QuiescentExperimentReservation(process, epoch) }
    }
    data class Diagnostic(
        val state: State, val roots: Int, val steps: Int, val calls: Int,
        val uncertain: Int, val reservationPresent: Boolean,
    )

    private class StepStatus(val root: LegacyRoot, var claimed: Boolean = false, var uncertain: Boolean = false)
    private class CallStatus(
        val root: LegacyRoot,
        var started: Boolean = false,
        var returned: Boolean = false,
        var callbackClaimed: Boolean = false,
        var handlerFinished: Boolean = false,
        var uncertain: Boolean = false,
    )

    private val lock = Any()
    private val processIdentity = Any()
    private val epoch = Any()
    private var state = State.LEGACY_ALLOWED
    private val roots = LinkedHashSet<LegacyRoot>()
    private val initializedRoots = LinkedHashSet<LegacyRoot>()
    private val steps = LinkedHashMap<WorkStep, StepStatus>()
    private val calls = LinkedHashMap<CallRecord, CallStatus>()
    private var exclusion: Exclusion? = null
    private var reservation: QuiescentExperimentReservation? = null
    private var uncertainEver = false

    /** Root admission precedes asynchronous search or worker submission. */
    fun beginLegacyRoot(kind: RootKind): LegacyRoot? = synchronized(lock) {
        if (state != State.LEGACY_ALLOWED) null else LegacyRoot.new(processIdentity, epoch, kind).also(roots::add)
    }

    /** Registers the first obligation before its submission escapes. */
    fun registerInitialStep(root: LegacyRoot, stage: StepStage): WorkStep? = synchronized(lock) {
        if (state != State.LEGACY_ALLOWED || root !in roots || root in initializedRoots ||
            steps.values.any { it.root === root } ||
            calls.values.any { it.root === root } || stage != initialStage(root.kind)
        ) null else addStep(root, stage).also { initializedRoots.add(root) }
    }

    fun claimStep(step: WorkStep): Boolean = synchronized(lock) {
        val status = steps[step]
        if (status == null || status.claimed || status.uncertain) false
        else { status.claimed = true; true }
    }

    /** The submitter has proof that the registered work never escaped. */
    fun retireUnsubmitted(step: WorkStep): Boolean = synchronized(lock) {
        val status = steps[step]
        if (status == null || status.claimed || status.uncertain) false
        else { steps.remove(step); true }
    }

    /** Registers all successor obligations in the same lock before removing the parent. */
    fun finishStep(step: WorkStep, children: List<StepStage> = emptyList()): List<WorkStep>? = synchronized(lock) {
        val status = steps[step]
        if (status == null || !status.claimed || status.uncertain ||
            children.any { it !in allowedChildren(step.stage) } || children.distinct().size != children.size
        ) null else {
            val newSteps = children.map { addStep(status.root, it) }
            steps.remove(step)
            newSteps
        }
    }

    /** The entry commitment linearizes here, directly before a future lexical SDK expression. */
    fun commitLegacyEntry(root: LegacyRoot, step: WorkStep, kind: StepStage): CallRecord? = synchronized(lock) {
        val status = steps[step]
        if (state != State.LEGACY_ALLOWED || root !in roots || status == null || status.root !== root ||
            status.claimed != true || status.uncertain || kind != step.stage ||
            kind !in factoryStages(root.kind)
        ) null else {
            val call = CallRecord.new(processIdentity, epoch, kind)
            calls[call] = CallStatus(root)
            steps.remove(step)
            call
        }
    }

    /** No external invocation or callback runs under the coordinator lock. */
    fun recordInvocationStarted(call: CallRecord): Boolean = synchronized(lock) {
        val status = calls[call]
        if (status == null || status.started || status.uncertain) false
        else { status.started = true; true }
    }

    fun recordInvocationReturn(call: CallRecord): Boolean = synchronized(lock) {
        val status = calls[call]
        if (status == null || !status.started || status.returned || status.uncertain) false
        else { status.returned = true; settleIfComplete(call, status); true }
    }

    fun claimTerminalCallback(call: CallRecord): Boolean = synchronized(lock) {
        val status = calls[call]
        if (status == null || !status.started || status.callbackClaimed || status.uncertain) false
        else { status.callbackClaimed = true; true }
    }

    /** A synchronous callback may finish before invocation return; its call still blocks. */
    fun finishCallback(call: CallRecord, children: List<StepStage> = emptyList()): List<WorkStep>? = synchronized(lock) {
        val status = calls[call]
        if (status == null || !status.callbackClaimed || status.handlerFinished || status.uncertain ||
            children.any { it !in allowedChildren(call.kind) } || children.distinct().size != children.size
        ) null else {
            val newSteps = children.map { addStep(status.root, it) }
            status.handlerFinished = true
            settleIfComplete(call, status)
            newSteps
        }
    }

    fun callPhase(call: CallRecord): CallPhase? = synchronized(lock) {
        calls[call]?.let {
            when {
                it.uncertain -> CallPhase.UNCERTAIN
                it.handlerFinished -> CallPhase.HANDLER_FINISHED
                it.callbackClaimed -> CallPhase.CALLBACK_CLAIMED
                it.returned -> CallPhase.RETURNED
                it.started -> CallPhase.IN_FLIGHT
                else -> CallPhase.ENTERING
            }
        }
    }

    /** Ambiguous escape/throw is permanent for this process session. */
    fun markUncertain(step: WorkStep): Boolean = synchronized(lock) {
        val status = steps[step]
        if (status == null || status.uncertain) false
        else { status.uncertain = true; uncertainEver = true; true }
    }
    fun markUncertain(call: CallRecord): Boolean = synchronized(lock) {
        val status = calls[call]
        if (status == null || status.uncertain) false
        else { status.uncertain = true; uncertainEver = true; true }
    }

    fun finishRoot(root: LegacyRoot): Boolean = synchronized(lock) {
        if (root !in roots || steps.values.any { it.root === root } || calls.values.any { it.root === root }) false
        else { initializedRoots.remove(root); roots.remove(root) }
    }

    /** One-shot close. Its identity never mints another close/reservation. */
    fun beginExclusion(): Exclusion? = synchronized(lock) {
        if (state != State.LEGACY_ALLOWED) null else {
            state = State.CLOSING
            Exclusion.new(processIdentity, epoch).also { exclusion = it }
        }
    }

    /** Same-lock zero-obligation check and single reservation publication. */
    fun tryReserve(exact: Exclusion): QuiescentExperimentReservation? = synchronized(lock) {
        if (state != State.CLOSING || exclusion !== exact || uncertainEver ||
            roots.isNotEmpty() || steps.isNotEmpty() || calls.isNotEmpty()
        ) null else {
            state = State.QUIESCENT_RESERVED
            QuiescentExperimentReservation.new(processIdentity, epoch).also { reservation = it }
        }
    }

    fun invalidateReservation(exact: QuiescentExperimentReservation, reason: InvalidationReason): Boolean = synchronized(lock) {
        // The fixed reason is diagnostic only; it cannot influence admission.
        if (state != State.QUIESCENT_RESERVED || reservation !== exact) false
        else { reservation = null; state = State.CLOSED_UNAVAILABLE; true }
    }

    fun inspect(): Diagnostic = synchronized(lock) {
        Diagnostic(state, roots.size, steps.size, calls.size,
            steps.values.count { it.uncertain } + calls.values.count { it.uncertain },
            reservation != null)
    }

    private fun addStep(root: LegacyRoot, stage: StepStage): WorkStep =
        WorkStep.new(processIdentity, epoch, stage).also { steps[it] = StepStatus(root) }

    private fun settleIfComplete(call: CallRecord, status: CallStatus) {
        if (status.returned && status.callbackClaimed && status.handlerFinished && !status.uncertain) calls.remove(call)
    }

    private fun initialStage(kind: RootKind) = when (kind) {
        RootKind.G4_CHAIN -> StepStage.G4_AROUND_SEARCH
        RootKind.ORDINARY_LAUNCH -> StepStage.ORDINARY_WORKER
    }

    private fun factoryStages(kind: RootKind) = when (kind) {
        RootKind.G4_CHAIN -> setOf(StepStage.G4_FIRST_FACTORY, StepStage.G4_SECOND_FACTORY)
        RootKind.ORDINARY_LAUNCH -> setOf(StepStage.ORDINARY_WORKER)
    }

    private fun allowedChildren(stage: StepStage): Set<StepStage> = when (stage) {
        StepStage.G4_AROUND_SEARCH -> setOf(StepStage.G4_FIRST_FACTORY)
        StepStage.G4_FIRST_FACTORY -> setOf(StepStage.G4_BASELINE_ROUTE)
        StepStage.G4_BASELINE_ROUTE -> setOf(StepStage.G4_SECOND_FACTORY)
        StepStage.G4_SECOND_FACTORY -> setOf(StepStage.G4_FINAL_DIAGNOSTIC)
        StepStage.ORDINARY_WORKER -> setOf(StepStage.ORDINARY_ROUTE)
        StepStage.ORDINARY_ROUTE -> setOf(StepStage.ORDINARY_GUIDANCE_EFFECT)
        StepStage.G4_FINAL_DIAGNOSTIC, StepStage.ORDINARY_GUIDANCE_EFFECT -> emptySet()
    }

    companion object {
        private val dormantProcess by lazy { AppWideFactoryAdmission() }
        fun dormantProduction(): AppWideFactoryAdmission = dormantProcess
        fun isolatedTest(): AppWideFactoryAdmission = AppWideFactoryAdmission()
    }
}
