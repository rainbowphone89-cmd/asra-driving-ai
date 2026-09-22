package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.common.objects.KNPOIDestinationType
import com.kakaomobility.knsdk.common.objects.KNPOILinkFilterType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FuelStationEvidenceAdmissionTest {
    private fun <T> value(value: T) = FuelStationCopiedValue.value(value)
    private fun <T> sdkNull() = FuelStationCopiedValue.sdkNull<T>()
    private fun <T> notRecorded() = FuelStationCopiedValue.notRecorded<T>()

    private fun completeSynthetic(
        evidenceReferences: List<String> = listOf("SYNTHETIC:D097:COMPLETE:1"),
    ): FuelStationEvidence {
        val key = "SYNTHETIC:D097:ACQUISITION:1"
        val id = "SYNTHETIC-00123"
        val rpFlag = value("")
        return FuelStationEvidence(
            provenance = FuelStationProvenance(
                scope = FuelStationEvidenceScope.SYNTHETIC_TEST_ONLY,
                sourceKind = FuelStationEvidenceSourceKind.SYNTHETIC_TEST_FIXTURE,
                sdkVersion = "1.12.8-hotfix02",
                admissionPolicyVersion = "D097_S_ADMISSION_V1",
                evidenceReferences = evidenceReferences,
                validityState = FuelStationValidityState.SYNTHETIC_NOT_REAL_WORLD,
            ),
            identity = FuelStationIdentityEvidence(
                intendedNamespace = FuelStationProviderNamespace.KNSDK_POI,
                intendedProviderId = value(id),
                intendedKnsdkPoiId = value(id),
                resultNamespace = FuelStationProviderNamespace.KNSDK_POI,
                resultPoiId = value(id),
                assessmentState = FuelStationIdentityState.MATCHED,
                selectedCandidateCount = 1,
            ),
            facility = FuelStationFacilityEvidence(
                katecX = value(100),
                katecY = value(200),
                responseMembership = true,
                observationKey = key,
            ),
            entrance = FuelStationEntranceEvidence(
                associationState = FuelStationAssociationState.MATCHED,
                associatedGuideCount = 1,
                selectedGuideOrdinal = value(0),
                label = value("입구"),
                katecX = value(110),
                katecY = value(210),
                rpFlag = rpFlag,
                belongsToSelectedResult = true,
                observationKey = key,
            ),
            target = FuelStationTargetEvidence(
                katecX = value(110),
                katecY = value(210),
                poiId = value(id),
                rpFlag = rpFlag,
                linkFilterType = value(
                    KNPOILinkFilterType.KNPOILinkFilterType_None.toString(),
                ),
                destinationType = value(
                    KNPOIDestinationType.KNPOIDestinationType_Destination.toString(),
                ),
                extension = FuelStationTargetExtensionEvidence.SDK_NULL,
                observationKey = key,
            ),
            query = FuelStationQueryEvidence(
                operation = FuelStationProviderOperation.KNSDK_FUEL_AROUND,
                categoryCode = 10,
                requestedProduct = FuelProduct.DIESEL,
                queryFuel = FuelStationQueryFuel.DIESEL,
                responseSucceeded = true,
                resultMembership = true,
                observationKey = key,
            ),
        )
    }

    private fun historicalFixture(): FuelStationEvidence {
        val d074 = "D-074:PROVIDER_OBSERVATION"
        return completeSynthetic(
            evidenceReferences = mutableListOf(
                "D-074:FUEL_AROUND_ENTRANCE",
                "D-077:ROUTE_TARGET_PRESERVATION",
                "D-079:O_S_D_PRESERVATION",
            ),
        ).copy(
            provenance = FuelStationProvenance(
                scope = FuelStationEvidenceScope.HISTORICAL_TEST_FIXTURE_ONLY,
                sourceKind = FuelStationEvidenceSourceKind.KNSDK_HISTORICAL_EVIDENCE,
                sdkVersion = "1.12.8-hotfix02",
                admissionPolicyVersion = "D097_S_ADMISSION_V1",
                evidenceReferences = mutableListOf(
                    "D-074:FUEL_AROUND_ENTRANCE",
                    "D-077:ROUTE_TARGET_PRESERVATION",
                    "D-079:O_S_D_PRESERVATION",
                ),
                validityState = FuelStationValidityState.HISTORICAL_AGE_UNKNOWN,
            ),
            identity = completeSynthetic().identity.copy(
                intendedProviderId = value("16471499"),
                intendedKnsdkPoiId = value("16471499"),
                resultPoiId = value("16471499"),
            ),
            facility = FuelStationFacilityEvidence(value(314873), value(544012), true, d074),
            entrance = FuelStationEntranceEvidence(
                FuelStationAssociationState.MATCHED,
                1,
                value(0),
                value("입구"),
                value(314863),
                value(544022),
                value(""),
                true,
                d074,
            ),
            target = FuelStationTargetEvidence(
                value(314863),
                value(544022),
                value("16471499"),
                value(""),
                value(KNPOILinkFilterType.KNPOILinkFilterType_None.toString()),
                notRecorded(),
                FuelStationTargetExtensionEvidence.NOT_RECORDED,
                d074,
            ),
            query = FuelStationQueryEvidence(
                FuelStationProviderOperation.KNSDK_FUEL_AROUND,
                10,
                FuelProduct.DIESEL,
                FuelStationQueryFuel.DIESEL,
                true,
                true,
                d074,
            ),
        )
    }

    private fun admit(source: FuelStationEvidence = completeSynthetic()) =
        FuelStationEvidenceAdmission.admit(
            source,
            FuelStationAdmissionContext.OFFLINE_SYNTHETIC_TEST,
        )

    private fun assertRejected(
        expectedReason: String,
        source: FuelStationEvidence,
        context: FuelStationAdmissionContext = FuelStationAdmissionContext.OFFLINE_SYNTHETIC_TEST,
    ): FuelStationAdmissionResult {
        val result = FuelStationEvidenceAdmission.admit(source, context)
        assertEquals("REJECTED", result.status)
        assertEquals(expectedReason, result.reason)
        assertNull(result.admission)
        assertFalse(result.planningDispatch)
        assertFalse(result.executionAuthorized)
        assertEquals("OFF", result.fuelExecution)
        return result
    }

    @Test fun faithfulHistoricalFixturePreservesKnownFactsAndRejectsUnrecordedExtension() {
        val fixture = historicalFixture()
        assertEquals(FuelStationEvidenceScope.HISTORICAL_TEST_FIXTURE_ONLY, fixture.provenance.scope)
        assertEquals(listOf(314873, 544012), listOf(fixture.facility.katecX.value, fixture.facility.katecY.value))
        assertEquals(listOf(314863, 544022), listOf(fixture.target.katecX.value, fixture.target.katecY.value))
        assertEquals("16471499", fixture.target.poiId.value)
        assertEquals("", fixture.target.rpFlag.value)
        assertEquals(0, fixture.entrance.selectedGuideOrdinal.value)
        assertEquals("입구", fixture.entrance.label.value)
        assertEquals(FuelStationCopiedState.NOT_RECORDED, fixture.target.destinationType.state)
        assertEquals(FuelStationTargetExtensionEvidence.NOT_RECORDED, fixture.target.extension)
        assertEquals(3, fixture.provenance.evidenceReferences.size)
        assertEquals(
            FuelStationEvidenceAdmission.EXTENSION_REASON,
            assertRejected(
                FuelStationEvidenceAdmission.EXTENSION_REASON,
                fixture,
                FuelStationAdmissionContext.OFFLINE_HISTORICAL_TEST,
            ).reason,
        )
    }

    @Test fun completeSyntheticFixtureIsAdmittedDiagnosticOnly() {
        val result = admit()
        assertEquals(FuelStationEvidenceAdmission.ADMITTED_STATUS, result.status)
        assertTrue(result.admitted)
        assertNull(result.reason)
        val admission = assertNotNull(result.admission).let { result.admission!! }
        assertEquals(FuelStationEvidenceScope.SYNTHETIC_TEST_ONLY, admission.scope)
        assertEquals(FuelStationIdentityState.MATCHED, admission.identityState)
        assertEquals(FuelStationAssociationState.MATCHED, admission.entranceState)
        assertEquals("DIESEL_OILST_MATCHED_DIAGNOSTIC_ONLY", admission.fuelBindingState)
        assertEquals(SupportedDestinationReconstructor.MATCHED_STATUS, admission.targetReconstructionState)
        assertEquals("", admission.target.rpFlag)
        assertFalse(admission.planningDispatch)
        assertFalse(admission.executionAuthorized)
        assertEquals("OFF", admission.fuelExecution)
    }

    @Test fun defaultCurrentAndCrossFixtureContextsRejectAtScopeBoundary() {
        val synthetic = completeSynthetic()
        assertEquals(
            FuelStationEvidenceAdmission.SCOPE_REASON,
            FuelStationEvidenceAdmission.admit(synthetic).reason,
        )
        listOf(
            FuelStationAdmissionContext.CURRENT_OR_PRODUCTION,
            FuelStationAdmissionContext.OFFLINE_HISTORICAL_TEST,
        ).forEach { assertRejected(FuelStationEvidenceAdmission.SCOPE_REASON, synthetic, it) }
        assertRejected(
            FuelStationEvidenceAdmission.SCOPE_REASON,
            historicalFixture(),
            FuelStationAdmissionContext.CURRENT_OR_PRODUCTION,
        )
    }

    @Test fun changingOnlyScopeCannotPromoteSyntheticOrEnableCurrentMechanics() {
        assertRejected(
            FuelStationEvidenceAdmission.SCOPE_REASON,
            completeSynthetic().copy(
                provenance = completeSynthetic().provenance.copy(
                    scope = FuelStationEvidenceScope.HISTORICAL_TEST_FIXTURE_ONLY,
                ),
            ),
            FuelStationAdmissionContext.OFFLINE_HISTORICAL_TEST,
        )
        assertRejected(
            FuelStationEvidenceAdmission.SCOPE_REASON,
            completeSynthetic().copy(
                provenance = completeSynthetic().provenance.copy(
                    scope = FuelStationEvidenceScope.CURRENT_MECHANICS_ONLY,
                    sourceKind = FuelStationEvidenceSourceKind.CURRENT_PROVIDER_OBSERVATION,
                    validityState = FuelStationValidityState.CURRENT_UNVERIFIED,
                ),
            ),
            FuelStationAdmissionContext.CURRENT_OR_PRODUCTION,
        )
    }

    @Test fun callerClaimedTrustOrAdmissionIsRejectedNotTreatedAsAuthority() {
        listOf(
            FuelStationCallerAuthorityClaim.TRUSTED,
            FuelStationCallerAuthorityClaim.ALREADY_ADMITTED,
        ).forEach { claim ->
            val input = completeSynthetic()
            assertRejected(
                FuelStationEvidenceAdmission.SCOPE_REASON,
                input.copy(provenance = input.provenance.copy(callerAuthorityClaim = claim)),
            )
        }
    }

    @Test fun everyObservationComponentMustShareOneNonemptyExactKey() {
        val base = completeSynthetic()
        listOf(
            base.copy(facility = base.facility.copy(observationKey = "OTHER")),
            base.copy(entrance = base.entrance.copy(observationKey = "OTHER")),
            base.copy(target = base.target.copy(observationKey = "OTHER")),
            base.copy(query = base.query.copy(observationKey = "OTHER")),
            base.copy(query = base.query.copy(observationKey = "")),
        ).forEach { assertRejected(FuelStationEvidenceAdmission.GENERATION_REASON, it) }
    }

    @Test fun missingEmptyAndDifferentIdsRejectWithoutNormalization() {
        val base = completeSynthetic()
        listOf(
            base.copy(identity = base.identity.copy(intendedProviderId = sdkNull())),
            base.copy(identity = base.identity.copy(intendedProviderId = value(""))),
            base.copy(identity = base.identity.copy(resultPoiId = sdkNull())),
            base.copy(target = base.target.copy(poiId = sdkNull())),
            base.copy(identity = base.identity.copy(resultPoiId = value("OTHER"))),
            base.copy(target = base.target.copy(poiId = value("OTHER"))),
            base.copy(
                identity = base.identity.copy(
                    intendedProviderId = value("00123"),
                    intendedKnsdkPoiId = value("00123"),
                    resultPoiId = value("123"),
                ),
                target = base.target.copy(poiId = value("123")),
            ),
        ).forEach { assertRejected(FuelStationEvidenceAdmission.IDENTITY_REASON, it) }
    }

    @Test fun namespaceMismatchAndMissingExternalCrossBindingReject() {
        val base = completeSynthetic()
        listOf(
            base.copy(identity = base.identity.copy(resultNamespace = FuelStationProviderNamespace.KAKAO_LOCAL)),
            base.copy(identity = base.identity.copy(intendedNamespace = FuelStationProviderNamespace.KAKAO_LOCAL)),
            base.copy(identity = base.identity.copy(intendedNamespace = FuelStationProviderNamespace.OPINET)),
        ).forEach { assertRejected(FuelStationEvidenceAdmission.IDENTITY_REASON, it) }
    }

    @Test fun exactExternalBindingCanBindIntentWithoutCreatingGlobalIdEquality() {
        val base = completeSynthetic()
        val id = base.identity.intendedKnsdkPoiId.value!!
        val input = base.copy(
            identity = base.identity.copy(
                intendedNamespace = FuelStationProviderNamespace.OPINET,
                intendedProviderId = value("A0010207"),
                externalCrossBinding = FuelStationExternalCrossBinding(
                    FuelStationProviderNamespace.OPINET,
                    "A0010207",
                    id,
                    true,
                    "SYNTHETIC:EXACT_BINDING",
                ),
            ),
        )
        assertTrue(admit(input).admitted)
        assertRejected(
            FuelStationEvidenceAdmission.IDENTITY_REASON,
            input.copy(
                identity = input.identity.copy(
                    externalCrossBinding = input.identity.externalCrossBinding!!.copy(
                        knsdkPoiId = "DIFFERENT",
                    ),
                ),
            ),
        )
    }

    @Test fun ambiguousConflictAndFuzzyCoincidenceCannotQualifyIdentity() {
        val base = completeSynthetic()
        listOf(
            base.copy(identity = base.identity.copy(assessmentState = FuelStationIdentityState.AMBIGUOUS, selectedCandidateCount = 2)),
            base.copy(identity = base.identity.copy(assessmentState = FuelStationIdentityState.CONFLICT)),
            base.copy(identity = base.identity.copy(assessmentState = FuelStationIdentityState.UNMATCHED)),
        ).forEach { assertRejected(FuelStationEvidenceAdmission.IDENTITY_REASON, it) }
    }

    @Test fun missingAmbiguousWrongOrDetachedGuideRejects() {
        val base = completeSynthetic()
        listOf(
            base.copy(entrance = base.entrance.copy(associatedGuideCount = 0)),
            base.copy(entrance = base.entrance.copy(associatedGuideCount = 2, associationState = FuelStationAssociationState.AMBIGUOUS)),
            base.copy(entrance = base.entrance.copy(label = value("출구"))),
            base.copy(entrance = base.entrance.copy(selectedGuideOrdinal = value(1))),
            base.copy(entrance = base.entrance.copy(belongsToSelectedResult = false)),
        ).forEach { assertRejected(FuelStationEvidenceAdmission.ENTRANCE_REASON, it) }
    }

    @Test fun centroidCoordinateAndRpFlagSubstitutionsReject() {
        val base = completeSynthetic()
        listOf(
            base.copy(target = base.target.copy(katecX = base.facility.katecX, katecY = base.facility.katecY)),
            base.copy(target = base.target.copy(katecX = value(base.target.katecX.value!! + 1))),
            base.copy(target = base.target.copy(katecY = value(base.target.katecY.value!! + 1))),
            base.copy(target = base.target.copy(rpFlag = value("DIFFERENT"))),
        ).forEach { assertRejected(FuelStationEvidenceAdmission.ENTRANCE_REASON, it) }
    }

    @Test fun genericWrongCategoryWrongProductOrMissingMembershipRejectsFuelBinding() {
        val base = completeSynthetic()
        listOf(
            base.copy(query = base.query.copy(operation = FuelStationProviderOperation.GENERIC_POI_SEARCH)),
            base.copy(query = base.query.copy(categoryCode = 11)),
            base.copy(query = base.query.copy(requestedProduct = FuelProduct.REGULAR_GASOLINE)),
            base.copy(query = base.query.copy(queryFuel = FuelStationQueryFuel.GASOLINE)),
            base.copy(query = base.query.copy(resultMembership = false)),
            base.copy(query = base.query.copy(responseSucceeded = false)),
            base.copy(facility = base.facility.copy(responseMembership = false)),
        ).forEach { assertRejected(FuelStationEvidenceAdmission.FUEL_REASON, it) }
    }

    @Test fun wrongOrStaleOfflineValidityRejectsWithoutInventingTtl() {
        val base = completeSynthetic()
        listOf(
            FuelStationValidityState.CURRENT_UNVERIFIED,
            FuelStationValidityState.STALE,
            FuelStationValidityState.CONFLICT,
            FuelStationValidityState.HISTORICAL_AGE_UNKNOWN,
        ).forEach { validity ->
            assertRejected(
                FuelStationEvidenceAdmission.VALIDITY_REASON,
                base.copy(provenance = base.provenance.copy(validityState = validity)),
            )
        }
    }

    @Test fun everyNonNullOrUnrecordedTargetExtensionRejectsBeforeReconstruction() {
        val base = completeSynthetic()
        FuelStationTargetExtensionEvidence.values()
            .filter { it != FuelStationTargetExtensionEvidence.SDK_NULL }
            .forEach { extension ->
                assertRejected(
                    FuelStationEvidenceAdmission.EXTENSION_REASON,
                    base.copy(target = base.target.copy(extension = extension)),
                )
            }
    }

    @Test fun sdkNullRpFlagRejectsButEmptyAndStarRemainExactAndDistinct() {
        val base = completeSynthetic()
        val nullFlag = sdkNull<String>()
        val rejected = assertRejected(
            FuelStationEvidenceAdmission.RPFLAG_REASON,
            base.copy(
                entrance = base.entrance.copy(rpFlag = nullFlag),
                target = base.target.copy(rpFlag = nullFlag),
            ),
        )
        assertEquals(SupportedDestinationReconstructor.RPFLAG_NULL_REASON, rejected.subreason)
        listOf("", "*").forEach { flag ->
            val read = value(flag)
            val admitted = admit(
                base.copy(
                    entrance = base.entrance.copy(rpFlag = read),
                    target = base.target.copy(rpFlag = read),
                ),
            )
            assertEquals(flag, admitted.admission!!.target.rpFlag)
        }
    }

    @Test fun emptyTargetPoiIdRejectsAtStrongerSIdentityBoundary() {
        val base = completeSynthetic()
        assertRejected(
            FuelStationEvidenceAdmission.IDENTITY_REASON,
            base.copy(target = base.target.copy(poiId = value(""))),
        )
    }

    @Test fun targetCoordinatesAndRequiredEnumsMustBeExactValues() {
        val base = completeSynthetic()
        listOf(
            base.copy(target = base.target.copy(katecX = notRecorded())),
            base.copy(target = base.target.copy(katecY = notRecorded())),
        ).forEach { assertRejected(FuelStationEvidenceAdmission.ENTRANCE_REASON, it) }
        listOf(
            base.copy(target = base.target.copy(linkFilterType = notRecorded())),
            base.copy(target = base.target.copy(destinationType = notRecorded())),
        ).forEach { assertRejected(FuelStationEvidenceAdmission.TARGET_REASON, it) }
    }

    @Test fun unknownLinkAndDestinationEnumsRetainD093SafeSubreasons() {
        val base = completeSynthetic()
        val link = assertRejected(
            FuelStationEvidenceAdmission.TARGET_REASON,
            base.copy(target = base.target.copy(linkFilterType = value("UNKNOWN_LINK"))),
        )
        assertEquals("LINK_FILTER_TYPE_UNMAPPED_OR_AMBIGUOUS", link.subreason)
        val destination = assertRejected(
            FuelStationEvidenceAdmission.TARGET_REASON,
            base.copy(target = base.target.copy(destinationType = value("UNKNOWN_DESTINATION"))),
        )
        assertEquals("DESTINATION_TYPE_UNMAPPED_OR_AMBIGUOUS", destination.subreason)
    }

    @Test fun reconstructionMismatchIsWrappedAndNoSdkObjectEscapes() {
        val base = completeSynthetic()
        val result = FuelStationEvidenceAdmission.admitWithReconstructor(
            base,
            FuelStationAdmissionContext.OFFLINE_SYNTHETIC_TEST,
        ) {
            SupportedDestinationReconstructionResult(
                status = "ROUNDTRIP_MISMATCH",
                reason = "SUPPORTED_PROJECTION_NOT_EXACT",
            )
        }
        assertEquals(FuelStationEvidenceAdmission.TARGET_REASON, result.reason)
        assertEquals("SUPPORTED_PROJECTION_NOT_EXACT", result.subreason)
        assertNull(result.admission)
    }

    @Test fun resultIsCopiedAndDoesNotRetainSdkOrMutableFixtureObjects() {
        val mutableReferences = mutableListOf("SYNTHETIC:ORIGINAL")
        val source = completeSynthetic(mutableReferences)
        val result = admit(source)
        val admission = result.admission!!
        mutableReferences[0] = "MUTATED"
        mutableReferences.add("MUTATED-2")
        assertEquals(listOf("SYNTHETIC:ORIGINAL"), admission.evidenceReferences)
        assertFalse(
            FuelStationAdmission::class.java.declaredFields.any {
                it.type.name.contains("KNPOI") || it.type.name.contains("sdk", ignoreCase = true)
            },
        )
        assertFalse(
            AdmittedFuelStationTarget::class.java.declaredFields.any {
                it.type.name.contains("KNPOI")
            },
        )
    }

    @Test fun sanitizedOutputContainsOnlyBoundedStatesAndNoPrivateScalars() {
        val privateId = "PRIVATE-STATION-ID"
        val privateKey = "PRIVATE-ACQUISITION-KEY"
        val privateFlag = "PRIVATE-RP-FLAG"
        val base = completeSynthetic()
        val input = base.copy(
            identity = base.identity.copy(
                intendedProviderId = value(privateId),
                intendedKnsdkPoiId = value(privateId),
                resultPoiId = value(privateId),
            ),
            facility = base.facility.copy(observationKey = privateKey),
            entrance = base.entrance.copy(observationKey = privateKey, rpFlag = value(privateFlag)),
            target = base.target.copy(observationKey = privateKey, poiId = value(privateId), rpFlag = value(privateFlag)),
            query = base.query.copy(observationKey = privateKey),
        )
        val text = admit(input).toSanitizedDiagnostic()
        listOf(
            FuelStationEvidenceAdmission.ADMITTED_STATUS,
            "mode=OFFLINE_DIAGNOSTIC",
            "legal_access=UNKNOWN",
            "operating_hours=UNKNOWN",
            "price_qualification=NOT_APPLICABLE_TO_ADMISSION",
            "planning_dispatch=false",
            "execution_authorized=false",
            "fuel_execution=OFF",
        ).forEach { assertTrue(text.contains(it)) }
        listOf(privateId, privateKey, privateFlag, "110", "210").forEach {
            assertFalse(text.contains(it))
        }
    }

    @Test fun hoursPriceAndLegalAccessAreNeverPromotedByAdmission() {
        val text = admit().toSanitizedDiagnostic()
        assertFalse(text.contains("OPEN_NOW=VERIFIED"))
        assertFalse(text.contains("OPEN_AT_ARRIVAL=VERIFIED"))
        assertFalse(text.contains("CHEAPEST"))
        assertFalse(text.contains("legal_access=VERIFIED"))
        assertFalse(text.contains("FEATURE_MATCH=VERIFIED"))
    }

    @Test fun earlierFailurePrecedenceStopsBeforeLaterTargetFailures() {
        val base = completeSynthetic()
        val input = base.copy(
            facility = base.facility.copy(observationKey = "OTHER"),
            identity = base.identity.copy(assessmentState = FuelStationIdentityState.CONFLICT),
            entrance = base.entrance.copy(label = value("출구")),
            query = base.query.copy(categoryCode = 99),
            target = base.target.copy(
                destinationType = notRecorded(),
                extension = FuelStationTargetExtensionEvidence.NOT_RECORDED,
            ),
        )
        assertRejected(FuelStationEvidenceAdmission.GENERATION_REASON, input)
    }
}
