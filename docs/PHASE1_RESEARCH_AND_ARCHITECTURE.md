# Arclight — Phase 1: Research & Architecture

> Status: **Phase 1 draft (research-grounded, implementation not started)**  
> Date: 2026-12-01  
> Workspace: `/home/void/arclight`

## 0. Executive Summary

Arclight is specified as an extensively customizable, unofficial Discord mobile client with its own identity and the principle **"YOU HAVE FULL CONTROL."** This document completes the required pre-implementation work: IPA inspection, reference-client research, feasibility/compatibility assessment, proposed architecture, and an incremental roadmap.

**Key conclusion:** A full "complete UI redesign" Discord client is technically ambitious but feasible only if Arclight is treated as an **independent client application/shell** (new UI + Discord-compatible networking layer) rather than a cosmetic patch over Discord's existing RN UI. The provided IPA is a React Native/Hermes iOS app, which confirms the target ecosystem used by existing mods, but it also means direct UI reuse would conflict with the spec's "do not preserve Discord's original UI design" requirement. The recommended path is a modular Arclight client with:

1. **Arclight Shell** — new design system, navigation, screens, settings, marketplace.
2. **Discord Integration Layer** — isolated, auditable adapter for Discord auth/gateway/REST/media; only interfaces permitted by applicable Discord policies and platform restrictions, with explicit constraints documented.
3. **Extension Runtime** — Arclight-native plugin/theme/icon/font system with compatibility adapters for third-party formats where legally/technically feasible.
4. **Distribution/Packaging Layer** — separate from core logic; designed for public distribution, signing, updates, security, and platform requirements.

## 0.1 Confirmed Product Decisions (2026-12-01)

| Decision | Confirmed direction | Implication |
|---|---|---|
| Scope | **iOS implementation now, cross-platform-ready architecture** | Build real product foundation now; keep shared core/contracts/adapters so both platforms ship from the same architecture. No disposable prototype. |
| Legal/product posture | **Public distribution** | Architecture must include signing, updates, security, documentation, compliance boundaries, and platform requirements from day one. |
| Discord integration | **Fullest possible within applicable Discord policies and platform restrictions** | No unsupported API assumptions, no auth/security bypasses. Unsupported areas must be clearly gated and documented with alternatives. |
| App stack | **Kotlin Multiplatform shared core + Compose Multiplatform shared UI + native Swift/Kotlin integrations where needed** | Linux-first development constraint. CMP provides shared Arclight UI across iOS/Android; Android built/tested locally on Linux; iOS compiled/signed via remote macOS CI. See `COMPOSE_MULTIPLATFORM_FEASIBILITY.md`. |
| Compatibility priority | **Arclight-native first, then third-party ecosystems** | 1) Arclight-native, 2) Unbound themes/icon packs/fonts, 3) Revenge, 4) Bunny, 5) Raincord. Adapters verified per extension; no assumed compatibility. |
| Marketplace | **Unified marketplace** | Hosts/lists Arclight and compatible third-party extensions with origin, license, permissions, compatibility, and distribution mode labels. |

**Critical constraints (must be explicit):**
- Discord user-client modding/third-party clients can conflict with Discord Terms of Service and platform policies. Arclight must not bypass authentication, platform security, or access restrictions.
- iOS public distribution has platform constraints (signing, entitlements, background/voice capabilities, push notifications, App Store/sideload/TestFlight/alternative distribution rules).
- Extension compatibility cannot be claimed without per-extension testing and license review.
- "Public distribution" means production-grade engineering, not a disposable mockup.

---

## 1. IPA Inspection (Provided Discord iOS IPA)

### 1.1 Artifact

| Field | Value |
|---|---|
| Path | `/home/void/com.hammerandchisel.discord_985746746_356.0.ipa` |
| File type | Zip archive (iOS IPA) |
| Size | 189M |
| SHA/MD5 | Not computed in this pass (can be added before release packaging) |
| Bundle ID | `com.hammerandchisel.discord` |
| Display name | Discord |
| Version | 356.0 (build 125033) |
| Minimum iOS | 16.0 |
| Xcode build | 27A9275 |
| Platform version | 27.1 |
| Device capabilities | `armv7`, `arm64` |
| URL schemes | `com.hammerandchisel.discord`, `discord`, `discord-prod` |

### 1.2 Structure Observations

Top-level IPA structure is standard: `Payload/Discord.app/...`, `iTunesMetadata.plist`, `iTunesArtwork`, `META-INF/`.

Key observed files/directories:
- `Payload/Discord.app/Discord` — main Mach-O arm64 executable (~29M extracted, 30,201,216 bytes in archive).
- `Payload/Discord.app/main.jsbundle` — 37,213,252 bytes. **Strong indicator of React Native JavaScript bundle.**
- `Payload/Discord.app/metro_deflated_assets.pack` — 8,897,292 bytes. **Metro/RN asset pack.**
- `Payload/Discord.app/Frameworks/hermesvm.framework/hermesvm` — 3,500,496 bytes. **Hermes JS engine present.**
- React Native privacy bundles (`React-Core_privacy.bundle`, `React-cxxreact_privacy.bundle`, etc.).
- `assets/` containing design/lottie/generated assets, module images, fonts (`ggsans-*`, `abcgintonord-*`).
- Frameworks observed include `hermesvm.framework`, `DiscordExtensionShared.framework`, `MuxCore.framework`, `YbridOgg.framework`, `DiscordMediaEngine.framework` (referenced by strings), among others (9 framework dirs at top level of Frameworks/).

