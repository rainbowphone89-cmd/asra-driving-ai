package com.rainbowphone89.asra.action

import android.widget.FrameLayout
import com.kakaomobility.knsdk.KNSDK
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance
import com.kakaomobility.knsdk.common.objects.KNError
import com.kakaomobility.knsdk.trip.kntrip.KNTrip
import com.kakaomobility.knsdk.trip.kntrip.knroute.KNRoute
import com.kakaomobility.knsdk.ui.view.KNNaviView
import com.rainbowphone89.asra.MainActivity
import org.junit.Assert.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import java.lang.reflect.Proxy

/** Real dormant owner and Pco/S/P/H/L/V/O/C, with only SDK transport supplied by a fake. */
@RunWith(RobolectricTestRunner::class)
class OriginalRootLaunchCustodyTest {
    private lateinit var guidanceSdk: MockedStatic<KNSDK>
    @Before fun isolateGuidanceGetter() {
        guidanceSdk = Mockito.mockStatic(KNSDK::class.java)
    }
    @After fun releaseGuidanceGetter() { guidanceSdk.close() }

    private fun field(x: Any, name: String) = x.javaClass.getDeclaredField(name).apply { isAccessible = true }
    private fun get(x: Any, name: String): Any? = field(x, name).get(x)
    private fun set(x: Any, name: String, value: Any?) { field(x, name).set(x, value) }
    private fun type(name: String) = Class.forName("com.rainbowphone89.asra.MainActivity\$" + name)
    private fun call(x: Any, name: String, vararg args: Any?): Any? =
        x.javaClass.declaredMethods.first { it.name == name && it.parameterCount == args.size }
            .apply { isAccessible = true }.invoke(x, *args)
    private fun make(name: String, vararg args: Any?): Any {
        val ctor = type(name).declaredConstructors.first { it.parameterCount == args.size }
        ctor.isAccessible = true
        return ctor.newInstance(*args)
    }
    private fun <T> mock(t: Class<T>): T = Mockito.mock(t)
    private fun <T : Any> value(t: T) = ActiveGuidanceRead.value(t)

    private inner class FakeDriver {
        val trip = mock(KNTrip::class.java)
        val routes = listOf(mock(KNRoute::class.java))
        var factoryError: KNError? = null
        var routeError: KNError? = null
        var routeResult: List<KNRoute>? = routes
        var factoryAuto = true
        var routeAuto = true
        var finalAuto = true
        var inlineThenThrow = false
        var routeSubmitThrow = false
        var factorySubmitThrow = false
        var startThrow = false
        var workerAuto = true
        var workerCommand: Any? = null
        var workerSubmitCount = 0
        var factorySubmitCount = 0
        var routeDispatchThrow = false
        var finalDispatchThrow = false
        var routeCommand: Any? = null
        var finalCommand: Any? = null
        var factoryReply: Any? = null
        var routeReply: Any? = null
        var arrival: Any? = null
        var observedTrip: KNTrip? = null
        var childStages = mutableListOf<AppWideFactoryAdmission.StepStage>()
        val instance: Any = Proxy.newProxyInstance(type("OriginalLaunchCustodyDriver").classLoader,
            arrayOf(type("OriginalLaunchCustodyDriver"))) { _, method, args ->
            val arguments = args ?: emptyArray()
            when (method.name) {
                "startWorker" -> {
                    workerSubmitCount++
                    workerCommand = arguments[0]
                    if (startThrow) throw IllegalStateException("worker start")
                    if (workerAuto) runWorker()
                }
                "makeTrip" -> {
                    factorySubmitCount++
                    factoryReply = arguments[0]
                    if (factoryAuto) deliverFactory()
                    if (factorySubmitThrow) throw IllegalStateException("factory return")
                }
                "requestRoute" -> {
                    observedTrip = arguments[0] as KNTrip
                    routeReply = arguments[1]
                    if (routeAuto) deliverRoute()
                    if (routeSubmitThrow) throw IllegalStateException("route return")
                }
                "dispatchRoute" -> {
                    routeCommand = arguments[0]
                    childStages.add(get(arguments[0], "child")
                        .let { (it as AppWideFactoryAdmission.WorkStep).stage })
                    call(arguments[0], "run")
                    if (routeDispatchThrow) throw IllegalStateException("staged route dispatch")
                }
                "dispatchFinal" -> {
                    finalCommand = arguments[0]
                    childStages.add((get(arguments[0], "child") as AppWideFactoryAdmission.WorkStep).stage)
                    call(arguments[0], "run")
                    if (finalDispatchThrow) throw IllegalStateException("staged final dispatch")
                }
                "enqueueFinal" -> {
                    arrival = arguments[0]
                    if (finalAuto) call(arguments[0], "run")
                    if (inlineThenThrow) throw IllegalStateException("enqueue return")
                }
                "toString" -> "fake dormant driver"
                else -> throw IllegalStateException(method.name)
            }
            null
        }
        fun runWorker() { call(requireNotNull(workerCommand), "run") }
        fun deliverFactory(candidate: KNTrip? = trip): Boolean =
            call(requireNotNull(factoryReply), "deliver", factoryError, candidate) as Boolean
        fun deliverRoute(): Boolean =
            call(requireNotNull(routeReply), "deliver", routeError, routeResult) as Boolean
        fun deliverArrival() { call(requireNotNull(arrival), "run") }
    }

    private inner class Fixture(val driver: FakeDriver = FakeDriver()) {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("D214")
        val w = mock(KNNaviView::class.java)
        val canvas = mock(FrameLayout::class.java)
        val process = LegacyHostGeneration.ProcessOwner()
        val h = process.attach(a, o)
        val holder = LegacySdkLineageHolder()
        val l = requireNotNull(holder.completeSuccess(requireNotNull(holder.admitInit())))
        val v = LegacyViewAttachmentIdentity()
        val c = LegacyGuidanceOwnership.isolatedCleanTestRealm()
        val pco = AppWideFactoryAdmission.isolatedTest()
        val inputs: Any
        var owner: Any? = null

        init {
            set(a, "activeGuidanceObservation", o)
            set(a, "naviView", w)
            set(a, "canvasHost", canvas)
            Mockito.`when`(w.parent).thenReturn(canvas)
            assertEquals(LegacyHostGeneration.Result.Applied(Unit), process.markActive(h, a))
            val goal = ActiveGuidancePoiObservation(
                value(100), value(200), value("goal"), value("G"),
                value("LINK"), value("DEST"), ActiveGuidanceTargetExtensionState.SDK_NULL)
            inputs = make("CustodyLaunchInputs", goal, emptyList<ActiveGuidancePoiObservation>(),
                ActiveGuidanceRequestedRouteOptions("R", 0))
            assertTrue(call(a, "beginDormantCustodyAttachment", w, process, h, holder, l, v) as Boolean)
            assertTrue(call(a, "finishDormantCustodyAttachment") as Boolean)
        }
        fun create(): Any {
            val result = call(a, "createDormantOriginalRootCustody", c, pco, driver.instance,
                LegacyGuidanceOwnership.Mode.INIT, inputs)
            owner = requireNotNull(result)
            return result
        }
        fun start() { call(requireNotNull(owner), "start") }
        fun state(): List<*> = call(requireNotNull(owner), "diagnostic") as List<*>
        fun accepted() = state()[3] as Int
        fun entered() = state()[4] as Int
        fun drain(): String = (call(requireNotNull(owner), "drainExactHostCleanup") as Enum<*>).name
        fun debt(): Any? = get(requireNotNull(owner), "hostCleanupDebt")
        fun retired(): Boolean = state()[5] as Boolean
    }

    @Test fun actualWorkerRouteFinalChainAcceptsOnceAndRetiresWithoutEntry() {
        val f = Fixture()
        f.create()
        f.start()
        assertEquals(listOf(AppWideFactoryAdmission.StepStage.ORDINARY_ROUTE,
            AppWideFactoryAdmission.StepStage.ORDINARY_GUIDANCE_EFFECT), f.driver.childStages)
        assertSame(f.driver.trip, f.driver.observedTrip)
        assertEquals("SUCCESS", f.state()[2])
        assertEquals(1, f.accepted())
        assertEquals(1, f.entered())
        assertEquals(true, f.state()[5])
        assertNull(get(f.a, "originalRootCustodySlot"))
        assertNull(get(f.owner!!, "capsule"))
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
        assertTrue(f.c.inspect().preparationDisarmed)
    }

    @Test fun errorChildCanReachHandlerButNotAcceptedBody() {
        val d = FakeDriver().apply { routeError = mock(KNError::class.java); routeResult = null }
        val f = Fixture(d)
        f.create(); f.start()
        assertEquals("ERROR", f.state()[2])
        assertEquals(1, f.entered())
        assertEquals(0, f.accepted())
        assertEquals(AppWideFactoryAdmission.StepStage.ORDINARY_GUIDANCE_EFFECT, d.childStages.last())
    }

