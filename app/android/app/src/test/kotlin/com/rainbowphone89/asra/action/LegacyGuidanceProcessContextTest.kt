package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.Modifier

/** App-owned identity tests only; no Android, SDK, vendor or bootstrap invocation. */
class LegacyGuidanceProcessContextTest {
    private val context = LegacyGuidanceProcessContext.Companion

    @Test fun productionAccessIsStableAndUsesExistingCanonicalOwners() {
        val first = context.dormantProduction()
        val second = context.dormantProduction()
        assertSame(first, second)
        assertSame(first.ownership, second.ownership)
        assertSame(first.admission, second.admission)
        assertSame(first.hostOwner, second.hostOwner)
        assertSame(first.lineageHolder, second.lineageHolder)
        assertSame(LegacyGuidanceOwnership.dormantProduction(), first.ownership)
        assertSame(AppWideFactoryAdmission.dormantProduction(), first.admission)
        assertEquals(LegacyGuidanceOwnership.Phase.UNKNOWN_BASELINE, first.ownership.inspect().phase)
    }

    @Test fun productionAccessCannotPrepareEvenWithLocallyMintedValidMarkers() {
        val ownership = context.dormantProduction().ownership
        fun marker(role: LegacyGuidanceOwnership.Role) = ownership.marker(role)
        assertNull(ownership.prepare(
            LegacyGuidanceOwnership.Mode.INIT,
            marker(LegacyGuidanceOwnership.Role.ROOT),
            marker(LegacyGuidanceOwnership.Role.SDK_LINEAGE),
            marker(LegacyGuidanceOwnership.Role.HOST_GENERATION),
            marker(LegacyGuidanceOwnership.Role.VIEW_ATTACHMENT),
        ))
        assertEquals(LegacyGuidanceOwnership.Phase.UNKNOWN_BASELINE, ownership.inspect().phase)
    }

    @Test fun isolatedContextsAreFullyDistinctAndCannotChangeCanonicalReferences() {
        val production = context.dormantProduction()
        val beforeC = production.ownership.inspect()
        val beforePco = production.admission.inspect()
        val a = context.isolatedForTest()
        val b = context.isolatedForTest()
        assertNotSame(a, b)
        assertNotSame(a.ownership, b.ownership)
        assertNotSame(a.admission, b.admission)
        assertNotSame(a.hostOwner, b.hostOwner)
        assertNotSame(a.lineageHolder, b.lineageHolder)
        assertNotSame(production.ownership, a.ownership)
        assertNotSame(production.admission, a.admission)
        assertNotSame(production.hostOwner, a.hostOwner)
        assertNotSame(production.lineageHolder, a.lineageHolder)
        assertEquals(LegacyGuidanceOwnership.Phase.UNKNOWN_BASELINE, a.ownership.inspect().phase)
        assertEquals(LegacyGuidanceOwnership.Phase.UNKNOWN_BASELINE, b.ownership.inspect().phase)
        assertSame(production, context.dormantProduction())
        assertEquals(beforeC, production.ownership.inspect())
        assertEquals(beforePco, production.admission.inspect())
    }

    @Test fun foreignHostOwnerCannotOperateAnotherContextGeneration() {
        val a = context.isolatedForTest()
        val b = context.isolatedForTest()
        val host = Any()
        val owner = Any()
        val generation = a.hostOwner.attach(host, owner)
        assertEquals(
            LegacyHostGeneration.Result.Refused(LegacyHostGeneration.Refusal.WRONG_PROCESS),
            b.hostOwner.markActive(generation, host),
        )
        assertEquals(
            LegacyHostGeneration.Result.Applied(Unit),
            a.hostOwner.markActive(generation, host),
        )
    }

    @Test fun foreignLineageRequestAndLineageAreRejected() {
        val a = context.isolatedForTest()
        val b = context.isolatedForTest()
        val request = a.lineageHolder.admitInit()!!
        val other = b.lineageHolder.admitInit()!!
        assertNull(b.lineageHolder.completeSuccess(request))
        assertFalse(b.lineageHolder.completeFailure(request))
        val lineage = a.lineageHolder.completeSuccess(request)!!
        assertFalse(b.lineageHolder.matchesCurrent(lineage))
        assertSame(lineage, a.lineageHolder.currentLineage())
        assertTrue(a.lineageHolder.matchesCurrent(lineage))
        assertNotNull(b.lineageHolder.completeSuccess(other))
    }

    @Test fun foreignCMarkerAndPcoRootCannotCrossContexts() {
        val a = context.isolatedForTest()
        val b = context.isolatedForTest()
        val marker = a.ownership.marker(LegacyGuidanceOwnership.Role.ROOT)
        assertTrue(marker.belongsTo(a.ownership, LegacyGuidanceOwnership.Role.ROOT))
        assertFalse(marker.belongsTo(b.ownership, LegacyGuidanceOwnership.Role.ROOT))
        val root = a.admission.beginLegacyRoot(AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH)!!
        assertNull(b.admission.registerInitialStep(root, AppWideFactoryAdmission.StepStage.ORDINARY_WORKER))
        assertFalse(b.admission.finishRoot(root))
        assertNotNull(a.admission.registerInitialStep(root, AppWideFactoryAdmission.StepStage.ORDINARY_WORKER))
    }

    @Test fun contextSurfaceRetainsOnlyFourOwnersAndNoAdmissionOperations() {
        val type = LegacyGuidanceProcessContext::class.java
        assertTrue(type.declaredConstructors.any { Modifier.isPrivate(it.modifiers) })
        val fields = type.declaredFields.filterNot { Modifier.isStatic(it.modifiers) || it.isSynthetic }
        val expected = setOf(
            LegacyGuidanceOwnership::class.java,
            AppWideFactoryAdmission::class.java,
            LegacyHostGeneration.ProcessOwner::class.java,
            LegacySdkLineageHolder::class.java,
        )
        assertTrue(expected.all { owner -> fields.count { it.type == owner } == 1 })
        assertTrue(fields.all { it.type in expected })
        val forbidden = listOf(
            "Activity", "KNNaviView", "KNGuidance", "KNTrip", "LegacyRoot",
            "LaunchClaim", "Attempt", "Identity", "Proxy", "DelegateEpoch",
            "ViewAttachmentIdentity", "Collection", "Map", "List",
        )
        assertTrue(fields.none { f -> forbidden.any { it in f.type.name } })
        val names = type.declaredMethods.filterNot { it.isSynthetic }.map { it.name.lowercase() }
        val operations = listOf(
            "issue", "prepare", "seal", "enter", "beginlaunch", "attach",
            "initialize", "init", "submit", "install", "invoke", "cleanup", "reset",
            "retry", "start", "newdestination", "latest", "currentattempt",
        )
        assertTrue(names.none { n -> operations.any { it in n } })
        assertFalse(names.any { "issueatstartup" in it || "issueproductioncleanbaseline" in it })
        assertEquals(LegacyGuidanceOwnership.Phase.UNKNOWN_BASELINE,
            context.isolatedForTest().ownership.inspect().phase)
        assertEquals(LegacyGuidanceOwnership.Phase.UNKNOWN_BASELINE,
            context.dormantProduction().ownership.inspect().phase)
    }
}
