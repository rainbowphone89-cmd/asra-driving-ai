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

    private fun sdk(
        trip: Boolean = true,
        vias: List<ActiveGuidancePoiObservation>? = emptyList(),
        passed: List<ActiveGuidancePoiObservation>? = emptyList(),
        route: Boolean = true,
        primary: Boolean = true,
    ) = ActiveGuidanceSdkObservation(
        guidanceStateAvailable = true,
        tripPresent = trip,
        tripLocalToken = if (trip) 1 else null,
        goal = if (trip) goal else null,
        vias = vias,
        passedVias = passed,
        routePresent = route,
        routeLocalToken = if (route) 2 else null,
        routeKeyPresent = route,
        routePriority = if (route) "RECOMMEND" else null,
        routeAvoidOptions = if (route) 0 else null,
        location = location.copy(primaryRoutePresent = primary),
    )

    private fun activeState(): ActiveGuidanceObservationState =
        ActiveGuidanceObservationState("process-a").apply {
            recordLaunchManifest(goal, emptyList())
            onGuidanceStarted()
            onLocation(location)
        }

    @Test fun appFlagCannotReplaceObservedSdkStart() {
        val state = ActiveGuidanceObservationState("process-a")
        state.recordLaunchManifest(goal, emptyList())
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", state.capture { sdk() }.status)
    }

    @Test fun staleRouteCannotReplaceObservedSdkStart() {
        val state = ActiveGuidanceObservationState("process-a")
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", state.capture { sdk(route = true) }.status)
    }

    @Test fun observedStartAndStopAreFailClosed() {
        val state = activeState()
        assertEquals("OBSERVATION_CAPTURED", state.capture { sdk() }.status)
        state.onGuidanceEnded()
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", state.capture { sdk() }.status)
    }

    @Test fun nullViasStayNullWhileExplicitEmptyLaunchStaysDistinct() {
        val result = activeState().capture { sdk(vias = null, passed = null) }
        assertEquals(true, result.launchStopsExplicitlyEmpty)
        assertNull(result.sdkVias)
        assertNull(result.passedVias)
    }

    @Test fun duplicateStopsPreserveOrderedOccurrences() {
        val duplicate = ActiveGuidancePoiObservation(1, 2, "same", null)
        val state = ActiveGuidanceObservationState("process-a")
        state.recordLaunchManifest(goal, listOf(duplicate, duplicate.copy(katecX = 3)))
        state.onGuidanceStarted()
        state.onLocation(location)
        val observed = listOf(duplicate, duplicate.copy(katecX = 3))
        assertEquals(observed, state.capture { sdk(vias = observed) }.sdkVias)
    }

    @Test fun destinationAndWaypointChangesInvalidate() {
        val state = activeState()
        val changedGoal = sdk().copy(goal = goal.copy(katecX = 999))
        assertEquals("INVALIDATED_DESTINATION_CHANGED", state.capture { changedGoal }.status)
        val unexpectedStop = ActiveGuidancePoiObservation(9, 9, "via", null)
        assertEquals(
            "INVALIDATED_WAYPOINT_CHANGED",
            state.capture { sdk(vias = listOf(unexpectedStop)) }.status,
        )
    }

    @Test fun counterChangeInsideCaptureRejectsBracket() {
        val state = activeState()
        val result = state.capture {
            state.onLocation(location.copy(primaryKatecX = 11.0))
            sdk()
        }
        assertEquals("INVALIDATED_DURING_CAPTURE", result.status)
        assertFalse(result.captureBracketStable)
    }

    @Test fun sameRouteKeyUpdateStillInvalidatesOldSnapshot() {
        val state = activeState()
        state.capture { sdk() }
        state.onRouteEvent("ROUTES_UPDATED")
        assertTrue(state.hasInvalidatedSnapshot())
        assertEquals("ROUTES_UPDATED", state.currentInvalidationReason())
    }

    @Test fun tripRouteAndContextReplacementAreDetectedWithoutRawIds() {
        val state = activeState()
        state.capture { sdk() }
        assertEquals(
            "INVALIDATED_TRIP_REPLACED",
            state.capture { sdk().copy(tripLocalToken = 9) }.status,
        )

        val routeState = activeState()
        routeState.capture { sdk() }
        assertEquals(
            "INVALIDATED_ROUTE_REPLACED",
            routeState.capture { sdk().copy(routeLocalToken = 8) }.status,
        )

        val contextState = activeState()
        contextState.capture { sdk() }
        assertEquals(
            "INVALIDATED_ROUTE_CONTEXT_CHANGED",
            contextState.capture { sdk().copy(routeAvoidOptions = 1) }.status,
        )
    }

    @Test fun locationAndProgressInvalidateOldSnapshot() {
        val state = activeState()
        state.capture { sdk() }
        state.onLocation(location)
        assertTrue(state.hasInvalidatedSnapshot())
        state.capture { sdk() }
        state.onProgress()
        assertTrue(state.hasInvalidatedSnapshot())
    }

    @Test fun backgroundForegroundAndSdkRestartInvalidate() {
        val state = activeState()
        state.capture { sdk() }
        state.onLifecycleDiscontinuity("BACKGROUND")
        assertTrue(state.hasInvalidatedSnapshot())
        state.onLifecycleDiscontinuity("FOREGROUND")
        state.onSdkReinitialized()
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", state.capture { sdk() }.status)
    }

    @Test fun newProcessHasNewEpochAndNoInheritedStart() {
        val first = activeState().capture { sdk() }
        val restarted = ActiveGuidanceObservationState("process-b")
        val second = restarted.capture { sdk() }
        assertNotEquals(first.header.processEpoch, second.header.processEpoch)
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", second.status)
    }

    @Test fun missingHeadingAndPrimaryMatchRemainExplicit() {
        val state = ActiveGuidanceObservationState("process-a").apply {
            recordLaunchManifest(goal, emptyList())
            onGuidanceStarted()
            onLocation(location.copy(primaryRoutePresent = false))
        }
        val result = state.capture { sdk(primary = false) }
        assertEquals("PARTIAL_PRIMARY_ROUTE_LOCATION_MISSING", result.status)
        assertTrue(result.toDisplayText("1.12.8-hotfix02").contains("heading_semantics=UNKNOWN"))
        assertTrue(result.toDisplayText("1.12.8-hotfix02").contains("measurement_time_semantics=UNKNOWN"))
    }

    @Test fun delegateForwardingIsPreservedAndObserverNeverMutates() {
        val state = activeState()
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(state)
        var forwarded = 0
        bridge.routeEvent("ROUTE_CHANGED") { forwarded += 1 }
        bridge.locationEvent(location) { forwarded += 1 }
        bridge.progressEvent { forwarded += 1 }
        assertEquals(3, forwarded)
        assertEquals(0, state.observerMutationCalls)
    }

    @Test fun missingTripAndRouteFailClosed() {
        assertEquals("BLOCKED_TRIP_MISSING", activeState().capture { sdk(trip = false) }.status)
        assertEquals("PARTIAL_ROUTE_MISSING", activeState().capture { sdk(route = false) }.status)
    }
}
