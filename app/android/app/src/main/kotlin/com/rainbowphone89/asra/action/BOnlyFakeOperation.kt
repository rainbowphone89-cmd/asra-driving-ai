package com.rainbowphone89.asra.action

import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/** Neutral fake-only facts. No SDK object, mutable response or caller authority is stored. */
internal data class BOnlyFakeFacts(
    val errorPresent: Boolean,
    val tripPresent: Boolean,
    val activeTripAlias: Boolean = false,
    val contextApproved: Boolean = true,
)

internal enum class BOnlyFakeCallbackDisposition {
    RESERVED,
    DROPPED_DUPLICATE,
    DROPPED_STALE,
}

/** The only concrete implementations belong in tests. There is no SDK executor. */
internal fun interface BOnlyFakeExecutor {
    fun invoke(completion: (BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)
}

/**
 * Ingress never acquires the observer monitor or waits for an owner drain.
 * Retirement wins over all later owner-side publication.
 */
internal class BOnlyFakeMailbox {
    private val retired = AtomicBoolean(false)
    private val first = AtomicReference<BOnlyFakeFacts?>(null)

    fun reserve(facts: BOnlyFakeFacts): BOnlyFakeCallbackDisposition {
        if (retired.get()) return BOnlyFakeCallbackDisposition.DROPPED_STALE
        if (!first.compareAndSet(null, facts.copy())) {
            return BOnlyFakeCallbackDisposition.DROPPED_DUPLICATE
        }
        return if (retired.get()) BOnlyFakeCallbackDisposition.DROPPED_STALE
        else BOnlyFakeCallbackDisposition.RESERVED
    }

    /** Read only inside the observer owner turn. */
    fun reserved(): BOnlyFakeFacts? = if (retired.get()) null else first.get()

    fun retire() {
        retired.set(true)
        first.set(null)
    }
}

/** Identity is checked against the owner's retained exact handle, never by a copied value. */
internal class BOnlyFakeOperationHandle private constructor(private val token: Any) {
    internal fun matches(exact: Any): Boolean = token === exact
    override fun toString(): String = "BOnlyFakeOperationHandle(REDACTED)"

    companion object {
        internal fun issue(token: Any): BOnlyFakeOperationHandle = BOnlyFakeOperationHandle(token)
    }
}

internal data class BOnlyFakeOperationResult(
    val status: String,
    val reason: String? = null,
    val handle: BOnlyFakeOperationHandle? = null,
) {
    val evidence: String? get() =
        if (status == "B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY") "FAKE_STATE_MACHINE_ONLY"
        else null
    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val factoryAcceptanceProven: Boolean get() = false
    val fuelExecution: String get() = "OFF"
    val sameContext: String get() = "SAME_CONTEXT_UNPROVEN"
    val atomicity: String get() = "UNPROVEN"

    override fun toString(): String = toSanitizedDiagnostic()

    fun toSanitizedDiagnostic(): String = buildString {
        append("B_ONLY_FAKE_OPERATION")
        append("\nstatus=").append(status)
        append("\nreason=").append(reason ?: "NONE")
        append("\nevidence=").append(evidence ?: "NONE")
        append("\ncurrently_owned=false")
        append("\noperation_authority_present=false")
        append("\nplanning_dispatch=false")
        append("\nexecution_authorized=false")
        append("\nfactory_acceptance_proven=false")
        append("\nfuel_execution=OFF")
        append("\nsame_context=SAME_CONTEXT_UNPROVEN")
        append("\natomicity=UNPROVEN")
    }
}
