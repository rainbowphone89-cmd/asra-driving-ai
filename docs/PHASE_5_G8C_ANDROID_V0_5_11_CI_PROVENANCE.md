# PHASE 5 — G8-C Android v0.5.11 CI Archive / Golden Provenance

Date: 2026-09-22
Scope: bounded G8-C archive/golden-provenance subset only.
Full G8-C / G8-X status: OPEN.

## 1. Source workflow identity

- Repository: `rainbowphone89-cmd/asra-driving-ai`
- Workflow run: `35623630208` / Android Foundation
- Run head SHA: `3c891c2131bf19af88fb2f4ed1be4a7c98791fda`
- Artifact ID: `10650184913`
- Artifact name: `ASRA-debug-v0.5.11`
- GitHub artifact size: `48,415,599` bytes
- Created: `2026-09-21T16:10:12Z`
- GitHub retention expiry: `2026-09-28T16:10:09Z`
- GitHub-reported archive digest: `sha256:885d91ab285bea53b0f62087a26efa0d2909cf1fa6518efe4268c566f1acee2c`

The actual artifact ZIP was downloaded before expiry. Its locally recomputed SHA-256 was:

`885d91ab285bea53b0f62087a26efa0d2909cf1fa6518efe4268c566f1acee2c`

This exactly matches GitHub's reported archive digest.

The ZIP contains exactly one file:

- `app-debug.apk`
- uncompressed APK size: `70,857,007` bytes

## 2. Inner APK identity

The inner APK was hashed independently from the outer artifact archive.

- APK SHA-256: `d8111bce40cd7840dc92995ce08c370409189d05f1f230e789efeb0dbdfe84ea`
- Package: `com.rainbowphone89.asra`
- versionName: `0.5.11`
- versionCode: `40`
- compileSdkVersion observed in binary manifest: `36`

Package/version were read from the APK's compiled binary AndroidManifest.xml, not inferred only from the artifact name. They agree with the pinned source build configuration at the workflow head.

Key APK member fingerprints:

| APK member | Size bytes | SHA-256 |
|---|---:|---|
| AndroidManifest.xml | 11,064 | `3f0b35c3923491bb244999eb8610073e52fe04941f77c6bcacdff95715f65187` |
| resources.arsc | 1,264,112 | `d71db75b39c8798cea53cdf54825745678abcd215d5f1b83f281e91d0dce0b9c` |
| classes.dex | 9,964,148 | `366c7823a51cdb8b186b72b9849676f88bf360247ff6d8fa28edc62563505237` |
| classes2.dex | 618,336 | `36d3c0ba8f4735d70d8edb05decb624ecd90eb4afbff262aabdf9a58a69ba078` |
| classes3.dex | 162,652 | `1244c71fd551c524076842a1cf702af8a7c419cd844f69f8379abc50eac3487c` |
| classes4.dex | 56,784 | `def4169a5ebd5506347f0737fe6b8d56bc915e73f8d1372e2e89451b12edc1ff` |
| classes5.dex | 18,992 | `746a565bc9d73e4a10136fae44c9868069b616c2e100d2647d42587fc0ee27dc` |
| classes6.dex | 59,140 | `efb3832b0f291112b052ebda00cb252910081cc84fc20bd7f06dc6d7e8a1ccf0` |
| classes7.dex | 143,264 | `9868a8cb7d05ee6f17ad71f78408bf4f3b8e3b3ecaf2c9f7784ffdddbeacb799` |
| classes8.dex | 112,076 | `b868db649a5437cef2304a7a9713f194c40ff632c779dac4af4d9c32fed9050b` |
| classes9.dex | 12,529,360 | `6573f4f33db72eb88c16df077fc340396a475708ab022d7c56ca3c1acfacdc49` |
| classes10.dex | 1,860,408 | `40618eceae48fce982fe02f3c289229c8b34e2d91653c79b23d1c2afb6c783c4` |

## 3. APK signing certificate

The APK contains an APK Signature Scheme v2 signing block. The signing certificate was extracted from that block.

