package com.rainbowphone89.asra.action

/** One request's identity/consumption bookkeeping, never map or SDK readiness.
 * Canonical custody is checked by the host; holder Dispatch independently gates
 * canonical lineage. Invalidation and each one-shot admission share this lock.
 * Provider/SDK effects run outside the lock and delivery needs a fresh host check.
 */
internal class MvpVoiceNavigationSession<C : Any, A : Any, P : Any>(val context: C, val action: A) {
    private enum class State { SEARCH_READY, SEARCHING, PROPOSED, CONFIRMED, LAUNCHING, INVALID }
    private val lock = Any()
    private var state = State.SEARCH_READY
    private var candidate: P? = null

    fun invalidate() = synchronized(lock) { state = State.INVALID; candidate = null }
    fun current(): Boolean = synchronized(lock) { state != State.INVALID }

    fun <R : Any> search(operation: () -> R): R? {
        synchronized(lock) {
            if (state != State.SEARCH_READY) return null
            state = State.SEARCHING
        }
        return operation()
    }

    fun propose(proposed: P): Boolean = synchronized(lock) {
        if (state != State.SEARCHING) return false
        candidate = proposed
        state = State.PROPOSED
        true
    }

    fun confirm(expectedAction: A, expectedCandidate: P): Boolean = synchronized(lock) {
        if (state != State.PROPOSED || action !== expectedAction || candidate !== expectedCandidate) return false
        state = State.CONFIRMED
        true
    }

    fun <R : Any> launch(operation: () -> R): R? {
        synchronized(lock) {
            if (state != State.CONFIRMED) return null
            state = State.LAUNCHING
        }
        return operation()
    }
}
