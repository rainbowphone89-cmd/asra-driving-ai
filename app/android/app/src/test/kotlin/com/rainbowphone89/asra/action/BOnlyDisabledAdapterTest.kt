package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.KNCarFuel
import com.kakaomobility.knsdk.KNCarType
import com.kakaomobility.knsdk.KNCarUsage
import com.kakaomobility.knsdk.KNRouteAvoidOption
import com.kakaomobility.knsdk.KNRoutePriority
import com.kakaomobility.knsdk.common.objects.KNPOI
import com.kakaomobility.knsdk.common.objects.KNPOIDestinationType
import com.kakaomobility.knsdk.common.objects.KNPOILinkFilterType
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

/** Disabled fake port only: no real factory, SDK trip callback, route or V. */
class BOnlyDisabledAdapterTest {
    private fun <T> value(x: T) = ActiveGuidanceRead.value(x)
    private fun <T> nil() = ActiveGuidanceRead.sdkNull<T>()
    private fun goal() = ActiveGuidancePoiObservation(
        value(100), value(200), value("goal"), value("G"),
        value(KNPOILinkFilterType.values().first().toString()),
        value(KNPOIDestinationType.values().first().toString()),
        ActiveGuidanceTargetExtensionState.SDK_NULL,
    )
    private fun configuration() = ActiveGuidanceConfigurationObservation(
        value(ActiveGuidanceRouteConfigurationProjection(
            value(KNCarType.values().first().toString()),
            value(KNCarFuel.values().first().toString()), value(true),
            value(KNCarUsage.values().first().toString()),
            value(180), value(170), value(450), value(1600),
            nil(), nil(), nil(), nil(), nil(), value(true), value(false), value(7),
            nil(), nil(), nil(),
        )),
        value(false), value(KNRoutePriority.values().first().toString()),
        value(KNRouteAvoidOption.KNRouteAvoidOption_None.value),
    )

