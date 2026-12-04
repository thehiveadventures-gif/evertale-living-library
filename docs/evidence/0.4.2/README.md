# EverTale 0.4.2 verification — December 4, 2026

Tested source: babbbe429996d5af2636eeeeb6c54f6587802a45. Native run [47448002272](https://github.com/thehiveadventures-gif/evertale-living-library/actions/runs/47448002272), job 145442270159: **success**. Artifact 15899589838 SHA256 a2d31a99094187ef4eb52e83e75788a547a5ccfd6de75671a991af61a38f161e was downloaded and verified before extracting reports. Owner release certificate is checked separately from the ephemeral CI certificate.

## Mechanical evidence

- All 48 native Android API35/x86_64 checks passed, zero failures, empty AndroidRuntime crash log. Network was disabled during offline narration/playback/publication checks. Native checks include actual handoff/prose preservation through storage, publication, backup/restore and branching, malformed-result recovery, real male/female narration, saved-audio draft listening, media controls and cold reopen.
- Strict 0.4.1-to-0.4.2 install-over retained the entire three-book manifest, including a shared edition, narrated draft, bookmark and reading position. The equality assertion was not weakened.
- All 12 compiled-production-Java host author checks passed. Browser UI contracts passed at 320/390/768 pixels. The documented master guide was compared with WritingContract.text and matches exactly. Packaged UI and craft profiles match source. Signature and16KB alignment pass.

## Actual online writing trial

The opt-in scripts/test_writing_live.py trial used the actual production request builder, decoder, draft validator, author acceptance and bible merge against documented anonymous AI Horde APIs. Both accepted requests were served by Qwen/Qwen3.8-Flash-Next. Opening:752 words, three segments,149.8 seconds; continuation:700 words, three segments,113.2 seconds. Both included chapterPlan, readerAfter and continuityAfter and passed production shape validation. These are observed samples, not queue-speed promises or proof of literary quality.

The entire accepted opening prose and exact handoff were verified inside the actual submitted continuation request (29,095 prompt characters; provider reported6,306 input tokens). Receipts, outputs and reproducible request bodies are retained here. Characters and story are invented for this trial. The helper marks a host-only context fixture as published to exercise the production continuation builder: no assets were created and no Android publication is claimed for these trial chapters.

An earlier completed request was correctly rejected for missing chapterPlan. It also omitted continuityAfter. Its output remains first-rejected-generation.json. Consolidating the response schema into one complete object preceded the two accepted requests. This was not a controlled quality comparison; no improvement percentage is asserted.

## Manual prose review — mixed, not a literary acceptance certificate

| Aspect | Observed result |
| --- | --- |
| Opening orientation | Names, workplace, Thursday activity and Friday pension deadline are intelligible. Nora and Mara have a concrete shared task. |
| Causal handoff | The opening ends with Nora picking up the phone; the continuation starts with that call and moves to the printing room. It preserves the damaged register, page412, Peter/Mara and the deadline. |
| Character proportion | Neither installment introduces a hallucination or medical crisis. The prose still emphasizes anxiety and physical stress, so proportionality remains a subjective concern. |
| Dialogue and agency | Nora chooses a slower, careful scan and asks for help; Mara participates. Some dialogue and closing reflections remain conspicuously aphoristic or overstated. |
| Time and movement | Both stay on Thursday, but countdowns and the3:45 endpoint are loosely explained. Mara's movement to the printing room could be clearer. |
| Knowledge and task state | The scan succeeds, but reader notes mark the certified-copy question resolved and the handoff calls it ready before certification/printing is shown. Notes also overstate certainty about Eli waiting. Recent prose remains authoritative in the next prompt. |
| Specialist realism | Some archival/scanner descriptions are questionable. A craft prompt is not factual domain verification. |

The contract and larger context strengthen instructions and make the preceding action available; they cannot guarantee that every community model obeys, writes nuanced fiction or produces factually perfect notes. There is no automated semantic/literary grader or trained Re3/DOC controller in this release. Long-book performance and owner-specific manuscript quality are not established by this two-chapter synthetic trial.

No fresh full online image/narration/publication run was performed for 0.4.2. The actual full default online/offline baseline remains 0.4.0 run47265825974. Native48 independently verifies the preserved media mechanics in0.4.2. Physical Galaxy S26/Android17 and Bluetooth acceptance remain device-specific. Additional expenditure:$0.
