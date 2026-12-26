package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.dto.master.CantileverDto;
import com.alejandro.mtobackoffice.client.dto.master.ProfileDto;
import com.alejandro.mtobackoffice.client.dto.master.SteadyArmDto;
import com.alejandro.mtobackoffice.ui.support.Brand;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * El dibujo de un perfil en su ficha, como SVG: la seccion de la catenaria por el poste, a escala y en milimetros,
 * como la seccion tipo del OCS. Las mismas cuentas que {@code profileDrawing.js} de mto-frontend, con los mismos
 * numeros.
 *
 * <p>Lo que se dibuja sale de los datos del perfil y de sus mensulas, en las unidades del maestro (README_API.md
 * §4 bis de mto-configuration):</p>
 * <ul>
 *   <li>la via: sus dos carriles (ancho de 1.435), las traviesas, el balasto y su eje;</li>
 *   <li>el poste, con la cara a {@code poleGaugeLocation} mm del eje, la base {@code railPoleDistance} mm por debajo de
 *   la cabeza del carril (un mastil, con su macizo) o, con el desnivel negativo, por encima (un soporte de tunel o de
 *   muro), y la mensula articulada a {@code heightCantileverSupport} mm de la base;</li>
 *   <li>cada mensula (hasta tres): el tubo de mensula inclinado desde el poste hasta el sustentador, el tirante, el tubo
 *   de atirantado y el brazo hasta el hilo de contacto, a {@code cwHeight} m del carril, con el sustentador
 *   {@code catenaryHeight} m mas arriba y el descentramiento ({@code stagger}, en cm) respecto al eje: negativo hacia el
 *   poste (atirantada: el brazo sale del lado del poste) y positivo hacia el otro (empujada: el tubo pasa el hilo y el
 *   brazo vuelve hacia el poste);</li>
 *   <li>las cotas: a la izquierda del poste, el desnivel carril-base y la altura del soporte; a la derecha, en una
 *   columna por mensula, la altura del hilo y la del sistema; debajo, en una fila cada una, la distancia del eje al
 *   poste y el descentramiento de cada mensula.</li>
 * </ul>
 *
 * <p>Ningun texto pisa a otro: las cotas verticales van cada una en su columna y las horizontales cada una en su fila,
 * y los numeros de las mensulas se apartan entre si. Lo que el perfil no trae se dibuja con un valor tipico, a trazos y
 * sin cota; lo que se sale de lo razonable se dibuja en el tope y su cota dice el valor de verdad. El maestro no dice a
 * que lado de la via esta el poste: se dibuja a la izquierda. Todo texto del servicio se escapa antes de entrar en el
 * SVG ({@code Svg} lo vuelca en {@code innerHTML} tal cual).</p>
 */
public final class ProfileDrawing {

    /** La letra de las cotas, en px, y lo que ocupa un caracter (la letra es monoespaciada). */
    public static final int FONT = 11;
    public static final double CHAR_EM = 0.6;
    /** Lo que se separan las filas de las cotas de abajo. */
    public static final int LANE = 20;
    /** El margen del dibujo. */
    public static final int PAD = 12;
    /** Lo que ocupa, como mucho, la geometria (sin las cotas), en px. */
    public static final int TARGET_HEIGHT = 430;
    public static final int TARGET_WIDTH = 420;
    /** El radio de los numeros de las mensulas. */
    public static final int BADGE_R = 8;
    /** Lo mas que se encoge el dibujo para caber en su caja: por debajo, sus cotas no se leerian, y la caja se desplaza. */
    public static final double MIN_SCALE = 0.85;

    /** El color de cada mensula, la primera la del hilo del esquema. */
    public static final List<String> ARM_COLORS = List.of("#1565c0", "#2e7d32", "#ef6c00");

    /** La mitad del ancho de via, en mm (1.435 entre caras activas). */
    public static final double RAIL_HALF = 717.5;
    private static final double POLE_WIDTH = 300;
    /** El tubo de un pendolon, mas fino que un poste, en mm. */
    private static final double DROP_TUBE_WIDTH = 160;
    /** El canto del dintel de un portico y el grosor de la boveda de un tunel, como se dibujan, en mm. */
    public static final double BEAM_DEPTH = 450;
    public static final double VAULT_DEPTH = 420;
    /** Lo que baja la boveda de su clave a los bordes del dibujo, en mm. */
    private static final double VAULT_SAG = 700;
    /** El soporte de catenaria rigida, en mm: el carril conductor, su aislador, el travesano y sus varillas. */
    public static final double RIGID_RAIL_HEIGHT = 130;
    public static final double RIGID_RAIL_WIDTH = 70;
    public static final double RIGID_INSULATOR = 320;
    public static final double RIGID_BAR_HALF = 550;
    public static final double RIGID_BAR_DEPTH = 70;
    public static final double RIGID_ROD_OFFSET = 420;
    public static final double RIGID_ROD = 600;

    /**
     * Que sujeta la catenaria en un perfil: un poste con su macizo, un pendolon colgado del dintel de un portico (o de
     * una viga), un pendolon colgado de la boveda de un tunel, un soporte atornillado a un muro, o el soporte de la
     * catenaria rigida, que no lleva ni poste ni mensula.
     */
    public enum Structure { MAST, PORTAL, TUNNEL, WALL, RIGID }
    /** El macizo de un mastil: su media anchura y su canto, en mm. */
    public static final double FOUNDATION_HALF = 450;
    public static final double FOUNDATION_DEPTH = 900;

    /** Los valores tipicos con los que se dibuja lo que falta (la seccion tipo del OCS), en mm salvo el angulo, en grados. */
    public static final Map<String, Double> TYPICAL = Map.of(
            "gauge", 2500.0, "railToBase", 550.0, "supportHeight", 6000.0, "tunnelSupportHeight", 200.0,
            "cwHeight", 5500.0, "systemHeight", 1400.0, "stagger", 0.0, "armLength", 1150.0, "armAngle", 8.0);
    /** Lo tipico de lo que no es un poste: la base, por encima del carril, y el soporte, corto. */
    private static final Map<String, Double> TYPICAL_HANGING = Map.of("gauge", 1800.0, "railToBase", -5200.0, "supportHeight", 200.0);
    private static final Map<String, Double> TYPICAL_WALL = Map.of("gauge", 2500.0, "railToBase", -4500.0, "supportHeight", 900.0);
    /** Los topes de lo que se dibuja, en las mismas unidades. */
    private static final Map<String, double[]> LIMITS = Map.of(
            "gauge", new double[]{800, 7000}, "railToBase", new double[]{-8000, 3000}, "supportHeight", new double[]{100, 12000},
            "cwHeight", new double[]{3000, 8000}, "systemHeight", new double[]{200, 3000}, "stagger", new double[]{-800, 800},
            "armLength", new double[]{300, 2500}, "armAngle", new double[]{0, 45});

