import OSLog
import SwiftUI

struct DrivingShellView: View {
    @StateObject private var location = DeviceLocationController()
    private let logger = Logger(subsystem: "com.rainbowphone89.asra", category: "Lifecycle")

    var body: some View {
        ZStack(alignment: .bottom) {
            Color(red: 0.03, green: 0.04, blue: 0.06)
                .ignoresSafeArea()

            VStack(spacing: 8) {
                Text("NAVIGATION CANVAS")
                    .font(.headline)
                Text("SDK 연결 대기")
                    .font(.subheadline)
            }
            .foregroundStyle(Color.secondary)
            .frame(maxWidth: .infinity, maxHeight: .infinity)

            VStack(alignment: .leading, spacing: 8) {
                Text("ASRA")
                    .font(.title2.bold())
                Text("FOUNDATION · 지도 SDK 미연결")
                    .font(.caption)
                    .foregroundStyle(Color(red: 0.33, green: 0.84, blue: 0.75))
                Text(location.status)
                    .font(.subheadline)
                if let value = location.canonicalLocation {
                    Text(String(format: "WGS84 · 경도 %.6f · 위도 %.6f", value.x, value.y))
                        .font(.caption.monospacedDigit())
                    Text(accuracyText(value.horizontalAccuracyMeters))
                        .font(.caption2)
                        .foregroundStyle(.secondary)
                }
                Button("현재 위치 확인") {
                    location.requestCurrentLocation()
                }
                .buttonStyle(.borderedProminent)
                .tint(Color(red: 0.13, green: 0.48, blue: 0.43))
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(20)
            .background(.ultraThinMaterial)
        }
        .preferredColorScheme(.dark)
        .onAppear { logger.info("Driving shell appeared") }
    }

    private func accuracyText(_ accuracy: Double?) -> String {
        guard let accuracy else { return "정확도 미상 · 기기 내부 처리" }
        return String(format: "정확도 ±%.0f m · 기기 내부 처리", accuracy)
    }
}
