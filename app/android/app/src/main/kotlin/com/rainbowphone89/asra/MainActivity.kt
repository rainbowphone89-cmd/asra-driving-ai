package com.rainbowphone89.asra

import android.Manifest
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
import androidx.appcompat.app.AppCompatActivity
import com.kakaomobility.knsdk.KNLanguageType
import com.kakaomobility.knsdk.KNSDK
import com.kakaomobility.knsdk.ui.view.KNNaviView
import com.rainbowphone89.asra.location.CanonicalLocation
import com.rainbowphone89.asra.location.DeviceLocationController
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : AppCompatActivity() {
    private lateinit var canvasHost: FrameLayout
    private lateinit var statusView: TextView
    private lateinit var locationView: TextView
    private lateinit var locationController: DeviceLocationController

    private var sdkInitialized = false
    private var naviView: KNNaviView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i(TAG, "Application created")
        locationController = DeviceLocationController(
            context = this,
            onLocation = ::showLocation,
            onError = ::showError,
        )
        setContentView(createDrivingShell())
        if (hasFineLocationPermission()) {
            initializeKakaoNavigationSdk()
        } else {
            statusView.text = "KAKAO SDK · 정확한 위치 권한 필요"
            showCanvasPlaceholder("KAKAO SDK\n위치 권한 대기")
        }
    }

    override fun onStart() {
        super.onStart()
        if (sdkInitialized) {
            KNSDK.handleWillEnterForeground()
        }
        Log.i(TAG, "Application started")
    }

    override fun onResume() {
        super.onResume()
        if (sdkInitialized) {
            KNSDK.handleDidBecomeActive()
            naviView?.let { view ->
                runCatching { view.mapComponent.mapView.onResume() }
            }
        }
    }

    override fun onPause() {
        naviView?.let { view ->
            runCatching { view.mapComponent.mapView.onPause() }
        }
        if (sdkInitialized) {
            KNSDK.handleWillResignActive()
        }
        super.onPause()
    }

    override fun onStop() {
        locationController.stop()
        if (sdkInitialized) {
            KNSDK.handleDidEnterBackground()
        }
        Log.i(TAG, "Application stopped")
        super.onStop()
    }

    private fun createDrivingShell(): View {
        val root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(8, 11, 15)) }

        canvasHost = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(8, 11, 15))
        }
        root.addView(canvasHost, FrameLayout.LayoutParams(-1, -1))
        showCanvasPlaceholder("KAKAO SDK 초기화 준비")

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
            text = "FOUNDATION · KAKAO SDK 초기화 준비"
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

    private fun initializeKakaoNavigationSdk() {
        if (sdkInitialized) return

        if (!hasFineLocationPermission()) {
            statusView.text = "KAKAO SDK · 정확한 위치 권한 필요"
            showCanvasPlaceholder("KAKAO SDK\n위치 권한 대기")
            return
        }

        val appKey = BuildConfig.KAKAO_NATIVE_APP_KEY.trim()
        if (appKey.isEmpty()) {
            statusView.text = "KAKAO SDK · 네이티브 앱 키 설정 필요"
            showCanvasPlaceholder("KAKAO SDK\n네이티브 앱 키 설정 필요")
            return
        }

        statusView.text = "KAKAO SDK 인증 중"
        showCanvasPlaceholder("KAKAO SDK\n인증 중")

        KNSDK.initializeWithAppKey(
            aAppKey = appKey,
            aClientVersion = BuildConfig.VERSION_NAME,
            aCsId = null,
            aAppUserId = BuildConfig.KAKAO_USER_KEY,
            aLangType = KNLanguageType.KNLanguageType_KOREAN,
            aCompletion = { error ->
            runOnUiThread {
                if (error != null) {
                    val code = error.code.toString()
                    val message = error.msg ?: error.toString()
                    Log.w(TAG, "KNSDK initialization failed code=$code message=$message")
                    statusView.text = "KAKAO SDK 인증 실패 · $code"
                    locationView.text = if (code == "C302") {
                        "C302 · 위치 권한 상태를 확인한 뒤 다시 시도해 주세요.\n$message"
                    } else {
                        "오류: $message"
                    }
                    showCanvasPlaceholder("KAKAO SDK\n인증 실패\n$code")
                } else {
                    sdkInitialized = true
                    attachNavigationViewSafely()
                }
            }
        })
    }

    private fun attachNavigationViewSafely() {
        try {
            val view = KNNaviView(this).apply {
                useDarkMode = true
            }
            naviView = view
            canvasHost.removeAllViews()
            canvasHost.addView(view, FrameLayout.LayoutParams(-1, -1))
            runCatching { view.mapComponent.mapView.onResume() }
            statusView.text = "KAKAO 지도 준비됨 · 길안내 미시작"
            Log.i(TAG, "KNSDK initialized and KNNaviView attached")
        } catch (error: Throwable) {
            val type = error::class.java.simpleName
            val message = error.message ?: "메시지 없음"
            Log.e(TAG, "KNNaviView attach failed: $type: $message", error)
            statusView.text = "KAKAO 지도 생성 실패 · $type"
            locationView.text = message
            showCanvasPlaceholder("KAKAO 지도 생성 실패\n$type")
        }
    }

    private fun showCanvasPlaceholder(message: String) {
        val placeholder = TextView(this).apply {
            text = message
            setTextColor(Color.rgb(130, 145, 156))
            textSize = 18f
            gravity = Gravity.CENTER
        }
        canvasHost.removeAllViews()
        canvasHost.addView(placeholder, FrameLayout.LayoutParams(-1, -1))
    }

    private fun ensurePermissionAndLocate() {
        if (hasFineLocationPermission()) {
            if (!sdkInitialized) {
                initializeKakaoNavigationSdk()
            }
            statusView.text = if (sdkInitialized) {
                "KAKAO 지도 준비됨 · 현재 위치 탐색 중"
            } else {
                "현재 위치 탐색 중 · GPS/Wi-Fi"
            }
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

    private fun hasFineLocationPermission(): Boolean =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (hasFineLocationPermission()) {
                statusView.text = "KAKAO SDK 인증 중 · 위치 권한 승인됨"
                initializeKakaoNavigationSdk()
                locationController.requestCurrentLocation()
            } else {
                showError("카카오 내비 지도 사용에는 정확한 위치 권한이 필요합니다.")
            }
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
        statusView.text = if (sdkInitialized) {
            "KAKAO 지도 준비됨 · DEVICE-LOCAL LOCATION 준비됨"
        } else {
            "DEVICE-LOCAL LOCATION 준비됨"
        }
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
