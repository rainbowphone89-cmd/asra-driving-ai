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
internal class LegacyGuidanceFakeFixture(
    val requestedOptions: ActiveGuidanceRequestedRouteOptions =
        ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0),
    val entryMode: C.Mode = C.Mode.INIT,
) {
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
    var localMatch = true
    var onLocalMatch: () -> Unit = {}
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
    var recoveryReads = 0
    var recoveryPortCreates = 0
    var initPrepares = 0
    var initCalls = 0
    var onBeforeEnter: () -> Unit = {}
    var onInit: () -> Unit = {}
    var onInitConsumed = false
    var onRecoveryRead: (E.Slot) -> Unit = {}
    var onRecoveryPortCreate: () -> Unit = {}
    var failRecoveryAt: E.Slot? = null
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
        prepared = (P.prepare(realm, entryMode, early) as P.PrepareResult.Prepared).handle
        val launched = process.beginLaunch(h, root, host, o) { exact ->
            check(exact === o)
            o.beginLaunch(goal, emptyList(), requestedOptions)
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
            return P.FinalCandidate(expected, entryMode, host, o, view, trip, guidance)
        }
        override fun matches(candidate: P.FinalCandidate): Boolean =
            sourceSlot && producer && candidate.originalHost === host &&
                candidate.originalOwner === o && candidate.rawView === view &&
                candidate.trip === trip && candidate.guidance === guidance &&
                candidate.preparation.claim === bound && candidate.mode == entryMode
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
    fun armOnly(e: I) {
        val receipt = install(e)
        assertTrue(S.arm(e, slots, receipt))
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
        configuration = ActiveGuidanceConfigurationObservation(nil(), nil(), v(requestedOptions.routePriority), v(requestedOptions.routeAvoidOptions)),
        remainDist = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.READ_ERROR),
        remainTime = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.UNSUPPORTED))
    fun loc() = ActiveGuidanceLocationObservation(true, true, true, v(10.25), v(20.75), true)

    inner class FakePort : I.OriginalAPort {
        override fun isOnOriginalLane() = onLane
        override fun readInstalledDelegateForRecovery(originalGuidance: Any,
            slot: E.Slot): I.InstalledDelegateRecoveryRead {
            if (!onLane || originalGuidance !== guidance) return I.InstalledDelegateRecoveryRead.Failed
            recoveryReads++
            onRecoveryRead(slot)
            if (failRecoveryAt == slot) return I.InstalledDelegateRecoveryRead.Failed
            return I.InstalledDelegateRecoveryRead.Value(slots.values[slot.ordinal])
        }
        override fun makeExactRecoveredCleanupPort(originalGuidance: Any, candidate: Any,
            exactBinding: LegacyGuidanceFirstStartAssociation.Binding,
            exactProxyKey: I.ProxyKey): S.SlotPort? {
            recoveryPortCreates++
            onRecoveryPortCreate()
            return if (onLane && originalGuidance === guidance &&
                candidate === slots.physicalProxy && slots.binding === exactBinding &&
                slots.proxyKey === exactProxyKey) slots else null
        }
        override fun prepareExactInit(view: Any, guidance: Any, trip: Any,
                                      options: ActiveGuidanceRequestedRouteOptions,
                                      binding: LegacyGuidanceFirstStartAssociation.Binding): I.InitPlan? {
            initPrepares++
            if (entryMode != C.Mode.INIT || view !== this@LegacyGuidanceFakeFixture.view ||
                guidance !== this@LegacyGuidanceFakeFixture.guidance ||
                trip !== this@LegacyGuidanceFakeFixture.trip ||
                options.routeConfigurationArgumentState != ActiveGuidanceReadState.SDK_NULL ||
                options.routePriority !in setOf("KNRoutePriority_Recommand", "KNRoutePriority_Time",
                    "KNRoutePriority_Distance", "KNRoutePriority_HighWay",
                    "KNRoutePriority_WideWay", "KNRoutePriority_Preferred")) return null
            val exactBinding = binding
            return object : I.InitPlan {
                override val viewIdentity = view
                override val guidanceIdentity = guidance
                override val tripIdentity = trip
                override val requestedOptions = options
                override val binding = exactBinding
                override fun enterAndInvoke(): I.InitEntryResult {
                    onBeforeEnter()
                    if (!binding.ownership.enter(binding.attempt, binding.identity))
                        return I.InitEntryResult.ENTER_REFUSED
                    try {
                        initCalls++
                        onInitConsumed = realm.inspect().phase == C.Phase.CONSUMED
                        onInit()
                    } catch (_: Exception) {
                        binding.ownership.observe(binding.attempt, binding.identity,
                            C.Event.AMBIGUOUS_THROW)
                        return I.InitEntryResult.THREW_AMBIGUOUS
                    }
                    binding.ownership.observe(binding.attempt, binding.identity,
                        C.Event.NORMAL_RETURN)
                    return I.InitEntryResult.RETURNED
                }
            }
        }
        override fun matchesLocal(host: Any, owner: ActiveGuidanceObservationState, view: Any, trip: Any,
                                  endpoint: I?, key: P.RawCaptureKey): Boolean {
            onLocalMatch()
            return localMatch && host === this@LegacyGuidanceFakeFixture.host &&
                owner === o && view === this@LegacyGuidanceFakeFixture.view &&
                trip === this@LegacyGuidanceFakeFixture.trip && key === prepared.rawCaptureKey &&
                published === endpoint
        }
        override fun launchProducerCurrent(key: P.RawCaptureKey,
                                           root: AppWideFactoryAdmission.LegacyRoot, claim: H.LaunchClaim,
                                           trip: Any, mode: C.Mode): Boolean {
            producerChecks++
            onProducerCheck()
            return producer && key === prepared.rawCaptureKey && root === this@LegacyGuidanceFakeFixture.root &&
                claim === this@LegacyGuidanceFakeFixture.claim &&
                trip === this@LegacyGuidanceFakeFixture.trip && mode == entryMode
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
        val physicalProxy: Any get() = proxy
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
    private fun denyAndSweep(endpoint: I): S.CleanupReport? {
        val method = I::class.java.getDeclaredMethod("denyPreEntryAndCleanupRecoveredSlots")
        method.isAccessible = true
        return method.invoke(endpoint) as S.CleanupReport?
    }

    private fun parkedOptions(endpoint: I): ActiveGuidanceRequestedRouteOptions? {
        val method = I::class.java.getDeclaredMethod("preEntryRequestedRouteOptions")
        method.isAccessible = true
        return method.invoke(endpoint) as ActiveGuidanceRequestedRouteOptions?
    }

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

    @Test fun parkedExactBoundaryReturnsFreshMetadataWithoutProducerScope() {
        val requested = ActiveGuidanceRequestedRouteOptions(
            "PARKED_EXACT_PRIORITY", 37, ActiveGuidanceReadState.UNSUPPORTED)
        val f = LegacyGuidanceFakeFixture(requested)
        val e = f.attached()
        f.armOnly(e)
        val cBefore = f.realm.inspect()
        val epochBefore = e.weakIngress.binding.epoch.inspect()
        val hBefore = f.h.inspect()
        val producerBefore = f.producerChecks
        val parentBefore = f.parentReads
        val first = requireNotNull(parkedOptions(e))
        val second = requireNotNull(parkedOptions(e))
        assertEquals(requested.routePriority, first.routePriority)
        assertEquals(requested.routeAvoidOptions, first.routeAvoidOptions)
        assertEquals(requested.routeConfigurationArgumentState, first.routeConfigurationArgumentState)
        assertEquals(first, second)
        assertNotSame(first, second)
        assertEquals(producerBefore, f.producerChecks)
        assertTrue(f.parentReads > parentBefore)
        assertEquals(C.Phase.PREPARED, cBefore.phase)
        assertFalse(cBefore.reuseConsumed)
        assertTrue(epochBefore.installComplete)
        assertTrue(epochBefore.armed)
        assertFalse(epochBefore.revoked)
        assertFalse(epochBefore.cleanupFailed)
        assertEquals(0, epochBefore.lossMask)
        assertEquals(E.Start.UNCLAIMED, epochBefore.start)
        assertEquals(E.Presentation.NOT_STARTED, epochBefore.presentation)
        assertTrue(f.o.isCurrentPendingLaunch(f.claim.launchGeneration, f.trip))
        assertTrue(hBefore.claimPresent)
        assertFalse(e.weakIngress.detached.get())
        assertSame(e, f.published)
        assertEquals(cBefore, f.realm.inspect())
        assertEquals(epochBefore, e.weakIngress.binding.epoch.inspect())
        assertEquals(hBefore, f.h.inspect())
    }

    @Test fun parkedBoundaryDeniesLocalPairMismatchWithoutDetach() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        f.localMatch = false
        assertNull(parkedOptions(e))
        assertSame(e, f.published)
        assertFalse(e.weakIngress.detached.get())
        assertTrue(e.weakIngress.binding.epoch.inspect().armed)
        assertFalse(f.realm.inspect().reuseConsumed)
    }

    @Test fun parkedBoundaryDeniesPublicationReplacementWithoutRetarget() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        val foreign = LegacyGuidanceFakeFixture().attached()
        f.published = foreign
        assertNull(parkedOptions(e))
        assertSame(foreign, f.published)
        assertFalse(e.weakIngress.detached.get())
    }

    @Test fun parkedBoundaryDeniesFalseParentWithoutStartOrEntry() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        val before = f.parentReads
        f.parent = false
        assertNull(parkedOptions(e))
        assertTrue(f.parentReads > before)
        assertFalse(f.realm.inspect().reuseConsumed)
        assertEquals(E.Start.UNCLAIMED, e.weakIngress.binding.epoch.inspect().start)
    }

    @Test fun parkedBoundaryDeniesThrowingParent() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        f.onParent = { throw IllegalStateException("parent failed") }
        assertNull(parkedOptions(e))
        assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
        assertEquals(E.Start.UNCLAIMED, e.weakIngress.binding.epoch.inspect().start)
    }

    @Test fun parkedBoundaryRechecksCWhenParentDisarmsAfterMetadataCopy() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        f.onParent = { assertTrue(f.realm.disarm(f.prepared.attempt)) }
        assertNull(parkedOptions(e))
        assertTrue(f.realm.inspect().preparationDisarmed)
        assertFalse(e.weakIngress.detached.get())
        assertSame(e, f.published)
    }

    @Test fun parkedBoundaryDeniesLostHostClaim() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        assertEquals(H.Result.Applied(Unit), f.process.markInactive(f.h) { })
        assertNull(parkedOptions(e))
        assertFalse(f.realm.inspect().reuseConsumed)
    }

    @Test fun parkedBoundaryDeniesLostPendingTrip() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        assertTrue(f.o.failPendingLaunch(f.claim.launchGeneration))
        assertNull(parkedOptions(e))
        assertFalse(f.o.isCurrentPendingLaunch(f.claim.launchGeneration, f.trip))
    }

    @Test fun parkedBoundaryDeniesLineageReplacement() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        assertNotNull(f.holder.admitInit())
        assertFalse(f.holder.matchesCurrent(f.lineage))
        assertNull(parkedOptions(e))
    }

    @Test fun parkedBoundaryDeniesRetiredViewTokenWithSameRawView() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        assertEquals(LegacyViewAttachmentIdentity.RetireResult.RETIRED,
            f.attachment.retireExact(f.token))
        assertNull(parkedOptions(e))
        assertSame(e, f.published)
    }

    @Test fun parkedBoundaryDeniesDetachedEndpointWithoutReacquisition() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        assertTrue(e.detach(I.DetachReason.EXPLICIT).detached)
        assertNull(parkedOptions(e))
        assertNull(f.published)
        assertTrue(e.weakIngress.detached.get())
    }

    @Test fun parkedBoundaryDeniesRevokedEpochWithoutEntry() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        assertTrue(e.weakIngress.binding.epoch.revoke())
        assertNull(parkedOptions(e))
        assertFalse(f.realm.inspect().reuseConsumed)
    }

    @Test fun parkedBoundaryDeniesExactCDisarmWhileEpochArmed() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        assertTrue(f.realm.disarm(f.prepared.attempt))
        assertTrue(e.weakIngress.binding.epoch.inspect().armed)
        assertNull(parkedOptions(e))
        assertFalse(e.weakIngress.detached.get())
    }

    @Test fun parkedBoundaryRejectsRetainedOldBindingWhenNewCPrepared() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        val old = e.weakIngress.binding
        assertTrue(f.realm.disarm(old.attempt))
        assertTrue(f.realm.cleanupSucceeded(old.attempt))
        val i = old.identity
        val newer = requireNotNull(f.realm.prepare(i.mode, i.root, i.lineage, i.host, i.view))
        assertTrue(f.realm.seal(newer, i))
        assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
        assertFalse(f.realm.inspect().preparationDisarmed)
        assertNull(parkedOptions(e))
        assertFalse(f.realm.matchesPreparedAttempt(old.attempt, i))
        assertTrue(f.realm.matchesPreparedAttempt(newer, i))
        assertSame(e, f.published)
    }

    @Test fun parkedBoundaryRefusesInheritedObserverMonitorBeforeHostOrParent() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        val beforeH = f.h.inspect()
        val parentBefore = f.parentReads
        synchronized(f.o) { assertNull(parkedOptions(e)) }
        assertEquals(beforeH, f.h.inspect())
        assertEquals(parentBefore, f.parentReads)
        assertFalse(e.weakIngress.detached.get())
    }

    @Test fun parkedBoundaryDiscardsMissingSnapshotInsideHPredicate() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        var once = false
        f.onLocalMatch = {
            if (!once) {
                once = true
                assertTrue(f.o.failPendingLaunch(f.claim.launchGeneration))
            }
        }
        assertNull(parkedOptions(e))
        assertTrue(once)
        assertTrue(f.h.inspect().claimPresent)
        assertFalse(e.weakIngress.detached.get())
    }

    @Test fun parkedBoundaryDiscardsCopyWhenParentInvalidatesPendingO() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        var parentReached = false
        f.onParent = {
            parentReached = true
            assertTrue(f.o.failPendingLaunch(f.claim.launchGeneration))
        }
        assertNull(parkedOptions(e))
        assertTrue(parentReached)
        assertFalse(f.o.isCurrentPendingLaunch(f.claim.launchGeneration, f.trip))
        assertFalse(e.weakIngress.detached.get())
    }

    @Test fun parkedBoundaryDoesNotDetachAConsumedWinner() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        assertTrue(f.realm.enter(f.prepared.attempt, e.weakIngress.binding.identity))
        val beforeEpoch = e.weakIngress.binding.epoch.inspect()
        val beforeDrop = f.dropCount
        assertNull(parkedOptions(e))
        assertEquals(C.Phase.CONSUMED, f.realm.inspect().phase)
        assertEquals(beforeEpoch, e.weakIngress.binding.epoch.inspect())
        assertEquals(beforeDrop, f.dropCount)
        assertFalse(e.weakIngress.detached.get())
        assertSame(e, f.published)
    }

    @Test fun parkedBoundaryRechecksAfterReentrantLocalMatch() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        var once = false
        f.onLocalMatch = {
            if (!once) {
                once = true
                assertTrue(f.realm.disarm(f.prepared.attempt))
            }
        }
        assertNull(parkedOptions(e))
        assertTrue(once)
        assertFalse(e.weakIngress.detached.get())
    }
    @Test fun parkedBoundaryRejectsPendingLossAtFinalLocalSeam() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        var localReads = 0
        f.onLocalMatch = {
            localReads++
            if (localReads == 4) assertTrue(f.o.failPendingLaunch(f.claim.launchGeneration))
        }
        assertNull(parkedOptions(e))
        assertEquals(4, localReads)
        assertTrue(f.h.inspect().claimPresent)
        assertFalse(e.weakIngress.detached.get())
    }


    @Test fun recoveryUnanimousSixAndOwnedCleanupKeepCPrepared() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        val installed = f.slots.physicalProxy
        assertTrue(f.slots.values.all { it === installed })
        val report = requireNotNull(denyAndSweep(e))
        assertEquals(6, f.recoveryReads)
        assertEquals(1, f.recoveryPortCreates)
        assertTrue(report.allClean)
        assertEquals(6, report.outcomes.size)
        assertTrue(f.slots.values.all { it == null })
        assertTrue(e.weakIngress.detached.get())
        assertTrue(e.weakIngress.binding.epoch.inspect().revoked)
        assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
        assertTrue(f.realm.inspect().preparationDisarmed)
        assertFalse(f.realm.inspect().reuseConsumed)
        assertNull(e.weakIngress.binding.epoch.noEntryCleanupReceipt())
        assertFalse(f.realm.enter(f.prepared.attempt, e.weakIngress.binding.identity))
    }

    @Test fun recoveryNullAtEachPositionNeverUsesPrefixForCleanup() {
        E.Slot.values().forEach { missing ->
            val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
            f.slots.values[missing.ordinal] = null
            assertNull(denyAndSweep(e))
            assertEquals(missing.ordinal + 1, f.recoveryReads)
            assertEquals(0, f.recoveryPortCreates)
            assertEquals(0, f.slots.clears)
            assertTrue(f.slots.values.withIndex().all { (index, value) ->
                if (index == missing.ordinal) value == null else value === f.slots.physicalProxy
            })
            assertTrue(e.weakIngress.detached.get())
            assertTrue(f.realm.inspect().cleanupFailed)
            assertFalse(f.realm.inspect().reuseConsumed)
        }
    }

    @Test fun recoveryForeignAtEachPositionNeverElectsMajority() {
        E.Slot.values().forEach { changed ->
            val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
            val foreign = f.slots.foreign(changed)
            assertNull(denyAndSweep(e))
            assertEquals(maxOf(2, changed.ordinal + 1), f.recoveryReads)
            assertEquals(0, f.recoveryPortCreates)
            assertEquals(0, f.slots.clears)
            assertSame(foreign, f.slots.values[changed.ordinal])
            assertTrue(f.realm.inspect().cleanupFailed)
        }
    }

    @Test fun recoveryTwoSameDomainPhysicalIdentitiesStillFails() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        f.slots.values[E.Slot.CITS.ordinal] = Any() // same fake domain, different reference
        assertNull(denyAndSweep(e))
        assertEquals(6, f.recoveryReads)
        assertEquals(0, f.recoveryPortCreates)
        assertEquals(0, f.slots.clears)
        assertTrue(f.realm.inspect().cleanupFailed)
    }

    @Test fun recoveryGetterFailureAtEachPositionStopsWithoutPrefixCleanup() {
        E.Slot.values().forEach { failed ->
            val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
            f.failRecoveryAt = failed
            assertNull(denyAndSweep(e))
            assertEquals(failed.ordinal + 1, f.recoveryReads)
            assertEquals(0, f.recoveryPortCreates)
            assertEquals(0, f.slots.clears)
            assertTrue(f.slots.values.all { it === f.slots.physicalProxy })
            assertTrue(f.realm.inspect().cleanupFailed)
        }
    }

    @Test fun recoveryCoreLossAfterGetterStopsNextGetterAndPreservesPrefix() {
        val cases = listOf<(LegacyGuidanceFakeFixture) -> Unit>(
            { f -> assertTrue(f.realm.disarm(f.prepared.attempt)) },
            { f -> assertTrue(f.o.failPendingLaunch(f.claim.launchGeneration)) },
            { f -> assertEquals(H.Result.Applied(Unit), f.process.markInactive(f.h) { }) },
            { f -> assertNotNull(f.holder.admitInit()) },
            { f -> assertEquals(LegacyViewAttachmentIdentity.RetireResult.RETIRED,
                f.attachment.retireExact(f.token)) },
            { f -> f.localMatch = false },
            { f -> f.parent = false },
        )
        cases.forEach { loss ->
            val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
            f.onRecoveryRead = { if (f.recoveryReads == 1) loss(f) }
            assertNull(denyAndSweep(e))
            assertEquals(1, f.recoveryReads)
            assertEquals(0, f.recoveryPortCreates)
            assertEquals(0, f.slots.clears)
            assertTrue(f.slots.values.all { it === f.slots.physicalProxy })
            assertFalse(f.realm.inspect().reuseConsumed)
        }
    }

    @Test fun recoveryCallbackOwnedDetachStopsWithoutReacquisition() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        f.onRecoveryRead = {
            if (f.recoveryReads == 1) e.weakIngress.guidanceGuideStarted(true, f.guidance)
        }
        assertNull(denyAndSweep(e))
        assertEquals(1, f.recoveryReads)
        assertEquals(0, f.recoveryPortCreates)
        assertEquals(0, f.slots.clears)
        assertTrue(e.weakIngress.detached.get())
        assertNull(f.published)
    }

    @Test fun recoveryConsumedWinnerDuringGetterIsNeverDetachedByBoundary() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        f.onRecoveryRead = {
            if (f.recoveryReads == 1)
                assertTrue(f.realm.enter(f.prepared.attempt, e.weakIngress.binding.identity))
        }
        assertNull(denyAndSweep(e))
        assertEquals(1, f.recoveryReads)
        assertEquals(0, f.recoveryPortCreates)
        assertEquals(0, f.slots.clears)
        assertEquals(C.Phase.CONSUMED, f.realm.inspect().phase)
        assertFalse(e.weakIngress.detached.get())
        assertFalse(e.weakIngress.binding.epoch.inspect().revoked)
        assertSame(e, f.published)
    }

    @Test fun recoveryEnterWinsAtFactoryBeforeDisarmKeepsWinner() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        f.onRecoveryPortCreate = {
            assertTrue(f.realm.enter(f.prepared.attempt, e.weakIngress.binding.identity))
        }
        assertNull(denyAndSweep(e))
        assertEquals(6, f.recoveryReads)
        assertEquals(1, f.recoveryPortCreates)
        assertEquals(C.Phase.CONSUMED, f.realm.inspect().phase)
        assertFalse(e.weakIngress.detached.get())
        assertFalse(e.weakIngress.binding.epoch.inspect().revoked)
        assertEquals(0, f.slots.clears)
        assertSame(e, f.published)
    }

    @Test fun recoveryDenialWinsBeforeLaterEnter() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        assertTrue(requireNotNull(denyAndSweep(e)).allClean)
        assertFalse(f.realm.enter(f.prepared.attempt, e.weakIngress.binding.identity))
        assertTrue(f.realm.inspect().preparationDisarmed)
        assertFalse(f.realm.inspect().reuseConsumed)
    }

    @Test fun recoveryRejectsOffLaneWithoutOwnerMutationOrPhysicalRead() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        f.onLane = false
        assertNull(denyAndSweep(e))
        assertEquals(0, f.recoveryReads)
        assertEquals(0, f.recoveryPortCreates)
        assertEquals(0, f.slots.clears)
        assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
        assertFalse(f.realm.inspect().preparationDisarmed)
        assertFalse(e.weakIngress.detached.get())
    }

    @Test fun recoveryRejectsInheritedObserverMonitorBeforeHOrSlots() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        val before = f.h.inspect()
        synchronized(f.o) { assertNull(denyAndSweep(e)) }
        assertEquals(before, f.h.inspect())
        assertEquals(0, f.recoveryReads)
        assertFalse(f.realm.inspect().preparationDisarmed)
        assertFalse(e.weakIngress.detached.get())
    }

    @Test fun recoveryCannotReopenAlreadyLostCapsule() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        e.detach(I.DetachReason.EXPLICIT)
        assertNull(denyAndSweep(e))
        assertEquals(0, f.recoveryReads)
        assertEquals(0, f.recoveryPortCreates)
        assertEquals(0, f.slots.clears)
        assertTrue(f.slots.values.all { it === f.slots.physicalProxy })
    }

    @Test fun recoveryPreservesForeignReplacementDuringCleanupAndLatchesDebt() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        var foreign: Any? = null
        f.slots.onRead = { slot ->
            if (slot == E.Slot.ROUTE && f.slots.cleanupReads[slot.ordinal] == 1)
                foreign = f.slots.foreign(slot)
        }
        val report = requireNotNull(denyAndSweep(e))
        assertFalse(report.allClean)
        assertEquals(6, report.outcomes.size)
        assertSame(foreign, f.slots.values[E.Slot.ROUTE.ordinal])
        assertEquals(0, f.slots.clearsBySlot[E.Slot.ROUTE.ordinal])
        assertTrue(f.slots.values.filterIndexed { index, _ -> index != E.Slot.ROUTE.ordinal }
            .all { it == null })
        assertTrue(f.realm.inspect().cleanupFailed)
    }

    @Test fun recoveryCleanupGetterThrowSweepsOtherSlotsAndKeepsDebt() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        f.slots.onRead = { slot ->
            if (slot == E.Slot.LOCATION && f.slots.cleanupReads[slot.ordinal] == 1)
                throw IllegalStateException("cleanup getter")
        }
        val report = requireNotNull(denyAndSweep(e))
        assertFalse(report.allClean)
        assertEquals(6, report.outcomes.size)
        assertSame(f.slots.physicalProxy, f.slots.values[E.Slot.LOCATION.ordinal])
        assertNull(f.slots.values[E.Slot.STATE.ordinal])
        assertNull(f.slots.values[E.Slot.CITS.ordinal])
        assertTrue(f.realm.inspect().cleanupFailed)
    }

    @Test fun recoveryCleanupClearThrowSweepsOtherSlotsAndKeepsDebt() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armOnly(e)
        f.slots.onClear = { slot ->
            if (slot == E.Slot.SAFETY) throw IllegalStateException("cleanup clear")
        }
        val report = requireNotNull(denyAndSweep(e))
        assertFalse(report.allClean)
        assertEquals(6, report.outcomes.size)
        assertSame(f.slots.physicalProxy, f.slots.values[E.Slot.SAFETY.ordinal])
        assertNull(f.slots.values[E.Slot.CITS.ordinal])
        assertEquals(C.Phase.PREPARED, f.realm.inspect().phase)
        assertTrue(f.realm.inspect().cleanupFailed)
    }

    @Test fun recoveryOwnsNoDurableProxyOrGuidanceCache() {
        val fields = I::class.java.declaredFields.map { it.type.name }
        assertTrue(fields.none { it.contains("KNGuidance") ||
            it.contains("LegacyGuidanceDelegateProxy") ||
            it.contains("LegacyGuidanceSdkSlotPort") })
        assertTrue(I.WeakIngress::class.java.declaredFields.none {
            it.type.name.contains("LegacyGuidanceDelegateProxy") })
    }
}

