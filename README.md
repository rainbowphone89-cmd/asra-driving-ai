# ASRA — Voice-First AI Driving Assistant

ASRA is an experimental, Korean-first voice assistant project exploring how a driver can speak naturally to an AI assistant while navigation remains a separately controlled action.

**Project status: design and prototype work in progress. Not production-ready.**

> ASRA is intended to make voice the primary interaction while keeping navigation execution behind explicit, deterministic safety checks.

## What ASRA is exploring

- Natural Korean voice conversations designed for a driving context.
- Contextual questions about a trip, nearby places, and useful information.
- A navigation action layer that validates requests before invoking a navigation provider.
- Clear separation between conversational AI, backend reasoning/tools, and the native Android navigation executor.
- Interruption and audio-priority behavior so navigation guidance takes precedence over ordinary assistant speech.

These are project goals and design directions, **not a claim that every capability is currently implemented or available**.

## Current status

The current development handoff records the conversation-first architecture as documented, with the C1 foreground conversation implementation task not yet started. The project is not declared MVP-ready, production-activated, or V1-complete.

See [the current development handoff](docs/ASRA_CURRENT_HANDOFF.md) and [the master development plan](docs/ASRA_V1_MASTER_DEVELOPMENT_PLAN.md) for the latest status and scope. Historical test notes in the documentation describe individual experiments and should not be interpreted as proof of production readiness.

## Safety principles

ASRA is designed around a strict boundary between language-model output and real-world navigation actions:

1. Model-generated free-form text or coordinates must never be executed directly.
2. Navigation actions must pass deterministic validation, freshness, permission, and one-shot execution checks.
3. The native Android action layer is the sole authority for navigation SDK execution.
4. Safety-critical navigation audio takes priority over assistant conversation.
5. Ambiguous or stale requests must be clarified or rejected rather than guessed.

ASRA is an experimental software project, not a substitute for attentive driving. Drivers must obey local traffic laws and should not interact with a screen while driving.

## Architecture and project documents

- [Master development plan](docs/ASRA_V1_MASTER_DEVELOPMENT_PLAN.md)
- [Phase and model execution plan](docs/ASRA_V1_PHASE_MODEL_EXECUTION_PLAN.md)
- [Current development handoff](docs/ASRA_CURRENT_HANDOFF.md)
- [Conversation-first product architecture](docs/ASRA_CONVERSATION_FIRST_PRODUCT_ARCHITECTURE.md)
- [Drive awareness / road intelligence research direction](docs/ASRA_DRIVE_AWARENESS_ROAD_INTELLIGENCE.md)
- [GPT-6.1 Sol development and runtime migration plan](docs/ASRA_GPT_6_1_SOL_DEVELOPMENT_AND_RUNTIME_MIGRATION_PLAN.md)

Some documents preserve historical decisions and test records. When statements conflict, follow the latest dated governing update in the relevant document and the current handoff.

## Development and prerequisites

The repository contains evolving application, backend, infrastructure, and planning material. A stable, end-to-end public setup procedure has not yet been published. Do not assume that cloning the repository alone produces a runnable application.

Before attempting development:

- Review the current handoff and governing development plan.
- Inspect the repository and dependency versions at the checked-out commit.
- Supply credentials only through local environment configuration or a secrets manager.
- Never commit API keys, access tokens, signing keys, service-account files, personal data, or production configuration.

Provider SDKs, APIs, pricing, quotas, commercial terms, and platform compatibility must be re-verified before use.

## Security

See the [public repository security review](docs/PUBLIC_SECURITY_REVIEW_2026-12-17.md) for current findings and release blockers. In particular, do not distribute an Android build containing reusable development bearer tokens or privileged REST API keys. The source project is experimental and is not production-ready.

Please read [SECURITY.md](SECURITY.md) before reporting a vulnerability. Never publish credentials or personal information in an issue or pull request.

## Contributions

Issues and pull requests describing reproducible bugs, documentation corrections, and focused improvements are welcome. Please avoid submitting secrets, private user data, or unverified claims about safety or production readiness.

## License

Original ASRA project materials are licensed under the [MIT License](LICENSE), unless a file or accompanying notice states otherwise. Third-party libraries, SDKs, APIs, maps, navigation data, trademarks, and services are **not** relicensed by this grant and remain subject to their own terms. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for the dependency inventory and licensing boundaries. Verify the exact resolved dependency licenses and provider terms before redistribution or commercial use.
