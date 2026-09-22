package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.KNCarFuel
import com.kakaomobility.knsdk.KNCarType
import com.kakaomobility.knsdk.KNCarUsage
import com.kakaomobility.knsdk.KNFreightCarType
import com.kakaomobility.knsdk.KNPredefinedOptionType
import com.kakaomobility.knsdk.trip.knrouteconfiguration.KNRouteConfiguration
import com.kakaomobility.knsdk.trip.knrouteconfiguration.KNRouteConfiguration_AutonomousDrivingOption
import com.kakaomobility.knsdk.trip.knrouteconfiguration.KNRouteConfiguration_FreightOption
import com.kakaomobility.knsdk.trip.knrouteconfiguration.KNRouteConfiguration_PreferredRouteOption

/**
 * D-095 offline-only reconstruction of a copied route-configuration
 * projection. It accepts no active SDK object and carries no planning or
 * effective-provider-context authority.
 */
object RouteConfigurationReconstructor {
    const val MATCHED_STATUS =
        "ROUTE_CONFIGURATION_RECONSTRUCTION_MATCHED_DIAGNOSTIC_ONLY"

    fun reconstruct(
        source: ActiveGuidanceConfigurationObservation,
    ): RouteConfigurationReconstructionResult = reconstructWithHooks(
        source = source,
        constructor = ::constructConfiguration,
        projector = ::projectConfiguration,
    )

    internal fun reconstructWithHooks(
        source: ActiveGuidanceConfigurationObservation,
        constructor: (AdmittedConfigurationParts) -> KNRouteConfiguration,
        projector: (KNRouteConfiguration) -> ActiveGuidanceRouteConfigurationProjection,
    ): RouteConfigurationReconstructionResult {
        val requestBinding = RouteConfigurationRequestBindingEvidence.copyOf(source)
        val projection = source.routeConfiguration.requiredValue()
            ?: return rejected(
                reason = "ROUTE_CONFIGURATION_NOT_VALUE",
                requestBinding = requestBinding,
            )

        val carTypeToken = projection.carType.requiredValue()
            ?: return rejected("CAR_TYPE_NOT_VALUE", requestBinding)
        val fuelToken = projection.fuel.requiredValue()
            ?: return rejected("FUEL_NOT_VALUE", requestBinding)
        val useHipass = projection.useHipass.requiredValue()
            ?: return rejected("USE_HIPASS_NOT_VALUE", requestBinding)
        val usageToken = projection.usage.requiredValue()
            ?: return rejected("USAGE_NOT_VALUE", requestBinding)
        val carWidth = projection.carWidth.requiredValue()
            ?: return rejected("CAR_WIDTH_NOT_VALUE", requestBinding)
        val carHeight = projection.carHeight.requiredValue()
            ?: return rejected("CAR_HEIGHT_NOT_VALUE", requestBinding)
        val carLength = projection.carLength.requiredValue()
            ?: return rejected("CAR_LENGTH_NOT_VALUE", requestBinding)
        val carWeight = projection.carWeight.requiredValue()
            ?: return rejected("CAR_WEIGHT_NOT_VALUE", requestBinding)

        val carType = exactUniqueEnum(KNCarType.values(), carTypeToken)
            ?: return rejected("CAR_TYPE_UNMAPPED_OR_AMBIGUOUS", requestBinding)
        val fuel = exactUniqueEnum(KNCarFuel.values(), fuelToken)
            ?: return rejected("FUEL_UNMAPPED_OR_AMBIGUOUS", requestBinding)
        val usage = exactUniqueEnum(KNCarUsage.values(), usageToken)
            ?: return rejected("USAGE_UNMAPPED_OR_AMBIGUOUS", requestBinding)

        val freight = try {
            admitFreight(projection)
        } catch (_: Throwable) {
            return constructionError(requestBinding)
        }
        if (freight is NestedAdmission.Rejected) {
            return rejected(freight.reason, requestBinding)
        }
        val autonomous = try {
            admitAutonomous(projection)
        } catch (_: Throwable) {
            return constructionError(requestBinding)
        }
        if (autonomous is NestedAdmission.Rejected) {
            return rejected(autonomous.reason, requestBinding)
        }
        val preferred = try {
            admitPreferred(projection)
        } catch (_: Throwable) {
            return constructionError(requestBinding)
        }
        if (preferred is NestedAdmission.Rejected) {
            return rejected(preferred.reason, requestBinding)
        }

        freight as NestedAdmission.Admitted
        autonomous as NestedAdmission.Admitted
        preferred as NestedAdmission.Admitted
        val parts = AdmittedConfigurationParts(
            carType = carType,
            fuel = fuel,
            useHipass = useHipass,
            usage = usage,
            carWidth = carWidth,
            carHeight = carHeight,
            carLength = carLength,
            carWeight = carWeight,
            freightOption = freight.value as KNRouteConfiguration_FreightOption?,
            autonomousDrivingOption =
                autonomous.value as KNRouteConfiguration_AutonomousDrivingOption,
            preferredRouteOption = preferred.value as KNRouteConfiguration_PreferredRouteOption?,
        )

        val reconstructed = try {
            constructor(parts)
        } catch (_: Throwable) {
            return RouteConfigurationReconstructionResult(
                status = "CONSTRUCTION_ERROR",
                reason = "ROUTE_CONFIGURATION_CONSTRUCTION_FAILED",
                requestBinding = requestBinding,
            )
        }

        val roundTrip = try {
            projector(reconstructed)
        } catch (_: Throwable) {
            return RouteConfigurationReconstructionResult(
                status = "ROUNDTRIP_READ_ERROR",
                reason = "ROUTE_CONFIGURATION_PROJECTION_READ_FAILED",
                requestBinding = requestBinding,
            )
        }
        if (roundTrip != projection) {
            return RouteConfigurationReconstructionResult(
                status = "ROUNDTRIP_MISMATCH",
                reason = "ROUTE_CONFIGURATION_PROJECTION_NOT_EXACT",
                requestBinding = requestBinding,
            )
        }

        return RouteConfigurationReconstructionResult(
            status = MATCHED_STATUS,
            configuration = reconstructed,
            requestBinding = requestBinding,
            freightState = if (parts.freightOption == null) "ABSENT" else "PRESENT",
            autonomousState = "PRESENT",
            preferredState = if (parts.preferredRouteOption == null) "ABSENT" else "PRESENT",
            enumMappingComplete = true,
            roundTripExact = true,
            independentObjectGraph = true,
        )
    }

