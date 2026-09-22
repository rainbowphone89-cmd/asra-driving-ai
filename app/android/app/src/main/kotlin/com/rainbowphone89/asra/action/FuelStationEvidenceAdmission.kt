package com.rainbowphone89.asra.action

/** D-097 copied-scalar provenance. No enum value grants provider authority. */
enum class FuelStationEvidenceScope {
    HISTORICAL_TEST_FIXTURE_ONLY,
    SYNTHETIC_TEST_ONLY,
    CURRENT_MECHANICS_ONLY,
}

enum class FuelStationAdmissionContext {
    OFFLINE_HISTORICAL_TEST,
    OFFLINE_SYNTHETIC_TEST,
    CURRENT_OR_PRODUCTION,
}

enum class FuelStationEvidenceSourceKind {
    KNSDK_HISTORICAL_EVIDENCE,
    SYNTHETIC_TEST_FIXTURE,
    CURRENT_PROVIDER_OBSERVATION,
}

enum class FuelStationProviderNamespace {
    KNSDK_POI,
    KAKAO_LOCAL,
    OPINET,
    ARBITRARY,
}

enum class FuelStationIdentityState { MATCHED, UNMATCHED, AMBIGUOUS, CONFLICT }
enum class FuelStationAssociationState { MATCHED, UNMATCHED, AMBIGUOUS, CONFLICT }
enum class FuelStationValidityState {
    HISTORICAL_AGE_UNKNOWN,
    SYNTHETIC_NOT_REAL_WORLD,
    CURRENT_UNVERIFIED,
    STALE,
    CONFLICT,
}

enum class FuelStationCopiedState { VALUE, SDK_NULL, READ_ERROR, UNSUPPORTED, NOT_RECORDED }

data class FuelStationCopiedValue<out T>(
    val state: FuelStationCopiedState,
    val value: T? = null,
) {
    init {
        require((state == FuelStationCopiedState.VALUE) == (value != null))
    }

    companion object {
        fun <T> value(value: T) = FuelStationCopiedValue(FuelStationCopiedState.VALUE, value)
        fun <T> sdkNull() = FuelStationCopiedValue<T>(FuelStationCopiedState.SDK_NULL)
        fun <T> readError() = FuelStationCopiedValue<T>(FuelStationCopiedState.READ_ERROR)
        fun <T> unsupported() = FuelStationCopiedValue<T>(FuelStationCopiedState.UNSUPPORTED)
        fun <T> notRecorded() = FuelStationCopiedValue<T>(FuelStationCopiedState.NOT_RECORDED)
    }
}

enum class FuelStationTargetExtensionEvidence {
    SDK_NULL,
    VALUE_PRESENT_UNSUPPORTED,
    READ_ERROR,
    UNSUPPORTED,
    NOT_RECORDED,
}

enum class FuelStationProviderOperation {
    KNSDK_FUEL_AROUND,
    GENERIC_POI_SEARCH,
    OTHER,
}

enum class FuelStationQueryFuel { DIESEL, GASOLINE, LPG, OTHER }
enum class FuelStationCallerAuthorityClaim { NONE, TRUSTED, ALREADY_ADMITTED }

data class FuelStationExternalCrossBinding(
    val sourceNamespace: FuelStationProviderNamespace,
    val sourceProviderId: String,
    val knsdkPoiId: String,
    val exact: Boolean,
    val evidenceReference: String,
)

data class FuelStationProvenance(
    val scope: FuelStationEvidenceScope,
    val sourceKind: FuelStationEvidenceSourceKind,
    val sdkVersion: String,
    val admissionPolicyVersion: String,
    val evidenceReferences: List<String>,
    val validityState: FuelStationValidityState,
    val callerAuthorityClaim: FuelStationCallerAuthorityClaim = FuelStationCallerAuthorityClaim.NONE,
)

data class FuelStationIdentityEvidence(
    val intendedNamespace: FuelStationProviderNamespace,
    val intendedProviderId: FuelStationCopiedValue<String>,
    val intendedKnsdkPoiId: FuelStationCopiedValue<String>,
    val resultNamespace: FuelStationProviderNamespace,
    val resultPoiId: FuelStationCopiedValue<String>,
    val assessmentState: FuelStationIdentityState,
    val selectedCandidateCount: Int,
    val externalCrossBinding: FuelStationExternalCrossBinding? = null,
)

