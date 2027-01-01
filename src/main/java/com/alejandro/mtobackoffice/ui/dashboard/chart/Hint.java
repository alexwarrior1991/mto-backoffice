package com.alejandro.mtobackoffice.ui.dashboard.chart;

import com.vaadin.flow.component.html.Paragraph;

/** Lo que se dice en una tarjeta en letra pequena: lo que la explica, o que no hay nada que dibujar. */
public class Hint extends Paragraph {

    public Hint(String text) {
        super(text);
        addClassName("mto-ov-hint");
    }
}
