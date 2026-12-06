import Foundation
import WebKit

/// Hidden Discord web runtime used as a compatibility transport.
/// - Auth happens on Discord's own page (WKWebView). Arclight does not read/steal credentials.
/// - Bridge extracts only non-secret UI state (logged-in, display name, guild/channel names) when possible.
/// - This is a compatibility layer, not the Arclight UI.
final class DiscordRuntime: NSObject, ObservableObject, WKNavigationDelegate, WKUIDelegate {
    static let shared = DiscordRuntime()

    @Published var isLoaded: Bool = false
    @Published var isAuthenticatedHint: Bool = false
    @Published var displayName: String = ""
    @Published var currentURL: String = ""
    @Published var lastError: String = ""
    @Published var status: String = "Not connected"

    let webView: WKWebView
    private var pendingAuthCompletion: (() -> Void)?

    override init() {
        let config = WKWebViewConfiguration()
        config.websiteDataStore = .default()
        config.allowsInlineMediaPlayback = true
        let contentController = WKUserContentController()
        config.userContentController = contentController
        webView = WKWebView(frame: .zero, configuration: config)
        super.init()
        webView.navigationDelegate = self
        webView.uiDelegate = self
        webView.customUserAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1"
        contentController.add(self, name: "arclightBridge")
    }

    func start() {
        guard webView.url == nil else { return }
        status = "Starting Discord runtime..."
        webView.load(URLRequest(url: URL(string: "https://discord.com/app")!))
    }

    func openLogin() {
        status = "Connecting to Discord..."
        webView.load(URLRequest(url: URL(string: "https://discord.com/login")!))
    }

    func reload() { webView.reload() }

    func probeSession() {
        // Non-secret probe: only checks visible logged-in hints from Discord web DOM.
        let js = """
        (function() {
          try {
            const url = location.href || '';
            const isLogin = url.includes('/login') || url.includes('/register');
            // Try to read visible username text from common Discord web UI areas; may fail if UI changes.
            const nameEl = document.querySelector('[class*="username"], [aria-label*="User area"] [class*="title"], [data-text-variant]');
            const name = nameEl ? (nameEl.textContent || '').trim().slice(0, 64) : '';
            const guilds = Array.from(document.querySelectorAll('[data-list-item-id^="guildsnav___"]')).length;
            return JSON.stringify({ok:true, isLogin:isLogin, url:url, name:name, guilds:guilds});
          } catch(e) {
            return JSON.stringify({ok:false, error:String(e), url:location.href||''});
          }
        })();
        """
        webView.evaluateJavaScript(js) { [weak self] result, _ in
            guard let self else { return }
            let raw = (result as? String) ?? "{}"
            self.handleProbe(raw: raw)
        }
    }

    private func handleProbe(raw: String) {
        guard let data = raw.data(using: .utf8),
              let obj = try? JSONSerialization.jsonObject(with: data) as? [String: Any] else { return }
        let isLogin = obj["isLogin"] as? Bool ?? true
        let name = (obj["name"] as? String ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
        let url = (obj["url"] as? String ?? currentURL)
        currentURL = url
        isAuthenticatedHint = !isLogin && (url.contains("/channels") || url.contains("/app"))
        if !name.isEmpty { displayName = name }
        if isAuthenticatedHint {
            status = displayName.isEmpty ? "Discord session active" : "Connected as \(displayName)"
        } else if url.contains("/login") {
            status = "Waiting for Discord login"
        } else {
            status = "Discord runtime loaded"
        }
    }

    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        isLoaded = true
        currentURL = webView.url?.absoluteString ?? currentURL
        // Probe after load; Discord web is SPA so also probe after delay.
        probeSession()
        DispatchQueue.main.asyncAfter(deadline: .now() + 2.0) { [weak self] in self?.probeSession() }
        DispatchQueue.main.asyncAfter(deadline: .now() + 5.0) { [weak self] in self?.probeSession() }
    }

    func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
        lastError = error.localizedDescription
        status = "Runtime error: \(error.localizedDescription)"
    }
    func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
        lastError = error.localizedDescription
        status = "Connection error: \(error.localizedDescription)"
    }
}

extension DiscordRuntime: WKScriptMessageHandler {
    func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        // Reserved for future non-secret state bridge messages.
        guard message.name == "arclightBridge" else { return }
        if let body = message.body as? String { handleProbe(raw: body) }
    }
}
