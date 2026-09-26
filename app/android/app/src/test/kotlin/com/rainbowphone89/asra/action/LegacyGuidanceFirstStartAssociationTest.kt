package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacyGuidanceFirstStartAssociation as Helper
import com.rainbowphone89.asra.action.LegacyGuidanceDelegateEpoch as E
import com.rainbowphone89.asra.action.LegacyGuidanceOwnership as C
import com.rainbowphone89.asra.action.LegacyHostGeneration as H
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** App-owned fakes: actual dormant C/E/H/O, no Kakao object or presentation callback. */
class LegacyGuidanceFirstStartAssociationTest {
    private fun <T> v(x: T) = ActiveGuidanceRead.value(x)
    private fun <T> absent() = ActiveGuidanceRead.sdkNull<T>()
    private fun <T> failed() = ActiveGuidanceRead.readError<T>()

    private val goal = ActiveGuidancePoiObservation(v(100), v(200), v("goal"), v("G"),
        v("LINK"), v("DEST"), ActiveGuidanceTargetExtensionState.SDK_NULL)
    private fun config(priority: ActiveGuidanceRead<String> = v("RECOMMEND"),
                       avoid: ActiveGuidanceRead<Int> = v(0)) =
        ActiveGuidanceConfigurationObservation(absent(), absent(), priority, avoid)

    private inner class Fixture(stops: List<ActiveGuidancePoiObservation> = emptyList()) {
        val realm = C.isolatedCleanTestRealm()
        private fun marker(role: C.Role) = realm.marker(role)
        val rootMarker = marker(C.Role.ROOT)
        val lineageMarker = marker(C.Role.SDK_LINEAGE)
        val hostMarker = marker(C.Role.HOST_GENERATION)
        val viewMarker = marker(C.Role.VIEW_ATTACHMENT)
        val attempt = requireNotNull(realm.prepare(C.Mode.INIT, rootMarker, lineageMarker,
            hostMarker, viewMarker))
        val identity = C.Identity(C.Mode.INIT, rootMarker, marker(C.Role.LAUNCH_CLAIM),
            lineageMarker, marker(C.Role.GUIDANCE), marker(C.Role.TRIP), hostMarker,
            viewMarker, marker(C.Role.DELEGATE_EPOCH))
        val binding = requireNotNull(Helper.Binding.reserve(realm, attempt, identity))
        val epoch = binding.epoch
        val process = H.ProcessOwner()
        val host = Any()
        val owner = ActiveGuidanceObservationState("helper-fake")
        val generation = process.attach(host, owner)
        val root = requireNotNull(AppWideFactoryAdmission.isolatedTest().beginLegacyRoot(
            AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH))
        val trip = Any()
        val guidance = Any()
        val view = Any()
        val lineage = Any()
        val claim: H.LaunchClaim
        val original: Helper.Original
        var reads = 0
        var freshness = 0
        var originalCurrent = true
        var observation: () -> ActiveGuidanceSdkObservation = { sdk() }
        var onRead: () -> Unit = {}
        var onFresh: () -> Unit = {}

        init {
            assertEquals(H.Result.Applied(Unit), process.markActive(generation, host))
            val begun = process.beginLaunch(generation, root, host, owner) { exact ->
                assertSame(owner, exact)
                owner.beginLaunch(goal, stops, ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0))
            }
            assertTrue(begun is H.Result.Applied)
            claim = (begun as H.Result.Applied).value
            assertTrue(owner.bindPendingTrip(claim.launchGeneration, trip))
            original = Helper.Original(process, generation, claim, root, host, owner, trip,
                guidance, view, lineage)
        }

        fun install() {
            for (slot in E.Slot.values()) {
                assertTrue(epoch.recordSetterAttempt(slot))
                assertTrue(epoch.recordSetterReturn(slot))
                assertTrue(epoch.recordInstallReadback(slot, E.Readback.EXACT_OWN))
            }
            assertTrue(epoch.arm(requireNotNull(epoch.finishInstall())))
        }

