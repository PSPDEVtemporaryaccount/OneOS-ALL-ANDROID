package com.fahadali.oneos.core.model

/** Mobile operating-system families supported by the Universal OS Manager catalog. */
enum class MobileOsFamily {
    ANDROID,
    APPLE_MOBILE,
    HARMONY,
    KAIOS,
    SAILFISH,
    UBUNTU_TOUCH,
    POSTMARKETOS,
}

/**
 * Shared execution/preparation engines. These are engine families, not a
 * promise that every firmware or device can boot.
 */
enum class MobileRuntimeEngineId {
    ONEOS_ANDROID_GUEST,
    IDROID_APPLE_MOBILE,
    HARMONY_RESEARCH,
    KAIOS_RESEARCH,
    LINUX_MOBILE_GUEST,
}

enum class MobileRuntimeStatus {
    /** Existing OneOS Android guest workflow, with its current image/device limits. */
    EXISTING_LIMITED,
    /** Research target; no boot integration is currently available in OneOS. */
    RESEARCH,
    /** Planned; no working runtime implementation yet. */
    PLANNED,
    /** Not supported by this Android-hosted project. */
    UNSUPPORTED,
}

data class MobileRuntimeDescriptor(
    val id: MobileRuntimeEngineId,
    val displayName: String,
    val status: MobileRuntimeStatus,
    val summary: String,
    val supportedFamilies: Set<MobileOsFamily>,
)

data class MobileOperatingSystemEntry(
    val id: String,
    val displayName: String,
    val family: MobileOsFamily,
    val engineId: MobileRuntimeEngineId,
    val description: String,
    /** Optional firmware/catalog index, not necessarily a direct download URL. */
    val catalogUrl: String? = null,
)

/**
 * Mobile-only OS catalog and shared engine registry.
 *
 * Catalog entries do not imply that the OS can currently be installed or
 * booted. Firmware extraction, device drivers, ABI, security checks and
 * runtime compatibility must be implemented and validated separately.
 */
object UniversalOsCatalog {
    val engines: List<MobileRuntimeDescriptor> = listOf(
        MobileRuntimeDescriptor(
            MobileRuntimeEngineId.ONEOS_ANDROID_GUEST,
            "OneOS Android Engine",
            MobileRuntimeStatus.EXISTING_LIMITED,
            "Existing OneOS guest-image workflow, limited to supported images, overlays, root access and devices.",
            setOf(MobileOsFamily.ANDROID),
        ),
        MobileRuntimeDescriptor(
            MobileRuntimeEngineId.IDROID_APPLE_MOBILE,
            "Apple Mobile Engine (iDroid)",
            MobileRuntimeStatus.RESEARCH,
            "Research integration of iDroid/ikernel for compatible iOS and iPadOS firmware. OneOS cannot boot iOS yet.",
            setOf(MobileOsFamily.APPLE_MOBILE),
        ),
        MobileRuntimeDescriptor(
            MobileRuntimeEngineId.HARMONY_RESEARCH,
            "HarmonyOS Engine",
            MobileRuntimeStatus.RESEARCH,
            "Research only. HarmonyOS editions, device support and firmware formats differ; no OneOS runtime is implemented.",
            setOf(MobileOsFamily.HARMONY),
        ),
        MobileRuntimeDescriptor(
            MobileRuntimeEngineId.KAIOS_RESEARCH,
            "KaiOS Engine",
            MobileRuntimeStatus.RESEARCH,
            "Research only. KaiOS devices and firmware require their own hardware and boot compatibility work.",
            setOf(MobileOsFamily.KAIOS),
        ),
        MobileRuntimeDescriptor(
            MobileRuntimeEngineId.LINUX_MOBILE_GUEST,
            "Linux Mobile Engine",
            MobileRuntimeStatus.PLANNED,
            "Planned shared engine investigation for compatible mobile Linux systems. Device-specific kernels, drivers and boot methods remain necessary.",
            setOf(MobileOsFamily.SAILFISH, MobileOsFamily.UBUNTU_TOUCH, MobileOsFamily.POSTMARKETOS),
        ),
    )

    val operatingSystems: List<MobileOperatingSystemEntry> = listOf(
        MobileOperatingSystemEntry("android-pixel", "Google Pixel software", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "Google's Android-based Pixel software."),
        MobileOperatingSystemEntry("android-oneui", "Samsung One UI", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "Samsung's Android-based system software."),
        MobileOperatingSystemEntry("android-coloros", "OPPO ColorOS", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "OPPO's Android-based system software."),
        MobileOperatingSystemEntry("android-hyperos", "Xiaomi HyperOS", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "Xiaomi's Android-based system software."),
        MobileOperatingSystemEntry("android-nothingos", "Nothing OS", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "Nothing's Android-based system software."),
        MobileOperatingSystemEntry("android-oxygenos", "OnePlus OxygenOS", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "OnePlus' Android-based system software."),
        MobileOperatingSystemEntry("android-lineageos", "LineageOS", MobileOsFamily.ANDROID, MobileRuntimeEngineId.ONEOS_ANDROID_GUEST, "Community Android distribution."),
        MobileOperatingSystemEntry("apple-ios", "iOS", MobileOsFamily.APPLE_MOBILE, MobileRuntimeEngineId.IDROID_APPLE_MOBILE, "Apple mobile operating system. Firmware preparation and runtime compatibility are separate requirements.", "https://ipsw.me/"),
        MobileOperatingSystemEntry("apple-ipados", "iPadOS", MobileOsFamily.APPLE_MOBILE, MobileRuntimeEngineId.IDROID_APPLE_MOBILE, "Apple tablet operating system; shares the Apple mobile research engine subject to version and device compatibility.", "https://ipsw.me/"),
        MobileOperatingSystemEntry("harmonyos", "HarmonyOS", MobileOsFamily.HARMONY, MobileRuntimeEngineId.HARMONY_RESEARCH, "Huawei operating system family. Edition and device compatibility must be investigated separately."),
        MobileOperatingSystemEntry("kaios", "KaiOS", MobileOsFamily.KAIOS, MobileRuntimeEngineId.KAIOS_RESEARCH, "Feature-phone operating system; separate hardware and firmware support required."),
        MobileOperatingSystemEntry("sailfishos", "Sailfish OS", MobileOsFamily.SAILFISH, MobileRuntimeEngineId.LINUX_MOBILE_GUEST, "Linux-based mobile operating system; device-specific support required."),
        MobileOperatingSystemEntry("ubuntu-touch", "Ubuntu Touch", MobileOsFamily.UBUNTU_TOUCH, MobileRuntimeEngineId.LINUX_MOBILE_GUEST, "Linux-based mobile operating system; device-specific port required."),
        MobileOperatingSystemEntry("postmarketos", "postmarketOS", MobileOsFamily.POSTMARKETOS, MobileRuntimeEngineId.LINUX_MOBILE_GUEST, "Linux distribution targeting mobile devices; hardware ports and kernels are device-specific."),
    )

    private val enginesById = engines.associateBy(MobileRuntimeDescriptor::id)
    private val systemsById = operatingSystems.associateBy(MobileOperatingSystemEntry::id)

    fun engine(id: MobileRuntimeEngineId): MobileRuntimeDescriptor? = enginesById[id]
    fun operatingSystem(id: String): MobileOperatingSystemEntry? = systemsById[id]
    fun systemsFor(engineId: MobileRuntimeEngineId): List<MobileOperatingSystemEntry> =
        operatingSystems.filter { it.engineId == engineId }
}
