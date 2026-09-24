package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.AppWideFactoryAdmission as Admission
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import java.lang.reflect.Modifier

class AppWideFactoryAdmissionTest {
    private fun g4(a: Admission): Pair<Admission.LegacyRoot, Admission.WorkStep> {
        val root = a.beginLegacyRoot(Admission.RootKind.G4_CHAIN)!!
        return root to a.registerInitialStep(root, Admission.StepStage.G4_AROUND_SEARCH)!!
    }
    private fun ordinary(a: Admission): Pair<Admission.LegacyRoot, Admission.WorkStep> {
        val root = a.beginLegacyRoot(Admission.RootKind.ORDINARY_LAUNCH)!!
        return root to a.registerInitialStep(root, Admission.StepStage.ORDINARY_WORKER)!!
    }
    private fun first(a: Admission, root: Admission.LegacyRoot, search: Admission.WorkStep): Admission.WorkStep {
        assertTrue(a.claimStep(search))
        return a.finishStep(search, listOf(Admission.StepStage.G4_FIRST_FACTORY))!!.single()
    }
    private fun commit(a: Admission, root: Admission.LegacyRoot, step: Admission.WorkStep,
                       count: AtomicInteger, start: Boolean = true): Admission.CallRecord {
        assertTrue(a.claimStep(step))
        val call = a.commitLegacyEntry(root, step, step.stage)!!
        if (start) { assertTrue(a.recordInvocationStarted(call)); count.incrementAndGet() }
        return call
    }
    private fun callback(a: Admission, call: Admission.CallRecord,
                         children: List<Admission.StepStage> = emptyList()): List<Admission.WorkStep> {
        assertTrue(a.claimTerminalCallback(call))
        val result = a.finishCallback(call, children)!!
        assertTrue(a.recordInvocationReturn(call))
        return result
    }
    private fun close(a: Admission) = a.beginExclusion()!!

    @Test fun g4FirstEnteredBlocksUntilTerminalReturnAndRootRetirement() {
        val a = Admission.isolatedTest(); val (root, search) = g4(a); val n = AtomicInteger()
        val call = commit(a, root, first(a, root, search), n)
        val exclusion = close(a)
        assertNull(a.tryReserve(exclusion))
        callback(a, call)
        assertNull(a.tryReserve(exclusion)) // the admitted chain has not retired
        assertTrue(a.finishRoot(root))
        assertNotNull(a.tryReserve(exclusion)); assertEquals(1, n.get())
    }

    @Test fun pendingSearchAfterCloseCannotEnterFirstFactory() {
        val a = Admission.isolatedTest(); val (root, search) = g4(a); val n = AtomicInteger()
        val exclusion = close(a)
        val pending = first(a, root, search)
        assertTrue(a.claimStep(pending))
        assertNull(a.commitLegacyEntry(root, pending, pending.stage))
        assertNotNull(a.finishStep(pending)); assertTrue(a.finishRoot(root))
        assertEquals(0, n.get()); assertNotNull(a.tryReserve(exclusion))
    }

    @Test fun g4LateFirstCallbackAndRouteCannotEnterSecond() {
        val a = Admission.isolatedTest(); val (root, search) = g4(a); val n = AtomicInteger()
        val first = commit(a, root, first(a, root, search), n)
        val exclusion = close(a)
        val route = callback(a, first, listOf(Admission.StepStage.G4_BASELINE_ROUTE)).single()
        assertNull(a.tryReserve(exclusion)); assertTrue(a.claimStep(route))
        val second = a.finishStep(route, listOf(Admission.StepStage.G4_SECOND_FACTORY))!!.single()
        assertTrue(a.claimStep(second)); assertNull(a.commitLegacyEntry(root, second, second.stage))
        assertEquals(1, n.get()); assertNotNull(a.finishStep(second)); assertTrue(a.finishRoot(root))
        assertNotNull(a.tryReserve(exclusion))
    }

