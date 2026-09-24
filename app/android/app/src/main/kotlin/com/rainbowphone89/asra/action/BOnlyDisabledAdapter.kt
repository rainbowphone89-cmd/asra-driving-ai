package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.common.objects.KNPOI

/** Ephemeral per-attempt inputs. Never published in a result or retained by the adapter. */
internal class BOnlyPreparedGraph(
    val origin: KNPOI,
    val destination: KNPOI,
    val vias: MutableList<KNPOI>,
    val csId: String?,
) {
    override fun toString(): String = "BOnlyPreparedGraph(REDACTED)"
}

/** Exact D-121 graph mechanics, with String-only stages and fixed ordinary no-op. */
internal object BOnlyPreparedGraphFactory {
    internal data class Result(val graph: BOnlyPreparedGraph?, val reason: String?)
    fun prepare(
        record: BFactoryMechanicsInput,
        graphStageForTest: (String) -> Unit = {},
        projectionFaultForTest: BOnlyGraphProjectionFaultForTest =
            BOnlyGraphProjectionFaultForTest.NONE,
    ): Result {
        return try {
            if (record.profilePolicyVersion != BFactoryMechanicsInput.POLICY_VERSION ||
                record.originConstructorRecipeVersion !=
                    BOriginConstructorProjectionCharacterizer.RECIPE_VERSION ||
                record.submittedViasCount != 0 ||
                record.submittedViasPolicy != BFactoryMechanicsInput.ZERO_VIAS ||
                record.csIdPolicy != BFactoryMechanicsInput.NULL_CSID ||
                record.configurationApplication != BFactoryMechanicsInput.UNAPPLIED_CONFIG
            ) return Result(null, "GRAPH_POLICY_INVALID")

            val origin = BOriginConstructorProjectionCharacterizer.constructCheckedForAdapter(
                BOriginConstructorInput(
                    record.origin.convertedX, record.origin.convertedY,
                    record.originConstructorRecipeVersion,
                ),
                graphStageForTest,
                projectionFaultForTest,
            ) ?: return Result(null, "ORIGIN_PROJECTION_INVALID")
            val destinationResult = SupportedDestinationReconstructor.reconstructForAdapter(
                record.destination.projection,
                graphStageForTest,
                projectionFaultForTest,
            )
            if (!destinationResult.matched) return Result(null, "DESTINATION_PROJECTION_INVALID")
            val destination = destinationResult.poi ?: return Result(null, "DESTINATION_PROJECTION_INVALID")
            graphStageForTest("VIAS_CREATION")
            val vias = mutableListOf<KNPOI>()
            val csId: String? = null
            if (vias.isNotEmpty() || csId != null) return Result(null, "GRAPH_POLICY_INVALID")
            Result(BOnlyPreparedGraph(origin, destination, vias, csId), null)
        } catch (_: Exception) {
            return Result(null, "GRAPH_PREPARATION_EXCEPTION")
        }

    }
}

