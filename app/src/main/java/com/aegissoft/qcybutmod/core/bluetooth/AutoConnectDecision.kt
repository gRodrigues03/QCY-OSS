package com.aegissoft.qcybutmod.core.bluetooth

/**
 * Decides whether to auto-connect to a bonded QCY device.
 * Applies a per-device ten-second rate limit without depending on Android or BLE.
 */
object AutoConnectDecision {
    const val RATE_LIMIT_MS = 10_000L

    fun shouldConnect(
        isQcy: Boolean,
        isAclConnected: Boolean,
        lastAttemptMs: Long?,
        nowMs: Long,
        userStopped: Boolean = false
    ): Boolean {
        if (!isQcy) return false
        if (userStopped) return false
        if (!isAclConnected) return false
        val last = lastAttemptMs ?: return true
        return nowMs - last >= RATE_LIMIT_MS
    }

    /**
     * Observed paired addresses on a Wuqi device use different first and last bytes.
     * XOR the first byte with 0x40 and the last byte with 0x01.
     * This pattern is inferred from observed hardware and may not apply to every model.
     * A failed attempt falls back to the existing classic address or scan path.
     */
    fun deriveLeAddress(classicMac: String): String? {
        val parts = classicMac.split(":")
        if (parts.size != 6) return null
        val bytes = IntArray(6) { i ->
            val p = parts[i]
            if (p.isEmpty() || p.length > 2) return null
            p.toIntOrNull(16)?.takeIf { it in 0..255 } ?: return null
        }
        bytes[0] = bytes[0] xor 0x40
        bytes[5] = bytes[5] xor 0x01
        val result = bytes.joinToString(":") { "%02X".format(it) }
        return if (result.equals(classicMac, ignoreCase = true)) null else result
    }
}
