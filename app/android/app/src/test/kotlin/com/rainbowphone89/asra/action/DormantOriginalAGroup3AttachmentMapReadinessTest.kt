package com.rainbowphone89.asra.action

import android.view.View
import android.widget.FrameLayout
import com.kakaomobility.knsdk.ui.view.KNNaviView
import com.rainbowphone89.asra.MainActivity
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.lang.ref.WeakReference
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Modifier
import java.lang.reflect.Proxy
import java.util.concurrent.atomic.AtomicReference

/** Actual private composition/D304/D293/cores; only external Android/vendor effects are modeled. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class DormantOriginalAGroup3AttachmentMapReadinessTest {
    private fun type(n: String) = Class.forName("com.rainbowphone89.asra.MainActivity$" + n)
    private fun field(x: Any, n: String) = x.javaClass.getDeclaredField(n).apply { isAccessible = true }
    private fun get(x: Any, n: String): Any? = field(x, n).get(x)
    private fun set(x: Any, n: String, v: Any?) { field(x, n).set(x, v) }
    private fun call(x: Any, n: String, vararg args: Any?): Any? = try {
        x.javaClass.declaredMethods.first { it.name == n && it.parameterCount == args.size }
            .apply { isAccessible = true }.invoke(x, *args)
    } catch (e: InvocationTargetException) { throw e.targetException }
    private fun make(n: String, vararg args: Any?): Any = type(n).declaredConstructors
        .first { it.parameterCount == args.size }.apply { isAccessible = true }.newInstance(*args)
    private fun enum(n: String, v: String) = type(n).enumConstants.first { (it as Enum<*>).name == v }
    private fun name(x: Any?) = (x as Enum<*>).name
    private fun outcome(x: Any) = name(get(x, "outcome"))

    private inner class Fixture(val context: LegacyGuidanceProcessContext = LegacyGuidanceProcessContext.isolatedForTest()) {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("D319-C1")
        val canvas = FrameLayout(RuntimeEnvironment.getApplication())
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(o)
        val raw = Mockito.mock(KNNaviView::class.java)
        val children = mutableListOf<View>()
        val bundle: Any
        val f: LegacyActivityHostCustody
        val r: LegacySdkInitPresentationCustody
        val v: LegacyViewAttachmentIdentity
        val g: LegacyViewMutationExclusion
        val holder get() = context.lineageHolder
        val h get() = f.generation
        var parentHook: (() -> Unit)? = null
        var parentCalls = 0
        var parentPresent = true
        var factories = 0
        val physicalTrace = mutableListOf<String>()
        val physicalHooks = mutableMapOf<String, () -> Unit>()
        val physicalThrows = mutableMapOf<String, Throwable>()
        init {
            set(a, "activeGuidanceObservation", o); set(a, "canvasHost", canvas)
            bundle = requireNotNull(call(a, "publishDormantOriginalAViewOwner", context, a, o))
            f = get(bundle, "custody") as LegacyActivityHostCustody
            r = get(bundle, "presentation") as LegacySdkInitPresentationCustody
            v = get(bundle, "identity") as LegacyViewAttachmentIdentity
            g = get(bundle, "guard") as LegacyViewMutationExclusion
            Mockito.`when`(raw.parent).thenAnswer {
                parentCalls++; parentHook?.also { parentHook = null }?.invoke()
                if (parentPresent) canvas else null
            }
        }
        fun initSuccess() = requireNotNull(holder.completeSuccess(requireNotNull(holder.admitInit())))
        fun loss(selected: Any = bundle) = call(a, "loseDormantGroup3GenuineEntry", selected) as Boolean
        fun selection() = requireNotNull(call(a, "selectDormantGroup3Resume", bundle))
        fun lifecycle(kind: String, p: Effects = Effects(this), bootstrap: Any? = null): Any = requireNotNull(
            call(a, "forwardDormantOriginalAGenuineLifecycle", bundle, enum("GenuineLifecycleEvent", kind), bootstrap, p.lifecycle))
        fun resume(p: Effects = Effects(this)): Pair<Any, Any> {
            assertTrue(loss()); val s = selection(); val result = lifecycle("RESUME", p)
            return s to result
        }
        val transport: Any = Proxy.newProxyInstance(type("DormantPhysicalViewTransport").classLoader,
            arrayOf(type("DormantPhysicalViewTransport"))) { _, method, args ->
            val x = args ?: emptyArray()
            physicalTrace.add(method.name)
            assertFalse(Thread.holdsLock(o))
            assertNotNull(get(g, "current"))
            physicalHooks.remove(method.name)?.invoke()
            physicalThrows[method.name]?.let { throw it }
            when (method.name) {
                "construct" -> { assertSame(a, x[0]); raw }
                "configure" -> { assertSame(raw, x[0]); null }
                "remove" -> { assertSame(canvas, x[0]); children.clear(); null }
                "add" -> { assertSame(canvas, x[0]); assertSame(raw, x[1]); children.add(raw); null }
                else -> error(method.name)
            }
        }
        fun run(pair: Pair<Any, Any>, p: Effects = Effects(this)): Any {
            val factory: () -> Any = { factories++; transport }
            return requireNotNull(call(a, "runDormantOriginalAGroup3PostResume", pair.first, pair.second, p.map, factory))
        }
        fun attach(p: Effects = Effects(this)): Any { initSuccess(); return run(resume(), p) }
        fun query(p: Effects = Effects(this)) = call(a, "queryDormantGroup3Readiness", bundle, p.map) as Boolean
        fun receipt() = get(a, "group3ReadinessReceiptSlot")
        fun record() = get(a, "custodyAttachmentRecord")
        fun balanced() {
            assertNull(get(a, "genuineLifecycleTurnSlot")); assertNull(get(r, "current"))
            assertNull(get(g, "current")); assertEquals(0, get(o, "liveEventProcessingDepth"))
        }
    }

    private inner class Effects(val f: Fixture) {
        val trace = mutableListOf<String>()
        val hooks = mutableMapOf<String, () -> Unit>()
        val throws = mutableMapOf<String, Throwable>()
        val component = Any(); val mapView = Any()
        var badParent = false; var badChild = false; var forcedCount: Int? = null
        var nullComponent = false; var nullMap = false
        fun seam(n: String, body: () -> Any?): Any? {
            trace.add(n); assertFalse(Thread.holdsLock(f.o))
            hooks.remove(n)?.invoke(); throws[n]?.let { throw it }; return body()
        }
        fun physical(n: String, x: Array<out Any?>): Any? = when (n) {
            "parent" -> { assertSame(f.raw, x[0]); if (badParent) null else f.raw.parent }
            "childCount" -> { assertSame(f.canvas, x[0]); forcedCount ?: (f.children.size + f.canvas.childCount) }
            "childAt" -> { assertSame(f.canvas, x[0]); if (badChild) null else f.children.firstOrNull() }
            "mapComponent" -> { assertSame(f.raw, x[0]); if (nullComponent) null else component }
            "mapView" -> { assertSame(component, x[0]); if (nullMap) null else mapView }
            "mapResume", "mapPause" -> { assertSame(mapView, x[0]); null }
            else -> error(n)
        }
        val map: Any = Proxy.newProxyInstance(type("Group3MapEffects").classLoader,
            arrayOf(type("Group3MapEffects"))) { _, method, args ->
            seam(method.name) { physical(method.name, args ?: emptyArray()) }
        }
        val lifecycle: Any = Proxy.newProxyInstance(type("GenuineLifecycleEffectPort").classLoader,
            arrayOf(type("GenuineLifecycleEffectPort"))) { _, method, args ->
            val x = args ?: emptyArray()
            seam(method.name) {
                when (method.name) {
                    "begin" -> { f.bridge.beginExternalEvent(x[0] as String); make("GenuineBridgeEntry", true, null) }
                    "end" -> { f.bridge.endExternalEvent(); null }
                    "framework", "foreground", "active", "resign", "background", "locationStop", "destroyCleanup" -> null
                    else -> physical(method.name, x)
                }
            }
        }
        fun mapEffects() = trace.filter { it in listOf("mapComponent", "mapView", "mapResume") }
    }

    @Test fun genuineExactLFirstAttachmentPresentsOnceThenFreshQuerySucceeds() {
        val f = Fixture(); val p = Effects(f)
        assertEquals("PRESENTED", outcome(f.attach(p)))
        assertEquals(listOf("construct", "configure", "remove", "add"), f.physicalTrace)
        assertEquals(listOf("childCount", "parent", "childCount", "childAt", "mapComponent", "mapView", "mapResume"), p.trace)
        assertEquals(1, f.factories); assertNotNull(f.receipt()); assertTrue(f.query()); f.balanced()
    }

    @Test fun bootstrapResumeAndInlineSuccessCannotPromoteSameEvent() {
        val f = Fixture(); f.loss(); val s = f.selection()
        val p = Effects(f); val bootstrap = make("NoVendorEntryBootstrap", f.bundle)
        val result = f.lifecycle("RESUME", p, bootstrap)
        assertEquals("ACTIVATED", name(get(result, "disposition")))
        assertEquals("GENUINELY_NON_APPLICABLE", name(get(result, "sdk")))
        f.initSuccess()
        assertEquals("REFUSED", outcome(f.run(s to result))); assertEquals(0, f.factories)
        assertFalse(f.query()); f.balanced()
    }

    @Test fun lateProcessSuccessStillRequiresIndependentGenuineResume() {
        val f = Fixture(); f.loss(); val s = f.selection()
        val result = f.lifecycle("RESUME", Effects(f), make("NoVendorEntryBootstrap", f.bundle))
        f.initSuccess(); assertEquals("REFUSED", outcome(f.run(s to result)))
        f.lifecycle("PAUSE"); assertEquals("PRESENTED", outcome(f.run(f.resume())))
        assertTrue(f.query()); f.balanced()
    }

    @Test fun exactResultTupleRejectsEveryNonqualifyingDispositionSdkOrMap() {
        for ((d, sdk, map) in listOf(Triple("ACTIVATED", "GENUINELY_NON_APPLICABLE", "GENUINELY_NON_APPLICABLE"),
            Triple("REFUSED", "COMPLETED", "GENUINELY_NON_APPLICABLE"),
            Triple("STALE", "COMPLETED", "GENUINELY_NON_APPLICABLE"),
            Triple("ENTERED_FAILED", "COMPLETED", "GENUINELY_NON_APPLICABLE"),
            Triple("ACTIVATED", "ENTERED_FAILED", "GENUINELY_NON_APPLICABLE"),
            Triple("ACTIVATED", "COMPLETED", "REFUSED"), Triple("ACTIVATED", "COMPLETED", "COMPLETED"))) {
            val f = Fixture(); f.initSuccess(); val pair = f.resume()
            val result = make("GenuineLifecycleResult", enum("GenuineLifecycleDisposition", d),
                enum("GenuineLifecycleEffect", sdk), enum("GenuineLifecycleEffect", map), emptyList<Throwable>(), emptyList<String>())
            assertEquals("REFUSED", outcome(f.run(pair.first to result))); assertEquals(0, f.factories); f.balanced()
        }
    }

    @Test fun staleEntrySelectedLCannotSubstituteLatestLineage() {
        val f = Fixture(); f.initSuccess(); val pair = f.resume(); val old = get(pair.first, "lineage")
        val latest = f.initSuccess(); assertNotSame(old, latest)
        assertEquals("REFUSED", outcome(f.run(pair))); assertSame(latest, f.holder.currentLineage())
        assertEquals(0, f.factories); assertFalse(f.query()); f.balanced()
    }

    @Test fun foreignOriginalInheritedOwnerMonitorAndOffLaneRejectWithoutEffects() {
        val f = Fixture(); f.initSuccess(); val pair = f.resume(); val foreign = Fixture()
        val s = make("Group3ResumeSelection", foreign.bundle, get(pair.first, "lineage"), null, f.canvas)
        assertEquals("REFUSED", outcome(f.run(s to pair.second)))
        synchronized(f.o) { assertEquals("REFUSED", outcome(f.run(pair))); assertFalse(f.loss()) }
        val result = AtomicReference<Any>(); val worker = Thread { result.set(f.run(pair)) }
        worker.start(); worker.join(); assertEquals("REFUSED", outcome(result.get()))
        assertEquals(0, f.factories); f.balanced()
    }

    @Test fun busyGRefusesWithoutFactoryOrStealingOccupiedPermit() {
        val f = Fixture(); f.initSuccess(); val pair = f.resume(); val permit = f.g.tryAcquire()!!
        assertEquals("REFUSED", outcome(f.run(pair))); assertTrue(f.g.owns(permit))
        assertEquals(0, f.factories); assertTrue(f.g.releaseExact(permit)); f.balanced()
    }

    @Test fun strictPhysicalEmptyGateRejectsResidueAndSubstitutedCanvas() {
        for (mode in listOf("residue", "canvas")) {
            val f = Fixture(); f.initSuccess(); val pair = f.resume()
            if (mode == "residue") f.children.add(Mockito.mock(View::class.java))
            else set(f.a, "canvasHost", FrameLayout(RuntimeEnvironment.getApplication()))
            assertEquals("REFUSED", outcome(f.run(pair))); assertEquals(0, f.factories); assertNull(f.receipt()); f.balanced()
        }
    }

    @Test fun rawOnlyAndUnpairedTokenCannotBecomeFirstAttachment() {
        for (rawOnly in listOf(true, false)) {
            val f = Fixture(); f.initSuccess(); val pair = f.resume()
            if (rawOnly) set(f.a, "naviView", f.raw)
            else { val begun = f.v.beginAttachment(f.h, f.holder.currentLineage()!!) as LegacyViewAttachmentIdentity.BeginResult.Begun; f.v.commitAttached(begun.attempt) }
            assertEquals("REFUSED", outcome(f.run(pair))); assertEquals(0, f.factories); f.balanced()
        }
    }

    @Test fun everyAttachmentTransportFailureDeniesMapAndReadiness() {
        for (seam in listOf("construct", "configure", "remove", "add")) {
            val f = Fixture(); f.physicalThrows[seam] = IllegalStateException(seam)
            val p = Effects(f); assertEquals("REFUSED", outcome(f.attach(p)))
            assertTrue(p.mapEffects().isEmpty()); assertNull(f.receipt()); assertFalse(f.query()); f.balanced()
        }
    }

    @Test fun everyAttachmentSeamGenuineEntryLossSuppressesNextEffect() {
        val order = listOf("construct", "configure", "remove", "add")
        for (seam in order) {
            val f = Fixture(); f.physicalHooks[seam] = { f.loss() }
            val p = Effects(f); assertEquals("REFUSED", outcome(f.attach(p)))
            assertEquals(order.take(order.indexOf(seam) + 1), f.physicalTrace)
            assertTrue(p.mapEffects().isEmpty()); assertNull(f.receipt()); f.balanced()
        }
    }

    @Test fun directD293FinishParentReentryCannotPublishAfterEarlyEntryLoss() {
        val f = Fixture(); f.parentHook = { assertTrue(f.loss()) }
        assertEquals("REFUSED", outcome(f.attach())); assertEquals(1, f.parentCalls)
        assertNull(f.record()); assertNull(f.receipt()); assertFalse(f.query()); f.balanced()
    }

    @Test fun nativeFactoryIsLazyAndNotConstructedOnPreconstructRefusal() {
        val f = Fixture(); f.initSuccess(); val pair = f.resume(); val p = Effects(f)
        p.hooks["childCount"] = { f.loss() }
        assertEquals("REFUSED", outcome(f.run(pair, p))); assertEquals(0, f.factories)
        assertTrue(f.physicalTrace.isEmpty()); f.balanced()
    }

    @Test fun attachedPublicationIsNotReadinessBeforeMapAndTerminals() {
        val f = Fixture(); val p = Effects(f); var attachmentR: Any? = null
        f.physicalHooks["construct"] = { attachmentR = get(f.r, "current") }
        for (seam in listOf("parent", "mapComponent", "mapView", "mapResume")) p.hooks[seam] = {
            assertNotNull(f.record()); assertNull(f.receipt()); assertFalse(f.query())
            assertNull(get(f.g, "current")); assertNotNull(get(f.r, "current"))
            assertNotSame(attachmentR, get(f.r, "current"))
        }
        assertEquals("PRESENTED", outcome(f.attach(p))); assertTrue(f.query()); f.balanced()
    }

    @Test fun eachMapGetterNullOrOrdinaryFailurePreservesHealthyAttachmentWithoutReceipt() {
        for (seam in listOf("parent", "childCount", "childAt", "mapComponent", "mapView", "mapResume")) {
            val f = Fixture(); val p = Effects(f); val failure = IllegalStateException(seam)
            p.throws[seam] = failure
            // The initial empty childCount is an earlier seam; inject map membership count after add.
            if (seam == "childCount") { p.throws.remove(seam); f.physicalHooks["add"] = { p.throws[seam] = failure } }
            assertEquals("ENTERED_FAILED", outcome(f.attach(p)))
            assertNotNull(f.record()); assertNotNull(f.v.currentToken()); assertNull(f.receipt())
            assertTrue(p.trace.count { it == "mapResume" } <= 1); f.balanced()
        }
        for (seam in listOf("component", "map")) {
            val f = Fixture(); val p = Effects(f); p.nullComponent = seam == "component"; p.nullMap = seam == "map"
            assertEquals("REFUSED", outcome(f.attach(p))); assertNotNull(f.record())
            assertFalse(p.trace.contains("mapResume")); assertNull(f.receipt()); f.balanced()
        }
    }

    @Test fun mapParentCountAndChildMismatchSuppressAllMapEffects() {
        for (mode in listOf("parent", "zero", "two", "child")) {
            val f = Fixture(); val p = Effects(f)
            f.physicalHooks["add"] = {
                p.badParent = mode == "parent"; p.badChild = mode == "child"
                p.forcedCount = when (mode) { "zero" -> 0; "two" -> 2; else -> null }
            }
            assertEquals("REFUSED", outcome(f.attach(p))); assertTrue(p.mapEffects().isEmpty())
            assertNotNull(f.record()); assertNull(f.receipt()); f.balanced()
        }
    }

    @Test fun pauseAtEachPostcommitSeamSuppressesStaleReceiptAndNextEffect() {
        val seams = listOf("parent", "childCount", "childAt", "mapComponent", "mapView", "mapResume")
        for (seam in seams) {
            val f = Fixture(); val p = Effects(f)
            f.physicalHooks["add"] = { p.hooks[seam] = { f.loss(); f.lifecycle("PAUSE") } }
            assertTrue(outcome(f.attach(p)) in listOf("REFUSED", "STALE"))
            assertNull(f.receipt()); assertFalse(f.query()); assertNotNull(f.record()); f.balanced()
        }
    }

    @Test fun nestedPauseResumeCannotReviveOldTurnEvenWhenHostCurrentAndSlotNull() {
        val f = Fixture(); val p = Effects(f)
        p.hooks["mapView"] = { f.loss(); f.lifecycle("PAUSE"); f.loss(); f.lifecycle("RESUME") }
        assertEquals("STALE", outcome(f.attach(p)))
        assertEquals(LegacyHostGeneration.State.ATTACHED_ACTIVE, f.h.inspect().state)
        assertNull(f.receipt()); assertFalse(p.trace.contains("mapResume")); f.balanced()
    }

    @Test fun nestedSuccessfulRetainedChainReceiptSurvivesStaleOuterCleanup() {
        val f = Fixture(); val p = Effects(f); var successor: Any? = null
        p.hooks["mapView"] = {
            val nested = f.resume(); assertEquals("VERIFIED", outcome(f.run(nested)))
            successor = f.receipt(); assertNotNull(successor)
        }
        assertEquals("STALE", outcome(f.attach(p))); assertSame(successor, f.receipt())
        assertTrue(f.query()); assertFalse(p.trace.contains("mapResume")); f.balanced()
    }

    @Test fun newerAuthenticatedPositiveChainThatRefusesStillSupersedesPredecessor() {
        val f = Fixture(); val p = Effects(f)
        p.hooks["mapView"] = {
            val nested = f.resume(); val reject = Effects(f); reject.badParent = true
            assertEquals("REFUSED", outcome(f.run(nested, reject))); assertNull(f.receipt())
        }
        assertEquals("STALE", outcome(f.attach(p))); assertFalse(p.trace.contains("mapResume"))
        assertNull(f.receipt()); f.balanced()
    }

    @Test fun retainedActualResumeReissuesReceiptWithNoSecondMapOrAttachment() {
        val f = Fixture(); assertEquals("PRESENTED", outcome(f.attach())); val old = f.receipt()
        f.loss(); f.lifecycle("PAUSE"); assertNull(f.receipt()); assertFalse(f.query())
        val lifecycle = Effects(f); val pair = f.resume(lifecycle); val p = Effects(f)
        assertEquals("COMPLETED", name(get(pair.second, "map")))
        assertEquals("VERIFIED", outcome(f.run(pair, p))); assertNotSame(old, f.receipt())
        assertEquals(1, lifecycle.trace.count { it == "mapResume" }); assertTrue(p.mapEffects().isEmpty())
        assertEquals(1, f.factories); assertTrue(f.query()); f.balanced()
    }

    @Test fun retainedFailedGenuineMapResumeDoesNotIssueReceiptOrRetry() {
        val f = Fixture(); f.attach(); f.loss(); f.lifecycle("PAUSE")
        val p = Effects(f); p.throws["mapResume"] = IllegalStateException("retained")
        val pair = f.resume(p); val verify = Effects(f)
        assertEquals("REFUSED", outcome(f.run(pair, verify))); assertTrue(verify.trace.isEmpty())
        assertNull(f.receipt()); assertFalse(f.query()); assertNotNull(f.record()); f.balanced()
    }

    @Test fun initialPresentationFailureRecoversOnlyThroughLaterGenuineRetainedResume() {
        val f = Fixture(); val fail = Effects(f); fail.throws["mapResume"] = IllegalStateException("initial")
        assertEquals("ENTERED_FAILED", outcome(f.attach(fail))); val record = f.record(); val token = f.v.currentToken()
        val lifecycle = Effects(f); val verify = Effects(f)
        assertEquals("VERIFIED", outcome(f.run(f.resume(lifecycle), verify)))
        assertSame(record, f.record()); assertSame(token, f.v.currentToken()); assertTrue(verify.mapEffects().isEmpty())
        assertEquals(1, f.factories); assertTrue(f.query()); f.balanced()
    }

    @Test fun retainedWitnessReplacementRejectsReceiptAndDoesNotReplaceHealthyTarget() {
        val f = Fixture(); f.attach(); val pair = f.resume(); val s = pair.first
        val target = get(s, "retained")!!; val oldRecord = get(target, "record")!!
        val replacement = make("CustodyAttachmentRecord", WeakReference(f.a), WeakReference(f.o), WeakReference(f.raw),
            f.context.hostOwner, f.h, f.holder, f.holder.currentLineage(), f.v, f.v.currentToken())
        set(f.a, "custodyAttachmentRecord", replacement)
        assertEquals("REFUSED", outcome(f.run(pair))); assertSame(replacement, f.record())
        assertNotSame(oldRecord, f.record()); assertNull(f.receipt()); assertEquals(1, f.factories); f.balanced()
    }

    @Test fun queryUsesNewIndependentIntervalAndNoTurnOrMapEffect() {
        val f = Fixture(); f.attach(); val p = Effects(f); val intervals = mutableListOf<Any>()
        p.hooks["parent"] = { assertNull(get(f.a, "genuineLifecycleTurnSlot")); intervals.add(get(f.r, "current")!!) }
        assertTrue(f.query(p)); val q = Effects(f)
        q.hooks["parent"] = { intervals.add(get(f.r, "current")!!) }; assertTrue(f.query(q))
        assertNotSame(intervals[0], intervals[1]); assertTrue(p.mapEffects().isEmpty())
        assertEquals(listOf("parent", "childCount", "childAt"), p.trace); f.balanced()
    }

    @Test fun queryGetterNestedLifecycleCannotReturnStalePositiveSnapshot() {
        for (seam in listOf("parent", "childCount", "childAt")) {
            val f = Fixture(); f.attach(); val p = Effects(f)
            p.hooks[seam] = { assertEquals("VERIFIED", outcome(f.run(f.resume()))) }
            assertFalse(f.query(p)); assertTrue(f.query()); f.balanced()
        }
    }

    @Test fun absentReceiptActiveTurnOrStaleWeakIdentityDenyReadiness() {
        val f = Fixture(); assertFalse(f.query()); f.attach()
        val turn = call(f.a, "issueDormantGenuineLifecycleTurn", f.bundle)!!
        assertFalse(f.query()); call(f.a, "clearDormantGenuineLifecycleTurn", turn)
        val receipt = f.receipt()!!; (get(receipt, "raw") as WeakReference<*>).clear()
        assertFalse(f.query()); f.balanced()
    }

    @Test fun everyGenuineEntryLossClearsReceiptEvenWhileHostRemainsCurrent() {
        for (kind in listOf("START", "RESUME", "PAUSE", "STOP", "DESTROY")) {
            val f = Fixture(); f.attach(); val attempt = f.r.begin()!!
            val turn = call(f.a, "issueDormantGenuineLifecycleTurn", f.bundle)!!
            assertTrue(f.loss()); assertNull(f.receipt()); assertNull(get(f.a, "genuineLifecycleTurnSlot"))
            assertFalse(f.r.matches(attempt, f.f, f.a, f.o)); assertFalse(f.query())
            assertEquals(LegacyHostGeneration.State.ATTACHED_ACTIVE, f.h.inspect().state)
            call(f.a, "clearDormantGenuineLifecycleTurn", turn)
            f.lifecycle(kind); f.balanced()
        }
    }

    @Test fun pendingFrameAndDebtRemainOwnedAndCannotAuthorizeFirstAttachment() {
        val f = Fixture(); f.initSuccess(); val pair = f.resume()
        val r = f.r.begin()!!; val permit = f.g.tryAcquire()!!
        assertTrue(call(f.a, "beginDormantCustodyAttachment", f.f, f.r, r, f.g, permit,
            f.holder.currentLineage(), f.v) as Boolean)
        val frame = get(f.a, "pendingCustodyAttachment")!!
        assertEquals("REFUSED", outcome(f.run(pair))); assertSame(frame, get(f.a, "pendingCustodyAttachment"))
        assertTrue(f.g.owns(permit)); assertEquals(0, f.factories)
        call(f.a, "cleanupDormantCustodyAttachment", frame, null, null)
        assertTrue(f.g.releaseExact(permit)); f.balanced()

        val d = Fixture(); d.attach(); val record = d.record()!!
        val kind = enum("OldRetirementKind", "NO_ENTRY")
        val ticket = make("OldCustodyRetirementTicket", WeakReference(d.a), record,
            null, null, null, null, null, kind)
        val debt = make("OldCustodyRetirementBarrier", ticket)
        set(d.a, "oldCustodyRetirementBarrier", debt)
        assertFalse(d.query()); val before = d.factories
        assertEquals("REFUSED", outcome(d.run(d.resume())))
        assertSame(debt, get(d.a, "oldCustodyRetirementBarrier")); assertSame(record, d.record())
        assertEquals(before, d.factories); assertNull(d.receipt()); d.balanced()
    }

    @Test fun eachPostcommitLogicalIdentityLossSuppressesFollowingEffectsAndReceipt() {
        for (kind in listOf("H", "L", "V", "record", "raw", "canvas", "R")) {
            val f = Fixture(); val p = Effects(f); var successor: LegacySdkInitPresentationCustody.Attempt? = null
            p.hooks["mapComponent"] = {
                when (kind) {
                    "H" -> { f.loss(); f.lifecycle("PAUSE") }
                    "L" -> f.initSuccess()
                    "V" -> f.v.retireExact(f.v.currentToken()!!)
                    "record" -> set(f.a, "custodyAttachmentRecord", null)
                    "raw" -> set(f.a, "naviView", null)
                    "canvas" -> set(f.a, "canvasHost", FrameLayout(RuntimeEnvironment.getApplication()))
                    "R" -> { successor = f.r.begin() }
                }
            }
            assertEquals("STALE", outcome(f.attach(p))); assertFalse(p.trace.contains("mapView"))
            assertNull(f.receipt()); assertFalse(f.query())
            successor?.let { assertTrue(f.r.matches(it, f.f, f.a, f.o)); assertTrue(f.r.retireExact(it)) }
            f.balanced()
        }
    }

    @Test fun attachmentSeamNestedGenuineResumeCannotReviveOldFinishOrStealG() {
        for (seam in listOf("construct", "configure", "remove", "add")) {
            val f = Fixture(); f.physicalHooks[seam] = {
                val occupied = get(f.g, "current")!!
                f.loss(); f.lifecycle("PAUSE"); f.loss(); f.lifecycle("RESUME")
                assertSame(occupied, get(f.g, "current"))
            }
            val p = Effects(f); assertEquals("REFUSED", outcome(f.attach(p)))
            assertNull(f.record()); assertNull(f.receipt()); assertTrue(p.mapEffects().isEmpty()); f.balanced()
        }
    }

    @Test fun readinessReceiptCannotTransferToAnotherOriginalInSameProcess() {
        val a = Fixture(); a.attach(); val b = Fixture(a.context)
        set(b.a, "group3ReadinessReceiptSlot", a.receipt())
        assertFalse(b.query()); assertFalse(b.loss(a.bundle)); assertNotNull(a.receipt())
        assertEquals("PRESENTED", outcome(b.run(b.resume())))
        assertTrue(b.query()); assertTrue(a.query()); assertNotSame(a.receipt(), b.receipt())
        assertEquals(1, a.factories); assertEquals(1, b.factories); a.balanced(); b.balanced()
    }

    @Test fun staleRecordOnlyAndForeignReceiptTupleCannotGrantReadiness() {
        val f = Fixture(); f.attach(); val record = f.record(); val receipt = f.receipt()!!
        set(f.a, "naviView", null); assertFalse(f.query())
        assertEquals("REFUSED", outcome(f.run(f.resume()))); assertSame(record, f.record())
        set(f.a, "naviView", f.raw)
        val foreign = Fixture(); val forged = make("Group3ReadinessReceipt", foreign.bundle, record,
            WeakReference(f.a), WeakReference(f.o), WeakReference(f.raw), WeakReference(f.canvas))
        set(f.a, "group3ReadinessReceiptSlot", forged); assertFalse(f.query())
        set(f.a, "group3ReadinessReceiptSlot", receipt); assertFalse(f.query()); f.balanced()
    }

    @Test fun wrongPhysicalQueryMembershipAndGetterFailureReturnNoPositiveSnapshot() {
        for (kind in listOf("parent", "zero", "two", "child", "throw")) {
            val f = Fixture(); f.attach(); val receipt = f.receipt(); val p = Effects(f)
            p.badParent = kind == "parent"; p.badChild = kind == "child"
            p.forcedCount = when (kind) { "zero" -> 0; "two" -> 2; else -> null }
            if (kind == "throw") p.throws["childAt"] = IllegalStateException("query")
            assertFalse(f.query(p)); assertSame(receipt, f.receipt()); assertTrue(p.mapEffects().isEmpty())
            assertTrue(f.query()); f.balanced()
        }
    }

    @Test fun receiptHasOnlyExactCoreRecordAndWeakPhysicalIdentities() {
        val t = type("Group3ReadinessReceipt")
        assertEquals(setOf("bundle", "record", "activity", "observation", "raw", "canvas"),
            t.declaredFields.filterNot { it.isSynthetic }.map { it.name }.toSet())
        for (n in listOf("activity", "observation", "raw", "canvas"))
            assertEquals(WeakReference::class.java, t.getDeclaredField(n).type)
        assertTrue(t.declaredFields.filterNot { it.isSynthetic }.all { Modifier.isFinal(it.modifiers) })
        for (n in listOf("runDormantOriginalAGroup3PostResume", "loseDormantGroup3GenuineEntry",
            "selectDormantGroup3Resume", "queryDormantGroup3Readiness"))
            assertTrue(Modifier.isPrivate(MainActivity::class.java.declaredMethods.single { it.name == n }.modifiers))
    }
}
