# D206 — Dormant Kakao six-interface proxy / six-slot SDK adapter design and evidence audit

## 1. Verdict and scope

**Verdict A — concrete smaller prerequisite blocker NO.** Existing HostIngress/Slots APIs and the actual pinned SDK support a separately implementable thin proxy and SlotPort adapter. This freezes design only; neither type is implemented or wired by D206.

Input remote main checked before work: `b2e68f342f056a1a0be3bb990624ff9071128652`. D205's selected task matched. Source/test untouched; MainActivity/KNApplication untouched; no build, tests, CI rerun, SDK initialization, navigation, callback runtime, provider or device execution. Downloading and parsing the pinned AAR was static evidence inspection, not SDK execution.

Read: current handoff prefix, D205 audit, D200 proxy/17-family/six-slot clauses, HostIngress, Slots, E, MainActivity imports/implements/setters/callbacks and Android dependency/repositories. Focused F.Binding and C marker/identity fields were additionally read solely to trace WeakIngress transitive retention. No whole-history reread.

## 2. Pinned binary evidence and documentation discrepancy

`app/android/app/build.gradle.kts` pins `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`; repositories in `app/android/settings.gradle.kts` include the official Kakao Maven repository.

Static sources inspected on 2026-09-27:
- [Pinned POM](https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.pom).
- [Pinned AAR](https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.aar).
- AAR SHA256: `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f`.
- Embedded classes.jar SHA256: `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`.

A scratch classfile parser read exact method descriptors, generic Signature attributes, JetBrains parameter/return annotations, Kotlin metadata strings and the twelve delegate accessor Code attributes. It did not load or invoke SDK classes. No parser or vendor binary is committed. MainActivity's Kotlin declarations corroborate Kotlin collection shapes, element nullability and parameter order; inherited D204 compile is supporting existing-source evidence, not new proxy compilation.

All six interfaces exist in this AAR. All17 methods are public abstract (classfile access flags0x0401); no extra required delegate method was found. Required counts: STATE9, LOCATION1, ROUTE1, SAFETY2, VOICE3, CITS1.

The official [UI reference GuideState page](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNGuidance_GuideStateDelegate.html) currently shows guidanceRouteChanged(guidance) and omits indoor route from that page. **It is not the compile authority for this pin.** The pinned AAR requires the six-argument routeChanged and indoor method, exactly as current MainActivity implements. This is a documentation/binary mismatch resolved by binary evidence, not a missing API or STOP blocker.

## 3. Exact interfaces and 17-method mapping

Future production files in `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/`:
- `LegacyGuidanceDelegateProxy.kt`: internal final top-level class, not inner/Activity-bound.
- `LegacyGuidanceSdkSlotPort.kt`: separate internal final SlotPort adapter.

Full interface names (all implemented by the SAME proxy instance):
- `com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_GuideStateDelegate`
- `com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_LocationGuideDelegate`
- `com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_RouteGuideDelegate`
- `com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_SafetyGuideDelegate`
- `com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_VoiceGuideDelegate`
- `com.kakaomobility.knsdk.guidance.knguidance.KNGuidance_CitsGuideDelegate`

Every callback starts with non-null `guidance: KNGuidance`. Table lists subsequent parameters in order. `?` means nullable; all other parameters and collection elements are non-null. Unit maps to JVM V, Boolean to Z. Each method forwards to the **same-named WeakIngress method**, prepending `true` only after the actual main-lane gate; guidance and every listed payload are passed unchanged, in the same synchronous call.

| # | Interface slot | Proxy → same WeakIngress method | Parameters after guidance | Return |
| --- | --- | --- | --- | --- |
| 1 | STATE | guidanceGuideStarted | — | Unit |
| 2 | STATE | guidanceCheckingRouteChange | — | Unit |
| 3 | STATE | guidanceRouteUnchanged | — | Unit |
| 4 | STATE | guidanceRouteUnchangedWithError | error: KNError | Unit |
| 5 | STATE | guidanceOutOfRoute | — | Unit |
| 6 | STATE | guidanceRouteChanged | fromRoute: KNRoute, fromLocation: KNLocation, toRoute: KNRoute, toLocation: KNLocation, changeReason: KNGuideRouteChangeReason | Unit |
| 7 | STATE | guidanceDidUpdateIndoorRoute | route: KNRoute? | Unit |
| 8 | STATE | guidanceDidUpdateRoutes | routes: List<KNRoute>, multiRouteInfo: KNMultiRouteInfo? | Unit |
| 9 | LOCATION | guidanceDidUpdateLocation | locationGuide: KNGuide_Location | Unit |
| 10 | ROUTE | guidanceDidUpdateRouteGuide | routeGuide: KNGuide_Route | Unit |
| 11 | SAFETY | guidanceDidUpdateSafetyGuide | safetyGuide: KNGuide_Safety? | Unit |
| 12 | SAFETY | guidanceDidUpdateAroundSafeties | safeties: List<KNSafety>? | Unit |
| 13 | CITS | didUpdateCitsGuide | citsGuide: KNGuide_Cits | Unit |
| 14 | STATE | guidanceGuideEnded | — | Unit |
| 15 | VOICE | shouldPlayVoiceGuide | voiceGuide: KNGuide_Voice, newData: MutableList<ByteArray> | Boolean |
| 16 | VOICE | willPlayVoiceGuide | voiceGuide: KNGuide_Voice | Unit |
| 17 | VOICE | didFinishPlayVoiceGuide | voiceGuide: KNGuide_Voice | Unit |

