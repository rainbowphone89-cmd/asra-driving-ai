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
}
