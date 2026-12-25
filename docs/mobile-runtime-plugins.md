# Mobile runtime plugin architecture

This is the first plugin contract for the mobile-only Universal OS Manager.

## What is implemented

- `MobileRuntimePlugin` is the contract implemented by a runtime module.
- `MobileRuntimePluginRegistry` registers explicitly supplied plugins by engine ID.
- An OS entry resolves to the plugin for its shared engine. For example, iOS and iPadOS resolve to the same Apple Mobile engine slot.
- Duplicate plugins for one engine are rejected.
- Compatibility results distinguish compatible, incompatible and needs-research outcomes. Unknown compatibility must never be treated as compatible.
- Plugin capabilities are explicit; the catalog does not imply that a plugin can inspect, prepare or launch anything.

## What is not implemented

There are currently no production runtime plugin implementations registered by this change. In particular:

- The OneOS Android guest workflow has not yet been wrapped by this plugin contract.
- The iDroid/ikernel source reference is not an iOS runtime plugin and does not make iOS bootable.
- HarmonyOS, KaiOS and Linux-mobile engines remain research/planned work.
- This contract does not download, extract, modify, install or boot firmware.

## Next integration steps

1. Wrap the existing Android guest validation/preparation flow in an Android runtime plugin without changing its safety gates.
2. Audit iDroid's build system, supported Apple devices, kernel interfaces and licensing before writing an Apple plugin.
3. Add a plugin only after its compatibility checks have real implementation and tests.
4. Connect registered plugins to a dedicated mobile OS catalog screen. Show unregistered engines as unavailable, not as install buttons.
5. Add device-level integration tests before enabling any preparation or launch capability.

All operating systems in this manager are mobile phone/tablet systems only.
