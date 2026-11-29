# OneOS All Android — No-Root Virtual Machine Architecture

Status: design proposal / implementation not yet available.

This document defines the intended non-root path. It does not claim that a VM engine or any guest ROM currently boots from the OneOS app.

## Product rule

At startup, OneOS detects the capabilities it can actually use and selects one of two execution paths:

- **Native / privileged path:** keep the existing OneOS Samsung implementation and add other device-specific adapters only after validation. Root-only operations remain explicitly privileged.
- **No-root VM path:** when the host is not rooted (or privileged switching is unavailable), leave the stock Android installation untouched and manage a guest operating system inside a supported virtual-machine backend.

The VM path is not a fallback that flashes the host. It must never unlock the bootloader, write host boot/system/vendor partitions, or silently request root.

## Important distinction: VM versus container

The current `third_party/guest-runtime` contains a modified NeoZygisk/guest-injection runtime used by the existing privileged guest implementation. It is not, by itself, a hardware virtual machine and must not be presented as a no-root VM engine.

The new VM backend must have a separate interface and lifecycle. Do not route a no-root device into the existing root scripts or guest mount-namespace flow.

## Proposed components

- `:core:model`: device facts, ABI, Android API level, RAM/storage and compatibility result.
- `:core:device`: read-only host capability probes.
- New VM abstraction (initially a Kotlin interface in a dedicated core module): backend discovery, guest image validation, VM lifecycle and capability reporting.
- Backend adapters: use an Android-supported virtualization API only when the host exposes it to this app; evaluate a userspace emulator backend separately for devices without that API. A backend must report unsupported rather than pretending to start a guest.
- ROM Center: catalog metadata, import picker, downloads, checksum/signature verification, storage accounting and per-image compatibility.
- Existing UI: preserve the current OneOS screens and visual language. Add only the minimum controls/status required for guest management; no redesign.

## Guest image support

The ROM Center must distinguish image formats. A flashable recovery ZIP, OTA package, factory image, GSI, raw disk image and VM-specific image are not interchangeable.

An image may be booted only when a backend adapter explicitly supports its format, architecture, boot layout, kernel and required virtual devices. Do not extract a random ZIP and label it a bootable VM.

### Import

Allow the user to select a local image/package. Read it without modifying it, identify its format, calculate its digest and show a clear compatibility result before import.

### Download

A catalog entry must contain, at minimum:

- display name and OS/version;
- publisher and official source URL;
- licence/redistribution notes;
- CPU architecture and minimum host requirements;
- supported backend and guest image format;
- file size and expected SHA-256 (and signature metadata where available);
- whether the entry is a real bootable guest image or only a visual/profile preset.

Downloads must use the publisher's permitted distribution endpoint. Verify the digest before an image can be launched. Never scrape or redistribute proprietary firmware without permission.

### Presets and trademarks

LineageOS and CyanogenMod-derived images may be offered only when the exact image is built for a compatible VM target and its licence/source requirements are met. GrapheneOS images are device-specific and must not be treated as generic VM images.

Names such as Nothing OS, Xiaomi HyperOS, Pixel OS and One UI may appear as **catalogue labels or appearance profiles**, but that does not make their proprietary firmware available for redistribution or bootable in a VM. Until a legally distributable and technically compatible guest image exists, mark such entries as appearance/profile concepts, not downloadable ROMs. Do not imply that a theme/profile is the real vendor OS.

## Host compatibility and target devices

The first target list is a test matrix, not a support claim:

| Device | ABI / generation to verify | Intended role |
| --- | --- | --- |
| Realme 8 | ARM64; exact SoC, Android version and VM capabilities must be probed | First host development/test device; primary phone must not be used for destructive experiments |
| Google Pixel 8 | ARM64; AVF availability and app access must be checked on the actual build | Modern VM capability test |
| NVIDIA Shield Tablet K1 | ARM64-capable Tegra platform; legacy Android and backend support need verification | Legacy tablet test |
| Motorola Moto G (Peregrine) | ARM32-era Snapdragon platform; likely no modern hardware VM API | Legacy compatibility / graceful unsupported result |
| Motorola Moto E (Condor) | ARM32-era Snapdragon platform; likely no modern hardware VM API | Legacy compatibility / graceful unsupported result |

A device can be supported by the OneOS manager without being able to run a full Android VM. In that case, report which features work and why guest boot is unavailable.

Do not lower the app's minimum Android SDK or add legacy ABI binaries until dependencies, security, and build variants have been audited. Older devices may need a separate compatible app build; this is a later engineering task, not an assumed property.

## Runtime safety

- Guest images are untrusted input. Validate archive paths, sizes, digests and metadata; reject path traversal and decompression bombs.
- Store guest files in app-private storage or a user-selected document location with explicit access.
- Enforce disk, RAM, CPU and runtime limits; stop cleanly on thermal pressure or low battery.
- Keep host and guest data isolated. Do not expose host credentials, SMS, calls, sensors or files to the guest by default.
- Show a warning before large downloads and explain required free storage.
- No automatic flashing, bootloader unlock, partition writes or host reboot.
- A failed or unsupported VM launch must leave the stock host running.

## Implementation milestones

1. **Capability inventory:** add read-only host facts and a deterministic VM capability report; unit-test it without root.
2. **VM backend spike:** prove one minimal, legally distributable AOSP-derived guest boots on one supported modern test host. Do not integrate ROM downloads yet.
3. **Guest lifecycle:** create, start, stop, resume and delete a disposable guest with quotas and logs.
4. **ROM Center:** local import first, then signed/hashed catalogue downloads.
5. **Compatibility expansion:** test the Shield K1, Peregrine and Condor separately; unsupported hardware remains clearly unsupported.
6. **Preset catalogue:** add real images only when licensing and backend compatibility are confirmed; otherwise mark entries as appearance profiles.

## Non-goals for the first milestone

- Booting every Android ROM ZIP.
- Running a complete second Android on every device.
- Claiming GrapheneOS, Nothing OS, HyperOS or One UI firmware is universally virtualizable.
- Changing the current OneOS interface wholesale.
- Replacing or breaking the existing Samsung/root implementation.

## Acceptance criteria for milestone 1

- The app can identify host ABI, Android API level, available RAM/storage and whether an approved VM backend is exposed.
- No root permission is requested by the capability probe.
- The report differentiates `SUPPORTED`, `LIMITED` and `UNSUPPORTED` with a human-readable reason.
- Existing OneOS and OneOS Probe flavours continue to build and their current UI remains unchanged.
- Unit tests cover ARM32/ARM64 and missing/denied VM capability cases.
