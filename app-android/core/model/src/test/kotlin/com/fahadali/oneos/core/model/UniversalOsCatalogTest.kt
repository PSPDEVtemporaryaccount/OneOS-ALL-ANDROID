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
    fun everyMobileOsReferencesAnExistingEngine() {
        UniversalOsCatalog.operatingSystems.forEach { os ->
            assertNotNull("Missing engine for ${os.id}", UniversalOsCatalog.engine(os.engineId))
        }
    }

    @Test
    fun androidVariantsShareOneEngine() {
        val android = UniversalOsCatalog.operatingSystems.filter { it.family == MobileOsFamily.ANDROID }
        assertTrue(android.size > 1)
        assertEquals(1, android.map { it.engineId }.toSet().size)
        assertEquals(MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, android.first().engineId)
    }

    @Test
    fun iosAndIpadosShareAppleMobileEngine() {
        val ios = UniversalOsCatalog.operatingSystem("apple-ios")
        val ipados = UniversalOsCatalog.operatingSystem("apple-ipados")
        assertNotNull(ios)
        assertNotNull(ipados)
        assertEquals(MobileRuntimeEngineId.IDROID_APPLE_MOBILE, ios?.engineId)
        assertEquals(ios?.engineId, ipados?.engineId)
        assertEquals(MobileRuntimeStatus.RESEARCH, UniversalOsCatalog.engine(MobileRuntimeEngineId.IDROID_APPLE_MOBILE)?.status)
    }

    @Test
    fun linuxMobileSystemsShareLinuxMobileEngine() {
        val linuxMobile = UniversalOsCatalog.operatingSystems.filter {
            it.family in setOf(MobileOsFamily.SAILFISH, MobileOsFamily.UBUNTU_TOUCH, MobileOsFamily.POSTMARKETOS)
        }
        assertEquals(3, linuxMobile.size)
        assertEquals(1, linuxMobile.map { it.engineId }.toSet().size)
        assertEquals(MobileRuntimeEngineId.LINUX_MOBILE_GUEST, linuxMobile.first().engineId)
    }

    @Test
    fun catalogContainsNoDesktopOperatingSystems() {
        assertTrue(UniversalOsCatalog.operatingSystems.none {
            it.displayName in setOf("Windows", "macOS", "Ubuntu", "Debian", "Fedora", "ChromeOS")
        })
    }

    @Test
    fun plannedEnginesAreNotAdvertisedAsReady() {
        assertTrue(UniversalOsCatalog.engines.none { it.status.name == "READY" })
        assertEquals(MobileRuntimeStatus.EXISTING_LIMITED, UniversalOsCatalog.engine(MobileRuntimeEngineId.ONEOS_ANDROID_GUEST)?.status)
    }

    @Test
    fun unknownIdsReturnNull() {
        assertNull(UniversalOsCatalog.operatingSystem("not-an-os"))
    }
}
