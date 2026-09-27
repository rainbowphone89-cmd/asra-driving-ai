package com.rainbowphone89.asra.action

import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import com.kakaomobility.knsdk.common.objects.KNPOI
import com.kakaomobility.knsdk.common.util.IntPoint
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance
import com.kakaomobility.knsdk.guidance.knguidance.voiceguide.KNGuide_Voice
import com.kakaomobility.knsdk.trip.kntrip.KNTrip
import com.kakaomobility.knsdk.ui.view.KNNaviView
import com.rainbowphone89.asra.MainActivity
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import java.lang.ref.WeakReference

/** Exercises the private production port through the real P/F/E/H/O ingress, never through vendor entry. */
@RunWith(RobolectricTestRunner::class)
class LegacyGuidanceOriginalAPortTest {
    private fun field(owner: Any, name: String): java.lang.reflect.Field =
        owner.javaClass.getDeclaredField(name).apply { isAccessible = true }
    private fun set(owner: Any, name: String, value: Any?) { field(owner, name).set(owner, value) }
    private fun get(owner: Any, name: String): Any? = field(owner, name).get(owner)
    private fun nested(name: String): Class<*> =
        Class.forName("com.rainbowphone89.asra.MainActivity\$" + name)
    private fun construct(name: String, vararg values: Any): Any {
        val type = nested(name)
        val ctor = type.declaredConstructors.first { it.parameterCount == values.size }
        ctor.isAccessible = true
        return ctor.newInstance(*values)
    }
    private fun <T> mock(c: Class<T>): T = Mockito.mock(c)
    private fun <T> v(x: T) = ActiveGuidanceRead.value(x)

