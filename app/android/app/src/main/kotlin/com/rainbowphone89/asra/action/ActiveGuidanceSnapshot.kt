package com.rainbowphone89.asra.action

import java.util.UUID
import java.util.concurrent.atomic.AtomicReference

/**
 * Read-only, process-local observations for D-089. Every generation is an
 * app-local diagnostic counter, not a KNSDK/provider revision or execution token.
 */
enum class ActiveGuidanceReadState {
    VALUE,
    SDK_NULL,
    READ_ERROR,
    UNSUPPORTED,
}

data class ActiveGuidanceRead<out T>(
    val state: ActiveGuidanceReadState,
    val value: T? = null,
) {
    init {
        require((state == ActiveGuidanceReadState.VALUE) == (value != null))
    }

    companion object {
        fun <T> value(value: T): ActiveGuidanceRead<T> =
            ActiveGuidanceRead(ActiveGuidanceReadState.VALUE, value)

        fun <T> sdkNull(): ActiveGuidanceRead<T> =
            ActiveGuidanceRead(ActiveGuidanceReadState.SDK_NULL)

        fun <T> readError(): ActiveGuidanceRead<T> =
            ActiveGuidanceRead(ActiveGuidanceReadState.READ_ERROR)

        fun <T> unsupported(): ActiveGuidanceRead<T> =
            ActiveGuidanceRead(ActiveGuidanceReadState.UNSUPPORTED)
    }
}

enum class ActiveGuidanceTargetExtensionState {
    SDK_NULL,
    VALUE_PRESENT_UNSUPPORTED,
    READ_ERROR,
    UNSUPPORTED,
}

data class ActiveGuidancePoiObservation(
    val katecX: ActiveGuidanceRead<Int>,
    val katecY: ActiveGuidanceRead<Int>,
    val poiId: ActiveGuidanceRead<String>,
    val rpFlag: ActiveGuidanceRead<String>,
    val linkFilterType: ActiveGuidanceRead<String>,
    val destinationType: ActiveGuidanceRead<String>,
    val indoorInfoState: ActiveGuidanceTargetExtensionState,
) {
    val supportedProjectionComplete: Boolean
        get() = katecX.state == ActiveGuidanceReadState.VALUE &&
            katecY.state == ActiveGuidanceReadState.VALUE &&
            poiId.state.isReadableNullable() &&
            rpFlag.state.isReadableNullable() &&
            linkFilterType.state.isReadableNullable() &&
            destinationType.state.isReadableNullable() &&
            indoorInfoState == ActiveGuidanceTargetExtensionState.SDK_NULL
}

data class ActiveGuidanceRouteConfigurationProjection(
    val carType: ActiveGuidanceRead<String>,
    val fuel: ActiveGuidanceRead<String>,
    val useHipass: ActiveGuidanceRead<Boolean>,
    val usage: ActiveGuidanceRead<String>,
    val carWidth: ActiveGuidanceRead<Int>,
    val carHeight: ActiveGuidanceRead<Int>,
    val carLength: ActiveGuidanceRead<Int>,
    val carWeight: ActiveGuidanceRead<Int>,
    val freightOption: ActiveGuidanceRead<Boolean>,
    val freightAvoidUTurn: ActiveGuidanceRead<Boolean>,
    val freightAvoidLaneCnt: ActiveGuidanceRead<Int>,
    val freightAvoidWaterProtection: ActiveGuidanceRead<Boolean>,
    val freightAvoidCityRestriction: ActiveGuidanceRead<String>,
    val autonomousDrivingOption: ActiveGuidanceRead<Boolean>,
    val autonomousUseAutonomousDrivingLink: ActiveGuidanceRead<Boolean>,
    val autonomousOddId: ActiveGuidanceRead<Int>,
    val preferredRouteOption: ActiveGuidanceRead<Boolean>,
    val preferredPredefinedOptionType: ActiveGuidanceRead<String>,
    val preferredPredefinedOptionExtra: ActiveGuidanceRead<String>,
) {
    val complete: Boolean
        get() = listOf(
            carType,
            fuel,
            useHipass,
            usage,
            carWidth,
            carHeight,
            carLength,
            carWeight,
            freightOption,
            freightAvoidUTurn,
            freightAvoidLaneCnt,
            freightAvoidWaterProtection,
            freightAvoidCityRestriction,
            autonomousDrivingOption,
            autonomousUseAutonomousDrivingLink,
            autonomousOddId,
            preferredRouteOption,
            preferredPredefinedOptionType,
            preferredPredefinedOptionExtra,
        ).all { it.state.isReadableNullable() }
}

data class ActiveGuidanceConfigurationObservation(
    val routeConfiguration: ActiveGuidanceRead<ActiveGuidanceRouteConfigurationProjection>,
    val useMultiRoute: ActiveGuidanceRead<Boolean>,
    val routePriority: ActiveGuidanceRead<String>,
    val routeAvoidOptions: ActiveGuidanceRead<Int>,
) {
    val complete: Boolean
        get() = routeConfiguration.state == ActiveGuidanceReadState.VALUE &&
            routeConfiguration.value?.complete == true &&
            useMultiRoute.state == ActiveGuidanceReadState.VALUE &&
            routePriority.state == ActiveGuidanceReadState.VALUE &&
            routeAvoidOptions.state == ActiveGuidanceReadState.VALUE
}

data class ActiveGuidanceRequestedRouteOptions(
    val routePriority: String,
    val routeAvoidOptions: Int,
    val routeConfigurationArgumentState: ActiveGuidanceReadState =
        ActiveGuidanceReadState.SDK_NULL,
)

data class ActiveGuidanceLocationObservation(
    val rawPresent: Boolean,
    val matchedPresent: Boolean,
    val primaryRoutePresent: Boolean,
    val primaryKatecX: ActiveGuidanceRead<Double>,
    val primaryKatecY: ActiveGuidanceRead<Double>,
    val roadContextPresent: Boolean,
)

data class ActiveGuidanceRemainingObservation(
    val state: ActiveGuidanceReadState,
    val value: Int? = null,
    val unavailableReason: String? = null,
) {
    init {
        require((state == ActiveGuidanceReadState.VALUE) == (value != null))
    }
}

data class ActiveGuidanceSdkObservation(
    val guidanceStateAvailable: Boolean,
    val tripPresent: Boolean,
    val tripReadState: ActiveGuidanceReadState,
    val tripLocalReference: Any?,
    val goal: ActiveGuidanceRead<ActiveGuidancePoiObservation>,
    val vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
    val passedVias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
    val routePresent: Boolean,
    val routeLocalReference: Any?,
    val rawRouteReferences: ActiveGuidanceRead<List<Any?>> = if (routePresent) {
        ActiveGuidanceRead.value(listOf(routeLocalReference))
    } else {
        ActiveGuidanceRead.sdkNull()
    },
    val routeKeyPresent: Boolean,
    val configuration: ActiveGuidanceConfigurationObservation,
    val remainDist: ActiveGuidanceRemainingObservation,
    val remainTime: ActiveGuidanceRemainingObservation,
)

internal data class LivePlanningInputRecord(
    val generation: Long,
    val clockEpoch: String,
    val createdMonotonicNanos: Long,
    val deadlineMonotonicNanos: Long,
    val engineeringBudgetNanos: Long,
    val lineage: PlanningLineageRecord,
    val noWaypoint: PlanningNoWaypointRecord,
    val destination: PlanningDestinationRecord,
    val origin: PlanningOriginRecord,
    val configuration: PlanningConfigurationRecord,
    val activeRemaining: PlanningActiveRemainingRecord,
    val sdkVersion: String = PlanningRequestCoordinator.SDK_VERSION,
    val boundaryPolicyVersion: String = POLICY_VERSION,
    val sameContext: String = "SAME_CONTEXT_UNPROVEN",
    val atomicity: String = "UNPROVEN",
) {
    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val fuelExecution: String get() = "OFF"

    companion object {
        const val POLICY_VERSION = "D107_LIVE_INPUT_LEASE_V1"
    }
}

internal class LivePlanningInputHandle private constructor(
    private val ownerToken: Any,
    private val leaseToken: Any,
    val generation: Long,
) {
    fun matches(owner: Any, lease: Any, expectedGeneration: Long): Boolean =
        ownerToken === owner && leaseToken === lease && generation == expectedGeneration

    companion object {
        fun issue(owner: Any, lease: Any, generation: Long) =
            LivePlanningInputHandle(owner, lease, generation)
    }
}

internal data class LivePlanningInputResult(
    val status: String,
    val reason: String? = null,
    val record: LivePlanningInputRecord? = null,
    val handle: LivePlanningInputHandle? = null,
) {
    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val fuelExecution: String get() = "OFF"

    fun toSanitizedDiagnostic(): String = buildString {
        append("LIVE_INPUT_LEASE")
        append("\nstatus=").append(status)
        append("\nreason=").append(reason ?: "NONE")
        append("\nlineage_bound=").append(record != null)
        append("\ntrip_ref_bound=").append(record != null)
        append("\nroute_singleton_bound=").append(record != null)
        append("\nno_waypoint_admitted=").append(record?.noWaypoint?.admitted == true)
        append("\nd_admitted=").append(record != null)
        append("\no_admitted=").append(record != null)
        append("\nconfig_admitted=").append(record != null)
        append("\noptions_admitted=").append(record != null)
        append("\ndeadline_valid=false")
        append("\nplanning_dispatch=false")
        append("\nexecution_authorized=false")
        append("\nsame_context=SAME_CONTEXT_UNPROVEN")
        append("\natomicity=UNPROVEN")
        append("\nfuel_execution=OFF")
    }
}

/** Input-preparation facts only. This record is never a dispatch capability. */
internal data class BFactoryMechanicsInput(
    val profilePolicyVersion: String,
    val scope: String,
    val liveLeasePolicyVersion: String,
    val liveLeaseGeneration: Long,
    val sdkVersion: String,
    val origin: PlanningOriginRecord,
    val originConstructorRecipeVersion: String,
    val destination: PlanningDestinationRecord,
    val submittedViasCount: Int,
    val submittedViasPolicy: String,
    val csIdPolicy: String,
    val noWaypoint: PlanningNoWaypointRecord,
    val configuration: PlanningConfigurationRecord,
    val configurationApplication: String,
    val lineage: PlanningLineageRecord,
    val clockEpoch: String,
    val createdMonotonicNanos: Long,
    val engineeringBudgetNanos: Long,
    val deadlineMonotonicNanos: Long,
) {
    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val fuelExecution: String get() = "OFF"

    companion object {
        const val POLICY_VERSION = "B_FACTORY_MECHANICS_INPUT_V1"
        const val SCOPE = "SDK_REQUEST_MECHANICS_B_FACTORY_ONLY"
        const val ORIGIN_RECIPE = "B_ORIGIN_CONSTRUCTOR_RECIPE_V1"
        const val ZERO_VIAS = "EXPLICIT_EMPTY_MUTABLE_LIST_AT_FUTURE_CALL_ONLY"
        const val NULL_CSID = "NULL"
        const val UNAPPLIED_CONFIG = "UNAPPLIED_PROVENANCE_ONLY"
    }
}

internal class BFactoryMechanicsInputHandle private constructor(
    private val ownerToken: Any,
    private val parentToken: Any,
    private val profileToken: Any,
) {
    fun matches(owner: Any, parent: Any, profile: Any): Boolean =
        ownerToken === owner && parentToken === parent && profileToken === profile

    companion object {
        fun issue(owner: Any, parent: Any, profile: Any) =
            BFactoryMechanicsInputHandle(owner, parent, profile)
    }
}

internal data class BFactoryMechanicsInputResult(
    val status: String,
    val reason: String? = null,
    val record: BFactoryMechanicsInput? = null,
    val handle: BFactoryMechanicsInputHandle? = null,
) {
    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val fuelExecution: String get() = "OFF"

    fun toSanitizedDiagnostic(): String = buildString {
        append("B_FACTORY_INPUT_PROFILE")
        append("\nstatus=").append(status)
        append("\nreason=").append(reason ?: "NONE")
        append("\ninput_bound=").append(record != null)
        append("\nparent_live_lease_valid=false")
        append("\ncurrently_owned=false")
        append("\nzero_vias=").append(record?.submittedViasCount == 0)
        append("\ncsid_policy=").append(record?.csIdPolicy ?: "NONE")
        append("\nconfig_provenance=").append(record?.configurationApplication ?: "NONE")
        append("\nsame_context=SAME_CONTEXT_UNPROVEN")
        append("\natomicity=UNPROVEN")
        append("\nplanning_dispatch=false")
        append("\nexecution_authorized=false")
        append("\nfuel_execution=OFF")
    }
}

data class ActiveGuidanceLaunchManifest(
    val goal: ActiveGuidancePoiObservation,
    val orderedStops: List<ActiveGuidancePoiObservation>,
    val stopsExplicitlyEmpty: Boolean,
    val requestedRouteOptions: ActiveGuidanceRequestedRouteOptions,
)

data class ActiveGuidanceObservationHeader(
    val processEpoch: String,
    val launchGeneration: Long,
    val observationGeneration: Long,
    val guidanceEpoch: Long,
    val routeEpoch: Long,
    val locationSequence: Long,
    val progressSequence: Long,
    val lifecycleEpoch: Long,
)

