package com.rainbowphone89.asra.action

import android.widget.FrameLayout
import com.kakaomobility.knsdk.common.objects.KNError
import com.kakaomobility.knsdk.guidance.knguidance.KNDriveGuidance
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_CitsGuideDelegate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_GuideStateDelegate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_LocationGuideDelegate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_RouteGuideDelegate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_SafetyGuideDelegate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_VoiceGuideDelegate
import com.kakaomobility.knsdk.trip.kntrip.KNTrip
import com.kakaomobility.knsdk.trip.kntrip.knroute.KNRoute
import com.kakaomobility.knsdk.ui.view.KNNaviView
import com.rainbowphone89.asra.MainActivity
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import java.lang.reflect.Proxy
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Modifier

/** Real dormant owner and Pco/S/P/H/L/V/O/C, with only SDK transport supplied by a fake. */
@RunWith(RobolectricTestRunner::class)
class OriginalRootLaunchCustodyTest {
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
    private val accessType get() = type("AcceptedGuidanceAccess")
    private val ownerType get() = type("OriginalRootLaunchCustody")
    private fun boundaryRead(owner: Any): KNDriveGuidance? =
        accessType.getDeclaredMethod("read").apply { isAccessible = true }
            .invoke(requireNotNull(get(owner, "guidanceAccess"))) as KNDriveGuidance?

    private class GuidanceFake(
        var result: KNDriveGuidance? = null,
        var failure: Throwable? = null,
        var mutation: (() -> Unit)? = null,
    ) {
        var reads = 0
            private set
        fun proxy(access: Class<*>): Any = Proxy.newProxyInstance(access.classLoader,
            arrayOf(access)) { self, method, args ->
            when (method.name) {
                "read" -> {
                    require(args == null || args.isEmpty())
                    reads++
                    mutation?.invoke()
                    failure?.let { throw it }
                    result
                }
                "toString" -> "fixture-local accepted guidance access"
                "hashCode" -> System.identityHashCode(self)
                "equals" -> self === args?.singleOrNull()
                else -> error("Unexpected access operation: ${method.name}")
            }
        }
    }
    /** Stateful six typed SDK properties, local to each accepted-owner test. */
    private class TypedGuidance {
        val guidance = Mockito.mock(KNDriveGuidance::class.java)
        var state: KNGuidance_GuideStateDelegate? = null
        var location: KNGuidance_LocationGuideDelegate? = null
        var route: KNGuidance_RouteGuideDelegate? = null
        var safety: KNGuidance_SafetyGuideDelegate? = null
        var voice: KNGuidance_VoiceGuideDelegate? = null
        var cits: KNGuidance_CitsGuideDelegate? = null
        var onAccess: (() -> Unit)? = null
        var onStateWrite: ((KNGuidance_GuideStateDelegate?) -> Unit)? = null
        var stateRead: ((KNGuidance_GuideStateDelegate?) -> KNGuidance_GuideStateDelegate?)? = null
        var ownWrites = 0
        init {
            Mockito.doAnswer { onAccess?.invoke(); stateRead?.invoke(state) ?: state }
                .`when`(guidance).guideStateDelegate
            Mockito.doAnswer { onAccess?.invoke(); state = it.getArgument(0);
                if (state != null) ownWrites++; onStateWrite?.invoke(state); null }
                .`when`(guidance).guideStateDelegate = Mockito.nullable(KNGuidance_GuideStateDelegate::class.java)
            Mockito.doAnswer { onAccess?.invoke(); location }
                .`when`(guidance).locationGuideDelegate
            Mockito.doAnswer { onAccess?.invoke(); location = it.getArgument(0); null }
                .`when`(guidance).locationGuideDelegate = Mockito.nullable(KNGuidance_LocationGuideDelegate::class.java)
            Mockito.doAnswer { onAccess?.invoke(); route }
                .`when`(guidance).routeGuideDelegate
            Mockito.doAnswer { onAccess?.invoke(); route = it.getArgument(0); null }
                .`when`(guidance).routeGuideDelegate = Mockito.nullable(KNGuidance_RouteGuideDelegate::class.java)
            Mockito.doAnswer { onAccess?.invoke(); safety }
                .`when`(guidance).safetyGuideDelegate
            Mockito.doAnswer { onAccess?.invoke(); safety = it.getArgument(0); null }
                .`when`(guidance).safetyGuideDelegate = Mockito.nullable(KNGuidance_SafetyGuideDelegate::class.java)
            Mockito.doAnswer { onAccess?.invoke(); voice }
                .`when`(guidance).voiceGuideDelegate
            Mockito.doAnswer { onAccess?.invoke(); voice = it.getArgument(0); null }
                .`when`(guidance).voiceGuideDelegate = Mockito.nullable(KNGuidance_VoiceGuideDelegate::class.java)
            Mockito.doAnswer { onAccess?.invoke(); cits }
                .`when`(guidance).citsGuideDelegate
            Mockito.doAnswer { onAccess?.invoke(); cits = it.getArgument(0); null }
                .`when`(guidance).citsGuideDelegate = Mockito.nullable(KNGuidance_CitsGuideDelegate::class.java)
        }
        fun values() = listOf(state, location, route, safety, voice, cits)
    }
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

