import SwiftUI

struct MarketplaceView: View {
    @Environment(\.arclightTheme) private var theme

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                ArclightSectionTitle("Marketplace", subtitle: "Extensions with origin, permissions, and trust.")
                ForEach(["Arclight Native", "Unbound Imports", "Revenge (Experimental)", "Bunny (Legacy)", "Raincord (Research)"], id: \.self) { label in
                    ArclightCard {
                        HStack {
                            Text(label)
                                .font(.system(size: 15, weight: .semibold))
                            Spacer()
                            Text("Phase 5")
                                .font(.system(size: 12, weight: .medium))
                                .foregroundStyle(theme.tokens.color.textMuted)
                        }
                    }
                }
            }
            .padding(20)
        }
    }
}
