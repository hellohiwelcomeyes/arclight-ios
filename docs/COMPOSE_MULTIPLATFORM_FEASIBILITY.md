> **2026 iOS-only pivot update:** Arclight is now iOS-only. Android has been removed from the active project scope. The CMP recommendation remains valid for iOS-only: shared Kotlin/Compose UI is still developed Linux-first, with iOS build/archive handled by remote macOS CI. Native Swift interop is used only where genuinely needed. See the architecture recommendation in the latest pivot report.

# Compose Multiplatform Feasibility Assessment (Arclight)

> Date: 2026-12-01  
> Status: **Recommended** for Arclight given Void Linux-first constraint  
> Scope: Evaluate migrating Phase 2 UI foundation from "SwiftUI iOS + Compose Android" to "Compose Multiplatform shared UI + native integrations"

## 1. Context / Constraint

Primary development environment is **Void Linux x86_64**. No local macOS/Xcode. macOS must not be required for everyday development. iOS compilation/signing may happen only via remote macOS CI.

## 2. Existing Foundation Assessment

Current Phase 2 artifacts (created before this assessment):

| Artifact | Status | Migration impact |
|---|---|---|
| `docs/*` research/architecture/security/compatibility | Valuable | **Keep**; update architecture sections |
| `core/design-tokens/tokens.default.json` | Platform-agnostic | **Keep as-is** |
| `packages/theme-schema/*` | Platform-agnostic | **Keep as-is** |
| `packages/plugin-sdk/*` draft | Platform-agnostic | **Keep as-is** |
| `apps/ios/*` SwiftUI scaffold | Small placeholder scaffold (13 files, simple views/tokens) | **Replace/relegate to reference**; low migration cost |
| `core/README.md` KMP placeholder | Placeholder | **Expand** into real KMP/CMP structure |

**Migration cost: Low.** The SwiftUI foundation is an early scaffold, not a production codebase. No business logic, networking, persistence, plugin runtime, or complex UI has been built on it. The design tokens, navigation concepts, and screen structure transfer directly to Compose Multiplatform.

## 3. Options

### Option A — Current: KMP shared core + SwiftUI iOS + Compose Android
- **Pros:** Best native iOS feel; full SwiftUI access; native per-platform UI.
- **Cons:** Two UI codebases; everyday iOS UI work requires Xcode/macOS; duplicates UI effort; conflicts with Linux-first constraint.
- **Linux-first fit:** **Poor** for iOS UI development.

### Option B — Compose Multiplatform shared UI + KMP shared core + native integrations
- **Pros:** One shared UI codebase in Kotlin/Compose; Android builds/tests locally on Linux; most UI/core/plugin/theme/marketplace work doable on Linux; consistent Arclight identity across platforms; native Swift/Kotlin interop available for platform-specific needs.
- **Cons:** iOS Compose rendering/perf/accessibility need validation; some iOS-native behaviors require Swift/UIKit interop; iOS binary still needs remote macOS/Xcode; iOS-specific debugging harder from Linux.
- **Linux-first fit:** **Good** (best practical fit).

### Option C — Flutter
- **Pros:** Single UI codebase; good custom UI.
- **Cons:** Dart ecosystem split from Kotlin-native Android/KMP strategy; plugin/runtime bridge more awkward; less natural native Swift/Kotlin integration; weaker fit with chosen KMP shared core.
- **Linux-first fit:** Medium, but worse strategic fit.

## 4. Evaluation Against Arclight Requirements

| Requirement | CMP fit | Notes |
|---|---:|---|
| Linux-first everyday development | High | Kotlin/Gradle/Compose/Android all run on Linux |
| Completely custom UI | High | Compose renders custom UI; no Discord-native look |
| One consistent Arclight UI | High | Shared Compose UI module |
| Android local build/test | High | Standard Android/Gradle workflow |
| iOS remote build | Medium | Still needs macOS CI for Xcode compile/sign/IPA; unavoidable |
| Native capabilities | High | Kotlin/Native + Swift interop; expect/actual; platform APIs |
| Voice/media | Medium | Native Swift/Kotlin integrations required; shared UI ok, media stack native |
| Plugin support | High | Shared plugin contracts in KMP; JS runtime bridge via platform engine |
| Performance | Medium-High | Needs profiling on real devices; Compose iOS mature enough to evaluate, but validate early |
| Long-term maintenance | High | One UI codebase, shared core, native integrations only where needed |

## 5. Recommendation

**Adopt Compose Multiplatform for shared UI + Kotlin Multiplatform shared core.**

### Architecture
- `:shared:core` - KMP domain, Discord integration, storage, extensions, marketplace, design tokens/models.
- `:shared:ui` - Compose Multiplatform UI: design system, navigation shell, screens, settings, marketplace, theme editor.
- `:androidApp` - Android entry, platform integrations, notifications, media/voice hooks.
- `:iosApp` - thin iOS entry + Swift interop for platform capabilities where needed; UI from shared Compose.
- `native/ios` - Swift bridges (Keychain, push, audio/VoIP, JavaScriptCore plugin runtime, share sheet etc.).

### Native Swift policy
Use Swift/UIKit/SwiftUI only when genuinely necessary:
- iOS secure storage/Keychain specifics.
- Push/VoIP/background audio/CallKit integrations.
- JavaScriptCore or iOS-specific plugin sandbox bridge.
- Platform APIs not cleanly exposed through Kotlin/Compose interop.

Do **not** build parallel SwiftUI screens for features that can be implemented in shared Compose.

## 6. Known Risks / Constraints

- **iOS compilation still requires macOS/Xcode.** CMP does not remove this. Remote CI handles it.
- **Compose iOS behavior must be validated on real iOS devices/simulators in CI.** No "it should work" claims.
- **iOS performance/accessibility** need early profiling (scrolling, animations, text input, VoiceOver).
- **Native interop complexity** for voice/media/push/plugins must be isolated behind interfaces.
- **Toolchain weight:** Gradle/Kotlin/Android SDK are heavy but manageable on Linux.

## 7. Migration Plan (Low Cost)

1. Preserve docs, tokens, schemas, plugin SDK drafts, security/compatibility research.
2. Archive current `apps/ios/SwiftUI` scaffold as reference (do not delete history blindly; keep concept).
3. Create KMP/CMP project skeleton: Gradle root, `shared`, `androidApp`, `iosApp`.
4. Port Crimson Noir tokens into Kotlin design-token module.
5. Recreate Arclight shell in shared Compose: Home Deck, Spaces, Conversation Canvas, Marketplace, Customization Hub.
6. Add Android local build/run workflow.
7. Add GitHub Actions: Linux checks + Android build; macOS runner for iOS framework/IPA build.
8. Add Swift interop only for required iOS platform capabilities.

## 8. Decision

**Decision: Proceed with Compose Multiplatform shared UI.**  
Rationale: satisfies Linux-first development, preserves cross-platform product goal, gives consistent Arclight UI, keeps native integrations possible, and has low migration cost from the current small scaffold.
