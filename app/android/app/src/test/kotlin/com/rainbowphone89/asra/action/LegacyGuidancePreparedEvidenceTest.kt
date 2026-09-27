package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacyGuidancePreparedEvidence as Prepared
import com.rainbowphone89.asra.action.LegacyGuidanceOwnership as C
import com.rainbowphone89.asra.action.LegacyHostGeneration as H
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

/** Isolated process and private original-A fakes; no SDK, Android, actual raw view or product issuer. */
class LegacyGuidancePreparedEvidenceTest {
    private val startGoal = ActiveGuidancePoiObservation(
        ActiveGuidanceRead.value(100), ActiveGuidanceRead.value(200),
        ActiveGuidanceRead.value("goal"), ActiveGuidanceRead.value("G"),
        ActiveGuidanceRead.value("LINK"), ActiveGuidanceRead.value("DEST"),
        ActiveGuidanceTargetExtensionState.SDK_NULL,
    )

    private inner class FakeA(val realm: C = C.isolatedCleanTestRealm()) {
        val admission = AppWideFactoryAdmission.isolatedTest()
        val root = requireNotNull(admission.beginLegacyRoot(AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH))
        val initial = requireNotNull(admission.registerInitialStep(root,
            AppWideFactoryAdmission.StepStage.ORDINARY_WORKER))
        val adapter = LegacyTerminalSettlementAdapter(admission)
        val process = H.ProcessOwner()
        val host = Any()
        val observation = ActiveGuidanceObservationState("prepared-fake-A")
        val generation = process.attach(host, observation)
        val holder = LegacySdkLineageHolder()
        val lineage = holder.completeSuccess(requireNotNull(holder.admitInit()))!!
        val attachment = LegacyViewAttachmentIdentity()
        var token = (attachment.commitAttached(
            (attachment.beginAttachment(generation, lineage) as
                LegacyViewAttachmentIdentity.BeginResult.Begun).attempt
        ) as LegacyViewAttachmentIdentity.CommitResult.Attached).token
        val view = Any()
        var currentPairToken = token
        var currentPairView: Any = view
        var rawField: Any = view
        var parentMatches = true
        var lane = true
        var activeProducer = false
        var currentAction: AppWideFactoryAdmission.WorkStep? = null
        var tripSlot: Any? = null
        val trip = Any()
        var selectedGuidance: Any? = Any()
        var mode = C.Mode.INIT
        val early = Prepared.EarlyEvidence(root, process, generation, holder, lineage,
            attachment, token)
        val prepared: Prepared
        val claim: H.LaunchClaim
        val bound: Prepared.ClaimBinding
        var rawCapture: RawSlot? = null
        var captureCalls = 0
        var matchesCalls = 0
        var consumeCalls = 0
        var clearCalls = 0
        var guidanceSelections = 0
        var onCapture: () -> Unit = {}
        var onMatches: () -> Unit = {}
        var onConsume: () -> Unit = {}
        var mutate: (Prepared.FinalCandidate) -> Prepared.FinalCandidate = { it }
        var throwCapture = false
        var throwMatches = false
        var throwConsume = false
        var matchOverride: Boolean? = null

        inner class RawSlot(
            val key: Prepared.RawCaptureKey,
            val raw: Any,
            val token: LegacyViewAttachmentIdentity.Token,
            val owner: ActiveGuidanceObservationState,
            val root: AppWideFactoryAdmission.LegacyRoot,
            val claim: H.LaunchClaim,
        )

        init {
            adapter.watchRoot(root, initial) { /* capture-only tail */ }
            assertEquals(H.Result.Applied(Unit), process.markActive(generation, host))
            assertEquals(H.Effect.CURRENT,
                process.effectAtDelivery(generation, null, root, host, observation))
            val result = Prepared.prepare(realm, mode, early)
            assertTrue(result is Prepared.PrepareResult.Prepared)
            prepared = (result as Prepared.PrepareResult.Prepared).handle
            val begun = process.beginLaunch(generation, root, host, observation) { exact ->
                assertSame(observation, exact)
                observation.beginLaunch(startGoal, emptyList(),
                    ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0))
            }
            assertTrue(begun is H.Result.Applied)
            claim = (begun as H.Result.Applied).value
            rawCapture = RawSlot(prepared.rawCaptureKey, view, token, observation, root, claim)
            val resultBind = prepared.bindClaim(claim)
            assertTrue(resultBind is Prepared.ClaimBindResult.Bound)
            bound = (resultBind as Prepared.ClaimBindResult.Bound).binding
            tripSlot = trip // the first accepted factory success publishes this one-assignment slot
            assertTrue(observation.bindPendingTrip(claim.launchGeneration, trip))
        }

