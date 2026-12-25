package com.fahadali.oneos.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MobileOsCatalogTest {
    @Test
    fun catalogIdsAreUnique() {
        assertEquals(MobileOsCatalog.operatingSystems.size, MobileOsCatalog.operatingSystems.map { it.id }.toSet().size)
        assertEquals(MobileOsCatalog.engines.size, MobileOsCatalog.engines.map { it.id }.toSet().size)
    }

    @Test
    fun everyOperatingSystemReferencesAnExistingEngine() {
        MobileOsCatalog.operatingSystems.forEach { os ->
            assertNotNull("Missing engine for ${os.id}", MobileOsCatalog.engine(os.engineId))
        }
    }

    @Test
    fun androidDistributionsShareOneEngine() {
        val android = MobileOsCatalog.operatingSystems.filter { it.family == MobileOsFamily.ANDROID }
        assertTrue(android.size > 1)
        assertEquals(1, android.map { it.engineId }.toSet().size)
        assertEquals(MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, android.first().engineId)
    }

    @Test
    fun iosAndIpadosShareAppleMobileEngine() {
        val ios = MobileOsCatalog.operatingSystem("apple-ios")
        val ipados = MobileOsCatalog.operatingSystem("apple-ipados")
        assertNotNull(ios)
        assertNotNull(ipados)
        assertEquals(MobileRuntimeEngineId.IDROID_APPLE_MOBILE, ios?.engineId)
        assertEquals(ios?.engineId, ipados?.engineId)
        assertEquals(MobileRuntimeStatus.RESEARCH, MobileOsCatalog.engine(MobileRuntimeEngineId.IDROID_APPLE_MOBILE)?.status)
    }

    @Test
    fun mobileLinuxDistributionsShareEngine() {
        val linux = MobileOsCatalog.operatingSystems.filter { it.family == MobileOsFamily.LINUX_MOBILE }
        assertTrue(linux.size >= 2)
        assertEquals(1, linux.map { it.engineId }.toSet().size)
    }

    @Test
    fun noDesktopOperatingSystemsAreListed() {
        assertTrue(MobileOsCatalog.operatingSystems.none {
            it.id.contains("windows") || it.id.contains("macos") || it.id.contains("chromeos")
        })
    }

    @Test
    fun unknownIdsReturnNull() {
        assertNull(MobileOsCatalog.operatingSystem("not-an-os"))
    }
}
