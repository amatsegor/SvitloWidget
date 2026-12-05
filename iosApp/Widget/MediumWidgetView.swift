import SwiftUI
import WidgetKit

/// Header, countdown and the timeline bars; day lines and the emergency note as far as they fit.
struct MediumWidgetView: View {
    let model: StatusModel
    let l10n: L10n
    let style: TimelineStyle

    var body: some View {
        ViewThatFits(in: .vertical) {
            column(dayLines: true, banner: true)
            column(dayLines: false, banner: true)
            column(dayLines: false, banner: false)
        }
    }

    private var factStyle: Color {
        model.fact?.mismatch == true ? PowerPalette.factMismatch : .secondary
    }

    private func column(dayLines: Bool, banner: Bool) -> some View {
        let texts = StatusTexts(model, l10n: l10n)

        return VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 10) {
                PowerBadge(power: model.power, configured: model.configured, diameter: 36)

                VStack(alignment: .leading, spacing: 0) {
                    HStack(alignment: .firstTextBaseline, spacing: 6) {
                        Text(texts.statusText)
                            .font(.headline)
                            .lineLimit(1)
                            .layoutPriority(1)
                            .widgetAccentable()

                        if let fact = texts.factText {
                            Text(fact)
                                .font(.caption)
                                .foregroundStyle(factStyle)
                                .lineLimit(1)
                                .minimumScaleFactor(0.7)
                        }
                    }

                    StatusHeader(model: model, l10n: l10n, font: .caption)
                }

                Spacer(minLength: 0)

                WidgetRefreshButton(label: l10n.text("refresh"), diameter: 30)
            }

            CountdownPill(model: model, l10n: l10n, compact: true, fillsWidth: true)
                .widgetAccentable()

            if model.configured {
                TimelineBars(
                    days: model.timeline,
                    nowMinute: model.nowMinute,
                    l10n: l10n,
                    style: style.with(barHeight: 12, showHourScale: false)
                )
            }

            if banner, let emergency = texts.emergencyBanner {
                Text(emergency)
                    .font(.caption)
                    .foregroundStyle(PowerPalette.factMismatch)
                    .lineLimit(2)
            }

            if dayLines {
                DayLinesView(model: model, l10n: l10n, limit: 1)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

#Preview("On", as: .systemMedium) {
    StatusWidget()
} timeline: {
    StatusEntry(.previewOn)
}

#Preview("Off, emergency", as: .systemMedium) {
    StatusWidget()
} timeline: {
    StatusEntry(.previewEmergency)
}

#Preview("Set up", as: .systemMedium) {
    StatusWidget()
} timeline: {
    StatusEntry(.previewUnconfigured)
}
