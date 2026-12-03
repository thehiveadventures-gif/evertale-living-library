# EverTale: The Living Library

Every book is a world still being written.

Independent illustrated audiobook library for Android. Current update: 0.3.0. Original painted bookshelf and Author’s Desk, 11 genres and custom shelves, persistent books and story bibles, immutable published chapters and alternate branches, modular free local author/artist connections, assisted imports, original offline Lilt neural narration, synchronized scene art, native background media controls, saved reading positions and ZIP backup/restore.

The default **Write my story** flow needs an internet connection and no setup: a free anonymous AI Horde author writes, its artist illustrates, and original Lilt narrates before local offline publication. Optional local services and Perchance browser tools stay under advanced/other choices. [Provider research and limits](docs/PROVIDER_RESEARCH.md).

Shared Stories adds cooperative chapter exchange through portable single-book files, with contributor credits, safe return imports and separate branches for conflicting continuations. James Bardwell’s craft profile is the default, alongside eight researched historical author influences. [How sharing works](docs/COOPERATIVE_STORIES.md) · [Writing research](docs/WRITING_STYLE_RESEARCH.md)

The fully illustrated three-scene welcome story **The Lanterns We Leave** is bundled with 2m48s of actual Lilt narration and plays immediately offline.

[Install and use](docs/INSTALL.md) · [Accurate release status and limits](docs/RELEASE_STATUS.md) · [Permanent recovery ledger](docs/RECOVERY_LEDGER.md) · [Independent pipeline](docs/AUTONOMOUS_PIPELINE.md)

## Build

Use Android SDK API35/build-tools35, JDK17+, Python3, and Eclipse ECJ3.38. Set `ANDROID_HOME` and `EVERTALE_BUILD_TOOLS` (directory containing ecj.jar). Run `python3 scripts/bootstrap_runtime.py` to recover the exact original Lilt voice from checksummed upstream releases and the preserved voice delta. Restore the owner’s private signing recovery kit, then run `python3 scripts/build.py --tests`. The build refuses to rotate an existing release signing identity. CI uses a separate explicitly labelled test certificate.

## Verification

Browser UI/bridge contract tests passed at 320, 390 and 768px. Native Android API35 emulator checks cover connectivity-disabled operation, including real offline Lilt synthesis, local publication, media controls, seek/scene selection, background playback, backups, branching and saved positions. A force-stop and cold reopen retained the published library and reading position. The 0.2 suite added independent-library chapter return/conflict/draft tests, story ZIP validation, read-only sharing and writing-profile persistence. CI also installs the update over a pinned 0.2 build, including a shared story/profile and verifies the library is unchanged. The 0.3 suite adds seven provider recovery contracts and a separate actual default online-production/offline-playback test. Exact results and CI evidence are recorded in the recovery ledger.

Actual host anonymous public text and image generation/download were also tested at zero cost. Community queue availability and literary/art quality depend on serving models. Native and physical-device acceptance are reported separately. No paid API defaults or subscription-credit assumptions. Perchance is human browser/import only under its current terms.

No Catalyst Forge worker dependency. Existing apps are untouched. Stable Android package: `com.evertale.library`.
