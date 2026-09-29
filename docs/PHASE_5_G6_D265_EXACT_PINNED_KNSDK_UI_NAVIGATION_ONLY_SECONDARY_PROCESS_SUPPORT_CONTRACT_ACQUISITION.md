# PHASE 5 G6 D265 — Pinned KNSDK navigation-only secondary-process support contract acquisition

Date: 2026-09-29 KST. Requested model/reasoning: GPT-6 Astra / Medium.
Starting authoritative remote main: `40e0c850a83fbe2fb71a229e79913003e2bab863` (MATCH checked first).

## 1. Decision

**D / AUTHORITATIVE CONTRACT UNAVAILABLE. D264 candidate: STILL UNRESOLVED. NEW remains BLOCKED.**

The inspected public vendor material does not sufficiently establish or forbid the required topology. No user-supplied vendor answer/document was provided for this task; the attachment is the task instruction. This is a bounded acquisition result, not proof that no unpublished vendor contract exists.

There is positive ordinary app-restart evidence, recorded below. It does not establish secondary-process support. Therefore the result is not B / PARTIALLY SUPPORTED: B requires positive secondary-process ownership support, which was not acquired. No explicit topology prohibition was found, so C is not justified either.

| Required separate verdict | Result |
| --- | --- |
| KNSDK secondary-process initialization | UNRESOLVED |
| KNNaviView/map in secondary-process Activity | UNRESOLVED |
| Navigation-only process ownership | UNRESOLVED |
| Default controller remaining SDK-free, as a vendor-supported composition | UNRESOLVED |
| Sequential old-nav → fresh-nav SDK initialization | UNRESOLVED |
| Same-root sequential reuse for that exact replacement | UNRESOLVED |
| Simultaneous multiprocess KNSDK | UNRESOLVED as a vendor contract; not required by this candidate |
| D264 dedicated-process candidate | STILL UNRESOLVED; blocked, not rejected and not APPROVABLE FOR NEXT DESIGN |
| Direct implementation blocker / smaller prerequisite | YES / YES |

## 2. Authority and exact scope

Read in order: MASTER → PHASE → CURRENT_HANDOFF → relevant D264 → relevant D263. D262 obligations were inherited through these authoritative summaries; no new D262 audit was needed. Current pinned tree has no AGENTS.md. No post-pin/branch/unreachable D265 searched, copied or reused.

Exact target: `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`.
Inherited exact artifact identity from D264/user instruction: 31,732,161 bytes; SHA-256 `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f`.
No new artifact acquisition, hashing or bytecode inspection claimed in D265. No alternate binary/version used.

The only candidate premise under inquiry:
- SDK-free default controller: no install/initialize, View or raw SDK objects; durable intent/IPC control only.
- Dedicated :nav NavigationActivity owns its window and all KNSDK install/init/sharedGuidance/KNNaviView/map/routing/GPS/guidance/voice.
- Actual old :nav death → controller observes it → only then fresh :nav ordinary startup.
- One SDK-owning nav process at a time; same application-private `$filesDir/knsdk` root reused sequentially.

No Android architecture, writer set, process mechanism or implementation was re-audited. Non-overlap is the candidate's required premise, not newly proved Android behavior.

## 3. Search coverage and evidence limits

Public search and official-page inspection on 2026-09-29 KST used both search engines. Domain-scoped Kakao Mobility queries were supplemented with exact quoted KNSDK searches to find official support/sample material. Returned blogs, third-party GitHub projects, unrelated products, iOS-only material and community reports were not used as authority. A navigation error report mentioning the exact version is not a process-support contract.

Executed query families:
- KNSDK process / 프로세스; multiprocess / secondary process; main process; 멀티 프로세스 / 멀티프로세스 / 다중 프로세스.
- KNSDK android:process; install + main process; SDK 초기화/재시작; root/rootPath + restart.
- KNSDK 종료 + 다시; unfinished / UnfinishedTrip; 동시 + 파일.
- Exact 1.12.8-hotfix02 release notes; FAQ/support; vendor sample/GitHub discovery.
- Direct relevant-language checks: install/Application/root, initialize, sharedGuidance/sharedGpsManager, lifecycle/termination/release, Activity View, voice, documented restart and storage errors.

Narrow exact queries in the second engine returned no results; the first engine also returned broad irrelevant hits. Neither is an exhaustive absence proof. Direct official-page reading is the stronger evidence for the bounded silence recorded here. A text finder missed a Korean process word subsequently visible in the release page; that occurrence describes route-recalculation workflow, not an Android address-space contract. No zero-keyword count is treated as a proof.

Official troubleshooting and tutorial pages were located and inspected. No additional official sample-repository documentation containing the needed process contract was located. No artifact metadata explicitly documenting support was found or used; coordinate metadata alone would not answer the question. No Kakao contact, sign-in, support ticket or issue submission occurred.

## 4. Public document coverage

