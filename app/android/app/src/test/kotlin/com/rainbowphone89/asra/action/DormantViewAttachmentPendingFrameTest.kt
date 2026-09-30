package com.rainbowphone89.asra.action

import android.widget.FrameLayout
import com.kakaomobility.knsdk.ui.view.KNNaviView
import com.rainbowphone89.asra.MainActivity
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import java.lang.ref.WeakReference
import java.lang.reflect.Modifier
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Isolated JVM/mock integration only: no vendor construction, device or physical install proof. */
@RunWith(RobolectricTestRunner::class)
class DormantViewAttachmentPendingFrameTest {
    private fun field(x: Any, name: String) = x.javaClass.getDeclaredField(name).apply { isAccessible = true }
    private fun get(x: Any, name: String): Any? = field(x, name).get(x)
    private fun set(x: Any, name: String, value: Any?) { field(x, name).set(x, value) }
    private fun call(x: Any, name: String, vararg args: Any?): Any? =
        x.javaClass.declaredMethods.single { it.name == name && it.parameterCount == args.size }
            .apply { isAccessible = true }.invoke(x, *args)

    private inner class Fixture(active: Boolean = true) {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("D287")
        val x = LegacyGuidanceProcessContext.isolatedForTest()
        val f = LegacyActivityHostCustody.attachOriginal(x, a, o)
        val h = f.generation
        val holder = x.lineageHolder
        val l = holder.completeSuccess(holder.admitInit()!!)!!
        val r = LegacySdkInitPresentationCustody.bindOriginal(f, a, o)
        val attempt = r.begin()!!
        val v = LegacyViewAttachmentIdentity()
        val g = LegacyViewMutationExclusion()
        val permit = g.tryAcquire()!!
        val canvas = Mockito.mock(FrameLayout::class.java)
        // Lazy: the before-constructor test never creates even a mocked raw view.
        val view: KNNaviView by lazy {
            Mockito.mock(KNNaviView::class.java).also { Mockito.`when`(it.parent).thenReturn(canvas) }
        }
        init {
            set(a, "activeGuidanceObservation", o)
            set(a, "canvasHost", canvas)
            if (active) activate()
        }
        fun activate() {
            val prep = f.prepareResume { exact -> assertSame(o, exact) }
                as LegacyActivityHostCustody.ResumePreparation.Prepared
            assertSame(LegacyActivityHostCustody.ResumeCompletion.Activated,
                f.completeResume(prep.invocation))
        }
        fun begin(custody: LegacyActivityHostCustody = f,
                  presentationAttempt: LegacySdkInitPresentationCustody.Attempt = attempt,
                  guard: LegacyViewMutationExclusion = g,
                  acquired: LegacyViewMutationExclusion.Permit = permit,
                  lineage: LegacySdkLineageHolder.Lineage = l): Boolean =
            call(a, "beginDormantCustodyAttachment", custody, r, presentationAttempt,
                guard, acquired, lineage, v) as Boolean
        fun pending(): Any = requireNotNull(get(a, "pendingCustodyAttachment"))
        fun p(frame: Any = pending()) = get(frame, "attempt") as LegacyViewAttachmentIdentity.Attempt
        fun bind(frame: Any = pending(), raw: KNNaviView = view): Boolean =
            call(a, "bindDormantCustodyAttachmentView", frame, raw) as Boolean
        fun fresh(frame: Any = pending(), custody: LegacyActivityHostCustody = f,
                  raw: KNNaviView = view, target: FrameLayout = canvas): Boolean =
            call(a, "attachmentFresh", frame, custody, raw, target) as Boolean
        fun finish() = call(a, "finishDormantCustodyAttachment") as Boolean
        fun cleanup(frame: Any, token: LegacyViewAttachmentIdentity.Token? = null,
                    assigned: KNNaviView? = null) {
            call(a, "cleanupDormantCustodyAttachment", frame, token, assigned)
        }
        fun bound(): Any { assertTrue(begin()); val frame = pending(); assertTrue(bind()); return frame }
        fun retainsOuter() {
            assertTrue(g.owns(permit))
            assertTrue(r.matches(attempt, f, a, o))
        }
        fun close() {
            r.retireExact(attempt)
            if (g.owns(permit)) assertTrue(g.releaseExact(permit))
        }
    }
    private fun fixture(active: Boolean = true, body: (Fixture) -> Unit) {
        val f = Fixture(active)
        try { body(f) } finally { f.close() }
    }

