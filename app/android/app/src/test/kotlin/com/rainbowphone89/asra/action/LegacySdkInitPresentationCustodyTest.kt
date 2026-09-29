package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.lang.ref.WeakReference
import java.lang.reflect.Modifier

/** Pure JVM presentation-interval evidence; no production context or vendor invocation. */
class LegacySdkInitPresentationCustodyTest {
    private class Fixture(
        val context: LegacyGuidanceProcessContext = LegacyGuidanceProcessContext.isolatedForTest(),
    ) {
        val host = Any()
        val owner = Any()
        val custody = LegacyActivityHostCustody.attachOriginal(context, host, owner)
        val presentation = LegacySdkInitPresentationCustody.bindOriginal(custody, host, owner)

        fun matches(token: LegacySdkInitPresentationCustody.Attempt): Boolean =
            presentation.matches(token, custody, host, owner)
    }

    @Test fun fixedOriginalCustodyAndRepeatedFreshnessDoNotTouchHostOrLineage() {
        val f = Fixture()
        val hostBefore = f.custody.generation.inspect()
        val lineageBefore = f.context.lineageHolder.inspect()
        val bound = LegacySdkInitPresentationCustody::class.java.getDeclaredField("custody")
        bound.isAccessible = true
        assertSame(f.custody, bound.get(f.presentation))
        assertSame(f.context, f.custody.context)
        assertSame(f.context.hostOwner, f.custody.context.hostOwner)

        val first = f.presentation.begin()!!
        assertTrue(f.matches(first))
        assertTrue(f.matches(first)) // freshness is deliberately not consumed by matching
        assertEquals(hostBefore, f.custody.generation.inspect())
        assertEquals(lineageBefore, f.context.lineageHolder.inspect())
        assertNull(f.context.lineageHolder.currentLineage())
    }

    @Test fun secondBeginSupersedesFirstAndStaleFailureCannotRetireSuccessor() {
        val f = Fixture()
        val first = f.presentation.begin()!!
        val second = f.presentation.begin()!!
        assertNotSame(first, second)
        assertFalse(f.matches(first))
        assertTrue(f.matches(second))
        assertFalse(f.presentation.retireExact(first))
        assertTrue(f.matches(second))
        assertTrue(f.presentation.retireExact(second))
        assertFalse(f.matches(second))
        assertFalse(f.presentation.retireExact(second))
    }

    @Test fun wrongCustodyHostAndOwnerRefuseWithoutChangingRightfulInterval() {
        val f = Fixture()
        val foreign = LegacyActivityHostCustody.attachOriginal(f.context, Any(), Any())
        val token = f.presentation.begin()!!
        assertFalse(f.presentation.matches(token, foreign, f.host, f.owner))
        assertFalse(f.presentation.matches(token, f.custody, Any(), f.owner))
        assertFalse(f.presentation.matches(token, f.custody, f.host, Any()))
        assertTrue(f.matches(token))
    }

    @Test fun twoActivitiesShareProcessButNeverRetargetOriginalPresentation() {
        val context = LegacyGuidanceProcessContext.isolatedForTest()
        val a = Fixture(context)
        val b = Fixture(context)
        val aToken = a.presentation.begin()!!
        val bToken = b.presentation.begin()!!
        assertSame(context, a.custody.context)
        assertSame(context, b.custody.context)
        assertSame(a.custody.context.lineageHolder, b.custody.context.lineageHolder)
        assertSame(a.custody.context.hostOwner, b.custody.context.hostOwner)
        assertNotSame(a.custody.generation, b.custody.generation)
        assertNotSame(aToken, bToken)
        assertFalse(a.presentation.matches(bToken, a.custody, a.host, a.owner))
        assertFalse(b.presentation.matches(aToken, b.custody, b.host, b.owner))
        assertFalse(a.presentation.matches(aToken, b.custody, b.host, b.owner))
        assertFalse(b.presentation.matches(bToken, a.custody, a.host, a.owner))
        assertFalse(b.presentation.retireExact(aToken))
        assertFalse(a.presentation.retireExact(bToken))
        assertTrue(a.matches(aToken))
        assertTrue(b.matches(bToken))
    }

    @Test fun lifecycleInvalidationCannotReviveOldIntervalEvenWithSameHostGeneration() {
        val f = Fixture()
        val generation = f.custody.generation
        val first = f.presentation.begin()!!
        assertTrue(f.presentation.invalidateOriginalInterval())
        assertFalse(f.matches(first))
        assertFalse(f.presentation.invalidateOriginalInterval())
        assertSame(generation, f.custody.generation)
        val second = f.presentation.begin()!! // fresh local request after modeled lifecycle loss
        assertNotSame(first, second)
        assertFalse(f.matches(first))
        assertTrue(f.matches(second))
        assertSame(generation, f.custody.generation)
        // This models local invalidation only; the real Activity's eligibility remains external.
    }

