package com.rainbowphone89.asra.action

/**
 * Dormant, local exclusion for one original Activity's physical view mutation stack.
 * A Permit identifies only current ownership of this local slot. It is not attachment
 * authority, UI permission, H/L/R/V freshness, a process result, lane proof, or proof
 * of physical installation. The future caller verifies those facts independently.
 * No caller operation runs while this object's monitor is held.
 */
internal class LegacyViewMutationExclusion {
    class Permit private constructor(private val issuer: LegacyViewMutationExclusion) {
        internal fun belongsTo(expected: LegacyViewMutationExclusion): Boolean = issuer === expected

        companion object {
            internal fun issue(issuer: LegacyViewMutationExclusion): Permit = Permit(issuer)
        }
    }

    private val monitor = Any()
    private var current: Permit? = null

    /** An occupied slot refuses immediately without changing its current permit. */
    internal fun tryAcquire(): Permit? = synchronized(monitor) {
        if (current != null) null
        else Permit.issue(this).also { current = it }
    }

    /** Repeatable occupancy snapshot, without consuming or extending authority. */
    internal fun owns(permit: Permit): Boolean = synchronized(monitor) {
        permit.belongsTo(this) && current === permit
    }

    /** Only the outer invocation holding this exact permit releases in its finally block. */
    internal fun releaseExact(permit: Permit): Boolean = synchronized(monitor) {
        if (!permit.belongsTo(this) || current !== permit) false
        else { current = null; true }
    }
}
