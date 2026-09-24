package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.Modifier
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import com.kakaomobility.knsdk.KNRouteAvoidOption
import com.kakaomobility.knsdk.KNRoutePriority

class BOnlyRealFactoryBridgeTest {
    private class Timing(var main: Boolean = true) : BOnlyRealTiming {
        val drains = mutableListOf<BOnlyRealOperationHandle>()
        val timeouts = mutableListOf<BOnlyRealOperationHandle>()
        var onTimeout: (() -> Unit)? = null
        var onMainHook: (() -> Unit)? = null
        override fun onMain(): Boolean { onMainHook?.invoke(); return main }
        override fun scheduleDrain(delivery: BOnlyRealDrainDelivery): Boolean {
            drains.add(delivery.handle); return true
        }
        override fun scheduleTimeout(handle: BOnlyRealOperationHandle, delayMillis: Long): Boolean {
            timeouts.add(handle); onTimeout?.invoke(); return true
        }
    }
    private inner class Case {
        val f = BOnlyRealBridgeFixture().Fixture()
        val authority = f.profile()
        val controller = BOnlySdkReadiness.TestController.isolated()
        val ready: BOnlySdkReadiness
        val binding: BOnlyExperimentBinding
        val gate: BOnlyExperimentGate
        val timing = Timing()
        var calls = 0
        var callback: ((Any?,Any?) -> Unit)? = null
        var onInvoke: ((Any?,Any?) -> Unit) -> Unit = {}
        val bridge: BOnlyRealFactoryBridge
        init {
            val token = controller.beginInitialization(f.state)
            assertTrue(controller.completed(token, true))
            ready = controller.attach(f.state)!!
            binding = BOnlyExperimentBinding.isolatedTest(
                f.state, authority.profile.record!!, ready, Any(), Any(),
            )
            gate = BOnlyExperimentGate.isolatedTest(binding)
            bridge = BOnlyRealFactoryBridge.isolatedTest(
                f.state, gate,
                BOnlyRealCall { graph, completion ->
                    calls++
                    assertEquals(0, graph.vias.size)
                    assertNull(graph.csId)
                    assertNotSame(f.trip, graph.origin)
                    assertNotSame(f.trip, graph.destination)
                    callback = completion
                    onInvoke(completion)
                }, timing,
            )
        }
        fun start() = bridge.attempt(
            authority.profile.handle!!, authority.profile.record!!,
            authority.parent.handle!!, authority.parent.record!!,
            f::read, ready, binding,
        )
        fun drain(handle: BOnlyRealOperationHandle) = f.state.drainBOnlyRealOperation(handle)
    }

    @Test fun simulatedSuccessAndDistinctTypedEvidence() {
        val c = Case()
        c.onInvoke = { it(null, Any()) }
        val r = c.start()
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", r.status)
        assertEquals("REAL_BRIDGE_DIAGNOSTIC_ONLY", r.evidence)
        assertEquals("CONSUMED", c.gate.stateName())
        assertEquals(1, c.calls)
        assertEquals(1, c.timing.timeouts.size)
        assertEquals(1, c.timing.drains.size)
        assertFalse(r.factoryAcceptanceProven)
        assertFalse(r.planningDispatch)
        assertEquals("OFF", r.fuelExecution)
        assertEquals("SAME_CONTEXT_UNPROVEN", r.sameContext)
        assertEquals("UNPROVEN", r.atomicity)
        assertFalse(r.toString().contains("goal"))
        assertNotEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", c.start().status)
        assertEquals(1, c.calls)
        assertEquals("B_FACTORY_REAL_REJECTED", c.drain(BOnlyRealOperationHandle.issue(Any())).status)
    }

    @Test fun provisionalCallbackThenThrowCannotPublish() {
        val c = Case()
        c.onInvoke = { it(null, Any()); throw IllegalStateException("secret") }
        val r = c.start()
        assertEquals("B_FACTORY_REAL_FAILED", r.status)
        assertEquals("INVOCATION_EXCEPTION", r.reason)
        assertEquals("CONSUMED", c.gate.stateName())
        c.callback!!(null, Any())
        assertEquals("B_FACTORY_REAL_FAILED", c.drain(r.handle!!).status)
        assertEquals(1, c.calls)
        assertFalse(r.toString().contains("secret"))
    }

