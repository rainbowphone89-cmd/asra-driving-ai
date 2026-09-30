package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.Modifier

/** Pure JVM fake schedules. They do not establish Android lane or physical canvas behavior. */
class LegacyViewMutationExclusionTest {
    private class Fixture {
        val context = LegacyGuidanceProcessContext.isolatedForTest()
        val host = Any()
        val owner = Any()
        val custody = LegacyActivityHostCustody.attachOriginal(context, host, owner)
        val presentation = LegacySdkInitPresentationCustody.bindOriginal(custody, host, owner)
        val view = LegacyViewAttachmentIdentity()
        val lineage = context.lineageHolder.completeSuccess(context.lineageHolder.admitInit()!!)!!
        val guard = LegacyViewMutationExclusion()

        fun pending(): LegacyViewAttachmentIdentity.Attempt =
            (view.beginAttachment(custody.generation, lineage) as
                LegacyViewAttachmentIdentity.BeginResult.Begun).attempt
    }

    @Test fun freshNestedRepeatedOwnsAndExactRelease() {
        val guard = LegacyViewMutationExclusion()
        val first = guard.tryAcquire()!!
        assertTrue(guard.owns(first))
        assertNull(guard.tryAcquire())
        assertTrue(guard.owns(first))
        assertTrue(guard.owns(first))
        assertTrue(guard.releaseExact(first))
        assertFalse(guard.owns(first))
        assertFalse(guard.releaseExact(first))
        val second = guard.tryAcquire()!!
        assertNotSame(first, second)
        assertFalse(guard.owns(first))
        assertTrue(guard.owns(second))
        assertTrue(guard.releaseExact(second))
    }

    @Test fun independentGuardsRejectForeignPermitsAndCleanup() {
        val a = LegacyViewMutationExclusion()
        val b = LegacyViewMutationExclusion()
        val pa = a.tryAcquire()!!
        val pb = b.tryAcquire()!!
        assertFalse(a.owns(pb))
        assertFalse(b.owns(pa))
        assertFalse(a.releaseExact(pb))
        assertFalse(b.releaseExact(pa))
        assertTrue(a.owns(pa))
        assertTrue(b.owns(pb))
        assertTrue(a.releaseExact(pa))
        assertTrue(b.owns(pb))
        assertTrue(b.releaseExact(pb))
    }

