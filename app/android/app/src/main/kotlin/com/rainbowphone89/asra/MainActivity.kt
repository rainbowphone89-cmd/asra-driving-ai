package com.rainbowphone89.asra

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.text.InputType
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.kakaomobility.knsdk.KNLanguageType
import com.kakaomobility.knsdk.common.util.MBR
import com.kakaomobility.knsdk.common.util.IntPoint
import com.kakaomobility.knsdk.common.util.DoublePoint
import com.kakaomobility.knsdk.KNCarFuel
import com.kakaomobility.knsdk.KNRoutePriority
import com.kakaomobility.knsdk.KNSearchReqType
import com.kakaomobility.knsdk.KNSDK
import com.kakaomobility.knsdk.common.gps.WGS84ToKATEC
import com.kakaomobility.knsdk.common.objects.KNError
import com.kakaomobility.knsdk.common.objects.KNPOI
import com.kakaomobility.knsdk.map.knmaprenderer.objects.KNMapCameraUpdate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance
import com.kakaomobility.knsdk.guidance.knguidance.KNDriveGuidance
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_CitsGuideDelegate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_GuideStateDelegate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_LocationGuideDelegate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_RouteGuideDelegate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_SafetyGuideDelegate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_VoiceGuideDelegate
import com.kakaomobility.knsdk.guidance.knguidance.KNGuideRouteChangeReason
import com.kakaomobility.knsdk.guidance.knguidance.citsguide.KNGuide_Cits
import com.kakaomobility.knsdk.guidance.knguidance.common.KNLocation
import com.kakaomobility.knsdk.guidance.knguidance.locationguide.KNGuide_Location
import com.kakaomobility.knsdk.guidance.knguidance.routeguide.KNGuide_Route
import com.kakaomobility.knsdk.guidance.knguidance.routeguide.objects.KNMultiRouteInfo
import com.kakaomobility.knsdk.guidance.knguidance.safetyguide.KNGuide_Safety
import com.kakaomobility.knsdk.guidance.knguidance.safetyguide.objects.KNSafety
import com.kakaomobility.knsdk.guidance.knguidance.voiceguide.KNGuide_Voice
import com.kakaomobility.knsdk.trip.kntrip.knroute.KNRoute
import com.kakaomobility.knsdk.ui.view.KNNaviView
import com.rainbowphone89.asra.action.EmptyFuelReachabilityPolicyRegistry
import com.rainbowphone89.asra.action.ActiveGuidanceLocationObservation
import com.rainbowphone89.asra.action.AppWideFactoryAdmission
import com.rainbowphone89.asra.action.LegacyGuidanceHostIngress
import com.rainbowphone89.asra.action.LegacyGuidanceDelegateEpoch
import com.rainbowphone89.asra.action.LegacyGuidanceDelegateProxy
import com.rainbowphone89.asra.action.LegacyGuidanceDelegateSlots
import com.rainbowphone89.asra.action.LegacyGuidanceSdkInitEntry
import com.rainbowphone89.asra.action.LegacyGuidanceSdkSlotPort
import com.rainbowphone89.asra.action.LegacyGuidanceSdkRecovery
import com.rainbowphone89.asra.action.LegacyGuidanceFirstStartAssociation
import com.rainbowphone89.asra.action.LegacyGuidanceOwnership
import com.rainbowphone89.asra.action.LegacyGuidancePreparedEvidence
import com.rainbowphone89.asra.action.LegacyHostGeneration
import com.rainbowphone89.asra.action.CurrentLocationMapBootstrap
import com.rainbowphone89.asra.action.MvpVoiceNavigationSession
import com.rainbowphone89.asra.action.ForegroundVoiceController
import com.rainbowphone89.asra.action.LegacySdkInitCompletionNotifications
import com.rainbowphone89.asra.action.LegacySdkLineageHolder
import com.rainbowphone89.asra.action.LegacySdkNoVendorEntryProvenance
import com.rainbowphone89.asra.action.LegacyViewAttachmentIdentity
import com.rainbowphone89.asra.action.LegacyActivityHostCustody
import com.rainbowphone89.asra.action.LegacyGuidanceProcessContext
import com.rainbowphone89.asra.action.LegacySdkInitPresentationCustody
import com.rainbowphone89.asra.action.LegacySdkInitMediationSupport
import com.rainbowphone89.asra.action.LegacyViewMutationExclusion
import com.rainbowphone89.asra.action.LegacyTerminalSettlementAdapter
import com.rainbowphone89.asra.action.ActiveGuidanceConfigurationObservation
import com.rainbowphone89.asra.action.ActiveGuidanceObservationState
import com.rainbowphone89.asra.action.ActiveGuidancePoiObservation
import com.rainbowphone89.asra.action.ActiveGuidanceRead
import com.rainbowphone89.asra.action.ActiveGuidanceReadState
import com.rainbowphone89.asra.action.ActiveGuidanceReadOnlyCallbackBridge
import com.rainbowphone89.asra.action.ActiveGuidanceRemainingObservation
import com.rainbowphone89.asra.action.ActiveGuidanceRequestedRouteOptions
import com.rainbowphone89.asra.action.ActiveGuidanceRouteConfigurationProjection
import com.rainbowphone89.asra.action.ActiveGuidanceSdkObservation
import com.rainbowphone89.asra.action.ActiveGuidanceTargetExtensionState
import com.rainbowphone89.asra.action.FuelContinuityState
import com.rainbowphone89.asra.action.FuelInputEvidenceGate
import com.rainbowphone89.asra.action.FuelInputSession
import com.rainbowphone89.asra.action.FuelInputSnapshot
import com.rainbowphone89.asra.action.FuelReachabilityContextSession
import com.rainbowphone89.asra.action.FuelReachabilityEvaluation
import com.rainbowphone89.asra.action.FuelReachabilityEvaluationInput
import com.rainbowphone89.asra.action.FuelReachabilityEvaluator
import com.rainbowphone89.asra.action.FuelReachabilityInvalidationReason
import com.rainbowphone89.asra.action.LocalVoiceActionParser
import com.rainbowphone89.asra.action.LocalVoiceConfirmationParser
import com.rainbowphone89.asra.action.ModelInterpreterClient
import com.rainbowphone89.asra.action.ScenarioAdapter
import com.rainbowphone89.asra.action.ScenarioEvidenceBroker
import com.rainbowphone89.asra.action.ScenarioEvidenceBundle
import com.rainbowphone89.asra.action.ScenarioEvidenceRequirement
import com.rainbowphone89.asra.action.ScenarioExecutionPlanner
import com.rainbowphone89.asra.action.VoiceAction
import com.rainbowphone89.asra.action.VoiceActionType
import com.rainbowphone89.asra.action.VoiceActionValidator
import com.rainbowphone89.asra.action.VoiceConfirmationDecision
import com.rainbowphone89.asra.evidence.PublicRestroomEvidenceProvider
import com.rainbowphone89.asra.evidence.PublicRestroomEvidenceResult
import com.rainbowphone89.asra.location.CanonicalLocation
import com.rainbowphone89.asra.location.DeviceLocationController
import com.rainbowphone89.asra.search.DrivingEtaCandidate
import com.rainbowphone89.asra.search.KakaoDrivingEtaClient
import com.rainbowphone89.asra.search.KakaoLocalSearchClient
import com.rainbowphone89.asra.search.PlaceCandidate
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.lang.ref.WeakReference
import java.util.UUID

private data class ToiletEvidenceCandidate(
    val scored: DrivingEtaCandidate,
    val evidence: ScenarioEvidenceBundle,
    val officialEvidence: PublicRestroomEvidenceResult,
)

private data class ToiletScenarioResolution(
    val ranked: List<DrivingEtaCandidate>,
    val assessed: List<ToiletEvidenceCandidate>,
    val localityLabel: String,
    val officialLocalRows: Int,
    val officialOpenRows: Int,
    val officialProbeRows: Int,
    val coordinateLookupCount: Int,
    val coordinateResolvedCount: Int,
)

class MainActivity : AppCompatActivity(),
    KNGuidance_GuideStateDelegate,
    KNGuidance_LocationGuideDelegate,
    KNGuidance_RouteGuideDelegate,
    KNGuidance_SafetyGuideDelegate,
    KNGuidance_VoiceGuideDelegate,
    KNGuidance_CitsGuideDelegate {
    private lateinit var canvasHost: FrameLayout
    private lateinit var statusView: TextView
    private lateinit var locationView: TextView
    private lateinit var guideButton: Button
    private lateinit var searchInput: EditText
    private lateinit var searchButton: Button
    private lateinit var waypointButton: Button
    private lateinit var routeOptionButton: Button
    private lateinit var voiceButton: Button
    private lateinit var g4PoiProbeButton: Button
    private lateinit var activeGuidanceSnapshotButton: Button
    private lateinit var voiceView: TextView
    private lateinit var fuelInputContainer: LinearLayout
    private lateinit var fuelRangeInput: EditText
    private lateinit var fuelRangeUnitInput: EditText
    private lateinit var fuelTypeInput: EditText
    private lateinit var fuelInputButton: Button
    private lateinit var fuelInputReadback: TextView
    private lateinit var searchResults: LinearLayout
    private lateinit var locationController: DeviceLocationController
    private lateinit var audioManager: AudioManager
    private val modelInterpreterClient = ModelInterpreterClient()
    private val activeGuidanceObservation = ActiveGuidanceObservationState()
    private val activeGuidanceCallbackBridge =
        ActiveGuidanceReadOnlyCallbackBridge(activeGuidanceObservation)

    private var sdkInitialized = false
    private var naviView: KNNaviView? = null
    private var lastLocation: CanonicalLocation? = null
    private var guidanceActive = false
    private var activeDestinationName: String? = null
    private var safeDrivingAfterCancel = false
    private var currentRoutePriority = KNRoutePriority.KNRoutePriority_Recommand
    private var selectingWaypoint = false
    private var pendingWaypoint: PlaceCandidate? = null
    private var pendingVoiceAction: VoiceAction? = null
    private var pendingVoiceCandidates: List<PlaceCandidate> = emptyList()
    private val fuelInputSession = FuelInputSession()
    private val fuelClockSessionId = UUID.randomUUID().toString()
    private val fuelReachabilityContext =
        FuelReachabilityContextSession(fuelClockSessionId)
    private var fuelReadOperationStartedElapsedRealtimeMillis: Long? = null
    private var fuelAwaitingConfirmationRevision: Long? = null
    private var fuelAwaitingConfirmationSignature: String? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false
    private var navigationVoiceActive = false
    private var voiceCancelledForNavigation = false
    private var voiceTestStartedAtNanos: Long? = null
    private var voiceReadyAtNanos: Long? = null
    private var speechEndedAtNanos: Long? = null
    private var sttResultAtNanos: Long? = null
    private var currentVoiceUtteranceId: String? = null
    private var asraTtsFocusRequest: AudioFocusRequest? = null


    // D214 dormant original-root custody. No product method calls these private seams.
    private var originalRootCustodySlot: OriginalRootLaunchCustody? = null
    private var pendingCustodyAttachment: PendingCustodyAttachment? = null
    private var custodyAttachmentRecord: CustodyAttachmentRecord? = null

    private class PendingCustodyAttachment(
        val activity: WeakReference<MainActivity>,
        val observation: WeakReference<ActiveGuidanceObservationState>,
        val custody: LegacyActivityHostCustody,
        val presentation: LegacySdkInitPresentationCustody,
        val presentationAttempt: LegacySdkInitPresentationCustody.Attempt,
        val guard: LegacyViewMutationExclusion,
        val permit: LegacyViewMutationExclusion.Permit,
        val process: LegacyHostGeneration.ProcessOwner,
        val generation: LegacyHostGeneration,
        val holder: LegacySdkLineageHolder,
        val lineage: LegacySdkLineageHolder.Lineage,
        val identity: LegacyViewAttachmentIdentity,
        val attempt: LegacyViewAttachmentIdentity.Attempt,
    ) {
        // Null means never bound. A cleared WeakReference still consumes the one bind.
        var view: WeakReference<KNNaviView>? = null
            private set

        fun bindOnce(raw: KNNaviView): Boolean {
            if (view != null) return false
            view = WeakReference(raw)
            return true
        }
    }

    private class CustodyAttachmentRecord(
        val activity: WeakReference<MainActivity>,
        val observation: WeakReference<ActiveGuidanceObservationState>,
        val view: WeakReference<KNNaviView>,
        val process: LegacyHostGeneration.ProcessOwner,
        val generation: LegacyHostGeneration,
        val holder: LegacySdkLineageHolder,
        val lineage: LegacySdkLineageHolder.Lineage,
        val identity: LegacyViewAttachmentIdentity,
        val token: LegacyViewAttachmentIdentity.Token,
    )

    private fun onCustodyLane(): Boolean =
        Looper.getMainLooper() != null && Looper.myLooper() === Looper.getMainLooper()

    /** Starts before construction. The trusted original-A caller owns R/G through outer finally. */
    private fun beginDormantCustodyAttachment(
        custody: LegacyActivityHostCustody,
        presentation: LegacySdkInitPresentationCustody,
        presentationAttempt: LegacySdkInitPresentationCustody.Attempt,
        guard: LegacyViewMutationExclusion, permit: LegacyViewMutationExclusion.Permit,
        lineage: LegacySdkLineageHolder.Lineage, identity: LegacyViewAttachmentIdentity,
    ): Boolean {
        val observation = activeGuidanceObservation
        if (!onCustodyLane() || pendingCustodyAttachment != null ||
            !presentation.matches(presentationAttempt, custody, this, observation) ||
            !guard.owns(permit) || !custody.context.lineageHolder.matchesCurrent(lineage) ||
            !custodyHostCurrent(custody, observation)) return false
        val context = custody.context
        val begun = identity.beginAttachment(custody.generation, lineage)
            as? LegacyViewAttachmentIdentity.BeginResult.Begun ?: return false
        pendingCustodyAttachment = PendingCustodyAttachment(
            WeakReference(this), WeakReference(observation), custody, presentation,
            presentationAttempt, guard, permit, context.hostOwner, custody.generation,
            context.lineageHolder, lineage, identity, begun.attempt)
        custodyAttachmentRecord = null
        return true
    }

    /** No external seam or O acquisition separates the inherited-O gate from H entry. */
    private fun custodyHostCurrent(
        custody: LegacyActivityHostCustody, observation: ActiveGuidanceObservationState,
    ): Boolean {
        if (Thread.holdsLock(observation)) return false
        return custody.context.hostOwner.effectAtDelivery(
            custody.generation, null, null, this, observation) == LegacyHostGeneration.Effect.CURRENT
    }

    /** Constructor-stage snapshot; there is deliberately no raw field or parent requirement. */
    private fun pendingCustodyAttachmentFresh(
        pending: PendingCustodyAttachment, custody: LegacyActivityHostCustody,
    ): Boolean {
        val observation = pending.observation.get() ?: return false
        if (pendingCustodyAttachment !== pending || pending.activity.get() !== this ||
            activeGuidanceObservation !== observation || pending.custody !== custody ||
            pending.process !== custody.context.hostOwner || pending.generation !== custody.generation ||
            pending.holder !== custody.context.lineageHolder || custodyAttachmentRecord != null ||
            !onCustodyLane() ||
            !pending.presentation.matches(pending.presentationAttempt, custody, this, observation) ||
            !pending.guard.owns(pending.permit) || !pending.holder.matchesCurrent(pending.lineage) ||
            !pending.identity.matchesPending(pending.attempt, pending.generation, pending.lineage))
            return false
        return custodyHostCurrent(custody, observation)
    }

    private fun bindDormantCustodyAttachmentView(
        pending: PendingCustodyAttachment, view: KNNaviView,
    ): Boolean {
        if (pending.view != null || !pendingCustodyAttachmentFresh(pending, pending.custody)) return false
        return pending.bindOnce(view)
    }

    /** Brackets future physical seams without treating naviView as prepublication authority. */
    private fun attachmentFresh(
        pending: PendingCustodyAttachment, custody: LegacyActivityHostCustody,
        view: KNNaviView, canvas: FrameLayout,
    ): Boolean = pending.view?.get() === view && ::canvasHost.isInitialized &&
        canvasHost === canvas && pendingCustodyAttachmentFresh(pending, custody)

    /** Long-lived attachment checks no longer depend on the completed presentation interval/G. */
    private fun publishedCustodyAttachmentFresh(
        custody: LegacyActivityHostCustody, view: KNNaviView, canvas: FrameLayout,
    ): Boolean {
        val record = custodyAttachmentRecord ?: return false
        val observation = record.observation.get() ?: return false
        if (record.activity.get() !== this || activeGuidanceObservation !== observation ||
            record.view.get() !== view || naviView !== view || pendingCustodyAttachment != null ||
            !::canvasHost.isInitialized || canvasHost !== canvas || !onCustodyLane() ||
            record.process !== custody.context.hostOwner || record.generation !== custody.generation ||
            record.holder !== custody.context.lineageHolder ||
            !record.holder.matchesCurrent(record.lineage) ||
            !record.identity.matchesCurrent(record.token, record.generation, record.lineage)) return false
        return custodyHostCurrent(custody, observation)
    }

    /** Exact logical rollback only; caller retains all physical cleanup and R/G responsibilities. */
    private fun cleanupDormantCustodyAttachment(
        pending: PendingCustodyAttachment, token: LegacyViewAttachmentIdentity.Token?,
        assignedView: KNNaviView?,
    ) {
        try {
            if (token != null) pending.identity.retireExact(token)
            else if (pending.identity.matchesPending(pending.attempt, pending.generation, pending.lineage))
                pending.identity.abort(pending.attempt)
        } finally {
            if (pendingCustodyAttachment === pending) {
                if (assignedView != null && naviView === assignedView && custodyAttachmentRecord == null)
                    naviView = null
                pendingCustodyAttachment = null
            }
        }
    }

    /** Caller has installed the bound local view; one parent proof precedes contiguous publication. */
    private fun finishDormantCustodyAttachment(): Boolean {
        if (!onCustodyLane()) return false
        val pending = pendingCustodyAttachment ?: return false
        var returnedToken: LegacyViewAttachmentIdentity.Token? = null
        var assignedView: KNNaviView? = null
        var published = false
        try {
            val view = pending.view?.get() ?: return false
            if (!::canvasHost.isInitialized) return false
            val canvas = canvasHost
            if (!attachmentFresh(pending, pending.custody, view, canvas)) return false
            if (view.parent !== canvas) return false
            if (!attachmentFresh(pending, pending.custody, view, canvas)) return false

            // No Android getter, callback, log, post or yield from field assignment to record publish.
            assignedView = view
            naviView = view
            val committed = pending.identity.commitAttached(pending.attempt)
                as? LegacyViewAttachmentIdentity.CommitResult.Attached ?: return false
            returnedToken = committed.token
            val record = CustodyAttachmentRecord(
                pending.activity, pending.observation, requireNotNull(pending.view), pending.process,
                pending.generation, pending.holder, pending.lineage, pending.identity, committed.token)
            pendingCustodyAttachment = null
            custodyAttachmentRecord = record
            published = true
            return true
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            return false
        } finally {
            if (!published) cleanupDormantCustodyAttachment(pending, returnedToken, assignedView)
        }
    }

    private enum class OldRetirementKind { NO_ENTRY, ONWARD_VIEW }
    private enum class OldRetirementReason {
        GENUINE_EMPTY, EXISTING_BARRIER, EXISTING_PENDING, WRONG_LANE,
        LOST_ORIGINAL, RAW_RECORD_MISMATCH, MISSING_OWNER, FOREIGN_SUBSTITUTION,
        MISSING_ENDPOINT_PROVENANCE, ACTIVE_INSTALLER, HOST_DEBT,
        ENDPOINT_UNRESOLVED, DROP_UNCONFIRMED, SDK_SLOT_DEBT, LOCAL_CLEANUP,
        EXACT_VIEW_RETIRED,
    }
    private enum class OldDropOutcome { NOT_CALLED, EXACT_DROPPED, REFUSED }

    /** Fixed provenance, never a lease. Raw originals are weak; no callback/SDK port/R/G cache. */
    private class OldCustodyRetirementTicket(
        val activity: WeakReference<MainActivity>,
        val record: CustodyAttachmentRecord,
        val root: OriginalRootLaunchCustody?,
        val pair: OriginalPair?,
        val scope: AcceptedLaunchScope?,
        val endpoint: LegacyGuidanceHostIngress?,
        val binding: LegacyGuidanceFirstStartAssociation.Binding?,
        val kind: OldRetirementKind,
    )

    /** One exact unresolved obligation, not a registry, queue or resettable install permit. */
    private class OldCustodyRetirementBarrier(val ticket: OldCustodyRetirementTicket) {
        var reason = OldRetirementReason.LOCAL_CLEANUP
        var drop = OldDropOutcome.NOT_CALLED
        var completionAttempted = false
        var boundedCompletionConfirmed = false
        var localDenialConfirmed = false
    }
    private var oldCustodyRetirementBarrier: OldCustodyRetirementBarrier? = null

    private sealed class OldCustodyRetirementResult {
        class Captured(val ticket: OldCustodyRetirementTicket) : OldCustodyRetirementResult()
        class DeniedPendingCleanup(val ticket: OldCustodyRetirementTicket) : OldCustodyRetirementResult()
        /** Only the selected bounded obligations completed; never whole SDK/H/physical cleanliness. */
        class RetiredExact(val ticket: OldCustodyRetirementTicket) : OldCustodyRetirementResult()
        /** GENUINE_EMPTY means no old obligation; all other denial is not continuation permission. */
        class AlreadyDenied(val reason: OldRetirementReason) : OldCustodyRetirementResult()
        class Unresolved(val reason: OldRetirementReason) : OldCustodyRetirementResult()
        class ForeignOrRefused(val reason: OldRetirementReason) : OldCustodyRetirementResult()
    }

    /** Raw/parent/SDK-free capture. The original-A caller supplies its fixed F and V. */
    private fun captureDormantOldCustodyRetirement(
        custody: LegacyActivityHostCustody, identity: LegacyViewAttachmentIdentity,
    ): OldCustodyRetirementResult {
        val debt = oldCustodyRetirementBarrier
        if (debt != null) return OldCustodyRetirementResult.Unresolved(debt.reason)
        if (!onCustodyLane()) return OldCustodyRetirementResult.ForeignOrRefused(OldRetirementReason.WRONG_LANE)
        if (pendingCustodyAttachment != null)
            return OldCustodyRetirementResult.Unresolved(OldRetirementReason.EXISTING_PENDING)
        val record = custodyAttachmentRecord
        val owner = originalRootCustodySlot
        val pair = originalPairSlot
        val scope = acceptedProducerSlot
        val endpoint = endpointPublicationSlot
        if (record == null) {
            return if (naviView == null && owner == null && pair == null && scope == null &&
                endpoint == null && identity.currentToken() == null && custodyHostCurrent(custody, activeGuidanceObservation))
                OldCustodyRetirementResult.AlreadyDenied(OldRetirementReason.GENUINE_EMPTY)
            else OldCustodyRetirementResult.Unresolved(OldRetirementReason.RAW_RECORD_MISMATCH)
        }
        val raw = record.view.get()
            ?: return OldCustodyRetirementResult.Unresolved(OldRetirementReason.LOST_ORIGINAL)
        if (raw !== naviView || record.identity !== identity || !::canvasHost.isInitialized ||
            !publishedCustodyAttachmentFresh(custody, raw, canvasHost))
            return OldCustodyRetirementResult.ForeignOrRefused(OldRetirementReason.RAW_RECORD_MISMATCH)
        if (owner != null && !owner.ownsRetirementRecord(this, record))
            return OldCustodyRetirementResult.ForeignOrRefused(OldRetirementReason.FOREIGN_SUBSTITUTION)
        if (pair != null && (pair.attachment !== record || pair.view.get() !== raw ||
            pair.trip.get() == null || pair.claim.hostGeneration !== record.generation ||
            pair.claim.root !== pair.root || (owner != null && !owner.ownsRetirementPair(pair))))
            return OldCustodyRetirementResult.ForeignOrRefused(OldRetirementReason.FOREIGN_SUBSTITUTION)
        if (scope != null && (scope.pair !== pair || scope.active || scope.composing))
            return OldCustodyRetirementResult.Unresolved(OldRetirementReason.ACTIVE_INSTALLER)
        if (owner?.retirementInstallerActive() == true)
            return OldCustodyRetirementResult.Unresolved(OldRetirementReason.ACTIVE_INSTALLER)
        val kind = if (owner != null && !owner.retirementTransferred()) OldRetirementKind.NO_ENTRY
            else OldRetirementKind.ONWARD_VIEW
        if (kind == OldRetirementKind.NO_ENTRY) {
            if (owner!!.retirementEntered())
                return OldCustodyRetirementResult.Unresolved(OldRetirementReason.LOCAL_CLEANUP)
            if (endpoint != null && (pair == null || pair.publishedEndpoint?.get() !== endpoint ||
                !owner!!.ownsRetirementEndpoint(endpoint)))
                return OldCustodyRetirementResult.Unresolved(OldRetirementReason.MISSING_ENDPOINT_PROVENANCE)
        } else if (pair == null || endpoint == null || pair.publishedEndpoint?.get() !== endpoint) {
            return OldCustodyRetirementResult.Unresolved(OldRetirementReason.MISSING_ENDPOINT_PROVENANCE)
        }
        val binding = endpoint?.weakIngress?.binding
        if (binding != null && (endpoint!!.weakIngress.proxyKey.binding !== binding ||
            binding.identity !== binding.attempt.sealedIdentity || binding.identity.mode != pair?.mode ||
            !binding.attempt.belongsTo(binding.ownership)))
            return OldCustodyRetirementResult.ForeignOrRefused(OldRetirementReason.FOREIGN_SUBSTITUTION)
        if (kind == OldRetirementKind.ONWARD_VIEW && binding != null) {
            val epoch = binding.epoch.inspect()
            if (!epoch.installComplete || !epoch.armed)
                return OldCustodyRetirementResult.Unresolved(OldRetirementReason.MISSING_OWNER)
        }
        return OldCustodyRetirementResult.Captured(OldCustodyRetirementTicket(
            WeakReference(this), record, owner, pair, scope, endpoint, binding, kind))
    }

    /** Publish debt first, then local irreversible denial. No endpoint/port/H/widget seam. */
    private fun denyDormantOldCustodyRetirement(
        ticket: OldCustodyRetirementTicket,
    ): OldCustodyRetirementResult {
        oldCustodyRetirementBarrier?.let { return OldCustodyRetirementResult.Unresolved(it.reason) }
        if (!oldRetirementFieldsMatch(ticket, null, false))
            return OldCustodyRetirementResult.ForeignOrRefused(OldRetirementReason.FOREIGN_SUBSTITUTION)
        val barrier = OldCustodyRetirementBarrier(ticket)
        oldCustodyRetirementBarrier = barrier
        if (ticket.kind == OldRetirementKind.NO_ENTRY) {
            val owner = ticket.root ?: return oldRetirementUnresolved(barrier, OldRetirementReason.MISSING_OWNER)
            owner.denyRetirementForProof()
            if (!owner.denyPreparedForProof()) return oldRetirementUnresolved(barrier, OldRetirementReason.LOCAL_CLEANUP)
        } else {
            ticket.binding?.epoch?.lose(LegacyGuidanceDelegateEpoch.Loss.VIEW)
        }
        barrier.localDenialConfirmed = true
        return OldCustodyRetirementResult.DeniedPendingCleanup(ticket)
    }

    /**
     * The optional new frame is invocation-local only. A future outer adapter owns its R/G/p
     * freshness checks; this helper never starts/aborts V or performs physical work.
     */
    private fun completeDormantOldCustodyRetirement(
        ticket: OldCustodyRetirementTicket, expectedPending: PendingCustodyAttachment?,
    ): OldCustodyRetirementResult {
        val barrier = oldCustodyRetirementBarrier
            ?: return OldCustodyRetirementResult.AlreadyDenied(OldRetirementReason.LOCAL_CLEANUP)
        if (barrier.ticket !== ticket)
            return OldCustodyRetirementResult.ForeignOrRefused(OldRetirementReason.FOREIGN_SUBSTITUTION)
        if (!barrier.localDenialConfirmed) return OldCustodyRetirementResult.Unresolved(barrier.reason)
        if (ticket.activity.get() == null || ticket.record.activity.get() == null ||
            ticket.record.observation.get() == null || ticket.record.view.get() == null)
            return oldRetirementUnresolved(barrier, OldRetirementReason.LOST_ORIGINAL)
        if (barrier.ticket === ticket && ticket.endpoint != null && endpointPublicationSlot == null)
            return oldRetirementUnresolved(barrier, OldRetirementReason.DROP_UNCONFIRMED)
        if (!oldRetirementFieldsMatch(ticket, expectedPending, false))
            return OldCustodyRetirementResult.ForeignOrRefused(OldRetirementReason.FOREIGN_SUBSTITUTION)
        if (barrier.completionAttempted) return OldCustodyRetirementResult.Unresolved(barrier.reason)
        barrier.completionAttempted = true
        try {
            if (ticket.kind == OldRetirementKind.NO_ENTRY) {
                val owner = ticket.root ?: return oldRetirementUnresolved(barrier, OldRetirementReason.MISSING_OWNER)
                owner.completeRetirementForProof()
                owner.retirementUnresolvedReason()?.let { return oldRetirementUnresolved(barrier, it) }
            } else {
                val endpoint = ticket.endpoint
                    ?: return oldRetirementUnresolved(barrier, OldRetirementReason.MISSING_ENDPOINT_PROVENANCE)
                val report = endpoint.detach(LegacyGuidanceHostIngress.DetachReason.VIEW)
                if (!report.detached) return oldRetirementUnresolved(barrier, OldRetirementReason.ENDPOINT_UNRESOLVED)
                if (!endpoint.weakIngress.detached.get() || ticket.binding!!.epoch.inspect().lossMask and
                    (1 shl LegacyGuidanceDelegateEpoch.Loss.VIEW.ordinal) == 0)
                    return oldRetirementUnresolved(barrier, OldRetirementReason.ENDPOINT_UNRESOLVED)
            }
            if (!oldRetirementFieldsMatch(ticket, expectedPending, true))
                return oldRetirementUnresolved(barrier, if (endpointPublicationSlot === ticket.endpoint &&
                    ticket.endpoint != null) OldRetirementReason.DROP_UNCONFIRMED else OldRetirementReason.FOREIGN_SUBSTITUTION)
            if (ticket.endpoint != null && barrier.drop != OldDropOutcome.EXACT_DROPPED)
                return oldRetirementUnresolved(barrier, OldRetirementReason.DROP_UNCONFIRMED)
            barrier.boundedCompletionConfirmed = true
            if (!clearExactOldRetirementBarrier(barrier))
                return OldCustodyRetirementResult.ForeignOrRefused(OldRetirementReason.FOREIGN_SUBSTITUTION)
            return OldCustodyRetirementResult.RetiredExact(ticket)
        } catch (failure: Throwable) {
            oldRetirementUnresolved(barrier, OldRetirementReason.ENDPOINT_UNRESOLVED)
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            return OldCustodyRetirementResult.Unresolved(barrier.reason)
        }
    }

    private fun oldRetirementUnresolved(
        barrier: OldCustodyRetirementBarrier, reason: OldRetirementReason,
    ): OldCustodyRetirementResult {
        if (oldCustodyRetirementBarrier === barrier) barrier.reason = reason
        return OldCustodyRetirementResult.Unresolved(reason)
    }

    private fun clearExactOldRetirementBarrier(barrier: OldCustodyRetirementBarrier): Boolean {
        if (oldCustodyRetirementBarrier !== barrier || !barrier.boundedCompletionConfirmed) return false
        oldCustodyRetirementBarrier = null
        return true
    }

    /** Exact original fields or their selected absence; foreign successors are never mutated. */
    private fun oldRetirementFieldsMatch(
        ticket: OldCustodyRetirementTicket, expectedPending: PendingCustodyAttachment?, completed: Boolean,
    ): Boolean {
        val record = ticket.record
        val raw = record.view.get() ?: return false
        val observation = record.observation.get() ?: return false
        if (!onCustodyLane() || ticket.activity.get() !== this || record.activity.get() !== this ||
            activeGuidanceObservation !== observation || Thread.holdsLock(observation) ||
            pendingCustodyAttachment !== expectedPending ||
            (custodyAttachmentRecord != null && custodyAttachmentRecord !== record) ||
            (naviView != null && naviView !== raw)) return false
        val currentToken = record.identity.currentToken()
        if (currentToken != null && currentToken !== record.token) return false
        if (expectedPending != null && (custodyAttachmentRecord != null || naviView != null ||
            expectedPending.activity.get() !== this || expectedPending.observation.get() !== observation ||
            expectedPending.identity !== record.identity || expectedPending.generation !== record.generation ||
            expectedPending.lineage !== record.lineage)) return false
        if (completed) return originalRootCustodySlot == null && originalPairSlot == null &&
            acceptedProducerSlot == null && endpointPublicationSlot == null
        return originalRootCustodySlot === ticket.root && originalPairSlot === ticket.pair &&
            acceptedProducerSlot === ticket.scope && endpointPublicationSlot === ticket.endpoint
    }

    /** Four synchronous effects only; never stored by the Activity or used as authority. */
    private interface DormantPhysicalViewTransport {
        fun construct(activity: MainActivity): KNNaviView
        fun configure(view: KNNaviView)
        fun remove(canvas: FrameLayout)
        fun add(canvas: FrameLayout, view: KNNaviView, params: FrameLayout.LayoutParams)
    }

    private class NativeDormantPhysicalViewTransport : DormantPhysicalViewTransport {
        override fun construct(activity: MainActivity): KNNaviView = KNNaviView(activity)
        override fun configure(view: KNNaviView) { view.useDarkMode = true }
        override fun remove(canvas: FrameLayout) { canvas.removeAllViews() }
        override fun add(canvas: FrameLayout, view: KNNaviView, params: FrameLayout.LayoutParams) {
            canvas.addView(view, params)
        }
    }

    private enum class DormantPhysicalViewResult { NOT_ACCEPTED, REFUSED, ATTACHED }

    /**
     * D293 dormant original-A attachment slice. Product caller0. Authenticated entry transfers
     * only this exact r's terminal responsibility; this invocation acquires its own g. The
     * caller supplies its trusted fixed per-A cores. No latest resolver, reuse or live wiring.
     */
    private fun installDormantPhysicalView(
        custody: LegacyActivityHostCustody,
        presentation: LegacySdkInitPresentationCustody,
        presentationAttempt: LegacySdkInitPresentationCustody.Attempt,
        guard: LegacyViewMutationExclusion,
        lineage: LegacySdkLineageHolder.Lineage,
        identity: LegacyViewAttachmentIdentity,
        transport: DormantPhysicalViewTransport,
    ): DormantPhysicalViewResult {
        val observation = activeGuidanceObservation
        if (!onCustodyLane() || Thread.holdsLock(observation) ||
            !presentation.matches(presentationAttempt, custody, this, observation))
            return DormantPhysicalViewResult.NOT_ACCEPTED

        // Accepted r from here on. Every early refusal is inside the same terminal finally.
        val context = custody.context
        val process = context.hostOwner
        val generation = custody.generation
        val holder = context.lineageHolder
        var acquired: LegacyViewMutationExclusion.Permit? = null
        var ownedPending: PendingCustodyAttachment? = null
        var beginInvoked = false
        var published = false

        fun fixedPending(frame: PendingCustodyAttachment): Boolean =
            frame.activity.get() === this && frame.observation.get() === observation &&
                frame.custody === custody && frame.presentation === presentation &&
                frame.presentationAttempt === presentationAttempt && frame.guard === guard &&
                frame.permit === acquired && frame.process === process &&
                frame.generation === generation && frame.holder === holder &&
                frame.lineage === lineage && frame.identity === identity

        fun outerFresh(canvas: FrameLayout): Boolean {
            val permit = acquired ?: return false
            if (!onCustodyLane() || activeGuidanceObservation !== observation ||
                custody.context !== context || context.hostOwner !== process ||
                custody.generation !== generation || context.lineageHolder !== holder ||
                !::canvasHost.isInitialized || canvasHost !== canvas ||
                !presentation.matches(presentationAttempt, custody, this, observation) ||
                !guard.owns(permit) || !holder.matchesCurrent(lineage)) return false
            return custodyHostCurrent(custody, observation)
        }

        fun oldSlotsAbsent(): Boolean = originalRootCustodySlot == null &&
            originalPairSlot == null && acceptedProducerSlot == null && endpointPublicationSlot == null

        fun pendingFresh(frame: PendingCustodyAttachment, canvas: FrameLayout,
                         view: KNNaviView? = null): Boolean {
            if (!fixedPending(frame) || !outerFresh(canvas) ||
                oldCustodyRetirementBarrier != null || !oldSlotsAbsent() ||
                custodyAttachmentRecord != null || naviView != null) return false
            return if (view == null) frame.view == null && pendingCustodyAttachmentFresh(frame, custody)
            else attachmentFresh(frame, custody, view, canvas)
        }

        fun denialOnlyExit(ticket: OldCustodyRetirementTicket, oldRaw: KNNaviView,
                           canvas: FrameLayout) {
            val permit = acquired ?: return
            val barrier = oldCustodyRetirementBarrier ?: return
            val record = ticket.record
            if (barrier.ticket !== ticket || !barrier.localDenialConfirmed || !guard.owns(permit) ||
                !oldRetirementFieldsMatch(ticket, null, false) ||
                custodyAttachmentRecord !== record || naviView !== oldRaw ||
                !identity.matchesCurrent(record.token, record.generation, record.lineage)) return
            if (identity.retireExact(record.token) != LegacyViewAttachmentIdentity.RetireResult.RETIRED)
                return
            // Local exact denial before field clearing, without an external seam or restoration.
            if (custodyAttachmentRecord === record) custodyAttachmentRecord = null
            if (naviView === oldRaw) naviView = null
            if (outerFresh(canvas) && pendingCustodyAttachment == null &&
                oldCustodyRetirementBarrier === barrier &&
                oldRetirementFieldsMatch(ticket, null, false))
                completeDormantOldCustodyRetirement(ticket, null)
            // Always a refusal, even if the selected old completion returned RetiredExact.
        }

        try {
            if (pendingCustodyAttachment != null || oldCustodyRetirementBarrier != null ||
                !::canvasHost.isInitialized || !holder.matchesCurrent(lineage) ||
                !custodyHostCurrent(custody, observation)) return DormantPhysicalViewResult.REFUSED
            val canvas = canvasHost
            acquired = guard.tryAcquire() ?: return DormantPhysicalViewResult.REFUSED
            if (!outerFresh(canvas) || pendingCustodyAttachment != null ||
                oldCustodyRetirementBarrier != null) return DormantPhysicalViewResult.REFUSED

            val captured = captureDormantOldCustodyRetirement(custody, identity)
            val ticket: OldCustodyRetirementTicket?
            val oldRaw: KNNaviView?
            when (captured) {
                is OldCustodyRetirementResult.Captured -> {
                    ticket = captured.ticket
                    oldRaw = ticket.record.view.get() ?: return DormantPhysicalViewResult.REFUSED
                    if (!outerFresh(canvas) || !oldRetirementFieldsMatch(ticket, null, false))
                        return DormantPhysicalViewResult.REFUSED
                    val denied = denyDormantOldCustodyRetirement(ticket)
                    val barrier = oldCustodyRetirementBarrier
                    if (denied !is OldCustodyRetirementResult.DeniedPendingCleanup ||
                        denied.ticket !== ticket || barrier == null || barrier.ticket !== ticket ||
                        !barrier.localDenialConfirmed) return DormantPhysicalViewResult.REFUSED
                    if (!outerFresh(canvas) || !oldRetirementFieldsMatch(ticket, null, false))
                        return DormantPhysicalViewResult.REFUSED
                }
                is OldCustodyRetirementResult.AlreadyDenied -> {
                    if (captured.reason != OldRetirementReason.GENUINE_EMPTY ||
                        !outerFresh(canvas) || !oldSlotsAbsent() || oldCustodyRetirementBarrier != null ||
                        pendingCustodyAttachment != null || custodyAttachmentRecord != null ||
                        naviView != null || identity.currentToken() != null)
                        return DormantPhysicalViewResult.REFUSED
                    ticket = null
                    oldRaw = null
                }
                else -> return DormantPhysicalViewResult.REFUSED
            }

            beginInvoked = true
            if (!beginDormantCustodyAttachment(custody, presentation, presentationAttempt,
                    guard, requireNotNull(acquired), lineage, identity)) {
                if (ticket != null) denialOnlyExit(ticket, requireNotNull(oldRaw), canvas)
                return DormantPhysicalViewResult.REFUSED
            }
            // Boolean begin is followed immediately by exact field capture, never an external seam.
            val frame = pendingCustodyAttachment ?: return DormantPhysicalViewResult.REFUSED
            if (!fixedPending(frame)) return DormantPhysicalViewResult.REFUSED
            ownedPending = frame
            if (frame.view != null || custodyAttachmentRecord != null ||
                !outerFresh(canvas) || !pendingCustodyAttachmentFresh(frame, custody))
                return DormantPhysicalViewResult.REFUSED
            if (ticket != null) {
                if (naviView !== oldRaw) return DormantPhysicalViewResult.REFUSED
                naviView = null
                val barrier = oldCustodyRetirementBarrier
                if (barrier == null || barrier.ticket !== ticket || !barrier.localDenialConfirmed ||
                    !outerFresh(canvas) || !pendingCustodyAttachmentFresh(frame, custody) ||
                    !oldRetirementFieldsMatch(ticket, frame, false))
                    return DormantPhysicalViewResult.REFUSED
                val completed = completeDormantOldCustodyRetirement(ticket, frame)
                if (completed !is OldCustodyRetirementResult.RetiredExact || completed.ticket !== ticket)
                    return DormantPhysicalViewResult.REFUSED
            }
            if (!pendingFresh(frame, canvas)) return DormantPhysicalViewResult.REFUSED
            val view = transport.construct(this)
            if (!pendingFresh(frame, canvas)) return DormantPhysicalViewResult.REFUSED
            if (!bindDormantCustodyAttachmentView(frame, view) || !pendingFresh(frame, canvas, view))
                return DormantPhysicalViewResult.REFUSED
            transport.configure(view)
            if (!pendingFresh(frame, canvas, view)) return DormantPhysicalViewResult.REFUSED
            val params = FrameLayout.LayoutParams(-1, -1)
            if (!pendingFresh(frame, canvas, view)) return DormantPhysicalViewResult.REFUSED
            transport.remove(canvas)
            if (!pendingFresh(frame, canvas, view)) return DormantPhysicalViewResult.REFUSED
            transport.add(canvas, view, params)
            if (!pendingFresh(frame, canvas, view)) return DormantPhysicalViewResult.REFUSED
            if (!finishDormantCustodyAttachment()) return DormantPhysicalViewResult.REFUSED
            // Finish owns the only parent proof and returned-token rollback. No postcommit effect.
            published = true
            val record = custodyAttachmentRecord ?: return DormantPhysicalViewResult.REFUSED
            return if (record.identity === identity && record.lineage === lineage &&
                record.generation === generation && record.view.get() === view &&
                pendingCustodyAttachment == null && oldCustodyRetirementBarrier == null &&
                oldSlotsAbsent() && outerFresh(canvas) &&
                publishedCustodyAttachmentFresh(custody, view, canvas))
                DormantPhysicalViewResult.ATTACHED else DormantPhysicalViewResult.REFUSED
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            return DormantPhysicalViewResult.REFUSED
        } finally {
            try {
                if (!published) {
                    // Also covers an unexpected ordinary begin failure after exact frame publication.
                    val frame = ownedPending ?: if (beginInvoked)
                        pendingCustodyAttachment?.takeIf { fixedPending(it) } else null
                    if (frame != null) cleanupDormantCustodyAttachment(frame, null, null)
                }
            } finally {
                try { presentation.retireExact(presentationAttempt) }
                finally { acquired?.let { guard.releaseExact(it) } }
            }
        }
    }

    /** D296 fixed original-A composition. No raw, interval, canvas or transport cache. */
    private class OriginalAViewOwnerBundle(
        val activity: WeakReference<MainActivity>,
        val observation: WeakReference<ActiveGuidanceObservationState>,
        val context: LegacyGuidanceProcessContext,
        val custody: LegacyActivityHostCustody,
        val presentation: LegacySdkInitPresentationCustody,
        val identity: LegacyViewAttachmentIdentity,
        val guard: LegacyViewMutationExclusion,
    )
    private var originalAViewOwnerBundleSlot: OriginalAViewOwnerBundle? = null

    /** Product caller0. Future canonical placement is after super.onCreate, before shell. */
    private fun publishDormantOriginalAViewOwner(
        context: LegacyGuidanceProcessContext,
        originalActivity: MainActivity,
        observation: ActiveGuidanceObservationState,
    ): OriginalAViewOwnerBundle? {
        if (!onCustodyLane() || originalActivity !== this ||
            activeGuidanceObservation !== observation || Thread.holdsLock(observation) ||
            originalAViewOwnerBundleSlot != null) return null
        // Trusted original placement may supply dormantProduction(); tests supply isolated X.
        val custody = LegacyActivityHostCustody.attachOriginal(context, this, observation)
        val bundle = OriginalAViewOwnerBundle(WeakReference(this), WeakReference(observation),
            context, custody, LegacySdkInitPresentationCustody.bindOriginal(custody, this, observation),
            LegacyViewAttachmentIdentity(), LegacyViewMutationExclusion())
        originalAViewOwnerBundleSlot = bundle
        return bundle
    }

    /** Private bootstrap entry is for synchronous pre-submit placement, never SDK delivery. */
    private enum class DormantPlaceholderMode { PRE_RESUME_EMPTY, CURRENT }
    private enum class DormantPlaceholderResult { NOT_ACCEPTED, REFUSED, DISPLAYED }

    /** Three local synchronous effects only; caller supplies an invocation-local instance. */
    private interface DormantPlaceholderEffectPort {
        fun prepare(activity: MainActivity, message: String): TextView
        fun remove(canvas: FrameLayout)
        fun add(canvas: FrameLayout, view: TextView, params: FrameLayout.LayoutParams)
    }

    private class NativeDormantPlaceholderEffectPort : DormantPlaceholderEffectPort {
        override fun prepare(activity: MainActivity, message: String): TextView =
            TextView(activity).apply {
                text = message
                setTextColor(Color.rgb(130, 145, 156))
                textSize = 18f
                gravity = Gravity.CENTER
            }
        override fun remove(canvas: FrameLayout) { canvas.removeAllViews() }
        override fun add(canvas: FrameLayout, view: TextView, params: FrameLayout.LayoutParams) {
            canvas.addView(view, params)
        }
    }

    /** Pure selected denial only; loss cannot authorize external completion or physical work. */
    private fun denySelectedDormantPlaceholderOld(
        ticket: OldCustodyRetirementTicket, oldRaw: KNNaviView,
        identity: LegacyViewAttachmentIdentity, guard: LegacyViewMutationExclusion,
        permit: LegacyViewMutationExclusion.Permit,
    ) {
        val barrier = oldCustodyRetirementBarrier ?: return
        val record = ticket.record
        if (barrier.ticket !== ticket || !barrier.localDenialConfirmed || !guard.owns(permit) ||
            pendingCustodyAttachment != null || !oldRetirementFieldsMatch(ticket, null, false) ||
            custodyAttachmentRecord !== record || naviView !== oldRaw ||
            record.identity !== identity ||
            !identity.matchesCurrent(record.token, record.generation, record.lineage)) return
        if (identity.retireExact(record.token) != LegacyViewAttachmentIdentity.RetireResult.RETIRED)
            return
        // No external seam from successful exact t denial through conditional own-field clears.
        if (custodyAttachmentRecord === record) custodyAttachmentRecord = null
        if (naviView === oldRaw) naviView = null
    }

    /**
     * D296 dormant placeholder slice. Product caller0; never R.begin, V.begin/commit or SDK work.
     * Authenticated entry transfers exact r terminal ownership; acquire only this bundle's G.
     * Hidden/direct V producers are outside the private sole-D287 paired-frame placement bound.
     */
    private fun showDormantOriginalAPlaceholder(
        bundle: OriginalAViewOwnerBundle,
        presentationAttempt: LegacySdkInitPresentationCustody.Attempt,
        message: String, mode: DormantPlaceholderMode, port: DormantPlaceholderEffectPort,
    ): DormantPlaceholderResult {
        val observation = activeGuidanceObservation
        fun originalEntry(): Boolean =
            onCustodyLane() && !Thread.holdsLock(observation) &&
                originalAViewOwnerBundleSlot === bundle && bundle.activity.get() === this &&
                bundle.observation.get() === observation && activeGuidanceObservation === observation &&
                bundle.custody.context === bundle.context &&
                bundle.presentation.matches(presentationAttempt, bundle.custody, this, observation)
        if (!originalEntry()) return DormantPlaceholderResult.NOT_ACCEPTED

        val context = bundle.context
        val custody = bundle.custody
        val presentation = bundle.presentation
        val identity = bundle.identity
        val guard = bundle.guard
        val generation = custody.generation
        val process = context.hostOwner
        val holder = context.lineageHolder
        var acquired: LegacyViewMutationExclusion.Permit? = null
        var selectedTicket: OldCustodyRetirementTicket? = null
        var selectedRaw: KNNaviView? = null
        var selectedLineage: LegacySdkLineageHolder.Lineage? = null

        fun fixedLocal(): Boolean {
            val permit = acquired ?: return false
            return originalEntry() && bundle.context === context && bundle.custody === custody &&
                bundle.presentation === presentation && bundle.identity === identity &&
                bundle.guard === guard && custody.generation === generation &&
                context.hostOwner === process && context.lineageHolder === holder &&
                guard.owns(permit) && (selectedLineage?.let { holder.matchesCurrent(it) } ?: true)
        }
        fun outerFresh(canvas: FrameLayout): Boolean {
            if (!fixedLocal() || !::canvasHost.isInitialized || canvasHost !== canvas) return false
            // INACTIVE alone does not authenticate A/O: fixedLocal supplies exact trusted binding.
            if (Thread.holdsLock(observation)) return false
            val effect = process.effectAtDelivery(generation, null, null, this, observation)
            val expected = if (mode == DormantPlaceholderMode.PRE_RESUME_EMPTY)
                LegacyHostGeneration.Effect.INACTIVE else LegacyHostGeneration.Effect.CURRENT
            return effect == expected && fixedLocal() &&
                ::canvasHost.isInitialized && canvasHost === canvas
        }
        fun oldSlotsAbsent(): Boolean = originalRootCustodySlot == null &&
            originalPairSlot == null && acceptedProducerSlot == null && endpointPublicationSlot == null
        fun emptyLocal(): Boolean = pendingCustodyAttachment == null &&
            oldCustodyRetirementBarrier == null && custodyAttachmentRecord == null &&
            naviView == null && identity.currentToken() == null && oldSlotsAbsent()
        fun physicalFresh(canvas: FrameLayout): Boolean =
            emptyLocal() && outerFresh(canvas) && emptyLocal()

        try {
            if (!::canvasHost.isInitialized) return DormantPlaceholderResult.REFUSED
            val canvas = canvasHost
            acquired = guard.tryAcquire() ?: return DormantPlaceholderResult.REFUSED
            if (!outerFresh(canvas) || pendingCustodyAttachment != null ||
                oldCustodyRetirementBarrier != null) return DormantPlaceholderResult.REFUSED
            if (mode == DormantPlaceholderMode.PRE_RESUME_EMPTY) {
                // No D290 GENUINE_EMPTY fabrication and no H activation or L issuance.
                if (!physicalFresh(canvas)) return DormantPlaceholderResult.REFUSED
            } else {
                when (val captured = captureDormantOldCustodyRetirement(custody, identity)) {
                    is OldCustodyRetirementResult.AlreadyDenied -> {
                        if (captured.reason != OldRetirementReason.GENUINE_EMPTY ||
                            !physicalFresh(canvas)) return DormantPlaceholderResult.REFUSED
                    }
                    is OldCustodyRetirementResult.Captured -> {
                        val ticket = captured.ticket
                        val record = ticket.record
                        val raw = record.view.get() ?: return DormantPlaceholderResult.REFUSED
                        selectedTicket = ticket
                        selectedRaw = raw
                        selectedLineage = record.lineage
                        if (!outerFresh(canvas) || record.identity !== identity ||
                            record.generation !== generation || record.holder !== holder ||
                            !oldRetirementFieldsMatch(ticket, null, false))
                            return DormantPlaceholderResult.REFUSED
                        val denied = denyDormantOldCustodyRetirement(ticket)
                        val barrier = oldCustodyRetirementBarrier
                        if (denied !is OldCustodyRetirementResult.DeniedPendingCleanup ||
                            denied.ticket !== ticket || barrier == null || barrier.ticket !== ticket ||
                            !barrier.localDenialConfirmed || !outerFresh(canvas) ||
                            !oldRetirementFieldsMatch(ticket, null, false) ||
                            custodyAttachmentRecord !== record || naviView !== raw ||
                            !identity.matchesCurrent(record.token, record.generation, record.lineage) ||
                            !holder.matchesCurrent(record.lineage))
                            return DormantPlaceholderResult.REFUSED
                        if (identity.retireExact(record.token) != LegacyViewAttachmentIdentity.RetireResult.RETIRED)
                            return DormantPlaceholderResult.REFUSED
                        if (custodyAttachmentRecord === record) custodyAttachmentRecord = null
                        if (naviView === raw) naviView = null
                        if (!outerFresh(canvas) || pendingCustodyAttachment != null ||
                            oldCustodyRetirementBarrier !== barrier ||
                            !oldRetirementFieldsMatch(ticket, null, false))
                            return DormantPlaceholderResult.REFUSED
                        val completed = completeDormantOldCustodyRetirement(ticket, null)
                        if (completed !is OldCustodyRetirementResult.RetiredExact ||
                            completed.ticket !== ticket || !physicalFresh(canvas))
                            return DormantPlaceholderResult.REFUSED
                    }
                    else -> return DormantPlaceholderResult.REFUSED
                }
            }
            if (!physicalFresh(canvas)) return DormantPlaceholderResult.REFUSED
            val view = port.prepare(this, message)
            if (!physicalFresh(canvas)) return DormantPlaceholderResult.REFUSED
            val params = FrameLayout.LayoutParams(-1, -1)
            if (!physicalFresh(canvas)) return DormantPlaceholderResult.REFUSED
            port.remove(canvas)
            if (!physicalFresh(canvas)) return DormantPlaceholderResult.REFUSED
            port.add(canvas, view, params)
            if (!physicalFresh(canvas)) return DormantPlaceholderResult.REFUSED
            if (view.parent !== canvas) return DormantPlaceholderResult.REFUSED
            if (!physicalFresh(canvas)) return DormantPlaceholderResult.REFUSED
            return DormantPlaceholderResult.DISPLAYED
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            return DormantPlaceholderResult.REFUSED
        } finally {
            try {
                val ticket = selectedTicket
                val raw = selectedRaw
                val permit = acquired
                if (ticket != null && raw != null && permit != null)
                    denySelectedDormantPlaceholderOld(ticket, raw, identity, guard, permit)
            } finally {
                try { presentation.retireExact(presentationAttempt) }
                finally { acquired?.let { guard.releaseExact(it) } }
            }
        }
    }

    // D304 dormant genuine-event subset. No live caller, native SDK effect or framework wiring.
    private class GenuineLifecycleTurn
    private var genuineLifecycleTurnSlot: GenuineLifecycleTurn? = null

    private enum class GenuineLifecycleEvent(val reason: String) {
        START("FOREGROUND_ENTER"), RESUME("ACTIVITY_RESUME"), PAUSE("ACTIVITY_PAUSE"),
        STOP("BACKGROUND_ENTER"), DESTROY("ACTIVITY_DESTROY"),
    }
    private enum class GenuineLifecycleDisposition {
        NOT_ACCEPTED, REFUSED, STALE, ENTERED_FAILED, COMPLETED, ACTIVATED,
    }
    private enum class GenuineLifecycleEffect {
        NOT_SELECTED, GENUINELY_NON_APPLICABLE, REFUSED, STALE, ENTERED_FAILED, COMPLETED,
    }
    private class GenuineLifecycleResult(
        val disposition: GenuineLifecycleDisposition,
        val sdk: GenuineLifecycleEffect, val map: GenuineLifecycleEffect,
        val failures: List<Throwable>, val enteredEffects: List<String>,
    )

    /**
     * Explicit trusted no-vendor-entry premise, NOT inferred from null/NONE. A future bootstrap
     * control-flow owner may supply this exact private scope only while it proves no vendor init
     * has ever been entered in that context. It must revoke BEFORE any admission/possible entry;
     * it cannot be created for a retry, recovered Activity or unknown history. No issuer/caller
     * exists in D304. This caller-owned negative scope is not a holder history/ready ledger.
     */
    private class NoVendorEntryBootstrap(private val bundle: OriginalAViewOwnerBundle) {
        private val original = Any()
        private var remaining: Any? = original
        fun matches(expected: OriginalAViewOwnerBundle): Boolean =
            bundle === expected && remaining === original
        fun revoke() { remaining = null }
    }

    /** The adapter itself must truthfully know entry; a thrown Unit is not an entered fact. */
    private class GenuineBridgeEntry(val entered: Boolean, val failure: Throwable?)

    /**
     * Synchronous stack-disciplined effects only. Returned component/map MUST come from the
     * supplied raw/component getter; they are effect values, never authority/target selectors.
     * No actual super invocation or native SDK port is constructed by this dormant slice.
     */
    private interface GenuineLifecycleEffectPort {
        fun begin(reason: String): GenuineBridgeEntry
        fun end()
        fun framework(event: GenuineLifecycleEvent)
        fun foreground()
        fun active()
        fun resign()
        fun background()
        fun locationStop()
        fun destroyCleanup()
        fun parent(raw: KNNaviView): android.view.ViewParent?
        fun childCount(canvas: FrameLayout): Int
        fun childAt(canvas: FrameLayout, index: Int): android.view.View?
        fun mapComponent(raw: KNNaviView): Any?
        fun mapView(component: Any): Any?
        fun mapResume(map: Any)
        fun mapPause(map: Any)
    }

    /**
     * D311 owner-only effect seam. No eligibility decision; D304 owns the real event transaction.
     * Literal super access stays in the owning subclass, never in a nested/anonymous adapter.
     */
    private fun invokeDormantOriginalFrameworkLifecycle(event: GenuineLifecycleEvent) {
        when (event) {
            GenuineLifecycleEvent.START -> super.onStart()
            GenuineLifecycleEvent.RESUME -> super.onResume()
            GenuineLifecycleEvent.PAUSE -> super.onPause()
            GenuineLifecycleEvent.STOP -> super.onStop()
            GenuineLifecycleEvent.DESTROY -> super.onDestroy()
        }
    }

    /** Invocation-local external effects only; deterministic fixtures may replace these effects. */
    private interface NativeGenuineLifecycleEffects {
        fun begin(reason: String)
        fun end()
        fun framework(event: GenuineLifecycleEvent)
        fun foreground()
        fun active()
        fun resign()
        fun background()
        fun locationStop()
        fun destroyCleanup()
        fun parent(raw: KNNaviView): android.view.ViewParent?
        fun childCount(canvas: FrameLayout): Int
        fun childAt(canvas: FrameLayout, index: Int): android.view.View?
        fun mapComponent(raw: KNNaviView): Any?
        fun mapView(component: Any): Any?
        fun mapResume(map: Any)
        fun mapPause(map: Any)
    }

    /**
     * One fixed original/event invocation. Negative attempt latches are not lifecycle authority.
     * The trusted begin binding enters the exact bridge whose first statement increments depth.
     */
    private class NativeGenuineLifecycleEffectPort(
        private val event: GenuineLifecycleEvent,
        private val effects: NativeGenuineLifecycleEffects,
    ) : GenuineLifecycleEffectPort {
        private var frameworkAttempted = false
        private var beginAttempted = false
        private var entered = false
        private var endAttempted = false

        override fun framework(event: GenuineLifecycleEvent) {
            check(event == this.event) { "Wrong framework event" }
            check(!frameworkAttempted) { "Framework already attempted" }
            frameworkAttempted = true
            effects.framework(event)
        }

        override fun begin(reason: String): GenuineBridgeEntry {
            if (reason != event.reason || beginAttempted)
                return GenuineBridgeEntry(false, IllegalStateException("Bridge entry refused"))
            beginAttempted = true
            // No pre-entry external work in the production binding. Ordinary delegate failure
            // is after the depth increment; fatal escape has no transactional recovery promise.
            entered = true
            return try {
                effects.begin(reason)
                GenuineBridgeEntry(true, null)
            } catch (failure: Throwable) {
                if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                GenuineBridgeEntry(true, failure)
            }
        }

        override fun end() {
            if (!entered || endAttempted) return
            endAttempted = true
            effects.end()
        }

        override fun foreground() = effects.foreground()
        override fun active() = effects.active()
        override fun resign() = effects.resign()
        override fun background() = effects.background()
        override fun locationStop() = effects.locationStop()
        override fun destroyCleanup() = effects.destroyCleanup()
        override fun parent(raw: KNNaviView) = effects.parent(raw)
        override fun childCount(canvas: FrameLayout) = effects.childCount(canvas)
        override fun childAt(canvas: FrameLayout, index: Int) = effects.childAt(canvas, index)
        override fun mapComponent(raw: KNNaviView) = effects.mapComponent(raw)
        override fun mapView(component: Any) = effects.mapView(component)
        override fun mapResume(map: Any) = effects.mapResume(map)
        override fun mapPause(map: Any) = effects.mapPause(map)
    }

    /** Construction only, product caller0. Captures this original and its exact bridge once. */
    private fun createDormantNativeGenuineLifecyclePort(
        event: GenuineLifecycleEvent,
    ): GenuineLifecycleEffectPort {
        val original = this
        val bridge = activeGuidanceCallbackBridge
        return NativeGenuineLifecycleEffectPort(event, object : NativeGenuineLifecycleEffects {
            override fun begin(reason: String) = bridge.beginExternalEvent(reason)
            override fun end() = bridge.endExternalEvent()
            override fun framework(event: GenuineLifecycleEvent) =
                original.invokeDormantOriginalFrameworkLifecycle(event)
            override fun foreground() = KNSDK.handleWillEnterForeground()
            override fun active() = KNSDK.handleDidBecomeActive()
            override fun resign() = KNSDK.handleWillResignActive()
            override fun background() = KNSDK.handleDidEnterBackground()
            override fun parent(raw: KNNaviView) = raw.parent
            override fun childCount(canvas: FrameLayout) = canvas.childCount
            override fun childAt(canvas: FrameLayout, index: Int) = canvas.getChildAt(index)
            override fun mapComponent(raw: KNNaviView) = raw.mapComponent
            override fun mapView(component: Any) =
                (component as com.kakaomobility.knsdk.ui.component.KNComponentMapView).mapView
            override fun mapResume(map: Any) =
                (map as com.kakaomobility.knsdk.map.knmapview.KNMapView).onResume()
            override fun mapPause(map: Any) =
                (map as com.kakaomobility.knsdk.map.knmapview.KNMapView).onPause()
            override fun locationStop() = original.stopOriginalAOwnedLocation()
            override fun destroyCleanup() = original.destroyOriginalAOwnedResources()
        })
    }

    private fun genuineLifecycleOriginal(bundle: OriginalAViewOwnerBundle): Boolean {
        val observation = activeGuidanceObservation
        return onCustodyLane() && !Thread.holdsLock(observation) &&
            originalAViewOwnerBundleSlot === bundle && bundle.activity.get() === this &&
            bundle.observation.get() === observation && bundle.custody.context === bundle.context
        // Exact slot is the once-published trusted D296 factory product, not a reconstructed tuple.
    }

    /** Negative identity only; even an accepted event that later refuses supersedes its predecessor. */
    private fun issueDormantGenuineLifecycleTurn(
        bundle: OriginalAViewOwnerBundle,
    ): GenuineLifecycleTurn? {
        if (!genuineLifecycleOriginal(bundle)) return null
        return GenuineLifecycleTurn().also { genuineLifecycleTurnSlot = it }
    }

    private fun clearDormantGenuineLifecycleTurn(turn: GenuineLifecycleTurn) {
        if (genuineLifecycleTurnSlot === turn) genuineLifecycleTurnSlot = null
    }

    /** Local-only target snapshot; no root/endpoint, pending/G permit or retained port. */
    private class GenuineLifecycleMapTarget(
        val record: CustodyAttachmentRecord, val raw: KNNaviView,
        val canvas: FrameLayout, val token: LegacyViewAttachmentIdentity.Token,
        val lineage: LegacySdkLineageHolder.Lineage,
    )

    // D319-C1 private outer composition; no product incoming edge.
    private class Group3ResumeSelection(
        val bundle: OriginalAViewOwnerBundle,
        val lineage: LegacySdkLineageHolder.Lineage?,
        val retained: GenuineLifecycleMapTarget?,
        val canvas: FrameLayout?,
    )

    private class Group3ReadinessReceipt(
        val bundle: OriginalAViewOwnerBundle,
        val record: CustodyAttachmentRecord,
        val activity: WeakReference<MainActivity>,
        val observation: WeakReference<ActiveGuidanceObservationState>,
        val raw: WeakReference<KNNaviView>,
        val canvas: WeakReference<FrameLayout>,
    )
    private var group3ReadinessReceiptSlot: Group3ReadinessReceipt? = null

    private enum class Group3Outcome { REFUSED, STALE, ENTERED_FAILED, PRESENTED, VERIFIED }
    private class Group3Result(val outcome: Group3Outcome, val failure: Throwable? = null)
    private class Group3Lost : IllegalStateException()

    /** Getter/effect values only; never retained by a receipt or bundle. */
    private interface Group3MapEffects {
        fun parent(raw: KNNaviView): android.view.ViewParent?
        fun childCount(canvas: FrameLayout): Int
        fun childAt(canvas: FrameLayout): android.view.View?
        fun mapComponent(raw: KNNaviView): Any?
        fun mapView(component: Any): Any?
        fun mapResume(map: Any)
    }
    private class NativeGroup3MapEffects : Group3MapEffects {
        override fun parent(raw: KNNaviView) = raw.parent
        override fun childCount(canvas: FrameLayout) = canvas.childCount
        override fun childAt(canvas: FrameLayout) = canvas.getChildAt(0)
        override fun mapComponent(raw: KNNaviView): Any = raw.mapComponent
        override fun mapView(component: Any): Any =
            (component as com.kakaomobility.knsdk.ui.component.KNComponentMapView).mapView
        override fun mapResume(map: Any) =
            (map as com.kakaomobility.knsdk.map.knmapview.KNMapView).onResume()
    }

    /** Future genuine entry placement is before preparation; this helper has no live caller. */
    private fun loseDormantGroup3GenuineEntry(bundle: OriginalAViewOwnerBundle): Boolean {
        if (!genuineLifecycleOriginal(bundle)) return false
        genuineLifecycleTurnSlot = null
        bundle.presentation.invalidateOriginalInterval()
        val receipt = group3ReadinessReceiptSlot
        if (receipt != null && receipt.bundle === bundle && receipt.activity.get() === this &&
            receipt.observation.get() === activeGuidanceObservation &&
            group3ReadinessReceiptSlot === receipt) group3ReadinessReceiptSlot = null
        return true
    }

    /** Local-only L1/witness capture, immediately before the trusted actual D304 call. */
    private fun selectDormantGroup3Resume(bundle: OriginalAViewOwnerBundle): Group3ResumeSelection? {
        if (!genuineLifecycleOriginal(bundle)) return null
        val lineage = bundle.context.lineageHolder.currentLineage()
        val record = custodyAttachmentRecord
        val raw = naviView
        val canvas = if (::canvasHost.isInitialized) canvasHost else null
        val target = if (record != null && raw != null && canvas != null && lineage != null &&
            record.lineage === lineage && record.view.get() === raw &&
            record.identity === bundle.identity && record.generation === bundle.custody.generation &&
            record.process === bundle.context.hostOwner && record.holder === bundle.context.lineageHolder &&
            record.activity.get() === this && record.observation.get() === activeGuidanceObservation &&
            bundle.identity.matchesCurrent(record.token, record.generation, lineage))
            GenuineLifecycleMapTarget(record, raw, canvas, record.token, lineage) else null
        return Group3ResumeSelection(bundle, lineage, target, canvas)
    }

    private fun group3Base(bundle: OriginalAViewOwnerBundle,
                           lineage: LegacySdkLineageHolder.Lineage): Boolean =
        genuineLifecycleOriginal(bundle) && bundle.context.lineageHolder.matchesCurrent(lineage) &&
            custodyHostCurrent(bundle.custody, activeGuidanceObservation)

    private fun group3OldSlotsAbsent(): Boolean = originalRootCustodySlot == null &&
        originalPairSlot == null && acceptedProducerSlot == null && endpointPublicationSlot == null &&
        pendingCustodyAttachment == null && oldCustodyRetirementBarrier == null

    private fun group3Empty(bundle: OriginalAViewOwnerBundle,
                            lineage: LegacySdkLineageHolder.Lineage, canvas: FrameLayout): Boolean =
        group3Base(bundle, lineage) && ::canvasHost.isInitialized && canvasHost === canvas &&
            group3OldSlotsAbsent() && custodyAttachmentRecord == null && naviView == null &&
            bundle.identity.currentToken() == null

    private fun group3TargetCurrent(bundle: OriginalAViewOwnerBundle,
                                    target: GenuineLifecycleMapTarget): Boolean {
        val record = target.record
        return group3Base(bundle, target.lineage) && ::canvasHost.isInitialized &&
            canvasHost === target.canvas && pendingCustodyAttachment == null && oldCustodyRetirementBarrier == null &&
            custodyAttachmentRecord === record && naviView === target.raw &&
            record.activity.get() === this && record.observation.get() === activeGuidanceObservation &&
            record.view.get() === target.raw && record.process === bundle.context.hostOwner &&
            record.generation === bundle.custody.generation &&
            record.holder === bundle.context.lineageHolder && record.lineage === target.lineage &&
            record.identity === bundle.identity && record.token === target.token &&
            bundle.identity.matchesCurrent(target.token, record.generation, target.lineage) &&
            group3RetainedSlotsConsistent(record, target.raw)
    }

    private fun group3RetainedSlotsConsistent(record: CustodyAttachmentRecord, raw: KNNaviView): Boolean {
        val root = originalRootCustodySlot
        val pair = originalPairSlot
        val producer = acceptedProducerSlot
        val endpoint = endpointPublicationSlot
        if (root != null && (!root.ownsRetirementRecord(this, record) || root.retirementInstallerActive())) return false
        if (pair != null && (pair.attachment !== record || pair.view.get() !== raw || pair.trip.get() == null ||
            pair.claim.hostGeneration !== record.generation || pair.claim.root !== pair.root ||
            (root != null && !root.ownsRetirementPair(pair)))) return false
        if (producer != null && (pair == null || producer.pair !== pair || producer.active || producer.composing)) return false
        if (endpoint != null && (pair == null || pair.publishedEndpoint?.get() !== endpoint ||
            (root != null && !root.ownsRetirementEndpoint(endpoint)))) return false
        return true
    }

    private fun group3Membership(target: GenuineLifecycleMapTarget, effects: Group3MapEffects,
                                 fresh: () -> Boolean): Boolean {
        if (!fresh()) return false
        val parent = effects.parent(target.raw)
        if (!fresh() || parent !== target.canvas) return false
        val count = effects.childCount(target.canvas)
        if (!fresh() || count != 1) return false
        val child = effects.childAt(target.canvas)
        return fresh() && child === target.raw
    }

    /** Required selection/result are synchronous scheduling provenance, never a durable lease. */
    private fun runDormantOriginalAGroup3PostResume(
        selection: Group3ResumeSelection, result: GenuineLifecycleResult,
        effects: Group3MapEffects, factory: () -> DormantPhysicalViewTransport,
    ): Group3Result {
        val bundle = selection.bundle
        val lineage = selection.lineage ?: return Group3Result(Group3Outcome.REFUSED)
        if (!group3Base(bundle, lineage) || result.disposition != GenuineLifecycleDisposition.ACTIVATED ||
            result.sdk != GenuineLifecycleEffect.COMPLETED ||
            (result.map != GenuineLifecycleEffect.GENUINELY_NON_APPLICABLE &&
                result.map != GenuineLifecycleEffect.COMPLETED)) return Group3Result(Group3Outcome.REFUSED)
        val retained = selection.retained
        if ((retained == null) != (result.map == GenuineLifecycleEffect.GENUINELY_NON_APPLICABLE))
            return Group3Result(Group3Outcome.REFUSED)
        val turn = issueDormantGenuineLifecycleTurn(bundle) ?: return Group3Result(Group3Outcome.REFUSED)
        bundle.presentation.invalidateOriginalInterval()
        val previous = group3ReadinessReceiptSlot
        if (previous?.bundle === bundle && group3ReadinessReceiptSlot === previous)
            group3ReadinessReceiptSlot = null
        var outerAttempt: LegacySdkInitPresentationCustody.Attempt? = null
        var transferred = false
        fun turnFresh(): Boolean = group3Base(bundle, lineage) && genuineLifecycleTurnSlot === turn
        try {
            if (retained != null) {
                if (!group3TargetCurrent(bundle, retained)) return Group3Result(Group3Outcome.REFUSED)
                return presentDormantGroup3Target(bundle, retained, turn, effects, false)
            }
            val canvas = selection.canvas ?: return Group3Result(Group3Outcome.REFUSED)
            if (!::canvasHost.isInitialized || canvasHost !== canvas) return Group3Result(Group3Outcome.REFUSED)
            val attempt = bundle.presentation.begin() ?: return Group3Result(Group3Outcome.REFUSED)
            outerAttempt = attempt
            fun attachFresh(): Boolean = turnFresh() && canvasHost === canvas &&
                bundle.presentation.matches(attempt, bundle.custody, this, activeGuidanceObservation)
            if (!attachFresh() || !group3Empty(bundle, lineage, canvas))
                return Group3Result(Group3Outcome.REFUSED)
            val count = effects.childCount(canvas)
            if (!attachFresh() || !group3Empty(bundle, lineage, canvas) || count != 0)
                return Group3Result(Group3Outcome.REFUSED)
            var native: DormantPhysicalViewTransport? = null
            val gated = object : DormantPhysicalViewTransport {
                fun checkFresh() { if (!attachFresh()) throw Group3Lost() }
                override fun construct(activity: MainActivity): KNNaviView {
                    checkFresh()
                    val port = factory()
                    checkFresh()
                    native = port
                    val raw = port.construct(activity)
                    checkFresh()
                    return raw
                }
                override fun configure(view: KNNaviView) {
                    checkFresh(); requireNotNull(native).configure(view); checkFresh()
                }
                override fun remove(canvas: FrameLayout) {
                    checkFresh(); requireNotNull(native).remove(canvas); checkFresh()
                }
                override fun add(canvas: FrameLayout, view: KNNaviView, params: FrameLayout.LayoutParams) {
                    checkFresh(); requireNotNull(native).add(canvas, view, params); checkFresh()
                }
            }
            if (!attachFresh() || !group3Empty(bundle, lineage, canvas))
                return Group3Result(Group3Outcome.REFUSED)
            // The exact contiguous entry gates above establish D293 acceptance before transfer.
            transferred = true
            val attached = installDormantPhysicalView(bundle.custody, bundle.presentation, attempt,
                bundle.guard, lineage, bundle.identity, gated)
            if (attached == DormantPhysicalViewResult.NOT_ACCEPTED) transferred = false
            if (attached != DormantPhysicalViewResult.ATTACHED) return Group3Result(Group3Outcome.REFUSED)
            if (!turnFresh()) return Group3Result(Group3Outcome.STALE)
            val record = custodyAttachmentRecord ?: return Group3Result(Group3Outcome.REFUSED)
            val raw = naviView ?: return Group3Result(Group3Outcome.REFUSED)
            val target = GenuineLifecycleMapTarget(record, raw, canvas, record.token, lineage)
            return presentDormantGroup3Target(bundle, target, turn, effects, true)
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            return Group3Result(if (turnFresh()) Group3Outcome.ENTERED_FAILED else Group3Outcome.STALE, failure)
        } finally {
            try { if (!transferred) outerAttempt?.let { bundle.presentation.retireExact(it) } }
            finally { clearDormantGenuineLifecycleTurn(turn) }
        }
    }

    private fun presentDormantGroup3Target(
        bundle: OriginalAViewOwnerBundle, target: GenuineLifecycleMapTarget,
        turn: GenuineLifecycleTurn, effects: Group3MapEffects, resume: Boolean,
    ): Group3Result {
        val attempt = bundle.presentation.begin() ?: return Group3Result(Group3Outcome.REFUSED)
        var candidate: Group3ReadinessReceipt? = null
        var retired = false
        fun fresh(): Boolean = genuineLifecycleTurnSlot === turn && group3TargetCurrent(bundle, target) &&
            bundle.presentation.matches(attempt, bundle.custody, this, activeGuidanceObservation)
        try {
            if (!group3Membership(target, effects, ::fresh))
                return Group3Result(if (fresh()) Group3Outcome.REFUSED else Group3Outcome.STALE)
            if (resume) {
                if (!fresh()) return Group3Result(Group3Outcome.STALE)
                val component = effects.mapComponent(target.raw)
                if (!fresh()) return Group3Result(Group3Outcome.STALE)
                if (component == null) return Group3Result(Group3Outcome.REFUSED)
                val map = effects.mapView(component)
                if (!fresh()) return Group3Result(Group3Outcome.STALE)
                if (map == null) return Group3Result(Group3Outcome.REFUSED)
                effects.mapResume(map)
                if (!fresh()) return Group3Result(Group3Outcome.STALE)
            }
            if (!fresh()) return Group3Result(Group3Outcome.STALE)
            candidate = Group3ReadinessReceipt(bundle, target.record, WeakReference(this),
                WeakReference(activeGuidanceObservation), WeakReference(target.raw), WeakReference(target.canvas))
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            return Group3Result(if (fresh()) Group3Outcome.ENTERED_FAILED else Group3Outcome.STALE, failure)
        } finally {
            retired = bundle.presentation.retireExact(attempt)
        }
        // No external seam between terminal checks, exact own turn clear and receipt publication.
        if (!retired || genuineLifecycleTurnSlot !== turn || !group3TargetCurrent(bundle, target))
            return Group3Result(Group3Outcome.STALE)
        clearDormantGenuineLifecycleTurn(turn)
        if (genuineLifecycleTurnSlot != null || !group3TargetCurrent(bundle, target))
            return Group3Result(Group3Outcome.STALE)
        group3ReadinessReceiptSlot = requireNotNull(candidate)
        return Group3Result(if (resume) Group3Outcome.PRESENTED else Group3Outcome.VERIFIED)
    }

    /** Private snapshot only. Query never issues a turn or map effect or returns an action lease. */
    private fun queryDormantGroup3Readiness(bundle: OriginalAViewOwnerBundle,
                                           effects: Group3MapEffects): Boolean {
        val receipt = group3ReadinessReceiptSlot ?: return false
        if (receipt.bundle !== bundle || receipt.activity.get() !== this ||
            receipt.observation.get() !== activeGuidanceObservation || genuineLifecycleTurnSlot != null)
            return false
        val raw = receipt.raw.get() ?: return false
        val canvas = receipt.canvas.get() ?: return false
        val record = receipt.record
        val target = GenuineLifecycleMapTarget(record, raw, canvas, record.token, record.lineage)
        if (!group3TargetCurrent(bundle, target)) return false
        val attempt = bundle.presentation.begin() ?: return false
        var positive = false
        var retired = false
        fun fresh(): Boolean = group3ReadinessReceiptSlot === receipt && genuineLifecycleTurnSlot == null &&
            group3TargetCurrent(bundle, target) &&
            bundle.presentation.matches(attempt, bundle.custody, this, activeGuidanceObservation)
        try { positive = group3Membership(target, effects, ::fresh) }
        catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
        } finally { retired = bundle.presentation.retireExact(attempt) }
        return positive && retired && group3ReadinessReceiptSlot === receipt &&
            genuineLifecycleTurnSlot == null && group3TargetCurrent(bundle, target)
    }


    /**
     * Actual private orchestration, product caller0. Fixed original tuple and L selected only at
     * entry. All external seams return before any H entry; all H callbacks mutate exact O only.
     * Private sole-D287 V producers/serialized mediated canvas writers remain trusted premises.
     */
    private fun forwardDormantOriginalAGenuineLifecycle(
        bundle: OriginalAViewOwnerBundle, event: GenuineLifecycleEvent,
        bootstrap: NoVendorEntryBootstrap?, port: GenuineLifecycleEffectPort,
    ): GenuineLifecycleResult {
        val failures = mutableListOf<Throwable>()
        val enteredEffects = mutableListOf<String>()
        fun attempt(name: String, effect: () -> Unit): Boolean {
            enteredEffects.add(name)
            return try { effect(); true } catch (failure: Throwable) {
                if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                failures.add(failure); false
            }
        }
        val turn = issueDormantGenuineLifecycleTurn(bundle)
        if (turn == null) {
            attempt("framework") { port.framework(event) }
            return GenuineLifecycleResult(GenuineLifecycleDisposition.NOT_ACCEPTED,
                GenuineLifecycleEffect.NOT_SELECTED, GenuineLifecycleEffect.NOT_SELECTED,
                failures.toList(), enteredEffects.toList())
        }
        val observation = activeGuidanceObservation
        val context = bundle.context
        val custody = bundle.custody
        val generation = custody.generation
        val presentation = bundle.presentation
        val identity = bundle.identity
        val guard = bundle.guard
        val process = context.hostOwner
        val holder = context.lineageHolder
        val lineage = if (event == GenuineLifecycleEvent.DESTROY) null else holder.currentLineage()
        val canvas = if (::canvasHost.isInitialized) canvasHost else null
        val selectedRecord = custodyAttachmentRecord
        val selectedRaw = naviView
        var prepared: LegacyActivityHostCustody.ResumeInvocation? = null
        var bridgeEntered = false
        var frameworkAttempted = false
        var frameworkSucceeded = false
        var endSucceeded = false
        var lossReturned = false
        var clearApplied = false
        var refused = false
        var stale = false
        var activated = false
        var sdk = GenuineLifecycleEffect.NOT_SELECTED
        var map = GenuineLifecycleEffect.NOT_SELECTED
        var mapTarget: GenuineLifecycleMapTarget? = null
        var absenceProved = false

        fun original(): Boolean = genuineLifecycleOriginal(bundle) &&
            activeGuidanceObservation === observation && bundle.context === context &&
            bundle.custody === custody && custody.context === context &&
            custody.generation === generation && bundle.presentation === presentation &&
            bundle.identity === identity && bundle.guard === guard &&
            context.hostOwner === process && context.lineageHolder === holder
        fun current(): Boolean {
            val fresh = original() && genuineLifecycleTurnSlot === turn
            if (!fresh) stale = true
            return fresh
        }
        fun physicalHost(positive: Boolean): Boolean {
            if (!current() || !lossReturned || (positive && !clearApplied)) return false
            // Immediate no-O before both local H acquisitions, with no external/O seam.
            if (Thread.holdsLock(observation)) return false
            val diagnostic = generation.inspect()
            if (diagnostic.released || diagnostic.state != LegacyHostGeneration.State.ATTACHED_INACTIVE)
                return false
            if (Thread.holdsLock(observation)) return false
            val effect = process.effectAtDelivery(generation, null, null, this, observation)
            return effect == LegacyHostGeneration.Effect.HOST_STALE_CLEARED ||
                (!positive && effect == LegacyHostGeneration.Effect.CLEANUP_UNKNOWN)
        }
        fun noEntry(): Boolean {
            if (lineage != null || bootstrap == null || !bootstrap.matches(bundle)) return false
            val state = holder.inspect()
            return state.requestPhase == LegacySdkLineageHolder.RequestPhase.NONE &&
                !state.lineageAvailable
        }
        fun sdkEvidence(positive: Boolean): Boolean = physicalHost(positive) &&
            (lineage?.let { holder.matchesCurrent(it) } ?: noEntry())
        fun fixedCanvas(): Boolean = canvas != null && ::canvasHost.isInitialized && canvasHost === canvas
        fun emptyLocal(): Boolean = fixedCanvas() && naviView == null &&
            custodyAttachmentRecord == null && selectedRaw == null && selectedRecord == null &&
            identity.currentToken() == null && pendingCustodyAttachment == null &&
            oldCustodyRetirementBarrier == null && originalRootCustodySlot == null &&
            originalPairSlot == null && acceptedProducerSlot == null && endpointPublicationSlot == null
        fun absenceFresh(positive: Boolean): Boolean = sdkEvidence(positive) && emptyLocal()
        fun targetFresh(target: GenuineLifecycleMapTarget, positive: Boolean): Boolean {
            val record = target.record
            if (!physicalHost(positive) || !fixedCanvas() || canvas !== target.canvas ||
                custodyAttachmentRecord !== record || selectedRecord !== record ||
                naviView !== target.raw || selectedRaw !== target.raw ||
                record.activity.get() !== this || record.observation.get() !== observation ||
                record.view.get() !== target.raw || record.process !== process ||
                record.generation !== generation || record.holder !== holder ||
                record.identity !== identity || record.token !== target.token ||
                record.lineage !== target.lineage || lineage !== target.lineage ||
                !holder.matchesCurrent(target.lineage) ||
                !identity.matchesCurrent(target.token, generation, target.lineage) ||
                pendingCustodyAttachment != null || oldCustodyRetirementBarrier != null) return false
            // Existing slots can veto, never grant permission. Healthy attachment-only is allowed.
            val root = originalRootCustodySlot
            val pair = originalPairSlot
            val producer = acceptedProducerSlot
            val endpoint = endpointPublicationSlot
            if (root != null && (!root.ownsRetirementRecord(this, record) ||
                    root.retirementInstallerActive())) return false
            if (pair != null && (pair.attachment !== record || pair.view.get() !== target.raw ||
                    pair.trip.get() == null || pair.claim.hostGeneration !== generation ||
                    pair.claim.root !== pair.root || (root != null && !root.ownsRetirementPair(pair))))
                return false
            if (producer != null && (pair == null || producer.pair !== pair ||
                    producer.active || producer.composing)) return false
            if (endpoint != null && (pair == null || pair.publishedEndpoint?.get() !== endpoint ||
                    (root != null && !root.ownsRetirementEndpoint(endpoint)))) return false
            return current()
        }
        fun refuseMap(): GenuineLifecycleEffect {
            refused = true
            return if (stale) GenuineLifecycleEffect.STALE else GenuineLifecycleEffect.REFUSED
        }
        fun mapForward(positive: Boolean): GenuineLifecycleEffect {
            if (!fixedCanvas()) return refuseMap()
            if (selectedRecord == null || selectedRaw == null) {
                if (!absenceFresh(positive)) return refuseMap()
                var count = -1
                val succeeded = attempt("childCount") { count = port.childCount(requireNotNull(canvas)) }
                val fresh = absenceFresh(positive)
                if (!succeeded) return GenuineLifecycleEffect.ENTERED_FAILED
                if (!fresh || count != 0) return refuseMap()
                absenceProved = true
                return GenuineLifecycleEffect.GENUINELY_NON_APPLICABLE
            }
            val target = GenuineLifecycleMapTarget(selectedRecord, selectedRaw,
                requireNotNull(canvas), selectedRecord.token, selectedRecord.lineage)
            mapTarget = target
            if (!targetFresh(target, positive)) return refuseMap()
            var parent: android.view.ViewParent? = null
            val parentSucceeded = attempt("parent") { parent = port.parent(target.raw) }
            val parentFresh = targetFresh(target, positive)
            if (!parentSucceeded) return GenuineLifecycleEffect.ENTERED_FAILED
            if (!parentFresh || parent !== target.canvas) return refuseMap()
            var count = -1
            val childCountSucceeded = attempt("childCount") { count = port.childCount(target.canvas) }
            val childCountFresh = targetFresh(target, positive)
            if (!childCountSucceeded) return GenuineLifecycleEffect.ENTERED_FAILED
            if (!childCountFresh || count != 1) return refuseMap()
            var child: android.view.View? = null
            val childAtSucceeded = attempt("childAt") { child = port.childAt(target.canvas, 0) }
            val childAtFresh = targetFresh(target, positive)
            if (!childAtSucceeded) return GenuineLifecycleEffect.ENTERED_FAILED
            if (!childAtFresh || child !== target.raw) return refuseMap()
            var component: Any? = null
            val mapComponentSucceeded = attempt("mapComponent") { component = port.mapComponent(target.raw) }
            val mapComponentFresh = targetFresh(target, positive)
            if (!mapComponentSucceeded) return GenuineLifecycleEffect.ENTERED_FAILED
            if (!mapComponentFresh || component == null) return refuseMap()
            var physicalMap: Any? = null
            val mapViewSucceeded = attempt("mapView") { physicalMap = port.mapView(requireNotNull(component)) }
            val mapViewFresh = targetFresh(target, positive)
            if (!mapViewSucceeded) return GenuineLifecycleEffect.ENTERED_FAILED
            if (!mapViewFresh || physicalMap == null) return refuseMap()
            val succeeded = attempt(if (positive) "mapResume" else "mapPause") {
                if (positive) port.mapResume(requireNotNull(physicalMap))
                else port.mapPause(requireNotNull(physicalMap))
            }
            val fresh = targetFresh(target, positive)
            return when {
                !succeeded -> GenuineLifecycleEffect.ENTERED_FAILED
                !fresh -> refuseMap()
                else -> GenuineLifecycleEffect.COMPLETED
            }
        }
        fun sdkForward(positive: Boolean): GenuineLifecycleEffect {
            if (!sdkEvidence(positive)) {
                refused = true
                return if (stale) GenuineLifecycleEffect.STALE else GenuineLifecycleEffect.REFUSED
            }
            if (lineage == null) return GenuineLifecycleEffect.GENUINELY_NON_APPLICABLE
            val succeeded = attempt("sdk" + event.name) {
                when (event) {
                    GenuineLifecycleEvent.START -> port.foreground()
                    GenuineLifecycleEvent.RESUME -> port.active()
                    GenuineLifecycleEvent.PAUSE -> port.resign()
                    GenuineLifecycleEvent.STOP -> port.background()
                    GenuineLifecycleEvent.DESTROY -> error("Destroy selects no SDK effect")
                }
            }
            val fresh = sdkEvidence(positive)
            return when {
                !succeeded -> GenuineLifecycleEffect.ENTERED_FAILED
                !fresh -> { refused = true
                    if (stale) GenuineLifecycleEffect.STALE else GenuineLifecycleEffect.REFUSED }
                else -> GenuineLifecycleEffect.COMPLETED
            }
        }
        fun framework() {
            if (frameworkAttempted) return
            frameworkAttempted = true
            frameworkSucceeded = attempt("framework") { port.framework(event) }
            current()
        }

        try {
            var beginFailure: Throwable? = null
            try {
                enteredEffects.add("bridgeBegin")
                val entry = port.begin(event.reason)
                bridgeEntered = entry.entered
                beginFailure = entry.failure
                if (!entry.entered && beginFailure == null)
                    beginFailure = IllegalStateException("Bridge did not enter")
            } catch (failure: Throwable) {
                if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                beginFailure = failure // No entered-after-failure inference from an ordinary throw.
            }
            beginFailure?.let { failures.add(it) }
            if (current()) {
                // R before F, outside the short H->O callback. Already-empty false is normal.
                attempt("presentationLoss") { presentation.invalidateOriginalInterval() }
                if (current()) {
                    val clear: (Any) -> Unit = { exact ->
                        check(exact === observation)
                        beginFailure?.let { throw IllegalStateException("Bridge entry failed", it) }
                        observation.onLifecycleDiscontinuity(event.reason)
                    }
                    // current() includes actual lane/no-O, immediately before contiguous F entry.
                    when (event) {
                        GenuineLifecycleEvent.RESUME -> {
                            when (val outcome = custody.prepareResume(clear)) {
                                is LegacyActivityHostCustody.ResumePreparation.Prepared -> {
                                    prepared = outcome.invocation; clearApplied = true
                                }
                                else -> refused = true
                            }
                        }
                        else -> {
                            val outcome = when (event) {
                                GenuineLifecycleEvent.START -> custody.clearForStart(clear)
                                GenuineLifecycleEvent.PAUSE -> custody.clearForPause(clear)
                                GenuineLifecycleEvent.STOP -> custody.clearForStop(clear)
                                GenuineLifecycleEvent.DESTROY -> custody.destroy(clear)
                                GenuineLifecycleEvent.RESUME -> error("Handled above")
                            }
                            clearApplied = outcome is LegacyHostGeneration.Result.Applied
                            if (!clearApplied) refused = true
                        }
                    }
                    lossReturned = true
                    if (event == GenuineLifecycleEvent.DESTROY && current())
                        attempt("viewLoss") { identity.invalidateOwnerInterval() }
                }
            }
            when (event) {
                GenuineLifecycleEvent.START, GenuineLifecycleEvent.RESUME -> {
                    framework()
                    if (frameworkSucceeded && failures.isEmpty() && clearApplied && current()) {
                        sdk = sdkForward(true)
                        if (event == GenuineLifecycleEvent.RESUME &&
                            (sdk == GenuineLifecycleEffect.COMPLETED ||
                                sdk == GenuineLifecycleEffect.GENUINELY_NON_APPLICABLE))
                            map = mapForward(true)
                    } else refused = true
                }
                GenuineLifecycleEvent.PAUSE -> {
                    if (beginFailure == null && physicalHost(false)) map = mapForward(false)
                    else refused = true
                    // Ordinary map failure does not erase independently fresh exact-L teardown.
                    if (beginFailure == null && current()) sdk = sdkForward(false)
                }
                GenuineLifecycleEvent.STOP -> {
                    if (beginFailure == null && physicalHost(false))
                        attempt("locationStop") { port.locationStop() }
                    else refused = true
                    if (beginFailure == null && current()) sdk = sdkForward(false)
                }
                GenuineLifecycleEvent.DESTROY -> {
                    if (current() && lossReturned)
                        attempt("destroyCleanup") { port.destroyCleanup() }
                }
            }
        } finally {
            try { framework() }
            finally {
                try {
                    if (bridgeEntered) endSucceeded = attempt("bridgeEnd") { port.end() }
                    current()
                    // Synchronous nested scopes must have ended before this own end returns.
                    if (event == GenuineLifecycleEvent.RESUME && failures.isEmpty() &&
                        frameworkSucceeded && endSucceeded && prepared != null &&
                        (sdk == GenuineLifecycleEffect.COMPLETED ||
                            sdk == GenuineLifecycleEffect.GENUINELY_NON_APPLICABLE) &&
                        (map == GenuineLifecycleEffect.COMPLETED ||
                            map == GenuineLifecycleEffect.GENUINELY_NON_APPLICABLE) &&
                        current() && sdkEvidence(true) &&
                        (mapTarget?.let { targetFresh(it, true) } ?:
                            (absenceProved && absenceFresh(true)))) {
                        // No external seam after this local check. Exact core consumes the token.
                        when (custody.completeResume(requireNotNull(prepared))) {
                            LegacyActivityHostCustody.ResumeCompletion.Activated -> activated = true
                            LegacyActivityHostCustody.ResumeCompletion.Stale -> stale = true
                            is LegacyActivityHostCustody.ResumeCompletion.Refused -> refused = true
                        }
                    }
                } finally {
                    try {
                        val token = prepared
                        if (!activated && token != null && original()) custody.abandonResume(token)
                    } finally { clearDormantGenuineLifecycleTurn(turn) }
                }
            }
        }
        val disposition = when {
            stale -> GenuineLifecycleDisposition.STALE
            failures.isNotEmpty() -> GenuineLifecycleDisposition.ENTERED_FAILED
            activated -> GenuineLifecycleDisposition.ACTIVATED
            refused || event == GenuineLifecycleEvent.RESUME -> GenuineLifecycleDisposition.REFUSED
            else -> GenuineLifecycleDisposition.COMPLETED
        }
        return GenuineLifecycleResult(disposition, sdk, map, failures.toList(), enteredEffects.toList())
    }


    private class CustodyLaunchInputs(
        val goal: ActiveGuidancePoiObservation,
        val stops: List<ActiveGuidancePoiObservation>,
        val options: ActiveGuidanceRequestedRouteOptions,
    ) {
        fun copyExact() = CustodyLaunchInputs(goal.copy(), stops.map { it.copy() }, options.copy())
    }

    private class CustodyRawCapsule(
        var activity: MainActivity?,
        var observation: ActiveGuidanceObservationState?,
        var view: KNNaviView?,
        var driver: OriginalLaunchCustodyDriver?,
        var inputs: CustodyLaunchInputs?,
        var trip: com.kakaomobility.knsdk.trip.kntrip.KNTrip? = null,
    ) {
        fun clear() {
            activity = null
            observation = null
            view = null
            driver = null
            inputs = null
            trip = null
        }
    }

    /** Named transport only. The fake owns no authority to supply a root, step, or tuple. */
    private interface OriginalLaunchCustodyDriver {
        fun startWorker(command: CustodyWorkerCommand)
        fun makeTrip(reply: CustodyFactoryReply)
        fun requestRoute(trip: com.kakaomobility.knsdk.trip.kntrip.KNTrip, reply: CustodyRouteReply)
        fun dispatchRoute(command: CustodyRouteCommand)
        fun dispatchFinal(command: CustodyFinalCommand)
        fun enqueueFinal(arrival: CustodyFinalArrival)
    }

    private class CustodyWorkerCommand(
        private val owner: OriginalRootLaunchCustody,
        val child: AppWideFactoryAdmission.WorkStep,
        val parent: AppWideFactoryAdmission.LegacyRoot,
    ) {
        fun run() = owner.runWorker(this)
    }

    private class CustodyRouteCommand(
        private val owner: OriginalRootLaunchCustody,
        val child: AppWideFactoryAdmission.WorkStep,
        val parent: AppWideFactoryAdmission.WorkStep,
    ) {
        fun run() = owner.runRoute(this)
    }

    private class CustodyFinalCommand(
        private val owner: OriginalRootLaunchCustody,
        val child: AppWideFactoryAdmission.WorkStep,
        val parent: AppWideFactoryAdmission.WorkStep,
    ) {
        fun run() = owner.runFinal(this)
    }

    private class CustodyFactoryReply(
        private val owner: OriginalRootLaunchCustody,
        private val sink: LegacyTerminalSettlementAdapter.ResponseSink,
        val invocation: Any,
    ) {
        fun deliver(error: KNError?, trip: com.kakaomobility.knsdk.trip.kntrip.KNTrip?): Boolean =
            sink.accept { owner.factoryReducer(this, error, trip) }
    }

    private class CustodyRouteReply(
        private val owner: OriginalRootLaunchCustody,
        private val sink: LegacyTerminalSettlementAdapter.ResponseSink,
        val invocation: Any,
    ) {
        fun deliver(error: KNError?, routes: List<KNRoute>?): Boolean =
            sink.accept { owner.routeReducer(this, error, routes) }
    }

    private class CustodyFinalArrival(private val gate: CustodyFinalArrivalGate) {
        fun run() = gate.arrive()
    }

    private class CustodyFinalArrivalGate(
        private val owner: OriginalRootLaunchCustody,
        private val command: CustodyFinalCommand,
        private val sink: LegacyTerminalSettlementAdapter.ResponseSink,
        val invocation: Any,
    ) {
        private val lock = Any()
        private var arrived = false
        private var enqueueReturned = false
        private var failed = false
        private var consumed = false
        val arrival = CustodyFinalArrival(this)
        fun fail() { synchronized(lock) { failed = true } }
        fun returned() { synchronized(lock) { enqueueReturned = true }; drain() }
        fun arrive() { synchronized(lock) { arrived = true }; drain() }
        private fun drain() {
            val ready = synchronized(lock) {
                if (!arrived || !enqueueReturned || failed || consumed) false
                else { consumed = true; true }
            }
            if (!ready) return
            if (!owner.onOriginalLane()) { owner.retire(); return }
            try {
                sink.accept { owner.finalReducer(command, this) }
            } catch (failure: Throwable) {
                owner.retire()
                throw failure
            }
        }
        fun admitted(command: CustodyFinalCommand): Boolean =
            synchronized(lock) { this.command === command && arrived && enqueueReturned &&
                !failed && consumed }
    }

    /**
     * One immutable original root and one Pco-backed S. The only entry to the
     * accepted body is the handler of its own final S child.
     */
    private interface AcceptedGuidanceAccess {
        fun read(): KNDriveGuidance?
    }

    private object RealAcceptedGuidanceAccess : AcceptedGuidanceAccess {
        override fun read(): KNDriveGuidance? = KNSDK.sharedGuidance()
    }

    private class OriginalRootLaunchCustody private constructor(
        private val activity: WeakReference<MainActivity>,
        private val attachment: CustodyAttachmentRecord,
        private val ownership: LegacyGuidanceOwnership,
        private val admission: AppWideFactoryAdmission,
        private val settlement: LegacyTerminalSettlementAdapter,
        private val root: AppWideFactoryAdmission.LegacyRoot,
        private val initial: AppWideFactoryAdmission.WorkStep,
        private val mode: LegacyGuidanceOwnership.Mode,
        private val guidanceAccess: AcceptedGuidanceAccess,
        private var capsule: CustodyRawCapsule?,
    ) {
        private enum class RouteDecision { UNSET, SUCCESS, ERROR, EMPTY, STALE, INVALID, UNCERTAIN }
        private enum class HostAcquisition { NOT_STARTED, ACQUIRING, CLOSED_NO_CLAIM, EXACT_RESULT }
        private enum class HostDrainResult {
            PENDING_MONITOR, AWAITING_RESULT, NO_CLAIM, ALREADY_ATTEMPTED,
            EXACT_PENDING_CLEARED, NOT_CLEARED, REFUSED_STALE, REFUSED_OTHER,
            BLOCKED_UNAVAILABLE, FAILED_UNKNOWN, ONWARD_NOT_OWNER,
        }
        private enum class CleanupDisposition { NO_ENTRY, ONWARD_ARMED_TRANSFERRED }
        /** SDK-free, exact one-claim debt. Original host/observation remain in existing weak records. */
        private class ExactHostCleanupDebt(
            val ownerStamp: Any,
            val process: LegacyHostGeneration.ProcessOwner,
            val generation: LegacyHostGeneration,
            val root: AppWideFactoryAdmission.LegacyRoot,
            val claim: LegacyHostGeneration.LaunchClaim,
            val originalOwnerMarker: Any,
        )
        private val lock = Any()
        private val worker = CustodyWorkerCommand(this, initial, root)
        private var workerContinuation: (() -> Unit)? = null
        private var routeCommand: CustodyRouteCommand? = null
        private var routeStep: AppWideFactoryAdmission.WorkStep? = null
        private var finalCommand: CustodyFinalCommand? = null
        private var finalGate: CustodyFinalArrivalGate? = null
        private var factoryReply: CustodyFactoryReply? = null
        private var routeReply: CustodyRouteReply? = null
        private var prepared: LegacyGuidancePreparedEvidence? = null
        private var key: LegacyGuidancePreparedEvidence.RawCaptureKey? = null
        private var early: LegacyGuidancePreparedEvidence.EarlyEvidence? = null
        private var claim: LegacyHostGeneration.LaunchClaim? = null
        private var binding: LegacyGuidancePreparedEvidence.ClaimBinding? = null
        private var tripAssigned = false
        private var decision = RouteDecision.UNSET
        private var retired = false
        private var finalVisiting = false
        private var acceptedCount = 0
        private var finalHandlerCount = 0
        private var terminalTailSeen = false
        private val hostCleanupOwnerStamp = Any()
        private var hostAcquisition = HostAcquisition.NOT_STARTED
        private var hostCleanupDebt: ExactHostCleanupDebt? = null
        private var hostCleanupAttempting = false
        private var hostCleanupResult: HostDrainResult? = null
        private var hostCleanupRefusal: LegacyHostGeneration.Refusal? = null
        private var rawConsumed = false
        private var assemblyAttempted = false
        private var composeBinding: LegacyGuidanceFirstStartAssociation.Binding? = null
        private var composeEndpoint: LegacyGuidanceHostIngress? = null
        private var endpointDisposalAttempted = false
        private var endpointDispositionConfirmed = false
        private var cleanupUnresolved = false
        private var cleanupDisposition = CleanupDisposition.NO_ENTRY
        // Facts issued by the rightful lexical installer, never reconstructed from SDK getters.
        private var sdkSlotCleanupRequired = false
        private var sdkSlotCleanupConfirmed = false
        private var retirementExternalAttempted = false
        private var retirementExternalFinished = false
        private var retirementGate: CustodyFinalArrivalGate? = null

        fun ownsRetirementRecord(a: MainActivity, record: CustodyAttachmentRecord): Boolean =
            synchronized(lock) { activity.get() === a && attachment === record }
        fun ownsRetirementPair(pair: OriginalPair): Boolean = synchronized(lock) {
            pair.attachment === attachment && pair.key === key && pair.root === root &&
                pair.claim === claim && pair.mode == mode
        }
        fun ownsRetirementEndpoint(endpoint: LegacyGuidanceHostIngress): Boolean {
            val exactBinding = endpoint.weakIngress.binding
            return ownsRetirementBinding(exactBinding) && synchronized(lock) {
                composeEndpoint === endpoint && composeBinding === exactBinding
            }
        }
        fun ownsRetirementBinding(b: LegacyGuidanceFirstStartAssociation.Binding): Boolean = synchronized(lock) {
            val p = prepared
            val c = binding
            p != null && c != null && b.ownership === ownership && b.attempt === p.attempt &&
                b.identity.mode == mode && b.identity.root === p.rootMarker &&
                b.identity.claim === c.claimMarker && c.claim === claim &&
                b.identity.lineage === p.lineageMarker && b.identity.host === p.hostMarker &&
                b.identity.view === p.viewMarker
        }
        fun retirementTransferred(): Boolean = synchronized(lock) {
            cleanupDisposition == CleanupDisposition.ONWARD_ARMED_TRANSFERRED
        }
        fun retirementInstallerActive(): Boolean = synchronized(lock) { finalVisiting }
        fun retirementEntered(): Boolean = ownership.inspect().let {
            it.phase == LegacyGuidanceOwnership.Phase.CONSUMED || it.reuseConsumed
        }

        /** Snapshot only; no core/external call runs under the owner lock. */
        fun retirementUnresolvedReason(): OldRetirementReason? {
            val local = synchronized(lock) {
                when {
                    finalVisiting -> OldRetirementReason.ACTIVE_INSTALLER
                    cleanupUnresolved || (endpointDisposalAttempted && !endpointDispositionConfirmed) ->
                        OldRetirementReason.ENDPOINT_UNRESOLVED
                    !retirementExternalFinished -> OldRetirementReason.LOCAL_CLEANUP
                    hostCleanupAttempting || hostAcquisition == HostAcquisition.ACQUIRING -> OldRetirementReason.HOST_DEBT
                    hostCleanupDebt != null && hostCleanupResult != HostDrainResult.EXACT_PENDING_CLEARED -> OldRetirementReason.HOST_DEBT
                    hostCleanupDebt == null && hostAcquisition != HostAcquisition.CLOSED_NO_CLAIM -> OldRetirementReason.HOST_DEBT
                    sdkSlotCleanupRequired && !sdkSlotCleanupConfirmed -> OldRetirementReason.SDK_SLOT_DEBT
                    composeEndpoint != null || composeBinding != null && !endpointDispositionConfirmed -> OldRetirementReason.ENDPOINT_UNRESOLVED
                    else -> null
                }
            }
            if (local != null) return local
            val p = prepared ?: return null
            val c = ownership.inspect()
            return if (!p.inspect().retired || c.phase != LegacyGuidanceOwnership.Phase.PREPARED ||
                !c.preparationDisarmed || c.reuseConsumed || c.cleanupFailed)
                OldRetirementReason.LOCAL_CLEANUP else null
        }

        companion object {
            fun create(
                a: MainActivity, record: CustodyAttachmentRecord,
                ownership: LegacyGuidanceOwnership, admission: AppWideFactoryAdmission,
                driver: OriginalLaunchCustodyDriver, mode: LegacyGuidanceOwnership.Mode,
                inputs: CustodyLaunchInputs,
                guidanceAccess: AcceptedGuidanceAccess,
            ): OriginalRootLaunchCustody? {
                if (!a.onCustodyLane() || a.originalRootCustodySlot != null ||
                    a.custodyAttachmentRecord !== record) return null
                val view = record.view.get() ?: return null
                val observation = record.observation.get() ?: return null
                if (record.activity.get() !== a || observation !== a.activeGuidanceObservation ||
                    a.naviView !== view || !a::canvasHost.isInitialized ||
                    view.parent !== a.canvasHost ||
                    !record.holder.matchesCurrent(record.lineage) ||
                    !record.identity.matchesCurrent(record.token, record.generation, record.lineage))
                    return null
                val root = admission.beginLegacyRoot(AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH)
                    ?: return null
                val initial = admission.registerInitialStep(
                    root, AppWideFactoryAdmission.StepStage.ORDINARY_WORKER) ?: return null
                val settlement = LegacyTerminalSettlementAdapter(admission)
                val owner = OriginalRootLaunchCustody(WeakReference(a), record, ownership,
                    admission, settlement, root, initial, mode, guidanceAccess,
                    CustodyRawCapsule(a, observation, view, driver, inputs.copyExact()))
                a.originalRootCustodySlot = owner
                try {
                    settlement.watchRoot(root, initial) { tail ->
                        if (tail.root === root) synchronized(owner.lock) { owner.terminalTailSeen = true }
                    }
                    if (!owner.prepareAndClaim()) { owner.retire(); return null }
                    return owner
                } catch (failure: Throwable) {
                    owner.retire()
                    throw failure
                }
            }
        }

        private fun currentCap(): CustodyRawCapsule? = synchronized(lock) {
            if (retired) null else capsule
        }
        fun onOriginalLane(): Boolean = activity.get()?.onCustodyLane() == true
        private fun fresh(cap: CustodyRawCapsule): Boolean {
            val a = cap.activity ?: return false
            val o = cap.observation ?: return false
            val w = cap.view ?: return false
            return onOriginalLane() && a.originalRootCustodySlot === this &&
                a.custodyAttachmentRecord === attachment &&
                attachment.activity.get() === a && attachment.observation.get() === o &&
                attachment.view.get() === w && a.activeGuidanceObservation === o &&
                a.naviView === w && a::canvasHost.isInitialized && w.parent === a.canvasHost &&
                attachment.holder.matchesCurrent(attachment.lineage) &&
                attachment.identity.matchesCurrent(attachment.token,
                    attachment.generation, attachment.lineage) &&
                currentCap() === cap
        }

        private fun prepareAndClaim(): Boolean {
            val cap = currentCap() ?: return false
            if (!fresh(cap)) return false
            val e = LegacyGuidancePreparedEvidence.EarlyEvidence(root, attachment.process,
                attachment.generation, attachment.holder, attachment.lineage,
                attachment.identity, attachment.token)
            val result = LegacyGuidancePreparedEvidence.prepare(ownership, mode, e)
                as? LegacyGuidancePreparedEvidence.PrepareResult.Prepared ?: return false
            val p = result.handle
            if (!adoptReturnedPrepared(cap, e, p)) return false
            if (!fresh(cap)) return false
            val a = cap.activity ?: return false
            val o = cap.observation ?: return false
            val inputs = cap.inputs ?: return false
            if (!markHostClaimAcquiring()) return false
            if (Thread.holdsLock(o)) {
                closeHostClaimWithoutResult()
                retire()
                return false
            }
            val started = attachment.process.beginLaunch(
                attachment.generation, root, a, o) { exact ->
                if (exact !== o) -1L else o.beginLaunch(inputs.goal, inputs.stops, inputs.options)
            } as? LegacyHostGeneration.Result.Applied
            if (started == null) { closeHostClaimWithoutResult(); return false }
            // The exact returned claim stays invocation-owned until one locked decision
            // publishes it either in the live owner or in that owner's retired debt.
            val exactClaim = started.value
            if (!offerReturnedHostClaim(exactClaim)) return false
            if (synchronized(lock) { retired }) {
                drainExactHostCleanup()
                return false
            }
            val bound = p.bindClaim(started.value)
                as? LegacyGuidancePreparedEvidence.ClaimBindResult.Bound ?: return false
            synchronized(lock) {
                if (retired || capsule !== cap) return false
                binding = bound.binding
            }
            if (!fresh(cap)) return false
            if (Thread.holdsLock(o)) { retire(); return false }
            return attachment.process.effectAtDelivery(
                attachment.generation, started.value, root, a, o) ==
                LegacyHostGeneration.Effect.CURRENT
        }

        /** The returned P handle belongs to this invocation until the exact owner publishes it. */
        private fun adoptReturnedPrepared(
            cap: CustodyRawCapsule, e: LegacyGuidancePreparedEvidence.EarlyEvidence,
            p: LegacyGuidancePreparedEvidence,
        ): Boolean {
            var adopted = false
            try {
                adopted = synchronized(lock) {
                    if (retired || capsule !== cap) false
                    else {
                        early = e
                        prepared = p
                        key = p.rawCaptureKey
                        true
                    }
                }
                return adopted
            } finally {
                if (!adopted) {
                    try { p.retire() }
                    finally { p.ownership.disarm(p.attempt) }
                }
            }
        }

        /** A returned H claim remains the caller's obligation until this exact owner accepts it. */
        private fun markHostClaimAcquiring(): Boolean = synchronized(lock) {
            if (hostAcquisition != HostAcquisition.NOT_STARTED) false
            else { hostAcquisition = HostAcquisition.ACQUIRING; true }
        }

        private fun closeHostClaimWithoutResult() {
            synchronized(lock) {
                if (hostAcquisition == HostAcquisition.ACQUIRING)
                    hostAcquisition = HostAcquisition.CLOSED_NO_CLAIM
            }
        }

        private fun offerReturnedHostClaim(exact: LegacyHostGeneration.LaunchClaim): Boolean =
            synchronized(lock) {
                if (exact.hostGeneration !== attachment.generation || exact.root !== root ||
                    (hostAcquisition != HostAcquisition.ACQUIRING &&
                        hostAcquisition != HostAcquisition.EXACT_RESULT)) false
                else if (hostAcquisition == HostAcquisition.EXACT_RESULT) {
                    hostCleanupDebt?.claim === exact || (!retired && claim === exact)
                } else {
                    if (retired) {
                        if (hostCleanupDebt != null) false
                        else {
                            hostCleanupDebt = ExactHostCleanupDebt(hostCleanupOwnerStamp,
                                attachment.process, attachment.generation, root, exact,
                                exact.ownerIdentity)
                            hostAcquisition = HostAcquisition.EXACT_RESULT
                            true
                        }
                    } else if (claim == null && capsule != null) {
                        claim = exact
                        hostAcquisition = HostAcquisition.EXACT_RESULT
                        true
                    } else false
                }
            }

        /** Diagnostic only. A caller may explicitly drain this SAME retired owner outside O. */
        private fun drainExactHostCleanup(): HostDrainResult {
            val debt = synchronized(lock) {
                if (cleanupDisposition == CleanupDisposition.ONWARD_ARMED_TRANSFERRED)
                    return HostDrainResult.ONWARD_NOT_OWNER
                if (!retired) return HostDrainResult.NO_CLAIM
                if (hostCleanupAttempting || hostCleanupResult != null)
                    return HostDrainResult.ALREADY_ATTEMPTED
                hostCleanupDebt ?: return if (hostAcquisition == HostAcquisition.ACQUIRING)
                    HostDrainResult.AWAITING_RESULT else if (hostAcquisition == HostAcquisition.EXACT_RESULT)
                    HostDrainResult.FAILED_UNKNOWN else HostDrainResult.NO_CLAIM
            }
            if (debt.ownerStamp !== hostCleanupOwnerStamp ||
                debt.process !== attachment.process ||
                debt.generation !== attachment.generation || debt.root !== root ||
                debt.claim.hostGeneration !== debt.generation ||
                debt.claim.root !== debt.root ||
                debt.claim.ownerIdentity !== debt.originalOwnerMarker) {
                synchronized(lock) {
                    if (hostCleanupDebt === debt && hostCleanupResult == null &&
                        !hostCleanupAttempting) hostCleanupResult = HostDrainResult.FAILED_UNKNOWN
                }
                return HostDrainResult.FAILED_UNKNOWN
            }
            val exactO = attachment.observation.get()
            if (exactO != null && Thread.holdsLock(exactO)) return HostDrainResult.PENDING_MONITOR
            val exactA = activity.get()
            if (exactA == null || exactO == null || attachment.activity.get() !== exactA) {
                synchronized(lock) {
                    if (hostCleanupDebt === debt && hostCleanupResult == null &&
                        !hostCleanupAttempting) hostCleanupResult = HostDrainResult.BLOCKED_UNAVAILABLE
                }
                return HostDrainResult.BLOCKED_UNAVAILABLE
            }
            if (!exactA.onCustodyLane()) return HostDrainResult.BLOCKED_UNAVAILABLE
            val won = synchronized(lock) {
                if (hostCleanupDebt !== debt || hostCleanupAttempting || hostCleanupResult != null) false
                else { hostCleanupAttempting = true; true }
            }
            if (!won) return HostDrainResult.ALREADY_ATTEMPTED
            var outcome = HostDrainResult.FAILED_UNKNOWN
            var refusal: LegacyHostGeneration.Refusal? = null
            try {
                // Only invocation locals capture exact raw A/O; the fixed callback is never stored.
                if (Thread.holdsLock(exactO)) return HostDrainResult.PENDING_MONITOR
                when (val result = debt.process.fail(debt.generation, debt.claim, debt.root,
                    exactA, exactO) { original, number ->
                    original === exactO && exactO.failPendingLaunch(number)
                }) {
                    is LegacyHostGeneration.Result.Applied ->
                        outcome = if (result.value) HostDrainResult.EXACT_PENDING_CLEARED
                            else HostDrainResult.NOT_CLEARED
                    is LegacyHostGeneration.Result.Refused -> {
                        refusal = result.reason
                        outcome = if (result.reason == LegacyHostGeneration.Refusal.CLAIM_RETIRED ||
                            result.reason == LegacyHostGeneration.Refusal.HOST_STALE_CLEARED)
                            HostDrainResult.REFUSED_STALE else HostDrainResult.REFUSED_OTHER
                    }
                }
            } catch (failure: Throwable) {
                outcome = HostDrainResult.FAILED_UNKNOWN
                if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            } finally {
                synchronized(lock) {
                    hostCleanupRefusal = refusal
                    hostCleanupResult = outcome
                    hostCleanupAttempting = false
                }
            }
            return outcome
        }

        /** The transport can execute only this exact owner's bound S continuation. */
        fun runWorker(command: CustodyWorkerCommand) {
            val body = synchronized(lock) {
                if (retired || worker !== command || command.child !== initial ||
                    command.parent !== root || binding == null) null
                else workerContinuation.also { workerContinuation = null }
            }
            body?.invoke()
        }

        private fun submitWorkerFromStart(body: () -> Unit) {
            val bound = synchronized(lock) {
                if (retired || capsule == null || binding == null || workerContinuation != null) false
                else { workerContinuation = body; true }
            }
            if (!bound) { retire(); return }
            val cap = currentCap() ?: run { retire(); return }
            val driver = cap.driver ?: run { retire(); return }
            if (!fresh(cap) || currentCap() !== cap || cap.driver !== driver) {
                retire(); return
            }
            try { driver.startWorker(worker) }
            catch (failure: Throwable) { retire(); throw failure }
        }

        private fun submitFactoryFromWorker(sink: LegacyTerminalSettlementAdapter.ResponseSink) {
            val cap = currentCap() ?: run { retire(); return }
            val driver = cap.driver ?: run { retire(); return }
            val reply = CustodyFactoryReply(this, sink, Any())
            val published = synchronized(lock) {
                if (retired || capsule !== cap || cap.driver !== driver ||
                    binding == null || factoryReply != null) false
                else { factoryReply = reply; true }
            }
            if (!published || currentCap() !== cap || cap.driver !== driver) {
                retire(); return
            }
            try { driver.makeTrip(reply) }
            catch (failure: Throwable) { retire(); throw failure }
        }

        /** Ordinary worker may be staged; its Boolean is never final authority. */
        fun start() {
            val cap = currentCap() ?: return
            if (cap.driver == null || !fresh(cap) || binding == null) { retire(); return }
            try {
                settlement.ordinaryWorker(root, initial,
                    start = { body -> submitWorkerFromStart(body) },
                    factorySubmit = { sink -> submitFactoryFromWorker(sink) },
                    factoryHandler = { outcome, _ ->
                        try {
                            if (outcome != LegacyTerminalSettlementAdapter.Outcome.SUCCESS) retire()
                        } catch (failure: Throwable) { retire(); throw failure }
                    },
                    dispatch = { child -> onRouteChild(child) },
                    onNoInvocationCleanup = LegacyTerminalSettlementAdapter.NoInvocationCleanup {
                        retire()
                    })
            } catch (failure: Throwable) { retire(); throw failure }
        }

        fun factoryReducer(reply: CustodyFactoryReply, error: KNError?,
                           trip: com.kakaomobility.knsdk.trip.kntrip.KNTrip?):
            LegacyTerminalSettlementAdapter.Outcome {
            val cap = currentCap() ?: return LegacyTerminalSettlementAdapter.Outcome.STALE
            if (synchronized(lock) { factoryReply !== reply || retired }) {
                retire(); return LegacyTerminalSettlementAdapter.Outcome.STALE
            }
            if (error != null && trip != null) {
                retire(); return LegacyTerminalSettlementAdapter.Outcome.CONTRADICTORY
            }
            if (error != null) return LegacyTerminalSettlementAdapter.Outcome.ERROR_ONLY
            if (trip == null) {
                retire(); return LegacyTerminalSettlementAdapter.Outcome.MALFORMED_NULL
            }
            val a = cap.activity ?: return LegacyTerminalSettlementAdapter.Outcome.STALE
            val o = cap.observation ?: return LegacyTerminalSettlementAdapter.Outcome.STALE
            val c = claim ?: return LegacyTerminalSettlementAdapter.Outcome.STALE
            if (a.originalRootCustodySlot !== this || a.custodyAttachmentRecord !== attachment ||
                !attachment.identity.matchesCurrent(attachment.token, attachment.generation, attachment.lineage)) {
                retire(); return LegacyTerminalSettlementAdapter.Outcome.STALE
            }
            if (Thread.holdsLock(o)) {
                retire(); return LegacyTerminalSettlementAdapter.Outcome.STALE
            }
            if (attachment.process.effectAtDelivery(attachment.generation, c, root, a, o) !=
                    LegacyHostGeneration.Effect.CURRENT) {
                retire(); return LegacyTerminalSettlementAdapter.Outcome.STALE
            }
            val reserved = synchronized(lock) {
                if (retired || capsule !== cap || tripAssigned) false
                else { tripAssigned = true; cap.trip = trip; true }
            }
            if (!reserved) { retire(); return LegacyTerminalSettlementAdapter.Outcome.STALE }
            if (Thread.holdsLock(o)) {
                retire(); return LegacyTerminalSettlementAdapter.Outcome.STALE
            }
            val applied = try {
                attachment.process.bind(attachment.generation, c, root, a, o) { exact, number ->
                    exact === o && o.bindPendingTrip(number, trip)
                }
            } catch (failure: Throwable) { retire(); throw failure }
            if (applied !is LegacyHostGeneration.Result.Applied || applied.value != true ||
                currentCap() !== cap || a.originalRootCustodySlot !== this ||
                a.custodyAttachmentRecord !== attachment ||
                !attachment.holder.matchesCurrent(attachment.lineage) ||
                !attachment.identity.matchesCurrent(attachment.token,
                    attachment.generation, attachment.lineage)) {
                retire(); return LegacyTerminalSettlementAdapter.Outcome.STALE
            }
            if (Thread.holdsLock(o)) {
                retire(); return LegacyTerminalSettlementAdapter.Outcome.STALE
            }
            if (attachment.process.effectAtDelivery(attachment.generation, c, root, a, o) !=
                    LegacyHostGeneration.Effect.CURRENT ||
                !o.isCurrentPendingLaunch(c.launchGeneration, trip)) {
                retire(); return LegacyTerminalSettlementAdapter.Outcome.STALE
            }
            return LegacyTerminalSettlementAdapter.Outcome.SUCCESS
        }

        private fun onRouteChild(child: AppWideFactoryAdmission.WorkStep) {
            if (child.stage != AppWideFactoryAdmission.StepStage.ORDINARY_ROUTE) {
                retire(); return
            }
            val command = synchronized(lock) {
                if (retired || routeCommand != null) null
                else CustodyRouteCommand(this, child, initial).also {
                    routeCommand = it; routeStep = child
                }
            } ?: return
            val driver = currentCap()?.driver ?: return
            try { driver.dispatchRoute(command) }
            catch (failure: Throwable) { retire(); throw failure }
        }

        fun runRoute(command: CustodyRouteCommand) {
            if (synchronized(lock) {
                if (retired || routeCommand !== command || command.parent !== initial ||
                    command.child.stage != AppWideFactoryAdmission.StepStage.ORDINARY_ROUTE) false
                else { routeCommand = null; true }
            }.not()) return
            val cap = currentCap() ?: return
            val trip = cap.trip ?: run { retire(); return }
            val driver = cap.driver ?: run { retire(); return }
            try {
                settlement.asyncStep(command.child,
                    submit = { sink ->
                        val reply = CustodyRouteReply(this, sink, Any())
                        synchronized(lock) { if (!retired) routeReply = reply }
                        if (currentCap() !== cap) { retire(); return@asyncStep }
                        try { driver.requestRoute(trip, reply) }
                        catch (failure: Throwable) { retire(); throw failure }
                    },
                    handler = { _, _ -> },
                    dispatch = { child -> onFinalChild(child, command.child) })
            } catch (failure: Throwable) { retire(); throw failure }
        }

        fun routeReducer(reply: CustodyRouteReply, error: KNError?, routes: List<KNRoute>?):
            LegacyTerminalSettlementAdapter.Outcome {
            if (synchronized(lock) { retired || routeReply !== reply || decision != RouteDecision.UNSET }) {
                retire(); return LegacyTerminalSettlementAdapter.Outcome.STALE
            }
            val cap = currentCap() ?: return LegacyTerminalSettlementAdapter.Outcome.STALE
            val outcome = try {
                when {
                    error != null && routes != null -> RouteDecision.INVALID
                    error != null -> RouteDecision.ERROR
                    routes.isNullOrEmpty() -> RouteDecision.EMPTY
                    !onOriginalLane() || !fresh(cap) || cap.trip == null ||
                        claim == null || cap.observation?.isCurrentPendingLaunch(
                            claim!!.launchGeneration, cap.trip!!) != true -> RouteDecision.STALE
                    else -> RouteDecision.SUCCESS
                }
            } catch (failure: Throwable) {
                synchronized(lock) { decision = RouteDecision.UNCERTAIN }
                retire()
                throw failure
            }
            synchronized(lock) {
                if (retired || capsule !== cap || decision != RouteDecision.UNSET)
                    return LegacyTerminalSettlementAdapter.Outcome.STALE
                decision = outcome
            }
            if (outcome != RouteDecision.SUCCESS && outcome != RouteDecision.ERROR) retire()
            return when (outcome) {
                RouteDecision.SUCCESS -> LegacyTerminalSettlementAdapter.Outcome.SUCCESS
                RouteDecision.ERROR -> LegacyTerminalSettlementAdapter.Outcome.ERROR_ONLY
                RouteDecision.EMPTY -> LegacyTerminalSettlementAdapter.Outcome.EMPTY
                RouteDecision.STALE -> LegacyTerminalSettlementAdapter.Outcome.STALE
                RouteDecision.INVALID -> LegacyTerminalSettlementAdapter.Outcome.CONTRADICTORY
                else -> LegacyTerminalSettlementAdapter.Outcome.CONTRADICTORY
            }
        }

        private fun onFinalChild(child: AppWideFactoryAdmission.WorkStep,
                                 parent: AppWideFactoryAdmission.WorkStep) {
            if (child.stage != AppWideFactoryAdmission.StepStage.ORDINARY_GUIDANCE_EFFECT) {
                retire(); return
            }
            val command = synchronized(lock) {
                if (retired || finalCommand != null || routeStep !== parent) null
                else CustodyFinalCommand(this, child, parent).also { finalCommand = it }
            } ?: return
            val driver = currentCap()?.driver ?: return
            try { driver.dispatchFinal(command) }
            catch (failure: Throwable) { retire(); throw failure }
        }

        fun runFinal(command: CustodyFinalCommand) {
            if (synchronized(lock) {
                if (retired || finalCommand !== command ||
                    command.child.stage != AppWideFactoryAdmission.StepStage.ORDINARY_GUIDANCE_EFFECT ||
                    command.parent !== routeStep)
                    false
                else { finalCommand = null; true }
            }.not()) return
            val cap = currentCap() ?: return
            val driver = cap.driver ?: return
            try {
                settlement.asyncStep(command.child,
                    submit = { sink ->
                        val gate = CustodyFinalArrivalGate(this, command, sink, Any())
                        synchronized(lock) { if (!retired) finalGate = gate }
                        if (currentCap() !== cap) { gate.fail(); retire(); return@asyncStep }
                        try {
                            driver.enqueueFinal(gate.arrival)
                            gate.returned()
                        } catch (failure: Throwable) {
                            gate.fail()
                            retire()
                            throw failure
                        }
                    },
                    handler = { _, _ ->
                        synchronized(lock) { finalHandlerCount++ }
                        try {
                            val gate = synchronized(lock) { finalGate }
                            val finalCap = currentCap()
                            if (gate != null && finalCap != null && gate.admitted(command) &&
                                canAcceptFinal(finalCap)) {
                                synchronized(lock) {
                                    if (!retired && !finalVisiting && acceptedCount == 0 &&
                                        capsule === finalCap) finalVisiting = true
                                }
                                if (synchronized(lock) { finalVisiting }) {
                                    try { acceptedFinalBody() }
                                    finally { synchronized(lock) { finalVisiting = false } }
                                }
                            }
                        } finally { retire() }
                    })
            } catch (failure: Throwable) { retire(); throw failure }
        }

        fun finalReducer(command: CustodyFinalCommand, gate: CustodyFinalArrivalGate):
            LegacyTerminalSettlementAdapter.Outcome {
            if (currentCap() == null || synchronized(lock) { finalGate !== gate } ||
                !gate.admitted(command)) return LegacyTerminalSettlementAdapter.Outcome.STALE
            return LegacyTerminalSettlementAdapter.Outcome.SUCCESS
        }

        /** Fixed original final context, with no parent or other widget getter. */
        private fun finalExactNoWidget(
            cap: CustodyRawCapsule,
            p: LegacyGuidancePreparedEvidence,
            k: LegacyGuidancePreparedEvidence.RawCaptureKey,
            c: LegacyHostGeneration.LaunchClaim,
            b: LegacyGuidancePreparedEvidence.ClaimBinding,
            e: LegacyGuidancePreparedEvidence.EarlyEvidence,
            a: MainActivity,
            o: ActiveGuidanceObservationState,
            w: KNNaviView,
            trip: com.kakaomobility.knsdk.trip.kntrip.KNTrip,
            canvas: FrameLayout,
        ): Boolean {
            if (!onOriginalLane() || synchronized(lock) {
                retired || decision != RouteDecision.SUCCESS || capsule !== cap ||
                    prepared !== p || key !== k || claim !== c || binding !== b ||
                    early !== e || !tripAssigned
            }) return false
            return cap.activity === a && cap.observation === o && cap.view === w &&
                cap.trip === trip && a.originalRootCustodySlot === this &&
                a.custodyAttachmentRecord === attachment &&
                attachment.activity.get() === a && attachment.observation.get() === o &&
                attachment.view.get() === w && a.activeGuidanceObservation === o &&
                a.naviView === w && a::canvasHost.isInitialized && a.canvasHost === canvas &&
                p.rawCaptureKey === k && p.early === e && p.mode == mode &&
                !p.inspect().retired && b.claim === c && c.root === root &&
                c.hostGeneration === attachment.generation && e.root === root &&
                e.viewToken === attachment.token &&
                attachment.holder.matchesCurrent(attachment.lineage) &&
                attachment.identity.matchesCurrent(attachment.token,
                    attachment.generation, attachment.lineage) &&
                currentCap() === cap
        }

        private fun canAcceptFinal(cap: CustodyRawCapsule): Boolean {
            val p = prepared ?: return false
            val k = key ?: return false
            val c = claim ?: return false
            val b = binding ?: return false
            val e = early ?: return false
            val a = cap.activity ?: return false
            val o = cap.observation ?: return false
            val w = cap.view ?: return false
            val trip = cap.trip ?: return false
            if (!a::canvasHost.isInitialized) return false
            val canvas = a.canvasHost
            // The preliminary existing check still includes its own parent read.
            if (!fresh(cap) || !finalExactNoWidget(cap, p, k, c, b, e, a, o, w, trip, canvas))
                return false
            if (Thread.holdsLock(o)) { retire(); return false }
            if (attachment.process.effectAtDelivery(attachment.generation, c, root, a, o) !=
                LegacyHostGeneration.Effect.CURRENT) return false
            if (Thread.holdsLock(o)) { retire(); return false }
            if (attachment.process.checkBoundTrip(
                    attachment.generation, c, root, a, o) { exact, number ->
                    exact === o && o.isCurrentPendingLaunch(number, trip)
                } != LegacyHostGeneration.Result.Applied(true)) return false

            // This is the last external widget seam. Never read parent again.
            if (!finalExactNoWidget(cap, p, k, c, b, e, a, o, w, trip, canvas))
                return false
            if (w.parent !== canvas) return false
            if (!finalExactNoWidget(cap, p, k, c, b, e, a, o, w, trip, canvas))
                return false
            if (Thread.holdsLock(o)) { retire(); return false }
            if (attachment.process.effectAtDelivery(attachment.generation, c, root, a, o) !=
                LegacyHostGeneration.Effect.CURRENT) return false
            if (Thread.holdsLock(o)) { retire(); return false }
            if (attachment.process.checkBoundTrip(
                    attachment.generation, c, root, a, o) { exact, number ->
                    exact === o && o.isCurrentPendingLaunch(number, trip)
                } != LegacyHostGeneration.Result.Applied(true)) return false
            return finalExactNoWidget(cap, p, k, c, b, e, a, o, w, trip, canvas)
        }


        /** Stack-only fixed context; no later resolver may substitute a current value. */
        private class AcceptedContext(
            val cap: CustodyRawCapsule,
            val p: LegacyGuidancePreparedEvidence,
            val k: LegacyGuidancePreparedEvidence.RawCaptureKey,
            val c: LegacyHostGeneration.LaunchClaim,
            val b: LegacyGuidancePreparedEvidence.ClaimBinding,
            val e: LegacyGuidancePreparedEvidence.EarlyEvidence,
            val a: MainActivity,
            val o: ActiveGuidanceObservationState,
            val w: KNNaviView,
            val trip: com.kakaomobility.knsdk.trip.kntrip.KNTrip,
            val canvas: FrameLayout,
        )

        /** Recheck the same original facts around every accepted source external seam. */
        private fun acceptedFresh(
            x: AcceptedContext, pair: OriginalPair, scope: AcceptedLaunchScope,
            assembly: LegacyGuidancePreparedEvidence.AssemblyClaim,
        ): Boolean {
            if (Thread.holdsLock(x.o) || !synchronized(lock) {
                finalVisiting && !rawConsumed && capsule === x.cap && !retired
            } || x.a.originalPairSlot !== pair || x.a.acceptedProducerSlot !== scope ||
                x.a.endpointPublicationSlot != null || !scope.active || !scope.composing ||
                scope.pair !== pair || pair.key !== x.k || pair.root !== root ||
                pair.claim !== x.c || pair.mode != mode ||
                pair.view.get() !== x.w || pair.trip.get() !== x.trip ||
                !x.p.assemblyStillCurrent(assembly)) return false

            fun local() = finalExactNoWidget(x.cap, x.p, x.k, x.c, x.b, x.e,
                x.a, x.o, x.w, x.trip, x.canvas) &&
                x.a.originalPairSlot === pair && x.a.acceptedProducerSlot === scope &&
                x.a.endpointPublicationSlot == null && scope.active && scope.composing &&
                pair.view.get() === x.w && pair.trip.get() === x.trip &&
                x.p.assemblyStillCurrent(assembly)
            fun host() = !Thread.holdsLock(x.o) &&
                attachment.process.effectAtDelivery(attachment.generation, x.c, root,
                    x.a, x.o) == LegacyHostGeneration.Effect.CURRENT &&
                !Thread.holdsLock(x.o) &&
                attachment.process.checkBoundTrip(attachment.generation, x.c, root,
                    x.a, x.o) { exact, number ->
                    exact === x.o && x.o.isCurrentPendingLaunch(number, x.trip)
                } == LegacyHostGeneration.Result.Applied(true)
            return local() && host() && local() &&
                x.w.parent === x.canvas && local() && host() && local()
        }

        /** A false/throwing detach is an unresolved exact obligation, never a disposal receipt. */
        /** A failed detach leaves the exact endpoint obligation for explicit future resolution. */
        private fun disposeOwnEndpoint(a: MainActivity?) {
            val candidate = synchronized(lock) {
                if (cleanupDisposition != CleanupDisposition.NO_ENTRY || endpointDisposalAttempted) null
                else composeEndpoint ?: a?.let { original ->
                    val pair = original.originalPairSlot
                    val found = original.endpointPublicationSlot
                    if (pair != null && pair.key === key && pair.root === root &&
                        pair.claim === claim) found else null
                }
            } ?: return
            // Read the endpoint's returned binding outside the owner lock.
            val returnedBinding = candidate.weakIngress?.binding
            val endpoint = synchronized(lock) {
                if (cleanupDisposition != CleanupDisposition.NO_ENTRY || endpointDisposalAttempted) null
                else {
                    composeEndpoint = candidate
                    if (composeBinding == null) composeBinding = returnedBinding
                    endpointDisposalAttempted = true
                    candidate
                }
            } ?: return
            try {
                val report = endpoint.detach(LegacyGuidanceHostIngress.DetachReason.PRE_ENTRY_FAILURE)
                synchronized(lock) {
                    if (report.detached) {
                        endpointDispositionConfirmed = true
                        composeEndpoint = null
                    } else cleanupUnresolved = true
                }
                // Only confirmed raw disposition permits exact stale field cleanup.
                if (report.detached && a != null && a.onCustodyLane() &&
                    a.endpointPublicationSlot === endpoint) a.endpointPublicationSlot = null
            } catch (failure: Throwable) {
                synchronized(lock) { cleanupUnresolved = true }
                if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            }
        }

        /** The arm call has just completed its final slot and producer freshness checks. */
        private fun publishOnwardAfterArm(
            x: AcceptedContext, pair: OriginalPair, scope: AcceptedLaunchScope,
            endpoint: LegacyGuidanceHostIngress,
            exactBinding: LegacyGuidanceFirstStartAssociation.Binding,
        ): Boolean {
            val epoch = exactBinding.epoch.inspect()
            val c = exactBinding.ownership.inspect()
            if (!epoch.installComplete || !epoch.armed || epoch.revoked || epoch.cleanupFailed ||
                epoch.lossMask != 0 || epoch.start != LegacyGuidanceDelegateEpoch.Start.UNCLAIMED ||
                epoch.presentation != LegacyGuidanceDelegateEpoch.Presentation.NOT_STARTED ||
                c.phase != LegacyGuidanceOwnership.Phase.PREPARED || c.reuseConsumed ||
                c.preparationDisarmed || c.cleanupFailed || c.hostLost || c.lineageInvalid ||
                endpoint.weakIngress.detached.get()) return false
            // No SDK, parent, H/O, C/P or endpoint call occurs in this final field-only decision.
            return synchronized(lock) {
                if (retired || !finalVisiting || cleanupDisposition != CleanupDisposition.NO_ENTRY ||
                    !rawConsumed || capsule != null || composeEndpoint !== endpoint ||
                    composeBinding !== exactBinding || endpointDisposalAttempted ||
                    endpointDispositionConfirmed || cleanupUnresolved || hostCleanupDebt != null ||
                    hostCleanupAttempting || hostCleanupResult != null ||
                    x.a.originalRootCustodySlot !== this || x.a.originalPairSlot !== pair ||
                    x.a.acceptedProducerSlot !== scope || x.a.endpointPublicationSlot !== endpoint ||
                    !scope.active || scope.composing || scope.pair !== pair ||
                    pair.key !== x.k || pair.root !== root || pair.claim !== x.c ||
                    pair.mode != mode || pair.view.get() !== x.w || pair.trip.get() !== x.trip ||
                    !pair.publicationUsed || endpoint.weakIngress.binding !== exactBinding ||
                    endpoint.weakIngress.detached.get()) false
                else {
                    cleanupDisposition = CleanupDisposition.ONWARD_ARMED_TRANSFERRED
                    composeEndpoint = null // A's exact endpoint slot now owns this strong reference.
                    true
                }
            }
        }

        /** Only the actual admitted final visit can issue the pair and lexical compose scope. */
        private fun acceptedFinalBody() {
            val admitted = synchronized(lock) {
                if (retired || !finalVisiting || decision != RouteDecision.SUCCESS ||
                    acceptedCount != 0) false else { acceptedCount++; true }
            }
            if (!admitted) return
            val cap = currentCap() ?: return
            val p = prepared ?: return
            val k = key ?: return
            val c = claim ?: return
            val b = binding ?: return
            val e = early ?: return
            val a = cap.activity ?: return
            val o = cap.observation ?: return
            val w = cap.view ?: return
            val trip = cap.trip ?: return
            if (!a::canvasHost.isInitialized) return
            val x = AcceptedContext(cap, p, k, c, b, e, a, o, w, trip, a.canvasHost)
            if (Thread.holdsLock(o) ||
                !finalExactNoWidget(cap, p, k, c, b, e, a, o, w, trip, x.canvas) ||
                a.originalPairSlot != null || a.acceptedProducerSlot != null ||
                a.endpointPublicationSlot != null) return
            val pair = OriginalPair(attachment, k, root, c, mode, WeakReference(w), WeakReference(trip))
            val scope = AcceptedLaunchScope(pair)
            // The entire publication is field-only and immediately precedes P.claimAssembly.
            a.originalPairSlot = pair
            a.acceptedProducerSlot = scope
            scope.active = true
            var slotPort: LegacyGuidanceSdkSlotPort? = null
            var slotEndpoint: LegacyGuidanceHostIngress? = null
            try {
                val elected = p.claimAssembly()
                    as? LegacyGuidancePreparedEvidence.ClaimResult.Claimed ?: return
                synchronized(lock) { assemblyAttempted = true }
                val assembly = elected.claim
                var captured: LegacyGuidancePreparedEvidence.FinalCandidate? = null
                var expectedExact: LegacyGuidancePreparedEvidence.PreparationView? = null
                var readAttempted = false
                var consumed = false
                val source = object : LegacyGuidancePreparedEvidence.AssemblySource {
                    override fun capture(
                        expected: LegacyGuidancePreparedEvidence.PreparationView,
                        bound: LegacyGuidancePreparedEvidence.ClaimBinding,
                        assemblyClaim: LegacyGuidancePreparedEvidence.AssemblyClaim,
                    ): LegacyGuidancePreparedEvidence.FinalCandidate? {
                        if (readAttempted || captured != null || assemblyClaim !== assembly ||
                            bound !== b || expectedExact != null ||
                            expected.claim !== b || expected.early !== e ||
                            expected.rawCaptureKey !== k || expected.ownership !== ownership ||
                            expected.attempt !== p.attempt || expected.mode != mode ||
                            expected.rootMarker !== p.rootMarker ||
                            expected.lineageMarker !== p.lineageMarker ||
                            expected.hostMarker !== p.hostMarker ||
                            expected.viewMarker !== p.viewMarker ||
                            !acceptedFresh(x, pair, scope, assembly)) return null
                        expectedExact = expected
                        readAttempted = true
                        val guidance = guidanceAccess.read() ?: return null
                        if (!acceptedFresh(x, pair, scope, assembly)) return null
                        return LegacyGuidancePreparedEvidence.FinalCandidate(expected, mode,
                            a, o, w, trip, guidance).also { captured = it }
                    }

                    override fun matches(candidate: LegacyGuidancePreparedEvidence.FinalCandidate): Boolean =
                        candidate === captured && !consumed && readAttempted &&
                            candidate.preparation === expectedExact && candidate.mode == mode &&
                            candidate.originalHost === a && candidate.originalOwner === o &&
                            candidate.rawView === w && candidate.trip === trip &&
                            candidate.guidance != null &&
                            acceptedFresh(x, pair, scope, assembly)

                    override fun consumeCapture(candidate: LegacyGuidancePreparedEvidence.FinalCandidate): Boolean {
                        if (candidate !== captured || consumed ||
                            !acceptedFresh(x, pair, scope, assembly)) return false
                        val won = synchronized(lock) {
                            if (retired || rawConsumed || capsule !== cap || prepared !== p ||
                                key !== k || claim !== c || binding !== b || early !== e ||
                                !finalVisiting || a.originalPairSlot !== pair ||
                                a.acceptedProducerSlot !== scope || !scope.active ||
                                !scope.composing) false
                            else {
                                rawConsumed = true
                                capsule = null
                                consumed = true
                                true
                            }
                        }
                        if (won) cap.clear() // outside owner lock; the transfer never rolls back
                        return won
                    }
                }
                try {
                    val result = try {
                        scope.composing = true
                        LegacyGuidanceHostIngress.compose(
                            p, assembly, source, LegacyGuidanceOriginalAPort(a, pair))
                    } finally { scope.composing = false }
                    // Adopt exact returned obligations before any next external seam.
                    when (result) {
                        is LegacyGuidanceHostIngress.ComposeResult.Attached -> {
                            val endpoint = result.endpoint
                            val exactBinding = endpoint.weakIngress.binding
                            synchronized(lock) {
                                composeEndpoint = endpoint
                                composeBinding = exactBinding
                            }
                            val guidance = captured?.guidance as? KNDriveGuidance
                            if (guidance != null && captured?.guidance === guidance && consumed &&
                                synchronized(lock) {
                                    cleanupDisposition == CleanupDisposition.NO_ENTRY && !retired &&
                                        finalVisiting && rawConsumed && capsule == null &&
                                        composeEndpoint === endpoint && composeBinding === exactBinding
                                } && a.originalPairSlot === pair && a.acceptedProducerSlot === scope &&
                                a.endpointPublicationSlot === endpoint && scope.active &&
                                !scope.composing && scope.pair === pair && pair.publicationUsed &&
                                !endpoint.weakIngress.detached.get()) {
                                val proxy = LegacyGuidanceDelegateProxy(endpoint.weakIngress)
                                val actualPort = LegacyGuidanceSdkSlotPort(guidance, proxy)
                                if (actualPort.binding === exactBinding &&
                                    actualPort.proxyKey === endpoint.weakIngress.proxyKey &&
                                    actualPort.matchesOriginal(guidance)) {
                                    slotPort = actualPort
                                    slotEndpoint = endpoint
                                    synchronized(lock) { sdkSlotCleanupRequired = true }
                                    val installed = LegacyGuidanceDelegateSlots.install(endpoint, actualPort)
                                    if (installed is LegacyGuidanceDelegateSlots.InstallResult.Installed &&
                                        LegacyGuidanceDelegateSlots.arm(endpoint, actualPort,
                                            installed.receipt)) {
                                        publishOnwardAfterArm(x, pair, scope, endpoint, exactBinding)
                                    }
                                }
                            }
                        }
                        is LegacyGuidanceHostIngress.ComposeResult.SealedNeedsCleanup ->
                            synchronized(lock) {
                                composeBinding = result.binding
                                cleanupUnresolved = true
                            }
                        LegacyGuidanceHostIngress.ComposeResult.FailedPreSeal,
                        LegacyGuidanceHostIngress.ComposeResult.Refused -> Unit
                    }
                } catch (failure: Throwable) {
                    synchronized(lock) {
                        if (cleanupDisposition == CleanupDisposition.NO_ENTRY) cleanupUnresolved = true
                    }
                    if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                }
            } finally {
                try {
                    if (synchronized(lock) { cleanupDisposition == CleanupDisposition.NO_ENTRY }) {
                        // Deny the endpoint and C first; then sweep all six actual SDK fields.
                        val failedPort = slotPort
                        val failedEndpoint = slotEndpoint
                        if (failedPort != null && failedEndpoint != null) {
                            try {
                                disposeOwnEndpoint(a)
                            } finally {
                                try { ownership.disarm(p.attempt) }
                                catch (_: Exception) { synchronized(lock) { cleanupUnresolved = true } }
                                try {
                                    val report = LegacyGuidanceDelegateSlots.cleanup(
                                        failedEndpoint.weakIngress.binding, failedPort)
                                    synchronized(lock) {
                                        sdkSlotCleanupConfirmed = report.allClean
                                        if (!report.allClean) cleanupUnresolved = true
                                    }
                                } catch (_: Exception) {
                                    synchronized(lock) { cleanupUnresolved = true }
                                }
                            }
                        }
                        // Also discovers an endpoint published before compose could return.
                        disposeOwnEndpoint(a)
                    }
                } finally {
                    scope.composing = false
                    scope.active = false
                    if (a.acceptedProducerSlot === scope) a.acceptedProducerSlot = null
                    if (synchronized(lock) { cleanupDisposition == CleanupDisposition.NO_ENTRY } &&
                        a.originalPairSlot === pair) a.originalPairSlot = null
                }
            }
        }

        private class LocalRetirement(
            val detached: CustodyRawCapsule?,
            val prepared: LegacyGuidancePreparedEvidence?,
            val gate: CustodyFinalArrivalGate?,
            val onward: Boolean,
        )

        private fun denyRetirementLocally(): LocalRetirement? {
            val detached: CustodyRawCapsule?
            val p: LegacyGuidancePreparedEvidence?
            val gate: CustodyFinalArrivalGate?
            val onward: Boolean
            synchronized(lock) {
                if (retired) return null
                retired = true
                onward = cleanupDisposition == CleanupDisposition.ONWARD_ARMED_TRANSFERRED
                gate = finalGate
                finalGate = null
                retirementGate = gate
                detached = capsule
                capsule = null
                p = prepared
                workerContinuation = null
                if (!onward) {
                    val exactClaim = claim
                    if (exactClaim != null && hostCleanupDebt == null) {
                        hostCleanupDebt = ExactHostCleanupDebt(hostCleanupOwnerStamp,
                            attachment.process, attachment.generation, root, exactClaim,
                            exactClaim.ownerIdentity)
                        hostAcquisition = HostAcquisition.EXACT_RESULT
                    } else if (exactClaim == null && hostAcquisition == HostAcquisition.NOT_STARTED) {
                        hostAcquisition = HostAcquisition.CLOSED_NO_CLAIM
                    }
                }
                factoryReply = null
                routeReply = null
                routeCommand = null
                finalCommand = null
            }
            return LocalRetirement(detached, p, gate, onward)
        }

        /** Clears captured raw references locally; only existing exact core/gate obligations remain. */
        fun denyRetirementForProof() {
            denyRetirementLocally()?.detached?.clear()
        }

        fun denyPreparedForProof(): Boolean {
            val p = synchronized(lock) { prepared }
            p?.retire()
            if (p != null && !ownership.disarm(p.attempt) &&
                (!p.attempt.disarmed || retirementEntered())) return false
            val b = synchronized(lock) { composeBinding }
            b?.epoch?.revoke()
            return true
        }

        fun completeRetirementForProof() {
            val work = synchronized(lock) {
                if (!retired || retirementExternalAttempted) null
                else LocalRetirement(null, prepared, retirementGate,
                    cleanupDisposition == CleanupDisposition.ONWARD_ARMED_TRANSFERRED)
            } ?: return
            completeRetirement(work)
        }

        /** Legacy callers retain Unit/no-retry behavior; a duplicate never certifies old debt. */
        fun retire() {
            val work = denyRetirementLocally() ?: return
            val a = work.detached?.activity ?: activity.get()
            // Legacy NO_ENTRY denial must not orphan debt when its visible root slot disappears.
            val barrier = if (!work.onward && a != null && a.onCustodyLane() &&
                a.originalRootCustodySlot === this && a.custodyAttachmentRecord === attachment &&
                a.oldCustodyRetirementBarrier == null) {
                val pair = a.originalPairSlot
                val endpoint = synchronized(lock) { composeEndpoint } ?: a.endpointPublicationSlot
                val ticket = OldCustodyRetirementTicket(WeakReference(a), attachment, this, pair,
                    a.acceptedProducerSlot, endpoint, endpoint?.weakIngress?.binding, OldRetirementKind.NO_ENTRY)
                OldCustodyRetirementBarrier(ticket).also { a.oldCustodyRetirementBarrier = it }
            } else null
            try { completeRetirement(work) }
            finally {
                if (barrier != null && a != null) {
                    val reason = retirementUnresolvedReason()
                    if (reason == null && a.oldRetirementFieldsMatch(barrier.ticket, null, true) &&
                        (barrier.ticket.endpoint == null || barrier.drop == OldDropOutcome.EXACT_DROPPED)) {
                        barrier.boundedCompletionConfirmed = true
                        a.clearExactOldRetirementBarrier(barrier)
                    } else a.oldRetirementUnresolved(barrier, reason ?: OldRetirementReason.DROP_UNCONFIRMED)
                }
            }
        }

        private fun completeRetirement(work: LocalRetirement) {
            synchronized(lock) {
                if (retirementExternalAttempted) return
                retirementExternalAttempted = true
                retirementGate = null
            }
            val detached = work.detached
            val p = work.prepared
            val gate = work.gate
            val onward = work.onward
            try {
                val a = detached?.activity ?: activity.get()
                if (onward) {
                    try {
                        gate?.fail()
                        if (a != null && a.onCustodyLane() && a.originalRootCustodySlot === this)
                            a.originalRootCustodySlot = null
                    } finally {
                        detached?.clear()
                        synchronized(lock) { composeEndpoint = null }
                    }
                    return
                }
                try {
                    // An owned possibly-live endpoint is disposed before original H/O no-entry cleanup.
                    disposeOwnEndpoint(a)
                } finally {
                    try {
                        gate?.fail()
                        try { p?.retire() } catch (_: Throwable) { }
                        try { p?.let { ownership.disarm(it.attempt) } } catch (_: Throwable) { }
                        drainExactHostCleanup()
                    } finally {
                        try {
                            if (a != null && a.onCustodyLane()) {
                                val pair = a.originalPairSlot
                                if (pair != null && pair.key === key && pair.root === root &&
                                    pair.claim === claim) {
                                    val scope = a.acceptedProducerSlot
                                    if (scope?.pair === pair) {
                                        scope.composing = false
                                        scope.active = false
                                        a.acceptedProducerSlot = null
                                    }
                                    a.originalPairSlot = null
                                }
                                if (a.originalRootCustodySlot === this) a.originalRootCustodySlot = null
                            }
                        } finally { detached?.clear() }
                    }
                }
            } finally {
                synchronized(lock) { retirementExternalFinished = true }
            }
        }

        fun diagnostic(): List<Any> = synchronized(lock) {
            listOf(root, initial, decision.name, acceptedCount, finalHandlerCount,
                retired, terminalTailSeen, tripAssigned)
        }
    }

    private fun createDormantOriginalRootCustody(
        ownership: LegacyGuidanceOwnership, admission: AppWideFactoryAdmission,
        driver: OriginalLaunchCustodyDriver, mode: LegacyGuidanceOwnership.Mode,
        inputs: CustodyLaunchInputs,
    ): OriginalRootLaunchCustody? {
        val record = custodyAttachmentRecord ?: return null
        return OriginalRootLaunchCustody.create(this, record, ownership, admission, driver, mode,
            inputs, RealAcceptedGuidanceAccess)
    }


    // Dormant original-A ingress state. Existing launch/callback/lifecycle paths do not touch it.
    private class OriginalPair(
        val attachment: CustodyAttachmentRecord,
        val key: LegacyGuidancePreparedEvidence.RawCaptureKey,
        val root: AppWideFactoryAdmission.LegacyRoot,
        val claim: LegacyHostGeneration.LaunchClaim,
        val mode: LegacyGuidanceOwnership.Mode,
        val view: WeakReference<KNNaviView>,
        val trip: WeakReference<com.kakaomobility.knsdk.trip.kntrip.KNTrip>,
    ) {
        var publicationUsed: Boolean = false
            private set
        var publishedEndpoint: WeakReference<LegacyGuidanceHostIngress>? = null
            private set

        /** Construction/publication provenance only: not V/H liveness or SDK cleanup authority. */
        fun markPublished(endpoint: LegacyGuidanceHostIngress): Boolean {
            if (publicationUsed) return false
            val exact = WeakReference(endpoint)
            publicationUsed = true
            publishedEndpoint = exact
            return true
        }
    }

    private class AcceptedLaunchScope(val pair: OriginalPair) {
        var active: Boolean = false
        var composing: Boolean = false
    }

    private class VoiceRevision
    private class OriginalPortAbort : RuntimeException()

    private var originalPairSlot: OriginalPair? = null
    private var acceptedProducerSlot: AcceptedLaunchScope? = null
    private var endpointPublicationSlot: LegacyGuidanceHostIngress? = null
    private var currentVoiceRevision: VoiceRevision? = null


    /** Resource-only effects: no lifecycle, SDK, host, provenance or framework authority. */
    private fun stopOriginalAOwnedLocation() {
        if (::locationController.isInitialized) {
            val captured = locationController
            captured.stop()
        }
    }

    private fun destroyOriginalAOwnedResources() {
        val speech = speechRecognizer
        val tts = textToSpeech
        val focus = asraTtsFocusRequest
        val manager = if (::audioManager.isInitialized) audioManager else null
        var primary: Throwable? = null
        fun attempt(effect: () -> Unit) {
            try {
                effect()
            } catch (failure: Throwable) {
                if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                val first = primary
                if (first == null) primary = failure
                else if (failure !== first && first.suppressed.none { it === failure })
                    first.addSuppressed(failure)
            }
        }
        if (speech != null) {
            attempt { speech.cancel() }
            attempt { speech.destroy() }
            if (speechRecognizer === speech) speechRecognizer = null
        }
        if (tts != null) attempt { tts.stop() }
        if (focus != null) {
            if (manager != null) attempt { manager.abandonAudioFocusRequest(focus) }
            if (asraTtsFocusRequest === focus) asraTtsFocusRequest = null
        }
        if (tts != null) {
            attempt { tts.shutdown() }
            if (textToSpeech === tts) textToSpeech = null
        }
        primary?.let { throw it }
    }

    private fun reportOriginalAResourceFailure(effect: () -> Unit) {
        try {
            effect()
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            Log.w(TAG, "Original-A resource attempt failed", failure)
        }
    }

    /** Exclusive pre-D304 fallback; ordinary resource failure cannot suppress framework. */
    private fun invokeOriginalAFrameworkResourceFallback(event: GenuineLifecycleEvent) {
        try {
            when (event) {
                GenuineLifecycleEvent.STOP -> reportOriginalAResourceFailure { stopOriginalAOwnedLocation() }
                GenuineLifecycleEvent.DESTROY -> reportOriginalAResourceFailure { destroyOriginalAOwnedResources() }
                else -> Unit
            }
        } finally {
            invokeDormantOriginalFrameworkLifecycle(event)
        }
    }

    /** Labels account for attempts only. Called solely after normal D304 return. */
    private fun completeOriginalAOwnerResourceEffect(
        event: GenuineLifecycleEvent, result: GenuineLifecycleResult,
    ) {
        when (event) {
            GenuineLifecycleEvent.STOP -> if ("locationStop" !in result.enteredEffects)
                reportOriginalAResourceFailure { stopOriginalAOwnedLocation() }
            GenuineLifecycleEvent.DESTROY -> if ("destroyCleanup" !in result.enteredEffects)
                reportOriginalAResourceFailure { destroyOriginalAOwnedResources() }
            else -> Unit
        }
    }

    /** Retrieve the captured exact wrapper's scope; never mint, reconstruct or retry. */
    private fun existingOriginalABootstrapScope(
        bundle: OriginalAViewOwnerBundle, wrapper: OriginalANoVendorEntryBootstrapLease?,
    ): NoVendorEntryBootstrap? {
        if (wrapper == null) return null
        return try {
            scopeDormantOriginalANoVendorEntryBootstrap(
                bundle.context, noVendorEntryProcessProvenance, bundle, wrapper,
            )
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        (application as? KNApplication)?.installForLegacyNavigation()
        try {
            val context = LegacyGuidanceProcessContext.dormantProduction()
            val bundle = publishDormantOriginalAViewOwner(context, this, activeGuidanceObservation)
            if (bundle != null) {
                try {
                    issueDormantOriginalANoVendorEntryBootstrap(context, noVendorEntryProcessProvenance, bundle)
                } catch (failure: Throwable) {
                    if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                    Log.w(TAG, "Original-A adjacent bootstrap issue failed", failure)
                }
            }
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            Log.w(TAG, "Original-A bundle publication failed", failure)
        }
        Log.i(TAG, "Application created")
        locationController = DeviceLocationController(
            context = this,
            onLocation = ::showLocation,
            onError = ::showError,
        )
        audioManager = getSystemService(AudioManager::class.java)
        setContentView(createDrivingShell())
        val conversationTicket = intent.getStringExtra("asra_conversation_ticket")
        conversationNavigationMode = conversationTicket != null
        conversationDestination = com.rainbowphone89.asra.live.ConversationNavigationHandoff.take(conversationTicket, System.currentTimeMillis())
        if (conversationNavigationMode) {
            productMicrophone?.visibility = View.GONE
            conversationNavigationCover = TextView(this).apply {
                text = "ASRA\n길안내를 준비하고 있어요"
                textSize = 22f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.rgb(9, 20, 31))
                contentDescription = "ASRA_CONVERSATION_HOME"
            }
            findViewById<FrameLayout>(android.R.id.content).addView(conversationNavigationCover, FrameLayout.LayoutParams(-1, -1))
        }
        initializeTextToSpeech()
        if (!hasFineLocationPermission()) {
            statusView.text = "KAKAO SDK · 정확한 위치 권한 필요"
        }
    }

    override fun onStart() {
        loseCurrentLocationAction(true)
        val bundle = originalAViewOwnerBundleSlot
        if (bundle == null) {
            invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.START)
            return
        }
        loseDormantGroup3GenuineEntry(bundle)
        val wrapper = originalANoVendorEntryBootstrapLeaseSlot
        val bootstrap = existingOriginalABootstrapScope(bundle, wrapper)
        val port = try {
            createDormantNativeGenuineLifecyclePort(GenuineLifecycleEvent.START)
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            Log.w(TAG, "Original-A START port construction failed", failure)
            invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.START)
            return
        }
        forwardDormantOriginalAGenuineLifecycle(bundle, GenuineLifecycleEvent.START, bootstrap, port)
        Log.i(TAG, "Application started")
    }

    override fun onResume() {
        loseCurrentLocationAction(true)
        val bundle = originalAViewOwnerBundleSlot
        if (bundle == null) {
            invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.RESUME)
            return
        }
        loseDormantGroup3GenuineEntry(bundle)
        val wrapper = originalANoVendorEntryBootstrapLeaseSlot
        val bootstrap = existingOriginalABootstrapScope(bundle, wrapper)
        val port = try {
            createDormantNativeGenuineLifecyclePort(GenuineLifecycleEvent.RESUME)
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            Log.w(TAG, "Original-A RESUME port construction failed", failure)
            invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.RESUME)
            return
        }
        val selection = selectDormantGroup3Resume(bundle)
        val result = forwardDormantOriginalAGenuineLifecycle(bundle, GenuineLifecycleEvent.RESUME, bootstrap, port)
        if (selection != null) {
            runDormantOriginalAGroup3PostResume(
                selection, result, NativeGroup3MapEffects(), { NativeDormantPhysicalViewTransport() },
            )
        }
        if (result.disposition == GenuineLifecycleDisposition.ACTIVATED && foregroundVoice == null) {
            initializeDormantOriginalACanonicalSdk(bundle.context, bundle)
        }
        currentLocationResumed = result.disposition == GenuineLifecycleDisposition.ACTIVATED
        resumeCurrentLocationPermission()
        resumeHandsFreeProduct()
    }

    override fun onPause() {
        suspendHandsFreeProduct()
        loseCurrentLocationAction(true)
        val bundle = originalAViewOwnerBundleSlot
        if (bundle == null) {
            invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.PAUSE)
            return
        }
        loseDormantGroup3GenuineEntry(bundle)
        val wrapper = originalANoVendorEntryBootstrapLeaseSlot
        val bootstrap = existingOriginalABootstrapScope(bundle, wrapper)
        val port = try {
            createDormantNativeGenuineLifecyclePort(GenuineLifecycleEvent.PAUSE)
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            Log.w(TAG, "Original-A PAUSE port construction failed", failure)
            invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.PAUSE)
            return
        }
        forwardDormantOriginalAGenuineLifecycle(bundle, GenuineLifecycleEvent.PAUSE, bootstrap, port)
    }

    override fun onStop() {
        suspendHandsFreeProduct()
        loseCurrentLocationAction(true)
        val bundle = originalAViewOwnerBundleSlot
        if (bundle == null) {
            invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.STOP)
            return
        }
        loseDormantGroup3GenuineEntry(bundle)
        val wrapper = originalANoVendorEntryBootstrapLeaseSlot
        val bootstrap = existingOriginalABootstrapScope(bundle, wrapper)
        val port = try {
            createDormantNativeGenuineLifecyclePort(GenuineLifecycleEvent.STOP)
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            Log.w(TAG, "Original-A STOP port construction failed", failure)
            invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.STOP)
            return
        }
        val result = forwardDormantOriginalAGenuineLifecycle(bundle, GenuineLifecycleEvent.STOP, bootstrap, port)
        completeOriginalAOwnerResourceEffect(GenuineLifecycleEvent.STOP, result)
        Log.i(TAG, "Application stopped")
    }

    override fun onDestroy() {
        suspendHandsFreeProduct()
        loseCurrentLocationAction(false)
        val bundle = originalAViewOwnerBundleSlot
        if (bundle == null) {
            invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.DESTROY)
            return
        }
        loseDormantGroup3GenuineEntry(bundle)
        val wrapper = originalANoVendorEntryBootstrapLeaseSlot
        val bootstrap = existingOriginalABootstrapScope(bundle, wrapper)
        val port = try {
            createDormantNativeGenuineLifecyclePort(GenuineLifecycleEvent.DESTROY)
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            Log.w(TAG, "Original-A DESTROY port construction failed", failure)
            invokeOriginalAFrameworkResourceFallback(GenuineLifecycleEvent.DESTROY)
            return
        }
        val result = forwardDormantOriginalAGenuineLifecycle(bundle, GenuineLifecycleEvent.DESTROY, bootstrap, port)
        completeOriginalAOwnerResourceEffect(GenuineLifecycleEvent.DESTROY, result)
        if (wrapper != null) {
            releaseDormantOriginalANoVendorEntryBootstrapAfterPermanentLoss(
                bundle.context, noVendorEntryProcessProvenance, bundle, wrapper,
            )
        }
    }

    private fun createDrivingShell(): View {
        val root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(8, 11, 15)) }

        canvasHost = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(8, 11, 15))
        }
        root.addView(canvasHost, FrameLayout.LayoutParams(-1, -1))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(dp(20), dp(16), dp(20), dp(18))
            setBackgroundColor(Color.argb(232, 17, 24, 31))
        }
        val title = TextView(this).apply {
            text = "ASRA"
            setTextColor(Color.WHITE)
            textSize = 24f
        }
        statusView = TextView(this).apply {
            text = "FOUNDATION · KAKAO SDK 초기화 준비"
            setTextColor(Color.rgb(85, 214, 190))
            textSize = 13f
        }
        locationView = TextView(this).apply {
            text = "현재 위치: 확인 전"
            setTextColor(Color.LTGRAY)
            textSize = 14f
            setPadding(0, dp(8), 0, dp(8))
        }
        val locate = Button(this).apply {
            text = "현재 위치 확인"
            setOnClickListener { ensurePermissionAndLocate() }
        }
        searchInput = EditText(this).apply {
            hint = "목적지 검색 (예: 영주역, 조암로 72-39)"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.rgb(150, 160, 170))
            setSingleLine(true)
        }
        searchButton = Button(this).apply {
            text = "목적지 검색"
            isEnabled = false
            setOnClickListener { searchDestinationCandidates() }
        }
        waypointButton = Button(this).apply {
            text = "경유지 설정 테스트"
            isEnabled = false
            setOnClickListener { toggleWaypointSelection() }
        }
        routeOptionButton = Button(this).apply {
            text = "경로옵션 · 추천"
            isEnabled = false
            setOnClickListener { cycleRoutePriority() }
        }
        voiceView = TextView(this).apply {
            text = "음성: 확인 전"
            setTextColor(Color.LTGRAY)
            textSize = 14f
            setPadding(0, dp(8), dp(4), dp(4))
            maxLines = 11
            isVerticalScrollBarEnabled = true
            movementMethod = ScrollingMovementMethod()
            isClickable = true
            isFocusable = true
        }
        voiceButton = Button(this).apply {
            text = "ASRA에게 말하기"
            setOnClickListener { ensureMicrophoneAndStartVoiceTest() }
        }
        g4PoiProbeButton = Button(this).apply {
            text = "G6 · 주유소 경유 경로 진단"
            setOnClickListener { runG4KnsdkPoiProbe() }
        }
        activeGuidanceSnapshotButton = Button(this).apply {
            text = "G6 · ACTIVE SNAPSHOT 읽기 진단"
            setOnClickListener { runActiveGuidanceSnapshotProbe() }
        }
        fuelRangeInput = EditText(this).apply {
            hint = "남은 주행가능거리 (예: 80)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true)
        }
        fuelRangeUnitInput = EditText(this).apply {
            hint = "단위: km 또는 m"
            setSingleLine(true)
        }
        fuelTypeInput = EditText(this).apply {
            hint = "유종: 휘발유/고급휘발유/경유/LPG"
            setSingleLine(true)
        }
        val fuelRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(
                fuelRangeInput,
                LinearLayout.LayoutParams(0, -2, 1.4f),
            )
            addView(
                fuelRangeUnitInput,
                LinearLayout.LayoutParams(0, -2, 0.8f),
            )
            addView(
                fuelTypeInput,
                LinearLayout.LayoutParams(0, -2, 1.8f),
            )
        }
        fuelInputReadback = TextView(this).apply {
            text = ""
            setTextColor(Color.LTGRAY)
            textSize = 13f
            setPadding(0, dp(4), 0, dp(4))
        }
        fuelInputButton = Button(this).apply {
            text = "FUEL-01 입력 검토"
            setOnClickListener { handleFuelInputReview() }
        }
        fuelInputContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            addView(fuelRow)
            addView(fuelInputReadback)
            addView(fuelInputButton)
        }
        searchResults = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        guideButton = Button(this).apply {
            text = "길안내 종료"
            isEnabled = false
            setOnClickListener { toggleGuidance() }
        }
        panel.addView(title)
        panel.addView(statusView)
        panel.addView(locationView)
        panel.addView(locate)
        panel.addView(searchInput)
        panel.addView(searchButton)
        panel.addView(waypointButton)
        panel.addView(routeOptionButton)
        // Keep the primary voice action reachable even when diagnostic output becomes long.
        panel.addView(voiceButton)
        panel.addView(g4PoiProbeButton)
        panel.addView(activeGuidanceSnapshotButton)
        panel.addView(fuelInputContainer)
        panel.addView(voiceView)
        panel.addView(searchResults)
        panel.addView(guideButton)

        developerPanel = panel
        root.addView(panel, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
        foregroundVoice = ForegroundVoiceController()
        productStatus = TextView(this).apply {
            text = "ASRA · 준비 중"
            setTextColor(Color.WHITE)
            textSize = 14f
            maxLines = 2
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(Color.argb(190, 17, 24, 31))
            contentDescription = "ASRA 상태"
            if (BuildConfig.DEBUG) setOnLongClickListener { toggleDeveloperPanel(); true }
        }
        root.addView(productStatus, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START).apply {
            setMargins(dp(12), dp(12), dp(12), 0)
        })
        productMicrophone = Button(this).apply {
            text = "ASRA 음성"
            contentDescription = "음성 명령 듣기"
            setOnClickListener { startHandsFreeManualCommand() }
        }
        root.addView(productMicrophone, FrameLayout.LayoutParams(dp(140), dp(52), Gravity.BOTTOM or Gravity.START).apply {
            setMargins(dp(12), 0, 0, dp(16))
        })
        val recenter = Button(this).apply {
            text = "◎"
            contentDescription = "현재 위치로 이동"
            setOnClickListener { retryHandsFreeLocation() }
        }
        root.addView(recenter, FrameLayout.LayoutParams(dp(56), dp(52), Gravity.BOTTOM or Gravity.END).apply {
            setMargins(0, 0, dp(12), dp(16))
        })
        productGuideStop = Button(this).apply {
            text = "안내 종료"
            visibility = View.GONE
            setOnClickListener { toggleGuidance(); refreshHandsFreeProduct() }
        }
        root.addView(productGuideStop, FrameLayout.LayoutParams(dp(110), dp(52), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
            bottomMargin = dp(16)
        })
        return root
    }

    // UI/session orchestration; no replacement SDK/location/map authority.
    private var foregroundVoice: ForegroundVoiceController? = null
    private var developerPanel: LinearLayout? = null
    private var productStatus: TextView? = null
    private var productMicrophone: Button? = null
    private var productGuideStop: Button? = null
    private val handsFreeHandler by lazy { android.os.Handler(Looper.getMainLooper()) }
    private var handsFreeScheduled: Runnable? = null
    private var handsFreePermissionCode: Int? = null
    private var handsFreePermissionSerial = 30_000
    private var handsFreeRecognition: ForegroundVoiceController.Session? = null
    private var handsFreeSpeech: Pair<String, ForegroundVoiceController.Audio>? = null
    private var handsFreeCandidate: MvpVoiceRequest? = null
    private var conversationNavigationMode = false
    private var conversationDestination: com.rainbowphone89.asra.live.ConversationNavigationHandoff.Claim? = null
    private var conversationLaunchAttempted = false
    private var conversationGuidanceConfirmed = false
    private var conversationNavigationCover: TextView? = null

    private fun conversationGuidanceDidStart() {
        if (!conversationNavigationMode || conversationGuidanceConfirmed) return
        conversationGuidanceConfirmed = true
        conversationNavigationCover?.let { (it.parent as? android.view.ViewGroup)?.removeView(it) }
        conversationNavigationCover = null
        Log.i(TAG, "CONVERSATION_KAKAO_NAVIGATION_STARTED=YES")
        refreshHandsFreeProduct()
    }

    /** Re-resolve the in-process provider capability, then reuse the existing validator and one-shot MVP launch. */
    private fun startConversationNavigationIfReady() {
        if (!conversationNavigationMode || conversationLaunchAttempted || !currentLocationResumed) return
        val claim = conversationDestination ?: return
        if (System.currentTimeMillis() > claim.expiresAt || claim.taskRevision < 1 || claim.candidateRevision < 1) {
            conversationDestination = null
            productStatus?.text = "목적지 확인 시간이 지났어요. 대화를 다시 시작해 주세요."
            return
        }
        val context = captureMvpReadyContext() ?: return
        val action = VoiceAction(type = VoiceActionType.NAVIGATE_TO, destinationQuery = claim.candidate.name,
            rawTranscript = claim.approval, interpreterSource = "ASRA_CONVERSATION_BRAIN", interpreterModel = "gpt-6.1-sol")
        if (!VoiceActionValidator.validate(action).valid) { conversationDestination = null; return }
        val key = CurrentLocationProviderConfiguration().restKey()
        if (key.isBlank()) { conversationDestination = null; return }
        conversationLaunchAttempted = true
        val request = MvpVoiceRequest(context, action, key)
        pendingVoiceAction = action
        pendingVoiceCandidates = emptyList()
        mvpVoiceRequestSlot = request
        if (!mvpVoiceRequestFresh(request)) return
        val transport = NativeCurrentLocationSearchTransport()
        Thread {
            val result = runCatching {
                if (!mvpVoiceWorkerFresh(request) || System.currentTimeMillis() > claim.expiresAt) return@Thread
                var resolved: List<PlaceCandidate>? = null
                request.dispatch.execute {
                    resolved = request.session.search { transport.search(claim.candidate.name, context.location, key) }
                } ?: return@Thread
                resolved?.singleOrNull { p -> p.id == claim.candidate.id && p.name == claim.candidate.name &&
                    java.lang.Double.compare(p.longitude, claim.candidate.longitude) == 0 &&
                    java.lang.Double.compare(p.latitude, claim.candidate.latitude) == 0 }
                    ?: error("CONVERSATION_EXACT_PROVIDER_CANDIDATE_NOT_FOUND")
            }
            runOnUiThread {
                if (!mvpVoiceRequestFresh(request) || conversationDestination !== claim || System.currentTimeMillis() > claim.expiresAt) return@runOnUiThread
                result.onSuccess { exact ->
                    if (!request.session.propose(exact) || !mvpVoiceRequestFresh(request)) return@onSuccess
                    pendingVoiceCandidates = listOf(exact)
                    conversationDestination = null
                    Log.i(TAG, "CONVERSATION_EXACT_CANDIDATE_VALIDATED=YES")
                    confirmMvpVoiceNavigation(action, exact, claim.approval)
                }.onFailure {
                    conversationDestination = null
                    invalidateMvpVoiceRequest()
                    pendingVoiceAction = null
                    pendingVoiceCandidates = emptyList()
                    productStatus?.text = "같은 목적지를 확인하지 못했어요. 대화에서 다시 골라 주세요."
                }
            }
        }.start()
    }

    private class HandsFreeSpeechService {
        fun available(host: MainActivity): Boolean = SpeechRecognizer.isRecognitionAvailable(host)
        fun create(host: MainActivity): SpeechRecognizer = SpeechRecognizer.createSpeechRecognizer(host)
    }

    private fun resumeHandsFreeProduct() {
        val flow = foregroundVoice ?: return
        if (!currentLocationResumed) return
        flow.resumed()
        continueHandsFreeSetup()
    }

    private fun continueHandsFreeSetup() {
        val flow = foregroundVoice ?: return
        if (flow.generation == null || !currentLocationResumed || isDestroyed || isFinishing) return
        if (flow.permissionRequestPending) { renderHandsFreeStatus(); return }
        val missing = mutableListOf<String>()
        if (!hasFineLocationPermission()) {
            missing += Manifest.permission.ACCESS_FINE_LOCATION
            missing += Manifest.permission.ACCESS_COARSE_LOCATION
        }
        if (!hasMicrophonePermission()) missing += Manifest.permission.RECORD_AUDIO
        if (missing.isNotEmpty()) {
            cancelHandsFreeRecognizer()
            if (flow.claimPermissionRequest()) {
                if (handsFreePermissionSerial >= 65_000) { flow.permissionSettled(); flow.stopVoice(); return }
                handsFreePermissionCode = ++handsFreePermissionSerial
                requestPermissions(missing.toTypedArray(), requireNotNull(handsFreePermissionCode))
            }
            renderHandsFreeStatus()
            return
        }
        if (guidanceActive || mvpVoiceLaunchSlot != null) { refreshHandsFreeProduct(); return }
        if (captureMvpReadyContext() != null) { flow.mapReady(false); refreshHandsFreeProduct(); return }
        if (currentLocationActionSlot != null) { renderHandsFreeStatus(); return }
        if (flow.claimBootstrap()) {
            // Same R3 path as the former explicit button. No fake resume or new SDK init path.
            val action = prepareCurrentLocationAction(true)
            if (action != null) {
                statusView.text = "현재 위치 탐색 중 · GPS/Wi-Fi"
                beginCurrentLocationAction(action)
            }
        }
        renderHandsFreeStatus()
    }

    private fun suspendHandsFreeProduct() {
        val flow = foregroundVoice ?: return
        flow.suspend()
        handsFreeScheduled?.let { handsFreeHandler.removeCallbacks(it) }
        handsFreeScheduled = null
        handsFreeCandidate = null
        handsFreeSpeech = null
        currentVoiceUtteranceId = null
        textToSpeech?.stop()
        abandonAsraTtsAudioFocus()
        cancelHandsFreeRecognizer()
    }

    private fun retryHandsFreeLocation() {
        val flow = foregroundVoice ?: return
        if (!currentLocationResumed || guidanceActive || mvpVoiceLaunchSlot != null || flow.permissionRequestPending) return
        if (!hasFineLocationPermission() || !hasMicrophonePermission()) {
            flow.retryPermissionSetup()
            continueHandsFreeSetup()
            return
        }
        cancelHandsFreeRecognizer()
        flow.stopVoice()
        handsFreeCandidate = null
        handsFreeSpeech = null
        currentVoiceUtteranceId = null
        textToSpeech?.stop()
        abandonAsraTtsAudioFocus()
        // Explicit fallback can retry a failed generation; automatic setup itself never loops.
        ensurePermissionAndLocate()
        flow.idle()
        refreshHandsFreeProduct()
    }

    private fun toggleDeveloperPanel() {
        if (!BuildConfig.DEBUG) return
        val panel = developerPanel ?: return
        val flow = foregroundVoice ?: return
        panel.visibility = if (panel.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        if (panel.visibility == View.VISIBLE) {
            flow.stopVoice()
            handsFreeCandidate = null
            handsFreeSpeech = null
            currentVoiceUtteranceId = null
            textToSpeech?.stop()
            abandonAsraTtsAudioFocus()
            cancelHandsFreeRecognizer()
        } else { flow.idle(); refreshHandsFreeProduct() }
        productMicrophone?.visibility = if (panel.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        renderHandsFreeStatus()
    }

    private fun renderHandsFreeStatus() {
        val flow = foregroundVoice ?: return
        val label = when (flow.state) {
            ForegroundVoiceController.State.DISABLED -> "음성 다시 시도"
            ForegroundVoiceController.State.WAITING_PERMISSIONS -> "위치·마이크 권한 허용 필요"
            ForegroundVoiceController.State.PREPARING_MAP -> "현재 위치 확인 중"
            ForegroundVoiceController.State.WAKE_LISTENING -> if (guidanceActive) "길안내 중" else "대기 중 · 아스라야"
            ForegroundVoiceController.State.COMMAND_LISTENING -> "듣는 중"
            ForegroundVoiceController.State.INTERPRETING -> if (mvpVoiceLaunchSlot != null) "길안내 준비 중" else "목적지 찾는 중"
            ForegroundVoiceController.State.WAITING_CONFIRMATION,
            ForegroundVoiceController.State.CONFIRMATION_LISTENING ->
                (handsFreeCandidate?.session?.let { pendingVoiceCandidates.firstOrNull()?.name } ?: "목적지").take(32) + "으로 안내할까요?"
            ForegroundVoiceController.State.GUIDANCE_ACTIVE -> "길안내 중"
            ForegroundVoiceController.State.SUSPENDED_FOR_NAV_VOICE -> "내비 음성 안내 중"
        }
        productStatus?.text = "ASRA · " + label
        productMicrophone?.isEnabled = !navigationVoiceActive && flow.state != ForegroundVoiceController.State.INTERPRETING
        productGuideStop?.visibility = if (guidanceActive && developerPanel?.visibility != View.VISIBLE) View.VISIBLE else View.GONE
    }

    private fun refreshHandsFreeProduct() {
        if (conversationNavigationMode) {
            startConversationNavigationIfReady()
            productMicrophone?.visibility = View.GONE
            productStatus?.text = if (conversationGuidanceConfirmed) "ASRA · 길안내 중" else "ASRA · 목적지 확인 중"
            productGuideStop?.visibility = if (guidanceActive) View.VISIBLE else View.GONE
            return
        }
        val flow = foregroundVoice ?: return
        if (flow.generation == null || !currentLocationResumed) return
        if (guidanceActive && flow.state == ForegroundVoiceController.State.INTERPRETING) flow.guidanceStarted()
        val ready = guidanceActive || captureMvpReadyContext() != null
        if (ready) flow.mapReady(guidanceActive)
        renderHandsFreeStatus()
        if (ready && developerPanel?.visibility != View.VISIBLE) scheduleHandsFreeListening()
    }

    private fun scheduleHandsFreeListening(delay: Long = 650L) {
        val flow = foregroundVoice ?: return
        val original = flow.generation ?: return
        if (!currentLocationResumed || navigationVoiceActive || flow.session != null || flow.audio != null ||
            developerPanel?.visibility == View.VISIBLE) return
        handsFreeScheduled?.let { handsFreeHandler.removeCallbacks(it) }
        val task = Runnable {
            handsFreeScheduled = null
            if (foregroundVoice === flow && flow.generation === original && currentLocationResumed &&
                !navigationVoiceActive && developerPanel?.visibility != View.VISIBLE) startHandsFreeListening()
        }
        handsFreeScheduled = task
        handsFreeHandler.postDelayed(task, delay)
    }

    private fun cancelHandsFreeRecognizer() {
        handsFreeRecognition = null
        val recognizer = speechRecognizer
        speechRecognizer = null
        runCatching { recognizer?.cancel() }
        runCatching { recognizer?.destroy() }
    }

    private fun releaseHandsFreeRecognizer(session: ForegroundVoiceController.Session) {
        if (handsFreeRecognition !== session) return
        handsFreeRecognition = null
        val recognizer = speechRecognizer
        speechRecognizer = null
        runCatching { recognizer?.destroy() }
    }

    private fun startHandsFreeListening() {
        val flow = foregroundVoice ?: return
        if (!currentLocationResumed || !hasMicrophonePermission() || navigationVoiceActive ||
            developerPanel?.visibility == View.VISIBLE) return
        val session = flow.claimListening(guidanceActive || captureMvpReadyContext() != null, navigationVoiceActive) ?: return
        if (session.mode == ForegroundVoiceController.Mode.CONFIRMATION &&
            (handsFreeCandidate == null || !mvpVoiceRequestFresh(requireNotNull(handsFreeCandidate)))) {
            handsFreeCandidate = null
            flow.idle()
            renderHandsFreeStatus()
            return
        }
        val service = HandsFreeSpeechService()
        if (!service.available(this)) { flow.stopVoice(); renderHandsFreeStatus(); return }
        try {
            cancelHandsFreeRecognizer()
            val recognizer = service.create(this)
            speechRecognizer = recognizer
            handsFreeRecognition = session
            recognizer.setRecognitionListener(createHandsFreeRecognitionListener(flow, session))
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            }
            renderHandsFreeStatus()
            recognizer.startListening(intent)
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            val retry = flow.recognitionError(session, false)
            releaseHandsFreeRecognizer(session)
            if (retry) scheduleHandsFreeListening(2_000L)
            renderHandsFreeStatus()
        }
    }

    private fun createHandsFreeRecognitionListener(flow: ForegroundVoiceController,
        session: ForegroundVoiceController.Session): RecognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) { if (flow.owns(session)) renderHandsFreeStatus() }
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onPartialResults(partialResults: Bundle?) = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit
        override fun onError(error: Int) {
            if (!flow.owns(session)) return
            val transient = error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
            val retry = flow.recognitionError(session, transient)
            releaseHandsFreeRecognizer(session)
            if (retry) scheduleHandsFreeListening(if (transient) 750L else 3_000L)
            renderHandsFreeStatus()
        }
        override fun onResults(results: Bundle?) {
            if (!flow.owns(session)) return
            val hypotheses = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                .orEmpty().map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            val utterance = flow.recognize(session, hypotheses)
            releaseHandsFreeRecognizer(session)
            if (::voiceView.isInitialized) voiceView.text = "인식: " + hypotheses.firstOrNull().orEmpty()
            when (utterance) {
                ForegroundVoiceController.Utterance.Ignore -> scheduleHandsFreeListening()
                ForegroundVoiceController.Utterance.AcknowledgeWake ->
                    speakHandsFreePrompt("네, 말씀하세요.", ForegroundVoiceController.Mode.COMMAND)
                is ForegroundVoiceController.Utterance.Command -> interpretPhase4Transcript(utterance.text)
                is ForegroundVoiceController.Utterance.Confirmation -> handleHandsFreeConfirmation(utterance.hypotheses)
            }
            renderHandsFreeStatus()
        }
    }

    private fun startHandsFreeManualCommand() {
        val flow = foregroundVoice ?: return
        if (flow.generation == null || !currentLocationResumed || navigationVoiceActive) return
        if (!hasFineLocationPermission() || !hasMicrophonePermission()) {
            flow.retryPermissionSetup(); continueHandsFreeSetup(); return
        }
        val mode = if (handsFreeCandidate?.let { mvpVoiceRequestFresh(it) } == true)
            ForegroundVoiceController.Mode.CONFIRMATION else ForegroundVoiceController.Mode.COMMAND
        if (!flow.manual(mode)) return
        handsFreeSpeech = null
        currentVoiceUtteranceId = null
        textToSpeech?.stop()
        abandonAsraTtsAudioFocus()
        cancelHandsFreeRecognizer()
        scheduleHandsFreeListening(100L)
        renderHandsFreeStatus()
    }

    private fun speakHandsFreePrompt(text: String, next: ForegroundVoiceController.Mode) {
        val flow = foregroundVoice ?: return
        val audio = flow.prompt(next) ?: return
        cancelHandsFreeRecognizer()
        val id = "asra-hands-free-" + System.nanoTime()
        handsFreeSpeech = id to audio
        currentVoiceUtteranceId = id
        renderHandsFreeStatus()
        handsFreeHandler.postDelayed({
            if (handsFreeSpeech?.first == id && flow.audio === audio) {
                textToSpeech?.stop()
                finishHandsFreePrompt(id)
            }
        }, 15_000L)
        if (!ttsReady || navigationVoiceActive || !requestAsraTtsAudioFocus()) {
            finishHandsFreePrompt(id)
            return
        }
        if (textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) != TextToSpeech.SUCCESS)
            finishHandsFreePrompt(id)
    }

    private fun finishHandsFreePrompt(id: String?) {
        val flow = foregroundVoice ?: return
        val pending = handsFreeSpeech ?: return
        if (id != pending.first || !flow.finishPrompt(pending.second)) return
        handsFreeSpeech = null
        currentVoiceUtteranceId = null
        abandonAsraTtsAudioFocus()
        scheduleHandsFreeListening(350L)
        renderHandsFreeStatus()
    }

    private fun handleHandsFreeConfirmation(hypotheses: List<String>) {
        val flow = foregroundVoice ?: return
        val request = handsFreeCandidate
        if (request == null || !mvpVoiceRequestFresh(request)) {
            handsFreeCandidate = null
            flow.idle(); refreshHandsFreeProduct(); return
        }
        val parsed = hypotheses.map { it to LocalVoiceConfirmationParser.parse(it) }
            .filter { it.second != VoiceConfirmationDecision.UNKNOWN }
        if (parsed.isEmpty() || parsed.map { it.second }.distinct().size != 1) {
            speakHandsFreePrompt("네 또는 취소라고 말씀해 주세요.", ForegroundVoiceController.Mode.CONFIRMATION)
            return
        }
        flow.interpretingConfirmation()
        handsFreeCandidate = null
        val matched = parsed.first()
        handlePhase4Confirmation(matched.second, matched.first)
        renderHandsFreeStatus()
    }

    private fun handsFreeNavigationStarted() {
        val flow = foregroundVoice ?: return
        flow.navigationStarted()
        handsFreeScheduled?.let { handsFreeHandler.removeCallbacks(it) }
        handsFreeScheduled = null
        val ownedPrompt = handsFreeSpeech != null
        handsFreeSpeech = null
        handsFreeCandidate = null
        cancelHandsFreeRecognizer()
        if (ownedPrompt) {
            currentVoiceUtteranceId = null
            textToSpeech?.stop()
            abandonAsraTtsAudioFocus()
        }
        renderHandsFreeStatus()
    }

    private fun handsFreeNavigationFinished() {
        foregroundVoice?.navigationFinished(guidanceActive)
        refreshHandsFreeProduct()
    }


    private fun runActiveGuidanceSnapshotProbe() {
        val guidance = if (sdkInitialized) KNSDK.sharedGuidance() else null
        val result = activeGuidanceObservation.capture {
            readActiveGuidanceObservation(guidance)
        }

        statusView.text = when (result.status) {
            "OBSERVATION_CAPTURED" -> "G6 · ACTIVE SNAPSHOT 읽기 완료"
            "BLOCKED_NO_ACTIVE_GUIDANCE" -> "G6 · 실행 중인 길안내 관찰 없음"
            else -> "G6 · ACTIVE SNAPSHOT · " + result.status
        }
        voiceView.text = result.toDisplayText(KNSDK_PINNED_VERSION)
    }

    private fun readActiveGuidanceObservation(guidance: KNGuidance?): ActiveGuidanceSdkObservation {
        if (guidance == null) {
            return ActiveGuidanceSdkObservation(
                guidanceStateAvailable = false,
                tripPresent = false,
                tripReadState = ActiveGuidanceReadState.SDK_NULL,
                tripLocalReference = null,
                goal = ActiveGuidanceRead.sdkNull(),
                vias = ActiveGuidanceRead.sdkNull(),
                passedVias = ActiveGuidanceRead.sdkNull(),
                routePresent = false,
                routeLocalReference = null,
                rawRouteReferences = ActiveGuidanceRead.sdkNull(),
                routeKeyPresent = false,
                configuration = emptyActiveGuidanceConfiguration(),
                remainDist = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.SDK_NULL),
                remainTime = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.SDK_NULL),
            )
        }

        val tripRead = readSdkNullable { guidance.trip }
        val trip = tripRead.value
        val routesRead = readSdkNullable { guidance.routesOnGuide?.toList() }
        val routes = routesRead.value
        val route = routes?.getOrNull(0)
        val rawRouteReferences = when (routesRead.state) {
            ActiveGuidanceReadState.VALUE ->
                ActiveGuidanceRead.value(routes.orEmpty().map { it as Any? })
            ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
            ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceRead.readError()
            ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceRead.unsupported()
        }

        return ActiveGuidanceSdkObservation(
            guidanceStateAvailable = runCatching { guidance.guideState }.isSuccess,
            tripPresent = trip != null,
            tripReadState = tripRead.state,
            tripLocalReference = trip,
            goal = readSdkNullable { trip?.goal?.let(::copyPoiObservation) },
            vias = readSdkNullable { trip?.vias?.map(::copyPoiObservation) },
            passedVias = readSdkNullable { trip?.passedVias()?.map(::copyPoiObservation) },
            routePresent = route != null,
            routeLocalReference = route,
            rawRouteReferences = rawRouteReferences,
            routeKeyPresent = runCatching { !route?.drkey.isNullOrBlank() }.getOrDefault(false),
            configuration = copyActiveGuidanceConfiguration(trip, route),
            remainDist = readRemainingDiagnostic { trip?.remainDist() },
            remainTime = readRemainingDiagnostic { trip?.remainTime() },
        )
    }

    private fun copyPoiObservation(poi: KNPOI): ActiveGuidancePoiObservation =
        readSdkNullable { poi.pos }.let { position ->
            ActiveGuidancePoiObservation(
                katecX = position.mapValue { it.x },
                katecY = position.mapValue { it.y },
                poiId = readSdkNullable { poi.poiId },
                rpFlag = readSdkNullable { poi.rpFlag },
                linkFilterType = readSdkValue { poi.linkFilterType.toString() },
                destinationType = readSdkValue { poi.destinationType.toString() },
                indoorInfoState = try {
                    if (poi.indoorInfo == null) {
                        ActiveGuidanceTargetExtensionState.SDK_NULL
                    } else {
                        ActiveGuidanceTargetExtensionState.VALUE_PRESENT_UNSUPPORTED
                    }
                } catch (_: Throwable) {
                    ActiveGuidanceTargetExtensionState.READ_ERROR
                },
            )
        }

    private fun copyLocationObservation(locationGuide: KNGuide_Location): ActiveGuidanceLocationObservation {
        val primary = readSdkNullable { locationGuide.locationForPrimaryRoute }
        val position = when (primary.state) {
            ActiveGuidanceReadState.VALUE -> readSdkNullable { primary.value?.pos }
            ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
            ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceRead.readError()
            ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceRead.unsupported()
        }
        return ActiveGuidanceLocationObservation(
            rawPresent = readSdkNullable { locationGuide.gpsOrigin }.state == ActiveGuidanceReadState.VALUE,
            matchedPresent = readSdkNullable { locationGuide.gpsMatched }.state == ActiveGuidanceReadState.VALUE,
            primaryRoutePresent = primary.state == ActiveGuidanceReadState.VALUE,
            primaryKatecX = position.mapValue { it.x },
            primaryKatecY = position.mapValue { it.y },
            roadContextPresent = primary.state == ActiveGuidanceReadState.VALUE,
        )
    }

    private fun copyActiveGuidanceConfiguration(
        trip: com.kakaomobility.knsdk.trip.kntrip.KNTrip?,
        route: KNRoute?,
    ): ActiveGuidanceConfigurationObservation {
        val routeConfiguration = readSdkNullable { trip?.routeConfig }
        val projection = when (routeConfiguration.state) {
            ActiveGuidanceReadState.VALUE -> {
                val config = routeConfiguration.value!!
                val freight = readSdkNullable { config.freightOption }
                val autonomous = readSdkNullable { config.autonomousDrivingOption }
                val preferred = readSdkNullable { config.preferredRouteOption }
                ActiveGuidanceRead.value(
                    ActiveGuidanceRouteConfigurationProjection(
                        carType = readSdkValue { config.carType.toString() },
                        fuel = readSdkValue { config.fuel.toString() },
                        useHipass = readSdkValue { config.useHipass },
                        usage = readSdkValue { config.usage.toString() },
                        carWidth = readSdkValue { config.carWidth },
                        carHeight = readSdkValue { config.carHeight },
                        carLength = readSdkValue { config.carLength },
                        carWeight = readSdkValue { config.carWeight },
                        freightOption = freight.presenceRead(),
                        freightAvoidUTurn = freight.flatMapValue { readSdkValue { it.avoidUTurn } },
                        freightAvoidLaneCnt = freight.flatMapValue { readSdkValue { it.avoidLaneCnt } },
                        freightAvoidWaterProtection =
                            freight.flatMapValue { readSdkValue { it.avoidWaterProtection } },
                        freightAvoidCityRestriction =
                            freight.flatMapValue { readSdkValue { it.avoidCityRestriction.toString() } },
                        autonomousDrivingOption = autonomous.presenceRead(),
                        autonomousUseAutonomousDrivingLink =
                            autonomous.flatMapValue { readSdkValue { it.useAutonomousDrivingLink } },
                        autonomousOddId = autonomous.flatMapValue { readSdkValue { it.oddId } },
                        preferredRouteOption = preferred.presenceRead(),
                        preferredPredefinedOptionType =
                            preferred.flatMapValue { readSdkValue { it.predefinedOptionType.toString() } },
                        preferredPredefinedOptionExtra =
                            preferred.flatMapValue { readSdkNullable { it.predefinedOptionExtra } },
                    ),
                )
            }
            ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
            ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceRead.readError()
            ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceRead.unsupported()
        }
        return ActiveGuidanceConfigurationObservation(
            routeConfiguration = projection,
            useMultiRoute = if (trip == null) ActiveGuidanceRead.sdkNull() else readSdkValue { trip.useMultiRoute },
            routePriority = readSdkNullable { route?.priority?.toString() },
            routeAvoidOptions = readSdkNullable { route?.avoidOptions },
        )
    }

    private fun emptyActiveGuidanceConfiguration() = ActiveGuidanceConfigurationObservation(
        routeConfiguration = ActiveGuidanceRead.sdkNull(),
        useMultiRoute = ActiveGuidanceRead.sdkNull(),
        routePriority = ActiveGuidanceRead.sdkNull(),
        routeAvoidOptions = ActiveGuidanceRead.sdkNull(),
    )

    private inline fun <T : Any> readSdkNullable(block: () -> T?): ActiveGuidanceRead<T> =
        try {
            block()?.let { ActiveGuidanceRead.value(it) } ?: ActiveGuidanceRead.sdkNull()
        } catch (_: Throwable) {
            ActiveGuidanceRead.readError()
        }

    private inline fun <T : Any> readSdkValue(block: () -> T): ActiveGuidanceRead<T> =
        try {
            ActiveGuidanceRead.value(block())
        } catch (_: Throwable) {
            ActiveGuidanceRead.readError()
        }

    private inline fun readRemainingDiagnostic(block: () -> Int?): ActiveGuidanceRemainingObservation =
        try {
            val value = block()
            when {
                value == null -> ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.SDK_NULL)
                value < 0 -> ActiveGuidanceRemainingObservation(
                    ActiveGuidanceReadState.UNSUPPORTED,
                    unavailableReason = "NEGATIVE_VALUE",
                )
                else -> ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.VALUE, value)
            }
        } catch (_: Throwable) {
            ActiveGuidanceRemainingObservation(
                ActiveGuidanceReadState.READ_ERROR,
                unavailableReason = "GETTER_ERROR",
            )
        }

    private fun <T : Any, R : Any> ActiveGuidanceRead<T>.mapValue(
        transform: (T) -> R,
    ): ActiveGuidanceRead<R> = when (state) {
        ActiveGuidanceReadState.VALUE -> readSdkValue { transform(value!!) }
        ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
        ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceRead.readError()
        ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceRead.unsupported()
    }

    private fun <T : Any, R : Any> ActiveGuidanceRead<T>.flatMapValue(
        transform: (T) -> ActiveGuidanceRead<R>,
    ): ActiveGuidanceRead<R> = when (state) {
        ActiveGuidanceReadState.VALUE -> transform(value!!)
        ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
        ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceRead.readError()
        ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceRead.unsupported()
    }

    private fun <T : Any> ActiveGuidanceRead<T>.presenceRead(): ActiveGuidanceRead<Boolean> =
        when (state) {
            ActiveGuidanceReadState.VALUE -> ActiveGuidanceRead.value(true)
            ActiveGuidanceReadState.SDK_NULL -> ActiveGuidanceRead.sdkNull()
            ActiveGuidanceReadState.READ_ERROR -> ActiveGuidanceRead.readError()
            ActiveGuidanceReadState.UNSUPPORTED -> ActiveGuidanceRead.unsupported()
        }

    private fun runG4KnsdkPoiProbe() {
        if (!sdkInitialized) {
            statusView.text = "G6 · KNSDK 초기화 필요"
            voiceView.text = "G6_FUEL_VIA_ROUTE_PROBE\nstatus=BLOCKED_SDK_NOT_READY\nexecution=OFF"
            return
        }

        statusView.text = "G6 · 주유소 입구 경유 경로 비교 중"
        voiceView.text = "G6_FUEL_VIA_ROUTE_PROBE\nmode=BASELINE_VS_VIA\nexecution=OFF\nsearch=PENDING"

        val center = DoublePoint(G4_SAMPLE_KATEC_X.toDouble(), G4_SAMPLE_KATEC_Y.toDouble())
        val searchMbr = MBR(
            IntPoint(G4_SAMPLE_KATEC_X - G4_AROUND_HALF_SPAN_M, G4_SAMPLE_KATEC_Y - G4_AROUND_HALF_SPAN_M),
            IntPoint(G4_SAMPLE_KATEC_X + G4_AROUND_HALF_SPAN_M, G4_SAMPLE_KATEC_Y + G4_AROUND_HALF_SPAN_M),
        )

        KNSDK.reqPoiSearchAround(
            10,
            KNCarFuel.KNCarFuel_Diesel,
            center,
            searchMbr,
        ) { searchError, aroundResult ->
            if (searchError != null || aroundResult == null) {
                runOnUiThread {
                    val code = searchError?.code?.toString() ?: "UNKNOWN"
                    statusView.text = "G6 · 주유소 주변검색 실패 · " + code
                    voiceView.text = buildString {
                        append("G6_FUEL_VIA_ROUTE_PROBE")
                        append("\nmode=BASELINE_VS_VIA")
                        append("\nstatus=ERROR_AROUND")
                        append("\nerror_code=").append(code)
                        append("\nguidance_started=false")
                        append("\nexecution=OFF")
                    }
                }
                return@reqPoiSearchAround
            }

            val evidence = extractG4AroundTarget(aroundResult)
            val stationEntrance = evidence.goalPoi
            if (stationEntrance == null || evidence.matchCount != 1) {
                runOnUiThread {
                    statusView.text = "G6 · 정확한 주유소 입구 후보 없음"
                    voiceView.text = buildString {
                        append("G6_FUEL_VIA_ROUTE_PROBE")
                        append("\nmode=BASELINE_VS_VIA")
                        append("\nstatus=BLOCKED_TARGET")
                        append("\n").append(evidence.summary)
                        append("\nguidance_started=false")
                        append("\nexecution=OFF")
                    }
                }
                return@reqPoiSearchAround
            }

            val syntheticStart = KNPOI(
                "G6_SYNTHETIC_START",
                G6_SYNTHETIC_START_KATEC_X,
                G6_SYNTHETIC_START_KATEC_Y,
                "G6 synthetic fixed start",
            )
            val originalFinal = KNPOI(
                "강남역 2호선 입구",
                TEST_GOAL_KATEC_X,
                TEST_GOAL_KATEC_Y,
                "강남역 2호선 입구",
            )

            KNSDK.makeTripWithStart(
                syntheticStart,
                originalFinal,
                null,
                null,
            ) { baselineTripError, baselineTrip ->
                if (baselineTripError != null || baselineTrip == null) {
                    runOnUiThread {
                        val code = baselineTripError?.code?.toString() ?: "UNKNOWN"
                        statusView.text = "G6 · baseline KNTrip 생성 실패 · " + code
                        voiceView.text = "G6_FUEL_VIA_ROUTE_PROBE\nstatus=ERROR_BASELINE_TRIP\nerror_code=" + code + "\nguidance_started=false\nexecution=OFF"
                    }
                    return@makeTripWithStart
                }

                val baselineGoal = baselineTrip.goal
                val baselineGoalPreserved =
                    baselineGoal.pos.x == originalFinal.pos.x &&
                        baselineGoal.pos.y == originalFinal.pos.y

                baselineTrip.routeWithPriority(
                    KNRoutePriority.KNRoutePriority_Recommand,
                    TEST_AVOID_OPTIONS,
                ) { baselineRouteError, baselineRoutes ->
                    if (baselineRouteError != null || baselineRoutes.isNullOrEmpty()) {
                        runOnUiThread {
                            val code = baselineRouteError?.code?.toString() ?: "NO_ROUTE"
                            statusView.text = "G6 · baseline 경로계산 실패 · " + code
                            voiceView.text = "G6_FUEL_VIA_ROUTE_PROBE\nstatus=ERROR_BASELINE_ROUTE\nerror_code=" + code + "\nguidance_started=false\nexecution=OFF"
                        }
                        return@routeWithPriority
                    }

                    val baseline = baselineRoutes.first()
                    val vias = mutableListOf(stationEntrance)

                    KNSDK.makeTripWithStart(
                        syntheticStart,
                        originalFinal,
                        vias,
                        null,
                    ) { viaTripError, viaTrip ->
                        if (viaTripError != null || viaTrip == null) {
                            runOnUiThread {
                                val code = viaTripError?.code?.toString() ?: "UNKNOWN"
                                statusView.text = "G6 · via KNTrip 생성 실패 · " + code
                                voiceView.text = "G6_FUEL_VIA_ROUTE_PROBE\nstatus=ERROR_VIA_TRIP\nerror_code=" + code + "\nguidance_started=false\nexecution=OFF"
                            }
                            return@makeTripWithStart
                        }

                        val viaGoal = viaTrip.goal
                        val viaList = viaTrip.vias.orEmpty()
                        val via0 = viaList.firstOrNull()
                        val finalDestinationPreserved =
                            viaGoal.pos.x == originalFinal.pos.x &&
                                viaGoal.pos.y == originalFinal.pos.y
                        val viaEntrancePreserved =
                            viaList.size == 1 &&
                                via0 != null &&
                                via0.pos.x == stationEntrance.pos.x &&
                                via0.pos.y == stationEntrance.pos.y &&
                                via0.poiId == stationEntrance.poiId

                        viaTrip.routeWithPriority(
                            KNRoutePriority.KNRoutePriority_Recommand,
                            TEST_AVOID_OPTIONS,
                        ) { viaRouteError, viaRoutes ->
                            runOnUiThread {
                                if (viaRouteError != null || viaRoutes.isNullOrEmpty()) {
                                    val code = viaRouteError?.code?.toString() ?: "NO_ROUTE"
                                    statusView.text = "G6 · via 경로계산 실패 · " + code
                                    voiceView.text = buildString {
                                        append("G6_FUEL_VIA_ROUTE_PROBE")
                                        append("\nmode=BASELINE_VS_VIA")
                                        append("\nstatus=ERROR_VIA_ROUTE")
                                        append("\n").append(evidence.summary)
                                        append("\nbaseline_goal_preserved=").append(baselineGoalPreserved)
                                        append("\nfinal_destination_preserved=").append(finalDestinationPreserved)
                                        append("\nvia_entrance_preserved=").append(viaEntrancePreserved)
                                        append("\nroute_error_code=").append(code)
                                        append("\nguidance_started=false")
                                        append("\nexecution=OFF")
                                    }
                                    return@runOnUiThread
                                }

                                val viaRoute = viaRoutes.first()
                                val deltaDistance = viaRoute.totalDist - baseline.totalDist
                                val deltaDuration = viaRoute.totalTime - baseline.totalTime

                                statusView.text = "G6 · O→S→D 경로계산 성공 · 길안내 미시작"
                                voiceView.text = buildString {
                                    append("G6_FUEL_VIA_ROUTE_PROBE")
                                    append("\nmode=BASELINE_VS_VIA")
                                    append("\nstatus=SUCCESS")
                                    append("\n").append(evidence.summary)
                                    append("\nsynthetic_start_katec=")
                                        .append(G6_SYNTHETIC_START_KATEC_X).append(",").append(G6_SYNTHETIC_START_KATEC_Y)
                                    append("\noriginal_final_katec=")
                                        .append(TEST_GOAL_KATEC_X).append(",").append(TEST_GOAL_KATEC_Y)
                                    append("\nbaseline_goal_preserved=").append(baselineGoalPreserved)
                                    append("\nvia_count=").append(viaList.size)
                                    append("\nvia0_katec=")
                                        .append(via0?.pos?.x ?: "null").append(",").append(via0?.pos?.y ?: "null")
                                    append("\nvia0_poi_id=").append(via0?.poiId ?: "null")
                                    append("\nvia_entrance_preserved=").append(viaEntrancePreserved)
                                    append("\nvia_goal_katec=")
                                        .append(viaGoal.pos.x).append(",").append(viaGoal.pos.y)
                                    append("\nfinal_destination_preserved=").append(finalDestinationPreserved)
                                    append("\nbaseline_distance_m=").append(baseline.totalDist)
                                    append("\nbaseline_duration_s=").append(baseline.totalTime)
                                    append("\nvia_distance_m=").append(viaRoute.totalDist)
                                    append("\nvia_duration_s=").append(viaRoute.totalTime)
                                    append("\ndelta_distance_m=").append(deltaDistance)
                                    append("\ndelta_duration_s=").append(deltaDuration)
                                    append("\nvia_destination_on_left=").append(viaRoute.isDestinationOnLeftSide)
                                    append("\nvia_has_other_side_route=").append(viaRoute.hasTheOtherSideRoute)
                                    append("\nguidance_started=false")
                                    append("\nexecution=OFF")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    private data class G4AroundTargetEvidence(
        val matchCount: Int,
        val goalPoi: KNPOI?,
        val summary: String,
    )

    private fun extractG4AroundTarget(root: Any): G4AroundTargetEvidence {
        fun invokePrefix(target: Any, prefix: String): Any? =
            target.javaClass.methods
                .firstOrNull { it.parameterCount == 0 && it.name.startsWith(prefix) }
                ?.let { method -> runCatching { method.invoke(target) }.getOrNull() }

        fun leaf(value: Any?): String = when (value) {
            null -> "null"
            is String, is Number, is Boolean, is Char, is Enum<*> -> value.toString()
            else -> value.javaClass.simpleName
        }

        val poiList = invokePrefix(root, "getPoiList") as? Iterable<*>
            ?: return G4AroundTargetEvidence(
                0,
                null,
                "around_status=NO_POI_LIST",
            )
        val items = poiList.take(50)
        val matches = items.filter { item ->
            if (item == null) return@filter false
            val name = invokePrefix(item, "getName")?.toString().orEmpty()
            val lot = invokePrefix(item, "getAddr")?.toString().orEmpty()
            val road = invokePrefix(item, "getRnaddr")?.toString().orEmpty()
            val nameCompatible = name == G4_SAMPLE_NAME || name.removePrefix("SK") == G4_SAMPLE_NAME
            nameCompatible && lot == G4_SAMPLE_LOT_ADDRESS && road == G4_SAMPLE_ROAD_ADDRESS
        }
        val match = matches.singleOrNull()
        val poiId = match?.let { invokePrefix(it, "getPoiId") }
        val x = match?.let { invokePrefix(it, "getX") }
        val y = match?.let { invokePrefix(it, "getY") }
        val guideList = match?.let { invokePrefix(it, "getGuideList") as? Iterable<*> }
        val guide = guideList?.firstOrNull()
        val guideName = guide?.let { invokePrefix(it, "getName") }
        val guideX = guide?.let { invokePrefix(it, "getX") }
        val guideY = guide?.let { invokePrefix(it, "getY") }
        val guideRpFlag = guide?.let { invokePrefix(it, "getRpFlag") }
        val goalPoi = match?.javaClass?.methods
            ?.firstOrNull { it.parameterCount == 0 && it.name == "toKNPOI" }
            ?.let { method -> runCatching { method.invoke(match) }.getOrNull() as? KNPOI }

        val summary = buildString {
            append("around_status=")
            append(if (match != null) "EXACT_MATCH" else if (matches.isEmpty()) "NO_EXACT_MATCH" else "AMBIGUOUS_MATCH")
            append("\nmatch_count=").append(matches.size)
            append("\naround_poi_id=").append(leaf(poiId))
            append("\naround_katec=").append(leaf(x)).append(",").append(leaf(y))
            append("\nguide_name=").append(leaf(guideName))
            append("\nguide_katec=").append(leaf(guideX)).append(",").append(leaf(guideY))
            append("\nguide_rp_flag=").append(leaf(guideRpFlag))
            append("\ngoal_katec=").append(leaf(goalPoi?.pos?.x)).append(",").append(leaf(goalPoi?.pos?.y))
            append("\ngoal_poi_id=").append(leaf(goalPoi?.poiId))
            append("\ngoal_rp_flag=").append(leaf(goalPoi?.rpFlag))
        }
        return G4AroundTargetEvidence(matches.size, goalPoi, summary)
    }
    private fun sanitizeKnsdkProbeObject(root: Any): String {
        val seen = java.util.IdentityHashMap<Any, Boolean>()
        val lines = mutableListOf<String>()
        val blockedMethodNames = setOf(
            "getClass",
            "hashCode",
            "toString",
            "clone",
            "finalize",
            "notify",
            "notifyAll",
            "wait",
        )

        fun appendLine(line: String) {
            if (lines.size < 140) {
                lines += line.take(240)
            }
        }

        fun isLeaf(value: Any): Boolean =
            value is String ||
                value is Number ||
                value is Boolean ||
                value is Char ||
                value is Enum<*>

        fun safeLeaf(value: Any): String =
            value.toString()
                .replace("\n", " ")
                .replace("\r", " ")
                .take(180)

        fun isSdkObject(value: Any): Boolean =
            value.javaClass.name.startsWith("com.kakaomobility.knsdk.")

        fun visit(value: Any?, path: String, depth: Int) {
            if (value == null || lines.size >= 140 || depth > 4) return

            if (isLeaf(value)) {
                appendLine(path + "=" + safeLeaf(value))
                return
            }

            if (value is Iterable<*>) {
                val items = value.take(10)
                appendLine(path + ".collection_class=" + value.javaClass.name)
                appendLine(path + ".collection_count=" + items.size)
                items.forEachIndexed { index, item ->
                    visit(item, path + "[" + index + "]", depth + 1)
                }
                return
            }

            if (value is Array<*>) {
                appendLine(path + ".array_count=" + value.size)
                value.take(10).forEachIndexed { index, item ->
                    visit(item, path + "[" + index + "]", depth + 1)
                }
                return
            }

            if (seen.put(value, true) != null) return

            val clazz = value.javaClass
            appendLine(path + ".class=" + clazz.name)

            val fields = (clazz.declaredFields.asSequence() + clazz.fields.asSequence())
                .filterNot { it.isSynthetic }
                .distinctBy { it.name }
                .sortedBy { it.name }
                .take(40)
                .toList()

            appendLine(
                path + ".fields=" +
                    if (fields.isEmpty()) {
                        "NONE"
                    } else {
                        fields.joinToString(",") { it.name + ":" + it.type.simpleName }
                    },
            )

            val methods = (clazz.declaredMethods.asSequence() + clazz.methods.asSequence())
                .filter { it.parameterCount == 0 }
                .filterNot { it.isSynthetic }
                .filterNot { blockedMethodNames.contains(it.name) }
                .distinctBy { it.name + ":" + it.returnType.name }
                .sortedBy { it.name }
                .take(50)
                .toList()

            appendLine(
                path + ".methods=" +
                    if (methods.isEmpty()) {
                        "NONE"
                    } else {
                        methods.joinToString(",") { it.name + "():" + it.returnType.simpleName }
                    },
            )

            if (depth >= 4) return

            for (field in fields.take(30)) {
                val child = runCatching {
                    field.isAccessible = true
                    field.get(value)
                }.getOrNull() ?: continue

                val childPath = path + ".field." + field.name

                if (
                    isLeaf(child) ||
                    child is Iterable<*> ||
                    child is Array<*> ||
                    isSdkObject(child)
                ) {
                    visit(child, childPath, depth + 1)
                }
            }

            for (method in methods.take(30)) {
                val returnType = method.returnType
                val potentiallyUseful =
                    method.name.startsWith("get") ||
                        method.name.startsWith("is") ||
                        Iterable::class.java.isAssignableFrom(returnType) ||
                        returnType.isArray ||
                        returnType.name.startsWith("com.kakaomobility.knsdk.")

                if (!potentiallyUseful) continue

                val child = runCatching {
                    method.isAccessible = true
                    method.invoke(value)
                }.getOrNull() ?: continue

                val childPath = path + ".method." + method.name

                if (
                    isLeaf(child) ||
                    child is Iterable<*> ||
                    child is Array<*> ||
                    isSdkObject(child)
                ) {
                    visit(child, childPath, depth + 1)
                }
            }
        }

        visit(root, "result", 0)

        if (lines.isEmpty()) {
            lines += "structural_probe=NONE"
        }

        return lines.joinToString("\n")
    }
    /** D326-R3 user action authority; no genuine lifecycle/result/turn is created here. */
    private val currentLocationBootstrap = CurrentLocationMapBootstrap()
    private var currentLocationResumed = false
    @Volatile private var currentLocationActionSlot: CurrentLocationAction? = null
    private var currentLocationMapReceipt: CustodyAttachmentRecord? = null
    private var currentLocationPermissionSerial = 20_000
    @Volatile private var currentLocationSearchRevision: Any? = null
    @Volatile private var currentLocationDraftRevision: Any = Any()

    private class CurrentLocationAction(
        val generation: CurrentLocationMapBootstrap.Action,
        val bundle: OriginalAViewOwnerBundle,
        val canvas: WeakReference<FrameLayout>,
        val observation: WeakReference<ActiveGuidanceObservationState>,
        val permissionCode: Int?,
    ) {
        var granted = false
        var ticket: LegacySdkInitCompletionNotifications.Ticket? = null
        var observer: LegacySdkInitCompletionNotifications.Observer? = null
        var target: GenuineLifecycleMapTarget? = null
        var cameraRetry: Any? = null
        var cameraDeadline = 0L
        var cameraExpired = false
    }

    /** Weak original reference only. The native completion port never retains this observer. */
    private class CurrentLocationCompletionObserver(
        activity: MainActivity, private val generation: CurrentLocationMapBootstrap.Action,
    ) : LegacySdkInitCompletionNotifications.Observer {
        private val activity = WeakReference(activity)
        override fun settled(outcome: LegacySdkInitCompletionNotifications.Outcome) {
            val original = activity
            val token = generation
            try {
                val posted = android.os.Handler(Looper.getMainLooper()).post {
                    val host = original.get() ?: return@post
                    try { host.receiveCurrentLocationOutcome(token, outcome) }
                    catch (failure: Throwable) {
                        if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                        host.denyCurrentLocationGeneration(token)
                    }
                }
                if (!posted) original.get()?.denyCurrentLocationGeneration(token)
            } catch (failure: Throwable) {
                if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                original.get()?.denyCurrentLocationGeneration(token)
            }
        }
    }

    private fun denyCurrentLocationGeneration(generation: CurrentLocationMapBootstrap.Action) {
        currentLocationBootstrap.deny(generation)
        val action = currentLocationActionSlot ?: return
        if (action.generation === generation) action.ticket?.cancel()
        // No UI effect, slot clearing or successor mutation; also safe on a failed worker queue.
    }

    private fun loseCurrentLocationAction(preservePermission: Boolean) {
        invalidateMvpNavigation()
        currentLocationResumed = false
        currentLocationMapReceipt = null
        currentLocationSearchRevision = null
        currentLocationDraftRevision = Any()
        val action = currentLocationActionSlot
        currentLocationBootstrap.invalidate(preservePermission)
        if (action != null && !currentLocationBootstrap.matches(action.generation)) {
            action.ticket?.cancel()
            action.observer = null
            if (currentLocationActionSlot === action) currentLocationActionSlot = null
        }
        val expected = currentLocationActionSlot
        if (::guideButton.isInitialized && currentLocationActionSlot === expected) guideButton.isEnabled = false
        if (::searchButton.isInitialized && currentLocationActionSlot === expected) searchButton.isEnabled = false
        if (::waypointButton.isInitialized && currentLocationActionSlot === expected) waypointButton.isEnabled = false
        if (::routeOptionButton.isInitialized && currentLocationActionSlot === expected) routeOptionButton.isEnabled = false
    }

    private fun currentLocationOriginal(action: CurrentLocationAction): Boolean =
        currentLocationActionSlot === action && currentLocationBootstrap.matches(action.generation) &&
            currentLocationResumed && !isDestroyed && !isFinishing &&
            action.observation.get() === activeGuidanceObservation && genuineLifecycleOriginal(action.bundle) &&
            ::canvasHost.isInitialized && action.canvas.get() === canvasHost &&
            custodyHostCurrent(action.bundle.custody, activeGuidanceObservation)

    private fun currentLocationFresh(action: CurrentLocationAction): Boolean {
        if (!currentLocationOriginal(action)) return false
        val permission = hasFineLocationPermission()
        val lineage = action.generation.lineage ?: return false
        return permission && currentLocationOriginal(action) &&
            action.bundle.context.lineageHolder.matchesCurrent(lineage) &&
            oldCustodyRetirementBarrier == null
    }

    private fun prepareCurrentLocationAction(permission: Boolean): CurrentLocationAction? {
        invalidateMvpNavigation()
        val bundle = originalAViewOwnerBundleSlot ?: return null
        if (!currentLocationResumed || !genuineLifecycleOriginal(bundle) || !::canvasHost.isInitialized ||
            !custodyHostCurrent(bundle.custody, activeGuidanceObservation)) return null
        currentLocationActionSlot?.ticket?.cancel()
        currentLocationSearchRevision = null
        currentLocationDraftRevision = Any()
        lastLocation = null // An earlier action's coordinates cannot be grafted to this action.
        val code = if (permission) null else {
            if (currentLocationPermissionSerial >= 65_534) return null
            ++currentLocationPermissionSerial
        }
        val generation = currentLocationBootstrap.begin(!permission)
        return CurrentLocationAction(generation, bundle, WeakReference(canvasHost),
            WeakReference(activeGuidanceObservation), code).also { currentLocationActionSlot = it }
    }

    private fun beginCurrentLocationAction(action: CurrentLocationAction) {
        if (!currentLocationOriginal(action) || action.generation.permissionPending) return
        val observer = CurrentLocationCompletionObserver(this, action.generation)
        action.observer = observer
        // Atomic snapshot/watch precedes canonical ensure, including an already-pending lifecycle init.
        action.ticket = action.bundle.context.lineageHolder.watch(observer)
        if (!currentLocationOriginal(action)) { action.ticket?.cancel(); return }
        initializeDormantOriginalACanonicalSdk(action.bundle.context, action.bundle)
        if (!currentLocationOriginal(action)) return
        val original = WeakReference(this)
        val token = action.generation
        locationController.requestCurrentLocation(
            { location ->
                val host = original.get()
                try { host?.receiveCurrentLocation(token, location) }
                catch (failure: Throwable) {
                    if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                    host?.denyCurrentLocationGeneration(token)
                }
            },
            { message ->
                val host = original.get()
                try { host?.receiveCurrentLocationError(token, message) }
                catch (failure: Throwable) {
                    if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                    host?.denyCurrentLocationGeneration(token)
                }
            },
        )
    }

    private fun resumeCurrentLocationPermission() {
        val action = currentLocationActionSlot ?: return
        if (!action.granted || !action.generation.permissionPending || !currentLocationOriginal(action)) return
        if (!hasFineLocationPermission() || !currentLocationOriginal(action)) return
        if (currentLocationBootstrap.permissionGranted(action.generation)) beginCurrentLocationAction(action)
    }

    private fun receiveCurrentLocationOutcome(generation: CurrentLocationMapBootstrap.Action,
        outcome: LegacySdkInitCompletionNotifications.Outcome) {
        val action = currentLocationActionSlot ?: return
        if (action.generation !== generation || !currentLocationOriginal(action)) return
        if (!currentLocationBootstrap.settled(generation, outcome)) {
            currentLocationMapReceipt = null
            action.target = null
            action.ticket?.cancel()
            updateInteractionState()
            return
        }
        finishCurrentLocationMapBootstrap(action, NativeGroup3MapEffects(),
            { NativeDormantPhysicalViewTransport() })
        if (currentLocationFresh(action)) {
            action.generation.location?.let { recenterMapToCurrentLocation(action, it, NativeCurrentLocationCameraEffects()) }
            if (!currentLocationFresh(action)) return
            if (::statusView.isInitialized && action.target != null) statusView.text =
                if (action.generation.location != null) "KAKAO 지도 준비됨 · DEVICE-LOCAL LOCATION 준비됨" else "KAKAO 지도 준비됨 · 현재 위치 탐색 중"
            if (currentLocationFresh(action)) updateInteractionState()
        }
    }

    /** Shared D293/membership mechanics, independently authorized by the current explicit action. */
    private fun finishCurrentLocationMapBootstrap(action: CurrentLocationAction, effects: Group3MapEffects,
        factory: () -> DormantPhysicalViewTransport): Boolean {
        if (!currentLocationFresh(action)) return false
        val bundle = action.bundle
        val lineage = action.generation.lineage ?: return false
        val canvas = action.canvas.get() ?: return false
        action.target?.let { return currentLocationTargetFresh(action, it) }
        val record = custodyAttachmentRecord
        if (record != null) {
            val raw = record.view.get() ?: return false
            val target = GenuineLifecycleMapTarget(record, raw, canvas, record.token, lineage)
            if (currentLocationMapReceipt !== record && group3ReadinessReceiptSlot?.record !== record) return false
            return presentCurrentLocationMap(action, target, effects, false)
        }
        var outer: LegacySdkInitPresentationCustody.Attempt? = null
        var transferred = false
        try {
            if (pendingCustodyAttachment != null || !group3Empty(bundle, lineage, canvas)) return false
            val attempt = bundle.presentation.begin() ?: return false
            outer = attempt
            fun fresh(): Boolean = currentLocationFresh(action) &&
                bundle.presentation.matches(attempt, bundle.custody, this, activeGuidanceObservation)
            if (!fresh()) return false
            val count = effects.childCount(canvas)
            if (!fresh() || count != 0 || !group3Empty(bundle, lineage, canvas)) return false
            var native: DormantPhysicalViewTransport? = null
            val gated = object : DormantPhysicalViewTransport {
                fun check() { if (!fresh()) throw Group3Lost() }
                override fun construct(activity: MainActivity): KNNaviView {
                    check(); val port = factory(); check(); native = port
                    val raw = port.construct(activity); check(); return raw
                }
                override fun configure(view: KNNaviView) { check(); requireNotNull(native).configure(view); check() }
                override fun remove(canvas: FrameLayout) { check(); requireNotNull(native).remove(canvas); check() }
                override fun add(canvas: FrameLayout, view: KNNaviView, params: FrameLayout.LayoutParams) {
                    check(); requireNotNull(native).add(canvas, view, params); check()
                }
            }
            if (!fresh() || !group3Empty(bundle, lineage, canvas)) return false
            transferred = true
            val result = installDormantPhysicalView(bundle.custody, bundle.presentation, attempt,
                bundle.guard, lineage, bundle.identity, gated)
            if (result == DormantPhysicalViewResult.NOT_ACCEPTED) transferred = false
            if (result != DormantPhysicalViewResult.ATTACHED || !currentLocationFresh(action)) return false
            val attached = custodyAttachmentRecord ?: return false
            val raw = naviView ?: return false
            return presentCurrentLocationMap(action,
                GenuineLifecycleMapTarget(attached, raw, canvas, attached.token, lineage), effects, true)
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            return false
        } finally { if (!transferred) outer?.let { bundle.presentation.retireExact(it) } }
    }

    private fun currentLocationTargetFresh(action: CurrentLocationAction, target: GenuineLifecycleMapTarget): Boolean =
        currentLocationFresh(action) && action.canvas.get() === target.canvas &&
            action.generation.lineage === target.lineage && group3TargetCurrent(action.bundle, target)

    private fun presentCurrentLocationMap(action: CurrentLocationAction, target: GenuineLifecycleMapTarget,
        effects: Group3MapEffects, resume: Boolean): Boolean {
        val bundle = action.bundle
        val attempt = bundle.presentation.begin() ?: return false
        var accepted = false
        var retired = false
        fun fresh(): Boolean = currentLocationTargetFresh(action, target) &&
            bundle.presentation.matches(attempt, bundle.custody, this, activeGuidanceObservation)
        try {
            if (!group3Membership(target, effects, ::fresh)) return false
            if (resume) {
                if (!fresh()) return false
                val component = effects.mapComponent(target.raw)
                if (!fresh() || component == null) return false
                val map = effects.mapView(component)
                if (!fresh() || map == null) return false
                effects.mapResume(map)
                if (!fresh()) return false
            }
            accepted = group3Membership(target, effects, ::fresh)
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
        } finally { retired = bundle.presentation.retireExact(attempt) }
        if (!accepted || !retired || !currentLocationTargetFresh(action, target)) return false
        action.target = target
        currentLocationMapReceipt = target.record
        return currentLocationBootstrap.presented(action.generation)
    }

    private fun receiveCurrentLocation(generation: CurrentLocationMapBootstrap.Action, location: CanonicalLocation) {
        val action = currentLocationActionSlot ?: return
        if (action.generation !== generation || !currentLocationOriginal(action) ||
            !currentLocationBootstrap.location(generation, location)) return
        showLocation(location)
        if (currentLocationFresh(action)) recenterMapToCurrentLocation(action, location, NativeCurrentLocationCameraEffects())
        if (currentLocationOriginal(action)) updateInteractionState()
    }

    private fun receiveCurrentLocationError(generation: CurrentLocationMapBootstrap.Action, message: String) {
        val action = currentLocationActionSlot ?: return
        if (action.generation !== generation || !currentLocationOriginal(action)) return
        // Each setter can reenter and replace the action. Never let the old error continue
        // into the successor's UI; the unrelated unscoped showError callers stay unchanged.
        statusView.text = "위치 확인 필요"
        if (!currentLocationOriginal(action)) return
        locationView.text = message
        if (!currentLocationOriginal(action)) return
        Log.w(TAG, "Location request did not complete")
        if (currentLocationOriginal(action)) updateInteractionState()
    }

    private interface CurrentLocationCameraEffects {
        fun convert(location: CanonicalLocation): Any
        fun component(raw: KNNaviView): Any?
        fun map(component: Any): Any?
        fun ready(map: Any): Boolean
        fun post(retry: Runnable): Boolean
        fun animate(map: Any, target: Any)
    }
    private class NativeCurrentLocationCameraEffects : CurrentLocationCameraEffects {
        override fun convert(location: CanonicalLocation): Any =
            KNMapCameraUpdate.targetTo(WGS84ToKATEC(location.x, location.y).toFloatPoint())
        override fun component(raw: KNNaviView): Any = raw.mapComponent
        override fun map(component: Any): Any = (component as com.kakaomobility.knsdk.ui.component.KNComponentMapView).mapView
        override fun ready(map: Any): Boolean =
            (map as com.kakaomobility.knsdk.map.knmapview.KNMapView).isInitialize()
        override fun post(retry: Runnable): Boolean =
            android.os.Handler(Looper.getMainLooper()).postDelayed(retry, 50L)
        override fun animate(map: Any, target: Any) =
            (map as com.kakaomobility.knsdk.map.knmapview.KNMapView).animateCamera(target as KNMapCameraUpdate, 500L, true)
    }

    /** Waiting is bookkeeping only. The queued task owns no Activity, map or canonical lease. */
    private class CurrentLocationCameraRetry(
        host: MainActivity, action: CurrentLocationAction, private val location: CanonicalLocation,
        private val effects: CurrentLocationCameraEffects, private val token: Any,
    ) : Runnable {
        private val host = WeakReference(host)
        private val action = WeakReference(action)
        override fun run() {
            val original = action.get() ?: return
            if (original.cameraRetry !== token) return
            original.cameraRetry = null
            host.get()?.recenterMapToCurrentLocation(original, location, effects)
        }
    }

    private fun waitForCurrentLocationCamera(action: CurrentLocationAction, location: CanonicalLocation,
        target: GenuineLifecycleMapTarget, effects: CurrentLocationCameraEffects) {
        if (!currentLocationTargetFresh(action, target) || !currentLocationIdle() ||
            action.generation.location !== location || action.cameraRetry != null || action.cameraExpired) return
        val now = android.os.SystemClock.uptimeMillis()
        if (action.cameraDeadline == 0L) action.cameraDeadline = now + 10_000L
        if (now >= action.cameraDeadline) { action.cameraExpired = true; return }
        val token = Any()
        action.cameraRetry = token
        val posted = try { effects.post(CurrentLocationCameraRetry(this, action, location, effects, token)) }
        catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            false
        }
        if (!posted && action.cameraRetry === token) {
            action.cameraRetry = null
            action.cameraExpired = true
        }
    }

    private fun currentLocationIdle(): Boolean = !guidanceActive && group3OldSlotsAbsent()

    private fun recenterMapToCurrentLocation(action: CurrentLocationAction, location: CanonicalLocation,
        effects: CurrentLocationCameraEffects) {
        val target = action.target ?: return
        if (!currentLocationTargetFresh(action, target) || !currentLocationIdle() ||
            action.generation.location !== location || action.generation.cameraConsumed ||
            action.cameraRetry != null || action.cameraExpired) return
        if (action.cameraDeadline != 0L && android.os.SystemClock.uptimeMillis() >= action.cameraDeadline) {
            action.cameraExpired = true; return
        }
        val bundle = action.bundle
        val attempt = bundle.presentation.begin() ?: return
        var waiting = false
        fun fresh(): Boolean = currentLocationTargetFresh(action, target) && currentLocationIdle() &&
            action.generation.location === location && bundle.presentation.matches(attempt, bundle.custody, this, activeGuidanceObservation)
        try {
            if (!group3Membership(target, NativeGroup3MapEffects(), ::fresh)) return
            val converted = effects.convert(location)
            if (!fresh()) return
            val component = effects.component(target.raw)
            if (!fresh() || component == null) return
            val map = effects.map(component)
            if (!fresh() || map == null) return
            if (!group3Membership(target, NativeGroup3MapEffects(), ::fresh)) return
            // KNNaviView binds its renderer asynchronously and then installs an SDK/default
            // camera. Do not spend this action's one movement before that initialization completes.
            val ready = effects.ready(map)
            if (!fresh() || !group3Membership(target, NativeGroup3MapEffects(), ::fresh)) return
            if (!ready) waiting = true
            else {
                if (!currentLocationBootstrap.consumeCamera(action.generation, location) || !fresh()) return
                effects.animate(map, converted)
                if (!fresh()) return
            }
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            Log.w(TAG, "Current-location camera recenter failed", failure)
        } finally { bundle.presentation.retireExact(attempt) }
        if (waiting) waitForCurrentLocationCamera(action, location, target, effects)
    }

    private class CurrentLocationProviderConfiguration {
        fun restKey(): String = BuildConfig.KAKAO_REST_API_KEY.trim()
    }

    /** A display snapshot only; every consumer rechecks its original action at the effect seam. */
    private fun currentLocationControls(): CurrentLocationMapBootstrap.Controls {
        val denied = CurrentLocationMapBootstrap.Controls(false, false, false)
        val action = currentLocationActionSlot ?: return denied
        val target = action.target ?: return denied
        val location = action.generation.location
        val provider = try { CurrentLocationProviderConfiguration().restKey().isNotBlank() }
        catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            return denied
        }
        val physical = try {
            currentLocationTargetFresh(action, target) &&
                group3Membership(target, NativeGroup3MapEffects()) { currentLocationTargetFresh(action, target) }
        } catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            false
        }
        val age = location?.let { System.currentTimeMillis() - it.resolvedAtEpochMillis }
        return currentLocationBootstrap.controls(action.generation,
            physical && currentLocationActionSlot === action && action.generation.location === location,
            age != null && age in 0L..120_000L, currentLocationIdle(), provider)
    }

    private fun ensurePermissionAndLocate() {
        // Resolve the voice permission before creating map/location readiness.
        // The existing permission-pending action survives only this permission
        // turn; ordinary pause/resume still invalidates completed actions.
        val missingPermissions = mutableListOf<String>()
        if (!hasFineLocationPermission()) {
            missingPermissions += Manifest.permission.ACCESS_FINE_LOCATION
            missingPermissions += Manifest.permission.ACCESS_COARSE_LOCATION
        }
        if (!hasMicrophonePermission()) missingPermissions += Manifest.permission.RECORD_AUDIO
        val permission = missingPermissions.isEmpty()
        val action = prepareCurrentLocationAction(permission) ?: return
        statusView.text = "현재 위치 탐색 중 · GPS/Wi-Fi"
        if (!currentLocationOriginal(action)) return
        updateInteractionState()
        if (permission) beginCurrentLocationAction(action)
        else requestPermissions(missingPermissions.toTypedArray(), requireNotNull(action.permissionCode))
    }

    private fun hasFineLocationPermission(): Boolean =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (handsFreePermissionCode == requestCode) {
            handsFreePermissionCode = null
            foregroundVoice?.permissionSettled()
            continueHandsFreeSetup()
            return
        }
        val locationAction = currentLocationActionSlot
        if (locationAction?.permissionCode == requestCode) {
            if (!currentLocationBootstrap.matches(locationAction.generation) ||
                !genuineLifecycleOriginal(locationAction.bundle)) return
            val granted = hasFineLocationPermission()
            if (currentLocationActionSlot !== locationAction || !currentLocationBootstrap.matches(locationAction.generation) ||
                !genuineLifecycleOriginal(locationAction.bundle)) return
            locationAction.granted = granted
            if (locationAction.granted) resumeCurrentLocationPermission()
            else {
                currentLocationBootstrap.invalidate()
                locationAction.ticket?.cancel()
                currentLocationActionSlot = null
                if (::statusView.isInitialized) showError("카카오 내비 지도 사용에는 정확한 위치 권한이 필요합니다.")
            }
            return
        }

        if (requestCode == MICROPHONE_PERMISSION_REQUEST) {
            if (hasMicrophonePermission()) {
                statusView.text = "PHASE3 · 마이크 권한 승인됨"
                startVoiceTest()
            } else {
                statusView.text = "PHASE3 · 마이크 권한 필요"
                voiceView.text = "음성 입력 테스트에는 마이크 권한이 필요합니다."
            }
        }
    }

    private fun showLocation(location: CanonicalLocation) {
        val action = currentLocationActionSlot ?: return
        if (!currentLocationOriginal(action) || action.generation.location !== location) return
        lastLocation = location
        val resolved = Instant.ofEpochMilli(location.resolvedAtEpochMillis).atZone(ZoneId.systemDefault()).format(TIME_FORMAT)
        if (!currentLocationOriginal(action)) return
        locationView.text = "WGS84 · 경도 %.6f · 위도 %.6f\n정확도 %s · %s".format(location.x, location.y,
            location.horizontalAccuracyMeters?.let { "±%.0f m".format(it) } ?: "미상", resolved)
        if (!currentLocationOriginal(action)) return
        statusView.text = if (action.target != null && currentLocationFresh(action))
            "KAKAO 지도 준비됨 · DEVICE-LOCAL LOCATION 준비됨" else "DEVICE-LOCAL LOCATION 준비됨"
    }

    private fun updateInteractionState() {
        val original = currentLocationActionSlot
        fun same(): Boolean = currentLocationActionSlot === original
        if (::guideButton.isInitialized && same()) guideButton.isEnabled =
            mvpVoiceLaunchSlot?.let { mvpCancellationFresh(it) } == true
        val search = currentLocationControls().search
        if (!same()) return
        if (::searchButton.isInitialized) searchButton.isEnabled = search
        val waypoint = currentLocationControls().waypoint
        if (!same()) return
        if (::waypointButton.isInitialized) waypointButton.isEnabled = waypoint
        val options = currentLocationControls().options
        if (!same()) return
        if (::routeOptionButton.isInitialized) routeOptionButton.isEnabled = options
        if (!same()) return
        if (::voiceButton.isInitialized) voiceButton.isEnabled = !navigationVoiceActive
        if (!same()) return
        if (::searchInput.isInitialized) searchInput.isEnabled = !guidanceActive
        refreshHandsFreeProduct()
    }

    private fun initializeTextToSpeech() {
        textToSpeech = TextToSpeech(this) { status ->
            if (status != TextToSpeech.SUCCESS) {
                ttsReady = false
                Log.w(TAG, "TextToSpeech initialization failed status=" + status)
                return@TextToSpeech
            }

            val languageResult = textToSpeech?.setLanguage(Locale.KOREAN)
            ttsReady =
                languageResult != TextToSpeech.LANG_MISSING_DATA &&
                    languageResult != TextToSpeech.LANG_NOT_SUPPORTED

            textToSpeech?.setOnUtteranceProgressListener(
                object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        if (utteranceId == null || utteranceId != currentVoiceUtteranceId) return

                        val now = System.nanoTime()
                        val resultAt = sttResultAtNanos
                        val speechEnd = speechEndedAtNanos
                        val ttsAfterSttMs = resultAt?.let { nanosToMillis(now - it) }
                        val endToAudioMs = speechEnd?.let { nanosToMillis(now - it) }

                        runOnUiThread {
                            val metrics = buildString {
                                append("PHASE3 · TTS audible start")
                                ttsAfterSttMs?.let { append(" · STT→TTS ").append(it).append(" ms") }
                                endToAudioMs?.let { append(" · 발화끝→음성 ").append(it).append(" ms") }
                            }
                            statusView.text = metrics
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId?.startsWith("asra-hands-free-") == true) {
                            runOnUiThread { finishHandsFreePrompt(utteranceId) }
                            return
                        }
                        if (utteranceId == currentVoiceUtteranceId) {
                            abandonAsraTtsAudioFocus()
                            runOnUiThread {
                                statusView.text = "PHASE3 · TTS 완료 · audio focus 반환"
                            }
                        }
                    }

                    @Deprecated("Deprecated in TextToSpeech")
                    override fun onError(utteranceId: String?) {
                        if (utteranceId?.startsWith("asra-hands-free-") == true) {
                            runOnUiThread { finishHandsFreePrompt(utteranceId) }
                            return
                        }
                        if (utteranceId == currentVoiceUtteranceId) {
                            abandonAsraTtsAudioFocus()
                            runOnUiThread {
                                statusView.text = "PHASE3 · TTS 재생 오류 · audio focus 반환"
                            }
                        }
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        if (utteranceId?.startsWith("asra-hands-free-") == true)
                            runOnUiThread { finishHandsFreePrompt(utteranceId) }
                    }
                },
            )

            Log.i(TAG, "TextToSpeech ready=" + ttsReady)
        }
    }

    private fun hasMicrophonePermission(): Boolean =
        checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    private fun ensureMicrophoneAndStartVoiceTest() {
        if (foregroundVoice?.generation != null) { startHandsFreeManualCommand(); return }
        if (navigationVoiceActive) {
            statusView.text = "PHASE3 · 내비 음성 안내 중 · 잠시 후 다시 말해주세요"
            return
        }

        if (textToSpeech?.isSpeaking == true) {
            textToSpeech?.stop()
            abandonAsraTtsAudioFocus()
            currentVoiceUtteranceId = null
            voiceView.text = "ASRA TTS: 사용자 새 발화로 중단됨"
            Log.i(TAG, "ASRA TTS stopped for user barge-in")
        }

        if (!hasMicrophonePermission()) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                MICROPHONE_PERMISSION_REQUEST,
            )
            return
        }

        startVoiceTest()
    }

    private fun startVoiceTest() {
        if (foregroundVoice?.generation != null) { startHandsFreeManualCommand(); return }
        if (navigationVoiceActive) {
            statusView.text = "PHASE3 · 내비 음성 안내 중 · 잠시 후 다시 말해주세요"
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            statusView.text = "PHASE3 · 음성 인식 서비스 사용 불가"
            voiceView.text = "이 기기에서 Android SpeechRecognizer를 사용할 수 없습니다."
            return
        }

        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
                setRecognitionListener(createRecognitionListener())
            }
        }

        val confirmationMode =
            pendingVoiceAction != null && pendingVoiceCandidates.isNotEmpty()

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(
                RecognizerIntent.EXTRA_MAX_RESULTS,
                if (confirmationMode) 5 else 3,
            )

            if (confirmationMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                putStringArrayListExtra(
                    RecognizerIntent.EXTRA_BIASING_STRINGS,
                    arrayListOf(
                        "안내해줘",
                        "네",
                        "예",
                        "응",
                        "진행해",
                        "시작해",
                        "아니요",
                        "아니",
                        "취소해",
                    ),
                )
            }
        }

        voiceTestStartedAtNanos = System.nanoTime()
        voiceReadyAtNanos = null
        speechEndedAtNanos = null
        sttResultAtNanos = null
        currentVoiceUtteranceId = null

        voiceButton.isEnabled = false
        voiceView.text = "음성: 듣는 중..."
        statusView.text = "PHASE3 · 마이크 입력 대기"
        speechRecognizer?.startListening(intent)
    }

    private fun createRecognitionListener(): RecognitionListener =
        object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                voiceReadyAtNanos = System.nanoTime()
                val readyMs = voiceTestStartedAtNanos?.let { nanosToMillis(voiceReadyAtNanos!! - it) }
                statusView.text = if (readyMs != null) {
                    "PHASE3 · 말씀하세요 · 준비 " + readyMs + " ms"
                } else {
                    "PHASE3 · 말씀하세요"
                }
            }

            override fun onBeginningOfSpeech() {
                voiceView.text = "음성: 인식 중..."
            }

            override fun onRmsChanged(rmsdB: Float) = Unit

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                speechEndedAtNanos = System.nanoTime()
                statusView.text = "PHASE3 · 음성 처리 중"
            }

            override fun onError(error: Int) {
                voiceButton.isEnabled = !navigationVoiceActive

                if (voiceCancelledForNavigation) {
                    voiceCancelledForNavigation = false
                    voiceView.text = "음성 입력: 내비 안내 우선으로 중단됨"
                    statusView.text = "PHASE3 · 내비 음성 우선"
                    Log.i(TAG, "SpeechRecognizer cancelled for navigation voice")
                    return
                }

                val hasPendingConfirmation =
                    pendingVoiceAction != null && pendingVoiceCandidates.isNotEmpty()

                if (hasPendingConfirmation) {
                    voiceView.text = buildString {
                        append("확인 음성 인식 오류 · ").append(speechErrorLabel(error))
                        append("\npending_confirmation=PRESERVED")
                        append("\nretry=ALLOWED")
                    }
                    statusView.text = "PHASE5 · 확인 음성 인식 실패 · 다시 시도 가능"
                } else {
                    voiceView.text = "음성 인식 오류 · " + speechErrorLabel(error)
                    statusView.text = "PHASE3 · 음성 입력 실패"
                }
                Log.w(TAG, "SpeechRecognizer error=" + error)
            }

            override fun onResults(results: Bundle?) {
                voiceButton.isEnabled = true
                val hypotheses = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    .orEmpty()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()

                val recognized = hypotheses.firstOrNull().orEmpty()

                if (recognized.isEmpty()) {
                    voiceView.text = "음성: 인식 결과 없음"
                    statusView.text = if (
                        pendingVoiceAction != null && pendingVoiceCandidates.isNotEmpty()
                    ) {
                        "PHASE5 · 확인 음성 결과 없음 · 다시 시도 가능"
                    } else {
                        "PHASE3 · 음성 입력 결과 없음"
                    }
                    return
                }

                sttResultAtNanos = System.nanoTime()
                val sttLatencyMs = speechEndedAtNanos?.let { nanosToMillis(sttResultAtNanos!! - it) }
                voiceView.text = buildString {
                    append("인식: ").append(recognized)
                    sttLatencyMs?.let { append("\n발화끝→STT ").append(it).append(" ms") }
                }

                val pendingAction = pendingVoiceAction
                val hasPendingCandidate =
                    pendingAction != null && pendingVoiceCandidates.isNotEmpty()

                if (hasPendingCandidate) {
                    val matchedHypotheses = hypotheses.mapNotNull { hypothesis ->
                        val decision = LocalVoiceConfirmationParser.parse(hypothesis)
                        if (decision == VoiceConfirmationDecision.UNKNOWN) {
                            null
                        } else {
                            hypothesis to decision
                        }
                    }
                    val distinctDecisions = matchedHypotheses
                        .map { it.second }
                        .toSet()

                    if (distinctDecisions.size == 1 && matchedHypotheses.isNotEmpty()) {
                        val matched = matchedHypotheses.first()
                        if (matched.first != recognized) {
                            voiceView.text = voiceView.text.toString() +
                                "\nconfirmation_hypothesis=" + matched.first
                        }
                        handlePhase4Confirmation(matched.second, matched.first)
                        return
                    }

                    if (distinctDecisions.size > 1) {
                        val phaseLabel =
                            if (pendingAction?.type == VoiceActionType.RESOLVE_SCENARIO) {
                                "PHASE5"
                            } else {
                                "PHASE4"
                            }
                        statusView.text = phaseLabel + " · 확인 후보 충돌 · 다시 말해주세요"
                        voiceView.text = voiceView.text.toString() +
                            "\nconfirmation=CONFLICT\nexecution=BLOCKED_CONFIRMATION"
                        speakVoiceTestAcknowledgement("네 또는 아니요를 다시 말씀해 주세요")
                        return
                    }
                }

                if (hasPendingCandidate) {
                    val phaseLabel =
                        if (pendingAction?.type == VoiceActionType.RESOLVE_SCENARIO) "PHASE5" else "PHASE4"
                    statusView.text = phaseLabel + " · 확인 응답 필요"
                    voiceView.text = voiceView.text.toString() +
                        "\nconfirmation=UNKNOWN\nexecution=BLOCKED_CONFIRMATION"
                    speakVoiceTestAcknowledgement(
                        "안내하려면 안내해줘, 취소하려면 아니요라고 말씀해 주세요",
                    )
                    return
                }

                interpretPhase4Transcript(recognized)
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (partial.isNotEmpty()) {
                    voiceView.text = "인식 중: " + partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        }

    private fun interpretPhase4Transcript(transcript: String) {
        val productFlow = foregroundVoice
        val productTurn = productFlow?.turn
        invalidateMvpVoiceRequest()
        if (!modelInterpreterClient.isConfigured()) {
            val local = LocalVoiceActionParser.parse(transcript)
            if (local != null) {
                handlePhase4ActionPreview(
                    local.copy(
                        interpreterSource = "LOCAL_FALLBACK_NOT_CONFIGURED",
                    ),
                )
            } else {
                statusView.text = "PHASE4 · Model Interpreter 미설정 · 로컬 fallback도 실패"
                voiceView.text = buildString {
                    append("인식: ").append(transcript)
                    append("\ninterpreter_source=LOCAL_FALLBACK_NOT_CONFIGURED")
                    append("\nexecution=BLOCKED_MODEL_NOT_CONFIGURED")
                }
                speakVoiceTestAcknowledgement("명령을 이해하지 못했습니다")
            }
            return
        }

        voiceButton.isEnabled = false
        statusView.text = "PHASE4 · Model Interpreter 해석 중"
        voiceView.text = buildString {
            append("인식: ").append(transcript)
            append("\ninterpreter_source=MODEL_BACKEND")
            append("\ninterpretation=PENDING")
            append("\nexecution=BLOCKED_MODEL_PENDING")
        }

        Thread {
            if (productTurn != null && productFlow?.current(productTurn) != true) return@Thread
            val result = modelInterpreterClient.interpret(transcript)

            runOnUiThread {
                if (productTurn != null && productFlow?.current(productTurn) != true) return@runOnUiThread
                voiceButton.isEnabled = !navigationVoiceActive

                result.onSuccess { interpretation ->
                    when (interpretation.actionType) {
                        "NAVIGATE_TO" -> {
                            val destination = interpretation.destinationQuery
                            if (destination.isNullOrBlank()) {
                                pendingVoiceAction = null
                                pendingVoiceCandidates = emptyList()
                                statusView.text = "ASRA · Model Interpreter 목적지 누락 · 차단"
                                voiceView.text = "execution=BLOCKED_MODEL_INVALID"
                            } else {
                                handlePhase4ActionPreview(
                                    VoiceAction(
                                        schemaVersion = interpretation.schemaVersion,
                                        type = VoiceActionType.NAVIGATE_TO,
                                        destinationQuery = destination,
                                        localityHint = interpretation.localityHint,
                                        rawTranscript = transcript,
                                        interpreterSource = "MODEL_BACKEND",
                                        interpreterModel = interpretation.modelUsed,
                                        interpreterEscalated = interpretation.escalated,
                                        interpreterTotalTokens = interpretation.totalTokens,
                                    ),
                                )
                            }
                        }

                        "RESOLVE_SCENARIO" -> {
                            val scenario = interpretation.scenarioPlan
                            if (scenario == null) {
                                pendingVoiceAction = null
                                pendingVoiceCandidates = emptyList()
                                statusView.text = "PHASE5 · Scenario plan 누락 · 실행 차단"
                                voiceView.text = "execution=BLOCKED_SCENARIO_INVALID"
                            } else {
                                handlePhase4ActionPreview(
                                    VoiceAction(
                                        schemaVersion = interpretation.schemaVersion,
                                        type = VoiceActionType.RESOLVE_SCENARIO,
                                        destinationQuery = scenario.placeQuery ?: scenario.need,
                                        scenarioPlan = scenario,
                                        rawTranscript = transcript,
                                        interpreterSource = "MODEL_BACKEND",
                                        interpreterModel = interpretation.modelUsed,
                                        interpreterEscalated = interpretation.escalated,
                                        interpreterTotalTokens = interpretation.totalTokens,
                                    ),
                                )
                            }
                        }

                        else -> {
                            pendingVoiceAction = null
                            pendingVoiceCandidates = emptyList()
                            statusView.text = "ASRA · Model Interpreter 실행 불가 · 차단"
                            voiceView.text = buildString {
                                append("인식: ").append(transcript)
                                append("\ninterpreter_source=MODEL_BACKEND")
                                append("\nmodel=").append(interpretation.modelUsed)
                                append("\naction_type=").append(interpretation.actionType)
                                append("\nreason_code=").append(interpretation.reasonCode)
                                append("\nexecution=BLOCKED_MODEL_UNSUPPORTED")
                            }
                            speakVoiceTestAcknowledgement("명령을 더 구체적으로 말씀해 주세요")
                        }
                    }
                }.onFailure { error ->
                    Log.w(TAG, "Model Interpreter failed; using deterministic fallback", error)

                    val local = LocalVoiceActionParser.parse(transcript)
                    if (local != null) {
                        handlePhase4ActionPreview(
                            local.copy(
                                interpreterSource = "LOCAL_FALLBACK_MODEL_ERROR",
                            ),
                        )
                    } else {
                        pendingVoiceAction = null
                        pendingVoiceCandidates = emptyList()
                        statusView.text = "PHASE4 · Model Interpreter 실패 · 실행 차단"
                        voiceView.text = buildString {
                            append("인식: ").append(transcript)
                            append("\ninterpreter_source=MODEL_ERROR")
                            append("\nexecution=BLOCKED_MODEL_ERROR")
                        }
                        speakVoiceTestAcknowledgement("명령 해석에 실패했습니다")
                    }
                }
                if (productTurn != null && productFlow != null && productFlow.current(productTurn) &&
                    productFlow.state == ForegroundVoiceController.State.INTERPRETING &&
                    mvpVoiceRequestSlot == null && mvpVoiceLaunchSlot == null && productFlow.audio == null) {
                    speakHandsFreePrompt("목적지를 다시 말씀해 주세요.", ForegroundVoiceController.Mode.WAKE)
                }
            }
        }.start()
    }

    private fun handlePhase4ActionPreview(action: VoiceAction) {
        invalidateMvpVoiceRequest()
        hideFuelInputHarness(resetSession = true)
        val validation = VoiceActionValidator.validate(action)

        if (!validation.valid) {
            pendingVoiceAction = null
            pendingVoiceCandidates = emptyList()
            statusView.text = "PHASE4 · Action Schema REJECTED"
            voiceView.text = buildString {
                append("인식: ").append(action.rawTranscript)
                append("\nAction: ").append(action.type.name)
                append("\nDestination: ").append(action.destinationQuery)
                append("\nValidation: REJECTED")
                validation.reason?.let { append("\nReason: ").append(it) }
            }
            speakVoiceTestAcknowledgement("목적지를 다시 말씀해 주세요")
            return
        }

        pendingVoiceAction = action
        pendingVoiceCandidates = emptyList()

        voiceView.text = buildString {
            append("인식: ").append(action.rawTranscript)
            append("\nActionSchema v").append(action.schemaVersion)
            append("\ntype=").append(action.type.name)
            append("\ndestination_query=").append(action.destinationQuery)
            action.localityHint?.let { append("\nlocality_hint=").append(it) }
            action.scenarioPlan?.let { scenario ->
                append("\nscenario_goal=").append(scenario.goal)
                append("\nscenario_need=").append(scenario.need)
                append("\nscenario_query=").append(scenario.placeQuery ?: "null")
                append("\naccess_policy=").append(scenario.accessPolicy.name)
                append("\nopen_now_required=").append(scenario.openNowRequired)
                append("\nevidence_required=").append(formatEvidenceSet(scenario.evidenceRequired))
                append("\nranking=").append(scenario.ranking.joinToString(",") { it.name })
            }
            append("\ninterpreter_source=").append(action.interpreterSource)
            action.interpreterModel?.let { append("\nmodel=").append(it) }
            if (action.interpreterEscalated) append("\nescalated=true")
            action.interpreterTotalTokens?.let { append("\nmodel_tokens=").append(it) }
            append("\nvalidation=VALID")
            append("\nsearch=PENDING")
            append("\nexecution=BLOCKED_M2")
        }

        when (action.type) {
            VoiceActionType.NAVIGATE_TO -> resolvePhase4NavigateToCandidates(action)
            VoiceActionType.RESOLVE_SCENARIO -> resolveGenericScenario(action)
        }
    }

    /** Immutable original snapshot for one voice request; no permanent ready authority. */
    private class MvpReadyContext(
        val action: CurrentLocationAction, val generation: CurrentLocationMapBootstrap.Action,
        val target: GenuineLifecycleMapTarget, val location: CanonicalLocation,
        val holder: LegacySdkLineageHolder, val lineage: LegacySdkLineageHolder.Lineage,
        val draft: Any,
    )
    private class MvpVoiceRequest(val context: MvpReadyContext, val action: VoiceAction, val restKey: String) {
        val session = MvpVoiceNavigationSession<MvpReadyContext, VoiceAction, PlaceCandidate>(context, action)
        val dispatch = context.holder.prepareDispatch(context.lineage)
    }
    private class MvpVoiceLaunch(val request: MvpVoiceRequest, val candidate: PlaceCandidate) {
        var observationGeneration: Long? = null // Existing launch bookkeeping, not readiness.
        var tripReference: Any? = null
    }
    @Volatile private var mvpVoiceRequestSlot: MvpVoiceRequest? = null
    @Volatile private var mvpVoiceLaunchSlot: MvpVoiceLaunch? = null

    private fun invalidateMvpVoiceRequest() {
        val request = mvpVoiceRequestSlot
        mvpVoiceRequestSlot = null
        if (request != null && mvpVoiceLaunchSlot?.request !== request) request.session.invalidate()
    }
    private fun retireMvpVoiceLaunch(launch: MvpVoiceLaunch) {
        if (mvpVoiceLaunchSlot !== launch) return
        mvpVoiceLaunchSlot = null
        launch.request.session.invalidate()
        if (mvpVoiceRequestSlot === launch.request) mvpVoiceRequestSlot = null
        launch.observationGeneration?.let { activeGuidanceObservation.failPendingLaunch(it, "MVP_LAUNCH_RETIRED") }
    }
    private fun invalidateMvpNavigation() {
        invalidateMvpVoiceRequest()
        val launch = mvpVoiceLaunchSlot
        mvpVoiceLaunchSlot = null
        launch?.request?.session?.invalidate()
        launch?.observationGeneration?.let { activeGuidanceObservation.failPendingLaunch(it, "MVP_ORIGINAL_LOST") }
    }

    private fun mvpReadyFresh(context: MvpReadyContext, idle: Boolean = false): Boolean {
        fun original(): Boolean = currentLocationTargetFresh(context.action, context.target) &&
            context.action.target === context.target && context.action.generation === context.generation &&
            context.generation.location === context.location && context.generation.lineage === context.lineage &&
            context.action.bundle.context.lineageHolder === context.holder &&
            currentLocationDraftRevision === context.draft && (!idle || currentLocationIdle())
        if (!original() || !context.generation.mapPresented || !context.location.x.isFinite() ||
            !context.location.y.isFinite() || context.location.x !in -180.0..180.0 ||
            context.location.y !in -90.0..90.0) return false
        val age = System.currentTimeMillis() - context.location.resolvedAtEpochMillis
        if (age !in 0L..120_000L) return false
        return try { group3Membership(context.target, NativeGroup3MapEffects(), ::original) && original() }
        catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            false
        }
    }
    private fun captureMvpReadyContext(): MvpReadyContext? {
        if (mvpVoiceLaunchSlot != null || !currentLocationIdle()) return null
        val action = currentLocationActionSlot ?: return null
        val target = action.target ?: return null
        val location = action.generation.location ?: return null
        val lineage = action.generation.lineage ?: return null
        val context = MvpReadyContext(action, action.generation, target, location,
            action.bundle.context.lineageHolder, lineage, currentLocationDraftRevision)
        return context.takeIf { mvpReadyFresh(it, idle = true) }
    }
    private fun mvpVoiceRequestFresh(request: MvpVoiceRequest): Boolean =
        mvpVoiceRequestSlot === request && pendingVoiceAction === request.action &&
            request.session.current() && mvpVoiceLaunchSlot == null && mvpReadyFresh(request.context, idle = true) &&
            mvpVoiceRequestSlot === request && pendingVoiceAction === request.action

    private fun mvpVoiceLaunchFresh(launch: MvpVoiceLaunch): Boolean =
        mvpVoiceLaunchSlot === launch && launch.request.session.current() && mvpReadyFresh(launch.request.context) &&
            mvpVoiceLaunchSlot === launch

    private fun mvpCancellationFresh(launch: MvpVoiceLaunch): Boolean {
        val context = launch.request.context
        val generation = launch.observationGeneration ?: return false
        val trip = launch.tripReference ?: return false
        fun original() = mvpVoiceLaunchSlot === launch && launch.request.session.current() &&
            guidanceActive && currentLocationTargetFresh(context.action, context.target) &&
            context.action.target === context.target &&
            activeGuidanceObservation.matchesCurrentBoundLaunch(generation, trip)
        return try { original() && group3Membership(context.target, NativeGroup3MapEffects(), ::original) && original() }
        catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            false
        }
    }

    /** Called on the worker: immutable captures and synchronized/volatile identities only. */
    private fun mvpVoiceWorkerFresh(request: MvpVoiceRequest): Boolean =
        mvpVoiceRequestSlot === request && request.session.current() &&
            currentLocationBootstrap.matches(request.context.generation) &&
            request.context.holder.matchesCurrent(request.context.lineage)

    private class NativeMvpVoiceGuidanceTransport {
        fun launch(host: MainActivity, launch: MvpVoiceLaunch) {
            host.startGuidanceToCandidate(launch.candidate, launch)
        }
    }
    private fun confirmMvpVoiceNavigation(action: VoiceAction, proposed: PlaceCandidate, raw: String) {
        val request = mvpVoiceRequestSlot
        if (request == null || request.action !== action || pendingVoiceCandidates.firstOrNull() !== proposed ||
            !mvpVoiceRequestFresh(request) || !request.session.confirm(action, proposed) ||
            !mvpVoiceRequestFresh(request)) {
            invalidateMvpVoiceRequest()
            pendingVoiceAction = null
            pendingVoiceCandidates = emptyList()
            statusView.text = "현재 위치 확인 후 목적지를 다시 말씀해 주세요"
            voiceView.text = "confirmation=STALE\nexecution=BLOCKED"
            return
        }
        val launch = MvpVoiceLaunch(request, proposed)
        mvpVoiceLaunchSlot = launch // Blocks a second pending launch before any effect.
        fun fresh() = mvpVoiceLaunchFresh(launch)
        if (!fresh()) return
        pendingVoiceAction = null
        pendingVoiceCandidates = emptyList()
        statusView.text = proposed.name + " 길안내 준비 중"
        if (!fresh()) return
        voiceView.text = "목적지: ${proposed.name}\n확인: $raw\nconfirmation=ACCEPTED"
        if (!fresh()) return
        searchResults.removeAllViews()
        if (!fresh()) return
        // Do not let ASRA TTS overlap the subsequent navigation voice.
        textToSpeech?.stop()
        if (!fresh()) return
        abandonAsraTtsAudioFocus()
        if (!fresh()) return
        val transport = NativeMvpVoiceGuidanceTransport()
        if (!fresh()) return
        try { transport.launch(this, launch) }
        catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            if (mvpVoiceLaunchSlot === launch) {
                invalidateMvpNavigation()
                statusView.text = "길안내 준비 실패 · 현재 위치를 다시 확인해 주세요"
            }
        }
    }

    private fun resolvePhase4NavigateToCandidates(action: VoiceAction) {
        val context = captureMvpReadyContext()

        if (context == null) {
            statusView.text = "PHASE4 · 후보 검색 불가 · 위치/지도 준비 필요"
            voiceView.text = voiceView.text.toString() +
                "\nsearch=BLOCKED_NOT_READY\nconfirmation=REQUIRED\nexecution=BLOCKED_M2"
            speakVoiceTestAcknowledgement("현재 위치와 지도를 먼저 준비해 주세요")
            return
        }

        val restKey = CurrentLocationProviderConfiguration().restKey()
        if (restKey.isEmpty()) {
            statusView.text = "PHASE4 · 후보 검색 불가 · Local REST 키 필요"
            voiceView.text = voiceView.text.toString() +
                "\nsearch=BLOCKED_NO_KEY\nconfirmation=REQUIRED\nexecution=BLOCKED_M2"
            return
        }

        val request = MvpVoiceRequest(context, action, restKey)
        mvpVoiceRequestSlot = request
        if (!mvpVoiceRequestFresh(request)) return
        searchResults.removeAllViews()
        if (!mvpVoiceRequestFresh(request)) return
        statusView.text = "PHASE4 · " + action.destinationQuery + " 후보 검색 중"

        val transport = NativeCurrentLocationSearchTransport()
        if (!mvpVoiceRequestFresh(request)) return
        Thread {
            val result = runCatching {
                if (!mvpVoiceWorkerFresh(request)) return@Thread
                var resolved: List<PlaceCandidate>? = null
                request.dispatch.execute {
                    resolved = request.session.search {
                        transport.search(action.destinationQuery, context.location, request.restKey)
                    }
                } ?: return@Thread
                resolved ?: return@Thread
            }

            runOnUiThread {
                if (!mvpVoiceRequestFresh(request)) return@runOnUiThread
                result.onSuccess { candidates ->
                    val safeCandidates = rankPhase4VoiceCandidates(
                        candidates = candidates,
                        localityHint = action.localityHint,
                    ).take(MAX_SEARCH_RESULTS)
                    if (!mvpVoiceRequestFresh(request)) return@onSuccess
                    pendingVoiceCandidates = safeCandidates

                    if (safeCandidates.isEmpty()) {
                        statusView.text = "PHASE4 · 후보 없음 · 실행 차단"
                        if (!mvpVoiceRequestFresh(request)) return@onSuccess
                        voiceView.text = buildString {
                            append("ActionSchema v").append(action.schemaVersion)
                            append("\ntype=").append(action.type.name)
                            append("\ndestination_query=").append(action.destinationQuery)
                            action.localityHint?.let { append("\nlocality_hint=").append(it) }
                            append("\nvalidation=VALID")
                            append("\nsearch=NO_CANDIDATE")
                            append("\nconfirmation=REQUIRED")
                            append("\nexecution=BLOCKED_M2")
                        }
                        if (!mvpVoiceRequestFresh(request)) return@onSuccess
                        speakVoiceTestAcknowledgement(
                            action.destinationQuery + "에 맞는 목적지를 찾지 못했습니다",
                        )
                        return@onSuccess
                    }

                    val proposed = safeCandidates.first()
                    if (!mvpVoiceRequestFresh(request) || !request.session.propose(proposed)) return@onSuccess
                    renderPhase4CandidatePreview(safeCandidates) { mvpVoiceRequestFresh(request) }
                    if (!mvpVoiceRequestFresh(request)) return@onSuccess
                    statusView.text = "목적지 확인 · 네 또는 취소라고 말씀해 주세요"
                    if (!mvpVoiceRequestFresh(request)) return@onSuccess
                    voiceView.text = buildString {
                        append("ActionSchema v").append(action.schemaVersion)
                        append("\ntype=").append(action.type.name)
                        append("\ndestination_query=").append(action.destinationQuery)
                        action.localityHint?.let { append("\nlocality_hint=").append(it) }
                        append("\nvalidation=VALID")
                        append("\nsearch=RESOLVED")
                        append("\ncandidate_count=").append(safeCandidates.size)
                        append("\nproposed_candidate=").append(proposed.name)
                        append("\nconfirmation=REQUIRED")
                        append("\nexecution=BLOCKED_M2")
                    }

                    if (!mvpVoiceRequestFresh(request)) return@onSuccess
                    if (foregroundVoice?.generation != null && foregroundVoice?.turn != null) {
                        handsFreeCandidate = request
                        speakHandsFreePrompt(proposed.name + "으로 안내할까요?", ForegroundVoiceController.Mode.CONFIRMATION)
                        return@onSuccess
                    }
                    speakVoiceTestAcknowledgement(
                        "첫 번째 후보 " + proposed.name +
                            "으로 안내할까요? 음성 버튼을 누르고 네 또는 취소라고 말씀해 주세요.",
                    )
                }.onFailure { error ->
                    if (!mvpVoiceRequestFresh(request)) return@onFailure
                    pendingVoiceCandidates = emptyList()
                    statusView.text = "PHASE4 · 후보 검색 실패 · 실행 차단"
                    if (!mvpVoiceRequestFresh(request)) return@onFailure
                    voiceView.text = buildString {
                        append("ActionSchema v").append(action.schemaVersion)
                        append("\ntype=").append(action.type.name)
                        append("\ndestination_query=").append(action.destinationQuery)
                        action.localityHint?.let { append("\nlocality_hint=").append(it) }
                        append("\nvalidation=VALID")
                        append("\nsearch=ERROR")
                        append("\nconfirmation=REQUIRED")
                        append("\nexecution=BLOCKED_M2")
                    }
                    Log.w(TAG, "Phase4 voice candidate search failed", error)
                    foregroundVoice?.takeIf { it.generation != null }?.idle()
                    refreshHandsFreeProduct()
                }
            }
        }.start()
    }

    private fun resolveGenericScenario(action: VoiceAction) {
        val scenario = action.scenarioPlan
        if (scenario == null) {
            pendingVoiceAction = null
            pendingVoiceCandidates = emptyList()
            statusView.text = "PHASE5 · Scenario plan 없음 · 실행 차단"
            voiceView.text = voiceView.text.toString() +
                "\nscenario_router=BLOCKED_INVALID_PLAN" +
                "\nexecution=BLOCKED_SCENARIO_INVALID"
            return
        }

        val executionPlan = ScenarioExecutionPlanner.plan(scenario)

        voiceView.text = voiceView.text.toString() +
            "\nscenario_adapter=" + (executionPlan.adapter?.name ?: "NONE") +
            "\nmodel_evidence_required=" + formatEvidenceSet(scenario.evidenceRequired) +
            "\nevidence_required=" + formatEvidenceSet(executionPlan.requiredEvidence)

        when (executionPlan.adapter) {
            ScenarioAdapter.PUBLIC_RESTROOM ->
                resolvePhase5ToiletScenario(action)

            ScenarioAdapter.FUEL ->
                resolvePhase5FuelInputScenario(
                    action = action,
                    requiredEvidence = executionPlan.requiredEvidence,
                )

            ScenarioAdapter.GENERIC_PLACE_SEARCH ->
                resolvePhase5GenericPlaceScenario(action)

            null -> {
                pendingVoiceAction = null
                pendingVoiceCandidates = emptyList()
                statusView.text = "PHASE5 · 필요한 Tool/Evidence 미지원 · 실행 차단"
                voiceView.text = voiceView.text.toString() +
                    "\nconfirmation=NOT_ALLOWED" +
                    "\nexecution=BLOCKED_SCENARIO_TOOL_GAP"
                speakVoiceTestAcknowledgement(
                    "요청은 이해했지만 필요한 현실 확인 도구가 아직 연결되지 않았습니다",
                )
            }
        }
    }

    private fun resolvePhase5FuelInputScenario(
        action: VoiceAction,
        requiredEvidence: Set<ScenarioEvidenceRequirement>,
    ) {
        val scenario = action.scenarioPlan
            ?: return

        pendingVoiceCandidates = emptyList()
        fuelReachabilityContext.beginFreshContext()
        fuelReadOperationStartedElapsedRealtimeMillis = SystemClock.elapsedRealtime()
        showFuelInputHarness()

        statusView.text = "PHASE5 · FUEL-02 사용자 보고 입력 필요 · 실행 차단"
        val reachability = evaluateFuelReachability(snapshot = null)
        val evidence = FuelInputEvidenceGate.assess(
            scenario = scenario,
            requiredEvidence = requiredEvidence,
            snapshot = null,
            reachabilityEvaluation = reachability,
        )
        renderFuelInputEvidenceState(
            action = action,
            requiredEvidence = requiredEvidence,
            snapshot = null,
            evidence = evidence,
            reachability = reachability,
            inputState = "REQUIRED",
        )
        speakVoiceTestAcknowledgement(
            "남은 주행가능거리와 유종을 화면에 입력하고 확인해 주세요. " +
                "이 입력은 차량 센서값이 아니라 사용자 보고로만 기록됩니다.",
        )
    }

    private fun showFuelInputHarness() {
        fuelInputContainer.visibility = View.VISIBLE
        searchInput.visibility = View.GONE
        searchButton.visibility = View.GONE
        waypointButton.visibility = View.GONE
        routeOptionButton.visibility = View.GONE
        guideButton.visibility = View.GONE
        searchResults.removeAllViews()
        fuelInputReadback.text =
            "FUEL-02 · 자동 차량 데이터 없음 · USER_REPORTED 입력만 허용"
        fuelInputButton.text = "FUEL-02 입력 검토"
    }

    private fun hideFuelInputHarness(
        resetSession: Boolean,
    ) {
        if (::fuelInputContainer.isInitialized) {
            fuelInputContainer.visibility = View.GONE
        }
        if (::searchInput.isInitialized) searchInput.visibility = View.VISIBLE
        if (::searchButton.isInitialized) searchButton.visibility = View.VISIBLE
        if (::waypointButton.isInitialized) waypointButton.visibility = View.VISIBLE
        if (::routeOptionButton.isInitialized) routeOptionButton.visibility = View.VISIBLE
        if (::guideButton.isInitialized) guideButton.visibility = View.VISIBLE

        fuelAwaitingConfirmationRevision = null
        fuelAwaitingConfirmationSignature = null
        if (resetSession) {
            fuelReachabilityContext.invalidate(
                FuelReachabilityInvalidationReason.PROCESS_RESET,
            )
            fuelReadOperationStartedElapsedRealtimeMillis = null
            fuelInputSession.reset()
            if (::fuelRangeInput.isInitialized) fuelRangeInput.text.clear()
            if (::fuelRangeUnitInput.isInitialized) fuelRangeUnitInput.text.clear()
            if (::fuelTypeInput.isInitialized) fuelTypeInput.text.clear()
            if (::fuelInputReadback.isInitialized) fuelInputReadback.text = ""
            if (::fuelInputButton.isInitialized) fuelInputButton.text = "FUEL-02 입력 검토"
        }
    }

    private fun handleFuelInputReview() {
        val action = pendingVoiceAction
        val scenario = action?.scenarioPlan
        if (
            action == null ||
            action.type != VoiceActionType.RESOLVE_SCENARIO ||
            scenario == null
        ) {
            hideFuelInputHarness(resetSession = true)
            statusView.text = "PHASE5 · FUEL-02 입력 세션 만료"
            voiceView.text = "execution=BLOCKED_FUEL_INPUT_STALE"
            return
        }

        val executionPlan = ScenarioExecutionPlanner.plan(scenario)
        if (executionPlan.adapter != ScenarioAdapter.FUEL) {
            hideFuelInputHarness(resetSession = true)
            statusView.text = "PHASE5 · FUEL-02 adapter 불일치 · 실행 차단"
            voiceView.text = "execution=BLOCKED_FUEL_INPUT_ADAPTER"
            return
        }

        val signature = fuelInputSignature()
        val awaitingRevision = fuelAwaitingConfirmationRevision
        val awaitingSignature = fuelAwaitingConfirmationSignature

        if (awaitingRevision != null && awaitingSignature == signature) {
            val confirmed = fuelInputSession.confirm(
                expectedRevision = awaitingRevision,
                nowElapsedRealtimeMillis = SystemClock.elapsedRealtime(),
                clockSessionId = fuelClockSessionId,
            )

            if (!confirmed.confirmed || confirmed.snapshot == null) {
                fuelAwaitingConfirmationRevision = null
                fuelAwaitingConfirmationSignature = null
                fuelInputButton.text = "FUEL-02 입력 검토"
                fuelInputReadback.text =
                    confirmed.error ?: "입력 확인에 실패했습니다."
                statusView.text = "PHASE5 · FUEL-02 입력 확인 실패 · 실행 차단"
                return
            }

            fuelAwaitingConfirmationRevision = null
            fuelAwaitingConfirmationSignature = null
            fuelInputButton.text = "입력 수정/재확인"
            val snapshot = confirmed.snapshot
            fuelInputReadback.text = fuelInputReadbackLabel(
                snapshot = snapshot,
                confirmed = true,
            )

            val reachability = evaluateFuelReachability(snapshot)
            val evidence = FuelInputEvidenceGate.assess(
                scenario = scenario,
                requiredEvidence = executionPlan.requiredEvidence,
                snapshot = snapshot,
                reachabilityEvaluation = reachability,
            )
            statusView.text = "PHASE5 · FUEL-02 입력 확인됨 · REACHABILITY UNKNOWN · 실행 차단"
            renderFuelInputEvidenceState(
                action = action,
                requiredEvidence = executionPlan.requiredEvidence,
                snapshot = snapshot,
                evidence = evidence,
                reachability = reachability,
                inputState = "CONFIRMED_USER_REPORTED",
            )
            speakVoiceTestAcknowledgement(
                "입력은 사용자 보고로 확인했습니다. " +
                    "아직 도달 가능성, 주유소 영업 상태, 유가 근거가 없어 추천이나 길안내는 하지 않습니다.",
            )
            return
        }

        fuelReachabilityContext.invalidate(
            FuelReachabilityInvalidationReason.REPORT_EDIT,
        )
        val stageNowElapsed = SystemClock.elapsedRealtime()
        val staged = fuelInputSession.stage(
            rangeValueText = fuelRangeInput.text.toString(),
            rangeUnitText = fuelRangeUnitInput.text.toString(),
            fuelTypeText = fuelTypeInput.text.toString(),
            observationEarliestElapsedRealtimeMillis =
                fuelReadOperationStartedElapsedRealtimeMillis,
            nowElapsedRealtimeMillis = stageNowElapsed,
            clockSessionId = fuelClockSessionId,
        )

        if (!staged.valid || staged.draft == null) {
            fuelAwaitingConfirmationRevision = null
            fuelAwaitingConfirmationSignature = null
            fuelInputButton.text = "FUEL-02 입력 검토"
            fuelInputReadback.text =
                staged.error ?: "입력을 확인할 수 없습니다."
            statusView.text = "PHASE5 · FUEL-02 입력 오류 · 실행 차단"

            fuelReachabilityContext.invalidate(
                FuelReachabilityInvalidationReason.INVALID_REPORT_EDIT,
            )
            val reachability = evaluateFuelReachability(snapshot = null)
            val evidence = FuelInputEvidenceGate.assess(
                scenario = scenario,
                requiredEvidence = executionPlan.requiredEvidence,
                snapshot = null,
                reachabilityEvaluation = reachability,
            )
            renderFuelInputEvidenceState(
                action = action,
                requiredEvidence = executionPlan.requiredEvidence,
                snapshot = null,
                evidence = evidence,
                reachability = reachability,
                inputState = "INVALID",
                inputError = staged.error,
            )
            return
        }

        // REPORT_EDIT invalidates every result bound to the old report.
        // A newly staged report starts a new context generation; it still cannot
        // authorize reachability until readback confirmation, continuity, route,
        // and an approved live policy all pass.
        fuelReachabilityContext.beginFreshContext()
        fuelAwaitingConfirmationRevision = staged.draft.revision
        fuelAwaitingConfirmationSignature = signature
        fuelInputButton.text = "이 입력 확인"
        fuelInputReadback.text = buildString {
            append("읽어보기 · 남은 주행가능거리 ")
            append(staged.draft.reportedValue)
            append(" ").append(staged.draft.originalUnit.label)
            append(" · 유종 ").append(staged.draft.fuelProduct.label)
            append("\nUSER_REPORTED · 차량 센서 검증 아님 · 다시 눌러 확인")
        }
        statusView.text = "PHASE5 · FUEL-02 입력 읽어보기 · 확인 필요"

        val reachability = evaluateFuelReachability(snapshot = null)
        val evidence = FuelInputEvidenceGate.assess(
            scenario = scenario,
            requiredEvidence = executionPlan.requiredEvidence,
            snapshot = null,
            reachabilityEvaluation = reachability,
        )
        renderFuelInputEvidenceState(
            action = action,
            requiredEvidence = executionPlan.requiredEvidence,
            snapshot = null,
            evidence = evidence,
            reachability = reachability,
            inputState = "READBACK_PENDING",
        )
    }

    private fun fuelInputSignature(): String =
        listOf(
            fuelRangeInput.text.toString().trim(),
            fuelRangeUnitInput.text.toString().trim().lowercase(),
            fuelTypeInput.text.toString().trim().lowercase(),
        ).joinToString("|")

    private fun fuelInputReadbackLabel(
        snapshot: FuelInputSnapshot,
        confirmed: Boolean,
    ): String =
        buildString {
            append(if (confirmed) "확인됨" else "읽어보기")
            append(" · 남은 주행가능거리 ")
            append(snapshot.reportedValue)
            append(" ").append(snapshot.originalUnit.label)
            append(" · 유종 ").append(snapshot.fuelProduct.label)
            append("\nsource=").append(snapshot.source)
            append(" · vehicle_sensor_verified=false")
        }

    private fun evaluateFuelReachability(
        snapshot: FuelInputSnapshot?,
    ): FuelReachabilityEvaluation =
        FuelReachabilityEvaluator.evaluate(
            registry = EmptyFuelReachabilityPolicyRegistry,
            input = FuelReachabilityEvaluationInput(
                report = snapshot,
                scope = null,
                route = null,
                continuityState = fuelReachabilityContext.continuityState,
                nowElapsedRealtimeMillis = SystemClock.elapsedRealtime(),
                clockSessionId = fuelClockSessionId,
                contextGeneration = fuelReachabilityContext.contextGeneration,
                contextInvalidated = fuelReachabilityContext.invalidated,
            ),
        )

    private fun renderFuelInputEvidenceState(
        action: VoiceAction,
        requiredEvidence: Set<ScenarioEvidenceRequirement>,
        snapshot: FuelInputSnapshot?,
        evidence: ScenarioEvidenceBundle,
        reachability: FuelReachabilityEvaluation,
        inputState: String,
        inputError: String? = null,
    ) {
        voiceView.text = buildString {
            append("ActionSchema v").append(action.schemaVersion)
            append("\ntype=").append(action.type.name)
            append("\nscenario_need=").append(action.scenarioPlan?.need ?: "fuel")
            append("\nscenario_adapter=FUEL")
            append("\nfuel_phase=FUEL_02_LOCAL_EVALUATOR")
            append("\nautomatic_vehicle_telemetry=NONE")
            append("\nrange_input_state=").append(inputState)
            inputError?.let { append("\nrange_input_error=").append(it) }
            snapshot?.let {
                append("\nrange_source=").append(it.source)
                append("\nrange_revision=").append(it.revision)
                append("\nrange_reported=").append(it.reportedValue)
                    .append(it.originalUnit.label)
                append("\nrange_normalized_m=").append(it.normalizedMeters)
                append("\nfuel_type=").append(it.fuelProduct.name)
                append("\nvehicle_sensor_verified=false")
                append("\nrange_expiry_policy=UNSET")
                append("\nrange_observation_elapsed_ms=")
                    .append(it.observationEarliestElapsedRealtimeMillis ?: "UNKNOWN")
                append("\nrange_confirmed_elapsed_ms=")
                    .append(it.confirmedAtElapsedRealtimeMillis ?: "UNKNOWN")
            }
            append("\nrequired_floor=").append(formatEvidenceSet(requiredEvidence))
            append("\nlive_policy_registry=")
                .append(EmptyFuelReachabilityPolicyRegistry.label)
            append("\nreachability_state=").append(reachability.state.name)
            append("\nreachability_status=").append(reachability.status.name)
            append("\nreachability_satisfied=")
                .append(reachability.satisfied?.toString() ?: "null")
            append("\nreachability_reasons=").append(
                if (reachability.reasonCodes.isEmpty()) {
                    "NONE"
                } else {
                    reachability.reasonCodes.joinToString(",") { it.name }
                },
            )
            append("\nreachability_context_generation=")
                .append(reachability.contextGeneration)
            append("\nreachability_continuity=")
                .append(fuelReachabilityContext.continuityState.name)
            append("\nreachability_policy=UNAPPROVED")
            append("\nlive_station_provider=DISABLED")
            append("\nlive_price_provider=DISABLED")
            append("\nevidence_verified=").append(formatEvidenceSet(evidence.verified))
            append("\nevidence_unsatisfied=").append(formatEvidenceSet(evidence.unsatisfied))
            append("\nevidence_missing=").append(formatEvidenceSet(evidence.missingRequired))
            append("\nconfirmation=NOT_ALLOWED")
            append("\nexecution=BLOCKED_SCENARIO_EVIDENCE")
        }
    }

    private fun resolvePhase5ToiletScenario(
        action: VoiceAction,
    ) {
        val current = lastLocation

        if (!sdkInitialized || current == null || naviView == null) {
            statusView.text = "PHASE5 · 화장실 탐색 불가 · 위치/지도 준비 필요"
            voiceView.text = voiceView.text.toString() +
                "\nscenario=TOILET_FASTEST" +
                "\nsearch=BLOCKED_NOT_READY" +
                "\nconfirmation=REQUIRED" +
                "\nexecution=BLOCKED_P5_M1"
            speakVoiceTestAcknowledgement("현재 위치와 지도를 먼저 준비해 주세요")
            return
        }

        val restKey = BuildConfig.KAKAO_REST_API_KEY.trim()
        if (restKey.isEmpty()) {
            statusView.text = "PHASE5 · 화장실 탐색 불가 · Kakao REST 키 필요"
            voiceView.text = voiceView.text.toString() +
                "\nscenario=TOILET_FASTEST" +
                "\nsearch=BLOCKED_NO_KEY" +
                "\nconfirmation=REQUIRED" +
                "\nexecution=BLOCKED_P5_M1"
            return
        }

        searchResults.removeAllViews()
        statusView.text = "PHASE5 · 공식 개방 화장실 후보 확인 중"
        voiceView.text = voiceView.text.toString() +
            "\nscenario=TOILET_FASTEST" +
            "\naccess_policy=OFFICIAL_PUBLIC_PERMISSION_FREE" +
            "\navailability=OFFICIAL_OPEN_NOW_REQUIRED" +
            "\nsearch=PENDING" +
            "\neta=PENDING" +
            "\nexecution=BLOCKED_P5_M1"

        Thread {
            val result = runCatching {
                val scenario = action.scenarioPlan
                    ?: error("Scenario plan is missing for restroom resolution.")

                val locality = KakaoLocalSearchClient.resolveAdministrativeArea(
                    originLongitude = current.x,
                    originLatitude = current.y,
                    restApiKey = restKey,
                )

                val discovery = PublicRestroomEvidenceProvider.discoverCurrentlyOpen(
                    locality = locality,
                    maxRows = PHASE5_TOILET_OFFICIAL_MAX_ROWS,
                )

                val coordinateLookups = discovery.candidates.mapNotNull { official ->
                    val candidate = runCatching {
                        KakaoLocalSearchClient.resolveOfficialRestroomCandidate(
                            officialId = official.officialId,
                            officialName = official.officialName,
                            roadAddress = official.roadAddress,
                            lotAddress = official.lotAddress,
                            originLongitude = current.x,
                            originLatitude = current.y,
                            restApiKey = restKey,
                        )
                    }.getOrElse { error ->
                        Log.w(TAG, "Official restroom Kakao coordinate resolution failed", error)
                        null
                    }

                    if (candidate == null) {
                        null
                    } else {
                        candidate to official.evidence
                    }
                }

                val resolvedOfficial = coordinateLookups.filter { (candidate, _) ->
                    (candidate.distanceMeters ?: Int.MAX_VALUE) <=
                        PHASE5_TOILET_FALLBACK_RADIUS_METERS
                }

                val primary = resolvedOfficial.filter { (candidate, _) ->
                    (candidate.distanceMeters ?: Int.MAX_VALUE) <=
                        PHASE5_TOILET_PRIMARY_RADIUS_METERS
                }
                val source = (if (primary.isNotEmpty()) primary else resolvedOfficial)
                    .sortedBy { (candidate, _) ->
                        candidate.distanceMeters ?: Int.MAX_VALUE
                    }
                    .take(PHASE5_TOILET_MAX_CANDIDATES)

                val officialEvidenceByCandidateId = source.associate { (candidate, evidence) ->
                    candidate.id to evidence
                }
                val candidates = source.map { it.first }

                val ranked =
                    if (candidates.isEmpty()) {
                        emptyList()
                    } else {
                        KakaoDrivingEtaClient.rankByDrivingEta(
                            originLongitude = current.x,
                            originLatitude = current.y,
                            candidates = candidates,
                            restApiKey = restKey,
                            radiusMeters = PHASE5_TOILET_FALLBACK_RADIUS_METERS,
                        )
                    }

                val assessed = ranked.map { scored ->
                    val officialEvidence =
                        officialEvidenceByCandidateId[scored.candidate.id]
                            ?: PublicRestroomEvidenceResult(matched = false)

                    val evidence = ScenarioEvidenceBroker.assess(
                        scenario = scenario,
                        adapter = ScenarioAdapter.PUBLIC_RESTROOM,
                        realPlaceVerified = true,
                        drivingEtaVerified = true,
                        featureMatchVerified = true,
                        accessPolicyVerified = false,
                        openNowVerified = false,
                        qualityVerified = false,
                        providerRecords = officialEvidence.records,
                    )

                    ToiletEvidenceCandidate(
                        scored = scored,
                        evidence = evidence,
                        officialEvidence = officialEvidence,
                    )
                }

                ToiletScenarioResolution(
                    ranked = ranked,
                    assessed = assessed,
                    localityLabel = discovery.localityLabel,
                    officialLocalRows = discovery.localRowCount,
                    officialOpenRows = discovery.openEligibleRowCount,
                    officialProbeRows = discovery.candidates.size,
                    coordinateLookupCount = coordinateLookups.size,
                    coordinateResolvedCount = resolvedOfficial.size,
                )
            }

            runOnUiThread {
                result.onSuccess { resolution ->
                    val ranked = resolution.ranked
                    val assessed = resolution.assessed

                    if (ranked.isEmpty()) {
                        pendingVoiceCandidates = emptyList()
                        searchResults.removeAllViews()
                        statusView.text = "PHASE5 · 운전 가능한 화장실 후보 없음 · 실행 차단"
                        voiceView.text = buildString {
                            append("ActionSchema v").append(action.schemaVersion)
                            append("\ntype=").append(action.type.name)
                            append("\nscenario=TOILET_FASTEST")
                            append("\nvalidation=VALID")
                            append("\nsearch=NO_ROUTEABLE_CANDIDATE")
                            append("\nofficial_locality=").append(resolution.localityLabel)
                            append("\nofficial_local_rows=").append(resolution.officialLocalRows)
                            append("\nofficial_open_rows=").append(resolution.officialOpenRows)
                            append("\nofficial_probe_rows=").append(resolution.officialProbeRows)
                            append("\ncoordinate_lookup_count=").append(resolution.coordinateLookupCount)
                            append("\ncoordinate_resolved_count=").append(resolution.coordinateResolvedCount)
                            append("\nconfirmation=NOT_ALLOWED")
                            append("\nexecution=BLOCKED_SCENARIO_NO_CANDIDATE")
                        }
                        speakVoiceTestAcknowledgement("운전 경로가 확인되는 화장실을 찾지 못했습니다")
                        return@onSuccess
                    }

                    renderPhase5ToiletCandidates(assessed)

                    val executable = assessed.firstOrNull { it.evidence.executable }
                    if (executable == null) {
                        val proposed = assessed.first()
                        val evidence = proposed.evidence
                        pendingVoiceAction = null
                        pendingVoiceCandidates = emptyList()
                        statusView.text = "PHASE5 · 공식 근거 부족 또는 현재 이용 불가 · 실행 차단"
                        voiceView.text = buildString {
                            append("ActionSchema v").append(action.schemaVersion)
                            append("\ntype=").append(action.type.name)
                            append("\nscenario_need=").append(action.scenarioPlan?.need ?: "unknown")
                            append("\nscenario_adapter=PUBLIC_RESTROOM")
                            append("\nvalidation=VALID")
                            append("\nsearch=RESOLVED")
                            append("\neta=RESOLVED")
                            append("\ncandidate_count=").append(assessed.size)
                            append("\nofficial_locality=").append(resolution.localityLabel)
                            append("\nofficial_local_rows=").append(resolution.officialLocalRows)
                            append("\nofficial_open_rows=").append(resolution.officialOpenRows)
                            append("\nofficial_probe_rows=").append(resolution.officialProbeRows)
                            append("\ncoordinate_lookup_count=").append(resolution.coordinateLookupCount)
                            append("\ncoordinate_resolved_count=").append(resolution.coordinateResolvedCount)
                            append("\nproposed_candidate=").append(proposed.scored.candidate.name)
                            append("\nproposed_eta_seconds=").append(proposed.scored.durationSeconds)
                            append("\nproposed_route_distance_m=").append(proposed.scored.routeDistanceMeters)
                            append("\nofficial_match=").append(proposed.officialEvidence.matched)
                            proposed.officialEvidence.officialType?.let {
                                append("\nofficial_type=").append(it)
                            }
                            proposed.officialEvidence.openTimeDetail?.takeIf { it.isNotBlank() }?.let {
                                append("\nofficial_open_time=").append(it)
                            }
                            append("\nevidence_verified=").append(formatEvidenceSet(evidence.verified))
                            append("\nevidence_unsatisfied=").append(formatEvidenceSet(evidence.unsatisfied))
                            append("\nevidence_missing=").append(formatEvidenceSet(evidence.missingRequired))
                            append("\nconfirmation=NOT_ALLOWED")
                            append("\nexecution=BLOCKED_SCENARIO_EVIDENCE")
                        }
                        speakVoiceTestAcknowledgement(
                            "실제 후보는 찾았지만 공식 공중화장실 정보에서 지금 이용 가능하다는 근거를 모두 확인하지 못해 길안내하지 않습니다",
                        )
                        return@onSuccess
                    }

                    val proposed = executable.scored
                    val evidence = executable.evidence
                    val eligible = assessed
                        .filter { it.evidence.executable }
                        .map { it.scored.candidate }

                    pendingVoiceCandidates = eligible
                    statusView.text = "PHASE5 · 공식 근거 확인됨 · 화장실 후보 확인 필요"
                    voiceView.text = buildString {
                        append("ActionSchema v").append(action.schemaVersion)
                        append("\ntype=").append(action.type.name)
                        append("\nscenario_need=").append(action.scenarioPlan?.need ?: "restroom")
                        append("\nscenario_adapter=PUBLIC_RESTROOM")
                        append("\nvalidation=VALID")
                        append("\nsearch=RESOLVED")
                        append("\neta=RESOLVED")
                        append("\nverified_candidate_count=").append(eligible.size)
                        append("\nofficial_locality=").append(resolution.localityLabel)
                        append("\nofficial_local_rows=").append(resolution.officialLocalRows)
                        append("\nofficial_open_rows=").append(resolution.officialOpenRows)
                        append("\nofficial_probe_rows=").append(resolution.officialProbeRows)
                        append("\ncoordinate_lookup_count=").append(resolution.coordinateLookupCount)
                        append("\ncoordinate_resolved_count=").append(resolution.coordinateResolvedCount)
                        append("\nproposed_candidate=").append(proposed.candidate.name)
                        append("\nproposed_eta_seconds=").append(proposed.durationSeconds)
                        append("\nproposed_route_distance_m=").append(proposed.routeDistanceMeters)
                        append("\nofficial_match=").append(executable.officialEvidence.matched)
                        executable.officialEvidence.officialType?.let {
                            append("\nofficial_type=").append(it)
                        }
                        executable.officialEvidence.openTimeDetail?.takeIf { it.isNotBlank() }?.let {
                            append("\nofficial_open_time=").append(it)
                        }
                        append("\nevidence_verified=").append(formatEvidenceSet(evidence.verified))
                        append("\nevidence_missing=").append(formatEvidenceSet(evidence.missingRequired))
                        append("\nconfirmation=REQUIRED")
                        append("\nexecution=BLOCKED_SCENARIO_CONFIRMATION")
                    }

                    speakVoiceTestAcknowledgement(
                        "공식 공중화장실 개방정보 기준 현재 이용 가능한 후보는 " +
                            proposed.candidate.name +
                            "이고 자동차로 약 " + etaMinutesLabel(proposed.durationSeconds) +
                            "입니다. 안내하려면 안내해줘, 취소하려면 아니요라고 말씀해 주세요.",
                    )
                }.onFailure { error ->
                    pendingVoiceCandidates = emptyList()
                    searchResults.removeAllViews()
                    statusView.text = "PHASE5 · 화장실 후보/근거 조회 실패 · 실행 차단"
                    voiceView.text = buildString {
                        append("ActionSchema v").append(action.schemaVersion)
                        append("\ntype=").append(action.type.name)
                        append("\nscenario=TOILET_FASTEST")
                        append("\nvalidation=VALID")
                        append("\nsearch=ERROR")
                        append("\nconfirmation=NOT_ALLOWED")
                        append("\nexecution=BLOCKED_SCENARIO_PROVIDER_ERROR")
                    }
                    Log.w(TAG, "Phase5 toilet search/evidence failed", error)
                    speakVoiceTestAcknowledgement("화장실 후보와 공식 이용 가능 정보를 확인하지 못했습니다")
                }
            }
        }.start()
    }

    private fun resolvePhase5GenericPlaceScenario(
        action: VoiceAction,
    ) {
        val scenario = action.scenarioPlan
        val current = lastLocation
        val query = scenario?.placeQuery?.trim().orEmpty()

        if (!sdkInitialized || current == null || naviView == null || query.isBlank()) {
            pendingVoiceAction = null
            pendingVoiceCandidates = emptyList()
            statusView.text = "PHASE5 · Generic place scenario 준비 불가 · 실행 차단"
            voiceView.text = voiceView.text.toString() +
                "\nsearch=BLOCKED_NOT_READY" +
                "\nexecution=BLOCKED_SCENARIO_INVALID"
            return
        }

        val restKey = BuildConfig.KAKAO_REST_API_KEY.trim()
        if (restKey.isEmpty()) {
            pendingVoiceAction = null
            pendingVoiceCandidates = emptyList()
            statusView.text = "PHASE5 · Kakao REST 키 필요 · 실행 차단"
            voiceView.text = voiceView.text.toString() +
                "\nsearch=BLOCKED_NO_KEY" +
                "\nexecution=BLOCKED_SCENARIO_TOOL_GAP"
            return
        }

        searchResults.removeAllViews()
        statusView.text = "PHASE5 · " + query + " 실제 후보/ETA 확인 중"

        Thread {
            val result = runCatching {
                val candidates = KakaoLocalSearchClient.search(
                    query = query,
                    originLongitude = current.x,
                    originLatitude = current.y,
                    restApiKey = restKey,
                )

                if (candidates.isEmpty()) emptyList()
                else KakaoDrivingEtaClient.rankByDrivingEta(
                    originLongitude = current.x,
                    originLatitude = current.y,
                    candidates = candidates.take(PHASE5_TOILET_MAX_CANDIDATES),
                    restApiKey = restKey,
                    radiusMeters = PHASE5_TOILET_FALLBACK_RADIUS_METERS,
                )
            }

            runOnUiThread {
                result.onSuccess { ranked ->
                    if (ranked.isEmpty()) {
                        pendingVoiceAction = null
                        pendingVoiceCandidates = emptyList()
                        statusView.text = "PHASE5 · 실제/운전가능 후보 없음 · 실행 차단"
                        voiceView.text = voiceView.text.toString() +
                            "\nsearch=NO_ROUTEABLE_CANDIDATE" +
                            "\nexecution=BLOCKED_SCENARIO_NO_CANDIDATE"
                        return@onSuccess
                    }

                    renderPhase5GenericCandidates(ranked)
                    val proposed = ranked.first()
                    val plan = scenario
                        ?: return@onSuccess
                    val evidence = ScenarioEvidenceBroker.assess(
                        scenario = plan,
                        adapter = ScenarioAdapter.GENERIC_PLACE_SEARCH,
                        realPlaceVerified = true,
                        drivingEtaVerified = true,
                        featureMatchVerified = false,
                        accessPolicyVerified = false,
                        openNowVerified = false,
                        qualityVerified = false,
                    )
                    val missingEvidence = evidence.missingRequired

                    if (!evidence.executable) {
                        pendingVoiceAction = null
                        pendingVoiceCandidates = emptyList()
                        statusView.text = "PHASE5 · 후보 발견 · 필요한 근거 부족으로 실행 차단"
                        voiceView.text = buildString {
                            append("ActionSchema v").append(action.schemaVersion)
                            append("\ntype=").append(action.type.name)
                            append("\nscenario_need=").append(scenario?.need ?: "unknown")
                            append("\nscenario_query=").append(query)
                            append("\nscenario_adapter=GENERIC_PLACE_SEARCH")
                            append("\nsearch=RESOLVED")
                            append("\neta=RESOLVED")
                            append("\ncandidate_count=").append(ranked.size)
                            append("\nproposed_candidate=").append(proposed.candidate.name)
                            append("\nevidence_verified=").append(formatEvidenceSet(evidence.verified))
                            append("\nevidence_missing=").append(formatEvidenceSet(missingEvidence))
                            append("\nconfirmation=NOT_ALLOWED")
                            append("\nexecution=BLOCKED_SCENARIO_EVIDENCE")
                        }
                        speakVoiceTestAcknowledgement(
                            "실제 후보는 찾았지만 요청에 필요한 근거를 모두 확인하지 못해 추천이나 길안내를 확정하지 않습니다",
                        )
                        return@onSuccess
                    }

                    pendingVoiceCandidates = ranked.map { it.candidate }
                    statusView.text = "PHASE5 · Scenario 후보 확인 필요"
                    voiceView.text = buildString {
                        append("ActionSchema v").append(action.schemaVersion)
                        append("\ntype=").append(action.type.name)
                        append("\nscenario_need=").append(scenario?.need ?: "unknown")
                        append("\nscenario_query=").append(query)
                        append("\nscenario_adapter=GENERIC_PLACE_SEARCH")
                        append("\nsearch=RESOLVED")
                        append("\neta=RESOLVED")
                        append("\nproposed_candidate=").append(proposed.candidate.name)
                        append("\nconfirmation=REQUIRED")
                        append("\nexecution=BLOCKED_SCENARIO_CONFIRMATION")
                    }
                    speakVoiceTestAcknowledgement(
                        "실제 후보를 찾았습니다. " + proposed.candidate.name +
                            "으로 안내하려면 안내해줘, 취소하려면 아니요라고 말씀해 주세요.",
                    )
                }.onFailure { error ->
                    pendingVoiceAction = null
                    pendingVoiceCandidates = emptyList()
                    statusView.text = "PHASE5 · Scenario provider 조회 실패 · 실행 차단"
                    voiceView.text = voiceView.text.toString() +
                        "\nsearch=ERROR" +
                        "\nexecution=BLOCKED_SCENARIO_PROVIDER_ERROR"
                    Log.w(TAG, "Phase5 generic scenario failed", error)
                }
            }
        }.start()
    }

    private fun renderPhase5GenericCandidates(candidates: List<DrivingEtaCandidate>) {
        searchResults.removeAllViews()

        candidates.forEachIndexed { index, scored ->
            val candidate = scored.candidate
            val address = candidate.roadAddress.ifBlank { candidate.address }
            val preview = TextView(this).apply {
                setTextColor(Color.WHITE)
                textSize = 14f
                setPadding(0, dp(6), 0, dp(6))
                text = buildString {
                    append(index + 1).append(". ").append(candidate.name)
                    append(" · ETA ").append(etaMinutesLabel(scored.durationSeconds))
                    append(" · ").append(formatMeters(scored.routeDistanceMeters))
                    if (address.isNotBlank()) append("\n").append(address)
                }
            }
            searchResults.addView(preview)
        }
    }

    private fun formatEvidenceSet(values: Set<ScenarioEvidenceRequirement>): String =
        if (values.isEmpty()) "NONE" else values.joinToString(",") { it.name }

    private fun renderPhase5ToiletCandidates(candidates: List<ToiletEvidenceCandidate>) {
        searchResults.removeAllViews()

        candidates.forEachIndexed { index, assessed ->
            val scored = assessed.scored
            val candidate = scored.candidate
            val address = candidate.roadAddress.ifBlank { candidate.address }

            val preview = TextView(this).apply {
                setTextColor(Color.WHITE)
                textSize = 14f
                setPadding(0, dp(6), 0, dp(6))
                text = buildString {
                    append(index + 1).append(". ").append(candidate.name)
                    append(" · ETA ").append(etaMinutesLabel(scored.durationSeconds))
                    append(" · ").append(formatMeters(scored.routeDistanceMeters))
                    if (address.isNotBlank()) append("\n").append(address)

                    if (assessed.officialEvidence.matched) {
                        append("\n[행안부 공중화장실 데이터 일치]")
                        assessed.officialEvidence.openTimeDetail
                            ?.takeIf { it.isNotBlank() }
                            ?.let { append("\n[개방시간 ").append(it).append("]") }
                    } else {
                        append("\n[공식 공중화장실 일치 근거 없음]")
                    }

                    if (assessed.evidence.executable) {
                        append("\n[필수 근거 VERIFIED · 음성 확인 필요]")
                    } else {
                        append("\n[실행 차단 · 부족근거 ")
                            .append(formatEvidenceSet(assessed.evidence.missingRequired))
                            .append("]")
                    }
                }
            }
            searchResults.addView(preview)
        }
    }

    private fun etaMinutesLabel(durationSeconds: Int): String {
        val minutes = ((durationSeconds + 59) / 60).coerceAtLeast(1)
        return "약 " + minutes + "분"
    }

    private fun formatMeters(meters: Int): String =
        if (meters >= 1000) "%.1f km".format(meters / 1000.0)
        else meters.toString() + " m"

    private fun handlePhase4Confirmation(
        decision: VoiceConfirmationDecision,
        rawConfirmation: String,
    ) {
        val action = pendingVoiceAction
        val proposed = pendingVoiceCandidates.firstOrNull()

        if (action == null || proposed == null) {
            pendingVoiceAction = null
            pendingVoiceCandidates = emptyList()
            statusView.text = "PHASE4 · 확인할 후보 없음"
            voiceView.text = "confirmation=STALE\nexecution=BLOCKED_M3"
            return
        }

        if (decision == VoiceConfirmationDecision.CONFIRM && action.type == VoiceActionType.NAVIGATE_TO) {
            confirmMvpVoiceNavigation(action, proposed, rawConfirmation)
            return
        }
        if (decision == VoiceConfirmationDecision.CANCEL && action.type == VoiceActionType.NAVIGATE_TO)
            invalidateMvpVoiceRequest()

        val phaseLabel =
            if (action.type == VoiceActionType.RESOLVE_SCENARIO) "PHASE5" else "PHASE4"
        val acceptedExecution =
            if (action.type == VoiceActionType.RESOLVE_SCENARIO) "DISPATCHED_SCENARIO" else "DISPATCHED_M3"
        val cancelledExecution =
            if (action.type == VoiceActionType.RESOLVE_SCENARIO) "CANCELLED_SCENARIO" else "CANCELLED_M3"

        when (decision) {
            VoiceConfirmationDecision.CONFIRM -> {
                voiceView.text = buildString {
                    append("ActionSchema v").append(action.schemaVersion)
                    append("\ntype=").append(action.type.name)
                    append("\ndestination_query=").append(action.destinationQuery)
                    append("\nproposed_candidate=").append(proposed.name)
                    append("\nconfirmation_input=").append(rawConfirmation)
                    append("\nconfirmation=ACCEPTED")
                    append("\nexecution=").append(acceptedExecution)
                }

                statusView.text = phaseLabel + " · 확인됨 · " + proposed.name + " 길안내 시작"
                pendingVoiceAction = null
                pendingVoiceCandidates = emptyList()
                searchResults.removeAllViews()

                speakVoiceTestAcknowledgement(
                    "확인했습니다. " + proposed.name + "으로 길안내를 시작합니다.",
                )
                startGuidanceToCandidate(proposed)
            }

            VoiceConfirmationDecision.CANCEL -> {
                pendingVoiceAction = null
                pendingVoiceCandidates = emptyList()
                searchResults.removeAllViews()

                voiceView.text = buildString {
                    append("ActionSchema v").append(action.schemaVersion)
                    append("\ntype=").append(action.type.name)
                    append("\ndestination_query=").append(action.destinationQuery)
                    append("\nproposed_candidate=").append(proposed.name)
                    append("\nconfirmation_input=").append(rawConfirmation)
                    append("\nconfirmation=CANCELLED")
                    append("\nexecution=").append(cancelledExecution)
                }

                statusView.text = phaseLabel + " · 음성 제안 취소됨"
                speakVoiceTestAcknowledgement("취소했습니다")
            }

            VoiceConfirmationDecision.UNKNOWN -> Unit
        }
    }

    private fun rankPhase4VoiceCandidates(
        candidates: List<PlaceCandidate>,
        localityHint: String?,
    ): List<PlaceCandidate> {
        val hint = localityHint
            ?.replace(" ", "")
            ?.takeIf { it.isNotBlank() }
            ?: return candidates

        return candidates.sortedWith(
            compareByDescending<PlaceCandidate> { candidate ->
                val searchable = buildString {
                    append(candidate.name)
                    append(' ')
                    append(candidate.address)
                    append(' ')
                    append(candidate.roadAddress)
                }.replace(" ", "")

                searchable.contains(hint)
            }.thenBy { it.providerRank }
                .thenBy { it.distanceMeters ?: Int.MAX_VALUE },
        )
    }

    private fun renderPhase4CandidatePreview(candidates: List<PlaceCandidate>, fresh: () -> Boolean = { true }) {
        if (!fresh()) return
        searchResults.removeAllViews()
        if (!fresh()) return

        candidates.forEachIndexed { index, candidate ->
            val address = candidate.roadAddress.ifBlank { candidate.address }
            val distance = candidate.distanceMeters?.let { meters ->
                if (meters >= 1000) "%.1f km".format(meters / 1000.0)
                else meters.toString() + " m"
            }

            val preview = TextView(this).apply {
                setTextColor(Color.WHITE)
                textSize = 14f
                setPadding(0, dp(6), 0, dp(6))
                text = buildString {
                    append(index + 1).append(". ").append(candidate.name)
                    distance?.let { append(" · ").append(it) }
                    if (address.isNotBlank()) append("\n").append(address)
                    if (index == 0) append("\n[제안 후보 · 음성 확인 필요]")
                }
            }
            if (!fresh()) return
            searchResults.addView(preview)
            if (!fresh()) return
        }
    }

    private fun speakVoiceTestAcknowledgement(recognized: String) {
        if (foregroundVoice?.generation != null) {
            val next = if (handsFreeCandidate?.let { mvpVoiceRequestFresh(it) } == true)
                ForegroundVoiceController.Mode.CONFIRMATION else ForegroundVoiceController.Mode.WAKE
            speakHandsFreePrompt(recognized, next)
            return
        }
        if (!ttsReady) {
            statusView.text = "PHASE3 · STT 확인 · TTS 준비 안 됨"
            return
        }

        if (!requestAsraTtsAudioFocus()) {
            statusView.text = "PHASE3 · TTS audio focus 획득 실패"
            voiceView.text = voiceView.text.toString() + "\nTTS: audio focus denied"
            return
        }

        val utteranceId = "asra-phase3-voice-test-" + System.nanoTime()
        currentVoiceUtteranceId = utteranceId

        val result = textToSpeech?.speak(
            "인식했습니다. " + recognized,
            TextToSpeech.QUEUE_FLUSH,
            null,
            utteranceId,
        )

        statusView.text = if (result == TextToSpeech.SUCCESS) {
            "PHASE3 · STT 인식됨 · TTS 재생 요청됨 · audio focus 획득"
        } else {
            abandonAsraTtsAudioFocus()
            "PHASE3 · STT 확인 · TTS 재생 실패"
        }
    }

    private fun requestAsraTtsAudioFocus(): Boolean {
        if (navigationVoiceActive) return false
        abandonAsraTtsAudioFocus()

        val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAcceptsDelayedFocusGain(false)
            .setOnAudioFocusChangeListener { change ->
                when (change) {
                    AudioManager.AUDIOFOCUS_LOSS,
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                        if (textToSpeech?.isSpeaking == true) {
                            textToSpeech?.stop()
                            currentVoiceUtteranceId = null
                        }
                        runOnUiThread {
                            statusView.text = "PHASE3 · 시스템 오디오 우선 · ASRA TTS 중단"
                        }
                    }
                }
            }
            .build()

        val granted = audioManager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        if (granted) {
            asraTtsFocusRequest = request
        }
        Log.i(TAG, "ASRA TTS audio focus granted=" + granted)
        return granted
    }

    private fun abandonAsraTtsAudioFocus() {
        val request = asraTtsFocusRequest ?: return
        runCatching {
            audioManager.abandonAudioFocusRequest(request)
        }
        asraTtsFocusRequest = null
    }

    private fun speechErrorLabel(error: Int): String =
        when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "오디오"
            SpeechRecognizer.ERROR_CLIENT -> "클라이언트"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "마이크 권한"
            SpeechRecognizer.ERROR_NETWORK -> "네트워크"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "네트워크 시간초과"
            SpeechRecognizer.ERROR_NO_MATCH -> "일치 결과 없음"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "인식기 사용 중"
            SpeechRecognizer.ERROR_SERVER -> "음성 서비스"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "음성 없음"
            else -> "코드 " + error
        }

    private fun cycleRoutePriority() {
        val action = currentLocationActionSlot ?: return
        val originalDraft = currentLocationDraftRevision
        if (!currentLocationControls().options || currentLocationActionSlot !== action ||
            currentLocationDraftRevision !== originalDraft) return
        val edited = Any()
        currentLocationDraftRevision = edited
        currentLocationSearchRevision = null
        fun fresh(): Boolean = currentLocationActionSlot === action && currentLocationDraftRevision === edited &&
            currentLocationControls().options && currentLocationActionSlot === action && currentLocationDraftRevision === edited
        currentRoutePriority = when (currentRoutePriority) {
            KNRoutePriority.KNRoutePriority_Recommand -> KNRoutePriority.KNRoutePriority_Time
            KNRoutePriority.KNRoutePriority_Time -> KNRoutePriority.KNRoutePriority_Distance
            KNRoutePriority.KNRoutePriority_Distance -> KNRoutePriority.KNRoutePriority_Recommand
            else -> KNRoutePriority.KNRoutePriority_Recommand
        }
        if (!fresh()) return
        routeOptionButton.text = "경로옵션 · " + routePriorityLabel(currentRoutePriority)
        if (!fresh()) return
        statusView.text = "PHASE2 · 경로옵션 변경 · " + routePriorityLabel(currentRoutePriority)
    }

    private fun routePriorityLabel(priority: KNRoutePriority): String =
        when (priority) {
            KNRoutePriority.KNRoutePriority_Time -> "시간 우선"
            KNRoutePriority.KNRoutePriority_Distance -> "거리 우선"
            KNRoutePriority.KNRoutePriority_HighWay -> "고속도로 우선"
            KNRoutePriority.KNRoutePriority_WideWay -> "큰 길 우선"
            else -> "추천"
        }

    private fun toggleWaypointSelection() {
        val action = currentLocationActionSlot ?: return
        val originalDraft = currentLocationDraftRevision
        if (!currentLocationControls().waypoint || currentLocationActionSlot !== action ||
            currentLocationDraftRevision !== originalDraft) return
        val edited = Any()
        currentLocationDraftRevision = edited
        currentLocationSearchRevision = null
        fun fresh(): Boolean = currentLocationActionSlot === action && currentLocationDraftRevision === edited &&
            currentLocationControls().waypoint && currentLocationActionSlot === action && currentLocationDraftRevision === edited
        if (pendingWaypoint != null) {
            pendingWaypoint = null
            selectingWaypoint = false
            if (!fresh()) return
            waypointButton.text = "경유지 설정 테스트"
            if (!fresh()) return
            statusView.text = "PHASE2 · 경유지 해제됨"
            return
        }
        selectingWaypoint = !selectingWaypoint
        if (!fresh()) return
        waypointButton.text = if (selectingWaypoint) "경유지 선택 중 · 검색 후 후보 선택" else "경유지 설정 테스트"
        if (!fresh()) return
        statusView.text = if (selectingWaypoint) "PHASE2 · 경유지 검색어 입력 후 후보를 선택하세요" else "PHASE2 · 경유지 선택 취소"
    }

    private fun toggleGuidance() {
        val voiceLaunch = mvpVoiceLaunchSlot
        if (voiceLaunch == null || !mvpCancellationFresh(voiceLaunch)) return
        if (!guidanceActive) return

        val view = voiceLaunch.request.context.target.raw
        if (!mvpCancellationFresh(voiceLaunch)) {
            statusView.text = "길안내 종료 준비 필요"
            Log.w(TAG, "Guidance cancel requested but KNNaviView was null")
            return
        }

        statusView.text = "PHASE2 · 길안내 종료 요청"
        Log.i(TAG, "Guidance cancel requested through KNNaviView.guideCancel()")

        if (!mvpCancellationFresh(voiceLaunch)) return
        runCatching {
            val context = voiceLaunch.request.context
            context.holder.prepareDispatch(context.lineage).execute {
                if (!mvpCancellationFresh(voiceLaunch)) throw IllegalStateException("MVP_CANCEL_STALE")
                activeGuidanceCallbackBridge.guidanceEndedEvent("APP_GUIDANCE_CANCEL") {
                    if (mvpVoiceLaunchSlot !== voiceLaunch || !currentLocationTargetFresh(context.action, context.target))
                        throw IllegalStateException("MVP_CANCEL_STALE")
                    view.guideCancel()
                }
            } ?: throw IllegalStateException("MVP_CANCEL_STALE")
        }.onSuccess {
            val context = voiceLaunch.request.context
            if (!currentLocationTargetFresh(context.action, context.target) ||
                (mvpVoiceLaunchSlot != null && mvpVoiceLaunchSlot !== voiceLaunch)) return@onSuccess
            safeDrivingAfterCancel = true
            resetGuidanceState("PHASE2 · 길안내 종료됨 · 안전운행 모드")
        }.onFailure { error ->
            if (!currentLocationTargetFresh(voiceLaunch.request.context.action, voiceLaunch.request.context.target)) return@onFailure
            statusView.text = "PHASE2 · 길안내 종료 실패"
            Log.e(TAG, "KNNaviView.guideCancel() failed", error)
        }
    }

    private fun resetGuidanceState(status: String) {
        mvpVoiceLaunchSlot?.let { retireMvpVoiceLaunch(it) }
        guidanceActive = false
        guideButton.text = "회귀 테스트 길안내 · 강남역"
        activeDestinationName = null
        statusView.text = status
        updateInteractionState()
    }

    private interface CurrentLocationSearchTransport {
        fun search(query: String, location: CanonicalLocation, key: String): List<PlaceCandidate>
    }
    private class NativeCurrentLocationSearchTransport : CurrentLocationSearchTransport {
        override fun search(query: String, location: CanonicalLocation, key: String): List<PlaceCandidate> =
            KakaoLocalSearchClient.search(query, location.x, location.y, key)
    }

    private class CurrentLocationSearch(
        val generation: CurrentLocationMapBootstrap.Action, val revision: Any, val draft: Any,
        val location: CanonicalLocation, val query: String, val waypoint: Boolean,
        val holder: LegacySdkLineageHolder, val lineage: LegacySdkLineageHolder.Lineage,
    ) {
        val dispatch = holder.prepareDispatch(lineage)
    }

    private fun currentLocationSearchFresh(search: CurrentLocationSearch): Boolean {
        val action = currentLocationActionSlot ?: return false
        return action.generation === search.generation && currentLocationSearchRevision === search.revision &&
            currentLocationDraftRevision === search.draft && action.generation.location === search.location &&
            action.bundle.context.lineageHolder === search.holder && action.generation.lineage === search.lineage &&
            currentLocationControls().search && currentLocationActionSlot === action &&
            currentLocationSearchRevision === search.revision && currentLocationDraftRevision === search.draft
    }

    private fun searchDestinationCandidates() {
        if (!currentLocationControls().search) return
        val action = currentLocationActionSlot ?: return
        val current = action.generation.location ?: return
        val lineage = action.generation.lineage ?: return
        val holder = action.bundle.context.lineageHolder
        val query = searchInput.text.toString().trim()
        if (!currentLocationOriginal(action) || query.isEmpty()) return
        val revision = Any()
        val search = CurrentLocationSearch(action.generation, revision, currentLocationDraftRevision,
            current, query, selectingWaypoint, holder, lineage)
        currentLocationSearchRevision = revision
        if (!currentLocationSearchFresh(search)) return
        searchButton.isEnabled = false
        if (!currentLocationSearchFresh(search)) return
        searchResults.removeAllViews()
        if (!currentLocationSearchFresh(search)) return
        statusView.text = "PHASE2 · 목적지 검색 중"
        if (!currentLocationSearchFresh(search)) return
        val restKey = CurrentLocationProviderConfiguration().restKey()
        if (!currentLocationSearchFresh(search)) return
        val original = WeakReference(this)
        val join = currentLocationBootstrap
        val transport = NativeCurrentLocationSearchTransport()
        if (!currentLocationSearchFresh(search)) return
        // Immutable exact process authority plus a weak original. The worker reads only the
        // two volatile revision identities, never Android/UI/host state or mutable action fields.
        val worker = Thread {
            val result = runCatching {
                if (!join.matches(search.generation) ||
                    original.get()?.currentLocationSearchRevision !== search.revision ||
                    original.get()?.currentLocationDraftRevision !== search.draft ||
                    !search.holder.matchesCurrent(search.lineage)) return@Thread
                // The snapshot above is only an early refusal. The one-shot execution
                // obligation commits under the same lock as canonical revocation, then
                // executes the provider outside that lock; it never returns an approval.
                search.dispatch.execute {
                    transport.search(search.query, search.location, restKey)
                } ?: return@Thread
            }
            try {
                val posted = android.os.Handler(Looper.getMainLooper()).post {
                    val host = original.get() ?: return@post
                    try { host.deliverCurrentLocationSearch(search, result) }
                    catch (failure: Throwable) {
                        if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                        host.denyCurrentLocationGeneration(search.generation)
                    }
                }
                if (!posted) original.get()?.denyCurrentLocationGeneration(search.generation)
            } catch (failure: Throwable) {
                if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                original.get()?.denyCurrentLocationGeneration(search.generation)
            }
        }
        try { worker.start() }
        catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            denyCurrentLocationGeneration(search.generation)
        }
    }

    private fun deliverCurrentLocationSearch(search: CurrentLocationSearch, result: Result<List<PlaceCandidate>>) {
        if (!currentLocationSearchFresh(search)) return
        result.onSuccess { candidates ->
            if (!currentLocationSearchFresh(search)) return@onSuccess
            statusView.text = if (candidates.isEmpty()) "검색 결과 없음" else "PHASE2 · 목적지 후보 ${candidates.size}개"
            if (!currentLocationSearchFresh(search)) return@onSuccess
            renderSearchCandidates(candidates, search)
        }.onFailure { error ->
            if (!currentLocationSearchFresh(search)) return@onFailure
            statusView.text = "목적지 검색 실패"
            if (!currentLocationSearchFresh(search)) return@onFailure
            locationView.text = error.message ?: error::class.java.simpleName
        }
        if (currentLocationSearchFresh(search)) updateInteractionState()
    }

    private fun renderSearchCandidates(candidates: List<PlaceCandidate>, search: CurrentLocationSearch) {
        if (!currentLocationSearchFresh(search)) return
        searchResults.removeAllViews()
        for ((index, candidate) in candidates.take(MAX_SEARCH_RESULTS).withIndex()) {
            if (!currentLocationSearchFresh(search)) return
            val button = Button(this)
            if (!currentLocationSearchFresh(search)) return
            button.isAllCaps = false
            if (!currentLocationSearchFresh(search)) return
            button.text = "${index + 1}. ${candidate.name}\n${candidate.roadAddress.ifBlank { candidate.address }}"
            if (!currentLocationSearchFresh(search)) return
            button.setOnClickListener {
                if (!currentLocationSearchFresh(search)) return@setOnClickListener
                searchResults.removeAllViews()
                if (!currentLocationSearchFresh(search)) return@setOnClickListener
                if (search.waypoint && currentLocationControls().waypoint) {
                    pendingWaypoint = candidate
                    selectingWaypoint = false
                    searchInput.setText("")
                    if (!currentLocationSearchFresh(search)) return@setOnClickListener
                    waypointButton.text = "경유지: ${candidate.name} · 눌러서 해제"
                    if (!currentLocationSearchFresh(search)) return@setOnClickListener
                    statusView.text = "PHASE2 · 경유지 저장됨 · 이제 최종 목적지를 검색하세요"
                } else {
                    searchInput.setText(candidate.name)
                    if (!currentLocationSearchFresh(search)) return@setOnClickListener
                    // Candidate selection does not grant the missing canonical start authority.
                    statusView.text = "목적지 선택됨 · 길안내 준비 필요"
                }
                if (!currentLocationSearchFresh(search)) return@setOnClickListener
                currentLocationDraftRevision = Any()
                currentLocationSearchRevision = null
            }
            if (!currentLocationSearchFresh(search)) return
            searchResults.addView(button)
        }
    }

    private fun startGuidanceToCandidate(candidate: PlaceCandidate, confirmedVoice: MvpVoiceLaunch? = null) {
        if (confirmedVoice != null && (!mvpVoiceLaunchFresh(confirmedVoice) || confirmedVoice.candidate !== candidate)) return
        val goalKatec = WGS84ToKATEC(candidate.longitude, candidate.latitude)
        val goalPoi = KNPOI(
            candidate.name,
            goalKatec.x.toInt(),
            goalKatec.y.toInt(),
            candidate.roadAddress.ifBlank { candidate.address },
        )

        val waypoint = if (confirmedVoice == null) pendingWaypoint else null
        val viaPois = waypoint?.let {
            val viaKatec = WGS84ToKATEC(it.longitude, it.latitude)
            mutableListOf(
                KNPOI(
                    it.name,
                    viaKatec.x.toInt(),
                    viaKatec.y.toInt(),
                    it.roadAddress.ifBlank { it.address },
                ),
            )
        }

        startGuidanceWithGoalPoi(
            destinationName = candidate.name,
            goalPoi = goalPoi,
            viaPois = viaPois,
            waypointName = waypoint?.name,
            confirmedVoice = confirmedVoice,
        )
    }

    private fun startDeterministicTestGuidance() {
        val goalPoi = KNPOI(
            "강남역 2호선 입구",
            TEST_GOAL_KATEC_X,
            TEST_GOAL_KATEC_Y,
            "강남역 2호선 입구",
        )
        startGuidanceWithGoalPoi("강남역", goalPoi)
    }

    private fun startGuidanceWithGoalPoi(
        destinationName: String,
        goalPoi: KNPOI,
        viaPois: MutableList<KNPOI>? = null,
        waypointName: String? = null,
        confirmedVoice: MvpVoiceLaunch? = null,
    ) {
        val current = confirmedVoice?.request?.context?.location ?: lastLocation
        val view = confirmedVoice?.request?.context?.target?.raw ?: naviView
        // Only the exact confirmed voice path gains canonical authority. Legacy callers
        // retain their old refusal gate, including the deterministic/manual button.
        val ready = if (confirmedVoice == null) sdkInitialized else
            mvpVoiceLaunchFresh(confirmedVoice) && currentLocationIdle()
        if (!ready || current == null || view == null) {
            statusView.text = "길안내 준비 필요"
            locationView.text = "카카오 지도와 현재 위치를 먼저 준비해 주세요."
            updateInteractionState()
            return
        }

        fun fresh() = confirmedVoice == null || mvpVoiceLaunchFresh(confirmedVoice)
        if (!fresh()) return
        val startKatec = WGS84ToKATEC(current.x, current.y)
        val startPoi = KNPOI(
            "현재 위치",
            startKatec.x.toInt(),
            startKatec.y.toInt(),
            "현재 위치",
        )

        if (!fresh()) return
        activeDestinationName = destinationName
        val selectedRoutePriority = currentRoutePriority
        val selectedRoutePriorityLabel = routePriorityLabel(selectedRoutePriority)
        val launchGeneration = activeGuidanceObservation.beginLaunch(
            goal = copyPoiObservation(goalPoi),
            orderedStops = viaPois?.map(::copyPoiObservation) ?: emptyList(),
            requestedRouteOptions = ActiveGuidanceRequestedRouteOptions(
                routePriority = selectedRoutePriority.toString(),
                routeAvoidOptions = TEST_AVOID_OPTIONS,
            ),
        )
        if (launchGeneration < 0L) {
            confirmedVoice?.let { retireMvpVoiceLaunch(it) }
            return
        }
        confirmedVoice?.observationGeneration = launchGeneration
        if (!fresh()) { confirmedVoice?.let { retireMvpVoiceLaunch(it) }; return }
        guidanceActive = false
        updateInteractionState()
        if (!fresh()) return

        statusView.text = if (waypointName != null) {
            "PHASE2 · " + selectedRoutePriorityLabel + " · 경유지 포함 경로 생성 중 · " + waypointName + " → " + destinationName
        } else {
            "PHASE2 · " + selectedRoutePriorityLabel + " · " + destinationName + " 경로 생성 중"
        }

        if (!fresh()) return
        val invokeTrip: () -> Unit = {
            KNSDK.makeTripWithStart(
                startPoi,
                goalPoi,
                viaPois,
                null,
            ) { tripError, trip ->
                runOnUiThread tripResult@{
                    if (!fresh()) { confirmedVoice?.let { retireMvpVoiceLaunch(it) }; return@tripResult }
                    if (tripError != null || trip == null) {
                        runOnUiThread {
                            if (!fresh()) { confirmedVoice?.let { retireMvpVoiceLaunch(it) }; return@runOnUiThread }
                            if (!activeGuidanceObservation.failPendingLaunch(launchGeneration)) {
                                Log.i(TAG, "Ignoring superseded trip failure generation=$launchGeneration")
                                return@runOnUiThread
                            }
                            confirmedVoice?.let { retireMvpVoiceLaunch(it) }
                            val code = tripError?.code?.toString() ?: "UNKNOWN"
                            val message = tripError?.msg ?: "KNTrip 생성 실패"
                            statusView.text = "경로 생성 실패 · $code"
                            locationView.text = message
                            guidanceActive = false
                            updateInteractionState()
                        }
                        return@tripResult
                    }
                    if (!activeGuidanceObservation.bindPendingTrip(launchGeneration, trip)) {
                        Log.i(TAG, "Ignoring superseded trip completion generation=$launchGeneration")
                        return@tripResult
                    }

                    confirmedVoice?.tripReference = trip
                    if (!fresh()) { confirmedVoice?.let { retireMvpVoiceLaunch(it) }; return@tripResult }
                    val routeOperation: () -> Unit = {
                        trip.routeWithPriority(
                            selectedRoutePriority,
                            TEST_AVOID_OPTIONS,
                        ) { routeError, routes ->
                            runOnUiThread {
                                if (!fresh()) { confirmedVoice?.let { retireMvpVoiceLaunch(it) }; return@runOnUiThread }
                                if (!activeGuidanceObservation.isCurrentPendingLaunch(launchGeneration, trip)) {
                                    Log.i(TAG, "Ignoring superseded route completion generation=$launchGeneration")
                                    return@runOnUiThread
                                }
                                if (routeError != null || routes.isNullOrEmpty()) {
                                    val code = routeError?.code?.toString() ?: "NO_ROUTE"
                                    val message = routeError?.msg ?: "사용 가능한 경로가 없습니다."
                                    statusView.text = "경로 요청 실패 · $code"
                                    locationView.text = message
                                    guidanceActive = false
                                    activeGuidanceObservation.failPendingLaunch(launchGeneration)
                                    confirmedVoice?.let { retireMvpVoiceLaunch(it) }
                                    updateInteractionState()
                                    return@runOnUiThread
                                }

                                if (!fresh()) return@runOnUiThread
                                val guidance = KNSDK.sharedGuidance()
                                if (!fresh()) return@runOnUiThread
                                if (guidance == null) {
                                    statusView.text = "길안내 시작 실패"
                                    locationView.text = "KNGuidance를 가져오지 못했습니다."
                                    guidanceActive = false
                                    activeGuidanceObservation.failPendingLaunch(launchGeneration)
                                    confirmedVoice?.let { retireMvpVoiceLaunch(it) }
                                    updateInteractionState()
                                    return@runOnUiThread
                                }

                                if (!fresh()) return@runOnUiThread
                                guidance.guideStateDelegate = this@MainActivity
                                if (!fresh()) return@runOnUiThread
                                guidance.locationGuideDelegate = this@MainActivity
                                if (!fresh()) return@runOnUiThread
                                guidance.routeGuideDelegate = this@MainActivity
                                if (!fresh()) return@runOnUiThread
                                guidance.safetyGuideDelegate = this@MainActivity
                                if (!fresh()) return@runOnUiThread
                                guidance.voiceGuideDelegate = this@MainActivity
                                if (!fresh()) return@runOnUiThread
                                guidance.citsGuideDelegate = this@MainActivity
                                if (!fresh()) return@runOnUiThread

                                guidanceActive = true
                                if (!fresh()) return@runOnUiThread
                                guideButton.text = "길안내 종료 · " + destinationName
                                if (waypointName != null) {
                                    pendingWaypoint = null
                                    selectingWaypoint = false
                                    waypointButton.text = "경유지 설정 테스트"
                                    Log.i(TAG, "Guidance started with waypoint=" + waypointName + " destination=" + destinationName)
                                }
                                updateInteractionState()

                                if (!fresh()) return@runOnUiThread
                                val primary = routes.first()
                                statusView.text = "PHASE2 · " + selectedRoutePriorityLabel + " · 실제 길안내 시작 준비"
                                locationView.text =
                                    (selectedRoutePriorityLabel + " · " + destinationName + " · %.1f km · 약 %d분").format(
                                        primary.totalDist / 1000.0,
                                        primary.totalTime / 60,
                                    )

                                if (!fresh()) return@runOnUiThread
                                val startResult = runCatching {
                                    if (!fresh()) throw IllegalStateException("MVP_ORIGINAL_LOST")
                                    if (safeDrivingAfterCancel) {
                                        Log.i(TAG, "Starting new destination from safe-driving mode")
                                        view.guideNewDestinations(
                                            trip,
                                            selectedRoutePriority,
                                            TEST_AVOID_OPTIONS,
                                        )
                                    } else {
                                        view.initWithGuidance(
                                            guidance,
                                            trip,
                                            selectedRoutePriority,
                                            TEST_AVOID_OPTIONS,
                                        )
                                    }
                                }

                                startResult.onSuccess {
                                    if (!fresh()) return@onSuccess
                                    safeDrivingAfterCancel = false
                                }.onFailure { error ->
                                    if (!fresh()) { confirmedVoice?.let { retireMvpVoiceLaunch(it) }; return@onFailure }
                                    if (!activeGuidanceObservation.failPendingLaunch(launchGeneration)) {
                                        Log.i(TAG, "Ignoring superseded guidance-start failure generation=$launchGeneration")
                                        return@onFailure
                                    }
                                    confirmedVoice?.let { retireMvpVoiceLaunch(it) }
                                    guidanceActive = false
                                    guideButton.text = "회귀 테스트 길안내 · 강남역"
                                    activeDestinationName = null
                                    statusView.text = "PHASE2 · 새 길안내 시작 실패"
                                    locationView.text = error.message ?: error::class.java.simpleName
                                    updateInteractionState()
                                    Log.e(TAG, "Guidance start failed", error)
                                }
                            }
                        }
                    }
                    if (confirmedVoice == null) routeOperation()
                    else confirmedVoice.request.context.holder.prepareDispatch(confirmedVoice.request.context.lineage).execute {
                        if (fresh()) routeOperation()
                    }
                }
            }
        }
        val worker = Thread {
            val result = runCatching {
                if (confirmedVoice == null) invokeTrip()
                else {
                    val request = confirmedVoice.request
                    if (mvpVoiceLaunchSlot !== confirmedVoice || !request.session.current() ||
                        !currentLocationBootstrap.matches(request.context.generation)) return@Thread
                    request.context.holder.prepareDispatch(request.context.lineage).execute {
                        request.session.launch { invokeTrip() }
                        Unit
                    }
                }
            }
            result.onFailure { failure ->
                if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                runOnUiThread {
                    if (confirmedVoice != null && !mvpVoiceLaunchFresh(confirmedVoice)) {
                        retireMvpVoiceLaunch(confirmedVoice)
                        return@runOnUiThread
                    }
                    if (!activeGuidanceObservation.failPendingLaunch(launchGeneration)) return@runOnUiThread
                    confirmedVoice?.let { retireMvpVoiceLaunch(it) }
                    guidanceActive = false
                    statusView.text = "경로 생성 실패 · 목적지를 다시 말씀해 주세요"
                    updateInteractionState()
                }
            }
        }
        try { worker.start() }
        catch (failure: Throwable) {
            if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
            confirmedVoice?.let { retireMvpVoiceLaunch(it) }
            activeGuidanceObservation.failPendingLaunch(launchGeneration)
        }
    }

    override fun guidanceGuideStarted(guidance: KNGuidance) {
        if (!activeGuidanceCallbackBridge.guidanceStartedEvent(
                { readActiveGuidanceObservation(guidance) },
                { naviView?.guidanceGuideStarted(guidance) },
            )
        ) {
            Log.w(TAG, "Guidance start was not associated with the current app-local launch generation")
            return
        }
        statusView.text = "길안내 시작됨 · " + (activeDestinationName ?: "목적지")
        runOnUiThread { conversationGuidanceDidStart(); updateInteractionState() }
    }

    override fun guidanceCheckingRouteChange(guidance: KNGuidance) {
        activeGuidanceCallbackBridge.routeEvent("ROUTE_CHECK_BEGIN") {
            naviView?.guidanceCheckingRouteChange(guidance)
        }
        statusView.text = "PHASE2 · 경로 재탐색 확인 중"
        Log.i(TAG, "Guidance checking route change")
    }

    override fun guidanceRouteUnchanged(guidance: KNGuidance) {
        activeGuidanceCallbackBridge.routeEvent("ROUTE_CHECK_UNCHANGED") {
            naviView?.guidanceRouteUnchanged(guidance)
        }
        statusView.text = "PHASE2 · 기존 경로 유지"
        Log.i(TAG, "Guidance route unchanged")
    }

    override fun guidanceRouteUnchangedWithError(guidance: KNGuidance, error: KNError) {
        activeGuidanceCallbackBridge.routeEvent("ROUTE_CHECK_ERROR") {
            naviView?.guidanceRouteUnchangedWithError(guidance, error)
        }
        statusView.text = "PHASE2 · 경로 재탐색 실패 · " + error.code
        Log.w(TAG, "Guidance route unchanged with error code=" + error.code + " message=" + error.msg)
    }

    override fun guidanceOutOfRoute(guidance: KNGuidance) {
        activeGuidanceCallbackBridge.routeEvent("OUT_OF_ROUTE") {
            naviView?.guidanceOutOfRoute(guidance)
        }
        statusView.text = "PHASE2 · 경로 이탈 감지 · 재탐색 대기"
        Log.i(TAG, "Guidance out of route")
    }

    override fun guidanceRouteChanged(
        guidance: KNGuidance,
        fromRoute: KNRoute,
        fromLocation: KNLocation,
        toRoute: KNRoute,
        toLocation: KNLocation,
        changeReason: KNGuideRouteChangeReason,
    ) {
        activeGuidanceCallbackBridge.routeEvent("ROUTE_CHANGED") {
            naviView?.guidanceRouteChanged(guidance)
        }
        statusView.text = "PHASE2 · 경로 재탐색 적용됨"
        Log.i(TAG, "Guidance route changed reason=" + changeReason)
    }

    override fun guidanceDidUpdateIndoorRoute(
        guidance: KNGuidance,
        route: KNRoute?,
    ) {
        activeGuidanceCallbackBridge.routeEvent("INDOOR_ROUTE_UPDATED") {
            naviView?.guidanceDidUpdateIndoorRoute(guidance, route)
        }
    }

    override fun guidanceGuideEnded(guidance: KNGuidance) {
        activeGuidanceCallbackBridge.guidanceEndedEvent("GUIDANCE_STOP") {
            naviView?.guidanceGuideEnded(guidance)
        }
        resetGuidanceState("PHASE2 · 길안내 종료")
    }

    override fun guidanceDidUpdateRoutes(
        guidance: KNGuidance,
        routes: List<KNRoute>,
        multiRouteInfo: KNMultiRouteInfo?,
    ) {
        activeGuidanceCallbackBridge.routeEvent("ROUTES_UPDATED") {
            naviView?.guidanceDidUpdateRoutes(guidance, routes, multiRouteInfo)
        }
    }

    override fun guidanceDidUpdateLocation(
        guidance: KNGuidance,
        locationGuide: KNGuide_Location,
    ) {
        activeGuidanceCallbackBridge.locationEvent({ copyLocationObservation(locationGuide) }) {
            naviView?.guidanceDidUpdateLocation(guidance, locationGuide)
        }
    }

    override fun guidanceDidUpdateRouteGuide(
        guidance: KNGuidance,
        routeGuide: KNGuide_Route,
    ) {
        activeGuidanceCallbackBridge.progressEvent {
            naviView?.guidanceDidUpdateRouteGuide(guidance, routeGuide)
        }
    }

    override fun guidanceDidUpdateSafetyGuide(
        guidance: KNGuidance,
        safetyGuide: KNGuide_Safety?,
    ) {
        naviView?.guidanceDidUpdateSafetyGuide(guidance, safetyGuide)
    }

    override fun guidanceDidUpdateAroundSafeties(
        guidance: KNGuidance,
        safeties: List<KNSafety>?,
    ) {
        naviView?.guidanceDidUpdateAroundSafeties(guidance, safeties)
    }

    override fun shouldPlayVoiceGuide(
        guidance: KNGuidance,
        voiceGuide: KNGuide_Voice,
        newData: MutableList<ByteArray>,
    ): Boolean =
        naviView?.shouldPlayVoiceGuide(guidance, voiceGuide, newData) ?: true

    override fun willPlayVoiceGuide(
        guidance: KNGuidance,
        voiceGuide: KNGuide_Voice,
    ) {
        navigationVoiceActive = true
        handsFreeNavigationStarted()

        if (textToSpeech?.isSpeaking == true) {
            textToSpeech?.stop()
            abandonAsraTtsAudioFocus()
            currentVoiceUtteranceId = null
            voiceView.text = "ASRA TTS: 내비 안내 우선으로 중단됨"
            Log.i(TAG, "ASRA TTS stopped for navigation voice")
        }

        voiceCancelledForNavigation = true
        speechRecognizer?.cancel()
        if (::voiceButton.isInitialized) {
            voiceButton.isEnabled = false
        }

        statusView.text = "PHASE3 · 내비 음성 우선"
        naviView?.willPlayVoiceGuide(guidance, voiceGuide)
    }

    override fun didFinishPlayVoiceGuide(
        guidance: KNGuidance,
        voiceGuide: KNGuide_Voice,
    ) {
        naviView?.didFinishPlayVoiceGuide(guidance, voiceGuide)
        navigationVoiceActive = false
        voiceCancelledForNavigation = false
        if (::voiceButton.isInitialized) {
            voiceButton.isEnabled = true
        }
        statusView.text = "PHASE3 · 내비 음성 종료 · ASRA 음성 사용 가능"
        handsFreeNavigationFinished()
    }

    override fun didUpdateCitsGuide(
        guidance: KNGuidance,
        citsGuide: KNGuide_Cits,
    ) {
        naviView?.didUpdateCitsGuide(guidance, citsGuide)
    }

    private fun showError(message: String) {
        statusView.text = "위치 확인 필요"
        locationView.text = message
        Log.w(TAG, "Location request did not complete")
    }

    /** D313 immutable prepared vendor values only; no host, request, authority or callback. */
    private class DormantCanonicalSdkInitArguments(
        val appKey: String, val clientVersion: String, val csId: String?,
        val appUserId: String, val language: KNLanguageType,
    )

    private enum class DormantCanonicalSdkInitResult {
        NOT_ACCEPTED, PRECHECK_REFUSED, PRESENTATION_REFUSED, PROVENANCE_REFUSED,
        CURRENT, BLOCKED, CLOSED_NO_ENTRY, OPEN_REFUSED, VENDOR_THROWN, VENDOR_RETURNED,
    }

    /** Invocation-local external expression only; production has no pre-entry external work. */
    private interface DormantCanonicalSdkInitTransport {
        fun invoke(arguments: DormantCanonicalSdkInitArguments, completion: (KNError?) -> Unit)
    }

    private class NativeDormantCanonicalSdkInitTransport : DormantCanonicalSdkInitTransport {
        override fun invoke(arguments: DormantCanonicalSdkInitArguments, completion: (KNError?) -> Unit) {
            KNSDK.initializeWithAppKey(
                aAppKey = arguments.appKey,
                aClientVersion = arguments.clientVersion,
                aCsId = arguments.csId,
                aAppUserId = arguments.appUserId,
                aLangType = arguments.language,
                aCompletion = completion,
            )
        }
    }

    /** Explicit callback object retains only this process-only port, never its evaluator. */
    private class DormantCanonicalSdkInitCompletion(
        private val port: LegacySdkInitMediationSupport.CompletionPort,
    ) : (KNError?) -> Unit {
        override fun invoke(error: KNError?) {
            if (error == null) port.success() else port.failure()
        }
    }

    private fun createDormantCanonicalSdkInitCompletion(
        port: LegacySdkInitMediationSupport.CompletionPort,
    ): (KNError?) -> Unit = DormantCanonicalSdkInitCompletion(port)

    /** Actual Android/config preparation; absent permission/key creates no request interval. */
    private fun prepareDormantCanonicalSdkInitArguments(): DormantCanonicalSdkInitArguments? {
        if (!hasFineLocationPermission()) return null
        val key = BuildConfig.KAKAO_NATIVE_APP_KEY.trim()
        if (key.isEmpty()) return null
        return DormantCanonicalSdkInitArguments(key, BuildConfig.VERSION_NAME, null,
            BuildConfig.KAKAO_USER_KEY, KNLanguageType.KNLanguageType_KOREAN)
    }

    private fun dormantCanonicalSdkInitOriginal(
        context: LegacyGuidanceProcessContext, bundle: OriginalAViewOwnerBundle,
        observation: ActiveGuidanceObservationState,
    ): Boolean = genuineLifecycleOriginal(bundle) && bundle.context === context &&
        bundle.custody.context === context && activeGuidanceObservation === observation

    /** Actual main/no-inherited-O gate returns before the fresh host-only H check. */
    private fun dormantCanonicalSdkInitHostCurrent(
        context: LegacyGuidanceProcessContext, bundle: OriginalAViewOwnerBundle,
        observation: ActiveGuidanceObservationState,
    ): Boolean {
        if (!dormantCanonicalSdkInitOriginal(context, bundle, observation) ||
            Thread.holdsLock(observation)) return false
        return context.hostOwner.effectAtDelivery(bundle.custody.generation, null, null,
            this, observation) == LegacyHostGeneration.Effect.CURRENT
    }

    /**
     * Prepared private invocation, product live caller0. Native caller fixes P to X.lineageHolder;
     * deterministic fixtures supply the same actual support (optionally a real-method spy).
     * Permission getters precede fresh local gates. No support/transport/arguments are retained.
     */
    private fun evaluateDormantOriginalACanonicalSdkInit(
        context: LegacyGuidanceProcessContext,
        owner: LegacySdkNoVendorEntryProvenance,
        bundle: OriginalAViewOwnerBundle,
        arguments: DormantCanonicalSdkInitArguments,
        support: LegacySdkInitMediationSupport,
        transport: DormantCanonicalSdkInitTransport,
    ): DormantCanonicalSdkInitResult {
        val observation = activeGuidanceObservation
        if (!dormantCanonicalSdkInitOriginal(context, bundle, observation))
            return DormantCanonicalSdkInitResult.NOT_ACCEPTED
        if (!dormantCanonicalSdkInitHostCurrent(context, bundle, observation) ||
            arguments.appKey.isBlank() || !hasFineLocationPermission() ||
            !dormantCanonicalSdkInitHostCurrent(context, bundle, observation))
            return DormantCanonicalSdkInitResult.PRECHECK_REFUSED
        val presentation = bundle.presentation
        val custody = bundle.custody
        val r = presentation.begin() ?: return DormantCanonicalSdkInitResult.PRESENTATION_REFUSED
        try {
            fun requestFresh(): Boolean = arguments.appKey.isNotEmpty() &&
                hasFineLocationPermission() &&
                dormantCanonicalSdkInitHostCurrent(context, bundle, observation) &&
                presentation.matches(r, custody, this, observation) &&
                dormantCanonicalSdkInitHostCurrent(context, bundle, observation)

            if (!requestFresh()) return DormantCanonicalSdkInitResult.PRESENTATION_REFUSED
            val wrapper = originalANoVendorEntryBootstrapLeaseSlot
            if (wrapper != null) {
                if (!matchesDormantOriginalANoVendorEntryBootstrap(context, owner, bundle, wrapper))
                    return DormantCanonicalSdkInitResult.PROVENANCE_REFUSED
            } else if (!owner.isSpent()) return DormantCanonicalSdkInitResult.PROVENANCE_REFUSED

            // All preparation/classification/R/permission/H work has returned before this segment.
            if (!requestFresh()) return DormantCanonicalSdkInitResult.PRESENTATION_REFUSED
            val decision = if (wrapper != null) {
                if (!spendDormantOriginalANoVendorEntryBootstrap(context, owner, bundle, wrapper))
                    return DormantCanonicalSdkInitResult.PROVENANCE_REFUSED
                support.ensure() // NEXT operation after successful spend; no getter/core/effect gap.
            } else {
                support.ensure() // Absorbing SPENT, with the same fresh request/original/H gates.
            }
            return when (decision) {
                is LegacySdkInitMediationSupport.EnsureResult.Current ->
                    DormantCanonicalSdkInitResult.CURRENT
                LegacySdkInitMediationSupport.EnsureResult.Blocked ->
                    DormantCanonicalSdkInitResult.BLOCKED
                is LegacySdkInitMediationSupport.EnsureResult.Admitted -> {
                    val admission = decision.admission
                    // No expression entered and no callback created/escaped while PRE_ENTRY.
                    val mayOpen = try {
                        requestFresh()
                    } catch (failure: Throwable) {
                        if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                        admission.closeNoEntry() // Ordinary final preparation failed before entry/escape.
                        throw failure
                    }
                    if (!mayOpen) {
                        admission.closeNoEntry()
                        DormantCanonicalSdkInitResult.CLOSED_NO_ENTRY
                    } else {
                        val opened = admission.openInvocation()
                        if (opened !is LegacySdkInitMediationSupport.OpenResult.Opened)
                            DormantCanonicalSdkInitResult.OPEN_REFUSED
                        else {
                            val invocation = opened.invocation
                            val completion = createDormantCanonicalSdkInitCompletion(invocation.completionPort)
                            // This try classifies ONLY the trusted external expression/binding call.
                            try {
                                transport.invoke(arguments, completion)
                            } catch (failure: Throwable) {
                                if (failure is VirtualMachineError || failure is ThreadDeath) throw failure
                                invocation.recordThrown()
                                return DormantCanonicalSdkInitResult.VENDOR_THROWN
                            }
                            // Outside the vendor catch: local report failure is never vendor-thrown.
                            invocation.recordReturned()
                            DormantCanonicalSdkInitResult.VENDOR_RETURNED
                        }
                    }
                }
            }
        } finally {
            presentation.retireExact(r) // All accepted-r exits; stale cleanup preserves a successor.
        }
    }

    /** Dormant Android entry only. No lifecycle/UI/raw trigger calls this preparation/evaluator. */
    private fun initializeDormantOriginalACanonicalSdk(
        context: LegacyGuidanceProcessContext, bundle: OriginalAViewOwnerBundle,
    ): DormantCanonicalSdkInitResult {
        val observation = activeGuidanceObservation
        if (!dormantCanonicalSdkInitOriginal(context, bundle, observation))
            return DormantCanonicalSdkInitResult.NOT_ACCEPTED
        if (!dormantCanonicalSdkInitHostCurrent(context, bundle, observation))
            return DormantCanonicalSdkInitResult.PRECHECK_REFUSED
        val arguments = prepareDormantCanonicalSdkInitArguments()
            ?: return DormantCanonicalSdkInitResult.PRECHECK_REFUSED
        val support = LegacySdkInitMediationSupport(context.lineageHolder)
        val transport = NativeDormantCanonicalSdkInitTransport()
        val owner = noVendorEntryProcessProvenance
        return evaluateDormantOriginalACanonicalSdkInit(context, owner, bundle, arguments, support, transport)
    }

    /** D307 dormant per-original-A composition. The process owner never retains this graph. */
    private class OriginalANoVendorEntryBootstrapLease(
        val owner: LegacySdkNoVendorEntryProvenance,
        val lease: LegacySdkNoVendorEntryProvenance.Lease,
        val bundle: OriginalAViewOwnerBundle,
        val scope: NoVendorEntryBootstrap,
    )
    private var originalANoVendorEntryBootstrapLeaseSlot: OriginalANoVendorEntryBootstrapLease? = null

    /**
     * Product caller0. Trusted future post-super placement supplies canonical X and the stable
     * companion owner; deterministic tests supply isolated X/owner. Never issue after raw history.
     */
    private fun issueDormantOriginalANoVendorEntryBootstrap(
        context: LegacyGuidanceProcessContext,
        owner: LegacySdkNoVendorEntryProvenance,
        bundle: OriginalAViewOwnerBundle,
    ): OriginalANoVendorEntryBootstrapLease? {
        if (!genuineLifecycleOriginal(bundle) || bundle.context !== context ||
            originalANoVendorEntryBootstrapLeaseSlot != null) return null
        // Issuance belongs to fresh bundle publication, not a later resumed/lost H interval.
        val host = bundle.custody.generation.inspect()
        if (host.released || host.state != LegacyHostGeneration.State.ATTACHED_INACTIVE ||
            host.clearingCompleted) return null
        val lease = owner.grant() ?: return null
        // Allocation escape remains fail-closed/leased; no replacement owner or reset fallback.
        val scope = NoVendorEntryBootstrap(bundle)
        val wrapper = OriginalANoVendorEntryBootstrapLease(owner, lease, bundle, scope)
        originalANoVendorEntryBootstrapLeaseSlot = wrapper
        return wrapper
    }

    private fun matchesDormantOriginalANoVendorEntryBootstrap(
        context: LegacyGuidanceProcessContext,
        owner: LegacySdkNoVendorEntryProvenance,
        bundle: OriginalAViewOwnerBundle,
        wrapper: OriginalANoVendorEntryBootstrapLease,
    ): Boolean = genuineLifecycleOriginal(bundle) && bundle.context === context &&
        originalANoVendorEntryBootstrapLeaseSlot === wrapper && wrapper.bundle === bundle &&
        wrapper.owner === owner && wrapper.scope.matches(bundle) && owner.owns(wrapper.lease)

    /** Same unspent scope across genuine events/delays; this method never mints another scope. */
    private fun scopeDormantOriginalANoVendorEntryBootstrap(
        context: LegacyGuidanceProcessContext,
        owner: LegacySdkNoVendorEntryProvenance,
        bundle: OriginalAViewOwnerBundle,
        wrapper: OriginalANoVendorEntryBootstrapLease,
    ): NoVendorEntryBootstrap? {
        if (!matchesDormantOriginalANoVendorEntryBootstrap(context, owner, bundle, wrapper)) return null
        val host = bundle.custody.generation.inspect()
        return if (host.released || host.state == LegacyHostGeneration.State.INVALIDATED) null
            else wrapper.scope
    }

    /**
     * Product caller0; ends BEFORE ensure. Caller must finish permission/key/argument prechecks.
     * Fresh H CURRENT is rechecked here; no init, UI, callback or external seam in the local segment.
     */
    private fun spendDormantOriginalANoVendorEntryBootstrap(
        context: LegacyGuidanceProcessContext,
        owner: LegacySdkNoVendorEntryProvenance,
        bundle: OriginalAViewOwnerBundle,
        wrapper: OriginalANoVendorEntryBootstrapLease,
    ): Boolean {
        if (!matchesDormantOriginalANoVendorEntryBootstrap(context, owner, bundle, wrapper)) return false
        val observation = activeGuidanceObservation
        if (Thread.holdsLock(observation)) return false
        if (context.hostOwner.effectAtDelivery(bundle.custody.generation, null, null, this, observation)
            != LegacyHostGeneration.Effect.CURRENT) return false
        if (!matchesDormantOriginalANoVendorEntryBootstrap(context, owner, bundle, wrapper)) return false
        wrapper.scope.revoke()
        if (originalANoVendorEntryBootstrapLeaseSlot !== wrapper) return false
        originalANoVendorEntryBootstrapLeaseSlot = null
        return owner.spend(wrapper.lease) // Owner lock returns before any future ordinary ensure.
    }

    /**
     * Product caller0. Only after returned original permanent F/H loss and lifecycle terminal work.
     * This is not H.release, a cleanup receipt, holder inference, temporary loss or post-spend reset.
     */
    private fun releaseDormantOriginalANoVendorEntryBootstrapAfterPermanentLoss(
        context: LegacyGuidanceProcessContext,
        owner: LegacySdkNoVendorEntryProvenance,
        bundle: OriginalAViewOwnerBundle,
        wrapper: OriginalANoVendorEntryBootstrapLease,
    ): Boolean {
        if (!matchesDormantOriginalANoVendorEntryBootstrap(context, owner, bundle, wrapper) ||
            genuineLifecycleTurnSlot != null) return false
        val host = bundle.custody.generation.inspect()
        if (host.released || host.state != LegacyHostGeneration.State.INVALIDATED) return false
        if (!matchesDormantOriginalANoVendorEntryBootstrap(context, owner, bundle, wrapper)) return false
        wrapper.scope.revoke()
        if (originalANoVendorEntryBootstrapLeaseSlot !== wrapper) return false
        originalANoVendorEntryBootstrapLeaseSlot = null
        return owner.release(wrapper.lease)
    }

    private fun nanosToMillis(nanos: Long): Long =
        (nanos / 1_000_000L).coerceAtLeast(0L)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        /** Dormant stable process storage only; no live issuer uses it and no reset exists. */
        private val noVendorEntryProcessProvenance by lazy { LegacySdkNoVendorEntryProvenance() }
        private const val TAG = "ASRA.Lifecycle"
        private const val LOCATION_PERMISSION_REQUEST = 1001
        private const val MICROPHONE_PERMISSION_REQUEST = 1002
        private const val TEST_GOAL_KATEC_X = 314217
        private const val TEST_GOAL_KATEC_Y = 544415
        private val TEST_ROUTE_PRIORITY = KNRoutePriority.KNRoutePriority_Recommand
        private const val TEST_AVOID_OPTIONS = 0
        private const val KNSDK_PINNED_VERSION = "1.12.8-hotfix02"
        private const val MAX_SEARCH_RESULTS = 5
        private const val G4_SAMPLE_KATEC_X = 314872
        private const val G4_SAMPLE_KATEC_Y = 544012
        private const val G4_SAMPLE_NAME = "서광주유소"
        private const val G4_SAMPLE_LOT_ADDRESS = "서울 강남구 역삼동 834-47"
        private const val G4_SAMPLE_ROAD_ADDRESS = "서울 강남구 역삼로 142"
        private const val G4_AROUND_HALF_SPAN_M = 3000
        private const val G6_SYNTHETIC_START_KATEC_X = 315509
        private const val G6_SYNTHETIC_START_KATEC_Y = 543629
        private const val PHASE5_TOILET_PRIMARY_RADIUS_METERS = 5_000
        private const val PHASE5_TOILET_FALLBACK_RADIUS_METERS = 10_000
        private const val PHASE5_TOILET_MAX_CANDIDATES = 15
        private const val PHASE5_TOILET_OFFICIAL_MAX_ROWS = 40
        private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss")
    }

    /** Dormant, fixed original-A port. Only a trusted same-call assembly owner may construct it. */
    private class LegacyGuidanceOriginalAPort(
        private val original: MainActivity,
        private val pair: OriginalPair,
    ) : LegacyGuidanceHostIngress.OriginalAPort {
        private var pendingWillRevision: VoiceRevision? = null

        override fun isOnOriginalLane(): Boolean = try {
            val main = Looper.getMainLooper()
            main != null && Looper.myLooper() === main
        } catch (_: Exception) { false }

        override fun readInstalledDelegateForRecovery(originalGuidance: Any,
            slot: LegacyGuidanceDelegateEpoch.Slot) =
            LegacyGuidanceSdkRecovery.read(originalGuidance, slot)

        override fun makeExactRecoveredCleanupPort(originalGuidance: Any, candidate: Any,
            exactBinding: LegacyGuidanceFirstStartAssociation.Binding,
            exactProxyKey: LegacyGuidanceHostIngress.ProxyKey):
            LegacyGuidanceDelegateSlots.SlotPort? =
            LegacyGuidanceSdkRecovery.makePort(originalGuidance, candidate, exactBinding, exactProxyKey)

        override fun prepareExactInit(view: Any, guidance: Any, trip: Any,
                                      options: ActiveGuidanceRequestedRouteOptions,
                                      binding: LegacyGuidanceFirstStartAssociation.Binding):
            LegacyGuidanceHostIngress.InitPlan? =
            LegacyGuidanceSdkInitEntry.prepare(view, guidance, trip, options, binding)

        override fun matchesLocal(host: Any, owner: ActiveGuidanceObservationState,
                                  view: Any, trip: Any, endpoint: LegacyGuidanceHostIngress?,
                                  key: LegacyGuidancePreparedEvidence.RawCaptureKey): Boolean =
            host === original && owner === original.activeGuidanceObservation &&
                original.originalPairSlot === pair && key === pair.key &&
                pair.view.get() === view && pair.trip.get() === trip &&
                original.naviView === view && original.endpointPublicationSlot === endpoint

        override fun launchProducerCurrent(key: LegacyGuidancePreparedEvidence.RawCaptureKey,
                                           root: AppWideFactoryAdmission.LegacyRoot,
                                           claim: LegacyHostGeneration.LaunchClaim, trip: Any,
                                           mode: LegacyGuidanceOwnership.Mode): Boolean {
            val scope = original.acceptedProducerSlot
            return scope != null && scope.active && scope.pair === pair &&
                original.originalPairSlot === pair && key === pair.key &&
                root === pair.root && claim === pair.claim && trip === pair.trip.get() &&
                mode == pair.mode
        }

        override fun parentMatches(view: Any): Boolean =
            view === pair.view.get() && (view as? KNNaviView)?.parent === original.canvasHost

        override fun publishExact(endpoint: LegacyGuidanceHostIngress,
                                  key: LegacyGuidancePreparedEvidence.RawCaptureKey): Boolean {
            if (!isOnOriginalLane() || original.originalPairSlot !== pair || key !== pair.key ||
                original.endpointPublicationSlot != null) return false
            val scope = original.acceptedProducerSlot
            if (scope == null || scope.pair !== pair || !scope.active || !scope.composing ||
                pair.view.get() !== original.naviView || pair.trip.get() == null ||
                !pair.markPublished(endpoint)) return false
            original.endpointPublicationSlot = endpoint
            return true
        }

        override fun dropExact(endpoint: LegacyGuidanceHostIngress): Boolean {
            val barrier = original.oldCustodyRetirementBarrier
            val exactDebt = barrier?.ticket?.pair === pair && barrier?.ticket?.endpoint === endpoint
            if (!isOnOriginalLane() || original.endpointPublicationSlot !== endpoint) {
                if (exactDebt) barrier!!.drop = OldDropOutcome.REFUSED
                return false
            }
            original.endpointPublicationSlot = null
            if (original.originalPairSlot === pair) original.originalPairSlot = null
            if (original.acceptedProducerSlot?.pair === pair) original.acceptedProducerSlot = null
            pendingWillRevision = null
            if (exactDebt) barrier!!.drop = OldDropOutcome.EXACT_DROPPED
            return true
        }

        // Inline seam blocks are invoked immediately, never stored or handed to an async caller.
        private fun gate(cp: LegacyGuidanceHostIngress.Checkpoint, revision: VoiceRevision? = null) {
            if (!cp.valid()) throw OriginalPortAbort()
            val w = pair.view.get()
            if (w == null || original.originalPairSlot !== pair || original.naviView !== w ||
                (revision != null && original.currentVoiceRevision !== revision)) throw OriginalPortAbort()
        }

        private inline fun <T> seam(cp: LegacyGuidanceHostIngress.Checkpoint,
                                    operation: () -> T): T {
            gate(cp)
            val value = operation()
            gate(cp)
            return value
        }

        private inline fun <T> viewCall(cp: LegacyGuidanceHostIngress.Checkpoint,
                                        revision: VoiceRevision? = null,
                                        operation: (KNNaviView) -> T): T {
            gate(cp, revision)
            val w = pair.view.get() ?: throw OriginalPortAbort()
            if (original.naviView !== w) throw OriginalPortAbort()
            val result = operation(w)
            gate(cp, revision)
            return result
        }

        private fun <T : Any> value(x: T) = ActiveGuidanceRead.value(x)
        private fun <T : Any> nullable(x: T?): ActiveGuidanceRead<T> =
            if (x == null) ActiveGuidanceRead.sdkNull() else value(x)
        private fun <T : Any> missing(): ActiveGuidanceRead<T> = ActiveGuidanceRead.sdkNull()

        private fun poiCopy(poi: KNPOI, cp: LegacyGuidanceHostIngress.Checkpoint): ActiveGuidancePoiObservation {
            val pos = seam(cp) { poi.pos } ?: throw OriginalPortAbort()
            val x = seam(cp) { pos.x }
            val y = seam(cp) { pos.y }
            val id = seam(cp) { poi.poiId }
            val rp = seam(cp) { poi.rpFlag }
            val link = seam(cp) { poi.linkFilterType }
            val linkText = seam(cp) { link.toString() }
            val destination = seam(cp) { poi.destinationType }
            val destinationText = seam(cp) { destination.toString() }
            val indoor = seam(cp) { poi.indoorInfo }
            if (indoor != null) throw OriginalPortAbort()
            return ActiveGuidancePoiObservation(value(x), value(y), nullable(id), nullable(rp),
                value(linkText), value(destinationText), ActiveGuidanceTargetExtensionState.SDK_NULL)
        }

        override fun readStart(g: Any, checkpoint: LegacyGuidanceHostIngress.Checkpoint):
            ActiveGuidanceSdkObservation? = try {
            gate(checkpoint)
            val guidance = g as? KNGuidance ?: throw OriginalPortAbort()
            val expected = pair.trip.get() ?: throw OriginalPortAbort()
            val trip = seam(checkpoint) { guidance.trip } ?: throw OriginalPortAbort()
            if (trip !== expected) throw OriginalPortAbort()
            val goal = seam(checkpoint) { trip.goal } ?: throw OriginalPortAbort()
            val goalCopy = poiCopy(goal, checkpoint)
            val viaSource = seam(checkpoint) { trip.vias }
            val vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>> =
                if (viaSource == null) missing() else {
                    val copied = ArrayList<ActiveGuidancePoiObservation>()
                    val iterator = seam(checkpoint) { viaSource.iterator() }
                    while (seam(checkpoint) { iterator.hasNext() }) {
                        copied.add(poiCopy(seam(checkpoint) { iterator.next() }, checkpoint))
                    }
                    value(copied.toList())
                }
            val routeSource = seam(checkpoint) { guidance.routesOnGuide }
            val route = if (routeSource == null) null else {
                val iterator = seam(checkpoint) { routeSource.iterator() }
                if (seam(checkpoint) { iterator.hasNext() }) seam(checkpoint) { iterator.next() } else null
            }
            val config = seam(checkpoint) { trip.routeConfig }
            val projection: ActiveGuidanceRead<ActiveGuidanceRouteConfigurationProjection> =
                if (config == null) missing() else {
                    val freight = seam(checkpoint) { config.freightOption }
                    val autonomous = seam(checkpoint) { config.autonomousDrivingOption }
                    val preferred = seam(checkpoint) { config.preferredRouteOption }
                    val car = seam(checkpoint) { config.carType }
                    val carText = seam(checkpoint) { car.toString() }
                    val fuel = seam(checkpoint) { config.fuel }
                    val fuelText = seam(checkpoint) { fuel.toString() }
                    val hipass = seam(checkpoint) { config.useHipass }
                    val usage = seam(checkpoint) { config.usage }
                    val usageText = seam(checkpoint) { usage.toString() }
                    val width = seam(checkpoint) { config.carWidth }
                    val height = seam(checkpoint) { config.carHeight }
                    val length = seam(checkpoint) { config.carLength }
                    val weight = seam(checkpoint) { config.carWeight }
                    val avoidTurn = if (freight == null) missing<Boolean>() else value(seam(checkpoint) { freight.avoidUTurn })
                    val avoidLane = if (freight == null) missing<Int>() else value(seam(checkpoint) { freight.avoidLaneCnt })
                    val avoidWater = if (freight == null) missing<Boolean>() else value(seam(checkpoint) { freight.avoidWaterProtection })
                    val avoidCity: ActiveGuidanceRead<String> = if (freight == null) missing() else {
                        val city = seam(checkpoint) { freight.avoidCityRestriction }
                        value(seam(checkpoint) { city.toString() })
                    }
                    val autonomousLink = if (autonomous == null) missing<Boolean>() else value(seam(checkpoint) { autonomous.useAutonomousDrivingLink })
                    val autonomousOdd = if (autonomous == null) missing<Int>() else value(seam(checkpoint) { autonomous.oddId })
                    val preferredType: ActiveGuidanceRead<String> = if (preferred == null) missing() else {
                        val type = seam(checkpoint) { preferred.predefinedOptionType }
                        value(seam(checkpoint) { type.toString() })
                    }
                    val preferredExtra = if (preferred == null) missing<String>() else nullable(seam(checkpoint) { preferred.predefinedOptionExtra })
                    value(ActiveGuidanceRouteConfigurationProjection(
                        carType = value(carText), fuel = value(fuelText), useHipass = value(hipass),
                        usage = value(usageText), carWidth = value(width), carHeight = value(height),
                        carLength = value(length), carWeight = value(weight),
                        freightOption = nullable(freight?.let { true }),
                        freightAvoidUTurn = avoidTurn, freightAvoidLaneCnt = avoidLane,
                        freightAvoidWaterProtection = avoidWater, freightAvoidCityRestriction = avoidCity,
                        autonomousDrivingOption = nullable(autonomous?.let { true }),
                        autonomousUseAutonomousDrivingLink = autonomousLink, autonomousOddId = autonomousOdd,
                        preferredRouteOption = nullable(preferred?.let { true }),
                        preferredPredefinedOptionType = preferredType,
                        preferredPredefinedOptionExtra = preferredExtra,
                    ))
                }
            val multi = value(seam(checkpoint) { trip.useMultiRoute })
            val priority = if (route == null) missing() else {
                val raw = seam(checkpoint) { route.priority }
                value(seam(checkpoint) { raw.toString() })
            }
            val avoid: ActiveGuidanceRead<Int> =
                if (route == null) missing() else nullable(seam(checkpoint) { route.avoidOptions })
            val again = seam(checkpoint) { guidance.trip }
            if (again !== expected) throw OriginalPortAbort()
            gate(checkpoint)
            ActiveGuidanceSdkObservation(
                guidanceStateAvailable = false, tripPresent = true,
                tripReadState = ActiveGuidanceReadState.VALUE, tripLocalReference = trip,
                goal = value(goalCopy), vias = vias, passedVias = ActiveGuidanceRead.unsupported(),
                routePresent = false, routeLocalReference = null,
                rawRouteReferences = ActiveGuidanceRead.unsupported(), routeKeyPresent = false,
                configuration = ActiveGuidanceConfigurationObservation(projection, multi, priority, avoid),
                remainDist = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.UNSUPPORTED,
                    unavailableReason = "OMITTED_FIRST_ASSOCIATION"),
                remainTime = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.UNSUPPORTED,
                    unavailableReason = "OMITTED_FIRST_ASSOCIATION"),
            )
        } catch (_: Exception) { null }

        override fun readLocation(payload: Any, checkpoint: LegacyGuidanceHostIngress.Checkpoint):
            ActiveGuidanceLocationObservation? = try {
            gate(checkpoint)
            val location = payload as? KNGuide_Location ?: throw OriginalPortAbort()
            val primary = seam(checkpoint) { location.locationForPrimaryRoute }
            val pos = if (primary == null) null else seam(checkpoint) { primary.pos }
            val raw = seam(checkpoint) { location.gpsOrigin } != null
            val matched = seam(checkpoint) { location.gpsMatched } != null
            val x: ActiveGuidanceRead<Double> = if (pos == null) missing() else value(seam(checkpoint) { pos.x })
            val y: ActiveGuidanceRead<Double> = if (pos == null) missing() else value(seam(checkpoint) { pos.y })
            gate(checkpoint)
            ActiveGuidanceLocationObservation(raw, matched, primary != null, x, y, primary != null)
        } catch (_: Exception) { null }

        override fun forwardGuidanceGuideStarted(g: Any, checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceGuideStarted(g as KNGuidance) }
        override fun forwardGuidanceCheckingRouteChange(g: Any, checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceCheckingRouteChange(g as KNGuidance) }
        override fun forwardGuidanceRouteUnchanged(g: Any, checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceRouteUnchanged(g as KNGuidance) }
        override fun forwardGuidanceRouteUnchangedWithError(g: Any, error: Any, checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceRouteUnchangedWithError(g as KNGuidance, error as KNError) }
        override fun forwardGuidanceOutOfRoute(g: Any, checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceOutOfRoute(g as KNGuidance) }
        override fun forwardGuidanceRouteChanged(g: Any, fromRoute: Any, fromLocation: Any,
                toRoute: Any, toLocation: Any, changeReason: Any, checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceRouteChanged(g as KNGuidance) }
        override fun forwardGuidanceDidUpdateIndoorRoute(g: Any, route: Any?, checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceDidUpdateIndoorRoute(g as KNGuidance, route as KNRoute?) }
        override fun forwardGuidanceDidUpdateRoutes(g: Any, routes: Any, multiRouteInfo: Any?,
                checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceDidUpdateRoutes(g as KNGuidance, routes as List<KNRoute>,
                multiRouteInfo as KNMultiRouteInfo?) }
        override fun forwardGuidanceDidUpdateLocation(g: Any, locationGuide: Any,
                checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceDidUpdateLocation(g as KNGuidance, locationGuide as KNGuide_Location) }
        override fun forwardGuidanceDidUpdateRouteGuide(g: Any, routeGuide: Any,
                checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceDidUpdateRouteGuide(g as KNGuidance, routeGuide as KNGuide_Route) }
        override fun forwardGuidanceDidUpdateSafetyGuide(g: Any, safetyGuide: Any?,
                checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceDidUpdateSafetyGuide(g as KNGuidance, safetyGuide as KNGuide_Safety?) }
        override fun forwardGuidanceDidUpdateAroundSafeties(g: Any, safeties: Any?,
                checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceDidUpdateAroundSafeties(g as KNGuidance, safeties as List<KNSafety>?) }
        override fun forwardDidUpdateCitsGuide(g: Any, citsGuide: Any,
                checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.didUpdateCitsGuide(g as KNGuidance, citsGuide as KNGuide_Cits) }
        override fun forwardGuidanceGuideEnded(g: Any, checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.guidanceGuideEnded(g as KNGuidance) }

        override fun queryVoice(g: Any, voiceGuide: Any, newData: Any,
                                checkpoint: LegacyGuidanceHostIngress.Checkpoint): Boolean =
            try {
                viewCall(checkpoint) { it.shouldPlayVoiceGuide(g as KNGuidance, voiceGuide as KNGuide_Voice,
                    newData as MutableList<ByteArray>) } && checkpoint.valid()
            } catch (_: Exception) { false }

        override fun forwardWillPlayVoiceGuide(g: Any, voiceGuide: Any,
                checkpoint: LegacyGuidanceHostIngress.Checkpoint) {
            val r = pendingWillRevision ?: throw OriginalPortAbort()
            try {
                viewCall(checkpoint, r) { it.willPlayVoiceGuide(g as KNGuidance, voiceGuide as KNGuide_Voice) }
            } finally {
                if (pendingWillRevision === r) pendingWillRevision = null
            }
        }
        override fun forwardDidFinishPlayVoiceGuide(g: Any, voiceGuide: Any,
                checkpoint: LegacyGuidanceHostIngress.Checkpoint) =
            viewCall(checkpoint) { it.didFinishPlayVoiceGuide(g as KNGuidance, voiceGuide as KNGuide_Voice) }

        private fun interactions(cp: LegacyGuidanceHostIngress.Checkpoint) {
            gate(cp)
            if (original::guideButton.isInitialized) {
                gate(cp); original.guideButton.isEnabled = false; gate(cp)
            }
            if (original::searchButton.isInitialized) {
                gate(cp); val ready = original.currentLocationControls().search; gate(cp)
                original.searchButton.isEnabled = ready; gate(cp)
            }
            if (original::waypointButton.isInitialized) {
                gate(cp); val ready = original.currentLocationControls().waypoint; gate(cp)
                original.waypointButton.isEnabled = ready; gate(cp)
            }
            if (original::routeOptionButton.isInitialized) {
                gate(cp); val ready = original.currentLocationControls().options; gate(cp)
                original.routeOptionButton.isEnabled = ready; gate(cp)
            }
            if (original::voiceButton.isInitialized) {
                gate(cp); original.voiceButton.isEnabled = !original.navigationVoiceActive; gate(cp)
            }
            if (original::searchInput.isInitialized) {
                gate(cp); original.searchInput.isEnabled = !original.guidanceActive; gate(cp)
            }
            gate(cp)
        }

        override fun presentStarted(checkpoint: LegacyGuidanceHostIngress.Checkpoint) {
            gate(checkpoint)
            original.guidanceActive = true
            gate(checkpoint)
            original.safeDrivingAfterCancel = false
            gate(checkpoint)
            original.guideButton.text = "길안내 종료 · " + (original.activeDestinationName ?: "목적지")
            gate(checkpoint)
            original.statusView.text = "PHASE2 · 실제 길안내 시작됨 · " +
                (original.activeDestinationName ?: "목적지")
            interactions(checkpoint)
        }

        override fun presentRoute(kind: LegacyGuidanceHostIngress.RouteKind, error: Any?,
                                  checkpoint: LegacyGuidanceHostIngress.Checkpoint) {
            val status = when (kind) {
                LegacyGuidanceHostIngress.RouteKind.CHECKING -> "PHASE2 · 경로 재탐색 확인 중"
                LegacyGuidanceHostIngress.RouteKind.UNCHANGED -> "PHASE2 · 기존 경로 유지"
                LegacyGuidanceHostIngress.RouteKind.ERROR -> {
                    val knError = error as? KNError ?: throw OriginalPortAbort()
                    val code = seam(checkpoint) { knError.code }
                    "PHASE2 · 경로 재탐색 실패 · " + seam(checkpoint) { code.toString() }
                }
                LegacyGuidanceHostIngress.RouteKind.OUT_OF_ROUTE -> "PHASE2 · 경로 이탈 감지 · 재탐색 대기"
                LegacyGuidanceHostIngress.RouteKind.CHANGED -> "PHASE2 · 경로 재탐색 적용됨"
                LegacyGuidanceHostIngress.RouteKind.INDOOR,
                LegacyGuidanceHostIngress.RouteKind.ROUTES -> return
            }
            gate(checkpoint)
            original.statusView.text = status
            gate(checkpoint)
        }

        override fun presentEnded(checkpoint: LegacyGuidanceHostIngress.Checkpoint) {
            gate(checkpoint)
            original.guidanceActive = false
            gate(checkpoint)
            original.guideButton.text = "회귀 테스트 길안내 · 강남역"
            gate(checkpoint)
            original.activeDestinationName = null
            gate(checkpoint)
            original.statusView.text = "PHASE2 · 길안내 종료"
            interactions(checkpoint)
        }

        override fun beforeVoiceWill(checkpoint: LegacyGuidanceHostIngress.Checkpoint) {
            gate(checkpoint)
            if (pendingWillRevision != null) throw OriginalPortAbort()
            val r = VoiceRevision()
            pendingWillRevision = r
            original.currentVoiceRevision = r
            try {
                original.navigationVoiceActive = true
                val t = original.textToSpeech
                var f = original.asraTtsFocusRequest
                var u = original.currentVoiceUtteranceId
                val q = original.speechRecognizer
                fun local() {
                    if (original.currentVoiceRevision !== r || original.textToSpeech !== t ||
                        original.asraTtsFocusRequest !== f || original.currentVoiceUtteranceId !== u ||
                        original.speechRecognizer !== q || !original.navigationVoiceActive)
                        throw OriginalPortAbort()
                }
                fun fresh() { gate(checkpoint, r); local() }
                fresh()
                val speaking = if (t == null) false else {
                    fresh()
                    val result = t.isSpeaking
                    fresh()
                    result
                }
                if (speaking) {
                    fresh()
                    t!!.stop()
                    fresh()
                    if (f != null) {
                        fresh()
                        original.audioManager.abandonAudioFocusRequest(f)
                        fresh()
                        if (original.asraTtsFocusRequest !== f) throw OriginalPortAbort()
                        original.asraTtsFocusRequest = null
                        f = null
                    }
                    fresh()
                    if (original.currentVoiceUtteranceId !== u) throw OriginalPortAbort()
                    original.currentVoiceUtteranceId = null
                    u = null
                    fresh()
                    original.voiceView.text = "ASRA TTS: 내비 안내 우선으로 중단됨"
                    fresh()
                }
                fresh()
                original.voiceCancelledForNavigation = true
                fresh()
                if (q != null) {
                    fresh()
                    q.cancel()
                    fresh()
                }
                if (original::voiceButton.isInitialized) {
                    fresh()
                    original.voiceButton.isEnabled = false
                    fresh()
                }
                fresh()
                original.statusView.text = "PHASE3 · 내비 음성 우선"
                fresh()
            } catch (failure: Exception) {
                if (pendingWillRevision === r) pendingWillRevision = null
                throw failure
            }
        }
    }


}
