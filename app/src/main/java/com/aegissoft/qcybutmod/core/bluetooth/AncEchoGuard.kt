package com.aegissoft.qcybutmod.core.bluetooth

/**
 * Tracks raw parameters for the most recent ANC command (0x17).
 * Rejects conflicting echoes during the guard window.
 */
class AncEchoGuard(private val windowMs: Long = 2500) {

    private var lastSentParams: IntArray? = null
    private var lastSentAt: Long = 0L

    /** Records the three raw parameters: mode, subscene, and the last byte. */
    @Synchronized
    fun onSent(params: IntArray, at: Long) {
        lastSentParams = params
        lastSentAt = at
    }

    /**
     * Rejects echoes that conflict with a pending command during the guard window.
     * Matching echoes are accepted and keep the pending record intact.
     * Accepts updates when the guard window has expired or there is no pending command.
     */
    @Synchronized
    fun shouldApply(params: IntArray, at: Long): Boolean {
        val pending = lastSentParams ?: return true
        if (at - lastSentAt > windowMs) {
            lastSentParams = null // The guard window has expired.
            return true
        }
        if (!canonicalize(params).contentEquals(canonicalize(pending))) return false
        return true
    }

    private fun canonicalize(p: IntArray): IntArray =
        intArrayOf(p[0], if (p[0] == 1 && (p[1] == 0 || p[1] == 5)) 0 else p[1], p[2])
}
