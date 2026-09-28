package com.rainbowphone89.asra.action

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActiveGuidanceSnapshotTest {
    private fun <T> value(value: T) = ActiveGuidanceRead.value(value)
    private fun <T> sdkNull() = ActiveGuidanceRead.sdkNull<T>()
    private fun <T> readError() = ActiveGuidanceRead.readError<T>()

    private fun poi(
        x: Int = 100,
        y: Int = 200,
        poiId: ActiveGuidanceRead<String> = value("goal"),
        rpFlag: ActiveGuidanceRead<String> = value("G"),
        linkFilter: ActiveGuidanceRead<String> = value("LINK"),
        destinationType: ActiveGuidanceRead<String> = value("DEST"),
        indoor: ActiveGuidanceTargetExtensionState = ActiveGuidanceTargetExtensionState.SDK_NULL,
    ) = ActiveGuidancePoiObservation(
        value(x), value(y), poiId, rpFlag, linkFilter, destinationType, indoor,
    )

    private fun routeProjection() = ActiveGuidanceRouteConfigurationProjection(
        carType = value("CAR"),
        fuel = value("GASOLINE"),
        useHipass = value(true),
        usage = value("NORMAL"),
        carWidth = value(180),
        carHeight = value(170),
        carLength = value(450),
        carWeight = value(1600),
        freightOption = value(true),
        freightAvoidUTurn = value(false),
        freightAvoidLaneCnt = value(2),
        freightAvoidWaterProtection = value(true),
        freightAvoidCityRestriction = value("NONE"),
        autonomousDrivingOption = value(true),
        autonomousUseAutonomousDrivingLink = value(false),
        autonomousOddId = value(7),
        preferredRouteOption = value(true),
        preferredPredefinedOptionType = value("DEFAULT"),
        preferredPredefinedOptionExtra = value(""),
    )

    private fun configuration(
        projection: ActiveGuidanceRead<ActiveGuidanceRouteConfigurationProjection> =
            value(routeProjection()),
        useMultiRoute: ActiveGuidanceRead<Boolean> = value(false),
        priority: ActiveGuidanceRead<String> = value("RECOMMEND"),
        avoid: ActiveGuidanceRead<Int> = value(0),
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
    private val trip = Any()
    private val route = Any()

    private fun sdk(
        tripPresent: Boolean = true,
        tripReference: Any? = trip,
        observedGoal: ActiveGuidanceRead<ActiveGuidancePoiObservation> = value(goal),
        vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>> = value(emptyList()),
        passed: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>> = value(emptyList()),
        routePresent: Boolean = true,
        routeReference: Any? = route,
        config: ActiveGuidanceConfigurationObservation = configuration(),
        remainDist: ActiveGuidanceRemainingObservation =
            ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.VALUE, 1234),
        remainTime: ActiveGuidanceRemainingObservation =
            ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.VALUE, 567),
    ) = ActiveGuidanceSdkObservation(
        guidanceStateAvailable = true,
        tripPresent = tripPresent,
        tripReadState = if (tripPresent) ActiveGuidanceReadState.VALUE else ActiveGuidanceReadState.SDK_NULL,
        tripLocalReference = if (tripPresent) tripReference else null,
        goal = if (tripPresent) observedGoal else sdkNull(),
        vias = vias,
        passedVias = passed,
        routePresent = routePresent,
        routeLocalReference = if (routePresent) routeReference else null,
        routeKeyPresent = routePresent,
        configuration = config,
        remainDist = remainDist,
        remainTime = remainTime,
    )

    private fun activeState(
        tripReference: Any = trip,
        launchGoal: ActiveGuidancePoiObservation = goal,
        stops: List<ActiveGuidancePoiObservation> = emptyList(),
        observedVias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>> = value(stops),
        startConfiguration: ActiveGuidanceConfigurationObservation = configuration(),
    ): ActiveGuidanceObservationState = ActiveGuidanceObservationState("process-a").apply {
        val generation = beginLaunch(
            launchGoal, stops, ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0),
        )
        assertTrue(bindPendingTrip(generation, tripReference))
        assertTrue(
            onGuidanceStarted(
                tripReference, value(launchGoal), observedVias, startConfiguration,
            ),
        )
        onLocation(location)
    }

    @Test fun linkFilterAndDestinationTypeArePartOfTargetIdentity() {
        listOf(
            goal.copy(linkFilterType = value("OTHER")),
            goal.copy(destinationType = value("OTHER")),
        ).forEach { changed ->
            val result = activeState().capture { sdk(observedGoal = value(changed)) }
            assertEquals("INVALIDATED_DESTINATION_CHANGED", result.status)
            assertNull(result.envelope)
        }
    }

    @Test fun nullableBlankAndNonBlankIdentifiersRemainDistinct() {
        listOf(sdkNull(), value(""), value("id")).forEach { id ->
            listOf(sdkNull(), value(""), value("rp")).forEach { rp ->
                val target = poi(poiId = id, rpFlag = rp)
                val result = activeState(launchGoal = target).capture {
                    sdk(observedGoal = value(target))
                }
                assertEquals("OBSERVATION_CAPTURED", result.status)
                assertEquals(id, result.envelope?.target?.poiId)
                assertEquals(rp, result.envelope?.target?.rpFlag)
            }
        }

        val unreadable = poi(poiId = readError())
        val blocked = activeState(launchGoal = unreadable).capture {
            sdk(observedGoal = value(unreadable))
        }
        assertEquals("PARTIAL_TARGET_ENVELOPE", blocked.status)
        assertFalse(blocked.targetProjectionComplete)
    }

    @Test fun unsupportedPresentTargetExtensionBlocksCompleteEnvelope() {
        val target = poi(indoor = ActiveGuidanceTargetExtensionState.VALUE_PRESENT_UNSUPPORTED)
        val result = activeState(launchGoal = target).capture {
            sdk(observedGoal = value(target))
        }
        assertEquals("PARTIAL_TARGET_ENVELOPE", result.status)
        assertEquals(
            ActiveGuidanceTargetExtensionState.VALUE_PRESENT_UNSUPPORTED,
            result.targetExtensionState,
        )
    }

    @Test fun envelopeCopiesMutableListsAndScalarValues() {
        val mutablePassed = mutableListOf<ActiveGuidancePoiObservation>()
        val result = activeState().capture { sdk(passed = value(mutablePassed)) }
        assertEquals("OBSERVATION_CAPTURED", result.status)
        mutablePassed += poi(x = 1, y = 2)
        assertEquals(0, result.envelope?.passedVias?.value?.size)
        assertEquals(180, result.envelope?.configuration?.routeConfiguration?.value?.carWidth?.value)
    }

    @Test fun explicitEmptyLaunchAcceptsOnlyReadableEmptyOrSdkNullStops() {
        val empty = emptyList<ActiveGuidancePoiObservation>()
        listOf(
            value(empty) to value(empty),
            sdkNull<List<ActiveGuidancePoiObservation>>() to
                sdkNull<List<ActiveGuidancePoiObservation>>(),
            sdkNull<List<ActiveGuidancePoiObservation>>() to value(empty),
        ).forEach { (vias, passed) ->
            val state = activeState(observedVias = vias)
            val result = state.capture { sdk(vias = vias, passed = passed) }
            assertEquals("OBSERVATION_CAPTURED", result.status)
            assertTrue(result.noWaypointBasisAdmitted)
        }
    }

    @Test fun nonemptyOrUnreadableStopObservationBlocksEnvelope() {
        val stop = poi(x = 1, y = 2)
        assertEquals(
            "INVALIDATED_WAYPOINT_CHANGED",
            activeState().capture { sdk(vias = value(listOf(stop))) }.status,
        )
        assertEquals(
            "INVALIDATED_WAYPOINT_CHANGED",
            activeState().capture { sdk(passed = value(listOf(stop))) }.status,
        )
        assertEquals(
            "PARTIAL_STOP_READ_FAILED",
            activeState(observedVias = readError()).capture { sdk(vias = readError()) }.status,
        )
        assertEquals(
            "PARTIAL_STOP_READ_FAILED",
            activeState().capture { sdk(passed = readError()) }.status,
        )
    }

    @Test fun everySupportedConfigurationFieldAndUseMultiRouteInvalidatesOnChange() {
        val base = routeProjection()
        val mutations: List<(ActiveGuidanceRouteConfigurationProjection) ->
            ActiveGuidanceRouteConfigurationProjection> = listOf(
            { it.copy(carType = value("OTHER")) },
            { it.copy(fuel = value("OTHER")) },
            { it.copy(useHipass = value(false)) },
            { it.copy(usage = value("OTHER")) },
            { it.copy(carWidth = value(181)) },
            { it.copy(carHeight = value(171)) },
            { it.copy(carLength = value(451)) },
            { it.copy(carWeight = value(1601)) },
            { it.copy(freightOption = sdkNull()) },
            { it.copy(freightAvoidUTurn = value(true)) },
            { it.copy(freightAvoidLaneCnt = value(3)) },
            { it.copy(freightAvoidWaterProtection = value(false)) },
            { it.copy(freightAvoidCityRestriction = value("OTHER")) },
            { it.copy(autonomousDrivingOption = sdkNull()) },
            { it.copy(autonomousUseAutonomousDrivingLink = value(true)) },
            { it.copy(autonomousOddId = value(8)) },
            { it.copy(preferredRouteOption = sdkNull()) },
            { it.copy(preferredPredefinedOptionType = value("OTHER")) },
            { it.copy(preferredPredefinedOptionExtra = value("other")) },
        )
        mutations.forEach { mutate ->
            assertEquals(
                "INVALIDATED_ROUTE_CONTEXT_CHANGED",
                activeState().capture {
                    sdk(config = configuration(projection = value(mutate(base))))
                }.status,
            )
        }
        assertEquals(
            "INVALIDATED_ROUTE_CONTEXT_CHANGED",
            activeState().capture {
                sdk(config = configuration(useMultiRoute = value(true)))
            }.status,
        )
        assertEquals(
            "INVALIDATED_ROUTE_CONTEXT_CHANGED",
            activeState().capture {
                sdk(config = configuration(priority = value("OTHER")))
            }.status,
        )
        assertEquals(
            "INVALIDATED_ROUTE_CONTEXT_CHANGED",
            activeState().capture {
                sdk(config = configuration(avoid = value(1)))
            }.status,
        )
    }

    @Test fun configurationReadStatesArePreservedAndMissingConfigurationBlocks() {
        val missing = configuration(projection = sdkNull())
        val result = activeState(startConfiguration = missing).capture { sdk(config = missing) }
        assertEquals("PARTIAL_CONFIGURATION_ENVELOPE", result.status)
        assertEquals(ActiveGuidanceReadState.SDK_NULL, result.routeConfigurationState)
        assertNull(result.envelope)

        val error = configuration(priority = readError())
        val errorResult = activeState(startConfiguration = error).capture { sdk(config = error) }
        assertEquals("PARTIAL_CONFIGURATION_ENVELOPE", errorResult.status)
        assertEquals(ActiveGuidanceReadState.READ_ERROR, errorResult.routePriorityState)
    }

    @Test fun fractionalFiniteOriginIsCopiedExactlyWithoutConversion() {
        val result = activeState().capture { sdk() }
        assertEquals("OBSERVATION_CAPTURED", result.status)
        assertEquals(10.25, result.envelope?.originKatecX)
        assertEquals(20.75, result.envelope?.originKatecY)
        assertEquals(
            ActiveGuidanceReadState.SDK_NULL,
            result.envelope?.requestedRouteOptions?.routeConfigurationArgumentState,
        )
        assertTrue(result.originFinite)
        assertTrue(
            result.envelope!!.captureFinishedMonotonicNanos >=
                result.envelope.captureStartedMonotonicNanos,
        )
    }

    @Test fun absentNanAndInfiniteOriginsAreRejected() {
        listOf(
            location.copy(
                primaryRoutePresent = false,
                primaryKatecX = sdkNull(),
                primaryKatecY = sdkNull(),
            ),
            location.copy(primaryKatecX = value(Double.NaN)),
            location.copy(primaryKatecY = value(Double.POSITIVE_INFINITY)),
            location.copy(primaryKatecX = readError()),
        ).forEach { bad ->
            val state = activeState()
            state.onLocation(bad)
            val result = state.capture { sdk() }
            assertTrue(result.status.startsWith("PARTIAL_PRIMARY_ROUTE_"))
            assertNull(result.envelope)
        }
    }

    @Test fun valueProjectionChangeInsideStableCounterBracketIsRejected() {
        val state = activeState()
        var reads = 0
        val result = state.capture {
            reads += 1
            sdk(
                observedGoal = value(
                    if (reads == 1) goal else goal.copy(linkFilterType = value("CHANGED")),
                ),
            )
        }
        assertEquals("INVALIDATED_DURING_CAPTURE", result.status)
        assertFalse(result.captureProjectionStable)
        assertTrue(result.captureBracketStable)
    }

    @Test fun counterChangeInsideCaptureRejectsStableBracket() {
        val state = activeState()
        val result = state.capture {
            state.onLocation(location.copy(primaryKatecX = value(11.0)))
            sdk()
        }
        assertEquals("INVALIDATED_DURING_CAPTURE", result.status)
        assertFalse(result.captureBracketStable)
    }

    @Test fun routeLocationAndProgressInvalidateThenPermitFreshEnvelope() {
        val state = activeState()
        assertEquals("OBSERVATION_CAPTURED", state.capture { sdk() }.status)
        val reroute = Any()
        state.onRouteEvent("ROUTES_UPDATED")
        state.onLocation(location)
        val refreshed = state.capture { sdk(routeReference = reroute) }
        assertEquals("OBSERVATION_CAPTURED", refreshed.status)
        assertTrue(refreshed.oldGenerationInvalidated)
        state.onProgress()
        assertEquals(
            "PARTIAL_PRIMARY_ROUTE_LOCATION_MISSING",
            state.capture { sdk(routeReference = reroute) }.status,
        )
    }

    @Test fun remainingDiagnosticsPreserveSuccessFailureAndNegativeUnavailability() {
        val success = activeState().capture { sdk() }
        assertEquals(1234, success.remainDist.value)
        assertEquals(567, success.remainTime.value)
        val failed = activeState().capture {
            sdk(
                remainDist = ActiveGuidanceRemainingObservation(
                    ActiveGuidanceReadState.READ_ERROR,
                    unavailableReason = "GETTER_ERROR",
                ),
                remainTime = ActiveGuidanceRemainingObservation(
                    ActiveGuidanceReadState.UNSUPPORTED,
                    unavailableReason = "NEGATIVE_VALUE",
                ),
            )
        }
        assertEquals("OBSERVATION_CAPTURED", failed.status)
        assertNull(failed.remainDist.value)
        assertNull(failed.remainTime.value)
    }

    @Test fun lifecycleStopResetSupersedingLaunchAndContradictionStayFailClosed() {
        listOf<(ActiveGuidanceObservationState) -> Unit>(
            { it.onLifecycleDiscontinuity("ACTIVITY_PAUSE") },
            { it.onGuidanceEnded("GUIDANCE_STOP") },
            { it.onSdkReinitialized() },
            {
                it.beginLaunch(
                    goal,
                    emptyList(),
                    ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0),
                )
            },
        ).forEach { invalidate ->
            val state = activeState()
            assertEquals("OBSERVATION_CAPTURED", state.capture { sdk() }.status)
            invalidate(state)
            state.onLocation(location)
            assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", state.capture { sdk() }.status)
            assertNull(state.capture { sdk() }.envelope)
        }
        val contradiction = activeState()
        assertEquals(
            "INVALIDATED_DESTINATION_CHANGED",
            contradiction.capture {
                sdk(observedGoal = value(goal.copy(katecX = value(999))))
            }.status,
        )
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", contradiction.capture { sdk() }.status)
    }

    @Test fun d088BackgroundReturnWithReadableSdkDataDoesNotRestoreAuthority() {
        val state = activeState()
        state.onLifecycleDiscontinuity("ACTIVITY_PAUSE")
        state.onLocation(location)
        val result = state.capture { sdk() }
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", result.status)
        assertEquals("LOST", result.continuityState)
        assertEquals("ACTIVITY_PAUSE", result.continuityReason)
        assertFalse(result.guidanceStartObserved)
        assertTrue(result.tripPresent)
        assertTrue(result.routePresent)
        assertNull(result.envelope)
    }

    @Test fun supersededCallbacksAndNewLegitimateLaunchPreserveGenerationBinding() {
        val state = ActiveGuidanceObservationState("process-a")
        val tripA = Any()
        val tripB = Any()
        val generationA = state.beginLaunch(
            goal, emptyList(), ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0),
        )
        assertTrue(state.bindPendingTrip(generationA, tripA))
        val generationB = state.beginLaunch(
            goal, emptyList(), ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0),
        )
        assertFalse(state.bindPendingTrip(generationA, tripA))
        assertFalse(state.onGuidanceStarted(tripA, value(goal), value(emptyList()), configuration()))
        assertTrue(state.bindPendingTrip(generationB, tripB))
        assertTrue(state.onGuidanceStarted(tripB, value(goal), sdkNull(), configuration()))
        state.onLocation(location)
        assertEquals(
            "OBSERVATION_CAPTURED",
            state.capture { sdk(tripReference = tripB, vias = sdkNull()) }.status,
        )
        assertTrue(generationB > generationA)
    }

    @Test fun outputIsSanitizedAndMakesEveryNonClaimExplicit() {
        val privateTarget = goal.copy(poiId = value("PRIVATE_TARGET_ID"))
        val text = activeState(launchGoal = privateTarget).capture {
            sdk(observedGoal = value(privateTarget))
        }.toDisplayText("1.12.8-hotfix02")
        assertTrue(text.startsWith("G6_ACTIVE_OBSERVATION_ENVELOPE"))
        assertTrue(text.contains("planning_dispatch=false"))
        assertTrue(text.contains("effective_context=UNKNOWN"))
        assertTrue(text.contains("heading_semantics=UNKNOWN"))
        assertTrue(text.contains("measurement_time_semantics=UNKNOWN"))
        assertTrue(text.contains("accuracy_semantics=UNKNOWN"))
        assertTrue(text.contains("atomicity=UNPROVEN"))
        assertTrue(text.contains("observer_mutation_calls=0"))
        assertTrue(text.contains("fuel_execution=OFF"))
        assertFalse(text.contains("10.25"))
        assertFalse(text.contains("PRIVATE_TARGET_ID"))
    }

    @Test fun appFlagOrReadableSdkStateCannotReplaceMatchingLaunchAndStart() {
        val state = ActiveGuidanceObservationState("process-a")
        state.beginLaunch(
            goal, emptyList(), ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0),
        )
        val result = state.capture { sdk() }
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", result.status)
        assertEquals("PENDING", result.continuityState)
    }

    @Test fun newProcessHasNewEpochAndNoInheritedBinding() {
        val first = activeState().capture { sdk() }
        val second = ActiveGuidanceObservationState("process-b").capture { sdk() }
        assertNotEquals(first.header.processEpoch, second.header.processEpoch)
        assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", second.status)
    }

    private fun pendingStartAtObservationCounter(counter: Long): Pair<ActiveGuidanceObservationState, Long> {
        val state = ActiveGuidanceObservationState("process-start-counter")
        val generation = state.beginLaunch(
            goal, emptyList(), ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0),
        )
        assertTrue(state.bindPendingTrip(generation, trip))
        state.seedLiveCountersForTest(observation = counter)
        return state to generation
    }

    @Test fun firstStartAssociationSurvivesLastAvailableObservationIncrement() {
        val (state, generation) = pendingStartAtObservationCounter(Long.MAX_VALUE - 3L)
        state.beginLiveEvent("GUIDANCE_START_ENTRY")
        try {
            assertTrue(state.liveEventProcessingForTest())
            assertTrue(state.onGuidanceStarted(
                trip, value(goal), value(emptyList()), configuration(),
            ))
            val result = state.capture { sdk() }
            assertEquals(Long.MAX_VALUE - 1L, result.header.observationGeneration)
            assertEquals("BOUND", result.continuityState)
            assertTrue(result.guidanceStartObserved)
            assertEquals(generation, result.boundGuidanceGeneration)
            assertNull(result.pendingLaunchGeneration)
            assertEquals("START_BOUND", result.launchBinding)
        } finally {
            state.endLiveEvent()
        }
        assertFalse(state.liveEventProcessingForTest())
    }

    @Test fun firstStartFinalObservationExhaustionCannotReportSuccess() {
        val (state, _) = pendingStartAtObservationCounter(Long.MAX_VALUE - 2L)
        state.beginLiveEvent("GUIDANCE_START_ENTRY")
        try {
            assertTrue(state.liveEventProcessingForTest())
            assertFalse(state.onGuidanceStarted(
                trip, value(goal), value(emptyList()), configuration(),
            ))
            val result = state.capture { sdk() }
            assertEquals(Long.MAX_VALUE - 1L, result.header.observationGeneration)
            assertEquals("LOST", result.continuityState)
            assertEquals("OBSERVER_COUNTER_EXHAUSTED", result.continuityReason)
            assertFalse(result.guidanceStartObserved)
            assertNull(result.boundGuidanceGeneration)
            assertNull(result.pendingLaunchGeneration)
            assertEquals("NONE", result.launchBinding)
            assertEquals("BLOCKED_NO_ACTIVE_GUIDANCE", result.status)
            assertNull(result.envelope)
        } finally {
            state.endLiveEvent()
        }
        assertFalse(state.liveEventProcessingForTest())
        assertEquals("COUNTER_EXHAUSTED",
            state.issueLivePlanningInputLease(1_000_000L) { sdk() }.reason)
    }

    @Test fun firstStartAlreadyTerminalObserverCounterRejectsAndBalancesEvent() {
        val (state, _) = pendingStartAtObservationCounter(Long.MAX_VALUE - 1L)
        state.beginLiveEvent("GUIDANCE_START_ENTRY")
        try {
            assertTrue(state.liveEventProcessingForTest())
            assertFalse(state.onGuidanceStarted(
                trip, value(goal), value(emptyList()), configuration(),
            ))
            val result = state.capture { sdk() }
            assertEquals("LOST", result.continuityState)
            assertEquals("OBSERVER_COUNTER_EXHAUSTED", result.continuityReason)
            assertFalse(result.guidanceStartObserved)
            assertNull(result.boundGuidanceGeneration)
        } finally {
            state.endLiveEvent()
        }
        assertFalse(state.liveEventProcessingForTest())
        assertEquals("COUNTER_EXHAUSTED",
            state.issueLivePlanningInputLease(1_000_000L) { sdk() }.reason)
    }

    @Test fun delegateForwardingAndZeroMutationArePreserved() {
        val state = activeState()
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(state)
        var forwarded = 0
        bridge.routeEvent("ROUTE_CHANGED") { forwarded += 1 }
        bridge.locationEvent({ location }) { forwarded += 1 }
        bridge.progressEvent { forwarded += 1 }
        assertEquals(3, forwarded)
        assertEquals(0, state.observerMutationCalls)
    }

    private data class EqualLookingTrip(val id: Int)

    private fun pendingOptions(
        options: ActiveGuidanceRequestedRouteOptions =
            ActiveGuidanceRequestedRouteOptions(
                "NOT_A_CANONICAL_KN_PRIORITY", 37, ActiveGuidanceReadState.UNSUPPORTED,
            ),
        tripReference: Any = Any(),
    ): Triple<ActiveGuidanceObservationState, Long, Any> {
        val state = ActiveGuidanceObservationState("pending-options")
        val generation = state.beginLaunch(goal, emptyList(), options)
        assertTrue(state.bindPendingTrip(generation, tripReference))
        return Triple(state, generation, tripReference)
    }

    @Test fun exactPendingSnapshotPreservesAllOriginalFieldsVerbatim() {
        val options = ActiveGuidanceRequestedRouteOptions(
            "NOT_A_CANONICAL_KN_PRIORITY", 37, ActiveGuidanceReadState.UNSUPPORTED,
        )
        val (state, generation, exactTrip) = pendingOptions(options)
        val snapshot = state.exactPendingRequestedRouteOptions(generation, exactTrip)
        assertEquals(options, snapshot)
        assertEquals("NOT_A_CANONICAL_KN_PRIORITY", snapshot?.routePriority)
        assertEquals(37, snapshot?.routeAvoidOptions)
        assertEquals(ActiveGuidanceReadState.UNSUPPORTED, snapshot?.routeConfigurationArgumentState)
        assertNotSame(options, snapshot)
    }

    @Test fun exactPendingReadsReturnDistinctEqualCopiesWithoutConsuming() {
        val (state, generation, exactTrip) = pendingOptions()
        val first = state.exactPendingRequestedRouteOptions(generation, exactTrip)
        val second = state.exactPendingRequestedRouteOptions(generation, exactTrip)
        assertEquals(first, second)
        assertNotSame(first, second)
        assertTrue(state.isCurrentPendingLaunch(generation, exactTrip))
    }

    @Test fun wrongGenerationIsDeniedWithoutInvalidatingExactPendingState() {
        val (state, generation, exactTrip) = pendingOptions()
        assertNull(state.exactPendingRequestedRouteOptions(generation + 1L, exactTrip))
        assertTrue(state.isCurrentPendingLaunch(generation, exactTrip))
        assertEquals(37, state.exactPendingRequestedRouteOptions(generation, exactTrip)?.routeAvoidOptions)
    }

    @Test fun valueEqualForeignTripIdentityIsDenied() {
        val tripA = EqualLookingTrip(7)
        val tripB = EqualLookingTrip(7)
        assertEquals(tripA, tripB)
        assertNotSame(tripA, tripB)
        val (state, generation, _) = pendingOptions(tripReference = tripA)
        assertNull(state.exactPendingRequestedRouteOptions(generation, tripB))
        assertEquals(37, state.exactPendingRequestedRouteOptions(generation, tripA)?.routeAvoidOptions)
    }

    @Test fun unboundTripSnapshotDenialDoesNotAlterLaterBinding() {
        val state = ActiveGuidanceObservationState("unbound-options")
        val generation = state.beginLaunch(
            goal, emptyList(), ActiveGuidanceRequestedRouteOptions("EXACT_PENDING_PRIORITY", 37),
        )
        val exactTrip = Any()
        assertNull(state.exactPendingRequestedRouteOptions(generation, exactTrip))
        assertTrue(state.bindPendingTrip(generation, exactTrip))
        assertEquals("EXACT_PENDING_PRIORITY",
            state.exactPendingRequestedRouteOptions(generation, exactTrip)?.routePriority)
    }

    @Test fun supersededLaunchCannotReviveOldPendingOptions() {
        val (state, generationA, tripA) = pendingOptions()
        assertEquals(37, state.exactPendingRequestedRouteOptions(generationA, tripA)?.routeAvoidOptions)
        val generationB = state.beginLaunch(
            goal, emptyList(), ActiveGuidanceRequestedRouteOptions("SECOND", 42),
        )
        assertNull(state.exactPendingRequestedRouteOptions(generationA, tripA))
        assertNull(state.exactPendingRequestedRouteOptions(generationB, Any()))
    }

    @Test fun failedAndLifecycleLostPendingLaunchesDenyOldSnapshot() {
        listOf<(ActiveGuidanceObservationState, Long) -> Unit>(
            { state, generation -> assertTrue(state.failPendingLaunch(generation)) },
            { state, _ -> state.onLifecycleDiscontinuity("ACTIVITY_PAUSE") },
            { state, _ -> state.onSdkReinitialized() },
        ).forEach { lose ->
            val (state, generation, exactTrip) = pendingOptions()
            assertEquals(37, state.exactPendingRequestedRouteOptions(generation, exactTrip)?.routeAvoidOptions)
            lose(state, generation)
            assertNull(state.exactPendingRequestedRouteOptions(generation, exactTrip))
        }
    }

    @Test fun boundGuidanceDoesNotExposePendingOptions() {
        val exactTrip = Any()
        val (state, generation, _) = pendingOptions(
            options = ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0),
            tripReference = exactTrip,
        )
        assertTrue(state.onGuidanceStarted(
            exactTrip, value(goal), value(emptyList()), configuration(),
        ))
        assertNull(state.exactPendingRequestedRouteOptions(generation, exactTrip))
    }

    @Test fun repeatedReadsDoNotMutatePendingOrObserverDiagnostics() {
        val (state, generation, exactTrip) = pendingOptions()
        val before = state.observerMutationCalls
        assertTrue(state.isCurrentPendingLaunch(generation, exactTrip))
        repeat(3) {
            assertEquals(37,
                state.exactPendingRequestedRouteOptions(generation, exactTrip)?.routeAvoidOptions)
        }
        assertTrue(state.isCurrentPendingLaunch(generation, exactTrip))
        assertEquals(before, state.observerMutationCalls)
        assertTrue(state.failPendingLaunch(generation))
    }

    @Test fun detachedSnapshotSurvivesSupersessionWithoutOldAuthority() {
        val (state, generation, exactTrip) = pendingOptions()
        val saved = state.exactPendingRequestedRouteOptions(generation, exactTrip)!!
        state.beginLaunch(goal, emptyList(), ActiveGuidanceRequestedRouteOptions("NEW", 1))
        assertNull(state.exactPendingRequestedRouteOptions(generation, exactTrip))
        assertEquals("NOT_A_CANONICAL_KN_PRIORITY", saved.routePriority)
        assertEquals(37, saved.routeAvoidOptions)
        assertEquals(ActiveGuidanceReadState.UNSUPPORTED, saved.routeConfigurationArgumentState)
    }
}