- Signature scheme evidence: APK Signing Block / v2 ID `0x7109871a`
- Subject: `C=US,O=Android,CN=Android Debug`
- Issuer: `C=US,O=Android,CN=Android Debug`
- Serial: `0x1`
- Certificate SHA-256: `19d8bcc279f398bd49a6a587c37846ae9b42d5c122d66179dbade259ad474e0c`
- Certificate SHA-1: `aecd4d0998446db33f2cef4466ac685f51d8897f`
- Public-key SHA-256: `353a046c2abe7807b3fb9f358027b5cd7f74aab1d3806cd50bf1f83d41869ff2`
- Not before: `2026-09-21T16:10:07Z`
- Not after: `2056-09-13T16:10:07Z`

This is a CI debug signing identity, not a production/release identity and not evidence that this APK is byte-identical to any earlier locally built or physically installed FUEL-01/FUEL-02 APK.

## 4. Pinned source / parser / schema provenance

All blob SHAs below are fetched at exact workflow head `3c891c2131bf19af88fb2f4ed1be4a7c98791fda`.

| Path | Git blob SHA |
|---|---|
| `.github/workflows/android-foundation.yml` | `d1e790b249e529730af72ed978c88e40027c81f2` |
| `app/android/app/build.gradle.kts` | `7b20670d8fcedaf0706f97373f0a185acdd21dcf` |
| `app/android/app/src/main/AndroidManifest.xml` | `6060b22717b2c423b2eb67a87997e6470f7d4fd5` |
| `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt` | `17e0d81b11729f4c631f756b369c02ffddb59db2` |
| `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/ModelInterpreterClient.kt` | `63c9ba226d1577f5524cfbf4f258aa19e4180785` |
| `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/ScenarioEvidenceBroker.kt` | `2c16449c5a8961d31352aff2c72614cd053fb0fb` |
| `shared/contracts/model-interpreter-response.schema.json` | `7c0810f6098c4c6304284551ca7f5cbe257dd5a0` |
| `shared/contracts/fuel-deployment-compatibility.schema.json` | `89fad189ec643229cc39550bb9b24865a9c7fc38` |
| `backend/src/providers/deployment-compatibility-contract.mjs` | `e04f86d1148e9a921ae129e45fac38a374fac980` |
| `backend/test/deployment-compatibility-contract.test.mjs` | `37d161e999c47d8e66aa0f55d4c327ec05222121` |

Pinned source build configuration states:
- applicationId `com.rainbowphone89.asra`
- versionCode `40`
- versionName `0.5.11`
- compileSdk/targetSdk `36`
- KNSDK UI dependency `1.12.8-hotfix02`

Pinned model schema remains `schema_version = 1.3`.

## 5. Durable private preservation

The GitHub connector available in this session supports artifact download and Git text/blob writes, but it does **not** expose a binary release-asset upload or a file-reference-to-repository binary upload path. The 70.8 MB APK was therefore not falsely claimed to have been copied into the Git repository.

The exact downloaded ZIP bytes were preserved before GitHub Actions expiry in the user's private persistent ChatGPT Library at:

`/ASRA/G8-C-Archive/ASRA-G8C-v0.5.11-CI-35623630208.zip`

Library size: `48,415,599` bytes.

The preserved Library copy was then re-materialized and re-hashed. Re-retrieved SHA-256:

`885d91ab285bea53b0f62087a26efa0d2909cf1fa6518efe4268c566f1acee2c`

It matches both the original download and GitHub artifact digest, and its sole member remains the `70,857,007` byte `app-debug.apk`.

The provenance manifest itself is stored in this private GitHub repository. If a future GitHub connector exposes release-asset/LFS binary upload, the preserved ZIP can be copied into repository-owned binary storage without rebuilding it.

## 6. Evidence verdict

- Actual CI artifact bytes acquired: **YES**
- Outer archive digest verified against GitHub: **YES**
- Inner APK SHA-256 independently established: **YES**
- Binary package/version identity established: **YES**
- APK signing-certificate fingerprint established: **YES**
- Exact workflow/source/parser/schema blobs pinned: **YES**
- Durable private byte preservation before Actions expiry: **YES**
- Repo-local binary asset preserved: **NO — current GitHub connector has no supported binary asset upload path**
- Historical FUEL-01/FUEL-02 installed APK byte identity matched: **NO / UNKNOWN**
- Full G8-C client compatibility closed: **NO**
- G8-X execution closed: **NO**

**Bounded archive/golden-provenance subset: CLOSED PASS with explicit repo-binary tooling limitation. Full G8-C remains OPEN.**

No Android/backend behavior change, rebuild substitution, SDK reverse engineering, credential extraction, AWS operation, provider call or live activation occurred.
