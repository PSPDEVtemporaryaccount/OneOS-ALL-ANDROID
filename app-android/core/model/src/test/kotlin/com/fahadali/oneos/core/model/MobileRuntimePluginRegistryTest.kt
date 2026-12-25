package com.fahadali.oneos.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class MobileRuntimePluginRegistryTest {
    private class TestPlugin(
        override val engineId: MobileRuntimeEngineId,
    ) : MobileRuntimePlugin {
        override val capabilities = setOf(MobileRuntimeCapability.CHECK_COMPATIBILITY)

        override fun checkCompatibility(
            request: MobileRuntimeCompatibilityRequest,
        ): MobileRuntimeCompatibilityResult =
            MobileRuntimeCompatibilityResult.NeedsResearch(listOf("Test plugin only"))
    }

    @Test
    fun emptyRegistryDoesNotPretendCatalogEntriesHaveRuntimePlugins() {
        val registry = MobileRuntimePluginRegistry()

        assertNull(registry.plugin(MobileRuntimeEngineId.IDROID_APPLE_MOBILE))
        assertNull(registry.pluginForOperatingSystem("apple-ios"))
        assertTrue(registry.registeredEngineIds().isEmpty())
    }

    @Test
    fun onePluginServesEveryOsMappedToItsEngine() {
        val plugin = TestPlugin(MobileRuntimeEngineId.IDROID_APPLE_MOBILE)
        val registry = MobileRuntimePluginRegistry(listOf(plugin))

        assertSame(plugin, registry.pluginForOperatingSystem("apple-ios"))
        assertSame(plugin, registry.pluginForOperatingSystem("apple-ipados"))
    }

    @Test
    fun unknownOperatingSystemHasNoPlugin() {
        val registry = MobileRuntimePluginRegistry(
            listOf(TestPlugin(MobileRuntimeEngineId.ONEOS_ANDROID_GUEST)),
        )

        assertNull(registry.pluginForOperatingSystem("desktop-os"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateEnginePluginsAreRejected() {
        MobileRuntimePluginRegistry(
            listOf(
                TestPlugin(MobileRuntimeEngineId.IDROID_APPLE_MOBILE),
                TestPlugin(MobileRuntimeEngineId.IDROID_APPLE_MOBILE),
            ),
        )
    }

    @Test
    fun pluginCanReportUnknownCompatibilityWithoutCallingItCompatible() {
        val plugin = TestPlugin(MobileRuntimeEngineId.IDROID_APPLE_MOBILE)
        val result = plugin.checkCompatibility(
            MobileRuntimeCompatibilityRequest(
                operatingSystemId = "apple-ios",
                deviceCodename = "example-device",
                firmwareFormat = "IPSW",
            ),
        )

        assertTrue(result is MobileRuntimeCompatibilityResult.NeedsResearch)
        assertEquals(setOf(MobileRuntimeCapability.CHECK_COMPATIBILITY), plugin.capabilities)
    }
}
