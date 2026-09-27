package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_GuideStateDelegate
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
class LegacyGuidanceSdkSlotPortTest {
    private fun fixture(): Triple<LegacyGuidanceFakeFixture, KNGuidance, LegacyGuidanceHostIngress> {
        val f = LegacyGuidanceFakeFixture()
        // CALLS_REAL_METHODS exercises the pinned SDK's field-only delegate accessors.
        // Mockito bypasses KNGuidance's constructor; no vendor init/navigation is invoked.
        val g = Mockito.mock(KNGuidance::class.java, Mockito.CALLS_REAL_METHODS)
        f.javaClass.getDeclaredField("guidance").apply { isAccessible = true }.set(f, g)
        return Triple(f, g, f.attached())
    }

    private fun port(g: KNGuidance, e: LegacyGuidanceHostIngress) =
        LegacyGuidanceSdkSlotPort(g, LegacyGuidanceDelegateProxy(e.weakIngress))

    @Test fun actualSixTypedPropertiesUseOneProxyAndExactOwnCleanupAfterDetach() {
        val (f, g, e) = fixture()
        val proxy = LegacyGuidanceDelegateProxy(e.weakIngress)
        val p = LegacyGuidanceSdkSlotPort(g, proxy)
        val slots = LegacyGuidanceDelegateEpoch.Slot.values()
        assertEquals(6, slots.size)
        assertTrue(p.matchesOriginal(g))
        assertFalse(p.matchesOriginal(Mockito.mock(KNGuidance::class.java)))
        assertSame(e.weakIngress.binding, p.binding)
        assertSame(e.weakIngress.proxyKey, p.proxyKey)
        slots.forEach { assertEquals(LegacyGuidanceDelegateEpoch.Readback.NULL_SLOT, p.read(it)) }
        slots.forEach { p.setOwn(it); assertEquals(LegacyGuidanceDelegateEpoch.Readback.EXACT_OWN, p.read(it)) }
        assertSame(proxy, g.guideStateDelegate)
        assertSame(proxy, g.locationGuideDelegate)
        assertSame(proxy, g.routeGuideDelegate)
        assertSame(proxy, g.safetyGuideDelegate)
        assertSame(proxy, g.voiceGuideDelegate)
        assertSame(proxy, g.citsGuideDelegate)
        e.detach(LegacyGuidanceHostIngress.DetachReason.EXPLICIT)
        slots.forEach { p.clearOwn(it); assertEquals(LegacyGuidanceDelegateEpoch.Readback.NULL_SLOT, p.read(it)) }
        assertFalse(f.realm.inspect().reuseConsumed)
    }

    @Test fun foreignIsNeverClearedAndNullIsNotAnOwnClear() {
        val (_, g, e) = fixture()
        val p = port(g, e)
        val other = Mockito.mock(KNGuidance_GuideStateDelegate::class.java)
        g.guideStateDelegate = other
        assertEquals(LegacyGuidanceDelegateEpoch.Readback.FOREIGN, p.read(LegacyGuidanceDelegateEpoch.Slot.STATE))
        e.detach(LegacyGuidanceHostIngress.DetachReason.EXPLICIT)
        try { p.clearOwn(LegacyGuidanceDelegateEpoch.Slot.STATE); fail("foreign cleared") }
        catch (_: IllegalStateException) { }
        assertSame(other, g.guideStateDelegate)
        g.guideStateDelegate = null
        try { p.clearOwn(LegacyGuidanceDelegateEpoch.Slot.STATE); fail("null cleared") }
        catch (_: IllegalStateException) { }
        assertNull(g.guideStateDelegate)
    }

    @Test fun workerRejectsEveryPhysicalOperationBeforeSdkAccess() {
        val (_, g, e) = fixture()
        val p = port(g, e)
        Mockito.clearInvocations(g)
        val outcome = AtomicReference<List<Any>>()
        val worker = Thread {
            val read = p.read(LegacyGuidanceDelegateEpoch.Slot.STATE)
            val matches = p.matchesOriginal(g)
            val set = runCatching { p.setOwn(LegacyGuidanceDelegateEpoch.Slot.STATE) }.isFailure
            val clear = runCatching { p.clearOwn(LegacyGuidanceDelegateEpoch.Slot.STATE) }.isFailure
            outcome.set(listOf(read, matches, set, clear))
        }
        worker.start()
        worker.join(10_000)
        assertFalse(worker.isAlive)
        assertEquals(listOf(LegacyGuidanceDelegateEpoch.Readback.READ_FAILED, false, true, true), outcome.get())
        Mockito.verifyNoInteractions(g)
    }

