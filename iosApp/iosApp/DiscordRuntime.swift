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
    @Published var snapshot: DiscordSnapshot = DiscordSnapshot()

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
        // Non-secret probe: reads visible Discord web DOM state only (no tokens/credentials).
        let js = """
        (function() {
          function txt(el){ return (el && (el.textContent||'') || '').trim(); }
          function uniq(arr){ const s=new Set(); return arr.filter(x=>{const k=x.id+'|'+x.name; if(!x.name||s.has(k)) return false; s.add(k); return true;}); }
          try {
            const url = location.href || '';
            const isLogin = url.includes('/login') || url.includes('/register');
            const nameEl = document.querySelector('[class*="nameTag"] [class*="title"], [class*="panelTitle"], [aria-label*="User area"] [class*="title"]');
            const username = txt(nameEl).slice(0,64);

            const guilds = uniq(Array.from(document.querySelectorAll('[data-list-item-id^="guildsnav___"]')).map((el,i)=>{
              const id = (el.getAttribute('data-list-item-id')||'').replace('guildsnav___','');
              const img = el.querySelector('img');
              const name = (el.getAttribute('aria-label') || (img && img.getAttribute('alt')) || txt(el) || ('Guild ' + (i+1))).slice(0,40);
              return {id:id||String(i), name:name};
            })).slice(0,50);

            const channelEls = Array.from(document.querySelectorAll('a[data-list-item-id^="channels___"], a[href*="/channels/"]'));
            const channels = uniq(channelEls.map((el,i)=>{
              const href = el.getAttribute('href') || '';
              const m = href.match(/\\/channels\\/[^/]+\\/([0-9]+)/);
              const id = m ? m[1] : (el.getAttribute('data-list-item-id')||String(i));
              const name = (el.getAttribute('aria-label') || txt(el)).replace(/\s+/g,' ').slice(0,40);
              return {id:id, name:name};
            })).slice(0,60);

            const msgEls = Array.from(document.querySelectorAll('[id^="chat-messages-"], [class*="messageListItem"]')).slice(-20);
            const messages = msgEls.map((el,i)=>{
              const id = el.getAttribute('id') || ('m'+i);
              const author = txt(el.querySelector('[class*="username"], [class*="header"] [class*="author"]')).slice(0,40) || 'Discord user';
              const content = txt(el.querySelector('[class*="messageContent"], [class*="markup"]')).slice(0,220);
              return {id:id, author:author, content:content};
            }).filter(m=>m.content.length>0).slice(-15);

            return JSON.stringify({ok:true, isLogin:isLogin, url:url, username:username, guilds:guilds, channels:channels, messages:messages});
          } catch(e) {
            return JSON.stringify({ok:false, isLogin:true, url:(location.href||''), username:'', guilds:[], channels:[], messages:[], error:String(e)});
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
        guard let data = raw.data(using: .utf8) else { return }
        if let snap = try? JSONDecoder().decode(DiscordSnapshot.self, from: data) {
            snapshot = snap
            let isLogin = snap.isLogin
            let name = snap.username.trimmingCharacters(in: .whitespacesAndNewlines)
            currentURL = snap.url.isEmpty ? currentURL : snap.url
            isAuthenticatedHint = !isLogin && (currentURL.contains("/channels") || currentURL.contains("/app"))
            if !name.isEmpty { displayName = name }
            if isAuthenticatedHint {
                let g = snap.guilds.count
                let c = snap.channels.count
                let base = displayName.isEmpty ? "Discord session active" : "Connected as \(displayName)"
                status = "\(base) • \(g) guilds • \(c) channels"
            } else if currentURL.contains("/login") {
                status = "Waiting for Discord login"
            } else if !snap.error.isEmpty {
                status = "Runtime loaded (probe limited)"
            } else {
                status = "Discord runtime loaded"
            }
            return
        }
        // fallback
        guard let obj = try? JSONSerialization.jsonObject(with: data) as? [String: Any] else { return }
        let isLogin = obj["isLogin"] as? Bool ?? true
        let name = (obj["username"] as? String ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
        let url = (obj["url"] as? String ?? currentURL)
        currentURL = url
        isAuthenticatedHint = !isLogin && (url.contains("/channels") || url.contains("/app"))
        if !name.isEmpty { displayName = name }
        status = isAuthenticatedHint ? (displayName.isEmpty ? "Discord session active" : "Connected as \(displayName)") : "Waiting for Discord login"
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
