package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.AppWideFactoryAdmission as Admission
import com.rainbowphone89.asra.action.LegacyTerminalSettlementAdapter as Adapter
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

class LegacyTerminalSettlementAdapterTest {
    private fun g4(a: Admission): Pair<Admission.LegacyRoot, Admission.WorkStep> {
        val root = a.beginLegacyRoot(Admission.RootKind.G4_CHAIN)!!
        return root to a.registerInitialStep(root, Admission.StepStage.G4_AROUND_SEARCH)!!
    }

    private fun first(a: Admission): Pair<Admission.LegacyRoot, Admission.WorkStep> {
        val (root, search) = g4(a)
        assertTrue(a.claimStep(search))
        val factory = a.finishStep(search, listOf(Admission.StepStage.G4_FIRST_FACTORY))!!.single()
        return root to factory
    }

    private fun ordinary(a: Admission): Pair<Admission.LegacyRoot, Admission.WorkStep> {
        val root = a.beginLegacyRoot(Admission.RootKind.ORDINARY_LAUNCH)!!
        return root to a.registerInitialStep(root, Admission.StepStage.ORDINARY_WORKER)!!
    }

    private fun noReservation(a: Admission): Admission.Exclusion {
        val exclusion = a.beginExclusion()!!
        assertNull(a.tryReserve(exclusion))
        return exclusion
    }

    @Test fun factoryNormalReturnDoesNotSettleWithoutCallback() {
        val a = Admission.isolatedTest(); val (root, step) = first(a)
        Adapter(a).factory(root, step, submit = { })
        assertEquals(1, a.inspect().calls)
        val ex = noReservation(a)
        repeat(3) { assertNull(a.tryReserve(ex)) }
    }

    @Test fun factorySynchronousCallbackTransfersOnlyAfterNormalReturn() {
        val a = Admission.isolatedTest(); val (root, step) = first(a)
        val adapter = Adapter(a); val count = AtomicInteger()
        adapter.factory(root, step, submit = { sink ->
            assertTrue(sink.accept { Adapter.Outcome.SUCCESS })
            assertEquals(1, a.inspect().calls)
            assertEquals(0, a.inspect().steps)
            assertEquals(0, count.get())
        }, dispatch = { count.incrementAndGet() })
        assertEquals(0, a.inspect().calls)
        assertEquals(1, a.inspect().steps)
        assertEquals(1, count.get())
    }

    @Test fun callbackThenFactoryThrowKeepsOriginalCallUncertainAndChildUndispatched() {
        val a = Admission.isolatedTest(); val (root, step) = first(a)
        val count = AtomicInteger(); val sinkRef = AtomicReference<Adapter.ResponseSink>()
        Adapter(a).factory(root, step, submit = { sink ->
            sinkRef.set(sink)
            assertTrue(sink.accept { Adapter.Outcome.SUCCESS })
            throw IllegalStateException("fake callback then throw")
        }, dispatch = { count.incrementAndGet() })
        assertEquals(1, a.inspect().uncertain)
        assertEquals(1, a.inspect().calls)
        assertEquals(0, count.get())
        assertFalse(sinkRef.get().accept { count.incrementAndGet(); Adapter.Outcome.SUCCESS })
        assertEquals(0, count.get())
        noReservation(a)
    }

    @Test fun factoryThrowsBeforeCallbackAndLateCallbackIsInert() {
        val a = Admission.isolatedTest(); val (root, step) = first(a)
        val callback = AtomicReference<Adapter.ResponseSink>(); val reducers = AtomicInteger()
        Adapter(a).factory(root, step, submit = { sink ->
            callback.set(sink); throw IllegalStateException("fake pre-callback throw")
        })
        assertFalse(callback.get().accept { reducers.incrementAndGet(); Adapter.Outcome.SUCCESS })
        assertEquals(0, reducers.get())
        assertEquals(1, a.inspect().uncertain)
        noReservation(a)
    }

    @Test fun factoryHandlerThrowDoesNotTransferAndDuplicateIsInert() {
        val a = Admission.isolatedTest(); val (root, step) = first(a)
        val effects = AtomicInteger(); val children = AtomicInteger()
        Adapter(a).factory(root, step, submit = { sink ->
            assertTrue(sink.accept { Adapter.Outcome.SUCCESS })
            assertFalse(sink.accept { effects.incrementAndGet(); Adapter.Outcome.SUCCESS })
        }, handler = { _, _ -> throw IllegalStateException("fake handler") }, dispatch = { children.incrementAndGet() })
        assertEquals(0, effects.get()); assertEquals(0, children.get())
        assertEquals(1, a.inspect().uncertain)
        noReservation(a)
    }

    @Test fun acceptedReducerThrowIsUncertainBeforeAnyHandlerOrChild() {
        val a = Admission.isolatedTest(); val (root, step) = first(a)
        val effects = AtomicInteger(); val children = AtomicInteger(); val callback = AtomicReference<Adapter.ResponseSink>()
        Adapter(a).factory(root, step, submit = { callback.set(it); assertTrue(it.accept {
            throw IllegalStateException("fake getter failed")
        }) }, handler = { _, _ -> effects.incrementAndGet() }, dispatch = { children.incrementAndGet() })
        assertFalse(callback.get().accept { effects.incrementAndGet(); Adapter.Outcome.SUCCESS })
        assertEquals(0, effects.get()); assertEquals(0, children.get())
        assertEquals(1, a.inspect().uncertain); noReservation(a)

        val b = Admission.isolatedTest(); val (_, search) = g4(b)
        Adapter(b).asyncStep(search, submit = { it.accept { throw IllegalArgumentException("fake search getter") } })
        assertEquals(1, b.inspect().uncertain); noReservation(b)
    }

