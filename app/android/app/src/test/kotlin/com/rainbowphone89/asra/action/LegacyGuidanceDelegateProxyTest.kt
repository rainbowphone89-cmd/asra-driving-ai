package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.common.objects.KNError
import com.kakaomobility.knsdk.guidance.knguidance.*
import com.kakaomobility.knsdk.guidance.knguidance.citsguide.KNGuide_Cits
import com.kakaomobility.knsdk.guidance.knguidance.common.KNLocation
import com.kakaomobility.knsdk.guidance.knguidance.locationguide.KNGuide_Location
import com.kakaomobility.knsdk.guidance.knguidance.routeguide.KNGuide_Route
import com.kakaomobility.knsdk.guidance.knguidance.routeguide.objects.KNMultiRouteInfo
import com.kakaomobility.knsdk.guidance.knguidance.safetyguide.KNGuide_Safety
import com.kakaomobility.knsdk.guidance.knguidance.safetyguide.objects.KNSafety
import com.kakaomobility.knsdk.guidance.knguidance.voiceguide.KNGuide_Voice
import com.kakaomobility.knsdk.trip.kntrip.knroute.KNRoute
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import java.lang.ref.WeakReference
import java.lang.reflect.Modifier
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
class LegacyGuidanceDelegateProxyTest {
    private fun <T> mock(type: Class<T>): T = Mockito.mock(type)

    /** Test-only substitution before P assembly; production accepts only the actual same-call candidate. */
    private fun fixture(): Pair<LegacyGuidanceFakeFixture, KNGuidance> {
        val f = LegacyGuidanceFakeFixture()
        val g = Mockito.mock(KNGuidance::class.java, Mockito.CALLS_REAL_METHODS)
        f.javaClass.getDeclaredField("guidance").apply { isAccessible = true }.set(f, g)
        return f to g
    }

    @Test fun exactRealInterfacesAndOnlyWeakIngressDurableField() {
        val (f, _) = fixture()
        val e = f.attached()
        val proxy = LegacyGuidanceDelegateProxy(e.weakIngress)
        assertTrue(proxy is KNGuidance_GuideStateDelegate)
        assertTrue(proxy is KNGuidance_LocationGuideDelegate)
        assertTrue(proxy is KNGuidance_RouteGuideDelegate)
        assertTrue(proxy is KNGuidance_SafetyGuideDelegate)
        assertTrue(proxy is KNGuidance_VoiceGuideDelegate)
        assertTrue(proxy is KNGuidance_CitsGuideDelegate)
        val fields = proxy.javaClass.declaredFields.filter { !Modifier.isStatic(it.modifiers) && !it.isSynthetic }
        assertEquals(1, fields.size)
        assertEquals(LegacyGuidanceHostIngress.WeakIngress::class.java, fields.single().type)
        val weak = e.weakIngress.javaClass.getDeclaredField("target").apply { isAccessible = true }.get(e.weakIngress)
        assertTrue(weak is WeakReference<*>)
        assertSame(e, (weak as WeakReference<*>).get())
    }

