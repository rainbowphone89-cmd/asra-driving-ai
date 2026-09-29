package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.lang.ref.WeakReference
import java.lang.reflect.Modifier

/** Pure JVM original-host custody evidence. No global clean issuer or Android SDK execution. */
class LegacyActivityHostCustodyTest {
    private class FakeOwner {
        var clears = 0
        var launches = 0L
    }

    private class Fixture(
        val context: LegacyGuidanceProcessContext = LegacyGuidanceProcessContext.isolatedForTest(),
    ) {
        val host = Any()
        val owner = FakeOwner()
        val custody = LegacyActivityHostCustody.attachOriginal(context, host, owner)
        val process get() = context.hostOwner
        val generation get() = custody.generation

        fun clear(expectedState: LegacyHostGeneration.State? = null): (Any) -> Unit = { exact ->
            assertSame(owner, exact)
            expectedState?.let { assertEquals(it, generation.inspect().state) }
            owner.clears++
        }

        fun resume(): LegacyActivityHostCustody.ResumeCompletion {
            val prepared = custody.prepareResume(clear()) as LegacyActivityHostCustody.ResumePreparation.Prepared
            return custody.completeResume(prepared.invocation)
        }

        fun root(): AppWideFactoryAdmission.LegacyRoot =
            context.admission.beginLegacyRoot(AppWideFactoryAdmission.RootKind.ORDINARY_LAUNCH)!!

        fun claim(root: AppWideFactoryAdmission.LegacyRoot): LegacyHostGeneration.LaunchClaim =
            (process.beginLaunch(generation, root, host, owner) { exact ->
                assertSame(owner, exact)
                ++owner.launches
            } as LegacyHostGeneration.Result.Applied).value

        fun effect(claim: LegacyHostGeneration.LaunchClaim, root: AppWideFactoryAdmission.LegacyRoot) =
            process.effectAtDelivery(generation, claim, root, host, owner)
    }