    @Test fun clearedWeakHostRefMakesOldTokenStaleAndNewBeginUnavailable() {
        val f = Fixture()
        val token = f.presentation.begin()!!
        weakField(f.presentation, "hostRef").clear() // deterministic, without GC timing
        assertFalse(f.matches(token))
        assertNull(f.presentation.begin())
        assertFalse(f.presentation.retireExact(token))
        assertFalse(f.presentation.invalidateOriginalInterval())
    }

    @Test fun clearedWeakOwnerRefMakesOldTokenStaleAndNewBeginUnavailable() {
        val f = Fixture()
        val token = f.presentation.begin()!!
        weakField(f.presentation, "ownerRef").clear()
        assertFalse(f.matches(token))
        assertNull(f.presentation.begin())
        assertFalse(f.presentation.retireExact(token))
        assertFalse(f.presentation.invalidateOriginalInterval())
    }

    @Test fun processSuccessSurvivesLocalPresentationInvalidation() {
        val f = Fixture()
        val token = f.presentation.begin()!!
        val result = LegacySdkInitMediationSupport(f.context.lineageHolder).ensure()
        assertTrue(result is LegacySdkInitMediationSupport.EnsureResult.Admitted)
        val admission = (result as LegacySdkInitMediationSupport.EnsureResult.Admitted).admission
        val opened = admission.openInvocation()
        assertTrue(opened is LegacySdkInitMediationSupport.OpenResult.Opened)
        val invocation = (opened as LegacySdkInitMediationSupport.OpenResult.Opened).invocation
        assertTrue(f.presentation.invalidateOriginalInterval())
        val candidate = invocation.completionPort.success()
        assertEquals(LegacySdkInitInvocationSettlement.Disposition.STAGED, candidate.disposition)
        assertNull(f.context.lineageHolder.currentLineage())
        val committed = invocation.recordReturned()
        assertEquals(LegacySdkInitInvocationSettlement.Phase.COMMITTED_SUCCESS, committed.phase)
        val lineage = committed.lineage
        assertNotNull(lineage)
        assertSame(lineage, f.context.lineageHolder.currentLineage())
        assertTrue(f.context.lineageHolder.matchesCurrent(lineage!!))
        assertFalse(f.matches(token))
        assertEquals(LegacySdkInitMediationSupport.EnsureResult.Current::class.java,
            LegacySdkInitMediationSupport(f.context.lineageHolder).ensure()::class.java)
    }

    @Test fun exactAttemptAndCustodyHaveOnlyBoundedWeakLocalState() {
        val owner = LegacySdkInitPresentationCustody::class.java
        assertTrue(Modifier.isFinal(owner.modifiers))
        assertTrue(owner.declaredConstructors.any { Modifier.isPrivate(it.modifiers) &&
            it.parameterTypes.toList() == listOf(
                LegacyActivityHostCustody::class.java, Any::class.java, Any::class.java) })
        val fields = owner.declaredFields.filterNot { it.isSynthetic || Modifier.isStatic(it.modifiers) }
        assertEquals(setOf("custody", "hostRef", "ownerRef", "monitor", "current"),
            fields.map { it.name }.toSet())
        assertEquals(5, fields.size)
        assertEquals(LegacyActivityHostCustody::class.java, fields.single { it.name == "custody" }.type)
        assertEquals(WeakReference::class.java, fields.single { it.name == "hostRef" }.type)
        assertEquals(WeakReference::class.java, fields.single { it.name == "ownerRef" }.type)
        assertEquals(Any::class.java, fields.single { it.name == "monitor" }.type)
        assertEquals(LegacySdkInitPresentationCustody.Attempt::class.java,
            fields.single { it.name == "current" }.type)

        val tokenType = LegacySdkInitPresentationCustody.Attempt::class.java
        assertTrue(Modifier.isFinal(tokenType.modifiers))
        val tokenFields = tokenType.declaredFields.filterNot { it.isSynthetic || Modifier.isStatic(it.modifiers) }
        assertEquals(1, tokenFields.size)
        assertEquals(LegacySdkInitPresentationCustody::class.java, tokenFields.single().type)
        assertEquals("issuer", tokenFields.single().name)
        val f = Fixture()
        repeat(50) {
            val token = f.presentation.begin()!!
            assertTrue(f.matches(token))
            assertTrue(f.presentation.retireExact(token))
        }
        assertFalse(f.presentation.invalidateOriginalInterval())
        assertFalse(f.context.lineageHolder.inspect().lineageAvailable)
    }

    private fun weakField(target: LegacySdkInitPresentationCustody, name: String): WeakReference<*> {
        val field = LegacySdkInitPresentationCustody::class.java.getDeclaredField(name)
        field.isAccessible = true
        return field.get(target) as WeakReference<*>
    }
}