    private fun admitFreight(
        source: ActiveGuidanceRouteConfigurationProjection,
    ): NestedAdmission {
        return when (source.freightOption.state) {
        ActiveGuidanceReadState.SDK_NULL -> {
            if (listOf(
                    source.freightAvoidUTurn,
                    source.freightAvoidLaneCnt,
                    source.freightAvoidWaterProtection,
                    source.freightAvoidCityRestriction,
                ).all { it.state == ActiveGuidanceReadState.SDK_NULL }
            ) {
                NestedAdmission.Admitted(null)
            } else {
                NestedAdmission.Rejected("FREIGHT_ABSENCE_CHILD_STATE_INCONSISTENT")
            }
        }
        ActiveGuidanceReadState.VALUE -> {
            if (source.freightOption.value != true) {
                return NestedAdmission.Rejected("FREIGHT_PRESENCE_NOT_TRUE")
            }
            val avoidUTurn = source.freightAvoidUTurn.requiredValue()
                ?: return NestedAdmission.Rejected("FREIGHT_AVOID_UTURN_NOT_VALUE")
            val avoidLaneCnt = source.freightAvoidLaneCnt.requiredValue()
                ?: return NestedAdmission.Rejected("FREIGHT_AVOID_LANE_COUNT_NOT_VALUE")
            val avoidWater = source.freightAvoidWaterProtection.requiredValue()
                ?: return NestedAdmission.Rejected("FREIGHT_AVOID_WATER_NOT_VALUE")
            val cityToken = source.freightAvoidCityRestriction.requiredValue()
                ?: return NestedAdmission.Rejected("FREIGHT_CITY_RESTRICTION_NOT_VALUE")
            val city = exactUniqueEnum(KNFreightCarType.values(), cityToken)
                ?: return NestedAdmission.Rejected(
                    "FREIGHT_CITY_RESTRICTION_UNMAPPED_OR_AMBIGUOUS",
                )
            NestedAdmission.Admitted(
                KNRouteConfiguration_FreightOption(
                    avoidUTurn,
                    avoidLaneCnt,
                    avoidWater,
                    city,
                ),
            )
        }
        ActiveGuidanceReadState.READ_ERROR ->
            NestedAdmission.Rejected("FREIGHT_PARENT_READ_ERROR")
        ActiveGuidanceReadState.UNSUPPORTED ->
            NestedAdmission.Rejected("FREIGHT_PARENT_UNSUPPORTED")
        }
    }

