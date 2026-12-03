# Installing EverTale 0.3.0

1. Download `EverTale-0.3.0.apk` on your phone and open it.
2. Keep your existing EverTale installed and apply the APK as an update to retain books and settings. If Android asks, allow this download app to install unknown apps, then tap Install.
3. Open **EverTale**. It installs alongside Lilt, Faith, ComicForge and Kindred.
4. Open **The Lanterns We Leave → Listen with Lilt** for an immediately available, fully illustrated offline story.

## Write a new book

Open **The Author's Desk**, type or speak your idea, and press **Write my story**. The free online author writes the chapter, the artist creates its scene illustrations, and the original Lilt voice records the narration. The chapter opens for listening after all required assets are saved and verified.

No local model, address, account, API token or separate software is required by default. Creation needs internet. Free community generation uses AI Horde; your instructions and story context go to its generation workers. Queues can take several minutes and available capacity varies. Current progress appears in the book. You can leave the app while its background preparation runs.

James Bardwell's craft profile is selected by default. Choose another writing influence at the desk, from a book's **Writing influence · next chapter** button, or in **Speak to the author**. Existing text, narration and artwork remain unchanged.

If a connection or worker fails, the idea, writing receipt and completed scenes stay saved. Use **Resume writing**, **Retry writing**, or **Resume illustrations & narration** on the book. An uncertain illustration submission offers **Retry illustration** explicitly. The app avoids silently duplicating queued work. **Other writing options → View saved author text** keeps incomplete author output available for recovery.

At an installment's end, **Continue the story** starts the next installment with your current author and artist; **Speak to the author** supplies a new direction. Branch or Reimagine preserves the original published content.

## Listen offline

Published books contain the text, story memory, covers, illustrations and actual narration on the device. Use the eye for artwork-only mode, the ribbon for a bookmark, and the reader controls for seek, speed, sleep timer and chapter selection. Playback continues when you leave the app. Allow notifications for visible background controls.

## Optional ways to create

**Other writing options** at the desk can begin with your own text or open Perchance in the browser. With Perchance, the complete style/continuity brief is copied for you to paste into its story page; bring the returned text/chapter back into EverTale. Its image page also remains available for normal human generation and image import. Perchance does not support the off-site automatic AI integration needed for the default pipeline.

**Library care → Advanced author & artist choices → Choose services** offers your own local author or Nightmare/A1111 artist. Addresses and token fields appear only when you choose the local option. Existing saved local details remain available. **Use free online defaults** returns both choices to automatic community services without asking for an endpoint or token.

Your own author needs a full private-network OpenAI-compatible chat completion URL. Nightmare needs its image model loaded and local API enabled; its usual address is `http://127.0.0.1:8820`. Local tokens stay encrypted on your phone and are excluded from library backups. No paid fallback or ChatGPT subscription-credit assumption is built in.

## Cooperative stories

Open a book and choose **Share a cooperative copy**, choose your pen name, and send its story file through Android's share sheet. The cooperative edition stays on **Shared Stories**, separate from your original. A friend imports the file there, writes or generates a chapter, and shares the edition back. Compatible returns add chapters; conflicting work stays as a separate path. Drafts can travel before narration is ready. Use 0.3 on both phones for the new automatic defaults. See [complete sharing instructions](COOPERATIVE_STORIES.md).

## Backup and updates

Library care exports a ZIP containing stories, memories, images, audio, bookmarks and positions. Restore merges recovered books and preserves existing stories. Provider credentials are excluded. Keep EverTale installed when applying future APK updates. Uninstalling deletes app-private data.
