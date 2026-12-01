import SwiftUI

struct SpacesView: View {
    @Environment(\.arclightTheme) private var theme

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                ArclightSectionTitle("Spaces", subtitle: "Communities, reimagined.")
                ArclightCard {
                    Text("Space Navigator will replace server rail + channel sidebar with an adaptive, user-configurable layout.")
                        .foregroundStyle(theme.tokens.color.textSecondary)
                }
            }
            .padding(20)
        }
    }
}
