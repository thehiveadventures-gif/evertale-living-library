# EverTale: The Living Library

Every book is a world still being written.

Independent illustrated audiobook library for Android. Current update: 0.4.4. Original painted bookshelf and Author’s Desk, 12 genres including Children’s Books and custom shelves, persistent books and story bibles, immutable published chapters and alternate branches, modular free local author/artist connections, assisted imports, original offline Lilt neural narration, synchronized scene art, native background media controls, saved reading positions and ZIP backup/restore.

The default **Write my story** flow needs an internet connection and no setup: a free anonymous AI Horde author writes, a selected bundled voice records narration first, and its artist illustrates for full local publication. Saved narration is immediately listenable even when illustrations are pending. New stories use male Bruno by default; original female Lilt remains selectable. Optional local services and Perchance browser tools stay under advanced/other choices. [Provider research and limits](docs/PROVIDER_RESEARCH.md).

Shared Stories adds cooperative chapter exchange through portable single-book files, with contributor credits, safe return imports and separate branches for conflicting continuations. James Bardwell’s craft profile is the default, alongside eight researched historical author influences. [How sharing works](docs/COOPERATIVE_STORIES.md) · [Writing research](docs/WRITING_STYLE_RESEARCH.md)

The new default [novel workflow](docs/NOVEL_WORKFLOW.md) plans an opening around a viewpoint character, understandable action and immediate stakes, introduces people in context, and keeps future primer plans separate from what the reader already knows. Guided chapter revisions create a new edition; narration editions retain text/art while recording the other voice. Story deletion requires confirmation and safely detaches playback.

The new [shared writing pre-prompt](docs/MASTER_WRITING_PREPROMPT.md), based on [16 primary craft/research sources](docs/WRITING_RESEARCH.md), adds grounding, causal continuity, proportional characterization and actual preceding prose to every new opening, continuation and revision. No extra setup is needed. Completed chapters are preserved; community-model writing quality remains variable.

Genre blends send every selected genre to the writer while shelving solo books only under the first genre. The desk and book controls preserve the independent prose craft profile. New narration skips formatting asterisks; finished older recordings can use **Refresh narration** to create a same-voice edition with the original preserved. [Genre and speech behavior](docs/GENRE_BLENDS_AND_SPEECH.md).

Children’s Books is now a built-in shelf for both new and existing installations. Select it first to file a book there, and blend other genres for tone. [0.4.4 verification](docs/evidence/0.4.4/).

The fully illustrated three-scene welcome story **The Lanterns We Leave** is bundled with 2m48s of actual Lilt narration and plays immediately offline.

[Install and use](docs/INSTALL.md) · [Accurate release status and limits](docs/RELEASE_STATUS.md) · [Permanent recovery ledger](docs/RECOVERY_LEDGER.md) · [Independent pipeline](docs/AUTONOMOUS_PIPELINE.md)

## Build

Use Android SDK API35/build-tools35, JDK17+, Python3, and Eclipse ECJ3.38. Set `ANDROID_HOME` and `EVERTALE_BUILD_TOOLS` (directory containing ecj.jar). Run `python3 scripts/bootstrap_runtime.py` to recover the exact original Lilt voice from checksummed upstream releases and the preserved voice delta. Restore the owner’s private signing recovery kit, then run `python3 scripts/build.py --tests`. The build refuses to rotate an existing release signing identity. CI uses a separate explicitly labelled test certificate.

## Verification

Browser UI/bridge contract tests passed at 320, 390 and 768px. Native Android API35 emulator checks cover connectivity-disabled operation, including real offline Lilt synthesis, local publication, media controls, seek/scene selection, background playback, backups, branching and saved positions. A force-stop and cold reopen retained the published library and reading position. The 0.2 suite added independent-library chapter return/conflict/draft tests, story ZIP validation, read-only sharing and writing-profile persistence. CI installs the update over a pinned 0.4.2 build, including a shared story/profile, and compares the entire existing library manifest before and after. The 0.4 suite adds opening/continuation context, actual guided-revision prompt content and preserved originals, deletion/bookmark/position isolation, male synthesis and narration editions, and active-playback deletion checks. The 0.3 suite adds seven provider recovery contracts and a separate actual default online-production/offline-playback test. The 0.4.1 suite adds existing missing-art draft playback, audio-first preparation, refusal recovery and strict 0.4.0 update preservation. The 0.4.2 suite adds handoff persistence and malformed-result recovery; all 48 native checks, 12 host checks and three UI sizes passed. A real two-installment text trial completed, with remaining literary/metadata slips documented openly. [Current evidence](docs/evidence/0.4.2/). The 0.4.3 suite adds genre/order/exchange, exact real speech-input checks and old starred-draft repair. All 52 native,15 host and three UI sizes passed. [Latest evidence](docs/evidence/0.4.3/). Exact results and CI evidence are recorded in the recovery ledger.

Actual host anonymous public text and image generation/download were also tested at zero cost. Community queue availability and literary/art quality depend on serving models. Native and physical-device acceptance are reported separately. No paid API defaults or subscription-credit assumptions. Perchance is human browser/import only under its current terms.

No Catalyst Forge worker dependency. Existing apps are untouched. Stable Android package: `com.evertale.library`.