/** D267 dormant entry exercises the existing fake FIRST chain without running vendor code. */
class LegacyGuidanceInitEntryTest {
    private fun ready(options: ActiveGuidanceRequestedRouteOptions =
        ActiveGuidanceRequestedRouteOptions("KNRoutePriority_Recommand", 7),
        mode: C.Mode = C.Mode.INIT): Pair<LegacyGuidanceFakeFixture, I> {
        val f = LegacyGuidanceFakeFixture(options, mode)
        val e = f.attached()
        f.armOnly(e)
        return f to e
    }

    @Test fun exactInitEntersOnceAndNormalReturnDoesNotClaimStart() {
        val (f, e) = ready()
        assertEquals(I.InitEntryResult.RETURNED, e.enterInit())
        assertEquals(1, f.initCalls)
        assertTrue(f.onInitConsumed)
        assertEquals(C.Phase.CONSUMED, f.realm.inspect().phase)
        assertTrue(f.realm.inspect().normalReturn)
        assertFalse(f.realm.inspect().startObserved)
        assertEquals(I.InitEntryResult.PRE_ENTRY_DENIED, e.enterInit())
        assertEquals(1, f.initCalls)
        assertEquals(0, f.slots.clears)
    }

    @Test fun everyCanonicalNameAdmitsExactRecipe() {
        for (name in listOf("KNRoutePriority_Recommand", "KNRoutePriority_Time",
            "KNRoutePriority_Distance", "KNRoutePriority_HighWay",
            "KNRoutePriority_WideWay", "KNRoutePriority_Preferred")) {
            val (f, e) = ready(ActiveGuidanceRequestedRouteOptions(name, 13))
            assertEquals(name, I.InitEntryResult.RETURNED, e.enterInit())
            assertEquals(1, f.initCalls)
        }
    }

