package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacyGuidancePreparedEvidence as P
import com.rainbowphone89.asra.action.LegacyGuidanceHostIngress as I
import com.rainbowphone89.asra.action.LegacyGuidanceDelegateSlots as S
import com.rainbowphone89.asra.action.LegacyGuidanceDelegateEpoch as E
import com.rainbowphone89.asra.action.LegacyGuidanceOwnership as C
import com.rainbowphone89.asra.action.LegacyHostGeneration as H
import org.junit.Assert.*
import org.junit.Test

/** Original-A fake. Its accepted producer and physical parent are explicit test-local facts. */
internal class LegacyGuidanceFakeFixture {
    private fun <T> v(x: T) = ActiveGuidanceRead.value(x)
    private fun <T> nil() = ActiveGuidanceRead.sdkNull<T>()
    val goal = ActiveGuidancePoiObservation(v(100), v(200), v("goal"), v("G"),
        v("LINK"), v("DEST"), ActiveGuidanceTargetExtensionState.SDK_NULL)
    val realm = C.isolatedCleanTestRealm()
    val root = requireNotNull(AppWideFactoryAdmission.isolatedTest().beginLegacyRoot(
        AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH))
    val process = H.ProcessOwner()
    val host = Any()
    val o = ActiveGuidanceObservationState("host-ingress-test")
    val h = process.attach(host, o)
    val holder = LegacySdkLineageHolder()
    val lineage = requireNotNull(holder.completeSuccess(requireNotNull(holder.admitInit())))
    val attachment = LegacyViewAttachmentIdentity()
    val token: LegacyViewAttachmentIdentity.Token
    val view = Any()
    val trip = Any()
    val guidance = Any()
    val early: P.EarlyEvidence
    val prepared: P
    val claim: H.LaunchClaim
    val bound: P.ClaimBinding
    var sourceSlot = true
    var producer = true
    var parent = true
    var onLane = true
    var published: I? = null
    var captureCount = 0
    var consumeCount = 0
    var selectionCount = 0
    var dropCount = 0
    var readStartCount = 0
    var readLocationCount = 0
    var parentReads = 0
    var producerChecks = 0
    var effects = 0
    var localRelease = 0
    var onSourceConsume: () -> Unit = {}
    var onPublish: () -> Unit = {}
    var onEffect: () -> Unit = {}
    var onReadStart: () -> Unit = {}
    var onParent: () -> Unit = {}
    var onProducerCheck: () -> Unit = {}
    var failConsume = false
    var failPublish = false
    val port = FakePort()
    val slots = FakeSlots()

