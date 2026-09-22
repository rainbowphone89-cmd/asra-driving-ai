package com.rainbowphone89.asra.action

import java.util.UUID

/**
 * Read-only, process-local observations for D-085. Every generation is an
 * app-local diagnostic counter, not a KNSDK/provider revision or execution token.
 */
data class ActiveGuidancePoiObservation(
    val katecX: Int,
    val katecY: Int,
    val poiId: String?,
    val rpFlag: String?,
)

data class ActiveGuidanceLocationObservation(
    val rawPresent: Boolean,
    val matchedPresent: Boolean,
    val primaryRoutePresent: Boolean,
    val primaryKatecX: Double?,
    val primaryKatecY: Double?,
    val roadContextPresent: Boolean,
)

data class ActiveGuidanceSdkObservation(
    val guidanceStateAvailable: Boolean,
    val tripPresent: Boolean,
    val tripLocalReference: Any?,
    val goal: ActiveGuidancePoiObservation?,
    val vias: List<ActiveGuidancePoiObservation>?,
    val passedVias: List<ActiveGuidancePoiObservation>?,
    val routePresent: Boolean,
    val routeLocalReference: Any?,
    val routeKeyPresent: Boolean,
    val routePriority: String?,
    val routeAvoidOptions: Int?,
    val location: ActiveGuidanceLocationObservation?,
)

data class ActiveGuidanceLaunchManifest(
    val goal: ActiveGuidancePoiObservation,
    val orderedStops: List<ActiveGuidancePoiObservation>,
    val stopsExplicitlyEmpty: Boolean,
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
    val goalPresent: Boolean,
    val goalMatchesLaunch: Boolean?,
    val launchStopsExplicitlyEmpty: Boolean?,
    val sdkVias: List<ActiveGuidancePoiObservation>?,
    val passedVias: List<ActiveGuidancePoiObservation>?,
    val routePresent: Boolean,
    val routeKeyPresent: Boolean,
    val routePriorityAvailable: Boolean,
    val routeAvoidOptionsAvailable: Boolean,
    val locationObserved: Boolean,
    val rawLocationPresent: Boolean,
    val matchedLocationPresent: Boolean,
    val primaryRouteLocationPresent: Boolean,
    val roadContextPresent: Boolean,
    val captureBracketStable: Boolean,
    val snapshotInvalidated: Boolean,
    val invalidationReason: String?,
    val observerMutationCalls: Int,
) {
    fun toDisplayText(sdkVersion: String): String = buildString {
        append("G6_ACTIVE_SNAPSHOT_PROBE")
        append("\nmode=READ_ONLY")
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
        append("\ngoal_present=").append(goalPresent)
        append("\ngoal_matches_launch=").append(goalMatchesLaunch ?: "UNKNOWN")
        append("\nlaunch_stops_explicitly_empty=").append(launchStopsExplicitlyEmpty ?: "UNKNOWN")
        append("\nsdk_vias_is_null=").append(sdkVias == null)
        append("\nsdk_vias_count=").append(sdkVias?.size ?: "UNKNOWN")
        append("\npassed_vias_is_null=").append(passedVias == null)
        append("\npassed_vias_count=").append(passedVias?.size ?: "UNKNOWN")
        append("\nroute_present=").append(routePresent)
        append("\nroute_key_present=").append(routeKeyPresent)
        append("\nroute_priority_available=").append(routePriorityAvailable)
        append("\nroute_avoid_options_available=").append(routeAvoidOptionsAvailable)
        append("\nroute_epoch=").append(header.routeEpoch).append(" (APP_LOCAL)")
        append("\nlocation_observed=").append(locationObserved)
        append("\nraw_location_present=").append(rawLocationPresent)
        append("\nmatched_location_present=").append(matchedLocationPresent)
        append("\nprimary_route_location_present=").append(primaryRouteLocationPresent)
        append("\nroad_context_present=").append(roadContextPresent)
        append("\nlocation_sequence=").append(header.locationSequence).append(" (APP_LOCAL)")
        append("\nprogress_sequence=").append(header.progressSequence).append(" (APP_LOCAL)")
        append("\nlifecycle_epoch=").append(header.lifecycleEpoch).append(" (APP_LOCAL)")
        append("\nheading_semantics=UNKNOWN")
        append("\nmeasurement_time_semantics=UNKNOWN")
        append("\naccuracy_semantics=UNKNOWN")
        append("\ncapture_bracket_stable=").append(captureBracketStable)
        append("\nsnapshot_invalidated=").append(snapshotInvalidated)
        append("\ninvalidation_reason=").append(invalidationReason ?: "NONE")
        append("\natomicity=UNPROVEN")
        append("\nobserver_mutation_calls=").append(observerMutationCalls)
        append("\nfuel_execution=OFF")
    }
}

