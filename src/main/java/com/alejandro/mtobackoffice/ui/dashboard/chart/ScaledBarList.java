package com.alejandro.mtobackoffice.ui.dashboard.chart;

import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartMath.Piece;
import com.alejandro.mtobackoffice.ui.dashboard.chart.Series.Share;
import com.vaadin.flow.component.html.Span;

import java.math.BigDecimal;
import java.util.List;

/** Barras horizontales de 0 a 100 %, sobre su fondo, que es lo que falta, y con la marca de lo que se esperaba. */
public class ScaledBarList extends BarRows {

    /**
     * Una fila.
     *
     * @param value  lo que se lee a la derecha
     * @param shares sus trozos, uno detras de otro, en tanto por uno
     * @param mark   la fraccion que se marca; nula si ninguna
     * @param detail lo que se lee al pasar por encima de la barra, que se dice entera porque lo que falta tambien cuenta
     * @param pick   a donde lleva; nulo si a ningun sitio
     */
    public record Row(String label, String value, List<Share> shares, BigDecimal mark, String detail, Pick pick) {
    }

    public ScaledBarList(String label, String labelWidth, List<Row> rows) {
        super(label, labelWidth);
        rows.forEach(row -> addRow(row.label(), row.value(), bar(row), row.pick()));
    }

    /** Lo que ocupa la cifra, si es mas que un porcentaje. */
    public ScaledBarList withValueWidth(String width) {
        setValueWidth(width);
        return this;
    }

    private static Span bar(Row row) {
        Span scale = new Span();
        scale.addClassName("mto-ov-scale");
        scale.setTitle(row.detail());
        ChartMath.pieces(row.shares()).forEach(piece -> scale.add(piece(piece)));
        if (row.mark() != null) {
            scale.add(mark(ChartMath.within(row.mark().doubleValue())));
        }
        return scale;
    }

    private static Span piece(Piece piece) {
        Span part = new Span();
        part.addClassName("mto-ov-scale-piece");
        part.getElement().setAttribute("data-piece", piece.series().label());
        part.getStyle().set("left", ChartMath.percent(piece.start(), 1)).set("width", ChartMath.percent(piece.length(), 1))
                .set("background", piece.series().color());
        return part;
    }

    private static Span mark(double ratio) {
        Span tick = new Span();
        tick.addClassName("mto-ov-scale-tick");
        tick.getElement().setAttribute("data-mark", String.valueOf(Math.round(100 * ratio)));
        tick.getStyle().set("left", ChartMath.percent(ratio, 1));
        return tick;
    }
}
