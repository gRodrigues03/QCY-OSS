package com.rdrgs.qcyoss

import android.app.Application
import com.rdrgs.qcyoss.core.models.ProductDatabase
import com.rdrgs.qcyoss.core.service.QcyBackgroundService
import com.rdrgs.qcyoss.core.utils.AegisLogger
import com.rdrgs.qcyoss.core.utils.CrashReporter

class AegisApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashReporter.install(this)
        AegisLogger.init(this)
        // Initialize the 199+ device models database from raw JSON
        ProductDatabase.initFromRaw(this)
    }
}
