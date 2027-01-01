package com.alejandro.mtobackoffice.ui.dashboard.chart;

import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartLegend.Shape;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartMath.Arc;
import com.alejandro.mtobackoffice.ui.dashboard.chart.Series.Slice;
import com.alejandro.mtobackoffice.ui.support.Brand;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Svg;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import org.springframework.web.util.HtmlUtils;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Un anillo con el total dentro y, al lado, cada parte con su cifra y su porcentaje; su nombre puede ser un enlace a lo suyo. */
public class DonutChart extends Div {

    private static final String RING = "cx=\"60\" cy=\"60\" r=\"46\" fill=\"none\" stroke-width=\"17\"";

    /**
     * @param label   que cuenta
     * @param center  lo que se lee dentro
     * @param caption debajo, lo que es
     */
    public DonutChart(String label, String center, String caption, List<Slice> slices) {
        this(label, center, caption, slices, slice -> new Span(slice.series().label()));
    }

    /** @param name como se ensena el nombre de cada parte */
    public DonutChart(String label, String center, String caption, List<Slice> slices, Function<Slice, Component> name) {
        addClassName("mto-ov-donut");
        long total = ChartMath.total(slices);
        add(new Svg(svg(label, center, caption, slices, total)));
        UnorderedList list = new UnorderedList();
        list.addClassName("mto-ov-donut-list");
        list.getElement().setAttribute("aria-label", label);
        for (Slice slice : slices) {
            Span value = new Span(String.valueOf(slice.value()));
            value.addClassName("mto-ov-strong");
            list.add(new ListItem(ChartLegend.swatch(slice.series().color(), Shape.SQUARE), name.apply(slice), value,
                    new Span(ChartMath.share(slice.value(), total))));
        }
        add(list);
    }

    private static String svg(String label, String center, String caption, List<Slice> slices, long total) {
        StringBuilder svg = new StringBuilder("<svg viewBox=\"0 0 120 120\" role=\"img\" aria-label=\"").append(esc(label + ": " + center + " " + caption))
                .append("\"><circle ").append(RING).append(" stroke=\"#edf2ef\"/>");
        for (Arc arc : ChartMath.arcs(slices)) {
            Series series = arc.slice().series();
            // La circunferencia mide 360 (pathLength): un trozo es un trazo de sus grados, desde los suyos.
            svg.append(String.format(Locale.ROOT, "<circle data-slice=\"%s\" %s stroke=\"%s\" pathLength=\"360\" stroke-dasharray=\"%.2f %.2f\" "
                            + "stroke-dashoffset=\"%.2f\" transform=\"rotate(-90 60 60)\"><title>%s: %d (%s)</title></circle>",
                    esc(series.label()), RING, series.color(), arc.sweep(), 360 - arc.sweep(), -arc.start(), esc(series.label()), arc.slice().value(),
                    ChartMath.share(arc.slice().value(), total)));
        }
        text(svg, 63, 20, "700", "#0a5531", center);
        text(svg, 76, 8.5, "400", "#5f6f67", caption);
        return svg.append("</svg>").toString();
    }

    private static void text(StringBuilder svg, int y, double size, String weight, String color, String content) {
        svg.append("<text x=\"60\" y=\"").append(y).append("\" text-anchor=\"middle\" style=\"font-family:").append(Brand.FONT_FAMILY).append("\" font-size=\"")
                .append(size).append("\" font-weight=\"").append(weight).append("\" fill=\"").append(color).append("\">").append(esc(content)).append("</text>");
    }

    private static String esc(String text) {
        return HtmlUtils.htmlEscape(text, "UTF-8");
    }
}
