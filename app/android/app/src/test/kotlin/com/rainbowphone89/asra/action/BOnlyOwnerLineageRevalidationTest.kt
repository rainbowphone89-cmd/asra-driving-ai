package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.atomic.AtomicReference

/** Actual injected context predicates drive both preconsume owner transitions. */
class BOnlyOwnerLineageRevalidationTest {
    private class Timing : BOnlyRealTiming {
        var checks = 0
        var atCheck: (Int) -> Unit = {}
        var allowed = true
        var timeoutCount = 0
        var timeoutHandle: BOnlyRealOperationHandle? = null
        override fun onMain(): Boolean {
            checks++
            atCheck(checks)
            return allowed
        }
        override fun scheduleDrain(delivery: BOnlyRealDrainDelivery) = true
        override fun scheduleTimeout(handle: BOnlyRealOperationHandle, delayMillis: Long): Boolean {
            timeoutCount++
            timeoutHandle = handle
            return true
        }
    }

    private class Case {
        val fixture = BOnlyRealBridgeFixture().Fixture()
        val original = fixture.profile()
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
                fixture.state, original.profile.record!!, readiness, Any(), Any(),
            )
            gate = BOnlyExperimentGate.isolatedTest(binding)
            bridge = BOnlyRealFactoryBridge.isolatedTest(
                fixture.state, gate, BOnlyRealCall { _, _ -> calls++ }, timing,
            )
        }

        fun start() = bridge.attempt(
            original.profile.handle!!, original.profile.record!!,
            original.parent.handle!!, original.parent.record!!,
            fixture::read, readiness, binding,
        )

        fun event() {
            fixture.state.beginLiveEvent("F2R_CONTEXT_EVENT")
            fixture.state.endLiveEvent()
        }

        fun ownerField(name: String): Any? {
            val field = fixture.state.javaClass.getDeclaredField(name)
            field.isAccessible = true
            return field.get(fixture.state)
        }

        fun assertNoInstallation() {
            assertNull(ownerField("currentBRealOperation"))
            assertNull(ownerField("consumedBProfile"))
            assertEquals(0, timing.timeoutCount)
            assertEquals("ARMED", gate.stateName())
            assertEquals(0, calls)
        }

        fun newProfileSucceeds(next: BOnlyRealBridgeFixture.Authority) {
            val newBinding = BOnlyExperimentBinding.isolatedTest(
                fixture.state, next.profile.record!!, readiness, Any(), Any(),
            )
            val newGate = BOnlyExperimentGate.isolatedTest(newBinding)
            var newCalls = 0
            val newBridge = BOnlyRealFactoryBridge.isolatedTest(
                fixture.state, newGate, BOnlyRealCall { _, completion ->
                    newCalls++
                    completion(null, Any())
                }, Timing(),
            )
            val result = newBridge.attempt(
                next.profile.handle!!, next.profile.record!!,
                next.parent.handle!!, next.parent.record!!,
                fixture::read, readiness, newBinding,
            )
            assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", result.status)
            assertEquals("CONSUMED", newGate.stateName())
            assertEquals(1, newCalls)
            assertEquals("ARMED", gate.stateName())
            assertEquals(0, calls)
        }
    }

    @Test fun preinstallEventReturningTrueCannotInstallStaleProfile() {
        val c = Case()
        c.timing.atCheck = { if (it == 3) c.event() }
        val result = c.start()
        assertEquals("B_FACTORY_REAL_REJECTED", result.status)
        assertEquals("FINAL_PREFLIGHT_REJECTED", result.reason)
        assertNull(result.handle)
        c.assertNoInstallation()
    }

    @Test fun preinstallEventAndReplacementInsidePredicateLeaveFreshProfileUsable() {
        val c = Case()
        var replacement: BOnlyRealBridgeFixture.Authority? = null
        c.timing.atCheck = { if (it == 3) {
            c.event()
            replacement = c.fixture.profile()
        } }
        val old = c.start()
        assertEquals("B_FACTORY_REAL_REJECTED", old.status)
        assertEquals("FINAL_PREFLIGHT_REJECTED", old.reason)
        assertNull(old.handle)
        assertSame(replacement!!.profile.record, c.ownerField("currentBProfile")?.let {
            val field = it.javaClass.getDeclaredField("record")
            field.isAccessible = true
            field.get(it)
        })
        c.assertNoInstallation()
        c.timing.atCheck = {}
        c.newProfileSucceeds(replacement!!)
        assertEquals("B_FACTORY_REAL_REJECTED", c.start().status)
    }

    @Test fun preinstallFalseAndExceptionRejectWithoutInstallation() {
        val refused = Case()
        refused.timing.atCheck = { if (it == 3) refused.timing.allowed = false }
        val a = refused.start()
        assertEquals("FINAL_PREFLIGHT_REJECTED", a.reason)
        refused.assertNoInstallation()
        refused.timing.allowed = true
        refused.timing.atCheck = {}
        assertEquals("B_FACTORY_REAL_PENDING", refused.start().status)
        assertEquals(1, refused.calls)

        val thrown = Case()
        thrown.timing.atCheck = { if (it == 3) throw IllegalStateException("secret context") }
        val b = thrown.start()
        assertEquals("B_FACTORY_REAL_REJECTED", b.status)
        assertEquals("FINAL_PREFLIGHT_REJECTED", b.reason)
        assertFalse(b.toString().contains("secret context"))
        thrown.assertNoInstallation()
    }

    @Test fun postinstallEventReturningTrueRetiresOldWithoutConsumingGate() {
        val c = Case()
        var operation: Any? = null
        c.timing.atCheck = { if (it == 4) {
            operation = c.ownerField("currentBRealOperation")
            c.event()
        } }
        val old = c.start()
        assertEquals("B_FACTORY_REAL_REJECTED", old.status)
        assertEquals("OPERATION_INVALIDATED", old.reason)
        assertNotNull(operation)
        assertNull(c.ownerField("currentBRealOperation"))
        assertEquals("ARMED", c.gate.stateName())
        assertEquals(0, c.calls)
        val handoffField = operation!!.javaClass.getDeclaredField("handoff")
        handoffField.isAccessible = true
        assertEquals("CLOSED", (handoffField.get(operation) as BOnlyScheduledCallbackHandoff).stateName())
        val comparatorField = operation!!.javaClass.getDeclaredField("comparator")
        comparatorField.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val comparator = comparatorField.get(operation) as AtomicReference<Any?>
        assertNull(comparator.get())
        assertEquals("B_FACTORY_REAL_REJECTED",
            c.fixture.state.drainBOnlyRealOperation(c.timing.timeoutHandle!!).status)
        c.newProfileSucceeds(c.fixture.profile())
    }

    @Test fun postinstallContextExceptionTerminalizesStillOwnedOperation() {
        val c = Case()
        var captured: Any? = null
        c.timing.atCheck = { if (it == 4) {
            captured = c.ownerField("currentBRealOperation")
            throw IllegalStateException("secret context")
        } }
        val result = c.start()
        assertEquals("B_FACTORY_REAL_FAILED", result.status)
        assertEquals("CLOCK_OR_OPERATION_EXCEPTION", result.reason)
        assertFalse(result.toString().contains("secret context"))
        assertNull(c.ownerField("currentBRealOperation"))
        val operation = captured!!
        val handoffField = operation.javaClass.getDeclaredField("handoff")
        handoffField.isAccessible = true
        assertEquals("CLOSED", (handoffField.get(operation) as BOnlyScheduledCallbackHandoff).stateName())
        val comparatorField = operation.javaClass.getDeclaredField("comparator")
        comparatorField.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        assertNull((comparatorField.get(operation) as AtomicReference<Any?>).get())
        assertEquals("ARMED", c.gate.stateName())
        assertEquals(0, c.calls)
    }

    @Test fun stableContextsProceedToExistingSimulatedCall() {
        val c = Case()
        val result = c.start()
        assertEquals("B_FACTORY_REAL_PENDING", result.status)
        assertEquals(4, c.timing.checks)
        assertEquals("CONSUMED", c.gate.stateName())
        assertEquals(1, c.calls)
        assertEquals("B_FACTORY_REAL_REJECTED", c.start().status)
    }
}
