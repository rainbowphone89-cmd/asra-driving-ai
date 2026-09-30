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
class DormantOldCustodyRetirementProofTest {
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
        val o = ActiveGuidanceObservationState("D290")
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

    @Test fun genuineEmptyIsNoObligationAndNeverAnArbitraryRetiredReceipt() {
        val f = Fixture()
        f.v.retireExact(f.v.currentToken()!!)
        set(f.a, "custodyAttachmentRecord", null); set(f.a, "naviView", null)
        val result = capture(f)
        assertEquals("AlreadyDenied", kind(result)); assertEquals("GENUINE_EMPTY", reason(result))
        assertNull(barrier(f)); assertEquals(0, f.guidanceFake.reads)
    }

    @Test fun tokenWithoutVisibleSlotsCannotBecomeEmpty() {
        val f = Fixture()
        set(f.a, "custodyAttachmentRecord", null); set(f.a, "naviView", null)
        assertEquals("Unresolved", kind(capture(f)))
        assertNotNull(f.v.currentToken()); assertNull(barrier(f))
    }

    @Test fun rawOnlyIsUnresolvedWithoutExternalCleanup() {
        val f = Fixture(); set(f.a, "custodyAttachmentRecord", null)
        assertEquals("Unresolved", kind(capture(f)))
        assertSame(f.w, get(f.a, "naviView")); assertEquals(0, f.guidanceFake.reads)
    }

    @Test fun recordOnlyAndDifferentRawAreRefusedWithoutClearingAnything() {
        for (missing in listOf(true, false)) {
            val f = Fixture(); val record = get(f.a, "custodyAttachmentRecord")
            val raw = if (missing) null else mock(KNNaviView::class.java)
            set(f.a, "naviView", raw)
            assertEquals("ForeignOrRefused", kind(capture(f)))
            assertSame(record, get(f.a, "custodyAttachmentRecord")); assertSame(raw, get(f.a, "naviView"))
            assertNull(barrier(f)); assertEquals(0, f.guidanceFake.reads)
        }
    }

    @Test fun lostWeakRawIsUnresolvedWithoutGuessing() {
        val f = Fixture(); val record = get(f.a, "custodyAttachmentRecord")!!
        (get(record, "view") as java.lang.ref.WeakReference<*>).clear()
        assertEquals("LOST_ORIGINAL", reason(capture(f)))
        assertSame(f.w, get(f.a, "naviView")); assertNull(barrier(f))
    }

    @Test fun existingPendingIsNeitherStolenNorAborted() {
        val f = Fixture(); val r = f.presentation.begin()!!; val g = f.guard.tryAcquire()!!
        assertTrue(call(f.a, "beginDormantCustodyAttachment", f.custody, f.presentation, r,
            f.guard, g, f.l, f.v) as Boolean)
        val frame = get(f.a, "pendingCustodyAttachment")!!
        assertEquals("EXISTING_PENDING", reason(capture(f)))
        assertSame(frame, get(f.a, "pendingCustodyAttachment"))
        assertTrue(f.v.matchesPending(get(frame, "attempt") as LegacyViewAttachmentIdentity.Attempt, f.h, f.l))
        assertTrue(f.guard.owns(g)); assertTrue(f.presentation.matches(r, f.custody, f.a, f.o))
    }

    @Test fun exactRootRecordCaptureDenialAndNoEntryCompletionAreSeparate() {
        val f = Fixture(); val owner = f.create(); val record = get(f.a, "custodyAttachmentRecord")!!
        val captured = capture(f); assertEquals("Captured", kind(captured)); assertFalse(f.retired())
        val t = ticket(captured)
        assertSame(record, get(t, "record")); assertSame(owner, get(t, "root"))
        assertTrue(call(owner, "ownsRetirementRecord", f.a, record) as Boolean)
        assertEquals("DeniedPendingCleanup", kind(deny(f, t)))
        assertTrue(f.retired()); assertNotNull(barrier(f)); assertNull(get(owner, "capsule"))
        assertTrue((get(owner, "prepared") as LegacyGuidancePreparedEvidence).inspect().retired)
        assertTrue(f.c.inspect().preparationDisarmed)
        assertNotNull(get(f.o, "pendingLaunch"))
        assertEquals("RetiredExact", kind(complete(f, t)))
        assertNull(barrier(f)); assertNull(get(f.a, "originalRootCustodySlot"))
        assertEquals("EXACT_PENDING_CLEARED", (get(owner, "hostCleanupResult") as Enum<*>).name)
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
        assertNotNull(f.v.currentToken()); assertSame(record, get(f.a, "custodyAttachmentRecord"))
        assertSame(f.w, get(f.a, "naviView")); assertEquals(0, f.guidanceFake.reads)
    }

