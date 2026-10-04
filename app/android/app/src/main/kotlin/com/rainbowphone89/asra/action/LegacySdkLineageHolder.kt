package com.rainbowphone89.asra.action

/**
 * Dormant, SDK/Android-free identity for one in-memory process initialization interval.
 * An accepted request must be mediated before a future external SDK init call. A lineage token
 * is process evidence only; it grants no host, view, guidance, clean-baseline or delivery authority.
 *
 * All transitions are local and linearized under [lock]. No external operation runs under it.
 */
internal class LegacySdkLineageHolder {
    /** Opaque reference identity; never reconstructed from a scalar or an SDK object. */
    class InitRequest private constructor(private val owner: LegacySdkLineageHolder) {
        internal fun belongsTo(holder: LegacySdkLineageHolder): Boolean = owner === holder

        companion object {
            internal fun issue(holder: LegacySdkLineageHolder): InitRequest = InitRequest(holder)
        }
    }

    /** Opaque process-lineage identity; not a wrapper around a vendor object. */
    class Lineage private constructor(private val owner: LegacySdkLineageHolder) {
        internal fun belongsTo(holder: LegacySdkLineageHolder): Boolean = owner === holder

        companion object {
            internal fun issue(holder: LegacySdkLineageHolder): Lineage = Lineage(holder)
        }
    }

    /**
     * One process-only execution obligation, bound to an exact holder and lineage.
     * Creation grants nothing. execute() consumes it once under the canonical holder lock;
     * READY -> COMMITTED is dispatch admission, ordered with every lineage invalidation.
     * That decision is irrevocable: this same invocation executes the operation outside the
     * lock, even if revocation follows admission. No transferable approved permit escapes,
     * no operation is stored, and throwing/completing cannot make the obligation reusable.
     * Result delivery needs its own currentness checks.
     */
    class Dispatch private constructor(
        private val owner: LegacySdkLineageHolder,
        private val lineage: Lineage,
    ) {
        private enum class Phase { READY, COMMITTED, DENIED }
        private var phase = Phase.READY // Accessed only under owner.lock.

        fun <T : Any> execute(operation: () -> T): T? {
            val committed = synchronized(owner.lock) {
                if (phase != Phase.READY) false
                else if (!lineage.belongsTo(owner) || owner.current !== lineage ||
                    owner.outstanding != null || owner.revoked) {
                    phase = Phase.DENIED
                    false
                } else {
                    phase = Phase.COMMITTED // The sole dispatch-admission linearization point.
                    true
                }
            }
            if (!committed) return null
            return operation() // External effects and callbacks NEVER run under owner.lock.
        }

        companion object {
            internal fun issue(holder: LegacySdkLineageHolder, lineage: Lineage): Dispatch =
                Dispatch(holder, lineage)
        }
    }

    /** A fresh unadmitted obligation; canonical state is checked only by its execute decision. */
    fun prepareDispatch(lineage: Lineage): Dispatch = Dispatch.issue(this, lineage)

    /**
     * One ordinary decision. These wrappers carry exact tokens but grant no authority by
     * themselves; a current snapshot must still be checked at the point of use.
     */
    sealed class EnsureResult private constructor() {
        class Current internal constructor(val lineage: Lineage) : EnsureResult()
        class Admitted internal constructor(val request: InitRequest) : EnsureResult()
        object Blocked : EnsureResult()
    }

    enum class RequestPhase { NONE, PENDING, UNCERTAIN }

    data class Diagnostic(val requestPhase: RequestPhase, val lineageAvailable: Boolean)

    private val lock = Any()
    private var outstanding: InitRequest? = null
    private var requestPhase = RequestPhase.NONE
    private var current: Lineage? = null
    private var settledRequest: InitRequest? = null
    private var revoked = false
    private var publishedOutcome: LegacySdkInitCompletionNotifications.Outcome? = null
    private val notifications = LegacySdkInitCompletionNotifications()

    /** Atomic subscription/snapshot. Unbound tickets bind once inside the next admission decision. */
    internal fun watch(observer: LegacySdkInitCompletionNotifications.Observer): LegacySdkInitCompletionNotifications.Ticket {
        val pair = synchronized(lock) {
            val selectedRequest = outstanding ?: settledRequest?.takeIf { current != null || revoked }
            val ticket = notifications.register(observer, selectedRequest, current)
            val outcome = publishedOutcome?.takeIf {
                (ticket.request != null && it.request === ticket.request) || (current != null && it.lineage === current)
            } ?: current?.let { LegacySdkInitCompletionNotifications.Outcome(settledRequest, it,
                if (revoked) LegacySdkInitCompletionNotifications.Kind.DENIED
                else LegacySdkInitCompletionNotifications.Kind.SUCCESS) }
            ticket to outcome
        }
        pair.second?.let { pair.first.deliver(it) }
        return pair.first
    }

