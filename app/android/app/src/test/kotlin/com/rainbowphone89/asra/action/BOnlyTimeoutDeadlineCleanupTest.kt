package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.atomic.AtomicReference

/** Exact fake clock and scheduler. No sleep, Handler service or SDK invocation. */
class BOnlyTimeoutDeadlineCleanupTest {
    private class Timing : BOnlyRealTiming {
        data class Ticket(val handle: BOnlyRealOperationHandle, val delay: Long)
        val tickets = mutableListOf<Ticket>()
        val deliveries = mutableListOf<BOnlyRealDrainDelivery>()
        var onSchedule: (Int, BOnlyRealOperationHandle) -> Unit = { _, _ -> }
        var accept: (Int) -> Boolean = { true }
        override fun onMain() = true
        override fun scheduleDrain(delivery: BOnlyRealDrainDelivery): Boolean {
            deliveries.add(delivery)
            return true
        }
        override fun scheduleTimeout(handle: BOnlyRealOperationHandle, delayMillis: Long): Boolean {
            val index = tickets.size
            tickets.add(Ticket(handle, delayMillis))
            onSchedule(index, handle)
            return accept(index)
        }
    }

    private class Case(budget: Long = 10_900_000L, initialNow: Long = 10L) {
        val fixture = BOnlyRealBridgeFixture().Fixture(
            BOnlyRealBridgeFixture.Clock(initialNow),
        )
        val parent = fixture.state.issueLivePlanningInputLease(budget, fixture::read)
        val profile = fixture.state.issueBFactoryMechanicsInput(
            parent.handle!!, parent.record!!, fixture::read,
        )
        val controller = BOnlySdkReadiness.TestController.isolated()
        val readiness: BOnlySdkReadiness
        val binding: BOnlyExperimentBinding
        val gate: BOnlyExperimentGate
        val timing = Timing()
        var calls = 0
        var completion: ((Any?, Any?) -> Unit)? = null
        var immediateCallback = false
        val bridge: BOnlyRealFactoryBridge

