package com.alejandro.mtobackoffice.ui.dashboard.chart;

import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartMath.Axis;
import com.alejandro.mtobackoffice.ui.dashboard.chart.Series.Slice;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

import java.util.List;
import java.util.stream.Collectors;

/** Columnas agrupadas, una por parte y mes, con su eje; en una pantalla estrecha se desplazan. */
public class ColumnChart extends Div {

    /** Lo que mide de ancho una columna, en px, y lo que ocupa cada cifra escrita encima: unos metros tienen cinco. */
    private static final int COLUMN_WIDTH = 18;
    private static final int DIGIT_WIDTH = 7;
    private static final double PIXELS_PER_REM = 16;

    public record Group(String label, List<Slice> slices) {
    }

    public ColumnChart(String label, List<Group> groups) {
        addClassName("mto-ov-scroll");
        Axis axis = ChartMath.axis(groups.stream().flatMap(group -> group.slices().stream()).mapToLong(Slice::value));
        Div chart = new Div(axis(axis), plot(axis, groups), names(groups));
        chart.addClassName("mto-ov-columns");
        size(chart, axis, groups);
        chart.getElement().setAttribute("role", "img");
        chart.getElement().setAttribute("aria-label", label + ". " + groups.stream().map(ColumnChart::describe).collect(Collectors.joining("; ")));
        add(chart);
    }

    private static void size(Div chart, Axis axis, List<Group> groups) {
        int digits = String.valueOf(axis.top()).length();
        int columnWidth = Math.max(COLUMN_WIDTH, digits * DIGIT_WIDTH);
        int groupWidth = groups.isEmpty() ? 0 : groups.getFirst().slices().size() * (columnWidth + 2) + 2;
        chart.getStyle().set("--mto-ov-min", groups.size() * groupWidth / PIXELS_PER_REM + "rem").set("--mto-ov-axis", digits + "ch")
                .set("--mto-ov-column", columnWidth + "px");
    }

    private static Div axis(Axis axis) {
        Div scale = new Div();
        scale.addClassName("mto-ov-axis");
        for (Long tick : axis.ticks()) {
            Span value = new Span(String.valueOf(tick));
            value.getStyle().set("bottom", ChartMath.percent(tick, axis.top()));
            scale.add(value);
        }
        return scale;
    }

    private static Div plot(Axis axis, List<Group> groups) {
        Div plot = new Div();
        plot.addClassName("mto-ov-plot");
        axis.ticks().stream().skip(1).forEach(tick -> {
            Div line = new Div();
            line.addClassName("mto-ov-gridline");
            line.getStyle().set("bottom", ChartMath.percent(tick, axis.top()));
            plot.add(line);
        });
        for (Group group : groups) {
            Div column = new Div();
            column.addClassName("mto-ov-column");
            group.slices().forEach(slice -> column.add(bar(group, slice, axis)));
            plot.add(column);
        }
        return plot;
    }

    private static Div bar(Group group, Slice slice, Axis axis) {
        Div bar = new Div();
        bar.addClassName("mto-ov-column-bar");
        bar.setTitle(group.label() + " · " + slice.series().label() + ": " + slice.value());
        bar.setHeight(ChartMath.percent(slice.value(), axis.top()));
        bar.getStyle().set("background", slice.series().color());
        if (slice.value() > 0) {
            bar.add(new Span(String.valueOf(slice.value())));
        }
        return bar;
    }

    private static Div names(List<Group> groups) {
        Div names = new Div();
        names.addClassName("mto-ov-months");
        groups.forEach(group -> names.add(new Span(group.label())));
        return names;
    }

    private static String describe(Group group) {
        return group.label() + ": " + group.slices().stream().map(slice -> slice.value() + " " + slice.series().label().toLowerCase())
                .collect(Collectors.joining(", "));
    }
}