    @Test fun malformedAndContradictoryFactoryResponsesReallyBlock() {
        for (bad in listOf(Adapter.Outcome.MALFORMED_NULL, Adapter.Outcome.CONTRADICTORY)) {
            val a = Admission.isolatedTest(); val (root, step) = first(a)
            val effects = AtomicInteger()
            Adapter(a).factory(root, step, submit = { it.accept { bad } }, handler = { _, _ -> effects.incrementAndGet() })
            assertEquals(0, effects.get()); assertEquals(1, a.inspect().uncertain)
            noReservation(a)
        }
    }

    @Test fun factoryErrorOnlyAndDelayedCleanupSettleAfterRealQueuedAction() {
        val a = Admission.isolatedTest(); val (root, step) = first(a)
        val callback = AtomicReference<() -> Unit>(); val effects = AtomicInteger()
        Adapter(a).factory(root, step, submit = { it.accept { Adapter.Outcome.ERROR_ONLY } },
            handler = { _, queue -> queue.submit({ run -> callback.set(run) }, { effects.incrementAndGet() }) })
        assertEquals(1, a.inspect().calls)
        val ex = noReservation(a)
        assertNull(a.tryReserve(ex))
        callback.get().invoke()
        assertEquals(1, effects.get()); assertEquals(0, a.inspect().calls)
        assertTrue(a.finishRoot(root)); assertNotNull(a.tryReserve(ex))
        callback.get().invoke() // physically repeated queued delivery must be source-inert
        assertEquals(1, effects.get())
        assertEquals(Admission.State.QUIESCENT_RESERVED, a.inspect().state)
    }

    @Test fun queuedHandlerNeverExecutesAndCannotBeTimedOutOfTheLedger() {
        val a = Admission.isolatedTest(); val (root, step) = first(a)
        val queued = AtomicReference<() -> Unit>()
        Adapter(a).factory(root, step, submit = { it.accept { Adapter.Outcome.ERROR_ONLY } },
            handler = { _, queue -> queue.submit({ queued.set(it) }, {}) })
        assertNotNull(queued.get()); assertEquals(1, a.inspect().calls)
        val ex = noReservation(a)
        repeat(3) { assertNull(a.tryReserve(ex)) }
    }

    @Test fun nestedSynchronousActionThenEnqueueThrowMakesFactoryUncertain() {
        val a = Admission.isolatedTest(); val (root, step) = first(a)
        val effects = AtomicInteger()
        Adapter(a).factory(root, step, submit = { it.accept { Adapter.Outcome.ERROR_ONLY } },
            handler = { _, queue -> queue.submit({ run -> run(); throw IllegalStateException("queue threw") },
                { effects.incrementAndGet() }) })
        assertEquals(1, effects.get()); assertEquals(1, a.inspect().uncertain)
        noReservation(a)
    }

    @Test fun asyncSearchCallbackBeforeReturnKeepsExactStepAndChildWaits() {
        val a = Admission.isolatedTest(); val (_, step) = g4(a)
        val childCount = AtomicInteger()
        Adapter(a).asyncStep(step, submit = { sink ->
            assertTrue(sink.accept { Adapter.Outcome.SUCCESS })
            assertEquals(1, a.inspect().steps)
            assertEquals(0, childCount.get())
        }, dispatch = { childCount.incrementAndGet() })
        assertEquals(1, a.inspect().steps)
        assertEquals(1, childCount.get())
    }

    @Test fun asyncSearchCallbackThenThrowKeepsParentUncertain() {
        val a = Admission.isolatedTest(); val (_, step) = g4(a)
        val childCount = AtomicInteger()
        Adapter(a).asyncStep(step, submit = { sink ->
            sink.accept { Adapter.Outcome.SUCCESS }; throw IllegalStateException("search submit threw")
        }, dispatch = { childCount.incrementAndGet() })
        assertEquals(0, childCount.get()); assertEquals(1, a.inspect().uncertain)
        noReservation(a)
    }

    @Test fun childDispatchFailureIsAttributedToAlreadyRegisteredChild() {
        val a = Admission.isolatedTest(); val (_, step) = g4(a)
        Adapter(a).asyncStep(step, submit = { it.accept { Adapter.Outcome.SUCCESS } },
            dispatch = { assertEquals(1, a.inspect().steps); throw IllegalStateException("child submission") })
        assertEquals(1, a.inspect().steps); assertEquals(1, a.inspect().uncertain)
        noReservation(a)
    }

    @Test fun asyncBaselineRouteCannotDispatchSecondFactoryAfterSubmitThrow() {
        val a = Admission.isolatedTest(); val (root, factory) = first(a)
        val route = a.run {
            assertTrue(claimStep(factory))
            val call = commitLegacyEntry(root, factory, factory.stage)!!
            assertTrue(recordInvocationStarted(call))
            assertTrue(recordInvocationReturn(call))
            assertTrue(claimTerminalCallback(call))
            finishCallback(call, listOf(Admission.StepStage.G4_BASELINE_ROUTE))!!.single()
        }
        val second = AtomicInteger()
        Adapter(a).asyncStep(route, submit = { it.accept { Adapter.Outcome.SUCCESS }; throw IllegalStateException("route throw") },
            dispatch = { second.incrementAndGet() })
        assertEquals(0, second.get()); assertEquals(1, a.inspect().uncertain)
        noReservation(a)
    }