    @Test fun mainAdmissionForwardsSeventeenTypedCallsWithOpaqueCollections() {
        val (f, g) = fixture()
        val observedPort = Mockito.spy(f.port)
        f.javaClass.getDeclaredField("port").apply { isAccessible = true }.set(f, observedPort)
        val e = f.attached()
        val proxy = LegacyGuidanceDelegateProxy(e.weakIngress)
        val knError = mock(KNError::class.java)
        val fromRoute = mock(KNRoute::class.java)
        val fromLocation = mock(KNLocation::class.java)
        val toRoute = mock(KNRoute::class.java)
        val toLocation = mock(KNLocation::class.java)
        val reason = KNGuideRouteChangeReason.values().first()
        val location = mock(KNGuide_Location::class.java)
        val routeGuide = mock(KNGuide_Route::class.java)
        val voice = mock(KNGuide_Voice::class.java)
        val cits = mock(KNGuide_Cits::class.java)
        val routes = object : AbstractList<KNRoute>() {
            override val size: Int get() = error("payload traversed")
            override fun get(index: Int): KNRoute = error("payload traversed")
        }
        val safeties = object : AbstractList<KNSafety>() {
            override val size: Int get() = error("payload traversed")
            override fun get(index: Int): KNSafety = error("payload traversed")
        }
        val bytes = mutableListOf(byteArrayOf(1, 2))
        f.armAndEnter(e)
        proxy.guidanceGuideStarted(g)
        assertEquals(LegacyGuidanceDelegateEpoch.Start.COMMITTED, e.weakIngress.binding.epoch.inspect().start)
        val afterStart = f.effects
        assertTrue(afterStart > 0)
        proxy.guidanceCheckingRouteChange(g)
        proxy.guidanceRouteUnchanged(g)
        proxy.guidanceRouteUnchangedWithError(g, knError)
        proxy.guidanceOutOfRoute(g)
        proxy.guidanceRouteChanged(g, fromRoute, fromLocation, toRoute, toLocation, reason)
        proxy.guidanceDidUpdateIndoorRoute(g, null)
        proxy.guidanceDidUpdateRoutes(g, routes, null)
        proxy.guidanceDidUpdateLocation(g, location)
        proxy.guidanceDidUpdateRouteGuide(g, routeGuide)
        proxy.guidanceDidUpdateSafetyGuide(g, null)
        proxy.guidanceDidUpdateAroundSafeties(g, safeties)
        proxy.didUpdateCitsGuide(g, cits)
        assertTrue(proxy.shouldPlayVoiceGuide(g, voice, bytes))
        proxy.willPlayVoiceGuide(g, voice)
        proxy.didFinishPlayVoiceGuide(g, voice)
        assertTrue(f.effects > afterStart)
        proxy.guidanceGuideEnded(g)
        assertEquals(LegacyGuidanceDelegateEpoch.Presentation.ENDED, e.weakIngress.binding.epoch.inspect().presentation)
        assertEquals(1, bytes.size)
        val calls = Mockito.mockingDetails(observedPort).invocations
        fun saw(method: String, vararg expected: Pair<Int, Any>): Boolean =
            calls.any { call -> call.method.name == method &&
                expected.all { (index, value) -> call.arguments[index] === value } }
        assertTrue(saw("forwardGuidanceRouteUnchangedWithError", 0 to g, 1 to knError))
        assertTrue(saw("forwardGuidanceRouteChanged", 0 to g, 1 to fromRoute,
            2 to fromLocation, 3 to toRoute, 4 to toLocation, 5 to reason))
        assertTrue(saw("forwardGuidanceDidUpdateRoutes", 0 to g, 1 to routes))
        assertTrue(saw("forwardGuidanceDidUpdateLocation", 0 to g, 1 to location))
        assertTrue(saw("forwardGuidanceDidUpdateAroundSafeties", 0 to g, 1 to safeties))
        assertTrue(saw("forwardDidUpdateCitsGuide", 0 to g, 1 to cits))
        assertTrue(saw("queryVoice", 0 to g, 1 to voice, 2 to bytes))
        Mockito.verifyNoInteractions(knError, fromRoute, fromLocation, toRoute, toLocation, location, routeGuide, voice, cits)
    }

    @Test fun workerDeniesBeforeWeakPromotionWithoutPostingAndVoiceDefaultsFalse() {
        val (f, g) = fixture()
        val e = f.attached()
        val proxy = LegacyGuidanceDelegateProxy(e.weakIngress)
        f.armAndEnter(e)
        val voice = mock(KNGuide_Voice::class.java)
        val result = AtomicReference<Boolean>()
        val failure = AtomicReference<Throwable>()
        val worker = Thread {
            try {
                proxy.guidanceGuideStarted(g)
                proxy.guidanceCheckingRouteChange(g)
                proxy.willPlayVoiceGuide(g, voice)
                result.set(proxy.shouldPlayVoiceGuide(g, voice, mutableListOf()))
            } catch (t: Throwable) { failure.set(t) }
        }
        worker.start()
        worker.join(10_000)
        assertFalse(worker.isAlive)
        assertNull(failure.get())
        assertEquals(false, result.get())
        assertEquals(0, f.readStartCount)
        assertEquals(0, f.effects)
        proxy.guidanceGuideStarted(g)
        assertEquals(1, f.readStartCount)
    }

    @Test fun wrongGuidanceDetachAndDeterministicWeakNullDeny() {
        val (f, g) = fixture()
        val e = f.attached()
        val proxy = LegacyGuidanceDelegateProxy(e.weakIngress)
        f.start(e)
        val voice = mock(KNGuide_Voice::class.java)
        val wrong = mock(KNGuidance::class.java)
        val before = f.effects
        assertFalse(proxy.shouldPlayVoiceGuide(wrong, voice, mutableListOf()))
        proxy.guidanceCheckingRouteChange(wrong)
        assertEquals(before, f.effects)
        e.detach(LegacyGuidanceHostIngress.DetachReason.EXPLICIT)
        proxy.guidanceCheckingRouteChange(g)
        assertFalse(proxy.shouldPlayVoiceGuide(g, voice, mutableListOf()))
        assertEquals(before, f.effects)

        val (f2, g2) = fixture()
        val e2 = f2.attached()
        f2.start(e2)
        val p2 = LegacyGuidanceDelegateProxy(e2.weakIngress)
        val beforeNull = f2.effects
        e2.weakIngress.clearForTest()
        p2.guidanceCheckingRouteChange(g2)
        assertFalse(p2.shouldPlayVoiceGuide(g2, voice, mutableListOf()))
        assertEquals(beforeNull, f2.effects)
    }
}
