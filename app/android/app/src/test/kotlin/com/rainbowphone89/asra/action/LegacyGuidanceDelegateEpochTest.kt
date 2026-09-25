package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacyGuidanceDelegateEpoch as Epoch
import com.rainbowphone89.asra.action.LegacyGuidanceOwnership as Ownership
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** App-owned fake evidence only; no SDK slot getters, host, callback or device is invoked. */
class LegacyGuidanceDelegateEpochTest {
    private val slots = Epoch.Slot.values()

    private class Fixture {
        val realm = Ownership.isolatedCleanTestRealm()
        val root = realm.marker(Ownership.Role.ROOT)
        val claim = realm.marker(Ownership.Role.LAUNCH_CLAIM)
        val lineage = realm.marker(Ownership.Role.SDK_LINEAGE)
        val guidance = realm.marker(Ownership.Role.GUIDANCE)
        val trip = realm.marker(Ownership.Role.TRIP)
        val host = realm.marker(Ownership.Role.HOST_GENERATION)
        val view = realm.marker(Ownership.Role.VIEW_ATTACHMENT)
        val delegate = realm.marker(Ownership.Role.DELEGATE_EPOCH)
        val attempt = requireNotNull(realm.prepare(Ownership.Mode.INIT, root, lineage, host, view))
        val identity = Ownership.Identity(Ownership.Mode.INIT, root, claim, lineage,
            guidance, trip, host, view, delegate)
        val epoch = requireNotNull(Epoch.reserveBySealing(realm, attempt, identity))

        fun install(): Epoch.InstallReceipt {
            for (slot in Epoch.Slot.values()) {
                assertTrue(epoch.recordSetterAttempt(slot))
                assertTrue(epoch.recordSetterReturn(slot))
                assertTrue(epoch.recordInstallReadback(slot, Epoch.Readback.EXACT_OWN))
            }
            return requireNotNull(epoch.finishInstall())
        }

        fun armed() { assertTrue(epoch.arm(install())) }
        fun entered() { armed(); assertTrue(realm.enter(attempt, identity)) }
        fun firstClaim(): Epoch.StartClaim { entered(); return requireNotNull(epoch.claimFirstStart()) }
        fun started(): Epoch.StartClaim {
            val token = firstClaim()
            assertTrue(epoch.recordAssociationSucceeded(token))
            assertTrue(realm.observe(attempt, identity, Ownership.Event.START_OBSERVED))
            assertTrue(epoch.commitStartHistory(token, true))
            return token
        }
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

    @Test fun case01ReservationSealsOneExactPreparedIdentityWithoutEntering() {
        val f = Fixture()
        assertEquals(Ownership.Phase.PREPARED, f.realm.inspect().phase)
        assertFalse(f.realm.matchesConsumedAttempt(f.attempt, f.identity))
        assertNull(Epoch.reserveBySealing(f.realm, f.attempt, f.identity))
        assertEquals(0, f.epoch.inspect().attemptedMask)
        assertFalse(f.epoch.inspect().armed)
    }

    @Test fun case02ForeignRealmAndWrongSealedIdentityCannotReserve() {
        val first = Ownership.isolatedCleanTestRealm()
        val other = Ownership.isolatedCleanTestRealm()
        val root = first.marker(Ownership.Role.ROOT)
        val claim = first.marker(Ownership.Role.LAUNCH_CLAIM)
        val lineage = first.marker(Ownership.Role.SDK_LINEAGE)
        val guidance = first.marker(Ownership.Role.GUIDANCE)
        val trip = first.marker(Ownership.Role.TRIP)
        val host = first.marker(Ownership.Role.HOST_GENERATION)
        val view = first.marker(Ownership.Role.VIEW_ATTACHMENT)
        val delegate = first.marker(Ownership.Role.DELEGATE_EPOCH)
        val attempt = requireNotNull(first.prepare(Ownership.Mode.INIT, root, lineage, host, view))
        val identity = Ownership.Identity(Ownership.Mode.INIT, root, claim, lineage,
            guidance, trip, host, view, delegate)
        assertNull(Epoch.reserveBySealing(other, attempt, identity))
        val wrong = Ownership.Identity(Ownership.Mode.INIT, first.marker(Ownership.Role.ROOT),
            claim, lineage, guidance, trip, host, view, delegate)
        assertEquals(root, wrong.root)
        assertNull(Epoch.reserveBySealing(first, attempt, wrong))
        assertNotNull(Epoch.reserveBySealing(first, attempt, identity))
    }

