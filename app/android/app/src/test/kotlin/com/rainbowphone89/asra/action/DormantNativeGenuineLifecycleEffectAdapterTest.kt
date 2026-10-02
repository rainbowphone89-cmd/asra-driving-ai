package com.rainbowphone89.asra.action

import android.media.AudioFocusRequest
import android.media.AudioManager
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import com.kakaomobility.knsdk.ui.view.KNNaviView
import com.kakaomobility.knsdk.ui.component.KNComponentMapView
import com.rainbowphone89.asra.MainActivity
import com.rainbowphone89.asra.location.DeviceLocationController
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Modifier
import java.lang.reflect.Proxy

/** Actual D311 negative transport and unchanged D304; only external effects are injected. */
@RunWith(RobolectricTestRunner::class)
class DormantNativeGenuineLifecycleEffectAdapterTest {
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
    private fun event(n: String) = type("GenuineLifecycleEvent").enumConstants!!.first {
        (it as Enum<*>).name == n
    }
    private fun name(x: Any?) = (x as Enum<*>).name
    @Suppress("UNCHECKED_CAST")
    private fun failures(x: Any) = get(x, "failures") as List<Throwable>
    private fun expectFailure(body: () -> Unit): Throwable {
        try { body() } catch (e: Throwable) { return e }
        throw AssertionError("Expected failure")
    }

    private inner class Fixture {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("D311")
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(o)
        val canvas = FrameLayout(RuntimeEnvironment.getApplication())
        val context = LegacyGuidanceProcessContext.isolatedForTest()
        val owner = LegacySdkNoVendorEntryProvenance()
        val bundle: Any
        val f: LegacyActivityHostCustody
        val r: LegacySdkInitPresentationCustody
        val v: LegacyViewAttachmentIdentity
        val g: LegacyViewMutationExclusion
        val h get() = f.generation
        val holder get() = context.lineageHolder
        var wrapper: Any? = null
        val w = Mockito.mock(KNNaviView::class.java)
        init {
            set(a, "activeGuidanceObservation", o)
            set(a, "activeGuidanceCallbackBridge", bridge)
            set(a, "canvasHost", canvas)
            bundle = requireNotNull(call(a, "publishDormantOriginalAViewOwner", context, a, o))
            f = get(bundle, "custody") as LegacyActivityHostCustody
            r = get(bundle, "presentation") as LegacySdkInitPresentationCustody
            v = get(bundle, "identity") as LegacyViewAttachmentIdentity
            g = get(bundle, "guard") as LegacyViewMutationExclusion
            Mockito.`when`(w.parent).thenReturn(canvas)
        }
        fun bootstrap(): Any {
            val x = requireNotNull(call(a, "issueDormantOriginalANoVendorEntryBootstrap",
                context, owner, bundle))
            wrapper = x
            return requireNotNull(call(a, "scopeDormantOriginalANoVendorEntryBootstrap",
                context, owner, bundle, x))
        }
        fun success() = requireNotNull(holder.completeSuccess(requireNotNull(holder.admitInit())))
        fun attach() {
            val l = success()
            val p = f.prepareResume {} as LegacyActivityHostCustody.ResumePreparation.Prepared
            assertSame(LegacyActivityHostCustody.ResumeCompletion.Activated, f.completeResume(p.invocation))
            val attempt = r.begin()!!
            val permit = g.tryAcquire()!!
            assertTrue(call(a, "beginDormantCustodyAttachment", f, r, attempt, g, permit, l, v) as Boolean)
            assertTrue(call(a, "bindDormantCustodyAttachmentView",
                get(a, "pendingCustodyAttachment"), w) as Boolean)
            assertTrue(call(a, "finishDormantCustodyAttachment") as Boolean)
            assertTrue(r.retireExact(attempt)); assertTrue(g.releaseExact(permit))
        }
        fun run(kind: String, effects: Effects, scope: Any? = null) = requireNotNull(call(a,
            "forwardDormantOriginalAGenuineLifecycle", bundle, event(kind), scope, effects.port(kind)))
        fun native(kind: String = "RESUME") = requireNotNull(call(a,
            "createDormantNativeGenuineLifecyclePort", event(kind)))
        fun release() = call(a, "releaseDormantOriginalANoVendorEntryBootstrapAfterPermanentLoss",
            context, owner, bundle, requireNotNull(wrapper)) as Boolean
        fun depth() = get(o, "liveEventProcessingDepth") as Int
    }

