package com.alejandro.mtobackoffice.ui.dashboard.chart;

import com.alejandro.mtobackoffice.ui.dashboard.chart.Series.Slice;
import com.vaadin.flow.component.html.Span;

import java.util.List;

/** Barras horizontales, de uno o varios trozos: todas a la misma escala, la de la mas larga. */
public class BarList extends BarRows {

    /**
     * Una fila.
     *
     * @param value lo que se lee a la derecha
     * @param pick  a donde lleva; nulo si a ningun sitio
     */
    public record Row(String label, String value, List<Slice> slices, Pick pick) {

        public Row(String label, String value, List<Slice> slices) {
            this(label, value, slices, null);
        }
    }

    public BarList(String label, String labelWidth, List<Row> rows) {
        super(label, labelWidth);
        long longest = rows.stream().mapToLong(row -> ChartMath.total(row.slices())).max().orElse(0);
        rows.forEach(row -> addRow(row.label(), row.value(), bar(row, longest), row.pick()));
    }

    /** Lo que ocupa la cifra, si es mas que un numero. */
    public BarList withValueWidth(String width) {
        setValueWidth(width);
        return this;
    }

    private static Span bar(Row row, long longest) {
        Span track = new Span();
        track.addClassName("mto-ov-bar-track");
        row.slices().stream().filter(slice -> slice.value() > 0).forEach(slice -> track.add(piece(row, slice, longest)));
        return track;
    }

    private static Span piece(Row row, Slice slice, long longest) {
        Span piece = new Span();
        piece.addClassName("mto-ov-bar-piece");
        piece.setTitle(row.label() + " · " + slice.series().label() + ": " + slice.value());
        piece.getStyle().set("background", slice.series().color());
        piece.setWidth(ChartMath.percent(slice.value(), longest));
        return piece;
    }
}
