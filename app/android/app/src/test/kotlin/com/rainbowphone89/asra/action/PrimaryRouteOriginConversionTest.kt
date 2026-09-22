package com.rainbowphone89.asra.action

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrimaryRouteOriginConversionTest {
    private fun <T> value(value: T) = ActiveGuidanceRead.value(value)
    private fun <T> sdkNull() = ActiveGuidanceRead.sdkNull<T>()
    private fun <T> readError() = ActiveGuidanceRead.readError<T>()
    private fun <T> unsupported() = ActiveGuidanceRead.unsupported<T>()

    private fun matched(x: Double, y: Double = 0.0): PrimaryRouteOriginAdmission {
        val result = PrimaryRouteOriginConverter.convert(value(x), value(y))
        assertEquals(PrimaryRouteOriginConverter.MATCHED_STATUS, result.status)
        assertTrue(result.matched)
        assertNull(result.reason)
        return result.admission!!
    }

    @Test fun frozenPolicyExamplesUseNearestTiesToEven() {
        assertEquals(10, matched(10.25).convertedX)
        assertEquals(21, matched(20.75).convertedX)
        assertEquals(10, matched(10.5).convertedX)
        assertEquals(12, matched(11.5).convertedX)
        assertEquals(-10, matched(-10.5).convertedX)
        assertEquals(-12, matched(-11.5).convertedX)
    }

    @Test fun positiveHalfTiesChooseEvenIntegers() {
        mapOf(10.5 to 10, 11.5 to 12, 12.5 to 12, 13.5 to 14).forEach {
            (source, expected) -> assertEquals(expected, matched(source).convertedX)
        }
    }

    @Test fun negativeHalfTiesChooseEvenIntegers() {
        mapOf(-10.5 to -10, -11.5 to -12, -12.5 to -12, -13.5 to -14).forEach {
            (source, expected) -> assertEquals(expected, matched(source).convertedX)
        }
    }

    @Test fun representativeNonHalfValuesUseNearestIntegerSymmetrically() {
        mapOf(
            10.49 to 10,
            10.51 to 11,
            -10.49 to -10,
            -10.51 to -11,
            1.25 to 1,
            1.75 to 2,
            -1.25 to -1,
            -1.75 to -2,
        ).forEach { (source, expected) ->
            assertEquals(expected, matched(source).convertedX)
        }
    }

    @Test fun bothAxesRequireValueReadState() {
        listOf(sdkNull<Double>(), readError<Double>(), unsupported<Double>()).forEach { invalid ->
            val xResult = PrimaryRouteOriginConverter.convert(invalid, value(0.0))
            assertEquals("ORIGIN_X_NOT_VALUE", xResult.reason)
            assertNull(xResult.admission)

            val yResult = PrimaryRouteOriginConverter.convert(value(0.0), invalid)
            assertEquals("ORIGIN_Y_NOT_VALUE", yResult.reason)
            assertNull(yResult.admission)
        }
    }

    @Test fun eachAxisRejectsEveryNonFiniteValue() {
        listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).forEach {
            invalid ->
            val xResult = PrimaryRouteOriginConverter.convert(value(invalid), value(0.0))
            assertEquals("ORIGIN_X_NOT_FINITE", xResult.reason)
            assertNull(xResult.admission)

            val yResult = PrimaryRouteOriginConverter.convert(value(0.0), value(invalid))
            assertEquals("ORIGIN_Y_NOT_FINITE", yResult.reason)
            assertNull(yResult.admission)
        }
    }

    @Test fun exactIntBoundariesAreAcceptedWithoutOverflow() {
        val admission = matched(Int.MIN_VALUE.toDouble(), Int.MAX_VALUE.toDouble())
        assertEquals(Int.MIN_VALUE, admission.convertedX)
        assertEquals(Int.MAX_VALUE, admission.convertedY)
        assertEquals(0.0, admission.errorX, 0.0)
        assertEquals(0.0, admission.errorY, 0.0)
    }

    @Test fun valuesOutsideClosedIntDomainRejectBeforeRounding() {
        val below = Math.nextDown(Int.MIN_VALUE.toDouble())
        val above = Math.nextUp(Int.MAX_VALUE.toDouble())
        assertEquals(
            "ORIGIN_X_OUT_OF_RANGE",
            PrimaryRouteOriginConverter.convert(value(below), value(0.0)).reason,
        )
        assertEquals(
            "ORIGIN_Y_OUT_OF_RANGE",
            PrimaryRouteOriginConverter.convert(value(0.0), value(above)).reason,
        )
    }

    @Test fun immediatelyInsideRepresentableBoundaryValuesAreAccepted() {
        val nearMin = Math.nextUp(Int.MIN_VALUE.toDouble())
        val nearMax = Math.nextDown(Int.MAX_VALUE.toDouble())
        val admission = matched(nearMin, nearMax)
        assertEquals(Int.MIN_VALUE, admission.convertedX)
        assertEquals(Int.MAX_VALUE, admission.convertedY)
        assertTrue(admission.errorX <= 0.5)
        assertTrue(admission.errorY <= 0.5)
    }

    @Test fun positiveAndNegativeZeroBothConvertToIntZero() {
        val admission = matched(+0.0, -0.0)
        assertEquals(0, admission.convertedX)
        assertEquals(0, admission.convertedY)
        assertEquals(
            java.lang.Double.doubleToRawLongBits(+0.0),
            java.lang.Double.doubleToRawLongBits(admission.sourceX),
        )
        assertEquals(
            java.lang.Double.doubleToRawLongBits(-0.0),
            java.lang.Double.doubleToRawLongBits(admission.sourceY),
        )
    }

    @Test fun perAxisNumericErrorNeverExceedsHalfCoordinateUnit() {
        listOf(0.5, -0.5, 100.499999, -100.499999, 100.5, -100.5).forEach {
            source ->
            val admission = matched(source)
            assertTrue(admission.errorX >= 0.0)
            assertTrue(admission.errorX <= 0.5)
            assertEquals(
                admission.convertedX.toDouble(),
                Math.rint(source),
                0.0,
            )
        }
    }

    @Test fun postRoundFiniteIntegralAndRangeChecksAreFailClosed() {
        assertEquals(
            "ORIGIN_X_ROUNDED_NOT_FINITE",
            PrimaryRouteOriginConverter.convertWithRounder(
                value(0.0),
                value(0.0),
            ) { Double.POSITIVE_INFINITY }.reason,
        )
        assertEquals(
            "ORIGIN_X_ROUNDED_NOT_INTEGRAL",
            PrimaryRouteOriginConverter.convertWithRounder(
                value(0.0),
                value(0.0),
            ) { 0.25 }.reason,
        )
        assertEquals(
            "ORIGIN_X_ROUNDED_OUT_OF_RANGE",
            PrimaryRouteOriginConverter.convertWithRounder(
                value(0.0),
                value(0.0),
            ) { Int.MAX_VALUE.toDouble() + 1.0 }.reason,
        )
    }

    @Test fun errorBoundExcessIsRejectedBeforeAnyAdmission() {
        val result = PrimaryRouteOriginConverter.convertWithRounder(
            value(10.0),
            value(20.0),
        ) { it + 1.0 }
        assertEquals("ORIGIN_X_ERROR_BOUND_EXCEEDED", result.reason)
        assertNull(result.admission)
    }

    @Test fun resultIsImmutableCopyOfScalarInputValues() {
        var xHolder = value(10.25)
        var yHolder = value(-10.51)
        val result = PrimaryRouteOriginConverter.convert(xHolder, yHolder)
        xHolder = value(99.0)
        yHolder = value(88.0)

        assertEquals(10.25, result.admission!!.sourceX, 0.0)
        assertEquals(-10.51, result.admission!!.sourceY, 0.0)
        assertEquals(10, result.admission!!.convertedX)
        assertEquals(-11, result.admission!!.convertedY)
        assertEquals(99.0, xHolder.value!!, 0.0)
        assertEquals(88.0, yHolder.value!!, 0.0)
    }

    @Test fun sanitizedDiagnosticNeverPrintsCoordinatesOrReadinessClaims() {
        val privateX = 314863.25
        val privateY = 544022.75
        val result = PrimaryRouteOriginConverter.convert(value(privateX), value(privateY))
        val text = result.toSanitizedDiagnostic()

        assertTrue(text.contains(PrimaryRouteOriginConverter.MATCHED_STATUS))
        assertTrue(text.contains(PrimaryRouteOriginConverter.POLICY_VERSION))
        assertTrue(text.contains("origin_x_read_state=VALUE"))
        assertTrue(text.contains("origin_y_read_state=VALUE"))
        assertTrue(text.contains("position_accuracy=UNKNOWN"))
        assertTrue(text.contains("planning_dispatch=false"))
        assertTrue(text.contains("fuel_execution=OFF"))
        assertFalse(text.contains(privateX.toString()))
        assertFalse(text.contains(privateY.toString()))
        assertFalse(text.contains(result.admission!!.convertedX.toString()))
        assertFalse(text.contains(result.admission!!.convertedY.toString()))
        assertFalse(text.contains("PLANNING_READY"))
        assertFalse(text.contains("G6_ACTIVE_READY"))
        assertFalse(text.contains("EXECUTION_READY"))
    }
}
