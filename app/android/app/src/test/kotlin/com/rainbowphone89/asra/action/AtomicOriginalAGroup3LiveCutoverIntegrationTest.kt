package com.rainbowphone89.asra.action

import android.Manifest
import android.app.Application
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.kakaomobility.knsdk.ui.view.KNNaviView
import com.rainbowphone89.asra.MainActivity
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.lang.ref.WeakReference
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Modifier

/** Actual callback/source bridge. No positive native SDK/map/view execution. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class)
class AtomicOriginalAGroup3LiveCutoverIntegrationTest {
    private fun type(n: String) = Class.forName("com.rainbowphone89.asra.MainActivity$" + n)
    private fun get(x: Any, n: String): Any? = x.javaClass.getDeclaredField(n).apply { isAccessible = true }.get(x)
    private fun set(x: Any, n: String, v: Any?) = x.javaClass.getDeclaredField(n).apply { isAccessible = true }.set(x, v)
    private fun call(x: Any, n: String, vararg args: Any?): Any? = try {
        x.javaClass.declaredMethods.single { it.name == n && it.parameterCount == args.size }
            .apply { isAccessible = true }.invoke(x, *args)
    } catch (e: InvocationTargetException) { throw e.targetException }
    private fun make(n: String, vararg args: Any?): Any = type(n).declaredConstructors
        .single { it.parameterCount == args.size }.apply { isAccessible = true }.newInstance(*args)
    private fun source(): String {
        val suffix = "app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt"
        return generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .map { File(it, suffix) }.first { it.isFile }.readText().replace("\r\n", "\n")
    }
    private fun body(s: String, declaration: String): String {
        val start = s.indexOf(declaration); check(start >= 0) { declaration }
        val next = Regex("\n    (?:private |override )fun ").find(s, start + declaration.length)
        return s.substring(start, next?.range?.first ?: s.length)
    }
    private fun count(s: String, n: String) = s.windowed(n.length).count { it == n }
    private val events = listOf("Start", "Resume", "Pause", "Stop", "Destroy")
    private val entry = "runDormantOriginalAGroup3PostResume"
    private val installer = "installDormantPhysicalView"

    @Test fun allFiveEntriesLoseBeforeWrapperBootstrapPortAndEveryFallbackGap() { // T01–06,T18
        val s = source()
        for (event in events) {
            val kind = event.uppercase(); val b = body(s, "override fun on$event()")
            val prefix = "val bundle = originalAViewOwnerBundleSlot\n" +
                "        if (bundle == null) {\n" +
                "            invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.$kind)\n" +
                "            return\n        }\n" +
                "        loseDormantGroup3GenuineEntry(bundle)\n" +
                "        val wrapper = originalANoVendorEntryBootstrapLeaseSlot\n" +
                "        val bootstrap = existingOriginalABootstrapScope(bundle, wrapper)\n" +
                "        val port = try {\n" +
                "            createDormantNativeGenuineLifecyclePort(GenuineLifecycleEvent.$kind)"
            assertTrue(event, b.contains(prefix))
            assertTrue(event, b.indexOf("loseCurrentLocationAction(") < b.indexOf("val bundle ="))
            for (literal in listOf("val bundle = originalAViewOwnerBundleSlot", "loseDormantGroup3GenuineEntry(bundle)",
                "val wrapper = originalANoVendorEntryBootstrapLeaseSlot", "existingOriginalABootstrapScope(bundle, wrapper)",
                "createDormantNativeGenuineLifecyclePort(GenuineLifecycleEvent.$kind)",
                "forwardDormantOriginalAGenuineLifecycle(bundle, GenuineLifecycleEvent.$kind, bootstrap, port)"))
                assertEquals(event + literal, 1, count(b, literal))
            val catch = b.substringAfter("} catch (failure: Throwable) {").substringBefore("\n        }")
            assertTrue(catch.contains("if (failure is VirtualMachineError || failure is ThreadDeath) throw failure"))
            assertTrue(catch.contains("invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.$kind)\n            return"))
            assertFalse(catch.contains(entry)); assertFalse(catch.contains("selectDormantGroup3Resume"))
            assertFalse(catch.contains("initializeDormantOriginalACanonicalSdk"))
            assertFalse(b.contains("if (loseDormant")); assertFalse(b.contains("if (!loseDormant"))
        }
        assertEquals(6, count(s, "loseDormantGroup3GenuineEntry("))
    }

    @Test fun resumeUsesFullReturnAndExactAdjacentSelectionD304D319ThenPermissionFirstProductTail() { // T07–10,T15–17
        val s = source()
        val b = body(s, "override fun onResume()")
        val sequence = "val selection = selectDormantGroup3Resume(bundle)\n" +
            "        val result = forwardDormantOriginalAGenuineLifecycle(bundle, GenuineLifecycleEvent.RESUME, bootstrap, port)\n" +
            "        if (selection != null) {\n" +
            "            runDormantOriginalAGroup3PostResume(\n" +
            "                selection, result, NativeGroup3MapEffects(), { NativeDormantPhysicalViewTransport() },\n" +
            "            )\n        }\n" +
            "        if (result.disposition == GenuineLifecycleDisposition.ACTIVATED && foregroundVoice == null) {\n" +
            "            initializeDormantOriginalACanonicalSdk(bundle.context, bundle)\n        }\n" +
            "        currentLocationResumed = result.disposition == GenuineLifecycleDisposition.ACTIVATED\n" +
            "        resumeCurrentLocationPermission()\n        resumeHandsFreeProduct()"
        assertTrue(b.contains(sequence))
        assertTrue(b.indexOf("val port = try") < b.indexOf("val selection ="))
        assertEquals(1, count(b, "selectDormantGroup3Resume(")); assertEquals(1, count(b, entry + "("))
        assertFalse(b.contains("finally")); assertFalse(b.contains("Group3Outcome")); assertFalse(b.contains("Group3Result"))
        assertFalse(b.contains("Log.i")); assertFalse(b.contains("statusView")); assertFalse(b.contains("queryDormantGroup3Readiness"))
        // Product setup defers the same canonical initializer until permission dialogs
        // settle on an actually accepted resumed host. Group3 admission/order stays exact.
        val product = body(s, "private fun resumeHandsFreeProduct()")
        assertTrue(product.contains("if (!currentLocationResumed) return\n        flow.resumed()\n        continueHandsFreeSetup()"))
        val setup = body(s, "private fun continueHandsFreeSetup()")
        assertTrue(setup.contains("if (flow.generation == null || !currentLocationResumed || isDestroyed || isFinishing) return"))
        assertTrue(setup.contains("if (flow.permissionRequestPending) { renderHandsFreeStatus(); return }"))
        assertTrue(setup.contains("if (!hasFineLocationPermission())"))
        assertTrue(setup.contains("if (!hasMicrophonePermission())"))
        val permissions = setup.indexOf("if (missing.isNotEmpty()) {")
        val idle = setup.indexOf("if (guidanceActive || mvpVoiceLaunchSlot != null)")
        val permissionBlock = setup.substring(permissions, idle)
        assertTrue(permissionBlock.contains("requestPermissions(missing.toTypedArray(), requireNotNull(handsFreePermissionCode))"))
        assertTrue(permissionBlock.endsWith("renderHandsFreeStatus()\n            return\n        }\n        "))
        assertTrue(setup.indexOf("if (flow.claimBootstrap())") > idle)
        assertTrue(setup.contains("val action = prepareCurrentLocationAction(true)"))
        assertTrue(setup.contains("beginCurrentLocationAction(action)"))
        assertFalse(setup.contains("initializeDormantOriginalACanonicalSdk"))
        assertTrue(body(s, "private fun beginCurrentLocationAction(")
            .contains("initializeDormantOriginalACanonicalSdk(action.bundle.context, action.bundle)"))
    }

    @Test fun nonResumeTailsKeepCanonicalResourceAndCapturedReleaseOrder() { // T04,T05,T18
        val s = source()
        for (event in listOf("Start", "Pause", "Stop", "Destroy")) {
            val b = body(s, "override fun on$event()")
            assertFalse(b.contains(entry)); assertFalse(b.contains("selectDormantGroup3Resume"))
            assertFalse(b.contains("queryDormantGroup3Readiness")); assertFalse(b.contains("initializeDormantOriginalACanonicalSdk"))
        }
        val stop = body(s, "override fun onStop()")
        assertTrue(stop.contains("val result = forwardDormantOriginalAGenuineLifecycle(bundle, GenuineLifecycleEvent.STOP, bootstrap, port)\n" +
            "        completeOriginalAOwnerResourceEffect(GenuineLifecycleEvent.STOP, result)\n        Log.i(TAG, \"Application stopped\")"))
        val destroy = body(s, "override fun onDestroy()")
        assertTrue(destroy.contains("val result = forwardDormantOriginalAGenuineLifecycle(bundle, GenuineLifecycleEvent.DESTROY, bootstrap, port)\n" +
            "        completeOriginalAOwnerResourceEffect(GenuineLifecycleEvent.DESTROY, result)\n        if (wrapper != null) {\n" +
            "            releaseDormantOriginalANoVendorEntryBootstrapAfterPermanentLoss(\n" +
            "                bundle.context, noVendorEntryProcessProvenance, bundle, wrapper,"))
        assertFalse(destroy.contains("finally"))
    }

    @Test fun canonicalGraphHasExactlyTwoClosedAuthoritiesAndNoOtherMainAliases() { // T11–13,T21,T23,T24
        val s = source(); val resume = body(s, "override fun onResume()")
        assertEquals(2, count(s, entry)); assertEquals(2, count(s, entry + "("))
        assertEquals(1, count(s.replace(resume, ""), entry))
        val inside = body(s, "private fun $entry(")
        assertEquals(3, count(s, installer)); assertEquals(1, count(inside, installer + "("))
        val action = body(s, "private fun finishCurrentLocationMapBootstrap(")
        assertEquals(1, count(action, installer + "("))
        assertFalse(action.contains(entry)); assertFalse(action.contains("forwardDormantOriginalAGenuineLifecycle("))
        assertEquals(1, count(s.replace(inside, "").replace(action, ""), installer)); assertFalse(resume.contains(installer))
        for (root in listOf("onCreate", "onStart", "onPause", "onStop", "onDestroy", "ensurePermissionAndLocate",
            "onRequestPermissionsResult", "initializeDormantOriginalACanonicalSdk")) {
            val prefix = if (root.startsWith("on")) "override fun " else "private fun "
            val b = body(s, prefix + root + "("); assertFalse(b.contains(entry)); assertFalse(b.contains(installer))
        }
        for (name in listOf(entry, installer, "queryDormantGroup3Readiness", "showDormantOriginalAPlaceholder"))
            assertTrue(Modifier.isPrivate(MainActivity::class.java.declaredMethods.single { it.name == name }.modifiers))
        assertEquals(1, count(s, "queryDormantGroup3Readiness")); assertEquals(1, count(s, "showDormantOriginalAPlaceholder("))
        val main = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .map { File(it, "app/android/app/src/main") }.first { it.isDirectory }
        for (f in main.walkTopDown().filter { it.isFile && it.name != "MainActivity.kt" })
            for (name in listOf(entry, installer, "queryDormantGroup3Readiness")) assertFalse(f.path, f.readText().contains(name))
    }

    @Test fun liveArgumentsKeepNativeConstructionLazyAndRetainedMapOwnerUnchanged() { // T14,T24
        val s = source(); val b = body(s, "private fun $entry(")
        assertTrue(b.contains("if (retained != null) {"))
        assertTrue(b.contains("return presentDormantGroup3Target(bundle, retained, turn, effects, false)"))
        assertTrue(b.indexOf("override fun construct(activity: MainActivity)") < b.indexOf("val port = factory()"))
        assertFalse(b.contains("KNNaviView("))
        for (n in listOf("NativeGroup3MapEffects", "NativeDormantPhysicalViewTransport"))
            assertTrue(type(n).declaredFields.filterNot { it.isSynthetic }.isEmpty())
        assertEquals(1, count(s, "KNNaviView(")); assertEquals(1, count(s, "KNSDK.initializeWithAppKey("))
    }

    @Test fun authorizedConsumerMigrationKeepsUnprovedGuidanceAndUnrelatedConsumersDenied() {
        val s = source(); val sites = s.lineSequence().filter { it.contains("sdkInitialized") }.map { it.trim() }.toList()
        val expected = listOf("private var sdkInitialized = false", "val guidance = if (sdkInitialized) KNSDK.sharedGuidance() else null",
            "if (!sdkInitialized) {", "if (!sdkInitialized || current == null || naviView == null) {",
            "if (!sdkInitialized || current == null || naviView == null || query.isBlank()) {",
            "val ready = if (confirmedVoice == null) sdkInitialized else")
        assertEquals(expected, sites); assertEquals(6, sites.size)
        assertFalse(Regex("sdkInitialized\\s*=\\s*true").containsMatchIn(s))
        val resume = body(s, "override fun onResume()")
        for (forbidden in listOf("sdkInitialized", "queryDormant", "receipt", "statusView", "READY", "mapReady", "sdkReady"))
            assertFalse(resume.contains(forbidden))
        val policy = body(s, "private fun updateInteractionState()")
        // The button may cancel only the exact bound voice launch. It grants no
        // manual/deterministic start authority (runtime refusal: MVP-T08).
        assertTrue(policy.contains("mvpVoiceLaunchSlot?.let { mvpCancellationFresh(it) } == true"))
        val cancellation = body(s, "private fun mvpCancellationFresh(")
        assertTrue(cancellation.contains("currentLocationTargetFresh(context.action, context.target)"))
        assertTrue(cancellation.contains("activeGuidanceObservation.matchesCurrentBoundLaunch(generation, trip)"))
        assertTrue(body(s, "private fun toggleGuidance()").contains("if (voiceLaunch == null || !mvpCancellationFresh(voiceLaunch)) return"))
        for (control in listOf("search", "waypoint", "options")) assertTrue(policy.contains("currentLocationControls().$control"))
        assertTrue(body(s, "private fun ensurePermissionAndLocate()").contains("prepareCurrentLocationAction(permission)"))
        val shared = body(s, "private fun startGuidanceWithGoalPoi(")
        assertTrue(shared.contains("confirmedVoice: MvpVoiceLaunch? = null"))
        assertTrue(shared.contains("val ready = if (confirmedVoice == null) sdkInitialized else"))
        assertTrue(shared.contains("mvpVoiceLaunchFresh(confirmedVoice) && currentLocationIdle()"))
        assertTrue(shared.contains("if (!ready || current == null || view == null)"))
        val search = body(s, "private fun resolvePhase4NavigateToCandidates(")
        assertFalse(search.contains("sdkInitialized"))
        assertTrue(search.contains("captureMvpReadyContext()"))
        assertTrue(search.contains("request.dispatch.execute"))
        assertTrue(search.contains("mvpVoiceRequestFresh(request)"))
        val confirmation = body(s, "private fun confirmMvpVoiceNavigation(")
        assertTrue(confirmation.contains("request.action !== action"))
        assertTrue(confirmation.contains("pendingVoiceCandidates.firstOrNull() !== proposed"))
        assertTrue(confirmation.contains("request.session.confirm(action, proposed)"))
    }

    @Test fun noCallbackCatchUpSyntheticLifecycleOrNewVendorExpressionWasAdded() { // T08,T09,T25
        val s = source()
        for (event in events) {
            val b = body(s, "override fun on$event()")
            for (n in listOf("KNSDK.", "recreate(", "startActivity(", "admitInit(", "completeSuccess(", "super.on", "beginExternalEvent(", "naviView"))
                assertFalse(event + n, b.contains(n))
        }
        assertEquals(2, count(s, "selectDormantGroup3Resume(")); assertEquals(6, count(s, "forwardDormantOriginalAGenuineLifecycle("))
        assertEquals(3, count(s, "initializeDormantOriginalACanonicalSdk("))
        for (n in listOf("handleWillEnterForeground", "handleDidBecomeActive", "handleWillResignActive", "handleDidEnterBackground"))
            assertEquals(1, count(s, "KNSDK.$n("))
    }

    @Test fun authenticatedPrivateLossClearsModeledReceiptTurnAndRBeforeAnyPortWhileHostStaysCurrent() { // T06
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("D322 loss")
        val x = LegacyGuidanceProcessContext.isolatedForTest(); set(a, "activeGuidanceObservation", o)
        val bundle = requireNotNull(call(a, "publishDormantOriginalAViewOwner", x, a, o))
        val f = get(bundle, "custody") as LegacyActivityHostCustody
        val r = get(bundle, "presentation") as LegacySdkInitPresentationCustody
        val v = get(bundle, "identity") as LegacyViewAttachmentIdentity
        val prepared = f.prepareResume { exact -> assertSame(o, exact) } as LegacyActivityHostCustody.ResumePreparation.Prepared
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Activated, f.completeResume(prepared.invocation))
        val l = requireNotNull(x.lineageHolder.completeSuccess(requireNotNull(x.lineageHolder.admitInit())))
        val begun = v.beginAttachment(f.generation, l) as LegacyViewAttachmentIdentity.BeginResult.Begun
        val token = (v.commitAttached(begun.attempt) as LegacyViewAttachmentIdentity.CommitResult.Attached).token
        val raw = Mockito.mock(KNNaviView::class.java); val canvas = FrameLayout(RuntimeEnvironment.getApplication())
        val record = make("CustodyAttachmentRecord", WeakReference(a), WeakReference(o), WeakReference(raw), x.hostOwner,
            f.generation, x.lineageHolder, l, v, token)
        // Modeled exact-own receipt stimulus, not a claim of native/map presentation.
        val receipt = make("Group3ReadinessReceipt", bundle, record, WeakReference(a), WeakReference(o), WeakReference(raw), WeakReference(canvas))
        set(a, "group3ReadinessReceiptSlot", receipt)
        val turn = requireNotNull(call(a, "issueDormantGenuineLifecycleTurn", bundle)); val interval = requireNotNull(r.begin())
        synchronized(o) {
            assertEquals(false, call(a, "loseDormantGroup3GenuineEntry", bundle))
            assertSame(receipt, get(a, "group3ReadinessReceiptSlot")); assertSame(turn, get(a, "genuineLifecycleTurnSlot"))
            assertTrue(r.matches(interval, f, a, o))
        }
        assertEquals(true, call(a, "loseDormantGroup3GenuineEntry", bundle))
        assertNull(get(a, "group3ReadinessReceiptSlot")); assertNull(get(a, "genuineLifecycleTurnSlot"))
        assertFalse(r.matches(interval, f, a, o))
        assertEquals(LegacyHostGeneration.Effect.CURRENT, x.hostOwner.effectAtDelivery(f.generation, null, null, a, o))
        assertSame(l, x.lineageHolder.currentLineage()); assertTrue(v.matchesCurrent(token, f.generation, l))
        assertNull(get(get(bundle, "guard")!!, "current"))
    }

    @Test fun actualNoLCallbacksKeepCanvasEmptyControlsDisabledAndLawfullyReleaseUnspentLease() { // T07,T18–22
        val app = RuntimeEnvironment.getApplication() as Application
        shadowOf(app).denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        val ownerSlot = MainActivity::class.java.getDeclaredField("noVendorEntryProcessProvenance\$delegate").apply { isAccessible = true }
        val owner = (ownerSlot.get(null) as Lazy<*>).value as LegacySdkNoVendorEntryProvenance
        assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, owner.inspect())
        val controller = Robolectric.buildActivity(MainActivity::class.java); val a = controller.get()
        AppCompatActivity::class.java.getDeclaredField("mDelegate").apply { isAccessible = true }
            .set(a, Mockito.mock(AppCompatDelegate::class.java))
        a.setTheme(android.R.style.Theme_Material_Light_NoActionBar)
        var created = false; var started = false; var resumed = false; var primary: Throwable? = null
        try {
            created = true; controller.create()
            val bundle = requireNotNull(get(a, "originalAViewOwnerBundleSlot"))
            val x = get(bundle, "context") as LegacyGuidanceProcessContext
            val f = get(bundle, "custody") as LegacyActivityHostCustody
            val r = get(bundle, "presentation") as LegacySdkInitPresentationCustody
            val canvas = get(a, "canvasHost") as FrameLayout
            fun stable() {
                assertNull(x.lineageHolder.currentLineage()); assertEquals(LegacySdkLineageHolder.RequestPhase.NONE, x.lineageHolder.inspect().requestPhase)
                assertEquals(0, canvas.childCount); assertNull(get(a, "naviView")); assertNull(get(a, "custodyAttachmentRecord"))
                assertNull(get(a, "group3ReadinessReceiptSlot")); assertNull(get(a, "genuineLifecycleTurnSlot"))
                assertFalse(get(a, "sdkInitialized") as Boolean); assertFalse(owner.isSpent())
                for (n in listOf("guideButton", "searchButton", "waypointButton", "routeOptionButton")) assertFalse((get(a, n) as Button).isEnabled)
                assertFalse((get(a, "statusView") as TextView).text.contains("지도 준비됨"))
            }
            repeat(2) {
                val before = requireNotNull(r.begin())
                controller.start(); started = true
                assertFalse(r.matches(before, f, a, get(a, "activeGuidanceObservation")!!))
                stable(); controller.resume(); resumed = true
                assertEquals(LegacyHostGeneration.State.ATTACHED_ACTIVE, f.generation.inspect().state); stable()
                controller.pause(); resumed = false; stable()
                controller.stop(); started = false; stable()
            }
        } catch (failure: Throwable) { primary = failure; throw failure }
        finally {
            try {
                if (created) {
                    if (resumed) controller.pause()
                    if (started) controller.stop()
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
