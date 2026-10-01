package com.rainbowphone89.asra.action

import android.Manifest
import android.content.pm.PackageManager
import com.kakaomobility.knsdk.KNLanguageType
import com.kakaomobility.knsdk.common.objects.KNError
import com.rainbowphone89.asra.MainActivity
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.lang.ref.WeakReference
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Modifier
import java.lang.reflect.Proxy
import java.util.concurrent.atomic.AtomicReference

/** Actual evaluator/cores. Core spies observe or inject exact boundary faults, never mirror reducers. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class DormantCanonicalSdkInitAdapterTest {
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
    private fun name(x: Any?) = (x as Enum<*>).name
    private fun failure(body: () -> Unit): Throwable {
        try { body() } catch (e: Throwable) { return e }
        throw AssertionError("Expected failure")
    }
    private fun arguments(key: String = "prepared-test-key") = make("DormantCanonicalSdkInitArguments",
        key, "test-client", null, "test-user", KNLanguageType.KNLanguageType_KOREAN)
    private fun error() = Mockito.mock(KNError::class.java)

    private inner class Fixture(
        val context: LegacyGuidanceProcessContext = LegacyGuidanceProcessContext.isolatedForTest(),
        val owner: LegacySdkNoVendorEntryProvenance = LegacySdkNoVendorEntryProvenance(),
        lease: Boolean = true,
    ) {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = Mockito.spy(ActiveGuidanceObservationState("D313"))
        val bundle: Any
        val custody: LegacyActivityHostCustody
        val presentation: LegacySdkInitPresentationCustody
        val wrapper: Any?
        val support = Mockito.spy(LegacySdkInitMediationSupport(context.lineageHolder))
        val vendor = Vendor(this)
        var permission = true
        var permissionHook: (() -> Unit)? = null
        var onEnsure: ((LegacySdkInitMediationSupport.EnsureResult) -> Unit)? = null
        var spyAdmission = false
        var ensureCount = 0
        var admission: LegacySdkInitMediationSupport.Admission? = null
        var acceptedR: LegacySdkInitPresentationCustody.Attempt? = null
        var invocation: LegacySdkInitMediationSupport.Invocation? = null
        val trace = mutableListOf<String>()
        init {
            set(a, "activeGuidanceObservation", o)
            set(a, "activeGuidanceCallbackBridge", ActiveGuidanceReadOnlyCallbackBridge(o))
            Mockito.doAnswer {
                permissionHook?.invoke()
                if (permission) PackageManager.PERMISSION_GRANTED else PackageManager.PERMISSION_DENIED
            }.`when`(a).checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
            bundle = requireNotNull(call(a, "publishDormantOriginalAViewOwner", context, a, o))
            custody = get(bundle, "custody") as LegacyActivityHostCustody
            presentation = Mockito.spy(get(bundle, "presentation") as LegacySdkInitPresentationCustody)
            set(bundle, "presentation", presentation) // Same real core, observation/fault instrumentation only.
            wrapper = if (lease) call(a, "issueDormantOriginalANoVendorEntryBootstrap", context, owner, bundle) else null
            resume()
            Mockito.doAnswer { call ->
                assertUnlocked()
                ensureCount++; trace.add("ensure")
                acceptedR = get(presentation, "current") as LegacySdkInitPresentationCustody.Attempt?
                val real = call.callRealMethod() as LegacySdkInitMediationSupport.EnsureResult
                val decision = if (real is LegacySdkInitMediationSupport.EnsureResult.Admitted && spyAdmission)
                    LegacySdkInitMediationSupport.EnsureResult.Admitted(Mockito.spy(real.admission))
                else real
                if (decision is LegacySdkInitMediationSupport.EnsureResult.Admitted) admission = decision.admission
                onEnsure?.invoke(decision)
                decision
            }.`when`(support).ensure()
        }
        fun resume() {
            val p = custody.prepareResume {} as LegacyActivityHostCustody.ResumePreparation.Prepared
            assertSame(LegacyActivityHostCustody.ResumeCompletion.Activated, custody.completeResume(p.invocation))
        }
        fun spend() {
            assertTrue(call(a, "spendDormantOriginalANoVendorEntryBootstrap", context, owner, bundle,
                requireNotNull(wrapper)) as Boolean)
        }
        fun run(args: Any = arguments(), selected: Any = bundle,
            x: LegacyGuidanceProcessContext = context): String = name(call(a,
            "evaluateDormantOriginalACanonicalSdkInit", x, owner, selected, args, support, vendor.binding))
        fun assertUnlocked() {
            for (x in listOf(owner, o, presentation, context.lineageHolder, custody.generation, support))
                assertFalse(Thread.holdsLock(x))
            for ((x, n) in listOf(owner to "monitor", presentation to "monitor",
                context.lineageHolder to "lock", custody.generation to "monitor"))
                assertFalse(Thread.holdsLock(requireNotNull(get(x, n))))
            admission?.let { assertFalse(Thread.holdsLock(requireNotNull(get(it, "monitor")))) }
        }
        fun terminal() {
            assertNull(get(presentation, "current"))
            acceptedR?.let { assertFalse(presentation.matches(it, custody, a, o)) }
            assertFalse(get(a, "sdkInitialized") as Boolean)
            assertNull(get(a, "naviView")); assertNull(get(a, "custodyAttachmentRecord"))
            assertNull(get(a, "canvasHost"))
            assertNull(get(a, "statusView")); assertNull(get(a, "locationView"))
            assertEquals(0, get(o, "liveEventProcessingDepth"))
            Mockito.verify(o, Mockito.never()).onSdkReinitialized()
        }
        fun noRequest() {
            assertEquals(0, ensureCount); assertEquals(0, vendor.count)
            Mockito.verify(presentation, Mockito.never()).begin()
            assertEquals(LegacySdkLineageHolder.RequestPhase.NONE, context.lineageHolder.inspect().requestPhase)
            assertFalse(context.lineageHolder.inspect().lineageAvailable)
        }
        fun current() = requireNotNull(context.lineageHolder.completeSuccess(
            requireNotNull(context.lineageHolder.admitInit())))
        fun pending(uncertain: Boolean = false): LegacySdkInitMediationSupport.Invocation {
            val d = LegacySdkInitMediationSupport(context.lineageHolder).ensure() as
                LegacySdkInitMediationSupport.EnsureResult.Admitted
            val i = (d.admission.openInvocation() as LegacySdkInitMediationSupport.OpenResult.Opened).invocation
            if (uncertain) i.recordThrown() else i.recordReturned()
            return i
        }
    }

    private inner class Vendor(val f: Fixture) {
        var count = 0
        var capturedArguments: Any? = null
        var completion: ((KNError?) -> Unit)? = null
        var effect: (() -> Unit)? = null
        val binding: Any = Proxy.newProxyInstance(type("DormantCanonicalSdkInitTransport").classLoader,
            arrayOf(type("DormantCanonicalSdkInitTransport"))) { self, method, args ->
            when (method.name) {
                "toString" -> "D313 external expression"
                "hashCode" -> System.identityHashCode(self)
                "equals" -> self === args?.singleOrNull()
                "invoke" -> {
                    f.assertUnlocked(); count++; f.trace.add("vendor")
                    capturedArguments = requireNotNull(args)[0]
                    @Suppress("UNCHECKED_CAST")
                    val callback = args[1] as (KNError?) -> Unit
                    completion = callback
                    assertEquals(setOf("port"), callback.javaClass.declaredFields.map { it.name }.toSet())
                    f.admission?.let {
                        assertEquals(LegacySdkInitMediationSupport.AdmissionPhase.INVOCATION_OPENED, it.inspect())
                    }
                    assertNull(f.context.lineageHolder.currentLineage())
                    effect?.invoke()
                    null
                }
                else -> error(method.name)
            }
        }
        fun success() = requireNotNull(completion).invoke(null)
        fun fail() = requireNotNull(completion).invoke(error())
        fun settlement() = get(requireNotNull(get(requireNotNull(completion), "port")), "settlement") as
            LegacySdkInitInvocationSettlement
    }

    @Test fun privateShapeArgumentsAndCallbackContainNoActivityAuthorityOrDurableEvaluator() {
        for (n in listOf("DormantCanonicalSdkInitArguments", "DormantCanonicalSdkInitResult",
            "DormantCanonicalSdkInitTransport", "NativeDormantCanonicalSdkInitTransport",
            "DormantCanonicalSdkInitCompletion")) assertTrue(Modifier.isPrivate(type(n).modifiers))
        for (n in listOf("evaluateDormantOriginalACanonicalSdkInit", "initializeDormantOriginalACanonicalSdk",
            "createDormantCanonicalSdkInitCompletion", "prepareDormantCanonicalSdkInitArguments"))
            assertTrue(Modifier.isPrivate(MainActivity::class.java.declaredMethods.first { it.name == n }.modifiers))
        val fields = type("DormantCanonicalSdkInitArguments").declaredFields
        assertEquals(setOf("appKey", "clientVersion", "csId", "appUserId", "language"), fields.map { it.name }.toSet())
        assertTrue(fields.all { Modifier.isFinal(it.modifiers) && !Modifier.isStatic(it.modifiers) })
        assertTrue(fields.all { it.type == String::class.java || it.type == KNLanguageType::class.java })
        assertEquals(setOf("port"), type("DormantCanonicalSdkInitCompletion").declaredFields.map { it.name }.toSet())
        assertEquals(LegacySdkInitMediationSupport.CompletionPort::class.java,
            type("DormantCanonicalSdkInitCompletion").declaredFields.single().type)
        assertTrue(type("NativeDormantCanonicalSdkInitTransport").declaredFields.isEmpty())
        assertFalse(MainActivity::class.java.declaredFields.any {
            it.type.name.contains("DormantCanonicalSdkInit")
        })
    }

    @Test fun foreignBundleAndContextRefuseBeforePresentationOrProcessDecision() {
        for (wrong in listOf("bundle", "context")) {
            val f = Fixture(); val foreign = Fixture()
            assertEquals("NOT_ACCEPTED", if (wrong == "bundle") f.run(selected = foreign.bundle)
                else f.run(x = foreign.context))
            f.noRequest(); assertFalse(f.owner.isSpent()); f.terminal()
        }
    }

    @Test fun actualOffMainRefusesWithoutCustodyOrProcessMutation() {
        val f = Fixture(); val result = AtomicReference<String>(); val thrown = AtomicReference<Throwable?>()
        val worker = Thread {
            try { result.set(f.run()) } catch (t: Throwable) { thrown.set(t) }
        }
        worker.start(); worker.join(10000); assertFalse(worker.isAlive); thrown.get()?.let { throw it }
        assertEquals("NOT_ACCEPTED", result.get()); f.noRequest(); f.terminal()
    }

    @Test fun inheritedExactObservationMonitorRefusesBeforeAnyHEntry() {
        val f = Fixture(); val before = f.custody.generation.inspect()
        synchronized(f.o) { assertEquals("NOT_ACCEPTED", f.run()) }
        assertEquals(before, f.custody.generation.inspect()); f.noRequest(); f.terminal()
    }

    @Test fun inactivePermanentOrUnknownHostCannotUseFirstInit() {
        for (loss in listOf("pause", "destroy", "unknown")) {
            val f = Fixture()
            if (loss == "destroy") f.custody.destroy {}
            else f.custody.clearForPause { if (loss == "unknown") throw IllegalStateException("clear") }
            assertEquals("PRECHECK_REFUSED", f.run())
            f.noRequest(); assertFalse(f.owner.isSpent()); f.terminal()
        }
    }

    @Test fun absentPermissionAndEmptyPreparedKeyRefuseBeforeRBegin() {
        for (deny in listOf("permission", "key", "blank")) {
            val f = Fixture(); if (deny == "permission") f.permission = false
            assertEquals("PRECHECK_REFUSED", f.run(arguments(if (deny == "key") "" else if (deny == "blank") "  " else "key")))
            f.noRequest(); assertFalse(f.owner.isSpent()); f.terminal()
        }
    }

    @Test fun nativeAndroidPreparationDeniesPermissionWithoutReadingOrSpendingProductionOwner() {
        val f = Fixture(); f.permission = false
        assertNull(call(f.a, "prepareDormantCanonicalSdkInitArguments"))
        assertEquals("PRECHECK_REFUSED", name(call(f.a, "initializeDormantOriginalACanonicalSdk", f.context, f.bundle)))
        f.noRequest(); assertEquals(LegacySdkNoVendorEntryProvenance.Phase.LEASED, f.owner.inspect())
    }

    @Test fun permissionGetterReentryIsRecheckedBeforeRBegin() {
        val f = Fixture()
        f.permissionHook = { f.permissionHook = null; f.custody.clearForPause {} }
        assertEquals("PRECHECK_REFUSED", f.run()); f.noRequest(); f.terminal()
    }

    @Test fun lostWeakOriginalRefusesBeforeRBegin() {
        for (n in listOf("activity", "observation")) {
            val f = Fixture()
            (get(f.bundle, n) as WeakReference<*>).clear()
            assertEquals("NOT_ACCEPTED", f.run()); f.noRequest(); f.terminal()
        }
    }

    @Test fun actualPresentationBeginNullDoesNotSpendOrEnsure() {
        val f = Fixture()
        (get(f.presentation, "hostRef") as WeakReference<*>).clear()
        assertEquals("PRESENTATION_REFUSED", f.run())
        assertEquals(0, f.ensureCount); assertEquals(0, f.vendor.count)
        Mockito.verify(f.presentation, Mockito.times(1)).begin()
        assertFalse(f.owner.isSpent()); f.terminal()
    }

    @Test fun postBeginSupersessionRefusesAndOldFinallyPreservesSuccessor() {
        val f = Fixture(); var successor: LegacySdkInitPresentationCustody.Attempt? = null
        Mockito.doAnswer { invocation ->
            val old = invocation.callRealMethod() as LegacySdkInitPresentationCustody.Attempt
            f.acceptedR = old
            successor = invocation.callRealMethod() as LegacySdkInitPresentationCustody.Attempt
            old
        }.`when`(f.presentation).begin()
        assertEquals("PRESENTATION_REFUSED", f.run())
        assertTrue(f.presentation.matches(requireNotNull(successor), f.custody, f.a, f.o))
        assertFalse(f.presentation.matches(requireNotNull(f.acceptedR), f.custody, f.a, f.o))
        assertEquals(0, f.ensureCount); assertEquals(0, f.vendor.count); assertFalse(f.owner.isSpent())
    }

    @Test fun pristineExactSpendRevokesScopeAndNextBoundaryIsOneEnsure() {
        val f = Fixture(); val scope = requireNotNull(get(requireNotNull(f.wrapper), "scope"))
        f.onEnsure = {
            assertTrue(f.owner.isSpent()); assertNull(get(f.a, "originalANoVendorEntryBootstrapLeaseSlot"))
            assertFalse(call(scope, "matches", f.bundle) as Boolean)
            assertTrue(f.presentation.matches(requireNotNull(f.acceptedR), f.custody, f.a, f.o))
        }
        assertEquals("VENDOR_RETURNED", f.run())
        assertEquals(listOf("ensure", "vendor"), f.trace)
        assertEquals(1, f.ensureCount); Mockito.verify(f.support, Mockito.times(1)).ensure()
        assertEquals(1, f.vendor.count); f.terminal()
    }

    @Test fun staleOrForeignWrapperCannotFallThroughToOrdinaryEnsure() {
        for (kind in listOf("revoked", "foreign", "wrongOwner", "spentStale")) {
            val f = Fixture(); val wrapper = requireNotNull(f.wrapper)
            when (kind) {
                "revoked" -> call(requireNotNull(get(wrapper, "scope")), "revoke")
                "foreign" -> set(f.a, "originalANoVendorEntryBootstrapLeaseSlot", Fixture().wrapper)
                "wrongOwner" -> set(wrapper, "owner", LegacySdkNoVendorEntryProvenance())
                else -> assertTrue(f.owner.spend(get(wrapper, "lease") as LegacySdkNoVendorEntryProvenance.Lease))
            }
            assertEquals("PROVENANCE_REFUSED", f.run())
            assertEquals(0, f.ensureCount); assertEquals(0, f.vendor.count); f.terminal()
        }
    }

    @Test fun spendRefusalAfterFinalPermissionSeamRetiresOnlyOwnR() {
        val f = Fixture(); val scope = requireNotNull(get(requireNotNull(f.wrapper), "scope"))
        var calls = 0
        f.permissionHook = {
            calls++
            if (calls == 3) call(scope, "revoke") // After classification, before actual exact spend.
        }
        assertEquals("PROVENANCE_REFUSED", f.run())
        assertEquals(0, f.ensureCount); assertEquals(0, f.vendor.count)
        assertFalse(f.owner.isSpent()); f.terminal()
    }

    @Test fun pristineWithoutWrapperIsNotInferredFromNoneOrNullHolder() {
        val f = Fixture(lease = false)
        assertEquals("PROVENANCE_REFUSED", f.run())
        assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, f.owner.inspect())
        assertEquals(0, f.ensureCount); assertEquals(0, f.vendor.count); f.terminal()
    }

    @Test fun foreignLeasedOwnerCannotBeStolenBySameProcessB() {
        val a = Fixture(); val b = Fixture(a.context, a.owner, lease = false)
        assertEquals("PROVENANCE_REFUSED", b.run())
        assertEquals(0, b.ensureCount); assertEquals(0, b.vendor.count)
        assertTrue(a.owner.owns(get(requireNotNull(a.wrapper), "lease") as LegacySdkNoVendorEntryProvenance.Lease))
        assertEquals(LegacySdkNoVendorEntryProvenance.Phase.LEASED, a.owner.inspect()); b.terminal()
    }

    @Test fun alreadySpentPathEnsuresOnceWithoutScopeGrantOrSpend() {
        val f = Fixture(); f.spend()
        assertEquals("VENDOR_RETURNED", f.run()); assertEquals(1, f.ensureCount)
        assertNull(get(f.a, "originalANoVendorEntryBootstrapLeaseSlot")); assertTrue(f.owner.isSpent())
        assertNull(f.owner.grant()); f.terminal()
    }

    @Test fun currentExactLineageDoesNotReplaySuccessOrInvokeVendor() {
        val f = Fixture(); f.spend(); val l = f.current()
        assertEquals("CURRENT", f.run()); assertEquals(1, f.ensureCount); assertEquals(0, f.vendor.count)
        assertSame(l, f.context.lineageHolder.currentLineage()); f.terminal()
    }

    @Test fun pendingAndUncertainAreBlockedWithoutRestoreOrRetry() {
        for (uncertain in listOf(false, true)) {
            val f = Fixture(); f.spend(); f.pending(uncertain)
            assertEquals("BLOCKED", f.run())
            assertEquals(1, f.ensureCount); assertEquals(0, f.vendor.count)
            assertEquals(if (uncertain) LegacySdkLineageHolder.RequestPhase.UNCERTAIN else
                LegacySdkLineageHolder.RequestPhase.PENDING, f.context.lineageHolder.inspect().requestPhase)
            assertTrue(f.owner.isSpent()); assertNull(f.owner.grant()); f.terminal()
        }
    }

    @Test fun admittedFinalHostOrOriginalLossClosesExactlyBeforeEntry() {
        for (loss in listOf("host", "original", "permission")) {
            val f = Fixture(); f.spyAdmission = true
            f.onEnsure = {
                if (loss == "host") f.custody.clearForPause {}
                else if (loss == "original") (get(f.bundle, "activity") as WeakReference<*>).clear()
                else f.permission = false
            }
            assertEquals("CLOSED_NO_ENTRY", f.run())
            val admission = requireNotNull(f.admission)
            Mockito.verify(admission, Mockito.times(1)).closeNoEntry()
            Mockito.verify(admission, Mockito.never()).openInvocation()
            assertEquals(LegacySdkInitMediationSupport.AdmissionPhase.CLOSED_NO_ENTRY, admission.inspect())
            assertEquals(LegacySdkLineageHolder.RequestPhase.NONE, f.context.lineageHolder.inspect().requestPhase)
            assertEquals(0, f.vendor.count); assertTrue(f.owner.isSpent()); f.terminal()
        }
    }

    @Test fun admittedRReplacementClosesNoEntryAndPreservesNewerInterval() {
        val f = Fixture(); var successor: LegacySdkInitPresentationCustody.Attempt? = null
        f.onEnsure = { successor = f.presentation.begin() }
        assertEquals("CLOSED_NO_ENTRY", f.run())
        assertEquals(0, f.vendor.count); assertTrue(f.owner.isSpent())
        assertTrue(f.presentation.matches(requireNotNull(successor), f.custody, f.a, f.o))
        assertFalse(f.presentation.retireExact(requireNotNull(f.acceptedR)))
    }

    @Test fun ordinaryFinalPreEntryGetterFailureClosesAdmissionAndRetiresR() {
        val f = Fixture(); f.spyAdmission = true; val thrown = IllegalStateException("final permission")
        f.onEnsure = { f.permissionHook = { throw thrown } }
        assertSame(thrown, failure { f.run() })
        Mockito.verify(requireNotNull(f.admission), Mockito.times(1)).closeNoEntry()
        assertEquals(0, f.vendor.count); assertTrue(f.owner.isSpent())
        assertEquals(LegacySdkLineageHolder.RequestPhase.NONE, f.context.lineageHolder.inspect().requestPhase)
        f.terminal()
    }

    @Test fun supportedAlreadyClosedAdmissionMakesOpenRefuseWithoutVendorOrSecondOpen() {
        val f = Fixture(); f.spyAdmission = true
        f.onEnsure = {
            assertEquals(LegacySdkInitMediationSupport.CloseResult.CLOSED, requireNotNull(f.admission).closeNoEntry())
        }
        assertEquals("OPEN_REFUSED", f.run())
        Mockito.verify(requireNotNull(f.admission), Mockito.times(1)).openInvocation()
        assertEquals(0, f.vendor.count); assertEquals(1, f.ensureCount); f.terminal()
    }

    @Test fun returnedWithoutCallbackWaitsAndRetiresRBeforeLaterCompletion() {
        val f = Fixture()
        assertEquals("VENDOR_RETURNED", f.run())
        assertEquals(LegacySdkInitInvocationSettlement.Phase.RETURNED_WAITING, f.vendor.settlement().inspect().phase)
        assertEquals(LegacySdkLineageHolder.RequestPhase.PENDING, f.context.lineageHolder.inspect().requestPhase)
        assertEquals(1, f.vendor.count); f.terminal()
        f.vendor.success()
        assertNotNull(f.context.lineageHolder.currentLineage()); f.terminal()
    }

    @Test fun inlineSuccessStagesUntilNormalReturnThenCommitsExactLineage() {
        val f = Fixture()
        f.vendor.effect = {
            f.vendor.success()
            assertEquals(LegacySdkInitInvocationSettlement.Candidate.SUCCESS, f.vendor.settlement().inspect().candidate)
            assertEquals(LegacySdkInitInvocationSettlement.Phase.INVOKING, f.vendor.settlement().inspect().phase)
            assertNull(f.context.lineageHolder.currentLineage()); assertFalse(get(f.a, "sdkInitialized") as Boolean)
        }
        assertEquals("VENDOR_RETURNED", f.run())
        assertEquals(LegacySdkInitInvocationSettlement.Phase.COMMITTED_SUCCESS, f.vendor.settlement().inspect().phase)
        val l = requireNotNull(f.context.lineageHolder.currentLineage())
        assertTrue(f.context.lineageHolder.matchesCurrent(l)); assertEquals(1, f.vendor.count); f.terminal()
    }

    @Test fun inlineFailureCommitsConfirmedFailureWithoutRestoringBootstrap() {
        val f = Fixture(); f.vendor.effect = { f.vendor.fail() }
        assertEquals("VENDOR_RETURNED", f.run())
        assertEquals(LegacySdkInitInvocationSettlement.Phase.COMMITTED_FAILURE, f.vendor.settlement().inspect().phase)
        assertEquals(LegacySdkLineageHolder.RequestPhase.NONE, f.context.lineageHolder.inspect().requestPhase)
        assertNull(f.context.lineageHolder.currentLineage()); assertTrue(f.owner.isSpent()); f.terminal()
    }

    @Test fun callbackSuccessOrFailureThenThrowBecomesUncertainWithoutReturnedClassification() {
        for (success in listOf(true, false)) {
            val f = Fixture()
            f.vendor.effect = {
                if (success) f.vendor.success() else f.vendor.fail()
                throw IllegalStateException("external expression")
            }
            assertEquals("VENDOR_THROWN", f.run())
            assertEquals(LegacySdkInitInvocationSettlement.Phase.COMMITTED_UNCERTAIN, f.vendor.settlement().inspect().phase)
            assertEquals(LegacySdkLineageHolder.RequestPhase.UNCERTAIN, f.context.lineageHolder.inspect().requestPhase)
            assertNull(f.context.lineageHolder.currentLineage()); assertEquals(1, f.vendor.count)
            assertTrue(f.owner.isSpent()); f.terminal()
        }
    }

    @Test fun expressionThrowBeforeCallbackRecordsUncertainOnceAndNeverRetries() {
        val f = Fixture(); f.vendor.effect = { throw IllegalStateException("before callback") }
        assertEquals("VENDOR_THROWN", f.run())
        assertEquals(1, f.vendor.count); assertEquals(1, f.ensureCount)
        assertEquals(LegacySdkInitInvocationSettlement.Phase.COMMITTED_UNCERTAIN, f.vendor.settlement().inspect().phase)
        f.vendor.success()
        assertNull(f.context.lineageHolder.currentLineage()); assertTrue(f.owner.isSpent()); f.terminal()
    }

    @Test fun asyncSuccessAfterPermanentOriginalLossStillSettlesProcessOnly() {
        val f = Fixture(); assertEquals("VENDOR_RETURNED", f.run()); f.terminal()
        f.custody.destroy {}
        (get(f.bundle, "activity") as WeakReference<*>).clear()
        val b = Fixture(f.context, f.owner, lease = false)
        f.vendor.success()
        val l = requireNotNull(f.context.lineageHolder.currentLineage())
        assertEquals("CURRENT", b.run()); assertSame(l, b.context.lineageHolder.currentLineage())
        assertEquals(0, b.vendor.count); f.terminal(); b.terminal()
    }

    @Test fun asyncFailureHasNoPresentationAndPermitsOnlyNewIndependentSpentRetry() {
        val f = Fixture(); assertEquals("VENDOR_RETURNED", f.run()); f.terminal()
        f.vendor.fail(); assertEquals(LegacySdkLineageHolder.RequestPhase.NONE, f.context.lineageHolder.inspect().requestPhase)
        assertTrue(f.owner.isSpent()); f.terminal()
        f.vendor.effect = { f.vendor.success() }
        assertEquals("VENDOR_RETURNED", f.run()); assertEquals(2, f.ensureCount); assertEquals(2, f.vendor.count)
        assertNotNull(f.context.lineageHolder.currentLineage()); assertTrue(f.owner.isSpent()); f.terminal()
    }

    @Test fun inlineDuplicateAndContradictoryPairsUseActualSettlementReducer() {
        for ((first, second) in listOf(true to true, false to false, true to false, false to true)) {
            val f = Fixture()
            f.vendor.effect = {
                if (first) f.vendor.success() else f.vendor.fail()
                if (second) f.vendor.success() else f.vendor.fail()
            }
            assertEquals("VENDOR_RETURNED", f.run())
            val expected = if (first != second) LegacySdkInitInvocationSettlement.Phase.COMMITTED_UNCERTAIN
                else if (first) LegacySdkInitInvocationSettlement.Phase.COMMITTED_SUCCESS
                else LegacySdkInitInvocationSettlement.Phase.COMMITTED_FAILURE
            assertEquals(expected, f.vendor.settlement().inspect().phase)
            assertEquals(1, f.vendor.count); assertTrue(f.owner.isSpent()); f.terminal()
        }
    }

    @Test fun asyncDuplicatesAndContradictionsDoNotRewriteFirstCommittedResult() {
        for ((first, second) in listOf(true to true, false to false, true to false, false to true)) {
            val f = Fixture(); assertEquals("VENDOR_RETURNED", f.run()); f.terminal()
            if (first) f.vendor.success() else f.vendor.fail()
            val l = f.context.lineageHolder.currentLineage()
            if (second) f.vendor.success() else f.vendor.fail()
            assertSame(l, f.context.lineageHolder.currentLineage())
            assertEquals(if (first) LegacySdkInitInvocationSettlement.Phase.COMMITTED_SUCCESS else
                LegacySdkInitInvocationSettlement.Phase.COMMITTED_FAILURE, f.vendor.settlement().inspect().phase)
            assertEquals(1, f.vendor.count); f.terminal()
        }
    }

    @Test fun callbackShapeContainsOnlyCompletionPortAndReadsNoVendorErrorFields() {
        val f = Fixture(); assertEquals("VENDOR_RETURNED", f.run())
        val callback = requireNotNull(f.vendor.completion); val fields = callback.javaClass.declaredFields
        assertEquals(1, fields.size); assertEquals("port", fields.single().name)
        assertTrue(Modifier.isFinal(fields.single().modifiers)); assertFalse(Modifier.isStatic(fields.single().modifiers))
        assertEquals(LegacySdkInitMediationSupport.CompletionPort::class.java, fields.single().type)
        val e = error(); callback(e); Mockito.verifyNoInteractions(e)
        assertEquals(LegacySdkInitInvocationSettlement.Phase.COMMITTED_FAILURE, f.vendor.settlement().inspect().phase)
        f.terminal()
    }

    @Test fun suppliedPreparedArgumentsReachExactExternalBindingUnchanged() {
        val f = Fixture(); val args = arguments()
        assertEquals("VENDOR_RETURNED", f.run(args))
        assertSame(args, f.vendor.capturedArguments)
        assertEquals("prepared-test-key", get(args, "appKey")); assertEquals("test-client", get(args, "clientVersion"))
        assertNull(get(args, "csId")); assertEquals("test-user", get(args, "appUserId"))
        assertSame(KNLanguageType.KNLanguageType_KOREAN, get(args, "language")); f.terminal()
    }

    @Test fun newerPresentationCreatedDuringVendorSurvivesOldTerminalAndAsyncCallback() {
        val f = Fixture(); var newer: LegacySdkInitPresentationCustody.Attempt? = null
        f.vendor.effect = { newer = f.presentation.begin() }
        assertEquals("VENDOR_RETURNED", f.run())
        assertTrue(f.presentation.matches(requireNotNull(newer), f.custody, f.a, f.o))
        f.vendor.success()
        assertTrue(f.presentation.matches(requireNotNull(newer), f.custody, f.a, f.o))
        assertFalse(f.presentation.retireExact(requireNotNull(f.acceptedR)))
    }

    @Test fun ordinaryEnsureFaultStillRetiresExactRWithoutVendorOrScopeRestore() {
        val f = Fixture(); val thrown = IllegalStateException("ensure boundary")
        f.onEnsure = { throw thrown }
        assertSame(thrown, failure { f.run() }); assertEquals(1, f.ensureCount); assertEquals(0, f.vendor.count)
        assertTrue(f.owner.isSpent()); f.terminal()
        // Injected unsupported core return escape leaves its admitted process request fail-closed.
        assertEquals(LegacySdkLineageHolder.RequestPhase.PENDING, f.context.lineageHolder.inspect().requestPhase)
    }

    @Test fun ordinaryRecordReturnedFailureCannotBeMisclassifiedAsVendorThrow() {
        val f = Fixture(); f.spyAdmission = true
        val thrown = IllegalStateException("local return bookkeeping")
        f.onEnsure = {
            val admission = requireNotNull(f.admission)
            Mockito.doAnswer { call ->
                val opened = call.callRealMethod() as LegacySdkInitMediationSupport.OpenResult.Opened
                val invocation = Mockito.spy(opened.invocation); f.invocation = invocation
                Mockito.doAnswer { record ->
                    record.callRealMethod(); throw thrown
                }.`when`(invocation).recordReturned()
                LegacySdkInitMediationSupport.OpenResult.Opened(invocation)
            }.`when`(admission).openInvocation()
        }
        f.vendor.effect = { f.vendor.success() }
        assertSame(thrown, failure { f.run() })
        Mockito.verify(requireNotNull(f.invocation), Mockito.times(1)).recordReturned()
        Mockito.verify(requireNotNull(f.invocation), Mockito.never()).recordThrown()
        assertEquals(LegacySdkInitInvocationSettlement.Phase.COMMITTED_SUCCESS, f.vendor.settlement().inspect().phase)
        assertNotNull(f.context.lineageHolder.currentLineage()); f.terminal()
    }

    @Test fun ordinaryTerminalFailureDoesNotReclassifyAlreadyCommittedProcessOutcome() {
        val f = Fixture(); val thrown = IllegalStateException("local r terminal")
        f.onEnsure = {
            Mockito.doAnswer { invocation ->
                invocation.callRealMethod(); throw thrown
            }.`when`(f.presentation).retireExact(requireNotNull(f.acceptedR))
        }
        f.vendor.effect = { f.vendor.success() }
        assertSame(thrown, failure { f.run() })
        assertEquals(LegacySdkInitInvocationSettlement.Phase.COMMITTED_SUCCESS, f.vendor.settlement().inspect().phase)
        assertNotNull(f.context.lineageHolder.currentLineage()); f.terminal()
    }

    @Test fun exactInvocationOutcomeMethodsAreCalledOnceForReturnAndThrow() {
        for (throws in listOf(false, true)) {
            val f = Fixture(); f.spyAdmission = true
            f.onEnsure = {
                val admission = requireNotNull(f.admission)
                Mockito.doAnswer { call ->
                    val opened = call.callRealMethod() as LegacySdkInitMediationSupport.OpenResult.Opened
                    val invocation = Mockito.spy(opened.invocation); f.invocation = invocation
                    LegacySdkInitMediationSupport.OpenResult.Opened(invocation)
                }.`when`(admission).openInvocation()
            }
            if (throws) f.vendor.effect = { throw IllegalStateException("vendor") }
            assertEquals(if (throws) "VENDOR_THROWN" else "VENDOR_RETURNED", f.run())
            val invocation = requireNotNull(f.invocation)
            Mockito.verify(invocation, Mockito.times(if (throws) 0 else 1)).recordReturned()
            Mockito.verify(invocation, Mockito.times(if (throws) 1 else 0)).recordThrown()
            Mockito.verify(requireNotNull(f.admission), Mockito.times(1)).openInvocation()
            Mockito.verify(requireNotNull(f.admission), Mockito.never()).closeNoEntry()
            f.terminal()
        }
    }

    @Test fun ensureAndVendorRunOutsideProvenanceObservationPresentationHostAndAdmissionMonitors() {
        val f = Fixture()
        f.onEnsure = { f.assertUnlocked() }
        f.vendor.effect = { f.assertUnlocked(); f.vendor.success() }
        assertEquals("VENDOR_RETURNED", f.run())
        assertEquals(listOf("ensure", "vendor"), f.trace); f.terminal()
    }
}