    private class Clock(var now: Long = 10, var epoch: String = "clock", var throws: Boolean = false) {
        fun sample(): PlanningBoundaryClockSample {
            if (throws) throw IllegalStateException("secret clock")
            return PlanningBoundaryClockSample(epoch, now)
        }
    }
    private inner class Fixture(
        val clock: Clock = Clock(),
        beforeReservationCasForTest: (() -> Unit)? = null,
    ) {
        val state = if (beforeReservationCasForTest == null) {
            ActiveGuidanceObservationState("d115", liveClock = clock::sample)
        } else {
            ActiveGuidanceObservationState.withPreReservationCasHookForTest(
                "d115", clock::sample, beforeReservationCasForTest,
            )
        }
        val trip = Any()
        val route = Any()
        val destination = goal()
        val location = ActiveGuidanceLocationObservation(
            true, true, true, value(10.25), value(20.75), true,
        )
        init {
            val generation = state.beginLaunch(
                destination, emptyList(),
                ActiveGuidanceRequestedRouteOptions(
                    KNRoutePriority.values().first().toString(),
                    KNRouteAvoidOption.KNRouteAvoidOption_None.value,
                ),
            )
            assertTrue(state.bindPendingTrip(generation, trip))
            assertTrue(state.onGuidanceStarted(
                trip, value(destination), value(emptyList()), configuration(),
            ))
            state.onLocation(location)
        }
        fun read() = ActiveGuidanceSdkObservation(
            guidanceStateAvailable = true,
            tripPresent = true,
            tripReadState = ActiveGuidanceReadState.VALUE,
            tripLocalReference = trip,
            goal = value(destination),
            vias = value(emptyList()),
            passedVias = value(emptyList()),
            routePresent = true,
            routeLocalReference = route,
            rawRouteReferences = value(listOf(route)),
            routeKeyPresent = true,
            configuration = configuration(),
            remainDist = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.VALUE, 1234),
            remainTime = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.VALUE, 567),
        )
        fun profile(): Authority {
            val parent = state.issueLivePlanningInputLease(100, ::read)
            assertEquals("LIVE_INPUT_LEASE_ISSUED", parent.status)
            val profile = state.issueBFactoryMechanicsInput(parent.handle!!, parent.record!!, ::read)
            assertEquals("B_FACTORY_INPUT_ISSUED", profile.status)
            return Authority(this, parent, profile)
        }
    }
    private val good = BOnlyFakeFacts(false, true)
    private fun run(
        a: Authority,
        port: BOnlyFakeFactoryPort,
        stage: (String) -> Unit = {},
        fault: BOnlyGraphProjectionFaultForTest = BOnlyGraphProjectionFaultForTest.NONE,
        profile: BFactoryMechanicsInput = a.profile.record!!,
        parent: LivePlanningInputRecord = a.parent.record!!,
        profileHandle: BFactoryMechanicsInputHandle = a.profile.handle!!,
        parentHandle: LivePlanningInputHandle = a.parent.handle!!,
        readSdk: () -> ActiveGuidanceSdkObservation = a.fixture::read,
    ): BOnlyDisabledAdapterResult =
        BOnlyDisabledAdapter.withGraphStageForTest(a.fixture.state, port, stage, fault)
            .attempt(profileHandle, profile, parentHandle, parent, readSdk)

    private inner class Authority(
        val fixture: Fixture,
        val parent: LivePlanningInputResult,
        val profile: BFactoryMechanicsInputResult,
    ) {
        fun drain(handle: BOnlyFakeOperationHandle) =
            fixture.state.drainBOnlyFakeOperation(
                handle, profile.handle!!, profile.record!!,
                parent.handle!!, parent.record!!,
            )
    }
    private fun Fixture.authority(): Authority {
        val parent = state.issueLivePlanningInputLease(100, ::read)
        assertEquals("LIVE_INPUT_LEASE_ISSUED", parent.status)
        val profile = state.issueBFactoryMechanicsInput(parent.handle!!, parent.record!!, ::read)
        assertEquals("B_FACTORY_INPUT_ISSUED", profile.status)
        return Authority(this, parent, profile)
    }

    @Test fun validGraphIsExactFreshAndOneShotFakeOnly() {
        val a = Fixture().authority()
        val original = a.profile.record!!.copy()
        val seen = arrayListOf<String>()
        val calls = AtomicInteger()
        val result = run(a, BOnlyFakeFactoryPort { graph, completion ->
            calls.incrementAndGet()
            assertEquals(a.profile.record!!.origin.convertedX, graph.origin.pos.x)
            assertEquals(a.profile.record!!.origin.convertedY, graph.origin.pos.y)
            assertNull(graph.origin.address)
            assertNull(graph.origin.poiId)
            assertEquals("*", graph.origin.rpFlag)
            assertNull(graph.origin.indoorInfo)
            assertEquals(KNPOILinkFilterType.KNPOILinkFilterType_None, graph.origin.linkFilterType)
            assertEquals(KNPOIDestinationType.KNPOIDestinationType_Destination, graph.origin.destinationType)
            assertEquals(a.profile.record!!.destination.projection.katecX.value, graph.destination.pos.x)
            assertEquals(a.profile.record!!.destination.projection.katecY.value, graph.destination.pos.y)
            assertTrue(graph.vias.isEmpty())
            graph.vias.add(graph.origin)
            graph.vias.clear() // mutable, exclusively owned list
            assertNull(graph.csId)
            assertEquals(BOnlyFakeCallbackDisposition.RESERVED, completion(good))
        }, { stage -> seen.add(stage) })
        assertEquals(listOf("O_CONSTRUCTION", "O_READBACK", "D_CONSTRUCTION",
            "D_READBACK", "VIAS_CREATION", "BEFORE_FINAL_PREFLIGHT"), seen)
        assertEquals("B_DISABLED_ADAPTER_FAKE_COMPLETE_DIAGNOSTIC_ONLY", result.status)
        assertEquals("FAKE_STATE_MACHINE_ONLY", result.evidence)
        assertFalse(result.planningDispatch)
        assertFalse(result.executionAuthorized)
        assertFalse(result.factoryAcceptanceProven)
        assertEquals("OFF", result.fuelExecution)
        assertEquals(1, calls.get())
        assertEquals(original, a.profile.record)
        assertEquals("B_DISABLED_ADAPTER_REJECTED", run(a, BOnlyFakeFactoryPort { _, _ ->
            fail("second fake invoke")
        }).status)
    }

    @Test fun equalScalarsAcrossDistinctAuthoritiesNeverShareGraphObjects() {
        val graphs = arrayListOf<BOnlyPreparedGraph>()
        repeat(2) {
            val a = Fixture().authority()
            val r = run(a, BOnlyFakeFactoryPort { graph, done ->
                graphs.add(graph)
                done(good)
            })
            assertEquals("B_DISABLED_ADAPTER_FAKE_COMPLETE_DIAGNOSTIC_ONLY", r.status)
        }
        val first = graphs[0]
        val second = graphs[1]
        assertNotSame(first.origin, second.origin)
        assertNotSame(first.origin.pos, second.origin.pos)
        assertNotSame(first.destination, second.destination)
        assertNotSame(first.destination.pos, second.destination.pos)
        assertNotSame(first.vias, second.vias)
        assertEquals(first.origin.pos.x, second.origin.pos.x)
    }

    @Test fun copiedForeignAndTamperedAuthorityCannotBuildOrInvoke() {
        val a = Fixture().authority()
        val foreign = Fixture().authority()
        val calls = AtomicInteger()
        val port = BOnlyFakeFactoryPort { _, _ -> calls.incrementAndGet() }
        assertEquals("AUTHORITY_NOT_CURRENT", run(a, port, profile = a.profile.record!!.copy()).reason)
        assertEquals("AUTHORITY_NOT_CURRENT", run(a, port, parent = a.parent.record!!.copy()).reason)
        assertEquals("AUTHORITY_NOT_CURRENT", run(a, port, profileHandle = foreign.profile.handle!!).reason)
        assertEquals("AUTHORITY_NOT_CURRENT", run(a, port, parentHandle = foreign.parent.handle!!).reason)
        assertEquals("AUTHORITY_NOT_CURRENT", run(a, port,
            profile = a.profile.record!!.copy(scope = "FORGED")).reason)
        assertEquals(0, calls.get())
    }

    @Test fun eventAtEveryGraphStageDiscardsWholeAttempt() {
        val stages = listOf("O_CONSTRUCTION", "O_READBACK", "D_CONSTRUCTION",
            "D_READBACK", "VIAS_CREATION", "BEFORE_FINAL_PREFLIGHT")
        stages.forEach { target ->
            val a = Fixture().authority()
            val calls = AtomicInteger()
            val seen = arrayListOf<BOnlyPreparedGraph>()
            val result = run(a, BOnlyFakeFactoryPort { graph, _ ->
                seen.add(graph); calls.incrementAndGet()
            }, { stage -> if (stage == target) a.fixture.state.onProgress() })
            assertEquals(target, "B_DISABLED_ADAPTER_REJECTED", result.status)
            assertEquals(0, calls.get())
            assertTrue(seen.isEmpty())
        }
    }

    @Test fun parentAndProfileSupersessionDuringGraphPreparationDoNotConsumeReplacement() {
        for (replaceParent in listOf(false, true)) {
            val a = Fixture().authority()
            val calls = AtomicInteger()
            var replacement: Authority? = null
            val old = run(a, BOnlyFakeFactoryPort { _, _ -> calls.incrementAndGet() },
                { stage -> if (stage == "D_READBACK") {
                    replacement = if (replaceParent) a.fixture.authority() else {
                        val p = a.fixture.state.issueBFactoryMechanicsInput(
                            a.parent.handle!!, a.parent.record!!, a.fixture::read)
                        assertEquals("B_FACTORY_INPUT_ISSUED", p.status)
                        Authority(a.fixture, a.parent, p)
                    }
                } })
            assertEquals("B_DISABLED_ADAPTER_REJECTED", old.status)
            assertEquals(0, calls.get())
            val fresh = run(replacement!!, BOnlyFakeFactoryPort { _, done ->
                calls.incrementAndGet(); done(good)
            })
            assertEquals("B_DISABLED_ADAPTER_FAKE_COMPLETE_DIAGNOSTIC_ONLY", fresh.status)
            assertEquals(1, calls.get())
        }
    }

    @Test fun mutationOrReadbackExceptionFailsWithoutConsumingProfile() {
        for (stageName in listOf("O_CONSTRUCTION", "O_READBACK", "D_CONSTRUCTION",
            "D_READBACK", "VIAS_CREATION", "BEFORE_FINAL_PREFLIGHT")) {
            val a = Fixture().authority()
            val calls = AtomicInteger()
            val failed = run(a, BOnlyFakeFactoryPort { _, _ -> calls.incrementAndGet() },
                { stage -> if (stage == stageName) throw IllegalStateException("secret") })
            assertEquals("B_DISABLED_ADAPTER_REJECTED", failed.status)
            assertEquals(0, calls.get())
            assertFalse(failed.toString().contains("secret"))
            val retry = run(a, BOnlyFakeFactoryPort { _, done ->
                calls.incrementAndGet(); done(good)
            })
            assertEquals("B_DISABLED_ADAPTER_FAKE_COMPLETE_DIAGNOSTIC_ONLY", retry.status)
        }
    }

    @Test fun originAndDestinationProjectionMismatchRejectBeforePort() {
        for (fault in listOf(
            BOnlyGraphProjectionFaultForTest.ORIGIN_LINK_FILTER_MISMATCH,
            BOnlyGraphProjectionFaultForTest.DESTINATION_LINK_FILTER_MISMATCH,
        )) {
            val a = Fixture().authority()
            val calls = AtomicInteger()
            val r = run(a, BOnlyFakeFactoryPort { _, _ -> calls.incrementAndGet() },
                fault = fault)
            assertEquals("B_DISABLED_ADAPTER_REJECTED", r.status)
            assertEquals(0, calls.get())
        }
    }

    @Test fun stageCallbackSignatureCannotExposeMutableGraphInputs() {
        val field = BOnlyDisabledAdapter::class.java.getDeclaredField("graphStageForTest")
        assertEquals(Function1::class.java, field.type)
        val owners = listOf(
            BOnlyDisabledAdapter.Companion::class.java to "withGraphStageForTest",
            BOriginConstructorProjectionCharacterizer::class.java to "constructCheckedForAdapter",
            SupportedDestinationReconstructor::class.java to "reconstructForAdapter",
        )
        owners.forEach { (type, name) ->
            val methods = type.declaredMethods.filter {
                it.name.startsWith(name) && !it.name.contains("default")
            }
            assertTrue(name, methods.isNotEmpty())
            methods.forEach { method ->
                val stageParameters = method.genericParameterTypes.filter {
                    it.typeName.contains("Function1")
                }
                assertEquals(name, 1, stageParameters.size)
                val signature = stageParameters.single().typeName
                assertTrue(signature.contains("Function1"))
                listOf("KNPOI", "MutableList", "BOnlyPreparedGraph", "IntPoint").forEach {
                    assertFalse(signature, signature.contains(it))
                }
                assertFalse(method.parameterTypes.any { it == Function2::class.java })
            }
        }
        assertFalse(field.genericType.typeName.contains("KNPOI"))
        assertFalse(field.genericType.typeName.contains("BOnlyPreparedGraph"))
    }

    @Test fun originReadbackStageCannotRetainOriginForLaterMutation() {
        val a = Fixture().authority()
        val seen = arrayListOf<String>()
        val r = run(a, BOnlyFakeFactoryPort { graph, done ->
            assertEquals(KNPOILinkFilterType.KNPOILinkFilterType_None, graph.origin.linkFilterType)
            assertEquals(BOnlyFakeCallbackDisposition.RESERVED, done(good))
        }, { stage ->
            seen.add(stage) // O_READBACK and later stages expose only String.
        })
        assertTrue(seen.indexOf("O_READBACK") < seen.indexOf("D_READBACK"))
        assertEquals("B_DISABLED_ADAPTER_FAKE_COMPLETE_DIAGNOSTIC_ONLY", r.status)
    }

    @Test fun destinationReadbackStageCannotRetainDestinationForLaterMutation() {
        val a = Fixture().authority()
        val seen = arrayListOf<String>()
        val r = run(a, BOnlyFakeFactoryPort { graph, done ->
            assertEquals(a.profile.record!!.destination.projection.linkFilterType.value,
                graph.destination.linkFilterType.toString())
            assertEquals(BOnlyFakeCallbackDisposition.RESERVED, done(good))
        }, { stage -> seen.add(stage) })
        assertTrue(seen.indexOf("D_READBACK") < seen.indexOf("BEFORE_FINAL_PREFLIGHT"))
        assertEquals("B_DISABLED_ADAPTER_FAKE_COMPLETE_DIAGNOSTIC_ONLY", r.status)
    }

    @Test fun expiredRollbackEpochAndClockExceptionAtFinalPreflightNeverInvoke() {
        val changes: List<(Clock) -> Unit> = listOf(
            { it.now = 110 }, { it.now = 9 }, { it.epoch = "other" }, { it.throws = true },
        )
        changes.forEach { change ->
            val a = Fixture().authority()
            val calls = AtomicInteger()
            val r = run(a, BOnlyFakeFactoryPort { _, _ -> calls.incrementAndGet() },
                { stage -> if (stage == "BEFORE_FINAL_PREFLIGHT") change(a.fixture.clock) })
            assertEquals("B_DISABLED_ADAPTER_REJECTED", r.status)
            assertEquals(0, calls.get())
        }
    }

    @Test fun readSdkChangeAtFinalPreflightCannotInvoke() {
        val a = Fixture().authority()
        val calls = AtomicInteger()
        var reads = 0
        val r = run(a, BOnlyFakeFactoryPort { _, _ -> calls.incrementAndGet() },
            readSdk = {
                reads += 1
                if (reads == 1) a.fixture.read()
                else a.fixture.read().copy(rawRouteReferences = value(listOf(Any())))
            })
        assertEquals("B_DISABLED_ADAPTER_REJECTED", r.status)
        assertEquals(0, calls.get())
    }

    @Test fun delayedForeignThreadAndDuplicateFirstFailureUseOwnerMailbox() {
        val a = Fixture().authority()
        val callback = AtomicReference<((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)?>()
        val r = run(a, BOnlyFakeFactoryPort { _, done -> callback.set(done) })
        assertEquals("B_DISABLED_ADAPTER_FAKE_PENDING_DIAGNOSTIC_ONLY", r.status)
        val disposition = AtomicReference<BOnlyFakeCallbackDisposition>()
        val t = Thread { disposition.set(callback.get()!!(BOnlyFakeFacts(true, false))) }
        t.start(); t.join(3000)
        assertFalse(t.isAlive)
        assertEquals(BOnlyFakeCallbackDisposition.RESERVED, disposition.get())
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_DUPLICATE, callback.get()!!(good))
        assertEquals("FACTORY_ERROR", a.drain(r.operationHandle!!).reason)
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, callback.get()!!(good))
    }

    @Test fun callbackThenThrowAndThrowBeforeCallbackFailClosed() {
        for (callbackFirst in listOf(true, false)) {
            val a = Fixture().authority()
            val result = run(a, BOnlyFakeFactoryPort { _, done ->
                if (callbackFirst) done(good)
                throw IllegalStateException("secret")
            })
            assertEquals("B_DISABLED_ADAPTER_REJECTED", result.status)
            assertEquals("INVOCATION_EXCEPTION", result.reason)
            assertFalse(result.toString().contains("secret"))
        }
    }

    @Test fun nullableAliasAndContextMatrixStaysRejected() {
        for (facts in listOf(BOnlyFakeFacts(false, false), BOnlyFakeFacts(true, false),
            BOnlyFakeFacts(true, true), BOnlyFakeFacts(false, true, activeTripAlias = true),
            BOnlyFakeFacts(false, true, contextApproved = false))) {
            val a = Fixture().authority()
            val result = run(a, BOnlyFakeFactoryPort { _, done -> done(facts) })
            assertEquals("B_DISABLED_ADAPTER_REJECTED", result.status)
        }
    }

    @Test fun noCallbackTimeoutPermanentlyClosesAndForbidsRetry() {
        val a = Fixture().authority()
        var completion: ((BOnlyFakeFacts) -> BOnlyFakeCallbackDisposition)? = null
        val calls = AtomicInteger()
        val r = run(a, BOnlyFakeFactoryPort { _, done ->
            calls.incrementAndGet(); completion = done
        })
        assertEquals("B_DISABLED_ADAPTER_FAKE_PENDING_DIAGNOSTIC_ONLY", r.status)
        a.fixture.clock.now = 110
        assertEquals("DEADLINE_OR_CLOCK_INVALID", a.drain(r.operationHandle!!).reason)
        assertEquals(BOnlyFakeCallbackDisposition.DROPPED_STALE, completion!!(good))
        assertEquals("B_DISABLED_ADAPTER_REJECTED", run(a, BOnlyFakeFactoryPort { _, _ ->
            calls.incrementAndGet()
        }).status)
        assertEquals(1, calls.get())
    }

    @Test fun concurrentPreparationsConsumeAtMostOneProfile() {
        val a = Fixture().authority()
        val entered = CountDownLatch(2)
        val release = CountDownLatch(1)
        val calls = AtomicInteger()
        val port = BOnlyFakeFactoryPort { _, done -> calls.incrementAndGet(); done(good) }
        val results = Array(2) { AtomicReference<BOnlyDisabledAdapterResult>() }
        val threads = (0..1).map { index -> Thread {
            results[index].set(run(a, port, { stage ->
                if (stage == "BEFORE_FINAL_PREFLIGHT") {
                    entered.countDown()
                    release.await(3, TimeUnit.SECONDS)
                }
            }))
        }.apply { start() } }
        assertTrue(entered.await(3, TimeUnit.SECONDS))
        release.countDown()
        threads.forEach { it.join(3000); assertFalse(it.isAlive) }
        assertEquals(1, calls.get())
        assertEquals(1, results.count { it.get().status ==
            "B_DISABLED_ADAPTER_FAKE_COMPLETE_DIAGNOSTIC_ONLY" })
    }
}
