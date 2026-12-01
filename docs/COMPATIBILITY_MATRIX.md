# Arclight — Extension Compatibility Matrix (Draft)

> Status: Draft. **No compatibility is claimed until verified by tests and license review.**

## Confirmed Priority Order

1. **Arclight-native** plugins, themes, icons, fonts (first-class, stable target)
2. **Unbound** themes, icon packs, fonts (import/compatibility)
3. **Revenge** compatibility (adapter, verified per extension)
4. **Bunny** compatibility (legacy adapter, verified per extension)
5. **Raincord** compatibility (research-first adapter, verified per extension)

## Legend

- **Native**: Arclight-native format.
- **Adapter**: Loaded via compatibility layer.
- **Import**: Converted/imported into Arclight format; original runtime not executed.
- **External link**: Metadata only; user installs from original source.
- **Unsupported**: Not supported; may be unsafe or incompatible.

## Matrix

| Source | Type | Expected path | Tier | Status | Key risks | Required before support |
|---|---|---|---:|---|---|---|
| Arclight | Plugins | Native runtime | C0 | Planned | API stability | Define stable API v1, permission model, tests |
| Arclight | Themes | Native schema | C0 | Planned | Schema migration | Token schema + validator + preview sandbox |
| Arclight | Icon packs | Native schema | C0 | Planned | Missing icon mappings | Icon map spec + fallback behavior |
| Arclight | Fonts | Native schema | C0 | Planned | Font licensing/rendering | Font validation, license metadata, fallback stack |
| Revenge | Plugins | Adapter | C1/C2 | Research | Discord internal patch assumptions; API mismatch | Source/license audit; shim API; conformance tests |
| Revenge | Themes | Import/Adapter | C1/C3 | Research | Token/model mismatch | Schema mapping; contrast/sanity validation |
| Bunny | Plugins | Adapter (legacy) | C2 | Research | Archived; old Discord internals | Audit archived format; legacy shim; per-plugin tests |
| Bunny | Themes | Import | C3 | Research | Legacy fields | Converter + validation |
| Raincord | Plugins | Adapter | C2/C4 | Research | Unverified format; beta churn | Source audit; manifest/API capture; license check |
| Raincord | Themes | Import/Adapter | C2/C3 | Research | Unverified schema | Sample collection + converter tests |
| Unbound | Plugins | Adapter | C1/C2 | Research | Different lifecycle/bridge/Metro assumptions | API surface mapping; cleanup semantics; tests |
| Unbound | Themes | Import | C1/C3 | Research | Palette/background model differences | Schema mapper; preview; accessibility checks |
| Unbound | Icon packs | Import | C1 | Research | Asset naming/path differences | Icon map converter; license verification |
| Unbound | Fonts | Import | C1 | Research | Font format/licensing | Font package validator; license metadata |

## Verification Checklist (per extension)

- [ ] Source/origin identified.
- [ ] License/distribution permission verified.
- [ ] Manifest/schema validated.
- [ ] Permissions reviewed and minimized.
- [ ] Static scan for obvious malicious patterns (no guarantee).
- [ ] Runtime test on supported Arclight versions.
- [ ] Cleanup/uninstall test.
- [ ] User-facing compatibility label applied.

## Distribution Policy

| License/permission | Action |
|---|---|
| Permissive, redistribution allowed | May host with attribution and license text |
| Redistribution allowed with conditions | Host only if conditions met |
| No redistribution / unclear | Metadata + external link only |
| Proprietary/restricted | Do not host; link only if allowed |

*Never distribute third-party extensions without respecting licensing and distribution permissions.*
