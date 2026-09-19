# ASRA Android foundation

- Application ID / namespace: com.rainbowphone89.asra (provisional until Kakao/Play registration)
- Minimum runtime: Android 8.0 / API 26
- Compile/target: API 36
- Build: AGP 9.3.3, Gradle 9.5.0, JDK 17, built-in Kotlin
- GPS: one device-local fix; no backend or AI transmission
- Kakao repository: configured, but KNSDK is intentionally not pinned in milestone 1

Run from the repository root on Windows:

    powershell -ExecutionPolicy Bypass -File .\\scripts\\verify-phase1-foundation.ps1

The Kakao native app key, package registration, actual KNSDK artifact resolution, 16 KB inspection, and physical-device map/GPS evidence are later Phase1 gates.
