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

## COMMITTED / VERIFIED — first implementation
- Source 866bf9f and original painted art 9ba2f43 pushed to independent repo.
- APK compiles and passes stable certificate / 16KB ZIP alignment verification.
- UI integration at widths 320, 390, 768 passed: bookshelf routing, scene audio-position contract, art/text auto switching, immersive mode, bookmarks, speed, sleep timer, saved creation and HTML escaping. Evidence is a browser/native-bridge fixture, not native Android or provider proof.
- Real local model inference: llama.cpp b7404 + official Qwen3-0.6B Q8_0 generated a valid three-scene chapter in 36 seconds, no paid API. This tiny test model is weak at narrative continuity; successful inference does not establish production story quality. See tests/output/live-author-evidence.json.
- Real offline Lilt synthesis: original model and exact original voices.bin, sherpa-onnx 1.13.8, 3 scenes totaling 167.69 seconds. Nonzero PCM verified. Welcome audio pre-rendered into app as AAC for immediate offline listening. This host evidence is distinct from native Android testing.
- Local emulator could not become usable under execution sandbox IPC restrictions. Do not claim native tests passed. Public GitHub Actions Android emulator pipeline prepared as the authorized independent route.
- Exact original voice reproduced from upstream Kitten archive plus checksummed XOR delta. Pinned upstream runtime bootstrap avoids storing a huge binary dependency in git.
- Stable private signing recovery saved: EverTale-Signing-Recovery.zip, Library libfile_b77a97fc448c8191b8f5511bd382dfb8. Never commit private signing files.

**Next:** push runtime bootstrap + tests + bundled audio, inspect GitHub Actions results, repair actual failures, package verified stable-key APK, save durable downloadable artifact and report native/physical/provider limits accurately.

## VERIFIED — native Android checks, 2026-12-03
Source runtime verified at 64844e0; test-output path correction at 8297cf3. Public GitHub Android API35 x86_64 emulator executed **12 checks with zero failures**, with airplane mode enabled and Wi-Fi/data disabled. Evidence: docs/evidence/2026-12-03/native-android.json. The runner’s first collector incorrectly read external files through run-as; all runtime checks had already passed. Reading the internal library manifest after force-stop and cold reopen independently verified saved position 59052ms and published chapters. Corrected collector writes test evidence to app-private files. Final wrapper rerun: https://github.com/thehiveadventures-gif/evertale-living-library/actions/runs/47210326172 .

Passed: real Lilt PCM generation; endpoint validation; protected character appearance and prior facts; offline publication/media verification; incomplete publication blocking; completed-asset recovery; branch preservation; export/restore and corrupt ZIP rejection; native background audio/seek/automatic scene selection; MediaSession pause/resume; Activity recreation; welcome audio export. Separate browser UI tests passed at 3 widths. Arm64 native ELF LOAD alignment is 0x4000 (16KB); APK ZIP alignment and release signature pass.

## DELIVERABLE — 0.1.0 first test release
- Package com.evertale.library, versionCode 1; preserves all other applications.
- Stable signing certificate SHA256: 83f5c970eba51e018c51379d795f2a93fd2ba6d79dd8321a1aae3111899661e7. Private recovery remains in EverTale-Signing-Recovery.zip (Library libfile_b77a97fc448c8191b8f5511bd382dfb8).
- Final APK: EverTale-0.1.0.apk, persistent Library libfile_4287cc6fcd5c819183efaed7e13e87a3.
- Final artifact metadata and checksum: docs/evidence/2026-12-03/release-artifact.json.
- Illustrated welcome chapter is bundled with actual pre-rendered offline narration; new chapters use the original Lilt engine.
- **Not a completed unattended production release:** phone author/image services are not configured from here; actual Nightmare image generation and physical Galaxy S26/Android17/Bluetooth acceptance remain. Do not claim Perchance generation/download was tested.
- Next owner-device action: install the delivered APK and listen to The Lanterns We Leave; connect the existing free author/image services or use assisted imports. Next development action: verify an actual automatically generated/illustrated continuation on the owner’s configured providers, test speech/Bluetooth on the S26, and address owner feedback. No additional expenditure authorized.

## FINAL VERIFIED CHECKPOINT
GitHub Actions run 47210326172 completed SUCCESS for source 8297cf3. All 12 native checks passed again; fixed collector saved evidence, native screenshot and real generated voice WAV. The same run verified force-stop/cold-reopen persistence. No AndroidRuntime crashes were reported. Owner-signed delivered APK remains SHA256 ce66dedff02d7ce38f2855005585a614585c7e6a3fa463672b3137e6a313ee71. Source, evidence, stable signing recovery and downloadable APK are durable. Phone/provider acceptance limits above remain accurate.

