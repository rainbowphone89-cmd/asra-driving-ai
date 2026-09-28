# D248 — Post-D247 armed/PREPARED endpoint pre-entry raw freshness boundary independent audit

Date: 2026-09-28. Requested model/reasoning: GPT-6 Astra / Medium.
Scope: source/test/inherited-CI audit and documentation only. Source0/test0/Gradle0/new test/build0/CI rerun0. Proxy recovery/physical cleanup/C.enter/INIT/NEW/FIRST implementation0.

## Verdict and pins

**Verdict A; residual D247 blocker NO bounded.** The private observation satisfies D244/D246's parked installed+armed, C PREPARED, START UNCLAIMED contract without raw export or entry authority. D244's raw freshness prerequisite is closed within that limited contract; no new smaller prerequisite is identified in this audit.

Verified initial remote main: `b0bdae10a24674e64876bb07b616cd90017a257a`.
D246 input: `800d886931ded0e0606dc7187d9ba5d07359200a`.
D247 implementation: `2b270a0c2669183fea08becaee8e289c24e74d06`.
Inherited [run36404534577/job108869974446](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36404534577/job/108869974446), attempt1.

Lean reads: handoff, D247 provenance, D244/D246 contracts, pinned implementation and closeout compares; targeted HI/C/O/H/E source; entire 34-test HI file and old baseline; original CI logs. No full MainActivity reread, no historical reconstruction, no test execution.

## Exact scope and preservation

Pinned implementation compare is exactly HI source +60/−0 and HI tests +253/−4 under app/android/app/src/main/kotlin/com/rainbowphone89/asra/action and matching src/test path. Closeout changes exactly ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md and D247 provenance.

Direct extracted @Test body comparison: old14, exact-preserved14, modified0, removed0, new20, final34. All 20 new bodies/assertions read. Four deleted lines are the fixture class header, inline default beginLaunch options, matchesLocal expression header and its first expression line. Default options remain RECOMMEND/0/SDK_NULL; localMatch defaults true and hook defaults empty. Thus old test semantics are preserved. armOnly performs install→arm→producer=false, with no C.enter or START callback. One test reflection helper invokes the private boundary; no production test hook.

Removing the sole inserted 60-line block reproduces the entire input HI source byte-for-byte. Existing basic/full/fresh, Phase, Checkpoint, detach, callbacks and raw capsule are unchanged. MainActivity/custody/C/E/F/H/O/Gradle/KNApplication untouched.

## Private surface and exact predicates

HI line references use the pinned D247/current source. RawCapsule remains private at66. Phase163 remains INSTALL/ARM/FIRST/DELIVERY/TERMINAL. New helpers are private: preEntryCoreFacts224, preEntryCoreCurrent243, preEntryPendingCurrent249, preEntryRequestedRouteOptions261. Boundary name occurs only at its definition in HI; its private visibility and no same-class call establish production caller0. Helper-to-helper calls are internal implementation, not a public capability.

Only ActiveGuidanceRequestedRouteOptions? metadata leaves the boundary. No raw getter, replacement view/trip adoption, sharedGuidance/AcceptedGuidanceAccess/current-guidance resolver. No producerCurrent/launchProducerCurrent/accepted-scope references in the new block.

Core facts require same capsule/not detached at both ends, no inherited original O monitor before H, original lane, exact C matchesPreparedAttempt (not global diagnostic PREPARED), installed+armed E with revoked=false, cleanupFailed=false, lossMask0, UNCLAIMED and exactly NOT_STARTED; original H effect CURRENT; original L and V matches. The lane probe is an OriginalAPort call despite the helper's brief “no external port operation” comment; it is the trusted lane predicate, not a raw getter/SDK seam. Verdict does not certify arbitrary malicious implementations of that port. This wording does not change executable scope or create a D247 blocker.

preEntryCoreCurrent executes facts→matchesLocal(original host/owner/view/trip, exact this, original rawCaptureKey)→facts. Each local seam has post-checks. H.checkBoundTrip uses original generation/claim/root/host/owner. First predicate contains only exact owner identity, synchronized D242 snapshot read and invocation-local assignment/non-null test. Both Applied(true) and nonnull options required. No Refused/false result can leak a captured copy.

O's snapshot and pending check are synchronized; snapshot requires PENDING/exact launch generation/trip reference and returns a new three-field copy. H.mutate holds its monitor and checks exact current claim. checkBoundTrip has retireOnReturn=false/retireOnFalse=false: ordinary false preserves H claim. Throwable retires currentClaim and returns Refused; this exception qualification prevents claiming universal mutation-free behavior. D247 adds no intentional throw or arbitrary callback to the predicate and never treats Refused as success.