    @Test fun asyncThrowBeforeCallbackAndNoCallbackRemainBlocking() {
        val a = Admission.isolatedTest(); val (_, step) = g4(a)
        val sink = AtomicReference<Adapter.ResponseSink>(); val reducers = AtomicInteger()
        Adapter(a).asyncStep(step, submit = { sink.set(it); throw IllegalStateException("submit") })
        assertFalse(sink.get().accept { reducers.incrementAndGet(); Adapter.Outcome.SUCCESS })
        assertEquals(0, reducers.get()); assertEquals(1, a.inspect().uncertain)
        noReservation(a)
        val b = Admission.isolatedTest(); val (_, other) = g4(b)
        Adapter(b).asyncStep(other, submit = { })
        assertEquals(1, b.inspect().steps)
        val ex = noReservation(b); repeat(2) { assertNull(b.tryReserve(ex)) }
    }

    @Test fun asyncHandlerThrowAndMalformedResponsesBlock() {
        for (result in listOf(Adapter.Outcome.SUCCESS, Adapter.Outcome.MALFORMED_NULL, Adapter.Outcome.CONTRADICTORY)) {
            val a = Admission.isolatedTest(); val (_, step) = g4(a)
            Adapter(a).asyncStep(step, submit = { it.accept { result } },
                handler = { _, _ -> throw IllegalStateException("handler") })
            assertEquals(1, a.inspect().uncertain)
            noReservation(a)
        }
    }

    @Test fun trackedFinalDiagnosticWaitsForCallbackAndUiAction() {
        val a = Admission.isolatedTest(); val (root, first) = first(a)
        assertTrue(a.claimStep(first))
        val call = a.commitLegacyEntry(root, first, first.stage)!!
        assertTrue(a.recordInvocationStarted(call)); assertTrue(a.recordInvocationReturn(call))
        assertTrue(a.claimTerminalCallback(call))
        val baseline = a.finishCallback(call, listOf(Admission.StepStage.G4_BASELINE_ROUTE))!!.single()
        assertTrue(a.claimStep(baseline))
        val second = a.finishStep(baseline, listOf(Admission.StepStage.G4_SECOND_FACTORY))!!.single()
        val final = AtomicReference<Admission.WorkStep>()
        Adapter(a).factory(root, second, submit = { it.accept { Adapter.Outcome.SUCCESS } }, dispatch = { final.set(it) })
        val queued = AtomicReference<() -> Unit>(); val responses = AtomicReference<Adapter.ResponseSink>()
        Adapter(a).asyncStep(final.get(), submit = { responses.set(it) },
            handler = { _, queue -> queue.submit({ run -> queued.set(run) }, {}) })
        val ex = noReservation(a)
        assertNull(a.tryReserve(ex))
        responses.get().accept { Adapter.Outcome.SUCCESS }
        assertNull(a.tryReserve(ex))
        queued.get().invoke()
        assertTrue(a.finishRoot(root)); assertNotNull(a.tryReserve(ex))
    }

    @Test fun ordinaryWorkerCannotEnterFactoryBeforeStartReturns() {
        val a = Admission.isolatedTest(); val (root, step) = ordinary(a)
        val factory = AtomicInteger()
        Adapter(a).ordinaryWorker(root, step,
            start = { body -> body(); assertEquals(0, factory.get()); assertEquals(1, a.inspect().steps) },
            factorySubmit = { factory.incrementAndGet(); it.accept { Adapter.Outcome.ERROR_ONLY } })
        assertEquals(1, factory.get()); assertEquals(0, a.inspect().calls)
        assertTrue(a.finishRoot(root))
    }

    @Test fun ordinaryWorkerBodyThenStartThrowIsUncertainAndNeverEntersFactory() {
        val a = Admission.isolatedTest(); val (root, step) = ordinary(a)
        val factory = AtomicInteger(); val bodyRef = AtomicReference<() -> Unit>()
        Adapter(a).ordinaryWorker(root, step,
            start = { body -> bodyRef.set(body); body(); throw IllegalStateException("Thread.start") },
            factorySubmit = { factory.incrementAndGet() })
        bodyRef.get().invoke()
        assertEquals(0, factory.get()); assertEquals(1, a.inspect().uncertain)
        noReservation(a)
    }

    @Test fun ordinaryStaleBindDoesNotDropHandlerAuthorityPrematurely() {
        val a = Admission.isolatedTest(); val (root, worker) = ordinary(a)
        val cleanup = AtomicInteger(); val callback = AtomicReference<() -> Unit>()
        Adapter(a).ordinaryWorker(root, worker, start = { it() }, factorySubmit = { sink ->
            sink.accept { Adapter.Outcome.STALE }
        }, factoryHandler = { _, queue -> queue.submit({ run -> callback.set(run) }, { cleanup.incrementAndGet() }) })
        assertEquals(1, a.inspect().calls)
        callback.get().invoke()
        assertEquals(1, cleanup.get()); assertEquals(0, a.inspect().calls)
        assertTrue(a.finishRoot(root))
    }

