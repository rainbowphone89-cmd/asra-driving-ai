package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.KNRouteAvoidOption
import com.kakaomobility.knsdk.KNRoutePriority
import java.util.UUID

/** D-099 is deliberately unavailable to default/current/live callers. */
enum class PlanningBoundaryInvocationMode {
    OFFLINE_SYNTHETIC_TEST,
    DEFAULT,
    CURRENT_LIVE,
}

data class PlanningBoundaryClockSample(
    val epoch: String,
    val monotonicNanos: Long,
)

fun interface PlanningBoundaryClock {
    fun sample(): PlanningBoundaryClockSample
}

/** Test-only seam around the unchanged offline admission adapters. */
fun interface PlanningBoundaryValidationSeam {
    fun before(stage: String)
}

/**
 * Test-only observer-owner seam. Both reads and the coordinator transition run
 * inside this one owner guard. It is not wired to live observation in D-099.
 */
interface PlanningBoundaryGuardedReader {
    fun <T> withOwnerGuard(block: () -> T): T
    fun readUnderOwnerGuard(): PlanningBoundaryObservation
}

data class PlanningBoundaryObservation(
    val observerOwnerReference: Any,
    val continuityState: String,
    val launchBinding: String,
    val pendingLaunchGeneration: Long?,
    val boundGuidanceGeneration: Long?,
    val guidanceStartObserved: Boolean,
    val header: ActiveGuidanceObservationHeader,
    val activeTripReference: Any?,
    val activeRouteReferences: List<Any>,
    val launchTarget: ActiveGuidancePoiObservation,
    val currentTarget: ActiveGuidancePoiObservation,
    val launchStopsExplicitlyEmpty: Boolean,
    val vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
    val passedVias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
    val startConfiguration: ActiveGuidanceConfigurationObservation,
    val currentConfiguration: ActiveGuidanceConfigurationObservation,
    val originKatecX: ActiveGuidanceRead<Double>,
    val originKatecY: ActiveGuidanceRead<Double>,
    val remainDist: ActiveGuidanceRemainingObservation,
    val remainTime: ActiveGuidanceRemainingObservation,
)

data class PlanningBoundaryInput(
    val stationEvidence: FuelStationEvidence,
    val engineeringBudgetNanos: Long?,
    val sdkVersion: String,
    val boundaryPolicyVersion: String,
    val destinationPolicyVersion: String,
    val originPolicyVersion: String,
    val configurationPolicyVersion: String,
    val stationPolicyVersion: String,
    val fixtureClassVersion: String,
)

enum class PlanningRequestInvalidationEvent {
    LIFECYCLE_GAP,
    GUIDANCE_STOP_OR_END,
    SDK_RESET_OR_PROCESS_CHANGE,
    NEW_LAUNCH,
    TRIP_REPLACEMENT,
    TARGET_CHANGE,
    STOP_CONTRADICTION,
    CONFIG_CHANGE,
    OPTIONS_CHANGE,
    ROUTE_CHECK,
    ROUTE_CHANGE,
    ROUTE_UPDATE,
    OUT_OF_ROUTE,
    PROGRESS_UPDATE,
    ANY_LOCATION_UPDATE,
    OBSERVATION_GENERATION_CHANGE,
    NEWER_REQUEST,
    S_EVIDENCE_CHANGE,
    CLOCK_EPOCH_DISCONTINUITY,
    DEADLINE_EXPIRED,
}

data class PlanningLineageRecord(
    val processEpoch: String,
    val launchGeneration: Long,
    val boundGuidanceGeneration: Long,
    val observationGeneration: Long,
    val guidanceEpoch: Long,
    val routeEpoch: Long,
    val locationSequence: Long,
    val progressSequence: Long,
    val lifecycleEpoch: Long,
)

data class PlanningNoWaypointRecord(
    val continuityState: String,
    val launchBinding: String,
    val launchStopsExplicitlyEmpty: Boolean,
    val viasState: ActiveGuidanceReadState,
    val viasCount: Int?,
    val passedViasState: ActiveGuidanceReadState,
    val passedViasCount: Int?,
    val admitted: Boolean,
)

data class PlanningDestinationRecord(
    val projection: ActiveGuidancePoiObservation,
    val admissionStatus: String,
    val policyVersion: String,
)

data class PlanningOriginRecord(
    val sourceX: Double,
    val sourceY: Double,
    val convertedX: Int,
    val convertedY: Int,
    val errorX: Double,
    val errorY: Double,
    val policyVersion: String,
)

data class PlanningConfigurationRecord(
    val projection: ActiveGuidanceRouteConfigurationProjection,
    val reconstructionStatus: String,
    val routePriority: String,
    val avoidOptions: Int,
    val useMultiRoute: Boolean,
    val policyVersion: String,
)

data class PlanningStationRecord(
    val scope: FuelStationEvidenceScope,
    val sourceKind: FuelStationEvidenceSourceKind,
    val sourceNamespace: FuelStationProviderNamespace,
    val validityState: FuelStationValidityState,
    val observationKey: String,
    val evidenceReferenceCount: Int,
    val evidenceReferencesCanonical: String,
    val intendedNamespace: FuelStationProviderNamespace,
    val intendedProviderIdState: FuelStationCopiedState,
    val intendedProviderId: String?,
    val intendedKnsdkPoiIdState: FuelStationCopiedState,
    val intendedKnsdkPoiId: String?,
    val resultNamespace: FuelStationProviderNamespace,
    val resultPoiIdState: FuelStationCopiedState,
    val resultPoiId: String?,
    val identityState: FuelStationIdentityState,
    val selectedCandidateCount: Int,
    val facilityKatecXState: FuelStationCopiedState,
    val facilityKatecX: Int?,
    val facilityKatecYState: FuelStationCopiedState,
    val facilityKatecY: Int?,
    val facilityResponseMembership: Boolean,
    val entranceState: FuelStationAssociationState,
    val associatedGuideCount: Int,
    val selectedGuideOrdinalState: FuelStationCopiedState,
    val selectedGuideOrdinal: Int?,
    val entranceLabelState: FuelStationCopiedState,
    val entranceLabel: String?,
    val entranceKatecXState: FuelStationCopiedState,
    val entranceKatecX: Int?,
    val entranceKatecYState: FuelStationCopiedState,
    val entranceKatecY: Int?,
    val entranceRpFlagState: FuelStationCopiedState,
    val entranceRpFlag: String?,
    val entranceBelongsToSelectedResult: Boolean,
    val queryOperation: FuelStationProviderOperation,
    val queryCategoryCode: Int,
    val requestedProduct: FuelProduct,
    val queryFuel: FuelStationQueryFuel,
    val queryResponseSucceeded: Boolean,
    val queryResultMembership: Boolean,
    val katecX: Int,
    val katecY: Int,
    val poiId: String,
    val rpFlag: String,
    val linkFilterType: String,
    val destinationType: String,
    val sdkVersion: String,
    val policyVersion: String,
    val fixtureClassVersion: String,
)

