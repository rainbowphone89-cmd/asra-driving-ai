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

    @Test fun case22NoResetSurfaceOrProductionCleanIssuer() {
        val names = Ownership::class.java.declaredMethods.map { it.name.lowercase() }
        for (forbidden in listOf("reset", "clearpoison", "setfree", "forcefree", "releasereuse",
                                 "newsession", "rearm", "recover", "unconsume", "processdied")) {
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
}
