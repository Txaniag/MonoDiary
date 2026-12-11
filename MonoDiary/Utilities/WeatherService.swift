import Foundation
import CoreLocation

struct WeatherSnapshot: Equatable {
    let symbol: String
    let text: String
    let temperature: Double
}

enum WeatherService {
    static func fetch(for location: CLLocation) async -> WeatherSnapshot? {
        let lat = location.coordinate.latitude
        let lon = location.coordinate.longitude
        let url = URL(string: "https://api.open-meteo.com/v1/forecast?latitude=\(lat)&longitude=\(lon)&current=temperature_2m,weather_code&timezone=auto")!

        guard let (data, _) = try? await URLSession.shared.data(from: url) else { return nil }
        guard let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              let current = json["current"] as? [String: Any] else { return nil }

        let temperature = (current["temperature_2m"] as? NSNumber)?.doubleValue ?? .nan
        let code = (current["weather_code"] as? NSNumber)?.intValue ?? -1
        let description = describe(code: code)

        return WeatherSnapshot(symbol: description.symbol, text: description.text, temperature: temperature)
    }

    private static func describe(code: Int) -> (symbol: String, text: String) {
        switch code {
        case 0: return ("sun.max", "晴")
        case 1, 2: return ("cloud.sun", "多云")
        case 3: return ("cloud", "阴")
        case 45, 48: return ("cloud.fog", "雾")
        case 51, 53, 55, 56, 57: return ("cloud.drizzle", "毛毛雨")
        case 61, 63, 65, 66, 67, 80, 81, 82: return ("cloud.rain", "雨")
        case 71, 73, 75, 77, 85, 86: return ("cloud.snow", "雪")
        case 95, 96, 99: return ("cloud.bolt.rain", "雷雨")
        default: return ("cloud", "未知")
        }
    }
}
