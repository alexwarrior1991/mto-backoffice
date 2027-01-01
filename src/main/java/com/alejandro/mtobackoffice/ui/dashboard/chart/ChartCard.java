package com.alejandro.mtobackoffice.ui.dashboard.chart;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Section;

/** Una tarjeta con su titulo: una region con nombre. */
public class ChartCard extends Section {

    /** Lo que ocupa una tarjeta en la rejilla de doce columnas; en una pantalla estrecha, todas. */
    public enum Width {
        WIDE("mto-ov-wide"), NARROW("mto-ov-narrow"), HALF("mto-ov-half"), THIRD("mto-ov-third"), FULL(null);

        private final String className;

        Width(String className) {
            this.className = className;
        }
    }

    private final Div heading = new Div();
    private final Paragraph hint = new Paragraph();

    public ChartCard(String title, String hintText, Width width) {
        addClassName("mto-ov-card");
        if (width.className != null) {
            addClassName(width.className);
        }
        getElement().setAttribute("aria-label", title);
        H3 name = new H3(title);
        name.addClassName("mto-ov-title");
        hint.addClassName("mto-ov-hint");
        setHint(hintText);
        heading.addClassName("mto-ov-heading");
        heading.add(new Div(name, hint));
        add(heading);
    }

    public final void setHint(String text) {
        hint.setText(text == null ? "" : text);
        hint.setVisible(text != null);
    }

    /** Lo que la explica, si es mas que un texto: con un enlace. */
    public ChartCard withHint(Component... content) {
        hint.removeAll();
        hint.add(content);
        hint.setVisible(true);
        return this;
    }

    /** Lo que se puede hacer con ella, a la derecha de su titulo. */
    public ChartCard withActions(Component... actions) {
        heading.add(actions);
        return this;
    }

    public ChartCard with(Component... content) {
        add(content);
        return this;
    }
}
