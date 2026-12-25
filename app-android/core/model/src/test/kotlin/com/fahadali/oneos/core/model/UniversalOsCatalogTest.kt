package com.fahadali.oneos.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UniversalOsCatalogTest {
    @Test
    fun catalogIdsAreUnique() {
        assertEquals(UniversalOsCatalog.operatingSystems.size, UniversalOsCatalog.operatingSystems.map { it.id }.toSet().size)
        assertEquals(UniversalOsCatalog.engines.size, UniversalOsCatalog.engines.map { it.id }.toSet().size)
    }

    @Test
    fun everyOperatingSystemReferencesAnExistingEngine() {
        UniversalOsCatalog.operatingSystems.forEach { os ->
            assertNotNull("Missing engine for ${os.id}", UniversalOsCatalog.engine(os.engineId))
        }
    }

    @Test
    fun androidDistributionsShareOneEngine() {
        val android = UniversalOsCatalog.operatingSystems.filter { it.family == OperatingSystemFamily.ANDROID }
        assertTrue(android.size > 1)
        assertEquals(1, android.map { it.engineId }.toSet().size)
        assertEquals(RuntimeEngineId.ONEOS_ANDROID_GUEST, android.first().engineId)
    }

    @Test
    fun iosAndIpadosShareTheAppleMobileEngine() {
        val ios = UniversalOsCatalog.operatingSystem("apple-ios")
        val ipados = UniversalOsCatalog.operatingSystem("apple-ipados")
        assertNotNull(ios)
        assertNotNull(ipados)
        assertEquals(RuntimeEngineId.IDROID_APPLE_MOBILE, ios?.engineId)
        assertEquals(ios?.engineId, ipados?.engineId)
        assertEquals(RuntimeEngineStatus.RESEARCH, UniversalOsCatalog.engine(RuntimeEngineId.IDROID_APPLE_MOBILE)?.status)
    }

    @Test
    fun plannedEnginesAreNotAdvertisedAsReady() {
        assertTrue(UniversalOsCatalog.engines.none { it.status.name == "READY" })
        assertEquals(RuntimeEngineStatus.EXISTING_LIMITED, UniversalOsCatalog.engine(RuntimeEngineId.ONEOS_ANDROID_GUEST)?.status)
        assertEquals(RuntimeEngineStatus.UNSUPPORTED, UniversalOsCatalog.engine(RuntimeEngineId.APPLE_DESKTOP_VIRTUALIZATION)?.status)
    }

    @Test
    fun unknownIdsReturnNull() {
        assertNull(UniversalOsCatalog.operatingSystem("not-an-os"))
    }
}
