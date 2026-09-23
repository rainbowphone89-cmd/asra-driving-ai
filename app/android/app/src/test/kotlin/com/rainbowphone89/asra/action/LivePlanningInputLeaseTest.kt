package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.KNCarFuel
import com.kakaomobility.knsdk.KNCarType
import com.kakaomobility.knsdk.KNCarUsage
import com.kakaomobility.knsdk.KNRouteAvoidOption
import com.kakaomobility.knsdk.KNRoutePriority
import com.kakaomobility.knsdk.common.objects.KNPOIDestinationType
import com.kakaomobility.knsdk.common.objects.KNPOILinkFilterType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class LivePlanningInputLeaseTest {
    private fun <T> value(value: T) = ActiveGuidanceRead.value(value)
    private fun <T> sdkNull() = ActiveGuidanceRead.sdkNull<T>()
    private fun <T> readError() = ActiveGuidanceRead.readError<T>()

    private fun poi(x: Int = 100, y: Int = 200) = ActiveGuidancePoiObservation(
        value(x), value(y), value("goal"), value("G"),
        value(KNPOILinkFilterType.values().first().toString()),
        value(KNPOIDestinationType.values().first().toString()),
        ActiveGuidanceTargetExtensionState.SDK_NULL,
    )

    private fun routeProjection() = ActiveGuidanceRouteConfigurationProjection(
        carType = value(KNCarType.values().first().toString()),
        fuel = value(KNCarFuel.values().first().toString()),
        useHipass = value(true),
        usage = value(KNCarUsage.values().first().toString()),
        carWidth = value(180),
        carHeight = value(170),
        carLength = value(450),
        carWeight = value(1600),
        freightOption = sdkNull(),
        freightAvoidUTurn = sdkNull(),
        freightAvoidLaneCnt = sdkNull(),
        freightAvoidWaterProtection = sdkNull(),
        freightAvoidCityRestriction = sdkNull(),
        autonomousDrivingOption = value(true),
        autonomousUseAutonomousDrivingLink = value(false),
        autonomousOddId = value(7),
        preferredRouteOption = sdkNull(),
        preferredPredefinedOptionType = sdkNull(),
        preferredPredefinedOptionExtra = sdkNull(),
    )

    private fun configuration(
        projection: ActiveGuidanceRead<ActiveGuidanceRouteConfigurationProjection> = value(routeProjection()),
        useMultiRoute: ActiveGuidanceRead<Boolean> = value(false),
        priority: ActiveGuidanceRead<String> = value(KNRoutePriority.values().first().toString()),
        avoid: ActiveGuidanceRead<Int> = value(KNRouteAvoidOption.KNRouteAvoidOption_None.value),
    ) = ActiveGuidanceConfigurationObservation(projection, useMultiRoute, priority, avoid)

    private val goal = poi()
    private val location = ActiveGuidanceLocationObservation(
        rawPresent = true,
        matchedPresent = true,
        primaryRoutePresent = true,
        primaryKatecX = value(10.25),
        primaryKatecY = value(20.75),
        roadContextPresent = true,
    )

    private fun sdk(
        trip: Any?,
        route: Any? = Any(),
        rawRoutes: ActiveGuidanceRead<List<Any?>> = value(listOf(route)),
        target: ActiveGuidanceRead<ActiveGuidancePoiObservation> = value(goal),
        vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>> = value(emptyList()),
        passed: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>> = value(emptyList()),
        config: ActiveGuidanceConfigurationObservation = configuration(),
        remainingState: ActiveGuidanceReadState = ActiveGuidanceReadState.VALUE,
    ) = ActiveGuidanceSdkObservation(
        guidanceStateAvailable = true,
        tripPresent = trip != null,
        tripReadState = if (trip == null) ActiveGuidanceReadState.SDK_NULL else ActiveGuidanceReadState.VALUE,
        tripLocalReference = trip,
        goal = target,
        vias = vias,
        passedVias = passed,
        routePresent = route != null,
        routeLocalReference = route,
        rawRouteReferences = rawRoutes,
        routeKeyPresent = route != null,
        configuration = config,
        remainDist = ActiveGuidanceRemainingObservation(
            remainingState,
            if (remainingState == ActiveGuidanceReadState.VALUE) 1234 else null,
        ),
        remainTime = ActiveGuidanceRemainingObservation(
            remainingState,
            if (remainingState == ActiveGuidanceReadState.VALUE) 567 else null,
        ),
    )

    private data class Fixture(
        val state: ActiveGuidanceObservationState,
        val trip: Any,
        val route: Any,
    ) {
        fun read() = ActiveGuidanceSdkObservation(
            guidanceStateAvailable = true,
            tripPresent = true,
            tripReadState = ActiveGuidanceReadState.VALUE,
            tripLocalReference = trip,
            goal = ActiveGuidanceRead.value(
                ActiveGuidancePoiObservation(
                    ActiveGuidanceRead.value(100), ActiveGuidanceRead.value(200),
                    ActiveGuidanceRead.value("goal"), ActiveGuidanceRead.value("G"),
                    ActiveGuidanceRead.value(KNPOILinkFilterType.values().first().toString()),
                    ActiveGuidanceRead.value(KNPOIDestinationType.values().first().toString()),
                    ActiveGuidanceTargetExtensionState.SDK_NULL,
                ),
            ),
            vias = ActiveGuidanceRead.value(emptyList()),
            passedVias = ActiveGuidanceRead.value(emptyList()),
            routePresent = true,
            routeLocalReference = route,
            rawRouteReferences = ActiveGuidanceRead.value(listOf(route)),
            routeKeyPresent = true,
            configuration = testConfiguration(),
            remainDist = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.VALUE, 1234),
            remainTime = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.VALUE, 567),
        )
    }

    private fun activeState(
        liveClock: (() -> PlanningBoundaryClockSample)? = null,
    ): Fixture {
        val state = ActiveGuidanceObservationState("process-live", liveClock = liveClock)
        val trip = Any()
        val route = Any()
        val generation = state.beginLaunch(
            goal,
            emptyList(),
            ActiveGuidanceRequestedRouteOptions(
                KNRoutePriority.values().first().toString(),
                KNRouteAvoidOption.KNRouteAvoidOption_None.value,
            ),
        )
        assertTrue(state.bindPendingTrip(generation, trip))
        assertTrue(state.onGuidanceStarted(trip, value(goal), value(emptyList()), configuration()))
        state.onLocation(location)
        return Fixture(state, trip, route)
    }

    private fun assertNoFreshOrigin(f: Fixture) {
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            f.state.issueLivePlanningInputLease(1_000_000_000L, f::read).status,
        )
    }

    private fun delayedCopy(
        f: Fixture,
        bridge: ActiveGuidanceReadOnlyCallbackBridge,
        afterEntry: () -> Unit,
        throws: Boolean = false,
    ) {
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val failure = AtomicReference<Throwable?>()
        val outer = Thread {
            try {
                bridge.locationEvent({
                    entered.countDown()
                    check(release.await(5, TimeUnit.SECONDS))
                    if (throws) throw IllegalStateException("stale copy failure")
                    location.copy(primaryKatecX = value(99.0))
                }) { }
            } catch (error: Throwable) {
                failure.set(error)
            }
        }
        outer.start()
        try {
            assertTrue(entered.await(5, TimeUnit.SECONDS))
            afterEntry()
        } finally {
            release.countDown()
            outer.join(5_000)
        }
        assertFalse("copy thread did not finish", outer.isAlive)
        assertNull(failure.get())
        assertFalse(f.state.liveEventProcessingForTest())
    }

    @Test fun validLiveLineageIssuesAndPreflightsOnlyPrivateInputLease() {
        val f = activeState()
        val issued = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        assertEquals("LIVE_INPUT_LEASE_ISSUED", issued.status)
        assertTrue(issued.record?.noWaypoint?.admitted == true)
        assertFalse(issued.planningDispatch)
        assertFalse(issued.executionAuthorized)
        val preflight = f.state.preflightLivePlanningInputLease(
            issued.handle!!,
            issued.record!!,
            f::read,
        )
        assertEquals("LIVE_INPUT_LEASE_VALID_DIAGNOSTIC_ONLY", preflight.status)
        assertEquals("SAME_CONTEXT_UNPROVEN", preflight.record?.sameContext)
    }

    @Test fun rawRouteCardinalityAndNullMatrixFailsClosedWithoutFirstFallback() {
        val variants = listOf(
            sdkNull<List<Any?>>(),
            readError<List<Any?>>(),
            value(emptyList()),
            value(listOf(null)),
            value(listOf(Any(), Any())),
            value(listOf(Any(), null)),
        )
        variants.forEach { routes ->
            val f = activeState()
            val result = f.state.issueLivePlanningInputLease(1_000_000L) {
                sdk(f.trip, f.route, routes)
            }
            assertEquals("LIVE_INPUT_LEASE_REJECTED", result.status)
        }
        val f = activeState()
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            f.state.issueLivePlanningInputLease(1_000_000L) {
                sdk(f.trip, f.route, value(listOf(f.route, f.route)))
            }.status,
        )
    }

    @Test fun exactTripAndRouteReferencesMustStayIdenticalAcrossBothReads() {
        val f = activeState()
        var reads = 0
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            f.state.issueLivePlanningInputLease(1_000_000L) {
                reads += 1
                sdk(f.trip, if (reads == 1) f.route else Any())
            }.status,
        )
        val f2 = activeState()
        reads = 0
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            f2.state.issueLivePlanningInputLease(1_000_000L) {
                reads += 1
                sdk(if (reads == 1) f2.trip else Any(), f2.route)
            }.status,
        )
    }

    @Test fun nonBoundResidualOrReplacementTripNeverQualifies() {
        val f = activeState()
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            f.state.issueLivePlanningInputLease(1_000_000L) { sdk(Any(), f.route) }.status,
        )
        val stopped = activeState()
        stopped.state.onGuidanceEnded()
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            stopped.state.issueLivePlanningInputLease(1_000_000L, stopped::read).status,
        )
    }

    @Test fun destinationConfigurationAndOptionsMustMatchStartAndRemainComplete() {
        val variants: List<(Fixture) -> ActiveGuidanceSdkObservation> = listOf(
            { f -> sdk(f.trip, f.route, target = value(goal.copy(katecX = value(101)))) },
            { f -> sdk(f.trip, f.route, config = configuration(useMultiRoute = value(true))) },
            { f -> sdk(f.trip, f.route, config = configuration(useMultiRoute = readError())) },
            { f -> sdk(f.trip, f.route, config = configuration(priority = value("OTHER"))) },
            { f -> sdk(f.trip, f.route, config = configuration(priority = readError())) },
            { f -> sdk(f.trip, f.route, config = configuration(avoid = value(1))) },
            { f -> sdk(f.trip, f.route, config = configuration(avoid = value(-1))) },
            { f -> sdk(f.trip, f.route, config = configuration(projection = readError())) },
        )
        variants.forEach { read ->
            val f = activeState()
            assertEquals(
                "LIVE_INPUT_LEASE_REJECTED",
                f.state.issueLivePlanningInputLease(1_000_000L) { read(f) }.status,
            )
        }
    }

    @Test fun exactStopReadStateIsBoundAndNullToEmptyTransitionRejects() {
        val f = activeState()
        var reads = 0
        val result = f.state.issueLivePlanningInputLease(1_000_000L) {
            reads += 1
            sdk(
                f.trip,
                f.route,
                vias = if (reads == 1) sdkNull() else value(emptyList()),
            )
        }
        assertEquals("LIVE_INPUT_LEASE_REJECTED", result.status)

        val stopCases: List<Pair<
            ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
            ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
        >> = listOf(
            value(listOf(poi(1, 2))) to value(emptyList<ActiveGuidancePoiObservation>()),
            readError<List<ActiveGuidancePoiObservation>>() to
                value(emptyList<ActiveGuidancePoiObservation>()),
            value(emptyList<ActiveGuidancePoiObservation>()) to value(listOf(poi(1, 2))),
        )
        stopCases.forEach { (vias, passed) ->
            val x = activeState()
            assertEquals(
                "LIVE_INPUT_LEASE_REJECTED",
                x.state.issueLivePlanningInputLease(1_000_000L) {
                    sdk(x.trip, x.route, vias = vias, passed = passed)
                }.status,
            )
        }
    }

    @Test fun currentPrimaryRouteOriginIsRequiredAndRemainingValuesAreOptional() {
        val missing = activeState()
        missing.state.onProgress()
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            missing.state.issueLivePlanningInputLease(1_000_000L, missing::read).status,
        )
        val invalid = activeState()
        invalid.state.onLocation(location.copy(primaryKatecX = value(Double.NaN)))
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            invalid.state.issueLivePlanningInputLease(1_000_000L, invalid::read).status,
        )
        val optional = activeState()
        val issued = optional.state.issueLivePlanningInputLease(1_000_000_000L) {
            sdk(optional.trip, optional.route, remainingState = ActiveGuidanceReadState.READ_ERROR)
        }
        assertEquals("LIVE_INPUT_LEASE_ISSUED", issued.status)
        assertEquals(ActiveGuidanceReadState.READ_ERROR, issued.record?.activeRemaining?.distanceState)
    }

    @Test fun everyRelevantObserverEventPermanentlyInvalidatesOldLease() {
        val events: List<(ActiveGuidanceObservationState) -> Unit> = listOf(
            { it.onLocation(location) },
            { it.onProgress() },
            { it.onRouteEvent("ROUTE_CHECK_UNCHANGED") },
            { it.onRouteEvent("ROUTE_CHECK_ERROR") },
            { it.onRouteEvent("ROUTE_CHANGED") },
            { it.onRouteEvent("ROUTES_UPDATED") },
            { it.onRouteEvent("INDOOR_ROUTE_UPDATED") },
            { it.onRouteEvent("OUT_OF_ROUTE") },
            { it.onGuidanceEnded("GUIDANCE_STOP") },
            { it.onGuidanceEnded("APP_GUIDANCE_CANCEL") },
            { it.onLifecycleDiscontinuity("ACTIVITY_PAUSE") },
            { it.onLifecycleDiscontinuity("BACKGROUND_ENTER") },
            { it.onLifecycleDiscontinuity("ACTIVITY_DESTROY") },
            { it.onSdkReinitialized() },
            {
                it.beginLaunch(
                    goal,
                    emptyList(),
                    ActiveGuidanceRequestedRouteOptions(
                        KNRoutePriority.values().first().toString(),
                        KNRouteAvoidOption.KNRouteAvoidOption_None.value,
                    ),
                )
            },
        )
        events.forEach { event ->
            val f = activeState()
            val issued = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
            event(f.state)
            assertEquals(
                "LIVE_INPUT_LEASE_REJECTED",
                f.state.preflightLivePlanningInputLease(issued.handle!!, issued.record!!, f::read).status,
            )
        }
    }

    @Test fun eventEntryInvalidatesBeforeForwardingAndBlocksHalfwayAdmission() {
        val f = activeState()
        val issued = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(f.state)
        var forwarded = 0
        bridge.routeEvent("ROUTE_CHECK_UNCHANGED") {
            forwarded += 1
            bridge.progressEvent { forwarded += 1 }
            assertEquals(
                "LIVE_INPUT_LEASE_REJECTED",
                f.state.preflightLivePlanningInputLease(issued.handle!!, issued.record!!, f::read).status,
            )
            assertEquals(
                "EVENT_PROCESSING",
                f.state.issueLivePlanningInputLease(1_000_000L, f::read).reason,
            )
        }
        assertEquals(2, forwarded)
        assertFalse(f.state.liveEventProcessingForTest())
    }

    @Test fun locationCopyFailureStillForwardsOnceAndNeverRestoresOldLease() {
        val f = activeState()
        val issued = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(f.state)
        var forwarded = 0
        bridge.locationEvent(
            { throw IllegalStateException("private raw failure") },
            { forwarded += 1 },
        )
        assertEquals(1, forwarded)
        assertFalse(f.state.liveEventProcessingForTest())
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            f.state.preflightLivePlanningInputLease(issued.handle!!, issued.record!!, f::read).status,
        )
        assertNoFreshOrigin(f)
    }

    @Test fun failedCopyWithoutOldLeaseCannotReusePerfectCachedOrigin() {
        for (forwardThrows in listOf(false, true)) {
            val f = activeState()
            var forwards = 0
            try {
                ActiveGuidanceReadOnlyCallbackBridge(f.state).locationEvent(
                    { throw IllegalStateException("copy failed") },
                    {
                        forwards++
                        if (forwardThrows) throw IllegalStateException("forward failed")
                    },
                )
            } catch (_: IllegalStateException) {
                assertTrue(forwardThrows)
            }
            assertEquals(1, forwards)
            assertFalse(f.state.liveEventProcessingForTest())
            assertNoFreshOrigin(f)
        }
    }

    @Test fun locationCopyAndForwardReentryCannotIssueOrPreflight() {
        val f = activeState()
        val old = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        var forwards = 0
        val assertBlocked = {
            assertEquals(
                "EVENT_PROCESSING",
                f.state.issueLivePlanningInputLease(1_000_000_000L, f::read).reason,
            )
            assertEquals(
                "LIVE_INPUT_LEASE_REJECTED",
                f.state.preflightLivePlanningInputLease(old.handle!!, old.record!!, f::read).status,
            )
        }
        ActiveGuidanceReadOnlyCallbackBridge(f.state).locationEvent(
            { assertBlocked(); location },
            { forwards++; assertBlocked() },
        )
        assertEquals(1, forwards)
        assertFalse(f.state.liveEventProcessingForTest())
        assertEquals("LIVE_INPUT_LEASE_ISSUED", f.state.issueLivePlanningInputLease(1_000_000_000L, f::read).status)
    }

    @Test fun validEqualCoordinateRecoveryIssuesOnlyNewLease() {
        val f = activeState()
        val old = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(f.state)
        bridge.locationEvent({ throw IllegalStateException("copy") }) { }
        assertNoFreshOrigin(f)
        var forwards = 0
        bridge.locationEvent({ location }) { forwards++ }
        assertEquals(1, forwards)
        val renewed = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        assertEquals("LIVE_INPUT_LEASE_ISSUED", renewed.status)
        assertEquals(10.25, renewed.record!!.origin.sourceX, 0.0)
        assertEquals("LIVE_INPUT_LEASE_REJECTED", f.state.preflightLivePlanningInputLease(old.handle!!, old.record!!, f::read).status)
    }

    @Test fun nestedNewerLocationWinsOverDelayedOuterCopy() {
        val f = activeState()
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(f.state)
        delayedCopy(f, bridge, {
            bridge.locationEvent({ location.copy(primaryKatecX = value(42.0)) }) { }
            assertEquals("EVENT_PROCESSING", f.state.issueLivePlanningInputLease(1_000_000_000L, f::read).reason)
        })
        val renewed = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        assertEquals("LIVE_INPUT_LEASE_ISSUED", renewed.status)
        assertEquals(42.0, renewed.record!!.origin.sourceX, 0.0)
    }

    @Test fun nestedFailedLocationLeavesOriginAbsentDespiteOuterSuccess() {
        val f = activeState()
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(f.state)
        delayedCopy(f, bridge, {
            bridge.locationEvent({ throw IllegalStateException("inner failure") }) { }
        })
        assertNoFreshOrigin(f)
    }

    @Test fun delayedCopyCannotUndoRouteChecksOrProgress() {
        val events: List<(ActiveGuidanceReadOnlyCallbackBridge) -> Unit> = listOf(
            { it.routeEvent("ROUTE_CHANGED") { } },
            { it.routeEvent("ROUTE_CHECK_UNCHANGED") { } },
            { it.progressEvent { } },
        )
        for (event in events) {
            val f = activeState()
            val bridge = ActiveGuidanceReadOnlyCallbackBridge(f.state)
            delayedCopy(f, bridge, { event(bridge) })
            assertNoFreshOrigin(f)
        }
    }

    @Test fun delayedCopyCannotCrossLifecycleStopResetOrLaunch() {
        val events: List<(ActiveGuidanceObservationState) -> Unit> = listOf(
            { it.onLifecycleDiscontinuity("ACTIVITY_PAUSE") },
            { it.onGuidanceEnded() },
            { it.onSdkReinitialized() },
            {
                it.beginLaunch(
                    goal, emptyList(),
                    ActiveGuidanceRequestedRouteOptions(
                        KNRoutePriority.values().first().toString(),
                        KNRouteAvoidOption.KNRouteAvoidOption_None.value,
                    ),
                )
            },
        )
        for (event in events) {
            val f = activeState()
            delayedCopy(f, ActiveGuidanceReadOnlyCallbackBridge(f.state), { event(f.state) })
            assertNoFreshOrigin(f)
        }
    }

    @Test fun staleOuterFailureCannotClearNewerAcceptedLocation() {
        val f = activeState()
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(f.state)
        delayedCopy(f, bridge, {
            bridge.locationEvent({ location.copy(primaryKatecX = value(43.0)) }) { }
            // Outer is still processing, so no new lease is eligible yet.
            assertEquals("EVENT_PROCESSING", f.state.issueLivePlanningInputLease(1_000_000_000L, f::read).reason)
        }, throws = true)
        val issued = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        assertEquals("LIVE_INPUT_LEASE_ISSUED", issued.status)
        assertEquals(43.0, issued.record!!.origin.sourceX, 0.0)
        assertEquals("LIVE_INPUT_LEASE_VALID_DIAGNOSTIC_ONLY", f.state.preflightLivePlanningInputLease(issued.handle!!, issued.record!!, f::read).status)
    }

    @Test fun invalidCopiedOriginNeverRepublishesOldOrPartialCoordinates() {
        val variants = listOf(
            location.copy(primaryRoutePresent = false),
            location.copy(primaryKatecX = sdkNull()),
            location.copy(primaryKatecY = readError()),
            location.copy(primaryKatecX = value(Double.NaN)),
            location.copy(primaryKatecY = value(Double.POSITIVE_INFINITY)),
            location.copy(primaryKatecX = value(Int.MAX_VALUE.toDouble() + 1.0)),
        )
        for (bad in variants) {
            val f = activeState()
            ActiveGuidanceReadOnlyCallbackBridge(f.state).locationEvent({ bad }) { }
            assertNoFreshOrigin(f)
        }
    }

    @Test fun forwardingFailureAfterValidCopyDoesNotReviveOldLease() {
        val f = activeState()
        val old = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        var forwards = 0
        try {
            ActiveGuidanceReadOnlyCallbackBridge(f.state).locationEvent({ location }) {
                forwards++
                throw IllegalStateException("forward failed")
            }
        } catch (_: IllegalStateException) { }
        assertEquals(1, forwards)
        assertFalse(f.state.liveEventProcessingForTest())
        assertEquals("LIVE_INPUT_LEASE_REJECTED", f.state.preflightLivePlanningInputLease(old.handle!!, old.record!!, f::read).status)
        assertEquals("LIVE_INPUT_LEASE_ISSUED", f.state.issueLivePlanningInputLease(1_000_000_000L, f::read).status)
    }

    @Test fun locationEventTicketExhaustionCannotRepublishOriginOrLeaveGateOpen() {
        val f = activeState()
        f.state.seedLiveCountersForTest(eventGeneration = Long.MAX_VALUE - 1L)
        var forwards = 0
        ActiveGuidanceReadOnlyCallbackBridge(f.state).locationEvent({ location }) {
            forwards++
            assertTrue(f.state.liveEventProcessingForTest())
        }
        assertEquals(1, forwards)
        assertFalse(f.state.liveEventProcessingForTest())
        assertEquals("COUNTER_EXHAUSTED", f.state.issueLivePlanningInputLease(1_000_000_000L, f::read).reason)
    }

    @Test fun forwardFailureLeavesLeaseDeadAndClosesEventProcessing() {
        val f = activeState()
        val issued = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(f.state)
        try {
            bridge.progressEvent { throw IllegalStateException("forward failed") }
        } catch (_: IllegalStateException) {
        }
        assertFalse(f.state.liveEventProcessingForTest())
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            f.state.preflightLivePlanningInputLease(issued.handle!!, issued.record!!, f::read).status,
        )
    }

    @Test fun readFailureAndReentrantEventCannotPublishLease() {
        val f = activeState()
        var reads = 0
        val result = f.state.issueLivePlanningInputLease(1_000_000L) {
            reads += 1
            if (reads == 1) {
                f.state.onRouteEvent("ROUTE_CHANGED")
                throw IllegalStateException("getter failed")
            }
            f.read()
        }
        assertEquals("LIVE_INPUT_LEASE_REJECTED", result.status)
        assertNull(result.handle)

        val preflight = activeState()
        val issued = preflight.state.issueLivePlanningInputLease(1_000_000_000L, preflight::read)
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            preflight.state.preflightLivePlanningInputLease(
                issued.handle!!,
                issued.record!!,
            ) { throw IllegalStateException("getter private detail") }.status,
        )
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            preflight.state.preflightLivePlanningInputLease(
                issued.handle!!,
                issued.record!!,
                preflight::read,
            ).status,
        )
    }

    @Test fun finiteDeadlineHasNoGraceAndClockRollbackOrEpochChangeRetires() {
        fun stateWith(samples: List<PlanningBoundaryClockSample>): Pair<Fixture, ArrayDeque<PlanningBoundaryClockSample>> {
            val queue = ArrayDeque(samples)
            return activeState { queue.removeFirst() } to queue
        }
        val (before, _) = stateWith(
            listOf(
                PlanningBoundaryClockSample("clock", 10),
                PlanningBoundaryClockSample("clock", 11),
                PlanningBoundaryClockSample("clock", 19),
                PlanningBoundaryClockSample("clock", 19),
            ),
        )
        val ok = before.state.issueLivePlanningInputLease(10, before::read)
        assertEquals(
            "LIVE_INPUT_LEASE_VALID_DIAGNOSTIC_ONLY",
            before.state.preflightLivePlanningInputLease(ok.handle!!, ok.record!!, before::read).status,
        )

        listOf(
            listOf(
                PlanningBoundaryClockSample("clock", 10),
                PlanningBoundaryClockSample("clock", 20),
            ),
            listOf(
                PlanningBoundaryClockSample("clock", 10),
                PlanningBoundaryClockSample("other", 11),
            ),
            listOf(
                PlanningBoundaryClockSample("clock", 10),
                PlanningBoundaryClockSample("clock", 9),
            ),
        ).forEach { samples ->
            val (f, _) = stateWith(samples)
            assertEquals(
                "LIVE_INPUT_LEASE_REJECTED",
                f.state.issueLivePlanningInputLease(10, f::read).status,
            )
        }
    }

    @Test fun observerAndLeaseCounterExhaustionFailClosedWithoutWrap() {
        val f = activeState()
        f.state.seedLiveCountersForTest(leaseGeneration = Long.MAX_VALUE - 1L)
        assertEquals(
            "LEASE_GENERATION_EXHAUSTED",
            f.state.issueLivePlanningInputLease(1_000_000L, f::read).reason,
        )
        assertEquals(
            "COUNTER_EXHAUSTED",
            f.state.issueLivePlanningInputLease(1_000_000L, f::read).reason,
        )

        val event = activeState()
        event.state.seedLiveCountersForTest(eventGeneration = Long.MAX_VALUE - 1L)
        event.state.onLocation(location)
        assertEquals(
            "COUNTER_EXHAUSTED",
            event.state.issueLivePlanningInputLease(1_000_000L, event::read).reason,
        )

        val launch = ActiveGuidanceObservationState("process-exhausted")
        launch.seedLiveCountersForTest(launch = Long.MAX_VALUE - 1L)
        assertEquals(
            -1L,
            launch.beginLaunch(
                goal,
                emptyList(),
                ActiveGuidanceRequestedRouteOptions(
                    KNRoutePriority.values().first().toString(),
                    KNRouteAvoidOption.KNRouteAvoidOption_None.value,
                ),
            ),
        )
        assertEquals(
            "COUNTER_EXHAUSTED",
            launch.issueLivePlanningInputLease(1_000_000L) { sdk(Any(), Any()) }.reason,
        )
    }

    @Test fun newerLeasePermanentlySupersedesOldWithoutCrossTargeting() {
        val f = activeState()
        val a = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        val b = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        assertNotSame(a.record, b.record)
        assertTrue(b.record!!.generation > a.record!!.generation)
        assertEquals(
            "LIVE_INPUT_LEASE_REJECTED",
            f.state.preflightLivePlanningInputLease(a.handle!!, a.record!!, f::read).status,
        )
        assertEquals(
            "LIVE_INPUT_LEASE_VALID_DIAGNOSTIC_ONLY",
            f.state.preflightLivePlanningInputLease(b.handle!!, b.record!!, f::read).status,
        )
    }

    @Test fun diagnosticsExposeNoCoordinatesIdsReferencesTokensOrExceptionText() {
        val f = activeState()
        val issued = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        val text = issued.toSanitizedDiagnostic()
        assertTrue(text.contains("planning_dispatch=false"))
        assertTrue(text.contains("execution_authorized=false"))
        assertTrue(text.contains("atomicity=UNPROVEN"))
        assertTrue(text.contains("fuel_execution=OFF"))
        assertFalse(text.contains("10.25"))
        assertFalse(text.contains("goal"))
        assertFalse(text.contains(f.trip.toString()))
        assertFalse(text.contains(f.route.toString()))
    }

    private fun issueB(f: Fixture): Pair<LivePlanningInputResult, BFactoryMechanicsInputResult> {
        val parent = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        assertEquals("LIVE_INPUT_LEASE_ISSUED", parent.status)
        val b = f.state.issueBFactoryMechanicsInput(parent.handle!!, parent.record!!, f::read)
        assertEquals("B_FACTORY_INPUT_ISSUED", b.status)
        return parent to b
    }

    private fun checkB(f: Fixture, p: LivePlanningInputResult, b: BFactoryMechanicsInputResult) =
        f.state.preflightBFactoryMechanicsInput(
            b.handle!!, b.record!!, p.handle!!, p.record!!, f::read,
        )

    @Test fun bProfileFreezesExactSFreeInputsWithoutDispatch() {
        val f = activeState()
        val (p, b) = issueB(f)
        val record = b.record!!
        assertEquals("B_FACTORY_MECHANICS_INPUT_V1", record.profilePolicyVersion)
        assertEquals("SDK_REQUEST_MECHANICS_B_FACTORY_ONLY", record.scope)
        assertEquals(p.record!!.origin, record.origin)
        assertEquals(p.record!!.destination, record.destination)
        assertEquals(p.record!!.configuration, record.configuration)
        assertEquals(p.record!!.lineage, record.lineage)
        assertEquals(p.record!!.deadlineMonotonicNanos, record.deadlineMonotonicNanos)
        assertEquals(p.record!!.clockEpoch, record.clockEpoch)
        assertEquals(0, record.submittedViasCount)
        assertEquals("NULL", record.csIdPolicy)
        assertEquals("UNAPPLIED_PROVENANCE_ONLY", record.configurationApplication)
        assertEquals("B_ORIGIN_CONSTRUCTOR_RECIPE_V1", record.originConstructorRecipeVersion)
        assertFalse(b.planningDispatch)
        assertFalse(b.executionAuthorized)
        assertEquals("OFF", b.fuelExecution)
        assertEquals("B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY", checkB(f, p, b).status)
        val text = b.toSanitizedDiagnostic()
        assertFalse(text.contains("10.25"))
        assertFalse(text.contains("goal"))
        assertTrue(text.contains("currently_owned=false"))
    }

    @Test fun bProfileRequiresExactParentAndRetainedProfileIdentity() {
        val a = activeState()
        val (p, b) = issueB(a)
        val foreign = activeState()
        val (other, otherB) = issueB(foreign)
        assertEquals("B_FACTORY_INPUT_REJECTED", a.state.issueBFactoryMechanicsInput(other.handle!!, other.record!!, a::read).status)
        assertEquals("B_FACTORY_INPUT_REJECTED", a.state.issueBFactoryMechanicsInput(p.handle!!, p.record!!.copy(), a::read).status)
        assertEquals("B_FACTORY_INPUT_REJECTED", a.state.preflightBFactoryMechanicsInput(otherB.handle!!, b.record!!, p.handle!!, p.record!!, a::read).status)
        assertEquals("B_FACTORY_INPUT_REJECTED", a.state.preflightBFactoryMechanicsInput(b.handle!!, b.record!!.copy(), p.handle!!, p.record!!, a::read).status)
        assertEquals("B_FACTORY_INPUT_REJECTED", a.state.preflightBFactoryMechanicsInput(b.handle!!, b.record!!.copy(scope = "OTHER"), p.handle!!, p.record!!, a::read).status)
        assertEquals("B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY", checkB(a, p, b).status)
    }

    @Test fun bProfileEveryObserverEventRetiresEvenIfLocationOrRouteUnchanged() {
        val events: List<(ActiveGuidanceObservationState) -> Unit> = listOf(
            { it.onLocation(location) }, { it.onProgress() },
            { it.onRouteEvent("ROUTE_CHECK_UNCHANGED") },
            { it.onRouteEvent("ROUTE_CHANGED") },
            { it.onLifecycleDiscontinuity("ACTIVITY_PAUSE") },
            { it.onGuidanceEnded() }, { it.onSdkReinitialized() },
            { it.beginLaunch(goal, emptyList(), ActiveGuidanceRequestedRouteOptions(
                KNRoutePriority.values().first().toString(), KNRouteAvoidOption.KNRouteAvoidOption_None.value,
            )) },
        )
        events.forEach { event ->
            val f = activeState()
            val (p, b) = issueB(f)
            event(f.state)
            assertEquals("B_FACTORY_INPUT_REJECTED", checkB(f, p, b).status)
        }
    }

    @Test fun bProfileSupersessionAndNewParentNeverReviveOldHandles() {
        val f = activeState()
        val (p, old) = issueB(f)
        val newer = f.state.issueBFactoryMechanicsInput(p.handle!!, p.record!!, f::read)
        assertEquals("B_FACTORY_INPUT_ISSUED", newer.status)
        assertEquals("B_FACTORY_INPUT_REJECTED", checkB(f, p, old).status)
        assertEquals("B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY", checkB(f, p, newer).status)
        val renewed = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        assertEquals("B_FACTORY_INPUT_REJECTED", checkB(f, p, newer).status)
        assertEquals("B_FACTORY_INPUT_ISSUED", f.state.issueBFactoryMechanicsInput(renewed.handle!!, renewed.record!!, f::read).status)
    }

    @Test fun bProfileReentryAndEventSeamsNeverPublishStaleCandidate() {
        listOf("FIRST_CLOCK", "PARENT_PREFLIGHT", "INPUT_VALIDATION", "FINAL_CLOCK", "BEFORE_PUBLICATION").forEach { stage ->
            val f = activeState()
            val p = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
            val result = f.state.issueBFactoryMechanicsInput(p.handle!!, p.record!!, f::read) { seam ->
                if (seam == stage) {
                    assertEquals("B_FACTORY_INPUT_REJECTED", f.state.issueBFactoryMechanicsInput(p.handle!!, p.record!!, f::read).status)
                    f.state.onRouteEvent("ROUTE_CHECK_UNCHANGED")
                }
            }
            assertEquals("B_FACTORY_INPUT_REJECTED", result.status)
        }
    }

    @Test fun bProfilePreflightEventAndReadMismatchRetireOnlyCurrentAuthority() {
        val f = activeState()
        val (p, b) = issueB(f)
        val event = f.state.preflightBFactoryMechanicsInput(
            b.handle!!, b.record!!, p.handle!!, p.record!!, f::read,
        ) { if (it == "PARENT_PREFLIGHT") f.state.onProgress() }
        assertEquals("B_FACTORY_INPUT_REJECTED", event.status)
        assertEquals("B_FACTORY_INPUT_REJECTED", checkB(f, p, b).status)

        val changed = activeState()
        val (parent, profile) = issueB(changed)
        assertEquals("B_FACTORY_INPUT_REJECTED", changed.state.preflightBFactoryMechanicsInput(
            profile.handle!!, profile.record!!, parent.handle!!, parent.record!!,
            { sdk(changed.trip, changed.route, target = value(poi(999, 200))) },
        ).status)
        assertEquals("B_FACTORY_INPUT_REJECTED", checkB(changed, parent, profile).status)
    }

    @Test fun bProfileDeadlineIsInheritedWithoutGraceOrEpochSwap() {
        listOf(19L, 20L, 21L).forEach { last ->
            val now = longArrayOf(10L)
            val f = activeState { PlanningBoundaryClockSample("clock", now[0]++) }
            val p = f.state.issueLivePlanningInputLease(10, f::read)
            now[0] = last
            val result = f.state.issueBFactoryMechanicsInput(p.handle!!, p.record!!, f::read)
            assertEquals("B_FACTORY_INPUT_REJECTED", result.status)
        }
        val now = longArrayOf(10L)
        val f = activeState { PlanningBoundaryClockSample("clock", now[0]++) }
        val p = f.state.issueLivePlanningInputLease(10, f::read)
        val b = f.state.issueBFactoryMechanicsInput(p.handle!!, p.record!!, f::read)
        assertEquals("B_FACTORY_INPUT_ISSUED", b.status)
        now[0] = 20L
        assertEquals("B_FACTORY_INPUT_REJECTED", checkB(f, p, b).status)
        assertEquals("B_FACTORY_INPUT_REJECTED", checkB(f, p, b).status)
    }

    @Test fun bProfileCopiedScalarAndAllRecipeTamperingCannotPreflight() {
        val f = activeState()
        val (p, b) = issueB(f)
        val base = b.record!!
        val changed = listOf(
            base.copy(origin = base.origin.copy(sourceX = 55.0)),
            base.copy(origin = base.origin.copy(convertedX = 55)),
            base.copy(origin = base.origin.copy(policyVersion = "wrong")),
            base.copy(destination = base.destination.copy(projection = poi(55, 200))),
            base.copy(destination = base.destination.copy(policyVersion = "wrong")),
            base.copy(originConstructorRecipeVersion = "wrong"),
            base.copy(submittedViasCount = 1),
            base.copy(submittedViasPolicy = "wrong"),
            base.copy(csIdPolicy = "non-null"),
            base.copy(sdkVersion = "wrong"),
            base.copy(configuration = base.configuration.copy(routePriority = "wrong")),
            base.copy(configuration = base.configuration.copy(avoidOptions = 55)),
            base.copy(configuration = base.configuration.copy(useMultiRoute = true)),
            base.copy(configuration = base.configuration.copy(policyVersion = "wrong")),
            base.copy(configurationApplication = "APPLIED"),
            base.copy(noWaypoint = base.noWaypoint.copy(viasCount = 1)),
            base.copy(lineage = base.lineage.copy(locationSequence = -1)),
            base.copy(deadlineMonotonicNanos = Long.MAX_VALUE),
        )
        changed.forEach { forged ->
            assertEquals("B_FACTORY_INPUT_REJECTED", f.state.preflightBFactoryMechanicsInput(
                b.handle!!, forged, p.handle!!, p.record!!, f::read,
            ).status)
        }
        assertEquals("B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY", checkB(f, p, b).status)
    }

    @Test fun bProfileStopStateAndConfigChangesFailParentReadback() {
        val reads = listOf<Fixture.() -> ActiveGuidanceSdkObservation>(
            { sdk(trip, route, vias = sdkNull()) },
            { sdk(trip, route, passed = value(listOf(goal))) },
            { sdk(trip, route, vias = readError()) },
            { sdk(trip, route, config = configuration(priority = value("wrong"))) },
            { sdk(trip, route, config = configuration(avoid = value(55))) },
            { sdk(trip, route, config = configuration(useMultiRoute = value(true))) },
            { sdk(trip, route, target = value(poi(55, 200))) },
        )
        reads.forEach { changed ->
            val f = activeState()
            val (p, b) = issueB(f)
            assertEquals("B_FACTORY_INPUT_REJECTED", f.state.preflightBFactoryMechanicsInput(
                b.handle!!, b.record!!, p.handle!!, p.record!!, { f.changed() },
            ).status)
            assertEquals("B_FACTORY_INPUT_REJECTED", checkB(f, p, b).status)
        }
    }

    @Test fun bProfileNestedPreflightRejectedWhileOuterKeepsExclusiveAttempt() {
        val f = activeState()
        val (p, b) = issueB(f)
        val result = f.state.preflightBFactoryMechanicsInput(
            b.handle!!, b.record!!, p.handle!!, p.record!!, f::read,
        ) { stage ->
            if (stage == "INPUT_VALIDATION") {
                assertEquals("B_FACTORY_INPUT_REJECTED", checkB(f, p, b).status)
                assertEquals("B_FACTORY_INPUT_REJECTED", f.state.issueBFactoryMechanicsInput(
                    p.handle!!, p.record!!, f::read,
                ).status)
            }
        }
        assertEquals("B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY", result.status)
    }

    @Test fun bProfileStaleCatchCannotEraseReplacementParentOrProfile() {
        val f = activeState()
        val p = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
        var replacement: LivePlanningInputResult? = null
        val old = f.state.issueBFactoryMechanicsInput(p.handle!!, p.record!!, f::read) { stage ->
            if (stage == "BEFORE_PUBLICATION") {
                replacement = f.state.issueLivePlanningInputLease(1_000_000_000L, f::read)
                throw IllegalStateException("private old attempt failure")
            }
        }
        assertEquals("B_FACTORY_INPUT_REJECTED", old.status)
        val fresh = replacement!!
        assertEquals("LIVE_INPUT_LEASE_VALID_DIAGNOSTIC_ONLY", f.state.preflightLivePlanningInputLease(
            fresh.handle!!, fresh.record!!, f::read,
        ).status)
        val current = f.state.issueBFactoryMechanicsInput(fresh.handle!!, fresh.record!!, f::read)
        assertEquals("B_FACTORY_INPUT_ISSUED", current.status)
        assertEquals("B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY", checkB(f, fresh, current).status)
    }

    @Test fun bProfileRollbackEpochAndExistingCounterExhaustionFailClosed() {
        for (samples in listOf(
            listOf(PlanningBoundaryClockSample("clock", 10), PlanningBoundaryClockSample("clock", 11), PlanningBoundaryClockSample("clock", 9)),
            listOf(PlanningBoundaryClockSample("clock", 10), PlanningBoundaryClockSample("clock", 11), PlanningBoundaryClockSample("other", 12)),
        )) {
            val queue = ArrayDeque(samples)
            val f = activeState { queue.removeFirst() }
            val p = f.state.issueLivePlanningInputLease(100, f::read)
            assertEquals("B_FACTORY_INPUT_REJECTED", f.state.issueBFactoryMechanicsInput(
                p.handle!!, p.record!!, f::read,
            ).status)
        }
        val f = activeState()
        f.state.seedLiveCountersForTest(eventGeneration = Long.MAX_VALUE - 1L)
        val (p, b) = issueB(f)
        f.state.onProgress()
        assertEquals("B_FACTORY_INPUT_REJECTED", checkB(f, p, b).status)
    }

    companion object {
        private fun testConfiguration(): ActiveGuidanceConfigurationObservation {
            fun <T> value(value: T) = ActiveGuidanceRead.value(value)
            fun <T> nil() = ActiveGuidanceRead.sdkNull<T>()
            return ActiveGuidanceConfigurationObservation(
                routeConfiguration = value(
                    ActiveGuidanceRouteConfigurationProjection(
                        value(KNCarType.values().first().toString()),
                        value(KNCarFuel.values().first().toString()), value(true),
                        value(KNCarUsage.values().first().toString()),
                        value(180), value(170), value(450), value(1600),
                        nil(), nil(), nil(), nil(), nil(), value(true), value(false), value(7),
                        nil(), nil(), nil(),
                    ),
                ),
                useMultiRoute = value(false),
                routePriority = value(KNRoutePriority.values().first().toString()),
                routeAvoidOptions = value(KNRouteAvoidOption.KNRouteAvoidOption_None.value),
            )
        }
    }
}
