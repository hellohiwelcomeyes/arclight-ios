# Arclight — Security & Privacy Model (Draft)

## Principles

- **User control:** users decide what is installed, enabled, and permitted.
- **Least privilege:** extensions get minimal capabilities.
- **Transparency:** no silent config changes, no hidden telemetry.
- **Defense in depth:** validation, sandboxing, permissions, audits, and recovery.
- **Honest boundaries:** document what cannot be perfectly secured on mobile JS runtimes.

## Threat Model (initial)

| Threat | Vector | Impact | Mitigation |
|---|---|---|---|
| Malicious plugin | Install from marketplace/URL | Data theft, unwanted actions, UI spoofing | Manifest validation, permission prompts, capability sandbox, code signing/checksums, community review, kill switch |
| Malicious theme/icon/font | Crafted asset/font/schema | Crashes, rendering bugs, possible parser exploits | Strict schema validation, asset parsing in safe decoders, size/type limits, preview sandbox |
| Permission overreach | Plugin requests broad permissions | Excessive access | Granular permissions, justification text, runtime prompts, revocation UI |
| Supply chain compromise | Upstream extension/update hijack | Mass compromise | Checksums/signatures, pinned versions, update review, rollback |
| Account/session exposure | Token theft via plugin or logs | Account takeover | Avoid exposing raw tokens; isolate secrets; redact logs; secure storage |
| Privacy leakage | Analytics/tracking dependencies | User profiling | No unnecessary telemetry; dependency audit; network audit; local-only diagnostics |
| Config corruption | Bad extension/update | App unusable | Safe mode/recovery, config backups, schema migrations, atomic writes |

## Permission Model

### Rules

1. Default deny. No sensitive capability without explicit grant.
2. Permissions are scoped, revocable, and auditable.
3. High-risk permissions require stronger UI confirmation and clear explanation.
4. Plugins must declare permissions in manifest; runtime escalation requires user prompt.
5. Users can view "last used" and revoke permissions.

### Draft Permission Groups

- **UI**: add settings/pages/components/commands.
- **Storage**: plugin-scoped local storage; no global filesystem by default.
- **Messages**: read/write/react/edit/delete — separate grants.
- **Network**: external domains allowlist; block by default.
- **Account**: basic profile metadata vs sensitive session data (session data should be near-never granted).
- **System**: notifications, clipboard, files — explicit per capability.

## Extension Runtime Safety

- Track all registrations (patches, commands, listeners, intervals, UI injections).
- Auto-cleanup on disable/unload.
- Error boundaries around plugin hooks.
- Repeated crash auto-disable with user notification.
- Safe Mode: launch with all extensions disabled.
- Plugin isolation: worker/process isolation where possible; otherwise constrained API.

## Data Handling

- Secrets in platform secure storage only.
- Config in local app storage with schema version.
- Backups are user-initiated and clearly labeled; optional encryption.
- No silent cloud sync unless user explicitly enables it.
- Logs must redact tokens, credentials, PII where possible.

## Telemetry Policy

- Default: **no telemetry, no analytics, no tracking**.
- If optional diagnostics are ever added, they must be off by default, explicit, minimal, and inspectable.
- Crash reports should be local-first; external submission requires user action.

## Update & Supply Chain

- Verify checksums/signatures for marketplace artifacts.
- Pin extension versions; updates are user-approved or clearly configured.
- Rollback to previous known-good version.
- Display changelog, permissions diff, and source/origin on update.

## Incident Response / Recovery

- Safe Mode entry from settings and recovery gesture.
- "Disable last installed extension" action.
- Reset appearance/extensions/core config separately.
- Export diagnostic bundle locally (user-controlled).
