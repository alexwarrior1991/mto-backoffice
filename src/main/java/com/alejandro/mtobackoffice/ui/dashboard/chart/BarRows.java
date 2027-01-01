package com.alejandro.mtobackoffice.ui.dashboard.chart;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.HtmlContainer;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;

/** Lo comun de las barras horizontales: su nombre, la barra y su cifra. Una fila con a donde ir es un boton. */
abstract class BarRows extends UnorderedList {

    BarRows(String label, String labelWidth) {
        addClassName("mto-ov-bars");
        getElement().setAttribute("aria-label", label);
        getStyle().set("--mto-ov-label", labelWidth);
    }

    final void setValueWidth(String width) {
        getStyle().set("--mto-ov-value", width);
    }

    final void addRow(String label, String value, Component bar, Pick pick) {
        HtmlContainer row = pick == null ? new Div() : button(label, value, pick);
        row.addClassName("mto-ov-bar");
        Span name = new Span(label);
        name.addClassName("mto-ov-bar-label");
        name.setTitle(label);
        Span figure = new Span(value);
        figure.addClassName("mto-ov-bar-value");
        ((HasComponents) row).add(name, bar, figure);
        add(new ListItem(row));
    }

    private static NativeButton button(String label, String value, Pick pick) {
        NativeButton button = new NativeButton();
        button.getElement().setAttribute("type", "button");
        button.setAriaLabel(pick.description() + " " + label + ": " + value);
        button.addClickListener(click -> pick.action().run());
        return button;
    }
}
