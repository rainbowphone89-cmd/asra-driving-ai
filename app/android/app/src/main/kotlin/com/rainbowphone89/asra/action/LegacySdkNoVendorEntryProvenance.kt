package com.rainbowphone89.asra.action

/**
 * Dormant negative provenance for one in-memory process realm, not SDK readiness or history.
 * The trusted source must spend before any ordinary init admission/possible vendor entry.
 * Exact release only abandons an unspent lease; SPENT has no reverse transition or reset API.
 * All monitor work is local identity/state work. No callback or external core is accepted.
 */
internal class LegacySdkNoVendorEntryProvenance {
    class Lease private constructor(private val owner: LegacySdkNoVendorEntryProvenance) {
        internal fun belongsTo(expected: LegacySdkNoVendorEntryProvenance): Boolean = owner === expected

        companion object {
            internal fun issue(owner: LegacySdkNoVendorEntryProvenance): Lease = Lease(owner)
        }
    }

    enum class Phase { PRISTINE, LEASED, SPENT }

    private sealed class State {
        object Pristine : State()
        class Leased(val lease: Lease) : State()
        object Spent : State()
    }

    private val monitor = Any()
    private var state: State = State.Pristine

    internal fun grant(): Lease? = synchronized(monitor) {
        if (state !== State.Pristine) null
        else {
            val lease = Lease.issue(this)
            val next = State.Leased(lease)
            state = next // All fallible construction precedes publication.
            lease
        }
    }

    internal fun owns(lease: Lease): Boolean = synchronized(monitor) {
        matches(lease)
    }

    internal fun spend(lease: Lease): Boolean = synchronized(monitor) {
        if (!matches(lease)) false
        else { state = State.Spent; true }
    }

    internal fun release(lease: Lease): Boolean = synchronized(monitor) {
        if (!matches(lease)) false
        else { state = State.Pristine; true }
    }

    /** Negative-domain observation only; never a current-L, admission or readiness permit. */
    internal fun isSpent(): Boolean = synchronized(monitor) { state === State.Spent }

    internal fun inspect(): Phase = synchronized(monitor) {
        when (state) {
            State.Pristine -> Phase.PRISTINE
            is State.Leased -> Phase.LEASED
            State.Spent -> Phase.SPENT
        }
    }

    private fun matches(lease: Lease): Boolean {
        val current = state
        return lease.belongsTo(this) && current is State.Leased && current.lease === lease
    }
}
