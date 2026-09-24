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
