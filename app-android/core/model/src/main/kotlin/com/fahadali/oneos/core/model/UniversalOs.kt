package com.fahadali.oneos.core.model

/**
 * High-level OS families used by the Universal OS Manager.
 * Vendor skins and Android-based distributions deliberately share ANDROID.
 */
enum class OperatingSystemFamily { ANDROID, APPLE_MOBILE, APPLE_DESKTOP, WINDOWS, LINUX, CHROMEOS }

enum class RuntimeEngineId {
    ONEOS_ANDROID_GUEST,
    IDROID_APPLE_MOBILE,
    APPLE_DESKTOP_VIRTUALIZATION,
    LINUX_GUEST,
    WINDOWS_COMPATIBILITY,
    CHROMEOS_GUEST,
}

/** Explicit state: none of the planned engines is represented as operational. */
enum class RuntimeEngineStatus {
    /** Existing OneOS Android guest workflow, limited to documented images/devices. */
    EXISTING_LIMITED,
    /** Research/integration target; not currently executable from OneOS. */
    RESEARCH,
    /** Planned architecture; no runtime implementation yet. */
    PLANNED,
    /** Not offered because of platform constraints. */
    UNSUPPORTED,
}

data class RuntimeEngineDescriptor(
    val id: RuntimeEngineId,
    val displayName: String,
    val status: RuntimeEngineStatus,
    val summary: String,
    val supportedFamilies: Set<OperatingSystemFamily>,
)

data class OperatingSystemEntry(
    val id: String,
    val displayName: String,
    val family: OperatingSystemFamily,
    val engineId: RuntimeEngineId,
    val description: String,
    /** Optional catalog/index URL, not necessarily a direct download URL. */
    val catalogUrl: String? = null,
)

/**
 * First architecture layer for the Universal OS Manager.
 *
 * This registry describes which shared runtime would be responsible for an OS.
 * It does not download, convert, install, virtualize or boot any operating
 * system. Those actions require a real engine module and device-specific gates.
 */
object UniversalOsCatalog {
    val engines: List<RuntimeEngineDescriptor> = listOf(
        RuntimeEngineDescriptor(
            id = RuntimeEngineId.ONEOS_ANDROID_GUEST,
            displayName = "OneOS Android Engine",
            status = RuntimeEngineStatus.EXISTING_LIMITED,
            summary = "Existing OneOS guest-image workflow, limited to the images, overlays, root access and devices already supported by this repository.",
            supportedFamilies = setOf(OperatingSystemFamily.ANDROID),
        ),
        RuntimeEngineDescriptor(
            id = RuntimeEngineId.IDROID_APPLE_MOBILE,
            displayName = "Apple Mobile Engine (iDroid)",
            status = RuntimeEngineStatus.RESEARCH,
            summary = "Research integration of iDroid/ikernel for compatible iOS and iPadOS firmware. No iOS boot or installation is currently implemented.",
            supportedFamilies = setOf(OperatingSystemFamily.APPLE_MOBILE),
        ),
        RuntimeEngineDescriptor(
            id = RuntimeEngineId.APPLE_DESKTOP_VIRTUALIZATION,
            displayName = "Apple Desktop Engine",
            status = RuntimeEngineStatus.UNSUPPORTED,
            summary = "Not available on Android. macOS virtualization has separate hardware and licensing constraints and is not an installable Android guest here.",
            supportedFamilies = setOf(OperatingSystemFamily.APPLE_DESKTOP),
        ),
        RuntimeEngineDescriptor(
            id = RuntimeEngineId.LINUX_GUEST,
            displayName = "Linux Engine",
            status = RuntimeEngineStatus.PLANNED,
            summary = "Future shared runtime for compatible Linux distributions; images and hardware support still require validation.",
            supportedFamilies = setOf(OperatingSystemFamily.LINUX),
        ),
        RuntimeEngineDescriptor(
            id = RuntimeEngineId.WINDOWS_COMPATIBILITY,
            displayName = "Windows Compatibility Engine",
            status = RuntimeEngineStatus.PLANNED,
            summary = "Future investigation of compatibility layers and/or virtualization. Wine is not the same as booting a full Windows installation.",
            supportedFamilies = setOf(OperatingSystemFamily.WINDOWS),
        ),
        RuntimeEngineDescriptor(
            id = RuntimeEngineId.CHROMEOS_GUEST,
            displayName = "ChromeOS Engine",
            status = RuntimeEngineStatus.PLANNED,
            summary = "Future investigation; ChromeOS recovery images are not generic Android guest images.",
            supportedFamilies = setOf(OperatingSystemFamily.CHROMEOS),
        ),
    )

