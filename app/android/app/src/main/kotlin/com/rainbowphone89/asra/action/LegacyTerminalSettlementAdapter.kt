package com.rainbowphone89.asra.action

import java.util.IdentityHashMap

/** Dormant, SDK-free app-response accounting. No production caller uses this adapter. */
internal class LegacyTerminalSettlementAdapter(private val admission: AppWideFactoryAdmission) {
    enum class Outcome { SUCCESS, ERROR_ONLY, EMPTY, STALE, MALFORMED_NULL, CONTRADICTORY }
    enum class Submission { NOT_STARTED, SUBMITTING, RETURNED_NORMALLY, THREW }

    enum class TerminalReason { ZERO_CHILD_SETTLED, CLOSE_REFUSED_AFTER_CLEANUP }
    data class TerminalTail(
        val root: AppWideFactoryAdmission.LegacyRoot,
        val reason: TerminalReason,
    )

    /** The owner supplies the exact registered initial step and captures only accounting evidence. */
    fun watchRoot(
        root: AppWideFactoryAdmission.LegacyRoot,
        initialStep: AppWideFactoryAdmission.WorkStep,
        observer: (TerminalTail) -> Unit,
    ) {
        val expected = when (root.kind) {
            AppWideFactoryAdmission.RootKind.G4_CHAIN -> AppWideFactoryAdmission.StepStage.G4_AROUND_SEARCH
            AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH -> AppWideFactoryAdmission.StepStage.ORDINARY_WORKER
        }
        require(initialStep.stage == expected)
        synchronized(lineageLock) {
            check(!rootObservers.containsKey(root) && !stepRoots.containsKey(initialStep))
            rootObservers[root] = observer
            stepRoots[initialStep] = root
        }
    }

    private val lineageLock = Any()
    private val stepRoots = IdentityHashMap<AppWideFactoryAdmission.WorkStep, AppWideFactoryAdmission.LegacyRoot>()
    private val rootObservers = IdentityHashMap<AppWideFactoryAdmission.LegacyRoot, (TerminalTail) -> Unit>()
    private val notifiedRoots = IdentityHashMap<AppWideFactoryAdmission.LegacyRoot, Boolean>()

    /** Called only after the coordinator has removed the parent and registered any children. */
    private fun settledLineage(
        parent: AppWideFactoryAdmission.WorkStep,
        children: List<AppWideFactoryAdmission.WorkStep>,
        reason: TerminalReason,
    ) {
        val delivery = synchronized(lineageLock) {
            val root = stepRoots.remove(parent) ?: return@synchronized null
            children.forEach { child ->
                check(stepRoots.put(child, root) == null)
            }
            if (children.isNotEmpty() || notifiedRoots.put(root, true) != null) null
            else rootObservers[root]?.let { it to TerminalTail(root, reason) }
        }
        // A failing observer cannot resurrect a removed step; the exact root remains live.
        // Observers are capture-only and are never invoked under adapter/coordinator locks.
        if (delivery != null) try {
            delivery.first(delivery.second)
        } catch (_: Throwable) {
            // One-shot failed delivery leaves the root blocking reservation.
        }
    }

    fun interface NoInvocationCleanup {
        fun run(queue: CleanupQueue)
    }

    /** One queue is allowed; both enqueue return and actual action execution are required. */
    inner class CleanupQueue internal constructor(private val owner: RefusedFactoryCleanup) {
        fun submit(enqueue: (() -> Unit) -> Unit, action: () -> Unit) {
            synchronized(owner.lock) {
                check(!owner.handlerReturned && !owner.queuedUsed && !owner.broken)
                owner.queuedUsed = true
            }
            try {
                enqueue {
                    val first = synchronized(owner.lock) {
                        if (owner.queuedClaimed || owner.broken) false
                        else { owner.queuedClaimed = true; true }
                    }
                    if (first) {
                        try { action() } catch (_: Throwable) { owner.breakUncertain() }
                        synchronized(owner.lock) { owner.queuedExecuted = true }
                        owner.finishIfReady()
                    }
                }
                synchronized(owner.lock) { owner.queuedReturned = true }
                owner.finishIfReady()
            } catch (_: Throwable) { owner.breakUncertain() }
        }
    }