    @Test fun readFailureAndTransientForeignStayStickyThroughAllSixCleanup() {
        val (f, g, e) = fixture()
        val p = port(g, e)
        Mockito.`when`(g.guideStateDelegate).thenThrow(IllegalStateException("getter"))
        assertEquals(LegacyGuidanceDelegateEpoch.Readback.READ_FAILED, p.read(LegacyGuidanceDelegateEpoch.Slot.STATE))
        Mockito.reset(g)
        val foreign = Mockito.mock(KNGuidance_GuideStateDelegate::class.java)
        var reads = 0
        Mockito.`when`(g.guideStateDelegate).thenAnswer {
            reads++
            if (reads == 1) foreign else null
        }
        assertSame(LegacyGuidanceDelegateSlots.InstallResult.Refused, LegacyGuidanceDelegateSlots.install(e, p))
        assertTrue(reads >= 2)
        assertTrue(e.weakIngress.detached.get())
        assertTrue(e.weakIngress.binding.epoch.inspect().cleanupFailed)
        assertTrue(f.realm.inspect().cleanupFailed)
        val report = LegacyGuidanceDelegateSlots.cleanup(e.weakIngress.binding, p)
        assertEquals(6, report.outcomes.size)
        assertFalse(report.allClean)
        assertNull(e.weakIngress.binding.epoch.noEntryCleanupReceipt())
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.realm.inspect().phase)
        assertFalse(f.realm.inspect().reuseConsumed)
    }

    @Test fun installedRealPropertiesArmAndSweepWithoutVendorEntryOrFree() {
        val (f, g, e) = fixture()
        val p = port(g, e)
        val installed = LegacyGuidanceDelegateSlots.install(e, p)
        assertTrue(installed is LegacyGuidanceDelegateSlots.InstallResult.Installed)
        val receipt = (installed as LegacyGuidanceDelegateSlots.InstallResult.Installed).receipt
        assertTrue(LegacyGuidanceDelegateSlots.arm(e, p, receipt))
        assertFalse(f.realm.inspect().reuseConsumed)
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.realm.inspect().phase)
        e.detach(LegacyGuidanceHostIngress.DetachReason.EXPLICIT)
        val report = LegacyGuidanceDelegateSlots.cleanup(e.weakIngress.binding, p)
        assertEquals(6, report.outcomes.size)
        assertTrue(report.allClean)
        LegacyGuidanceDelegateEpoch.Slot.values().forEach {
            assertEquals(LegacyGuidanceDelegateEpoch.Readback.NULL_SLOT, p.read(it))
        }
        assertNull(e.weakIngress.binding.epoch.noEntryCleanupReceipt())
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.realm.inspect().phase)
        assertFalse(f.realm.inspect().reuseConsumed)
    }

    @Test fun setterWriteThenThrowIsRereadAndExactlyCleaned() {
        val (f, g, e) = fixture()
        val p = port(g, e)
        val own = g.guideStateDelegate
        assertNull(own)
        Mockito.doAnswer {
            it.callRealMethod()
            throw IllegalStateException("write then throw")
        }.`when`(g).guideStateDelegate = Mockito.any(KNGuidance_GuideStateDelegate::class.java)
        assertSame(LegacyGuidanceDelegateSlots.InstallResult.Refused, LegacyGuidanceDelegateSlots.install(e, p))
        assertNull(g.guideStateDelegate)
        assertTrue(e.weakIngress.detached.get())
        assertEquals(6, LegacyGuidanceDelegateSlots.cleanup(e.weakIngress.binding, p).outcomes.size)
        assertFalse(f.realm.inspect().reuseConsumed)
    }
}
