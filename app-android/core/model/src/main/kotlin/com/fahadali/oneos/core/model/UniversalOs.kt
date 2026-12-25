package com.fahadali.oneos.core.model

/** Mobile operating-system families only. Desktop OSes are intentionally out of scope. */
enum class MobileOsFamily {
    ANDROID,
    APPLE_MOBILE,
    HARMONY,
    LINUX_MOBILE,
    KAIOS,
}

enum class MobileRuntimeEngineId {
    ONEOS_ANDROID_GUEST,
    IDROID_APPLE_MOBILE,
    HARMONY_COMPATIBILITY_RESEARCH,
    MOBILE_LINUX_GUEST,
    KAIOS_RUNTIME_RESEARCH,
}

/** Honest implementation state; planned engines must never look installable. */
enum class MobileRuntimeStatus {
    /** Existing OneOS Android guest workflow, limited to supported images and devices. */
    EXISTING_LIMITED,
    /** Research/integration target; not currently executable from OneOS. */
    RESEARCH,
    /** Architecture planned; no runtime implementation yet. */
    PLANNED,
    /** Not offered because the host/platform constraints are unresolved. */
    UNSUPPORTED,
}

data class MobileRuntimeDescriptor(
    val id: MobileRuntimeEngineId,
    val displayName: String,
    val status: MobileRuntimeStatus,
    val summary: String,
    val supportedFamilies: Set<MobileOsFamily>,
)

data class MobileOperatingSystem(
    val id: String,
    val displayName: String,
    val family: MobileOsFamily,
    val engineId: MobileRuntimeEngineId,
    val description: String,
    /** Optional firmware/catalog index, not necessarily a direct download URL. */
    val catalogUrl: String? = null,
)

/**
 * Mobile-only catalog and shared-runtime registry.
 *
 * This is metadata and architecture, not a downloader, converter, installer,
 * emulator or boot implementation. Every execution path needs real engine code
 * and device-specific compatibility checks.
 */
object MobileOsCatalog {
    val engines: List<MobileRuntimeDescriptor> = listOf(
        MobileRuntimeDescriptor(
            id = MobileRuntimeEngineId.ONEOS_ANDROID_GUEST,
            displayName = "OneOS Android Engine",
            status = MobileRuntimeStatus.EXISTING_LIMITED,
            summary = "Existing OneOS guest-image workflow. It remains limited to the images, overlays, root access and devices already supported by this repository.",
            supportedFamilies = setOf(MobileOsFamily.ANDROID),
        ),
        MobileRuntimeDescriptor(
            id = MobileRuntimeEngineId.IDROID_APPLE_MOBILE,
            displayName = "Apple Mobile Engine (iDroid)",
            status = MobileRuntimeStatus.RESEARCH,
            summary = "Research integration of iDroid/ikernel for compatible iOS and iPadOS firmware. OneOS does not currently boot iOS.",
            supportedFamilies = setOf(MobileOsFamily.APPLE_MOBILE),
        ),
        MobileRuntimeDescriptor(
            id = MobileRuntimeEngineId.HARMONY_COMPATIBILITY_RESEARCH,
            displayName = "HarmonyOS Engine",
            status = MobileRuntimeStatus.RESEARCH,
            summary = "Compatibility research only. HarmonyOS versions and device families differ; Android app compatibility does not mean the OS itself can run as a guest.",
            supportedFamilies = setOf(MobileOsFamily.HARMONY),
        ),
        MobileRuntimeDescriptor(
            id = MobileRuntimeEngineId.MOBILE_LINUX_GUEST,
            displayName = "Mobile Linux Engine",
            status = MobileRuntimeStatus.PLANNED,
            summary = "Future shared runtime investigation for mobile Linux distributions such as Ubuntu Touch and postmarketOS. Device ports and kernels remain device-specific.",
            supportedFamilies = setOf(MobileOsFamily.LINUX_MOBILE),
        ),
        MobileRuntimeDescriptor(
            id = MobileRuntimeEngineId.KAIOS_RUNTIME_RESEARCH,
            displayName = "KaiOS Engine",
            status = MobileRuntimeStatus.PLANNED,
            summary = "Future research. KaiOS has its own runtime and device requirements; it is not an Android image.",
            supportedFamilies = setOf(MobileOsFamily.KAIOS),
        ),
    )

    val operatingSystems: List<MobileOperatingSystem> = listOf(
        MobileOperatingSystem("android-pixel", "Google Pixel Android", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "Google's Android builds."),
        MobileOperatingSystem("android-oneui", "Samsung One UI", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "Samsung's Android-based system software."),
        MobileOperatingSystem("android-coloros", "OPPO ColorOS", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "OPPO's Android-based system software."),
        MobileOperatingSystem("android-hyperos", "Xiaomi HyperOS", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "Xiaomi's Android-based system software."),
        MobileOperatingSystem("android-nothingos", "Nothing OS", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "Nothing's Android-based system software."),
        MobileOperatingSystem("android-oxygenos", "OnePlus OxygenOS", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "OnePlus' Android-based system software."),
        MobileOperatingSystem("android-lineageos", "LineageOS", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "Community Android distribution."),
        MobileOperatingSystem("apple-ios", "iOS", MobileOsFamily.APPLE_MOBILE, MobileRuntimeEngineId.IDROID_APPLE_MOBILE, "Apple mobile operating system. Firmware preparation and runtime compatibility are separate requirements.", "https://ipsw.me/"),
        MobileOperatingSystem("apple-ipados", "iPadOS", MobileOsFamily.APPLE_MOBILE, MobileRuntimeEngineId.IDROID_APPLE_MOBILE, "Apple tablet operating system; shares the Apple mobile research engine, subject to version and device compatibility.", "https://ipsw.me/"),
        MobileOperatingSystem("harmonyos", "Huawei HarmonyOS", MobileOsFamily.HARMONY, MobileRuntimeEngineId.HARMONY_COMPATIBILITY_RESEARCH, "Huawei mobile operating system. Compatibility depends on HarmonyOS generation and target device."),
        MobileOperatingSystem("ubuntu-touch", "Ubuntu Touch", MobileOsFamily.LINUX_MOBILE, MobileRuntimeEngineId.MOBILE_LINUX_GUEST, "Mobile Linux distribution with device-specific ports.", "https://ubuntu-touch.io/"),
        MobileOperatingSystem("postmarketos", "postmarketOS", MobileOsFamily.LINUX_MOBILE, MobileRuntimeEngineId.MOBILE_LINUX_GUEST, "Linux distribution targeting mobile devices; hardware support is device-specific.", "https://postmarketos.org/"),
        MobileOperatingSystem("sailfishos", "Sailfish OS", MobileOsFamily.LINUX_MOBILE, MobileRuntimeEngineId.MOBILE_LINUX_GUEST, "Linux-based mobile operating system; support and licensing vary by device.", "https://sailfishos.org/"),
        MobileOperatingSystem("kaios", "KaiOS", MobileOsFamily.KAIOS, MobileRuntimeEngineId.KAIOS_RUNTIME_RESEARCH, "Mobile operating system used on feature phones."),
    )

    private val enginesById = engines.associateBy(MobileRuntimeDescriptor::id)
    private val systemsById = operatingSystems.associateBy(MobileOperatingSystem::id)

    fun engine(id: MobileRuntimeEngineId): MobileRuntimeDescriptor? = enginesById[id]
    fun operatingSystem(id: String): MobileOperatingSystem? = systemsById[id]
    fun systemsFor(engineId: MobileRuntimeEngineId): List<MobileOperatingSystem> =
        operatingSystems.filter { it.engineId == engineId }
}
