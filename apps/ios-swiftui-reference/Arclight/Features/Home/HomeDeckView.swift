import SwiftUI

struct HomeDeckView: View {
    @Environment(\.arclightTheme) private var theme

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                ArclightSectionTitle("Home Deck", subtitle: "Your space, your signal.")
                ArclightCard {
                    VStack(alignment: .leading, spacing: 10) {
                        Label("Active Now", systemImage: "dot.radiowaves.left.and.right")
                            .foregroundStyle(theme.tokens.color.highlight)
                        Text("Voice, mentions, and ongoing conversations will live here.")
                            .foregroundStyle(theme.tokens.color.textSecondary)
                    }
                }
                ArclightCard {
                    VStack(alignment: .leading, spacing: 10) {
                        Label("Pinned Spaces", systemImage: "pin")
                            .foregroundStyle(theme.tokens.color.accentTertiary)
                        Text("Customizable space cards replace the traditional server rail.")
                            .foregroundStyle(theme.tokens.color.textSecondary)
                    }
                }
            }
            .padding(20)
        }
    }
}
