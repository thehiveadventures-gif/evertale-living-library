# EverTale 0.4.0 — accurate release status

This is the no-setup online production update of the independent Living Library app. It preserves all existing apps and uses no paid endpoint. See INSTALL.md for installation and provider setup.

## Included
- Automatic default writing and illustration using documented anonymous AI Horde APIs, followed by original Lilt narration and full local publication. No account, endpoint, token or local software required for the default. Internet and available free community capacity are required. Advanced local choices retain their saved configuration.
- Durable author operation/receipt/result checkpoints, safe resumption, generation-key chapter deduplication, saved incomplete writing, image receipts and explicit recovery for uncertain image submissions. Queue progress is visible.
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
Current release: all 36 native Android checks and strict 0.3-to-0.4 update preservation passed in run 47265825974. The actual default online pipeline generated text, three illustrations and narration, published complete local assets, and played offline with correct scene seeking. No AndroidRuntime crashes were reported. Final owner-signed APK and exact artifact metadata are recorded in docs/evidence/2026-12-04-0.4/release-artifact.json. Physical Galaxy S26/Android17 verification remains separate.

Extended browser UI/native-bridge contract tests passed at 320, 390 and 768 pixels, including art/text synchronization, controls, bookmarks, persistent creation, shared shelf isolation, manual chapter entry and recovery, author selection and original preservation. Real host Lilt synthesis produced 167.69 seconds of audible speech. Actual local llama.cpp/Qwen3-0.6B inference produced valid structured fiction at zero cost, but this small test model is weak at continuity; inference success is not a guarantee of literary quality. Story memory merging protects established physical descriptions and prior facts. Actual host public anonymous generation returned complete fiction JSON and a verified, visually inspected 512x768 painted illustration. See docs/evidence/2026-12-03-0.3/live-host-generation.json.

All 21 native Android integration checks passed in Actions run 47224134576 with offline operation verified. The actual 0.1-to-0.2 install-over test preserved the full library manifest, bookmarks and reading position; cold reopen also passed, with zero AndroidRuntime crashes. Detailed results are recorded in RECOVERY_LEDGER.md and docs/evidence/2026-12-03-0.2. Do not substitute a browser fixture or host synthesis result for native verification.

Physical Galaxy S26/Android17 installation, Bluetooth hardware behavior, device speech recognition and the phone's actual Nightmare/model connections need owner-device acceptance. The automatic default does not require phone credentials or installed author/image models. Optional phone-specific local integrations were not configured here. Native HTTP image-provider integration is implemented, but actual Nightmare image generation has not been verified here. Perchance generation/download remains a human device check because its terms bar bots/scripts.

Automatic default production uses a free community queue with variable waits and availability. It does not guarantee response times or unlimited capacity. Perchance remains a human browser option because external AI APIs/embeds are unsupported. Physical Galaxy S26/Android17 acceptance is distinct from emulator evidence; consult the recovery ledger for the observed 0.3 native end-to-end result.
