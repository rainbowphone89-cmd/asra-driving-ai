package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class MvpVoiceNavigationSessionTest {
    @Test fun invalidationBeforeProviderAdmissionPreventsTheEffect() {
        val s = MvpVoiceNavigationSession<Any, Any, Any>(Any(), Any())
        s.invalidate()
        var calls = 0
        assertNull(s.search { ++calls })
        assertEquals(0, calls)
    }

    @Test fun admittedProviderMayFinishButInvalidationBlocksItsProposalAndAnyFutureEffect() {
        val s = MvpVoiceNavigationSession<Any, Any, Any>(Any(), Any())
        val entered = CountDownLatch(1); val release = CountDownLatch(1)
        val calls = AtomicInteger()
        val worker = Thread { s.search { calls.incrementAndGet(); entered.countDown(); check(release.await(3, TimeUnit.SECONDS)); Any() } }
        worker.start(); assertTrue(entered.await(3, TimeUnit.SECONDS))
        s.invalidate(); release.countDown(); worker.join(3000)
        assertFalse(worker.isAlive); assertEquals(1, calls.get())
        assertFalse(s.propose(Any())); assertNull(s.search { calls.incrementAndGet() })
    }

    @Test fun confirmationRequiresReferentialActionAndCandidateIdentity() {
        val a = Any(); val p = Any()
        val s = MvpVoiceNavigationSession<Any, Any, Any>(Any(), a)
        assertNotNull(s.search { p }); assertTrue(s.propose(p))
        assertFalse(s.confirm(Any(), p)); assertFalse(s.confirm(a, Any()))
        assertTrue(s.confirm(a, p)); assertFalse(s.confirm(a, p))
    }

    @Test fun noConfirmationMeansNoLaunch() {
        val s = MvpVoiceNavigationSession<Any, Any, Any>(Any(), Any())
        val p = Any(); s.search { p }; s.propose(p)
        var calls = 0
        assertNull(s.launch { ++calls }); assertEquals(0, calls)
    }

    @Test fun concurrentDuplicateLaunchHasExactlyOneWinner() {
        val a = Any(); val p = Any()
        val s = MvpVoiceNavigationSession<Any, Any, Any>(Any(), a)
        s.search { p }; s.propose(p); assertTrue(s.confirm(a, p))
        val go = CountDownLatch(1); val calls = AtomicInteger()
        val workers = List(2) { Thread { check(go.await(3, TimeUnit.SECONDS)); s.launch { calls.incrementAndGet() } } }
        workers.forEach { it.start() }; go.countDown(); workers.forEach { it.join(3000); assertFalse(it.isAlive) }
        assertEquals(1, calls.get())
    }

    @Test fun providerThrowConsumesTheAttempt() {
        val s = MvpVoiceNavigationSession<Any, Any, Any>(Any(), Any())
        try { s.search<Any> { throw IllegalStateException("fixture") }; fail() } catch (_: IllegalStateException) { }
        assertNull(s.search { Any() })
    }
}
