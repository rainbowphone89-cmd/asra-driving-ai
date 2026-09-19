# ASRA iOS foundation

- Bundle ID: com.rainbowphone89.asra (provisional until Kakao/App Store registration)
- SwiftUI application shell, iOS 15 minimum
- Core Location one-shot device-local GPS
- Secure ATS defaults: no exception is added
- XcodeGen source-of-truth project definition for reproducible Xcode generation
- Kakao KNSDK is not pinned in milestone 1; the observed official SPM candidate is recorded in the Phase1 status report

On macOS/Xcode 26+:

    brew install xcodegen
    cd app/ios
    xcodegen generate
    xcodebuild -project ASRA.xcodeproj -scheme ASRA -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO build

Signed device/TestFlight builds require the user's Apple team, bundle registration, certificate, provisioning, and Codemagic integration.