    @Test fun beginBeforeRawCapturesCanonicalTupleAndOnePendingAttempt() = fixture { f ->
        assertNull(get(f.a, "naviView"))
        assertTrue(f.begin())
        val frame = f.pending()
        assertNull(get(frame, "view"))
        assertSame(f.a, (get(frame, "activity") as WeakReference<*>).get())
        assertSame(f.o, (get(frame, "observation") as WeakReference<*>).get())
        for ((name, expected) in listOf("custody" to f.f, "presentation" to f.r,
            "presentationAttempt" to f.attempt, "guard" to f.g, "permit" to f.permit,
            "process" to f.x.hostOwner, "generation" to f.h, "holder" to f.holder,
            "lineage" to f.l, "identity" to f.v)) assertSame(name, expected, get(frame, name))
        assertTrue(f.v.matchesPending(f.p(), f.h, f.l))
        assertFalse(f.begin())
        assertSame(frame, f.pending())
        assertNull(get(f.a, "naviView"))
        f.retainsOuter()
    }

    @Test fun foreignCustodyBeginRefusesWithoutChangingRightfulState() = fixture { f ->
        val other = Fixture()
        try {
            assertFalse(f.begin(custody = other.f))
            assertNull(get(f.a, "pendingCustodyAttachment"))
            assertNull(f.v.currentToken())
            assertTrue(f.begin())
            assertTrue(f.v.matchesPending(f.p(), f.h, f.l))
        } finally { other.close() }
    }

    @Test fun stalePresentationBeginRefusesBeforeViewAttempt() = fixture { f ->
        val next = f.r.begin()!!
        assertFalse(f.begin())
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNull(get(f.a, "naviView"))
        assertTrue(f.r.matches(next, f.f, f.a, f.o))
        assertTrue(f.begin(presentationAttempt = next))
    }

    @Test fun foreignAndReleasedGuardPermitsRefuseBegin() {
        for (wrong in listOf("guard", "permit", "released")) fixture { f ->
            val other = LegacyViewMutationExclusion()
            val foreign = other.tryAcquire()!!
            try {
                val result = when (wrong) {
                    "guard" -> f.begin(guard = other)
                    "permit" -> f.begin(acquired = foreign)
                    else -> { assertTrue(f.g.releaseExact(f.permit)); f.begin() }
                }
                assertFalse(wrong, result)
                assertNull(get(f.a, "pendingCustodyAttachment"))
                assertNull(f.v.currentToken())
            } finally { assertTrue(other.releaseExact(foreign)) }
        }
    }

    @Test fun staleLineageBeginRefusesBeforeViewAttempt() = fixture { f ->
        val request = f.holder.admitInit()!! // isolated invalidation only; no product reinit permission
        assertFalse(f.holder.matchesCurrent(f.l))
        assertFalse(f.begin())
        assertNull(get(f.a, "pendingCustodyAttachment"))
        val next = f.holder.completeSuccess(request)!!
        assertTrue(f.begin(lineage = next))
    }

    @Test fun inactiveHostRefusesUntilExactResumeCompletion() = fixture(active = false) { f ->
        assertFalse(f.begin())
        assertNull(get(f.a, "pendingCustodyAttachment"))
        f.activate()
        assertTrue(f.begin())
    }

    @Test fun inheritedOwnerMonitorRefusesBeginWithoutHostMutation() = fixture { f ->
        val before = f.h.inspect()
        synchronized(f.o) { assertFalse(f.begin()) }
        assertEquals(before, f.h.inspect())
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertTrue(f.begin())
    }

    @Test fun rawBindsWeaklyOnceWithoutSecondAttemptOrPublication() = fixture { f ->
        assertTrue(f.begin())
        val frame = f.pending()
        val attempt = f.p()
        assertTrue(f.bind())
        assertSame(f.view, (get(frame, "view") as WeakReference<*>).get())
        assertFalse(f.bind())
        assertFalse(f.bind(raw = Mockito.mock(KNNaviView::class.java)))
        (get(frame, "view") as WeakReference<*>).clear()
        assertFalse(f.bind()) // weak loss cannot reopen the one-time slot
        assertSame(frame, f.pending())
        assertSame(attempt, f.p())
        assertTrue(f.v.matchesPending(attempt, f.h, f.l))
        assertNull(get(f.a, "naviView"))
        assertNull(f.v.currentToken())
        f.retainsOuter()
    }

