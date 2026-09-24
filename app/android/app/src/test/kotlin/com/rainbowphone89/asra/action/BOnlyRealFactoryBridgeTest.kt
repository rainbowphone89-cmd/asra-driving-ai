package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test

class BOnlyRealFactoryBridgeTest {
    private class Timing(var main: Boolean = true) : BOnlyRealTiming {
        val drains = mutableListOf<BOnlyRealOperationHandle>()
        val timeouts = mutableListOf<BOnlyRealOperationHandle>()
        var onTimeout: (() -> Unit)? = null
        override fun onMain() = main
        override fun scheduleDrain(handle: BOnlyRealOperationHandle): Boolean {
            drains.add(handle); return true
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

}
