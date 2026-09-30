# ASRA — GPT-6.1 Sol development and runtime migration plan

Policy version: 1.6. Decision/evidence date: 2026-09-30 Asia/Seoul.
Status: **DEVELOPMENT POLICY EFFECTIVE AFTER D285; RUNTIME DOCUMENTED ONLY / NOT ACTIVE.**
This is a user-directed policy migration, not D286 or a post-D285 independent audit.

## 1. Decision and effective boundary

D285 completed under the previous GPT-6 Sol development policy. New work after D285 uses the matrix below. Completed work and already-started task provenance remain valid; no historical model selector is rewritten. GPT-6 Astra is retained for critical architecture and final gates. The user separately selects GPT-6.1 Sol as a future runtime primary-reasoning candidate, subject to Phase 7 evidence and authorization.

Input main `65d01e895e45682e3769c940668aaaac3fb86440` matched. D285 implementation compare `396d77265fa622b6af4b8f154fb83282c15430e9 → 4457fc370a1ce6d1e537e0f03b353725db72f226`: ahead1/behind0, new source1 + test1 only. Closeout compare `4457fc370a1ce6d1e537e0f03b353725db72f226 → input`: ahead1/behind0, docs4 only. No unexpected source/test changes. Required MASTER → PHASE PLAN → HANDOFF → D285 provenance → D284 design read in order. This task changes only MASTER, PHASE PLAN, HANDOFF and this plan; tests/build/CI/provider/API/runtime executions0.

## 2. Official OpenAI evidence snapshot

Official facts below are dated observations; the development matrix and ASRA gates elsewhere are **internal user-directed policy**, not OpenAI requirements or measured ASRA performance.

