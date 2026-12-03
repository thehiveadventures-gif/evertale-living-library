# Default production providers — December 3, 2026

Owner goal: Write should create the story, illustrations and narration without requiring local services, URLs, keys or setup menus. Keep all production genuinely free; finished media stays local for offline consumption.

## Perchance finding

Perchance has [AI Story Generator](https://perchance.org/ai-story-generator) and [AI Image Generator](https://perchance.org/ai-text-to-image-generator). Its [terms](https://perchance.org/terms-of-service), last updated July 18, 2026, bar automated/non-human access. More specifically, the [community AI FAQ](https://rentry.org/perchance-ai-faq) and first-party developer explanations on [API use](https://lemmy.world/comment/3788512) and [embedding](https://lemmy.world/comment/3896135) explain why AI plugins are unavailable through outside APIs/embeds: ads displayed on the Perchance page fund generation. Normal random-list generator embedding/API examples do not grant external AI access.

EverTale does not use undocumented Perchance endpoints, hide ad frames, inject automated generation clicks, spoof origins or bypass challenges. An optional browser workflow copies the book's writing brief, opens the official story page for a human to operate, and supports bringing the result back. The image page remains available with normal scene import. These choices are under Other writing options, not the default path.

## Automatic free default: AI Horde

The [official README](https://github.com/Haidra-Org/AI-Horde) explicitly supports third-party apps and anonymous generation with public key `0000000000`, without registration. [Integration documentation](https://github.com/Haidra-Org/AI-Horde/blob/main/README_integration.md) documents native async APIs. [Chat request semantics](https://haidra-org.github.io/AI-Horde/reference/chat_requests/) document the native operation key for idempotent retries; [text procedure](https://haidra-org.github.io/AI-Horde/how-to/send_text_generation_requests/) describes queues and expiry. The [official SDK image tutorial](https://github.com/Haidra-Org/horde-sdk/blob/main/docs/tutorial/first-image.md) demonstrates anonymous image creation and local verification.

Integration uses HTTPS, an explicit application Client-Agent and anonymous public key. No owner's local tokens go to the community service. Model discovery chooses compatible online chat models and general painted-illustration models, then retains the illustration model while available. Image `shared:false` opts out of public dataset sharing; `r2:false` retrieves encoded bytes directly through the documented API. Prompts and story context necessarily go to community generation workers; the desk and service choices say this. This is internet-assisted generation, not on-device inference.

Completed author text, writing-profile snapshot, request receipts and local assets survive interruption. A known author receipt is polled, and an ambiguous author POST retries its exact operation key/body. Image submission has no documented idempotency guarantee; if its receipt is lost, the app requests an explicit scene retry. It does not silently submit duplicate image jobs. Faulted, censored, missing, incomplete or unreadable output never marks a chapter published. New branches and shared copies start independent author jobs.

Anonymous generation has lower queue priority and shared capacity limits. Requests may wait, expire or fail as workers come and go. There are no guaranteed response times or unlimited-capacity claims. Queue progress is visible, and completed work is kept. Local author/Nightmare overrides and manual/browser imports remain optional. No paid fallback or subscription credits are assumed.

## Evidence

Actual host anonymous generation produced a complete original chapter JSON and a 512x768 illustrated scene; bytes were downloaded, decoded, verified and visually inspected. Host model names, receipt IDs, hashes and timing are in [host evidence](evidence/2026-12-03-0.3/live-host-generation.json). This is distinct from Android runtime evidence. Native API contracts use explicit fixtures; the separate live Android test drives the actual app service from creation through real online author/images, original Lilt synthesis, full publication and offline playback. Consult the recovery ledger for its observed result.
