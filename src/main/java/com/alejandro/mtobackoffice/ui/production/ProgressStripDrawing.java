package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.CellState;
import com.alejandro.mtobackoffice.client.dto.production.TrackProgressDto;
import org.springframework.web.util.HtmlUtils;

import java.util.List;

/**
 * La tira de avance de una via, en SVG y en Java puro, como {@code SchematicDrawing}: una columna por
 * elemento, en el orden fisico que da el servicio, y una fila por actividad. Cada celda dice su estado con
 * su color (hecho, en un borrador, pendiente) y con su {@code <title>}; una actividad que no aplica al
 * elemento no tiene celda. Aqui no se ordena ni se calcula nada.
 *
 * <p><b>Todo texto se escapa</b>: {@code Svg} vuelca la cadena en {@code innerHTML} tal cual.</p>
 */
public final class ProgressStripDrawing {

    static final int CELL = 18;
    static final int GAP = 2;
    static final int LABEL_WIDTH = 230;
    static final int HEADER_HEIGHT = 16;
    static final String DONE = "#2f9e44";
    static final String DRAFT = "#fab005";
    static final String PENDING = "#dee2e6";

    private ProgressStripDrawing() {
    }

    public static String svg(String label, List<TrackProgressDto.Element> elements, List<TrackProgressDto.Activity> activities) {
        int width = LABEL_WIDTH + elements.size() * (CELL + GAP);
        int height = HEADER_HEIGHT + activities.size() * (CELL + GAP);
        StringBuilder svg = new StringBuilder(256 + elements.size() * activities.size() * 120);
        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" aria-label=\"").append(esc(label)).append("\" width=\"").append(width)
                .append("\" height=\"").append(height).append("\" viewBox=\"0 0 ").append(width).append(' ').append(height).append("\">");
        for (int row = 0; row < activities.size(); row++) {
            svg.append("<text x=\"").append(LABEL_WIDTH - 8).append("\" y=\"").append(rowY(row) + CELL - 5)
                    .append("\" text-anchor=\"end\" font-size=\"12\" fill=\"currentColor\">").append(esc(activities.get(row).name())).append("</text>");
        }
        for (int column = 0; column < elements.size(); column++) {
            TrackProgressDto.Element element = elements.get(column);
            svg.append("<g opacity=\"").append(element.isEnabled() ? "1" : "0.45").append("\">");
            if (column % 10 == 0 && element.kp() != null) {
                svg.append("<text x=\"").append(columnX(column)).append("\" y=\"").append(HEADER_HEIGHT - 5)
                        .append("\" font-size=\"10\" fill=\"currentColor\">").append(esc(ProductionFormats.number(element.kp()))).append("</text>");
            }
            for (int row = 0; row < activities.size(); row++) {
                TrackProgressDto.Activity activity = activities.get(row);
                TrackProgressDto.Cell cell = element.cells().get(activity.code());
                if (cell == null) {
                    continue;
                }
                svg.append("<rect x=\"").append(columnX(column)).append("\" y=\"").append(rowY(row)).append("\" width=\"").append(CELL)
                        .append("\" height=\"").append(CELL).append("\" rx=\"2\" fill=\"").append(color(cell.state())).append("\"><title>")
                        .append(esc(title(element, activity, cell))).append("</title></rect>");
            }
            svg.append("</g>");
        }
        return svg.append("</svg>").toString();
    }

    /** Lo que dice una celda: el elemento, la actividad, su estado y, si lo hay, el parte en el que esta. */
    static String title(TrackProgressDto.Element element, TrackProgressDto.Activity activity, TrackProgressDto.Cell cell) {
        return ProductionFormats.join(element.code(), activity.name(), cell.state() == null ? null : cell.state().label(),
                cell.reportCode() == null ? null : cell.reportCode() + " (" + ProductionFormats.date(cell.reportDate()) + ")",
                cell.markingId() == null ? null : "marcado a mano",
                element.isEnabled() ? null : "retirado en el origen");
    }

    static String color(CellState state) {
        if (state == CellState.DONE) {
            return DONE;
        }
        return state == CellState.DRAFT ? DRAFT : PENDING;
    }

    private static int columnX(int column) {
        return LABEL_WIDTH + column * (CELL + GAP);
    }

    private static int rowY(int row) {
        return HEADER_HEIGHT + row * (CELL + GAP);
    }

    private static String esc(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value);
    }
}
