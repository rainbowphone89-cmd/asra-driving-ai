package com.rainbowphone89.asra.action

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

enum class FuelReachabilityState {
    UNKNOWN,
    NOT_SUPPORTED_BY_ESTIMATE,
    SUPPORTED_BY_ESTIMATE,
}

enum class FuelContinuityState {
    MOVED,
    CONTINUITY_UNKNOWN,
    QUALIFIED_STATIONARY,
}

enum class FuelReachabilityReason {
    APPROVED_POLICY_REGISTRY_EMPTY,
    POLICY_SCOPE_MISSING,
    POLICY_NOT_FOUND,
    POLICY_NOT_APPROVED,
    SYNTHETIC_POLICY_NOT_ALLOWED,
    POLICY_SCOPE_MISMATCH,
    POLICY_EXPIRED,
    REPORT_MISSING,
    REPORT_TIMING_MISSING,
    REPORT_CLOCK_SESSION_MISMATCH,
    REPORT_TIME_ORDER_INVALID,
    REPORT_READBACK_DELAY_EXCEEDED,
    REPORT_STALE,
    CONTINUITY_UNKNOWN,
    VEHICLE_MOVED,
    CONTINUITY_DEADLINE_EXCEEDED,
    ROUTE_MISSING,
    ROUTE_CLOCK_SESSION_MISMATCH,
    ROUTE_CONTEXT_GENERATION_MISMATCH,
    ROUTE_REPORT_REVISION_MISMATCH,
    ROUTE_DISTANCE_INVALID,
    ROUTE_TIME_INVALID,
    ROUTE_STALE,
    LOCATION_TIMING_MISSING,
    LOCATION_STALE,
    WARNING_OR_DOMAIN_EXCLUSION,
    COMPONENT_MISSING,
    COMPONENT_INVALID,
    ARITHMETIC_INVALID,
    CONTEXT_INVALIDATED,
    EVIDENCE_CONFLICT,
}

enum class FuelPolicyOrigin {
    LIVE_APPROVED,
    SYNTHETIC_TEST,
}

data class FuelReachabilityScope(
    val vehicleProfileId: String,
    val fuelProduct: FuelProduct,
    val energyScope: String,
)

data class FuelRouteEvidence(
    val routeId: String,
    val stationSubjectId: String,
    val drivingDistanceMeters: Double,
    val observedAtElapsedRealtimeMillis: Long,
    val clockSessionId: String,
    val reportRevision: Long,
    val contextGeneration: Long,
    val locationObservedAtElapsedRealtimeMillis: Long?,
    val expiresAtElapsedRealtimeMillis: Long? = null,
)

interface FuelDepletionModel {
    fun upperBoundMeters(elapsedMillis: Long): Double?
}

data class LinearFuelDepletionModel(
    val fixedMeters: Double,
    val metersPerMillisecond: Double,
    val maxElapsedMillis: Long? = null,
) : FuelDepletionModel {
    override fun upperBoundMeters(elapsedMillis: Long): Double? {
        if (elapsedMillis < 0L) return null
        if (maxElapsedMillis != null && elapsedMillis > maxElapsedMillis) return null
        if (!fixedMeters.isFinite() || fixedMeters < 0.0) return null
        if (!metersPerMillisecond.isFinite() || metersPerMillisecond < 0.0) return null

        val variable = metersPerMillisecond * elapsedMillis.toDouble()
        val total = fixedMeters + variable
        return total.takeIf { it.isFinite() && it >= 0.0 }
    }
}

data class FuelReachabilityPolicyProfile(
    val policyId: String,
    val policyVersion: String,
    val origin: FuelPolicyOrigin,
    val approved: Boolean,
    val scope: FuelReachabilityScope,
    val sourceOverestimateBoundMeters: Double?,
    val depletionModel: FuelDepletionModel?,
    val routeUncertaintyAllowanceMeters: Double?,
    val reserveDistanceMeters: Double?,
    val maxReportAgeMillis: Long?,
    val maxReadbackDelayMillis: Long?,
    val maxRouteAgeMillis: Long?,
    val maxLocationAgeMillis: Long?,
    val maxContinuityAgeMillis: Long?,
    val validUntilElapsedRealtimeMillis: Long?,
    val roundingPrecisionMeters: Double?,
)