    inner class RefusedFactoryCleanup internal constructor(
        private val step: AppWideFactoryAdmission.WorkStep,
    ) {
        internal val lock = Any()
        internal var handlerReturned = false
        internal var queuedUsed = false
        internal var queuedClaimed = false
        internal var queuedReturned = false
        internal var queuedExecuted = false
        internal var broken = false
        private var finalizing = false
        private val queue = CleanupQueue(this)

        fun run(cleanup: NoInvocationCleanup) {
            try {
                cleanup.run(queue)
                synchronized(lock) { handlerReturned = true }
                finishIfReady()
            } catch (_: Throwable) { breakUncertain() }
        }

        fun breakUncertain() {
            val first = synchronized(lock) {
                if (broken || finalizing) false else { broken = true; true }
            }
            if (first) admission.markUncertain(step)
        }

        fun finishIfReady() {
            val ready = synchronized(lock) {
                if (broken || finalizing || !handlerReturned ||
                    (queuedUsed && (!queuedReturned || !queuedExecuted))
                ) false else { finalizing = true; true }
            }
            if (!ready) return
            val children = admission.finishStep(step, emptyList())
            if (children == null) {
                admission.markUncertain(step)
                return
            }
            settledLineage(step, children, TerminalReason.CLOSE_REFUSED_AFTER_CLEANUP)
        }
    }

    fun interface ResponseSink {
        /** The reducer runs only for the first accepted app response. */
        fun accept(reduce: () -> Outcome): Boolean
    }

    /** The exact child remains in the coordinator until its enclosing dispatch has returned. */
    private enum class DispatchState { DISPATCHING, RETURNED_NORMALLY, THREW }
    private enum class EntryDecision { UNGUARDED, STAGED, REJECTED }
    private class DispatchGate(var state: DispatchState = DispatchState.DISPATCHING, var entry: (() -> Unit)? = null)
    private val dispatchLock = Any()
    private val dispatchGates = IdentityHashMap<AppWideFactoryAdmission.WorkStep, DispatchGate>()
    private var isolatedReturnProbe: ((Boolean) -> Unit)? = null

    /** An isolated fake may observe the completed handoff before the selected work runs. */
    internal fun installIsolatedReturnProbeForTest(probe: (Boolean) -> Unit) {
        check(admission !== AppWideFactoryAdmission.dormantProduction())
        synchronized(dispatchLock) { isolatedReturnProbe = probe }
    }

    private fun stageEntry(step: AppWideFactoryAdmission.WorkStep, entry: () -> Unit): EntryDecision =
        synchronized(dispatchLock) {
            val gate = dispatchGates[step] ?: return@synchronized EntryDecision.UNGUARDED
            if (gate.state == DispatchState.DISPATCHING && gate.entry == null) {
                gate.entry = entry
                EntryDecision.STAGED
            } else EntryDecision.REJECTED
        }

    private fun dispatchChild(child: AppWideFactoryAdmission.WorkStep, dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit) {
        val gate = DispatchGate()
        synchronized(dispatchLock) { check(dispatchGates.put(child, gate) == null) }
        try {
            try {
                dispatch(child)
            } catch (_: Throwable) {
                synchronized(dispatchLock) { gate.state = DispatchState.THREW }
                // No staged entry has run: the exact coordinator child is still live.
                check(admission.markUncertain(child))
                return
            }
            val (staged, probe) = synchronized(dispatchLock) {
                gate.state = DispatchState.RETURNED_NORMALLY
                val selected = gate.entry
                // An empty gate no longer owns a continuation. Release it in
                // the same critical section that publishes normal return:
                // the first later entry can claim the exact live child.
                if (selected == null) dispatchGates.remove(child)
                selected to isolatedReturnProbe
            }
            probe?.invoke(staged != null) // Isolated fake only; never called under dispatchLock.
            // Drain outside locks. RETURNED_NORMALLY still rejects duplicate entry
            // only when a selected one-shot continuation still owns this gate.
            staged?.invoke()
        } finally {
            synchronized(dispatchLock) {
                if (dispatchGates[child] === gate) dispatchGates.remove(child)
            }
        }
    }

    /** Submission can execute the action synchronously and subsequently throw. */
    inner class QueuedAction internal constructor(private val owner: Operation) {
        fun submit(enqueue: (() -> Unit) -> Unit, action: () -> Unit) {
            synchronized(owner.lock) {
                check(owner.accepted && !owner.handlerReturned && !owner.queuedUsed && !owner.broken)
                owner.queuedUsed = true
            }
            try {
                enqueue {
                    val first = synchronized(owner.lock) {
                        if (owner.queuedClaimed || owner.broken) false
                        else { owner.queuedClaimed = true; true }
                    }
                    if (first) {
                        try { action() } catch (_: Throwable) { owner.breakUncertain() }
                        synchronized(owner.lock) { owner.queuedExecuted = true }
                        owner.finishIfReady()
                    }
                }
                synchronized(owner.lock) { owner.queuedReturned = true }
                owner.finishIfReady()
            } catch (_: Throwable) { owner.breakUncertain() }
        }
    }

