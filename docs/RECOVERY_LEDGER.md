# EverTale: The Living Library — recovery ledger

Every book is a world still being written.

## Owner and scope
Independent Android APK for James Bardwell, Galaxy S26 / Android 17. ZERO additional expenditure. Preserve Lilt, Faith, ComicForge and Kindred. No Forge dependency. Approved autonomous implementation, verification and release, 2026-12-03.

Repository: https://github.com/thehiveadventures-gif/evertale-living-library
Bootstrap issue: https://github.com/thehiveadventures-gif/ComicForge-Studio/issues/2

## STARTED — 2026-12-03
- Read bootstrap ledger before implementation.
- Recovered original `Lilt_Reader_Project.zip`, Library `libfile_7eb3e10a1fd08191b18d782ac432d071` and actual APK `libfile_0fadcc06ff8c81919f78aec43319c8ce`.
- Lilt is native Java, sherpa-onnx 1.13.8 Kitten Nano 0.8 int8, modified Luna/Bella/Rosie speaker blend, not a cloud subscription. Source includes OfflineVoice, SpeechPlayer and ReadingText. Reuse offline engine and voice assets; replace temporary playback with durable chapter WAV and MediaSession service.
- Inspected ComicForge main 83f67e5: character vault, bible and episode prompts; no automatic art provider. Use continuity concepts without modifying app.
- Inspected Faith Conversation.kt: OpenAI-compatible model transport, Android Keystore; no free cloud endpoint assumed.
- Inspected Kindred branch feature/foundation-genesis-20261201 at 721d2c2: validated Nightmare loopback A1111 API on 127.0.0.1:8820 with bearer token, local portrait storage, and optional private LAN model. Reuse protocol, not device credentials.
- Perchance official terms (2026-07-18), section 3(5), prohibit automated access. No browser automation or undocumented endpoints. Assisted human browser generation + image import only. Terms permit generated-output use. Actual Perchance generation/download is not verified and must not be claimed.
- Created separate public repository. Linked it in bootstrap issue.
- Generated original library backdrop and three scene illustrations with built-in image tool for bundled welcome book. These are production assets, not proof of in-app image generation.

## Architecture
Native Java Android host with offline bundled WebView art interface. App-private AtomicFile manifests + content-hashed local media, durable checkpoints per scene. Original offline Lilt runtime recovered from APK; publication pre-renders narration to local audio and validates all media. Native foreground MediaSession service owns playback independently of WebView, persists position. Modular private LAN OpenAI-compatible story author, Nightmare/A1111 image adapter, manual structured-text and image import. No paid endpoints or embedded API credentials.

## Exact next actions
Implement source, compile using SDK API35 toolchain, run Android instrumented end-to-end tests including offline Lilt synthesis, export/restore, branch preservation, media seek/resume and publication failure recovery. Test physical Android17 separately. Preserve stable EverTale signing key privately; never publish Lilt signing files.