    @Test fun bindRejectsEachStalePresentationGuardHostAndLineage() {
        for (loss in listOf("R", "G", "H", "L")) fixture { f ->
            assertTrue(f.begin())
            val frame = f.pending()
            val attempt = f.p()
            when (loss) {
                "R" -> f.r.begin()
                "G" -> assertTrue(f.g.releaseExact(f.permit))
                "H" -> f.f.clearForPause { exact -> assertSame(f.o, exact) }
                "L" -> f.holder.admitInit()
            }
            assertFalse(loss, f.bind())
            assertNull(get(frame, "view"))
            assertSame(frame, f.pending())
            assertTrue(f.v.matchesPending(attempt, f.h, f.l))
        }
    }

    @Test fun bindRejectsForeignOrStaleFrameWithoutRetargeting() = fixture { f ->
        val old = f.bound()
        f.cleanup(old)
        assertTrue(f.begin())
        val next = f.pending()
        assertFalse(f.bind(frame = old))
        val other = Fixture()
        try {
            assertTrue(other.begin())
            assertFalse(f.bind(frame = other.pending()))
            assertNull(get(next, "view"))
            assertTrue(f.bind())
        } finally { other.close() }
    }

    @Test fun prepublicationIgnoresRawFieldButRejectsWrongViewAndCanvas() = fixture { f ->
        val frame = f.bound()
        assertNull(get(f.a, "naviView"))
        assertTrue(f.fresh())
        val different = Mockito.mock(KNNaviView::class.java)
        set(f.a, "naviView", different)
        assertTrue(f.fresh())
        assertFalse(f.fresh(raw = different))
        assertFalse(f.fresh(target = Mockito.mock(FrameLayout::class.java)))
        assertSame(frame, f.pending())
        assertTrue(f.v.matchesPending(f.p(), f.h, f.l))
        assertSame(different, get(f.a, "naviView"))
    }

    @Test fun prepublicationRejectsRGLossAndForeignCustodyWithoutMutation() {
        for (loss in listOf("R", "G", "F")) fixture { f ->
            val frame = f.bound()
            val other = Fixture()
            try {
                when (loss) {
                    "R" -> f.r.begin()
                    "G" -> assertTrue(f.g.releaseExact(f.permit))
                }
                assertFalse(loss, f.fresh(custody = if (loss == "F") other.f else f.f))
                assertSame(frame, f.pending())
                assertTrue(f.v.matchesPending(f.p(), f.h, f.l))
                assertNull(f.v.currentToken())
            } finally { other.close() }
        }
    }

    @Test fun substitutedCanonicalProcessGenerationAndHolderAreRejected() {
        for (name in listOf("process", "generation", "holder")) fixture { f ->
            val frame = f.bound()
            val other = Fixture()
            try {
                val original = get(frame, name)
                set(frame, name, when (name) {
                    "process" -> other.x.hostOwner
                    "generation" -> other.h
                    else -> other.holder
                })
                assertFalse(name, f.fresh())
                set(frame, name, original)
                assertTrue(f.fresh())
            } finally { other.close() }
        }
    }

    @Test fun parentMismatchAbortsOnlyPendingAndKeepsOuterRG() = fixture { f ->
        val frame = f.bound()
        val attempt = f.p()
        Mockito.`when`(f.view.parent).thenReturn(null)
        assertFalse(f.finish())
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNull(get(f.a, "custodyAttachmentRecord"))
        assertNull(get(f.a, "naviView"))
        assertNull(f.v.currentToken())
        assertFalse(f.v.matchesPending(attempt, f.h, f.l))
        f.retainsOuter()
        f.cleanup(frame) // duplicate cleanup inert
        f.retainsOuter()
    }