    @Test fun ordinaryRouteFailureTransfersCleanupEffectBeforeDispatch() {
        val a = Admission.isolatedTest(); val (root, worker) = ordinary(a)
        val route = AtomicReference<Admission.WorkStep>()
        Adapter(a).ordinaryWorker(root, worker, start = { it() }, factorySubmit = { it.accept { Adapter.Outcome.SUCCESS } },
            dispatch = { route.set(it) })
        val effect = AtomicReference<Admission.WorkStep>()
        Adapter(a).asyncStep(route.get(), submit = { it.accept { Adapter.Outcome.ERROR_ONLY } },
            dispatch = { assertEquals(1, a.inspect().steps); effect.set(it) })
        assertEquals(Admission.StepStage.ORDINARY_GUIDANCE_EFFECT, effect.get().stage)
        val cleanup = AtomicInteger()
        Adapter(a).asyncStep(effect.get(), submit = { it.accept { Adapter.Outcome.STALE } },
            handler = { _, _ -> cleanup.incrementAndGet() })
        assertEquals(1, cleanup.get()); assertTrue(a.finishRoot(root))
    }

    @Test fun ordinaryErrorOnlyFactoryCleanupIsNotTextOnly() {
        val a = Admission.isolatedTest(); val (root, worker) = ordinary(a)
        val queued = AtomicReference<() -> Unit>(); val invalidations = AtomicInteger()
        Adapter(a).ordinaryWorker(root, worker, start = { it() },
            factorySubmit = { it.accept { Adapter.Outcome.ERROR_ONLY } },
            factoryHandler = { _, action -> action.submit({ run -> queued.set(run) }, { invalidations.incrementAndGet() }) })
        assertEquals(1, a.inspect().calls); assertEquals(0, invalidations.get())
        queued.get().invoke()
        assertEquals(1, invalidations.get()); assertTrue(a.finishRoot(root))
    }

    @Test fun guidanceEffectAmbiguousThrowIsSticky() {
        val a = Admission.isolatedTest(); val (root, worker) = ordinary(a)
        val route = AtomicReference<Admission.WorkStep>()
        Adapter(a).ordinaryWorker(root, worker, start = { it() }, factorySubmit = { it.accept { Adapter.Outcome.SUCCESS } }, dispatch = { route.set(it) })
        val effect = AtomicReference<Admission.WorkStep>()
        Adapter(a).asyncStep(route.get(), submit = { it.accept { Adapter.Outcome.SUCCESS } }, dispatch = { effect.set(it) })
        Adapter(a).asyncStep(effect.get(), submit = { it.accept { Adapter.Outcome.SUCCESS } },
            handler = { _, queue -> queue.submit({ run -> run() }, { throw IllegalStateException("guidance invocation") }) })
        assertEquals(1, a.inspect().uncertain); noReservation(a)
    }

    @Test fun concurrentFirstIngressHasExactlyOneReducerAndChild() {
        val a = Admission.isolatedTest(); val (_, step) = g4(a)
        val callback = AtomicReference<Adapter.ResponseSink>()
        val reducers = AtomicInteger(); val effects = AtomicInteger(); val children = AtomicInteger()
        Adapter(a).asyncStep(step, submit = { callback.set(it) }, handler = { _, _ -> effects.incrementAndGet() },
            dispatch = { children.incrementAndGet() })
        val start = CountDownLatch(1); val done = CountDownLatch(2); val wins = AtomicInteger()
        repeat(2) {
            Thread {
                start.await()
                if (callback.get().accept { reducers.incrementAndGet(); Adapter.Outcome.SUCCESS }) wins.incrementAndGet()
                done.countDown()
            }.start()
        }
        start.countDown(); assertTrue(done.await(10, TimeUnit.SECONDS))
        assertEquals(1, wins.get()); assertEquals(1, reducers.get()); assertEquals(1, effects.get())
        assertEquals(1, children.get()); assertEquals(1, a.inspect().steps)
    }

    @Test fun returnResponseRaceFinalizesOnlyOnce() {
        val a = Admission.isolatedTest(); val (_, step) = g4(a)
        val callback = AtomicReference<Adapter.ResponseSink>(); val start = CountDownLatch(1)
        val delivered = CountDownLatch(1); val release = CountDownLatch(1); val done = CountDownLatch(1)
        val children = AtomicInteger()
        val thread = Thread {
            Adapter(a).asyncStep(step, submit = { callback.set(it); start.countDown(); release.await() },
                dispatch = { children.incrementAndGet() }); done.countDown()
        }
        thread.start(); assertTrue(start.await(10, TimeUnit.SECONDS))
        val responder = Thread { callback.get().accept { Adapter.Outcome.SUCCESS }; delivered.countDown() }
        responder.start(); release.countDown()
        assertTrue(delivered.await(10, TimeUnit.SECONDS)); assertTrue(done.await(10, TimeUnit.SECONDS))
        assertEquals(1, children.get()); assertEquals(1, a.inspect().steps)
    }

    @Test fun lateDuplicateAfterReservationCannotCreateAuthorityOrEffects() {
        val a = Admission.isolatedTest(); val (root, step) = g4(a)
        val callback = AtomicReference<Adapter.ResponseSink>(); val effects = AtomicInteger()
        Adapter(a).asyncStep(step, submit = { callback.set(it); it.accept { Adapter.Outcome.ERROR_ONLY } },
            handler = { _, _ -> effects.incrementAndGet() })
        assertTrue(a.finishRoot(root))
        val ex = a.beginExclusion()!!; assertNotNull(a.tryReserve(ex))
        assertFalse(callback.get().accept { effects.incrementAndGet(); Adapter.Outcome.SUCCESS })
        assertEquals(1, effects.get()); assertEquals(Admission.State.QUIESCENT_RESERVED, a.inspect().state)
    }

