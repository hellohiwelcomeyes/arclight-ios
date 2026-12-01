# Arclight — Project Structure (iOS-only)

> Linux-first development, remote macOS CI for iOS builds. Android removed from active scope.

```text
arclight/
  .github/workflows/
    ios-macos.yml               # Remote macOS CI: XcodeGen + Xcode build + artifacts
  apps/
    ios-swiftui-reference/      # Preserved early SwiftUI scaffold (reference only)
  core/
    design-tokens/
      tokens.default.json       # Crimson Noir default tokens (platform-agnostic)
  docs/
    COMPATIBILITY_MATRIX.md
    COMPOSE_MULTIPLATFORM_FEASIBILITY.md
    EXTENSION_API_DRAFT.md
    LINUX_DEV_ENVIRONMENT.md
    MACOS_REQUIRED.md
    PHASE1_RESEARCH_AND_ARCHITECTURE.md
    PROJECT_STRUCTURE.md
    REMOTE_IOS_BUILD.md
    RUST_ARCHITECTURE_EVALUATION.md
    SECURITY_PRIVACY.md
    SIGNING_AND_DISTRIBUTION.md
  iosApp/                       # Thin iOS app entry
    project.yml                 # XcodeGen spec (generates iosApp.xcodeproj in CI)
    iosApp/
      ArclightApp.swift         # @main SwiftUI app
      ContentView.swift         # Hosts ComposeUIViewController
      Info.plist
      Assets.xcassets/
  packages/
    plugin-sdk/                 # Arclight plugin SDK draft
    theme-schema/               # Theme/icon/font schemas
  shared/
    core/                       # KMP shared core (iOS targets)
      src/commonMain/
      src/commonTest/
    ui/                         # Compose Multiplatform shared UI (iOS targets)
      src/commonMain/
      src/iosMain/              # MainViewController bridge for SwiftUI host
  build.gradle.kts
  gradle.properties
  settings.gradle.kts
  README.md
```

## Notes

- **Android removed:** `androidApp/`, Android Gradle plugins/targets, Android CI, and Android-local build docs were retired from active scope. Historical decisions are preserved in git history/docs where useful.
- **iOS binaries** are produced by remote macOS CI only. No local Mac required.
- **XcodeGen:** `iosApp/project.yml` is the source of truth; CI generates `iosApp.xcodeproj` with `xcodegen generate`.
- **Gradle wrapper** is committed; run `./gradlew` on Linux for shared checks where JDK is available.
- `apps/ios-swiftui-reference/` is preserved for design/reference; not the primary implementation path.
