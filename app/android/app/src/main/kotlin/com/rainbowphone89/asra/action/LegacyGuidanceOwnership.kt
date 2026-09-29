package com.rainbowphone89.asra.action

/**
 * Dormant, SDK-free guidance reuse evidence. It never invokes a vendor method, settles a root,
 * forwards a callback, or grants a process-wide experiment reservation. The production instance
 * has an unknown baseline until a separately reviewed integration can establish a clean process.
 *
 * Callers must supply APP-OWNED, role-specific identity markers. Markers are not wrappers for SDK
 * objects and do not certify that a real SDK callback belongs to an attempt. No user code runs
 * while [lock] is held. A successful [enter] is only the one-shot decision immediately before a
 * future external vendor expression; it never means that expression succeeded or drained.
 */
internal class LegacyGuidanceOwnership private constructor(cleanTestProcess: Boolean) {
    enum class Phase { UNKNOWN_BASELINE, FREE, PREPARED, CONSUMED }
    enum class BaselineIssueResult { ISSUED, REFUSED }
    enum class Mode { INIT, NEW_DESTINATION }
    enum class Role { ROOT, LAUNCH_CLAIM, SDK_LINEAGE, GUIDANCE, TRIP, HOST_GENERATION, VIEW_ATTACHMENT, DELEGATE_EPOCH }
    enum class Route { SUCCESS, ERROR, EMPTY }
    enum class Event {
        NORMAL_RETURN, AMBIGUOUS_THROW, ROUTE_SUCCESS, ROUTE_ERROR, ROUTE_EMPTY,
        START_OBSERVED, GUIDANCE_ENDED, STOP_RETURN, CANCEL_RETURN, GUIDE_CANCEL_RETURN,
        SDK_RELEASE_RETURN,
    }
    enum class Quiescence { LOCALLY_ELIGIBLE_ONLY, BLOCKED }
    enum class Delivery { EXACT_CURRENT_INTERVAL, HOST_LOST, LINEAGE_INVALID, CLAIM_RETIRED, FOREIGN, UNKNOWN }

    /** Realm-minted marker with no wrapped object or serialization. Equality is never authority. */
    class Marker private constructor(private val realm: LegacyGuidanceOwnership, val role: Role) {
        companion object {
            internal fun create(realm: LegacyGuidanceOwnership, role: Role) = Marker(realm, role)
        }

        internal fun belongsTo(realm: LegacyGuidanceOwnership, expected: Role): Boolean =
            this.realm === realm && role == expected

        // Deliberately permits equal-looking impostors: every authority check uses ===.
        override fun equals(other: Any?): Boolean =
            other is Marker && other.realm === realm && other.role == role

        override fun hashCode(): Int = 31 * System.identityHashCode(realm) + role.hashCode()
    }

    /** Only a realm that currently owns this exact token can change it. */
    class Attempt private constructor(
        private val realm: LegacyGuidanceOwnership,
        val mode: Mode,
        internal val root: Marker,
        internal val lineage: Marker,
        internal val host: Marker,
        internal val view: Marker,
    ) {
        companion object {
            internal fun create(realm: LegacyGuidanceOwnership, mode: Mode, root: Marker,
                                lineage: Marker, host: Marker, view: Marker) =
                Attempt(realm, mode, root, lineage, host, view)
        }

        internal fun belongsTo(realm: LegacyGuidanceOwnership): Boolean = this.realm === realm
        internal var sealedIdentity: Identity? = null
        internal var disarmed: Boolean = false
        internal var cleanupFailed: Boolean = false
    }

    /** Caller-supplied exact markers for entry/observation; no raw vendor/host reference is held. */
    class Identity(
        val mode: Mode,
        val root: Marker,
        val claim: Marker,
        val lineage: Marker,
        val guidance: Marker,
        val trip: Marker,
        val host: Marker,
        val view: Marker,
        val delegateEpoch: Marker,
    )

    data class Diagnostic(
        val phase: Phase,
        val reuseConsumed: Boolean,
        val startObserved: Boolean,
        val hostLost: Boolean,
        val lineageInvalid: Boolean,
        val ambiguousThrow: Boolean,
        val normalReturn: Boolean,
        val guidanceEnded: Boolean,
        val lastRoute: Route?,
        val preparationDisarmed: Boolean,
        val cleanupFailed: Boolean,
    )

    private val lock = Any()
    private var phase = if (cleanTestProcess) Phase.FREE else Phase.UNKNOWN_BASELINE
    private var bootstrapDecisionSpent = cleanTestProcess
    private var current: Attempt? = null
    private var reuseConsumed = false
    private var startObserved = false
    private var hostLost = false
    private var lineageInvalid = false
    private var ambiguousThrow = false
    private var normalReturn = false
    private var guidanceEnded = false
    private var lastRoute: Route? = null