    internal fun notifyClosedNoEntry(request: InitRequest) {
        val delivery = synchronized(lock) {
            if (settledRequest !== request || current != null) return@synchronized null
            val outcome = LegacySdkInitCompletionNotifications.Outcome(request, null, LegacySdkInitCompletionNotifications.Kind.DENIED)
            publishedOutcome = outcome
            outcome to notifications.select(outcome)
        } ?: return
        delivery.second.forEach { it.deliver(delivery.first) }
    }

    /** Called only after settlement returns. No callback runs under holder/settlement/admission locks. */
    internal fun notifySettled(request: InitRequest, event: LegacySdkInitInvocationSettlement.EventResult) {
        val delivery = synchronized(lock) {
            if (!request.belongsTo(this)) return@synchronized null
            val phase = event.phase
            val terminal = phase == LegacySdkInitInvocationSettlement.Phase.COMMITTED_SUCCESS ||
                phase == LegacySdkInitInvocationSettlement.Phase.COMMITTED_FAILURE ||
                phase == LegacySdkInitInvocationSettlement.Phase.COMMITTED_UNCERTAIN ||
                phase == LegacySdkInitInvocationSettlement.Phase.HOLDER_REFUSED
            if (!terminal) return@synchronized null
            val previous = publishedOutcome?.takeIf { it.request === request }
            val success = phase == LegacySdkInitInvocationSettlement.Phase.COMMITTED_SUCCESS &&
                !event.protocolViolation && previous?.kind != LegacySdkInitCompletionNotifications.Kind.DENIED
            val lineage = event.lineage ?: previous?.lineage ?: current?.takeIf { settledRequest === request }
            if (success && (lineage == null || current !== lineage || settledRequest !== request))
                return@synchronized null
            val outcome = LegacySdkInitCompletionNotifications.Outcome(request, lineage,
                if (success) LegacySdkInitCompletionNotifications.Kind.SUCCESS else LegacySdkInitCompletionNotifications.Kind.DENIED)
            if (event.protocolViolation && settledRequest === request) revoked = true
            // A stale older settlement cannot replace the snapshot of a successor request.
            if (outstanding === request || settledRequest === request) publishedOutcome = outcome
            outcome to notifications.select(outcome)
        } ?: return
        delivery.second.forEach { it.deliver(delivery.first) }
    }

    /**
     * Admission invalidates the old lineage at the decision point, before any external init.
     * PENDING and UNCERTAIN both block a second request.
     */
    fun admitInit(): InitRequest? = synchronized(lock) {
        if (outstanding != null || revoked) null
        else {
            current = null
            InitRequest.issue(this).also {
                outstanding = it
                requestPhase = RequestPhase.PENDING
                settledRequest = null
                publishedOutcome = null
                notifications.bind(it)
            }
        }
    }

    /**
     * Selects an existing lineage or admits a first/retry request in one holder-lock decision.
     * Unlike explicit invalidating [admitInit], this operation never clears a healthy lineage.
     */
    internal fun ensureLineageOrAdmit(): EnsureResult = synchronized(lock) {
        if (outstanding != null || revoked) EnsureResult.Blocked
        else {
            val existing = current
            if (existing != null) EnsureResult.Current(existing)
            else {
                val request = InitRequest.issue(this)
                outstanding = request
                requestPhase = RequestPhase.PENDING
                settledRequest = null
                publishedOutcome = null
                notifications.bind(request)
                EnsureResult.Admitted(request)
            }
        }
    }

    /** Only the exact pending request may publish a fresh process lineage. */
    fun completeSuccess(request: InitRequest): Lineage? = synchronized(lock) {
        if (!pending(request)) null
        else {
            outstanding = null
            requestPhase = RequestPhase.NONE
            Lineage.issue(this).also { current = it; settledRequest = request }
        }
    }

    /** Call only for a definitively completed failure; an uncertain result cannot use this path. */
    fun completeFailure(request: InitRequest): Boolean = synchronized(lock) {
        if (!pending(request)) false
        else {
            current = null
            settledRequest = request
            outstanding = null
            requestPhase = RequestPhase.NONE
            true
        }
    }

    /** An unknown vendor outcome blocks further admission for this holder's lifetime. */
    fun markUncertain(request: InitRequest): Boolean = synchronized(lock) {
        if (!pending(request)) false
        else {
            current = null
            settledRequest = request
            requestPhase = RequestPhase.UNCERTAIN
            true
        }
    }

    /** A snapshot alone never authorizes a later effect; recheck the exact token. */
    fun currentLineage(): Lineage? = synchronized(lock) { current }

    fun matchesCurrent(lineage: Lineage): Boolean = synchronized(lock) {
        lineage.belongsTo(this) && current === lineage && outstanding == null && !revoked
    }

    fun inspect(): Diagnostic = synchronized(lock) {
        Diagnostic(requestPhase, current != null)
    }

    private fun pending(request: InitRequest): Boolean =
        request.belongsTo(this) && outstanding === request && requestPhase == RequestPhase.PENDING
}