    private inner class Fixture {
        val a = Mockito.mock(MainActivity::class.java, Mockito.CALLS_REAL_METHODS)
        val owner = ActiveGuidanceObservationState("real-original-a-test")
        val w = mock(KNNaviView::class.java)
        val canvas = mock(FrameLayout::class.java)
        val trip = Mockito.mock(KNTrip::class.java, Mockito.CALLS_REAL_METHODS)
        val g = Mockito.mock(KNGuidance::class.java, Mockito.CALLS_REAL_METHODS)
        val poi = Mockito.mock(KNPOI::class.java, Mockito.CALLS_REAL_METHODS)
        val point = Mockito.mock(IntPoint::class.java, Mockito.CALLS_REAL_METHODS)
        val realm = LegacyGuidanceOwnership.isolatedCleanTestRealm()
        val root = requireNotNull(AppWideFactoryAdmission.isolatedTest().beginLegacyRoot(
            AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH))
        val process = LegacyHostGeneration.ProcessOwner()
        val h = process.attach(a, owner)
        val holder = LegacySdkLineageHolder()
        val lineage = requireNotNull(holder.completeSuccess(requireNotNull(holder.admitInit())))
        val viewIdentity = LegacyViewAttachmentIdentity()
        val token: LegacyViewAttachmentIdentity.Token
        val prepared: LegacyGuidancePreparedEvidence
        val claim: LegacyHostGeneration.LaunchClaim
        val bound: LegacyGuidancePreparedEvidence.ClaimBinding
        val pair: Any
        val scope: Any
        val port: LegacyGuidanceHostIngress.OriginalAPort
        var sourceLive = true
        var endpoint: LegacyGuidanceHostIngress? = null
        val status = mock(TextView::class.java)
        val guideButton = mock(Button::class.java)
        val voiceButton = mock(Button::class.java)

        init {
            set(a, "activeGuidanceObservation", owner)
            set(a, "naviView", w)
            set(a, "canvasHost", canvas)
            set(a, "statusView", status)
            set(a, "voiceView", mock(TextView::class.java))
            set(a, "guideButton", guideButton)
            set(a, "voiceButton", voiceButton)
            set(a, "searchButton", mock(Button::class.java))
            set(a, "waypointButton", mock(Button::class.java))
            set(a, "routeOptionButton", mock(Button::class.java))
            set(a, "searchInput", mock(EditText::class.java))
            Mockito.`when`(w.parent).thenReturn(canvas)
            Mockito.`when`(point.x).thenReturn(100)
            Mockito.`when`(point.y).thenReturn(200)
            Mockito.`when`(poi.pos).thenReturn(point)
            Mockito.`when`(trip.goal).thenReturn(poi)
            Mockito.`when`(trip.vias).thenReturn(mutableListOf())
            Mockito.`when`(g.trip).thenReturn(trip)
            Mockito.`when`(trip.useMultiRoute).thenReturn(false)
            assertEquals(LegacyHostGeneration.Result.Applied(Unit), process.markActive(h, a))
            val attempt = viewIdentity.beginAttachment(h, lineage) as LegacyViewAttachmentIdentity.BeginResult.Begun
            token = (viewIdentity.commitAttached(attempt.attempt) as
                LegacyViewAttachmentIdentity.CommitResult.Attached).token
            val early = LegacyGuidancePreparedEvidence.EarlyEvidence(root, process, h,
                holder, lineage, viewIdentity, token)
            prepared = (LegacyGuidancePreparedEvidence.prepare(realm, LegacyGuidanceOwnership.Mode.INIT,
                early) as LegacyGuidancePreparedEvidence.PrepareResult.Prepared).handle
            val expectedPoi = ActiveGuidancePoiObservation(v(100), v(200),
                ActiveGuidanceRead.sdkNull(), ActiveGuidanceRead.sdkNull(),
                v("null"), v("null"), ActiveGuidanceTargetExtensionState.SDK_NULL)
            val launched = process.beginLaunch(h, root, a, owner) { exact ->
                check(exact === owner)
                owner.beginLaunch(expectedPoi, emptyList(), ActiveGuidanceRequestedRouteOptions("R", 0))
            } as LegacyHostGeneration.Result.Applied
            claim = launched.value
            bound = (prepared.bindClaim(claim) as LegacyGuidancePreparedEvidence.ClaimBindResult.Bound).binding
            assertTrue(owner.bindPendingTrip(claim.launchGeneration, trip))
            pair = construct("OriginalPair", prepared.rawCaptureKey, root, claim,
                LegacyGuidanceOwnership.Mode.INIT, WeakReference(w), WeakReference(trip))
            scope = construct("AcceptedLaunchScope", pair)
            set(scope, "active", true)
            set(scope, "composing", true)
            set(a, "originalPairSlot", pair)
            set(a, "acceptedProducerSlot", scope)
            port = construct("LegacyGuidanceOriginalAPort", a, pair) as LegacyGuidanceHostIngress.OriginalAPort
        }

        val source = object : LegacyGuidancePreparedEvidence.AssemblySource {
            override fun capture(expected: LegacyGuidancePreparedEvidence.PreparationView,
                                 binding: LegacyGuidancePreparedEvidence.ClaimBinding,
                                 assemblyClaim: LegacyGuidancePreparedEvidence.AssemblyClaim):
                LegacyGuidancePreparedEvidence.FinalCandidate? =
                if (sourceLive && expected.rawCaptureKey === prepared.rawCaptureKey && binding === bound &&
                    prepared.assemblyStillCurrent(assemblyClaim))
                    LegacyGuidancePreparedEvidence.FinalCandidate(expected, LegacyGuidanceOwnership.Mode.INIT,
                        a, owner, w, trip, g)
                else null
            override fun matches(value: LegacyGuidancePreparedEvidence.FinalCandidate): Boolean =
                sourceLive && value.originalHost === a && value.originalOwner === owner &&
                    value.rawView === w && value.trip === trip && value.guidance === g
            override fun consumeCapture(value: LegacyGuidancePreparedEvidence.FinalCandidate): Boolean {
                if (!matches(value)) return false
                sourceLive = false
                return true
            }
        }

        fun attached(): LegacyGuidanceHostIngress {
            val claim = (prepared.claimAssembly() as LegacyGuidancePreparedEvidence.ClaimResult.Claimed).claim
            val result = LegacyGuidanceHostIngress.compose(prepared, claim, source, port)
            return (result as LegacyGuidanceHostIngress.ComposeResult.Attached).endpoint.also {
                endpoint = it
                set(scope, "composing", false)
            }
        }

        fun started(): LegacyGuidanceHostIngress {
            val e = attached()
            val slots = object : LegacyGuidanceDelegateSlots.SlotPort {
                override val binding = e.weakIngress.binding
                override val proxyKey = e.weakIngress.proxyKey
                private val own = Any()
                private val values = arrayOfNulls<Any>(6)
                override fun matchesOriginal(guidanceIdentity: Any) = guidanceIdentity === g
                override fun read(slot: LegacyGuidanceDelegateEpoch.Slot) =
                    when (val x = values[slot.ordinal]) {
                        null -> LegacyGuidanceDelegateEpoch.Readback.NULL_SLOT
                        own -> LegacyGuidanceDelegateEpoch.Readback.EXACT_OWN
                        else -> LegacyGuidanceDelegateEpoch.Readback.FOREIGN
                    }
                override fun setOwn(slot: LegacyGuidanceDelegateEpoch.Slot) { values[slot.ordinal] = own }
                override fun clearOwn(slot: LegacyGuidanceDelegateEpoch.Slot) { values[slot.ordinal] = null }
            }
            val receipt = (LegacyGuidanceDelegateSlots.install(e, slots) as
                LegacyGuidanceDelegateSlots.InstallResult.Installed).receipt
            assertTrue(LegacyGuidanceDelegateSlots.arm(e, slots, receipt))
            assertTrue(realm.enter(prepared.attempt, e.weakIngress.binding.identity))
            set(scope, "active", false)
            e.weakIngress.guidanceGuideStarted(true, g)
            assertEquals(LegacyGuidanceDelegateEpoch.Start.COMMITTED,
                e.weakIngress.binding.epoch.inspect().start)
            return e
        }
    }