    /**
     * One startup decision for this realm. A refused first decision spends the bootstrap latch,
     * while preserving every ownership fact. This private routine is not a receiver API.
     */
    private fun issueCleanBaselineAtStartupOnce(): BaselineIssueResult = synchronized(lock) {
        if (bootstrapDecisionSpent) {
            BaselineIssueResult.REFUSED
        } else {
            bootstrapDecisionSpent = true
            if (phase != Phase.UNKNOWN_BASELINE || current != null || reuseConsumed ||
                startObserved || hostLost || lineageInvalid || ambiguousThrow ||
                normalReturn || guidanceEnded || lastRoute != null
            ) {
                BaselineIssueResult.REFUSED
            } else {
                phase = Phase.FREE
                BaselineIssueResult.ISSUED
            }
        }
    }

    /** Test-only simulated process; can issue its own fixed UNKNOWN realm, never a supplied target. */
    internal class IsolatedUnknownBootstrapFixture internal constructor() {
        val ownership = LegacyGuidanceOwnership(cleanTestProcess = false)
        fun issueAtStartup(): BaselineIssueResult = ownership.issueCleanBaselineAtStartupOnce()
    }

    /** Allocates a marker with no external payload. This is never proof of a clean baseline. */
    fun marker(role: Role): Marker = Marker.create(this, role)

    /** A single reversible lease. A refused attempt cannot change an existing owner. */
    fun prepare(mode: Mode, root: Marker, lineage: Marker, host: Marker, view: Marker): Attempt? =
        synchronized(lock) {
            if (phase != Phase.FREE || !valid(root, Role.ROOT) ||
                !valid(lineage, Role.SDK_LINEAGE) || !valid(host, Role.HOST_GENERATION) ||
                !valid(view, Role.VIEW_ATTACHMENT)
            ) null else Attempt.create(this, mode, root, lineage, host, view).also {
                current = it
                phase = Phase.PREPARED
            }
        }

    /** Binding is all-or-nothing and at most once; the original tuple can never be retargeted. */
    fun seal(attempt: Attempt, identity: Identity): Boolean = synchronized(lock) {
        if (!prepared(attempt) || attempt.disarmed || attempt.sealedIdentity != null || !matches(attempt, identity)) false
        else { attempt.sealedIdentity = identity; true }
    }

    /** Revokes a not-yet-entered token. No cleanup is performed or presumed here. */
    fun disarm(attempt: Attempt): Boolean = synchronized(lock) {
        if (!prepared(attempt) || attempt.disarmed) false else { attempt.disarmed = true; true }
    }

    /** Caller reports completion of its independently tracked, exact no-entry cleanup. */
    fun cleanupSucceeded(attempt: Attempt): Boolean = synchronized(lock) {
        if (!prepared(attempt) || !attempt.disarmed || attempt.cleanupFailed) false
        else {
            current = null
            phase = Phase.FREE
            true
        }
    }

    /** A failed/unknown cleanup permanently blocks this preparation in this realm. */
    fun cleanupFailed(attempt: Attempt): Boolean = synchronized(lock) {
        if (!prepared(attempt) || !attempt.disarmed || attempt.cleanupFailed) false
        else { attempt.cleanupFailed = true; true }
    }

    /** Irreversible, linearized decision; vendor entry must follow outside this core. */
    fun enter(attempt: Attempt, identity: Identity): Boolean = synchronized(lock) {
        if (!prepared(attempt) || attempt.disarmed || attempt.sealedIdentity == null ||
            !matches(attempt, identity) || !same(attempt.sealedIdentity!!, identity)
        ) false else {
            phase = Phase.CONSUMED
            reuseConsumed = true
            true
        }
    }

    /** A momentary C-local observation only; no lease, reservation, or vendor entry permission. */
    internal fun matchesPreparedAttempt(
        attempt: Attempt,
        identity: Identity,
    ): Boolean = synchronized(lock) {
        prepared(attempt) &&
            !attempt.disarmed &&
            attempt.sealedIdentity != null &&
            matches(attempt, identity) &&
            same(attempt.sealedIdentity!!, identity)
    }

    /** Exact consumed identity, independent of START_OBSERVED or any host/lineage eligibility. */
    fun matchesConsumedAttempt(attempt: Attempt, identity: Identity): Boolean = synchronized(lock) {
        phase == Phase.CONSUMED && current === attempt && attempt.belongsTo(this) &&
            attempt.sealedIdentity?.let { same(it, identity) } == true
    }

    /** Shape-only observations. None is a completion, cancellation or settlement receipt. */
    fun observe(attempt: Attempt, identity: Identity, event: Event): Boolean = synchronized(lock) {
        if (phase != Phase.CONSUMED || current !== attempt || !attempt.belongsTo(this) ||
            attempt.sealedIdentity?.let { same(it, identity) } != true
        ) false else {
            when (event) {
                Event.NORMAL_RETURN -> normalReturn = true
                Event.AMBIGUOUS_THROW -> ambiguousThrow = true
                Event.ROUTE_SUCCESS -> lastRoute = Route.SUCCESS
                Event.ROUTE_ERROR -> lastRoute = Route.ERROR
                Event.ROUTE_EMPTY -> lastRoute = Route.EMPTY
                Event.START_OBSERVED -> startObserved = true
                Event.GUIDANCE_ENDED -> guidanceEnded = true
                Event.STOP_RETURN, Event.CANCEL_RETURN, Event.GUIDE_CANCEL_RETURN,
                Event.SDK_RELEASE_RETURN -> Unit
            }
            true
        }
    }

