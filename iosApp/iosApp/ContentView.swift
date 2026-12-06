import SwiftUI
import SharedUI

enum ArclightMode: String, CaseIterable, Identifiable {
    case arclight = "Arclight UI"
    case discord = "Discord (Official)"
    var id: String { rawValue }
}

struct ContentView: View {
    @State private var mode: ArclightMode = .arclight
    @StateObject private var discordSession = WebSessionStore()

    var body: some View {
        ZStack(alignment: .top) {
            Color(red: 0.043, green: 0.039, blue: 0.051).ignoresSafeArea()

            VStack(spacing: 0) {
                ModeBar(mode: $mode, session: discordSession)
                    .padding(.horizontal, 12)
                    .padding(.top, 6)
                    .padding(.bottom, 8)

                Group {
                    switch mode {
                    case .arclight:
                        ComposeView()
                            .ignoresSafeArea(.all)
                    case .discord:
                        DiscordOfficialMode(session: discordSession)
                            .ignoresSafeArea(.all, edges: [.bottom])
                    }
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            }
        }
        .preferredColorScheme(.dark)
    }
}

struct ModeBar: View {
    @Binding var mode: ArclightMode
    @ObservedObject var session: WebSessionStore

    var body: some View {
        HStack(spacing: 10) {
            VStack(alignment: .leading, spacing: 2) {
                Text("ARCLIGHT")
                    .font(.system(size: 10, weight: .semibold))
                    .foregroundColor(Color(red: 1.0, green: 0.31, blue: 0.63))
                    .tracking(1.5)
                Text(mode == .arclight ? "Original Arclight interface" : "Official Discord interface (same account session)")
                    .font(.system(size: 11))
                    .foregroundColor(Color(red: 0.78, green: 0.72, blue: 0.76))
                    .lineLimit(1)
            }
            Spacer()
            Picker("Mode", selection: $mode) {
                Text("Arclight").tag(ArclightMode.arclight)
                Text("Discord").tag(ArclightMode.discord)
            }
            .pickerStyle(.segmented)
            .frame(width: 190)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 10)
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(Color(red: 0.09, green: 0.08, blue: 0.11))
                .overlay(
                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                        .stroke(Color(red: 0.35, green: 0.16, blue: 0.25), lineWidth: 1)
                )
        )
    }
}

struct DiscordOfficialMode: View {
    @ObservedObject var session: WebSessionStore

    var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: 12) {
                Button(action: { session.goBack() }) {
                    Image(systemName: "chevron.left")
                        .foregroundColor(session.canGoBack ? Color(red: 0.96, green: 0.93, blue: 0.95) : .gray)
                }
                .disabled(!session.canGoBack)
                Button(action: { session.reload() }) {
                    Image(systemName: "arrow.clockwise")
                        .foregroundColor(Color(red: 0.96, green: 0.93, blue: 0.95))
                }
                Button(action: { session.goHome() }) {
                    Image(systemName: "house")
                        .foregroundColor(Color(red: 0.96, green: 0.93, blue: 0.95))
                }
                Text(session.currentURL.isEmpty ? "https://discord.com/app" : session.currentURL)
                    .font(.system(size: 11))
                    .foregroundColor(Color(red: 0.55, green: 0.49, blue: 0.53))
                    .lineLimit(1)
                    .truncationMode(.middle)
                Spacer()
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 8)
            .background(Color(red: 0.06, green: 0.05, blue: 0.07))

            if !session.lastError.isEmpty {
                Text("Load issue: \(session.lastError)")
                    .font(.system(size: 11))
                    .foregroundColor(Color(red: 1.0, green: 0.55, blue: 0.6))
                    .padding(.horizontal, 14)
                    .padding(.vertical, 6)
            }

            DiscordWebView(url: URL(string: "https://discord.com/app")!, store: session)
        }
        .background(Color.black)
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
