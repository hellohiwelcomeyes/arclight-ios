# Arclight — Extension API Draft (v0)

> Draft for discussion. Not stable. Do not implement third-party compatibility claims against this until v1 is finalized.

## 1. Design Goals

- Arclight-native first; adapters for legacy formats second.
- Capability-based permissions.
- Deterministic cleanup.
- Stable public API; no raw Discord internals required for common plugins.
- Mobile-safe and user-auditable.

## 2. Extension Types

| Type | Purpose | Code |
|---|---|---|
| Plugin | Behavior/UI extension | Yes (JS/TS bundle) |
| Theme | Token/component visual customization | No (JSON + assets) |
| Icon Pack | Icon mappings/assets | No (manifest + assets) |
| Font Pack | Typography assets/mappings | No (manifest + assets) |

## 3. Plugin Manifest (draft)

```json
{
  "schema": "arclight.plugin.v1",
  "id": "com.example.plugin",
  "name": "Example Plugin",
  "version": "1.0.0",
  "description": "What it does",
  "authors": [{"name": "Name", "id": "optional-id", "url": "https://..."}],
  "license": "MIT",
  "source": "https://...",
  "entry": "dist/index.js",
  "permissions": ["ui.settings", "commands.register"],
  "optionalPermissions": ["network.external"],
  "dependencies": [],
  "engines": {"arclight": ">=0.1.0 <1.0.0"}
}
```

## 4. Plugin Lifecycle (draft)

```ts
export interface ArclightPlugin {
  onLoad?(ctx: PluginContext): void | Promise<void>;
  onEnable?(ctx: PluginContext): void | Promise<void>;
  onDisable?(): void | Promise<void>;
  onUnload?(): void | Promise<void>;
  settings?: SettingsDefinition;
}
```

Rules:
- `ctx` provides scoped APIs only for granted permissions.
- Registrations made through `ctx` are tracked and auto-cleaned on disable/unload.
- Exceptions are isolated and reported to Plugin Manager.

## 5. Plugin Context (draft)

```ts
interface PluginContext {
  meta: { id: string; version: string; manifest: PluginManifest };
  logger: { debug(...a:any[]):void; info(...a:any[]):void; warn(...a:any[]):void; error(...a:any[]):void };
  settings: SettingsAPI;
  storage: ScopedStorageAPI;
  ui: UIAPI;            // requires ui.* permissions
  commands: CommandAPI; // requires commands.register
  patches: PatchAPI;    // requires patch.* permissions
  network: NetworkAPI;  // requires network.external + allowlist
  i18n: I18nAPI;
}
```

## 6. Theme Schema (draft)

```json
{
  "schema": "arclight.theme.v1",
  "id": "com.example.theme",
  "name": "Example Theme",
  "version": "1.0.0",
  "type": "full",
  "tokens": {
    "color.bg.primary": "#0A0A0C",
    "color.accent.primary": "#B1123A"
  },
  "components": {},
  "assets": {}
}
```

## 7. Icon Pack Schema (draft)

```json
{
  "schema": "arclight.icons.v1",
  "id": "com.example.icons",
  "name": "Example Icons",
  "version": "1.0.0",
  "icons": {
    "nav.home": "icons/home.svg",
    "nav.marketplace": "icons/marketplace.svg"
  }
}
```

## 8. Font Pack Schema (draft)

```json
{
  "schema": "arclight.fonts.v1",
  "id": "com.example.fonts",
  "name": "Example Fonts",
  "version": "1.0.0",
  "fonts": {
    "body": [{"weight": 400, "style": "normal", "file": "fonts/Body-Regular.ttf"}],
    "heading": [{"weight": 700, "style": "normal", "file": "fonts/Heading-Bold.ttf"}]
  }
}
```

## 9. Compatibility Adapters

Adapters translate foreign manifests/runtime calls to Arclight capabilities.

| Adapter | Strategy | Confidence |
|---|---|---|
| Revenge/Bunny/Vendetta family | Shim common plugin lifecycle, settings, patch helpers; map theme tokens where possible | Medium |
| Unbound | Map Addon scope/lifecycle, settings/buckets, theme/icon/font formats | Medium |
| Raincord | Research-first; no adapter until format verified | Low |

Adapters must report: `native`, `verified-compatible`, `experimental`, `import-only`, or `unsupported`.

## 10. Open Design Decisions

- JS runtime: embedded JS engine, Hermes/JSC, or WebView-isolated runtime?
- Patch model: allow DOM-like/RN-tree patching only for Arclight components, or also Discord adapter layer?
- Signature format for marketplace packages.
- Dependency resolution semantics (semver, conflicts, optional deps).
- How to expose message/guild APIs without encouraging ToS-violating automation.
