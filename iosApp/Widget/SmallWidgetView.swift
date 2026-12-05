import SwiftUI
import WidgetKit

/// Status, the next switch and a countdown; the Android "mini".
struct SmallWidgetView: View {
    let model: StatusModel
    let l10n: L10n

    var body: some View {
        let texts = StatusTexts(model, l10n: l10n)

        VStack(alignment: .leading, spacing: 3) {
            HStack(alignment: .top) {
                PowerBadge(power: model.power, configured: model.configured, diameter: 32)

                Spacer(minLength: 0)

                WidgetRefreshButton(label: l10n.text("refresh"), diameter: 28)
            }

            Spacer(minLength: 0)

            Text(texts.statusText)
                .font(.headline)
                .lineLimit(1)
                .minimumScaleFactor(0.7)
                .widgetAccentable()

            if let fact = texts.factText {
                Text(fact)
                    .font(.caption2)
                    .foregroundStyle(factStyle)
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
            }

            next(texts)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var factStyle: Color {
        model.fact?.mismatch == true ? PowerPalette.factMismatch : .secondary
    }

    @ViewBuilder
    private func next(_ texts: StatusTexts) -> some View {
        if let next = model.nextSwitch, let line = texts.nextChangeLine {
            Text(line)
                .font(.caption)
                .foregroundStyle(.secondary)
                .lineLimit(1)
                .minimumScaleFactor(0.7)

            CountdownText(label: "", from: model.date, until: next.date)
                .font(.title3)
                .lineLimit(1)
        } else if let idle = texts.idleText {
            Text(idle)
                .font(.caption)
                .foregroundStyle(.secondary)
                .lineLimit(3)
                .minimumScaleFactor(0.8)
        }
    }
}

#Preview("On", as: .systemSmall) {
    StatusWidget()
} timeline: {
    StatusEntry(.previewOn)
}

#Preview("Off, channel disagrees", as: .systemSmall) {
    StatusWidget()
} timeline: {
    StatusEntry(.previewOffMismatch)
}

#Preview("Set up", as: .systemSmall) {
    StatusWidget()
} timeline: {
    StatusEntry(.previewUnconfigured)
}