Exact SDK type packages:
- KNGuidance / KNGuideRouteChangeReason: `com.kakaomobility.knsdk.guidance.knguidance`.
- KNError: `com.kakaomobility.knsdk.common.objects`.
- KNRoute: `com.kakaomobility.knsdk.trip.kntrip.knroute`.
- KNLocation: `com.kakaomobility.knsdk.guidance.knguidance.common`.
- KNGuide_Location / KNGuide_Route / KNGuide_Safety / KNGuide_Voice / KNGuide_Cits: respective `locationguide / routeguide / safetyguide / voiceguide / citsguide` subpackage of knguidance.
- KNMultiRouteInfo: knguidance.`routeguide.objects`; KNSafety: knguidance.`safetyguide.objects`.
- Lists are Kotlin collections; ByteArray is Kotlin.ByteArray. Voice newData is MutableList, not a copied List.

No getter, error.code/msg, toString, logging of payloads, iteration, size read, list/array copy or payload-derived identity occurs in the proxy. Collection payloads cross WeakIngress as opaque Any/Any? with the same reference; no traversal. All decisions/orchestration remain in HostIngress/F/E/O. Boolean denial/exception defaults to false, unlike existing MainActivity's legacy fallback true; no MainActivity edit is implied.

## 4. Proxy custody, main lane and exceptions

Constructor takes exactly one immutable WeakIngress. Its only instance field is that WeakIngress; no diagnostics are required. Object identity itself is the actual six-slot proxy identity; existing WeakIngress.proxyKey is the raw-free binding key. Read-only internal computed binding/proxyKey accessors may derive from ingress for SlotPort construction; they add no endpoint getter.

Strong graph: SDK delegate fields → one Proxy → one WeakIngress → Binding, ProxyKey and detached AtomicBoolean. Binding → C ownership/Attempt/Identity markers and E; E → C/Attempt/Identity and its raw-free tokens. C markers wrap their realm/role, not SDK objects. ProxyKey → same Binding. **WeakIngress.target is WeakReference<HostIngress>**, the only endpoint edge. It does not retain P evidence, RawCapsule, OriginalAPort or F.Original. HostIngress retains raw only through its capsule while attached; synchronous promotion keeps a local endpoint for the current call. No proxy→SlotPort back edge.

Forbidden proxy fields: Activity, endpoint, OriginalAPort, O, raw guidance/view/trip, payloads, arbitrary callback closures, resolvers, Android Context, checkpoint. No retarget method or mutable ingress. Trusted owner allocates one proxy per successfully composed endpoint and supplies it to one fixed SlotPort; no registry/ledger is introduced. Detached old proxy remains attached to its original permanently dead boundary and cannot be reused for a successor.

Each of all17 method bodies first performs the Android-specific gate inside an ordinary-Exception boundary: capture main = Looper.getMainLooper(); admit iff main != null and Looper.myLooper() === main. This is equivalent to the required expression and avoids two main lookups. No weak promotion or payload getter before it. Kotlin-generated non-null parameter checks may precede the body; they perform no payload getter and are not app authority. Invalid Java null in a non-null ABI parameter is outside the conforming SDK contract; do not relax the declared signatures.

On false/Exception: Unit returns, Boolean returns false; zero WeakIngress dispatch. On true: call exact ingress method directly (its detached/currentness checks remain authoritative). Do not duplicate promotion or select a current Activity/guidance. KNSDK.sharedGuidance, Handler/post/runOnUiThread, wait/block/queue and deferred lambda are forbidden. A callback body may catch Exception around gate+dispatch and return its default; no catch(Throwable), no promise to recover VM fatal/linkage errors or roll back already performed effects. Existing core exception semantics stay unchanged.

## 5. Fixed six-slot SDK adapter

