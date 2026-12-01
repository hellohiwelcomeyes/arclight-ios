import SwiftUI

struct SettingsHubView: View {
    @Environment(\.arclightTheme) private var theme

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                ArclightSectionTitle("Customization Hub", subtitle: "You have full control.")
                settingsGroup("ARCLIGHT", items: ["Arclight Core", "Extensions", "Appearance", "Marketplace", "Updates"])
                settingsGroup("ACCOUNT", items: ["Account", "Privacy", "Notifications", "Devices", "Connections"])
                settingsGroup("CUSTOMIZATION", items: ["Themes", "Icons", "Fonts", "Layout Editor", "Plugin Permissions"])
            }
            .padding(20)
        }
    }

    private func settingsGroup(_ title: String, items: [String]) -> some View {
        ArclightCard {
            VStack(alignment: .leading, spacing: 12) {
                Text(title)
                    .font(.system(size: 11, weight: .semibold))
                    .tracking(1.5)
                    .foregroundStyle(theme.tokens.color.highlight)
                ForEach(items, id: \.self) { item in
                    HStack {
                        Text(item)
                            .foregroundStyle(theme.tokens.color.textPrimary)
                        Spacer()
                        Image(systemName: "chevron.right")
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundStyle(theme.tokens.color.textMuted)
                    }
                    if item != items.last { Divider().overlay(theme.tokens.color.borderSubtle) }
                }
            }
        }
    }
}
