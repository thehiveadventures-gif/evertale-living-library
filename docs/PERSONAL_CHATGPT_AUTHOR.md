# Personal ChatGPT author — feasibility and next implementation

Date: December 4, 2026. Status: PAUSED by owner direction; researched only, not implemented or account-tested. Latest installed release remains 0.4.1.

## Owner feedback and objective

Owner reports the application mechanics now work well, but fiction lacks grounding, causal continuity and nuance, and overemphasizes a supplied character trait. Owner wants a personal ChatGPT author connection while other installations keep their provider choices. Preserve all existing books, images, narration, cooperative editions and signing identity. Additional expenditure remains zero.

## Current writer, verified in shipped source

`Providers.authorSource()` defaults to `community`. `CommunityProvider.write()` uses anonymous AI Horde chat generation. The model picker prefers `Qwen/Qwen3.8-Flash-Next` when advertised with a worker and sufficient request context; otherwise it submits up to four other eligible model choices. The actual returned model is stored in each chapter's `authorProvider`. The exact model serving a particular owner chapter cannot be identified without that chapter's stored record. Do not describe the currently shipped author as this ChatGPT conversation or as Perchance.

`CommunityProvider.authorRequest()` asks for exactly three scenes of about 120–160 words and caps output at 3000 tokens. `Providers.prompt()` sends the primer, bible and recaps. `AuthorWorkflow` also supplies reader knowledge and up to 3000 characters of the latest published ending. It does not supply the full preceding chapter. These are concrete limits, not proof that any particular model or instruction alone caused the reported literary problems. Existing opening/scene plans do not establish subjective prose quality.

## Supported route found in current OpenAI documentation

Official Sign in with ChatGPT documentation describes ChatGPT-plan inference for open-source and locally running personal apps. This is distinct from conventional API billing. It requires account authorization and uses the account's available plan allowance; no universal or unlimited free API access is implied. It does not import ChatGPT conversations or memories. Native Android compatibility, account eligibility and completed story inference require actual end-to-end verification before claiming success.

Sources checked:
- https://developers.openai.com/siwc/quickstart
- https://developers.openai.com/siwc/token-sharing-open-source
- https://developers.openai.com/siwc/token-sharing-open-source/sign-in
- https://developers.openai.com/siwc/token-sharing-open-source/models-and-inference
- https://developers.openai.com/siwc/token-sharing-open-source/preview-limitations
- https://developers.openai.com/cookbook/articles/sign-in-with-chatgpt
- https://help.openai.com/en/articles/20001542-using-your-chatgpt-plan-in-other-apps-and-sites

## Personal user experience

A Continue with ChatGPT connection uses the system browser and a local loopback callback. After the owner authorizes plan usage and a real inference request succeeds, offer ChatGPT as this installation's default author. Existing community/local provider choices remain available. A branded author profile may carry Liliana's writing instructions and the owner's approved craft guidance, but must not imply access to this chat's memory or guarantee that an external model is this running conversation.

Include relevant prior prose, a causal scene/chronology record, character identities/relationships, current locations, unresolved threads, explicit reader knowledge and the owner's direction in every request. Preserve future outline secrets as author background. Ground openings and transitions in viewpoint, place, immediate objective and understandable stakes. Do not invent or escalate character experiences beyond approved canon merely because a background trait was mentioned. Draft and check continuity before formatting scenes for existing art/narration.

## Protocol and cost constraints

- Persist a per-installation opaque host ID; use fresh OAuth state, nonce and PKCE for every attempt. Register through the documented dynamic-agent flow and retain the issued client ID.
- Start the documented 127.0.0.1 loopback callback before opening the system browser. Verify returned state, token signature/issuer/audience/nonce/expiry and the granted plan-use scopes. Keep account switches isolated until verified.
- Protect tokens with Android Keystore-backed storage, outside story files/backups. No credentials or raw owner manuscript in source or public recovery evidence.
- Discover the signed-in account's available model catalog. Use the documented public Responses API, never scraped ChatGPT backend endpoints.
- Follow preview requirements: store=false, stream=true, input array with explicit history; no previous_response_id, temperature or max_output_tokens. Require response.completed, preserve partial work on interruption and avoid blind repeat submissions.
- This route currently does not support image generation, so illustration and bundled narration providers remain independent.
- Preserve the zero-additional-spend requirement. Conventional paid API keys, paid fallbacks and automatic credit purchases are excluded. Paid credit use after included allowance must remain disabled in the owner's account; account settings and actual consumption must be verified during owner acceptance. Stop and preserve the request when plan usage is unavailable.

## Exact next action

Implement and test a native Android Sign in with ChatGPT provider plus explicit personal author context. Verify callback validation, encrypted token refresh/revocation, stream completion/failure recovery, account model availability, exact book/continuity retention and no paid fallback. Build a reviewable APK before requesting the unavoidable owner sign-in on the phone. Then verify a real chapter and its prose/continuity with the owner. Do not mark authentication, generation, subjective quality or subscription eligibility as tested before those results exist.

Immediate existing alternative: a chapter written in this ChatGPT conversation can be imported with the installed Bring a chapter flow. That is an assisted exchange, not an unattended ChatGPT connection.
