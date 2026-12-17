# Third-party software and notices

The MIT License in the repository's `LICENSE` file applies to original ASRA project materials whose copyright is held by the ASRA contributors. It does **not** relicense third-party software, SDKs, APIs, trademarks, map/navigation data, media, or services.

The Android module currently declares these external dependencies in `app/android/app/build.gradle.kts`:

| Dependency | Declared version | Notes |
|---|---:|---|
| `io.github.webrtc-sdk:android` | `150.7871.01` | WebRTC Android SDK; use is subject to its upstream license and notices. |
| `androidx.appcompat:appcompat` | `1.8.0` | AndroidX library; use is subject to upstream license and notices. |
| `androidx.constraintlayout:constraintlayout` | `2.2.2` | AndroidX library; use is subject to upstream license and notices. |
| `com.kakaomobility.knsdk:knsdk_ui` | `1.12.8-hotfix02` | Kakao Mobility Navigation SDK; separate provider terms, permissions, and restrictions apply. |
| `junit:junit` | `4.13.2` | Test dependency; use is subject to upstream license and notices. |
| `org.robolectric:robolectric` | `4.13` | Test dependency; use is subject to upstream license and notices. |
| `org.mockito:mockito-core` | `5.12.0` | Test dependency; use is subject to upstream license and notices. |

The backend currently has no runtime package dependencies declared in `backend/package.json`.

This inventory is based on the dependency declarations visible in the repository and is not a complete software bill of materials. Transitive dependencies, artifacts fetched by build plugins, platform components, and externally provided services may introduce additional terms. Before redistributing a build or using a provider SDK commercially, verify the exact license and notices for the resolved artifact versions and comply with the provider's current terms.

No permission to use Kakao Mobility's SDK, APIs, maps, navigation data, branding, or other third-party services is granted by ASRA's MIT License. Those remain subject to their respective owners' terms.

If you add, remove, or upgrade a dependency, update this inventory and retain all required upstream copyright and license notices.
