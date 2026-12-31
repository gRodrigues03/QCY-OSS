package com.aegissoft.qcybutmod.core.audio

import com.aegissoft.qcybutmod.core.models.QcyDeviceState
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FitTestGateTest {

    @Test
    fun `disconnected earbuds block the fit test`() {
        val failed = FitTestManager.gateFailureFor(QcyDeviceState(isConnected = false))
        assertNotNull(failed)
        assertTrue(failed!!.kind == FitTestError.NOT_CONNECTED)
    }

    @Test
    fun `connected earbuds pass the gate`() {
        assertNull(FitTestManager.gateFailureFor(QcyDeviceState(isConnected = true)))
    }

    @Test
    fun `the default state is disconnected`() {
        val failed = FitTestManager.gateFailureFor(QcyDeviceState())
        assertNotNull(failed)
        assertTrue(failed!!.kind == FitTestError.NOT_CONNECTED)
    }
}
