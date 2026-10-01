package com.rainbowphone89.asra.action

import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import com.kakaomobility.knsdk.ui.view.KNNaviView
import com.rainbowphone89.asra.MainActivity
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.lang.ref.WeakReference
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Modifier
import java.lang.reflect.Proxy
import java.util.concurrent.atomic.AtomicReference

/** Actual private D304 orchestration; real closed cores, external effects only are faked. */
@RunWith(RobolectricTestRunner::class)
class DormantOriginalAGenuineLifecycleForwardingTest {
    private fun type(name: String) = Class.forName("com.rainbowphone89.asra.MainActivity\$" + name)
    private fun field(x: Any, name: String) = x.javaClass.getDeclaredField(name).apply { isAccessible = true }
    private fun get(x: Any, name: String): Any? = field(x, name).get(x)
    private fun set(x: Any, name: String, value: Any?) { field(x, name).set(x, value) }
    private fun call(x: Any, name: String, vararg args: Any?): Any? = try {
        x.javaClass.declaredMethods.first { it.name == name && it.parameterCount == args.size }
            .apply { isAccessible = true }.invoke(x, *args)
    } catch (failure: InvocationTargetException) { throw failure.targetException }
    private fun make(name: String, vararg args: Any?): Any = type(name).declaredConstructors
        .first { it.parameterCount == args.size }.apply { isAccessible = true }.newInstance(*args)
    private fun event(name: String): Any = type("GenuineLifecycleEvent").enumConstants
        .first { (it as Enum<*>).name == name }
    private fun name(x: Any?): String = (x as Enum<*>).name
    private fun disposition(result: Any) = name(get(result, "disposition"))
    private fun sdk(result: Any) = name(get(result, "sdk"))
    private fun map(result: Any) = name(get(result, "map"))
    @Suppress("UNCHECKED_CAST")
    private fun failures(result: Any) = get(result, "failures") as List<Throwable>

