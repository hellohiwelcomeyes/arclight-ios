# Arclight Plugin SDK (Draft)

Arclight-native plugin API. Plugins target Arclight's stable public API and capability-based permissions.

## Status
Draft. The runtime contract is defined in `docs/EXTENSION_API_DRAFT.md`. This package will contain TypeScript types, helpers, and validation utilities.

## Principles
- Capability-based permissions (default deny)
- Scoped context
- Automatic cleanup on disable/unload
- No raw Discord internal access as public API
