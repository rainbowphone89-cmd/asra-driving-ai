# G6 D225 — post-D224 R5 exact returned P/H result adoption cleanup independent audit

## Verdict, pins and scope

**Verdict A. Concrete residual R5 implementation blocker NO within the two named dormant returned-result adoption races.** Independent source, test-body and existing-CI audit only; D225 changes documentation, executes no tests/CI and issues no product authority.

Expected/current input main `8bcc3758dc4d774e208627e88f927b3d801abce4` was checked first and matched. D223 input `70395cf46d00989d9fde60c80d54d29660a19530`; D224 implementation `cd8490fed7663c9b9f74ee9a2f5ab2974ef6d73c`. Independently retrieved compare is exactly MainActivity.kt **+35/−11** and OriginalRootLaunchCustodyTest.kt **+131/−0**. All production hunks are in prepareAndClaim, its new private P-adoption helper and existing H-offer helper. Product bodies, R1 final path, R2 worker path, R3 guards/drain/retire and R4 attachment body are unchanged. Dedicated test at D222 final `67a2355b74b5d4ae5b7539796fddf675c9ab79c9`, excluding its final class brace, is an exact prefix of current test: existing 40 bodies preserved, five appended, 45 total.

Read current handoff, D224 provenance, D223/D215 R5, D217 R5/debt interaction, D218 provenance, named M custody methods, P prepare/retire/bindClaim, C prepare/disarm/inspect, H begin/fail/currentClaim and all 45 test bodies. M line references below use D224 source. Search finds only the private dormant create wrapper and its companion call; no product caller. P/H/C/O/Pco/S/L/V cores, HostIngress/OriginalAPort, KNApplication and Gradle are untouched.

## P result ownership — SOURCE-PROVEN

M562–565 obtains Prepared, extracts exact p and immediately invokes adoptReturnedPrepared(cap,e,p). There is no retired/capsule early return or external operation between extraction and that helper. M607 starts adopted=false. M609–617, under only owner lock, checks retired and capsule identity and publishes early/prepared/key, returning true. No P/C/H/O/widget/driver call occurs under this lock; p.rawCaptureKey is an immutable stored field.

M619–623 finally performs p.retire followed by p.ownership.disarm(p.attempt), with nested finally ensuring disarm is attempted even if P retirement throws. The owner monitor has been released. Refusal is inert and selects no other attempt. C.disarm requires its own realm, current===attempt and PREPARED; it only marks disarmed, leaving C PREPARED. No cleanupSucceeded/FREE/root settlement/retry appears in the changed path.

When adoption wins, the local adopted flag becomes true and failed-adoption cleanup is skipped. A retirement between lock publication and local flag assignment still sees the published exact p; normal Boolean assignment completes and does not cause a second cleanup. M1015 captures prepared under owner lock, then M1033–1034 retires/disarms it outside the lock. Actual prepare fixes p.ownership===owner.ownership, so existing owner retirement disarms that exact realm/attempt. Unsupported reflection injecting a foreign live p is not an authorized acquisition path or a general arbitrary-handle API.

### bindClaim and throw qualification

P.bindClaim takes its own P lock and either refuses retired/non-PREPARED or installs one binding and READY. P.retire takes that same lock and makes PREPARED/READY terminal PRE_SEAL. If retirement has published owner.retired but has not yet executed P.retire outside the owner lock, bindClaim can temporarily reach READY; owner binding publication at M591–594 then refuses. P.retire subsequently makes it terminal. If P retirement won first, bindClaim refuses immediately. Thus D224 provenance's “already terminal” wording is timing-dependent, but its no-new-ownerless-capability conclusion holds. Bound is a reference to the same adopted P/claim, not a separately acquired cleanup resource.

Ordinary failure inside the P adoption try runs exact finally cleanup before create's existing retirement/rethrow handling. The actual transfer has no externally callable ordinary-throw seam. This is not a guarantee against asynchronous fatal interruption at arbitrary instructions: VM/resource exhaustion/ThreadDeath total cleanup or exactly-once behavior is not newly proven. Existing retire catches Throwable around P/C; that convention is unchanged. No fatal-path test was added.

## H result ownership and reachability — SOURCE-PROVEN

