# PHASE 5 G6 D257 — Exact-W SDK route-option / error-dialog writer exclusion

Date: 2026-09-29 KST. Evidence-only; no implementation.

## 1. Authoritative starting point and result

Starting remote main was verified as `06b86616ad9639f6649d9027c33ec5cb902c3243`. MASTER → PHASE → CURRENT_HANDOFF were read in order, then current-main D256 and D255. No post-pin D257/branch/unreachable result was searched or reused. D253/D254 app-custody analysis and D256's getter, INIT, NEW, read-set, writer inventory and terminal analyses were not restarted.

**Writer exclusion contract: C — NOT SUPPORTED on the examined pinned/public SDK surface. NEW remains BLOCKED: YES. Direct implementation blocker: YES. Smaller prerequisite: YES. INIT remains D252 READY bounded.**

This is a bounded conclusion: the concrete public controls examined do not implement the required exclusion. It is not a claim that an undisclosed vendor contract could never exist. Official-document search absence alone is not the proof. Positive static paths show that hiding/adding menu items, clearing the current component delegate, or dismissing a dialog does not invalidate previously retained option writers.

Required interval: NEW admission/submission → private deferred route/n2/e work → every possible deferred W priority/avoid read. D256's callback multiplicity/native limits, terminal receipt NONE established and permanent never-retarget-W NOT SUPPORTED remain. Closing one menu path would not imply NEW READY.

## 2. Artifact revalidation and source scope

Actual file `/workspace/scratch/9c3e580a576b/knsdk_ui-1.12.8-hotfix02.aar` was read and independently rehashed before this inspection.

| Identity | Fresh D257 result |
| --- | --- |
| Coordinate | com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02 |
| Byte count | 31,732,161 — MATCH |
| AAR SHA-256 | 685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f — MATCH |
| KNNaviView.class SHA-256 | d0bbafd199743ccaa317af6fec80b1653d076ef98a377c7c93fab2b3fc72ce50 — MATCH |
| n2/e.class SHA-256 | 3fb31f2b5a24327b51ab5416dd419c9ec7e6a89e755da408d9474ae68c44ea2a — MATCH |

The AAR's classes.jar bytes were compared byte-for-byte with the existing D256 scratch JAR before reusing its static disassembly/index. New bottom-menu verbose disassembly/metadata inspection was confined to scratch `d257-static/bottom-v.txt`. No SDK class loading, initialization or execution occurred. D255's original cache provenance and failed direct transfer remain unchanged; no new download success is asserted.

W = com/kakaomobility/knsdk/ui/view/KNNaviView. B = com/kakaomobility/knsdk/ui/component/KNComponentBottomMenuView. Other abbreviated class names carry com/kakaomobility/knsdk/. PCs are offsets within the named method. D256 provides the inherited exact field/load definitions; this audit follows only ingress, retention and exclusion controls.

Official sources retrieved/researched (2026-09-29 KST):

| Source | Used for |
| --- | --- |
| https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/ | UI reference index; indexed content identifies v1.12.8-hotfix02 |
| https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNComponentBottomMenuView.html | Custom menu API |
| https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNComponentBottomMenuView.html | useGuideCancel property and custom menu description |
| https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNNaviView.html | Public navigation/state/callback functions, guideCancel, drive-result dialog flag |
| https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNNaviView_StateDelegate.html | State/popup/custom-button notification contract |
| https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNNaviView_GuideStateDelegate.html | Guide-state notification surface, indexed official content |
| https://developers.kakaomobility.com/reference/android-ref-kotlin/enumerate-KNNaviViewState.html | View-state meanings |
| https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRouteConfiguration.html | Vehicle/routing configuration, not UI writer custody |
| https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNDriveGuidance | Guidance operations/automatic rerouting candidate |

Search included official route-menu controls, error-dialog suppression/customization and visibility. Community/Devtalk, iOS controls and unrelated search results were not used as authority. Some live page extraction omitted property/header blocks that official indexed results exposed; this limitation is retained. The static API/metadata and implementations supplied the cross-check; no missing rendered property was treated as proof of API absence. No official source found promised an exact-W retained-listener drain or writer exclusion spanning NEW. No support contract was inferred from a JVM-public obfuscated helper.

## 3. W$g$a ingress, capture and lifetime

### Construction and installed delegates