    /** Facts are monotonic; callback and handler may finish before lexical submission returns. */
    abstract inner class Operation internal constructor(
        protected val handler: (Outcome, QueuedAction) -> Unit,
        protected val dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit,
        protected val ownedStep: AppWideFactoryAdmission.WorkStep,
    ) {
        internal val lock = Any()
        internal var submission = Submission.NOT_STARTED
        internal var accepted = false
        internal var handlerReturned = false
        internal var queuedUsed = false
        internal var queuedClaimed = false
        internal var queuedReturned = false
        internal var queuedExecuted = false
        internal var broken = false
        private var finalizing = false
        private val queue = QueuedAction(this)
        private var selected: Outcome? = null

        fun isBroken() = synchronized(lock) { broken }

        fun breakUncertain(submissionThrew: Boolean = false) {
            val first = synchronized(lock) {
                if (broken || finalizing) false else {
                    broken = true
                    if (submissionThrew) submission = Submission.THREW
                    true
                }
            }
            if (first) markUncertain()
        }

        protected abstract fun claim(): Boolean
        protected abstract fun markUncertain()
        protected abstract fun transfer(children: List<AppWideFactoryAdmission.StepStage>): List<AppWideFactoryAdmission.WorkStep>?
        protected abstract fun childStages(outcome: Outcome): List<AppWideFactoryAdmission.StepStage>

        val ingress = ResponseSink { reducer ->
            val won = synchronized(lock) {
                if (accepted || broken || submission == Submission.NOT_STARTED || finalizing) false
                else { accepted = true; true }
            }
            if (!won) false
            else if (!claim()) { breakUncertain(); false }
            else {
                try {
                    val outcome = reducer()
                    if (outcome == Outcome.MALFORMED_NULL || outcome == Outcome.CONTRADICTORY) {
                        breakUncertain()
                    } else {
                        childStages(outcome) // fixed coordinator graph, checked before effects
                        handler(outcome, queue)
                        synchronized(lock) { selected = outcome; handlerReturned = true }
                        finishIfReady()
                    }
                } catch (_: Throwable) { breakUncertain() }
                true
            }
        }

        fun beginSubmission() {
            synchronized(lock) { check(submission == Submission.NOT_STARTED); submission = Submission.SUBMITTING }
        }

        fun normalReturn() {
            if (!recordNormalReturn()) { breakUncertain(); return }
            synchronized(lock) { if (!broken) submission = Submission.RETURNED_NORMALLY }
            finishIfReady()
        }

        protected open fun recordNormalReturn(): Boolean = true

        fun finishIfReady() {
            val outcome = synchronized(lock) {
                if (broken || finalizing || submission != Submission.RETURNED_NORMALLY || !accepted ||
                    !handlerReturned || (queuedUsed && (!queuedReturned || !queuedExecuted))
                ) null else selected?.also { finalizing = true }
            } ?: return
            val children = try { transfer(childStages(outcome)) } catch (_: Throwable) { null }
            if (children == null) {
                synchronized(lock) { broken = true }
                markUncertain()
                return
            }
            // Coordinator inserts all children before removing the parent. External dispatch is unlocked.
            settledLineage(ownedStep, children, TerminalReason.ZERO_CHILD_SETTLED)
            for (child in children) dispatchChild(child, dispatch)
        }
    }

    inner class FactoryCall internal constructor(
        val call: AppWideFactoryAdmission.CallRecord,
        step: AppWideFactoryAdmission.WorkStep,
        handler: (Outcome, QueuedAction) -> Unit,
        dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit,
    ) : Operation(handler, dispatch, step) {
        override fun claim() = admission.claimTerminalCallback(call)
        override fun markUncertain() { admission.markUncertain(call) }
        override fun recordNormalReturn() = admission.recordInvocationReturn(call)
        override fun transfer(children: List<AppWideFactoryAdmission.StepStage>) = admission.finishCallback(call, children)
        override fun childStages(outcome: Outcome): List<AppWideFactoryAdmission.StepStage> = when (outcome) {
            Outcome.SUCCESS -> listOf(when (call.kind) {
                AppWideFactoryAdmission.StepStage.G4_FIRST_FACTORY -> AppWideFactoryAdmission.StepStage.G4_BASELINE_ROUTE
                AppWideFactoryAdmission.StepStage.G4_SECOND_FACTORY -> AppWideFactoryAdmission.StepStage.G4_FINAL_DIAGNOSTIC
                AppWideFactoryAdmission.StepStage.ORDINARY_WORKER -> AppWideFactoryAdmission.StepStage.ORDINARY_ROUTE
                else -> error("Not a factory stage")
            })
            Outcome.ERROR_ONLY -> emptyList()
            Outcome.STALE -> if (call.kind == AppWideFactoryAdmission.StepStage.ORDINARY_WORKER) emptyList()
                else error("Stale bind belongs to ordinary factory")
            else -> error("Unsupported factory response")
        }
    }

