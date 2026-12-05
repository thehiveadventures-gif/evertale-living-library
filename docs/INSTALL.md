# Installing EverTale 0.4.3

1. Download `EverTale-0.4.3.apk` on your phone and open it.
2. Keep your existing EverTale installed and apply the APK as an update to retain books and settings. If Android asks, allow this download app to install unknown apps, then tap Install.
3. Open **EverTale**. It installs alongside Lilt, Faith, ComicForge and Kindred.
4. Open **The Lanterns We Leave → Listen with Lilt** for an immediately available, fully illustrated offline story.

## Write a new book

Open **The Author's Desk**. Choose **First genre · bookshelf**, then check any additional genres under **Blend other genres**. All selected genres shape the writing; the book is filed only under the first genre. For example, Horror + Supernatural + Thriller stays on Horror. Shared editions remain on Shared Stories. Type or speak your idea and press **Write my story**. The free online author writes the chapter, the selected bundled voice records narration, and the artist prepares scene illustrations. New stories default to male Bruno; choose **Male** or **Female** at the desk. Female uses the original Lilt voice. Narration is prepared first. **Listen now** appears as soon as every scene recording is saved; pictures can finish afterward. Until then, the reader uses your book cover or library artwork. Full illustrated publication still waits for all scene assets.

No local model, address, account, API token or separate software is required by default. Creation needs internet. Free community generation uses AI Horde; your instructions and story context go to its generation workers. Queues can take several minutes and available capacity varies. Current progress appears in the book. You can leave the app while its background preparation runs.

Every newly submitted opening, continuation or guided revision automatically includes the researched writing guide and current book context. It asks for clear setting, introductions, causal action, proportional characterization and continuity of knowledge, objects and consequences. Continuations include recent actual published prose and saved handoff notes. Your chosen writing influence still applies; no extra setting or pasted prompt is needed. Existing chapters and already-queued requests are retained. Community models can still make writing mistakes. The primer limit remains **16,000 characters**.

A book's **Genres · next chapter** control can change future writing genres and the first shelf category. Existing chapters keep their prose and recorded genre snapshots. Resume an already-queued chapter before changing its blend.

James Bardwell's craft profile is selected by default. Choose another writing influence at the desk, from a book's **Writing influence · next chapter** button, or in **Speak to the author**. Existing text, narration and artwork remain unchanged.

If a connection or worker fails, the idea, writing receipt and completed scenes stay saved. Use **Resume writing**, **Retry writing**, or **Prepare narration & illustrations** or **Resume illustrations** on the book. An uncertain illustration submission offers **Retry illustration** explicitly. The app avoids silently duplicating queued work. **Other writing options → View saved author text** keeps incomplete author output available for recovery.

At an installment's end, **Continue the story** starts the next installment with your current author and artist; **Speak to the author** supplies a new direction. Branch or Reimagine preserves the original published content.

## Change a chapter, voice or story

Open a book, choose the chapter and select **Revise this chapter**. Describe the changes, for example: “Rewrite the opening from the beginning. Introduce the main character, show where she is and what she wants, and introduce the other characters when she encounters them.” The author receives that chapter's actual prose and your instructions. A revised edition keeps the earlier published chapters and rewrites the selected one; your original, including its later chapters, stays available. Continue the revised edition from its new ending.

**Change narration** sets the voice for future or unfinished chapters. For completed recordings, create a narration edition in the other voice. It reuses the text and illustrations, records audio locally and keeps the original edition. **Library care** can set your default voice for future stories.

**Delete story** opens a confirmation. It removes that edition, its bookmarks and its saved reading position, and stops its active playback. Other editions remain available. Shared media files remain so deleting one edition cannot break another.

## Hear an existing chapter with pending pictures

Install 0.4.2 over your current app. Open your book and tap **Listen now** near its title. Existing saved recordings are recognized immediately; you do not need to rewrite or rerecord the chapter. If you have already listened, the button says **Resume listening**.

The chapter stays labeled **Audio ready · illustrations pending**. You can listen, seek, bookmark and use background/media controls with those local recordings. Missing scene artwork uses your cover. To finish the illustrated edition, choose **Resume illustrations**. A declined scene stays available for review: **Art prompt → Scene description → Save art description**, then resume, or use **Add illustration**. This preserves the story and audio. The artist also tries later scenes when one request fails.

## Listen offline

Published books contain the text, story memory, covers, illustrations and actual narration on the device. Use the eye for artwork-only mode, the ribbon for a bookmark, and the reader controls for seek, speed, sleep timer and chapter selection. Playback continues when you leave the app. Allow notifications for visible background controls.

## Stop spoken asterisks

New narration automatically skips formatting asterisks while keeping the story text intact. For a finished older book containing recorded asterisks, tap **Refresh narration**. It records a separate edition in the same voice and keeps the original. For an unfinished draft, resume preparation; old starred audio is refreshed through the cleaned input and completed unaffected assets are reused. A recording that is already published cannot have spoken words removed just by filtering its displayed text.

## Optional ways to create

**Other writing options** at the desk can begin with your own text or open Perchance in the browser. With Perchance, the complete style/continuity brief is copied for you to paste into its story page; bring the returned text/chapter back into EverTale. Its image page also remains available for normal human generation and image import. Perchance does not support the off-site automatic AI integration needed for the default pipeline.

**Library care → Advanced author & artist choices → Choose services** offers your own local author or Nightmare/A1111 artist. Addresses and token fields appear only when you choose the local option. Existing saved local details remain available. **Use free online defaults** returns both choices to automatic community services without asking for an endpoint or token.

Your own author needs a full private-network OpenAI-compatible chat completion URL. Nightmare needs its image model loaded and local API enabled; its usual address is `http://127.0.0.1:8820`. Local tokens stay encrypted on your phone and are excluded from library backups. No paid fallback or ChatGPT subscription-credit assumption is built in.

## Cooperative stories

Open a book and choose **Share a cooperative copy**, choose your pen name, and send its story file through Android's share sheet. The cooperative edition stays on **Shared Stories**, separate from your original. A friend imports the file there, writes or generates a chapter, and shares the edition back. Compatible returns add chapters; conflicting work stays as a separate path. Drafts can travel before narration is ready. Use 0.4.3 or newer on both phones for genre blends and cleaned narration. See [complete sharing instructions](COOPERATIVE_STORIES.md).

## Backup and updates

Library care exports a ZIP containing stories, memories, images, audio, bookmarks and positions. Restore merges recovered books and preserves existing stories. Provider credentials are excluded. Keep EverTale installed when applying future APK updates. Uninstalling deletes app-private data.