data class PlanningActiveRemainingRecord(
    val distanceState: ActiveGuidanceReadState,
    val distanceMetres: Int?,
    val timeState: ActiveGuidanceReadState,
    val timeSeconds: Int?,
    val provenance: String = "SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY",
    val comparisonAuthority: String = "A_UNCOMPARABLE_TO_FRESH_PLANS",
)

/** Scalar/value-only record. Reference identity lives only in the private lease. */
data class PlanningRequestRecord(
    val requestGeneration: Long,
    val requestOwnerEpoch: String,
    val clockEpoch: String,
    val createdMonotonicNanos: Long,
    val deadlineMonotonicNanos: Long,
    val engineeringBudgetNanos: Long,
    val lineage: PlanningLineageRecord,
    val noWaypoint: PlanningNoWaypointRecord,
    val destination: PlanningDestinationRecord,
    val origin: PlanningOriginRecord,
    val configuration: PlanningConfigurationRecord,
    val station: PlanningStationRecord,
    val activeRemaining: PlanningActiveRemainingRecord,
    val sdkVersion: String,
    val boundaryPolicyVersion: String,
    val sameContext: String = "SAME_CONTEXT_UNPROVEN",
    val atomicity: String = "UNPROVEN",
) {
    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val fuelExecution: String get() = "OFF"
}

internal class PlanningRequestHandle private constructor(
    private val coordinatorToken: Any,
    private val leaseToken: Any,
    val generation: Long,
) {
    internal fun matches(owner: Any, lease: Any, expectedGeneration: Long): Boolean =
        coordinatorToken === owner && leaseToken === lease && generation == expectedGeneration

    companion object {
        internal fun issue(owner: Any, lease: Any, generation: Long) =
            PlanningRequestHandle(owner, lease, generation)
    }
}

class PlanningBoundaryResult internal constructor(
    val status: String,
    val reason: String? = null,
    val record: PlanningRequestRecord? = null,
    internal val handle: PlanningRequestHandle? = null,
) {
    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val fuelExecution: String get() = "OFF"

    fun toSanitizedDiagnostic(): String = buildString {
        append("G6_REQUEST_BOUNDARY")
        append("\nmode=NO_DISPATCH_DIAGNOSTIC")
        append("\nstatus=").append(status)
        append("\nreason=").append(reason ?: "NONE")
        append("\nrequest_generation_present=").append(record != null)
        append("\nscope=").append(record?.station?.scope ?: "NOT_ADMITTED")
        append("\ncaptured_lineage_present=").append(record != null)
        append("\ncaptured_no_waypoint_admitted=").append(record?.noWaypoint?.admitted == true)
        append("\ncaptured_d_admitted=").append(record != null)
        append("\ncaptured_o_admitted=").append(record != null)
        append("\ncaptured_config_admitted=").append(record != null)
        append("\ncaptured_s_admitted=").append(record != null)
        // A detached result cannot prove the coordinator's current private ownership.
        append("\ncurrently_owned=false")
        append("\ntrip_reference_currently_bound=false")
        append("\nroute_reference_currently_bound=false")
        append("\ndeadline_currently_valid=false")
        append("\npreflight_currently_valid=false")
        append("\nsame_context=SAME_CONTEXT_UNPROVEN")
        append("\natomicity=UNPROVEN")
        append("\nplanning_dispatch=false")
        append("\nexecution_authorized=false")
        append("\nfuel_execution=OFF")
    }
}

/**
 * D-099 offline-only request owner. There is intentionally no planning or
 * provider interface in this type.
 */
