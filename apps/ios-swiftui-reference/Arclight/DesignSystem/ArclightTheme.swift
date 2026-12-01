import SwiftUI

struct ArclightTheme {
    let tokens: ArclightTokens

    init(tokens: ArclightTokens = .crimsonNoir) {
        self.tokens = tokens
    }

    func cardBackground() -> some ShapeStyle {
        tokens.color.bgSurface
    }
}

private struct ArclightThemeKey: EnvironmentKey {
    static let defaultValue = ArclightTheme()
}

extension EnvironmentValues {
    var arclightTheme: ArclightTheme {
        get { self[ArclightThemeKey.self] }
        set { self[ArclightThemeKey.self] = newValue }
    }
}