### 1.3 Binary/String Signals

`strings` on main executable showed RN/Hermes/native module markers, including:
- `@rpath/hermesvm.framework/hermesvm`
- `Phoenix didn't ...; launching React Native` (startup/fallback diagnostics)
- `facebook::react::NativeDiscordMarkdown`, `TurboModule` symbols
- `RNGestureHandler*` component descriptors
- `DiscordExtensionShared.framework`, `DiscordMediaEngine.framework`

### 1.4 Interpretation

| Observation | Confidence | Implication |
|---|---|---|
| React Native + Hermes + Metro bundle | High | Discord iOS app is RN/Hermes-based; this aligns with existing RN mod client ecosystem. |
| `main.jsbundle` is large JS bundle | High | UI/logic largely in bundle; patching bundle can modify behavior but is fragile across versions. |
| Native frameworks for media/voice/extensions | High | Voice/media/calls likely depend on native Discord media stacks; full reimplementation is nontrivial. |
| Standard IPA structure, no visible jailbreak-only requirement in metadata | Medium | Sideload/re-sign distribution possible in principle, but Apple signing/capability limits apply. |

### 1.5 What Was Not Done (and why)

- No full binary decompilation/disassembly (no dedicated ARM64 reverse-engineering toolchain invoked; not required for Phase 1 architecture).
- No runtime instrumentation on device.
- No modification of the IPA.
- No entitlement/codesign cryptographic verification beyond archive inspection.
- No extraction of proprietary assets/code for reuse.

These are appropriate for Phase 1. Any deeper reverse engineering must respect legal boundaries and should only be used for compatibility/interop understanding, not copying proprietary code/UI.

---

## 2. Reference Client Research

> Note: External research was performed via web search/fetch on 2026-12-01. GitHub blob pages returned 503 in this environment; summaries are based on search results, official docs pages where accessible, and repository metadata. Claims are marked by confidence and should be validated against current upstream sources before implementation.

### 2.1 Revenge

| Area | Findings | Confidence |
|---|---|---|
| Identity | Revenge is a Discord mobile client modification; continuation of Bunny/Vendetta lineage. | High |
| Packaging | JS bundle loaded by loaders: RevengeXposed (root/Xposed) and Revenge Manager (non-root) for Android; iOS ecosystem exists in broader forks/tools. | Medium-High |
| Architecture | JS bundle intercepts/extends Discord RN app; plugin/theme/font customization; API surface over Discord internals/Metro. | High |
| Plugin model | Vendetta/Bunny-compatible plugin ecosystem; plugin manifests and JS/TS entrypoints; dependencies and lifecycle hooks (`onLoad`/`onUnload`) seen in examples. | Medium |
| Themes | Theme/font customization supported; legacy Vendetta/Bunny theme import mentioned. | Medium |
| Distribution | Bundle repo releases JS bundles; loaders inject. | High |
| License/risks | 3-Clause BSD for revenge-bundle (per search); unofficial mod, Discord ToS risk. | Medium |

**Arclight relevance:** Strong reference for plugin API ergonomics and Vendetta/Bunny compatibility expectations. Not a UI identity reference.

### 2.2 Bunny

| Area | Findings | Confidence |
|---|---|---|
| Identity | Discord mobile mod, fork of Vendetta; archived/no longer actively maintained per README snapshot. | High |
| Packaging | BunnyXposed (root), BunnyManager (non-root), iOS tweak/prebuilt artifacts mentioned historically. | Medium-High |
| Architecture | RN bundle injection/modification model; plugins/themes/fonts. | High |
| Plugin model | Vendetta-style plugin ecosystem; URL-based install; custom themes. | Medium |
| Status | Archived - compatibility target should be treated as legacy/stable-format, not active upstream. | High |

**Arclight relevance:** Legacy compatibility target; useful for format adapters and migration expectations.

### 2.3 Unbound

| Area | Findings | Confidence |
|---|---|---|
| Identity | Cross-platform Discord mobile client modification (iOS & Android), focused on control/stability/customisation. | High |
| Architecture | Shared loader architecture: C++ core with platform adapters; iOS Theos/ElleKit, Android Xposed/libxposed. JS runtime/bridge inside Discord. | High |
| Addon kinds | Plugins, themes, fonts, icon packs. | High |
| Plugin model | JS plugins with manifest; lifecycle (`start`/`stop`); Addon scope records patches/listeners/timers for cleanup; Metro module lookup; patching; Flux stores/actions; settings/buckets; i18n message keys. | High (from docs) |
| Themes/icon packs | Themes are JSON palette + optional background, no code; icon packs are folder of images, no code. | High (from docs) |
| Tooling | `ubd` CLI, bridge/debugger, dev workflow; marketplace/settings integration. | Medium-High |
| UX model | Adds Unbound section in Discord settings: Plugins, Design, Marketplace, Updates/Recovery. | High |

