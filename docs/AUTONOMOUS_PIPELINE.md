# Independent production pipeline

Read RECOVERY_LEDGER.md and ACTIVE_EXECUTION.json before any work. Inspect git status and previous evidence. Never reset existing user data or rotate signing identity.

1. Recover Lilt runtime from original APK or run the pinned upstream bootstrap; inspect licenses. Keep all signing material outside git.
2. Implement in this separate repository. Production and playback are separate. Checkpoint a new book immediately; save each generated scene image and audio clip before proceeding. Interrupted jobs become resumable, never published automatically with missing assets.
3. Test model and image adapters with contract fixtures and label that evidence honestly. Only actual live provider outputs establish real generation. Do not treat mocks or bundled artwork as provider evidence.
4. Publish only after text, cover, all illustrations, audio and valid scene durations are local and verified. Keep previous chapters immutable. Continuation carries a bible snapshot and summaries; alternate/regenerated chapters get separate IDs and parent links.
5. Compile, run host and emulator checks. Disable network for published playback, kill process and resume. Test seek, chapter navigation, export/restore and corrupted assets. Label device-specific checks pending.
6. Record commit, commands, artifacts, hashes and exact next step. Save signed APK and private signing recovery to durable files. Commit source and evidence via GitHub tools. Public GitHub Actions runner only; no paid compute or cloud API assumptions.
7. Release with explicit completed/outstanding capabilities. Do not describe an assisted creation pipeline as unattended AI generation. Do not claim physical-device verification from emulator results.

Perchance: human browser workflow only because official terms forbid bots/scripts. App copies prompts and launches normal browser. Human saves image and imports using Android document picker. No scraping or access-control workarounds.


Cooperation update: read COOPERATIVE_STORIES.md and WRITING_STYLE_RESEARCH.md. Never merge a changed chapter over published or unfinished local history; keep a shared branch. Exchange only the selected book and referenced assets. Use the Android grant-based read-only provider for share sheets. Research profiles are craft instructions, not model training or a claim of literary fidelity. Build pinned previous release with CI-only signing, install it, seed bookmarks/position, then apply 0.2 with `adb install -r` and compare manifests. The owner's release certificate is verified separately; do not upload signing keys to Actions.
