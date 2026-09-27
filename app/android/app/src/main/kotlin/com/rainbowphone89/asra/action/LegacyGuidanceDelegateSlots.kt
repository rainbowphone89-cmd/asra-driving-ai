package com.rainbowphone89.asra.action

/** Six opaque identities only; actual vendor setters/getters belong to a later adapter. */
internal object LegacyGuidanceDelegateSlots {
    private val order = LegacyGuidanceDelegateEpoch.Slot.values().toList()
    interface SlotPort {
        val binding: LegacyGuidanceFirstStartAssociation.Binding
        val proxyKey: LegacyGuidanceHostIngress.ProxyKey
        /** Fixed original guidance/proxy comparison; field-only, no SDK getter. */
        fun matchesOriginal(guidanceIdentity: Any): Boolean
        fun read(slot: LegacyGuidanceDelegateEpoch.Slot): LegacyGuidanceDelegateEpoch.Readback
        fun setOwn(slot: LegacyGuidanceDelegateEpoch.Slot)
        /** Compare current identity to exact own and clear only if it still matches. */
        fun clearOwn(slot: LegacyGuidanceDelegateEpoch.Slot)
    }

    sealed class InstallResult private constructor() {
        class Installed(val receipt: LegacyGuidanceDelegateEpoch.InstallReceipt): InstallResult()
        object Refused: InstallResult()
    }
    data class CleanupReport(val outcomes: Map<LegacyGuidanceDelegateEpoch.Slot,
                                     LegacyGuidanceDelegateEpoch.Cleanup>, val allClean: Boolean)

    private fun read(port: SlotPort, slot: LegacyGuidanceDelegateEpoch.Slot):
        LegacyGuidanceDelegateEpoch.Readback =
        try { port.read(slot) } catch (_: Exception) { LegacyGuidanceDelegateEpoch.Readback.READ_FAILED }

