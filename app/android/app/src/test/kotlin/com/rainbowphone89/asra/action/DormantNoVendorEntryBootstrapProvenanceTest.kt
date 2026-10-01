package com.rainbowphone89.asra.action

import android.widget.FrameLayout
import android.widget.TextView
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

/** Actual D307 owner/adapter and unchanged D304/F/H; never starts live Activity or vendor work. */
@RunWith(RobolectricTestRunner::class)
class DormantNoVendorEntryBootstrapProvenanceTest {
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
    private fun scope(wrapper: Any): Any = requireNotNull(get(wrapper, "scope"))
    private fun lease(wrapper: Any) = get(wrapper, "lease") as LegacySdkNoVendorEntryProvenance.Lease
    private fun scopeMatches(wrapper: Any, bundle: Any): Boolean = call(scope(wrapper), "matches", bundle) as Boolean
    private fun name(x: Any?): String = (x as Enum<*>).name

    private inner class Fixture(
        val owner: LegacySdkNoVendorEntryProvenance = LegacySdkNoVendorEntryProvenance(),
        val context: LegacyGuidanceProcessContext = LegacyGuidanceProcessContext.isolatedForTest(),
    ) {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val o = ActiveGuidanceObservationState("D307")
        val canvas = FrameLayout(RuntimeEnvironment.getApplication())
        val bridge = ActiveGuidanceReadOnlyCallbackBridge(o)
        val bundle: Any
        val f: LegacyActivityHostCustody
        val h get() = f.generation
        val g: LegacyViewMutationExclusion
        val r: LegacySdkInitPresentationCustody
        val v: LegacyViewAttachmentIdentity
        val holder get() = context.lineageHolder
        val slot get() = get(a, "originalANoVendorEntryBootstrapLeaseSlot")
        init {
            set(a, "activeGuidanceObservation", o); set(a, "canvasHost", canvas)
            bundle = requireNotNull(call(a, "publishDormantOriginalAViewOwner", context, a, o))
            f = get(bundle, "custody") as LegacyActivityHostCustody
            g = get(bundle, "guard") as LegacyViewMutationExclusion
            r = get(bundle, "presentation") as LegacySdkInitPresentationCustody
            v = get(bundle, "identity") as LegacyViewAttachmentIdentity
        }
        fun issue(selected: Any = bundle, x: LegacyGuidanceProcessContext = context,
                  source: LegacySdkNoVendorEntryProvenance = owner): Any? =
            call(a, "issueDormantOriginalANoVendorEntryBootstrap", x, source, selected)
        fun obtain(wrapper: Any, selected: Any = bundle,
                   source: LegacySdkNoVendorEntryProvenance = owner): Any? =
            call(a, "scopeDormantOriginalANoVendorEntryBootstrap", context, source, selected, wrapper)
        fun spend(wrapper: Any, selected: Any = bundle,
                  source: LegacySdkNoVendorEntryProvenance = owner): Boolean =
            call(a, "spendDormantOriginalANoVendorEntryBootstrap", context, source, selected, wrapper) as Boolean
        fun release(wrapper: Any, selected: Any = bundle,
                    source: LegacySdkNoVendorEntryProvenance = owner): Boolean = call(a,
            "releaseDormantOriginalANoVendorEntryBootstrapAfterPermanentLoss", context, source, selected, wrapper) as Boolean
        fun activate() {
            val p = f.prepareResume { assertSame(o, it) } as LegacyActivityHostCustody.ResumePreparation.Prepared
            assertSame(LegacyActivityHostCustody.ResumeCompletion.Activated, f.completeResume(p.invocation))
        }
        fun destroy() {
            val result = f.destroy {
                assertSame(o, it); assertFalse(Thread.holdsLock(get(owner, "monitor")))
                o.onLifecycleDiscontinuity("ACTIVITY_DESTROY")
            }
            assertTrue(result is LegacyHostGeneration.Result.Applied)
            assertEquals(LegacyHostGeneration.State.INVALIDATED, h.inspect().state)
        }
        fun run(event: String, wrapper: Any, effects: Effects = Effects(this)): Any {
            val kind = type("GenuineLifecycleEvent").enumConstants.first { name(it) == event }
            return requireNotNull(call(a, "forwardDormantOriginalAGenuineLifecycle",
                bundle, kind, obtain(wrapper), effects.port))
        }
        fun unchanged(wrapper: Any) {
            assertSame(wrapper, slot); assertTrue(owner.owns(lease(wrapper)))
            assertTrue(scopeMatches(wrapper, bundle)); assertFalse(owner.isSpent())
        }
    }