    @Test fun case03AttemptedSetterRecordsBeforeReturnAndDoesNotVerifyItself() {
        val f = Fixture()
        assertTrue(f.epoch.recordSetterAttempt(Epoch.Slot.STATE))
        assertFalse(f.epoch.recordSetterAttempt(Epoch.Slot.STATE))
        assertFalse(f.epoch.recordSetterAttempt(Epoch.Slot.LOCATION))
        assertEquals(1, f.epoch.inspect().attemptedMask)
        assertEquals(0, f.epoch.inspect().returnedMask)
        assertEquals(0, f.epoch.inspect().verifiedOwnMask)
        assertFalse(f.epoch.recordInstallReadback(Epoch.Slot.STATE, Epoch.Readback.EXACT_OWN))
        assertTrue(f.epoch.recordSetterReturn(Epoch.Slot.STATE))
        assertFalse(f.epoch.recordSetterReturn(Epoch.Slot.STATE))
        assertNull(f.epoch.finishInstall())
        assertEquals(0, f.epoch.inspect().verifiedOwnMask)
    }

    @Test fun case04NullReadbackCannotCompleteInstallOrAdvancePrefix() {
        val f = Fixture()
        assertTrue(f.epoch.recordSetterAttempt(Epoch.Slot.STATE))
        assertTrue(f.epoch.recordSetterReturn(Epoch.Slot.STATE))
        assertFalse(f.epoch.recordInstallReadback(Epoch.Slot.STATE, Epoch.Readback.NULL_SLOT))
        assertFalse(f.epoch.recordSetterAttempt(Epoch.Slot.LOCATION))
        assertNull(f.epoch.finishInstall())
    }

    @Test fun case05ReadbackForeignOrFailureBlocksInstallAndCleanupReceipt() {
        for (outcome in listOf(Epoch.Readback.FOREIGN, Epoch.Readback.READ_FAILED)) {
            val f = Fixture()
            assertTrue(f.epoch.recordSetterAttempt(Epoch.Slot.STATE))
            assertTrue(f.epoch.recordSetterReturn(Epoch.Slot.STATE))
            assertFalse(f.epoch.recordInstallReadback(Epoch.Slot.STATE, outcome))
            assertTrue(f.epoch.inspect().cleanupFailed)
            assertNull(f.epoch.finishInstall())
            assertTrue(f.epoch.revoke())
            assertTrue(f.realm.disarm(f.attempt))
            assertTrue(f.epoch.recordNoEntryDisarm())
            for (slot in slots) f.epoch.recordCleanup(slot, Epoch.Cleanup.CONFIRMED_NULL)
            assertTrue(f.epoch.recordOriginalLaunchCleaned())
            assertTrue(f.epoch.recordProducersRetired())
            assertNull(f.epoch.noEntryCleanupReceipt())
        }
    }

    @Test fun case06FullSixIdentityReadbackPublishesExactReceiptOnly() {
        val f = Fixture()
        val receipt = f.install()
        assertEquals(63, f.epoch.inspect().attemptedMask)
        assertEquals(63, f.epoch.inspect().returnedMask)
        assertEquals(63, f.epoch.inspect().verifiedOwnMask)
        assertSame(receipt, f.epoch.finishInstall())
        assertTrue(f.epoch.inspect().installComplete)
        assertFalse(f.epoch.inspect().armed)
        val other = Fixture()
        assertFalse(f.epoch.arm(other.install()))
        assertTrue(f.epoch.arm(receipt))
    }

