# ASRA — LEARNING & DATA FLYWHEEL

Status: V1 planning baseline addendum
Date: 2026-09-22
Scope: conversational correction learning, user memory, global product learning, data governance and data moat

## 1. Goal

ASRA should improve from real user corrections while preserving navigation safety and user control.

A typical correction sequence:

1. User asks a question or gives a navigation request.
2. ASRA interprets it incorrectly or gives an unsatisfactory answer.
3. User rejects/corrects: "아니, 그거 말고..."
4. ASRA produces a corrected interpretation/answer.
5. When the correction is accepted, ASRA stores structured evidence that can improve future similar situations.

The system must learn without requiring uncontrolled online foundation-model weight updates.

## 2. What "learning" means in ASRA

ASRA learning is layered.

### L0 — In-turn recovery

Use the user's immediate correction to repair the current turn.

Example:
- ASRA: interprets "가는 길에 싼 데" as globally cheapest.
- User: "아니, 지금 경로에서 거의 안 돌아가는 데."
- ASRA: changes the working constraint to low-detour-first.

No persistent storage is required for L0.

### L1 — Session memory

Inside the same drive/session, keep the accepted correction as contextual evidence.

Later:
- User: "아까처럼 하나 더 찾아줘."
- ASRA should reuse the corrected constraint, not restart from the rejected interpretation.

### L2 — User-specific adaptive memory

With user controls/consent, persist stable preferences or recurring corrections for that user.

Examples:
- "싼 데" for this user usually means "price matters, but do not add more than a small detour."
- user prefers short spoken answers while driving;
- user uses a recurring nickname or shorthand for a place;
- user repeatedly rejects a particular search/routing preference.

A user-specific memory is not a globally correct fact. It is scoped to that user and must be editable, supersedable and deletable.

### L3 — Validated retrieval learning

Across users, de-identified or appropriately transformed correction patterns can become retrieval evidence.

Example pattern:
- utterance class;
- rejected interpretation;
- accepted correction;
- context class;
- confidence;
- outcome.

A later similar request can retrieve the accepted pattern and improve the first interpretation without changing model weights.

### L4 — Offline product learning

Aggregate correction evidence into:
- evaluation datasets;
- intent/schema improvements;
- tool-selection rules;
- model-router improvements;
- prompt/context policies;
- failure taxonomies;
- candidate ranking logic;
- deterministic code fixes.

Fine-tuning or model training may be considered later when technically, legally and commercially appropriate, but the ASRA learning loop must not depend on fine-tuning.

## 3. Correction event model

The logical correction event should support these fields or equivalent privacy-preserving forms:

### Request
- event ID;
- session ID or pseudonymous session reference;
- user scope when allowed;
- original utterance representation;
- locale/language;
- conversation/navigation context class;
- active feature domain: general chat / destination / place / fuel / toilet / route modification / current information / other.

### Original ASRA behavior
- original intent/schema;
- original answer or action proposal reference;
- confidence/ambiguity;
- model/router/tool versions;
- retrieval/rule versions;
- safety-gate result;
- whether an action was actually executed.

### User correction
- rejection type;
- correction utterance or derived correction representation;
- whether the user explicitly supplied the corrected intent/fact/constraint;
- abuse/sarcasm/uncertainty indicators where detectable;
- number of correction turns.

### Accepted outcome
- corrected intent/schema;
- corrected answer/action proposal;
- accepted/continued/rejected/unknown outcome;
- tool result where relevant;
- whether navigation/action was executed;
- final user confirmation when available.

### Provenance/governance
- collection purpose;
- consent/control state;
- retention class;
- de-identification/transformation status;
- data/schema version;
- source/model/tool versions;
- deletion lineage;
- promotion state.

## 4. Promotion pipeline

Do not globally learn directly from a single correction.

Promotion stages:

RAW_EVENT
→ CANDIDATE_CORRECTION
→ VALIDATED_PATTERN
→ EVALUATED_PATTERN
→ PRODUCTION_RETRIEVAL_OR_RULE
→ MONITORED
→ RETAIN / ROLLBACK / RETIRE

Higher-risk navigation/action patterns require stronger evidence than conversational wording/style preferences.

A production promotion must be:
- versioned;
- testable;
- reversible;
- provenance-linked;
- protected by regression tests;
- monitored after rollout.

## 5. Anti-poisoning and contradiction rules

User feedback can be wrong, sarcastic, malicious, accidental or context-specific.

Therefore:
- one user's correction never becomes a global truth automatically;
- contradictory corrections remain separate evidence until resolved;
- low-confidence corrections do not receive strong promotion;
- action-related patterns require independent validation;
- repeated coordinated abuse must not rewrite global behavior;
- a retrieved correction pattern is advisory evidence, not execution authority.

## 6. Navigation safety boundary

Learning may influence:
- intent interpretation;
- clarification questions;
- candidate ordering;
- conversational answer wording;
- model/router selection;
- remembered user preferences.

