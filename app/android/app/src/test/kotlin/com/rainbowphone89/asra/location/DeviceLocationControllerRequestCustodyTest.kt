package com.rainbowphone89.asra.location

import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[28])
class DeviceLocationControllerRequestCustodyTest {
    private fun get(x:Any,n:String)=x.javaClass.getDeclaredField(n).apply{isAccessible=true}.get(x)
    private class Fixture {
        val context=Mockito.mock(Context::class.java)
        val manager=Mockito.mock(LocationManager::class.java)
        val listeners=mutableListOf<LocationListener>()
        val fixes=mutableListOf<Pair<String,CanonicalLocation>>()
        val errors=mutableListOf<Pair<String,String>>()
        val removed=mutableListOf<LocationListener>()
        var enabled=true
        var cache:Location?=null
        var reenter:(()->Unit)?=null
        val controller:DeviceLocationController
        init {
            Mockito.`when`(context.getSystemService(LocationManager::class.java)).thenReturn(manager)
            Mockito.`when`(manager.isProviderEnabled(Mockito.anyString())).thenAnswer{enabled}
            Mockito.`when`(manager.getLastKnownLocation(Mockito.anyString())).thenAnswer{cache}
            Mockito.doAnswer{listeners.add(it.getArgument(3));null}.`when`(manager).requestLocationUpdates(Mockito.anyString(),Mockito.anyLong(),Mockito.anyFloat(),Mockito.any(LocationListener::class.java),Mockito.any(Looper::class.java))
            Mockito.doAnswer{removed.add(it.getArgument(0));val cb=reenter;reenter=null;cb?.invoke();null}.`when`(manager).removeUpdates(Mockito.any(LocationListener::class.java))
            controller=DeviceLocationController(context,{}, {})
        }
        fun request(label:String)=controller.requestCurrentLocation({fixes.add(label to it)},{errors.add(label to it)})
        fun fix(time:Long=System.currentTimeMillis())=Location(LocationManager.GPS_PROVIDER).apply{longitude=127.0;latitude=37.0;accuracy=3f;this.time=time}
    }
    @Test fun lateOldListenerErrorAndTimeoutCannotFinishNewRequest() {
        val f=Fixture();f.request("old");val old=f.listeners.first();val oldRequest=get(f.controller,"active")!!;val timeout=get(oldRequest,"timeout") as Runnable
        f.request("new");val current=f.listeners.last();assertNotSame(old,current)
        old.onLocationChanged(f.fix());f.enabled=false;old.onProviderDisabled(LocationManager.GPS_PROVIDER);timeout.run()
        assertTrue(f.fixes.isEmpty());assertTrue(f.errors.isEmpty());assertNotNull(get(f.controller,"active"))
        f.enabled=true;current.onLocationChanged(f.fix());assertEquals(listOf("new"),f.fixes.map{it.first});assertNull(get(f.controller,"active"))
    }
    @Test fun exactTimeoutPreservesTwoMinuteCachedFallbackAndFreshProviderResultWins() {
        val f=Fixture();f.cache=f.fix(System.currentTimeMillis()-60_000);f.request("cache")
        (get(get(f.controller,"active")!!,"timeout") as Runnable).run()
        assertEquals("android.location.gps.cached",f.fixes.single().second.source)
        f.request("live");f.listeners.last().onLocationChanged(f.fix())
        assertEquals("android.location.gps",f.fixes.last().second.source)
    }
    @Test fun staleCacheInvalidCoordinatesAndDisabledProviderKeepPriorPolicy() {
        val f=Fixture();f.cache=f.fix(System.currentTimeMillis()-121_000);f.request("expired")
        f.listeners.last().onLocationChanged(f.fix().apply{latitude=Double.NaN});assertTrue(f.fixes.isEmpty())
        (get(get(f.controller,"active")!!,"timeout") as Runnable).run();assertEquals("expired",f.errors.single().first)
        f.enabled=false;f.request("disabled");assertEquals("disabled",f.errors.last().first)
    }
    @Test fun removeUpdatesReentryCannotClearOrCompleteSuccessor() {
        val f=Fixture();f.request("old");val old=f.listeners.last();f.reenter={f.request("successor")}
        old.onLocationChanged(f.fix());assertTrue(f.fixes.isEmpty());assertNotNull(get(f.controller,"active"))
        f.listeners.last().onLocationChanged(f.fix());assertEquals("successor",f.fixes.single().first)
    }
    @Test fun oldCleanupCannotPublishEvenIfReentrantSuccessorAlreadyFinished() {
        val f=Fixture();f.request("old");val old=f.listeners.last()
        f.reenter={f.request("new");f.listeners.last().onLocationChanged(f.fix())}
        old.onLocationChanged(f.fix())
        assertEquals(listOf("new"),f.fixes.map{it.first});assertNull(get(f.controller,"active"))
    }
    @Test fun stopRevokesEveryQueuedCallbackAndRemovesOnlyExactListener() {
        val f=Fixture();f.request("stop");val r=get(f.controller,"active")!!;val listener=f.listeners.last()
        f.controller.stop();listener.onLocationChanged(f.fix());(get(r,"timeout") as Runnable).run()
        assertTrue(f.fixes.isEmpty());assertTrue(f.errors.isEmpty());assertTrue(f.removed.any{it===listener})
    }
}
