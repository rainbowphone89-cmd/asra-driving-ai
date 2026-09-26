package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.action.LegacySdkLineageHolder as Holder
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread

class LegacySdkLineageHolderTest {
    @Test fun freshProcessHasNoLineageOrRequest() {
        val holder = Holder()
        assertNull(holder.currentLineage())
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, false), holder.inspect())
    }

    @Test fun exactSuccessPublishesOneCurrentIdentity() {
        val holder = Holder()
        val request = holder.admitInit()!!
        assertNull(holder.currentLineage())
        assertEquals(Holder.RequestPhase.PENDING, holder.inspect().requestPhase)
        val lineage = holder.completeSuccess(request)!!
        assertSame(lineage, holder.currentLineage())
        assertTrue(holder.matchesCurrent(lineage))
        assertEquals(Holder.Diagnostic(Holder.RequestPhase.NONE, true), holder.inspect())
    }

    @Test fun pendingAdmissionRefusesOverlapWithoutChangingFirstRequest() {
        val holder = Holder()
        val first = holder.admitInit()!!
        assertNull(holder.admitInit())
        assertNull(holder.currentLineage())
        assertEquals(Holder.RequestPhase.PENDING, holder.inspect().requestPhase)
        assertNotNull(holder.completeSuccess(first))
    }

    @Test fun foreignRequestCannotCompleteOrPoisonAnotherHolder() {
        val a = Holder()
        val b = Holder()
        val ar = a.admitInit()!!
        val br = b.admitInit()!!
        assertNull(b.completeSuccess(ar))
        assertFalse(b.completeFailure(ar))
        assertFalse(b.markUncertain(ar))
        assertNull(a.completeSuccess(br))
        assertFalse(a.completeFailure(br))
        assertFalse(a.markUncertain(br))
        assertEquals(Holder.RequestPhase.PENDING, a.inspect().requestPhase)
        assertEquals(Holder.RequestPhase.PENDING, b.inspect().requestPhase)
        assertNull(a.currentLineage())
        assertNull(b.currentLineage())
        assertNotNull(a.completeSuccess(ar))
        assertNotNull(b.completeSuccess(br))
    }

    @Test fun duplicateSuccessCannotReplaceOrRemovePublishedLineage() {
        val holder = Holder()
        val request = holder.admitInit()!!
        val published = holder.completeSuccess(request)!!
        assertNull(holder.completeSuccess(request))
        assertFalse(holder.completeFailure(request))
        assertFalse(holder.markUncertain(request))
        assertSame(published, holder.currentLineage())
        assertTrue(holder.matchesCurrent(published))
    }

    @Test fun definitiveFailurePermitsOnlyNewRequestAndNeverPublishesLineage() {
        val holder = Holder()
        val request = holder.admitInit()!!
        assertTrue(holder.completeFailure(request))
        assertNull(holder.currentLineage())
        assertEquals(Holder.RequestPhase.NONE, holder.inspect().requestPhase)
        assertNull(holder.completeSuccess(request))
        assertFalse(holder.completeFailure(request))
        assertFalse(holder.markUncertain(request))
        val next = holder.admitInit()!!
        assertNotSame(request, next)
        assertNotNull(holder.completeSuccess(next))
    }

    @Test fun uncertaintyIsAbsorbingAndBlocksAdmission() {
        val holder = Holder()
        val request = holder.admitInit()!!
        assertTrue(holder.markUncertain(request))
        repeat(8) {
            assertNull(holder.admitInit())
            assertNull(holder.completeSuccess(request))
            assertFalse(holder.completeFailure(request))
            assertFalse(holder.markUncertain(request))
            assertNull(holder.currentLineage())
            assertEquals(Holder.Diagnostic(Holder.RequestPhase.UNCERTAIN, false), holder.inspect())
        }
    }

    @Test fun reinitAdmissionInvalidatesOldLineageBeforeCompletion() {
        val holder = Holder()
        val old = holder.completeSuccess(holder.admitInit()!!)!!
        assertTrue(holder.matchesCurrent(old))
        val second = holder.admitInit()!!
        assertNull(holder.currentLineage())
        assertFalse(holder.matchesCurrent(old))
        assertEquals(Holder.RequestPhase.PENDING, holder.inspect().requestPhase)
        val fresh = holder.completeSuccess(second)!!
        assertNotSame(old, fresh)
        assertFalse(holder.matchesCurrent(old))
        assertTrue(holder.matchesCurrent(fresh))
    }

    @Test fun staleRequestCannotDamageNewPendingRequest() {
        val holder = Holder()
        val first = holder.admitInit()!!
        holder.completeSuccess(first)!!
        val second = holder.admitInit()!!
        assertNull(holder.completeSuccess(first))
        assertFalse(holder.completeFailure(first))
        assertFalse(holder.markUncertain(first))
        assertNull(holder.currentLineage())
        assertEquals(Holder.RequestPhase.PENDING, holder.inspect().requestPhase)
        assertNotNull(holder.completeSuccess(second))
    }

    @Test fun oldLineageNeverRevivesAcrossFailedAndSuccessfulReinitializations() {
        val holder = Holder()
        val first = holder.completeSuccess(holder.admitInit()!!)!!
        val secondRequest = holder.admitInit()!!
        assertFalse(holder.matchesCurrent(first))
        assertTrue(holder.completeFailure(secondRequest))
        assertNull(holder.currentLineage())
        assertFalse(holder.matchesCurrent(first))
        val third = holder.completeSuccess(holder.admitInit()!!)!!
        assertNotSame(first, third)
        assertFalse(holder.matchesCurrent(first))
        assertTrue(holder.matchesCurrent(third))
    }

    @Test fun heldSnapshotMustBeRecheckedAfterAdmission() {
        val holder = Holder()
        val snapshot = holder.completeSuccess(holder.admitInit()!!)!!
        assertSame(snapshot, holder.currentLineage())
        holder.admitInit()!!
        assertNotNull(snapshot)
        assertFalse(holder.matchesCurrent(snapshot))
    }

    @Test fun lineageFromAnotherProcessRealmIsForeign() {
        val a = Holder()
        val b = Holder()
        val al = a.completeSuccess(a.admitInit()!!)!!
        val bl = b.completeSuccess(b.admitInit()!!)!!
        assertFalse(a.matchesCurrent(bl))
        assertFalse(b.matchesCurrent(al))
        assertTrue(a.matchesCurrent(al))
        assertTrue(b.matchesCurrent(bl))
    }

    @Test fun exactSuccessRequiresNoHostOrAppReference() {
        val holder = Holder()
        val request = holder.admitInit()!!
        val lineage = holder.completeSuccess(request)!!
        assertTrue(holder.matchesCurrent(lineage))
        assertEquals(Holder.RequestPhase.NONE, holder.inspect().requestPhase)
    }

    @Test fun tokenConstructionAndAuthorityHaveNoScalarPath() {
        for (type in arrayOf(Holder.InitRequest::class.java, Holder.Lineage::class.java)) {
            assertTrue(type.declaredConstructors.filterNot { it.isSynthetic }.all { java.lang.reflect.Modifier.isPrivate(it.modifiers) })
            assertFalse(type.declaredFields.any {
                it.type == java.lang.Long.TYPE || it.type == String::class.java ||
                    java.util.UUID::class.java.isAssignableFrom(it.type)
            })
        }
        val holder = Holder()
        val first = holder.completeSuccess(holder.admitInit()!!)!!
        assertFalse(Holder().matchesCurrent(first))
    }

    @Test fun holderHasOnlyConstantSizeLocalStateAndNoExternalDependency() {
        val forbidden = arrayOf("android.", "com.kakaomobility.", "LegacyGuidanceOwnership",
            "LegacyGuidanceDelegateEpoch", "LegacyHostGeneration", "ActiveGuidanceObservation",
            "MainActivity", "KNApplication")
        val types = arrayOf(Holder::class.java, Holder.InitRequest::class.java,
            Holder.Lineage::class.java, Holder.Diagnostic::class.java)
        for (type in types) {
            for (field in type.declaredFields) {
                val name = field.type.name
                assertTrue(name, forbidden.none { name.contains(it) })
                assertFalse(name, java.util.Collection::class.java.isAssignableFrom(field.type))
                assertFalse(name, java.util.Map::class.java.isAssignableFrom(field.type))
                assertFalse(name, java.util.Queue::class.java.isAssignableFrom(field.type))
                assertFalse(name, Throwable::class.java.isAssignableFrom(field.type))
                assertFalse(name, Function::class.java.isAssignableFrom(field.type))
            }
        }
        assertFalse(Holder::class.java.declaredMethods.any { method ->
            method.parameterTypes.any { Function::class.java.isAssignableFrom(it) }
        })
    }

    @Test fun simultaneousAdmissionHasOneWinner() {
        val holder = Holder()
        val ready = CountDownLatch(2)
        val go = CountDownLatch(1)
        val results = Array(2) { AtomicReference<Holder.InitRequest?>() }
        val workers = (0..1).map { index ->
            thread {
                ready.countDown()
                if (go.await(5, TimeUnit.SECONDS)) results[index].set(holder.admitInit())
            }
        }
        try {
            assertTrue(ready.await(5, TimeUnit.SECONDS))
        } finally {
            go.countDown()
            workers.forEach { it.join(5000) }
        }
        assertTrue(workers.none { it.isAlive })
        val winners = results.mapNotNull { it.get() }
        assertEquals(1, winners.size)
        assertEquals(Holder.RequestPhase.PENDING, holder.inspect().requestPhase)
        assertNull(holder.currentLineage())
        assertNotNull(holder.completeSuccess(winners.single()))
    }
}
