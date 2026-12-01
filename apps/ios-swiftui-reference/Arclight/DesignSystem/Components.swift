import SwiftUI

struct ArclightCard<Content: View>: View {
    @Environment(\.arclightTheme) private var theme
    let content: Content

    init(@ViewBuilder content: () -> Content) {
        self.content = content()
    }

    var body: some View {
        content
            .padding(16)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(theme.tokens.color.bgSurface, in: RoundedRectangle(cornerRadius: theme.tokens.layout.radiusLg, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: theme.tokens.layout.radiusLg, style: .continuous)
                    .stroke(theme.tokens.color.borderSubtle, lineWidth: 1)
            )
    }
}

struct ArclightSectionTitle: View {
    @Environment(\.arclightTheme) private var theme
    let title: String
    let subtitle: String?

    init(_ title: String, subtitle: String? = nil) {
        self.title = title
        self.subtitle = subtitle
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title)
                .font(.system(size: 24, weight: .bold))
            if let subtitle {
                Text(subtitle)
                    .font(.system(size: 14, weight: .regular))
                    .foregroundStyle(theme.tokens.color.textSecondary)
            }
        }
    }
}
