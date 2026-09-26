package com.rainbowphone89.asra.action

/** Dormant synchronous association only. No callback forwarding or delivery permission. */
internal object LegacyGuidanceFirstStartAssociation {
    /** Reservation fixes C, its exact sealed tuple, and E together; no substitute epoch is accepted. */
    class Binding private constructor(
        val ownership: LegacyGuidanceOwnership,
        val attempt: LegacyGuidanceOwnership.Attempt,
        val identity: LegacyGuidanceOwnership.Identity,
        val epoch: LegacyGuidanceDelegateEpoch,
    ) {
        companion object {
            fun reserve(ownership: LegacyGuidanceOwnership,
                        attempt: LegacyGuidanceOwnership.Attempt,
                        identity: LegacyGuidanceOwnership.Identity): Binding? {
                val epoch = LegacyGuidanceDelegateEpoch.reserveBySealing(ownership, attempt, identity)
                    ?: return null
                return Binding(ownership, attempt, identity, epoch)
            }
        }
    }

    /** Raw objects are invocation-local. Markers in [Binding] alone do not authenticate them. */
    class Original(
        val process: LegacyHostGeneration.ProcessOwner,
        val generation: LegacyHostGeneration,
        val claim: LegacyHostGeneration.LaunchClaim,
        val root: AppWideFactoryAdmission.LegacyRoot,
        val host: Any,
        val owner: ActiveGuidanceObservationState,
        val trip: Any,
        val guidance: Any,
        val view: Any,
        val lineage: Any,
    )

    enum class Code {
        ENTRY_MONITOR_REFUSED, CLAIM_REFUSED, REQUIRED_READ_FAILED, FRESHNESS_REFUSED, HOST_REFUSED,
        ASSOCIATION_FALSE, MUTATION_FAILED, RECEIPT_REFUSED, OBSERVE_FAILED,
        HISTORY_COMMIT_FAILED, HISTORY_COMMITTED,
    }

    class Outcome private constructor(
        val code: Code,
        val hostRefusal: LegacyHostGeneration.Refusal? = null,
        val hostEffect: LegacyHostGeneration.Effect? = null,
    ) {
        companion object {
            internal fun of(code: Code, refusal: LegacyHostGeneration.Refusal? = null,
                            effect: LegacyHostGeneration.Effect? = null) =
                Outcome(code, refusal, effect)
        }
    }

