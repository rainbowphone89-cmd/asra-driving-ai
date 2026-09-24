package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test

class BOnlySdkReadinessTest {
    @Test fun exactCompletionAttemptAndForegroundOnly() {
        val owner = ActiveGuidanceObservationState()
        val other = ActiveGuidanceObservationState()
        val process = BOnlySdkReadiness.TestController.isolated()
        assertNull(process.attach(owner)) // install-only
        val old = process.beginInitialization(owner)
        val next = process.beginInitialization(owner)
        assertFalse(process.completed(old, true))
        assertNull(process.attach(owner))
        assertFalse(process.completed(next, false))
        assertNull(process.attach(owner))
        val retry = process.beginInitialization(owner)
        assertTrue(process.completed(retry, true))
        assertNull(process.attach(other))
        val cap = process.attach(owner)!!
        assertTrue(cap.isCurrent(owner))
        assertFalse(cap.isCurrent(other))
        process.loseForeground()
        assertFalse(cap.isCurrent(owner))
        val fresh = process.attach(owner)!!
        assertTrue(fresh.isCurrent(owner))
        assertFalse(cap.isCurrent(owner))
        process.reinitialized()
        assertFalse(fresh.isCurrent(owner))
        assertNull(process.attach(owner))
        val newAttempt = process.beginInitialization(owner)
        assertTrue(process.completed(newAttempt, true))
        val newCap = process.attach(owner)!!
        process.restart()
        assertFalse(newCap.isCurrent(owner))
        assertNull(process.attach(owner))
        assertFalse(process.completed(newAttempt, true))
        assertNull(BOnlySdkReadiness.TestController.isolated().attach(owner))
    }
}
