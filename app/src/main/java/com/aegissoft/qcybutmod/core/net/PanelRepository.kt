package com.aegissoft.qcybutmod.core.net

import com.aegissoft.qcybutmod.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Downloads QCY panel metadata by firmware version and caches it on disk.
 * The cache filename can be tested independently.
 * Network and file access are available after [init].
 */
object PanelRepository {

    sealed class Status {
        object Idle : Status()
        object Fetching : Status()
        data class Ok(val file: String) : Status()
        data class Error(val message: String? = null, val reasonRes: Int = R.string.panel_network_error) : Status()
    }

    private const val PANEL_URL = "https://api.watch.qcy.com/product/findControlPanels"

    private val _status = MutableStateFlow<Status>(Status.Idle)
    val status: StateFlow<Status> = _status.asStateFlow()

    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var baseDir: File? = null

    fun init(filesDir: File) {
        baseDir = filesDir
    }

    /**
     * A typical filename is "panel_19786_v1.2.3.json".
     * Version strings preserve letters, numbers, periods, and underscores.
     * Other characters are replaced with underscores.
     */
    fun panelFileName(vendorId: Int, firmwareVersion: String): String {
        val safeFw = if (Regex("[^a-zA-Z0-9._]").containsMatchIn(firmwareVersion)) {
            firmwareVersion.replace(Regex("[^a-zA-Z0-9]"), "_")
        } else {
            firmwareVersion
        }
        return "panel_${vendorId}_$safeFw.json"
    }

    /** Returns true when a nonempty panel file is cached. */
    fun isCached(vendorId: Int, fw: String): Boolean {
        val dir = baseDir ?: return false
        val file = File(File(dir, "panels"), panelFileName(vendorId, fw))
        return file.exists() && file.length() > 0
    }

    /**
     * Returns Ok on a cache hit and skips the network request.
     * Otherwise, sends a form POST and saves the response under filesDir/panels.
     * A successful HTTP response with a nonempty body is required.
     * Call this blocking operation from an IO coroutine. The result updates [status] and calls [onDone].
     */
    fun ensureCached(vendorId: Int, modelId: Int, fw: String, onDone: (Status) -> Unit) {
        val dir = baseDir
        if (dir == null) {
            finish(Status.Error(reasonRes = R.string.panel_storage_unavailable), onDone)
            return
        }
        val file = File(File(dir, "panels"), panelFileName(vendorId, fw))
        if (file.exists() && file.length() > 0) {
            finish(Status.Ok(file.name), onDone)
            return
        }

        finish(Status.Fetching, onDone, notifyDone = false)
        try {
            val body = FormBody.Builder()
                .add("modelId", modelId.toString())
                .add("firmwareVersion", fw)
                .build()
            val request = Request.Builder().url(PANEL_URL).post(body).build()
            http.newCall(request).execute().use { resp ->
                val text = resp.body?.string().orEmpty()
                if (resp.isSuccessful && text.isNotEmpty()) {
                    file.parentFile?.mkdirs()
                    file.writeText(text)
                    finish(Status.Ok(file.name), onDone)
                } else {
                    finish(Status.Error("HTTP ${resp.code}"), onDone)
                }
            }
        } catch (e: Exception) {
            finish(Status.Error(e.localizedMessage), onDone)
        }
    }

    private fun finish(status: Status, onDone: (Status) -> Unit, notifyDone: Boolean = true) {
        _status.value = status
        if (notifyDone) onDone(status)
    }
}
