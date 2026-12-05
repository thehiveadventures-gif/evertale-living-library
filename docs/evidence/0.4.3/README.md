# EverTale 0.4.3 verification

Tested source: **cd59a3fef565af8cf42df2a81e83b30261dbc8c8**. [Native run47460230480](https://github.com/thehiveadventures-gif/evertale-living-library/actions/runs/47460230480), job 145483681598, completed successfully. Downloaded artifact 15905469592 and verified SHA256 **d925ff585415e42afc41da5639ef0f5d4fb738af73fb026af00f087004dd7182** before extracting reports. Owner release signing identity is checked separately from CI test signing.

## Passed acceptance

- All **52 native Android API35/x86_64 checks passed**, zero failures and an empty AndroidRuntime crash log. Offline narration/playback, saved draft listening, publication, recovery, media controls, backups, cooperation, branches and cold reopen passed.
- Strict **0.4.2-to-0.4.3 install-over** preserved the entire three-book manifest, a shared edition, a recorded missing-art draft, bookmark and 2357ms position. The equality assertion was not weakened. No manifest migration or automatic rewrite is needed.
- New genre checks establish first-entry shelf selection, retention of every writing genre, chapter snapshots, future edits without rewriting prior metadata, backup/restore, portable story exchange and frozen-job protection.
- The real synthesis check observes input exactly at each model inference call. Formatted/plain/repeated-plain cases delivered the same **A quiet lamp. Elias waited.** text with no asterisks to Lilt and Bruno. All six actual offline recordings contained valid audible PCM. Full input/hash/size evidence is genre-speech.json.
- Old starred draft audio was refreshed through the real offline pipeline while retaining source prose, unaffected recordings and scene art. A same-voice narration edition preserved the original and cleared old audio for re-recording.
- All **15 host production-Java checks passed**. UI flows at **320/390/768 pixels** verified the complete three-genre create/edit/reopen flow, primary-shelf-only placement, shared separation and same-voice refresh/original preservation. The390px desk image was inspected; controls wrap without horizontal overflow.

## First failed comparison retained

Run47459415643 passed51/52, with only the newly added raw-waveform equality assertion failing; see native-first-attempt.json. The final check establishes exact inference-input equality and requires valid audible real recordings without assuming bit-identical synthesis. This is not a lowered publication or upgrade gate.

The final diagnostics show **repeated plain-text recordings also differ byte-for-byte for both voices**. Lilt plain/repeated outputs are 161,686 and 161,828 bytes; Bruno 166,772 and 157,888 bytes. Thus waveform identity is unsuitable as a speech-content criterion for this runtime. The observed input to the real engine is identical and star-free. No speech-recognition transcription or human listening claim is substituted for that boundary evidence.

## Artifact and practical limits

APK version0.4.3/code8 uses the original certificate, verifies successfully and passes16KB alignment. Packaged UI/profile assets and original custom voice bytes match source/pinned hashes. See apk-metadata.json for the final APK hash and successful save identity.

First genre determines the solo shelf; secondary genres guide writing rather than creating shelf duplicates. Cooperative editions stay on Shared Stories. Model adherence to genre tone and literary quality remain fallible. Actual request construction is tested; no fresh live Horde generation or new full online media pipeline is claimed for 0.4.3. Prior0.4.2 live text and0.4.0 full online/offline evidence remain separate. Optional Android speech voices, physical Galaxy S26/Android17 and Bluetooth hardware acceptance remain device-specific. Published older recordings need an explicit separate refresh edition; they are not silently modified. Additional expenditure:$0.
