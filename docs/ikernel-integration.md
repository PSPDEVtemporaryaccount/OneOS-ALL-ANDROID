# iDroid ikernel source

OneOS tracks the upstream iDroid source as a Git submodule at `third_party/idroid`.
The actual compatibility kernel is in `third_party/idroid/kernel/`.

- Upstream: https://github.com/tiann/iDroid
- Pinned upstream commit: `3b16fdf461757a06dde5b42b8eaf9de90f466d6d`
- Upstream license: GNU GPL-3.0-or-later (see the submodule's `LICENSE`).
- The pinned upstream tree contains 141 files under `kernel/`.

## Important boundaries

This is a source import/reference only. It does not integrate ikernel into the OneOS APK,
does not build it, and does not boot iOS or iPadOS. The iDroid project has a larger
build and runtime around the kernel (firmware preparation, Android native integration,
guest components and supporting tools); copying only isolated kernel files would omit
important dependencies.

OneOS's existing Apache-2.0 project license remains in place for OneOS-owned files.
The iDroid submodule remains a separate upstream GPL-3.0-or-later project with its
copyright and license notices intact. Any future combined distribution or linking
must be reviewed for GPL-3.0 compliance before release.

Do not place Apple firmware, decrypted firmware contents, keys, certificates, or
extracted proprietary binaries in this repository. iDroid's own contribution rules
also prohibit importing code copied from Apple's APSL-licensed open-source projects.

## Updating the pinned source

The submodule is intentionally pinned to a specific upstream commit for reproducibility.
A future update should change the gitlink only after reviewing upstream changes,
license notices, required dependencies, and build compatibility.