    private fun admitAutonomous(
        source: ActiveGuidanceRouteConfigurationProjection,
    ): NestedAdmission {
        return when (source.autonomousDrivingOption.state) {
        ActiveGuidanceReadState.VALUE -> {
            if (source.autonomousDrivingOption.value != true) {
                return NestedAdmission.Rejected("AUTONOMOUS_PRESENCE_NOT_TRUE")
            }
            val useLink = source.autonomousUseAutonomousDrivingLink.requiredValue()
                ?: return NestedAdmission.Rejected("AUTONOMOUS_USE_LINK_NOT_VALUE")
            val oddId = source.autonomousOddId.requiredValue()
                ?: return NestedAdmission.Rejected("AUTONOMOUS_ODD_ID_NOT_VALUE")
            NestedAdmission.Admitted(
                KNRouteConfiguration_AutonomousDrivingOption(useLink, oddId),
            )
        }
        ActiveGuidanceReadState.SDK_NULL ->
            NestedAdmission.Rejected("AUTONOMOUS_REQUIRED")
        ActiveGuidanceReadState.READ_ERROR ->
            NestedAdmission.Rejected("AUTONOMOUS_PARENT_READ_ERROR")
        ActiveGuidanceReadState.UNSUPPORTED ->
            NestedAdmission.Rejected("AUTONOMOUS_PARENT_UNSUPPORTED")
        }
    }

    private fun admitPreferred(
        source: ActiveGuidanceRouteConfigurationProjection,
    ): NestedAdmission {
        return when (source.preferredRouteOption.state) {
        ActiveGuidanceReadState.SDK_NULL -> {
            if (listOf(
                    source.preferredPredefinedOptionType,
                    source.preferredPredefinedOptionExtra,
                ).all { it.state == ActiveGuidanceReadState.SDK_NULL }
            ) {
                NestedAdmission.Admitted(null)
            } else {
                NestedAdmission.Rejected("PREFERRED_ABSENCE_CHILD_STATE_INCONSISTENT")
            }
        }
        ActiveGuidanceReadState.VALUE -> {
            if (source.preferredRouteOption.value != true) {
                return NestedAdmission.Rejected("PREFERRED_PRESENCE_NOT_TRUE")
            }
            val typeToken = source.preferredPredefinedOptionType.requiredValue()
                ?: return NestedAdmission.Rejected("PREFERRED_TYPE_NOT_VALUE")
            val type = exactUniqueEnum(KNPredefinedOptionType.values(), typeToken)
                ?: return NestedAdmission.Rejected("PREFERRED_TYPE_UNMAPPED_OR_AMBIGUOUS")
            val extra = when (source.preferredPredefinedOptionExtra.state) {
                ActiveGuidanceReadState.VALUE -> source.preferredPredefinedOptionExtra.value
                ActiveGuidanceReadState.SDK_NULL -> null
                ActiveGuidanceReadState.READ_ERROR,
                ActiveGuidanceReadState.UNSUPPORTED,
                -> return NestedAdmission.Rejected("PREFERRED_EXTRA_NOT_READABLE_NULLABLE")
            }
            NestedAdmission.Admitted(
                KNRouteConfiguration_PreferredRouteOption(type, extra),
            )
        }
        ActiveGuidanceReadState.READ_ERROR ->
            NestedAdmission.Rejected("PREFERRED_PARENT_READ_ERROR")
        ActiveGuidanceReadState.UNSUPPORTED ->
            NestedAdmission.Rejected("PREFERRED_PARENT_UNSUPPORTED")
        }
    }

    private fun constructConfiguration(
        parts: AdmittedConfigurationParts,
    ) = KNRouteConfiguration(
        parts.carType,
        parts.fuel,
        parts.useHipass,
        parts.usage,
        parts.carWidth,
        parts.carHeight,
        parts.carLength,
        parts.carWeight,
        parts.freightOption,
        parts.autonomousDrivingOption,
        parts.preferredRouteOption,
    )

    private fun projectConfiguration(
        configuration: KNRouteConfiguration,
    ): ActiveGuidanceRouteConfigurationProjection {
        val freight = configuration.freightOption
        val autonomous = configuration.autonomousDrivingOption
        val preferred = configuration.preferredRouteOption
        return ActiveGuidanceRouteConfigurationProjection(
            carType = ActiveGuidanceRead.value(configuration.carType.toString()),
            fuel = ActiveGuidanceRead.value(configuration.fuel.toString()),
            useHipass = ActiveGuidanceRead.value(configuration.useHipass),
            usage = ActiveGuidanceRead.value(configuration.usage.toString()),
            carWidth = ActiveGuidanceRead.value(configuration.carWidth),
            carHeight = ActiveGuidanceRead.value(configuration.carHeight),
            carLength = ActiveGuidanceRead.value(configuration.carLength),
            carWeight = ActiveGuidanceRead.value(configuration.carWeight),
            freightOption = freight.presenceRead(),
            freightAvoidUTurn = freight?.avoidUTurn.toRead(),
            freightAvoidLaneCnt = freight?.avoidLaneCnt.toRead(),
            freightAvoidWaterProtection = freight?.avoidWaterProtection.toRead(),
            freightAvoidCityRestriction = freight?.avoidCityRestriction?.toString().toRead(),
            autonomousDrivingOption = ActiveGuidanceRead.value(true),
            autonomousUseAutonomousDrivingLink =
                ActiveGuidanceRead.value(autonomous.useAutonomousDrivingLink),
            autonomousOddId = ActiveGuidanceRead.value(autonomous.oddId),
            preferredRouteOption = preferred.presenceRead(),
            preferredPredefinedOptionType =
                preferred?.predefinedOptionType?.toString().toRead(),
            preferredPredefinedOptionExtra = preferred?.predefinedOptionExtra.toRead(),
        )
    }