/** Explicit fake injection only. There is no production implementation or SDK bridge. */
internal fun interface BOnlyFakeFactoryPort {
    fun invoke(
        graph: BOnlyPreparedGraph,
        completion: (BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition,
    )
}

/** Fixed immutable fault choices; no mutable graph input is supplied to test scheduling code. */
internal enum class BOnlyGraphProjectionFaultForTest {
    NONE,
    ORIGIN_LINK_FILTER_MISMATCH,
    DESTINATION_LINK_FILTER_MISMATCH,
}

internal class BOnlyDisabledAdapter private constructor(
    private val owner: ActiveGuidanceObservationState,
    private val fakePort: BOnlyFakeFactoryPort,
    private val graphStageForTest: (String) -> Unit,
    private val projectionFaultForTest: BOnlyGraphProjectionFaultForTest,
) {
    companion object {
        /** Internal only; ordinary construction cannot supply scheduling code. */
        internal fun create(
            owner: ActiveGuidanceObservationState,
            fakePort: BOnlyFakeFactoryPort,
        ) = BOnlyDisabledAdapter(owner, fakePort, {}, BOnlyGraphProjectionFaultForTest.NONE)

        /** Deterministic graph-stage tests; never called by product source. */
        internal fun withGraphStageForTest(
            owner: ActiveGuidanceObservationState,
            fakePort: BOnlyFakeFactoryPort,
            stage: (String) -> Unit,
            projectionFault: BOnlyGraphProjectionFaultForTest =
                BOnlyGraphProjectionFaultForTest.NONE,
        ) = BOnlyDisabledAdapter(owner, fakePort, stage, projectionFault)
    }

    fun attempt(
        profileHandle: BFactoryMechanicsInputHandle,
        presentedProfile: BFactoryMechanicsInput,
        parentHandle: LivePlanningInputHandle,
        presentedParent: LivePlanningInputRecord,
        readSdk: () -> ActiveGuidanceSdkObservation,
    ): BOnlyDisabledAdapterResult {
        // This first check selects exact frozen scalars, but never authorizes a later call.
        val captured = owner.preflightBFactoryMechanicsInput(
            profileHandle, presentedProfile, parentHandle, presentedParent, readSdk,
        )
        if (captured.status != "B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY" ||
            captured.record !== presentedProfile || captured.handle !== profileHandle
        ) return rejected("AUTHORITY_NOT_CURRENT")

        val prepared = BOnlyPreparedGraphFactory.prepare(
            presentedProfile, graphStageForTest, projectionFaultForTest,
        )
        val graph = prepared.graph ?: return rejected(prepared.reason ?: "GRAPH_PREPARATION_EXCEPTION")

        // All graph work, including the only test stage before final entry, precedes
        // the existing synchronized owner operation. No stage seam is passed to it.
        try {
            graphStageForTest("BEFORE_FINAL_PREFLIGHT")
        } catch (_: Exception) {
            return rejected("GRAPH_PREPARATION_EXCEPTION")
        }
        val operation = owner.startBOnlyFakeOperation(
            profileHandle, presentedProfile, parentHandle, presentedParent, readSdk,
            BOnlyFakeExecutor { completion -> fakePort.invoke(graph, completion) },
        )
        return when (operation.status) {
            "B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY" ->
                BOnlyDisabledAdapterResult(
                    "B_DISABLED_ADAPTER_FAKE_COMPLETE_DIAGNOSTIC_ONLY",
                    operationHandle = operation.handle,
                )
            "B_FACTORY_OPERATION_PENDING" ->
                BOnlyDisabledAdapterResult(
                    "B_DISABLED_ADAPTER_FAKE_PENDING_DIAGNOSTIC_ONLY",
                    operationHandle = operation.handle,
                )
            else -> rejected(operation.reason ?: "OWNER_OPERATION_FAILED")
        }
    }

    private fun rejected(reason: String) =
        BOnlyDisabledAdapterResult("B_DISABLED_ADAPTER_REJECTED", reason)
}

/** Opaque owner-drain handle stays internal; textual diagnostics never render it. */
internal class BOnlyDisabledAdapterResult(
    val status: String,
    val reason: String? = null,
    val operationHandle: BOnlyFakeOperationHandle? = null,
) {
    val evidence: String? get() =
        if (status == "B_DISABLED_ADAPTER_FAKE_COMPLETE_DIAGNOSTIC_ONLY")
            "FAKE_STATE_MACHINE_ONLY" else null
    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val factoryAcceptanceProven: Boolean get() = false
    val fuelExecution: String get() = "OFF"
    override fun toString(): String = toSanitizedDiagnostic()
    fun toSanitizedDiagnostic(): String =
        "B_ONLY_DISABLED_ADAPTER\nstatus=$status\nreason=${reason ?: "NONE"}" +
            "\nevidence=${evidence ?: "NONE"}\nplanning_dispatch=false" +
            "\nexecution_authorized=false\nfactory_acceptance_proven=false" +
            "\nfuel_execution=OFF\nsame_context=SAME_CONTEXT_UNPROVEN" +
            "\natomicity=UNPROVEN"
}
