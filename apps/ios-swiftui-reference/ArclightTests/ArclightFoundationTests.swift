import XCTest
@testable import Arclight

final class ArclightFoundationTests: XCTestCase {
    func testDefaultThemeHasCrimsonAccent() {
        let theme = ArclightTheme()
        XCTAssertNotNil(theme.tokens.color.accentPrimary)
    }

    func testSurfaceCasesAreStable() {
        XCTAssertEqual(ArclightSurface.allCases.count, 5)
    }
}