    @Test fun reservationHasNoAdapterConversionOrInvokeCapability() {
        val a = Admission.isolatedTest(); val (root, step) = g4(a); val adapter = Adapter(a)
        val invocations = AtomicInteger(); val effects = AtomicInteger()
        adapter.asyncStep(step, submit = { invocations.incrementAndGet(); it.accept { Adapter.Outcome.ERROR_ONLY } },
            handler = { _, _ -> effects.incrementAndGet() })
        assertTrue(a.finishRoot(root))
        val exclusion = a.beginExclusion()!!; val reservation = a.tryReserve(exclusion)!!
        assertEquals(1, invocations.get()); assertEquals(1, effects.get())
        val methods = Adapter::class.java.declaredMethods.map { it.name + it.parameterTypes.joinToString() }
        assertTrue(methods.none { it.contains("QuiescentExperimentReservation") || it.contains("BOnly") || it.contains("KNSDK") })
        assertTrue(Adapter::class.java.declaredFields.none {
            it.type.name.contains("BOnly") || it.type.name.contains("KNSDK") || it.type.name.contains("Readiness")
        })
        assertEquals(1, invocations.get()); assertEquals(1, effects.get())
        assertEquals(Admission.State.QUIESCENT_RESERVED, a.inspect().state)
        assertTrue(a.invalidateReservation(reservation, Admission.InvalidationReason.EXPERIMENT_FINISHED))
    }

    @Test fun exactTokenIsolationAndProvenUnsubmittedStep() {
        val a = Admission.isolatedTest(); val b = Admission.isolatedTest()
        val (root, step) = first(a); val other = Adapter(b)
        assertNull(other.factory(root, step, submit = { fail("foreign invocation") }))
        assertEquals(1, a.inspect().steps); assertEquals(0, b.inspect().calls)
        assertTrue(Adapter(a).retireUnsubmitted(step))
        assertTrue(a.finishRoot(root))
        val (_, claimed) = g4(b)
        Adapter(b).asyncStep(claimed, submit = { })
        assertFalse(Adapter(b).retireUnsubmitted(claimed))
    }

    @Test fun closeRefusesFactoryBeforeInvocationAndClaimedStepHasNoSuccessor() {
        val a = Admission.isolatedTest(); val (root, step) = first(a)
        val ex = a.beginExclusion()!!; val calls = AtomicInteger()
        assertNull(Adapter(a).factory(root, step, submit = { calls.incrementAndGet() }))
        assertEquals(0, calls.get()); assertTrue(a.finishRoot(root)); assertNotNull(a.tryReserve(ex))
    }

    @Test fun synchronousSettledChildThenOuterDispatchThrowKeepsExactChildUncertain() {
        val a = Admission.isolatedTest(); val (root, search) = g4(a); val adapter = Adapter(a)
        val response = AtomicReference<Adapter.ResponseSink>()
        val childSubmissions = AtomicInteger(); val childEffects = AtomicInteger(); val dispatches = AtomicInteger()
        val staged = AtomicInteger()
        adapter.asyncStep(search, submit = { sink ->
            response.set(sink)
            assertTrue(sink.accept { Adapter.Outcome.SUCCESS })
        }, dispatch = { child ->
            dispatches.incrementAndGet()
            assertNull(adapter.factory(root, child, submit = { sink ->
                childSubmissions.incrementAndGet()
                sink.accept { Adapter.Outcome.ERROR_ONLY }
            }, handler = { _, _ -> childEffects.incrementAndGet() }))
            assertEquals(0, childSubmissions.get())
            assertEquals(1, a.inspect().steps)
            assertFalse(adapter.retireUnsubmitted(child))
            staged.incrementAndGet()
            throw IllegalStateException("dispatch failed after synchronous child handoff")
        })
        assertEquals(1, dispatches.get()); assertEquals(1, staged.get())
        assertEquals(0, childSubmissions.get()); assertEquals(0, childEffects.get())
        assertEquals(1, a.inspect().steps); assertEquals(1, a.inspect().uncertain)
        assertFalse(a.finishRoot(root))
        val ex = noReservation(a)
        assertNull(a.tryReserve(ex))
        assertFalse(response.get().accept { childEffects.incrementAndGet(); Adapter.Outcome.SUCCESS })
        assertEquals(0, childEffects.get()); assertEquals(1, dispatches.get())
    }

    @Test fun synchronousChildTransferOnwardThenOuterThrowCannotConsumeUncertaintyTarget() {
        val a = Admission.isolatedTest(); val (root, search) = g4(a); val adapter = Adapter(a)
        val childSubmissions = AtomicInteger(); val descendants = AtomicInteger(); val staged = AtomicInteger()
        // G4_FIRST_FACTORY SUCCESS would transfer G4_BASELINE_ROUTE. Its
        // reentrant entry cannot consume the uncertainty target before return.
        adapter.asyncStep(search, submit = { it.accept { Adapter.Outcome.SUCCESS } },
            dispatch = { child ->
                assertNull(adapter.factory(root, child, submit = { sink ->
                    childSubmissions.incrementAndGet()
                    sink.accept { Adapter.Outcome.SUCCESS }
                }, dispatch = { descendants.incrementAndGet() }))
                assertEquals(0, childSubmissions.get())
                assertEquals(0, descendants.get())
                staged.incrementAndGet()
                throw IllegalStateException("would have thrown after descendant transfer")
            })
        assertEquals(1, staged.get())
        assertEquals(0, childSubmissions.get()); assertEquals(0, descendants.get())
        assertEquals(1, a.inspect().uncertain); assertFalse(a.finishRoot(root))
        val ex = noReservation(a); assertNull(a.tryReserve(ex))
    }