        fun exactSlot(candidate: Prepared.FinalCandidate): Boolean {
            val slot = rawCapture ?: return false
            return slot.key === prepared.rawCaptureKey &&
                candidate.preparation.rawCaptureKey === slot.key &&
                slot.owner === observation && candidate.originalOwner === observation &&
                slot.root === root && candidate.preparation.early.root === root &&
                slot.claim === claim && candidate.preparation.claim === bound &&
                slot.raw === view && candidate.rawView === slot.raw &&
                slot.token === early.viewToken && currentPairToken === slot.token &&
                currentPairView === slot.raw && rawField === slot.raw && parentMatches &&
                tripSlot === candidate.trip && candidate.guidance === selectedGuidance &&
                mode == candidate.mode && lane && activeProducer &&
                currentAction?.stage == AppWideFactoryAdmission.StepStage.ORDINARY_GUIDANCE_EFFECT
        }

        val source = object : Prepared.AssemblySource {
            override fun capture(expected: Prepared.PreparationView, claim: Prepared.ClaimBinding,
                                 assemblyClaim: Prepared.AssemblyClaim): Prepared.FinalCandidate? {
                captureCalls++
                onCapture()
                if (throwCapture) throw IllegalStateException("capture")
                val slot = rawCapture ?: return null
                if (!prepared.assemblyStillCurrent(assemblyClaim) || !activeProducer ||
                    currentAction?.stage != AppWideFactoryAdmission.StepStage.ORDINARY_GUIDANCE_EFFECT ||
                    slot.key !== expected.rawCaptureKey || slot.owner !== observation ||
                    slot.claim !== claim.claim || slot.root !== expected.early.root ||
                    slot.token !== expected.early.viewToken || slot.raw !== view || !lane ||
                    tripSlot !== trip || mode != expected.mode
                ) return null
                val selected = selectedGuidance ?: return null
                guidanceSelections++
                val candidate = Prepared.FinalCandidate(expected, mode, host, observation,
                    slot.raw, trip, selected)
                return mutate(candidate)
            }

            override fun matches(candidate: Prepared.FinalCandidate): Boolean {
                matchesCalls++
                onMatches()
                if (throwMatches) throw IllegalStateException("matches")
                return matchOverride ?: exactSlot(candidate)
            }

            override fun consumeCapture(candidate: Prepared.FinalCandidate): Boolean {
                consumeCalls++
                onConsume()
                if (throwConsume) throw IllegalStateException("consume")
                if (!exactSlot(candidate)) return false
                rawCapture = null
                clearCalls++
                return true
            }
        }

        /** The winning final effect runs inside a real same-adapter child handler. */
        fun <T> inGuidanceAction(body: () -> T): T {
            val result = AtomicReference<T?>()
            var ran = false
            lateinit var dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit
            dispatch = { step ->
                when (step.stage) {
                    AppWideFactoryAdmission.StepStage.ORDINARY_ROUTE -> {
                        adapter.asyncStep(step, { sink -> sink.accept { LegacyTerminalSettlementAdapter.Outcome.SUCCESS } },
                            dispatch = dispatch)
                    }
                    AppWideFactoryAdmission.StepStage.ORDINARY_GUIDANCE_EFFECT -> {
                        adapter.asyncStep(step,
                            { sink -> sink.accept { LegacyTerminalSettlementAdapter.Outcome.SUCCESS } },
                            handler = { _, _ ->
                                currentAction = step
                                activeProducer = true
                                try { result.set(body()); ran = true }
                                finally { activeProducer = false; currentAction = null }
                            }, dispatch = dispatch)
                    }
                    else -> error("Wrong child: ${step.stage}")
                }
            }
            assertTrue(adapter.ordinaryWorker(root, initial, { run -> run() },
                { sink -> sink.accept { LegacyTerminalSettlementAdapter.Outcome.SUCCESS } },
                dispatch = dispatch))
            assertTrue("guidance handler not entered", ran)
            @Suppress("UNCHECKED_CAST")
            return result.get() as T
        }

        fun claimAssembly(): Prepared.AssemblyClaim =
            (prepared.claimAssembly() as Prepared.ClaimResult.Claimed).claim

