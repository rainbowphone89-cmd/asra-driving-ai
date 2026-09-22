package com.rainbowphone89.asra.action

import java.util.UUID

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
    val routeKeyPresent: Boolean,
    val configuration: ActiveGuidanceConfigurationObservation,
    val remainDist: ActiveGuidanceRemainingObservation,
    val remainTime: ActiveGuidanceRemainingObservation,
)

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

class ActiveGuidanceObservationState(
    val processEpoch: String = UUID.randomUUID().toString(),
    private val monotonicNanos: () -> Long = System::nanoTime,
) {
    private enum class Continuity { UNBOUND, PENDING, BOUND, LOST }

    private data class LaunchBinding(
        val generation: Long,
        val manifest: ActiveGuidanceLaunchManifest,
        val tripReference: Any?,
        val startConfiguration: ActiveGuidanceConfigurationObservation?,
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

    val observerMutationCalls: Int
        get() = 0

    @Synchronized
    fun beginLaunch(
        goal: ActiveGuidancePoiObservation,
        orderedStops: List<ActiveGuidancePoiObservation>,
        requestedRouteOptions: ActiveGuidanceRequestedRouteOptions,
    ): Long {
        pendingLaunch?.tripReference?.let(::retireTripReference)
        boundGuidance?.tripReference?.let(::retireTripReference)
        launchGeneration += 1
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

    @Synchronized
    fun failPendingLaunch(generation: Long, reason: String = "LAUNCH_FAILED"): Boolean {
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

        guidanceEpoch += 1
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
        return true
    }

    @Synchronized
    fun onGuidanceEnded(reason: String = "GUIDANCE_STOP") {
        guidanceEpoch += 1
        loseContinuity(reason)
    }

    @Synchronized
    fun onRouteEvent(reason: String) {
        routeEpoch += 1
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
        locationSequence += 1
        latestLocation = observation.copy()
        lastEnvelope = null
        invalidate("LOCATION_UPDATE")
    }

    @Synchronized
    fun onProgress(reason: String = "ROUTE_PROGRESS_UPDATE") {
        progressSequence += 1
        latestLocation = null
        lastEnvelope = null
        invalidate(reason)
    }

    @Synchronized
    fun onLifecycleDiscontinuity(reason: String) {
        lifecycleEpoch += 1
        if (continuity == Continuity.PENDING || continuity == Continuity.BOUND) {
            loseContinuity(reason)
        } else {
            lastEnvelope = null
            invalidate(reason)
        }
    }

    @Synchronized
    fun onSdkReinitialized() {
        lifecycleEpoch += 1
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
        observationGeneration += 1
        if (lastSnapshotExists) priorCaptureInvalidated = true
        lastInvalidationReason = reason
    }

    private fun loseContinuity(reason: String) {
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
        forward()
        state.onRouteEvent(reason)
    }

    fun locationEvent(observation: ActiveGuidanceLocationObservation, forward: () -> Unit) {
        forward()
        state.onLocation(observation)
    }

    fun progressEvent(forward: () -> Unit) {
        forward()
        state.onProgress()
    }
}