    @Test fun emptyAndContradictoryRoutesNeverReachFinalProducer() {
        for (invalid in listOf(false, true)) {
            val d = FakeDriver().apply {
                routeResult = if (invalid) routes else emptyList()
                if (invalid) routeError = mock(KNError::class.java)
            }
            val f = Fixture(d); f.create(); f.start()
            assertEquals(0, f.accepted())
            assertEquals(if (invalid) "INVALID" else "EMPTY", f.state()[2])
            assertFalse(d.childStages.contains(AppWideFactoryAdmission.StepStage.ORDINARY_GUIDANCE_EFFECT))
        }
    }

    @Test fun firstFactoryReplyWinsAndReplacementCannotRebind() {
        val d = FakeDriver().apply { routeAuto = false }
        val f = Fixture(d); f.create(); f.start()
        assertFalse(d.deliverFactory(mock(KNTrip::class.java)))
        assertSame(d.trip, d.observedTrip)
        assertTrue(f.state()[7] as Boolean)
        d.deliverRoute()
        assertEquals(1, f.accepted())
    }

    @Test fun enqueueThrowAfterInlineArrivalHasNoAcceptance() {
        val d = FakeDriver().apply { inlineThenThrow = true }
        val f = Fixture(d); f.create(); f.start()
        assertEquals(0, f.accepted())
        assertEquals(true, f.state()[5])
        assertNull(get(f.owner!!, "capsule"))
        assertTrue(f.pco.inspect().uncertain > 0)
    }

    @Test fun factoryAndRouteAmbiguousSubmissionRetireBoundedRawCustody() {
        for (factory in listOf(true, false)) {
            val d = FakeDriver().apply {
                if (factory) factorySubmitThrow = true else routeSubmitThrow = true
            }
            val f = Fixture(d); f.create(); f.start()
            assertEquals(true, f.state()[5])
            assertNull(get(f.owner!!, "capsule"))
            assertEquals(0, f.accepted())
            assertTrue(f.pco.inspect().uncertain > 0)
        }
    }

    @Test fun newTokenForSameViewCannotReviveOldOwner() {
        val d = FakeDriver().apply { factoryAuto = false }
        val f = Fixture(d); f.create(); f.start()
        assertTrue(call(f.a, "beginDormantCustodyAttachment", f.w, f.process, f.h, f.holder, f.l, f.v) as Boolean)
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        d.deliverFactory()
        assertEquals(0, f.accepted())
    }

    @Test fun foreignFinalCommandCannotPublishForAnotherOwner() {
        val xDriver = FakeDriver().apply { finalAuto = false }
        val x = Fixture(xDriver); x.create(); x.start()
        val yDriver = FakeDriver().apply { finalAuto = false }
        val y = Fixture(yDriver); y.create(); y.start()
        call(requireNotNull(xDriver.finalCommand), "run")
        assertEquals(0, y.accepted())
        yDriver.deliverArrival()
        assertEquals(1, y.accepted())
        assertNotSame(x.state()[0], y.state()[0])
        assertNotSame(x.state()[1], y.state()[1])
    }