Production construction fixes the original composed `KNGuidance` and exact `LegacyGuidanceDelegateProxy`. binding/proxyKey are derived from that proxy's WeakIngress, never accepted as an unrelated tuple. No replacement guidance/proxy setter exists. Constructor performs no SDK call. Owner obtains both from its same composition stack; no raw authority is fetched through WeakIngress.

SlotPort is invocation-local to install/arm/cleanup, never stored in endpoint, E, receipt, Proxy or global state. It strongly holds guidance and proxy only for this operation sequence; this is an explicit owner-side raw adapter, not a raw-free callback boundary. Release it on return. In future cleanup the trusted original owner supplies the exact original pair again; do not resolve a new current pair.

| Slot / order | Kotlin SDK property | Getter / setter | Nullable interface type |
| --- | --- | --- | --- |
| STATE | guideStateDelegate | getGuideStateDelegate / setGuideStateDelegate | KNGuidance_GuideStateDelegate? |
| LOCATION | locationGuideDelegate | getLocationGuideDelegate / setLocationGuideDelegate | KNGuidance_LocationGuideDelegate? |
| ROUTE | routeGuideDelegate | getRouteGuideDelegate / setRouteGuideDelegate | KNGuidance_RouteGuideDelegate? |
| SAFETY | safetyGuideDelegate | getSafetyGuideDelegate / setSafetyGuideDelegate | KNGuidance_SafetyGuideDelegate? |
| VOICE | voiceGuideDelegate | getVoiceGuideDelegate / setVoiceGuideDelegate | KNGuidance_VoiceGuideDelegate? |
| CITS | citsGuideDelegate | getCitsGuideDelegate / setCitsGuideDelegate | KNGuidance_CitsGuideDelegate? |

All twelve public final accessor declarations and null annotations exist in KNGuidance.class. Getter bytecode is `aload_0; getfield; areturn`; setter is `aload_0; aload_1; putfield; return` for the corresponding field, with no method invocation. This supports a main-lane immediate compare/write without an internal callback seam for this pin. It does not make six fields atomic against unmediated other writers, certify SDK global thread safety or permit concurrent installation.

Frozen operations:
- binding / proxyKey: immutable computed metadata, no SDK read.
- matchesOriginal(g): field-only `g === originalGuidance`, AND actual main-lane gate for fail-closed off-lane admission. Exception→false. No sharedGuidance lookup.
- read(slot): main-lane gate before actual getter; denial/Exception→READ_FAILED. Read exactly the selected nullable delegate. null→NULL_SLOT; `value === ownProxy`→EXACT_OWN; otherwise FOREIGN. Never equals, type-only matching or payload getters. No SDK object returned outside SlotPort.
- setOwn(slot): require actual main lane or throw IllegalStateException before any getter/setter. Require adapter proxy boundary not detached. Write only that same ownProxy through the typed selected setter. No foreign replacement selection, C.enter or finish/arm logic. Core has already performed currentness/null checks; adapter may not bypass them.
- clearOwn(slot): require main lane; do NOT reject because proxy is detached (cleanup requires it). Perform immediate actual getter; only `=== ownProxy` permits null setter. Null or foreign mismatch throws IllegalStateException, never silently claims a clear. Getter/setter Exception propagates to core cleanup; original foreign remains untouched. After normal clear core performs separate actual readback. Later null cannot erase previously observed E failure.
- No endpoint/core lock around SDK calls. No new monitor or reverse lock edge. All physical writers must obey the same main lane; unmediated legacy writers remain a future wiring prerequisite.

setOwn ordinary throw may have written; never normalize to success. S.install's catch/finally sweeps all6. clearOwn ordinary throw similarly becomes sticky CLEAR_SETTER_FAILED even if a later read is null. read failure uses existing READ_FAILED→GETTER_FAILED; FOREIGN uses existing sticky FOREIGN_PRESENT. No automatic no-entry receipt, C FREE or root settlement. Fatal Throwable propagates; no blanket recovery assertion.

## 6. MainActivity seam and separable OriginalAPort

Current M imports42–47 / implements125–130, setters3227–3232 and callbacks3291–3457 are the exact future migration seam. Setters currently point to this@MainActivity and legacy callbacks operate on its fields. **They remain unchanged now and in the selected dormant implementation.** Future separately authorized wiring must retire these SDK delegate assignments and make all six slots target one original proxy; merely adding dormant types does not mediate today's callers or enforce app-wide once.

OriginalAPort split: **YES, separable.** Proxy requires only existing WeakIngress; SlotPort requires original guidance, proxy and its binding/key. Neither requires a concrete OriginalAPort, UI, TTS, recognizer or checkpoint. Tests can compose the existing real core with its deterministic original-A fake. No missing HostIngress API or product wiring is required to compile either type.

