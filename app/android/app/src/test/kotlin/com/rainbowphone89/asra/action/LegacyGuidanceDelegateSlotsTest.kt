package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacyGuidanceHostIngress as I
import com.rainbowphone89.asra.action.LegacyGuidanceDelegateSlots as S
import com.rainbowphone89.asra.action.LegacyGuidanceDelegateEpoch as E
import org.junit.Assert.*
import org.junit.Test

/** Actual E/C receipts with six identity-valued in-memory fields, no vendor interfaces. */
class LegacyGuidanceDelegateSlotsTest {
    @Test fun sixSlotsAreExactOneProxyInOrderAndArmRequiresReread() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached()
        val receipt = f.install(e)
        assertEquals(6, f.slots.setters)
        assertEquals((1 shl 6) - 1, e.weakIngress.binding.epoch.inspect().verifiedOwnMask)
        assertEquals(6, f.slots.values.count { it != null })
        assertTrue(S.arm(e, f.slots, receipt))
        assertFalse(S.arm(e, f.slots, receipt))
        assertFalse(f.realm.inspect().reuseConsumed)
        e.weakIngress.guidanceGuideStarted(true, f.guidance)
        assertEquals(0, f.readStartCount)
        assertFalse(f.realm.enter(f.prepared.attempt, e.weakIngress.binding.identity))
        e.weakIngress.guidanceGuideStarted(true, f.guidance)
        // Pre-entry unexpected producer may have poisoned this interval; no resurrection.
        assertEquals(0, f.readStartCount)
    }

    @Test fun everyPrefixZeroThroughSixIsDeniedBeforeEnterAndCleanupSweepsAllSlots() {
        for (prefix in 0..6) {
            val f = LegacyGuidanceFakeFixture(); val e = f.attached()
            if (prefix == 0) {
                f.slots.foreign(E.Slot.STATE)
            } else {
                f.slots.onSet = { slot ->
                    if (slot.ordinal + 1 == prefix) throw IllegalStateException("after write modeled below")
                }
            }
            val result = S.install(e, f.slots)
            assertSame(S.InstallResult.Refused, result)
            assertTrue(e.weakIngress.detached.get())
            assertEquals(6, E.Slot.values().size)
            assertFalse(f.realm.inspect().reuseConsumed)
            assertNull(e.weakIngress.binding.epoch.noEntryCleanupReceipt())
        }
    }

    @Test fun preflightForeignSlotIsPreservedAndNoSetterRuns() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached()
        val other = f.slots.foreign(E.Slot.ROUTE)
        assertSame(S.InstallResult.Refused, S.install(e, f.slots))
        assertSame(other, f.slots.values[E.Slot.ROUTE.ordinal])
        assertEquals(0, f.slots.setters)
        assertTrue(e.weakIngress.binding.epoch.inspect().cleanupFailed)
        assertTrue(f.realm.inspect().cleanupFailed)
    }

    @Test fun setterWritesThenThrowsGetsAttemptedBitAndFinalExactCleanup() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached()
        f.slots.onSet = { slot ->
            if (slot == E.Slot.SAFETY) throw IllegalStateException("before write")
        }
        assertSame(S.InstallResult.Refused, S.install(e, f.slots))
        assertEquals(4, f.slots.setters)
        assertEquals(0b1111, e.weakIngress.binding.epoch.inspect().attemptedMask)
        assertTrue(f.slots.values.all { it == null })
        assertTrue(f.slots.clears >= 3)
        assertFalse(e.weakIngress.binding.epoch.inspect().installComplete)
    }

    @Test fun nestedDetachBeforeLateSetterWriteRequiresOuterCleanup() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached()
        f.slots.onSet = { slot ->
            if (slot == E.Slot.LOCATION) {
                e.detach(I.DetachReason.EXPLICIT)
                S.cleanup(e.weakIngress.binding, f.slots) // nested sweep before outer setter writes
            }
        }
        assertSame(S.InstallResult.Refused, S.install(e, f.slots))
        assertTrue(f.slots.values.all { it == null })
        assertTrue(f.slots.clears >= 2)
        assertTrue(e.weakIngress.detached.get())
    }

    @Test fun rereadChangedEarlierSlotDeniesReceiptAndPreservesForeign() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached()
        var checks = 0
        val foreign = Any()
        f.slots.onRead = { slot ->
            if (slot == E.Slot.STATE && f.slots.setters == 6 && ++checks == 1) {
                f.slots.values[slot.ordinal] = foreign
            }
        }
        assertSame(S.InstallResult.Refused, S.install(e, f.slots))
        assertSame(foreign, f.slots.values[E.Slot.STATE.ordinal])
        assertTrue(e.weakIngress.binding.epoch.inspect().cleanupFailed)
        assertFalse(e.weakIngress.binding.epoch.inspect().armed)
    }

    @Test fun foreignOrFailedReadbackNeverArmsAndFailureIsSticky() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached()
        f.slots.onRead = { slot ->
            if (slot == E.Slot.LOCATION && f.slots.setters >= 2)
                f.slots.foreign(slot)
        }
        assertSame(S.InstallResult.Refused, S.install(e, f.slots))
        assertTrue(e.weakIngress.binding.epoch.inspect().cleanupFailed)
        assertFalse(e.weakIngress.binding.epoch.inspect().armed)
        f.slots.values[E.Slot.LOCATION.ordinal] = null
        assertTrue(e.weakIngress.binding.epoch.inspect().cleanupFailed)
    }

    @Test fun readAndClearFailureSweepRemainingFieldsWithoutForgingReceipt() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached()
        val receipt = f.install(e)
        val original = f.slots.values[E.Slot.SAFETY.ordinal]
        f.slots.onClear = { slot ->
            if (slot == E.Slot.LOCATION) throw IllegalStateException("clear failed")
        }
        e.detach(I.DetachReason.EXPLICIT)
        val report = S.cleanup(e.weakIngress.binding, f.slots)
        assertFalse(report.allClean)
        assertEquals(6, report.outcomes.size)
        assertNull(f.slots.values[E.Slot.STATE.ordinal])
        assertNotNull(f.slots.values[E.Slot.LOCATION.ordinal])
        assertNull(f.slots.values[E.Slot.SAFETY.ordinal])
        assertNotNull(original)
        assertTrue(e.weakIngress.binding.epoch.inspect().cleanupFailed)
        assertNull(e.weakIngress.binding.epoch.noEntryCleanupReceipt())
        assertFalse(S.arm(e, f.slots, receipt))
    }

    @Test fun postEntryCleanupNeverMakesFreeOrNoEntryReceipt() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached(); f.armAndEnter(e)
        e.detach(I.DetachReason.EXPLICIT)
        val cleaned = S.cleanup(e.weakIngress.binding, f.slots)
        assertTrue(cleaned.allClean)
        assertTrue(f.slots.values.all { it == null })
        assertNull(e.weakIngress.binding.epoch.noEntryCleanupReceipt())
        assertEquals(LegacyGuidanceOwnership.Phase.CONSUMED, f.realm.inspect().phase)
        assertTrue(f.realm.inspect().reuseConsumed)
    }

    @Test fun armRereadForeignDeniesAndPreservesThatField() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached()
        val receipt = f.install(e)
        val foreign = f.slots.foreign(E.Slot.CITS)
        assertFalse(S.arm(e, f.slots, receipt))
        assertTrue(e.weakIngress.detached.get())
        assertSame(foreign, f.slots.values[E.Slot.CITS.ordinal])
        assertFalse(e.weakIngress.binding.epoch.inspect().armed)
        assertTrue(e.weakIngress.binding.epoch.inspect().cleanupFailed)
        assertFalse(f.realm.inspect().reuseConsumed)
    }

    @Test fun transientGetterFailureRemainsStickyAfterLaterNullCleanup() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached()
        var failedOnce = false
        f.slots.onRead = { slot ->
            if (slot == E.Slot.LOCATION && !failedOnce) {
                failedOnce = true
                throw IllegalStateException("one getter failed")
            }
        }
        assertSame(S.InstallResult.Refused, S.install(e, f.slots))
        assertTrue(failedOnce)
        assertTrue(f.slots.values.all { it == null })
        assertTrue(e.weakIngress.binding.epoch.inspect().cleanupFailed)
        assertTrue(f.realm.inspect().cleanupFailed)
        assertNull(e.weakIngress.binding.epoch.noEntryCleanupReceipt())
    }

    @Test fun producerLossBeforeFirstPreflightDeniesExactEndpoint() {
        val f = LegacyGuidanceFakeFixture(); val e = f.attached()
        f.producer = false
        assertSame(S.InstallResult.Refused, S.install(e, f.slots))
        assertTrue(e.weakIngress.detached.get())
        assertNull(f.published)
        assertEquals(0, f.slots.setters)
        assertTrue(f.slots.values.all { it == null })
        assertFalse(f.realm.inspect().reuseConsumed)
    }
}