interface FuelReachabilityPolicyRegistry {
    val label: String
    val empty: Boolean

    fun find(
        scope: FuelReachabilityScope,
    ): FuelReachabilityPolicyProfile?
}

object EmptyFuelReachabilityPolicyRegistry : FuelReachabilityPolicyRegistry {
    override val label: String = "EMPTY"
    override val empty: Boolean = true

    override fun find(
        scope: FuelReachabilityScope,
    ): FuelReachabilityPolicyProfile? = null
}

data class FuelReachabilityEvaluationInput(
    val report: FuelInputSnapshot?,
    val scope: FuelReachabilityScope?,
    val route: FuelRouteEvidence?,
    val continuityState: FuelContinuityState,
    val nowElapsedRealtimeMillis: Long,
    val clockSessionId: String,
    val contextGeneration: Long,
    val contextInvalidated: Boolean = false,
    val warningOrDomainExcluded: Boolean = false,
    val evidenceConflict: Boolean = false,
)

data class FuelReachabilityEvaluation(
    val state: FuelReachabilityState,
    val status: ScenarioEvidenceStatus,
    val satisfied: Boolean?,
    val reasonCodes: Set<FuelReachabilityReason>,
    val policyId: String? = null,
    val policyVersion: String? = null,
    val sourceOverestimateBoundMeters: Double? = null,
    val sinceReportConsumptionMeters: Double? = null,
    val routeUncertaintyAllowanceMeters: Double? = null,
    val reserveDistanceMeters: Double? = null,
    val conservativeAvailableMeters: Double? = null,
    val requiredDistanceMeters: Double? = null,
    val slackMeters: Double? = null,
    val validityDeadlineElapsedRealtimeMillis: Long? = null,
    val contextGeneration: Long,
) {
    fun toEvidenceRecord(
        observedAtEpochMillis: Long? = null,
    ): ScenarioEvidenceRecord =
        ScenarioEvidenceRecord(
            requirement = ScenarioEvidenceRequirement.REACHABILITY,
            status = status,
            source = "FUEL_REACHABILITY_EVALUATOR",
            observedAtEpochMillis = observedAtEpochMillis,
            satisfied = satisfied,
            detail = buildString {
                append("state=").append(state.name)
                append(";reasons=").append(
                    if (reasonCodes.isEmpty()) {
                        "NONE"
                    } else {
                        reasonCodes.joinToString(",") { it.name }
                    },
                )
                policyId?.let { append(";policy=").append(it) }
                policyVersion?.let { append("@").append(it) }
                sourceOverestimateBoundMeters?.let { append(";B_m=").append(it) }
                sinceReportConsumptionMeters?.let { append(";C_m=").append(it) }
                routeUncertaintyAllowanceMeters?.let { append(";U_m=").append(it) }
                reserveDistanceMeters?.let { append(";Q_m=").append(it) }
                conservativeAvailableMeters?.let { append(";R_lower_m=").append(it) }
                requiredDistanceMeters?.let { append(";D_required_m=").append(it) }
                slackMeters?.let { append(";slack_m=").append(it) }
                validityDeadlineElapsedRealtimeMillis?.let {
                    append(";deadline_elapsed_ms=").append(it)
                }
                append(";context_generation=").append(contextGeneration)
            },
        )
}

enum class FuelReachabilityInvalidationReason {
    NEW_REQUEST,
    REPORT_EDIT,
    INVALID_REPORT_EDIT,
    VEHICLE_MOVED,
    CONTINUITY_LOST,
    LOCATION_PERMISSION_LOST,
    BACKGROUND_INTERRUPTION,
    PROCESS_RESET,
    CANCELLED,
    ROUTE_CONTEXT_CHANGED,
    POLICY_CHANGED,
    REFUEL_OR_DISPLAY_RESET,
    WARNING_OR_UNSUPPORTED_DOMAIN,
}

