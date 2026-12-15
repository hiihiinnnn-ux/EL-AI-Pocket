# EL AI — Pocket Edition

**Small screens. Limitless intelligence.**

Open-source native AI companion research for foldable phones and secondary displays. Part of the EL Ecosystem. Founded by Eng. Ali Raed.

## M0 — Native foundation

- iOS: SwiftUI responsive compact and expanded layouts.
- Android: Kotlin / Jetpack Compose with compact rear-screen preview and explicit Android display discovery.
- EL monochrome palette, animated EL Orb, reduced-motion support, Arabic/English interface.
- Real public EL.ai health check and a system-browser link to the existing service.

This is an early development build, not a working native AI chat or verified device integration. No artificial assistant answers, account tokens, provider keys or private conversations are shipped. The Xiaomi rear-display preview is not proof that HyperOS exposes its physical display. The iPhone compact layout is generic until tested on the target device/SDK.

## Build

Android: JDK 17, Android SDK 35, Gradle 8.9.
```sh
cd apps/android
gradle assembleDebug testDebugUnitTest
```
iOS: macOS, Xcode with iOS 17+ SDK and XcodeGen.
```sh
cd apps/ios
xcodegen generate
xcodebuild -project ELPocket.xcodeproj -scheme ELPocket -sdk iphonesimulator -configuration Debug CODE_SIGNING_ALLOWED=NO build
```

See [architecture](docs/ARCHITECTURE.md), [roadmap](docs/ROADMAP.md), [security](SECURITY.md) and [design tokens](packages/design-tokens/tokens.json).

MIT license. EL AI Pocket is independent software, not endorsed by Apple or Xiaomi.
