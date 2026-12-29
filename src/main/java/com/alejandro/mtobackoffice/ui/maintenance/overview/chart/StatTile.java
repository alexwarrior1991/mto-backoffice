package com.alejandro.mtobackoffice.ui.maintenance.overview.chart;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

import java.math.BigDecimal;

/** Una cifra suelta: su nombre, su valor con su unidad y lo que la explica. */
public class StatTile extends Div {

    private final Span value = new Span();

    public StatTile(String label, String text, Component... note) {
        addClassNames("mto-ov-card", "mto-ov-tile");
        getElement().setAttribute("role", "group");
        getElement().setAttribute("aria-label", label);
        Span name = new Span(label);
        name.addClassName("mto-ov-tile-label");
        value.addClassName("mto-ov-tile-value");
        value.setText(text);
        Span explanation = new Span(note);
        explanation.addClassName("mto-ov-tile-note");
        add(name, value, explanation);
    }

    public StatTile withUnit(String unit) {
        Span small = new Span(" " + unit);
        small.addClassName("mto-ov-unit");
        value.add(small);
        return this;
    }

    /** Una barra debajo, con la parte que lleva; sin de que, vacia. */
    public StatTile withMeter(BigDecimal ratio) {
        Div filled = new Div();
        filled.setWidth(ChartMath.percent(ratio == null ? 0 : ratio.doubleValue(), 1));
        Div meter = new Div(filled);
        meter.addClassName("mto-ov-meter");
        meter.getElement().setAttribute("aria-hidden", "true");
        add(meter);
        return this;
    }

    /** Para lo que no deberia haber: la cifra se ve si hay alguno. */
    public StatTile alertingIf(boolean alert) {
        if (alert) {
            value.getElement().setAttribute("data-alert", "true");
        }
        return this;
    }
}