## STARTED — 0.2 cooperation and writing profiles
Owner accepted 0.1.0 presentation and requested (1) cooperative chapter exchange on a separate Shared Stories shelf, (2) selectable researched author influences for future writing, and (3) James Bardwell's own writing style packaged as the default. Preserve originals, published history, all existing artwork and stable signing identity. No additional cost or server dependency.

Plan: portable single-book .evertale bundles with local illustrations/audio, Android share sheet and import/open-with; stable project/chapter ancestry, pen-name credits, append compatible returns, retain divergent work as separate branches. Exclude other books, bookmarks and provider credentials. Built-in researched historical-author craft profiles plus James's default, derived from the approved Second Hollow opening and Last Shift dialogue standard. Do not package manuscript text or private personal facts. Style selections affect future chapters and stay with their chapter snapshots. Verify two-party return, conflicting branches, malformed bundles, asset hashes, upgrade preservation and style prompt propagation; build stable-key 0.2.0 APK.

## IMPLEMENTED — 0.2 verification checkpoint
- Separate Shared Stories shelf, original-preserving shared copies, new shared books, pen-name chapter credits, Android read-only share provider, save/import/open story files.
- Single-book content-addressed bundles carry text/bible/art/audio/drafts and style snapshots, excluding other books/bookmarks/provider settings. Compatible returns append; duplicates and older editions are idempotent; divergent work gets a separate shared path. Incoming ZIP paths, hashes, illustration bounds and published audio/timing are validated before manifest merge.
- Nine bundled writing profiles: James Bardwell default plus Shelley, Austen, Dostoevsky, Wells, Doyle, Poe, Kafka and Voltaire. Source reading and scope recorded in WRITING_STYLE_RESEARCH.md. Automatic and copied author prompts use all craft fields; changing a book's profile preserves existing chapters. No manuscript or private personal facts packaged.
- Native app/test APK compilation passed. Extended UI/bridge contracts passed at 320/390/768: shared shelves, write/save chapter, unsaved text/style recovery, choosing profiles, original preservation, plus prior playback/scene/navigation controls.
- Added nine native integration checks using independent app-private libraries and actual offline bundles. Added real pinned 0.1.0 → 0.2.0 install-over test with one CI signing identity; release certificate remains separately protected. Native runtime/upgrade results are pending CI; do not claim they passed yet.
- Exact next action: inspect the Actions run for this implementation commit, fix actual failures, curate evidence, rebuild stable-owner-key APK, verify certificate/hash/alignment, save deliverable, update this ledger and bootstrap issue.

