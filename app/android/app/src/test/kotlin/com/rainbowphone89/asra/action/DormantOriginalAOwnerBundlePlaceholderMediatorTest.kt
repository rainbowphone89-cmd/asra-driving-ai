package com.rainbowphone89.asra.action

import android.widget.FrameLayout
import android.widget.TextView
import android.view.View
import android.view.Gravity
import android.graphics.Color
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
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicReference
import java.lang.reflect.Proxy
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Modifier

/** Actual D296 private factory/mediator and D290 retirement, with controlled JVM seams only. */
@RunWith(RobolectricTestRunner::class)
class DormantOriginalAOwnerBundlePlaceholderMediatorTest {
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

    private inner class Fixture(
        val context: LegacyGuidanceProcessContext = LegacyGuidanceProcessContext.isolatedForTest(),
        active: Boolean = true,
        val driver: FakeDriver = FakeDriver(),
        val guidanceFake: GuidanceFake = GuidanceFake(),
    ) {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("D296")
        val canvas = mock(FrameLayout::class.java)
        val bundle: Any
        val custody: LegacyActivityHostCustody
        val presentation: LegacySdkInitPresentationCustody
        val guard: LegacyViewMutationExclusion
        val v: LegacyViewAttachmentIdentity
        val process get() = context.hostOwner
        val h get() = custody.generation
        val holder get() = context.lineageHolder
        var r: LegacySdkInitPresentationCustody.Attempt
        val l by lazy { requireNotNull(holder.completeSuccess(requireNotNull(holder.admitInit()))) }
        val w = mock(KNNaviView::class.java)
        val c = LegacyGuidanceOwnership.isolatedCleanTestRealm()
        val pco = AppWideFactoryAdmission.isolatedTest()
        val inputs: Any
        var owner: Any? = null
        init {
            set(a, "activeGuidanceObservation", o); set(a, "canvasHost", canvas)
            bundle = requireNotNull(call(a, "publishDormantOriginalAViewOwner", context, a, o))
            custody = get(bundle, "custody") as LegacyActivityHostCustody
            // Fault/terminal spies are test-local copies of the factory's actual fixed cores.
            presentation = Mockito.spy(get(bundle, "presentation") as LegacySdkInitPresentationCustody)
            guard = Mockito.spy(get(bundle, "guard") as LegacyViewMutationExclusion)
            v = Mockito.spy(get(bundle, "identity") as LegacyViewAttachmentIdentity)
            set(bundle, "presentation", presentation); set(bundle, "guard", guard); set(bundle, "identity", v)
            r = presentation.begin()!!
            if (active) activate()
            Mockito.`when`(w.parent).thenReturn(canvas)
            val goal = ActiveGuidancePoiObservation(value(100), value(200), value("goal"), value("G"),
                value("LINK"), value("DEST"), ActiveGuidanceTargetExtensionState.SDK_NULL)
            inputs = make("CustodyLaunchInputs", goal, emptyList<ActiveGuidancePoiObservation>(),
                ActiveGuidanceRequestedRouteOptions("R", 0))
        }
        fun activate() {
            val prepared = custody.prepareResume { assertSame(o, it) }
                as LegacyActivityHostCustody.ResumePreparation.Prepared
            assertSame(LegacyActivityHostCustody.ResumeCompletion.Activated,
                custody.completeResume(prepared.invocation))
        }
        fun attach() {
            val g = guard.tryAcquire()!!
            assertTrue(call(a, "beginDormantCustodyAttachment", custody, presentation, r, guard, g, l, v) as Boolean)
            val frame = requireNotNull(get(a, "pendingCustodyAttachment"))
            assertTrue(call(a, "bindDormantCustodyAttachmentView", frame, w) as Boolean)
            assertTrue(call(a, "finishDormantCustodyAttachment") as Boolean)
            assertTrue(presentation.retireExact(r)); assertTrue(guard.releaseExact(g))
            r = presentation.begin()!!
        }
        fun create(): Any {
            val companion = ownerType.getDeclaredField("Companion").apply { isAccessible = true }.get(null)
            val method = companion.javaClass.getDeclaredMethod("create",
                MainActivity::class.java, type("CustodyAttachmentRecord"),
                LegacyGuidanceOwnership::class.java, AppWideFactoryAdmission::class.java,
                type("OriginalLaunchCustodyDriver"), LegacyGuidanceOwnership.Mode::class.java,
                type("CustodyLaunchInputs"), accessType).apply { isAccessible = true }
            owner = requireNotNull(method.invoke(companion, a,
                requireNotNull(get(a, "custodyAttachmentRecord")), c, pco, driver.instance,
                LegacyGuidanceOwnership.Mode.INIT, inputs, guidanceFake.proxy(accessType)))
            return owner!!
        }
        fun start() { call(requireNotNull(owner), "start") }
        fun state() = call(requireNotNull(owner), "diagnostic") as List<*>
        fun terminal() {
            assertFalse(presentation.matches(r, custody, a, o))
            assertNull(get(guard, "current"))
            Mockito.verify(presentation).retireExact(r)
            val release = Mockito.mockingDetails(guard).invocations.single {
                it.method.name.substringBefore('$') == "releaseExact"
            }
            val order = Mockito.inOrder(presentation, guard)
            order.verify(presentation).retireExact(r)
            order.verify(guard).releaseExact(release.arguments[0] as LegacyViewMutationExclusion.Permit)
            assertEquals(1, Mockito.mockingDetails(guard).invocations.count { it.method.name.substringBefore(' "releaseExact" })) == "releaseExact" })
        }
        fun clearHistory() { Mockito.clearInvocations(a, presentation, guard, v) }
    }

    private fun mode(name: String): Any = type("DormantPlaceholderMode").enumConstants
        .first { (it as Enum<*>).name == name }
    private fun display(f: Fixture, effects: Physical = Physical(f), bootstrap: Boolean = false,
                        bundle: Any = f.bundle, r: LegacySdkInitPresentationCustody.Attempt = f.r): String =
        (call(f.a, "showDormantOriginalAPlaceholder", bundle, r, "message",
            mode(if (bootstrap) "PRE_RESUME_EMPTY" else "CURRENT"), effects.port) as Enum<*>).name
            .also { effects.callbackAssertion?.let { failure -> throw failure } }
    private fun capture(f: Fixture) = requireNotNull(call(f.a,
        "captureDormantOldCustodyRetirement", f.custody, f.v))
    private fun ticket(result: Any) = requireNotNull(get(result, "ticket"))
    private fun noNavigation(f: Fixture) {
        for (name in listOf("pendingCustodyAttachment", "custodyAttachmentRecord", "naviView",
            "oldCustodyRetirementBarrier", "originalRootCustodySlot", "originalPairSlot",
            "acceptedProducerSlot", "endpointPublicationSlot")) assertNull(name, get(f.a, name))
        assertNull(f.v.currentToken())
    }
    private inner class Physical(val f: Fixture) {
        val view = mock(TextView::class.java)
        val children = mutableListOf<View>()
        val history = mutableListOf<String>()
        var hook: ((String) -> Unit)? = null
        var throwAt: String? = null
        var parent: Any? = f.canvas
        var parentReads = 0
        var callbackAssertion: AssertionError? = null
        var permit: LegacyViewMutationExclusion.Permit? = null
        init {
            Mockito.doAnswer {
                try {
                    parentReads++; checkHeld(); hook?.invoke("parent")
                    if (throwAt == "parent") error("parent failure")
                    parent
                } catch (failure: AssertionError) { callbackAssertion = failure; throw failure }
            }.`when`(view).parent
        }
        fun checkHeld() {
            val held = get(f.guard, "current") as LegacyViewMutationExclusion.Permit
            if (permit == null) permit = held else assertSame(permit, held)
            assertTrue(f.guard.owns(held)); assertSame(f.bundle, get(f.a, "originalAViewOwnerBundleSlot"))
            assertFalse(Thread.holdsLock(f.o))
        }
        val port: Any = Proxy.newProxyInstance(type("DormantPlaceholderEffectPort").classLoader,
            arrayOf(type("DormantPlaceholderEffectPort"))) { self, method, args ->
            val a = args ?: emptyArray()
            try { when (method.name) {
                "prepare", "remove", "add" -> {
                    checkHeld(); noNavigation(f)
                    when (method.name) {
                        "prepare" -> { assertSame(f.a, a[0]); assertEquals("message", a[1]) }
                        "remove" -> { assertSame(f.canvas, a[0]); children.clear() }
                        "add" -> {
                            assertSame(f.canvas, a[0]); assertSame(view, a[1])
                            val params = a[2] as FrameLayout.LayoutParams
                            assertEquals(-1, params.width); assertEquals(-1, params.height)
                            children.add(view)
                        }
                    }
                    history.add(method.name); hook?.invoke(method.name)
                    if (throwAt == method.name) error("physical failure at " + method.name)
                    if (method.name == "prepare") view else null
                }
                "toString" -> "invocation-local placeholder effect port"
                "hashCode" -> System.identityHashCode(self)
                "equals" -> self === a.singleOrNull()
                else -> error(method.name)
            } } catch (failure: AssertionError) { callbackAssertion = failure; throw failure }
        }
    }

    @Test fun factoryPublishesOnceWithoutIntervalsOrActivationAndNewAHasDistinctCores() {
        val x = LegacyGuidanceProcessContext.isolatedForTest()
        fun publish(): Pair<MainActivity, Any> {
            val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
            val o = ActiveGuidanceObservationState("factory")
            set(a, "activeGuidanceObservation", o)
            assertNull(get(a, "originalAViewOwnerBundleSlot"))
            val b = requireNotNull(call(a, "publishDormantOriginalAViewOwner", x, a, o))
            assertSame(b, get(a, "originalAViewOwnerBundleSlot"))
            assertNull(call(a, "publishDormantOriginalAViewOwner", x, a, o))
            assertSame(b, get(a, "originalAViewOwnerBundleSlot"))
            val f = get(b, "custody") as LegacyActivityHostCustody
            val r = get(b, "presentation") as LegacySdkInitPresentationCustody
            val v = get(b, "identity") as LegacyViewAttachmentIdentity
            val g = get(b, "guard") as LegacyViewMutationExclusion
            assertSame(x, get(b, "context")); assertSame(x, f.context)
            assertSame(a, (get(b, "activity") as WeakReference<*>).get())
            assertSame(o, (get(b, "observation") as WeakReference<*>).get())
            assertSame(a, (get(f, "hostRef") as WeakReference<*>).get())
            assertSame(o, (get(f, "ownerRef") as WeakReference<*>).get())
            assertSame(f, get(r, "custody"))
            assertSame(a, (get(r, "hostRef") as WeakReference<*>).get())
            assertSame(o, (get(r, "ownerRef") as WeakReference<*>).get())
            assertNull(get(r, "current")); assertNull(get(g, "current"))
            assertNull(get(v, "pending")); assertNull(v.currentToken())
            assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.generation.inspect().state)
            assertFalse(f.generation.inspect().clearingCompleted)
            assertNull(x.lineageHolder.currentLineage())
            assertEquals(LegacySdkLineageHolder.RequestPhase.NONE, x.lineageHolder.inspect().requestPhase)
            assertNull(get(a, "canvasHost")); assertNull(get(a, "naviView"))
            return a to b
        }
        val (_, b1) = publish(); val (_, b2) = publish()
        assertNotSame(b1, b2)
        for (name in listOf("custody", "presentation", "identity", "guard"))
            assertNotSame(name, get(b1, name), get(b2, name))
        assertNotSame((get(b1, "custody") as LegacyActivityHostCustody).generation,
            (get(b2, "custody") as LegacyActivityHostCustody).generation)
    }

    @Test fun factoryRejectsForeignOriginalOwnerAndInheritedMonitorBeforePublication() {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("original")
        val x = LegacyGuidanceProcessContext.isolatedForTest()
        set(a, "activeGuidanceObservation", o)
        assertNull(call(a, "publishDormantOriginalAViewOwner", x, mock(MainActivity::class.java), o))
        assertNull(call(a, "publishDormantOriginalAViewOwner", x, a, ActiveGuidanceObservationState("foreign")))
        synchronized(o) { assertNull(call(a, "publishDormantOriginalAViewOwner", x, a, o)) }
        assertNull(get(a, "originalAViewOwnerBundleSlot"))
        assertNotNull(call(a, "publishDormantOriginalAViewOwner", x, a, o))
    }

    @Test fun foreignBundleAndReconstructedCoreCombinationsNeverTransferR() {
        val f = Fixture(); val other = Fixture(context = f.context)
        val cases = mutableListOf(other.bundle)
        for (name in listOf("custody", "presentation", "identity", "guard")) {
            val values = listOf("activity", "observation", "context", "custody", "presentation", "identity", "guard")
                .map { if (it == name) get(other.bundle, it) else get(f.bundle, it) }.toTypedArray()
            cases.add(make("OriginalAViewOwnerBundle", *values))
        }
        for (b in cases) {
            val p = Physical(f); f.clearHistory()
            assertEquals("NOT_ACCEPTED", display(f, p, bundle = b))
            assertTrue(p.history.isEmpty())
            assertTrue(f.presentation.matches(f.r, f.custody, f.a, f.o))
            assertNull(get(f.guard, "current"))
            Mockito.verify(f.presentation, Mockito.never()).retireExact(f.r)
        }
        assertSame(f.bundle, get(f.a, "originalAViewOwnerBundleSlot"))
        assertEquals("NOT_ACCEPTED", (call(other.a, "showDormantOriginalAPlaceholder", f.bundle,
            f.r, "message", mode("PRE_RESUME_EMPTY"), Physical(other).port) as Enum<*>).name)
    }

    @Test fun staleRWrongOAndLostWeakOriginalRejectWithoutCleanup() {
        for (loss in listOf("R", "O", "weakA", "weakO", "slot")) {
            val f = Fixture(active = false); val p = Physical(f)
            when (loss) {
                "R" -> f.presentation.begin()
                "O" -> set(f.a, "activeGuidanceObservation", ActiveGuidanceObservationState("foreign"))
                "weakA" -> (get(f.bundle, "activity") as WeakReference<*>).clear()
                "weakO" -> (get(f.bundle, "observation") as WeakReference<*>).clear()
                "slot" -> set(f.a, "originalAViewOwnerBundleSlot", Fixture().bundle)
            }
            f.clearHistory()
            assertEquals("NOT_ACCEPTED", display(f, p, bootstrap = true))
            assertTrue(p.history.isEmpty())
            Mockito.verify(f.presentation, Mockito.never()).retireExact(f.r)
            Mockito.verify(f.guard, Mockito.never()).tryAcquire()
        }
    }

    @Test fun actualOffLaneAndInheritedOMonitorRejectFactoryAndMediator() {
        val f = Fixture(active = false); val p = Physical(f)
        synchronized(f.o) {
            assertEquals("NOT_ACCEPTED", display(f, p, bootstrap = true))
        }
        val result = AtomicReference<String>(); val failure = AtomicReference<Throwable?>()
        val worker = Thread {
            try {
                result.set(display(f, p, bootstrap = true))
                val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
                val o = ActiveGuidanceObservationState("worker")
                set(a, "activeGuidanceObservation", o)
                assertNull(call(a, "publishDormantOriginalAViewOwner", f.context, a, o))
            } catch (t: Throwable) { failure.set(t) }
        }
        worker.start(); worker.join(5000); assertFalse(worker.isAlive)
        failure.get()?.let { throw it }
        assertEquals("NOT_ACCEPTED", result.get()); assertTrue(p.history.isEmpty())
        assertTrue(f.presentation.matches(f.r, f.custody, f.a, f.o))
        Mockito.verify(f.guard, Mockito.never()).tryAcquire()
    }

    @Test fun bootstrapFreshInactiveNoLineageDisplaysWithoutNavigationToken() {
        val f = Fixture(active = false); val p = Physical(f); f.clearHistory()
        assertNull(f.holder.currentLineage())
        assertEquals("DISPLAYED", display(f, p, bootstrap = true))
        assertEquals(listOf("prepare", "remove", "add"), p.history)
        assertEquals(1, p.parentReads); assertEquals(listOf(p.view), p.children)
        noNavigation(f); f.terminal()
        assertEquals(LegacyHostGeneration.Effect.INACTIVE,
            f.process.effectAtDelivery(f.h, null, null, f.a, f.o))
        assertEquals(0, Mockito.mockingDetails(f.v).invocations.count { it.method.name.substringBefore(' "beginAttachment" })) == "beginAttachment" })
        assertNull(f.holder.currentLineage())
        assertFalse(f.h.inspect().clearingCompleted)
    }

    @Test fun bootstrapCannotReviveAfterAnyLifecycleProgressionOrUnknownClear() {
        for (loss in listOf("start", "pause", "stop", "resume", "destroy", "unknown", "active")) {
            val f = Fixture(active = false); val p = Physical(f)
            when (loss) {
                "start" -> f.custody.clearForStart {}
                "pause" -> f.custody.clearForPause {}
                "stop" -> f.custody.clearForStop {}
                "resume" -> f.activate()
                "destroy" -> f.custody.destroy {}
                "unknown" -> f.custody.clearForStart { error("unknown owner cleanup") }
                "active" -> f.process.markActive(f.h, f.a)
            }
            f.clearHistory()
            assertEquals("REFUSED", display(f, p, bootstrap = true)); assertTrue(p.history.isEmpty())
            f.terminal()
        }
    }

    @Test fun runtimeRequiresCurrentButAllowsEmptyWithoutLineage() {
        val inactive = Fixture(active = false); inactive.clearHistory()
        assertEquals("REFUSED", display(inactive)); inactive.terminal()
        val f = Fixture(); val p = Physical(f); f.clearHistory()
        assertNull(f.holder.currentLineage())
        val captured = capture(f)
        assertEquals("AlreadyDenied", captured.javaClass.simpleName)
        assertEquals("GENUINE_EMPTY", (get(captured, "reason") as Enum<*>).name)
        p.children.add(mock(View::class.java))
        assertEquals("DISPLAYED", display(f, p)); assertEquals(listOf(p.view), p.children)
        noNavigation(f); assertNull(f.holder.currentLineage()); f.terminal()
        assertNull(get(f.v, "pending"))
    }

    @Test fun nativePortPreservesMessageAppearanceAndRealFrameParentWithNoLiveOnCreate() {
        val a = Robolectric.buildActivity(MainActivity::class.java).get()
        val o = get(a, "activeGuidanceObservation") as ActiveGuidanceObservationState
        val x = LegacyGuidanceProcessContext.isolatedForTest()
        val b = requireNotNull(call(a, "publishDormantOriginalAViewOwner", x, a, o))
        val r = get(b, "presentation") as LegacySdkInitPresentationCustody
        val attempt = r.begin()!!
        val canvas = FrameLayout(RuntimeEnvironment.getApplication())
        canvas.addView(TextView(RuntimeEnvironment.getApplication()))
        set(a, "canvasHost", canvas)
        val result = call(a, "showDormantOriginalAPlaceholder", b, attempt, "native message",
            mode("PRE_RESUME_EMPTY"), make("NativeDormantPlaceholderEffectPort"))
        assertEquals("DISPLAYED", (result as Enum<*>).name)
        assertEquals(1, canvas.childCount)
        val view = canvas.getChildAt(0) as TextView
        assertEquals("native message", view.text.toString())
        assertEquals(Color.rgb(130, 145, 156), view.currentTextColor)
        assertEquals(18f, view.textSize / a.resources.displayMetrics.scaledDensity, 0.01f)
        assertEquals(Gravity.CENTER, view.gravity); assertSame(canvas, view.parent)
        assertEquals(-1, view.layoutParams.width); assertEquals(-1, view.layoutParams.height)
        assertNull((get(b, "identity") as LegacyViewAttachmentIdentity).currentToken())
        assertFalse(r.matches(attempt, get(b, "custody") as LegacyActivityHostCustody, a, o))
        assertNull(get(a, "naviView")); assertNull(get(a, "custodyAttachmentRecord"))
    }

    @Test fun busySharedGuardConsumesOnlyAcceptedRAndDoesNotReleaseOccupiedPermit() {
        val f = Fixture(); val occupied = f.guard.tryAcquire()!!
        f.clearHistory(); val p = Physical(f)
        assertEquals("REFUSED", display(f, p)); assertTrue(p.history.isEmpty())
        assertTrue(f.guard.owns(occupied)); assertFalse(f.presentation.matches(f.r, f.custody, f.a, f.o))
        assertEquals(1, Mockito.mockingDetails(f.guard).invocations.count { it.method.name.substringBefore(' "tryAcquire" })) == "tryAcquire" })
        assertEquals(0, Mockito.mockingDetails(f.guard).invocations.count { it.method.name.substringBefore(' "releaseExact" })) == "releaseExact" })
        assertTrue(f.guard.releaseExact(occupied))
    }

    @Test fun nestedPlaceholderBusyAndCompetingWriterCannotAcquireHeldG() {
        val f = Fixture(); val p = Physical(f)
        p.hook = { stage -> if (stage == "prepare") {
            assertNull(f.guard.tryAcquire())
            val nestedR = f.presentation.begin()!!
            val nested = Physical(f)
            assertEquals("REFUSED", display(f, nested, r = nestedR))
            assertTrue(nested.history.isEmpty()); assertTrue(f.guard.owns(p.permit!!))
        } }
        f.clearHistory()
        assertEquals("REFUSED", display(f, p))
        assertEquals(listOf("prepare"), p.history); assertEquals(0, p.parentReads)
        assertFalse(f.guard.owns(p.permit!!))
        assertFalse(f.presentation.matches(f.r, f.custody, f.a, f.o))
        assertEquals(1, Mockito.mockingDetails(f.guard).invocations.count { it.method.name.substringBefore(' "releaseExact" })) == "releaseExact" })
    }

    @Test fun attachmentOnlyAndAmbiguousRawRecordRefuseAndPreserveAllOriginals() {
        for (kind in listOf("attachment", "rawOnly", "recordOnly", "mismatch")) {
            val f = Fixture(); f.attach()
            val t = f.v.currentToken()!!; val record = get(f.a, "custodyAttachmentRecord")
            when (kind) {
                "rawOnly" -> set(f.a, "custodyAttachmentRecord", null)
                "recordOnly" -> set(f.a, "naviView", null)
                "mismatch" -> set(f.a, "naviView", mock(KNNaviView::class.java))
            }
            val beforeRecord = get(f.a, "custodyAttachmentRecord"); val beforeRaw = get(f.a, "naviView")
            val p = Physical(f); p.children.add(f.w); f.clearHistory()
            assertEquals("REFUSED", display(f, p)); assertTrue(p.history.isEmpty())
            assertSame(t, f.v.currentToken()); assertSame(beforeRecord, get(f.a, "custodyAttachmentRecord"))
            assertSame(beforeRaw, get(f.a, "naviView")); assertEquals(listOf(f.w), p.children)
            if (kind == "attachment") {
                assertSame(record, beforeRecord)
                assertEquals("MISSING_ENDPOINT_PROVENANCE", (get(capture(f), "reason") as Enum<*>).name)
            }
            f.terminal()
        }
    }

    @Test fun pendingAndExistingBarrierRefuseWithoutStealOrDebtErase() {
        val pending = Fixture(); val g = pending.guard.tryAcquire()!!
        assertTrue(call(pending.a, "beginDormantCustodyAttachment", pending.custody,
            pending.presentation, pending.r, pending.guard, g, pending.l, pending.v) as Boolean)
        val frame = requireNotNull(get(pending.a, "pendingCustodyAttachment"))
        val attempt = get(frame, "attempt") as LegacyViewAttachmentIdentity.Attempt
        assertTrue(pending.guard.releaseExact(g)); pending.r = pending.presentation.begin()!!
        pending.clearHistory(); val pp = Physical(pending)
        assertEquals("REFUSED", display(pending, pp)); assertTrue(pp.history.isEmpty())
        assertSame(frame, get(pending.a, "pendingCustodyAttachment"))
        assertTrue(pending.v.matchesPending(attempt, pending.h, pending.l)); pending.terminal()
        Mockito.verify(pending.v, Mockito.never()).abort(attempt)
        val f = Fixture(); f.attach(); f.create()
        val selected = ticket(capture(f))
        call(f.a, "denyDormantOldCustodyRetirement", selected)
        val b = get(f.a, "oldCustodyRetirementBarrier")
        val t = f.v.currentToken(); val record = get(f.a, "custodyAttachmentRecord")
        f.clearHistory(); val p = Physical(f)
        assertEquals("REFUSED", display(f, p)); assertTrue(p.history.isEmpty())
        assertSame(b, get(f.a, "oldCustodyRetirementBarrier")); assertSame(t, f.v.currentToken())
        assertSame(record, get(f.a, "custodyAttachmentRecord")); assertSame(f.w, get(f.a, "naviView"))
        f.terminal()
    }

    @Test fun noEntryRetiresExactTokenBeforeOwnFieldsAndBeforePlaceholderEffects() {
        val f = Fixture(); f.attach(); f.create()
        val record = get(f.a, "custodyAttachmentRecord")!!; val t = f.v.currentToken()!!
        f.clearHistory()
        Mockito.doAnswer {
            assertSame(record, get(f.a, "custodyAttachmentRecord")); assertSame(f.w, get(f.a, "naviView"))
            val b = get(f.a, "oldCustodyRetirementBarrier")!!
            assertTrue(get(b, "localDenialConfirmed") as Boolean)
            assertTrue(f.guard.owns(get(f.guard, "current") as LegacyViewMutationExclusion.Permit))
            it.callRealMethod()
        }.`when`(f.v).retireExact(t)
        val p = Physical(f); p.children.add(f.w)
        assertEquals("DISPLAYED", display(f, p)); noNavigation(f)
        assertEquals(listOf(p.view), p.children); assertEquals(1, p.parentReads)
        Mockito.verify(f.v, Mockito.times(1)).retireExact(t)
        assertTrue(get(f.owner!!, "retirementExternalFinished") as Boolean)
        f.terminal()
    }

    @Test fun onwardViewCompletionPreservesSdkDelegatesAndDoesNotBorrowHostSweep() {
        val typed = TypedGuidance()
        val f = Fixture(guidanceFake = GuidanceFake(result = typed.guidance))
        f.attach(); f.create(); f.start()
        assertNull(get(f.a, "originalRootCustodySlot"))
        val pair = get(f.a, "originalPairSlot")!!
        val endpoint = get(f.a, "endpointPublicationSlot") as LegacyGuidanceHostIngress
        val binding = endpoint.weakIngress.binding
        val values = typed.values(); val hBefore = f.h.inspect()
        val t = f.v.currentToken()!!
        assertEquals("ONWARD_VIEW", (get(ticket(capture(f)), "kind") as Enum<*>).name)
        f.clearHistory(); val p = Physical(f)
        assertEquals("DISPLAYED", display(f, p)); noNavigation(f)
        assertTrue(endpoint.weakIngress.detached.get())
        assertTrue(binding.epoch.inspect().lossMask and (1 shl LegacyGuidanceDelegateEpoch.Loss.VIEW.ordinal) != 0)
        assertEquals(hBefore, f.h.inspect()); assertEquals(values, typed.values())
        assertTrue(get(pair, "publicationUsed") as Boolean)
        assertNull(get(f.owner!!, "hostCleanupDebt"))
        Mockito.verify(f.v).retireExact(t); f.terminal()
    }

    @Test fun unresolvedOnwardDropKeepsDebtAndNeverPreparesPlaceholder() {
        val typed = TypedGuidance()
        val f = Fixture(guidanceFake = GuidanceFake(result = typed.guidance))
        f.attach(); f.create(); f.start()
        val endpoint = get(f.a, "endpointPublicationSlot") as LegacyGuidanceHostIngress
        val cap = requireNotNull((get(endpoint, "capsule") as AtomicReference<*>).get())
        val port = Proxy.newProxyInstance(LegacyGuidanceHostIngress.OriginalAPort::class.java.classLoader,
            arrayOf(LegacyGuidanceHostIngress.OriginalAPort::class.java)) { _, method, _ ->
            when (method.name) {
                "isOnOriginalLane" -> true
                "dropExact" -> false
                else -> error(method.name)
            }
        }
        set(cap, "port", port); f.clearHistory(); val p = Physical(f)
        assertEquals("REFUSED", display(f, p)); assertTrue(p.history.isEmpty())
        val b = get(f.a, "oldCustodyRetirementBarrier")!!
        assertTrue(get(b, "localDenialConfirmed") as Boolean)
        assertNull(f.v.currentToken()); assertNull(get(f.a, "naviView"))
        assertSame(endpoint, get(f.a, "endpointPublicationSlot")); f.terminal()
    }

    @Test fun completionLossOrForeignSuccessorStopsPhysicalWithoutErasingSuccessor() {
        for (loss in listOf("R", "H", "L", "canvas", "token", "raw", "record", "root", "pair", "endpoint")) {
            val f = Fixture(guidanceFake = GuidanceFake(result = TypedGuidance().guidance))
            f.attach(); f.create(); f.start()
            val successor = Fixture(guidanceFake = GuidanceFake(result = TypedGuidance().guidance))
            successor.attach(); successor.create(); successor.start()
            val successorPair = requireNotNull(get(successor.a, "originalPairSlot"))
            val successorEndpoint = requireNotNull(get(successor.a, "endpointPublicationSlot"))
            val oldEndpoint = get(f.a, "endpointPublicationSlot") as LegacyGuidanceHostIngress
            val endpoint = Mockito.spy(oldEndpoint)
            set(get(f.a, "originalPairSlot")!!, "publishedEndpoint", WeakReference(endpoint))
            set(f.a, "endpointPublicationSlot", endpoint)
            var nextToken: LegacyViewAttachmentIdentity.Token? = null
            var mutationEntered = false
            Mockito.doAnswer { invocation ->
                val report = invocation.callRealMethod()
                mutationEntered = true
                when (loss) {
                    "R" -> f.presentation.begin()
                    "H" -> f.custody.clearForPause {}
                    "L" -> f.holder.admitInit()
                    "canvas" -> set(f.a, "canvasHost", successor.canvas)
                    "token" -> {
                        val p = (f.v.beginAttachment(f.h, f.l) as LegacyViewAttachmentIdentity.BeginResult.Begun).attempt
                        nextToken = (f.v.commitAttached(p) as LegacyViewAttachmentIdentity.CommitResult.Attached).token
                    }
                    "raw" -> set(f.a, "naviView", successor.w)
                    "record" -> set(f.a, "custodyAttachmentRecord", get(successor.a, "custodyAttachmentRecord"))
                    "root" -> set(f.a, "originalRootCustodySlot", successor.owner)
                    "pair" -> set(f.a, "originalPairSlot", successorPair)
                    "endpoint" -> set(f.a, "endpointPublicationSlot", successorEndpoint)
                }
                report
            }.`when`(endpoint).detach(LegacyGuidanceHostIngress.DetachReason.VIEW)
            f.clearHistory(); val p = Physical(f)
            assertEquals("REFUSED", display(f, p)); assertTrue(p.history.isEmpty())
            assertTrue("controlled real completion seam entered: " + loss, mutationEntered)
            if (loss == "token") assertSame(nextToken, f.v.currentToken())
            if (loss == "raw") assertSame(successor.w, get(f.a, "naviView"))
            if (loss == "record") assertSame(get(successor.a, "custodyAttachmentRecord"), get(f.a, "custodyAttachmentRecord"))
            if (loss == "root") assertSame(successor.owner, get(f.a, "originalRootCustodySlot"))
            if (loss == "pair") assertSame(successorPair, get(f.a, "originalPairSlot"))
            if (loss == "endpoint") assertSame(successorEndpoint, get(f.a, "endpointPublicationSlot"))
            f.terminal()
        }
    }

    @Test fun physicalLossAtEachSeamStopsNextEffectAndDoesNotAutoReleaseGuard() {
        for (stage in listOf("prepare", "remove", "add", "parent")) {
            for (loss in listOf("R", "H", "canvas", "V", "slot")) {
                val f = Fixture(); val p = Physical(f)
                var successorR: LegacySdkInitPresentationCustody.Attempt? = null
                var successorT: LegacyViewAttachmentIdentity.Token? = null
                p.hook = { current -> if (current == stage) {
                    when (loss) {
                        "R" -> successorR = f.presentation.begin()
                        "H" -> f.custody.clearForPause {}
                        "canvas" -> set(f.a, "canvasHost", mock(FrameLayout::class.java))
                        "V" -> {
                            val attempt = (f.v.beginAttachment(f.h, f.l) as LegacyViewAttachmentIdentity.BeginResult.Begun).attempt
                            successorT = (f.v.commitAttached(attempt) as LegacyViewAttachmentIdentity.CommitResult.Attached).token
                        }
                        "slot" -> set(f.a, "originalAViewOwnerBundleSlot", Fixture().bundle)
                    }
                    assertTrue(f.guard.owns(p.permit!!))
                } }
                f.clearHistory()
                assertEquals("REFUSED", display(f, p))
                assertEquals(if (stage == "prepare") listOf("prepare") else if (stage == "remove")
                    listOf("prepare", "remove") else listOf("prepare", "remove", "add"), p.history)
                assertEquals(if (stage == "parent") 1 else 0, p.parentReads)
                assertFalse(f.guard.owns(p.permit!!))
                successorR?.let { assertTrue(f.presentation.matches(it, f.custody, f.a, f.o)) }
                successorT?.let { assertSame(it, f.v.currentToken()) }
                if (stage == "remove") assertTrue(p.children.isEmpty())
                if (stage == "add" || stage == "parent") assertEquals(listOf(p.view), p.children)
                f.terminal()
            }
        }
    }

    @Test fun selectedOldLineageLossAtEachPhysicalSeamNeverReissuesNavigationOrRetries() {
        for (stage in listOf("prepare", "remove", "add", "parent")) {
            val f = Fixture(); f.attach(); f.create(); val p = Physical(f)
            p.hook = { if (it == stage) { f.holder.admitInit(); assertTrue(f.guard.owns(p.permit!!)) } }
            f.clearHistory()
            assertEquals("REFUSED", display(f, p))
            assertNull(f.v.currentToken()); assertNull(get(f.a, "naviView"))
            assertNull(get(f.a, "custodyAttachmentRecord"))
            assertEquals(if (stage == "prepare") 1 else if (stage == "remove") 2 else 3, p.history.size)
            f.terminal()
        }
    }

    @Test fun ordinaryPhysicalThrowsAndParentMismatchLeaveOnlyEnteredEffects() {
        for (stage in listOf("prepare", "remove", "add", "parent", "mismatch")) {
            val f = Fixture(); val p = Physical(f)
            if (stage == "mismatch") p.parent = mock(FrameLayout::class.java) else p.throwAt = stage
            p.children.add(mock(View::class.java)); f.clearHistory()
            assertEquals("REFUSED", display(f, p))
            assertEquals(if (stage == "prepare") 1 else if (stage == "remove") 2 else 3, p.history.size)
            assertEquals(if (stage == "parent" || stage == "mismatch") 1 else 0, p.parentReads)
            if (stage == "remove") assertTrue(p.children.isEmpty())
            if (stage == "add" || stage == "parent" || stage == "mismatch") assertEquals(listOf(p.view), p.children)
            noNavigation(f); f.terminal()
        }
    }

    @Test fun terminalRThrowStillAttemptsGReleaseAndCannotReturnDisplayed() {
        val f = Fixture(); val p = Physical(f)
        Mockito.doThrow(IllegalStateException("retire failure")).`when`(f.presentation).retireExact(f.r)
        f.clearHistory()
        try { display(f, p); fail("terminal failure must propagate") }
        catch (expected: IllegalStateException) { assertEquals("retire failure", expected.message) }
        assertEquals(listOf("prepare", "remove", "add"), p.history)
        assertNull(get(f.guard, "current"))
        assertEquals(1, Mockito.mockingDetails(f.guard).invocations.count { it.method.name.substringBefore(' "releaseExact" })) == "releaseExact" })
    }

    @Test fun bookkeepingThrowStillAttemptsExactRThenGAndLeavesSelectedDebt() {
        val f = Fixture(); f.attach(); f.create(); val t = f.v.currentToken()!!
        Mockito.doThrow(IllegalStateException("bookkeeping failure")).`when`(f.v).retireExact(t)
        f.clearHistory()
        try { display(f); fail("bookkeeping failure must propagate") }
        catch (expected: IllegalStateException) { assertEquals("bookkeeping failure", expected.message) }
        assertNotNull(get(f.a, "oldCustodyRetirementBarrier"))
        assertSame(t, f.v.currentToken()); assertSame(f.w, get(f.a, "naviView"))
        val order = Mockito.inOrder(f.v, f.presentation, f.guard)
        order.verify(f.v, Mockito.times(2)).retireExact(t)
        order.verify(f.presentation).retireExact(f.r)
        val releases = Mockito.mockingDetails(f.guard).invocations.filter { it.method.name.substringBefore(' "releaseExact" }) == "releaseExact" }
        assertEquals(1, releases.size)
        order.verify(f.guard).releaseExact(releases.single().arguments[0] as LegacyViewMutationExclusion.Permit)
        assertFalse(f.guard.owns(releases.single().arguments[0] as LegacyViewMutationExclusion.Permit))
    }

    @Test fun staleExactTerminalIdentitiesCannotAlterSuccessors() {
        val f = Fixture(); val p = Physical(f)
        assertEquals("DISPLAYED", display(f, p))
        val successorR = f.presentation.begin()!!; val successorG = f.guard.tryAcquire()!!
        assertFalse(f.presentation.retireExact(f.r)); assertFalse(f.guard.releaseExact(p.permit!!))
        assertTrue(f.presentation.matches(successorR, f.custody, f.a, f.o))
        assertTrue(f.guard.owns(successorG)); assertTrue(f.guard.releaseExact(successorG))
    }

    @Test fun fatalPhysicalFailurePropagatesAfterBestEffortTerminal() {
        for (fatal in listOf<Throwable>(ThreadDeath(), object : VirtualMachineError("modeled VM") {})) {
            val f = Fixture(); val p = Physical(f)
            p.hook = { if (it == "prepare") throw fatal }; f.clearHistory()
            try { display(f, p); fail("fatal must propagate") } catch (actual: Throwable) { assertSame(fatal, actual) }
            assertEquals(listOf("prepare"), p.history); f.terminal()
        }
    }

    @Test fun shapeIsPrivateImmutableAndPortHasExactlyThreeEffects() {
        val bundle = type("OriginalAViewOwnerBundle")
        assertTrue(Modifier.isPrivate(bundle.modifiers))
        val fields = bundle.declaredFields.filterNot { it.isSynthetic }
        assertEquals(setOf("activity", "observation", "context", "custody", "presentation", "identity", "guard"),
            fields.map { it.name }.toSet())
        assertTrue(fields.all { Modifier.isFinal(it.modifiers) })
        assertEquals(2, fields.count { it.type == WeakReference::class.java })
        assertEquals(setOf("prepare", "remove", "add"),
            type("DormantPlaceholderEffectPort").declaredMethods.map { it.name }.toSet())
        assertTrue(Modifier.isPrivate(type("DormantPlaceholderEffectPort").modifiers))
        assertTrue(Modifier.isPrivate(type("DormantPlaceholderResult").modifiers))
        assertTrue(Modifier.isPrivate(type("DormantPlaceholderMode").modifiers))
        val slot = MainActivity::class.java.getDeclaredField("originalAViewOwnerBundleSlot")
        assertTrue(Modifier.isPrivate(slot.modifiers))
        for (name in listOf("publishDormantOriginalAViewOwner", "showDormantOriginalAPlaceholder"))
            assertTrue(Modifier.isPrivate(MainActivity::class.java.declaredMethods.single { it.name == name }.modifiers))
    }
}