    /** Host loss before entry disarms; after entry it only removes forwarding eligibility. */
    fun loseHost(attempt: Attempt): Boolean = synchronized(lock) {
        if (current !== attempt || !attempt.belongsTo(this)) false
        else when (phase) {
            Phase.PREPARED -> {
                if (attempt.disarmed) false else { attempt.disarmed = true; true }
            }
            Phase.CONSUMED -> { hostLost = true; true }
            else -> false
        }
    }

    /** SDK reinitialization is not a process reset. A pending lease needs no-entry cleanup. */
    fun invalidateLineage(attempt: Attempt): Boolean = synchronized(lock) {
        if (current !== attempt || !attempt.belongsTo(this)) false
        else when (phase) {
            Phase.PREPARED -> {
                if (attempt.disarmed) false else { attempt.disarmed = true; true }
            }
            Phase.CONSUMED -> { lineageInvalid = true; true }
            else -> false
        }
    }

    /** Only an advisory local fact. A separate process coordinator controls B reservation. */
    fun quiescenceForDiagnostics(): Quiescence = synchronized(lock) {
        if (phase == Phase.FREE && !reuseConsumed) Quiescence.LOCALLY_ELIGIBLE_ONLY else Quiescence.BLOCKED
    }

    /** Does no forwarding. Supplied freshness facts must be verified independently at delivery. */
    fun classifyDelivery(attempt: Attempt, identity: Identity,
                         exactHostCurrent: Boolean, exactClaimCurrent: Boolean,
                         exactLineageCurrent: Boolean): Delivery = synchronized(lock) {
        when {
            !attempt.belongsTo(this) -> Delivery.FOREIGN
            current !== attempt || phase != Phase.CONSUMED -> Delivery.UNKNOWN
            attempt.sealedIdentity?.let { same(it, identity) } != true -> Delivery.FOREIGN
            lineageInvalid || !exactLineageCurrent -> Delivery.LINEAGE_INVALID
            hostLost || !exactHostCurrent -> Delivery.HOST_LOST
            !exactClaimCurrent -> Delivery.CLAIM_RETIRED
            !startObserved -> Delivery.UNKNOWN
            else -> Delivery.EXACT_CURRENT_INTERVAL
        }
    }

    fun inspect(): Diagnostic = synchronized(lock) {
        Diagnostic(phase, reuseConsumed, startObserved, hostLost, lineageInvalid, ambiguousThrow,
            normalReturn, guidanceEnded, lastRoute, current?.disarmed == true,
            current?.cleanupFailed == true)
    }

    private fun prepared(attempt: Attempt): Boolean =
        phase == Phase.PREPARED && current === attempt && attempt.belongsTo(this)

    private fun valid(marker: Marker, role: Role): Boolean = marker.belongsTo(this, role)

    private fun matches(attempt: Attempt, identity: Identity): Boolean =
        identity.mode == attempt.mode && identity.root === attempt.root &&
            identity.lineage === attempt.lineage && identity.host === attempt.host &&
            identity.view === attempt.view && valid(identity.claim, Role.LAUNCH_CLAIM) &&
            valid(identity.guidance, Role.GUIDANCE) && valid(identity.trip, Role.TRIP) &&
            valid(identity.delegateEpoch, Role.DELEGATE_EPOCH)

    private fun same(left: Identity, right: Identity): Boolean =
        left.mode == right.mode && left.root === right.root && left.claim === right.claim &&
            left.lineage === right.lineage && left.guidance === right.guidance &&
            left.trip === right.trip && left.host === right.host && left.view === right.view &&
            left.delegateEpoch === right.delegateEpoch

    companion object {
        private val dormant by lazy { LegacyGuidanceOwnership(cleanTestProcess = false) }

        /** The raw production app cannot claim a clean guidance baseline. */
        fun dormantProduction(): LegacyGuidanceOwnership = dormant

        /**
         * Dormant trusted startup seam. Resolves only the canonical production singleton.
         * No product caller is connected in this slice; accessor lookup alone never issues.
         */
        internal fun issueProductionCleanBaselineAtStartup(): BaselineIssueResult =
            dormant.issueCleanBaselineAtStartupOnce()

        /** Distinct UNKNOWN simulated process for tests; no foreign target input. */
        internal fun isolatedUnknownBootstrapForTest(): IsolatedUnknownBootstrapFixture =
            IsolatedUnknownBootstrapFixture()

        /** Isolated simulated process for deterministic fake tests ONLY; never a production reset. */
        internal fun isolatedCleanTestRealm(): LegacyGuidanceOwnership =
            LegacyGuidanceOwnership(cleanTestProcess = true)
    }
}