    private fun <T> ActiveGuidanceRead<T>.requiredValue(): T? =
        if (state == ActiveGuidanceReadState.VALUE) value else null

    private fun <T> exactUniqueEnum(values: Array<T>, token: String): T? =
        values.filter { it.toString() == token }.singleOrNull()

    private fun Any?.presenceRead(): ActiveGuidanceRead<Boolean> =
        if (this == null) ActiveGuidanceRead.sdkNull() else ActiveGuidanceRead.value(true)

    private fun <T : Any> T?.toRead(): ActiveGuidanceRead<T> =
        this?.let(ActiveGuidanceRead.Companion::value) ?: ActiveGuidanceRead.sdkNull()

    private fun rejected(
        reason: String,
        requestBinding: RouteConfigurationRequestBindingEvidence,
    ) = RouteConfigurationReconstructionResult(
        status = "REJECTED",
        reason = reason,
        requestBinding = requestBinding,
    )

    private fun constructionError(
        requestBinding: RouteConfigurationRequestBindingEvidence,
    ) = RouteConfigurationReconstructionResult(
        status = "CONSTRUCTION_ERROR",
        reason = "NESTED_CONFIGURATION_CONSTRUCTION_FAILED",
        requestBinding = requestBinding,
    )

    internal data class AdmittedConfigurationParts(
        val carType: KNCarType,
        val fuel: KNCarFuel,
        val useHipass: Boolean,
        val usage: KNCarUsage,
        val carWidth: Int,
        val carHeight: Int,
        val carLength: Int,
        val carWeight: Int,
        val freightOption: KNRouteConfiguration_FreightOption?,
        val autonomousDrivingOption: KNRouteConfiguration_AutonomousDrivingOption,
        val preferredRouteOption: KNRouteConfiguration_PreferredRouteOption?,
    )

    private sealed interface NestedAdmission {
        data class Admitted(val value: Any?) : NestedAdmission
        data class Rejected(val reason: String) : NestedAdmission
    }
}

data class RouteConfigurationRequestBindingEvidence(
    val useMultiRoute: ActiveGuidanceRead<Boolean>,
    val routePriority: ActiveGuidanceRead<String>,
    val routeAvoidOptions: ActiveGuidanceRead<Int>,
) {
    val complete: Boolean
        get() = useMultiRoute.state == ActiveGuidanceReadState.VALUE &&
            routePriority.state == ActiveGuidanceReadState.VALUE &&
            routeAvoidOptions.state == ActiveGuidanceReadState.VALUE

    companion object {
        fun copyOf(source: ActiveGuidanceConfigurationObservation) =
            RouteConfigurationRequestBindingEvidence(
                useMultiRoute = source.useMultiRoute.copy(),
                routePriority = source.routePriority.copy(),
                routeAvoidOptions = source.routeAvoidOptions.copy(),
            )
    }
}

data class RouteConfigurationReconstructionResult(
    val status: String,
    val reason: String? = null,
    val configuration: KNRouteConfiguration? = null,
    val requestBinding: RouteConfigurationRequestBindingEvidence,
    val freightState: String = "INVALID",
    val autonomousState: String = "INVALID",
    val preferredState: String = "INVALID",
    val enumMappingComplete: Boolean = false,
    val roundTripExact: Boolean = false,
    val independentObjectGraph: Boolean = false,
) {
    init {
        require(
            (status == RouteConfigurationReconstructor.MATCHED_STATUS) ==
                (configuration != null),
        )
    }

    val matched: Boolean
        get() = status == RouteConfigurationReconstructor.MATCHED_STATUS

    fun toSanitizedDiagnostic(): String = buildString {
        append("G6_ROUTE_CONFIG_RECONSTRUCTION")
        append("\nmode=OFFLINE_DIAGNOSTIC")
        append("\nstatus=").append(status)
        append("\nreason=").append(reason ?: "NONE")
        append("\ntop_level_complete=").append(matched)
        append("\nfreight_state=").append(freightState)
        append("\nautonomous_state=").append(autonomousState)
        append("\npreferred_state=").append(preferredState)
        append("\nenum_mapping_complete=").append(enumMappingComplete)
        append("\nroundtrip_exact=").append(roundTripExact)
        append("\nindependent_object_graph=").append(independentObjectGraph)
        append("\nrequest_binding_complete=").append(requestBinding.complete)
        append("\neffective_context=UNKNOWN")
        append("\nplanning_dispatch=false")
        append("\nfuel_execution=OFF")
    }
}