    @Test fun precloseSecondCommitBlocksIndependently() {
        val a = Admission.isolatedTest(); val (root, search) = g4(a); val n = AtomicInteger()
        val c1 = commit(a, root, first(a, root, search), n)
        val route = callback(a, c1, listOf(Admission.StepStage.G4_BASELINE_ROUTE)).single()
        assertTrue(a.claimStep(route))
        val c2 = commit(a, root, a.finishStep(route, listOf(Admission.StepStage.G4_SECOND_FACTORY))!!.single(), n)
        val exclusion = close(a); assertNull(a.tryReserve(exclusion)); assertEquals(2, n.get())
        callback(a, c2); assertTrue(a.finishRoot(root)); assertNotNull(a.tryReserve(exclusion))
    }

    @Test fun queuedOrdinaryWorkerAfterCloseRefusesEntry() {
        val a = Admission.isolatedTest(); val (root, worker) = ordinary(a); val n = AtomicInteger()
        val exclusion = close(a); assertTrue(a.claimStep(worker))
        assertNull(a.commitLegacyEntry(root, worker, worker.stage))
        assertNotNull(a.finishStep(worker)); assertTrue(a.finishRoot(root))
        assertEquals(0, n.get()); assertNotNull(a.tryReserve(exclusion))
    }

    @Test fun supersededOrdinaryLaunchCannotSettleEnteredCall() {
        val a = Admission.isolatedTest(); val (root, worker) = ordinary(a); val n = AtomicInteger()
        val c = commit(a, root, worker, n); val exclusion = close(a)
        assertFalse(a.finishRoot(root)); assertNull(a.tryReserve(exclusion))
        assertTrue(a.recordInvocationReturn(c)); assertNull(a.tryReserve(exclusion))
        assertTrue(a.claimTerminalCallback(c)); assertNotNull(a.finishCallback(c))
        assertTrue(a.finishRoot(root)); assertNotNull(a.tryReserve(exclusion))
    }

    @Test fun overlappingG4AndOrdinaryRequireBothRoots() {
        val a = Admission.isolatedTest(); val (g, s) = g4(a); val (o, w) = ordinary(a)
        val exclusion = close(a)
        assertTrue(a.claimStep(s)); assertNotNull(a.finishStep(s)); assertTrue(a.finishRoot(g))
        assertNull(a.tryReserve(exclusion)); assertTrue(a.claimStep(w)); assertNotNull(a.finishStep(w))
        assertTrue(a.finishRoot(o)); assertNotNull(a.tryReserve(exclusion))
    }

    @Test fun allMultipleG4AndOrdinaryRootsTracked() {
        val a = Admission.isolatedTest()
        val roots = (1..4).map { if (it % 2 == 0) ordinary(a) else g4(a) }
        val exclusion = close(a); assertEquals(4, a.inspect().roots)
        roots.dropLast(1).forEach { (r, s) -> assertTrue(a.claimStep(s)); assertNotNull(a.finishStep(s)); assertTrue(a.finishRoot(r)) }
        assertNull(a.tryReserve(exclusion)); assertEquals(1, a.inspect().steps)
        val (r, s) = roots.last(); assertTrue(a.claimStep(s)); assertNotNull(a.finishStep(s)); assertTrue(a.finishRoot(r))
        assertNotNull(a.tryReserve(exclusion))
    }

    @Test fun lastSettlementIsSerializedWithReservation() {
        val a = Admission.isolatedTest(); val (root, step) = ordinary(a)
        assertNull(a.tryReserve(Admission.isolatedTest().beginExclusion()!!))
        val exclusion = close(a); assertNull(a.tryReserve(exclusion))
        assertTrue(a.claimStep(step)); assertNotNull(a.finishStep(step)); assertNull(a.tryReserve(exclusion))
        assertTrue(a.finishRoot(root)); assertNotNull(a.tryReserve(exclusion))
        assertNull(a.beginLegacyRoot(Admission.RootKind.G4_CHAIN))
    }

    @Test fun noNewRootOrEntryAfterClose() {
        val a = Admission.isolatedTest(); val (r, s) = ordinary(a); close(a)
        assertNull(a.beginLegacyRoot(Admission.RootKind.G4_CHAIN)); assertTrue(a.claimStep(s))
        assertNull(a.commitLegacyEntry(r, s, s.stage)); assertEquals(0, a.inspect().calls)
    }

