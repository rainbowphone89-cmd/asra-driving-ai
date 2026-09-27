package com.rainbowphone89.asra.action

/**
 * Dormant app-reported attachment-interval identity for one original Activity's attachment domain.
 * The trusted future owner proves physical install, current host/lineage and main-lane confinement
 * outside this core. Neither a returned handle nor a successful match is a lease or SDK permission.
 * Only local allocation and reference-state transitions occur under [lock].
 */
internal class LegacyViewAttachmentIdentity {
    class Attempt private constructor(
        private val owner: LegacyViewAttachmentIdentity,
        private val host: LegacyHostGeneration,
        private val lineage: LegacySdkLineageHolder.Lineage,
    ) {
        internal fun belongsTo(core: LegacyViewAttachmentIdentity): Boolean = owner === core
        internal fun matches(expectedHost: LegacyHostGeneration,
                             expectedLineage: LegacySdkLineageHolder.Lineage): Boolean =
            host === expectedHost && lineage === expectedLineage

        // Construction alone never publishes authority; commit must also match the exact pending P.
        internal fun issueToken(): Token = Token.issue(owner, host, lineage)

        companion object {
            internal fun issue(owner: LegacyViewAttachmentIdentity, host: LegacyHostGeneration,
                               lineage: LegacySdkLineageHolder.Lineage): Attempt =
                Attempt(owner, host, lineage)
        }
    }

    class Token private constructor(
        private val owner: LegacyViewAttachmentIdentity,
        private val host: LegacyHostGeneration,
        private val lineage: LegacySdkLineageHolder.Lineage,
    ) {
        internal fun belongsTo(core: LegacyViewAttachmentIdentity): Boolean = owner === core
        internal fun matches(expectedHost: LegacyHostGeneration,
                             expectedLineage: LegacySdkLineageHolder.Lineage): Boolean =
            host === expectedHost && lineage === expectedLineage

        companion object {
            internal fun issue(owner: LegacyViewAttachmentIdentity, host: LegacyHostGeneration,
                               lineage: LegacySdkLineageHolder.Lineage): Token =
                Token(owner, host, lineage)
        }
    }

    sealed class BeginResult private constructor() {
        class Begun internal constructor(val attempt: Attempt) : BeginResult()
        object Blocked : BeginResult()
    }

    sealed class CommitResult private constructor() {
        class Attached internal constructor(val token: Token) : CommitResult()
        object Refused : CommitResult()
    }

    enum class AbortResult { ABORTED, REFUSED }
    enum class RetireResult { RETIRED, REFUSED }
    enum class InvalidateResult { INVALIDATED, ALREADY_EMPTY }

    private val lock = Any()
    private var pending: Attempt? = null
    private var current: Token? = null

    /** Replacement retires the old token in this decision, before the caller removes any view. */
    internal fun beginAttachment(host: LegacyHostGeneration,
                                 lineage: LegacySdkLineageHolder.Lineage): BeginResult = synchronized(lock) {
        if (pending != null) BeginResult.Blocked
        else {
            val attempt = Attempt.issue(this, host, lineage)
            val result = BeginResult.Begun(attempt)
            current = null
            pending = attempt
            result
        }
    }

    /** A pending match is a snapshot; it does not prove parent membership or H/L freshness. */
    internal fun matchesPending(attempt: Attempt, host: LegacyHostGeneration,
                                lineage: LegacySdkLineageHolder.Lineage): Boolean = synchronized(lock) {
        attempt.belongsTo(this) && pending === attempt && attempt.matches(host, lineage)
    }

    /** The trusted caller reports successful installation/publication of its exact attempt. */
    internal fun commitAttached(attempt: Attempt): CommitResult = synchronized(lock) {
        if (!attempt.belongsTo(this) || pending !== attempt) CommitResult.Refused
        else {
            val token = attempt.issueToken()
            val result = CommitResult.Attached(token)
            pending = null
            current = token
            result
        }
    }

    internal fun abort(attempt: Attempt): AbortResult = synchronized(lock) {
        if (!attempt.belongsTo(this) || pending !== attempt) AbortResult.REFUSED
        else { pending = null; AbortResult.ABORTED }
    }

    internal fun currentToken(): Token? = synchronized(lock) { current }

    /** Local identity only. The future adapter separately rechecks H and the issuing Holder. */
    internal fun matchesCurrent(token: Token, host: LegacyHostGeneration,
                                lineage: LegacySdkLineageHolder.Lineage): Boolean = synchronized(lock) {
        token.belongsTo(this) && current === token && token.matches(host, lineage)
    }

    /** Delayed cleanup may retire only the exact token it captured, never its successor. */
    internal fun retireExact(token: Token): RetireResult = synchronized(lock) {
        if (!token.belongsTo(this) || current !== token) RetireResult.REFUSED
        else { current = null; RetireResult.RETIRED }
    }

    /**
     * ONLY a fresh synchronous, serialized owner/lifecycle/lineage decision may use this method.
     * Delayed stale cleanup must use abort(exact Attempt) or retireExact(exact Token) instead.
     * This core cannot authenticate caller freshness; trusted future placement must enforce it.
     */
    internal fun invalidateOwnerInterval(): InvalidateResult = synchronized(lock) {
        if (pending == null && current == null) InvalidateResult.ALREADY_EMPTY
        else {
            pending = null
            current = null
            InvalidateResult.INVALIDATED
        }
    }
}
