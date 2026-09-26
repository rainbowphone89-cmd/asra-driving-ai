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

    enum class RequestPhase { NONE, PENDING, UNCERTAIN }

    data class Diagnostic(val requestPhase: RequestPhase, val lineageAvailable: Boolean)

    private val lock = Any()
    private var outstanding: InitRequest? = null
    private var requestPhase = RequestPhase.NONE
    private var current: Lineage? = null

    /**
     * Admission invalidates the old lineage at the decision point, before any external init.
     * PENDING and UNCERTAIN both block a second request.
     */
    fun admitInit(): InitRequest? = synchronized(lock) {
        if (outstanding != null) null
        else {
            current = null
            InitRequest.issue(this).also {
                outstanding = it
                requestPhase = RequestPhase.PENDING
            }
        }
    }

    /** Only the exact pending request may publish a fresh process lineage. */
    fun completeSuccess(request: InitRequest): Lineage? = synchronized(lock) {
        if (!pending(request)) null
        else {
            outstanding = null
            requestPhase = RequestPhase.NONE
            Lineage.issue(this).also { current = it }
        }
    }

    /** Call only for a definitively completed failure; an uncertain result cannot use this path. */
    fun completeFailure(request: InitRequest): Boolean = synchronized(lock) {
        if (!pending(request)) false
        else {
            current = null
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
            requestPhase = RequestPhase.UNCERTAIN
            true
        }
    }

    /** A snapshot alone never authorizes a later effect; recheck the exact token. */
    fun currentLineage(): Lineage? = synchronized(lock) { current }

    fun matchesCurrent(lineage: Lineage): Boolean = synchronized(lock) {
        lineage.belongsTo(this) && current === lineage && outstanding == null
    }

    fun inspect(): Diagnostic = synchronized(lock) {
        Diagnostic(requestPhase, current != null)
    }

    private fun pending(request: InitRequest): Boolean =
        request.belongsTo(this) && outstanding === request && requestPhase == RequestPhase.PENDING
}
