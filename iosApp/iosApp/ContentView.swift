import SwiftUI
import WebKit
import SharedUI

struct ContentView: View {
    @StateObject private var runtime = DiscordRuntime.shared
    @State private var showConnectSheet = false
    @State private var showLiveData = false

    var body: some View {
        ZStack(alignment: .top) {
            Color(red: 0.043, green: 0.039, blue: 0.051).ignoresSafeArea()

            VStack(spacing: 0) {
                ConnectionBar(runtime: runtime,
                              onConnect: { showConnectSheet = true },
                              onLiveData: { showLiveData = true; runtime.probeSession() })
                    .padding(.horizontal, 12)
                    .padding(.top, 6)
                    .padding(.bottom, 8)

                ComposeView()
                    .ignoresSafeArea(.all)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            }

            // Hidden runtime host keeps the WKWebView alive for session probing.
            DiscordRuntimeHost(runtime: runtime)
                .frame(width: 1, height: 1)
                .opacity(0.01)
                .allowsHitTesting(false)
                .accessibilityHidden(true)
        }
        .preferredColorScheme(.dark)
        .sheet(isPresented: $showConnectSheet) {
            DiscordConnectSheet(runtime: runtime)
        }
        .sheet(isPresented: $showLiveData) {
            DiscordLiveDataSheet(runtime: runtime)
        }
        .onAppear { runtime.start() }
    }
}

struct ConnectionBar: View {
    @ObservedObject var runtime: DiscordRuntime
    let onConnect: () -> Void
    let onLiveData: () -> Void

    var body: some View {
        HStack(spacing: 10) {
            VStack(alignment: .leading, spacing: 2) {
                Text("ARCLIGHT")
                    .font(.system(size: 10, weight: .semibold))
                    .foregroundColor(Color(red: 1.0, green: 0.31, blue: 0.63))
                    .tracking(1.5)
                Text(runtime.status)
                    .font(.system(size: 11))
                    .foregroundColor(runtime.isAuthenticatedHint ? Color(red: 0.58, green: 0.88, blue: 0.72) : Color(red: 0.78, green: 0.72, blue: 0.76))
                    .lineLimit(1)
            }
            Spacer()
            Button(action: onLiveData) {
                Text("Live")
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundColor(Color(red: 0.96, green: 0.93, blue: 0.95))
                    .padding(.horizontal, 10)
                    .padding(.vertical, 8)
                    .background(RoundedRectangle(cornerRadius: 12, style: .continuous).fill(Color(red: 0.18, green: 0.14, blue: 0.19)))
            }
            Button(action: onConnect) {
                Text(runtime.isAuthenticatedHint ? "Session" : "Connect Discord")
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundColor(Color(red: 0.96, green: 0.93, blue: 0.95))
                    .padding(.horizontal, 12)
                    .padding(.vertical, 8)
                    .background(
                        RoundedRectangle(cornerRadius: 12, style: .continuous)
                            .fill(Color(red: 0.45, green: 0.14, blue: 0.28))
                    )
            }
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

struct DiscordConnectSheet: View {
    @ObservedObject var runtime: DiscordRuntime
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                VStack(alignment: .leading, spacing: 6) {
                    Text("Connect your Discord account")
                        .font(.system(size: 20, weight: .bold))
                        .foregroundColor(Color(red: 0.96, green: 0.93, blue: 0.95))
                    Text("Sign in on Discord's official page. Arclight does not read or store your password/token. This session is used as the Discord compatibility runtime.")
                        .font(.system(size: 12))
                        .foregroundColor(Color(red: 0.78, green: 0.72, blue: 0.76))
                }
                .padding(16)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Color(red: 0.07, green: 0.06, blue: 0.08))

                DiscordLoginWebView(onDismiss: {
                    runtime.reload()
                    DispatchQueue.main.asyncAfter(deadline: .now() + 2.0) { runtime.probeSession() }
                })
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .background(Color.black)
            }
            .background(Color.black)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("Close") {
                        dismiss()
                        runtime.reload()
                        DispatchQueue.main.asyncAfter(deadline: .now() + 2.0) { runtime.probeSession() }
                    }
                    .foregroundColor(Color(red: 1.0, green: 0.31, blue: 0.63))
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Reload") { runtime.reload(); runtime.probeSession() }
                        .foregroundColor(Color(red: 0.96, green: 0.93, blue: 0.95))
                }
            }
        }
    }
}

/// Separate login webview using the same default data store (shared cookies/session).
struct DiscordLoginWebView: UIViewRepresentable {
    let onDismiss: () -> Void

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        config.websiteDataStore = .default()
        config.allowsInlineMediaPlayback = true
        let web = WKWebView(frame: .zero, configuration: config)
        web.customUserAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1"
        web.backgroundColor = UIColor.black
        web.isOpaque = false
        web.load(URLRequest(url: URL(string: "https://discord.com/login")!))
        return web
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}
}

struct DiscordRuntimeHost: UIViewRepresentable {
    @ObservedObject var runtime: DiscordRuntime
    func makeUIView(context: Context) -> WKWebView { runtime.webView }
    func updateUIView(_ uiView: WKWebView, context: Context) {}
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }
    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
