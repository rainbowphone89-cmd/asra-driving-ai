package com.rainbowphone89.asra.action

import java.util.concurrent.atomic.AtomicReference

/** SDK-free callback envelope. No mutable graph, callback argument or owner authority. */
internal data class BOnlyCallbackFacts(
    val errorPresent: Boolean,
    val tripPresent: Boolean,
    val activeTripAlias: Boolean,
    val contextApproved: Boolean,
)

internal enum class BOnlyReservation { RESERVED, DROPPED_DUPLICATE, DROPPED_STALE }

/** One cell linearizes reservation against absorbing, payload-free closure. */
internal class BOnlyFirstResponseMailbox(
    private val beforeCasForTest: () -> Unit = {},
) {
    private sealed interface State {
        data object Empty : State
        data class Reserved(val facts: BOnlyCallbackFacts) : State
        data object Closed : State
    }
    private val state = AtomicReference<State>(State.Empty)

    fun reserve(facts: BOnlyCallbackFacts): BOnlyReservation {
        if (state.get() !== State.Empty)
            return if (state.get() === State.Closed) BOnlyReservation.DROPPED_STALE
                else BOnlyReservation.DROPPED_DUPLICATE
        beforeCasForTest()
        if (!state.compareAndSet(State.Empty, State.Reserved(facts.copy())))
            return if (state.get() === State.Closed) BOnlyReservation.DROPPED_STALE
                else BOnlyReservation.DROPPED_DUPLICATE
        return if (state.get() === State.Closed) BOnlyReservation.DROPPED_STALE
            else BOnlyReservation.RESERVED
    }

    fun reserved(): BOnlyCallbackFacts? = (state.get() as? State.Reserved)?.facts
    fun retire() { state.getAndSet(State.Closed) }
    fun stateName(): String = when (state.get()) {
        State.Empty -> "EMPTY"
        is State.Reserved -> "RESERVED"
        State.Closed -> "CLOSED"
    }
    fun payloadRetained(): Boolean = state.get() is State.Reserved
}


/**
 * Real callback handoff only. A single atomic cell arbitrates the first facts,
 * drain-post outcome, owner completion, and terminal closure. The fake mailbox
 * above retains its original D-117 mechanics and typed evidence.
 */
internal class BOnlyScheduledCallbackHandoff {
    private sealed interface State {
        data object Empty : State
        data class Unresolved(val facts: BOnlyCallbackFacts) : State
        data class Scheduled(val facts: BOnlyCallbackFacts, val deliveryClaimed: Boolean = false) : State
        data object SchedulingFailed : State
        data object Completed : State
        data object Closed : State
    }
    internal enum class Completion { COMPLETED, UNRESOLVED, SCHEDULING_FAILED, STALE }
    internal enum class Delivery { ADMITTED, EARLY_FAILED, STALE }
    private val state = AtomicReference<State>(State.Empty)

    fun reserve(facts: BOnlyCallbackFacts): BOnlyReservation {
        val reserved = State.Unresolved(facts.copy())
        return if (state.compareAndSet(State.Empty, reserved)) BOnlyReservation.RESERVED
            else when (state.get()) {
                is State.Unresolved, is State.Scheduled -> BOnlyReservation.DROPPED_DUPLICATE
                else -> BOnlyReservation.DROPPED_STALE
            }
    }

    /** Invoked only by the first callback after its neutral post returns true. */
    fun schedulingSucceeded(): Boolean {
        while (true) {
            val before = state.get() as? State.Unresolved ?: return false
            if (state.compareAndSet(before, State.Scheduled(before.facts))) return true
        }
    }

    /** Post rejection/exception releases facts; no second callback can schedule. */
    fun schedulingFailed(): Boolean {
        while (true) {
            val before = state.get() as? State.Unresolved ?: return false
            if (state.compareAndSet(before, State.SchedulingFailed)) return true
        }
    }

    /**
     * The delivered callback notice and the post result arbitrate in this same cell.
     * An early notice consumes no owner authority and leaves no fact payload.
     */
    fun admitDelivery(): Delivery {
        while (true) {
            when (val before = state.get()) {
                is State.Unresolved ->
                    if (state.compareAndSet(before, State.SchedulingFailed))
                        return Delivery.EARLY_FAILED
                is State.Scheduled -> {
                    if (before.deliveryClaimed) return Delivery.STALE
                    if (state.compareAndSet(before, before.copy(deliveryClaimed = true)))
                        return Delivery.ADMITTED
                }
                else -> return Delivery.STALE
            }
        }
    }

    /** A local copy is only a candidate; it never authorizes owner publication. */
    fun candidateFacts(): BOnlyCallbackFacts? = when (val snapshot = state.get()) {
        is State.Unresolved -> snapshot.facts
        is State.Scheduled -> snapshot.facts
        else -> null
    }

    fun isSchedulingFailure(): Boolean = state.get() === State.SchedulingFailed

    /** The sole positive publication ticket. A stale owner-local fact cannot win. */
    fun complete(facts: BOnlyCallbackFacts): Completion {
        while (true) {
            when (val before = state.get()) {
                is State.Scheduled -> {
                    if (before.facts !== facts) return Completion.STALE
                    if (state.compareAndSet(before, State.Completed)) return Completion.COMPLETED
                }
                is State.Unresolved -> return Completion.UNRESOLVED
                State.SchedulingFailed -> return Completion.SCHEDULING_FAILED
                else -> return Completion.STALE
            }
        }
    }

    fun retire() { state.getAndSet(State.Closed) }
    internal fun stateName(): String = when (state.get()) {
        State.Empty -> "EMPTY"
        is State.Unresolved -> "UNRESOLVED"
        is State.Scheduled -> "SCHEDULED"
        State.SchedulingFailed -> "SCHEDULING_FAILED"
        State.Completed -> "COMPLETED"
        State.Closed -> "CLOSED"
    }
    internal fun payloadRetained(): Boolean =
        when (state.get()) {
            is State.Unresolved, is State.Scheduled -> true
            else -> false
        }
}

/** Shared mechanical phases; evidence labels stay in distinct typed wrappers. */
internal class BOnlyOperationPhase {
    var state: String = "INSTALLED"
        private set
    var invocationConsumed: Boolean = false
        private set
    fun issuing() { check(state == "INSTALLED"); invocationConsumed = true; state = "ISSUING" }
    fun returned() { if (state == "ISSUING") state = "AWAITING_CALLBACK" }
    fun complete() { if (state == "AWAITING_CALLBACK") state = "COMPLETE" }
    fun fail() { if (state != "COMPLETE") state = "FAILED" }
    fun invalidate() { if (state != "COMPLETE" && state != "FAILED") state = "INVALIDATED" }
}

/** Fail-closed four-way matrix, then top-level alias and callback context. */
internal fun bOnlyCallbackFailure(facts: BOnlyCallbackFacts): String? = when {
    facts.errorPresent && facts.tripPresent -> "ERROR_WITH_TRIP"
    facts.errorPresent -> "FACTORY_ERROR"
    !facts.tripPresent -> "MALFORMED_NULL_RESPONSE"
    facts.activeTripAlias -> "ACTIVE_TRIP_ALIAS"
    !facts.contextApproved -> "CONTEXT_NOT_APPROVED"
    else -> null
}
