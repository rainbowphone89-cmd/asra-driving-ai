package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.common.objects.KNPOI
import com.kakaomobility.knsdk.common.objects.KNPOIDestinationType
import com.kakaomobility.knsdk.common.objects.KNPOILinkFilterType

/**
 * D-093 offline-only supported destination reconstruction.
 *
 * This consumes copied scalar observations. It has no active-guidance, trip,
 * route, location, search, provider, or Fuel authority.
 */
object SupportedDestinationReconstructor {
    const val MATCHED_STATUS = "TARGET_RECONSTRUCTION_MATCHED_DIAGNOSTIC_ONLY"
    const val RPFLAG_NULL_REASON = "RPFLAG_NULL_NOT_ROUNDTRIPPABLE"

    private const val DIAGNOSTIC_NAME = "D_DIAGNOSTIC"

    fun reconstruct(
        source: ActiveGuidancePoiObservation,
    ): SupportedDestinationReconstructionResult =
        reconstructWithProjector(source, ::projectSupportedFields)

    internal fun reconstructWithProjector(
        source: ActiveGuidancePoiObservation,
        projector: (KNPOI) -> ActiveGuidancePoiObservation,
    ): SupportedDestinationReconstructionResult =
        reconstructWithStages(source, projector, {})

    private fun reconstructWithStages(
        source: ActiveGuidancePoiObservation,
        projector: (KNPOI) -> ActiveGuidancePoiObservation,
        stage: (String) -> Unit,
    ): SupportedDestinationReconstructionResult {
        val x = source.katecX.requiredValue()
            ?: return rejected("KATEC_X_NOT_VALUE")
        val y = source.katecY.requiredValue()
            ?: return rejected("KATEC_Y_NOT_VALUE")
        val poiId = source.poiId.nullableStringOrRejected()
            ?: return rejected("POIID_NOT_READABLE_NULLABLE")
        val rpFlag = when (source.rpFlag.state) {
            ActiveGuidanceReadState.VALUE -> source.rpFlag.value!!
            ActiveGuidanceReadState.SDK_NULL -> return rejected(RPFLAG_NULL_REASON)
            ActiveGuidanceReadState.READ_ERROR -> return rejected("RPFLAG_READ_ERROR")
            ActiveGuidanceReadState.UNSUPPORTED -> return rejected("RPFLAG_UNSUPPORTED")
        }
        val linkFilterToken = source.linkFilterType.requiredValue()
            ?: return rejected("LINK_FILTER_TYPE_NOT_VALUE")
        val destinationToken = source.destinationType.requiredValue()
            ?: return rejected("DESTINATION_TYPE_NOT_VALUE")
        if (source.indoorInfoState != ActiveGuidanceTargetExtensionState.SDK_NULL) {
            return rejected("TARGET_EXTENSION_NOT_SDK_NULL")
        }

        val linkFilterType = exactUniqueEnum(
            KNPOILinkFilterType.values(),
            linkFilterToken,
        ) ?: return rejected("LINK_FILTER_TYPE_UNMAPPED_OR_AMBIGUOUS")
        val destinationType = exactUniqueEnum(
            KNPOIDestinationType.values(),
            destinationToken,
        ) ?: return rejected("DESTINATION_TYPE_UNMAPPED_OR_AMBIGUOUS")

        val reconstructed = try {
            stage("D_CONSTRUCTION")
            KNPOI(
                DIAGNOSTIC_NAME,
                x,
                y,
                null,
                poiId.value,
                rpFlag,
            ).apply {
                this.linkFilterType = linkFilterType
                this.destinationType = destinationType
            }
        } catch (_: Throwable) {
            return SupportedDestinationReconstructionResult(
                status = "CONSTRUCTION_ERROR",
                reason = "SUPPORTED_KNPOI_CONSTRUCTION_FAILED",
            )
        }

        val roundTrip = try {
            stage("D_READBACK")
            projector(reconstructed)
        } catch (_: Throwable) {
            return SupportedDestinationReconstructionResult(
                status = "ROUNDTRIP_MISMATCH",
                reason = "SUPPORTED_PROJECTION_READ_FAILED",
            )
        }
        if (roundTrip != source) {
            return SupportedDestinationReconstructionResult(
                status = "ROUNDTRIP_MISMATCH",
                reason = "SUPPORTED_PROJECTION_NOT_EXACT",
            )
        }

        return SupportedDestinationReconstructionResult(
            status = MATCHED_STATUS,
            poi = reconstructed,
        )
    }

