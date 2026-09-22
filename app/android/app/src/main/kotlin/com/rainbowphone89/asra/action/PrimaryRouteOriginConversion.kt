package com.rainbowphone89.asra.action

import kotlin.math.abs

/**
 * D-094 offline-only representation conversion for copied primary-route
 * origin scalars. It carries no location freshness, routing, or execution
 * authority.
 */
object PrimaryRouteOriginConverter {
    const val POLICY_VERSION = "KATEC_DOUBLE_TO_INT_TIES_EVEN_V1"
    const val MATCHED_STATUS = "ORIGIN_REPRESENTATION_CONVERSION_MATCHED_DIAGNOSTIC_ONLY"

    private val minimum = Int.MIN_VALUE.toDouble()
    private val maximum = Int.MAX_VALUE.toDouble()

    fun convert(
        originX: ActiveGuidanceRead<Double>,
        originY: ActiveGuidanceRead<Double>,
    ): PrimaryRouteOriginConversionResult =
        convertWithRounder(originX, originY, Math::rint)

    internal fun convertWithRounder(
        originX: ActiveGuidanceRead<Double>,
        originY: ActiveGuidanceRead<Double>,
        rounder: (Double) -> Double,
    ): PrimaryRouteOriginConversionResult {
        val x = convertAxis("X", originX, rounder)
        if (x is AxisConversion.Rejected) {
            return rejected(originX, originY, x.reason)
        }
        val y = convertAxis("Y", originY, rounder)
        if (y is AxisConversion.Rejected) {
            return rejected(originX, originY, y.reason)
        }

        x as AxisConversion.Matched
        y as AxisConversion.Matched
        return PrimaryRouteOriginConversionResult(
            status = MATCHED_STATUS,
            originXReadState = originX.state,
            originYReadState = originY.state,
            admission = PrimaryRouteOriginAdmission(
                sourceX = x.source,
                sourceY = y.source,
                convertedX = x.converted,
                convertedY = y.converted,
                errorX = x.error,
                errorY = y.error,
                policyVersion = POLICY_VERSION,
            ),
        )
    }

    private fun convertAxis(
        axis: String,
        observation: ActiveGuidanceRead<Double>,
        rounder: (Double) -> Double,
    ): AxisConversion {
        if (observation.state != ActiveGuidanceReadState.VALUE) {
            return AxisConversion.Rejected("ORIGIN_${axis}_NOT_VALUE")
        }
        val source = observation.value!!
        if (!source.isFinite()) {
            return AxisConversion.Rejected("ORIGIN_${axis}_NOT_FINITE")
        }
        if (source < minimum || source > maximum) {
            return AxisConversion.Rejected("ORIGIN_${axis}_OUT_OF_RANGE")
        }

        val rounded = rounder(source)
        if (!rounded.isFinite()) {
            return AxisConversion.Rejected("ORIGIN_${axis}_ROUNDED_NOT_FINITE")
        }
        if (rounded % 1.0 != 0.0) {
            return AxisConversion.Rejected("ORIGIN_${axis}_ROUNDED_NOT_INTEGRAL")
        }
        if (rounded < minimum || rounded > maximum) {
            return AxisConversion.Rejected("ORIGIN_${axis}_ROUNDED_OUT_OF_RANGE")
        }

        // Conversion is permitted only after finite, integral, and range checks.
        val converted = rounded.toInt()
        val backConverted = converted.toDouble()
        if (backConverted != rounded) {
            return AxisConversion.Rejected("ORIGIN_${axis}_INT_ROUNDTRIP_MISMATCH")
        }
        val error = abs(source - backConverted)
        if (!error.isFinite() || error > 0.5) {
            return AxisConversion.Rejected("ORIGIN_${axis}_ERROR_BOUND_EXCEEDED")
        }
        return AxisConversion.Matched(source, converted, error)
    }

    private fun rejected(
        originX: ActiveGuidanceRead<Double>,
        originY: ActiveGuidanceRead<Double>,
        reason: String,
    ) = PrimaryRouteOriginConversionResult(
        status = "REJECTED",
        reason = reason,
        originXReadState = originX.state,
        originYReadState = originY.state,
    )

    private sealed interface AxisConversion {
        data class Matched(
            val source: Double,
            val converted: Int,
            val error: Double,
        ) : AxisConversion

        data class Rejected(val reason: String) : AxisConversion
    }
}

data class PrimaryRouteOriginAdmission(
    val sourceX: Double,
    val sourceY: Double,
    val convertedX: Int,
    val convertedY: Int,
    val errorX: Double,
    val errorY: Double,
    val policyVersion: String,
)

data class PrimaryRouteOriginConversionResult(
    val status: String,
    val reason: String? = null,
    val originXReadState: ActiveGuidanceReadState,
    val originYReadState: ActiveGuidanceReadState,
    val admission: PrimaryRouteOriginAdmission? = null,
) {
    init {
        require(
            (status == PrimaryRouteOriginConverter.MATCHED_STATUS) ==
                (admission != null),
        )
    }

    val matched: Boolean
        get() = status == PrimaryRouteOriginConverter.MATCHED_STATUS

    fun toSanitizedDiagnostic(): String = buildString {
        append("PRIMARY_ROUTE_ORIGIN_CONVERSION")
        append("\norigin_conversion_status=").append(status)
        append("\norigin_conversion_reason=").append(reason ?: "NONE")
        append("\norigin_x_read_state=").append(originXReadState)
        append("\norigin_y_read_state=").append(originYReadState)
        append("\norigin_conversion_policy=").append(
            PrimaryRouteOriginConverter.POLICY_VERSION,
        ).append(" (APP_LOCAL)")
        append("\nposition_accuracy=UNKNOWN")
        append("\nheading_semantics=UNKNOWN")
        append("\ndirection_semantics=UNKNOWN")
        append("\ncarriageway_semantics=UNKNOWN")
        append("\nmeasurement_freshness=UNKNOWN")
        append("\nplanning_dispatch=false")
        append("\nfuel_execution=OFF")
    }
}
