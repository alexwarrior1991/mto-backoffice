package com.alejandro.mtobackoffice.ui.dashboard.chart;

import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;

import java.util.List;

/** La leyenda: siempre la muestra y su nombre. */
public class ChartLegend extends UnorderedList {

    /**
     * La forma de una muestra: la de una barra, la de una marca, la de una marca hueca (lo resuelto), la de una curva, continua o a
     * trazos, y la de la marca de una barra.
     */
    public enum Shape {
        SQUARE, DOT, RING, LINE, DASHED, TICK
    }

    public ChartLegend() {
        addClassName("mto-ov-legend");
        getElement().setAttribute("aria-label", "Leyenda");
    }

    public ChartLegend(List<Series> series) {
        this();
        series.forEach(one -> add(one, Shape.SQUARE));
    }

    public final ChartLegend add(Series series, Shape shape) {
        add(new ListItem(swatch(series.color(), shape), new Span(series.label())));
        return this;
    }

    static Span swatch(String color, Shape shape) {
        Span swatch = new Span();
        swatch.getElement().setAttribute("aria-hidden", "true");
        switch (shape) {
            case SQUARE -> filled(swatch, color);
            case DOT -> filled(swatch, color).getElement().setAttribute("data-round", "true");
            case RING -> {
                filled(swatch, "#fff").getElement().setAttribute("data-round", "true");
                swatch.getStyle().set("border", "2px solid " + color);
            }
            case LINE -> line(swatch, color);
            case DASHED -> line(swatch, color).getElement().setAttribute("data-dashed", "true");
            case TICK -> {
                swatch.addClassName("mto-ov-swatch-tick");
                swatch.getStyle().set("background", color);
            }
        }
        return swatch;
    }

    private static Span filled(Span swatch, String color) {
        swatch.addClassName("mto-ov-swatch");
        swatch.getStyle().set("background", color);
        return swatch;
    }

    private static Span line(Span swatch, String color) {
        swatch.addClassName("mto-ov-swatch-line");
        swatch.getStyle().set("color", color);
        return swatch;
    }
}
