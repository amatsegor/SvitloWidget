import SwiftUI

/// A bar per day, with the day names on the left and an hour scale below.
struct TimelineBars: View {
    let days: [StatusModel.TimelineDay]
    let nowMinute: Int
    let l10n: L10n
    var style: TimelineStyle = .standard

    var body: some View {
        Grid(alignment: .leading, horizontalSpacing: 10, verticalSpacing: 6) {
            ForEach(days, id: \.day) { day in
                GridRow {
                    Text(dayName(day.day))
                        .font(.footnote.weight(.semibold))
                        .lineLimit(1)

                    TimelineBar(
                        off: day.off,
                        nowMinute: day.day == .today ? nowMinute : nil,
                        style: style
                    )
                }
            }

            if style.showHourScale {
                GridRow {
                    Color.clear.frame(width: 0, height: 0)

                    HStack {
                        ForEach(Self.scaleHours, id: \.self) { hour in
                            Text(String(format: "%02d", hour))

                            if hour != Self.scaleHours.last { Spacer(minLength: 0) }
                        }
                    }
                    .font(.caption2)
                    .foregroundStyle(.secondary)
                }
            }
        }
    }

    private static let scaleHours = [0, 6, 12, 18, 24]

    private func dayName(_ day: StatusModel.Day) -> String {
        l10n.text(day == .today ? "today" : "tomorrow")
    }
}

#Preview("Light") {
    TimelineBars(
        days: StatusModel.previewOn.timeline,
        nowMinute: 14 * 60 + 26,
        l10n: .previewEnglish
    )
    .padding()
}

#Preview("Dark, no scale") {
    TimelineBars(
        days: StatusModel.previewOn.timeline,
        nowMinute: 14 * 60 + 26,
        l10n: .previewUkrainian,
        style: TimelineStyle.standard.with(barHeight: 12, showHourScale: false)
    )
    .padding()
    .preferredColorScheme(.dark)
}
