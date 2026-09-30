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

/** Actual D293 adapter, real D290/D287/root helpers and isolated cores; no vendor construction. */
@RunWith(RobolectricTestRunner::class)
class DormantPhysicalViewInstallAdapterTest {
    private fun field(x: Any, name: String) = x.javaClass.getDeclaredField(name).apply { isAccessible = true }
    private fun get(x: Any, name: String): Any? = field(x, name).get(x)
    private fun set(x: Any, name: String, value: Any?) { field(x, name).set(x, value) }
    private fun type(name: String) = Class.forName("com.rainbowphone89.asra.MainActivity\$" + name)
    private fun call(x: Any, name: String, vararg args: Any?): Any? {
        try {
            return x.javaClass.declaredMethods.first { it.name == name && it.parameterCount == args.size }
                .apply { isAccessible = true }.invoke(x, *args)
        } catch (failure: InvocationTargetException) { throw failure.targetException }
    }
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
                                val guidanceFake: GuidanceFake = GuidanceFake(),
                                val empty: Boolean = false) {
        val guidanceProxy = guidanceFake.proxy(accessType)
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("D290")
        val w = mock(KNNaviView::class.java)
        val canvas = mock(FrameLayout::class.java)
        val context = LegacyGuidanceProcessContext.isolatedForTest()
        val custody = LegacyActivityHostCustody.attachOriginal(context, a, o)
        val process = context.hostOwner
        val h = custody.generation
        val holder = context.lineageHolder
        val presentation = Mockito.spy(LegacySdkInitPresentationCustody.bindOriginal(custody, a, o))
        val guard = Mockito.spy(LegacyViewMutationExclusion())
        var r = presentation.begin()!!
        var g = guard.tryAcquire()!!
        val l = requireNotNull(holder.completeSuccess(requireNotNull(holder.admitInit())))
        val v = Mockito.spy(LegacyViewAttachmentIdentity())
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
            if (empty) {
                assertEquals(LegacyViewAttachmentIdentity.RetireResult.RETIRED, v.retireExact(v.currentToken()!!))
                set(a, "custodyAttachmentRecord", null); set(a, "naviView", null)
            }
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

    private fun capture(f: Fixture): Any = requireNotNull(call(f.a,
        "captureDormantOldCustodyRetirement", f.custody, f.v))
    private fun ticket(result: Any): Any = requireNotNull(get(result, "ticket"))
    private fun kind(result: Any) = result.javaClass.simpleName
    private fun reason(result: Any) = (get(result, "reason") as Enum<*>).name
    private fun deny(f: Fixture, ticket: Any): Any = requireNotNull(call(f.a,
        "denyDormantOldCustodyRetirement", ticket))
    private fun complete(f: Fixture, ticket: Any, pending: Any? = null): Any = requireNotNull(call(f.a,
        "completeDormantOldCustodyRetirement", ticket, pending))
    private fun barrier(f: Fixture) = get(f.a, "oldCustodyRetirementBarrier")
    private fun transferred(): Pair<Fixture, TypedGuidance> {
        val typed = TypedGuidance()
        val f = Fixture(guidanceFake = GuidanceFake(result = typed.guidance))
        f.create(); f.start()
        assertNull(get(f.a, "originalRootCustodySlot"))
        assertNull(get(f.a, "acceptedProducerSlot"))
        assertNotNull(get(f.a, "originalPairSlot"))
        assertNotNull(get(f.a, "endpointPublicationSlot"))
        return f to typed
    }
    private fun endpoint(f: Fixture) = get(f.a, "endpointPublicationSlot") as LegacyGuidanceHostIngress
    private fun installDropModel(endpoint: LegacyGuidanceHostIngress, block: () -> Boolean) {
        val cap = requireNotNull((get(endpoint, "capsule") as java.util.concurrent.atomic.AtomicReference<*>).get())
        val port = Proxy.newProxyInstance(LegacyGuidanceHostIngress.OriginalAPort::class.java.classLoader,
            arrayOf(LegacyGuidanceHostIngress.OriginalAPort::class.java)) { _, method, _ ->
            when (method.name) {
                "dropExact" -> block()
                "isOnOriginalLane" -> true
                else -> error("Unexpected modeled seam: ${method.name}")
            }
        }
        set(cap, "port", port)
    }

    private inner class Physical(val f: Fixture) {
        val view = mock(KNNaviView::class.java)
        val history = mutableListOf<String>()
        val children = mutableListOf<KNNaviView>()
        var hook: ((String) -> Unit)? = null
        var throwAt: String? = null
        var parent: Any? = f.canvas
        var frame: Any? = null
        var permit: LegacyViewMutationExclusion.Permit? = null
        var params: FrameLayout.LayoutParams? = null
        var callbackAssertion: AssertionError? = null
        val transport: Any = Proxy.newProxyInstance(type("DormantPhysicalViewTransport").classLoader,
            arrayOf(type("DormantPhysicalViewTransport"))) { self, method, args ->
            val arguments = args ?: emptyArray()
            try { when (method.name) {
                "construct", "configure", "remove", "add" -> {
                    val stage = method.name
                    checkPreState(stage)
                    when (stage) {
                        "construct" -> assertSame(f.a, arguments[0])
                        "configure" -> assertSame(view, arguments[0])
                        "remove" -> { assertSame(f.canvas, arguments[0]); children.clear() }
                        "add" -> {
                            assertSame(f.canvas, arguments[0]); assertSame(view, arguments[1])
                            params = arguments[2] as FrameLayout.LayoutParams
                            assertEquals(-1, params!!.width); assertEquals(-1, params!!.height)
                            children.add(view)
                        }
                    }
                    history.add(stage)
                    hook?.invoke(stage)
                    if (throwAt == stage) error("modeled $stage failure")
                    if (stage == "construct") view else null
                }
                "equals" -> self === args?.singleOrNull()
                "hashCode" -> System.identityHashCode(self)
                "toString" -> "test-local four-effect transport"
                else -> error(method.name)
            } } catch (assertion: AssertionError) { callbackAssertion = assertion; throw assertion }
        }
        init {
            Mockito.`when`(view.parent).thenAnswer {
                try {
                checkPreState("parent")
                history.add("parent")
                hook?.invoke("parent")
                if (throwAt == "parent") error("modeled parent failure")
                parent
                } catch (assertion: AssertionError) { callbackAssertion = assertion; throw assertion }
            }
        }
        private fun checkPreState(stage: String) {
            val pending = requireNotNull(get(f.a, "pendingCustodyAttachment"))
            if (frame == null) frame = pending else assertSame(frame, pending)
            assertSame(f.a, (get(pending, "activity") as java.lang.ref.WeakReference<*>).get())
            assertSame(f.o, (get(pending, "observation") as java.lang.ref.WeakReference<*>).get())
            for ((name, exact) in listOf("custody" to f.custody, "presentation" to f.presentation,
                "presentationAttempt" to f.r, "guard" to f.guard, "process" to f.process,
                "generation" to f.h, "holder" to f.holder, "lineage" to f.l, "identity" to f.v))
                assertSame(name, exact, get(pending, name))
            val g = get(pending, "permit") as LegacyViewMutationExclusion.Permit
            permit = g
            assertTrue(f.guard.owns(g)); assertTrue(f.presentation.matches(f.r, f.custody, f.a, f.o))
            assertTrue(f.v.matchesPending(get(pending, "attempt") as LegacyViewAttachmentIdentity.Attempt, f.h, f.l))
            assertFalse(Thread.holdsLock(f.o))
            assertNull(get(f.a, "naviView")); assertNull(get(f.a, "custodyAttachmentRecord"))
            assertNull(f.v.currentToken()); assertNull(barrier(f))
            for (name in listOf("originalRootCustodySlot", "originalPairSlot", "acceptedProducerSlot", "endpointPublicationSlot"))
                assertNull(name, get(f.a, name))
            if (stage == "construct") assertNull(get(pending, "view"))
            else assertSame(view, (get(pending, "view") as java.lang.ref.WeakReference<*>).get())
        }
    }

    private fun install(f: Fixture, physical: Physical): String {
        f.r = f.presentation.begin()!!
        Mockito.clearInvocations(f.presentation, f.guard, f.v)
        try {
            return (call(f.a, "installDormantPhysicalView", f.custody, f.presentation, f.r,
                f.guard, f.l, f.v, physical.transport) as Enum<*>).name
        } finally { physical.callbackAssertion?.let { throw it } }
    }
    private fun terminal(f: Fixture, physical: Physical, attached: Boolean = false) {
        assertFalse(f.presentation.matches(f.r, f.custody, f.a, f.o))
        physical.permit?.let { assertFalse(f.guard.owns(it)) }
        val next = requireNotNull(f.guard.tryAcquire()); assertTrue(f.guard.releaseExact(next))
        Mockito.verify(f.presentation, Mockito.times(1)).retireExact(f.r)
        assertNull(get(f.a, "pendingCustodyAttachment"))
        if (!attached) { assertNull(get(f.a, "custodyAttachmentRecord")); assertNull(f.v.currentToken()) }
    }
    private fun lose(f: Fixture, loss: String) {
        when (loss) {
            "R" -> f.presentation.invalidateOriginalInterval()
            "H" -> f.custody.clearForPause { assertSame(f.o, it) }
            "L" -> f.holder.admitInit()
            "V" -> f.v.invalidateOwnerInterval()
            "canvas" -> set(f.a, "canvasHost", mock(FrameLayout::class.java))
            else -> error(loss)
        }
    }

    @Test fun genuineEmptyRunsActualSequenceAndRecordOutlivesRG() { // T01,T11,T15-T18,T24,T30
        val f = Fixture(empty = true); val p = Physical(f)
        assertEquals("ATTACHED", install(f, p))
        assertEquals(listOf("construct", "configure", "remove", "add", "parent"), p.history)
        assertEquals(listOf(p.view), p.children)
        val record = get(f.a, "custodyAttachmentRecord")!!
        assertSame(p.view, get(f.a, "naviView")); assertSame(f.v.currentToken(), get(record, "token"))
        assertEquals(9, record.javaClass.declaredFields.count { !it.isSynthetic })
        assertFalse(call(f.a, "bindDormantCustodyAttachmentView", p.frame, p.view) as Boolean)
        assertTrue(call(f.a, "publishedCustodyAttachmentFresh", f.custody, p.view, f.canvas) as Boolean)
        terminal(f, p, attached = true)
        assertTrue(call(f.a, "publishedCustodyAttachmentFresh", f.custody, p.view, f.canvas) as Boolean)
        Mockito.verify(f.v, Mockito.times(1)).beginAttachment(f.h, f.l)
        Mockito.verify(p.view, Mockito.times(1)).parent
        assertNull(barrier(f)); assertEquals(0, f.guidanceFake.reads)
    }

    @Test fun busyPreservesOccupiedPermitAndOldAttachment() { // T02
        val f = Fixture(); val token = f.v.currentToken(); val record = get(f.a, "custodyAttachmentRecord")
        val occupied = f.guard.tryAcquire()!!; val p = Physical(f)
        assertEquals("REFUSED", install(f, p)); assertTrue(p.history.isEmpty())
        assertSame(record, get(f.a, "custodyAttachmentRecord")); assertSame(token, f.v.currentToken())
        assertSame(f.w, get(f.a, "naviView")); assertTrue(f.guard.owns(occupied))
        Mockito.verify(f.guard, Mockito.times(1)).tryAcquire()
        Mockito.verify(f.guard, Mockito.never()).releaseExact(occupied)
        Mockito.verify(f.presentation, Mockito.times(1)).retireExact(f.r)
        assertNull(barrier(f)); assertTrue(f.guard.releaseExact(occupied))
    }

    @Test fun nestedAfterLogicalIdleCannotEscapeOuterG() { // T02
        val f = Fixture(empty = true); val p = Physical(f); val nested = Physical(f)
        p.hook = { stage -> if (stage == "configure") {
            val frame = get(f.a, "pendingCustodyAttachment")!!
            f.v.invalidateOwnerInterval()
            call(f.a, "cleanupDormantCustodyAttachment", frame, null, null)
            val r = f.presentation.begin()!!
            assertEquals("REFUSED", (call(f.a, "installDormantPhysicalView", f.custody,
                f.presentation, r, f.guard, f.l, f.v, nested.transport) as Enum<*>).name)
            assertTrue(nested.history.isEmpty()); assertTrue(f.guard.owns(p.permit!!))
            assertFalse(f.presentation.matches(r, f.custody, f.a, f.o))
        } }
        assertEquals("REFUSED", install(f, p))
        assertEquals(listOf("construct", "configure"), p.history)
        Mockito.verify(f.guard, Mockito.times(2)).tryAcquire()
        terminal(f, p)
    }

    @Test fun existingPendingAndDebtRefuseBeforeGWithoutStealingState() { // T03
        for (debt in listOf(false, true)) {
            val f = Fixture(); val p = Physical(f)
            val exact = if (debt) {
                f.create(); deny(f, ticket(capture(f))); barrier(f)!!
            } else {
                val r = f.presentation.begin()!!; val g = f.guard.tryAcquire()!!
                assertTrue(call(f.a, "beginDormantCustodyAttachment", f.custody, f.presentation, r,
                    f.guard, g, f.l, f.v) as Boolean)
                assertTrue(f.guard.releaseExact(g)); get(f.a, "pendingCustodyAttachment")!!
            }
            assertEquals("REFUSED", install(f, p)); assertTrue(p.history.isEmpty())
            assertSame(exact, get(f.a, if (debt) "oldCustodyRetirementBarrier" else "pendingCustodyAttachment"))
            Mockito.verify(f.guard, Mockito.never()).tryAcquire()
            Mockito.verify(f.presentation, Mockito.times(1)).retireExact(f.r)
        }
    }

    @Test fun noEntryUsesActualRetirementBeforeAnyPhysicalEffect() { // T04,T10,T12
        val f = Fixture(); val owner = f.create(); val oldToken = f.v.currentToken()!!
        val oldRecord = get(f.a, "custodyAttachmentRecord")!!; val p = Physical(f)
        p.hook = { stage -> if (stage == "construct") {
            assertTrue(f.retired()); assertNotNull(get(owner, "hostCleanupResult"))
            assertFalse(f.v.matchesCurrent(oldToken, f.h, f.l))
        } }
        assertEquals("ATTACHED", install(f, p)); terminal(f, p, attached = true)
        assertSame(oldRecord, get(owner, "attachment"))
        Mockito.verify(f.v, Mockito.never()).retireExact(oldToken)
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
        assertFalse(f.c.inspect().reuseConsumed); assertEquals(0, f.guidanceFake.reads)
    }

    @Test fun onwardExactDropBridgesNewPendingAndPreservesSdkHistory() { // T05,T10,T12
        val (f, typed) = transferred(); val e = endpoint(f); val binding = e.weakIngress.binding
        assertTrue(binding.ownership.enter(binding.attempt, binding.identity))
        val slots = typed.values(); val oldToken = f.v.currentToken()!!; val p = Physical(f)
        val spy = Mockito.spy(e)
        set(get(f.a, "originalPairSlot")!!, "publishedEndpoint", java.lang.ref.WeakReference(spy))
        set(f.a, "endpointPublicationSlot", spy)
        Mockito.doAnswer { invocation ->
            assertTrue(f.guard.owns(get(get(f.a, "pendingCustodyAttachment")!!, "permit") as LegacyViewMutationExclusion.Permit))
            assertNull(get(f.a, "naviView")); assertNull(get(f.a, "custodyAttachmentRecord"))
            assertNotNull(barrier(f)); assertFalse(f.v.matchesCurrent(oldToken, f.h, f.l))
            invocation.callRealMethod()
        }.`when`(spy).detach(LegacyGuidanceHostIngress.DetachReason.VIEW)
        assertEquals("ATTACHED", install(f, p)); terminal(f, p, attached = true)
        assertTrue(e.weakIngress.detached.get()); assertEquals(slots, typed.values())
        assertEquals(LegacyGuidanceOwnership.Phase.CONSUMED, f.c.inspect().phase)
        assertTrue(f.c.inspect().reuseConsumed); assertNotNull(get(f.o, "pendingLaunch"))
        assertNull(get(f.owner!!, "hostCleanupDebt")); Mockito.verify(f.v, Mockito.never()).retireExact(oldToken)
        Mockito.verify(spy, Mockito.times(1)).detach(LegacyGuidanceHostIngress.DetachReason.VIEW)
    }

    @Test fun attachmentOnlyRepeatedRequestPreservesHealthyPublication() { // T06
        val f = Fixture(empty = true); val first = Physical(f)
        assertEquals("ATTACHED", install(f, first))
        val record = get(f.a, "custodyAttachmentRecord"); val token = f.v.currentToken()
        val second = Physical(f)
        assertEquals("MISSING_ENDPOINT_PROVENANCE", reason(capture(f)))
        assertEquals("REFUSED", install(f, second)); assertTrue(second.history.isEmpty())
        assertSame(record, get(f.a, "custodyAttachmentRecord")); assertSame(token, f.v.currentToken())
        assertSame(first.view, get(f.a, "naviView")); assertEquals(listOf(first.view), first.children)
        terminal(f, second, attached = true)
    }

    @Test fun unprovedRawRecordAndForeignEndpointNeverReachPhysicalSeams() { // T07
        for (state in listOf("rawOnly", "differentRaw", "weakLost", "foreignEndpoint")) {
            val f = Fixture(); var foreign: Any? = null
            when (state) {
                "rawOnly" -> set(f.a, "custodyAttachmentRecord", null)
                "differentRaw" -> { foreign = mock(KNNaviView::class.java); set(f.a, "naviView", foreign) }
                "weakLost" -> (get(get(f.a, "custodyAttachmentRecord")!!, "view") as java.lang.ref.WeakReference<*>).clear()
                "foreignEndpoint" -> { f.create(); foreign = mock(LegacyGuidanceHostIngress::class.java); set(f.a, "endpointPublicationSlot", foreign) }
            }
            val record = get(f.a, "custodyAttachmentRecord"); val raw = get(f.a, "naviView"); val token = f.v.currentToken()
            val p = Physical(f)
            assertEquals("REFUSED", install(f, p)); assertTrue(p.history.isEmpty())
            assertSame(record, get(f.a, "custodyAttachmentRecord")); assertSame(raw, get(f.a, "naviView"))
            assertSame(token, f.v.currentToken()); assertNull(barrier(f))
            foreign?.let { Mockito.verifyNoInteractions(it) }
            terminal(f, p, attached = true)
        }
    }

    @Test fun denyUnconfirmedOrThrowStopsBeforeBeginAndPreservesDebt() { // T08
        for (throws in listOf(false, true)) {
            val f = Fixture(); val owner = Mockito.spy(f.create()); f.owner = owner
            set(f.a, "originalRootCustodySlot", owner)
            val configured = Mockito.doAnswer {
                if (throws) error("modeled local denial failure") else false
            }.`when`(owner)
            call(configured, "denyPreparedForProof")
            val old = f.v.currentToken(); val p = Physical(f)
            assertEquals("REFUSED", install(f, p)); assertTrue(p.history.isEmpty())
            assertNotNull(barrier(f)); assertSame(old, f.v.currentToken())
            Mockito.verify(f.v, Mockito.never()).beginAttachment(f.h, f.l)
            terminal(f, p, attached = true)
        }
    }

    @Test fun blockedBeginRetiresExactOldTokenBeforeConditionalFieldsAndAlwaysRefuses() { // T09
        val f = Fixture(); f.create(); val record = get(f.a, "custodyAttachmentRecord")!!
        val old = f.v.currentToken()!!; val p = Physical(f)
        Mockito.doReturn(LegacyViewAttachmentIdentity.BeginResult.Blocked).`when`(f.v).beginAttachment(f.h, f.l)
        Mockito.doAnswer { invocation ->
            assertSame(record, get(f.a, "custodyAttachmentRecord")); assertSame(f.w, get(f.a, "naviView"))
            assertNotNull(barrier(f)); invocation.callRealMethod()
        }.`when`(f.v).retireExact(old)
        assertEquals("REFUSED", install(f, p)); assertTrue(p.history.isEmpty())
        Mockito.verify(f.v, Mockito.times(1)).retireExact(old)
        assertNull(get(f.a, "naviView")); assertNull(barrier(f)); terminal(f, p)
    }

    @Test fun blockedBeginWithLostTokenOrHiddenForeignPendingPreservesFieldsAndBarrier() { // T09
        for (hidden in listOf(false, true)) {
            val f = Fixture(); f.create(); val record = get(f.a, "custodyAttachmentRecord")!!
            val old = f.v.currentToken()!!; var foreign: LegacyViewAttachmentIdentity.Attempt? = null
            Mockito.doAnswer { invocation ->
                if (hidden) foreign = (invocation.callRealMethod() as LegacyViewAttachmentIdentity.BeginResult.Begun).attempt
                else f.v.invalidateOwnerInterval()
                LegacyViewAttachmentIdentity.BeginResult.Blocked
            }.`when`(f.v).beginAttachment(f.h, f.l)
            val p = Physical(f)
            assertEquals("REFUSED", install(f, p)); assertTrue(p.history.isEmpty()); assertNotNull(barrier(f))
            assertSame(record, get(f.a, "custodyAttachmentRecord")); assertSame(f.w, get(f.a, "naviView"))
            Mockito.verify(f.v, Mockito.never()).retireExact(old)
            foreign?.let { assertTrue(f.v.matchesPending(it, f.h, f.l)) }
            terminal(f, p, attached = true)
        }
    }

    @Test fun conditionalRawClearPreservesSubstitutionAndSuppressesCompletion() { // T12
        val f = Fixture(); f.create(); val foreign = mock(KNNaviView::class.java)
        Mockito.doAnswer { invocation ->
            val result = invocation.callRealMethod(); set(f.a, "naviView", foreign); result
        }.`when`(f.v).beginAttachment(f.h, f.l)
        val p = Physical(f)
        assertEquals("REFUSED", install(f, p)); assertTrue(p.history.isEmpty())
        assertSame(foreign, get(f.a, "naviView")); assertNotNull(barrier(f))
        assertFalse(get(barrier(f)!!, "completionAttempted") as Boolean); terminal(f, p)
    }

    @Test fun unresolvedFalseThrowDetachAndSdkDebtCleanOnlyNewPending() { // T13
        for (failure in listOf("dropFalse", "dropThrow", "detachThrow", "sdkDebt")) {
            val f: Fixture
            if (failure == "sdkDebt") {
                f = Fixture(); val owner = f.create(); set(owner, "sdkSlotCleanupRequired", true)
            } else {
                f = transferred().first; val e = endpoint(f)
                if (failure == "detachThrow") {
                    val spy = Mockito.spy(e)
                    set(get(f.a, "originalPairSlot")!!, "publishedEndpoint", java.lang.ref.WeakReference(spy))
                    set(f.a, "endpointPublicationSlot", spy)
                    Mockito.doThrow(IllegalStateException("detach failure")).`when`(spy)
                        .detach(LegacyGuidanceHostIngress.DetachReason.VIEW)
                } else installDropModel(e) { if (failure == "dropThrow") error("drop failure") else false }
            }
            val p = Physical(f)
            assertEquals("REFUSED", install(f, p)); assertTrue(p.history.isEmpty())
            assertNotNull(barrier(f)); assertTrue(get(barrier(f)!!, "completionAttempted") as Boolean)
            assertNull(get(f.a, "naviView")); terminal(f, p)
        }
    }

    @Test fun lossDuringRealCompletionSuppressesConstructorEvenAfterExactDrop() { // T14
        for (loss in listOf("R", "H", "L", "V", "canvas")) {
            val (f, _) = transferred(); val e = endpoint(f); val spy = Mockito.spy(e)
            set(get(f.a, "originalPairSlot")!!, "publishedEndpoint", java.lang.ref.WeakReference(spy))
            set(f.a, "endpointPublicationSlot", spy)
            Mockito.doAnswer { invocation ->
                assertTrue(f.guard.owns(get(get(f.a, "pendingCustodyAttachment")!!, "permit") as LegacyViewMutationExclusion.Permit))
                val report = invocation.callRealMethod(); lose(f, loss); report
            }.`when`(spy).detach(LegacyGuidanceHostIngress.DetachReason.VIEW)
            val p = Physical(f)
            assertEquals(loss, "REFUSED", install(f, p)); assertTrue(p.history.isEmpty())
            assertTrue(e.weakIngress.detached.get()); assertNull(barrier(f)); terminal(f, p)
        }
    }

    @Test fun everyOrdinaryPhysicalFailureSuppressesNextEffectAndClosesExactPending() { // T15,T17,T19-T21,T28
        val stages = listOf("construct", "configure", "remove", "add", "parent")
        for ((index, stage) in stages.withIndex()) {
            val f = Fixture(empty = true); val p = Physical(f); p.throwAt = stage
            assertEquals(stage, "REFUSED", install(f, p))
            assertEquals(stages.take(index + 1), p.history); assertNull(get(f.a, "naviView"))
            terminal(f, p)
            if (stage == "add" || stage == "parent") assertEquals(listOf(p.view), p.children)
            Mockito.verify(p.view, Mockito.times(if (stage == "parent") 1 else 0)).parent
        }
    }

    @Test fun eachPhysicalSeamRechecksRHLVAndExactCanvasBeforeNextEffect() { // T15,T17,T19-T21
        val stages = listOf("construct", "configure", "remove", "add", "parent")
        for ((index, stage) in stages.withIndex()) for (loss in listOf("R", "H", "L", "V", "canvas")) {
            val f = Fixture(empty = true); val p = Physical(f)
            p.hook = { at -> if (at == stage) lose(f, loss) }
            assertEquals("$stage/$loss", "REFUSED", install(f, p))
            assertEquals(stages.take(index + 1), p.history); assertNull(get(f.a, "naviView")); terminal(f, p)
        }
    }

    @Test fun stalePermitFinallyCannotReleaseModeledSuccessorPermit() { // T21,T27; adversarial explicit release
        val f = Fixture(empty = true); val p = Physical(f); var successor: LegacyViewMutationExclusion.Permit? = null
        p.hook = { at -> if (at == "parent") {
            assertTrue(f.guard.releaseExact(p.permit!!)); successor = f.guard.tryAcquire()!!
        } }
        assertEquals("REFUSED", install(f, p)); assertTrue(f.guard.owns(successor!!))
        assertNull(get(f.a, "naviView")); assertNull(get(f.a, "custodyAttachmentRecord"))
        assertTrue(f.guard.releaseExact(successor!!))
    }

    @Test fun consumedBindSlotBeforeAdapterBindRefusesWithoutConfig() { // T16
        val f = Fixture(empty = true); val p = Physical(f); val other = mock(KNNaviView::class.java)
        p.hook = { at -> if (at == "construct") {
            assertTrue(call(f.a, "bindDormantCustodyAttachmentView", p.frame, other) as Boolean)
        } }
        assertEquals("REFUSED", install(f, p)); assertEquals(listOf("construct"), p.history); terminal(f, p)
    }

    @Test fun foreignFrameAfterConstructorIsPreservedByExactExit() { // T11,T27
        val f = Fixture(empty = true); val other = Fixture(empty = true)
        other.r = other.presentation.begin()!!; other.g = other.guard.tryAcquire()!!
        assertTrue(call(other.a, "beginDormantCustodyAttachment", other.custody, other.presentation,
            other.r, other.guard, other.g, other.l, other.v) as Boolean)
        val foreign = get(other.a, "pendingCustodyAttachment")!!; val p = Physical(f)
        p.hook = { at -> if (at == "construct") set(f.a, "pendingCustodyAttachment", foreign) }
        assertEquals("REFUSED", install(f, p)); assertEquals(listOf("construct"), p.history)
        assertSame(foreign, get(f.a, "pendingCustodyAttachment"))
        assertTrue(other.v.matchesPending(get(foreign, "attempt") as LegacyViewAttachmentIdentity.Attempt, other.h, other.l))
        assertFalse(f.v.matchesPending(get(p.frame!!, "attempt") as LegacyViewAttachmentIdentity.Attempt, f.h, f.l))
        assertTrue(other.guard.releaseExact(other.g)); assertTrue(other.presentation.retireExact(other.r))
    }

    @Test fun parentMismatchAndCommitRefusalRollbackOnlyOwnAssignment() { // T21,T22
        for (commit in listOf(false, true)) {
            val f = Fixture(empty = true); val p = Physical(f)
            if (commit) p.hook = { at -> if (at == "add") {
                Mockito.doReturn(LegacyViewAttachmentIdentity.CommitResult.Refused).`when`(f.v)
                    .commitAttached(get(p.frame!!, "attempt") as LegacyViewAttachmentIdentity.Attempt)
            } }
            else p.parent = mock(FrameLayout::class.java)
            assertEquals("REFUSED", install(f, p)); assertEquals(1, p.history.count { it == "parent" })
            assertNull(get(f.a, "naviView")); assertNull(get(f.a, "custodyAttachmentRecord"))
            assertEquals(listOf(p.view), p.children); terminal(f, p)
        }
    }

    @Test fun trackedReturnedTokenRollbackUsesActualFinishBranch() { // T23; modeled postcommit field corruption
        val f = Fixture(empty = true); val p = Physical(f); var returned: LegacyViewAttachmentIdentity.Token? = null
        p.hook = { at -> if (at == "add") { Mockito.doAnswer { invocation ->
            val result = invocation.callRealMethod() as LegacyViewAttachmentIdentity.CommitResult.Attached
            returned = result.token
            // Deterministically force real finish's requireNotNull failure after tracked return.
            set(get(f.a, "pendingCustodyAttachment")!!, "view", null)
            result
        }.`when`(f.v).commitAttached(get(p.frame!!, "attempt") as LegacyViewAttachmentIdentity.Attempt) } }
        assertEquals("REFUSED", install(f, p)); assertNotNull(returned)
        Mockito.verify(f.v, Mockito.times(1)).retireExact(returned!!)
        Mockito.verify(f.v, Mockito.never()).abort(get(p.frame!!, "attempt") as LegacyViewAttachmentIdentity.Attempt)
        assertNull(get(f.a, "naviView")); terminal(f, p)
    }

    @Test fun everyAcceptedExitDoesBookkeepingThenRThenG() { // T25
        for (failure in listOf<String?>(null, "construct", "configure", "remove", "add", "parent")) {
            val f = Fixture(empty = true); val p = Physical(f); p.throwAt = failure
            val order = mutableListOf<String>()
            p.hook = { at -> if (at == "construct") {
                Mockito.doAnswer { invocation ->
                    assertNull(get(f.a, "pendingCustodyAttachment")); assertTrue(f.guard.owns(p.permit!!))
                    order.add("R"); invocation.callRealMethod()
                }.`when`(f.presentation).retireExact(f.r)
                Mockito.doAnswer { invocation ->
                    assertFalse(f.presentation.matches(f.r, f.custody, f.a, f.o))
                    order.add("G"); invocation.callRealMethod()
                }.`when`(f.guard).releaseExact(p.permit!!)
            } }
            assertEquals(if (failure == null) "ATTACHED" else "REFUSED", install(f, p))
            assertEquals(listOf("R", "G"), order)
            Mockito.verify(f.guard, Mockito.times(1)).releaseExact(p.permit!!)
        }
    }

    @Test fun terminalRThrowStillReleasesAcquiredG() { // T26
        val f = Fixture(empty = true); val p = Physical(f)
        p.hook = { at -> if (at == "construct") {
            Mockito.doThrow(IllegalStateException("modeled R terminal failure")).`when`(f.presentation).retireExact(f.r)
        } }
        val error = assertThrows(IllegalStateException::class.java) { install(f, p) }
        assertEquals("modeled R terminal failure", error.message)
        Mockito.verify(f.guard, Mockito.times(1)).releaseExact(p.permit!!)
        assertFalse(f.guard.owns(p.permit!!)); assertNotNull(get(f.a, "custodyAttachmentRecord"))
    }

    @Test fun bookkeepingThrowStillAttemptsRAndExactGRelease() { // T26
        val f = Fixture(empty = true); val p = Physical(f); p.throwAt = "construct"
        p.hook = { at -> if (at == "construct") {
            Mockito.doThrow(IllegalStateException("modeled abort failure")).`when`(f.v)
                .abort(get(p.frame!!, "attempt") as LegacyViewAttachmentIdentity.Attempt)
        } }
        val error = assertThrows(IllegalStateException::class.java) { install(f, p) }
        assertEquals("modeled abort failure", error.message)
        assertNull(get(f.a, "pendingCustodyAttachment")); assertFalse(f.guard.owns(p.permit!!))
        Mockito.verify(f.presentation, Mockito.times(1)).retireExact(f.r)
        Mockito.verify(f.guard, Mockito.times(1)).releaseExact(p.permit!!)
        // No claim that the throwing V abort completed: exact p can still be current.
        assertTrue(f.v.matchesPending(get(p.frame!!, "attempt") as LegacyViewAttachmentIdentity.Attempt, f.h, f.l))
    }

    @Test fun delayedOldCleanupCannotTouchLaterSuccessfulRecordRawTokenOrPermit() { // T27,T28
        val f = Fixture(empty = true); val first = Physical(f); first.throwAt = "parent"
        assertEquals("REFUSED", install(f, first))
        val oldR = f.r; val oldFrame = first.frame!!; val oldG = first.permit!!
        val next = Physical(f); next.children.addAll(first.children)
        assertEquals("ATTACHED", install(f, next)); assertEquals(listOf(next.view), next.children)
        val record = get(f.a, "custodyAttachmentRecord"); val token = f.v.currentToken()
        call(f.a, "cleanupDormantCustodyAttachment", oldFrame, null, null)
        assertFalse(f.presentation.retireExact(oldR)); assertFalse(f.guard.releaseExact(oldG))
        assertSame(record, get(f.a, "custodyAttachmentRecord")); assertSame(token, f.v.currentToken())
        assertSame(next.view, get(f.a, "naviView")); assertEquals(5, next.history.size)
        assertEquals(5, first.history.size); assertNull(barrier(f))
    }

    @Test fun rOnlyModeledPostcommitLossRetainsHealthyAttachment() { // T29; core-return stimulus, no production seam
        val f = Fixture(empty = true); val p = Physical(f)
        p.hook = { at -> if (at == "add") { Mockito.doAnswer { invocation ->
            val result = invocation.callRealMethod(); f.presentation.invalidateOriginalInterval(); result
        }.`when`(f.v).commitAttached(get(p.frame!!, "attempt") as LegacyViewAttachmentIdentity.Attempt) } }
        assertEquals("REFUSED", install(f, p))
        assertNotNull(get(f.a, "custodyAttachmentRecord")); assertSame(p.view, get(f.a, "naviView"))
        assertNotNull(f.v.currentToken()); terminal(f, p, attached = true)
        assertTrue(call(f.a, "publishedCustodyAttachmentFresh", f.custody, p.view, f.canvas) as Boolean)
    }

    @Test fun notAcceptedForeignROwnerMonitorAndOffLaneLeaveCallerOwnership() { // T25,T30
        for (mode in listOf("foreign", "monitor", "offLane")) {
            val f = Fixture(empty = true); val p = Physical(f); f.r = f.presentation.begin()!!
            Mockito.clearInvocations(f.presentation, f.guard, f.v)
            val invoke = {
                val r = if (mode == "foreign") Fixture().presentation.begin()!! else f.r
                (call(f.a, "installDormantPhysicalView", f.custody, f.presentation, r,
                    f.guard, f.l, f.v, p.transport) as Enum<*>).name
            }
            val result = when (mode) {
                "monitor" -> synchronized(f.o) { invoke() }
                "offLane" -> {
                    val result = java.util.concurrent.atomic.AtomicReference<String>()
                    val failure = java.util.concurrent.atomic.AtomicReference<Throwable>()
                    val worker = Thread { try { result.set(invoke()) } catch (e: Throwable) { failure.set(e) } }
                    worker.start(); worker.join(5_000); assertFalse(worker.isAlive); assertNull(failure.get()); result.get()
                }
                else -> invoke()
            }
            assertEquals("NOT_ACCEPTED", result); assertTrue(p.history.isEmpty())
            assertTrue(f.presentation.matches(f.r, f.custody, f.a, f.o))
            Mockito.verify(f.presentation, Mockito.never()).retireExact(f.r)
            Mockito.verify(f.guard, Mockito.never()).tryAcquire()
        }
    }

    @Test fun fallibleConcreteParamsPreparationStopsBeforeRemoveAndAdd() { // T18
        val f = Fixture(empty = true); val p = Physical(f)
        Mockito.mockConstruction(FrameLayout.LayoutParams::class.java) { _, _ ->
            throw IllegalStateException("modeled concrete params preparation")
        }.use {
            assertEquals("REFUSED", install(f, p))
        }
        assertEquals(listOf("construct", "configure"), p.history)
        assertNull(p.params); terminal(f, p)
    }

    @Test fun denialOnlyRAlreadyLostCannotLicenseExternalCompletion() { // T09
        val f = Fixture(); f.create(); val old = f.v.currentToken()!!; val p = Physical(f)
        Mockito.doAnswer {
            f.presentation.invalidateOriginalInterval()
            LegacyViewAttachmentIdentity.BeginResult.Blocked
        }.`when`(f.v).beginAttachment(f.h, f.l)
        assertEquals("REFUSED", install(f, p)); assertTrue(p.history.isEmpty())
        Mockito.verify(f.v, Mockito.times(1)).retireExact(old)
        assertNotNull(barrier(f)); assertFalse(get(barrier(f)!!, "completionAttempted") as Boolean)
        assertNull(get(f.a, "naviView")); terminal(f, p)
    }

    @Test fun transportAndResultsHaveNoDurableAuthorityOrParentSurface() { // T30
        val transport = type("DormantPhysicalViewTransport")
        assertTrue(Modifier.isPrivate(transport.modifiers))
        assertEquals(setOf("construct", "configure", "remove", "add"), transport.declaredMethods.map { it.name }.toSet())
        assertTrue(type("NativeDormantPhysicalViewTransport").declaredFields.filterNot { it.isSynthetic }.isEmpty())
        assertEquals(setOf("NOT_ACCEPTED", "REFUSED", "ATTACHED"),
            type("DormantPhysicalViewResult").enumConstants.map { (it as Enum<*>).name }.toSet())
        assertFalse(MainActivity::class.java.declaredFields.any {
            it.type == transport || it.type == type("DormantPhysicalViewResult") ||
                it.type == LegacySdkInitPresentationCustody::class.java || it.type == LegacyViewMutationExclusion::class.java
        })
        assertTrue(Modifier.isPrivate(MainActivity::class.java.declaredMethods.single {
            it.name == "installDormantPhysicalView"
        }.modifiers))
    }
}