| State/schedule | Audited source behavior |
| --- | --- |
| Start | M570 markHostClaimAcquiring → M571 inherited exact-O guard → M576 H.beginLaunch. mark allows only NOT_STARTED→ACQUIRING. Retirement before mark closes NOT_STARTED and prevents begin; retirement after mark leaves ACQUIRING for the outstanding invocation. |
| Early retirement/drain | With claim null and ACQUIRING, retire publishes denial/detaches cap but does not manufacture debt or CLOSED_NO_CLAIM. M671–673 returns AWAITING_RESULT without recording terminal drain result. |
| H refusal | M580 invokes closeHostClaimWithoutResult; M633–637 changes only ACQUIRING→CLOSED_NO_CLAIM. No claim/debt or success receipt is fabricated. |
| Applied returned | M583 exactClaim=started.value → M584 offerReturnedHostClaim(exactClaim) precedes the retired-state check M585. The prior early-return-before-offer gap is gone. There is no external ordinary-throw seam between H result and offer. |
| Live offer | M642–644 checks exact generation/root and acquisition state; ACQUIRING, live, null claim and non-null capsule lead to claim=exact and EXACT_RESULT at M657–660 in one owner-lock decision. Capsule is fixed from construction until retirement sets it null; there is no supported live replacement. |
| Retired offer | M648–655 publishes an owner-stamped debt fixing same process/generation/root/returned claim/owner marker and EXACT_RESULT under the same lock. It never looks up H.currentClaim. |
| Adopt then retire | After live offer, retire reads the identical claim under that lock and records the same debt. Whether M585 observes retired or retirement happens just later, cleanup ownership is already with this owner. |
| After debt transfer | M585–587 calls existing drain if retired. A failed/pending/blocked drain is a retained exact obligation or diagnostic, not an ownerless returned result. R5 transfer does not require cleanup success or an automatic future outside-O caller. |

Why offer failure cannot drop an actual supported result: prepareAndClaim is invoked once by create; mark allows one acquisition; only that invocation calls H.begin and offer. Before first offer, claim is null; retirement leaves ACQUIRING and cannot create a claim debt from null. Therefore first offer receives its own fixed generation/root and sees either live/null-claim/capsule or retired/no-debt. Both transfer successfully. No supported actor closes ACQUIRING while this successful result is in flight. The refusal return remains a fail-closed response to inconsistent/foreign input, not a reachable normal result-loss schedule. Same-claim re-offer after EXACT_RESULT is idempotent; a different claim cannot overwrite claim/debt. Exact acquisition provenance depends on this private one-call source invariant, not on accepting arbitrary supplied tuples.

H.begin creates its claim with fixed generation/root and generation's own ownerIdentity. H.fail checks process/host/O eligibility and exact generation/root/owner marker/currentClaim before O mutation. A newer currentClaim refuses the old one. No current-claim selection, retry or remint is introduced.

## Locks, R3 and successor preservation

The sole custody process.fail remains M706 inside drainExactHostCleanup. No direct H.fail was added. Debt identity is checked; exact weak O is promoted, then M688 returns PENDING_MONITOR before H when inherited. Missing originals record BLOCKED_UNAVAILABLE while the debt remains stored. Outside O, the owner lock reserves one attempt, then releases before H.fail and its exact O.failPendingLaunch callback. Duplicate/concurrent drain is inert. H refusal precedes any successor O mutation.

No new owner-lock external call, O→H reverse edge, Handler.post/runOnUiThread/coroutine/executor/thread/timer/retry or global debt/current-attempt/current-claim resolver appears in the D224 delta. Existing R3 guards and R4 attachment cleanup are preserved byte-for-byte. No new V token mutation occurs.

## Forty-five test bodies — assertions, not names

All observations below are inherited D224 CI execution, **not D225 execution**. EXECUTED refers to the asserted fixture outcome; timing, call-count and source claims are distinguished.

