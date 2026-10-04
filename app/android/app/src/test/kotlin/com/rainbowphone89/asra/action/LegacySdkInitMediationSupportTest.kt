package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacySdkInitInvocationSettlement as Settlement
import com.rainbowphone89.asra.action.LegacySdkInitMediationSupport as Support
import com.rainbowphone89.asra.action.LegacySdkLineageHolder as Holder
import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.Modifier
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread

class LegacySdkInitMediationSupportTest {
    private fun admitted(holder: Holder = Holder()): Pair<Holder, Support.Admission> {
        val result = Support(holder).ensure()
        assertTrue(result is Support.EnsureResult.Admitted)
        return holder to (result as Support.EnsureResult.Admitted).admission
    }

    private fun opened(admission: Support.Admission): Support.Invocation {
        val result = admission.openInvocation()
        assertTrue(result is Support.OpenResult.Opened)
        return (result as Support.OpenResult.Opened).invocation
    }

    private fun pending(holder: Holder) {
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.PENDING, false), holder.inspect())
    }

    private fun uncertain(holder: Holder) {
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.UNCERTAIN, false), holder.inspect())
    }

    /** Every worker enters and finishes its own target, or the harness fails loudly. */
    private fun race(first: () -> Any, second: () -> Any): Pair<Any, Any> {
        val ready = CountDownLatch(2)
        val go = CountDownLatch(1)
        val attempted = AtomicInteger()
        val completed = AtomicInteger()
        val failure = AtomicReference<Throwable?>()
        val results = Array(2) { AtomicReference<Any?>() }
        val actions = listOf(first, second)
        val workers = actions.mapIndexed { index, action ->
            thread {
                try {
                    ready.countDown()
                    if (!go.await(5, TimeUnit.SECONDS)) throw AssertionError("start timeout")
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
        assertTrue("worker still alive", workers.none { it.isAlive })
        failure.get()?.let { throw AssertionError("worker failed", it) }
        assertEquals(2, attempted.get())
        assertEquals(2, completed.get())
        assertNotNull(results[0].get())
        assertNotNull(results[1].get())
        return results[0].get()!! to results[1].get()!!
    }

    private class VendorThrow : RuntimeException()

    /** Test-only adapter composition. The narrow catch encloses only the external expression. */
    private fun drive(invocation: Support.Invocation, fakeVendor: (Support.CompletionPort) -> Unit):
        Settlement.EventResult {
        val port = invocation.completionPort
        try {
            fakeVendor(port)
        } catch (_: VendorThrow) {
            return invocation.recordThrown()
        }
        return invocation.recordReturned()
    }

    @Test fun freshAndPendingEnsureMapAtomicDecisionWithoutFallback() {
        val holder = Holder()
        val support = Support(holder)
        val admitted = support.ensure()
        assertTrue(admitted is Support.EnsureResult.Admitted)
        assertEquals(Support.AdmissionPhase.PRE_ENTRY,
            (admitted as Support.EnsureResult.Admitted).admission.inspect())
        pending(holder)
        assertSame(Support.EnsureResult.Blocked, support.ensure())
        pending(holder)
    }

    @Test fun healthyCurrentIsExactSnapshotAndNeverAdmits() {
        val holder = Holder()
        val lineage = holder.completeSuccess(holder.admitInit()!!)!!
        repeat(3) {
            val result = Support(holder).ensure() as Support.EnsureResult.Current
            assertSame(lineage, result.lineage)
            assertTrue(holder.matchesCurrent(result.lineage))
            assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, true), holder.inspect())
        }
    }

    @Test fun uncertainBlocksAndConfirmedFailureAllowsIndependentFreshEnsure() {
        val (uncertainHolder, uncertainAdmission) = admitted()
        assertEquals(Settlement.Phase.COMMITTED_UNCERTAIN,
            opened(uncertainAdmission).recordThrown().phase)
        repeat(3) { assertSame(Support.EnsureResult.Blocked, Support(uncertainHolder).ensure()) }
        uncertain(uncertainHolder)

        val (failedHolder, failedAdmission) = admitted()
        assertEquals(Support.CloseResult.CLOSED, failedAdmission.closeNoEntry())
        assertEquals(Holder.RequestPhase.NONE, failedHolder.inspect().requestPhase)
        assertTrue(Support(failedHolder).ensure() is Support.EnsureResult.Admitted)
        pending(failedHolder)
    }

    @Test fun twoSupportsShareOneHolderWithoutSupportGate() {
        val holder = Holder()
        val (a, b) = race({ Support(holder).ensure() }, { Support(holder).ensure() })
        assertEquals(1, listOf(a, b).count { it is Support.EnsureResult.Admitted })
        assertEquals(1, listOf(a, b).count { it === Support.EnsureResult.Blocked })
        pending(holder)
    }

    @Test fun heldCurrentSnapshotRequiresRecheckAfterExplicitLegacyInvalidation() {
        val holder = Holder()
        val lineage = holder.completeSuccess(holder.admitInit()!!)!!
        val snapshot = (Support(holder).ensure() as Support.EnsureResult.Current).lineage
        assertSame(lineage, snapshot)
        holder.admitInit()!!
        assertFalse(holder.matchesCurrent(snapshot))
        assertSame(Support.EnsureResult.Blocked, Support(holder).ensure())
    }

    @Test fun closeIsExactOnceTerminalAndLaterEnsureIsIndependent() {
        val (holder, admission) = admitted()
        assertEquals(Support.AdmissionPhase.PRE_ENTRY, admission.inspect())
        assertEquals(Support.CloseResult.CLOSED, admission.closeNoEntry())
        assertEquals(Support.AdmissionPhase.CLOSED_NO_ENTRY, admission.inspect())
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, false), holder.inspect())
        val fresh = Support(holder).ensure() as Support.EnsureResult.Admitted
        pending(holder)
        assertEquals(Support.CloseResult.REFUSED, admission.closeNoEntry())
        assertSame(Support.OpenResult.Refused, admission.openInvocation())
        pending(holder)
        assertEquals(Support.CloseResult.CLOSED, fresh.admission.closeNoEntry())
    }

    @Test fun deliberateStaleCloseBecomesTerminalHolderRefusedWithoutDamagingNewRequest() {
        val holder = Holder()
        val raw = (holder.ensureLineageOrAdmit() as Holder.EnsureResult.Admitted).request
        val stale = Support.Admission(holder, raw) // trusted internal assembly, deliberate bypass
        assertTrue(holder.completeFailure(raw))
        val newer = Support(holder).ensure() as Support.EnsureResult.Admitted
        assertEquals(Support.CloseResult.HOLDER_REFUSED, stale.closeNoEntry())
        assertEquals(Support.AdmissionPhase.HOLDER_REFUSED, stale.inspect())
        assertEquals(Support.CloseResult.REFUSED, stale.closeNoEntry())
        assertSame(Support.OpenResult.Refused, stale.openInvocation())
        pending(holder)
        assertEquals(Support.CloseResult.CLOSED, newer.admission.closeNoEntry())
    }

    @Test fun oneOpenTransfersCustodyAndRefusesAllOtherDecisions() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        assertEquals(Support.AdmissionPhase.INVOCATION_OPENED, admission.inspect())
        assertSame(Support.OpenResult.Refused, admission.openInvocation())
        assertEquals(Support.CloseResult.REFUSED, admission.closeNoEntry())
        assertEquals(Settlement.Diagnostic(Settlement.Phase.INVOKING, Settlement.Candidate.NONE),
            invocation.inspect())
        pending(holder)
        assertSame(Support.EnsureResult.Blocked, Support(holder).ensure())
    }

    @Test fun closeFirstAndOpenFirstAreDeterministicallyExclusive() {
        val (closedHolder, closed) = admitted()
        assertEquals(Support.CloseResult.CLOSED, closed.closeNoEntry())
        assertSame(Support.OpenResult.Refused, closed.openInvocation())
        assertEquals(Holder.RequestPhase.NONE, closedHolder.inspect().requestPhase)

        val (openedHolder, opening) = admitted()
        opened(opening)
        assertEquals(Support.CloseResult.REFUSED, opening.closeNoEntry())
        pending(openedHolder)
    }

    @Test fun actualCloseOpenRaceChoosesOnePathAndNoDoubleCustody() {
        val (holder, admission) = admitted()
        val (close, open) = race({ admission.closeNoEntry() }, { admission.openInvocation() })
        if (close == Support.CloseResult.CLOSED) {
            assertSame(Support.OpenResult.Refused, open)
            assertEquals(Support.AdmissionPhase.CLOSED_NO_ENTRY, admission.inspect())
            assertEquals(Holder.RequestPhase.NONE, holder.inspect().requestPhase)
        } else {
            assertEquals(Support.CloseResult.REFUSED, close)
            assertTrue(open is Support.OpenResult.Opened)
            assertEquals(Support.AdmissionPhase.INVOCATION_OPENED, admission.inspect())
            pending(holder)
        }
    }

    @Test fun actualTwoOpenRacePublishesOneFacadeOnly() {
        val (holder, admission) = admitted()
        val (a, b) = race({ admission.openInvocation() }, { admission.openInvocation() })
        assertEquals(1, listOf(a, b).count { it is Support.OpenResult.Opened })
        assertEquals(1, listOf(a, b).count { it === Support.OpenResult.Refused })
        assertEquals(Support.AdmissionPhase.INVOCATION_OPENED, admission.inspect())
        pending(holder)
    }

    @Test fun actualCloseEnsureRaceHasCoherentResultAndFinalState() {
        val (holder, admission) = admitted()
        val (close, decision) = race({ admission.closeNoEntry() }, { Support(holder).ensure() })
        assertEquals(Support.CloseResult.CLOSED, close)
        assertTrue(decision === Support.EnsureResult.Blocked ||
            decision is Support.EnsureResult.Admitted)
        if (decision === Support.EnsureResult.Blocked) {
            assertEquals(Holder.RequestPhase.NONE, holder.inspect().requestPhase)
        } else {
            pending(holder)
        }
    }

    @Test fun closeEnsureBothOrdersAreDeterministic() {
        val (beforeHolder, before) = admitted()
        assertSame(Support.EnsureResult.Blocked, Support(beforeHolder).ensure())
        assertEquals(Support.CloseResult.CLOSED, before.closeNoEntry())
        val (afterHolder, after) = admitted()
        assertEquals(Support.CloseResult.CLOSED, after.closeNoEntry())
        assertTrue(Support(afterHolder).ensure() is Support.EnsureResult.Admitted)
    }

    @Test fun successStagesThenReturnCommitsExactLineageAndSharedPort() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        val staged = invocation.completionPort.success()
        assertEquals(Settlement.Disposition.STAGED, staged.disposition)
        assertEquals(Settlement.Phase.INVOKING, staged.phase)
        assertNull(staged.lineage)
        pending(holder)
        assertEquals(Settlement.Candidate.SUCCESS, invocation.inspect().candidate)
        val committed = invocation.recordReturned()
        assertEquals(Settlement.Phase.COMMITTED_SUCCESS, committed.phase)
        assertEquals(Settlement.Disposition.COMMITTED, committed.disposition)
        assertSame(committed.lineage, holder.currentLineage())
        assertTrue(holder.matchesCurrent(committed.lineage!!))
    }

    @Test fun failureStagesAndReturnCommitsOnlyAfterVendorReturns() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        val staged = invocation.completionPort.failure()
        assertEquals(Settlement.Disposition.STAGED, staged.disposition)
        assertNull(staged.lineage)
        pending(holder)
        assertSame(Support.EnsureResult.Blocked, Support(holder).ensure())
        assertEquals(Settlement.Candidate.FAILURE, invocation.inspect().candidate)
        val committed = invocation.recordReturned()
        assertEquals(Settlement.Phase.COMMITTED_FAILURE, committed.phase)
        assertNull(committed.lineage)
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, false), holder.inspect())
        assertTrue(Support(holder).ensure() is Support.EnsureResult.Admitted)
    }

    @Test fun stagedEitherCandidateThenThrowRemainsAbsorbingUncertainty() {
        for (success in listOf(true, false)) {
            val (holder, admission) = admitted()
            val invocation = opened(admission)
            if (success) invocation.completionPort.success() else invocation.completionPort.failure()
            val result = invocation.recordThrown()
            assertEquals(Settlement.Phase.COMMITTED_UNCERTAIN, result.phase)
            assertEquals(Settlement.Disposition.COMMITTED, result.disposition)
            uncertain(holder)
            assertSame(Support.EnsureResult.Blocked, Support(holder).ensure())
        }
    }

    @Test fun returnWithoutCallbackWaitsAndLaterWorkerCommitsIndependently() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        val waiting = drive(invocation) { /* vendor returns, no callback */ }
        assertEquals(Settlement.Phase.RETURNED_WAITING, waiting.phase)
        assertEquals(Settlement.Disposition.WAITING, waiting.disposition)
        pending(holder)
        assertSame(Support.EnsureResult.Blocked, Support(holder).ensure())
        val result = AtomicReference<Settlement.EventResult?>()
        val worker = thread { result.set(invocation.completionPort.success()) }
        worker.join(5000)
        assertFalse("worker still alive", worker.isAlive)
        val committed = result.get()!!
        assertEquals(Settlement.Phase.COMMITTED_SUCCESS, committed.phase)
        assertSame(committed.lineage, holder.currentLineage())
    }

    @Test fun fakeSynchronousSuccessStagesInsideExternalCallAndCommitsAfterReturn() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        val entered = AtomicInteger()
        val result = drive(invocation) { port ->
            entered.incrementAndGet()
            assertEquals(Settlement.Disposition.STAGED, port.success().disposition)
            pending(holder)
            assertSame(Support.EnsureResult.Blocked, Support(holder).ensure())
        }
        assertEquals(1, entered.get())
        assertEquals(Settlement.Phase.COMMITTED_SUCCESS, result.phase)
        assertTrue(holder.matchesCurrent(result.lineage!!))
    }

    @Test fun fakeSynchronousFailureCannotAdmitUntilNormalReturn() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        val result = drive(invocation) { port ->
            assertEquals(Settlement.Disposition.STAGED, port.failure().disposition)
            assertSame(Support.EnsureResult.Blocked, Support(holder).ensure())
        }
        assertEquals(Settlement.Phase.COMMITTED_FAILURE, result.phase)
        assertEquals(Holder.RequestPhase.NONE, holder.inspect().requestPhase)
        assertTrue(Support(holder).ensure() is Support.EnsureResult.Admitted)
    }

    @Test fun fakeCompletionThenVendorThrowRecordsUncertainty() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        val result = drive(invocation) { port ->
            assertEquals(Settlement.Disposition.STAGED, port.success().disposition)
            throw VendorThrow()
        }
        assertEquals(Settlement.Phase.COMMITTED_UNCERTAIN, result.phase)
        uncertain(holder)
    }

    @Test fun fakeThrowOnlyAndLaterCompletionCannotPublish() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        val result = drive(invocation) { throw VendorThrow() }
        assertEquals(Settlement.Phase.COMMITTED_UNCERTAIN, result.phase)
        assertEquals(Settlement.Disposition.IGNORED, invocation.completionPort.success().disposition)
        uncertain(holder)
    }

    @Test fun returnedReportFailureInTestOnlyDriverIsOutsideExternalCatch() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        val reportFailure = IllegalStateException("report fixture")
        val port = invocation.completionPort
        var caughtVendor = false
        fun report(): Settlement.EventResult = throw reportFailure // test-only report injection
        try {
            try {
                val fakeVendor: (Support.CompletionPort) -> Unit = { it.success(); Unit }
                fakeVendor(port)
            } catch (_: VendorThrow) {
                caughtVendor = true
                invocation.recordThrown()
            }
            report() // outside vendor catch
            fail("report fixture did not throw")
        } catch (actual: IllegalStateException) {
            assertSame(reportFailure, actual)
        }
        assertFalse(caughtVendor)
        assertEquals(Settlement.Phase.INVOKING, invocation.inspect().phase)
        pending(holder)
        assertEquals(Settlement.Phase.COMMITTED_SUCCESS, invocation.recordReturned().phase)
    }

    @Test fun preparationFailureClosesBeforeOpenWithVendorCountZero() {
        val (holder, admission) = admitted()
        val vendorCalls = AtomicInteger()
        val prepared = false
        if (!prepared) assertEquals(Support.CloseResult.CLOSED, admission.closeNoEntry())
        else vendorCalls.incrementAndGet()
        assertEquals(0, vendorCalls.get())
        assertSame(Support.OpenResult.Refused, admission.openInvocation())
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, false), holder.inspect())
    }

    @Test fun postOpenPreVendorCannotUseNoEntryClose() {
        val (holder, admission) = admitted()
        opened(admission)
        assertEquals(Support.CloseResult.REFUSED, admission.closeNoEntry())
        pending(holder)
    }

    @Test fun hostDeathDoesNotAffectProcessAndRejectedHostDeliveryCannotGateIt() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        var hostAlive = true
        hostAlive = false // test-only host fixture, never captured by the port
        pending(holder)
        assertEquals(Settlement.Phase.RETURNED_WAITING, invocation.recordReturned().phase)
        val committed = invocation.completionPort.success()
        assertEquals(Settlement.Phase.COMMITTED_SUCCESS, committed.phase)
        val deliveryAccepted = hostAlive && holder.matchesCurrent(committed.lineage!!)
        assertFalse(deliveryAccepted)
        assertSame(committed.lineage, holder.currentLineage())
    }

    @Test fun portOnlyCallbackFixtureRetainsPortWithoutHostOrInvocation() {
        val (_, admission) = admitted()
        val invocation = opened(admission)
        val port = invocation.completionPort
        val callback: (Boolean) -> Unit = { ok ->
            if (ok) port.success() else port.failure()
            Unit
        }
        val captures = callback.javaClass.declaredFields.filter { !Modifier.isStatic(it.modifiers) }
            .map { field -> field.isAccessible = true; field.get(callback) }
        assertEquals(1, captures.size)
        assertSame(port, captures.single())
        callback(true)
        assertEquals(Settlement.Candidate.SUCCESS, invocation.inspect().candidate)
    }

    @Test fun currentAndBlockedBranchesNeverEnterFakeVendor() {
        val holder = Holder()
        val vendorCalls = AtomicInteger()
        fun caller() {
            when (Support(holder).ensure()) {
                is Support.EnsureResult.Current -> Unit
                is Support.EnsureResult.Admitted -> Unit // fixture leaves R pending
                Support.EnsureResult.Blocked -> Unit
            }
        }
        caller()
        caller() // Blocked
        assertEquals(0, vendorCalls.get())
        val currentHolder = Holder()
        currentHolder.completeSuccess(currentHolder.admitInit()!!)!!
        when (Support(currentHolder).ensure()) {
            is Support.EnsureResult.Current -> Unit
            else -> vendorCalls.incrementAndGet()
        }
        assertEquals(0, vendorCalls.get())
    }

    @Test fun deliberateStaleOpenLaterRefusesExactCommitAndPreservesNewerRequest() {
        val holder = Holder()
        val raw = (holder.ensureLineageOrAdmit() as Holder.EnsureResult.Admitted).request
        val stale = Support.Admission(holder, raw)
        assertTrue(holder.completeFailure(raw)) // deliberate same-module bypass
        val newer = Support(holder).ensure() as Support.EnsureResult.Admitted
        val invocation = opened(stale) // no holder query at open, per contract
        assertEquals(Settlement.Disposition.STAGED, invocation.completionPort.success().disposition)
        val refused = invocation.recordReturned()
        assertEquals(Settlement.Phase.HOLDER_REFUSED, refused.phase)
        assertEquals(Settlement.Disposition.HOLDER_REFUSED, refused.disposition)
        pending(holder)
        assertEquals(Support.CloseResult.CLOSED, newer.admission.closeNoEntry())
    }

    @Test fun lateEventsRetainSettlementDiagnosticsAndRevokePresentation() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        assertEquals(Settlement.Phase.COMMITTED_SUCCESS,
            drive(invocation) { it.success() }.phase)
        val lineage = holder.currentLineage()!!
        assertEquals(Settlement.Disposition.DUPLICATE, invocation.completionPort.success().disposition)
        val contradiction = invocation.completionPort.failure()
        assertEquals(Settlement.Disposition.CONTRADICTION, contradiction.disposition)
        assertTrue(contradiction.protocolViolation)
        assertEquals(Settlement.Disposition.CONTRADICTION, invocation.recordThrown().disposition)
        assertEquals(Settlement.Disposition.DUPLICATE, invocation.recordReturned().disposition)
        assertSame(lineage, holder.currentLineage())
        assertFalse(holder.matchesCurrent(lineage)) // Historical settlement is retained; presentation is revoked.
        assertSame(Support.EnsureResult.Blocked, Support(holder).ensure())
    }

    @Test fun successEnsureBothOrdersAndActualRaceNeverAdmit() {
        val (beforeHolder, before) = admitted()
        val beforeInvocation = opened(before)
        assertEquals(Settlement.Phase.RETURNED_WAITING, beforeInvocation.recordReturned().phase)
        assertSame(Support.EnsureResult.Blocked, Support(beforeHolder).ensure())
        assertEquals(Settlement.Phase.COMMITTED_SUCCESS,
            beforeInvocation.completionPort.success().phase)

        val (afterHolder, after) = admitted()
        val afterInvocation = opened(after)
        afterInvocation.recordReturned()
        val published = afterInvocation.completionPort.success().lineage!!
        assertSame(published, (Support(afterHolder).ensure() as Support.EnsureResult.Current).lineage)

        val (racingHolder, racingAdmission) = admitted()
        val racingInvocation = opened(racingAdmission)
        racingInvocation.recordReturned()
        val (decision, commit) = race(
            { Support(racingHolder).ensure() },
            { racingInvocation.completionPort.success() },
        )
        assertTrue(decision === Support.EnsureResult.Blocked ||
            decision is Support.EnsureResult.Current)
        val event = commit as Settlement.EventResult
        assertEquals(Settlement.Phase.COMMITTED_SUCCESS, event.phase)
        assertTrue(racingHolder.matchesCurrent(event.lineage!!))
    }

    @Test fun failureEnsureBothOrdersAndActualRaceHaveOneNewAdmissionAtMost() {
        val (beforeHolder, before) = admitted()
        val beforeInvocation = opened(before)
        beforeInvocation.recordReturned()
        assertSame(Support.EnsureResult.Blocked, Support(beforeHolder).ensure())
        assertEquals(Settlement.Phase.COMMITTED_FAILURE,
            beforeInvocation.completionPort.failure().phase)

        val (afterHolder, after) = admitted()
        val afterInvocation = opened(after)
        afterInvocation.recordReturned()
        afterInvocation.completionPort.failure()
        assertTrue(Support(afterHolder).ensure() is Support.EnsureResult.Admitted)

        val (racingHolder, racingAdmission) = admitted()
        val racingInvocation = opened(racingAdmission)
        racingInvocation.recordReturned()
        val (decision, commit) = race(
            { Support(racingHolder).ensure() },
            { racingInvocation.completionPort.failure() },
        )
        assertTrue(decision === Support.EnsureResult.Blocked ||
            decision is Support.EnsureResult.Admitted)
        assertEquals(Settlement.Phase.COMMITTED_FAILURE, (commit as Settlement.EventResult).phase)
        if (decision is Support.EnsureResult.Admitted) pending(racingHolder)
        else assertEquals(Holder.RequestPhase.NONE, racingHolder.inspect().requestPhase)
    }

    @Test fun uncertaintyEnsureBothOrdersStayBlocked() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        assertSame(Support.EnsureResult.Blocked, Support(holder).ensure())
        assertEquals(Settlement.Phase.COMMITTED_UNCERTAIN, invocation.recordThrown().phase)
        repeat(3) { assertSame(Support.EnsureResult.Blocked, Support(holder).ensure()) }
        uncertain(holder)
    }

    @Test fun reflectionConstrainsFieldsAndNoRawOperationalGetters() {
        fun fields(type: Class<*>): List<Class<*>> =
            type.declaredFields.filter { !Modifier.isStatic(it.modifiers) && !it.isSynthetic }
                .map { it.type }
        assertEquals(listOf(Holder::class.java), fields(Support::class.java))
        val admissionFields = fields(Support.Admission::class.java)
        assertEquals(4, admissionFields.size)
        assertTrue(admissionFields.contains(Holder::class.java))
        assertTrue(admissionFields.contains(Holder.InitRequest::class.java))
        assertTrue(admissionFields.contains(Support.AdmissionPhase::class.java))
        assertEquals(listOf(Settlement::class.java, Support.CompletionPort::class.java, Holder::class.java, Holder.InitRequest::class.java), fields(Support.Invocation::class.java))
        assertEquals(listOf(Settlement::class.java, Holder::class.java, Holder.InitRequest::class.java), fields(Support.CompletionPort::class.java))
        for (type in listOf(Support::class.java, Support.Admission::class.java,
            Support.Invocation::class.java, Support.CompletionPort::class.java)) {
            assertTrue(type.declaredMethods.none { method ->
                !method.isSynthetic && (method.returnType == Holder.InitRequest::class.java ||
                    method.returnType == Settlement::class.java ||
                    method.name.contains("reset", true) ||
                    method.name.contains("reinit", true) ||
                    method.name.contains("admitInit", true) ||
                    method.name.contains("invokeSdk", true) ||
                    method.parameterTypes.any { it.name.startsWith("kotlin.jvm.functions.Function") })
            })
            assertTrue(fields(type).none { java.util.Collection::class.java.isAssignableFrom(it) ||
                java.util.Map::class.java.isAssignableFrom(it) })
        }
        assertFalse(fields(Support.Admission::class.java).contains(Support::class.java))
    }

    @Test fun externalFakeReentersSupportWhileNoAdmissionOrHolderLockIsHeld() {
        val (holder, admission) = admitted()
        val invocation = opened(admission)
        val result = drive(invocation) { port ->
            val (blocked, staged) = race(
                { Support(holder).ensure() },
                { port.success() },
            )
            assertSame(Support.EnsureResult.Blocked, blocked)
            assertEquals(Settlement.Disposition.STAGED, (staged as Settlement.EventResult).disposition)
        }
        assertEquals(Settlement.Phase.COMMITTED_SUCCESS, result.phase)
    }
}