## Chronology and terminal H→O asymmetry

Successful order is:
1. Capture one c and coreCurrent #1 (local match #1).
2. Exact H→O D242 metadata capture, Applied(true)+nonnull.
3. coreCurrent #2 (local match #2).
4. Exact parentMatches(c.view); ordinary Exception becomes false.
5. coreCurrent #3 (local match #3).
6. Exact H→O pending read.
7. coreCurrent #4 (local match #4).
8. Terminal exact H→O pending read; then return metadata.

The final-local test's counter is traced to step7, not assumed: each coreCurrent contains exactly one matchesLocal; each coreFacts contains none. Its hook is installed after armOnly, so compose/install/arm calls do not count. O loss at local #4 passes ordinary C/E/H/L/V facts but is caught by step8. Without step8 that concrete reentrant schedule could return saved metadata.

**Terminal asymmetry is acceptable under bounded observation semantics.** Step8 has no port/raw/SDK callback and only the fixed H-owned, O-synchronized pending predicate. All raw local/parent seams have already been post-checked. It cannot synchronously invoke C/E/L/V/capsule mutation through caller code. Other threads may still invalidate those independent cores during or after this last read, just as they may invalidate O after its monitor is released. No finite alternating sequence can make separately locked cores atomically true at return. Adding another complete coreCurrent would introduce another local seam and recreate that alternation, without establishing a lease.

D244 explicitly limits this to same-invocation bracketed observations, forbids global atomicity/lease claims, and leaves entry revalidation downstream. D247's return is private copied metadata and its comment expires momentary freshness on return. Therefore the missing additional coreCurrent after step8 is not a concrete contract defect. This is not a proof of simultaneous C/E/H/O/L/V/pair validity at a common return instant; future same-stack entry must perform its own independently reviewed revalidation. No infinite recheck loop or finite repair is required here.

## Test assertions

| New test | Direct body evidence / qualification |
| --- | --- |
| parkedExactBoundaryReturnsFreshMetadataWithoutProducerScope | Distinctive priority PARKED_EXACT_PRIORITY, avoid37, UNSUPPORTED all asserted. Two equal, identity-distinct copies. Producer checks unchanged; parent reads increase; C PREPARED/unconsumed, full clean installed+armed E/UNCLAIMED/NOT_STARTED, pending O, claimPresent H, exact publication and non-detached endpoint. C/E/H diagnostics unchanged. |
| parkedBoundaryDeniesLocalPairMismatchWithoutDetach | Fixture localMatch=false (no detach transition) returns null, keeps exact publication and armed E, unconsumed C and non-detached endpoint. |
| parkedBoundaryDeniesPublicationReplacementWithoutRetarget | Fixture published replaced by a foreign endpoint; null and foreign publication preserved. Fixture identity model only, not a complete real successor launch. |
| parkedBoundaryDeniesFalseParentWithoutStartOrEntry | parent=false; parent counter increases, result null, C unconsumed and START UNCLAIMED. |
| parkedBoundaryDeniesThrowingParent | onParent throws ordinary IllegalStateException; result null, C PREPARED and START UNCLAIMED. |
| parkedBoundaryRechecksCWhenParentDisarmsAfterMetadataCopy | Parent reached only after successful capture; callback disarms exact C while returning true parent. Post-parent check denies and does not detach/drop. |
| parkedBoundaryDeniesLostHostClaim | Legal markInactive succeeds and clears H currentClaim as well as active state. Null; not isolated proof of one H flag. |
| parkedBoundaryDeniesLostPendingTrip | Exact O failPendingLaunch succeeds; null and no pending trip. No old-options revival. |
| parkedBoundaryDeniesLineageReplacement | admitInit invalidates old lineage; old matchesCurrent false, boundary null. No new lineage adopted. |
| parkedBoundaryDeniesRetiredViewTokenWithSameRawView | Exact V token retirement succeeds while raw view remains the same; null, endpoint still published. |
| parkedBoundaryDeniesDetachedEndpointWithoutReacquisition | Explicit prior detach clears capsule/publication; null and detached state persists. This tests prior detach, not checker-owned cleanup. |
| parkedBoundaryDeniesRevokedEpochWithoutEntry | Epoch revoke succeeds; null and C unconsumed. |
| parkedBoundaryDeniesExactCDisarmWhileEpochArmed | Exact C disarm succeeds while epoch remains armed; null and no detach. D245 guard active. |
| parkedBoundaryRejectsRetainedOldBindingWhenNewCPrepared | A disarmed/cleaned; B prepared and sealed from same markers; global PREPARED/undisarmed. Old endpoint returns null; old C match false, B true; original endpoint still published. Retained-binding model only. |
| parkedBoundaryRefusesInheritedObserverMonitorBeforeHostOrParent | Invocation under synchronized(original O) returns null before H/parent. H diagnostic and parentReads unchanged; source guard proves the early refusal. |
| parkedBoundaryDiscardsMissingSnapshotInsideHPredicate | First local hook fails O pending once. Non-port facts lack an O read, so first H metadata predicate executes, returns null/Applied(false); H claim remains, no detach. |
| parkedBoundaryDiscardsCopyWhenParentInvalidatesPendingO | First copy precedes parent; parent hook fails O pending, result null; parentReached true, O not pending, no detach. Metadata survival does not grant authority. |
| parkedBoundaryDoesNotDetachAConsumedWinner | Test-only C.enter makes CONSUMED. Null, E diagnostic/dropCount unchanged, exact publication retained, no detach. No fabricated PREPARED/IN_PROGRESS state. |
| parkedBoundaryRechecksAfterReentrantLocalMatch | First local hook disarms exact C once; post-local facts deny and endpoint is not detached. |
| parkedBoundaryRejectsPendingLossAtFinalLocalSeam | localReads=4 corresponds to the last of four coreCurrent calls, after first final pending check. It fails exact O pending; terminal H→O read returns false. Null, exactly4 local reads, H claim remains and no detach. |

