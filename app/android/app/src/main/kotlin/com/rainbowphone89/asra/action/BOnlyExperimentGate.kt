package com.rainbowphone89.asra.action

import java.util.concurrent.atomic.AtomicReference

/** Exact reference binding; source/build/SDK authorization fields are intentionally
 * unavailable because no executable authorization or issuer exists in this slice. */
internal class BOnlyExperimentBinding private constructor(
    val owner: ActiveGuidanceObservationState,
    val profile: BFactoryMechanicsInput,
    val readiness: BOnlySdkReadiness,
    val process: Any,
    val policy: Any,
) {
    companion object {
        internal fun isolatedTest(
            owner: ActiveGuidanceObservationState, profile: BFactoryMechanicsInput,
            readiness: BOnlySdkReadiness, process: Any, policy: Any,
        ) = BOnlyExperimentBinding(owner, profile, readiness, process, policy)
    }
}

/** Production singleton is permanently unavailable in this build. */
internal class BOnlyExperimentGate private constructor(private val testRealm: Boolean) {
    private sealed interface State {
        data object Unavailable : State
        data class Armed(val binding: BOnlyExperimentBinding) : State
        data object Consumed : State
        data object Closed : State
    }
    private val state = AtomicReference<State>(State.Unavailable)
    internal fun isTestRealm() = testRealm
    internal fun consume(binding: BOnlyExperimentBinding): Boolean {
        if (!testRealm) return false
        val snapshot = state.get() as? State.Armed ?: return false
        if (snapshot.binding !== binding) return false
        return state.compareAndSet(snapshot, State.Consumed)
    }
    internal fun close() {
        while (true) {
            val before = state.get()
            if (before === State.Closed || before === State.Consumed) return
            if (state.compareAndSet(before, State.Closed)) return
        }
    }
    internal fun stateName(): String = when (state.get()) {
        State.Unavailable -> "UNAVAILABLE"
        is State.Armed -> "ARMED"
        State.Consumed -> "CONSUMED"
        State.Closed -> "CLOSED"
    }
    private fun armIsolated(binding: BOnlyExperimentBinding): Boolean =
        testRealm && state.compareAndSet(State.Unavailable, State.Armed(binding))

    companion object {
        private val production = BOnlyExperimentGate(false)
        internal fun dormantProduction(): BOnlyExperimentGate = production
        internal fun isolatedTest(binding: BOnlyExperimentBinding): BOnlyExperimentGate =
            BOnlyExperimentGate(true).also { check(it.armIsolated(binding)) }
        internal fun unavailableTestProcess(): BOnlyExperimentGate = BOnlyExperimentGate(true)
    }
}