data class FuelStationFacilityEvidence(
    val katecX: FuelStationCopiedValue<Int>,
    val katecY: FuelStationCopiedValue<Int>,
    val responseMembership: Boolean,
    val observationKey: String,
)

data class FuelStationEntranceEvidence(
    val associationState: FuelStationAssociationState,
    val associatedGuideCount: Int,
    val selectedGuideOrdinal: FuelStationCopiedValue<Int>,
    val label: FuelStationCopiedValue<String>,
    val katecX: FuelStationCopiedValue<Int>,
    val katecY: FuelStationCopiedValue<Int>,
    val rpFlag: FuelStationCopiedValue<String>,
    val belongsToSelectedResult: Boolean,
    val observationKey: String,
)

data class FuelStationTargetEvidence(
    val katecX: FuelStationCopiedValue<Int>,
    val katecY: FuelStationCopiedValue<Int>,
    val poiId: FuelStationCopiedValue<String>,
    val rpFlag: FuelStationCopiedValue<String>,
    val linkFilterType: FuelStationCopiedValue<String>,
    val destinationType: FuelStationCopiedValue<String>,
    val extension: FuelStationTargetExtensionEvidence,
    val observationKey: String,
)

data class FuelStationQueryEvidence(
    val operation: FuelStationProviderOperation,
    val categoryCode: Int,
    val requestedProduct: FuelProduct,
    val queryFuel: FuelStationQueryFuel,
    val responseSucceeded: Boolean,
    val resultMembership: Boolean,
    val observationKey: String,
)

data class FuelStationEvidence(
    val provenance: FuelStationProvenance,
    val identity: FuelStationIdentityEvidence,
    val facility: FuelStationFacilityEvidence,
    val entrance: FuelStationEntranceEvidence,
    val target: FuelStationTargetEvidence,
    val query: FuelStationQueryEvidence,
)

data class AdmittedFuelStationTarget(
    val katecX: Int,
    val katecY: Int,
    val poiId: String,
    val rpFlag: String,
    val linkFilterType: String,
    val destinationType: String,
    val extension: FuelStationTargetExtensionEvidence,
)

data class FuelStationAdmission(
    val scope: FuelStationEvidenceScope,
    val sourceNamespace: FuelStationProviderNamespace,
    val sourceKind: FuelStationEvidenceSourceKind,
    val observationKey: String,
    val evidenceReferences: List<String>,
    val identityState: FuelStationIdentityState,
    val entranceState: FuelStationAssociationState,
    val fuelBindingState: String,
    val targetReconstructionState: String,
    val validityState: FuelStationValidityState,
    val target: AdmittedFuelStationTarget,
) {
    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val fuelExecution: String get() = "OFF"
}

data class FuelStationAdmissionResult(
    val status: String,
    val reason: String? = null,
    val subreason: String? = null,
    val scope: FuelStationEvidenceScope,
    val identityState: FuelStationIdentityState,
    val entranceState: FuelStationAssociationState,
    val fuelBindingState: String,
    val targetReconstructionState: String,
    val validityState: FuelStationValidityState,
    val admission: FuelStationAdmission? = null,
) {
    init {
        require((status == FuelStationEvidenceAdmission.ADMITTED_STATUS) == (admission != null))
    }

    val admitted: Boolean get() = admission != null
    val planningDispatch: Boolean get() = false
    val executionAuthorized: Boolean get() = false
    val fuelExecution: String get() = "OFF"

    fun toSanitizedDiagnostic(): String = buildString {
        append("G6_S_EVIDENCE_ADMISSION")
        append("\nmode=OFFLINE_DIAGNOSTIC")
        append("\nstatus=").append(status)
        append("\nreason=").append(reason ?: "NONE")
        append("\nscope=").append(scope)
        append("\nidentity_state=").append(identityState)
        append("\nentrance_state=").append(entranceState)
        append("\nfuel_binding_state=").append(fuelBindingState)
        append("\ntarget_reconstruction_state=").append(targetReconstructionState)
        append("\nvalidity_state=").append(validityState)
        append("\nhistorical_fixture=").append(scope == FuelStationEvidenceScope.HISTORICAL_TEST_FIXTURE_ONLY)
        append("\nsynthetic_fixture=").append(scope == FuelStationEvidenceScope.SYNTHETIC_TEST_ONLY)
        append("\nlegal_access=UNKNOWN")
        append("\noperating_hours=UNKNOWN")
        append("\nprice_qualification=NOT_APPLICABLE_TO_ADMISSION")
        append("\nplanning_dispatch=false")
        append("\nexecution_authorized=false")
        append("\nfuel_execution=OFF")
    }
}