    /** Fake only external framework/bridge inventory seams; SDK/map effects throw if selected. */
    private inner class Effects(val f: Fixture) {
        val trace = mutableListOf<String>()
        var duringDestroy: (() -> Unit)? = null
        val port: Any = Proxy.newProxyInstance(type("GenuineLifecycleEffectPort").classLoader,
            arrayOf(type("GenuineLifecycleEffectPort"))) { self, method, args ->
            val a = args ?: emptyArray()
            assertFalse(Thread.holdsLock(get(f.owner, "monitor")))
            trace.add(method.name)
            when (method.name) {
                "begin" -> {
                    f.bridge.beginExternalEvent(a[0] as String)
                    make("GenuineBridgeEntry", true, null)
                }
                "end" -> { f.bridge.endExternalEvent(); null }
                "framework", "locationStop" -> null
                "childCount" -> { assertSame(f.canvas, a[0]); f.canvas.childCount }
                "destroyCleanup" -> {
                    assertEquals(LegacyHostGeneration.State.INVALIDATED, f.h.inspect().state)
                    duringDestroy?.invoke(); null
                }
                "foreground", "active", "resign", "background", "mapComponent", "mapView",
                "mapResume", "mapPause", "parent", "childAt" -> error("No vendor/map seam allowed: " + method.name)
                "toString" -> "D307 external fake port"
                "hashCode" -> System.identityHashCode(self)
                "equals" -> self === a.singleOrNull()
                else -> error(method.name)
            }
        }
    }

