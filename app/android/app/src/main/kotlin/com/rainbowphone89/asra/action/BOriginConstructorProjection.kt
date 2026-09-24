package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.common.objects.KNPOI
import com.kakaomobility.knsdk.common.objects.KNPOIDestinationType
import com.kakaomobility.knsdk.common.objects.KNPOILinkFilterType

/**
 * D-113 offline-only characterization of B_ORIGIN_CONSTRUCTOR_RECIPE_V1.
 *
 * This class constructs and reads one ephemeral pinned-SDK KNPOI candidate.
 * It owns no live lease/profile, retains no SDK object, and grants no factory,
 * routing, guidance, provider, or Fuel authority.
 */
object BOriginConstructorProjectionCharacterizer {
    const val RECIPE_VERSION = "B_ORIGIN_CONSTRUCTOR_RECIPE_V1"
    const val MATCHED_STATUS =
        "B_ORIGIN_CONSTRUCTOR_PROJECTION_MATCHED_DIAGNOSTIC_ONLY"

    private const val DIAGNOSTIC_NAME = "B_ORIGIN_DIAGNOSTIC"

    fun characterize(
        input: BOriginConstructorInput,
    ): BOriginConstructorProjectionResult =
        characterizeWithSeams(input, ::constructCandidate, ::projectPublicFields)

    internal fun characterizeWithSeams(
        input: BOriginConstructorInput,
        constructor: (BOriginConstructorInput) -> KNPOI = ::constructCandidate,
        projector: (KNPOI) -> BOriginConstructorProjection = ::projectPublicFields,
    ): BOriginConstructorProjectionResult {
        if (input.recipeVersion != RECIPE_VERSION) {
            return rejected("RECIPE_VERSION_UNSUPPORTED")
        }

        val candidate = try {
            constructor(input)
        } catch (_: Exception) {
            return BOriginConstructorProjectionResult(
                status = "CONSTRUCTION_ERROR",
                reason = "B_ORIGIN_KNPOI_CONSTRUCTION_FAILED",
            )
        }

        val actual = try {
            projector(candidate)
        } catch (_: Exception) {
            return BOriginConstructorProjectionResult(
                status = "PROJECTION_ERROR",
                reason = "B_ORIGIN_PUBLIC_PROJECTION_READ_FAILED",
            )
        }

        if (actual != expectedProjection(input)) {
            return BOriginConstructorProjectionResult(
                status = "PROJECTION_MISMATCH",
                reason = "B_ORIGIN_PUBLIC_PROJECTION_NOT_EXACT",
            )
        }

        return BOriginConstructorProjectionResult(status = MATCHED_STATUS)
    }

    /** One-attempt adapter preparation; stage callbacks exist only in the internal test arrangement. */
    internal fun constructCheckedForAdapter(
        input: BOriginConstructorInput,
        stage: (String) -> Unit,
        fault: BOnlyGraphProjectionFaultForTest,
    ): KNPOI? {
        if (input.recipeVersion != RECIPE_VERSION) return null
        stage("O_CONSTRUCTION")
        val candidate = constructCandidate(input)
        stage("O_READBACK")
        val actual = projectPublicFields(candidate)
        val observed = if (fault == BOnlyGraphProjectionFaultForTest.ORIGIN_LINK_FILTER_MISMATCH) {
            actual.copy(
                linkFilterType = KNPOILinkFilterType.values().first {
                    it != actual.linkFilterType
                },
            )
        } else actual
        return if (observed == expectedProjection(input)) candidate else null
    }

    /**
     * Internal deterministic evidence seam. Returned objects are not retained
     * by this component and cannot become live/profile/call authority.
     */
    internal fun constructCandidateForTest(input: BOriginConstructorInput): KNPOI =
        constructCandidate(input)

    internal fun projectCandidateForTest(poi: KNPOI): BOriginConstructorProjection =
        projectPublicFields(poi)

    internal fun expectedProjectionForTest(
        input: BOriginConstructorInput,
    ): BOriginConstructorProjection = expectedProjection(input)

    private fun constructCandidate(input: BOriginConstructorInput): KNPOI =
        KNPOI(
            DIAGNOSTIC_NAME,
            input.x,
            input.y,
            null,
            null,
            null,
        )

    private fun projectPublicFields(poi: KNPOI): BOriginConstructorProjection {
        val position = poi.pos
        return BOriginConstructorProjection(
            x = position.x,
            y = position.y,
            address = poi.address,
            poiId = poi.poiId,
            rpFlag = poi.rpFlag,
            indoorInfoIsNull = poi.indoorInfo == null,
            linkFilterType = poi.linkFilterType,
            destinationType = poi.destinationType,
        )
    }

    private fun expectedProjection(
        input: BOriginConstructorInput,
    ) = BOriginConstructorProjection(
        x = input.x,
        y = input.y,
        address = null,
        poiId = null,
        rpFlag = "*",
        indoorInfoIsNull = true,
        linkFilterType = KNPOILinkFilterType.KNPOILinkFilterType_None,
        destinationType = KNPOIDestinationType.KNPOIDestinationType_Destination,
    )

    private fun rejected(reason: String) = BOriginConstructorProjectionResult(
        status = "REJECTED",
        reason = reason,
    )
}

data class BOriginConstructorInput(
    val x: Int,
    val y: Int,
    val recipeVersion: String = BOriginConstructorProjectionCharacterizer.RECIPE_VERSION,
)

internal data class BOriginConstructorProjection(
    val x: Int,
    val y: Int,
    val address: String?,
    val poiId: String?,
    val rpFlag: String,
    val indoorInfoIsNull: Boolean,
    val linkFilterType: KNPOILinkFilterType,
    val destinationType: KNPOIDestinationType,
)

data class BOriginConstructorProjectionResult(
    val status: String,
    val reason: String? = null,
) {
    init {
        require(
            (status == BOriginConstructorProjectionCharacterizer.MATCHED_STATUS) ==
                (reason == null),
        )
    }

    val constructorProjectionMatched: Boolean
        get() = status == BOriginConstructorProjectionCharacterizer.MATCHED_STATUS

    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val factoryAcceptanceProven: Boolean get() = false
    val routeabilityProven: Boolean get() = false
    val fuelExecution: String get() = "OFF"

    fun toSanitizedDiagnostic(): String = buildString {
        append("B_ORIGIN_CONSTRUCTOR_PROJECTION")
        append("\nstatus=").append(status)
        append("\nreason=").append(reason ?: "NONE")
        append("\nrecipe=").append(
            BOriginConstructorProjectionCharacterizer.RECIPE_VERSION,
        )
        append("\nconstructor_projection_matched=").append(constructorProjectionMatched)
        append("\nplanning_dispatch=false")
        append("\nexecution_authorized=false")
        append("\nfactory_acceptance_proven=false")
        append("\nrouteability_proven=false")
        append("\nsame_context=SAME_CONTEXT_UNPROVEN")
        append("\natomicity=UNPROVEN")
        append("\nfuel_execution=OFF")
    }
}