    @Test fun normalSynchronousFactoryChildDispatchDrainsOnceAndFinalDiagnosticSettles() {
        val a = Admission.isolatedTest(); val (root, firstStep) = first(a); val adapter = Adapter(a)
        val firstCalls = AtomicInteger(); val secondCalls = AtomicInteger(); val finalCalls = AtomicInteger()
        val route = AtomicReference<Admission.WorkStep>()
        adapter.factory(root, firstStep, submit = { firstCalls.incrementAndGet(); it.accept { Adapter.Outcome.SUCCESS } },
            dispatch = { route.set(it) })
        adapter.asyncStep(route.get(), submit = { it.accept { Adapter.Outcome.SUCCESS } }, dispatch = { second ->
            assertNull(adapter.factory(root, second, submit = { sink ->
                secondCalls.incrementAndGet(); sink.accept { Adapter.Outcome.SUCCESS }
            }, dispatch = { final ->
                assertNull(adapter.asyncStep(final, submit = { sink ->
                    finalCalls.incrementAndGet(); sink.accept { Adapter.Outcome.SUCCESS }
                }))
                assertEquals(0, finalCalls.get())
            }))
            assertEquals(0, secondCalls.get())
        })
        assertEquals(1, firstCalls.get()); assertEquals(1, secondCalls.get()); assertEquals(1, finalCalls.get())
        assertEquals(0, a.inspect().steps); assertEquals(0, a.inspect().calls)
        assertEquals(0, a.inspect().uncertain)
        assertTrue(a.finishRoot(root))
        val ex = a.beginExclusion()!!; assertNotNull(a.tryReserve(ex))
    }

    @Test fun normalDispatchReturnLeavesDelayedChildCallbackIndependentlyOutstanding() {
        val a = Admission.isolatedTest(); val (root, step) = g4(a); val adapter = Adapter(a)
        val child = AtomicReference<Admission.WorkStep>(); val response = AtomicReference<Adapter.ResponseSink>()
        adapter.asyncStep(step, submit = { it.accept { Adapter.Outcome.SUCCESS } }, dispatch = { child.set(it) })
        assertNotNull(child.get())
        adapter.factory(root, child.get(), submit = { response.set(it) })
        val ex = noReservation(a)
        assertEquals(1, a.inspect().calls); assertNull(a.tryReserve(ex))
        assertTrue(response.get().accept { Adapter.Outcome.ERROR_ONLY })
        assertFalse(response.get().accept { Adapter.Outcome.SUCCESS })
        assertEquals(0, a.inspect().uncertain); assertEquals(0, a.inspect().calls)
        assertTrue(a.finishRoot(root)); assertNotNull(a.tryReserve(ex))
    }

    @Test fun throwBeforeChildEntryMarksAlreadyRegisteredExactStepUncertain() {
        val a = Admission.isolatedTest(); val (root, step) = g4(a)
        Adapter(a).asyncStep(step, submit = { it.accept { Adapter.Outcome.SUCCESS } },
            dispatch = { throw IllegalStateException("before entry") })
        assertEquals(1, a.inspect().steps); assertEquals(1, a.inspect().uncertain)
        assertFalse(a.finishRoot(root)); noReservation(a)
    }

    @Test fun closeWhileDispatchingPreservesBothReturnAndThrowObligations() {
        for (throwAfterClose in listOf(false, true)) {
            val a = Admission.isolatedTest(); val (root, search) = g4(a); val adapter = Adapter(a)
            val inDispatch = CountDownLatch(1); val release = CountDownLatch(1)
            val finished = CountDownLatch(1); val calls = AtomicInteger()
            val thread = Thread {
                adapter.asyncStep(search, submit = { it.accept { Adapter.Outcome.SUCCESS } },
                    dispatch = { child ->
                        assertNull(adapter.factory(root, child, submit = { calls.incrementAndGet() }))
                        inDispatch.countDown()
                        release.await()
                        if (throwAfterClose) throw IllegalStateException("close during dispatch")
                    })
                finished.countDown()
            }
            thread.start()
            assertTrue(inDispatch.await(10, TimeUnit.SECONDS))
            val ex = noReservation(a)
            release.countDown(); assertTrue(finished.await(10, TimeUnit.SECONDS))
            assertEquals(0, calls.get())
            if (throwAfterClose) {
                assertEquals(1, a.inspect().uncertain)
                assertFalse(a.finishRoot(root)); assertNull(a.tryReserve(ex))
            } else {
                assertEquals(0, a.inspect().uncertain); assertEquals(0, a.inspect().steps)
                assertTrue(a.finishRoot(root)); assertNotNull(a.tryReserve(ex))
            }
        }
    }

    @Test fun reentrantDuplicateChildEntryStagesOnlyOneContinuation() {
        val a = Admission.isolatedTest(); val (root, step) = g4(a); val adapter = Adapter(a)
        val submissions = AtomicInteger(); val effects = AtomicInteger()
        adapter.asyncStep(step, submit = { it.accept { Adapter.Outcome.SUCCESS } }, dispatch = { child ->
            repeat(3) {
                assertNull(adapter.factory(root, child, submit = { sink ->
                    submissions.incrementAndGet(); sink.accept { Adapter.Outcome.ERROR_ONLY }
                }, handler = { _, _ -> effects.incrementAndGet() }))
            }
            assertEquals(0, submissions.get()); assertEquals(1, a.inspect().steps)
        })
        assertEquals(1, submissions.get()); assertEquals(1, effects.get())
        assertEquals(0, a.inspect().uncertain)
        assertTrue(a.finishRoot(root))
        val ex = a.beginExclusion()!!; assertNotNull(a.tryReserve(ex))
    }