/** Offline-only D-097 S admission. It has no provider, planning or execution path. */
object FuelStationEvidenceAdmission {
    const val ADMITTED_STATUS = "S_ADMITTED_DIAGNOSTIC_ONLY"
    const val SCOPE_REASON = "S_SCOPE_NOT_ALLOWED"
    const val GENERATION_REASON = "S_PROVIDER_GENERATION_MISMATCH"
    const val IDENTITY_REASON = "S_IDENTITY_UNQUALIFIED"
    const val ENTRANCE_REASON = "S_ENTRANCE_UNQUALIFIED"
    const val FUEL_REASON = "S_FUEL_TYPE_UNQUALIFIED"
    const val VALIDITY_REASON = "S_STALE_OR_UNVERIFIED"
    const val EXTENSION_REASON = "S_TARGET_EXTENSION_UNSUPPORTED"
    const val RPFLAG_REASON = "S_RPFLAG_NOT_ROUNDTRIPPABLE"
    const val TARGET_REASON = "S_TARGET_NOT_RECONSTRUCTIBLE"

    fun admit(
        source: FuelStationEvidence,
        context: FuelStationAdmissionContext? = null,
    ): FuelStationAdmissionResult = admitWithReconstructor(
        source,
        context,
        SupportedDestinationReconstructor::reconstruct,
    )

