import SwiftUI
import Charts

struct YearRecapView: View {
    let entries: [DiaryEntry]
    let settings: AppSettings
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.dismiss) private var dismiss

    @State private var selectedYear: Int = Calendar.current.component(.year, from: Date())

    private var resolvedColorScheme: ColorScheme {
        settings.appearance.resolved(for: systemScheme)
    }
    private var colors: ThemeColors { settings.colors(for: resolvedColorScheme) }

    private var availableYears: [Int] {
        let years = Set(entries.map { Calendar.current.component(.year, from: $0.date) })
        return years.sorted(by: >)
    }

    private var yearEntries: [DiaryEntry] {
        entries.filter { Calendar.current.component(.year, from: $0.date) == selectedYear }
    }

    private var monthlyCounts: [(month: Int, count: Int)] {
        let calendar = Calendar.current
        let counts = Dictionary(grouping: yearEntries) { calendar.component(.month, from: $0.date) }
        return (1...12).map { ($0, counts[$0]?.count ?? 0) }
    }

    private var moodDistribution: [(mood: Mood, count: Int)] {
        let counts = Dictionary(grouping: yearEntries, by: { $0.mood })
        return Mood.allCases.map { ($0, counts[$0]?.count ?? 0) }
            .sorted { $0.count > $1.count }
    }

    private var totalWords: Int {
        yearEntries.reduce(0) { $0 + $1.trimmedContent.count }
    }

    private var topTags: [(tag: String, count: Int)] {
        let counts = Dictionary(grouping: yearEntries.flatMap(\.tags), by: { $0 })
        return counts.map { ($0.key, $0.value.count) }
            .sorted { $0.1 > $1.1 }
            .prefix(10)
            .map { $0 }
    }

    private var topPlaces: [(place: String, count: Int)] {
        let counts = Dictionary(grouping: yearEntries.filter { !$0.location.isEmpty }, by: { $0.location })
        return counts.map { ($0.key, $0.value.count) }
            .sorted { $0.1 > $1.1 }
            .prefix(5)
            .map { $0 }
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 28) {
                    header
                    statsGrid
                    monthlyChart
                    moodChart
                    if !topTags.isEmpty {
                        tagSection
                    }
                    if !topPlaces.isEmpty {
                        placeSection
                    }
                }
                .padding(20)
            }
            .background(colors.background.ignoresSafeArea())
            .navigationTitle("")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("完成") { dismiss() }
                        .foregroundStyle(colors.secondaryText)
                }
            }
        }
    }

    private var header: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack(spacing: 12) {
                Text("\(selectedYear) 年度回顾")
                    .font(.system(size: 32, weight: .semibold, design: .serif))
                    .foregroundStyle(colors.text)
                Spacer()
                if availableYears.count > 1 {
                    Menu {
                        ForEach(availableYears, id: \.self) { year in
                            Button("\(year) 年") { selectedYear = year }
                        }
                    } label: {
                        HStack(spacing: 4) {
                            Text("\(selectedYear)")
                                .font(.system(.subheadline, design: .serif, weight: .medium))
                            Image(systemName: "chevron.down")
                                .font(.system(size: 10, weight: .semibold))
                        }
                        .foregroundStyle(colors.secondaryText)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 6)
                        .background(colors.surfaceSecondary, in: Capsule())
                    }
                }
            }
            Text("这一年你写下了 \(yearEntries.count) 篇日记")
                .font(.system(.subheadline, design: .serif))
                .foregroundStyle(colors.secondaryText)
        }
        .padding(.top, 12)
    }

    private var statsGrid: some View {
        LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
            StatCard(title: "总篇数", value: "\(yearEntries.count)", colors: colors)
            StatCard(title: "总字数", value: numberString(totalWords), colors: colors)
            StatCard(title: "写作天数", value: "\(uniqueDays)", colors: colors)
            StatCard(title: "最长连续", value: "\(longestStreak) 天", colors: colors)
        }
    }

    private var uniqueDays: Int {
        Set(yearEntries.map { Calendar.current.startOfDay(for: $0.date) }).count
    }

    private var longestStreak: Int {
        let days = Set(yearEntries.map { Calendar.current.startOfDay(for: $0.date) }).sorted()
        var longest = 0, current = 0
        var previous: Date?
        for day in days {
            if let previous, Calendar.current.dateInterval(of: .day, for: previous)?.end == day {
                current += 1
            } else {
                current = 1
            }
            longest = max(longest, current)
            previous = day
        }
        return longest
    }

    private func numberString(_ value: Int) -> String {
        value >= 10000 ? String(format: "%.1f 万", Double(value) / 10000) : "\(value)"
    }

    private var monthlyChart: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionTitle("每月篇数")
            Chart(monthlyCounts, id: \.month) { item in
                BarMark(
                    x: .value("月", item.month),
                    y: .value("篇", item.count)
                )
                .foregroundStyle(colors.accent)
                .cornerRadius(4)
            }
            .chartXAxis {
                AxisMarks(values: [1, 3, 6, 9, 12]) { value in
                    AxisValueLabel {
                        if let month = value.as(Int.self) {
                            Text("\(month)月")
                                .font(.system(.caption2, design: .serif))
                                .foregroundStyle(colors.secondaryText)
                        }
                    }
                    AxisGridLine().foregroundStyle(colors.separator.opacity(0.4))
                }
            }
            .chartYAxis {
                AxisMarks { value in
                    AxisValueLabel {
                        if let count = value.as(Int.self) {
                            Text("\(count)")
                                .font(.system(.caption2, design: .serif))
                                .foregroundStyle(colors.tertiaryText)
                        }
                    }
                    AxisGridLine().foregroundStyle(colors.separator.opacity(0.4))
                }
            }
            .frame(height: 180)
        }
        .padding(16)
        .background(colors.surface, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(colors.separator, lineWidth: 1)
        )
    }

    private var moodChart: some View {
        VStack(alignment: .leading, spacing: 14) {
            sectionTitle("心情分布")
            ForEach(moodDistribution.filter { $0.count > 0 }, id: \.mood) { item in
                HStack(spacing: 12) {
                    Image(systemName: item.mood.symbol)
                        .font(.system(size: 14))
                        .foregroundStyle(colors.accent)
                        .frame(width: 20)
                    Text(item.mood.rawValue)
                        .font(.system(.subheadline, design: .serif, weight: .medium))
                        .foregroundStyle(colors.text)
                        .frame(width: 50, alignment: .leading)
                    GeometryReader { geometry in
                        let ratio = yearEntries.isEmpty ? 0 : Double(item.count) / Double(yearEntries.count)
                        RoundedRectangle(cornerRadius: 4, style: .continuous)
                            .fill(colors.accent.opacity(0.7))
                            .frame(width: geometry.size.width * ratio)
                    }
                    .frame(height: 10)
                    Text("\(item.count)")
                        .font(.system(.caption, design: .serif))
                        .foregroundStyle(colors.secondaryText)
                        .frame(width: 30, alignment: .trailing)
                }
            }
        }
        .padding(16)
        .background(colors.surface, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(colors.separator, lineWidth: 1)
        )
    }

    private var tagSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionTitle("高频标签")
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(topTags, id: \.tag) { item in
                        Text("#\(item.tag) \(item.count)")
                            .font(.system(.subheadline, design: .serif, weight: .medium))
                            .foregroundStyle(colors.accent)
                            .padding(.horizontal, 12)
                            .padding(.vertical, 6)
                            .background(colors.accent.opacity(0.1), in: Capsule())
                    }
                }
            }
        }
    }

    private var placeSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionTitle("常去地点")
            VStack(spacing: 8) {
                ForEach(topPlaces, id: \.place) { item in
                    HStack {
                        Image(systemName: "location.fill")
                            .font(.system(size: 11, weight: .semibold))
                            .foregroundStyle(colors.accent)
                        Text(item.place)
                            .font(.system(.subheadline, design: .serif, weight: .medium))
                            .foregroundStyle(colors.text)
                            .lineLimit(1)
                        Spacer()
                        Text("\(item.count) 次")
                            .font(.system(.caption, design: .serif))
                            .foregroundStyle(colors.secondaryText)
                    }
                }
            }
        }
    }

    private func sectionTitle(_ text: String) -> some View {
        Text(text)
            .font(.system(.footnote, design: .serif, weight: .semibold))
            .foregroundStyle(colors.secondaryText)
            .textCase(.uppercase)
            .tracking(1)
    }
}

private struct StatCard: View {
    let title: String
    let value: String
    let colors: ThemeColors

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title)
                .font(.system(.caption, design: .serif))
                .foregroundStyle(colors.secondaryText)
            Text(value)
                .font(.system(size: 28, weight: .semibold, design: .serif))
                .foregroundStyle(colors.text)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(colors.surface, in: RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .stroke(colors.separator, lineWidth: 1)
        )
    }
}
