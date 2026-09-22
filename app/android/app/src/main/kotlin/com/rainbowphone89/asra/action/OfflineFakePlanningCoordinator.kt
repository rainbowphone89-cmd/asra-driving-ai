package com.rainbowphone89.asra.action

/** Offline-only mechanics vocabulary. None of these types impersonates KNSDK objects. */
internal enum class FakePlanningSide { B, V }

internal enum class FakePlanningOperation { TRIP_CREATE, ROUTE }

internal enum class FakeCallbackDisposition {
    RESERVED,
    ACCEPTED,
    FAILED_CURRENT,
    DROPPED_DUPLICATE,
    DROPPED_STALE_OR_UNEXPECTED,
}

internal class FakeTripToken private constructor() {
    companion object {
        fun issueForTest(): FakeTripToken = FakeTripToken()
    }
}

internal class FakeRouteToken private constructor() {
    companion object {
        fun issueForTest(): FakeRouteToken = FakeRouteToken()
    }
}

internal data class FakeTargetProjection(
    val katecX: Int,
    val katecY: Int,
    val poiIdState: ActiveGuidanceReadState,
    val poiId: String?,
    val rpFlag: String,
    val linkFilterType: String,
    val destinationType: String,
)

internal data class FakeConfigurationBinding(
    val projection: ActiveGuidanceRouteConfigurationProjection,
    val reconstructionStatus: String,
    val priority: String,
    val avoidOptions: Int,
    val useMultiRoute: Boolean,
    val policyVersion: String,
)

internal data class FakePlanningInputShape(
    val originX: Int,
    val originY: Int,
    val destination: FakeTargetProjection,
    val stops: List<FakeTargetProjection>,
    val configuration: FakeConfigurationBinding,
)

internal data class FakePlanningInvocation(
    val side: FakePlanningSide,
    val operation: FakePlanningOperation,
    val input: FakePlanningInputShape,
    val tripToken: FakeTripToken?,
)

internal sealed class FakePlanningResponse

internal data class FakeTripCreationResponse(
    val tripToken: FakeTripToken?,
    val input: FakePlanningInputShape?,
    val error: Boolean = false,
) : FakePlanningResponse()

internal enum class FakeRouteFieldState { VALUE, UNREADABLE }

internal data class FakeRouteMetadata(
    val routeToken: FakeRouteToken,
    val priorityState: FakeRouteFieldState,
    val priority: String?,
    val avoidOptionsState: FakeRouteFieldState,
    val avoidOptions: Int?,
    val wellFormed: Boolean = true,
)

/** Defensively owns the route-list snapshot at response construction time. */
internal class FakeRouteResponse(
    val tripToken: FakeTripToken?,
    routes: List<FakeRouteMetadata>?,
    val error: Boolean = false,
) : FakePlanningResponse() {
    val routes: List<FakeRouteMetadata>? = routes?.map { it.copy() }
}

internal fun interface OfflineFakePlanningExecutor {
    fun invoke(
        invocation: FakePlanningInvocation,
        completion: (FakePlanningResponse) -> FakeCallbackDisposition,
    )
}

internal fun interface FakePlanningValidationSeam {
    fun before(stage: String)
}

internal data class FakePlanningResult(
    val status: String,
    val reason: String? = null,
    val evidence: String? = null,
    val bLifecycleComplete: Boolean = false,
    val vLifecycleComplete: Boolean = false,
    val uniqueOptionMatchComplete: Boolean = false,
    val callbackCorrelationComplete: Boolean = false,
) {
    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val fuelExecution: String get() = "OFF"
    val sameContext: String get() = "SAME_CONTEXT_UNPROVEN"
    val atomicity: String get() = "UNPROVEN"

    fun toSanitizedDiagnostic(): String = buildString {
        append("G6_FAKE_PLANNING_COORDINATOR")
        append("\nmode=OFFLINE_FAKE_EXECUTOR_ONLY")
        append("\nstatus=").append(status)
        append("\nreason=").append(reason ?: "NONE")
        append("\nevidence=").append(evidence ?: "NONE")
        append("\nb_fake_lifecycle_complete=").append(bLifecycleComplete)
        append("\nv_fake_lifecycle_complete=").append(vLifecycleComplete)
        append("\nunique_option_match_complete=").append(uniqueOptionMatchComplete)
        append("\ncallback_correlation_complete=").append(callbackCorrelationComplete)
        append("\ncurrently_owned=false")
        append("\nrequest_generation_present=false")
        append("\noperation_nonce_present=false")
        append("\nlease_present=false")
        append("\nsame_context=SAME_CONTEXT_UNPROVEN")
        append("\natomicity=UNPROVEN")
        append("\nplanning_dispatch=false")
        append("\nexecution_authorized=false")
        append("\nfuel_execution=OFF")
    }
}