**Arclight relevance:** Best reference for modern addon lifecycle, cleanup/isolation discipline, and settings information architecture. Also the closest reference to the requested "customization hub" separation - but Arclight must have its own identity/design.

### 2.4 Raincord

| Area | Findings | Confidence |
|---|---|---|
| Identity | "rain" / Raincord, lightweight Discord mod for mobile (Android/iOS), currently beta. | High |
| Packaging | rainManager (Android), RainTweak (iOS). | High |
| Architecture | Mobile Discord mod; appears related to Vendetta/Bunny/Kettu family in ecosystem discussions, but "written from the ground up by creators of Kettu" claim seen in third-party listing - needs source verification. | Low-Medium |
| Plugin/theme model | Supports plugins/themes; exact manifest/API compatibility not fully verified in this pass. | Medium |
| Status | Beta; expect breakage; active development on Codeberg. | High |

**Arclight relevance:** Compatibility target candidate; requires deeper source audit before claiming support.

### 2.5 Cross-Client Observations

| Dimension | Revenge | Bunny | Unbound | Raincord | Arclight implication |
|---|---|---|---|---|---|
| Base strategy | RN bundle mod | RN bundle mod | RN bundle mod + native loader | RN bundle mod | Arclight needs a deliberate choice: patch Discord RN vs independent shell. Spec favors independent identity. |
| Plugin style | Vendetta/Bunny-like | Vendetta-like | Unbound Addon API | Likely Vendetta-adjacent, unverified | Design Arclight-native API first; adapters second. |
| Theme style | Theme objects/CSS-like/RN color maps (varies) | Similar | JSON palette + bg | Unverified | Support Arclight theme schema; build importers. |
| Font/icon packs | Supported | Supported | First-class addons | Unverified | First-class in Arclight. |
| Cleanup/isolation | Varies by API | Varies | Strong Addon scope cleanup | Unverified | Make cleanup/isolation mandatory. |
| Mobile-first settings | In Discord settings | In Discord settings | In Discord settings | In Discord settings | Arclight can have dedicated customization hub with own UI. |

---

## 3. Compatibility Assessment

### 3.1 Compatibility Principle

**No extension format is assumed compatible.** Compatibility is per-format, per-version, per-capability, and per-license.

### 3.2 Proposed Compatibility Tiers

| Tier | Meaning | User-facing label |
|---|---|---|
| C0 - Native | Built for Arclight API/schema | `Official Arclight` / `Arclight Native` |
| C1 - Verified Compatible | Third-party format tested on specific Arclight version | `Verified Compatible (Revenge/Bunny/...)` |
| C2 - Experimental Adapter | Loads through adapter, may be partial/broken | `Experimental Compatibility` |
| C3 - Import Only | Metadata/theme/font/icon imported; no runtime plugin execution | `Import Only` |
| C4 - Unsupported | Known incompatible or unsafe | `Unsupported` |

### 3.3 Format-by-Format Assessment

| Format | Likely compatibility | Technical blockers | Legal/licensing notes | Recommendation |
|---|---|---:|---|---|
| Revenge plugins | Medium | Different runtime globals, patch APIs, Metro internals, Discord version coupling | BSD-licensed code may be reusable with attribution; plugin content licenses vary | Build Revenge adapter after Arclight plugin API stabilizes; verify per plugin. |
| Bunny plugins | Medium | Archived ecosystem; Vendetta-style assumptions; old Discord internals | License review per repo/plugin | Treat as legacy Vendetta-family adapter target. |
| Raincord plugins/themes | Low-Medium (unknown) | Unverified API/schema; beta churn; source/license audit needed | Verify Codeberg license/redistribution terms | Research before promising; start with metadata/import experiments only. |
| Unbound plugins | Medium | Different Addon scope model, manifest fields, loader bridge, settings/i18n conventions | Check license; Unbound loader moved/archived repos; avoid copying code without compliance | Implement Unbound compatibility layer for selected stable APIs; no blanket claim. |
| Unbound themes/icon packs/fonts | Medium-High | Schema mapping likely straightforward if documented | Respect asset licenses | Prioritize as import-compatible formats. |
| Vendetta legacy themes/fonts | Medium | Legacy schema differences | Per-theme license | Support via importer/converter with validation. |

### 3.4 Capabilities Hard to Make Compatible

- Plugins that patch Discord's internal React Native component tree directly will break if Arclight uses a different UI tree.
- Plugins assuming Discord's exact module IDs/names/props.
- Plugins depending on native loader bridges specific to Xposed/ElleKit/libxposed.
- Features requiring privileged native entitlements not available in target distribution.

**Design response:** Arclight-native plugins should target Arclight's stable public API, not raw Discord internals. Compatibility adapters can provide a best-effort shim for legacy plugins, but the shim must be sandboxed and capability-scoped.

---

## 4. Technical Feasibility & Constraints