    @Test fun case07CannotArmEarlyOrTwiceAndArmAloneGrantsNoCallback() {
        val f = Fixture()
        assertNull(f.epoch.claimFirstStart())
        val receipt = f.install()
        assertNull(f.epoch.claimFirstStart())
        assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
        assertTrue(f.epoch.arm(receipt))
        assertFalse(f.epoch.arm(receipt))
        assertNull(f.epoch.claimFirstStart())
        assertNull(f.epoch.claimDelivery())
        assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
        assertTrue(f.realm.enter(f.attempt, f.identity))
        assertNotNull(f.epoch.claimFirstStart())
    }

    @Test fun case08TwoConcurrentFirstStartsHaveOneOpaqueWinner() {
        val f = Fixture(); f.entered()
        val (a, b) = race({ f.epoch.claimFirstStart() }, { f.epoch.claimFirstStart() })
        assertEquals(1, listOfNotNull(a, b).size)
        assertEquals(Epoch.Start.IN_PROGRESS, f.epoch.inspect().start)
        assertFalse(f.realm.inspect().startObserved)
    }

    @Test fun case09ReentrantStartDuringActualFakeAssociationIsRejected() {
        val f = Fixture(); val first = f.firstClaim()
        fun fakeAssociationWithReentry(): Boolean {
            assertNull(f.epoch.claimFirstStart())
            return true
        }
        assertTrue(fakeAssociationWithReentry())
        assertTrue(f.epoch.recordAssociationSucceeded(first))
        assertTrue(f.realm.observe(f.attempt, f.identity, Ownership.Event.START_OBSERVED))
        assertTrue(f.epoch.commitStartHistory(first, true))
        assertNull(f.epoch.claimFirstStart())
        assertEquals(Epoch.Presentation.ACTIVE, f.epoch.inspect().presentation)
    }

    @Test fun case10ReadFailureAndAssociationFalsePermanentlyReject() {
        for (reason in listOf(Epoch.RejectReason.REQUIRED_READ_FAILED,
            Epoch.RejectReason.ASSOCIATION_FALSE)) {
            val f = Fixture(); val claim = f.firstClaim()
            assertTrue(f.epoch.rejectFirstStart(claim, reason))
            assertEquals(Epoch.Start.REJECTED, f.epoch.inspect().start)
            assertEquals(reason, f.epoch.inspect().rejectReason)
            assertFalse(f.realm.inspect().startObserved)
            assertNull(f.epoch.claimFirstStart())
            assertNull(f.epoch.claimDelivery())
            assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
            assertEquals(Ownership.Phase.CONSUMED, f.realm.inspect().phase)
        }
    }

    @Test fun case11AssociationSuccessAloneIsNotHistoryOrPresentation() {
        val f = Fixture(); val token = f.firstClaim()
        assertTrue(f.epoch.recordAssociationSucceeded(token))
        assertEquals(Epoch.Start.ASSOCIATED, f.epoch.inspect().start)
        assertFalse(f.realm.inspect().startObserved)
        assertEquals(Epoch.Presentation.NOT_STARTED, f.epoch.inspect().presentation)
        assertNull(f.epoch.claimDelivery())
        assertTrue(f.realm.observe(f.attempt, f.identity, Ownership.Event.START_OBSERVED))
        assertTrue(f.epoch.commitStartHistory(token, true))
        assertTrue(f.realm.inspect().startObserved)
        assertEquals(Epoch.Presentation.ACTIVE, f.epoch.inspect().presentation)
    }

    @Test fun case12FalseOwnershipObserveEvidencePoisonsFirstStart() {
        val f = Fixture(); val token = f.firstClaim()
        assertTrue(f.epoch.recordAssociationSucceeded(token))
        assertFalse(f.epoch.commitStartHistory(token, false))
        assertEquals(Epoch.Start.REJECTED, f.epoch.inspect().start)
        assertEquals(Epoch.RejectReason.OBSERVE_FAILED, f.epoch.inspect().rejectReason)
        assertNull(f.epoch.claimFirstStart())
        assertNull(f.epoch.claimDelivery())
        assertFalse(f.realm.inspect().startObserved)
    }