| Bodies | Audited inherited coverage and qualification |
| --- | --- |
| 1–8 | Normal one acceptance/retirement; error handler without acceptance; empty/contradictory denial; first factory reply; inline-final-then-throw; ambiguous submissions; same-W token replacement; narrow foreign final-command rerun. #8 is not a coherent X tuple/Y context swap. |
| 9–18 | Duplicate final arrival, wrong lane, staged dispatch throws, worker throw/contradictory factory, stale/duplicate route, individual field forgeries, pre-arrival identity losses, redundant old retirement against successor, classifier throw and direct structural fields. #9 has no live successor; #15 is not R1 last-parent-seam execution; #18 is not closure-graph/GC proof. |
| 19–26 | D218 local denial/debt, outside drain, nested O, real successor pending trip, no-drain blocking, cleared weak originals, manual ACQUIRING offer and debt structure. #25 models already-returned claim state by reflection; it is primitive evidence and same-claim/foreign-offer checks, not execution of H return/adoption race. |
| 27–30 | Inherited-O begin, factory, final guards and successor preservation after factory guard. H-call0 uses source guards plus observed state, not H invocation spies. |
| 31–40 | R4 first/second parent throws, weak loss, stale attempt, H loss, inherited O, successor pending/token and controlled H-monitor attempt-abort schedule. #34 denies at pre-commit freshness; #40 lacks direct commit-branch/blocked-monitor identity observation. D223's qualified execution/source distinction remains. |
| 41 | EXECUTED real P.prepare in an independent C realm, rejected production helper after owner retirement, p TERMINAL/PRE_SEAL, that realm disarmed/PREPARED, no downstream slots/acceptance. **It does not assert owner.prepared=null**: the owner already holds its original p, and assertion is only notSame(new p, prepared). It is not an executed same-owner C unadopted-p race or complete live-successor-C isolation test. Source closes that actual path. |
| 42 | EXECUTED create's normal P adoption and later owner retirement: exact p, terminal/PRE_SEAL and C disarmed/PREPARED. Duplicate-cleanup invocation count is not instrumented; single responsibility transfer is SOURCE-PROVEN. |
| 43 | EXECUTED actual fixture H claim, then reflection clears claim/sets ACQUIRING; retire, AWAITING_RESULT, exact offer into debt, owner.claim null, EXACT_RESULT, PENDING_MONITOR, outside drain EXACT_PENDING_CLEARED and duplicate ALREADY_ATTEMPTED. It reuses a previously adopted real result to model the boundary; it is not a fresh natural return race. H-call0/at-most-once use source plus state, not spies. |
| 44 | EXECUTED same modeled returned-result debt, newer actual H claim/O pending trip/owner/V token, old REFUSED_STALE with CLAIM_RETIRED, debt identity and successor state retained. **No duplicate old drain assertion in this body**; duplicate refusal/drain inertness is inherited #22/#25 plus source. H.claimPresent and O identity are observed; exact H.currentClaim preservation follows H refusal semantics. |
| 45 | EXECUTED modeled live offer→same claim published→retire→same claim debt→PENDING_MONITOR→outside exact cleanup→duplicate inert. The exact post-offer real-time retirement race is SOURCE-PROVEN, not directly scheduled. |

OPEN EXECUTED EVIDENCE: exact CPU call-return/adoption interleavings; same-owner unadopted P with prepared initially null; all ordinary/fatal throw permutations; independent live-successor-C isolation/call counters; general two-worker/GC/SDK/device/lifecycle/cross-core atomicity. None by itself is a CONCRETE DEFECT. The source-supported R5 result-loss schedules have been eliminated within scope. No stronger race-execution claim is made from 45 passing bodies.

## Independent inherited CI verification

Retrieved run metadata, job steps and decoded logs independently: [run36337561540/job108671220240](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36337561540/job/108671220240), attempt1, checkout/fetch **cd8490fed7663c9b9f74ee9a2f5ab2974ef6d73c**. Model #tests479/#pass479/#fail0; unfiltered Android :app:testDebugUnitTest with compileDebugKotlin PASS (2m3s); debug build PASS (27s). Upload fails “Artifact storage quota has been hit”; overall completed/FAILURE. No rerun and no new D225 execution. Build log does not enumerate each of the 45 method results separately.

## Residual separation, closeout and one next task

Only D215 **R1 and R2** remain concrete open implementation defects in this series: R1 final last-parent freshness and R2 delayed worker raw capture/interchangeable body. R3 bounded source guard and R4 bounded attachment cleanup remain closed/preserved. R2 worker continuation precedes final eligibility: M739–751 still captures cap/driver in factorySubmit, and CustodyWorkerCommand.run(body) still accepts a separately chosen body. D215's execute-only exact continuation wrapper plus removal of durable raw captures is one bounded R2 boundary. No smaller concrete prerequisite is established by this audit; do not combine it with R1 or redesign S/core/product wiring.

**Exactly one NEXT EXACT TASK: DORMANT ORIGINAL-ROOT LAUNCH CUSTODY / R2 EXACT EXECUTE-ONLY WORKER CONTINUATION AND RAW-CAPTURE REMOVAL + DETERMINISTIC TESTS ONLY.** Selected, not started.

D225 changes only this audit and minimum authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md with [skip ci]. Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. Product caller0, real driver0, pair/scope0, claimAssembly/compose0, endpoint/delegate migration/Slots install/arm0, C.enter/INIT/NEW0, C FREE/root settlement0. Physical attachment/lifecycle/callback/voice mediation, SDK/provider/device runtime and general atomicity remain unproved. STOP.
