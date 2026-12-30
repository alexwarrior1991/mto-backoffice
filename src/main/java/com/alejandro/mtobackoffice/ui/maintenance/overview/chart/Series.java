package com.alejandro.mtobackoffice.ui.maintenance.overview.chart;

/** Una parte de una grafica: como se llama y de que color va. El color nunca va solo. */
public record Series(String label, String color) {

    public Slice of(long value) {
        return new Slice(this, value);
    }

    /** Lo que vale una parte. */
    public record Slice(Series series, long value) {
    }
}
