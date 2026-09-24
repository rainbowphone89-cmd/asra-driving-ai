package com.rainbowphone89.asra.action

/**
 * A test-realm capability only. Ordinary production has no controller/issuer or
 * initialization/lifecycle transport. An SDK install or caller Boolean cannot issue one.
 */
internal class BOnlySdkReadiness private constructor(
    private val controller: TestController,
    private val owner: ActiveGuidanceObservationState,
    private val process: Any,
    private val attempt: Any,
    private val generation: Long,
    private val attachment: Any,
) {
    fun isCurrent(exactOwner: ActiveGuidanceObservationState): Boolean =
        owner === exactOwner && controller.matches(
            owner, process, attempt, generation, attachment,
        )

    internal class TestController private constructor(
        private val process: Any,
    ) {
        private var owner: ActiveGuidanceObservationState? = null
        private var attempt: Any? = null
        private var attachment: Any? = null
        private var generation: Long = 0
        private var succeeded = false
        private var closed = false

        @Synchronized fun beginInitialization(exactOwner: ActiveGuidanceObservationState): Any {
            owner = exactOwner
            attempt = Any()
            attachment = null
            succeeded = false
            if (generation == Long.MAX_VALUE) closed = true
            return attempt!!
        }

        @Synchronized fun completed(token: Any, success: Boolean): Boolean {
            if (closed || token !== attempt) return false
            if (!success) { succeeded = false; attachment = null; return false }
            generation++
            succeeded = true
            return true
        }

        @Synchronized fun attach(exactOwner: ActiveGuidanceObservationState): BOnlySdkReadiness? {
            if (closed || !succeeded || owner !== exactOwner) return null
            val binding = Any()
            attachment = binding
            return BOnlySdkReadiness(this, exactOwner, process, attempt!!, generation, binding)
        }

        @Synchronized fun loseForeground() { attachment = null }
        @Synchronized fun reinitialized() {
            attempt = null; attachment = null; succeeded = false
        }
        @Synchronized fun restart() {
            closed = true; attempt = null; attachment = null; succeeded = false
        }
        @Synchronized internal fun matches(
            exactOwner: ActiveGuidanceObservationState,
            processToken: Any, attemptToken: Any, exactGeneration: Long, exactAttachment: Any,
        ) = !closed && process === processToken && owner === exactOwner &&
            attempt === attemptToken && succeeded && generation == exactGeneration &&
            attachment === exactAttachment

        companion object {
            /** A fresh isolated simulation process; never used by production creation. */
            internal fun isolated(): TestController = TestController(Any())
        }
    }
}
