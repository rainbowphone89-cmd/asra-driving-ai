package com.rainbowphone89.asra.action

/**
 * Dormant app-side delegate decision state. Slot operations, callback payloads, observation,
 * host effects, root settlement and SDK calls belong to a separately reviewed integration.
 * Supplied slot/association/cleanup outcomes are trusted external evidence, never SDK proof.
 * No caller-supplied code runs while [lock] is held. The only other monitor (ownership) is
 * consulted before, never from inside, this monitor.
 */
internal class LegacyGuidanceDelegateEpoch private constructor(
    private val ownership: LegacyGuidanceOwnership,
    private val attempt: LegacyGuidanceOwnership.Attempt,
    private val identity: LegacyGuidanceOwnership.Identity,
) {
    enum class Slot { STATE, LOCATION, ROUTE, SAFETY, VOICE, CITS }
    enum class Readback { EXACT_OWN, NULL_SLOT, FOREIGN, READ_FAILED }
    enum class Cleanup { CONFIRMED_NULL, EXACT_OWN_DETACHED, FOREIGN_PRESENT,
        GETTER_FAILED, CLEAR_SETTER_FAILED, READBACK_FAILED }
    enum class Loss { HOST, VIEW, CLAIM, LINEAGE }
    enum class Start { UNCLAIMED, IN_PROGRESS, ASSOCIATED, COMMITTED, REJECTED }
    enum class RejectReason { REQUIRED_READ_FAILED, ASSOCIATION_FALSE, OBSERVE_FAILED }
    enum class Presentation { NOT_STARTED, ACTIVE, ENDED }
    enum class Voice { DENIED, MAY_QUERY_CURRENT_HOST }

    class InstallReceipt private constructor(private val owner: LegacyGuidanceDelegateEpoch) {
        companion object { internal fun of(owner: LegacyGuidanceDelegateEpoch) = InstallReceipt(owner) }
        internal fun belongsTo(owner: LegacyGuidanceDelegateEpoch) = this.owner === owner
    }
    class StartClaim private constructor(private val owner: LegacyGuidanceDelegateEpoch) {
        companion object { internal fun of(owner: LegacyGuidanceDelegateEpoch) = StartClaim(owner) }
        internal fun belongsTo(owner: LegacyGuidanceDelegateEpoch) = this.owner === owner
    }
    class DeliveryClaim private constructor(private val owner: LegacyGuidanceDelegateEpoch) {
        companion object { internal fun of(owner: LegacyGuidanceDelegateEpoch) = DeliveryClaim(owner) }
        internal fun belongsTo(owner: LegacyGuidanceDelegateEpoch) = this.owner === owner
    }
    class EndClaim private constructor(private val owner: LegacyGuidanceDelegateEpoch,
                                       val presentationEffects: Boolean) {
        companion object {
            internal fun of(owner: LegacyGuidanceDelegateEpoch, effects: Boolean) = EndClaim(owner, effects)
        }
        internal fun belongsTo(owner: LegacyGuidanceDelegateEpoch) = this.owner === owner
    }
    class CleanupReceipt private constructor(private val owner: LegacyGuidanceDelegateEpoch) {
        companion object { internal fun of(owner: LegacyGuidanceDelegateEpoch) = CleanupReceipt(owner) }
        internal fun belongsTo(owner: LegacyGuidanceDelegateEpoch) = this.owner === owner
    }

    data class Diagnostic(val attemptedMask: Int, val returnedMask: Int,
                          val verifiedOwnMask: Int, val detachedConfirmedMask: Int,
                          val installComplete: Boolean, val armed: Boolean, val revoked: Boolean,
                          val cleanupFailed: Boolean, val start: Start,
                          val presentation: Presentation, val lossMask: Int,
                          val rejectReason: RejectReason?)

    private val lock = Any()
    private var attemptedMask = 0
    private var returnedMask = 0
    private var verifiedOwnMask = 0
    private var detachedConfirmedMask = 0
    private var installingSlot: Slot? = null
    private var installReceipt: InstallReceipt? = null
    private var armed = false
    private var revoked = false
    private var cleanupFailed = false
    private var noEntryDisarmConfirmed = false
    private var originalLaunchCleaned = false
    private var producersRetired = false
    private var cleanupReceipt: CleanupReceipt? = null
    private var start = Start.UNCLAIMED
    private var rejectReason: RejectReason? = null
    private var startClaim: StartClaim? = null
    private var presentation = Presentation.NOT_STARTED
    private var deliveryClaim: DeliveryClaim? = null
    private var endClaim: EndClaim? = null
    private var lossMask = 0

    /**
     * This is the sole reservation seam: seal the exact PREPARED tuple once, then construct its
     * immutable epoch. A previously sealed, foreign or otherwise refused token creates nothing.
     * The delegate epoch marker must already be part of [identity]. No entry is consumed here.
     */
    companion object {
        private const val ALL = 0b111111

        fun reserveBySealing(ownership: LegacyGuidanceOwnership,
                             attempt: LegacyGuidanceOwnership.Attempt,
                             identity: LegacyGuidanceOwnership.Identity): LegacyGuidanceDelegateEpoch? =
            if (ownership.seal(attempt, identity)) LegacyGuidanceDelegateEpoch(ownership, attempt, identity)
            else null
    }

    private fun bit(slot: Slot): Int = 1 shl slot.ordinal
    private fun installed(): Boolean = installReceipt != null
    private fun active(): Boolean = installed() && armed && !revoked && !cleanupFailed && lossMask == 0
    private fun consumed(): Boolean = ownership.matchesConsumedAttempt(attempt, identity)
    private fun exactStart(claim: StartClaim) = claim.belongsTo(this) && startClaim === claim
    private fun exactDelivery(claim: DeliveryClaim) = claim.belongsTo(this) && deliveryClaim === claim

    /** Record BEFORE invoking a setter. Only a sequential, previously verified prefix proceeds. */
    fun recordSetterAttempt(slot: Slot): Boolean = synchronized(lock) {
        if (revoked || armed || installed() || cleanupFailed || installingSlot != null ||
            slot.ordinal != Integer.bitCount(verifiedOwnMask) ||
            attemptedMask and bit(slot) != 0
        ) false else {
            attemptedMask = attemptedMask or bit(slot)
            installingSlot = slot
            true
        }
    }

    fun recordSetterReturn(slot: Slot): Boolean = synchronized(lock) {
        if (revoked || cleanupFailed || installingSlot != slot || returnedMask and bit(slot) != 0) false
        else { returnedMask = returnedMask or bit(slot); true }
    }

    /** Caller performed a separate identity getter. A return from setter is insufficient. */
    fun recordInstallReadback(slot: Slot, result: Readback): Boolean = synchronized(lock) {
        if (revoked || cleanupFailed || installingSlot != slot ||
            returnedMask and bit(slot) == 0 || verifiedOwnMask and bit(slot) != 0
        ) false else when (result) {
            Readback.EXACT_OWN -> {
                verifiedOwnMask = verifiedOwnMask or bit(slot)
                installingSlot = null
                true
            }
            Readback.NULL_SLOT -> { installingSlot = null; false }
            Readback.FOREIGN, Readback.READ_FAILED -> { cleanupFailed = true; false }
        }
    }

    /** Receipt proves the six *reported* getters, not an atomic vendor transaction. */
    fun finishInstall(): InstallReceipt? = synchronized(lock) {
        if (revoked || armed || cleanupFailed || installingSlot != null ||
            attemptedMask != ALL || returnedMask != ALL || verifiedOwnMask != ALL
        ) null else installReceipt ?: InstallReceipt.of(this).also { installReceipt = it }
    }

    fun arm(receipt: InstallReceipt): Boolean = synchronized(lock) {
        if (!receipt.belongsTo(this) || installReceipt !== receipt || revoked || cleanupFailed || armed)
            false else { armed = true; true }
    }

    fun revoke(): Boolean = synchronized(lock) {
        if (revoked) false else { revoked = true; deliveryClaim = null; true }
    }

    /** An exact C.disarm, or exact pre-entry host/lineage disarm, was established externally. */
    fun recordNoEntryDisarm(): Boolean {
        if (consumed()) return false
        return synchronized(lock) {
            if (!revoked || noEntryDisarmConfirmed) false
            else { noEntryDisarmConfirmed = true; true }
        }
    }

    /** Revocation precedes external compare/detach. Every slot, including a throwing setter, is read. */
    fun recordCleanup(slot: Slot, outcome: Cleanup): Boolean = synchronized(lock) {
        if (!revoked || cleanupReceipt != null) false
        else when (outcome) {
            Cleanup.FOREIGN_PRESENT, Cleanup.GETTER_FAILED,
            Cleanup.CLEAR_SETTER_FAILED, Cleanup.READBACK_FAILED -> {
                cleanupFailed = true; false
            }
            Cleanup.CONFIRMED_NULL -> {
                if (detachedConfirmedMask and bit(slot) != 0) false
                else { detachedConfirmedMask = detachedConfirmedMask or bit(slot); true }
            }
            Cleanup.EXACT_OWN_DETACHED -> {
                if (detachedConfirmedMask and bit(slot) != 0) false
                else if (attemptedMask and bit(slot) == 0) { cleanupFailed = true; false }
                else { detachedConfirmedMask = detachedConfirmedMask or bit(slot); true }
            }
        }
    }

    fun recordOriginalLaunchCleaned(): Boolean = synchronized(lock) {
        if (!revoked || originalLaunchCleaned) false else { originalLaunchCleaned = true; true }
    }

    fun recordProducersRetired(): Boolean = synchronized(lock) {
        if (!revoked || producersRetired) false else { producersRetired = true; true }
    }

    /** C is checked BEFORE the epoch lock; disarm evidence makes the no-entry fact stable. */
    fun noEntryCleanupReceipt(): CleanupReceipt? {
        if (consumed()) return null
        return synchronized(lock) {
            if (!revoked || cleanupFailed || !noEntryDisarmConfirmed ||
                detachedConfirmedMask != ALL || !originalLaunchCleaned || !producersRetired
            ) null else cleanupReceipt ?: CleanupReceipt.of(this).also { cleanupReceipt = it }
        }
    }

    /** Effective ingress requires an exact consumed tuple; arm alone grants nothing. */
    fun claimFirstStart(): StartClaim? {
        if (!consumed()) return null
        return synchronized(lock) {
            if (!active() || presentation == Presentation.ENDED || start != Start.UNCLAIMED) null
            else StartClaim.of(this).also { startClaim = it; start = Start.IN_PROGRESS }
        }
    }

    /** Trusted wrapper reports an already completed exact original-owner association. */
    fun recordAssociationSucceeded(claim: StartClaim): Boolean = synchronized(lock) {
        if (!exactStart(claim) || start != Start.IN_PROGRESS || revoked ||
            lossMask != 0 || presentation == Presentation.ENDED
        ) false
        else { start = Start.ASSOCIATED; true }
    }

    fun rejectFirstStart(claim: StartClaim, reason: RejectReason): Boolean = synchronized(lock) {
        if (!exactStart(claim) || start != Start.IN_PROGRESS) false
        else { start = Start.REJECTED; rejectReason = reason; true }
    }

    /** Caller performed C.observe(START_OBSERVED) outside this lock, after association=true. */
    fun commitStartHistory(claim: StartClaim, observed: Boolean): Boolean = synchronized(lock) {
        if (!exactStart(claim) || start != Start.ASSOCIATED) false
        else if (!observed) {
            start = Start.REJECTED
            rejectReason = RejectReason.OBSERVE_FAILED
            false
        }
        else {
            start = Start.COMMITTED
            if (presentation != Presentation.ENDED && !revoked && lossMask == 0)
                presentation = Presentation.ACTIVE
            true
        }
    }

    /** Non-authoritative ingress token; caller still rechecks exact original H/claim/V/L. */
    fun claimDelivery(): DeliveryClaim? {
        if (!consumed()) return null
        return synchronized(lock) {
            if (!active() || start != Start.COMMITTED ||
                presentation != Presentation.ACTIVE || deliveryClaim != null
            ) null else DeliveryClaim.of(this).also { deliveryClaim = it }
        }
    }

    fun deliveryStillCurrent(claim: DeliveryClaim): Boolean {
        if (!consumed()) return false
        return synchronized(lock) {
            exactDelivery(claim) && active() && start == Start.COMMITTED &&
                presentation == Presentation.ACTIVE
        }
    }

    fun releaseDelivery(claim: DeliveryClaim): Boolean = synchronized(lock) {
        if (!exactDelivery(claim)) false else { deliveryClaim = null; true }
    }

    fun voicePermission(): Voice {
        if (!consumed()) return Voice.DENIED
        return synchronized(lock) {
            if (active() && start == Start.COMMITTED && presentation == Presentation.ACTIVE &&
                deliveryClaim == null
            ) Voice.MAY_QUERY_CURRENT_HOST else Voice.DENIED
        }
    }

    /** Latches end before the caller performs ANY external ended/view/UI effect. */
    fun claimEnd(): EndClaim? {
        if (!consumed()) return null
        return synchronized(lock) {
            if (!active() || presentation == Presentation.ENDED || endClaim != null) null
            else EndClaim.of(this, presentation == Presentation.ACTIVE).also {
                presentation = Presentation.ENDED
                deliveryClaim = null
                endClaim = it
            }
        }
    }

    fun endEffectsStillCurrent(claim: EndClaim): Boolean {
        if (!consumed()) return false
        return synchronized(lock) {
            claim.belongsTo(this) && endClaim === claim && claim.presentationEffects &&
                presentation == Presentation.ENDED && active()
        }
    }

    fun releaseEnd(claim: EndClaim): Boolean = synchronized(lock) {
        if (!claim.belongsTo(this) || endClaim !== claim) false
        else { endClaim = null; true }
    }

    fun lose(kind: Loss): Boolean = synchronized(lock) {
        if (lossMask and (1 shl kind.ordinal) != 0) false else {
            lossMask = lossMask or (1 shl kind.ordinal)
            deliveryClaim = null
            true
        }
    }

    fun inspect(): Diagnostic = synchronized(lock) {
        Diagnostic(attemptedMask, returnedMask, verifiedOwnMask, detachedConfirmedMask,
            installed(), armed, revoked, cleanupFailed, start, presentation, lossMask, rejectReason)
    }
}
