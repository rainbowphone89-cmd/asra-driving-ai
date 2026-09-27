package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

/** SDK/Android-free identity tests. Canvas, lane and raw pairing below are test-only reports. */
class LegacyViewAttachmentIdentityTest {
    private class Evidence {
        val process = LegacyHostGeneration.ProcessOwner()
        val rawHost = Any()
        val rawOwner = Any()
        var host = process.attach(rawHost, rawOwner)
        val holder = LegacySdkLineageHolder()
        var lineage = holder.completeSuccess(holder.admitInit()!!)!!

        init { assertEquals(LegacyHostGeneration.Result.Applied(Unit), process.markActive(host, rawHost)) }

        fun hostCurrent(): Boolean = process.effectAtDelivery(host, null, null, rawHost, rawOwner) ==
            LegacyHostGeneration.Effect.CURRENT

        fun pause() {
            assertEquals(LegacyHostGeneration.Result.Applied(Unit), process.markInactive(host) {})
        }

        fun resume() {
            assertEquals(LegacyHostGeneration.Result.Applied(Unit), process.markActive(host, rawHost))
        }

        fun newHostInterval() {
            pause()
            host = process.attach(rawHost, rawOwner)
        }

        fun reinitialize(): LegacySdkLineageHolder.Lineage {
            val request = holder.admitInit()!!
            lineage = holder.completeSuccess(request)!!
            return lineage
        }
    }

    private fun begun(result: LegacyViewAttachmentIdentity.BeginResult): LegacyViewAttachmentIdentity.Attempt {
        assertTrue(result is LegacyViewAttachmentIdentity.BeginResult.Begun)
        return (result as LegacyViewAttachmentIdentity.BeginResult.Begun).attempt
    }

    private fun attached(result: LegacyViewAttachmentIdentity.CommitResult): LegacyViewAttachmentIdentity.Token {
        assertTrue(result is LegacyViewAttachmentIdentity.CommitResult.Attached)
        return (result as LegacyViewAttachmentIdentity.CommitResult.Attached).token
    }

    private class FakeView { var parent: FakeCanvas? = null }
    private class FakeCanvas {
        var child: FakeView? = null
            private set
        var removals = 0
            private set
        var failCleanup = false
        fun removeAll() {
            removals++
            child?.parent = null
            child = null
            if (failCleanup) throw IllegalStateException("fake cleanup failed")
        }
        fun add(view: FakeView) { child = view; view.parent = this }
    }

    private enum class Fail { NONE, BEFORE_BEGIN, CONSTRUCT, AFTER_BEGIN, REMOVE, ADD, PARENT, AFTER_RAW }

    /** This fake belongs to one original A, never to V. No raw object or callback enters V. */
    private class FakeA {
        val evidence = Evidence()
        val v = LegacyViewAttachmentIdentity()
        val canvas = FakeCanvas()
        var raw: FakeView? = null
            private set
        private data class Pairing(val view: FakeView, val token: LegacyViewAttachmentIdentity.Token)
        private var pair: Pairing? = null
        var onMain = true
        var busy = false
            private set
        var destroyed = false
            private set
        var physicalEffects = 0
            private set

        fun use(view: FakeView, token: LegacyViewAttachmentIdentity.Token): Boolean =
            onMain && !destroyed && evidence.hostCurrent() &&
                evidence.holder.matchesCurrent(evidence.lineage) &&
                v.matchesCurrent(token, evidence.host, evidence.lineage) &&
                pair?.token === token && pair?.view === view && raw === view && view.parent === canvas

        fun assemble(view: FakeView?, token: LegacyViewAttachmentIdentity.Token?,
                     root: Boolean, claim: Boolean): Boolean =
            view != null && token != null && root && claim && use(view, token)

        /** Invalidates logically even if an external raw operation is still on the stack. */
        fun loseWhileBusy() {
            v.invalidateOwnerInterval()
            pair = null
        }

        fun pause() { evidence.pause(); loseWhileBusy() /* raw physically remains */ }
        fun resume() { evidence.resume() }
        fun newHostInterval() { evidence.newHostInterval(); loseWhileBusy(); evidence.resume() /* raw stays */ }

