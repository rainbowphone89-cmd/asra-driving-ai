# Public Repository Security Review — 2026-12-17

## Scope and confidence

This is a source-level review of the current `main` branch and selected repository metadata. It is **not** a penetration test, a complete Git-history secret scan, a dependency SBOM audit, or a certification that the repository is safe for production.

The current recursive Git tree returned 612 entries and was not truncated. The visible branch list includes `main` and two additional branches. Current-branch source files reviewed for this pass include the Android Gradle configuration, Android model-interpreter client, Kakao local-search and ETA clients, Android manifest/resources, iOS project configuration, backend runtime-secret loader, Lambda handler, local server, and AWS smoke script.

GitHub's secret-scanning alerts endpoint was not available through the connected GitHub interface in this review. Code search did not return reliable results for all queried terms, so a zero-result search must not be treated as proof that no secret exists.

## Findings

### P1 — Development bearer token is compiled into the Android application

File: `app/android/app/build.gradle.kts`

The build reads `ASRA_MODEL_INTERPRETER_DEV_TOKEN` from a Gradle property and writes it into `BuildConfig.MODEL_INTERPRETER_DEV_TOKEN`. The Android client then sends it as a static Bearer token in requests.

Any value compiled into an APK/AAB can be extracted by a recipient. Gradle properties and CI secret storage protect the value before build time; they do not make a client-embedded token secret after distribution.

**Required before external beta or production:** remove the long-lived shared bearer token from the mobile client. Replace it with a server-issued, short-lived, narrowly scoped session credential or an appropriate user/device authentication flow. Add server-side expiry, revocation, rate limits, and abuse monitoring. Do not attempt to hide a permanent secret through obfuscation.

### P1 — Kakao REST API key is compiled into the Android application

File: `app/android/app/build.gradle.kts`

The build writes `ASRA_KAKAO_REST_API_KEY` into `BuildConfig.KAKAO_REST_API_KEY`. The Kakao local-search and driving ETA clients use this value directly in HTTP authorization headers.

A REST API key shipped in a mobile binary is recoverable. Provider-side restrictions and quotas may reduce exposure but do not make a client-embedded REST credential confidential.

**Required before external beta or production:** move privileged REST API calls behind a backend controlled by the project, or use a provider-approved mobile credential model with strict application/platform restrictions and quotas. Verify Kakao Mobility terms for the exact API products and intended distribution.

### P2 — Public operational and development details

The repository contains extensive development plans, test evidence, deployment workflow notes, provider integration details, and historical operational records. The deployed DEV API base URL was found in a public infrastructure README and has been removed from the current version of that file in a later commit.

An API endpoint is not itself an authentication secret. Its publication can nevertheless increase unwanted traffic and should be paired with robust authentication, throttling, monitoring, and an intentional public documentation policy.

**Recommended:** review historical documents for real credentials, personal data, internal-only account identifiers, and operational details that are not needed by contributors.

### P2 — Public branches and Git history remain in scope

The default branch is not the only content visible in a public repository. Other branches, tags, releases, forks, and prior commits can retain sensitive values after a file is edited on `main`.

This review did not download and scan every historical blob across every commit and branch. No conclusion is made that the complete Git history is clean.

**Required:** run GitHub secret scanning / push protection where available and a local full-history scanner such as Gitleaks against a fresh mirror clone. Rotate any credential that may have appeared in a commit or distributed build; history rewriting alone does not revoke a credential.

## Positive observations

- No literal `.env` file or common private-key file extension was found in the current `main` tree.
- The current `.gitignore` excludes common environment files, signing files, local build output, and cloud state.
- The backend runtime-secret loader reads the OpenAI key and backend development token from AWS Secrets Manager rather than hardcoding their values in the reviewed source.
- The Lambda handler compares bearer tokens using a length check and `timingSafeEqual`.
- The reviewed local backend binds to `127.0.0.1` by default.

These observations are limited to the files and source state reviewed above.

## Release decision

**NO-GO for external beta or production distribution using long-lived client-embedded tokens.**

The public source repository can remain available for code review, but do not publish an APK/AAB containing a reusable backend development token or privileged Kakao REST API key. Complete the credential architecture changes, full-history scan, provider-term review, and a fresh build inspection before distributing binaries.

## Next verification checklist

- [ ] Remove long-lived backend bearer token from Android build config and APK.
- [ ] Move Kakao REST calls to a protected backend or approved restricted mobile credential model.
- [ ] Rotate credentials that may have been embedded in previously distributed builds.
- [ ] Run Gitleaks or equivalent over all refs and Git history.
- [ ] Enable GitHub secret scanning and push protection if available for the account/repository.
- [ ] Inspect all branches, tags, releases, and CI artifacts.
- [ ] Resolve the full dependency graph and archive third-party license notices.
- [ ] Rebuild and inspect APK/AAB for credential strings before any external distribution.
