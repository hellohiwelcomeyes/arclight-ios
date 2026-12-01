import SwiftUI

struct RootView: View {
    @EnvironmentObject private var appState: AppState
    @Environment(\.arclightTheme) private var theme

    var body: some View {
        ZStack(alignment: .bottom) {
            background
            VStack(spacing: 0) {
                header
                content
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            }
            .padding(.bottom, 88)
            ArclightDock(selected: $appState.selectedSurface)
                .padding(.horizontal, 16)
                .padding(.bottom, 12)
        }
        .foregroundStyle(theme.tokens.color.textPrimary)
    }

    private var background: some View {
        LinearGradient(
            colors: [theme.tokens.color.bgPrimary, theme.tokens.color.bgSecondary, Color(hex: "#120C14")],
            startPoint: .topLeading,
            endPoint: .bottomTrailing
        )
        .overlay(alignment: .topTrailing) {
            Circle()
                .fill(theme.tokens.color.accentPrimary.opacity(0.22))
                .frame(width: 260, height: 260)
                .blur(radius: 40)
                .offset(x: 80, y: -100)
        }
        .ignoresSafeArea()
    }

    private var header: some View {
        HStack {
            VStack(alignment: .leading, spacing: 2) {
                Text("ARCLIGHT")
                    .font(.system(size: 12, weight: .semibold, design: .default))
                    .tracking(2)
                    .foregroundStyle(theme.tokens.color.highlight)
                Text(appState.selectedSurface.rawValue)
                    .font(.system(size: 28, weight: .bold, design: .default))
            }
            Spacer()
            Button(action: {}) {
                Image(systemName: "magnifyingglass")
                    .font(.system(size: 16, weight: .semibold))
                    .frame(width: 40, height: 40)
                    .background(theme.tokens.color.bgSurfaceRaised, in: RoundedRectangle(cornerRadius: 12, style: .continuous))
            }
            .buttonStyle(.plain)
        }
        .padding(.horizontal, 20)
        .padding(.top, 16)
        .padding(.bottom, 12)
    }

    @ViewBuilder
    private var content: some View {
        switch appState.selectedSurface {
        case .home: HomeDeckView()
        case .spaces: SpacesView()
        case .messages: ConversationView()
        case .marketplace: MarketplaceView()
        case .settings: SettingsHubView()
        }
    }
}

struct ArclightDock: View {
    @Binding var selected: ArclightSurface
    @Environment(\.arclightTheme) private var theme

    var body: some View {
        HStack(spacing: 8) {
            ForEach(ArclightSurface.allCases) { surface in
                Button {
                    selected = surface
                } label: {
                    VStack(spacing: 4) {
                        Image(systemName: surface.systemImage)
                            .font(.system(size: 16, weight: .semibold))
                        Text(surface.rawValue)
                            .font(.system(size: 10, weight: .medium))
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 10)
                    .foregroundStyle(selected == surface ? theme.tokens.color.textPrimary : theme.tokens.color.textMuted)
                    .background(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .fill(selected == surface ? theme.tokens.color.accentPrimary.opacity(0.35) : .clear)
                    )
                }
                .buttonStyle(.plain)
            }
        }
        .padding(8)
        .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: 22, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .stroke(theme.tokens.color.borderSubtle, lineWidth: 1)
        )
    }
}