class PlanningRequestCoordinator(
    private val invocationMode: PlanningBoundaryInvocationMode,
    private val reader: PlanningBoundaryGuardedReader,
    private val clock: PlanningBoundaryClock,
    private val validationSeam: PlanningBoundaryValidationSeam =
        PlanningBoundaryValidationSeam { _ -> },
) {
    private data class Lease(
        val token: Any,
        val observerOwnerReference: Any,
        val activeTripReference: Any,
        val activeRouteReference: Any,
        val generation: Long,
    )

    private enum class AttemptKind { ADMISSION, PREFLIGHT }

    private data class Attempt(
        val token: Any,
        val ownerToken: Any,
        val ordinal: Long,
        val kind: AttemptKind,
        var generation: Long? = null,
        var record: PlanningRequestRecord? = null,
        var lease: Lease? = null,
        var expectedState: String = "IDLE",
        var expectedEventSequence: Long = 0L,
    )

    private val coordinatorToken = Any()
    private val requestOwnerEpoch = UUID.randomUUID().toString()
    private var nextGeneration = 0L
    private var state = "IDLE"
    private var currentRecord: PlanningRequestRecord? = null
    private var currentLease: Lease? = null
    private var terminalReason: String? = null
    private var eventSequence = 0L
    private var attemptSequence = 0L
    private var inFlightAttempt: Attempt? = null
    private var counterExhausted = false
    private var lastClockNanos: Long? = null
    private var fakePlanningCoordinator: OfflineFakePlanningCoordinator? = null
    private var fakePlanningCoordinatorConstructionCount = 0
    private var fakePlanningCoordinatorIdentityWitness: OfflineFakePlanningCoordinator? = null
    private var fakePlanningCoordinatorIdentityStable = true

    fun admit(input: PlanningBoundaryInput): PlanningBoundaryResult = reader.withOwnerGuard {
        if (inFlightAttempt != null) {
            return@withOwnerGuard PlanningBoundaryResult("INPUT_REJECTED", "OPERATION_IN_FLIGHT")
        }
        if (counterExhausted) {
            return@withOwnerGuard PlanningBoundaryResult("INPUT_REJECTED", "COUNTER_EXHAUSTED")
        }
        val attemptOrdinal = allocateAttemptOrdinal()
            ?: return@withOwnerGuard counterFailureForAdmission("ATTEMPT_GENERATION_EXHAUSTED")
        val attempt = Attempt(Any(), coordinatorToken, attemptOrdinal, AttemptKind.ADMISSION)
        inFlightAttempt = attempt
        try {
            retireCurrent(PlanningRequestInvalidationEvent.NEWER_REQUEST)
            if (counterExhausted) return@withOwnerGuard admissionLostResult()
            state = "ADMISSION_IN_FLIGHT"
            terminalReason = null
            attempt.expectedState = state
            attempt.expectedEventSequence = eventSequence

            if (invocationMode != PlanningBoundaryInvocationMode.OFFLINE_SYNTHETIC_TEST) {
                return@withOwnerGuard rejectAdmission(attempt, "TEST_ONLY_INVOCATION_REQUIRED")
            }
            val generation = allocateGeneration()
                ?: return@withOwnerGuard counterFailureForAdmission("REQUEST_GENERATION_EXHAUSTED")
            attempt.generation = generation
            val budget = input.engineeringBudgetNanos
                ?.takeIf { it > 0L }
                ?: return@withOwnerGuard rejectAdmission(attempt, "ENGINEERING_BUDGET_INVALID")
            val stationEvidence = input.stationEvidence.copyForBoundary()
            if (!versionsSupported(input, stationEvidence)) {
                return@withOwnerGuard rejectAdmission(attempt, "UNSUPPORTED_POLICY_OR_VERSION")
            }

            val clockA = clock.sample()
            if (!ownsAdmission(attempt)) return@withOwnerGuard admissionLostResult()
            val deadline = try {
                Math.addExact(clockA.monotonicNanos, budget)
            } catch (_: ArithmeticException) {
                return@withOwnerGuard rejectAdmission(attempt, "DEADLINE_OVERFLOW")
            }
            if (clockA.epoch.isEmpty()) {
                return@withOwnerGuard rejectAdmission(attempt, "CLOCK_EPOCH_INVALID")
            }

            val readA = freeze(reader.readUnderOwnerGuard())
            if (!ownsAdmission(attempt)) return@withOwnerGuard admissionLostResult()
            val observationReason = validateObservation(readA)
            if (observationReason != null) {
                return@withOwnerGuard rejectAdmission(attempt, observationReason)
            }

            validationSeam.before("D")
            if (!ownsAdmission(attempt)) return@withOwnerGuard admissionLostResult()
            val destinationResult = SupportedDestinationReconstructor.reconstruct(readA.currentTarget)
            if (!destinationResult.matched) return@withOwnerGuard rejectAdmission(attempt, "D_NOT_ADMITTED")

            validationSeam.before("O")
            if (!ownsAdmission(attempt)) return@withOwnerGuard admissionLostResult()
            val origin = PrimaryRouteOriginConverter.convert(readA.originKatecX, readA.originKatecY).admission
                ?: return@withOwnerGuard rejectAdmission(attempt, "O_NOT_ADMITTED")

            validationSeam.before("CONFIG")
            if (!ownsAdmission(attempt)) return@withOwnerGuard admissionLostResult()
            val configResult = RouteConfigurationReconstructor.reconstruct(readA.currentConfiguration)
            if (!configResult.matched) return@withOwnerGuard rejectAdmission(attempt, "CONFIG_NOT_ADMITTED")
            val optionReason = validateOptions(readA.currentConfiguration)
            if (optionReason != null) return@withOwnerGuard rejectAdmission(attempt, optionReason)

            validationSeam.before("S")
            if (!ownsAdmission(attempt)) return@withOwnerGuard admissionLostResult()
            val station = FuelStationEvidenceAdmission.admit(
                stationEvidence,
                FuelStationAdmissionContext.OFFLINE_SYNTHETIC_TEST,
            ).admission ?: return@withOwnerGuard rejectAdmission(attempt, "S_NOT_ADMITTED")
            if (station.scope != FuelStationEvidenceScope.SYNTHETIC_TEST_ONLY) {
                return@withOwnerGuard rejectAdmission(attempt, "S_SCOPE_NOT_SYNTHETIC_TEST_ONLY")
            }

            val readB = freeze(reader.readUnderOwnerGuard())
            if (!ownsAdmission(attempt)) return@withOwnerGuard admissionLostResult()
            val stable = stablePair(readA, readB)
                ?: return@withOwnerGuard rejectAdmission(attempt, "GUARDED_READS_NOT_STABLE")

            val clockB = clock.sample()
            if (!ownsAdmission(attempt)) return@withOwnerGuard admissionLostResult()
            if (clockB.epoch != clockA.epoch) {
                return@withOwnerGuard rejectAdmission(attempt, "CLOCK_EPOCH_DISCONTINUITY")
            }
            if (clockB.monotonicNanos < clockA.monotonicNanos) {
                return@withOwnerGuard rejectAdmission(attempt, "CLOCK_MOVED_BACKWARDS")
            }
            if (clockB.monotonicNanos >= deadline) {
                return@withOwnerGuard rejectAdmission(attempt, "DEADLINE_EXPIRED")
            }

            // Temporary reconstructed SDK objects are now unreachable. Only copied scalars remain.
            val record = buildRecord(
                generation, input, stable, origin, station, stationEvidence, clockA, deadline,
            )
            val leaseToken = Any()
            val lease = Lease(
                leaseToken,
                stable.observerOwnerReference,
                stable.activeTripReference!!,
                stable.activeRouteReferences.single(),
                generation,
            )
            if (!ownsAdmission(attempt)) return@withOwnerGuard admissionLostResult()
            currentRecord = record
            currentLease = lease
            lastClockNanos = clockB.monotonicNanos
            terminalReason = null
            state = "INPUT_ADMITTED"
            attempt.record = record
            attempt.lease = lease
            attempt.expectedState = state
            if (!ownsPublishedAdmission(attempt, record, lease)) {
                return@withOwnerGuard admissionLostResult()
            }
            PlanningBoundaryResult(
                status = state,
                record = record,
                handle = PlanningRequestHandle.issue(coordinatorToken, leaseToken, generation),
            )
        } catch (_: Exception) {
            failAttempt(attempt, "OPERATION_EXCEPTION")
        } finally {
            if (inFlightAttempt === attempt) inFlightAttempt = null
        }
    }

    internal fun preflight(
        handle: PlanningRequestHandle,
        presentedRecord: PlanningRequestRecord,
    ): PlanningBoundaryResult = reader.withOwnerGuard {
        if (inFlightAttempt != null) {
            return@withOwnerGuard PlanningBoundaryResult("PREFLIGHT_REJECTED", "OPERATION_IN_FLIGHT")
        }
        if (counterExhausted) {
            return@withOwnerGuard PlanningBoundaryResult("PREFLIGHT_REJECTED", "COUNTER_EXHAUSTED")
        }
        val record = currentRecord
        val lease = currentLease
        if (
            lease == null || !handle.matches(coordinatorToken, lease.token, lease.generation) ||
            record == null || presentedRecord !== record || state != "INPUT_ADMITTED"
        ) return@withOwnerGuard PlanningBoundaryResult("PREFLIGHT_REJECTED", "NOT_CURRENT_PRIVATE_REQUEST")

        val attemptOrdinal = allocateAttemptOrdinal()
            ?: return@withOwnerGuard counterFailureForPreflight("ATTEMPT_GENERATION_EXHAUSTED")
        val attempt = Attempt(
            Any(), coordinatorToken, attemptOrdinal, AttemptKind.PREFLIGHT,
            lease.generation, record, lease, state, eventSequence,
        )
        inFlightAttempt = attempt
        try {
            val now = clock.sample()
            if (!ownsPreflight(attempt)) return@withOwnerGuard preflightLostResult()
            if (now.epoch != record.clockEpoch ||
                now.monotonicNanos < (lastClockNanos ?: record.createdMonotonicNanos)
            ) {
                invalidateLocked(PlanningRequestInvalidationEvent.CLOCK_EPOCH_DISCONTINUITY)
                return@withOwnerGuard terminalResult()
            }
            if (now.monotonicNanos >= record.deadlineMonotonicNanos) {
                invalidateLocked(PlanningRequestInvalidationEvent.DEADLINE_EXPIRED)
                return@withOwnerGuard terminalResult()
            }
            lastClockNanos = now.monotonicNanos

            val readA = freeze(reader.readUnderOwnerGuard())
            if (!ownsPreflight(attempt)) return@withOwnerGuard preflightLostResult()
            val readB = freeze(reader.readUnderOwnerGuard())
            if (!ownsPreflight(attempt)) return@withOwnerGuard preflightLostResult()
            val stable = stablePair(readA, readB)
            if (stable == null) {
                invalidateLocked(PlanningRequestInvalidationEvent.OBSERVATION_GENERATION_CHANGE)
                return@withOwnerGuard terminalResult()
            }

            validationSeam.before("PREFLIGHT_RECORD")
            if (!ownsPreflight(attempt)) return@withOwnerGuard preflightLostResult()
            if (!matchesRecordAndLease(stable, record, lease)) {
                invalidateLocked(PlanningRequestInvalidationEvent.OBSERVATION_GENERATION_CHANGE)
                return@withOwnerGuard terminalResult()
            }
            if (!ownsPreflight(attempt)) return@withOwnerGuard preflightLostResult()

            val finalClock = clock.sample()
            if (!ownsPreflight(attempt)) return@withOwnerGuard preflightLostResult()
            if (finalClock.epoch != record.clockEpoch ||
                finalClock.monotonicNanos < (lastClockNanos ?: record.createdMonotonicNanos)
            ) {
                invalidateLocked(PlanningRequestInvalidationEvent.CLOCK_EPOCH_DISCONTINUITY)
                return@withOwnerGuard terminalResult()
            }
            if (finalClock.monotonicNanos >= record.deadlineMonotonicNanos) {
                invalidateLocked(PlanningRequestInvalidationEvent.DEADLINE_EXPIRED)
                return@withOwnerGuard terminalResult()
            }
            lastClockNanos = finalClock.monotonicNanos
            if (!ownsPreflight(attempt)) return@withOwnerGuard preflightLostResult()
            PlanningBoundaryResult("PREFLIGHT_VALID_DIAGNOSTIC_ONLY", record = record, handle = handle)
        } catch (_: Exception) {
            failAttempt(attempt, "OPERATION_EXCEPTION")
        } finally {
            if (inFlightAttempt === attempt) inFlightAttempt = null
        }
    }

    fun invalidate(event: PlanningRequestInvalidationEvent): PlanningBoundaryResult =
        reader.withOwnerGuard {
            invalidateLocked(event)
            terminalResult()
        }

    fun status(): String = reader.withOwnerGuard { state }

    /** D-103 remains reachable only from same-module offline tests. */
    internal fun startOfflineFakePlanning(
        handle: PlanningRequestHandle,
        record: PlanningRequestRecord,
        executor: OfflineFakePlanningExecutor,
        validationSeam: FakePlanningValidationSeam = FakePlanningValidationSeam { _ -> },
    ): FakePlanningResult = withFakePlanner {
        it.start(handle, record, executor, validationSeam)
    }

    internal fun offlineFakePlanningStatus(): FakePlanningResult =
        withFakePlanner { it.status() }

    internal fun timeoutOfflineFakePlanning(
        handle: PlanningRequestHandle,
        record: PlanningRequestRecord,
    ): FakePlanningResult = withFakePlanner { it.timeout(handle, record) }

    internal fun seedFakeOperationNonceForTest(value: Long) =
        withFakePlanner { it.seedOperationNonceForTest(value) }

    internal data class FakePlannerOwnershipProbe(
        val constructionCount: Int,
        val identityStable: Boolean,
    )

    internal fun fakePlannerOwnershipProbeForTest(): FakePlannerOwnershipProbe =
        withFakePlanner {
            FakePlannerOwnershipProbe(
                fakePlanningCoordinatorConstructionCount,
                fakePlanningCoordinatorIdentityStable,
            )
        }

    private fun <T> withFakePlanner(
        block: (OfflineFakePlanningCoordinator) -> T,
    ): T = reader.withOwnerGuard { block(fakePlannerLocked()) }

    /** Called only while the observer-owner guard is held. */
    private fun fakePlannerLocked(): OfflineFakePlanningCoordinator {
        val existing = fakePlanningCoordinator
        if (existing != null) {
            observeFakePlannerIdentityLocked(existing)
            return existing
        }
        val created = OfflineFakePlanningCoordinator(
            object : OfflineFakePlanningOwnerPort {
                override fun <T> withOwnerGuard(block: () -> T): T = reader.withOwnerGuard(block)

                override fun preflight(
                    handle: PlanningRequestHandle,
                    record: PlanningRequestRecord,
                ): PlanningBoundaryResult = this@PlanningRequestCoordinator.preflight(handle, record)

                override fun ownsCurrentRequest(
                    handle: PlanningRequestHandle,
                    record: PlanningRequestRecord,
                ): Boolean = ownsCurrentPrivateRequestLocked(handle, record)

                override fun activeTripReference(
                    handle: PlanningRequestHandle,
                    record: PlanningRequestRecord,
                ): Any? = if (ownsCurrentPrivateRequestLocked(handle, record)) {
                    currentLease?.activeTripReference
                } else {
                    null
                }

                override fun failCurrentRequest(
                    handle: PlanningRequestHandle,
                    record: PlanningRequestRecord,
                    reason: String,
                ): Boolean {
                    if (!ownsCurrentPrivateRequestLocked(handle, record)) return false
                    state = "FAILED_$reason"
                    terminalReason = reason
                    currentLease = null
                    lastClockNanos = null
                    return true
                }
            },
        )
        fakePlanningCoordinator = created
        fakePlanningCoordinatorConstructionCount += 1
        observeFakePlannerIdentityLocked(created)
        return created
    }

    /** Does not construct merely to deliver a lifecycle notification. */
    private fun fakePlannerIfCreatedLocked(): OfflineFakePlanningCoordinator? =
        fakePlanningCoordinator?.also(::observeFakePlannerIdentityLocked)

    private fun observeFakePlannerIdentityLocked(coordinator: OfflineFakePlanningCoordinator) {
        val witness = fakePlanningCoordinatorIdentityWitness
        if (witness == null) {
            fakePlanningCoordinatorIdentityWitness = coordinator
        } else if (witness !== coordinator) {
            fakePlanningCoordinatorIdentityStable = false
        }
    }

    private fun ownsCurrentPrivateRequestLocked(
        handle: PlanningRequestHandle,
        record: PlanningRequestRecord,
    ): Boolean {
        val lease = currentLease ?: return false
        return !counterExhausted && state == "INPUT_ADMITTED" &&
            currentRecord === record &&
            handle.matches(coordinatorToken, lease.token, lease.generation) &&
            record.requestGeneration == lease.generation
    }

    private fun invalidateLocked(event: PlanningRequestInvalidationEvent) {
        if (eventSequence >= Long.MAX_VALUE - 1L) {
            failCounters("EVENT_GENERATION_EXHAUSTED")
            return
        }
        eventSequence += 1L
        if (state == "INPUT_ADMITTED" || state == "ADMISSION_IN_FLIGHT") {
            state = "INVALIDATED_${event.name}"
            terminalReason = event.name
            currentLease = null
            lastClockNanos = null
            fakePlannerIfCreatedLocked()?.onRequestInvalidated(currentRecord, event.name)
        }
    }

    private fun retireCurrent(event: PlanningRequestInvalidationEvent) {
        val retiredRecord = currentRecord
        if (state == "INPUT_ADMITTED") invalidateLocked(event)
        fakePlannerIfCreatedLocked()?.onRequestRetired(retiredRecord, event.name)
        currentRecord = null
        currentLease = null
        lastClockNanos = null
        if (!counterExhausted) terminalReason = null
    }

    private fun allocateGeneration(): Long? {
        if (nextGeneration >= Long.MAX_VALUE - 1L) return null
        nextGeneration += 1L
        return nextGeneration
    }

    private fun allocateAttemptOrdinal(): Long? {
        if (attemptSequence >= Long.MAX_VALUE - 1L) return null
        attemptSequence += 1L
        return attemptSequence
    }

    private fun rejectAdmission(attempt: Attempt, reason: String): PlanningBoundaryResult {
        if (!ownsAdmission(attempt)) return admissionLostResult()
        state = "INPUT_REJECTED_$reason"
        terminalReason = reason
        currentRecord = null
        currentLease = null
        lastClockNanos = null
        attempt.expectedState = state
        return PlanningBoundaryResult("INPUT_REJECTED", reason)
    }

    private fun admissionLostResult() = PlanningBoundaryResult(
        "INPUT_REJECTED",
        terminalReason ?: if (counterExhausted) "COUNTER_EXHAUSTED" else "OWNERSHIP_LOST",
    )

    private fun preflightLostResult(): PlanningBoundaryResult =
        if (state.startsWith("INVALIDATED_") || state.startsWith("FAILED_")) {
            terminalResult()
        } else {
            PlanningBoundaryResult("PREFLIGHT_REJECTED", "OWNERSHIP_LOST")
        }

    private fun failAttempt(attempt: Attempt, reason: String): PlanningBoundaryResult {
        if (inFlightAttempt !== attempt || attempt.ownerToken !== coordinatorToken) {
            return if (attempt.kind == AttemptKind.ADMISSION) admissionLostResult() else preflightLostResult()
        }
        val stillTargetsOwnedState = when (attempt.kind) {
            AttemptKind.ADMISSION -> ownsAdmission(attempt)
            AttemptKind.PREFLIGHT -> ownsPreflight(attempt)
        }
        if (!stillTargetsOwnedState) {
            return if (attempt.kind == AttemptKind.ADMISSION) admissionLostResult() else preflightLostResult()
        }
        state = "FAILED_$reason"
        terminalReason = reason
        currentLease = null
        lastClockNanos = null
        fakePlannerIfCreatedLocked()?.onRequestFailed(currentRecord, reason)
        return if (attempt.kind == AttemptKind.ADMISSION) {
            currentRecord = null
            PlanningBoundaryResult("INPUT_REJECTED", reason)
        } else {
            terminalResult()
        }
    }

    private fun ownsAdmission(attempt: Attempt): Boolean =
        !counterExhausted && inFlightAttempt === attempt &&
            attempt.ownerToken === coordinatorToken && attempt.kind == AttemptKind.ADMISSION &&
            state == attempt.expectedState && eventSequence == attempt.expectedEventSequence &&
            currentRecord == null && currentLease == null &&
            (attempt.generation == null || nextGeneration == attempt.generation)

    private fun ownsPublishedAdmission(
        attempt: Attempt,
        record: PlanningRequestRecord,
        lease: Lease,
    ): Boolean =
        !counterExhausted && inFlightAttempt === attempt &&
            attempt.ownerToken === coordinatorToken && attempt.kind == AttemptKind.ADMISSION &&
            state == "INPUT_ADMITTED" && eventSequence == attempt.expectedEventSequence &&
            currentRecord === record && currentLease === lease &&
            attempt.record === record && attempt.lease === lease &&
            record.requestGeneration == attempt.generation && lease.generation == attempt.generation

    private fun ownsPreflight(attempt: Attempt): Boolean {
        val record = attempt.record ?: return false
        val lease = attempt.lease ?: return false
        return !counterExhausted && inFlightAttempt === attempt &&
            attempt.ownerToken === coordinatorToken && attempt.kind == AttemptKind.PREFLIGHT &&
            state == attempt.expectedState && state == "INPUT_ADMITTED" &&
            eventSequence == attempt.expectedEventSequence &&
            currentRecord === record && currentLease === lease &&
            record.requestGeneration == attempt.generation && lease.generation == attempt.generation
    }

    private fun counterFailureForAdmission(reason: String): PlanningBoundaryResult {
        failCounters(reason)
        return PlanningBoundaryResult("INPUT_REJECTED", reason)
    }

    private fun counterFailureForPreflight(reason: String): PlanningBoundaryResult {
        failCounters(reason)
        return terminalResult()
    }

    private fun failCounters(reason: String) {
        counterExhausted = true
        state = "FAILED_COUNTER_EXHAUSTED"
        terminalReason = reason
        currentLease = null
        lastClockNanos = null
        fakePlannerIfCreatedLocked()?.onRequestFailed(currentRecord, reason)
    }

    internal fun seedCountersForTest(
        requestGeneration: Long = nextGeneration,
        attemptGeneration: Long = attemptSequence,
        invalidationGeneration: Long = eventSequence,
    ) = reader.withOwnerGuard {
        check(state == "IDLE" && currentRecord == null && currentLease == null && inFlightAttempt == null)
        require(requestGeneration >= 0L && attemptGeneration >= 0L && invalidationGeneration >= 0L)
        nextGeneration = requestGeneration
        attemptSequence = attemptGeneration
        eventSequence = invalidationGeneration
    }

    private fun terminalResult() = PlanningBoundaryResult(
        status = state,
        reason = terminalReason,
        record = currentRecord,
    )

    private fun versionsSupported(
        input: PlanningBoundaryInput,
        stationEvidence: FuelStationEvidence,
    ): Boolean =
        input.sdkVersion == SDK_VERSION &&
            input.boundaryPolicyVersion == BOUNDARY_POLICY_VERSION &&
            input.destinationPolicyVersion == DESTINATION_POLICY_VERSION &&
            input.originPolicyVersion == PrimaryRouteOriginConverter.POLICY_VERSION &&
            input.configurationPolicyVersion == CONFIGURATION_POLICY_VERSION &&
            input.stationPolicyVersion == STATION_POLICY_VERSION &&
            input.fixtureClassVersion == SYNTHETIC_FIXTURE_CLASS_VERSION &&
            stationEvidence.provenance.sdkVersion == SDK_VERSION &&
            stationEvidence.provenance.admissionPolicyVersion == STATION_POLICY_VERSION

    private fun validateObservation(o: FrozenObservation): String? {
        if (
            o.continuityState != "BOUND" || o.launchBinding != "START_BOUND" ||
            o.pendingLaunchGeneration != null || o.boundGuidanceGeneration == null ||
            !o.guidanceStartObserved ||
            o.boundGuidanceGeneration != o.header.launchGeneration
        ) return "CONTINUOUS_START_BINDING_REQUIRED"
        if (o.activeTripReference == null) return "ACTIVE_TRIP_MISSING"
        if (o.activeRouteReferences.size != 1) return "ACTIVE_ROUTE_NOT_UNAMBIGUOUS"
        if (o.launchTarget != o.currentTarget) return "D_LAUNCH_CURRENT_MISMATCH"
        if (!o.launchStopsExplicitlyEmpty || !stopsAllowed(o.vias) || !stopsAllowed(o.passedVias)) {
            return "NO_WAYPOINT_NOT_ADMITTED"
        }
        if (o.startConfiguration != o.currentConfiguration) return "CONFIG_START_CURRENT_MISMATCH"
        return null
    }

    private fun stopsAllowed(read: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>): Boolean =
        when (read.state) {
            ActiveGuidanceReadState.VALUE -> read.value!!.isEmpty()
            ActiveGuidanceReadState.SDK_NULL -> true
            ActiveGuidanceReadState.READ_ERROR,
            ActiveGuidanceReadState.UNSUPPORTED,
            -> false
        }

    private fun validateOptions(config: ActiveGuidanceConfigurationObservation): String? {
        if (!config.complete) return "OPTIONS_INCOMPLETE"
        val priority = config.routePriority.value!!
        if (KNRoutePriority.values().filter { it.toString() == priority }.size != 1) {
            return "ROUTE_PRIORITY_UNSUPPORTED"
        }
        val avoid = config.routeAvoidOptions.value!!
        val supportedMask = KNRouteAvoidOption.values().fold(0) { mask, option -> mask or option.value }
        if (avoid < 0 || avoid and supportedMask.inv() != 0) return "ROUTE_AVOID_OPTIONS_UNSUPPORTED"
        return null
    }

    private fun matchesRecordAndLease(
        o: FrozenObservation,
        record: PlanningRequestRecord,
        lease: Lease,
    ): Boolean {
        if (validateObservation(o) != null) return false
        if (
            o.observerOwnerReference !== lease.observerOwnerReference ||
            o.activeTripReference !== lease.activeTripReference ||
            o.activeRouteReferences.single() !== lease.activeRouteReference
        ) return false
        if (lineage(o) != record.lineage) return false
        if (o.currentTarget != record.destination.projection) return false
        if (
            o.continuityState != record.noWaypoint.continuityState ||
            o.launchBinding != record.noWaypoint.launchBinding ||
            o.launchStopsExplicitlyEmpty != record.noWaypoint.launchStopsExplicitlyEmpty ||
            !stopReadMatches(o.vias, record.noWaypoint.viasState, record.noWaypoint.viasCount) ||
            !stopReadMatches(o.passedVias, record.noWaypoint.passedViasState, record.noWaypoint.passedViasCount) ||
            !record.noWaypoint.admitted
        ) return false
        val origin = PrimaryRouteOriginConverter.convert(o.originKatecX, o.originKatecY).admission ?: return false
        if (
            origin.sourceX != record.origin.sourceX || origin.sourceY != record.origin.sourceY ||
            origin.convertedX != record.origin.convertedX || origin.convertedY != record.origin.convertedY ||
            origin.policyVersion != record.origin.policyVersion
        ) return false
        if (RouteConfigurationReconstructor.reconstruct(o.currentConfiguration).matched.not()) return false
        if (validateOptions(o.currentConfiguration) != null) return false
        if (o.currentConfiguration.routeConfiguration.value != record.configuration.projection) return false
        if (o.currentConfiguration.routePriority.value != record.configuration.routePriority) return false
        if (o.currentConfiguration.routeAvoidOptions.value != record.configuration.avoidOptions) return false
        if (o.currentConfiguration.useMultiRoute.value != record.configuration.useMultiRoute) return false
        return true
    }

    private fun stopReadMatches(
        read: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
        expectedState: ActiveGuidanceReadState,
        expectedCount: Int?,
    ): Boolean =
        read.state == expectedState && when (expectedState) {
            ActiveGuidanceReadState.VALUE -> read.value?.size == expectedCount
            ActiveGuidanceReadState.SDK_NULL -> expectedCount == null && read.value == null
            ActiveGuidanceReadState.READ_ERROR,
            ActiveGuidanceReadState.UNSUPPORTED,
            -> false
        }

    private fun buildRecord(
        generation: Long,
        input: PlanningBoundaryInput,
        o: FrozenObservation,
        origin: PrimaryRouteOriginAdmission,
        station: FuelStationAdmission,
        stationEvidence: FuelStationEvidence,
        created: PlanningBoundaryClockSample,
        deadline: Long,
    ): PlanningRequestRecord {
        val projection = o.currentConfiguration.routeConfiguration.value!!
        val viasCount = if (o.vias.state == ActiveGuidanceReadState.VALUE) o.vias.value!!.size else null
        val passedCount = if (o.passedVias.state == ActiveGuidanceReadState.VALUE) o.passedVias.value!!.size else null
        return PlanningRequestRecord(
            requestGeneration = generation,
            requestOwnerEpoch = requestOwnerEpoch,
            clockEpoch = created.epoch,
            createdMonotonicNanos = created.monotonicNanos,
            deadlineMonotonicNanos = deadline,
            engineeringBudgetNanos = input.engineeringBudgetNanos!!,
            lineage = lineage(o),
            noWaypoint = PlanningNoWaypointRecord(
                o.continuityState,
                o.launchBinding,
                o.launchStopsExplicitlyEmpty,
                o.vias.state,
                viasCount,
                o.passedVias.state,
                passedCount,
                true,
            ),
            destination = PlanningDestinationRecord(
                o.currentTarget.copyDeep(),
                SupportedDestinationReconstructor.MATCHED_STATUS,
                input.destinationPolicyVersion,
            ),
            origin = PlanningOriginRecord(
                origin.sourceX,
                origin.sourceY,
                origin.convertedX,
                origin.convertedY,
                origin.errorX,
                origin.errorY,
                origin.policyVersion,
            ),
            configuration = PlanningConfigurationRecord(
                projection.copyDeep(),
                RouteConfigurationReconstructor.MATCHED_STATUS,
                o.currentConfiguration.routePriority.value!!,
                o.currentConfiguration.routeAvoidOptions.value!!,
                o.currentConfiguration.useMultiRoute.value!!,
                input.configurationPolicyVersion,
            ),
            station = PlanningStationRecord(
                station.scope,
                station.sourceKind,
                station.sourceNamespace,
                station.validityState,
                station.observationKey,
                station.evidenceReferences.size,
                stationEvidence.provenance.evidenceReferences.joinToString(separator = "") {
                    "${it.length}:$it"
                },
                stationEvidence.identity.intendedNamespace,
                stationEvidence.identity.intendedProviderId.state,
                stationEvidence.identity.intendedProviderId.value,
                stationEvidence.identity.intendedKnsdkPoiId.state,
                stationEvidence.identity.intendedKnsdkPoiId.value,
                stationEvidence.identity.resultNamespace,
                stationEvidence.identity.resultPoiId.state,
                stationEvidence.identity.resultPoiId.value,
                stationEvidence.identity.assessmentState,
                stationEvidence.identity.selectedCandidateCount,
                stationEvidence.facility.katecX.state,
                stationEvidence.facility.katecX.value,
                stationEvidence.facility.katecY.state,
                stationEvidence.facility.katecY.value,
                stationEvidence.facility.responseMembership,
                stationEvidence.entrance.associationState,
                stationEvidence.entrance.associatedGuideCount,
                stationEvidence.entrance.selectedGuideOrdinal.state,
                stationEvidence.entrance.selectedGuideOrdinal.value,
                stationEvidence.entrance.label.state,
                stationEvidence.entrance.label.value,
                stationEvidence.entrance.katecX.state,
                stationEvidence.entrance.katecX.value,
                stationEvidence.entrance.katecY.state,
                stationEvidence.entrance.katecY.value,
                stationEvidence.entrance.rpFlag.state,
                stationEvidence.entrance.rpFlag.value,
                stationEvidence.entrance.belongsToSelectedResult,
                stationEvidence.query.operation,
                stationEvidence.query.categoryCode,
                stationEvidence.query.requestedProduct,
                stationEvidence.query.queryFuel,
                stationEvidence.query.responseSucceeded,
                stationEvidence.query.resultMembership,
                station.target.katecX,
                station.target.katecY,
                station.target.poiId,
                station.target.rpFlag,
                station.target.linkFilterType,
                station.target.destinationType,
                input.sdkVersion,
                input.stationPolicyVersion,
                input.fixtureClassVersion,
            ),
            activeRemaining = PlanningActiveRemainingRecord(
                o.remainDist.state,
                o.remainDist.value,
                o.remainTime.state,
                o.remainTime.value,
            ),
            sdkVersion = input.sdkVersion,
            boundaryPolicyVersion = input.boundaryPolicyVersion,
        )
    }

    private fun lineage(o: FrozenObservation) = PlanningLineageRecord(
        o.header.processEpoch,
        o.header.launchGeneration,
        o.boundGuidanceGeneration!!,
        o.header.observationGeneration,
        o.header.guidanceEpoch,
        o.header.routeEpoch,
        o.header.locationSequence,
        o.header.progressSequence,
        o.header.lifecycleEpoch,
    )

    private data class FrozenObservation(
        val observerOwnerReference: Any,
        val continuityState: String,
        val launchBinding: String,
        val pendingLaunchGeneration: Long?,
        val boundGuidanceGeneration: Long?,
        val guidanceStartObserved: Boolean,
        val header: ActiveGuidanceObservationHeader,
        val activeTripReference: Any?,
        val activeRouteReferences: List<Any>,
        val launchTarget: ActiveGuidancePoiObservation,
        val currentTarget: ActiveGuidancePoiObservation,
        val launchStopsExplicitlyEmpty: Boolean,
        val vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
        val passedVias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
        val startConfiguration: ActiveGuidanceConfigurationObservation,
        val currentConfiguration: ActiveGuidanceConfigurationObservation,
        val originKatecX: ActiveGuidanceRead<Double>,
        val originKatecY: ActiveGuidanceRead<Double>,
        val remainDist: ActiveGuidanceRemainingObservation,
        val remainTime: ActiveGuidanceRemainingObservation,
    )

    private fun freeze(o: PlanningBoundaryObservation) = FrozenObservation(
        o.observerOwnerReference,
        o.continuityState,
        o.launchBinding,
        o.pendingLaunchGeneration,
        o.boundGuidanceGeneration,
        o.guidanceStartObserved,
        o.header.copy(),
        o.activeTripReference,
        o.activeRouteReferences.toList(),
        o.launchTarget.copyDeep(),
        o.currentTarget.copyDeep(),
        o.launchStopsExplicitlyEmpty,
        o.vias.copyPoiList(),
        o.passedVias.copyPoiList(),
        o.startConfiguration.copyDeep(),
        o.currentConfiguration.copyDeep(),
        o.originKatecX.copy(),
        o.originKatecY.copy(),
        o.remainDist.copy(),
        o.remainTime.copy(),
    )

    private fun stablePair(a: FrozenObservation, b: FrozenObservation): FrozenObservation? {
        if (
            a.observerOwnerReference !== b.observerOwnerReference ||
            a.activeTripReference !== b.activeTripReference ||
            a.activeRouteReferences.size != b.activeRouteReferences.size ||
            a.activeRouteReferences.indices.any { a.activeRouteReferences[it] !== b.activeRouteReferences[it] }
        ) return null
        return if (a.copy(
                observerOwnerReference = b.observerOwnerReference,
                activeTripReference = b.activeTripReference,
                activeRouteReferences = b.activeRouteReferences,
            ) == b
        ) b else null
    }

    private fun ActiveGuidancePoiObservation.copyDeep() = copy(
        katecX = katecX.copy(),
        katecY = katecY.copy(),
        poiId = poiId.copy(),
        rpFlag = rpFlag.copy(),
        linkFilterType = linkFilterType.copy(),
        destinationType = destinationType.copy(),
    )

    private fun ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>.copyPoiList() =
        if (state == ActiveGuidanceReadState.VALUE) {
            ActiveGuidanceRead.value(value!!.map { it.copyDeep() })
        } else {
            copy()
        }

    private fun ActiveGuidanceConfigurationObservation.copyDeep() = copy(
        routeConfiguration = if (routeConfiguration.state == ActiveGuidanceReadState.VALUE) {
            ActiveGuidanceRead.value(routeConfiguration.value!!.copyDeep())
        } else {
            routeConfiguration.copy()
        },
        useMultiRoute = useMultiRoute.copy(),
        routePriority = routePriority.copy(),
        routeAvoidOptions = routeAvoidOptions.copy(),
    )

    private fun ActiveGuidanceRouteConfigurationProjection.copyDeep() = copy(
        carType = carType.copy(),
        fuel = fuel.copy(),
        useHipass = useHipass.copy(),
        usage = usage.copy(),
        carWidth = carWidth.copy(),
        carHeight = carHeight.copy(),
        carLength = carLength.copy(),
        carWeight = carWeight.copy(),
        freightOption = freightOption.copy(),
        freightAvoidUTurn = freightAvoidUTurn.copy(),
        freightAvoidLaneCnt = freightAvoidLaneCnt.copy(),
        freightAvoidWaterProtection = freightAvoidWaterProtection.copy(),
        freightAvoidCityRestriction = freightAvoidCityRestriction.copy(),
        autonomousDrivingOption = autonomousDrivingOption.copy(),
        autonomousUseAutonomousDrivingLink = autonomousUseAutonomousDrivingLink.copy(),
        autonomousOddId = autonomousOddId.copy(),
        preferredRouteOption = preferredRouteOption.copy(),
        preferredPredefinedOptionType = preferredPredefinedOptionType.copy(),
        preferredPredefinedOptionExtra = preferredPredefinedOptionExtra.copy(),
    )

    private fun FuelStationEvidence.copyForBoundary() = copy(
        provenance = provenance.copy(evidenceReferences = provenance.evidenceReferences.map { it }),
        identity = identity.copy(externalCrossBinding = identity.externalCrossBinding?.copy()),
        facility = facility.copy(
            katecX = facility.katecX.copy(),
            katecY = facility.katecY.copy(),
        ),
        entrance = entrance.copy(
            selectedGuideOrdinal = entrance.selectedGuideOrdinal.copy(),
            label = entrance.label.copy(),
            katecX = entrance.katecX.copy(),
            katecY = entrance.katecY.copy(),
            rpFlag = entrance.rpFlag.copy(),
        ),
        target = target.copy(
            katecX = target.katecX.copy(),
            katecY = target.katecY.copy(),
            poiId = target.poiId.copy(),
            rpFlag = target.rpFlag.copy(),
            linkFilterType = target.linkFilterType.copy(),
            destinationType = target.destinationType.copy(),
        ),
        query = query.copy(),
    )

    companion object {
        const val SDK_VERSION = "1.12.8-hotfix02"
        const val BOUNDARY_POLICY_VERSION = "D101_REQUEST_BOUNDARY_V2"
        const val DESTINATION_POLICY_VERSION = "D093_SUPPORTED_D_V1"
        const val CONFIGURATION_POLICY_VERSION = "D095_ROUTE_CONFIG_V1"
        const val STATION_POLICY_VERSION = "D097_S_ADMISSION_V1"
        const val SYNTHETIC_FIXTURE_CLASS_VERSION = "D097_COMPLETE_SYNTHETIC_V1"
    }
}