    @Test fun noCallbackDeadlineAndNoRefund() {
        val c = Case()
        val r = c.start()
        assertEquals("B_FACTORY_REAL_PENDING", r.status)
        assertEquals(0, c.timing.drains.size)
        c.f.clock.now = c.authority.profile.record!!.deadlineMonotonicNanos
        assertEquals("B_FACTORY_REAL_FAILED", c.drain(r.handle!!).status)
        assertEquals("CONSUMED", c.gate.stateName())
        c.callback!!(null, Any())
        assertEquals(1, c.calls)
    }

    @Test fun aliasErrorAndUnexpectedCallbackContext() {
        for (test in 0..4) {
            val c = Case()
            c.onInvoke = { callback ->
                when (test) {
                    0 -> callback(null, c.f.trip)
                    1 -> callback(Any(), null)
                    2 -> callback(Any(), Any())
                    3 -> callback(null, null)
                    else -> { c.timing.main = false; callback(null, Any()); c.timing.main = true }
                }
            }
            val r = c.start()
            assertEquals("B_FACTORY_REAL_FAILED", r.status)
            assertEquals(listOf("ACTIVE_TRIP_ALIAS", "FACTORY_ERROR", "ERROR_WITH_TRIP",
                "MALFORMED_NULL_RESPONSE", "CONTEXT_NOT_APPROVED")[test], r.reason)
            assertEquals("CONSUMED", c.gate.stateName())
        }
    }

    @Test fun wrongSubmissionContextStaleReadinessAndUnavailableGate() {
        val c = Case()
        c.timing.main = false
        assertEquals("B_FACTORY_REAL_REJECTED", c.start().status)
        assertEquals("ARMED", c.gate.stateName())
        assertEquals(0, c.calls)
        c.timing.main = true
        c.controller.loseForeground()
        assertEquals("B_FACTORY_REAL_REJECTED", c.start().status)
        assertEquals(0, c.calls)
        val f = BOnlyRealBridgeFixture().Fixture()
        val a = f.profile()
        val controller = BOnlySdkReadiness.TestController.isolated()
        val token = controller.beginInitialization(f.state)
        controller.completed(token, true)
        val readiness = controller.attach(f.state)!!
        val binding = BOnlyExperimentBinding.isolatedTest(
            f.state, a.profile.record!!, readiness, Any(), Any(),
        )
        val gate = BOnlyExperimentGate.unavailableTestProcess()
        val bridge = BOnlyRealFactoryBridge.isolatedTest(
            f.state, gate, BOnlyRealCall { _, _ -> fail("unexpected call") }, Timing(),
        )
        val r = bridge.attempt(a.profile.handle!!, a.profile.record!!,
            a.parent.handle!!, a.parent.record!!, f::read, readiness, binding)
        assertEquals("B_FACTORY_REAL_FAILED", r.status)
        assertEquals("EXPERIMENT_GATE_UNAVAILABLE", r.reason)
        assertEquals("UNAVAILABLE", gate.stateName())
    }