Actual per-getter checkpoint, audio/focus/recognizer/local-revision/UI chains remain OPEN ADAPTER in a later slice. Neither proposed type receives a Checkpoint at all, so no field/closure/async checkpoint retention is permitted. Future OriginalAPort must keep each checkpoint in one synchronous call and bracket every getter/effect. A closed checkpoint can retain its raw stamp if saved: D203/D205 qualification preserved, no unconditional leak-freedom claim.

## 7. Implementation evidence plan, not executed evidence

Future scope: two named production files and matching `LegacyGuidanceDelegateProxyTest.kt` / `LegacyGuidanceSdkSlotPortTest.kt`. Existing P/C/E/F/H/L/V/O/HostIngress/Slots and their tests stay unchanged; no MainActivity/KNApplication or OriginalAPort/product wiring. Minimal test-only Gradle dependencies/config are allowed if needed for the following harness, clearly separate from production behavior.

1. Real Android Kotlin compilation against the unchanged pinned artifact must compile the actual final proxy implementing all six real interfaces and all17 exact overrides. The typed SDK property writes in SlotPort prove same object assignability to every delegate type. Compile the actual getter/null setter expressions. Do not replace SDK interfaces/classes with homemade declarations or count fake compilation as vendor evidence.
2. Deterministic offline harness: Robolectric-controlled main Looper plus test-only mocking of KNGuidance and SDK payload instances/accessors (including final methods where required). SDK constructors, initialization, navigation, native code and real callbacks must not execute. Main/no-main/worker cases use controlled threads/barriers, never sleeps; no production lane injection or stored arbitrary lambda added to Proxy. Confirm the actual production Looper gate before dispatch. If the environment cannot execute a case, record OPEN rather than invent PASS.
3. Use actual proxy methods and actual WeakIngress/core with a test OriginalAPort. Exercise every mapping with same payload references, nullable inputs, opaque throwing-on-traversal lists, false/default voice, wrong guidance, pre-entry, detached and explicitly cleared weak target. No forced-GC nondeterminism. Verify zero port effects on denial and exact pass-through on admission. Test strong field graph structurally; never call a raw getter to manufacture identity.
4. Use the actual SlotPort against intercepted SDK getters/setters with backing fake six fields. Count each typed getter/setter and same-proxy identity; verify all slot mappings, null/own/foreign/throw, exact original mismatch, off-lane0 access, immediate foreign change before clear, write-then-throw ambiguity, readback failure and all6 continuation. Integrate existing S with a real fake-composed endpoint so R1/R2 cleanup/sticky evidence remain exercised. Never allow mocks to execute original SDK code.
5. Focused adapter tests + existing relevant/full Android unit and debug compile, then exact implementation-head CI. Preserve source inspection of field graph and no resolver/queue/getter in proxy. CI build is compile evidence, not physical SDK-entry proof. Known artifact-quota-only failure must remain reported as overall FAILURE; no quota-driven reruns.

This plan fixes the public/internal adapter boundary without adding a core API or an injectable production context resolver. Test harness dependencies are test-only; mocked SDK behavior is deterministic app-side evidence, not SDK runtime truth.

Main-lane guard closes off-lane adapter effects by rejection and serializes admitted callbacks under the stated writer discipline. Reentry on the main lane remains handled by the core's fresh checks. **Bounded two-worker core evidence remains OPEN EXECUTED EVIDENCE**; Looper rejection tests do not replace it. **Actual synchronous SDK callback inside INIT/NEW remains OPEN EXECUTED EVIDENCE** and requires separate authorization. No task here establishes physical wiring, clean baseline or SDK idle.

## 8. State, provenance and one successor

D206 performs static binary/source review only. No new test/build/CI execution. Inherited D204 implementation `ab9288a80db6e28e6339521757c462af7caf6f20`, run36311610844/job108598509256: model479/479 PASS; Android unit/compile and debug PASS; artifact quota FAIL; overall workflow FAILURE. That build contains no new actual proxy and is not its compile-signature evidence.

Product unchanged: actual proxy/adapter absent, product caller absent for dormant cores; legacy MainActivity remains. G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; Fuel OFF; planning_dispatch=false; version0.5.21/code50. No C FREE, active reinit, B/readiness/provider change. Production C UNKNOWN_BASELINE; app-wide once/no-reuse NOT ENFORCED; SDK idle NOT PROVEN.

**Exactly one NEXT EXACT TASK: DORMANT KAKAO SIX-INTERFACE PROXY / SIX-SLOT SDK ADAPTER IMPLEMENTATION + COMPILE-SIGNATURE / DETERMINISTIC ADAPTER TESTS ONLY.**

Implement only the two frozen dormant adapters and compile-signature/deterministic adapter tests described here. Keep OriginalAPort implementation and product wiring out. Selected, not started. STOP.
