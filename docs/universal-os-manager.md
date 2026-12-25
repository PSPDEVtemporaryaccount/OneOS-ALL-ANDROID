# OneOS Universal OS Manager — architecture foundation

## Goal

Add a catalog and a modular runtime architecture without replacing the existing OneOS Android application or claiming that unsupported systems can already boot.

The first implementation is deliberately a **model layer only**. It describes operating systems, shared runtime engines and their real implementation status. It does not download firmware, unpack vendor packages, install a guest, or start another operating system.

## One engine per compatible OS family

An engine is shared by systems that use a compatible execution model. It is not necessary to create one engine for every brand or distribution.

| Catalog entries | Shared engine | Current state |
| --- | --- | --- |
| Pixel software, One UI, ColorOS, HyperOS, Nothing OS, OxygenOS, LineageOS | Existing OneOS Android guest workflow | Existing, limited to the repository's tested images, overlays, root and device requirements |
| iOS, iPadOS | iDroid / ikernel research integration | Research only; no iOS boot in OneOS |
| Ubuntu, Debian, Fedora | Linux guest engine | Planned |
| Windows | Compatibility and/or virtualization investigation | Planned; Wine alone is not a full Windows VM |
| ChromeOS | Dedicated ChromeOS compatibility path | Planned |
| macOS | No Android runtime offered | Unsupported in this project until platform and licensing constraints are resolved |

Android vendor interfaces are catalog entries, not separate kernel families. iOS and iPadOS share one Apple mobile engine descriptor, although firmware versions, device models and drivers may still require different preparation and compatibility rules.

## Important distinction: catalog versus execution

A firmware index such as [IPSW.me](https://ipsw.me/) can help locate Apple firmware. It does not make an IPSW bootable on Android. Firmware acquisition, archive inspection, partition extraction, OS adaptation, runtime compatibility and boot are separate steps.

Likewise, changing an image's extension or compressing it does not turn a vendor firmware into a compatible OneOS guest image. The existing OneOS Android image pipeline expects a gzip-compressed raw system image with pinned compressed and unpacked SHA-256 values and device-specific package sets.

## Runtime engine contract

The model in UniversalOs.kt is the source of truth for stable operating-system IDs, OS families, shared engine IDs, implementation status and optional catalog/index URLs (not direct firmware download URLs).

Future modules must implement actual preparation and execution behind these descriptors. They must report compatibility based on host ABI, memory, virtualization features, privileges, firmware version, device model and required drivers. A catalog entry must never be treated as proof that a system can run.

## Implementation stages

1. **Foundation (this change):** typed catalog, shared engine registry, explicit capability states and JVM tests.
2. **Catalog UI:** expose the catalog without changing the existing OneOS home flow; label planned/research engines clearly.
3. **Android engine boundary:** isolate the current OneOS image workflow behind an adapter without changing its safety gates.
4. **Apple research module:** audit iDroid's source and GPL-3.0 obligations; determine supported firmware/device combinations before implementing any boot action.
5. **Linux engine:** select a real Android-compatible runtime and validate it on physical devices.
6. **Windows/ChromeOS:** investigate separately; do not conflate compatibility layers with full OS virtualization.

No later stage should be marked complete until it has working code and repeatable tests on the target hardware.