    internal fun admitWithReconstructor(
        source: FuelStationEvidence,
        context: FuelStationAdmissionContext?,
        reconstructor: (ActiveGuidancePoiObservation) -> SupportedDestinationReconstructionResult,
    ): FuelStationAdmissionResult {
        val copied = source.deepCopy()
        val base = ResultBuilder(copied)

        val expectedPair = when (copied.provenance.scope) {
            FuelStationEvidenceScope.HISTORICAL_TEST_FIXTURE_ONLY ->
                FuelStationAdmissionContext.OFFLINE_HISTORICAL_TEST to
                    FuelStationEvidenceSourceKind.KNSDK_HISTORICAL_EVIDENCE
            FuelStationEvidenceScope.SYNTHETIC_TEST_ONLY ->
                FuelStationAdmissionContext.OFFLINE_SYNTHETIC_TEST to
                    FuelStationEvidenceSourceKind.SYNTHETIC_TEST_FIXTURE
            FuelStationEvidenceScope.CURRENT_MECHANICS_ONLY -> null
        }
        if (
            expectedPair == null ||
            context != expectedPair.first ||
            copied.provenance.sourceKind != expectedPair.second ||
            copied.provenance.callerAuthorityClaim != FuelStationCallerAuthorityClaim.NONE
        ) return base.reject(SCOPE_REASON, "TEST_SCOPE_OR_SOURCE_NOT_EXACT")

        val observationKeys = listOf(
            copied.facility.observationKey,
            copied.entrance.observationKey,
            copied.target.observationKey,
            copied.query.observationKey,
        )
        if (observationKeys.any { it.isEmpty() } || observationKeys.distinct().size != 1) {
            return base.reject(GENERATION_REASON, "OBSERVATION_KEY_NOT_SINGLE_EXACT")
        }

        val knsdkIntended = copied.identity.intendedKnsdkPoiId.nonemptyValue()
        val resultId = copied.identity.resultPoiId.nonemptyValue()
        val targetId = copied.target.poiId.nonemptyValue()
        val intendedProviderId = copied.identity.intendedProviderId.nonemptyValue()
        val externalBindingValid = when (copied.identity.intendedNamespace) {
            FuelStationProviderNamespace.KNSDK_POI ->
                intendedProviderId != null && intendedProviderId == knsdkIntended
            else -> copied.identity.externalCrossBinding?.let {
                it.exact &&
                    it.sourceNamespace == copied.identity.intendedNamespace &&
                    it.sourceProviderId == intendedProviderId &&
                    it.knsdkPoiId == knsdkIntended &&
                    it.evidenceReference.isNotEmpty()
            } == true
        }
        if (
            copied.identity.resultNamespace != FuelStationProviderNamespace.KNSDK_POI ||
            copied.identity.assessmentState != FuelStationIdentityState.MATCHED ||
            copied.identity.selectedCandidateCount != 1 ||
            !externalBindingValid ||
            knsdkIntended == null || resultId == null || targetId == null ||
            knsdkIntended != resultId || resultId != targetId
        ) return base.reject(IDENTITY_REASON, "EXACT_NAMESPACED_IDENTITY_NOT_MATCHED")

        val guideX = copied.entrance.katecX.valueIfValue()
        val guideY = copied.entrance.katecY.valueIfValue()
        val targetX = copied.target.katecX.valueIfValue()
        val targetY = copied.target.katecY.valueIfValue()
        val facilityX = copied.facility.katecX.valueIfValue()
        val facilityY = copied.facility.katecY.valueIfValue()
        if (
            copied.entrance.associationState != FuelStationAssociationState.MATCHED ||
            copied.entrance.associatedGuideCount != 1 ||
            copied.entrance.selectedGuideOrdinal.valueIfValue() != 0 ||
            copied.entrance.label.valueIfValue() != "입구" ||
            !copied.entrance.belongsToSelectedResult ||
            guideX == null || guideY == null || targetX == null || targetY == null ||
            guideX != targetX || guideY != targetY ||
            copied.entrance.rpFlag != copied.target.rpFlag ||
            (facilityX == targetX && facilityY == targetY)
        ) return base.reject(ENTRANCE_REASON, "EXACT_SINGLE_GUIDE_TARGET_ASSOCIATION_FAILED")

        if (
            copied.query.operation != FuelStationProviderOperation.KNSDK_FUEL_AROUND ||
            copied.query.categoryCode != 10 ||
            copied.query.requestedProduct != FuelProduct.DIESEL ||
            copied.query.queryFuel != FuelStationQueryFuel.DIESEL ||
            !copied.query.responseSucceeded ||
            !copied.query.resultMembership ||
            !copied.facility.responseMembership
        ) return base.reject(FUEL_REASON, "DIESEL_OILST_RESPONSE_BINDING_FAILED")

        val validityAllowed = when (copied.provenance.scope) {
            FuelStationEvidenceScope.HISTORICAL_TEST_FIXTURE_ONLY ->
                copied.provenance.validityState == FuelStationValidityState.HISTORICAL_AGE_UNKNOWN
            FuelStationEvidenceScope.SYNTHETIC_TEST_ONLY ->
                copied.provenance.validityState == FuelStationValidityState.SYNTHETIC_NOT_REAL_WORLD
            FuelStationEvidenceScope.CURRENT_MECHANICS_ONLY -> false
        }
        if (!validityAllowed) return base.reject(VALIDITY_REASON, "OFFLINE_VALIDITY_NOT_EXACT")

        if (copied.target.extension != FuelStationTargetExtensionEvidence.SDK_NULL) {
            return base.reject(EXTENSION_REASON, "TARGET_EXTENSION_NOT_OBSERVED_SDK_NULL")
        }
        if (copied.target.rpFlag.state == FuelStationCopiedState.SDK_NULL) {
            return base.reject(
                RPFLAG_REASON,
                SupportedDestinationReconstructor.RPFLAG_NULL_REASON,
            )
        }
        if (copied.target.rpFlag.state != FuelStationCopiedState.VALUE) {
            return base.reject(TARGET_REASON, "RPFLAG_NOT_VALUE")
        }

        val observation = copied.target.toActiveObservation()
            ?: return base.reject(TARGET_REASON, "SUPPORTED_TARGET_FIELDS_NOT_VALUE")
        val reconstructed = reconstructor(observation)
        if (!reconstructed.matched) {
            val primary = if (reconstructed.reason == SupportedDestinationReconstructor.RPFLAG_NULL_REASON) {
                RPFLAG_REASON
            } else {
                TARGET_REASON
            }
            return base.reject(primary, reconstructed.reason ?: reconstructed.status)
        }

        val admittedTarget = AdmittedFuelStationTarget(
            katecX = targetX,
            katecY = targetY,
            poiId = targetId,
            rpFlag = copied.target.rpFlag.value!!,
            linkFilterType = copied.target.linkFilterType.value!!,
            destinationType = copied.target.destinationType.value!!,
            extension = copied.target.extension,
        )
        val admission = FuelStationAdmission(
            scope = copied.provenance.scope,
            sourceNamespace = FuelStationProviderNamespace.KNSDK_POI,
            sourceKind = copied.provenance.sourceKind,
            observationKey = observationKeys.first(),
            evidenceReferences = copied.provenance.evidenceReferences.map { it },
            identityState = copied.identity.assessmentState,
            entranceState = copied.entrance.associationState,
            fuelBindingState = "DIESEL_OILST_MATCHED_DIAGNOSTIC_ONLY",
            targetReconstructionState = reconstructed.status,
            validityState = copied.provenance.validityState,
            target = admittedTarget,
        )
        return FuelStationAdmissionResult(
            status = ADMITTED_STATUS,
            scope = copied.provenance.scope,
            identityState = copied.identity.assessmentState,
            entranceState = copied.entrance.associationState,
            fuelBindingState = admission.fuelBindingState,
            targetReconstructionState = admission.targetReconstructionState,
            validityState = copied.provenance.validityState,
            admission = admission,
        )
    }

