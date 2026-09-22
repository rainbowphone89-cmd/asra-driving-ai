package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.common.objects.KNPOI
import com.kakaomobility.knsdk.common.objects.KNPOIDestinationType
import com.kakaomobility.knsdk.common.objects.KNPOILinkFilterType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportedDestinationReconstructionTest {
    private fun <T> value(value: T) = ActiveGuidanceRead.value(value)
    private fun <T> sdkNull() = ActiveGuidanceRead.sdkNull<T>()
    private fun <T> readError() = ActiveGuidanceRead.readError<T>()
    private fun <T> unsupported() = ActiveGuidanceRead.unsupported<T>()

    private fun source(
        x: ActiveGuidanceRead<Int> = value(314863),
        y: ActiveGuidanceRead<Int> = value(544022),
        poiId: ActiveGuidanceRead<String> = value("abc"),
        rpFlag: ActiveGuidanceRead<String> = value(""),
        linkFilter: ActiveGuidanceRead<String> =
            value(KNPOILinkFilterType.KNPOILinkFilterType_None.toString()),
        destination: ActiveGuidanceRead<String> =
            value(KNPOIDestinationType.KNPOIDestinationType_Destination.toString()),
        indoor: ActiveGuidanceTargetExtensionState =
            ActiveGuidanceTargetExtensionState.SDK_NULL,
    ) = ActiveGuidancePoiObservation(
        x,
        y,
        poiId,
        rpFlag,
        linkFilter,
        destination,
        indoor,
    )

    private fun matched(source: ActiveGuidancePoiObservation = source()): KNPOI {
        val result = SupportedDestinationReconstructor.reconstruct(source)
        assertEquals(SupportedDestinationReconstructor.MATCHED_STATUS, result.status)
        assertTrue(result.matched)
        assertNull(result.reason)
        return assertNotNull(result.poi).let { result.poi!! }
    }

    @Test fun exactCoordinatesAndSupportedProjectionRoundTrip() {
        val input = source(x = value(Int.MIN_VALUE), y = value(Int.MAX_VALUE))
        val poi = matched(input)
        assertEquals(Int.MIN_VALUE, poi.pos.x)
        assertEquals(Int.MAX_VALUE, poi.pos.y)
        assertEquals(input.linkFilterType.value, poi.linkFilterType.toString())
        assertEquals(input.destinationType.value, poi.destinationType.toString())
        assertNull(poi.indoorInfo)
    }

    @Test fun poiIdNullEmptyAndValueRemainDistinct() {
        listOf(sdkNull(), value(""), value("abc")).forEach { poiId ->
            val poi = matched(source(poiId = poiId))
            assertEquals(poiId.state, if (poi.poiId == null) {
                ActiveGuidanceReadState.SDK_NULL
            } else {
                ActiveGuidanceReadState.VALUE
            })
            assertEquals(poiId.value, poi.poiId)
        }
    }

    @Test fun rpFlagNullIsRejectedWithoutNormalization() {
        val input = source(rpFlag = sdkNull())
        val result = SupportedDestinationReconstructor.reconstruct(input)
        assertEquals("REJECTED", result.status)
        assertEquals(SupportedDestinationReconstructor.RPFLAG_NULL_REASON, result.reason)
        assertNull(result.poi)
        assertEquals(ActiveGuidanceReadState.SDK_NULL, input.rpFlag.state)
    }

    @Test fun rpFlagEmptyStarAndOpaqueValuesRoundTripExactly() {
        listOf("", "*", "opaque-rp").forEach { rpFlag ->
            assertEquals(rpFlag, matched(source(rpFlag = value(rpFlag))).rpFlag)
        }
    }

    @Test fun everyPinnedLinkFilterEnumMapsAndRoundTripsExactly() {
        val tokens = KNPOILinkFilterType.values().map { it.toString() }
        assertEquals(tokens.size, tokens.distinct().size)
        KNPOILinkFilterType.values().forEach { expected ->
            assertEquals(
                expected,
                matched(source(linkFilter = value(expected.toString()))).linkFilterType,
            )
        }
    }

    @Test fun everyPinnedDestinationEnumMapsAndRoundTripsExactly() {
        val tokens = KNPOIDestinationType.values().map { it.toString() }
        assertEquals(tokens.size, tokens.distinct().size)
        KNPOIDestinationType.values().forEach { expected ->
            assertEquals(
                expected,
                matched(source(destination = value(expected.toString()))).destinationType,
            )
        }
    }

    @Test fun unknownEnumTokensRejectWithoutFallback() {
        listOf(
            source(linkFilter = value("UNKNOWN_LINK_FILTER")),
            source(destination = value("UNKNOWN_DESTINATION")),
        ).forEach { input ->
            val result = SupportedDestinationReconstructor.reconstruct(input)
            assertEquals("REJECTED", result.status)
            assertTrue(result.reason!!.endsWith("_UNMAPPED_OR_AMBIGUOUS"))
            assertNull(result.poi)
        }
    }

    @Test fun requiredEnumNonValueStatesReject() {
        listOf(
            source(linkFilter = sdkNull()),
            source(linkFilter = readError()),
            source(linkFilter = unsupported()),
            source(destination = sdkNull()),
            source(destination = readError()),
            source(destination = unsupported()),
        ).forEach { input ->
            val result = SupportedDestinationReconstructor.reconstruct(input)
            assertEquals("REJECTED", result.status)
            assertTrue(result.reason!!.endsWith("_NOT_VALUE"))
            assertNull(result.poi)
        }
    }

    @Test fun onlySdkNullIndoorExtensionIsAdmitted() {
        matched(source(indoor = ActiveGuidanceTargetExtensionState.SDK_NULL))
        listOf(
            ActiveGuidanceTargetExtensionState.VALUE_PRESENT_UNSUPPORTED,
            ActiveGuidanceTargetExtensionState.READ_ERROR,
            ActiveGuidanceTargetExtensionState.UNSUPPORTED,
        ).forEach { state ->
            val result = SupportedDestinationReconstructor.reconstruct(source(indoor = state))
            assertEquals("TARGET_EXTENSION_NOT_SDK_NULL", result.reason)
            assertNull(result.poi)
        }
    }

    @Test fun coordinateNonValueStatesReject() {
        listOf(
            source(x = sdkNull()),
            source(x = readError()),
            source(x = unsupported()),
            source(y = sdkNull()),
            source(y = readError()),
            source(y = unsupported()),
        ).forEach { input ->
            val result = SupportedDestinationReconstructor.reconstruct(input)
            assertEquals("REJECTED", result.status)
            assertTrue(result.reason!!.startsWith("KATEC_"))
            assertNull(result.poi)
        }
    }

    @Test fun unreadablePoiIdAndRpFlagReject() {
        listOf(
            source(poiId = readError()),
            source(poiId = unsupported()),
            source(rpFlag = readError()),
            source(rpFlag = unsupported()),
        ).forEach { input ->
            val result = SupportedDestinationReconstructor.reconstruct(input)
            assertEquals("REJECTED", result.status)
            assertNull(result.poi)
        }
    }

    @Test fun postConstructionProjectionMismatchRejectsAndReturnsNoPoi() {
        val input = source()
        val result = SupportedDestinationReconstructor.reconstructWithProjector(input) {
            input.copy(katecX = value(input.katecX.value!! + 1))
        }
        assertEquals("ROUNDTRIP_MISMATCH", result.status)
        assertEquals("SUPPORTED_PROJECTION_NOT_EXACT", result.reason)
        assertNull(result.poi)
    }

    @Test fun sourceProjectionIsUnchangedAfterSuccessAndFailure() {
        val successSource = source()
        val successCopy = successSource.copy()
        matched(successSource)
        assertEquals(successCopy, successSource)

        val failureSource = source(rpFlag = sdkNull())
        val failureCopy = failureSource.copy()
        SupportedDestinationReconstructor.reconstruct(failureSource)
        assertEquals(failureCopy, failureSource)
    }

    @Test fun reconstructionsAndPositionsAreIndependent() {
        val input = source()
        val a = matched(input)
        val b = matched(input)
        assertNotSame(a, b)
        assertNotSame(a.pos, b.pos)

        val replacement = KNPOILinkFilterType.values().first { it != a.linkFilterType }
        a.linkFilterType = replacement
        assertFalse(a.linkFilterType == b.linkFilterType)
        assertEquals(input.linkFilterType.value, b.linkFilterType.toString())
        assertEquals(input.linkFilterType.value, source().linkFilterType.value)
    }

    @Test fun realPinnedConstructorNormalizesNullRpFlagToStar() {
        val poi = KNPOI(
            "D_DIAGNOSTIC",
            1,
            2,
            null,
            null,
            null,
        )
        assertEquals("*", poi.rpFlag)
    }

    @Test fun sanitizedDiagnosticContainsNoTargetValuesOrAuthorityClaim() {
        val input = source(poiId = value("PRIVATE_ID"), rpFlag = value("PRIVATE_FLAG"))
        val text = SupportedDestinationReconstructor.reconstruct(input).toSanitizedDiagnostic()
        assertTrue(text.contains(SupportedDestinationReconstructor.MATCHED_STATUS))
        assertTrue(text.contains("hidden_arrival_link_equivalence=UNKNOWN"))
        assertTrue(text.contains("planning_dispatch=false"))
        assertTrue(text.contains("fuel_execution=OFF"))
        assertFalse(text.contains("PRIVATE_ID"))
        assertFalse(text.contains("PRIVATE_FLAG"))
        assertFalse(text.contains("PLANNING_READY"))
        assertFalse(text.contains("G6_ACTIVE_READY"))
        assertFalse(text.contains("EXECUTION_READY"))
    }
}
