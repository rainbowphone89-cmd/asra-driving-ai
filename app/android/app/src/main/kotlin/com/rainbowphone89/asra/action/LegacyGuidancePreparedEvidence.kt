package com.rainbowphone89.asra.action

/**
 * Dormant, SDK/Android-free custody for one prepared guidance interval. The original launch
 * owns the raw capture and the producer; a returned handle or output is never callback authority.
 * No other core, source, or user function is invoked while [lock] is held.
 */
internal class LegacyGuidancePreparedEvidence private constructor(
    val ownership: LegacyGuidanceOwnership,
    val attempt: LegacyGuidanceOwnership.Attempt,
    val mode: LegacyGuidanceOwnership.Mode,
    val rootMarker: LegacyGuidanceOwnership.Marker,
    val lineageMarker: LegacyGuidanceOwnership.Marker,
    val hostMarker: LegacyGuidanceOwnership.Marker,
    val viewMarker: LegacyGuidanceOwnership.Marker,
    val early: EarlyEvidence,
    val rawCaptureKey: RawCaptureKey,
) {
    class EarlyEvidence(
        val root: AppWideFactoryAdmission.LegacyRoot,
        val process: LegacyHostGeneration.ProcessOwner,
        val generation: LegacyHostGeneration,
        val holder: LegacySdkLineageHolder,
        val lineage: LegacySdkLineageHolder.Lineage,
        val viewIdentity: LegacyViewAttachmentIdentity,
        val viewToken: LegacyViewAttachmentIdentity.Token,
    )

    sealed class PrepareResult private constructor() {
        class Prepared(val handle: LegacyGuidancePreparedEvidence) : PrepareResult()
        object Refused : PrepareResult()
    }

    class RawCaptureKey private constructor() {
        companion object {
            internal fun issue(): RawCaptureKey = RawCaptureKey()
        }
    }

    class ClaimBinding private constructor(
        val claim: LegacyHostGeneration.LaunchClaim,
        val claimMarker: LegacyGuidanceOwnership.Marker,
    ) {
        companion object {
            internal fun of(claim: LegacyHostGeneration.LaunchClaim,
                            marker: LegacyGuidanceOwnership.Marker) = ClaimBinding(claim, marker)
        }
    }

    sealed class ClaimBindResult private constructor() {
        class Bound(val binding: ClaimBinding) : ClaimBindResult()
        object Refused : ClaimBindResult()
    }

    enum class Phase { PREPARED, READY, CLAIMED, RUNNING, TERMINAL, TRANSFERRED }
    enum class TerminalOutcome { NONE, PRE_SEAL, SEALED_CLEANUP, RESERVE_UNKNOWN }
    enum class RetireResult { RETIRED, ALREADY_TERMINAL }

    data class Diagnostic(val phase: Phase, val retired: Boolean, val claimBound: Boolean,
                          val terminalOutcome: TerminalOutcome)

    class AssemblyClaim private constructor(private val owner: LegacyGuidancePreparedEvidence) {
        internal fun belongsTo(handle: LegacyGuidancePreparedEvidence): Boolean = owner === handle

        companion object {
            internal fun of(owner: LegacyGuidancePreparedEvidence) = AssemblyClaim(owner)
        }
    }

    sealed class ClaimResult private constructor() {
        class Claimed(val claim: AssemblyClaim) : ClaimResult()
        object Refused : ClaimResult()
    }

    class PreparationView internal constructor(
        val ownership: LegacyGuidanceOwnership,
        val attempt: LegacyGuidanceOwnership.Attempt,
        val mode: LegacyGuidanceOwnership.Mode,
        val rootMarker: LegacyGuidanceOwnership.Marker,
        val lineageMarker: LegacyGuidanceOwnership.Marker,
        val hostMarker: LegacyGuidanceOwnership.Marker,
        val viewMarker: LegacyGuidanceOwnership.Marker,
        val early: EarlyEvidence,
        val rawCaptureKey: RawCaptureKey,
        val claim: ClaimBinding,
    )

    /** Invocation-local only; construction does not authenticate the raw objects. */
    class FinalCandidate internal constructor(
        val preparation: PreparationView,
        val mode: LegacyGuidanceOwnership.Mode,
        val originalHost: Any,
        val originalOwner: ActiveGuidanceObservationState,
        val rawView: Any,
        val trip: Any,
        val guidance: Any,
    )

    /** Trusted original-owner port, never stored by this core or its output. */
    interface AssemblySource {
        fun capture(expected: PreparationView, claim: ClaimBinding,
                    assemblyClaim: AssemblyClaim): FinalCandidate?
        fun matches(candidate: FinalCandidate): Boolean
        fun consumeCapture(candidate: FinalCandidate): Boolean
    }

    class AssembledEvidence private constructor(
        val binding: LegacyGuidanceFirstStartAssociation.Binding,
        val early: EarlyEvidence,
        val claim: ClaimBinding,
        val mode: LegacyGuidanceOwnership.Mode,
        val rawCaptureKey: RawCaptureKey,
    ) {
        companion object {
            internal fun of(binding: LegacyGuidanceFirstStartAssociation.Binding, early: EarlyEvidence,
                            claim: ClaimBinding, mode: LegacyGuidanceOwnership.Mode,
                            key: RawCaptureKey) = AssembledEvidence(binding, early, claim, mode, key)
        }
    }

    sealed class AssemblyResult private constructor() {
        object Refused : AssemblyResult()
        object FailedPreSeal : AssemblyResult()
        class SealedNeedsCleanup(val binding: LegacyGuidanceFirstStartAssociation.Binding) : AssemblyResult()
        class Transferred(val evidence: AssembledEvidence) : AssemblyResult()
    }

    private val lock = Any()
    private var phase = Phase.PREPARED
    private var claimBinding: ClaimBinding? = null
    private var assemblyClaim: AssemblyClaim? = null
    private var retired = false
    private var terminalOutcome = TerminalOutcome.NONE

    fun inspect(): Diagnostic = synchronized(lock) {
        Diagnostic(phase, retired, claimBinding != null, terminalOutcome)
    }

    fun bindClaim(claim: LegacyHostGeneration.LaunchClaim): ClaimBindResult {
        if (claim.hostGeneration !== early.generation || claim.root !== early.root)
            return ClaimBindResult.Refused
        val marker = ownership.marker(LegacyGuidanceOwnership.Role.LAUNCH_CLAIM)
        val binding = ClaimBinding.of(claim, marker)
        return synchronized(lock) {
            if (phase != Phase.PREPARED || retired) ClaimBindResult.Refused
            else {
                claimBinding = binding
                phase = Phase.READY
                ClaimBindResult.Bound(binding)
            }
        }
    }

    fun claimAssembly(): ClaimResult = synchronized(lock) {
        if (phase != Phase.READY || retired) ClaimResult.Refused
        else {
            val claim = AssemblyClaim.of(this)
            val result = ClaimResult.Claimed(claim)
            assemblyClaim = claim
            phase = Phase.CLAIMED
            result
        }
    }

    fun assemblyStillCurrent(claim: AssemblyClaim): Boolean = synchronized(lock) {
        claim.belongsTo(this) && assemblyClaim === claim && !retired &&
            (phase == Phase.CLAIMED || phase == Phase.RUNNING)
    }

    fun retire(): RetireResult = synchronized(lock) {
        if (retired || phase == Phase.TERMINAL || phase == Phase.TRANSFERRED)
            RetireResult.ALREADY_TERMINAL
        else {
            retired = true
            if (phase != Phase.RUNNING) {
                phase = Phase.TERMINAL
                terminalOutcome = TerminalOutcome.PRE_SEAL
            }
            RetireResult.RETIRED
        }
    }

    private fun currentRunning(claim: AssemblyClaim): Boolean = synchronized(lock) {
        phase == Phase.RUNNING && !retired && claim.belongsTo(this) && assemblyClaim === claim
    }

    private fun preSealFailure(): AssemblyResult {
        synchronized(lock) {
            phase = Phase.TERMINAL
            terminalOutcome = TerminalOutcome.PRE_SEAL
        }
        return AssemblyResult.FailedPreSeal
    }

    private fun sealedFailure(binding: LegacyGuidanceFirstStartAssociation.Binding): AssemblyResult {
        synchronized(lock) {
            phase = Phase.TERMINAL
            terminalOutcome = TerminalOutcome.SEALED_CLEANUP
        }
        // Denial only. The original assembly owner must perform actual no-entry cleanup.
        binding.epoch.revoke()
        ownership.disarm(attempt)
        return AssemblyResult.SealedNeedsCleanup(binding)
    }

    private fun matchesPreparation(candidate: FinalCandidate, bound: ClaimBinding): Boolean {
        val proposed = candidate.preparation
        val tuple = proposed.early
        val original = early
        return proposed.ownership === ownership && proposed.attempt === attempt &&
            proposed.mode == mode && candidate.mode == mode &&
            proposed.rootMarker === rootMarker && proposed.lineageMarker === lineageMarker &&
            proposed.hostMarker === hostMarker && proposed.viewMarker === viewMarker &&
            proposed.rawCaptureKey === rawCaptureKey && proposed.claim === bound &&
            bound.claim.hostGeneration === original.generation && bound.claim.root === original.root &&
            bound.claimMarker.belongsTo(ownership, LegacyGuidanceOwnership.Role.LAUNCH_CLAIM) &&
            tuple.root === original.root && tuple.process === original.process &&
            tuple.generation === original.generation && tuple.holder === original.holder &&
            tuple.lineage === original.lineage && tuple.viewIdentity === original.viewIdentity &&
            tuple.viewToken === original.viewToken &&
            matchesAttempt(ownership, attempt, mode, rootMarker, lineageMarker, hostMarker, viewMarker)
    }

    /** Every separate external step is bracketed by the local retirement decision. */
    private inline fun <T> checked(claim: AssemblyClaim, operation: () -> T): T? {
        if (!currentRunning(claim)) return null
        val value = operation()
        return if (currentRunning(claim)) value else null
    }

    private fun validate(claim: AssemblyClaim, candidate: FinalCandidate,
                         source: AssemblySource): Boolean {
        if (!currentRunning(claim) || Thread.holdsLock(candidate.originalOwner)) return false
        val bound = claimBinding ?: return false // fixed by READY before the executor can run
        val host = candidate.originalHost
        val owner = candidate.originalOwner

        fun hostCurrent(): Boolean = checked(claim) {
            early.process.effectAtDelivery(early.generation, bound.claim, early.root, host, owner)
        } == LegacyHostGeneration.Effect.CURRENT

        fun lineageCurrent(): Boolean = checked(claim) {
            early.holder.matchesCurrent(early.lineage)
        } == true

        fun viewCurrent(): Boolean = checked(claim) {
            early.viewIdentity.matchesCurrent(early.viewToken, early.generation, early.lineage)
        } == true

        fun tripBound(): Boolean = checked(claim) {
            early.process.checkBoundTrip(early.generation, bound.claim, early.root, host, owner) { exact, number ->
                exact === owner && (exact as ActiveGuidanceObservationState)
                    .isCurrentPendingLaunch(number, candidate.trip)
            }
        } == LegacyHostGeneration.Result.Applied(true)

        return hostCurrent() && lineageCurrent() && viewCurrent() && tripBound() &&
            checked(claim) { source.matches(candidate) } == true &&
            hostCurrent() && lineageCurrent() && viewCurrent() && tripBound() &&
            currentRunning(claim)
    }

    fun assemble(claim: AssemblyClaim, source: AssemblySource): AssemblyResult {
        val admitted = synchronized(lock) {
            if (phase != Phase.CLAIMED || retired || assemblyClaim !== claim || !claim.belongsTo(this)) false
            else { phase = Phase.RUNNING; true }
        }
        if (!admitted) return AssemblyResult.Refused

        var binding: LegacyGuidanceFirstStartAssociation.Binding? = null
        var reserveInProgress = false
        try {
            val bound = claimBinding ?: return preSealFailure()
            if (!currentRunning(claim)) return preSealFailure()
            val prepared = PreparationView(ownership, attempt, mode, rootMarker, lineageMarker,
                hostMarker, viewMarker, early, rawCaptureKey, bound)
            val candidate = checked(claim) { source.capture(prepared, bound, claim) }
                ?: return preSealFailure()
            if (!currentRunning(claim) || !matchesPreparation(candidate, bound) ||
                !validate(claim, candidate, source)) return preSealFailure()

            if (!currentRunning(claim)) return preSealFailure()
            val tripMarker = ownership.marker(LegacyGuidanceOwnership.Role.TRIP)
            val guidanceMarker = ownership.marker(LegacyGuidanceOwnership.Role.GUIDANCE)
            val delegateMarker = ownership.marker(LegacyGuidanceOwnership.Role.DELEGATE_EPOCH)
            if (!tripMarker.belongsTo(ownership, LegacyGuidanceOwnership.Role.TRIP) ||
                !guidanceMarker.belongsTo(ownership, LegacyGuidanceOwnership.Role.GUIDANCE) ||
                !delegateMarker.belongsTo(ownership, LegacyGuidanceOwnership.Role.DELEGATE_EPOCH) ||
                !matchesAttempt(ownership, attempt, mode, rootMarker, lineageMarker, hostMarker, viewMarker)
            ) return preSealFailure()

            val identity = LegacyGuidanceOwnership.Identity(mode, rootMarker, bound.claimMarker,
                lineageMarker, guidanceMarker, tripMarker, hostMarker, viewMarker, delegateMarker)
            if (!currentRunning(claim)) return preSealFailure()
            reserveInProgress = true
            binding = LegacyGuidanceFirstStartAssociation.Binding.reserve(ownership, attempt, identity)
            reserveInProgress = false
            if (binding == null) return preSealFailure()
            val exactBinding = binding

            if (!currentRunning(claim) || !validate(claim, candidate, source))
                return sealedFailure(exactBinding)

            val evidence = AssembledEvidence.of(exactBinding, early, bound, mode, rawCaptureKey)
            val transferred = AssemblyResult.Transferred(evidence)
            if (checked(claim) { source.consumeCapture(candidate) } != true)
                return sealedFailure(exactBinding)

            val won = synchronized(lock) {
                if (phase != Phase.RUNNING || retired || assemblyClaim !== claim) false
                else { phase = Phase.TRANSFERRED; true }
            }
            if (!won) return sealedFailure(exactBinding)
            return transferred
        } catch (failure: Throwable) {
            val exactBinding = binding
            if (exactBinding != null) sealedFailure(exactBinding)
            else if (reserveInProgress) {
                synchronized(lock) {
                    phase = Phase.TERMINAL
                    terminalOutcome = TerminalOutcome.RESERVE_UNKNOWN
                }
                try { ownership.disarm(attempt) } catch (_: Throwable) { /* no cleanup receipt */ }
                // C may have sealed before E/Binding allocation failed. No Binding was returned.
                throw failure
            } else preSealFailure()
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            return if (exactBinding != null) AssemblyResult.SealedNeedsCleanup(exactBinding)
                else AssemblyResult.FailedPreSeal
        }
    }

    companion object {
        internal fun matchesAttempt(ownership: LegacyGuidanceOwnership,
                                    attempt: LegacyGuidanceOwnership.Attempt,
                                    mode: LegacyGuidanceOwnership.Mode,
                                    rootMarker: LegacyGuidanceOwnership.Marker,
                                    lineageMarker: LegacyGuidanceOwnership.Marker,
                                    hostMarker: LegacyGuidanceOwnership.Marker,
                                    viewMarker: LegacyGuidanceOwnership.Marker): Boolean =
            attempt.belongsTo(ownership) && attempt.mode == mode &&
                attempt.root === rootMarker && attempt.lineage === lineageMarker &&
                attempt.host === hostMarker && attempt.view === viewMarker &&
                rootMarker.belongsTo(ownership, LegacyGuidanceOwnership.Role.ROOT) &&
                lineageMarker.belongsTo(ownership, LegacyGuidanceOwnership.Role.SDK_LINEAGE) &&
                hostMarker.belongsTo(ownership, LegacyGuidanceOwnership.Role.HOST_GENERATION) &&
                viewMarker.belongsTo(ownership, LegacyGuidanceOwnership.Role.VIEW_ATTACHMENT)

        fun prepare(ownership: LegacyGuidanceOwnership, mode: LegacyGuidanceOwnership.Mode,
                    early: EarlyEvidence): PrepareResult {
            if (early.root.kind != AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH ||
                !early.lineage.belongsTo(early.holder) ||
                !early.viewToken.belongsTo(early.viewIdentity) ||
                !early.viewToken.matches(early.generation, early.lineage) ||
                !early.holder.matchesCurrent(early.lineage) ||
                !early.viewIdentity.matchesCurrent(early.viewToken, early.generation, early.lineage)
            ) return PrepareResult.Refused

            val root = ownership.marker(LegacyGuidanceOwnership.Role.ROOT)
            val lineage = ownership.marker(LegacyGuidanceOwnership.Role.SDK_LINEAGE)
            val host = ownership.marker(LegacyGuidanceOwnership.Role.HOST_GENERATION)
            val view = ownership.marker(LegacyGuidanceOwnership.Role.VIEW_ATTACHMENT)
            val attempt = ownership.prepare(mode, root, lineage, host, view)
                ?: return PrepareResult.Refused
            try {
                if (!matchesAttempt(ownership, attempt, mode, root, lineage, host, view)) {
                    ownership.disarm(attempt)
                    return PrepareResult.Refused
                }
                val key = RawCaptureKey.issue()
                val handle = LegacyGuidancePreparedEvidence(ownership, attempt, mode, root,
                    lineage, host, view, early, key)
                return PrepareResult.Prepared(handle)
            } catch (failure: Throwable) {
                try { ownership.disarm(attempt) } catch (_: Throwable) { /* fail closed */ }
                throw failure
            }
        }
    }
}
