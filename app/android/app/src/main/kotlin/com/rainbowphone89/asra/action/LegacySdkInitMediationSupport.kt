package com.rainbowphone89.asra.action

/**
 * Dormant, process-only SDK-init mediation. The future Android caller must establish host and
 * main-lane eligibility itself and enter the external expression after [Admission.openInvocation]
 * returns. This class does not invoke a vendor, deliver to a host, or retry.
 */
internal class LegacySdkInitMediationSupport(
    private val holder: LegacySdkLineageHolder,
) {
    sealed class EnsureResult private constructor() {
        class Current internal constructor(val lineage: LegacySdkLineageHolder.Lineage) : EnsureResult()
        class Admitted internal constructor(val admission: Admission) : EnsureResult()
        object Blocked : EnsureResult()
    }

    /** One atomic holder decision; mapping never reads or admits again. */
    internal fun ensure(): EnsureResult = when (val decision = holder.ensureLineageOrAdmit()) {
        is LegacySdkLineageHolder.EnsureResult.Current ->
            EnsureResult.Current(decision.lineage)
        is LegacySdkLineageHolder.EnsureResult.Admitted ->
            EnsureResult.Admitted(Admission(holder, decision.request))
        LegacySdkLineageHolder.EnsureResult.Blocked -> EnsureResult.Blocked
    }

    enum class AdmissionPhase { PRE_ENTRY, INVOCATION_OPENED, CLOSED_NO_ENTRY, HOLDER_REFUSED }
    enum class CloseResult { CLOSED, HOLDER_REFUSED, REFUSED }

    sealed class OpenResult private constructor() {
        class Opened internal constructor(val invocation: Invocation) : OpenResult()
        object Refused : OpenResult()
    }

    /**
     * Exclusive normal custody of one exact request. closeNoEntry is valid only when the caller
     * has proved the external expression was not entered and no completion callback escaped.
     * This nested class retains no reference to the support or any host.
     */
    class Admission internal constructor(
        private val holder: LegacySdkLineageHolder,
        private val request: LegacySdkLineageHolder.InitRequest,
    ) {
        private val monitor = Any()
        private var phase = AdmissionPhase.PRE_ENTRY

        fun inspect(): AdmissionPhase = synchronized(monitor) { phase }

        fun closeNoEntry(): CloseResult {
            val result = synchronized(monitor) {
                if (phase != AdmissionPhase.PRE_ENTRY) return@synchronized CloseResult.REFUSED
                phase = AdmissionPhase.HOLDER_REFUSED
                if (!holder.completeFailure(request)) return@synchronized CloseResult.HOLDER_REFUSED
                phase = AdmissionPhase.CLOSED_NO_ENTRY
                CloseResult.CLOSED
            }
            if (result == CloseResult.CLOSED) holder.notifyClosedNoEntry(request)
            return result
        }

        fun openInvocation(): OpenResult = synchronized(monitor) {
            if (phase != AdmissionPhase.PRE_ENTRY) return@synchronized OpenResult.Refused
            val settlement = LegacySdkInitInvocationSettlement(holder, request)
            val port = CompletionPort(settlement, holder, request)
            val invocation = Invocation(settlement, port, holder, request)
            val opened = OpenResult.Opened(invocation)
            // Publish only after every fixed local object exists; no user code runs here.
            phase = AdmissionPhase.INVOCATION_OPENED
            opened
        }
    }

    /** Outcome-only facade. The completion closure captures [completionPort], not this facade. */
    class Invocation internal constructor(
        private val settlement: LegacySdkInitInvocationSettlement,
        val completionPort: CompletionPort,
        private val holder: LegacySdkLineageHolder,
        private val request: LegacySdkLineageHolder.InitRequest,
    ) {
        fun recordReturned(): LegacySdkInitInvocationSettlement.EventResult =
            settlement.recordReturned().also { holder.notifySettled(request, it) }

        fun recordThrown(): LegacySdkInitInvocationSettlement.EventResult =
            settlement.recordThrown().also { holder.notifySettled(request, it) }

        fun inspect(): LegacySdkInitInvocationSettlement.Diagnostic = settlement.inspect()
    }

    /** Callback-facing process-only port. It never holds an Invocation or a host. */
    class CompletionPort internal constructor(
        private val settlement: LegacySdkInitInvocationSettlement,
        private val holder: LegacySdkLineageHolder,
        private val request: LegacySdkLineageHolder.InitRequest,
    ) {
        fun success(): LegacySdkInitInvocationSettlement.EventResult =
            settlement.recordCompletion(LegacySdkInitInvocationSettlement.CompletionKind.SUCCESS).also { holder.notifySettled(request, it) }

        fun failure(): LegacySdkInitInvocationSettlement.EventResult =
            settlement.recordCompletion(LegacySdkInitInvocationSettlement.CompletionKind.FAILURE).also { holder.notifySettled(request, it) }
    }
}
