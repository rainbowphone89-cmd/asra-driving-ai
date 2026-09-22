package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.KNCarFuel
import com.kakaomobility.knsdk.KNCarType
import com.kakaomobility.knsdk.KNCarUsage
import com.kakaomobility.knsdk.KNFreightCarType
import com.kakaomobility.knsdk.KNPredefinedOptionType
import com.kakaomobility.knsdk.trip.knrouteconfiguration.KNRouteConfiguration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteConfigurationReconstructionTest {
    private fun <T> value(value: T) = ActiveGuidanceRead.value(value)
    private fun <T> sdkNull() = ActiveGuidanceRead.sdkNull<T>()
    private fun <T> readError() = ActiveGuidanceRead.readError<T>()
    private fun <T> unsupported() = ActiveGuidanceRead.unsupported<T>()

    private fun projection(
        carType: ActiveGuidanceRead<String> = value(KNCarType.values().first().toString()),
        fuel: ActiveGuidanceRead<String> = value(KNCarFuel.values().first().toString()),
        useHipass: ActiveGuidanceRead<Boolean> = value(true),
        usage: ActiveGuidanceRead<String> = value(KNCarUsage.values().first().toString()),
        carWidth: ActiveGuidanceRead<Int> = value(180),
        carHeight: ActiveGuidanceRead<Int> = value(170),
        carLength: ActiveGuidanceRead<Int> = value(450),
        carWeight: ActiveGuidanceRead<Int> = value(1600),
        freightOption: ActiveGuidanceRead<Boolean> = value(true),
        freightAvoidUTurn: ActiveGuidanceRead<Boolean> = value(false),
        freightAvoidLaneCnt: ActiveGuidanceRead<Int> = value(2),
        freightAvoidWaterProtection: ActiveGuidanceRead<Boolean> = value(true),
        freightAvoidCityRestriction: ActiveGuidanceRead<String> =
            value(KNFreightCarType.values().first().toString()),
        autonomousDrivingOption: ActiveGuidanceRead<Boolean> = value(true),
        autonomousUseAutonomousDrivingLink: ActiveGuidanceRead<Boolean> = value(false),
        autonomousOddId: ActiveGuidanceRead<Int> = value(7),
        preferredRouteOption: ActiveGuidanceRead<Boolean> = value(true),
        preferredPredefinedOptionType: ActiveGuidanceRead<String> =
            value(KNPredefinedOptionType.values().first().toString()),
        preferredPredefinedOptionExtra: ActiveGuidanceRead<String> = value("opaque-extra"),
    ) = ActiveGuidanceRouteConfigurationProjection(
        carType,
        fuel,
        useHipass,
        usage,
        carWidth,
        carHeight,
        carLength,
        carWeight,
        freightOption,
        freightAvoidUTurn,
        freightAvoidLaneCnt,
        freightAvoidWaterProtection,
        freightAvoidCityRestriction,
        autonomousDrivingOption,
        autonomousUseAutonomousDrivingLink,
        autonomousOddId,
        preferredRouteOption,
        preferredPredefinedOptionType,
        preferredPredefinedOptionExtra,
    )

    private fun observation(
        routeConfiguration: ActiveGuidanceRead<ActiveGuidanceRouteConfigurationProjection> =
            value(projection()),
        useMultiRoute: ActiveGuidanceRead<Boolean> = value(false),
        priority: ActiveGuidanceRead<String> = value("COPIED_PRIORITY"),
        avoid: ActiveGuidanceRead<Int> = value(0),
    ) = ActiveGuidanceConfigurationObservation(
        routeConfiguration,
        useMultiRoute,
        priority,
        avoid,
    )

    private fun freightAbsent() = projection().copy(
        freightOption = sdkNull(),
        freightAvoidUTurn = sdkNull(),
        freightAvoidLaneCnt = sdkNull(),
        freightAvoidWaterProtection = sdkNull(),
        freightAvoidCityRestriction = sdkNull(),
    )

    private fun preferredAbsent() = projection().copy(
        preferredRouteOption = sdkNull(),
        preferredPredefinedOptionType = sdkNull(),
        preferredPredefinedOptionExtra = sdkNull(),
    )

    private fun matched(
        source: ActiveGuidanceConfigurationObservation = observation(),
    ): KNRouteConfiguration {
        val result = RouteConfigurationReconstructor.reconstruct(source)
        assertEquals(RouteConfigurationReconstructor.MATCHED_STATUS, result.status)
        assertTrue(result.matched)
        assertNull(result.reason)
        return assertNotNull(result.configuration).let { result.configuration!! }
    }

    @Test fun fullyPopulatedRealPinnedConfigurationRoundTripsExactly() {
        val input = projection()
        val config = matched(observation(value(input)))
        assertEquals(input.carType.value, config.carType.toString())
        assertEquals(input.fuel.value, config.fuel.toString())
        assertEquals(input.useHipass.value, config.useHipass)
        assertEquals(input.usage.value, config.usage.toString())
        assertEquals(input.carWidth.value, config.carWidth)
        assertEquals(input.carHeight.value, config.carHeight)
        assertEquals(input.carLength.value, config.carLength)
        assertEquals(input.carWeight.value, config.carWeight)
        assertNotNull(config.freightOption)
        assertNotNull(config.autonomousDrivingOption)
        assertNotNull(config.preferredRouteOption)
    }

    @Test fun everyPinnedTopLevelCarTypeTokenMapsUniquelyAndRoundTrips() {
        val values = KNCarType.values()
        assertEquals(values.size, values.map { it.toString() }.distinct().size)
        values.forEach { expected ->
            assertEquals(
                expected,
                matched(observation(value(projection(carType = value(expected.toString()))))).carType,
            )
        }
    }

    @Test fun everyPinnedTopLevelFuelTokenMapsUniquelyAndRoundTrips() {
        val values = KNCarFuel.values()
        assertEquals(values.size, values.map { it.toString() }.distinct().size)
        values.forEach { expected ->
            assertEquals(
                expected,
                matched(observation(value(projection(fuel = value(expected.toString()))))).fuel,
            )
        }
    }

    @Test fun everyPinnedTopLevelUsageTokenMapsUniquelyAndRoundTrips() {
        val values = KNCarUsage.values()
        assertEquals(values.size, values.map { it.toString() }.distinct().size)
        values.forEach { expected ->
            assertEquals(
                expected,
                matched(observation(value(projection(usage = value(expected.toString()))))).usage,
            )
        }
    }

    @Test fun unknownTopLevelEnumTokensRejectWithoutFallback() {
        listOf(
            projection(carType = value("UNKNOWN_CAR_TYPE")),
            projection(fuel = value("UNKNOWN_FUEL")),
            projection(usage = value("UNKNOWN_USAGE")),
        ).forEach { input ->
            val result = RouteConfigurationReconstructor.reconstruct(observation(value(input)))
            assertEquals("REJECTED", result.status)
            assertTrue(result.reason!!.endsWith("_UNMAPPED_OR_AMBIGUOUS"))
            assertNull(result.configuration)
        }
    }

    @Test fun everyRequiredTopLevelFieldRejectsEveryNonValueState() {
        val invalidStrings = listOf(sdkNull<String>(), readError<String>(), unsupported<String>())
        val invalidBooleans = listOf(sdkNull<Boolean>(), readError<Boolean>(), unsupported<Boolean>())
        val invalidInts = listOf(sdkNull<Int>(), readError<Int>(), unsupported<Int>())
        val inputs = buildList {
            invalidStrings.forEach {
                add(projection(carType = it))
                add(projection(fuel = it))
                add(projection(usage = it))
            }
            invalidBooleans.forEach { add(projection(useHipass = it)) }
            invalidInts.forEach {
                add(projection(carWidth = it))
                add(projection(carHeight = it))
                add(projection(carLength = it))
                add(projection(carWeight = it))
            }
        }
        inputs.forEach { input ->
            val result = RouteConfigurationReconstructor.reconstruct(observation(value(input)))
            assertEquals("REJECTED", result.status)
            assertTrue(result.reason!!.endsWith("_NOT_VALUE"))
            assertNull(result.configuration)
        }
    }

    @Test fun topLevelIntegerFieldsPreserveFullIntDomainWithoutSemanticInference() {
        val input = projection(
            carWidth = value(Int.MIN_VALUE),
            carHeight = value(-1),
            carLength = value(0),
            carWeight = value(Int.MAX_VALUE),
        )
        val config = matched(observation(value(input)))
        assertEquals(Int.MIN_VALUE, config.carWidth)
        assertEquals(-1, config.carHeight)
        assertEquals(0, config.carLength)
        assertEquals(Int.MAX_VALUE, config.carWeight)
    }

    @Test fun routeConfigurationWrapperRequiresValue() {
        listOf(
            sdkNull<ActiveGuidanceRouteConfigurationProjection>(),
            readError<ActiveGuidanceRouteConfigurationProjection>(),
            unsupported<ActiveGuidanceRouteConfigurationProjection>(),
        ).forEach { invalid ->
            val result = RouteConfigurationReconstructor.reconstruct(observation(invalid))
            assertEquals("ROUTE_CONFIGURATION_NOT_VALUE", result.reason)
            assertNull(result.configuration)
        }
    }

    @Test fun freightAbsentWithEveryChildSdkNullRoundTripsAsNull() {
        assertNull(matched(observation(value(freightAbsent()))).freightOption)
    }

    @Test fun freightAbsentRejectsAnyContradictoryOrUnreadableChild() {
        val base = freightAbsent()
        listOf(
            base.copy(freightAvoidUTurn = value(false)),
            base.copy(freightAvoidLaneCnt = readError()),
            base.copy(freightAvoidWaterProtection = unsupported()),
            base.copy(freightAvoidCityRestriction = value("HIDDEN_VALUE")),
        ).forEach { input ->
            val result = RouteConfigurationReconstructor.reconstruct(observation(value(input)))
            assertEquals("FREIGHT_ABSENCE_CHILD_STATE_INCONSISTENT", result.reason)
            assertNull(result.configuration)
        }
    }

    @Test fun freightPresentRequiresEveryChildValue() {
        val base = projection()
        listOf(
            base.copy(freightAvoidUTurn = sdkNull()),
            base.copy(freightAvoidLaneCnt = readError()),
            base.copy(freightAvoidWaterProtection = unsupported()),
            base.copy(freightAvoidCityRestriction = sdkNull()),
        ).forEach { input ->
            val result = RouteConfigurationReconstructor.reconstruct(observation(value(input)))
            assertTrue(result.reason!!.startsWith("FREIGHT_"))
            assertNull(result.configuration)
        }
    }

    @Test fun everyPinnedFreightTypeTokenMapsUniquelyAndRoundTrips() {
        val values = KNFreightCarType.values()
        assertEquals(values.size, values.map { it.toString() }.distinct().size)
        values.forEach { expected ->
            val config = matched(
                observation(
                    value(projection(freightAvoidCityRestriction = value(expected.toString()))),
                ),
            )
            assertEquals(expected, config.freightOption!!.avoidCityRestriction)
        }
    }

    @Test fun freightUnknownTypeAndInvalidParentStatesReject() {
        val inputs = listOf(
            projection(freightAvoidCityRestriction = value("UNKNOWN_FREIGHT")),
            projection(freightOption = value(false)),
            projection(freightOption = readError()),
            projection(freightOption = unsupported()),
        )
        inputs.forEach { input ->
            val result = RouteConfigurationReconstructor.reconstruct(observation(value(input)))
            assertTrue(result.reason!!.startsWith("FREIGHT_"))
            assertNull(result.configuration)
        }
    }

    @Test fun autonomousParentMustBeTrueValue() {
        listOf(
            sdkNull<Boolean>(),
            value(false),
            readError<Boolean>(),
            unsupported<Boolean>(),
        ).forEach { invalid ->
            val result = RouteConfigurationReconstructor.reconstruct(
                observation(value(projection(autonomousDrivingOption = invalid))),
            )
            assertTrue(result.reason!!.startsWith("AUTONOMOUS_"))
            assertNull(result.configuration)
        }
    }

    @Test fun autonomousChildrenRequireValueAndOddIdPreservesIntBounds() {
        listOf(
            projection(autonomousUseAutonomousDrivingLink = sdkNull()),
            projection(autonomousUseAutonomousDrivingLink = readError()),
            projection(autonomousUseAutonomousDrivingLink = unsupported()),
            projection(autonomousOddId = sdkNull()),
            projection(autonomousOddId = readError()),
            projection(autonomousOddId = unsupported()),
        ).forEach { input ->
            val result = RouteConfigurationReconstructor.reconstruct(observation(value(input)))
            assertTrue(result.reason!!.startsWith("AUTONOMOUS_"))
            assertNull(result.configuration)
        }
        assertEquals(
            Int.MIN_VALUE,
            matched(observation(value(projection(autonomousOddId = value(Int.MIN_VALUE)))))
                .autonomousDrivingOption.oddId,
        )
        assertEquals(
            Int.MAX_VALUE,
            matched(observation(value(projection(autonomousOddId = value(Int.MAX_VALUE)))))
                .autonomousDrivingOption.oddId,
        )
    }

    @Test fun preferredAbsentWithEveryChildSdkNullRoundTripsAsNull() {
        assertNull(matched(observation(value(preferredAbsent()))).preferredRouteOption)
    }

    @Test fun preferredAbsentRejectsContradictoryOrUnreadableChildren() {
        val base = preferredAbsent()
        listOf(
            base.copy(preferredPredefinedOptionType = value("HIDDEN_TYPE")),
            base.copy(preferredPredefinedOptionExtra = value("HIDDEN_EXTRA")),
            base.copy(preferredPredefinedOptionType = readError()),
            base.copy(preferredPredefinedOptionExtra = unsupported()),
        ).forEach { input ->
            val result = RouteConfigurationReconstructor.reconstruct(observation(value(input)))
            assertEquals("PREFERRED_ABSENCE_CHILD_STATE_INCONSISTENT", result.reason)
            assertNull(result.configuration)
        }
    }

    @Test fun preferredExtraPreservesNullEmptyAndOpaqueValueExactly() {
        listOf(sdkNull<String>(), value(""), value("opaque-extra")).forEach { extra ->
            val config = matched(
                observation(value(projection(preferredPredefinedOptionExtra = extra))),
            )
            assertEquals(extra.value, config.preferredRouteOption!!.predefinedOptionExtra)
        }
    }

    @Test fun everyPinnedPreferredTypeTokenMapsUniquelyAndRoundTrips() {
        val values = KNPredefinedOptionType.values()
        assertEquals(values.size, values.map { it.toString() }.distinct().size)
        values.forEach { expected ->
            val config = matched(
                observation(
                    value(projection(preferredPredefinedOptionType = value(expected.toString()))),
                ),
            )
            assertEquals(expected, config.preferredRouteOption!!.predefinedOptionType)
        }
    }

    @Test fun preferredUnknownNonValueAndInvalidParentStatesReject() {
        val inputs = listOf(
            projection(preferredPredefinedOptionType = value("UNKNOWN_PREFERRED")),
            projection(preferredPredefinedOptionType = sdkNull()),
            projection(preferredPredefinedOptionType = readError()),
            projection(preferredPredefinedOptionType = unsupported()),
            projection(preferredPredefinedOptionExtra = readError()),
            projection(preferredPredefinedOptionExtra = unsupported()),
            projection(preferredRouteOption = value(false)),
            projection(preferredRouteOption = readError()),
            projection(preferredRouteOption = unsupported()),
        )
        inputs.forEach { input ->
            val result = RouteConfigurationReconstructor.reconstruct(observation(value(input)))
            assertTrue(result.reason!!.startsWith("PREFERRED_"))
            assertNull(result.configuration)
        }
    }

    @Test fun twoReconstructionsHaveIndependentRealSdkObjectGraphs() {
        val input = observation()
        val a = matched(input)
        val b = matched(input)
        assertNotSame(a, b)
        assertNotSame(a.freightOption, b.freightOption)
        assertNotSame(a.autonomousDrivingOption, b.autonomousDrivingOption)
        assertNotSame(a.preferredRouteOption, b.preferredRouteOption)
    }

    @Test fun constructorExceptionIsSanitizedAndSourceRemainsUnchanged() {
        val input = observation()
        val before = input.copy()
        val result = RouteConfigurationReconstructor.reconstructWithHooks(
            source = input,
            constructor = { throw IllegalStateException("private constructor detail") },
            projector = { projection() },
        )
        assertEquals("CONSTRUCTION_ERROR", result.status)
        assertEquals("ROUTE_CONFIGURATION_CONSTRUCTION_FAILED", result.reason)
        assertNull(result.configuration)
        assertEquals(before, input)
    }

    @Test fun projectorErrorAndMismatchRejectWithoutReturningConfiguration() {
        val input = observation()
        val throwing = RouteConfigurationReconstructor.reconstructWithHooks(
            source = input,
            constructor = ::constructFromParts,
            projector = { throw IllegalStateException("private getter detail") },
        )
        assertEquals("ROUNDTRIP_READ_ERROR", throwing.status)
        assertNull(throwing.configuration)

        val mismatch = RouteConfigurationReconstructor.reconstructWithHooks(
            source = input,
            constructor = ::constructFromParts,
            projector = { projection().copy(carWidth = value(999)) },
        )
        assertEquals("ROUNDTRIP_MISMATCH", mismatch.status)
        assertNull(mismatch.configuration)
    }

    @Test fun requestBindingEvidenceIsCopiedButDoesNotBecomePlanningAuthority() {
        val input = observation(
            useMultiRoute = readError(),
            priority = sdkNull(),
            avoid = unsupported(),
        )
        val result = RouteConfigurationReconstructor.reconstruct(input)
        assertTrue(result.matched)
        assertFalse(result.requestBinding.complete)
        assertEquals(input.useMultiRoute, result.requestBinding.useMultiRoute)
        assertEquals(input.routePriority, result.requestBinding.routePriority)
        assertEquals(input.routeAvoidOptions, result.requestBinding.routeAvoidOptions)
        assertNotSame(input.useMultiRoute, result.requestBinding.useMultiRoute)
        assertNotSame(input.routePriority, result.requestBinding.routePriority)
        assertNotSame(input.routeAvoidOptions, result.requestBinding.routeAvoidOptions)
    }

    @Test fun sourceProjectionRemainsUnchangedOnSuccessAndRejection() {
        val success = observation()
        val successBefore = success.copy()
        matched(success)
        assertEquals(successBefore, success)

        val rejected = observation(value(projection(carType = value("UNKNOWN"))))
        val rejectedBefore = rejected.copy()
        RouteConfigurationReconstructor.reconstruct(rejected)
        assertEquals(rejectedBefore, rejected)
    }

    @Test fun sanitizedDiagnosticContainsNoTokensOpaqueExtraOrAuthorityClaims() {
        val privatePriority = "PRIVATE_PRIORITY"
        val privateExtra = "PRIVATE_OPAQUE_EXTRA"
        val result = RouteConfigurationReconstructor.reconstruct(
            observation(
                routeConfiguration = value(
                    projection(preferredPredefinedOptionExtra = value(privateExtra)),
                ),
                priority = value(privatePriority),
            ),
        )
        val text = result.toSanitizedDiagnostic()
        assertTrue(text.contains(RouteConfigurationReconstructor.MATCHED_STATUS))
        assertTrue(text.contains("roundtrip_exact=true"))
        assertTrue(text.contains("independent_object_graph=true"))
        assertTrue(text.contains("effective_context=UNKNOWN"))
        assertTrue(text.contains("planning_dispatch=false"))
        assertTrue(text.contains("fuel_execution=OFF"))
        assertFalse(text.contains(privatePriority))
        assertFalse(text.contains(privateExtra))
        assertFalse(text.contains("SERVER_EFFECTIVE_CONFIGURATION_MATCHED"))
        assertFalse(text.contains("PLANNING_READY"))
        assertFalse(text.contains("G6_ACTIVE_READY"))
        assertFalse(text.contains("SAME_CONTEXT_PROVEN"))
        assertFalse(text.contains("EXECUTION_READY"))
    }

    private fun constructFromParts(
        parts: RouteConfigurationReconstructor.AdmittedConfigurationParts,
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
}
