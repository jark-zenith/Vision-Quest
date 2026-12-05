# Vision Quest — Minimal Vision Brain MVP

**Status:** Architecture proposal; not an implemented or connected AI service  
**Date:** 2026-12-05  
**Product goal:** A dependable Android launcher with a small text-first AI companion and optional user-controlled voice conversation.

## Product boundary

Vision Quest should remain a launcher first. The MVP is limited to:

1. Native Android HOME launcher startup and installed-app discovery/launching.
2. One Vision conversation screen with message history, a text field, send action and clear loading/error states.
3. Optional speech-to-text input and text-to-speech output, with explicit microphone activation, visible listening/speaking state, stop/cancel controls and text-only fallback.
4. A replaceable AI brain service that owns provider calls, conversation context and approved Time Lab knowledge retrieval.
5. Consent-based memory only after the user can inspect, correct and clear what is retained.

Do not add unrelated modules, dashboards, social features or complex agent orchestration to the Android MVP.

## Verified current baseline

Repository inspection on 2026-12-05 found:

- `MainActivity.kt` creates the native launcher, queries Android launcher activities and launches selected apps.
- The manifest declares both launcher and HOME intent filters, plus a package-visibility query for launcher activities.
- The current Vision entry points display informational dialogs. They explicitly state that the AI provider is not connected.
- The README states that Vision AI replies, Time Lab synchronisation, cross-device memory and experiment persistence are not connected to production services.
- The project has an Android CI workflow for a debug APK and checks for the two bundled intro videos.
- The latest inspected app commit is `b482fecf800afa5f09c083c3e6e423505d38fbfe` (intro audio/video fit adjustment).

This document does not claim that an AI chat, voice loop, backend, memory or lab sync is implemented.

## Minimal component boundaries

### Android launcher and presentation

Responsibilities:
- Android HOME launcher and app discovery/launching.
- Render the conversation screen and message states.
- Collect text and, when explicitly activated, speech input.
- Speak responses through Android text-to-speech when enabled.
- Keep UI state separate from provider credentials and research truth.

The Android application must never contain a provider API key or service-role secret.

### Vision Brain interface

Keep the Android client dependent on a small provider-neutral interface, not directly on a vendor SDK. Suggested operations:

- `sendMessage(conversationId, message, context)`
- `getConversation(conversationId)`
- `cancelResponse(requestId)`

The concrete transport and serialization should be chosen after the backend is selected. The interface is a design target, not a claim that these endpoints currently exist.

### Server-side orchestration

A small authenticated backend should:
- Validate the caller and enforce request limits.
- Load only the conversation context required for the current turn.
- Retrieve approved, versioned Time Lab knowledge records when relevant.
- Call the configured AI provider using a server-side secret.
- Return the response and safe metadata.
- Record operational errors without logging private conversation content unnecessarily.

Provider adapters should be replaceable behind the same backend contract. ChatGPT-side Composio connections are not automatically available to the Android app or its backend.

### Research knowledge boundary

Only reviewed and accepted Time Lab knowledge notes should be presented as approved research knowledge. Drafts, hypotheses, speculative models, film analysis and unreviewed agent outputs must retain their labels.

Vision should distinguish:
- Established: experimentally supported physics such as relativistic time dilation.
- Theoretical: mathematically developed models with unresolved physical feasibility.
- Hypothesis: a testable proposal not yet established.
- Speculative: an idea with insufficient evidence.
- Fictional: a device or mechanism from creative media.

The assistant must not turn scheduled future message delivery into evidence of backward signalling, or claim that a simulation proves a physical effect.

### Conversation context and memory

Start with session-scoped conversation context. Add persistent memory only after:
- explicit opt-in;
- clear user-visible explanation of what is stored and why;
- ability to inspect, correct and delete retained memory;
- retention limits and a safe account/device association;
- separation between personal conversation memory and scientific experiment records.

Experiment records must not be silently rewritten by conversational memory.

## Optional voice loop

Voice is a user-controlled layer over the same conversation API:

1. User taps the microphone control.
2. Android requests runtime microphone permission if needed.
3. Speech recognizer returns text for user confirmation or submission.
4. The same text-chat request path is used.
5. The response is displayed as text.
6. If voice output is enabled, Android TTS speaks the response.
7. User can stop speech and begin another turn.

Text chat must remain usable if speech recognition, TTS, network access or microphone permission is unavailable. No covert recording or automatic microphone activation.

## Implementation sequence

| Order | Increment | Acceptance evidence |
|---|---|---|
| 1 | Preserve and test launcher startup, app discovery and launch behavior | Debug APK builds; manual device test confirms HOME selection and launching |
| 2 | Add a minimal conversation screen and provider-neutral client interface | UI tests cover send, loading, empty input, error and retry states |
| 3 | Add a small authenticated server-side AI endpoint | A real provider request succeeds using server-side secrets; no secret appears in APK or logs |
| 4 | Add user-controlled speech input and TTS | Permission-denied and unavailable-service fallbacks work; stop/cancel works |
| 5 | Add session context, then opt-in inspectable memory | Context and memory tests; retention and deletion verified |
| 6 | Retrieve reviewed Time Lab notes and display their evidence status | Retrieval tests preserve source links, review state and scientific classifications |

Do not skip acceptance checks to make the app appear more complete.

## Current blockers and decisions needed

- No production AI provider connection or backend endpoint was verified during this inspection.
- No provider credentials were inspected or configured; do not assume they exist.
- The repository does not yet demonstrate persistent conversation storage or approved research retrieval.
- A provider/backend choice and explicit configuration approval are needed before a real AI request can be tested.
- No Android build or device test was run during this documentation session.

## Next smallest engineering increment

Implement the minimal text conversation screen and a provider-neutral client boundary without embedding credentials. Before wiring network calls, agree on the backend URL/configuration mechanism and authentication model. Then build and test the Android APK. Voice should follow after the text round-trip is real and reliable.