    private static final String LEGEND_END = " Lo que el perfil no trae se dibuja a trazos con un valor tipico, sin cota.";
    private static final String LEGEND_ARMS = " y cada mensula en su color, con el sustentador arriba y el hilo de contacto abajo. Las cotas en "
            + "negro son las del soporte (distancia del eje, desnivel del carril a su base y altura de la mensula) y las de color, las de "
            + "cada mensula (altura del hilo, altura del sistema y descentramiento).";
    /** La leyenda de un poste, la de siempre. */
    public static final String LEGEND = "Seccion por el poste, a escala: la via con sus dos carriles y su eje, el poste a la izquierda (el "
            + "maestro no dice a que lado esta)" + LEGEND_ARMS + LEGEND_END;
    private static final Map<Structure, String> LEGENDS = Map.of(
            Structure.MAST, LEGEND,
            Structure.PORTAL, "Seccion por el portico, a escala: la via con sus dos carriles y su eje, el dintel arriba y el pendolon que "
                    + "cuelga de el, a la izquierda del eje (el maestro no dice a que lado esta)" + LEGEND_ARMS + LEGEND_END,
            Structure.TUNNEL, "Seccion por el tunel, a escala: la via con sus dos carriles y su eje, la boveda y el pendolon que cuelga de "
                    + "ella, a la izquierda del eje (el maestro no dice a que lado esta)" + LEGEND_ARMS + LEGEND_END,
            Structure.WALL, "Seccion por el soporte, a escala: la via con sus dos carriles y su eje, el muro con el soporte atornillado, a "
                    + "la izquierda (el maestro no dice a que lado esta)" + LEGEND_ARMS + LEGEND_END,
            Structure.RIGID, "Seccion por el soporte de catenaria rigida, a escala: la via con sus dos carriles y su eje, la boveda y, "
                    + "colgado de ella, el travesano con su aislador y el carril conductor, con el hilo de contacto en su boca. No lleva "
                    + "poste, mensula ni sustentador: las cotas son la altura del hilo y su descentramiento." + LEGEND_END);

    /** Lo que dice la ficha debajo del dibujo, segun que sujete la catenaria. */
    public static String legend(ProfileDto profile) {
        return LEGENDS.get(structure(profile));
    }

    private static String codeOf(com.alejandro.mtobackoffice.client.dto.master.LovRef reference) {
        return reference == null || reference.code() == null ? "" : reference.code().trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    /** Que estructura nombra un codigo del catalogo de soportes (o de postes, donde a veces se apunta el soporte). */
    private static Structure structureOfCode(String code) {
        if (code.equals("OCR SUPPORT")) {
            return Structure.RIGID;
        }
        // Soporte en tunel para una, dos o tres mensulas: cuelga de la boveda.
        if (code.matches("S-?[123]T")) {
            return Structure.TUNNEL;
        }
        // Soporte en muro (tipos W, H, R y L), tambien con su suplemento («SUPL-5 + S-1T-W»).
        if (code.matches("(.*\\s)?S-?[123]T-?[WHRL]")) {
            return Structure.WALL;
        }
        // Soporte en el dintel de un portico o de un semiportico, silleta en una viga de estacion, o en la marquesina.
        if (code.matches("S[123](/B7|\\(DIAG\\)|-CLAMP|-R)?") || code.matches("C-27[2-5]B?") || code.matches("S-?[123]T-?B\\d")
                || code.equals("SF-2PR") || code.equals("BEAM SUPPORT") || code.equals("CANOPY")) {
            return Structure.PORTAL;
        }
        return null;
    }

    /**
     * Que sujeta la catenaria en un perfil: lo dice su tipo de soporte y, si no, su tipo de poste. Sin ninguno que lo
     * diga, catenaria rigida si todas sus mensulas lo son (tipo OCR), un soporte de muro si la base esta por encima del
     * carril, y un poste en otro caso.
     */
    public static Structure structure(ProfileDto profile) {
        if (profile == null) {
            return Structure.MAST;
        }
        Structure named = structureOfCode(codeOf(profile.getSupportType()));
        if (named == null) {
            named = structureOfCode(codeOf(profile.getPoleType()));
        }
        if (named != null) {
            return named;
        }
        List<CantileverDto> cantilevers = cantileversOf(profile);
        if (!cantilevers.isEmpty() && cantilevers.stream().allMatch(cantilever -> codeOf(cantilever.getCantileverType()).equals("OCR"))) {
            return Structure.RIGID;
        }
        Double railToBase = toNumber(profile.getRailPoleDistance());
        return railToBase != null && railToBase < 0 ? Structure.WALL : Structure.MAST;
    }

    private static final String UTF_8 = StandardCharsets.UTF_8.name();
    private static final String HALO = "stroke:#fff;stroke-width:3px;paint-order:stroke;stroke-linejoin:round";

    /**
     * Una medida para dibujar: su valor en mm (o {@code null} si no viene), lo que se dibuja (el valor dentro de sus
     * topes, o el tipico si no viene) y si se supone o se sale de la escala.
     */
    public record Measure(Double value, double drawn, boolean assumed, boolean outOfScale) {

        Measure drawing(double other) {
            return new Measure(value, other, assumed, outOfScale);
        }
    }

    /** Un punto en mm: x hacia la derecha desde el eje de la via, y hacia arriba desde la cabeza del carril. */
    public record Point(double x, double y) {
    }

    /** La pendola del tubo de atirantado, colgada del tubo de mensula: su x y de donde a donde baja, en mm. */
    public record Dropper(double x, double from, double to) {
    }

    /** Una varilla del soporte de catenaria rigida: su x y de donde (el travesano) a donde (la boveda) sube, en mm. */
    public record Rod(double x, double from, double to) {
    }

    /**
     * El soporte de catenaria rigida de un hilo, en mm: donde acaba por arriba el carril conductor, el travesano (de
     * {@code barX1} a {@code barX2}, a {@code barY}) y las dos varillas que lo cuelgan de la boveda.
     */
    public record Rigid(double railTop, double barX1, double barX2, double barY, List<Rod> rods) {
    }

    /**
     * Una mensula en mm, con sus medidas y cada pieza. {@code length} es {@code null} sin brazo de atirantado. En
     * catenaria rigida no hay mensula: {@code rigid} trae su soporte, y de lo demas solo valen {@code cw},
     * {@code stagger} y {@code contact}.
     */
    public record Arm(int index, CantileverDto cantilever, String color, Measure cw, Measure system, Measure stagger, Measure length,
                      Measure angle, Point contact, Point messenger, Point root, Point hinge, Point upperHinge, Point bracketEnd,
                      Point stayEnd, Point registrationFrom, Point registrationTo, Dropper dropper, boolean withSteadyArm, Rigid rigid) {

        public boolean isRigid() {
            return rigid != null;
        }
    }

    /** El tubo de un pendolon en mm: de {@code x1} a {@code x2}, de su base ({@code from}) al dintel o a la boveda ({@code to}). */
    public record Tube(double x1, double x2, double from, double to) {
    }

    /** Un texto en px: su punto, su anclaje ({@code start}, {@code middle} o {@code end}) y su color ({@code null}, el de siempre). */
    public record Label(double x, double y, String text, String anchor, String color) {

        Label shifted(double dx) {
            return new Label(x + dx, y, text, anchor, color);
        }
    }

    /** Una linea en px. */
    public record Line(double x1, double y1, double x2, double y2) {

        Line shifted(double dx) {
            return new Line(x1 + dx, y1, x2 + dx, y2);
        }
    }

    /**
     * Una cota en px: su clave ({@code gauge}, {@code cwHeight-0}...), si es vertical, su linea, su texto con su caja y
     * sus lineas de referencia, que la unen con lo que mide.
     */
    public record Dimension(String key, boolean vertical, String title, String text, String color, Line line, Label label,
                            List<Line> extensions) {

        Dimension shifted(double dx) {
            return new Dimension(key, vertical, title, text, color, line.shifted(dx), label.shifted(dx),
                    extensions.stream().map(extension -> extension.shifted(dx)).toList());
        }
    }

    /** El numero de una mensula, bajo su hilo, en px. */
    public record Badge(int index, double x, double y, String color) {
    }

    /** La caja de un texto en px. */
    public record Box(double left, double right, double top, double bottom) {
    }

    /** Las cuentas del dibujo: el tamano, la escala, cada pieza en mm y cada cota con su texto, en px. */
    public record Layout(int width, int height, double k, double originX, double geoLeft, double geoTop, double shift, boolean tunnel,
                         Measure gauge, Measure railToBase, Measure supportHeight, double baseY, double hingeY, double topY,
                         double groundY, double foundationBottom, List<Arm> arms, List<Dimension> dimensions, List<Label> texts,
                         List<Badge> badges, Structure structure, double structureY, double geoRight, Tube tube) {

        /** El intrados de la boveda en mm: la clave sobre el centro del dibujo y los bordes algo mas bajos. */
        public double vaultY(double millimetres) {
            return ProfileDrawing.vaultY(millimetres, structureY, geoLeft, geoRight);
        }

        /** De mm a px, en horizontal. */
        public double x(double millimetres) {
            return originX + (millimetres - geoLeft) * k + shift;
        }

        /** De mm a px, en vertical: hacia arriba en mm es hacia abajo en px. */
        public double y(double millimetres) {
            return PAD + (geoTop - millimetres) * k;
        }
    }

    /** Una cota antes de saber donde va: de donde a donde mide, en mm, y lo que dice. */
    private record Planned(String key, double from, double to, String text, String title, double fromX, double toX, String color) {
    }

    private ProfileDrawing() {
    }

    /** Un numero de lo que manda el servicio, o {@code null}. */
    static Double toNumber(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal.doubleValue();
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        String text = value.toString().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            double number = Double.parseDouble(text);
            return Double.isFinite(number) ? number : null;
        } catch (NumberFormatException notANumber) {
            return null;
        }
    }

