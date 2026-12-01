# Arclight iOS (Phase 2 Foundation)

This is the real iOS SwiftUI foundation for Arclight. It is **not a disposable mockup**.

## Current state
- SwiftUI app shell with custom Arclight navigation (no Discord layout).
- Crimson Noir design tokens and base components.
- Placeholder feature surfaces: Home Deck, Spaces, Conversation Canvas, Marketplace, Customization Hub.
- XcodeGen `project.yml` for reproducible project generation.

## Generate project (macOS)
```bash
brew install xcodegen
cd apps/ios
xcodegen generate
open Arclight.xcodeproj
```

## Build
Requires Xcode 15+ / iOS 17 SDK.

## Notes
- This environment (Linux) cannot compile SwiftUI/iOS targets; sources are structured for macOS/Xcode builds.
- Shared cross-platform logic will live in `/core` (KMP) and be wired into iOS through native adapters.
