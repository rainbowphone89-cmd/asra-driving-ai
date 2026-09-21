package com.rainbowphone89.asra.action

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FuelInputEvidenceTest {
    @Test
    fun plannerAddsMandatoryFuelFloorAndDoesNotUseGenericFallback() {
        val plan = ScenarioExecutionPlanner.plan(
            fuelScenario(
                evidence = setOf(
                    ScenarioEvidenceRequirement.REAL_PLACE,
                    ScenarioEvidenceRequirement.DRIVING_ETA,
                ),
            ),
        )

        assertEquals(ScenarioAdapter.FUEL, plan.adapter)
        assertTrue(
            plan.requiredEvidence.containsAll(
                ScenarioExecutionPlanner.FUEL_REQUIRED_FLOOR,
            ),
        )
        assertTrue(ScenarioEvidenceRequirement.RANGE_INPUT in plan.requiredEvidence)
        assertTrue(ScenarioEvidenceRequirement.OPEN_AT_ARRIVAL in plan.requiredEvidence)
        assertTrue(ScenarioEvidenceRequirement.REACHABILITY in plan.requiredEvidence)
    }

    @Test
    fun userReportedKilometersAndMetersNormalizeExplicitly() {
        val session = FuelInputSession()

        val km = session.stage(
            rangeValueText = "80.5",
            rangeUnitText = "km",
            fuelTypeText = "휘발유",
            nowEpochMillis = 1000L,
        )
        assertTrue(km.valid)
        assertEquals(80_500.0, km.draft!!.normalizedMeters, 0.0001)
        assertEquals(FuelProduct.REGULAR_GASOLINE, km.draft.fuelProduct)
        assertNull(session.currentConfirmed(1000L))

        val confirmed = session.confirm(
            expectedRevision = km.draft.revision,
            nowEpochMillis = 1100L,
        )
        assertTrue(confirmed.confirmed)
        assertEquals("USER_REPORTED", confirmed.snapshot!!.source)
        assertEquals(80_500.0, confirmed.snapshot.normalizedMeters, 0.0001)

        val meters = session.stage(
            rangeValueText = "1250",
            rangeUnitText = "m",
            fuelTypeText = "경유",
            nowEpochMillis = 1200L,
        )
        assertTrue(meters.valid)
        assertEquals(1250.0, meters.draft!!.normalizedMeters, 0.0001)
        assertEquals(FuelProduct.DIESEL, meters.draft.fuelProduct)
        assertNull(session.currentConfirmed(1200L))
    }

    @Test
    fun invalidRangeAndNonDistanceUnitsAreRejected() {
        val session = FuelInputSession()

        assertFalse(session.stage("0", "km", "휘발유").valid)
        assertFalse(session.stage("-1", "km", "휘발유").valid)
        assertFalse(session.stage("10", "L", "휘발유").valid)
        assertFalse(session.stage("50", "%", "휘발유").valid)
        assertFalse(session.stage("NaN", "km", "휘발유").valid)
    }

    @Test
    fun unknownFuelIsRejected() {
        val session = FuelInputSession()
        val result = session.stage(
            rangeValueText = "50",
            rangeUnitText = "km",
            fuelTypeText = "수소",
        )

        assertFalse(result.valid)
        assertNull(result.draft)
    }

    @Test
    fun confirmationIsRevisionBoundAndEditInvalidatesOldSnapshot() {
        val session = FuelInputSession()
        val first = session.stage("50", "km", "휘발유", nowEpochMillis = 1000L)
        val firstRevision = first.draft!!.revision

        val confirmed = session.confirm(
            expectedRevision = firstRevision,
            nowEpochMillis = 1100L,
        )
        assertTrue(confirmed.confirmed)
        assertEquals(firstRevision, session.currentConfirmed(1200L)!!.revision)

        val edited = session.stage("45", "km", "휘발유", nowEpochMillis = 1300L)
        assertTrue(edited.valid)
        assertNull(session.currentConfirmed(1300L))

        val staleConfirm = session.confirm(
            expectedRevision = firstRevision,
            nowEpochMillis = 1400L,
        )
        assertFalse(staleConfirm.confirmed)
        assertNull(staleConfirm.snapshot)
    }

    @Test
    fun confirmedUserReportStillCannotAuthorizeFuelExecution() {
        val scenario = fuelScenario(
            evidence = setOf(
                ScenarioEvidenceRequirement.REAL_PLACE,
                ScenarioEvidenceRequirement.DRIVING_ETA,
            ),
        )
        val executionPlan = ScenarioExecutionPlanner.plan(scenario)
        val session = FuelInputSession()
        val draft = session.stage("70", "km", "경유", nowEpochMillis = 1000L).draft!!
        val snapshot = session.confirm(
            expectedRevision = draft.revision,
            nowEpochMillis = 1100L,
        ).snapshot!!

        val evidence = FuelInputEvidenceGate.assess(
            scenario = scenario,
            requiredEvidence = executionPlan.requiredEvidence,
            snapshot = snapshot,
            nowEpochMillis = 1200L,
        )

        assertTrue(ScenarioEvidenceRequirement.RANGE_INPUT in evidence.verified)
        assertTrue(ScenarioEvidenceRequirement.REAL_PLACE in evidence.missingRequired)
        assertTrue(ScenarioEvidenceRequirement.FEATURE_MATCH in evidence.missingRequired)
        assertTrue(ScenarioEvidenceRequirement.OPEN_NOW in evidence.missingRequired)
        assertTrue(ScenarioEvidenceRequirement.OPEN_AT_ARRIVAL in evidence.missingRequired)
        assertTrue(ScenarioEvidenceRequirement.DRIVING_ETA in evidence.missingRequired)
        assertTrue(ScenarioEvidenceRequirement.REACHABILITY in evidence.missingRequired)
        assertFalse(evidence.executable)
    }

    @Test
    fun verifiedWithNullSatisfiedIsNotPositiveEvidence() {
        val scenario = fuelScenario(
            evidence = setOf(ScenarioEvidenceRequirement.RANGE_INPUT),
        )

        val bundle = ScenarioEvidenceBroker.assess(
            scenario = scenario,
            adapter = ScenarioAdapter.FUEL,
            realPlaceVerified = false,
            drivingEtaVerified = false,
            providerRecords = listOf(
                ScenarioEvidenceRecord(
                    requirement = ScenarioEvidenceRequirement.RANGE_INPUT,
                    status = ScenarioEvidenceStatus.VERIFIED,
                    source = "TEST",
                    satisfied = null,
                ),
            ),
        )

        assertFalse(ScenarioEvidenceRequirement.RANGE_INPUT in bundle.verified)
        assertTrue(ScenarioEvidenceRequirement.RANGE_INPUT in bundle.missingRequired)
        assertFalse(bundle.executable)
    }

    @Test
    fun staleOrConflictingFuelEvidenceRemainsBlocked() {
        val scenario = fuelScenario(
            evidence = setOf(ScenarioEvidenceRequirement.RANGE_INPUT),
        )

        val stale = ScenarioEvidenceBroker.assess(
            scenario = scenario,
            adapter = ScenarioAdapter.FUEL,
            realPlaceVerified = false,
            drivingEtaVerified = false,
            providerRecords = listOf(
                ScenarioEvidenceRecord(
                    requirement = ScenarioEvidenceRequirement.RANGE_INPUT,
                    status = ScenarioEvidenceStatus.STALE,
                    source = "TEST",
                    satisfied = true,
                ),
            ),
        )
        assertFalse(stale.executable)

        val conflict = ScenarioEvidenceBroker.assess(
            scenario = scenario,
            adapter = ScenarioAdapter.FUEL,
            realPlaceVerified = false,
            drivingEtaVerified = false,
            providerRecords = listOf(
                ScenarioEvidenceRecord(
                    requirement = ScenarioEvidenceRequirement.RANGE_INPUT,
                    status = ScenarioEvidenceStatus.VERIFIED,
                    source = "TEST_A",
                    satisfied = true,
                ),
                ScenarioEvidenceRecord(
                    requirement = ScenarioEvidenceRequirement.RANGE_INPUT,
                    status = ScenarioEvidenceStatus.CONFLICT,
                    source = "TEST_B",
                    satisfied = null,
                ),
            ),
        )
        assertFalse(conflict.executable)
    }

    @Test
    fun restroomPlannerAndEvidenceRegressionStayExecutable() {
        val scenario = ScenarioPlan(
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

        val executionPlan = ScenarioExecutionPlanner.plan(scenario)
        assertEquals(ScenarioAdapter.PUBLIC_RESTROOM, executionPlan.adapter)
        assertEquals(scenario.evidenceRequired, executionPlan.requiredEvidence)

        val evidence = ScenarioEvidenceBroker.assess(
            scenario = scenario,
            adapter = ScenarioAdapter.PUBLIC_RESTROOM,
            realPlaceVerified = true,
            drivingEtaVerified = true,
            featureMatchVerified = true,
            providerRecords = listOf(
                ScenarioEvidenceRecord(
                    requirement = ScenarioEvidenceRequirement.ACCESS_POLICY,
                    status = ScenarioEvidenceStatus.VERIFIED,
                    source = "TEST_OFFICIAL",
                    satisfied = true,
                ),
                ScenarioEvidenceRecord(
                    requirement = ScenarioEvidenceRequirement.OPEN_NOW,
                    status = ScenarioEvidenceStatus.VERIFIED,
                    source = "TEST_OFFICIAL",
                    satisfied = true,
                ),
            ),
        )

        assertTrue(evidence.executable)
        assertTrue(evidence.missingRequired.isEmpty())
    }

    private fun fuelScenario(
        evidence: Set<ScenarioEvidenceRequirement>,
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
}
