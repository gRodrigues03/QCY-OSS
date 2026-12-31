package com.aegissoft.qcybutmod.core.bluetooth

import com.aegissoft.qcybutmod.core.models.QcyDeviceState

/** Centralizes the connection check for hardware actions. */
object FeatureGate {

    sealed interface GateResult {
        data object Allowed : GateResult
        data class Blocked(val feature: String) : GateResult
    }

    fun requireConnected(state: QcyDeviceState, feature: String): GateResult =
        if (state.isConnected) {
            GateResult.Allowed
        } else {
            GateResult.Blocked(feature)
        }
}