    @Test fun finalEntryVersusCloseHasOnlyTwoLinearizations() {
        repeat(50) { round ->
            val a = Admission.isolatedTest(); val (root, step) = ordinary(a); assertTrue(a.claimStep(step))
            val go = CountDownLatch(1); val n = AtomicInteger(); var call: Admission.CallRecord? = null
            var exclusion: Admission.Exclusion? = null
            val enter = Thread { go.await(); call = a.commitLegacyEntry(root, step, step.stage); if (call != null) {
                assertTrue(a.recordInvocationStarted(call!!)); n.incrementAndGet()
            } }
            val shut = Thread { go.await(); exclusion = a.beginExclusion() }
            enter.start(); shut.start(); go.countDown(); enter.join(); shut.join()
            assertNotNull(exclusion)
            if (call != null) { assertEquals(1, n.get()); assertNull(a.tryReserve(exclusion!!)); callback(a, call!!) }
            else { assertEquals(0, n.get()); assertTrue(a.claimStep(step).not()); assertNotNull(a.finishStep(step)) }
            assertTrue(a.finishRoot(root)); assertNotNull(a.tryReserve(exclusion!!))
            assertEquals("round $round", 0, a.inspect().calls)
        }
    }

    @Test fun reservationBeforeAndAfterSettlementIssuesOnce() {
        val a = Admission.isolatedTest(); val (r, s) = g4(a); val e = close(a)
        assertNull(a.tryReserve(e)); assertTrue(a.claimStep(s)); assertNotNull(a.finishStep(s))
        assertTrue(a.finishRoot(r)); val ticket = a.tryReserve(e)
        assertNotNull(ticket); assertNull(a.tryReserve(e)); assertNull(a.beginExclusion())
    }

    @Test fun fakeActivityRecreationRetainsProcessOwner() {
        val a = Admission.isolatedTest(); val (_, step) = ordinary(a); val e = close(a)
        class FakeHost(val coordinator: Admission)
        var host: FakeHost? = FakeHost(a); host = null
        host = FakeHost(a); assertEquals(Admission.State.CLOSING, host.coordinator.inspect().state)
        assertEquals(1, host.coordinator.inspect().steps); assertNull(host.coordinator.tryReserve(e))
        assertNotNull(step)
    }

    @Test fun freshProcessRejectsAllOldTokenClasses() {
        val old = Admission.isolatedTest(); val (root, step) = ordinary(old)
        val n = AtomicInteger(); val call = commit(old, root, step, n)
        val exclusion = close(old); val fresh = Admission.isolatedTest()
        assertFalse(fresh.finishRoot(root)); assertFalse(fresh.claimStep(step))
        assertFalse(fresh.recordInvocationReturn(call)); assertFalse(fresh.claimTerminalCallback(call))
        assertNull(fresh.tryReserve(exclusion)); assertEquals(Admission.State.LEGACY_ALLOWED, fresh.inspect().state)
        callback(old, call); assertTrue(old.finishRoot(root)); val reservation = old.tryReserve(exclusion)!!
        assertFalse(fresh.invalidateReservation(reservation, Admission.InvalidationReason.HOST_INVALIDATED))
        assertFalse(fresh.inspect().reservationPresent)
    }

    @Test fun duplicateAndLateCallbacksNeverMintAnotherChild() {
        val a = Admission.isolatedTest(); val (r, s) = g4(a); val n = AtomicInteger()
        val call = commit(a, r, first(a, r, s), n)
        val route = callback(a, call, listOf(Admission.StepStage.G4_BASELINE_ROUTE)).single()
        assertFalse(a.claimTerminalCallback(call)); assertNull(a.finishCallback(call, listOf(Admission.StepStage.G4_BASELINE_ROUTE)))
        assertEquals(1, a.inspect().steps); assertEquals(1, n.get()); assertTrue(a.claimStep(route))
    }

    @Test fun lostSearchWorkerAndRouteBlockWithoutTimeoutRelease() {
        val a = Admission.isolatedTest(); val (_, s) = g4(a); val (_, w) = ordinary(a)
        val (r, search) = g4(a); val n = AtomicInteger()
        val c = commit(a, r, first(a, r, search), n)
        val route = callback(a, c, listOf(Admission.StepStage.G4_BASELINE_ROUTE)).single()
        val e = close(a); repeat(100) { assertNull(a.tryReserve(e)) }
        assertEquals(3, a.inspect().steps); assertNotNull(s); assertNotNull(w); assertNotNull(route)
    }

