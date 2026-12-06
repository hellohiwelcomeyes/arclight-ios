import SwiftUI
import WebKit

/// Official Discord web interface hosted inside Arclight.
/// Uses Discord's own authentication/networking. No token interception, no bypass.
struct DiscordWebView: UIViewRepresentable {
    let url: URL
    @ObservedObject var store: WebSessionStore

    func makeCoordinator() -> Coordinator { Coordinator(store: store) }

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        config.websiteDataStore = .default()
        config.allowsInlineMediaPlayback = true
        config.mediaTypesRequiringUserActionForPlayback = []
        let webView = WKWebView(frame: .zero, configuration: config)
        webView.navigationDelegate = context.coordinator
        webView.uiDelegate = context.coordinator
        webView.allowsBackForwardNavigationGestures = true
        webView.customUserAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1"
        webView.backgroundColor = UIColor.black
        webView.isOpaque = false
        webView.scrollView.backgroundColor = UIColor.black
        context.coordinator.webView = webView
        store.webView = webView
        if webView.url == nil {
            webView.load(URLRequest(url: url))
        }
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {
        // Keep existing session/navigation; don't reload on SwiftUI updates.
    }

    final class Coordinator: NSObject, WKNavigationDelegate, WKUIDelegate {
        let store: WebSessionStore
        weak var webView: WKWebView?
        init(store: WebSessionStore) { self.store = store }

        func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
            store.canGoBack = webView.canGoBack
            store.currentURL = webView.url?.absoluteString ?? ""
            store.title = webView.title ?? "Discord"
        }
        func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
            store.lastError = error.localizedDescription
        }
        func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
            store.lastError = error.localizedDescription
        }
        func webView(_ webView: WKWebView,
                     createWebViewWith configuration: WKWebViewConfiguration,
                     for navigationAction: WKNavigationAction,
                     windowFeatures: WKWindowFeatures) -> WKWebView? {
            // Open target=_blank in same view to keep session simple.
            if navigationAction.targetFrame == nil {
                webView.load(navigationAction.request)
            }
            return nil
        }
    }
}

final class WebSessionStore: ObservableObject {
    @Published var canGoBack: Bool = false
    @Published var currentURL: String = ""
    @Published var title: String = "Discord"
    @Published var lastError: String = ""
    weak var webView: WKWebView?

    func goBack() { webView?.goBack() }
    func reload() { webView?.reload() }
    func goHome() { webView?.load(URLRequest(url: URL(string: "https://discord.com/app")!)) }
}
