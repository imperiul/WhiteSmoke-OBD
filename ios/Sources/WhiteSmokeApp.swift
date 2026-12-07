import SwiftUI

// Začasni zaslon za iOS korak 1 (preizkus gradnje in namestitve).
// V koraku 3 ga zamenja prava aplikacija (Compose Multiplatform).
@main
struct WhiteSmokeApp: App {
    var body: some Scene {
        WindowGroup { ContentView() }
    }
}

struct ContentView: View {
    private let petrol = Color(red: 0x0B / 255.0, green: 0x55 / 255.0, blue: 0x63 / 255.0)

    var body: some View {
        VStack(spacing: 16) {
            Text("WhiteSmoke OBD")
                .font(.largeTitle.bold())
                .foregroundColor(petrol)
            Text("iPhone test build – step 1")
                .font(.headline)
            Text("If you can see this screen, building without a Mac and installing with a free Apple ID works.")
                .font(.body)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 32)
        }
    }
}