    private static Measure measure(Object raw, double factor, String key) {
        return measure(raw, factor, key, TYPICAL);
    }

    private static Measure measure(Object raw, double factor, String key, Map<String, Double> typical) {
        Double number = toNumber(raw);
        Double value = number == null ? null : number * factor;
        double[] limits = LIMITS.get(key);
        double drawn = value == null ? typical.getOrDefault(key, TYPICAL.get(key)) : Math.max(limits[0], Math.min(limits[1], value));
        return new Measure(value, drawn, value == null, value != null && drawn != value);
    }

    private static double vaultY(double x, double structureY, double geoLeft, double geoRight) {
        double t = 2 * ((x - geoLeft) / (geoRight - geoLeft)) - 1;
        return structureY - VAULT_SAG * t * t;
    }

    /** El texto de una cota: el valor del servicio sin ceros de mas, y su unidad; sin valor, la cadena vacia. */
    public static String measureText(Object raw, String unit) {
        String text = quantity(raw);
        return text.isEmpty() ? "" : text + " " + unit;
    }

    /** Un valor del servicio sin ceros de mas: «5.300» es «5.3» y «2500» sigue siendo «2500». */
    public static String quantity(Object raw) {
        if (raw == null) {
            return "";
        }
        if (raw instanceof BigDecimal decimal) {
            return decimal.stripTrailingZeros().toPlainString();
        }
        String text = raw.toString().trim();
        try {
            return new BigDecimal(text).stripTrailingZeros().toPlainString();
        } catch (NumberFormatException notANumber) {
            return text;
        }
    }

    public static double textWidth(String text) {
        return text == null ? 0 : text.codePointCount(0, text.length()) * FONT * CHAR_EM;
    }

    /** Las mensulas de un perfil, como llegan; tres como mucho. */
    private static List<CantileverDto> cantileversOf(ProfileDto profile) {
        return profile == null || profile.getCantilevers() == null ? List.of()
                : profile.getCantilevers().stream().limit(3).toList();
    }

    /**
     * La geometria de una mensula en mm: x hacia la derecha desde el eje de la via y y hacia arriba desde la cabeza del
     * carril. El poste tiene la cara en x = -gauge y la articulacion del tubo en y = hingeY.
     */
    private static Arm armGeometry(CantileverDto cantilever, int index, double gauge, double hingeY) {
        Measure cw = measure(cantilever.getCwHeight(), 1000, "cwHeight");
        Measure system = measure(cantilever.getCatenaryHeight(), 1000, "systemHeight");
        Measure stagger = measure(cantilever.getStagger(), 10, "stagger");
        SteadyArmDto steadyArm = cantilever.getSteadyArm();
        Measure length = steadyArm == null ? null : measure(steadyArm.getLength(), 1, "armLength");
        Double rawAngle = toNumber(cantilever.getArmAngle());
        Measure angle = measure(rawAngle == null ? null : Math.abs(rawAngle), 1, "armAngle");

        double s = stagger.drawn();
        Point contact = new Point(s, cw.drawn());
        Point messenger = new Point(s, cw.drawn() + system.drawn());
        // Atirantada (hacia el poste) el brazo sale del lado del poste; empujada, del otro.
        double outward = s > 0 ? 1 : -1;
        double radians = Math.toRadians(angle.drawn());
        Point root = length != null
                ? new Point(s + outward * length.drawn() * Math.cos(radians), cw.drawn() + length.drawn() * Math.sin(radians))
                : new Point(s, cw.drawn() + 150);
        Point hinge = new Point(-gauge, hingeY);
        // El tubo de mensula, del poste al apoyo del sustentador y un poco mas alla.
        Point support = new Point(messenger.x(), messenger.y() - 60);
        double dx = support.x() - hinge.x();
        double dy = support.y() - hinge.y();
        double norm = Math.hypot(dx, dy);
        if (norm == 0) {
            norm = 1;
        }
        Point bracketEnd = new Point(support.x() + dx / norm * 250, support.y() + dy / norm * 250);
        // El tirante, de la articulacion de arriba al tubo, cerca de su punta.
        Point upperHinge = new Point(-gauge, Math.max(hingeY + 600, messenger.y() + 500));
        Point stayEnd = new Point(hinge.x() + dx * 0.82, hinge.y() + dy * 0.82);
        // El tubo de atirantado, del poste a la raiz del brazo y un poco mas alla.
        Point tubeEnd = new Point(root.x() + 120, root.y());
        Point tubeStart = new Point(-gauge, root.y());
        // La pendola del tubo de atirantado, colgada del tubo de mensula donde este pasa por encima.
        double dropperX = Math.min(tubeEnd.x() - 200, bracketEnd.x() - 100);
        double span = bracketEnd.x() - hinge.x();
        double t = (dropperX - hinge.x()) / (span == 0 ? 1 : span);
        double bracketYAtDropper = hinge.y() + t * (bracketEnd.y() - hinge.y());
        Dropper dropper = dropperX > -gauge + 200 && bracketYAtDropper > root.y() + 80
                ? new Dropper(dropperX, bracketYAtDropper, root.y()) : null;

        return new Arm(index, cantilever, ARM_COLORS.get(index % ARM_COLORS.size()), cw, system, stagger, length, angle,
                contact, messenger, root, hinge, upperHinge, bracketEnd, stayEnd, tubeStart, tubeEnd, dropper, steadyArm != null, null);
    }