    @Test fun ordinaryGuidanceEffectSuccessWithQueuedActionCompletesNormally() {
        val a = Admission.isolatedTest(); val (root, worker) = ordinary(a); val adapter = Adapter(a)
        val route = AtomicReference<Admission.WorkStep>(); val effect = AtomicReference<Admission.WorkStep>()
        val actions = AtomicInteger(); val submissions = AtomicInteger()
        adapter.ordinaryWorker(root, worker, start = { it() },
            factorySubmit = { it.accept { Adapter.Outcome.SUCCESS } }, dispatch = { route.set(it) })
        adapter.asyncStep(route.get(), submit = { it.accept { Adapter.Outcome.SUCCESS } },
            dispatch = { effect.set(it) })
        adapter.asyncStep(effect.get(), submit = { sink ->
            submissions.incrementAndGet()
            assertTrue(sink.accept { Adapter.Outcome.SUCCESS })
        }, handler = { _, queue ->
            queue.submit({ run -> run() }, { actions.incrementAndGet() })
        })
        assertEquals(1, submissions.get()); assertEquals(1, actions.get())
        assertEquals(0, a.inspect().steps); assertEquals(0, a.inspect().uncertain)
        assertTrue(a.finishRoot(root))
        val ex = a.beginExclusion()!!; assertNotNull(a.tryReserve(ex))
    }

    @Test fun returnedEmptyGatePreservesFirstDelayedFactoryAndRejectsDuplicate() {
        val a = Admission.isolatedTest(); val (root, search) = g4(a); val adapter = Adapter(a)
        val child = AtomicReference<Admission.WorkStep>()
        val published = CountDownLatch(1); val release = CountDownLatch(1); val done = CountDownLatch(1)
        val calls = AtomicInteger(); val effects = AtomicInteger(); val duplicates = AtomicInteger()
        adapter.installIsolatedReturnProbeForTest { selected ->
            if (!selected) { published.countDown(); release.await() }
        }
        val parent = Thread {
            try {
                adapter.asyncStep(search, submit = { it.accept { Adapter.Outcome.SUCCESS } },
                    dispatch = { child.set(it) })
            } finally { done.countDown() }
        }
        parent.isDaemon = true; parent.start()
        try {
            assertTrue(published.await(10, TimeUnit.SECONDS))
            assertNotNull(child.get())
            assertNotNull(adapter.factory(root, child.get(), submit = { sink ->
                calls.incrementAndGet(); sink.accept { Adapter.Outcome.ERROR_ONLY }
            }, handler = { _, _ -> effects.incrementAndGet() }))
            assertNull(adapter.factory(root, child.get(), submit = { duplicates.incrementAndGet() }))
        } finally { release.countDown() }
        assertTrue(done.await(10, TimeUnit.SECONDS))
        assertEquals(1, calls.get()); assertEquals(1, effects.get()); assertEquals(0, duplicates.get())
        assertEquals(0, a.inspect().steps); assertEquals(0, a.inspect().uncertain)
        assertTrue(a.finishRoot(root)); val ex = a.beginExclusion()!!
        assertNotNull(a.tryReserve(ex))
    }

    @Test fun returnedEmptyGatePreservesFirstDelayedAsyncChild() {
        val a = Admission.isolatedTest(); val (root, firstFactory) = first(a); val adapter = Adapter(a)
        val child = AtomicReference<Admission.WorkStep>()
        val published = CountDownLatch(1); val release = CountDownLatch(1); val done = CountDownLatch(1)
        val submissions = AtomicInteger(); val reducers = AtomicInteger(); val effects = AtomicInteger()
        adapter.installIsolatedReturnProbeForTest { selected ->
            if (!selected) { published.countDown(); release.await() }
        }
        val parent = Thread {
            try {
                adapter.factory(root, firstFactory, submit = { it.accept { Adapter.Outcome.SUCCESS } },
                    dispatch = { child.set(it) })
            } finally { done.countDown() }
        }
        parent.isDaemon = true; parent.start()
        try {
            assertTrue(published.await(10, TimeUnit.SECONDS))
            assertNotNull(adapter.asyncStep(child.get(), submit = { sink ->
                submissions.incrementAndGet()
                sink.accept { reducers.incrementAndGet(); Adapter.Outcome.ERROR_ONLY }
            }, handler = { _, _ -> effects.incrementAndGet() }))
        } finally { release.countDown() }
        assertTrue(done.await(10, TimeUnit.SECONDS))
        assertEquals(1, submissions.get()); assertEquals(1, reducers.get()); assertEquals(1, effects.get())
        assertEquals(0, a.inspect().steps); assertEquals(0, a.inspect().uncertain)
        assertTrue(a.finishRoot(root)); val ex = a.beginExclusion()!!
        assertNotNull(a.tryReserve(ex))
    }