    @Test fun parentReentrantPresentationLossStopsBeforeFieldAndCommit() = fixture { f ->
        f.bound()
        var reads = 0
        Mockito.`when`(f.view.parent).thenAnswer {
            reads++
            assertNull(get(f.a, "naviView"))
            assertNull(f.v.currentToken())
            assertTrue(f.r.invalidateOriginalInterval())
            f.canvas
        }
        assertFalse(f.finish())
        assertEquals(1, reads)
        assertNull(get(f.a, "naviView"))
        assertNull(get(f.a, "custodyAttachmentRecord"))
        assertNull(f.v.currentToken())
        assertTrue(f.g.owns(f.permit))
    }

    @Test fun releasedPermitRefusesBeforeParentAndCannotBeReleasedByLogicalReentry() = fixture { f ->
        f.bound()
        var reads = 0
        Mockito.`when`(f.view.parent).thenAnswer { reads++; f.canvas }
        assertTrue(f.g.releaseExact(f.permit)) // explicit outer release, not automatic logical loss
        assertFalse(f.finish())
        assertEquals(0, reads)
        assertNull(get(f.a, "naviView"))
        assertNull(f.v.currentToken())
        assertTrue(f.r.matches(f.attempt, f.f, f.a, f.o))
    }

    @Test fun finishSuccessPublishesExactUnchangedRecordWithOnePrecommitParentRead() = fixture { f ->
        f.bound()
        var reads = 0
        Mockito.`when`(f.view.parent).thenAnswer {
            reads++
            assertNull(get(f.a, "naviView"))
            assertNull(get(f.a, "custodyAttachmentRecord"))
            assertNull(f.v.currentToken())
            f.canvas
        }
        assertTrue(f.finish())
        assertEquals(1, reads)
        assertSame(f.view, get(f.a, "naviView"))
        assertNull(get(f.a, "pendingCustodyAttachment"))
        val record = requireNotNull(get(f.a, "custodyAttachmentRecord"))
        for ((name, expected) in listOf("activity" to f.a, "observation" to f.o, "view" to f.view))
            assertSame(expected, (get(record, name) as WeakReference<*>).get())
        for ((name, expected) in listOf("process" to f.x.hostOwner, "generation" to f.h,
            "holder" to f.holder, "lineage" to f.l, "identity" to f.v))
            assertSame(expected, get(record, name))
        val token = get(record, "token") as LegacyViewAttachmentIdentity.Token
        assertTrue(f.v.matchesCurrent(token, f.h, f.l))
        f.retainsOuter()
        assertTrue(call(f.a, "publishedCustodyAttachmentFresh", f.f, f.view, f.canvas) as Boolean)
        assertTrue(f.r.retireExact(f.attempt))
        assertTrue(f.g.releaseExact(f.permit))
        assertTrue(call(f.a, "publishedCustodyAttachmentFresh", f.f, f.view, f.canvas) as Boolean)
        set(f.a, "naviView", Mockito.mock(KNNaviView::class.java))
        assertFalse(call(f.a, "publishedCustodyAttachmentFresh", f.f, f.view, f.canvas) as Boolean)
    }

    @Test fun inheritedMonitorFinishRefusesAndKeepsOuterOwnership() = fixture { f ->
        f.bound()
        var reads = 0
        Mockito.`when`(f.view.parent).thenAnswer { reads++; f.canvas }
        synchronized(f.o) { assertFalse(f.finish()) }
        assertEquals(0, reads)
        assertNull(f.v.currentToken())
        f.retainsOuter()
    }

    @Test fun ordinaryParentThrowCleansPendingWithoutRetiringPresentationOrGuard() = fixture { f ->
        val frame = f.bound()
        Mockito.`when`(f.view.parent).thenThrow(IllegalStateException("ordinary parent failure"))
        assertFalse(f.finish())
        assertFalse(f.v.matchesPending(f.p(frame), f.h, f.l))
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNull(get(f.a, "custodyAttachmentRecord"))
        assertNull(get(f.a, "naviView"))
        f.retainsOuter()
        assertTrue(f.holder.matchesCurrent(f.l))
    }

