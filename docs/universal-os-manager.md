# OneOS Universal OS Manager — mobile-only architecture

## Scope

OneOS Universal OS Manager is limited to phone and tablet operating systems. Desktop operating systems such as Windows, macOS, desktop Linux and ChromeOS are out of scope.

The current implementation is a catalog/model layer only. It does not download, convert, install, virtualize or boot these systems.

## Mobile OS catalog and shared engines

| Mobile systems | Shared engine | State |
| --- | --- | --- |
| Pixel software, One UI, ColorOS, HyperOS, Nothing OS, OxygenOS, LineageOS | Existing OneOS Android guest workflow | Existing, limited to supported images, overlays, root and devices |
| iOS, iPadOS | iDroid / ikernel research integration | Research only; OneOS cannot boot iOS yet |
| HarmonyOS | Dedicated HarmonyOS research | Research only; edition, device and firmware support need investigation |
| KaiOS | KaiOS research | Research only; separate hardware and firmware support required |
| Sailfish OS, Ubuntu Touch, postmarketOS | Shared Linux mobile engine investigation | Planned; device-specific kernels, drivers and ports remain necessary |

Android skins and distributions are catalog entries, not separate kernel families. iOS and iPadOS share one Apple mobile engine descriptor, but firmware versions, device models and drivers may still require different preparation and compatibility rules. The Linux-based mobile systems can share infrastructure, but they are not automatically interchangeable.

## Catalog is not execution

A firmware index such as [IPSW.me](https://ipsw.me/) can help locate Apple firmware. It does not make an IPSW bootable on Android. Firmware acquisition, archive inspection, partition extraction, OS adaptation, runtime compatibility and boot are separate steps.

Likewise, changing an image extension or compressing it does not turn a vendor firmware into a compatible OneOS guest image. The existing OneOS Android image pipeline expects a gzip-compressed raw system image with pinned compressed and unpacked SHA-256 values and device-specific package sets.

## Runtime engine contract

The model in UniversalOs.kt is the source of truth for stable mobile OS IDs, OS families, shared engine IDs, implementation status and optional catalog/index URLs (not direct firmware download URLs).

Future modules must implement actual preparation and execution behind these descriptors. Compatibility must be checked against host ABI, memory, virtualization features, privileges, firmware version, device model and required drivers. A catalog entry is never proof that a system can run.

## Implementation stages

1. **Foundation:** mobile-only typed catalog, shared engine registry, explicit capability states and JVM tests.
2. **Catalog UI:** expose mobile systems without changing the existing OneOS home flow; label research/planned engines clearly.
3. **Android engine boundary:** isolate the current OneOS image workflow without changing its safety gates.
4. **Apple research module:** audit iDroid's source and GPL-3.0 obligations; determine supported firmware/device combinations before implementing boot.
5. **Linux mobile engine:** investigate a reusable runtime and device-port strategy; validate on physical hardware.
6. **HarmonyOS and KaiOS:** investigate their distinct firmware, hardware and licensing constraints before any implementation.

No engine should be marked operational until it has working code and repeatable tests on target physical devices.