### 4.1 Feasibility Matrix

| Capability | Feasibility | Notes |
|---|---:|---|
| Custom mobile-first UI/design system | High | Fully under our control in Arclight shell. |
| Plugin/theme/icon/font marketplace UI | High | Standard app feature; backend/catalog needs design. |
| Theme engine with live preview | High | Requires tokenized design system and component registry. |
| Plugin runtime with permissions | Medium-High | Needs careful sandboxing/capability model; JS runtime isolation is limited on mobile. |
| Arclight-native plugins modifying Arclight UI | High | If UI is component-registry driven. |
| Legacy Discord-mod plugin compatibility | Medium-Low | Depends on how much Discord internals they assume. |
| Full Discord feature parity (DMs, servers, voice, media) | Medium | Large surface; voice/video/native media hardest. |
| "Supported and permitted Discord interfaces" only | Low-Medium | Official APIs do not cover full user-client parity; must be transparent. |
| iOS distribution without friction | Low-Medium | Signing, TestFlight/Enterprise/AltStore/sideloading constraints. |
| No telemetry/unnecessary background services | High | Design choice; verify dependencies. |

### 4.2 Platform Constraints

- **iOS signing/capabilities:** Push notifications, background audio, VoIP, keychain groups, app groups may require proper entitlements/profiles.
- **Public distribution:** App Store policy may restrict unofficial Discord clients; alternative iOS distribution (TestFlight where applicable, enterprise where eligible, EU alternative distribution/marketplaces where eligible, or sideloading) must be evaluated per jurisdiction and policy. Architecture must support signed, updatable builds and clear install flows.
- **Discord ToS/policy:** Third-party clients/automation may violate Discord ToS; account risk must be disclosed. Use only permitted interfaces/flows; no auth/CAPTCHA/rate-limit/security bypass.
- **Performance:** Custom UI must handle large guilds, message lists, media, and gateway events efficiently.
- **Security:** Plugins/themes/fonts are untrusted input. Parsing, rendering, and runtime execution need strict controls.

### 4.3 Legal / Policy Guardrails

- Do not bypass Discord authentication, CAPTCHAs, rate limits, or platform security.
- Do not claim affiliation with Discord.
- Do not redistribute third-party extensions without license/permission.
- Provide source/author/license/permissions for every extension.
- Make privacy and network behavior transparent.
- Add clear user warnings for unofficial-client/ToS risks.

---

## 5. Proposed Architecture

### 5.1 High-Level Shape

Arclight should be a **modular, layer-separated client**:

```text
+-------------------------------------------------------------+
|                     Arclight Experience                      |
|  Navigation | Screens | Settings | Marketplace | Editor      |
|  iOS: SwiftUI now  |  Android: Compose later (same contracts)|
+-------------------------------------------------------------+
|                 Arclight Design System (ADS)                 |
|  Tokens | Components | Motion | Icons | Typography | Themes  |
+-------------------------------------------------------------+
|                  Extension & Customization                   |
|  Plugin Runtime | Theme Engine | Font Engine | Icon Packs    |
|  Permissions | Compatibility Adapters | Config Store         |
+-------------------------------------------------------------+
|                 Application Domain Services                  |
|  Sessions | Messages | Guilds | DMs | Presence | Search     |
|  Notifications | Media | Voice | Profiles | Settings         |
+-------------------------------------------------------------+
|                Discord Integration Layer (DIL)               |
|  Auth | REST | Gateway | CDN/Media | Voice Signaling         |
|  Capability gates | Rate limits | Audit/logging              |
+-------------------------------------------------------------+
|                 Platform & Storage Layer                     |
|  iOS adapters now | Android adapters later | Secure storage  |
|  FS | Cache | Keychain/Keystore | Notifications | Media     |
+-------------------------------------------------------------+
```

### 5.2 Implementation Strategy

**Option A — Patch Discord IPA JS bundle/UI:** fast for mod-style tweaks, but conflicts with "complete UI redesign", public-distribution goals, and long-term maintainability. **Rejected.**

**Option B — Independent Arclight shell with Discord integration adapter:** aligns with identity, customization, and control goals. **Selected.**

**Option C — Hybrid native/media reuse:** independent Arclight UI/shell, but use native platform/media components and carefully isolated native integrations for voice/video/notifications where needed. **Selected as complement to B.**

### 5.3 App Stack Evaluation (Updated for Linux-first Development)

**Selected stack:** **Kotlin Multiplatform (KMP) shared core + Compose Multiplatform shared UI + native Swift/Kotlin integrations where genuinely necessary.**

> Update rationale: primary development is on Void Linux x86_64 with no local macOS. Shared Compose UI maximizes Linux-first development while preserving native integrations for iOS/Android platform capabilities. See `docs/COMPOSE_MULTIPLATFORM_FEASIBILITY.md`.