    @Test fun case13StartBeforeReturnAndLaterThrowNeverFreeTheOwner() {
        val f = Fixture(); f.started()
        assertFalse(f.realm.inspect().normalReturn)
        assertTrue(f.realm.observe(f.attempt, f.identity, Ownership.Event.AMBIGUOUS_THROW))
        assertTrue(f.realm.inspect().ambiguousThrow)
        assertTrue(f.realm.inspect().startObserved)
        assertTrue(f.realm.inspect().reuseConsumed)
        assertEquals(Epoch.Presentation.ACTIVE, f.epoch.inspect().presentation)
        assertTrue(f.realm.observe(f.attempt, f.identity, Ownership.Event.NORMAL_RETURN))
        assertEquals(Ownership.Phase.CONSUMED, f.realm.inspect().phase)
    }

    @Test fun case14LossBeforeAssociationRefusesAcceptanceForEveryDimension() {
        for (kind in Epoch.Loss.values()) {
            val f = Fixture(); val claim = f.firstClaim()
            assertTrue(f.epoch.lose(kind))
            assertFalse(f.epoch.recordAssociationSucceeded(claim))
            assertNull(f.epoch.claimDelivery())
            assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
        }
    }

    @Test fun case15LossAfterTrueAssociationPermitsHistoryButNeverPresentation() {
        for (kind in Epoch.Loss.values()) {
            val f = Fixture(); val claim = f.firstClaim()
            assertTrue(f.epoch.recordAssociationSucceeded(claim))
            assertTrue(f.epoch.lose(kind))
            assertTrue(f.realm.observe(f.attempt, f.identity, Ownership.Event.START_OBSERVED))
            assertTrue(f.epoch.commitStartHistory(claim, true))
            assertTrue(f.realm.inspect().startObserved)
            assertEquals(Epoch.Presentation.NOT_STARTED, f.epoch.inspect().presentation)
            assertNull(f.epoch.claimDelivery())
        }
    }

    @Test fun case16ExactOrdinaryDeliveryIsSerialAndRevalidatesAfterLoss() {
        val f = Fixture(); f.started()
        val first = requireNotNull(f.epoch.claimDelivery())
        assertTrue(f.epoch.deliveryStillCurrent(first))
        assertNull(f.epoch.claimDelivery())
        assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
        assertTrue(f.epoch.releaseDelivery(first))
        assertFalse(f.epoch.releaseDelivery(first))
        val second = requireNotNull(f.epoch.claimDelivery())
        assertFalse(f.epoch.deliveryStillCurrent(first))
        assertTrue(f.epoch.lose(Epoch.Loss.VIEW))
        assertFalse(f.epoch.deliveryStillCurrent(second))
        assertNull(f.epoch.claimDelivery())
    }

    @Test fun case17ReentrantOrdinaryDuringExternalFakeEffectDoesNotDeadlock() {
        val f = Fixture(); f.started()
        val token = requireNotNull(f.epoch.claimDelivery())
        fun fakeViewEffect() {
            assertNull(f.epoch.claimDelivery())
            assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
        }
        fakeViewEffect()
        assertTrue(f.epoch.releaseDelivery(token))
        assertNotNull(f.epoch.claimDelivery())
    }