W's constructor creates W$g(this)@1162..1168 and stores S0@1172. W.onAttachedToWindow installs S0 on W.D (the bottom menu component) using B.setDelegate$app_knsdk_publicKnsdk_uiRelease@162. Detach passes null to that setter@166; a later attach installs S0 again. This controls the component's *current* forwarding target, not already-created dialog closures.

The ordinary menu-open paths include W$f.bottomViewOnMenu → getBottomMenuComponent → B.a(float,boolean)@50 and W$w.mapViewDidSingleTap → the same B method@204. B.a(float,boolean) changes volume-setting presentation and toggles private show@17. B's visibility Runnable permits show behavior in DriveNormal/DriveHighwayMode, otherwise hides; it can write View.VISIBLE@86. There is no exact NEW admission marker in this visibility logic.

B.initialize$app_knsdk_publicKnsdk_uiRelease creates the default FULL_ROUTE, ANOTHER_ROUTE, CANCEL_ROUTE and CANCEL_VIA items, then adds them via a(List)@350. Item creation attaches an OnClickListener that captures B and the menu item. B.a(B,Item,View) dispatches to a(int,Boolean,boolean)@68/@90. Its MENU_ANOTHER_ROUTE branch calls bottomMenuViewAnotherRoute@69 after optional menu-hide animation. The scanned direct interface call site for this action is this dispatch branch; other bottom-delegate uses found in W$n/W$w concern other actions and are not falsely counted as another-route writers.

### Dialog/result path

W$g.bottomMenuViewAnotherRoute:
- reads destIndoorFlag@4 and returns if true;
- otherwise creates j2/s (route-option DialogFragment);
- reads current avoid/priority@21/@28;
- creates W$g$a with this exact W@31..39;
- passes it into j2/s constructor@42 and submits the dialog to helper j2/a@52.

The indoor flag is a route fact, not a public exclusion lease. It cannot be set arbitrarily or relied on for all NEW intervals.

j2/b, the helper, holds a weak Activity reference; it checks isFinishing/isDestroyed before FragmentTransaction.add and commitAllowingStateLoss@73. This is a host-validity check at creation, not an existing-fragment drain.

j2/s constructor stores the Function3 in field c@26, plus initial/current option values. W$g$a.a strongly captures W. The dialog's close control installs n2/d wrapping j2/n. j2/n.onClick compares selected values with the dialog's initial values; when changed, it invokes c(dialog,avoid,priority)@60 and only then dismissAllowingStateLoss@70. n2/d supplies a 1,000ms click debounce, not NEW identity, cancellation or a one-shot lifetime guarantee.

The resulting W$g$a callback stores previous/current avoid and priority through the D256-identified setters: current avoid@48 and current priority@65, then analytics@74 and reRouteWithRouteOption@80. W.b() obtains drive guidance and calls reRouteWithPriority@35 when applicable. This can generate more route/error work; it does not directly create n2/e in this particular method.

### Before/after submission separately

| Case | Finding |
| --- | --- |
| Dialog/result closure created before NEW | Can remain reachable across a later NEW submission. NEW does not revoke j2/s.c or W$g$a.a. No required NEW-aware check in the result callback |
| New dialog created after NEW submission | Not excluded by an exact NEW lock; ordinary eligible menu actions can create it. State/indoor/host checks may prevent a specific attempt, but are not universal interval guarantees |
| Retention duration | Reachability of fragment/listener, not a certified finite lifetime. Dialog has 5,000ms hide-delay configuration, pause stops its timer and hideAction dismisses; timeout is not no-later-invoke proof |
| View destruction | j2/s.onDestroyView nulls binding k@6, not callback c. Framework disposal is not an SDK exact-W retained-callback invalidation contract |
| Callback failure | Callback precedes explicit close-path dismissal; a thrown callback can prevent that following dismissal. No exclusion receipt is issued |

Thus blocking future menu clicks alone cannot revoke the old W$g$a closure. Conversely the existence of retention is not a claim that every dismissed Android dialog will receive a new physical click; it means there is no supported drain contract that makes all retained or already-dispatched executions impossible.

## 4. Error-dialog c/e/g/o ingress and exact listener mapping

Ingress includes n2/e error → access$handleError → W.a(KNError,KNTrip), and public guidanceRouteUnchangedWithError(G,error) → G.trip → the same W.a@26. App delegate-effect rejection does not intercept n2/e's private direct call.

