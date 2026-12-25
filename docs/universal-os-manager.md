# OneOS Universal Mobile OS Manager — architecture foundation

## Scope

This project targets **phone and tablet operating systems only**. Desktop operating systems such as Windows, macOS and desktop ChromeOS are explicitly out of scope.

The first implementation is a model/catalog layer. It describes mobile operating systems, shared runtime engines and their actual implementation status. It does not download firmware, unpack vendor packages, install a guest, or start another operating system.

## Shared engines, not one kernel per brand

| Mobile systems | Shared engine | Current state |
| --- | --- | --- |
| Pixel Android, One UI, ColorOS, HyperOS, Nothing OS, OxygenOS, LineageOS | Existing OneOS Android guest workflow | Existing, limited to this repository's tested images, overlays, root and device requirements |
| iOS, iPadOS | iDroid / ikernel research integration | Research only; OneOS does not currently boot iOS |
| Ubuntu Touch, postmarketOS, Sailfish OS | Mobile Linux engine | Planned; individual phone ports still need device-specific kernels and drivers |
| HarmonyOS | HarmonyOS compatibility research | Research only; compatibility differs by OS generation and device |
| KaiOS | KaiOS runtime research | Planned |

Android vendor skins and ROMs are catalog entries, not separate kernel families. iOS and iPadOS share one Apple mobile engine descriptor, but firmware versions, device models and drivers may still require different preparation and compatibility rules. Mobile Linux distributions can share management/runtime components, but they do not magically share one universal phone kernel.

## Firmware source is not an execution engine

[IPSW.me](https://ipsw.me/) can help locate Apple firmware. It does not make an IPSW bootable on Android. Firmware acquisition, archive inspection, partition extraction, OS adaptation, runtime compatibility and boot are separate steps.

Likewise, changing an image's extension or compressing it does not turn vendor firmware into a compatible OneOS guest image. The existing OneOS Android image pipeline expects a gzip-compressed raw system image with pinned compressed and unpacked SHA-256 values and device-specific package sets.

## Runtime model

The model in `UniversalOs.kt` is the source of truth for stable mobile OS IDs, families, shared engine IDs, implementation status and optional catalog/index URLs (not direct firmware download URLs).

Future modules must implement actual preparation and execution behind these descriptors. Compatibility must be checked against host ABI, memory, virtualization features, privileges, firmware version, phone model and required drivers. A catalog entry must never be treated as proof that an OS can run.

## Implementation stages

1. **Foundation:** typed mobile-only catalog, shared engine registry, explicit capability states and JVM tests.
2. **Catalog UI:** expose mobile systems without changing the existing OneOS home flow; label planned/research engines clearly.
3. **Android engine boundary:** isolate the current OneOS image workflow behind an adapter without changing its safety gates.
4. **Apple research module:** audit iDroid's source and GPL-3.0 obligations; determine supported firmware/device combinations before implementing any boot action.
5. **Mobile Linux engine:** select a real Android-compatible runtime and validate it on physical phones. Keep per-device kernel/driver requirements explicit.
6. **HarmonyOS and KaiOS:** investigate each separately; do not pretend they are interchangeable with Android images.

No stage should be marked complete until it has working code and repeatable tests on target hardware.
