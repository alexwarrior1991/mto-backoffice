package com.alejandro.mtobackoffice.ui.maintenance.overview.chart;

import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;

import java.util.List;

/** La leyenda: siempre la muestra y su nombre. */
public class ChartLegend extends UnorderedList {

    /** La forma de una muestra: la de una barra, la de una marca o la de una marca hueca, la de lo resuelto. */
    public enum Shape {
        SQUARE, DOT, RING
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
        swatch.addClassName("mto-ov-swatch");
        swatch.getElement().setAttribute("aria-hidden", "true");
        if (shape != Shape.SQUARE) {
            swatch.getElement().setAttribute("data-round", "true");
        }
        swatch.getStyle().set("background", shape == Shape.RING ? "#fff" : color);
        if (shape == Shape.RING) {
            swatch.getStyle().set("border", "2px solid " + color);
        }
        return swatch;
    }
}