data class ActiveGuidanceObservationEnvelope(
    val header: ActiveGuidanceObservationHeader,
    val target: ActiveGuidancePoiObservation,
    val vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
    val passedVias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
    val requestedRouteOptions: ActiveGuidanceRequestedRouteOptions,
    val configuration: ActiveGuidanceConfigurationObservation,
    val originKatecX: Double,
    val originKatecY: Double,
    val remainDist: ActiveGuidanceRemainingObservation,
    val remainTime: ActiveGuidanceRemainingObservation,
    val captureStartedMonotonicNanos: Long,
    val captureFinishedMonotonicNanos: Long,
)

data class ActiveGuidanceSnapshotResult(
    val status: String,
    val header: ActiveGuidanceObservationHeader,
    val continuityState: String,
    val continuityReason: String?,
    val launchBinding: String,
    val pendingLaunchGeneration: Long?,
    val boundGuidanceGeneration: Long?,
    val oldGenerationInvalidated: Boolean,
    val guidanceStartObserved: Boolean,
    val guidanceStateAvailable: Boolean,
    val tripPresent: Boolean,
    val tripReadState: ActiveGuidanceReadState,
    val goalReadState: ActiveGuidanceReadState,
    val goalMatchesLaunch: Boolean?,
    val targetProjectionComplete: Boolean,
    val targetExtensionState: ActiveGuidanceTargetExtensionState?,
    val launchStopsExplicitlyEmpty: Boolean?,
    val sdkViasState: ActiveGuidanceReadState,
    val sdkViasCount: Int?,
    val passedViasState: ActiveGuidanceReadState,
    val passedViasCount: Int?,
    val noWaypointBasisAdmitted: Boolean,
    val routePresent: Boolean,
    val routeKeyPresent: Boolean,
    val routeConfigurationState: ActiveGuidanceReadState,
    val configurationComplete: Boolean,
    val configurationMatchesStart: Boolean?,
    val routePriorityState: ActiveGuidanceReadState,
    val routeAvoidOptionsState: ActiveGuidanceReadState,
    val useMultiRouteState: ActiveGuidanceReadState,
    val locationObserved: Boolean,
    val rawLocationPresent: Boolean,
    val matchedLocationPresent: Boolean,
    val primaryRouteLocationPresent: Boolean,
    val originReadState: ActiveGuidanceReadState,
    val originFinite: Boolean,
    val roadContextPresent: Boolean,
    val captureProjectionStable: Boolean,
    val captureBracketStable: Boolean,
    val snapshotInvalidated: Boolean,
    val invalidationReason: String?,
    val remainDist: ActiveGuidanceRemainingObservation,
    val remainTime: ActiveGuidanceRemainingObservation,
    val envelope: ActiveGuidanceObservationEnvelope?,
    val observerMutationCalls: Int,
) {
    fun toDisplayText(sdkVersion: String): String = buildString {
        append("G6_ACTIVE_OBSERVATION_ENVELOPE")
        append("\nmode=OBSERVATION_ONLY")
        append("\nstatus=").append(status)
        append("\nsdk_version=").append(sdkVersion)
        append("\ncontinuity_state=").append(continuityState).append(" (APP_LOCAL)")
        append("\ncontinuity_reason=").append(continuityReason ?: "NONE")
        append("\nlaunch_binding=").append(launchBinding).append(" (APP_LOCAL)")
        append("\npending_launch_generation=").append(pendingLaunchGeneration ?: "NONE").append(" (APP_LOCAL)")
        append("\nbound_guidance_generation=").append(boundGuidanceGeneration ?: "NONE").append(" (APP_LOCAL)")
        append("\nobservation_generation=").append(header.observationGeneration).append(" (APP_LOCAL)")
        append("\nold_generation_invalidated=").append(oldGenerationInvalidated)
        append("\nguidance_start_observed=").append(guidanceStartObserved)
        append("\nprocess_epoch_present=true (APP_LOCAL)")
        append("\nlaunch_generation=").append(header.launchGeneration).append(" (APP_LOCAL)")
        append("\nguidance_epoch=").append(header.guidanceEpoch).append(" (APP_LOCAL)")
        append("\nguidance_state_available=").append(guidanceStateAvailable)
        append("\ntrip_present=").append(tripPresent)
        append("\ntrip_read_state=").append(tripReadState)
        append("\ngoal_read_state=").append(goalReadState)
        append("\ngoal_matches_launch=").append(goalMatchesLaunch ?: "UNKNOWN")
        append("\ntarget_projection_complete=").append(targetProjectionComplete)
        append("\ntarget_extension_state=").append(targetExtensionState ?: "UNKNOWN")
        append("\nlaunch_stops_explicitly_empty=").append(launchStopsExplicitlyEmpty ?: "UNKNOWN")
        append("\nsdk_vias_state=").append(sdkViasState)
        append("\nsdk_vias_count=").append(sdkViasCount ?: "UNKNOWN")
        append("\npassed_vias_state=").append(passedViasState)
        append("\npassed_vias_count=").append(passedViasCount ?: "UNKNOWN")
        append("\nno_waypoint_basis_admitted=").append(noWaypointBasisAdmitted)
        append("\nroute_present=").append(routePresent)
        append("\nroute_key_present=").append(routeKeyPresent)
        append("\nroute_configuration_state=").append(routeConfigurationState)
        append("\nlaunch_route_configuration_argument_state=").append(
            envelope?.requestedRouteOptions?.routeConfigurationArgumentState ?: "UNKNOWN",
        )
        append("\nconfiguration_complete=").append(configurationComplete)
        append("\nconfiguration_matches_start=").append(configurationMatchesStart ?: "UNKNOWN")
        append("\nroute_priority_state=").append(routePriorityState)
        append("\nroute_avoid_options_state=").append(routeAvoidOptionsState)
        append("\nuse_multi_route_state=").append(useMultiRouteState)
        append("\nroute_epoch=").append(header.routeEpoch).append(" (APP_LOCAL)")
        append("\nlocation_observed=").append(locationObserved)
        append("\nraw_location_present=").append(rawLocationPresent)
        append("\nmatched_location_present=").append(matchedLocationPresent)
        append("\nprimary_route_location_present=").append(primaryRouteLocationPresent)
        append("\norigin_read_state=").append(originReadState)
        append("\norigin_finite=").append(originFinite)
        append("\nroad_context_present=").append(roadContextPresent)
        append("\nlocation_sequence=").append(header.locationSequence).append(" (APP_LOCAL)")
        append("\nprogress_sequence=").append(header.progressSequence).append(" (APP_LOCAL)")
        append("\nlifecycle_epoch=").append(header.lifecycleEpoch).append(" (APP_LOCAL)")
        append("\nremain_dist_state=").append(remainDist.state)
        append("\nremain_dist_m=").append(remainDist.value ?: "UNAVAILABLE")
        append("\nremain_time_state=").append(remainTime.state)
        append("\nremain_time_s=").append(remainTime.value ?: "UNAVAILABLE")
        append("\nheading_semantics=UNKNOWN")
        append("\nmeasurement_time_semantics=UNKNOWN")
        append("\naccuracy_semantics=UNKNOWN")
        append("\neffective_context=UNKNOWN")
        append("\ncapture_projection_stable=").append(captureProjectionStable)
        append("\ncapture_bracket_stable=").append(captureBracketStable)
        append("\nenvelope_complete=").append(envelope != null)
        append("\nsnapshot_invalidated=").append(snapshotInvalidated)
        append("\ninvalidation_reason=").append(invalidationReason ?: "NONE")
        append("\natomicity=UNPROVEN")
        append("\nplanning_dispatch=false")
        append("\nobserver_mutation_calls=").append(observerMutationCalls)
        append("\nfuel_execution=OFF")
    }
}