| Option | UI flexibility | Voice/media | Plugin support | Performance | Linux-first dev fit | Long-term maintenance | Verdict |
|---|---|---|---|---|---|---|---|
| KMP + SwiftUI iOS + Compose Android | Very high | Very high | High | Very high | Poor for iOS UI | Medium (two UI codebases) | **Superseded** - conflicts with Linux-first constraint |
| **KMP + Compose Multiplatform shared UI** | High | High (native integrations) | High | Med-High (validate iOS early) | **High** | High (one UI codebase) | **Selected** |
| Flutter + native plugins | High | Medium | Medium | Very good | Medium | Medium | Not selected |
| React Native | Medium | Medium | Medium | Good | Medium | Medium | Not selected |
| Fully native separate apps | Very high | Very high | Medium | Very high | Poor | Low | Rejected |

#### Stack responsibilities

| Layer | Technology | Linux-dev? | Notes |
|---|---|---:|---|
| Shared UI | Compose Multiplatform | Yes | Arclight design system, navigation, screens, settings, marketplace, theme editor - one consistent UI |
| Shared core | Kotlin Multiplatform | Yes | Domain, Discord integration, storage, extensions, marketplace, validation |
| Android app | Android + Compose MP entry | Yes | Local build/emulator/test on Linux |
| iOS app | Thin iOS entry + Compose MP framework | Remote build only | Xcode compile/sign/IPA via remote macOS CI |
| Native iOS integrations | Swift/Kotlin-Native interop | Code on Linux, build on CI | Keychain, push, VoIP/audio, JSC plugin runtime, share/files where needed |
| Native Android integrations | Kotlin | Yes | Notifications, foreground services, media, Keystore |
| Plugin runtime | Embedded JS engine behind capability bridge | Mostly | JSC on iOS, JSC/Hermes-capable runtime on Android; shared API/contracts in KMP |
| Voice/media | Native platform modules | Partial | Shared interfaces in KMP; platform implementations validated in CI/device tests |

#### Key constraints

- **iOS binaries still require macOS/Xcode** - unavoidable; handled by remote CI, not local dev.
- Compose iOS performance/accessibility must be validated early on real devices/simulators in CI.
- Native Swift used only where genuinely necessary; no parallel SwiftUI feature screens.
- Public plugin API remains stable/versioned; no raw Discord internals.

### 5.4 Core Modules

| Module | Responsibility | Key interfaces | Initial target |
|---|---|---|---|
| `shared:ui` (CMP) | Shared Arclight UI: design system, navigation, screens, settings, marketplace, theme editor | `ArclightRoot`, `NavigationGraph`, `ComponentRegistry` | Phase 2 |
| `shared:core` (KMP) | Domain models/use-cases, state, validation, policy gates | `MessageService`, `GuildService`, `PresenceService` | Phase 2 |
| `shared:core:discord` | Discord adapter; maps wire/API to domain models; policy/capability gates | `DiscordAuth`, `DiscordGateway`, `DiscordRest`, `DiscordMedia` | Phase 3 |
| `shared:core:extensions` | Plugin runtime contracts, manifests, permissions, lifecycle, adapters | `PluginHost`, `PermissionManager`, `ExtensionLoader` | Phase 4 |
| `shared:core:marketplace` | Catalog, install/update, signatures/checksums, metadata | `CatalogClient`, `InstallManager`, `UpdateManager` | Phase 5 |
| `shared:core:storage` | Config, cache, secrets, backups, migrations | `ConfigStore`, `SecretStore`, `BackupService` | Phase 2 |
| `androidApp` | Android entry, platform integrations, notifications, media/voice hooks | Android platform adapters | Phase 2 |
| `iosApp` | Thin iOS entry, Swift bridges for required native capabilities | iOS platform adapters | Phase 2+ via CI |
| `native/ios` | Swift bridges: Keychain, push, VoIP/audio, JSC plugin runtime where needed | `SecureStorageAdapter`, `AudioAdapter` | As needed |
| `native/android` | Kotlin integrations: Keystore, notifications, foreground services, media | Android adapters | As needed |

### 5.5 UI/Navigation Concept (Non-Discord)

Avoid Discord's server rail + channel sidebar + bottom tab clone. Proposed Arclight pattern:

- **Home Deck** — a customizable, card-based hub: recent conversations, active voice rooms, pinned spaces, mentions, quick actions.
- **Space Navigator** — unified navigator for servers/communities/folders; presented as adaptive panels/sheets, not a permanent left rail.
- **Conversation Canvas** — message view with configurable layout density, bubble/card styles, media presentation, and contextual action dock.
- **Command/Quick Switcher** — global gesture/keyboard/search entry point.
- **Customization Hub** — first-class destination for Core, Extensions, Appearance, Marketplace, Updates.

The layout should be **layout-editor driven**: users can reorder major surfaces, choose navigation style (dock, gesture, minimal), and swap component variants.

### 5.6 Plugin Architecture

#### Arclight Native Plugin Manifest (draft)

```json
{
  "schema": "arclight.plugin.v1",
  "id": "dev.example.my-plugin",
  "name": "My Plugin",
  "version": "1.0.0",
  "authors": [{"name": "Author", "url": "https://..."}],
  "description": "...",
  "license": "MIT",
  "source": "https://...",
  "entry": "index.js",
  "permissions": ["ui.settings", "messages.read", "commands.register"],
  "dependencies": [{"id": "arclight.core.utils", "version": "^1.0.0"}],
  "engines": {"arclight": ">=0.1.0"},
  "compat": {"discordApi": "user-client-adapter-v1"}
}
```