W.a switches on error code and calls static factory m2/h$a.a(Activity, six Strings, int, listener1, listener2). The concrete listener targets are resolved from W's invokedynamic bootstrap table; the four writer overloads here take (W,DialogInterface,int), not the same-letter retry overloads taking W/error/trip.

| Writer | Exact error branch / creation | Buttons and capture | Mutation and follow-up |
| --- | --- | --- | --- |
| g | 20011/20012/20013 road-event errors; indy#10@1132; factory@1150 | Second/negative button label_ignore_directions; first/positive label_safety_drive. Writer captures W only, not error/trip | Saves old avoid@n0@15; l0 |= RoadEvent@25; calls W.b reroute@28 |
| e | 20414/20415 no free-road / no ferry-excluded route; indy#15@1558; factory@1575 | Second/negative label_confirm; first/positive label_safety_drive. W only | k0=m0@13, l0=n0@19; W.d via rollback if t0 differs from Not, otherwise W.b reroute |
| c | 20413 no motorway-excluded route; indy#17@1735; factory@1753. Bike test changes illustration choice | Second/negative label_confirm; first/positive label_safety_drive. W only | Same restore@13/@19 and conditional rollback/reroute as e |
| o | Generic fallback@2041..2131 for unhandled codes; indy#21@2111; factory@2124. Special C020/20416 use another branch | First/positive label_confirm, no second button. W only | Restores k0@14/l0@20; W.d@23; additionally DialogInterface.dismiss@26 |

No neutral button is installed by this factory. The labels above are resource identifiers, not invented translated captions. All four branch callers setCancelable(false) immediately after factory return: @1154/@1579/@1757/@2128.

Factory details matter:
- m2/h$a.a wraps incoming OnClickListeners in m2/e and places them in m2/d.b (positive) and .c (negative).
- m2/d.a creates an Android Dialog and attaches button View.OnClickListeners. Its positive and negative click wrappers both **dismiss@14 before invoking retained DialogInterface.OnClickListener@55**.
- The writer therefore can run *after* dismiss. o's extra dismiss is later still.
- m2/d.a checks Activity.isFinishing/window token before show@652, then returns the Dialog. It initially configures outside-touch cancellation, but W's error branch explicitly applies setCancelable(false); no effective cancel/drain guarantee is inferred from either property.
- m2/h$a has a same-context existing-dialog reuse branch. This is not an exact-W registry or a no-stale-listener guarantee. A new error can return an existing dialog rather than install the newly constructed listener. It supplies no admission fence, no NEW ID and no callback drain.

### Lifetime, lifecycle and retry

The button holds a wrapper, which holds its captured W listener. W does not expose an exact private error-dialog handle or a supported revoke-all-old-listeners operation. No inspected cancel/detach/guide-end/release path establishes clearing of every retained m2/e listener or queued invocation.

Separate retry overloads a/b/c(W,KNError,KNTrip,DialogInterface,int), selected by other error branches (water-source, truck, urban restriction groups), capture W+error+trip. They may adjust trip configuration and read W options, then create another n2/e and resubmit routeWithPriority. These are distinguished from the c/e/g/o option writers: not every writer directly creates n2/e, but error handling permits additional continuation work.

Activity destruction may tear down windows/fragments through framework behavior. That is neither a documented exact-W listener drain nor a guarantee that a previously dispatched invocation cannot run. guideCancel and guidanceGuideEnded alter guidance/view state; KNSDKRelease performs global cleanup; onDetachedFromWindow clears the current component delegate. None is promoted to exclusion or terminal receipt. An old callback can also create an error dialog after those app-local state transitions unless an independently proved SDK rule prevents it. D256's limitations remain.

## 5. Public/supported control candidates

Official docs were checked against exact implementations and, for the bottom menu, Kotlin metadata. A supported *presentation* control is not a supported *writer-exclusion* control.

