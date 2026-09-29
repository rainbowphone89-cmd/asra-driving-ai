package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.KNRoutePriority
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance
import com.kakaomobility.knsdk.trip.kntrip.KNTrip
import com.kakaomobility.knsdk.ui.view.KNNaviView
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner

/** Final-method mocks only; never CALLS_REAL_METHODS or native navigation. */
@RunWith(RobolectricTestRunner::class)
class LegacyGuidanceSdkInitEntryTest {
    @Test fun fixedTypedPlanCallsExactVendorOnceAfterConsumption() {
        val options = ActiveGuidanceRequestedRouteOptions("KNRoutePriority_Recommand", 7)
        val f = LegacyGuidanceFakeFixture(options)
        val e = f.attached()
        f.armOnly(e)
        val w = Mockito.mock(KNNaviView::class.java)
        val g = Mockito.mock(KNGuidance::class.java)
        val t = Mockito.mock(KNTrip::class.java)
        val priority = KNRoutePriority.valueOf(options.routePriority)
        var consumedInside = false
        Mockito.doAnswer {
            consumedInside = f.realm.inspect().phase == LegacyGuidanceOwnership.Phase.CONSUMED
            null
        }.`when`(w).initWithGuidance(g, t, priority, 7)
        val plan = requireNotNull(LegacyGuidanceSdkInitEntry.prepare(
            w, g, t, options, e.weakIngress.binding))
        assertEquals(LegacyGuidanceHostIngress.InitEntryResult.RETURNED, plan.enterAndInvoke())
        assertTrue(consumedInside)
        assertEquals(LegacyGuidanceHostIngress.InitEntryResult.ENTER_REFUSED, plan.enterAndInvoke())
        Mockito.verify(w, Mockito.times(1)).initWithGuidance(g, t, priority, 7)
        assertTrue(f.realm.inspect().normalReturn)
    }

    @Test fun mockedVendorThrowIsAmbiguousAndDoesNotRetry() {
        val options = ActiveGuidanceRequestedRouteOptions("KNRoutePriority_Time", 3)
        val f = LegacyGuidanceFakeFixture(options)
        val e = f.attached()
        f.armOnly(e)
        val w = Mockito.mock(KNNaviView::class.java)
        val g = Mockito.mock(KNGuidance::class.java)
        val t = Mockito.mock(KNTrip::class.java)
        val priority = KNRoutePriority.valueOf(options.routePriority)
        Mockito.doThrow(IllegalStateException("vendor")).`when`(w)
            .initWithGuidance(g, t, priority, 3)
        val plan = requireNotNull(LegacyGuidanceSdkInitEntry.prepare(
            w, g, t, options, e.weakIngress.binding))
        assertEquals(LegacyGuidanceHostIngress.InitEntryResult.THREW_AMBIGUOUS,
            plan.enterAndInvoke())
        assertTrue(f.realm.inspect().ambiguousThrow)
        assertEquals(LegacyGuidanceHostIngress.InitEntryResult.ENTER_REFUSED, plan.enterAndInvoke())
        Mockito.verify(w, Mockito.times(1)).initWithGuidance(g, t, priority, 3)
    }

