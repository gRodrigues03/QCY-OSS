package com.aegissoft.qcybutmod.core.bluetooth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AncEchoGuardTest {
    @Test fun staleEchoFromPreviousStateIgnored() {
        val g = AncEchoGuard(2500)
        g.onSent(intArrayOf(3, 1, 6), 0) // Transparency level 6 was sent.
        assertFalse(g.shouldApply(intArrayOf(1, 5, 0), 100)) // Stale ANC echo.
    }
    @Test fun matchingEchoAccepted() {
        val g = AncEchoGuard(2500); g.onSent(intArrayOf(3, 1, 6), 0)
        assertTrue(g.shouldApply(intArrayOf(3, 1, 6), 100))
    }
    @Test fun externalChangeAfterWindowAccepted() {
        val g = AncEchoGuard(2500); g.onSent(intArrayOf(2, 0, 0), 0)
        assertTrue(g.shouldApply(intArrayOf(1, 5, 0), 3000))
    }
    @Test fun differentValueRejectedUntilWindowExpires() {
        val g = AncEchoGuard(2500); g.onSent(intArrayOf(3, 1, 6), 0)
        assertTrue(g.shouldApply(intArrayOf(3, 1, 6), 100)) // Matching echo keeps the guard active.
        assertFalse(g.shouldApply(intArrayOf(1, 5, 0), 200)) // Reject a conflicting frame during the guard window.
        assertTrue(g.shouldApply(intArrayOf(1, 5, 0), 3000)) // Accept external changes once the guard expires.
    }
    @Test fun adaptiveSubSceneEchoRecognizedAsOwn() {
        val g = AncEchoGuard(2500)
        g.onSent(intArrayOf(1, 5, 0), 0)
        assertTrue(g.shouldApply(intArrayOf(1, 0, 0), 100)) // Firmware can echo subscene 0.
        assertFalse(g.shouldApply(intArrayOf(1, 1, 0), 200))   // bekleyen hâlâ duruyor
        assertTrue(g.shouldApply(intArrayOf(1, 1, 0), 3000))   // pencere doldu
    }
}
