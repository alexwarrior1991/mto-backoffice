package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.dto.master.KpFormat;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.CantileverArm;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.DisconnectorMark;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.InsulatorMark;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.ProfileNode;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.StationZone;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.SwitchMark;
import com.alejandro.mtobackoffice.ui.master.SchematicOverlay.Kind;
import com.alejandro.mtobackoffice.ui.master.SchematicOverlay.Look;
import com.alejandro.mtobackoffice.ui.support.Brand;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * El esquema de una via en planta, como SVG: la catenaria vista desde arriba, como en el layout del OCS pero sin
 * su detalle. Las mismas cuentas que {@code schematicLayout.js} de mto-frontend, con los mismos numeros.
 *
 * <p>La via va en horizontal, con sus dos carriles, y los postes en el orden en que los manda el servicio, que es
 * el fisico, a la misma distancia ({@link #STEP}) salvo donde sus rotulos piden mas sitio. Los postes van debajo de
 * la via (el maestro no dice a que lado esta cada uno: {@link #sideOf}), con sus mensulas hasta el hilo de contacto,
 * que hace zigzag segun el descentramiento de cada una (en cm; hacia el poste, el negativo). Hacia fuera, sus
 * seccionadores y su bloque: codigo, KP (km+m), tipo, mensulas, seccionamientos, estado y
 * seccionadores, cada dato en su fila ({@link #POLE_ROWS}), con el codigo junto a la via como en el layout y las
 * filas alineadas de poste a poste. Ningun texto pisa a otro:</p>
 * <ul>
 *   <li>dos postes del mismo lado se separan hasta que caben sus bloques, fila a fila;</li>
 *   <li>el vano va entre dos postes, en una fila junto a la via, del lado de los postes;</li>
 *   <li>los aisladores son una doble barra sobre la via, en su KP entre sus vecinos, y su rotulo va al otro lado,
 *   en una fila, dentro de su vano y lo mas cerca de su marca sin pisar al de al lado, con una linea de
 *   llamada;</li>
 *   <li>cada estacion, en su tramo de KP, es una banda sobre la via, con su nombre arriba en una fila propia.</li>
 * </ul>
 *
 * <p>La letra es monoespaciada (JetBrains Mono), asi que el ancho de un texto se sabe por sus caracteres, y cada
 * {@code <text>} lleva su {@code font-size} y su {@code text-anchor} como atributos. Aqui no se ordena, suma ni
 * interpreta nada del servicio: si el dibujo necesita otro dato, se anade a la proyeccion en mto-configuration.
 * Todo texto del servicio se escapa antes de entrar en el SVG ({@code Svg} lo vuelca en {@code innerHTML} tal
 * cual).</p>
 */
public final class SchematicDrawing {

    /** La distancia minima entre dos postes, en px: la de siempre, si sus rotulos caben. */
    public static final int STEP = 120;
    /** El margen minimo a cada lado del primer y del ultimo poste. */
    public static final int MARGIN = 60;
    public static final int MIN_WIDTH = 480;
    /** El blanco minimo entre dos textos. */
    public static final int GAP = 10;
    /** El ancho de un caracter de la letra del dibujo, en ems: la de JetBrains Mono, monoespaciada. */
    public static final double CHAR_EM = 0.6;
    /** Lo que ocupa cada fila de texto, de arriba abajo. */
    public static final int LINE = 13;
    /** La altura del nombre de la via, arriba a la izquierda, y donde empieza el dibujo debajo. */
    public static final int TITLE_Y = 16;
    public static final int TOP = 26;
    /** Lo que ocupa cada fila de estaciones: su nombre y su llave. */
    public static final int LANE = 28;
    /** Lo que ocupa la via a cada lado de su eje: los carriles, el zigzag del hilo y la doble barra de un aislador. */
    public static final int CORE = 16;
    /** La mitad del ancho de via, entre carril y carril. */
    public static final int RAIL = 3;
    /**
     * Cuantos cm de descentramiento son un px, y lo mas que se aparta el hilo del eje: los ±35 cm de siempre son unos
     * 12 px, y el zigzag se ve.
     */
    public static final int STAGGER_CM_PER_PX = 3;
    public static final int STAGGER_MAX = 12;
    /** Lo que se separan dos mensulas de un mismo poste, que van en paralelo. */
    public static final int ARM_SPACING = 5;
    /** La mitad del cuadrado de un poste (su macizo). */
    public static final int POLE_HALF = 7;
    /** Lo que ocupa cada seccionador de un poste, hacia fuera, y la mitad de su ancho. */
    public static final int DISCONNECTOR_STEP = 16;
    public static final int DISCONNECTOR_HALF = 12;
    /** La mitad de la doble barra de un aislador, de un lado a otro de la via. */
    public static final int INSULATOR_HALF = 13;
    /** Lo que deja el rotulo de un aislador a las mensulas de su vano. */
    public static final int LABEL_MARGIN = 10;
    /** La mitad de la banda de una estacion de la que solo se sabe un KP. */
    public static final int ZONE_HALF = 24;
    /**
     * La rama de un aislador que no es en via (una conexion de vias): sale de la via en la aguja de esta via y sube en
     * diagonal hacia la otra, hacia el lado de los rotulos, hasta {@code BRANCH_RISE} del eje; si sus agujas no dicen
     * donde, tiene {@code BRANCH_RUN} de ancho. El aislador son dos trazos que la cortan, de {@code BRANCH_MARK} a cada
     * lado y a {@code BRANCH_GAP} uno de otro. Como en mto-frontend.
     */
    public static final int BRANCH_RISE = 40;
    public static final int BRANCH_RUN = 44;
    public static final int BRANCH_MARK = 6;
    public static final int BRANCH_GAP = 5;
    /**
     * Las tres medidas, en m, con las que se sabe si un KP es de la via dibujada (las de {@code TrackSchematicService} de
     * mto-configuration): un tramo de mas de {@code JUMP_SPAN} entre dos postes seguidos es un cambio de kilometracion y
     * no contiene nada; lo que no cae en un vano es de la via a {@code NEAR_END} como mucho de su primer o su ultimo
     * poste; y un aislador esta a {@code SWITCH_REACH} como mucho de su aguja en la via: mas lejos, su KP es de otra
     * kilometracion. Como en mto-frontend.
     */
    public static final BigDecimal JUMP_SPAN = new BigDecimal("1000");
    public static final BigDecimal NEAR_END = new BigDecimal("500");
    public static final BigDecimal SWITCH_REACH = new BigDecimal("300");
    public static final int DISCONNECTOR_FONT = 10;
    public static final int SPAN_FONT = 10;
    public static final int LABEL_FONT = 10;
    public static final int STATION_FONT = 11;
    /** Las escalas del dibujo en su ventana, de menos a mas; la de partida es el tamano real (1). */
    public static final List<Double> ZOOMS = List.of(0.5, 0.75, 1.0, 1.25, 1.5, 2.0);
    /** La escala que ajusta el dibujo al ancho de su caja. */
    public static final double FIT = 0;

    /** El lado de la via de un poste: arriba, a la izquierda segun crece el KP; abajo, a la derecha. */
    public enum Side {
        TOP, BOTTOM;

        public Side opposite() {
            return this == TOP ? BOTTOM : TOP;
        }

        /** {@code top} o {@code bottom}, como en mto-frontend. */
        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** Una fila del bloque de cada poste: su clave, su letra y lo que dice de cada poste. */
    public record PoleRow(String key, int font, Function<ProfileNode, String> text) {
    }

    /** Las filas del bloque de cada poste, de la via hacia fuera: cada dato en la suya, alineada con la de los demas postes. */
    public static final List<PoleRow> POLE_ROWS = List.of(
            new PoleRow("code", 12, ProfileNode::code),
            new PoleRow("kp", 11, profile -> kpLabel(profile.kp())),
            new PoleRow("poleType", 10, ProfileNode::poleType),
            new PoleRow("arms", 10, SchematicDrawing::armsLabel),
            new PoleRow("heights", 10, SchematicDrawing::heightsLabel),
            new PoleRow("staggers", 10, SchematicDrawing::staggersLabel),
            new PoleRow("sectionings", 10, profile -> String.join(", ", profile.sectionings())),
            new PoleRow("status", 10, ProfileNode::profileStatus));

    /**
     * En que vano cae un KP: entre el poste {@code index} y el siguiente, a {@code fraction}; o antes del primero, o
     * despues del ultimo; o fuera de la via ({@code outside}).
     */
    public record Slot(int index, double fraction, boolean before, boolean after, boolean outside) {

        static Slot between(int index, double fraction) {
            return new Slot(index, fraction, false, false, false);
        }

        static final Slot BEFORE = new Slot(-1, 0, true, false, false);
        static final Slot AFTER = new Slot(-1, 0, false, true, false);
        static final Slot OUTSIDE = new Slot(-1, 0, false, false, true);
    }

    /**
     * Donde esta un aislador en la via dibujada: el KP por el que se situa, su vano, su aguja en esta via (o
     * {@code null}) y si es su propio KP ({@code onTrack}) o el de su aguja.
     */
    public record Place(String kp, Slot slot, SwitchMark own, boolean onTrack) {
    }

    /** Una linea del rotulo de un aislador; la primera, su nombre; la de uno que no es de esta via lo dice ({@code outside}). */
    public record LabelLine(String text, boolean name, boolean outside) {

        LabelLine(String text, boolean name) {
            this(text, name, false);
        }
    }

    /** Una fila del bloque de un poste, ya en su sitio. */
    public record RowText(String key, String text, int font, double y) {
    }

    /** Una mensula: sale del cuadrado del poste hacia la via ({@code fromY}) y acaba en el hilo ({@code wireY}). */
    public record PlacedArm(CantileverArm arm, double x, double fromY, double wireY) {
    }

    /** Un seccionador de un poste, a su altura. */
    public record PlacedDisconnector(DisconnectorMark disconnector, double y) {
    }

    /** Un poste en su sitio: su lado, su cuadrado, sus mensulas, sus seccionadores y las filas de su bloque. */
    public record PlacedPole(ProfileNode profile, double x, Side side, double poleY, List<PlacedArm> arms,
                             List<PlacedDisconnector> disconnectors, List<RowText> rows) {
    }

    /** Un tramo del hilo de contacto: el de la primera mensula de cada poste, o el de otra de dos postes seguidos. */
    public record Wire(List<double[]> points, boolean main) {
    }

    /** El vano de un poste hasta el siguiente, en su sitio. */
    public record SpanText(String text, double x, double y) {
    }

    /** Una linea del rotulo de un aislador, en su sitio. */
    public record PlacedLine(String text, boolean name, double y, boolean outside) {
    }

    /**
     * Un aislador: su marca en su KP, su rotulo (sus lineas, en su sitio) y la linea de llamada que los une, {x1, y1, x2,
     * y2}. El de conexion de vias lleva ademas su rama ({@code branch}); el que es en via, {@code null}. El que no es de
     * esta via por su KP ni por sus agujas va detras del ultimo poste ({@code outside}).
     */
    public record PlacedInsulator(InsulatorMark mark, double x, double labelX, double[] leader, List<PlacedLine> lines,
                                  Branch branch, boolean outside) {
    }

    /** La rama de un aislador de conexion, de la via ({@code x1}, {@code y1}) a la otra ({@code x2}, {@code y2}), con los dos trazos del aislador, {x1, y1, x2, y2}. */
    public record Branch(double x1, double y1, double x2, double y2, List<double[]> strokes) {
    }

    /** Donde sale y acaba la rama de un aislador, en x, y en que fraccion de ella va el aislador. */
    public record BranchSpan(double x1, double x2, double t) {
    }

    /** Una estacion: su banda de {@code x1} a {@code x2} y su nombre, en su fila. */
    public record PlacedStation(StationZone zone, double x1, double x2, String text, double labelX, int lane,
                                double labelY, double bracketY) {
    }

    /** El reparto entero del dibujo. */
    public record Layout(double[] xs, List<Side> sides, double trackY, int width, int height, Side labelSide, Side spanSide,
                         List<PlacedPole> poles, List<Wire> wires, List<SpanText> spans, List<PlacedInsulator> insulators,
                         List<PlacedStation> stations, double bandY1, double bandY2) {
    }

    /** Lo que un poste ocupa en una fila de su lado, con su ancho; la clave es la fila, igual para todos los postes del lado. */
    private record Cell(String key, double width, String text, int font, boolean disconnector) {
    }

    /** Lo que hay a un lado de la via, de dentro hacia fuera, como distancias a su eje. */
    private record SideGeometry(Double span, Double label, double pole, List<PoleRow> rows, double block, List<String> slots,
                                double extent) {
    }

    /** Una estacion situada, antes de saber en que fila va su nombre. */
    private record Located(StationZone zone, double x1, double x2, String text, double labelX, double left, double right) {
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
        return kp == null || kp.isBlank() ? "?" : KpFormat.format(kp);
    }

    /** El vano hasta el poste siguiente, «(52.5)», o {@code null} si no se sabe. */
    public static String spanLabel(ProfileNode profile) {
        BigDecimal value = number(profile.span());
        return value == null ? null : "(" + value.stripTrailingZeros().toPlainString() + ")";
    }

    /** Los tipos de las mensulas de un poste, «PT1, PT2»; {@code null} si ninguna dice el suyo. */
    public static String armsLabel(ProfileNode profile) {
        String types = profile.cantilevers().stream().map(CantileverArm::type).filter(Objects::nonNull)
                .filter(type -> !type.isBlank()).collect(Collectors.joining(", "));
        return types.isEmpty() ? null : types;
    }

    /** La altura del hilo de cada mensula de un poste, en m: «Alt. 5.3 m», «Alt. 5.3 / 5.25 m»; {@code null} si ninguna la dice. */
    public static String heightsLabel(ProfileNode profile) {
        return armsMeasure(profile, CantileverArm::cwHeight, "Alt.", "m", BigDecimal::toPlainString);
    }

    /**
     * El descentramiento de cada mensula de un poste, en cm y con su signo (negativo hacia el poste): «Desc. +20 cm»,
     * «Desc. +20 / -20 cm»; {@code null} si ninguna lo dice.
     */
    public static String staggersLabel(ProfileNode profile) {
        return armsMeasure(profile, CantileverArm::stagger, "Desc.", "cm",
                value -> (value.signum() > 0 ? "+" : "") + value.toPlainString());
    }

    private static String armsMeasure(ProfileNode profile, Function<CantileverArm, String> field, String prefix, String unit,
                                      Function<BigDecimal, String> format) {
        List<BigDecimal> values = profile.cantilevers().stream().map(arm -> number(field.apply(arm))).toList();
        if (values.stream().allMatch(Objects::isNull)) {
            return null;
        }
        return prefix + " " + values.stream()
                .map(value -> value == null ? "?" : format.apply(value.signum() == 0 ? BigDecimal.ZERO : value.stripTrailingZeros()))
                .collect(Collectors.joining(" / ")) + " " + unit;
    }

    /** La fila de un seccionador en el bloque: su nombre y, si no es la del poste, la via que maniobra. */
    public static String disconnectorLabel(DisconnectorMark disconnector) {
        String name = disconnector.name() == null || disconnector.name().isBlank() ? "Seccionador" : disconnector.name();
        return join(" · ", name, disconnector.track() == null ? null : "maniobra " + disconnector.track());
    }

    /**
     * El lado de la via de un poste: abajo, todos. El maestro no dice a que lado esta cada uno: {@code railPoleDistance}
     * es el desnivel de la cabeza del carril a la base del soporte, negativo en un tunel (README_API.md §4 bis de
     * mto-configuration), y repartir por su signo ponia arriba los soportes de tunel. El reparto sabe poner postes a los
     * dos lados ({@link #layout(TrackSchematicDto, Function)}); arriba quedan los rotulos de los aisladores. Como
     * {@code sideOf} de mto-frontend.
     */
    public static Side sideOf(ProfileNode profile) {
        return Side.BOTTOM;
    }

    /**
     * Lo que se aparta el hilo del eje en una mensula, en px, hacia el poste: el descentramiento va en cm, negativo hacia
     * el poste (una mensula atirantada) y positivo hacia el otro lado (una empujada).
     */
    public static double staggerOffset(CantileverArm arm) {
        BigDecimal stagger = arm == null ? null : number(arm.stagger());
        return stagger == null ? 0 : Math.max(-STAGGER_MAX, Math.min(STAGGER_MAX, -stagger.doubleValue() / STAGGER_CM_PER_PX));
    }

    /** Donde va la mensula {@code k} de {@code n} de un poste, respecto a su eje: en paralelo, centradas. */
    public static double armOffset(int k, int n) {
        return (k - (n - 1) / 2.0) * ARM_SPACING;
    }

    /**
     * En que vano cae un KP: entre el poste {@code index} y el siguiente, a la distancia proporcional; antes del primero
     * o despues del ultimo, a {@code NEAR_END} como mucho; fuera de esta via; y despues del ultimo sin KP o sin postes.
     * De los vanos que lo contienen vale el mas corto (y de dos iguales, el primero), y uno de mas de {@code JUMP_SPAN}
     * no es un vano: en una via con la kilometracion reiniciada, el salto de un tramo a otro (del 17+967 al -0+077.96
     * en la TRACK 1 del EP11A) lo contendria casi todo. Como {@code insulatorSlot} de mto-frontend.
     */
    public static Slot insulatorSlot(List<ProfileNode> profiles, String kp) {
        BigDecimal value = number(kp);
        if (profiles.isEmpty() || value == null) {
            return Slot.AFTER;
        }
        Slot best = null;
        BigDecimal shortest = null;
        List<BigDecimal> kps = new ArrayList<>();
        for (int i = 0; i < profiles.size(); i++) {
            BigDecimal from = number(profiles.get(i).kp());
            if (from != null) {
                kps.add(from);
            }
            BigDecimal to = i + 1 < profiles.size() ? number(profiles.get(i + 1).kp()) : null;
            if (from == null || to == null) {
                continue;
            }
            BigDecimal length = to.subtract(from).abs();
            if (length.compareTo(JUMP_SPAN) <= 0 && value.compareTo(from.min(to)) >= 0 && value.compareTo(from.max(to)) <= 0
                    && (shortest == null || length.compareTo(shortest) < 0)) {
                shortest = length;
                best = Slot.between(i, from.compareTo(to) == 0 ? 0.5
                        : value.subtract(from).doubleValue() / to.subtract(from).doubleValue());
            }
        }
        if (best != null) {
            return best;
        }
        if (kps.isEmpty()) {
            return Slot.AFTER;
        }
        BigDecimal toFirst = value.subtract(kps.getFirst()).abs();
        BigDecimal toLast = value.subtract(kps.getLast()).abs();
        if (toFirst.compareTo(toLast) <= 0 && toFirst.compareTo(NEAR_END) <= 0) {
            return Slot.BEFORE;
        }
        return toLast.compareTo(NEAR_END) <= 0 ? Slot.AFTER : Slot.OUTSIDE;
    }

    /**
     * Donde esta un aislador en la via dibujada: en su KP si es de esta via y, en una via en la que tiene agujas, esta
     * cerca de una; si no, el de conexion de vias, en su aguja de esta via; y si tampoco, fuera de la via. En una via de
     * estacion con su kilometracion propia, el KP de un aislador y el de su aguja en ella pueden ser los de la via
     * principal: no dicen donde esta y no se dibuja donde caerian. Como {@code insulatorPlace} de mto-frontend.
     */
    public static Place insulatorPlace(InsulatorMark mark, String trackName, List<ProfileNode> profiles) {
        List<SwitchMark> own = mark.switches().stream()
                .filter(aguja -> Objects.equals(aguja.track(), trackName) && number(aguja.kp()) != null
                        && !insulatorSlot(profiles, aguja.kp()).outside())
                .toList();
        Slot slot = insulatorSlot(profiles, mark.kp());
        BigDecimal value = number(mark.kp());
        if (!slot.outside() && value != null && (own.isEmpty()
                || own.stream().anyMatch(aguja -> number(aguja.kp()).subtract(value).abs().compareTo(SWITCH_REACH) <= 0))) {
            return new Place(mark.kp(), slot, own.isEmpty() ? null : own.getFirst(), true);
        }
        if (isBranch(mark) && !own.isEmpty()) {
            return new Place(own.getFirst().kp(), insulatorSlot(profiles, own.getFirst().kp()), own.getFirst(), false);
        }
        return new Place(mark.kp(), Slot.OUTSIDE, null, false);
    }

    /** Donde va lo de ese KP, con los postes en {@code xs}: en su vano, o medio paso fuera del primero o del ultimo. */
    public static double insulatorX(List<ProfileNode> profiles, String kp, double[] xs) {
        Slot slot = insulatorSlot(profiles, kp);
        if (slot.before()) {
            return Math.max(12, xs[0] - STEP / 2.0);
        }
        if (slot.after() || slot.outside()) {
            return (xs.length > 0 ? xs[xs.length - 1] : MARGIN) + STEP / 2.0;
        }
        return xs[slot.index()] + slot.fraction() * (xs[slot.index() + 1] - xs[slot.index()]);
    }

    /** Si un aislador se dibuja como rama: el que no es en via. Uno que no dice como esta instalado sigue sobre la via. */
    public static boolean isBranch(InsulatorMark mark) {
        return mark.installationType() != null && !mark.installationType().isBlank() && !"IN_TRACK".equals(mark.installationType());
    }

    /**
     * La rama de un aislador de conexion de vias, en x: sale de la via en {@code x1} (su aguja en esta via) y acaba en
     * {@code x2} (su aguja en la otra, si su KP es de esta via y esta cerca), y el aislador va en la fraccion {@code t} de
     * ella, la de su KP entre las dos ({@link #insulatorPlace}). Sin una de las dos agujas, la rama es simetrica respecto
     * al aislador; sin ninguna, o tan corta que no se veria, de {@code BRANCH_RUN} centrada en el; y el que no esta en
     * esta via por su KP, en su aguja, sube desde ella. Como {@code insulatorBranch} de mto-frontend.
     */
    public static BranchSpan insulatorBranch(InsulatorMark mark, String trackName, List<ProfileNode> profiles, double[] xs) {
        return insulatorBranch(mark, trackName, profiles, xs, null);
    }

    /**
     * La rama de un aislador con donde va ({@code x}) ya dicho: uno que se reparte antes del primer poste, despues del
     * ultimo o fuera de la via. La rama, de {@code BRANCH_RUN}, se centra en el. Con {@code x} a {@code null}, la de
     * siempre.
     */
    static BranchSpan insulatorBranch(InsulatorMark mark, String trackName, List<ProfileNode> profiles, double[] xs, Double x) {
        if (x != null) {
            return new BranchSpan(x - BRANCH_RUN / 2.0, x + BRANCH_RUN / 2.0, 0.5);
        }
        Place place = insulatorPlace(mark, trackName, profiles);
        Double here = place.onTrack() ? insulatorX(profiles, mark.kp(), xs) : null;
        BigDecimal near = number(place.own() != null ? place.own().kp() : mark.kp());
        SwitchMark other = mark.switches().stream()
                .filter(aguja -> aguja != place.own() && !Objects.equals(aguja.track(), trackName) && number(aguja.kp()) != null
                        && !insulatorSlot(profiles, aguja.kp()).outside() && near != null
                        && number(aguja.kp()).subtract(near).abs().compareTo(SWITCH_REACH) <= 0)
                .findFirst().orElse(null);
        Double x1 = place.own() == null ? null : insulatorX(profiles, place.own().kp(), xs);
        Double x2 = other == null ? null : insulatorX(profiles, other.kp(), xs);
        if (here == null) {
            // En su aguja de esta via: la rama sube desde ella.
            return new BranchSpan(x1, x2 != null && Math.abs(x2 - x1) >= BRANCH_RUN / 2.0 ? x2 : x1 + BRANCH_RUN, 0.5);
        }
        if (x1 != null && x2 == null) {
            x2 = 2 * here - x1;
        } else if (x1 == null && x2 != null) {
            x1 = 2 * here - x2;
        }
        if (x1 == null || Math.abs(x2 - x1) < BRANCH_RUN / 2.0) {
            x1 = here - BRANCH_RUN / 2.0;
            x2 = here + BRANCH_RUN / 2.0;
        }
        return new BranchSpan(x1, x2, Math.max(0.15, Math.min(0.85, (here - x1) / (x2 - x1))));
    }

    /** Las lineas del rotulo de un aislador: su nombre, como esta instalado, la otra via y su estacion, y sus agujas. */
    public static List<LabelLine> insulatorLines(InsulatorMark mark, String trackName) {
        return insulatorLines(mark, trackName, false);
    }

    /** Las de siempre, y la del que no es de esta via por su KP ni por sus agujas, que lo dice con su KP. */
    public static List<LabelLine> insulatorLines(InsulatorMark mark, String trackName, boolean outside) {
        String other = otherTrack(mark, trackName);
        List<LabelLine> lines = new ArrayList<>();
        lines.add(new LabelLine(mark.name() == null || mark.name().isBlank() ? "Aislador" : mark.name(), true));
        addLine(lines, installation(mark.installationType()));
        addLine(lines, join(" · ", other == null ? null : "↔ " + other, mark.station()));
        addLine(lines, mark.switches().stream().map(SchematicDrawing::switchLabel).collect(Collectors.joining(", ")));
        if (outside) {
            lines.add(new LabelLine("Fuera de esta via · KP " + (mark.kp() == null ? "?" : mark.kp()), false, true));
        }
        return List.copyOf(lines);
    }

    /** El nombre de una estacion sobre su banda: «NET · Netanya». */
    public static String stationLabel(StationZone zone) {
        return join(" · ", zone.name(), zone.fullName());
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

    /**
     * Lo que un poste ocupa en cada fila de su lado, con su ancho: su cuadrado (y sus mensulas), cada seccionador y
     * cada fila de su bloque.
     */
    private static List<Cell> cellsOf(ProfileNode profile, List<PoleRow> rows) {
        List<Cell> cells = new ArrayList<>();
        cells.add(new Cell("pole", Math.max(2 * POLE_HALF, -2 * armOffset(0, profile.cantilevers().size()) + 6), null, 0, false));
        for (int k = 0; k < profile.disconnectors().size(); k++) {
            cells.add(new Cell("switch-" + k, 2 * DISCONNECTOR_HALF, null, 0, false));
        }
        for (PoleRow row : rows) {
            String text = row.text().apply(profile);
            if (text != null && !text.isBlank()) {
                cells.add(new Cell(row.key(), textWidth(text, row.font()), text, row.font(), false));
            }
        }
        for (int k = 0; k < profile.disconnectors().size(); k++) {
            String text = disconnectorLabel(profile.disconnectors().get(k));
            cells.add(new Cell("disconnector-" + k, textWidth(text, DISCONNECTOR_FONT), text, DISCONNECTOR_FONT, true));
        }
        return cells;
    }

    /** Lo que hay a ese lado de la via, de dentro hacia fuera. */
    private static SideGeometry sideGeometry(Side side, List<ProfileNode> here, boolean spans, boolean labels, int labelLines,
                                             boolean branches) {
        double distance = CORE;
        Double span = spans ? distance + 2 : null;
        if (spans) {
            distance += 2 + LINE;
        }
        // Las ramas de los aisladores de conexion suben hasta BRANCH_RISE: sus rotulos, por encima.
        if (labels && branches) {
            distance = Math.max(distance, BRANCH_RISE + BRANCH_MARK);
        }
        Double label = labels ? distance + 8 : null;
        if (labels) {
            distance += 8 + labelLines * LINE + 4;
        }
        double pole = distance + 4 + POLE_HALF;
        int switches = here.stream().mapToInt(profile -> profile.disconnectors().size()).max().orElse(0);
        List<PoleRow> rows = POLE_ROWS.stream().filter(row -> here.stream().anyMatch(profile -> {
            String text = row.text().apply(profile);
            return text != null && !text.isBlank();
        })).toList();
        double block = pole + POLE_HALF + 4 + (switches > 0 ? switches * DISCONNECTOR_STEP + 2 : 0);
        List<String> slots = new ArrayList<>(rows.stream().map(PoleRow::key).toList());
        for (int k = 0; k < switches; k++) {
            slots.add("disconnector-" + k);
        }
        double extent = here.isEmpty() ? distance + 4 : block + slots.size() * LINE + 4;
        return new SideGeometry(span, label, pole, rows, block, List.copyOf(slots), extent);
    }

    /**
     * El reparto entero del dibujo: la x de cada poste y su lado, la altura de la via, el ancho y el alto, y de cada
     * cosa donde va: los postes con sus mensulas, sus seccionadores y las filas de su bloque, el hilo, los vanos, los
     * aisladores con su rotulo y su linea de llamada, y las estaciones con su banda y su nombre.
     */
    public static Layout layout(TrackSchematicDto schematic) {
        return layout(schematic, SchematicDrawing::sideOf);
    }

    /**
     * El reparto, con el lado de cada poste que diga {@code sideOf}: {@link #sideOf}, abajo todos, mientras el maestro
     * no lo diga.
     */
    public static Layout layout(TrackSchematicDto schematic, Function<ProfileNode, Side> sideOf) {
        return layout(schematic, sideOf, 0);
    }

    /** El reparto, con ese sitio de mas, en px, para el rotulo de cada aislador: lo que otro modulo le pone a los lados. */
    static Layout layout(TrackSchematicDto schematic, Function<ProfileNode, Side> sideOf, int labelRoom) {
        List<ProfileNode> profiles = schematic.profiles();
        List<InsulatorMark> insulators = schematic.sectionInsulators();
        List<Side> sides = profiles.stream().map(sideOf).toList();
        long top = sides.stream().filter(side -> side == Side.TOP).count();
        long bottom = sides.size() - top;
        // Los rotulos de los aisladores, del lado con menos postes; los vanos, del otro.
        Side labelSide = insulators.isEmpty() ? null : top <= bottom ? Side.TOP : Side.BOTTOM;
        Side spanSide = labelSide != null ? labelSide.opposite() : top > bottom ? Side.TOP : Side.BOTTOM;
        boolean hasSpans = profiles.stream().limit(Math.max(0, profiles.size() - 1)).anyMatch(profile -> spanLabel(profile) != null);
        List<Place> places = insulators.stream().map(mark -> insulatorPlace(mark, schematic.trackName(), profiles)).toList();
        List<List<LabelLine>> lines = new ArrayList<>();
        for (int k = 0; k < insulators.size(); k++) {
            lines.add(insulatorLines(insulators.get(k), schematic.trackName(), places.get(k).slot().outside()));
        }
        int labelLines = lines.stream().mapToInt(List::size).max().orElse(0);
        double[] labelWidths = lines.stream()
                .mapToDouble(rows -> rows.stream().mapToDouble(line -> textWidth(line.text(), LABEL_FONT)).max().orElse(0) + GAP + labelRoom)
                .toArray();

        Map<Side, SideGeometry> geometry = new EnumMap<>(Side.class);
        for (Side side : Side.values()) {
            List<ProfileNode> here = new ArrayList<>();
            for (int i = 0; i < profiles.size(); i++) {
                if (sides.get(i) == side) {
                    here.add(profiles.get(i));
                }
            }
            geometry.put(side, sideGeometry(side, here, hasSpans && spanSide == side, labelSide == side, labelLines,
                    insulators.stream().anyMatch(SchematicDrawing::isBranch)));
        }

        // Las estaciones que se pueden situar: su nombre va arriba, en filas que se reparten despues.
        List<StationZone> zones = schematic.stationZones().stream()
                .filter(zone -> number(zone.fromKp()) != null && number(zone.toKp()) != null).toList();

        // Donde va cada poste: el paso de siempre, o lo que piden su vano, los rotulos de los aisladores de su vano y,
        // fila a fila, lo que ya hay en su lado.
        List<Slot> slots = places.stream().map(Place::slot).toList();
        double[] inSpan = new double[Math.max(0, profiles.size() - 1)];
        double before = 0;
        double after = 0;
        for (int k = 0; k < slots.size(); k++) {
            Slot slot = slots.get(k);
            if (slot.before()) {
                before += labelWidths[k];
            } else if (slot.after() || slot.outside()) {
                after += labelWidths[k];
            } else {
                inSpan[slot.index()] += labelWidths[k];
            }
        }
        List<List<Cell>> cells = new ArrayList<>();
        for (int i = 0; i < profiles.size(); i++) {
            cells.add(cellsOf(profiles.get(i), geometry.get(sides.get(i)).rows()));
        }
        Map<Side, Map<String, Double>> reach = new EnumMap<>(Side.class);
        reach.put(Side.TOP, new HashMap<>());
        reach.put(Side.BOTTOM, new HashMap<>());
        double[] xs = new double[profiles.size()];
        for (int i = 0; i < profiles.size(); i++) {
            double x;
            if (i == 0) {
                x = Math.max(MARGIN, before > 0 ? 4 + before + LABEL_MARGIN : 0);
                for (Cell cell : cells.get(i)) {
                    x = Math.max(x, cell.width() / 2 + GAP);
                }
            } else {
                double previous = xs[i - 1];
                String span = spanLabel(profiles.get(i - 1));
                x = previous + STEP;
                if (span != null) {
                    x = Math.max(x, previous + textWidth(span, SPAN_FONT) + 2 * GAP + 10);
                }
                if (inSpan[i - 1] > 0) {
                    x = Math.max(x, previous + inSpan[i - 1] + 2 * LABEL_MARGIN);
                }
            }
            Map<String, Double> row = reach.get(sides.get(i));
            for (Cell cell : cells.get(i)) {
                Double right = row.get(cell.key());
                if (right != null) {
                    x = Math.max(x, right + GAP + cell.width() / 2);
                }
            }
            for (Cell cell : cells.get(i)) {
                row.put(cell.key(), x + cell.width() / 2);
            }
            xs[i] = x;
        }
        double lastX = xs.length > 0 ? xs[xs.length - 1] : 0;
        double widest = Math.max(MIN_WIDTH, Math.max(lastX + MARGIN, after > 0 ? lastX + LABEL_MARGIN + after + 4 : 0));
        for (Map<String, Double> row : reach.values()) {
            for (double right : row.values()) {
                widest = Math.max(widest, right + GAP);
            }
        }
        for (StationZone zone : zones) {
            widest = Math.max(widest, textWidth(stationLabel(zone), STATION_FONT) + 8);
        }
        int width = (int) Math.ceil(widest);

        // Las estaciones: su banda de un KP a otro y su nombre arriba, en la primera fila en la que no pisa a nadie.
        List<Located> located = new ArrayList<>();
        for (StationZone zone : zones) {
            double x1 = Math.min(width - 8, Math.max(8, insulatorX(profiles, zone.fromKp(), xs)));
            double x2 = Math.min(width - 8, Math.max(8, insulatorX(profiles, zone.toKp(), xs)));
            if (x2 < x1) {
                double swap = x1;
                x1 = x2;
                x2 = swap;
            }
            if (x2 - x1 < 2 * ZONE_HALF) {
                double middle = (x1 + x2) / 2;
                x1 = Math.max(4, middle - ZONE_HALF);
                x2 = Math.min(width - 4, middle + ZONE_HALF);
            }
            String text = stationLabel(zone);
            double half = textWidth(text, STATION_FONT) / 2;
            double labelX = Math.min(width - 4 - half, Math.max(4 + half, (x1 + x2) / 2));
            located.add(new Located(zone, x1, x2, text, labelX, Math.min(x1, labelX - half), Math.max(x2, labelX + half)));
        }
        located.sort(Comparator.comparingDouble(Located::left));
        List<Double> lanes = new ArrayList<>();
        List<PlacedStation> stations = new ArrayList<>();
        for (Located station : located) {
            int lane = -1;
            for (int l = 0; l < lanes.size(); l++) {
                if (lanes.get(l) + GAP <= station.left()) {
                    lane = l;
                    break;
                }
            }
            if (lane < 0) {
                lane = lanes.size();
                lanes.add(0.0);
            }
            lanes.set(lane, station.right());
            stations.add(new PlacedStation(station.zone(), station.x1(), station.x2(), station.text(), station.labelX(), lane,
                    TOP + lane * LANE + 10, TOP + lane * LANE + 17));
        }

        double trackY = TOP + lanes.size() * LANE + geometry.get(Side.TOP).extent();
        int height = (int) Math.ceil(trackY + geometry.get(Side.BOTTOM).extent() + 6);

        List<PlacedPole> poles = new ArrayList<>();
        for (int i = 0; i < profiles.size(); i++) {
            ProfileNode profile = profiles.get(i);
            Side side = sides.get(i);
            SideGeometry where = geometry.get(side);
            double x = xs[i];
            int n = profile.cantilevers().size();
            List<PlacedArm> arms = new ArrayList<>();
            for (int k = 0; k < n; k++) {
                CantileverArm arm = profile.cantilevers().get(k);
                // La mensula sale del cuadrado hacia la via y acaba en el hilo.
                arms.add(new PlacedArm(arm, x + armOffset(k, n), at(side, trackY, where.pole() - POLE_HALF),
                        at(side, trackY, staggerOffset(arm))));
            }
            List<PlacedDisconnector> disconnectors = new ArrayList<>();
            for (int k = 0; k < profile.disconnectors().size(); k++) {
                disconnectors.add(new PlacedDisconnector(profile.disconnectors().get(k), at(side, trackY,
                        where.pole() + POLE_HALF + 4 + k * DISCONNECTOR_STEP + DISCONNECTOR_STEP / 2.0)));
            }
            List<RowText> rows = cells.get(i).stream().filter(cell -> cell.text() != null)
                    .map(cell -> new RowText(cell.disconnector() ? "disconnector" : cell.key(), cell.text(), cell.font(),
                            baseline(side, trackY, where.block() + where.slots().indexOf(cell.key()) * LINE)))
                    .toList();
            poles.add(new PlacedPole(profile, x, side, at(side, trackY, where.pole()), List.copyOf(arms),
                    List.copyOf(disconnectors), rows));
        }

        // El hilo de contacto: por la primera mensula de cada poste que la tiene; las demas, de poste a poste si los
        // dos las llevan, como en un solape.
        List<Wire> wires = new ArrayList<>();
        List<double[]> main = poles.stream().filter(pole -> !pole.arms().isEmpty())
                .map(pole -> new double[]{pole.arms().getFirst().x(), pole.arms().getFirst().wireY()}).toList();
        if (main.size() > 1) {
            wires.add(new Wire(main, true));
        }
        for (int i = 0; i + 1 < poles.size(); i++) {
            List<PlacedArm> here = poles.get(i).arms();
            List<PlacedArm> next = poles.get(i + 1).arms();
            for (int k = 1; k < Math.min(here.size(), next.size()); k++) {
                wires.add(new Wire(List.of(new double[]{here.get(k).x(), here.get(k).wireY()},
                        new double[]{next.get(k).x(), next.get(k).wireY()}), false));
            }
        }

        List<SpanText> spans = new ArrayList<>();
        for (int i = 0; i + 1 < profiles.size(); i++) {
            String text = spanLabel(profiles.get(i));
            if (text != null) {
                spans.add(new SpanText(text, (xs[i] + xs[i + 1]) / 2, baseline(spanSide, trackY, geometry.get(spanSide).span())));
            }
        }

        // Los aisladores: su marca en su KP y su rotulo en su vano, del lado de los rotulos. El de conexion de vias, en su
        // rama; dos en el mismo sitio (los de una diagonal doble se cruzan en medio) se separan a lo largo de la suya. Lo
        // que va antes del primer poste, despues del ultimo o fuera de la via (detras de lo de despues) se reparte en su
        // sitio, cada uno bajo su rotulo: en el mismo x se taparian.
        Map<String, List<Integer>> groups = new LinkedHashMap<>();
        for (int k = 0; k < slots.size(); k++) {
            Slot slot = slots.get(k);
            String key = slot.before() ? "before" : slot.after() || slot.outside() ? "after" : String.valueOf(slot.index());
            groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(k);
        }
        BigDecimal firstKp = profiles.isEmpty() ? null : number(profiles.getFirst().kp());
        BigDecimal lastKp = profiles.isEmpty() ? null : number(profiles.getLast().kp());
        Double[] spread = new Double[insulators.size()];
        for (String key : List.of("before", "after")) {
            List<Integer> members = groups.getOrDefault(key, List.of());
            double[] region = region(key, xs, lastX, width);
            // Medio paso fuera del primer poste o del ultimo, como insulatorX; mas lejos cuanto mas lejos su KP.
            double anchor = "before".equals(key) ? Math.max(12, (xs.length > 0 ? xs[0] : MARGIN) - STEP / 2.0)
                    : (xs.length > 0 ? xs[xs.length - 1] : MARGIN) + STEP / 2.0;
            double[] ideal = new double[members.size()];
            for (int j = 0; j < members.size(); j++) {
                int k = members.get(j);
                BigDecimal kp = number(places.get(k).kp());
                if ("before".equals(key)) {
                    ideal[j] = anchor - (kp == null || firstKp == null ? 0 : kp.subtract(firstKp).abs().doubleValue()) * 1e-6;
                } else {
                    ideal[j] = anchor + (slots.get(k).outside() ? 1 + k * 1e-6
                            : (kp == null || lastKp == null ? 0 : kp.subtract(lastKp).abs().doubleValue()) * 1e-6);
                }
            }
            double[] placed = spreadLabels(ideal, members.stream().mapToDouble(k -> labelWidths[k]).toArray(), region[0], region[1]);
            for (int j = 0; j < members.size(); j++) {
                spread[members.get(j)] = placed[j];
            }
        }
        double[] marks = new double[insulators.size()];
        double[][] branchSpans = new double[insulators.size()][];
        List<double[]> points = new ArrayList<>();
        for (int k = 0; k < insulators.size(); k++) {
            InsulatorMark mark = insulators.get(k);
            if (!isBranch(mark)) {
                marks[k] = spread[k] != null ? spread[k] : insulatorX(profiles, places.get(k).kp(), xs);
                continue;
            }
            BranchSpan span = insulatorBranch(mark, schematic.trackName(), profiles, xs, spread[k]);
            double x1 = Math.min(width - 4, Math.max(4, span.x1()));
            double x2 = Math.min(width - 4, Math.max(4, span.x2()));
            double t = span.t();
            double chosen = t;
            for (double candidate : new double[]{t, t + 0.22, t - 0.22, t + 0.44, t - 0.44}) {
                double f = Math.max(0.15, Math.min(0.85, candidate));
                double px = x1 + f * (x2 - x1);
                double pd = f * BRANCH_RISE;
                if (points.stream().allMatch(point -> Math.abs(point[0] - px) >= 2 * BRANCH_MARK
                        || Math.abs(point[1] - pd) >= 2 * BRANCH_MARK)) {
                    chosen = f;
                    break;
                }
            }
            double[] point = {x1 + chosen * (x2 - x1), chosen * BRANCH_RISE};
            points.add(point);
            branchSpans[k] = new double[]{x1, x2, point[0], point[1]};
            marks[k] = point[0];
        }
        double[] centers = new double[insulators.size()];
        for (Map.Entry<String, List<Integer>> group : groups.entrySet()) {
            String key = group.getKey();
            List<Integer> members = group.getValue();
            if ("before".equals(key) || "after".equals(key)) {
                members.forEach(k -> centers[k] = spread[k]);
                continue;
            }
            double[] region = region(key, xs, lastX, width);
            double[] placed = spreadLabels(members.stream().mapToDouble(k -> marks[k]).toArray(),
                    members.stream().mapToDouble(k -> labelWidths[k]).toArray(), region[0], region[1]);
            for (int j = 0; j < members.size(); j++) {
                centers[members.get(j)] = placed[j];
            }
        }
        double labelStart = labelSide == null ? 0 : geometry.get(labelSide).label();
        List<PlacedInsulator> placedInsulators = new ArrayList<>();
        for (int k = 0; k < insulators.size(); k++) {
            List<PlacedLine> placedLines = new ArrayList<>();
            for (int j = 0; j < lines.get(k).size(); j++) {
                LabelLine line = lines.get(k).get(j);
                placedLines.add(new PlacedLine(line.text(), line.name(), baseline(labelSide, trackY, labelStart + j * LINE),
                        line.outside()));
            }
            double[] span = branchSpans[k];
            double from = span == null ? INSULATOR_HALF + 1 : span[3] + BRANCH_MARK + 1;
            double[] leader = {marks[k], at(labelSide, trackY, from), centers[k], at(labelSide, trackY, labelStart - 1)};
            Branch branch = span == null ? null : branch(span, trackY, at(labelSide, trackY, BRANCH_RISE), at(labelSide, trackY, span[3]));
            placedInsulators.add(new PlacedInsulator(insulators.get(k), marks[k], centers[k], leader, List.copyOf(placedLines), branch,
                    slots.get(k).outside()));
        }

        return new Layout(xs, sides, trackY, width, height, labelSide, spanSide, List.copyOf(poles), List.copyOf(wires),
                List.copyOf(spans), List.copyOf(placedInsulators), List.copyOf(stations), trackY - CORE + 2, trackY + CORE - 2);
    }

    /** Donde se reparten los rotulos de un grupo de aisladores, {desde, hasta}: antes del primer poste, despues del ultimo o en un vano. */
    private static double[] region(String key, double[] xs, double lastX, double width) {
        if ("before".equals(key)) {
            return new double[]{4, xs.length > 0 ? xs[0] - LABEL_MARGIN : width - 4};
        }
        if ("after".equals(key)) {
            return new double[]{lastX + LABEL_MARGIN, width - 4};
        }
        int index = Integer.parseInt(key);
        return new double[]{xs[index] + LABEL_MARGIN, xs[index + 1] - LABEL_MARGIN};
    }

    /**
     * La rama ya situada ({x1, x2, x del aislador, su distancia al eje}), para pintarla: la linea de la via a la otra, y
     * los dos trazos del aislador que la cortan en su punto, perpendiculares a ella y a {@code BRANCH_GAP} uno de otro.
     */
    private static Branch branch(double[] span, double trackY, double endY, double pointY) {
        double dx = span[1] - span[0];
        double dy = endY - trackY;
        double length = Math.hypot(dx, dy);
        double ux = dx / length;
        double uy = dy / length;
        double nx = -uy;
        double ny = ux;
        List<double[]> strokes = new ArrayList<>();
        for (double offset : new double[]{-BRANCH_GAP / 2.0, BRANCH_GAP / 2.0}) {
            double cx = span[2] + offset * ux;
            double cy = pointY + offset * uy;
            strokes.add(new double[]{cx - BRANCH_MARK * nx, cy - BRANCH_MARK * ny, cx + BRANCH_MARK * nx, cy + BRANCH_MARK * ny});
        }
        return new Branch(span[0], trackY, span[1], endY, List.copyOf(strokes));
    }

    /** La altura de lo que esta a esa distancia del eje de la via, de ese lado. */
    private static double at(Side side, double trackY, double distance) {
        return side == Side.TOP ? trackY - distance : trackY + distance;
    }

    /** La linea base de un texto en la fila que empieza a esa distancia del eje. */
    private static double baseline(Side side, double trackY, double distance) {
        return side == Side.TOP ? trackY - distance - 3 : trackY + distance + 10;
    }

    /** El SVG entero a su tamano real, listo para {@code innerHTML}. */
    public static String svg(TrackSchematicDto schematic) {
        return svg(schematic, 1);
    }

    /**
     * El SVG entero, a esa escala ({@link #ZOOMS}) o ajustado al ancho de su caja ({@link #FIT}): el dibujo es el mismo
     * ({@code viewBox}), solo cambia lo que mide en pantalla.
     */
    public static String svg(TrackSchematicDto schematic, double zoom) {
        return svg(schematic, zoom, SchematicOverlay.NONE);
    }

    /** El mismo dibujo con lo que otro modulo cuenta encima ({@link SchematicOverlay}). */
    public static String svg(TrackSchematicDto schematic, double zoom, SchematicOverlay overlay) {
        Layout layout = layout(schematic, SchematicDrawing::sideOf, overlay.labelRoom());
        int width = layout.width();
        int height = layout.height();
        double trackY = layout.trackY();
        StringBuilder out = new StringBuilder(4096 + 1600 * schematic.profiles().size());
        out.append("<svg xmlns=\"http://www.w3.org/2000/svg\"");
        if (zoom == FIT) {
            out.append(" width=\"100%\" style=\"display:block;height:auto\"");
        } else {
            out.append(" width=\"").append(Math.round(width * zoom)).append("\" height=\"").append(Math.round(height * zoom)).append('"');
        }
        out.append(" viewBox=\"0 0 ").append(width).append(' ').append(height).append("\" data-width=\"").append(width)
                .append("\" role=\"").append(overlay == SchematicOverlay.NONE ? "img" : "group")
                .append("\" aria-label=\"Esquema de la via ").append(esc(schematic.trackName())).append("\">");
        String font = "font-family:" + Brand.FONT_FAMILY + ";" + HALO;
        out.append("<style>"
                + ".rail{stroke:#495057;stroke-width:1.5}"
                + ".band{fill:#fce4ec;stroke:#f48fb1;stroke-width:1;stroke-dasharray:4 3}"
                + ".bracket{stroke:#ad1457;stroke-width:1.5;fill:none}"
                + ".wire{stroke:#1565c0;stroke-width:1.8;fill:none;stroke-linejoin:round}"
                + ".wire-other{stroke:#1565c0;stroke-width:1.4;fill:none;stroke-dasharray:5 3}"
                + ".arm{stroke:#1565c0;stroke-width:1.5}"
                + ".arm-tip{fill:#fff;stroke:#1565c0;stroke-width:1.5}"
                + ".foundation{fill:#eceff1;stroke:#546e7a;stroke-width:1.5}"
                + ".mast{fill:#37474f}"
                + ".switch{stroke:#6d4c41;stroke-width:1.6;stroke-linecap:round}"
                + ".pivot{fill:#f9a825;stroke:#6d4c41;stroke-width:1.2}"
                + "text{" + font + "}"
                + ".name{font-weight:600;fill:#263238}"
                + ".station{font-weight:600;fill:#ad1457}"
                + ".row-code{font-weight:600;fill:#263238}"
                + ".row-kp{fill:#37474f}"
                + ".row-poleType{fill:#546e7a}"
                + ".row-arms{fill:#1565c0}"
                + ".row-heights{fill:#1565c0}"
                + ".row-staggers{fill:#1565c0}"
                + ".row-sectionings{font-weight:600;fill:#2e7d32}"
                + ".row-status{fill:#78909c}"
                + ".row-disconnector{font-weight:600;fill:#6d4c41}"
                + ".small{fill:#546e7a}"
                + ".span{fill:#1e88e5}"
                + ".ins{fill:#c62828}"
                + ".branch{stroke:#1565c0;stroke-width:1.6;stroke-linecap:round}"
                + ".branch-mark{stroke:#c62828;stroke-width:2.4;stroke-linecap:round}"
                + ".branch-outside{stroke-dasharray:4 3}"
                + ".outside{font-style:italic}"
                + ".leader{stroke:#c62828;stroke-width:1;stroke-dasharray:3 2;opacity:0.7}"
                + ".ins-label{font-weight:600;fill:#c62828}"
                + ".pin-text{font-weight:700}"
                + "</style>");
        // Las traviesas, entre carril y carril.
        out.append("<defs><pattern id=\"schematic-sleepers\" width=\"8\" height=\"").append(2 * RAIL + 6)
                .append("\" patternUnits=\"userSpaceOnUse\"><rect x=\"2\" width=\"3\" height=\"").append(2 * RAIL + 6)
                .append("\" fill=\"#ced4da\"/></pattern></defs>");
        if (schematic.trackName() != null) {
            text(out, "name", null, 8, TITLE_Y, 11, "start", schematic.trackName());
        }
        for (PlacedStation station : layout.stations()) {
            station(out, station, layout);
        }
        out.append("<g data-kind=\"track\"><rect x=\"8\" y=\"").append(fmt(trackY - RAIL - 3)).append("\" width=\"").append(width - 16)
                .append("\" height=\"").append(2 * RAIL + 6).append("\" fill=\"url(#schematic-sleepers)\"/>");
        line(out, "rail", null, 8, trackY - RAIL, width - 8, trackY - RAIL);
        line(out, "rail", null, 8, trackY + RAIL, width - 8, trackY + RAIL);
        out.append("</g>");
        for (Wire wire : layout.wires()) {
            out.append("<polyline class=\"").append(wire.main() ? "wire" : "wire-other").append("\" data-kind=\"wire\" points=\"")
                    .append(wire.points().stream().map(point -> fmt(point[0]) + "," + fmt(point[1])).collect(Collectors.joining(" ")))
                    .append("\"/>");
        }
        for (SpanText span : layout.spans()) {
            text(out, "span", "data-kind=\"span\"", span.x(), span.y(), SPAN_FONT, "middle", span.text());
        }
        for (PlacedPole pole : layout.poles()) {
            pole(out, pole, overlay);
        }
        for (PlacedInsulator placed : layout.insulators()) {
            insulator(out, placed, trackY, overlay);
        }
        for (SchematicOverlay.LoosePin loose : overlay.loosePins()) {
            SchematicMarks.pin(out, loose.pin(), SchematicMarks.xOf(layout.xs(), loose.index()), trackY);
        }
        out.append("</svg>");
        return out.toString();
    }

    /** Una estacion: su banda sobre la via, de un KP a otro, y su nombre arriba, con su llave. */
    private static void station(StringBuilder out, PlacedStation station, Layout layout) {
        double x1 = station.x1();
        double x2 = station.x2();
        double y = station.bracketY();
        out.append("<g data-kind=\"station\"><title>").append(esc(stationTitle(station.zone()))).append("</title>");
        out.append("<rect class=\"band\" x=\"").append(fmt(x1)).append("\" y=\"").append(fmt(layout.bandY1())).append("\" width=\"")
                .append(fmt(x2 - x1)).append("\" height=\"").append(fmt(layout.bandY2() - layout.bandY1())).append("\"/>");
        out.append("<path class=\"bracket\" d=\"M").append(fmt(x1)).append(' ').append(fmt(y + 6)).append(" L").append(fmt(x1)).append(' ')
                .append(fmt(y)).append(" L").append(fmt(x2)).append(' ').append(fmt(y)).append(" L").append(fmt(x2)).append(' ')
                .append(fmt(y + 6)).append("\"/>");
        text(out, "station", null, station.labelX(), station.labelY(), STATION_FONT, "middle", station.text());
        out.append("</g>");
    }

    private static void pole(StringBuilder out, PlacedPole pole, SchematicOverlay overlay) {
        ProfileNode profile = pole.profile();
        double x = pole.x();
        double poleY = pole.poleY();
        Look look = overlay.look(Kind.POLE, profile.id()).orElse(null);
        out.append("<g id=\"pole-").append(profile.id()).append("\" data-side=\"").append(pole.side().key()).append("\"><g")
                .append(SchematicMarks.groupAttributes(look, null)).append("><title>").append(esc(poleTitle(profile))).append("</title>");
        for (PlacedArm placed : pole.arms()) {
            CantileverArm arm = placed.arm();
            out.append("<g id=\"arm-").append(arm.id()).append("\"><title>").append(esc(armTitle(arm))).append("</title>");
            line(out, "arm", null, placed.x(), placed.fromY(), placed.x(), placed.wireY());
            out.append("<circle class=\"arm-tip\" cx=\"").append(fmt(placed.x())).append("\" cy=\"").append(fmt(placed.wireY()))
                    .append("\" r=\"2.5\"/></g>");
        }
        // El poste: su macizo y, dentro, el mastil.
        out.append("<rect class=\"foundation\" x=\"").append(fmt(x - POLE_HALF)).append("\" y=\"").append(fmt(poleY - POLE_HALF))
                .append("\" width=\"").append(2 * POLE_HALF).append("\" height=\"").append(2 * POLE_HALF);
        if (look != null) {
            out.append("\" data-state-color=\"").append(look.color()).append("\" style=\"fill:").append(look.color());
        }
        out.append("\"/>");
        out.append("<rect class=\"mast\" x=\"").append(fmt(x - 3)).append("\" y=\"").append(fmt(poleY - 3)).append("\" width=\"6\" height=\"6\"/>");
        SchematicMarks.selection(out, look, x, poleY, POLE_HALF + 4);
        // Su bloque, hacia fuera: cada dato en su fila, alineada con la de los demas postes de su lado.
        for (RowText row : pole.rows()) {
            text(out, "row-" + row.key(), "data-row=\"" + row.key() + "\"", x, row.y(), row.font(), "middle", row.text());
        }
        out.append("</g>");
        for (PlacedDisconnector placed : pole.disconnectors()) {
            disconnector(out, placed.disconnector(), x, placed.y(), overlay);
        }
        SchematicMarks.pin(out, look == null ? null : look.pin(), x + POLE_HALF + SchematicMarks.PIN_REACH, poleY - 1);
        out.append("</g>");
    }

    /** Un seccionador, como en la leyenda del layout: un interruptor con su cuchilla abierta. */
    private static void disconnector(StringBuilder out, DisconnectorMark disconnector, double x, double y, SchematicOverlay overlay) {
        Look look = overlay.look(Kind.DISCONNECTOR, disconnector.id()).orElse(null);
        out.append("<g id=\"disconnector-").append(disconnector.id()).append("\"><g").append(SchematicMarks.groupAttributes(look, null)).append("><title>")
                .append(esc(disconnectorTitle(disconnector))).append("</title>");
        line(out, "switch", null, x - 12, y, x - 6, y);
        line(out, "switch", null, x - 5, y, x + 6, y - 6);
        line(out, "switch", null, x + 7, y - 4, x + 7, y + 2);
        line(out, "switch", null, x + 7, y, x + 12, y);
        out.append("<circle class=\"pivot\" cx=\"").append(fmt(x - 5)).append("\" cy=\"").append(fmt(y)).append("\" r=\"2.2\"/>");
        SchematicMarks.stateDot(out, look, x - 19, y);
        SchematicMarks.selection(out, look, x, y - 1, 9);
        out.append("</g>");
        SchematicMarks.pin(out, look == null ? null : look.pin(), x + 12 + SchematicMarks.PIN_REACH, y);
        out.append("</g>");
    }

    /**
     * Un aislador: la doble barra que corta la via en su KP (o la rama del de conexion de vias) y su rotulo al otro lado,
     * unido a la marca por una linea de llamada. El que no es de esta via por su KP ni por sus agujas, mas tenue.
     */
    private static void insulator(StringBuilder out, PlacedInsulator placed, double trackY, SchematicOverlay overlay) {
        InsulatorMark mark = placed.mark();
        Look look = overlay.look(Kind.INSULATOR, mark.id()).orElse(null);
        double x = placed.x();
        Branch branch = placed.branch();
        out.append("<g id=\"insulator-").append(mark.id()).append("\" data-shape=\"").append(branch == null ? "in-track" : "branch")
                .append("\" data-placement=\"").append(placed.outside() ? "outside" : "on-track")
                .append("\"><g").append(SchematicMarks.groupAttributes(look, placed.outside() ? "0.6" : null))
                .append("><title>").append(esc(insulatorTitle(mark))).append("</title>");
        if (branch != null) {
            // De conexion de vias: la rama de la via hacia la otra, y el aislador, dos trazos que la cortan. La de uno que
            // no es de esta via, a trazos.
            line(out, placed.outside() ? "branch branch-outside" : "branch", "data-kind=\"branch\"",
                    branch.x1(), branch.y1(), branch.x2(), branch.y2());
            for (double[] stroke : branch.strokes()) {
                line(out, "branch-mark", "data-kind=\"branch-mark\"", stroke[0], stroke[1], stroke[2], stroke[3]);
            }
        } else {
            out.append("<rect fill=\"#fff\" x=\"").append(fmt(x - 6)).append("\" y=\"").append(fmt(trackY - 5)).append("\" width=\"12\" height=\"10\"/>");
            out.append("<rect class=\"ins\" x=\"").append(fmt(x - 5)).append("\" y=\"").append(fmt(trackY - INSULATOR_HALF))
                    .append("\" width=\"3\" height=\"").append(2 * INSULATOR_HALF).append("\"/>");
            out.append("<rect class=\"ins\" x=\"").append(fmt(x + 2)).append("\" y=\"").append(fmt(trackY - INSULATOR_HALF))
                    .append("\" width=\"3\" height=\"").append(2 * INSULATOR_HALF).append("\"/>");
        }
        double[] leader = placed.leader();
        line(out, "leader", "data-kind=\"leader\"", leader[0], leader[1], leader[2], leader[3]);
        for (PlacedLine labelLine : placed.lines()) {
            text(out, labelLine.name() ? "ins-label" : labelLine.outside() ? "small outside" : "small", null, placed.labelX(),
                    labelLine.y(), LABEL_FONT, "middle", labelLine.text());
        }
        // Su estado y su marca, a los dos lados de su nombre.
        PlacedLine name = placed.lines().getFirst();
        double nameHalf = textWidth(name.text(), LABEL_FONT) / 2;
        double nameY = name.y() - LABEL_FONT * 0.35;
        SchematicMarks.stateDot(out, look, placed.labelX() - nameHalf - 9, nameY);
        out.append("</g>");
        SchematicMarks.pin(out, look == null ? null : look.pin(), placed.labelX() + nameHalf + SchematicMarks.PIN_REACH, nameY);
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
        addIf(parts, "desnivel carril-base ", profile.railPoleDistance(), " mm");
        if (!profile.sectionings().isEmpty()) {
            parts.add("seccionamiento " + String.join(", ", profile.sectionings()));
        }
        return String.join(" · ", parts);
    }

    static String armTitle(CantileverArm arm) {
        List<String> parts = new ArrayList<>();
        parts.add(arm.type() == null ? "Mensula" : "Mensula " + arm.type());
        addIf(parts, "descentramiento ", arm.stagger(), " cm");
        addIf(parts, "altura hilo ", arm.cwHeight(), " m");
        addIf(parts, "altura del sistema ", arm.catenaryHeight(), " m");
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

    /** «Estacion NET · Netanya · KP 65.411 a 65.590». */
    static String stationTitle(StationZone zone) {
        return "Estacion " + stationLabel(zone) + " · KP " + zone.fromKp() + " a " + zone.toKp();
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
        addIf(parts, prefix, value, "");
    }

    private static void addIf(List<String> parts, String prefix, String value, String unit) {
        if (value != null && !value.isBlank()) {
            parts.add(prefix + value + unit);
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
     * Un texto con su tamano y su anclaje como atributos, no en la hoja de estilo: asi se sabe lo que ocupa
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

    static String fmt(double value) {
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
    static String esc(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value, UTF_8);
    }
}
