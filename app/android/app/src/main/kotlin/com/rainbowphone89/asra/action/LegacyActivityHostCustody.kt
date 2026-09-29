package com.rainbowphone89.asra.action

import java.lang.ref.WeakReference

/**
 * Dormant original-Activity custody. The host generation remains the only lifecycle authority.
 * The caller must serialize lifecycle entry on its original Activity lane and pass only short,
 * synchronous original-owner mutations; no framework or SDK work belongs in a clear callback.
 */
internal class LegacyActivityHostCustody private constructor(
    val context: LegacyGuidanceProcessContext,
    originalHost: Any,
    originalOwner: Any,
) {
    val generation: LegacyHostGeneration = context.hostOwner.attach(originalHost, originalOwner)

    private val hostRef = WeakReference(originalHost)
    private val ownerRef = WeakReference(originalOwner)
    private val resumeLock = Any()
    private var pendingResume: ResumeInvocation? = null

    class ResumeInvocation private constructor(private val custody: LegacyActivityHostCustody) {
        internal fun belongsTo(expected: LegacyActivityHostCustody): Boolean = custody === expected

        companion object {
            internal fun issue(custody: LegacyActivityHostCustody) = ResumeInvocation(custody)
        }
    }

    sealed class ResumePreparation {
        data class Prepared(val invocation: ResumeInvocation) : ResumePreparation()
        data class Refused(val reason: LegacyHostGeneration.Refusal) : ResumePreparation()
        object Stale : ResumePreparation()
    }

    sealed class ResumeCompletion {
        object Activated : ResumeCompletion()
        object Stale : ResumeCompletion()
        data class Refused(val reason: LegacyHostGeneration.Refusal) : ResumeCompletion()
    }

    companion object {
        /** The future Activity publishes exactly one returned custody after super.onCreate. */
        internal fun attachOriginal(
            context: LegacyGuidanceProcessContext,
            originalHost: Any,
            originalOwner: Any,
        ): LegacyActivityHostCustody =
            LegacyActivityHostCustody(context, originalHost, originalOwner)
    }

    private fun revokePending() {
        synchronized(resumeLock) { pendingResume = null }
    }

    private fun authenticated(clearOriginalOwner: (Any) -> Unit): (Any) -> Unit = { exact ->
        val original = ownerRef.get()
        if (original == null || exact !== original)
            throw IllegalStateException("Original host owner is unavailable or foreign")
        clearOriginalOwner(exact)
    }

    private fun clearInactive(clearOriginalOwner: (Any) -> Unit): LegacyHostGeneration.Result<Unit> {
        revokePending()
        return context.hostOwner.markInactive(generation, authenticated(clearOriginalOwner))
    }

    internal fun clearForStart(clearOriginalOwner: (Any) -> Unit): LegacyHostGeneration.Result<Unit> =
        clearInactive(clearOriginalOwner)

    internal fun clearForPause(clearOriginalOwner: (Any) -> Unit): LegacyHostGeneration.Result<Unit> =
        clearInactive(clearOriginalOwner)

    internal fun clearForStop(clearOriginalOwner: (Any) -> Unit): LegacyHostGeneration.Result<Unit> =
        clearInactive(clearOriginalOwner)

    /**
     * Publish only the pending invocation identity before the H clear. No caller receives the
     * token until the clear returns Applied. A newer event can revoke it while clearing runs.
     */
    internal fun prepareResume(clearOriginalOwner: (Any) -> Unit): ResumePreparation {
        val invocation = ResumeInvocation.issue(this)
        synchronized(resumeLock) { pendingResume = invocation }
        val cleared = context.hostOwner.markInactive(generation, authenticated(clearOriginalOwner))
        return synchronized(resumeLock) {
            if (pendingResume !== invocation) ResumePreparation.Stale
            else when (cleared) {
                is LegacyHostGeneration.Result.Applied -> ResumePreparation.Prepared(invocation)
                is LegacyHostGeneration.Result.Refused -> {
                    pendingResume = null
                    ResumePreparation.Refused(cleared.reason)
                }
            }
        }
    }

    /** Invoke only after super, applicable SDK/map resume, and event-bridge completion succeed. */
    internal fun completeResume(invocation: ResumeInvocation): ResumeCompletion =
        synchronized(resumeLock) {
            if (!invocation.belongsTo(this) || pendingResume !== invocation)
                return@synchronized ResumeCompletion.Stale
            pendingResume = null
            val host = hostRef.get() ?: return@synchronized ResumeCompletion.Refused(
                LegacyHostGeneration.Refusal.HOST_UNAVAILABLE)
            if (ownerRef.get() == null)
                return@synchronized ResumeCompletion.Refused(LegacyHostGeneration.Refusal.OWNER_UNAVAILABLE)
            // H.markActive invokes no owner callback. No external seam separates token consumption
            // and this exact-host activation; lifecycle revocation uses the same local lock.
            when (val active = context.hostOwner.markActive(generation, host)) {
                is LegacyHostGeneration.Result.Applied -> ResumeCompletion.Activated
                is LegacyHostGeneration.Result.Refused -> ResumeCompletion.Refused(active.reason)
            }
        }

    /** A stale failure may not cancel a newer resume invocation. */
    internal fun abandonResume(invocation: ResumeInvocation): Boolean =
        synchronized(resumeLock) {
            if (!invocation.belongsTo(this) || pendingResume !== invocation) false
            else { pendingResume = null; true }
        }

    /** Permanent H invalidation retains the exact clear/unknown evidence; no release wrapper. */
    internal fun destroy(clearOriginalOwner: (Any) -> Unit): LegacyHostGeneration.Result<Unit> {
        revokePending()
        return context.hostOwner.invalidate(generation, authenticated(clearOriginalOwner))
    }
}