        fun lineageLoss(): LegacySdkLineageHolder.Lineage {
            val old = evidence.lineage
            val request = evidence.holder.admitInit()!!
            loseWhileBusy()
            assertFalse(evidence.holder.matchesCurrent(old))
            evidence.lineage = evidence.holder.completeSuccess(request)!!
            return evidence.lineage
        }

        fun placeholder(retainStaleRawForRegression: Boolean = false): Boolean {
            loseWhileBusy() // retirement before the physical remove, including failure paths
            if (busy || !onMain || destroyed) return false
            busy = true
            try {
                if (!retainStaleRawForRegression) raw = null
                physicalEffects++
                canvas.removeAll()
                return true
            } finally { busy = false }
        }

        fun destroy() {
            evidence.process.invalidate(evidence.host) {}
            loseWhileBusy()
            raw = null
            destroyed = true
        }

        private fun eligible(p: LegacyViewAttachmentIdentity.Attempt): Boolean =
            v.matchesPending(p, evidence.host, evidence.lineage) && evidence.hostCurrent() &&
                evidence.holder.matchesCurrent(evidence.lineage)

        /** Test-only non-reentrant main-lane physical composition; throws are known local failure. */
        fun install(view: FakeView? = null, fail: Fail = Fail.NONE,
                    afterBegin: ((LegacyViewAttachmentIdentity.Attempt) -> Unit)? = null,
                    duringAdd: ((LegacyViewAttachmentIdentity.Attempt) -> Unit)? = null):
            LegacyViewAttachmentIdentity.Token? {
            if (!onMain || busy || destroyed || fail == Fail.BEFORE_BEGIN ||
                !evidence.hostCurrent() || !evidence.holder.matchesCurrent(evidence.lineage)) return null
            busy = true
            try {
                val p = when (val decision = v.beginAttachment(evidence.host, evidence.lineage)) {
                    is LegacyViewAttachmentIdentity.BeginResult.Begun -> decision.attempt
                    LegacyViewAttachmentIdentity.BeginResult.Blocked -> return null
                }
                var token: LegacyViewAttachmentIdentity.Token? = null
                try {
                    afterBegin?.invoke(p)
                    if (fail == Fail.CONSTRUCT || fail == Fail.AFTER_BEGIN) error("fake local failure")
                    val candidate = view ?: FakeView()
                    if (!eligible(p)) return null
                    pair = null
                    raw = null
                    physicalEffects++
                    canvas.removeAll()
                    if (fail == Fail.REMOVE) error("fake remove failed")
                    if (!eligible(p)) return null
                    physicalEffects++
                    canvas.add(candidate)
                    duringAdd?.invoke(p)
                    if (fail == Fail.ADD) error("fake add failed")
                    if (!eligible(p)) return null
                    if (fail == Fail.PARENT) error("fake parent read failed")
                    if (candidate.parent !== canvas) return null
                    if (!eligible(p)) return null
                    raw = candidate
                    if (fail == Fail.AFTER_RAW) error("fake precommit publication failed")
                    if (!eligible(p)) return null
                    val committedToken = when (val committed = v.commitAttached(p)) {
                        is LegacyViewAttachmentIdentity.CommitResult.Attached -> committed.token
                        LegacyViewAttachmentIdentity.CommitResult.Refused -> return null
                    }
                    token = committedToken
                    pair = Pairing(candidate, committedToken)
                    return committedToken
                } catch (_: IllegalStateException) {
                    return null
                } finally {
                    if (token == null) {
                        v.abort(p) // exact only; invalidation may already have closed P
                        pair = null
                        raw = null
                        try { canvas.removeAll() } catch (_: IllegalStateException) { /* no authority */ }
                    }
                }
            } finally { busy = false }
        }

        /** Same physically installed raw object, without another remove/add. */
        fun rebind(): LegacyViewAttachmentIdentity.Token? {
            if (!onMain || busy || destroyed || !evidence.hostCurrent() ||
                !evidence.holder.matchesCurrent(evidence.lineage)) return null
            val expected = raw ?: return null
            busy = true
            try {
                val p = when (val decision = v.beginAttachment(evidence.host, evidence.lineage)) {
                    is LegacyViewAttachmentIdentity.BeginResult.Begun -> decision.attempt
                    LegacyViewAttachmentIdentity.BeginResult.Blocked -> return null
                }
                try {
                    if (expected.parent !== canvas || raw !== expected || !eligible(p)) return null
                    val t = when (val committed = v.commitAttached(p)) {
                        is LegacyViewAttachmentIdentity.CommitResult.Attached -> committed.token
                        LegacyViewAttachmentIdentity.CommitResult.Refused -> return null
                    }
                    pair = Pairing(expected, t)
                    return t
                } finally { v.abort(p) /* inert after commit */ }
            } finally { busy = false }
        }
    }

