# EverTale 0.4.4 — Children’s Books

Children’s Books is available on new and existing libraries, with a sun emblem. The desk can blend it with other genres; only the first selected genre chooses the shelf. The author prompt includes child-appropriate audience guidance. This is prompt verification, not a claim about generated prose quality.

[Android run](https://github.com/thehiveadventures-gif/evertale-living-library/actions/runs/47580245221) passed for source2609426505feebaacea194b52755014ae0a1e678. All52 native checks and16 host checks passed. Browser contract checks passed at320/390/768px, including shelf → desk → Children’s Books + Adventure → creation → first-shelf filing. Exact0.4.3 update comparison permits only the appended genre, preserving all three test books, saved positions, bookmarks, narration/media references and custom data. Cold reopen retains exactly one children’s shelf. No AndroidRuntime crashes.

The first CI attempt failed before UI/native testing because ubuntu-latest had moved beyond the pinned Playwright version’s OS support. Pinning ubuntu-24.04 resolved it; production app code was unchanged. Local browser execution also lacked the required IPC permissions, so UI evidence comes from CI.

The signed0.4.4 APK uses the original owner certificate and original runtime/custom voice bytes. See release-artifact.json for checksum and saved download IDs. It updates the installed app without uninstalling. Physical Galaxy S26/Android17 testing remains device-specific. Additional spend:$0. Changes remain on the feature review branch and PR1; main was not updated.
