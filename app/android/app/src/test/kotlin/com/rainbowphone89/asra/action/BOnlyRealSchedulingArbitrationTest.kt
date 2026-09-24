package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

/** Fake invoker and controllable clock/post only; no real KNSDK factory call. */
class BOnlyRealSchedulingArbitrationTest {
    private class Timing : BOnlyRealTiming {
        var onPost: (BOnlyRealDrainDelivery) -> Boolean = { true }
        var queued: BOnlyRealDrainDelivery? = null
        var posts = 0
        var timeoutHandle: BOnlyRealOperationHandle? = null
        override fun onMain() = true
        override fun scheduleTimeout(handle: BOnlyRealOperationHandle, delayMillis: Long): Boolean {
            timeoutHandle = handle
            return true
        }
        override fun scheduleDrain(delivery: BOnlyRealDrainDelivery): Boolean {
            posts++
            queued = delivery
            return onPost(delivery)
        }
    }

    private inner class Case {
        val f = BOnlyRealBridgeFixture().Fixture()
        val authority = f.profile()
        val controller = BOnlySdkReadiness.TestController.isolated()
        val readiness: BOnlySdkReadiness
        val binding: BOnlyExperimentBinding
        val gate: BOnlyExperimentGate
        val timing = Timing()
        var callback: ((Any?, Any?) -> Unit)? = null
        var onInvoke: ((Any?, Any?) -> Unit) -> Unit = {}
        var invocations = 0
        val bridge: BOnlyRealFactoryBridge
        init {
            val attempt = controller.beginInitialization(f.state)
            assertTrue(controller.completed(attempt, true))
            readiness = controller.attach(f.state)!!
            binding = BOnlyExperimentBinding.isolatedTest(
                f.state, authority.profile.record!!, readiness, Any(), Any(),
            )
            gate = BOnlyExperimentGate.isolatedTest(binding)
            bridge = BOnlyRealFactoryBridge.isolatedTest(f.state, gate,
                BOnlyRealCall { _, complete ->
                    invocations++
                    callback = complete
                    onInvoke(complete)
                }, timing)
        }
        fun start() = bridge.attempt(
            authority.profile.handle!!, authority.profile.record!!,
            authority.parent.handle!!, authority.parent.record!!,
            f::read, readiness, binding,
        )
        fun drain(handle: BOnlyRealOperationHandle) = f.state.drainBOnlyRealOperation(handle)
        fun assertComparatorCleared() {
            val field = f.state.javaClass.getDeclaredField("currentBRealOperation")
            field.isAccessible = true
            val op = field.get(f.state)
            assertNotNull(op)
            val comparatorField = op.javaClass.getDeclaredField("comparator")
            comparatorField.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            val comparator = comparatorField.get(op) as AtomicReference<Any?>
            assertNull(comparator.get())
        }
        fun assertHandoffClosedWithoutFacts() {
            val field = f.state.javaClass.getDeclaredField("currentBRealOperation")
            field.isAccessible = true
            val op = field.get(f.state)
            val handoffField = op.javaClass.getDeclaredField("handoff")
            handoffField.isAccessible = true
            val handoff = handoffField.get(op) as BOnlyScheduledCallbackHandoff
            assertEquals("CLOSED", handoff.stateName())
            assertFalse(handoff.payloadRetained())
        }
    }

    private fun waitFor(latch: CountDownLatch) =
        assertTrue("fake scheduling worker did not reach boundary", latch.await(5, TimeUnit.SECONDS))

    @Test fun ownerAlreadyHasFactsWhenSchedulingFailureWinsCannotPublish() {
        val c = Case()
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val finished = CountDownLatch(1)
        val workerError = AtomicReference<Throwable?>()
        c.timing.onPost = {
            entered.countDown()
            waitFor(release)
            false
        }
        c.onInvoke = { complete ->
            Thread {
                try { complete(null, Any()) }
                catch (t: Throwable) { workerError.set(t) }
                finally { finished.countDown() }
            }.start()
            waitFor(entered)
        }
        // Set inside the invoke, after every graph/preflight clock sample.
        val oldInvoke = c.onInvoke
        c.onInvoke = { complete ->
            val samples = AtomicInteger()
            c.f.clock.onSample = {
                if (samples.incrementAndGet() == 2) {
                    release.countDown()
                    waitFor(finished) // callback is independent of the observer monitor
                }
            }
            oldInvoke(complete)
        }
        val result = try { c.start() } finally { release.countDown() }
        waitFor(finished)
        assertNull(workerError.get())
        assertEquals("B_FACTORY_REAL_FAILED", result.status)
        assertEquals("CALLBACK_DRAIN_SCHEDULING_FAILED", result.reason)
        assertEquals("CONSUMED", c.gate.stateName())
        c.assertHandoffClosedWithoutFacts()
        c.assertComparatorCleared()
        assertEquals(1, c.invocations)
    }

