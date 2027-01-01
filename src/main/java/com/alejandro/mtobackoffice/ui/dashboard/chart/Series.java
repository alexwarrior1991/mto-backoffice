package com.alejandro.mtobackoffice.ui.dashboard.chart;

import java.math.BigDecimal;

/** Una parte de una grafica: como se llama y de que color va. El color nunca va solo. */
public record Series(String label, String color) {

    public Slice of(long value) {
        return new Slice(this, value);
    }

    public Share of(BigDecimal ratio) {
        return new Share(this, ratio);
    }

    /** Lo que vale una parte, en lo que se cuente. */
    public record Slice(Series series, long value) {
    }

    /** Lo que es de su todo, de 0 a 1. */
    public record Share(Series series, BigDecimal ratio) {
    }
}
