# Arclight — Signing and Distribution (iOS)

> iOS-only project. Linux-first development: signing happens in remote macOS CI, never by manual local Mac work.

## 1. iOS Signing

### Required Apple assets (when distributing)
- Apple Developer Program enrollment (for official distribution channels).
- Signing certificate (`.p12`) - stored as CI secret.
- Provisioning profile(s) - stored as CI secret.
- ExportOptions.plist - stored as CI secret.
- App Store Connect API key (for TestFlight/upload automation, when used).

### CI secrets (GitHub Actions, environment `ios-signing`)

| Secret | Purpose |
|---|---|
| `APPLE_CERTIFICATE_P12_BASE64` | Signing certificate |
| `APPLE_CERTIFICATE_PASSWORD` | P12 password |
| `APPLE_PROVISIONING_PROFILE_BASE64` | Provisioning profile |
| `APPLE_TEAM_ID` | Team ID |
| `APPLE_EXPORT_OPTIONS_PLIST_BASE64` | Export options for `xcodebuild -exportArchive` |
| `APP_STORE_CONNECT_KEY_ID` | ASC API key ID (optional, upload) |
| `APP_STORE_CONNECT_ISSUER_ID` | ASC issuer (optional, upload) |
| `APP_STORE_CONNECT_PRIVATE_KEY` | ASC API private key (optional, upload) |

Never commit certs/profiles/keys to the repo.

### Build modes
- **PR/push validation:** unsigned simulator build only (no secrets required). **Not distributable.**
- **Internal signed build:** development/ad-hoc profile, IPA artifact - only when secrets configured.
- **Release:** distribution profile, TestFlight/App Store Connect or approved alternative distribution.

## 2. iOS Distribution Realities

- Unofficial Discord clients may face App Store policy/ToS constraints. Public distribution strategy must be evaluated legally and by platform policy.
- Possible channels (subject to eligibility/policy): TestFlight, AltStore/sideloading flows, EU alternative distribution where eligible. **Do not assume eligibility.**
- Arclight must provide clear install, update, and risk disclosures.

## 3. Updates

- In-app update checks must be user-visible and configurable.
- Signed artifacts/checksums required.
- Rollback path: keep previous known-good artifact; config backup before migrations.
- No silent forced updates without clear user communication.

## 4. Release Checklist

- [ ] Version/changelog updated
- [ ] Linux checks green
- [ ] macOS CI iOS build green
- [ ] Signing secrets/profiles valid
- [ ] Checksums generated
- [ ] Privacy/policy/ToS disclosures updated
- [ ] Backup/rollback path verified

## 5. Historical Note

Android signing/build instructions were retired when Arclight became iOS-only. If Android is ever revisited, restore them from git history with an explicit scope decision.
