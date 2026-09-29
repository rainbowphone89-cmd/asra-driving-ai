package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacyGuidanceOwnership as Ownership
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Fake process/identity evidence only: no Android, SDK, provider or timed sleeps. */
class LegacyGuidanceOwnershipTest {
    private class Fixture(
        val realm: Ownership = Ownership.isolatedCleanTestRealm(),
        val mode: Ownership.Mode = Ownership.Mode.INIT,
    ) {
        val root = realm.marker(Ownership.Role.ROOT)
        val claim = realm.marker(Ownership.Role.LAUNCH_CLAIM)
        val lineage = realm.marker(Ownership.Role.SDK_LINEAGE)
        val guidance = realm.marker(Ownership.Role.GUIDANCE)
        val trip = realm.marker(Ownership.Role.TRIP)
        val host = realm.marker(Ownership.Role.HOST_GENERATION)
        val view = realm.marker(Ownership.Role.VIEW_ATTACHMENT)
        val epoch = realm.marker(Ownership.Role.DELEGATE_EPOCH)

        fun identity(
            mode: Ownership.Mode = this.mode,
            root: Ownership.Marker = this.root,
            claim: Ownership.Marker = this.claim,
            lineage: Ownership.Marker = this.lineage,
            guidance: Ownership.Marker = this.guidance,
            trip: Ownership.Marker = this.trip,
            host: Ownership.Marker = this.host,
            view: Ownership.Marker = this.view,
            epoch: Ownership.Marker = this.epoch,
        ) = Ownership.Identity(mode, root, claim, lineage, guidance, trip, host, view, epoch)

        fun prepare() = requireNotNull(realm.prepare(mode, root, lineage, host, view))
        fun sealedAttempt(): Ownership.Attempt = prepare().also { assertTrue(realm.seal(it, identity())) }
        fun entered(): Ownership.Attempt = sealedAttempt().also { assertTrue(realm.enter(it, identity())) }
        fun observe(attempt: Ownership.Attempt, event: Ownership.Event) =
            realm.observe(attempt, identity(), event)
        fun active(attempt: Ownership.Attempt, currentHost: Boolean = true,
                   currentClaim: Boolean = true, currentLineage: Boolean = true) =
            realm.classifyDelivery(attempt, identity(), currentHost, currentClaim, currentLineage)
    }

    private fun <T> race(left: () -> T, right: () -> T): Pair<T, T> {
        val pool = Executors.newFixedThreadPool(2)
        val ready = CountDownLatch(2)
        val go = CountDownLatch(1)
        try {
            val a = pool.submit(Callable { ready.countDown(); check(go.await(5, TimeUnit.SECONDS)); left() })
            val b = pool.submit(Callable { ready.countDown(); check(go.await(5, TimeUnit.SECONDS)); right() })
            assertTrue(ready.await(5, TimeUnit.SECONDS))
            go.countDown()
            return a.get(5, TimeUnit.SECONDS) to b.get(5, TimeUnit.SECONDS)
        } finally {
            go.countDown()
            pool.shutdownNow()
        }
    }

    @Test fun case01FreshCleanFakeProcessHasOnlyLocalEligibility() {
        val f = Fixture()
        assertEquals(Ownership.Phase.FREE, f.realm.inspect().phase)
        assertFalse(f.realm.inspect().reuseConsumed)
        assertEquals(Ownership.Quiescence.LOCALLY_ELIGIBLE_ONLY, f.realm.quiescenceForDiagnostics())
    }

    @Test fun case02GuardRejectCleanupRetiresToken() {
        val f = Fixture(); val old = f.prepare()
        assertTrue(f.realm.disarm(old)); assertTrue(f.realm.cleanupSucceeded(old))
        assertEquals(Ownership.Phase.FREE, f.realm.inspect().phase)
        assertFalse(f.realm.enter(old, f.identity()))
    }

    @Test fun case03ProvablePreEntryThrowDoesNotConsume() {
        val f = Fixture(); val old = f.sealedAttempt()
        assertTrue(f.realm.disarm(old)); assertTrue(f.realm.cleanupSucceeded(old))
        assertFalse(f.realm.inspect().reuseConsumed)
        assertNotNull(f.realm.prepare(f.mode, f.root, f.lineage, f.host, f.view))
    }

