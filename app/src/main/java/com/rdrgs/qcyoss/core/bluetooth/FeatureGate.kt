package com.rdrgs.qcyoss.core.bluetooth

import com.rdrgs.qcyoss.core.models.QcyDeviceState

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
