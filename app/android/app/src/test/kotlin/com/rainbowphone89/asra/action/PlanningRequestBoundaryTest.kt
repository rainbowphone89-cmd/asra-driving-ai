package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.KNCarFuel
import com.kakaomobility.knsdk.KNCarType
import com.kakaomobility.knsdk.KNCarUsage
import com.kakaomobility.knsdk.KNFreightCarType
import com.kakaomobility.knsdk.KNPredefinedOptionType
import com.kakaomobility.knsdk.KNRouteAvoidOption
import com.kakaomobility.knsdk.KNRoutePriority
import com.kakaomobility.knsdk.common.objects.KNPOIDestinationType
import com.kakaomobility.knsdk.common.objects.KNPOILinkFilterType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanningRequestBoundaryTest {
    internal fun <T> read(value: T) = ActiveGuidanceRead.value(value)
    internal fun <T> copied(value: T) = FuelStationCopiedValue.value(value)

    internal class FakeClock(
        var epoch: String = "CLOCK-1",
        var now: Long = 100L,
    ) : PlanningBoundaryClock {
        var sampleCount = 0
        var onSample: ((Int) -> Unit)? = null
        var throwOn: Set<Int> = emptySet()

        override fun sample(): PlanningBoundaryClockSample {
            sampleCount += 1
            onSample?.invoke(sampleCount)
            if (sampleCount in throwOn) throw IllegalStateException("clock detail must be sanitized")
            return PlanningBoundaryClockSample(epoch, now)
        }
    }

    internal class FakeReader(var observation: PlanningBoundaryObservation) :
        PlanningBoundaryGuardedReader {
        private val ownerGuard = Any()
        var queued: MutableList<PlanningBoundaryObservation> = mutableListOf()
        var readCount = 0
        var onRead: ((Int) -> Unit)? = null
        var throwOn: Set<Int> = emptySet()

        override fun <T> withOwnerGuard(block: () -> T): T = synchronized(ownerGuard, block)

        override fun readUnderOwnerGuard(): PlanningBoundaryObservation {
            readCount += 1
            onRead?.invoke(readCount)
            if (readCount in throwOn) throw IllegalStateException("reader detail must be sanitized")
            return if (queued.isEmpty()) observation else queued.removeAt(0)
        }
    }

    internal fun target(
        rpFlag: ActiveGuidanceRead<String> = read(""),
        indoor: ActiveGuidanceTargetExtensionState = ActiveGuidanceTargetExtensionState.SDK_NULL,
    ) = ActiveGuidancePoiObservation(
        katecX = read(314_863),
        katecY = read(544_022),
        poiId = read("DEST-1"),
        rpFlag = rpFlag,
        linkFilterType = read(KNPOILinkFilterType.KNPOILinkFilterType_None.toString()),
        destinationType = read(KNPOIDestinationType.KNPOIDestinationType_Destination.toString()),
        indoorInfoState = indoor,
    )

    internal fun configProjection() = ActiveGuidanceRouteConfigurationProjection(
        carType = read(KNCarType.values().first().toString()),
        fuel = read(KNCarFuel.values().first().toString()),
        useHipass = read(true),
        usage = read(KNCarUsage.values().first().toString()),
        carWidth = read(180),
        carHeight = read(170),
        carLength = read(450),
        carWeight = read(1600),
        freightOption = read(true),
        freightAvoidUTurn = read(false),
        freightAvoidLaneCnt = read(2),
        freightAvoidWaterProtection = read(true),
        freightAvoidCityRestriction = read(KNFreightCarType.values().first().toString()),
        autonomousDrivingOption = read(true),
        autonomousUseAutonomousDrivingLink = read(false),
        autonomousOddId = read(7),
        preferredRouteOption = read(true),
        preferredPredefinedOptionType = read(KNPredefinedOptionType.values().first().toString()),
        preferredPredefinedOptionExtra = read("opaque-extra"),
    )

    internal fun configuration(
        projection: ActiveGuidanceRead<ActiveGuidanceRouteConfigurationProjection> =
            read(configProjection()),
        priority: ActiveGuidanceRead<String> = read(KNRoutePriority.values().first().toString()),
        avoid: ActiveGuidanceRead<Int> = read(KNRouteAvoidOption.KNRouteAvoidOption_None.value),
        multi: ActiveGuidanceRead<Boolean> = read(false),
    ) = ActiveGuidanceConfigurationObservation(projection, multi, priority, avoid)

    internal fun observation(
        owner: Any = Any(),
        trip: Any? = Any(),
        routes: List<Any> = listOf(Any()),
        header: ActiveGuidanceObservationHeader = ActiveGuidanceObservationHeader(
            "PROCESS-1", 3L, 11L, 5L, 7L, 13L, 17L, 19L,
        ),
        boundGeneration: Long? = 3L,
        continuity: String = "BOUND",
        launchBinding: String = "START_BOUND",
        pending: Long? = null,
        started: Boolean = true,
        launchTarget: ActiveGuidancePoiObservation = target(),
        currentTarget: ActiveGuidancePoiObservation = launchTarget,
        explicitEmpty: Boolean = true,
        vias: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>> = ActiveGuidanceRead.sdkNull(),
        passed: ActiveGuidanceRead<List<ActiveGuidancePoiObservation>> = read(emptyList()),
        startConfig: ActiveGuidanceConfigurationObservation = configuration(),
        currentConfig: ActiveGuidanceConfigurationObservation = startConfig,
        originX: ActiveGuidanceRead<Double> = read(314_862.5),
        originY: ActiveGuidanceRead<Double> = read(544_021.5),
        remainDist: ActiveGuidanceRemainingObservation =
            ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.SDK_NULL),
        remainTime: ActiveGuidanceRemainingObservation =
            ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.SDK_NULL),
    ) = PlanningBoundaryObservation(
        owner,
        continuity,
        launchBinding,
        pending,
        boundGeneration,
        started,
        header,
        trip,
        routes,
        launchTarget,
        currentTarget,
        explicitEmpty,
        vias,
        passed,
        startConfig,
        currentConfig,
        originX,
        originY,
        remainDist,
        remainTime,
    )

    internal fun syntheticStation(
        references: List<String> = mutableListOf("SYNTHETIC:D097:COMPLETE:1"),
    ): FuelStationEvidence {
        val key = "SYNTHETIC:D097:ACQUISITION:1"
        val id = "SYNTHETIC-00123"
        val rp = copied("")
        return FuelStationEvidence(
            FuelStationProvenance(
                FuelStationEvidenceScope.SYNTHETIC_TEST_ONLY,
                FuelStationEvidenceSourceKind.SYNTHETIC_TEST_FIXTURE,
                PlanningRequestCoordinator.SDK_VERSION,
                PlanningRequestCoordinator.STATION_POLICY_VERSION,
                references,
                FuelStationValidityState.SYNTHETIC_NOT_REAL_WORLD,
            ),
            FuelStationIdentityEvidence(
                FuelStationProviderNamespace.KNSDK_POI,
                copied(id),
                copied(id),
                FuelStationProviderNamespace.KNSDK_POI,
                copied(id),
                FuelStationIdentityState.MATCHED,
                1,
            ),
            FuelStationFacilityEvidence(copied(100), copied(200), true, key),
            FuelStationEntranceEvidence(
                FuelStationAssociationState.MATCHED,
                1,
                copied(0),
                copied("입구"),
                copied(110),
                copied(210),
                rp,
                true,
                key,
            ),
            FuelStationTargetEvidence(
                copied(110),
                copied(210),
                copied(id),
                rp,
                copied(KNPOILinkFilterType.KNPOILinkFilterType_None.toString()),
                copied(KNPOIDestinationType.KNPOIDestinationType_Destination.toString()),
                FuelStationTargetExtensionEvidence.SDK_NULL,
                key,
            ),
            FuelStationQueryEvidence(
                FuelStationProviderOperation.KNSDK_FUEL_AROUND,
                10,
                FuelProduct.DIESEL,
                FuelStationQueryFuel.DIESEL,
                true,
                true,
                key,
            ),
        )
    }

    internal fun input(
        station: FuelStationEvidence = syntheticStation(),
        budget: Long? = 1_000L,
        sdk: String = PlanningRequestCoordinator.SDK_VERSION,
        boundary: String = PlanningRequestCoordinator.BOUNDARY_POLICY_VERSION,
        dPolicy: String = PlanningRequestCoordinator.DESTINATION_POLICY_VERSION,
        oPolicy: String = PrimaryRouteOriginConverter.POLICY_VERSION,
        configPolicy: String = PlanningRequestCoordinator.CONFIGURATION_POLICY_VERSION,
        sPolicy: String = PlanningRequestCoordinator.STATION_POLICY_VERSION,
        fixture: String = PlanningRequestCoordinator.SYNTHETIC_FIXTURE_CLASS_VERSION,
    ) = PlanningBoundaryInput(
        station,
        budget,
        sdk,
        boundary,
        dPolicy,
        oPolicy,
        configPolicy,
        sPolicy,
        fixture,
    )

    internal data class Rig(
        val reader: FakeReader,
        val clock: FakeClock,
        val coordinator: PlanningRequestCoordinator,
    )

    internal fun rig(
        o: PlanningBoundaryObservation = observation(),
        mode: PlanningBoundaryInvocationMode = PlanningBoundaryInvocationMode.OFFLINE_SYNTHETIC_TEST,
        clock: FakeClock = FakeClock(),
        validationSeam: PlanningBoundaryValidationSeam = PlanningBoundaryValidationSeam { _ -> },
    ): Rig {
        val reader = FakeReader(o)
        return Rig(reader, clock, PlanningRequestCoordinator(mode, reader, clock, validationSeam))
    }

    private fun assertRejected(result: PlanningBoundaryResult) {
        assertEquals("INPUT_REJECTED", result.status)
        assertNotNull(result.reason)
        assertNull(result.record)
        assertFalse(result.planningDispatch)
        assertFalse(result.executionAuthorized)
        assertEquals("OFF", result.fuelExecution)
    }

    @Test fun completeSyntheticTwoReadInputIsAdmittedDiagnosticOnly() {
        val rig = rig()
        val result = rig.coordinator.admit(input())
        assertEquals("INPUT_ADMITTED", result.status)
        val record = result.record!!
        assertEquals(FuelStationEvidenceScope.SYNTHETIC_TEST_ONLY, record.station.scope)
        assertTrue(record.noWaypoint.admitted)
        assertEquals("SAME_CONTEXT_UNPROVEN", record.sameContext)
        assertEquals("UNPROVEN", record.atomicity)
        assertEquals("SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY", record.activeRemaining.provenance)
        assertNull(record.activeRemaining.distanceMetres)
        assertFalse(record.planningDispatch)
        assertFalse(record.executionAuthorized)
        assertEquals("OFF", record.fuelExecution)
        val preflight = rig.coordinator.preflight(result.handle!!, record)
        assertEquals("PREFLIGHT_VALID_DIAGNOSTIC_ONLY", preflight.status)
    }

    @Test fun defaultAndCurrentLiveInvocationReject() {
        listOf(
            PlanningBoundaryInvocationMode.DEFAULT,
            PlanningBoundaryInvocationMode.CURRENT_LIVE,
        ).forEach { assertRejected(rig(mode = it).coordinator.admit(input())) }
    }

    @Test fun unsupportedVersionsAndPoliciesReject() {
        val variants = listOf(
            input(sdk = "other"),
            input(boundary = "other"),
            input(boundary = "D099_REQUEST_BOUNDARY_V1"),
            input(dPolicy = "other"),
            input(oPolicy = "other"),
            input(configPolicy = "other"),
            input(sPolicy = "other"),
            input(fixture = "other"),
            input(station = syntheticStation().copy(
                provenance = syntheticStation().provenance.copy(sdkVersion = "other"),
            )),
        )
        variants.forEach { assertRejected(rig().coordinator.admit(it)) }
    }

    @Test fun historicalOrManufacturedAdmissionCannotBypassRawFactory() {
        val station = syntheticStation()
        val historical = station.copy(
            provenance = station.provenance.copy(
                scope = FuelStationEvidenceScope.HISTORICAL_TEST_FIXTURE_ONLY,
                sourceKind = FuelStationEvidenceSourceKind.KNSDK_HISTORICAL_EVIDENCE,
                validityState = FuelStationValidityState.HISTORICAL_AGE_UNKNOWN,
            ),
        )
        assertRejected(rig().coordinator.admit(input(historical)))
        val admittedParameterExists = PlanningRequestCoordinator::class.java.methods.any { method ->
            method.parameterTypes.any {
                it == FuelStationAdmission::class.java ||
                    it == SupportedDestinationReconstructionResult::class.java ||
                    it == PrimaryRouteOriginConversionResult::class.java ||
                    it == RouteConfigurationReconstructionResult::class.java
            }
        }
        assertFalse(admittedParameterExists)
    }

    @Test fun destinationOriginAndConfigurationAdmissionFailuresReject() {
        val base = observation()
        val badDestination = base.copy(
            launchTarget = target(rpFlag = ActiveGuidanceRead.sdkNull()),
            currentTarget = target(rpFlag = ActiveGuidanceRead.sdkNull()),
        )
        val extension = base.copy(
            launchTarget = target(indoor = ActiveGuidanceTargetExtensionState.VALUE_PRESENT_UNSUPPORTED),
            currentTarget = target(indoor = ActiveGuidanceTargetExtensionState.VALUE_PRESENT_UNSUPPORTED),
        )
        val nonfinite = base.copy(originKatecX = read(Double.NaN))
        val outOfRange = base.copy(originKatecX = read(Int.MAX_VALUE.toDouble() + 1024.0))
        val invalidProjection = configProjection().copy(carType = read("UNKNOWN"))
        val invalidConfig = configuration(read(invalidProjection))
        listOf(
            badDestination,
            extension,
            nonfinite,
            outOfRange,
            base.copy(startConfiguration = invalidConfig, currentConfiguration = invalidConfig),
        ).forEach { assertRejected(rig(it).coordinator.admit(input())) }
    }

    @Test fun incompleteOrUnsupportedOptionsReject() {
        val base = observation()
        val configs = listOf(
            configuration(priority = ActiveGuidanceRead.sdkNull()),
            configuration(priority = read("UNKNOWN")),
            configuration(avoid = ActiveGuidanceRead.unsupported()),
            configuration(avoid = read(128)),
            configuration(avoid = read(-1)),
            configuration(multi = ActiveGuidanceRead.readError()),
        )
        configs.forEach { config ->
            assertRejected(rig(base.copy(startConfiguration = config, currentConfiguration = config))
                .coordinator.admit(input()))
        }
    }

    @Test fun continuityStopsAndRouteSelectionFailClosed() {
        val base = observation()
        val variants = listOf(
            base.copy(continuityState = "LOST"),
            base.copy(launchBinding = "NONE"),
            base.copy(pendingLaunchGeneration = 3L),
            base.copy(boundGuidanceGeneration = null),
            base.copy(guidanceStartObserved = false),
            base.copy(launchStopsExplicitlyEmpty = false),
            base.copy(vias = read(listOf(target()))),
            base.copy(passedVias = ActiveGuidanceRead.readError()),
            base.copy(activeTripReference = null),
            base.copy(activeRouteReferences = emptyList()),
            base.copy(activeRouteReferences = listOf(Any(), Any())),
        )
        variants.forEach { assertRejected(rig(it).coordinator.admit(input())) }
    }

    @Test fun sdkNullStopsAreOnlyAcceptedWithIndependentExplicitEmptyProof() {
        val bothNull = observation(
            vias = ActiveGuidanceRead.sdkNull(),
            passed = ActiveGuidanceRead.sdkNull(),
        )
        assertEquals("INPUT_ADMITTED", rig(bothNull).coordinator.admit(input()).status)
        assertRejected(rig(bothNull.copy(launchStopsExplicitlyEmpty = false)).coordinator.admit(input()))
    }

    @Test fun twoReadScalarOrReferenceReplacementRejects() {
        val first = observation()
        val cases = listOf(
            first.copy(activeTripReference = Any()),
            first.copy(activeRouteReferences = listOf(Any())),
            first.copy(header = first.header.copy(observationGeneration = 12L)),
            first.copy(currentTarget = target().copy(katecX = read(999))),
            first.copy(currentConfiguration = configuration(multi = read(true))),
        )
        cases.forEach { second ->
            val rig = rig(first)
            rig.reader.queued = mutableListOf(first, second)
            assertRejected(rig.coordinator.admit(input()))
        }
    }

    @Test fun recordDeepCopyAndPrivateIdentityDefeatMutationAndTampering() {
        val references = mutableListOf("ONE")
        val station = syntheticStation(references)
        val rig = rig()
        val result = rig.coordinator.admit(input(station))
        val record = result.record!!
        references += "TWO"
        assertEquals(1, record.station.evidenceReferenceCount)
        assertEquals("3:ONE", record.station.evidenceReferencesCanonical)
        val tampered = record.copy(engineeringBudgetNanos = 999L)
        assertEquals(
            "PREFLIGHT_REJECTED",
            rig.coordinator.preflight(result.handle!!, tampered).status,
        )
        assertEquals("INPUT_ADMITTED", rig.coordinator.status())
        assertFalse(record.javaClass.declaredFields.any { it.type.name.startsWith("com.kakaomobility") })
    }

    @Test fun everyFrozenInvalidationEventIsPermanent() {
        PlanningRequestInvalidationEvent.values().forEach { event ->
            val rig = rig()
            val admitted = rig.coordinator.admit(input())
            val invalidated = rig.coordinator.invalidate(event)
            assertEquals("INVALIDATED_${event.name}", invalidated.status)
            rig.reader.observation = observation()
            assertEquals(
                "PREFLIGHT_REJECTED",
                rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status,
            )
            assertEquals("INVALIDATED_${event.name}", rig.coordinator.status())
        }
    }

    @Test fun identicalLocationAndUnchangedRouteCheckNeverRevive() {
        listOf(
            PlanningRequestInvalidationEvent.ANY_LOCATION_UPDATE,
            PlanningRequestInvalidationEvent.ROUTE_CHECK,
        ).forEach { event ->
            val rig = rig()
            val admitted = rig.coordinator.admit(input())
            rig.coordinator.invalidate(event)
            // Simulates restored values and a later global capture flag clear.
            rig.reader.observation = observation(
                owner = rig.reader.observation.observerOwnerReference,
                trip = rig.reader.observation.activeTripReference,
                routes = rig.reader.observation.activeRouteReferences,
            )
            assertEquals(
                "PREFLIGHT_REJECTED",
                rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status,
            )
        }
    }

    @Test fun newerRequestGetsNewGenerationAndPermanentlyRetiresOldHandle() {
        val rig = rig()
        val first = rig.coordinator.admit(input())
        val second = rig.coordinator.admit(input())
        assertTrue(second.record!!.requestGeneration > first.record!!.requestGeneration)
        assertEquals("PREFLIGHT_REJECTED", rig.coordinator.preflight(first.handle!!, first.record!!).status)
        assertEquals(
            "PREFLIGHT_VALID_DIAGNOSTIC_ONLY",
            rig.coordinator.preflight(second.handle!!, second.record!!).status,
        )
    }

    @Test fun budgetsAndAdmissionClockEdgesFailClosed() {
        listOf<Long?>(null, 0L, -1L).forEach {
            assertRejected(rig().coordinator.admit(input(budget = it)))
        }
        val overflowClock = FakeClock(now = Long.MAX_VALUE - 5L)
        assertRejected(rig(clock = overflowClock).coordinator.admit(input(budget = 10L)))

        val backwards = rig(clock = FakeClock(now = 100L))
        backwards.reader.onRead = { count -> if (count == 2) backwards.clock.now = 99L }
        assertRejected(backwards.coordinator.admit(input()))

        val epochChange = rig()
        epochChange.reader.onRead = { count -> if (count == 2) epochChange.clock.epoch = "CLOCK-2" }
        assertRejected(epochChange.coordinator.admit(input()))
    }

    @Test fun deadlineJustBeforeIsValidExactAndAfterAreExpiredWithoutGrace() {
        fun admittedAt(now: Long = 100L): Pair<Rig, PlanningBoundaryResult> {
            val rig = rig(clock = FakeClock(now = now))
            return rig to rig.coordinator.admit(input(budget = 10L))
        }
        admittedAt().let { (rig, admitted) ->
            rig.clock.now = 109L
            assertEquals(
                "PREFLIGHT_VALID_DIAGNOSTIC_ONLY",
                rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status,
            )
        }
        listOf(110L, 111L).forEach { check ->
            admittedAt().let { (rig, admitted) ->
                rig.clock.now = check
                assertEquals(
                    "INVALIDATED_DEADLINE_EXPIRED",
                    rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status,
                )
            }
        }
    }

    @Test fun backwardsClockEpochChangeAndDelayedTimeoutInvalidate() {
        val backwards = rig()
        val b = backwards.coordinator.admit(input())
        backwards.clock.now = 90L
        assertEquals(
            "INVALIDATED_CLOCK_EPOCH_DISCONTINUITY",
            backwards.coordinator.preflight(b.handle!!, b.record!!).status,
        )

        val epoch = rig()
        val e = epoch.coordinator.admit(input())
        epoch.clock.epoch = "CLOCK-2"
        assertEquals(
            "INVALIDATED_CLOCK_EPOCH_DISCONTINUITY",
            epoch.coordinator.preflight(e.handle!!, e.record!!).status,
        )

        val delayed = rig()
        val d = delayed.coordinator.admit(input(budget = 10L))
        delayed.clock.now = 111L
        assertEquals(
            "INVALIDATED_DEADLINE_EXPIRED",
            delayed.coordinator.preflight(d.handle!!, d.record!!).status,
        )
        assertEquals(
            "INVALIDATED_DEADLINE_EXPIRED",
            delayed.coordinator.invalidate(PlanningRequestInvalidationEvent.DEADLINE_EXPIRED).status,
        )
    }

    @Test fun wrongOwnerStaleLeaseAndPreflightObserverChangeReject() {
        val first = rig()
        val admitted = first.coordinator.admit(input())
        val second = rig()
        val secondAdmission = second.coordinator.admit(input())
        assertEquals(
            "PREFLIGHT_REJECTED",
            second.coordinator.preflight(admitted.handle!!, secondAdmission.record!!).status,
        )

        val changed = first.reader.observation.copy(
            header = first.reader.observation.header.copy(locationSequence = 14L),
        )
        first.reader.queued = mutableListOf(first.reader.observation, changed)
        assertTrue(first.coordinator.preflight(admitted.handle!!, admitted.record!!).status.startsWith("INVALIDATED_"))
    }

    @Test fun reentrantInvalidationCannotSlipThroughAdmissionOrPreflight() {
        val duringAdmission = rig()
        duringAdmission.reader.onRead = { count ->
            if (count == 1) duringAdmission.coordinator.invalidate(
                PlanningRequestInvalidationEvent.ANY_LOCATION_UPDATE,
            )
        }
        assertRejected(duringAdmission.coordinator.admit(input()))

        val duringPreflight = rig()
        val admitted = duringPreflight.coordinator.admit(input())
        val initialReads = duringPreflight.reader.readCount
        duringPreflight.reader.onRead = { count ->
            if (count == initialReads + 1) duringPreflight.coordinator.invalidate(
                PlanningRequestInvalidationEvent.ROUTE_CHECK,
            )
        }
        assertTrue(
            duringPreflight.coordinator.preflight(admitted.handle!!, admitted.record!!)
                .status.startsWith("INVALIDATED_"),
        )
    }

    @Test fun everyAdmissionAndPreflightClockSeamRevalidatesOwnership() {
        listOf(1, 2).forEach { targetSample ->
            lateinit var rig: Rig
            val clock = FakeClock()
            rig = rig(clock = clock)
            clock.onSample = { count ->
                if (count == targetSample) rig.coordinator.invalidate(
                    PlanningRequestInvalidationEvent.ANY_LOCATION_UPDATE,
                )
            }
            assertRejected(rig.coordinator.admit(input()))
            assertEquals("INVALIDATED_ANY_LOCATION_UPDATE", rig.coordinator.status())
        }

        listOf(3, 4).forEach { targetSample ->
            lateinit var rig: Rig
            val clock = FakeClock()
            rig = rig(clock = clock)
            val admitted = rig.coordinator.admit(input())
            clock.onSample = { count ->
                if (count == targetSample) rig.coordinator.invalidate(
                    PlanningRequestInvalidationEvent.ROUTE_CHECK,
                )
            }
            assertEquals(
                "INVALIDATED_ROUTE_CHECK",
                rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status,
            )
        }
    }

    @Test fun everyReaderSeamRevalidatesOwnershipAndCannotRevive() {
        listOf(1, 2).forEach { targetRead ->
            val rig = rig()
            rig.reader.onRead = { count ->
                if (count == targetRead) rig.coordinator.invalidate(
                    PlanningRequestInvalidationEvent.LIFECYCLE_GAP,
                )
            }
            assertRejected(rig.coordinator.admit(input()))
            rig.reader.onRead = null
            rig.reader.observation = observation()
            assertEquals("INVALIDATED_LIFECYCLE_GAP", rig.coordinator.status())
        }

        listOf(3, 4).forEach { targetRead ->
            val rig = rig()
            val admitted = rig.coordinator.admit(input())
            rig.reader.onRead = { count ->
                if (count == targetRead) rig.coordinator.invalidate(
                    PlanningRequestInvalidationEvent.GUIDANCE_STOP_OR_END,
                )
            }
            assertEquals(
                "INVALIDATED_GUIDANCE_STOP_OR_END",
                rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status,
            )
            rig.reader.onRead = null
            assertEquals(
                "PREFLIGHT_REJECTED",
                rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status,
            )
        }
    }

    @Test fun nestedAdmissionAtExternalSeamsNeverSupersedesOuterGeneration() {
        fun assertOuterWins(install: (Rig, MutableList<PlanningBoundaryResult>) -> Unit) {
            val nested = mutableListOf<PlanningBoundaryResult>()
            val rig = rig()
            install(rig, nested)
            val outer = rig.coordinator.admit(input())
            assertEquals("INPUT_ADMITTED", outer.status)
            assertEquals(1L, outer.record!!.requestGeneration)
            assertEquals(1, nested.size)
            assertEquals("INPUT_REJECTED", nested.single().status)
            assertEquals("OPERATION_IN_FLIGHT", nested.single().reason)
        }

        listOf(1, 2).forEach { targetSample ->
            assertOuterWins { rig, nested ->
                rig.clock.onSample = { if (it == targetSample) nested += rig.coordinator.admit(input()) }
            }
        }
        listOf(1, 2).forEach { targetRead ->
            assertOuterWins { rig, nested ->
                rig.reader.onRead = { if (it == targetRead) nested += rig.coordinator.admit(input()) }
            }
        }

        listOf("D", "O", "CONFIG", "S").forEach { targetStage ->
            lateinit var validationRig: Rig
            val validationNested = mutableListOf<PlanningBoundaryResult>()
            validationRig = rig(validationSeam = PlanningBoundaryValidationSeam { stage ->
                if (stage == targetStage) validationNested += validationRig.coordinator.admit(input())
            })
            val outer = validationRig.coordinator.admit(input())
            assertEquals("INPUT_ADMITTED", outer.status)
            assertEquals(1L, outer.record!!.requestGeneration)
            assertEquals("OPERATION_IN_FLIGHT", validationNested.single().reason)
        }
    }

    @Test fun nestedOperationsDuringPreflightRejectWithoutMutatingOuter() {
        fun runAt(install: (Rig, PlanningBoundaryResult, MutableList<PlanningBoundaryResult>) -> Unit) {
            val nested = mutableListOf<PlanningBoundaryResult>()
            val rig = rig()
            val admitted = rig.coordinator.admit(input())
            install(rig, admitted, nested)
            assertEquals(
                "PREFLIGHT_VALID_DIAGNOSTIC_ONLY",
                rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status,
            )
            assertTrue(nested.isNotEmpty())
            nested.forEach { assertEquals("OPERATION_IN_FLIGHT", it.reason) }
            assertEquals("INPUT_ADMITTED", rig.coordinator.status())
        }

        listOf(3, 4).forEach { targetSample ->
            runAt { rig, admitted, nested ->
                rig.clock.onSample = { count ->
                    if (count == targetSample) {
                        nested += rig.coordinator.admit(input())
                        nested += rig.coordinator.preflight(admitted.handle!!, admitted.record!!)
                    }
                }
            }
        }
        listOf(3, 4).forEach { targetRead ->
            runAt { rig, admitted, nested ->
                rig.reader.onRead = { count ->
                    if (count == targetRead) {
                        nested += rig.coordinator.admit(input())
                        nested += rig.coordinator.preflight(admitted.handle!!, admitted.record!!)
                    }
                }
            }
        }

        lateinit var validationRig: Rig
        lateinit var validationAdmission: PlanningBoundaryResult
        val validationNested = mutableListOf<PlanningBoundaryResult>()
        validationRig = rig(validationSeam = PlanningBoundaryValidationSeam { stage ->
            if (stage == "PREFLIGHT_RECORD") {
                validationNested += validationRig.coordinator.admit(input())
                validationNested += validationRig.coordinator.preflight(
                    validationAdmission.handle!!,
                    validationAdmission.record!!,
                )
            }
        })
        validationAdmission = validationRig.coordinator.admit(input())
        assertEquals(
            "PREFLIGHT_VALID_DIAGNOSTIC_ONLY",
            validationRig.coordinator.preflight(
                validationAdmission.handle!!,
                validationAdmission.record!!,
            ).status,
        )
        assertEquals(2, validationNested.size)
        validationNested.forEach { assertEquals("OPERATION_IN_FLIGHT", it.reason) }
    }

    @Test fun explicitInvalidationStillTerminatesAnInFlightAttempt() {
        listOf(
            PlanningRequestInvalidationEvent.ANY_LOCATION_UPDATE,
            PlanningRequestInvalidationEvent.ROUTE_CHECK,
            PlanningRequestInvalidationEvent.LIFECYCLE_GAP,
            PlanningRequestInvalidationEvent.GUIDANCE_STOP_OR_END,
        ).forEach { event ->
            val rig = rig()
            var nested: PlanningBoundaryResult? = null
            rig.reader.onRead = { count ->
                if (count == 1) {
                    rig.coordinator.invalidate(event)
                    nested = rig.coordinator.admit(input())
                }
            }
            assertRejected(rig.coordinator.admit(input()))
            assertEquals("OPERATION_IN_FLIGHT", nested!!.reason)
            assertEquals("INVALIDATED_${event.name}", rig.coordinator.status())
        }
    }

    @Test fun operationalExceptionsFailClosedAndACompletelyNewRequestMaySucceed() {
        listOf(1, 2).forEach { failingSample ->
            val clock = FakeClock().apply { throwOn = setOf(failingSample) }
            val rig = rig(clock = clock)
            val failed = rig.coordinator.admit(input())
            assertRejected(failed)
            assertEquals("OPERATION_EXCEPTION", failed.reason)
            clock.throwOn = emptySet()
            assertEquals("INPUT_ADMITTED", rig.coordinator.admit(input()).status)
        }
        listOf(1, 2).forEach { failingRead ->
            val rig = rig()
            rig.reader.throwOn = setOf(failingRead)
            assertEquals("OPERATION_EXCEPTION", rig.coordinator.admit(input()).reason)
            rig.reader.throwOn = emptySet()
            assertEquals("INPUT_ADMITTED", rig.coordinator.admit(input()).status)
        }

        var failingStage: String? = "CONFIG"
        val validationRig = rig(validationSeam = PlanningBoundaryValidationSeam { stage ->
            if (stage == failingStage) throw IllegalArgumentException("secret adapter detail")
        })
        val failed = validationRig.coordinator.admit(input())
        assertEquals("OPERATION_EXCEPTION", failed.reason)
        assertFalse(failed.toSanitizedDiagnostic().contains("secret adapter detail"))
        failingStage = null
        assertEquals("INPUT_ADMITTED", validationRig.coordinator.admit(input()).status)

        listOf(3, 4).forEach { failingSample ->
            val clock = FakeClock()
            val rig = rig(clock = clock)
            val admitted = rig.coordinator.admit(input())
            clock.throwOn = setOf(failingSample)
            assertEquals(
                "FAILED_OPERATION_EXCEPTION",
                rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status,
            )
            clock.throwOn = emptySet()
            assertEquals("PREFLIGHT_REJECTED", rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status)
            assertEquals("INPUT_ADMITTED", rig.coordinator.admit(input()).status)
        }
    }

    @Test fun preflightReaderAndValidationExceptionsRetireOnlyTheirCapturedLease() {
        listOf(3, 4).forEach { failingRead ->
            val rig = rig()
            val admitted = rig.coordinator.admit(input())
            rig.reader.throwOn = setOf(failingRead)
            assertEquals(
                "FAILED_OPERATION_EXCEPTION",
                rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status,
            )
            rig.reader.throwOn = emptySet()
            assertEquals("PREFLIGHT_REJECTED", rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status)
            val replacement = rig.coordinator.admit(input())
            assertTrue(replacement.record!!.requestGeneration > admitted.record!!.requestGeneration)
            assertEquals(
                "PREFLIGHT_VALID_DIAGNOSTIC_ONLY",
                rig.coordinator.preflight(replacement.handle!!, replacement.record!!).status,
            )
        }

        var throwInPreflight = false
        val rig = rig(validationSeam = PlanningBoundaryValidationSeam { stage ->
            if (stage == "PREFLIGHT_RECORD" && throwInPreflight) {
                throw IllegalStateException("must never escape")
            }
        })
        val admitted = rig.coordinator.admit(input())
        throwInPreflight = true
        val failed = rig.coordinator.preflight(admitted.handle!!, admitted.record!!)
        assertEquals("FAILED_OPERATION_EXCEPTION", failed.status)
        assertFalse(failed.toSanitizedDiagnostic().contains("must never escape"))
        throwInPreflight = false
        assertEquals("PREFLIGHT_REJECTED", rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status)
    }

    @Test fun exactStopReadStatesRemainPartOfRequestAuthority() {
        listOf(
            observation(vias = ActiveGuidanceRead.sdkNull(), passed = read(emptyList())) to
                observation(vias = read(emptyList()), passed = read(emptyList())),
            observation(vias = read(emptyList()), passed = ActiveGuidanceRead.sdkNull()) to
                observation(vias = read(emptyList()), passed = read(emptyList())),
        ).forEach { (initial, changed) ->
            val rig = rig(initial)
            val admitted = rig.coordinator.admit(input())
            rig.reader.observation = changed.copy(
                observerOwnerReference = initial.observerOwnerReference,
                activeTripReference = initial.activeTripReference,
                activeRouteReferences = initial.activeRouteReferences,
            )
            assertEquals(
                "INVALIDATED_OBSERVATION_GENERATION_CHANGE",
                rig.coordinator.preflight(admitted.handle!!, admitted.record!!).status,
            )
        }
    }

    @Test fun staleResultsAndCopiesNeverAdvertiseCurrentEligibility() {
        val rig = rig()
        val admitted = rig.coordinator.admit(input())
        val copied = admitted.record!!.copy(requestGeneration = admitted.record!!.requestGeneration + 100L)
        assertEquals("PREFLIGHT_REJECTED", rig.coordinator.preflight(admitted.handle!!, copied).status)
        val invalidated = rig.coordinator.invalidate(PlanningRequestInvalidationEvent.ANY_LOCATION_UPDATE)
        val diagnostic = invalidated.toSanitizedDiagnostic()
        listOf(
            "currently_owned=false",
            "trip_reference_currently_bound=false",
            "route_reference_currently_bound=false",
            "deadline_currently_valid=false",
            "preflight_currently_valid=false",
        ).forEach { assertTrue(diagnostic.contains(it)) }
    }

    @Test fun generationIsolationAndCounterExhaustionFailClosedWithoutReuse() {
        val rig = rig()
        val a = rig.coordinator.admit(input())
        rig.coordinator.invalidate(PlanningRequestInvalidationEvent.ROUTE_CHECK)
        val b = rig.coordinator.admit(input())
        assertTrue(b.record!!.requestGeneration > a.record!!.requestGeneration)
        assertEquals("PREFLIGHT_REJECTED", rig.coordinator.preflight(a.handle!!, a.record!!).status)
        assertEquals("PREFLIGHT_REJECTED", rig.coordinator.preflight(a.handle!!, b.record!!).status)
        assertEquals(
            "PREFLIGHT_VALID_DIAGNOSTIC_ONLY",
            rig.coordinator.preflight(b.handle!!, b.record!!).status,
        )

        val requestExhausted = rig()
        requestExhausted.coordinator.seedCountersForTest(requestGeneration = Long.MAX_VALUE - 1L)
        assertEquals("REQUEST_GENERATION_EXHAUSTED", requestExhausted.coordinator.admit(input()).reason)
        assertEquals("FAILED_COUNTER_EXHAUSTED", requestExhausted.coordinator.status())
        assertEquals("COUNTER_EXHAUSTED", requestExhausted.coordinator.admit(input()).reason)

        val attemptExhausted = rig()
        attemptExhausted.coordinator.seedCountersForTest(attemptGeneration = Long.MAX_VALUE - 1L)
        assertEquals("ATTEMPT_GENERATION_EXHAUSTED", attemptExhausted.coordinator.admit(input()).reason)
        assertEquals("FAILED_COUNTER_EXHAUSTED", attemptExhausted.coordinator.status())

        val eventExhausted = rig()
        eventExhausted.coordinator.seedCountersForTest(invalidationGeneration = Long.MAX_VALUE - 1L)
        val current = eventExhausted.coordinator.admit(input())
        assertEquals("INPUT_ADMITTED", current.status)
        assertEquals(
            "FAILED_COUNTER_EXHAUSTED",
            eventExhausted.coordinator.invalidate(PlanningRequestInvalidationEvent.ROUTE_CHECK).status,
        )
        assertEquals("PREFLIGHT_REJECTED", eventExhausted.coordinator.preflight(current.handle!!, current.record!!).status)
    }

    @Test fun diagnosticsAreSanitizedAndContainOnlyBoundedClaims() {
        val result = rig().coordinator.admit(input())
        val text = result.toSanitizedDiagnostic()
        assertTrue(text.contains("status=INPUT_ADMITTED"))
        assertTrue(text.contains("same_context=SAME_CONTEXT_UNPROVEN"))
        assertTrue(text.contains("atomicity=UNPROVEN"))
        assertTrue(text.contains("planning_dispatch=false"))
        listOf("314863", "544022", "SYNTHETIC-00123", "DEST-1", "opaque-extra")
            .forEach { assertFalse(text.contains(it)) }
        assertNotEquals(result.record!!.station.poiId, text)
    }
}
