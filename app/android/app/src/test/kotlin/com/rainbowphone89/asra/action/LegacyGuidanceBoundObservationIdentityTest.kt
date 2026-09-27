package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacyGuidanceFirstStartAssociation as F
import com.rainbowphone89.asra.action.LegacyGuidanceDelegateEpoch as E
import com.rainbowphone89.asra.action.LegacyGuidanceOwnership as C
import com.rainbowphone89.asra.action.LegacyHostGeneration as H
import com.rainbowphone89.asra.action.LegacyViewAttachmentIdentity as V
import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.Modifier

/** Real dormant O/F/C/E/H/L/V with fake raw identities. No Android/SDK or product endpoint. */
class LegacyGuidanceBoundObservationIdentityTest {
    private fun <T> value(x: T) = ActiveGuidanceRead.value(x)
    private fun <T> absent() = ActiveGuidanceRead.sdkNull<T>()
    private val goal = ActiveGuidancePoiObservation(value(100), value(200), value("goal"),
        value("G"), value("LINK"), value("DEST"), ActiveGuidanceTargetExtensionState.SDK_NULL)
    private val options = ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0)
    private fun config() = ActiveGuidanceConfigurationObservation(
        absent(), absent(), value("RECOMMEND"), value(0))
    private fun location() = ActiveGuidanceLocationObservation(
        rawPresent = true, matchedPresent = true, primaryRoutePresent = true,
        primaryKatecX = value(10.25), primaryKatecY = value(20.75), roadContextPresent = true)

    private inner class Fixture(val trip: Any = Any()) {
        var clockReads = 0
        val owner = ActiveGuidanceObservationState("bound-query-fake",
            monotonicNanos = { clockReads++; 1L },
            liveClock = { error("query must not read a clock") })
        val process = H.ProcessOwner()
        val host = Any()
        val generation = process.attach(host, owner)
        val root = requireNotNull(AppWideFactoryAdmission.isolatedTest().beginLegacyRoot(
            AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH))
        val holder = LegacySdkLineageHolder()
        val lineage = requireNotNull(holder.completeSuccess(requireNotNull(holder.admitInit())))
        val viewOwner = V()
        val viewToken: V.Token
        val realm = C.isolatedCleanTestRealm()
        private fun marker(role: C.Role) = realm.marker(role)
        private val rootMarker = marker(C.Role.ROOT)
        private val lineageMarker = marker(C.Role.SDK_LINEAGE)
        private val hostMarker = marker(C.Role.HOST_GENERATION)
        private val viewMarker = marker(C.Role.VIEW_ATTACHMENT)
        val attempt = requireNotNull(realm.prepare(C.Mode.INIT, rootMarker,
            lineageMarker, hostMarker, viewMarker))
        val identity = C.Identity(C.Mode.INIT, rootMarker, marker(C.Role.LAUNCH_CLAIM),
            lineageMarker, marker(C.Role.GUIDANCE), marker(C.Role.TRIP),
            hostMarker, viewMarker, marker(C.Role.DELEGATE_EPOCH))
        val binding = requireNotNull(F.Binding.reserve(realm, attempt, identity))
        val epoch = binding.epoch
        val claim: H.LaunchClaim
        val original: F.Original
        val guidance = Any()
        val view = Any()
        var startReads = 0
        var predicateReads = 0

        init {
            assertEquals(H.Result.Applied(Unit), process.markActive(generation, host))
            val pendingView = viewOwner.beginAttachment(generation, lineage)
            check(pendingView is V.BeginResult.Begun)
            val attached = viewOwner.commitAttached(pendingView.attempt)
            check(attached is V.CommitResult.Attached)
            viewToken = attached.token
            val begun = process.beginLaunch(generation, root, host, owner) { exact ->
                check(exact === owner)
                owner.beginLaunch(goal, emptyList(), options)
            }
            check(begun is H.Result.Applied)
            claim = begun.value
            assertTrue(owner.bindPendingTrip(claim.launchGeneration, trip))
            original = F.Original(process, generation, claim, root, host, owner, trip,
                guidance, view, lineage)
        }

        fun sdk() = ActiveGuidanceSdkObservation(
            guidanceStateAvailable = true, tripPresent = true,
            tripReadState = ActiveGuidanceReadState.VALUE, tripLocalReference = trip,
            goal = value(goal), vias = value(emptyList()), passedVias = value(emptyList()),
            routePresent = false, routeLocalReference = null, routeKeyPresent = false,
            configuration = config(),
            remainDist = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.READ_ERROR),
            remainTime = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.UNSUPPORTED))

        fun start() {
            for (slot in E.Slot.values()) {
                assertTrue(epoch.recordSetterAttempt(slot))
                assertTrue(epoch.recordSetterReturn(slot))
                assertTrue(epoch.recordInstallReadback(slot, E.Readback.EXACT_OWN))
            }
            assertTrue(epoch.arm(requireNotNull(epoch.finishInstall())))
            assertTrue(realm.enter(attempt, identity))
            assertEquals(F.Code.HISTORY_COMMITTED, F.associate(binding, original,
                { startReads++; sdk() }, { it === original }).code)
            assertFalse(owner.liveEventProcessingForTest())
        }

        fun local(number: Long = claim.launchGeneration, raw: Any = trip) =
            owner.matchesCurrentBoundLaunch(number, raw)

        fun exact(
            p: H.ProcessOwner = process,
            h: H = generation,
            c: H.LaunchClaim = claim,
            r: AppWideFactoryAdmission.LegacyRoot = root,
            a: Any = host,
            o: Any = owner,
        ): H.Result<Boolean> {
            // Same entry restriction required of the future endpoint; this fixture is not it.
            check(!Thread.holdsLock(owner))
            return p.checkBoundTrip(h, c, r, a, o) { exactOwner, number ->
                predicateReads++
                exactOwner === owner && owner.matchesCurrentBoundLaunch(number, trip)
            }
        }

        fun parentsCurrent(): Boolean =
            process.effectAtDelivery(generation, claim, root, host, owner) == H.Effect.CURRENT &&
                holder.matchesCurrent(lineage) &&
                viewOwner.matchesCurrent(viewToken, generation, lineage)

        fun assertOtherCoresEligible() {
            assertTrue(parentsCurrent())
            assertTrue(realm.inspect().startObserved)
            assertEquals(E.Start.COMMITTED, epoch.inspect().start)
            assertEquals(E.Presentation.ACTIVE, epoch.inspect().presentation)
            val delivery = requireNotNull(epoch.claimDelivery())
            assertTrue(epoch.deliveryStillCurrent(delivery))
            assertTrue(epoch.releaseDelivery(delivery))
        }
    }

    @Test fun unboundManifestAndTripBoundPendingAreFalse() {
        val owner = ActiveGuidanceObservationState("unbound")
        val trip = Any()
        assertFalse(owner.matchesCurrentBoundLaunch(0L, trip))
        val number = owner.beginLaunch(goal, emptyList(), options)
        assertFalse(owner.matchesCurrentBoundLaunch(number, trip))
        assertTrue(owner.bindPendingTrip(number, trip))
        assertTrue(owner.isCurrentPendingLaunch(number, trip))
        assertFalse(owner.matchesCurrentBoundLaunch(number, trip))
    }

    @Test fun successfulRealFirstAssociationMatchesWithoutPlanningReadiness() {
        val f = Fixture()
        assertFalse(f.local())
        f.start()
        assertTrue(f.local())
        assertEquals(H.Result.Applied(true), f.exact())
        assertFalse(f.owner.isCurrentPendingLaunch(f.claim.launchGeneration, f.trip))
        assertEquals(1, f.startReads)
        assertEquals(0, f.clockReads)
        // No location, route, complete route configuration or planning lease was provided.
        f.assertOtherCoresEligible()
    }

    private class EqualsLookingTrip {
        var equalsCalls = 0
        override fun equals(other: Any?): Boolean { equalsCalls++; return true }
        override fun hashCode(): Int = error("query must not hash raw identities")
        override fun toString(): String = error("query must not render raw identities")
    }

    @Test fun exactReferenceOnlyAndWrongGenerationNeverInvokeEquals() {
        val original = EqualsLookingTrip()
        val foreign = EqualsLookingTrip()
        val f = Fixture(original); f.start()
        assertTrue(f.local())
        assertFalse(f.local(f.claim.launchGeneration + 1L))
        assertFalse(f.local(-1L))
        assertFalse(f.local(raw = Any()))
        assertFalse(f.local(raw = foreign))
        assertEquals(0, original.equalsCalls)
        assertEquals(0, foreign.equalsCalls)
        assertTrue(f.local())
    }

    @Test fun routeProgressAndLocationInvalidationsPreserveBoundInsideLiveScopes() {
        val f = Fixture(); f.start()
        f.owner.beginLiveEvent("ORDINARY")
        try {
            assertTrue(f.local())
            f.owner.onRouteEvent("ROUTES_UPDATED")
            assertTrue(f.local())
            f.owner.onProgress()
            assertTrue(f.local())
            f.owner.onLocation(location())
            assertTrue(f.local())
            // A failed location copy is not proof of successful forwarding, but may retain BOUND.
            val ticket = f.owner.beginLocationCopyEvent()
            try {
                assertTrue(f.local())
                assertFalse(f.owner.completeLocationCopyEvent(ticket,
                    location().copy(primaryRoutePresent = false)))
                assertTrue(f.local())
            } finally { f.owner.endLocationCopyEvent(ticket) }
            assertTrue(f.owner.liveEventProcessingForTest())
            assertTrue(f.local())
        } finally { f.owner.endLiveEvent() }
        assertFalse(f.owner.liveEventProcessingForTest())
        assertTrue(f.local())
    }

    @Test fun endLifecycleReinitAndContradictoryStartRejectOldPair() {
        val losses: List<(Fixture) -> Unit> = listOf(
            { it.owner.onGuidanceEnded() },
            { it.owner.onLifecycleDiscontinuity("PAUSE") },
            { it.owner.onSdkReinitialized() },
            { assertFalse(it.owner.onGuidanceStarted(Any(), value(goal),
                value(emptyList()), config())) })
        for (lose in losses) {
            val f = Fixture(); f.start(); assertTrue(f.local())
            lose(f)
            repeat(3) { assertFalse(f.local()) }
            f.owner.onLocation(location())
            assertFalse(f.local())
        }
    }

    @Test fun failedPendingAssociationAndFailedLaunchNeverBecomeBound() {
        val f = Fixture()
        assertFalse(f.owner.onGuidanceStarted(f.trip,
            value(goal.copy(katecX = value(999))), value(emptyList()), config()))
        assertFalse(f.local())
        val other = Fixture()
        assertTrue(other.owner.failPendingLaunch(other.claim.launchGeneration))
        assertFalse(other.local())
    }

    @Test fun newLaunchRejectsOldPairAndOnlyNewExactPairCanMatch() {
        val f = Fixture(); f.start()
        val number = f.owner.beginLaunch(goal, emptyList(), options)
        val replacement = Any()
        assertFalse(f.local())
        assertTrue(f.owner.bindPendingTrip(number, replacement))
        assertFalse(f.owner.matchesCurrentBoundLaunch(number, replacement))
        assertTrue(f.owner.onGuidanceStarted(replacement, value(goal),
            value(emptyList()), config()))
        assertFalse(f.local())
        assertFalse(f.local(number, f.trip))
        assertFalse(f.local(f.claim.launchGeneration, replacement))
        assertTrue(f.local(number, replacement))
        // O's new scalar does not replace the original H claim.
        assertEquals(H.Result.Applied(false), f.exact())
    }

    @Test fun everyRequiredCounterExhaustionRejectsInsideBalancedLiveScope() {
        for (kind in listOf("EVENT", "ROUTE", "PROGRESS", "OBSERVATION")) {
            val f = Fixture(); f.start()
            when (kind) {
                "EVENT" -> f.owner.seedLiveCountersForTest(eventGeneration = Long.MAX_VALUE - 1L)
                "ROUTE" -> f.owner.seedLiveCountersForTest(route = Long.MAX_VALUE - 1L)
                "PROGRESS" -> f.owner.seedLiveCountersForTest(progress = Long.MAX_VALUE - 1L)
                "OBSERVATION" -> f.owner.seedLiveCountersForTest(observation = Long.MAX_VALUE - 2L)
            }
            assertTrue(kind, f.local())
            f.owner.beginLiveEvent(kind)
            try {
                assertTrue(f.owner.liveEventProcessingForTest())
                if (kind != "EVENT") assertTrue(kind, f.local())
                when (kind) {
                    "ROUTE", "OBSERVATION" -> f.owner.onRouteEvent("ROUTES_UPDATED")
                    "PROGRESS" -> f.owner.onProgress()
                }
                assertFalse(kind, f.local())
                assertEquals(H.Result.Applied(false), f.exact())
            } finally { f.owner.endLiveEvent() }
            assertFalse(f.owner.liveEventProcessingForTest())
            assertFalse(f.local())
            // Existing exhaustion is sticky; no production reset is introduced.
            val number = f.owner.beginLaunch(goal, emptyList(), options)
            assertFalse(f.owner.matchesCurrentBoundLaunch(number, f.trip))
        }
    }

    private data class FieldValue(val field: java.lang.reflect.Field, val value: Any?,
                                  val listItems: List<Any?>?)
    private fun snapshot(owner: ActiveGuidanceObservationState) =
        owner.javaClass.declaredFields.filterNot { Modifier.isStatic(it.modifiers) }.map {
            it.isAccessible = true
            val current = it.get(owner)
            FieldValue(it, current, (current as? List<*>)?.toList())
        }

    private fun assertUnchanged(before: List<FieldValue>, owner: ActiveGuidanceObservationState) {
        for ((field, old, items) in before) {
            val now = field.get(owner)
            if (field.type.isPrimitive) assertEquals(field.name, old, now)
            else assertSame(field.name, old, now)
            if (items != null) {
                val current = now as List<*>
                assertEquals(field.name, items.size, current.size)
                items.indices.forEach { assertSame(field.name, items[it], current[it]) }
            }
        }
    }

    @Test fun repeatedTrueAndFalseReadsLeaveEveryOwnerFieldAndHistoryUnchanged() {
        val f = Fixture(); f.start()
        // Populate retired history without depending on GC or elapsed time.
        val next = f.owner.beginLaunch(goal, emptyList(), options)
        val trip = Any()
        assertTrue(f.owner.bindPendingTrip(next, trip))
        assertTrue(f.owner.onGuidanceStarted(trip, value(goal), value(emptyList()), config()))
        for (inside in listOf(false, true)) {
            if (inside) f.owner.beginLiveEvent("READ_ONLY")
            try {
                val before = snapshot(f.owner)
                val cBefore = f.realm.inspect()
                val eBefore = f.epoch.inspect()
                repeat(100) {
                    assertTrue(f.owner.matchesCurrentBoundLaunch(next, trip))
                    assertFalse(f.local())
                    assertFalse(f.owner.matchesCurrentBoundLaunch(next, Any()))
                }
                assertUnchanged(before, f.owner)
                assertEquals(cBefore, f.realm.inspect())
                assertEquals(eBefore, f.epoch.inspect())
                assertEquals(inside, f.owner.liveEventProcessingForTest())
                assertEquals(0, f.clockReads)
                assertEquals(1, f.startReads)
            } finally { if (inside) f.owner.endLiveEvent() }
        }
    }

    @Test fun eachDefensiveFieldGuardRejectsSyntheticInconsistentState() {
        // Fault injection only: not claims that these inconsistent states are reachable.
        for (name in listOf("liveCounterExhausted", "guidanceStartObserved",
            "pendingLaunch", "boundGuidance", "continuity")) {
            val f = Fixture(); f.start()
            val field = f.owner.javaClass.getDeclaredField(name).apply { isAccessible = true }
            val original = field.get(f.owner)
            val changed: Any? = when (name) {
                "liveCounterExhausted" -> true
                "guidanceStartObserved" -> false
                "pendingLaunch" -> f.owner.javaClass.getDeclaredField("boundGuidance").run {
                    isAccessible = true; get(f.owner)
                }
                "boundGuidance" -> null
                else -> field.type.enumConstants.first { (it as Enum<*>).name == "UNBOUND" }
            }
            field.set(f.owner, changed)
            try { assertFalse(name, f.local()) }
            finally { field.set(f.owner, original) }
            assertTrue(f.local())
        }
    }

    @Test fun wrongProcessHostOwnerRootOrClaimCannotExploitTrueLocalQuery() {
        val f = Fixture(); f.start()
        val other = Fixture(); other.start()
        assertEquals(f.claim.launchGeneration, other.claim.launchGeneration)
        assertTrue(f.local()); assertTrue(other.local())
        val attempts: List<() -> H.Result<Boolean>> = listOf(
            { f.exact(p = H.ProcessOwner()) },
            { f.exact(a = Any()) },
            { f.exact(o = other.owner) },
            { f.exact(r = other.root) },
            { f.exact(c = other.claim) },
            { f.exact(h = other.generation) })
        for (attempt in attempts) {
            val reads = f.predicateReads
            assertTrue(attempt() is H.Result.Refused)
            assertEquals(reads, f.predicateReads)
            assertTrue(f.local())
        }
        assertEquals(H.Result.Applied(true), f.exact())
        // Supersede H only with a deterministic fake number; O deliberately stays BOUND.
        val next = f.process.beginLaunch(f.generation, f.root, f.host, f.owner) {
            f.claim.launchGeneration + 1L
        }
        assertTrue(next is H.Result.Applied)
        assertTrue(f.local())
        val reads = f.predicateReads
        assertEquals(H.Result.Refused(H.Refusal.CLAIM_RETIRED), f.exact())
        assertEquals(reads, f.predicateReads)
    }

    @Test fun controlledRouteAndProgressLossStopsNextEffectWithOtherCoresEligible() {
        for (route in listOf(true, false)) {
            val f = Fixture(); f.start(); f.assertOtherCoresEligible()
            var effects = 0
            var mutationReturns = 0
            var detached = false
            fun deliver() {
                val delivery = f.epoch.claimDelivery() ?: return
                try {
                    if (detached || !f.parentsCurrent() || f.exact() != H.Result.Applied(true)) return
                    f.owner.beginLiveEvent("FAKE_DELIVERY")
                    try {
                        if (f.exact() != H.Result.Applied(true)) return
                        if (route) f.owner.onRouteEvent("ROUTES_UPDATED") else f.owner.onProgress()
                        mutationReturns++
                        // Demonstrates why Unit return / E/C/H/L/V eligibility is insufficient.
                        assertTrue(f.parentsCurrent())
                        assertTrue(f.realm.inspect().startObserved)
                        assertTrue(f.epoch.deliveryStillCurrent(delivery))
                        if (f.exact() != H.Result.Applied(true)) {
                            detached = true
                            assertTrue(f.epoch.revoke())
                            return
                        }
                        effects++
                    } finally { f.owner.endLiveEvent() }
                } finally { f.epoch.releaseDelivery(delivery) }
            }
            deliver() // Positive control prevents an always-denying model from passing.
            assertEquals(1, effects)
            if (route) f.owner.seedLiveCountersForTest(route = Long.MAX_VALUE - 1L)
            else f.owner.seedLiveCountersForTest(progress = Long.MAX_VALUE - 1L)
            deliver()
            assertEquals(2, mutationReturns)
            assertEquals(1, effects)
            assertTrue(detached)
            assertFalse(f.local())
            assertFalse(f.owner.liveEventProcessingForTest())
            deliver()
            assertEquals(2, mutationReturns)
            assertEquals(1, effects)
        }
    }

    @Test fun authorizedTerminalClosureUsesEndClaimAfterItsOwnObservationEnd() {
        val f = Fixture(); f.start()
        assertEquals(H.Result.Applied(true), f.exact())
        val end = requireNotNull(f.epoch.claimEnd())
        assertTrue(f.epoch.endEffectsStillCurrent(end))
        var closureEffects = 0
        try {
            f.owner.onGuidanceEnded()
            assertFalse(f.local())
            assertTrue(f.parentsCurrent())
            assertTrue(f.epoch.endEffectsStillCurrent(end))
            // Fake terminal effect: intentionally no second BOUND requirement.
            closureEffects++
            assertNull(f.epoch.claimDelivery())
        } finally { f.epoch.releaseEnd(end) }
        assertEquals(1, closureEffects)
    }

    @Test fun queryHasBooleanSynchronizedSignatureAndNoCallbackParameter() {
        val method = ActiveGuidanceObservationState::class.java.declaredMethods.single {
            it.name.startsWith("matchesCurrentBoundLaunch")
        }
        assertEquals(java.lang.Boolean.TYPE, method.returnType)
        assertTrue(Modifier.isSynchronized(method.modifiers))
        assertArrayEquals(arrayOf<Class<*>>(java.lang.Long.TYPE, Any::class.java), method.parameterTypes)
    }
}