    /**
     * El soporte de catenaria rigida de una «mensula»: el hilo de contacto en la boca del carril conductor, el aislador
     * encima, el travesano y las dos varillas que lo cuelgan de la boveda (hasta donde suben lo dice el dibujo entero).
     */
    private static Arm rigidGeometry(CantileverDto cantilever, int index) {
        Measure cw = measure(cantilever.getCwHeight(), 1000, "cwHeight");
        Measure stagger = measure(cantilever.getStagger(), 10, "stagger");
        double s = stagger.drawn();
        Point contact = new Point(s, cw.drawn());
        double railTop = contact.y() + RIGID_RAIL_HEIGHT;
        double barY = railTop + RIGID_INSULATOR;
        Rigid rigid = new Rigid(railTop, s - RIGID_BAR_HALF, s + RIGID_BAR_HALF, barY,
                List.of(new Rod(s - RIGID_ROD_OFFSET, barY, barY), new Rod(s + RIGID_ROD_OFFSET, barY, barY)));
        return new Arm(index, cantilever, ARM_COLORS.get(index % ARM_COLORS.size()), cw, null, stagger, null, null,
                contact, null, null, null, null, null, null, null, null, null, false, rigid);
    }

    private static Arm withRods(Arm arm, double structureY, double geoLeft, double geoRight) {
        Rigid rigid = arm.rigid();
        List<Rod> rods = rigid.rods().stream().map(rod -> new Rod(rod.x(), rigid.barY(), vaultY(rod.x(), structureY, geoLeft, geoRight))).toList();
        return new Arm(arm.index(), arm.cantilever(), arm.color(), arm.cw(), null, arm.stagger(), null, null, arm.contact(), null, null,
                null, null, null, null, null, null, null, false, new Rigid(rigid.railTop(), rigid.barX1(), rigid.barX2(), rigid.barY(), rods));
    }

