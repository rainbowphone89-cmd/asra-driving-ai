package com.rainbowphone89.asra.action

import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineFakePlanningCoordinatorTest {
    private val fixture = PlanningRequestBoundaryTest()

    private data class Admitted(
        val rig: PlanningRequestBoundaryTest.Rig,
        val admission: PlanningBoundaryResult,
    )

    private data class CapturedCall(
        val invocation: FakePlanningInvocation,
        val completion: (FakePlanningResponse) -> FakeCallbackDisposition,
    )

    private class ScriptedExecutor(
        var behavior: (CapturedCall, Int) -> Unit = { _, _ -> },
    ) : OfflineFakePlanningExecutor {
        val calls = mutableListOf<CapturedCall>()
        var depth = 0
        var maximumDepth = 0

        override fun invoke(
            invocation: FakePlanningInvocation,
            completion: (FakePlanningResponse) -> FakeCallbackDisposition,
        ) {
            depth += 1
            maximumDepth = maxOf(maximumDepth, depth)
            val call = CapturedCall(invocation, completion)
            calls += call
            try {
                behavior(call, calls.lastIndex)
            } finally {
                depth -= 1
            }
        }
    }

    private fun admitted(
        budget: Long = 1_000L,
        observation: PlanningBoundaryObservation = fixture.observation(),
        validationSeam: PlanningBoundaryValidationSeam = PlanningBoundaryValidationSeam { _ -> },
    ): Admitted {
        val rig = fixture.rig(observation, validationSeam = validationSeam)
        val admission = rig.coordinator.admit(fixture.input(budget = budget))
        assertEquals("INPUT_ADMITTED", admission.status)
        return Admitted(rig, admission)
    }

    private fun goodResponse(invocation: FakePlanningInvocation): FakePlanningResponse =
        when (invocation.operation) {
            FakePlanningOperation.TRIP_CREATE -> FakeTripCreationResponse(
                FakeTripToken.issueForTest(),
                invocation.input,
            )
            FakePlanningOperation.ROUTE -> FakeRouteResponse(
                invocation.tripToken,
                listOf(matchingRoute(invocation)),
            )
        }

    private fun matchingRoute(invocation: FakePlanningInvocation) = FakeRouteMetadata(
        FakeRouteToken.issueForTest(),
        FakeRouteFieldState.VALUE,
        invocation.input.configuration.priority,
        FakeRouteFieldState.VALUE,
        invocation.input.configuration.avoidOptions,
    )

    private fun start(admitted: Admitted, executor: OfflineFakePlanningExecutor): FakePlanningResult =
        admitted.rig.coordinator.startOfflineFakePlanning(
            admitted.admission.handle!!,
            admitted.admission.record!!,
            executor,
        )

    private fun complete(executor: ScriptedExecutor, index: Int): FakeCallbackDisposition {
        val call = executor.calls[index]
        return call.completion(goodResponse(call.invocation))
    }

    private fun advanceToPending(admitted: Admitted, targetIndex: Int): ScriptedExecutor {
        val executor = ScriptedExecutor { call, index ->
            if (index < targetIndex) call.completion(goodResponse(call.invocation))
        }
        start(admitted, executor)
        assertEquals(targetIndex + 1, executor.calls.size)
        return executor
    }

    private fun runConcurrently(vararg actions: () -> Unit) {
        val ready = CountDownLatch(actions.size)
        val release = CountDownLatch(1)
        val failures = Collections.synchronizedList(mutableListOf<Throwable>())
        val threads = actions.map { action ->
            Thread {
                ready.countDown()
                try {
                    check(release.await(5, TimeUnit.SECONDS))
                    action()
                } catch (failure: Throwable) {
                    failures += failure
                }
            }
        }
        threads.forEach(Thread::start)
        assertTrue("workers did not become ready", ready.await(5, TimeUnit.SECONDS))
        release.countDown()
        threads.forEach { it.join(5_000L) }
        assertTrue("worker did not terminate", threads.none(Thread::isAlive))
        if (failures.isNotEmpty()) throw AssertionError("concurrent worker failed", failures.first())
    }

    private fun assertSingleStableFakeOwner(coordinator: PlanningRequestCoordinator) {
        val probe = coordinator.fakePlannerOwnershipProbeForTest()
        assertEquals(1, probe.constructionCount)
        assertTrue(probe.identityStable)
    }

    @Test fun concurrentStatusFirstAccessConstructsAndPublishesExactlyOneCoordinator() {
        val rig = fixture.rig()
        val results = Collections.synchronizedList(mutableListOf<FakePlanningResult>())
        runConcurrently(
            { results += rig.coordinator.offlineFakePlanningStatus() },
            { results += rig.coordinator.offlineFakePlanningStatus() },
        )
        assertEquals(listOf("IDLE", "IDLE"), results.map { it.status }.sorted())
        assertSingleStableFakeOwner(rig.coordinator)
    }

    @Test fun concurrentStartFirstAccessAdmitsExactlyOneRunOnOneCoordinator() {
        val admitted = admitted()
        val invocationCount = AtomicInteger()
        val executor = OfflineFakePlanningExecutor { _, _ -> invocationCount.incrementAndGet() }
        val results = Collections.synchronizedList(mutableListOf<FakePlanningResult>())
        runConcurrently(
            { results += start(admitted, executor) },
            { results += start(admitted, executor) },
        )
        assertEquals(1, results.count { it.status == "B_TRIP_CREATING" })
        assertEquals(1, results.count {
            it.status == "FAKE_START_REJECTED" && it.reason == "RUN_ALREADY_EXISTS"
        })
        assertEquals(1, invocationCount.get())
        assertSingleStableFakeOwner(admitted.rig.coordinator)
    }

    @Test fun mixedStartStatusFirstAccessCannotSplitRunState() {
        val admitted = admitted()
        val executor = ScriptedExecutor()
        val starts = Collections.synchronizedList(mutableListOf<FakePlanningResult>())
        val statuses = Collections.synchronizedList(mutableListOf<FakePlanningResult>())
        runConcurrently(
            { starts += start(admitted, executor) },
            { statuses += admitted.rig.coordinator.offlineFakePlanningStatus() },
        )
        assertEquals("B_TRIP_CREATING", starts.single().status)
        assertTrue(statuses.single().status in setOf("IDLE", "B_TRIP_CREATING"))
        assertEquals("B_TRIP_CREATING", admitted.rig.coordinator.offlineFakePlanningStatus().status)
        assertEquals(1, executor.calls.size)
        assertSingleStableFakeOwner(admitted.rig.coordinator)
    }

    @Test fun mixedStartTimeoutFirstAccessPreservesOneRunAndOneCoordinator() {
        val admitted = admitted()
        val executor = ScriptedExecutor()
        val starts = Collections.synchronizedList(mutableListOf<FakePlanningResult>())
        val timeouts = Collections.synchronizedList(mutableListOf<FakePlanningResult>())
        runConcurrently(
            { starts += start(admitted, executor) },
            {
                timeouts += admitted.rig.coordinator.timeoutOfflineFakePlanning(
                    admitted.admission.handle!!,
                    admitted.admission.record!!,
                )
            },
        )
        assertEquals("B_TRIP_CREATING", starts.single().status)
        assertTrue(timeouts.single().status in setOf("TIMEOUT_DROPPED_STALE", "B_TRIP_CREATING"))
        assertEquals("B_TRIP_CREATING", admitted.rig.coordinator.offlineFakePlanningStatus().status)
        assertEquals(1, executor.calls.size)
        assertSingleStableFakeOwner(admitted.rig.coordinator)
    }

    @Test fun invalidationRacingFirstUseCannotPublishOrReviveASecondCoordinator() {
        val admitted = admitted()
        val executor = ScriptedExecutor()
        val starts = Collections.synchronizedList(mutableListOf<FakePlanningResult>())
        runConcurrently(
            { starts += start(admitted, executor) },
            { admitted.rig.coordinator.invalidate(PlanningRequestInvalidationEvent.ANY_LOCATION_UPDATE) },
        )
        assertTrue(starts.single().status in setOf("B_TRIP_CREATING", "FAKE_START_REJECTED"))
        assertEquals("INVALIDATED_ANY_LOCATION_UPDATE", admitted.rig.coordinator.status())
        assertEquals(
            "PREFLIGHT_REJECTED",
            admitted.rig.coordinator.preflight(
                admitted.admission.handle!!,
                admitted.admission.record!!,
            ).status,
        )
        assertSingleStableFakeOwner(admitted.rig.coordinator)
    }

    @Test fun supersessionRetainsCoordinatorIdentityAndDropsOldCallback() {
        val admitted = admitted()
        val executor = ScriptedExecutor()
        start(admitted, executor)
        val old = executor.calls.single()
        assertSingleStableFakeOwner(admitted.rig.coordinator)
        val replacement = admitted.rig.coordinator.admit(fixture.input())
        assertEquals("INPUT_ADMITTED", replacement.status)
        assertEquals(FakeCallbackDisposition.DROPPED_DUPLICATE, old.completion(goodResponse(old.invocation)))
        val nextExecutor = ScriptedExecutor()
        assertEquals(
            "B_TRIP_CREATING",
            admitted.rig.coordinator.startOfflineFakePlanning(
                replacement.handle!!,
                replacement.record!!,
                nextExecutor,
            ).status,
        )
        assertSingleStableFakeOwner(admitted.rig.coordinator)
    }

    @Test fun nonceSequenceContinuesAcrossRetirementWithoutCoordinatorReset() {
        val admitted = admitted()
        admitted.rig.coordinator.seedFakeOperationNonceForTest(Long.MAX_VALUE - 3L)
        val firstExecutor = ScriptedExecutor()
        assertEquals("B_TRIP_CREATING", start(admitted, firstExecutor).status)
        val replacement = admitted.rig.coordinator.admit(fixture.input())
        assertEquals("INPUT_ADMITTED", replacement.status)
        val secondExecutor = ScriptedExecutor { call, _ ->
            call.completion(goodResponse(call.invocation))
        }
        val result = admitted.rig.coordinator.startOfflineFakePlanning(
            replacement.handle!!,
            replacement.record!!,
            secondExecutor,
        )
        assertEquals("FAILED_OPERATION_NONCE_EXHAUSTED", result.status)
        assertEquals(1, secondExecutor.calls.size)
        assertSingleStableFakeOwner(admitted.rig.coordinator)
    }

    @Test fun invalidationFailureTimeoutAndRetirementNeverReplaceTheCoordinator() {
        val admitted = admitted()
        start(admitted, ScriptedExecutor())
        admitted.rig.coordinator.invalidate(PlanningRequestInvalidationEvent.ROUTE_CHECK)
        assertSingleStableFakeOwner(admitted.rig.coordinator)

        val failed = admitted.rig.coordinator.admit(fixture.input())
        val throwing = OfflineFakePlanningExecutor { _, _ -> error("expected") }
        assertEquals(
            "FAILED_INVOCATION_EXCEPTION",
            admitted.rig.coordinator.startOfflineFakePlanning(
                failed.handle!!,
                failed.record!!,
                throwing,
            ).status,
        )
        assertSingleStableFakeOwner(admitted.rig.coordinator)

        val timed = admitted.rig.coordinator.admit(fixture.input())
        admitted.rig.coordinator.startOfflineFakePlanning(
            timed.handle!!,
            timed.record!!,
            ScriptedExecutor(),
        )
        admitted.rig.clock.now = timed.record!!.deadlineMonotonicNanos
        assertEquals(
            "INVALIDATED_DEADLINE_EXPIRED",
            admitted.rig.coordinator.timeoutOfflineFakePlanning(timed.handle!!, timed.record!!).status,
        )
        assertSingleStableFakeOwner(admitted.rig.coordinator)

        val pending = admitted.rig.coordinator.admit(fixture.input())
        admitted.rig.coordinator.startOfflineFakePlanning(
            pending.handle!!,
            pending.record!!,
            ScriptedExecutor(),
        )
        assertEquals("INPUT_ADMITTED", admitted.rig.coordinator.admit(fixture.input()).status)
        assertSingleStableFakeOwner(admitted.rig.coordinator)
    }

    @Test fun synchronousCallbacksAreBufferedAfterAuthorityAndDrivenWithoutRecursion() {
        val admitted = admitted()
        val executor = ScriptedExecutor { call, _ ->
            assertEquals(FakeCallbackDisposition.RESERVED, call.completion(goodResponse(call.invocation)))
        }
        val result = start(admitted, executor)
        assertEquals("PAIR_MECHANICS_COMPLETE", result.status)
        assertEquals(1, executor.maximumDepth)
        assertEquals(
            listOf(
                FakePlanningSide.B to FakePlanningOperation.TRIP_CREATE,
                FakePlanningSide.B to FakePlanningOperation.ROUTE,
                FakePlanningSide.V to FakePlanningOperation.TRIP_CREATE,
                FakePlanningSide.V to FakePlanningOperation.ROUTE,
            ),
            executor.calls.map { it.invocation.side to it.invocation.operation },
        )
        assertTrue(result.bLifecycleComplete)
        assertTrue(result.vLifecycleComplete)
        assertTrue(result.uniqueOptionMatchComplete)
        assertTrue(result.callbackCorrelationComplete)
    }

    @Test fun asynchronousLifecycleIsStrictlySequentialAndBThenV() {
        val admitted = admitted()
        val executor = ScriptedExecutor()
        assertEquals("B_TRIP_CREATING", start(admitted, executor).status)
        assertEquals(1, executor.calls.size)
        repeat(4) { index ->
            assertEquals(FakeCallbackDisposition.ACCEPTED, complete(executor, index))
            if (index < 3) assertEquals(index + 2, executor.calls.size)
        }
        val result = admitted.rig.coordinator.offlineFakePlanningStatus()
        assertEquals("PAIR_MECHANICS_COMPLETE", result.status)
        val bShape = executor.calls[0].invocation.input
        val vShape = executor.calls[2].invocation.input
        assertTrue(bShape.stops.isEmpty())
        assertEquals(1, vShape.stops.size)
        assertEquals(admitted.admission.record!!.station.katecX, vShape.stops.single().katecX)
        assertEquals(bShape.destination, vShape.destination)
        assertEquals(bShape.configuration, vShape.configuration)
        assertFalse(result.planningDispatch)
        assertFalse(result.executionAuthorized)
        assertEquals("OFF", result.fuelExecution)
    }

    @Test fun duplicateCallbacksAreDroppedBeforeAnyFurtherInterpretation() {
        val admitted = admitted()
        val executor = ScriptedExecutor()
        start(admitted, executor)
        val first = executor.calls.single()
        val valid = goodResponse(first.invocation)
        assertEquals(FakeCallbackDisposition.ACCEPTED, first.completion(valid))
        assertEquals(FakeCallbackDisposition.DROPPED_DUPLICATE, first.completion(valid))
        complete(executor, 1)
        complete(executor, 2)
        complete(executor, 3)
        assertEquals(FakeCallbackDisposition.DROPPED_DUPLICATE, first.completion(
            FakeTripCreationResponse(null, null, error = true),
        ))
        assertEquals("PAIR_MECHANICS_COMPLETE", admitted.rig.coordinator.offlineFakePlanningStatus().status)
    }

    @Test fun wrongPrivateOwnerRecordAndExistingRunCannotStart() {
        val one = admitted()
        val two = admitted()
        val executor = ScriptedExecutor()
        val wrongOwner = one.rig.coordinator.startOfflineFakePlanning(
            two.admission.handle!!,
            one.admission.record!!,
            executor,
        )
        assertEquals("FAKE_START_REJECTED", wrongOwner.status)
        assertEquals("NOT_CURRENT_PRIVATE_REQUEST", wrongOwner.reason)
        assertEquals("B_TRIP_CREATING", start(one, executor).status)
        val again = start(one, ScriptedExecutor())
        assertEquals("FAKE_START_REJECTED", again.status)
        assertEquals("RUN_ALREADY_EXISTS", again.reason)
    }

    @Test fun invocationThrowBeforeCallbackFailsExactlyTheCurrentOperationAtEveryStage() {
        repeat(4) { target ->
            val admitted = admitted()
            val executor = ScriptedExecutor { call, index ->
                if (index < target) call.completion(goodResponse(call.invocation))
                else throw IllegalStateException("secret invocation detail")
            }
            val result = start(admitted, executor)
            assertEquals("FAILED_INVOCATION_EXCEPTION", result.status)
            assertEquals("INVOCATION_EXCEPTION", result.reason)
            assertEquals("FAILED_INVOCATION_EXCEPTION", admitted.rig.coordinator.status())
            assertFalse(result.toSanitizedDiagnostic().contains("secret"))
        }
    }

    @Test fun callbackThenThrowFailsOnceWithoutAdvancingAtEveryStage() {
        repeat(4) { target ->
            val admitted = admitted()
            val executor = ScriptedExecutor { call, index ->
                if (index < target) {
                    call.completion(goodResponse(call.invocation))
                } else {
                    assertEquals(
                        FakeCallbackDisposition.RESERVED,
                        call.completion(goodResponse(call.invocation)),
                    )
                    throw IllegalStateException("post callback")
                }
            }
            val result = start(admitted, executor)
            assertEquals("FAILED_INVOCATION_EXCEPTION", result.status)
            assertEquals(target + 1, executor.calls.size)
        }
    }

    @Test fun callbackValidationExceptionsFailClosedAtEveryStage() {
        listOf(
            "B_TRIP_CREATE_CALLBACK",
            "B_PREPARATION_READBACK",
            "B_ROUTE_CALLBACK",
            "V_TRIP_CREATE_CALLBACK",
            "V_PREPARATION_READBACK",
            "V_ROUTE_CALLBACK",
        ).forEach { targetStage ->
            val admitted = admitted()
            val executor = ScriptedExecutor { call, _ ->
                call.completion(goodResponse(call.invocation))
            }
            val result = admitted.rig.coordinator.startOfflineFakePlanning(
                admitted.admission.handle!!,
                admitted.admission.record!!,
                executor,
                FakePlanningValidationSeam { stage ->
                    if (stage == targetStage) throw IllegalArgumentException("private detail")
                },
            )
            assertEquals("FAILED_CALLBACK_EXCEPTION", result.status)
            assertFalse(result.toSanitizedDiagnostic().contains("private detail"))
        }
    }

    @Test fun everyInvalidationEventPermanentlyRetiresAPendingOperation() {
        PlanningRequestInvalidationEvent.values().forEach { event ->
            val admitted = admitted()
            val executor = ScriptedExecutor()
            start(admitted, executor)
            val old = executor.calls.single()
            admitted.rig.coordinator.invalidate(event)
            assertEquals("INVALIDATED_${event.name}", admitted.rig.coordinator.offlineFakePlanningStatus().status)
            assertEquals(FakeCallbackDisposition.DROPPED_DUPLICATE, old.completion(goodResponse(old.invocation)))
            assertEquals("INVALIDATED_${event.name}", admitted.rig.coordinator.status())
        }
    }

    @Test fun locationAndUnchangedRouteChecksInvalidateAtAllFourWaitStates() {
        listOf(
            PlanningRequestInvalidationEvent.ANY_LOCATION_UPDATE,
            PlanningRequestInvalidationEvent.ROUTE_CHECK,
        ).forEach { event ->
            repeat(4) { target ->
                val admitted = admitted()
                val executor = advanceToPending(admitted, target)
                admitted.rig.coordinator.invalidate(event)
                assertEquals("INVALIDATED_${event.name}", admitted.rig.coordinator.offlineFakePlanningStatus().status)
                val old = executor.calls[target]
                assertEquals(FakeCallbackDisposition.DROPPED_DUPLICATE, old.completion(goodResponse(old.invocation)))
            }
        }
    }

    @Test fun supersessionAtEveryWaitStateMakesOldCallbacksAndTimeoutsHarmless() {
        repeat(4) { target ->
            val admitted = admitted()
            val executor = advanceToPending(admitted, target)
            val oldCall = executor.calls[target]
            val replacement = admitted.rig.coordinator.admit(fixture.input())
            assertEquals("INPUT_ADMITTED", replacement.status)
            assertEquals(FakeCallbackDisposition.DROPPED_DUPLICATE, oldCall.completion(goodResponse(oldCall.invocation)))
            assertEquals(
                "TIMEOUT_DROPPED_STALE",
                admitted.rig.coordinator.timeoutOfflineFakePlanning(
                    admitted.admission.handle!!,
                    admitted.admission.record!!,
                ).status,
            )
            val replacementExecutor = ScriptedExecutor { call, _ ->
                call.completion(goodResponse(call.invocation))
            }
            val result = admitted.rig.coordinator.startOfflineFakePlanning(
                replacement.handle!!,
                replacement.record!!,
                replacementExecutor,
            )
            assertEquals("PAIR_MECHANICS_COMPLETE", result.status)
        }
    }

    @Test fun deadlineBeforeExactAfterAndDelayedTimeoutUseTheSingleD101Deadline() {
        listOf(109L, 110L, 111L).forEach { now ->
            val admitted = admitted(budget = 10L)
            val executor = ScriptedExecutor()
            start(admitted, executor)
            admitted.rig.clock.now = now
            val result = admitted.rig.coordinator.timeoutOfflineFakePlanning(
                admitted.admission.handle!!,
                admitted.admission.record!!,
            )
            if (now < 110L) {
                assertEquals("B_TRIP_CREATING", result.status)
            } else {
                assertEquals("INVALIDATED_DEADLINE_EXPIRED", result.status)
                val late = executor.calls.single()
                assertEquals(
                    FakeCallbackDisposition.DROPPED_DUPLICATE,
                    late.completion(goodResponse(late.invocation)),
                )
            }
        }
        val backward = admitted()
        start(backward, ScriptedExecutor())
        backward.rig.clock.now = 99L
        assertEquals(
            "INVALIDATED_CLOCK_EPOCH_DISCONTINUITY",
            backward.rig.coordinator.timeoutOfflineFakePlanning(
                backward.admission.handle!!,
                backward.admission.record!!,
            ).status,
        )
        val epoch = admitted()
        start(epoch, ScriptedExecutor())
        epoch.rig.clock.epoch = "OTHER"
        assertEquals(
            "INVALIDATED_CLOCK_EPOCH_DISCONTINUITY",
            epoch.rig.coordinator.timeoutOfflineFakePlanning(
                epoch.admission.handle!!,
                epoch.admission.record!!,
            ).status,
        )
    }

    @Test fun reentrantStartIsRejectedWhileTheInstalledOperationRemainsAuthoritative() {
        val admitted = admitted()
        val nested = mutableListOf<FakePlanningResult>()
        val executor = ScriptedExecutor { _, _ ->
            nested += admitted.rig.coordinator.startOfflineFakePlanning(
                admitted.admission.handle!!,
                admitted.admission.record!!,
                ScriptedExecutor(),
            )
        }
        val result = start(admitted, executor)
        assertEquals("B_TRIP_CREATING", result.status)
        assertEquals("FAKE_START_REJECTED", nested.single().status)
        assertEquals("OPERATION_IN_FLIGHT", nested.single().reason)
    }

    @Test fun reentrantAdmissionAndInvalidationRetireOnlyTheOldRun() {
        val admitted = admitted()
        var replacement: PlanningBoundaryResult? = null
        val executor = ScriptedExecutor { call, _ ->
            replacement = admitted.rig.coordinator.admit(fixture.input())
            assertEquals(
                FakeCallbackDisposition.DROPPED_DUPLICATE,
                call.completion(goodResponse(call.invocation)),
            )
            throw IllegalStateException("old invocation must not poison replacement")
        }
        assertEquals("INVALIDATED_NEWER_REQUEST", start(admitted, executor).status)
        assertEquals("INPUT_ADMITTED", replacement!!.status)

        val invalidated = admitted()
        val invalidatingExecutor = ScriptedExecutor { call, _ ->
            invalidated.rig.coordinator.invalidate(PlanningRequestInvalidationEvent.ANY_LOCATION_UPDATE)
            assertEquals(
                FakeCallbackDisposition.DROPPED_DUPLICATE,
                call.completion(goodResponse(call.invocation)),
            )
        }
        val invalidatedResult = start(invalidated, invalidatingExecutor)
        assertEquals("INVALIDATED_ANY_LOCATION_UPDATE", invalidatedResult.status)
    }

    @Test fun reentrantPreflightDoesNotReplaceThePendingOperation() {
        val admitted = admitted()
        val nested = mutableListOf<PlanningBoundaryResult>()
        val executor = ScriptedExecutor { _, _ ->
            nested += admitted.rig.coordinator.preflight(
                admitted.admission.handle!!,
                admitted.admission.record!!,
            )
        }
        assertEquals("B_TRIP_CREATING", start(admitted, executor).status)
        assertEquals("PREFLIGHT_VALID_DIAGNOSTIC_ONLY", nested.single().status)
        assertEquals(1, executor.calls.size)
    }

    @Test fun everyCallbackSeamRevalidatesAfterReentrantOperationsAtAllFourStages() {
        val stages = listOf(
            "B_TRIP_CREATE_CALLBACK",
            "B_ROUTE_CALLBACK",
            "V_TRIP_CREATE_CALLBACK",
            "V_ROUTE_CALLBACK",
        )
        repeat(4) { target ->
            var nestedStart: FakePlanningResult? = null
            var nestedPreflight: PlanningBoundaryResult? = null
            val fresh = admitted()
            val seamExecutor = ScriptedExecutor()
            fresh.rig.coordinator.startOfflineFakePlanning(
                fresh.admission.handle!!,
                fresh.admission.record!!,
                seamExecutor,
                FakePlanningValidationSeam { stage ->
                    if (stage != stages[target]) return@FakePlanningValidationSeam
                    nestedStart = fresh.rig.coordinator.startOfflineFakePlanning(
                        fresh.admission.handle!!,
                        fresh.admission.record!!,
                        ScriptedExecutor(),
                    )
                    nestedPreflight = fresh.rig.coordinator.preflight(
                        fresh.admission.handle!!,
                        fresh.admission.record!!,
                    )
                    fresh.rig.coordinator.invalidate(PlanningRequestInvalidationEvent.ANY_LOCATION_UPDATE)
                },
            )
            repeat(target) { complete(seamExecutor, it) }
            val call = seamExecutor.calls[target]
            assertEquals(FakeCallbackDisposition.FAILED_CURRENT, call.completion(goodResponse(call.invocation)))
            assertEquals("FAKE_START_REJECTED", nestedStart!!.status)
            assertEquals("OPERATION_IN_FLIGHT", nestedStart!!.reason)
            assertEquals("PREFLIGHT_VALID_DIAGNOSTIC_ONLY", nestedPreflight!!.status)
            assertEquals(
                "INVALIDATED_ANY_LOCATION_UPDATE",
                fresh.rig.coordinator.offlineFakePlanningStatus().status,
            )
            assertEquals(FakeCallbackDisposition.DROPPED_DUPLICATE, call.completion(goodResponse(call.invocation)))
            assertEquals(target + 1, seamExecutor.calls.size)
        }
    }

    @Test fun firstBadCallbackIsTerminalAndLaterGoodPayloadCannotReviveIt() {
        val admitted = admitted()
        val executor = ScriptedExecutor()
        start(admitted, executor)
        val call = executor.calls.single()
        assertEquals(
            FakeCallbackDisposition.FAILED_CURRENT,
            call.completion(FakeTripCreationResponse(null, null, error = true)),
        )
        assertEquals("FAILED_TRIP_RESPONSE_INVALID", admitted.rig.coordinator.offlineFakePlanningStatus().status)
        assertEquals(FakeCallbackDisposition.DROPPED_DUPLICATE, call.completion(goodResponse(call.invocation)))
        assertEquals("FAILED_TRIP_RESPONSE_INVALID", admitted.rig.coordinator.offlineFakePlanningStatus().status)
    }

    @Test fun activeTripAndBVTripAliasesAreRejectedByOpaqueIdentity() {
        val active = FakeTripToken.issueForTest()
        val activeAdmission = admitted(observation = fixture.observation(trip = active))
        val activeExecutor = ScriptedExecutor { call, _ ->
            call.completion(FakeTripCreationResponse(active, call.invocation.input))
        }
        assertEquals("FAILED_ACTIVE_TRIP_ALIAS", start(activeAdmission, activeExecutor).status)

        val admitted = admitted()
        val shared = FakeTripToken.issueForTest()
        val executor = ScriptedExecutor { call, _ ->
            val response = when (call.invocation.operation) {
                FakePlanningOperation.TRIP_CREATE -> FakeTripCreationResponse(shared, call.invocation.input)
                FakePlanningOperation.ROUTE -> FakeRouteResponse(
                    call.invocation.tripToken,
                    listOf(matchingRoute(call.invocation)),
                )
            }
            call.completion(response)
        }
        assertEquals("FAILED_B_V_TRIP_ALIAS", start(admitted, executor).status)
    }

    @Test fun tripCreationRequiresExactImmutableBAndVInputShapes() {
        val alterations: List<(FakePlanningInputShape, Boolean) -> FakePlanningInputShape> = listOf(
            { shape, _ -> shape.copy(originX = shape.originX + 1) },
            { shape, _ -> shape.copy(destination = shape.destination.copy(katecX = shape.destination.katecX + 1)) },
            { shape, _ -> shape.copy(configuration = shape.configuration.copy(priority = "OTHER")) },
            { shape, _ -> shape.copy(configuration = shape.configuration.copy(useMultiRoute = !shape.configuration.useMultiRoute)) },
            { shape, isV -> shape.copy(stops = if (isV) emptyList() else listOf(shape.destination)) },
        )
        listOf(0, 2).forEach { targetIndex ->
            alterations.forEach { alter ->
                val admitted = admitted()
                val executor = ScriptedExecutor { call, index ->
                    if (index < targetIndex) {
                        call.completion(goodResponse(call.invocation))
                    } else if (index == targetIndex) {
                        val altered = alter(call.invocation.input, targetIndex == 2)
                        call.completion(FakeTripCreationResponse(FakeTripToken.issueForTest(), altered))
                    }
                }
                assertEquals("FAILED_INPUT_SHAPE_MISMATCH", start(admitted, executor).status)
            }
        }
    }

    @Test fun callbackMayArriveFromAnotherThreadWithoutHoldingAnAsyncWait() {
        val admitted = admitted()
        val executor = ScriptedExecutor()
        start(admitted, executor)
        var disposition: FakeCallbackDisposition? = null
        val thread = Thread { disposition = complete(executor, 0) }
        thread.start()
        thread.join()
        assertEquals(FakeCallbackDisposition.ACCEPTED, disposition)
        assertEquals("B_ROUTE_DISPATCHED", admitted.rig.coordinator.offlineFakePlanningStatus().status)
    }

    @Test fun finalPreflightInvalidationPreventsFakePairPublication() {
        var preflightCount = 0
        lateinit var admitted: Admitted
        admitted = admitted(validationSeam = PlanningBoundaryValidationSeam { stage ->
            if (stage == "PREFLIGHT_RECORD" && ++preflightCount == 14) {
                admitted.rig.coordinator.invalidate(PlanningRequestInvalidationEvent.ROUTE_CHECK)
            }
        })
        val executor = ScriptedExecutor { call, _ -> call.completion(goodResponse(call.invocation)) }
        val result = start(admitted, executor)
        assertEquals("INVALIDATED_ROUTE_CHECK", result.status)
        assertFalse(result.bLifecycleComplete)
        assertFalse(result.vLifecycleComplete)
    }

    @Test fun routeResponseMustBindOwnedTripAndHaveExactlyOneOptionMatch() {
        val cases: List<(FakePlanningInvocation) -> FakeRouteResponse> = listOf(
            { invocation -> FakeRouteResponse(FakeTripToken.issueForTest(), listOf(matchingRoute(invocation))) },
            { invocation -> FakeRouteResponse(invocation.tripToken, null) },
            { invocation -> FakeRouteResponse(invocation.tripToken, emptyList()) },
            { invocation -> FakeRouteResponse(invocation.tripToken, listOf(
                matchingRoute(invocation).copy(priority = "OTHER"),
            )) },
            { invocation -> FakeRouteResponse(invocation.tripToken, listOf(
                matchingRoute(invocation), matchingRoute(invocation),
            )) },
            { invocation -> FakeRouteResponse(invocation.tripToken, listOf(
                matchingRoute(invocation).copy(priorityState = FakeRouteFieldState.UNREADABLE),
                matchingRoute(invocation),
            )) },
        )
        cases.forEach { responseFactory ->
            val admitted = admitted()
            val executor = ScriptedExecutor { call, index ->
                if (index == 0) call.completion(goodResponse(call.invocation))
                else if (index == 1) call.completion(responseFactory(call.invocation))
            }
            val result = start(admitted, executor)
            assertTrue(result.status.startsWith("FAILED_"))
            assertFalse(result.uniqueOptionMatchComplete)
        }
    }

    @Test fun uniqueMatchingRouteIsSelectedWithoutUsingListPosition() {
        val admitted = admitted()
        val executor = ScriptedExecutor { call, _ ->
            if (call.invocation.operation == FakePlanningOperation.TRIP_CREATE) {
                call.completion(goodResponse(call.invocation))
            } else {
                val nonmatch = matchingRoute(call.invocation).copy(priority = "NON_MATCH")
                call.completion(FakeRouteResponse(
                    call.invocation.tripToken,
                    listOf(nonmatch, matchingRoute(call.invocation)),
                ))
            }
        }
        assertEquals("PAIR_MECHANICS_COMPLETE", start(admitted, executor).status)
    }

    @Test fun routeResponseDefensivelyCopiesAMutableListAtConstruction() {
        val admitted = admitted()
        val executor = ScriptedExecutor()
        start(admitted, executor)
        complete(executor, 0)
        val routeCall = executor.calls[1]
        val routes = mutableListOf(matchingRoute(routeCall.invocation))
        val response = FakeRouteResponse(routeCall.invocation.tripToken, routes)
        routes.clear()
        assertEquals(FakeCallbackDisposition.ACCEPTED, routeCall.completion(response))
        complete(executor, 2)
        complete(executor, 3)
        assertEquals("PAIR_MECHANICS_COMPLETE", admitted.rig.coordinator.offlineFakePlanningStatus().status)
    }

    @Test fun malformedErrorNullAndWrongResponseTypesFailClosed() {
        val factories: List<(FakePlanningInvocation) -> FakePlanningResponse> = listOf(
            { FakeTripCreationResponse(null, it.input) },
            { FakeTripCreationResponse(FakeTripToken.issueForTest(), null) },
            { FakeTripCreationResponse(FakeTripToken.issueForTest(), it.input, error = true) },
            { FakeRouteResponse(null, emptyList()) },
        )
        factories.forEach { factory ->
            val admitted = admitted()
            val executor = ScriptedExecutor { call, _ -> call.completion(factory(call.invocation)) }
            assertTrue(start(admitted, executor).status.startsWith("FAILED_"))
        }
    }

    @Test fun operationNonceExhaustionIsTerminalAndNeverReused() {
        val admitted = admitted()
        admitted.rig.coordinator.seedFakeOperationNonceForTest(Long.MAX_VALUE - 1L)
        val result = start(admitted, ScriptedExecutor())
        assertEquals("FAILED_OPERATION_NONCE_EXHAUSTED", result.status)
        assertEquals("FAILED_OPERATION_NONCE_EXHAUSTED", admitted.rig.coordinator.status())
        val replacement = admitted.rig.coordinator.admit(fixture.input())
        assertEquals("INPUT_ADMITTED", replacement.status)
        val retried = admitted.rig.coordinator.startOfflineFakePlanning(
            replacement.handle!!,
            replacement.record!!,
            ScriptedExecutor(),
        )
        assertEquals("FAKE_START_REJECTED", retried.status)
        assertEquals("OPERATION_NONCE_EXHAUSTED", retried.reason)
    }

    @Test fun completionStillLosesEligibilityOnLaterInvalidationAndNeverRevives() {
        val admitted = admitted()
        val executor = ScriptedExecutor { call, _ -> call.completion(goodResponse(call.invocation)) }
        assertEquals("PAIR_MECHANICS_COMPLETE", start(admitted, executor).status)
        admitted.rig.coordinator.invalidate(PlanningRequestInvalidationEvent.ROUTE_CHECK)
        val result = admitted.rig.coordinator.offlineFakePlanningStatus()
        assertEquals("INVALIDATED_ROUTE_CHECK", result.status)
        assertFalse(result.bLifecycleComplete)
        assertFalse(result.vLifecycleComplete)
        assertEquals("PREFLIGHT_REJECTED", admitted.rig.coordinator.preflight(
            admitted.admission.handle!!,
            admitted.admission.record!!,
        ).status)
    }

    @Test fun diagnosticContainsOnlyFakeBoundedClaimsAndNoAuthorityIdentifiers() {
        val admitted = admitted()
        val executor = ScriptedExecutor { call, _ -> call.completion(goodResponse(call.invocation)) }
        val result = start(admitted, executor)
        val text = result.toSanitizedDiagnostic()
        listOf(
            "mode=OFFLINE_FAKE_EXECUTOR_ONLY",
            "evidence=FAKE_STATE_MACHINE_ONLY",
            "currently_owned=false",
            "request_generation_present=false",
            "operation_nonce_present=false",
            "lease_present=false",
            "same_context=SAME_CONTEXT_UNPROVEN",
            "atomicity=UNPROVEN",
            "planning_dispatch=false",
            "execution_authorized=false",
            "fuel_execution=OFF",
        ).forEach { assertTrue(text.contains(it)) }
        listOf("314863", "544022", "DEST-1", "SYNTHETIC-00123")
            .forEach { assertFalse(text.contains(it)) }
        assertNotSame(executor.calls[1].invocation.tripToken, executor.calls[3].invocation.tripToken)
        assertSame(executor.calls[1].invocation.tripToken, executor.calls[1].invocation.tripToken)
    }
}
