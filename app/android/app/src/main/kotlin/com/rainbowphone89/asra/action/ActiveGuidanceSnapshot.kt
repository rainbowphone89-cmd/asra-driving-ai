package com.rainbowphone89.asra.action

import java.util.UUID

/**
 * Read-only, process-local observations for D-080.
 *
 * None of these epochs are KNSDK session or route revisions. They only describe
 * which callbacks this app process observed. A captured record is diagnostic
 * evidence and is never an execution token.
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
    val tripLocalToken: Int?,
    val goal: ActiveGuidancePoiObservation?,
    val vias: List<ActiveGuidancePoiObservation>?,
    val passedVias: List<ActiveGuidancePoiObservation>?,
    val routePresent: Boolean,
    val routeLocalToken: Int?,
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
    val guidanceEpoch: Long,
    val routeEpoch: Long,
    val locationSequence: Long,
    val progressSequence: Long,
    val lifecycleEpoch: Long,
)

data class ActiveGuidanceSnapshotResult(
    val status: String,
    val header: ActiveGuidanceObservationHeader,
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
        append("\nguidance_start_observed=").append(guidanceStartObserved)
        append("\nprocess_epoch_present=true (APP_LOCAL)")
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
    private var guidanceEpoch = 0L
    private var routeEpoch = 0L
    private var locationSequence = 0L
    private var progressSequence = 0L
    private var lifecycleEpoch = 0L
    private var guidanceStartObserved = false
    private var launchManifest: ActiveGuidanceLaunchManifest? = null
    private var latestLocation: ActiveGuidanceLocationObservation? = null
    private var lastSnapshotExists = false
    private var lastSnapshotInvalidated = false
    private var lastInvalidationReason: String? = null
    private var lastTripLocalToken: Int? = null
    private var lastRouteLocalToken: Int? = null
    private var lastRouteContext: Pair<String?, Int?>? = null

    val observerMutationCalls: Int
        get() = 0

    fun recordLaunchManifest(
        goal: ActiveGuidancePoiObservation,
        orderedStops: List<ActiveGuidancePoiObservation>,
    ) {
        launchManifest = ActiveGuidanceLaunchManifest(
            goal = goal.copy(),
            orderedStops = orderedStops.map { it.copy() },
            stopsExplicitlyEmpty = orderedStops.isEmpty(),
        )
        invalidate("LAUNCH_MANIFEST_CHANGED")
    }

    fun clearPendingLaunch() {
        launchManifest = null
        invalidate("LAUNCH_FAILED")
    }

    fun onGuidanceStarted() {
        guidanceEpoch += 1
        guidanceStartObserved = true
        latestLocation = null
        invalidate("NEW_GUIDANCE_START")
    }

    fun onGuidanceEnded(reason: String = "GUIDANCE_STOP") {
        guidanceEpoch += 1
        guidanceStartObserved = false
        latestLocation = null
        invalidate(reason)
    }

    fun onRouteEvent(reason: String) {
        routeEpoch += 1
        latestLocation = null
        invalidate(reason)
    }

    fun onLocation(observation: ActiveGuidanceLocationObservation) {
        locationSequence += 1
        latestLocation = observation.copy()
        invalidate("LOCATION_UPDATE")
    }

    fun onProgress(reason: String = "ROUTE_PROGRESS_UPDATE") {
        progressSequence += 1
        latestLocation = null
        invalidate(reason)
    }

    fun onLifecycleDiscontinuity(reason: String) {
        lifecycleEpoch += 1
        latestLocation = null
        invalidate(reason)
    }

    fun onSdkReinitialized() {
        lifecycleEpoch += 1
        guidanceStartObserved = false
        latestLocation = null
        invalidate("SDK_REINITIALIZED")
    }

    fun capture(readSdk: () -> ActiveGuidanceSdkObservation): ActiveGuidanceSnapshotResult {
        val before = header()
        val sdk = readSdk()
        val after = header()
        val stable = before == after
        val launch = launchManifest
        // Only a delegate callback observed in this process qualifies the origin.
        // A readable/cached guidance property is not substituted for callback lineage.
        val location = latestLocation
        val tripReplaced =
            lastTripLocalToken != null && sdk.tripLocalToken != null && lastTripLocalToken != sdk.tripLocalToken
        val routeReplaced =
            lastRouteLocalToken != null && sdk.routeLocalToken != null && lastRouteLocalToken != sdk.routeLocalToken
        val routeContext = sdk.routePriority to sdk.routeAvoidOptions
        val routeContextChanged = lastRouteContext != null && lastRouteContext != routeContext

        val status = when {
            !guidanceStartObserved -> "BLOCKED_NO_ACTIVE_GUIDANCE"
            !stable -> "INVALIDATED_DURING_CAPTURE"
            !sdk.tripPresent || sdk.goal == null -> "BLOCKED_TRIP_MISSING"
            launch == null -> "PARTIAL_LAUNCH_MANIFEST_MISSING"
            sdk.goal != launch.goal -> "INVALIDATED_DESTINATION_CHANGED"
            sdk.vias != null && sdk.vias != launch.orderedStops -> "INVALIDATED_WAYPOINT_CHANGED"
            tripReplaced -> "INVALIDATED_TRIP_REPLACED"
            routeReplaced -> "INVALIDATED_ROUTE_REPLACED"
            routeContextChanged -> "INVALIDATED_ROUTE_CONTEXT_CHANGED"
            !sdk.routePresent -> "PARTIAL_ROUTE_MISSING"
            location?.primaryRoutePresent != true -> "PARTIAL_PRIMARY_ROUTE_LOCATION_MISSING"
            else -> "OBSERVATION_CAPTURED"
        }

        val result = ActiveGuidanceSnapshotResult(
            status = status,
            header = after,
            guidanceStartObserved = guidanceStartObserved,
            guidanceStateAvailable = sdk.guidanceStateAvailable,
            tripPresent = sdk.tripPresent,
            goalPresent = sdk.goal != null,
            goalMatchesLaunch = if (launch != null && sdk.goal != null) sdk.goal == launch.goal else null,
            launchStopsExplicitlyEmpty = launch?.stopsExplicitlyEmpty,
            sdkVias = sdk.vias?.map { it.copy() },
            passedVias = sdk.passedVias?.map { it.copy() },
            routePresent = sdk.routePresent,
            routeKeyPresent = sdk.routeKeyPresent,
            routePriorityAvailable = sdk.routePriority != null,
            routeAvoidOptionsAvailable = sdk.routeAvoidOptions != null,
            locationObserved = locationSequence > 0,
            rawLocationPresent = location?.rawPresent == true,
            matchedLocationPresent = location?.matchedPresent == true,
            primaryRouteLocationPresent = location?.primaryRoutePresent == true,
            roadContextPresent = location?.roadContextPresent == true,
            captureBracketStable = stable,
            snapshotInvalidated = !stable || status.startsWith("INVALIDATED_"),
            invalidationReason = when {
                !stable -> lastInvalidationReason ?: "COUNTER_CHANGED"
                status == "INVALIDATED_DESTINATION_CHANGED" -> "DESTINATION_CHANGED"
                status == "INVALIDATED_WAYPOINT_CHANGED" -> "WAYPOINT_CHANGED"
                status == "INVALIDATED_TRIP_REPLACED" -> "TRIP_REPLACED"
                status == "INVALIDATED_ROUTE_REPLACED" -> "ROUTE_REPLACED"
                status == "INVALIDATED_ROUTE_CONTEXT_CHANGED" -> "ROUTE_CONTEXT_CHANGED"
                else -> null
            },
            observerMutationCalls = observerMutationCalls,
        )
        lastSnapshotExists = true
        lastSnapshotInvalidated = result.snapshotInvalidated
        lastInvalidationReason = result.invalidationReason
        lastTripLocalToken = sdk.tripLocalToken
        lastRouteLocalToken = sdk.routeLocalToken
        lastRouteContext = routeContext
        return result
    }

    fun hasInvalidatedSnapshot(): Boolean = lastSnapshotExists && lastSnapshotInvalidated

    fun currentInvalidationReason(): String? = lastInvalidationReason

    private fun header(): ActiveGuidanceObservationHeader = ActiveGuidanceObservationHeader(
        processEpoch = processEpoch,
        guidanceEpoch = guidanceEpoch,
        routeEpoch = routeEpoch,
        locationSequence = locationSequence,
        progressSequence = progressSequence,
        lifecycleEpoch = lifecycleEpoch,
    )

    private fun invalidate(reason: String) {
        if (lastSnapshotExists) lastSnapshotInvalidated = true
        lastInvalidationReason = reason
    }
}

/** Keeps the production delegate forwarding explicit and testable. */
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
