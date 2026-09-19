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
) : LocationListener {
    private val manager = context.getSystemService(LocationManager::class.java)
    private val handler = Handler(Looper.getMainLooper())

    private var requestActive = false
    private var cachedCandidate: Location? = null

    private val timeoutRunnable = Runnable {
        if (!requestActive) return@Runnable

        val cached = cachedCandidate
        if (cached != null && isRecent(cached)) {
            Log.i(TAG, "Fresh provider fix timed out; using recent device-local cached location")
            deliver(cached, cachedResult = true)
        } else {
            cleanupRequest()
            cachedCandidate = null
            Log.w(TAG, "Location request timed out without a usable fix")
            onError("20초 안에 현재 위치를 찾지 못했습니다. 위치 정확도를 켠 뒤 다시 시도해 주세요.")
        }
    }

    @SuppressLint("MissingPermission")
    fun requestCurrentLocation() {
        stop()

        val enabledProviders = LIVE_PROVIDERS.filter { provider ->
            runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false)
        }

        if (enabledProviders.isEmpty()) {
            onError("위치 서비스를 켜 주세요.")
            return
        }

        val cacheProviders = (enabledProviders + LocationManager.PASSIVE_PROVIDER).distinct()
        cachedCandidate = cacheProviders
            .mapNotNull { provider ->
                runCatching { manager.getLastKnownLocation(provider) }
                    .onFailure { Log.d(TAG, "No cached location from $provider", it) }
                    .getOrNull()
            }
            .filter(::isValid)
            .maxByOrNull { it.time }

        requestActive = true
        var registeredProviders = 0

        enabledProviders.forEach { provider ->
            try {
                manager.requestLocationUpdates(
                    provider,
                    0L,
                    0f,
                    this,
                    Looper.getMainLooper(),
                )
                registeredProviders += 1
                Log.i(TAG, "Requested device-local location updates from $provider")
            } catch (error: SecurityException) {
                Log.w(TAG, "Location permission unavailable for $provider", error)
            } catch (error: IllegalArgumentException) {
                Log.w(TAG, "Location provider unavailable: $provider", error)
            }
        }

        if (registeredProviders == 0) {
            requestActive = false
            val cached = cachedCandidate
            if (cached != null && isRecent(cached)) {
                deliver(cached, cachedResult = true)
            } else {
                cachedCandidate = null
                onError("사용 가능한 위치 제공자를 시작하지 못했습니다.")
            }
            return
        }

        handler.postDelayed(timeoutRunnable, LOCATION_TIMEOUT_MS)
    }

    fun stop() {
        cleanupRequest()
        cachedCandidate = null
    }

    override fun onLocationChanged(location: Location) {
        if (!requestActive || !isValid(location)) return

        Log.i(TAG, "Fresh device-local location fix received from " + (location.provider ?: "unknown"))
        deliver(location, cachedResult = false)
    }

    @Deprecated("Deprecated in Android API")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

    override fun onProviderDisabled(provider: String) {
        if (!requestActive) return

        val anyEnabled = LIVE_PROVIDERS.any { candidate ->
            runCatching { manager.isProviderEnabled(candidate) }.getOrDefault(false)
        }

        if (!anyEnabled) {
            cleanupRequest()
            cachedCandidate = null
            onError("위치 서비스를 켜 주세요.")
        }
    }

    override fun onProviderEnabled(provider: String) = Unit

    private fun deliver(location: Location, cachedResult: Boolean) {
        cleanupRequest()
        cachedCandidate = null

        val provider = location.provider ?: "unknown"
        val source = if (cachedResult) {
            "android.location.$provider.cached"
        } else {
            "android.location.$provider"
        }

        onLocation(
            CanonicalLocation(
                x = location.longitude,
                y = location.latitude,
                horizontalAccuracyMeters = if (location.hasAccuracy()) location.accuracy.toDouble() else null,
                source = source,
                resolvedAtEpochMillis = location.time,
            )
        )
    }

    private fun cleanupRequest() {
        handler.removeCallbacks(timeoutRunnable)
        runCatching { manager.removeUpdates(this) }
        requestActive = false
    }

    private fun isValid(location: Location): Boolean =
        location.latitude.isFinite() &&
            location.longitude.isFinite() &&
            location.latitude in -90.0..90.0 &&
            location.longitude in -180.0..180.0

    private fun isRecent(location: Location): Boolean {
        val ageMs = System.currentTimeMillis() - location.time
        return ageMs >= 0L && ageMs <= MAX_CACHED_AGE_MS
    }

    companion object {
        private const val TAG = "ASRA.Location"
        private const val LOCATION_TIMEOUT_MS = 20_000L
        private const val MAX_CACHED_AGE_MS = 2 * 60_000L

        private val LIVE_PROVIDERS = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
        )
    }
}
