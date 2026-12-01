import SwiftUI

struct ConversationView: View {
    @Environment(\.arclightTheme) private var theme

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            ArclightSectionTitle("Conversation Canvas", subtitle: "Messages without Discord's old layout.")
                .padding(.horizontal, 20)
                .padding(.top, 20)
            ArclightCard {
                VStack(alignment: .leading, spacing: 12) {
                    Text("Message rendering, replies, reactions, attachments, and media previews will be implemented in Phase 3.")
                        .foregroundStyle(theme.tokens.color.textSecondary)
                    Text("No Discord message layout will be preserved.")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(theme.tokens.color.highlight)
                }
            }
            .padding(.horizontal, 20)
            Spacer()
        }
    }
}