    @Test fun unknownNamesAndConfigurationStatesDenyWithoutVendor() {
        for (name in listOf("RECOMMEND", "knroutepriority_time", " KNRoutePriority_Time",
            "KNRoutePriority_Time ")) {
            val (f, e) = ready(ActiveGuidanceRequestedRouteOptions(name, 0))
            assertEquals(I.InitEntryResult.PRE_ENTRY_DENIED, e.enterInit())
            assertEquals(0, f.initCalls)
            assertFalse(f.realm.inspect().reuseConsumed)
        }
        for (state in listOf(ActiveGuidanceReadState.VALUE,
            ActiveGuidanceReadState.READ_ERROR, ActiveGuidanceReadState.UNSUPPORTED)) {
            val (f, e) = ready(ActiveGuidanceRequestedRouteOptions(
                "KNRoutePriority_Recommand", 0, state))
            assertEquals(I.InitEntryResult.PRE_ENTRY_DENIED, e.enterInit())
            assertEquals(0, f.initCalls)
            assertFalse(f.realm.inspect().reuseConsumed)
        }
    }

    @Test fun staleAndNonUnanimousSlotsDenyBeforeEnter() {
        val stale = ready()
        stale.first.parent = false
        assertEquals(I.InitEntryResult.PRE_ENTRY_DENIED, stale.second.enterInit())
        assertEquals(0, stale.first.initCalls)
        val slots = ready()
        slots.first.slots.foreign(E.Slot.VOICE)
        assertEquals(I.InitEntryResult.PRE_ENTRY_DENIED, slots.second.enterInit())
        assertEquals(0, slots.first.initCalls)
        assertFalse(slots.first.realm.inspect().reuseConsumed)
    }

