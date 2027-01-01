package com.alejandro.mtobackoffice.ui.dashboard.chart;

import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.alejandro.mtobackoffice.ui.dashboard.chart.CurveLayout.Figure;
import com.alejandro.mtobackoffice.ui.support.Brand;
import com.alejandro.mtobackoffice.ui.support.Formats;
import com.vaadin.flow.component.Svg;
import com.vaadin.flow.component.html.Div;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.alejandro.mtobackoffice.ui.dashboard.chart.CurveLayout.number;

/**
 * El avance acumulado: lo real, hasta el dia que hay, y lo previsto, a trazos, con su cifra de ese dia escrita. Sin nada
 * previsto, solo lo real. En una pantalla estrecha se desplaza.
 */
public class CurveChart extends Div {

    private static final List<Double> LINES = List.of(0.0, 0.25, 0.5, 0.75, 1.0);

    /** Lo que llevaba y lo que deberia llevar un dia, de 0 a 1; nulo lo que no se sabe. */
    public record Point(LocalDate day, BigDecimal actual, BigDecimal planned) {
    }

    private final Series actual;
    private final Series planned;

    /**
     * @param points del primer dia al ultimo; al menos uno
     * @param asOf   hasta que dia hay real
     */
    public CurveChart(String label, List<Point> points, LocalDate asOf, Series actual, Series planned) {
        this.actual = actual;
        this.planned = planned;
        addClassName("mto-ov-scroll");
        add(new Svg(svg(label, points, new CurveLayout(points, asOf))));
    }

    private String svg(String label, List<Point> points, CurveLayout layout) {
        StringBuilder svg = new StringBuilder("<svg class=\"mto-ov-curve\" viewBox=\"0 0 %d %d\" role=\"img\" style=\"font-family:%s\" aria-label=\"%s\">".formatted(
                CurveLayout.WIDTH, CurveLayout.HEIGHT, Brand.FONT_FAMILY,
                esc(label + ". " + points.stream().map(this::describe).collect(Collectors.joining("; ")))));
        LINES.forEach(ratio -> svg.append(gridline(ratio, layout.y(ratio))));
        layout.months().forEach(month -> svg.append(text(month.x(), CurveLayout.HEIGHT - 8, "middle", "font-size=\"8.5\" fill=\"#5f6f67\"", month.label())));
        layout.today().ifPresent(today -> svg.append(line(today.x(), today.x(), CurveLayout.TOP, layout.base(), "stroke=\"#0a5531\" stroke-dasharray=\"2 3\"")));
        svg.append("<path d=\"%s\" fill=\"%s\" opacity=\"0.1\"/>".formatted(layout.area(), actual.color()));
        svg.append(curve("planned", layout.path(Point::planned), planned, "stroke-width=\"2\" stroke-dasharray=\"5 4\""));
        svg.append(curve("actual", layout.path(Point::actual), actual, "stroke-width=\"2.6\" stroke-linejoin=\"round\""));
        layout.today().ifPresent(today -> svg.append(figure(today.x(), today.actual(), actual)).append(figure(today.x(), today.planned(), planned)));
        layout.strips().forEach(strip -> svg.append("<rect data-day=\"%s\" x=\"%s\" y=\"%d\" width=\"%s\" height=\"%s\" fill=\"transparent\"><title>%s</title></rect>"
                .formatted(strip.point().day(), number(strip.x()), CurveLayout.TOP, number(strip.width()), number(layout.base() - CurveLayout.TOP),
                        esc(describe(strip.point())))));
        return svg.append("</svg>").toString();
    }

    private static String gridline(double ratio, double y) {
        return line(CurveLayout.LEFT, CurveLayout.WIDTH - CurveLayout.RIGHT, y, y, "stroke=\"" + (ratio == 0 ? "#c3cfc7" : "#edf2ef") + "\"")
                + text(CurveLayout.LEFT - 6, y + 3, "end", "font-size=\"9\" fill=\"#5f6f67\"", DashboardTexts.percent(BigDecimal.valueOf(ratio)));
    }

    private static String line(double fromX, double toX, double fromY, double toY, String style) {
        return "<line x1=\"%s\" x2=\"%s\" y1=\"%s\" y2=\"%s\" %s/>".formatted(number(fromX), number(toX), number(fromY), number(toY), style);
    }

    private static String curve(String name, String path, Series series, String style) {
        return "<path data-curve=\"%s\" d=\"%s\" fill=\"none\" stroke=\"%s\" %s/>".formatted(name, path, series.color(), style);
    }

    private static String figure(double x, Figure figure, Series series) {
        return figure == null ? "" : "<circle cx=\"%s\" cy=\"%s\" r=\"4.5\" fill=\"%s\" stroke=\"#fff\" stroke-width=\"2\"/>".formatted(number(x), number(figure.y()), series.color())
                + text(figure.labelX(), figure.labelY(), figure.anchor(), "font-size=\"11\" font-weight=\"700\" fill=\"#263238\"",
                series.label() + " " + DashboardTexts.percent(figure.ratio()));
    }

    private static String text(double x, double y, String anchor, String style, String content) {
        return "<text x=\"%s\" y=\"%s\" text-anchor=\"%s\" %s>%s</text>".formatted(number(x), number(y), anchor, style, esc(content));
    }

    /** «30/12/2026 · Real 39 % · Previsto 47 %», con lo que se sepa. */
    private String describe(Point point) {
        return Stream.of(Formats.date(point.day()), told(actual, point.actual()), told(planned, point.planned())).filter(part -> !part.isEmpty())
                .collect(Collectors.joining(" · "));
    }

    private static String told(Series series, BigDecimal ratio) {
        return ratio == null ? "" : series.label() + " " + DashboardTexts.percent(ratio);
    }

    private static String esc(String text) {
        return HtmlUtils.htmlEscape(text, "UTF-8");
    }
}