#### Runtime Model

- **Capability-based permissions.** No unrestricted access. Sensitive permissions require explicit user approval.
- **Lifecycle:** `onLoad(ctx)`, `onEnable(ctx)`, `onDisable()`, `onUnload()`.
- **Scoped context:** plugins receive only granted APIs (`ctx.ui`, `ctx.commands`, `ctx.settings`, `ctx.storage`, `ctx.network` if granted).
- **Cleanup registry:** every patch/listener/timer/UI registration tracked and auto-removed on disable/unload.
- **Isolation:** prefer process/worker isolation where platform allows; otherwise strict in-process sandbox + audited API surface. JS-in-process isolation is not a perfect security boundary - document this honestly.
- **Error containment:** plugin errors captured, surfaced in Plugin Manager, plugin auto-disabled on repeated fatal failures.

#### Permission Categories (draft)

| Permission | Risk | Notes |
|---|---|---|
| `ui.components` | Low | Register UI components/panels |
| `ui.settings` | Low | Add settings pages |
| `commands.register` | Low | Register commands |
| `storage.local` | Low | Plugin-scoped storage |
| `messages.read` | Medium | Read message content in allowed contexts |
| `messages.write` | High | Send/edit messages; explicit grant |
| `network.external` | High | External domains allowlist required |
| `account.metadata` | Medium | Profile/account metadata |
| `auth.session` | Critical | Should be extremely restricted/avoided |

### 5.7 Theme Engine

#### Token-First Design

All UI components consume Arclight Design Tokens (ADT). Themes modify tokens/components, not arbitrary app internals.

Token groups:
- Color: background/surface/text/accent/danger/success/border/overlay.
- Typography: font families, sizes, weights, line heights, letter spacing.
- Shape: radii, borders, shadows/elevation.
- Motion: durations, easing, spring presets, animation intensity.
- Layout: spacing, density, navigation mode, component variants.
- Iconography: icon pack mapping, stroke width, corner style.

#### Theme Schema (draft)

```json
{
  "schema": "arclight.theme.v1",
  "id": "community.crimson-veil",
  "name": "Crimson Veil",
  "type": "full",
  "tokens": {
    "color.bg.primary": "#0A0A0C",
    "color.bg.surface": "#141018",
    "color.accent.primary": "#B1123A",
    "color.accent.secondary": "#D81B60",
    "color.highlight": "#FF4D8D",
    "color.text.primary": "#F5EFF2"
  },
  "components": {
    "message.bubble": {"variant": "rounded", "opacity": 0.92},
    "navigation.dock": {"blur": true, "height": 72}
  },
  "assets": {
    "wallpaper": "assets/wallpaper.png",
    "iconPack": "arclight.icons.crimson"
  }
}
```

#### Theme Capabilities

- Full themes and component themes.
- Live preview in sandboxed preview frame.
- Import/export JSON bundle.
- Versioned migrations.
- Reset to safe default.
- Accessibility checks (contrast, font size, motion-reduced).

### 5.8 Marketplace Architecture

```text
Catalog Sources -> Normalizer -> Metadata/License Validator -> Index
                                                  |
                                           Marketplace API
                                                  |
                                        Arclight App Marketplace
                                                  |
                                Install Manager / Permission Prompt
                                                  |
                                  Local Extension Store + Sandboxed Runtime
```

Marketplace entry metadata:
- `id`, `name`, `type`, `version`, `author`, `description`, `screenshots`, `tags`
- `source` (official/community/Revenge/Bunny/Raincord/Unbound)
- `license`, `distributionMode` (`hosted`, `external-link`, `import-only`)
- `permissions`, `dependencies`, `compatibility`, `checksum/signature`
- `downloads`, `rating` (optional), `updatedAt`, `verifiedStatus`

**Important:** If redistribution is not permitted, store metadata and external link only; do not mirror files.

### 5.9 Settings Architecture

Arclight settings should be a first-class, Arclight-designed hub. Suggested structure:

```text
ARCLIGHT
  - Arclight Core
  - Extensions
  - Appearance
  - Marketplace
  - Updates

ACCOUNT
  - Account
  - Privacy
  - Notifications
  - Devices
  - Connections

CUSTOMIZATION
  - Themes
  - Icons
  - Fonts
  - Layout Editor
  - Plugin Permissions

ADVANCED
  - Developer Mode
  - Diagnostics (local)
  - Backup & Restore
  - Experimental Features
```

Design notes:
- Inspired by Unbound's clear separation, but visually and structurally Arclight-native.
- Every customization screen should have preview, reset, and permission/impact indicators.
- No hidden toggles; destructive actions require confirmation.

### 5.10 Data, Privacy, and Security

