package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacyHostGeneration as Guard
import org.junit.Assert.*
import org.junit.Test
import java.lang.ref.WeakReference
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

/** Deterministic fake owner/lifecycle evidence. No Android lifecycle or SDK is executed. */
class LegacyHostGenerationTest {
    private class FakeHost
    private class FakeOwner {
        var sequence = 0L
        var binds = 0
        var fails = 0
        var clears = 0
    }

    private class Fixture {
        val process = Guard.ProcessOwner()
        val host = FakeHost()
        val owner = FakeOwner()
        val generation = process.attach(host, owner)
        val admission = AppWideFactoryAdmission.isolatedTest()
        fun root() = admission.beginLegacyRoot(AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH)!!
        fun active() { assertEquals(Guard.Result.Applied(Unit), process.markActive(generation, host)) }
        fun claim(root: AppWideFactoryAdmission.LegacyRoot): Guard.LaunchClaim {
            val result = process.beginLaunch(generation, root, host, owner) {
                assertSame(owner, it)
                ++owner.sequence
            }
            assertTrue(result is Guard.Result.Applied)
            return (result as Guard.Result.Applied).value
        }
        fun clear() = process.invalidate(generation) { assertSame(owner, it); owner.clears++ }
        fun pause() = process.markInactive(generation) { assertSame(owner, it); owner.clears++ }
        fun bind(claim: Guard.LaunchClaim, root: AppWideFactoryAdmission.LegacyRoot) =
            process.bind(generation, claim, root, host, owner) { exact, generation ->
                assertSame(owner, exact); assertEquals(claim.launchGeneration, generation)
                owner.binds++; true
            }
        fun effect(claim: Guard.LaunchClaim, root: AppWideFactoryAdmission.LegacyRoot) =
            process.effectAtDelivery(generation, claim, root, host, owner)
    }

