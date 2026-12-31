package com.aegissoft.qcybutmod.core.models

import com.aegissoft.qcybutmod.R
data class QcyBatteryInfo(
    val leftLevel: Int = -1,
    val isLeftCharging: Boolean = false,
    val rightLevel: Int = -1,
    val isRightCharging: Boolean = false,
    val caseLevel: Int = -1,
    val isCaseCharging: Boolean = false,
    val systemLevel: Int = -1
) {
    val hasValidBattery: Boolean
        get() = leftLevel in 0..100 || rightLevel in 0..100 || caseLevel in 0..100 || systemLevel in 0..100
}

enum class AncMode(val id: Int, val titleRes: Int) {
    OFF(0, R.string.anc_mode_off),
    ANC(1, R.string.anc_mode_anc),
    TRANSPARENCY(2, R.string.anc_mode_transparency)
}

enum class AncSubScene(val id: Int, val titleRes: Int) {
    ADAPTIVE(5, R.string.scene_adaptive),
    INDOOR(1, R.string.scene_indoor),
    COMMUTE(2, R.string.scene_commute),
    NOISY(3, R.string.scene_noisy),
    ANTI_WIND(4, R.string.scene_anti_wind)
}

data class QcyDeviceState(
    val vendorId: Int = 19786, // Default QCY MeloBuds Pro
    val modelName: String = "QCY MeloBuds Pro",
    val bleAddress: String = "",
    val classicMac: String = "",
    val isConnected: Boolean = false,
    val battery: QcyBatteryInfo = QcyBatteryInfo(),
    val ancMode: AncMode = AncMode.ANC,
    val ancSubScene: AncSubScene = AncSubScene.ADAPTIVE,
    val ancLevel: Int = 3, // 1 to 5
    val transparencyLevel: Int = 3, // 1 to 6
    val isAiAdaptiveAncOn: Boolean = false,
    val isGameModeOn: Boolean = false,
    val isLdacOn: Boolean = true,
    val isInEarDetectionOn: Boolean = true,
    val isSleepModeOn: Boolean = false,
    val isMultipointOn: Boolean = true,
    val channelBalance: Int = 10, // 0 (Left) to 20 (Right), 10 = Centered
    val promptVolume: Int = 8, // 0 to 15
    val firmwareVersion: String = "",
    val lastAutoConnectAttempt: Long? = null,
    val lastAutoConnectResult: String? = null,
    val lastKnownLat: Double? = null,
    val lastKnownLon: Double? = null,
    val rssi: Int = -100,
    val isConnecting: Boolean = false,
    val connectingAddress: String = "",
    val pairedPhones: List<com.aegissoft.qcybutmod.core.bluetooth.QcyProtocol.ConnectedPhone> = emptyList(),
    val keyMappings: Map<Int, Int> = emptyMap(),
    val eqPresetId: String = "flat",
    val eqGains: List<Float> = List(10) { 0f },
    // Manuel model seçimi değişince UI yetenek önbelleklerini tazelemek için (StateFlow eşitlik atlamasın diye)
    val modelUiVersion: Int = 0
)

data class TouchGestureAction(
    val keyId: Int,
    val functionId: Int,
    val name: String
)

object GestureFunctions {
    const val NONE = 0
    const val PLAY_PAUSE = 1
    const val PREV_TRACK = 2
    const val NEXT_TRACK = 3
    const val VOICE_ASSISTANT = 4
    const val VOLUME_UP = 5
    const val VOLUME_DOWN = 6
    const val GAME_MODE = 7
    const val ANSWER_CALL = 8
    const val REJECT_CALL = 9
    const val ANC_TOGGLE = 11 // Official melobuds_pro_19786_panel.json cmd="11" (0x0B) for ANC mode

    val functionList = mapOf(
        NONE to R.string.gesture_no_action,
        PLAY_PAUSE to R.string.gesture_play_pause,
        NEXT_TRACK to R.string.gesture_next_track,
        PREV_TRACK to R.string.gesture_previous_track,
        VOLUME_UP to R.string.gesture_volume_up,
        VOLUME_DOWN to R.string.gesture_volume_down,
        ANC_TOGGLE to R.string.gesture_toggle_anc,
        GAME_MODE to R.string.feature_game_mode,
        VOICE_ASSISTANT to R.string.gesture_voice_assistant
    )
}
