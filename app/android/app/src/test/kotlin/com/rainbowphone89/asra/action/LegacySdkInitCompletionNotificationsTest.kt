package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.lang.ref.WeakReference
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class LegacySdkInitCompletionNotificationsTest {
    private fun invocation(holder: LegacySdkLineageHolder): LegacySdkInitMediationSupport.Invocation {
        val admission = (LegacySdkInitMediationSupport(holder).ensure() as LegacySdkInitMediationSupport.EnsureResult.Admitted).admission
        return (admission.openInvocation() as LegacySdkInitMediationSupport.OpenResult.Opened).invocation
    }
    @Test fun inlineSuccessOnlyPublishesAfterActualReturnAndDuplicateIsIdempotent() {
        val h = LegacySdkLineageHolder(); val events = mutableListOf<LegacySdkInitCompletionNotifications.Outcome>()
        val observer = LegacySdkInitCompletionNotifications.Observer { events.add(it) }
        val ticket = h.watch(observer); val i = invocation(h)
        i.completionPort.success(); assertTrue(events.isEmpty()); assertNull(h.currentLineage())
        i.recordReturned(); assertEquals(1, events.size); assertTrue(h.matchesCurrent(requireNotNull(events.single().lineage)))
        i.completionPort.success(); i.recordReturned(); assertEquals(1, events.size)
        ticket.cancel(); assertNotNull(observer)
    }
    @Test fun delayedAndAlreadyCommittedSubscriptionsNeverLoseWakeup() {
        val h = LegacySdkLineageHolder(); val i = invocation(h); i.recordReturned()
        val events = mutableListOf<LegacySdkInitCompletionNotifications.Outcome>()
        val observer = LegacySdkInitCompletionNotifications.Observer { events.add(it) }
        val pending = h.watch(observer); assertTrue(events.isEmpty())
        i.completionPort.success(); assertEquals(1, events.size)
        val after = h.watch(observer); assertEquals(2, events.size)
        assertSame(events[0].request, events[1].request); assertSame(events[0].lineage, events[1].lineage)
        pending.cancel(); after.cancel()
    }
    @Test fun inlineThrowFailureConflictAndMerelyReturnedCannotNotifySuccess() {
        for (case in 0..3) {
            val h = LegacySdkLineageHolder(); val events = mutableListOf<LegacySdkInitCompletionNotifications.Outcome>()
            val observer = LegacySdkInitCompletionNotifications.Observer { events.add(it) }; val ticket = h.watch(observer)
            val i = invocation(h)
            when(case) {
                0 -> { i.completionPort.success(); i.recordThrown() }
                1 -> { i.completionPort.failure(); i.recordReturned() }
                2 -> { i.completionPort.success(); i.completionPort.failure(); i.recordReturned() }
                3 -> i.recordReturned()
            }
            assertTrue(events.none { it.kind == LegacySdkInitCompletionNotifications.Kind.SUCCESS })
            assertNull(h.currentLineage()); ticket.cancel()
        }
    }
    @Test fun postSuccessContradictionRevokesFutureReadinessAndCannotAdmitRetry() {
        val h = LegacySdkLineageHolder(); val events = mutableListOf<LegacySdkInitCompletionNotifications.Outcome>()
        val observer = LegacySdkInitCompletionNotifications.Observer { events.add(it) }; val t = h.watch(observer)
        val i = invocation(h); i.recordReturned(); i.completionPort.success()
        val l = requireNotNull(events.single().lineage)
        i.completionPort.failure(); assertEquals(2, events.size)
        assertEquals(LegacySdkInitCompletionNotifications.Kind.DENIED, events.last().kind)
        assertFalse(h.matchesCurrent(l)); assertSame(LegacySdkInitMediationSupport.EnsureResult.Blocked, LegacySdkInitMediationSupport(h).ensure())
        i.completionPort.success(); assertEquals(2, events.size)
        val later = h.watch(observer); assertEquals(LegacySdkInitCompletionNotifications.Kind.DENIED, events.last().kind)
        t.cancel(); later.cancel()
    }
    @Test fun cancellationAndObserverFailureStayOutsideEveryProcessLock() {
        val h = LegacySdkLineageHolder(); val lock = h.javaClass.getDeclaredField("lock").apply { isAccessible = true }.get(h)
        val events = AtomicInteger(); val observer = LegacySdkInitCompletionNotifications.Observer {
            assertFalse(Thread.holdsLock(lock)); events.incrementAndGet()
            val ended = CountDownLatch(1)
            Thread { h.inspect(); ended.countDown() }.start()
            assertTrue(ended.await(2, TimeUnit.SECONDS)); throw IllegalStateException("notification only")
        }
        val t = h.watch(observer); val i = invocation(h); i.recordReturned()
        assertEquals(LegacySdkInitInvocationSettlement.Phase.COMMITTED_SUCCESS, i.completionPort.success().phase)
        assertEquals(1, events.get()); t.cancel(); i.completionPort.failure(); assertEquals(1, events.get())
    }
    @Test fun observerIsWeakAndDoesNotRetainHostViewOrKey() {
        val h = LegacySdkLineageHolder()
        var observer: LegacySdkInitCompletionNotifications.Observer? = LegacySdkInitCompletionNotifications.Observer { }
        val ticket = h.watch(requireNotNull(observer))
        val refField = ticket.javaClass.getDeclaredField("observer").apply { isAccessible = true }
        assertTrue(refField.get(ticket) is WeakReference<*>)
        val ref = refField.get(ticket) as WeakReference<*>
        ref.clear(); observer = null
        val i = invocation(h); i.recordReturned(); i.completionPort.success()
        assertNull(ref.get()); assertNull(observer)
        assertTrue(ticket.javaClass.declaredFields.none { it.type.name.contains("Activity") || it.type.name.contains("View") || it.type == String::class.java })
    }
    @Test fun concurrentRegistrationCompletionRaceHasOneSuccessForEveryTicket() {
        repeat(40) {
            val h = LegacySdkLineageHolder(); val i = invocation(h); i.recordReturned()
            val count = AtomicInteger(); val observer = LegacySdkInitCompletionNotifications.Observer { if (it.kind == LegacySdkInitCompletionNotifications.Kind.SUCCESS) count.incrementAndGet() }
            val start = CountDownLatch(1); val done = CountDownLatch(2)
            var ticket: LegacySdkInitCompletionNotifications.Ticket? = null
            val a = Thread { start.await(); ticket = h.watch(observer); done.countDown() }
            val b = Thread { start.await(); i.completionPort.success(); done.countDown() }
            a.start(); b.start(); start.countDown(); assertTrue(done.await(3, TimeUnit.SECONDS))
            assertEquals(1, count.get()); requireNotNull(ticket).cancel()
        }
    }
    @Test fun newActionAfterDefiniteFailureBindsOnlyItsNewAdmission() {
        val h=LegacySdkLineageHolder();val first=invocation(h);first.recordReturned();first.completionPort.failure()
        val events=mutableListOf<LegacySdkInitCompletionNotifications.Outcome>()
        val observer=LegacySdkInitCompletionNotifications.Observer{events.add(it)}
        val ticket=h.watch(observer);assertTrue(events.isEmpty())
        val retry=invocation(h);retry.recordReturned();retry.completionPort.success()
        assertEquals(1,events.size);assertEquals(LegacySdkInitCompletionNotifications.Kind.SUCCESS,events.single().kind)
        ticket.cancel()
    }
    @Test fun preEntryCloseNotifiesOnlyAfterAdmissionLockRelease() {
        val h=LegacySdkLineageHolder();var count=0
        var admission:LegacySdkInitMediationSupport.Admission?=null
        val observer=LegacySdkInitCompletionNotifications.Observer {
            val lock=requireNotNull(admission).javaClass.getDeclaredField("monitor").apply{isAccessible=true}.get(admission)
            assertFalse(Thread.holdsLock(lock));assertEquals(LegacySdkInitCompletionNotifications.Kind.DENIED,it.kind);count++
        }
        val ticket=h.watch(observer)
        admission=(LegacySdkInitMediationSupport(h).ensure() as LegacySdkInitMediationSupport.EnsureResult.Admitted).admission
        assertEquals(LegacySdkInitMediationSupport.CloseResult.CLOSED,requireNotNull(admission).closeNoEntry())
        assertEquals(1,count);ticket.cancel()
    }
    @Test fun oldRegistrationNeverFollowsAReplacementRequest() {
        val h = LegacySdkLineageHolder(); val events = mutableListOf<LegacySdkInitCompletionNotifications.Outcome>()
        val observer = LegacySdkInitCompletionNotifications.Observer { events.add(it) }; val t = h.watch(observer)
        val first = invocation(h); first.recordReturned(); first.completionPort.failure()
        val next = invocation(h); next.recordReturned(); next.completionPort.success()
        assertEquals(1, events.size); assertEquals(LegacySdkInitCompletionNotifications.Kind.DENIED, events.single().kind); t.cancel()
    }
}