Learning may NOT bypass:
- Action Schema validation;
- destination identity checks;
- active-navigation ownership/generation checks;
- provider-evidence requirements;
- route safety/access gates;
- execution serialization/invalidation;
- user confirmation requirements where applicable.

Conversation can learn quickly; execution remains deterministic and guarded.

## 7. Voice-learning signals

Voice experience itself creates valuable product-learning signals.

Useful derived signals include:
- barge-in frequency;
- ASRA speech interrupted by the user;
- user saying "아니", "잠깐", "그거 말고", "무슨 말이야" and equivalent correction forms;
- repeated question after a bad answer;
- answer-length interruption;
- turn-taking latency;
- TTS completion vs interruption;
- successful conversation resume after navigation audio;
- user request for shorter/longer explanation.

These may help optimize conversational timing and style without retaining raw audio when raw audio is unnecessary.

## 8. Data minimization

Default principle: collect the minimum representation necessary for the improvement goal.

Prefer, when sufficient:
- structured intent/error labels over raw transcript;
- coarse route/context classes over exact location traces;
- derived acoustic/latency metrics over raw microphone audio;
- pseudonymous IDs over directly identifying information.

Raw voice, exact GPS history, addresses, contacts and other sensitive context should not be stored merely because the app can access them.

## 9. User control

Where user-specific memory exists, the product should provide appropriate controls to:
- enable/disable adaptive memory where required;
- inspect or reset relevant learned preferences when product design permits;
- correct an incorrect remembered preference;
- delete account-linked learned data according to policy;
- distinguish personal adaptation from anonymous/product analytics where practical.

Product policy/legal review determines exact UI and consent language before release.

## 10. What becomes ASRA's defensible data asset

The highest-value asset is a curated, provenance-rich corpus, not raw log volume.

Potential ASRA proprietary assets:

1. Korean driving-language corpus
- slang;
- dialect;
- hesitation;
- incomplete place names;
- contextual shorthand;
- noisy in-car phrasing.

2. Correction-pair corpus
- original request;
- wrong interpretation;
- user correction;
- accepted interpretation.

3. Action-recovery corpus
- wrong candidate/action proposal;
- rejection;
- corrected constraints;
- final accepted navigation action.

4. Contextual driving query corpus
- fuel;
- toilet;
- food/place;
- route changes;
- arrival constraints;
- urgency;
- detour tolerance.

5. Conversational driving corpus
- question/answer timing;
- interruption;
- barge-in;
- navigation-audio interruption/resume;
- answer-length preferences.

6. Failure taxonomy
- intent error;
- entity error;
- stale context;
- wrong tool;
- overconfident answer;
- ambiguity failure;
- TTS/timing failure;
- unsafe action proposal;
- provider-data conflict.

7. Evaluation suites
- regression cases derived from real failures;
- accepted correction benchmarks;
- per-model/per-router accuracy and recovery metrics.

8. Preference and retrieval models
- user-scoped preferences;
- global validated patterns;
- retrieval ranking/evidence.

## 11. Asset value in an acquisition

For a future buyer, "millions of raw logs" is not automatically valuable.

A stronger diligence asset is:
- clear rights and collection purpose;
- high label quality;
- documented provenance;
- low duplicate/noise rate;
- de-identification where appropriate;
- reproducible evaluation value;
- measurable product lift from the dataset;
- deletion/retention controls;
- schema/version history;
- known coverage and blind spots;
- separation of personal data from reusable product-learning data.

A large dataset without rights, provenance or quality can reduce company value because it creates legal/security/cleanup liabilities.

## 12. Metrics

Track learning quality separately from ordinary usage analytics.

Candidate metrics:
- first-answer correction rate;
- first-action correction rate;
- correction recovery success rate;
- repeated-similar-query success after a validated correction;
- clarification-before-error rate;
- false-generalization rate;
- user-memory precision;
- global-pattern precision;
- rollback rate;
- retrieval hit rate;
- correction-to-production lead time;
- model/router/tool failure distribution;
- voice interruption/barge-in rate;
- successful post-navigation-audio conversation resume rate.

The goal is not to minimize all corrections at any cost. The goal is to improve first-try usefulness while remaining willing to ask for clarification when uncertainty is real.

## 13. V1 boundary

V1 should establish:
- correction-event capture;
- session correction memory;
- bounded user-specific preference/correction memory design;
- validated retrieval-learning architecture;
- evaluation/failure taxonomy pipeline;
- voice interruption/recovery telemetry;
- governance/provenance/retention foundations.

V1 does NOT require:
- self-modifying model weights;
- fully autonomous global online learning;
- unrestricted raw voice/location retention;
- a proprietary foundation model.

## 14. Long-term direction

The long-term moat is:

ASRA runtime intelligence
+
safe navigation action contracts
+
real Korean driving correction/evaluation data
+
validated retrieval and user adaptation
+
natural conversational voice experience.

The more ASRA is used, the system should become better at understanding how people actually speak while driving — without allowing accumulated data to weaken execution safety.