        fun enter() { install(); assertTrue(realm.enter(attempt, identity)) }

        fun sdk(): ActiveGuidanceSdkObservation = ActiveGuidanceSdkObservation(
            guidanceStateAvailable = true, tripPresent = true,
            tripReadState = ActiveGuidanceReadState.VALUE, tripLocalReference = trip,
            goal = v(goal), vias = v(emptyList()), passedVias = v(emptyList()),
            routePresent = false, routeLocalReference = null, routeKeyPresent = false,
            configuration = config(),
            remainDist = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.READ_ERROR),
            remainTime = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.UNSUPPORTED),
        )

        fun associate(): Helper.Outcome = Helper.associate(binding, original,
            readObservation = {
                reads++
                assertTrue(owner.liveEventProcessingForTest())
                onRead()
                observation()
            },
            readAppFreshness = { exact ->
                assertSame(original, exact)
                freshness++
                onFresh()
                originalCurrent
            })

        fun cStart() = realm.inspect().startObserved
        fun hEffect() = process.effectAtDelivery(generation, claim, root, host, owner)
        fun balanced() { assertFalse(owner.liveEventProcessingForTest()) }
        fun rejected() { assertEquals(E.Start.REJECTED, epoch.inspect().start); assertFalse(cStart()); balanced() }
    }


    @Test fun inheritedExactOMonitorRefusesBeforeClaimWithoutChangingOriginalState() {
        val f = Fixture(); f.enter()
        synchronized(f.owner) {
            assertTrue(Thread.holdsLock(f.owner))
            assertEquals(Helper.Code.ENTRY_MONITOR_REFUSED, f.associate().code)
            assertEquals(0, f.reads)
            assertEquals(0, f.freshness)
            assertEquals(E.Start.UNCLAIMED, f.epoch.inspect().start)
            assertFalse(f.cStart())
            assertEquals(H.Effect.CURRENT, f.hEffect())
            assertTrue(f.owner.isCurrentPendingLaunch(f.claim.launchGeneration, f.trip))
            f.balanced()
        }
        assertEquals(E.Start.UNCLAIMED, f.epoch.inspect().start)
        assertEquals(H.Effect.CURRENT, f.hEffect())
        assertTrue(f.owner.isCurrentPendingLaunch(f.claim.launchGeneration, f.trip))
        f.balanced()
    }

    @Test fun actualCaptureDoubleCallbackRefusesBothInheritedMonitorEntries() {
        val f = Fixture(); f.enter()
        var entryAttempts = 0
        val refusals = mutableListOf<Helper.Code>()
        // capture's two SDK-read callbacks run under its actual @Synchronized O monitor.
        f.owner.capture {
            entryAttempts++
            assertTrue(Thread.holdsLock(f.owner))
            refusals += f.associate().code
            f.sdk()
        }
        assertEquals(2, entryAttempts)
        assertEquals(listOf(Helper.Code.ENTRY_MONITOR_REFUSED,
            Helper.Code.ENTRY_MONITOR_REFUSED), refusals)
        assertEquals(0, f.reads)
        assertEquals(0, f.freshness)
        assertEquals(E.Start.UNCLAIMED, f.epoch.inspect().start)
        assertFalse(f.cStart())
        assertEquals(H.Effect.CURRENT, f.hEffect())
        assertTrue(f.owner.isCurrentPendingLaunch(f.claim.launchGeneration, f.trip))
        f.balanced()
        // The capture result/status is not helper association authority.
    }

    @Test fun inheritedMonitorRefusalAllowsSameExactFixtureOutsideMonitor() {
        val f = Fixture(); f.enter()
        synchronized(f.owner) {
            assertEquals(Helper.Code.ENTRY_MONITOR_REFUSED, f.associate().code)
        }
        assertFalse(Thread.holdsLock(f.owner))
        assertEquals(E.Start.UNCLAIMED, f.epoch.inspect().start)
        assertEquals(Helper.Code.HISTORY_COMMITTED, f.associate().code)
        assertEquals(1, f.reads)
        assertEquals(2, f.freshness)
        assertTrue(f.cStart())
        assertEquals(E.Start.COMMITTED, f.epoch.inspect().start)
        f.balanced()
    }

    @Test fun claimBeforeBeginAndReadForPreparedAndUnarmed() {
        for (mode in 0..2) {
            val f = Fixture()
            if (mode >= 1) f.install()
            if (mode == 2) assertTrue(f.realm.enter(f.attempt, f.identity))
            // mode 2 is armed and consumed, used as the positive control below.
            if (mode == 2) {
                assertEquals(Helper.Code.HISTORY_COMMITTED, f.associate().code)
                assertEquals(1, f.reads)
            } else {
                assertEquals(Helper.Code.CLAIM_REFUSED, f.associate().code)
                assertEquals(0, f.reads)
                assertEquals(0, f.freshness)
                assertEquals(E.Start.UNCLAIMED, f.epoch.inspect().start)
                assertFalse(f.cStart())
                assertEquals(H.Effect.CURRENT, f.hEffect())
            }
            f.balanced()
        }
        val armedOnly = Fixture()
        armedOnly.install()
        assertEquals(Helper.Code.CLAIM_REFUSED, armedOnly.associate().code)
        assertEquals(0, armedOnly.reads)
        val unarmedConsumed = Fixture()
        assertTrue(unarmedConsumed.realm.enter(unarmedConsumed.attempt, unarmedConsumed.identity))
        assertEquals(Helper.Code.CLAIM_REFUSED, unarmedConsumed.associate().code)
        assertEquals(0, unarmedConsumed.reads)
        unarmedConsumed.balanced()
    }

    @Test fun duplicateAndReentrantStartReadOnlyOnce() {
        val f = Fixture(); f.enter()
        // Prevent recursive read if a regression ever lets the reentrant claimant through.
        var inside = false
        f.onRead = {
            if (!inside) {
                inside = true
                assertEquals(Helper.Code.CLAIM_REFUSED, f.associate().code)
                inside = false
            }
        }
        assertEquals(Helper.Code.HISTORY_COMMITTED, f.associate().code)
        assertEquals(Helper.Code.CLAIM_REFUSED, f.associate().code)
        assertEquals(1, f.reads)
        assertEquals(1, f.freshness / 2)
        f.balanced()
    }

    @Test fun concurrentClaimOnlyOneReaderInArtificialCoreCompetition() {
        val f = Fixture(); f.enter()
        val enteredRead = CountDownLatch(1)
        val releaseRead = CountDownLatch(1)
        f.onRead = { enteredRead.countDown(); check(releaseRead.await(5, TimeUnit.SECONDS)) }
        val pool = Executors.newFixedThreadPool(2)
        try {
            val winner = pool.submit(Callable { f.associate().code })
            assertTrue(enteredRead.await(5, TimeUnit.SECONDS))
            val loser = pool.submit(Callable { f.associate().code })
            assertEquals(Helper.Code.CLAIM_REFUSED, loser.get(5, TimeUnit.SECONDS))
            releaseRead.countDown()
            assertEquals(Helper.Code.HISTORY_COMMITTED, winner.get(5, TimeUnit.SECONDS))
            assertEquals(1, f.reads)
            f.balanced()
        } finally { releaseRead.countDown(); pool.shutdownNow() }
    }

    @Test fun requiredReadFailuresAndThrowRejectBeforeHostMutation() {
        val bad = listOf<(Fixture) -> Unit>(
            { it.observation = { throw IllegalStateException("fake getter") } },
            { f -> f.observation = { f.sdk().copy(tripReadState = ActiveGuidanceReadState.READ_ERROR) } },
            { f -> f.observation = { f.sdk().copy(tripPresent = false, tripLocalReference = null) } },
            { f -> f.observation = { f.sdk().copy(tripLocalReference = Any()) } },
            { f -> f.observation = { f.sdk().copy(goal = failed()) } },
            { f -> f.observation = { f.sdk().copy(goal = v(goal.copy(poiId = failed()))) } },
            { f -> f.observation = { f.sdk().copy(vias = failed()) } },
            { f -> f.observation = { f.sdk().copy(vias = ActiveGuidanceRead.unsupported()) } },
            { f -> f.observation = { f.sdk().copy(configuration = config(priority = failed())) } },
            { f -> f.observation = { f.sdk().copy(configuration = config(avoid = failed())) } },
        )
        for (makeBad in bad) {
            val f = Fixture(); f.enter(); makeBad(f)
            assertEquals(Helper.Code.REQUIRED_READ_FAILED, f.associate().code)
            assertEquals(1, f.reads)
            assertEquals(H.Effect.CURRENT, f.hEffect())
            f.rejected()
        }
    }

    @Test fun sdkNullStopsAndOptionsRespectExistingAssociationSemantics() {
        val empty = Fixture(); empty.enter()
        empty.observation = { empty.sdk().copy(vias = absent()) }
        assertEquals(Helper.Code.HISTORY_COMMITTED, empty.associate().code)
        assertTrue(empty.cStart()); empty.balanced()

        val nonempty = Fixture(listOf(goal)); nonempty.enter()
        nonempty.observation = { nonempty.sdk().copy(vias = absent()) }
        assertEquals(Helper.Code.ASSOCIATION_FALSE, nonempty.associate().code)
        assertEquals(H.Effect.CLAIM_RETIRED, nonempty.hEffect())
        nonempty.rejected()

        val wrongOption = Fixture(); wrongOption.enter()
        wrongOption.observation = { wrongOption.sdk().copy(configuration = config(priority = v("OTHER"))) }
        assertEquals(Helper.Code.ASSOCIATION_FALSE, wrongOption.associate().code)
        wrongOption.rejected()

        val diagnostics = Fixture(); diagnostics.enter()
        assertEquals(Helper.Code.HISTORY_COMMITTED, diagnostics.associate().code)
        assertTrue(diagnostics.cStart()); diagnostics.balanced()
    }

    @Test fun postReadOriginalFreshnessAndEpochLossesRejectWithoutAssociation() {
        for (kind in listOf("HOST", "VIEW", "CLAIM", "LINEAGE", "GUIDANCE", "REVOKE", "END")) {
            val f = Fixture(); f.enter()
            f.onRead = {
                when (kind) {
                    "HOST" -> { f.originalCurrent = false; assertTrue(f.epoch.lose(E.Loss.HOST)) }
                    "VIEW" -> { f.originalCurrent = false; assertTrue(f.epoch.lose(E.Loss.VIEW)) }
                    "CLAIM" -> { f.originalCurrent = false; assertTrue(f.epoch.lose(E.Loss.CLAIM)) }
                    "LINEAGE" -> { f.originalCurrent = false; assertTrue(f.epoch.lose(E.Loss.LINEAGE)) }
                    "GUIDANCE" -> f.originalCurrent = false
                    "REVOKE" -> assertTrue(f.epoch.revoke())
                    "END" -> assertNotNull(f.epoch.claimEnd())
                }
            }
            assertEquals(Helper.Code.FRESHNESS_REFUSED, f.associate().code)
            assertEquals(H.Effect.CURRENT, f.hEffect())
            f.rejected()
        }
    }

    @Test fun staleBeforeBeginDoesNotOpenEventOrRead() {
        val f = Fixture(); f.enter(); f.originalCurrent = false
        assertEquals(Helper.Code.FRESHNESS_REFUSED, f.associate().code)
        assertEquals(0, f.reads)
        assertEquals(H.Effect.CURRENT, f.hEffect())
        f.rejected()
    }

    @Test fun actualClaimSupersessionDuringReadStopsBeforeBind() {
        val f = Fixture(); f.enter()
        f.onRead = {
            val replacement = f.process.beginLaunch(f.generation, f.root, f.host, f.owner) {
                f.owner.beginLaunch(goal, emptyList(), ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0))
            }
            assertTrue(replacement is H.Result.Applied)
        }
        val result = f.associate()
        assertEquals(Helper.Code.HOST_REFUSED, result.code)
        assertEquals(H.Effect.CLAIM_RETIRED, result.hostEffect)
        assertEquals(1, f.reads)
        f.rejected()
    }

    @Test fun actualHostRefusalsAreTypedWithoutHistory() {
        val cases = listOf<(Fixture) -> Helper.Original>(
            { f -> f.original.also { f.process.markInactive(f.generation) { } } },
            { f -> Helper.Original(f.process, f.generation, f.claim, f.root, Any(), f.owner,
                f.trip, f.guidance, f.view, f.lineage) },
            { f -> f.original.also { f.process.beginLaunch(f.generation, f.root, f.host, f.owner) {
                f.owner.beginLaunch(goal, emptyList(), ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0))
            } } },
            { f -> Helper.Original(f.process, f.generation, f.claim,
                requireNotNull(AppWideFactoryAdmission.isolatedTest().beginLegacyRoot(
                    AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH)),
                f.host, f.owner, f.trip, f.guidance, f.view, f.lineage) },
        )
        for (prepare in cases) {
            val f = Fixture(); f.enter()
            val original = prepare(f)
            val result = Helper.associate(f.binding, original, { f.reads++; f.sdk() }, { true })
            assertEquals(Helper.Code.HOST_REFUSED, result.code)
            assertNotEquals(H.Effect.CURRENT, result.hostEffect)
            assertEquals(0, f.reads)
            f.rejected()
        }
    }

    @Test fun falseAssociationRetiresExactClaimAndRejectsHistory() {
        val f = Fixture(); f.enter()
        f.observation = { f.sdk().copy(goal = v(goal.copy(katecX = v(999)))) }
        assertEquals(Helper.Code.ASSOCIATION_FALSE, f.associate().code)
        assertEquals(H.Effect.CLAIM_RETIRED, f.hEffect())
        f.rejected()
    }

    @Test fun d173MaxMinusTwoFalseAndMaxMinusThreeTrueThroughHelper() {
        for ((counter, success) in listOf(Long.MAX_VALUE - 2L to false,
            Long.MAX_VALUE - 3L to true)) {
            val f = Fixture(); f.enter(); f.owner.seedLiveCountersForTest(observation = counter)
            val result = f.associate()
            assertEquals(if (success) Helper.Code.HISTORY_COMMITTED else Helper.Code.ASSOCIATION_FALSE,
                result.code)
            assertEquals(if (success) H.Effect.CURRENT else H.Effect.CLAIM_RETIRED, f.hEffect())
            assertEquals(success, f.cStart())
            assertEquals(if (success) E.Start.COMMITTED else E.Start.REJECTED, f.epoch.inspect().start)
            assertEquals(if (success) E.Presentation.ACTIVE else E.Presentation.NOT_STARTED,
                f.epoch.inspect().presentation)
            f.balanced()
        }
    }

    @Test fun observableOrderAndNoExternalEffectsOnSuccess() {
        val f = Fixture(); f.enter()
        val trace = mutableListOf<String>()
        f.onFresh = {
            trace += if (f.reads == 0) "PRE" else "POST"
            assertTrue(f.owner.liveEventProcessingForTest() == (f.reads != 0))
            assertEquals(E.Start.IN_PROGRESS, f.epoch.inspect().start)
            assertFalse(f.cStart())
        }
        f.onRead = { trace += "READ"; assertEquals(E.Start.IN_PROGRESS, f.epoch.inspect().start) }
        assertEquals(Helper.Code.HISTORY_COMMITTED, f.associate().code)
        trace += "RETURN"
        assertEquals(listOf("PRE", "READ", "POST", "RETURN"), trace)
        assertEquals(E.Start.COMMITTED, f.epoch.inspect().start)
        assertEquals(E.Presentation.ACTIVE, f.epoch.inspect().presentation)
        assertTrue(f.cStart())
        assertEquals(H.Effect.CURRENT, f.hEffect())
        f.balanced()
        // There is no forwarding/UI/audio/root/B callback in the helper API.
    }

    @Test fun copiedReadRunsOutsideAllFourMonitors() {
        val f = Fixture(); f.enter()
        fun monitor(target: Any, name: String): Any = target.javaClass.getDeclaredField(name).run {
            isAccessible = true; get(target)
        }
        val c = monitor(f.realm, "lock")
        val e = monitor(f.epoch, "lock")
        val h = monitor(f.generation, "monitor")
        f.onRead = {
            assertFalse(Thread.holdsLock(c))
            assertFalse(Thread.holdsLock(e))
            assertFalse(Thread.holdsLock(h))
            assertFalse(Thread.holdsLock(f.owner))
        }
        assertEquals(Helper.Code.HISTORY_COMMITTED, f.associate().code)
        f.balanced()
    }

    @Test fun artificialPostReceiptLossAllowsHistoryButDeniesDelivery() {
        // Core bracket only: the production helper has no callback seam between bind and receipt.
        for (kind in listOf("HOST", "VIEW", "CLAIM", "LINEAGE", "END", "REVOKE")) {
            val f = Fixture(); f.enter()
            val start = requireNotNull(f.epoch.claimFirstStart())
            f.owner.beginLiveEvent("GUIDANCE_START_ENTRY")
            try {
                val bound = f.process.bind(f.generation, f.claim, f.root, f.host, f.owner) { exact, number ->
                    exact === f.owner && f.owner.isCurrentPendingLaunch(number, f.trip) &&
                        f.owner.onGuidanceStarted(f.trip, v(goal), v(emptyList()), config())
                }
                assertEquals(H.Result.Applied(true), bound)
                assertTrue(f.epoch.recordAssociationSucceeded(start))
                when (kind) {
                    "HOST" -> assertTrue(f.epoch.lose(E.Loss.HOST))
                    "VIEW" -> assertTrue(f.epoch.lose(E.Loss.VIEW))
                    "CLAIM" -> assertTrue(f.epoch.lose(E.Loss.CLAIM))
                    "LINEAGE" -> assertTrue(f.epoch.lose(E.Loss.LINEAGE))
                    "END" -> assertNotNull(f.epoch.claimEnd())
                    "REVOKE" -> assertTrue(f.epoch.revoke())
                }
                assertTrue(f.realm.observe(f.attempt, f.identity, C.Event.START_OBSERVED))
                assertTrue(f.epoch.commitStartHistory(start, true))
                assertEquals(E.Start.COMMITTED, f.epoch.inspect().start)
                assertNotEquals(E.Presentation.ACTIVE, f.epoch.inspect().presentation)
                assertNull(f.epoch.claimDelivery())
            } finally { f.owner.endLiveEvent() }
            f.balanced()
        }
    }

    @Test fun bindingAndOutcomeCarryOnlyBoundedCoreOrDiagnosticState() {
        val f = Fixture(); f.enter()
        assertEquals(Helper.Code.HISTORY_COMMITTED, f.associate().code)
        val fields = Helper.javaClass.declaredFields.filterNot { it.isSynthetic }
        assertTrue(fields.none { !java.lang.reflect.Modifier.isStatic(it.modifiers) })
        assertTrue(Helper.Outcome::class.java.declaredFields.none {
            it.type == E.StartClaim::class.java || it.type == ActiveGuidanceObservationState::class.java
        })
        f.balanced()
    }
}
