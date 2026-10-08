# C1 foreground GPT-Live conversation implementation

Status: implementation ready for CI and Windows bridge; physical acceptance PENDING.
Baseline: 41093fc42217dded12367b8f71727ccf030f38ab. C2 not started; production activation NO; V1 complete NO.

## Governing lifecycle decision

Persistent server sideband supervision is not required for C1. The foreground Android client sends session.close and awaits session.closed, retaining its data channel for up to 15 seconds while microphone capture and speaker output stop immediately. Missing terminal event, missing final usage, process destruction or transport failure records INCOMPLETE. Client-reported usage is evidence, never a trusted reservation refund.

Lambda handles creation/cost admission and reconnection budget. Hard orphan cleanup is deferred to later operational hardening. A client timeout does not prove provider termination; the 20-minute admission budget is not a hard invoice cap against orphan sessions.

## Vertical slice

- Launcher: ConversationActivity; existing MainActivity remains an explicit inactive developer entry.
- Native transport: io.github.webrtc-sdk:android:150.7871.01, PeerConnection audio plus oai-events data channel. No session.start command.
- POST /v1/live/session: existing DEV bearer auth, bounded SDP offer, fixed gpt-live-1, delegation client, store false. Only instructions append and close client events; no tools, Responses calls or navigation.
- The server project key stays in existing runtime Secrets Manager access. It is never returned to the APK.
- DynamoDB conditional version writes serialize admission across Lambda invocations. Replay, concurrent session, failed authorization and malformed requests fail closed.
- Fixed smoke ledger identity; cumulative conservative reservations 1,200 seconds, each lease at most 600 seconds including connection/close time. At most two manual reconnect admissions, only after real transport/provider failure and within remaining budget. No automatic renewal.
- One microphone/audio-focus owner; foreground-only; 120-second idle close; lifecycle close before duration cap; native peer disposal; generation/session gates reject stale events.
- First greeting after session.started exactly once. In-memory captions and conversational history remain within the provider session. WebRTC full-duplex audio is used for interruption; a state test does not prove physical barge-in.
- Client delegation requests receive a bounded unavailable-capability response. No search/GPS/weather/navigation action executes.

## Validation and limits

Local: backend full suite 494/494 PASS; isolated ConversationSession JUnit suite 20/20 PASS; new native source Java 17 compilation with Android/WebRTC APIs PASS; CloudFormation cfn-lint PASS. Native compilation used stub BuildConfig/MainActivity and is not APK assembly.

Full Android unit/assemble could not run locally because the managed Gradle environment could not resolve the repository's existing AGP 9.3.3 plugin. It was not downgraded. CI and the Windows bridge must provide full build evidence. ConversationHome Robolectric tests are included and remain part of that full suite.

No paid provider inference, DEV mutation, signed Windows APK or physical smoke was performed here. PowerShell parsing and actual AWS deployment are not attested by local compilation. Partial checks are never C1 PASS.

## Windows/physical bridge

Run scripts/ASRA-C1-Bridge.ps1 from the exact published implementation head on the existing Windows checkout.

Prepare runs the full Android unit suite and existing local signing builder; validates/packages/deploys only the existing DEV CloudFormation stack using its existing artifact bucket and SecretArn metadata; probes health/auth/invalid SDP without a provider call; compares installed and new signing certificates; installs via adb install -r; records SHA-256 custody. It does not launch the app.

Start requires that custody record and exact APK hash, permits one bridge launch, and starts the native conversation on the parked physical device. Network retries are in-app only; never reset the durable smoke ledger.

Collect prints only C1 state/finalization metadata and reported final usage cost. INCOMPLETE is never zero-cost attestation. Observed acceptance must still establish first greeting, five-turn context continuity, real speech interruption, no invented tool/current-fact claims, close/finalization, and no navigation/KNSDK invocation.

Only after all physical conditions pass may C1 evidence be marked PASS. Existing signer/device state must be preserved; no uninstall, clear-data, secret reads, budget resets or C2 work.