    @Test fun lateArrivalCannotReuseAcceptedFinalAndStaleRetireCannotClearSuccessor() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); f.create(); f.start()
        assertEquals(0, f.accepted())
        d.deliverArrival()
        assertEquals(1, f.accepted())
        d.deliverArrival()
        assertEquals(1, f.accepted())
        call(f.owner!!, "retire")
        assertNull(get(f.a, "originalRootCustodySlot"))
    }

    @Test fun wrongLaneArrivalDeniesWithoutWaiting() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); f.create(); f.start()
        val t = Thread { d.deliverArrival() }
        t.start(); t.join(2000)
        assertFalse(t.isAlive)
        assertEquals(0, f.accepted())
        assertEquals(true, f.state()[5])
    }


    @Test fun stageDispatchThenThrowLeavesNoChildSubmissionOrFalseSettlement() {
        for (route in listOf(true, false)) {
            val d = FakeDriver().apply {
                if (route) routeDispatchThrow = true else finalDispatchThrow = true
            }
            val f = Fixture(d); f.create(); f.start()
            assertEquals(0, f.accepted())
            assertEquals(true, f.state()[5])
            assertTrue(f.pco.inspect().uncertain > 0)
            if (route) assertNull(d.routeReply) else assertNull(d.arrival)
        }
    }

    @Test fun workerStartThrowAndContradictoryFactoryCannotProduceRoute() {
        val start = FakeDriver().apply { startThrow = true }
        val x = Fixture(start); x.create(); x.start()
        assertTrue(x.pco.inspect().uncertain > 0)
        assertEquals(0, x.accepted())
        assertNull(start.factoryReply)
        val conflict = FakeDriver().apply { factoryError = mock(KNError::class.java) }
        val y = Fixture(conflict); y.create(); y.start()
        assertEquals(0, y.accepted())
        assertNull(conflict.routeCommand)
        assertNull(get(y.owner!!, "capsule"))
    }


    @Test fun staleRouteAndDuplicateRouteResponseCannotRewriteOutcome() {
        val d = FakeDriver().apply { routeAuto = false }
        val f = Fixture(d); f.create(); f.start()
        val claim = get(f.owner!!, "claim") as LegacyHostGeneration.LaunchClaim
        assertTrue(f.o.failPendingLaunch(claim.launchGeneration))
        assertTrue(d.deliverRoute())
        assertEquals("STALE", f.state()[2])
        assertFalse(d.deliverRoute())
        assertEquals(0, f.accepted())
    }

    @Test fun forgedPreparedKeyAndTripAreDeniedAtFinalVisit() {
        for (part in listOf("key", "prepared", "claim", "binding", "early", "trip")) {
            val d = FakeDriver().apply { finalAuto = false }
            val f = Fixture(d); f.create(); f.start()
            val foreign = Fixture().also { it.create() }
            if (part == "trip") {
                val cap = requireNotNull(get(f.owner!!, "capsule"))
                set(cap, "trip", foreign.driver.trip)
            } else set(f.owner!!, part, get(foreign.owner!!, part))
            d.deliverArrival()
            assertEquals("forged " + part, 0, f.accepted())
        }
    }

    @Test fun attachmentAndLineageLossBeforeFinalCannotBeReconstructed() {
        for (loss in listOf("view", "token", "lineage", "host")) {
            val d = FakeDriver().apply { finalAuto = false }
            val f = Fixture(d); f.create(); f.start()
            when (loss) {
                "view" -> set(f.a, "naviView", mock(KNNaviView::class.java))
                "token" -> assertTrue(f.v.beginAttachment(f.h, f.l) is
                    LegacyViewAttachmentIdentity.BeginResult.Begun)
                "lineage" -> requireNotNull(f.holder.admitInit())
                "host" -> f.process.markInactive(f.h) { }
            }
            d.deliverArrival()
            assertEquals(loss, 0, f.accepted())
        }
    }

    @Test fun oldRetirementAndOldTokenCannotClearNewOwnerOrAttachment() {
        val d = FakeDriver()
        val f = Fixture(d); val old = f.create(); f.start()
        val oldRecord = requireNotNull(get(f.a, "custodyAttachmentRecord"))
        val oldToken = get(oldRecord, "token") as LegacyViewAttachmentIdentity.Token
        assertTrue(call(f.a, "beginDormantCustodyAttachment",
            f.w, f.process, f.h, f.holder, f.l, f.v) as Boolean)
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        assertEquals(LegacyViewAttachmentIdentity.RetireResult.REFUSED, f.v.retireExact(oldToken))
        val next = call(f.a, "createDormantOriginalRootCustody",
            LegacyGuidanceOwnership.isolatedCleanTestRealm(),
            AppWideFactoryAdmission.isolatedTest(), FakeDriver().instance,
            LegacyGuidanceOwnership.Mode.INIT, f.inputs)
        assertNotNull(next)
        call(old, "retire")
        assertSame(next, get(f.a, "originalRootCustodySlot"))
    }

    @Test fun callbackClassificationThrowRetiresAndKeepsUncertainAccounting() {
        val d = FakeDriver().apply {
            routeResult = object : AbstractList<KNRoute>() {
                override val size: Int get() = throw IllegalStateException("route list")
                override fun get(index: Int): KNRoute = throw IndexOutOfBoundsException()
            }
        }
        val f = Fixture(d); f.create(); f.start()
        assertEquals("UNCERTAIN", f.state()[2])
        assertEquals(0, f.accepted())
        assertNull(get(f.owner!!, "capsule"))
        assertTrue(f.pco.inspect().uncertain > 0)
    }

    @Test fun forbiddenDurableRawFieldsAndProductCallerRemainAbsent() {
        val owner = type("OriginalRootLaunchCustody")
        val names = owner.declaredFields.map { it.name }
        for (forbidden in listOf("checkpoint", "assemblySource", "rawGuidance",
            "callbackPayload", "routeList", "rawRegistry", "successorActivity")) {
            assertFalse(names.any { it.equals(forbidden, ignoreCase = true) })
        }
        assertTrue(owner.declaredFields.none { it.type.simpleName in
            listOf("Checkpoint", "AssemblySource", "KNGuidance", "KNError") })
        val main = MainActivity::class.java
        assertTrue(main.declaredMethods.none { it.name == "fromTuple" || it.name == "adoptRoot" })
        val f = Fixture(); f.create()
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "endpointPublicationSlot"))
    }

    @Test fun inheritedOriginalMonitorPublishesLocalDenialAndLeavesExactDebtPending() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val claim = get(owner, "claim") as LegacyHostGeneration.LaunchClaim
        val gate = requireNotNull(get(owner, "finalGate"))
        synchronized(f.o) {
            call(owner, "retire")
            assertEquals("PENDING_MONITOR", f.drain())
            assertTrue(f.retired())
            assertNull(get(owner, "capsule"))
            assertNotNull(f.debt())
            assertEquals(true, get(gate, "failed"))
            assertEquals(0, f.accepted())
        }
        // If H.fail had been entered while O was inherited, the exact live claim would be retired.
        assertTrue(f.h.inspect().claimPresent)
        assertTrue(f.o.isCurrentPendingLaunch(claim.launchGeneration, d.trip))
        val prepared = get(owner, "prepared") as LegacyGuidancePreparedEvidence
        assertTrue(prepared.inspect().retired)
        assertTrue(f.c.inspect().preparationDisarmed)
        d.deliverArrival()
        assertEquals(0, f.accepted())
    }

    @Test fun explicitOutsideMonitorDrainCleansExactClaimOnce() {
        val d = FakeDriver().apply { factoryAuto = false }
        val f = Fixture(d); val owner = f.create()
        val claim = get(owner, "claim") as LegacyHostGeneration.LaunchClaim
        synchronized(f.o) { call(owner, "retire"); assertEquals("PENDING_MONITOR", f.drain()) }
        assertTrue(f.h.inspect().claimPresent)
        assertEquals("EXACT_PENDING_CLEARED", f.drain())
        assertFalse(f.h.inspect().claimPresent)
        assertFalse(f.o.isCurrentPendingLaunch(claim.launchGeneration, d.trip))
        assertEquals("ALREADY_ATTEMPTED", f.drain())
        assertEquals(0, f.accepted())
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
    }

    @Test fun nestedOriginalMonitorCannotDrainUntilOuterExit() {
        val f = Fixture(FakeDriver().apply { factoryAuto = false }); val owner = f.create()
        synchronized(f.o) {
            synchronized(f.o) { call(owner, "retire") }
            assertEquals("PENDING_MONITOR", f.drain())
        }
        assertTrue(f.h.inspect().claimPresent)
        assertEquals("EXACT_PENDING_CLEARED", f.drain())
        assertEquals("ALREADY_ATTEMPTED", f.drain())
    }

    @Test fun oldDebtRefusesAfterNewClaimAndPreservesSuccessorSlotAndToken() {
        val f = Fixture(FakeDriver().apply { factoryAuto = false }); val old = f.create()
        synchronized(f.o) { call(old, "retire") }
        assertNotNull(f.debt())
        assertTrue(call(f.a, "beginDormantCustodyAttachment",
            f.w, f.process, f.h, f.holder, f.l, f.v) as Boolean)
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        val successorToken = get(requireNotNull(get(f.a, "custodyAttachmentRecord")), "token")
            as LegacyViewAttachmentIdentity.Token
        val nextDriver = FakeDriver().apply { routeAuto = false }
        val successor = requireNotNull(call(f.a, "createDormantOriginalRootCustody",
            LegacyGuidanceOwnership.isolatedCleanTestRealm(),
            AppWideFactoryAdmission.isolatedTest(), nextDriver.instance,
            LegacyGuidanceOwnership.Mode.INIT, f.inputs))
        val nextClaim = get(successor, "claim") as LegacyHostGeneration.LaunchClaim
        call(successor, "start")
        assertTrue(f.o.isCurrentPendingLaunch(nextClaim.launchGeneration, nextDriver.trip))
        assertEquals("REFUSED_STALE", f.drain())
        assertEquals(LegacyHostGeneration.Refusal.CLAIM_RETIRED,
            get(old, "hostCleanupRefusal"))
        assertTrue(f.h.inspect().claimPresent)
        assertSame(successor, get(f.a, "originalRootCustodySlot"))
        assertTrue(f.v.matchesCurrent(successorToken, f.h, f.l))
        assertTrue(f.o.isCurrentPendingLaunch(nextClaim.launchGeneration, nextDriver.trip))
        assertEquals("ALREADY_ATTEMPTED", f.drain())
    }

    @Test fun noDrainCannotTurnPendingDebtIntoCleanupOrFree() {
        val f = Fixture(FakeDriver().apply { factoryAuto = false }); val owner = f.create()
        synchronized(f.o) { call(owner, "retire") }
        assertNotNull(f.debt())
        assertNull(get(owner, "hostCleanupResult"))
        assertTrue(f.retired())
        assertEquals(0, f.accepted())
        assertTrue(f.h.inspect().claimPresent)
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
        assertTrue(f.c.inspect().preparationDisarmed)
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "endpointPublicationSlot"))
    }

    @Test fun missingFixedWeakOriginalsNeverSelectReplacement() {
        for (missing in listOf("activity", "observation")) {
            val f = Fixture(FakeDriver().apply { factoryAuto = false }); val owner = f.create()
            synchronized(f.o) { call(owner, "retire") }
            if (missing == "activity") {
                (get(owner, "activity") as java.lang.ref.WeakReference<*>).clear()
            } else {
                val record = requireNotNull(get(owner, "attachment"))
                (get(record, "observation") as java.lang.ref.WeakReference<*>).clear()
            }
            assertEquals("BLOCKED_UNAVAILABLE", f.drain())
            assertEquals("ALREADY_ATTEMPTED", f.drain())
            assertTrue(f.h.inspect().claimPresent)
            assertEquals(0, f.accepted())
        }
    }

    @Test fun acquiringDebtWaitsForExactReturnedResultAndRejectsForeignOverwrite() {
        val f = Fixture(FakeDriver().apply { factoryAuto = false }); val owner = f.create()
        val returned = get(owner, "claim") as LegacyHostGeneration.LaunchClaim
        // Private reflection models the R5 return-before-adoption gap; production R5 wiring is deferred.
        val acquiring = get(owner, "hostAcquisition")!!.javaClass.enumConstants
            .first { (it as Enum<*>).name == "ACQUIRING" }
        set(owner, "claim", null)
        set(owner, "hostAcquisition", acquiring)
        synchronized(f.o) { call(owner, "retire") }
        assertEquals("AWAITING_RESULT", f.drain())
        assertNull(f.debt())
        assertEquals(true, call(owner, "offerReturnedHostClaim", returned))
        assertSame(returned, get(requireNotNull(f.debt()), "claim"))
        assertEquals(true, call(owner, "offerReturnedHostClaim", returned))
        val foreign = Fixture().also { it.create() }
        assertEquals(false, call(owner, "offerReturnedHostClaim",
            get(foreign.owner!!, "claim")))
        assertEquals("EXACT_PENDING_CLEARED", f.drain())
        assertEquals("ALREADY_ATTEMPTED", f.drain())
    }

    @Test fun debtStructureHasOnlyExactSdkFreeIdentityAndZeroArgumentDrain() {
        val f = Fixture(FakeDriver().apply { factoryAuto = false }); val owner = f.create()
        synchronized(f.o) { call(owner, "retire") }
        val debt = requireNotNull(f.debt())
        assertEquals(1, owner.javaClass.declaredMethods.count {
            it.name == "drainExactHostCleanup" && it.parameterCount == 0
        })
        val prohibited = setOf(MainActivity::class.java, ActiveGuidanceObservationState::class.java,
            KNNaviView::class.java, KNTrip::class.java)
        for (member in debt.javaClass.declaredFields) {
            assertFalse(member.name, member.type in prohibited)
            assertFalse(member.name, member.type.name.startsWith("kotlin.jvm.functions."))
            assertFalse(member.name, member.type.name.contains("Driver"))
            assertFalse(member.name, member.type.name.contains("Guidance"))
        }
        assertTrue(owner.javaClass.declaredFields.none { it.name.contains("cleanupQueue", true) ||
            it.name.contains("cleanupRegistry", true) })
        assertEquals("PENDING_MONITOR", synchronized(f.o) { f.drain() })
    }

    @Test fun inheritedOriginalMonitorBeforeBeginDeniesWithoutClaimOrWorkerEscape() {
        val d = FakeDriver()
        val f = Fixture(d)
        val created = synchronized(f.o) {
            call(f.a, "createDormantOriginalRootCustody", f.c, f.pco, d.instance,
                LegacyGuidanceOwnership.Mode.INIT, f.inputs)
        }
        assertNull(created)
        assertNull(get(f.a, "originalRootCustodySlot"))
        assertFalse(f.h.inspect().claimPresent)
        assertNull(d.factoryReply)
        assertTrue(d.childStages.isEmpty())
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
        assertTrue(f.c.inspect().preparationDisarmed)
    }

    @Test fun inheritedOriginalMonitorAtFactoryPreBindDeniesWithoutBindOrFactorySuccess() {
        val d = FakeDriver().apply { factoryAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val exact = get(owner, "claim") as LegacyHostGeneration.LaunchClaim
        synchronized(f.o) {
            d.deliverFactory()
            assertTrue(f.retired())
            assertNotNull(f.debt())
            assertEquals("PENDING_MONITOR", f.drain())
            assertEquals(0, f.accepted())
        }
        assertTrue(f.h.inspect().claimPresent)
        assertFalse(f.o.isCurrentPendingLaunch(exact.launchGeneration, d.trip))
        assertNull(d.routeCommand)
        assertEquals("EXACT_PENDING_CLEARED", f.drain())
        assertEquals("ALREADY_ATTEMPTED", f.drain())
    }

    @Test fun inheritedOriginalMonitorAtFinalEffectDeniesWithoutAcceptedBody() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val exact = get(owner, "claim") as LegacyHostGeneration.LaunchClaim
        assertTrue(f.o.isCurrentPendingLaunch(exact.launchGeneration, d.trip))
        synchronized(f.o) {
            d.deliverArrival()
            assertTrue(f.retired())
            assertNotNull(f.debt())
            assertEquals("PENDING_MONITOR", f.drain())
            assertEquals(0, f.accepted())
        }
        assertTrue(f.h.inspect().claimPresent)
        assertEquals("EXACT_PENDING_CLEARED", f.drain())
        assertFalse(f.h.inspect().claimPresent)
    }

    @Test fun factoryGuardDebtRefusesAfterSuccessorClaimAndPendingTrip() {
        val d = FakeDriver().apply { factoryAuto = false }
        val f = Fixture(d); val old = f.create(); f.start()
        synchronized(f.o) { d.deliverFactory() }
        assertTrue(f.retired())
        assertNotNull(f.debt())
        assertTrue(call(f.a, "beginDormantCustodyAttachment",
            f.w, f.process, f.h, f.holder, f.l, f.v) as Boolean)
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        val successorToken = get(requireNotNull(get(f.a, "custodyAttachmentRecord")), "token")
            as LegacyViewAttachmentIdentity.Token
        val newerDriver = FakeDriver().apply { routeAuto = false }
        val newer = requireNotNull(call(f.a, "createDormantOriginalRootCustody",
            LegacyGuidanceOwnership.isolatedCleanTestRealm(),
            AppWideFactoryAdmission.isolatedTest(), newerDriver.instance,
            LegacyGuidanceOwnership.Mode.INIT, f.inputs))
        val newerClaim = get(newer, "claim") as LegacyHostGeneration.LaunchClaim
        call(newer, "start")
        assertTrue(f.o.isCurrentPendingLaunch(newerClaim.launchGeneration, newerDriver.trip))
        assertEquals("REFUSED_STALE", f.drain())
        assertEquals(LegacyHostGeneration.Refusal.CLAIM_RETIRED,
            get(old, "hostCleanupRefusal"))
        assertTrue(f.h.inspect().claimPresent)
        assertSame(newer, get(f.a, "originalRootCustodySlot"))
        assertTrue(f.v.matchesCurrent(successorToken, f.h, f.l))
        assertTrue(f.o.isCurrentPendingLaunch(newerClaim.launchGeneration, newerDriver.trip))
        assertEquals("ALREADY_ATTEMPTED", f.drain())
    }

    private fun beginReplacement(f: Fixture): Any {
        assertTrue(call(f.a, "beginDormantCustodyAttachment",
            f.w, f.process, f.h, f.holder, f.l, f.v) as Boolean)
        return requireNotNull(get(f.a, "pendingCustodyAttachment"))
    }

    @Test fun firstParentThrowAbortsExactAttemptAndAllowsNextAttachment() {
        val f = Fixture(); val pending = beginReplacement(f)
        val attempt = get(pending, "attempt") as LegacyViewAttachmentIdentity.Attempt
        Mockito.`when`(f.w.parent).thenThrow(IllegalStateException("first parent"))
        assertFalse(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNull(get(f.a, "custodyAttachmentRecord"))
        assertFalse(f.v.matchesPending(attempt, f.h, f.l))
        assertNull(f.v.currentToken())
        Mockito.reset(f.w)
        Mockito.`when`(f.w.parent).thenReturn(f.canvas)
        beginReplacement(f)
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
    }

    @Test fun secondParentThrowRetiresReturnedExactToken() {
        val f = Fixture(); beginReplacement(f)
        var reads = 0
        Mockito.`when`(f.w.parent).thenAnswer {
            if (++reads == 2) throw IllegalStateException("second parent")
            f.canvas
        }
        assertFalse(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        assertEquals(2, reads)
        assertNull(f.v.currentToken())
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNull(get(f.a, "custodyAttachmentRecord"))
        Mockito.reset(f.w)
        Mockito.`when`(f.w.parent).thenReturn(f.canvas)
        beginReplacement(f)
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
    }

    @Test fun weakViewAndObservationLossAbortOnlyTheirPendingAttempt() {
        for (missing in listOf("view", "observation")) {
            val f = Fixture(); val pending = beginReplacement(f)
            val attempt = get(pending, "attempt") as LegacyViewAttachmentIdentity.Attempt
            (get(pending, missing) as java.lang.ref.WeakReference<*>).clear()
            assertFalse(call(f.a, "finishDormantCustodyAttachment") as Boolean)
            assertNull(get(f.a, "pendingCustodyAttachment"))
            assertNull(get(f.a, "custodyAttachmentRecord"))
            assertFalse(f.v.matchesPending(attempt, f.h, f.l))
            assertNull(f.v.currentToken())
            beginReplacement(f)
            assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        }
    }

    @Test fun consumedAttemptRefusalClearsOnlyStalePendingRecord() {
        val f = Fixture(); val pending = beginReplacement(f)
        val attempt = get(pending, "attempt") as LegacyViewAttachmentIdentity.Attempt
        assertEquals(LegacyViewAttachmentIdentity.AbortResult.ABORTED, f.v.abort(attempt))
        assertFalse(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNull(get(f.a, "custodyAttachmentRecord"))
        assertNull(f.v.currentToken())
        beginReplacement(f)
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
    }

    @Test fun hostLossBeforeAndDuringFirstParentDeniesAttachment() {
        for (duringParent in listOf(false, true)) {
            val f = Fixture(); val pending = beginReplacement(f)
            val attempt = get(pending, "attempt") as LegacyViewAttachmentIdentity.Attempt
            var reads = 0
            if (duringParent) Mockito.`when`(f.w.parent).thenAnswer {
                reads++
                f.process.markInactive(f.h) { }
                f.canvas
            } else f.process.markInactive(f.h) { }
            assertFalse(call(f.a, "finishDormantCustodyAttachment") as Boolean)
            assertEquals(if (duringParent) 1 else 0, reads)
            assertFalse(f.v.matchesPending(attempt, f.h, f.l))
            assertNull(f.v.currentToken())
            assertNull(get(f.a, "pendingCustodyAttachment"))
            assertNull(get(f.a, "custodyAttachmentRecord"))
        }
    }

    @Test fun hostLossAtSecondParentRetiresReturnedToken() {
        val f = Fixture(); beginReplacement(f)
        var reads = 0
        Mockito.`when`(f.w.parent).thenAnswer {
            if (++reads == 2) f.process.markInactive(f.h) { }
            f.canvas
        }
        assertFalse(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        assertEquals(2, reads)
        assertNull(f.v.currentToken())
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNull(get(f.a, "custodyAttachmentRecord"))
    }

    @Test fun inheritedOriginalMonitorDeniesAttachmentAndAbortsAttempt() {
        val f = Fixture(); val pending = beginReplacement(f)
        val attempt = get(pending, "attempt") as LegacyViewAttachmentIdentity.Attempt
        synchronized(f.o) {
            assertFalse(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        }
        assertFalse(f.v.matchesPending(attempt, f.h, f.l))
        assertNull(f.v.currentToken())
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNull(get(f.a, "custodyAttachmentRecord"))
    }

    @Test fun staleFirstParentCleanupPreservesNewPendingAttempt() {
        val f = Fixture(); val old = beginReplacement(f)
        val oldAttempt = get(old, "attempt") as LegacyViewAttachmentIdentity.Attempt
        var successor: Any? = null
        Mockito.`when`(f.w.parent).thenAnswer {
            assertEquals(LegacyViewAttachmentIdentity.AbortResult.ABORTED, f.v.abort(oldAttempt))
            set(f.a, "pendingCustodyAttachment", null)
            successor = beginReplacement(f)
            f.canvas
        }
        assertFalse(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        val next = requireNotNull(successor)
        assertSame(next, get(f.a, "pendingCustodyAttachment"))
        assertTrue(f.v.matchesPending(
            get(next, "attempt") as LegacyViewAttachmentIdentity.Attempt, f.h, f.l))
        assertNull(get(f.a, "custodyAttachmentRecord"))
    }

    @Test fun staleSecondParentCleanupPreservesNewTokenAndRecord() {
        val f = Fixture(); beginReplacement(f)
        var reads = 0
        var successor: Any? = null
        Mockito.`when`(f.w.parent).thenAnswer {
            if (++reads == 2) {
                set(f.a, "pendingCustodyAttachment", null)
                beginReplacement(f)
                assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
                successor = get(f.a, "custodyAttachmentRecord")
            }
            f.canvas
        }
        assertFalse(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        assertEquals(4, reads)
        val next = requireNotNull(successor)
        assertSame(next, get(f.a, "custodyAttachmentRecord"))
        assertNull(get(f.a, "pendingCustodyAttachment"))
        val token = get(next, "token") as LegacyViewAttachmentIdentity.Token
        assertSame(token, f.v.currentToken())
        assertTrue(f.v.matchesCurrent(token, f.h, f.l))
    }


    @Test fun exactAttemptConsumedDuringHostSnapshotReachesCommitRefusal() {
        val f = Fixture(); val pending = beginReplacement(f)
        val attempt = get(pending, "attempt") as LegacyViewAttachmentIdentity.Attempt
        val hMonitor = requireNotNull(get(f.h, "monitor"))
        val mainThread = Thread.currentThread()
        val locked = java.util.concurrent.CountDownLatch(1)
        var aborted: LegacyViewAttachmentIdentity.AbortResult? = null
        var sawBlocked = false
        val worker = Thread {
            synchronized(hMonitor) {
                locked.countDown()
                val deadline = System.nanoTime() + 3_000_000_000L
                while (mainThread.state != Thread.State.BLOCKED && System.nanoTime() < deadline)
                    Thread.yield()
                sawBlocked = mainThread.state == Thread.State.BLOCKED
                if (sawBlocked) aborted = f.v.abort(attempt)
            }
        }
        var reads = 0
        Mockito.`when`(f.w.parent).thenAnswer {
            if (++reads == 1) {
                worker.start()
                assertTrue(locked.await(3, java.util.concurrent.TimeUnit.SECONDS))
            }
            f.canvas
        }
        assertFalse(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        worker.join(3000)
        assertFalse(worker.isAlive)
        assertTrue(sawBlocked)
        assertEquals(LegacyViewAttachmentIdentity.AbortResult.ABORTED, aborted)
        assertEquals(1, reads)
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNull(get(f.a, "custodyAttachmentRecord"))
        assertNull(f.v.currentToken())
        Mockito.reset(f.w)
        Mockito.`when`(f.w.parent).thenReturn(f.canvas)
        beginReplacement(f)
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
    }

    private fun returnedPreparedFor(f: Fixture, owner: Any,
                                    realm: LegacyGuidanceOwnership):
        Pair<LegacyGuidancePreparedEvidence.EarlyEvidence, LegacyGuidancePreparedEvidence> {
        val record = requireNotNull(get(owner, "attachment"))
        val early = LegacyGuidancePreparedEvidence.EarlyEvidence(
            get(owner, "root") as AppWideFactoryAdmission.LegacyRoot,
            f.process, f.h, f.holder, f.l, f.v,
            get(record, "token") as LegacyViewAttachmentIdentity.Token)
        val result = LegacyGuidancePreparedEvidence.prepare(
            realm, LegacyGuidanceOwnership.Mode.INIT, early)
            as LegacyGuidancePreparedEvidence.PrepareResult.Prepared
        return early to result.handle
    }

    private fun modelReturnedClaimBeforeAdoption(owner: Any):
        LegacyHostGeneration.LaunchClaim {
        // The fixture's real beginLaunch result is held as the invocation-local result.
        val returned = get(owner, "claim") as LegacyHostGeneration.LaunchClaim
        val acquiring = get(owner, "hostAcquisition")!!.javaClass.enumConstants
            .first { (it as Enum<*>).name == "ACQUIRING" }
        set(owner, "claim", null)
        set(owner, "hostAcquisition", acquiring)
        return returned
    }

    @Test fun returnedPreparedRejectedByRetiredOwnerRetiresOnlyItsExactAttempt() {
        val f = Fixture(FakeDriver().apply { factoryAuto = false })
        val owner = f.create()
        val cap = requireNotNull(get(owner, "capsule"))
        val foreign = LegacyGuidanceOwnership.isolatedCleanTestRealm()
        val (early, p) = returnedPreparedFor(f, owner, foreign)
        synchronized(f.o) { call(owner, "retire") }
        assertEquals(false, call(owner, "adoptReturnedPrepared", cap, early, p))
        assertNull(get(owner, "capsule"))
        assertNotSame(p, get(owner, "prepared"))
        assertEquals(LegacyGuidancePreparedEvidence.Phase.TERMINAL, p.inspect().phase)
        assertEquals(LegacyGuidancePreparedEvidence.TerminalOutcome.PRE_SEAL,
            p.inspect().terminalOutcome)
        assertTrue(foreign.inspect().preparationDisarmed)
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, foreign.inspect().phase)
        assertFalse(f.c.inspect().reuseConsumed)
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertEquals(0, f.accepted())
    }

    @Test fun successfulPreparedAdoptionTransfersCleanupToOwnerRetirement() {
        val f = Fixture(FakeDriver().apply { factoryAuto = false })
        val owner = f.create()
        val exact = get(owner, "prepared") as LegacyGuidancePreparedEvidence
        assertSame(f.c, exact.ownership)
        assertFalse(exact.inspect().retired)
        assertSame(exact, get(owner, "prepared"))
        call(owner, "retire")
        assertTrue(exact.inspect().retired)
        assertEquals(LegacyGuidancePreparedEvidence.TerminalOutcome.PRE_SEAL,
            exact.inspect().terminalOutcome)
        assertTrue(f.c.inspect().preparationDisarmed)
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
    }

    @Test fun returnedClaimAfterRetirementPublishesExactDebtAndDrainsOutsideOwnerMonitor() {
        val f = Fixture(FakeDriver().apply { factoryAuto = false })
        val owner = f.create()
        val exact = modelReturnedClaimBeforeAdoption(owner)
        synchronized(f.o) {
            call(owner, "retire")
            assertEquals("AWAITING_RESULT", f.drain())
            assertEquals(true, call(owner, "offerReturnedHostClaim", exact))
            assertNull(get(owner, "claim"))
            assertSame(exact, get(requireNotNull(f.debt()), "claim"))
            assertEquals("EXACT_RESULT", (get(owner, "hostAcquisition") as Enum<*>).name)
            assertEquals("PENDING_MONITOR", f.drain())
            assertTrue(f.h.inspect().claimPresent)
        }
        assertEquals("EXACT_PENDING_CLEARED", f.drain())
        assertFalse(f.h.inspect().claimPresent)
        assertEquals("ALREADY_ATTEMPTED", f.drain())
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
        assertEquals(0, f.accepted())
    }

    @Test fun returnedClaimDebtCannotEraseActualSuccessorHostAndPendingTrip() {
        val f = Fixture(FakeDriver().apply { factoryAuto = false })
        val old = f.create()
        val exact = modelReturnedClaimBeforeAdoption(old)
        synchronized(f.o) { call(old, "retire") }
        assertEquals("AWAITING_RESULT", f.drain())
        assertEquals(true, call(old, "offerReturnedHostClaim", exact))
        assertTrue(call(f.a, "beginDormantCustodyAttachment",
            f.w, f.process, f.h, f.holder, f.l, f.v) as Boolean)
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        val successorToken = get(requireNotNull(get(f.a, "custodyAttachmentRecord")), "token")
            as LegacyViewAttachmentIdentity.Token
        val nextDriver = FakeDriver().apply { routeAuto = false }
        val successor = requireNotNull(call(f.a, "createDormantOriginalRootCustody",
            LegacyGuidanceOwnership.isolatedCleanTestRealm(),
            AppWideFactoryAdmission.isolatedTest(), nextDriver.instance,
            LegacyGuidanceOwnership.Mode.INIT, f.inputs))
        val nextClaim = get(successor, "claim") as LegacyHostGeneration.LaunchClaim
        call(successor, "start")
        assertTrue(f.o.isCurrentPendingLaunch(nextClaim.launchGeneration, nextDriver.trip))
        assertEquals("REFUSED_STALE", f.drain())
        assertEquals(LegacyHostGeneration.Refusal.CLAIM_RETIRED,
            get(old, "hostCleanupRefusal"))
        assertSame(exact, get(requireNotNull(get(old, "hostCleanupDebt")), "claim"))
        assertSame(successor, get(f.a, "originalRootCustodySlot"))
        assertTrue(f.h.inspect().claimPresent)
        assertTrue(f.v.matchesCurrent(successorToken, f.h, f.l))
        assertTrue(f.o.isCurrentPendingLaunch(nextClaim.launchGeneration, nextDriver.trip))
    }

    @Test fun liveReturnedClaimAdoptionThenRetirementKeepsOneExactDebt() {
        val f = Fixture(FakeDriver().apply { factoryAuto = false })
        val owner = f.create()
        val exact = modelReturnedClaimBeforeAdoption(owner)
        assertEquals(true, call(owner, "offerReturnedHostClaim", exact))
        assertSame(exact, get(owner, "claim"))
        assertEquals("EXACT_RESULT", (get(owner, "hostAcquisition") as Enum<*>).name)
        synchronized(f.o) {
            call(owner, "retire")
            assertSame(exact, get(requireNotNull(f.debt()), "claim"))
            assertEquals("PENDING_MONITOR", f.drain())
        }
        assertEquals("EXACT_PENDING_CLEARED", f.drain())
        assertEquals("ALREADY_ATTEMPTED", f.drain())
        assertFalse(f.h.inspect().claimPresent)
        assertEquals(0, f.accepted())
    }

    @Test fun workerTransportHasOnlyExactExecuteOnlyCommand() {
        val driver = type("OriginalLaunchCustodyDriver")
        val command = type("CustodyWorkerCommand")
        val start = driver.declaredMethods.single { it.name == "startWorker" }
        assertEquals(1, start.parameterCount)
        assertSame(command, start.parameterTypes[0])
        val run = command.declaredMethods.single { it.name == "run" }
        assertEquals(0, run.parameterCount)
        assertTrue(command.declaredFields.none {
            it.type.name.startsWith("kotlin.jvm.functions.") ||
                it.type.simpleName in setOf("CustodyRawCapsule", "MainActivity",
                    "ActiveGuidanceObservationState", "KNNaviView", "KNTrip") ||
                it.type.simpleName.contains("Driver")
        })
        assertTrue(command.declaredMethods.none {
            it.name == "run" && it.parameterCount != 0
        })
    }

    @Test fun delayedExecuteOnlyWorkerRunsExactFactoryChainAfterStartReturns() {
        val d = FakeDriver().apply { workerAuto = false }
        val f = Fixture(d); f.create(); f.start()
        assertNotNull(d.workerCommand)
        assertEquals(1, d.workerSubmitCount)
        assertEquals(0, d.factorySubmitCount)
        assertNull(d.factoryReply)
        assertNull(d.routeCommand)
        assertEquals(0, f.accepted())
        assertNotNull(get(f.owner!!, "workerContinuation"))
        d.runWorker()
        assertEquals(1, d.factorySubmitCount)
        assertEquals(1, f.accepted())
        assertEquals(1, f.entered())
        assertEquals(2, d.childStages.size)
        assertNull(get(f.owner!!, "workerContinuation"))
    }

    @Test fun duplicateExecuteOnlyWorkerCannotSubmitFactoryTwice() {
        val d = FakeDriver().apply { workerAuto = false; routeAuto = false }
        val f = Fixture(d); f.create(); f.start()
        d.runWorker()
        val reply = requireNotNull(d.factoryReply)
        assertEquals(1, d.factorySubmitCount)
        d.runWorker()
        assertSame(reply, d.factoryReply)
        assertEquals(1, d.factorySubmitCount)
        assertEquals(1, d.workerSubmitCount)
        assertTrue(get(f.owner!!, "tripAssigned") as Boolean)
    }

    @Test fun retirementRevokesRetainedWorkerCommandAndRawCapsule() {
        val d = FakeDriver().apply { workerAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val command = requireNotNull(d.workerCommand)
        assertNotNull(get(owner, "workerContinuation"))
        synchronized(f.o) { call(owner, "retire") }
        assertNull(get(owner, "workerContinuation"))
        assertNull(get(owner, "capsule"))
        call(command, "run")
        assertEquals(0, d.factorySubmitCount)
        assertNull(d.factoryReply)
        assertNull(d.routeCommand)
        assertNull(d.finalCommand)
        assertEquals(0, f.accepted())
        assertTrue(f.retired())
    }

    @Test fun retainedCommandAfterStartThrowCannotResurrectWorkerOrRawState() {
        val d = FakeDriver().apply { workerAuto = false; startThrow = true }
        val f = Fixture(d); val owner = f.create(); f.start()
        assertNotNull(d.workerCommand)
        assertTrue(f.pco.inspect().uncertain > 0)
        assertTrue(f.retired())
        assertNull(get(owner, "workerContinuation"))
        assertNull(get(owner, "capsule"))
        d.runWorker()
        assertEquals(0, d.factorySubmitCount)
        assertNull(d.factoryReply)
        assertEquals(0, f.accepted())
    }

    @Test fun twoRetainedWorkerCommandsExecuteOnlyTheirOwnSContinuations() {
        val dx = FakeDriver().apply { workerAuto = false; routeAuto = false }
        val x = Fixture(dx); val ox = x.create(); x.start()
        val dy = FakeDriver().apply { workerAuto = false; routeAuto = false }
        val y = Fixture(dy); val oy = y.create(); y.start()
        assertNotSame(dx.workerCommand, dy.workerCommand)
        dx.runWorker()
        assertEquals(1, dx.factorySubmitCount)
        assertEquals(0, dy.factorySubmitCount)
        assertNull(dy.factoryReply)
        assertSame(oy, y.owner)
        assertNotNull(get(oy, "workerContinuation"))
        dy.runWorker()
        assertEquals(1, dy.factorySubmitCount)
        assertNotSame(dx.factoryReply, dy.factoryReply)
        assertNull(get(ox, "workerContinuation"))
        assertNull(get(oy, "workerContinuation"))
    }

    @Test fun delayedWorkerUsesCurrentOwnerDriverAndRejectsLostRawDriver() {
        val oldDriver = FakeDriver().apply { workerAuto = false }
        val f = Fixture(oldDriver); val owner = f.create(); f.start()
        val cap = requireNotNull(get(owner, "capsule"))
        set(cap, "driver", null)
        oldDriver.runWorker()
        assertEquals(0, oldDriver.factorySubmitCount)
        assertNull(oldDriver.factoryReply)
        assertTrue(f.retired())
        assertNull(get(owner, "workerContinuation"))
        assertNull(get(owner, "capsule"))
        assertEquals(0, f.accepted())
    }

    /** Count only delivery-stage parent reads; any third getter fails the test. */
    private fun finalParentSeam(f: Fixture, atSecond: () -> Unit): IntArray {
        val reads = intArrayOf(0)
        Mockito.reset(f.w)
        Mockito.`when`(f.w.parent).thenAnswer {
            reads[0]++
            if (reads[0] > 2) throw AssertionError("parent read after final seam")
            if (reads[0] == 2) atSecond()
            f.canvas
        }
        return reads
    }

    @Test fun finalBaselineReadsParentOnlyTwiceAndAcceptsOnce() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); f.create(); f.start()
        val reads = finalParentSeam(f) { }
        d.deliverArrival()
        assertEquals(2, reads[0])
        assertEquals(1, f.accepted())
        assertEquals(1, f.entered())
        d.deliverArrival()
        assertEquals(2, reads[0])
        assertEquals(1, f.accepted())
    }

    @Test fun pendingTripLossInsideLastParentDeniesFinalWithoutThirdRead() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val claim = get(owner, "claim") as LegacyHostGeneration.LaunchClaim
        val reads = finalParentSeam(f) {
            assertTrue(f.o.failPendingLaunch(claim.launchGeneration))
        }
        d.deliverArrival()
        assertEquals(2, reads[0])
        assertEquals(0, f.accepted())
        assertEquals(1, f.entered())
        assertTrue(f.retired())
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "endpointPublicationSlot"))
    }

    @Test fun hostLossInsideLastParentDeniesFinalWithoutThirdRead() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); f.create(); f.start()
        val reads = finalParentSeam(f) {
            assertEquals(LegacyHostGeneration.Result.Applied(Unit),
                f.process.markInactive(f.h) { })
        }
        d.deliverArrival()
        assertEquals(2, reads[0])
        assertEquals(0, f.accepted())
        assertTrue(f.retired())
    }

    @Test fun currentViewReplacementInsideLastParentCannotAdoptNewView() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); f.create(); f.start()
        val replacement = mock(KNNaviView::class.java)
        val reads = finalParentSeam(f) { set(f.a, "naviView", replacement) }
        d.deliverArrival()
        assertEquals(2, reads[0])
        assertSame(replacement, get(f.a, "naviView"))
        assertEquals(0, f.accepted())
        assertTrue(f.retired())
    }

    @Test fun originalSlotOrRecordLossInsideLastParentDeniesFinal() {
        for (slot in listOf(true, false)) {
            val d = FakeDriver().apply { finalAuto = false }
            val f = Fixture(d); f.create(); f.start()
            val reads = finalParentSeam(f) {
                set(f.a, if (slot) "originalRootCustodySlot" else "custodyAttachmentRecord", null)
            }
            d.deliverArrival()
            assertEquals(2, reads[0])
            assertEquals(0, f.accepted())
            assertTrue(f.retired())
            assertNull(get(f.a, "originalPairSlot"))
        }
    }

    @Test fun lineageOrViewTokenLossInsideLastParentDeniesFinal() {
        for (lineage in listOf(true, false)) {
            val d = FakeDriver().apply { finalAuto = false }
            val f = Fixture(d); f.create(); f.start()
            val reads = finalParentSeam(f) {
                if (lineage) assertNotNull(f.holder.admitInit())
                else assertTrue(f.v.beginAttachment(f.h, f.l) is
                    LegacyViewAttachmentIdentity.BeginResult.Begun)
            }
            d.deliverArrival()
            assertEquals(2, reads[0])
            assertEquals(0, f.accepted())
            assertTrue(f.retired())
        }
    }

    @Test fun fixedPreparationKeyLossInsideLastParentDeniesFinal() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val foreign = Fixture().also { it.create() }
        val otherKey = requireNotNull(get(foreign.owner!!, "key"))
        val reads = finalParentSeam(f) { set(owner, "key", otherKey) }
        d.deliverArrival()
        assertEquals(2, reads[0])
        assertEquals(0, f.accepted())
        assertTrue(f.retired())
    }

    /** The real accepted body is the only issuer; capture sees the elected RUNNING P. */
    @Test fun acceptedBodyPublishesOnceThenDisposesBeforeScopeClose() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val oldCap = requireNotNull(get(owner, "capsule"))
        val p = get(owner, "prepared") as LegacyGuidancePreparedEvidence
        val guidance = mock(KNGuidance::class.java)
        var pair: Any? = null
        var scope: Any? = null
        var getters = 0
        var sawPublished = false
        guidanceSdk.`when`<KNGuidance?> { KNSDK.sharedGuidance() }.thenAnswer {
            getters++
            assertEquals(LegacyGuidancePreparedEvidence.Phase.RUNNING, p.inspect().phase)
            pair = requireNotNull(get(f.a, "originalPairSlot"))
            scope = requireNotNull(get(f.a, "acceptedProducerSlot"))
            assertSame(pair, get(scope!!, "pair"))
            assertEquals(true, get(scope!!, "active"))
            assertEquals(true, get(scope!!, "composing"))
            assertSame(get(owner, "key"), get(pair!!, "key"))
            assertSame(get(owner, "root"), get(pair!!, "root"))
            assertSame(get(owner, "claim"), get(pair!!, "claim"))
            assertEquals(get(owner, "mode"), get(pair!!, "mode"))
            assertSame(f.w, (get(pair!!, "view") as java.lang.ref.WeakReference<*>).get())
            assertSame(d.trip, (get(pair!!, "trip") as java.lang.ref.WeakReference<*>).get())
            guidance
        }
        Mockito.reset(f.w)
        Mockito.`when`(f.w.parent).thenAnswer {
            if (get(f.a, "endpointPublicationSlot") != null) {
                sawPublished = true
                assertEquals(true, get(scope!!, "active"))
                assertEquals(true, get(scope!!, "composing"))
            }
            f.canvas
        }
        d.deliverArrival()
        assertEquals(1, f.accepted())
        assertEquals(true, get(owner, "assemblyAttempted"))
        assertEquals(LegacyGuidancePreparedEvidence.Phase.TRANSFERRED, p.inspect().phase)
        assertEquals(1, getters)
        assertTrue(sawPublished)
        assertEquals(LegacyGuidancePreparedEvidence.Phase.TRANSFERRED, p.inspect().phase)
        assertEquals(true, get(pair!!, "publicationUsed"))
        assertEquals(false, get(scope!!, "active"))
        assertEquals(false, get(scope!!, "composing"))
        assertEquals(true, get(owner, "rawConsumed"))
        assertNull(get(owner, "capsule"))
        for (name in listOf("activity", "observation", "view", "driver", "inputs", "trip"))
            assertNull(get(oldCap, name))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "originalRootCustodySlot"))
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
        assertTrue(f.c.inspect().preparationDisarmed)
        assertNotEquals("NO_CLAIM", (get(owner, "hostCleanupResult") as? Enum<*>)?.name)
        call(owner, "acceptedFinalBody") // no active visit, count cannot remint
        assertEquals(1, f.accepted())
        assertEquals(1, getters)
        assertNull(get(f.a, "originalPairSlot"))
    }

    @Test fun occupiedPairScopeOrEndpointNeverReplacesForeignSlot() {
        for (slot in listOf("originalPairSlot", "acceptedProducerSlot", "endpointPublicationSlot")) {
            val d = FakeDriver().apply { finalAuto = false }
            val f = Fixture(d); val owner = f.create(); f.start()
            val foreign: Any = when (slot) {
                "endpointPublicationSlot" -> mock(LegacyGuidanceHostIngress::class.java)
                else -> {
                    val pair = make("OriginalPair", get(owner, "key"), get(owner, "root"),
                        get(owner, "claim"), get(owner, "mode"),
                        java.lang.ref.WeakReference(f.w), java.lang.ref.WeakReference(d.trip))
                    if (slot == "originalPairSlot") pair else make("AcceptedLaunchScope", pair)
                }
            }
            set(f.a, slot, foreign)
            d.deliverArrival()
            assertEquals(1, f.accepted())
            assertSame(foreign, get(f.a, slot))
            assertNull(get(owner, "capsule"))
            guidanceSdk.verifyNoInteractions()
        }
    }

    @Test fun preclaimedPRefusesWithoutGuidanceOrPairRetry() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val p = get(owner, "prepared") as LegacyGuidancePreparedEvidence
        assertTrue(p.claimAssembly() is LegacyGuidancePreparedEvidence.ClaimResult.Claimed)
        d.deliverArrival()
        assertEquals(1, f.accepted())
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        guidanceSdk.verifyNoInteractions()
    }

    @Test fun missingOrThrowingGuidanceClosesExactNoEntryScope() {
        for (throwing in listOf(false, true)) {
            val d = FakeDriver().apply { finalAuto = false }
            val f = Fixture(d); val owner = f.create(); f.start()
            var reads = 0
            guidanceSdk.`when`<KNGuidance?> { KNSDK.sharedGuidance() }.thenAnswer {
                reads++
                if (throwing) throw IllegalStateException("controlled getter")
                null
            }
            assertEquals(0, reads)
            assertEquals(LegacyGuidancePreparedEvidence.Phase.READY,
                (get(owner, "prepared") as LegacyGuidancePreparedEvidence).inspect().phase)
            d.deliverArrival()
            assertEquals(1, f.accepted())
            assertEquals(1, reads)
            assertEquals(LegacyGuidancePreparedEvidence.Phase.TERMINAL,
                (get(owner, "prepared") as LegacyGuidancePreparedEvidence).inspect().phase)
            assertNull(get(f.a, "originalPairSlot"))
            assertNull(get(f.a, "acceptedProducerSlot"))
            assertNull(get(f.a, "endpointPublicationSlot"))
            assertTrue(f.c.inspect().preparationDisarmed)
            guidanceSdk.reset()
        }
    }

    @Test fun guidanceGetterReentryCannotReplaceFixedView() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val other = mock(KNNaviView::class.java)
        var reads = 0
        guidanceSdk.`when`<KNGuidance?> { KNSDK.sharedGuidance() }.thenAnswer {
            reads++
            assertEquals(LegacyGuidancePreparedEvidence.Phase.RUNNING,
                (get(owner, "prepared") as LegacyGuidancePreparedEvidence).inspect().phase)
            set(f.a, "naviView", other)
            mock(KNGuidance::class.java)
        }
        assertSame(f.w, get(f.a, "naviView"))
        d.deliverArrival()
        assertEquals(1, f.accepted())
        assertEquals(1, reads)
        assertSame(other, get(f.a, "naviView"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertNull(get(f.a, "originalPairSlot"))
        assertTrue(f.c.inspect().preparationDisarmed)
    }

    @Test fun transferredCapsuleNullStillRetiresExactHostDebtAndSlot() {
        val f = Fixture(FakeDriver().apply { finalAuto = false })
        val owner = f.create(); f.start()
        val oldCap = requireNotNull(get(owner, "capsule"))
        set(owner, "capsule", null)
        set(owner, "rawConsumed", true)
        oldCap.javaClass.getDeclaredMethod("clear").apply { isAccessible = true }.invoke(oldCap)
        call(owner, "retire")
        assertTrue(f.retired())
        assertNull(get(f.a, "originalRootCustodySlot"))
        assertNotNull(f.debt())
        assertNotNull(get(owner, "hostCleanupResult"))
        assertTrue(f.c.inspect().preparationDisarmed)
        assertNull(get(owner, "capsule"))
    }

    @Test fun attachedFallbackRetireDetachesBeforeHostCleanup() {
        val f = Fixture(FakeDriver().apply { finalAuto = false })
        val owner = f.create(); f.start()
        val endpoint = mock(LegacyGuidanceHostIngress::class.java)
        val claim = get(owner, "claim") as LegacyHostGeneration.LaunchClaim
        var pendingAtDetach = false
        Mockito.`when`(endpoint.detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE))
            .thenAnswer {
                pendingAtDetach = f.o.isCurrentPendingLaunch(claim.launchGeneration, f.driver.trip)
                LegacyGuidanceHostIngress.DetachReport(true,
                    LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)
            }
        set(owner, "composeEndpoint", endpoint)
        set(f.a, "endpointPublicationSlot", endpoint)
        call(owner, "retire")
        assertTrue(pendingAtDetach)
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertNotNull(get(owner, "hostCleanupResult"))
        assertTrue(f.retired())
    }

    @Test fun consumedRawNeverReturnsToOwnerOnPrepublicationLoss() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val oldCap = requireNotNull(get(owner, "capsule"))
        val p = get(owner, "prepared") as LegacyGuidancePreparedEvidence
        val guidance = mock(KNGuidance::class.java)
        var reads = 0
        guidanceSdk.`when`<KNGuidance?> { KNSDK.sharedGuidance() }.thenAnswer { reads++; guidance }
        Mockito.reset(f.w)
        var lost = false
        Mockito.`when`(f.w.parent).thenAnswer {
            if (!lost && get(owner, "rawConsumed") == true &&
                get(f.a, "endpointPublicationSlot") == null) {
                lost = true
                f.process.markInactive(f.h) { }
            }
            f.canvas
        }
        d.deliverArrival()
        assertEquals(1, f.accepted())
        assertEquals(1, reads)
        assertTrue(lost)
        assertEquals(LegacyGuidancePreparedEvidence.Phase.TRANSFERRED, p.inspect().phase)
        assertNull(get(owner, "capsule"))
        assertNull(get(oldCap, "view"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertTrue(f.c.inspect().preparationDisarmed)
    }

    @Test fun postpublicationLossDropsEndpointWithoutResettingPairLatch() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val guidance = mock(KNGuidance::class.java)
        var pair: Any? = null
        guidanceSdk.`when`<KNGuidance?> { KNSDK.sharedGuidance() }.thenAnswer {
            pair = requireNotNull(get(f.a, "originalPairSlot"))
            guidance
        }
        Mockito.reset(f.w)
        var lost = false
        Mockito.`when`(f.w.parent).thenAnswer {
            if (!lost && get(f.a, "endpointPublicationSlot") != null) {
                lost = true
                f.process.markInactive(f.h) { }
            }
            f.canvas
        }
        d.deliverArrival()
        assertEquals(1, f.accepted())
        assertTrue(lost)
        assertEquals(true, get(pair!!, "publicationUsed"))
        assertEquals(true, get(owner, "rawConsumed"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(owner, "capsule"))
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
    }

    @Test fun oldAcceptedCleanupNeverClearsForeignSuccessorSlots() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val successorPair = make("OriginalPair", get(owner, "key"), get(owner, "root"),
            get(owner, "claim"), get(owner, "mode"),
            java.lang.ref.WeakReference(f.w), java.lang.ref.WeakReference(d.trip))
        val successorScope = make("AcceptedLaunchScope", successorPair)
        val successorEndpoint = mock(LegacyGuidanceHostIngress::class.java)
        guidanceSdk.`when`<KNGuidance?> { KNSDK.sharedGuidance() }.thenAnswer {
            set(f.a, "originalPairSlot", successorPair)
            set(f.a, "acceptedProducerSlot", successorScope)
            set(f.a, "endpointPublicationSlot", successorEndpoint)
            mock(KNGuidance::class.java)
        }
        assertNull(get(f.a, "originalPairSlot"))
        d.deliverArrival()
        assertEquals(1, f.accepted())
        assertSame(successorPair, get(f.a, "originalPairSlot"))
        assertSame(successorScope, get(f.a, "acceptedProducerSlot"))
        assertSame(successorEndpoint, get(f.a, "endpointPublicationSlot"))
        assertEquals(false, get(successorPair, "publicationUsed"))
        assertNull(get(owner, "capsule"))
        assertTrue(f.retired())
    }

    /** Models the post-reserve boundary; allocation-throw origin is source-proven only. */
    @Test fun modeledReserveUnknownRetiresExactLocalDebtWithoutBindingRecovery() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val p = get(owner, "prepared") as LegacyGuidancePreparedEvidence
        set(p, "phase", LegacyGuidancePreparedEvidence.Phase.TERMINAL)
        set(p, "terminalOutcome", LegacyGuidancePreparedEvidence.TerminalOutcome.RESERVE_UNKNOWN)
        val pair = make("OriginalPair", get(owner, "key"), get(owner, "root"),
            get(owner, "claim"), get(owner, "mode"),
            java.lang.ref.WeakReference(f.w), java.lang.ref.WeakReference(d.trip))
        val scope = make("AcceptedLaunchScope", pair)
        set(scope, "active", true)
        set(scope, "composing", true)
        set(owner, "issuedPair", pair)
        set(owner, "issuedScope", scope)
        set(f.a, "originalPairSlot", pair)
        set(f.a, "acceptedProducerSlot", scope)
        call(owner, "retire")
        assertEquals(LegacyGuidancePreparedEvidence.TerminalOutcome.RESERVE_UNKNOWN,
            p.inspect().terminalOutcome)
        assertNull(get(owner, "composeBinding"))
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertEquals(false, get(scope, "active"))
        assertEquals(false, get(scope, "composing"))
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
        assertTrue(f.c.inspect().preparationDisarmed)
        assertNotNull(get(owner, "hostCleanupResult"))
        guidanceSdk.verifyNoInteractions()
    }

    @Test fun testSideStaticGetterIsInterceptedWithoutRealSdk() {
        val exact = mock(KNGuidance::class.java)
        guidanceSdk.`when`<KNGuidance?> { KNSDK.sharedGuidance() }.thenReturn(exact)
        assertSame(exact, KNSDK.sharedGuidance())
        guidanceSdk.verify({ KNSDK.sharedGuidance() }, Mockito.times(1))
    }

    @Test fun fixedAcceptedSourceFreshnessCanBeProbedBeforeFinalArrival() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); val owner = f.create(); f.start()
        val x = requireNotNull(call(owner, "acceptedContext"))
        val pair = make("OriginalPair", get(owner, "key"), get(owner, "root"),
            get(owner, "claim"), get(owner, "mode"),
            java.lang.ref.WeakReference(f.w), java.lang.ref.WeakReference(d.trip))
        val scope = make("AcceptedLaunchScope", pair)
        set(f.a, "originalPairSlot", pair)
        set(f.a, "acceptedProducerSlot", scope)
        set(scope, "active", true)
        set(scope, "composing", true)
        assertTrue(call(owner, "acceptedNoWidget", x, pair, scope) as Boolean)
        assertTrue(call(owner, "acceptedSourceFresh", x, pair, scope, false) as Boolean)
    }
}