    /**
     * Caller supplies a copied observation and an app-owned exact-original freshness check.
     * Both callbacks run outside C/E/H/O monitors on the agreed serialized delivery lane.
     * No caller-supplied function runs inside H.bind's deterministic H -> O mutation.
     */
    fun associate(binding: Binding, original: Original,
                  readObservation: () -> ActiveGuidanceSdkObservation,
                  readAppFreshness: (Original) -> Boolean): Outcome {
        // Reject a caller's inherited exact O monitor before any core lock or StartClaim.
        if (Thread.holdsLock(original.owner)) return Outcome.of(Code.ENTRY_MONITOR_REFUSED)
        val epoch = binding.epoch
        val startClaim = epoch.claimFirstStart() ?: return Outcome.of(Code.CLAIM_REFUSED)

        fun reject(code: Code, reason: LegacyGuidanceDelegateEpoch.RejectReason,
                   refusal: LegacyHostGeneration.Refusal? = null,
                   effect: LegacyHostGeneration.Effect? = null): Outcome {
            epoch.rejectFirstStart(startClaim, reason)
            return Outcome.of(code, refusal, effect)
        }

        // The callback can reenter app code. Check all core facts again after it returns.
        fun coreCurrent(): Boolean {
            if (!binding.ownership.matchesConsumedAttempt(binding.attempt, binding.identity)) return false
            val state = epoch.inspect()
            return state.installComplete && state.armed && !state.revoked && !state.cleanupFailed &&
                state.lossMask == 0 && state.start == LegacyGuidanceDelegateEpoch.Start.IN_PROGRESS &&
                state.presentation != LegacyGuidanceDelegateEpoch.Presentation.ENDED
        }

        fun fresh(): Outcome? {
            if (!coreCurrent()) return reject(Code.FRESHNESS_REFUSED,
                LegacyGuidanceDelegateEpoch.RejectReason.ASSOCIATION_FALSE)
            val effect = original.process.effectAtDelivery(original.generation, original.claim,
                original.root, original.host, original.owner)
            if (effect != LegacyHostGeneration.Effect.CURRENT) return reject(Code.HOST_REFUSED,
                LegacyGuidanceDelegateEpoch.RejectReason.ASSOCIATION_FALSE, effect = effect)
            val appCurrent = try { readAppFreshness(original) } catch (_: Throwable) { false }
            if (!appCurrent || !coreCurrent()) return reject(Code.FRESHNESS_REFUSED,
                LegacyGuidanceDelegateEpoch.RejectReason.ASSOCIATION_FALSE)
            val after = original.process.effectAtDelivery(original.generation, original.claim,
                original.root, original.host, original.owner)
            if (after != LegacyHostGeneration.Effect.CURRENT) return reject(Code.HOST_REFUSED,
                LegacyGuidanceDelegateEpoch.RejectReason.ASSOCIATION_FALSE, effect = after)
            return null
        }

        fresh()?.let { return it }
        original.owner.beginLiveEvent("GUIDANCE_START_ENTRY")
        try {
            val copied = try { readObservation() } catch (_: Throwable) {
                return reject(Code.REQUIRED_READ_FAILED,
                    LegacyGuidanceDelegateEpoch.RejectReason.REQUIRED_READ_FAILED)
            }
            val frozen = try { freeze(copied, original.trip) } catch (_: Throwable) { null }
                ?: return reject(Code.REQUIRED_READ_FAILED,
                    LegacyGuidanceDelegateEpoch.RejectReason.REQUIRED_READ_FAILED)
            fresh()?.let { return it }

            val bound = original.process.bind(original.generation, original.claim, original.root,
                original.host, original.owner) { exactOwner, number ->
                // No SDK getter, app callback, C/E call, or forwarding under H/O monitors.
                val owner = exactOwner as ActiveGuidanceObservationState
                owner === original.owner &&
                    owner.isCurrentPendingLaunch(number, original.trip) &&
                    owner.onGuidanceStarted(original.trip, frozen.goal, frozen.vias, frozen.configuration)
            }
            when (bound) {
                is LegacyHostGeneration.Result.Refused -> return if (
                    bound.reason == LegacyHostGeneration.Refusal.MUTATION_FAILED
                ) reject(Code.MUTATION_FAILED, LegacyGuidanceDelegateEpoch.RejectReason.ASSOCIATION_FALSE,
                    refusal = bound.reason)
                else reject(Code.HOST_REFUSED, LegacyGuidanceDelegateEpoch.RejectReason.ASSOCIATION_FALSE,
                    refusal = bound.reason)
                is LegacyHostGeneration.Result.Applied -> if (!bound.value) return reject(
                    Code.ASSOCIATION_FALSE, LegacyGuidanceDelegateEpoch.RejectReason.ASSOCIATION_FALSE)
            }

            // No external seam between a true bind and this receipt.
            if (!epoch.recordAssociationSucceeded(startClaim)) return reject(Code.RECEIPT_REFUSED,
                LegacyGuidanceDelegateEpoch.RejectReason.ASSOCIATION_FALSE)
            val observed = binding.ownership.observe(binding.attempt, binding.identity,
                LegacyGuidanceOwnership.Event.START_OBSERVED)
            val committed = epoch.commitStartHistory(startClaim, observed)
            if (!observed) return Outcome.of(Code.OBSERVE_FAILED)
            if (!committed) {
                epoch.revoke() // unexpected history failure cannot reopen ingress
                return Outcome.of(Code.HISTORY_COMMIT_FAILED)
            }
            return Outcome.of(Code.HISTORY_COMMITTED)
        } finally {
            original.owner.endLiveEvent()
        }
    }

    private class Frozen(
        val goal: ActiveGuidanceRead<ActiveGuidancePoiObservation>,
        val vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>>,
        val configuration: ActiveGuidanceConfigurationObservation,
    )

    private fun freeze(read: ActiveGuidanceSdkObservation, trip: Any): Frozen? {
        if (read.tripReadState != ActiveGuidanceReadState.VALUE || !read.tripPresent ||
            read.tripLocalReference == null || read.tripLocalReference !== trip ||
            read.goal.state != ActiveGuidanceReadState.VALUE
        ) return null
        val goal = read.goal.value ?: return null
        if (!goal.supportedProjectionComplete) return null
        val copiedGoal = goal.copy()
        val vias = when (read.vias.state) {
            ActiveGuidanceReadState.VALUE -> {
                val stops = read.vias.value ?: return null
                val detached = ArrayList<ActiveGuidancePoiObservation>(stops.size)
                for (stop in stops) {
                    if (!stop.supportedProjectionComplete) return null
                    detached.add(stop.copy())
                }
                ActiveGuidanceRead.value(detached.toList())
            }
            ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
            ActiveGuidanceReadState.READ_ERROR, ActiveGuidanceReadState.UNSUPPORTED -> return null
        }
        val config = read.configuration
        if (config.routePriority.state == ActiveGuidanceReadState.READ_ERROR ||
            config.routeAvoidOptions.state == ActiveGuidanceReadState.READ_ERROR) return null
        // Typed projections contain only immutable scalar reads. Copy wrapper/projection outside H/O.
        val route = when (config.routeConfiguration.state) {
            ActiveGuidanceReadState.VALUE -> ActiveGuidanceRead.value(
                config.routeConfiguration.value?.copy() ?: return null)
            ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
            ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceRead.readError()
            ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceRead.unsupported()
        }
        return Frozen(ActiveGuidanceRead.value(copiedGoal), vias,
            ActiveGuidanceConfigurationObservation(route, config.useMultiRoute.copy(),
                config.routePriority.copy(), config.routeAvoidOptions.copy()))
    }
}