class FuelReachabilityContextSession(
    val clockSessionId: String,
) {
    var contextGeneration: Long = 0L
        private set

    var continuityState: FuelContinuityState =
        FuelContinuityState.CONTINUITY_UNKNOWN
        private set

    var invalidated: Boolean = false
        private set

    var lastInvalidationReason: FuelReachabilityInvalidationReason? = null
        private set

    fun invalidate(
        reason: FuelReachabilityInvalidationReason,
    ) {
        contextGeneration += 1L
        invalidated = true
        lastInvalidationReason = reason
        continuityState =
            if (reason == FuelReachabilityInvalidationReason.VEHICLE_MOVED) {
                FuelContinuityState.MOVED
            } else {
                FuelContinuityState.CONTINUITY_UNKNOWN
            }
    }

    fun beginFreshContext() {
        contextGeneration += 1L
        invalidated = false
        lastInvalidationReason = null
        continuityState = FuelContinuityState.CONTINUITY_UNKNOWN
    }

    fun markQualifiedStationaryForApprovedProtocol() {
        invalidated = false
        lastInvalidationReason = null
        continuityState = FuelContinuityState.QUALIFIED_STATIONARY
    }
}

object FuelReachabilityEvaluator {
    fun evaluate(
        registry: FuelReachabilityPolicyRegistry,
        input: FuelReachabilityEvaluationInput,
        allowSyntheticPolicy: Boolean = false,
    ): FuelReachabilityEvaluation {
        if (input.evidenceConflict) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.EVIDENCE_CONFLICT),
            )
        }

        if (input.contextInvalidated) {
            return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.CONTEXT_INVALIDATED),
            )
        }

        val report = input.report
            ?: return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.REPORT_MISSING),
            )

        if (registry.empty) {
            return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.APPROVED_POLICY_REGISTRY_EMPTY),
            )
        }

        val scope = input.scope
            ?: return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.POLICY_SCOPE_MISSING),
            )

        if (scope.fuelProduct != report.fuelProduct) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.POLICY_SCOPE_MISMATCH),
            )
        }

        val policy = registry.find(scope)
            ?: return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.POLICY_NOT_FOUND),
            )

        if (!policy.approved) {
            return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.POLICY_NOT_APPROVED),
            )
        }

        if (policy.origin == FuelPolicyOrigin.SYNTHETIC_TEST && !allowSyntheticPolicy) {
            return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.SYNTHETIC_POLICY_NOT_ALLOWED),
            )
        }

        if (policy.scope != scope) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.POLICY_SCOPE_MISMATCH),
            )
        }

        val timing = validateReportTiming(
            report = report,
            input = input,
            policy = policy,
        )
        if (timing != null) return timing

        when (input.continuityState) {
            FuelContinuityState.MOVED ->
                return unknown(
                    input = input,
                    reasons = setOf(FuelReachabilityReason.VEHICLE_MOVED),
                    policy = policy,
                )

            FuelContinuityState.CONTINUITY_UNKNOWN ->
                return unknown(
                    input = input,
                    reasons = setOf(FuelReachabilityReason.CONTINUITY_UNKNOWN),
                    policy = policy,
                )

            FuelContinuityState.QUALIFIED_STATIONARY -> Unit
        }

        val route = input.route
            ?: return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.ROUTE_MISSING),
                policy = policy,
            )

        val routeValidation = validateRoute(
            report = report,
            route = route,
            input = input,
            policy = policy,
        )
        if (routeValidation != null) return routeValidation

        if (input.warningOrDomainExcluded) {
            return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.WARNING_OR_DOMAIN_EXCLUSION),
                policy = policy,
            )
        }

        val b = policy.sourceOverestimateBoundMeters
        val u = policy.routeUncertaintyAllowanceMeters
        val q = policy.reserveDistanceMeters
        val precision = policy.roundingPrecisionMeters
        val depletion = policy.depletionModel

        if (
            b == null ||
            u == null ||
            q == null ||
            precision == null ||
            depletion == null
        ) {
            return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.COMPONENT_MISSING),
                policy = policy,
            )
        }

        if (
            !validNonNegative(b) ||
            !validNonNegative(u) ||
            !validNonNegative(q) ||
            !precision.isFinite() ||
            precision <= 0.0
        ) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.COMPONENT_INVALID),
                policy = policy,
            )
        }

        val observationEarliest =
            report.observationEarliestElapsedRealtimeMillis
                ?: return unknown(
                    input = input,
                    reasons = setOf(FuelReachabilityReason.REPORT_TIMING_MISSING),
                    policy = policy,
                )

        val elapsedMillis = input.nowElapsedRealtimeMillis - observationEarliest
        val c = depletion.upperBoundMeters(elapsedMillis)
            ?: return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.COMPONENT_MISSING),
                policy = policy,
            )

        if (!validNonNegative(c)) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.COMPONENT_INVALID),
                policy = policy,
            )
        }

        val deadlineResult = computeEarliestDeadline(
            report = report,
            route = route,
            input = input,
            policy = policy,
        )
        if (deadlineResult.first != null) {
            return deadlineResult.first!!
        }
        val deadline = deadlineResult.second
            ?: return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.COMPONENT_MISSING),
                policy = policy,
            )

        if (input.nowElapsedRealtimeMillis >= deadline) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.STALE,
                reasons = setOf(FuelReachabilityReason.REPORT_STALE),
                policy = policy,
                validityDeadline = deadline,
            )
        }

        val rawAvailable = report.normalizedMeters - b - c
        val rawRequired = route.drivingDistanceMeters + u + q

        if (
            !report.normalizedMeters.isFinite() ||
            report.normalizedMeters <= 0.0 ||
            !rawAvailable.isFinite() ||
            !rawRequired.isFinite() ||
            rawRequired < 0.0
        ) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.ARITHMETIC_INVALID),
                policy = policy,
                validityDeadline = deadline,
            )
        }

        val conservativeAvailable =
            floorToPrecision(max(0.0, rawAvailable), precision)
        val requiredDistance =
            ceilToPrecision(rawRequired, precision)
        val slack = conservativeAvailable - requiredDistance

        if (
            !conservativeAvailable.isFinite() ||
            !requiredDistance.isFinite() ||
            !slack.isFinite()
        ) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.ARITHMETIC_INVALID),
                policy = policy,
                validityDeadline = deadline,
            )
        }

        val supported = conservativeAvailable >= requiredDistance

        return FuelReachabilityEvaluation(
            state = if (supported) {
                FuelReachabilityState.SUPPORTED_BY_ESTIMATE
            } else {
                FuelReachabilityState.NOT_SUPPORTED_BY_ESTIMATE
            },
            status = ScenarioEvidenceStatus.VERIFIED,
            satisfied = supported,
            reasonCodes = emptySet(),
            policyId = policy.policyId,
            policyVersion = policy.policyVersion,
            sourceOverestimateBoundMeters = b,
            sinceReportConsumptionMeters = c,
            routeUncertaintyAllowanceMeters = u,
            reserveDistanceMeters = q,
            conservativeAvailableMeters = conservativeAvailable,
            requiredDistanceMeters = requiredDistance,
            slackMeters = slack,
            validityDeadlineElapsedRealtimeMillis = deadline,
            contextGeneration = input.contextGeneration,
        )
    }

    private fun validateReportTiming(
        report: FuelInputSnapshot,
        input: FuelReachabilityEvaluationInput,
        policy: FuelReachabilityPolicyProfile,
    ): FuelReachabilityEvaluation? {
        val observation = report.observationEarliestElapsedRealtimeMillis
        val staged = report.stagedAtElapsedRealtimeMillis
        val confirmed = report.confirmedAtElapsedRealtimeMillis
        val session = report.clockSessionId

        if (
            observation == null ||
            staged == null ||
            confirmed == null ||
            session.isNullOrBlank()
        ) {
            return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.REPORT_TIMING_MISSING),
                policy = policy,
            )
        }

        if (session != input.clockSessionId) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.REPORT_CLOCK_SESSION_MISMATCH),
                policy = policy,
            )
        }

        if (
            observation < 0L ||
            staged < observation ||
            confirmed < staged ||
            input.nowElapsedRealtimeMillis < confirmed
        ) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.REPORT_TIME_ORDER_INVALID),
                policy = policy,
            )
        }

        val maxReadbackDelay = policy.maxReadbackDelayMillis
            ?: return unknown(
                input = input,
                reasons = setOf(FuelReachabilityReason.COMPONENT_MISSING),
                policy = policy,
            )

        if (
            maxReadbackDelay < 0L ||
            confirmed - observation > maxReadbackDelay
        ) {
            return unknown(
                input = input,
                status = if (maxReadbackDelay < 0L) {
                    ScenarioEvidenceStatus.CONFLICT
                } else {
                    ScenarioEvidenceStatus.STALE
                },
                reasons = if (maxReadbackDelay < 0L) {
                    setOf(FuelReachabilityReason.COMPONENT_INVALID)
                } else {
                    setOf(FuelReachabilityReason.REPORT_READBACK_DELAY_EXCEEDED)
                },
                policy = policy,
            )
        }

        return null
    }

    private fun validateRoute(
        report: FuelInputSnapshot,
        route: FuelRouteEvidence,
        input: FuelReachabilityEvaluationInput,
        policy: FuelReachabilityPolicyProfile,
    ): FuelReachabilityEvaluation? {
        if (route.clockSessionId != input.clockSessionId) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.ROUTE_CLOCK_SESSION_MISMATCH),
                policy = policy,
            )
        }

        if (route.contextGeneration != input.contextGeneration) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.ROUTE_CONTEXT_GENERATION_MISMATCH),
                policy = policy,
            )
        }

        if (route.reportRevision != report.revision) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.ROUTE_REPORT_REVISION_MISMATCH),
                policy = policy,
            )
        }

        if (!route.drivingDistanceMeters.isFinite() || route.drivingDistanceMeters <= 0.0) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.ROUTE_DISTANCE_INVALID),
                policy = policy,
            )
        }

        if (
            route.observedAtElapsedRealtimeMillis < 0L ||
            input.nowElapsedRealtimeMillis < route.observedAtElapsedRealtimeMillis
        ) {
            return unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.ROUTE_TIME_INVALID),
                policy = policy,
            )
        }

        return null
    }

    private fun computeEarliestDeadline(
        report: FuelInputSnapshot,
        route: FuelRouteEvidence,
        input: FuelReachabilityEvaluationInput,
        policy: FuelReachabilityPolicyProfile,
    ): Pair<FuelReachabilityEvaluation?, Long?> {
        val observation = report.observationEarliestElapsedRealtimeMillis
            ?: return Pair(
                unknown(
                    input = input,
                    reasons = setOf(FuelReachabilityReason.REPORT_TIMING_MISSING),
                    policy = policy,
                ),
                null,
            )

        val locationObserved = route.locationObservedAtElapsedRealtimeMillis
            ?: return Pair(
                unknown(
                    input = input,
                    reasons = setOf(FuelReachabilityReason.LOCATION_TIMING_MISSING),
                    policy = policy,
                ),
                null,
            )

        val maxReportAge = policy.maxReportAgeMillis
        val maxRouteAge = policy.maxRouteAgeMillis
        val maxLocationAge = policy.maxLocationAgeMillis
        val maxContinuityAge = policy.maxContinuityAgeMillis
        val policyValidUntil = policy.validUntilElapsedRealtimeMillis

        if (
            maxReportAge == null ||
            maxRouteAge == null ||
            maxLocationAge == null ||
            maxContinuityAge == null ||
            policyValidUntil == null
        ) {
            return Pair(
                unknown(
                    input = input,
                    reasons = setOf(FuelReachabilityReason.COMPONENT_MISSING),
                    policy = policy,
                ),
                null,
            )
        }

        if (
            maxReportAge < 0L ||
            maxRouteAge < 0L ||
            maxLocationAge < 0L ||
            maxContinuityAge < 0L ||
            policyValidUntil < 0L ||
            locationObserved < 0L ||
            input.nowElapsedRealtimeMillis < locationObserved
        ) {
            return Pair(
                unknown(
                    input = input,
                    status = ScenarioEvidenceStatus.CONFLICT,
                    reasons = setOf(FuelReachabilityReason.COMPONENT_INVALID),
                    policy = policy,
                ),
                null,
            )
        }

        val routeDeadline = safeAdd(
            route.observedAtElapsedRealtimeMillis,
            maxRouteAge,
        ) ?: return arithmeticDeadlineFailure(input, policy)
        val reportDeadline = safeAdd(
            observation,
            maxReportAge,
        ) ?: return arithmeticDeadlineFailure(input, policy)
        val locationDeadline = safeAdd(
            locationObserved,
            maxLocationAge,
        ) ?: return arithmeticDeadlineFailure(input, policy)
        val continuityDeadline = safeAdd(
            observation,
            maxContinuityAge,
        ) ?: return arithmeticDeadlineFailure(input, policy)

        val explicitRouteDeadline = route.expiresAtElapsedRealtimeMillis
        val deadlines = buildList {
            add(reportDeadline)
            add(routeDeadline)
            add(locationDeadline)
            add(continuityDeadline)
            add(policyValidUntil)
            if (explicitRouteDeadline != null) add(explicitRouteDeadline)
        }

        val deadline = deadlines.minOrNull()
            ?: return Pair(
                unknown(
                    input = input,
                    reasons = setOf(FuelReachabilityReason.COMPONENT_MISSING),
                    policy = policy,
                ),
                null,
            )

        if (input.nowElapsedRealtimeMillis >= deadline) {
            val reason = when (deadline) {
                policyValidUntil -> FuelReachabilityReason.POLICY_EXPIRED
                routeDeadline, explicitRouteDeadline -> FuelReachabilityReason.ROUTE_STALE
                locationDeadline -> FuelReachabilityReason.LOCATION_STALE
                continuityDeadline -> FuelReachabilityReason.CONTINUITY_DEADLINE_EXCEEDED
                else -> FuelReachabilityReason.REPORT_STALE
            }
            return Pair(
                unknown(
                    input = input,
                    status = ScenarioEvidenceStatus.STALE,
                    reasons = setOf(reason),
                    policy = policy,
                    validityDeadline = deadline,
                ),
                null,
            )
        }

        return Pair(null, deadline)
    }

    private fun arithmeticDeadlineFailure(
        input: FuelReachabilityEvaluationInput,
        policy: FuelReachabilityPolicyProfile,
    ): Pair<FuelReachabilityEvaluation?, Long?> =
        Pair(
            unknown(
                input = input,
                status = ScenarioEvidenceStatus.CONFLICT,
                reasons = setOf(FuelReachabilityReason.ARITHMETIC_INVALID),
                policy = policy,
            ),
            null,
        )

    private fun unknown(
        input: FuelReachabilityEvaluationInput,
        status: ScenarioEvidenceStatus = ScenarioEvidenceStatus.UNVERIFIED,
        reasons: Set<FuelReachabilityReason>,
        policy: FuelReachabilityPolicyProfile? = null,
        validityDeadline: Long? = null,
    ): FuelReachabilityEvaluation =
        FuelReachabilityEvaluation(
            state = FuelReachabilityState.UNKNOWN,
            status = status,
            satisfied = null,
            reasonCodes = reasons,
            policyId = policy?.policyId,
            policyVersion = policy?.policyVersion,
            validityDeadlineElapsedRealtimeMillis = validityDeadline,
            contextGeneration = input.contextGeneration,
        )

    private fun validNonNegative(value: Double): Boolean =
        value.isFinite() && value >= 0.0

    private fun floorToPrecision(
        value: Double,
        precision: Double,
    ): Double =
        floor(value / precision) * precision

    private fun ceilToPrecision(
        value: Double,
        precision: Double,
    ): Double =
        ceil(value / precision) * precision

    private fun safeAdd(
        left: Long,
        right: Long,
    ): Long? {
        if (right < 0L) return null
        if (left > Long.MAX_VALUE - right) return null
        return left + right
    }
}