Direction below is scoped to the required process contract. SUPPORTS in an ordinary-restart row is deliberately narrower than approval of this topology. Dates are publication/release dates only where displayed; crawl dates are not document update dates.

| ID / source title and official URL | Date/version | Relevant paraphrased contract | Questions materially touched | Applies to pinned version | Direction / confidence and limit |
| --- | --- | --- | --- | --- | --- |
| S1 [Android UI API reference index](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/) | Explicit v1.12.8-hotfix02; page update date not displayed | Identifies the reference family version | Version applicability for 1–14, no substantive process answer | YES at published index level | SILENT on topology; high confidence in version label, not immutable historical snapshot |
| S2 [KNSDK Android UI reference](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNSDK.html) | S1 reference family; page date absent | Application/root registration; initialization before use; shared managers; lifecycle state forwarding; termination saves current route/state; release described without a restart protocol | 1,4–9,12,14 adjacent APIs | YES by S1 family label; individual wording not independently dated | SILENT on required process support/cardinality/root replacement; high confidence in scoped API text |
| S3 [Android UI start](https://developers.kakaomobility.com/guide/android-ui/start.html) | Undated generic guide; dependency example 1.12.7 | Context and file/DB root setup, app-key initialization, Activity layout with KNNaviView | 1–4,6,8,12,13 adjacent setup | UNCERTAIN for exact-version contract | SILENT on topology; example Activity name is not default-process mandate |
| S4 [Android UI driving](https://developers.kakaomobility.com/guide/android-ui/driving) | Undated/unversioned guide | Trip route request, shared guidance, delegate forwarding and View start | 2,12,13 adjacent usage | UNCERTAIN | SILENT on process ownership; ordinary flow only |
| S5 [KNNaviView reference](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNNaviView.html) | S1 reference family; page date absent | View guidance/location/voice forwarding; background mode can retain voice | 2,12,13 | YES by S1 family label | SILENT on secondary process; background mode is not a second process |
| S6 [Android UI release notes](https://developers.kakaomobility.com/guide/android-ui/release.html), exact hotfix row | 1.12.8-hotfix02, 2025-11-18 | Dependency update and UI/crash fixes | 1–14 screened, none directly answered | YES exact version | SILENT on multiprocess and sequential-root contract |
| S7 Same [release notes](https://developers.kakaomobility.com/guide/android-ui/release.html), parent generation row | 1.12.8, 2025-09-30 | Section-enforcement UI persists through application exit/restart | 7–9,11 partially adjacent | YES for documented base generation preceding hotfix; no new secondary capability inferred | SUPPORTS ordinary restart as an expected scenario; not explicit process death/reinit/root-safety guarantee |
| S8 [Android 1.12.8 announcement](https://developers.kakaomobility.com/notices/13.html) | 2025-09-30; Android1.12.8 | Release announcement directs readers to release notes | Version provenance | YES base generation, not exact hotfix-specific statement | SILENT on process contract |
| S9 [Android UI troubleshooting](https://developers.kakaomobility.com/guide/android-ui/solution.html) | Undated; no exact version label | Install-before-init; retry failed subsystem initialization; duplicate View initialization and file-removal access errors | 6–10,12 adjacent limitations | UNCERTAIN; legacy API terminology present | LIMITS ordinary operations, SILENT on secondary/sequential process support |
| S10 [Android SDK troubleshooting](https://developers.kakaomobility.com/guide/android/solution.html) | Undated non-UI sibling | Similar error guidance | 6–10,12 adjacent only | UNCERTAIN; not UI artifact authority by itself | LIMITS ordinary operations only; no substitution for UI contract |
| S11 [Official basic navigation screen tutorial](https://developers.kakaomobility.com/tutorials/and_01) | Undated; explicit dependency1.9.4 | Application install to a fixed private subdirectory; separate NaviActivity and forwarding | 1–4,6,8,13 adjacent example | NO as exact pinned-version certification; older context only | SILENT on process split; two Activities do not establish two processes |
| S12 [iOS UI troubleshooting](https://developers.kakaomobility.com/guide/ios-ui/solution.html) | iOS; incidental sidebar destination | Excluded wrong-platform result | None accepted | NO | SILENT for Android contract; not used |

S1 improves version provenance over D264's cautious live-docs limitation: the current reference index explicitly names the pinned version. That does not add missing contract language or make all guides versioned. Historical D264 text is preserved.

## 5. Fourteen-question disposition

All results below concern the exact supplied topology, not whether the APIs generally exist.

| # | Contract issue | Acquired answer / limit |
| --- | --- | --- |
| 1 | Non-default install/initialize | UNRESOLVED; no explicit secondary-process statement located |
| 2 | View/map/routing/GPS/guidance/voice there | UNRESOLVED; S2/S4/S5 describe normal APIs, not process placement |
| 3 | SDK-free default process | UNRESOLVED as vendor-supported composition; no requirement to install in it found either |
| 4 | Default/main-process installation required | No such requirement found; absence does not prove permission |
| 5 | Exactly one process per package | UNRESOLVED; no explicit cardinality rule |
| 6 | Install once per process/package | UNRESOLVED; Application registration does not specify invocation cardinality across process lifetimes |
| 7 | Terminated nav replaced and reinitialized | UNRESOLVED for dedicated nav; ordinary restart is positively contemplated by S7 |
| 8 | Same private root reused by successor | UNRESOLVED for this exact handover; stable root examples do not explicitly certify it |
| 9 | Sequential file/cache/prefs/log/config safety | UNRESOLVED; no comprehensive sequential crash/reopen contract acquired |
| 10 | Explicit multiprocess prohibition | Not found; simultaneous vendor verdict remains UNRESOLVED |
| 11 | Concurrent forbidden but sequential supported | No explicit distinction located; do not collapse them |
| 12 | Secondary renderer/native/GPS/voice restrictions | UNRESOLVED; no process-specific resource statement found |
| 13 | KNNaviView Activity must be default process | No mandate found; MainActivity sample naming is not one |
| 14 | Singleton assumption prohibits secondary ownership | Not established; shared-manager wording is not a package/process policy |

No supported install-per-process contract, main-process-only requirement, exact multiprocess statement or exact secondary-process statement was acquired. Confidence is high that the inspected passages do not answer these questions, not that every possible vendor source has been exhausted.

## 6. Ordinary restart evidence versus exact sequential root contract

S7 is real positive evidence and must not be reported as complete silence on restart. It documents an app-restart scenario for one retained UI feature. It does not specify abrupt process termination, controller survival, fresh secondary-process installation, root ownership transfer or every persistent subsystem.

S2's saved-route/state behavior plus S3/S11's fixed-root examples make persistent reuse an expected ordinary usage inference. They do not say that this exact :nav replacement is supported. No document acquired guarantees old-owner file flushing/lock retirement, crash consistency or fresh-owner recovery across all files/cache/preferences/logs/configuration. No storage workaround is proposed.

Troubleshooting S9 distinguishes initialization retries from startup in a new process. Its already-created-View error is not a ban on fresh Views after death. Its file-in-use/access-error description is not an explicit general multiprocess prohibition or a file-locking contract. Release wording alone is not a supported reinitialization sequence. These limits prevent converting adjacent facts into the missing vendor answer.

Required A/B separation:
- A: two processes simultaneously installing/using KNSDK. Vendor status UNRESOLVED here. D264's Android SharedPreferences limitation remains inherited, but is not re-labelled as a Kakao blanket prohibition.
- B: SDK-free controller; one nav SDK owner at a time, successor after actual death. This is the sole required case. It does not need simultaneous-safety proof. Its exact secondary-process and sequential-root support remains UNRESOLVED.

The same-root result is not failed merely because A is unproved. It is unclosed because no sufficient vendor contract for B was acquired.

## 7. Preserved authority and implementation boundary

D264 Android findings are inherited, not re-audited or upgraded: process placement and exact remote-host death observation bounded; strict full P6→P7 ordering, foreground return, controller survival and process-role constraints remain. Even a later positive vendor answer would not close those Android premises automatically.

D263 alarm candidate REJECTED. D262 persisted-intent DESIGNABLE; unauthenticated restored-trip ingress cannot become navigation authority. Full external/native stale-effect closure remains BLOCKED. Reconstructed trip TECHNICALLY VALID WITH MAJOR DELTA; origin UNAPPROVED/BLOCKING; PRODUCT SEMANTIC APPROVAL REQUIRED YES.

NEW BLOCKED; INIT D252 READY bounded. Direct implementation blocker YES; smaller prerequisite YES.
D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded.
Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Source/test/Gradle/Manifest changes=0. Test/build/compile/CI/vendor/native/device/emulator executions=0. Bytecode analysis=NO. Actual kill/restart/install/IPC experiments=0. Vendor contact=0. No provider/Fuel/AWS/secret operation. No implementation, architecture workaround, product approval or inquiry draft in this task.

Exactly four docs-only changes: this document, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Existing history preserved; latest authoritative prefixes added. Commit uses [skip ci]; final commit and remote main are verified separately.

## 8. Exactly one NEXT EXACT TASK

**EXACT KNSDK_UI 1.12.8-hotfix02 / NAVIGATION-ONLY SECONDARY-PROCESS AND SEQUENTIAL SAME-ROOT REPLACEMENT / VENDOR-CLARIFICATION DRAFT ONLY — NO SEND**

The independently blocking vendor premise is now explicit after bounded public acquisition. The next prerequisite is a narrowly scoped clarification draft for this one pinned topology, including sequential root reuse; it is not another public-search loop or Android architecture audit. No drafting or sending has begun here. Preparing a future draft does not authorize vendor contact, implementation or product changes; any actual send requires separate explicit user authorization.

Selected, NOT STARTED. STOP.