    @Test fun enterRefusalPreservesConsumedOrDisarmedWinnerWithoutVendor() {
        val (f, e) = ready()
        f.onBeforeEnter = { f.realm.disarm(f.prepared.attempt) }
        assertEquals(I.InitEntryResult.ENTER_REFUSED, e.enterInit())
        assertEquals(0, f.initCalls)
        assertTrue(f.realm.inspect().preparationDisarmed)
        assertEquals(0, f.slots.clears)
    }

    @Test fun synchronousStartAndLaterDuplicateUseExistingHistory() {
        val (f, e) = ready()
        f.onInit = { e.weakIngress.guidanceGuideStarted(true, f.guidance) }
        assertEquals(I.InitEntryResult.RETURNED, e.enterInit())
        assertTrue(f.realm.inspect().startObserved)
        assertEquals(E.Start.COMMITTED, e.weakIngress.binding.epoch.inspect().start)
        val reads = f.readStartCount
        e.weakIngress.guidanceGuideStarted(true, f.guidance)
        assertEquals(reads, f.readStartCount)
        assertEquals(1, f.initCalls)
    }

    @Test fun throwBeforeAndAfterSynchronousStartNeverRollsBackOrRetries() {
        val before = ready()
        before.first.onInit = { throw IllegalStateException("before START") }
        assertEquals(I.InitEntryResult.THREW_AMBIGUOUS, before.second.enterInit())
        assertTrue(before.first.realm.inspect().ambiguousThrow)
        assertFalse(before.first.realm.inspect().startObserved)
        before.second.weakIngress.guidanceGuideStarted(true, before.first.guidance)
        assertTrue(before.first.realm.inspect().startObserved)
        assertEquals(1, before.first.initCalls)

        val after = ready()
        after.first.onInit = {
            after.second.weakIngress.guidanceGuideStarted(true, after.first.guidance)
            throw IllegalStateException("after START")
        }
        assertEquals(I.InitEntryResult.THREW_AMBIGUOUS, after.second.enterInit())
        assertTrue(after.first.realm.inspect().ambiguousThrow)
        assertTrue(after.first.realm.inspect().startObserved)
        assertEquals(E.Start.COMMITTED, after.second.weakIngress.binding.epoch.inspect().start)
        assertEquals(1, after.first.initCalls)
        assertEquals(0, after.first.slots.clears)
    }

