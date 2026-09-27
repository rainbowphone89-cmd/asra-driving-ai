package com.rainbowphone89.asra.action

import android.os.Looper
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

/** One immutable, SDK-typed delegate identity. No host or callback payload is retained. */
internal class LegacyGuidanceDelegateProxy(
    private val ingress: LegacyGuidanceHostIngress.WeakIngress,
) : KNGuidance_GuideStateDelegate,
    KNGuidance_LocationGuideDelegate,
    KNGuidance_RouteGuideDelegate,
    KNGuidance_SafetyGuideDelegate,
    KNGuidance_VoiceGuideDelegate,
    KNGuidance_CitsGuideDelegate {
    internal val binding get() = ingress.binding
    internal val proxyKey get() = ingress.proxyKey
    internal val detached get() = ingress.detached.get()

    private fun mainLane(): Boolean {
        val main = Looper.getMainLooper()
        return main != null && Looper.myLooper() === main
    }

    override fun guidanceGuideStarted(guidance: KNGuidance) {
        try {
            if (!mainLane()) return
            ingress.guidanceGuideStarted(true, guidance)
        } catch (_: Exception) { return }
    }

    override fun guidanceCheckingRouteChange(guidance: KNGuidance) {
        try {
            if (!mainLane()) return
            ingress.guidanceCheckingRouteChange(true, guidance)
        } catch (_: Exception) { return }
    }

    override fun guidanceRouteUnchanged(guidance: KNGuidance) {
        try {
            if (!mainLane()) return
            ingress.guidanceRouteUnchanged(true, guidance)
        } catch (_: Exception) { return }
    }

    override fun guidanceRouteUnchangedWithError(guidance: KNGuidance, error: KNError) {
        try {
            if (!mainLane()) return
            ingress.guidanceRouteUnchangedWithError(true, guidance, error)
        } catch (_: Exception) { return }
    }

    override fun guidanceOutOfRoute(guidance: KNGuidance) {
        try {
            if (!mainLane()) return
            ingress.guidanceOutOfRoute(true, guidance)
        } catch (_: Exception) { return }
    }

    override fun guidanceRouteChanged(guidance: KNGuidance, fromRoute: KNRoute, fromLocation: KNLocation, toRoute: KNRoute, toLocation: KNLocation, changeReason: KNGuideRouteChangeReason) {
        try {
            if (!mainLane()) return
            ingress.guidanceRouteChanged(true, guidance, fromRoute, fromLocation, toRoute, toLocation, changeReason)
        } catch (_: Exception) { return }
    }

    override fun guidanceDidUpdateIndoorRoute(guidance: KNGuidance, route: KNRoute?) {
        try {
            if (!mainLane()) return
            ingress.guidanceDidUpdateIndoorRoute(true, guidance, route)
        } catch (_: Exception) { return }
    }

    override fun guidanceDidUpdateRoutes(guidance: KNGuidance, routes: List<KNRoute>, multiRouteInfo: KNMultiRouteInfo?) {
        try {
            if (!mainLane()) return
            ingress.guidanceDidUpdateRoutes(true, guidance, routes, multiRouteInfo)
        } catch (_: Exception) { return }
    }

    override fun guidanceDidUpdateLocation(guidance: KNGuidance, locationGuide: KNGuide_Location) {
        try {
            if (!mainLane()) return
            ingress.guidanceDidUpdateLocation(true, guidance, locationGuide)
        } catch (_: Exception) { return }
    }

    override fun guidanceDidUpdateRouteGuide(guidance: KNGuidance, routeGuide: KNGuide_Route) {
        try {
            if (!mainLane()) return
            ingress.guidanceDidUpdateRouteGuide(true, guidance, routeGuide)
        } catch (_: Exception) { return }
    }

    override fun guidanceDidUpdateSafetyGuide(guidance: KNGuidance, safetyGuide: KNGuide_Safety?) {
        try {
            if (!mainLane()) return
            ingress.guidanceDidUpdateSafetyGuide(true, guidance, safetyGuide)
        } catch (_: Exception) { return }
    }

    override fun guidanceDidUpdateAroundSafeties(guidance: KNGuidance, safeties: List<KNSafety>?) {
        try {
            if (!mainLane()) return
            ingress.guidanceDidUpdateAroundSafeties(true, guidance, safeties)
        } catch (_: Exception) { return }
    }

    override fun didUpdateCitsGuide(guidance: KNGuidance, citsGuide: KNGuide_Cits) {
        try {
            if (!mainLane()) return
            ingress.didUpdateCitsGuide(true, guidance, citsGuide)
        } catch (_: Exception) { return }
    }

    override fun guidanceGuideEnded(guidance: KNGuidance) {
        try {
            if (!mainLane()) return
            ingress.guidanceGuideEnded(true, guidance)
        } catch (_: Exception) { return }
    }

    override fun shouldPlayVoiceGuide(guidance: KNGuidance, voiceGuide: KNGuide_Voice, newData: MutableList<ByteArray>): Boolean = try {
        if (!mainLane()) false else ingress.shouldPlayVoiceGuide(true, guidance, voiceGuide, newData)
    } catch (_: Exception) { false }

    override fun willPlayVoiceGuide(guidance: KNGuidance, voiceGuide: KNGuide_Voice) {
        try {
            if (!mainLane()) return
            ingress.willPlayVoiceGuide(true, guidance, voiceGuide)
        } catch (_: Exception) { return }
    }

    override fun didFinishPlayVoiceGuide(guidance: KNGuidance, voiceGuide: KNGuide_Voice) {
        try {
            if (!mainLane()) return
            ingress.didFinishPlayVoiceGuide(true, guidance, voiceGuide)
        } catch (_: Exception) { return }
    }
}