    /** Shares the exact supported constructor and projector with the ordinary reconstruction. */
    internal fun reconstructForAdapter(
        source: ActiveGuidancePoiObservation,
        stage: (String) -> Unit,
        fault: BOnlyGraphProjectionFaultForTest,
    ): SupportedDestinationReconstructionResult =
        reconstructWithStages(source, { poi ->
            val observed = projectSupportedFields(poi)
            if (fault == BOnlyGraphProjectionFaultForTest.DESTINATION_LINK_FILTER_MISMATCH) {
                observed.copy(linkFilterType = ActiveGuidanceRead.readError<String>())
            } else observed
        }, stage)

    private fun rejected(reason: String) = SupportedDestinationReconstructionResult(
        status = "REJECTED",
        reason = reason,
    )

    private fun <T> ActiveGuidanceRead<T>.requiredValue(): T? =
        if (state == ActiveGuidanceReadState.VALUE) value else null

    private data class NullableStringAdmission(val value: String?)

    private fun ActiveGuidanceRead<String>.nullableStringOrRejected(): NullableStringAdmission? =
        when (state) {
            ActiveGuidanceReadState.VALUE -> NullableStringAdmission(value!!)
            ActiveGuidanceReadState.SDK_NULL -> NullableStringAdmission(null)
            ActiveGuidanceReadState.READ_ERROR,
            ActiveGuidanceReadState.UNSUPPORTED,
            -> null
        }

    private fun <T> exactUniqueEnum(values: Array<T>, token: String): T? {
        val matches = values.filter { it.toString() == token }
        return matches.singleOrNull()
    }

    private fun projectSupportedFields(poi: KNPOI): ActiveGuidancePoiObservation {
        val position = poi.pos
        return ActiveGuidancePoiObservation(
            katecX = ActiveGuidanceRead.value(position.x),
            katecY = ActiveGuidanceRead.value(position.y),
            poiId = poi.poiId.toRead(),
            rpFlag = poi.rpFlag.toRead(),
            linkFilterType = ActiveGuidanceRead.value(poi.linkFilterType.toString()),
            destinationType = ActiveGuidanceRead.value(poi.destinationType.toString()),
            indoorInfoState = if (poi.indoorInfo == null) {
                ActiveGuidanceTargetExtensionState.SDK_NULL
            } else {
                ActiveGuidanceTargetExtensionState.VALUE_PRESENT_UNSUPPORTED
            },
        )
    }

    private fun String?.toRead(): ActiveGuidanceRead<String> =
        this?.let(ActiveGuidanceRead.Companion::value) ?: ActiveGuidanceRead.sdkNull()
}

data class SupportedDestinationReconstructionResult(
    val status: String,
    val reason: String? = null,
    val poi: KNPOI? = null,
) {
    init {
        require((status == SupportedDestinationReconstructor.MATCHED_STATUS) == (poi != null))
    }

    val matched: Boolean
        get() = status == SupportedDestinationReconstructor.MATCHED_STATUS

    fun toSanitizedDiagnostic(): String = buildString {
        append("SUPPORTED_D_RECONSTRUCTION")
        append("\nstatus=").append(status)
        append("\nreason=").append(reason ?: "NONE")
        append("\nhidden_arrival_link_equivalence=UNKNOWN")
        append("\nplanning_dispatch=false")
        append("\nfuel_execution=OFF")
    }
}