        fun assemble(): Prepared.AssemblyResult = inGuidanceAction {
            prepared.assemble(claimAssembly(), source)
        }
    }

    private fun candidate(f: FakeA, expected: Prepared.PreparationView,
                          early: Prepared.EarlyEvidence = expected.early,
                          mode: C.Mode = expected.mode,
                          rootMarker: C.Marker = expected.rootMarker,
                          hostMarker: C.Marker = expected.hostMarker,
                          lineageMarker: C.Marker = expected.lineageMarker,
                          viewMarker: C.Marker = expected.viewMarker,
                          rawKey: Prepared.RawCaptureKey = expected.rawCaptureKey,
                          claim: Prepared.ClaimBinding = expected.claim,
                          raw: Any = f.view,
                          owner: ActiveGuidanceObservationState = f.observation,
                          trip: Any = f.trip,
                          guidance: Any = requireNotNull(f.selectedGuidance)): Prepared.FinalCandidate {
        val proposal = Prepared.PreparationView(expected.ownership, expected.attempt, mode,
            rootMarker, lineageMarker, hostMarker, viewMarker, early, rawKey, claim)
        return Prepared.FinalCandidate(proposal, mode, f.host, owner, raw, trip, guidance)
    }

    private fun expectedIdentity(f: FakeA): C.Identity = C.Identity(f.mode,
        f.prepared.rootMarker, f.bound.claimMarker, f.prepared.lineageMarker,
        f.realm.marker(C.Role.GUIDANCE), f.realm.marker(C.Role.TRIP), f.prepared.hostMarker,
        f.prepared.viewMarker, f.realm.marker(C.Role.DELEGATE_EPOCH))

    @Test fun factoryAndClaimChronologyFixTypedTupleAndExactMarkers() {
        val f = FakeA()
        val p = f.prepared
        assertEquals(Prepared.Phase.READY, p.inspect().phase)
        assertSame(f.early, p.early)
        assertSame(f.root, p.early.root)
        assertSame(f.lineage, p.early.lineage)
        assertSame(f.token, p.early.viewToken)
        assertTrue(Prepared.matchesAttempt(f.realm, p.attempt, f.mode,
            p.rootMarker, p.lineageMarker, p.hostMarker, p.viewMarker))
        assertTrue(f.bound.claimMarker.belongsTo(f.realm, C.Role.LAUNCH_CLAIM))
        assertSame(f.claim, f.bound.claim)
        assertSame(Prepared.ClaimBindResult.Refused, p.bindClaim(f.claim))
        assertEquals(Prepared.Phase.READY, p.inspect().phase)
        assertFalse(f.realm.matchesConsumedAttempt(p.attempt, expectedIdentity(f)))
    }

    @Test fun prepareRefusalsAndAttemptShapeAreExact() {
        val f = FakeA()
        assertSame(Prepared.PrepareResult.Refused, Prepared.prepare(f.realm, f.mode, f.early))
        assertSame(Prepared.PrepareResult.Refused,
            Prepared.prepare(C.dormantProduction(), f.mode, f.early))
        val p = f.prepared
        val other = C.isolatedCleanTestRealm()
        assertFalse(Prepared.matchesAttempt(other, p.attempt, f.mode,
            p.rootMarker, p.lineageMarker, p.hostMarker, p.viewMarker))
        assertFalse(Prepared.matchesAttempt(f.realm, p.attempt, C.Mode.NEW_DESTINATION,
            p.rootMarker, p.lineageMarker, p.hostMarker, p.viewMarker))
        val markers = listOf(p.rootMarker, p.lineageMarker, p.hostMarker, p.viewMarker)
        for (index in markers.indices) {
            val changed = markers.toMutableList()
            changed[index] = f.realm.marker(markers[index].role)
            assertFalse(Prepared.matchesAttempt(f.realm, p.attempt, f.mode,
                changed[0], changed[1], changed[2], changed[3]))
        }
        assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
    }

    @Test fun earlyFactoryChecksRootLineageAndAttachmentBeforeCPrepare() {
        val f = FakeA()
        val fresh = C.isolatedCleanTestRealm()
        val otherHolder = LegacySdkLineageHolder()
        val otherV = LegacyViewAttachmentIdentity()
        val bad = listOf(
            Prepared.EarlyEvidence(f.root, f.process, f.generation, otherHolder, f.lineage,
                f.attachment, f.token),
            Prepared.EarlyEvidence(f.root, f.process, f.generation, f.holder, f.lineage,
                otherV, f.token),
            Prepared.EarlyEvidence(f.root, f.process, f.generation, f.holder, f.lineage,
                f.attachment, (f.attachment.commitAttached(
                    (f.attachment.beginAttachment(f.generation, f.lineage) as
                        LegacyViewAttachmentIdentity.BeginResult.Begun).attempt
                ) as LegacyViewAttachmentIdentity.CommitResult.Attached).token),
        )
        for (e in bad.take(2)) {
            assertSame(Prepared.PrepareResult.Refused, Prepared.prepare(fresh, f.mode, e))
            assertEquals(C.Phase.FREE, fresh.inspect().phase)
        }
        // A new exact token can prepare a *new* interval, never rescue an old handle.
        assertNotSame(f.token, bad[2].viewToken)
        assertFalse(f.attachment.matchesCurrent(f.token, f.generation, f.lineage))
    }

    @Test fun modeledRawPublicationFailureRetiresPreparationBeforeLaunchEscapes() {
        val realm = C.isolatedCleanTestRealm()
        val root = AppWideFactoryAdmission.isolatedTest().beginLegacyRoot(
            AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH)!!
        val process = H.ProcessOwner()
        val generation = process.attach(Any(), Any())
        val holder = LegacySdkLineageHolder()
        val lineage = holder.completeSuccess(holder.admitInit()!!)!!
        val attachment = LegacyViewAttachmentIdentity()
        val token = (attachment.commitAttached(
            (attachment.beginAttachment(generation, lineage) as
                LegacyViewAttachmentIdentity.BeginResult.Begun).attempt
        ) as LegacyViewAttachmentIdentity.CommitResult.Attached).token
        val early = Prepared.EarlyEvidence(root, process, generation, holder, lineage,
            attachment, token)
        val handle = (Prepared.prepare(realm, C.Mode.INIT, early) as
            Prepared.PrepareResult.Prepared).handle
        // The trusted caller cannot publish its private raw slot: it must not start H or escape
        // with the bare C.Attempt. This is an owner-side modeled failure, not a core raw resolver.
        assertSame(Prepared.RetireResult.RETIRED, handle.retire())
        assertTrue(realm.disarm(handle.attempt))
        assertSame(Prepared.ClaimResult.Refused, handle.claimAssembly())
        assertFalse(handle.inspect().claimBound)
        assertEquals(Prepared.TerminalOutcome.PRE_SEAL, handle.inspect().terminalOutcome)
        assertTrue(realm.inspect().preparationDisarmed)
    }

    @Test fun exactProducerRawPairAndBindingTransferOnce() {
        val f = FakeA()
        val out = f.assemble()
        assertTrue(out is Prepared.AssemblyResult.Transferred)
        val e = (out as Prepared.AssemblyResult.Transferred).evidence
        assertSame(f.early, e.early)
        assertSame(f.bound, e.claim)
        assertSame(f.prepared.rawCaptureKey, e.rawCaptureKey)
        assertSame(f.prepared.attempt, e.binding.attempt)
        assertSame(f.realm, e.binding.ownership)
        assertEquals(Prepared.Phase.TRANSFERRED, f.prepared.inspect().phase)
        assertEquals(2, f.matchesCalls) // one full pass before and one after reserve
        assertEquals(1, f.guidanceSelections)
        assertEquals(1, f.consumeCalls)
        assertEquals(1, f.clearCalls)
        assertNull(f.rawCapture)
        assertEquals(C.Phase.PREPARED, f.realm.inspect().phase) // seal != enter
        assertFalse(e.binding.epoch.inspect().armed)
        assertFalse(e.binding.epoch.inspect().installComplete)
        assertSame(Prepared.RetireResult.ALREADY_TERMINAL, f.prepared.retire())
        assertSame(Prepared.ClaimResult.Refused, f.prepared.claimAssembly())
    }

    @Test fun transferredOutputDoesNotAuthorizeAfterDownstreamHostLoss() {
        val f = FakeA()
        val out = f.assemble() as Prepared.AssemblyResult.Transferred
        assertSame(f.root, out.evidence.early.root)
        assertFalse(out.evidence.binding.epoch.inspect().armed)
        assertEquals(H.Result.Applied(Unit), f.process.markInactive(f.generation) { })
        // Fake downstream publication must recheck H against the original typed tuple.
        assertNotEquals(H.Effect.CURRENT, f.process.effectAtDelivery(f.generation,
            f.claim, f.root, f.host, f.observation))
        assertSame(Prepared.RetireResult.ALREADY_TERMINAL, f.prepared.retire())
        assertFalse(out.evidence.binding.epoch.inspect().installComplete)
    }

    @Test fun claimSubstitutionsAndForeignClaimNeverReplaceOriginal() {
        val f = FakeA()
        val otherRoot = f.admission.beginLegacyRoot(AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH)!!
        val other = f.process.beginLaunch(f.generation, otherRoot, f.host, f.observation) { exact ->
            (exact as ActiveGuidanceObservationState).beginLaunch(startGoal, emptyList(),
                ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0))
        } as H.Result.Applied
        assertSame(Prepared.ClaimBindResult.Refused, f.prepared.bindClaim(other.value))
        assertSame(f.claim, f.bound.claim)
        assertSame(Prepared.AssemblyResult.FailedPreSeal, f.assemble())
        assertEquals(0, f.matchesCalls)
    }

    @Test fun everyOfferedTupleDimensionMustMatchTheStoredPreparation() {
        val probes: List<(FakeA, Prepared.PreparationView) -> Prepared.FinalCandidate> = listOf(
            { f, p -> candidate(f, p, rootMarker = f.realm.marker(C.Role.ROOT)) },
            { f, p -> candidate(f, p, hostMarker = f.realm.marker(C.Role.HOST_GENERATION)) },
            { f, p -> candidate(f, p, lineageMarker = f.realm.marker(C.Role.SDK_LINEAGE)) },
            { f, p -> candidate(f, p, viewMarker = f.realm.marker(C.Role.VIEW_ATTACHMENT)) },
            { f, p -> candidate(f, p, mode = C.Mode.NEW_DESTINATION) },
            { f, p -> candidate(f, p, rawKey = Prepared.RawCaptureKey.issue()) },
            { f, p -> candidate(f, p, raw = Any()) },
            { f, p -> candidate(f, p, owner = ActiveGuidanceObservationState("foreign")) },
            { f, p -> candidate(f, p, trip = Any()) },
            { f, p -> candidate(f, p, guidance = Any()) },
            { f, p -> candidate(f, p, early = Prepared.EarlyEvidence(
                f.admission.beginLegacyRoot(AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH)!!,
                f.process, f.generation, f.holder, f.lineage, f.attachment, f.token)) },
            { f, p -> candidate(f, p, early = Prepared.EarlyEvidence(
                f.root, H.ProcessOwner(), f.generation, f.holder, f.lineage, f.attachment, f.token)) },
            { f, p -> candidate(f, p, early = Prepared.EarlyEvidence(
                f.root, f.process, f.process.attach(Any(), Any()), f.holder, f.lineage, f.attachment, f.token)) },
            { f, p -> candidate(f, p, early = Prepared.EarlyEvidence(
                f.root, f.process, f.generation, LegacySdkLineageHolder(), f.lineage, f.attachment, f.token)) },
            { f, p -> candidate(f, p, early = Prepared.EarlyEvidence(
                f.root, f.process, f.generation, f.holder, f.holder.completeSuccess(
                    f.holder.admitInit()!!)!!, f.attachment, f.token)) },
            { f, p -> candidate(f, p, early = Prepared.EarlyEvidence(
                f.root, f.process, f.generation, f.holder, f.lineage,
                LegacyViewAttachmentIdentity(), f.token)) },
        )
        for ((index, mutator) in probes.withIndex()) {
            val f = FakeA()
            f.mutate = { mutator(f, it.preparation) }
            val out = f.assemble()
            assertSame(Prepared.AssemblyResult.FailedPreSeal, out)
            if (index == 6 || index == 9) assertTrue(f.matchesCalls > 0)
            else assertEquals(0, f.matchesCalls)
            assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
            assertEquals(Prepared.TerminalOutcome.PRE_SEAL, f.prepared.inspect().terminalOutcome)
        }
    }

    @Test fun sameRawNewTokenAndSameHostLineageNewViewCannotRescue() {
        val f = FakeA()
        val begun = f.attachment.beginAttachment(f.generation, f.lineage) as
            LegacyViewAttachmentIdentity.BeginResult.Begun
        val next = (f.attachment.commitAttached(begun.attempt) as
            LegacyViewAttachmentIdentity.CommitResult.Attached).token
        f.currentPairToken = next
        assertSame(f.view, f.rawField)
        assertNotSame(f.token, next)
        assertSame(Prepared.AssemblyResult.FailedPreSeal, f.assemble())
        assertEquals(0, f.matchesCalls)
    }

    @Test fun privateRawChecksEachRejectBeforeReserve() {
        val mutations: List<(FakeA) -> Unit> = listOf(
            { it.rawCapture = null }, { it.currentPairView = Any() },
            { it.rawField = Any() }, { it.parentMatches = false },
            { it.tripSlot = Any() }, { it.selectedGuidance = null },
            { it.lane = false }, { it.mode = C.Mode.NEW_DESTINATION },
        )
        for (mutation in mutations) {
            val f = FakeA()
            mutation(f)
            assertSame(Prepared.AssemblyResult.FailedPreSeal, f.assemble())
            assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
            assertEquals(0, f.consumeCalls)
        }
    }

    @Test fun hostLineageViewAndProducerLossAreIndependentPreSealRefusals() {
        val hostLost = FakeA()
        assertEquals(H.Result.Applied(Unit), hostLost.process.markInactive(hostLost.generation) { })
        assertSame(Prepared.AssemblyResult.FailedPreSeal, hostLost.assemble())

        val lineageLost = FakeA()
        assertNotNull(lineageLost.holder.admitInit()) // invalidates the exact old L
        assertSame(Prepared.AssemblyResult.FailedPreSeal, lineageLost.assemble())

        val viewLost = FakeA()
        assertSame(LegacyViewAttachmentIdentity.RetireResult.RETIRED,
            viewLost.attachment.retireExact(viewLost.token))
        assertSame(Prepared.AssemblyResult.FailedPreSeal, viewLost.assemble())

        val producerLost = FakeA()
        producerLost.inGuidanceAction {
            producerLost.activeProducer = false
            assertSame(Prepared.AssemblyResult.FailedPreSeal,
                producerLost.prepared.assemble(producerLost.claimAssembly(), producerLost.source))
        }
        assertEquals(0, producerLost.matchesCalls)
        for (f in listOf(hostLost, lineageLost, viewLost, producerLost)) {
            assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
            assertEquals(0, f.consumeCalls)
        }
    }

    @Test fun ownerAndClaimRetirementBeforeAssemblyFailClosed() {
        for (retireBeforeClaim in listOf(true, false)) {
            val f = FakeA()
            if (retireBeforeClaim) {
                assertSame(Prepared.RetireResult.RETIRED, f.prepared.retire())
                assertSame(Prepared.ClaimResult.Refused, f.prepared.claimAssembly())
            } else {
                val claim = f.claimAssembly()
                assertTrue(f.prepared.assemblyStillCurrent(claim))
                assertSame(Prepared.RetireResult.RETIRED, f.prepared.retire())
                assertFalse(f.prepared.assemblyStillCurrent(claim))
                assertSame(Prepared.AssemblyResult.Refused, f.prepared.assemble(claim, f.source))
            }
            assertSame(Prepared.RetireResult.ALREADY_TERMINAL, f.prepared.retire())
            assertEquals(0, f.captureCalls)
        }
    }

    @Test fun lossDuringCaptureAndFirstOrSecondMatchStopsTheNextEffect() {
        for (at in 0..2) {
            val f = FakeA()
            if (at == 0) f.onCapture = { f.prepared.retire() }
            else f.onMatches = { if (f.matchesCalls == at) f.prepared.retire() }
            val out = f.assemble()
            if (at == 2) {
                assertTrue(out is Prepared.AssemblyResult.SealedNeedsCleanup)
                assertTrue((out as Prepared.AssemblyResult.SealedNeedsCleanup).binding.epoch.inspect().revoked)
                assertTrue(f.realm.inspect().preparationDisarmed)
                assertEquals(Prepared.TerminalOutcome.SEALED_CLEANUP,
                    f.prepared.inspect().terminalOutcome)
            } else {
                assertSame(Prepared.AssemblyResult.FailedPreSeal, out)
                assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
            }
            assertEquals(0, f.consumeCalls)
            assertSame(Prepared.ClaimResult.Refused, f.prepared.claimAssembly())
        }
    }

    @Test fun postSealConsumptionLossAndThrowKeepExactCleanupOwner() {
        for (throwAfterSeal in listOf(false, true)) {
            val f = FakeA()
            if (throwAfterSeal) f.throwConsume = true
            else f.onConsume = { f.prepared.retire() }
            val out = f.assemble()
            assertTrue(out is Prepared.AssemblyResult.SealedNeedsCleanup)
            val binding = (out as Prepared.AssemblyResult.SealedNeedsCleanup).binding
            assertSame(f.prepared.attempt, binding.attempt)
            assertTrue(binding.epoch.inspect().revoked)
            assertTrue(f.realm.inspect().preparationDisarmed)
            assertEquals(Prepared.TerminalOutcome.SEALED_CLEANUP, f.prepared.inspect().terminalOutcome)
            assertSame(Prepared.ClaimResult.Refused, f.prepared.claimAssembly())
            assertEquals(1, f.consumeCalls)
        }
    }

    @Test fun secondValidationThrowAfterRealSealRevokesTheReturnedEpoch() {
        val f = FakeA()
        f.onMatches = { if (f.matchesCalls == 2) f.throwMatches = true }
        val out = f.assemble()
        assertTrue(out is Prepared.AssemblyResult.SealedNeedsCleanup)
        val binding = (out as Prepared.AssemblyResult.SealedNeedsCleanup).binding
        assertSame(f.prepared.attempt, binding.attempt)
        assertSame(f.realm, binding.ownership)
        assertEquals(2, f.matchesCalls)
        assertEquals(0, f.consumeCalls)
        assertTrue(binding.epoch.inspect().revoked)
        assertTrue(f.realm.inspect().preparationDisarmed)
        assertEquals(Prepared.TerminalOutcome.SEALED_CLEANUP, f.prepared.inspect().terminalOutcome)
    }

    @Test fun originalOwnerOnlyClearsItsExactCaptureWithoutClearingSuccessor() {
        val f = FakeA()
        val old = requireNotNull(f.rawCapture)
        val successor = f.RawSlot(Prepared.RawCaptureKey.issue(), Any(), f.token,
            f.observation, f.root, f.claim)
        f.rawCapture = successor
        // Exact-key delayed cleanup is original-A's responsibility; a stale source cannot select it.
        if (f.rawCapture?.key === old.key) f.rawCapture = null
        assertSame(successor, f.rawCapture)
        assertSame(Prepared.AssemblyResult.FailedPreSeal, f.assemble())
        assertSame(successor, f.rawCapture)
        assertEquals(0, f.consumeCalls)
    }

    @Test fun reserveNullAndPreSealSourceThrowAreTerminalWithoutE() {
        val f = FakeA()
        assertTrue(f.realm.disarm(f.prepared.attempt))
        assertSame(Prepared.AssemblyResult.FailedPreSeal, f.assemble())
        assertEquals(Prepared.TerminalOutcome.PRE_SEAL, f.prepared.inspect().terminalOutcome)
        assertEquals(0, f.consumeCalls)
        val other = FakeA()
        other.throwMatches = true
        assertSame(Prepared.AssemblyResult.FailedPreSeal, other.assemble())
        assertEquals(C.Phase.PREPARED, other.realm.inspect().phase)
    }

    @Test fun inheritedObservationMonitorRefusesBeforeHQueryAndReserve() {
        val f = FakeA()
        val out = f.inGuidanceAction {
            synchronized(f.observation) {
                f.prepared.assemble(f.claimAssembly(), f.source)
            }
        }
        assertSame(Prepared.AssemblyResult.FailedPreSeal, out)
        assertEquals(0, f.matchesCalls)
        assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
    }

    @Test fun actualDuplicateSameAssemblyClaimHasExactlyOneExecutor() {
        val f = FakeA()
        f.inGuidanceAction {
            val claim = f.claimAssembly()
            val entered = CountDownLatch(1)
            val release = CountDownLatch(1)
            f.onCapture = {
                entered.countDown()
                check(release.await(5, TimeUnit.SECONDS))
            }
            val first = AtomicReference<Prepared.AssemblyResult?>()
            val failure = AtomicReference<Throwable?>()
            val attempted = AtomicInteger()
            val completed = AtomicInteger()
            val worker = Thread {
                attempted.incrementAndGet()
                try { first.set(f.prepared.assemble(claim, f.source)) }
                catch (t: Throwable) { failure.set(t) }
                finally { completed.incrementAndGet() }
            }
            worker.start()
            try {
                assertTrue(entered.await(5, TimeUnit.SECONDS))
                attempted.incrementAndGet()
                val loser = f.prepared.assemble(claim, f.source)
                completed.incrementAndGet()
                assertSame(Prepared.AssemblyResult.Refused, loser)
            } finally { release.countDown(); worker.join(5000) }
            assertFalse(worker.isAlive)
            failure.get()?.let { throw it }
            assertEquals(2, attempted.get())
            assertEquals(2, completed.get())
            assertTrue(first.get() is Prepared.AssemblyResult.Transferred)
            assertEquals(1, f.captureCalls)
            assertEquals(1, f.consumeCalls)
        }
    }

    @Test fun twoClaimsRaceWithAccountedWorkersAndNoSleep() {
        val f = FakeA()
        val ready = CountDownLatch(2)
        val go = CountDownLatch(1)
        val attempted = AtomicInteger()
        val completed = AtomicInteger()
        val results = arrayOfNulls<Prepared.ClaimResult>(2)
        val failures = arrayOfNulls<Throwable>(2)
        val threads = (0..1).map { index ->
            Thread {
                ready.countDown()
                try {
                    check(go.await(5, TimeUnit.SECONDS))
                    attempted.incrementAndGet()
                    results[index] = f.prepared.claimAssembly()
                } catch (t: Throwable) { failures[index] = t }
                finally { completed.incrementAndGet() }
            }.also { it.start() }
        }
        try {
            assertTrue(ready.await(5, TimeUnit.SECONDS))
            go.countDown()
        } finally {
            go.countDown()
            threads.forEach { it.join(5000) }
        }
        assertTrue(threads.none { it.isAlive })
        failures.filterNotNull().firstOrNull()?.let { throw it }
        assertEquals(2, attempted.get())
        assertEquals(2, completed.get())
        assertEquals(1, results.count { it is Prepared.ClaimResult.Claimed })
        assertEquals(1, results.count { it === Prepared.ClaimResult.Refused })
    }

    @Test fun claimAndRetireRaceHasNoEscapingAssemblyExecutor() {
        val f = FakeA()
        val ready = CountDownLatch(2)
        val go = CountDownLatch(1)
        val attempted = AtomicInteger()
        val completed = AtomicInteger()
        val claimResult = AtomicReference<Prepared.ClaimResult?>()
        val retireResult = AtomicReference<Prepared.RetireResult?>()
        val failures = arrayOfNulls<Throwable>(2)
        val threads = listOf(
            Thread {
                ready.countDown()
                try {
                    check(go.await(5, TimeUnit.SECONDS))
                    attempted.incrementAndGet()
                    claimResult.set(f.prepared.claimAssembly())
                } catch (t: Throwable) { failures[0] = t }
                finally { completed.incrementAndGet() }
            },
            Thread {
                ready.countDown()
                try {
                    check(go.await(5, TimeUnit.SECONDS))
                    attempted.incrementAndGet()
                    retireResult.set(f.prepared.retire())
                } catch (t: Throwable) { failures[1] = t }
                finally { completed.incrementAndGet() }
            },
        )
        threads.forEach { it.start() }
        try {
            assertTrue(ready.await(5, TimeUnit.SECONDS))
            go.countDown()
        } finally {
            go.countDown()
            threads.forEach { it.join(5000) }
        }
        assertTrue(threads.none { it.isAlive })
        failures.filterNotNull().firstOrNull()?.let { throw it }
        assertEquals(2, attempted.get())
        assertEquals(2, completed.get())
        assertSame(Prepared.RetireResult.RETIRED, retireResult.get())
        val claimed = claimResult.get()
        if (claimed is Prepared.ClaimResult.Claimed) {
            assertFalse(f.prepared.assemblyStillCurrent(claimed.claim))
            assertSame(Prepared.AssemblyResult.Refused,
                f.prepared.assemble(claimed.claim, f.source))
        } else assertSame(Prepared.ClaimResult.Refused, claimed)
        assertEquals(Prepared.Phase.TERMINAL, f.prepared.inspect().phase)
        assertEquals(0, f.captureCalls)
        assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
    }

    @Test fun tripSlotAndOClaimMustBothBeCurrentWithoutHarmfulProbe() {
        val slot = FakeA()
        slot.tripSlot = Any()
        assertSame(Prepared.AssemblyResult.FailedPreSeal, slot.assemble())
        val bound = FakeA()
        bound.observation.failPendingLaunch(bound.claim.launchGeneration)
        assertSame(Prepared.AssemblyResult.FailedPreSeal, bound.assemble())
        assertEquals(0, bound.consumeCalls)
    }

    @Test fun durableFieldsContainNoRawGraphOrRegistryAndNoProductImports() {
        val durable = listOf(Prepared::class.java,
            Prepared.EarlyEvidence::class.java,
            Prepared.RawCaptureKey::class.java,
            Prepared.ClaimBinding::class.java,
            Prepared.AssemblyClaim::class.java,
            Prepared.AssembledEvidence::class.java)
        for (klass in durable) {
            val fields = klass.declaredFields.filterNot { it.isSynthetic || it.name == "Companion" }
            assertFalse(fields.any { java.util.Collection::class.java.isAssignableFrom(it.type) })
            assertFalse(fields.any { java.util.Map::class.java.isAssignableFrom(it.type) })
            assertFalse(fields.any { it.type.name.startsWith("kotlin.jvm.functions") })
            assertFalse(fields.any { it.type == ActiveGuidanceObservationState::class.java })
            assertFalse(fields.any { it.type == Prepared.AssemblySource::class.java })
            assertFalse(fields.any { it.type == Prepared.FinalCandidate::class.java })
            assertFalse(fields.any { it.type.name.startsWith("android.") ||
                it.type.name.startsWith("com.kakaomobility.") })
        }
        assertEquals(0, Prepared.RawCaptureKey::class.java.declaredFields.count { !it.isSynthetic &&
            it.name != "Companion" })
        assertEquals(1, Prepared::class.java.declaredFields.count { it.name == "lock" })
    }
}