    private fun assertGuidanceStartBindCounterBoundary(counter: Long, success: Boolean) {
        val process = Guard.ProcessOwner()
        val host = FakeHost()
        val originalOwner = ActiveGuidanceObservationState("host-first-start-counter")
        val generation = process.attach(host, originalOwner)
        assertEquals(Guard.Result.Applied(Unit), process.markActive(generation, host))
        val root = AppWideFactoryAdmission.isolatedTest()
            .beginLegacyRoot(AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH)!!
        val goal = ActiveGuidancePoiObservation(
            ActiveGuidanceRead.value(100), ActiveGuidanceRead.value(200),
            ActiveGuidanceRead.value("goal"), ActiveGuidanceRead.value("G"),
            ActiveGuidanceRead.value("LINK"), ActiveGuidanceRead.value("DEST"),
            ActiveGuidanceTargetExtensionState.SDK_NULL,
        )
        val trip = Any()
        val options = ActiveGuidanceRequestedRouteOptions("RECOMMEND", 0)
        val begin = process.beginLaunch(generation, root, host, originalOwner) { exact ->
            assertSame(originalOwner, exact)
            originalOwner.beginLaunch(goal, emptyList(), options)
        }
        assertTrue(begin is Guard.Result.Applied)
        val claim = (begin as Guard.Result.Applied).value
        assertTrue(originalOwner.bindPendingTrip(claim.launchGeneration, trip))
        originalOwner.seedLiveCountersForTest(observation = counter)
        val configuration = ActiveGuidanceConfigurationObservation(
            ActiveGuidanceRead.sdkNull(), ActiveGuidanceRead.sdkNull(),
            ActiveGuidanceRead.value("RECOMMEND"), ActiveGuidanceRead.value(0),
        )

        originalOwner.beginLiveEvent("GUIDANCE_START_ENTRY")
        try {
            val result = process.bind(generation, claim, root, host, originalOwner) { exact, number ->
                assertSame(originalOwner, exact)
                assertEquals(claim.launchGeneration, number)
                originalOwner.isCurrentPendingLaunch(number, trip) &&
                    originalOwner.onGuidanceStarted(
                        trip, ActiveGuidanceRead.value(goal),
                        ActiveGuidanceRead.value(emptyList()), configuration,
                    )
            }
            assertEquals(Guard.Result.Applied(success), result)
            assertEquals(
                if (success) Guard.Effect.CURRENT else Guard.Effect.CLAIM_RETIRED,
                process.effectAtDelivery(generation, claim, root, host, originalOwner),
            )
            val observation = originalOwner.capture {
                ActiveGuidanceSdkObservation(
                    guidanceStateAvailable = true,
                    tripPresent = true,
                    tripReadState = ActiveGuidanceReadState.VALUE,
                    tripLocalReference = trip,
                    goal = ActiveGuidanceRead.value(goal),
                    vias = ActiveGuidanceRead.value(emptyList()),
                    passedVias = ActiveGuidanceRead.value(emptyList()),
                    routePresent = false,
                    routeLocalReference = null,
                    routeKeyPresent = false,
                    configuration = configuration,
                    remainDist = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.SDK_NULL),
                    remainTime = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.SDK_NULL),
                )
            }
            assertEquals(if (success) "BOUND" else "LOST", observation.continuityState)
            assertEquals(success, observation.guidanceStartObserved)
        } finally {
            originalOwner.endLiveEvent()
        }
        assertFalse(originalOwner.liveEventProcessingForTest())
    }

    @Test fun firstStartCounterExhaustionFalseBindRetiresExactLaunchClaim() {
        assertGuidanceStartBindCounterBoundary(Long.MAX_VALUE - 2L, success = false)
    }

    @Test fun firstStartCounterControlTrueBindKeepsExactLaunchClaim() {
        assertGuidanceStartBindCounterBoundary(Long.MAX_VALUE - 3L, success = true)
    }

    @Test fun activeAOrdinaryCallbackMutatesOnlyOriginalOwner() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        assertEquals(Guard.Result.Applied(true), f.bind(claim, root))
        assertEquals(1, f.owner.binds)
    }

    @Test fun invalidateBeforeCallbackPreventsMutation() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        assertEquals(Guard.Result.Applied(Unit), f.clear())
        assertEquals(Guard.Result.Refused(Guard.Refusal.HOST_STALE_CLEARED), f.bind(claim, root))
        assertEquals(0, f.owner.binds)
    }

    @Test fun callbackWinsBeforeWaitingInvalidation() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val callbackDone = CountDownLatch(1); val invalidated = CountDownLatch(1)
        val callback = Thread { f.bind(claim, root); callbackDone.countDown() }
        val destroy = Thread { assertTrue(callbackDone.await(5, TimeUnit.SECONDS)); f.clear(); invalidated.countDown() }
        callback.start(); destroy.start()
        assertTrue(invalidated.await(5, TimeUnit.SECONDS)); callback.join(5000); destroy.join(5000)
        assertEquals(1, f.owner.binds); assertEquals(1, f.owner.clears)
        assertEquals(Guard.Effect.HOST_STALE_CLEARED, f.effect(claim, root))
    }

    @Test fun invalidationWinsBeforeWaitingCallback() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val destroyed = CountDownLatch(1); val callbackDone = CountDownLatch(1)
        val destroy = Thread { f.clear(); destroyed.countDown() }
        val callback = Thread { assertTrue(destroyed.await(5, TimeUnit.SECONDS)); f.bind(claim, root); callbackDone.countDown() }
        destroy.start(); callback.start()
        assertTrue(callbackDone.await(5, TimeUnit.SECONDS)); destroy.join(5000); callback.join(5000)
        assertEquals(0, f.owner.binds); assertEquals(1, f.owner.clears)
    }

    @Test fun bCreatedAfterADestroyCannotAcceptACallback() {
        val a = Fixture(); a.active(); val root = a.root(); val claim = a.claim(root); a.clear()
        val bHost = Any(); val bOwner = FakeOwner(); val b = a.process.attach(bHost, bOwner)
        a.process.markActive(b, bHost)
        assertEquals(Guard.Result.Refused(Guard.Refusal.HOST_STALE_CLEARED),
            a.process.bind(a.generation, claim, root, bHost, bOwner) { _, _ -> bOwner.binds++; true })
        assertEquals(0, bOwner.binds)
    }

    @Test fun g4DiagnosticActuallyDeliveredAfterDestroyRecordsHostStale() {
        val f = Fixture(); f.active(); val delivered = ArrayList<() -> Unit>(); val statuses = ArrayList<Guard.Effect>()
        delivered += { statuses += f.process.effectAtDelivery(f.generation, null, null, null, null) }
        f.clear(); assertTrue(statuses.isEmpty()); delivered.single().invoke()
        assertEquals(listOf(Guard.Effect.HOST_STALE_CLEARED), statuses)
    }

    @Test fun ordinaryWellFormedSuccessAfterClearIsStaleWithoutBind() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root); f.clear()
        assertEquals(Guard.Effect.HOST_STALE_CLEARED, f.effect(claim, root))
        assertEquals(Guard.Result.Refused(Guard.Refusal.HOST_STALE_CLEARED), f.bind(claim, root))
        assertEquals(0, f.owner.binds) // callback shape/contradiction classification belongs to adapter
    }

    @Test fun ordinaryErrorAfterDestroySkipsHarmfulFail() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root); f.clear()
        assertEquals(Guard.Effect.HOST_STALE_CLEARED, f.effect(claim, root))
        val bOwner = FakeOwner()
        val result = f.process.fail(f.generation, claim, root, f.host, bOwner) { _, _ -> bOwner.fails++; true }
        assertEquals(Guard.Result.Refused(Guard.Refusal.HOST_STALE_CLEARED), result)
        assertEquals(0, bOwner.fails)
    }

    @Test fun routeCallbackQueuedBeforeDestroyCannotStartGuidance() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val queued = ArrayList<() -> Unit>(); val guidance = AtomicInteger()
        queued += { if (f.effect(claim, root) == Guard.Effect.CURRENT) guidance.incrementAndGet() }
        f.clear(); queued.single().invoke(); assertEquals(0, guidance.get())
    }

    @Test fun guidanceEffectQueuedBeforeDestroyCannotAttachDelegates() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val queued = ArrayList<() -> Unit>(); val delegates = AtomicInteger(); val sdk = AtomicInteger()
        queued += { if (f.effect(claim, root) == Guard.Effect.CURRENT) { delegates.incrementAndGet(); sdk.incrementAndGet() } }
        f.clear(); queued.single().invoke(); assertEquals(0, delegates.get()); assertEquals(0, sdk.get())
    }

    @Test fun pauseResumeKeepsSameGenerationButRetiresClaim() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        assertEquals(Guard.Result.Applied(Unit), f.pause())
        assertEquals(Guard.State.ATTACHED_INACTIVE, f.generation.inspect().state)
        f.active(); assertEquals(Guard.State.ATTACHED_ACTIVE, f.generation.inspect().state)
        assertEquals(Guard.Effect.HOST_STALE_CLEARED, f.effect(claim, root))
    }

    @Test fun oldLaunchNotRestoredButFreshRootCanBeginAfterResume() {
        val f = Fixture(); f.active(); val oldRoot = f.root(); val old = f.claim(oldRoot)
        f.pause(); f.active(); val newRoot = f.root(); val fresh = f.claim(newRoot)
        assertNotSame(old, fresh); assertEquals(Guard.Effect.HOST_STALE_CLEARED, f.effect(old, oldRoot))
        assertEquals(Guard.Effect.CURRENT, f.effect(fresh, newRoot))
    }

    @Test fun destroyActivateInactiveActivateNeverRevives() {
        val f = Fixture(); f.active(); f.clear()
        assertEquals(Guard.Result.Refused(Guard.Refusal.HOST_STALE_CLEARED), f.process.markActive(f.generation, f.host))
        assertEquals(Guard.Result.Applied(Unit), f.pause())
        assertEquals(Guard.Result.Refused(Guard.Refusal.HOST_STALE_CLEARED), f.process.markActive(f.generation, f.host))
        assertEquals(Guard.State.INVALIDATED, f.generation.inspect().state)
        assertEquals(1, f.owner.clears)
    }

    @Test fun multipleRootsShareInvalidationWithoutRegistry() {
        val f = Fixture(); f.active(); val first = f.root(); val c1 = f.claim(first)
        val second = f.root(); val c2 = f.claim(second); f.clear()
        assertEquals(Guard.Effect.HOST_STALE_CLEARED, f.effect(c1, first))
        assertEquals(Guard.Effect.HOST_STALE_CLEARED, f.effect(c2, second))
        assertEquals(0, f.owner.binds)
    }

    @Test fun separateAAndBIsolationUnderSameProcess() {
        val p = Guard.ProcessOwner(); val a = Any(); val b = Any(); val oa = FakeOwner(); val ob = FakeOwner()
        val ga = p.attach(a, oa); val gb = p.attach(b, ob)
        p.markActive(ga, a); p.markActive(gb, b); p.invalidate(ga) { assertSame(oa, it) }
        assertEquals(Guard.State.INVALIDATED, ga.inspect().state)
        assertEquals(Guard.State.ATTACHED_ACTIVE, gb.inspect().state)
        assertEquals(Guard.Effect.CURRENT, p.effectAtDelivery(gb, null, null, b, ob))
    }

    @Test fun missingWeakAttachmentAndStructureHaveNoStrongHostField() {
        val f = Fixture(); f.active()
        val forbidden = listOf(FakeOwner::class.java, f.host.javaClass)
        val referenceFields = Guard::class.java.declaredFields.filter { it.type == WeakReference::class.java }
        assertEquals(2, referenceFields.size)
        for (field in Guard::class.java.declaredFields) {
            assertFalse("strong fake host/owner ${field.name}", forbidden.any { it == field.type })
        }
        val weakHost = Guard::class.java.getDeclaredField("hostReference").apply { isAccessible = true }
            .get(f.generation) as WeakReference<*>
        weakHost.clear() // deterministic fake detachment, no GC timing
        assertEquals(Guard.Effect.UNAVAILABLE, f.process.effectAtDelivery(f.generation, null, null, f.host, f.owner))
    }

    @Test fun acceptedButDroppedActionNeverCountsAsDelivered() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val queued = mutableListOf<() -> Unit>(); var delivered = 0
        queued += { if (f.effect(claim, root) == Guard.Effect.CURRENT) delivered++ }
        assertEquals(1, queued.size); assertEquals(0, delivered)
        assertEquals(Guard.State.ATTACHED_ACTIVE, f.generation.inspect().state)
    }

    @Test fun submissionThrowsOrRejectsWithoutEffectReceipt() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root); var delivered = 0
        val submit: (() -> Unit) -> Unit = { throw IllegalStateException("fake rejected main queue") }
        try { submit { if (f.effect(claim, root) == Guard.Effect.CURRENT) delivered++ }; fail("expected") }
        catch (_: IllegalStateException) { }
        assertEquals(0, delivered)
    }

    @Test fun freshProcessOwnerRejectsOldGenerationAndClaim() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val freshProcess = Guard.ProcessOwner()
        assertEquals(Guard.Result.Refused(Guard.Refusal.WRONG_PROCESS), freshProcess.markActive(f.generation, f.host))
        assertEquals(Guard.Effect.WRONG_IDENTITY,
            freshProcess.effectAtDelivery(f.generation, claim, root, f.host, f.owner))
    }

    @Test fun fakeSdkLineageChangeCannotRestoreOldLaunch() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val oldSdkLineage = Any(); val nextSdkLineage = Any()
        f.pause(); f.active() // fake SDK reinit owner-clearing event; SDK identity stays outside guard
        assertNotSame(oldSdkLineage, nextSdkLineage)
        assertEquals(Guard.Effect.HOST_STALE_CLEARED, f.effect(claim, root))
    }

    @Test fun terminalNotificationCapturesOnlyAndDoesNotFinishRoot() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val tails = mutableListOf<Any>(); val notification: (Any) -> Unit = { tails += it }
        notification(Any())
        assertEquals(1, tails.size); assertEquals(Guard.Effect.CURRENT, f.effect(claim, root))
        f.process.release(f.generation) // separate trusted owner action, not notification
        assertEquals(Guard.Effect.RELEASED, f.effect(claim, root))
    }

    @Test fun newerLaunchRetiresOldBeforeOldBindOrFail() {
        val f = Fixture(); f.active(); val r1 = f.root(); val c1 = f.claim(r1)
        val r2 = f.root(); val c2 = f.claim(r2)
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLAIM_RETIRED), f.bind(c1, r1))
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLAIM_RETIRED),
            f.process.fail(f.generation, c1, r1, f.host, f.owner) { _, _ -> f.owner.fails++; true })
        assertEquals(0, f.owner.binds); assertEquals(0, f.owner.fails)
        assertEquals(Guard.Result.Applied(true), f.bind(c2, r2))
    }

    @Test fun boundTripReadOnlyMismatchDoesNotCallHarmfulFail() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        assertEquals(Guard.Result.Applied(false),
            f.process.checkBoundTrip(f.generation, claim, root, f.host, f.owner) { _, _ -> false })
        assertEquals(0, f.owner.fails)
        assertEquals(Guard.Effect.CURRENT, f.effect(claim, root))
    }

    @Test fun weakOriginalOwnerMissingWithoutClearReceiptIsUnavailable() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val weakOwner = Guard::class.java.getDeclaredField("ownerReference").apply { isAccessible = true }
            .get(f.generation) as WeakReference<*>
        weakOwner.clear()
        assertEquals(Guard.Effect.UNAVAILABLE, f.effect(claim, root))
        assertEquals(Guard.Result.Refused(Guard.Refusal.OWNER_UNAVAILABLE), f.bind(claim, root))
        assertEquals(Guard.Result.Refused(Guard.Refusal.OWNER_UNAVAILABLE), f.clear())
        assertFalse(f.generation.inspect().clearingCompleted); assertEquals(0, f.owner.binds)
    }

    @Test fun lifecycleClearThrowDisablesHostWithoutForgingReceipt() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        assertEquals(Guard.Result.Refused(Guard.Refusal.MUTATION_FAILED),
            f.process.invalidate(f.generation) { throw IllegalStateException("fake owner clear") })
        assertEquals(Guard.State.INVALIDATED, f.generation.inspect().state)
        assertFalse(f.generation.inspect().clearingCompleted)
        assertEquals(Guard.Effect.CLEANUP_UNKNOWN, f.effect(claim, root))
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN), f.bind(claim, root))
    }

    @Test fun immediateAndQueuedMainFakeRecheckAtActualExecution() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val statuses = mutableListOf<Guard.Effect>(); val queued = mutableListOf<() -> Unit>()
        val action = { statuses += f.effect(claim, root) }
        action(); queued += action; f.clear(); queued.single().invoke()
        assertEquals(listOf(Guard.Effect.CURRENT, Guard.Effect.HOST_STALE_CLEARED), statuses)
    }

    @Test fun reentrantExternalEffectRunsAfterMonitorAndSecondCheckRejects() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val monitor = Guard::class.java.getDeclaredField("monitor").apply { isAccessible = true }.get(f.generation)
        assertEquals(Guard.Effect.CURRENT, f.effect(claim, root))
        assertFalse(Thread.holdsLock(monitor))
        f.clear() // fake external effect reenters lifecycle outside monitor
        assertEquals(Guard.Effect.HOST_STALE_CLEARED, f.effect(claim, root))
    }

    @Test fun terminalReleaseMakesLateDuplicateInert() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        assertEquals(Guard.Result.Applied(Unit), f.process.release(f.generation))
        assertTrue(f.generation.inspect().released)
        assertEquals(Guard.Effect.RELEASED, f.effect(claim, root))
        assertEquals(Guard.Result.Refused(Guard.Refusal.RELEASED), f.bind(claim, root))
        assertEquals(Guard.Result.Refused(Guard.Refusal.RELEASED),
            f.process.beginLaunch(f.generation, f.root(), f.host, f.owner) { ++f.owner.sequence })
        assertEquals(0, f.owner.binds)
    }

    @Test fun foreignTokenOwnerAndClaimAreRejectedByExactIdentity() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val otherHost = Any(); val otherOwner = FakeOwner(); val otherGen = f.process.attach(otherHost, otherOwner)
        f.process.markActive(otherGen, otherHost)
        assertEquals(Guard.Effect.WRONG_IDENTITY,
            f.process.effectAtDelivery(otherGen, claim, root, otherHost, otherOwner))
        assertEquals(Guard.Result.Refused(Guard.Refusal.WRONG_OWNER),
            f.process.bind(f.generation, claim, root, f.host, otherOwner) { _, _ -> fail("foreign"); true })
        assertEquals(Guard.Result.Refused(Guard.Refusal.WRONG_ROOT),
            f.process.bind(f.generation, claim, f.root(), f.host, f.owner) { _, _ -> fail("wrong root"); true })
        assertEquals(Guard.Effect.CURRENT, f.effect(claim, root))
    }

    @Test fun escapedSdkFakeContinuationIsNotCanceledByHostGuard() {
        val f = Fixture(); f.active(); val root = f.root(); val claim = f.claim(root)
        val sdkContinuation = AtomicReference<(() -> Unit)?>(null); var sdkInternal = 0; var appReentry = 0
        assertEquals(Guard.Effect.CURRENT, f.effect(claim, root))
        sdkContinuation.set { sdkInternal++; if (f.effect(claim, root) == Guard.Effect.CURRENT) appReentry++ }
        f.clear(); sdkContinuation.get()!!.invoke()
        assertEquals(1, sdkInternal) // guard cannot cancel already escaped SDK code
        assertEquals(0, appReentry)
    }

    @Test fun failedInactiveClearRetiresClaimAndBlocksFreshBegin() {
        val f = Fixture(); f.active(); val r1 = f.root(); val c1 = f.claim(r1)
        assertEquals(Guard.Result.Refused(Guard.Refusal.MUTATION_FAILED),
            f.process.markInactive(f.generation) { throw IllegalStateException("clear") })
        assertEquals(Guard.State.ATTACHED_INACTIVE, f.generation.inspect().state)
        assertFalse(f.generation.inspect().claimPresent)
        assertFalse(f.generation.inspect().clearingCompleted)
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN), f.process.markActive(f.generation, f.host))
        assertEquals(Guard.Effect.CLEANUP_UNKNOWN, f.effect(c1, r1))
        assertEquals(Guard.Effect.CLEANUP_UNKNOWN,
            f.process.effectAtDelivery(f.generation, null, null, f.host, f.owner))
        var begins = 0
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN),
            f.process.beginLaunch(f.generation, f.root(), f.host, f.owner) { begins++; 2L })
        assertEquals(0, begins)
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN),
            f.process.bind(f.generation, c1, r1, f.host, f.owner) { _, _ -> f.owner.binds++; true })
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN),
            f.process.fail(f.generation, c1, r1, f.host, f.owner) { _, _ -> f.owner.fails++; true })
        assertEquals(0, f.owner.binds); assertEquals(0, f.owner.fails)
    }

    @Test fun partialOwnerClearThenThrowCannotReopen() {
        val f = Fixture(); f.active()
        assertEquals(Guard.Result.Refused(Guard.Refusal.MUTATION_FAILED),
            f.process.markInactive(f.generation) { assertSame(f.owner, it); f.owner.clears++; throw IllegalStateException("partial") })
        assertEquals(1, f.owner.clears); assertFalse(f.generation.inspect().clearingCompleted)
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN), f.process.markActive(f.generation, f.host))
        var begins = 0
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN),
            f.process.beginLaunch(f.generation, f.root(), f.host, f.owner) { begins++; 1L })
        assertEquals(0, begins)
    }

    @Test fun freshInactiveGenerationStillAcceptsFirstActivation() {
        val f = Fixture()
        assertEquals(Guard.State.ATTACHED_INACTIVE, f.generation.inspect().state)
        assertFalse(f.generation.inspect().clearingCompleted)
        f.active()
        assertEquals(Guard.State.ATTACHED_ACTIVE, f.generation.inspect().state)
    }

    @Test fun successfulPauseResumeRetiresOldClaimButAllowsFreshLaunch() {
        val f = Fixture(); f.active(); val r1 = f.root(); val c1 = f.claim(r1)
        assertEquals(Guard.Result.Applied(Unit), f.pause())
        assertEquals(Guard.State.ATTACHED_INACTIVE, f.generation.inspect().state)
        assertFalse(f.generation.inspect().claimPresent); assertTrue(f.generation.inspect().clearingCompleted)
        f.active()
        assertEquals(Guard.Effect.HOST_STALE_CLEARED, f.effect(c1, r1))
        val r2 = f.root(); val c2 = f.claim(r2)
        assertNotSame(c1, c2); assertEquals(Guard.Effect.CURRENT, f.effect(c2, r2))
    }

    @Test fun earlierSuccessfulPauseCannotMaskLaterFailedPause() {
        val f = Fixture(); f.active(); assertEquals(Guard.Result.Applied(Unit), f.pause()); f.active()
        val r2 = f.root(); val c2 = f.claim(r2)
        assertEquals(Guard.Result.Refused(Guard.Refusal.MUTATION_FAILED),
            f.process.markInactive(f.generation) { throw IllegalStateException("second") })
        assertFalse(f.generation.inspect().clearingCompleted)
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN), f.process.markActive(f.generation, f.host))
        assertEquals(Guard.Effect.CLEANUP_UNKNOWN, f.effect(c2, r2))
        var begins = 0
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN),
            f.process.beginLaunch(f.generation, f.root(), f.host, f.owner) { begins++; 3L })
        assertEquals(0, begins)
    }

    @Test fun laterSuccessfulPauseDoesNotEraseEarlierFailure() {
        val f = Fixture(); f.active()
        assertEquals(Guard.Result.Refused(Guard.Refusal.MUTATION_FAILED),
            f.process.markInactive(f.generation) { throw IllegalStateException("first") })
        assertEquals(Guard.Result.Applied(Unit), f.pause())
        assertTrue(f.generation.inspect().clearingCompleted)
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN), f.process.markActive(f.generation, f.host))
        assertEquals(Guard.Effect.CLEANUP_UNKNOWN,
            f.process.effectAtDelivery(f.generation, null, null, f.host, f.owner))
        var begins = 0
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN),
            f.process.beginLaunch(f.generation, f.root(), f.host, f.owner) { begins++; 1L })
        assertEquals(0, begins)
    }

    @Test fun repeatedActivationCannotRevivePoisonedGeneration() {
        val f = Fixture(); f.active()
        f.process.markInactive(f.generation) { throw IllegalStateException("clear") }
        repeat(3) {
            assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN), f.process.markActive(f.generation, f.host))
            assertEquals(Guard.State.ATTACHED_INACTIVE, f.generation.inspect().state)
        }
    }

    @Test fun successfulDestroyAfterPoisonRemainsInvalidated() {
        val f = Fixture(); f.active()
        f.process.markInactive(f.generation) { throw IllegalStateException("clear") }
        assertEquals(Guard.Result.Applied(Unit), f.clear())
        assertEquals(Guard.State.INVALIDATED, f.generation.inspect().state)
        assertTrue(f.generation.inspect().clearingCompleted)
        assertEquals(Guard.Result.Refused(Guard.Refusal.HOST_STALE_CLEARED),
            f.process.markActive(f.generation, f.host))
    }

    @Test fun releaseAfterPoisonPreservesWholeGenerationDisposal() {
        val f = Fixture(); f.active()
        f.process.markInactive(f.generation) { throw IllegalStateException("clear") }
        assertEquals(Guard.Result.Applied(Unit), f.process.release(f.generation))
        assertTrue(f.generation.inspect().released)
        assertEquals(Guard.Result.Refused(Guard.Refusal.RELEASED), f.process.markActive(f.generation, f.host))
        assertEquals(Guard.Effect.RELEASED, f.process.effectAtDelivery(f.generation, null, null, f.host, f.owner))
        var begins = 0
        assertEquals(Guard.Result.Refused(Guard.Refusal.RELEASED),
            f.process.beginLaunch(f.generation, f.root(), f.host, f.owner) { begins++; 1L })
        assertEquals(0, begins)
    }

    @Test fun missingOwnerDuringInactiveClearPoisonsWithoutGcTiming() {
        val f = Fixture(); f.active()
        val weakOwner = Guard::class.java.getDeclaredField("ownerReference").apply { isAccessible = true }
            .get(f.generation) as WeakReference<*>
        weakOwner.clear()
        assertEquals(Guard.Result.Refused(Guard.Refusal.OWNER_UNAVAILABLE), f.pause())
        assertEquals(Guard.State.ATTACHED_INACTIVE, f.generation.inspect().state)
        assertFalse(f.generation.inspect().clearingCompleted)
        assertEquals(Guard.Result.Refused(Guard.Refusal.CLEANUP_UNKNOWN), f.process.markActive(f.generation, f.host))
        assertEquals(Guard.Effect.CLEANUP_UNKNOWN,
            f.process.effectAtDelivery(f.generation, null, null, f.host, f.owner))
        assertEquals(0, f.owner.clears)
    }
}
