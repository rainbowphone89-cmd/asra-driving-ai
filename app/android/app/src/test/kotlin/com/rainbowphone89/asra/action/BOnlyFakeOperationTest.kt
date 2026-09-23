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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Modifier
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

/** Fake-only D-115 operation tests: no SDK object, factory, route or V flow. */
class BOnlyFakeOperationTest {
    private fun <T> value(x: T) = ActiveGuidanceRead.value(x)
    private fun <T> nil() = ActiveGuidanceRead.sdkNull<T>()
    private fun goal() = ActiveGuidancePoiObservation(
        value(100), value(200), value("goal"), value("G"),
        value(KNPOILinkFilterType.values().first().toString()),
        value(KNPOIDestinationType.values().first().toString()),
        ActiveGuidanceTargetExtensionState.SDK_NULL,
    )
    private fun configuration() = ActiveGuidanceConfigurationObservation(
        value(ActiveGuidanceRouteConfigurationProjection(
            value(KNCarType.values().first().toString()),
            value(KNCarFuel.values().first().toString()), value(true),
            value(KNCarUsage.values().first().toString()),
            value(180), value(170), value(450), value(1600),
            nil(), nil(), nil(), nil(), nil(), value(true), value(false), value(7),
            nil(), nil(), nil(),
        )),
        value(false), value(KNRoutePriority.values().first().toString()),
        value(KNRouteAvoidOption.KNRouteAvoidOption_None.value),
    )