    @Test fun foreignRecordForSameRawCannotAuthenticateRoot() {
        val f = Fixture(); val owner = f.create(); val record = get(f.a, "custodyAttachmentRecord")!!
        val fields = listOf("activity", "observation", "view", "process", "generation", "holder", "lineage", "identity", "token")
        val foreign = make("CustodyAttachmentRecord", *fields.map { get(record, it) }.toTypedArray())
        assertFalse(call(owner, "ownsRetirementRecord", f.a, foreign) as Boolean)
        set(f.a, "custodyAttachmentRecord", foreign)
        assertEquals("ForeignOrRefused", kind(capture(f)))
        assertFalse(f.retired()); assertSame(foreign, get(f.a, "custodyAttachmentRecord"))
    }

    @Test fun foreignRootAndCanonicalHolderSubstitutionCannotRetire() {
        val f = Fixture(); f.create(); val other = Fixture(); val foreign = other.create()
        set(f.a, "originalRootCustodySlot", foreign)
        assertEquals("ForeignOrRefused", kind(capture(f))); assertFalse(other.retired())
        set(f.a, "originalRootCustodySlot", f.owner)
        val record = get(f.a, "custodyAttachmentRecord")!!
        set(record, "holder", other.holder)
        assertEquals("ForeignOrRefused", kind(capture(f)))
        assertFalse(f.retired()); assertNull(barrier(f))
    }

    @Test fun actualPairCarriesOriginalRecordAndOneWeakPublishedEndpoint() {
        val (f, _) = transferred(); val pair = get(f.a, "originalPairSlot")!!
        val e = endpoint(f); val record = get(f.owner!!, "attachment")
        assertSame(record, get(pair, "attachment"))
        assertSame(e, (get(pair, "publishedEndpoint") as java.lang.ref.WeakReference<*>).get())
        assertTrue(get(pair, "publicationUsed") as Boolean)
        assertFalse(call(pair, "markPublished", mock(LegacyGuidanceHostIngress::class.java)) as Boolean)
        assertSame(e, (get(pair, "publishedEndpoint") as java.lang.ref.WeakReference<*>).get())
        assertEquals("Captured", kind(capture(f)))
    }

    @Test fun guardedPublicationCannotReplaceEndpointOrItsWeakLink() {
        val (f, _) = transferred(); val pair = get(f.a, "originalPairSlot")!!; val e = endpoint(f)
        val port = make("LegacyGuidanceOriginalAPort", f.a, pair)
        assertFalse(call(port, "publishExact", mock(LegacyGuidanceHostIngress::class.java), get(pair, "key")) as Boolean)
        assertSame(e, endpoint(f))
        assertSame(e, (get(pair, "publishedEndpoint") as java.lang.ref.WeakReference<*>).get())
    }