- **No unnecessary telemetry/analytics/tracking/background services.**
- Local-first config storage; secrets in platform secure storage (Keychain/Keystore).
- Extension install/update checksums; optional signature verification.
- External network access by plugins disabled by default; domain allowlist per permission grant.
- Config backup/export/import with explicit user action; include schema version and migration.
- Audit log (local) for extension installs, permission changes, and config resets.

---

## 6. Proposed Repository / Project Layout (Linux-first, CMP)

```text
arclight/
  docs/                         # research, architecture, security, Linux/CI/distribution
  shared/
    core/                       # KMP shared core: domain, discord, extensions, marketplace, storage
    ui/                         # Compose Multiplatform shared Arclight UI
  androidApp/                   # Android entry; local Linux build/emulator/test
  iosApp/                       # thin iOS entry; compiled by remote macOS CI
  apps/
    ios-swiftui-reference/      # preserved early SwiftUI scaffold (reference only)
  core/
    design-tokens/              # platform-agnostic token source (Crimson Noir)
  packages/
    plugin-sdk/                 # Arclight plugin API/types/docs
    theme-schema/               # theme/icon/font schemas and validators
  native/
    ios/                        # Swift bridges only where genuinely necessary
    android/                    # Kotlin native integrations
  tools/
    cli/                        # build/dev/packaging/validation tools
    extension-lint/             # manifest/schema/permission/license checks
  .github/workflows/            # android-linux.yml, ios-macos.yml
```

Phase 2 should create the minimum viable **real** skeleton for this structure (iOS app + shared core contracts + design tokens), not a disposable mockup.

---

## 7. Implementation Plan (Incremental)

### Phase 1 — Research and Architecture ✅ (this document)
- [x] Inspect provided Discord IPA (structure, bundle metadata, RN/Hermes signals).
- [x] Research Revenge, Bunny, Unbound, Raincord at high level.
- [x] Produce feasibility and compatibility assessment.
- [x] Propose architecture and modular boundaries.
- [x] Document risks, constraints, and unknowns.
- [x] Confirm product decisions: iOS now/cross-platform-ready, public distribution, hybrid KMP+native stack, compatibility priority.
- [ ] Deeper source/license audit for each reference client before adapter implementation.
- [ ] Validate Discord interface/policy constraints with dedicated legal/ToS review.

### Phase 2 — Arclight Core (Linux-first, CMP foundation)
- Create real CMP foundation: Gradle/KMP skeleton, `shared:core`, `shared:ui`, `androidApp`, `iosApp`.
- Implement Arclight Design System tokens (deep black/crimson/dark pink/highlight pink), typography, spacing, motion.
- Build custom navigation shell (Home Deck / Space Navigator / Conversation Canvas / Command Switcher / Customization Hub) - no Discord layout.
- Build component registry/screen scaffolding and settings hub structure.
- Establish local config store, secure storage abstraction, backup/export/import primitives.
- Set up Linux Android CI, remote macOS iOS CI, linting, tests, signing/update pipeline placeholders.

### Phase 3 — Communication
- Implement Discord integration adapter behind domain interfaces in shared core.
- Auth/session handling using permitted flows; no security bypasses.
- DMs, guilds, channels, messages, reactions, replies, attachments.
- Profiles, friend management, search, notifications.
- Voice/calls via native iOS adapters where feasible; clearly gate unsupported features.

### Phase 4 — Customization
- Arclight-native theme engine: schema, loader, live preview, reset, import/export.
- Arclight-native plugin runtime: manifest, permissions, lifecycle, cleanup, error isolation.
- Font/icon pack management.
- Layout editor and component customization.
- Developer mode, extension diagnostics, safe mode.

### Phase 5 — Marketplace & Compatibility
- Unified marketplace UI and catalog schema.
- Arclight-native extension publishing/install/update flow.
- Unbound theme/icon pack/font import (priority 2).
- Revenge adapter (priority 3), Bunny adapter (priority 4), Raincord adapter (priority 5) - verified per extension.
- License-aware distribution (hosted vs external-link vs import-only), signatures/checksums.

### Phase 6 — Polish & Public Release Readiness
- Motion/accessibility pass (reduced motion, contrast, dynamic type, VoiceOver).
- Performance profiling (lists, gateway events, media, startup).
- Security audit (extension permissions, sandboxing, parsers, dependency audit).
- Stability/testing, crash reporting (local-first/opt-in), release hardening.
- Public distribution docs, install/update flows, legal/policy disclosures.

---

## 8. Testing & Validation Strategy

| Area | Validation |
|---|---|
| Design system | Snapshot/UI tests; accessibility contrast checks; reduced-motion/dynamic type tests. |
| Shared core | KMP unit tests for domain, protocol mapping, config migrations, permission logic. |
| Theme engine | Schema validation, migration tests, live-preview tests, malformed theme fuzzing. |
| Plugin runtime | Permission enforcement tests, lifecycle cleanup tests, crash containment, adapter conformance tests. |
| Marketplace | Manifest/license validation, checksum/signature verification, dependency resolution tests. |
| Discord integration | Contract tests against mocked gateway/REST; rate-limit handling; reconnect/resync tests. |
| Security/privacy | Static analysis for secret leakage, dependency audit, plugin permission audit, local-only diagnostics verification. |
| Distribution | Signed build verification, update/rollback tests, backup/restore tests. |

