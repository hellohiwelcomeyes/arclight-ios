# Arclight — What Still Requires macOS

> Arclight is iOS-only and Linux-first for development. macOS is required **only** for iOS compilation/signing tasks that Apple restricts to macOS/Xcode. These tasks are handled by remote macOS CI.

## Requires macOS (Remote CI)

| Task | Why | Local Linux alternative |
|---|---|---|
| Compile iOS Kotlin/Native/Compose framework | Apple toolchain/Xcode required | None; GitHub Actions macOS runner |
| `xcodebuild` iOS app build/archive | Xcode required | None |
| iOS simulator tests in Xcode environment | iOS Simulator runs on macOS | Run via CI |
| IPA packaging/export | `xcodebuild -exportArchive` | None |
| Code signing with Apple certs/profiles | Apple signing tooling | Store secrets in CI; no local Mac needed |
| TestFlight/App Store Connect upload | Apple tooling/APIs | CI upload with App Store Connect API key |
| On-device iOS debugging with Xcode Instruments | Apple tooling | CI logs, crash reports, TestFlight feedback |

## Does NOT Require macOS (Linux OK)

| Task | Linux workflow |
|---|---|
| Shared Compose UI development | Kotlin/Gradle/IDE on Linux |
| Shared KMP core development | Kotlin/Gradle on Linux |
| Plugin/theme/icon/font development | Linux |
| Docs/release notes/CI config | Linux |
| Downloading CI artifacts | `gh run download` on Linux |

## Policy

- Never claim an iOS build succeeded without an actual successful macOS CI/Xcode build.
- Never block ordinary feature/UI/core work on local macOS availability.
- Any new iOS-specific capability must document: Linux-dev path, CI validation path, and native Swift interop surface.
