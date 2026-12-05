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


0.3 default: read PROVIDER_RESEARCH.md. Use documented anonymous AI Horde APIs with explicit Client-Agent. Never send private local provider tokens to public services. Persist the author payload and operation UUID before POST, then the receipt/result; chapter commit clears its task atomically and deduplicates generationKey. Persist image receipts and content-hashed local images. Treat ambiguous image submits explicitly because they lack documented idempotency. Do not copy online jobs into a branch/shared edition. Regression API contracts are fixtures; a separate live Android instrumentation drives MainActivity creation and real ProductionService through actual public author/images, Lilt, publication and disconnected local playback. Distinguish these evidence types. Update compatibility now checks pinned 0.2 data including shared-story/profile metadata.

## Audio readiness and illustration recovery (0.4.1)

Preparation saves and validates every scene recording before asking the artist. A chapter with all local recordings can be listened to while it remains a draft. `canListen` is derived in the UI snapshot; it is never a schema migration or a substitute for publication. Native playback verifies every recording's hash, matching narrator and duration before opening. Existing 0.4 narrated drafts need no regeneration or manifest change.

Missing scene art uses the book cover or bundled library artwork in the reader, without assigning that fallback to a scene. Text follows the audio scene independently of the image. New illustrations can appear during listening without resetting the immersive/text toggles.

Image errors are recorded per scene and do not prevent attempts on later scenes. Explicit service declines retain their receipt and description until the owner edits that scene description, imports art or explicitly retries. An old 0.4 ambiguous decline is kept for review rather than silently resubmitted. Worker failures remain retryable. Editing art preserves prose, narration and other illustrations.

Publication still requires all distinct scene illustrations, validated recordings, a cover and earlier published chapters. Audio-ready drafts never commit reader knowledge or unlock the next generated chapter through the end-of-listening card.

## Researched writing contract (0.4.2)

Read WRITING_RESEARCH.md and MASTER_WRITING_PREPROMPT.md. The shared Providers.prompt path includes WritingContract for all new requests. Keep actual reader history, future primer intentions and revision boundaries separate. The newest published prose (bounded at14,000 characters) and older prose/recaps plus optional continuityAfter are placed near the current direction. Excerpts must be labeled; model-generated notes never override the prose. Do not include unfinished drafts as established events or silently rewrite a frozen queued request.

Run `python3 scripts/test_author_workflow.py` after compiling. It checks production classes on a host JVM and does not prove Android execution or literary quality. `python3 scripts/test_writing_live.py` is an opt-in, resumable anonymous text-only opening/continuation trial using invented characters; receipts/results stay under tests/output. Its host context fixture sets a publication flag solely to exercise continuation context; there are no assets or real device publication. Inspect the actual prose separately and record shortcomings. Never duplicate an ambiguous submitted request.

Native48 includes actual handoff storage/backup/branch and malformed-author recovery. CI builds pinned0.4.1 with its separate ephemeral test identity, installs0.4.2 over existing data and compares the complete manifest. Keep the original owner's signing identity local; verify the release certificate separately. No paid services or new authentication are required.

## Genre blends and speech formatting (0.4.3)

Read GENRE_BLENDS_AND_SPEECH.md. Keep an ordered genres array with legacy genre equal to its first entry. Additional genres guide writing but must not create duplicate solo shelf placements. Preserve Shared Stories separation and earlier chapter snapshots. Queued author payloads stay frozen; do not change their selected genre context mid-request.

Apply SpeechText cleanup to synthesis input, not the canonical source or playback metadata. Both bundled and optional Android voices use the cleaned text. Regenerate old starred audio only while explicitly preparing an unpublished draft. For published books, use a separate same-voice narration edition; do not silently edit old recordings or invalidate every existing chapter. Keep signature and exact install-over manifest comparison checks.
