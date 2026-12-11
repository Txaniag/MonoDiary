import Foundation
import SwiftData

@Model
final class DiaryEntry {
    var id: UUID = UUID()
    var title: String = ""
    var content: String = ""
    var moodRaw: String = Mood.calm.rawValue
    var date: Date = Date()
    var createdAt: Date = Date()
    var updatedAt: Date = Date()
    var location: String = ""
    var tagsRaw: String = ""
    var weatherSymbol: String = ""
    var weatherText: String = ""
    var temperature: Double = Double.nan
    var isPinned: Bool = false
    @Relationship(deleteRule: .cascade, inverse: \DiaryPhoto.entry)
    var photos: [DiaryPhoto]? = []

    init(title: String = "", content: String = "", moodRaw: String = Mood.calm.rawValue, date: Date = Date(), location: String = "", tags: [String] = []) {
        self.id = UUID()
        self.title = title
        self.content = content
        self.moodRaw = moodRaw
        self.date = date
        self.createdAt = Date()
        self.updatedAt = Date()
        self.location = location
        self.tagsRaw = Self.encodeTags(tags)
        self.photos = []
    }

    var mood: Mood {
        get { Mood(rawValue: moodRaw) ?? .calm }
        set { moodRaw = newValue.rawValue }
    }

    var tags: [String] {
        get { Self.decodeTags(tagsRaw) }
        set { tagsRaw = Self.encodeTags(newValue) }
    }

    var hasWeather: Bool {
        !weatherText.isEmpty
    }

    var temperatureText: String? {
        guard !temperature.isNaN else { return nil }
        return "\(Int(temperature.rounded()))°"
    }

    static func decodeTags(_ raw: String) -> [String] {
        raw
            .split(separator: ",")
            .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
            .filter { !$0.isEmpty }
    }

    static func encodeTags(_ tags: [String]) -> String {
        tags
            .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
            .filter { !$0.isEmpty }
            .joined(separator: ",")
    }

    var trimmedTitle: String {
        title.trimmingCharacters(in: .whitespacesAndNewlines)
    }

    var displayTitle: String {
        trimmedTitle.isEmpty ? "无题" : trimmedTitle
    }

    var trimmedContent: String {
        content.trimmingCharacters(in: .whitespacesAndNewlines)
    }
}
