package com.rainbowphone89.asra.action

import java.lang.ref.WeakReference

/**
 * Dormant original-Activity SDK-init presentation freshness only. A matching Attempt says only
 * that the local presentation interval still belongs to this fixed original association. It
 * proves neither process success nor H/L currentness, Android lane, UI permission or delivery
 * consumption. The trusted original-Activity caller establishes those facts separately.
 *
 * Binding and owner-level invalidation are trusted original-Activity placement operations. This
 * class does not authenticate the supplied Any arguments against the host custody's weak slots.
 */
internal class LegacySdkInitPresentationCustody private constructor(
    private val custody: LegacyActivityHostCustody,
    originalHost: Any,
    originalOwner: Any,
) {
    private val hostRef = WeakReference(originalHost)
    private val ownerRef = WeakReference(originalOwner)
    private val monitor = Any()
    private var current: Attempt? = null

    /** Exact local identity; it carries no process request, lineage, host or owner. */
    class Attempt private constructor(private val issuer: LegacySdkInitPresentationCustody) {
        internal fun belongsTo(expected: LegacySdkInitPresentationCustody): Boolean = issuer === expected

        companion object {
            internal fun issue(issuer: LegacySdkInitPresentationCustody): Attempt = Attempt(issuer)
        }
    }

    companion object {
        internal fun bindOriginal(
            custody: LegacyActivityHostCustody,
            originalHost: Any,
            originalOwner: Any,
        ): LegacySdkInitPresentationCustody =
            LegacySdkInitPresentationCustody(custody, originalHost, originalOwner)
    }

    /** Each successful begin replaces the preceding local presentation identity. */
    internal fun begin(): Attempt? = synchronized(monitor) {
        if (hostRef.get() == null || ownerRef.get() == null) {
            current = null
            null
        } else {
            Attempt.issue(this).also { current = it }
        }
    }

    /** Pure snapshot; a true result is neither process authority nor a once-delivery receipt. */
    internal fun matches(
        attempt: Attempt,
        expectedCustody: LegacyActivityHostCustody,
        originalHost: Any,
        originalOwner: Any,
    ): Boolean = synchronized(monitor) {
        attempt.belongsTo(this) && current === attempt && custody === expectedCustody &&
            hostRef.get() === originalHost && ownerRef.get() === originalOwner
    }

    /** A delayed cleanup can retire only the exact interval it captured. */
    internal fun retireExact(attempt: Attempt): Boolean = synchronized(monitor) {
        if (!attempt.belongsTo(this) || current !== attempt) false
        else { current = null; true }
    }

    /** Only a fresh original owner/lifecycle decision may invalidate the entire local interval. */
    internal fun invalidateOriginalInterval(): Boolean = synchronized(monitor) {
        if (current == null) false
        else { current = null; true }
    }
}
