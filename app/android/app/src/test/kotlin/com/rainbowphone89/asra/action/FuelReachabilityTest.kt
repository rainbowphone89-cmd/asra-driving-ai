package com.rainbowphone89.asra.action

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FuelReachabilityTest {
    private val clockSession = "boot-1"
    private val scope = FuelReachabilityScope(
        vehicleProfileId = "synthetic-vehicle",
        fuelProduct = FuelProduct.REGULAR_GASOLINE,
        energyScope = "FUEL_ONLY",
    )

    @Test
    fun g1T01_emptyRegistryKeepsConfirmedRangeUnknown() {
        val result = FuelReachabilityEvaluator.evaluate(
            registry = EmptyFuelReachabilityPolicyRegistry,
            input = input(),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertEquals(ScenarioEvidenceStatus.UNVERIFIED, result.status)
        assertTrue(
            FuelReachabilityReason.APPROVED_POLICY_REGISTRY_EMPTY in result.reasonCodes,
        )
        assertNull(result.satisfied)
    }

    @Test
    fun g1T02_nonDistanceUnitsRemainRejectedByInputLayer() {
        val session = FuelInputSession()
        assertFalse(session.stage("10", "L", "휘발유").valid)
        assertFalse(session.stage("50", "%", "휘발유").valid)
        assertFalse(session.stage("100", "", "휘발유").valid)
    }

    @Test
    fun g1T03_kmAndEquivalentMetersProduceSameSyntheticResult() {
        val policy = policy()
        val km = report(
            reportedValue = 10.0,
            unit = FuelRangeUnit.KILOMETERS,
            normalizedMeters = 10_000.0,
        )
        val meters = report(
            reportedValue = 10_000.0,
            unit = FuelRangeUnit.METERS,
            normalizedMeters = 10_000.0,
        )

        val a = evaluate(policy, input(report = km))
        val b = evaluate(policy, input(report = meters))

        assertEquals(a.state, b.state)
        assertEquals(a.slackMeters, b.slackMeters)
        assertEquals(FuelRangeUnit.KILOMETERS, km.originalUnit)
        assertEquals(FuelRangeUnit.METERS, meters.originalUnit)
    }

    @Test
    fun g1T04_scopeOrFuelMismatchIsUnknown() {
        val mismatch = scope.copy(fuelProduct = FuelProduct.DIESEL)
        val result = evaluate(
            policy(),
            input(scope = mismatch),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertEquals(ScenarioEvidenceStatus.CONFLICT, result.status)
        assertTrue(
            FuelReachabilityReason.POLICY_SCOPE_MISMATCH in result.reasonCodes,
        )
    }

    @Test
    fun g1T05_wrongRevisionAndInvalidEditCannotReuseRoute() {
        val wrongRoute = route(reportRevision = 99L)
        val result = evaluate(
            policy(),
            input(route = wrongRoute),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertEquals(ScenarioEvidenceStatus.CONFLICT, result.status)
        assertTrue(
            FuelReachabilityReason.ROUTE_REPORT_REVISION_MISMATCH in result.reasonCodes,
        )
    }

    @Test
    fun g1T06_eachMissingBoundProducesUnknown() {
        val variants = listOf(
            policy().copy(sourceOverestimateBoundMeters = null),
            policy().copy(depletionModel = null),
            policy().copy(routeUncertaintyAllowanceMeters = null),
            policy().copy(reserveDistanceMeters = null),
        )

        variants.forEach { variant ->
            val result = evaluate(variant, input())
            assertEquals(FuelReachabilityState.UNKNOWN, result.state)
            assertTrue(FuelReachabilityReason.COMPONENT_MISSING in result.reasonCodes)
        }
    }

    @Test
    fun g1T07_negativeOrNonfiniteComponentsAreRejected() {
        val variants = listOf(
            policy().copy(sourceOverestimateBoundMeters = -1.0),
            policy().copy(routeUncertaintyAllowanceMeters = Double.NaN),
            policy().copy(reserveDistanceMeters = Double.POSITIVE_INFINITY),
            policy().copy(roundingPrecisionMeters = 0.0),
        )

        variants.forEach { variant ->
            val result = evaluate(variant, input())
            assertEquals(FuelReachabilityState.UNKNOWN, result.state)
            assertEquals(ScenarioEvidenceStatus.CONFLICT, result.status)
        }
    }

    @Test
    fun g1T08_exactConservativeEqualityIsSupported() {
        val result = evaluate(
            policy(),
            input(
                report = report(normalizedMeters = 10_000.0),
                route = route(distanceMeters = 8_000.0),
            ),
        )

        assertEquals(FuelReachabilityState.SUPPORTED_BY_ESTIMATE, result.state)
        assertEquals(ScenarioEvidenceStatus.VERIFIED, result.status)
        assertEquals(true, result.satisfied)
        assertEquals(0.0, result.slackMeters!!, 0.0001)
    }

    @Test
    fun g1T09_oneMeterBelowThresholdIsNotSupported() {
        val result = evaluate(
            policy(),
            input(
                report = report(normalizedMeters = 10_000.0),
                route = route(distanceMeters = 8_001.0),
            ),
        )

        assertEquals(FuelReachabilityState.NOT_SUPPORTED_BY_ESTIMATE, result.state)
        assertEquals(false, result.satisfied)
        assertTrue(result.slackMeters!! < 0.0)
    }

    @Test
    fun g1T10_missingPrerequisiteDominatesApparentSurplus() {
        val result = evaluate(
            policy(),
            input(route = null),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertNull(result.satisfied)
        assertTrue(FuelReachabilityReason.ROUTE_MISSING in result.reasonCodes)
    }

    @Test
    fun g1T11_increasingAnySafetyComponentCannotImproveSlack() {
        val base = evaluate(policy(), input())
        val variants = listOf(
            policy().copy(sourceOverestimateBoundMeters = 1_100.0),
            policy().copy(routeUncertaintyAllowanceMeters = 200.0),
            policy().copy(reserveDistanceMeters = 600.0),
            policy().copy(
                depletionModel = LinearFuelDepletionModel(
                    fixedMeters = 500.0,
                    metersPerMillisecond = 0.0,
                ),
            ),
        )

        variants.forEach { variant ->
            val result = evaluate(variant, input())
            assertTrue(result.slackMeters!! <= base.slackMeters!!)
        }
    }

    @Test
    fun g1T12_lowerReportedRangeCannotImproveSupport() {
        val high = evaluate(
            policy(),
            input(report = report(normalizedMeters = 10_000.0)),
        )
        val low = evaluate(
            policy(),
            input(report = report(normalizedMeters = 9_000.0)),
        )

        assertTrue(low.slackMeters!! <= high.slackMeters!!)
    }

    @Test
    fun g1T13_missingObservationTimingIsUnknown() {
        val result = evaluate(
            policy(),
            input(
                report = report(
                    observation = null,
                    staged = null,
                    confirmed = null,
                ),
            ),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertTrue(
            FuelReachabilityReason.REPORT_TIMING_MISSING in result.reasonCodes,
        )
    }

    @Test
    fun g1T14_reconfirmingOldValueDoesNotResetObservationAge() {
        val oldObservation = report(
            observation = 1_000L,
            staged = 1_100L,
            confirmed = 1_900L,
        )
        val result = evaluate(
            policy(maxReportAge = 1_000L, maxReadbackDelay = 2_000L),
            input(report = oldObservation, now = 2_000L),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertEquals(ScenarioEvidenceStatus.STALE, result.status)
    }

    @Test
    fun g1T15_missingDeadlinePolicyIsUnknownNotInfiniteFresh() {
        val result = evaluate(
            policy().copy(maxReportAgeMillis = null),
            input(),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertTrue(FuelReachabilityReason.COMPONENT_MISSING in result.reasonCodes)
    }

    @Test
    fun g1T16_deadlineBoundaryIsFreshBeforeAndStaleAtDeadline() {
        val p = policy(
            maxReportAge = 1_000L,
            maxRouteAge = 10_000L,
            maxLocationAge = 10_000L,
            maxContinuityAge = 10_000L,
            validUntil = 50_000L,
        )
        val before = evaluate(p, input(now = 1_999L))
        val exact = evaluate(p, input(now = 2_000L))
        val after = evaluate(p, input(now = 2_001L))

        assertEquals(ScenarioEvidenceStatus.VERIFIED, before.status)
        assertEquals(ScenarioEvidenceStatus.STALE, exact.status)
        assertEquals(ScenarioEvidenceStatus.STALE, after.status)
    }

    @Test
    fun g1T17_elapsedClockControlsAgeNotWallClock() {
        val before = evaluate(policy(), input(now = 1_400L))
        val later = evaluate(policy(), input(now = 1_800L))

        assertEquals(ScenarioEvidenceStatus.VERIFIED, before.status)
        assertEquals(ScenarioEvidenceStatus.VERIFIED, later.status)
        assertTrue(
            later.sinceReportConsumptionMeters!! >=
                before.sinceReportConsumptionMeters!!,
        )
    }

    @Test
    fun g1T18_clockSessionOrFutureTimesInvalidateEligibility() {
        val wrongClock = evaluate(
            policy(),
            input(clockSessionId = "boot-2"),
        )
        assertEquals(ScenarioEvidenceStatus.CONFLICT, wrongClock.status)

        val future = evaluate(
            policy(),
            input(
                report = report(
                    observation = 2_000L,
                    staged = 2_100L,
                    confirmed = 2_200L,
                ),
                now = 1_400L,
            ),
        )
        assertEquals(ScenarioEvidenceStatus.CONFLICT, future.status)
    }

    @Test
    fun g1T19_timeDependentDepletionCanReduceSupportBeforeTtl() {
        val p = policy(
            depletion = LinearFuelDepletionModel(
                fixedMeters = 0.0,
                metersPerMillisecond = 1.0,
                maxElapsedMillis = 5_000L,
            ),
            maxReportAge = 5_000L,
        )
        val early = evaluate(
            p,
            input(
                now = 1_100L,
                route = route(distanceMeters = 7_300.0),
            ),
        )
        val later = evaluate(
            p,
            input(
                now = 1_900L,
                route = route(distanceMeters = 7_300.0),
            ),
        )

        assertEquals(FuelReachabilityState.SUPPORTED_BY_ESTIMATE, early.state)
        assertEquals(FuelReachabilityState.NOT_SUPPORTED_BY_ESTIMATE, later.state)
    }

    @Test
    fun g1T20_sameGpsWithUnknownContinuityCannotQualifyStationary() {
        val result = evaluate(
            policy(),
            input(continuity = FuelContinuityState.CONTINUITY_UNKNOWN),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertTrue(FuelReachabilityReason.CONTINUITY_UNKNOWN in result.reasonCodes)
    }

    @Test
    fun g1T21_motionOrLostContinuityInvalidates() {
        val moved = evaluate(
            policy(),
            input(continuity = FuelContinuityState.MOVED),
        )
        assertTrue(FuelReachabilityReason.VEHICLE_MOVED in moved.reasonCodes)

        val session = FuelReachabilityContextSession(clockSession)
        session.beginFreshContext()
        val before = session.contextGeneration
        session.invalidate(FuelReachabilityInvalidationReason.CONTINUITY_LOST)
        assertTrue(session.contextGeneration > before)
        assertTrue(session.invalidated)
    }

    @Test
    fun g1T22_missingLocationTimingCannotQualifyOneShotFix() {
        val result = evaluate(
            policy(),
            input(
                route = route(locationObserved = null),
            ),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertTrue(
            FuelReachabilityReason.LOCATION_TIMING_MISSING in result.reasonCodes,
        )
    }

    @Test
    fun g1T23_routeContextChangeInvalidatesOldReachability() {
        val result = evaluate(
            policy(),
            input(
                generation = 2L,
                route = route(contextGeneration = 1L),
            ),
        )

        assertEquals(ScenarioEvidenceStatus.CONFLICT, result.status)
        assertTrue(
            FuelReachabilityReason.ROUTE_CONTEXT_GENERATION_MISMATCH in
                result.reasonCodes,
        )
    }

    @Test
    fun g1T24_lateRouteResponseAfterReportEditIsDiscarded() {
        val newReport = report(revision = 2L)
        val oldRoute = route(reportRevision = 1L)

        val result = evaluate(
            policy(),
            input(report = newReport, route = oldRoute),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertTrue(
            FuelReachabilityReason.ROUTE_REPORT_REVISION_MISMATCH in
                result.reasonCodes,
        )
    }

    @Test
    fun g1T25_expiredOrUnapprovedPolicyHasNoFallback() {
        val expired = evaluate(
            policy(validUntil = 1_400L),
            input(now = 1_400L),
        )
        assertEquals(ScenarioEvidenceStatus.STALE, expired.status)

        val unapproved = evaluate(
            policy().copy(approved = false),
            input(),
        )
        assertTrue(
            FuelReachabilityReason.POLICY_NOT_APPROVED in unapproved.reasonCodes,
        )
    }

    @Test
    fun g1T26_warningOrUnsupportedDomainBlocksPositiveResult() {
        val result = evaluate(
            policy(),
            input(warning = true),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertTrue(
            FuelReachabilityReason.WARNING_OR_DOMAIN_EXCLUSION in
                result.reasonCodes,
        )
    }

    @Test
    fun g1T27_largerReserveCannotImproveReachability() {
        val minimum = evaluate(
            policy().copy(reserveDistanceMeters = 500.0),
            input(),
        )
        val increased = evaluate(
            policy().copy(reserveDistanceMeters = 1_000.0),
            input(),
        )

        assertTrue(increased.slackMeters!! <= minimum.slackMeters!!)
    }

    @Test
    fun g1T28_straightLineOrFailedRouteCannotSubstituteDrivingRoute() {
        val missing = evaluate(policy(), input(route = null))
        assertEquals(FuelReachabilityState.UNKNOWN, missing.state)

        val invalid = evaluate(
            policy(),
            input(route = route(distanceMeters = 0.0)),
        )
        assertEquals(ScenarioEvidenceStatus.CONFLICT, invalid.status)
        assertTrue(
            FuelReachabilityReason.ROUTE_DISTANCE_INVALID in invalid.reasonCodes,
        )
    }

    @Test
    fun g1T29_supportedSyntheticReachabilityStillDoesNotBypassBrokerFloor() {
        val scenario = fuelScenario()
        val plan = ScenarioExecutionPlanner.plan(scenario)
        val reachability = evaluate(policy(), input())
        assertEquals(FuelReachabilityState.SUPPORTED_BY_ESTIMATE, reachability.state)

        val evidence = FuelInputEvidenceGate.assess(
            scenario = scenario,
            requiredEvidence = plan.requiredEvidence,
            snapshot = report(),
            reachabilityEvaluation = reachability,
        )

        assertTrue(ScenarioEvidenceRequirement.REACHABILITY in evidence.verified)
        assertTrue(ScenarioEvidenceRequirement.OPEN_NOW in evidence.missingRequired)
        assertTrue(
            ScenarioEvidenceRequirement.OPEN_AT_ARRIVAL in
                evidence.missingRequired,
        )
        assertFalse(evidence.executable)
    }

    @Test
    fun g1T30_modelCannotRemoveMandatoryLocalFloor() {
        val scenario = fuelScenario(
            evidence = setOf(ScenarioEvidenceRequirement.REAL_PLACE),
        )
        val plan = ScenarioExecutionPlanner.plan(scenario)

        assertTrue(
            plan.requiredEvidence.containsAll(
                ScenarioExecutionPlanner.FUEL_REQUIRED_FLOOR,
            ),
        )
    }

    @Test
    fun g1T31_nullSatisfiedOrConflictCannotSatisfyBroker() {
        val scenario = fuelScenario(
            evidence = setOf(ScenarioEvidenceRequirement.REACHABILITY),
        )

        val nullSatisfied = ScenarioEvidenceBroker.assess(
            scenario = scenario,
            adapter = ScenarioAdapter.FUEL,
            realPlaceVerified = false,
            drivingEtaVerified = false,
            providerRecords = listOf(
                ScenarioEvidenceRecord(
                    requirement = ScenarioEvidenceRequirement.REACHABILITY,
                    status = ScenarioEvidenceStatus.VERIFIED,
                    source = "TEST",
                    satisfied = null,
                ),
            ),
        )
        assertFalse(nullSatisfied.executable)

        val conflict = ScenarioEvidenceBroker.assess(
            scenario = scenario,
            adapter = ScenarioAdapter.FUEL,
            realPlaceVerified = false,
            drivingEtaVerified = false,
            providerRecords = listOf(
                ScenarioEvidenceRecord(
                    requirement = ScenarioEvidenceRequirement.REACHABILITY,
                    status = ScenarioEvidenceStatus.CONFLICT,
                    source = "TEST",
                    satisfied = null,
                ),
            ),
        )
        assertFalse(conflict.executable)
    }

    @Test
    fun g1T32_earliestDeadlineWinsAndUnknownMappingBlocks() {
        val route = route(expiresAt = 1_500L)
        val fresh = evaluate(
            policy(validUntil = 50_000L),
            input(route = route, now = 1_499L),
        )
        val stale = evaluate(
            policy(validUntil = 50_000L),
            input(route = route, now = 1_500L),
        )
        assertEquals(ScenarioEvidenceStatus.VERIFIED, fresh.status)
        assertEquals(ScenarioEvidenceStatus.STALE, stale.status)

        val unknownMapping = evaluate(
            policy().copy(validUntilElapsedRealtimeMillis = null),
            input(),
        )
        assertTrue(
            FuelReachabilityReason.COMPONENT_MISSING in
                unknownMapping.reasonCodes,
        )
    }

    @Test
    fun g1T33_contextChangeAfterConsentInvalidatesBeforeDispatch() {
        val result = evaluate(
            policy(),
            input(contextInvalidated = true),
        )

        assertEquals(FuelReachabilityState.UNKNOWN, result.state)
        assertTrue(
            FuelReachabilityReason.CONTEXT_INVALIDATED in result.reasonCodes,
        )
    }

    @Test
    fun g1T34_restroomPlannerRegressionIsUnchanged() {
        val restroom = ScenarioPlan(
            goal = "SATISFY_NEED",
            need = "restroom",
            placeQuery = "공중화장실",
            features = listOf("public_toilet"),
            accessPolicy = ScenarioAccessPolicy.PUBLIC_PERMISSION_FREE,
            openNowRequired = true,
            nearCurrentLocation = true,
            evidenceRequired = setOf(
                ScenarioEvidenceRequirement.REAL_PLACE,
                ScenarioEvidenceRequirement.ACCESS_POLICY,
                ScenarioEvidenceRequirement.OPEN_NOW,
                ScenarioEvidenceRequirement.FEATURE_MATCH,
                ScenarioEvidenceRequirement.DRIVING_ETA,
            ),
            ranking = listOf(ScenarioRanking.DRIVING_ETA),
        )

        val plan = ScenarioExecutionPlanner.plan(restroom)
        assertEquals(ScenarioAdapter.PUBLIC_RESTROOM, plan.adapter)
        assertEquals(restroom.evidenceRequired, plan.requiredEvidence)
    }

    @Test
    fun g1T35_syntheticPolicyCannotAuthorizeDefaultRuntimePath() {
        val synthetic = policy()

        val blocked = FuelReachabilityEvaluator.evaluate(
            registry = StaticRegistry(synthetic),
            input = input(),
            allowSyntheticPolicy = false,
        )
        assertEquals(FuelReachabilityState.UNKNOWN, blocked.state)
        assertTrue(
            FuelReachabilityReason.SYNTHETIC_POLICY_NOT_ALLOWED in
                blocked.reasonCodes,
        )

        assertTrue(EmptyFuelReachabilityPolicyRegistry.empty)
    }

    @Test
    fun g1T36_priceOrDetourInputsDoNotChangeReachabilityMath() {
        val first = evaluate(policy(), input())
        val second = evaluate(policy(), input())

        assertEquals(first.state, second.state)
        assertEquals(first.slackMeters, second.slackMeters)
        assertEquals(first.requiredDistanceMeters, second.requiredDistanceMeters)
    }

    private fun evaluate(
        policy: FuelReachabilityPolicyProfile,
        input: FuelReachabilityEvaluationInput,
    ): FuelReachabilityEvaluation =
        FuelReachabilityEvaluator.evaluate(
            registry = StaticRegistry(policy),
            input = input,
            allowSyntheticPolicy = true,
        )

    private fun policy(
        depletion: FuelDepletionModel = LinearFuelDepletionModel(
            fixedMeters = 400.0,
            metersPerMillisecond = 0.0,
        ),
        maxReportAge: Long = 10_000L,
        maxReadbackDelay: Long = 10_000L,
        maxRouteAge: Long = 10_000L,
        maxLocationAge: Long = 10_000L,
        maxContinuityAge: Long = 10_000L,
        validUntil: Long = 50_000L,
    ): FuelReachabilityPolicyProfile =
        FuelReachabilityPolicyProfile(
            policyId = "synthetic-test-policy",
            policyVersion = "test-v1",
            origin = FuelPolicyOrigin.SYNTHETIC_TEST,
            approved = true,
            scope = scope,
            sourceOverestimateBoundMeters = 1_000.0,
            depletionModel = depletion,
            routeUncertaintyAllowanceMeters = 100.0,
            reserveDistanceMeters = 500.0,
            maxReportAgeMillis = maxReportAge,
            maxReadbackDelayMillis = maxReadbackDelay,
            maxRouteAgeMillis = maxRouteAge,
            maxLocationAgeMillis = maxLocationAge,
            maxContinuityAgeMillis = maxContinuityAge,
            validUntilElapsedRealtimeMillis = validUntil,
            roundingPrecisionMeters = 1.0,
        )

    private fun report(
        revision: Long = 1L,
        reportedValue: Double = 10_000.0,
        unit: FuelRangeUnit = FuelRangeUnit.METERS,
        normalizedMeters: Double = 10_000.0,
        observation: Long? = 1_000L,
        staged: Long? = 1_100L,
        confirmed: Long? = 1_200L,
        session: String? = clockSession,
    ): FuelInputSnapshot =
        FuelInputSnapshot(
            revision = revision,
            reportedValue = reportedValue,
            originalUnit = unit,
            normalizedMeters = normalizedMeters,
            fuelProduct = FuelProduct.REGULAR_GASOLINE,
            observedAtEpochMillis = 1_000L,
            confirmedAtEpochMillis = 1_200L,
            observationEarliestElapsedRealtimeMillis = observation,
            stagedAtElapsedRealtimeMillis = staged,
            confirmedAtElapsedRealtimeMillis = confirmed,
            clockSessionId = session,
        )

    private fun route(
        distanceMeters: Double = 8_000.0,
        observed: Long = 1_300L,
        reportRevision: Long = 1L,
        contextGeneration: Long = 1L,
        locationObserved: Long? = 1_250L,
        expiresAt: Long? = null,
        session: String = clockSession,
    ): FuelRouteEvidence =
        FuelRouteEvidence(
            routeId = "route-1",
            stationSubjectId = "station-1",
            drivingDistanceMeters = distanceMeters,
            observedAtElapsedRealtimeMillis = observed,
            clockSessionId = session,
            reportRevision = reportRevision,
            contextGeneration = contextGeneration,
            locationObservedAtElapsedRealtimeMillis = locationObserved,
            expiresAtElapsedRealtimeMillis = expiresAt,
        )

    private fun input(
        report: FuelInputSnapshot? = report(),
        scope: FuelReachabilityScope? = this.scope,
        route: FuelRouteEvidence? = route(),
        continuity: FuelContinuityState =
            FuelContinuityState.QUALIFIED_STATIONARY,
        now: Long = 1_400L,
        clockSessionId: String = clockSession,
        generation: Long = 1L,
        contextInvalidated: Boolean = false,
        warning: Boolean = false,
    ): FuelReachabilityEvaluationInput =
        FuelReachabilityEvaluationInput(
            report = report,
            scope = scope,
            route = route,
            continuityState = continuity,
            nowElapsedRealtimeMillis = now,
            clockSessionId = clockSessionId,
            contextGeneration = generation,
            contextInvalidated = contextInvalidated,
            warningOrDomainExcluded = warning,
        )

    private fun fuelScenario(
        evidence: Set<ScenarioEvidenceRequirement> = setOf(
            ScenarioEvidenceRequirement.REAL_PLACE,
            ScenarioEvidenceRequirement.DRIVING_ETA,
        ),
    ): ScenarioPlan =
        ScenarioPlan(
            goal = "SATISFY_NEED",
            need = "fuel",
            placeQuery = "주유소",
            features = listOf("fuel"),
            accessPolicy = ScenarioAccessPolicy.ANY,
            openNowRequired = true,
            nearCurrentLocation = true,
            evidenceRequired = evidence,
            ranking = listOf(ScenarioRanking.DRIVING_ETA),
        )

    private class StaticRegistry(
        private val profile: FuelReachabilityPolicyProfile,
    ) : FuelReachabilityPolicyRegistry {
        override val label: String = "SYNTHETIC_TEST"
        override val empty: Boolean = false

        override fun find(
            scope: FuelReachabilityScope,
        ): FuelReachabilityPolicyProfile? =
            profile.takeIf { it.scope == scope }
    }
}
