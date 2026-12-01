# Arclight — Rust-First Architecture Evaluation

> Date: 2026-12-01  
> Status: **Evaluation / recommendation - no rewrite started**  
> Constraint: Linux-first (Void Linux x86_64, runit), Android local build, iOS remote macOS CI, public cross-platform product, long-term quality over speed.

## 1. Executive Recommendation

**Recommended direction: Option B evolving to Option C - Rust shared core first, thin native/platform UI shells initially, with a deliberate path toward maximum Rust UI where mature.**

- **Short/medium term:** Keep the current Kotlin/CMP skeleton as a **temporary validation shell** while building a Rust core (`arclight-core`) that owns protocol, state, crypto, storage, extension runtime, and business logic.
- **Long term:** Move as much UI and platform functionality into Rust as feasible, but only after Rust mobile UI options are validated against Arclight's actual requirements (complex chat UI, media, voice, accessibility, animations, text input, IME, screen readers).
- **Do not start a massive rewrite now.** Build the Rust core in parallel, define stable FFI/boundary contracts, and migrate feature-by-feature.

### Why not "entirely Rust now"?

A fully Rust iOS/Android client is *technically possible in pieces*, but as of 2026 the Rust mobile UI ecosystem still has tradeoffs for a high-polish, media-heavy, accessibility-sensitive chat client. The highest-risk areas are mobile UI polish, platform accessibility, voice/video integration, push notifications, background behavior, and app-store/distribution tooling. Rust is excellent for the core; UI/platform shells should be minimized, not pretended away.

## 2. Rust Technology Evaluation

| Area | Candidates | Maturity | Mobile | Assessment |
|---|---|---:|---:|---|
| Cross-platform UI (webview) | **Tauri v2** | Med-High | Android/iOS supported, production caveats | Good for web-skilled UI; WebView UX/perf/accessibility inconsistencies; plugin ecosystem still maturing on mobile; not ideal for "premium custom native-feel" chat UI. |
| Cross-platform UI (Rust-native/reactive) | **Dioxus** | Medium | Mobile targets exist; WebView/native renderer paths vary | Promising one-codebase story; mobile/native rendering maturity and complex chat/media polish need validation. |
| Cross-platform UI (declarative native-ish) | **Slint** | Med-High | Desktop/embedded strong; Android/iOS possible but less proven for complex chat apps | Great for embedded/simple apps; likely limiting for rich Discord-like client UI, complex text/media/layouts. |
| Cross-platform UI (immediate/retained) | **egui**, **Iced** | Medium | Limited/uneven mobile story | Better for tools/debug/dashboards than premium mobile chat client. |
| Cross-platform UI (Flutter bridge) | **flutter_rust_bridge** | Med-High | Strong | Good Rust core + Flutter UI path, but introduces Dart/UI split and not Rust-all-the-way. |
| Native shell + Rust core | **UniFFI / cbindgen / JNI / Swift FFI** | High | Yes | Most pragmatic today. Rust owns core; Swift/Kotlin UI thin. |
| Async/runtime | **tokio** | High | Yes | Standard choice; be mindful of mobile battery/background constraints. |
| HTTP/WS | **reqwest**, **hyper**, **tungstenite/tokio-tungstenite**, **quinn** (QUIC) | High | Yes | Strong for Discord REST/Gateway/WebSocket. |
| Serialization | **serde**, **serde_json**, **simd-json** (careful), **rmp/CBOR/protobuf** | High | Yes | Use serde; versioned schemas for config/extensions. |
| Storage | **rusqlite/sqlx(sqlite)**, **redb**, **sled** (careful) | Med-High | Yes | SQLite is safest default for local cache/state. |
| Crypto/TLS | **rustls**, **ring**, **dalek**, **chacha20poly1305** | High | Yes | Strong; avoid custom crypto. |
| Media/voice | **webrtc-rs**, **opus**, **symphonia**, **gstreamer bindings** | Medium | Mixed | Feasible but complex; mobile audio/VoIP/camera/background often needs native platform integration. |
| Notifications/push | platform APIs via native bridges | High (native) | Yes | Must be platform-native; Rust core handles logic only. |
| Extension sandbox | **Wasmtime/Wasmer** (WASM) | High | Mobile feasible with care | Best for sandboxed third-party plugins; capability-based host API required. |

## 3. Architecture Options Compared

### A. Entirely Rust application (including UI/platform)
- **Pros:** Maximum Rust ownership, memory safety, unified language, strong core logic.
- **Cons:** High risk in mobile UI polish, accessibility, IME, platform integrations, app lifecycle, push/VoIP/background, store tooling. Current Rust mobile UI frameworks not yet a slam dunk for a complex Discord-class client.
- **Verdict:** **Aspirational long-term target, not immediate rewrite.**