    /** Account both attempted/completed calls; a missing worker result can never look like refusal. */
    private fun <A : Any, B : Any> race(left: () -> A, right: () -> B): Pair<A, B> {
        val ready = CountDownLatch(2)
        val go = CountDownLatch(1)
        val attempted = AtomicInteger()
        val completed = AtomicInteger()
        val first = AtomicReference<Any?>()
        val second = AtomicReference<Any?>()
        val failure = AtomicReference<Throwable?>()
        fun worker(action: () -> Any, slot: AtomicReference<Any?>): Thread = Thread {
            ready.countDown()
            try {
                if (!go.await(5, TimeUnit.SECONDS)) error("go timeout")
                attempted.incrementAndGet()
                slot.set(action())
                completed.incrementAndGet()
            } catch (t: Throwable) { failure.compareAndSet(null, t) }
        }
        val a = worker(left, first)
        val b = worker(right, second)
        a.start(); b.start()
        val readyInTime = try { ready.await(5, TimeUnit.SECONDS) } finally { go.countDown() }
        a.join(5000); b.join(5000)
        assertTrue("workers ready", readyInTime)
        assertFalse("left worker live", a.isAlive)
        assertFalse("right worker live", b.isAlive)
        failure.get()?.let { throw AssertionError("worker failed", it) }
        assertEquals(2, attempted.get())
        assertEquals(2, completed.get())
        assertNotNull(first.get()); assertNotNull(second.get())
        @Suppress("UNCHECKED_CAST")
        return Pair(first.get() as A, second.get() as B)
    }