    @Test fun onwardRootNullViewRetirementKeepsSdkSlotsAndHostClaim() {
        val (f, typed) = transferred(); val e = endpoint(f); val b = e.weakIngress.binding
        val slots = typed.values(); val debtBefore = get(f.o, "pendingLaunch")
        assertNotNull(debtBefore)
        val t = ticket(capture(f)); assertEquals("ONWARD_VIEW", (get(t, "kind") as Enum<*>).name)
        assertEquals("DeniedPendingCleanup", kind(deny(f, t)))
        assertFalse(e.weakIngress.detached.get()) // local E denial does not steal detach's CAS.
        assertFalse(b.epoch.inspect().revoked)
        assertNotEquals(0, b.epoch.inspect().lossMask and (1 shl LegacyGuidanceDelegateEpoch.Loss.VIEW.ordinal))
        assertNull(b.epoch.claimDelivery())
        assertEquals("RetiredExact", kind(complete(f, t)))
        assertTrue(e.weakIngress.detached.get()); assertFalse(b.epoch.inspect().revoked)
        assertEquals(slots, typed.values()); assertNotNull(get(f.o, "pendingLaunch"))
        assertNull(get(f.owner!!, "hostCleanupDebt")); assertNull(barrier(f))
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
        assertFalse(f.c.inspect().reuseConsumed); assertNotNull(f.v.currentToken())
    }

    @Test fun consumedOnwardHistorySurvivesDisarmFalseAndViewLoss() {
        val (f, typed) = transferred(); val e = endpoint(f); val b = e.weakIngress.binding
        assertTrue(b.ownership.enter(b.attempt, b.identity))
        assertFalse(b.ownership.disarm(b.attempt))
        val t = ticket(capture(f)); deny(f, t)
        assertEquals("RetiredExact", kind(complete(f, t)))
        assertEquals(LegacyGuidanceOwnership.Phase.CONSUMED, f.c.inspect().phase)
        assertTrue(f.c.inspect().reuseConsumed); assertFalse(b.epoch.inspect().revoked)
        assertEquals(6, typed.values().filterNotNull().size)
    }

    @Test fun missingPairEndpointProvenanceNeverUsesLatestSlot() {
        val (f, _) = transferred(); val e = endpoint(f); val pair = get(f.a, "originalPairSlot")!!
        (get(pair, "publishedEndpoint") as java.lang.ref.WeakReference<*>).clear()
        assertEquals("MISSING_ENDPOINT_PROVENANCE", reason(capture(f)))
        assertFalse(e.weakIngress.detached.get()); assertSame(e, endpoint(f)); assertNull(barrier(f))
    }

    @Test fun foreignOnwardEndpointIsPreservedBeforeAnyDenial() {
        val (f, _) = transferred(); val old = endpoint(f); val foreign = mock(LegacyGuidanceHostIngress::class.java)
        set(f.a, "endpointPublicationSlot", foreign)
        assertEquals("Unresolved", kind(capture(f)))
        assertSame(foreign, endpoint(f)); assertFalse(old.weakIngress.detached.get())
        Mockito.verifyNoInteractions(foreign)
    }

    @Test fun activeLexicalInstallerCannotBeBorrowed() {
        val typed = TypedGuidance(); val f = Fixture(guidanceFake = GuidanceFake(result = typed.guidance))
        f.create(); var observed: Any? = null
        f.guidanceFake.mutation = { observed = capture(f) }
        f.start()
        assertEquals("Unresolved", kind(observed!!)); assertEquals("ACTIVE_INSTALLER", reason(observed!!))
        assertNull(barrier(f)); assertEquals(6, typed.values().filterNotNull().size)
    }

    @Test fun detachTrueWithDropFalseOrThrowKeepsBarrierAndExactSlots() {
        for (throws in listOf(false, true)) {
            val (f, typed) = transferred(); val e = endpoint(f); var calls = 0
            installDropModel(e) { calls++; if (throws) error("modeled drop") else false }
            val t = ticket(capture(f)); deny(f, t)
            val result = complete(f, t)
            assertEquals("Unresolved", kind(result)); assertTrue(e.weakIngress.detached.get())
            assertSame(e, endpoint(f)); assertNotNull(barrier(f)); assertEquals(1, calls)
            assertEquals("Unresolved", kind(complete(f, t))); assertEquals(1, calls)
            assertEquals(6, typed.values().filterNotNull().size)
        }
    }

