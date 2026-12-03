# Shared Stories

EverTale 0.2 added cooperative storytelling without an account, subscription or hosted server. Each person uses EverTale and passes an `.evertale` story file through their chosen Android sharing app or file service. This is turn-taking through portable editions; it is not simultaneous editing or automatic cloud synchronization.

## Share and continue

1. Open any book and choose **Share a cooperative copy**. Choose a storyteller name for your chapter credits. EverTale places a separate edition on **Shared Stories**; the solo original remains on its genre shelf.
2. Choose **Open share sheet**, or **Save story file** and send the resulting `.evertale` file yourself. Opening the share sheet does not mean a message was delivered.
3. Your collaborator installs EverTale 0.3 (the file format remains compatible with 0.2), opens **Shared Stories → Import a shared story**, and chooses your file. Android may also offer EverTale when they open or share the attachment.
4. They can choose a writing influence, use the free default author or their optional local author, bring a generated chapter, or choose **Write a chapter** and write it themselves. Text and selected influence survive closing the chapter dialog until the chapter is saved. Add illustrations and prepare Lilt narration for offline listening, or exchange the saved draft for further work.
5. They choose **Share this edition** and send it back. Import it into your Shared Stories shelf. Matching history appends new chapters with contributor credits. Concurrent or altered histories are kept as separate shared editions labelled **Another path**. Reimporting the same or an older edition does not duplicate or remove chapters.

Chapter credits are chosen pen names stored with an installation identity. They are attribution, not verified legal identity or cryptographic signatures. A saved library backup preserves shared project/chapter history; a reinstall may create a new contributor identity.

## What travels

The file contains exactly one book, its story memory, writing-profile snapshots, chapter credits and referenced local artwork/narration. It can include saved drafts and partial assets. It excludes the rest of the library, reading position, bookmarks and provider configuration/credentials. A published chapter is accepted only after local image/audio/hash/timing verification. Drafts remain drafts until every required asset is prepared. Generation and image-provider settings remain local to each person's device.

The receiver stages and bounds ZIP extraction, rejects invalid paths/identities, verifies asset hashes and image bounds, then commits a merged manifest atomically. Published chapters are compared by stable canonical hashes. Compatible returns append to the shared edition only; incompatible work becomes another edition. Local choices for the next writing influence remain local when compatible chapters are appended; received chapters keep the influence they were written with.

## Writing influence

**James Bardwell · Your voice** is the default for new books and for future writing in older books with no saved selection. The Author's Desk offers nine offline researched profiles. **Read the craft notes** explains each profile. A book's **Writing influence · next chapter** button changes future writing; **Speak to the author** and manual chapter entry also offer the selection. Additional craft notes can be saved from the book's influence dialog.

The profile covers prose, viewpoint, dialogue, characterization, pacing, plot and themes. It is included in automatic-generation prompts and copied author briefs. Changing it leaves existing chapter text, artwork and narrator voice intact. Plain text you write or import is retained as written; selecting an influence does not silently rewrite it. See [research provenance](WRITING_STYLE_RESEARCH.md).
