# Arclight — Remote iOS Build (Linux-first)

## Goal

Edit on Void Linux, push to GitHub, build iOS on remote macOS CI, download artifacts back on Linux. No local Mac required for routine builds.

## Workflow

```text
Void Linux (edit/commit/push)
        |
        v
GitHub repository
        |
        v
macOS CI (GitHub Actions macos-14):
  - setup Java 17 + Gradle
  - install XcodeGen
  - compile KMP shared frameworks/tests
  - xcodegen generate (iosApp/project.yml)
  - xcodebuild CODE_SIGNING_ALLOWED=NO build (simulator validation)
  - upload artifacts
        |
        v
Linux: gh run download
```

## Workflow File

Use `.github/workflows/ios-macos.yml`.

### What it does
- **ios-validate job** (push/PR/manual): builds shared Kotlin iOS frameworks, generates Xcode project, runs unsigned simulator `xcodebuild`, uploads validation artifacts.
- **ios-signed-archive job** (manual, `environment: ios-signing`): gated on signing secrets, installs cert/profile, archives, exports IPA, uploads IPA artifact.

## Unsigned vs Signed Builds

| Mode | When | Output | Distributable? |
|---|---|---|---|
| Unsigned simulator validation | PRs/pushes/manual | `.app` in derived data zip, frameworks, logs | **No** - validation only |
| Signed archive/IPA | Manual with Apple secrets | `.ipa`, `.xcarchive` | Only with proper signing/profile; see signing docs |

**Never claim an unsigned build is a distributable IPA.**

## Artifact Retrieval (Linux)

```bash
# List recent workflow runs
gh run list --workflow ios-macos.yml

# Inspect a specific run
gh run view <run-id>

# Download the unsigned simulator validation artifact
gh run download <run-id> -n arclight-ios-simulator-validation -D ./artifacts

# Signed IPA (only when signing secrets configured and manual signed job succeeded)
gh run download <run-id> -n arclight-ios-signed-ipa -D ./artifacts
```

Artifact `arclight-ios-simulator-validation` contains `Arclight-ios-simulator-debug.zip` with `Debug-iphonesimulator` products (including the `.app`) when the build succeeds. It is a **simulator build, not an installable iPhone IPA**.

## Validation Policy

- No iOS success claim without green macOS CI job and actual Xcode build logs.
- PRs touching `iosApp/`, `shared/`, or iOS packaging must trigger iOS CI.
- Build failures must be investigated from CI logs/artifacts; do not guess.

## Required Apple Secrets (signed IPA)

Configure in GitHub environment `ios-signing`:

| Secret | Purpose |
|---|---|
| `APPLE_CERTIFICATE_P12_BASE64` | Base64-encoded signing certificate (.p12) |
| `APPLE_CERTIFICATE_PASSWORD` | Password for .p12 |
| `APPLE_PROVISIONING_PROFILE_BASE64` | Base64-encoded provisioning profile |
| `APPLE_TEAM_ID` | Apple Developer Team ID |
| `APPLE_EXPORT_OPTIONS_PLIST_BASE64` | Base64-encoded ExportOptions.plist |

See `docs/SIGNING_AND_DISTRIBUTION.md`.