    @Test fun alreadyDetachedIsAmbiguousAndNotRetiredExact() {
        val (f, _) = transferred(); val e = endpoint(f)
        installDropModel(e) { false }
        assertTrue(e.detach(LegacyGuidanceHostIngress.DetachReason.VIEW).detached)
        val t = ticket(capture(f)); deny(f, t)
        assertEquals("Unresolved", kind(complete(f, t)))
        assertEquals("ENDPOINT_UNRESOLVED", reason(complete(f, t))); assertNotNull(barrier(f))
    }

    @Test fun detachThrowRetainsDebtWithoutRetry() {
        val (f, _) = transferred(); val old = endpoint(f); val spy = Mockito.spy(old)
        Mockito.doThrow(IllegalStateException("modeled detach")).`when`(spy)
            .detach(LegacyGuidanceHostIngress.DetachReason.VIEW)
        val pair = get(f.a, "originalPairSlot")!!
        set(pair, "publishedEndpoint", java.lang.ref.WeakReference(spy)); set(f.a, "endpointPublicationSlot", spy)
        val t = ticket(capture(f)); deny(f, t)
        assertEquals("ENDPOINT_UNRESOLVED", reason(complete(f, t)))
        assertNotNull(barrier(f)); assertEquals("Unresolved", kind(complete(f, t)))
        Mockito.verify(spy, Mockito.times(1)).detach(LegacyGuidanceHostIngress.DetachReason.VIEW)
    }

    @Test fun barrierCannotBecomeEmptyWhenVisibleFieldsDisappear() {
        val (f, _) = transferred(); val e = endpoint(f); installDropModel(e) { false }
        val t = ticket(capture(f)); deny(f, t); complete(f, t)
        val debt = barrier(f)
        for (name in listOf("custodyAttachmentRecord", "naviView", "originalRootCustodySlot",
            "originalPairSlot", "acceptedProducerSlot", "endpointPublicationSlot")) set(f.a, name, null)
        f.v.retireExact(f.v.currentToken()!!)
        assertEquals("Unresolved", kind(capture(f))); assertSame(debt, barrier(f))
    }

    @Test fun staleOrUnfinishedBarrierCannotBeClearedByIdentityGuess() {
        val f = Fixture(); f.create(); val t = ticket(capture(f)); deny(f, t)
        val current = barrier(f)!!; val stale = make("OldCustodyRetirementBarrier", t)
        set(stale, "boundedCompletionConfirmed", true)
        assertFalse(call(f.a, "clearExactOldRetirementBarrier", stale) as Boolean)
        assertFalse(call(f.a, "clearExactOldRetirementBarrier", current) as Boolean)
        assertSame(current, barrier(f))
    }