    /** Failed and foreign observations remain sticky even if cleanup later sees null. */
    private fun observedRead(endpoint: LegacyGuidanceHostIngress, port: SlotPort,
                             slot: LegacyGuidanceDelegateEpoch.Slot): LegacyGuidanceDelegateEpoch.Readback {
        val result = read(port, slot)
        val failure = when (result) {
            LegacyGuidanceDelegateEpoch.Readback.READ_FAILED -> LegacyGuidanceDelegateEpoch.Cleanup.GETTER_FAILED
            LegacyGuidanceDelegateEpoch.Readback.FOREIGN -> LegacyGuidanceDelegateEpoch.Cleanup.FOREIGN_PRESENT
            else -> null
        }
        if (failure != null) {
            endpoint.detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)
            port.binding.epoch.recordCleanup(slot, failure)
        }
        return result
    }

    /** No slot port is retained in an epoch/endpoint or in any cleanup receipt. */
    fun install(endpoint: LegacyGuidanceHostIngress, port: SlotPort): InstallResult {
        val b = port.binding
        if (port.proxyKey.binding !== b || endpoint.weakIngress.proxyKey !== port.proxyKey ||
            endpoint.weakIngress.binding !== b) return InstallResult.Refused
        var attempted = false
        var succeeded = false
        try {
            if (!endpoint.installFresh(port)) return InstallResult.Refused
            for (slot in order) {
                if (!endpoint.installFresh(port)) return InstallResult.Refused
                if (observedRead(endpoint, port, slot) != LegacyGuidanceDelegateEpoch.Readback.NULL_SLOT ||
                    !endpoint.installFresh(port)) return InstallResult.Refused
            }
            for (slot in order) {
                if (!endpoint.installFresh(port) ||
                    observedRead(endpoint, port, slot) != LegacyGuidanceDelegateEpoch.Readback.NULL_SLOT ||
                    !endpoint.installFresh(port)) return InstallResult.Refused
                if (!b.epoch.recordSetterAttempt(slot)) return InstallResult.Refused
                attempted = true
                if (!endpoint.installFresh(port)) return InstallResult.Refused
                port.setOwn(slot) // a throw is potentially written; cleanup inspects all six
                if (!endpoint.installFresh(port) || !b.epoch.recordSetterReturn(slot)) return InstallResult.Refused
                val result = observedRead(endpoint, port, slot)
                if (!endpoint.installFresh(port) || !b.epoch.recordInstallReadback(slot, result))
                    return InstallResult.Refused
            }
            for (slot in order) {
                if (!endpoint.installFresh(port) ||
                    observedRead(endpoint, port, slot) != LegacyGuidanceDelegateEpoch.Readback.EXACT_OWN ||
                    !endpoint.installFresh(port)) return InstallResult.Refused
            }
            if (!endpoint.installFresh(port)) return InstallResult.Refused
            val receipt = b.epoch.finishInstall() ?: return InstallResult.Refused
            if (!endpoint.armFresh(port)) return InstallResult.Refused
            succeeded = true
            return InstallResult.Installed(receipt)
        } catch (_: Exception) {
            return InstallResult.Refused
        } finally {
            if (!succeeded) {
                // Includes reentrant detach followed by a late setter write.
                endpoint.detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)
                if (attempted || b.epoch.inspect().revoked) cleanup(b, port)
            }
        }
    }

    /** No C.enter or vendor expression here. Owner rereads every actual slot just before arm. */
    fun arm(endpoint: LegacyGuidanceHostIngress, port: SlotPort,
            receipt: LegacyGuidanceDelegateEpoch.InstallReceipt): Boolean {
        val b = port.binding
        if (endpoint.weakIngress.binding !== b || endpoint.weakIngress.proxyKey !== port.proxyKey ||
            b.epoch.inspect().armed) return false
        var succeeded = false
        try {
            if (!endpoint.armFresh(port)) return false
            for (slot in order) {
                if (!endpoint.armFresh(port) ||
                    observedRead(endpoint, port, slot) != LegacyGuidanceDelegateEpoch.Readback.EXACT_OWN ||
                    !endpoint.armFresh(port)) return false
            }
            succeeded = endpoint.armFresh(port) && b.epoch.arm(receipt)
            return succeeded
        } finally {
            if (!succeeded) {
                endpoint.detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)
                cleanup(b, port)
            }
        }
    }

    /** Called after endpoint denial. Complete sweep, even for untouched/throwing-setter slots. */
    fun cleanup(binding: LegacyGuidanceFirstStartAssociation.Binding,
                port: SlotPort): CleanupReport {
        if (binding !== port.binding || port.proxyKey.binding !== binding ||
            !binding.epoch.inspect().revoked) return CleanupReport(emptyMap(), false)
        val outcomes = linkedMapOf<LegacyGuidanceDelegateEpoch.Slot, LegacyGuidanceDelegateEpoch.Cleanup>()
        for (slot in order) {
            val first = read(port, slot)
            val result = when (first) {
                LegacyGuidanceDelegateEpoch.Readback.NULL_SLOT -> LegacyGuidanceDelegateEpoch.Cleanup.CONFIRMED_NULL
                LegacyGuidanceDelegateEpoch.Readback.FOREIGN -> LegacyGuidanceDelegateEpoch.Cleanup.FOREIGN_PRESENT
                LegacyGuidanceDelegateEpoch.Readback.READ_FAILED -> LegacyGuidanceDelegateEpoch.Cleanup.GETTER_FAILED
                LegacyGuidanceDelegateEpoch.Readback.EXACT_OWN -> {
                    val again = read(port, slot)
                    when (again) {
                        LegacyGuidanceDelegateEpoch.Readback.NULL_SLOT -> LegacyGuidanceDelegateEpoch.Cleanup.CONFIRMED_NULL
                        LegacyGuidanceDelegateEpoch.Readback.FOREIGN -> LegacyGuidanceDelegateEpoch.Cleanup.FOREIGN_PRESENT
                        LegacyGuidanceDelegateEpoch.Readback.READ_FAILED -> LegacyGuidanceDelegateEpoch.Cleanup.GETTER_FAILED
                        LegacyGuidanceDelegateEpoch.Readback.EXACT_OWN -> {
                            val cleared = try { port.clearOwn(slot); true } catch (_: Exception) { false }
                            if (!cleared) LegacyGuidanceDelegateEpoch.Cleanup.CLEAR_SETTER_FAILED
                            else when (read(port, slot)) {
                                LegacyGuidanceDelegateEpoch.Readback.NULL_SLOT ->
                                    LegacyGuidanceDelegateEpoch.Cleanup.EXACT_OWN_DETACHED
                                else -> LegacyGuidanceDelegateEpoch.Cleanup.READBACK_FAILED
                            }
                        }
                    }
                }
            }
            outcomes[slot] = result
            binding.epoch.recordCleanup(slot, result)
        }
        val clean = outcomes.size == order.size && outcomes.values.all {
            it == LegacyGuidanceDelegateEpoch.Cleanup.CONFIRMED_NULL ||
                it == LegacyGuidanceDelegateEpoch.Cleanup.EXACT_OWN_DETACHED
        } && !binding.epoch.inspect().cleanupFailed
        if (!clean) {
            binding.ownership.disarm(binding.attempt)
            binding.ownership.cleanupFailed(binding.attempt)
        }
        return CleanupReport(outcomes.toMap(), clean)
    }
}