class ActiveGuidanceObservationState(
    val processEpoch: String = UUID.randomUUID().toString(),
) {
    private enum class Continuity { UNBOUND, PENDING, BOUND, LOST }

    private data class LaunchBinding(
        val generation: Long,
        val manifest: ActiveGuidanceLaunchManifest,
        val tripReference: Any?,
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
    private var boundRouteContext: Pair<String?, Int?>? = null
    private var lastSnapshotExists = false
    private var priorCaptureInvalidated = false
    private var lastInvalidationReason: String? = null

    val observerMutationCalls: Int
        get() = 0

    @Synchronized
    fun beginLaunch(
        goal: ActiveGuidancePoiObservation,
        orderedStops: List<ActiveGuidancePoiObservation>,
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
            ),
            null,
        )
        boundGuidance = null
        continuity = Continuity.PENDING
        continuityReason = null
        guidanceStartObserved = false
        latestLocation = null
        boundRouteReference = null
        routeBindingOpen = false
        boundRouteContext = null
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
        invalidate(reason)
        return true
    }

    @Synchronized
    fun onGuidanceStarted(
        tripReference: Any?,
        goal: ActiveGuidancePoiObservation?,
        vias: List<ActiveGuidancePoiObservation>?,
    ): Boolean {
        if (tripReference != null && retiredTripReferences.any { it === tripReference }) {
            return false
        }
        val pending = pendingLaunch
        val matches = continuity == Continuity.PENDING &&
            pending != null &&
            tripReference != null &&
            pending.tripReference === tripReference &&
            goal == pending.manifest.goal &&
            (vias == null || vias == pending.manifest.orderedStops)
        if (!matches) {
            loseContinuity("GUIDANCE_START_ASSOCIATION_CONTRADICTION")
            return false
        }

        guidanceEpoch += 1
        guidanceStartObserved = true
        continuity = Continuity.BOUND
        continuityReason = null
        boundGuidance = pending
        pendingLaunch = null
        latestLocation = null
        boundRouteReference = null
        routeBindingOpen = true
        boundRouteContext = null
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
            boundRouteContext = null
        }
        latestLocation = null
        invalidate(reason)
    }

    @Synchronized
    fun onLocation(observation: ActiveGuidanceLocationObservation) {
        locationSequence += 1
        latestLocation = observation.copy()
        invalidate("LOCATION_UPDATE")
    }

    @Synchronized
    fun onProgress(reason: String = "ROUTE_PROGRESS_UPDATE") {
        progressSequence += 1
        latestLocation = null
        invalidate(reason)
    }

    @Synchronized
    fun onLifecycleDiscontinuity(reason: String) {
        lifecycleEpoch += 1
        if (continuity == Continuity.PENDING || continuity == Continuity.BOUND) {
            loseContinuity(reason)
        } else {
            invalidate(reason)
        }
    }

    @Synchronized
    fun onSdkReinitialized() {
        lifecycleEpoch += 1
        if (continuity == Continuity.PENDING || continuity == Continuity.BOUND) {
            loseContinuity("SDK_REINITIALIZED")
        } else {
            invalidate("SDK_REINITIALIZED")
        }
    }

    @Synchronized
    fun capture(readSdk: () -> ActiveGuidanceSdkObservation): ActiveGuidanceSnapshotResult {
        val before = header()
        val sdk = readSdk()
        val after = header()
        val stable = before == after
        val binding = boundGuidance
        val location = latestLocation
        val oldGenerationWasInvalidated = priorCaptureInvalidated

        var status = when {
            !guidanceStartObserved -> "BLOCKED_NO_ACTIVE_GUIDANCE"
            continuity != Continuity.BOUND || binding == null -> "BLOCKED_CONTINUITY_LOST"
            !stable -> "INVALIDATED_DURING_CAPTURE"
            !sdk.guidanceStateAvailable -> "PARTIAL_GUIDANCE_STATE_UNAVAILABLE"
            !sdk.tripPresent || sdk.tripLocalReference == null || sdk.goal == null -> "BLOCKED_TRIP_MISSING"
            sdk.tripLocalReference !== binding.tripReference -> "INVALIDATED_TRIP_REPLACED"
            sdk.goal != binding.manifest.goal -> "INVALIDATED_DESTINATION_CHANGED"
            sdk.vias != null && sdk.vias != binding.manifest.orderedStops -> "INVALIDATED_WAYPOINT_CHANGED"
            !sdk.routePresent || sdk.routeLocalReference == null -> "PARTIAL_ROUTE_MISSING"
            location?.primaryRoutePresent != true -> "PARTIAL_PRIMARY_ROUTE_LOCATION_MISSING"
            else -> "OBSERVATION_CAPTURED"
        }

        if (status == "OBSERVATION_CAPTURED") {
            val routeContext = sdk.routePriority to sdk.routeAvoidOptions
            when {
                boundRouteReference == null && routeBindingOpen -> {
                    boundRouteReference = sdk.routeLocalReference
                    boundRouteContext = routeContext
                    routeBindingOpen = false
                }
                boundRouteReference !== sdk.routeLocalReference -> status = "INVALIDATED_ROUTE_REPLACED"
                boundRouteContext != routeContext -> status = "INVALIDATED_ROUTE_CONTEXT_CHANGED"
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
            contradictionReason != null -> contradictionReason
            else -> null
        }
        val snapshotInvalidated = !stable || status.startsWith("INVALIDATED_")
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
            sdk.goal != null,
            if (binding != null && sdk.goal != null) sdk.goal == binding.manifest.goal else null,
            binding?.manifest?.stopsExplicitlyEmpty ?: pendingLaunch?.manifest?.stopsExplicitlyEmpty,
            sdk.vias?.map { it.copy() },
            sdk.passedVias?.map { it.copy() },
            sdk.routePresent,
            sdk.routeKeyPresent,
            sdk.routePriority != null,
            sdk.routeAvoidOptions != null,
            locationSequence > 0,
            location?.rawPresent == true,
            location?.matchedPresent == true,
            location?.primaryRoutePresent == true,
            location?.roadContextPresent == true,
            stable,
            snapshotInvalidated,
            invalidationReason,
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
        boundRouteContext = null
        invalidate(continuityReason ?: reason)
    }

    private fun retireTripReference(reference: Any) {
        if (retiredTripReferences.none { it === reference }) retiredTripReferences += reference
        while (retiredTripReferences.size > 8) retiredTripReferences.removeAt(0)
    }
}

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
