package com.rainbowphone89.asra.action

/**
 * Dormant process-owned identity composition only. Access does not issue a clean baseline,
 * admit a root, prepare guidance, initialize the SDK, or retain a request.
 *
 * Per-Activity attachments and per-request custody remain with their original owners.
 */
internal class LegacyGuidanceProcessContext private constructor(
    val ownership: LegacyGuidanceOwnership,
    val admission: AppWideFactoryAdmission,
    val hostOwner: LegacyHostGeneration.ProcessOwner,
    val lineageHolder: LegacySdkLineageHolder,
) {
    companion object {
        private val dormant by lazy {
            LegacyGuidanceProcessContext(
                LegacyGuidanceOwnership.dormantProduction(),
                AppWideFactoryAdmission.dormantProduction(),
                LegacyHostGeneration.ProcessOwner(),
                LegacySdkLineageHolder(),
            )
        }

        internal fun dormantProduction(): LegacyGuidanceProcessContext = dormant

        /** An isolated UNKNOWN realm, never a production reset or a clean issuer. */
        internal fun isolatedForTest(): LegacyGuidanceProcessContext =
            LegacyGuidanceProcessContext(
                LegacyGuidanceOwnership.isolatedUnknownBootstrapForTest().ownership,
                AppWideFactoryAdmission.isolatedTest(),
                LegacyHostGeneration.ProcessOwner(),
                LegacySdkLineageHolder(),
            )
    }
}