    /** No authority algorithm: actual bridge/inventory by default, external boundary hooks only. */
    private inner class Effects(val f: Fixture) {
        val trace = mutableListOf<String>()
        val frameworkEvents = mutableListOf<Any>()
        val hook = mutableMapOf<String, () -> Unit>()
        val throws = mutableMapOf<String, Throwable>()
        val component = Any()
        val map = Any()
        var retained = false
        val bindings: Any = Proxy.newProxyInstance(type("NativeGenuineLifecycleEffects").classLoader,
            arrayOf(type("NativeGenuineLifecycleEffects"))) { self, method, args ->
            val x = args ?: emptyArray()
            if (method.name == "toString") return@newProxyInstance "D311 external effects"
            if (method.name == "hashCode") return@newProxyInstance System.identityHashCode(self)
            if (method.name == "equals") return@newProxyInstance self === x.singleOrNull()
            trace.add(method.name)
            val value: Any? = when (method.name) {
                "begin" -> { f.bridge.beginExternalEvent(x[0] as String); null }
                "end" -> { f.bridge.endExternalEvent(); null }
                "framework" -> { frameworkEvents.add(requireNotNull(x[0])); null }
                "foreground", "active", "resign", "background",
                "locationStop", "destroyCleanup" -> null
                "parent" -> { assertSame(f.w, x[0]); f.w.parent }
                "childCount" -> { assertSame(f.canvas, x[0]); if (retained) 1 else f.canvas.childCount }
                "childAt" -> { assertSame(f.canvas, x[0]); assertEquals(0, x[1]); f.w }
                "mapComponent" -> { assertSame(f.w, x[0]); component }
                "mapView" -> { assertSame(component, x[0]); map }
                "mapResume", "mapPause" -> { assertSame(map, x[0]); null }
                else -> error(method.name)
            }
            hook.remove(method.name)?.invoke()
            throws[method.name]?.let { throw it }
            value
        }
        fun port(kind: String) = make("NativeGenuineLifecycleEffectPort", event(kind), bindings)
        fun count(n: String) = trace.count { it == n }
    }

    @Test fun privateShapeHasNoDurablePortOrAuthorityFields() {
        for (n in listOf("NativeGenuineLifecycleEffectPort", "NativeGenuineLifecycleEffects"))
            assertTrue(Modifier.isPrivate(type(n).modifiers))
        for (n in listOf("createDormantNativeGenuineLifecyclePort", "invokeDormantOriginalFrameworkLifecycle"))
            assertTrue(Modifier.isPrivate(MainActivity::class.java.declaredMethods.first { it.name == n }.modifiers))
        assertFalse(MainActivity::class.java.declaredFields.any {
            it.type == type("NativeGenuineLifecycleEffectPort") ||
                it.type == type("NativeGenuineLifecycleEffects") ||
                it.type == type("GenuineLifecycleEffectPort")
        })
        assertEquals(setOf("event", "effects", "frameworkAttempted", "beginAttempted", "entered", "endAttempted"),
            type("NativeGenuineLifecycleEffectPort").declaredFields.map { it.name }.toSet())
        assertFalse(type("NativeGenuineLifecycleEffectPort").declaredFields.any { Modifier.isStatic(it.modifiers) })
    }

    @Test fun everyFixedFrameworkEventDispatchesOnceAndRefusesWrongOrDuplicate() {
        val f = Fixture()
        for (kind in listOf("START", "RESUME", "PAUSE", "STOP", "DESTROY")) {
            val e = Effects(f)
            val p = e.port(kind)
            val wrong = if (kind == "START") "RESUME" else "START"
            assertTrue(expectFailure { call(p, "framework", event(wrong)) } is IllegalStateException)
            assertEquals(0, e.count("framework"))
            e.hook["framework"] = { assertTrue(get(p, "frameworkAttempted") as Boolean) }
            call(p, "framework", event(kind))
            assertEquals(1, e.count("framework"))
            assertSame(event(kind), e.frameworkEvents.single())
            assertTrue(expectFailure { call(p, "framework", event(kind)) } is IllegalStateException)
            assertEquals(1, e.count("framework"))
        }
    }

