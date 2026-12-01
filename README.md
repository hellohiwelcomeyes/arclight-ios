# Arclight

> **YOU HAVE FULL CONTROL.**

Arclight is an independent, highly customizable, production-quality Discord client experience designed exclusively for iPhone. It has its own identity, design language, and extension ecosystem — not a recolored Discord.

## Current Status

**Strategic pivot (2026): iOS-only.** Android has been removed from the active project scope. Linux is the development environment; remote macOS CI is the iOS build environment.

The original Discord IPA remains an untouched research reference. No Discord proprietary source, assets, or binaries are copied into this repository.

## Confirmed Decisions

| Decision | Direction |
|---|---|
| Platform | **iOS-only** (current scope). Android removed from active scope. |
| Dev environment | **Void Linux x86_64 primary**. No local macOS required for everyday development. |
| iOS builds | GitHub Actions macOS runners (`.github/workflows/ios-macos.yml`), artifacts downloadable on Linux. |
| Stack | **Kotlin Multiplatform shared core + Compose Multiplatform shared UI + thin Swift iOS entry**. Native Swift/SwiftUI used where genuinely needed. |
| Rust | Postponed, not cancelled, not active. Do not start Rust migration. |
| Discord integration | Only legitimate/supported methods within applicable Discord policies/platform restrictions. No auth/CAPTCHA/rate-limit/security bypasses. |
| Compatibility priority | 1) Arclight-native 2) Unbound themes/icons/fonts 3) Revenge 4) Bunny 5) Raincord |

## Repository

- `docs/` — research, architecture, security, compatibility, Linux/CI/distribution docs.
- `shared/core/` — KMP shared core (domain, integration, extensions, marketplace, storage).
- `shared/ui/` — Compose Multiplatform shared Arclight UI (iOS targets).
- `iosApp/` — thin iOS app entry + XcodeGen project for remote macOS CI builds.
- `apps/ios-swiftui-reference/` — preserved early SwiftUI scaffold for reference.
- `core/design-tokens/` — platform-agnostic token source.
- `packages/` — theme schemas, plugin SDK drafts.
- `.github/workflows/` — remote macOS iOS CI.

## Development Workflow (Linux-first)

```bash
# On Void Linux: edit, test what you can, commit, push
git push

# Remote macOS CI builds iOS (GitHub Actions)
gh run list --workflow ios-macos.yml
gh run download <run-id> -n arclight-ios-simulator-validation -D ./artifacts
```

Local iOS compilation is not possible on Linux. Do not claim an iOS build succeeded without a green macOS CI run.

## Critical Constraints

- Do not bypass Discord authentication, CAPTCHA, rate limits, platform security, or access restrictions.
- Do not claim extension compatibility without testing and license review.
- No unnecessary telemetry/analytics/tracking.
- Unofficial client/ToS/platform risks must be disclosed transparently.