    @Test fun delayedDuplicateAndEventInvalidateOnlyOriginal() {
        val c = Case()
        val r = c.start()
        assertEquals("B_FACTORY_REAL_PENDING", r.status)
        c.callback!!(null, Any())
        c.callback!!(null, c.f.trip)
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY",
            c.drain(r.handle!!).status)
        val d = Case()
        val pending = d.start()
        d.f.state.beginLiveEvent("TEST_EVENT")
        d.f.state.endLiveEvent()
        d.callback!!(null, Any())
        assertEquals("B_FACTORY_REAL_REJECTED", d.drain(pending.handle!!).status)
        assertEquals("CONSUMED", d.gate.stateName())
    }
    @Test fun capturedAAndPreparedGraphAreFreshAcrossSeparateOwners() {
        val a = Case()
        val b = Case()
        var originA: Any? = null
        var destinationA: Any? = null
        val first = BOnlyRealFactoryBridge.isolatedTest(
            a.f.state, a.gate,
            BOnlyRealCall { graph, cb ->
                originA = graph.origin
                destinationA = graph.destination
                cb(null, Any())
            }, a.timing,
        )
        val r = first.attempt(
            a.authority.profile.handle!!, a.authority.profile.record!!,
            a.authority.parent.handle!!, a.authority.parent.record!!,
            a.f::read, a.ready, a.binding,
        )
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", r.status)
        b.onInvoke = { it(null, Any()) }
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", b.start().status)
        assertNotNull(originA); assertNotNull(destinationA)
        assertNotSame(a.f.trip, originA)
        assertNotSame(a.f.trip, destinationA)
        assertEquals(0, a.authority.profile.record!!.submittedViasCount)
        assertEquals(0, b.authority.profile.record!!.submittedViasCount)
    }

    @Test fun lastClockReentryAndRollbackRejectBeforeConsume() {
        val event = Case()
        event.timing.onTimeout = { event.f.clock.onSample = {
            event.f.clock.onSample = null
            event.f.state.beginLiveEvent("REENTRY")
            event.f.state.endLiveEvent()
        } }
        assertNotEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", event.start().status)
        assertEquals(0, event.calls)
        assertEquals("ARMED", event.gate.stateName())

        val rollback = Case()
        rollback.f.clock.now = 0
        assertNotEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", rollback.start().status)
        assertEquals(0, rollback.calls)
        assertEquals("ARMED", rollback.gate.stateName())
    }

    @Test fun readinessLossBeforeNeutralDrainFailsClosedWithoutRefund() {
        val c = Case()
        val pending = c.start()
        assertEquals("B_FACTORY_REAL_PENDING", pending.status)
        c.callback!!(null, Any())
        c.controller.loseForeground()
        val after = c.drain(pending.handle!!)
        assertEquals("B_FACTORY_REAL_FAILED", after.status)
        assertEquals("READINESS_INVALID", after.reason)
        assertEquals("CONSUMED", c.gate.stateName())
        c.callback!!(null, Any())
        assertEquals(1, c.calls)
    }

    @Test fun twoBridgeInstancesShareTheOneGate() {
        val c = Case()
        c.onInvoke = { it(null, Any()) }
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", c.start().status)
        val second = BOnlyRealFactoryBridge.isolatedTest(
            c.f.state, c.gate, BOnlyRealCall { _, _ -> fail("second SDK entry") }, c.timing,
        )
        val again = second.attempt(
            c.authority.profile.handle!!, c.authority.profile.record!!,
            c.authority.parent.handle!!, c.authority.parent.record!!,
            c.f::read, c.ready, c.binding,
        )
        assertNotEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", again.status)
        assertEquals("CONSUMED", c.gate.stateName())
        assertEquals(1, c.calls)
    }

    private fun field(instance: Any, name: String): Any? =
        instance.javaClass.getDeclaredField(name).also { it.isAccessible = true }.get(instance)

    @Test fun sdkCallbackRetainsOnlyNarrowIngressAndSharesRetireCells() {
        val c = Case()
        val pending = c.start()
        assertEquals("B_FACTORY_REAL_PENDING", pending.status)
        val callback = c.callback!!
        val operation = field(c.f.state, "currentBRealOperation")!!
        val retained = generateSequence(callback.javaClass as Class<*>?) { it.superclass }
            .flatMap { it.declaredFields.asSequence() }
            .filterNot { Modifier.isStatic(it.modifiers) }
            .map { it.isAccessible = true; it.get(callback) }
            .filterNotNull().toList()
        val ingress = retained.single { it is BOnlyRealCallbackIngress }
        assertEquals(
            setOf("handoff", "comparator", "handle", "timing"),
            BOnlyRealCallbackIngress::class.java.declaredFields
                .filterNot { Modifier.isStatic(it.modifiers) }.map { it.name }.toSet(),
        )
        assertSame(field(operation, "handoff"), field(ingress, "handoff"))
        assertSame(field(operation, "comparator"), field(ingress, "comparator"))
        assertSame(field(operation, "handle"), field(ingress, "handle"))
        assertSame(c.timing, field(ingress, "timing"))
        assertFalse(retained.any { it === operation || it === c.f.state })
        c.f.state.beginLiveEvent("RETIRE")
        c.f.state.endLiveEvent()
        assertNull(field(c.f.state, "currentBRealOperation"))
        assertNull((field(ingress, "comparator") as AtomicReference<*>).get())
        callback(null, c.f.trip)
        assertEquals("CLOSED", (field(ingress, "handoff") as BOnlyScheduledCallbackHandoff).stateName())
        assertEquals("B_FACTORY_REAL_REJECTED", c.drain(pending.handle!!).status)
    }

    @Test fun callbackAlreadyReadingAWhenOwnerRetiresCannotPublishOrRetarget() {
        val c = Case()
        val pending = c.start()
        assertEquals("B_FACTORY_REAL_PENDING", pending.status)
        val comparator = field(field(c.f.state, "currentBRealOperation")!!, "comparator") as AtomicReference<*>
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val failure = AtomicReference<Throwable?>()
        c.timing.onMainHook = {
            entered.countDown()
            check(release.await(5, TimeUnit.SECONDS)) { "callback release timed out" }
        }
        val worker = Thread {
            try { c.callback!!(null, c.f.trip) }
            catch (error: Throwable) { failure.set(error) }
        }
        worker.start()
        try {
            assertTrue("callback did not reach the pause", entered.await(5, TimeUnit.SECONDS))
            c.f.state.beginLiveEvent("RETIRE_DURING_CALLBACK")
            c.f.state.endLiveEvent()
            assertNull(comparator.get())
        } finally {
            release.countDown()
            worker.join(5_000)
        }
        assertFalse("callback worker still running", worker.isAlive)
        assertNull(failure.get())
        assertEquals(0, c.timing.drains.size)
        assertEquals("B_FACTORY_REAL_REJECTED", c.drain(pending.handle!!).status)
        assertEquals("CONSUMED", c.gate.stateName())
    }

    @Test fun isolatedIngressPreservesAliasDistinctAndDuplicateOutcome() {
        val alias = Case()
        val a = alias.start()
        assertEquals("B_FACTORY_REAL_PENDING", a.status)
        alias.callback!!(null, alias.f.trip)
        alias.callback!!(null, Any())
        assertEquals("B_FACTORY_REAL_FAILED", alias.drain(a.handle!!).status)

        val distinct = Case()
        val d = distinct.start()
        assertEquals("B_FACTORY_REAL_PENDING", d.status)
        distinct.callback!!(null, Any())
        distinct.callback!!(null, distinct.f.trip)
        assertEquals(1, distinct.timing.drains.size)
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY",
            distinct.drain(d.handle!!).status)
        assertFalse(distinct.drain(d.handle!!).executionAuthorized)
    }

    @Test fun failedSchedulingAndThrownInvocationCloseRetainedCallback() {
        val failed = Case()
        failed.timing.main = true
        failed.timing.onMainHook = null
        val bridge = BOnlyRealFactoryBridge.isolatedTest(
            failed.f.state, failed.gate,
            BOnlyRealCall { _, completion ->
                failed.callback = completion
                completion(null, Any())
            },
            object : BOnlyRealTiming {
                override fun onMain() = true
                override fun scheduleDrain(delivery: BOnlyRealDrainDelivery): Boolean = false
                override fun scheduleTimeout(handle: BOnlyRealOperationHandle, delayMillis: Long) = true
            },
        )
        val r = bridge.attempt(
            failed.authority.profile.handle!!, failed.authority.profile.record!!,
            failed.authority.parent.handle!!, failed.authority.parent.record!!,
            failed.f::read, failed.ready, failed.binding,
        )
        assertEquals("B_FACTORY_REAL_FAILED", r.status)
        failed.callback!!(null, Any())
        assertEquals("B_FACTORY_REAL_FAILED", failed.drain(r.handle!!).status)

        val thrown = Case()
        thrown.onInvoke = { it(null, Any()); throw IllegalStateException("SDK failure") }
        val t = thrown.start()
        assertEquals("INVOCATION_EXCEPTION", t.reason)
        thrown.callback!!(null, Any())
        assertEquals("B_FACTORY_REAL_FAILED", thrown.drain(t.handle!!).status)
    }

    @Test fun oldCallbackCannotSubstituteReplacementAOrDisturbFreshProfile() {
        val c = Case()
        val pending = c.start()
        assertEquals("B_FACTORY_REAL_PENDING", pending.status)
        val callback = c.callback!!
        val oldOperation = field(c.f.state, "currentBRealOperation")!!
        val oldComparator = field(oldOperation, "comparator") as AtomicReference<*>
        assertSame(c.f.trip, oldComparator.get())
        val a2 = Any()
        val route2 = Any()
        val baseline = c.f.read()
        val generation = c.f.state.beginLaunch(
            c.f.destination, emptyList(),
            ActiveGuidanceRequestedRouteOptions(
                KNRoutePriority.values().first().toString(),
                KNRouteAvoidOption.KNRouteAvoidOption_None.value,
            ),
        )
        assertTrue(c.f.state.bindPendingTrip(generation, a2))
        assertTrue(c.f.state.onGuidanceStarted(
            a2, baseline.goal, baseline.vias, baseline.configuration,
        ))
        c.f.state.onLocation(c.f.location)
        val readA2 = {
            c.f.read().copy(
                tripLocalReference = a2,
                routeLocalReference = route2,
                rawRouteReferences = ActiveGuidanceRead.value(listOf(route2)),
            )
        }
        val freshParent = c.f.state.issueLivePlanningInputLease(100, readA2)
        assertEquals("LIVE_INPUT_LEASE_ISSUED", freshParent.status)
        val freshProfile = c.f.state.issueBFactoryMechanicsInput(
            freshParent.handle!!, freshParent.record!!, readA2,
        )
        assertEquals("B_FACTORY_INPUT_ISSUED", freshProfile.status)
        val installedProfile = field(c.f.state, "currentBProfile")
        assertNull(oldComparator.get())
        callback(null, a2)
        callback(null, c.f.trip)
        assertSame(installedProfile, field(c.f.state, "currentBProfile"))
        assertEquals(0, c.timing.drains.size)
        assertEquals("B_FACTORY_REAL_REJECTED", c.drain(pending.handle!!).status)
        assertEquals("CONSUMED", c.gate.stateName())
    }

    @Test fun drainSchedulerExceptionClosesFactsWithoutRetry() {
        val c = Case()
        var calls = 0
        val timing = object : BOnlyRealTiming {
            override fun onMain() = true
            override fun scheduleTimeout(handle: BOnlyRealOperationHandle, delayMillis: Long) = true
            override fun scheduleDrain(delivery: BOnlyRealDrainDelivery): Boolean {
                calls++
                throw IllegalStateException("scheduler rejected")
            }
        }
        val bridge = BOnlyRealFactoryBridge.isolatedTest(
            c.f.state, c.gate,
            BOnlyRealCall { _, callback ->
                c.callback = callback
                callback(null, Any())
            }, timing,
        )
        val r = bridge.attempt(
            c.authority.profile.handle!!, c.authority.profile.record!!,
            c.authority.parent.handle!!, c.authority.parent.record!!,
            c.f::read, c.ready, c.binding,
        )
        assertEquals("B_FACTORY_REAL_FAILED", r.status)
        assertEquals("CALLBACK_DRAIN_SCHEDULING_FAILED", r.reason)
        c.callback!!(null, Any())
        assertEquals(1, calls)
        assertEquals("B_FACTORY_REAL_FAILED", c.drain(r.handle!!).status)
    }

}