    @Test fun localDenialAndBarrierPrecedeEndpointSeamWithoutRootLock() {
        for (throws in listOf(false, true)) {
            val f = Fixture(); val owner = f.create(); val pair = make("OriginalPair",
                get(owner, "attachment"), get(owner, "key"), get(owner, "root"), get(owner, "claim"),
                LegacyGuidanceOwnership.Mode.INIT, java.lang.ref.WeakReference(f.w), java.lang.ref.WeakReference(f.driver.trip))
            // Modeled endpoint obligation, attached to this exact NO_ENTRY owner in the fixture only.
            val p = get(owner, "prepared") as LegacyGuidancePreparedEvidence
            val claimBinding = get(owner, "binding") as LegacyGuidancePreparedEvidence.ClaimBinding
            val identity = LegacyGuidanceOwnership.Identity(p.mode, p.rootMarker, claimBinding.claimMarker,
                p.lineageMarker, f.c.marker(LegacyGuidanceOwnership.Role.GUIDANCE),
                f.c.marker(LegacyGuidanceOwnership.Role.TRIP), p.hostMarker, p.viewMarker,
                f.c.marker(LegacyGuidanceOwnership.Role.DELEGATE_EPOCH))
            val binding = LegacyGuidanceFirstStartAssociation.Binding.reserve(f.c, p.attempt, identity)!!
            val e = Mockito.mock(LegacyGuidanceHostIngress::class.java)
            val weak = LegacyGuidanceHostIngress.WeakIngress(binding, e)
            Mockito.`when`(e.weakIngress).thenReturn(weak)
            set(owner, "composeEndpoint", e); set(owner, "composeBinding", binding)
            set(f.a, "originalPairSlot", pair); set(f.a, "endpointPublicationSlot", e)
            assertTrue(call(pair, "markPublished", e) as Boolean)
            var calls = 0
            Mockito.`when`(e.detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)).thenAnswer {
                calls++; assertTrue(f.retired()); assertNotNull(barrier(f))
                assertFalse(Thread.holdsLock(get(owner, "lock")!!))
                assertTrue((get(owner, "prepared") as LegacyGuidancePreparedEvidence).inspect().retired)
                if (throws) error("modeled NO_ENTRY detach")
                LegacyGuidanceHostIngress.DetachReport(false, LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)
            }
            val t = ticket(capture(f)); deny(f, t)
            assertEquals(0, calls)
            assertEquals("Unresolved", kind(complete(f, t))); assertEquals(1, calls)
            call(owner, "retire"); assertEquals(1, calls); assertNotNull(barrier(f))
            assertTrue(get(owner, "cleanupUnresolved") as Boolean)
        }
    }

    @Test fun inheritedMonitorRefusesBeforeHostAndExplicitDrainCannotEraseBarrier() {
        val f = Fixture(); val owner = f.create(); val t = ticket(capture(f)); deny(f, t)
        val before = f.h.inspect()
        synchronized(f.o) {
            assertEquals("ForeignOrRefused", kind(complete(f, t)))
            assertEquals(before, f.h.inspect())
        }
        assertNotNull(barrier(f)); assertEquals("RetiredExact", kind(complete(f, t)))
        assertNull(barrier(f)); assertEquals("ALREADY_ATTEMPTED", f.drain())
        assertNotNull(get(owner, "hostCleanupResult"))
    }

    @Test fun pendingOrRefusedStaleHostDebtNeverBecomesRetiredExact() {
        for (stale in listOf(false, true)) {
            val f = Fixture(); val owner = f.create(); val t = ticket(capture(f)); deny(f, t)
            if (stale) {
                f.process.fail(f.h, get(owner, "claim") as LegacyHostGeneration.LaunchClaim,
                    get(owner, "root") as AppWideFactoryAdmission.LegacyRoot, f.a, f.o) { _, n -> f.o.failPendingLaunch(n) }
            } else set(owner, "hostAcquisition", enumValue(owner, "HostAcquisition", "ACQUIRING"))
            assertEquals("HOST_DEBT", reason(complete(f, t))); assertNotNull(barrier(f))
        }
    }

    private fun enumValue(owner: Any, name: String, value: String): Any =
        owner.javaClass.declaredClasses.single { it.simpleName == name }.enumConstants.single { (it as Enum<*>).name == value }

    @Test fun noEntryMissingLexicalSlotOutcomesPreservesForeignDelegate() {
        val f = Fixture(); val owner = f.create(); val typed = TypedGuidance()
        val foreign = mock(KNGuidance_GuideStateDelegate::class.java); typed.state = foreign
        set(owner, "sdkSlotCleanupRequired", true) // model issued-but-unconfirmed lexical obligation.
        val t = ticket(capture(f)); deny(f, t)
        assertEquals("SDK_SLOT_DEBT", reason(complete(f, t))); assertNotNull(barrier(f))
        assertSame(foreign, typed.state); Mockito.verifyNoInteractions(typed.guidance)
        assertEquals(0, f.guidanceFake.reads)
    }

    @Test fun lateCompletionPreservesEveryForeignSuccessorFieldAndToken() {
        for (name in listOf("originalRootCustodySlot", "originalPairSlot", "endpointPublicationSlot",
            "custodyAttachmentRecord", "pendingCustodyAttachment", "naviView")) {
            val (f, _) = transferred(); val t = ticket(capture(f)); deny(f, t); val debt = barrier(f)
            val other = Fixture(); other.create()
            val foreign = when (name) {
                "originalRootCustodySlot" -> other.owner
                "originalPairSlot" -> {
                    val (third, _) = transferred(); get(third.a, name)
                }
                "endpointPublicationSlot" -> mock(LegacyGuidanceHostIngress::class.java)
                "custodyAttachmentRecord" -> get(other.a, name)
                "pendingCustodyAttachment" -> {
                    val r = other.presentation.begin()!!; val g = other.guard.tryAcquire()!!
                    call(other.a, "beginDormantCustodyAttachment", other.custody, other.presentation, r,
                        other.guard, g, other.l, other.v); get(other.a, name)
                }
                else -> other.w
            }
            set(f.a, name, foreign)
            val token = f.v.currentToken()
            assertEquals("ForeignOrRefused", kind(complete(f, t)))
            assertSame(foreign, get(f.a, name)); assertSame(token, f.v.currentToken()); assertSame(debt, barrier(f))
        }
    }

    @Test fun legacyUnitAndDuplicateRetireDoNotForgeTypedPermission() {
        val f = Fixture(); val owner = f.create()
        set(owner, "sdkSlotCleanupRequired", true)
        call(owner, "retire"); val debt = barrier(f)
        assertNotNull(debt); assertTrue(f.retired())
        call(owner, "retire"); assertSame(debt, barrier(f))
        assertEquals("Unresolved", kind(capture(f)))
        assertEquals(LegacyGuidanceOwnership.Phase.PREPARED, f.c.inspect().phase)
    }

    @Test fun missingEndpointAfterDenialIsNotAnIndependentDropReceipt() {
        val (f, _) = transferred(); val e = endpoint(f); val t = ticket(capture(f)); deny(f, t)
        set(f.a, "endpointPublicationSlot", null)
        assertEquals("DROP_UNCONFIRMED", reason(complete(f, t)))
        assertFalse(e.weakIngress.detached.get()); assertNotNull(barrier(f))
    }

    @Test fun lostWeakOriginalAfterCaptureLeavesStickyExactDebt() {
        for (name in listOf("activity", "observation", "view")) {
            val f = Fixture(); f.create(); val t = ticket(capture(f)); deny(f, t)
            (get(get(t, "record")!!, name) as java.lang.ref.WeakReference<*>).clear()
            assertEquals("LOST_ORIGINAL", reason(complete(f, t))); assertNotNull(barrier(f))
        }
    }

    @Test fun legacyPendingMonitorDebtSurvivesExplicitOutsideDrain() {
        val f = Fixture(); val owner = f.create()
        synchronized(f.o) { call(owner, "retire") }
        val debt = barrier(f); assertNotNull(debt); assertNull(get(owner, "hostCleanupResult"))
        assertEquals("Unresolved", kind(capture(f)))
        assertEquals("EXACT_PENDING_CLEARED", f.drain())
        assertSame(debt, barrier(f)); assertEquals("Unresolved", kind(capture(f)))
        call(owner, "retire"); assertSame(debt, barrier(f))
    }

    @Test fun offLaneCaptureRefusesWithoutHostOrOwnerMutation() {
        val f = Fixture(); f.create(); val before = f.h.inspect()
        val result = java.util.concurrent.atomic.AtomicReference<Any?>()
        val failure = java.util.concurrent.atomic.AtomicReference<Throwable?>()
        val worker = Thread {
            try { result.set(capture(f)) } catch (e: Throwable) { failure.set(e) }
        }
        worker.start(); worker.join(5_000)
        assertFalse(worker.isAlive); assertNull(failure.get())
        assertEquals("WRONG_LANE", reason(result.get()!!))
        assertEquals(before, f.h.inspect()); assertFalse(f.retired()); assertNull(barrier(f))
    }

    @Test fun foreignProducerScopeIsPreservedOnLateCompletion() {
        val (f, _) = transferred(); val t = ticket(capture(f)); deny(f, t)
        val foreign = make("AcceptedLaunchScope", get(f.a, "originalPairSlot"))
        set(f.a, "acceptedProducerSlot", foreign)
        assertEquals("ForeignOrRefused", kind(complete(f, t)))
        assertSame(foreign, get(f.a, "acceptedProducerSlot")); assertNotNull(barrier(f))
    }

    @Test fun futureOuterPendingCanSeparateDenialFromExternalCompletionWithoutHelperInstalling() {
        val (f, _) = transferred(); val e = endpoint(f); val t = ticket(capture(f)); deny(f, t)
        val r = f.presentation.begin()!!; val g = f.guard.tryAcquire()!!
        assertTrue(call(f.a, "beginDormantCustodyAttachment", f.custody, f.presentation, r,
            f.guard, g, f.l, f.v) as Boolean)
        val frame = get(f.a, "pendingCustodyAttachment")!!
        set(f.a, "naviView", null) // modeled future outer caller's exact old raw denial.
        assertEquals("RetiredExact", kind(complete(f, t, frame)))
        assertTrue(e.weakIngress.detached.get()); assertNull(barrier(f))
        assertSame(frame, get(f.a, "pendingCustodyAttachment"))
        assertTrue(f.v.matchesPending(get(frame, "attempt") as LegacyViewAttachmentIdentity.Attempt, f.h, f.l))
        assertTrue(f.guard.owns(g)); assertTrue(f.presentation.matches(r, f.custody, f.a, f.o))
        assertNull(get(f.a, "custodyAttachmentRecord")); assertNull(get(f.a, "naviView"))
    }

    @Test fun consumedWinnerInNoEntryRootCannotBorrowExternalCleanup() {
        val f = Fixture(); val owner = f.create(); val p = get(owner, "prepared") as LegacyGuidancePreparedEvidence
        val c = get(owner, "binding") as LegacyGuidancePreparedEvidence.ClaimBinding
        val i = LegacyGuidanceOwnership.Identity(p.mode, p.rootMarker, c.claimMarker, p.lineageMarker,
            f.c.marker(LegacyGuidanceOwnership.Role.GUIDANCE), f.c.marker(LegacyGuidanceOwnership.Role.TRIP),
            p.hostMarker, p.viewMarker, f.c.marker(LegacyGuidanceOwnership.Role.DELEGATE_EPOCH))
        assertNotNull(LegacyGuidanceFirstStartAssociation.Binding.reserve(f.c, p.attempt, i))
        assertTrue(f.c.enter(p.attempt, i))
        assertEquals("Unresolved", kind(capture(f))); assertFalse(f.retired())
        assertNull(barrier(f)); assertNull(get(owner, "hostCleanupDebt"))
        assertEquals(LegacyGuidanceOwnership.Phase.CONSUMED, f.c.inspect().phase)
        assertEquals(0, f.guidanceFake.reads)
    }

    @Test fun ticketResultAndSingleBarrierHaveOnlyReviewedPrivateShape() {
        val result = type("OldCustodyRetirementResult")
        assertEquals(setOf("Captured", "DeniedPendingCleanup", "RetiredExact", "AlreadyDenied", "Unresolved", "ForeignOrRefused"),
            result.declaredClasses.map { it.simpleName }.toSet())
        val ticket = type("OldCustodyRetirementTicket")
        assertEquals(setOf("activity", "record", "root", "pair", "scope", "endpoint", "binding", "kind"),
            ticket.declaredFields.filterNot { it.isSynthetic }.map { it.name }.toSet())
        assertTrue(ticket.declaredFields.all { Modifier.isFinal(it.modifiers) })
        assertEquals(java.lang.ref.WeakReference::class.java, ticket.getDeclaredField("activity").type)
        assertEquals(1, MainActivity::class.java.declaredFields.count { it.type == type("OldCustodyRetirementBarrier") })
        for (t in listOf(ticket, type("OldCustodyRetirementBarrier"))) for (field in t.declaredFields) {
            assertFalse(field.type.name, field.type.name.contains("SlotPort") || field.type.name.contains("Function") ||
                field.type.name.contains("PresentationCustody") || field.type.name.contains("MutationExclusion") ||
                java.util.Collection::class.java.isAssignableFrom(field.type))
        }
    }
}
