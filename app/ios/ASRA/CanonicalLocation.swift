import Foundation

struct CanonicalLocation: Equatable {
    let x: Double
    let y: Double
    let coordinateSystem: String
    let axisOrder: String
    let unit: String
    let horizontalAccuracyMeters: Double?
    let source: String
    let resolvedAt: Date

    init(
        longitude: Double,
        latitude: Double,
        horizontalAccuracyMeters: Double?,
        source: String,
        resolvedAt: Date
    ) {
        x = longitude
        y = latitude
        coordinateSystem = "WGS84"
        axisOrder = "longitude,latitude"
        unit = "degree"
        self.horizontalAccuracyMeters = horizontalAccuracyMeters
        self.source = source
        self.resolvedAt = resolvedAt
    }
}
