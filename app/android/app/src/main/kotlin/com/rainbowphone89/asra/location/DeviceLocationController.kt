package com.rainbowphone89.asra.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.util.Log

class DeviceLocationController(
    context: Context,
    private val onLocation: (CanonicalLocation) -> Unit,
    private val onError: (String) -> Unit,
) : LocationListener {
    private val manager = context.getSystemService(LocationManager::class.java)

    @SuppressLint("MissingPermission")
    fun requestCurrentLocation() {
        val provider = when {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> {
                onError("위치 서비스를 켜 주세요.")
                return
            }
        }
        Log.i(TAG, "Requesting one device-local location fix")
        manager.requestSingleUpdate(provider, this, null)
    }

    fun stop() {
        manager.removeUpdates(this)
    }

    override fun onLocationChanged(location: Location) {
        onLocation(
            CanonicalLocation(
                x = location.longitude,
                y = location.latitude,
                horizontalAccuracyMeters = if (location.hasAccuracy()) location.accuracy.toDouble() else null,
                source = "android.location." + (location.provider ?: "unknown"),
                resolvedAtEpochMillis = location.time,
            )
        )
        Log.i(TAG, "Device-local location fix received")
        stop()
    }

    @Deprecated("Deprecated in Android API")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

    override fun onProviderDisabled(provider: String) {
        onError("위치 제공자가 비활성화되었습니다.")
    }

    override fun onProviderEnabled(provider: String) = Unit

    companion object {
        private const val TAG = "ASRA.Location"
    }
}