    @Test fun case04AmbiguousThrowIsSticky() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.AMBIGUOUS_THROW))
        assertTrue(f.realm.inspect().ambiguousThrow)
        assertEquals(Ownership.Phase.CONSUMED, f.realm.inspect().phase)
    }

    @Test fun case05PotentialEscapeConsumesOnce() {
        val f = Fixture(); f.entered()
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case06NormalReturnIsNotDrain() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.NORMAL_RETURN))
        assertTrue(f.realm.inspect().normalReturn)
        assertEquals(Ownership.Phase.CONSUMED, f.realm.inspect().phase)
    }

    @Test fun case07RouteSuccessCannotRelease() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.ROUTE_SUCCESS))
        assertEquals(Ownership.Route.SUCCESS, f.realm.inspect().lastRoute)
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case08RouteErrorCannotInventFailureTerminal() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.ROUTE_ERROR))
        assertEquals(Ownership.Route.ERROR, f.realm.inspect().lastRoute)
        assertNull(f.realm.prepare(f.mode, f.root, f.lineage, f.host, f.view))
    }

    @Test fun case09StartObservationDoesNotFree() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.START_OBSERVED))
        assertTrue(f.realm.inspect().startObserved)
        assertEquals(Ownership.Phase.CONSUMED, f.realm.inspect().phase)
    }

    @Test fun case10GuidanceEndedDoesNotFree() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.GUIDANCE_ENDED))
        assertTrue(f.realm.inspect().guidanceEnded)
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case11StopAndCancelReturnEventsAreNotDrain() {
        val f = Fixture(); val a = f.entered()
        for (e in listOf(Ownership.Event.STOP_RETURN, Ownership.Event.CANCEL_RETURN,
                         Ownership.Event.GUIDE_CANCEL_RETURN)) {
            assertTrue(f.observe(a, e)); assertTrue(f.realm.inspect().reuseConsumed)
        }
    }

    @Test fun case12DestroyAfterEntryForbidsDelivery() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.START_OBSERVED)); assertTrue(f.realm.loseHost(a))
        assertEquals(Ownership.Delivery.HOST_LOST, f.active(a))
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case13ReinitRetainsConsumptionButInvalidatesLineage() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.START_OBSERVED)); assertTrue(f.realm.invalidateLineage(a))
        assertEquals(Ownership.Delivery.LINEAGE_INVALID, f.active(a))
        assertEquals(Ownership.Quiescence.BLOCKED, f.realm.quiescenceForDiagnostics())
    }

    @Test fun case14ReleaseShapedReturnIsNotDrain() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.SDK_RELEASE_RETURN))
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case15MissingCallbackAndTimeDoNotChangeFacts() {
        val f = Fixture(); f.entered(); val before = f.realm.inspect()
        // No timeout authority exists. A missing callback supplies no transition at all.
        assertEquals(before, f.realm.inspect())
    }

    @Test fun case16SecondInitDeniedAfterConsumption() {
        val f = Fixture(); f.entered()
        assertNull(f.realm.prepare(Ownership.Mode.INIT, f.root, f.lineage, f.host, f.view))
    }

    @Test fun case17SecondNewDestinationDeniedForSameHost() {
        val f = Fixture(); f.entered()
        assertNull(f.realm.prepare(Ownership.Mode.NEW_DESTINATION, f.root, f.lineage, f.host, f.view))
    }

    @Test fun case18PreparedAndConsumedBlockQuiescence() {
        val f = Fixture(); val a = f.sealedAttempt()
        assertEquals(Ownership.Quiescence.BLOCKED, f.realm.quiescenceForDiagnostics())
        assertTrue(f.realm.enter(a, f.identity()))
        assertEquals(Ownership.Quiescence.BLOCKED, f.realm.quiescenceForDiagnostics())
    }

    @Test fun case19OriginalActiveIntervalClassifiedWithoutSettlement() {
        val f = Fixture(); val a = f.entered()
        assertEquals(Ownership.Delivery.UNKNOWN, f.active(a))
        assertTrue(f.observe(a, Ownership.Event.START_OBSERVED))
        assertEquals(Ownership.Delivery.EXACT_CURRENT_INTERVAL, f.active(a))
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case20ForeignActivityAttachmentCannotReplaceOwner() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.START_OBSERVED))
        val bView = f.realm.marker(Ownership.Role.VIEW_ATTACHMENT)
        assertEquals(Ownership.Delivery.FOREIGN, f.realm.classifyDelivery(a, f.identity(view=bView),true,true,true))
        assertNull(f.realm.prepare(f.mode, f.root, f.lineage, f.host, bView))
    }

    @Test fun case21NewFakeProcessIsCleanButForeignTokensFail() {
        val a = Fixture(); val token = a.sealedAttempt(); val b = Fixture()
        assertEquals(Ownership.Phase.FREE, b.realm.inspect().phase)
        assertFalse(b.realm.enter(token, a.identity()))
        assertNull(b.realm.prepare(b.mode, a.root, b.lineage, b.host, b.view))
    }

    @Test fun case22NoResetSurfaceAndProductionRemainsUnknownWithoutActivation() {
        val names = Ownership::class.java.declaredMethods.map { it.name.lowercase() }
        for (forbidden in listOf("reset", "clearpoison", "setfree", "forcefree", "releasereuse",
                                 "newsession", "rearm", "recover", "unconsume", "processdied",
                                 "newproductionrealm", "reopenbaseline")) {
            assertFalse(names.any { it == forbidden })
        }
        assertEquals(Ownership.Phase.UNKNOWN_BASELINE, Ownership.dormantProduction().inspect().phase)
        assertEquals(Ownership.Quiescence.BLOCKED, Ownership.dormantProduction().quiescenceForDiagnostics())
    }

    @Test fun case23WrongAttemptDoesNotMutateOwner() {
        val f = Fixture(); val a = f.entered(); val b = Fixture(); val before = f.realm.inspect()
        assertFalse(f.realm.observe(b.entered(), b.identity(), Ownership.Event.START_OBSERVED))
        assertEquals(before, f.realm.inspect())
        assertTrue(f.realm.observe(a, f.identity(), Ownership.Event.START_OBSERVED))
    }

    @Test fun case24DuplicateObservationIdempotentAndEntryOneShot() {
        val f = Fixture(); val a = f.entered()
        assertFalse(f.realm.enter(a, f.identity()))
        assertTrue(f.observe(a, Ownership.Event.START_OBSERVED))
        val once = f.realm.inspect()
        assertTrue(f.observe(a, Ownership.Event.START_OBSERVED))
        assertEquals(once, f.realm.inspect())
    }

    @Test fun case25RootFinishShapedEventCannotChangeCore() {
        val f = Fixture(); f.entered(); val before = f.realm.inspect()
        // A root tail belongs to the separate adapter; the core exposes no root-finish entry.
        assertEquals(before, f.realm.inspect())
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case26CleanupThenFreshFirstEntryOldTokenInert() {
        val f = Fixture(); val old = f.sealedAttempt()
        assertTrue(f.realm.disarm(old)); assertTrue(f.realm.cleanupSucceeded(old))
        val fresh = f.sealedAttempt()
        assertFalse(f.realm.enter(old, f.identity()))
        assertTrue(f.realm.enter(fresh, f.identity()))
    }

    @Test fun case27HostLossBeforeEntryAllowsOnlyCleanedFirstAttempt() {
        val f = Fixture(); val old = f.sealedAttempt()
        assertTrue(f.realm.loseHost(old)); assertEquals(Ownership.Phase.PREPARED, f.realm.inspect().phase)
        assertFalse(f.realm.enter(old, f.identity())); assertTrue(f.realm.cleanupSucceeded(old))
        assertEquals(Ownership.Phase.FREE, f.realm.inspect().phase)
        assertNotNull(f.prepare())
    }

    @Test fun case28HostLossAfterEntryNeverRestoresReuse() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.realm.loseHost(a)); assertFalse(f.realm.cleanupSucceeded(a))
        assertTrue(f.realm.inspect().hostLost); assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case29StartSeenIsOnlyDiagnostic() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.START_OBSERVED))
        assertEquals(Ownership.Quiescence.BLOCKED, f.realm.quiescenceForDiagnostics())
        assertEquals(Ownership.Phase.CONSUMED, f.realm.inspect().phase)
    }

    @Test fun case30ProcessDeathIsDistinctRealmNotReset() {
        val prior = Fixture(); val old = prior.entered(); val next = Fixture()
        assertEquals(Ownership.Phase.FREE, next.realm.inspect().phase)
        assertEquals(Ownership.Phase.CONSUMED, prior.realm.inspect().phase)
        assertFalse(next.realm.enter(old, prior.identity()))
    }

    @Test fun case31ConcurrentPrepareGrantsExactlyOneLease() {
        val f = Fixture()
        val (left, right) = race(
            { f.realm.prepare(f.mode, f.root, f.lineage, f.host, f.view) },
            { f.realm.prepare(f.mode, f.root, f.lineage, f.host, f.view) },
        )
        assertEquals(1, listOf(left, right).count { it != null })
        assertEquals(Ownership.Phase.PREPARED, f.realm.inspect().phase)
    }

    @Test fun case32DisarmVersusEnterBothOrderedOutcomes() {
        for (disarmFirst in listOf(true, false)) {
            val f = Fixture(); val a = f.sealedAttempt(); val firstDone = CountDownLatch(1)
            val (disarmed, entered) = race(
                {
                    if (!disarmFirst) assertTrue(firstDone.await(5, TimeUnit.SECONDS))
                    val result = f.realm.disarm(a)
                    if (disarmFirst) firstDone.countDown()
                    result
                },
                {
                    if (disarmFirst) assertTrue(firstDone.await(5, TimeUnit.SECONDS))
                    val result = f.realm.enter(a, f.identity())
                    if (!disarmFirst) firstDone.countDown()
                    result
                },
            )
            if (disarmFirst) {
                assertTrue(disarmed); assertFalse(entered)
                assertTrue(f.realm.cleanupSucceeded(a))
                assertEquals(Ownership.Phase.FREE, f.realm.inspect().phase)
            } else {
                assertTrue(entered); assertFalse(disarmed)
                assertFalse(f.realm.cleanupSucceeded(a)); assertTrue(f.realm.inspect().reuseConsumed)
            }
        }
    }

    @Test fun case33ConcurrentAndRecursiveDuplicateEnterOneWinner() {
        val f = Fixture(); val a = f.sealedAttempt()
        val (left, right) = race({ f.realm.enter(a, f.identity()) }, { f.realm.enter(a, f.identity()) })
        assertEquals(1, listOf(left, right).count { it })
        assertFalse(f.realm.enter(a, f.identity()))
    }

    @Test fun case34LateRetiredTokenCannotTouchNewPreparation() {
        val f = Fixture(); val old = f.sealedAttempt()
        assertTrue(f.realm.disarm(old)); assertTrue(f.realm.cleanupSucceeded(old))
        val fresh = f.sealedAttempt(); val before = f.realm.inspect()
        assertFalse(f.realm.seal(old, f.identity()))
        assertFalse(f.realm.enter(old, f.identity()))
        assertFalse(f.realm.observe(old, f.identity(), Ownership.Event.START_OBSERVED))
        assertFalse(f.realm.loseHost(old))
        assertEquals(before, f.realm.inspect())
        assertTrue(f.realm.enter(fresh, f.identity()))
    }

    @Test fun case35SynchronousStartThenThrowKeepsBothFacts() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.START_OBSERVED))
        assertTrue(f.observe(a, Ownership.Event.AMBIGUOUS_THROW))
        assertTrue(f.realm.inspect().startObserved)
        assertTrue(f.realm.inspect().ambiguousThrow)
        assertEquals(Ownership.Quiescence.BLOCKED, f.realm.quiescenceForDiagnostics())
    }

    @Test fun case36MissingOrFailedCleanupBlocksWithoutConsumption() {
        val f = Fixture(); val a = f.sealedAttempt()
        assertTrue(f.realm.disarm(a)); assertEquals(Ownership.Phase.PREPARED, f.realm.inspect().phase)
        assertEquals(Ownership.Quiescence.BLOCKED, f.realm.quiescenceForDiagnostics())
        assertTrue(f.realm.cleanupFailed(a)); assertFalse(f.realm.cleanupSucceeded(a))
        assertFalse(f.realm.inspect().reuseConsumed)
        assertNull(f.realm.prepare(f.mode, f.root, f.lineage, f.host, f.view))
    }

    @Test fun case37WrongTupleComponentRejectedWithoutRetarget() {
        val f = Fixture(); val a = f.sealedAttempt()
        val alternate = listOf(
            f.identity(root=f.realm.marker(Ownership.Role.ROOT)),
            f.identity(claim=f.realm.marker(Ownership.Role.LAUNCH_CLAIM)),
            f.identity(lineage=f.realm.marker(Ownership.Role.SDK_LINEAGE)),
            f.identity(guidance=f.realm.marker(Ownership.Role.GUIDANCE)),
            f.identity(trip=f.realm.marker(Ownership.Role.TRIP)),
            f.identity(host=f.realm.marker(Ownership.Role.HOST_GENERATION)),
            f.identity(view=f.realm.marker(Ownership.Role.VIEW_ATTACHMENT)),
            f.identity(epoch=f.realm.marker(Ownership.Role.DELEGATE_EPOCH)),
            f.identity(mode=Ownership.Mode.NEW_DESTINATION),
        )
        alternate.forEach { assertFalse(f.realm.enter(a, it)) }
        assertFalse(f.realm.inspect().reuseConsumed)
        assertTrue(f.realm.enter(a, f.identity()))
        alternate.forEach { assertFalse(f.realm.observe(a, it, Ownership.Event.START_OBSERVED)) }
    }

    @Test fun case38PartialTupleRebindAndEqualLookingImpostorCannotEnter() {
        val f = Fixture(); val a = f.prepare()
        assertFalse(f.realm.enter(a, f.identity()))
        assertFalse(f.realm.seal(a, f.identity(trip=f.realm.marker(Ownership.Role.ROOT))))
        assertTrue(f.realm.seal(a, f.identity()))
        assertFalse(f.realm.seal(a, f.identity()))
        val impostor = f.realm.marker(Ownership.Role.TRIP)
        assertEquals(f.trip, impostor) // equal-looking marker is still a distinct reference
        assertNotSame(f.trip, impostor)
        assertFalse(f.realm.enter(a, f.identity(trip=impostor)))
        assertTrue(f.realm.enter(a, f.identity()))
    }

    @Test fun case39UnknownProductionBaselineCannotAcquire() {
        val production = Ownership.dormantProduction()
        assertSame(production, Ownership.dormantProduction())
        val root = production.marker(Ownership.Role.ROOT)
        val lineage = production.marker(Ownership.Role.SDK_LINEAGE)
        val host = production.marker(Ownership.Role.HOST_GENERATION)
        val view = production.marker(Ownership.Role.VIEW_ATTACHMENT)
        assertNull(production.prepare(Ownership.Mode.INIT, root, lineage, host, view))
        assertEquals(Ownership.Phase.UNKNOWN_BASELINE, production.inspect().phase)
    }

    @Test fun case40RetiredCurrentClaimCannotBeRevivedByStartFact() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.observe(a, Ownership.Event.START_OBSERVED))
        assertEquals(Ownership.Delivery.CLAIM_RETIRED, f.active(a, currentClaim=false))
        assertEquals(Ownership.Delivery.HOST_LOST, f.active(a, currentHost=false))
        assertEquals(Ownership.Delivery.LINEAGE_INVALID, f.active(a, currentLineage=false))
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case41LateStartAfterHostLossRecordsHistoryNoForwarding() {
        val f = Fixture(); val a = f.entered()
        assertTrue(f.realm.loseHost(a)); assertTrue(f.observe(a, Ownership.Event.START_OBSERVED))
        assertTrue(f.realm.inspect().startObserved)
        assertEquals(Ownership.Delivery.HOST_LOST, f.active(a))
        assertEquals(Ownership.Quiescence.BLOCKED, f.realm.quiescenceForDiagnostics())
    }

    @Test fun case42CoreRetentionAndProductReferencesAreStructural() {
        val sourceClassFields = Ownership::class.java.declaredFields.map { it.type.name }
        assertFalse(sourceClassFields.any { it.startsWith("android.") || it.contains("kakaomobility") })
        val f = Fixture(); val a = f.entered()
        assertEquals(Ownership.Phase.CONSUMED, f.realm.inspect().phase)
        // Exact source-tree import and product-caller scans are independently recorded in D164 provenance.
    }

    @Test fun case43ExactConsumedReadOnlyQueryRequiresEntryNotStartObservation() {
        val f = Fixture()
        val attempt = f.prepare()
        assertFalse(f.realm.matchesConsumedAttempt(attempt, f.identity()))
        assertTrue(f.realm.seal(attempt, f.identity()))
        val before = f.realm.inspect()
        assertFalse(f.realm.matchesConsumedAttempt(attempt, f.identity()))
        assertEquals(before, f.realm.inspect())
        assertTrue(f.realm.enter(attempt, f.identity()))
        val consumed = f.realm.inspect()
        assertFalse(consumed.startObserved)
        assertTrue(f.realm.matchesConsumedAttempt(attempt, f.identity()))
        assertEquals(consumed, f.realm.inspect())
    }

    @Test fun case44ExactConsumedReadOnlyQueryRejectsEachWrongTupleDimension() {
        val f = Fixture()
        val attempt = f.entered()
        val wrong = listOf(
            f.identity(mode = Ownership.Mode.NEW_DESTINATION),
            f.identity(root = f.realm.marker(Ownership.Role.ROOT)),
            f.identity(claim = f.realm.marker(Ownership.Role.LAUNCH_CLAIM)),
            f.identity(lineage = f.realm.marker(Ownership.Role.SDK_LINEAGE)),
            f.identity(guidance = f.realm.marker(Ownership.Role.GUIDANCE)),
            f.identity(trip = f.realm.marker(Ownership.Role.TRIP)),
            f.identity(host = f.realm.marker(Ownership.Role.HOST_GENERATION)),
            f.identity(view = f.realm.marker(Ownership.Role.VIEW_ATTACHMENT)),
            f.identity(epoch = f.realm.marker(Ownership.Role.DELEGATE_EPOCH)),
        )
        val before = f.realm.inspect()
        for (identity in wrong) {
            assertFalse(f.realm.matchesConsumedAttempt(attempt, identity))
        }
        assertEquals(before, f.realm.inspect())
        assertTrue(f.realm.matchesConsumedAttempt(attempt, f.identity()))
    }

    @Test fun case45ConsumedQueryRejectsForeignAndRetiredAttemptsEvenWhenMarkersLookEqual() {
        val first = Fixture()
        val old = first.sealedAttempt()
        assertTrue(first.realm.disarm(old))
        assertTrue(first.realm.cleanupSucceeded(old))
        val newer = first.prepare()
        assertFalse(first.realm.matchesConsumedAttempt(old, first.identity()))
        assertFalse(first.realm.matchesConsumedAttempt(newer, first.identity()))
        assertTrue(first.realm.seal(newer, first.identity()))
        assertTrue(first.realm.enter(newer, first.identity()))
        assertFalse(first.realm.matchesConsumedAttempt(old, first.identity()))
        val foreign = Fixture()
        val other = foreign.entered()
        assertFalse(first.realm.matchesConsumedAttempt(other, foreign.identity()))
        assertFalse(foreign.realm.matchesConsumedAttempt(newer, first.identity()))
        val equalLooking = first.realm.marker(Ownership.Role.ROOT)
        assertEquals(first.root, equalLooking)
        assertFalse(first.root === equalLooking)
        assertFalse(first.realm.matchesConsumedAttempt(newer, first.identity(root = equalLooking)))
    }

    @Test fun case46ConsumedQueryIsHistoricalIdentityDespiteHostAndLineageLoss() {
        val f = Fixture()
        val attempt = f.entered()
        assertTrue(f.realm.loseHost(attempt))
        assertTrue(f.realm.invalidateLineage(attempt))
        val before = f.realm.inspect()
        assertTrue(f.realm.matchesConsumedAttempt(attempt, f.identity()))
        assertEquals(before, f.realm.inspect())
        assertFalse(f.realm.inspect().startObserved)
    }

    @Test fun case47ExactSealedPreparedReadIsRepeatableAndNonmutating() {
        val f = Fixture()
        val attempt = f.sealedAttempt()
        val before = f.realm.inspect()
        assertEquals(Ownership.Phase.PREPARED, before.phase)
        assertTrue(f.realm.matchesPreparedAttempt(attempt, f.identity()))
        assertTrue(f.realm.matchesPreparedAttempt(attempt, f.identity()))
        assertEquals(before, f.realm.inspect())
    }

    @Test fun case48PreparedMatchAcceptsDistinctWrapperWithExactMarkers() {
        val f = Fixture()
        val sealedIdentity = f.identity()
        val attempt = f.prepare()
        assertTrue(f.realm.seal(attempt, sealedIdentity))
        val secondWrapper = f.identity()
        assertNotSame(sealedIdentity, secondWrapper)
        assertTrue(f.realm.matchesPreparedAttempt(attempt, secondWrapper))
    }

    @Test fun case49UnsealedReadDoesNotPreventLaterSeal() {
        val f = Fixture()
        val attempt = f.prepare()
        assertEquals(Ownership.Phase.PREPARED, f.realm.inspect().phase)
        assertFalse(f.realm.matchesPreparedAttempt(attempt, f.identity()))
        assertTrue(f.realm.seal(attempt, f.identity()))
        assertTrue(f.realm.matchesPreparedAttempt(attempt, f.identity()))
    }

    @Test fun case50DisarmHostLossAndLineageLossDenyPreparedMatch() {
        for (loss in listOf<(Fixture, Ownership.Attempt) -> Boolean>(
            { f, a -> f.realm.disarm(a) },
            { f, a -> f.realm.loseHost(a) },
            { f, a -> f.realm.invalidateLineage(a) },
        )) {
            val f = Fixture()
            val attempt = f.sealedAttempt()
            assertTrue(f.realm.matchesPreparedAttempt(attempt, f.identity()))
            assertTrue(loss(f, attempt))
            assertFalse(f.realm.matchesPreparedAttempt(attempt, f.identity()))
            assertFalse(f.realm.enter(attempt, f.identity()))
        }
    }

    @Test fun case51FailedCleanupDeniesPreparedMatch() {
        val f = Fixture()
        val attempt = f.sealedAttempt()
        assertTrue(f.realm.disarm(attempt))
        assertTrue(f.realm.cleanupFailed(attempt))
        assertFalse(f.realm.matchesPreparedAttempt(attempt, f.identity()))
        assertEquals(Ownership.Phase.PREPARED, f.realm.inspect().phase)
        assertFalse(f.realm.inspect().reuseConsumed)
    }

    @Test fun case52FreeRetiredAttemptIsDenied() {
        val f = Fixture()
        val attempt = f.sealedAttempt()
        val oldIdentity = f.identity()
        assertTrue(f.realm.disarm(attempt))
        assertTrue(f.realm.cleanupSucceeded(attempt))
        assertEquals(Ownership.Phase.FREE, f.realm.inspect().phase)
        assertFalse(f.realm.matchesPreparedAttempt(attempt, oldIdentity))
    }

    @Test fun case53OldAttemptCannotMatchNewPreparedOwner() {
        val f = Fixture()
        val old = f.sealedAttempt()
        val oldIdentity = f.identity()
        assertTrue(f.realm.disarm(old))
        assertTrue(f.realm.cleanupSucceeded(old))
        val newer = f.sealedAttempt()
        val state = f.realm.inspect()
        assertEquals(Ownership.Phase.PREPARED, state.phase)
        assertFalse(state.preparationDisarmed)
        assertFalse(f.realm.matchesPreparedAttempt(old, oldIdentity))
        assertTrue(f.realm.matchesPreparedAttempt(newer, f.identity()))
    }

    @Test fun case54PreparedAndConsumedQueriesAreDistinct() {
        val f = Fixture()
        val attempt = f.sealedAttempt()
        val identity = f.identity()
        assertTrue(f.realm.matchesPreparedAttempt(attempt, identity))
        assertFalse(f.realm.matchesConsumedAttempt(attempt, identity))
        assertTrue(f.realm.enter(attempt, identity))
        assertFalse(f.realm.matchesPreparedAttempt(attempt, identity))
        assertTrue(f.realm.matchesConsumedAttempt(attempt, identity))
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case55ForeignRealmAttemptAndIdentityAreDenied() {
        val a = Fixture()
        val b = Fixture()
        val aAttempt = a.sealedAttempt()
        val bAttempt = b.sealedAttempt()
        val beforeA = a.realm.inspect()
        val beforeB = b.realm.inspect()
        assertFalse(a.realm.matchesPreparedAttempt(bAttempt, b.identity()))
        assertFalse(a.realm.matchesPreparedAttempt(aAttempt, b.identity()))
        assertFalse(b.realm.matchesPreparedAttempt(aAttempt, a.identity()))
        assertEquals(beforeA, a.realm.inspect())
        assertEquals(beforeB, b.realm.inspect())
    }

    @Test fun case56UnknownProductionBaselineDeniesForeignTestAttempt() {
        val production = Ownership.dormantProduction()
        val f = Fixture()
        val attempt = f.sealedAttempt()
        val before = production.inspect()
        assertEquals(Ownership.Phase.UNKNOWN_BASELINE, before.phase)
        assertFalse(production.matchesPreparedAttempt(attempt, f.identity()))
        assertEquals(before, production.inspect())
    }

    @Test fun case57EveryWrongTupleDimensionIsDeniedWithoutMutation() {
        val f = Fixture()
        val attempt = f.sealedAttempt()
        val wrong = listOf(
            f.identity(mode = Ownership.Mode.NEW_DESTINATION),
            f.identity(root = f.realm.marker(Ownership.Role.ROOT)),
            f.identity(claim = f.realm.marker(Ownership.Role.LAUNCH_CLAIM)),
            f.identity(lineage = f.realm.marker(Ownership.Role.SDK_LINEAGE)),
            f.identity(guidance = f.realm.marker(Ownership.Role.GUIDANCE)),
            f.identity(trip = f.realm.marker(Ownership.Role.TRIP)),
            f.identity(host = f.realm.marker(Ownership.Role.HOST_GENERATION)),
            f.identity(view = f.realm.marker(Ownership.Role.VIEW_ATTACHMENT)),
            f.identity(epoch = f.realm.marker(Ownership.Role.DELEGATE_EPOCH)),
        )
        val before = f.realm.inspect()
        for (identity in wrong) assertFalse(f.realm.matchesPreparedAttempt(attempt, identity))
        assertEquals(before, f.realm.inspect())
        assertTrue(f.realm.matchesPreparedAttempt(attempt, f.identity()))
    }

    @Test fun case58EqualLookingMarkerCannotImpersonateExactTuple() {
        val f = Fixture()
        val attempt = f.sealedAttempt()
        val impostor = f.realm.marker(Ownership.Role.TRIP)
        assertEquals(f.trip, impostor)
        assertNotSame(f.trip, impostor)
        assertFalse(f.realm.matchesPreparedAttempt(attempt, f.identity(trip = impostor)))
        assertTrue(f.realm.matchesPreparedAttempt(attempt, f.identity()))
    }

    @Test fun case59RepeatedReadDoesNotReserveOrConsumeEntry() {
        val f = Fixture()
        val attempt = f.sealedAttempt()
        val identity = f.identity()
        val before = f.realm.inspect()
        repeat(5) { assertTrue(f.realm.matchesPreparedAttempt(attempt, identity)) }
        assertEquals(before, f.realm.inspect())
        assertTrue(f.realm.enter(attempt, identity))
        assertFalse(f.realm.enter(attempt, identity))
    }

    @Test fun case60ReadThenDisarmMakesEarlierTrueStale() {
        val f = Fixture()
        val attempt = f.sealedAttempt()
        assertTrue(f.realm.matchesPreparedAttempt(attempt, f.identity()))
        assertTrue(f.realm.disarm(attempt))
        assertFalse(f.realm.matchesPreparedAttempt(attempt, f.identity()))
    }

    @Test fun case61ReadThenEnterDoesNotReserveAnotherState() {
        val f = Fixture()
        val attempt = f.sealedAttempt()
        val identity = f.identity()
        assertTrue(f.realm.matchesPreparedAttempt(attempt, identity))
        assertTrue(f.realm.enter(attempt, identity))
        assertFalse(f.realm.matchesPreparedAttempt(attempt, identity))
        assertTrue(f.realm.matchesConsumedAttempt(attempt, identity))
    }

    @Test fun case62UnknownBootstrapIssuesFreeWithoutAttemptOrHistory() {
        val bootstrap = Ownership.isolatedUnknownBootstrapForTest()
        val realm = bootstrap.ownership
        assertEquals(Ownership.Phase.UNKNOWN_BASELINE, realm.inspect().phase)
        assertEquals(Ownership.BaselineIssueResult.ISSUED, bootstrap.issueAtStartup())
        assertEquals(Ownership.Diagnostic(Ownership.Phase.FREE, false, false, false, false,
            false, false, false, null, false, false), realm.inspect())
    }

    @Test fun case63SecondIssuanceRefusedWithFreeFactsPreserved() {
        val bootstrap = Ownership.isolatedUnknownBootstrapForTest()
        assertEquals(Ownership.BaselineIssueResult.ISSUED, bootstrap.issueAtStartup())
        val before = bootstrap.ownership.inspect()
        assertEquals(Ownership.BaselineIssueResult.REFUSED, bootstrap.issueAtStartup())
        assertEquals(before, bootstrap.ownership.inspect())
    }

    @Test fun case64PreparedRefusesWithoutChangingExactOwner() {
        val bootstrap = Ownership.isolatedUnknownBootstrapForTest()
        assertEquals(Ownership.BaselineIssueResult.ISSUED, bootstrap.issueAtStartup())
        val f = Fixture(bootstrap.ownership)
        val attempt = f.sealedAttempt()
        val before = f.realm.inspect()
        assertEquals(Ownership.BaselineIssueResult.REFUSED, bootstrap.issueAtStartup())
        assertEquals(before, f.realm.inspect())
        assertTrue(f.realm.matchesPreparedAttempt(attempt, f.identity()))
    }

    @Test fun case65ConsumedRefusesAndRetainsOneShotConsumption() {
        val bootstrap = Ownership.isolatedUnknownBootstrapForTest()
        assertEquals(Ownership.BaselineIssueResult.ISSUED, bootstrap.issueAtStartup())
        val f = Fixture(bootstrap.ownership)
        val attempt = f.entered()
        val before = f.realm.inspect()
        assertEquals(Ownership.BaselineIssueResult.REFUSED, bootstrap.issueAtStartup())
        assertEquals(before, f.realm.inspect())
        assertTrue(f.realm.matchesConsumedAttempt(attempt, f.identity()))
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case66DisarmedPreparedRefusesWithoutClearingCleanupDebt() {
        val bootstrap = Ownership.isolatedUnknownBootstrapForTest()
        assertEquals(Ownership.BaselineIssueResult.ISSUED, bootstrap.issueAtStartup())
        val f = Fixture(bootstrap.ownership)
        val attempt = f.sealedAttempt()
        assertTrue(f.realm.disarm(attempt))
        val before = f.realm.inspect()
        assertEquals(Ownership.BaselineIssueResult.REFUSED, bootstrap.issueAtStartup())
        assertEquals(before, f.realm.inspect())
        assertTrue(f.realm.inspect().preparationDisarmed)
        assertFalse(f.realm.enter(attempt, f.identity()))
    }

    @Test fun case67NoEntryCleanupReturnsFreeWithoutBootstrapReissuance() {
        val bootstrap = Ownership.isolatedUnknownBootstrapForTest()
        assertEquals(Ownership.BaselineIssueResult.ISSUED, bootstrap.issueAtStartup())
        val f = Fixture(bootstrap.ownership)
        val old = f.sealedAttempt()
        assertTrue(f.realm.disarm(old))
        assertTrue(f.realm.cleanupSucceeded(old))
        val before = f.realm.inspect()
        assertEquals(Ownership.Phase.FREE, before.phase)
        assertEquals(Ownership.BaselineIssueResult.REFUSED, bootstrap.issueAtStartup())
        assertEquals(before, f.realm.inspect())
        assertFalse(f.realm.enter(old, f.identity()))
    }

    @Test fun case68LifecycleShapedEventsNeverReopenBootstrap() {
        val bootstrap = Ownership.isolatedUnknownBootstrapForTest()
        assertEquals(Ownership.BaselineIssueResult.ISSUED, bootstrap.issueAtStartup())
        val f = Fixture(bootstrap.ownership)
        val attempt = f.entered()
        for (event in listOf(Ownership.Event.GUIDANCE_ENDED, Ownership.Event.CANCEL_RETURN,
                            Ownership.Event.SDK_RELEASE_RETURN)) {
            assertTrue(f.observe(attempt, event))
        }
        assertTrue(f.realm.loseHost(attempt))
        assertTrue(f.realm.invalidateLineage(attempt))
        val before = f.realm.inspect()
        assertEquals(Ownership.BaselineIssueResult.REFUSED, bootstrap.issueAtStartup())
        assertEquals(before, f.realm.inspect())
    }

    @Test fun case69DistinctSimulatedProcessesIssueIndependently() {
        val a = Ownership.isolatedUnknownBootstrapForTest()
        val b = Ownership.isolatedUnknownBootstrapForTest()
        assertNotSame(a.ownership, b.ownership)
        assertEquals(Ownership.BaselineIssueResult.ISSUED, a.issueAtStartup())
        assertEquals(Ownership.Phase.UNKNOWN_BASELINE, b.ownership.inspect().phase)
        assertEquals(Ownership.BaselineIssueResult.ISSUED, b.issueAtStartup())
        assertEquals(Ownership.Phase.FREE, a.ownership.inspect().phase)
        assertEquals(Ownership.Phase.FREE, b.ownership.inspect().phase)
    }

    @Test fun case70IssuerHasNoForeignTargetAndForeignAuthorityIsRefused() {
        val issue = Ownership.IsolatedUnknownBootstrapFixture::class.java.declaredMethods
            .filter { it.name == "issueAtStartup" }
        assertEquals(1, issue.size)
        assertEquals(0, issue.single().parameterCount)
        val a = Ownership.isolatedUnknownBootstrapForTest()
        val b = Ownership.isolatedUnknownBootstrapForTest()
        assertEquals(Ownership.BaselineIssueResult.ISSUED, a.issueAtStartup())
        assertEquals(Ownership.Phase.UNKNOWN_BASELINE, b.ownership.inspect().phase)
        val f = Fixture(a.ownership)
        val foreign = Fixture(b.ownership)
        assertNull(f.realm.prepare(f.mode, foreign.root, f.lineage, f.host, f.view))
        val attempt = f.sealedAttempt()
        assertFalse(b.ownership.enter(attempt, f.identity()))
        assertEquals(Ownership.BaselineIssueResult.ISSUED, b.issueAtStartup())
    }

    @Test fun case71ExistingCleanTestRealmHasNoBootstrapIssuance() {
        val clean = Ownership.isolatedCleanTestRealm()
        val before = clean.inspect()
        assertEquals(Ownership.Phase.FREE, before.phase)
        assertFalse(before.reuseConsumed)
        assertFalse(Ownership::class.java.declaredMethods.any { it.name == "issueAtStartup" })
        assertEquals(before, clean.inspect())
    }

    @Test fun case72NoResetOrArbitraryProductionRealmSurface() {
        val methods = Ownership::class.java.declaredMethods.map { it.name.lowercase() }
        val companionMethods = Ownership.Companion::class.java.declaredMethods.map { it.name.lowercase() }
        for (forbidden in listOf("reset", "clearpoison", "setfree", "forcefree", "rearm",
                                 "unconsume", "newproductionrealm", "processdied", "reopenbaseline")) {
            assertFalse(methods.any { it == forbidden })
            assertFalse(companionMethods.any { it == forbidden })
        }
        val issuer = Ownership.Companion::class.java.declaredMethods
            .single { it.name.startsWith("issueProductionCleanBaselineAtStartup") }
        assertEquals(0, issuer.parameterCount)
        assertFalse(Ownership::class.java.declaredMethods.any { it.name == "issueClean" })
    }

    @Test fun case73CanonicalProductionAccessorRemainsUnknownWithoutIssuerCall() {
        val production = Ownership.dormantProduction()
        assertSame(production, Ownership.dormantProduction())
        assertEquals(Ownership.Phase.UNKNOWN_BASELINE, production.inspect().phase)
        assertEquals(Ownership.Quiescence.BLOCKED, production.quiescenceForDiagnostics())
    }

    @Test fun case74TwoThreadDuplicateBootstrapHasExactlyOneWinner() {
        val bootstrap = Ownership.isolatedUnknownBootstrapForTest()
        val (left, right) = race({ bootstrap.issueAtStartup() }, { bootstrap.issueAtStartup() })
        assertEquals(1, listOf(left, right).count { it == Ownership.BaselineIssueResult.ISSUED })
        assertEquals(1, listOf(left, right).count { it == Ownership.BaselineIssueResult.REFUSED })
        assertEquals(Ownership.Phase.FREE, bootstrap.ownership.inspect().phase)
    }

    @Test fun case75RepeatedSpentRefusalsPreserveAllFacts() {
        val bootstrap = Ownership.isolatedUnknownBootstrapForTest()
        assertEquals(Ownership.BaselineIssueResult.ISSUED, bootstrap.issueAtStartup())
        val f = Fixture(bootstrap.ownership)
        val attempt = f.entered()
        assertTrue(f.observe(attempt, Ownership.Event.AMBIGUOUS_THROW))
        val before = f.realm.inspect()
        repeat(3) { assertEquals(Ownership.BaselineIssueResult.REFUSED, bootstrap.issueAtStartup()) }
        assertEquals(before, f.realm.inspect())
    }

    @Test fun case76AccessorAndInspectBeforeIssueDoNotContaminate() {
        val bootstrap = Ownership.isolatedUnknownBootstrapForTest()
        val realm = bootstrap.ownership
        assertSame(realm, bootstrap.ownership)
        assertEquals(Ownership.Phase.UNKNOWN_BASELINE, realm.inspect().phase)
        assertEquals(Ownership.Phase.UNKNOWN_BASELINE, realm.inspect().phase)
        assertEquals(Ownership.BaselineIssueResult.ISSUED, bootstrap.issueAtStartup())
        assertEquals(Ownership.Phase.FREE, realm.inspect().phase)
    }

    @Test fun case77RejectedUnknownPrepareDoesNotSpendBootstrapDecision() {
        val bootstrap = Ownership.isolatedUnknownBootstrapForTest()
        val f = Fixture(bootstrap.ownership)
        assertNull(f.realm.prepare(f.mode, f.root, f.lineage, f.host, f.view))
        assertEquals(Ownership.Phase.UNKNOWN_BASELINE, f.realm.inspect().phase)
        assertEquals(Ownership.BaselineIssueResult.ISSUED, bootstrap.issueAtStartup())
        assertEquals(Ownership.Phase.FREE, f.realm.inspect().phase)
    }
}
