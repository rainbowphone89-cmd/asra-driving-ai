import Combine
import CoreLocation
import OSLog

@MainActor
final class DeviceLocationController: NSObject, ObservableObject {
    @Published private(set) var status = "현재 위치: 확인 전"
    @Published private(set) var canonicalLocation: CanonicalLocation?

    private let manager = CLLocationManager()
    private let logger = Logger(subsystem: "com.rainbowphone89.asra", category: "Location")

    override init() {
        super.init()
        manager.delegate = self
        manager.desiredAccuracy = kCLLocationAccuracyBest
    }

    func requestCurrentLocation() {
        switch manager.authorizationStatus {
        case .notDetermined:
            status = "위치 권한 요청 중"
            manager.requestWhenInUseAuthorization()
        case .authorizedAlways, .authorizedWhenInUse:
            status = "GPS FIX 요청 중"
            logger.info("Requesting one device-local location fix")
            manager.requestLocation()
        case .denied, .restricted:
            status = "설정에서 위치 권한을 허용해 주세요."
        @unknown default:
            status = "위치 권한 상태를 확인할 수 없습니다."
        }
    }
}

extension DeviceLocationController: CLLocationManagerDelegate {
    nonisolated func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) {
        Task { @MainActor in
            if manager.authorizationStatus == .authorizedWhenInUse ||
                manager.authorizationStatus == .authorizedAlways {
                requestCurrentLocation()
            }
        }
    }

    nonisolated func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        guard let value = locations.last else { return }
        Task { @MainActor in
            canonicalLocation = CanonicalLocation(
                longitude: value.coordinate.longitude,
                latitude: value.coordinate.latitude,
                horizontalAccuracyMeters: value.horizontalAccuracy >= 0 ? value.horizontalAccuracy : nil,
                source: "ios.corelocation",
                resolvedAt: value.timestamp
            )
            status = "DEVICE-LOCAL GPS 준비됨"
            logger.info("Device-local location fix received")
        }
    }

    nonisolated func locationManager(_ manager: CLLocationManager, didFailWithError error: Error) {
        Task { @MainActor in
            status = "현재 위치를 가져오지 못했습니다."
            logger.error("Location request failed")
        }
    }
}
