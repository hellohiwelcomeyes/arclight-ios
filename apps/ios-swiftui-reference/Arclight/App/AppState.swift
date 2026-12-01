import Foundation
import Combine

enum ArclightSurface: String, CaseIterable, Identifiable {
    case home = "Home"
    case spaces = "Spaces"
    case messages = "Messages"
    case marketplace = "Marketplace"
    case settings = "Settings"

    var id: String { rawValue }

    var systemImage: String {
        switch self {
        case .home: return "sparkles.rectangle.stack"
        case .spaces: return "circle.grid.2x2"
        case .messages: return "bubble.left.and.text.bubble.right"
        case .marketplace: return "bag"
        case .settings: return "slider.horizontal.3"
        }
    }
}

@MainActor
final class AppState: ObservableObject {
    @Published var selectedSurface: ArclightSurface = .home
    @Published var safeMode: Bool = false
    @Published var extensionsEnabled: Bool = true

    // Phase 2 placeholders - real services wired in later phases.
    let buildChannel: String = "foundation"
}
