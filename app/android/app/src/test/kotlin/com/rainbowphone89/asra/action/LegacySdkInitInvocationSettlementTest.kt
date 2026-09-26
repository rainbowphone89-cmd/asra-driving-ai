package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacySdkInitInvocationSettlement as Settlement
import com.rainbowphone89.asra.action.LegacySdkLineageHolder as Holder
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread

class LegacySdkInitInvocationSettlementTest {
    private fun admitted(): Pair<Holder, Settlement> {
        val holder = Holder()
        return holder to Settlement(holder, holder.admitInit()!!)
    }

    private fun assertPending(holder: Holder) {
        assertEquals(Holder.RequestPhase.PENDING, holder.inspect().requestPhase)
        assertNull(holder.currentLineage())
    }

    private fun assertUncertain(holder: Holder) {
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.UNCERTAIN, false), holder.inspect())
        assertNull(holder.admitInit())
        assertNull(holder.currentLineage())
    }

    /**
     * Both workers must enter their target method and return. A null/unset slot cannot be
     * mistaken for a refused call. Failures and timeouts are reported to the test thread.
     */
    private fun race(
        first: () -> Settlement.EventResult,
        second: () -> Settlement.EventResult,
    ): Pair<Settlement.EventResult, Settlement.EventResult> {
        val ready = CountDownLatch(2)
        val go = CountDownLatch(1)
        val attempted = AtomicInteger()
        val completed = AtomicInteger()
        val failure = AtomicReference<Throwable?>()
        val results = Array(2) { AtomicReference<Settlement.EventResult?>() }
        val actions = listOf(first, second)
        val workers = actions.mapIndexed { index, action ->
            thread {
                try {
                    ready.countDown()
                    if (!go.await(5, TimeUnit.SECONDS)) throw AssertionError("start barrier timed out")
                    attempted.incrementAndGet()
                    results[index].set(action())
                    completed.incrementAndGet()
                } catch (problem: Throwable) {
                    failure.compareAndSet(null, problem)
                }
            }
        }
        try {
            assertTrue("workers not ready", ready.await(5, TimeUnit.SECONDS))
        } finally {
            go.countDown()
            workers.forEach { it.join(5000) }
        }
        assertTrue("worker still running", workers.none { it.isAlive })
        failure.get()?.let { throw AssertionError("worker failed", it) }
        assertEquals("target attempts", 2, attempted.get())
        assertEquals("target completions", 2, completed.get())
        return results[0].get()!! to results[1].get()!!
    }

    @Test fun freshConstructionDoesNotAdmitOrComplete() {
        val (holder, settlement) = admitted()
        assertEquals(Settlement.Diagnostic(Settlement.Phase.INVOKING, Settlement.Candidate.NONE),
            settlement.inspect())
        assertPending(holder)
    }

    @Test fun synchronousSuccessStagesWithoutPublishingOrAllowingOverlap() {
        val (holder, settlement) = admitted()
        val staged = settlement.recordCompletion(Settlement.CompletionKind.SUCCESS)
        assertEquals(Settlement.Disposition.STAGED, staged.disposition)
        assertEquals(Settlement.Phase.INVOKING, staged.phase)
        assertFalse(staged.protocolViolation)
        assertNull(staged.lineage)
        assertEquals(Settlement.Candidate.SUCCESS, settlement.inspect().candidate)
        assertPending(holder)
        assertNull(holder.admitInit())
    }

    @Test fun synchronousFailureStagesWithoutOpeningRetry() {
        val (holder, settlement) = admitted()
        val staged = settlement.recordCompletion(Settlement.CompletionKind.FAILURE)
        assertEquals(Settlement.Disposition.STAGED, staged.disposition)
        assertEquals(Settlement.Candidate.FAILURE, settlement.inspect().candidate)
        assertFalse(staged.protocolViolation)
        assertNull(staged.lineage)
        assertPending(holder)
        assertNull(holder.admitInit())
    }

    @Test fun stagedSuccessCommitsOnlyOnNormalReturnWithExactLineage() {
        val (holder, settlement) = admitted()
        settlement.recordCompletion(Settlement.CompletionKind.SUCCESS)
        assertPending(holder)
        val result = settlement.recordReturned()
        assertEquals(Settlement.Phase.COMMITTED_SUCCESS, result.phase)
        assertEquals(Settlement.Disposition.COMMITTED, result.disposition)
        assertFalse(result.protocolViolation)
        val lineage = result.lineage!!
        assertSame(lineage, holder.currentLineage())
        assertTrue(holder.matchesCurrent(lineage))
        assertEquals(Settlement.Candidate.NONE, settlement.inspect().candidate)
    }

    @Test fun stagedFailureClosesRequestOnlyOnNormalReturn() {
        val (holder, settlement) = admitted()
        settlement.recordCompletion(Settlement.CompletionKind.FAILURE)
        assertNull(holder.admitInit())
        val result = settlement.recordReturned()
        assertEquals(Settlement.Phase.COMMITTED_FAILURE, result.phase)
        assertEquals(Settlement.Disposition.COMMITTED, result.disposition)
        assertFalse(result.protocolViolation)
        assertNull(result.lineage)
        assertEquals(Settlement.Candidate.NONE, settlement.inspect().candidate)
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, false), holder.inspect())
        assertNotNull(holder.admitInit())
    }

    @Test fun eitherStagedCandidateThenThrowIsAbsorbingUncertainty() {
        for (kind in Settlement.CompletionKind.values()) {
            val (holder, settlement) = admitted()
            settlement.recordCompletion(kind)
            val result = settlement.recordThrown()
            assertEquals(Settlement.Phase.COMMITTED_UNCERTAIN, result.phase)
            assertEquals(Settlement.Disposition.COMMITTED, result.disposition)
            assertFalse(result.protocolViolation)
            assertNull(result.lineage)
            assertEquals(Settlement.Candidate.NONE, settlement.inspect().candidate)
            assertUncertain(holder)
        }
    }

    @Test fun throwBeforeAnyCompletionBlocksAllLaterCallbacks() {
        val (holder, settlement) = admitted()
        val result = settlement.recordThrown()
        assertEquals(Settlement.Phase.COMMITTED_UNCERTAIN, result.phase)
        assertEquals(Settlement.Disposition.COMMITTED, result.disposition)
        for (kind in Settlement.CompletionKind.values()) {
            val late = settlement.recordCompletion(kind)
            assertEquals(Settlement.Disposition.IGNORED, late.disposition)
            assertFalse(late.protocolViolation)
            assertNull(late.lineage)
        }
        assertUncertain(holder)
    }

    @Test fun normalReturnWithoutCallbackRemainsWaitingAndPending() {
        val (holder, settlement) = admitted()
        val waiting = settlement.recordReturned()
        assertEquals(Settlement.Phase.RETURNED_WAITING, waiting.phase)
        assertEquals(Settlement.Disposition.WAITING, waiting.disposition)
        assertEquals(Settlement.Candidate.NONE, settlement.inspect().candidate)
        assertNull(waiting.lineage)
        assertPending(holder)
        val repeated = settlement.recordReturned()
        assertEquals(Settlement.Disposition.DUPLICATE, repeated.disposition)
        assertFalse(repeated.protocolViolation)
        assertPending(holder)
    }

    @Test fun callbackAfterReturnCommitsOnlyItsFirstExactOutcome() {
        for (kind in Settlement.CompletionKind.values()) {
            val (holder, settlement) = admitted()
            settlement.recordReturned()
            val committed = settlement.recordCompletion(kind)
            assertEquals(Settlement.Disposition.COMMITTED, committed.disposition)
            if (kind == Settlement.CompletionKind.SUCCESS) {
                assertEquals(Settlement.Phase.COMMITTED_SUCCESS, committed.phase)
                assertSame(committed.lineage, holder.currentLineage())
                assertTrue(holder.matchesCurrent(committed.lineage!!))
            } else {
                assertEquals(Settlement.Phase.COMMITTED_FAILURE, committed.phase)
                assertNull(committed.lineage)
                assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, false), holder.inspect())
            }
        }
    }

    @Test fun callbackVersusReturnRaceExecutesBothAndCommitsOnce() {
        for (kind in Settlement.CompletionKind.values()) {
            val (holder, settlement) = admitted()
            val (completion, returned) = race(
                { settlement.recordCompletion(kind) },
                { settlement.recordReturned() },
            )
            val winners = listOf(completion, returned).filter {
                it.disposition == Settlement.Disposition.COMMITTED
            }
            assertEquals(1, winners.size)
            assertTrue(listOf(completion.disposition, returned.disposition).any {
                it == Settlement.Disposition.STAGED || it == Settlement.Disposition.WAITING
            })
            val winner = winners.single()
            if (kind == Settlement.CompletionKind.SUCCESS) {
                assertEquals(Settlement.Phase.COMMITTED_SUCCESS, settlement.inspect().phase)
                assertSame(winner.lineage, holder.currentLineage())
                assertTrue(holder.matchesCurrent(winner.lineage!!))
            } else {
                assertEquals(Settlement.Phase.COMMITTED_FAILURE, settlement.inspect().phase)
                assertNull(winner.lineage)
                assertEquals(Holder.RequestPhase.NONE, holder.inspect().requestPhase)
            }
        }
    }

    @Test fun callbackVersusThrowRaceExecutesBothAndAlwaysBlocksRetry() {
        for (kind in Settlement.CompletionKind.values()) {
            val (holder, settlement) = admitted()
            val (completion, thrown) = race(
                { settlement.recordCompletion(kind) },
                { settlement.recordThrown() },
            )
            assertTrue(completion.disposition == Settlement.Disposition.STAGED ||
                completion.disposition == Settlement.Disposition.IGNORED)
            assertEquals(Settlement.Disposition.COMMITTED, thrown.disposition)
            assertEquals(Settlement.Phase.COMMITTED_UNCERTAIN, settlement.inspect().phase)
            assertNull(completion.lineage)
            assertNull(thrown.lineage)
            assertUncertain(holder)
        }
    }

    @Test fun oppositeCandidatesBeforeReturnStayConflictInBothOrders() {
        for (first in Settlement.CompletionKind.values()) {
            val second = if (first == Settlement.CompletionKind.SUCCESS)
                Settlement.CompletionKind.FAILURE else Settlement.CompletionKind.SUCCESS
            val (holder, settlement) = admitted()
            settlement.recordCompletion(first)
            val conflict = settlement.recordCompletion(second)
            assertEquals(Settlement.Disposition.CONTRADICTION, conflict.disposition)
            assertTrue(conflict.protocolViolation)
            assertEquals(Settlement.Candidate.CONFLICT, settlement.inspect().candidate)
            assertEquals(Settlement.Disposition.CONTRADICTION,
                settlement.recordCompletion(first).disposition)
            assertPending(holder)
            val returned = settlement.recordReturned()
            assertEquals(Settlement.Phase.COMMITTED_UNCERTAIN, returned.phase)
            assertEquals(Settlement.Disposition.COMMITTED, returned.disposition)
            assertTrue(returned.protocolViolation)
            assertEquals(Settlement.Candidate.NONE, settlement.inspect().candidate)
            assertUncertain(holder)
        }
    }

    @Test fun concurrentOppositeCallbacksBeforeReturnAlwaysBecomeConflict() {
        val (holder, settlement) = admitted()
        val (first, second) = race(
            { settlement.recordCompletion(Settlement.CompletionKind.SUCCESS) },
            { settlement.recordCompletion(Settlement.CompletionKind.FAILURE) },
        )
        assertEquals(setOf(Settlement.Disposition.STAGED, Settlement.Disposition.CONTRADICTION),
            setOf(first.disposition, second.disposition))
        assertEquals(Settlement.Candidate.CONFLICT, settlement.inspect().candidate)
        assertPending(holder)
        assertTrue(settlement.recordReturned().protocolViolation)
        assertUncertain(holder)
    }

    @Test fun duplicateSameCandidateBeforeReturnIsIdempotent() {
        for (kind in Settlement.CompletionKind.values()) {
            val (holder, settlement) = admitted()
            assertEquals(Settlement.Disposition.STAGED, settlement.recordCompletion(kind).disposition)
            val duplicate = settlement.recordCompletion(kind)
            assertEquals(Settlement.Disposition.DUPLICATE, duplicate.disposition)
            assertFalse(duplicate.protocolViolation)
            assertNull(duplicate.lineage)
            assertPending(holder)
            assertEquals(Settlement.Disposition.COMMITTED, settlement.recordReturned().disposition)
        }
    }

    @Test fun lateSameCandidateNeverReturnsLineageOrMutatesHolderAgain() {
        for (kind in Settlement.CompletionKind.values()) {
            val (holder, settlement) = admitted()
            settlement.recordReturned()
            val first = settlement.recordCompletion(kind)
            val before = holder.inspect()
            val beforeLineage = holder.currentLineage()
            val late = settlement.recordCompletion(kind)
            assertEquals(Settlement.Disposition.DUPLICATE, late.disposition)
            assertFalse(late.protocolViolation)
            assertNull(late.lineage)
            assertEquals(before, holder.inspect())
            assertSame(beforeLineage, holder.currentLineage())
            if (kind == Settlement.CompletionKind.SUCCESS) assertSame(first.lineage, beforeLineage)
        }
    }

    @Test fun lateOppositeCandidateReportsOnlyViolationWithNoRevocationOrRetry() {
        for (first in Settlement.CompletionKind.values()) {
            val opposite = if (first == Settlement.CompletionKind.SUCCESS)
                Settlement.CompletionKind.FAILURE else Settlement.CompletionKind.SUCCESS
            val (holder, settlement) = admitted()
            settlement.recordReturned()
            settlement.recordCompletion(first)
            val before = holder.inspect()
            val beforeLineage = holder.currentLineage()
            val late = settlement.recordCompletion(opposite)
            assertEquals(Settlement.Disposition.CONTRADICTION, late.disposition)
            assertTrue(late.protocolViolation)
            assertNull(late.lineage)
            assertEquals(before, holder.inspect())
            assertSame(beforeLineage, holder.currentLineage())
        }
    }

    @Test fun oldTerminalEventsCannotChangeNewerRequest() {
        val holder = Holder()
        val old = Settlement(holder, holder.admitInit()!!)
        old.recordReturned()
        old.recordCompletion(Settlement.CompletionKind.FAILURE)
        val newer = holder.admitInit()!!
        assertEquals(Settlement.Disposition.CONTRADICTION,
            old.recordCompletion(Settlement.CompletionKind.SUCCESS).disposition)
        assertEquals(Settlement.Disposition.DUPLICATE,
            old.recordCompletion(Settlement.CompletionKind.FAILURE).disposition)
        assertPending(holder)
        assertNotNull(holder.completeSuccess(newer))
    }

    @Test fun independentlyClosedOldRequestIsRefusedWithoutChangingNewPendingRequest() {
        val holder = Holder()
        val oldRequest = holder.admitInit()!!
        val old = Settlement(holder, oldRequest)
        assertTrue(holder.completeFailure(oldRequest))
        val newer = holder.admitInit()!!
        old.recordCompletion(Settlement.CompletionKind.SUCCESS)
        val result = old.recordReturned()
        assertEquals(Settlement.Disposition.HOLDER_REFUSED, result.disposition)
        assertEquals(Settlement.Phase.HOLDER_REFUSED, result.phase)
        assertNull(result.lineage)
        assertEquals(Settlement.Candidate.NONE, old.inspect().candidate)
        assertPending(holder)
        assertNotNull(holder.completeSuccess(newer))
    }

    @Test fun foreignAndFabricatedRequestsCannotGainAuthorityThroughConstruction() {
        val holder = Holder()
        val real = holder.admitInit()!!
        val foreign = Holder()
        val foreignReal = foreign.admitInit()!!
        for (request in listOf(foreignReal, Holder.InitRequest.issue(holder))) {
            val settlement = Settlement(holder, request)
            settlement.recordCompletion(Settlement.CompletionKind.SUCCESS)
            assertEquals(Settlement.Disposition.HOLDER_REFUSED,
                settlement.recordReturned().disposition)
            assertEquals(Settlement.Phase.HOLDER_REFUSED, settlement.inspect().phase)
            assertNull(settlement.recordCompletion(Settlement.CompletionKind.SUCCESS).lineage)
            assertPending(holder)
        }
        assertPending(foreign)
        assertNotNull(holder.completeSuccess(real))
        assertNotNull(foreign.completeSuccess(foreignReal))
    }

    @Test fun allThreeHolderRefusalsStayTerminalWithoutFallback() {
        for (target in listOf("success", "failure", "uncertain")) {
            val holder = Holder()
            val request = holder.admitInit()!!
            val settlement = Settlement(holder, request)
            assertTrue(holder.completeFailure(request))
            val refused = when (target) {
                "success" -> {
                    settlement.recordCompletion(Settlement.CompletionKind.SUCCESS)
                    settlement.recordReturned()
                }
                "failure" -> {
                    settlement.recordCompletion(Settlement.CompletionKind.FAILURE)
                    settlement.recordReturned()
                }
                else -> settlement.recordThrown()
            }
            assertEquals(Settlement.Disposition.HOLDER_REFUSED, refused.disposition)
            assertEquals(Settlement.Phase.HOLDER_REFUSED, refused.phase)
            assertFalse(refused.protocolViolation)
            assertNull(refused.lineage)
            assertEquals(Settlement.Candidate.NONE, settlement.inspect().candidate)
            assertEquals(Settlement.Disposition.IGNORED,
                settlement.recordCompletion(Settlement.CompletionKind.SUCCESS).disposition)
            assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, false), holder.inspect())
        }
    }

    @Test fun returnedThenThrownMisuseCommitsUncertaintyWithViolation() {
        val (holder, settlement) = admitted()
        assertEquals(Settlement.Disposition.WAITING, settlement.recordReturned().disposition)
        val result = settlement.recordThrown()
        assertEquals(Settlement.Phase.COMMITTED_UNCERTAIN, result.phase)
        assertEquals(Settlement.Disposition.COMMITTED, result.disposition)
        assertTrue(result.protocolViolation)
        assertUncertain(holder)
    }

    @Test fun terminalOutcomeReportsAreBoundedAndNeverReopen() {
        for (kind in Settlement.CompletionKind.values()) {
            val (holder, settlement) = admitted()
            settlement.recordCompletion(kind)
            settlement.recordReturned()
            val before = holder.inspect()
            assertEquals(Settlement.Disposition.DUPLICATE, settlement.recordReturned().disposition)
            val thrown = settlement.recordThrown()
            assertEquals(Settlement.Disposition.CONTRADICTION, thrown.disposition)
            assertTrue(thrown.protocolViolation)
            assertEquals(before, holder.inspect())
        }
        val (holder, uncertain) = admitted()
        uncertain.recordThrown()
        assertEquals(Settlement.Disposition.IGNORED, uncertain.recordReturned().disposition)
        assertEquals(Settlement.Disposition.IGNORED, uncertain.recordThrown().disposition)
        assertUncertain(holder)
    }

    @Test fun workerCompletionAfterReturnPublishesProcessResultWithoutMainThread() {
        val (holder, settlement) = admitted()
        settlement.recordReturned()
        val result = AtomicReference<Settlement.EventResult?>()
        val failure = AtomicReference<Throwable?>()
        val worker = thread {
            try {
                result.set(settlement.recordCompletion(Settlement.CompletionKind.SUCCESS))
            } catch (problem: Throwable) {
                failure.set(problem)
            }
        }
        worker.join(5000)
        assertFalse(worker.isAlive)
        failure.get()?.let { throw AssertionError("worker failed", it) }
        assertEquals(Settlement.Phase.COMMITTED_SUCCESS, result.get()!!.phase)
        assertSame(result.get()!!.lineage, holder.currentLineage())
    }

    @Test fun acceptedLineageIsNotCachedAuthorityAfterLaterAdmission() {
        val (holder, settlement) = admitted()
        settlement.recordCompletion(Settlement.CompletionKind.SUCCESS)
        val published = settlement.recordReturned().lineage!!
        assertSame(published, holder.currentLineage())
        assertTrue(holder.matchesCurrent(published))
        holder.admitInit()!!
        assertFalse(holder.matchesCurrent(published))
        assertNull(settlement.recordCompletion(Settlement.CompletionKind.SUCCESS).lineage)
    }

    @Test fun fakeSynchronousFailureBlocksRetryUntilInvocationReturns() {
        val holder = Holder()
        val request = holder.admitInit()!!
        val settlement = Settlement(holder, request)
        val attempts = AtomicInteger()
        val fakeInvocation = {
            settlement.recordCompletion(Settlement.CompletionKind.FAILURE)
            attempts.incrementAndGet()
            assertNull(holder.admitInit())
        }
        fakeInvocation()
        assertPending(holder)
        assertEquals(Settlement.Disposition.COMMITTED, settlement.recordReturned().disposition)
        attempts.incrementAndGet()
        assertNotNull(holder.admitInit())
        assertEquals(2, attempts.get())
    }

    @Test fun structureIsSdkAndHostFreeWithNoFunctionTakingApiOrHistory() {
        val type = Settlement::class.java
        val fields = type.declaredFields.filterNot { it.isSynthetic }
        assertEquals(setOf("holder", "request", "monitor", "phase", "candidate"),
            fields.map { it.name }.toSet())
        val forbidden = arrayOf("android.", "com.kakaomobility.", "MainActivity",
            "KNApplication", "LegacyHostGeneration", "LegacyGuidanceOwnership",
            "LegacyGuidanceDelegateEpoch", "ActiveGuidanceObservation")
        for (field in fields) {
            val name = field.type.name
            assertTrue(name, forbidden.none { name.contains(it) })
            assertFalse(Throwable::class.java.isAssignableFrom(field.type))
            assertFalse(java.util.Collection::class.java.isAssignableFrom(field.type))
            assertFalse(java.util.Map::class.java.isAssignableFrom(field.type))
            assertFalse(java.util.Queue::class.java.isAssignableFrom(field.type))
            assertFalse(Function::class.java.isAssignableFrom(field.type))
        }
        val signatures = type.declaredConstructors.flatMap { it.parameterTypes.toList() } +
            type.declaredMethods.flatMap { it.parameterTypes.toList() }
        assertTrue(signatures.none {
            Function::class.java.isAssignableFrom(it) ||
                Runnable::class.java.isAssignableFrom(it) ||
                java.util.function.Supplier::class.java.isAssignableFrom(it)
        })
    }

    @Test fun completionFixtureCapturesOnlySettlementAndLateEventsDoNotGrowCoreState() {
        val (holder, settlement) = admitted()
        val completion: (Settlement.CompletionKind) -> Settlement.EventResult =
            { kind -> settlement.recordCompletion(kind) }
        settlement.recordReturned()
        val first = completion(Settlement.CompletionKind.SUCCESS)
        assertSame(first.lineage, holder.currentLineage())
        repeat(100) {
            assertNull(completion(Settlement.CompletionKind.SUCCESS).lineage)
            assertTrue(completion(Settlement.CompletionKind.FAILURE).protocolViolation)
            settlement.recordReturned()
            settlement.recordThrown()
        }
        assertEquals(Settlement.Diagnostic(Settlement.Phase.COMMITTED_SUCCESS, Settlement.Candidate.NONE),
            settlement.inspect())
        assertSame(first.lineage, holder.currentLineage())
        assertEquals(5, Settlement::class.java.declaredFields.count { !it.isSynthetic })
    }
}