34 is the source @Test count, not a separately enumerated class execution total in the log. Healthy C/E/H full diagnostic equality and preserved pending O complement source-level no-write evidence. Boundary failure alone never establishes cleanup rights.

## Mutation, locks and excluded operations

New helpers write only the invocation-local options variable. No calls to detach, C.enter/disarm, E revoke/lose/START, H.fail, O.failPendingLaunch or Slots.cleanup. Null does not detach; representative mismatch, reentrant and consumed-winner tests preserve publication and/or non-detached state.

No C/E/HI private monitor is held across local/parent/H operations: inspect/match calls release their own locks before subsequent calls. Inherited O is refused before H; fixed H predicate nests H→O only. No new lock, thread/handler/executor/coroutine/timer/queue; Thread.holdsLock is a monitor query, not thread creation. No proxy constructor/recovery, SDK SlotPort construction, six physical slot recovery reads, cleanup, vendor INIT/NEW, FIRST, FREE or root settlement added.

R1 CLOSED bounded; R2 CLOSED bounded; R3 CLOSED bounded; R4 CLOSED bounded; R5 CLOSED bounded. Their MainActivity/custody source is unchanged.

## Inherited CI independently checked

API and original job log agree: exact implementation SHA `2b270a0c2669183fea08becaee8e289c24e74d06`, run36404534577/job108869974446 attempt1; checkout exact; model tests479/pass479/fail0; compileDebugKotlin, compileDebugUnitTestKotlin and testDebugUnitTest successful; assembleDebug successful. Upload debug APK alone fails with artifact storage quota. Overall workflow FAILURE. No rerun.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE+BUILD PASS bounded; overall workflow FAILURE due artifact storage quota.**

## Evidence limits, product state and next

Does not prove exact installed-proxy recovery, physical six-slot reclamation/full stale interval cleanup, C.enter integration, typed KNRoutePriority conversion, vendor INIT/NEW, FIRST association, active guidance, production writer mediation, physical lifecycle cleanup, clean production baseline or process-wide lease/atomicity.

Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; version0.5.21/code50 unchanged; G6-ACTIVE OPEN/G6-EXEC OPEN; real-call authorization NO.

Exactly one NEXT EXACT TASK: **ARMED/PREPARED ENDPOINT / EXACT INSTALLED-PROXY RECOVERY / SIX-SLOT CLEANUP CUSTODY DESIGN / EVIDENCE AUDIT ONLY**.

That future audit must determine existing-proxy recovery through original private guidance; required six-slot reads/same-proxy and binding/proxyKey authentication; foreign/partial/read-failure behavior; invocation-local SlotPort lifetime; freshness bracketing of SDK getters; pre-entry cleanup ownership and already-lost capsule behavior. No new proxy substitution, durable SlotPort or direct C.enter implementation. It is selected, not started.

D248 changes this audit plus minimum authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md, docs-only [skip ci]. Remote main is checked before publication and reverified afterward. STOP.
