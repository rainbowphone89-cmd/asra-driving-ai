package com.rainbowphone89.asra.action

import android.os.Handler
import android.os.Looper
import com.kakaomobility.knsdk.KNSDK
import java.util.concurrent.atomic.AtomicReference

/** Distinct real-bridge diagnostic. Never a planning or execution capability. */
internal data class BOnlyRealOperationResult(
    val status: String,
    val reason: String? = null,
    val handle: BOnlyRealOperationHandle? = null,
) {
    val evidence: String? get() =
        if (status == "B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY")
            "REAL_BRIDGE_DIAGNOSTIC_ONLY" else null
    val planningDispatch get() = false
    val executionAuthorized get() = false
    val factoryAcceptanceProven get() = false
    val fuelExecution get() = "OFF"
    val sameContext get() = "SAME_CONTEXT_UNPROVEN"
    val atomicity get() = "UNPROVEN"
    override fun toString(): String =
        "B_ONLY_REAL_OPERATION\nstatus=$status\nreason=${reason ?: "NONE"}" +
            "\nevidence=${evidence ?: "NONE"}\nplanning_dispatch=false" +
            "\nexecution_authorized=false\nfactory_acceptance_proven=false" +
            "\nfuel_execution=OFF\nsame_context=SAME_CONTEXT_UNPROVEN\natomicity=UNPROVEN"
}

internal class BOnlyRealOperationHandle private constructor(private val token: Any) {
    internal fun matches(exact: Any) = token === exact
    override fun toString() = "BOnlyRealOperationHandle(REDACTED)"
    companion object {
        internal fun issue(token: Any) = BOnlyRealOperationHandle(token)
    }
}

/** Only the test realm can supply an invoker. The ordinary receiver is fixed below. */
internal fun interface BOnlyRealCall {
    fun invoke(graph: BOnlyPreparedGraph, completion: (Any?, Any?) -> Unit)
}

internal interface BOnlyRealTiming {
    fun onMain(): Boolean
    fun scheduleDrain(delivery: BOnlyRealDrainDelivery): Boolean
    fun scheduleTimeout(handle: BOnlyRealOperationHandle, delayMillis: Long): Boolean
}

/**
 * Neutral scheduler notification. Neither this object nor the handoff holds
 * the owner, operation, graph, candidate or error. The owner is supplied only
 * at the actual delivery point.
 */
internal class BOnlyRealDrainDelivery(
    private val handoff: BOnlyScheduledCallbackHandoff,
    val handle: BOnlyRealOperationHandle,
) {
    fun deliver(owner: ActiveGuidanceObservationState): BOnlyRealOperationResult? =
        when (handoff.admitDelivery()) {
            BOnlyScheduledCallbackHandoff.Delivery.ADMITTED ->
                owner.drainAdmittedBOnlyRealOperation(handle, handoff)
            BOnlyScheduledCallbackHandoff.Delivery.EARLY_FAILED ->
                owner.drainBOnlyRealOperation(handle)
            BOnlyScheduledCallbackHandoff.Delivery.STALE -> null
        }
}

/**
 * The raw completion receiver retains only these four callback inputs.
 * In particular it has no reference to the retired operation, its parent,
 * profile, graph, gate, readiness, or binding.
 */
internal class BOnlyRealCallbackIngress(
    private val handoff: BOnlyScheduledCallbackHandoff,
    private val comparator: AtomicReference<Any?>,
    private val handle: BOnlyRealOperationHandle,
    private val timing: BOnlyRealTiming,
) {
    fun receive(error: Any?, candidate: Any?) {
        // A read already in progress can keep this local A until this call returns.
        val capturedA = comparator.get()
        val facts = BOnlyCallbackFacts(
            error != null, candidate != null,
            candidate != null && capturedA != null && candidate === capturedA,
            timing.onMain(),
        )
        if (handoff.reserve(facts) == BOnlyReservation.RESERVED) {
            // Only an opaque handle is posted; raw callback arguments remain local.
            val posted = try {
                timing.scheduleDrain(BOnlyRealDrainDelivery(handoff, handle))
            } catch (_: Exception) {
                false
            }
            if (posted) handoff.schedulingSucceeded()
            else handoff.schedulingFailed()
        }
    }
}

internal class BOnlyRealFactoryBridge private constructor(
    private val owner: ActiveGuidanceObservationState,
    private val gate: BOnlyExperimentGate,
    private val call: BOnlyRealCall,
    private val timing: BOnlyRealTiming,
    private val testRealm: Boolean,
) {
    companion object {
        /** No product caller, readiness producer, or permit issuer exists. */
        internal fun createDormant(owner: ActiveGuidanceObservationState): BOnlyRealFactoryBridge {
            val handler = Handler(Looper.getMainLooper())
            val timing = object : BOnlyRealTiming {
                override fun onMain() = Looper.myLooper() === Looper.getMainLooper()
                override fun scheduleDrain(delivery: BOnlyRealDrainDelivery) =
                    handler.post { delivery.deliver(owner) }
                override fun scheduleTimeout(handle: BOnlyRealOperationHandle, delayMillis: Long) =
                    handler.postDelayed({ owner.drainBOnlyRealTimeout(handle) }, delayMillis)
            }
            return BOnlyRealFactoryBridge(
                owner, BOnlyExperimentGate.dormantProduction(),
                BOnlyRealCall { graph, completion ->
                    KNSDK.makeTripWithStart(
                        graph.origin, graph.destination, graph.vias, graph.csId,
                    ) { error, trip -> completion(error, trip) }
                }, timing, false,
            )
        }

        /** Isolated simulated call realm; never receives the production gate or receiver. */
        internal fun isolatedTest(
            owner: ActiveGuidanceObservationState,
            gate: BOnlyExperimentGate,
            call: BOnlyRealCall,
            timing: BOnlyRealTiming,
        ) = BOnlyRealFactoryBridge(owner, gate, call, timing, true)
    }

    fun attempt(
        profileHandle: BFactoryMechanicsInputHandle,
        presentedProfile: BFactoryMechanicsInput,
        parentHandle: LivePlanningInputHandle,
        presentedParent: LivePlanningInputRecord,
        readSdk: () -> ActiveGuidanceSdkObservation,
        readiness: BOnlySdkReadiness?,
        binding: BOnlyExperimentBinding?,
    ): BOnlyRealOperationResult {
        if (readiness == null || binding == null ||
            (testRealm != gate.isTestRealm()) ||
            !timing.onMain() || !readiness.isCurrent(owner)
        ) return BOnlyRealOperationResult("B_FACTORY_REAL_REJECTED", "READINESS_OR_CONTEXT_UNAVAILABLE")
        val captured = owner.preflightBFactoryMechanicsInput(
            profileHandle, presentedProfile, parentHandle, presentedParent, readSdk,
        )
        if (captured.status != "B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY" ||
            captured.record !== presentedProfile || captured.handle !== profileHandle
        ) return BOnlyRealOperationResult("B_FACTORY_REAL_REJECTED", "PROFILE_NOT_CURRENT")
        val graphResult = BOnlyPreparedGraphFactory.prepare(presentedProfile)
        val graph = graphResult.graph ?: return BOnlyRealOperationResult(
            "B_FACTORY_REAL_REJECTED", graphResult.reason,
        )
        return owner.startBOnlyRealOperation(
            profileHandle, presentedProfile, parentHandle, presentedParent, readSdk,
            graph, readiness, binding, gate, timing, call,
        )
    }
}