| Declaring surface / candidate | Official/static behavior | Timing, persistence and exclusion judgment |
| --- | --- | --- |
| B.useGuideCancel / setUseGuideCancel(boolean) | Documented cancel-item control. Setter only writes B.i@2. B.c checks this flag for MENU_CANCEL_ROUTE and sets its visibility | Per-component flag, does not gate ANOTHER_ROUTE, j2/s.c or c/e/g/o; no retained listener invalidation regardless of application time |
| B.setCustomMenu(List<KNCustomBottomMenuItem>) | Officially adds custom entries. Pinned code accepts nonempty size≤4; empty or >4 throws. a(List) creates and addView-appends items, without removing defaults | Not custom replacement or suppression. Applying before NEW does not remove default another-route or old closures. No drain/lifetime guarantee |
| W.bottomMenuComponent/getBottomMenuComponent | Public getter returns W.D. Other public component getters include map, bottom, direction and speed components | Exact component access is possible; access alone grants no immutable-visibility or callback exclusion contract |
| B show/hide | setShow(boolean) is private. hideAction() changes show=false; timer and state handlers manage presentation. Internal checkVisibility posts a main Handler Runnable | Hide can be changed by menu/map events and SDK state handling; no token or persistent lock. Already-created dialog is independent |
| Component visibility | Ordinary View visibility and SDK checkVisibility/state handling | B visibility Runnable writes VISIBLE in eligible states; presentation is mutable and does not gate retained writers |
| B.delegate | JVM public get/setDelegate$app_knsdk_publicKnsdk_uiRelease; metadata delegate flags1792, getter/setter flags0 = internal | Unsupported external hook for this contract. Even hypothetical nulling only changes current h; attach reinstalls S0, retained W$g$a/error listeners bypass it |
| W.stateDelegate / guideStateDelegate | Public notifications; state/popup/custom-menu callbacks return Unit, no documented veto/cancel token | Monitoring popup open or rejecting app effects does not intercept private option putfields or drain old listeners |
| Route configuration / another route | Vehicle/route constraints and options; B's another-route dispatch and W$g indoor check are concrete behavior | No supported disable-another-route/result-owner lease found. Changing route/car/indoor semantics is not accepted as UI exclusion |
| KNDriveGuidance.useAutoReroute | Documented automatic reroute policy | Not consulted by the option-store sites; cannot retroactively undo their writes or revoke error listeners. Not an exact-W UI lock |
| UI interaction enable/disable | Inherited Android View surface, not a documented SDK writer exclusion contract | May affect new touch interaction, not all deferred callbacks/dialogs; see §6 |
| Error handling customization | W.guidanceRouteUnchangedWithError forwards into W.a; n2/e calls error helper directly | No public error-consumed boolean, private-NEW error ownership hook or replacement dialog factory identified in W/B public API and official references |
| Error-dialog suppression | No supported all-error-dialog disable/drain API found in the scoped cross-check | NOT SUPPORTED for c/e/g/o. Absence claim bounded to inspected surface, not inferred only from search results |
| W.guidanceGuideEnded(G,isShowDriveResultDialog) | Public flag for drive-result popup only | Does not control route-error dialogs, j2/s or already-created listeners |
| W.getViewState / guidance state | State observation; W.setViewState is private. SDK transitions propagate component state | State value is not an exclusion lifetime. No supported freeze-through-all-NEW-reads contract |
| onAttached/onDetached | Installs/clears B current delegate; attachment can reinstall it | Not permanent; no retained closure sweep/drain |
| guideCancel / guidanceGuideEnded / KNSDKRelease | Guidance/view/global cleanup as established in D256 | No exact-W writer suppression issuance, retained-listener drain or all-read lifetime; no terminal relabelling |

Kotlin metadata confirms useGuideCancel public: property flags1798, getter/setter6; delegate is internal despite JVM-public methods. setCustomMenu is an ordinary public documented API. Internal/mangled methods, synthetic setters, direct obfuscated fields, reflective calls and private helpers are **not selected** as supported ASRA solutions.

No candidate meets all eight required conditions: public support, exact W identity, pre-submission establishment, all-read lifetime, old-closure handling, no SDK re-enable, execution rather than presentation exclusion, and SDK rather than app-local enforcement. Therefore no honest issuance point/precondition/lifetime/invalidation/failure contract can be specified as SUPPORTED.

## 6. Raw View operations and retained work

W and exposed components are Android Views, so normal visibility/enabled/clickable and parent view operations are mechanically available. No such code was added.

| Proposed operation | Why it is insufficient for this audit |
| --- | --- |
| View.GONE | Hides a view; SDK visibility work may alter it. Does not revoke an existing DialogFragment or captured W listener |
| isEnabled=false / isClickable=false | Interaction settings on the addressed View, not a transitive child/dialog/queued-callback drain |
| removeView | Can invoke detach and clear current delegate; existing closures retain W, and attach restores SDK delegates |
| Overlay / touch blocking | Future input interception only; no authority over old private callbacks, separate dialog windows or error-generated work |
| Dismiss a known dialog | Not a callback join. The SDK button wrapper itself dismisses before invoking writer. No public exact private-dialog ownership registry was identified |