    /** Las cuentas del dibujo: el tamano, la escala, cada pieza y cada cota con su texto y su caja. */
    public static Layout layout(ProfileDto profile) {
        ProfileDto source = profile == null ? new ProfileDto() : profile;
        Structure structure = structure(source);
        boolean rigid = structure == Structure.RIGID;
        boolean hanging = structure == Structure.PORTAL || structure == Structure.TUNNEL;
        boolean mast = structure == Structure.MAST;
        Map<String, Double> typical = hanging ? TYPICAL_HANGING : structure == Structure.WALL ? TYPICAL_WALL : TYPICAL;
        Measure gauge = measure(source.getPoleGaugeLocation(), 1, "gauge", typical);
        Measure railToBase = measure(source.getRailPoleDistance(), 1, "railToBase", typical);
        // Lo que no es un poste tiene la base por encima del carril: un dato que diga lo contrario se dibuja con lo tipico.
        if (!mast && railToBase.drawn() >= 0) {
            railToBase = railToBase.drawing(typical.getOrDefault("railToBase", TYPICAL.get("railToBase")));
        }
        boolean tunnel = railToBase.drawn() < 0;
        Measure supportHeight = measure(source.getHeightCantileverSupport(), 1, "supportHeight", typical);
        if (supportHeight.assumed() && tunnel) {
            supportHeight = supportHeight.drawing(typical == TYPICAL ? TYPICAL.get("tunnelSupportHeight") : typical.get("supportHeight"));
        }
        double g = gauge.drawn();
        double baseY = -railToBase.drawn();
        double hingeY = baseY + supportHeight.drawn();
        List<CantileverDto> cantilevers = cantileversOf(source);
        List<Arm> arms = new ArrayList<>();
        for (int i = 0; i < cantilevers.size(); i++) {
            arms.add(rigid ? rigidGeometry(cantilevers.get(i), i) : armGeometry(cantilevers.get(i), i, g, hingeY));
        }

        double supportWidth = hanging ? DROP_TUBE_WIDTH : POLE_WIDTH;
        double highest = rigid
                ? DoubleStream.concat(DoubleStream.of(TYPICAL.get("cwHeight") + RIGID_RAIL_HEIGHT + RIGID_INSULATOR),
                arms.stream().mapToDouble(arm -> arm.rigid().barY())).max().orElseThrow()
                : DoubleStream.concat(DoubleStream.of(hingeY, TYPICAL.get("cwHeight") + TYPICAL.get("systemHeight")),
                arms.stream().mapToDouble(arm -> arm.upperHinge().y())).max().orElse(hingeY);
        // De donde cuelga: el dintel o la clave de la boveda, por encima de todo lo demas.
        double structureY = highest + (rigid ? RIGID_ROD : hanging ? 500 : 400);
        double overhead = structure == Structure.PORTAL ? BEAM_DEPTH : structure == Structure.TUNNEL || rigid ? VAULT_DEPTH : 0;
        double topY = structureY;
        double groundY = -800;
        double foundationBottom = mast && !tunnel ? Math.min(groundY, baseY - FOUNDATION_DEPTH) : groundY;
        double[] xs = DoubleStream.concat(DoubleStream.of(2600, RAIL_HALF + 600), rigid
                ? DoubleStream.concat(DoubleStream.of(-2600),
                arms.stream().flatMapToDouble(arm -> DoubleStream.of(arm.rigid().barX1() - 300, arm.rigid().barX2() + 300)))
                : DoubleStream.concat(DoubleStream.of(-g - supportWidth - (mast && !tunnel ? FOUNDATION_HALF : 200)),
                arms.stream().flatMapToDouble(arm -> DoubleStream.of(arm.registrationTo().x(), arm.bracketEnd().x(),
                        arm.messenger().x() + 200)))).toArray();
        double geoLeft = Arrays.stream(xs).min().orElseThrow() - 200;
        double geoRight = Arrays.stream(xs).max().orElseThrow() + 200;
        double geoBottom = foundationBottom - 150;
        double geoTop = topY + overhead + 150;
        double k = Math.min(TARGET_HEIGHT / (geoTop - geoBottom), TARGET_WIDTH / (geoRight - geoLeft));
        if (rigid) {
            arms.replaceAll(arm -> withRods(arm, structureY, geoLeft, geoRight));
        }
        // El tubo de un pendolon, de su base al dintel o a la boveda.
        Tube tube = !hanging ? null : new Tube(-g - DROP_TUBE_WIDTH, -g, baseY,
                structure == Structure.TUNNEL ? vaultY(-g - DROP_TUBE_WIDTH / 2, structureY, geoLeft, geoRight) : structureY);

        // Las columnas de las cotas verticales: dos a la izquierda (las del poste) y una por mensula a la derecha.
        List<Planned> leftDims = new ArrayList<>();
        // La catenaria rigida no tiene poste: ni su distancia, ni su base, ni la altura de su mensula.
        if (!rigid && !railToBase.assumed() && railToBase.value() != 0) {
            leftDims.add(new Planned("railToBase", 0, baseY, measureText(source.getRailPoleDistance(), "mm"),
                    "Desnivel de la cabeza del carril a la base del soporte", -RAIL_HALF, -g - supportWidth, null));
        }
        if (!rigid && !supportHeight.assumed()) {
            leftDims.add(new Planned("supportHeight", baseY, hingeY, measureText(source.getHeightCantileverSupport(), "mm"),
                    "Altura del soporte de la mensula, desde su base", -g - supportWidth, -g - supportWidth, null));
        }
        List<Double> leftWidths = leftDims.stream().map(dim -> columnWidth(List.of(dim.text()))).toList();
        List<List<Planned>> rightDims = new ArrayList<>();
        for (Arm arm : arms) {
            List<Planned> dims = new ArrayList<>();
            int n = arm.index() + 1;
            if (!arm.cw().assumed()) {
                dims.add(new Planned("cwHeight-" + arm.index(), 0, arm.contact().y(), measureText(arm.cantilever().getCwHeight(), "m"),
                        arm.isRigid() ? "Altura del hilo de contacto " + n : "Altura del hilo de contacto de la mensula " + n,
                        RAIL_HALF, arm.contact().x(), arm.color()));
            }
            if (!arm.isRigid() && !arm.system().assumed()) {
                dims.add(new Planned("systemHeight-" + arm.index(), arm.contact().y(), arm.messenger().y(),
                        measureText(arm.cantilever().getCatenaryHeight(), "m"), "Altura del sistema de la mensula " + n,
                        arm.contact().x(), arm.messenger().x(), arm.color()));
            }
            rightDims.add(dims);
        }
        List<Double> rightWidths = rightDims.stream()
                .map(dims -> dims.isEmpty() ? 0.0 : columnWidth(dims.stream().map(Planned::text).toList())).toList();

        double leftSpace = leftWidths.stream().mapToDouble(Double::doubleValue).sum();
        double originX = PAD + leftSpace;
        double geoWidth = (geoRight - geoLeft) * k;
        // Sin desplazar todavia: el desplazamiento sale de lo que ocupan los textos.
        Layout raw = new Layout(0, 0, k, originX, geoLeft, geoTop, 0, tunnel, gauge, railToBase, supportHeight, baseY, hingeY, topY,
                groundY, foundationBottom, arms, List.of(), List.of(), List.of(), structure, structureY, geoRight, tube);

        // Las cotas de abajo, cada una en su fila: la distancia del eje al poste y el descentramiento de cada mensula.
        List<Planned> bottomDims = new ArrayList<>();
        if (!rigid && !gauge.assumed()) {
            bottomDims.add(new Planned("gauge", -g, 0, measureText(source.getPoleGaugeLocation(), "mm"),
                    "Distancia del eje de la via a la cara del poste", 0, 0, null));
        }
        for (Arm arm : arms) {
            if (!arm.stagger().assumed()) {
                bottomDims.add(new Planned("stagger-" + arm.index(), 0, arm.contact().x(), measureText(arm.cantilever().getStagger(), "cm"),
                        arm.isRigid() ? "Descentramiento del hilo " + (arm.index() + 1) + " respecto al eje de la via"
                                : "Descentramiento de la mensula " + (arm.index() + 1) + " (negativo, hacia el poste)", 0, 0, arm.color()));
            }
        }

        List<Label> texts = new ArrayList<>();
        List<Dimension> dimensions = new ArrayList<>();
        // Columnas de la izquierda, de la mas cercana al poste hacia fuera.
        double leftEdge = raw.x(-g - supportWidth) - 6;
        for (int i = 0; i < leftDims.size(); i++) {
            Planned dim = leftDims.get(i);
            double lineX = leftEdge - 6;
            double y1 = raw.y(dim.from());
            double y2 = raw.y(dim.to());
            Label label = new Label(lineX - 4, (y1 + y2) / 2 + FONT / 3.0, dim.text(), "end", null);
            dimensions.add(new Dimension(dim.key(), true, dim.title(), dim.text(), null, new Line(lineX, y1, lineX, y2), label,
                    List.of(new Line(raw.x(dim.fromX()), y1, lineX, y1), new Line(raw.x(dim.toX()), y2, lineX, y2))));
            texts.add(label);
            leftEdge -= leftWidths.get(i);
        }
        double rightEdge = originX + geoWidth;
        for (int i = 0; i < rightDims.size(); i++) {
            List<Planned> dims = rightDims.get(i);
            if (dims.isEmpty()) {
                continue;
            }
            double lineX = rightEdge + 6;
            for (Planned dim : dims) {
                double y1 = raw.y(dim.from());
                double y2 = raw.y(dim.to());
                Label label = new Label(lineX + 4, (y1 + y2) / 2 + FONT / 3.0, dim.text(), "start", dim.color());
                dimensions.add(new Dimension(dim.key(), true, dim.title(), dim.text(), dim.color(), new Line(lineX, y1, lineX, y2), label,
                        List.of(new Line(raw.x(dim.fromX()), y1, lineX, y1), new Line(raw.x(dim.toX()), y2, lineX, y2))));
                texts.add(label);
            }
            rightEdge += rightWidths.get(i);
        }
        double lanesTop = raw.y(geoBottom) + 8;
        for (int i = 0; i < bottomDims.size(); i++) {
            Planned dim = bottomDims.get(i);
            double y = lanesTop + i * LANE + LANE / 2.0;
            double x1 = raw.x(dim.from());
            double x2 = raw.x(dim.to());
            double width = textWidth(dim.text());
            double left = Math.min(x1, x2);
            double right = Math.max(x1, x2);
            // Dentro de la cota si cabe; si no, por fuera, del lado de su punta.
            Label label;
            if (right - left >= width + 8) {
                label = new Label((left + right) / 2, y - 4, dim.text(), "middle", dim.color());
            } else if (dim.to() >= dim.from()) {
                label = new Label(right + 5, y + FONT / 3.0, dim.text(), "start", dim.color());
            } else {
                label = new Label(left - 5, y + FONT / 3.0, dim.text(), "end", dim.color());
            }
            // Las lineas de referencia bajan desde el pie de lo dibujado hasta la fila de la cota.
            double top = raw.y(geoBottom + 150);
            dimensions.add(new Dimension(dim.key(), false, dim.title(), dim.text(), dim.color(), new Line(x1, y, x2, y), label,
                    List.of(new Line(x1, top, x1, y), new Line(x2, top, x2, y))));
            texts.add(label);
        }

        // Los numeros de las mensulas, bajo el hilo de cada una, apartados para que no se toquen.
        List<Badge> badges = arms.size() < 2 ? List.of() : spreadBadges(arms.stream()
                .map(arm -> new Badge(arm.index(), raw.x(arm.contact().x()), raw.y(arm.contact().y()) + 18, arm.color())).toList());

        // El lienzo abarca la geometria, las columnas y todos los textos, con su margen.
        List<Box> boxes = texts.stream().map(ProfileDrawing::box).toList();
        double minLeft = Math.min(PAD, boxes.stream().mapToDouble(Box::left).min().orElse(PAD));
        double shift = PAD - minLeft;
        double right = DoubleStream.of(rightEdge, originX + geoWidth,
                boxes.stream().mapToDouble(Box::right).max().orElse(0),
                badges.stream().mapToDouble(badge -> badge.x() + BADGE_R).max().orElse(0)).max().orElseThrow();
        int width = (int) Math.ceil(right + shift + PAD);
        int height = (int) Math.ceil(lanesTop + bottomDims.size() * LANE + PAD);

        return new Layout(width, height, k, originX, geoLeft, geoTop, shift, tunnel, gauge, railToBase, supportHeight, baseY, hingeY,
                topY, groundY, foundationBottom, List.copyOf(arms),
                dimensions.stream().map(dim -> dim.shifted(shift)).toList(),
                texts.stream().map(label -> label.shifted(shift)).toList(),
                badges.stream().map(badge -> new Badge(badge.index(), badge.x() + shift, badge.y(), badge.color())).toList(),
                structure, structureY, geoRight, tube);
    }

    private static double columnWidth(List<String> texts) {
        return Math.ceil(texts.stream().mapToDouble(ProfileDrawing::textWidth).max().orElse(0) + 14);
    }