No phase should be marked complete without tests appropriate to its risk.

---

## 9. Confirmed Decisions & Remaining Open Items

### Confirmed decisions
1. **Scope:** iOS implementation now, cross-platform-ready architecture (KMP shared core + native UI). No disposable prototype.
2. **Posture:** Public distribution goal; production-grade signing, updates, security, docs from the start.
3. **Discord boundary:** Fullest possible integration within applicable Discord policies/platform restrictions; no auth/security bypasses; unsupported features gated and documented.
4. **Stack:** Hybrid KMP shared core + SwiftUI iOS now + Compose Android later + native Swift/Kotlin integrations; JS plugin runtime embedded behind capability bridge.
5. **Compatibility priority:** Arclight-native -> Unbound themes/icons/fonts -> Revenge -> Bunny -> Raincord. Unified marketplace, per-extension verification, license-aware distribution.

### Remaining open items
1. **Discord policy/legal review:** Formal review of ToS/policy constraints for target distribution model and feature set.
2. **Public distribution channel:** App Store infeasibility likely; evaluate TestFlight/AltStore/EU alternative distribution/enterprise eligibility by jurisdiction.
3. **Voice/media scope for v1:** Which voice/call features are feasible on iOS first with compliant native integrations.
4. **Marketplace backend:** Start with signed static catalog/index (Git/JSON) for transparency; evaluate hosted service later.
5. **Plugin runtime sandbox level:** JavaScriptCore isolate + capability bridge initially; evaluate stronger process isolation where iOS allows.

---

## 10. Immediate Next Actions

1. Update supporting docs (`COMPATIBILITY_MATRIX.md`, `SECURITY_PRIVACY.md`, `EXTENSION_API_DRAFT.md`) to reflect confirmed decisions. **(done in this pass)**
2. Create real Phase 2 skeleton: iOS SwiftUI app, KMP shared core, design-token package, docs/tooling placeholders.
3. Define Arclight Design Token schema and default "Crimson Noir" theme (deep black/crimson/dark pink).
4. Define module contracts/interfaces for shell, domain, extensions, storage, and Discord adapter.
5. Set up CI/test/lint/build scripts for the iOS foundation.

---

*Arclight — YOU HAVE FULL CONTROL. But control must be paired with transparency, security, and respect for users and creators.*


---

## Addendum: iOS-Only Strategic Pivot (2026)

### Decision
Arclight is now **iOS-only** for the current product scope. Android has been removed from active build/config/CI/docs. This is intentional, not a temporary pause.

### What changed
- Removed: `androidApp/`, `.github/workflows/android-linux.yml`, `docs/ANDROID_LOCAL_BUILD.md`, Android Gradle plugins/targets/source sets.
- Preserved: shared core/ui code, design tokens, schemas, compatibility/security research, Rust evaluation, SwiftUI reference, historical docs.
- Updated: Gradle config now targets iOS only (`iosX64`, `iosArm64`, `iosSimulatorArm64`); `shared/ui` exports `SharedUI` static framework for iOS.
- Added: `iosApp/project.yml` (XcodeGen), Swift app entry (`ArclightApp.swift`, `ContentView.swift` wrapping `ComposeUIViewController`), iOS CI workflow generates Xcode project and builds unsigned simulator validation artifact.

### iOS Architecture Recommendation (before major rewrite)

**Recommendation: Keep Kotlin Multiplatform shared core + Compose Multiplatform shared UI + thin native Swift entry. Use Swift/SwiftUI/UIKit interop only where genuinely needed.**

| Option | Verdict | Reasoning |
|---|---|---|
| Compose Multiplatform iOS (shared UI) | **Recommended now** | Preserves existing Arclight shell, Linux-first dev, single UI codebase, fast iteration. iOS-only reduces CMP complexity (no Android target maintenance). Requires validation on macOS CI/real devices. |
| Native SwiftUI rewrite | Not now | Best native feel/accessibility, but throws away working shared UI, requires Mac/Xcode-heavy day-to-day dev, conflicts with Linux-first constraint. Consider later for specific screens/components if needed. |
| Hybrid (KMP core + SwiftUI UI) | Viable future path | Good native UX, but duplicates UI work now; keep as escape hatch. Shared core already structured for it. |

**Why CMP now:** the existing Arclight UI shell is already implemented in Compose common code; the team/dev env is Linux-first; iOS-only scope removes Android build burden; CMP iOS rendering is sufficient for custom UI if validated in CI and on real devices. Native Swift should be used for iOS-specific capabilities (Keychain, push, CallKit/VoIP, share sheets, background audio, JSC plugin bridge) behind interfaces.

**Risks to manage:** Compose iOS text input, accessibility/VoiceOver, scrolling/perf, keyboard/safe-area behavior, and native feel. Validate early on simulator CI and real iPhone. Isolate native integrations behind Kotlin interfaces/expect-actual where appropriate.

### Rust
Still postponed, not cancelled, not active.
