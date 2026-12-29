package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.ui.master.SchematicOverlay.Look;
import com.alejandro.mtobackoffice.ui.master.SchematicOverlay.Pin;

/**
 * Las marcas de un {@link SchematicOverlay} como SVG: los avisos, el punto de estado de un equipo y el cerco de lo elegido.
 * Los mismos numeros que {@code SchematicPin.jsx} y {@code SchematicSvg.jsx} de mto-frontend.
 */
final class SchematicMarks {

    /** El radio de un aviso, y lo que se separa su centro del borde de lo suyo. */
    static final double PIN_RADIUS = 7.5;
    static final int PIN_REACH = 10;
    /** Lo que se ve de lo que no casa. */
    static final String FADED = "0.3";

    private static final String BRAND_DARK = "#0a5531";

    private SchematicMarks() {
    }

    /**
     * Los atributos del grupo de algo con aspecto propio: su clave, para pulsarlo, y su opacidad si se atenua.
     *
     * @param opacity la que lleva de suyo, o nula
     */
    static String groupAttributes(Look look, String opacity) {
        StringBuilder attributes = new StringBuilder();
        if (look != null) {
            attributes.append(' ').append(SchematicOverlay.PICK_ATTRIBUTE).append("=\"").append(SchematicDrawing.esc(look.key()))
                    .append("\" style=\"cursor:pointer\"");
        }
        String shown = look != null && look.faded() ? FADED : opacity;
        if (shown != null) {
            attributes.append(" opacity=\"").append(shown).append('"');
        }
        return attributes.toString();
    }

    /** Un aviso: un boton, que llega tambien con el teclado. */
    static void pin(StringBuilder out, Pin pin, double x, double y) {
        if (pin == null) {
            return;
        }
        String label = SchematicDrawing.esc(pin.label());
        out.append("<g data-kind=\"pin\" data-open=\"").append(pin.open()).append("\" ").append(SchematicOverlay.PICK_ATTRIBUTE).append("=\"")
                .append(SchematicDrawing.esc(pin.key())).append("\" role=\"button\" tabindex=\"0\" aria-label=\"").append(label)
                .append("\" style=\"cursor:pointer\"");
        if (pin.faded()) {
            out.append(" opacity=\"").append(FADED).append('"');
        }
        out.append("><title>").append(label).append("</title>");
        out.append("<circle cx=\"").append(SchematicDrawing.fmt(x)).append("\" cy=\"").append(SchematicDrawing.fmt(y)).append("\" r=\"").append(PIN_RADIUS)
                .append("\" fill=\"").append(pin.open() ? pin.color() : "#fff").append("\" stroke=\"").append(pin.open() ? "#fff" : pin.color())
                .append("\" stroke-width=\"").append(pin.open() ? "1.5" : "2").append("\"/>");
        out.append("<text class=\"pin-text\" x=\"").append(SchematicDrawing.fmt(x)).append("\" y=\"").append(SchematicDrawing.fmt(y + 3.4))
                .append("\" font-size=\"9.5\" text-anchor=\"middle\" style=\"stroke:none;fill:").append(pin.open() ? pin.ink() : "#263238").append("\">")
                .append(SchematicDrawing.esc(pin.text())).append("</text></g>");
    }

    /** Como va un seccionador o un aislador: un punto de su color, porque ellos ya tienen el suyo. */
    static void stateDot(StringBuilder out, Look look, double x, double y) {
        if (look != null) {
            out.append("<circle data-kind=\"state\" data-state-color=\"").append(look.color()).append("\" cx=\"").append(SchematicDrawing.fmt(x))
                    .append("\" cy=\"").append(SchematicDrawing.fmt(y)).append("\" r=\"4.5\" fill=\"").append(look.color())
                    .append("\" stroke=\"#fff\" stroke-width=\"1\"/>");
        }
    }

    /** El cerco de lo que se esta mirando. */
    static void selection(StringBuilder out, Look look, double x, double y, double half) {
        if (look != null && look.selected()) {
            out.append("<rect data-kind=\"selection\" x=\"").append(SchematicDrawing.fmt(x - half)).append("\" y=\"").append(SchematicDrawing.fmt(y - half))
                    .append("\" width=\"").append(SchematicDrawing.fmt(2 * half)).append("\" height=\"").append(SchematicDrawing.fmt(2 * half))
                    .append("\" rx=\"3\" fill=\"none\" stroke=\"").append(BRAND_DARK).append("\" stroke-width=\"2\"/>");
        }
    }

    /** Donde cae un puesto entre los postes dibujados: el de uno, o entre dos. */
    static double xOf(double[] xs, double index) {
        double at = Math.max(0, Math.min(xs.length - 1, index));
        int from = (int) Math.floor(at);
        double next = from + 1 < xs.length ? xs[from + 1] : xs[from];
        return xs[from] + (at - from) * (next - xs[from]);
    }
}