    @Test fun alreadySelectedReturnedGateStillRejectsAnotherEntry() {
        val a = Admission.isolatedTest(); val (root, search) = g4(a); val adapter = Adapter(a)
        val child = AtomicReference<Admission.WorkStep>()
        val selected = CountDownLatch(1); val release = CountDownLatch(1); val done = CountDownLatch(1)
        val submissions = AtomicInteger(); val effects = AtomicInteger(); val duplicates = AtomicInteger()
        adapter.installIsolatedReturnProbeForTest { hasEntry ->
            if (hasEntry) { selected.countDown(); release.await() }
        }
        val parent = Thread {
            try {
                adapter.asyncStep(search, submit = { it.accept { Adapter.Outcome.SUCCESS } },
                    dispatch = { step ->
                        child.set(step)
                        assertNull(adapter.factory(root, step, submit = { sink ->
                            submissions.incrementAndGet(); sink.accept { Adapter.Outcome.ERROR_ONLY }
                        }, handler = { _, _ -> effects.incrementAndGet() }))
                        assertEquals(0, submissions.get())
                    })
            } finally { done.countDown() }
        }
        parent.isDaemon = true; parent.start()
        try {
            assertTrue(selected.await(10, TimeUnit.SECONDS))
            assertEquals(0, submissions.get())
            assertNull(adapter.factory(root, child.get(), submit = { duplicates.incrementAndGet() }))
        } finally { release.countDown() }
        assertTrue(done.await(10, TimeUnit.SECONDS))
        assertEquals(1, submissions.get()); assertEquals(1, effects.get()); assertEquals(0, duplicates.get())
        assertEquals(0, a.inspect().uncertain); assertTrue(a.finishRoot(root))
        val ex = a.beginExclusion()!!; assertNotNull(a.tryReserve(ex))
    }

    @Test fun returnedEmptyGateHandoffAndCloseHaveBothTruthfulOrders() {
        for (closeFirst in listOf(true, false)) {
            val a = Admission.isolatedTest(); val (root, search) = g4(a); val adapter = Adapter(a)
            val child = AtomicReference<Admission.WorkStep>()
            val callback = AtomicReference<Adapter.ResponseSink>()
            val published = CountDownLatch(1); val release = CountDownLatch(1); val done = CountDownLatch(1)
            val calls = AtomicInteger()
            adapter.installIsolatedReturnProbeForTest { hasEntry ->
                if (!hasEntry) { published.countDown(); release.await() }
            }
            val parent = Thread {
                try {
                    adapter.asyncStep(search, submit = { it.accept { Adapter.Outcome.SUCCESS } },
                        dispatch = { child.set(it) })
                } finally { done.countDown() }
            }
            parent.isDaemon = true; parent.start()
            try {
                assertTrue(published.await(10, TimeUnit.SECONDS))
                if (closeFirst) {
                    val ex = noReservation(a)
                    assertNull(adapter.factory(root, child.get(), submit = { calls.incrementAndGet() }))
                    assertEquals(0, calls.get()); assertEquals(0, a.inspect().steps)
                    release.countDown(); assertTrue(done.await(10, TimeUnit.SECONDS))
                    assertTrue(a.finishRoot(root)); assertNotNull(a.tryReserve(ex))
                } else {
                    assertNotNull(adapter.factory(root, child.get(), submit = { sink ->
                        calls.incrementAndGet(); callback.set(sink)
                    }))
                    assertEquals(1, calls.get()); assertEquals(1, a.inspect().calls)
                    val ex = noReservation(a)
                    assertTrue(callback.get().accept { Adapter.Outcome.ERROR_ONLY })
                    release.countDown(); assertTrue(done.await(10, TimeUnit.SECONDS))
                    assertTrue(a.finishRoot(root)); assertNotNull(a.tryReserve(ex))
                }
                assertEquals(0, a.inspect().uncertain)
            } finally { release.countDown() }
        }
    }

    @Test fun returnedEmptyFirstChildCanDispatchIndependentNestedDescendant() {
        val a = Admission.isolatedTest(); val (root, search) = g4(a); val adapter = Adapter(a)
        val child = AtomicReference<Admission.WorkStep>()
        val published = CountDownLatch(1); val release = CountDownLatch(1); val done = CountDownLatch(1)
        val firstCalls = AtomicInteger(); val routeCalls = AtomicInteger(); val descendantDispatch = AtomicInteger()
        adapter.installIsolatedReturnProbeForTest { hasEntry ->
            if (!hasEntry) { published.countDown(); release.await() }
        }
        val parent = Thread {
            try {
                adapter.asyncStep(search, submit = { it.accept { Adapter.Outcome.SUCCESS } },
                    dispatch = { child.set(it) })
            } finally { done.countDown() }
        }
        parent.isDaemon = true; parent.start()
        try {
            assertTrue(published.await(10, TimeUnit.SECONDS))
            assertNotNull(adapter.factory(root, child.get(), submit = { sink ->
                firstCalls.incrementAndGet(); sink.accept { Adapter.Outcome.SUCCESS }
            }, dispatch = { route ->
                descendantDispatch.incrementAndGet()
                assertNull(adapter.asyncStep(route, submit = { sink ->
                    routeCalls.incrementAndGet(); sink.accept { Adapter.Outcome.ERROR_ONLY }
                }))
                assertEquals(0, routeCalls.get())
            }))
        } finally { release.countDown() }
        assertTrue(done.await(10, TimeUnit.SECONDS))
        assertEquals(1, firstCalls.get()); assertEquals(1, descendantDispatch.get())
        assertEquals(1, routeCalls.get()); assertEquals(0, a.inspect().steps)
        assertEquals(0, a.inspect().uncertain); assertTrue(a.finishRoot(root))
        val ex = a.beginExclusion()!!; assertNotNull(a.tryReserve(ex))
    }
}
