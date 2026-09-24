package com.rainbowphone89.asra.action

import com.kakaomobility.knsdk.KNCarFuel
import com.kakaomobility.knsdk.KNCarType
import com.kakaomobility.knsdk.KNCarUsage
import com.kakaomobility.knsdk.KNRouteAvoidOption
import com.kakaomobility.knsdk.KNRoutePriority
import com.kakaomobility.knsdk.common.objects.KNPOIDestinationType
import com.kakaomobility.knsdk.common.objects.KNPOILinkFilterType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Modifier
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

internal class BOnlyRealBridgeFixture {
    private fun <T> value(x: T) = ActiveGuidanceRead.value(x)
    private fun <T> nil() = ActiveGuidanceRead.sdkNull<T>()
    private fun goal() = ActiveGuidancePoiObservation(
        value(100), value(200), value("goal"), value("G"),
        value(KNPOILinkFilterType.values().first().toString()),
        value(KNPOIDestinationType.values().first().toString()),
        ActiveGuidanceTargetExtensionState.SDK_NULL,
    )
    private fun configuration() = ActiveGuidanceConfigurationObservation(
        value(ActiveGuidanceRouteConfigurationProjection(
            value(KNCarType.values().first().toString()),
            value(KNCarFuel.values().first().toString()), value(true),
            value(KNCarUsage.values().first().toString()),
            value(180), value(170), value(450), value(1600),
            nil(), nil(), nil(), nil(), nil(), value(true), value(false), value(7),
            nil(), nil(), nil(),
        )),
        value(false), value(KNRoutePriority.values().first().toString()),
        value(KNRouteAvoidOption.KNRouteAvoidOption_None.value),
    )

    class Clock(var now: Long = 10, var epoch: String = "clock", var throws: Boolean = false,
        var onSample: (() -> Unit)? = null) {
        fun sample(): PlanningBoundaryClockSample {
            onSample?.invoke()
            if (throws) throw IllegalStateException("secret clock")
            return PlanningBoundaryClockSample(epoch, now)
        }
    }
    inner class Fixture(
        val clock: Clock = Clock(),
        beforeReservationCasForTest: (() -> Unit)? = null,
    ) {
        val state = if (beforeReservationCasForTest == null) {
            ActiveGuidanceObservationState("d115", liveClock = clock::sample)
        } else {
            ActiveGuidanceObservationState.withPreReservationCasHookForTest(
                "d115", clock::sample, beforeReservationCasForTest,
            )
        }
        val trip = Any()
        val route = Any()
        val destination = goal()
        val location = ActiveGuidanceLocationObservation(
            true, true, true, value(10.25), value(20.75), true,
        )
        init {
            val generation = state.beginLaunch(
                destination, emptyList(),
                ActiveGuidanceRequestedRouteOptions(
                    KNRoutePriority.values().first().toString(),
                    KNRouteAvoidOption.KNRouteAvoidOption_None.value,
                ),
            )
            assertTrue(state.bindPendingTrip(generation, trip))
            assertTrue(state.onGuidanceStarted(
                trip, value(destination), value(emptyList()), configuration(),
            ))
            state.onLocation(location)
        }
        fun read() = ActiveGuidanceSdkObservation(
            guidanceStateAvailable = true,
            tripPresent = true,
            tripReadState = ActiveGuidanceReadState.VALUE,
            tripLocalReference = trip,
            goal = value(destination),
            vias = value(emptyList()),
            passedVias = value(emptyList()),
            routePresent = true,
            routeLocalReference = route,
            rawRouteReferences = value(listOf(route)),
            routeKeyPresent = true,
            configuration = configuration(),
            remainDist = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.VALUE, 1234),
            remainTime = ActiveGuidanceRemainingObservation(ActiveGuidanceReadState.VALUE, 567),
        )
        fun profile(): Authority {
            val parent = state.issueLivePlanningInputLease(100, ::read)
            assertEquals("LIVE_INPUT_LEASE_ISSUED", parent.status)
            val profile = state.issueBFactoryMechanicsInput(parent.handle!!, parent.record!!, ::read)
            assertEquals("B_FACTORY_INPUT_ISSUED", profile.status)
            return Authority(this, parent, profile)
        }
    }
    inner class Authority(
        val fixture: Fixture,
        val parent: LivePlanningInputResult,
        val profile: BFactoryMechanicsInputResult,
    ) {
        fun start(
            executor: BOnlyFakeExecutor,
            profileSeam: (String) -> Unit = {},
            callbackSeam: (String) -> Unit = {},
        ) = fixture.state.startBOnlyFakeOperation(
            profile.handle!!, profile.record!!, parent.handle!!, parent.record!!,
            fixture::read, executor, profileSeam, callbackSeam,
        )
        fun drain(
            handle: BOnlyFakeOperationHandle,
            callbackSeam: (String) -> Unit = {},
        ) = fixture.state.drainBOnlyFakeOperation(
            handle, profile.handle!!, profile.record!!, parent.handle!!, parent.record!!,
            callbackSeam,
        )
    }
}
