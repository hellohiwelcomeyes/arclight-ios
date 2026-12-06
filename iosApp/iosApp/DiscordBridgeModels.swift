import Foundation

struct DiscordGuild: Identifiable, Codable {
    let id: String
    let name: String
}

struct DiscordChannel: Identifiable, Codable {
    let id: String
    let name: String
}

struct DiscordMessage: Identifiable, Codable {
    let id: String
    let author: String
    let content: String
}

struct DiscordSnapshot: Codable {
    var ok: Bool = false
    var isLogin: Bool = true
    var url: String = ""
    var username: String = ""
    var guilds: [DiscordGuild] = []
    var channels: [DiscordChannel] = []
    var messages: [DiscordMessage] = []
    var error: String = ""
}
