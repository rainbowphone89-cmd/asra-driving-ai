# D255 — Exact pinned KNSDK UI AAR acquisition / SHA-256 provenance

Date: 2026-09-29 Asia/Seoul. Scope: acquisition, exact byte count and independent SHA-256 only.

## Result

**PASS — PINNED AAR ACQUISITION / SHA-256 VERIFIED.** All three acceptance conditions are met: actual exact artifact bytes available, measured size31,732,161 bytes, independently calculated SHA-256 equal to the required value.

The successful acquisition source is an existing exact AAR in the current Work filesystem. The new HTTP download failed; it is not relabelled successful. No bytecode or metadata analysis was performed.

Starting remote main verified exactly `40b4f738e800c08b81b5bde3b42c46d27cccc295`. MASTER → PHASE → CURRENT_HANDOFF → D254 were read in order at that pin. Only D241's pinned artifact provenance was additionally consulted. No historical/branch/unreachable post-pin D255 or similar result was searched or reused. No D253 custody re-audit or application-source review was performed.

## Artifact and independently measured identity

| Item | Evidence |
| --- | --- |
| Coordinate | com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02 |
| Exact filename | knsdk_ui-1.12.8-hotfix02.aar |
| Actual acquisition source | Existing Work cache file: /workspace/scratch/3a9ef85ff067/d155-static/knsdk_ui-1.12.8-hotfix02.aar |
| Working copy | /workspace/scratch/9c3e580a576b/knsdk_ui-1.12.8-hotfix02.aar |
| Measured exact byte count | 31,732,161 bytes on cache source and working copy |
| Independently calculated SHA-256 | 685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f |
| Expected SHA-256 | 685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f |
| Comparison | MATCH |
| Zero/partial artifact | NO for the verified source and copy |
| User-supplied attachment | None in this request; no attachment assumed |

Canonical public Maven location, provided by the user and confirmed in the authoritative D241 provenance:

https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.aar

Provenance distinction: the file's observed source is the local cache path above. Its original download transaction was not re-established in this task. Exact byte identity is established by independently hashing the actual cache bytes against the user-required digest, corroborated by D241's canonical artifact digest/size. Neither the directory label nor filename alone was used to establish identity. No unknown mirror, different SDK version/hotfix, APK extraction, classfile substitute or historical hash string was accepted instead of bytes.

The bounded filesystem filename search covered /workspace/scratch and /tmp plus the conventional /root/.gradle/caches path (absent). It found the exact filename at the cache path above. Other AAR candidates were not used. Only directory filenames were listed; nearby bytecode dumps/decompiled outputs were not read. D254's narrower search/failure remains historical evidence; discovering this existing cache now does not retrospectively make that download successful.

## HTTP attempt and measurement procedure

One direct curl attempt used the canonical HTTPS URL, --fail --location, HTTPS-only initial/redirect protocols, connect timeout10 seconds, total limit45 seconds, and no supplied credentials.

| Download observation | Result |
| --- | --- |
| curl exit | 28 |
| Error | Proxy CONNECT aborted due to timeout |
| http_code | 000 — no origin HTTP response established, not an HTTP success status |
| size_download | 0 bytes |
| num_redirects | 0 |
| Output file immediately after failed download | Absent |
| Download-only verdict | FAILED |
| Overall acquisition verdict after existing-cache verification | PASS |

Python os.path.getsize measured the existing source file; hashlib.sha256 streamed its actual bytes in1MiB chunks. The observed digest matched exactly. The verified AAR was copied unchanged to the working path, then sha256sum and wc -c independently confirmed that copy's digest and31,732,161-byte count. These operations read/hash opaque bytes; they do not load SDK classes, extract archives or execute vendor code.

The previously absent download target was populated only by the subsequent verified local copy. No empty/partial download was hashed as the SDK artifact. No AAR/JAR/class listing, javap, jadx, baksmali, metadata parsing or SDK analysis ran.

The verified working copy was preserved as a reusable file (file ID `file_00000000545c82078c6f52a0487f7b77`, native file identity `libfile_fd386457bf7481918baa4af993f336a6`, filename unchanged). It is not committed as a repository binary. Future retrieval must retain exact bytes and recheck the digest if a new copy is materialized; paths alone are not identity evidence.

## Boundary and preserved gates

Only the acquisition/hash evidence prerequisite is CLOSED. **INIT READY bounded remains unchanged; NEW remains BLOCKED.** No claim of NEW readiness, writer-closure closure, getter accessibility, initialization postcondition or terminal receipt is added. D254's unresolved semantic evidence remains unresolved. Direct NEW implementation blocker YES. No implementation or design is authorized by the hash match.

Source/test/Gradle changes=0. Test/build/CI/vendor executions=0. Bytecode analysis=NO.
No C.enter, INIT, NEW, FIRST, receipt/core, writer mediation or MainActivity change. No SDK/native/device/emulator execution, APK substitution, CI downloader, AWS change, secret read, new credentials, provider/Fuel/waypoint operation, planning activation or Kakao contact.

D242/D245/D247/D250/D251 and R1–R5 remain CLOSED bounded.
Fuel OFF; planning_dispatch=false; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED.
Writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.
Version0.5.21/code50 unchanged.

Publication: exactly this new evidence document plus latest prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Historical contents preserved; docs-only [skip ci]. Source/test/Gradle diff must be0 before commit; final commit and remote-main verification are reported after publication.

## Exactly one NEXT EXACT TASK

**PINNED KNNAVIVIEW NEW / EXACT INITIALIZATION + GETGUIDANCE ACCESS / DEFERRED READ-SET + COMPLETE WRITER-CLOSURE / TERMINAL-FENCE STATIC BYTECODE EVIDENCE AUDIT ONLY**

Use only the hash-verified exact1.12.8-hotfix02 artifact and D254's unresolved requirements. This is the deferred static evidence slice, not a repeated app-custody audit or implementation design. Selected, **NOT STARTED**. If bytes become unavailable later, do not substitute another artifact or infer the digest.

STOP.