    /** Commit and mark started directly before the lexical fake invocation. */
    fun factory(
        root: AppWideFactoryAdmission.LegacyRoot,
        step: AppWideFactoryAdmission.WorkStep,
        submit: (ResponseSink) -> Unit,
        handler: (Outcome, QueuedAction) -> Unit = { _, _ -> },
        dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit = {},
        onNoInvocationCleanup: NoInvocationCleanup = NoInvocationCleanup { },
    ): FactoryCall? {
        if (stageEntry(step) { factoryCore(root, step, submit, handler, dispatch, onNoInvocationCleanup) } != EntryDecision.UNGUARDED)
            return null // Exact entry is either staged or rejected; no invocation has escaped.
        return factoryCore(root, step, submit, handler, dispatch, onNoInvocationCleanup)
    }

    private fun factoryCore(
        root: AppWideFactoryAdmission.LegacyRoot,
        step: AppWideFactoryAdmission.WorkStep,
        submit: (ResponseSink) -> Unit,
        handler: (Outcome, QueuedAction) -> Unit,
        dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit,
        onNoInvocationCleanup: NoInvocationCleanup,
    ): FactoryCall? {
        if (!admission.claimStep(step)) return null
        return committedFactory(root, step, submit, handler, dispatch, onNoInvocationCleanup)
    }

    private fun committedFactory(
        root: AppWideFactoryAdmission.LegacyRoot,
        step: AppWideFactoryAdmission.WorkStep,
        submit: (ResponseSink) -> Unit,
        handler: (Outcome, QueuedAction) -> Unit,
        dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit,
        onNoInvocationCleanup: NoInvocationCleanup,
    ): FactoryCall? {
        val call = admission.commitLegacyEntry(root, step, step.stage)
        if (call == null) {
            if (admission.inspect().state == AppWideFactoryAdmission.State.LEGACY_ALLOWED) {
                // A mismatched root/protocol error is not evidence of a close refusal.
                admission.markUncertain(step)
            } else {
                // Keep the claimed step live until bounded, predeclared cleanup really completes.
                RefusedFactoryCleanup(step).run(onNoInvocationCleanup)
            }
            return null
        }
        val op = FactoryCall(call, step, handler, dispatch)
        op.beginSubmission()
        if (!admission.recordInvocationStarted(call)) { op.breakUncertain(); return op }
        try {
            submit(op.ingress) // No queue or user hook after the started marker.
            op.normalReturn()
        } catch (_: Throwable) { op.breakUncertain(submissionThrew = true) }
        return op
    }

    inner class AsyncStep internal constructor(
        val step: AppWideFactoryAdmission.WorkStep,
        handler: (Outcome, QueuedAction) -> Unit,
        dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit,
    ) : Operation(handler, dispatch, step) {
        override fun claim() = true // Exact step claimed before submission.
        override fun markUncertain() { admission.markUncertain(step) }
        override fun transfer(children: List<AppWideFactoryAdmission.StepStage>) = admission.finishStep(step, children)
        override fun childStages(outcome: Outcome): List<AppWideFactoryAdmission.StepStage> {
            val successor = when (step.stage) {
                AppWideFactoryAdmission.StepStage.G4_AROUND_SEARCH -> AppWideFactoryAdmission.StepStage.G4_FIRST_FACTORY
                AppWideFactoryAdmission.StepStage.G4_BASELINE_ROUTE -> AppWideFactoryAdmission.StepStage.G4_SECOND_FACTORY
                AppWideFactoryAdmission.StepStage.ORDINARY_ROUTE -> AppWideFactoryAdmission.StepStage.ORDINARY_GUIDANCE_EFFECT
                AppWideFactoryAdmission.StepStage.G4_FINAL_DIAGNOSTIC,
                AppWideFactoryAdmission.StepStage.ORDINARY_GUIDANCE_EFFECT -> null
                else -> error("Use worker or factory boundary for this stage")
            }
            return when (outcome) {
                Outcome.SUCCESS -> successor?.let(::listOf) ?: emptyList()
                Outcome.ERROR_ONLY -> if (step.stage == AppWideFactoryAdmission.StepStage.ORDINARY_ROUTE)
                    listOf(AppWideFactoryAdmission.StepStage.ORDINARY_GUIDANCE_EFFECT) else emptyList()
                Outcome.EMPTY, Outcome.STALE -> emptyList()
                else -> error("Malformed/contradictory response")
            }
        }
    }

