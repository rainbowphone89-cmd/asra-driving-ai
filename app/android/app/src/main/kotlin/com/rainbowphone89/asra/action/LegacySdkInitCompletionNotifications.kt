package com.rainbowphone89.asra.action

import java.lang.ref.WeakReference

/** Process-only wakeups. Registry operations are local under the holder lock; delivery is outside it. */
internal class LegacySdkInitCompletionNotifications {
    enum class Kind { SUCCESS, DENIED }
    data class Outcome(val request: LegacySdkLineageHolder.InitRequest?,
        val lineage: LegacySdkLineageHolder.Lineage?, val kind: Kind)
    fun interface Observer { fun settled(outcome: Outcome) }

    class Ticket internal constructor(observer: Observer,
        internal var request: LegacySdkLineageHolder.InitRequest?,
        internal var lineage: LegacySdkLineageHolder.Lineage?) {
        private val observer = WeakReference(observer)
        @Volatile private var cancelled = false
        private var delivered: Outcome? = null
        fun cancel() { cancelled = true; observer.clear() }
        internal fun alive(): Boolean = !cancelled && observer.get() != null
        internal fun deliver(outcome: Outcome) {
            val callback = synchronized(this) {
                if (!alive() || delivered == outcome || delivered?.kind == Kind.DENIED) null
                else { delivered = outcome; observer.get() }
            } ?: return
            if (cancelled) return
            try { callback.settled(outcome) }
            catch (failure: Throwable) {
                if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                // Notification is observational: failure cannot escape into the vendor expression.
            }
        }
    }

    private val tickets = mutableListOf<Ticket>()
    internal fun register(observer: Observer, request: LegacySdkLineageHolder.InitRequest?,
        lineage: LegacySdkLineageHolder.Lineage?): Ticket {
        tickets.removeAll { !it.alive() }
        return Ticket(observer, request, lineage).also { tickets.add(it) }
    }
    internal fun bind(request: LegacySdkLineageHolder.InitRequest) {
        tickets.removeAll { !it.alive() }
        tickets.filter { it.request == null && it.lineage == null }.forEach { it.request = request }
    }
    internal fun select(outcome: Outcome): List<Ticket> {
        tickets.removeAll { !it.alive() }
        return tickets.filter { (it.request != null && it.request === outcome.request) ||
            (it.lineage != null && it.lineage === outcome.lineage) }.toList()
    }
}
