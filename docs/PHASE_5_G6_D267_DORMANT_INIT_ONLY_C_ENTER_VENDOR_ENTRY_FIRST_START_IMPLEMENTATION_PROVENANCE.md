# D267 — Dormant INIT-only C.enter / vendor entry / synchronous FIRST implementation provenance

Start authority: remote `main` `3e144d5c4b31f64013e2506bed8416051836627b`. Source/test/Gradle/Manifest diff since `047dd74895133824e51893c5169665adddfba612`: 0 before this work. D252 INIT bounded contract selected independently by the user's scope override; D252 NEW blocker remains.

## Scope and entry

`LegacyGuidanceHostIngress.enterInit()` is a dormant, SDK-free same-stack operation; no production caller was connected. It accepts only exact INIT evidence. The one `RawCapsule` supplies W, G, trip, and original port. Requested priority/avoid/configuration-argument metadata is captured through D242 `O.exactPendingRequestedRouteOptions` and exact H→O pending-trip association. Only `SDK_NULL` configuration-argument evidence is admissible. The adapter accepts only the six pinned canonical `KNRoutePriority` names with exact `valueOf`; unknown names, noncanonical spellings, wrong SDK types and non-INIT mode deny before enter. Avoid is the copied Int.

All casts, enum decoding and typed argument preparation occur before physical slot recovery. The operation then performs the D250 six actual getter sweep with freshness around each read, unanimous exact proxy and binding/key/G authentication, followed by D247 current pair/publication/root/claim/H/O/L/V/parent/C/E facts. The trusted fixed `LegacyGuidanceSdkInitEntry` owns `C.enter` and the immediately following `W.initWithGuidance(G, trip, priority, avoid)` expression. There is no callback, getter, resolver, options lookup or external seam in that successful gap. The plan is invocation-local; no durable W/G cache or generic vendor closure was added.

If `C.enter` refuses, no vendor call or unconditional disarm/cleanup occurs; a winning interval is preserved. Pre-entry denial uses existing D250 exact no-entry cleanup only when it wins that separate ownership decision. After entry, C remains CONSUMED. Normal vendor return records `NORMAL_RETURN`; ordinary vendor throw records `AMBIGUOUS_THROW`. Neither is a navigation-success proof. There is no rollback, remint, retry, H/O failure settlement or post-entry PREPARED cleanup. Repeated entry cannot invoke vendor twice in one C realm.

Synchronous START during the mocked vendor body follows existing Proxy→WeakIngress→HI.started→F→E→H/O→C history, as does later exact START after return or ambiguous throw. Duplicate START cannot claim another FIRST. No new callback path is introduced.

## Bounds and verification

Tests exercise exact recipe, canonical/invalid priority, configuration states, stale parent and non-unanimous slots, enter refusal, consumed-at-call, one-shot invocation, return without START, synchronous START, throw before/after START, later callback, duplicate START and blocked NEW. The existing HostIngress/FIRST/Ownership/slot suites retain deeper H/O/L/V freshness and association-failure coverage. Mockito final-method mocks do not run the SDK method body. The legacy `MainActivity` M4590/M4596 product route is unchanged and remains outside this dormant entry.

Local checkout/Android toolchain was not available in the Work environment; local Gradle tests/compiles/build are **NOT RUN**. Exact-head CI verification is to be reported separately after the normal commit push. No device/emulator/native/vendor call was executed.

## Authority and next step

D266 vendor clarification: **DEFERRED BY USER / NOT SENT**. D264 candidate STILL UNRESOLVED; D265 vendor premise UNRESOLVED. NEW BLOCKED; INIT D252 READY bounded with dormant D267 implementation, pending independent audit. D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Exactly one NEXT EXACT TASK: **POST-D267 DORMANT INIT-ONLY C.ENTER / VENDOR ENTRY / SYNCHRONOUS FIRST INDEPENDENT AUDIT ONLY**. That audit was not begun here. STOP.
