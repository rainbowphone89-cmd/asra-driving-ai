package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.atomic.AtomicReference

/** Isolated clock/readiness/receiver only; the production SDK entry is unreachable here. */
class BOnlyInstalledTerminalizationTest {
    private class Timing : BOnlyRealTiming {
        var main = true
        var onMainCheck: (() -> Unit)? = null
        var onTimeout: (BOnlyRealOperationHandle) -> Unit = {}
        var timeout: BOnlyRealOperationHandle? = null
        override fun onMain(): Boolean { onMainCheck?.invoke(); return main }
        override fun scheduleDrain(delivery: BOnlyRealDrainDelivery) = true
        override fun scheduleTimeout(handle: BOnlyRealOperationHandle, delayMillis: Long): Boolean {
            timeout = handle
            onTimeout(handle)
            return true
        }
    }

    private inner class Case {
        val fixture = BOnlyRealBridgeFixture().Fixture()
        val authority = fixture.profile()
        val controller = BOnlySdkReadiness.TestController.isolated()
        val readiness: BOnlySdkReadiness
        val binding: BOnlyExperimentBinding
        val gate: BOnlyExperimentGate
        val timing = Timing()
        var calls = 0
        val bridge: BOnlyRealFactoryBridge

        init {
            val token = controller.beginInitialization(fixture.state)
            assertTrue(controller.completed(token, true))
            readiness = controller.attach(fixture.state)!!
            binding = BOnlyExperimentBinding.isolatedTest(
                fixture.state, authority.profile.record!!, readiness, Any(), Any(),
            )
            gate = BOnlyExperimentGate.isolatedTest(binding)
            bridge = BOnlyRealFactoryBridge.isolatedTest(
                fixture.state, gate, BOnlyRealCall { _, _ -> calls++ }, timing,
            )
        }

        fun start() = bridge.attempt(
            authority.profile.handle!!, authority.profile.record!!,
            authority.parent.handle!!, authority.parent.record!!,
            fixture::read, readiness, binding,
        )
        fun drain(handle: BOnlyRealOperationHandle) = fixture.state.drainBOnlyRealOperation(handle)

        private fun operation(): Any {
            val field = fixture.state.javaClass.getDeclaredField("currentBRealOperation")
            field.isAccessible = true
            return field.get(fixture.state)!!
        }

        fun assertTerminal(operation: Any = operation()) {
            val phaseField = operation.javaClass.getDeclaredField("phase")
            phaseField.isAccessible = true
            val phase = phaseField.get(operation) as BOnlyOperationPhase
            assertEquals("FAILED", phase.state)
            val comparatorField = operation.javaClass.getDeclaredField("comparator")
            comparatorField.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            val comparator = comparatorField.get(operation) as AtomicReference<Any?>
            assertNull(comparator.get())
            val handoffField = operation.javaClass.getDeclaredField("handoff")
            handoffField.isAccessible = true
            val handoff = handoffField.get(operation) as BOnlyScheduledCallbackHandoff
            assertEquals("CLOSED", handoff.stateName())
            assertFalse(handoff.payloadRetained())
            assertEquals("ARMED", gate.stateName())
            assertEquals(0, calls)
        }

        /** Recreate the D-129 historical orphan state only to exercise delivered drains. */
        fun seedAbandonedInstalledAfterFailure(): Any {
            val operation = operation()
            val phaseField = operation.javaClass.getDeclaredField("phase")
            phaseField.isAccessible = true
            val phase = phaseField.get(operation) as BOnlyOperationPhase
            val stateField = phase.javaClass.getDeclaredField("state")
            stateField.isAccessible = true
            stateField.set(phase, "INSTALLED")
            val comparatorField = operation.javaClass.getDeclaredField("comparator")
            comparatorField.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            val comparator = comparatorField.get(operation) as AtomicReference<Any?>
            comparator.set(fixture.trip)
            return operation
        }
    }

    @Test fun readinessLossInTimeoutAndAfterFinalClockAreTerminal() {
        val timeout = Case()
        timeout.timing.onTimeout = { timeout.controller.loseForeground() }
        val a = timeout.start()
        assertEquals("B_FACTORY_REAL_FAILED", a.status)
        assertEquals("PRE_CONSUME_READINESS_OR_CONTEXT_INVALID", a.reason)
        timeout.assertTerminal()
        assertEquals("B_FACTORY_REAL_FAILED", timeout.drain(a.handle!!).status)
        assertEquals("B_FACTORY_REAL_REJECTED", timeout.start().status)

        val clock = Case()
        clock.timing.onTimeout = {
            clock.fixture.clock.onSample = {
                clock.fixture.clock.onSample = null
                clock.controller.loseForeground()
            }
        }
        val b = clock.start()
        assertEquals("B_FACTORY_REAL_FAILED", b.status)
        assertEquals("PRE_CONSUME_READINESS_OR_CONTEXT_INVALID", b.reason)
        clock.assertTerminal()
        assertEquals(10L, clock.fixture.clock.now)
    }

    @Test fun readinessInvalidatedInLastContextCheckNeverConsumesGate() {
        val c = Case()
        c.timing.onTimeout = {
            c.timing.onMainCheck = {
                c.timing.onMainCheck = null
                c.controller.loseForeground()
            }
        }
        val r = c.start()
        assertEquals("B_FACTORY_REAL_FAILED", r.status)
        assertEquals("PRE_CONSUME_READINESS_OR_CONTEXT_INVALID", r.reason)
        c.assertTerminal()
    }

