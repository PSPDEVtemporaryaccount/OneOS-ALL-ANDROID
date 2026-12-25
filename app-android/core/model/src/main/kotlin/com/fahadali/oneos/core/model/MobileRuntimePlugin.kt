package com.fahadali.oneos.core.model

/**
 * Capabilities a runtime plugin may explicitly implement.
 *
 * Declaring a capability is a promise that the plugin has an implementation;
 * catalog metadata alone must never be used to infer one.
 */
enum class MobileRuntimeCapability {
    INSPECT_FIRMWARE,
    CHECK_COMPATIBILITY,
    PREPARE_GUEST,
    LAUNCH_GUEST,
}

/** Platform-neutral input for a compatibility check. No Android Uri or filesystem path is retained. */
data class MobileRuntimeCompatibilityRequest(
    val operatingSystemId: String,
    val deviceCodename: String? = null,
    val firmwareFormat: String? = null,
    val firmwareVersion: String? = null,
)

/** A deliberately explicit result: unknown compatibility is not treated as compatible. */
sealed interface MobileRuntimeCompatibilityResult {
    data class Compatible(val notes: List<String> = emptyList()) : MobileRuntimeCompatibilityResult
    data class Incompatible(val reasons: List<String>) : MobileRuntimeCompatibilityResult
    data class NeedsResearch(val reasons: List<String>) : MobileRuntimeCompatibilityResult
}

/**
 * Service-provider contract for one mobile runtime engine.
 *
 * Implementations belong in separate runtime modules. This interface does not
 * itself download, modify, install or boot firmware.
 */
interface MobileRuntimePlugin {
    val engineId: MobileRuntimeEngineId
    val capabilities: Set<MobileRuntimeCapability>

    fun checkCompatibility(
        request: MobileRuntimeCompatibilityRequest,
    ): MobileRuntimeCompatibilityResult
}

/**
 * Explicit registry. Plugins are supplied by the application/runtime layer;
 * the catalog never silently fabricates implementations for planned engines.
 */
class MobileRuntimePluginRegistry(
    plugins: Collection<MobileRuntimePlugin> = emptyList(),
) {
    private val pluginsById: Map<MobileRuntimeEngineId, MobileRuntimePlugin>

    init {
        val indexed = linkedMapOf<MobileRuntimeEngineId, MobileRuntimePlugin>()
        plugins.forEach { plugin ->
            require(indexed.put(plugin.engineId, plugin) == null) {
                "More than one runtime plugin registered for ${plugin.engineId}"
            }
        }
        pluginsById = indexed.toMap()
    }

    fun plugin(engineId: MobileRuntimeEngineId): MobileRuntimePlugin? = pluginsById[engineId]

    fun pluginForOperatingSystem(operatingSystemId: String): MobileRuntimePlugin? {
        val os = UniversalOsCatalog.operatingSystem(operatingSystemId) ?: return null
        return plugin(os.engineId)
    }

    fun registeredEngineIds(): Set<MobileRuntimeEngineId> = pluginsById.keys
}