    @Test fun oneCustodyRetainsOneGenerationAcrossAllTransitions() {
        val f = Fixture()
        val exact = f.generation
        assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, exact.inspect().state)
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Activated, f.resume())
        assertEquals(LegacyHostGeneration.Result.Applied(Unit), f.custody.clearForPause(f.clear()))
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Activated, f.resume())
        assertEquals(LegacyHostGeneration.Result.Applied(Unit), f.custody.clearForStop(f.clear()))
        assertEquals(LegacyHostGeneration.Result.Applied(Unit), f.custody.destroy(f.clear()))
        assertSame(exact, f.custody.generation)
        assertSame(f.context, f.custody.context)
        assertSame(f.process, f.custody.context.hostOwner)
        assertEquals(5, f.owner.clears)
        assertFalse(exact.inspect().released)
    }

    @Test fun twoCustodiesShareOneProcessOwnerButNotGenerationOrOwner() {
        val context = LegacyGuidanceProcessContext.isolatedForTest()
        val a = Fixture(context)
        val b = Fixture(context)
        assertSame(a.context, b.context)
        assertSame(a.process, b.process)
        assertNotSame(a.generation, b.generation)
        assertNotSame(a.owner, b.owner)
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Activated, a.resume())
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Activated, b.resume())
        assertEquals(LegacyHostGeneration.Result.Applied(Unit), a.custody.destroy(a.clear()))
        assertEquals(LegacyHostGeneration.State.ATTACHED_ACTIVE, b.generation.inspect().state)
        // B's own resume clear occurred once; destroying A never adds a B clear.
        assertEquals(1, b.owner.clears)
    }

    @Test fun freshGenerationCannotBeginBeforeResume() {
        val f = Fixture()
        var begins = 0
        assertEquals(LegacyHostGeneration.Result.Refused(LegacyHostGeneration.Refusal.INACTIVE),
            f.process.beginLaunch(f.generation, f.root(), f.host, f.owner) { begins++; 1L })
        assertEquals(0, begins)
        assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.generation.inspect().state)
    }

    @Test fun firstResumeClearsBeforeActivationAndDuplicateCompletionIsStale() {
        val f = Fixture()
        val preparation = f.custody.prepareResume(f.clear(LegacyHostGeneration.State.ATTACHED_INACTIVE))
            as LegacyActivityHostCustody.ResumePreparation.Prepared
        assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.generation.inspect().state)
        assertEquals(1, f.owner.clears)
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Activated,
            f.custody.completeResume(preparation.invocation))
        assertEquals(LegacyHostGeneration.State.ATTACHED_ACTIVE, f.generation.inspect().state)
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Stale,
            f.custody.completeResume(preparation.invocation))
        assertEquals(1, f.owner.clears)
    }

    @Test fun pauseRetiresOldClaimBeforeExactlyOneOwnerClear() {
        val f = Fixture()
        f.resume()
        val root = f.root()
        val claim = f.claim(root)
        val before = f.owner.clears
        assertEquals(LegacyHostGeneration.Result.Applied(Unit), f.custody.clearForPause { exact ->
            assertSame(f.owner, exact)
            assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.generation.inspect().state)
            assertFalse(f.generation.inspect().claimPresent)
            f.owner.clears++
        })
        assertEquals(before + 1, f.owner.clears)
        assertFalse(f.generation.inspect().claimPresent)
        assertNotEquals(LegacyHostGeneration.Effect.CURRENT, f.effect(claim, root))
    }

    @Test fun cleanPauseResumeUsesSameGenerationAndOnlyNewClaimCanBeCurrent() {
        val f = Fixture()
        f.resume()
        val g = f.generation
        val oldRoot = f.root()
        val old = f.claim(oldRoot)
        f.custody.clearForPause(f.clear())
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Activated, f.resume())
        assertSame(g, f.generation)
        assertNotEquals(LegacyHostGeneration.Effect.CURRENT, f.effect(old, oldRoot))
        val newRoot = f.root()
        val fresh = f.claim(newRoot)
        assertNotSame(old, fresh)
        assertEquals(LegacyHostGeneration.Effect.CURRENT, f.effect(fresh, newRoot))
    }

    @Test fun failedPausePoisonsLaterSuccessfulResumeClear() {
        val f = Fixture()
        f.resume()
        val root = f.root()
        val claim = f.claim(root)
        assertEquals(LegacyHostGeneration.Result.Refused(LegacyHostGeneration.Refusal.MUTATION_FAILED),
            f.custody.clearForPause { throw IllegalStateException("clear") })
        assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.generation.inspect().state)
        assertFalse(f.generation.inspect().claimPresent)
        assertEquals(LegacyHostGeneration.Effect.CLEANUP_UNKNOWN, f.effect(claim, root))
        val preparation = f.custody.prepareResume(f.clear())
            as LegacyActivityHostCustody.ResumePreparation.Prepared
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Refused(LegacyHostGeneration.Refusal.CLEANUP_UNKNOWN),
            f.custody.completeResume(preparation.invocation))
        assertSame(f.generation, f.custody.generation)
        assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.generation.inspect().state)
    }

    @Test fun partialClearThenThrowCannotBeRepairedByAnotherClear() {
        val f = Fixture()
        f.resume()
        val before = f.owner.clears
        assertEquals(LegacyHostGeneration.Result.Refused(LegacyHostGeneration.Refusal.MUTATION_FAILED),
            f.custody.clearForPause { exact ->
                assertSame(f.owner, exact)
                f.owner.clears++
                throw IllegalStateException("partial")
            })
        assertEquals(before + 1, f.owner.clears)
        assertFalse(f.generation.inspect().clearingCompleted)
        assertEquals(LegacyHostGeneration.Result.Applied(Unit), f.custody.clearForStop(f.clear()))
        assertTrue(f.generation.inspect().clearingCompleted)
        val pending = f.custody.prepareResume(f.clear())
            as LegacyActivityHostCustody.ResumePreparation.Prepared
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Refused(LegacyHostGeneration.Refusal.CLEANUP_UNKNOWN),
            f.custody.completeResume(pending.invocation))
    }

    @Test fun destroyInvalidatesWithoutReleaseAndDuplicateDoesNotClearTwice() {
        val f = Fixture()
        f.resume()
        val before = f.owner.clears
        assertEquals(LegacyHostGeneration.Result.Applied(Unit), f.custody.destroy(f.clear()))
        assertEquals(LegacyHostGeneration.State.INVALIDATED, f.generation.inspect().state)
        assertTrue(f.generation.inspect().clearingCompleted)
        assertFalse(f.generation.inspect().released)
        assertEquals(before + 1, f.owner.clears)
        assertEquals(LegacyHostGeneration.Result.Applied(Unit), f.custody.destroy(f.clear()))
        assertEquals(before + 1, f.owner.clears)
        // A repeated H clear is idempotent, but its token cannot restore an invalidated host.
        val later = f.custody.prepareResume(f.clear()) as LegacyActivityHostCustody.ResumePreparation.Prepared
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Refused(LegacyHostGeneration.Refusal.HOST_STALE_CLEARED),
            f.custody.completeResume(later.invocation))
    }

    @Test fun successfulDestroyAfterPausePoisonRemainsInvalidated() {
        val f = Fixture()
        f.resume()
        f.custody.clearForPause { throw IllegalStateException("poison") }
        assertEquals(LegacyHostGeneration.Result.Applied(Unit), f.custody.destroy(f.clear()))
        assertEquals(LegacyHostGeneration.State.INVALIDATED, f.generation.inspect().state)
        assertTrue(f.generation.inspect().clearingCompleted)
        assertFalse(f.generation.inspect().released)
        val later = f.custody.prepareResume(f.clear()) as LegacyActivityHostCustody.ResumePreparation.Prepared
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Refused(LegacyHostGeneration.Refusal.HOST_STALE_CLEARED),
            f.custody.completeResume(later.invocation))
    }

    @Test fun foreignTokenCannotCompleteOrAbandonTheOtherCustody() {
        val context = LegacyGuidanceProcessContext.isolatedForTest()
        val a = Fixture(context)
        val b = Fixture(context)
        val ar = (a.custody.prepareResume(a.clear()) as LegacyActivityHostCustody.ResumePreparation.Prepared).invocation
        val br = (b.custody.prepareResume(b.clear()) as LegacyActivityHostCustody.ResumePreparation.Prepared).invocation
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Stale, b.custody.completeResume(ar))
        assertFalse(b.custody.abandonResume(ar))
        assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, b.generation.inspect().state)
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Activated, b.custody.completeResume(br))
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Activated, a.custody.completeResume(ar))
    }

    @Test fun startAndStopEachClearOnceAndLaterFailurePoisons() {
        val f = Fixture()
        assertEquals(LegacyHostGeneration.Result.Applied(Unit), f.custody.clearForStart(f.clear()))
        assertEquals(1, f.owner.clears)
        assertEquals(LegacyHostGeneration.Result.Refused(LegacyHostGeneration.Refusal.MUTATION_FAILED),
            f.custody.clearForStop { exact ->
                assertSame(f.owner, exact)
                f.owner.clears++
                throw IllegalStateException("second")
            })
        assertEquals(2, f.owner.clears)
        assertFalse(f.generation.inspect().clearingCompleted)
        val r = f.custody.prepareResume(f.clear())
            as LegacyActivityHostCustody.ResumePreparation.Prepared
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Refused(LegacyHostGeneration.Refusal.CLEANUP_UNKNOWN),
            f.custody.completeResume(r.invocation))
    }

    @Test fun abandonSimulatesUnsuccessfulExternalResumeWithoutSdkExecution() {
        val f = Fixture()
        val r = (f.custody.prepareResume(f.clear()) as LegacyActivityHostCustody.ResumePreparation.Prepared).invocation
        assertTrue(f.custody.abandonResume(r))
        assertFalse(f.custody.abandonResume(r))
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Stale, f.custody.completeResume(r))
        assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.generation.inspect().state)
    }

    @Test fun pauseStopAndDestroyRevokeOldResumeCompletion() {
        for (event in listOf("PAUSE", "STOP", "DESTROY")) {
            val f = Fixture()
            val r = (f.custody.prepareResume(f.clear()) as LegacyActivityHostCustody.ResumePreparation.Prepared).invocation
            when (event) {
                "PAUSE" -> f.custody.clearForPause(f.clear())
                "STOP" -> f.custody.clearForStop(f.clear())
                else -> f.custody.destroy(f.clear())
            }
            assertEquals(event, LegacyActivityHostCustody.ResumeCompletion.Stale, f.custody.completeResume(r))
            assertNotEquals(event, LegacyHostGeneration.State.ATTACHED_ACTIVE, f.generation.inspect().state)
        }
    }

    @Test fun secondResumeMakesFirstStaleAndStaleAbandonCannotCancelSecond() {
        val f = Fixture()
        val r1 = (f.custody.prepareResume(f.clear()) as LegacyActivityHostCustody.ResumePreparation.Prepared).invocation
        val r2 = (f.custody.prepareResume(f.clear()) as LegacyActivityHostCustody.ResumePreparation.Prepared).invocation
        assertNotSame(r1, r2)
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Stale, f.custody.completeResume(r1))
        assertFalse(f.custody.abandonResume(r1))
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Activated, f.custody.completeResume(r2))
    }

    @Test fun weakOriginalOwnerUnavailableCannotMintClearReceipt() {
        val f = Fixture()
        val field = LegacyActivityHostCustody::class.java.getDeclaredField("ownerRef").apply { isAccessible = true }
        (field.get(f.custody) as WeakReference<*>).clear()
        var callbacks = 0
        assertEquals(LegacyHostGeneration.Result.Refused(LegacyHostGeneration.Refusal.MUTATION_FAILED),
            f.custody.destroy { callbacks++ })
        assertEquals(0, callbacks)
        assertEquals(LegacyHostGeneration.State.INVALIDATED, f.generation.inspect().state)
        assertFalse(f.generation.inspect().clearingCompleted)
        assertFalse(f.generation.inspect().released)
    }

    @Test fun missingWeakHostRefRefusesActivationWithoutMutatingH() {
        val f = Fixture()
        val r = (f.custody.prepareResume(f.clear()) as LegacyActivityHostCustody.ResumePreparation.Prepared).invocation
        val field = LegacyActivityHostCustody::class.java.getDeclaredField("hostRef").apply { isAccessible = true }
        (field.get(f.custody) as WeakReference<*>).clear()
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Refused(LegacyHostGeneration.Refusal.HOST_UNAVAILABLE),
            f.custody.completeResume(r))
        assertEquals(LegacyHostGeneration.State.ATTACHED_INACTIVE, f.generation.inspect().state)
    }

    @Test fun cAndLStateRemainUntouchedByHostCustody() {
        val context = LegacyGuidanceProcessContext.isolatedForTest()
        val cBefore = context.ownership.inspect()
        val lBefore = context.lineageHolder.inspect()
        val a = Fixture(context)
        assertEquals(LegacyActivityHostCustody.ResumeCompletion.Activated, a.resume())
        a.custody.clearForStart(a.clear())
        a.custody.clearForPause(a.clear())
        a.custody.clearForStop(a.clear())
        a.custody.destroy(a.clear())
        assertEquals(cBefore, context.ownership.inspect())
        assertEquals(lBefore, context.lineageHolder.inspect())
        assertEquals(LegacyGuidanceOwnership.Phase.UNKNOWN_BASELINE, context.ownership.inspect().phase)
    }

    @Test fun surfaceHasWeakOriginalsAndNoDuplicatedAuthorityOrStoredCallback() {
        val type = LegacyActivityHostCustody::class.java
        assertTrue(Modifier.isFinal(type.modifiers))
        assertTrue(type.declaredConstructors.any { Modifier.isPrivate(it.modifiers) })
        val fields = type.declaredFields.filterNot { Modifier.isStatic(it.modifiers) || it.isSynthetic }
        assertEquals(1, fields.count { it.type == LegacyGuidanceProcessContext::class.java })
        assertEquals(1, fields.count { it.type == LegacyHostGeneration::class.java })
        assertEquals(2, fields.count { it.type == WeakReference::class.java })
        assertEquals(1, fields.count { it.type == LegacyActivityHostCustody.ResumeInvocation::class.java })
        assertTrue(fields.all { it.type in setOf(LegacyGuidanceProcessContext::class.java,
            LegacyHostGeneration::class.java, WeakReference::class.java,
            LegacyActivityHostCustody.ResumeInvocation::class.java, Any::class.java) })
        assertFalse(fields.any { it.type == LegacyHostGeneration.ProcessOwner::class.java ||
            Function::class.java.isAssignableFrom(it.type) || java.util.Collection::class.java.isAssignableFrom(it.type) ||
            java.util.Map::class.java.isAssignableFrom(it.type) })
        val methods = type.declaredMethods.filterNot { it.isSynthetic }.map { it.name.lowercase() }
        assertFalse(methods.any { it == "release" || it.contains("replace") || it.contains("setowner") ||
            it.contains("resolve") || it.contains("issueproductioncleanbaseline") ||
            it.contains("prepareownership") })
        val tokenFields = LegacyActivityHostCustody.ResumeInvocation::class.java.declaredFields
            .filterNot { Modifier.isStatic(it.modifiers) || it.isSynthetic }
        assertEquals(1, tokenFields.size)
        assertEquals(type, tokenFields.single().type)
        assertNotNull(type.getDeclaredField("resumeLock"))
    }
}