    /** La caja de un texto en px. */
    public static Box box(Label label) {
        double width = textWidth(label.text());
        double left = "end".equals(label.anchor()) ? label.x() - width : "middle".equals(label.anchor()) ? label.x() - width / 2 : label.x();
        return new Box(left, left + width, label.y() - FONT, label.y() + 3);
    }

    /** Los numeros de las mensulas, de izquierda a derecha, separados al menos su diametro y un poco. */
    public static List<Badge> spreadBadges(List<Badge> badges) {
        List<Badge> sorted = new ArrayList<>(badges);
        sorted.sort(Comparator.comparingDouble(Badge::x).thenComparingInt(Badge::index));
        double minGap = BADGE_R * 2 + 4;
        for (int i = 1; i < sorted.size(); i++) {
            Badge badge = sorted.get(i);
            sorted.set(i, new Badge(badge.index(), Math.max(badge.x(), sorted.get(i - 1).x() + minGap), badge.y(), badge.color()));
        }
        sorted.sort(Comparator.comparingInt(Badge::index));
        return sorted;
    }

    /**
     * El SVG entero, listo para {@code innerHTML}: ocupa el ancho de su caja y conserva la proporcion, sin encogerse por
     * debajo de {@link #MIN_SCALE} ni crecer por encima de 1,4 veces su tamano. Cada pieza lleva su detalle en un
     * {@code <title>}.
     */
    public static String svg(ProfileDto profile) {
        Layout layout = layout(profile);
        ProfileDto source = profile == null ? new ProfileDto() : profile;
        int width = layout.width();
        int height = layout.height();
        double k = layout.k();
        String hatch = "profile-hatch-" + (source.getId() == null ? "new" : source.getId());
        String name = source.getProfileId() == null ? "" : source.getProfileId();
        StringBuilder out = new StringBuilder(8192);
        out.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"100%\" viewBox=\"0 0 ").append(width).append(' ').append(height)
                .append("\" style=\"display:block;min-width:").append(Math.round(width * MIN_SCALE)).append("px;max-width:")
                .append(Math.round(width * 1.4)).append("px;height:auto;margin:0 auto\" data-width=\"").append(width)
                .append("\" data-height=\"").append(height).append("\" role=\"img\" aria-label=\"")
                .append(esc(("Seccion del perfil " + name).trim())).append("\">");
        out.append("<style>"
                + "text{font-family:" + Brand.FONT_FAMILY + ";" + HALO + "}"
                + ".ballast{fill:#e7e2d9;stroke:#a8a29e;stroke-width:1}"
                + ".sleeper{fill:#adb5bd}"
                + ".rail{fill:#495057}"
                + ".axis{stroke:#78909c;stroke-width:1;stroke-dasharray:10 3 2 3}"
                + ".ground{stroke:#8d6e63;stroke-width:1.2}"
                + ".foundation{fill:#eceff1;stroke:#546e7a;stroke-width:1.2}"
                + ".pole{fill:#90a4ae;stroke:#37474f;stroke-width:1.2}"
                + ".wall{stroke:#546e7a;stroke-width:1.2}"
                + ".plate{fill:#78909c;stroke:#37474f;stroke-width:1}"
                + ".structure{fill:#fff;stroke:#546e7a;stroke-width:1.2;stroke-linejoin:round}"
                + ".lattice{fill:none;stroke:#546e7a;stroke-width:1}"
                + ".rod{stroke:#546e7a;stroke-width:1.4;stroke-linecap:round}"
                + ".bar{fill:#90a4ae;stroke:#37474f;stroke-width:1}"
                + ".insulator{stroke:#6d4c41;stroke-width:2;stroke-linecap:round}"
                + ".badge{font-size:10px;font-weight:700;fill:#fff;stroke:none}"
                + "</style>");
        out.append("<defs><pattern id=\"").append(hatch).append("\" width=\"6\" height=\"6\" patternUnits=\"userSpaceOnUse\" ")
                .append("patternTransform=\"rotate(45)\"><line x1=\"0\" y1=\"0\" x2=\"0\" y2=\"6\" stroke=\"#90a4ae\" stroke-width=\"1.2\"/>")
                .append("</pattern></defs>");

        // La via: el balasto, una traviesa y los dos carriles.
        out.append("<g data-kind=\"track\"><title>Via: los dos carriles, las traviesas y el balasto</title>");
        out.append("<polygon class=\"ballast\" points=\"")
                .append(Stream.of(new double[]{-1700, -330}, new double[]{1700, -330}, new double[]{2600, -800}, new double[]{-2600, -800})
                        .map(point -> fmt(layout.x(point[0])) + "," + fmt(layout.y(point[1]))).collect(Collectors.joining(" ")))
                .append("\"/>");
        rect(out, "sleeper", null, layout.x(-1300), layout.y(-150), 2600 * k, 180 * k);
        for (double x : new double[]{-RAIL_HALF, RAIL_HALF}) {
            rect(out, "rail", null, layout.x(x) - 35 * k, layout.y(0), Math.max(2, 70 * k), 150 * k);
        }
        out.append("</g>");
        out.append("<line class=\"axis\" x1=\"").append(fmt(layout.x(0))).append("\" y1=\"").append(fmt(layout.y(-800)))
                .append("\" x2=\"").append(fmt(layout.x(0))).append("\" y2=\"").append(fmt(layout.y(layout.topY())))
                .append("\"><title>Eje de la via</title></line>");