class ActiveGuidanceObservationState private constructor(
    val processEpoch: String,
    private val monotonicNanos: () -> Long,
    private val liveClock: (() -> PlanningBoundaryClockSample)?,
    private val beforeBOnlyReservationCasForTest: () -> Unit,
) {
    /** Ordinary construction fixes callback ingress to the no-op scheduling path. */
    constructor(
        processEpoch: String = UUID.randomUUID().toString(),
        monotonicNanos: () -> Long = System::nanoTime,
        liveClock: (() -> PlanningBoundaryClockSample)? = null,
    ) : this(processEpoch, monotonicNanos, liveClock, {})

    companion object {
        private const val MAX_REAL_TIMEOUT_REARMS = 8

        /** Internal source-level test seam; never forwarded by a production caller. */
        internal fun withPreReservationCasHookForTest(
            processEpoch: String,
            liveClock: (() -> PlanningBoundaryClockSample)?,
            beforeReservationCas: () -> Unit,
        ): ActiveGuidanceObservationState =
            ActiveGuidanceObservationState(
                processEpoch, System::nanoTime, liveClock, beforeReservationCas,
            )
    }
    private enum class Continuity { UNBOUND, PENDING, BOUND, LOST }

    private enum class LiveAttemptKind { ISSUE, PREFLIGHT }

    private data class BProfile(
        val token: Any,
        val parent: LiveLease,
        val record: BFactoryMechanicsInput,
    )

    private data class BProfileAttempt(
        val token: Any,
        val parent: LiveLease,
        val eventSequence: Long,
    )

    /** Only the observer monitor changes operation state; mailbox ingress is lock-free. */
    private class BOperation(
        val token: Any,
        val profile: BProfile,
        val parent: LiveLease,
        val eventSequence: Long,
        val handle: BOnlyFakeOperationHandle = BOnlyFakeOperationHandle.issue(token),
        val mailbox: BOnlyFakeMailbox = BOnlyFakeMailbox(),
        var state: String = "INSTALLED",
        var reason: String? = null,
        var invocationConsumed: Boolean = false,
        val phase: BOnlyOperationPhase = BOnlyOperationPhase(),
    )

    private class BRealOperation(
        val token: Any,
        val profile: BProfile,
        val parent: LiveLease,
        val eventSequence: Long,
        val readiness: BOnlySdkReadiness,
        val binding: BOnlyExperimentBinding,
        val gate: BOnlyExperimentGate,
        val timing: BOnlyRealTiming,
        val handle: BOnlyRealOperationHandle = BOnlyRealOperationHandle.issue(token),
        val handoff: BOnlyScheduledCallbackHandoff = BOnlyScheduledCallbackHandoff(),
        val phase: BOnlyOperationPhase = BOnlyOperationPhase(),
        val comparator: AtomicReference<Any?> = AtomicReference(parent.tripReference),
        var reason: String? = null,
        var timeoutTicket: BOnlyRealOperationHandle? = handle,
        var timeoutScheduling: Boolean = false,
        var timeoutDeferred: Boolean = false,
        var callbackDrainDeferred: Boolean = false,
        var timeoutRearms: Int = 0,
    ) {
        fun retire() {
            callbackDrainDeferred = false
            phase.invalidate()
            handoff.retire()
            comparator.set(null)
        }
    }

    private data class LaunchBinding(
        val generation: Long,
        val manifest: ActiveGuidanceLaunchManifest,
        val tripReference: Any?,
        val startConfiguration: ActiveGuidanceConfigurationObservation?,
    )

    private data class LiveAttempt(
        val token: Any,
        val kind: LiveAttemptKind,
        val eventSequence: Long,
        val lease: LiveLease? = null,
    )

    private data class LiveLease(
        val token: Any,
        val generation: Long,
        val tripReference: Any,
        val routeReference: Any,
        val record: LivePlanningInputRecord,
    )

    /** Private ownership of one in-progress location callback's copied origin. */
    private class LocationCopyTicket(
        val owner: Any,
        val event: Long,
        val lineage: ActiveGuidanceObservationHeader,
    ) {
        fun matches(owner: Any, event: Long, lineage: ActiveGuidanceObservationHeader): Boolean =
            this.owner === owner && this.event == event && this.lineage == lineage
    }

    private data class FrozenLiveObservation(
        val header: ActiveGuidanceObservationHeader,
        val continuityState: String,
        val launchBinding: String,
        val pendingLaunchGeneration: Long?,
        val boundGuidanceGeneration: Long?,
        val guidanceStartObserved: Boolean,
        val launchTarget: ActiveGuidancePoiObservation?,
        val launchStopsExplicitlyEmpty: Boolean?,
        val requestedRouteOptions: ActiveGuidanceRequestedRouteOptions?,
        val startConfiguration: ActiveGuidanceConfigurationObservation?,
        val tripReference: Any?,
        val routeReadState: ActiveGuidanceReadState,
        val routeReferences: List<Any?>?,
        val currentTarget: ActiveGuidanceRead<ActiveGuidancePoiObservation>,
        val vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
        val passedVias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
        val currentConfiguration: ActiveGuidanceConfigurationObservation,
        val originX: ActiveGuidanceRead<Double>,
        val originY: ActiveGuidanceRead<Double>,
        val remainDist: ActiveGuidanceRemainingObservation,
        val remainTime: ActiveGuidanceRemainingObservation,
    )

    private data class LiveAdmissions(
        val origin: PrimaryRouteOriginAdmission,
    )

    private var launchGeneration = 0L
    private var observationGeneration = 0L
    private var guidanceEpoch = 0L
    private var routeEpoch = 0L
    private var locationSequence = 0L
    private var progressSequence = 0L
    private var lifecycleEpoch = 0L
    private var continuity = Continuity.UNBOUND
    private var continuityReason: String? = null
    private var pendingLaunch: LaunchBinding? = null
    private var boundGuidance: LaunchBinding? = null
    private val retiredTripReferences = mutableListOf<Any>()
    private var guidanceStartObserved = false
    private var latestLocation: ActiveGuidanceLocationObservation? = null
    private var boundRouteReference: Any? = null
    private var routeBindingOpen = false
    private var lastEnvelope: ActiveGuidanceObservationEnvelope? = null
    private var lastSnapshotExists = false
    private var priorCaptureInvalidated = false
    private var lastInvalidationReason: String? = null
    private val liveOwnerToken = Any()
    private var liveLeaseGeneration = 0L
    private var liveEventSequence = 0L
    private var liveAttempt: LiveAttempt? = null
    private var currentLiveLease: LiveLease? = null
    private var currentBProfile: BProfile? = null
    private var bProfileAttempt: BProfileAttempt? = null
    private var currentBOperation: BOperation? = null
    private var currentBRealOperation: BRealOperation? = null
    private var realOperationTurn: BRealOperation? = null
    private var consumedBProfile: BProfile? = null
    private var bOperationTurn: BOperation? = null
    private var liveEventProcessingDepth = 0
    private var liveCounterExhausted = false
    private var lastLiveClockNanos: Long? = null
    private var currentLocationCopyTicket: LocationCopyTicket? = null

    val observerMutationCalls: Int
        get() = 0

    @Synchronized
    internal fun issueLivePlanningInputLease(
        engineeringBudgetNanos: Long,
        readSdk: () -> ActiveGuidanceSdkObservation,
    ): LivePlanningInputResult {
        if (liveCounterExhausted) return liveRejected("COUNTER_EXHAUSTED")
        if (liveEventProcessingDepth != 0) return liveRejected("EVENT_PROCESSING")
        if (liveAttempt != null || bOperationTurn != null) return liveRejected("OPERATION_IN_FLIGHT")
        val generation = allocateLiveLeaseGeneration()
            ?: return failLiveCounters("LEASE_GENERATION_EXHAUSTED")
        if (engineeringBudgetNanos <= 0L) return liveRejected("ENGINEERING_BUDGET_INVALID")

        retireCurrentLiveLease()
        val attempt = LiveAttempt(Any(), LiveAttemptKind.ISSUE, liveEventSequence)
        liveAttempt = attempt
        try {
            val clockA = sampleLiveClock()
            if (!ownsLiveAttempt(attempt)) return liveRejected("ADMISSION_LOST")
            if (clockA.epoch.isEmpty()) return liveRejected("CLOCK_EPOCH_INVALID")
            val deadline = try {
                Math.addExact(clockA.monotonicNanos, engineeringBudgetNanos)
            } catch (_: ArithmeticException) {
                return liveRejected("DEADLINE_OVERFLOW")
            }

            val readA = freezeLive(readSdk())
            if (!ownsLiveAttempt(attempt)) return liveRejected("ADMISSION_LOST")
            val admissionA = validateLive(readA)
                ?: return liveRejected("LIVE_INPUT_NOT_ADMITTED")
            if (!ownsLiveAttempt(attempt)) return liveRejected("ADMISSION_LOST")

            val readB = freezeLive(readSdk())
            if (!ownsLiveAttempt(attempt)) return liveRejected("ADMISSION_LOST")
            if (!stableLivePair(readA, readB)) return liveRejected("GUARDED_READS_NOT_STABLE")
            val admissionB = validateLive(readB)
                ?: return liveRejected("LIVE_INPUT_NOT_ADMITTED")
            if (admissionA != admissionB) return liveRejected("ADMISSION_PROJECTION_CHANGED")

            val clockB = sampleLiveClock()
            if (!ownsLiveAttempt(attempt)) return liveRejected("ADMISSION_LOST")
            if (clockB.epoch != clockA.epoch) return liveRejected("CLOCK_EPOCH_DISCONTINUITY")
            if (clockB.monotonicNanos < clockA.monotonicNanos) {
                return liveRejected("CLOCK_MOVED_BACKWARDS")
            }
            if (clockB.monotonicNanos >= deadline) return liveRejected("DEADLINE_EXPIRED")

            val trip = readB.tripReference ?: return liveRejected("ACTIVE_TRIP_MISSING")
            val route = readB.routeReferences?.singleOrNull()
                ?: return liveRejected("ACTIVE_ROUTE_NOT_SINGLETON")
            val record = buildLiveRecord(
                generation,
                engineeringBudgetNanos,
                clockA,
                deadline,
                readB,
                admissionB,
            )
            val lease = LiveLease(Any(), generation, trip, route, record)
            if (!ownsLiveAttempt(attempt)) return liveRejected("ADMISSION_LOST")
            currentLiveLease = lease
            lastLiveClockNanos = clockB.monotonicNanos
            return LivePlanningInputResult(
                status = "LIVE_INPUT_LEASE_ISSUED",
                record = record,
                handle = LivePlanningInputHandle.issue(liveOwnerToken, lease.token, generation),
            )
        } catch (_: Exception) {
            return liveRejected("OPERATION_EXCEPTION")
        } finally {
            if (liveAttempt === attempt) liveAttempt = null
        }
    }

    @Synchronized
    internal fun preflightLivePlanningInputLease(
        handle: LivePlanningInputHandle,
        presentedRecord: LivePlanningInputRecord,
        readSdk: () -> ActiveGuidanceSdkObservation,
    ): LivePlanningInputResult {
        if (liveCounterExhausted) return liveRejected("COUNTER_EXHAUSTED")
        if (liveEventProcessingDepth != 0) return liveRejected("EVENT_PROCESSING")
        if (liveAttempt != null || bOperationTurn != null) return liveRejected("OPERATION_IN_FLIGHT")
        val lease = currentLiveLease
        if (lease == null || presentedRecord !== lease.record ||
            !handle.matches(liveOwnerToken, lease.token, lease.generation)
        ) return liveRejected("NOT_CURRENT_PRIVATE_LEASE")

        val attempt = LiveAttempt(Any(), LiveAttemptKind.PREFLIGHT, liveEventSequence, lease)
        liveAttempt = attempt
        try {
            val clockA = sampleLiveClock()
            if (!ownsLiveAttempt(attempt) || currentLiveLease !== lease) {
                return liveRejected("PREFLIGHT_LOST")
            }
            if (!liveClockValid(clockA, lease.record)) {
                retireExactLiveLease(lease)
                return liveRejected("DEADLINE_OR_CLOCK_INVALID")
            }
            val current = freezeLive(readSdk())
            if (!ownsLiveAttempt(attempt) || currentLiveLease !== lease) {
                return liveRejected("PREFLIGHT_LOST")
            }
            val admissions = validateLive(current)
            if (admissions == null || !matchesLiveRecordAndLease(current, admissions, lease)) {
                retireExactLiveLease(lease)
                return liveRejected("LIVE_INPUT_CHANGED")
            }
            val clockB = sampleLiveClock()
            if (!ownsLiveAttempt(attempt) || currentLiveLease !== lease) {
                return liveRejected("PREFLIGHT_LOST")
            }
            if (clockB.monotonicNanos < clockA.monotonicNanos ||
                !liveClockValid(clockB, lease.record)
            ) {
                retireExactLiveLease(lease)
                return liveRejected("DEADLINE_OR_CLOCK_INVALID")
            }
            lastLiveClockNanos = clockB.monotonicNanos
            return LivePlanningInputResult(
                status = "LIVE_INPUT_LEASE_VALID_DIAGNOSTIC_ONLY",
                record = lease.record,
                handle = handle,
            )
        } catch (_: Exception) {
            if (currentLiveLease === lease) retireExactLiveLease(lease)
            return liveRejected("OPERATION_EXCEPTION")
        } finally {
            if (liveAttempt === attempt) liveAttempt = null
        }
    }

    /** Freezes B factory inputs only; never constructs or dispatches an SDK trip. */
    @Synchronized
    internal fun issueBFactoryMechanicsInput(
        parentHandle: LivePlanningInputHandle,
        presentedParent: LivePlanningInputRecord,
        readSdk: () -> ActiveGuidanceSdkObservation,
        profileSeam: (String) -> Unit = {},
    ): BFactoryMechanicsInputResult {
        if (liveCounterExhausted || liveEventProcessingDepth != 0 ||
            liveAttempt != null || bProfileAttempt != null || bOperationTurn != null || realOperationTurn != null
        ) return bRejected("OWNER_BUSY_OR_INVALID")
        val parent = currentLiveLease ?: return bRejected("PARENT_NOT_CURRENT")
        if (presentedParent !== parent.record ||
            !parentHandle.matches(liveOwnerToken, parent.token, parent.generation)
        ) return bRejected("PARENT_NOT_CURRENT")
        val attempt = BProfileAttempt(Any(), parent, liveEventSequence)
        bProfileAttempt = attempt
        try {
            profileSeam("FIRST_CLOCK")
            if (!ownsBProfileAttempt(attempt)) return bRejected("ADMISSION_LOST")
            val clockA = sampleLiveClock()
            if (!ownsBProfileAttempt(attempt)) return bRejected("ADMISSION_LOST")
            if (!liveClockValid(clockA, parent.record)) {
                retireExactLiveLease(parent)
                return bRejected("DEADLINE_OR_CLOCK_INVALID")
            }
            profileSeam("PARENT_PREFLIGHT")
            if (!ownsBProfileAttempt(attempt)) return bRejected("ADMISSION_LOST")
            val checked = preflightLivePlanningInputLease(parentHandle, presentedParent, readSdk)
            if (!ownsBProfileAttempt(attempt)) return bRejected("ADMISSION_LOST")
            if (checked.status != "LIVE_INPUT_LEASE_VALID_DIAGNOSTIC_ONLY" ||
                checked.record !== parent.record
            ) return bRejected("PARENT_PREFLIGHT_FAILED")
            profileSeam("INPUT_VALIDATION")
            if (!ownsBProfileAttempt(attempt)) return bRejected("ADMISSION_LOST")
            if (!parent.record.noWaypoint.admitted ||
                !parent.record.noWaypoint.launchStopsExplicitlyEmpty ||
                parent.record.noWaypoint.viasCount != 0 ||
                parent.record.noWaypoint.passedViasCount != 0
            ) return bRejected("NO_WAYPOINT_REQUIRED")
            val record = bRecord(parent.record)
            profileSeam("FINAL_CLOCK")
            if (!ownsBProfileAttempt(attempt)) return bRejected("ADMISSION_LOST")
            val clockB = sampleLiveClock()
            if (!ownsBProfileAttempt(attempt)) return bRejected("ADMISSION_LOST")
            if (clockB.monotonicNanos < clockA.monotonicNanos ||
                !liveClockValid(clockB, parent.record)
            ) {
                retireExactLiveLease(parent)
                return bRejected("DEADLINE_OR_CLOCK_INVALID")
            }
            profileSeam("BEFORE_PUBLICATION")
            if (!ownsBProfileAttempt(attempt)) return bRejected("ADMISSION_LOST")
            val profile = BProfile(Any(), parent, record)
            retireBOperation()
            currentBProfile = profile
            consumedBProfile = null
            lastLiveClockNanos = clockB.monotonicNanos
            return BFactoryMechanicsInputResult(
                "B_FACTORY_INPUT_ISSUED", record = record,
                handle = BFactoryMechanicsInputHandle.issue(liveOwnerToken, parent.token, profile.token),
            )
        } catch (_: Exception) {
            if (ownsBProfileAttempt(attempt)) retireExactLiveLease(parent)
            return bRejected("OPERATION_EXCEPTION")
        } finally {
            if (bProfileAttempt === attempt) bProfileAttempt = null
        }
    }

    @Synchronized
    internal fun preflightBFactoryMechanicsInput(
        handle: BFactoryMechanicsInputHandle,
        presentedRecord: BFactoryMechanicsInput,
        parentHandle: LivePlanningInputHandle,
        presentedParent: LivePlanningInputRecord,
        readSdk: () -> ActiveGuidanceSdkObservation,
        profileSeam: (String) -> Unit = {},
    ): BFactoryMechanicsInputResult {
        if (liveCounterExhausted || liveEventProcessingDepth != 0 ||
            liveAttempt != null || bProfileAttempt != null || bOperationTurn != null
        ) return bRejected("OWNER_BUSY_OR_INVALID")
        val profile = currentBProfile ?: return bRejected("PROFILE_NOT_CURRENT")
        val parent = profile.parent
        if (currentLiveLease !== parent || presentedParent !== parent.record ||
            presentedRecord !== profile.record ||
            !parentHandle.matches(liveOwnerToken, parent.token, parent.generation) ||
            !handle.matches(liveOwnerToken, parent.token, profile.token)
        ) return bRejected("PROFILE_NOT_CURRENT")
        val attempt = BProfileAttempt(Any(), parent, liveEventSequence)
        bProfileAttempt = attempt
        try {
            profileSeam("FIRST_CLOCK")
            if (!ownsBProfileAttempt(attempt, profile)) return bRejected("PREFLIGHT_LOST")
            val clockA = sampleLiveClock()
            if (!ownsBProfileAttempt(attempt, profile)) return bRejected("PREFLIGHT_LOST")
            if (!liveClockValid(clockA, parent.record)) {
                retireExactLiveLease(parent)
                return bRejected("DEADLINE_OR_CLOCK_INVALID")
            }
            profileSeam("PARENT_PREFLIGHT")
            if (!ownsBProfileAttempt(attempt, profile)) return bRejected("PREFLIGHT_LOST")
            val checked = preflightLivePlanningInputLease(parentHandle, presentedParent, readSdk)
            if (!ownsBProfileAttempt(attempt, profile)) return bRejected("PREFLIGHT_LOST")
            if (checked.status != "LIVE_INPUT_LEASE_VALID_DIAGNOSTIC_ONLY" ||
                checked.record !== parent.record
            ) return bRejected("PARENT_PREFLIGHT_FAILED")
            profileSeam("INPUT_VALIDATION")
            if (!ownsBProfileAttempt(attempt, profile)) return bRejected("PREFLIGHT_LOST")
            if (presentedRecord != bRecord(parent.record) ||
                !parent.record.noWaypoint.admitted ||
                !parent.record.noWaypoint.launchStopsExplicitlyEmpty ||
                parent.record.noWaypoint.viasCount != 0 ||
                parent.record.noWaypoint.passedViasCount != 0
            ) {
                retireExactLiveLease(parent)
                return bRejected("PROFILE_POLICY_INVALID")
            }
            profileSeam("FINAL_CLOCK")
            if (!ownsBProfileAttempt(attempt, profile)) return bRejected("PREFLIGHT_LOST")
            val clockB = sampleLiveClock()
            if (!ownsBProfileAttempt(attempt, profile)) return bRejected("PREFLIGHT_LOST")
            if (clockB.monotonicNanos < clockA.monotonicNanos ||
                !liveClockValid(clockB, parent.record)
            ) {
                retireExactLiveLease(parent)
                return bRejected("DEADLINE_OR_CLOCK_INVALID")
            }
            profileSeam("BEFORE_PUBLICATION")
            if (!ownsBProfileAttempt(attempt, profile)) return bRejected("PREFLIGHT_LOST")
            lastLiveClockNanos = clockB.monotonicNanos
            return BFactoryMechanicsInputResult(
                "B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY", record = profile.record, handle = handle,
            )
        } catch (_: Exception) {
            if (ownsBProfileAttempt(attempt, profile)) retireExactLiveLease(parent)
            return bRejected("OPERATION_EXCEPTION")
        } finally {
            if (bProfileAttempt === attempt) bProfileAttempt = null
        }
    }

    private fun ownsBProfileAttempt(attempt: BProfileAttempt, profile: BProfile? = null): Boolean =
        !liveCounterExhausted && bProfileAttempt === attempt &&
            currentLiveLease === attempt.parent && liveEventProcessingDepth == 0 &&
            liveEventSequence == attempt.eventSequence &&
            liveAttempt == null &&
            (profile == null || currentBProfile === profile)

    private fun bRecord(parent: LivePlanningInputRecord) = BFactoryMechanicsInput(
        BFactoryMechanicsInput.POLICY_VERSION, BFactoryMechanicsInput.SCOPE,
        parent.boundaryPolicyVersion, parent.generation, parent.sdkVersion,
        parent.origin.copy(), BFactoryMechanicsInput.ORIGIN_RECIPE,
        parent.destination.copy(projection = parent.destination.projection.copyDeepLive()),
        0, BFactoryMechanicsInput.ZERO_VIAS, BFactoryMechanicsInput.NULL_CSID,
        parent.noWaypoint.copy(),
        parent.configuration.copy(projection = parent.configuration.projection.copyDeepLive()),
        BFactoryMechanicsInput.UNAPPLIED_CONFIG, parent.lineage.copy(),
        parent.clockEpoch, parent.createdMonotonicNanos, parent.engineeringBudgetNanos,
        parent.deadlineMonotonicNanos,
    )

    private fun bRejected(reason: String) = BFactoryMechanicsInputResult(
        "B_FACTORY_INPUT_REJECTED", reason = reason,
    )

    /**
     * D-115 fake-only one-operation turn. No production caller or SDK executor exists.
     * All external preparation belongs before this final owner turn.
     */
    @Synchronized
    internal fun startBOnlyFakeOperation(
        profileHandle: BFactoryMechanicsInputHandle,
        presentedProfile: BFactoryMechanicsInput,
        parentHandle: LivePlanningInputHandle,
        presentedParent: LivePlanningInputRecord,
        readSdk: () -> ActiveGuidanceSdkObservation,
        executor: BOnlyFakeExecutor,
        profileSeam: (String) -> Unit = {},
        callbackSeam: (String) -> Unit = {},
    ): BOnlyFakeOperationResult {
        if (bOperationTurn != null || liveAttempt != null || bProfileAttempt != null ||
            liveEventProcessingDepth != 0 || liveCounterExhausted
        ) return bOperationRejected("OWNER_BUSY_OR_INVALID")
        val profile = currentBProfile ?: return bOperationRejected("PROFILE_NOT_CURRENT")
        val parent = profile.parent
        if (currentLiveLease !== parent || presentedProfile !== profile.record ||
            presentedParent !== parent.record ||
            !profileHandle.matches(liveOwnerToken, parent.token, profile.token) ||
            !parentHandle.matches(liveOwnerToken, parent.token, parent.generation)
        ) return bOperationRejected("PROFILE_NOT_CURRENT")
        if (consumedBProfile === profile) return bOperationRejected("PROFILE_ALREADY_CONSUMED")
        if (currentBOperation != null || currentBRealOperation != null)
            return bOperationRejected("OWNER_BUSY_OR_INVALID")

        val checked = preflightBFactoryMechanicsInput(
            profileHandle, presentedProfile, parentHandle, presentedParent, readSdk, profileSeam,
        )
        if (checked.status != "B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY" ||
            checked.record !== profile.record || currentBProfile !== profile ||
            currentLiveLease !== parent || consumedBProfile === profile ||
            liveEventProcessingDepth != 0 || liveAttempt != null || bProfileAttempt != null
        ) return bOperationRejected("FINAL_PREFLIGHT_REJECTED")

        val operation = BOperation(
            Any(), profile, parent, liveEventSequence,
            mailbox = BOnlyFakeMailbox(beforeBOnlyReservationCasForTest),
        )
        currentBOperation = operation
        consumedBProfile = profile
        bOperationTurn = operation
        try {
            // The final clock is the last external seam. No callback, UI, constructor,
            // status/log or scheduler seam occurs between the following check and invoke.
            val now = sampleLiveClock()
            if (!ownsBOperation(operation)) return bOperationResult(operation)
            if (!liveClockValid(now, parent.record) ||
                now.monotonicNanos < (lastLiveClockNanos ?: profile.record.createdMonotonicNanos)
            ) {
                failBOperation(operation, "DEADLINE_OR_CLOCK_INVALID", retireParent = true)
                return bOperationResult(operation)
            }
            lastLiveClockNanos = now.monotonicNanos
            if (!ownsBOperation(operation)) return bOperationResult(operation)
            operation.phase.issuing()
            operation.state = operation.phase.state
            operation.invocationConsumed = operation.phase.invocationConsumed
            try {
                executor.invoke(operation.mailbox::reserve)
                if (ownsBOperation(operation)) {
                    operation.phase.returned()
                    operation.state = operation.phase.state
                    reconcileBOperation(operation, callbackSeam)
                }
            } catch (_: Exception) {
                // A synchronous callback is provisional until normal invoke return.
                if (ownsBOperation(operation)) failBOperation(operation, "INVOCATION_EXCEPTION")
            }
            return bOperationResult(operation)
        } catch (_: Exception) {
            if (ownsBOperation(operation)) {
                failBOperation(operation, "CLOCK_OR_OPERATION_EXCEPTION", retireParent = true)
            }
            return bOperationResult(operation)
        } finally {
            if (bOperationTurn === operation) bOperationTurn = null
        }
    }

    /** Explicit fake owner drain/timeout; callback ingress itself never takes this monitor. */
    @Synchronized
    internal fun drainBOnlyFakeOperation(
        handle: BOnlyFakeOperationHandle,
        profileHandle: BFactoryMechanicsInputHandle,
        presentedProfile: BFactoryMechanicsInput,
        parentHandle: LivePlanningInputHandle,
        presentedParent: LivePlanningInputRecord,
        callbackSeam: (String) -> Unit = {},
    ): BOnlyFakeOperationResult {
        val operation = currentBOperation ?: return bOperationRejected("STALE_OPERATION")
        val profile = operation.profile
        val parent = operation.parent
        if (!handle.matches(operation.token) || handle !== operation.handle ||
            presentedProfile !== profile.record || presentedParent !== parent.record ||
            !profileHandle.matches(liveOwnerToken, parent.token, profile.token) ||
            !parentHandle.matches(liveOwnerToken, parent.token, parent.generation)
        ) return bOperationRejected("STALE_OPERATION")
        if (!ownsBOperation(operation)) return bOperationRejected("STALE_OPERATION")
        if (operation.state == "COMPLETE" || operation.state == "FAILED") {
            return bOperationResult(operation)
        }
        if (bOperationTurn != null || operation.state == "ISSUING") {
            return bOperationRejected("OPERATION_IN_FLIGHT")
        }
        bOperationTurn = operation
        try {
            reconcileBOperation(operation, callbackSeam)
            return bOperationResult(operation)
        } finally {
            if (bOperationTurn === operation) bOperationTurn = null
        }
    }

    private fun reconcileBOperation(operation: BOperation, seam: (String) -> Unit) {
        if (!ownsBOperation(operation) || operation.state != "AWAITING_CALLBACK") return
        try {
            val now = sampleLiveClock()
            if (!ownsBOperation(operation)) return
            if (!liveClockValid(now, operation.parent.record)) {
                failBOperation(operation, "DEADLINE_OR_CLOCK_INVALID", retireParent = true)
                return
            }
            lastLiveClockNanos = now.monotonicNanos
            val facts = operation.mailbox.reserved() ?: return // no callback yet
            seam("CALLBACK_VALIDATE")
            if (!ownsBOperation(operation)) return
            val finalClock = sampleLiveClock()
            if (!ownsBOperation(operation)) return
            if (finalClock.monotonicNanos < now.monotonicNanos ||
                !liveClockValid(finalClock, operation.parent.record)
            ) {
                failBOperation(operation, "DEADLINE_OR_CLOCK_INVALID", retireParent = true)
                return
            }
            lastLiveClockNanos = finalClock.monotonicNanos
            when {
                bOnlyCallbackFailure(BOnlyCallbackFacts(
                    facts.errorPresent, facts.tripPresent, facts.activeTripAlias,
                    facts.contextApproved,
                )) != null -> failBOperation(operation, bOnlyCallbackFailure(BOnlyCallbackFacts(
                    facts.errorPresent, facts.tripPresent, facts.activeTripAlias,
                    facts.contextApproved,
                ))!!)
                else -> {
                    operation.phase.complete()
                    operation.state = operation.phase.state
                    operation.mailbox.retire()
                }
            }
        } catch (_: Exception) {
            if (ownsBOperation(operation)) {
                failBOperation(operation, "CALLBACK_OR_CLOCK_EXCEPTION", retireParent = true)
            }
        }
    }

    private fun ownsBOperation(operation: BOperation): Boolean =
        currentBOperation === operation && consumedBProfile === operation.profile &&
            currentBProfile === operation.profile && currentLiveLease === operation.parent &&
            operation.profile.parent === operation.parent &&
            operation.profile.record.deadlineMonotonicNanos ==
                operation.parent.record.deadlineMonotonicNanos &&
            liveEventSequence == operation.eventSequence && liveEventProcessingDepth == 0 &&
            !liveCounterExhausted

    private fun failBOperation(operation: BOperation, reason: String, retireParent: Boolean = false) {
        if (!ownsBOperation(operation) ||
            operation.state == "COMPLETE" || operation.state == "FAILED"
        ) return
        operation.phase.fail()
        operation.state = operation.phase.state
        operation.reason = reason
        operation.mailbox.retire()
        if (retireParent) retireExactLiveLease(operation.parent)
    }

    private fun bOperationResult(operation: BOperation) = when (operation.state) {
        "COMPLETE" -> BOnlyFakeOperationResult(
            "B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY", handle = operation.handle,
        )
        "FAILED" -> BOnlyFakeOperationResult(
            "B_FACTORY_OPERATION_FAILED", reason = operation.reason, handle = operation.handle,
        )
        "INVALIDATED" -> bOperationRejected("OPERATION_INVALIDATED")
        else -> BOnlyFakeOperationResult("B_FACTORY_OPERATION_PENDING", handle = operation.handle)
    }

    private fun bOperationRejected(reason: String) =
        BOnlyFakeOperationResult("B_FACTORY_OPERATION_REJECTED", reason = reason)



    /**
     * D-126 dormant real turn. Exact profile/parent validation and the last clock
     * remain under the same owner monitor as the fixed gate CAS and call.
     */
    @Synchronized
    internal fun startBOnlyRealOperation(
        profileHandle: BFactoryMechanicsInputHandle,
        presentedProfile: BFactoryMechanicsInput,
        parentHandle: LivePlanningInputHandle,
        presentedParent: LivePlanningInputRecord,
        readSdk: () -> ActiveGuidanceSdkObservation,
        graph: BOnlyPreparedGraph,
        readiness: BOnlySdkReadiness,
        binding: BOnlyExperimentBinding,
        gate: BOnlyExperimentGate,
        timing: BOnlyRealTiming,
        call: BOnlyRealCall,
    ): BOnlyRealOperationResult {
        if (!timing.onMain() || !readiness.isCurrent(this) ||
            realOperationTurn != null || bOperationTurn != null ||
            liveAttempt != null || bProfileAttempt != null ||
            liveEventProcessingDepth != 0 || liveCounterExhausted
        ) return realRejected("OWNER_OR_READINESS_INVALID")
        val profile = currentBProfile ?: return realRejected("PROFILE_NOT_CURRENT")
        val parent = profile.parent
        val capturedEventSequence = liveEventSequence
        if (!ownsUnconsumedRealProfile(
            profile, parent, capturedEventSequence, profileHandle, presentedProfile,
            parentHandle, presentedParent, readiness, binding,
        )) return realRejected("PROFILE_NOT_CURRENT")
        val checked = preflightBFactoryMechanicsInput(
            profileHandle, presentedProfile, parentHandle, presentedParent, readSdk,
        )
        if (checked.status != "B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY" ||
            checked.record !== profile.record || !readiness.isCurrent(this)
        ) return realRejected("FINAL_PREFLIGHT_REJECTED")
        val finalContext = try { timing.onMain() } catch (_: Exception) {
            return realRejected("FINAL_PREFLIGHT_REJECTED")
        }
        // The context predicate can reenter this owner and retire or replace the profile.
        // No external seam may run between this exact check and installation.
        if (!finalContext || !ownsUnconsumedRealProfile(
            profile, parent, capturedEventSequence, profileHandle, presentedProfile,
            parentHandle, presentedParent, readiness, binding,
        )) return realRejected("FINAL_PREFLIGHT_REJECTED")

        val operation = BRealOperation(Any(), profile, parent, capturedEventSequence,
            readiness, binding, gate, timing)
        currentBRealOperation = operation
        consumedBProfile = profile
        realOperationTurn = operation
        try {
            val delayNanos = profile.record.deadlineMonotonicNanos -
                (lastLiveClockNanos ?: profile.record.createdMonotonicNanos)
            if (delayNanos <= 0) {
                failRealOperation(operation, "TIMEOUT_SCHEDULING_FAILED")
                return realResult(operation)
            }
            operation.timeoutScheduling = true
            val timeoutPosted = try {
                timing.scheduleTimeout(operation.handle, ceilTimeoutMillis(delayNanos))
            } finally {
                operation.timeoutScheduling = false
            }
            if (!timeoutPosted) {
                failRealOperation(operation, "TIMEOUT_SCHEDULING_FAILED")
                return realResult(operation)
            }
            // Scheduling and the clock are the last external seams.
            val now = sampleLiveClock()
            if (!ownsRealOperation(operation)) return realResult(operation)
            if (!liveClockValid(now, parent.record) ||
                now.monotonicNanos < (lastLiveClockNanos ?: profile.record.createdMonotonicNanos)
            ) {
                failRealOperation(operation, "DEADLINE_OR_CLOCK_INVALID", retireParent = true)
                return realResult(operation)
            }
            lastLiveClockNanos = now.monotonicNanos
            if (!ownsRealOperation(operation)) return realResult(operation)
            val contextApproved = timing.onMain()
            val readinessCurrent = contextApproved && readiness.isCurrent(this)
            // A context predicate may retire this operation and issue a new profile.
            if (!ownsRealOperation(operation)) return realResult(operation)
            if (!readinessCurrent) {
                failRealOperation(operation, "PRE_CONSUME_READINESS_OR_CONTEXT_INVALID")
                return realResult(operation)
            }
            if (!gate.consume(binding)) {
                failRealOperation(operation, "EXPERIMENT_GATE_UNAVAILABLE")
                return realResult(operation)
            }
            // No external hook, dispatch, status callback or queue between CAS and invoke.
            if (!ownsRealOperation(operation) || !readiness.isCurrent(this)) {
                failRealOperation(operation, "POST_CONSUME_INVALID")
                return realResult(operation)
            }
            operation.phase.issuing()
            // The bound callback method retains only this narrow ingress object,
            // never the operation's parent/profile or the prepared graph.
            val callbackIngress = BOnlyRealCallbackIngress(
                operation.handoff, operation.comparator, operation.handle, timing,
            )
            try {
                call.invoke(graph, callbackIngress::receive)
                if (ownsRealOperation(operation)) {
                    operation.phase.returned()
                    reconcileRealOperation(operation)
                    if (ownsRealOperation(operation) && operation.timeoutDeferred)
                        finishDeferredRealTimeout(operation)
                }
            } catch (_: Exception) {
                if (ownsRealOperation(operation))
                    failRealOperation(operation, "INVOCATION_EXCEPTION")
            }
            finishDeferredRealCallback(operation)
            return realResult(operation)
        } catch (_: Exception) {
            if (ownsRealOperation(operation))
                failRealOperation(operation, "CLOCK_OR_OPERATION_EXCEPTION", retireParent = true)
            return realResult(operation)
        } finally {
            if (realOperationTurn === operation) realOperationTurn = null
        }
    }

    /** Timeout tickets are one-use, separate from ordinary callback drains. */
    @Synchronized
    internal fun drainBOnlyRealTimeout(ticket: BOnlyRealOperationHandle): BOnlyRealOperationResult {
        val operation = currentBRealOperation ?: return realRejected("STALE_OPERATION")
        if (operation.timeoutTicket !== ticket || !ownsRealOperation(operation))
            return realRejected("STALE_OPERATION")
        if (operation.phase.state == "COMPLETE" || operation.phase.state == "FAILED" ||
            operation.phase.state == "INVALIDATED"
        ) return realResult(operation)
        // Claim this generation before any reentrant clock or scheduler can deliver it again.
        operation.timeoutTicket = null
        if (operation.timeoutScheduling || realOperationTurn != null ||
            operation.phase.state == "ISSUING"
        ) {
            operation.timeoutDeferred = true
            return realRejected("OPERATION_IN_FLIGHT")
        }
        realOperationTurn = operation
        try {
            finishDeferredRealTimeout(operation)
        } finally {
            finishDeferredRealCallback(operation)
            if (realOperationTurn === operation) realOperationTurn = null
        }
        return realResult(operation)
    }

    private fun finishDeferredRealTimeout(operation: BRealOperation) {
        if (!ownsRealOperation(operation) ||
            (operation.phase.state != "AWAITING_CALLBACK" &&
                operation.phase.state != "INSTALLED")
        ) return
        operation.timeoutDeferred = false
        // The ordinary reconciliation can complete a valid SCHEDULED callback first.
        // An exact deadline/invalid clock fails before any rearm.
        if (operation.phase.state == "INSTALLED") terminalizeAbandonedRealOperation(operation)
        else reconcileRealOperation(operation)
        if (!ownsRealOperation(operation) ||
            operation.phase.state != "AWAITING_CALLBACK" ||
            operation.timeoutTicket != null
        ) return
        try {
            val now = sampleLiveClock()
            if (!ownsRealOperation(operation)) return
            if (!liveClockValid(now, operation.parent.record) ||
                now.monotonicNanos < (lastLiveClockNanos ?:
                    operation.profile.record.createdMonotonicNanos)
            ) {
                failRealOperation(operation, "DEADLINE_OR_CLOCK_INVALID", retireParent = true)
                return
            }
            lastLiveClockNanos = now.monotonicNanos
            val remaining = operation.parent.record.deadlineMonotonicNanos - now.monotonicNanos
            if (remaining <= 0L) {
                failRealOperation(operation, "DEADLINE_OR_CLOCK_INVALID", retireParent = true)
                return
            }
            if (operation.timeoutRearms >= MAX_REAL_TIMEOUT_REARMS) {
                failRealOperation(operation, "TIMEOUT_REARM_FAILED")
                return
            }
            operation.timeoutRearms++
            val nextTicket = BOnlyRealOperationHandle.issue(Any())
            operation.timeoutTicket = nextTicket
            operation.timeoutScheduling = true
            val posted = try {
                operation.timing.scheduleTimeout(nextTicket, ceilTimeoutMillis(remaining))
            } catch (_: Exception) {
                false
            } finally {
                operation.timeoutScheduling = false
            }
            // The scheduler may reenter and consume this ticket before returning.
            if (!ownsRealOperation(operation)) return
            if (!posted || operation.timeoutTicket !== nextTicket ||
                operation.timeoutDeferred
            ) {
                operation.timeoutTicket = null
                operation.timeoutDeferred = false
                failRealOperation(operation, "TIMEOUT_REARM_FAILED")
            }
        } catch (_: Exception) {
            if (ownsRealOperation(operation))
                failRealOperation(operation, "CLOCK_OR_OPERATION_EXCEPTION", retireParent = true)
        }
    }

    private fun ceilTimeoutMillis(positiveNanos: Long): Long =
        positiveNanos / 1_000_000L +
            if (positiveNanos % 1_000_000L == 0L) 0L else 1L

    /** The claimed notice belongs to this exact owner turn, after its last rearm seam. */
    private fun finishDeferredRealCallback(operation: BRealOperation) {
        if (!operation.callbackDrainDeferred) return
        operation.callbackDrainDeferred = false
        if (!ownsRealOperation(operation) || operation.phase.state != "AWAITING_CALLBACK") return
        reconcileRealOperation(operation)
        // A timer can reenter during the callback's clock seams. Never recurse
        // between callback and timeout continuations; unresolved work fails closed.
        if (ownsRealOperation(operation) && operation.phase.state == "AWAITING_CALLBACK" &&
            operation.timeoutDeferred
        ) {
            operation.timeoutTicket = null
            operation.timeoutDeferred = false
            failRealOperation(operation, "TIMEOUT_REARM_FAILED")
        }
    }

    /** Called only after the neutral delivery has atomically claimed ADMITTED. */
    @Synchronized
    internal fun drainAdmittedBOnlyRealOperation(
        handle: BOnlyRealOperationHandle, handoff: BOnlyScheduledCallbackHandoff,
    ): BOnlyRealOperationResult {
        val operation = currentBRealOperation ?: return realRejected("STALE_OPERATION")
        if (handle !== operation.handle || !handle.matches(operation.token) ||
            handoff !== operation.handoff || !ownsRealOperation(operation)
        ) return realRejected("STALE_OPERATION")
        if ((operation.phase.state == "AWAITING_CALLBACK" ||
                operation.phase.state == "ISSUING") && realOperationTurn === operation
        ) {
            operation.callbackDrainDeferred = true
            return realRejected("OPERATION_IN_FLIGHT")
        }
        return drainBOnlyRealOperation(handle)
    }

    /** Only an opaque token is ever posted; callback ingress never waits for this monitor. */
    @Synchronized
    internal fun drainBOnlyRealOperation(handle: BOnlyRealOperationHandle): BOnlyRealOperationResult {
        val operation = currentBRealOperation ?: return realRejected("STALE_OPERATION")
        if (handle !== operation.handle || !handle.matches(operation.token) ||
            !ownsRealOperation(operation)
        ) return realRejected("STALE_OPERATION")
        if (realOperationTurn != null || operation.phase.state == "ISSUING")
            return realRejected("OPERATION_IN_FLIGHT")
        if (operation.phase.state != "AWAITING_CALLBACK" &&
            operation.phase.state != "INSTALLED") return realResult(operation)
        realOperationTurn = operation
        try {
            if (operation.phase.state == "INSTALLED")
                terminalizeAbandonedRealOperation(operation)
            else reconcileRealOperation(operation)
        } finally {
            finishDeferredRealCallback(operation)
            if (realOperationTurn === operation) realOperationTurn = null
        }
        // A timeout serviced inside this callback owner turn consumed its ticket.
        if (ownsRealOperation(operation) && operation.timeoutDeferred) {
            realOperationTurn = operation
            try {
                finishDeferredRealTimeout(operation)
            } finally {
                finishDeferredRealCallback(operation)
                if (realOperationTurn === operation) realOperationTurn = null
            }
        }
        return realResult(operation)
    }

    /** An INSTALLED turn with no active start owner turn cannot resume invocation. */
    private fun terminalizeAbandonedRealOperation(operation: BRealOperation) {
        if (!ownsRealOperation(operation) || operation.phase.state != "INSTALLED") return
        try {
            val now = sampleLiveClock()
            if (!ownsRealOperation(operation)) return
            if (!liveClockValid(now, operation.parent.record) ||
                now.monotonicNanos < (lastLiveClockNanos ?:
                    operation.profile.record.createdMonotonicNanos)
            ) {
                failRealOperation(operation, "DEADLINE_OR_CLOCK_INVALID", retireParent = true)
                return
            }
            lastLiveClockNanos = now.monotonicNanos
            // Even if readiness has since recovered, the old start turn is gone.
            failRealOperation(operation, "PRE_CONSUME_READINESS_OR_CONTEXT_INVALID")
        } catch (_: Exception) {
            if (ownsRealOperation(operation))
                failRealOperation(operation, "CLOCK_OR_OPERATION_EXCEPTION", retireParent = true)
        }
    }

    private fun reconcileRealOperation(operation: BRealOperation) {
        if (!ownsRealOperation(operation) || operation.phase.state != "AWAITING_CALLBACK") return
        try {
            if (operation.handoff.isSchedulingFailure()) {
                failRealOperation(operation, "CALLBACK_DRAIN_SCHEDULING_FAILED")
                return
            }
            val now = sampleLiveClock()
            if (!ownsRealOperation(operation)) return
            if (!liveClockValid(now, operation.parent.record)) {
                failRealOperation(operation, "DEADLINE_OR_CLOCK_INVALID", retireParent = true)
                return
            }
            lastLiveClockNanos = now.monotonicNanos
            if (!operation.readiness.isCurrent(this)) {
                failRealOperation(operation, "READINESS_INVALID")
                return
            }
            if (operation.handoff.isSchedulingFailure()) {
                failRealOperation(operation, "CALLBACK_DRAIN_SCHEDULING_FAILED")
                return
            }
            val facts = operation.handoff.candidateFacts() ?: return
            val finalClock = sampleLiveClock()
            if (!ownsRealOperation(operation)) return
            if (finalClock.monotonicNanos < now.monotonicNanos ||
                !liveClockValid(finalClock, operation.parent.record) ||
                !operation.readiness.isCurrent(this)
            ) {
                failRealOperation(operation, "DEADLINE_OR_CLOCK_INVALID", retireParent = true)
                return
            }
            lastLiveClockNanos = finalClock.monotonicNanos
            val failure = bOnlyCallbackFailure(facts)
            if (failure != null) {
                if (operation.handoff.isSchedulingFailure())
                    failRealOperation(operation, "CALLBACK_DRAIN_SCHEDULING_FAILED")
                else failRealOperation(operation, failure)
                return
            }
            when (operation.handoff.complete(facts)) {
                BOnlyScheduledCallbackHandoff.Completion.COMPLETED -> {
                    operation.phase.complete()
                    operation.callbackDrainDeferred = false
                    operation.handoff.retire()
                    operation.comparator.set(null)
                }
                BOnlyScheduledCallbackHandoff.Completion.SCHEDULING_FAILED ->
                    failRealOperation(operation, "CALLBACK_DRAIN_SCHEDULING_FAILED")
                BOnlyScheduledCallbackHandoff.Completion.UNRESOLVED -> Unit
                BOnlyScheduledCallbackHandoff.Completion.STALE -> Unit
            }
        } catch (_: Exception) {
            if (ownsRealOperation(operation))
                failRealOperation(operation, "CALLBACK_OR_CLOCK_EXCEPTION", retireParent = true)
        }
    }

    private fun ownsUnconsumedRealProfile(
        profile: BProfile,
        parent: LiveLease,
        eventSequence: Long,
        profileHandle: BFactoryMechanicsInputHandle,
        presentedProfile: BFactoryMechanicsInput,
        parentHandle: LivePlanningInputHandle,
        presentedParent: LivePlanningInputRecord,
        readiness: BOnlySdkReadiness,
        binding: BOnlyExperimentBinding,
    ): Boolean =
        currentBProfile === profile && profile.parent === parent &&
            currentLiveLease === parent &&
            profile.record.deadlineMonotonicNanos == parent.record.deadlineMonotonicNanos &&
            presentedProfile === profile.record && presentedParent === parent.record &&
            profileHandle.matches(liveOwnerToken, parent.token, profile.token) &&
            parentHandle.matches(liveOwnerToken, parent.token, parent.generation) &&
            binding.owner === this && binding.profile === profile.record &&
            binding.readiness === readiness && consumedBProfile !== profile &&
            currentBOperation == null && currentBRealOperation == null &&
            realOperationTurn == null && bOperationTurn == null &&
            liveAttempt == null && bProfileAttempt == null &&
            liveEventSequence == eventSequence && liveEventProcessingDepth == 0 &&
            !liveCounterExhausted

    private fun ownsRealOperation(operation: BRealOperation): Boolean =
        currentBRealOperation === operation && consumedBProfile === operation.profile &&
            currentBProfile === operation.profile && currentLiveLease === operation.parent &&
            operation.profile.parent === operation.parent &&
            operation.profile.record.deadlineMonotonicNanos ==
                operation.parent.record.deadlineMonotonicNanos &&
            liveEventSequence == operation.eventSequence && liveEventProcessingDepth == 0 &&
            !liveCounterExhausted

    private fun failRealOperation(
        operation: BRealOperation, reason: String, retireParent: Boolean = false,
    ) {
        if (!ownsRealOperation(operation) ||
            operation.phase.state == "COMPLETE" || operation.phase.state == "FAILED"
        ) return
        operation.phase.fail()
        operation.callbackDrainDeferred = false
        operation.reason = reason
        operation.handoff.retire()
        operation.comparator.set(null)
        if (retireParent) retireExactLiveLease(operation.parent)
    }

    private fun realResult(operation: BRealOperation) = when (operation.phase.state) {
        "COMPLETE" -> BOnlyRealOperationResult(
            "B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", handle = operation.handle,
        )
        "FAILED" -> BOnlyRealOperationResult(
            "B_FACTORY_REAL_FAILED", operation.reason, operation.handle,
        )
        "INVALIDATED" -> realRejected("OPERATION_INVALIDATED")
        else -> BOnlyRealOperationResult("B_FACTORY_REAL_PENDING", handle = operation.handle)
    }
    private fun realRejected(reason: String) =
        BOnlyRealOperationResult("B_FACTORY_REAL_REJECTED", reason)

    @Synchronized
    internal fun beginLiveEvent(reason: String) {
        // Balance every entry in finally, including terminal counter exhaustion.
        liveEventProcessingDepth += 1
        currentLocationCopyTicket = null
        if (liveCounterExhausted) return
        if (!advanceLiveEventSequence()) return
        retireCurrentLiveLease()
        liveAttempt = null
        invalidate(reason)
    }

    @Synchronized
    internal fun beginLocationCopyEvent(): Any? {
        beginLiveEvent("LOCATION_UPDATE")
        // A failed or interrupted copy must not leave pre-event O eligible for a NEW lease.
        latestLocation = null
        lastEnvelope = null
        if (liveCounterExhausted) return null
        return LocationCopyTicket(liveOwnerToken, liveEventSequence, header()).also {
            currentLocationCopyTicket = it
        }
    }

    @Synchronized
    internal fun completeLocationCopyEvent(
        ticket: Any?,
        observation: ActiveGuidanceLocationObservation,
    ): Boolean {
        val owned = ticket as? LocationCopyTicket ?: return false
        if (currentLocationCopyTicket !== owned || liveCounterExhausted ||
            liveEventProcessingDepth == 0 ||
            !owned.matches(liveOwnerToken, liveEventSequence, header()) ||
            continuity != Continuity.BOUND || boundGuidance == null
        ) return false
        // Consume the exact ticket before updating the observer. Direct onLocation remains
        // a completed-observation seam; it cannot be called with a stale bridge ticket.
        currentLocationCopyTicket = null
        if (!observation.primaryRoutePresent ||
            PrimaryRouteOriginConverter.convert(
                observation.primaryKatecX, observation.primaryKatecY,
            ).admission == null
        ) {
            locationSequence = advanceCounter(locationSequence) ?: return false
            invalidate("LOCATION_ORIGIN_UNAVAILABLE")
            return false
        }
        onLocation(observation)
        return !liveCounterExhausted
    }

    @Synchronized
    internal fun endLocationCopyEvent(ticket: Any?) {
        if (currentLocationCopyTicket === ticket) currentLocationCopyTicket = null
        endLiveEvent()
    }

    @Synchronized
    internal fun endLiveEvent() {
        if (liveEventProcessingDepth > 0) liveEventProcessingDepth -= 1
    }

    @Synchronized
    internal fun seedLiveCountersForTest(
        leaseGeneration: Long = liveLeaseGeneration,
        eventGeneration: Long = liveEventSequence,
        launch: Long = launchGeneration,
        guidance: Long = guidanceEpoch,
        observation: Long = observationGeneration,
        route: Long = routeEpoch,
        location: Long = locationSequence,
        progress: Long = progressSequence,
        lifecycle: Long = lifecycleEpoch,
    ) {
        check(currentLiveLease == null && liveAttempt == null && liveEventProcessingDepth == 0)
        require(
            listOf(
                leaseGeneration,
                eventGeneration,
                launch,
                guidance,
                observation,
                route,
                location,
                progress,
                lifecycle,
            ).all { it >= 0L },
        )
        liveLeaseGeneration = leaseGeneration
        liveEventSequence = eventGeneration
        launchGeneration = launch
        guidanceEpoch = guidance
        observationGeneration = observation
        routeEpoch = route
        locationSequence = location
        progressSequence = progress
        lifecycleEpoch = lifecycle
    }

    @Synchronized
    internal fun liveEventProcessingForTest(): Boolean = liveEventProcessingDepth > 0

    @Synchronized
    fun beginLaunch(
        goal: ActiveGuidancePoiObservation,
        orderedStops: List<ActiveGuidancePoiObservation>,
        requestedRouteOptions: ActiveGuidanceRequestedRouteOptions,
    ): Long {
        invalidateLiveAuthority()
        pendingLaunch?.tripReference?.let(::retireTripReference)
        boundGuidance?.tripReference?.let(::retireTripReference)
        launchGeneration = advanceCounter(launchGeneration) ?: return -1L
        pendingLaunch = LaunchBinding(
            launchGeneration,
            ActiveGuidanceLaunchManifest(
                goal.copy(),
                orderedStops.map { it.copy() },
                orderedStops.isEmpty(),
                requestedRouteOptions.copy(),
            ),
            null,
            null,
        )
        boundGuidance = null
        continuity = Continuity.PENDING
        continuityReason = null
        guidanceStartObserved = false
        latestLocation = null
        boundRouteReference = null
        routeBindingOpen = false
        lastEnvelope = null
        invalidate("NEW_LAUNCH_ATTEMPT")
        return launchGeneration
    }

    @Synchronized
    fun bindPendingTrip(generation: Long, tripReference: Any): Boolean {
        invalidateLiveAuthority()
        val pending = pendingLaunch
        if (continuity != Continuity.PENDING || pending?.generation != generation) return false
        pendingLaunch = pending.copy(tripReference = tripReference)
        invalidate("TRIP_COMPLETION_BOUND")
        return true
    }

    @Synchronized
    fun isCurrentPendingLaunch(generation: Long, tripReference: Any): Boolean {
        val pending = pendingLaunch
        return continuity == Continuity.PENDING &&
            pending?.generation == generation &&
            pending.tripReference === tripReference
    }

    /**
     * Snapshot of this observer's exact current start binding, not host/effect authority.
     * Compose under the original H.checkBoundTrip; never use the scalar generation alone.
     * Legitimate live scopes and route/location invalidation do not require planning readiness.
     */
    @Synchronized
    internal fun matchesCurrentBoundLaunch(generation: Long, tripReference: Any): Boolean {
        val binding = boundGuidance ?: return false
        return !liveCounterExhausted &&
            continuity == Continuity.BOUND &&
            guidanceStartObserved &&
            pendingLaunch == null &&
            binding.generation == generation &&
            binding.tripReference === tripReference
    }

    /**
     * Copies metadata only for this O's exact PENDING generation and trip identity.
     * This synchronized read mutates nothing and grants no H or entry authority.
     */
    @Synchronized
    internal fun exactPendingRequestedRouteOptions(
        generation: Long,
        tripReference: Any,
    ): ActiveGuidanceRequestedRouteOptions? {
        val pending = pendingLaunch ?: return null
        if (continuity != Continuity.PENDING ||
            pending.generation != generation ||
            pending.tripReference !== tripReference
        ) return null
        return pending.manifest.requestedRouteOptions.copy()
    }

    @Synchronized
    fun failPendingLaunch(generation: Long, reason: String = "LAUNCH_FAILED"): Boolean {
        invalidateLiveAuthority()
        if (continuity != Continuity.PENDING || pendingLaunch?.generation != generation) return false
        pendingLaunch = null
        continuity = Continuity.UNBOUND
        continuityReason = reason
        lastEnvelope = null
        invalidate(reason)
        return true
    }

    @Synchronized
    fun onGuidanceStarted(
        tripReference: Any?,
        goal: ActiveGuidanceRead<ActiveGuidancePoiObservation>,
        vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
        configuration: ActiveGuidanceConfigurationObservation,
    ): Boolean {
        invalidateLiveAuthority()
        if (tripReference != null && retiredTripReferences.any { it === tripReference }) return false
        val pending = pendingLaunch
        val observedGoal = goal.value
        val observedVias = vias.value
        val stopMatch = when (vias.state) {
            ActiveGuidanceReadState.VALUE -> observedVias == pending?.manifest?.orderedStops
            ActiveGuidanceReadState.SDK_NULL -> pending?.manifest?.stopsExplicitlyEmpty == true
            else -> true
        }
        val optionsMatch = pending != null &&
            configuration.routePriority.value?.let { it == pending.manifest.requestedRouteOptions.routePriority } != false &&
            configuration.routeAvoidOptions.value?.let { it == pending.manifest.requestedRouteOptions.routeAvoidOptions } != false
        val matches = continuity == Continuity.PENDING &&
            pending != null &&
            tripReference != null &&
            pending.tripReference === tripReference &&
            goal.state == ActiveGuidanceReadState.VALUE &&
            observedGoal == pending.manifest.goal &&
            stopMatch &&
            optionsMatch
        if (!matches) {
            loseContinuity("GUIDANCE_START_ASSOCIATION_CONTRADICTION")
            return false
        }

        guidanceEpoch = advanceCounter(guidanceEpoch) ?: return false
        guidanceStartObserved = true
        continuity = Continuity.BOUND
        continuityReason = null
        boundGuidance = pending.copy(startConfiguration = configuration.copy())
        pendingLaunch = null
        latestLocation = null
        boundRouteReference = null
        routeBindingOpen = true
        lastEnvelope = null
        invalidate("MATCHING_GUIDANCE_START")
        // A terminal observer counter can clear the association inside invalidate().
        // Report success only when that final state survived until this return.
        return !liveCounterExhausted && continuity == Continuity.BOUND &&
            guidanceStartObserved && boundGuidance != null && pendingLaunch == null
    }

    @Synchronized
    fun onGuidanceEnded(reason: String = "GUIDANCE_STOP") {
        invalidateLiveAuthority()
        guidanceEpoch = advanceCounter(guidanceEpoch) ?: return
        loseContinuity(reason)
    }

    @Synchronized
    fun onRouteEvent(reason: String) {
        invalidateLiveAuthority()
        routeEpoch = advanceCounter(routeEpoch) ?: return
        if (continuity == Continuity.BOUND) {
            boundRouteReference = null
            routeBindingOpen = true
        }
        latestLocation = null
        lastEnvelope = null
        invalidate(reason)
    }

    @Synchronized
    fun onLocation(observation: ActiveGuidanceLocationObservation) {
        invalidateLiveAuthority()
        locationSequence = advanceCounter(locationSequence) ?: return
        latestLocation = observation.copy()
        lastEnvelope = null
        invalidate("LOCATION_UPDATE")
    }

    @Synchronized
    fun onProgress(reason: String = "ROUTE_PROGRESS_UPDATE") {
        invalidateLiveAuthority()
        progressSequence = advanceCounter(progressSequence) ?: return
        latestLocation = null
        lastEnvelope = null
        invalidate(reason)
    }

    @Synchronized
    fun onLifecycleDiscontinuity(reason: String) {
        invalidateLiveAuthority()
        lifecycleEpoch = advanceCounter(lifecycleEpoch) ?: return
        if (continuity == Continuity.PENDING || continuity == Continuity.BOUND) {
            loseContinuity(reason)
        } else {
            lastEnvelope = null
            invalidate(reason)
        }
    }

    @Synchronized
    fun onSdkReinitialized() {
        invalidateLiveAuthority()
        lifecycleEpoch = advanceCounter(lifecycleEpoch) ?: return
        if (continuity == Continuity.PENDING || continuity == Continuity.BOUND) {
            loseContinuity("SDK_REINITIALIZED")
        } else {
            lastEnvelope = null
            invalidate("SDK_REINITIALIZED")
        }
    }

    @Synchronized
    fun capture(readSdk: () -> ActiveGuidanceSdkObservation): ActiveGuidanceSnapshotResult {
        val captureStarted = monotonicNanos()
        val before = header()
        val first = readSdk()
        val middle = header()
        val sdk = readSdk()
        val after = header()
        val captureFinished = monotonicNanos()
        val stable = before == middle && middle == after
        val projectionStable = first.valueProjection() == sdk.valueProjection()
        val binding = boundGuidance
        val location = latestLocation
        val oldGenerationWasInvalidated = priorCaptureInvalidated
        val goalMatches = binding != null &&
            sdk.goal.state == ActiveGuidanceReadState.VALUE &&
            sdk.goal.value == binding.manifest.goal
        val noWaypointAdmitted = binding?.manifest?.stopsExplicitlyEmpty == true &&
            sdk.vias.isNoStopsReadable() &&
            sdk.passedVias.isNoStopsReadable()
        val originX = location?.primaryKatecX?.value
        val originY = location?.primaryKatecY?.value
        val originState = when {
            location == null -> ActiveGuidanceReadState.SDK_NULL
            location.primaryKatecX.state == ActiveGuidanceReadState.READ_ERROR ||
                location.primaryKatecY.state == ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceReadState.READ_ERROR
            location.primaryKatecX.state == ActiveGuidanceReadState.UNSUPPORTED ||
                location.primaryKatecY.state == ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceReadState.UNSUPPORTED
            location.primaryKatecX.state == ActiveGuidanceReadState.VALUE &&
                location.primaryKatecY.state == ActiveGuidanceReadState.VALUE -> ActiveGuidanceReadState.VALUE
            else -> ActiveGuidanceReadState.SDK_NULL
        }
        val originFinite = originX?.isFinite() == true && originY?.isFinite() == true
        val configurationMatchesStart = binding?.startConfiguration?.let { it == sdk.configuration }

        var status = when {
            !guidanceStartObserved -> "BLOCKED_NO_ACTIVE_GUIDANCE"
            continuity != Continuity.BOUND || binding == null -> "BLOCKED_CONTINUITY_LOST"
            !stable || !projectionStable -> "INVALIDATED_DURING_CAPTURE"
            !sdk.guidanceStateAvailable -> "PARTIAL_GUIDANCE_STATE_UNAVAILABLE"
            !sdk.tripPresent || sdk.tripLocalReference == null ||
                sdk.tripReadState != ActiveGuidanceReadState.VALUE -> "BLOCKED_TRIP_MISSING"
            sdk.tripLocalReference !== binding.tripReference -> "INVALIDATED_TRIP_REPLACED"
            sdk.goal.state != ActiveGuidanceReadState.VALUE || sdk.goal.value == null ->
                "PARTIAL_TARGET_READ_FAILED"
            !goalMatches -> "INVALIDATED_DESTINATION_CHANGED"
            sdk.vias.state == ActiveGuidanceReadState.VALUE &&
                sdk.vias.value != binding.manifest.orderedStops -> "INVALIDATED_WAYPOINT_CHANGED"
            sdk.passedVias.state == ActiveGuidanceReadState.VALUE &&
                !sdk.passedVias.value.isNullOrEmpty() -> "INVALIDATED_WAYPOINT_CHANGED"
            !noWaypointAdmitted -> "PARTIAL_STOP_READ_FAILED"
            !sdk.goal.value.supportedProjectionComplete -> "PARTIAL_TARGET_ENVELOPE"
            !sdk.routePresent || sdk.routeLocalReference == null -> "PARTIAL_ROUTE_MISSING"
            configurationMatchesStart == false -> "INVALIDATED_ROUTE_CONTEXT_CHANGED"
            !sdk.configuration.complete -> "PARTIAL_CONFIGURATION_ENVELOPE"
            location?.primaryRoutePresent != true -> "PARTIAL_PRIMARY_ROUTE_LOCATION_MISSING"
            originState != ActiveGuidanceReadState.VALUE || !originFinite ->
                "PARTIAL_PRIMARY_ROUTE_ORIGIN_INVALID"
            else -> "OBSERVATION_CAPTURED"
        }

        if (status == "OBSERVATION_CAPTURED") {
            when {
                boundRouteReference == null && routeBindingOpen -> {
                    boundRouteReference = sdk.routeLocalReference
                    routeBindingOpen = false
                }
                boundRouteReference !== sdk.routeLocalReference -> status = "INVALIDATED_ROUTE_REPLACED"
            }
        }

        val contradictionReason = when (status) {
            "INVALIDATED_TRIP_REPLACED" -> "TRIP_REPLACED"
            "INVALIDATED_DESTINATION_CHANGED" -> "DESTINATION_CHANGED"
            "INVALIDATED_WAYPOINT_CHANGED" -> "WAYPOINT_CHANGED"
            "INVALIDATED_ROUTE_REPLACED" -> "ROUTE_REPLACED"
            "INVALIDATED_ROUTE_CONTEXT_CHANGED" -> "ROUTE_CONTEXT_CHANGED"
            else -> null
        }
        if (contradictionReason != null) loseContinuity(contradictionReason)

        val invalidationReason = when {
            !stable -> lastInvalidationReason ?: "COUNTER_CHANGED"
            !projectionStable -> "VALUE_PROJECTION_CHANGED"
            contradictionReason != null -> contradictionReason
            else -> null
        }
        val snapshotInvalidated = !stable || !projectionStable || status.startsWith("INVALIDATED_")
        val envelope = if (status == "OBSERVATION_CAPTURED" &&
            sdk.goal.value != null &&
            originX != null &&
            originY != null
        ) {
            ActiveGuidanceObservationEnvelope(
                after,
                sdk.goal.value.copy(),
                sdk.vias.copyList(),
                sdk.passedVias.copyList(),
                binding!!.manifest.requestedRouteOptions.copy(),
                sdk.configuration.copy(),
                originX,
                originY,
                sdk.remainDist.copy(),
                sdk.remainTime.copy(),
                captureStarted,
                captureFinished,
            )
        } else {
            null
        }
        lastEnvelope = envelope
        val result = ActiveGuidanceSnapshotResult(
            status,
            header(),
            continuity.name,
            continuityReason,
            when {
                continuity == Continuity.BOUND -> "START_BOUND"
                pendingLaunch?.tripReference != null -> "TRIP_BOUND"
                continuity == Continuity.PENDING -> "MANIFEST_ONLY"
                else -> "NONE"
            },
            pendingLaunch?.generation,
            boundGuidance?.generation,
            oldGenerationWasInvalidated,
            guidanceStartObserved,
            sdk.guidanceStateAvailable,
            sdk.tripPresent,
            sdk.tripReadState,
            sdk.goal.state,
            if (binding != null && sdk.goal.state == ActiveGuidanceReadState.VALUE) goalMatches else null,
            sdk.goal.value?.supportedProjectionComplete == true,
            sdk.goal.value?.indoorInfoState,
            binding?.manifest?.stopsExplicitlyEmpty ?: pendingLaunch?.manifest?.stopsExplicitlyEmpty,
            sdk.vias.state,
            sdk.vias.value?.size,
            sdk.passedVias.state,
            sdk.passedVias.value?.size,
            noWaypointAdmitted,
            sdk.routePresent,
            sdk.routeKeyPresent,
            sdk.configuration.routeConfiguration.state,
            sdk.configuration.complete,
            configurationMatchesStart,
            sdk.configuration.routePriority.state,
            sdk.configuration.routeAvoidOptions.state,
            sdk.configuration.useMultiRoute.state,
            locationSequence > 0,
            location?.rawPresent == true,
            location?.matchedPresent == true,
            location?.primaryRoutePresent == true,
            originState,
            originFinite,
            location?.roadContextPresent == true,
            projectionStable,
            stable,
            snapshotInvalidated,
            invalidationReason,
            sdk.remainDist.copy(),
            sdk.remainTime.copy(),
            envelope,
            observerMutationCalls,
        )
        lastSnapshotExists = true
        if (status == "OBSERVATION_CAPTURED") {
            priorCaptureInvalidated = false
            lastInvalidationReason = null
        } else if (snapshotInvalidated) {
            priorCaptureInvalidated = true
            lastInvalidationReason = invalidationReason
        }
        return result
    }

    @Synchronized
    fun hasInvalidatedSnapshot(): Boolean = lastSnapshotExists && priorCaptureInvalidated

    @Synchronized
    fun currentInvalidationReason(): String? = lastInvalidationReason

    private fun sampleLiveClock(): PlanningBoundaryClockSample =
        liveClock?.invoke() ?: PlanningBoundaryClockSample(processEpoch, monotonicNanos())

    private fun freezeLive(sdk: ActiveGuidanceSdkObservation): FrozenLiveObservation {
        val binding = boundGuidance
        val location = latestLocation
        return FrozenLiveObservation(
            header = header(),
            continuityState = continuity.name,
            launchBinding = if (continuity == Continuity.BOUND) "START_BOUND" else "NONE",
            pendingLaunchGeneration = pendingLaunch?.generation,
            boundGuidanceGeneration = binding?.generation,
            guidanceStartObserved = guidanceStartObserved,
            launchTarget = binding?.manifest?.goal?.copyDeepLive(),
            launchStopsExplicitlyEmpty = binding?.manifest?.stopsExplicitlyEmpty,
            requestedRouteOptions = binding?.manifest?.requestedRouteOptions?.copy(),
            startConfiguration = binding?.startConfiguration?.copyDeepLive(),
            tripReference = sdk.tripLocalReference,
            routeReadState = sdk.rawRouteReferences.state,
            routeReferences = sdk.rawRouteReferences.value?.toList(),
            currentTarget = sdk.goal.copyPoiLive(),
            vias = sdk.vias.copyPoiListLive(),
            passedVias = sdk.passedVias.copyPoiListLive(),
            currentConfiguration = sdk.configuration.copyDeepLive(),
            originX = location?.primaryKatecX?.copy() ?: ActiveGuidanceRead.sdkNull(),
            originY = location?.primaryKatecY?.copy() ?: ActiveGuidanceRead.sdkNull(),
            remainDist = sdk.remainDist.copy(),
            remainTime = sdk.remainTime.copy(),
        )
    }

    private fun validateLive(o: FrozenLiveObservation): LiveAdmissions? {
        val binding = boundGuidance ?: return null
        if (liveCounterExhausted || liveEventProcessingDepth != 0) return null
        if (o.continuityState != "BOUND" || o.launchBinding != "START_BOUND" ||
            o.pendingLaunchGeneration != null || o.boundGuidanceGeneration == null ||
            o.boundGuidanceGeneration != o.header.launchGeneration || !o.guidanceStartObserved
        ) return null
        if (o.tripReference == null || o.tripReference !== binding.tripReference) return null
        if (o.routeReadState != ActiveGuidanceReadState.VALUE || o.routeReferences?.size != 1 ||
            o.routeReferences.singleOrNull() == null
        ) return null
        val target = o.currentTarget.value ?: return null
        if (o.currentTarget.state != ActiveGuidanceReadState.VALUE || o.launchTarget != target) return null
        if (o.launchStopsExplicitlyEmpty != true || !o.vias.isNoStopsReadable() ||
            !o.passedVias.isNoStopsReadable()
        ) return null
        val start = o.startConfiguration ?: return null
        if (start != o.currentConfiguration || !o.currentConfiguration.complete) return null
        val requested = o.requestedRouteOptions ?: return null
        if (o.currentConfiguration.routePriority.value != requested.routePriority ||
            o.currentConfiguration.routeAvoidOptions.value != requested.routeAvoidOptions
        ) return null
        if (!validateLiveOptions(o.currentConfiguration)) return null
        if (!SupportedDestinationReconstructor.reconstruct(target).matched) return null
        val origin = PrimaryRouteOriginConverter.convert(o.originX, o.originY).admission ?: return null
        if (!RouteConfigurationReconstructor.reconstruct(o.currentConfiguration).matched) return null
        return LiveAdmissions(origin)
    }

    private fun validateLiveOptions(configuration: ActiveGuidanceConfigurationObservation): Boolean {
        val priority = configuration.routePriority.value ?: return false
        if (com.kakaomobility.knsdk.KNRoutePriority.values().count { it.toString() == priority } != 1) {
            return false
        }
        val avoid = configuration.routeAvoidOptions.value ?: return false
        val mask = com.kakaomobility.knsdk.KNRouteAvoidOption.values()
            .fold(0) { acc, option -> acc or option.value }
        return avoid >= 0 && avoid and mask.inv() == 0
    }

    private fun stableLivePair(a: FrozenLiveObservation, b: FrozenLiveObservation): Boolean {
        if (a.tripReference !== b.tripReference || a.routeReadState != b.routeReadState) return false
        val ar = a.routeReferences
        val br = b.routeReferences
        if (ar == null || br == null || ar.size != br.size || ar.indices.any { ar[it] !== br[it] }) {
            return false
        }
        return a.copy(tripReference = b.tripReference, routeReferences = br) == b
    }

    private fun buildLiveRecord(
        generation: Long,
        budget: Long,
        created: PlanningBoundaryClockSample,
        deadline: Long,
        o: FrozenLiveObservation,
        admissions: LiveAdmissions,
    ): LivePlanningInputRecord {
        val target = o.currentTarget.value!!
        val projection = o.currentConfiguration.routeConfiguration.value!!
        return LivePlanningInputRecord(
            generation = generation,
            clockEpoch = created.epoch,
            createdMonotonicNanos = created.monotonicNanos,
            deadlineMonotonicNanos = deadline,
            engineeringBudgetNanos = budget,
            lineage = PlanningLineageRecord(
                o.header.processEpoch,
                o.header.launchGeneration,
                o.boundGuidanceGeneration!!,
                o.header.observationGeneration,
                o.header.guidanceEpoch,
                o.header.routeEpoch,
                o.header.locationSequence,
                o.header.progressSequence,
                o.header.lifecycleEpoch,
            ),
            noWaypoint = PlanningNoWaypointRecord(
                o.continuityState,
                o.launchBinding,
                true,
                o.vias.state,
                o.vias.value?.size,
                o.passedVias.state,
                o.passedVias.value?.size,
                true,
            ),
            destination = PlanningDestinationRecord(
                target.copyDeepLive(),
                SupportedDestinationReconstructor.MATCHED_STATUS,
                PlanningRequestCoordinator.DESTINATION_POLICY_VERSION,
            ),
            origin = PlanningOriginRecord(
                admissions.origin.sourceX,
                admissions.origin.sourceY,
                admissions.origin.convertedX,
                admissions.origin.convertedY,
                admissions.origin.errorX,
                admissions.origin.errorY,
                admissions.origin.policyVersion,
            ),
            configuration = PlanningConfigurationRecord(
                projection.copyDeepLive(),
                RouteConfigurationReconstructor.MATCHED_STATUS,
                o.currentConfiguration.routePriority.value!!,
                o.currentConfiguration.routeAvoidOptions.value!!,
                o.currentConfiguration.useMultiRoute.value!!,
                PlanningRequestCoordinator.CONFIGURATION_POLICY_VERSION,
            ),
            activeRemaining = PlanningActiveRemainingRecord(
                o.remainDist.state,
                o.remainDist.value,
                o.remainTime.state,
                o.remainTime.value,
            ),
        )
    }

    private fun matchesLiveRecordAndLease(
        o: FrozenLiveObservation,
        admissions: LiveAdmissions,
        lease: LiveLease,
    ): Boolean {
        val r = lease.record
        if (o.tripReference !== lease.tripReference ||
            o.routeReferences?.singleOrNull() !== lease.routeReference
        ) return false
        if (o.header != ActiveGuidanceObservationHeader(
                r.lineage.processEpoch,
                r.lineage.launchGeneration,
                r.lineage.observationGeneration,
                r.lineage.guidanceEpoch,
                r.lineage.routeEpoch,
                r.lineage.locationSequence,
                r.lineage.progressSequence,
                r.lineage.lifecycleEpoch,
            )
        ) return false
        if (o.boundGuidanceGeneration != r.lineage.boundGuidanceGeneration) return false
        if (o.currentTarget.value != r.destination.projection) return false
        if (o.vias.state != r.noWaypoint.viasState || o.vias.value?.size != r.noWaypoint.viasCount ||
            o.passedVias.state != r.noWaypoint.passedViasState ||
            o.passedVias.value?.size != r.noWaypoint.passedViasCount
        ) return false
        if (admissions.origin.sourceX != r.origin.sourceX ||
            admissions.origin.sourceY != r.origin.sourceY ||
            admissions.origin.convertedX != r.origin.convertedX ||
            admissions.origin.convertedY != r.origin.convertedY
        ) return false
        val projection = o.currentConfiguration.routeConfiguration.value ?: return false
        return projection == r.configuration.projection &&
            o.currentConfiguration.routePriority.value == r.configuration.routePriority &&
            o.currentConfiguration.routeAvoidOptions.value == r.configuration.avoidOptions &&
            o.currentConfiguration.useMultiRoute.value == r.configuration.useMultiRoute
    }

    private fun liveClockValid(sample: PlanningBoundaryClockSample, record: LivePlanningInputRecord): Boolean {
        val last = lastLiveClockNanos ?: record.createdMonotonicNanos
        return sample.epoch == record.clockEpoch && sample.monotonicNanos >= last &&
            sample.monotonicNanos < record.deadlineMonotonicNanos
    }

    private fun ownsLiveAttempt(attempt: LiveAttempt): Boolean =
        !liveCounterExhausted && liveAttempt === attempt &&
            liveEventProcessingDepth == 0 && liveEventSequence == attempt.eventSequence

    private fun allocateLiveLeaseGeneration(): Long? {
        val next = advanceCounter(liveLeaseGeneration) ?: return null
        liveLeaseGeneration = next
        return next
    }

    private fun advanceLiveEventSequence(): Boolean {
        val next = advanceCounter(liveEventSequence) ?: return false
        liveEventSequence = next
        return true
    }

    private fun advanceCounter(value: Long): Long? {
        if (value >= Long.MAX_VALUE - 1L) {
            failLiveCounters("OBSERVER_COUNTER_EXHAUSTED")
            return null
        }
        return value + 1L
    }

    private fun failLiveCounters(reason: String): LivePlanningInputResult {
        liveCounterExhausted = true
        currentLocationCopyTicket = null
        currentLiveLease = null
        retireBOperation()
        currentBProfile = null
        consumedBProfile = null
        bProfileAttempt = null
        liveAttempt = null
        lastLiveClockNanos = null
        continuity = Continuity.LOST
        continuityReason = reason
        guidanceStartObserved = false
        pendingLaunch = null
        boundGuidance = null
        latestLocation = null
        boundRouteReference = null
        routeBindingOpen = false
        lastEnvelope = null
        return liveRejected(reason)
    }

    private fun invalidateLiveAuthority() {
        currentLocationCopyTicket = null
        if (!advanceLiveEventSequence()) return
        retireCurrentLiveLease()
        liveAttempt = null
    }

    private fun retireCurrentLiveLease() {
        retireBOperation()
        currentLiveLease = null
        currentBProfile = null
        consumedBProfile = null
        bProfileAttempt = null
        lastLiveClockNanos = null
    }

    private fun retireBOperation() {
        val operation = currentBOperation
        if (operation != null) {
            operation.phase.invalidate()
            operation.state = operation.phase.state
            operation.mailbox.retire()
            currentBOperation = null
        }
        currentBRealOperation?.retire()
        currentBRealOperation = null
    }

    private fun retireExactLiveLease(lease: LiveLease) {
        if (currentLiveLease === lease) retireCurrentLiveLease()
    }

    private fun liveRejected(reason: String) = LivePlanningInputResult(
        status = "LIVE_INPUT_LEASE_REJECTED",
        reason = reason,
    )

    private fun header() = ActiveGuidanceObservationHeader(
        processEpoch,
        launchGeneration,
        observationGeneration,
        guidanceEpoch,
        routeEpoch,
        locationSequence,
        progressSequence,
        lifecycleEpoch,
    )

    private fun invalidate(reason: String) {
        observationGeneration = advanceCounter(observationGeneration) ?: return
        if (lastSnapshotExists) priorCaptureInvalidated = true
        lastInvalidationReason = reason
    }

    private fun loseContinuity(reason: String) {
        invalidateLiveAuthority()
        if (continuity != Continuity.LOST) continuityReason = reason
        continuity = Continuity.LOST
        guidanceStartObserved = false
        pendingLaunch = null
        boundGuidance = null
        latestLocation = null
        boundRouteReference = null
        routeBindingOpen = false
        lastEnvelope = null
        invalidate(continuityReason ?: reason)
    }

    private fun retireTripReference(reference: Any) {
        if (retiredTripReferences.none { it === reference }) retiredTripReferences += reference
        while (retiredTripReferences.size > 8) retiredTripReferences.removeAt(0)
    }
}

