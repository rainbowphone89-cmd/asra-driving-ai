package com.rainbowphone89.asra.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log

class DeviceLocationController(
    context: Context,
    private val onLocation: (CanonicalLocation) -> Unit,
    private val onError: (String) -> Unit,
) {
    private val manager = context.getSystemService(LocationManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private var active: Request? = null
    private var latest: Request? = null

    /** Each listener and timeout captures its immutable request, never a newest-request lookup. */
    private inner class Request(val location: (CanonicalLocation) -> Unit, val error: (String) -> Unit) {
        var cached: Location? = null
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (active !== this@Request || !isValid(location)) return
                deliver(this@Request, location, false)
            }
            @Deprecated("Deprecated in Android API")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            override fun onProviderDisabled(provider: String) {
                if (active !== this@Request) return
                val enabled = LIVE_PROVIDERS.any { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
                if (active !== this@Request) return
                if (!enabled) fail(this@Request, "위치 서비스를 켜 주세요.")
            }
            override fun onProviderEnabled(provider: String) = Unit
        }
        val timeout = Runnable {
            if (active !== this) return@Runnable
            val fix = cached
            if (fix != null && isRecent(fix)) deliver(this, fix, true)
            else fail(this, "20초 안에 현재 위치를 찾지 못했습니다. 위치 정확도를 켠 뒤 다시 시도해 주세요.")
        }
    }

    @SuppressLint("MissingPermission")
    fun requestCurrentLocation() = requestCurrentLocation(onLocation, onError)

    @SuppressLint("MissingPermission")
    fun requestCurrentLocation(location: (CanonicalLocation) -> Unit, error: (String) -> Unit) {
        val request = Request(location, error)
        val previous = active
        latest = request
        previous?.let { cleanup(it) }
        if (latest !== request) return
        active = request
        val enabled = LIVE_PROVIDERS.filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
        if (active !== request) return
        if (enabled.isEmpty()) { fail(request, "위치 서비스를 켜 주세요."); return }
        request.cached = (enabled + LocationManager.PASSIVE_PROVIDER).distinct().mapNotNull {
            runCatching { manager.getLastKnownLocation(it) }.getOrNull()
        }.filter(::isValid).maxByOrNull { it.time }
        if (active !== request) return
        var registered = 0
        for (provider in enabled) {
            if (active !== request) return
            try {
                manager.requestLocationUpdates(provider, 0L, 0f, request.listener, Looper.getMainLooper())
                registered++
            } catch (failure: SecurityException) { Log.w(TAG, "Location permission unavailable", failure) }
              catch (failure: IllegalArgumentException) { Log.w(TAG, "Location provider unavailable", failure) }
            if (active !== request) { cleanup(request); return }
        }
        if (registered == 0) {
            val fix = request.cached
            if (fix != null && isRecent(fix)) deliver(request, fix, true)
            else fail(request, "사용 가능한 위치 제공자를 시작하지 못했습니다.")
        } else handler.postDelayed(request.timeout, LOCATION_TIMEOUT_MS)
    }

    fun stop() { val request = active; latest = null; request?.let { cleanup(it) } }

    private fun fail(request: Request, message: String) {
        if (active !== request) return
        cleanup(request)
        // removeUpdates may reenter and publish a successor; never finish that successor.
        if (latest === request && active == null) request.error(message)
    }
    private fun deliver(request: Request, location: Location, cached: Boolean) {
        if (active !== request) return
        val provider = location.provider ?: "unknown"
        val result = CanonicalLocation(x = location.longitude, y = location.latitude,
            horizontalAccuracyMeters = if (location.hasAccuracy()) location.accuracy.toDouble() else null,
            source = "android.location.$provider" + if (cached) ".cached" else "",
            resolvedAtEpochMillis = location.time)
        cleanup(request)
        if (latest === request && active == null) request.location(result)
    }
    private fun cleanup(request: Request) {
        if (active === request) active = null
        request.cached = null
        handler.removeCallbacks(request.timeout)
        runCatching { manager.removeUpdates(request.listener) }
    }
    private fun isValid(location: Location): Boolean = location.latitude.isFinite() && location.longitude.isFinite() &&
        location.latitude in -90.0..90.0 && location.longitude in -180.0..180.0
    private fun isRecent(location: Location): Boolean {
        val age = System.currentTimeMillis() - location.time
        return age >= 0 && age <= MAX_CACHED_AGE_MS
    }
    companion object {
        private const val TAG = "ASRA.Location"
        private const val LOCATION_TIMEOUT_MS = 20_000L
        private const val MAX_CACHED_AGE_MS = 2 * 60_000L
        private val LIVE_PROVIDERS = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
    }
}
