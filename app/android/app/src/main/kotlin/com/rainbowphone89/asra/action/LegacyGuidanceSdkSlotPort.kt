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

/** Named synchronous physical recovery operations; no proxy or guidance is retained. */
internal object LegacyGuidanceSdkRecovery {
    private fun mainLane(): Boolean = try {
        val main = Looper.getMainLooper()
        main != null && Looper.myLooper() === main
    } catch (_: Exception) { false }

    fun read(originalGuidance: Any, slot: LegacyGuidanceDelegateEpoch.Slot):
        LegacyGuidanceHostIngress.InstalledDelegateRecoveryRead = try {
        if (!mainLane() || originalGuidance !is KNGuidance)
            LegacyGuidanceHostIngress.InstalledDelegateRecoveryRead.Failed
        else {
            val value: Any? = when (slot) {
                LegacyGuidanceDelegateEpoch.Slot.STATE -> originalGuidance.guideStateDelegate
                LegacyGuidanceDelegateEpoch.Slot.LOCATION -> originalGuidance.locationGuideDelegate
                LegacyGuidanceDelegateEpoch.Slot.ROUTE -> originalGuidance.routeGuideDelegate
                LegacyGuidanceDelegateEpoch.Slot.SAFETY -> originalGuidance.safetyGuideDelegate
                LegacyGuidanceDelegateEpoch.Slot.VOICE -> originalGuidance.voiceGuideDelegate
                LegacyGuidanceDelegateEpoch.Slot.CITS -> originalGuidance.citsGuideDelegate
            }
            LegacyGuidanceHostIngress.InstalledDelegateRecoveryRead.Value(value)
        }
    } catch (_: Exception) { LegacyGuidanceHostIngress.InstalledDelegateRecoveryRead.Failed }

    fun makePort(originalGuidance: Any, candidate: Any,
        binding: LegacyGuidanceFirstStartAssociation.Binding,
        key: LegacyGuidanceHostIngress.ProxyKey): LegacyGuidanceDelegateSlots.SlotPort? = try {
        if (!mainLane() || originalGuidance !is KNGuidance ||
            candidate !is LegacyGuidanceDelegateProxy || candidate.detached ||
            candidate.binding !== binding || candidate.proxyKey !== key ||
            candidate.proxyKey.binding !== binding) null
        else LegacyGuidanceSdkSlotPort(originalGuidance, candidate)
    } catch (_: Exception) { null }
}
