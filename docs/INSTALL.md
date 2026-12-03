# Installing EverTale 0.2.0

1. Download `EverTale-0.2.0.apk` on your phone and open it.
2. Keep your existing EverTale installed and apply this APK as an update to retain books and settings. If Android asks, allow this download app to install unknown apps, then tap Install.
3. Open **EverTale**. It installs alongside Lilt, Faith, ComicForge and Kindred.
4. Open **The Lanterns We Leave**, then **Listen with Lilt**. The complete illustrated welcome chapter is bundled and needs no network or additional voice download.
5. Use the eye for artwork-only mode, the ribbon for a bookmark, and the bottom controls for seek, speed, sleep timer or chapter selection. Playback continues when you leave the app. Allow notifications for visible background controls.

## Creating your own book

At the Author's Desk, choose a writing influence and type or speak an idea. James Bardwell’s writing craft is the default. Read the craft notes for its guidance or choose one of eight researched historical influences. A book’s Writing influence button and the chapter direction/entry dialogs let you choose again for future writing; saved chapters remain unchanged. The book is saved immediately. For automatic writing, configure a free local OpenAI-compatible model under **Library care → Connect author & artist**. Use a full private-network chat completion URL, a model name and, if required, a local token. No paid cloud service is built in. A ChatGPT subscription is not an application API credential.

Automatic illustrations use Nightmare Mobile / an A1111-compatible image provider on this phone or your private LAN. The default Nightmare address is `http://127.0.0.1:8820`; its image model must be loaded and its local API enabled. Copy its local API token into EverTale on the phone. Existing apps' private credentials are not accessible automatically.

For assisted creation, copy the author brief to your usual browser author and paste the returned structured chapter into **Bring a chapter**. Plain story text is also accepted; review its continuity memory. For each scene, copy the art prompt, generate/save the illustration in your browser, and import it using **Add illustration**. Perchance browser generation remains a human-operated workflow because its current terms prohibit automated access.

Choose **Narrate & prepare offline**. Lilt saves actual audio scene by scene. Completed work remains saved if a provider fails; repeat preparation after fixing the connection or importing missing art. EverTale publishes only when the cover, every distinct scene illustration and valid narration are local.

At an installment's end, **Continue the story** lets the connected model proceed; **Speak to the author** supplies a direction for the next installment. Use a branch or Reimagine to preserve the original published content.

## Cooperative stories

Open a book and choose **Share a cooperative copy**, then choose your pen name and send its story file through the Android share sheet. The cooperative edition stays on **Shared Stories**, separate from your original. A friend imports the file there, writes or generates a chapter, and shares the edition back. Importing compatible returns adds chapters; conflicting work stays as a separate path. Drafts can travel before narration is ready. See [the complete sharing instructions](COOPERATIVE_STORIES.md).

## Backup and updates

Library care exports a ZIP containing stories, memories, images, audio, bookmarks and positions. Restore merges recovered books and preserves existing stories. Provider credentials are not in the ZIP. Keep the original app installed when applying future EverTale APK updates so local stories and settings are retained. Uninstalling deletes app-private data.
