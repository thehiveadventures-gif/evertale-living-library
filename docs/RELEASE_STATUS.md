# EverTale 0.1.0 — accurate release status

This is the first installable test release of the independent Living Library app. It preserves all existing apps and uses no paid endpoint. See INSTALL.md for installation and provider setup.

## Included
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
Browser UI/native-bridge contract tests passed at 320, 390 and 768 pixels, including art/text synchronization, controls, bookmarks and persistent creation. Real host Lilt synthesis produced 167.69 seconds of audible speech. Actual local llama.cpp/Qwen3-0.6B inference produced valid structured fiction at zero cost, but this small test model is weak at continuity; inference success is not a guarantee of literary quality. Story memory merging protects established physical descriptions and prior facts.

Native Android emulator status is recorded in RECOVERY_LEDGER.md and docs/evidence. Do not substitute a browser fixture or host synthesis result for native verification.

Physical Galaxy S26/Android17 installation, Bluetooth hardware behavior, device speech recognition and the phone's actual Nightmare/model connections need owner-device acceptance. No phone credentials or installed models were available in this environment. Native HTTP image-provider integration is implemented, but actual Nightmare image generation has not been verified here. Perchance generation/download remains a human device check because its terms bar bots/scripts.

Automatic story and illustration production requires configured, genuinely free model/artist services. The app can use assisted imports without these connections. This is not a completed unattended production release on the owner's phone.
