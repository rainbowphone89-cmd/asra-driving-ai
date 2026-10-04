package com.rainbowphone89.asra.action

import com.rainbowphone89.asra.location.CanonicalLocation

/** Local join bookkeeping, never a host/map/vendor lease. Android presentation checks remain mandatory. */
internal class CurrentLocationMapBootstrap {
    class Action internal constructor() {
        internal var denied = false
        internal var permissionPending = false
        internal var lineage: LegacySdkLineageHolder.Lineage? = null
        internal var location: CanonicalLocation? = null
        internal var mapPresented = false
        internal var cameraConsumed = false
    }
    data class Controls(val search: Boolean, val waypoint: Boolean, val options: Boolean, val guidance: Boolean = false)
    private var current: Action? = null
    @Synchronized fun begin(permissionPending: Boolean = false): Action {
        current?.denied = true
        return Action().also { it.permissionPending = permissionPending; current = it }
    }
    @Synchronized fun matches(action: Action): Boolean = current === action && !action.denied
    @Synchronized fun deny(action: Action) {
        if (current === action) action.denied = true
    }
    @Synchronized fun invalidate(preservePermission: Boolean = false) {
        val action = current ?: return
        if (preservePermission && action.permissionPending) return
        action.denied = true; current = null
    }
    @Synchronized fun permissionGranted(action: Action): Boolean {
        if (!matches(action) || !action.permissionPending) return false
        action.permissionPending = false; return true
    }
    @Synchronized fun settled(action: Action, outcome: LegacySdkInitCompletionNotifications.Outcome): Boolean {
        if (!matches(action)) return false
        if (outcome.kind != LegacySdkInitCompletionNotifications.Kind.SUCCESS || outcome.lineage == null) {
            action.denied = true; return false
        }
        if (action.lineage != null && action.lineage !== outcome.lineage) { action.denied = true; return false }
        action.lineage = outcome.lineage; return true
    }
    @Synchronized fun location(action: Action, location: CanonicalLocation): Boolean {
        if (!matches(action) || action.permissionPending || action.location != null) return false
        action.location = location; return true
    }
    @Synchronized fun presented(action: Action): Boolean {
        if (!matches(action) || action.permissionPending || action.lineage == null) return false
        action.mapPresented = true; return true
    }
    @Synchronized fun consumeCamera(action: Action, location: CanonicalLocation): Boolean {
        if (!matches(action) || !action.mapPresented || action.location !== location || action.cameraConsumed) return false
        action.cameraConsumed = true; return true
    }
    @Synchronized fun controls(action: Action, physicalCurrent: Boolean, locationFresh: Boolean,
        idle: Boolean, providerEligible: Boolean): Controls {
        val local = matches(action) && action.mapPresented && action.lineage != null && action.location != null &&
            !action.permissionPending && physicalCurrent && locationFresh && idle
        return Controls(local && providerEligible, local, local)
    }
}