    init {
        assertEquals(H.Result.Applied(Unit), process.markActive(h, host))
        val begun = attachment.beginAttachment(h, lineage) as LegacyViewAttachmentIdentity.BeginResult.Begun
        token = (attachment.commitAttached(begun.attempt) as LegacyViewAttachmentIdentity.CommitResult.Attached).token
        early = P.EarlyEvidence(root, process, h, holder, lineage, attachment, token)
        prepared = (P.prepare(realm, C.Mode.INIT, early) as P.PrepareResult.Prepared).handle
        val launched = process.beginLaunch(h, root, host, o) { exact ->
            check(exact === o)
            o.beginLaunch(goal, emptyList(), ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0))
        } as H.Result.Applied
        claim = launched.value
        bound = (prepared.bindClaim(claim) as P.ClaimBindResult.Bound).binding
        assertTrue(o.bindPendingTrip(claim.launchGeneration, trip))
    }

    val source = object : P.AssemblySource {
        override fun capture(expected: P.PreparationView, claim: P.ClaimBinding,
                             assemblyClaim: P.AssemblyClaim): P.FinalCandidate? {
            captureCount++
            if (!sourceSlot || !producer || expected.rawCaptureKey !== prepared.rawCaptureKey ||
                claim !== bound || !prepared.assemblyStillCurrent(assemblyClaim)) return null
            selectionCount++
            return P.FinalCandidate(expected, C.Mode.INIT, host, o, view, trip, guidance)
        }
        override fun matches(candidate: P.FinalCandidate): Boolean =
            sourceSlot && producer && candidate.originalHost === host &&
                candidate.originalOwner === o && candidate.rawView === view &&
                candidate.trip === trip && candidate.guidance === guidance &&
                candidate.preparation.claim === bound && candidate.mode == C.Mode.INIT
        override fun consumeCapture(candidate: P.FinalCandidate): Boolean {
            consumeCount++
            onSourceConsume()
            if (failConsume || !matches(candidate)) return false
            sourceSlot = false
            return true
        }
    }

    fun compose(): I.ComposeResult {
        val assembly = prepared.claimAssembly() as P.ClaimResult.Claimed
        return I.compose(prepared, assembly.claim, source, port).also {
            if (it is I.ComposeResult.Attached) slots.fix(it.endpoint)
        }
    }
    fun attached(): I = (compose() as I.ComposeResult.Attached).endpoint
    fun install(e: I): E.InstallReceipt =
        (S.install(e, slots) as S.InstallResult.Installed).receipt
    fun armAndEnter(e: I) {
        val receipt = install(e)
        assertTrue(S.arm(e, slots, receipt))
        assertTrue(realm.enter(prepared.attempt, e.weakIngress.binding.identity))
        producer = false
    }
    fun start(e: I) {
        armAndEnter(e)
        e.weakIngress.guidanceGuideStarted(true, guidance)
        assertEquals(E.Start.COMMITTED, e.weakIngress.binding.epoch.inspect().start)
        assertTrue(o.matchesCurrentBoundLaunch(claim.launchGeneration, trip))
    }
    fun sdk() = ActiveGuidanceSdkObservation(
        guidanceStateAvailable = true, tripPresent = true,
        tripReadState = ActiveGuidanceReadState.VALUE, tripLocalReference = trip,
        goal = v(goal), vias = v(emptyList()), passedVias = v(emptyList()),
        routePresent = false, routeLocalReference = null, routeKeyPresent = false,
        configuration = ActiveGuidanceConfigurationObservation(nil(), nil(), v("RECOMMEND"), v(0)),
        remainDist = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.READ_ERROR),
        remainTime = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.UNSUPPORTED))
    fun loc() = ActiveGuidanceLocationObservation(true, true, true, v(10.25), v(20.75), true)

    inner class FakePort : I.OriginalAPort {
        override fun isOnOriginalLane() = onLane
        override fun matchesLocal(host: Any, owner: ActiveGuidanceObservationState, view: Any, trip: Any,
                                  endpoint: I?, key: P.RawCaptureKey) =
            host === this@LegacyGuidanceFakeFixture.host && owner === o && view === this@LegacyGuidanceFakeFixture.view &&
                trip === this@LegacyGuidanceFakeFixture.trip && key === prepared.rawCaptureKey &&
                published === endpoint
        override fun launchProducerCurrent(key: P.RawCaptureKey,
                                           root: AppWideFactoryAdmission.LegacyRoot, claim: H.LaunchClaim,
                                           trip: Any, mode: C.Mode): Boolean {
            producerChecks++
            onProducerCheck()
            return producer && key === prepared.rawCaptureKey && root === this@LegacyGuidanceFakeFixture.root &&
                claim === this@LegacyGuidanceFakeFixture.claim &&
                trip === this@LegacyGuidanceFakeFixture.trip && mode == C.Mode.INIT
        }
        override fun parentMatches(view: Any): Boolean {
            parentReads++
            onParent()
            return parent && view === this@LegacyGuidanceFakeFixture.view
        }
        override fun publishExact(endpoint: I, key: P.RawCaptureKey): Boolean {
            if (published != null || key !== prepared.rawCaptureKey || failPublish) return false
            published = endpoint
            onPublish()
            return true
        }
        override fun dropExact(endpoint: I): Boolean {
            if (published !== endpoint) return false
            dropCount++; published = null; return true
        }
        override fun readStart(g: Any, checkpoint: I.Checkpoint): ActiveGuidanceSdkObservation? {
            assertTrue(checkpoint.valid()); assertSame(guidance, g)
            readStartCount++; onReadStart()
            return if (checkpoint.valid()) sdk() else null
        }
        override fun readLocation(payload: Any, checkpoint: I.Checkpoint): ActiveGuidanceLocationObservation? {
            assertTrue(checkpoint.valid()); readLocationCount++
            return if (checkpoint.valid()) loc() else null
        }
        private fun effect(cp: I.Checkpoint) {
            if (!cp.valid()) return
            onEffect()
            if (cp.valid()) effects++
        }
        override fun presentStarted(checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun presentRoute(kind: I.RouteKind, error: Any?, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun presentEnded(checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun beforeVoiceWill(checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun queryVoice(g: Any, voiceGuide: Any, newData: Any, checkpoint: I.Checkpoint): Boolean {
            effect(checkpoint); return checkpoint.valid()
        }
        override fun forwardGuidanceGuideStarted(g: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceCheckingRouteChange(g: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceRouteUnchanged(g: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceRouteUnchangedWithError(g: Any, error: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceOutOfRoute(g: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceRouteChanged(g: Any, fromRoute: Any, fromLocation: Any, toRoute: Any, toLocation: Any, changeReason: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceDidUpdateIndoorRoute(g: Any, route: Any?, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceDidUpdateRoutes(g: Any, routes: Any, multiRouteInfo: Any?, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceDidUpdateLocation(g: Any, locationGuide: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceDidUpdateRouteGuide(g: Any, routeGuide: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceDidUpdateSafetyGuide(g: Any, safetyGuide: Any?, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceDidUpdateAroundSafeties(g: Any, safeties: Any?, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardDidUpdateCitsGuide(g: Any, citsGuide: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardGuidanceGuideEnded(g: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardWillPlayVoiceGuide(g: Any, voiceGuide: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
        override fun forwardDidFinishPlayVoiceGuide(g: Any, voiceGuide: Any, checkpoint: I.Checkpoint) = effect(checkpoint)
    }

    inner class FakeSlots : S.SlotPort {
        private val proxy = Any()
        private var fixedBinding: LegacyGuidanceFirstStartAssociation.Binding? = null
        private var fixedKey: I.ProxyKey? = null
        fun fix(endpoint: I) {
            fixedBinding = endpoint.weakIngress.binding
            fixedKey = endpoint.weakIngress.proxyKey
        }
        val values = arrayOfNulls<Any>(6)
        var setters = 0
        var clears = 0
        var reads = 0
        val cleanupReads = IntArray(6)
        val clearsBySlot = IntArray(6)
        var onSet: (E.Slot) -> Unit = {}
        var onRead: (E.Slot) -> Unit = {}
        var onClear: (E.Slot) -> Unit = {}
        override val binding: LegacyGuidanceFirstStartAssociation.Binding
            get() = requireNotNull(fixedBinding)
        override val proxyKey: I.ProxyKey
            get() = requireNotNull(fixedKey)
        override fun matchesOriginal(guidanceIdentity: Any) = guidanceIdentity === guidance
        override fun read(slot: E.Slot): E.Readback {
            reads++
            if (binding.epoch.inspect().revoked) cleanupReads[slot.ordinal]++
            onRead(slot)
            val actual = values[slot.ordinal]
            return when { actual == null -> E.Readback.NULL_SLOT
                actual === proxy -> E.Readback.EXACT_OWN
                else -> E.Readback.FOREIGN }
        }
        override fun setOwn(slot: E.Slot) { setters++; onSet(slot); values[slot.ordinal] = proxy }
        override fun clearOwn(slot: E.Slot) {
            clears++; clearsBySlot[slot.ordinal]++; onClear(slot)
            if (values[slot.ordinal] === proxy) values[slot.ordinal] = null
        }
        fun foreign(slot: E.Slot): Any = Any().also { values[slot.ordinal] = it }
    }
}

class LegacyGuidanceHostIngressTest {
    @Test fun actualPAssemblyTransfersOnlyConsumedSameCallCandidateAndOnePublication() {
        val f = LegacyGuidanceFakeFixture()
        val e = f.attached()
        assertFalse(f.sourceSlot)
        assertSame(e, f.published)
        assertEquals(1, f.captureCount)
        assertEquals(1, f.selectionCount)
        assertEquals(1, f.consumeCount)
        assertEquals(P.Phase.TRANSFERRED, f.prepared.inspect().phase)
        assertFalse(f.realm.inspect().reuseConsumed)
        assertSame(e.weakIngress, e.weakIngress)
        assertTrue(e.detach(I.DetachReason.EXPLICIT).detached)
        assertNull(f.published)
        assertEquals(1, f.dropCount)
        assertFalse(e.detach(I.DetachReason.EXPLICIT).detached)
        assertEquals(1, f.dropCount)
    }

    @Test fun consumeFailureAndPublishFailureNeverEscapeAnEndpoint() {
        val before = LegacyGuidanceFakeFixture()
        before.failConsume = true
        assertTrue(before.compose() is I.ComposeResult.SealedNeedsCleanup)
        assertNull(before.published)
        assertTrue(before.prepared.inspect().phase == P.Phase.TERMINAL)
        val after = LegacyGuidanceFakeFixture()
        after.failPublish = true
        assertTrue(after.compose() is I.ComposeResult.SealedNeedsCleanup)
        assertEquals(P.Phase.TRANSFERRED, after.prepared.inspect().phase)
        assertTrue(after.realm.inspect().preparationDisarmed)
        assertNull(after.published)
    }

    @Test fun lossImmediatelyAfterPublishDropsOnlyExactOwnerSlot() {
        val f = LegacyGuidanceFakeFixture()
        f.onPublish = { f.parent = false }
        assertTrue(f.compose() is I.ComposeResult.SealedNeedsCleanup)
        assertNull(f.published)
        assertEquals(1, f.dropCount)
        assertTrue(f.realm.inspect().preparationDisarmed)
    }

    @Test fun postPublicationParentLossDeniesAttachedAndCannotRevive() {
        val healthy = LegacyGuidanceFakeFixture()
        assertTrue(healthy.compose() is I.ComposeResult.Attached)
        assertTrue(healthy.producerChecks >= 2)

        val f = LegacyGuidanceFakeFixture()
        var transient: I? = null
        f.onPublish = { transient = f.published }
        f.onParent = { if (f.published != null) f.producer = false }
        assertTrue(f.compose() is I.ComposeResult.SealedNeedsCleanup)
        val e = requireNotNull(transient)
        assertTrue(e.weakIngress.detached.get())
        assertNull(f.published)
        assertEquals(1, f.dropCount)
        assertEquals(0, f.slots.setters)
        assertFalse(f.realm.inspect().reuseConsumed)
        assertTrue(f.parentReads >= 2)
        f.producer = true
        f.slots.fix(e)
        assertSame(S.InstallResult.Refused, S.install(e, f.slots))
        assertEquals(0, f.slots.setters)
        assertTrue(e.weakIngress.detached.get())
        assertNull(f.published)
    }

    @Test fun postParentProducerCheckThrowDeniesExactPublication() {
        val f = LegacyGuidanceFakeFixture()
        var afterPublicationParent = false
        f.onParent = { if (f.published != null) afterPublicationParent = true }
        f.onProducerCheck = {
            if (afterPublicationParent) throw IllegalStateException("producer query lost")
        }
        assertTrue(f.compose() is I.ComposeResult.SealedNeedsCleanup)
        assertTrue(afterPublicationParent)
        assertEquals(1, f.dropCount)
        assertNull(f.published)
        assertEquals(0, f.slots.setters)
        assertFalse(f.realm.inspect().reuseConsumed)
    }

    @Test fun weakIngressDeniesBeforeEnterAndPoisonsExactUnexpectedProducer() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached()
        val weak = e.weakIngress
        weak.guidanceGuideStarted(false, f.guidance)
        weak.guidanceGuideStarted(true, Any())
        assertFalse(weak.detached.get())
        assertEquals(0, f.readStartCount)
        weak.guidanceGuideStarted(true, f.guidance)
        assertTrue(weak.detached.get())
        assertTrue(f.realm.inspect().cleanupFailed)
        assertEquals(0, f.readStartCount)
        assertNull(f.published)
    }

    @Test fun validFirstAndEveryNamedFamilyStaySynchronousAndBalanced() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.start(e)
        val w = e.weakIngress; val g = f.guidance; val p = Any()
        assertEquals(1, f.readStartCount)
        val before = f.effects
        w.guidanceCheckingRouteChange(true, g)
        w.guidanceRouteUnchanged(true, g)
        w.guidanceRouteUnchangedWithError(true, g, p)
        w.guidanceOutOfRoute(true, g)
        w.guidanceRouteChanged(true, g, p, p, p, p, p)
        w.guidanceDidUpdateIndoorRoute(true, g, null)
        w.guidanceDidUpdateRoutes(true, g, p, null)
        w.guidanceDidUpdateLocation(true, g, p)
        w.guidanceDidUpdateRouteGuide(true, g, p)
        w.guidanceDidUpdateSafetyGuide(true, g, null)
        w.guidanceDidUpdateAroundSafeties(true, g, null)
        w.didUpdateCitsGuide(true, g, p)
        assertTrue(w.shouldPlayVoiceGuide(true, g, p, p))
        w.willPlayVoiceGuide(true, g, p)
        w.didFinishPlayVoiceGuide(true, g, p)
        assertEquals(1, f.readLocationCount)
        assertTrue(f.effects > before)
        assertFalse(f.o.liveEventProcessingForTest())
        assertTrue(f.o.matchesCurrentBoundLaunch(f.claim.launchGeneration, f.trip))
        assertEquals(0, f.localRelease)
        w.guidanceGuideEnded(true, g)
        assertFalse(f.o.matchesCurrentBoundLaunch(f.claim.launchGeneration, f.trip))
        assertTrue(f.realm.inspect().guidanceEnded)
        val count = f.effects
        w.guidanceGuideEnded(true, g)
        w.guidanceDidUpdateSafetyGuide(true, g, p)
        assertFalse(w.shouldPlayVoiceGuide(true, g, p, p))
        assertEquals(count, f.effects)
        assertFalse(f.o.liveEventProcessingForTest())
    }

    @Test fun offLaneWrongGuidanceAndDeterministicallyClearedWeakReferenceAreInert() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.start(e)
        val w = e.weakIngress; val before = f.effects
        val voice = Any(); val data = Any()
        w.guidanceDidUpdateSafetyGuide(false, f.guidance, voice)
        w.guidanceDidUpdateSafetyGuide(true, Any(), voice)
        assertFalse(w.shouldPlayVoiceGuide(false, f.guidance, voice, data))
        assertFalse(w.shouldPlayVoiceGuide(true, Any(), voice, data))
        assertEquals(before, f.effects)
        w.clearForTest()
        w.guidanceDidUpdateSafetyGuide(true, f.guidance, voice)
        assertFalse(w.shouldPlayVoiceGuide(true, f.guidance, voice, data))
        assertEquals(before, f.effects)
    }

    @Test fun realRouteCounterLossVetoesNextEffectWhileOtherCoresStayEligible() {
        for (route in listOf(true, false)) {
            val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.start(e)
            val b = e.weakIngress.binding
            val before = f.effects
            if (route) f.o.seedLiveCountersForTest(route = Long.MAX_VALUE - 1L)
            else f.o.seedLiveCountersForTest(progress = Long.MAX_VALUE - 1L)
            if (route) e.weakIngress.guidanceCheckingRouteChange(true, f.guidance)
            else e.weakIngress.guidanceDidUpdateRouteGuide(true, f.guidance, Any())
            assertEquals(before, f.effects)
            assertTrue(e.weakIngress.detached.get())
            assertTrue(b.ownership.inspect().startObserved)
            assertEquals(H.Effect.CURRENT,
                f.process.effectAtDelivery(f.h, f.claim, f.root, f.host, f.o))
            assertFalse(f.o.liveEventProcessingForTest())
        }
    }

    @Test fun reentrantDetachAtPortSeamStopsNextEffectAndDoesNotRetarget() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.start(e)
        val before = f.effects
        f.onEffect = { e.detach(I.DetachReason.EXPLICIT) }
        e.weakIngress.guidanceDidUpdateSafetyGuide(true, f.guidance, Any())
        assertEquals(before, f.effects)
        assertNull(f.published)
        val old = e.weakIngress
        old.guidanceDidUpdateSafetyGuide(true, f.guidance, Any())
        assertEquals(before, f.effects)
    }

    @Test fun firstReadLossOrReentrantEndProducesNoStartedPresentation() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armAndEnter(e)
        val before = f.effects
        f.onReadStart = { e.weakIngress.guidanceGuideEnded(true, f.guidance) }
        e.weakIngress.guidanceGuideStarted(true, f.guidance)
        assertEquals(1, f.readStartCount)
        assertEquals(before, f.effects)
        assertFalse(f.realm.inspect().startObserved)
        assertNull(e.weakIngress.binding.epoch.claimDelivery())
        assertFalse(f.o.liveEventProcessingForTest())
    }

    @Test fun inheritedObserverMonitorRefusedBeforeHostAndNoRead() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armAndEnter(e)
        synchronized(f.o) { e.weakIngress.guidanceGuideStarted(true, f.guidance) }
        assertEquals(0, f.readStartCount)
        assertFalse(f.realm.inspect().startObserved)
        assertFalse(f.o.liveEventProcessingForTest())
    }

    @Test fun voiceAnswerRequiresPostQueryFreshnessAndFinishNeverReleasesLocalState() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.start(e)
        val voice = Any(); val data = Any()
        e.weakIngress.didFinishPlayVoiceGuide(true, f.guidance, voice)
        assertEquals(0, f.localRelease)
        assertTrue(e.weakIngress.shouldPlayVoiceGuide(true, f.guidance, voice, data))
        f.onEffect = { f.parent = false }
        assertFalse(e.weakIngress.shouldPlayVoiceGuide(true, f.guidance, voice, data))
        assertEquals(0, f.localRelease)
        assertTrue(e.weakIngress.detached.get())
    }

    @Test fun terminalEventEntryCounterLossNeverForwardsOrRecordsEndedHistory() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.start(e)
        val before = f.effects
        f.o.seedLiveCountersForTest(eventGeneration = Long.MAX_VALUE - 1L)
        e.weakIngress.guidanceGuideEnded(true, f.guidance)
        assertEquals(before, f.effects)
        assertFalse(f.realm.inspect().guidanceEnded)
        assertTrue(e.weakIngress.detached.get())
        assertFalse(f.o.liveEventProcessingForTest())
    }
}
