# EverTale: The Living Library

Every book is a world still being written.

Independent illustrated audiobook library for Android. First installable test release: 0.1.0. Original painted bookshelf and Author’s Desk, 11 genres and custom shelves, persistent books and story bibles, immutable published chapters and alternate branches, modular free local author/artist connections, assisted imports, original offline Lilt neural narration, synchronized scene art, native background media controls, saved reading positions and ZIP backup/restore.

The fully illustrated three-scene welcome story **The Lanterns We Leave** is bundled with 2m48s of actual Lilt narration and plays immediately offline.

[Install and use](docs/INSTALL.md) · [Accurate release status and limits](docs/RELEASE_STATUS.md) · [Permanent recovery ledger](docs/RECOVERY_LEDGER.md) · [Independent pipeline](docs/AUTONOMOUS_PIPELINE.md)

## Build

Use Android SDK API35/build-tools35, JDK17+, Python3, and Eclipse ECJ3.38. Set `ANDROID_HOME` and `EVERTALE_BUILD_TOOLS` (directory containing ecj.jar). Run `python3 scripts/bootstrap_runtime.py` to recover the exact original Lilt voice from checksummed upstream releases and the preserved voice delta. Restore the owner’s private signing recovery kit, then run `python3 scripts/build.py --tests`. The build refuses to rotate an existing release signing identity. CI uses a separate explicitly labelled test certificate.

## Verification

Browser UI/bridge contract tests passed at 320, 390 and 768px. Twelve native Android API35 emulator checks passed with connectivity disabled, including real offline Lilt synthesis, local publication, media controls, seek/scene selection, background playback, backups, branching and saved positions. A force-stop and cold reopen retained the published library and reading position. Detailed evidence and CI wrapper results are recorded in the recovery ledger.

Actual host local-model inference was tested at zero cost. Production literary quality and the owner’s phone model/image connections are separate acceptance checks. No paid API defaults or subscription-credit assumptions. Perchance is human browser/import only under its current terms.

No Catalyst Forge worker dependency. Existing apps are untouched. Stable Android package: `com.evertale.library`.