    @Test fun reentrantFakeAddCannotInstallNestedViewAfterLogicalLoss() {
        val f = Fixture()
        val outer = f.guard.tryAcquire()!!
        val old = f.pending()
        val r = f.presentation.begin()!!
        var nestedRawInstalls = 0
        try {
            // The body models a reentrant external add, not an Android View call.
            assertEquals(LegacyViewAttachmentIdentity.InvalidateResult.INVALIDATED,
                f.view.invalidateOwnerInterval())
            assertTrue(f.presentation.invalidateOriginalInterval())
            val nested = f.guard.tryAcquire()
            if (nested != null) {
                nestedRawInstalls++
                f.guard.releaseExact(nested)
            }
            assertNull(nested)
            assertEquals(0, nestedRawInstalls)
            assertFalse(f.presentation.matches(r, f.custody, f.host, f.owner))
            assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused, f.view.commitAttached(old))
            assertTrue(f.guard.owns(outer))
        } finally {
            assertTrue(f.guard.releaseExact(outer))
        }
        val next = f.guard.tryAcquire()!!
        assertNotSame(outer, next)
        assertTrue(f.guard.releaseExact(next))
    }

    @Test fun presentationSupersessionAndViewInvalidationDoNotReleaseGuard() {
        val f = Fixture()
        val permit = f.guard.tryAcquire()!!
        try {
            val r1 = f.presentation.begin()!!
            val r2 = f.presentation.begin()!!
            assertFalse(f.presentation.matches(r1, f.custody, f.host, f.owner))
            assertTrue(f.presentation.matches(r2, f.custody, f.host, f.owner))
            val p = f.pending()
            assertEquals(LegacyViewAttachmentIdentity.InvalidateResult.INVALIDATED,
                f.view.invalidateOwnerInterval())
            assertFalse(f.view.matchesPending(p, f.custody.generation, f.lineage))
            assertTrue(f.guard.owns(permit))
            assertNull(f.guard.tryAcquire())
        } finally {
            assertTrue(f.guard.releaseExact(permit))
        }
    }

    @Test fun hostLossDoesNotReleaseGuard() {
        val f = Fixture()
        val permit = f.guard.tryAcquire()!!
        try {
            assertEquals(LegacyHostGeneration.Result.Applied(Unit),
                f.custody.clearForPause { exact -> assertSame(f.owner, exact) })
            assertTrue(f.guard.owns(permit))
            assertNull(f.guard.tryAcquire())
        } finally {
            assertTrue(f.guard.releaseExact(permit))
        }
    }

    @Test fun fakeConstructorConfigRemoveAddParentFailuresHoldThroughCleanup() {
        for (seam in listOf("constructor", "config", "remove", "add", "parent")) {
            val f = Fixture()
            val permit = f.guard.tryAcquire()!!
            val pending = f.pending()
            val interval = f.presentation.begin()!!
            var nextRawEffects = 0
            try {
                try {
                    throw IllegalStateException("fake $seam failure")
                } catch (_: IllegalStateException) {
                    assertEquals(LegacyViewAttachmentIdentity.AbortResult.ABORTED,
                        f.view.abort(pending))
                    assertTrue(f.presentation.retireExact(interval))
                    assertNull(f.guard.tryAcquire())
                    assertTrue(f.guard.owns(permit))
                }
                if (f.view.matchesPending(pending, f.custody.generation, f.lineage))
                    nextRawEffects++ // modeled next raw step only while the same attempt remains current
                assertEquals(0, nextRawEffects)
                assertSame(LegacyViewAttachmentIdentity.CommitResult.Refused,
                    f.view.commitAttached(pending))
            } finally {
                assertTrue(f.guard.owns(permit))
                assertTrue(f.guard.releaseExact(permit))
            }
            assertFalse(f.guard.owns(permit))
        }
    }

    @Test fun postcommitFakeFailureRetiresTokenWhileGuardRemainsOwned() {
        val f = Fixture()
        val permit = f.guard.tryAcquire()!!
        try {
            val pending = f.pending()
            val token = (f.view.commitAttached(pending) as
                LegacyViewAttachmentIdentity.CommitResult.Attached).token
            try {
                throw IllegalStateException("fake map/UI failure")
            } catch (_: IllegalStateException) {
                assertEquals(LegacyViewAttachmentIdentity.RetireResult.RETIRED,
                    f.view.retireExact(token))
                assertTrue(f.guard.owns(permit))
                assertNull(f.guard.tryAcquire())
            }
        } finally {
            assertTrue(f.guard.releaseExact(permit))
        }
    }

    @Test fun staleAndForeignCleanupCannotReleaseSuccessor() {
        val a = LegacyViewMutationExclusion()
        val b = LegacyViewMutationExclusion()
        val first = a.tryAcquire()!!
        assertTrue(a.releaseExact(first))
        val successor = a.tryAcquire()!!
        val foreign = b.tryAcquire()!!
        assertFalse(a.releaseExact(first))
        assertFalse(a.releaseExact(foreign))
        assertFalse(b.releaseExact(successor))
        assertTrue(a.owns(successor))
        assertTrue(b.owns(foreign))
        assertTrue(a.releaseExact(successor))
        assertTrue(b.releaseExact(foreign))
    }

    @Test fun fakeLaneRefusesBeforeAcquisitionAndRawEffect() {
        val guard = LegacyViewMutationExclusion()
        var rawEffects = 0
        val fakeLaneAllowed = false
        val refused = if (fakeLaneAllowed) guard.tryAcquire() else null
        if (refused != null) rawEffects++
        assertNull(refused)
        assertEquals(0, rawEffects)
        val accepted = guard.tryAcquire()!!
        assertTrue(guard.owns(accepted))
        assertTrue(guard.releaseExact(accepted))
    }

    @Test fun onlyMonitorAndCurrentAndIssuerAreRetained() {
        val type = LegacyViewMutationExclusion::class.java
        assertTrue(Modifier.isFinal(type.modifiers))
        val fields = type.declaredFields.filterNot { it.isSynthetic || Modifier.isStatic(it.modifiers) }
        assertEquals(setOf("monitor", "current"), fields.map { it.name }.toSet())
        assertTrue(fields.all { Modifier.isPrivate(it.modifiers) })
        assertEquals(Any::class.java, fields.single { it.name == "monitor" }.type)
        assertEquals(LegacyViewMutationExclusion.Permit::class.java,
            fields.single { it.name == "current" }.type)
        val permit = LegacyViewMutationExclusion.Permit::class.java
        assertTrue(Modifier.isFinal(permit.modifiers))
        val permitFields = permit.declaredFields.filterNot {
            it.isSynthetic || Modifier.isStatic(it.modifiers)
        }
        assertEquals(listOf("issuer"), permitFields.map { it.name })
        assertEquals(type, permitFields.single().type)
        assertTrue(Modifier.isPrivate(permitFields.single().modifiers))
        assertTrue(permit.declaredConstructors.all { Modifier.isPrivate(it.modifiers) ||
            it.isSynthetic })
        val methods = type.declaredMethods.filterNot { it.isSynthetic }
        assertEquals(setOf("tryAcquire", "owns", "releaseExact"),
            methods.map { it.name.substringBefore('$') }.toSet())
        assertTrue(methods.none { method -> method.parameterTypes.any {
            java.util.function.Function::class.java.isAssignableFrom(it) ||
                Runnable::class.java.isAssignableFrom(it)
        } })
    }

    @Test fun repeatedIntervalsLeaveAllPriorPermitsStale() {
        val guard = LegacyViewMutationExclusion()
        val prior = ArrayList<LegacyViewMutationExclusion.Permit>()
        repeat(128) {
            val permit = guard.tryAcquire()!!
            assertTrue(prior.all { old -> old !== permit && !guard.owns(old) })
            assertTrue(guard.owns(permit))
            assertTrue(guard.releaseExact(permit))
            prior.add(permit)
        }
        assertNull(LegacyViewMutationExclusion::class.java.getDeclaredField("current")
            .apply { isAccessible = true }.get(guard))
    }
}