    @Test fun successfulPostBeforeOwnerReconcileStillProducesDiagnostic() {
        val c = Case()
        c.onInvoke = { it(null, Any()) }
        val result = c.start()
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", result.status)
        assertEquals(1, c.timing.posts)
        assertEquals("CONSUMED", c.gate.stateName())
    }

    @Test fun unresolvedPostCannotPublishAndLaterSuccessfulPostCanComplete() {
        val c = Case()
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val finished = CountDownLatch(1)
        val workerError = AtomicReference<Throwable?>()
        c.timing.onPost = { entered.countDown(); waitFor(release); true }
        c.onInvoke = { complete ->
            Thread {
                try { complete(null, Any()) }
                catch (t: Throwable) { workerError.set(t) }
                finally { finished.countDown() }
            }.start()
            waitFor(entered)
        }
        val pending = try { c.start() } finally { release.countDown() }
        assertEquals("B_FACTORY_REAL_PENDING", pending.status)
        waitFor(finished)
        assertNull(workerError.get())
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY",
            c.drain(pending.handle!!).status)
    }

    @Test fun falseBeforeOwnerReadsFactsFailsWithFixedReason() {
        val c = Case()
        c.timing.onPost = { false }
        c.onInvoke = { it(null, Any()) }
        val r = c.start()
        assertEquals("B_FACTORY_REAL_FAILED", r.status)
        assertEquals("CALLBACK_DRAIN_SCHEDULING_FAILED", r.reason)
        c.assertHandoffClosedWithoutFacts()
        c.assertComparatorCleared()
        assertEquals("CONSUMED", c.gate.stateName())
    }

    @Test fun schedulingExceptionIsSanitizedAndCannotEscapeCallback() {
        val c = Case()
        c.timing.onPost = { throw IllegalStateException("secret-post-error") }
        c.onInvoke = { it(null, Any()) }
        val r = c.start()
        assertEquals("B_FACTORY_REAL_FAILED", r.status)
        assertEquals("CALLBACK_DRAIN_SCHEDULING_FAILED", r.reason)
        assertFalse(r.toString().contains("secret-post-error"))
        c.assertComparatorCleared()
        assertEquals("CONSUMED", c.gate.stateName())
    }

    @Test fun asynchronousSchedulingExceptionCannotEscapeOrPublish() {
        val c = Case()
        val pending = c.start()
        assertEquals("B_FACTORY_REAL_PENDING", pending.status)
        val finished = CountDownLatch(1)
        val escaped = AtomicReference<Throwable?>()
        c.timing.onPost = { throw IllegalStateException("secret-async-post") }
        Thread {
            try { c.callback!!(null, Any()) }
            catch (t: Throwable) { escaped.set(t) }
            finally { finished.countDown() }
        }.start()
        waitFor(finished)
        assertNull(escaped.get())
        val r = c.drain(pending.handle!!)
        assertEquals("B_FACTORY_REAL_FAILED", r.status)
        assertEquals("CALLBACK_DRAIN_SCHEDULING_FAILED", r.reason)
        assertFalse(r.toString().contains("secret-async-post"))
        c.assertComparatorCleared()
        c.assertHandoffClosedWithoutFacts()
        assertEquals("CONSUMED", c.gate.stateName())
    }

    @Test fun explicitPredDeadlineDrainAndAtDeadlineCloseSchedulingFailure() {
        for (atDeadline in listOf(false, true)) {
            val c = Case()
            val pending = c.start()
            assertEquals("B_FACTORY_REAL_PENDING", pending.status)
            c.timing.onPost = { false }
            c.callback!!(null, Any())
            if (atDeadline) c.f.clock.now =
                c.authority.profile.record!!.deadlineMonotonicNanos
            val r = c.drain(pending.handle!!)
            assertEquals("B_FACTORY_REAL_FAILED", r.status)
            assertEquals("CALLBACK_DRAIN_SCHEDULING_FAILED", r.reason)
            assertEquals("CONSUMED", c.gate.stateName())
            c.assertComparatorCleared()
            c.assertHandoffClosedWithoutFacts()
        }
    }

    @Test fun duplicateAndLateCallbackCannotRescueOrScheduleAgain() {
        val c = Case()
        val pending = c.start()
        c.timing.onPost = { false }
        c.callback!!(null, Any())
        c.callback!!(null, Any())
        assertEquals(1, c.timing.posts)
        assertEquals("CALLBACK_DRAIN_SCHEDULING_FAILED", c.drain(pending.handle!!).reason)
        c.callback!!(null, Any())
        assertEquals(1, c.timing.posts)
        assertEquals("B_FACTORY_REAL_FAILED", c.drain(pending.handle!!).status)
    }

    @Test fun eventInvalidationWhilePostUnresolvedIsTargeted() {
        val c = Case()
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val finished = CountDownLatch(1)
        c.timing.onPost = { entered.countDown(); waitFor(release); false }
        c.onInvoke = { complete ->
            c.f.clock.onSample = {
                c.f.clock.onSample = null
                // The callback is still in the neutral scheduling seam.
                c.f.state.beginLiveEvent("F1_EVENT")
                c.f.state.endLiveEvent()
            }
            Thread { try { complete(null, Any()) } finally { finished.countDown() } }.start()
            waitFor(entered)
        }
        val old = try { c.start() } finally { release.countDown() }
        waitFor(finished)
        assertEquals("B_FACTORY_REAL_REJECTED", c.drain(c.timing.timeoutHandle!!).status)
        assertEquals("CONSUMED", c.gate.stateName())
        assertEquals(1, c.invocations)
    }

    @Test fun replacedParentAndProfileAreUnaffectedByOldFailedCallback() {
        val c = Case()
        val old = c.start()
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val finished = CountDownLatch(1)
        val workerError = AtomicReference<Throwable?>()
        c.timing.onPost = { entered.countDown(); waitFor(release); false }
        Thread {
            try { c.callback!!(null, Any()) }
            catch (t: Throwable) { workerError.set(t) }
            finally { finished.countDown() }
        }.start()
        try {
            waitFor(entered)
            // The old callback has reserved facts but its drain post is unresolved.
            val newAuthority = c.f.profile() // supersession retires the exact old op
            assertEquals("B_FACTORY_INPUT_ISSUED", newAuthority.profile.status)
            val nextBinding = BOnlyExperimentBinding.isolatedTest(
                c.f.state, newAuthority.profile.record!!, c.readiness, Any(), Any(),
            )
            val nextGate = BOnlyExperimentGate.isolatedTest(nextBinding)
            release.countDown()
            waitFor(finished)
            assertNull(workerError.get())
            assertEquals("B_FACTORY_REAL_REJECTED", c.drain(old.handle!!).status)
            assertEquals("ARMED", nextGate.stateName())
            val nextBridge = BOnlyRealFactoryBridge.isolatedTest(c.f.state, nextGate,
                BOnlyRealCall { _, complete -> complete(null, Any()) }, Timing())
            val next = nextBridge.attempt(
                newAuthority.profile.handle!!, newAuthority.profile.record!!,
                newAuthority.parent.handle!!, newAuthority.parent.record!!,
                c.f::read, c.readiness, nextBinding,
            )
            assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", next.status)
            assertEquals("CONSUMED", nextGate.stateName())
            assertEquals("CONSUMED", c.gate.stateName())
        } finally {
            release.countDown()
        }
    }

    @Test fun callbackThenThrowWhileSchedulingUnresolvedNeverCompletes() {
        val c = Case()
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val finished = CountDownLatch(1)
        c.timing.onPost = { entered.countDown(); waitFor(release); true }
        c.onInvoke = { complete ->
            Thread { try { complete(null, Any()) } finally { finished.countDown() } }.start()
            waitFor(entered)
            throw IllegalStateException("secret-invoker")
        }
        val r = try { c.start() } finally { release.countDown() }
        waitFor(finished)
        assertEquals("B_FACTORY_REAL_FAILED", r.status)
        assertEquals("INVOCATION_EXCEPTION", r.reason)
        c.assertComparatorCleared()
        c.assertHandoffClosedWithoutFacts()
        assertEquals("CONSUMED", c.gate.stateName())
    }

    @Test fun sameAtomicCellMakesFailureOrCompletionTheOnlyWinner() {
        val handoff = BOnlyScheduledCallbackHandoff()
        val facts = BOnlyCallbackFacts(false, true, false, true)
        assertEquals(BOnlyReservation.RESERVED, handoff.reserve(facts))
        val exact = handoff.candidateFacts()!!
        assertEquals(BOnlyScheduledCallbackHandoff.Completion.UNRESOLVED,
            handoff.complete(exact))
        assertTrue(handoff.schedulingFailed())
        assertEquals(BOnlyScheduledCallbackHandoff.Completion.SCHEDULING_FAILED,
            handoff.complete(exact))
        assertNull(handoff.candidateFacts())
        assertFalse(handoff.payloadRetained())
        assertEquals(BOnlyReservation.DROPPED_STALE, handoff.reserve(facts))
        handoff.retire()
        assertEquals("CLOSED", handoff.stateName())

        val inverse = BOnlyScheduledCallbackHandoff()
        assertEquals(BOnlyReservation.RESERVED, inverse.reserve(facts))
        val inverseFacts = inverse.candidateFacts()!!
        assertTrue(inverse.schedulingSucceeded())
        assertEquals(BOnlyScheduledCallbackHandoff.Completion.COMPLETED,
            inverse.complete(inverseFacts))
        assertFalse(inverse.schedulingFailed())
        inverse.retire()
        assertFalse(inverse.payloadRetained())
        assertEquals("CLOSED", inverse.stateName())
    }
    @Test fun earlyDeliveryBeforeScheduleReturnTrueFailsWithoutReopening() {
        val c = Case()
        val pending = c.start()
        assertEquals("B_FACTORY_REAL_PENDING", pending.status)
        var early: BOnlyRealOperationResult? = null
        c.timing.onPost = { delivery ->
            early = delivery.deliver(c.f.state)
            true
        }
        c.callback!!(null, Any())
        assertEquals("B_FACTORY_REAL_FAILED", early!!.status)
        assertEquals("CALLBACK_DRAIN_SCHEDULING_FAILED", early!!.reason)
        assertEquals("B_FACTORY_REAL_FAILED", c.drain(pending.handle!!).status)
        assertEquals(1, c.timing.posts)
        assertNull(c.timing.queued!!.deliver(c.f.state))
        c.callback!!(null, Any())
        assertEquals(1, c.timing.posts)
        c.assertComparatorCleared()
        c.assertHandoffClosedWithoutFacts()
        assertEquals("CONSUMED", c.gate.stateName())
        assertEquals(1, c.invocations)
    }

    @Test fun earlyDeliveryFollowedByFalseOrExceptionCannotRescue() {
        for (throws in listOf(false, true)) {
            val c = Case()
            val pending = c.start()
            c.timing.onPost = { delivery ->
                assertEquals("CALLBACK_DRAIN_SCHEDULING_FAILED",
                    delivery.deliver(c.f.state)!!.reason)
                if (throws) throw IllegalStateException("secret early post")
                false
            }
            c.callback!!(null, Any())
            assertEquals("CALLBACK_DRAIN_SCHEDULING_FAILED",
                c.drain(pending.handle!!).reason)
            assertEquals(1, c.timing.posts)
            assertNull(c.timing.queued!!.deliver(c.f.state))
            assertFalse(c.drain(pending.handle!!).toString().contains("secret early post"))
            c.assertComparatorCleared()
            c.assertHandoffClosedWithoutFacts()
            assertEquals("CONSUMED", c.gate.stateName())
        }
    }

    @Test fun acceptedPostBeforePublicationStillCountsAsEarlyDelivery() {
        val handoff = BOnlyScheduledCallbackHandoff()
        val facts = BOnlyCallbackFacts(false, true, false, true)
        assertEquals(BOnlyReservation.RESERVED, handoff.reserve(facts))
        val delivery = BOnlyRealDrainDelivery(handoff, BOnlyRealOperationHandle.issue(Any()))
        val queued = mutableListOf<BOnlyRealDrainDelivery>()
        // The post has returned true, but the callback has not linearized publication.
        assertTrue(queued.add(delivery))
        assertEquals(BOnlyScheduledCallbackHandoff.Delivery.EARLY_FAILED,
            handoff.admitDelivery())
        assertFalse(handoff.schedulingSucceeded())
        assertFalse(handoff.schedulingFailed())
        assertEquals("SCHEDULING_FAILED", handoff.stateName())
        assertFalse(handoff.payloadRetained())
        assertEquals(BOnlyScheduledCallbackHandoff.Delivery.STALE,
            handoff.admitDelivery())
        assertSame(delivery, queued.single())
    }

    @Test fun queuedPostPublicationDeliveryCompletesWithoutSecondDrain() {
        val c = Case()
        val pending = c.start()
        assertEquals("B_FACTORY_REAL_PENDING", pending.status)
        c.callback!!(null, Any())
        assertEquals(1, c.timing.posts)
        val delivered = c.timing.queued!!.deliver(c.f.state)
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", delivered!!.status)
        assertFalse(delivered.executionAuthorized)
        assertNull(c.timing.queued!!.deliver(c.f.state))
        c.assertComparatorCleared()
        c.assertHandoffClosedWithoutFacts()
    }

    @Test fun synchronousCallbackWithQueuedDeliveryUsesStartReconcile() {
        val c = Case()
        c.onInvoke = { it(null, Any()) }
        val result = c.start()
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", result.status)
        assertEquals(1, c.timing.posts)
        assertNull(c.timing.queued!!.deliver(c.f.state))
        c.assertComparatorCleared()
        c.assertHandoffClosedWithoutFacts()
    }

    @Test fun earlyNoticeWhileIssuingRecordsFailureBeforeBusyOwnerDrain() {
        val c = Case()
        var early: BOnlyRealOperationResult? = null
        c.timing.onPost = { delivery ->
            early = delivery.deliver(c.f.state)
            true
        }
        c.onInvoke = { it(null, Any()) }
        val result = c.start()
        assertEquals("OPERATION_IN_FLIGHT", early!!.reason)
        assertEquals("B_FACTORY_REAL_FAILED", result.status)
        assertEquals("CALLBACK_DRAIN_SCHEDULING_FAILED", result.reason)
        assertEquals("CONSUMED", c.gate.stateName())
        assertEquals(1, c.invocations)
        assertEquals(1, c.timing.posts)
        c.assertComparatorCleared()
        c.assertHandoffClosedWithoutFacts()
    }

    @Test fun queuedOldDeliveryAfterEventAndProfileReplacementIsStale() {
        val c = Case()
        val pending = c.start()
        c.callback!!(null, Any())
        val old = c.timing.queued!!
        c.f.state.beginLiveEvent("F5_SUPERSEDED")
        c.f.state.endLiveEvent()
        val next = c.f.profile()
        val before = c.f.state.javaClass.getDeclaredField("currentBProfile")
            .also { it.isAccessible = true }.get(c.f.state)
        assertNull(old.deliver(c.f.state))
        assertSame(before, c.f.state.javaClass.getDeclaredField("currentBProfile")
            .also { it.isAccessible = true }.get(c.f.state))
        assertEquals("B_FACTORY_REAL_REJECTED", c.drain(pending.handle!!).status)
        assertEquals("CONSUMED", c.gate.stateName())
        val binding = BOnlyExperimentBinding.isolatedTest(
            c.f.state, next.profile.record!!, c.readiness, Any(), Any())
        val gate = BOnlyExperimentGate.isolatedTest(binding)
        val timing = Timing()
        val bridge = BOnlyRealFactoryBridge.isolatedTest(
            c.f.state, gate, BOnlyRealCall { _, done -> done(null, Any()) }, timing)
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY",
            bridge.attempt(next.profile.handle!!, next.profile.record!!,
                next.parent.handle!!, next.parent.record!!,
                c.f::read, c.readiness, binding).status)
        assertEquals("CONSUMED", gate.stateName())
        assertNull(old.deliver(c.f.state))
    }

    @Test fun deliveryObjectCapturesOnlyExactNeutralCellAndHandle() {
        val c = Case()
        c.start()
        c.callback!!(null, Any())
        val delivery = c.timing.queued!!
        val names = delivery.javaClass.declaredFields
            .filterNot { java.lang.reflect.Modifier.isStatic(it.modifiers) }
            .map { it.name }.toSet()
        assertEquals(setOf("handoff", "handle"), names)
        val operation = c.f.state.javaClass.getDeclaredField("currentBRealOperation")
            .also { it.isAccessible = true }.get(c.f.state)!!
        val handoff = operation.javaClass.getDeclaredField("handoff")
            .also { it.isAccessible = true }.get(operation)
        val cell = delivery.javaClass.getDeclaredField("handoff")
            .also { it.isAccessible = true }.get(delivery)
        assertSame(handoff, cell)
        assertSame(c.timing.queued!!.handle,
            operation.javaClass.getDeclaredField("handle")
                .also { it.isAccessible = true }.get(operation))
    }

}