    @Test fun commitRefusalAfterHostSnapshotRollsBackOnlyAssignedRawField() = fixture { f ->
        val frame = f.bound()
        val attempt = f.p()
        val hMonitor = requireNotNull(get(f.h, "monitor"))
        val main = Thread.currentThread()
        val locked = CountDownLatch(1)
        var sawBlocked = false
        var aborted: LegacyViewAttachmentIdentity.AbortResult? = null
        var error: Throwable? = null
        val worker = Thread {
            try {
                synchronized(hMonitor) {
                    locked.countDown()
                    val deadline = System.nanoTime() + 3_000_000_000L
                    while (main.state != Thread.State.BLOCKED && System.nanoTime() < deadline) Thread.yield()
                    sawBlocked = main.state == Thread.State.BLOCKED
                    if (sawBlocked) aborted = f.v.abort(attempt)
                }
            } catch (failure: Throwable) { error = failure; locked.countDown() }
        }
        Mockito.`when`(f.view.parent).thenAnswer {
            worker.start()
            assertTrue(locked.await(3, TimeUnit.SECONDS))
            f.canvas
        }
        try { assertFalse(f.finish()) } finally { worker.join(3000) }
        assertFalse(worker.isAlive)
        error?.let { throw AssertionError("worker failure", it) }
        assertTrue(sawBlocked)
        assertEquals(LegacyViewAttachmentIdentity.AbortResult.ABORTED, aborted)
        assertNull(get(f.a, "naviView"))
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNull(get(f.a, "custodyAttachmentRecord"))
        assertNull(f.v.currentToken())
        assertFalse(f.v.matchesPending(f.p(frame), f.h, f.l))
        f.retainsOuter()
    }

    @Test fun returnedTokenCleanupRetiresExactTokenInsteadOfAbortingAndPreservesSuccessor() = fixture { f ->
        val old = f.bound()
        val token = (f.v.commitAttached(f.p()) as LegacyViewAttachmentIdentity.CommitResult.Attached).token
        set(f.a, "naviView", f.view) // model invocation-local assignment before record publication failed
        f.cleanup(old, token, f.view)
        assertNull(f.v.currentToken())
        assertNull(get(f.a, "naviView"))
        assertNull(get(f.a, "pendingCustodyAttachment"))
        f.retainsOuter()
        val next = f.bound()
        assertTrue(f.finish())
        val record = get(f.a, "custodyAttachmentRecord")
        val successor = f.v.currentToken()
        f.cleanup(old, token, f.view)
        assertSame(record, get(f.a, "custodyAttachmentRecord"))
        assertSame(successor, f.v.currentToken())
        assertSame(f.view, get(f.a, "naviView"))
        assertNotSame(old, next)
    }

    @Test fun delayedPendingCleanupCannotClearSuccessorFrameRawOrToken() = fixture { f ->
        val old = f.bound()
        f.cleanup(old)
        val next = f.bound()
        f.cleanup(old, assigned = f.view)
        assertSame(next, f.pending())
        assertTrue(f.v.matchesPending(f.p(), f.h, f.l))
        assertTrue(f.finish())
        val record = get(f.a, "custodyAttachmentRecord")
        val token = f.v.currentToken()
        f.cleanup(old, assigned = f.view)
        assertSame(record, get(f.a, "custodyAttachmentRecord"))
        assertSame(token, f.v.currentToken())
        assertSame(f.view, get(f.a, "naviView"))
        f.retainsOuter()
    }

    @Test fun pendingAndRecordHaveOnlyReviewedFieldsAndWeakRawSlot() = fixture { f ->
        val frame = f.bound()
        val fields = frame.javaClass.declaredFields.filterNot { it.isSynthetic || Modifier.isStatic(it.modifiers) }
        assertEquals(setOf("activity", "observation", "custody", "presentation", "presentationAttempt",
            "guard", "permit", "process", "generation", "holder", "lineage", "identity", "attempt", "view"),
            fields.map { it.name }.toSet())
        assertEquals(WeakReference::class.java, fields.single { it.name == "view" }.type)
        assertTrue(frame.javaClass.declaredMethods.filter { it.name == "setView" }
            .all { Modifier.isPrivate(it.modifiers) })
        assertTrue(f.finish())
        val record = requireNotNull(get(f.a, "custodyAttachmentRecord"))
        val recordFields = record.javaClass.declaredFields.filterNot { it.isSynthetic || Modifier.isStatic(it.modifiers) }
        assertEquals(setOf("activity", "observation", "view", "process", "generation", "holder", "lineage", "identity", "token"),
            recordFields.map { it.name }.toSet())
        assertEquals(3, recordFields.count { it.type == WeakReference::class.java })
        assertTrue(recordFields.all { Modifier.isFinal(it.modifiers) })
    }
}
