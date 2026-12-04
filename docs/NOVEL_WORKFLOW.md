# Default novel workflow and story editing

The default author treats a story primer as the author's background and future plan. A reader has not read that primer. A new book starts with an opening; only published chapters establish prior reader knowledge.

## Workflow implemented in 0.4

1. Determine whether this is an opening, continuation or requested revision from actual chapter history.
2. Establish the reader's current knowledge from published chapters. Drafts and future notes do not introduce characters or reveal facts to the reader.
3. Plan the viewpoint, concrete setting, immediate goal, introductions, delayed revelations and causal scene beats.
4. Draft a small connected installment. Ground chapter one in a person doing something understandable and give the reader a human reason to care. Introduce names, relationships and necessary unfamiliar concepts when they matter. Reveal the larger story gradually.
5. Review the opening for orientation, empathy, unnecessary exposition and premature revelations before returning the result.
6. Validate the scene plan and reader-note structure, retain their snapshots with the chapter, and add actual revealed knowledge only to published-history context for later writing.

These rules guide generation; structural checks cannot establish subjective literary quality. Actual model output must also be inspected. Explicit user structural directions remain authoritative. Earlier queued requests remain recoverable under their original frozen prompt.

## Research and implementation choices

- [Open University: Creating characters](https://www.open.edu/openlearn/history-the-arts/creative-writing/start-writing-fiction/content-section-1.1): character motivation and difficulty provide a basis for plot. Applied to a viewpoint character with a concrete immediate concern.
- [Writing Excuses 21.06: Begin at the Beginning](https://writingexcuses.com/21-06-begin-and-the-beginning/): a reader arrives without the author's context; beginnings establish orientation, tone and interest. Applied to the opening contract and first-time-reader review.
- [Writing Excuses 10.17: Questions on Beginnings](https://writingexcuses.com/writing-excuses-10-17-qa-on-beginnings/): introductions need enough understandable action and stakes to produce engagement without burying the reader in background. Applied to contextual entrances and selective exposition.
- [Writing Excuses 10.31: Reader's Sense of Progress](https://writingexcuses.com/writing-excuses-10-31-how-do-i-control-the-readers-sense-of-progress/): scenes should create meaningful perceived movement toward story expectations. Applied to causal scene beats and tracked unresolved questions.

This is an original synthesis of the cited teaching, not a copied course or an assertion that one structure suits every novel. No additional service or subscription is required.

## Narration

New stories default to the bundled male Bruno voice. Female Lilt remains selectable at the desk, per book and as the global default. Existing recordings are unchanged until a new narration edition is requested. That edition retains the original text and illustrations and renders local audio in the selected voice.

Both voices use the original offline Kitten Nano 0.8 model. The [official sherpa mapping](https://k2-fsa.github.io/sherpa/onnx/tts/all/English/kitten-nano-en-v0_8-int8.html) identifies speaker 2 as `expr-voice-3-m` and speaker 3 as `expr-voice-3-f`; [Kitten's own voice names](https://docs.kittenml.com/sdks/python/models-voices) identify Bruno and Luna respectively. Lilt retains the existing custom female speaker-3 blend. This update does not replace the model or voice asset.

## Revision and deletion

**Revise this chapter** accepts specific change instructions and supplies the selected original prose to the author. A revised edition retains earlier published chapters and rewrites from the chosen chapter. The original edition and its later chapters remain available; those later chapters do not become prior reader knowledge in the revision. The pending request is removed after a new draft is committed so later continuations do not keep rewriting the same chapter.

**Delete story** requires an explicit in-app confirmation. It removes that edition and its bookmarks/reading position, detaching active playback first. Other editions remain available. Shared content-addressed media files are retained so deleting one edition cannot break another.

The story-primer limit remains 16,000 characters. The previously paused long-brief expansion is not included.
