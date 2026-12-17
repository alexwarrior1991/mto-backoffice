package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.CantileverArm;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.DisconnectorMark;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.InsulatorMark;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.ProfileNode;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.SwitchMark;
import com.alejandro.mtobackoffice.ui.support.Brand;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * El esquema de una via como SVG, como el layout pero esquematico: una linea recta (la via, a nivel de
 * carril) y, sobre ella, un poste por perfil, en el orden en que el servicio los manda, que es el orden
 * fisico de la via.
 *
 * <p>Los postes van a la misma distancia ({@link #STEP}) salvo donde sus rotulos piden mas sitio. Como en
 * el layout, ningun texto pisa a otro:</p>
 * <ul>
 *   <li>encima de cada poste, su bloque en filas alineadas ({@link #POLE_ROWS}): codigo, KP (km+m), tipo de
 *   poste, estado y seccionamientos, cada dato en su fila;</li>
 *   <li>entre dos postes, en azul, el vano hasta el siguiente;</li>
 *   <li>el hueco entre dos postes crece hasta que caben sus bloques, los rotulos de las mensulas y de los
 *   seccionadores que se miran y, debajo de la via, los de los aisladores de ese vano
 *   ({@link #gapBetween});</li>
 *   <li>los rotulos de los aisladores van en una fila bajo la via, en el orden de sus marcas, cada uno lo
 *   mas cerca de la suya sin pisar al de al lado ({@link #spreadLabels}), con una linea que lo une a su
 *   marca.</li>
 * </ul>
 * <p>La letra es monoespaciada (JetBrains Mono), asi que el ancho de un texto se sabe por sus caracteres
 * ({@link #textWidth}). Las mensulas salen hacia el lado que da el signo de {@code railPoleDistance}
 * (negativo, a la izquierda) y los seccionadores, como rombos con su nombre, al otro, apilados hacia
 * arriba si cuelga mas de uno. El detalle completo de cada elemento va en su {@code <title>}, que el
 * navegador enseña al pasar por encima. Es el reparto de {@code schematicLayout.js} de mto-frontend, con
 * las mismas cuentas.</p>
 *
 * <p>Java puro, sin Vaadin, para poder probarlo solo. <b>Todo texto que viene del servicio pasa por
 * {@link HtmlUtils#htmlEscape}</b>: {@code Svg} vuelca la cadena en {@code innerHTML} tal cual. Aqui no se
 * ordena, suma ni interpreta nada del servicio: si el dibujo necesita otro dato, se añade a la proyeccion
 * en mto-configuration.</p>
 */
public final class SchematicDrawing {

    /** La distancia minima entre dos postes, en px: la de siempre, si sus rotulos caben. */
    public static final int STEP = 140;
    /** El margen minimo a cada lado del primer y del ultimo poste. */
    public static final int MARGIN = 90;
    public static final int MIN_WIDTH = 480;
    /** El blanco minimo entre dos textos. */
    public static final int GAP = 12;
    /** El ancho de un caracter de la letra del dibujo, en ems: la de JetBrains Mono, monoespaciada. */
    public static final double CHAR_EM = 0.6;
    public static final int ARM_LENGTH = 38;
    /** La mitad del macizo de un poste, a ras de via. */
    public static final int BASE_HALF = 10;

    /** La altura del nombre de la via, arriba a la izquierda. */
    public static final int TITLE_Y = 16;
    /** La primera linea del bloque de cada poste, y lo que baja cada una. */
    public static final int BLOCK_Y = 38;
    public static final int BLOCK_LINE = 13;
    /** La altura del extremo superior de cada poste: por debajo de su bloque. */
    public static final int POLE_TOP = 104;
    /** Lo que mide un poste, de su cabeza a la via, si no lleva mas de tres seccionadores. */
    public static final int MAST = 150;
    /** La altura de la linea de la via en un dibujo sin mas de tres seccionadores en un poste. */
    public static final int LINE_Y = POLE_TOP + MAST;
    /** Lo que queda el primer seccionador de un poste sobre la via; los demas del mismo poste van encima, uno por paso. */
    public static final int DISCONNECTOR_RISE = 60;
    public static final int DISCONNECTOR_Y = LINE_Y - DISCONNECTOR_RISE;
    public static final int DISCONNECTOR_STEP = 32;
    /** El vano, en azul, sobre la via y a mitad de camino entre dos postes. */
    public static final int SPAN_RISE = 14;
    /** Donde empieza la fila de los rotulos de los aisladores, bajo la via, y lo que baja cada linea suya. */
    public static final int LABEL_DROP = 40;
    public static final int LABEL_LINE = 13;
    /** Lo que cuelga el hilo de contacto bajo el sustentador, y la flecha del sustentador en mitad del vano. */
    static final int WIRE_DROP = 14;
    static final int WIRE_SAG = 5;
    /** Por donde pasa la catenaria en un poste: a esta altura. */
    static final int WIRE_Y = POLE_TOP + 18;

    /** Una fila del bloque de cada poste: su dato, con su tamaño de letra y su estilo. */
    public record PoleRow(String key, int font, Function<ProfileNode, String> text) {
    }

    /** Las filas del bloque de cada poste, en su orden: cada dato en la suya, alineada con la de los demas postes. */
    public static final List<PoleRow> POLE_ROWS = List.of(
            new PoleRow("code", 12, ProfileNode::code),
            new PoleRow("kp", 11, profile -> kpLabel(profile.kp())),
            new PoleRow("poleType", 10, ProfileNode::poleType),
            new PoleRow("status", 10, ProfileNode::profileStatus),
            new PoleRow("sectionings", 10, profile -> String.join(", ", profile.sectionings())));

    /** Lo que un lado de un poste saca: hasta donde llega desde su eje y entre que alturas. */
    public record Side(double reach, double top, double bottom) {
    }

    /** Los dos lados de un poste; {@code null} el que no lleva nada. */
    public record Sides(Side left, Side right) {

        Side of(boolean leftSide) {
            return leftSide ? left : right;
        }
    }

    /** Una linea del rotulo de un aislador: su nombre, en rojo, o un dato suyo. */
    public record LabelLine(String text, boolean name) {
    }

    /** En que vano cae un aislador: entre el poste {@code index} y el siguiente, a esa fraccion; o antes del primero, o despues del ultimo. */
    public record Slot(int index, double fraction, boolean before, boolean after) {

        static Slot between(int index, double fraction) {
            return new Slot(index, fraction, false, false);
        }

        static final Slot BEFORE = new Slot(-1, 0, true, false);
        static final Slot AFTER = new Slot(-1, 0, false, true);
    }

    /** Un aislador colocado: su marca en {@code x} y su rotulo, con sus lineas, centrado en {@code labelX}. */
    public record PlacedInsulator(InsulatorMark mark, double x, double labelX, List<LabelLine> lines) {
    }

    /** El reparto entero del dibujo: la x de cada poste, la altura de la via, el ancho y el alto, y cada aislador. */
    public record Layout(double[] xs, double lineY, int width, int height, double labelTop, List<PlacedInsulator> insulators) {
    }

    private static final String UTF_8 = StandardCharsets.UTF_8.name();
    private static final String HALO = "stroke:#fff;stroke-width:3px;paint-order:stroke;stroke-linejoin:round";

    private SchematicDrawing() {
    }

    /** Lo que ocupa un texto de esa letra, en px: la letra es monoespaciada. */
    public static double textWidth(String text, int font) {
        return text == null ? 0 : text.codePointCount(0, text.length()) * font * CHAR_EM;
    }

    /**
     * El KP de un poste como en el layout, «153+948.6» (km, y los metros con hasta tres decimales); sin KP,
     * «?»; lo que no es un numero, tal cual. El mismo de {@code formatKp} de mto-frontend.
     */
    public static String kpLabel(String kp) {
        if (kp == null || kp.isBlank()) {
            return "?";
        }
        BigDecimal metres = number(kp);
        if (metres == null) {
            return kp.trim();
        }
        BigDecimal absolute = metres.abs();
        BigDecimal kilometres = absolute.divide(BigDecimal.valueOf(1000), 0, RoundingMode.DOWN);
        BigDecimal rest = absolute.subtract(kilometres.multiply(BigDecimal.valueOf(1000))).setScale(3, RoundingMode.HALF_UP)
                .stripTrailingZeros();
        String[] parts = rest.toPlainString().split("\\.");
        String whole = "0".repeat(Math.max(0, 3 - parts[0].length())) + parts[0];
        return (metres.signum() < 0 ? "-" : "") + kilometres.toPlainString() + "+" + whole + (parts.length > 1 ? "." + parts[1] : "");
    }

    /** El vano hasta el poste siguiente, «(52.5)», o {@code null} si no se sabe. */
    public static String spanLabel(ProfileNode profile) {
        BigDecimal value = number(profile.span());
        return value == null ? null : "(" + value.stripTrailingZeros().toPlainString() + ")";
    }

    /** {@code -1} si el poste esta a la izquierda de la via ({@code railPoleDistance} negativo); {@code 1} si no. */
    public static int armDirection(ProfileNode profile) {
        BigDecimal distance = number(profile.railPoleDistance());
        return distance != null && distance.signum() < 0 ? -1 : 1;
    }

    /** La altura del rombo del seccionador que ocupa esa posicion en su poste: el primero abajo, los demas encima. */
    public static double disconnectorY(int index) {
        return disconnectorY(index, LINE_Y);
    }

    /** Lo mismo, con la via a esa altura. */
    public static double disconnectorY(int index, double lineY) {
        return lineY - DISCONNECTOR_RISE - (double) index * DISCONNECTOR_STEP;
    }

    /** La altura de la via: la de siempre, o mas baja si un poste lleva tantos seccionadores o mensulas que no caben. */
    public static double lineYOf(List<ProfileNode> profiles) {
        int disconnectors = Math.max(1, profiles.stream().mapToInt(profile -> profile.disconnectors().size()).max().orElse(0));
        int arms = Math.max(1, profiles.stream().mapToInt(profile -> profile.cantilevers().size()).max().orElse(0));
        return POLE_TOP + Math.max(MAST, Math.max(DISCONNECTOR_RISE + 13 + DISCONNECTOR_STEP * (disconnectors - 1), 54 + 16 * (arms - 1)));
    }

    /**
     * Lo que un poste saca a cada lado, por debajo de su bloque: las mensulas con sus tipos hacia el lado de
     * {@code railPoleDistance}, y los seccionadores con sus rotulos hacia el otro.
     */
    public static Sides sidesOf(ProfileNode profile, double lineY) {
        List<CantileverArm> cantilevers = profile.cantilevers();
        Side arms = null;
        if (!cantilevers.isEmpty()) {
            double label = cantilevers.stream().mapToDouble(arm -> arm.type() == null ? 0 : textWidth(arm.type(), 10) + 4).max().orElse(0);
            arms = new Side(ARM_LENGTH + 3 + label, POLE_TOP + 6, POLE_TOP + 8 + 16.0 * (cantilevers.size() - 1) + 16);
        }
        List<DisconnectorMark> disconnectors = profile.disconnectors();
        Side side = null;
        if (!disconnectors.isEmpty()) {
            double label = disconnectors.stream()
                    .mapToDouble(disconnector -> Math.max(textWidth(disconnector.name(), 10), textWidth(disconnectorDetail(disconnector), 10)))
                    .max().orElse(0);
            side = new Side(28 + label, disconnectorY(disconnectors.size() - 1, lineY) - 10, disconnectorY(0, lineY) + 19);
        }
        return armDirection(profile) < 0 ? new Sides(arms, side) : new Sides(side, arms);
    }

    /**
     * El hueco que necesitan dos postes seguidos para que nada de uno pise nada del otro: el paso de siempre, o
     * lo que piden sus bloques fila a fila, lo que se miran sus lados (si estan a la misma altura, los dos juntos;
     * si no, cada uno sin llegar al otro poste), el vano escrito entre ellos y los rotulos de los aisladores del
     * vano, uno al lado de otro ({@code labels}, su ancho sumado).
     */
    public static double gapBetween(ProfileNode left, ProfileNode right, double lineY, double labels) {
        double need = STEP;
        for (PoleRow row : POLE_ROWS) {
            double a = textWidth(row.text().apply(left), row.font());
            double b = textWidth(row.text().apply(right), row.font());
            if (a > 0 && b > 0) {
                need = Math.max(need, (a + b) / 2 + GAP);
            }
        }
        Side facing = sidesOf(left, lineY).right();
        Side facingBack = sidesOf(right, lineY).left();
        double reach = facing == null ? BASE_HALF : facing.reach();
        double reachBack = facingBack == null ? BASE_HALF : facingBack.reach();
        if (facing != null && facingBack != null && facing.top() < facingBack.bottom() && facingBack.top() < facing.bottom()) {
            need = Math.max(need, reach + reachBack + GAP);
        } else {
            need = Math.max(need, Math.max(reach + BASE_HALF + GAP, reachBack + BASE_HALF + GAP));
        }
        String span = spanLabel(left);
        if (span != null) {
            need = Math.max(need, textWidth(span, 10) + 2 * BASE_HALF + 2 * GAP);
        }
        return Math.max(need, labels);
    }

    /**
     * En que vano cae un aislador de ese KP: entre los dos postes vecinos que lo encierran, a la distancia
     * proporcional; antes del primero; despues del ultimo o sin KP. Se compara tramo a tramo y vale el primero
     * que lo contiene, asi que una via con dos tramos y la kilometracion reiniciada (README_API.md §4 del
     * servicio) tambien lo coloca.
     */
    public static Slot insulatorSlot(List<ProfileNode> profiles, String kp) {
        BigDecimal value = number(kp);
        if (profiles.isEmpty() || value == null) {
            return Slot.AFTER;
        }
        for (int i = 0; i + 1 < profiles.size(); i++) {
            BigDecimal from = number(profiles.get(i).kp());
            BigDecimal to = number(profiles.get(i + 1).kp());
            if (from == null || to == null) {
                continue;
            }
            if (value.compareTo(from.min(to)) >= 0 && value.compareTo(from.max(to)) <= 0) {
                return Slot.between(i, from.compareTo(to) == 0 ? 0.5
                        : value.subtract(from).doubleValue() / to.subtract(from).doubleValue());
            }
        }
        BigDecimal first = number(profiles.getFirst().kp());
        return first != null && value.compareTo(first) < 0 ? Slot.BEFORE : Slot.AFTER;
    }

    /** Donde va un aislador de ese KP, con los postes en {@code xs}: en su vano, o medio paso fuera del primero o del ultimo. */
    public static double insulatorX(List<ProfileNode> profiles, String kp, double[] xs) {
        Slot slot = insulatorSlot(profiles, kp);
        if (slot.before()) {
            return Math.max(MARGIN / 3.0, xs[0] - STEP / 2.0);
        }
        if (slot.after()) {
            return (xs.length > 0 ? xs[xs.length - 1] : MARGIN) + STEP / 2.0;
        }
        return xs[slot.index()] + slot.fraction() * (xs[slot.index() + 1] - xs[slot.index()]);
    }

    /** Las lineas del rotulo de un aislador: su nombre, como esta instalado, la otra via y su estacion, y sus agujas. */
    public static List<LabelLine> insulatorLines(InsulatorMark mark, String trackName) {
        String other = otherTrack(mark, trackName);
        List<LabelLine> lines = new ArrayList<>();
        lines.add(new LabelLine(mark.name() == null || mark.name().isBlank() ? "Aislador" : mark.name(), true));
        addLine(lines, installation(mark.installationType()));
        addLine(lines, join(" · ", other == null ? null : "↔ " + other, mark.station()));
        addLine(lines, mark.switches().stream().map(SchematicDrawing::switchLabel).collect(Collectors.joining(", ")));
        return List.copyOf(lines);
    }

    /**
     * Los rotulos en una fila, en el orden de sus marcas, cada uno lo mas cerca de la suya sin pisar al de al
     * lado (de cada uno, la x de su marca y su ancho con el blanco ya sumado), dentro de {@code [from, to]}. Los
     * que se pisarian se juntan en un grupo, uno detras de otro y centrado en sus marcas, y el grupo se junta con
     * el anterior si lo pisa. Devuelve el centro de cada rotulo, en el orden recibido.
     */
    public static double[] spreadLabels(double[] marks, double[] widths, double from, double to) {
        Integer[] order = new Integer[marks.length];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
        }
        Arrays.sort(order, Comparator.<Integer>comparingDouble(i -> marks[i]).thenComparingInt(i -> i));
        List<Group> groups = new ArrayList<>();
        for (int index : order) {
            Group group = new Group(new ArrayList<>(List.of(index)), widths[index]);
            group.start = group.place(marks, widths, from, to);
            while (!groups.isEmpty() && groups.getLast().start + groups.getLast().width > group.start) {
                Group previous = groups.removeLast();
                List<Integer> items = new ArrayList<>(previous.items);
                items.addAll(group.items);
                group = new Group(items, previous.width + group.width);
                group.start = group.place(marks, widths, from, to);
            }
            groups.add(group);
        }
        double[] centers = new double[marks.length];
        for (Group group : groups) {
            double offset = group.start;
            for (int index : group.items) {
                centers[index] = offset + widths[index] / 2;
                offset += widths[index];
            }
        }
        return centers;
    }

    /** Unos rotulos que van juntos, uno detras de otro, desde {@code start}. */
    private static final class Group {

        private final List<Integer> items;
        private final double width;
        private double start;

        private Group(List<Integer> items, double width) {
            this.items = items;
            this.width = width;
        }

        /** Donde empieza: centrado en sus marcas, sin salirse de {@code [from, to]}. */
        private double place(double[] marks, double[] widths, double from, double to) {
            double offset = 0;
            double ideal = 0;
            for (int index : items) {
                ideal += marks[index] - (offset + widths[index] / 2);
                offset += widths[index];
            }
            ideal /= items.size();
            return Math.min(Math.max(ideal, from), Math.max(from, to - width));
        }
    }

    /** El reparto entero del dibujo: la x de cada poste, la altura de la via, el ancho y el alto, y de cada aislador su marca y su rotulo. */
    public static Layout layout(TrackSchematicDto schematic) {
        List<ProfileNode> profiles = schematic.profiles();
        List<InsulatorMark> insulators = schematic.sectionInsulators();
        double lineY = lineYOf(profiles);
        List<List<LabelLine>> lines = insulators.stream().map(mark -> insulatorLines(mark, schematic.trackName())).toList();
        double[] labelWidths = lines.stream()
                .mapToDouble(rows -> rows.stream().mapToDouble(line -> textWidth(line.text(), 10)).max().orElse(0) + GAP).toArray();
        double[] inSpan = new double[Math.max(0, profiles.size() - 1)];
        double before = 0;
        double after = 0;
        for (int k = 0; k < insulators.size(); k++) {
            Slot slot = insulatorSlot(profiles, insulators.get(k).kp());
            if (slot.before()) {
                before += labelWidths[k];
            } else if (slot.after()) {
                after += labelWidths[k];
            } else {
                inSpan[slot.index()] += labelWidths[k];
            }
        }

        double[] xs = new double[profiles.size()];
        for (int i = 0; i < profiles.size(); i++) {
            xs[i] = i == 0 ? end(profiles.getFirst(), true, before, lineY)
                    : xs[i - 1] + gapBetween(profiles.get(i - 1), profiles.get(i), lineY, inSpan[i - 1]);
        }
        double last = profiles.isEmpty() ? 2 * MARGIN : xs[xs.length - 1] + end(profiles.getLast(), false, after, lineY);
        int width = (int) Math.ceil(Math.max(MIN_WIDTH, last));

        double[] marks = new double[insulators.size()];
        for (int k = 0; k < insulators.size(); k++) {
            marks[k] = insulatorX(profiles, insulators.get(k).kp(), xs);
        }
        double[] centers = spreadLabels(marks, labelWidths, 0, width);
        double labelTop = lineY + LABEL_DROP;
        int deepest = lines.stream().mapToInt(List::size).max().orElse(0);
        int height = (int) Math.ceil(insulators.isEmpty() ? lineY + 30 : labelTop + 10 + LABEL_LINE * (deepest - 1) + 14);
        List<PlacedInsulator> placed = new ArrayList<>();
        for (int k = 0; k < insulators.size(); k++) {
            placed.add(new PlacedInsulator(insulators.get(k), marks[k], centers[k], lines.get(k)));
        }
        return new Layout(xs, lineY, width, height, labelTop, List.copyOf(placed));
    }

    /** Lo que necesita un extremo del dibujo, desde el eje de su poste: su margen, lo que saca, su bloque y los aisladores de fuera. */
    private static double end(ProfileNode profile, boolean leftSide, double extra, double lineY) {
        Side side = sidesOf(profile, lineY).of(leftSide);
        double need = Math.max(MARGIN, (side == null ? BASE_HALF : side.reach()) + GAP);
        for (PoleRow row : POLE_ROWS) {
            need = Math.max(need, textWidth(row.text().apply(profile), row.font()) / 2 + GAP);
        }
        return Math.max(need, STEP / 2.0 + extra / 2 + GAP);
    }

    /**
     * Por donde pasa la catenaria en un poste que esta en {@code x}: por el extremo de su primera mensula, del lado
     * al que sale; un poste sin mensulas, por su cabeza. Es solo dibujo: la catenaria une los postes en el orden en
     * que llegan.
     */
    static double wireX(ProfileNode profile, double x) {
        return profile.cantilevers().isEmpty() ? x : x + armDirection(profile) * ARM_LENGTH;
    }

    /** El SVG entero, listo para {@code innerHTML}. */
    public static String svg(TrackSchematicDto schematic) {
        List<ProfileNode> profiles = schematic.profiles();
        Layout layout = layout(schematic);
        double[] xs = layout.xs();
        double lineY = layout.lineY();
        int width = layout.width();
        int height = layout.height();
        StringBuilder out = new StringBuilder(2048 + 1200 * profiles.size());
        out.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(width)
                .append("\" height=\"").append(height)
                .append("\" viewBox=\"0 0 ").append(width).append(' ').append(height)
                .append("\" role=\"img\" aria-label=\"Esquema de la via ").append(esc(schematic.trackName())).append("\">");
        String font = "font-family:" + Brand.FONT_FAMILY + ";" + HALO;
        out.append("<style>"
                + ".track{stroke:#495057;stroke-width:3}"
                + ".pole{fill:#ced4da;stroke:#495057;stroke-width:1.5}"
                + ".base{fill:#adb5bd;stroke:#495057;stroke-width:1.5}"
                + ".messenger{stroke:#78909c;stroke-width:1.5}"
                + ".contact{stroke:#546e7a;stroke-width:2}"
                + ".dropper{stroke:#90a4ae;stroke-width:1}"
                + ".arm{stroke:#1565c0;stroke-width:2.5;fill:none;stroke-linecap:round}"
                + ".wire{fill:#1565c0}"
                + "text{" + font + "}"
                + ".name{font-weight:600;fill:#263238}"
                + ".row-code{font-weight:600;fill:#263238}"
                + ".row-kp{fill:#37474f}"
                + ".row-poleType{fill:#546e7a}"
                + ".row-status{fill:#78909c}"
                + ".row-sectionings{font-weight:600;fill:#2e7d32}"
                + ".small{fill:#546e7a}"
                + ".span{fill:#1e88e5}"
                + ".arm-label{fill:#1565c0}"
                + ".disc{fill:#f9a825;stroke:#6d4c41;stroke-width:1.5}"
                + ".disc-label{font-weight:600;fill:#6d4c41}"
                + ".ins{fill:#c62828}"
                + ".leader{stroke:#c62828;stroke-width:1;stroke-dasharray:3 2;opacity:0.7}"
                + ".ins-label{font-weight:600;fill:#c62828}"
                + "</style>");
        double lineStart = MARGIN / 3.0;
        // La via: el carril y, debajo, el balasto con sus traviesas, como en el mapa de produccion.
        out.append("<defs><pattern id=\"schematic-sleepers\" width=\"14\" height=\"7\" patternUnits=\"userSpaceOnUse\">"
                + "<rect width=\"14\" height=\"7\" fill=\"#dee2e6\"/><rect x=\"4\" width=\"6\" height=\"7\" fill=\"#adb5bd\"/></pattern></defs>");
        out.append("<rect x=\"").append(fmt(lineStart)).append("\" y=\"").append(fmt(lineY + 2)).append("\" width=\"").append(fmt(width - 2 * lineStart))
                .append("\" height=\"7\" fill=\"url(#schematic-sleepers)\"/>");
        line(out, "track", null, lineStart, lineY, width - lineStart, lineY);
        if (schematic.trackName() != null) {
            text(out, "name", null, 8, TITLE_Y, 11, "start", schematic.trackName());
        }
        // La catenaria, de poste a poste, como en mto-frontend: el sustentador con su flecha, el hilo de contacto y sus pendolas.
        out.append("<g data-kind=\"catenary\" fill=\"none\">");
        for (int i = 0; i + 1 < profiles.size(); i++) {
            double fromX = wireX(profiles.get(i), xs[i]);
            double toX = wireX(profiles.get(i + 1), xs[i + 1]);
            double y = WIRE_Y;
            out.append("<path class=\"messenger\" d=\"M").append(fmt(fromX)).append(' ').append(fmt(y)).append(" Q").append(fmt((fromX + toX) / 2))
                    .append(' ').append(fmt(y + WIRE_SAG * 2)).append(' ').append(fmt(toX)).append(' ').append(fmt(y)).append("\"/>");
            line(out, "contact", null, fromX, y + WIRE_DROP, toX, y + WIRE_DROP);
            for (double fraction : new double[]{0.25, 0.5, 0.75}) {
                double x = fromX + (toX - fromX) * fraction;
                line(out, "dropper", null, x, y + WIRE_SAG * 4 * fraction * (1 - fraction), x, y + WIRE_DROP);
            }
        }
        out.append("</g>");
        // El vano de cada poste hasta el siguiente, entre los dos y sobre la via.
        for (int i = 0; i + 1 < profiles.size(); i++) {
            String span = spanLabel(profiles.get(i));
            if (span != null) {
                text(out, "span", "data-kind=\"span\"", (xs[i] + xs[i + 1]) / 2, lineY - SPAN_RISE, 10, "middle", span);
            }
        }
        for (int i = 0; i < profiles.size(); i++) {
            pole(out, profiles.get(i), xs[i], lineY);
        }
        for (PlacedInsulator placed : layout.insulators()) {
            insulator(out, placed, lineY, layout.labelTop());
        }
        out.append("</svg>");
        return out.toString();
    }

    private static void pole(StringBuilder out, ProfileNode profile, double x, double lineY) {
        out.append("<g id=\"pole-").append(profile.id()).append("\"><title>").append(esc(poleTitle(profile))).append("</title>");
        // El poste, como en el mapa de produccion: su macizo a ras de via y su mastil encima.
        out.append("<rect class=\"base\" x=\"").append(fmt(x - 10)).append("\" y=\"").append(fmt(lineY - 2)).append("\" width=\"20\" height=\"13\" rx=\"2\"/>");
        out.append("<rect class=\"pole\" x=\"").append(fmt(x - 3)).append("\" y=\"").append(POLE_TOP).append("\" width=\"6\" height=\"")
                .append(fmt(lineY - POLE_TOP - 2)).append("\" rx=\"1\"/>");

        int direction = armDirection(profile);
        List<CantileverArm> arms = profile.cantilevers();
        for (int k = 0; k < arms.size(); k++) {
            CantileverArm arm = arms.get(k);
            double y = POLE_TOP + 8 + k * 16.0;
            double tip = x + direction * ARM_LENGTH;
            out.append("<g id=\"arm-").append(arm.id()).append("\"><title>").append(esc(armTitle(arm))).append("</title>");
            out.append("<path class=\"arm\" d=\"M").append(fmt(x)).append(' ').append(fmt(y))
                    .append(" L").append(fmt(tip)).append(' ').append(fmt(y + 10)).append("\"/>");
            out.append("<circle class=\"wire\" cx=\"").append(fmt(tip)).append("\" cy=\"").append(fmt(y + 10)).append("\" r=\"2.5\"/>");
            if (arm.type() != null && !arm.type().isBlank()) {
                double labelWidth = textWidth(arm.type(), 10);
                // Un fondo blanco, como el enmascarado del plano: la catenaria pasa por la altura del tipo.
                out.append("<rect fill=\"#fff\" x=\"").append(fmt(direction < 0 ? tip - 5 - labelWidth : tip + 3)).append("\" y=\"").append(fmt(y + 4))
                        .append("\" width=\"").append(fmt(labelWidth + 2)).append("\" height=\"12\"/>");
                text(out, "arm-label", null, tip + direction * 4, y + 13, 10, direction < 0 ? "end" : "start", arm.type());
            }
            out.append("</g>");
        }

        // Su bloque, encima: cada dato en su fila, alineada con la de los demas postes.
        for (int k = 0; k < POLE_ROWS.size(); k++) {
            PoleRow row = POLE_ROWS.get(k);
            String value = row.text().apply(profile);
            if (value != null && !value.isBlank()) {
                text(out, "row-" + row.key(), "data-row=\"" + row.key() + "\"", x, BLOCK_Y + k * BLOCK_LINE, row.font(), "middle", value);
            }
        }

        List<DisconnectorMark> disconnectors = profile.disconnectors();
        for (int k = 0; k < disconnectors.size(); k++) {
            disconnector(out, disconnectors.get(k), x - direction * 16, disconnectorY(k, lineY), direction);
        }
        out.append("</g>");
    }

    private static void disconnector(StringBuilder out, DisconnectorMark disconnector, double cx, double cy, int direction) {
        out.append("<g id=\"disconnector-").append(disconnector.id()).append("\"><title>")
                .append(esc(disconnectorTitle(disconnector))).append("</title>");
        out.append("<path class=\"disc\" d=\"M").append(fmt(cx)).append(' ').append(fmt(cy - 8))
                .append(" L").append(fmt(cx + 8)).append(' ').append(fmt(cy))
                .append(" L").append(fmt(cx)).append(' ').append(fmt(cy + 8))
                .append(" L").append(fmt(cx - 8)).append(' ').append(fmt(cy)).append(" Z\"/>");
        String anchor = direction < 0 ? "start" : "end";
        if (disconnector.name() != null && !disconnector.name().isBlank()) {
            text(out, "disc-label", null, cx - direction * 12, cy + 4, 10, anchor, disconnector.name());
        }
        String detail = disconnectorDetail(disconnector);
        if (!detail.isEmpty()) {
            text(out, "small", null, cx - direction * 12, cy + 16, 10, anchor, detail);
        }
        out.append("</g>");
    }

    /** Un aislador: la doble barra que corta la via en su KP y, debajo, su rotulo, unido a la marca por una linea de llamada. */
    private static void insulator(StringBuilder out, PlacedInsulator placed, double lineY, double labelTop) {
        InsulatorMark mark = placed.mark();
        double x = placed.x();
        out.append("<g id=\"insulator-").append(mark.id()).append("\"><title>").append(esc(insulatorTitle(mark))).append("</title>");
        out.append("<rect fill=\"#fff\" x=\"").append(fmt(x - 6)).append("\" y=\"").append(fmt(lineY - 3)).append("\" width=\"12\" height=\"6\"/>");
        out.append("<rect class=\"ins\" x=\"").append(fmt(x - 6)).append("\" y=\"").append(fmt(lineY - 8)).append("\" width=\"3\" height=\"16\"/>");
        out.append("<rect class=\"ins\" x=\"").append(fmt(x + 3)).append("\" y=\"").append(fmt(lineY - 8)).append("\" width=\"3\" height=\"16\"/>");
        line(out, "leader", "data-kind=\"leader\"", x, lineY + 10, placed.labelX(), labelTop - 2);
        List<LabelLine> lines = placed.lines();
        for (int k = 0; k < lines.size(); k++) {
            LabelLine labelLine = lines.get(k);
            text(out, labelLine.name() ? "ins-label" : "small", null, placed.labelX(), labelTop + 10 + k * LABEL_LINE, 10, "middle", labelLine.text());
        }
        out.append("</g>");
    }

    static String poleTitle(ProfileNode profile) {
        List<String> parts = new ArrayList<>();
        parts.add(profile.code() == null ? "Perfil" : "Perfil " + profile.code());
        parts.add("KP " + (profile.kp() == null ? "?" : profile.kp()));
        if (profile.orderInTrack() != null) {
            parts.add("orden " + profile.orderInTrack());
        }
        addIf(parts, "vano ", profile.span());
        addIf(parts, "poste ", profile.poleType());
        addIf(parts, "apoyo ", profile.supportType());
        addIf(parts, "estado ", profile.profileStatus());
        addIf(parts, "distancia carril-poste ", profile.railPoleDistance());
        if (!profile.sectionings().isEmpty()) {
            parts.add("seccionamiento " + String.join(", ", profile.sectionings()));
        }
        return String.join(" · ", parts);
    }

    static String armTitle(CantileverArm arm) {
        List<String> parts = new ArrayList<>();
        parts.add(arm.type() == null ? "Mensula" : "Mensula " + arm.type());
        addIf(parts, "descentramiento ", arm.stagger());
        addIf(parts, "altura hilo ", arm.cwHeight());
        addIf(parts, "altura catenaria ", arm.catenaryHeight());
        if (arm.steadyArmType() != null || arm.steadyArmLength() != null) {
            parts.add(join(" ", "brazo", arm.steadyArmType(), arm.steadyArmLength() == null ? null : arm.steadyArmLength() + " mm"));
        }
        return String.join(" · ", parts);
    }

    static String disconnectorTitle(DisconnectorMark disconnector) {
        List<String> parts = new ArrayList<>();
        parts.add(disconnector.name() == null ? "Seccionador" : "Seccionador " + disconnector.name());
        if (disconnector.onLoad() != null) {
            parts.add(Boolean.TRUE.equals(disconnector.onLoad()) ? "en carga" : "sin carga");
        }
        addIf(parts, "funcion ", disconnector.function());
        addIf(parts, "estacion ", disconnector.station());
        // La via que maniobra, solo cuando no es la del poste: un haz de vias.
        addIf(parts, "maniobra la via ", disconnector.track());
        addIf(parts, "en paralelo con ", disconnector.connectedTrack());
        return String.join(" · ", parts);
    }

    /** Lo que va bajo el nombre del seccionador: su estacion y la via que maniobra si no es la del poste. */
    static String disconnectorDetail(DisconnectorMark disconnector) {
        return join(" · ", disconnector.station(), disconnector.track() == null ? null : "maniobra " + disconnector.track());
    }

    static String insulatorTitle(InsulatorMark mark) {
        List<String> parts = new ArrayList<>();
        parts.add(mark.name() == null ? "Aislador de seccion" : "Aislador de seccion " + mark.name());
        parts.add("KP " + (mark.kp() == null ? "?" : mark.kp()));
        addIf(parts, "", installation(mark.installationType()));
        if (mark.track() != null || mark.connectedTrack() != null) {
            parts.add(join(" ↔ ", mark.track(), mark.connectedTrack()));
        }
        addIf(parts, "estacion ", mark.station());
        if (Boolean.FALSE.equals(mark.enabled())) {
            parts.add("inactivo");
        }
        if (!mark.switches().isEmpty()) {
            parts.add("agujas " + mark.switches().stream()
                    .map(aguja -> switchLabel(aguja) + (aguja.kp() == null ? "" : " KP " + aguja.kp()))
                    .collect(Collectors.joining(", ")));
        }
        return String.join(" · ", parts);
    }

    static String installation(String installationType) {
        if (installationType == null) {
            return null;
        }
        return switch (installationType) {
            case "TRACK_CONNECTION" -> "conexion de vias";
            case "IN_TRACK" -> "en via";
            default -> installationType;
        };
    }

    /** La otra via del aislador: la que no es la dibujada. */
    static String otherTrack(InsulatorMark mark, String trackName) {
        if (mark.connectedTrack() != null && !mark.connectedTrack().equals(trackName)) {
            return mark.connectedTrack();
        }
        if (mark.track() != null && !mark.track().equals(trackName)) {
            return mark.track();
        }
        return null;
    }

    /** «W31 1:9». */
    static String switchLabel(SwitchMark aguja) {
        String code = aguja.code() == null ? "aguja" : aguja.code();
        return aguja.turnoutDenominator() == null ? code : code + " 1:" + aguja.turnoutDenominator();
    }

    private static void addLine(List<LabelLine> lines, String text) {
        if (text != null && !text.isBlank()) {
            lines.add(new LabelLine(text, false));
        }
    }

    private static void addIf(List<String> parts, String prefix, String value) {
        if (value != null && !value.isBlank()) {
            parts.add(prefix + value);
        }
    }

    private static String join(String separator, String... values) {
        return Arrays.stream(values).filter(Objects::nonNull).filter(v -> !v.isBlank())
                .collect(Collectors.joining(separator));
    }

    private static void line(StringBuilder out, String cls, String attributes, double x1, double y1, double x2, double y2) {
        out.append("<line class=\"").append(cls).append('"');
        if (attributes != null) {
            out.append(' ').append(attributes);
        }
        out.append(" x1=\"").append(fmt(x1)).append("\" y1=\"").append(fmt(y1))
                .append("\" x2=\"").append(fmt(x2)).append("\" y2=\"").append(fmt(y2)).append("\"/>");
    }

    /**
     * Un texto con su tamaño y su anclaje como atributos, no en la hoja de estilo: asi se sabe lo que ocupa
     * leyendo el propio SVG.
     */
    private static void text(StringBuilder out, String cls, String attributes, double x, double y, int font, String anchor, String content) {
        out.append("<text class=\"").append(cls).append('"');
        if (attributes != null) {
            out.append(' ').append(attributes);
        }
        out.append(" x=\"").append(fmt(x)).append("\" y=\"").append(fmt(y)).append("\" font-size=\"").append(font)
                .append("\" text-anchor=\"").append(anchor).append("\">").append(esc(content)).append("</text>");
    }

    private static String fmt(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static BigDecimal number(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException notANumber) {
            return null;
        }
    }

    /** Solo {@code < > & " '}: con UTF-8 no hay que convertir acentos en entidades. */
    private static String esc(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value, UTF_8);
    }
}
