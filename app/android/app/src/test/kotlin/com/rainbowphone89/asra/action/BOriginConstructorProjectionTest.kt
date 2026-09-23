package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.common.objects.KNPOIDestinationType
import com.kakaomobility.knsdk.common.objects.KNPOILinkFilterType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BOriginConstructorProjectionTest {
    private fun matched(
        input: BOriginConstructorInput = BOriginConstructorInput(314863, 544022),
    ): BOriginConstructorProjectionResult {
        val result = BOriginConstructorProjectionCharacterizer.characterize(input)
        assertEquals(BOriginConstructorProjectionCharacterizer.MATCHED_STATUS, result.status)
        assertTrue(result.constructorProjectionMatched)
        assertNull(result.reason)
        return result
    }

    @Test fun realPinnedConstructorProducesExactFrozenProjection() {
        val input = BOriginConstructorInput(314863, 544022)
        val poi = BOriginConstructorProjectionCharacterizer.constructCandidateForTest(input)
        val projection = BOriginConstructorProjectionCharacterizer.projectCandidateForTest(poi)

        assertEquals(input.x, projection.x)
        assertEquals(input.y, projection.y)
        assertNull(projection.address)
        assertNull(projection.poiId)
        assertEquals("*", projection.rpFlag)
        assertTrue(projection.indoorInfoIsNull)
        assertEquals(
            KNPOILinkFilterType.KNPOILinkFilterType_None,
            projection.linkFilterType,
        )
        assertEquals(
            KNPOIDestinationType.KNPOIDestinationType_Destination,
            projection.destinationType,
        )
        matched(input)
    }

    @Test fun representativePositiveZeroAndNegativeIntsRoundTripExactly() {
        listOf(
            BOriginConstructorInput(314863, 544022),
            BOriginConstructorInput(0, 0),
            BOriginConstructorInput(-314863, -544022),
            BOriginConstructorInput(-1, 1),
        ).forEach { input ->
            matched(input)
            val projection = BOriginConstructorProjectionCharacterizer.projectCandidateForTest(
                BOriginConstructorProjectionCharacterizer.constructCandidateForTest(input),
            )
            assertEquals(input.x, projection.x)
            assertEquals(input.y, projection.y)
        }
    }

    @Test fun intMinMaxAndMixedBoundariesTransportWithoutClamp() {
        listOf(
            BOriginConstructorInput(Int.MIN_VALUE, Int.MAX_VALUE),
            BOriginConstructorInput(Int.MAX_VALUE, Int.MIN_VALUE),
            BOriginConstructorInput(Int.MIN_VALUE, Int.MIN_VALUE),
            BOriginConstructorInput(Int.MAX_VALUE, Int.MAX_VALUE),
        ).forEach { input ->
            matched(input)
            val projection = BOriginConstructorProjectionCharacterizer.projectCandidateForTest(
                BOriginConstructorProjectionCharacterizer.constructCandidateForTest(input),
            )
            assertEquals(input.x, projection.x)
            assertEquals(input.y, projection.y)
        }
    }

    @Test fun nullRpFlagInputNormalizesExactlyToStar() {
        val input = BOriginConstructorInput(1, 2)
        val poi = BOriginConstructorProjectionCharacterizer.constructCandidateForTest(input)
        assertEquals("*", poi.rpFlag)
        matched(input)
    }

    @Test fun pinnedDefaultsProjectNullIndoorAndExactTypedEnums() {
        val poi = BOriginConstructorProjectionCharacterizer.constructCandidateForTest(
            BOriginConstructorInput(1, 2),
        )
        assertNull(poi.indoorInfo)
        assertEquals(
            KNPOILinkFilterType.KNPOILinkFilterType_None,
            poi.linkFilterType,
        )
        assertEquals(
            KNPOIDestinationType.KNPOIDestinationType_Destination,
            poi.destinationType,
        )
    }

    @Test fun nullAddressAndPoiIdRemainNull() {
        val poi = BOriginConstructorProjectionCharacterizer.constructCandidateForTest(
            BOriginConstructorInput(1, 2),
        )
        assertNull(poi.address)
        assertNull(poi.poiId)
    }

    @Test fun equalScalarConstructionsHaveIndependentObjectsAndPositions() {
        val input = BOriginConstructorInput(314863, 544022)
        val first = BOriginConstructorProjectionCharacterizer.constructCandidateForTest(input)
        val second = BOriginConstructorProjectionCharacterizer.constructCandidateForTest(input)
        assertNotSame(first, second)
        assertNotSame(first.pos, second.pos)
        assertEquals(first.pos.x, second.pos.x)
        assertEquals(first.pos.y, second.pos.y)
    }

    @Test fun sourceInputRemainsImmutableOnSuccessAndFailure() {
        val input = BOriginConstructorInput(314863, 544022)
        val copy = input.copy()
        matched(input)
        assertEquals(copy, input)

        val failure = BOriginConstructorProjectionCharacterizer.characterizeWithSeams(
            input,
            constructor = { throw IllegalStateException("private constructor detail") },
        )
        assertEquals(copy, input)
        assertEquals("CONSTRUCTION_ERROR", failure.status)
    }

    @Test fun constructorExceptionRejectsWithTypedSanitizedReason() {
        val result = BOriginConstructorProjectionCharacterizer.characterizeWithSeams(
            BOriginConstructorInput(1, 2),
            constructor = { throw IllegalArgumentException("secret coordinate") },
        )
        assertEquals("CONSTRUCTION_ERROR", result.status)
        assertEquals("B_ORIGIN_KNPOI_CONSTRUCTION_FAILED", result.reason)
        assertFalse(result.constructorProjectionMatched)
        assertFalse(result.toSanitizedDiagnostic().contains("secret coordinate"))
    }

    @Test fun getterExceptionRejectsWithTypedSanitizedReason() {
        val result = BOriginConstructorProjectionCharacterizer.characterizeWithSeams(
            BOriginConstructorInput(1, 2),
            projector = { throw IllegalStateException("private getter detail") },
        )
        assertEquals("PROJECTION_ERROR", result.status)
        assertEquals("B_ORIGIN_PUBLIC_PROJECTION_READ_FAILED", result.reason)
        assertFalse(result.constructorProjectionMatched)
        assertFalse(result.toSanitizedDiagnostic().contains("private getter detail"))
    }

    @Test fun everyRequiredUnexpectedProjectionRejectsFailClosed() {
        val input = BOriginConstructorInput(10, 20)
        val expected = BOriginConstructorProjectionCharacterizer.expectedProjectionForTest(input)
        val mismatches = listOf(
            expected.copy(x = 11),
            expected.copy(y = 21),
            expected.copy(address = "unexpected"),
            expected.copy(poiId = "unexpected"),
            expected.copy(rpFlag = ""),
            expected.copy(indoorInfoIsNull = false),
            expected.copy(
                linkFilterType = KNPOILinkFilterType.values().first {
                    it != expected.linkFilterType
                },
            ),
            expected.copy(
                destinationType = KNPOIDestinationType.values().first {
                    it != expected.destinationType
                },
            ),
        )

        mismatches.forEach { mismatch ->
            val result = BOriginConstructorProjectionCharacterizer.characterizeWithSeams(
                input,
                projector = { mismatch },
            )
            assertEquals("PROJECTION_MISMATCH", result.status)
            assertEquals("B_ORIGIN_PUBLIC_PROJECTION_NOT_EXACT", result.reason)
            assertFalse(result.constructorProjectionMatched)
        }
    }

    @Test fun unsupportedRecipeVersionRejectsBeforeConstruction() {
        var constructed = false
        val result = BOriginConstructorProjectionCharacterizer.characterizeWithSeams(
            BOriginConstructorInput(1, 2, recipeVersion = "UNKNOWN_RECIPE"),
            constructor = {
                constructed = true
                throw AssertionError("must not run")
            },
        )
        assertEquals("REJECTED", result.status)
        assertEquals("RECIPE_VERSION_UNSUPPORTED", result.reason)
        assertFalse(constructed)
    }

    @Test fun detachedDiagnosticIsCoordinateFreeAndNeverAuthority() {
        val input = BOriginConstructorInput(314863, 544022)
        val result = matched(input)
        val text = result.toSanitizedDiagnostic()

        assertTrue(text.contains(BOriginConstructorProjectionCharacterizer.MATCHED_STATUS))
        assertTrue(text.contains("constructor_projection_matched=true"))
        assertTrue(text.contains("planning_dispatch=false"))
        assertTrue(text.contains("execution_authorized=false"))
        assertTrue(text.contains("factory_acceptance_proven=false"))
        assertTrue(text.contains("routeability_proven=false"))
        assertTrue(text.contains("same_context=SAME_CONTEXT_UNPROVEN"))
        assertTrue(text.contains("atomicity=UNPROVEN"))
        assertTrue(text.contains("fuel_execution=OFF"))
        assertFalse(text.contains(input.x.toString()))
        assertFalse(text.contains(input.y.toString()))
        assertFalse(text.contains("@"))
        assertFalse(text.contains("PLANNING_READY"))
        assertFalse(text.contains("G6_ACTIVE_READY"))
        assertFalse(text.contains("EXECUTION_READY"))
    }
}
