package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.KNBaseSDK
import com.kakaomobility.knsdk.guidance.knguidance.KNDriveGuidance
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements

/** Test-only control of the pinned SDK's inherited instance getter. */
@Implements(value = KNBaseSDK::class, isInAndroidSdk = false, callThroughByDefault = false)
class ShadowAcceptedKNBaseSDK {
    @Implementation protected fun __constructor__() { }

    @Implementation protected fun sharedGuidance(): KNDriveGuidance? {
        readCount++
        return action?.invoke()
    }

    companion object {
        var readCount = 0
        var action: (() -> KNDriveGuidance?)? = null

        fun reset() {
            readCount = 0
            action = null
        }
    }
}