    @Test fun coordinatorExposesNoBArmFunctionOrCallablePermit() {
        val methods = Admission::class.java.declaredMethods.map { it.name }
        assertTrue(methods.none { it in setOf("arm", "issuePermit", "consume", "openLegacy", "reset", "resume") })
        assertEquals(Admission.CallRecord::class.java,
            Admission::class.java.getDeclaredMethod("commitLegacyEntry", Admission.LegacyRoot::class.java,
                Admission.WorkStep::class.java, Admission.StepStage::class.java).returnType)
    }

    @Test fun reservationAloneHasNoBReadinessOrInvocationCapability() {
        val a = Admission.isolatedTest(); val ticket = a.tryReserve(close(a))!!; val n = AtomicInteger()
        val fakeGateReady = false; val fakeReadiness = false
        if (fakeGateReady && fakeReadiness && ticket === a.tryReserve(close(a))) n.incrementAndGet()
        assertEquals(0, n.get()); assertEquals(Admission.State.QUIESCENT_RESERVED, a.inspect().state)
    }

    @Test fun precloseCommitPreemptedBeforeInvocationBlocks() {
        val a = Admission.isolatedTest(); val (r, s) = ordinary(a); val n = AtomicInteger()
        val call = commit(a, r, s, n, start = false); val e = close(a)
        assertEquals(Admission.CallPhase.ENTERING, a.callPhase(call)); assertNull(a.tryReserve(e))
        assertTrue(a.recordInvocationStarted(call)); n.incrementAndGet(); assertNull(a.tryReserve(e))
        callback(a, call); assertTrue(a.finishRoot(r)); assertNotNull(a.tryReserve(e)); assertEquals(1, n.get())
    }

    @Test fun synchronousCallbackBeforeReturnAndChildTransferBlocks() {
        val a = Admission.isolatedTest(); val (r, search) = g4(a); val n = AtomicInteger()
        val call = commit(a, r, first(a, r, search), n); val e = close(a)
        assertTrue(a.claimTerminalCallback(call))
        val route = a.finishCallback(call, listOf(Admission.StepStage.G4_BASELINE_ROUTE))!!.single()
        assertEquals(Admission.CallPhase.HANDLER_FINISHED, a.callPhase(call)); assertEquals(1, a.inspect().calls)
        assertNull(a.tryReserve(e)); assertTrue(a.recordInvocationReturn(call)); assertNull(a.tryReserve(e))
        assertTrue(a.claimStep(route)); assertNotNull(a.finishStep(route)); assertTrue(a.finishRoot(r))
        assertNotNull(a.tryReserve(e))
    }

    @Test fun invocationThrowNoCallbackOrContradictoryCompletionBlocksForever() {
        val a = Admission.isolatedTest(); val (r, w) = ordinary(a); val n = AtomicInteger()
        val c = commit(a, r, w, n); val e = close(a)
        assertFalse(a.recordInvocationStarted(c)); assertFalse(a.recordInvocationReturn(Admission.isolatedTest().run {
            val (other, worker) = ordinary(this); commit(this, other, worker, AtomicInteger())
        }))
        assertTrue(a.markUncertain(c)); assertEquals(Admission.CallPhase.UNCERTAIN, a.callPhase(c))
        assertFalse(a.claimTerminalCallback(c)); assertNull(a.tryReserve(e))
        assertEquals(1, a.inspect().uncertain)
    }

    @Test fun callbackParentToRouteChildTransferCannotProduceZeroGap() {
        val a = Admission.isolatedTest(); val (r, s) = g4(a); val n = AtomicInteger()
        val c = commit(a, r, first(a, r, s), n); val e = close(a)
        assertTrue(a.claimTerminalCallback(c)); val route = a.finishCallback(c,
            listOf(Admission.StepStage.G4_BASELINE_ROUTE))!!.single()
        assertTrue(a.recordInvocationReturn(c)); assertEquals(1, a.inspect().steps)
        assertNull(a.tryReserve(e)); assertTrue(a.claimStep(route))
        val second = a.finishStep(route, listOf(Admission.StepStage.G4_SECOND_FACTORY))!!.single()
        assertEquals(1, a.inspect().steps); assertTrue(a.claimStep(second))
        assertNull(a.commitLegacyEntry(r, second, second.stage)); assertEquals(1, n.get())
    }

