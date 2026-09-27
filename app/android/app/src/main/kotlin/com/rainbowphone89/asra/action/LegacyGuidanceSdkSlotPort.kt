package com.rainbowphone89.asra.action

import android.os.Looper
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance

/** Invocation-local owner adapter. Never stored by the proxy, endpoint, epoch, or receipt. */
internal class LegacyGuidanceSdkSlotPort(
    private val guidance: KNGuidance,
    private val proxy: LegacyGuidanceDelegateProxy,
) : LegacyGuidanceDelegateSlots.SlotPort {
    override val binding get() = proxy.binding
    override val proxyKey get() = proxy.proxyKey

    private fun mainLane(): Boolean {
        val main = Looper.getMainLooper()
        return main != null && Looper.myLooper() === main
    }

    override fun matchesOriginal(guidanceIdentity: Any): Boolean =
        try { mainLane() && guidanceIdentity === guidance } catch (_: Exception) { false }

    private fun actual(slot: LegacyGuidanceDelegateEpoch.Slot): Any? = when (slot) {
            LegacyGuidanceDelegateEpoch.Slot.STATE -> guidance.guideStateDelegate
            LegacyGuidanceDelegateEpoch.Slot.LOCATION -> guidance.locationGuideDelegate
            LegacyGuidanceDelegateEpoch.Slot.ROUTE -> guidance.routeGuideDelegate
            LegacyGuidanceDelegateEpoch.Slot.SAFETY -> guidance.safetyGuideDelegate
            LegacyGuidanceDelegateEpoch.Slot.VOICE -> guidance.voiceGuideDelegate
            LegacyGuidanceDelegateEpoch.Slot.CITS -> guidance.citsGuideDelegate
    }

    override fun read(slot: LegacyGuidanceDelegateEpoch.Slot): LegacyGuidanceDelegateEpoch.Readback =
        try {
            if (!mainLane()) LegacyGuidanceDelegateEpoch.Readback.READ_FAILED
            else {
                val value = actual(slot)
                when {
                    value == null -> LegacyGuidanceDelegateEpoch.Readback.NULL_SLOT
                    value === proxy -> LegacyGuidanceDelegateEpoch.Readback.EXACT_OWN
                    else -> LegacyGuidanceDelegateEpoch.Readback.FOREIGN
                }
            }
        } catch (_: Exception) { LegacyGuidanceDelegateEpoch.Readback.READ_FAILED }

    override fun setOwn(slot: LegacyGuidanceDelegateEpoch.Slot) {
        check(mainLane() && !proxy.detached)
        when (slot) {
            LegacyGuidanceDelegateEpoch.Slot.STATE -> guidance.guideStateDelegate = proxy
            LegacyGuidanceDelegateEpoch.Slot.LOCATION -> guidance.locationGuideDelegate = proxy
            LegacyGuidanceDelegateEpoch.Slot.ROUTE -> guidance.routeGuideDelegate = proxy
            LegacyGuidanceDelegateEpoch.Slot.SAFETY -> guidance.safetyGuideDelegate = proxy
            LegacyGuidanceDelegateEpoch.Slot.VOICE -> guidance.voiceGuideDelegate = proxy
            LegacyGuidanceDelegateEpoch.Slot.CITS -> guidance.citsGuideDelegate = proxy
        }
    }

    override fun clearOwn(slot: LegacyGuidanceDelegateEpoch.Slot) {
        check(mainLane())
        check(actual(slot) === proxy)
        when (slot) {
            LegacyGuidanceDelegateEpoch.Slot.STATE -> guidance.guideStateDelegate = null
            LegacyGuidanceDelegateEpoch.Slot.LOCATION -> guidance.locationGuideDelegate = null
            LegacyGuidanceDelegateEpoch.Slot.ROUTE -> guidance.routeGuideDelegate = null
            LegacyGuidanceDelegateEpoch.Slot.SAFETY -> guidance.safetyGuideDelegate = null
            LegacyGuidanceDelegateEpoch.Slot.VOICE -> guidance.voiceGuideDelegate = null
            LegacyGuidanceDelegateEpoch.Slot.CITS -> guidance.citsGuideDelegate = null
        }
    }
}