    @Test fun freshBeginBlockedAndExactCommit() {
        val e = Evidence(); val v = LegacyViewAttachmentIdentity()
        assertNull(v.currentToken())
        val p = begun(v.beginAttachment(e.host, e.lineage))
        assertTrue(v.matchesPending(p, e.host, e.lineage)); assertNull(v.currentToken())
        assertSame(LegacyViewAttachmentIdentity.BeginResult.Blocked, v.beginAttachment(e.host, e.lineage))
        assertTrue(v.matchesPending(p, e.host, e.lineage))
        val t = attached(v.commitAttached(p))
        assertFalse(v.matchesPending(p, e.host, e.lineage))
        assertSame(t, v.currentToken()); assertTrue(v.matchesCurrent(t, e.host, e.lineage))
        assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, v.commitAttached(p))
    }

    @Test fun foreignCoreAttemptAndTokenNeverMutateLocalState() {
        val e = Evidence(); val a = LegacyViewAttachmentIdentity(); val b = LegacyViewAttachmentIdentity()
        val p = begun(a.beginAttachment(e.host, e.lineage))
        val q = begun(b.beginAttachment(e.host, e.lineage))
        assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, b.commitAttached(p))
        assertEquals(LegacyViewAttachmentIdentity.AbortResult.REFUSED, b.abort(p))
        val t = attached(a.commitAttached(p))
        assertFalse(b.matchesCurrent(t, e.host, e.lineage))
        assertEquals(LegacyViewAttachmentIdentity.RetireResult.REFUSED, b.retireExact(t))
        assertTrue(b.matchesPending(q, e.host, e.lineage))
    }

    @Test fun sameModuleConstructedEqualBindingIsNotCurrentAuthority() {
        val e = Evidence(); val v = LegacyViewAttachmentIdentity()
        val real = begun(v.beginAttachment(e.host, e.lineage))
        val forged = LegacyViewAttachmentIdentity.Attempt.issue(v, e.host, e.lineage)
        assertNotSame(real, forged)
        assertFalse(v.matchesPending(forged, e.host, e.lineage))
        assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, v.commitAttached(forged))
        assertEquals(LegacyViewAttachmentIdentity.AbortResult.REFUSED, v.abort(forged))
        val realToken = attached(v.commitAttached(real))
        val forgedToken = LegacyViewAttachmentIdentity.Token.issue(v, e.host, e.lineage)
        assertFalse(v.matchesCurrent(forgedToken, e.host, e.lineage))
        assertEquals(LegacyViewAttachmentIdentity.RetireResult.REFUSED, v.retireExact(forgedToken))
        assertSame(realToken, v.currentToken())
    }

    @Test fun abortIsExactAndNewAttemptDoesNotReviveOld() {
        val e = Evidence(); val v = LegacyViewAttachmentIdentity()
        val p = begun(v.beginAttachment(e.host, e.lineage))
        assertEquals(LegacyViewAttachmentIdentity.AbortResult.ABORTED, v.abort(p))
        assertEquals(LegacyViewAttachmentIdentity.AbortResult.REFUSED, v.abort(p))
        assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, v.commitAttached(p))
        assertNull(v.currentToken())
        val q = begun(v.beginAttachment(e.host, e.lineage))
        assertNotSame(p, q)
        assertEquals(LegacyViewAttachmentIdentity.AbortResult.REFUSED, v.abort(p))
        assertTrue(v.matchesPending(q, e.host, e.lineage))
    }

    @Test fun replacementRetiresBeforeExternalRemoveAndNeverRestores() {
        val e = Evidence(); val v = LegacyViewAttachmentIdentity()
        val t1 = attached(v.commitAttached(begun(v.beginAttachment(e.host, e.lineage))))
        val p2 = begun(v.beginAttachment(e.host, e.lineage))
        assertFalse(v.matchesCurrent(t1, e.host, e.lineage)); assertNull(v.currentToken())
        assertTrue(v.matchesPending(p2, e.host, e.lineage))
        assertEquals(LegacyViewAttachmentIdentity.RetireResult.REFUSED, v.retireExact(t1))
        assertTrue(v.matchesPending(p2, e.host, e.lineage))
        assertEquals(LegacyViewAttachmentIdentity.AbortResult.ABORTED, v.abort(p2))
        assertFalse(v.matchesCurrent(t1, e.host, e.lineage))
        val t3 = attached(v.commitAttached(begun(v.beginAttachment(e.host, e.lineage))))
        assertNotSame(t1, t3); assertTrue(v.matchesCurrent(t3, e.host, e.lineage))
    }

    @Test fun staleAttemptCannotCommitOverNewPendingOrAttached() {
        val e = Evidence(); val v = LegacyViewAttachmentIdentity()
        val old = begun(v.beginAttachment(e.host, e.lineage))
        assertEquals(LegacyViewAttachmentIdentity.InvalidateResult.INVALIDATED, v.invalidateOwnerInterval())
        assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, v.commitAttached(old))
        val next = begun(v.beginAttachment(e.host, e.lineage))
        assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, v.commitAttached(old))
        assertEquals(LegacyViewAttachmentIdentity.AbortResult.REFUSED, v.abort(old))
        assertTrue(v.matchesPending(next, e.host, e.lineage))
        val t = attached(v.commitAttached(next))
        assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, v.commitAttached(old))
        assertSame(t, v.currentToken())
    }

    @Test fun exactRetireAndRepeatedInvalidationDoNotTouchSuccessor() {
        val e = Evidence(); val v = LegacyViewAttachmentIdentity()
        val t = attached(v.commitAttached(begun(v.beginAttachment(e.host, e.lineage))))
        assertEquals(LegacyViewAttachmentIdentity.RetireResult.RETIRED, v.retireExact(t))
        assertEquals(LegacyViewAttachmentIdentity.RetireResult.REFUSED, v.retireExact(t))
        assertEquals(LegacyViewAttachmentIdentity.InvalidateResult.ALREADY_EMPTY, v.invalidateOwnerInterval())
        assertEquals(LegacyViewAttachmentIdentity.InvalidateResult.ALREADY_EMPTY, v.invalidateOwnerInterval())
        val newer = attached(v.commitAttached(begun(v.beginAttachment(e.host, e.lineage))))
        assertEquals(LegacyViewAttachmentIdentity.RetireResult.REFUSED, v.retireExact(t))
        assertSame(newer, v.currentToken())
        assertEquals(LegacyViewAttachmentIdentity.InvalidateResult.INVALIDATED, v.invalidateOwnerInterval())
        assertNull(v.currentToken())
    }

    @Test fun wrongHostAndLineageNeverMatchAndDoNotMutate() {
        val e = Evidence(); val v = LegacyViewAttachmentIdentity()
        val wrongHost = e.process.attach(Any(), Any())
        val wrongLineage = LegacySdkLineageHolder().completeSuccess(LegacySdkLineageHolder().admitInit()!!)
        // The unrelated holder above refuses a foreign request, so issue a real second issuer.
        val otherHolder = LegacySdkLineageHolder()
        val otherLineage = otherHolder.completeSuccess(otherHolder.admitInit()!!)!!
        assertNull(wrongLineage)
        val p = begun(v.beginAttachment(e.host, e.lineage))
        assertFalse(v.matchesPending(p, wrongHost, e.lineage))
        assertFalse(v.matchesPending(p, e.host, otherLineage))
        assertTrue(v.matchesPending(p, e.host, e.lineage))
        val t = attached(v.commitAttached(p))
        assertFalse(v.matchesCurrent(t, wrongHost, e.lineage))
        assertFalse(v.matchesCurrent(t, e.host, otherLineage))
        assertSame(t, v.currentToken())
    }

    @Test fun snapshotRetiresAndSameHLSuppliesDistinctFutureToken() {
        val e = Evidence(); val v = LegacyViewAttachmentIdentity()
        val t1 = attached(v.commitAttached(begun(v.beginAttachment(e.host, e.lineage))))
        val snapshot = v.currentToken()
        assertSame(t1, snapshot)
        assertEquals(LegacyViewAttachmentIdentity.InvalidateResult.INVALIDATED, v.invalidateOwnerInterval())
        assertFalse(v.matchesCurrent(t1, e.host, e.lineage))
        val t2 = attached(v.commitAttached(begun(v.beginAttachment(e.host, e.lineage))))
        assertNotSame(t1, t2); assertFalse(v.matchesCurrent(t1, e.host, e.lineage))
        assertTrue(v.matchesCurrent(t2, e.host, e.lineage))
    }

    @Test fun concurrentBeginsHaveOneWinnerAndNoSupersession() {
        val e = Evidence(); val v = LegacyViewAttachmentIdentity()
        val (a, b) = race({ v.beginAttachment(e.host, e.lineage) },
                          { v.beginAttachment(e.host, e.lineage) })
        assertEquals(1, listOf(a, b).count { it is LegacyViewAttachmentIdentity.BeginResult.Begun })
        assertEquals(1, listOf(a, b).count { it === LegacyViewAttachmentIdentity.BeginResult.Blocked })
        val p = begun(if (a is LegacyViewAttachmentIdentity.BeginResult.Begun) a else b)
        assertTrue(v.matchesPending(p, e.host, e.lineage))
    }

    @Test fun commitAbortBothDeterministicOrdersAndActualRace() {
        val e = Evidence()
        run {
            val v = LegacyViewAttachmentIdentity(); val p = begun(v.beginAttachment(e.host, e.lineage))
            val t = attached(v.commitAttached(p))
            assertEquals(LegacyViewAttachmentIdentity.AbortResult.REFUSED, v.abort(p))
            assertSame(t, v.currentToken())
        }
        run {
            val v = LegacyViewAttachmentIdentity(); val p = begun(v.beginAttachment(e.host, e.lineage))
            assertEquals(LegacyViewAttachmentIdentity.AbortResult.ABORTED, v.abort(p))
            assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, v.commitAttached(p))
            assertNull(v.currentToken())
        }
        val v = LegacyViewAttachmentIdentity(); val p = begun(v.beginAttachment(e.host, e.lineage))
        val (commit, abort) = race({ v.commitAttached(p) }, { v.abort(p) })
        if (commit is LegacyViewAttachmentIdentity.CommitResult.Attached) {
            assertEquals(LegacyViewAttachmentIdentity.AbortResult.REFUSED, abort)
            assertSame(commit.token, v.currentToken())
        } else {
            assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, commit)
            assertEquals(LegacyViewAttachmentIdentity.AbortResult.ABORTED, abort)
            assertNull(v.currentToken())
        }
    }

    @Test fun commitInvalidateBothDeterministicOrdersAndActualRace() {
        val e = Evidence()
        run {
            val v = LegacyViewAttachmentIdentity(); val p = begun(v.beginAttachment(e.host, e.lineage))
            assertEquals(LegacyViewAttachmentIdentity.InvalidateResult.INVALIDATED, v.invalidateOwnerInterval())
            assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, v.commitAttached(p))
            assertNull(v.currentToken())
        }
        run {
            val v = LegacyViewAttachmentIdentity(); val p = begun(v.beginAttachment(e.host, e.lineage))
            val t = attached(v.commitAttached(p))
            assertEquals(LegacyViewAttachmentIdentity.InvalidateResult.INVALIDATED, v.invalidateOwnerInterval())
            assertFalse(v.matchesCurrent(t, e.host, e.lineage)); assertNull(v.currentToken())
        }
        val v = LegacyViewAttachmentIdentity(); val p = begun(v.beginAttachment(e.host, e.lineage))
        val (commit, invalidated) = race({ v.commitAttached(p) }, { v.invalidateOwnerInterval() })
        assertEquals(LegacyViewAttachmentIdentity.InvalidateResult.INVALIDATED, invalidated)
        assertNull(v.currentToken())
        if (commit is LegacyViewAttachmentIdentity.CommitResult.Attached)
            assertFalse(v.matchesCurrent(commit.token, e.host, e.lineage))
        else assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, commit)
    }

    @Test fun partialInstallFailuresLeaveNoTokenAndNoOldRevival() {
        for (fail in listOf(Fail.CONSTRUCT, Fail.AFTER_BEGIN, Fail.REMOVE, Fail.ADD, Fail.PARENT, Fail.AFTER_RAW)) {
            val a = FakeA(); val old = a.install()!!
            assertNull(a.install(fail = fail))
            assertNull(a.v.currentToken())
            assertFalse(a.v.matchesCurrent(old, a.evidence.host, a.evidence.lineage))
            val fresh = begun(a.v.beginAttachment(a.evidence.host, a.evidence.lineage))
            assertTrue(a.v.matchesPending(fresh, a.evidence.host, a.evidence.lineage))
            assertEquals(LegacyViewAttachmentIdentity.AbortResult.ABORTED, a.v.abort(fresh))
        }
        val a = FakeA(); val old = a.install()!!
        assertNull(a.install(fail = Fail.BEFORE_BEGIN))
        assertTrue(a.v.matchesCurrent(old, a.evidence.host, a.evidence.lineage))
        val b = FakeA(); b.canvas.failCleanup = true
        assertNull(b.install(fail = Fail.REMOVE))
        assertNull(b.v.currentToken())
    }

    @Test fun fakePhysicalRemoveSeesRetirementBeforeRemoving() {
        val a = FakeA(); val t = a.install()!!
        val removalBefore = a.canvas.removals
        val p = begun(a.v.beginAttachment(a.evidence.host, a.evidence.lineage))
        assertFalse(a.v.matchesCurrent(t, a.evidence.host, a.evidence.lineage))
        assertEquals(removalBefore, a.canvas.removals)
        a.canvas.removeAll()
        assertEquals(removalBefore + 1, a.canvas.removals)
        assertEquals(LegacyViewAttachmentIdentity.AbortResult.ABORTED, a.v.abort(p))
    }

    @Test fun nestedBeginDuringExternalAddCannotSupersedePending() {
        val a = FakeA(); val old = a.install()!!
        val t2 = a.install(duringAdd = { p ->
            assertFalse(a.v.matchesCurrent(old, a.evidence.host, a.evidence.lineage))
            assertTrue(a.v.matchesPending(p, a.evidence.host, a.evidence.lineage))
            assertSame(LegacyViewAttachmentIdentity.BeginResult.Blocked,
                a.v.beginAttachment(a.evidence.host, a.evidence.lineage))
            assertNull(a.install()) // physical nested operation also sees A's busy guard
        })!!
        assertNotSame(old, t2)
        assertTrue(a.use(a.raw!!, t2))
    }

    @Test fun placeholderAndStaleRawReferenceAreNotAuthority() {
        val a = FakeA(); val t = a.install()!!; val old = a.raw!!
        assertTrue(a.placeholder(retainStaleRawForRegression = true))
        assertSame(old, a.raw) // models current M's stale naviView
        assertNull(old.parent)
        assertNull(a.v.currentToken())
        assertFalse(a.use(old, t)); assertFalse(a.assemble(old, t, true, true))
        assertFalse(a.assemble(old, null, true, true))
    }

    @Test fun rawWithoutTokenAndTokenWithWrongRawBothRefuse() {
        val a = FakeA(); val t = a.install()!!; val raw = a.raw!!
        assertTrue(a.use(raw, t))
        assertFalse(a.use(FakeView(), t))
        assertFalse(a.assemble(raw, t, false, true))
        assertFalse(a.assemble(raw, t, true, false))
        assertTrue(a.assemble(raw, t, true, true))
        a.v.retireExact(t)
        assertSame(raw, a.raw)
        assertFalse(a.use(raw, t))
    }

    @Test fun sameViewRemoveAndReaddGetsNewToken() {
        val a = FakeA(); val raw = FakeView()
        val old = a.install(raw)!!
        val next = a.install(raw)!!
        assertNotSame(old, next); assertSame(raw, a.raw)
        assertFalse(a.v.matchesCurrent(old, a.evidence.host, a.evidence.lineage))
        assertTrue(a.use(raw, next))
    }

    @Test fun sameHostPauseResumeRebindsExactPhysicalRawWithNewToken() {
        val a = FakeA(); val t1 = a.install()!!; val raw = a.raw!!
        a.pause(); assertSame(raw, a.raw); assertSame(a.canvas, raw.parent)
        assertFalse(a.use(raw, t1))
        a.resume()
        val t2 = a.rebind()!!
        assertNotSame(t1, t2); assertTrue(a.use(raw, t2)); assertFalse(a.use(raw, t1))
    }

    @Test fun distinctHostReferenceCanRebindButOldTokenNeverMatches() {
        val a = FakeA(); val old = a.install()!!; val raw = a.raw!!
        val oldH = a.evidence.host
        a.newHostInterval()
        assertSame(raw, a.raw); assertSame(a.canvas, raw.parent)
        assertNotSame(oldH, a.evidence.host)
        val next = a.rebind()!!
        assertNotSame(old, next)
        assertFalse(a.v.matchesCurrent(old, oldH, a.evidence.lineage))
        assertFalse(a.v.matchesCurrent(next, oldH, a.evidence.lineage))
        assertTrue(a.use(raw, next))
    }

    @Test fun lineageLossStalesCurrentAndPendingThenNewLineageNeedsFreshToken() {
        val a = FakeA(); val old = a.install()!!; val l1 = a.evidence.lineage
        val l2 = a.lineageLoss()
        assertNotSame(l1, l2)
        assertFalse(a.v.matchesCurrent(old, a.evidence.host, l1))
        assertFalse(a.v.matchesCurrent(old, a.evidence.host, l2))
        val fresh = a.install()!!
        assertTrue(a.v.matchesCurrent(fresh, a.evidence.host, l2))
        val p = begun(a.v.beginAttachment(a.evidence.host, l2))
        val l3 = a.lineageLoss()
        assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, a.v.commitAttached(p))
        assertFalse(a.v.matchesPending(p, a.evidence.host, l3))
        assertNull(a.v.currentToken())
    }

    @Test fun destroyClosesPendingAndCurrentAndNewOwnerRejectsOldHandles() {
        val a = FakeA(); val t = a.install()!!
        val pending = begun(a.v.beginAttachment(a.evidence.host, a.evidence.lineage))
        a.destroy()
        assertNull(a.raw); assertNull(a.v.currentToken())
        assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, a.v.commitAttached(pending))
        assertNull(a.install())
        val b = FakeA()
        assertFalse(b.v.matchesCurrent(t, a.evidence.host, a.evidence.lineage))
        assertEquals(LegacyViewAttachmentIdentity.RetireResult.REFUSED, b.v.retireExact(t))
        assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, b.v.commitAttached(pending))
    }

    @Test fun mapResumeFailureDoesNotChangePhysicalAttachmentIdentity() {
        val a = FakeA(); val t = a.install()!!; val raw = a.raw!!
        try { throw IllegalStateException("fake map resume failure") }
        catch (_: IllegalStateException) { /* map health is separate */ }
        assertTrue(a.use(raw, t))
        assertTrue(a.placeholder())
        assertFalse(a.v.matchesCurrent(t, a.evidence.host, a.evidence.lineage))
    }

    @Test fun offLaneRefusesBeforeViewOrCoreMutation() {
        val a = FakeA(); a.onMain = false
        assertNull(a.install())
        assertEquals(0, a.physicalEffects)
        assertNull(a.v.currentToken())
        a.onMain = true
        assertNotNull(a.install())
    }

    @Test fun reentrantInvalidationDuringExternalAddBlocksNestedRawInstall() {
        val a = FakeA()
        var nested: LegacyViewAttachmentIdentity.Token? = null
        var pendingAtLoss: LegacyViewAttachmentIdentity.Attempt? = null
        val result = a.install(duringAdd = { p ->
            pendingAtLoss = p
            assertTrue(a.busy)
            a.loseWhileBusy()
            assertFalse(a.v.matchesPending(p, a.evidence.host, a.evidence.lineage))
            nested = a.install()
            assertNull(nested)
        })
        assertNull(result); assertNull(a.v.currentToken())
        assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, a.v.commitAttached(pendingAtLoss!!))
        assertFalse(a.busy)
        assertNotNull(a.install()) // only after old external stack has unwound
    }

    @Test fun logicalLossDuringExternalEffectCannotUndoItButStopsNextEffect() {
        val a = FakeA(); var countAtLoss = 0
        assertNull(a.install(duringAdd = { _ ->
            countAtLoss = a.physicalEffects
            a.loseWhileBusy()
        }))
        assertEquals(2, countAtLoss) // remove and add happened; cannot undo the entered add
        assertNull(a.v.currentToken()); assertNull(a.raw)
        assertEquals(countAtLoss, a.physicalEffects) // no further install effect after loss
    }

    @Test fun sourceShapeIsThreeFieldsAndNoRawGraphOrExternalApi() {
        val fields = LegacyViewAttachmentIdentity::class.java.declaredFields.filter {
            !it.isSynthetic && !java.lang.reflect.Modifier.isStatic(it.modifiers)
        }
        assertEquals(setOf("lock", "pending", "current"), fields.map { it.name }.toSet())
        for (klass in listOf(LegacyViewAttachmentIdentity::class.java,
                             LegacyViewAttachmentIdentity.Attempt::class.java,
                             LegacyViewAttachmentIdentity.Token::class.java)) {
            val instance = klass.declaredFields.filter { !it.isSynthetic && !java.lang.reflect.Modifier.isStatic(it.modifiers) }
            for (field in instance) {
                val name = field.type.name
                assertFalse(name, name.startsWith("android."))
                assertFalse(name, name.startsWith("com.kakaomobility."))
                assertFalse(name, java.util.Collection::class.java.isAssignableFrom(field.type))
                assertFalse(name, java.util.Map::class.java.isAssignableFrom(field.type))
                assertFalse(name, Function::class.java.isAssignableFrom(field.type))
            }
        }
        for (klass in listOf(LegacyViewAttachmentIdentity.Attempt::class.java,
                             LegacyViewAttachmentIdentity.Token::class.java)) {
            val names = klass.declaredFields.filter { !java.lang.reflect.Modifier.isStatic(it.modifiers) && !it.isSynthetic }
                .map { it.name }.toSet()
            assertEquals(setOf("owner", "host", "lineage"), names)
        }
        for (method in LegacyViewAttachmentIdentity::class.java.declaredMethods.filter { !it.isSynthetic }) {
            assertTrue(method.parameterTypes.none { Function::class.java.isAssignableFrom(it) })
        }
    }

    @Test fun repeatedIntervalsDoNotAccumulateInCore() {
        val e = Evidence(); val v = LegacyViewAttachmentIdentity()
        val old = mutableListOf<LegacyViewAttachmentIdentity.Token>() // test-only retention
        repeat(100) {
            val t = attached(v.commitAttached(begun(v.beginAttachment(e.host, e.lineage))))
            old.add(t)
            assertEquals(LegacyViewAttachmentIdentity.RetireResult.RETIRED, v.retireExact(t))
        }
        assertNull(v.currentToken())
        val fresh = attached(v.commitAttached(begun(v.beginAttachment(e.host, e.lineage))))
        assertTrue(old.all { !v.matchesCurrent(it, e.host, e.lineage) })
        assertSame(fresh, v.currentToken())
    }
}