private fun ActiveGuidanceReadState.isReadableNullable(): Boolean =
    this == ActiveGuidanceReadState.VALUE || this == ActiveGuidanceReadState.SDK_NULL

private fun ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>.isNoStopsReadable(): Boolean =
    state == ActiveGuidanceReadState.SDK_NULL ||
        (state == ActiveGuidanceReadState.VALUE && value?.isEmpty() == true)

private fun ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>.copyList() =
    when (state) {
        ActiveGuidanceReadState.VALUE -> ActiveGuidanceRead.value(value.orEmpty().map { it.copy() })
        ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
        ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceRead.readError()
        ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceRead.unsupported()
    }

private fun ActiveGuidancePoiObservation.copyDeepLive() = copy(
    katecX = katecX.copy(),
    katecY = katecY.copy(),
    poiId = poiId.copy(),
    rpFlag = rpFlag.copy(),
    linkFilterType = linkFilterType.copy(),
    destinationType = destinationType.copy(),
)

private fun ActiveGuidanceRead<ActiveGuidancePoiObservation>.copyPoiLive() =
    when (state) {
        ActiveGuidanceReadState.VALUE -> ActiveGuidanceRead.value(value!!.copyDeepLive())
        ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
        ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceRead.readError()
        ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceRead.unsupported()
    }

