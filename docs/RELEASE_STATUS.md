# EverTale 0.2.0 — accurate release status

This is the cooperative storytelling update of the independent Living Library app. It preserves all existing apps and uses no paid endpoint. See INSTALL.md for installation and provider setup.

## Included
- Separate Shared Stories shelf; cooperative copies preserve solo originals. Android sharing/save/import of one-book files with local assets, contributor credits, safe chapter appends, deduplication and conflict branches. Saved drafts can be exchanged. This is file-based turn-taking; no hosted account or live sync.
- James Bardwell’s default craft profile from approved writing and dialogue guidance, plus eight historical author influences with source links. Choice at the desk, in chapter direction/import, and per book; profile snapshots preserve each chapter’s setting. These guide automatic/copyable prompts. Existing text is retained as written.
- Original richly painted library and writing desk; 11 genre shelves and custom genres.
- Individual books, covers, synopsis, story memory, character identities, chapter history and alternate branches.
- Author brief generation; text/structured chapter import; speech instruction via Android voice input.
- Private LAN OpenAI-compatible author and Nightmare/A1111 artist adapters, encrypted tokens, stable scene seeds and prompts.
- Perchance assisted human browser + image import. No prohibited automation or undocumented service calls.
- Original bundled Lilt neural voice. Newly created chapters render real narration to local files before publication. The three-scene welcome chapter is fully pre-rendered for immediate offline listening.
- Native background audio, MediaSession, play/pause, seek, 15-second skips, chapter navigation, speed, sleep timer, saved positions, manual bookmarks, synchronized scene art and optional text, immersive mode.
- Atomic manifests and publication checks; drafts retain completed assets; interrupted voice changes and damaged audio resume per scene.
- Portable ZIP export/restore including stories, media and bookmarks; restores preserve existing books.

## Evidence and limits
Extended browser UI/native-bridge contract tests passed at 320, 390 and 768 pixels, including art/text synchronization, controls, bookmarks, persistent creation, shared shelf isolation, manual chapter entry and recovery, author selection and original preservation. Real host Lilt synthesis produced 167.69 seconds of audible speech. Actual local llama.cpp/Qwen3-0.6B inference produced valid structured fiction at zero cost, but this small test model is weak at continuity; inference success is not a guarantee of literary quality. Story memory merging protects established physical descriptions and prior facts.

All 21 native Android integration checks passed in Actions run 47224134576 with offline operation verified. The actual 0.1-to-0.2 install-over test preserved the full library manifest, bookmarks and reading position; cold reopen also passed, with zero AndroidRuntime crashes. Detailed results are recorded in RECOVERY_LEDGER.md and docs/evidence/2026-12-03-0.2. Do not substitute a browser fixture or host synthesis result for native verification.

Physical Galaxy S26/Android17 installation, Bluetooth hardware behavior, device speech recognition and the phone's actual Nightmare/model connections need owner-device acceptance. No phone credentials or installed models were available in this environment. Native HTTP image-provider integration is implemented, but actual Nightmare image generation has not been verified here. Perchance generation/download remains a human device check because its terms bar bots/scripts.

Automatic story and illustration production requires configured, genuinely free model/artist services. The app can use assisted imports without these connections. This is not a completed unattended production release on the owner's phone.
