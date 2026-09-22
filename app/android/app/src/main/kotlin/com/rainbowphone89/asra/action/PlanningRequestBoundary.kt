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
        append("\nlineage_bound=").append(record != null)
        append("\ntrip_reference_bound=").append(record != null)
        append("\nroute_reference_bound=").append(record != null)
        append("\nno_waypoint_admitted=").append(record?.noWaypoint?.admitted == true)
        append("\nd_admitted=").append(record != null)
        append("\no_admitted=").append(record != null)
        append("\nconfig_admitted=").append(record != null)
        append("\ns_admitted=").append(record != null)
        append("\ndeadline_valid=").append(record != null)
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
) {
    private data class Lease(
        val token: Any,
        val observerOwnerReference: Any,
        val activeTripReference: Any,
        val activeRouteReference: Any,
        val generation: Long,
    )

    private val coordinatorToken = Any()
    private val requestOwnerEpoch = UUID.randomUUID().toString()
    private var nextGeneration = 0L
    private var state = "IDLE"
    private var currentRecord: PlanningRequestRecord? = null
    private var currentLease: Lease? = null
    private var terminalReason: String? = null
    private var eventSequence = 0L
    private var lastClockNanos: Long? = null

    fun admit(input: PlanningBoundaryInput): PlanningBoundaryResult =
        reader.withOwnerGuard {
            retireCurrent(PlanningRequestInvalidationEvent.NEWER_REQUEST)
            if (invocationMode != PlanningBoundaryInvocationMode.OFFLINE_SYNTHETIC_TEST) {
                return@withOwnerGuard rejected("TEST_ONLY_INVOCATION_REQUIRED")
            }
            val generation = allocateGeneration()
                ?: return@withOwnerGuard rejected("REQUEST_GENERATION_EXHAUSTED")
            val budget = input.engineeringBudgetNanos
                ?.takeIf { it > 0L }
                ?: return@withOwnerGuard rejected("ENGINEERING_BUDGET_INVALID")
            val stationEvidence = input.stationEvidence.copyForBoundary()
            if (!versionsSupported(input, stationEvidence)) {
                return@withOwnerGuard rejected("UNSUPPORTED_POLICY_OR_VERSION")
            }

            val clockA = clock.sample()
            val deadline = try {
                Math.addExact(clockA.monotonicNanos, budget)
            } catch (_: ArithmeticException) {
                return@withOwnerGuard rejected("DEADLINE_OVERFLOW")
            }
            if (clockA.epoch.isEmpty()) return@withOwnerGuard rejected("CLOCK_EPOCH_INVALID")

            val sequenceBefore = eventSequence
            val readA = freeze(reader.readUnderOwnerGuard())
            val readB = freeze(reader.readUnderOwnerGuard())
            if (eventSequence != sequenceBefore) {
                return@withOwnerGuard rejected("REENTRANT_INVALIDATION")
            }
            val stable = stablePair(readA, readB)
                ?: return@withOwnerGuard rejected("GUARDED_READS_NOT_STABLE")
            val observationReason = validateObservation(stable)
            if (observationReason != null) return@withOwnerGuard rejected(observationReason)

            val destinationResult = SupportedDestinationReconstructor.reconstruct(stable.currentTarget)
            if (!destinationResult.matched) return@withOwnerGuard rejected("D_NOT_ADMITTED")
            val originResult = PrimaryRouteOriginConverter.convert(stable.originKatecX, stable.originKatecY)
            val origin = originResult.admission
                ?: return@withOwnerGuard rejected("O_NOT_ADMITTED")
            val configResult = RouteConfigurationReconstructor.reconstruct(stable.currentConfiguration)
            if (!configResult.matched) return@withOwnerGuard rejected("CONFIG_NOT_ADMITTED")
            val optionReason = validateOptions(stable.currentConfiguration)
            if (optionReason != null) return@withOwnerGuard rejected(optionReason)
            val stationResult = FuelStationEvidenceAdmission.admit(
                stationEvidence,
                FuelStationAdmissionContext.OFFLINE_SYNTHETIC_TEST,
            )
            val station = stationResult.admission
                ?: return@withOwnerGuard rejected("S_NOT_ADMITTED")
            if (station.scope != FuelStationEvidenceScope.SYNTHETIC_TEST_ONLY) {
                return@withOwnerGuard rejected("S_SCOPE_NOT_SYNTHETIC_TEST_ONLY")
            }

            val clockB = clock.sample()
            if (clockB.epoch != clockA.epoch) {
                return@withOwnerGuard rejected("CLOCK_EPOCH_DISCONTINUITY")
            }
            if (clockB.monotonicNanos < clockA.monotonicNanos) {
                return@withOwnerGuard rejected("CLOCK_MOVED_BACKWARDS")
            }
            if (clockB.monotonicNanos >= deadline) {
                return@withOwnerGuard rejected("DEADLINE_EXPIRED")
            }
            if (eventSequence != sequenceBefore) {
                return@withOwnerGuard rejected("REENTRANT_INVALIDATION")
            }

            // Temporary reconstructed SDK objects are now unreachable. Only copied scalars remain.
            val record = buildRecord(
                generation,
                input,
                stable,
                origin,
                station,
                stationEvidence,
                clockA,
                deadline,
            )
            val leaseToken = Any()
            val lease = Lease(
                leaseToken,
                stable.observerOwnerReference,
                stable.activeTripReference!!,
                stable.activeRouteReferences.single(),
                generation,
            )
            currentRecord = record
            currentLease = lease
            lastClockNanos = clockB.monotonicNanos
            terminalReason = null
            state = "INPUT_ADMITTED"
            PlanningBoundaryResult(
                status = state,
                record = record,
                handle = PlanningRequestHandle.issue(coordinatorToken, leaseToken, generation),
            )
        }

    internal fun preflight(
        handle: PlanningRequestHandle,
        presentedRecord: PlanningRequestRecord,
    ): PlanningBoundaryResult = reader.withOwnerGuard {
        val record = currentRecord
        val lease = currentLease
        if (
            lease == null || !handle.matches(coordinatorToken, lease.token, lease.generation) ||
            record == null || presentedRecord !== record ||
            state != "INPUT_ADMITTED"
        ) return@withOwnerGuard PlanningBoundaryResult("PREFLIGHT_REJECTED", "NOT_CURRENT_PRIVATE_REQUEST")

        val now = clock.sample()
        if (now.epoch != record.clockEpoch) {
            invalidateLocked(PlanningRequestInvalidationEvent.CLOCK_EPOCH_DISCONTINUITY)
            return@withOwnerGuard terminalResult()
        }
        if (now.monotonicNanos < (lastClockNanos ?: record.createdMonotonicNanos)) {
            invalidateLocked(PlanningRequestInvalidationEvent.CLOCK_EPOCH_DISCONTINUITY)
            return@withOwnerGuard terminalResult()
        }
        if (now.monotonicNanos >= record.deadlineMonotonicNanos) {
            invalidateLocked(PlanningRequestInvalidationEvent.DEADLINE_EXPIRED)
            return@withOwnerGuard terminalResult()
        }
        lastClockNanos = now.monotonicNanos

        val sequenceBefore = eventSequence
        val readA = freeze(reader.readUnderOwnerGuard())
        val readB = freeze(reader.readUnderOwnerGuard())
        if (eventSequence != sequenceBefore) {
            invalidateLocked(PlanningRequestInvalidationEvent.OBSERVATION_GENERATION_CHANGE)
            return@withOwnerGuard terminalResult()
        }
        val stable = stablePair(readA, readB)
        if (stable == null || !matchesRecordAndLease(stable, record, lease)) {
            invalidateLocked(PlanningRequestInvalidationEvent.OBSERVATION_GENERATION_CHANGE)
            return@withOwnerGuard terminalResult()
        }
        val finalClock = clock.sample()
        if (
            finalClock.epoch != record.clockEpoch ||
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
        PlanningBoundaryResult("PREFLIGHT_VALID_DIAGNOSTIC_ONLY", record = record, handle = handle)
    }

    fun invalidate(event: PlanningRequestInvalidationEvent): PlanningBoundaryResult =
        reader.withOwnerGuard {
            invalidateLocked(event)
            terminalResult()
        }

    fun status(): String = reader.withOwnerGuard { state }

    private fun invalidateLocked(event: PlanningRequestInvalidationEvent) {
        eventSequence = if (eventSequence == Long.MAX_VALUE) Long.MAX_VALUE else eventSequence + 1L
        if (state == "INPUT_ADMITTED") {
            state = "INVALIDATED_${event.name}"
            terminalReason = event.name
            currentLease = null
            lastClockNanos = null
        }
    }

    private fun retireCurrent(event: PlanningRequestInvalidationEvent) {
        if (state == "INPUT_ADMITTED") invalidateLocked(event)
        currentRecord = null
        currentLease = null
        lastClockNanos = null
        terminalReason = null
    }

    private fun allocateGeneration(): Long? {
        if (nextGeneration == Long.MAX_VALUE) return null
        nextGeneration += 1L
        return nextGeneration
    }

    private fun rejected(reason: String): PlanningBoundaryResult {
        state = "INPUT_REJECTED_$reason"
        terminalReason = reason
        currentRecord = null
        currentLease = null
        lastClockNanos = null
        return PlanningBoundaryResult("INPUT_REJECTED", reason)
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
        const val BOUNDARY_POLICY_VERSION = "D099_REQUEST_BOUNDARY_V1"
        const val DESTINATION_POLICY_VERSION = "D093_SUPPORTED_D_V1"
        const val CONFIGURATION_POLICY_VERSION = "D095_ROUTE_CONFIG_V1"
        const val STATION_POLICY_VERSION = "D097_S_ADMISSION_V1"
        const val SYNTHETIC_FIXTURE_CLASS_VERSION = "D097_COMPLETE_SYNTHETIC_V1"
    }
}