    @Test fun frameworkThrowIsObservedOnceWithoutRetryOrActivation() {
        val f = Fixture(); val scope = f.bootstrap(); val e = Effects(f)
        val failure = IllegalStateException("framework")
        e.throws["framework"] = failure
        val p = e.port("RESUME")
        val result = requireNotNull(call(f.a, "forwardDormantOriginalAGenuineLifecycle",
            f.bundle, event("RESUME"), scope, p))
        assertSame(failure, failures(result).single())
        assertEquals("ENTERED_FAILED", name(get(result, "disposition")))
        assertEquals(1, e.count("framework")); assertEquals(0, f.depth())
        expectFailure { call(p, "framework", event("RESUME")) }
        assertEquals(1, e.count("framework"))
        assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.h.inspect().state)
    }

    @Test fun nativeNormalBridgeIsBalancedAndDuplicateEndCannotConsumeForeignScope() {
        val f = Fixture(); val p = f.native()
        val entry = call(p, "begin", "ACTIVITY_RESUME")!!
        assertTrue(get(entry, "entered") as Boolean); assertNull(get(entry, "failure"))
        assertEquals(1, f.depth())
        call(p, "end"); assertEquals(0, f.depth())
        f.bridge.beginExternalEvent("FOREIGN")
        call(p, "end"); assertEquals(1, f.depth())
        f.bridge.endExternalEvent(); assertEquals(0, f.depth())
    }

    @Test fun nativeWrongReasonDoesNotEnterOrEndAndDuplicateBeginCannotAddDepth() {
        val f = Fixture(); val p = f.native()
        f.bridge.beginExternalEvent("FOREIGN")
        val wrong = call(p, "begin", "ACTIVITY_PAUSE")!!
        assertFalse(get(wrong, "entered") as Boolean); assertNotNull(get(wrong, "failure"))
        call(p, "end"); assertEquals(1, f.depth())
        val normal = call(p, "begin", "ACTIVITY_RESUME")!!
        assertTrue(get(normal, "entered") as Boolean); assertEquals(2, f.depth())
        val duplicate = call(p, "begin", "ACTIVITY_RESUME")!!
        assertFalse(get(duplicate, "entered") as Boolean); assertNotNull(get(duplicate, "failure"))
        assertEquals(2, f.depth())
        call(p, "end"); call(p, "end"); assertEquals(1, f.depth())
        f.bridge.endExternalEvent(); assertEquals(0, f.depth())
    }

    @Test fun actualCounterExhaustionStillEntersAndRequiresOwnEnd() {
        val f = Fixture()
        f.o.seedLiveCountersForTest(eventGeneration = Long.MAX_VALUE)
        val p = f.native()
        val entry = call(p, "begin", "ACTIVITY_RESUME")!!
        assertTrue(get(entry, "entered") as Boolean); assertNull(get(entry, "failure"))
        assertTrue(get(f.o, "liveCounterExhausted") as Boolean)
        assertEquals(1, f.depth()); call(p, "end"); assertEquals(0, f.depth())
        val q = f.native()
        assertTrue(get(call(q, "begin", "ACTIVITY_RESUME")!!, "entered") as Boolean)
        call(q, "end"); assertEquals(0, f.depth())
    }

    @Test fun enteredFailurePreservesExactThrowableAndD304OwnsOneEnd() {
        val f = Fixture(); val scope = f.bootstrap(); val e = Effects(f)
        val failure = IllegalStateException("after native bridge entry")
        e.throws["begin"] = failure
        val p = e.port("RESUME")
        val result = requireNotNull(call(f.a, "forwardDormantOriginalAGenuineLifecycle",
            f.bundle, event("RESUME"), scope, p))
        assertSame(failure, failures(result).first())
        assertEquals("ENTERED_FAILED", name(get(result, "disposition")))
        assertEquals(1, e.count("begin")); assertEquals(1, e.count("end"))
        assertEquals(1, e.count("framework")); assertEquals(0, f.depth())
        assertEquals(0, e.count("active")); assertEquals(0, e.count("mapResume"))
        assertTrue(get(p, "entered") as Boolean)
        call(p, "end"); assertEquals(1, e.count("end"))
    }

    @Test fun directEnteredFailureIsTruthfulAndFailedEndAttemptCannotRetry() {
        val f = Fixture(); val e = Effects(f); val p = e.port("PAUSE")
        val beginFailure = IllegalStateException("entered")
        e.throws["begin"] = beginFailure
        val entry = call(p, "begin", "ACTIVITY_PAUSE")!!
        assertTrue(get(entry, "entered") as Boolean)
        assertSame(beginFailure, get(entry, "failure")); assertEquals(1, f.depth())
        val endFailure = IllegalStateException("after end")
        e.throws["end"] = endFailure
        assertSame(endFailure, expectFailure { call(p, "end") })
        call(p, "end")
        assertEquals(1, e.count("end")); assertEquals(0, f.depth())
    }

    @Test fun nativePhysicalGettersUseOnlySuppliedRawAndCanvas() {
        val f = Fixture(); val p = f.native()
        val foreignCanvas = FrameLayout(RuntimeEnvironment.getApplication())
        val child = TextView(RuntimeEnvironment.getApplication())
        foreignCanvas.addView(child)
        val raw = Mockito.mock(KNNaviView::class.java)
        Mockito.`when`(raw.parent).thenReturn(foreignCanvas)
        set(f.a, "naviView", f.w)
        assertSame(foreignCanvas, call(p, "parent", raw))
        assertEquals(1, call(p, "childCount", foreignCanvas))
        assertSame(child, call(p, "childAt", foreignCanvas, 0))
        assertEquals(0, f.canvas.childCount)
        Mockito.verify(raw, Mockito.times(1)).parent
        Mockito.verifyNoInteractions(f.w)
    }

    @Test fun typedNativeGettersAndInjectedMapStagesPreserveExactIdentityAndCounts() {
        val f = Fixture(); val p = f.native()
        val raw = Mockito.mock(KNNaviView::class.java)
        val component = Mockito.mock(KNComponentMapView::class.java)
        Mockito.`when`(raw.mapComponent).thenReturn(component)
        set(f.a, "naviView", f.w)
        assertSame(component, call(p, "mapComponent", raw))
        // Default mocked getter is null. Do not load/render a real vendor map to create a stage.
        assertNull(call(p, "mapView", component))
        Mockito.verify(raw, Mockito.times(1)).mapComponent
        Mockito.verify(component, Mockito.times(1)).mapView
        Mockito.verifyNoInteractions(f.w)
        val e = Effects(f); val injected = e.port("RESUME")
        assertSame(e.component, call(injected, "mapComponent", f.w))
        assertSame(e.map, call(injected, "mapView", e.component))
        call(injected, "mapResume", e.map); call(injected, "mapPause", e.map)
        assertEquals(listOf("mapComponent", "mapView", "mapResume", "mapPause"), e.trace)
        for (n in e.trace) assertEquals(1, e.count(n))
    }

    @Test fun nativeMapOrdinaryThrowIsNotSwallowedOrRetried() {
        val f = Fixture(); f.attach(); val e = Effects(f); e.retained = true
        val failure = IllegalStateException("mock map")
        e.throws["mapResume"] = failure
        val result = f.run("RESUME", e)
        assertSame(failure, failures(result).single())
        assertEquals("ENTERED_FAILED", name(get(result, "map")))
        assertEquals("ENTERED_FAILED", name(get(result, "disposition")))
        assertEquals(1, e.count("mapResume")); assertEquals(0, e.count("mapPause"))
        assertEquals(1, e.count("framework")); assertEquals(1, e.count("end"))
        assertEquals(0, f.depth())
    }

    @Test fun nativeLocationUninitializedAndInitializedStopHaveNoCreationOrRetry() {
        val f = Fixture(); val p = f.native("STOP")
        assertNull(get(f.a, "locationController"))
        call(p, "locationStop")
        assertNull(get(f.a, "locationController"))
        val location = Mockito.mock(DeviceLocationController::class.java)
        set(f.a, "locationController", location)
        call(p, "locationStop"); Mockito.verify(location, Mockito.times(1)).stop()
        val failure = IllegalStateException("stop")
        Mockito.doThrow(failure).`when`(location).stop()
        assertSame(failure, expectFailure { call(p, "locationStop") })
        Mockito.verify(location, Mockito.times(2)).stop()
    }

    @Test fun nativeDestroyNullAndSpeechOnlyAndTtsOnlyArePartialSetupSafe() {
        val f = Fixture(); val p = f.native("DESTROY")
        call(p, "destroyCleanup")
        assertNull(get(f.a, "speechRecognizer")); assertNull(get(f.a, "textToSpeech"))
        val speech = Mockito.mock(SpeechRecognizer::class.java)
        set(f.a, "speechRecognizer", speech); call(p, "destroyCleanup")
        val order = Mockito.inOrder(speech); order.verify(speech).cancel(); order.verify(speech).destroy()
        assertNull(get(f.a, "speechRecognizer"))
        val tts = Mockito.mock(TextToSpeech::class.java)
        set(f.a, "textToSpeech", tts); call(p, "destroyCleanup")
        val ttsOrder = Mockito.inOrder(tts); ttsOrder.verify(tts).stop(); ttsOrder.verify(tts).shutdown()
        assertNull(get(f.a, "textToSpeech"))
        assertNull(get(f.a, "audioManager"))
    }

    @Config(sdk = [28])
    @Test fun nativeDestroyOwnedAudioRequestHandlesAbsentManagerAndExactPresentManager() {
        val f = Fixture(); val p = f.native("DESTROY")
        val request = Mockito.mock(AudioFocusRequest::class.java)
        set(f.a, "asraTtsFocusRequest", request)
        call(p, "destroyCleanup"); assertNull(get(f.a, "asraTtsFocusRequest"))
        val manager = Mockito.mock(AudioManager::class.java)
        set(f.a, "audioManager", manager); set(f.a, "asraTtsFocusRequest", request)
        call(p, "destroyCleanup")
        Mockito.verify(manager, Mockito.times(1)).abandonAudioFocusRequest(request)
        assertNull(get(f.a, "asraTtsFocusRequest"))
    }

    @Config(sdk = [28])
    @Test fun cleanupThrowContinuesIndependentTeardownWithoutFabricatingCompletion() {
        val f = Fixture(); val p = f.native("DESTROY")
        val speech = Mockito.mock(SpeechRecognizer::class.java)
        val tts = Mockito.mock(TextToSpeech::class.java)
        val manager = Mockito.mock(AudioManager::class.java)
        val request = Mockito.mock(AudioFocusRequest::class.java)
        val failure = IllegalStateException("cancel")
        set(f.a, "speechRecognizer", speech); set(f.a, "textToSpeech", tts)
        set(f.a, "audioManager", manager); set(f.a, "asraTtsFocusRequest", request)
        Mockito.doThrow(failure).`when`(speech).cancel()
        assertSame(failure, expectFailure { call(p, "destroyCleanup") })
        val order = Mockito.inOrder(speech, tts, manager)
        order.verify(speech).cancel(); order.verify(speech).destroy()
        order.verify(tts).stop(); order.verify(manager).abandonAudioFocusRequest(request)
        order.verify(tts).shutdown(); order.verifyNoMoreInteractions()
        Mockito.verify(speech, Mockito.times(1)).cancel()
        Mockito.verify(speech, Mockito.times(1)).destroy()
        Mockito.verify(tts, Mockito.times(1)).stop()
        Mockito.verify(manager, Mockito.times(1)).abandonAudioFocusRequest(request)
        Mockito.verify(tts, Mockito.times(1)).shutdown()
        assertNull(get(f.a, "speechRecognizer")); assertNull(get(f.a, "textToSpeech"))
        assertNull(get(f.a, "asraTtsFocusRequest")); assertEquals(0, failure.suppressed.size)
    }

    @Test fun actualNativeCleanupFailuresStillReachD304ProtectedFrameworkAndEnd() {
        for (kind in listOf("STOP", "DESTROY")) {
            val f = Fixture(); f.success(); val e = Effects(f)
            val native = f.native(kind)
            val failure = IllegalStateException(kind)
            if (kind == "STOP") {
                val location = Mockito.mock(DeviceLocationController::class.java)
                set(f.a, "locationController", location)
                Mockito.doThrow(failure).`when`(location).stop()
                e.hook["locationStop"] = { call(native, "locationStop") }
            } else {
                val tts = Mockito.mock(TextToSpeech::class.java)
                set(f.a, "textToSpeech", tts)
                Mockito.doThrow(failure).`when`(tts).stop()
                e.hook["destroyCleanup"] = { call(native, "destroyCleanup") }
            }
            val result = f.run(kind, e)
            assertSame(failure, failures(result).first())
            assertEquals(1, e.count("framework")); assertEquals(1, e.count("end"))
            assertEquals(0, f.depth())
            if (kind == "STOP") assertEquals(1, e.count("background"))
        }
    }

    @Test fun noSdkBootstrapStartAndResumeUseActualNativeTransportAndActivateOnlyH() {
        val f = Fixture(); val scope = f.bootstrap()
        val start = Effects(f)
        val s = f.run("START", start, scope)
        assertEquals("GENUINELY_NON_APPLICABLE", name(get(s, "sdk")))
        assertEquals(0, start.count("foreground")); assertEquals(1, start.count("framework"))
        val resume = Effects(f)
        val result = f.run("RESUME", resume, scope)
        assertEquals("ACTIVATED", name(get(result, "disposition")))
        assertEquals("GENUINELY_NON_APPLICABLE", name(get(result, "sdk")))
        assertEquals("GENUINELY_NON_APPLICABLE", name(get(result, "map")))
        assertEquals(0, resume.count("active")); assertEquals(0, resume.count("mapResume"))
        assertEquals(1, resume.count("framework")); assertEquals(0, f.depth())
        assertNull(f.holder.currentLineage()); assertFalse(get(f.a, "sdkInitialized") as Boolean)
    }

    @Test fun exactHolderLineageSelectsOnlyMatchingSdkEffectThroughNativeTransport() {
        for ((kind, selected) in listOf("START" to "foreground", "RESUME" to "active",
            "PAUSE" to "resign", "STOP" to "background", "DESTROY" to "")) {
            val f = Fixture(); val l = f.success(); val e = Effects(f)
            val result = f.run(kind, e)
            for (n in listOf("foreground", "active", "resign", "background"))
                assertEquals(if (n == selected) 1 else 0, e.count(n))
            assertEquals(1, e.count("framework")); assertEquals(0, f.depth())
            assertSame(l, f.holder.currentLineage())
            if (kind == "RESUME") assertEquals("ACTIVATED", name(get(result, "disposition")))
            assertFalse(get(f.a, "sdkInitialized") as Boolean)
        }
    }

    @Test fun nativeTransportStageIdentityAndReentryCannotBypassD304StaleSuppression() {
        for (boundary in listOf("active", "parent", "childCount", "childAt", "mapComponent",
            "mapView", "mapResume", "framework")) {
            val f = Fixture(); f.attach(); val e = Effects(f); e.retained = true
            e.hook[boundary] = { f.run("PAUSE", Effects(f).also { it.retained = true }) }
            val result = f.run("RESUME", e)
            assertEquals("STALE", name(get(result, "disposition")))
            val order = listOf("framework", "active", "parent", "childCount", "childAt",
                "mapComponent", "mapView", "mapResume")
            val cut = order.indexOf(boundary)
            assertEquals(order.take(cut + 1), e.trace.filter { it in order })
            assertEquals(1, e.count("end")); assertEquals(0, f.depth())
            assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.h.inspect().state)
        }
    }

    @Test fun allFourNativeSdkSeamsSuppressOldNextWorkAfterNewerDestroy() {
        for ((kind, selected) in listOf("START" to "foreground", "RESUME" to "active",
            "PAUSE" to "resign", "STOP" to "background")) {
            val f = Fixture(); f.success(); val e = Effects(f)
            e.hook[selected] = { f.run("DESTROY", Effects(f)) }
            val result = f.run(kind, e)
            assertEquals("STALE", name(get(result, "disposition")))
            assertEquals(1, e.count(selected)); assertEquals(0, e.count("mapResume"))
            assertEquals(1, e.count("framework")); assertEquals(1, e.count("end"))
            assertEquals(0, f.depth())
            assertEquals(LegacyHostGeneration.State.INVALIDATED, f.h.inspect().state)
        }
    }

    @Test fun nativeDestroyHasNoReleaseAndFullD304TerminalPrecedesIndependentRelease() {
        val f = Fixture(); val scope = f.bootstrap(); val e = Effects(f)
        val native = f.native("DESTROY")
        e.hook["destroyCleanup"] = {
            call(native, "destroyCleanup")
            assertFalse(f.release()); assertTrue(f.owner.owns(get(f.wrapper!!, "lease") as LegacySdkNoVendorEntryProvenance.Lease))
        }
        e.hook["framework"] = { assertFalse(f.release()) }
        e.hook["end"] = { assertFalse(f.release()) }
        val result = f.run("DESTROY", e, scope)
        assertEquals("COMPLETED", name(get(result, "disposition")))
        assertEquals(0, f.depth()); assertNull(get(f.a, "genuineLifecycleTurnSlot"))
        assertTrue(f.release()); assertFalse(f.owner.isSpent())
        assertNull(get(f.a, "originalANoVendorEntryBootstrapLeaseSlot"))
    }
}
