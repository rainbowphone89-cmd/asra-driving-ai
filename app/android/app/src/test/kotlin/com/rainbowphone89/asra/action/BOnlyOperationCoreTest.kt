package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class BOnlyOperationCoreTest {
    private val good = BOnlyCallbackFacts(false, true, false, true)
    @Test fun firstResponseAndAbsorbingClosure() {
        val mailbox = BOnlyFirstResponseMailbox()
        assertEquals("EMPTY", mailbox.stateName())
        assertEquals(BOnlyReservation.RESERVED, mailbox.reserve(good))
        assertEquals(BOnlyReservation.DROPPED_DUPLICATE, mailbox.reserve(good))
        assertEquals(good, mailbox.reserved())
        mailbox.retire()
        assertEquals("CLOSED", mailbox.stateName())
        assertFalse(mailbox.payloadRetained())
        assertNull(mailbox.reserved())
        assertEquals(BOnlyReservation.DROPPED_STALE, mailbox.reserve(good))
    }
    @Test fun closureWinsPausedCas() {
        val waiting = CountDownLatch(1)
        val release = CountDownLatch(1)
        val mailbox = BOnlyFirstResponseMailbox {
            waiting.countDown()
            check(release.await(3, TimeUnit.SECONDS))
        }
        val outcome = java.util.concurrent.atomic.AtomicReference<BOnlyReservation>()
        val t = Thread { outcome.set(mailbox.reserve(good)) }
        t.start()
        assertTrue(waiting.await(3, TimeUnit.SECONDS))
        mailbox.retire()
        release.countDown()
        t.join(3000)
        assertEquals(BOnlyReservation.DROPPED_STALE, outcome.get())
        assertFalse(mailbox.payloadRetained())
    }
    @Test fun exactlyOneConcurrentReservation() {
        val mailbox = BOnlyFirstResponseMailbox()
        val wins = AtomicInteger()
        val workers = (1..20).map {
            Thread { if (mailbox.reserve(good) == BOnlyReservation.RESERVED) wins.incrementAndGet() }
        }
        workers.forEach { it.start() }; workers.forEach { it.join() }
        assertEquals(1, wins.get())
        mailbox.retire()
    }
    @Test fun phasesAndPresenceMatrixAreSharedButLabelsStayTyped() {
        val phase = BOnlyOperationPhase()
        phase.issuing(); assertTrue(phase.invocationConsumed)
        phase.returned(); phase.complete(); phase.invalidate()
        assertEquals("COMPLETE", phase.state)
        assertNull(bOnlyCallbackFailure(good))
        assertEquals("FACTORY_ERROR", bOnlyCallbackFailure(BOnlyCallbackFacts(true,false,false,true)))
        assertEquals("ERROR_WITH_TRIP", bOnlyCallbackFailure(BOnlyCallbackFacts(true,true,false,true)))
        assertEquals("MALFORMED_NULL_RESPONSE", bOnlyCallbackFailure(BOnlyCallbackFacts(false,false,false,true)))
        assertEquals("ACTIVE_TRIP_ALIAS", bOnlyCallbackFailure(BOnlyCallbackFacts(false,true,true,true)))
        assertEquals("CONTEXT_NOT_APPROVED", bOnlyCallbackFailure(BOnlyCallbackFacts(false,true,false,false)))
        val fake = BOnlyFakeMailbox()
        assertEquals(BOnlyFakeCallbackDisposition.RESERVED,
            fake.reserve(BOnlyFakeFacts(false,true)))
        assertEquals("RESERVED", fake.stateForTest().lifecycle)
        fake.retire()
        assertEquals("FAKE_STATE_MACHINE_ONLY",
            BOnlyFakeOperationResult("B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY").evidence)
        assertNull(BOnlyRealOperationResult("B_FACTORY_REAL_PENDING").evidence)
    }
}