internal interface OfflineFakePlanningOwnerPort {
    fun <T> withOwnerGuard(block: () -> T): T
    fun preflight(
        handle: PlanningRequestHandle,
        record: PlanningRequestRecord,
    ): PlanningBoundaryResult
    fun ownsCurrentRequest(
        handle: PlanningRequestHandle,
        record: PlanningRequestRecord,
    ): Boolean
    fun activeTripReference(
        handle: PlanningRequestHandle,
        record: PlanningRequestRecord,
    ): Any?
    fun failCurrentRequest(
        handle: PlanningRequestHandle,
        record: PlanningRequestRecord,
        reason: String,
    ): Boolean
}

/**
 * D-103 fake-only async owner. The D-101 coordinator owns this component and
 * supplies its exact private request/lease checks through [OfflineFakePlanningOwnerPort].
 */
internal class OfflineFakePlanningCoordinator(
    private val owner: OfflineFakePlanningOwnerPort,
) {
    private data class ExpectedOperation(
        val token: Any,
        val run: Run,
        val nonce: Long,
        val side: FakePlanningSide,
        val operation: FakePlanningOperation,
        val expectedState: String,
        var response: FakePlanningResponse? = null,
        var reserved: Boolean = false,
        var consumed: Boolean = false,
    )

    private data class Run(
        val token: Any,
        val handle: PlanningRequestHandle,
        val record: PlanningRequestRecord,
        val requestGeneration: Long,
        val executor: OfflineFakePlanningExecutor,
        val validationSeam: FakePlanningValidationSeam,
        var state: String = "INPUT_ADMITTED",
        var reason: String? = null,
        var expected: ExpectedOperation? = null,
        var issuing: ExpectedOperation? = null,
        var bTrip: FakeTripToken? = null,
        var vTrip: FakeTripToken? = null,
        var bRoute: FakeRouteMetadata? = null,
        var vRoute: FakeRouteMetadata? = null,
        var callbackAcceptedCount: Int = 0,
    )

    private var currentRun: Run? = null
    private var drivingRun: Run? = null
    private var nextOperationNonce = 0L
    private var operationCounterExhausted = false

    fun start(
        handle: PlanningRequestHandle,
        record: PlanningRequestRecord,
        executor: OfflineFakePlanningExecutor,
        validationSeam: FakePlanningValidationSeam = FakePlanningValidationSeam { _ -> },
    ): FakePlanningResult = owner.withOwnerGuard {
        if (drivingRun != null) return@withOwnerGuard rejected("OPERATION_IN_FLIGHT")
        if (operationCounterExhausted) return@withOwnerGuard rejected("OPERATION_NONCE_EXHAUSTED")
        if (currentRun != null) return@withOwnerGuard rejected("RUN_ALREADY_EXISTS")
        if (!owner.ownsCurrentRequest(handle, record)) {
            return@withOwnerGuard rejected("NOT_CURRENT_PRIVATE_REQUEST")
        }
        val preflight = owner.preflight(handle, record)
        if (preflight.status != "PREFLIGHT_VALID_DIAGNOSTIC_ONLY" ||
            !owner.ownsCurrentRequest(handle, record)
        ) {
            return@withOwnerGuard rejected(preflight.reason ?: preflight.status)
        }
        val run = Run(Any(), handle, record, record.requestGeneration, executor, validationSeam)
        currentRun = run
        drive(run)
        result(run)
    }

    fun status(): FakePlanningResult = owner.withOwnerGuard {
        currentRun?.let(::result) ?: FakePlanningResult("IDLE")
    }

    fun timeout(
        handle: PlanningRequestHandle,
        record: PlanningRequestRecord,
    ): FakePlanningResult = owner.withOwnerGuard {
        val run = currentRun
        if (run == null || run.handle !== handle || run.record !== record ||
            run.requestGeneration != record.requestGeneration
        ) return@withOwnerGuard FakePlanningResult("TIMEOUT_DROPPED_STALE")
        if (!ownsRun(run)) return@withOwnerGuard result(run)
        val check = owner.preflight(handle, record)
        if (check.status == "PREFLIGHT_VALID_DIAGNOSTIC_ONLY" && ownsRun(run)) {
            result(run)
        } else {
            synchronizeTerminalFromBoundary(run, check)
            result(run)
        }
    }

    fun onRequestInvalidated(record: PlanningRequestRecord?, reason: String) {
        val run = currentRun ?: return
        if (record !== run.record || isFailedOrInvalidated(run)) return
        run.state = "INVALIDATED_$reason"
        run.reason = reason
        retireExpected(run)
        clearSideResults(run)
    }

    fun onRequestFailed(record: PlanningRequestRecord?, reason: String) {
        val run = currentRun ?: return
        if (record !== run.record || isTerminal(run)) return
        run.state = "FAILED_$reason"
        run.reason = reason
        retireExpected(run)
        clearSideResults(run)
    }

    fun onRequestRetired(record: PlanningRequestRecord?, reason: String) {
        val run = currentRun ?: return
        if (record === run.record && !isFailedOrInvalidated(run)) {
            run.state = "INVALIDATED_$reason"
            run.reason = reason
            retireExpected(run)
            clearSideResults(run)
        }
        if (record === run.record) currentRun = null
    }

    fun seedOperationNonceForTest(value: Long) = owner.withOwnerGuard {
        check(currentRun == null && drivingRun == null && !operationCounterExhausted)
        require(value >= 0L)
        nextOperationNonce = value
    }

    private fun drive(run: Run) {
        if (drivingRun != null) return
        drivingRun = run
        try {
            while (ownsRun(run)) {
                val expected = run.expected
                if (expected != null) {
                    if (!expected.reserved || run.issuing === expected) return
                    processReserved(run, expected)
                    continue
                }

                when (run.state) {
                    "INPUT_ADMITTED" -> issue(run, FakePlanningSide.B, FakePlanningOperation.TRIP_CREATE)
                    "B_TRIP_CREATED" -> issue(run, FakePlanningSide.B, FakePlanningOperation.ROUTE)
                    "B_ROUTE_SUCCESS" -> issue(run, FakePlanningSide.V, FakePlanningOperation.TRIP_CREATE)
                    "V_TRIP_CREATED" -> issue(run, FakePlanningSide.V, FakePlanningOperation.ROUTE)
                    "V_ROUTE_SUCCESS" -> publishComplete(run)
                    else -> return
                }
            }
        } finally {
            if (drivingRun === run) drivingRun = null
        }
    }

    private fun issue(
        run: Run,
        side: FakePlanningSide,
        operation: FakePlanningOperation,
    ) {
        if (!requirePreflight(run)) return
        val nonce = allocateOperationNonce()
        if (nonce == null) {
            operationCounterExhausted = true
            failRun(run, "OPERATION_NONCE_EXHAUSTED")
            return
        }
        val state = when (side to operation) {
            FakePlanningSide.B to FakePlanningOperation.TRIP_CREATE -> "B_TRIP_CREATING"
            FakePlanningSide.B to FakePlanningOperation.ROUTE -> "B_ROUTE_DISPATCHED"
            FakePlanningSide.V to FakePlanningOperation.TRIP_CREATE -> "V_TRIP_CREATING"
            FakePlanningSide.V to FakePlanningOperation.ROUTE -> "V_ROUTE_DISPATCHED"
            else -> error("unsupported fake operation")
        }
        run.state = state
        val expected = ExpectedOperation(Any(), run, nonce, side, operation, state)
        run.expected = expected
        run.issuing = expected
        val invocation = FakePlanningInvocation(
            side,
            operation,
            expectedShape(run.record, side),
            if (operation == FakePlanningOperation.ROUTE) tripFor(run, side) else null,
        )
        try {
            run.executor.invoke(invocation) { response -> deliver(expected, response) }
        } catch (_: Exception) {
            if (ownsExpected(run, expected)) failRun(run, "INVOCATION_EXCEPTION")
        } finally {
            if (run.issuing === expected) run.issuing = null
        }
    }

    private fun deliver(
        expected: ExpectedOperation,
        response: FakePlanningResponse,
    ): FakeCallbackDisposition = owner.withOwnerGuard {
        if (expected.reserved || expected.consumed) {
            return@withOwnerGuard FakeCallbackDisposition.DROPPED_DUPLICATE
        }
        val run = currentRun
        if (run !== expected.run || !ownsExpected(run, expected)) {
            return@withOwnerGuard FakeCallbackDisposition.DROPPED_STALE_OR_UNEXPECTED
        }
        expected.reserved = true
        expected.response = response
        if (run.issuing === expected || drivingRun === run) {
            return@withOwnerGuard FakeCallbackDisposition.RESERVED
        }
        drive(run)
        when {
            expected.consumed && run.reason == null -> FakeCallbackDisposition.ACCEPTED
            expected.consumed -> FakeCallbackDisposition.FAILED_CURRENT
            else -> FakeCallbackDisposition.DROPPED_STALE_OR_UNEXPECTED
        }
    }

    private fun processReserved(run: Run, expected: ExpectedOperation) {
        if (!ownsExpected(run, expected) || !requirePreflight(run)) return
        try {
            run.validationSeam.before(
                "${expected.side.name}_${expected.operation.name}_CALLBACK",
            )
            if (!ownsExpected(run, expected)) return
            val response = expected.response ?: run {
                failRun(run, "MALFORMED_RESPONSE")
                return
            }
            val accepted = when (expected.operation) {
                FakePlanningOperation.TRIP_CREATE -> acceptTrip(run, expected, response)
                FakePlanningOperation.ROUTE -> acceptRoute(run, expected, response)
            }
            if (!accepted || !ownsExpected(run, expected)) return
            if (!requirePreflight(run) || !ownsExpected(run, expected)) return
            expected.consumed = true
            run.expected = null
            run.callbackAcceptedCount += 1
            run.state = when (expected.side to expected.operation) {
                FakePlanningSide.B to FakePlanningOperation.TRIP_CREATE -> "B_TRIP_CREATED"
                FakePlanningSide.B to FakePlanningOperation.ROUTE -> "B_ROUTE_SUCCESS"
                FakePlanningSide.V to FakePlanningOperation.TRIP_CREATE -> "V_TRIP_CREATED"
                FakePlanningSide.V to FakePlanningOperation.ROUTE -> "V_ROUTE_SUCCESS"
                else -> error("unsupported fake completion")
            }
        } catch (_: Exception) {
            if (ownsExpected(run, expected)) failRun(run, "CALLBACK_EXCEPTION")
        }
    }

    private fun acceptTrip(
        run: Run,
        expected: ExpectedOperation,
        response: FakePlanningResponse,
    ): Boolean {
        val trip = response as? FakeTripCreationResponse
            ?: return failAndFalse(run, "MALFORMED_TRIP_RESPONSE")
        if (trip.error || trip.tripToken == null || trip.input == null) {
            return failAndFalse(run, "TRIP_RESPONSE_INVALID")
        }
        val token = trip.tripToken
        if (token === owner.activeTripReference(run.handle, run.record)) {
            return failAndFalse(run, "ACTIVE_TRIP_ALIAS")
        }
        if (expected.side == FakePlanningSide.V && token === run.bTrip) {
            return failAndFalse(run, "B_V_TRIP_ALIAS")
        }
        if (trip.input != expectedShape(run.record, expected.side)) {
            return failAndFalse(run, "INPUT_SHAPE_MISMATCH")
        }
        run.validationSeam.before("${expected.side.name}_PREPARATION_READBACK")
        if (!ownsExpected(run, expected)) return false
        if (expected.side == FakePlanningSide.B) run.bTrip = token else run.vTrip = token
        return true
    }

    private fun acceptRoute(
        run: Run,
        expected: ExpectedOperation,
        response: FakePlanningResponse,
    ): Boolean {
        val route = response as? FakeRouteResponse
            ?: return failAndFalse(run, "MALFORMED_ROUTE_RESPONSE")
        val ownedTrip = tripFor(run, expected.side)
        if (route.error || route.tripToken == null || route.tripToken !== ownedTrip) {
            return failAndFalse(run, "ROUTE_TRIP_MISMATCH")
        }
        val routes = route.routes ?: return failAndFalse(run, "ROUTE_RESPONSE_INVALID")
        if (routes.isEmpty()) return failAndFalse(run, "ROUTE_RESPONSE_EMPTY")
        if (routes.any {
                !it.wellFormed ||
                    it.priorityState != FakeRouteFieldState.VALUE || it.priority == null ||
                    it.avoidOptionsState != FakeRouteFieldState.VALUE || it.avoidOptions == null
            }
        ) return failAndFalse(run, "ROUTE_METADATA_UNREADABLE")
        val config = run.record.configuration
        val matches = routes.filter {
            it.priority == config.routePriority && it.avoidOptions == config.avoidOptions
        }
        if (matches.isEmpty()) return failAndFalse(run, "ROUTE_OPTION_MATCH_MISSING")
        if (matches.size != 1) return failAndFalse(run, "AMBIGUOUS_ROUTE_RESPONSE")
        val selected = matches.single().copy()
        if (expected.side == FakePlanningSide.B) run.bRoute = selected else run.vRoute = selected
        return true
    }

    private fun publishComplete(run: Run) {
        if (!requirePreflight(run) || !ownsRun(run)) return
        if (run.bTrip == null || run.vTrip == null || run.bRoute == null || run.vRoute == null ||
            run.callbackAcceptedCount != 4
        ) {
            failRun(run, "PAIR_INCOMPLETE")
            return
        }
        run.state = "PAIR_MECHANICS_COMPLETE"
    }

    private fun requirePreflight(run: Run): Boolean {
        if (!ownsRun(run)) return false
        val check = owner.preflight(run.handle, run.record)
        if (check.status == "PREFLIGHT_VALID_DIAGNOSTIC_ONLY" && ownsRun(run)) return true
        synchronizeTerminalFromBoundary(run, check)
        return false
    }

    private fun synchronizeTerminalFromBoundary(run: Run, check: PlanningBoundaryResult) {
        if (currentRun !== run || isTerminal(run)) return
        run.state = when {
            check.status.startsWith("INVALIDATED_") -> check.status
            check.status.startsWith("FAILED_") -> check.status
            else -> "FAILED_PREFLIGHT_REJECTED"
        }
        run.reason = check.reason ?: check.status
        retireExpected(run)
        clearSideResults(run)
    }

    private fun failRun(run: Run, reason: String) {
        if (currentRun !== run || isTerminal(run)) return
        if (!owner.failCurrentRequest(run.handle, run.record, reason)) return
        run.state = "FAILED_$reason"
        run.reason = reason
        retireExpected(run)
        clearSideResults(run)
    }

    private fun failAndFalse(run: Run, reason: String): Boolean {
        failRun(run, reason)
        return false
    }

    private fun ownsRun(run: Run): Boolean =
        currentRun === run && !isTerminal(run) &&
            run.record.requestGeneration == run.requestGeneration &&
            owner.ownsCurrentRequest(run.handle, run.record)

    private fun ownsExpected(run: Run, expected: ExpectedOperation): Boolean =
        ownsRun(run) && expected.run === run &&
            run.expected === expected && run.state == expected.expectedState &&
            expected.nonce > 0L

    private fun isTerminal(run: Run): Boolean =
        run.state == "PAIR_MECHANICS_COMPLETE" ||
            run.state.startsWith("INVALIDATED_") || run.state.startsWith("FAILED_")

    private fun isFailedOrInvalidated(run: Run): Boolean =
        run.state.startsWith("INVALIDATED_") || run.state.startsWith("FAILED_")

    private fun retireExpected(run: Run) {
        run.expected?.consumed = true
        run.expected = null
        run.issuing = null
    }

    private fun clearSideResults(run: Run) {
        run.bTrip = null
        run.vTrip = null
        run.bRoute = null
        run.vRoute = null
    }

    private fun tripFor(run: Run, side: FakePlanningSide): FakeTripToken? =
        if (side == FakePlanningSide.B) run.bTrip else run.vTrip

    private fun allocateOperationNonce(): Long? {
        if (nextOperationNonce >= Long.MAX_VALUE - 1L) return null
        nextOperationNonce += 1L
        return nextOperationNonce
    }

    private fun expectedShape(
        record: PlanningRequestRecord,
        side: FakePlanningSide,
    ): FakePlanningInputShape {
        val destination = record.destination.projection.toFakeTarget()
        val station = FakeTargetProjection(
            record.station.katecX,
            record.station.katecY,
            ActiveGuidanceReadState.VALUE,
            record.station.poiId,
            record.station.rpFlag,
            record.station.linkFilterType,
            record.station.destinationType,
        )
        return FakePlanningInputShape(
            record.origin.convertedX,
            record.origin.convertedY,
            destination,
            if (side == FakePlanningSide.B) emptyList() else listOf(station),
            FakeConfigurationBinding(
                record.configuration.projection,
                record.configuration.reconstructionStatus,
                record.configuration.routePriority,
                record.configuration.avoidOptions,
                record.configuration.useMultiRoute,
                record.configuration.policyVersion,
            ),
        )
    }

    private fun ActiveGuidancePoiObservation.toFakeTarget() = FakeTargetProjection(
        katecX.value!!,
        katecY.value!!,
        poiId.state,
        poiId.value,
        rpFlag.value!!,
        linkFilterType.value!!,
        destinationType.value!!,
    )

    private fun result(run: Run): FakePlanningResult {
        val complete = run.state == "PAIR_MECHANICS_COMPLETE"
        return FakePlanningResult(
            status = run.state,
            reason = run.reason,
            evidence = if (complete) "FAKE_STATE_MACHINE_ONLY" else null,
            bLifecycleComplete = complete,
            vLifecycleComplete = complete,
            uniqueOptionMatchComplete = complete,
            callbackCorrelationComplete = complete && run.callbackAcceptedCount == 4,
        )
    }

    private fun rejected(reason: String) = FakePlanningResult(
        status = "FAKE_START_REJECTED",
        reason = reason,
    )
}
