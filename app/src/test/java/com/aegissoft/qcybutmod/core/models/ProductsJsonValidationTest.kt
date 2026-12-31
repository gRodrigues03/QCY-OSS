package com.aegissoft.qcybutmod.core.models

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ProductsJsonValidationTest {

    private fun productsFile(): File {
        val candidates = listOf(
            File("src/main/res/raw/products.json"),
            File("app/src/main/res/raw/products.json")
        )
        return candidates.firstOrNull { it.exists() }
            ?: candidates.first() // assertexists fails with clear path
    }

    @Test
    fun productsFileParsesAndIsWellFormed() {
        val file = productsFile()
        assertTrue("products.json was not found: ${file.absolutePath}", file.exists())
        val type = object : com.google.gson.reflect.TypeToken<Map<String, Map<String, Any>>>() {}.type
        val map: Map<String, Map<String, Any>> = Gson().fromJson(file.readText(), type)
        assertNotNull("products.json is empty or invalid", map)
        assertTrue("Expected at least 100 devices, found ${map.size}", map.size >= 100)
        for ((key, entry) in map) {
            val keyInt = key.toIntOrNull()
            assertNotNull("Expected a numeric key: $key", keyInt)
            val title = entry["title"] as? String
            assertFalse("Missing title for $key", title.isNullOrBlank())
            val vid = entry["vendorId"]
            if (vid is Double) {
                assertEquals("Vendor ID does not match key $key", keyInt!!.toDouble(), vid, 0.0)
            }
            entry["features"]?.let {
                assertTrue("Expected a features map for $key", it is Map<*, *>)
            }
            (entry["modelId"] as? Double)?.let {
                assertTrue("modelId negatif: $key", it >= 0)
            }
        }
    }

    @Test
    fun unknownModelDefaultsEverythingOn() {
        val caps = ProductDatabase.getCapabilities(9999999)
        assertTrue("Unknown models default to ANC enabled", caps.hasAnc)
        assertTrue(caps.hasMultipoint)
        assertTrue(caps.hasFind)
        assertTrue(caps.hasLongPress)
        assertEquals(TouchSides.BOTH, caps.touchSides)
        assertEquals(10, caps.eqBands)
        assertFalse("Unknown models default to LDAC disabled", caps.hasLdac)
    }

    @Test
    fun forcedVendorIdOverridesCapabilities() {
        try {
            // 19786 MeloBuds Pro: ANC destekler
            assertTrue(ProductDatabase.getCapabilities(19786).hasAnc)
            // The T13 override applies even when the detected vendor ID belongs to MeloBuds Pro.
            ProductDatabase.setForcedVendorId(19059)
            assertFalse(ProductDatabase.getCapabilities(19786).hasAnc)
            // Selecting generic QCY (0) uses the unknown-model path.
            ProductDatabase.setForcedVendorId(0)
            val generic = ProductDatabase.getCapabilities(19786)
            assertTrue(generic.hasAnc)
            assertEquals(TouchSides.BOTH, generic.touchSides)
        } finally {
            ProductDatabase.setForcedVendorId(null)
        }
        // Clearing the override restores automatic detection.
        assertTrue(ProductDatabase.getCapabilities(19786).hasAnc)
    }
}
