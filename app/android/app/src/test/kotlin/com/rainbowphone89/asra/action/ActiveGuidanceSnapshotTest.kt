package com.rainbowphone89.asra.action

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActiveGuidanceSnapshotTest {
    private val goal = ActiveGuidancePoiObservation(100, 200, "goal", "G")
    private val location = ActiveGuidanceLocationObservation(true, true, true, 10.0, 20.0, true)
    private val trip = Any()
    private val route = Any()

    private fun sdk(
        tripPresent: Boolean = true,
        tripReference: Any? = trip,
        observedGoal: ActiveGuidancePoiObservation? = goal,
        vias: List<ActiveGuidancePoiObservation>? = emptyList(),
        passed: List<ActiveGuidancePoiObservation>? = emptyList(),
        routePresent: Boolean = true,
        routeReference: Any? = route,
        primary: Boolean = true,
    ) = ActiveGuidanceSdkObservation(
        guidanceStateAvailable = true,
        tripPresent = tripPresent,
        tripLocalReference = if (tripPresent) tripReference else null,
        goal = if (tripPresent) observedGoal else null,
        vias = vias,
        passedVias = passed,
        routePresent = routePresent,
        routeLocalReference = if (routePresent) routeReference else null,
        routeKeyPresent = routePresent,
        routePriority = if (routePresent) "RECOMMEND" else null,
        routeAvoidOptions = if (routePresent) 0 else null,
        location = location.copy(primaryRoutePresent = primary),
    )

    private fun activeState(
        tripReference: Any = trip,
        stops: List<ActiveGuidancePoiObservation> = emptyList(),
        observedVias: List<ActiveGuidancePoiObservation>? = stops,
    ): ActiveGuidanceObservationState = ActiveGuidanceObservationState("process-a").apply {
        val generation = beginLaunch(goal, stops)
        assertTrue(bindPendingTrip(generation, tripReference))
        assertTrue(onGuidanceStarted(tripReference, goal, observedVias))
        onLocation(location)
    }

    @Test fun appFlagOrReadableSdkStateCannotReplaceMatchingLaunchAndStart() {
        val state = ActiveGuidanceObservationState("process-a")
        state.beginLaunch(goal, emptyList())
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", state.capture { sdk() }.status)
        assertEquals("PENDING", state.capture { sdk() }.continuityState)
    }

    @Test fun observedStopPreservesD084FailClosedStatus() {
        val state = activeState()
        assertEquals("OBSERVATION_CAPTURED", state.capture { sdk() }.status)
        state.onGuidanceEnded()
        val result = state.capture { sdk() }
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", result.status)
        assertEquals("LOST", result.continuityState)
        assertFalse(result.guidanceStartObserved)
    }

    @Test fun nullViasAndPassedViasRemainUnknown() {
        val result = activeState(observedVias = null).capture { sdk(vias = null, passed = null) }
        assertEquals(true, result.launchStopsExplicitlyEmpty)
        assertNull(result.sdkVias)
        assertNull(result.passedVias)
    }

    @Test fun duplicateStopsPreserveOccurrenceAndOrder() {
        val first = ActiveGuidancePoiObservation(1, 2, "same", null)
        val stops = listOf(first, first.copy(katecX = 3))
        val state = activeState(stops = stops)
        assertEquals(stops, state.capture { sdk(vias = stops) }.sdkVias)
    }

    @Test fun lifecycleLossCannotBeResurrectedByLocationOrRepeatedCapture() {
        val state = activeState()
        state.capture { sdk() }
        state.onLifecycleDiscontinuity("ACTIVITY_PAUSE")
        state.onLocation(location)
        val first = state.capture { sdk() }
        val second = state.capture { sdk() }
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", first.status)
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", second.status)
        assertEquals("ACTIVITY_PAUSE", second.continuityReason)
        assertEquals("LOST", second.continuityState)
    }

    @Test fun unexplainedTripReplacementStaysBlockedAfterSecondCapture() {
        val state = activeState()
        assertEquals("OBSERVATION_CAPTURED", state.capture { sdk() }.status)
        assertEquals(
            "INVALIDATED_TRIP_REPLACED",
            state.capture { sdk(tripReference = Any()) }.status,
        )
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", state.capture { sdk() }.status)
        assertEquals("TRIP_REPLACED", state.capture { sdk() }.continuityReason)
    }

    @Test fun pendingASupersededByBRejectsEveryLateACallback() {
        val state = ActiveGuidanceObservationState("process-a")
        val tripA = Any()
        val tripB = Any()
        val goalB = goal.copy(katecX = 101)
        val generationA = state.beginLaunch(goal, emptyList())
        assertTrue(state.bindPendingTrip(generationA, tripA))
        val generationB = state.beginLaunch(goalB, emptyList())

        assertFalse(state.bindPendingTrip(generationA, tripA))
        assertFalse(state.failPendingLaunch(generationA))
        assertFalse(state.onGuidanceStarted(tripA, goal, emptyList()))
        assertEquals("PENDING", state.capture { sdk() }.continuityState)
        assertTrue(state.bindPendingTrip(generationB, tripB))
        assertTrue(state.onGuidanceStarted(tripB, goalB, emptyList()))
        state.onLocation(location)
        assertEquals(
            "OBSERVATION_CAPTURED",
            state.capture { sdk(tripReference = tripB, observedGoal = goalB) }.status,
        )
        assertTrue(generationB > generationA)
    }

    @Test fun stopResetAndDelegateGapCannotResurrectWithoutNewLaunch() {
        listOf<(ActiveGuidanceObservationState) -> Unit>(
            { it.onGuidanceEnded("GUIDANCE_STOP") },
            { it.onSdkReinitialized() },
            { it.onLifecycleDiscontinuity("DELEGATE_GAP") },
        ).forEach { lose ->
            val state = activeState()
            lose(state)
            state.onLocation(location)
            state.onRouteEvent("ROUTES_UPDATED")
            assertFalse(state.onGuidanceStarted(trip, goal, emptyList()))
            assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", state.capture { sdk() }.status)
            assertEquals("LOST", state.capture { sdk() }.continuityState)
        }
    }

    @Test fun newLegitimateLaunchAndMatchingStartRequalifyAfterLoss() {
        val state = activeState()
        state.onLifecycleDiscontinuity("BACKGROUND_ENTER")
        val newTrip = Any()
        val generation = state.beginLaunch(goal, emptyList())
        assertTrue(state.bindPendingTrip(generation, newTrip))
        assertTrue(state.onGuidanceStarted(newTrip, goal, null))
        state.onLocation(location)
        val result = state.capture { sdk(tripReference = newTrip, vias = null) }
        assertEquals("OBSERVATION_CAPTURED", result.status)
        assertEquals("BOUND", result.continuityState)
        assertNull(result.continuityReason)
    }

    @Test fun routeLocationAndProgressInvalidateThenPermitRefreshedCapture() {
        val state = activeState()
        assertEquals("OBSERVATION_CAPTURED", state.capture { sdk() }.status)

        val reroute = Any()
        state.onRouteEvent("ROUTES_UPDATED")
        state.onLocation(location)
        val routeRefresh = state.capture { sdk(routeReference = reroute) }
        assertEquals("OBSERVATION_CAPTURED", routeRefresh.status)
        assertTrue(routeRefresh.oldGenerationInvalidated)

        state.onLocation(location.copy(primaryKatecX = 11.0))
        assertEquals("OBSERVATION_CAPTURED", state.capture { sdk(routeReference = reroute) }.status)
        state.onProgress()
        assertEquals(
            "PARTIAL_PRIMARY_ROUTE_LOCATION_MISSING",
            state.capture { sdk(routeReference = reroute) }.status,
        )
        state.onLocation(location)
        assertEquals("OBSERVATION_CAPTURED", state.capture { sdk(routeReference = reroute) }.status)
    }

    @Test fun associationContradictionAndUnexplainedRouteReplacementAreSticky() {
        val badStart = ActiveGuidanceObservationState("process-a")
        val generation = badStart.beginLaunch(goal, emptyList())
        badStart.bindPendingTrip(generation, trip)
        assertFalse(badStart.onGuidanceStarted(Any(), goal, emptyList()))
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", badStart.capture { sdk() }.status)

        val routeState = activeState()
        routeState.capture { sdk() }
        assertEquals(
            "INVALIDATED_ROUTE_REPLACED",
            routeState.capture { sdk(routeReference = Any()) }.status,
        )
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", routeState.capture { sdk() }.status)
    }

    @Test fun destinationAndWaypointContradictionsAreSticky() {
        val destination = activeState()
        assertEquals(
            "INVALIDATED_DESTINATION_CHANGED",
            destination.capture { sdk(observedGoal = goal.copy(katecX = 999)) }.status,
        )
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", destination.capture { sdk() }.status)

        val waypoint = activeState()
        val unexpected = ActiveGuidancePoiObservation(9, 9, "via", null)
        assertEquals(
            "INVALIDATED_WAYPOINT_CHANGED",
            waypoint.capture { sdk(vias = listOf(unexpected)) }.status,
        )
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", waypoint.capture { sdk() }.status)
    }

    @Test fun counterChangeInsideCaptureRejectsStableBracket() {
        val state = activeState()
        val result = state.capture {
            state.onLocation(location.copy(primaryKatecX = 11.0))
            sdk()
        }
        assertEquals("INVALIDATED_DURING_CAPTURE", result.status)
        assertFalse(result.captureBracketStable)
    }

    @Test fun newProcessHasNewEpochAndNoInheritedBinding() {
        val first = activeState().capture { sdk() }
        val restarted = ActiveGuidanceObservationState("process-b")
        val second = restarted.capture { sdk() }
        assertNotEquals(first.header.processEpoch, second.header.processEpoch)
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", second.status)
    }

    @Test fun missingTripRouteAndPrimaryRouteFailClosed() {
        assertEquals("BLOCKED_TRIP_MISSING", activeState().capture { sdk(tripPresent = false) }.status)
        assertEquals("PARTIAL_ROUTE_MISSING", activeState().capture { sdk(routePresent = false) }.status)
        val primary = activeState()
        primary.onLocation(location.copy(primaryRoutePresent = false))
        val result = primary.capture { sdk(primary = false) }
        assertEquals("PARTIAL_PRIMARY_ROUTE_LOCATION_MISSING", result.status)
        assertTrue(result.toDisplayText("1.12.8-hotfix02").contains("heading_semantics=UNKNOWN"))
        assertTrue(result.toDisplayText("1.12.8-hotfix02").contains("measurement_time_semantics=UNKNOWN"))
        assertTrue(result.toDisplayText("1.12.8-hotfix02").contains("accuracy_semantics=UNKNOWN"))
        assertTrue(result.toDisplayText("1.12.8-hotfix02").contains("atomicity=UNPROVEN"))
    }

    @Test fun delegateForwardingAndZeroMutationArePreserved() {
        val state = activeState()
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(state)
        var forwarded = 0
        bridge.routeEvent("ROUTE_CHANGED") { forwarded += 1 }
        bridge.locationEvent(location) { forwarded += 1 }
        bridge.progressEvent { forwarded += 1 }
        assertEquals(3, forwarded)
        assertEquals(0, state.observerMutationCalls)
    }
}