    @Test fun contextRefusalAfterInstallAndRestorationCannotRetry() {
        val c = Case()
        c.timing.onTimeout = { c.timing.main = false }
        val r = c.start()
        assertEquals("B_FACTORY_REAL_FAILED", r.status)
        assertEquals("PRE_CONSUME_READINESS_OR_CONTEXT_INVALID", r.reason)
        c.assertTerminal()
        c.timing.main = true
        assertEquals("B_FACTORY_REAL_REJECTED", c.start().status)
        assertEquals("ARMED", c.gate.stateName())
    }

    @Test fun deliveredDrainClosesAbandonedInstalledBeforeAtAndAfterDeadline() {
        for (offset in listOf(-1L, 0L, 1L)) {
            val c = Case()
            c.timing.onTimeout = { c.controller.loseForeground() }
            val old = c.start()
            val operation = c.seedAbandonedInstalledAfterFailure()
            c.fixture.clock.now = c.authority.profile.record!!.deadlineMonotonicNanos + offset
            val closed = c.drain(old.handle!!)
            assertEquals("B_FACTORY_REAL_FAILED", closed.status)
            assertEquals(if (offset < 0) "PRE_CONSUME_READINESS_OR_CONTEXT_INVALID"
                else "DEADLINE_OR_CLOCK_INVALID", closed.reason)
            c.assertTerminal(operation)
        }
    }

    @Test fun reentrantStartDrainCannotCloseOrConsumeBeforeOwnerAdvances() {
        val c = Case()
        c.timing.onTimeout = { handle ->
            val early = c.drain(handle)
            assertEquals("B_FACTORY_REAL_REJECTED", early.status)
            assertEquals("OPERATION_IN_FLIGHT", early.reason)
            assertEquals("ARMED", c.gate.stateName())
        }
        val pending = c.start()
        assertEquals("B_FACTORY_REAL_PENDING", pending.status)
        assertEquals("CONSUMED", c.gate.stateName())
        assertEquals(1, c.calls)
    }

    @Test fun staleHandleAndEventReplacementCannotTouchNewAuthority() {
        val c = Case()
        var oldHandle: BOnlyRealOperationHandle? = null
        c.timing.onTimeout = { handle ->
            oldHandle = handle
            assertEquals("B_FACTORY_REAL_REJECTED",
                c.drain(BOnlyRealOperationHandle.issue(Any())).status)
            c.fixture.state.beginLiveEvent("F2_REPLACEMENT")
            c.fixture.state.endLiveEvent()
        }
        val old = c.start()
        assertNotEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", old.status)
        assertEquals("ARMED", c.gate.stateName())
        assertEquals(0, c.calls)
        assertEquals("B_FACTORY_REAL_REJECTED", c.drain(oldHandle!!).status)
        val next = c.fixture.profile()
        val binding = BOnlyExperimentBinding.isolatedTest(
            c.fixture.state, next.profile.record!!, c.readiness, Any(), Any(),
        )
        val nextGate = BOnlyExperimentGate.isolatedTest(binding)
        val nextTiming = Timing()
        val nextBridge = BOnlyRealFactoryBridge.isolatedTest(
            c.fixture.state, nextGate,
            BOnlyRealCall { _, callback -> callback(null, Any()) }, nextTiming,
        )
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY",
            nextBridge.attempt(next.profile.handle!!, next.profile.record!!,
                next.parent.handle!!, next.parent.record!!,
                c.fixture::read, c.readiness, binding).status)
        assertEquals("B_FACTORY_REAL_REJECTED", c.drain(oldHandle!!).status)
        assertEquals("ARMED", c.gate.stateName())
        assertEquals("CONSUMED", nextGate.stateName())
        assertEquals(0, c.calls)
    }

    @Test fun readinessLossDuringClockWithParentReplacementDoesNotFailFreshProfile() {
        val c = Case()
        c.timing.onTimeout = {
            c.fixture.clock.onSample = {
                c.fixture.clock.onSample = null
                c.fixture.state.beginLiveEvent("F2_SUPERSESSION")
                c.fixture.state.endLiveEvent()
            }
        }
        val old = c.start()
        assertNotEquals("B_FACTORY_REAL_FAILED", old.status)
        assertEquals("ARMED", c.gate.stateName())
        assertEquals(0, c.calls)
        val fresh = c.fixture.profile()
        val binding = BOnlyExperimentBinding.isolatedTest(
            c.fixture.state, fresh.profile.record!!, c.readiness, Any(), Any(),
        )
        val freshGate = BOnlyExperimentGate.isolatedTest(binding)
        val bridge = BOnlyRealFactoryBridge.isolatedTest(
            c.fixture.state, freshGate, BOnlyRealCall { _, done -> done(null, Any()) }, Timing(),
        )
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY",
            bridge.attempt(fresh.profile.handle!!, fresh.profile.record!!,
                fresh.parent.handle!!, fresh.parent.record!!,
                c.fixture::read, c.readiness, binding).status)
        assertEquals("ARMED", c.gate.stateName())
    }
}
