package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacySdkLineageHolder as Holder
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread

class LegacySdkLineageHolderTest {
    @Test fun freshProcessHasNoLineageOrRequest() {
        val holder = Holder()
        assertNull(holder.currentLineage())
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, false), holder.inspect())
    }

    @Test fun exactSuccessPublishesOneCurrentIdentity() {
        val holder = Holder()
        val request = holder.admitInit()!!
        assertNull(holder.currentLineage())
        assertEquals(Holder.RequestPhase.PENDING, holder.inspect().requestPhase)
        val lineage = holder.completeSuccess(request)!!
        assertSame(lineage, holder.currentLineage())
        assertTrue(holder.matchesCurrent(lineage))
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, true), holder.inspect())
    }

    @Test fun pendingAdmissionRefusesOverlapWithoutChangingFirstRequest() {
        val holder = Holder()
        val first = holder.admitInit()!!
        assertNull(holder.admitInit())
        assertNull(holder.currentLineage())
        assertEquals(Holder.RequestPhase.PENDING, holder.inspect().requestPhase)
        assertNotNull(holder.completeSuccess(first))
    }

    @Test fun foreignRequestCannotCompleteOrPoisonAnotherHolder() {
        val a = Holder()
        val b = Holder()
        val ar = a.admitInit()!!
        val br = b.admitInit()!!
        assertNull(b.completeSuccess(ar))
        assertFalse(b.completeFailure(ar))
        assertFalse(b.markUncertain(ar))
        assertNull(a.completeSuccess(br))
        assertFalse(a.completeFailure(br))
        assertFalse(a.markUncertain(br))
        assertEquals(Holder.RequestPhase.PENDING, a.inspect().requestPhase)
        assertEquals(Holder.RequestPhase.PENDING, b.inspect().requestPhase)
        assertNull(a.currentLineage())
        assertNull(b.currentLineage())
        assertNotNull(a.completeSuccess(ar))
        assertNotNull(b.completeSuccess(br))
    }

    @Test fun duplicateSuccessCannotReplaceOrRemovePublishedLineage() {
        val holder = Holder()
        val request = holder.admitInit()!!
        val published = holder.completeSuccess(request)!!
        assertNull(holder.completeSuccess(request))
        assertFalse(holder.completeFailure(request))
        assertFalse(holder.markUncertain(request))
        assertSame(published, holder.currentLineage())
        assertTrue(holder.matchesCurrent(published))
    }

    @Test fun definitiveFailurePermitsOnlyNewRequestAndNeverPublishesLineage() {
        val holder = Holder()
        val request = holder.admitInit()!!
        assertTrue(holder.completeFailure(request))
        assertNull(holder.currentLineage())
        assertEquals(Holder.RequestPhase.NONE, holder.inspect().requestPhase)
        assertNull(holder.completeSuccess(request))
        assertFalse(holder.completeFailure(request))
        assertFalse(holder.markUncertain(request))
        val next = holder.admitInit()!!
        assertNotSame(request, next)
        assertNotNull(holder.completeSuccess(next))
    }

    @Test fun uncertaintyIsAbsorbingAndBlocksAdmission() {
        val holder = Holder()
        val request = holder.admitInit()!!
        assertTrue(holder.markUncertain(request))
        repeat(8) {
            assertNull(holder.admitInit())
            assertNull(holder.completeSuccess(request))
            assertFalse(holder.completeFailure(request))
            assertFalse(holder.markUncertain(request))
            assertNull(holder.currentLineage())
            assertEquals(Holder.Diagnostic(Holder.RequestPhase.UNCERTAIN, false), holder.inspect())
        }
    }

    @Test fun reinitAdmissionInvalidatesOldLineageBeforeCompletion() {
        val holder = Holder()
        val old = holder.completeSuccess(holder.admitInit()!!)!!
        assertTrue(holder.matchesCurrent(old))
        val second = holder.admitInit()!!
        assertNull(holder.currentLineage())
        assertFalse(holder.matchesCurrent(old))
        assertEquals(Holder.RequestPhase.PENDING, holder.inspect().requestPhase)
        val fresh = holder.completeSuccess(second)!!
        assertNotSame(old, fresh)
        assertFalse(holder.matchesCurrent(old))
        assertTrue(holder.matchesCurrent(fresh))
    }

    @Test fun staleRequestCannotDamageNewPendingRequest() {
        val holder = Holder()
        val first = holder.admitInit()!!
        holder.completeSuccess(first)!!
        val second = holder.admitInit()!!
        assertNull(holder.completeSuccess(first))
        assertFalse(holder.completeFailure(first))
        assertFalse(holder.markUncertain(first))
        assertNull(holder.currentLineage())
        assertEquals(Holder.RequestPhase.PENDING, holder.inspect().requestPhase)
        assertNotNull(holder.completeSuccess(second))
    }

    @Test fun oldLineageNeverRevivesAcrossFailedAndSuccessfulReinitializations() {
        val holder = Holder()
        val first = holder.completeSuccess(holder.admitInit()!!)!!
        val secondRequest = holder.admitInit()!!
        assertFalse(holder.matchesCurrent(first))
        assertTrue(holder.completeFailure(secondRequest))
        assertNull(holder.currentLineage())
        assertFalse(holder.matchesCurrent(first))
        val third = holder.completeSuccess(holder.admitInit()!!)!!
        assertNotSame(first, third)
        assertFalse(holder.matchesCurrent(first))
        assertTrue(holder.matchesCurrent(third))
    }

    @Test fun heldSnapshotMustBeRecheckedAfterAdmission() {
        val holder = Holder()
        val snapshot = holder.completeSuccess(holder.admitInit()!!)!!
        assertSame(snapshot, holder.currentLineage())
        holder.admitInit()!!
        assertNotNull(snapshot)
        assertFalse(holder.matchesCurrent(snapshot))
    }

    @Test fun lineageFromAnotherProcessRealmIsForeign() {
        val a = Holder()
        val b = Holder()
        val al = a.completeSuccess(a.admitInit()!!)!!
        val bl = b.completeSuccess(b.admitInit()!!)!!
        assertFalse(a.matchesCurrent(bl))
        assertFalse(b.matchesCurrent(al))
        assertTrue(a.matchesCurrent(al))
        assertTrue(b.matchesCurrent(bl))
    }

    @Test fun exactSuccessRequiresNoHostOrAppReference() {
        val holder = Holder()
        val request = holder.admitInit()!!
        val lineage = holder.completeSuccess(request)!!
        assertTrue(holder.matchesCurrent(lineage))
        assertEquals(Holder.RequestPhase.NONE, holder.inspect().requestPhase)
    }

    @Test fun tokenConstructionAndAuthorityHaveNoScalarPath() {
        for (type in arrayOf(Holder.InitRequest::class.java, Holder.Lineage::class.java, Holder.Dispatch::class.java)) {
            assertTrue(type.declaredConstructors.filterNot { it.isSynthetic }.all { java.lang.reflect.Modifier.isPrivate(it.modifiers) })
            assertFalse(type.declaredFields.any {
                it.type == java.lang.Long.TYPE || it.type == String::class.java ||
                    java.util.UUID::class.java.isAssignableFrom(it.type)
            })
        }
        val holder = Holder()
        val first = holder.completeSuccess(holder.admitInit()!!)!!
        assertFalse(Holder().matchesCurrent(first))
    }

    @Test fun holderHasOnlyConstantSizeLocalStateAndNoExternalDependency() {
        val forbidden = arrayOf("android.", "com.kakaomobility.", "LegacyGuidanceOwnership",
            "LegacyGuidanceDelegateEpoch", "LegacyHostGeneration", "ActiveGuidanceObservation",
            "MainActivity", "KNApplication")
        val types = arrayOf(Holder::class.java, Holder.InitRequest::class.java,
            Holder.Lineage::class.java, Holder.Diagnostic::class.java, Holder.Dispatch::class.java)
        for (type in types) {
            for (field in type.declaredFields) {
                val name = field.type.name
                assertTrue(name, forbidden.none { name.contains(it) })
                assertFalse(name, java.util.Collection::class.java.isAssignableFrom(field.type))
                assertFalse(name, java.util.Map::class.java.isAssignableFrom(field.type))
                assertFalse(name, java.util.Queue::class.java.isAssignableFrom(field.type))
                assertFalse(name, Throwable::class.java.isAssignableFrom(field.type))
                assertFalse(name, Function::class.java.isAssignableFrom(field.type))
            }
        }
        assertFalse(Holder::class.java.declaredMethods.any { method ->
            method.parameterTypes.any { Function::class.java.isAssignableFrom(it) }
        })
    }

    @Test fun simultaneousAdmissionHasOneWinner() {
        val holder = Holder()
        val ready = CountDownLatch(2)
        val go = CountDownLatch(1)
        val results = Array(2) { AtomicReference<Holder.InitRequest?>() }
        val workers = (0..1).map { index ->
            thread {
                ready.countDown()
                if (go.await(5, TimeUnit.SECONDS)) results[index].set(holder.admitInit())
            }
        }
        try {
            assertTrue(ready.await(5, TimeUnit.SECONDS))
        } finally {
            go.countDown()
            workers.forEach { it.join(5000) }
        }
        assertTrue(workers.none { it.isAlive })
        val winners = results.mapNotNull { it.get() }
        assertEquals(1, winners.size)
        assertEquals(Holder.RequestPhase.PENDING, holder.inspect().requestPhase)
        assertNull(holder.currentLineage())
        assertNotNull(holder.completeSuccess(winners.single()))
    }

    @Test fun dispatchCurrentExactLineageRunsOnceWithoutChangingInitState() {
        val holder=Holder();val lineage=holder.completeSuccess(holder.admitInit()!!)!!
        val dispatch=holder.prepareDispatch(lineage);var calls=0
        val before=holder.inspect()
        assertEquals("done",dispatch.execute { calls++;"done" })
        assertNull(dispatch.execute { calls++;"again" })
        assertEquals(1,calls);assertEquals(before,holder.inspect())
        assertSame(lineage,holder.currentLineage());assertTrue(holder.matchesCurrent(lineage))
    }

    @Test fun dispatchForeignLineageAndInvalidatedLineageCannotExecuteOrRevive() {
        val a=Holder();val b=Holder()
        val lineage=a.completeSuccess(a.admitInit()!!)!!
        val foreign=b.prepareDispatch(lineage)
        assertNull(foreign.execute { error("foreign lineage") })
        val held=a.prepareDispatch(lineage)
        val pending=a.admitInit()!!
        assertNull(held.execute { error("invalidated lineage") })
        val fresh=a.completeSuccess(pending)!!
        assertNull(held.execute { error("denied token revival") })
        assertNull(a.prepareDispatch(lineage).execute { error("old lineage") })
        assertEquals("fresh",a.prepareDispatch(fresh).execute { "fresh" })
        assertSame(fresh,a.currentLineage())
    }

    @Test fun dispatchRevokedLineageDeniesBeforeAndAllowsOnlyAlreadyCommittedExecution() {
        val holder=Holder();val request=holder.admitInit()!!
        val lineage=holder.completeSuccess(request)!!
        val denied=holder.prepareDispatch(lineage);val started=holder.prepareDispatch(lineage)
        val event=LegacySdkInitInvocationSettlement.EventResult(
            LegacySdkInitInvocationSettlement.Phase.COMMITTED_SUCCESS,
            LegacySdkInitInvocationSettlement.Disposition.CONTRADICTION,true,lineage)
        var calls=0
        assertEquals("started",started.execute {
            holder.notifySettled(request,event)
            assertFalse(holder.matchesCurrent(lineage))
            assertNull(denied.execute { error("revocation won") })
            assertNull(started.execute { error("duplicate committed execution") })
            assertNull(holder.prepareDispatch(lineage).execute { error("future dispatch") })
            calls++;"started"
        })
        assertEquals(1,calls);assertSame(Holder.EnsureResult.Blocked,holder.ensureLineageOrAdmit())
    }

    @Test fun dispatchOperationDoesNotHoldCanonicalLockAndThrowNeverRetries() {
        val holder=Holder();val lineage=holder.completeSuccess(holder.admitInit()!!)!!
        val dispatch=holder.prepareDispatch(lineage)
        val lock=Holder::class.java.getDeclaredField("lock").apply { isAccessible=true }.get(holder)
        val failure=IllegalStateException("provider")
        try {
            dispatch.execute {
                assertFalse(Thread.holdsLock(lock))
                val observed=CountDownLatch(1)
                val worker=thread { holder.inspect();observed.countDown() }
                try { assertTrue(observed.await(5,TimeUnit.SECONDS)) } finally { worker.join(5000) }
                assertFalse(worker.isAlive)
                throw failure
            }
            fail("expected provider failure")
        } catch (problem: IllegalStateException) { assertSame(failure,problem) }
        assertNull(dispatch.execute { error("retry") })
    }

    @Test fun dispatchConcurrentExecutionsHaveExactlyOneCommittedOperation() {
        val holder=Holder();val lineage=holder.completeSuccess(holder.admitInit()!!)!!
        val dispatch=holder.prepareDispatch(lineage);val calls=java.util.concurrent.atomic.AtomicInteger()
        val (a,b)=race({ dispatch.execute { calls.incrementAndGet();"done" } ?: "denied" },
            { dispatch.execute { calls.incrementAndGet();"done" } ?: "denied" })
        assertEquals(setOf("done","denied"),setOf(a,b));assertEquals(1,calls.get())
    }

    @Test fun dispatchFieldInventoryIsExactProcessOnlyAndStoresNoOperation() {
        val fields=Holder.Dispatch::class.java.declaredFields.filterNot { it.isSynthetic || it.name=="Companion" }
        assertEquals(setOf("owner","lineage","phase"),fields.map { it.name }.toSet())
        assertEquals(Holder::class.java,fields.single { it.name=="owner" }.type)
        assertEquals(Holder.Lineage::class.java,fields.single { it.name=="lineage" }.type)
        assertTrue(fields.single { it.name=="phase" }.type.isEnum)
    }

    /** Both callable methods run; failures, missing results, and nonterminating workers fail. */
    private fun <A : Any, B : Any> race(
        first: () -> A,
        second: () -> B,
    ): Pair<A, B> {
        val ready = CountDownLatch(2)
        val go = CountDownLatch(1)
        val attempted = java.util.concurrent.atomic.AtomicInteger()
        val completed = java.util.concurrent.atomic.AtomicInteger()
        val failure = AtomicReference<Throwable?>()
        val a = AtomicReference<A?>()
        val b = AtomicReference<B?>()
        fun worker(action: () -> Unit) = thread {
            try {
                ready.countDown()
                if (!go.await(5, TimeUnit.SECONDS)) throw AssertionError("go timed out")
                attempted.incrementAndGet()
                action()
                completed.incrementAndGet()
            } catch (problem: Throwable) {
                failure.compareAndSet(null, problem)
            }
        }
        val workers = listOf(worker { a.set(first()) }, worker { b.set(second()) })
        try {
            assertTrue("workers not ready", ready.await(5, TimeUnit.SECONDS))
        } finally {
            go.countDown()
            workers.forEach { it.join(5000) }
        }
        assertTrue("worker still alive", workers.none { it.isAlive })
        failure.get()?.let { throw AssertionError("worker failed", it) }
        assertEquals("attempted", 2, attempted.get())
        assertEquals("completed", 2, completed.get())
        return (a.get() ?: throw AssertionError("first result missing")) to
            (b.get() ?: throw AssertionError("second result missing"))
    }

    private fun waiting(holder: Holder, request: Holder.InitRequest):
        LegacySdkInitInvocationSettlement {
        return LegacySdkInitInvocationSettlement(holder, request).also {
            val returned = it.recordReturned()
            assertEquals(LegacySdkInitInvocationSettlement.Phase.RETURNED_WAITING, returned.phase)
        }
    }

    private fun admitted(holder: Holder): Holder.InitRequest =
        (holder.ensureLineageOrAdmit() as Holder.EnsureResult.Admitted).request

    @Test fun atomicFreshPendingAndHealthyPreserveExactTokens() {
        val holder = Holder()
        val request = admitted(holder)
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.PENDING, false), holder.inspect())
        assertSame(Holder.EnsureResult.Blocked, holder.ensureLineageOrAdmit())
        val lineage = holder.completeSuccess(request)!!
        repeat(8) {
            val result = holder.ensureLineageOrAdmit() as Holder.EnsureResult.Current
            assertSame(lineage, result.lineage)
            assertSame(lineage, holder.currentLineage())
            assertTrue(holder.matchesCurrent(result.lineage))
            assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, true), holder.inspect())
        }
        assertNull(holder.completeSuccess(request))
    }

    @Test fun atomicUncertaintyBlocksAndConfirmedFailureAdmitsOnlyFreshRequest() {
        val uncertain = Holder()
        val old = admitted(uncertain)
        assertTrue(uncertain.markUncertain(old))
        repeat(8) {
            assertSame(Holder.EnsureResult.Blocked, uncertain.ensureLineageOrAdmit())
            assertEquals(Holder.Diagnostic(Holder.RequestPhase.UNCERTAIN, false), uncertain.inspect())
        }
        assertNull(uncertain.completeSuccess(old))
        assertFalse(uncertain.completeFailure(old))

        val failed = Holder()
        val first = admitted(failed)
        assertTrue(failed.completeFailure(first))
        val second = admitted(failed)
        assertNotSame(first, second)
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.PENDING, false), failed.inspect())
        assertNull(failed.completeSuccess(first))
        assertNotNull(failed.completeSuccess(second))
    }

    @Test fun successPublishedBeforeAtomicDecisionReturnsExactCurrent() {
        val holder = Holder()
        val settlement = waiting(holder, admitted(holder))
        val published = CountDownLatch(1)
        val (committed, decision) = race(
            {
                settlement.recordCompletion(LegacySdkInitInvocationSettlement.CompletionKind.SUCCESS)
                    .also { published.countDown() }
            },
            {
                assertTrue("publication timed out", published.await(5, TimeUnit.SECONDS))
                holder.ensureLineageOrAdmit()
            },
        )
        assertEquals(LegacySdkInitInvocationSettlement.Disposition.COMMITTED, committed.disposition)
        val lineage = committed.lineage!!
        assertSame(lineage, (decision as Holder.EnsureResult.Current).lineage)
        assertSame(lineage, holder.currentLineage())
        assertTrue(holder.matchesCurrent(lineage))
    }

    @Test fun atomicDecisionBeforeWorkerSuccessBlocksAndPreservesPublication() {
        val holder = Holder()
        val settlement = waiting(holder, admitted(holder))
        val decided = CountDownLatch(1)
        val (decision, committed) = race(
            { holder.ensureLineageOrAdmit().also { decided.countDown() } },
            {
                assertTrue("decision timed out", decided.await(5, TimeUnit.SECONDS))
                settlement.recordCompletion(LegacySdkInitInvocationSettlement.CompletionKind.SUCCESS)
            },
        )
        assertSame(Holder.EnsureResult.Blocked, decision)
        val lineage = committed.lineage!!
        assertEquals(LegacySdkInitInvocationSettlement.Disposition.COMMITTED, committed.disposition)
        assertSame(lineage, holder.currentLineage())
        assertTrue(holder.matchesCurrent(lineage))
    }

    @Test fun actualSuccessRaceNeverAdmitsAndLeavesExactPublishedLineage() {
        val holder = Holder()
        val settlement = waiting(holder, admitted(holder))
        val (decision, committed) = race(
            { holder.ensureLineageOrAdmit() },
            { settlement.recordCompletion(LegacySdkInitInvocationSettlement.CompletionKind.SUCCESS) },
        )
        val lineage = committed.lineage!!
        assertEquals(LegacySdkInitInvocationSettlement.Disposition.COMMITTED, committed.disposition)
        assertTrue(decision === Holder.EnsureResult.Blocked ||
            decision is Holder.EnsureResult.Current)
        if (decision is Holder.EnsureResult.Current) assertSame(lineage, decision.lineage)
        assertSame(lineage, holder.currentLineage())
        assertTrue(holder.matchesCurrent(lineage))
    }

    @Test fun failureBothOrdersAndActualRaceHaveOnlyLegalStates() {
        val first = Holder()
        val oldFirst = admitted(first)
        val failed = CountDownLatch(1)
        val (closed, retry) = race(
            { first.completeFailure(oldFirst).also { failed.countDown() } },
            {
                assertTrue("failure timed out", failed.await(5, TimeUnit.SECONDS))
                first.ensureLineageOrAdmit()
            },
        )
        assertTrue(closed)
        val newRequest = (retry as Holder.EnsureResult.Admitted).request
        assertNotSame(oldFirst, newRequest)
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.PENDING, false), first.inspect())
        assertNotNull(first.completeSuccess(newRequest))

        val second = Holder()
        val oldSecond = admitted(second)
        val decided = CountDownLatch(1)
        val (blocked, closedAfter) = race(
            { second.ensureLineageOrAdmit().also { decided.countDown() } },
            {
                assertTrue("decision timed out", decided.await(5, TimeUnit.SECONDS))
                second.completeFailure(oldSecond)
            },
        )
        assertSame(Holder.EnsureResult.Blocked, blocked)
        assertTrue(closedAfter)
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, false), second.inspect())

        val racing = Holder()
        val oldRacing = admitted(racing)
        val (choice, failure) = race(
            { racing.ensureLineageOrAdmit() },
            { racing.completeFailure(oldRacing) },
        )
        assertTrue(failure)
        when (choice) {
            Holder.EnsureResult.Blocked ->
                assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, false), racing.inspect())
            is Holder.EnsureResult.Admitted -> {
                assertNotSame(oldRacing, choice.request)
                assertEquals(Holder.Diagnostic(Holder.RequestPhase.PENDING, false), racing.inspect())
                assertNull(racing.completeSuccess(oldRacing))
                assertNotNull(racing.completeSuccess(choice.request))
            }
            else -> fail("failure race returned invalid result: $choice")
        }
    }

    @Test fun uncertaintyBothOrdersAndActualRaceAlwaysBlock() {
        val before = Holder()
        val first = admitted(before)
        val marked = CountDownLatch(1)
        val (uncertain, decision) = race(
            { before.markUncertain(first).also { marked.countDown() } },
            {
                assertTrue("uncertainty timed out", marked.await(5, TimeUnit.SECONDS))
                before.ensureLineageOrAdmit()
            },
        )
        assertTrue(uncertain)
        assertSame(Holder.EnsureResult.Blocked, decision)

        val after = Holder()
        val second = admitted(after)
        val decided = CountDownLatch(1)
        val (blocked, markedAfter) = race(
            { after.ensureLineageOrAdmit().also { decided.countDown() } },
            {
                assertTrue("decision timed out", decided.await(5, TimeUnit.SECONDS))
                after.markUncertain(second)
            },
        )
        assertSame(Holder.EnsureResult.Blocked, blocked)
        assertTrue(markedAfter)

        val racing = Holder()
        val third = admitted(racing)
        val (racedDecision, racedMark) = race(
            { racing.ensureLineageOrAdmit() },
            { racing.markUncertain(third) },
        )
        assertSame(Holder.EnsureResult.Blocked, racedDecision)
        assertTrue(racedMark)
        for (holder in listOf(before, after, racing)) {
            assertEquals(Holder.Diagnostic(Holder.RequestPhase.UNCERTAIN, false), holder.inspect())
            assertSame(Holder.EnsureResult.Blocked, holder.ensureLineageOrAdmit())
        }
    }

    @Test fun twoFreshDecisionsHaveOneAdmissionAndTwoHealthyDecisionsShareLineage() {
        val holder = Holder()
        val (a, b) = race(
            { holder.ensureLineageOrAdmit() },
            { holder.ensureLineageOrAdmit() },
        )
        val results = listOf(a, b)
        assertEquals(1, results.count { it is Holder.EnsureResult.Admitted })
        assertEquals(1, results.count { it === Holder.EnsureResult.Blocked })
        val request = (results.single { it is Holder.EnsureResult.Admitted } as
            Holder.EnsureResult.Admitted).request
        val lineage = holder.completeSuccess(request)!!
        val (currentA, currentB) = race(
            { holder.ensureLineageOrAdmit() },
            { holder.ensureLineageOrAdmit() },
        )
        assertSame(lineage, (currentA as Holder.EnsureResult.Current).lineage)
        assertSame(lineage, (currentB as Holder.EnsureResult.Current).lineage)
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, true), holder.inspect())
        assertTrue(holder.matchesCurrent(lineage))
    }

    @Test fun legacyAdmissionStillInvalidatesSnapshotAndAtomicDecisionThenBlocks() {
        val holder = Holder()
        val initial = admitted(holder)
        val lineage = holder.completeSuccess(initial)!!
        val snapshot = (holder.ensureLineageOrAdmit() as Holder.EnsureResult.Current).lineage
        assertSame(lineage, snapshot)
        val reinit = holder.admitInit()!!
        assertNotSame(initial, reinit)
        assertFalse(holder.matchesCurrent(snapshot))
        assertNull(holder.currentLineage())
        assertSame(Holder.EnsureResult.Blocked, holder.ensureLineageOrAdmit())
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.PENDING, false), holder.inspect())
        assertNotNull(holder.completeSuccess(reinit))
    }

    @Test fun originalSeparateCallCompositeRemainsUnsafeOnlyForLegacyAdmission() {
        val old = Holder()
        val request = old.admitInit()!!
        assertNull(old.currentLineage()) // separate read while R1 is pending
        val published = old.completeSuccess(request)!! // worker publishes between calls
        val next = old.admitInit()!! // explicit invalidating primitive still does so
        assertFalse(old.matchesCurrent(published))
        assertNull(old.currentLineage())
        assertNotSame(request, next)

        val atomic = Holder()
        val r = admitted(atomic)
        val l = atomic.completeSuccess(r)!!
        assertSame(l, (atomic.ensureLineageOrAdmit() as Holder.EnsureResult.Current).lineage)
        assertTrue(atomic.matchesCurrent(l))
    }

    @Test fun atomicResultShapeAndHolderStateRemainBoundedAndPure() {
        val alternatives = Holder.EnsureResult::class.java.declaredClasses
            .filterNot { it.isSynthetic }.map { it.simpleName }.toSet()
        assertEquals(setOf("Current", "Admitted", "Blocked"), alternatives)
        val currentFields = Holder.EnsureResult.Current::class.java.declaredFields
            .filterNot { it.isSynthetic }
        val admittedFields = Holder.EnsureResult.Admitted::class.java.declaredFields
            .filterNot { it.isSynthetic }
        val blockedFields = Holder.EnsureResult.Blocked::class.java.declaredFields
            .filterNot { it.isSynthetic || it.name == "INSTANCE" }
        assertEquals(listOf(Holder.Lineage::class.java), currentFields.map { it.type })
        assertEquals(listOf(Holder.InitRequest::class.java), admittedFields.map { it.type })
        assertTrue(blockedFields.isEmpty())
        val holderFields = Holder::class.java.declaredFields.filterNot { it.isSynthetic }
        assertEquals(setOf("lock", "outstanding", "requestPhase", "current",
            "settledRequest", "revoked", "publishedOutcome", "notifications"),
            holderFields.map { it.name }.toSet())
        val types = listOf(Holder::class.java, Holder.EnsureResult::class.java,
            Holder.EnsureResult.Current::class.java, Holder.EnsureResult.Admitted::class.java,
            Holder.EnsureResult.Blocked::class.java)
        val forbidden = listOf("android.", "com.kakaomobility.", "MainActivity",
            "KNApplication", "LegacySdkInitInvocationSettlement")
        for (type in types) {
            for (field in type.declaredFields.filterNot { it.isSynthetic }) {
                assertTrue(field.type.name, forbidden.none { field.type.name.contains(it) })
                assertFalse(Function::class.java.isAssignableFrom(field.type))
                assertFalse(java.util.Collection::class.java.isAssignableFrom(field.type))
                assertFalse(Throwable::class.java.isAssignableFrom(field.type))
            }
            assertTrue(type.name, type.declaredMethods.none { method ->
                method.parameterTypes.any {
                    Function::class.java.isAssignableFrom(it) ||
                        Runnable::class.java.isAssignableFrom(it) ||
                        java.util.function.Supplier::class.java.isAssignableFrom(it)
                }
            })
        }
        assertFalse(Holder::class.java.declaredMethods.any {
            it.name.contains("reset", true) || it.name.contains("restore", true) ||
                it.name.contains("rollback", true) || it.name.contains("force", true) ||
                it.name.contains("recover", true)
        })
    }
}