### B. Rust shared core + thin native platform interfaces
- **Pros:** Rust owns critical logic; native UI/platform gets best iOS/Android behavior; lowest delivery risk; Linux-first core dev possible.
- **Cons:** UI not in Rust; two UI shells if native; or one UI shell if using CMP/other.
- **Verdict:** **Best near-term foundation.**

### C. Rust core + cross-platform UI framework
- **Pros:** One UI codebase; can be Rust UI (Dioxus/Tauri/Slint) or non-Rust UI with Rust core.
- **Cons:** If Rust UI framework chosen prematurely, may hit maturity walls. If non-Rust UI, less Rust purity.
- **Verdict:** **Good staged target after core stabilization; select UI framework by prototype validation.**

### D. Hybrid: Rust core + native/platform-specific components where needed
- **Pros:** Honest, practical, high quality. Keeps Rust where it wins; native where OS requires.
- **Cons:** Not "100% Rust" purity.
- **Verdict:** **Most realistic production path.** Recommended as operating model even in Rust-first strategy.

## 4. Recommended Target Architecture

```text
+--------------------------------------------------------------+
|                    Arclight Experience                        |
|  Phase 1: thin native/CMP UI shells                          |
|  Phase 2+: evaluated Rust UI candidate for selected surfaces  |
+-----------------------------+--------------------------------+
                              |
                     FFI / UniFFI / C ABI
                              |
+--------------------------------------------------------------+
|                     arclight-core (Rust)                      |
|  domain | state | commands | events | policies | validation   |
+--------------------------------------------------------------+
|  arclight-discord   |  arclight-extensions  |  arclight-media |
|  REST/Gateway/voice |  WASM host/capabilities|  decode/cache   |
|  policy gates       |  signing/permissions   |  pipelines      |
+--------------------------------------------------------------+
|  arclight-storage   |  arclight-crypto      |  arclight-sync  |
|  SQLite/cache       |  rustls/no custom crypto|  config/backup |
+--------------------------------------------------------------+
| Platform bridges (minimal, isolated)                          |
|  iOS: Swift (Keychain, APNs, CallKit/VoIP, audio, share)      |
|  Android: Kotlin (Keystore, FCM, foreground svc, audio)       |
+--------------------------------------------------------------+
```

### Rust crate layout (future)

```text
crates/
  arclight-core/           # domain models, state machines, commands/events
  arclight-discord/        # gateway/rest/media protocol, policy gates
  arclight-storage/        # sqlite/cache/config/migrations
  arclight-extensions/     # manifest validation, WASM host, permissions
  arclight-marketplace/    # catalog, signatures, dependency/license checks
  arclight-crypto/         # key handling, signatures, secure primitives wrappers
  arclight-ffi/            # UniFFI/C ABI bindings
  arclight-cli/            # Linux dev tools, lint, schema validation
apps/
  android/                 # thin Kotlin shell (temporary or long-term)
  ios/                     # thin Swift shell (temporary or long-term)
  linux/                   # dev/test shell
```

## 5. Discord Feature Feasibility (Honest)

> Discord does not provide a general-purpose official API for unrestricted third-party user-account clients. User-token/client behavior can conflict with Discord ToS/policy. Arclight must not bypass auth/security/CAPTCHA/rate limits.

| Feature | Feasibility | Notes / Restrictions |
|---|---:|---|
| Auth (supported methods) | Medium | Must use permitted flows; no bypasses; may be limited vs official client. |
| Servers/channels/categories | Medium | Depends on permitted API/gateway access; full parity uncertain. |
| Text messaging/edit/delete | Medium | Core feasible if permitted; rate limits/policy constraints apply. |
| Reactions/emoji | Medium | Commonly feasible; custom emoji/sticker edge cases vary. |
| Threads | Medium | API/gateway support varies by access model. |
| Attachments/media | Medium | Upload/download feasible; CDN/media handling needed. |
| Voice/video/calls | Medium-Low | Complex: WebRTC/DTLS/SRTP/E2EE (DAVE), platform audio, background/VoIP. High effort/risk. |
| Notifications | Medium | Mobile push requires platform services; user-client push parity may be limited. |
| Search | Medium-Low | Depends on available endpoints/permissions. |
| Friends/DMs | Medium | Feasible with permitted access; policy risk. |
| User settings | Medium-Low | Many settings are client-specific/undocumented. |
| Accessibility | High (UI-dependent) | Must be built into UI shell; Rust core can expose semantic state. |
| Rich presence | Low-Medium | Platform/API constraints; not guaranteed for third-party client parity. |

