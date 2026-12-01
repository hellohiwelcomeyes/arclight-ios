# Arclight Core (KMP)

Cross-platform shared core for Arclight. This directory is the foundation for shared domain logic, Discord integration adapters, extension contracts, marketplace logic, storage models, and design token schemas.

## Intended modules
- `domain/` - Discord-agnostic models and use-cases
- `discord/` - policy-gated Discord integration adapter
- `extensions/` - manifest/permissions/runtime contracts
- `marketplace/` - catalog/install/update logic
- `storage/` - config, migrations, backup models
- `design-tokens/` - shared token schema/serialization

## Status
Phase 2 foundation scaffold. KMP Gradle configuration and module contracts will be expanded as iOS foundation is wired.
