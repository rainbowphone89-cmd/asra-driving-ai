package com.rainbowphone89.asra.action

/**
 * Dormant, process-result-only settlement for one externally invoked SDK initialization.
 *
 * The trusted caller supplies exactly one admitted request and gives this instance exclusive
 * completion custody for that invocation. Construction itself neither admits nor completes it.
 * A completion reported before the invocation outcome is only a candidate: a later throw must
 * still be able to mark that exact request uncertain. No SDK, Android, or host work runs here.
 *
 * The only nested monitor edge is this instance's monitor -> the fixed holder's monitor.
 * The holder never calls back into this class, and neither monitor encloses external work.
 */
internal class LegacySdkInitInvocationSettlement(
    private val holder: LegacySdkLineageHolder,
    private val request: LegacySdkLineageHolder.InitRequest,
) {
    enum class CompletionKind { SUCCESS, FAILURE }
    enum class Phase {
        INVOKING, RETURNED_WAITING, COMMITTED_SUCCESS, COMMITTED_FAILURE,
        COMMITTED_UNCERTAIN, HOLDER_REFUSED,
    }
    enum class Candidate { NONE, SUCCESS, FAILURE, CONFLICT }
    enum class Disposition {
        STAGED, WAITING, COMMITTED, HOLDER_REFUSED, DUPLICATE, CONTRADICTION, IGNORED,
    }

    data class Diagnostic(val phase: Phase, val candidate: Candidate)
    data class EventResult(
        val phase: Phase,
        val disposition: Disposition,
        val protocolViolation: Boolean,
        val lineage: LegacySdkLineageHolder.Lineage?,
    )

    private val monitor = Any()
    private var phase = Phase.INVOKING
    private var candidate = Candidate.NONE

    fun inspect(): Diagnostic = synchronized(monitor) { Diagnostic(phase, candidate) }

    fun recordCompletion(kind: CompletionKind): EventResult = synchronized(monitor) {
        when (phase) {
            Phase.INVOKING -> {
                val next = if (kind == CompletionKind.SUCCESS) Candidate.SUCCESS else Candidate.FAILURE
                when (candidate) {
                    Candidate.NONE -> {
                        candidate = next
                        report(Disposition.STAGED)
                    }
                    next -> report(Disposition.DUPLICATE)
                    Candidate.CONFLICT -> report(Disposition.CONTRADICTION, violation = true)
                    else -> {
                        candidate = Candidate.CONFLICT
                        report(Disposition.CONTRADICTION, violation = true)
                    }
                }
            }
            Phase.RETURNED_WAITING -> commit(kind, violation = false)
            Phase.COMMITTED_SUCCESS -> if (kind == CompletionKind.SUCCESS)
                report(Disposition.DUPLICATE) else report(Disposition.CONTRADICTION, violation = true)
            Phase.COMMITTED_FAILURE -> if (kind == CompletionKind.FAILURE)
                report(Disposition.DUPLICATE) else report(Disposition.CONTRADICTION, violation = true)
            Phase.COMMITTED_UNCERTAIN, Phase.HOLDER_REFUSED -> report(Disposition.IGNORED)
        }
    }

    fun recordReturned(): EventResult = synchronized(monitor) {
        when (phase) {
            Phase.INVOKING -> when (candidate) {
                Candidate.NONE -> {
                    phase = Phase.RETURNED_WAITING
                    report(Disposition.WAITING)
                }
                Candidate.SUCCESS -> commit(CompletionKind.SUCCESS, violation = false)
                Candidate.FAILURE -> commit(CompletionKind.FAILURE, violation = false)
                Candidate.CONFLICT -> commitUncertain(violation = true)
            }
            Phase.RETURNED_WAITING, Phase.COMMITTED_SUCCESS, Phase.COMMITTED_FAILURE ->
                report(Disposition.DUPLICATE)
            Phase.COMMITTED_UNCERTAIN, Phase.HOLDER_REFUSED -> report(Disposition.IGNORED)
        }
    }

    fun recordThrown(): EventResult = synchronized(monitor) {
        when (phase) {
            Phase.INVOKING -> commitUncertain(violation = candidate == Candidate.CONFLICT)
            Phase.RETURNED_WAITING -> commitUncertain(violation = true)
            Phase.COMMITTED_SUCCESS, Phase.COMMITTED_FAILURE ->
                report(Disposition.CONTRADICTION, violation = true)
            Phase.COMMITTED_UNCERTAIN, Phase.HOLDER_REFUSED -> report(Disposition.IGNORED)
        }
    }

    private fun commit(kind: CompletionKind, violation: Boolean): EventResult {
        // Terminal fallback precedes the exact holder call; no later event may retry it.
        phase = Phase.HOLDER_REFUSED
        candidate = Candidate.NONE
        return when (kind) {
            CompletionKind.SUCCESS -> {
                val lineage = holder.completeSuccess(request)
                    ?: return report(Disposition.HOLDER_REFUSED, violation)
                phase = Phase.COMMITTED_SUCCESS
                report(Disposition.COMMITTED, violation, lineage)
            }
            CompletionKind.FAILURE -> {
                if (!holder.completeFailure(request)) return report(Disposition.HOLDER_REFUSED, violation)
                phase = Phase.COMMITTED_FAILURE
                report(Disposition.COMMITTED, violation)
            }
        }
    }

    private fun commitUncertain(violation: Boolean): EventResult {
        phase = Phase.HOLDER_REFUSED
        candidate = Candidate.NONE
        if (!holder.markUncertain(request)) return report(Disposition.HOLDER_REFUSED, violation)
        phase = Phase.COMMITTED_UNCERTAIN
        return report(Disposition.COMMITTED, violation)
    }

    private fun report(
        disposition: Disposition,
        violation: Boolean = false,
        lineage: LegacySdkLineageHolder.Lineage? = null,
    ): EventResult = EventResult(phase, disposition, violation, lineage)
}