    @Test fun preparationRejectsWrongTypesAndNoncanonicalOptionsBeforeEntry() {
        val f = LegacyGuidanceFakeFixture()
        val e = f.attached()
        val w = Mockito.mock(KNNaviView::class.java)
        val g = Mockito.mock(KNGuidance::class.java)
        val t = Mockito.mock(KNTrip::class.java)
        val b = e.weakIngress.binding
        assertNull(LegacyGuidanceSdkInitEntry.prepare(Any(), g, t,
            ActiveGuidanceRequestedRouteOptions("KNRoutePriority_Time", 0), b))
        assertNull(LegacyGuidanceSdkInitEntry.prepare(w, Any(), t,
            ActiveGuidanceRequestedRouteOptions("KNRoutePriority_Time", 0), b))
        assertNull(LegacyGuidanceSdkInitEntry.prepare(w, g, Any(),
            ActiveGuidanceRequestedRouteOptions("KNRoutePriority_Time", 0), b))
        for (name in listOf("RECOMMEND", "KNRoutePriority_Time ", "knroutepriority_time"))
            assertNull(LegacyGuidanceSdkInitEntry.prepare(w, g, t,
                ActiveGuidanceRequestedRouteOptions(name, 0), b))
        for (state in listOf(ActiveGuidanceReadState.VALUE,
            ActiveGuidanceReadState.READ_ERROR, ActiveGuidanceReadState.UNSUPPORTED))
            assertNull(LegacyGuidanceSdkInitEntry.prepare(w, g, t,
                ActiveGuidanceRequestedRouteOptions("KNRoutePriority_Time", 0, state), b))
        assertFalse(f.realm.inspect().reuseConsumed)
        Mockito.verifyNoInteractions(w)
    }
    @Test fun rejectedNormalReturnObservationReportsInvariantWithoutRetryOrCleanup() {
        val options = ActiveGuidanceRequestedRouteOptions("KNRoutePriority_Recommand", 7)
        val f = LegacyGuidanceFakeFixture(options)
        val e = f.attached()
        f.armOnly(e)
        val w = Mockito.mock(KNNaviView::class.java)
        val g = Mockito.mock(KNGuidance::class.java)
        val t = Mockito.mock(KNTrip::class.java)
        val priority = KNRoutePriority.valueOf(options.routePriority)
        Mockito.doAnswer {
            assertEquals(LegacyGuidanceOwnership.Phase.CONSUMED, f.realm.inspect().phase)
            // Test-only synthetic corruption after successful enter; no production corruption seam.
            f.prepared.attempt.sealedIdentity = null
            null
        }.`when`(w).initWithGuidance(g, t, priority, 7)
        val plan = requireNotNull(LegacyGuidanceSdkInitEntry.prepare(
            w, g, t, options, e.weakIngress.binding))

        assertEquals(LegacyGuidanceHostIngress.InitEntryResult.INVARIANT_OBSERVATION_REJECTED,
            plan.enterAndInvoke())
        assertFalse(f.realm.inspect().normalReturn)
        assertEquals(LegacyGuidanceOwnership.Phase.CONSUMED, f.realm.inspect().phase)
        assertTrue(f.realm.inspect().reuseConsumed)
        assertFalse(f.realm.inspect().preparationDisarmed)
        assertEquals(0, f.slots.clears)
        assertFalse(e.weakIngress.binding.epoch.inspect().revoked)
        assertEquals(LegacyGuidanceHostIngress.InitEntryResult.ENTER_REFUSED, plan.enterAndInvoke())
        Mockito.verify(w, Mockito.times(1)).initWithGuidance(g, t, priority, 7)
    }

    @Test fun rejectedThrowObservationReportsSameInvariantWithoutRetryOrCleanup() {
        val options = ActiveGuidanceRequestedRouteOptions("KNRoutePriority_Time", 3)
        val f = LegacyGuidanceFakeFixture(options)
        val e = f.attached()
        f.armOnly(e)
        val w = Mockito.mock(KNNaviView::class.java)
        val g = Mockito.mock(KNGuidance::class.java)
        val t = Mockito.mock(KNTrip::class.java)
        val priority = KNRoutePriority.valueOf(options.routePriority)
        Mockito.doAnswer {
            assertEquals(LegacyGuidanceOwnership.Phase.CONSUMED, f.realm.inspect().phase)
            // The vendor has been invoked; rejection is only a diagnostic, never a rollback.
            f.prepared.attempt.sealedIdentity = null
            throw IllegalStateException("synthetic vendor throw")
        }.`when`(w).initWithGuidance(g, t, priority, 3)
        val plan = requireNotNull(LegacyGuidanceSdkInitEntry.prepare(
            w, g, t, options, e.weakIngress.binding))

        assertEquals(LegacyGuidanceHostIngress.InitEntryResult.INVARIANT_OBSERVATION_REJECTED,
            plan.enterAndInvoke())
        assertFalse(f.realm.inspect().ambiguousThrow)
        assertEquals(LegacyGuidanceOwnership.Phase.CONSUMED, f.realm.inspect().phase)
        assertTrue(f.realm.inspect().reuseConsumed)
        assertFalse(f.realm.inspect().preparationDisarmed)
        assertEquals(0, f.slots.clears)
        assertFalse(e.weakIngress.binding.epoch.inspect().revoked)
        assertEquals(LegacyGuidanceHostIngress.InitEntryResult.ENTER_REFUSED, plan.enterAndInvoke())
        Mockito.verify(w, Mockito.times(1)).initWithGuidance(g, t, priority, 3)
    }

}