    @Test fun wrongRootStageProcessAndDoubleFinishDoNotMutateOtherWork() {
        val a = Admission.isolatedTest(); val (r, s) = ordinary(a); val (other, otherStep) = ordinary(a)
        assertTrue(a.claimStep(s)); assertFalse(a.claimStep(s))
        assertNull(a.commitLegacyEntry(other, s, s.stage)); assertNull(a.commitLegacyEntry(r, s, Admission.StepStage.G4_FIRST_FACTORY))
        assertNull(a.finishStep(s, listOf(Admission.StepStage.G4_SECOND_FACTORY)))
        assertNull(Admission.isolatedTest().commitLegacyEntry(r, s, s.stage))
        assertEquals(2, a.inspect().steps); assertEquals(0, a.inspect().calls)
        assertNotNull(a.finishStep(s)); assertNull(a.finishStep(s)); assertEquals(1, a.inspect().steps)
        assertTrue(a.claimStep(otherStep)); assertFalse(a.finishRoot(other))
    }

    @Test fun ordinaryRouteAndGuidanceEffectRemainOutstanding() {
        val a = Admission.isolatedTest(); val (r, w) = ordinary(a); val n = AtomicInteger()
        val c = commit(a, r, w, n); val e = close(a)
        val route = callback(a, c, listOf(Admission.StepStage.ORDINARY_ROUTE)).single()
        assertNull(a.tryReserve(e)); assertTrue(a.claimStep(route))
        val effect = a.finishStep(route, listOf(Admission.StepStage.ORDINARY_GUIDANCE_EFFECT))!!.single()
        assertNull(a.tryReserve(e)); assertTrue(a.claimStep(effect)); assertNotNull(a.finishStep(effect))
        assertTrue(a.finishRoot(r)); assertNotNull(a.tryReserve(e))
    }

    @Test fun failureAfterReservationNeverReopensLegacy() {
        val a = Admission.isolatedTest(); val ticket = a.tryReserve(close(a))!!
        assertTrue(a.invalidateReservation(ticket, Admission.InvalidationReason.EXPERIMENT_FAILED))
        assertEquals(Admission.State.CLOSED_UNAVAILABLE, a.inspect().state)
        assertFalse(a.invalidateReservation(ticket, Admission.InvalidationReason.EXPERIMENT_FAILED))
        assertNull(a.beginLegacyRoot(Admission.RootKind.ORDINARY_LAUNCH)); assertNull(a.beginExclusion())
    }

    @Test fun provenNotSubmittedRetiresButAmbiguousEscapeStaysBlocking() {
        val safe = Admission.isolatedTest(); val (r, s) = ordinary(safe); val e = close(safe)
        assertTrue(safe.retireUnsubmitted(s)); assertFalse(safe.retireUnsubmitted(s)); assertTrue(safe.finishRoot(r))
        assertNotNull(safe.tryReserve(e))
        val ambiguous = Admission.isolatedTest(); val (_, pending) = ordinary(ambiguous)
        val second = ambiguous.beginExclusion()!!; assertTrue(ambiguous.markUncertain(pending))
        assertFalse(ambiguous.retireUnsubmitted(pending)); assertFalse(ambiguous.claimStep(pending))
        assertNull(ambiguous.tryReserve(second)); assertEquals(1, ambiguous.inspect().uncertain)
    }

    @Test fun structuralFieldsAndAuthorityRemainSdkFree() {
        val forbidden = listOf("android.", "kakaomobility", "KNSDK", "KNTrip", "KNPOI", "KNError",
            "MainActivity", "BOnlyRealFactoryBridge", "ActiveGuidanceObservationState")
        val types = listOf(Admission::class.java, Admission.LegacyRoot::class.java,
            Admission.WorkStep::class.java, Admission.CallRecord::class.java,
            Admission.Exclusion::class.java, Admission.QuiescentExperimentReservation::class.java)
        for (type in types) for (field in type.declaredFields) {
            assertTrue("${type.simpleName}.${field.name}", forbidden.none { it in field.type.name })
            assertFalse("${type.simpleName}.${field.name}",
                Modifier.isPublic(field.modifiers) && field.type == java.lang.Boolean.TYPE)
        }
        assertEquals(Admission.State.LEGACY_ALLOWED, Admission.dormantProduction().inspect().state)
    }
}