private fun ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>.copyPoiListLive() =
    when (state) {
        ActiveGuidanceReadState.VALUE -> ActiveGuidanceRead.value(value!!.map { it.copyDeepLive() })
        ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
        ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceRead.readError()
        ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceRead.unsupported()
    }

private fun ActiveGuidanceConfigurationObservation.copyDeepLive() = copy(
    routeConfiguration = when (routeConfiguration.state) {
        ActiveGuidanceReadState.VALUE -> ActiveGuidanceRead.value(
            routeConfiguration.value!!.copyDeepLive(),
        )
        ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
        ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceRead.readError()
        ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceRead.unsupported()
    },
    useMultiRoute = useMultiRoute.copy(),
    routePriority = routePriority.copy(),
    routeAvoidOptions = routeAvoidOptions.copy(),
)

private fun ActiveGuidanceRouteConfigurationProjection.copyDeepLive() = copy(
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

private data class ActiveGuidanceValueProjection(
    val goal: ActiveGuidanceRead<ActiveGuidancePoiObservation>,
    val vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
    val passedVias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
    val configuration: ActiveGuidanceConfigurationObservation,
)

private fun ActiveGuidanceSdkObservation.valueProjection() = ActiveGuidanceValueProjection(
    goal,
    vias,
    passedVias,
    configuration,
)

/** Keeps production delegate forwarding explicit and testable. */
class ActiveGuidanceReadOnlyCallbackBridge(
    private val state: ActiveGuidanceObservationState,
) {
    fun routeEvent(reason: String, forward: () -> Unit) {
        event(reason, { state.onRouteEvent(reason) }, forward)
    }

    fun locationEvent(
        copyObservation: () -> ActiveGuidanceLocationObservation,
        forward: () -> Unit,
    ) {
        val ticket = state.beginLocationCopyEvent()
        try {
            try {
                val observation = copyObservation()
                state.completeLocationCopyEvent(ticket, observation)
            } catch (_: Exception) {
                // Entry already retired O and the old lease; forwarding still runs.
            }
            forward()
        } finally {
            state.endLocationCopyEvent(ticket)
        }
    }

    fun progressEvent(forward: () -> Unit) {
        event("ROUTE_PROGRESS_UPDATE", { state.onProgress() }, forward)
    }

    fun guidanceStartedEvent(
        readObservation: () -> ActiveGuidanceSdkObservation,
        forward: () -> Unit,
    ): Boolean {
        var bound = false
        state.beginLiveEvent("GUIDANCE_START_ENTRY")
        try {
            try {
                val observation = readObservation()
                bound = state.onGuidanceStarted(
                    observation.tripLocalReference,
                    observation.goal,
                    observation.vias,
                    observation.configuration,
                )
            } catch (_: Exception) {
                bound = false
            }
            forward()
            return bound
        } finally {
            state.endLiveEvent()
        }
    }

    fun guidanceEndedEvent(reason: String, forward: () -> Unit) {
        event(reason, { state.onGuidanceEnded(reason) }, forward)
    }

    fun beginExternalEvent(reason: String) = state.beginLiveEvent(reason)

    fun endExternalEvent() = state.endLiveEvent()

    private fun event(reason: String, update: () -> Unit, forward: () -> Unit) {
        state.beginLiveEvent(reason)
        try {
            update()
            forward()
        } finally {
            state.endLiveEvent()
        }
    }
}
