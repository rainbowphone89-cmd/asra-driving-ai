package com.rainbowphone89.asra

import android.app.Application
import android.util.Log
import com.kakaomobility.knsdk.KNSDK

class KNApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        KNSDK.install(this, "$filesDir/knsdk")
        Log.i(TAG, "KNSDK installed")
    }

    override fun onTerminate() {
        KNSDK.handleWillTerminate()
        super.onTerminate()
    }

    companion object {
        private const val TAG = "ASRA.KNSDK"
    }
}
