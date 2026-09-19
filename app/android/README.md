# ASRA Android foundation

Application ID / namespace: com.rainbowphone89.asra (provisional until Kakao/Play registration)
Minimum runtime: Android 8.0 / API 26
Compile/target: API 36
Build: AGP 9.3.3, Gradle 9.5.0, JDK 17, built-in Kotlin
GPS: device-local current location; no backend or AI transmission
Kakao Mobility embedded Navigation SDK: com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02

The Kakao map/navigation view is created only after successful SDK initialization. Route guidance is not started in Phase1.

The Kakao Native App Key is never committed. Local builds read these Gradle properties:
ASRA_KAKAO_NATIVE_APP_KEY=<native app key>
ASRA_KAKAO_USER_KEY=<non-secret debug user id>\nASRA_KAKAO_REST_API_KEY=<REST API key; internal-debug destination search only>

The package name and debug signing key hash must be registered in Kakao Developers before runtime authentication can succeed.

Run from the repository root on Windows:
powershell -ExecutionPolicy Bypass -File .\scripts\verify-phase1-foundation.ps1

Android Studio is not required for the command-line build path. ASRA uses the same Gradle project from PowerShell and CI.
\n## Phase2 Local REST security note\n\nThe Phase2 milestone-2 Android prototype calls Kakao Local REST directly from the internal debug APK so place/address search can be validated quickly. The REST API key is injected only from local Gradle properties and is never committed or printed by the build helper. However, any credential embedded in a mobile APK can be extracted.\n\n**Do not distribute APKs containing the REST API key to external users.** Before external beta, move Kakao Local REST access behind the ASRA backend/proxy (or another vendor-supported client-safe design).\n