        pole(out, layout, hatch);
        for (Arm arm : layout.arms()) {
            if (arm.isRigid()) {
                rigidSupport(out, layout, arm);
            } else {
                cantilever(out, layout, arm);
            }
        }
        for (Dimension dim : layout.dimensions()) {
            dimension(out, dim);
        }
        for (Badge badge : layout.badges()) {
            out.append("<g data-kind=\"badge\"><title>Mensula ").append(badge.index() + 1).append("</title>")
                    .append("<circle cx=\"").append(fmt(badge.x())).append("\" cy=\"").append(fmt(badge.y())).append("\" r=\"").append(BADGE_R)
                    .append("\" fill=\"").append(badge.color()).append("\"/>")
                    .append("<text class=\"badge\" x=\"").append(fmt(badge.x())).append("\" y=\"").append(fmt(badge.y() + 3.5))
                    .append("\" font-size=\"10\" text-anchor=\"middle\">").append(badge.index() + 1).append("</text></g>");
        }
        out.append("</svg>");
        return out.toString();
    }

    /** La boveda de un tunel: una banda rayada sobre su intrados, de borde a borde del dibujo. */
    private static void vault(StringBuilder out, Layout layout, String hatch) {
        int steps = 24;
        List<String> inner = new ArrayList<>();
        List<String> outer = new ArrayList<>();
        for (int i = 0; i <= steps; i++) {
            double x = layout.geoLeft() + (double) i / steps * (layout.geoRight() - layout.geoLeft());
            inner.add(fmt(layout.x(x)) + "," + fmt(layout.y(layout.vaultY(x))));
            outer.add(0, fmt(layout.x(x)) + "," + fmt(layout.y(layout.vaultY(x) + VAULT_DEPTH)));
        }
        String band = String.join(" ", inner) + " " + String.join(" ", outer);
        out.append("<g data-kind=\"vault\"><title>Boveda del tunel</title>")
                .append("<polygon points=\"").append(band).append("\" fill=\"#fff\"/>")
                .append("<polygon points=\"").append(band).append("\" fill=\"url(#").append(hatch).append(")\"/>")
                .append("<polyline class=\"wall\" fill=\"none\" points=\"").append(String.join(" ", inner)).append("\"/></g>");
    }

    /** El dintel de un portico: una celosia, de borde a borde del dibujo. */
    private static void beam(StringBuilder out, Layout layout) {
        double left = layout.x(layout.geoLeft());
        double right = layout.x(layout.geoRight());
        double bottom = layout.y(layout.structureY());
        double top = layout.y(layout.structureY() + BEAM_DEPTH);
        int bays = (int) Math.max(4, Math.round((right - left) / Math.max(8, bottom - top)));
        double step = (right - left) / bays;
        List<String> zigzag = new ArrayList<>();
        for (int i = 0; i <= bays; i++) {
            zigzag.add(fmt(left + i * step) + "," + fmt(i % 2 == 0 ? bottom : top));
        }
        out.append("<g data-kind=\"beam\"><title>Dintel del portico</title>");
        rect(out, "structure", null, left, top, right - left, bottom - top);
        out.append("<polyline class=\"lattice\" points=\"").append(String.join(" ", zigzag)).append("\"/></g>");
    }

    /**
     * Lo que sujeta la catenaria: el poste (un mastil con su macizo), el pendolon que cuelga del dintel de un portico o
     * de la boveda de un tunel, el muro con su soporte o, en catenaria rigida, solo la boveda (el soporte va con cada
     * hilo).
     */
    private static void pole(StringBuilder out, Layout layout, String hatch) {
        double g = layout.gauge().drawn();
        double k = layout.k();
        boolean assumed = layout.gauge().assumed() || layout.railToBase().assumed() || layout.supportHeight().assumed();
        if (layout.structure() == Structure.RIGID) {
            out.append("<g data-kind=\"support\" data-support=\"rigid\"><title>Catenaria rigida: colgada de la boveda, sin poste ni mensula</title>");
            vault(out, layout, hatch);
            out.append("</g>");
            return;
        }
        Tube tube = layout.tube();
        if (tube != null) {
            boolean overhead = layout.structure() == Structure.TUNNEL;
            out.append("<g data-kind=\"support\" data-support=\"").append(overhead ? "tunnel-drop" : "portal-drop").append("\"><title>")
                    .append(overhead ? "Pendolon colgado de la boveda del tunel" : "Pendolon colgado del dintel del portico").append("</title>");
            rect(out, "pole", assumed ? "stroke-dasharray=\"5 3\"" : null, layout.x(tube.x1()), layout.y(tube.to()),
                    Math.max(3, (tube.x2() - tube.x1()) * k), layout.y(tube.from()) - layout.y(tube.to()));
            if (overhead) {
                vault(out, layout, hatch);
            } else {
                beam(out, layout);
            }
            rect(out, "plate", null, layout.x(tube.x1() - 120), layout.y(tube.to()) - 1, Math.max(5, (tube.x2() - tube.x1() + 240) * k),
                    Math.max(3, 70 * k));
            out.append("</g>");
            return;
        }
        if (layout.tunnel()) {
            out.append("<g data-kind=\"support\" data-support=\"tunnel\"><title>Soporte atornillado a un muro, por encima del carril</title>");
            out.append("<rect x=\"").append(fmt(layout.x(-g - 400))).append("\" y=\"").append(fmt(layout.y(layout.topY())))
                    .append("\" width=\"").append(fmt(400 * k)).append("\" height=\"")
                    .append(fmt(layout.y(layout.foundationBottom()) - layout.y(layout.topY()))).append("\" fill=\"url(#").append(hatch).append(")\"/>");
            out.append("<line class=\"wall\" x1=\"").append(fmt(layout.x(-g))).append("\" y1=\"").append(fmt(layout.y(layout.topY())))
                    .append("\" x2=\"").append(fmt(layout.x(-g))).append("\" y2=\"").append(fmt(layout.y(layout.foundationBottom()))).append("\"/>");
            rect(out, "plate", assumed ? "stroke-dasharray=\"4 3\"" : null, layout.x(-g), layout.y(layout.hingeY()), Math.max(3, 120 * k),
                    Math.max(3, (layout.hingeY() - layout.baseY()) * k));
            out.append("</g>");
            return;
        }
        out.append("<g data-kind=\"support\" data-support=\"mast\"><title>Poste y su macizo</title>");
        out.append("<line class=\"ground\" x1=\"").append(fmt(layout.x(-g - 900))).append("\" y1=\"").append(fmt(layout.y(layout.baseY())))
                .append("\" x2=\"").append(fmt(layout.x(-1800))).append("\" y2=\"").append(fmt(layout.y(layout.baseY()))).append("\"/>");
        rect(out, "foundation", null, layout.x(-g - 150 - FOUNDATION_HALF), layout.y(layout.baseY()), 2 * FOUNDATION_HALF * k, FOUNDATION_DEPTH * k);
        rect(out, "pole", assumed ? "stroke-dasharray=\"5 3\"" : null, layout.x(-g - 300), layout.y(layout.topY()), 300 * k,
                layout.y(layout.baseY()) - layout.y(layout.topY()));
        out.append("</g>");
    }

    /** Una mensula: el tubo, el tirante, el tubo de atirantado, su pendola, el brazo y los dos hilos. */
    private static void cantilever(StringBuilder out, Layout layout, Arm arm) {
        String color = arm.color();
        CantileverDto cantilever = arm.cantilever();
        boolean assumed = arm.cw().assumed() || arm.system().assumed();
        String type = cantilever.getCantileverType() == null ? null : cantilever.getCantileverType().code();
        out.append("<g data-kind=\"cantilever\" data-index=\"").append(arm.index()).append("\"><title>")
                .append(esc(join(" · ", "Mensula " + (arm.index() + 1), type))).append("</title>");
        segment(out, layout, arm.hinge(), arm.bracketEnd(), color, assumed, 2.4);
        segment(out, layout, arm.upperHinge(), arm.stayEnd(), color, assumed, 1.6);
        segment(out, layout, arm.registrationFrom(), arm.registrationTo(), color, assumed || arm.stagger().assumed(), 2);
        if (arm.dropper() != null) {
            segment(out, layout, new Point(arm.dropper().x(), arm.dropper().from()), new Point(arm.dropper().x(), arm.dropper().to()),
                    color, assumed, 1.2);
        }
        SteadyArmDto steadyArm = cantilever.getSteadyArm();
        String steadyArmTitle = arm.withSteadyArm()
                ? join(" · ", "Brazo de atirantado", steadyArm.getSteadyArmType() == null ? null : steadyArm.getSteadyArmType().code(),
                steadyArm.getLength() == null || steadyArm.getLength() == 0 ? null : steadyArm.getLength() + " mm")
                : "Sin brazo de atirantado";
        out.append("<g data-kind=\"steady-arm\"><title>").append(esc(steadyArmTitle)).append("</title>");
        segment(out, layout, arm.root(), arm.contact(), color, arm.withSteadyArm() && arm.length().assumed(), 2.4);
        out.append("</g>");
        for (Point point : List.of(arm.hinge(), arm.upperHinge(), arm.registrationFrom())) {
            out.append("<circle cx=\"").append(fmt(layout.x(point.x()))).append("\" cy=\"").append(fmt(layout.y(point.y())))
                    .append("\" r=\"2.5\" fill=\"#fff\" stroke=\"").append(color).append("\" stroke-width=\"1.4\"/>");
        }
        out.append("<g data-kind=\"messenger\"><title>Sustentador</title><circle cx=\"").append(fmt(layout.x(arm.messenger().x())))
                .append("\" cy=\"").append(fmt(layout.y(arm.messenger().y()))).append("\" r=\"4.5\" fill=\"").append(color).append("\"/></g>");
        out.append("<g data-kind=\"contact-wire\"><title>Hilo de contacto</title><circle cx=\"").append(fmt(layout.x(arm.contact().x())))
                .append("\" cy=\"").append(fmt(layout.y(arm.contact().y()))).append("\" r=\"4\" fill=\"#fff\" stroke=\"").append(color)
                .append("\" stroke-width=\"2\"/></g>");
        out.append("</g>");
    }

    /**
     * El soporte de catenaria rigida de un hilo: las dos varillas que cuelgan de la boveda, el travesano, el aislador y
     * el carril conductor, con el hilo de contacto en su boca. Sin sustentador.
     */
    private static void rigidSupport(StringBuilder out, Layout layout, Arm arm) {
        String color = arm.color();
        Rigid rigid = arm.rigid();
        double k = layout.k();
        boolean assumed = arm.cw().assumed();
        String dash = assumed ? "stroke-dasharray=\"5 3\"" : null;
        String type = arm.cantilever().getCantileverType() == null ? null : arm.cantilever().getCantileverType().code();
        double x = layout.x(arm.contact().x());
        double insulatorTop = layout.y(rigid.barY());
        double insulatorBottom = layout.y(rigid.railTop());
        double railWidth = Math.max(7, RIGID_RAIL_WIDTH * k);
        out.append("<g data-kind=\"rigid-support\" data-index=\"").append(arm.index()).append("\"><title>")
                .append(esc(join(" · ", "Soporte de catenaria rigida " + (arm.index() + 1), type))).append("</title>");
        for (Rod rod : rigid.rods()) {
            out.append("<line class=\"rod\"");
            if (assumed) {
                out.append(' ').append(dash);
            }
            coordinates(out, new Line(layout.x(rod.x()), layout.y(rod.to()), layout.x(rod.x()), layout.y(rod.from())));
            out.append("/>");
        }
        rect(out, "bar", dash, layout.x(rigid.barX1()), layout.y(rigid.barY() + RIGID_BAR_DEPTH), (rigid.barX2() - rigid.barX1()) * k,
                Math.max(3, RIGID_BAR_DEPTH * k));
        out.append("<g data-kind=\"insulator\"><title>Aislador</title><line class=\"insulator\" stroke-width=\"1.4\"");
        coordinates(out, new Line(x, insulatorTop, x, insulatorBottom));
        out.append("/>");
        for (double t : new double[]{0.25, 0.5, 0.75}) {
            double y = insulatorTop + t * (insulatorBottom - insulatorTop);
            out.append("<line class=\"insulator\"");
            coordinates(out, new Line(x - 6, y, x + 6, y));
            out.append("/>");
        }
        out.append("</g>");
        out.append("<g data-kind=\"conductor-rail\"><title>Carril conductor</title><rect x=\"").append(fmt(x - railWidth / 2)).append("\" y=\"")
                .append(fmt(insulatorBottom)).append("\" width=\"").append(fmt(railWidth)).append("\" height=\"")
                .append(fmt(Math.max(11, RIGID_RAIL_HEIGHT * k))).append("\" fill=\"").append(color).append("\" fill-opacity=\"")
                .append(assumed ? "0.35" : "0.9").append("\" stroke=\"").append(color).append("\" stroke-width=\"1\"")
                .append(assumed ? " " + dash : "").append("/></g>");
        out.append("<g data-kind=\"contact-wire\"><title>Hilo de contacto</title><circle cx=\"").append(fmt(x))
                .append("\" cy=\"").append(fmt(layout.y(arm.contact().y()))).append("\" r=\"3.5\" fill=\"#fff\" stroke=\"").append(color)
                .append("\" stroke-width=\"2\"/></g>");
        out.append("</g>");
    }

    /** Una cota: su linea con dos topes, sus lineas de referencia y su texto. */
    private static void dimension(StringBuilder out, Dimension dim) {
        String color = dim.color() == null ? "#37474f" : dim.color();
        out.append("<g data-kind=\"dimension\" data-dim=\"").append(esc(dim.key())).append("\"><title>")
                .append(esc(dim.title() + ": " + dim.text())).append("</title>");
        for (Line line : dim.extensions()) {
            out.append("<line stroke=\"").append(color).append("\" stroke-width=\"0.6\" stroke-dasharray=\"2 3\" opacity=\"0.7\"");
            coordinates(out, line);
            out.append("/>");
        }
        Line line = dim.line();
        plain(out, color, line);
        if (dim.vertical()) {
            plain(out, color, new Line(line.x1() - 4, line.y1(), line.x1() + 4, line.y1()));
            plain(out, color, new Line(line.x2() - 4, line.y2(), line.x2() + 4, line.y2()));
        } else {
            plain(out, color, new Line(line.x1(), line.y1() - 4, line.x1(), line.y1() + 4));
            plain(out, color, new Line(line.x2(), line.y2() - 4, line.x2(), line.y2() + 4));
        }
        Label label = dim.label();
        out.append("<text x=\"").append(fmt(label.x())).append("\" y=\"").append(fmt(label.y())).append("\" font-size=\"").append(FONT)
                .append("\" text-anchor=\"").append(label.anchor()).append("\" fill=\"").append(color).append("\">")
                .append(esc(label.text())).append("</text>");
        out.append("</g>");
    }

    private static void plain(StringBuilder out, String color, Line line) {
        out.append("<line stroke=\"").append(color).append("\" stroke-width=\"1\"");
        coordinates(out, line);
        out.append("/>");
    }

    private static void coordinates(StringBuilder out, Line line) {
        out.append(" x1=\"").append(fmt(line.x1())).append("\" y1=\"").append(fmt(line.y1()))
                .append("\" x2=\"").append(fmt(line.x2())).append("\" y2=\"").append(fmt(line.y2())).append('"');
    }

    /** Una pieza de la mensula: continua si sus datos vienen, a trazos si se supone. */
    private static void segment(StringBuilder out, Layout layout, Point from, Point to, String color, boolean assumed, double width) {
        out.append("<line stroke=\"").append(color).append("\" stroke-width=\"").append(fmt(width)).append("\" stroke-linecap=\"round\"");
        if (assumed) {
            out.append(" stroke-dasharray=\"6 4\"");
        }
        coordinates(out, new Line(layout.x(from.x()), layout.y(from.y()), layout.x(to.x()), layout.y(to.y())));
        out.append("/>");
    }

    private static void rect(StringBuilder out, String cls, String attributes, double x, double y, double width, double height) {
        out.append("<rect class=\"").append(cls).append('"');
        if (attributes != null) {
            out.append(' ').append(attributes);
        }
        out.append(" x=\"").append(fmt(x)).append("\" y=\"").append(fmt(y)).append("\" width=\"").append(fmt(width))
                .append("\" height=\"").append(fmt(height)).append("\"/>");
    }

    private static String join(String separator, String... values) {
        return Arrays.stream(values).filter(Objects::nonNull).filter(value -> !value.isBlank()).collect(Collectors.joining(separator));
    }

    private static String fmt(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static String esc(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value, UTF_8);
    }
}
