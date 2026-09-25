package com.rainbowphone89.asra.action

import java.lang.ref.WeakReference

/**
 * Dormant, SDK/Android-free original-host boundary. One generation belongs to one host instance.
 * The monitor order is host guard -> deterministic observation-owner mutation, never the reverse.
 * Supplied mutations must be short, synchronous owner-state operations only: no SDK, UI, posting,
 * callbacks, waiting, or other external effects may run under this monitor.
 *
 * A CURRENT diagnostic is only a snapshot. It cannot authorize a later effect or SDK operation.
 */
internal class LegacyHostGeneration private constructor(
    private val process: ProcessOwner,
    host: Any,
    owner: Any,
) {
    enum class State { ATTACHED_INACTIVE, ATTACHED_ACTIVE, INVALIDATED }
    enum class Refusal {
        WRONG_PROCESS, WRONG_HOST, WRONG_OWNER, OWNER_UNAVAILABLE, HOST_UNAVAILABLE,
        INACTIVE, HOST_STALE_CLEARED, CLEANUP_UNKNOWN, CLAIM_RETIRED, WRONG_ROOT,
        INVALID_LAUNCH, MUTATION_FAILED, RELEASED,
    }
    enum class Effect { CURRENT, HOST_STALE_CLEARED, CLEANUP_UNKNOWN, UNAVAILABLE, INACTIVE, CLAIM_RETIRED, WRONG_IDENTITY, RELEASED }

    sealed class Result<out T> {
        data class Applied<T>(val value: T) : Result<T>()
        data class Refused(val reason: Refusal) : Result<Nothing>()
    }

    /** Identity, not the scalar launch number, is the claim. Never serialize or reconstruct it. */
    class LaunchClaim private constructor(
        internal val hostGeneration: LegacyHostGeneration,
        internal val root: AppWideFactoryAdmission.LegacyRoot,
        internal val ownerIdentity: Any,
        internal val clearAtCreation: Any?,
        val launchGeneration: Long,
    ) {
        companion object {
            internal fun create(host: LegacyHostGeneration, root: AppWideFactoryAdmission.LegacyRoot,
                                ownerIdentity: Any, clearAtCreation: Any?, launchGeneration: Long) =
                LaunchClaim(host, root, ownerIdentity, clearAtCreation, launchGeneration)
        }
    }

    data class Diagnostic(val state: State, val claimPresent: Boolean, val clearingCompleted: Boolean, val released: Boolean)

    /** Fresh instance models a fresh in-memory process realm. Holds no host/owner registry. */
    class ProcessOwner {
        fun attach(host: Any, owner: Any): LegacyHostGeneration = LegacyHostGeneration(this, host, owner)

        fun markActive(generation: LegacyHostGeneration, originalHost: Any): Result<Unit> =
            generation.transitionActive(this, originalHost)

        fun markInactive(generation: LegacyHostGeneration, clearOriginalOwner: (Any) -> Unit): Result<Unit> =
            generation.clearLifecycle(this, permanent = false, clear = clearOriginalOwner)

        fun invalidate(generation: LegacyHostGeneration, clearOriginalOwner: (Any) -> Unit): Result<Unit> =
            generation.clearLifecycle(this, permanent = true, clear = clearOriginalOwner)

        fun beginLaunch(generation: LegacyHostGeneration, root: AppWideFactoryAdmission.LegacyRoot,
                        originalHost: Any, originalOwner: Any, begin: (Any) -> Long): Result<LaunchClaim> =
            generation.begin(this, root, originalHost, originalOwner, begin)

        fun bind(generation: LegacyHostGeneration, claim: LaunchClaim,
                 root: AppWideFactoryAdmission.LegacyRoot, originalHost: Any, originalOwner: Any,
                 bindOriginalOwner: (Any, Long) -> Boolean): Result<Boolean> =
            generation.mutate(this, claim, root, originalHost, originalOwner,
                retireOnReturn = false, retireOnFalse = true, bindOriginalOwner)

        fun fail(generation: LegacyHostGeneration, claim: LaunchClaim,
                 root: AppWideFactoryAdmission.LegacyRoot, originalHost: Any, originalOwner: Any,
                 failOriginalOwner: (Any, Long) -> Boolean): Result<Boolean> =
            generation.mutate(this, claim, root, originalHost, originalOwner,
                retireOnReturn = true, retireOnFalse = true, failOriginalOwner)

        /** Read-only original-owner predicate. A false result never calls fail/bind. */
        fun checkBoundTrip(generation: LegacyHostGeneration, claim: LaunchClaim,
                           root: AppWideFactoryAdmission.LegacyRoot, originalHost: Any, originalOwner: Any,
                           predicate: (Any, Long) -> Boolean): Result<Boolean> =
            generation.mutate(this, claim, root, originalHost, originalOwner,
                retireOnReturn = false, retireOnFalse = false, predicate)

        /** Inspect freshly in the actual main action; never carry CURRENT across turns. */
        fun effectAtDelivery(generation: LegacyHostGeneration, claim: LaunchClaim?,
                             root: AppWideFactoryAdmission.LegacyRoot?, originalHost: Any?,
                             originalOwner: Any?): Effect =
            generation.effect(this, claim, root, originalHost, originalOwner)

        fun release(generation: LegacyHostGeneration): Result<Unit> = generation.release(this)
    }

    private val monitor = Any()
    private var hostReference: WeakReference<Any>? = WeakReference(host)
    private var ownerReference: WeakReference<Any>? = WeakReference(owner)
    private val ownerIdentity = Any() // independent marker, never an owner graph
    private var state = State.ATTACHED_INACTIVE
    private var currentClaim: LaunchClaim? = null
    private var completedClear: Any? = null
    // A failed non-permanent clear cannot be repaired by resuming or by a later clear.
    private var lifecycleClearFailed = false
    private var released = false

    fun inspect(): Diagnostic = synchronized(monitor) {
        Diagnostic(state, currentClaim != null, completedClear != null, released)
    }

    private fun transitionActive(caller: ProcessOwner, host: Any): Result<Unit> = synchronized(monitor) {
        when {
            caller !== process -> Result.Refused(Refusal.WRONG_PROCESS)
            released -> Result.Refused(Refusal.RELEASED)
            state == State.INVALIDATED -> Result.Refused(
                if (completedClear != null) Refusal.HOST_STALE_CLEARED else Refusal.CLEANUP_UNKNOWN)
            lifecycleClearFailed -> Result.Refused(Refusal.CLEANUP_UNKNOWN)
            hostReference?.get() == null -> Result.Refused(Refusal.HOST_UNAVAILABLE)
            hostReference?.get() !== host -> Result.Refused(Refusal.WRONG_HOST)
            ownerReference?.get() == null -> Result.Refused(Refusal.OWNER_UNAVAILABLE)
            else -> { state = State.ATTACHED_ACTIVE; Result.Applied(Unit) }
        }
    }

    private fun clearLifecycle(caller: ProcessOwner, permanent: Boolean,
                               clear: (Any) -> Unit): Result<Unit> = synchronized(monitor) {
        if (caller !== process) return@synchronized Result.Refused(Refusal.WRONG_PROCESS)
        if (released) return@synchronized Result.Refused(Refusal.RELEASED)
        if (state == State.INVALIDATED) return@synchronized if (completedClear != null)
            Result.Applied(Unit) else Result.Refused(Refusal.CLEANUP_UNKNOWN)

        // Publish ineligibility before invoking the exact original owner's deterministic clear.
        state = if (permanent) State.INVALIDATED else State.ATTACHED_INACTIVE
        currentClaim = null
        completedClear = null
        val owner = ownerReference?.get()
        if (permanent) hostReference = null
        if (owner == null) {
            if (!permanent) lifecycleClearFailed = true
            if (permanent) ownerReference = null
            return@synchronized Result.Refused(Refusal.OWNER_UNAVAILABLE)
        }
        try {
            clear(owner)
            completedClear = Any()
            Result.Applied(Unit)
        } catch (_: Throwable) {
            if (!permanent) lifecycleClearFailed = true
            Result.Refused(Refusal.MUTATION_FAILED)
        } finally {
            if (permanent) ownerReference = null
        }
    }

    private fun eligible(caller: ProcessOwner, host: Any, owner: Any): Refusal? = when {
        caller !== process -> Refusal.WRONG_PROCESS
        released -> Refusal.RELEASED
        state == State.INVALIDATED -> if (completedClear != null) Refusal.HOST_STALE_CLEARED else Refusal.CLEANUP_UNKNOWN
        lifecycleClearFailed -> Refusal.CLEANUP_UNKNOWN
        state != State.ATTACHED_ACTIVE -> Refusal.INACTIVE
        hostReference?.get() == null -> Refusal.HOST_UNAVAILABLE
        hostReference?.get() !== host -> Refusal.WRONG_HOST
        ownerReference?.get() == null -> Refusal.OWNER_UNAVAILABLE
        ownerReference?.get() !== owner -> Refusal.WRONG_OWNER
        else -> null
    }

    private fun begin(caller: ProcessOwner, root: AppWideFactoryAdmission.LegacyRoot,
                      host: Any, owner: Any, mutation: (Any) -> Long): Result<LaunchClaim> = synchronized(monitor) {
        eligible(caller, host, owner)?.let { return@synchronized Result.Refused(it) }
        // An attempted begin may already have superseded the observation's old launch.
        currentClaim = null
        val number = try { mutation(owner) } catch (_: Throwable) {
            return@synchronized Result.Refused(Refusal.MUTATION_FAILED)
        }
        if (number <= 0L) return@synchronized Result.Refused(Refusal.INVALID_LAUNCH)
        val claim = LaunchClaim.create(this, root, ownerIdentity, completedClear, number)
        currentClaim = claim
        Result.Applied(claim)
    }

    private fun mutate(caller: ProcessOwner, claim: LaunchClaim, root: AppWideFactoryAdmission.LegacyRoot,
                       host: Any, owner: Any, retireOnReturn: Boolean, retireOnFalse: Boolean,
                       mutation: (Any, Long) -> Boolean): Result<Boolean> = synchronized(monitor) {
        eligible(caller, host, owner)?.let { return@synchronized Result.Refused(it) }
        if (claim.hostGeneration !== this || claim.ownerIdentity !== ownerIdentity || claim.root !== root)
            return@synchronized Result.Refused(Refusal.WRONG_ROOT)
        if (currentClaim !== claim) return@synchronized Result.Refused(Refusal.CLAIM_RETIRED)
        if (retireOnReturn) currentClaim = null
        try {
            val matched = mutation(owner, claim.launchGeneration)
            if (!matched && retireOnFalse) currentClaim = null // a rejected bind may already invalidate owner authority
            Result.Applied(matched)
        } catch (_: Throwable) {
            currentClaim = null // unknown owner mutation; fail closed
            Result.Refused(Refusal.MUTATION_FAILED)
        }
    }

    private fun effect(caller: ProcessOwner, claim: LaunchClaim?, root: AppWideFactoryAdmission.LegacyRoot?,
                       host: Any?, owner: Any?): Effect = synchronized(monitor) {
        when {
            caller !== process || (claim != null && (claim.hostGeneration !== this ||
                claim.ownerIdentity !== ownerIdentity || claim.root !== root)) -> Effect.WRONG_IDENTITY
            released -> Effect.RELEASED
            lifecycleClearFailed && state != State.INVALIDATED -> Effect.CLEANUP_UNKNOWN
            state != State.ATTACHED_ACTIVE -> {
                if (completedClear != null && (claim == null || completedClear !== claim.clearAtCreation))
                    Effect.HOST_STALE_CLEARED
                else if (state == State.INVALIDATED || claim != null) Effect.CLEANUP_UNKNOWN
                else Effect.INACTIVE
            }
            claim != null && currentClaim !== claim -> {
                if (completedClear != null && completedClear !== claim.clearAtCreation) Effect.HOST_STALE_CLEARED
                else Effect.CLAIM_RETIRED
            }
            hostReference?.get() == null || ownerReference?.get() == null -> Effect.UNAVAILABLE
            hostReference?.get() !== host || ownerReference?.get() !== owner -> Effect.WRONG_IDENTITY
            else -> Effect.CURRENT
        }
    }

    private fun release(caller: ProcessOwner): Result<Unit> = synchronized(monitor) {
        if (caller !== process) return@synchronized Result.Refused(Refusal.WRONG_PROCESS)
        released = true
        state = State.INVALIDATED
        hostReference = null
        ownerReference = null
        currentClaim = null
        completedClear = null
        Result.Applied(Unit)
    }
}
