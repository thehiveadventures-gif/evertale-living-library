# Genre blends and silent formatting marks — 0.4.3

## Genre choice

At the Author’s Desk, **First genre · bookshelf** selects the filing category. Check additional chips under **Blend other genres** to influence the same story. Horror + Supernatural + Thriller sends all three to the writer and places the solo book only on Horror. Shared editions retain their separate Shared Stories shelf. The prose craft profile (James Bardwell by default) remains independent.

The desk saves the selected blend alongside an unfinished idea. A book’s **Genres · next chapter** control can change the blend for future writing and move its primary shelf. Published text, existing chapter genre snapshots, narration and illustrations are preserved. Finish/resume a saved author request before changing its genre context.

Additive book.genres stores the ordered blend; legacy book.genre remains the first entry. Older one-genre books work without migration or splitting custom names that happen to contain commas. Shared files, branches and backups retain the array. All initial/continuation/revision/local/copied-browser briefs use the same Genres.instruction path. Model adherence and literary quality remain variable; the selected genres are guidance, not a trained style model or a guarantee of every genre convention.

## Asterisks in narration

SpeechText.clean runs before both bundled Lilt/Bruno and optional Android synthesis. It removes ordinary emphasis wrappers, decorative star-only breaks, escaped asterisks and common Unicode asterisk forms. It preserves story words, punctuation and canonical source text. Numeric multiplication such as 2*3 becomes 2 times 3 rather than silently joining digits. The shared author guide also requests plain narration-ready prose without decorative Markdown.

New scene recordings save speechTextVersion1. When an unfinished draft is prepared again, older starred recordings are regenerated through the cleaned speech input; completed unaffected recordings and scene art are reused. Published recordings are immutable: they already contain spoken words and cannot be changed by filtering text during playback. **Refresh narration** appears on finished starred books with older recordings and creates a same-voice narration edition through the existing offline pipeline. The original book remains intact. Change narration can also create a separate edition with another voice.

A formatting-only scene has no spoken content and fails clearly rather than producing silent fake audio. Story/art generation availability is independent of this local speech cleanup.

## Verification

Exact results are recorded in RELEASE_STATUS.md and evidence/0.4.3 after native verification. Host checks cover actual production prompt construction and cleanup semantics. UI checks cover the complete three-genre desk/primary-shelf/edit/reopen flow at 320/390/768 and same-voice refresh without changing the source. Native checks exercise genre persistence/backup/exchange, queued-context protection, actual formatted-versus-plain speech and old-draft repair. Synthetic fixtures are labeled and do not claim fresh online generation or physical-device testing.
