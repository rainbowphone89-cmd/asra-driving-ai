package com.rainbowphone89.asra.action

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.rainbowphone89.asra.MainActivity
import com.rainbowphone89.asra.location.DeviceLocationController
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowActivity
import java.io.File
import java.io.FileDescriptor
import java.io.FileOutputStream
import java.io.PrintStream
import java.lang.ref.WeakReference
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy

/** Actual no-L overrides/cores/resources. Positive vendor routing is source/compiled evidence only. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class)
class AtomicOriginalAGroup1LiveCutoverIntegrationTest {
    /** External Android window mount only; no MainActivity/SDK/core method is shadowed. */
    @Implements(AppCompatActivity::class, looseSignatures = true)
    class WindowMount : ShadowActivity() {
        @Implementation
        fun setContentView(view: Any) { require(view is FrameLayout) }
    }
    private fun type(n: String) = Class.forName("com.rainbowphone89.asra.MainActivity$" + n)
    private fun field(x: Any, n: String) = x.javaClass.getDeclaredField(n).apply { isAccessible = true }
    private fun get(x: Any, n: String): Any? = field(x, n).get(x)
    private fun set(x: Any, n: String, v: Any?) { field(x, n).set(x, v) }
    private fun call(x: Any, n: String, vararg args: Any?): Any? = try {
        x.javaClass.declaredMethods.first { it.name == n && it.parameterCount == args.size }
            .apply { isAccessible = true }.invoke(x, *args)
    } catch (e: InvocationTargetException) { throw e.targetException }
    private fun event(n: String) = type("GenuineLifecycleEvent").enumConstants!!.first {
        (it as Enum<*>).name == n
    }
    private fun name(x: Any?) = (x as Enum<*>).name
    private fun thrown(body: () -> Unit): Throwable {
        try { body() } catch (e: Throwable) { return e }
        throw AssertionError("Expected failure")
    }
    private fun source(): String {
        val suffix = "app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt"
        val file = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .map { File(it, suffix) }.firstOrNull { it.isFile }
        return requireNotNull(file) { "Repository source required for reachability assertions" }.readText()
    }
    private fun body(s: String, declaration: String): String {
        val start = s.indexOf(declaration)
        check(start >= 0) { declaration }
        val next = Regex("\n    (?:private |override )fun ").find(s, start + declaration.length)
        return s.substring(start, next?.range?.first ?: s.length)
    }
    private fun count(s: String, literal: String) = s.windowed(literal.length).count { it == literal }

    private class Resources {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val speech = Mockito.mock(SpeechRecognizer::class.java)
        val tts = Mockito.mock(TextToSpeech::class.java)
        val manager = Mockito.mock(AudioManager::class.java)
        val focus = Mockito.mock(AudioFocusRequest::class.java)
        val trace = mutableListOf<String>()
        val faults = mutableMapOf<String, Throwable>()
        val hooks = mutableMapOf<String, () -> Unit>()
    }
    private fun resources(managerPresent: Boolean = true): Resources = Resources().also { r ->
        set(r.a, "speechRecognizer", r.speech); set(r.a, "textToSpeech", r.tts)
        set(r.a, "asraTtsFocusRequest", r.focus)
        if (managerPresent) set(r.a, "audioManager", r.manager)
        fun seam(n: String) {
            r.trace.add(n); r.hooks[n]?.invoke(); r.faults[n]?.let { throw it }
        }
        Mockito.doAnswer { seam("cancel"); null }.`when`(r.speech).cancel()
        Mockito.doAnswer { seam("destroy"); null }.`when`(r.speech).destroy()
        Mockito.doAnswer { seam("stop"); 0 }.`when`(r.tts).stop()
        Mockito.doAnswer { seam("abandon"); 1 }.`when`(r.manager).abandonAudioFocusRequest(r.focus)
        Mockito.doAnswer { seam("shutdown"); null }.`when`(r.tts).shutdown()
    }
    private val order get() = listOf("cancel", "destroy", "stop", "abandon", "shutdown")
    private fun cleanup(r: Resources) { call(r.a, "destroyOriginalAOwnedResources") }
    private fun cleared(r: Resources) {
        assertNull(get(r.a, "speechRecognizer")); assertNull(get(r.a, "textToSpeech"))
        assertNull(get(r.a, "asraTtsFocusRequest"))
    }

    @Test fun eachOrdinaryResourceFailureStillAttemptsEveryIndependentStepOnce() {
        for (seam in order) {
            val r = resources(); val failure = IllegalStateException(seam); r.faults[seam] = failure
            assertSame(failure, thrown { cleanup(r) }); assertEquals(order, r.trace)
            assertEquals(0, failure.suppressed.size); cleared(r)
        }
    }

    @Test fun cancelAndDestroyFailuresPreservePrimaryThenContinueTtsAndFocus() {
        val r = resources(); val first = IllegalStateException("cancel"); val later = IllegalStateException("destroy")
        r.faults["cancel"] = first; r.faults["destroy"] = later
        assertSame(first, thrown { cleanup(r) }); assertEquals(order, r.trace)
        assertArrayEquals(arrayOf(later), first.suppressed); cleared(r)
    }

    @Test fun allFiveFailuresKeepExactFirstAndExactSuppressedAttemptOrder() {
        val r = resources(); val failures = order.map { IllegalStateException(it) }
        order.zip(failures).forEach { (n, failure) -> r.faults[n] = failure }
        assertSame(failures[0], thrown { cleanup(r) }); assertEquals(order, r.trace)
        assertArrayEquals(failures.drop(1).toTypedArray(), failures[0].suppressed); cleared(r)
    }

    @Test fun repeatedThrowableIdentityNeverSelfSuppressesOrDuplicatesLaterFailure() {
        val r = resources(); val first = IllegalStateException("first"); val later = IllegalStateException("later")
        r.faults["cancel"] = first; r.faults["destroy"] = first
        r.faults["stop"] = later; r.faults["abandon"] = later; r.faults["shutdown"] = first
        assertSame(first, thrown { cleanup(r) }); assertArrayEquals(arrayOf(later), first.suppressed)
        assertEquals(order, r.trace); cleared(r)
    }

    @Test fun existingSuppressedHistoryIsRetainedAheadOfNewDistinctFailures() {
        val r = resources(); val first = IllegalStateException("first"); val prior = IllegalStateException("prior")
        val later = IllegalStateException("later"); first.addSuppressed(prior)
        r.faults["cancel"] = first; r.faults["destroy"] = prior; r.faults["shutdown"] = later
        assertSame(first, thrown { cleanup(r) }); assertArrayEquals(arrayOf(prior, later), first.suppressed)
        cleared(r)
    }

    @Test fun speechSuccessorSurvivesCancelAndDestroyReentryIncludingOrdinaryFailure() {
        for (seam in listOf("cancel", "destroy")) {
            val r = resources(); val successor = Mockito.mock(SpeechRecognizer::class.java)
            val failure = IllegalStateException(seam)
            r.hooks[seam] = { set(r.a, "speechRecognizer", successor) }; r.faults[seam] = failure
            assertSame(failure, thrown { cleanup(r) }); assertEquals(order, r.trace)
            assertSame(successor, get(r.a, "speechRecognizer")); Mockito.verifyNoInteractions(successor)
            assertNull(get(r.a, "textToSpeech")); assertNull(get(r.a, "asraTtsFocusRequest"))
        }
    }

    @Test fun ttsSuccessorSurvivesStopAndShutdownReentryIncludingOrdinaryFailure() {
        for (seam in listOf("stop", "shutdown")) {
            val r = resources(); val successor = Mockito.mock(TextToSpeech::class.java)
            r.hooks[seam] = { set(r.a, "textToSpeech", successor) }
            val failure = IllegalStateException(seam); r.faults[seam] = failure
            assertSame(failure, thrown { cleanup(r) }); assertEquals(order, r.trace)
            assertSame(successor, get(r.a, "textToSpeech")); Mockito.verifyNoInteractions(successor)
        }
    }

    @Test fun focusSuccessorSurvivesBeforeClearAndDuringThrowingCapturedAbandon() {
        for (seam in listOf("cancel", "stop", "abandon")) {
            val r = resources(); val successor = Mockito.mock(AudioFocusRequest::class.java)
            r.hooks[seam] = { set(r.a, "asraTtsFocusRequest", successor) }
            val failure = IllegalStateException("abandon"); r.faults["abandon"] = failure
            assertSame(failure, thrown { cleanup(r) }); assertEquals(order, r.trace)
            assertSame(successor, get(r.a, "asraTtsFocusRequest"))
            Mockito.verify(r.manager, Mockito.times(1)).abandonAudioFocusRequest(r.focus)
            Mockito.verify(r.manager, Mockito.never()).abandonAudioFocusRequest(successor)
        }
    }

    @Test fun captureAllBeforeFirstEffectNeverRetargetsTtsFocusOrManager() {
        val r = resources(); val t2 = Mockito.mock(TextToSpeech::class.java)
        val f2 = Mockito.mock(AudioFocusRequest::class.java); val m2 = Mockito.mock(AudioManager::class.java)
        r.hooks["cancel"] = { set(r.a, "textToSpeech", t2); set(r.a, "asraTtsFocusRequest", f2); set(r.a, "audioManager", m2) }
        cleanup(r); assertEquals(order, r.trace)
        assertSame(t2, get(r.a, "textToSpeech")); assertSame(f2, get(r.a, "asraTtsFocusRequest"))
        assertSame(m2, get(r.a, "audioManager")); Mockito.verifyNoInteractions(t2, f2, m2)
    }

    @Test fun missingManagerSkipsPhysicalAbandonButClearsExactFocusAfterOtherFailures() {
        val r = resources(managerPresent = false); val failure = IllegalStateException("stop")
        r.faults["stop"] = failure
        assertSame(failure, thrown { cleanup(r) })
        assertEquals(listOf("cancel", "destroy", "stop", "shutdown"), r.trace)
        assertNull(get(r.a, "audioManager")); Mockito.verifyNoInteractions(r.manager); cleared(r)
    }

    @Test fun allAbsentAndNormalResourcesHaveNoNewResourceOrSuccessReceipt() {
        val absent = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        assertNull(call(absent, "destroyOriginalAOwnedResources"))
        for (n in listOf("speechRecognizer", "textToSpeech", "asraTtsFocusRequest", "audioManager")) assertNull(get(absent, n))
        val r = resources(); assertNull(call(r.a, "destroyOriginalAOwnedResources")); assertEquals(order, r.trace); cleared(r)
        assertFalse(get(r.a, "sdkInitialized") as Boolean); assertNull(get(r.a, "originalAViewOwnerBundleSlot"))
    }

    private class InjectedVmError : VirtualMachineError("injected boundary only")
    @Test fun fatalAtEveryResourceSeamEscapesImmediatelyWithoutLaterAttemptGuarantee() {
        for (seam in order) for (fatal in listOf<Throwable>(InjectedVmError(), ThreadDeath())) {
            val r = resources(); r.faults[seam] = fatal
            assertSame(fatal, thrown { cleanup(r) }); assertEquals(order.take(order.indexOf(seam) + 1), r.trace)
            if (seam in listOf("cancel", "destroy")) assertSame(r.speech, get(r.a, "speechRecognizer"))
            if (seam != "shutdown") assertSame(r.tts, get(r.a, "textToSpeech"))
            assertEquals(0, fatal.suppressed.size)
        }
    }

    private inner class Model(
        val context: LegacyGuidanceProcessContext = LegacyGuidanceProcessContext.isolatedForTest(),
        val owner: LegacySdkNoVendorEntryProvenance = LegacySdkNoVendorEntryProvenance(),
    ) {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("D316-C1")
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(o)
        val canvas = FrameLayout(RuntimeEnvironment.getApplication())
        val bundle: Any
        val trace = mutableListOf<String>()
        var wrapper: Any? = null
        var scope: Any? = null
        val custody get() = get(bundle, "custody") as LegacyActivityHostCustody
        init {
            set(a, "activeGuidanceObservation", o); set(a, "activeGuidanceCallbackBridge", bridge)
            set(a, "canvasHost", canvas)
            Mockito.doReturn(PackageManager.PERMISSION_DENIED).`when`(a).checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
            bundle = requireNotNull(call(a, "publishDormantOriginalAViewOwner", context, a, o))
        }
        fun lease() {
            wrapper = requireNotNull(call(a, "issueDormantOriginalANoVendorEntryBootstrap", context, owner, bundle))
            scope = requireNotNull(call(a, "scopeDormantOriginalANoVendorEntryBootstrap", context, owner, bundle, wrapper))
        }
        fun spendAfterNoSdkResume() {
            lease()
            assertEquals("ACTIVATED", name(get(run("RESUME"), "disposition")))
            assertTrue(call(a, "spendDormantOriginalANoVendorEntryBootstrap", context, owner, bundle, wrapper) as Boolean)
            assertTrue(owner.isSpent()); assertNull(get(a, "originalANoVendorEntryBootstrapLeaseSlot"))
            trace.clear()
        }
        fun run(kind: String, selected: Any = bundle, hook: ((String) -> Unit)? = null): Any {
            val e = event(kind)
            val effects = Proxy.newProxyInstance(type("NativeGenuineLifecycleEffects").classLoader,
                arrayOf(type("NativeGenuineLifecycleEffects"))) { self, method, args ->
                when (method.name) {
                    "toString" -> "External D316-C1 effects"
                    "hashCode" -> System.identityHashCode(self)
                    "equals" -> self === args?.singleOrNull()
                    else -> {
                        trace.add(method.name); hook?.invoke(method.name)
                        when (method.name) {
                            "begin" -> { bridge.beginExternalEvent(args!![0] as String); null }
                            "end" -> { bridge.endExternalEvent(); null }
                            "framework", "foreground", "active", "resign", "background" -> null
                            "childCount" -> canvas.childCount
                            "destroyCleanup" -> { call(a, "destroyOriginalAOwnedResources"); null }
                            "locationStop" -> { call(a, "stopOriginalAOwnedLocation"); null }
                            else -> throw AssertionError("Unexpected physical map effect ${method.name}")
                        }
                    }
                }
            }
            val port = type("NativeGenuineLifecycleEffectPort").declaredConstructors.single()
                .apply { isAccessible = true }.newInstance(e, effects)
            return requireNotNull(call(a, "forwardDormantOriginalAGenuineLifecycle", selected, e, scope, port))
        }
        fun complement(kind: String, result: Any) { call(a, "completeOriginalAOwnerResourceEffect", event(kind), result) }
        fun release() = call(a, "releaseDormantOriginalANoVendorEntryBootstrapAfterPermanentLoss", context, owner, bundle, wrapper) as Boolean
        fun balanced() {
            assertEquals(0, get(o, "liveEventProcessingDepth")); assertNull(get(a, "genuineLifecycleTurnSlot"))
        }
    }

    @Test fun enteredFailedCleanupIsOneD304EffectAndComplementDoesNotRetry() {
        val m = Model(); m.lease(); val r = resources()
        for (n in listOf("speechRecognizer", "textToSpeech", "audioManager", "asraTtsFocusRequest")) set(m.a, n, get(r.a, n))
        val failures = order.map { IllegalStateException(it) }; order.zip(failures).forEach { (n, f) -> r.faults[n] = f }
        val result = m.run("DESTROY") { seam -> if (seam in listOf("destroyCleanup", "framework", "end")) assertFalse(m.release()) }
        assertEquals("ENTERED_FAILED", name(get(result, "disposition")))
        @Suppress("UNCHECKED_CAST") val recorded = get(result, "failures") as List<Throwable>
        assertSame(failures[0], recorded.single()); assertArrayEquals(failures.drop(1).toTypedArray(), recorded.single().suppressed)
        m.complement("DESTROY", result); assertEquals(order, r.trace)
        assertEquals(1, m.trace.count { it == "destroyCleanup" }); assertEquals(1, m.trace.count { it == "framework" })
        assertEquals(1, m.trace.count { it == "end" }); m.balanced(); assertTrue(m.release())
        assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, m.owner.inspect())
    }

    @Test fun missingLabelAfterNotAcceptedRunsOnlyResourceComplementWithoutSecondFramework() {
        for (kind in listOf("STOP", "DESTROY")) {
            val m = Model(); val foreign = Model()
            val speech = Mockito.mock(SpeechRecognizer::class.java); val location = Mockito.mock(DeviceLocationController::class.java)
            set(m.a, "speechRecognizer", speech); set(m.a, "locationController", location)
            val failure = IllegalStateException(kind)
            if (kind == "STOP") Mockito.doThrow(failure).`when`(location).stop()
            else Mockito.doThrow(failure).`when`(speech).cancel()
            val result = m.run(kind, foreign.bundle)
            assertEquals("NOT_ACCEPTED", name(get(result, "disposition")))
            assertEquals(listOf("framework"), m.trace)
            m.complement(kind, result); assertEquals(listOf("framework"), m.trace)
            if (kind == "STOP") Mockito.verify(location, Mockito.times(1)).stop()
            else { Mockito.verify(speech, Mockito.times(1)).cancel(); Mockito.verify(speech, Mockito.times(1)).destroy(); assertNull(get(m.a, "speechRecognizer")) }
            assertNull(get(m.a, "originalANoVendorEntryBootstrapLeaseSlot")); m.balanced()
        }
    }

    @Test fun enteredFailedLocationDoesNotRetryAndCurrentLineageBUsesOnlyMatchingExternalSdkEffect() {
        val m = Model(); m.spendAfterNoSdkResume()
        val lineage = requireNotNull(m.context.lineageHolder.completeSuccess(requireNotNull(m.context.lineageHolder.admitInit())))
        val location = Mockito.mock(DeviceLocationController::class.java); set(m.a, "locationController", location)
        val failure = IllegalStateException("stop"); Mockito.doThrow(failure).`when`(location).stop()
        val result = m.run("STOP"); m.complement("STOP", result)
        Mockito.verify(location, Mockito.times(1)).stop(); assertEquals(1, m.trace.count { it == "background" })
        m.balanced(); assertSame(lineage, m.context.lineageHolder.currentLineage())
        val b = Model(m.context, m.owner); val resume = b.run("RESUME")
        assertEquals("ACTIVATED", name(get(resume, "disposition"))); assertEquals(1, b.trace.count { it == "active" })
        assertNull(b.wrapper); b.balanced(); assertFalse(get(b.a, "sdkInitialized") as Boolean)
    }

    @Test fun pendingNoLineageBHasNoBootstrapAndCannotActivateOrEnterVendor() {
        val a = Model(); a.spendAfterNoSdkResume()
        assertNotNull(a.context.lineageHolder.admitInit())
        val b = Model(a.context, a.owner); val result = b.run("RESUME")
        assertNotEquals("ACTIVATED", name(get(result, "disposition")))
        assertFalse(b.trace.any { it in listOf("active", "foreground", "resign", "background") })
        assertNull(b.wrapper); assertEquals("PRECHECK_REFUSED", name(call(b.a, "initializeDormantOriginalACanonicalSdk", b.context, b.bundle)))
        b.balanced(); assertTrue(a.owner.isSpent())
        assertNull(get(a.a, "originalANoVendorEntryBootstrapLeaseSlot"))
    }

    @Test fun foreignBusyLeaseAndMissingCanvasRefuseWithoutReplacementOrFalseAbsence() {
        val a = Model(); a.lease(); val b = Model(a.context, a.owner)
        assertNull(call(b.a, "issueDormantOriginalANoVendorEntryBootstrap", b.context, b.owner, b.bundle))
        val bResult = b.run("RESUME"); assertNotEquals("ACTIVATED", name(get(bResult, "disposition")))
        assertNull(get(b.a, "originalANoVendorEntryBootstrapLeaseSlot")); b.balanced()
        set(a.a, "canvasHost", null)
        val partial = a.run("RESUME"); assertNotEquals("ACTIVATED", name(get(partial, "disposition")))
        assertSame(a.wrapper, get(a.a, "originalANoVendorEntryBootstrapLeaseSlot"))
        assertTrue(a.owner.owns(get(requireNotNull(a.wrapper), "lease") as LegacySdkNoVendorEntryProvenance.Lease))
        assertNull(a.context.lineageHolder.currentLineage()); a.balanced()
    }

    @Test fun fatalD304CleanupHasNoNormalReceiptAndNoOuterComplementOrRelease() {
        val m = Model(); m.lease(); val speech = Mockito.mock(SpeechRecognizer::class.java)
        set(m.a, "speechRecognizer", speech); val fatal = InjectedVmError()
        Mockito.doThrow(fatal).`when`(speech).cancel()
        assertSame(fatal, thrown { m.run("DESTROY") })
        Mockito.verify(speech, Mockito.times(1)).cancel(); Mockito.verify(speech, Mockito.never()).destroy()
        assertEquals(1, m.trace.count { it == "destroyCleanup" }); assertEquals(1, m.trace.count { it == "framework" })
        assertEquals(1, m.trace.count { it == "end" }); m.balanced()
        assertSame(m.wrapper, get(m.a, "originalANoVendorEntryBootstrapLeaseSlot"))
        assertTrue(m.owner.owns(get(requireNotNull(m.wrapper), "lease") as LegacySdkNoVendorEntryProvenance.Lease))
        // Source tail checks separately prove actual override has no finally release/complement.
    }

    @Test fun shellCreatesEmptyCanvasWithSiblingStatusAndFailClosedNavigationButtons() {
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        val a = controller.get()
        // Shell only: no onCreate, publication, production lease, TTS or native SDK entry.
        val root = call(a, "createDrivingShell") as FrameLayout
        val canvas = get(a, "canvasHost") as FrameLayout
        assertEquals(0, canvas.childCount); assertSame(root, canvas.parent)
        val status = get(a, "statusView") as TextView
        assertNotSame(canvas, status.parent); assertSame(root, (status.parent as android.view.View).parent)
        for (n in listOf("guideButton", "searchButton", "waypointButton", "routeOptionButton")) assertFalse((get(a, n) as Button).isEnabled)
        assertFalse(get(a, "sdkInitialized") as Boolean); assertNull(get(a, "originalAViewOwnerBundleSlot"))
    }

    @Test fun actualStartupAndUnspentGenuineCyclesActivateOnlyHostThenLawfullyReleaseProductionLease() {
        val app = RuntimeEnvironment.getApplication() as Application
        val ownerSlot = MainActivity::class.java.getDeclaredField("noVendorEntryProcessProvenance\$delegate").apply { isAccessible = true }
        val owner = (ownerSlot.get(null) as Lazy<*>).value as LegacySdkNoVendorEntryProvenance
        for (initiallyGranted in listOf(false, true)) {
            assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, owner.inspect())
            val appShadow = shadowOf(app)
            if (initiallyGranted) appShadow.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
            else appShadow.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
            val controller = Robolectric.buildActivity(MainActivity::class.java)
            val a = controller.get()
            // This unit project has no merged AppCompat drawable fixture. Substitute only
            // its external UI delegate; actual Activity/framework/source callbacks still run.
            val uiDelegate = Mockito.mock(AppCompatDelegate::class.java)
            AppCompatActivity::class.java.getDeclaredField("mDelegate").apply { isAccessible = true }
                .set(a, uiDelegate)
            a.setTheme(android.R.style.Theme_Material_Light_NoActionBar)
            var created = false; var started = false; var resumed = false
            var primary: Throwable? = null
            try {
                created = true; controller.create()
                val bundle = requireNotNull(get(a, "originalAViewOwnerBundleSlot"))
                val wrapper = requireNotNull(get(a, "originalANoVendorEntryBootstrapLeaseSlot"))
                val context = get(bundle, "context") as LegacyGuidanceProcessContext
                assertSame(LegacyGuidanceProcessContext.dormantProduction(), context)
                assertSame(a, (get(bundle, "activity") as WeakReference<*>).get())
                assertSame(owner, get(wrapper, "owner")); assertSame(bundle, get(wrapper, "bundle"))
                assertTrue(owner.owns(get(wrapper, "lease") as LegacySdkNoVendorEntryProvenance.Lease))
                assertNull(context.lineageHolder.currentLineage())
                assertEquals(LegacySdkLineageHolder.RequestPhase.NONE, context.lineageHolder.inspect().requestPhase)
                val f = get(bundle, "custody") as LegacyActivityHostCustody
                assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.generation.inspect().state)
                val canvas = get(a, "canvasHost") as FrameLayout; assertEquals(0, canvas.childCount)
                val location = Mockito.mock(DeviceLocationController::class.java)
                set(a, "locationController", location)
                appShadow.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
                a.onRequestPermissionsResult(1001, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), intArrayOf(PackageManager.PERMISSION_GRANTED))
                Mockito.verifyNoInteractions(location)
                assertNull(get(a, "currentLocationActionSlot")) // Unrequested permission callback cannot create an action.
                call(a, "ensurePermissionAndLocate")
                Mockito.verifyNoInteractions(location)
                assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.generation.inspect().state)
                assertSame(wrapper, get(a, "originalANoVendorEntryBootstrapLeaseSlot"))
                assertEquals(LegacySdkLineageHolder.RequestPhase.NONE, context.lineageHolder.inspect().requestPhase)
                // Pre-granted onCreate is tested; revoke before resume so native init remains denied.
                appShadow.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
                repeat(2) {
                    controller.start(); started = true
                    assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.generation.inspect().state)
                    controller.resume(); resumed = true
                    val o = get(a, "activeGuidanceObservation") as ActiveGuidanceObservationState
                    assertEquals(LegacyHostGeneration.State.ATTACHED_ACTIVE, f.generation.inspect().state)
                    assertEquals(LegacyHostGeneration.Effect.CURRENT, context.hostOwner.effectAtDelivery(f.generation, null, null, a, o))
                    assertEquals(0, get(o, "liveEventProcessingDepth")); assertNull(get(a, "genuineLifecycleTurnSlot"))
                    assertSame(wrapper, get(a, "originalANoVendorEntryBootstrapLeaseSlot"))
                    assertFalse(owner.isSpent()); assertNull(context.lineageHolder.currentLineage())
                    assertEquals(LegacySdkLineageHolder.RequestPhase.NONE, context.lineageHolder.inspect().requestPhase)
                    assertEquals(0, canvas.childCount); assertNull(get(a, "naviView")); assertFalse(get(a, "sdkInitialized") as Boolean)
                    controller.pause(); resumed = false; controller.stop(); started = false
                }
            } catch (failure: Throwable) {
                primary = failure
                failure.printStackTrace(PrintStream(FileOutputStream(FileDescriptor.err), true))
                throw failure
            } finally {
                try {
                    if (created) {
                        if (resumed) controller.pause()
                        if (started) controller.stop()
                        // A partial performCreate can prevent controller.destroy from dispatching.
                        // The actual source callback owns resource/finally/release even in that case.
                        call(a, "onDestroy")
                    }
                } catch (terminal: Throwable) {
                    val first = primary
                    if (first == null) throw terminal
                    if (terminal !== first) first.addSuppressed(terminal)
                }
            }
            assertNull(get(a, "originalANoVendorEntryBootstrapLeaseSlot"))
            assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, owner.inspect())
        }
    }

    @Test fun locateBeforeCurrentUsesCanonicalRefusalAndIndependentLocation() {
        val m = Model(); val location = Mockito.mock(DeviceLocationController::class.java)
        set(m.a, "locationController", location); set(m.a, "statusView", TextView(RuntimeEnvironment.getApplication()))
        set(m.a, "locationView", TextView(RuntimeEnvironment.getApplication()))
        Mockito.doReturn(PackageManager.PERMISSION_GRANTED).`when`(m.a).checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        Mockito.doReturn(PackageManager.PERMISSION_GRANTED).`when`(m.a).checkSelfPermission(Manifest.permission.RECORD_AUDIO)
        call(m.a, "ensurePermissionAndLocate")
        Mockito.verifyNoInteractions(location)
        // Actual native entry refuses before permission/key preparation while H inactive.
        assertEquals("PRECHECK_REFUSED", name(call(m.a, "initializeDormantOriginalACanonicalSdk", m.context, m.bundle)))
        assertFalse(get(m.a, "sdkInitialized") as Boolean); assertEquals(0, m.canvas.childCount)
        assertEquals(LegacySdkLineageHolder.RequestPhase.NONE, m.context.lineageHolder.inspect().requestPhase)
    }

    @Test fun compiledRawFamiliesAbsentAndCanonicalRoutesAreTheOnlyProductEdges() {
        val s = source()
        for (n in listOf("initializeKakaoNavigationSdk", "attachNavigationViewSafely", "showCanvasPlaceholder")) {
            assertFalse(s.contains(n)); assertFalse(MainActivity::class.java.declaredMethods.any { it.name == n })
        }
        assertFalse(s.contains("sdkInitialized = true")); assertEquals(1, count(s, "KNSDK.initializeWithAppKey("))
        for (n in listOf("handleWillEnterForeground", "handleDidBecomeActive", "handleWillResignActive", "handleDidEnterBackground"))
            assertEquals(1, count(s, "KNSDK.$n("))
        assertEquals(1, count(s, "KNNaviView(")); assertEquals(3, count(s, "installDormantPhysicalView("))
        val installer = "installDormantPhysicalView"
        val entry = "runDormantOriginalAGroup3PostResume"
        assertEquals(3, count(s, installer))
        assertEquals(1, Regex("(?m)^    private fun " + installer + "\\(").findAll(s).count())
        val installMethod = MainActivity::class.java.declaredMethods.single { it.name == installer }
        assertTrue(java.lang.reflect.Modifier.isPrivate(installMethod.modifiers))
        assertFalse(java.lang.reflect.Modifier.isStatic(installMethod.modifiers))
        assertEquals(7, installMethod.parameterCount)
        assertEquals(1, Regex("(?m)^    private fun " + entry + "\\(").findAll(s).count())
        val entryMethod = MainActivity::class.java.declaredMethods.single { it.name == entry }
        assertTrue(java.lang.reflect.Modifier.isPrivate(entryMethod.modifiers))
        assertFalse(java.lang.reflect.Modifier.isStatic(entryMethod.modifiers))
        assertTrue(entryMethod.parameterCount >= 2)
        assertEquals(2, count(s, entry)); assertEquals(2, count(s, entry + "("))
        val resumeBody = body(s, "override fun onResume()")
        assertEquals(1, count(resumeBody, entry)); assertEquals(1, count(resumeBody, entry + "("))
        assertFalse(resumeBody.contains(installer))
        assertTrue(resumeBody.contains("val selection = selectDormantGroup3Resume(bundle)"))
        assertTrue(resumeBody.contains("val result = forwardDormantOriginalAGenuineLifecycle(bundle, GenuineLifecycleEvent.RESUME, bootstrap, port)"))
        assertTrue(Regex("if \\(selection != null\\) \\{\\s*" + entry +
            "\\(\\s*selection, result, NativeGroup3MapEffects\\(\\), \\{ NativeDormantPhysicalViewTransport\\(\\) \\},\\s*\\)").containsMatchIn(resumeBody))
        val withoutResume = s.replace(resumeBody, "")
        assertEquals(1, count(withoutResume, entry)); assertEquals(1, count(withoutResume, entry + "("))
        assertTrue(withoutResume.contains("private fun " + entry + "("))
        val entryBody = body(s, "private fun " + entry + "(")
        assertEquals(1, count(entryBody, installer + "("))
        assertEquals(1, count(entryBody, installer))
        assertFalse(entryBody.contains("fun " + installer))
        assertTrue(entryBody.contains("val attached = " + installer + "("))
        assertFalse(entryBody.contains("forwardDormantOriginalAGenuineLifecycle("))
        val remainder = s.replace(entryBody, "")
        val actionBody = body(s, "private fun finishCurrentLocationMapBootstrap(")
        assertEquals(1, count(actionBody, installer + "("))
        assertFalse(actionBody.contains("forwardDormantOriginalAGenuineLifecycle("))
        assertFalse(actionBody.contains(entry))
        val closedRemainder = remainder.replace(actionBody, "")
        assertEquals(1, count(closedRemainder, installer)); assertEquals(1, count(closedRemainder, installer + "("))
        assertTrue(closedRemainder.contains("private fun " + installer + "("))
        for (root in listOf("onCreate", "onStart", "onResume", "onPause", "onStop", "onDestroy",
            "ensurePermissionAndLocate", "onRequestPermissionsResult", "initializeDormantOriginalACanonicalSdk")) {
            val declaration = if (root.startsWith("on")) "override fun " else "private fun "
            val rootBody = body(s, declaration + root + "(")
            assertFalse(rootBody.contains(installer))
            if (root == "onResume") assertEquals(1, count(rootBody, entry + "("))
            else assertFalse(rootBody.contains(entry))
        }
        val suffix = "app/android/app/src/main"
        val main = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .map { File(it, suffix) }.first { it.isDirectory }
        for (file in main.walkTopDown().filter { it.isFile && it.extension in listOf("kt", "java", "xml") }) {
            if (file.name != "MainActivity.kt") {
                val other = file.readText()
                assertFalse(file.path, other.contains(installer)); assertFalse(file.path, other.contains(entry))
            }
        }
        assertEquals(1, count(s, "showDormantOriginalAPlaceholder("))
        for ((method, kind) in listOf("onStart" to "START", "onResume" to "RESUME", "onPause" to "PAUSE", "onStop" to "STOP", "onDestroy" to "DESTROY")) {
            val b = body(s, "override fun $method()")
            assertEquals(1, count(b, "val bundle = originalAViewOwnerBundleSlot"))
            assertEquals(1, count(b, "val wrapper = originalANoVendorEntryBootstrapLeaseSlot"))
            assertEquals(1, count(b, "createDormantNativeGenuineLifecyclePort(GenuineLifecycleEvent.$kind)"))
            assertEquals(1, count(b, "forwardDormantOriginalAGenuineLifecycle(bundle, GenuineLifecycleEvent.$kind, bootstrap, port)"))
            for (forbidden in listOf("sdkInitialized", "KNSDK.", "naviView", "beginExternalEvent", "onLifecycleDiscontinuity", "super.$method")) assertFalse(b.contains(forbidden))
        }
        assertEquals(3, count(s, "initializeDormantOriginalACanonicalSdk(")) // declaration, genuine-resume tail, scoped action
    }

    @Test fun postSuperPublicationIssuanceAdjacencyAndResumeDestroyTailsAreStructurallyExact() {
        val s = source(); val create = body(s, "override fun onCreate(savedInstanceState: Bundle?)")
        val superAt = create.indexOf("super.onCreate(savedInstanceState)")
        val xAt = create.indexOf("LegacyGuidanceProcessContext.dormantProduction()")
        val publishAt = create.indexOf("publishDormantOriginalAViewOwner(context, this, activeGuidanceObservation)")
        val issueAt = create.indexOf("issueDormantOriginalANoVendorEntryBootstrap(context, noVendorEntryProcessProvenance, bundle)")
        assertTrue(superAt < xAt && xAt < publishAt && publishAt < issueAt)
        val gap = create.substring(publishAt + "publishDormantOriginalAViewOwner(context, this, activeGuidanceObservation)".length, issueAt)
        assertTrue(gap.matches(Regex("\\s*if \\(bundle != null\\) \\{\\s*try \\{\\s*")))
        assertTrue(issueAt < create.indexOf("Log.i")); assertTrue(issueAt < create.indexOf("DeviceLocationController("))
        assertFalse(create.contains("initializeDormantOriginalACanonicalSdk"))
        val resume = body(s, "override fun onResume()")
        assertTrue(resume.indexOf("forwardDormantOriginalAGenuineLifecycle(") < resume.indexOf("result.disposition == GenuineLifecycleDisposition.ACTIVATED"))
        assertTrue(resume.indexOf("GenuineLifecycleDisposition.ACTIVATED") < resume.indexOf("initializeDormantOriginalACanonicalSdk(bundle.context, bundle)"))
        val destroy = body(s, "override fun onDestroy()")
        assertTrue(destroy.indexOf("val wrapper =") < destroy.indexOf("forwardDormantOriginalAGenuineLifecycle("))
        assertTrue(destroy.indexOf("forwardDormantOriginalAGenuineLifecycle(") < destroy.indexOf("completeOriginalAOwnerResourceEffect("))
        assertTrue(destroy.indexOf("completeOriginalAOwnerResourceEffect(") < destroy.indexOf("releaseDormantOriginalANoVendorEntryBootstrapAfterPermanentLoss("))
        assertEquals(1, count(destroy, "originalANoVendorEntryBootstrapLeaseSlot")); assertFalse(destroy.contains("finally"))
        val fallback = body(s, "private fun invokeOriginalAFrameworkResourceFallback(")
        assertEquals(1, count(fallback, "invokeDormantOriginalFrameworkLifecycle(event)")); assertTrue(fallback.contains("finally"))
        assertFalse(fallback.contains("releaseDormant")); assertFalse(fallback.contains("KNSDK"))
    }

    @Test fun grantedPermissionRouteHasNoAuthClaimAndMicrophoneBranchRemainsSeparate() {
        val s = source(); val permission = body(s, "override fun onRequestPermissionsResult(")
        val location = permission.substringBefore("if (requestCode == MICROPHONE_PERMISSION_REQUEST)")
        assertTrue(location.contains("locationAction?.permissionCode == requestCode")); assertFalse(location.contains("인증 중"))
        assertTrue(location.contains("currentLocationBootstrap.matches(locationAction.generation)"))
        assertTrue(location.contains("resumeCurrentLocationPermission()"))
        assertFalse(location.contains("initializeDormantOriginalACanonicalSdk("))
        assertFalse(location.contains("requestCurrentLocation("))
        assertFalse(location.contains("sdkInitialized")); assertFalse(location.contains("canvasHost"))
        val complement = body(s, "private fun completeOriginalAOwnerResourceEffect(")
        assertTrue(complement.contains("\"destroyCleanup\" !in result.enteredEffects"))
        assertTrue(complement.contains("\"locationStop\" !in result.enteredEffects"))
        assertFalse(complement.contains("framework")); assertFalse(complement.contains("releaseDormant"))
    }
}
