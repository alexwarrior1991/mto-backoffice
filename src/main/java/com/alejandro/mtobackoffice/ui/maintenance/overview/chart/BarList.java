package com.alejandro.mtobackoffice.ui.maintenance.overview.chart;

import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.Series.Slice;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.HtmlContainer;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;

import java.util.List;

/**
 * Barras horizontales, de uno o varios trozos: todas a la misma escala, la de la mas larga. Una fila con a donde ir es un
 * boton.
 */
public class BarList extends UnorderedList {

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

    /** A donde lleva una fila, y como se dice: «Ver las vias de». */
    public record Pick(String description, Runnable action) {
    }

    public BarList(String label, String labelWidth, List<Row> rows) {
        addClassName("mto-ov-bars");
        getElement().setAttribute("aria-label", label);
        getStyle().set("--mto-ov-label", labelWidth);
        long longest = rows.stream().mapToLong(row -> ChartMath.total(row.slices())).max().orElse(0);
        rows.forEach(row -> add(new ListItem(bar(row, longest))));
    }

    private static HtmlContainer bar(Row row, long longest) {
        HtmlContainer bar = row.pick() == null ? new Div() : button(row);
        bar.addClassName("mto-ov-bar");
        Span label = new Span(row.label());
        label.addClassName("mto-ov-bar-label");
        label.setTitle(row.label());
        Span track = new Span();
        track.addClassName("mto-ov-bar-track");
        row.slices().stream().filter(slice -> slice.value() > 0).forEach(slice -> track.add(piece(row, slice, longest)));
        Span value = new Span(row.value());
        value.addClassName("mto-ov-bar-value");
        ((HasComponents) bar).add(label, track, value);
        return bar;
    }

    private static NativeButton button(Row row) {
        NativeButton button = new NativeButton();
        button.getElement().setAttribute("type", "button");
        button.setAriaLabel(row.pick().description() + " " + row.label() + ": " + row.value());
        button.addClickListener(click -> row.pick().action().run());
        return button;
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
