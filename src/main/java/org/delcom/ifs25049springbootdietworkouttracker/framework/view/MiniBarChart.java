package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ReportBucket;

import java.util.List;

/** Grafik batang sederhana berbasis CSS: kalori masuk (biru) dan kalori terbakar (merah muda). */
class MiniBarChart extends Div {

    MiniBarChart(List<ReportBucket> buckets, boolean showBurned) {
        addClassName("dw-chart");
        int max = 1;
        StringBuilder summary = new StringBuilder("Grafik kalori masuk");
        if (showBurned) {
            summary.append(" dan terbakar");
        }
        summary.append(": ");
        for (ReportBucket bucket : buckets) {
            max = Math.max(max, Math.max(bucket.caloriesIn(), bucket.caloriesBurned()));
        }
        for (ReportBucket bucket : buckets) {
            Div barIn = bar("dw-bar dw-bar--in", bucket.caloriesIn(), max);
            Div bars = new Div(barIn);
            bars.addClassName("dw-bars");
            if (showBurned) {
                bars.add(bar("dw-bar dw-bar--out", bucket.caloriesBurned(), max));
            }
            Span label = new Span(bucket.label());
            label.addClassName("dw-bar-label");
            Div column = new Div(bars, label);
            column.addClassName("dw-bar-col");
            add(column);
            summary.append(bucket.label()).append(' ').append(bucket.caloriesIn());
            if (showBurned) {
                summary.append('/').append(bucket.caloriesBurned());
            }
            summary.append("; ");
        }
        getElement().setAttribute("role", "img");
        getElement().setAttribute("aria-label", summary.toString());
    }

    private static Div bar(String classes, int value, int max) {
        Div bar = new Div();
        bar.addClassNames(classes.split(" "));
        int percent = value <= 0 ? 0 : Math.max(4, (int) Math.round(value * 100.0 / max));
        bar.getStyle().set("height", percent + "%");
        bar.getElement().setAttribute("title", value + " kkal");
        return bar;
    }
}
