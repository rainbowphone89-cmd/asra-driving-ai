package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.location.CanonicalLocation
import org.junit.Assert.*
import org.junit.Test

class CurrentLocationMapBootstrapTest {
    private fun success(): LegacySdkInitCompletionNotifications.Outcome {
        val h = LegacySdkLineageHolder(); val r = requireNotNull(h.admitInit()); val l = requireNotNull(h.completeSuccess(r))
        return LegacySdkInitCompletionNotifications.Outcome(r,l,LegacySdkInitCompletionNotifications.Kind.SUCCESS)
    }
    private fun location() = CanonicalLocation(x=127.0,y=37.0,horizontalAccuracyMeters=2.0,source="fake",resolvedAtEpochMillis=System.currentTimeMillis())
    @Test fun bothMapLocationOrdersRecenterOnceAndNeverGraftOldLocation() {
        for (mapFirst in listOf(false,true)) {
            val join=CurrentLocationMapBootstrap(); val a=join.begin(); val fix=location()
            assertTrue(join.settled(a,success()))
            if (mapFirst) { assertTrue(join.presented(a)); assertFalse(join.consumeCamera(a,fix)); assertTrue(join.location(a,fix)) }
            else { assertTrue(join.location(a,fix)); assertFalse(join.consumeCamera(a,fix)); assertTrue(join.presented(a)) }
            assertTrue(join.consumeCamera(a,fix)); assertFalse(join.consumeCamera(a,fix)); assertFalse(join.consumeCamera(a,location()))
        }
    }
    @Test fun supersessionAndLossAreAbsorbingWhileOnlyPendingPermissionCanSurvivePause() {
        val j=CurrentLocationMapBootstrap();val old=j.begin();val latest=j.begin()
        assertFalse(j.location(old,location()));assertFalse(j.settled(old,success()));assertTrue(j.matches(latest))
        j.invalidate(true);assertFalse(j.matches(latest))
        val permission=j.begin(true);j.invalidate(true);assertTrue(j.matches(permission));assertFalse(j.presented(permission))
        assertTrue(j.permissionGranted(permission));j.invalidate(true);assertFalse(j.matches(permission));assertFalse(j.permissionGranted(permission))
    }
    @Test fun perControlPolicyRequiresDistinctProviderAndLocalDraftPrerequisites() {
        val j=CurrentLocationMapBootstrap();val a=j.begin();j.settled(a,success());j.presented(a)
        assertEquals(CurrentLocationMapBootstrap.Controls(false,false,false),j.controls(a,true,true,true,true))
        j.location(a,location())
        assertEquals(CurrentLocationMapBootstrap.Controls(false,true,true),j.controls(a,true,true,true,false))
        assertEquals(CurrentLocationMapBootstrap.Controls(true,true,true),j.controls(a,true,true,true,true))
        for (gates in listOf(listOf(false,true,true),listOf(true,false,true),listOf(true,true,false)))
            assertEquals(CurrentLocationMapBootstrap.Controls(false,false,false),j.controls(a,gates[0],gates[1],gates[2],true))
    }
    @Test fun deniedOrContradictoryOutcomeCannotBeResurrected() {
        val j=CurrentLocationMapBootstrap();val a=j.begin();val good=success();j.settled(a,good);j.presented(a);j.location(a,location())
        assertFalse(j.settled(a,good.copy(kind=LegacySdkInitCompletionNotifications.Kind.DENIED)))
        assertFalse(j.settled(a,good));assertFalse(j.consumeCamera(a,requireNotNull(a.location)));assertFalse(j.controls(a,true,true,true,true).options)
    }
}