The distinction is not that Android APIs are unusable. They are not the required KNSDK-supported exact-W writer-exclusion contract. No production workaround, forced hide, delegate nulling, overlay, touch blocker or automatic dismiss design is authorized.

## 7. Old error/listener → newer NEW interval scenario

The requested sequence is **not made impossible by the inspected SDK contract**:

1. An old NEW/error delivery reaches W.a and creates/retains a listener.
2. The app starts a later launch/NEW interval on the same W.
3. The retained listener executes (for example c/e restores m0/n0, or g updates avoid).
4. A later n2/e reads W.k0/W.l0 as established by D256.

A same-Activity path suffices; Activity replacement is not required. NEW has no identified operation that revokes the old dialog/listener. Neither listener invocation nor its option putfield checks the new app launch identity. Another-route dialog selected values can likewise be applied after a later submission. Already-posted/private error callbacks add another retained-work surface.

This is a permitted static ordering / missing exclusion proof, not a claim of an observed runtime trace. Physical event scheduling and framework disposal may affect a particular run, but are not a universal contract. FIRST/H/O/current-launch rejection may suppress app-visible effects; it cannot undo SDK field writes that already occurred. Different W avoids writing the *same Java fields* but does not prove independence when old work can still act on shared G or SDK globals.

## 8. Current ASRA configuration, narrow inspection

At the pinned MainActivity.kt, attachNavigationViewSafely (around2455) creates `KNNaviView(this).apply { useDarkMode = true }`, assigns naviView, replaces canvasHost children, attaches the view and resumes mapComponent.mapView.

No useGuideCancel, setCustomMenu or bottom-menu writer-suppression configuration appears in the inspected construction/configuration path or targeted candidate-name search. Thus the relevant default SDK menu/error behavior remains. App-owned search/route-option button enablement is separate and was not treated as SDK menu exclusion. No broader MainActivity/callback/custody audit was performed and no source was changed.

## 9. Decision and preserved state

**C — NOT SUPPORTED**, bounded to the exact pinned/public surfaces examined. The concrete remaining writer paths are j2/s.c → W$g$a and retained m2/e → c/e/g/o, plus private error/retry continuation creation. There is no supported issuance/precondition/lifetime to record; these are **N/A, not invented**.

NEW BLOCKED YES; INIT D252 READY bounded preserved; direct implementation blocker YES; smaller prerequisite YES. D256 callback at-most-once/no-later-invoke remains UNPROVEN; native/external closure OPEN/UNRESOLVED; terminal receipt NONE established; permanent never-retarget-W NOT SUPPORTED. No NEW readiness or semantic change is approved.

D242/D245/D247/D250/D251 CLOSED bounded; R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO. Version0.5.21/code50 unchanged.

Source/test/Gradle changes=0. Test/build/compile/CI/vendor/native/device executions=0. No route/provider/Fuel call, AWS/secret operation, waypoint mutation, SDK execution, Kakao contact or product change. Static inspection/public-document research only.

Four docs-only paths: this new D257 audit and latest prefixes in CURRENT_HANDOFF, TEST_STATUS and FUEL_DETOUR_CONTRACT. Existing history retained without deletion/rewrite. No AAR/class/disassembly committed. Commit uses [skip ci]; final commit/main SHA is reported after publication verification.

## 10. Exactly one NEXT EXACT TASK

**EXACT ACTIVE-TRIP DESTINATION-CHANGE SUPPORTED-OPERATION ALTERNATIVE DESIGN / EVIDENCE ONLY**

Scope: for the same intended active-trip destination-change operation, determine whether one supported public SDK operation/contract can express the required change without relying on the unexcludable W option writers identified here. Define the minimum semantic requirements and assess a bounded supported candidate against them; if no adequate candidate is evidenced, retain the blocker. Do not silently change product semantics or replace NEW with direct G.startWithTrip/extra INIT seeding. Shared-G effects, consumed-C no-reuse and D256 unresolved callback/native/terminal limits remain constraints.

This selects a semantic/design evidence prerequisite because the current exact-W exclusion route is not supported. It is not implementation authorization, a broad redesign, another repeat of D256, or an instruction to contact Kakao. No alternative is approved by D257 itself.

Selected, NOT STARTED. STOP.
