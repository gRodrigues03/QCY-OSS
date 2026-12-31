package com.aegissoft.qcybutmod.core.audio

import android.content.Context
import com.aegissoft.qcybutmod.R

object VoiceMessages {
    fun featureChanged(context: Context, featureName: String, enabled: Boolean): String =
        context.getString(if (enabled) R.string.voice_feature_on else R.string.voice_feature_off, featureName)

    fun connection(context: Context, modelName: String, batteryPercent: Int): String =
        if (batteryPercent in 1..100) {
            context.getString(R.string.voice_connected_battery, modelName, batteryPercent)
        } else {
            context.getString(R.string.voice_connected, modelName)
        }

    fun disconnection(context: Context, modelName: String): String =
        context.getString(R.string.voice_disconnected, modelName)

    fun battery(context: Context, left: Int, right: Int, caseLevel: Int): String {
        val parts = buildList {
            if (left in 0..100) add(context.getString(R.string.voice_battery_left, left))
            if (right in 0..100) add(context.getString(R.string.voice_battery_right, right))
            if (caseLevel in 0..100) add(context.getString(R.string.voice_battery_case, caseLevel))
        }
        return if (parts.isEmpty()) {
            context.getString(R.string.voice_battery_unavailable)
        } else {
            context.getString(R.string.voice_battery_status, parts.joinToString(", "))
        }
    }

    fun keyAction(context: Context, earbud: String, gestureType: String, actionName: String): String =
        context.getString(R.string.voice_key_action, earbud.trim(), gestureType.trim(), actionName.trim())
}