**Conclusion:** "Complete independent Discord client experience" is an ambitious goal. Arclight can pursue high feature coverage, but unsupported/restricted areas must be clearly labeled and must not be implemented via policy/security evasion.

## 6. Plugin & Marketplace Architecture (Rust-first)

### Model
- **Arclight-native extensions first.**
- **WASM sandbox** for untrusted third-party code (Wasmtime/Wasmer candidate). Native Rust plugins only for trusted/first-party or explicitly privileged developer mode.
- **Capability-based permissions**: manifest declares capabilities; host grants minimal scoped handles.
- **Resource limits:** CPU/time budgets, memory caps, network allowlist, storage quota.
- **Isolation:** no direct filesystem/network/Discord token access; all through host APIs.
- **Versioned ABI/API:** semver + compatibility checks.
- **Signing/verification:** signed packages, checksums, provenance, rollback.
- **Safe mode:** disable all extensions on crash loop.

### Compatibility adapters
- Unbound themes/icons/fonts: import/conversion likely feasible.
- Revenge/Bunny/Raincord plugins: high variance; adapters possible only for documented/stable subsets. Many assume Discord internals - cannot promise parity.
- Never silently redistribute third-party content without permission.

## 7. Migration Risks

| Risk | Impact | Mitigation |
|---|---|---|
| Rust mobile UI immaturity | Poor UX/accessibility/perf | Keep UI shell thin; prototype before committing; migrate by surface |
| FFI boundary complexity | Bugs, crashes, memory issues | UniFFI/cbindgen, strict ownership rules, fuzz/property tests |
| Voice/video complexity | Long delays, instability | Isolate as native/media module; phase delivery; test on real devices |
| Discord policy/ToS | Account/platform risk | No bypasses; clear disclosures; capability gating |
| Double maintenance during migration | Slowdown | Define stable core contracts; migrate feature-by-feature; avoid duplicate business logic |
| Team/tooling overhead | Build friction | Reproducible toolchains, CI, Linux-first scripts |
| Over-rewrite | Lost momentum | No big-bang rewrite; keep CMP shell operational until Rust replacement proven |

## 8. Phased Migration Roadmap

### Phase R0 - Evaluation (now)
- Produce this evaluation. No rewrite.
- Keep CMP skeleton buildable on Linux and iOS CI.
- Define Rust core boundaries and FFI contract style.

### Phase R1 - Rust Core Bootstrap (Linux-first)
- Create `crates/arclight-core`, `arclight-storage`, `arclight-extensions` (schema/validation only).
- Build on Linux with stable Rust toolchain; unit tests/fuzz where appropriate.
- No mobile UI rewrite yet.

### Phase R2 - Rust Core Integration
- Expose core via UniFFI/C ABI to Android/Kotlin and iOS/Swift.
- Move domain/state/config/validation logic from shared Kotlin to Rust.
- CMP/native shells become thin renderers over Rust state.

### Phase R3 - Discord & Extension Runtime
- Implement policy-gated Discord adapter in Rust (permitted interfaces only).
- Implement WASM extension host with capability permissions and safe mode.
- Keep platform-native push/audio/VoIP bridges minimal.

### Phase R4 - Rust UI Prototyping
- Build small prototype surfaces in candidate Rust UI frameworks (Dioxus/Slint/Tauri evaluated by real criteria).
- Measure: text input/IME, scrolling, animations, accessibility, media, performance, mobile packaging.
- Only adopt if it meets Arclight quality bar.

### Phase R5 - Selective UI Migration
- Migrate surfaces that pass validation; keep native shell for OS-critical features.
- Goal: "Rust at core and as much of the application implemented in Rust as technically and legally feasible."

## 9. What Should Happen Next

1. **Do not rewrite now.** Stabilize Linux build/CI for current skeleton.
2. Create Rust workspace scaffold in `crates/` with `arclight-core` + schema validation + CLI tests (Linux-native).
3. Define FFI boundary (UniFFI preferred) and core command/event model.
4. Prototype one vertical slice in Rust core (config + theme token validation + extension manifest validation) consumed by current app shell.
5. Run a focused Rust mobile UI spike (Dioxus/Slint/Tauri) against Arclight UI requirements before any UI migration decision.

## 10. Honest Bottom Line

- **Predominantly Rust:** realistic and recommended.
- **Entirely Rust today:** not recommended as an immediate full rewrite; possible long-term only with careful validation and acceptance of native bridges for OS-specific capabilities.
- **Rust at core:** absolutely the right long-term move for Arclight's quality/security/maintainability goals.
