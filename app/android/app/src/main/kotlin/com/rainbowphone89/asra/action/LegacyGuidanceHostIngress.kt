package com.rainbowphone89.asra.action

import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/** SDK-free original-A boundary. Only the trusted original owner supplies the source and port. */
internal class LegacyGuidanceHostIngress private constructor(
    private val evidence: LegacyGuidancePreparedEvidence.AssembledEvidence,
    raw: RawCapsule,
) {
    private val capsule = AtomicReference<RawCapsule?>(raw)
    val weakIngress = WeakIngress(evidence.binding, this)

    enum class DetachReason { HOST, LINEAGE, VIEW, CLAIM, OBSERVATION, EXPLICIT, PRE_ENTRY_FAILURE }
    data class DetachReport(val detached: Boolean, val reason: DetachReason)
    enum class RouteKind(val reason: String, val present: Boolean) {
        CHECKING("ROUTE_CHECK_BEGIN", true), UNCHANGED("ROUTE_CHECK_UNCHANGED", true),
        ERROR("ROUTE_CHECK_ERROR", true), OUT_OF_ROUTE("OUT_OF_ROUTE", true),
        CHANGED("ROUTE_CHANGED", true), INDOOR("INDOOR_ROUTE_UPDATED", false),
        ROUTES("ROUTES_UPDATED", false),
    }

    class ProxyKey private constructor(val binding: LegacyGuidanceFirstStartAssociation.Binding) {
        companion object { internal fun issue(binding: LegacyGuidanceFirstStartAssociation.Binding) = ProxyKey(binding) }
    }

    /** A physical getter may successfully return null; failure grants no slot evidence. */
    sealed class InstalledDelegateRecoveryRead private constructor() {
        class Value(val value: Any?) : InstalledDelegateRecoveryRead()
        object Failed : InstalledDelegateRecoveryRead()
    }

    /** Diagnostic only: no retry, cleanup, or active-navigation authority. */
    enum class InitEntryResult { PRE_ENTRY_DENIED, ENTER_REFUSED, RETURNED, THREW_AMBIGUOUS, INVARIANT_OBSERVATION_REJECTED }

    /** Invocation-local typed INIT recipe. Production implements this with a fixed vendor expression. */
    interface InitPlan {
        val viewIdentity: Any
        val guidanceIdentity: Any
        val tripIdentity: Any
        val requestedOptions: ActiveGuidanceRequestedRouteOptions
        val binding: LegacyGuidanceFirstStartAssociation.Binding
        fun enterAndInvoke(): InitEntryResult
    }

    /** Only original-A field operations and explicitly named, synchronous effects. */
    interface OriginalAPort {
        fun isOnOriginalLane(): Boolean
        fun readInstalledDelegateForRecovery(originalGuidance: Any,
            slot: LegacyGuidanceDelegateEpoch.Slot): InstalledDelegateRecoveryRead
        fun makeExactRecoveredCleanupPort(originalGuidance: Any, candidate: Any,
            exactBinding: LegacyGuidanceFirstStartAssociation.Binding,
            exactProxyKey: ProxyKey): LegacyGuidanceDelegateSlots.SlotPort?
        fun prepareExactInit(view: Any, guidance: Any, trip: Any,
            options: ActiveGuidanceRequestedRouteOptions,
            binding: LegacyGuidanceFirstStartAssociation.Binding): InitPlan?
        fun matchesLocal(host: Any, owner: ActiveGuidanceObservationState, view: Any, trip: Any,
                         endpoint: LegacyGuidanceHostIngress?, key: LegacyGuidancePreparedEvidence.RawCaptureKey): Boolean
        fun launchProducerCurrent(key: LegacyGuidancePreparedEvidence.RawCaptureKey,
                                  root: AppWideFactoryAdmission.LegacyRoot,
                                  claim: LegacyHostGeneration.LaunchClaim, trip: Any,
                                  mode: LegacyGuidanceOwnership.Mode): Boolean
        fun parentMatches(view: Any): Boolean
        fun publishExact(endpoint: LegacyGuidanceHostIngress, key: LegacyGuidancePreparedEvidence.RawCaptureKey): Boolean
        fun dropExact(endpoint: LegacyGuidanceHostIngress): Boolean
        fun readStart(g: Any, checkpoint: Checkpoint): ActiveGuidanceSdkObservation?
        fun readLocation(payload: Any, checkpoint: Checkpoint): ActiveGuidanceLocationObservation?
        fun presentStarted(checkpoint: Checkpoint)
        fun presentRoute(kind: RouteKind, error: Any?, checkpoint: Checkpoint)
        fun presentEnded(checkpoint: Checkpoint)
        fun beforeVoiceWill(checkpoint: Checkpoint)
        fun forwardGuidanceGuideStarted(g: Any, checkpoint: Checkpoint)
        fun forwardGuidanceCheckingRouteChange(g: Any, checkpoint: Checkpoint)
        fun forwardGuidanceRouteUnchanged(g: Any, checkpoint: Checkpoint)
        fun forwardGuidanceRouteUnchangedWithError(g: Any, error: Any, checkpoint: Checkpoint)
        fun forwardGuidanceOutOfRoute(g: Any, checkpoint: Checkpoint)
        fun forwardGuidanceRouteChanged(g: Any, fromRoute: Any, fromLocation: Any,
                                        toRoute: Any, toLocation: Any, changeReason: Any, checkpoint: Checkpoint)
        fun forwardGuidanceDidUpdateIndoorRoute(g: Any, route: Any?, checkpoint: Checkpoint)
        fun forwardGuidanceDidUpdateRoutes(g: Any, routes: Any, multiRouteInfo: Any?, checkpoint: Checkpoint)
        fun forwardGuidanceDidUpdateLocation(g: Any, locationGuide: Any, checkpoint: Checkpoint)
        fun forwardGuidanceDidUpdateRouteGuide(g: Any, routeGuide: Any, checkpoint: Checkpoint)
        fun forwardGuidanceDidUpdateSafetyGuide(g: Any, safetyGuide: Any?, checkpoint: Checkpoint)
        fun forwardGuidanceDidUpdateAroundSafeties(g: Any, safeties: Any?, checkpoint: Checkpoint)
        fun forwardDidUpdateCitsGuide(g: Any, citsGuide: Any, checkpoint: Checkpoint)
        fun forwardGuidanceGuideEnded(g: Any, checkpoint: Checkpoint)
        fun queryVoice(g: Any, voiceGuide: Any, newData: Any, checkpoint: Checkpoint): Boolean
        fun forwardWillPlayVoiceGuide(g: Any, voiceGuide: Any, checkpoint: Checkpoint)
        fun forwardDidFinishPlayVoiceGuide(g: Any, voiceGuide: Any, checkpoint: Checkpoint)
    }

    private class RawCapsule(val host: Any, val owner: ActiveGuidanceObservationState,
                             val view: Any, val trip: Any, val guidance: Any, val port: OriginalAPort)

    sealed class ComposeResult private constructor() {
        class Attached(val endpoint: LegacyGuidanceHostIngress): ComposeResult()
        object Refused: ComposeResult()
        object FailedPreSeal: ComposeResult()
        class SealedNeedsCleanup(val binding: LegacyGuidanceFirstStartAssociation.Binding): ComposeResult()
    }

    companion object {
        fun compose(handle: LegacyGuidancePreparedEvidence,
                    claim: LegacyGuidancePreparedEvidence.AssemblyClaim,
                    source: LegacyGuidancePreparedEvidence.AssemblySource,
                    port: OriginalAPort): ComposeResult {
            var candidate: LegacyGuidancePreparedEvidence.FinalCandidate? = null
            var consumed = false
            val wrapped = object : LegacyGuidancePreparedEvidence.AssemblySource {
                override fun capture(expected: LegacyGuidancePreparedEvidence.PreparationView,
                                     bound: LegacyGuidancePreparedEvidence.ClaimBinding,
                                     assemblyClaim: LegacyGuidancePreparedEvidence.AssemblyClaim):
                    LegacyGuidancePreparedEvidence.FinalCandidate? {
                    if (candidate != null) return null
                    return source.capture(expected, bound, assemblyClaim)?.also { candidate = it }
                }
                override fun matches(value: LegacyGuidancePreparedEvidence.FinalCandidate): Boolean =
                    value === candidate && source.matches(value)
                override fun consumeCapture(value: LegacyGuidancePreparedEvidence.FinalCandidate): Boolean {
                    if (value !== candidate || consumed) return false
                    return source.consumeCapture(value).also { if (it) consumed = true }
                }
            }
            if (!port.isOnOriginalLane()) return ComposeResult.Refused
            val assembly = handle.assemble(claim, wrapped)
            when (assembly) {
                LegacyGuidancePreparedEvidence.AssemblyResult.Refused -> return ComposeResult.Refused
                LegacyGuidancePreparedEvidence.AssemblyResult.FailedPreSeal -> return ComposeResult.FailedPreSeal
                is LegacyGuidancePreparedEvidence.AssemblyResult.SealedNeedsCleanup ->
                    return ComposeResult.SealedNeedsCleanup(assembly.binding)
                is LegacyGuidancePreparedEvidence.AssemblyResult.Transferred -> {
                    val result = assembly.evidence
                    val raw = candidate
                    val binding = result.binding
                    var endpoint: LegacyGuidanceHostIngress? = null
                    try {
                        if (!consumed || raw == null || !reconciles(handle, raw, result))
                            return failed(binding, handle)
                        val cap = RawCapsule(raw.originalHost, raw.originalOwner, raw.rawView,
                            raw.trip, raw.guidance, port)
                        val made = LegacyGuidanceHostIngress(result, cap)
                        endpoint = made
                        if (!made.fresh(cap, Phase.INSTALL, null, false) ||
                            !port.publishExact(made, result.rawCaptureKey) ||
                            !made.fresh(cap, Phase.INSTALL, null, true))
                            return failed(binding, handle, made)
                        return ComposeResult.Attached(made)
                    } catch (failure: Throwable) {
                        failed(binding, handle, endpoint)
                        if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                        return ComposeResult.SealedNeedsCleanup(binding)
                    }
                }
            }
        }

        private fun reconciles(h: LegacyGuidancePreparedEvidence,
                               c: LegacyGuidancePreparedEvidence.FinalCandidate,
                               e: LegacyGuidancePreparedEvidence.AssembledEvidence): Boolean {
            val p = c.preparation; val early = h.early; val b = e.binding
            val i = b.identity
            return p.ownership === h.ownership && p.attempt === h.attempt &&
                p.mode == h.mode && c.mode == h.mode && e.mode == h.mode &&
                p.rawCaptureKey === h.rawCaptureKey && e.rawCaptureKey === h.rawCaptureKey &&
                p.claim === e.claim && e.claim.claim === p.claim.claim &&
                p.early.root === early.root && p.early.process === early.process &&
                p.early.generation === early.generation && p.early.holder === early.holder &&
                p.early.lineage === early.lineage && p.early.viewIdentity === early.viewIdentity &&
                p.early.viewToken === early.viewToken && e.early === early &&
                b.ownership === h.ownership && b.attempt === h.attempt &&
                i.mode == h.mode && i.root === h.rootMarker &&
                i.claim === e.claim.claimMarker && i.lineage === h.lineageMarker &&
                i.host === h.hostMarker && i.view === h.viewMarker &&
                i.guidance.belongsTo(h.ownership, LegacyGuidanceOwnership.Role.GUIDANCE) &&
                i.trip.belongsTo(h.ownership, LegacyGuidanceOwnership.Role.TRIP) &&
                i.delegateEpoch.belongsTo(h.ownership, LegacyGuidanceOwnership.Role.DELEGATE_EPOCH)
        }

        private fun failed(binding: LegacyGuidanceFirstStartAssociation.Binding,
                           handle: LegacyGuidancePreparedEvidence,
                           endpoint: LegacyGuidanceHostIngress? = null): ComposeResult.SealedNeedsCleanup {
            endpoint?.detach(DetachReason.PRE_ENTRY_FAILURE)
            binding.epoch.revoke()
            handle.ownership.disarm(handle.attempt)
            return ComposeResult.SealedNeedsCleanup(binding)
        }
    }

    private enum class Phase { INSTALL, ARM, FIRST, DELIVERY, TERMINAL }

    /** One invocation only; the port must bracket every individual external seam with valid(). */
    inner class Checkpoint internal constructor(private val stamp: Any,
                                               private val phaseCode: Int,
                                               private val delivery: LegacyGuidanceDelegateEpoch.DeliveryClaim?,
                                               private val end: LegacyGuidanceDelegateEpoch.EndClaim?) {
        private var closed = false
        fun valid(): Boolean {
            val exact = stamp as? RawCapsule ?: return false
            val phase = Phase.values().getOrNull(phaseCode) ?: return false
            return !closed && full(exact, phase, delivery, end)
        }
        internal fun close() { closed = true }
    }

    private fun basic(c: RawCapsule, phase: Phase,
                      delivery: LegacyGuidanceDelegateEpoch.DeliveryClaim?,
                      end: LegacyGuidanceDelegateEpoch.EndClaim?, published: Boolean): Boolean {
        val b = evidence.binding; val e = b.epoch; val early = evidence.early
        if (capsule.get() !== c || weakIngress.detached.get() ||
            !c.port.isOnOriginalLane() || Thread.holdsLock(c.owner)) return false
        val local = try { c.port.matchesLocal(c.host, c.owner, c.view, c.trip,
            if (published) this else null, evidence.rawCaptureKey) } catch (_: Exception) { false }
        if (!local || capsule.get() !== c) return false
        val d = e.inspect()
        if (d.revoked || d.cleanupFailed || d.lossMask != 0 ||
            (phase == Phase.INSTALL && (d.installComplete || d.armed || d.start != LegacyGuidanceDelegateEpoch.Start.UNCLAIMED)) ||
            (phase == Phase.ARM && (!d.installComplete || d.armed || d.start != LegacyGuidanceDelegateEpoch.Start.UNCLAIMED)) ||
            (phase == Phase.FIRST && (!d.installComplete || !d.armed ||
                d.start != LegacyGuidanceDelegateEpoch.Start.IN_PROGRESS ||
                d.presentation == LegacyGuidanceDelegateEpoch.Presentation.ENDED)) ||
            (phase == Phase.DELIVERY && (delivery == null || !e.deliveryStillCurrent(delivery))) ||
            (phase == Phase.TERMINAL && (end == null || !e.endEffectsStillCurrent(end)))) return false
        if (phase != Phase.INSTALL && phase != Phase.ARM &&
            !b.ownership.matchesConsumedAttempt(b.attempt, b.identity)) return false
        val hostCurrent = early.process.effectAtDelivery(early.generation, evidence.claim.claim,
            early.root, c.host, c.owner) == LegacyHostGeneration.Effect.CURRENT
        val lineageCurrent = early.holder.matchesCurrent(early.lineage)
        if (!hostCurrent || !lineageCurrent ||
            !early.viewIdentity.matchesCurrent(early.viewToken, early.generation, early.lineage)) return false
        if (phase == Phase.INSTALL || phase == Phase.ARM || phase == Phase.FIRST || phase == Phase.DELIVERY) {
            val h = early.process.checkBoundTrip(early.generation, evidence.claim.claim,
                early.root, c.host, c.owner) { exact, n ->
                exact === c.owner && if (phase == Phase.INSTALL || phase == Phase.ARM || phase == Phase.FIRST)
                    c.owner.isCurrentPendingLaunch(n, c.trip)
                else c.owner.matchesCurrentBoundLaunch(n, c.trip)
            }
            // FIRST transitions from pending to BOUND inside F; readAppFreshness is only
            // invoked before association, never after H.bind.
            if (h != LegacyHostGeneration.Result.Applied(true)) return false
        }
        if (phase == Phase.DELIVERY && b.ownership.classifyDelivery(b.attempt, b.identity,
                hostCurrent, hostCurrent, lineageCurrent) != LegacyGuidanceOwnership.Delivery.EXACT_CURRENT_INTERVAL)
            return false
        return capsule.get() === c && !weakIngress.detached.get() &&
            try { c.port.matchesLocal(c.host, c.owner, c.view, c.trip,
                if (published) this else null, evidence.rawCaptureKey) } catch (_: Exception) { false }
    }

    /** Parked exact facts only; no external port operation or state transition. */
    private fun preEntryCoreFacts(c: RawCapsule): Boolean {
        val b = evidence.binding
        val d = b.epoch.inspect()
        val early = evidence.early
        return capsule.get() === c && !weakIngress.detached.get() &&
            !Thread.holdsLock(c.owner) &&
            (try { c.port.isOnOriginalLane() } catch (_: Exception) { false }) &&
            b.ownership.matchesPreparedAttempt(b.attempt, b.identity) &&
            d.installComplete && d.armed && !d.revoked && !d.cleanupFailed &&
            d.lossMask == 0 && d.start == LegacyGuidanceDelegateEpoch.Start.UNCLAIMED &&
            d.presentation == LegacyGuidanceDelegateEpoch.Presentation.NOT_STARTED &&
            early.process.effectAtDelivery(early.generation, evidence.claim.claim,
                early.root, c.host, c.owner) == LegacyHostGeneration.Effect.CURRENT &&
            early.holder.matchesCurrent(early.lineage) &&
            early.viewIdentity.matchesCurrent(early.viewToken, early.generation, early.lineage) &&
            capsule.get() === c && !weakIngress.detached.get()
    }

    /** The already-published original pair is checked between two complete private reads. */
    private fun preEntryCoreCurrent(c: RawCapsule): Boolean =
        preEntryCoreFacts(c) &&
            (try { c.port.matchesLocal(c.host, c.owner, c.view, c.trip,
                this, evidence.rawCaptureKey) } catch (_: Exception) { false }) &&
            preEntryCoreFacts(c)

    private fun preEntryPendingCurrent(c: RawCapsule): Boolean {
        val early = evidence.early
        return early.process.checkBoundTrip(early.generation, evidence.claim.claim,
            early.root, c.host, c.owner) { exact, n ->
            exact === c.owner && c.owner.isCurrentPendingLaunch(n, c.trip)
        } == LegacyHostGeneration.Result.Applied(true)
    }

    /**
     * Returned requested options are detached metadata only. Momentary raw freshness expires
     * on return; future entry must revalidate in its own synchronous operation.
     */
    private fun preEntryRequestedRouteOptions(): ActiveGuidanceRequestedRouteOptions? {
        val c = capsule.get() ?: return null
        if (!preEntryCoreCurrent(c)) return null
        val early = evidence.early
        var options: ActiveGuidanceRequestedRouteOptions? = null
        val captured = early.process.checkBoundTrip(early.generation, evidence.claim.claim,
            early.root, c.host, c.owner) { exact, n ->
            if (exact !== c.owner) false
            else {
                options = c.owner.exactPendingRequestedRouteOptions(n, c.trip)
                options != null
            }
        }
        if (captured != LegacyHostGeneration.Result.Applied(true) || options == null) return null
        if (!preEntryCoreCurrent(c)) return null
        val parent = try { c.port.parentMatches(c.view) } catch (_: Exception) { false }
        if (!parent || !preEntryCoreCurrent(c)) return null
        if (!preEntryPendingCurrent(c) || !preEntryCoreCurrent(c)) return null
        // The final local port seam can itself reenter O; close it with a final exact H→O read.
        return if (preEntryPendingCurrent(c)) options else null
    }

    /** Exact parked observation for a physical recovery seam; no options copy or receipt. */
    private fun preEntryRecoveryFresh(c: RawCapsule): Boolean {
        if (!preEntryCoreCurrent(c) || !preEntryPendingCurrent(c) ||
            !preEntryCoreCurrent(c)) return false
        val parent = try { c.port.parentMatches(c.view) } catch (_: Exception) { false }
        return parent && preEntryCoreCurrent(c) && preEntryPendingCurrent(c) &&
            preEntryCoreCurrent(c) && preEntryPendingCurrent(c)
    }

    /** Returns only an invocation-local cleanup port assembled from actual six physical values. */
    private fun recoverExactInstalledCleanupPort(c: RawCapsule):
        LegacyGuidanceDelegateSlots.SlotPort? {
        var candidate: Any? = null
        for (slot in LegacyGuidanceDelegateEpoch.Slot.values()) {
            if (!preEntryRecoveryFresh(c)) return null
            val read = try { c.port.readInstalledDelegateForRecovery(c.guidance, slot) }
                catch (_: Exception) { InstalledDelegateRecoveryRead.Failed }
            if (!preEntryRecoveryFresh(c)) return null
            val value = (read as? InstalledDelegateRecoveryRead.Value)?.value ?: return null
            if (candidate == null) candidate = value
            else if (value !== candidate) return null
        }
        val same = candidate ?: return null
        if (!preEntryRecoveryFresh(c)) return null
        val b = evidence.binding
        val port = try { c.port.makeExactRecoveredCleanupPort(c.guidance, same, b,
            weakIngress.proxyKey) } catch (_: Exception) { null }
        if (!preEntryRecoveryFresh(c) || port == null ||
            port.binding !== b || port.proxyKey !== weakIngress.proxyKey ||
            port.proxyKey.binding !== b ||
            !(try { port.matchesOriginal(c.guidance) } catch (_: Exception) { false })) return null
        return if (preEntryRecoveryFresh(c)) port else null
    }

    /**
     * Dormant same-stack no-entry owner. A null report means no complete sweep was proven.
     * No production caller until the later entry boundary is reviewed.
     */
    private fun denyPreEntryAndCleanupRecoveredSlots():
        LegacyGuidanceDelegateSlots.CleanupReport? {
        val c = capsule.get() ?: return null
        if (Thread.holdsLock(c.owner) ||
            !(try { c.port.isOnOriginalLane() } catch (_: Exception) { false })) return null
        val b = evidence.binding
        val recovered = recoverExactInstalledCleanupPort(c)
        if (!b.ownership.disarm(b.attempt)) return null
        // No SDK/port seam between the exact no-entry linearization and detachment.
        detach(DetachReason.PRE_ENTRY_FAILURE)
        if (recovered == null || !b.epoch.inspect().revoked) {
            b.ownership.cleanupFailed(b.attempt)
            return null
        }
        val report = LegacyGuidanceDelegateSlots.cleanup(b, recovered)
        if (!report.allClean) b.ownership.cleanupFailed(b.attempt)
        return report
    }

    /**
     * Dormant INIT-only entry. All external preparation and six physical reads precede the
     * fixed typed plan's enter-and-call operation. A failed enter preserves its winner.
     */
    fun enterInit(): InitEntryResult {
        val c = capsule.get() ?: return InitEntryResult.PRE_ENTRY_DENIED
        fun deny(): InitEntryResult {
            denyPreEntryAndCleanupRecoveredSlots()
            return InitEntryResult.PRE_ENTRY_DENIED
        }
        if (evidence.mode != LegacyGuidanceOwnership.Mode.INIT ||
            !preEntryCoreCurrent(c) || !preEntryPendingCurrent(c)) return deny()
        val options = preEntryRequestedRouteOptions() ?: return deny()
        if (options.routeConfigurationArgumentState != ActiveGuidanceReadState.SDK_NULL)
            return deny()
        val binding = evidence.binding
        val plan = try {
            c.port.prepareExactInit(c.view, c.guidance, c.trip, options, binding)
        } catch (_: Exception) { null } ?: return deny()
        val ready = try {
            plan.viewIdentity === c.view && plan.guidanceIdentity === c.guidance &&
                plan.tripIdentity === c.trip && plan.requestedOptions === options &&
                plan.binding === binding &&
                recoverExactInstalledCleanupPort(c) != null &&
                preEntryRecoveryFresh(c) && preEntryCoreCurrent(c) &&
                preEntryPendingCurrent(c) && preEntryCoreCurrent(c)
        } catch (_: Exception) { false }
        if (!ready) return deny()
        return plan.enterAndInvoke()
    }

    private fun full(c: RawCapsule, phase: Phase,
                     delivery: LegacyGuidanceDelegateEpoch.DeliveryClaim?,
                     end: LegacyGuidanceDelegateEpoch.EndClaim?): Boolean =
        basic(c, phase, delivery, end, true) &&
            (try { c.port.parentMatches(c.view) } catch (_: Exception) { false }) &&
            basic(c, phase, delivery, end, true)

    private fun producerCurrent(c: RawCapsule): Boolean = try {
        c.port.launchProducerCurrent(evidence.rawCaptureKey, evidence.early.root,
            evidence.claim.claim, c.trip, evidence.mode)
    } catch (_: Exception) { false }

    private fun fresh(c: RawCapsule, phase: Phase,
                      delivery: LegacyGuidanceDelegateEpoch.DeliveryClaim?,
                      published: Boolean): Boolean =
        basic(c, phase, delivery, null, published) &&
            ((phase != Phase.INSTALL && phase != Phase.ARM) || producerCurrent(c)) &&
            basic(c, phase, delivery, null, published) &&
            (try { c.port.parentMatches(c.view) } catch (_: Exception) { false }) &&
            ((phase != Phase.INSTALL && phase != Phase.ARM) || producerCurrent(c)) &&
            basic(c, phase, delivery, null, published)

    internal fun installFresh(port: LegacyGuidanceDelegateSlots.SlotPort): Boolean {
        val c = capsule.get() ?: return false
        return port.binding === evidence.binding && port.proxyKey === weakIngress.proxyKey &&
            port.proxyKey.binding === evidence.binding &&
            (try { port.matchesOriginal(c.guidance) } catch (_: Exception) { false }) &&
            fresh(c, Phase.INSTALL, null, true)
    }

    internal fun armFresh(port: LegacyGuidanceDelegateSlots.SlotPort): Boolean {
        val c = capsule.get() ?: return false
        return port.binding === evidence.binding && port.proxyKey === weakIngress.proxyKey &&
            (try { port.matchesOriginal(c.guidance) } catch (_: Exception) { false }) &&
            fresh(c, Phase.ARM, null, true)
    }

    fun detach(reason: DetachReason): DetachReport {
        if (!weakIngress.detached.compareAndSet(false, true)) return DetachReport(false, reason)
        val c = capsule.get() ?: return DetachReport(false, reason)
        val b = evidence.binding
        when (reason) {
            DetachReason.HOST -> { b.epoch.lose(LegacyGuidanceDelegateEpoch.Loss.HOST); b.ownership.loseHost(b.attempt) }
            DetachReason.LINEAGE -> { b.epoch.lose(LegacyGuidanceDelegateEpoch.Loss.LINEAGE); b.ownership.invalidateLineage(b.attempt) }
            DetachReason.VIEW -> { b.epoch.lose(LegacyGuidanceDelegateEpoch.Loss.VIEW); b.ownership.disarm(b.attempt) }
            DetachReason.CLAIM -> { b.epoch.lose(LegacyGuidanceDelegateEpoch.Loss.CLAIM); b.ownership.disarm(b.attempt) }
            else -> { b.epoch.revoke(); b.ownership.disarm(b.attempt) }
        }
        capsule.set(null)
        try { c.port.dropExact(this) } catch (_: Exception) { /* denial is already permanent */ }
        return DetachReport(true, reason)
    }

    private inline fun invoke(g: Any, phase: Phase = Phase.DELIVERY, voice: Boolean = false,
                              crossinline body: (RawCapsule, Checkpoint) -> Unit): Boolean {
        val c = capsule.get() ?: return false
        if (g !== c.guidance || Thread.holdsLock(c.owner)) return false
        val e = evidence.binding.epoch
        if (voice && e.voicePermission() != LegacyGuidanceDelegateEpoch.Voice.MAY_QUERY_CURRENT_HOST) return false
        val claim = e.claimDelivery() ?: return false
        val cp = Checkpoint(c, phase.ordinal, claim, null)
        try {
            if (!cp.valid()) { detach(DetachReason.OBSERVATION); return false }
            body(c, cp)
            val survived = cp.valid()
            if (!survived) detach(DetachReason.OBSERVATION)
            return survived
        } catch (_: Exception) { detach(DetachReason.EXPLICIT); return false }
        finally { cp.close(); e.releaseDelivery(claim) }
    }

    private fun started(g: Any) {
        val c = capsule.get() ?: return
        if (g !== c.guidance || Thread.holdsLock(c.owner) ||
            !evidence.binding.ownership.matchesConsumedAttempt(evidence.binding.attempt,
                evidence.binding.identity)) return
        val original = LegacyGuidanceFirstStartAssociation.Original(evidence.early.process,
            evidence.early.generation, evidence.claim.claim, evidence.early.root,
            c.host, c.owner, c.trip, c.guidance, c.view, evidence.early.lineage)
        val result = LegacyGuidanceFirstStartAssociation.associate(evidence.binding, original,
            readObservation = {
                if (!fresh(c, Phase.FIRST, null, true)) error("stale first reader")
                val cp = Checkpoint(c, Phase.FIRST.ordinal, null, null)
                try { c.port.readStart(g, cp)?.also { if (!cp.valid()) error("lost first reader") }
                    ?: error("missing first reader") }
                finally { cp.close() }
            },
            readAppFreshness = { it === original && fresh(c, Phase.FIRST, null, true) })
        if (result.code != LegacyGuidanceFirstStartAssociation.Code.HISTORY_COMMITTED) return
        invoke(g) { raw, cp ->
            if (!cp.valid()) return@invoke
            raw.port.forwardGuidanceGuideStarted(g, cp)
            if (cp.valid()) raw.port.presentStarted(cp)
        }
    }

    private fun route(g: Any, kind: RouteKind, error: Any? = null,
                      forward: (RawCapsule, Checkpoint) -> Unit) {
        invoke(g) { c, cp ->
            if (!cp.valid()) return@invoke
            c.owner.beginLiveEvent(kind.reason)
            try {
                if (!cp.valid()) return@invoke
                val changed = c.port // outside H; deterministic O operation below only
                val result = evidence.early.process.checkBoundTrip(evidence.early.generation,
                    evidence.claim.claim, evidence.early.root, c.host, c.owner) { exact, n ->
                    if (exact !== c.owner || !c.owner.matchesCurrentBoundLaunch(n, c.trip)) false
                    else { c.owner.onRouteEvent(kind.reason); c.owner.matchesCurrentBoundLaunch(n, c.trip) }
                }
                if (result != LegacyHostGeneration.Result.Applied(true) || !cp.valid()) {
                    detach(DetachReason.OBSERVATION); return@invoke
                }
                forward(c, cp)
                if (kind.present && cp.valid()) changed.presentRoute(kind, error, cp)
            } finally { c.owner.endLiveEvent() }
        }
    }

    private fun location(g: Any, payload: Any) {
        invoke(g) { c, cp ->
            if (!cp.valid()) return@invoke
            val ticket = c.owner.beginLocationCopyEvent()
            try {
                if (ticket == null || !cp.valid()) return@invoke
                val copied = c.port.readLocation(payload, cp) ?: return@invoke
                if (!cp.valid() || !c.owner.completeLocationCopyEvent(ticket, copied) || !cp.valid()) return@invoke
                c.port.forwardGuidanceDidUpdateLocation(g, payload, cp)
            } finally { c.owner.endLocationCopyEvent(ticket) }
        }
    }

    private fun progress(g: Any, payload: Any) {
        invoke(g) { c, cp ->
            if (!cp.valid()) return@invoke
            c.owner.beginLiveEvent("ROUTE_PROGRESS_UPDATE")
            try {
                if (!cp.valid()) return@invoke
                val result = evidence.early.process.checkBoundTrip(evidence.early.generation,
                    evidence.claim.claim, evidence.early.root, c.host, c.owner) { exact, n ->
                    if (exact !== c.owner || !c.owner.matchesCurrentBoundLaunch(n, c.trip)) false
                    else { c.owner.onProgress(); c.owner.matchesCurrentBoundLaunch(n, c.trip) }
                }
                if (result != LegacyHostGeneration.Result.Applied(true) || !cp.valid()) {
                    detach(DetachReason.OBSERVATION); return@invoke
                }
                c.port.forwardGuidanceDidUpdateRouteGuide(g, payload, cp)
            } finally { c.owner.endLiveEvent() }
        }
    }

    private fun ended(g: Any) {
        val c = capsule.get() ?: return
        if (g !== c.guidance || Thread.holdsLock(c.owner)) return
        val e = evidence.binding.epoch
        val end = e.claimEnd() ?: return
        try {
            if (!end.presentationEffects) return
            val cp = Checkpoint(c, Phase.TERMINAL.ordinal, null, end)
            try {
                if (!cp.valid()) return
                // Check BOUND before intentional O end; after end, only exact terminal facts.
                val bound = evidence.early.process.checkBoundTrip(evidence.early.generation,
                    evidence.claim.claim, evidence.early.root, c.host, c.owner) { exact, n ->
                    exact === c.owner && c.owner.matchesCurrentBoundLaunch(n, c.trip)
                }
                if (bound != LegacyHostGeneration.Result.Applied(true)) { detach(DetachReason.OBSERVATION); return }
                c.owner.beginLiveEvent("GUIDANCE_STOP")
                try {
                    if (!cp.valid()) return
                    val stillBound = evidence.early.process.checkBoundTrip(evidence.early.generation,
                        evidence.claim.claim, evidence.early.root, c.host, c.owner) { exact, n ->
                        exact === c.owner && c.owner.matchesCurrentBoundLaunch(n, c.trip)
                    }
                    if (stillBound != LegacyHostGeneration.Result.Applied(true)) {
                        detach(DetachReason.OBSERVATION); return
                    }
                    c.owner.onGuidanceEnded("GUIDANCE_STOP")
                    if (!cp.valid()) return
                    if (!evidence.binding.ownership.observe(evidence.binding.attempt,
                        evidence.binding.identity, LegacyGuidanceOwnership.Event.GUIDANCE_ENDED)) return
                    if (!cp.valid()) return
                    c.port.forwardGuidanceGuideEnded(g, cp)
                    if (cp.valid()) c.port.presentEnded(cp)
                } finally { c.owner.endLiveEvent() }
            } finally { cp.close() }
        } catch (_: Exception) { detach(DetachReason.EXPLICIT) }
        finally { e.releaseEnd(end) }
    }

    private fun voiceQuery(g: Any, voice: Any, data: Any): Boolean {
        var answer = false
        val eligible = invoke(g, voice = true) { c, cp ->
            if (cp.valid()) answer = c.port.queryVoice(g, voice, data, cp)
        }
        return answer && eligible
    }

    /** SDK-free weak edge; named signatures preserve opaque payload identity. */
    class WeakIngress internal constructor(val binding: LegacyGuidanceFirstStartAssociation.Binding,
                                           endpoint: LegacyGuidanceHostIngress) {
        private val target = WeakReference(endpoint)
        internal val detached = AtomicBoolean(false)
        val proxyKey = ProxyKey.issue(binding)
        internal fun clearForTest() { target.clear() }
        private inline fun entry(onAppLane: Boolean, g: Any,
                                 crossinline action: (LegacyGuidanceHostIngress) -> Unit) {
            if (!onAppLane || detached.get()) return
            if (!binding.ownership.matchesConsumedAttempt(binding.attempt, binding.identity)) {
                val e = target.get() ?: return
                val c = e.capsule.get() ?: return
                if (g === c.guidance && e.evidence.binding === binding &&
                    binding.ownership.inspect().phase == LegacyGuidanceOwnership.Phase.PREPARED &&
                    !binding.epoch.inspect().revoked) {
                    e.detach(DetachReason.PRE_ENTRY_FAILURE)
                    binding.ownership.cleanupFailed(binding.attempt)
                }
                return
            }
            val e = target.get() ?: return
            if (e.evidence.binding !== binding || e.weakIngress.proxyKey !== proxyKey ||
                e.capsule.get()?.guidance !== g) return
            action(e)
        }
        fun guidanceGuideStarted(onAppLane: Boolean, g: Any) = entry(onAppLane, g) { it.started(g) }
        fun guidanceCheckingRouteChange(onAppLane: Boolean, g: Any) = entry(onAppLane, g) {
            it.route(g, RouteKind.CHECKING) { c, cp -> c.port.forwardGuidanceCheckingRouteChange(g, cp) } }
        fun guidanceRouteUnchanged(onAppLane: Boolean, g: Any) = entry(onAppLane, g) {
            it.route(g, RouteKind.UNCHANGED) { c, cp -> c.port.forwardGuidanceRouteUnchanged(g, cp) } }
        fun guidanceRouteUnchangedWithError(onAppLane: Boolean, g: Any, error: Any) = entry(onAppLane, g) {
            it.route(g, RouteKind.ERROR, error) { c, cp -> c.port.forwardGuidanceRouteUnchangedWithError(g, error, cp) } }
        fun guidanceOutOfRoute(onAppLane: Boolean, g: Any) = entry(onAppLane, g) {
            it.route(g, RouteKind.OUT_OF_ROUTE) { c, cp -> c.port.forwardGuidanceOutOfRoute(g, cp) } }
        fun guidanceRouteChanged(onAppLane: Boolean, g: Any, fromRoute: Any, fromLocation: Any,
                                 toRoute: Any, toLocation: Any, changeReason: Any) = entry(onAppLane, g) {
            it.route(g, RouteKind.CHANGED) { c, cp -> c.port.forwardGuidanceRouteChanged(g,
                fromRoute, fromLocation, toRoute, toLocation, changeReason, cp) } }
        fun guidanceDidUpdateIndoorRoute(onAppLane: Boolean, g: Any, route: Any?) = entry(onAppLane, g) {
            it.route(g, RouteKind.INDOOR) { c, cp -> c.port.forwardGuidanceDidUpdateIndoorRoute(g, route, cp) } }
        fun guidanceDidUpdateRoutes(onAppLane: Boolean, g: Any, routes: Any, multiRouteInfo: Any?) = entry(onAppLane, g) {
            it.route(g, RouteKind.ROUTES) { c, cp -> c.port.forwardGuidanceDidUpdateRoutes(g, routes, multiRouteInfo, cp) } }
        fun guidanceDidUpdateLocation(onAppLane: Boolean, g: Any, locationGuide: Any) = entry(onAppLane, g) {
            it.location(g, locationGuide) }
        fun guidanceDidUpdateRouteGuide(onAppLane: Boolean, g: Any, routeGuide: Any) = entry(onAppLane, g) {
            it.progress(g, routeGuide) }
        fun guidanceDidUpdateSafetyGuide(onAppLane: Boolean, g: Any, safetyGuide: Any?) = entry(onAppLane, g) {
            it.invoke(g) { c, cp -> c.port.forwardGuidanceDidUpdateSafetyGuide(g, safetyGuide, cp) } }
        fun guidanceDidUpdateAroundSafeties(onAppLane: Boolean, g: Any, safeties: Any?) = entry(onAppLane, g) {
            it.invoke(g) { c, cp -> c.port.forwardGuidanceDidUpdateAroundSafeties(g, safeties, cp) } }
        fun didUpdateCitsGuide(onAppLane: Boolean, g: Any, citsGuide: Any) = entry(onAppLane, g) {
            it.invoke(g) { c, cp -> c.port.forwardDidUpdateCitsGuide(g, citsGuide, cp) } }
        fun guidanceGuideEnded(onAppLane: Boolean, g: Any) = entry(onAppLane, g) { it.ended(g) }
        fun shouldPlayVoiceGuide(onAppLane: Boolean, g: Any, voiceGuide: Any, newData: Any): Boolean {
            var answer = false
            entry(onAppLane, g) { answer = it.voiceQuery(g, voiceGuide, newData) }
            return answer
        }
        fun willPlayVoiceGuide(onAppLane: Boolean, g: Any, voiceGuide: Any) = entry(onAppLane, g) {
            it.invoke(g) { c, cp ->
                if (cp.valid()) c.port.beforeVoiceWill(cp)
                if (cp.valid()) c.port.forwardWillPlayVoiceGuide(g, voiceGuide, cp)
            } }
        fun didFinishPlayVoiceGuide(onAppLane: Boolean, g: Any, voiceGuide: Any) = entry(onAppLane, g) {
            it.invoke(g) { c, cp -> c.port.forwardDidFinishPlayVoiceGuide(g, voiceGuide, cp) } }
    }
}
