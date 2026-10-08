package com.rainbowphone89.asra

import android.app.Application
import android.util.Log
import com.kakaomobility.knsdk.KNSDK

class KNApplication : Application() {
    var navigationInstalled = false
        private set

    // The conversation launcher must never enter the navigation SDK.
    @Synchronized
    fun installForLegacyNavigation() {
        if (navigationInstalled) return
        KNSDK.install(this, "$filesDir/knsdk")
        navigationInstalled = true
        Log.i(TAG, "KNSDK installed")
    }

    override fun onTerminate() {
        if (navigationInstalled) KNSDK.handleWillTerminate()
        super.onTerminate()
    }

    companion object {
        private const val TAG = "ASRA.KNSDK"
    }
}