    private data class ResultBuilder(val source: FuelStationEvidence) {
        fun reject(reason: String, subreason: String) = FuelStationAdmissionResult(
            status = "REJECTED",
            reason = reason,
            subreason = subreason,
            scope = source.provenance.scope,
            identityState = source.identity.assessmentState,
            entranceState = source.entrance.associationState,
            fuelBindingState = "NOT_ADMITTED",
            targetReconstructionState = "NOT_ADMITTED",
            validityState = source.provenance.validityState,
        )
    }

    private fun FuelStationTargetEvidence.toActiveObservation(): ActiveGuidancePoiObservation? {
        val x = katecX.valueIfValue() ?: return null
        val y = katecY.valueIfValue() ?: return null
        val poi = poiId.nonemptyValue() ?: return null
        val rp = rpFlag.valueIfValue() ?: return null
        val link = linkFilterType.valueIfValue() ?: return null
        val destination = destinationType.valueIfValue() ?: return null
        return ActiveGuidancePoiObservation(
            katecX = ActiveGuidanceRead.value(x),
            katecY = ActiveGuidanceRead.value(y),
            poiId = ActiveGuidanceRead.value(poi),
            rpFlag = ActiveGuidanceRead.value(rp),
            linkFilterType = ActiveGuidanceRead.value(link),
            destinationType = ActiveGuidanceRead.value(destination),
            indoorInfoState = ActiveGuidanceTargetExtensionState.SDK_NULL,
        )
    }

    private fun FuelStationEvidence.deepCopy() = copy(
        provenance = provenance.copy(evidenceReferences = provenance.evidenceReferences.map { it }),
        identity = identity.copy(externalCrossBinding = identity.externalCrossBinding?.copy()),
        facility = facility.copy(),
        entrance = entrance.copy(),
        target = target.copy(),
        query = query.copy(),
    )

    private fun <T> FuelStationCopiedValue<T>.valueIfValue(): T? =
        if (state == FuelStationCopiedState.VALUE) value else null

    private fun FuelStationCopiedValue<String>.nonemptyValue(): String? =
        valueIfValue()?.takeIf { it.isNotEmpty() }
}