    fun asyncStep(
        step: AppWideFactoryAdmission.WorkStep,
        submit: (ResponseSink) -> Unit,
        handler: (Outcome, QueuedAction) -> Unit = { _, _ -> },
        dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit = {},
    ): AsyncStep? {
        if (stageEntry(step) { asyncStepCore(step, submit, handler, dispatch) } != EntryDecision.UNGUARDED)
            return null // A synchronous nested entry is drained after dispatch returns.
        return asyncStepCore(step, submit, handler, dispatch)
    }

    private fun asyncStepCore(
        step: AppWideFactoryAdmission.WorkStep,
        submit: (ResponseSink) -> Unit,
        handler: (Outcome, QueuedAction) -> Unit,
        dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit,
    ): AsyncStep? {
        if (!admission.claimStep(step)) return null
        val op = AsyncStep(step, handler, dispatch)
        op.beginSubmission()
        try { submit(op.ingress); op.normalReturn() } catch (_: Throwable) { op.breakUncertain(submissionThrew = true) }
        return op
    }

    /** Worker step is the ordinary factory stage: retain it until Thread.start-like return. */
    fun ordinaryWorker(
        root: AppWideFactoryAdmission.LegacyRoot,
        step: AppWideFactoryAdmission.WorkStep,
        start: (body: () -> Unit) -> Unit,
        factorySubmit: (ResponseSink) -> Unit,
        factoryHandler: (Outcome, QueuedAction) -> Unit = { _, _ -> },
        dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit = {},
        onNoInvocationCleanup: NoInvocationCleanup = NoInvocationCleanup { },
    ): Boolean {
        if (step.stage != AppWideFactoryAdmission.StepStage.ORDINARY_WORKER) return false
        if (stageEntry(step) { ordinaryWorkerCore(root, step, start, factorySubmit, factoryHandler, dispatch, onNoInvocationCleanup) } !=
            EntryDecision.UNGUARDED) return false
        return ordinaryWorkerCore(root, step, start, factorySubmit, factoryHandler, dispatch, onNoInvocationCleanup)
    }

    private fun ordinaryWorkerCore(
        root: AppWideFactoryAdmission.LegacyRoot,
        step: AppWideFactoryAdmission.WorkStep,
        start: (body: () -> Unit) -> Unit,
        factorySubmit: (ResponseSink) -> Unit,
        factoryHandler: (Outcome, QueuedAction) -> Unit,
        dispatch: (AppWideFactoryAdmission.WorkStep) -> Unit,
        onNoInvocationCleanup: NoInvocationCleanup,
    ): Boolean {
        if (step.stage != AppWideFactoryAdmission.StepStage.ORDINARY_WORKER || !admission.claimStep(step)) return false
        val lock = Any()
        var returned = false
        var entered = false
        var consumed = false
        fun attempt() {
            val ready = synchronized(lock) {
                if (returned && entered && !consumed) { consumed = true; true } else false
            }
            if (ready) committedFactory(root, step, factorySubmit, factoryHandler, dispatch, onNoInvocationCleanup)
        }
        try {
            start {
                val first = synchronized(lock) {
                    if (entered || consumed) false else { entered = true; true }
                }
                if (first) attempt()
            }
            synchronized(lock) { returned = true }
            attempt()
        } catch (_: Throwable) {
            val shouldMark = synchronized(lock) {
                if (returned || consumed) false else { consumed = true; true }
            }
            if (shouldMark) admission.markUncertain(step)
        }
        return true
    }

    /** Only a registered, unclaimed step proven never submitted may be retired. */
    fun retireUnsubmitted(step: AppWideFactoryAdmission.WorkStep): Boolean {
        if (synchronized(dispatchLock) { dispatchGates.containsKey(step) }) return false
        return admission.retireUnsubmitted(step)
    }
}