## VERIFIED / DELIVERED — 0.2 cooperation and writing influences
- Implementation source **92bd1be41ee329a46e4ec1d1506196088ea0591c**. [Android Actions run 47224134576](https://github.com/thehiveadventures-gif/evertale-living-library/actions/runs/47224134576) completed SUCCESS. All **21 native checks passed**, connectivity disabled for offline tests. Native evidence: docs/evidence/2026-12-03-0.2/native-android.json.
- Two independent private libraries exchanged actual locally illustrated/narrated editions, added and returned a chapter with pen-name/style credits, rejected damaged/path-traversal bundles, deduplicated repeat/old editions, preserved solo originals and local drafts, and retained concurrent/changed histories as separate shared branches. Android read-only content URI/grant and default/selected writing-profile prompt snapshots passed. Prior Lilt/publication/background/MediaSession/backup/seek/recovery tests also passed.
- Pinned 0.1.0 built and installed under the same ephemeral CI test key as 0.2; `adb install -r` preserved its complete manifest, saved position 2357ms and bookmark. Subsequent force-stop/cold-reopen retained position 59024ms. Zero AndroidRuntime crashes. Upgrade evidence is separate from release-key verification.
- UI/bridge tests passed at 320, 390 and 768px including manual chapter text/influence recovery, shared shelf isolation and original preservation. These are browser fixtures, not proof of human message delivery or model literary quality.
- Owner-signed APK **EverTale-0.2.0.apk**, 55,795,398 bytes, SHA256 **35ca2ba14d273b349925c97638a8815123e0800c1ca6430d8276e1325d1abef8**. Stable certificate unchanged: **83f5c970eba51e018c51379d795f2a93fd2ba6d79dd8321a1aae3111899661e7**. Signature and 16KB ZIP alignment verified. All nine writing profiles and existing painted artwork/welcome narration verified inside APK.
- Durable download: Library **libfile_4391005aeef081919b5a5d8060c36f56**, EverTale-0.2.0.apk. Metadata: docs/evidence/2026-12-03-0.2/release-artifact.json. Signing recovery remains the original private kit; no private keys sent to GitHub or Actions. Additional expenditure **$0**.
- Included: Shared Stories, share/save/import story files, contributor credits, return appends/conflict branches, saved draft exchange, James Bardwell default craft profile, eight historical influences and source notes, future-chapter style selection. Existing chapters/art/narration are preserved. Sharing is portable turn-taking; no accounts or live hosted synchronization. Raw manuscripts and personal facts are not packaged.
- Limits: real-person attachment transport and Galaxy S26/Android17 acceptance for this update require device use. No claim of automatic arbitrary-author research or subjective literary fidelity. Existing model/Nightmare setup and Perchance human-only limits remain.
- Exact next action: install this APK over the existing EverTale without uninstalling; select a pen name, share a cooperative copy, have another 0.2 installation write or generate a chapter and send it back, then import. Evaluate future author output using James/default or another influence. Resume development from this ledger and ACTIVE_EXECUTION.json; address actual owner feedback.

## STARTED — 0.3 no-setup production
Owner reports local endpoint/token screens are confusing and wants Write to automatically write and illustrate with zero configuration, preferably Perchance. Read current recovery checkpoint and inspected owner screenshots. Rechecked official terms, AI-plugin docs, and developer statements: Perchance's AI tools cannot be used through off-site APIs or embeds; retain normal browser-assisted tools without bot/undocumented endpoint access. Sources: https://perchance.org/terms-of-service ; https://rentry.org/perchance-ai-faq ; https://lemmy.world/comment/3788512 ; https://lemmy.world/comment/3896135 .
Investigating AI Horde's explicitly supported anonymous text/image APIs as the automatic free default, retaining local/provider/import choices as advanced options. Official integration and README permit third-party apps and key 0000000000 without registration. Live text/image model discovery succeeded with documented Client-Agent/apikey headers. Actual generation still unverified; do not claim success from model listings. Need test real output, persist queue handles for recovery, show honest progress and publish only complete local media. Preserve original art, narration, shared books and owner signing key.

## IMPLEMENTED — 0.3 default production, native verification pending
- Added CommunityProvider using documented AI Horde native chat/image async APIs with explicit anonymous key and Client-Agent. Actual host text generation returned complete structured fiction; actual image generation returned a decoded, verified, visually inspected 512x768 painted scene. Evidence: docs/evidence/2026-12-03-0.3/live-host-generation.json. Narrow popular-model trial was cancelled before work; expanded painterly selection completed.
- The normal Author's Desk now has one Write my story action. No endpoint/token/connection dialog opens. Online author and artist are defaults, including for pre-0.3 installs; saved optional local configuration remains available under Advanced. Perchance author copies the complete style/continuity brief and opens the normal browser only when explicitly selected. No external Perchance AI calls, embed bypass or bots.
- Author task/body/operation key/receipt/result are checkpointed. Resuming an interrupted submit repeats the same documented idempotent operation; resuming a poll reuses the saved receipt. Chapter generation keys commit once atomically. Unfinished output is retained before an explicit retry. Image receipts and completed assets are preserved; ambiguous image submissions require an explicit scene retry instead of silent duplicate jobs. Shared copies/exports and branches do not inherit external writing jobs.
- Lilt/publication remain local and independent. Real queue progress appears in the book. All story scenes must have distinct verified images and actual local narration before publication.
- 0.3 app and test APKs compile; extended UI contracts pass 320/390/768, including default Write without setup, hidden advanced settings, provider choice, sharing and original preservation. Added seven deterministic native online-provider contract/recovery checks (28 total regression checks) plus a separate actual network-enabled native end-to-end test. Native runtime results pending.
- Next: push this checkpoint, inspect CI regression + live Android pipeline, repair actual failures, verify 0.2-to-0.3 shared-book/profile/bookmark update preservation, build stable owner-key APK and deliver accurate evidence.

## COMMITTED / RUNNING — 0.3 Android execution
Source **788fe0527c466b2696a19fdce75fa346eeebfc86**. Actual Android execution: https://github.com/thehiveadventures-gif/evertale-living-library/actions/runs/47229891602 ; job **144693882991**. Compile and previous-release build steps completed; Android regression/live generation step is running. Do not claim native 0.3 success before its reports. The new integration uses actual default author and image services in a separate live instrumentation run, then disables connectivity and verifies playback/scene seek. The regression suite has 28 checks, and upgrade verification installs over pinned 0.2 data with a shared story and writing profile.
Host API evidence remains verified (fiction JSON, image bytes and visual inspection). UI no-setup/advanced-choice contracts passed at all three widths. Local candidate 0.3 APK signature is the original owner's certificate, but release saving/delivery is pending live Android acceptance. Latest delivered APK remains 0.2.0. Exact next action: inspect this run, collect reports/artifacts and fix any actual failure, then finalize the stable-key update and record the download.
