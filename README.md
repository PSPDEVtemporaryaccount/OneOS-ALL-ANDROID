# OneOS — All Android

**A community development fork of [OneOS](https://github.com/fahadalijaved/OneOS), with the goal of expanding support beyond Samsung devices.**

[![Status: Experimental](https://img.shields.io/badge/status-experimental-orange)](https://github.com/PSPDEVtemporaryaccount/OneOS-ALL-ANDROID)
[![Platform: Android](https://img.shields.io/badge/platform-Android-green)](https://www.android.com/)
[![Based on: OneOS](https://img.shields.io/badge/based%20on-OneOS-blue)](https://github.com/fahadalijaved/OneOS)

> [!IMPORTANT]
> **This is an experimental development fork, not a finished universal Android solution.** Compatibility with non-Samsung devices is a development goal and must be implemented and tested device by device. Do not assume that a phone is supported just because it runs Android.

## Project goal

OneOS-ALL-ANDROID aims to evolve the original OneOS project so that its approach can eventually work across a wider range of Android manufacturers and devices.

The fork starts from the existing OneOS codebase. It does **not** replace the original project with a new implementation, and it does not intend to discard the Samsung-specific functionality that already exists.

The development priorities are:

- Preserve the existing OneOS application interface and user experience.
- Keep the existing Samsung implementation working while the project evolves.
- Separate shared functionality from manufacturer- and device-specific implementations.
- Introduce compatibility checks so unsupported configurations are rejected safely.
- Investigate support for other Android devices progressively, with real-device testing.

## Interface

**The current OneOS interface is intentionally preserved.**

This project is focused first on compatibility and internal architecture, not on redesigning the application. Existing screens, navigation, visual style and interaction patterns should remain familiar. Any future interface change must be necessary for a new capability and must not be a gratuitous redesign.

## Compatibility strategy

Android devices differ in their kernels, vendor services, partition layouts, security policies, boot processes and available root solutions. A single method cannot be safely assumed to work on every device.

The project is therefore intended to grow through dedicated compatibility layers:

| Area | Direction |
| --- | --- |
| Samsung | Preserve and maintain the existing OneOS implementation. |
| Other manufacturers | Add support progressively, only after device-specific investigation and testing. |
| Shared core | Move genuinely common logic into reusable components where this can be done without breaking existing devices. |
| Compatibility checks | Detect device and system characteristics before offering an operation. |
| Rooted devices | Explore the fullest functionality where the required privileges and device support exist. |
| Non-rooted devices | Use a separate virtual-machine path when a compatible backend is actually available. |

### Root and non-root modes

The long-term direction is a hybrid approach:

- **Native / privileged mode:** intended for features that require privileged system access. Requirements and supported root providers will depend on the device and implementation.
- **No-root VM mode:** keeps the stock Android host intact and manages a guest OS inside a supported virtual-machine backend. It does not provide the same host-level switching capabilities as privileged mode.

These are development objectives, not claims that both modes are already available. See the [No-Root VM architecture](docs/no-root-vm-architecture.md) for the design, constraints and implementation milestones.

### Parallel environments

The project aims to explore running a second Android environment alongside the device's existing system, while keeping the original system available.

“Parallel” does not necessarily mean that both systems are fully active at the same time. The actual behaviour will depend on the implementation, device capabilities and security restrictions.

## Current status

The original OneOS implementation is designed around rooted Samsung devices and Samsung's One UI environment. This fork inherits that codebase.

At this stage:

- The original Samsung-oriented code remains the starting point.
- The application interface is to be preserved.
- Broader manufacturer support is a gradual development objective.
- The no-root VM path is at the architecture/design stage; no universal guest boot support is claimed.
- No universal device compatibility is claimed.
- A device or Android version should only be described as supported after the relevant implementation and tests exist.

Check the repository's code, documentation and release notes for the actual state of each feature. A planned feature is not the same as a working feature.

## Safety notice

OneOS interacts with low-level Android components and may require root access. Incorrect system operations can cause data loss, boot failures or a device that needs to be restored.

- Do not test experimental builds on a primary device.
- Back up important data before any system-level experiment.
- Do not bypass compatibility warnings.
- Only test on devices you own or are explicitly authorised to modify.
- Never assume that a build made for one device is safe on another.

This fork is provided for development and research. It is not endorsed by Samsung, Google or other device manufacturers.

## Building

The Android application is located in `app-android/`.

The upstream build instructions currently specify:

- JDK 21
- Android SDK with platform `android-37`
- Android Gradle project and wrapper in `app-android/`

For example:

```sh
cd app-android
./gradlew assembleProbeDebug
./gradlew test
```

The full OneOS app may require generated overlay package sets that are not included in the repository. Consult [app-android/README.md](app-android/README.md) and the existing build documentation before attempting a full build.

## Relationship with the original project

This repository is a fork of [OneOS by Fahad Ali Javed](https://github.com/fahadalijaved/OneOS).

The original project and its contributors remain credited. This fork does not claim authorship of the upstream OneOS implementation. Existing third-party components and files retain their applicable licences and notices.

Please read [LICENSE](LICENSE), [NOTICE](NOTICE) and [CREDITS.md](CREDITS.md) before redistributing code. Contributions from other projects may have additional licence conditions.

## Roadmap

The broad development direction is:

1. Keep the existing Samsung experience intact.
2. Audit and isolate device-specific assumptions in the inherited code.
3. Define a shared core and clear device compatibility boundaries.
4. Implement a read-only host and VM capability report.
5. Prove a minimal guest boot on one supported non-root host before adding ROM downloads.
6. Add one non-Samsung device family at a time, with safe checks and documented test results.
7. Expand device coverage only when real testing supports the claim.

The roadmap may change as technical limitations are discovered. Stability and data safety take priority over the number of devices listed as compatible.

## Credits

- **Fahad Ali Javed** — original OneOS project and upstream implementation: https://github.com/fahadalijaved/OneOS
- **WeWaffles** — [OneLineage](https://github.com/WeWaffles/OneLineage), an upstream foundation acknowledged by the original project.
- **MysticGSI** — [MysticGSI](https://github.com/MysticGSI/mysticgsi), used by the original project for guest system images.
- All original OneOS contributors and third-party projects listed in [CREDITS.md](CREDITS.md).

---

**OneOS-ALL-ANDROID is a work in progress.** The goal is broader Android support while preserving the OneOS experience—not to promise compatibility before it has been built and tested.
