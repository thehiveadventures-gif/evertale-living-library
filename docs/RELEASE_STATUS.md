# EverTale 0.4.1 — accurate release status

This update makes saved narration playable while scene illustrations are pending. Install it over the existing EverTale, open the book and choose **Listen now** or **Resume listening**. Existing recordings are recognized without rewriting the library or generating the chapter again.

## Changes

- Prominent listening controls near the book title and on recorded draft chapters; genre shelves show chapters ready to listen to.
- Native recording validation independent of illustrations. Missing artwork uses the book cover or bundled library art, without counting that fallback as a generated scene illustration.
- Narration is prepared before online artwork. Image errors are recorded per scene and later scenes are still attempted. Declined requests stay available for explicit review; worker failures remain retryable.
- Editable missing-scene art descriptions preserve prose, completed artwork and recordings. Text advances with the audio even when consecutive scenes share a cover; arriving artwork preserves reader toggles.
- Full illustrated publication remains strict. Listening to an incomplete illustrated edition does not mark it fully published or commit unfinished continuity.

## Verified

All **46 native Android API35 emulator checks passed**, with zero failures and zero AndroidRuntime crashes. These include actual offline draft playback/seek/background audio, MediaSession controls, bookmarks, chapter navigation, voice/audio integrity, real narration before artist failure recovery, publication, sharing, revisions, deletion, backups and saved position. Strict 0.4.0-to-0.4.1 install-over preserved the complete library manifest, including a recorded draft with missing images. Cold reopen passed.

[Verification run](https://github.com/thehiveadventures-gif/evertale-living-library/actions/runs/47408258591). Exact reports and owner-signed APK metadata: [evidence/0.4.1](evidence/0.4.1/). UI contracts passed at 320/390/768 pixels; seven host author checks passed. App implementation d1403322ab0f7db4ca6115660aad483ec2cbe58d; successful test source 04c984dcb9583caccb812680baa321fe59d9edfa.

Fresh online community generation was not run in this targeted hotfix gate. Actual default online writing, three new illustrations, narration, full publication and subsequent offline playback remain verified in the separate 0.4.0 baseline run 47265825974. This distinction is intentional; fixture recovery checks are not evidence of new online generation. Optional live generation can be selected through workflow_dispatch live_generation=true.

## Available and remaining limits

The illustrated library and desk, genres, persistent story bibles, James Bardwell default writing influence, historical craft profiles, cooperative Shared Stories files, revision/alternate editions, male Bruno and female Lilt voices, native playback controls, backups and optional local providers are included. No paid API or ChatGPT subscription-credit assumption is required; additional expenditure is $0.

The automatic author/artist use free AI Horde community capacity, which can wait, fail or decline an illustration. Saved narration now remains available in those cases. Perchance is an assisted human browser/import option. Optional phone-specific local Nightmare/model connections have not been configured here.

Physical Galaxy S26/Android17, Bluetooth hardware and device speech-input acceptance remain separate from emulator evidence. Full illustrated publication requires all scene images and recordings; an audio-ready draft is labeled accordingly. The story primer limit remains 16,000 characters; long-brief expansion remains paused.
