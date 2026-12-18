import SwiftUI

extension ProPlan {
    static let app = ProPlan(
        name: "Toroid Pro", base: "com.heyitsmejosh.conway.pro", firstVersion: "1.1.0", firstBuild: "202612182000",
        symbol: "square.grid.3x3.fill",
        points: [("Six more rules, from HighLife to Day and Night", "dice"),
                 ("Colours for your board, rainbow included", "paintpalette")],
        alwaysFree: "Conway's Life, drawing, every pattern, random boards and speed stay free.",
        privacy: URL(string: "https://toroid.jaybulb.com/privacy.html")!)
}

/// What colour living cells are.
enum CellColour: String, CaseIterable, Identifiable {
    case blue = "Blue", green = "Green", orange = "Orange", pink = "Pink", rainbow = "Rainbow"
    var id: String { rawValue }

    func at(_ x: Int, _ y: Int, in life: Life) -> Color {
        switch self {
        case .blue: return .accentColor
        case .green: return .green
        case .orange: return .orange
        case .pink: return .pink
        case .rainbow: return Color(hue: Double(x + y) / Double(life.cols + life.rows), saturation: 0.75, brightness: 0.9)
        }
    }
}

/// The rule and the colour. The first of each is free, the rest are Toroid Pro.
struct OptionsView: View {
    @AppStorage("rule") private var rule = Rule.life
    @AppStorage("colour") private var colour = CellColour.blue
    @ObservedObject private var pro = ProStore.shared
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            Form {
                if ProStore.canSell { Section { ProRow() } footer: { ProFooter() } }
                Section("Rule") {
                    ForEach(Rule.allCases) { r in
                        row(r.name, detail: r.about, on: shown(rule, free: .life) == r, free: r == .life) { rule = r }
                    }
                }
                Section("Colour") {
                    ForEach(CellColour.allCases) { c in
                        row(c.rawValue, detail: nil, on: shown(colour, free: .blue) == c, free: c == .blue) { colour = c }
                    }
                }
            }
            .formStyle(.grouped)
            .navigationTitle("Options")
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button("Done") { dismiss() } } }
        }
        .proPlans($pro.showingPlans)   // here, not on the board: this is already a sheet
        #if os(macOS)
        .frame(width: 420, height: 560)
        #endif
    }

    private func shown<T>(_ picked: T, free: T) -> T { pro.isPro ? picked : free }

    private func row(_ title: String, detail: String?, on: Bool, free: Bool, pick: @escaping () -> Void) -> some View {
        Button {
            Task {
                if !free { guard await pro.allows() else { return } }
                pick()
            }
        } label: {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).foregroundStyle(Color.primary)
                    if let detail { Text(detail).font(.footnote).foregroundStyle(.secondary) }
                }
                Spacer()
                if on { Image(systemName: "checkmark").foregroundStyle(.tint) } else if !free && !pro.isPro { Image(systemName: "lock").foregroundStyle(.secondary) }
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(on ? .isSelected : [])
    }
}
