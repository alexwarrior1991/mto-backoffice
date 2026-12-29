package com.alejandro.mtobackoffice.ui.maintenance.overview;

import java.math.BigDecimal;

/** Los postes de una via que se dibujan con detalle: del {@code from} al {@code to}, que ya queda fuera. */
record Stretch(int from, int to) {

    /** Los que se dibujan de una vez: a tamano real, poco mas de una pantalla. */
    static final int POLES = 12;
    /** Lo que se avanza de uno a otro: los dos comparten un par de postes, para no perderse. */
    static final int STEP = POLES - 2;

    /** El que queda alrededor de una posicion, sin salirse de la via. */
    static Stretch around(double position, int poles) {
        int from = Math.max(0, Math.min(poles - POLES, (int) Math.round(position) - POLES / 2));
        return new Stretch(from, Math.min(poles, from + POLES));
    }

    int middle() {
        return (from + to) / 2;
    }

    /** Si una posicion cae dentro, con lo que hay antes de su primer poste y despues del ultimo. */
    boolean contains(BigDecimal position) {
        return position != null && contains(position.doubleValue());
    }

    boolean contains(double position) {
        return position > from - 1 && position < to;
    }

    /** Que parte del dibujo queda a la izquierda de una posicion, de 0 a 1. */
    double fractionOf(double position) {
        return (position - from + 0.5) / (to - from);
    }
}