    private class Clock(var now: Long = 10, var epoch: String = "clock", var throws: Boolean = false) {
        fun sample(): PlanningBoundaryClockSample {
            if (throws) throw IllegalStateException("secret clock")
            return PlanningBoundaryClockSample(epoch, now)
        }
    }
    private inner class Fixture(
        val clock: Clock = Clock(),
        beforeReservationCasForTest: (() -> Unit)? = null,
    ) {
        val state = if (beforeReservationCasForTest == null) {
            ActiveGuidanceObservationState("d115", liveClock = clock::sample)
        } else {
            ActiveGuidanceObservationState.withPreReservationCasHookForTest(
                "d115", clock::sample, beforeReservationCasForTest,
            )
        }
        val trip = Any()
        val route = Any()
        val destination = goal()
        val location = ActiveGuidanceLocationObservation(
            true, true, true, value(10.25), value(20.75), true,
        )
        init {
            val generation = state.beginLaunch(
                destination, emptyList(),
                ActiveGuidanceRequestedRouteOptions(
                    KNRoutePriority.values().first().toString(),
                    KNRouteAvoidOption.KNRouteAvoidOption_None.value,
                ),
            )
            assertTrue(state.bindPendingTrip(generation, trip))
            assertTrue(state.onGuidanceStarted(
                trip, value(destination), value(emptyList()), configuration(),
            ))
            state.onLocation(location)
        }
        fun read() = ActiveGuidanceSdkObservation(
            guidanceStateAvailable = true,
            tripPresent = true,
            tripReadState = ActiveGuidanceReadState.VALUE,
            tripLocalReference = trip,
            goal = value(destination),
            vias = value(emptyList()),
            passedVias = value(emptyList()),
            routePresent = true,
            routeLocalReference = route,
            rawRouteReferences = value(listOf(route)),
            routeKeyPresent = true,
            configuration = configuration(),
            remainDist = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.VALUE, 1234),
            remainTime = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.VALUE, 567),
        )
        fun profile(): Authority {
            val parent = state.issueLivePlanningInputLease(100, ::read)
            assertEquals("LIVE_INPUT_LEASE_ISSUED", parent.status)
            val profile = state.issueBFactoryMechanicsInput(parent.handle!!, parent.record!!, ::read)
            assertEquals("B_FACTORY_INPUT_ISSUED", profile.status)
            return Authority(this, parent, profile)
        }
    }
    private inner class Authority(
        val fixture: Fixture,
        val parent: LivePlanningInputResult,
        val profile: BFactoryMechanicsInputResult,
    ) {
        fun start(
            executor: BOnlyFakeExecutor,
            profileSeam: (String) -> Unit = {},
            callbackSeam: (String) -> Unit = {},
        ) = fixture.state.startBOnlyFakeOperation(
            profile.handle!!, profile.record!!, parent.handle!!, parent.record!!,
            fixture::read, executor, profileSeam, callbackSeam,
        )
        fun drain(
            handle: BOnlyFakeOperationHandle,
            callbackSeam: (String) -> Unit = {},
        ) = fixture.state.drainBOnlyFakeOperation(
            handle, profile.handle!!, profile.record!!, parent.handle!!, parent.record!!,
            callbackSeam,
        )
    }
    private val good = BOnlyFakeFacts(errorPresent = false, tripPresent = true)
    private fun complete(a: Authority): BOnlyFakeOperationResult =
        a.start(BOnlyFakeExecutor { callback ->
            assertEquals(BOnlyFakeCallbackDisposition.RESERVED, callback(good))
        })

    @Test fun ordinaryPublicConstructionCannotAcceptPreCasSchedulingCode() {
        val publicConstructors = ActiveGuidanceObservationState::class.java.constructors
            .filterNot { it.isSynthetic }
        assertTrue(publicConstructors.isNotEmpty())
        assertTrue(publicConstructors.all { it.parameterCount <= 3 })
        val hookConstructor = ActiveGuidanceObservationState::class.java.declaredConstructors
            .single { it.parameterCount == 4 && !it.isSynthetic }
        assertTrue(Modifier.isPrivate(hookConstructor.modifiers))
        // The ordinary path also runs the owner-held foreign callback test below.
        assertNotNull(ActiveGuidanceObservationState())
    }

    @Test fun exactOwnerParentProfileAndRecordIssueOnlyOneOperation() {
        val f = Fixture()
        val a = f.profile()
        val result = complete(a)
        assertEquals("B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY", result.status)
        assertEquals("FAKE_STATE_MACHINE_ONLY", result.evidence)
        assertNotNull(result.handle)
        assertEquals(result, a.drain(result.handle!!))
        assertEquals("PROFILE_ALREADY_CONSUMED",
            a.start(BOnlyFakeExecutor { _ -> throw AssertionError("second invoke") }).reason)
    }

    @Test fun foreignCopiedTamperedAndStaleAuthorityNeverInvoke() {
        val a = Fixture().profile()
        val other = Fixture().profile()
        val calls = AtomicInteger()
        val executor = BOnlyFakeExecutor { _ -> calls.incrementAndGet() }
        val s = a.fixture.state
        fun attempt(
            pHandle: BFactoryMechanicsInputHandle = a.profile.handle!!,
            pRecord: BFactoryMechanicsInput = a.profile.record!!,
            lHandle: LivePlanningInputHandle = a.parent.handle!!,
            lRecord: LivePlanningInputRecord = a.parent.record!!,
        ) = s.startBOnlyFakeOperation(pHandle, pRecord, lHandle, lRecord, a.fixture::read, executor)
        assertEquals("B_FACTORY_OPERATION_REJECTED", attempt(other.profile.handle!!).status)
        assertEquals("B_FACTORY_OPERATION_REJECTED", attempt(pRecord = a.profile.record!!.copy()).status)
        assertEquals("B_FACTORY_OPERATION_REJECTED", attempt(
            pRecord = a.profile.record!!.copy(scope = "FORGED"),
        ).status)
        assertEquals("B_FACTORY_OPERATION_REJECTED", attempt(lHandle = other.parent.handle!!).status)
        assertEquals("B_FACTORY_OPERATION_REJECTED", attempt(lRecord = a.parent.record!!.copy()).status)
        assertEquals(0, calls.get())
        a.fixture.state.onProgress()
        assertEquals("B_FACTORY_OPERATION_REJECTED", attempt().status)
        assertEquals(0, calls.get())
    }

    @Test fun preInvalidatedPreparationAndEveryPreflightStageMakeZeroInvocations() {
        val before = Fixture().profile()
        before.fixture.state.onLocation(before.fixture.location)
        assertEquals("B_FACTORY_OPERATION_REJECTED", before.start(BOnlyFakeExecutor {
            throw AssertionError("should not invoke")
        }).status)
        for (stage in listOf("FIRST_CLOCK", "PARENT_PREFLIGHT", "INPUT_VALIDATION",
            "FINAL_CLOCK", "BEFORE_PUBLICATION")) {
            val a = Fixture().profile()
            val calls = AtomicInteger()
            val result = a.start(BOnlyFakeExecutor { _ -> calls.incrementAndGet() },
                profileSeam = { if (it == stage) a.fixture.state.onProgress() })
            assertEquals("B_FACTORY_OPERATION_REJECTED", result.status)
            assertEquals(0, calls.get())
        }
    }

    @Test fun synchronousCallbackStaysProvisionalUntilNormalReturn() {
        val a = Fixture().profile()
        val callbackStatus = AtomicReference<BOnlyFakeCallbackDisposition>()
        val nestedStatus = AtomicReference<String>()
        val result = a.start(BOnlyFakeExecutor { callback ->
            callbackStatus.set(callback(good))
            nestedStatus.set(a.start(BOnlyFakeExecutor { throw AssertionError("nested") }).status)
            assertEquals("B_FACTORY_OPERATION_REJECTED", nestedStatus.get())
        })
        assertEquals(BOnlyFakeCallbackDisposition.RESERVED, callbackStatus.get())
        assertEquals("B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY", result.status)
        assertEquals("B_FACTORY_OPERATION_REJECTED", nestedStatus.get())
    }

    @Test fun delayedCallbackNeedsOwnerDrainAndNeverStartsRouteOrV() {
        val a = Fixture().profile()
        var completion: ((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)? = null
        val invocations = AtomicInteger()
        val pending = a.start(BOnlyFakeExecutor { callback ->
            invocations.incrementAndGet()
            completion = callback
        })
        assertEquals("B_FACTORY_OPERATION_PENDING", pending.status)
        assertEquals("B_FACTORY_OPERATION_PENDING", a.drain(pending.handle!!).status)
        assertEquals(BOnlyFakeCallbackDisposition.RESERVED, completion!!(good))
        assertEquals("B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY",
            a.drain(pending.handle!!).status)
        assertEquals(1, invocations.get())
        assertEquals("PROFILE_ALREADY_CONSUMED", a.start(BOnlyFakeExecutor {
            throw AssertionError("retry")
        }).reason)
    }

    @Test fun otherThreadCallbackReturnsBeforeAnyOwnerDrain() {
        val a = Fixture().profile()
        val completion = AtomicReference<((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)?>()
        val pending = a.start(BOnlyFakeExecutor { completion.set(it) })
        val done = CountDownLatch(1)
        val disposition = AtomicReference<BOnlyFakeCallbackDisposition>()
        val worker = Thread {
            disposition.set(completion.get()!!(good))
            done.countDown()
        }
        worker.start()
        assertTrue(done.await(5, TimeUnit.SECONDS))
        worker.join(5_000)
        assertFalse(worker.isAlive)
        assertEquals(BOnlyFakeCallbackDisposition.RESERVED, disposition.get())
        assertEquals("B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY",
            a.drain(pending.handle!!).status)
    }

    @Test fun simultaneousDuplicatesReserveOnlyFirstAndCannotRescueFirstFailure() {
        val a = Fixture().profile()
        val completion = AtomicReference<((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)?>()
        val pending = a.start(BOnlyFakeExecutor { completion.set(it) })
        val start = CountDownLatch(1)
        val done = CountDownLatch(2)
        val outcomes = arrayOfNulls<BOnlyFakeCallbackDisposition>(2)
        val first = BOnlyFakeFacts(true, false)
        val values = listOf(first, good)
        val threads = values.mapIndexed { index, facts -> Thread {
            start.await(5, TimeUnit.SECONDS)
            outcomes[index] = completion.get()!!(facts)
            done.countDown()
        }.also { it.start() } }
        start.countDown()
        assertTrue(done.await(5, TimeUnit.SECONDS))
        threads.forEach { it.join(5_000); assertFalse(it.isAlive) }
        assertEquals(1, outcomes.count { it == BOnlyFakeCallbackDisposition.RESERVED })
        assertEquals(1, outcomes.count { it == BOnlyFakeCallbackDisposition.DROPPED_DUPLICATE })
        // This race may pick either immutable first fact; no later completion can change it.
        val outcome = a.drain(pending.handle!!)
        assertTrue(outcome.status == "B_FACTORY_OPERATION_FAILED" ||
            outcome.status == "B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY")
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, completion.get()!!(good))
    }

    @Test fun malformedFirstIsNeverRescuedByLaterGoodResponse() {
        val a = Fixture().profile()
        val pending = a.start(BOnlyFakeExecutor { callback ->
            assertEquals(BOnlyFakeCallbackDisposition.RESERVED, callback(BOnlyFakeFacts(false, false)))
            assertEquals(BOnlyFakeCallbackDisposition.DROPPED_DUPLICATE, callback(good))
        })
        assertEquals("MALFORMED_NULL_RESPONSE", pending.reason)
    }

    @Test fun callbackThenThrowDiscardsProvisionalSuccessAndNeverRetries() {
        val a = Fixture().profile()
        var completion: ((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)? = null
        val calls = AtomicInteger()
        val result = a.start(BOnlyFakeExecutor { callback ->
            calls.incrementAndGet()
            completion = callback
            assertEquals(BOnlyFakeCallbackDisposition.RESERVED, callback(good))
            throw IllegalStateException("private throw detail")
        })
        assertEquals("INVOCATION_EXCEPTION", result.reason)
        assertEquals(1, calls.get())
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, completion!!(good))
        assertEquals("PROFILE_ALREADY_CONSUMED", a.start(BOnlyFakeExecutor {
            throw AssertionError("retry")
        }).reason)
    }

    @Test fun throwBeforeCallbackDropsLateCompletion() {
        val a = Fixture().profile()
        var completion: ((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)? = null
        val result = a.start(BOnlyFakeExecutor { callback ->
            completion = callback
            throw IllegalStateException("secret")
        })
        assertEquals("INVOCATION_EXCEPTION", result.reason)
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, completion!!(good))
    }

    @Test fun nullableResponseMatrixIsDefensiveFakePolicyOnly() {
        val cases = listOf(
            BOnlyFakeFacts(false, true) to "B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY",
            BOnlyFakeFacts(true, false) to "FACTORY_ERROR",
            BOnlyFakeFacts(true, true) to "ERROR_WITH_TRIP",
            BOnlyFakeFacts(false, false) to "MALFORMED_NULL_RESPONSE",
        )
        cases.forEach { (facts, expected) ->
            val result = Fixture().profile().start(BOnlyFakeExecutor { it(facts) })
            assertEquals(expected, if (result.reason == null) result.status else result.reason)
        }
    }

    @Test fun activeAliasAndUnapprovedContextRejectWithoutGetterFallback() {
        for ((facts, reason) in listOf(
            good.copy(activeTripAlias = true) to "ACTIVE_TRIP_ALIAS",
            good.copy(contextApproved = false) to "CONTEXT_NOT_APPROVED",
        )) {
            val result = Fixture().profile().start(BOnlyFakeExecutor { it(facts) })
            assertEquals("B_FACTORY_OPERATION_FAILED", result.status)
            assertEquals(reason, result.reason)
        }
    }

    @Test fun everyEventFamilyRetiresPendingOperationEvenIfValuesUnchanged() {
        val events: List<(Fixture) -> Unit> = listOf(
            { it.state.onLocation(it.location) },
            { it.state.onLocation(it.location.copy(primaryKatecX = value(11.25))) },
            { it.state.onProgress() },
            { it.state.onRouteEvent("ROUTE_CHECK_UNCHANGED") },
            { it.state.onRouteEvent("ROUTE_CHANGED") },
            { it.state.onLifecycleDiscontinuity("ACTIVITY_PAUSE") },
            { it.state.onGuidanceEnded() },
            { it.state.onSdkReinitialized() },
            { it.state.beginLaunch(it.destination, emptyList(),
                ActiveGuidanceRequestedRouteOptions(
                    KNRoutePriority.values().first().toString(),
                    KNRouteAvoidOption.KNRouteAvoidOption_None.value,
                )) },
        )
        events.forEach { event ->
            val a = Fixture().profile()
            var completion: ((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)? = null
            val pending = a.start(BOnlyFakeExecutor { completion = it })
            event(a.fixture)
            assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, completion!!(good))
            assertEquals("B_FACTORY_OPERATION_REJECTED", a.drain(pending.handle!!).status)
        }
    }

    @Test fun eventDuringInvocationInvalidatesDespiteSynchronousCallback() {
        val a = Fixture().profile()
        val result = a.start(BOnlyFakeExecutor { callback ->
            assertEquals(BOnlyFakeCallbackDisposition.RESERVED, callback(good))
            a.fixture.state.onRouteEvent("ROUTE_CHECK_UNCHANGED")
        })
        assertEquals("B_FACTORY_OPERATION_REJECTED", result.status)
        assertEquals("OPERATION_INVALIDATED", result.reason)
    }

    @Test fun parentAndProfileSupersessionIsolateOldCallbackTimeoutAndCleanup() {
        for (replaceParent in listOf(false, true)) {
            val a = Fixture().profile()
            var oldCallback: ((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)? = null
            val old = a.start(BOnlyFakeExecutor { oldCallback = it })
            val replacement = if (replaceParent) a.fixture.profile() else {
                val p = a.fixture.state.issueBFactoryMechanicsInput(
                    a.parent.handle!!, a.parent.record!!, a.fixture::read,
                )
                assertEquals("B_FACTORY_INPUT_ISSUED", p.status)
                Authority(a.fixture, a.parent, p)
            }
            val new = replacement.start(BOnlyFakeExecutor { _ -> })
            assertEquals("B_FACTORY_OPERATION_PENDING", new.status)
            assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, oldCallback!!(good))
            assertEquals("B_FACTORY_OPERATION_REJECTED", a.drain(old.handle!!).status)
            assertEquals("B_FACTORY_OPERATION_PENDING", replacement.drain(new.handle!!).status)
        }
    }

    @Test fun deadlineBeforeStartAndAtOrAfterCallbackHasNoGrace() {
        val before = Fixture().profile()
        before.fixture.clock.now = 110
        assertEquals("B_FACTORY_OPERATION_REJECTED", before.start(BOnlyFakeExecutor {
            throw AssertionError("expired")
        }).status)
        for (time in listOf(109L, 110L, 111L)) {
            val a = Fixture().profile()
            var completion: ((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)? = null
            val pending = a.start(BOnlyFakeExecutor { completion = it })
            a.fixture.clock.now = time
            completion!!(good)
            val r = a.drain(pending.handle!!)
            if (time < 110L) {
                assertEquals("B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY", r.status)
            } else {
                assertEquals("DEADLINE_OR_CLOCK_INVALID", r.reason)
                assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, completion!!(good))
            }
        }
    }

    @Test fun rollbackEpochAndClockExceptionFailClosedAtCompletion() {
        val variants: List<(Clock) -> Unit> = listOf(
            { it.now = 9L }, { it.epoch = "other" }, { it.throws = true },
        )
        variants.forEach { change ->
            val a = Fixture().profile()
            val pending = a.start(BOnlyFakeExecutor { _ -> })
            change(a.fixture.clock)
            val result = a.drain(pending.handle!!)
            assertEquals("B_FACTORY_OPERATION_FAILED", result.status)
            assertTrue(result.reason == "DEADLINE_OR_CLOCK_INVALID" ||
                result.reason == "CALLBACK_OR_CLOCK_EXCEPTION")
        }
    }

    @Test fun missingCallbackTimeoutRetiresWithoutRetry() {
        val a = Fixture().profile()
        val calls = AtomicInteger()
        val pending = a.start(BOnlyFakeExecutor { _ -> calls.incrementAndGet() })
        assertEquals("B_FACTORY_OPERATION_PENDING", a.drain(pending.handle!!).status)
        a.fixture.clock.now = 110
        assertEquals("DEADLINE_OR_CLOCK_INVALID", a.drain(pending.handle!!).reason)
        assertEquals("B_FACTORY_OPERATION_REJECTED", a.start(BOnlyFakeExecutor { _ ->
            calls.incrementAndGet()
        }).status)
        assertEquals(1, calls.get())
    }

    @Test fun eventOrClockSeamDuringCallbackReconciliationCannotPublish() {
        val a = Fixture().profile()
        val result = a.start(BOnlyFakeExecutor { it(good) },
            callbackSeam = { a.fixture.state.onProgress() })
        assertEquals("OPERATION_INVALIDATED", result.reason)
        val b = Fixture().profile()
        val deadline = b.start(BOnlyFakeExecutor { it(good) },
            callbackSeam = { b.fixture.clock.now = 110 })
        assertEquals("DEADLINE_OR_CLOCK_INVALID", deadline.reason)
    }

    @Test fun reentrantClockPreflightInvocationAndCallbackTurnsRejectNestedStarts() {
        val a = Fixture().profile()
        val nested = mutableListOf<String>()
        val executor = BOnlyFakeExecutor { cb ->
            nested += a.start(BOnlyFakeExecutor { throw AssertionError("nested") }).status
            nested += a.fixture.state.issueBFactoryMechanicsInput(
                a.parent.handle!!, a.parent.record!!, a.fixture::read,
            ).status
            cb(good)
        }
        val result = a.start(executor,
            profileSeam = { if (it == "FIRST_CLOCK") {
                nested += a.start(BOnlyFakeExecutor { throw AssertionError("nested") }).status
            } },
            callbackSeam = {
                nested += a.start(BOnlyFakeExecutor { throw AssertionError("nested") }).status
            })
        assertEquals("B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY", result.status)
        assertEquals(listOf("B_FACTORY_OPERATION_REJECTED", "B_FACTORY_OPERATION_REJECTED",
            "B_FACTORY_INPUT_REJECTED", "B_FACTORY_OPERATION_REJECTED"), nested)
    }

    @Test fun concurrentFirstStartPublishesOneOperationAndOneInvocation() {
        val a = Fixture().profile()
        val gate = CountDownLatch(1)
        val done = CountDownLatch(2)
        val results = arrayOfNulls<BOnlyFakeOperationResult>(2)
        val calls = AtomicInteger()
        val errors = AtomicReference<Throwable?>()
        val workers = (0..1).map { index -> Thread {
            try {
                gate.await(5, TimeUnit.SECONDS)
                results[index] = a.start(BOnlyFakeExecutor { _ -> calls.incrementAndGet() })
            } catch (error: Throwable) {
                errors.set(error)
            } finally { done.countDown() }
        }.also { it.start() } }
        gate.countDown()
        assertTrue(done.await(5, TimeUnit.SECONDS))
        workers.forEach { it.join(5_000); assertFalse(it.isAlive) }
        assertNull(errors.get())
        assertEquals(1, calls.get())
        assertEquals(1, results.count { it?.status == "B_FACTORY_OPERATION_PENDING" })
        assertEquals(1, results.count { it?.status == "B_FACTORY_OPERATION_REJECTED" })
    }

    @Test fun detachedDiagnosticContainsNoRawAuthorityOrInputDetails() {
        val a = Fixture().profile()
        val result = a.start(BOnlyFakeExecutor { _ -> throw IllegalStateException("secret text") })
        val text = result.toSanitizedDiagnostic()
        assertTrue(text.contains("planning_dispatch=false"))
        assertTrue(text.contains("execution_authorized=false"))
        assertTrue(text.contains("factory_acceptance_proven=false"))
        assertTrue(text.contains("fuel_execution=OFF"))
        assertTrue(text.contains("same_context=SAME_CONTEXT_UNPROVEN"))
        assertTrue(text.contains("atomicity=UNPROVEN"))
        assertFalse(text.contains("secret text"))
        assertFalse(text.contains("goal"))
        assertFalse(text.contains("10.25"))
        assertFalse(text.contains("@"))
        assertFalse(text.contains("operation_nonce"))
        assertFalse(result.planningDispatch)
        assertFalse(result.executionAuthorized)
        assertFalse(result.factoryAcceptanceProven)
    }
    /** Test-only reflection observes the private owner's mailbox without adding an owner API. */
    private fun ownedMailbox(a: Authority): BOnlyFakeMailbox {
        val field = a.fixture.state.javaClass.getDeclaredField("currentBOperation")
        field.isAccessible = true
        val operation = field.get(a.fixture.state)!!
        val mailboxField = operation.javaClass.getDeclaredField("mailbox")
        mailboxField.isAccessible = true
        return mailboxField.get(operation) as BOnlyFakeMailbox
    }

    private fun assertClosedWithoutFacts(mailbox: BOnlyFakeMailbox) {
        val state = mailbox.stateForTest()
        assertEquals("CLOSED", state.lifecycle)
        assertFalse(state.payloadRetained)
        assertNull(mailbox.reserved())
    }

    @Test fun pausedOpenReservationCannotRepopulateClosedMailbox() {
        val entered = CountDownLatch(1)
        val resume = CountDownLatch(1)
        val mailbox = BOnlyFakeMailbox {
            entered.countDown()
            assertTrue(resume.await(5, TimeUnit.SECONDS))
        }
        val outcome = AtomicReference<BOnlyFakeCallbackDisposition>()
        val error = AtomicReference<Throwable?>()
        val worker = Thread {
            try { outcome.set(mailbox.reserve(good)) }
            catch (failure: Throwable) { error.set(failure) }
        }
        worker.start()
        try {
            assertTrue(entered.await(5, TimeUnit.SECONDS))
            assertEquals("EMPTY", mailbox.stateForTest().lifecycle)
            mailbox.retire()
            assertClosedWithoutFacts(mailbox)
        } finally {
            resume.countDown()
            worker.join(5_000)
        }
        assertFalse(worker.isAlive)
        assertNull(error.get())
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, outcome.get())
        assertClosedWithoutFacts(mailbox)
        mailbox.retire()
        assertClosedWithoutFacts(mailbox)
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, mailbox.reserve(good))
        assertClosedWithoutFacts(mailbox)
    }

    @Test fun firstReservationThenRetireIsAbsorbingAndDuplicatesNeverReplaceIt() {
        val mailbox = BOnlyFakeMailbox()
        val first = BOnlyFakeFacts(errorPresent = true, tripPresent = false)
        assertEquals(BOnlyFakeCallbackDisposition.RESERVED, mailbox.reserve(first))
        assertEquals(first, mailbox.reserved())
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_DUPLICATE, mailbox.reserve(good))
        assertEquals(first, mailbox.reserved())
        mailbox.retire()
        assertClosedWithoutFacts(mailbox)
        mailbox.retire()
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, mailbox.reserve(good))
        assertClosedWithoutFacts(mailbox)
    }

    @Test fun secondCallbackAfterRetireCannotWinWhileFirstIsPaused() {
        val entered = CountDownLatch(1)
        val resume = CountDownLatch(1)
        val mailbox = BOnlyFakeMailbox {
            entered.countDown()
            assertTrue(resume.await(5, TimeUnit.SECONDS))
        }
        val outcome = AtomicReference<BOnlyFakeCallbackDisposition>()
        val error = AtomicReference<Throwable?>()
        val worker = Thread {
            try { outcome.set(mailbox.reserve(BOnlyFakeFacts(true, false))) }
            catch (failure: Throwable) { error.set(failure) }
        }
        worker.start()
        try {
            assertTrue(entered.await(5, TimeUnit.SECONDS))
            mailbox.retire()
            assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, mailbox.reserve(good))
        } finally {
            resume.countDown()
            worker.join(5_000)
        }
        assertFalse(worker.isAlive)
        assertNull(error.get())
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, outcome.get())
        assertClosedWithoutFacts(mailbox)
    }

    @Test fun eachFirstFailureKindIsTerminalFactFreeAndGoodDuplicateCannotRescue() {
        val cases = listOf(
            BOnlyFakeFacts(true, false) to "FACTORY_ERROR",
            BOnlyFakeFacts(false, false) to "MALFORMED_NULL_RESPONSE",
            good.copy(activeTripAlias = true) to "ACTIVE_TRIP_ALIAS",
            good.copy(contextApproved = false) to "CONTEXT_NOT_APPROVED",
        )
        cases.forEach { (first, reason) ->
            val a = Fixture().profile()
            lateinit var mailbox: BOnlyFakeMailbox
            lateinit var callback: (BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition
            val result = a.start(BOnlyFakeExecutor { completion ->
                mailbox = ownedMailbox(a)
                callback = completion
                assertEquals(BOnlyFakeCallbackDisposition.RESERVED, completion(first))
                assertEquals(BOnlyFakeCallbackDisposition.DROPPED_DUPLICATE, completion(good))
            })
            assertEquals(reason, result.reason)
            assertClosedWithoutFacts(mailbox)
            assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, callback(good))
            assertClosedWithoutFacts(mailbox)
            assertEquals("PROFILE_ALREADY_CONSUMED",
                a.start(BOnlyFakeExecutor { throw AssertionError("second invocation") }).reason)
            assertFalse(result.planningDispatch)
            assertFalse(result.executionAuthorized)
            assertFalse(result.toString().contains("@"))
        }
    }

    @Test fun ownerRetirementPathsWinAgainstPausedCallbackCas() {
        for (path in listOf("EVENT", "PROFILE", "PARENT", "TIMEOUT")) {
            val entered = CountDownLatch(1)
            val resume = CountDownLatch(1)
            val a = Fixture(beforeReservationCasForTest = {
                entered.countDown()
                assertTrue(resume.await(5, TimeUnit.SECONDS))
            }).profile()
            var callback: ((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)? = null
            val invocations = AtomicInteger()
            val pending = a.start(BOnlyFakeExecutor {
                callback = it
                invocations.incrementAndGet()
            })
            val mailbox = ownedMailbox(a)
            val outcome = AtomicReference<BOnlyFakeCallbackDisposition>()
            val error = AtomicReference<Throwable?>()
            val worker = Thread {
                try { outcome.set(callback!!(good)) }
                catch (failure: Throwable) { error.set(failure) }
            }
            worker.start()
            try {
                assertTrue(entered.await(5, TimeUnit.SECONDS))
                when (path) {
                    "EVENT" -> a.fixture.state.onProgress()
                    "PROFILE" -> {
                        val replacement = a.fixture.state.issueBFactoryMechanicsInput(
                            a.parent.handle!!, a.parent.record!!, a.fixture::read,
                        )
                        assertEquals("B_FACTORY_INPUT_ISSUED", replacement.status)
                    }
                    "PARENT" -> a.fixture.profile()
                    "TIMEOUT" -> {
                        a.fixture.clock.now = 110
                        assertEquals("DEADLINE_OR_CLOCK_INVALID",
                            a.drain(pending.handle!!).reason)
                    }
                }
                assertClosedWithoutFacts(mailbox)
            } finally {
                resume.countDown()
                worker.join(5_000)
            }
            assertFalse(worker.isAlive)
            assertNull(error.get())
            assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, outcome.get())
            assertClosedWithoutFacts(mailbox)
            assertEquals("B_FACTORY_OPERATION_REJECTED", a.drain(pending.handle!!).status)
            assertEquals("B_FACTORY_OPERATION_REJECTED",
                a.start(BOnlyFakeExecutor { invocations.incrementAndGet() }).status)
            assertEquals(1, invocations.get())
        }
    }

    @Test fun invocationThrowRetiresBeforePausedCallbackCanStoreFacts() {
        val entered = CountDownLatch(1)
        val resume = CountDownLatch(1)
        val a = Fixture(beforeReservationCasForTest = {
            entered.countDown()
            assertTrue(resume.await(5, TimeUnit.SECONDS))
        }).profile()
        val outcome = AtomicReference<BOnlyFakeCallbackDisposition>()
        val error = AtomicReference<Throwable?>()
        var worker: Thread? = null
        lateinit var mailbox: BOnlyFakeMailbox
        val result = try {
            a.start(BOnlyFakeExecutor { callback ->
                mailbox = ownedMailbox(a)
                worker = Thread {
                    try { outcome.set(callback(good)) }
                    catch (failure: Throwable) { error.set(failure) }
                }.also { it.start() }
                assertTrue(entered.await(5, TimeUnit.SECONDS))
                throw IllegalStateException("private detail")
            })
        } finally {
            resume.countDown()
            worker?.join(5_000)
        }
        assertFalse(worker!!.isAlive)
        assertNull(error.get())
        assertEquals("INVOCATION_EXCEPTION", result.reason)
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, outcome.get())
        assertClosedWithoutFacts(mailbox)
        assertEquals("PROFILE_ALREADY_CONSUMED",
            a.start(BOnlyFakeExecutor { throw AssertionError("retry") }).reason)
    }

    @Test fun callbackThenThrowAndThrowBeforeCallbackClearTerminalStorage() {
        val a = Fixture().profile()
        lateinit var mailbox: BOnlyFakeMailbox
        var callback: ((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)? = null
        val result = a.start(BOnlyFakeExecutor {
            mailbox = ownedMailbox(a)
            callback = it
            assertEquals(BOnlyFakeCallbackDisposition.RESERVED, it(good))
            throw IllegalStateException("private detail")
        })
        assertEquals("INVOCATION_EXCEPTION", result.reason)
        assertClosedWithoutFacts(mailbox)
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, callback!!(good))
        assertClosedWithoutFacts(mailbox)

        val b = Fixture().profile()
        lateinit var beforeMailbox: BOnlyFakeMailbox
        var late: ((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)? = null
        val thrown = b.start(BOnlyFakeExecutor {
            beforeMailbox = ownedMailbox(b)
            late = it
            throw IllegalStateException("secret")
        })
        assertEquals("INVOCATION_EXCEPTION", thrown.reason)
        assertClosedWithoutFacts(beforeMailbox)
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, late!!(good))
        assertClosedWithoutFacts(beforeMailbox)
    }

    @Test fun foreignCallbackReturnsWhileObserverOwnerStillInsideInvoke() {
        val a = Fixture().profile()
        val calls = AtomicInteger()
        val outcome = AtomicReference<BOnlyFakeCallbackDisposition>()
        val error = AtomicReference<Throwable?>()
        val result = a.start(BOnlyFakeExecutor { callback ->
            calls.incrementAndGet()
            val done = CountDownLatch(1)
            val worker = Thread {
                try { outcome.set(callback(good)) }
                catch (failure: Throwable) { error.set(failure) }
                finally { done.countDown() }
            }
            worker.start()
            assertTrue("Callback waited for observer owner", done.await(5, TimeUnit.SECONDS))
            worker.join(5_000)
            assertFalse(worker.isAlive)
            assertNull(error.get())
            assertEquals(BOnlyFakeCallbackDisposition.RESERVED, outcome.get())
            assertEquals("B_FACTORY_OPERATION_REJECTED",
                a.start(BOnlyFakeExecutor { throw AssertionError("nested invoke") }).status)
        })
        assertEquals(1, calls.get())
        assertEquals("B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY", result.status)
        assertFalse(result.toSanitizedDiagnostic().contains("@"))
    }

}
