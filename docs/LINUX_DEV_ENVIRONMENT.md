# Arclight — Linux-First Development Environment (Void Linux x86_64)

> Primary development environment: **Void Linux x86_64**. macOS is **not** required for everyday development. iOS builds run on remote macOS CI.

## 1. Principles

- All ordinary development happens on Linux: UI, shared core, plugins, themes, marketplace, docs, tests.
- iOS compilation/signing/IPA packaging happens only in remote macOS CI.
- No workflow should require owning a Mac or manually opening Xcode.
- Do not install packages or change system configuration without understanding what they do.

## 2. Prerequisites (Void Linux)

Base packages (adjust to your setup):

```bash
# base
doas xbps-install -S git curl wget unzip zip jq
# fallback: sudo xbps-install -S ...

# JDK 17+ (Gradle/Kotlin)
doas xbps-install -S openjdk17
```

### Environment variables (`~/.bashrc` or `~/.profile`)

```bash
export JAVA_HOME=/usr/lib/jvm/openjdk17
export PATH=$JAVA_HOME/bin:$PATH
```

## 3. Project Toolchain

| Tool | Purpose | Linux local |
|---|---|---|
| Git | Source control | Yes |
| JDK 17+ | Gradle/Kotlin | Yes |
| Gradle wrapper | Build shared core/UI, Kotlin/Native iOS framework compile on CI | Yes (local checks where possible) |
| Xcode/xcodebuild | iOS compile/sign/IPA | **No - remote macOS CI only** |
| XcodeGen | Generates Xcode project from `iosApp/project.yml` | CI installs it; optional locally if you have it |

## 4. Everyday Workflow (Linux)

```bash
# shared checks (requires JDK)
./gradlew :shared:core:allTests  # runs common tests; iOS-specific tests run on macOS CI
./gradlew :shared:ui:compileKotlinIosSimulatorArm64  # may require Kotlin/Native toolchain; best in CI

# formatting/linting when configured
./gradlew ktlintCheck detekt

# push and validate iOS on remote macOS CI
git push
gh run list --workflow ios-macos.yml
gh run download <run-id> -n arclight-ios-validation -D ./artifacts
```

> Note: Kotlin/Native iOS target compilation is possible on Linux in limited cases, but Apple iOS app build/archive/signing requires macOS/Xcode. Use CI as the authoritative iOS build.

## 5. What You Can Do on Linux

- Compose Multiplatform UI development (shared screens, design system, navigation).
- Kotlin Multiplatform shared core development.
- Plugin/theme/icon/font schema and runtime contract development.
- Marketplace/catalog logic.
- Unit tests for common code (with JDK).
- Documentation and release notes.
- CI configuration.
- Downloading iOS build artifacts from GitHub Actions.

## 6. What Requires Remote macOS CI

- iOS Kotlin/Native framework compilation for Xcode consumption (authoritative).
- Xcode build/archive (`xcodebuild`).
- iOS simulator test execution.
- IPA packaging.
- Code signing with Apple cert/profile.
- TestFlight/App Store Connect upload.

See `REMOTE_IOS_BUILD.md`, `SIGNING_AND_DISTRIBUTION.md`, `MACOS_REQUIRED.md`.

## 7. Recommended Linux IDE Setup

- **IntelliJ IDEA Community** - best for Kotlin, Compose, Gradle.
- **VS Code** - docs, schemas, CI, scripts.
- Enable Kotlin, Compose, Gradle plugins.

## 8. CI-First iOS Validation

Before merging iOS-impacting changes:
1. Run local Linux checks where possible.
2. Push branch / open PR.
3. Wait for GitHub Actions macOS job to build iOS.
4. Do not mark iOS as "working" until CI artifact/build is green.