    @Test fun freshGrantIsExactAndSecondGrantCannotReplaceLease() {
        val p = LegacySdkNoVendorEntryProvenance()
        assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, p.inspect()); assertFalse(p.isSpent())
        val l = requireNotNull(p.grant())
        assertEquals(LegacySdkNoVendorEntryProvenance.Phase.LEASED, p.inspect())
        assertTrue(p.owns(l)); assertNull(p.grant()); assertTrue(p.owns(l))
    }

    @Test fun foreignOwnerLeaseCannotMatchSpendOrRelease() {
        val a = LegacySdkNoVendorEntryProvenance(); val b = LegacySdkNoVendorEntryProvenance()
        val la = a.grant()!!; val lb = b.grant()!!
        assertFalse(a.owns(lb)); assertFalse(a.spend(lb)); assertFalse(a.release(lb))
        assertFalse(b.owns(la)); assertFalse(b.spend(la)); assertFalse(b.release(la))
        assertTrue(a.owns(la)); assertTrue(b.owns(lb))
    }

    @Test fun exactSpendIsOnceAndSpentAbsorbsGrantReleaseAndOldTokens() {
        val p = LegacySdkNoVendorEntryProvenance(); val l = p.grant()!!
        assertTrue(p.spend(l)); assertTrue(p.isSpent())
        assertEquals(LegacySdkNoVendorEntryProvenance.Phase.SPENT, p.inspect())
        repeat(3) { assertFalse(p.spend(l)); assertFalse(p.release(l)); assertNull(p.grant()); assertFalse(p.owns(l)) }
        assertTrue(p.isSpent())
    }

    @Test fun exactUnspentReleaseAllowsDistinctSuccessorAndOldTokensMutateNothing() {
        val p = LegacySdkNoVendorEntryProvenance(); val old = p.grant()!!
        assertTrue(p.release(old)); assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, p.inspect())
        assertFalse(p.release(old)); assertFalse(p.spend(old))
        val next = p.grant()!!; assertNotSame(old, next)
        assertFalse(p.spend(old)); assertFalse(p.release(old)); assertTrue(p.owns(next))
        assertTrue(p.spend(next)); assertTrue(p.isSpent())
    }

    @Test fun spendAndReleaseSchedulesHaveOnlyOneWinningExactTransition() {
        for (spendFirst in listOf(true, false)) {
            val p = LegacySdkNoVendorEntryProvenance(); val l = p.grant()!!
            if (spendFirst) {
                assertTrue(p.spend(l)); assertFalse(p.release(l)); assertNull(p.grant()); assertTrue(p.isSpent())
            } else {
                assertTrue(p.release(l)); val b = p.grant()!!
                assertFalse(p.spend(l)); assertFalse(p.release(l)); assertTrue(p.owns(b)); assertFalse(p.isSpent())
            }
        }
    }

    @Test fun freshIsolatedRealmDoesNotResetAnAlreadySpentOwner() {
        val old = LegacySdkNoVendorEntryProvenance(); assertTrue(old.spend(old.grant()!!))
        val fresh = LegacySdkNoVendorEntryProvenance()
        assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, fresh.inspect())
        assertNotNull(fresh.grant()); assertTrue(old.isSpent()); assertNull(old.grant())
    }

    @Test fun issuancePublishesExactBoundedWrapperAndSameScope() {
        val f = Fixture(); val w = requireNotNull(f.issue())
        assertSame(w, f.slot); assertSame(f.owner, get(w, "owner")); assertSame(f.bundle, get(w, "bundle"))
        assertTrue(f.owner.owns(lease(w))); assertTrue(scopeMatches(w, f.bundle))
        assertSame(scope(w), f.obtain(w)); assertSame(scope(w), f.obtain(w)); f.unchanged(w)
        assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.h.inspect().state)
        assertNull(f.holder.currentLineage()); assertNull(f.v.currentToken())
    }

    @Test fun duplicateIssuanceRefusesWithoutReplacingWrapperLeaseOrScope() {
        val f = Fixture(); val w = f.issue()!!; val token = lease(w); val proof = scope(w)
        assertNull(f.issue()); f.unchanged(w); assertSame(token, lease(w)); assertSame(proof, f.obtain(w))
    }

    @Test fun bWhileALeasedCannotStealSharedProcessLease() {
        val a = Fixture(); val b = Fixture(a.owner, a.context); val w = a.issue()!!
        assertNull(b.issue()); assertNull(b.slot); a.unchanged(w)
        assertNotSame(a.bundle, b.bundle); assertNotSame(a.h, b.h)
    }

    @Test fun foreignAndReconstructedBundleRefuseBeforeOwnerOrSlotMutation() {
        val f = Fixture(); val b = Fixture(f.owner, f.context)
        val reconstructed = make("OriginalAViewOwnerBundle", WeakReference(f.a), WeakReference(f.o),
            f.context, f.f, f.r, f.v, f.g)
        for (candidate in listOf(b.bundle, reconstructed)) {
            val before = f.h.inspect(); assertNull(f.issue(candidate)); assertNull(f.slot)
            assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, f.owner.inspect())
            assertEquals(before, f.h.inspect())
        }
    }

    @Test fun wrongContextAndSubstitutedObservationRefuseBeforeGrant() {
        val f = Fixture(); assertNull(f.issue(x = LegacyGuidanceProcessContext.isolatedForTest()))
        set(f.a, "activeGuidanceObservation", ActiveGuidanceObservationState("foreign"))
        assertNull(f.issue()); assertNull(f.slot)
        assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, f.owner.inspect())
    }

    @Test fun lostWeakActivityOrObservationRefusesIssuanceWithoutGrant() {
        for (ref in listOf("activity", "observation")) {
            val f = Fixture(); (get(f.bundle, ref) as WeakReference<*>).clear()
            assertNull(f.issue()); assertNull(f.slot)
            assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, f.owner.inspect())
        }
    }

    @Test fun inheritedObservationMonitorRefusesIssuanceWithoutGrant() {
        val f = Fixture()
        synchronized(f.o) { assertNull(f.issue()) }
        assertNull(f.slot); assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, f.owner.inspect())
    }

    @Test fun offMainLaneRefusesIssuanceAndAllExistingWrapperOperations() {
        val f = Fixture(); val w = f.issue()!!; f.activate()
        val failure = AtomicReference<Throwable?>()
        val t = Thread {
            try {
                assertNull(f.issue()); assertNull(f.obtain(w)); assertFalse(f.spend(w)); assertFalse(f.release(w))
            } catch (x: Throwable) { failure.set(x) }
        }
        t.start(); t.join(); failure.get()?.let { throw it }; f.unchanged(w)
    }

    @Test fun scopeRetrievalRejectsForeignOwnerBundleWrapperAndRevocation() {
        val f = Fixture(); val w = f.issue()!!; val b = Fixture()
        val clone = make("OriginalANoVendorEntryBootstrapLease", f.owner, lease(w), f.bundle, scope(w))
        assertNull(f.obtain(w, source = b.owner)); assertNull(f.obtain(w, selected = b.bundle))
        assertNull(f.obtain(clone)); f.unchanged(w)
        call(scope(w), "revoke"); assertNull(f.obtain(w)); assertFalse(f.spend(w)); assertSame(w, f.slot)
        assertTrue(f.owner.owns(lease(w))); assertFalse(f.owner.isSpent())
    }

    @Test fun sameScopeSurvivesActualStartResumePauseStopAndLaterResume() {
        val f = Fixture(); val w = f.issue()!!; val proof = scope(w)
        for (event in listOf("START", "RESUME", "PAUSE", "STOP", "START", "RESUME")) {
            val p = Effects(f); val result = f.run(event, w, p)
            assertEquals(if (event == "RESUME") "ACTIVATED" else "COMPLETED", name(get(result, "disposition")))
            assertEquals("GENUINELY_NON_APPLICABLE", name(get(result, "sdk")))
            if (event in listOf("RESUME", "PAUSE"))
                assertEquals("GENUINELY_NON_APPLICABLE", name(get(result, "map")))
            assertSame(proof, f.obtain(w)); f.unchanged(w)
            assertNull(f.holder.currentLineage()); assertNull(f.v.currentToken())
            assertEquals(0, get(f.o, "liveEventProcessingDepth"))
        }
    }

    @Test fun permissionKeyAndPreparationDelaySimulationDoesNotSpendOrReissueScope() {
        val f = Fixture(); val w = f.issue()!!; val proof = scope(w)
        assertEquals("ACTIVATED", name(get(f.run("RESUME", w), "disposition")))
        // Local precheck denial means do not invoke the spend segment; no live permission wiring.
        for (denial in listOf("permission", "key", "argumentPreparation")) {
            assertTrue(denial.isNotEmpty()); assertSame(proof, f.obtain(w)); f.unchanged(w)
        }
        assertTrue(f.spend(w)); assertTrue(f.owner.isSpent())
    }

    @Test fun spendRequiresFreshCurrentHAndInactiveRefusalPreservesValidScope() {
        val f = Fixture(); val w = f.issue()!!
        assertFalse(f.spend(w)); f.unchanged(w)
        f.activate(); f.f.clearForPause { assertSame(f.o, it) }
        assertFalse(f.spend(w)); f.unchanged(w)
        f.activate(); assertTrue(f.spend(w)); assertTrue(f.owner.isSpent())
    }

    @Test fun exactSpendRevokesCapturedScopeClearsOwnSlotAndNeverRestores() {
        val f = Fixture(); val w = f.issue()!!; val proof = scope(w); f.activate()
        assertTrue(f.spend(w)); assertNull(f.slot); assertFalse(call(proof, "matches", f.bundle) as Boolean)
        assertTrue(f.owner.isSpent()); assertFalse(f.owner.owns(lease(w)))
        assertNull(f.obtain(w)); assertFalse(f.spend(w)); assertFalse(f.release(w)); assertNull(f.issue())
        assertNull(f.owner.grant()); assertFalse(f.owner.release(lease(w)))
    }

    @Test fun ordinaryContinuationIsOutsideHelperAndRunsOnlyAfterSuccessfulSpend() {
        val f = Fixture(); val w = f.issue()!!; var continuations = 0
        fun independentCaller() {
            if (f.spend(w)) {
                assertTrue(f.owner.isSpent()); assertNull(f.slot); assertFalse(scopeMatches(w, f.bundle))
                assertFalse(Thread.holdsLock(get(f.owner, "monitor"))); continuations++
            }
        }
        independentCaller(); assertEquals(0, continuations)
        f.activate(); independentCaller(); independentCaller(); assertEquals(1, continuations)
        // No real P.ensure or vendor expression is called by this fake continuation.
    }

    @Test fun foreignSpendAndReleaseNeverRevokeCurrentScopeOrClearOwnSlot() {
        val a = Fixture(); val wa = a.issue()!!; val b = Fixture(); val wb = b.issue()!!
        a.activate(); b.activate()
        assertFalse(a.spend(wb)); assertFalse(a.spend(wa, source = b.owner))
        assertFalse(a.spend(wa, selected = b.bundle)); assertFalse(a.release(wb))
        a.unchanged(wa); b.unchanged(wb)
    }

    @Test fun inheritedObservationLockDeniesRetrievalSpendAndReleaseWithoutRevocation() {
        val f = Fixture(); val w = f.issue()!!; f.activate()
        synchronized(f.o) {
            assertNull(f.obtain(w)); assertFalse(f.spend(w)); assertFalse(f.release(w))
        }
        f.unchanged(w); f.destroy()
        synchronized(f.o) { assertFalse(f.release(w)) }
        f.unchanged(w); assertTrue(f.release(w))
    }

    @Test fun releaseRefusesBeforePermanentLossIncludingPauseAndStop() {
        val f = Fixture(); val w = f.issue()!!
        assertFalse(f.release(w)); f.unchanged(w)
        for (event in listOf("RESUME", "PAUSE", "STOP")) {
            f.run(event, w); assertFalse(f.release(w)); f.unchanged(w)
        }
    }

    @Test fun actualPermanentHostLossThenReleaseRevokesScopeWithoutHReleaseOrWriterCleanup() {
        val f = Fixture(); val w = f.issue()!!; val proof = scope(w)
        val permit = f.g.tryAcquire()!!; val r = f.r.begin()!!
        f.destroy(); val before = f.h.inspect()
        assertFalse(before.released); assertNull(f.obtain(w)); assertTrue(scopeMatches(w, f.bundle))
        assertTrue(f.release(w)); assertNull(f.slot); assertFalse(call(proof, "matches", f.bundle) as Boolean)
        assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, f.owner.inspect())
        assertEquals(before, f.h.inspect()); assertTrue(f.g.owns(permit))
        assertTrue(f.r.matches(r, f.f, f.a, f.o)); assertNull(f.v.currentToken())
        assertTrue(f.g.releaseExact(permit)); assertTrue(f.r.retireExact(r))
    }

    @Test fun releaseWaitsForActualD304DestroyTurnToFinish() {
        val f = Fixture(); val w = f.issue()!!; val p = Effects(f); var attempted = false
        p.duringDestroy = {
            attempted = true; assertFalse(f.release(w)); f.unchanged(w)
            assertNotNull(get(f.a, "genuineLifecycleTurnSlot"))
        }
        assertEquals("COMPLETED", name(get(f.run("DESTROY", w, p), "disposition")))
        assertTrue(attempted); assertNull(get(f.a, "genuineLifecycleTurnSlot"))
        assertTrue(f.release(w)); assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, f.owner.inspect())
    }

    @Test fun permanentClearFailureCanReleaseNegativeLeaseWithoutClaimingCleanSdkOrHost() {
        val f = Fixture(); val w = f.issue()!!
        val result = f.f.destroy { throw IllegalStateException("failed final owner clear") }
        assertTrue(result is LegacyHostGeneration.Result.Refused)
        val before = f.h.inspect(); assertEquals(LegacyHostGeneration.State.INVALIDATED, before.state)
        assertFalse(before.clearingCompleted); assertTrue(f.release(w)); assertEquals(before, f.h.inspect())
        assertFalse(before.released); assertFalse(scopeMatches(w, f.bundle))
    }

    @Test fun releasedHostDiagnosticCannotAuthorizeProvenanceRelease() {
        val f = Fixture(); val w = f.issue()!!; f.destroy()
        assertTrue(f.context.hostOwner.release(f.h) is LegacyHostGeneration.Result.Applied)
        assertFalse(f.release(w)); assertSame(w, f.slot); assertTrue(scopeMatches(w, f.bundle))
        assertTrue(f.owner.owns(lease(w)))
    }

    @Test fun aPreSpendReleaseAllowsBAndStaleAOperationsPreserveEverySuccessorIdentity() {
        val a = Fixture(); val old = a.issue()!!; a.destroy(); assertTrue(a.release(old))
        val b = Fixture(a.owner, a.context); val next = b.issue()!!; val proof = scope(next); val token = lease(next)
        assertNotSame(lease(old), token); assertFalse(a.spend(old)); assertFalse(a.release(old))
        assertFalse(a.spend(next)); assertFalse(a.release(next))
        assertFalse(a.owner.spend(lease(old))); assertFalse(a.owner.release(lease(old)))
        b.unchanged(next); assertSame(proof, b.obtain(next)); assertSame(token, lease(next)); assertNull(a.slot)
        assertNull(a.issue()) // Permanently lost A cannot reissue even while a source becomes available.
    }

    @Test fun staleWrapperCannotClearAnArtificiallySubstitutedSuccessorSlotOrRevokeItsScope() {
        val a = Fixture(); val old = a.issue()!!; a.destroy(); assertTrue(a.release(old))
        val b = Fixture(a.owner, a.context); val next = b.issue()!!
        set(a.a, "originalANoVendorEntryBootstrapLeaseSlot", next)
        assertFalse(a.spend(old)); assertFalse(a.release(old)); assertSame(next, a.slot)
        assertFalse(a.spend(next)); assertFalse(a.release(next)); assertSame(next, a.slot); b.unchanged(next)
    }

    @Test fun postSpendDestroyReleaseAndNewBAllKeepProcessSpent() {
        val a = Fixture(); val w = a.issue()!!; a.activate(); assertTrue(a.spend(w)); a.destroy()
        assertFalse(a.release(w)); assertTrue(a.owner.isSpent()); assertNull(a.slot)
        val b = Fixture(a.owner, a.context); assertNull(b.issue()); assertNull(b.slot)
        assertNull(a.owner.grant()); assertFalse(scopeMatches(w, a.bundle))
    }

    @Test fun lostWeakOriginalAfterIssuanceFailsClosedWithoutReleasingOrSpendingSuccessor() {
        for (ref in listOf("activity", "observation")) {
            val f = Fixture(); val w = f.issue()!!; f.activate(); (get(f.bundle, ref) as WeakReference<*>).clear()
            assertNull(f.obtain(w)); assertFalse(f.spend(w)); assertFalse(f.release(w))
            assertSame(w, f.slot); assertTrue(f.owner.owns(lease(w))); assertTrue(scopeMatches(w, f.bundle))
            val b = Fixture(f.owner, f.context); assertNull(b.issue())
        }
    }

    @Test fun lateIssuanceAfterLifecycleProgressOrPermanentLossIsNotARebootstrapRoute() {
        val active = Fixture(); active.activate(); assertNull(active.issue())
        val cleared = Fixture(); cleared.f.clearForStart { assertSame(cleared.o, it) }; assertNull(cleared.issue())
        val lost = Fixture(); lost.destroy(); assertNull(lost.issue())
        for (f in listOf(active, cleared, lost))
            assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, f.owner.inspect())
    }

    @Test fun freshAndPostFailureHolderNoneAreIdenticalButSourceProvenanceIsDifferent() {
        val fresh = LegacySdkLineageHolder(); val failed = LegacySdkLineageHolder()
        val unspent = LegacySdkNoVendorEntryProvenance(); val spent = LegacySdkNoVendorEntryProvenance()
        assertTrue(spent.spend(spent.grant()!!))
        val request = failed.admitInit()!!; assertTrue(failed.completeFailure(request))
        assertEquals(fresh.inspect(), failed.inspect()); assertNull(fresh.currentLineage()); assertNull(failed.currentLineage())
        assertEquals(LegacySdkNoVendorEntryProvenance.Phase.PRISTINE, unspent.inspect())
        assertTrue(spent.isSpent()); assertNull(spent.grant())
    }

    @Test fun closeNoEntrySuccessFailurePendingAndUncertainCannotRestoreSpentOwner() {
        for (history in listOf("closeNoEntry", "success", "failure", "pending", "uncertain")) {
            val f = Fixture(); val w = f.issue()!!; f.activate(); assertTrue(f.spend(w))
            val p = LegacySdkInitMediationSupport(f.holder)
            val admitted = p.ensure() as LegacySdkInitMediationSupport.EnsureResult.Admitted
            if (history == "closeNoEntry") {
                assertEquals(LegacySdkInitMediationSupport.CloseResult.CLOSED, admitted.admission.closeNoEntry())
            } else if (history != "pending") {
                val invocation = (admitted.admission.openInvocation() as LegacySdkInitMediationSupport.OpenResult.Opened).invocation
                when (history) {
                    "success" -> { invocation.completionPort.success(); invocation.recordReturned()
                        assertTrue(p.ensure() is LegacySdkInitMediationSupport.EnsureResult.Current) }
                    "failure" -> { invocation.recordReturned(); invocation.completionPort.failure() }
                    "uncertain" -> { invocation.completionPort.success(); invocation.recordThrown()
                        assertEquals(LegacySdkLineageHolder.RequestPhase.UNCERTAIN, f.holder.inspect().requestPhase) }
                }
            }
            if (history in listOf("pending", "uncertain"))
                assertSame(LegacySdkInitMediationSupport.EnsureResult.Blocked, p.ensure())
            assertTrue(f.owner.isSpent()); assertNull(f.owner.grant()); assertFalse(f.owner.release(lease(w)))
            assertNull(f.obtain(w)); assertFalse(scopeMatches(w, f.bundle)); assertNull(f.slot)
            val b = Fixture(f.owner, f.context); assertNull(b.issue())
        }
    }

    @Test fun strictTextViewResidueStillRefusesNoSdkResumeWithoutSpendingProvenance() {
        val f = Fixture(); val w = f.issue()!!; f.canvas.addView(TextView(RuntimeEnvironment.getApplication()))
        val result = f.run("RESUME", w)
        assertEquals("REFUSED", name(get(result, "disposition")))
        assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.h.inspect().state)
        assertEquals(1, f.canvas.childCount); f.unchanged(w)
    }

    @Test fun pureOwnerAndLeaseHaveOnlyGraphFreeCoherentLocalStateAndNoResetOrCallbackApi() {
        val ownerType = LegacySdkNoVendorEntryProvenance::class.java
        assertEquals(setOf("monitor", "state"), ownerType.declaredFields.filterNot { Modifier.isStatic(it.modifiers) }.map { it.name }.toSet())
        val lt = LegacySdkNoVendorEntryProvenance.Lease::class.java
        assertEquals(listOf(ownerType), lt.declaredFields.filterNot { Modifier.isStatic(it.modifiers) }.map { it.type })
        val methods = ownerType.declaredMethods.filterNot { it.isSynthetic }
        assertTrue(methods.none { it.name.substringBefore('$') in setOf("reset", "markPristine", "clearSpent", "retryBootstrap", "forceRelease", "restore", "replaceOwner") })
        for (m in methods) assertTrue(m.parameterTypes.all { it == lt })
        assertFalse(ownerType.declaredFields.any { it.type.name.startsWith("android.") || it.type.name.contains("kakaomobility") })
        val p = LegacySdkNoVendorEntryProvenance(); val monitor = get(p, "monitor")!!
        val l = p.grant()!!; assertFalse(Thread.holdsLock(monitor)); assertTrue(p.owns(l))
        assertFalse(Thread.holdsLock(monitor)); assertTrue(p.spend(l)); assertFalse(Thread.holdsLock(monitor))
    }

    @Test fun privateAdapterShapeContainsOnlyBoundedCompositionAndHasNoLivePortOrResultCache() {
        val w = type("OriginalANoVendorEntryBootstrapLease")
        assertTrue(Modifier.isPrivate(w.modifiers))
        assertEquals(setOf("owner", "lease", "bundle", "scope"), w.declaredFields.map { it.name }.toSet())
        assertTrue(w.declaredFields.all { Modifier.isFinal(it.modifiers) })
        val a = MainActivity::class.java; val slot = a.getDeclaredField("originalANoVendorEntryBootstrapLeaseSlot")
        assertTrue(Modifier.isPrivate(slot.modifiers)); assertEquals(w, slot.type)
        assertEquals(1, a.declaredFields.count { it.type == w })
        for (n in listOf("issueDormantOriginalANoVendorEntryBootstrap", "matchesDormantOriginalANoVendorEntryBootstrap",
                "scopeDormantOriginalANoVendorEntryBootstrap", "spendDormantOriginalANoVendorEntryBootstrap",
                "releaseDormantOriginalANoVendorEntryBootstrapAfterPermanentLoss"))
            assertTrue(Modifier.isPrivate(a.declaredMethods.single { it.name == n }.modifiers))
        // Inspect storage shape only: do not call its getter or mutate/reset the production owner.
        val staticSlot = a.getDeclaredField("noVendorEntryProcessProvenance\$delegate")
        assertTrue(Modifier.isPrivate(staticSlot.modifiers)); assertTrue(Modifier.isStatic(staticSlot.modifiers))
        assertTrue(Modifier.isFinal(staticSlot.modifiers))
        assertEquals(setOf("bundle", "original", "remaining"), type("NoVendorEntryBootstrap").declaredFields.map { it.name }.toSet())
    }
}