    private inner class Fixture(
        val context: LegacyGuidanceProcessContext = LegacyGuidanceProcessContext.isolatedForTest(),
    ) {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("D304")
        val canvas = FrameLayout(RuntimeEnvironment.getApplication())
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(o)
        val bundle: Any
        val f: LegacyActivityHostCustody
        val r: LegacySdkInitPresentationCustody
        val v: LegacyViewAttachmentIdentity
        val g: LegacyViewMutationExclusion
        val holder get() = context.lineageHolder
        val h get() = f.generation
        val w = Mockito.mock(KNNaviView::class.java)
        val virtualChildren = mutableListOf<View>()
        val scopes = mutableListOf<Any>()
        var l: LegacySdkLineageHolder.Lineage? = null
        init {
            set(a, "activeGuidanceObservation", o); set(a, "canvasHost", canvas)
            bundle = requireNotNull(call(a, "publishDormantOriginalAViewOwner", context, a, o))
            f = get(bundle, "custody") as LegacyActivityHostCustody
            r = get(bundle, "presentation") as LegacySdkInitPresentationCustody
            v = get(bundle, "identity") as LegacyViewAttachmentIdentity
            g = get(bundle, "guard") as LegacyViewMutationExclusion
            Mockito.`when`(w.parent).thenReturn(canvas)
        }
        fun initSuccess(): LegacySdkLineageHolder.Lineage =
            requireNotNull(holder.completeSuccess(requireNotNull(holder.admitInit()))).also { l = it }
        fun activate() {
            val p = f.prepareResume { assertSame(o, it) } as LegacyActivityHostCustody.ResumePreparation.Prepared
            assertSame(LegacyActivityHostCustody.ResumeCompletion.Activated, f.completeResume(p.invocation))
        }
        fun attach() {
            if (l == null) initSuccess()
            activate()
            val attempt = r.begin()!!
            val permit = g.tryAcquire()!!
            assertTrue(call(a, "beginDormantCustodyAttachment", f, r, attempt, g, permit, l, v) as Boolean)
            assertTrue(call(a, "bindDormantCustodyAttachmentView",
                get(a, "pendingCustodyAttachment"), w) as Boolean)
            assertTrue(call(a, "finishDormantCustodyAttachment") as Boolean)
            assertTrue(r.retireExact(attempt)); assertTrue(g.releaseExact(permit))
            virtualChildren.add(w)
        }
        fun pending(): Pair<Any, LegacyViewMutationExclusion.Permit> {
            if (l == null) initSuccess()
            activate()
            val attempt = r.begin()!!; val permit = g.tryAcquire()!!
            assertTrue(call(a, "beginDormantCustodyAttachment", f, r, attempt, g, permit, l, v) as Boolean)
            return requireNotNull(get(a, "pendingCustodyAttachment")) to permit
        }
        fun bootstrap(): Any = make("NoVendorEntryBootstrap", bundle)
        fun run(kind: String, port: Effects = Effects(this), premise: Any? = null,
                selected: Any = bundle): Any = requireNotNull(call(a,
            "forwardDormantOriginalAGenuineLifecycle", selected, event(kind), premise, port.port))
        fun record() = requireNotNull(get(a, "custodyAttachmentRecord"))
        fun replaceRecord(): Any = make("CustodyAttachmentRecord", WeakReference(a), WeakReference(o),
            WeakReference(w), context.hostOwner, h, holder, requireNotNull(l), v, v.currentToken()).also {
                set(a, "custodyAttachmentRecord", it)
            }
        fun debt(): Any {
            val kind = type("OldRetirementKind").enumConstants.first { name(it) == "NO_ENTRY" }
            val ticket = make("OldCustodyRetirementTicket", WeakReference(a), record(),
                null, null, null, null, null, kind)
            return make("OldCustodyRetirementBarrier", ticket).also {
                set(a, "oldCustodyRetirementBarrier", it)
            }
        }
        fun inactive() = assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, h.inspect().state)
        fun balanced() { assertTrue(scopes.isEmpty()); assertEquals(0, get(o, "liveEventProcessingDepth")) }
    }

    /** One external-effect fixture; hooks model synchronous boundary interruption, not a state machine. */
    private inner class Effects(val f: Fixture) {
        val trace = mutableListOf<String>()
        val before = mutableMapOf<String, () -> Unit>()
        val after = mutableMapOf<String, () -> Unit>()
        val throws = mutableMapOf<String, Throwable>()
        val scope = Any()
        var beginEnteredFailure: Throwable? = null
        var nullComponent = false
        var nullMap = false
        var wrongParent = false
        var wrongChild = false
        val component = Any()
        val physicalMap = Any()
        fun seam(n: String, body: () -> Any?): Any? {
            trace.add(n)
            before.remove(n)?.invoke()
            throws[n]?.let { throw it }
            val result = body()
            after.remove(n)?.invoke()
            return result
        }
        val port: Any = Proxy.newProxyInstance(type("GenuineLifecycleEffectPort").classLoader,
            arrayOf(type("GenuineLifecycleEffectPort"))) { self, method, args ->
            val a = args ?: emptyArray()
            when (method.name) {
                "begin" -> seam("begin") {
                    f.bridge.beginExternalEvent(a[0] as String)
                    f.scopes.add(scope)
                    make("GenuineBridgeEntry", true, beginEnteredFailure)
                }
                "end" -> seam("end") {
                    assertSame(scope, f.scopes.last())
                    f.scopes.removeAt(f.scopes.lastIndex)
                    f.bridge.endExternalEvent(); null
                }
                "framework" -> seam("framework") { assertEquals(1, a.size); null }
                "foreground", "active", "resign", "background", "locationStop" -> seam(method.name) {
                    f.inactive(); assertFalse(Thread.holdsLock(f.o)); null
                }
                "destroyCleanup" -> seam("destroyCleanup") {
                    assertEquals(LegacyHostGeneration.State.INVALIDATED, f.h.inspect().state)
                    assertNull(f.v.currentToken()); null
                }
                "parent" -> seam("parent") {
                    assertSame(f.w, a[0]); if (wrongParent) null else f.w.parent
                }
                "childCount" -> seam("childCount") {
                    assertSame(f.canvas, a[0]); f.virtualChildren.size + f.canvas.childCount
                }
                "childAt" -> seam("childAt") {
                    assertSame(f.canvas, a[0]); assertEquals(0, a[1])
                    if (wrongChild) null else f.virtualChildren.firstOrNull() ?: f.canvas.getChildAt(0)
                }
                "mapComponent" -> seam("mapComponent") {
                    assertSame(f.w, a[0]); f.inactive(); if (nullComponent) null else component
                }
                "mapView" -> seam("mapView") {
                    assertSame(component, a[0]); if (nullMap) null else physicalMap
                }
                "mapResume", "mapPause" -> seam(method.name) {
                    assertSame(physicalMap, a[0]); f.inactive(); null
                }
                "toString" -> "D304 invocation-local fake effects"
                "hashCode" -> System.identityHashCode(self)
                "equals" -> self === a.singleOrNull()
                else -> error(method.name)
            }
        }
        fun onlyFramework() = assertEquals(listOf("framework"), trace)
        fun noMap() = assertFalse(trace.any { it in listOf("parent", "mapComponent", "mapView", "mapResume", "mapPause") })
        fun noSdk() = assertFalse(trace.any { it in listOf("foreground", "active", "resign", "background") })
    }

    @Test fun turnIssuanceSupersessionAndExactTerminalCannotRestoreOrEraseSuccessor() {
        val f = Fixture()
        assertNull(get(f.a, "genuineLifecycleTurnSlot"))
        val old = call(f.a, "issueDormantGenuineLifecycleTurn", f.bundle)!!
        val newer = call(f.a, "issueDormantGenuineLifecycleTurn", f.bundle)!!
        assertNotSame(old, newer)
        call(f.a, "clearDormantGenuineLifecycleTurn", old)
        assertSame(newer, get(f.a, "genuineLifecycleTurnSlot"))
        call(f.a, "clearDormantGenuineLifecycleTurn", newer)
        call(f.a, "clearDormantGenuineLifecycleTurn", old)
        assertNull(get(f.a, "genuineLifecycleTurnSlot"))
    }

    @Test fun everyGenuineEventPublishesFreshIdentityEvenWhenPhysicalWorkRefuses() {
        for (kind in listOf("START", "RESUME", "PAUSE", "STOP", "DESTROY")) {
            val f = Fixture(); val p = Effects(f)
            val old = call(f.a, "issueDormantGenuineLifecycleTurn", f.bundle)
            p.before["begin"] = { assertNotSame(old, get(f.a, "genuineLifecycleTurnSlot")) }
            f.run(kind, p)
            assertNull(get(f.a, "genuineLifecycleTurnSlot")); f.balanced()
        }
    }

    @Test fun foreignAndReconstructedAOFXBundlesRefuseBeforeAnyOriginalMutation() {
        val f = Fixture(); val b = Fixture(f.context); val x = Fixture()
        val oldTurn = call(f.a, "issueDormantGenuineLifecycleTurn", f.bundle)
        val originalR = f.r.begin()!!; val hBefore = f.h.inspect()
        val candidates = listOf(b.bundle, x.bundle,
            make("OriginalAViewOwnerBundle", WeakReference(b.a), WeakReference(f.o), f.context, f.f, f.r, f.v, f.g),
            make("OriginalAViewOwnerBundle", WeakReference(f.a), WeakReference(b.o), f.context, f.f, f.r, f.v, f.g),
            make("OriginalAViewOwnerBundle", WeakReference(f.a), WeakReference(f.o), f.context, b.f, f.r, f.v, f.g),
            make("OriginalAViewOwnerBundle", WeakReference(f.a), WeakReference(f.o), x.context, f.f, f.r, f.v, f.g))
        for (candidate in candidates) {
            val p = Effects(f)
            assertEquals("NOT_ACCEPTED", disposition(f.run("RESUME", p, selected = candidate)))
            p.onlyFramework(); assertSame(oldTurn, get(f.a, "genuineLifecycleTurnSlot"))
            assertTrue(f.r.matches(originalR, f.f, f.a, f.o)); assertEquals(hBefore, f.h.inspect())
        }
    }

    @Test fun lostWeakOriginalOrObservationAndSubstitutedObservationRefuseEntry() {
        for (loss in listOf("activity", "observation", "currentO")) {
            val f = Fixture(); val oldTurn = call(f.a, "issueDormantGenuineLifecycleTurn", f.bundle)
            val r = f.r.begin()!!; val hBefore = f.h.inspect(); val p = Effects(f)
            if (loss == "currentO") set(f.a, "activeGuidanceObservation", ActiveGuidanceObservationState("foreign"))
            else (get(f.bundle, loss) as WeakReference<*>).clear()
            assertEquals("NOT_ACCEPTED", disposition(f.run("PAUSE", p)))
            p.onlyFramework(); assertSame(oldTurn, get(f.a, "genuineLifecycleTurnSlot"))
            assertEquals(hBefore, f.h.inspect()); assertTrue(f.r.matches(r, f.f, f.a, f.o))
        }
    }

    @Test fun actualOffLaneAndInheritedExactOMonitorCannotIssueOrMutateCustody() {
        val f = Fixture(); val old = call(f.a, "issueDormantGenuineLifecycleTurn", f.bundle)
        val initial = f.h.inspect(); val r = f.r.begin()!!
        synchronized(f.o) {
            assertNull(call(f.a, "issueDormantGenuineLifecycleTurn", f.bundle))
            val p = Effects(f); assertEquals("NOT_ACCEPTED", disposition(f.run("DESTROY", p)))
            p.onlyFramework()
        }
        val failure = AtomicReference<Throwable?>()
        val worker = Thread {
            try {
                assertNull(call(f.a, "issueDormantGenuineLifecycleTurn", f.bundle))
                val p = Effects(f); assertEquals("NOT_ACCEPTED", disposition(f.run("RESUME", p)))
                p.onlyFramework()
            } catch (t: Throwable) { failure.set(t) }
        }
        worker.start(); worker.join(10000); assertFalse(worker.isAlive); failure.get()?.let { throw it }
        assertSame(old, get(f.a, "genuineLifecycleTurnSlot")); assertEquals(initial, f.h.inspect())
        assertTrue(f.r.matches(r, f.f, f.a, f.o))
    }

    @Test fun trustedNoEntryWithActuallyEmptyCanvasCompletesActivityOnlyResume() {
        val f = Fixture(); val p = Effects(f)
        val result = f.run("RESUME", p, f.bootstrap())
        assertEquals("ACTIVATED", disposition(result))
        assertEquals("GENUINELY_NON_APPLICABLE", sdk(result)); assertEquals("GENUINELY_NON_APPLICABLE", map(result))
        assertEquals(listOf("begin", "framework", "childCount", "end"), p.trace)
        assertNull(f.holder.currentLineage()); assertNull(f.v.currentToken())
        assertEquals(LegacyHostGeneration.State.ATTACHED_ACTIVE, f.h.inspect().state); f.balanced()
    }

    @Test fun nullAfterConfirmedFailureAndPendingUncertainNeverBecomeBootstrapByInference() {
        for (state in listOf("freshUnknown", "failure", "pending", "uncertain")) {
            val f = Fixture(); val p = Effects(f)
            if (state != "freshUnknown") {
                val request = f.holder.admitInit()!!
                if (state == "failure") assertTrue(f.holder.completeFailure(request))
                if (state == "uncertain") assertTrue(f.holder.markUncertain(request))
            }
            assertEquals("REFUSED", disposition(f.run("RESUME", p)))
            assertEquals(listOf("begin", "framework", "end"), p.trace)
            p.noSdk(); p.noMap(); f.inactive(); assertNull(f.holder.currentLineage()); f.balanced()
        }
    }

    @Test fun bootstrapIsExactRevocablePremiseNotReusableVendorHistoryOrRecoveredBProof() {
        val f = Fixture(); val b = Fixture(f.context); val proof = f.bootstrap()
        call(proof, "revoke") // trusted control-flow revokes before the first possible entry
        val request = f.holder.admitInit()!!; assertTrue(f.holder.completeFailure(request))
        assertEquals("REFUSED", disposition(f.run("RESUME", premise = proof)))
        assertEquals("REFUSED", disposition(b.run("RESUME", premise = proof)))
        for (phase in listOf("pending", "uncertain")) {
            val q = Fixture(); val premise = q.bootstrap(); val r = q.holder.admitInit()!!
            if (phase == "uncertain") assertTrue(q.holder.markUncertain(r))
            val p = Effects(q); assertEquals("REFUSED", disposition(q.run("RESUME", p, premise)))
            p.noSdk(); q.inactive()
        }
    }

    @Test fun initSuccessDuringNoEntryResumeIsNotRetroactivelySelectedAsCurrentL() {
        val f = Fixture(); val proof = f.bootstrap(); val p = Effects(f)
        var committed: LegacySdkLineageHolder.Lineage? = null
        p.after["framework"] = { call(proof, "revoke"); committed = f.initSuccess() }
        assertEquals("REFUSED", disposition(f.run("RESUME", p, proof)))
        p.noSdk(); p.noMap(); assertSame(committed, f.holder.currentLineage()); f.inactive()
        val next = Effects(f); assertEquals("ACTIVATED", disposition(f.run("RESUME", next)))
        assertEquals(1, next.trace.count { it == "active" })
    }

    @Test fun currentLWithTrueMapAbsenceForwardsOnlyActualActiveAndCompletes() {
        val f = Fixture(); val l = f.initSuccess(); val p = Effects(f)
        val result = f.run("RESUME", p)
        assertEquals("ACTIVATED", disposition(result)); assertEquals("COMPLETED", sdk(result))
        assertEquals("GENUINELY_NON_APPLICABLE", map(result))
        assertEquals(listOf("begin", "framework", "active", "childCount", "end"), p.trace)
        assertSame(l, f.holder.currentLineage()); assertNull(f.v.currentToken()); f.balanced()
    }

    @Test fun exactHealthyAttachmentOnlyForwardsWhileInactiveAndNormalPredicateStaysCurrentOnly() {
        val f = Fixture(); f.attach(); val record = f.record(); val token = f.v.currentToken(); val p = Effects(f)
        assertNull(get(f.a, "endpointPublicationSlot"))
        p.before["active"] = { f.inactive(); assertFalse(call(f.a, "publishedCustodyAttachmentFresh", f.f, f.w, f.canvas) as Boolean) }
        p.before["mapResume"] = { f.inactive(); assertSame(record, f.record()); assertSame(token, f.v.currentToken()) }
        assertEquals("ACTIVATED", disposition(f.run("RESUME", p)))
        assertEquals(listOf("begin", "framework", "active", "parent", "childCount", "childAt", "mapComponent", "mapView", "mapResume", "end"), p.trace)
        assertTrue(call(f.a, "publishedCustodyAttachmentFresh", f.f, f.w, f.canvas) as Boolean)
        assertSame(record, f.record()); assertSame(token, f.v.currentToken()); f.balanced()
    }

    @Test fun rawOnlyRecordOnlyMissingWeakViewAndStaleTokenRefuseWithoutRepair() {
        for (state in listOf("rawOnly", "recordOnly", "missingWeak", "staleToken")) {
            val f = Fixture(); f.attach(); val record = f.record(); val p = Effects(f)
            when (state) {
                "rawOnly" -> set(f.a, "custodyAttachmentRecord", null)
                "recordOnly" -> set(f.a, "naviView", null)
                "missingWeak" -> (get(record, "view") as WeakReference<*>).clear()
                "staleToken" -> f.v.retireExact(f.v.currentToken()!!)
            }
            val raw = get(f.a, "naviView"); val selected = get(f.a, "custodyAttachmentRecord")
            assertEquals("REFUSED", disposition(f.run("RESUME", p))); assertEquals(1, p.trace.count { it == "active" })
            p.noMap(); f.inactive(); assertSame(raw, get(f.a, "naviView")); assertSame(selected, get(f.a, "custodyAttachmentRecord"))
        }
    }

    @Test fun pendingAndDebtAreNeverStolenAbortedOrCompletedByTemporaryLifecycle() {
        val pending = Fixture(); val (frame, permit) = pending.pending()
        val attempt = get(frame, "attempt") as LegacyViewAttachmentIdentity.Attempt
        val p = Effects(pending); assertEquals("REFUSED", disposition(pending.run("RESUME", p)))
        p.noMap(); assertSame(frame, get(pending.a, "pendingCustodyAttachment"))
        assertTrue(pending.v.matchesPending(attempt, pending.h, pending.l!!)); assertTrue(pending.g.owns(permit))
        assertTrue(pending.g.releaseExact(permit))
        val debt = Fixture(); debt.attach(); val barrier = debt.debt(); val record = debt.record(); val token = debt.v.currentToken()
        val q = Effects(debt); assertEquals("REFUSED", disposition(debt.run("RESUME", q)))
        q.noMap(); assertSame(barrier, get(debt.a, "oldCustodyRetirementBarrier"))
        assertFalse(get(barrier, "completionAttempted") as Boolean)
        assertSame(record, debt.record()); assertSame(token, debt.v.currentToken())
    }

    @Test fun arbitraryTextViewAndUnownedChildAreResidueNotAbsenceOrMapAuthority() {
        for (kind in listOf("text", "view", "extraAlongsideMap")) {
            val f = Fixture(); f.initSuccess()
            if (kind == "extraAlongsideMap") f.attach()
            f.canvas.addView(if (kind == "text") TextView(RuntimeEnvironment.getApplication())
                else View(RuntimeEnvironment.getApplication()))
            val p = Effects(f); assertEquals("REFUSED", disposition(f.run("RESUME", p)))
            assertFalse(p.trace.contains("mapComponent")); assertFalse(p.trace.contains("mapResume"))
            assertEquals(1, f.canvas.childCount); f.inactive()
        }
    }

    @Test fun canvasRecordTokenRawAndLineageSubstitutionAfterEntryNeverAdoptLatest() {
        for (loss in listOf("canvas", "record", "token", "raw", "lineage")) {
            val f = Fixture(); f.attach(); val p = Effects(f)
            var successor: Any? = null
            p.after["active"] = {
                when (loss) {
                    "canvas" -> FrameLayout(RuntimeEnvironment.getApplication()).also { successor = it; set(f.a, "canvasHost", it) }
                    "record" -> { successor = f.replaceRecord() }
                    "token" -> {
                        val attempt = (f.v.beginAttachment(f.h, f.l!!) as LegacyViewAttachmentIdentity.BeginResult.Begun).attempt
                        successor = (f.v.commitAttached(attempt) as LegacyViewAttachmentIdentity.CommitResult.Attached).token
                    }
                    "raw" -> Mockito.mock(KNNaviView::class.java).also { successor = it; set(f.a, "naviView", it) }
                    "lineage" -> { successor = f.initSuccess() }
                }
            }
            assertEquals("REFUSED", disposition(f.run("RESUME", p)))
            p.noMap(); f.inactive()
            when (loss) {
                "canvas" -> assertSame(successor, get(f.a, "canvasHost"))
                "record" -> assertSame(successor, f.record())
                "token" -> assertSame(successor, f.v.currentToken())
                "raw" -> assertSame(successor, get(f.a, "naviView"))
                "lineage" -> assertSame(successor, f.holder.currentLineage())
            }
        }
    }

    @Test fun lossAtEveryMapGetterOrEffectDiscardsReturnedValueAndSuppressesNextEffect() {
        val seams = listOf("parent", "childCount", "childAt", "mapComponent", "mapView", "mapResume")
        for (seam in seams) {
            val f = Fixture(); f.attach(); val p = Effects(f)
            p.after[seam] = { f.run("PAUSE") }
            assertEquals("STALE", disposition(f.run("RESUME", p)))
            val entered = p.trace.filter { it in seams }
            assertEquals(seams.take(seams.indexOf(seam) + 1), entered)
            assertEquals(1, p.trace.count { it == "framework" }); assertEquals(1, p.trace.count { it == "end" })
            f.inactive(); f.balanced()
        }
    }

    @Test fun getterNullThrowAndMembershipMismatchNeverBecomeGenuineAbsence() {
        for (fault in listOf("parent", "childCount", "childAt", "mapComponent", "mapView", "nullComponent", "nullMap", "wrongParent", "wrongChild")) {
            val f = Fixture(); f.attach(); val p = Effects(f)
            when (fault) {
                "nullComponent" -> p.nullComponent = true
                "nullMap" -> p.nullMap = true
                "wrongParent" -> p.wrongParent = true
                "wrongChild" -> p.wrongChild = true
                else -> p.throws[fault] = IllegalStateException(fault)
            }
            val result = f.run("RESUME", p)
            assertTrue(disposition(result) in listOf("REFUSED", "ENTERED_FAILED"))
            assertNotEquals("GENUINELY_NON_APPLICABLE", map(result)); assertFalse(p.trace.contains("mapResume"))
            f.inactive(); f.balanced()
        }
    }

    @Test fun SDKReentryAtAllFourMatchingEffectsHasNoOldNextPhysicalEffectOrActivation() {
        for ((kind, seam) in listOf("START" to "foreground", "RESUME" to "active", "PAUSE" to "resign", "STOP" to "background")) {
            val f = Fixture(); f.attach(); val p = Effects(f)
            p.after[seam] = { f.run("DESTROY") }
            assertEquals("STALE", disposition(f.run(kind, p)))
            assertEquals(1, p.trace.count { it == seam }); assertEquals(1, p.trace.count { it == "framework" })
            assertFalse(p.trace.contains("mapResume")); assertEquals(1, p.trace.count { it == "end" })
            assertEquals(LegacyHostGeneration.State.INVALIDATED, f.h.inspect().state); f.balanced()
        }
    }

    @Test fun capturedLChangesAtEachSDKSeamNeverAdoptNewLOrResumeMap() {
        for ((kind, seam) in listOf("START" to "foreground", "RESUME" to "active", "PAUSE" to "resign", "STOP" to "background")) {
            val f = Fixture(); f.attach(); val p = Effects(f); val old = f.l
            var newer: LegacySdkLineageHolder.Lineage? = null
            p.after[seam] = { newer = f.initSuccess() }
            val result = f.run(kind, p)
            assertEquals("REFUSED", disposition(result)); assertNotSame(old, newer)
            assertSame(newer, f.holder.currentLineage()); assertFalse(p.trace.contains("mapResume")); f.inactive()
        }
    }

    @Test fun resumeInterruptedBeforeAfterFrameworkSDKMapOrEndNeverCompletesOldTurn() {
        for ((seam, before) in listOf("framework" to true, "framework" to false,
            "active" to true, "active" to false, "mapResume" to false, "end" to true)) {
            val f = Fixture(); f.attach(); val p = Effects(f)
            (if (before) p.before else p.after)[seam] = { f.run("PAUSE") }
            assertEquals("STALE", disposition(f.run("RESUME", p)))
            assertEquals(1, p.trace.count { it == "framework" }); assertEquals(1, p.trace.count { it == "end" })
            if (seam == "framework") { p.noSdk(); p.noMap() }
            if (seam == "active") p.noMap()
            f.inactive(); f.balanced()
        }
    }

    @Test fun R2BeforeSDKBetweenSDKAndMapAndAfterOwnEndPreservesItsActivation() {
        for ((seam, after) in listOf("framework" to false, "active" to true, "end" to true)) {
            val f = Fixture(); f.attach(); val p = Effects(f); val next = Effects(f)
            var second: Any? = null
            (if (after) p.after else p.before)[seam] = { second = f.run("RESUME", next) }
            assertEquals("STALE", disposition(f.run("RESUME", p)))
            assertEquals("ACTIVATED", disposition(requireNotNull(second)))
            assertEquals(LegacyHostGeneration.State.ATTACHED_ACTIVE, f.h.inspect().state)
            if (seam != "end") p.noMap()
            assertNull(get(f.a, "genuineLifecycleTurnSlot")); f.balanced()
        }
    }

    @Test fun staleOuterCleanupCannotClearSuccessorTurnOrAbandonSuccessorPreparedToken() {
        val f = Fixture(); f.attach(); val p = Effects(f)
        var newerTurn: Any? = null
        var newerToken: LegacyActivityHostCustody.ResumeInvocation? = null
        p.after["active"] = {
            newerTurn = call(f.a, "issueDormantGenuineLifecycleTurn", f.bundle)
            newerToken = (f.f.prepareResume { assertSame(f.o, it) }
                as LegacyActivityHostCustody.ResumePreparation.Prepared).invocation
        }
        assertEquals("STALE", disposition(f.run("RESUME", p)))
        assertSame(newerTurn, get(f.a, "genuineLifecycleTurnSlot")); p.noMap()
        assertSame(LegacyActivityHostCustody.ResumeCompletion.Activated, f.f.completeResume(newerToken!!))
        call(f.a, "clearDormantGenuineLifecycleTurn", newerTurn); f.balanced()
    }

    @Test fun stopDestroyInterruptResumeAndPauseAndPauseInterruptsStart() {
        for ((kind, seam, successor) in listOf(
            Triple("RESUME", "active", "STOP"), Triple("RESUME", "active", "DESTROY"),
            Triple("PAUSE", "mapPause", "STOP"), Triple("PAUSE", "mapPause", "DESTROY"),
            Triple("START", "framework", "PAUSE"))) {
            val f = Fixture(); f.attach(); val p = Effects(f)
            p.after[seam] = { f.run(successor) }
            assertEquals("STALE", disposition(f.run(kind, p)))
            if (kind == "RESUME") p.noMap()
            if (kind == "PAUSE") assertFalse(p.trace.contains("resign"))
            if (kind == "START") assertFalse(p.trace.contains("foreground"))
            f.balanced()
        }
    }

    @Test fun ordinarySDKMapFrameworkOrBridgeEndFailureNeverActivatesAndIsNotRetried() {
        for (seam in listOf("active", "mapResume", "framework", "end")) {
            val f = Fixture(); f.attach(); val p = Effects(f); val failure = IllegalStateException(seam)
            if (seam == "end") p.after["end"] = { throw failure } else p.throws[seam] = failure
            val result = f.run("RESUME", p)
            assertEquals("ENTERED_FAILED", disposition(result)); assertSame(failure, failures(result).single())
            assertEquals(1, p.trace.count { it == seam }); assertEquals(1, p.trace.count { it == "framework" })
            assertEquals(1, p.trace.count { it == "end" }); f.inactive(); f.balanced()
            if (seam == "framework") { p.noSdk(); p.noMap() }
            if (seam == "active") p.noMap()
            assertNull(get(f.f, "pendingResume"))
        }
    }

    @Test fun ordinaryMapPauseFailureStillAttemptsFreshResignAndPreservesFirstAndLaterFailures() {
        val f = Fixture(); f.attach(); val record = f.record(); val token = f.v.currentToken(); val p = Effects(f)
        val first = IllegalStateException("map pause"); val second = IllegalStateException("resign")
        p.throws["mapPause"] = first; p.throws["resign"] = second
        val result = f.run("PAUSE", p)
        assertEquals("ENTERED_FAILED", disposition(result)); assertEquals(listOf(first, second), failures(result))
        assertTrue(p.trace.indexOf("mapPause") < p.trace.indexOf("resign"))
        assertTrue(p.trace.indexOf("resign") < p.trace.indexOf("framework"))
        assertSame(record, f.record()); assertSame(token, f.v.currentToken()); f.inactive(); f.balanced()
    }

    @Test fun ordinaryMapPauseFailureWithReentryDoesNotAttemptOldResign() {
        val f = Fixture(); f.attach(); val p = Effects(f); val failure = IllegalStateException("map pause")
        p.before["mapPause"] = { f.run("STOP") }; p.throws["mapPause"] = failure
        val result = f.run("PAUSE", p)
        assertEquals("STALE", disposition(result)); assertSame(failure, failures(result).single())
        assertFalse(p.trace.contains("resign")); assertEquals(1, p.trace.count { it == "framework" }); f.balanced()
    }

    @Test fun mapPauseGetterReentryStopsNextGetterEffectAndOldResign() {
        for (seam in listOf("parent", "mapComponent", "mapView", "mapPause")) {
            val f = Fixture(); f.attach(); val p = Effects(f)
            p.after[seam] = { f.run("STOP") }
            assertEquals("STALE", disposition(f.run("PAUSE", p)))
            assertFalse(p.trace.contains("resign"))
            if (seam != "mapPause") assertFalse(p.trace.contains("mapPause"))
            if (seam == "mapComponent") assertFalse(p.trace.contains("mapView"))
            f.balanced()
        }
    }

    @Test fun startAndStopForwardOnlyMatchingSDKAndRemainInactiveWithTemporaryVRetained() {
        for ((kind, seam) in listOf("START" to "foreground", "STOP" to "background")) {
            val f = Fixture(); f.attach(); val token = f.v.currentToken(); val record = f.record(); val r = f.r.begin()!!
            val p = Effects(f)
            p.before["framework"] = { assertFalse(f.r.matches(r, f.f, f.a, f.o)); f.inactive() }
            assertEquals("COMPLETED", disposition(f.run(kind, p)))
            assertEquals(if (kind == "START") listOf("begin", "framework", "foreground", "end")
                else listOf("begin", "locationStop", "background", "framework", "end"), p.trace)
            assertSame(token, f.v.currentToken()); assertSame(record, f.record()); f.inactive(); f.balanced()
        }
    }

    @Test fun locationFailureStillAllowsIndependentFreshBackgroundButReentrySuppressesIt() {
        for (reentry in listOf(false, true)) {
            val f = Fixture(); f.initSuccess(); val p = Effects(f)
            if (reentry) p.before["locationStop"] = { f.run("PAUSE") }
            p.throws["locationStop"] = IllegalStateException("location")
            val result = f.run("STOP", p)
            assertEquals(if (reentry) "STALE" else "ENTERED_FAILED", disposition(result))
            assertEquals(if (reentry) 0 else 1, p.trace.count { it == "background" })
            assertEquals(1, p.trace.count { it == "framework" }); f.balanced()
        }
    }

    @Test fun destroyPermanentlyLosesHRVRetainsRawDebtAndNeverReleasesHeldWriterG() {
        val f = Fixture(); f.attach(); val record = f.record(); val debt = f.debt(); val r = f.r.begin()!!
        val permit = f.g.tryAcquire()!!; val lineage = f.l; val p = Effects(f)
        p.before["destroyCleanup"] = {
            assertFalse(f.r.matches(r, f.f, f.a, f.o)); assertNull(f.v.currentToken())
            assertEquals(LegacyHostGeneration.State.INVALIDATED, f.h.inspect().state)
            assertTrue(f.g.owns(permit))
        }
        assertEquals("COMPLETED", disposition(f.run("DESTROY", p)))
        assertEquals(listOf("begin", "destroyCleanup", "framework", "end"), p.trace)
        p.noSdk(); p.noMap(); assertFalse(f.h.inspect().released)
        assertSame(f.w, get(f.a, "naviView")); assertSame(record, f.record())
        assertSame(debt, get(f.a, "oldCustodyRetirementBarrier")); assertSame(lineage, f.holder.currentLineage())
        assertTrue(f.g.owns(permit)); assertTrue(f.g.releaseExact(permit)); f.balanced()
    }

    @Test fun destroyInvalidatesPendingVAfterPermanentFWithoutClearingOriginatingFrameOrG() {
        val f = Fixture(); val (frame, permit) = f.pending()
        val attempt = get(frame, "attempt") as LegacyViewAttachmentIdentity.Attempt
        val p = Effects(f); assertEquals("COMPLETED", disposition(f.run("DESTROY", p)))
        assertFalse(f.v.matchesPending(attempt, f.h, f.l!!))
        assertSame(frame, get(f.a, "pendingCustodyAttachment")); assertTrue(f.g.owns(permit))
        assertTrue(f.g.releaseExact(permit)); assertFalse(f.h.inspect().released)
    }

    @Test fun allLifecycleKindsLeaveForeignHeldGToItsExactWriter() {
        for (kind in listOf("START", "RESUME", "PAUSE", "STOP", "DESTROY")) {
            val f = Fixture(); f.initSuccess(); val permit = f.g.tryAcquire()!!; val p = Effects(f)
            for (seam in listOf("begin", "framework", "foreground", "active", "resign", "background", "end"))
                p.before[seam] = { assertTrue(f.g.owns(permit)); assertNull(f.g.tryAcquire()) }
            f.run(kind, p); assertTrue(f.g.owns(permit)); assertTrue(f.g.releaseExact(permit))
        }
    }

    @Test fun bridgeBeforeEntryFailurePoisonsHWithoutOEventAndAttemptsFrameworkButNotEnd() {
        val f = Fixture(); f.activate(); val p = Effects(f); val failure = IllegalStateException("before entry")
        p.throws["begin"] = failure
        val result = f.run("RESUME", p)
        assertEquals("ENTERED_FAILED", disposition(result)); assertSame(failure, failures(result).single())
        assertEquals(listOf("begin", "framework"), p.trace)
        f.inactive(); assertFalse(f.h.inspect().clearingCompleted); f.balanced()
        val prepared = f.f.prepareResume { }
            as LegacyActivityHostCustody.ResumePreparation.Prepared
        assertTrue(f.f.completeResume(prepared.invocation) is LegacyActivityHostCustody.ResumeCompletion.Refused)
    }

    @Test fun truthfulEnteredBeginFailureBalancesOwnScopeAndDestroyStillInvalidatesV() {
        for (kind in listOf("RESUME", "DESTROY")) {
            val f = Fixture(); f.attach(); val p = Effects(f)
            p.beginEnteredFailure = IllegalStateException("after entry")
            val result = f.run(kind, p)
            assertEquals("ENTERED_FAILED", disposition(result)); p.noSdk(); p.noMap()
            assertEquals(1, p.trace.count { it == "end" }); assertEquals(1, p.trace.count { it == "framework" })
            assertFalse(f.h.inspect().clearingCompleted); f.balanced()
            if (kind == "DESTROY") assertNull(f.v.currentToken()) else f.inactive()
        }
    }

    @Test fun nestedR2BalancesItsOwnBridgeBeforeStaleOuterEndAndFailureDoesNotFakeBalance() {
        val f = Fixture(); f.initSuccess(); val p = Effects(f); val q = Effects(f)
        p.after["active"] = {
            assertEquals(1, f.scopes.size)
            assertEquals("ACTIVATED", disposition(f.run("RESUME", q)))
            assertEquals(listOf(p.scope), f.scopes)
        }
        assertEquals("STALE", disposition(f.run("RESUME", p))); f.balanced()
        val z = Fixture(); z.initSuccess(); val broken = Effects(z)
        broken.throws["end"] = IllegalStateException("before end")
        assertEquals("ENTERED_FAILED", disposition(z.run("RESUME", broken)))
        assertEquals(listOf(broken.scope), z.scopes); assertEquals(1, get(z.o, "liveEventProcessingDepth"))
        z.inactive() // End attempted once; unknown depth is not repaired or claimed clean.
    }

    @Test fun actualCompleteStaleRefusedAndDuplicateNeverMintActivationOrCancelSuccessor() {
        val stale = Fixture(); stale.initSuccess(); val p = Effects(stale)
        var successor: LegacyActivityHostCustody.ResumeInvocation? = null
        p.after["end"] = { successor = (stale.f.prepareResume { }
            as LegacyActivityHostCustody.ResumePreparation.Prepared).invocation }
        assertEquals("STALE", disposition(stale.run("RESUME", p)))
        assertSame(LegacyActivityHostCustody.ResumeCompletion.Activated, stale.f.completeResume(successor!!))
        val refused = Fixture(); refused.initSuccess(); val q = Effects(refused)
        q.after["end"] = { (get(refused.f, "hostRef") as WeakReference<*>).clear() }
        assertEquals("REFUSED", disposition(refused.run("RESUME", q))); refused.inactive()
        val duplicate = Fixture(); duplicate.initSuccess(); val z = Effects(duplicate)
        var token: LegacyActivityHostCustody.ResumeInvocation? = null
        z.before["framework"] = { token = get(duplicate.f, "pendingResume") as LegacyActivityHostCustody.ResumeInvocation }
        assertEquals("ACTIVATED", disposition(duplicate.run("RESUME", z)))
        assertSame(LegacyActivityHostCustody.ResumeCompletion.Stale, duplicate.f.completeResume(token!!))
        assertFalse(duplicate.f.abandonResume(token!!)); assertEquals(LegacyHostGeneration.State.ATTACHED_ACTIVE, duplicate.h.inspect().state)
    }

    @Test fun stickyPoisonAndDestroyedAWithSharedProcessLCannotUseBCustody() {
        val a = Fixture(); a.initSuccess(); val b = Fixture(a.context)
        a.f.clearForPause { throw IllegalStateException("poison") }
        val p = Effects(a); assertEquals("REFUSED", disposition(a.run("RESUME", p))); p.noSdk(); p.noMap()
        a.run("DESTROY")
        val q = Effects(a); assertEquals("REFUSED", disposition(a.run("RESUME", q))); q.noSdk(); q.noMap()
        val next = Effects(b); assertEquals("ACTIVATED", disposition(b.run("RESUME", next)))
        assertEquals(listOf("begin", "framework", "active", "childCount", "end"), next.trace)
        assertSame(a.l, a.holder.currentLineage()); assertNotSame(a.f, b.f); assertNotSame(a.h, b.h)
        assertEquals(LegacyHostGeneration.State.INVALIDATED, a.h.inspect().state)
    }

    @Test fun beginBoundaryReentryPreservesNewEventAndPreventsOldLogicalOrPhysicalWork() {
        val f = Fixture(); f.initSuccess(); val p = Effects(f); val q = Effects(f)
        p.after["begin"] = { assertEquals("ACTIVATED", disposition(f.run("RESUME", q))) }
        assertEquals("STALE", disposition(f.run("RESUME", p)))
        assertEquals(listOf("begin", "framework", "end"), p.trace)
        assertEquals(LegacyHostGeneration.State.ATTACHED_ACTIVE, f.h.inspect().state)
        f.balanced()
    }

    @Test fun ordinaryGetterThrowAfterReentryStillPostchecksAndPreservesFailureWithoutNextEffect() {
        for (seam in listOf("parent", "childCount", "childAt", "mapComponent", "mapView")) {
            val f = Fixture(); f.attach(); val p = Effects(f); val failure = IllegalStateException(seam)
            p.before[seam] = { f.run("PAUSE") }; p.throws[seam] = failure
            val result = f.run("RESUME", p)
            assertEquals("STALE", disposition(result)); assertSame(failure, failures(result).single())
            assertFalse(p.trace.contains("mapResume")); f.inactive(); f.balanced()
        }
    }

    @Test fun privateShapeHasOpaqueNegativeTokenAndEffectPortCannotOwnPositiveCoreState() {
        for (n in listOf("GenuineLifecycleTurn", "GenuineLifecycleEffectPort", "GenuineLifecycleMapTarget", "NoVendorEntryBootstrap", "GenuineLifecycleResult"))
            assertTrue(Modifier.isPrivate(type(n).modifiers))
        assertTrue(type("GenuineLifecycleTurn").declaredFields.isEmpty())
        val a = MainActivity::class.java
        assertTrue(Modifier.isPrivate(a.getDeclaredField("genuineLifecycleTurnSlot").modifiers))
        assertTrue(Modifier.isPrivate(a.declaredMethods.single { it.name == "forwardDormantOriginalAGenuineLifecycle" }.modifiers))
        assertTrue(type("GenuineLifecycleEffectPort").declaredFields.isEmpty())
        assertEquals(setOf("begin", "end", "framework", "foreground", "active", "resign", "background", "locationStop", "destroyCleanup", "parent", "childCount", "childAt", "mapComponent", "mapView", "mapResume", "mapPause"),
            type("GenuineLifecycleEffectPort").declaredMethods.map { it.name }.toSet())
        assertEquals(setOf("record", "raw", "canvas", "token", "lineage"),
            type("GenuineLifecycleMapTarget").declaredFields.map { it.name }.toSet())
        assertFalse(type("GenuineLifecycleMapTarget").declaredFields.any { it.type == LegacyViewMutationExclusion.Permit::class.java })
        assertTrue(a.declaredMethods.none { it.name.contains("LateSuccess") || it.name.contains("Synthetic") })
    }
}