    val operatingSystems: List<OperatingSystemEntry> = listOf(
        OperatingSystemEntry("android-pixel", "Google Pixel software", OperatingSystemFamily.ANDROID, RuntimeEngineId.ONEOS_ANDROID_GUEST, "Google's Android builds."),
        OperatingSystemEntry("android-oneui", "Samsung One UI", OperatingSystemFamily.ANDROID, RuntimeEngineId.ONEOS_ANDROID_GUEST, "Samsung's Android-based interface and system software."),
        OperatingSystemEntry("android-coloros", "OPPO ColorOS", OperatingSystemFamily.ANDROID, RuntimeEngineId.ONEOS_ANDROID_GUEST, "OPPO's Android-based system software."),
        OperatingSystemEntry("android-hyperos", "Xiaomi HyperOS", OperatingSystemFamily.ANDROID, RuntimeEngineId.ONEOS_ANDROID_GUEST, "Xiaomi's Android-based system software."),
        OperatingSystemEntry("android-nothingos", "Nothing OS", OperatingSystemFamily.ANDROID, RuntimeEngineId.ONEOS_ANDROID_GUEST, "Nothing's Android-based system software."),
        OperatingSystemEntry("android-oxygenos", "OnePlus OxygenOS", OperatingSystemFamily.ANDROID, RuntimeEngineId.ONEOS_ANDROID_GUEST, "OnePlus' Android-based system software."),
        OperatingSystemEntry("android-lineageos", "LineageOS", OperatingSystemFamily.ANDROID, RuntimeEngineId.ONEOS_ANDROID_GUEST, "Community Android distribution."),
        OperatingSystemEntry("apple-ios", "iOS", OperatingSystemFamily.APPLE_MOBILE, RuntimeEngineId.IDROID_APPLE_MOBILE, "Apple mobile operating system. Firmware preparation and runtime compatibility are separate requirements.", "https://ipsw.me/"),
        OperatingSystemEntry("apple-ipados", "iPadOS", OperatingSystemFamily.APPLE_MOBILE, RuntimeEngineId.IDROID_APPLE_MOBILE, "Apple tablet operating system; shares the Apple mobile research engine, subject to version and device compatibility.", "https://ipsw.me/"),
        OperatingSystemEntry("apple-macos", "macOS", OperatingSystemFamily.APPLE_DESKTOP, RuntimeEngineId.APPLE_DESKTOP_VIRTUALIZATION, "Desktop Apple operating system; not currently offered for Android execution."),
        OperatingSystemEntry("microsoft-windows", "Windows", OperatingSystemFamily.WINDOWS, RuntimeEngineId.WINDOWS_COMPATIBILITY, "Desktop operating system; a compatibility layer is not a complete Windows virtual machine."),
        OperatingSystemEntry("linux-ubuntu", "Ubuntu", OperatingSystemFamily.LINUX, RuntimeEngineId.LINUX_GUEST, "Linux distribution."),
        OperatingSystemEntry("linux-debian", "Debian", OperatingSystemFamily.LINUX, RuntimeEngineId.LINUX_GUEST, "Linux distribution."),
        OperatingSystemEntry("linux-fedora", "Fedora", OperatingSystemFamily.LINUX, RuntimeEngineId.LINUX_GUEST, "Linux distribution."),
        OperatingSystemEntry("google-chromeos", "ChromeOS", OperatingSystemFamily.CHROMEOS, RuntimeEngineId.CHROMEOS_GUEST, "Google's desktop operating system; recovery images need a dedicated compatibility path."),
    )

    private val enginesById = engines.associateBy(RuntimeEngineDescriptor::id)
    private val systemsById = operatingSystems.associateBy(OperatingSystemEntry::id)

    fun engine(id: RuntimeEngineId): RuntimeEngineDescriptor? = enginesById[id]
    fun operatingSystem(id: String): OperatingSystemEntry? = systemsById[id]
    fun systemsFor(engineId: RuntimeEngineId): List<OperatingSystemEntry> =
        operatingSystems.filter { it.engineId == engineId }
}