    private inner class Fixture(val driver: FakeDriver = FakeDriver(),
                                val guidanceFake: GuidanceFake = GuidanceFake()) {
        val guidanceProxy = guidanceFake.proxy(accessType)
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("D214")
        val w = mock(KNNaviView::class.java)
        val canvas = mock(FrameLayout::class.java)
        val context = LegacyGuidanceProcessContext.isolatedForTest()
        val custody = LegacyActivityHostCustody.attachOriginal(context, a, o)
        val process = context.hostOwner
        val h = custody.generation
        val holder = context.lineageHolder
        val presentation = LegacySdkInitPresentationCustody.bindOriginal(custody, a, o)
        val guard = LegacyViewMutationExclusion()
        var r = presentation.begin()!!
        var g = guard.tryAcquire()!!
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
            assertTrue(call(a, "beginDormantCustodyAttachment", custody, presentation, r, guard, g, l, v) as Boolean)
            val pending = requireNotNull(get(a, "pendingCustodyAttachment"))
            assertTrue(call(a, "bindDormantCustodyAttachmentView", pending, w) as Boolean)
            assertTrue(call(a, "finishDormantCustodyAttachment") as Boolean)
            assertTrue(presentation.retireExact(r))
            assertTrue(guard.releaseExact(g))
        }
        fun create(): Any = createWithGuidanceAccess(guidanceProxy)
        fun createViaOuterFactory(): Any {
            val result = call(a, "createDormantOriginalRootCustody", c, pco, driver.instance,
                LegacyGuidanceOwnership.Mode.INIT, inputs)
            owner = requireNotNull(result)
            return result
        }
        fun createWithGuidanceAccess(fake: Any): Any {
            assertTrue(accessType.isInstance(fake))
            val companion = ownerType.getDeclaredField("Companion").apply { isAccessible = true }.get(null)
            val method = companion.javaClass.getDeclaredMethod("create",
                MainActivity::class.java, type("CustodyAttachmentRecord"),
                LegacyGuidanceOwnership::class.java, AppWideFactoryAdmission::class.java,
                type("OriginalLaunchCustodyDriver"), LegacyGuidanceOwnership.Mode::class.java,
                type("CustodyLaunchInputs"), accessType).apply { isAccessible = true }
            owner = requireNotNull(method.invoke(companion, a,
                requireNotNull(get(a, "custodyAttachmentRecord")), c, pco,
                driver.instance, LegacyGuidanceOwnership.Mode.INIT, inputs, fake))
            return requireNotNull(owner)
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
        beginReplacement(f)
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
        beginReplacement(f)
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
        beginReplacement(f)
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
        beginReplacement(f)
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
        // Test-owned outer delivery ends before the later independent interval.
        if (f.guard.owns(f.g)) assertTrue(f.guard.releaseExact(f.g))
        f.presentation.retireExact(f.r)
        f.r = f.presentation.begin()!!
        f.g = f.guard.tryAcquire()!!
        assertTrue(call(f.a, "beginDormantCustodyAttachment",
            f.custody, f.presentation, f.r, f.guard, f.g, f.l, f.v) as Boolean)
        val pending = requireNotNull(get(f.a, "pendingCustodyAttachment"))
        assertTrue(call(f.a, "bindDormantCustodyAttachmentView", pending, f.w) as Boolean)
        return pending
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

    @Test fun removedSecondParentSeamCannotThrowAfterCommit() {
        val f = Fixture(); beginReplacement(f)
        var reads = 0
        Mockito.`when`(f.w.parent).thenAnswer {
            if (++reads == 2) throw IllegalStateException("forbidden postcommit parent")
            assertNull(f.v.currentToken())
            f.canvas
        }
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        assertEquals(1, reads)
        assertNotNull(f.v.currentToken())
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNotNull(get(f.a, "custodyAttachmentRecord"))
        assertTrue(f.guard.owns(f.g))
        assertTrue(f.presentation.matches(f.r, f.custody, f.a, f.o))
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

    @Test fun removedSecondParentSeamCannotIntroducePostcommitHostLoss() {
        val f = Fixture(); beginReplacement(f)
        var reads = 0
        Mockito.`when`(f.w.parent).thenAnswer {
            if (++reads == 2) f.process.markInactive(f.h) { }
            f.canvas
        }
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        assertEquals(1, reads)
        assertNotNull(f.v.currentToken())
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertNotNull(get(f.a, "custodyAttachmentRecord"))
        assertEquals(LegacyHostGeneration.Effect.CURRENT,
            f.process.effectAtDelivery(f.h, null, null, f.a, f.o))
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
        Mockito.`when`(f.w.parent).thenThrow(IllegalStateException("old parent failure"))
        assertFalse(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        assertFalse(f.v.matchesPending(oldAttempt, f.h, f.l))
        Mockito.reset(f.w)
        Mockito.`when`(f.w.parent).thenReturn(f.canvas)
        val next = beginReplacement(f)
        call(f.a, "cleanupDormantCustodyAttachment", old, null, f.w)
        assertSame(next, get(f.a, "pendingCustodyAttachment"))
        assertTrue(f.v.matchesPending(
            get(next, "attempt") as LegacyViewAttachmentIdentity.Attempt, f.h, f.l))
        assertNull(get(f.a, "custodyAttachmentRecord"))
        assertSame(f.w, get(f.a, "naviView"))
    }

    @Test fun staleReturnedTokenCleanupPreservesNewTokenAndRecord() {
        val f = Fixture(); val old = beginReplacement(f)
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        val oldToken = requireNotNull(f.v.currentToken())
        beginReplacement(f)
        assertTrue(call(f.a, "finishDormantCustodyAttachment") as Boolean)
        val next = requireNotNull(get(f.a, "custodyAttachmentRecord"))
        val token = get(next, "token") as LegacyViewAttachmentIdentity.Token
        call(f.a, "cleanupDormantCustodyAttachment", old, oldToken, f.w)
        assertSame(next, get(f.a, "custodyAttachmentRecord"))
        assertNull(get(f.a, "pendingCustodyAttachment"))
        assertSame(f.w, get(f.a, "naviView"))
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
        beginReplacement(f)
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
    private fun finalParentSeam(f: Fixture, allowedReads: Int = 2,
                                atSecond: () -> Unit): IntArray {
        val reads = intArrayOf(0)
        Mockito.reset(f.w)
        Mockito.`when`(f.w.parent).thenAnswer {
            reads[0]++
            if (reads[0] > allowedReads) throw AssertionError("unexpected parent read")
            if (reads[0] == 2) atSecond()
            f.canvas
        }
        return reads
    }

    @Test fun finalBaselineReadsParentOnlyTwiceAndAcceptsOnce() {
        val d = FakeDriver().apply { finalAuto = false }
        val f = Fixture(d); f.create(); f.start()
        val reads = finalParentSeam(f, allowedReads = 3) { }
        d.deliverArrival()
        // Two original final reads and one new accepted-source pre-read.
        assertEquals(3, reads[0])
        assertEquals(1, f.guidanceFake.reads)
        assertEquals(1, f.accepted())
        assertEquals(1, f.entered())
        d.deliverArrival()
        assertEquals(3, reads[0])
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
    @Test fun productionFactoryFixesRealAccessWithoutCallingGetter() {
        val owner = Fixture().createViaOuterFactory()
        val access = requireNotNull(get(owner, "guidanceAccess"))
        assertSame(type("RealAcceptedGuidanceAccess").getDeclaredField("INSTANCE")
            .apply { isAccessible = true }.get(null), access)
    }

    @Test fun outerFactoryKeepsExactFiveArgumentsAndHasNoSourceSelectionOverload() {
        val methods = MainActivity::class.java.declaredMethods
            .filter { it.name == "createDormantOriginalRootCustody" }
        assertEquals(1, methods.size)
        assertEquals(listOf(LegacyGuidanceOwnership::class.java,
            AppWideFactoryAdmission::class.java, type("OriginalLaunchCustodyDriver"),
            LegacyGuidanceOwnership.Mode::class.java, type("CustodyLaunchInputs")),
            methods.single().parameterTypes.toList())
    }

    @Test fun coreCreateRequiresAccessAndStoresExactPrivateFake() {
        val f = Fixture()
        val fake = GuidanceFake()
        val proxy = fake.proxy(accessType)
        val owner = f.createWithGuidanceAccess(proxy)
        assertSame(proxy, get(owner, "guidanceAccess"))
        assertEquals(0, fake.reads)
        val companion = ownerType.getDeclaredField("Companion").apply { isAccessible = true }.get(null)
        val methods = companion.javaClass.declaredMethods.filter { it.name == "create" }
        assertEquals(1, methods.size)
        assertEquals(listOf(MainActivity::class.java, type("CustodyAttachmentRecord"),
            LegacyGuidanceOwnership::class.java, AppWideFactoryAdmission::class.java,
            type("OriginalLaunchCustodyDriver"), LegacyGuidanceOwnership.Mode::class.java,
            type("CustodyLaunchInputs"), accessType), methods.single().parameterTypes.toList())
    }

    @Test fun exactConcreteGuidanceResultReturnsOnceByDeliberateFakeRead() {
        val f = Fixture()
        val exact = mock(KNDriveGuidance::class.java)
        val fake = GuidanceFake(result = exact)
        val owner = f.createWithGuidanceAccess(fake.proxy(accessType))
        assertEquals(0, fake.reads)
        assertSame(exact, boundaryRead(owner))
        assertEquals(1, fake.reads)
    }

    @Test fun nullTransportResultReturnsOnce() {
        val f = Fixture()
        val fake = GuidanceFake()
        val owner = f.createWithGuidanceAccess(fake.proxy(accessType))
        assertEquals(0, fake.reads)
        assertNull(boundaryRead(owner))
        assertEquals(1, fake.reads)
    }

    @Test fun ordinaryTransportThrowPropagatesExactCause() {
        val f = Fixture()
        val exception = IllegalStateException("controlled accepted guidance")
        val fake = GuidanceFake(failure = exception)
        val owner = f.createWithGuidanceAccess(fake.proxy(accessType))
        assertEquals(0, fake.reads)
        val reflected = try {
            boundaryRead(owner)
            null
        } catch (e: InvocationTargetException) { e }
        assertNotNull(reflected)
        assertSame(exception, reflected!!.cause)
        assertEquals("controlled accepted guidance", reflected.cause!!.message)
        assertEquals(1, fake.reads)
    }

    @Test fun createReadZeroAcceptedCaptureOnceAndRetireNoAdditionalRead() {
        val f = Fixture()
        val owner = f.create()
        assertEquals(0, f.guidanceFake.reads)
        f.start()
        assertEquals(1, f.guidanceFake.reads)
        call(owner, "retire")
        assertEquals(1, f.guidanceFake.reads)
    }

    @Test fun fakeMutationIsSynchronousAndResultIdentitySurvives() {
        val f = Fixture()
        val exact = mock(KNDriveGuidance::class.java)
        var witness = 0
        val fake = GuidanceFake(result = exact, mutation = { witness++ })
        val owner = f.createWithGuidanceAccess(fake.proxy(accessType))
        assertEquals(0, witness)
        assertEquals(0, fake.reads)
        assertSame(exact, boundaryRead(owner))
        assertEquals(1, witness)
        assertEquals(1, fake.reads)
    }

    @Test fun accessDeclaresOnlyExactZeroArgumentConcreteRead() {
        assertTrue(accessType.isInterface)
        assertTrue(Modifier.isStatic(accessType.modifiers))
        val operations = accessType.declaredMethods.filterNot { it.isSynthetic }
        assertEquals(listOf("read"), operations.map { it.name })
        assertEquals(0, operations.single().parameterCount)
        assertSame(KNDriveGuidance::class.java, operations.single().returnType)
    }

    @Test fun realAccessAndOwnerHaveNoGuidanceResultOrMutableProviderField() {
        val real = type("RealAcceptedGuidanceAccess")
        assertEquals(listOf("INSTANCE"), real.declaredFields.filterNot { it.isSynthetic }
            .map { it.name })
        val field = ownerType.getDeclaredField("guidanceAccess")
        assertTrue(Modifier.isPrivate(field.modifiers))
        assertTrue(Modifier.isFinal(field.modifiers))
        assertSame(accessType, field.type)
        assertEquals(1, ownerType.declaredFields.count { it.type == accessType })
        assertEquals(0, ownerType.declaredFields.count { it.type == KNDriveGuidance::class.java })
        assertFalse(ownerType.declaredMethods.any {
            it.name.startsWith("setGuidanceAccess") || it.name == "readGuidanceAccess"
        })
    }

    @Test fun acceptedFinalIsDiagnosticAndNullCaptureClosesLexicalAttempt() {
        val f = Fixture()
        val owner = f.create()
        f.start()
        assertEquals(1, f.accepted())
        assertEquals(1, f.guidanceFake.reads)
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertEquals(LegacyGuidancePreparedEvidence.TerminalOutcome.PRE_SEAL,
            (get(owner, "prepared") as LegacyGuidancePreparedEvidence).inspect().terminalOutcome)
        call(owner, "retire")
        assertEquals(1, f.guidanceFake.reads)
    }

    private fun ownPair(f: Fixture, owner: Any): Any = make("OriginalPair",
        requireNotNull(get(owner, "attachment")),
        requireNotNull(get(owner, "key")), requireNotNull(get(owner, "root")),
        requireNotNull(get(owner, "claim")), LegacyGuidanceOwnership.Mode.INIT,
        java.lang.ref.WeakReference(f.w), java.lang.ref.WeakReference(f.driver.trip))

    @Test fun acceptedSourceClaimsBeforeOneReadInstallsArmsAndTransfersAttached() {
        val typed = TypedGuidance()
        val f = Fixture(guidanceFake = GuidanceFake(result = typed.guidance))
        val owner = f.create()
        val cap = requireNotNull(get(owner, "capsule"))
        var phaseAtRead: LegacyGuidancePreparedEvidence.Phase? = null
        var pairAtRead: Any? = null
        var scopeAtRead: Any? = null
        var activeAtRead = false
        var composingAtRead = false
        val slotWindows = mutableListOf<Pair<Boolean, Boolean>>()
        var endpoint: Any? = null
        f.guidanceFake.mutation = {
            phaseAtRead = (get(owner, "prepared") as LegacyGuidancePreparedEvidence).inspect().phase
            pairAtRead = get(f.a, "originalPairSlot")
            scopeAtRead = get(f.a, "acceptedProducerSlot")
            activeAtRead = scopeAtRead?.let { get(it, "active") as Boolean } == true
            composingAtRead = scopeAtRead?.let { get(it, "composing") as Boolean } == true
        }
        typed.onAccess = {
            val current = get(f.a, "acceptedProducerSlot")
            slotWindows += Pair(current?.let { get(it, "active") as Boolean } == true,
                current?.let { get(it, "composing") as Boolean } == true)
        }
        Mockito.reset(f.w)
        Mockito.`when`(f.w.parent).thenAnswer {
            get(f.a, "endpointPublicationSlot")?.let { endpoint = it }
            f.canvas
        }
        f.start()
        val pair = requireNotNull(pairAtRead)
        val scope = requireNotNull(scopeAtRead)
        assertEquals(LegacyGuidancePreparedEvidence.Phase.RUNNING, phaseAtRead)
        assertTrue(activeAtRead)
        assertTrue(composingAtRead)
        assertSame(pair, get(scope, "pair"))
        assertSame(get(owner, "key"), get(pair, "key"))
        assertSame(get(owner, "root"), get(pair, "root"))
        assertSame(get(owner, "claim"), get(pair, "claim"))
        assertEquals(LegacyGuidanceOwnership.Mode.INIT, get(pair, "mode"))
        assertSame(f.w, (get(pair, "view") as java.lang.ref.WeakReference<*>).get())
        assertSame(f.driver.trip, (get(pair, "trip") as java.lang.ref.WeakReference<*>).get())
        assertEquals(1, f.accepted())
        assertEquals(1, f.guidanceFake.reads)
        assertEquals(LegacyGuidancePreparedEvidence.Phase.TRANSFERRED,
            (get(owner, "prepared") as LegacyGuidancePreparedEvidence).inspect().phase)
        assertEquals(true, get(owner, "rawConsumed"))
        assertNull(get(owner, "capsule"))
        assertNull(get(cap, "activity"))
        assertNull(get(cap, "observation"))
        assertNull(get(cap, "view"))
        assertNull(get(cap, "driver"))
        assertNull(get(cap, "trip"))
        assertEquals(true, get(pair, "publicationUsed"))
        val attached = requireNotNull(endpoint)
        assertNotNull((get(attached, "capsule") as java.util.concurrent.atomic.AtomicReference<*>).get())
        assertEquals(false, get(owner, "endpointDisposalAttempted"))
        assertEquals(false, get(owner, "endpointDispositionConfirmed"))
        assertEquals("ONWARD_ARMED_TRANSFERRED", (get(owner, "cleanupDisposition") as Enum<*>).name)
        assertNull(get(owner, "composeEndpoint"))
        assertNull(get(owner, "hostCleanupDebt"))
        assertFalse(get(owner, "cleanupUnresolved") as Boolean)
        assertTrue(slotWindows.isNotEmpty())
        assertTrue(slotWindows.all { it.first && !it.second })
        assertEquals(6, typed.values().filterNotNull().size)
        val proxy = requireNotNull(typed.state)
        assertTrue(proxy is LegacyGuidanceDelegateProxy)
        assertTrue(typed.values().all { it === proxy })
        assertEquals(1, typed.ownWrites)
        val binding = (attached as LegacyGuidanceHostIngress).weakIngress.binding
        assertSame(binding, (proxy as LegacyGuidanceDelegateProxy).binding)
        assertSame(attached.weakIngress.proxyKey, proxy.proxyKey)
        val epoch = binding.epoch.inspect()
        assertTrue(epoch.installComplete)
        assertTrue(epoch.armed)
        assertFalse(epoch.revoked)
        assertFalse(epoch.cleanupFailed)
        assertEquals(LegacyGuidanceDelegateEpoch.Start.UNCLAIMED, epoch.start)
        assertNull(binding.epoch.claimFirstStart())
        assertEquals(false, get(scope, "active"))
        assertEquals(false, get(scope, "composing"))
        assertSame(pair, get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertSame(attached, get(f.a, "endpointPublicationSlot"))
        assertNull(get(f.a, "originalRootCustodySlot"))
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
        assertFalse(f.c.inspect().preparationDisarmed)
        assertFalse(f.c.inspect().reuseConsumed)
        assertFalse(f.c.inspect().cleanupFailed)
        assertTrue(f.h.inspect().claimPresent)
        assertEquals("ONWARD_NOT_OWNER", f.drain())
        call(owner, "retire")
        call(owner, "disposeOwnEndpoint", f.a)
        assertEquals("ONWARD_NOT_OWNER", f.drain())
        assertSame(pair, get(f.a, "originalPairSlot"))
        assertSame(attached, get(f.a, "endpointPublicationSlot"))
        assertTrue(typed.values().all { it === proxy })
        assertTrue(f.h.inspect().claimPresent)
        assertFalse(f.c.inspect().preparationDisarmed)
        assertEquals(1, f.guidanceFake.reads)
        assertEquals(0, ownerType.declaredFields.count {
            LegacyGuidanceDelegateSlots.SlotPort::class.java.isAssignableFrom(it.type) ||
                it.type == LegacyGuidanceDelegateProxy::class.java ||
                it.type == LegacyGuidanceDelegateEpoch.InstallReceipt::class.java
        })
        val successorPair = ownPair(f, owner)
        val successorEndpoint = mock(LegacyGuidanceHostIngress::class.java)
        set(f.a, "originalPairSlot", successorPair)
        set(f.a, "endpointPublicationSlot", successorEndpoint)
        call(owner, "retire")
        call(owner, "disposeOwnEndpoint", f.a)
        assertEquals("ONWARD_NOT_OWNER", f.drain())
        assertSame(successorPair, get(f.a, "originalPairSlot"))
        assertSame(successorEndpoint, get(f.a, "endpointPublicationSlot"))
        assertTrue(typed.values().all { it === proxy })
    }

    @Test fun armedPreEntryCallbackAfterHandoffDeniesEffectsWithoutOldOwnerCleanup() {
        val typed = TypedGuidance()
        val f = Fixture(guidanceFake = GuidanceFake(result = typed.guidance))
        val owner = f.create()
        f.start()
        val endpoint = get(f.a, "endpointPublicationSlot") as LegacyGuidanceHostIngress
        val proxy = typed.state as LegacyGuidanceDelegateProxy
        assertTrue(endpoint.weakIngress.binding.epoch.inspect().armed)
        proxy.guidanceGuideStarted(typed.guidance)
        assertTrue(endpoint.weakIngress.detached.get())
        assertEquals(LegacyGuidanceDelegateEpoch.Start.UNCLAIMED,
            endpoint.weakIngress.binding.epoch.inspect().start)
        assertTrue(f.c.inspect().cleanupFailed)
        assertFalse(f.c.inspect().reuseConsumed)
        call(owner, "retire")
        call(owner, "disposeOwnEndpoint", f.a)
        assertEquals("ONWARD_NOT_OWNER", f.drain())
        assertNull(get(f.a, "originalPairSlot")) // WeakIngress's own detach drops the pair.
        assertTrue(typed.values().all { it === proxy })
        assertTrue(f.h.inspect().claimPresent)
    }

    @Test fun modeledArmedPreMarkerEndpointReplacementVetoesAndSweepsLocally() {
        val typed = TypedGuidance()
        val f = Fixture(guidanceFake = GuidanceFake(result = typed.guidance))
        val owner = f.create()
        val cap = requireNotNull(get(owner, "capsule"))
        f.start()
        val endpoint = get(f.a, "endpointPublicationSlot") as LegacyGuidanceHostIngress
        val pair = requireNotNull(get(f.a, "originalPairSlot"))
        val binding = endpoint.weakIngress.binding
        val proxy = typed.state as LegacyGuidanceDelegateProxy
        assertTrue(binding.epoch.inspect().armed)

        // No external seam exists after arm's return. Reconstruct only the private
        // pre-marker owner fields to exercise the field-only veto deterministically.
        val scope = make("AcceptedLaunchScope", pair)
        set(scope, "active", true)
        set(f.a, "acceptedProducerSlot", scope)
        set(f.a, "originalRootCustodySlot", owner)
        set(owner, "retired", false)
        set(owner, "retirementExternalAttempted", false)
        set(owner, "retirementExternalFinished", false)
        set(owner, "finalVisiting", true)
        set(owner, "composeEndpoint", endpoint)
        set(owner, "cleanupDisposition", field(owner, "cleanupDisposition").type.enumConstants
            .first { (it as Enum<*>).name == "NO_ENTRY" })
        val contextClass = ownerType.declaredClasses.first { it.simpleName == "AcceptedContext" }
        val ctor = contextClass.declaredConstructors.single().apply { isAccessible = true }
        val context = ctor.newInstance(cap, get(owner, "prepared"), get(owner, "key"),
            get(owner, "claim"), get(owner, "binding"), get(owner, "early"),
            f.a, f.o, f.w, f.driver.trip, f.canvas)
        val successor = mock(LegacyGuidanceHostIngress::class.java)
        set(f.a, "endpointPublicationSlot", successor)
        assertEquals(false, call(owner, "publishOnwardAfterArm", context, pair, scope,
            endpoint, binding))
        assertEquals("NO_ENTRY", (get(owner, "cleanupDisposition") as Enum<*>).name)
        assertSame(successor, get(f.a, "endpointPublicationSlot"))

        set(f.a, "endpointPublicationSlot", endpoint)
        endpoint.detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)
        f.c.disarm(binding.attempt)
        val report = LegacyGuidanceDelegateSlots.cleanup(binding,
            LegacyGuidanceSdkSlotPort(typed.guidance, proxy))
        assertEquals(6, report.outcomes.size)
        assertTrue(typed.values().all { it == null })
        call(owner, "retire")
        assertFalse(f.h.inspect().claimPresent)
        assertTrue(f.c.inspect().preparationDisarmed)
    }

    @Test fun installPreflightForeignPreservesItAndUsesNoEntryRetirement() {
        val typed = TypedGuidance()
        val foreign = mock(KNGuidance_GuideStateDelegate::class.java)
        typed.state = foreign
        val f = Fixture(guidanceFake = GuidanceFake(result = typed.guidance))
        val owner = f.create()
        f.start()
        assertSame(foreign, typed.state)
        assertEquals(0, typed.ownWrites)
        assertEquals("NO_ENTRY", (get(owner, "cleanupDisposition") as Enum<*>).name)
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertNull(get(f.a, "originalPairSlot"))
        assertTrue(f.c.inspect().preparationDisarmed)
        assertFalse(f.h.inspect().claimPresent)
        assertEquals(1, f.guidanceFake.reads)
    }

    @Test fun actualSetterWritesThenThrowsAndOuterSweepClearsOwnSixSlots() {
        val typed = TypedGuidance()
        typed.onStateWrite = { if (it != null) throw IllegalStateException("post-write") }
        val f = Fixture(guidanceFake = GuidanceFake(result = typed.guidance))
        val owner = f.create()
        f.start()
        assertEquals(1, typed.ownWrites)
        assertTrue(typed.values().all { it == null })
        assertEquals("NO_ENTRY", (get(owner, "cleanupDisposition") as Enum<*>).name)
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertTrue(f.c.inspect().preparationDisarmed)
        assertFalse(f.h.inspect().claimPresent)
        assertEquals(1, f.guidanceFake.reads)
    }

    @Test fun armRereadForeignDeniesMarkerAndPreservesForeignSlot() {
        val typed = TypedGuidance()
        val foreign = mock(KNGuidance_GuideStateDelegate::class.java)
        val f = Fixture(guidanceFake = GuidanceFake(result = typed.guidance))
        var endpoint: LegacyGuidanceHostIngress? = null
        Mockito.reset(f.w)
        Mockito.`when`(f.w.parent).thenAnswer {
            endpoint = get(f.a, "endpointPublicationSlot") as? LegacyGuidanceHostIngress ?: endpoint
            f.canvas
        }
        typed.stateRead = { own ->
            if (endpoint?.weakIngress?.binding?.epoch?.inspect()?.installComplete == true) {
                typed.state = foreign
                foreign
            } else own
        }
        val owner = f.create()
        f.start()
        assertEquals(1, typed.ownWrites)
        // The transient foreign observation is sticky; cleanup does not clear the foreign identity.
        assertSame(foreign, typed.state)
        assertEquals("NO_ENTRY", (get(owner, "cleanupDisposition") as Enum<*>).name)
        assertTrue(requireNotNull(endpoint).weakIngress.binding.epoch.inspect().revoked)
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertTrue(f.c.inspect().preparationDisarmed)
        assertFalse(f.h.inspect().claimPresent)
    }

    @Test fun exactPreEntryCallbackDuringSetterPoisonsAndSweepsLateWrite() {
        val typed = TypedGuidance()
        typed.onStateWrite = { it?.guidanceGuideStarted(typed.guidance) }
        val f = Fixture(guidanceFake = GuidanceFake(result = typed.guidance))
        val owner = f.create()
        f.start()
        assertEquals(1, typed.ownWrites)
        assertTrue(typed.values().all { it == null })
        assertEquals("NO_ENTRY", (get(owner, "cleanupDisposition") as Enum<*>).name)
        assertTrue(f.c.inspect().cleanupFailed)
        assertFalse(f.c.inspect().reuseConsumed)
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertFalse(f.h.inspect().claimPresent)
    }

    @Test fun occupiedPairScopeOrEndpointDeniesOwnIssueWithoutClearingForeign() {
        for (slot in listOf("originalPairSlot", "acceptedProducerSlot", "endpointPublicationSlot")) {
            val f = Fixture()
            val owner = f.create()
            val foreign: Any = when (slot) {
                "originalPairSlot" -> Fixture().let { ownPair(it, it.create()) }
                "acceptedProducerSlot" -> Fixture().let { make("AcceptedLaunchScope", ownPair(it, it.create())) }
                else -> mock(LegacyGuidanceHostIngress::class.java)
            }
            set(f.a, slot, foreign)
            f.start()
            assertEquals(1, f.accepted())
            assertEquals(0, f.guidanceFake.reads)
            assertSame(foreign, get(f.a, slot))
            assertNull(get(owner, "composeBinding"))
            assertFalse(get(owner, "rawConsumed") as Boolean)
        }
    }

    @Test fun preclaimedPreparedRefusesWithoutGetterOrSecondElection() {
        val f = Fixture()
        val owner = f.create()
        val p = get(owner, "prepared") as LegacyGuidancePreparedEvidence
        assertTrue(p.claimAssembly() is LegacyGuidancePreparedEvidence.ClaimResult.Claimed)
        f.start()
        assertEquals(1, f.accepted())
        assertEquals(0, f.guidanceFake.reads)
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertFalse(get(owner, "assemblyAttempted") as Boolean)
    }

    @Test fun guidanceThrowClosesPairAndScopeWithNoRawTransfer() {
        val f = Fixture(guidanceFake = GuidanceFake(failure = IllegalStateException("controlled")))
        val owner = f.create()
        var scope: Any? = null
        f.guidanceFake.mutation = { scope = get(f.a, "acceptedProducerSlot") }
        f.start()
        assertEquals(1, f.accepted())
        assertEquals(1, f.guidanceFake.reads)
        assertEquals(false, get(requireNotNull(scope), "active"))
        assertEquals(false, get(requireNotNull(scope), "composing"))
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertFalse(get(owner, "rawConsumed") as Boolean)
        assertNull(get(owner, "capsule"))
        assertTrue(f.c.inspect().preparationDisarmed)
    }

    @Test fun synchronousGuidanceMutationIsRejectedAfterExactlyOneRead() {
        val exact = mock(KNDriveGuidance::class.java)
        val f = Fixture(guidanceFake = GuidanceFake(result = exact))
        val owner = f.create()
        var changed = false
        f.guidanceFake.mutation = {
            val c = get(owner, "claim") as LegacyHostGeneration.LaunchClaim
            changed = f.o.failPendingLaunch(c.launchGeneration)
        }
        f.start()
        assertTrue(changed)
        assertEquals(1, f.guidanceFake.reads)
        assertEquals(1, f.accepted())
        assertFalse(get(owner, "rawConsumed") as Boolean)
        assertNull(get(owner, "composeBinding"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
    }

    @Test fun consumedRawNeverRestoresAfterPrePublicationHostLoss() {
        val f = Fixture(guidanceFake = GuidanceFake(result = mock(KNDriveGuidance::class.java)))
        val owner = f.create()
        val cap = requireNotNull(get(owner, "capsule"))
        var lost = false
        Mockito.reset(f.w)
        Mockito.`when`(f.w.parent).thenAnswer {
            if (!lost && get(owner, "rawConsumed") == true &&
                get(f.a, "endpointPublicationSlot") == null) {
                f.process.markInactive(f.h) { }
                lost = true
            }
            f.canvas
        }
        f.start()
        assertTrue(lost)
        assertEquals(1, f.guidanceFake.reads)
        assertEquals(true, get(owner, "rawConsumed"))
        assertNull(get(owner, "capsule"))
        assertNull(get(cap, "activity"))
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertTrue(f.c.inspect().preparationDisarmed)
    }

    @Test fun postPublicationHostLossRetainsOneWayPairLatchAndDisposesEndpoint() {
        val f = Fixture(guidanceFake = GuidanceFake(result = mock(KNDriveGuidance::class.java)))
        val owner = f.create()
        var pair: Any? = null
        var endpoint: Any? = null
        Mockito.reset(f.w)
        Mockito.`when`(f.w.parent).thenAnswer {
            val published = get(f.a, "endpointPublicationSlot")
            if (published != null && endpoint == null) {
                endpoint = published
                pair = get(f.a, "originalPairSlot")
                f.process.markInactive(f.h) { }
            }
            f.canvas
        }
        f.start()
        assertNotNull(endpoint)
        assertEquals(true, get(requireNotNull(pair), "publicationUsed"))
        assertEquals(true, get(owner, "rawConsumed"))
        assertNull(get(owner, "capsule"))
        assertNull((get(requireNotNull(endpoint), "capsule")
            as java.util.concurrent.atomic.AtomicReference<*>).get())
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertEquals(1, f.guidanceFake.reads)
    }

    @Test fun failedEndpointDetachKeepsExactUnresolvedIdentityWithoutRetry() {
        val f = Fixture()
        val owner = f.create()
        val pair = ownPair(f, owner)
        val scope = make("AcceptedLaunchScope", pair)
        set(scope, "active", true)
        set(scope, "composing", true)
        set(f.a, "originalPairSlot", pair)
        set(f.a, "acceptedProducerSlot", scope)
        val endpoint = mock(LegacyGuidanceHostIngress::class.java)
        Mockito.`when`(endpoint.detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE))
            .thenReturn(LegacyGuidanceHostIngress.DetachReport(false,
                LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE))
        set(owner, "composeEndpoint", endpoint)
        set(f.a, "endpointPublicationSlot", endpoint)
        call(owner, "retire")
        assertEquals(true, get(owner, "endpointDisposalAttempted"))
        assertEquals(false, get(owner, "endpointDispositionConfirmed"))
        assertEquals(true, get(owner, "cleanupUnresolved"))
        assertSame(endpoint, get(owner, "composeEndpoint"))
        assertSame(endpoint, get(f.a, "endpointPublicationSlot"))
        assertEquals(false, get(scope, "active"))
        assertEquals(false, get(scope, "composing"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "originalPairSlot"))
        Mockito.verify(endpoint, Mockito.times(1))
            .detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)
        call(owner, "retire")
        Mockito.verify(endpoint, Mockito.times(1))
            .detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)
    }

    @Test fun throwingEndpointDetachStillClosesLocalLexicalState() {
        val f = Fixture()
        val owner = f.create()
        val pair = ownPair(f, owner)
        val scope = make("AcceptedLaunchScope", pair)
        set(scope, "active", true)
        set(scope, "composing", true)
        set(f.a, "originalPairSlot", pair)
        set(f.a, "acceptedProducerSlot", scope)
        val endpoint = mock(LegacyGuidanceHostIngress::class.java)
        Mockito.`when`(endpoint.detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE))
            .thenThrow(IllegalStateException("detach"))
        set(owner, "composeEndpoint", endpoint)
        set(f.a, "endpointPublicationSlot", endpoint)
        call(owner, "retire")
        assertEquals(true, get(owner, "cleanupUnresolved"))
        assertSame(endpoint, get(owner, "composeEndpoint"))
        assertSame(endpoint, get(f.a, "endpointPublicationSlot"))
        assertEquals(false, get(scope, "active"))
        assertEquals(false, get(scope, "composing"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNull(get(f.a, "originalPairSlot"))
        assertTrue(f.retired())
    }

    @Test fun unattemptedEndpointDisposesBeforeHostDebtDrain() {
        val f = Fixture()
        val owner = f.create()
        val endpoint = mock(LegacyGuidanceHostIngress::class.java)
        var hostClaimStillPresentAtDetach = false
        Mockito.`when`(endpoint.detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE))
            .thenAnswer {
                hostClaimStillPresentAtDetach = f.h.inspect().claimPresent
                LegacyGuidanceHostIngress.DetachReport(true,
                    LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)
            }
        set(owner, "composeEndpoint", endpoint)
        call(owner, "retire")
        assertTrue(hostClaimStillPresentAtDetach)
        assertEquals(true, get(owner, "endpointDispositionConfirmed"))
        assertFalse(f.h.inspect().claimPresent)
        Mockito.verify(endpoint, Mockito.times(1))
            .detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)
    }

    @Test fun consumedCapsuleNullRetirementStillClosesHostAndOwnSlot() {
        val f = Fixture()
        val owner = f.create()
        val cap = requireNotNull(get(owner, "capsule"))
        set(owner, "rawConsumed", true)
        set(owner, "capsule", null)
        call(owner, "retire")
        assertTrue(f.retired())
        assertNull(get(f.a, "originalRootCustodySlot"))
        assertFalse(f.h.inspect().claimPresent)
        assertTrue(f.c.inspect().preparationDisarmed)
        assertNull(get(owner, "capsule"))
        // The modeled transfer's original raw object must be cleared by its transfer caller.
        call(cap, "clear")
        assertNull(get(cap, "activity"))
    }

    @Test fun returnedExactBindingAfterInstallRefusalPersistsAsDeniedObligation() {
        val f = Fixture(guidanceFake = GuidanceFake(result = mock(KNDriveGuidance::class.java)))
        val owner = f.create()
        f.start()
        val binding = requireNotNull(get(owner, "composeBinding"))
            as LegacyGuidanceFirstStartAssociation.Binding
        assertSame(binding, get(owner, "composeBinding"))
        // Slots denied the endpoint first. A later false detach is no disposal receipt.
        assertEquals(true, get(owner, "endpointDisposalAttempted"))
        assertEquals(false, get(owner, "endpointDispositionConfirmed"))
        assertEquals(true, get(owner, "cleanupUnresolved"))
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
        assertTrue(f.c.inspect().preparationDisarmed)
        assertNull(get(f.a, "endpointPublicationSlot"))
    }

    @Test fun staleOldCleanupPreservesForeignPairScopeAndEndpoint() {
        val f = Fixture()
        val owner = f.create()
        val foreign = Fixture()
        val foreignPair = ownPair(foreign, foreign.create())
        val foreignScope = make("AcceptedLaunchScope", foreignPair)
        val foreignEndpoint = mock(LegacyGuidanceHostIngress::class.java)
        set(f.a, "originalPairSlot", foreignPair)
        set(f.a, "acceptedProducerSlot", foreignScope)
        set(f.a, "endpointPublicationSlot", foreignEndpoint)
        call(owner, "retire")
        assertSame(foreignPair, get(f.a, "originalPairSlot"))
        assertSame(foreignScope, get(f.a, "acceptedProducerSlot"))
        assertSame(foreignEndpoint, get(f.a, "endpointPublicationSlot"))
        assertEquals(false, get(foreignPair, "publicationUsed"))
    }

    @Test fun laterDiagnosticVisitCannotReissuePairOrReadGuidance() {
        val f = Fixture(guidanceFake = GuidanceFake(result = mock(KNDriveGuidance::class.java)))
        val owner = f.create()
        f.start()
        assertEquals(1, f.accepted())
        assertEquals(1, f.guidanceFake.reads)
        val binding = get(owner, "composeBinding")
        call(owner, "acceptedFinalBody")
        call(owner, "acceptedFinalBody")
        assertEquals(1, f.accepted())
        assertEquals(1, f.guidanceFake.reads)
        assertSame(binding, get(owner, "composeBinding"))
        assertNull(get(f.a, "originalPairSlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
    }

    @Test fun modeledReserveUnknownNeverFabricatesBindingOrFreesRealm() {
        val f = Fixture()
        val owner = f.create()
        val p = get(owner, "prepared") as LegacyGuidancePreparedEvidence
        val phase = p.javaClass.getDeclaredField("phase").apply { isAccessible = true }
        val outcome = p.javaClass.getDeclaredField("terminalOutcome").apply { isAccessible = true }
        phase.set(p, LegacyGuidancePreparedEvidence.Phase.TERMINAL)
        outcome.set(p, LegacyGuidancePreparedEvidence.TerminalOutcome.RESERVE_UNKNOWN)
        call(owner, "retire")
        assertEquals(LegacyGuidancePreparedEvidence.TerminalOutcome.RESERVE_UNKNOWN,
            p.inspect().terminalOutcome)
        assertNull(get(owner, "composeBinding"))
        assertNull(get(owner, "composeEndpoint"))
        assertNull(get(f.a, "originalRootCustodySlot"))
        assertTrue(f.c.inspect().preparationDisarmed)
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
    }

}