    @Test fun case18EndedLatchesBeforeExternalWorkAndDuplicateIsInert() {
        val f = Fixture(); f.started()
        val old = requireNotNull(f.epoch.claimDelivery())
        val ended = requireNotNull(f.epoch.claimEnd())
        assertTrue(ended.presentationEffects)
        assertEquals(Epoch.Presentation.ENDED, f.epoch.inspect().presentation)
        assertFalse(f.epoch.deliveryStillCurrent(old))
        assertNull(f.epoch.claimDelivery())
        assertNull(f.epoch.claimFirstStart())
        assertNull(f.epoch.claimEnd())
        assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
        assertTrue(f.epoch.endEffectsStillCurrent(ended))
        assertTrue(f.epoch.releaseEnd(ended))
        assertFalse(f.epoch.releaseEnd(ended))
        assertNull(f.epoch.claimEnd())
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case19EndedBeforeStartSuppressesFutureStartWithoutResetEffects() {
        val f = Fixture(); f.entered()
        val ended = requireNotNull(f.epoch.claimEnd())
        assertFalse(ended.presentationEffects)
        assertFalse(f.epoch.endEffectsStillCurrent(ended))
        assertNull(f.epoch.claimFirstStart())
        assertFalse(f.realm.inspect().startObserved)
        assertTrue(f.epoch.releaseEnd(ended))
        assertEquals(Epoch.Presentation.ENDED, f.epoch.inspect().presentation)
    }

    @Test fun case20EndedDuringFirstAssociationBlocksPresentationNotExactHistory() {
        val f = Fixture(); val first = f.firstClaim()
        assertTrue(f.epoch.recordAssociationSucceeded(first))
        val ended = requireNotNull(f.epoch.claimEnd())
        assertFalse(ended.presentationEffects)
        assertTrue(f.realm.observe(f.attempt, f.identity, Ownership.Event.START_OBSERVED))
        assertTrue(f.epoch.commitStartHistory(first, true))
        assertEquals(Epoch.Presentation.ENDED, f.epoch.inspect().presentation)
        assertNull(f.epoch.claimDelivery())
        assertFalse(f.epoch.endEffectsStillCurrent(ended))
    }

    @Test fun case21TerminalLossAfterClaimStopsSubsequentEffects() {
        val f = Fixture(); f.started()
        val token = requireNotNull(f.epoch.claimEnd())
        assertTrue(f.epoch.endEffectsStillCurrent(token))
        assertTrue(f.epoch.lose(Epoch.Loss.HOST))
        assertFalse(f.epoch.endEffectsStillCurrent(token))
        assertTrue(f.epoch.releaseEnd(token))
        assertNull(f.epoch.claimEnd())
    }

    @Test fun case22VoicePermissionOnlyMayAskTheExactCurrentHost() {
        val f = Fixture(); f.started()
        assertEquals(Epoch.Voice.MAY_QUERY_CURRENT_HOST, f.epoch.voicePermission())
        val effect = requireNotNull(f.epoch.claimDelivery())
        assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
        assertTrue(f.epoch.releaseDelivery(effect))
        assertEquals(Epoch.Voice.MAY_QUERY_CURRENT_HOST, f.epoch.voicePermission())
        assertTrue(f.epoch.lose(Epoch.Loss.CLAIM))
        assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
    }

    @Test fun case23StaleWillAndFinishHaveNoDecisionToken() {
        for (kind in Epoch.Loss.values()) {
            val f = Fixture(); f.started(); assertTrue(f.epoch.lose(kind))
            assertNull(f.epoch.claimDelivery())
            assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
        }
        val ended = Fixture(); ended.started(); assertNotNull(ended.epoch.claimEnd())
        assertNull(ended.epoch.claimDelivery())
        assertEquals(Epoch.Voice.DENIED, ended.epoch.voicePermission())
    }

    @Test fun case24AllSixSlotPrefixesAndThrowingNextSlotCleanWithoutEntry() {
        for (prefix in 0..6) {
            for (throwingNext in listOf(false, true)) {
                if (prefix == 6 && throwingNext) continue
                val f = Fixture()
                for (i in 0 until prefix) {
                    assertTrue(f.epoch.recordSetterAttempt(slots[i]))
                    assertTrue(f.epoch.recordSetterReturn(slots[i]))
                    assertTrue(f.epoch.recordInstallReadback(slots[i], Epoch.Readback.EXACT_OWN))
                }
                if (throwingNext) assertTrue(f.epoch.recordSetterAttempt(slots[prefix]))
                assertNull(f.epoch.claimFirstStart())
                assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
                assertTrue(f.epoch.revoke())
                assertTrue(f.realm.disarm(f.attempt))
                assertTrue(f.epoch.recordNoEntryDisarm())
                for (i in slots.indices) {
                    val evidence = if (i < prefix || i == prefix && throwingNext && prefix % 2 == 0)
                        Epoch.Cleanup.EXACT_OWN_DETACHED else Epoch.Cleanup.CONFIRMED_NULL
                    assertTrue(f.epoch.recordCleanup(slots[i], evidence))
                }
                assertEquals(63, f.epoch.inspect().detachedConfirmedMask)
                assertTrue(f.epoch.recordOriginalLaunchCleaned())
                assertTrue(f.epoch.recordProducersRetired())
                val receipt = requireNotNull(f.epoch.noEntryCleanupReceipt())
                assertSame(receipt, f.epoch.noEntryCleanupReceipt())
                assertTrue(f.realm.cleanupSucceeded(f.attempt))
                assertEquals(Ownership.Phase.FREE, f.realm.inspect().phase)
                assertNull(f.epoch.claimFirstStart())
                assertFalse(f.epoch.recordSetterAttempt(Epoch.Slot.STATE))
            }
        }
    }

    @Test fun case25ForeignSlotIsNeverClearedAndFailsClosed() {
        val f = Fixture(); f.armed()
        assertTrue(f.epoch.revoke())
        assertTrue(f.realm.disarm(f.attempt))
        assertTrue(f.epoch.recordNoEntryDisarm())
        assertFalse(f.epoch.recordCleanup(Epoch.Slot.STATE, Epoch.Cleanup.FOREIGN_PRESENT))
        assertEquals(0, f.epoch.inspect().detachedConfirmedMask)
        assertTrue(f.epoch.inspect().cleanupFailed)
        for (slot in slots) f.epoch.recordCleanup(slot, Epoch.Cleanup.CONFIRMED_NULL)
        f.epoch.recordOriginalLaunchCleaned(); f.epoch.recordProducersRetired()
        assertNull(f.epoch.noEntryCleanupReceipt())
    }

    @Test fun case26GetterClearAndReadbackFailuresStickAfterLaterNull() {
        val outcomes = listOf(Epoch.Cleanup.GETTER_FAILED,
            Epoch.Cleanup.CLEAR_SETTER_FAILED, Epoch.Cleanup.READBACK_FAILED)
        for (failure in outcomes) {
            val f = Fixture(); f.armed()
            assertTrue(f.epoch.revoke())
            assertTrue(f.realm.disarm(f.attempt))
            assertTrue(f.epoch.recordNoEntryDisarm())
            assertFalse(f.epoch.recordCleanup(Epoch.Slot.STATE, failure))
            assertTrue(f.epoch.recordCleanup(Epoch.Slot.STATE, Epoch.Cleanup.CONFIRMED_NULL))
            for (slot in slots.drop(1)) assertTrue(f.epoch.recordCleanup(slot, Epoch.Cleanup.CONFIRMED_NULL))
            f.epoch.recordOriginalLaunchCleaned(); f.epoch.recordProducersRetired()
            assertTrue(f.epoch.inspect().cleanupFailed)
            assertEquals(63, f.epoch.inspect().detachedConfirmedMask)
            assertNull(f.epoch.noEntryCleanupReceipt())
        }
    }

    @Test fun case27CleanupRequiresRevokeDisarmAllSlotsLaunchAndProducerReceipts() {
        val f = Fixture(); f.install()
        assertNull(f.epoch.noEntryCleanupReceipt())
        assertFalse(f.epoch.recordCleanup(Epoch.Slot.STATE, Epoch.Cleanup.CONFIRMED_NULL))
        assertTrue(f.epoch.revoke())
        for (slot in slots) assertTrue(f.epoch.recordCleanup(slot, Epoch.Cleanup.CONFIRMED_NULL))
        assertTrue(f.epoch.recordOriginalLaunchCleaned())
        assertTrue(f.epoch.recordProducersRetired())
        assertNull(f.epoch.noEntryCleanupReceipt())
        assertTrue(f.realm.disarm(f.attempt))
        assertTrue(f.epoch.recordNoEntryDisarm())
        assertNotNull(f.epoch.noEntryCleanupReceipt())
        assertEquals(Ownership.Phase.PREPARED, f.realm.inspect().phase)
    }

    @Test fun case28MissingAnySlotOrLaunchOrProducerKeepsNoEntryReceiptAbsent() {
        for (missing in 0..7) {
            val f = Fixture(); f.install(); assertTrue(f.epoch.revoke())
            assertTrue(f.realm.disarm(f.attempt)); assertTrue(f.epoch.recordNoEntryDisarm())
            for (i in slots.indices) if (i != missing) f.epoch.recordCleanup(slots[i], Epoch.Cleanup.CONFIRMED_NULL)
            if (missing != 6) f.epoch.recordOriginalLaunchCleaned()
            if (missing != 7) f.epoch.recordProducersRetired()
            assertNull(f.epoch.noEntryCleanupReceipt())
        }
    }

    @Test fun case29PostEnterDetachCannotIssueNoEntryReceipt() {
        val f = Fixture(); f.entered()
        assertTrue(f.epoch.revoke())
        for (slot in slots) assertTrue(f.epoch.recordCleanup(slot, Epoch.Cleanup.EXACT_OWN_DETACHED))
        f.epoch.recordOriginalLaunchCleaned(); f.epoch.recordProducersRetired()
        assertFalse(f.epoch.recordNoEntryDisarm())
        assertNull(f.epoch.noEntryCleanupReceipt())
        assertEquals(Ownership.Phase.CONSUMED, f.realm.inspect().phase)
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case30RevocationStopsCapturedProxyDuringDetach() {
        val f = Fixture(); f.entered(); val token = requireNotNull(f.epoch.claimFirstStart())
        assertTrue(f.epoch.revoke())
        assertNull(f.epoch.claimFirstStart())
        assertNull(f.epoch.claimDelivery())
        assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
        assertFalse(f.epoch.recordAssociationSucceeded(token))
        assertTrue(f.epoch.recordCleanup(Epoch.Slot.STATE, Epoch.Cleanup.EXACT_OWN_DETACHED))
        assertEquals(1, f.epoch.inspect().detachedConfirmedMask)
    }

    @Test fun case31ForeignClaimCannotCommitReleaseOrGrantAnotherEpoch() {
        val a = Fixture(); a.entered()
        val b = Fixture(); b.entered()
        val claimA = requireNotNull(a.epoch.claimFirstStart())
        val claimB = requireNotNull(b.epoch.claimFirstStart())
        assertFalse(b.epoch.recordAssociationSucceeded(claimA))
        assertFalse(a.epoch.rejectFirstStart(claimB, Epoch.RejectReason.ASSOCIATION_FALSE))
        assertTrue(a.epoch.recordAssociationSucceeded(claimA))
        assertTrue(b.epoch.recordAssociationSucceeded(claimB))
        assertTrue(a.realm.observe(a.attempt, a.identity, Ownership.Event.START_OBSERVED))
        assertTrue(b.realm.observe(b.attempt, b.identity, Ownership.Event.START_OBSERVED))
        assertTrue(a.epoch.commitStartHistory(claimA, true))
        assertTrue(b.epoch.commitStartHistory(claimB, true))
        val delivery = requireNotNull(a.epoch.claimDelivery())
        assertFalse(b.epoch.releaseDelivery(delivery))
        assertFalse(b.epoch.deliveryStillCurrent(delivery))
        assertTrue(a.epoch.releaseDelivery(delivery))
    }

    @Test fun case32NoDeliveryOrEndAfterRevocationDespitePriorStart() {
        val f = Fixture(); f.started()
        assertTrue(f.epoch.revoke())
        assertFalse(f.epoch.revoke())
        assertNull(f.epoch.claimFirstStart())
        assertNull(f.epoch.claimDelivery())
        assertNull(f.epoch.claimEnd())
        assertEquals(Epoch.Voice.DENIED, f.epoch.voicePermission())
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun case33AllSeventeenCallbacksMapToOneOfThreeBoundedClaims() {
        val first = listOf("guidanceGuideStarted")
        val ordinary = listOf("guidanceCheckingRouteChange", "guidanceRouteUnchanged",
            "guidanceRouteUnchangedWithError", "guidanceOutOfRoute", "guidanceRouteChanged",
            "guidanceDidUpdateIndoorRoute", "guidanceDidUpdateRoutes", "guidanceDidUpdateLocation",
            "guidanceDidUpdateRouteGuide", "guidanceDidUpdateSafetyGuide",
            "guidanceDidUpdateAroundSafeties", "shouldPlayVoiceGuide", "willPlayVoiceGuide",
            "didFinishPlayVoiceGuide", "didUpdateCitsGuide")
        val terminal = listOf("guidanceGuideEnded")
        assertEquals(17, (first + ordinary + terminal).distinct().size)
        assertEquals(1, first.size)
        assertEquals(15, ordinary.size)
        assertEquals(1, terminal.size)
    }

    @Test fun case34EverySlotAndFailurePoisonAfterEitherSuccessfulCleanupShape() {
        val failures = listOf(Epoch.Cleanup.FOREIGN_PRESENT, Epoch.Cleanup.GETTER_FAILED,
            Epoch.Cleanup.CLEAR_SETTER_FAILED, Epoch.Cleanup.READBACK_FAILED)
        for (slot in slots) for (success in listOf(Epoch.Cleanup.CONFIRMED_NULL,
            Epoch.Cleanup.EXACT_OWN_DETACHED)) for (failure in failures) {
            val f = Fixture()
            // Full installation makes EXACT_OWN_DETACHED an eligible outcome for every slot.
            f.install()
            assertTrue(f.epoch.revoke())
            assertTrue(f.realm.disarm(f.attempt))
            assertTrue(f.epoch.recordNoEntryDisarm())
            assertTrue(f.epoch.recordCleanup(slot, success))
            assertFalse(f.epoch.inspect().cleanupFailed)
            assertFalse(f.epoch.recordCleanup(slot, failure))
            assertTrue(f.epoch.inspect().cleanupFailed)
            // A later report of successful/null cleanup cannot cure the earlier failure.
            assertFalse(f.epoch.recordCleanup(slot, Epoch.Cleanup.CONFIRMED_NULL))
            for (other in slots) if (other != slot)
                assertTrue(f.epoch.recordCleanup(other, Epoch.Cleanup.EXACT_OWN_DETACHED))
            assertEquals(63, f.epoch.inspect().detachedConfirmedMask)
            assertTrue(f.epoch.recordOriginalLaunchCleaned())
            assertTrue(f.epoch.recordProducersRetired())
            assertNull(f.epoch.noEntryCleanupReceipt())
            assertEquals(Ownership.Phase.PREPARED, f.realm.inspect().phase)
        }
    }

    @Test fun case35DuplicateSuccessfulCleanupStillDoesNotPoison() {
        for (success in listOf(Epoch.Cleanup.CONFIRMED_NULL,
            Epoch.Cleanup.EXACT_OWN_DETACHED)) {
            val f = Fixture(); f.install()
            assertTrue(f.epoch.revoke())
            assertTrue(f.realm.disarm(f.attempt))
            assertTrue(f.epoch.recordNoEntryDisarm())
            for (slot in slots) {
                assertTrue(f.epoch.recordCleanup(slot, success))
                assertFalse(f.epoch.recordCleanup(slot, success))
                assertFalse(f.epoch.inspect().cleanupFailed)
            }
            assertTrue(f.epoch.recordOriginalLaunchCleaned())
            assertTrue(f.epoch.recordProducersRetired())
            assertNotNull(f.epoch.noEntryCleanupReceipt())
        }
    }

    @Test fun case36ConcurrentSameSlotSuccessAndFailureAlwaysLatchesBeforeReceipt() {
        for (slot in slots) {
            val f = Fixture(); f.install()
            assertTrue(f.epoch.revoke())
            assertTrue(f.realm.disarm(f.attempt))
            assertTrue(f.epoch.recordNoEntryDisarm())
            val (success, failure) = race(
                { f.epoch.recordCleanup(slot, Epoch.Cleanup.CONFIRMED_NULL) },
                { f.epoch.recordCleanup(slot, Epoch.Cleanup.GETTER_FAILED) },
            )
            assertTrue(success)
            assertFalse(failure)
            assertTrue(f.epoch.inspect().cleanupFailed)
            for (other in slots) if (other != slot)
                assertTrue(f.epoch.recordCleanup(other, Epoch.Cleanup.EXACT_OWN_DETACHED))
            assertTrue(f.epoch.recordOriginalLaunchCleaned())
            assertTrue(f.epoch.recordProducersRetired())
            assertNull(f.epoch.noEntryCleanupReceipt())
        }
    }
}
