package com.rainbowphone89.asra

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.rainbowphone89.asra.location.CanonicalLocation
import com.rainbowphone89.asra.location.DeviceLocationController
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : Activity() {
    private lateinit var statusView: TextView
    private lateinit var locationView: TextView
    private lateinit var locationController: DeviceLocationController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i(TAG, "Application created")
        locationController = DeviceLocationController(
            context = this,
            onLocation = ::showLocation,
            onError = ::showError,
        )
        setContentView(createDrivingShell())
    }

    override fun onStart() {
        super.onStart()
        Log.i(TAG, "Application started")
    }

    override fun onStop() {
        locationController.stop()
        Log.i(TAG, "Application stopped")
        super.onStop()
    }

    private fun createDrivingShell(): View {
        val root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(8, 11, 15)) }

        val canvas = TextView(this).apply {
            text = "NAVIGATION CANVAS\nSDK 연결 대기"
            setTextColor(Color.rgb(130, 145, 156))
            textSize = 18f
            gravity = Gravity.CENTER
        }
        root.addView(canvas, FrameLayout.LayoutParams(-1, -1))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(16), dp(20), dp(18))
            setBackgroundColor(Color.argb(232, 17, 24, 31))
        }
        val title = TextView(this).apply {
            text = "ASRA"
            setTextColor(Color.WHITE)
            textSize = 24f
        }
        statusView = TextView(this).apply {
            text = "FOUNDATION · 지도 SDK 미연결"
            setTextColor(Color.rgb(85, 214, 190))
            textSize = 13f
        }
        locationView = TextView(this).apply {
            text = "현재 위치: 확인 전"
            setTextColor(Color.LTGRAY)
            textSize = 14f
            setPadding(0, dp(8), 0, dp(8))
        }
        val locate = Button(this).apply {
            text = "현재 위치 확인"
            setOnClickListener { ensurePermissionAndLocate() }
        }
        panel.addView(title)
        panel.addView(statusView)
        panel.addView(locationView)
        panel.addView(locate)

        root.addView(panel, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
        return root
    }

    private fun ensurePermissionAndLocate() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) {
            statusView.text = "현재 위치 탐색 중 · GPS/Wi-Fi"
            locationController.requestCurrentLocation()
        } else {
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
                LOCATION_PERMISSION_REQUEST,
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.any { it == PackageManager.PERMISSION_GRANTED }) {
            statusView.text = "현재 위치 탐색 중 · GPS/Wi-Fi"
            locationController.requestCurrentLocation()
        } else if (requestCode == LOCATION_PERMISSION_REQUEST) {
            showError(getString(R.string.location_permission_rationale))
        }
    }

    private fun showLocation(location: CanonicalLocation) {
        val resolved = Instant.ofEpochMilli(location.resolvedAtEpochMillis)
            .atZone(ZoneId.systemDefault())
            .format(TIME_FORMAT)
        locationView.text = "WGS84 · 경도 %.6f · 위도 %.6f\n정확도 %s · %s".format(
            location.x,
            location.y,
            location.horizontalAccuracyMeters?.let { "±%.0f m".format(it) } ?: "미상",
            resolved,
        )
        statusView.text = "DEVICE-LOCAL LOCATION 준비됨"
    }

    private fun showError(message: String) {
        statusView.text = "위치 확인 필요"
        locationView.text = message
        Log.w(TAG, "Location request did not complete")
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val TAG = "ASRA.Lifecycle"
        private const val LOCATION_PERMISSION_REQUEST = 1001
        private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss")
    }
}