    @Test fun exactPublicationProducerAndDetachAreOneWay() {
        val f = Fixture()
        assertTrue(f.port.isOnOriginalLane())
        assertTrue(f.port.matchesLocal(f.a, f.owner, f.w, f.trip, null, f.prepared.rawCaptureKey))
        assertTrue(f.port.launchProducerCurrent(f.prepared.rawCaptureKey, f.root, f.claim, f.trip,
            LegacyGuidanceOwnership.Mode.INIT))
        val e = f.attached()
        assertSame(e, get(f.a, "endpointPublicationSlot"))
        assertFalse(f.port.publishExact(e, f.prepared.rawCaptureKey))
        set(f.scope, "active", false)
        assertFalse(f.port.launchProducerCurrent(f.prepared.rawCaptureKey, f.root, f.claim, f.trip,
            LegacyGuidanceOwnership.Mode.INIT))
        e.detach(LegacyGuidanceHostIngress.DetachReason.EXPLICIT)
        assertNull(get(f.a, "endpointPublicationSlot"))
        assertFalse(f.port.publishExact(e, f.prepared.rawCaptureKey))
    }

    @Test fun copiedStartObservationAndLocationHaveOnlyScalarOutput() {
        val f = Fixture()
        val e = f.started()
        assertTrue(f.owner.matchesCurrentBoundLaunch(f.claim.launchGeneration, f.trip))
        Mockito.verify(f.w).guidanceGuideStarted(f.g)
        Mockito.verify(f.status).text = "PHASE2 · 실제 길안내 시작됨 · 목적지"
        val loc = mock(com.kakaomobility.knsdk.guidance.knguidance.locationguide.KNGuide_Location::class.java)
        e.weakIngress.guidanceDidUpdateLocation(true, f.g, loc)
        Mockito.verify(f.w).guidanceDidUpdateLocation(f.g, loc)
        assertFalse(e.weakIngress.detached.get())
    }

    @Test fun wrongPairAndReplacementViewDenyBeforeEffects() {
        val f = Fixture()
        assertFalse(f.port.matchesLocal(f.a, f.owner, Any(), f.trip, null, f.prepared.rawCaptureKey))
        val e = f.started()
        val other = mock(KNNaviView::class.java)
        set(f.a, "naviView", other)
        e.weakIngress.guidanceCheckingRouteChange(true, f.g)
        assertTrue(e.weakIngress.detached.get())
        Mockito.verify(f.w, Mockito.never()).guidanceCheckingRouteChange(f.g)
        assertNull(get(f.a, "endpointPublicationSlot"))
    }

    @Test fun voiceQueryAndFinishOnlyForwardToOriginalView() {
        val f = Fixture()
        val e = f.started()
        val voice = mock(KNGuide_Voice::class.java)
        val bytes = mutableListOf(byteArrayOf(1))
        Mockito.`when`(f.w.shouldPlayVoiceGuide(f.g, voice, bytes)).thenReturn(true)
        assertTrue(e.weakIngress.shouldPlayVoiceGuide(true, f.g, voice, bytes))
        e.weakIngress.didFinishPlayVoiceGuide(true, f.g, voice)
        Mockito.verify(f.w).didFinishPlayVoiceGuide(f.g, voice)
        assertEquals(1, bytes.size)
        assertNull(get(f.a, "currentVoiceRevision"))
    }

    @Test fun routeFamiliesUseExactOriginalW() {
        val f = Fixture()
        val e = f.started()
        e.weakIngress.guidanceCheckingRouteChange(true, f.g)
        e.weakIngress.guidanceRouteUnchanged(true, f.g)
        e.weakIngress.guidanceOutOfRoute(true, f.g)
        e.weakIngress.guidanceDidUpdateIndoorRoute(true, f.g, null)
        Mockito.verify(f.w).guidanceCheckingRouteChange(f.g)
        Mockito.verify(f.w).guidanceRouteUnchanged(f.g)
        Mockito.verify(f.w).guidanceOutOfRoute(f.g)
        Mockito.verify(f.w).guidanceDidUpdateIndoorRoute(f.g, null)
    }

    @Test fun voiceWillKeepsOpaqueRevisionAndDoesNotReleaseOnFinish() {
        val f = Fixture()
        val e = f.started()
        val voice = mock(KNGuide_Voice::class.java)
        e.weakIngress.willPlayVoiceGuide(true, f.g, voice)
        val revision = get(f.a, "currentVoiceRevision")
        assertNotNull(revision)
        assertNull(get(f.port, "pendingWillRevision"))
        Mockito.verify(f.w).willPlayVoiceGuide(f.g, voice)
        e.weakIngress.didFinishPlayVoiceGuide(true, f.g, voice)
        assertSame(revision, get(f.a, "currentVoiceRevision"))
    }

    @Test fun productionPortHasNoCheckpointOrPayloadField() {
        val f = Fixture()
        val fields = f.port.javaClass.declaredFields.filter {
            !java.lang.reflect.Modifier.isStatic(it.modifiers) && !it.isSynthetic
        }
        assertEquals(setOf(MainActivity::class.java, nested("OriginalPair"), nested("VoiceRevision")),
            fields.map { it.type }.toSet())
        assertNull(get(f.a, "endpointPublicationSlot"))
    }
}
