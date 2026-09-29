package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.KNRoutePriority
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance
import com.kakaomobility.knsdk.trip.kntrip.KNTrip
import com.kakaomobility.knsdk.ui.view.KNNaviView

/**
 * Trusted, invocation-local INIT variant. Preparation does not touch vendor navigation state.
 * There is no generic executable closure between the irreversible enter and the vendor call.
 */
internal class LegacyGuidanceSdkInitEntry private constructor(
    private val view: KNNaviView,
    private val guidance: KNGuidance,
    private val trip: KNTrip,
    private val priority: KNRoutePriority,
    private val avoid: Int,
    override val requestedOptions: ActiveGuidanceRequestedRouteOptions,
    override val binding: LegacyGuidanceFirstStartAssociation.Binding,
) : LegacyGuidanceHostIngress.InitPlan {
    override val viewIdentity: Any get() = view
    override val guidanceIdentity: Any get() = guidance
    override val tripIdentity: Any get() = trip

    override fun enterAndInvoke(): LegacyGuidanceHostIngress.InitEntryResult {
        if (!binding.ownership.enter(binding.attempt, binding.identity))
            return LegacyGuidanceHostIngress.InitEntryResult.ENTER_REFUSED
        try {
            view.initWithGuidance(guidance, trip, priority, avoid)
        } catch (_: Exception) {
            val observed = binding.ownership.observe(binding.attempt, binding.identity,
                LegacyGuidanceOwnership.Event.AMBIGUOUS_THROW)
            return if (observed) LegacyGuidanceHostIngress.InitEntryResult.THREW_AMBIGUOUS
                else LegacyGuidanceHostIngress.InitEntryResult.INVARIANT_OBSERVATION_REJECTED
        }
        val observed = binding.ownership.observe(binding.attempt, binding.identity,
            LegacyGuidanceOwnership.Event.NORMAL_RETURN)
        return if (observed) LegacyGuidanceHostIngress.InitEntryResult.RETURNED
            else LegacyGuidanceHostIngress.InitEntryResult.INVARIANT_OBSERVATION_REJECTED
    }

    companion object {
        fun prepare(view: Any, guidance: Any, trip: Any,
                    options: ActiveGuidanceRequestedRouteOptions,
                    binding: LegacyGuidanceFirstStartAssociation.Binding):
            LegacyGuidanceHostIngress.InitPlan? {
            if (binding.identity.mode != LegacyGuidanceOwnership.Mode.INIT ||
                options.routeConfigurationArgumentState != ActiveGuidanceReadState.SDK_NULL)
                return null
            val w = view as? KNNaviView ?: return null
            val g = guidance as? KNGuidance ?: return null
            val t = trip as? KNTrip ?: return null
            val name = options.routePriority
            val priority = when (name) {
                "KNRoutePriority_Recommand", "KNRoutePriority_Time",
                "KNRoutePriority_Distance", "KNRoutePriority_HighWay",
                "KNRoutePriority_WideWay", "KNRoutePriority_Preferred" ->
                    KNRoutePriority.valueOf(name)
                else -> return null
            }
            return LegacyGuidanceSdkInitEntry(w, g, t, priority,
                options.routeAvoidOptions, options, binding)
        }
    }
}
