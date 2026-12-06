import SwiftUI

struct DiscordLiveDataSheet: View {
    @ObservedObject var runtime: DiscordRuntime
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    statusCard
                    sectionTitle("Spaces (guilds from session)")
                    if runtime.snapshot.guilds.isEmpty {
                        empty("No guilds detected yet. Connect Discord and open a server, then refresh.")
                    } else {
                        ForEach(runtime.snapshot.guilds) { g in
                            row(title: g.name, subtitle: "guild id: \(g.id)")
                        }
                    }

                    sectionTitle("Channels (visible)")
                    if runtime.snapshot.channels.isEmpty {
                        empty("No channels detected yet. Open a server/channel in session, then refresh.")
                    } else {
                        ForEach(runtime.snapshot.channels) { c in
                            row(title: "#\(c.name)", subtitle: "channel id: \(c.id)")
                        }
                    }

                    sectionTitle("Recent messages (visible)")
                    if runtime.snapshot.messages.isEmpty {
                        empty("No messages detected yet. Open a channel with messages, then refresh.")
                    } else {
                        ForEach(runtime.snapshot.messages) { m in
                            VStack(alignment: .leading, spacing: 4) {
                                Text(m.author)
                                    .font(.system(size: 12, weight: .semibold))
                                    .foregroundColor(Color(red: 1.0, green: 0.48, blue: 0.72))
                                Text(m.content)
                                    .font(.system(size: 14))
                                    .foregroundColor(Color(red: 0.96, green: 0.93, blue: 0.95))
                            }
                            .padding(12)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .background(cardBg())
                        }
                    }

                    Text("This view shows non-secret data read from your active Discord web session DOM (no tokens/passwords). It is a compatibility bridge milestone, not full native Discord parity.")
                        .font(.system(size: 11))
                        .foregroundColor(Color(red: 0.72, green: 0.65, blue: 0.69))
                        .padding(.top, 8)
                }
                .padding(16)
            }
            .background(Color(red: 0.043, green: 0.039, blue: 0.051))
            .navigationTitle("Live Discord")
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("Close") { dismiss() }
                        .foregroundColor(Color(red: 1.0, green: 0.31, blue: 0.63))
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Refresh") { runtime.probeSession() }
                        .foregroundColor(Color(red: 0.96, green: 0.93, blue: 0.95))
                }
            }
        }
    }

    private var statusCard: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(runtime.isAuthenticatedHint ? "Session connected" : "Session not connected")
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(Color(red: 0.96, green: 0.93, blue: 0.95))
            Text(runtime.status)
                .font(.system(size: 12))
                .foregroundColor(Color(red: 0.78, green: 0.72, blue: 0.76))
            if !runtime.currentURL.isEmpty {
                Text(runtime.currentURL)
                    .font(.system(size: 10))
                    .foregroundColor(Color(red: 0.55, green: 0.49, blue: 0.53))
                    .lineLimit(1)
            }
        }
        .padding(14)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(cardBg())
    }

    private func sectionTitle(_ t: String) -> some View {
        Text(t)
            .font(.system(size: 13, weight: .semibold))
            .foregroundColor(Color(red: 1.0, green: 0.31, blue: 0.63))
    }

    private func row(title: String, subtitle: String) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(title).font(.system(size: 14, weight: .medium)).foregroundColor(Color(red: 0.96, green: 0.93, blue: 0.95))
            Text(subtitle).font(.system(size: 10)).foregroundColor(Color(red: 0.55, green: 0.49, blue: 0.53))
        }
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(cardBg())
    }

    private func empty(_ t: String) -> some View {
        Text(t).font(.system(size: 12)).foregroundColor(Color(red: 0.72, green: 0.65, blue: 0.69))
            .padding(12).frame(maxWidth: .infinity, alignment: .leading).background(cardBg())
    }

    private func cardBg() -> some View {
        RoundedRectangle(cornerRadius: 14, style: .continuous)
            .fill(Color(red: 0.09, green: 0.08, blue: 0.11))
            .overlay(RoundedRectangle(cornerRadius: 14, style: .continuous).stroke(Color(red: 0.35, green: 0.16, blue: 0.25), lineWidth: 1))
    }
}