[OpenAI GPT-6.1 Sol model documentation](https://developers.openai.com/api/docs/models/gpt-6.1-sol), opened 2026-09-30:
- Model ID `gpt-6.1-sol`; positioned for complex coding/computer/professional work with near-Astra quality at lower cost. ASRA must still compare its own tasks.
- Reasoning efforts: low, medium (default), high, xhigh, max. Context1,050,000; maximum output128,000 tokens.
- Standard API text snapshot per1M tokens: input$2, cached input$0.10, output$10; cache writes$2.50. Above272K input, the page specifies full-request input/cache2x and output1.5x; mode/regional/tool charges may also apply.
- Tool calling uses Responses API; Chat Completions support excludes tool calling. Text/reasoning selection does not establish audio-model capability.

[OpenAI ChatGPT Work/Codex rate card](https://help.openai.com/en/articles/11481834-chatgpt-rate-card-business-enterpriseedu-credit-based-pricing), opened 2026-09-30. Standard credits per1M tokens:

| Work/Codex model | Input | Cached input | Output |
| --- | ---: | ---: | ---: |
| GPT-6.1 Sol | 50 | 2.5 | 250 |
| GPT-6 Sol | 50 | 5 | 250 |
| GPT-6 Astra | 250 | 25 | 1,250 |
| GPT-6 Luna | 2.5 | 0.25 | 12.5 |

This is a Business/Enterprise/Edu credit-billing snapshot, not an API-dollar table, personal-plan allowance or a promise about the user's remaining usage. Token totals and supported mode determine charges; no fixed per-task cost or speedup is promised. Verify current applicable terms before spending/activation.

## 3. Development model policy

**GPT-6.1 Sol handles most design, audit and implementation. GPT-6 Astra adjudicates critical architecture and final gates. GPT-6 Luna assists low-risk repetitive work.**

The policy balances ordinary delivery with explicit escalation. It does not remove architecture review or lower any source/evidence/safety gate. Reasoning choice is a working policy, not a guarantee of correctness. Routine independent audit remains a distinct task with its own source/evidence review even when the same model family performed implementation.

## 4. Task-class → model/reasoning matrix

| Task class | Default or escalation |
| --- | --- |
| Kotlin implementation; deterministic tests; debugging; narrow repairs; native bridges; CI/CD; refactoring; repository work; ordinary bounded slices | GPT-6.1 Sol / Medium |
| Routine design/evidence and post-implementation independent audits; bounded cross-file review; implementation planning; evidence synthesis without critical dispute | GPT-6.1 Sol / High |
| Multi-subsystem architecture; contradictory contracts; authority/ownership disputes; production activation design; critical safety boundary; irreversible architecture affected by difficult official evidence; unresolved critical Sol-audit ambiguity | GPT-6 Astra / Medium, with material reason recorded |
| Critical blocker/final router audit; justified atomic enablement final audit; V1/release-candidate safety and architecture gate | GPT-6 Astra / High, sparingly |
| GPT-6.1 unavailable or regression requires fallback; compatibility for already-started historical task | GPT-6 Sol / justified prior setting; legacy fallback only |
| Low-risk repetitive/high-volume mechanical support | GPT-6 Luna / appropriate setting; no final critical authority |

## 5. Why GPT-6.1 Sol becomes the workhorse

This is the user's resource-allocation decision, informed by the official positioning and dated rates in §2. ASRA has not yet measured a quality/cost/latency advantage on its own workloads. Default ordinary work moves to 6.1 Sol; unresolved critical architecture still escalates. Changes must remain bounded and evidence must distinguish source proof, JVM fakes, CI and real-device behavior.

## 6. Where Astra remains mandatory/preferred

Under ASRA policy, Phase 7 retains one Astra High critical/final router audit; Phase 9 retains an Astra Medium/High final audit with 6.1 Sol Medium fixes. Astra Medium is preferred when a material architecture/safety responsibility dispute exceeds the ordinary audit scope. Astra High is reserved for justified critical blockers, atomic production enablement and release safety. Record the exact reason rather than routinely assigning all independent audits to Astra.

## 7. Legacy GPT-6 Sol fallback status

GPT-6 Sol is LEGACY DEVELOPMENT FALLBACK / IN-FLIGHT-TASK COMPATIBILITY ONLY. New tasks use it only for 6.1 unavailability or demonstrated regression. Historical D285 selectors/results remain as written. Runtime GPT-6 Sol is a fallback/rollback evaluation candidate where available; approval is evidence-based, not automatic. Historical GPT-5.6 fallback candidates remain historical.

The unstarted post-D285 audit keeps its exact scope. The newest HANDOFF prefix supersedes only its model/reasoning selector to **GPT-6.1 Sol / High**; it does not execute or expand the audit.

## 8. ASRA runtime target architecture

**PLANNED router: LOCAL/CODE → GPT-6 Luna (`gpt-6-luna`) → GPT-6.1 Sol (`gpt-6.1-sol`) → GPT-6 Astra (`gpt-6-astra`).**

LOCAL/CODE performs deterministic validation/safety/state work; Luna handles eligible simple extraction/routing; 6.1 Sol is the primary complex text/reasoning candidate; Astra handles approved escalation. Routing need not invoke every tier on every turn. Define eligibility, retry budgets, escalation and failure behavior from evaluation. Highest reference score alone does not make Astra the production default: latency, cost and escalation policy matter.

All action proposals still pass **Natural Language → Action Schema → Validation/Safety → exact tool execution**. Free-form output cannot bypass that boundary, including during fallback, shadow comparison or rollback. Future tool integration must evaluate/use Responses API for GPT-6.1 Sol; approve endpoint/tool/schema compatibility and rollout explicitly. Existing production API/config is not silently switched.

## 9. Phase 7 migration/evaluation gate

Use a fixed, versioned, representative dataset with held-out regressions and accepted action/clarification labels. Compare candidate 6.1 Sol, available current GPT-6 Sol fallback/reference and Astra on difficult cases. Keep prompt/schema/tool/router versions, effort and test conditions reproducible.

Required domains:
- Korean navigation and ambiguous/colloquial/slang commands.
- Place/address reasoning, waypoint/route modification, toilet/fuel and multi-condition navigation.
- Action Schema generation and exact tool selection.
- Current-information/news/web-backed answers and evidence quality.
- Clarification, safety refusal, malformed/incomplete requests and retry/escalation behavior.

Required measurements:

| Area | Evidence |
| --- | --- |
| Action and safety | Schema correctness; exact tool/action correctness; dangerous wrong-action regressions; destination/parameter accuracy; tool-call validity |
| Interaction quality | Clarification quality; error/hallucination taxonomy; safe refusal and recovery |
| Performance | Latency p50/p95; input/output tokens; cached-input utilization |
| Cost | Per interaction; navigation session; active driver/day/month |
| Routing stability | Retry rate; Astra escalation rate; fallback rate; availability/limit failures |

Publish baseline, failure classes and data-derived acceptance rules before promotion. Do not invent arbitrary numeric superiority thresholds. Record quality/cost/latency tradeoffs and approved budgets; lack of baseline evidence prevents promotion.

## 10. Offline/shadow/staged/production progression

| Stage | State and gate |
| --- | --- |
| 0 | DOCUMENTED ONLY — current state; no runtime code/config change |
| 1 | OFFLINE EVALUATION — fixed dataset/reference comparison; no navigation side effects |
| 2 | SHADOW / NON-ACTION VALIDATION — optional if later architecture supports safe comparison; never duplicate real navigation effects |
| 3 | STAGED PRIMARY ROUTER CANDIDATE — only after action/tool/safety regression gates pass; LOCAL/CODE and Luna retain lower-tier roles, Astra escalation |
| 4 | PRODUCTION PRIMARY — only after Phase 7 gate, documented approval and operational readiness |
| 5 | ROLLBACK READY — maintained ability to return to GPT-6 Sol or another approved model without weakening Action Schema validation |

Stage5 is continuing operational status, not permission to postpone rollback engineering until after production. Prove rollback readiness before Stage4. None of these later stages is authorized or executed by this document.

## 11. Safety promotion and rollback rules

Promotion requires **NO MATERIAL SAFETY REGRESSION**: no worse dangerous navigation-action behavior, no validation bypass and no unacceptable tool/action correctness regression. Review both aggregate results and critical individual failures. Cost savings cannot excuse unsafe action behavior.

Reject the candidate or immediately roll it back for unsafe Action Schema/tool regressions, materially increased malformed calls, unstable retry loops, unacceptable driving-interaction latency, approved-budget overrun without quality justification, significant production telemetry regression, or unstable required availability/rate limits. Route only to an approved fallback; if none is eligible, stop affected model-backed actions safely. Rollback preserves validation, authorization, provenance and telemetry.

## 12. Cost/cache/latency telemetry

Record model/version, reasoning effort, uncached input, cached input, output, cache hit ratio, latency, retry, fallback and Astra escalation. Account separately for applicable cache-write/tool/mode costs. Aggregate per interaction, navigation session and active driver/day/month.

Evaluate caching for long stable prefixes/system contracts. Measure actual hits and total billed cost; no fixed hit rate or saving is promised. Revalidate the dated API snapshot in §2, including long-context/mode premiums, before approval. Work credits do not estimate app API billing or personal subscription allowance.

## 13. Voice/realtime separation

GPT-6.1 Sol is a text/reasoning choice; it does not automatically select ASRA's realtime/TTS voice model. Phase3/6 still own conversational Korean voice, barge-in, navigation-audio priority, interruption/resume and latency. Existing voice requirements and Phase8 device evidence remain required.

## 14. Current status and preservation

**DOCUMENTED ONLY / NOT ACTIVE for runtime. Development v1.6 effective after D285.** No source/test/backend/Gradle/Manifest/workflow/MainActivity/KNApplication/AWS/secret/provider/model-API/runtime config change. No D285 independent audit or Phase5 functional work performed. MASTER and PHASE PLAN move1.5→1.6; historical D285 provenance/HANDOFF text preserved. Fuel OFF, planning_dispatch=false, G6-ACTIVE/EXEC OPEN, production/real-call authorization NO, active reinit NOT AUTHORIZED; all prior bounded/blocked/unresolved states remain unchanged.

## 15. Reverification before activation and next task

Before production approval, re-open official model and rate/price documentation; verify exact ID/access, current endpoint/tool capabilities, context/output/reasoning limits, pricing/cache premiums, rate limits/availability and applicable data/operational requirements. Repeat relevant representative regressions under the intended deployment settings. This plan alone is not an activation receipt.

Exactly one NEXT EXACT TASK, not started: **GPT-6.1 Sol / High — POST-D285 DORMANT PER-ACTIVITY VIEW MUTATION-EXCLUSION CORE INDEPENDENT AUDIT ONLY**. Task scope unchanged; only the unstarted selector supersedes v1.5. STOP.