    @Test fun laterStartAfterReturnAndBlockedNewMode() {
        val (f, e) = ready()
        assertEquals(I.InitEntryResult.RETURNED, e.enterInit())
        e.weakIngress.guidanceGuideStarted(true, f.guidance)
        assertTrue(f.realm.inspect().startObserved)
        val (newFixture, newEndpoint) = ready(mode = C.Mode.NEW_DESTINATION)
        assertEquals(I.InitEntryResult.PRE_ENTRY_DENIED, newEndpoint.enterInit())
        assertEquals(0, newFixture.initCalls)
        assertFalse(newFixture.realm.inspect().reuseConsumed)
    }
    @Test fun firstFreshnessLossAndPostEntryHostLossNeverReopenC() {
        val (f, e) = ready()
        f.onInit = {
            f.onReadStart = { f.parent = false }
            e.weakIngress.guidanceGuideStarted(true, f.guidance)
        }
        assertEquals(I.InitEntryResult.RETURNED, e.enterInit())
        assertFalse(f.realm.inspect().startObserved)
        assertEquals(C.Phase.CONSUMED, f.realm.inspect().phase)
        assertEquals(1, f.initCalls)
        assertEquals(I.InitEntryResult.PRE_ENTRY_DENIED, e.enterInit())

        val later = ready()
        assertEquals(I.InitEntryResult.RETURNED, later.second.enterInit())
        later.second.detach(I.DetachReason.HOST)
        assertEquals(C.Phase.CONSUMED, later.first.realm.inspect().phase)
        assertTrue(later.first.realm.inspect().hostLost)
        later.second.weakIngress.guidanceGuideStarted(true, later.first.guidance)
        assertFalse(later.first.realm.inspect().startObserved)
    }

    @Test fun reentrantStartInsideVendorCallbackClaimsOneHistory() {
        val (f, e) = ready()
        f.onReadStart = { e.weakIngress.guidanceGuideStarted(true, f.guidance) }
        f.onInit = { e.weakIngress.guidanceGuideStarted(true, f.guidance) }
        assertEquals(I.InitEntryResult.RETURNED, e.enterInit())
        assertEquals(1, f.readStartCount)
        assertEquals(E.Start.COMMITTED, e.weakIngress.binding.epoch.inspect().start)
        assertEquals(1, f.initCalls)
    }

}