        init {
            assertEquals("LIVE_INPUT_LEASE_ISSUED", parent.status)
            assertEquals("B_FACTORY_INPUT_ISSUED", profile.status)
            val token = controller.beginInitialization(fixture.state)
            assertTrue(controller.completed(token, true))
            readiness = controller.attach(fixture.state)!!
            binding = BOnlyExperimentBinding.isolatedTest(
                fixture.state, profile.record!!, readiness, Any(), Any(),
            )
            gate = BOnlyExperimentGate.isolatedTest(binding)
            bridge = BOnlyRealFactoryBridge.isolatedTest(
                fixture.state, gate, BOnlyRealCall { _, callback ->
                    calls++
                    completion = callback
                    if (immediateCallback) callback(null, Any())
                }, timing,
            )
        }
        val deadline get() = profile.record!!.deadlineMonotonicNanos
        fun start() = bridge.attempt(
            profile.handle!!, profile.record!!, parent.handle!!, parent.record!!,
            fixture::read, readiness, binding,
        )
        fun timer(index: Int) =
            fixture.state.drainBOnlyRealTimeout(timing.tickets[index].handle)
        fun publishAndAdmit(): BOnlyRealDrainDelivery {
            completion!!(null, Any())
            val delivery = timing.deliveries.single()
            assertEquals("OPERATION_IN_FLIGHT", delivery.deliver(fixture.state)!!.reason)
            return delivery
        }
        fun event() {
            fixture.state.beginLiveEvent("F3_TIMER_SUPERSEDED")
            fixture.state.endLiveEvent()
        }
        fun operation(): Any? {
            val field = fixture.state.javaClass.getDeclaredField("currentBRealOperation")
            field.isAccessible = true
            return field.get(fixture.state)
        }
        fun assertClosed(op: Any = operation()!!) {
            val phase = op.javaClass.getDeclaredField("phase").also { it.isAccessible = true }
                .get(op) as BOnlyOperationPhase
            assertEquals("FAILED", phase.state)
            val handoff = op.javaClass.getDeclaredField("handoff").also { it.isAccessible = true }
                .get(op) as BOnlyScheduledCallbackHandoff
            assertEquals("CLOSED", handoff.stateName())
            assertFalse(handoff.payloadRetained())
            @Suppress("UNCHECKED_CAST")
            val comparator = op.javaClass.getDeclaredField("comparator").also {
                it.isAccessible = true
            }.get(op) as AtomicReference<Any?>
            assertNull(comparator.get())
        }
        fun freshProfileSucceeds() {
            val next = fixture.profile()
            val nextBinding = BOnlyExperimentBinding.isolatedTest(
                fixture.state, next.profile.record!!, readiness, Any(), Any(),
            )
            val nextGate = BOnlyExperimentGate.isolatedTest(nextBinding)
            val nextBridge = BOnlyRealFactoryBridge.isolatedTest(
                fixture.state, nextGate,
                BOnlyRealCall { _, callback -> callback(null, Any()) }, Timing(),
            )
            assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY",
                nextBridge.attempt(next.profile.handle!!, next.profile.record!!,
                    next.parent.handle!!, next.parent.record!!,
                    fixture::read, readiness, nextBinding).status)
            assertEquals("CONSUMED", nextGate.stateName())
            assertEquals("CONSUMED", gate.stateName())
        }
    }

    @Test fun fractional109msAndNoCallbackRetainFutureThenCloseAtOriginalDeadline() {
        val c = Case()
        assertEquals("B_FACTORY_REAL_PENDING", c.start().status)
        assertEquals(11L, c.timing.tickets[0].delay) // old floor would have posted 10 ms
        c.fixture.clock.now = c.deadline - 800_000L
        assertEquals("B_FACTORY_REAL_PENDING", c.timer(0).status)
        assertEquals(2, c.timing.tickets.size)
        assertEquals(1L, c.timing.tickets[1].delay)
        assertEquals("B_FACTORY_REAL_REJECTED", c.timer(0).status)
        assertEquals(2, c.timing.tickets.size)
        val op = c.operation()!!
        c.fixture.clock.now = c.deadline
        assertEquals("DEADLINE_OR_CLOCK_INVALID", c.timer(1).reason)
        c.assertClosed(op)
        assertEquals("CONSUMED", c.gate.stateName())
        assertEquals(1, c.calls)
        assertEquals("B_FACTORY_REAL_REJECTED", c.timer(0).status)
    }

    @Test fun subMillisecondExactMillisecondAndOverflowSafeCeiling() {
        val sub = Case(budget = 999_999L)
        assertEquals("B_FACTORY_REAL_PENDING", sub.start().status)
        assertEquals(1L, sub.timing.tickets[0].delay)
        sub.fixture.clock.now = sub.deadline - 1L
        assertEquals("B_FACTORY_REAL_PENDING", sub.timer(0).status)
        assertEquals(1L, sub.timing.tickets[1].delay)
        val exact = Case(budget = 1_000_000L)
        assertEquals("B_FACTORY_REAL_PENDING", exact.start().status)
        assertEquals(1L, exact.timing.tickets[0].delay)
        val huge = Case(budget = Long.MAX_VALUE, initialNow = 0L)
        assertEquals("B_FACTORY_REAL_PENDING", huge.start().status)
        assertEquals(9_223_372_036_855L, huge.timing.tickets[0].delay)
    }

    @Test fun strictDeadlineMinusOneEqualityAndPlusOne() {
        for (offset in listOf(-1L, 0L, 1L)) {
            val c = Case()
            c.start()
            val op = c.operation()!!
            c.fixture.clock.now = c.deadline + offset
            val result = c.timer(0)
            if (offset < 0) {
                assertEquals("B_FACTORY_REAL_PENDING", result.status)
                assertEquals(2, c.timing.tickets.size)
                assertEquals("CONSUMED", c.gate.stateName())
            } else {
                assertEquals("B_FACTORY_REAL_FAILED", result.status)
                assertEquals("DEADLINE_OR_CLOCK_INVALID", result.reason)
                assertEquals(1, c.timing.tickets.size)
                c.assertClosed(op)
            }
        }
    }

    @Test fun initialRejectAndRearmRejectOrThrowCloseWithoutRefund() {
        val initial = Case()
        initial.timing.accept = { false }
        assertEquals("TIMEOUT_SCHEDULING_FAILED", initial.start().reason)
        initial.assertClosed()
        assertEquals("ARMED", initial.gate.stateName())
        assertEquals(0, initial.calls)
        for (throws in listOf(false, true)) {
            val c = Case()
            c.start()
            c.timing.accept = { if (throws && it == 1) throw IllegalStateException("secret timer")
                it != 1 }
            c.fixture.clock.now = c.deadline - 1L
            val result = c.timer(0)
            assertEquals("B_FACTORY_REAL_FAILED", result.status)
            assertEquals("TIMEOUT_REARM_FAILED", result.reason)
            assertFalse(result.toString().contains("secret timer"))
            c.assertClosed()
            assertEquals("CONSUMED", c.gate.stateName())
            assertEquals(1, c.calls)
            assertEquals("B_FACTORY_REAL_REJECTED", c.start().status)
        }
    }

    @Test fun synchronousInitialTimerDefersUntilAfterStartAndIssuingNeverReinvokes() {
        val initial = Case()
        initial.timing.onSchedule = { index, ticket ->
            if (index == 0) {
                val early = initial.fixture.state.drainBOnlyRealTimeout(ticket)
                assertEquals("OPERATION_IN_FLIGHT", early.reason)
            }
        }
        assertEquals("B_FACTORY_REAL_PENDING", initial.start().status)
        assertEquals(2, initial.timing.tickets.size)
        assertEquals(1, initial.calls)
        val oldOp = initial.operation()!!
        initial.fixture.clock.now = initial.deadline
        assertEquals("B_FACTORY_REAL_FAILED", initial.timer(1).status)
        initial.assertClosed(oldOp)

        val issuing = Case()
        issuing.timing.onSchedule = { _, _ -> }
        // A separate isolated invoker delivers the timer in the ISSUING phase.
        val hookedTiming = Timing()
        val hookedBridge = BOnlyRealFactoryBridge.isolatedTest(
            issuing.fixture.state, issuing.gate, BOnlyRealCall { _, _ ->
                issuing.calls++
                val inFlight = issuing.fixture.state.drainBOnlyRealTimeout(
                    hookedTiming.tickets[0].handle)
                assertEquals("OPERATION_IN_FLIGHT", inFlight.reason)
            }, hookedTiming,
        )
        val pending = hookedBridge.attempt(
            issuing.profile.handle!!, issuing.profile.record!!,
            issuing.parent.handle!!, issuing.parent.record!!,
            issuing.fixture::read, issuing.readiness, issuing.binding,
        )
        assertEquals("B_FACTORY_REAL_PENDING", pending.status)
        assertEquals(2, hookedTiming.tickets.size)
        issuing.fixture.clock.now = issuing.deadline
        assertEquals("B_FACTORY_REAL_FAILED",
            issuing.fixture.state.drainBOnlyRealTimeout(hookedTiming.tickets[1].handle).status)
        assertEquals(1, issuing.calls)
    }

    @Test fun synchronousRearmFailsClosedWithoutRecursiveSchedulingAndEarlySeriesIsBounded() {
        val c = Case()
        c.start()
        c.timing.onSchedule = { index, ticket ->
            if (index == 1) {
                assertEquals("OPERATION_IN_FLIGHT",
                    c.fixture.state.drainBOnlyRealTimeout(ticket).reason)
            }
        }
        c.fixture.clock.now = c.deadline - 1L
        assertEquals("TIMEOUT_REARM_FAILED", c.timer(0).reason)
        assertEquals(2, c.timing.tickets.size)
        c.assertClosed()
        val many = Case(budget = 100_000_000L)
        many.start()
        for (index in 0..8) {
            val result = many.timer(index)
            if (index < 8) assertEquals("B_FACTORY_REAL_PENDING", result.status)
            else assertEquals("TIMEOUT_REARM_FAILED", result.reason)
        }
        assertEquals(9, many.timing.tickets.size)
        many.assertClosed()
    }

    @Test fun supersessionDuringRearmCannotTouchFreshOwnerAndOldGenerationIsStale() {
        val c = Case()
        c.start()
        c.fixture.clock.now = c.deadline - 500_000L
        c.timing.onSchedule = { index, _ -> if (index == 1) c.event() }
        assertEquals("B_FACTORY_REAL_REJECTED", c.timer(0).status)
        assertEquals("CONSUMED", c.gate.stateName())
        assertEquals("B_FACTORY_REAL_REJECTED", c.timer(1).status)
        c.freshProfileSucceeds()
        assertEquals("B_FACTORY_REAL_REJECTED", c.timer(0).status)

        val duplicate = Case()
        duplicate.start()
        duplicate.fixture.clock.now = duplicate.deadline - 1L
        duplicate.timer(0)
        assertEquals("B_FACTORY_REAL_REJECTED", duplicate.timer(0).status)
        duplicate.fixture.clock.now = duplicate.deadline
        assertEquals("B_FACTORY_REAL_REJECTED", duplicate.timer(0).status)
        assertEquals("B_FACTORY_REAL_FAILED", duplicate.timer(1).status)
    }

    @Test fun newParentIssuedInsideRearmSeamRemainsAvailableAfterOldTurn() {
        val c = Case()
        c.start()
        c.fixture.clock.now = c.deadline - 1L
        var freshParent: LivePlanningInputResult? = null
        c.timing.onSchedule = { index, _ ->
            if (index == 1) {
                freshParent = c.fixture.state.issueLivePlanningInputLease(
                    100L, c.fixture::read,
                )
                assertEquals("LIVE_INPUT_LEASE_ISSUED", freshParent!!.status)
            }
        }
        assertEquals("B_FACTORY_REAL_REJECTED", c.timer(0).status)
        assertEquals("B_FACTORY_REAL_REJECTED", c.timer(1).status)
        assertEquals("CONSUMED", c.gate.stateName())
        val fresh = c.fixture.state.issueBFactoryMechanicsInput(
            freshParent!!.handle!!, freshParent!!.record!!, c.fixture::read,
        )
        assertEquals("B_FACTORY_INPUT_ISSUED", fresh.status)
        val binding = BOnlyExperimentBinding.isolatedTest(
            c.fixture.state, fresh.record!!, c.readiness, Any(), Any(),
        )
        val gate = BOnlyExperimentGate.isolatedTest(binding)
        val bridge = BOnlyRealFactoryBridge.isolatedTest(
            c.fixture.state, gate, BOnlyRealCall { _, callback ->
                callback(null, Any())
            }, Timing(),
        )
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY",
            bridge.attempt(fresh.handle!!, fresh.record!!,
                freshParent!!.handle!!, freshParent!!.record!!,
                c.fixture::read, c.readiness, binding).status)
        assertEquals("CONSUMED", gate.stateName())
        assertEquals(1, c.calls)
    }

    @Test fun rollbackAndEpochMismatchFailWithoutRearm() {
        for (epoch in listOf(false, true)) {
            val c = Case()
            c.start()
            val op = c.operation()!!
            if (epoch) c.fixture.clock.epoch = "changed" else c.fixture.clock.now = 9L
            val result = c.timer(0)
            assertEquals("B_FACTORY_REAL_FAILED", result.status)
            assertEquals("DEADLINE_OR_CLOCK_INVALID", result.reason)
            assertEquals(1, c.timing.tickets.size)
            c.assertClosed(op)
        }
    }

    @Test fun callbackSuccessBeatsTimeoutAndLateTimerCannotReopen() {
        val c = Case()
        c.immediateCallback = true
        val complete = c.start()
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", complete.status)
        assertEquals("CONSUMED", c.gate.stateName())
        c.fixture.clock.now = c.deadline + 1L
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", c.timer(0).status)
        assertEquals(1, c.calls)

        val race = Case()
        val active = race.start()
        race.fixture.clock.now = race.deadline - 1L
        race.timing.onSchedule = { index, _ ->
            if (index == 1) race.completion!!(null, Any())
        }
        race.timer(0)
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY",
            race.fixture.state.drainBOnlyRealOperation(
                active.handle!!).status)
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", race.timer(1).status)
    }

    @Test fun admittedRearmNoticeCompletesWithinTimeoutOwnerTurnWithoutManualDrain() {
        val c = Case()
        assertEquals("B_FACTORY_REAL_PENDING", c.start().status)
        c.fixture.clock.now = c.deadline - 1L
        var admitted: BOnlyRealDrainDelivery? = null
        c.timing.onSchedule = { index, _ -> if (index == 1) admitted = c.publishAndAdmit() }
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", c.timer(0).status)
        assertEquals(2, c.timing.tickets.size)
        assertEquals(1, c.timing.deliveries.size)
        assertNull(admitted!!.deliver(c.fixture.state))
        c.completion!!(null, Any())
        assertEquals(1, c.timing.deliveries.size)
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", c.timer(1).status)
        assertEquals(1, c.calls)
        assertEquals("CONSUMED", c.gate.stateName())
        assertEquals(c.deadline - 1L, c.fixture.clock.now)
    }

    @Test fun admittedLateClockNoticeCompletesAfterTimeoutTail() {
        val c = Case()
        c.start()
        c.fixture.clock.now = c.deadline - 1L
        var samples = 0
        c.fixture.clock.onSample = {
            if (++samples == 2) c.publishAndAdmit()
        }
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", c.timer(0).status)
        assertEquals(2, c.timing.tickets.size)
        assertEquals(1, c.calls)
    }

    @Test fun admittedNoticeInStartsDeferredTimeoutTailCompletesBeforeStartReturns() {
        val c = Case()
        c.timing.onSchedule = { index, ticket ->
            when (index) {
                0 -> assertEquals("OPERATION_IN_FLIGHT",
                    c.fixture.state.drainBOnlyRealTimeout(ticket).reason)
                1 -> c.publishAndAdmit()
            }
        }
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", c.start().status)
        assertEquals(2, c.timing.tickets.size)
        assertEquals(1, c.calls)
        assertEquals("CONSUMED", c.gate.stateName())
    }

    @Test fun admittedNoticeInOrdinaryDrainsDeferredTimeoutTailCompletes() {
        val c = Case()
        val pending = c.start()
        var samples = 0
        c.fixture.clock.onSample = {
            if (++samples == 1) assertEquals("OPERATION_IN_FLIGHT", c.timer(0).reason)
        }
        c.timing.onSchedule = { index, _ -> if (index == 1) c.publishAndAdmit() }
        assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY",
            c.fixture.state.drainBOnlyRealOperation(pending.handle!!).status)
        assertEquals(2, c.timing.tickets.size)
        assertEquals(1, c.calls)
    }

    @Test fun rearmRejectOrExceptionAfterAdmittedNoticeWinsFailClosed() {
        for (throws in listOf(false, true)) {
            val c = Case()
            c.start()
            c.fixture.clock.now = c.deadline - 1L
            c.timing.onSchedule = { index, _ -> if (index == 1) c.publishAndAdmit() }
            c.timing.accept = { index ->
                if (index == 1 && throws) throw IllegalStateException("private timer")
                index != 1
            }
            val result = c.timer(0)
            assertEquals("TIMEOUT_REARM_FAILED", result.reason)
            assertEquals("B_FACTORY_REAL_FAILED", result.status)
            assertEquals("CONSUMED", c.gate.stateName())
            assertEquals(1, c.calls)
            c.assertClosed()
        }
    }

    @Test fun deferredNoticeRespectsReadinessLossAndTerminalRetirement() {
        val lost = Case()
        lost.start()
        lost.timing.onSchedule = { index, _ ->
            if (index == 1) { lost.publishAndAdmit(); lost.controller.loseForeground() }
        }
        assertEquals("READINESS_INVALID", lost.timer(0).reason)
        lost.assertClosed()
        val retired = Case()
        retired.start()
        val old = retired.operation()!!
        var delivery: BOnlyRealDrainDelivery? = null
        retired.timing.onSchedule = { index, _ ->
            if (index == 1) { delivery = retired.publishAndAdmit(); retired.event() }
        }
        assertEquals("B_FACTORY_REAL_REJECTED", retired.timer(0).status)
        assertNull(delivery!!.deliver(retired.fixture.state))
        assertEquals(false, old.javaClass.getDeclaredField("callbackDrainDeferred")
            .also { it.isAccessible = true }.getBoolean(old))
        retired.freshProfileSucceeds()
    }

    @Test fun deferredNoticeKeepsStrictOriginalDeadlineAtMinusOneEqualityAndPlusOne() {
        for (offset in listOf(-1L, 0L, 1L)) {
            val c = Case()
            c.start()
            val oldOperation = c.operation()!!
            c.fixture.clock.now = c.deadline - 2L
            var samples = 0
            c.fixture.clock.onSample = {
                if (++samples == 2) {
                    c.fixture.clock.now = c.deadline + offset
                    c.publishAndAdmit()
                }
            }
            val result = c.timer(0)
            if (offset < 0) {
                assertEquals("B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY", result.status)
            } else {
                assertEquals("DEADLINE_OR_CLOCK_INVALID", result.reason)
                c.assertClosed(oldOperation)
            }
            assertEquals(1, c.calls)
            assertEquals("CONSUMED", c.gate.stateName())
        }
    }
}
