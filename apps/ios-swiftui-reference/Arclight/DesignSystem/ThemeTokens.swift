import SwiftUI

struct ArclightColorTokens {
    let bgPrimary = Color(hex: "#07070A")
    let bgSecondary = Color(hex: "#0E0B10")
    let bgSurface = Color(hex: "#151118")
    let bgSurfaceRaised = Color(hex: "#1C1620")
    let accentPrimary = Color(hex: "#8F1533")
    let accentSecondary = Color(hex: "#B61C4E")
    let accentTertiary = Color(hex: "#D83A72")
    let highlight = Color(hex: "#FF4F8B")
    let textPrimary = Color(hex: "#F5EEF2")
    let textSecondary = Color(hex: "#C9BCC3")
    let textMuted = Color(hex: "#8E828A")
    let borderSubtle = Color.white.opacity(0.08)
    let borderDefault = Color.white.opacity(0.14)
}

struct ArclightTypographyTokens {
    let display = "Avenir Next"
    let body = "Avenir Next"
    let mono = "SF Mono"
}

struct ArclightLayoutTokens {
    let radiusSm: CGFloat = 10
    let radiusMd: CGFloat = 14
    let radiusLg: CGFloat = 20
    let space2: CGFloat = 8
    let space3: CGFloat = 12
    let space4: CGFloat = 16
    let space6: CGFloat = 24
}

struct ArclightTokens {
    let color = ArclightColorTokens()
    let type = ArclightTypographyTokens()
    let layout = ArclightLayoutTokens()

    static let crimsonNoir = ArclightTokens()
}

extension Color {
    init(hex: String) {
        let cleaned = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: cleaned).scanHexInt64(&int)
        let a, r, g, b: UInt64
        switch cleaned.count {
        case 6:
            (a, r, g, b) = (255, (int >> 16) & 0xff, (int >> 8) & 0xff, int & 0xff)
        case 8:
            (r, g, b, a) = ((int >> 24) & 0xff, (int >> 16) & 0xff, (int >> 8) & 0xff, int & 0xff)
        default:
            (a, r, g, b) = (255, 0, 0, 0)
        }
        self.init(.sRGB, red: Double(r) / 255, green: Double(g) / 255, blue: Double(b) / 255, opacity: Double(a) / 255)
    }
}
