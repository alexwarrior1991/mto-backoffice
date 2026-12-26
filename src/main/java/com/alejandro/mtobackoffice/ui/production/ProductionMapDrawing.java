package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.MapState;
import com.alejandro.mtobackoffice.client.dto.production.TrackMapDto;
import com.alejandro.mtobackoffice.client.dto.production.WireSystem;
import com.alejandro.mtobackoffice.client.dto.production.WorkElementType;
import com.alejandro.mtobackoffice.client.dto.production.WorkStage;
import com.alejandro.mtobackoffice.client.dto.production.WorkUnit;
import com.alejandro.mtobackoffice.ui.support.Brand;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * El mapa de produccion de una via, en SVG y en Java puro, como {@code SchematicDrawing} y con el mismo dibujo
 * que mto-frontend: la via de lado, un poste por perfil a distancia uniforme y en el orden fisico. De cada poste
 * se pinta por separado su macizo, su mastil y su mensula, cada parte con el color de como esta; entre poste y
 * poste, el sustentador, el hilo de contacto y sus pendolas con el color del tendido del canton que cubre ese
 * vano (a trazos si no lo cubre ninguno); encima, cada canton como una banda de su inicio a su fin, rellena
 * hasta su avance; y los seccionadores (rombos) y los aisladores (sobre el hilo de contacto) en su sitio.
 *
 * <p>Todo viene calculado de mto-production (las posiciones sobre el eje de los postes, los carriles, el estado
 * de cada parte): aqui solo se pasa de una posicion a pixeles. Cada cosa dice lo suyo en su {@code <title>}.</p>
 *
 * <p><b>Todo texto se escapa</b>: {@code Svg} vuelca la cadena en {@code innerHTML} tal cual.</p>
 */
public final class ProductionMapDrawing {

    public static final int STEP = 92;
    public static final int MARGIN = 76;
    static final int LANE_HEIGHT = 22;
    static final int LANE_GAP = 8;
    static final int BANDS_TOP = 26;
    static final int MAST_OFFSET = 14;
    /** Lo que se separan, a lo largo de la via, las mensulas de un mismo poste. */
    static final int CANTILEVER_STEP = 11;
    private static final int SAG = 6;

    /** El relleno y el trazo de cada estado; {@link #NONE} es un vano que no cubre ningun canton, o un estado que no se conoce. */
    public record Colors(String fill, String stroke) {
    }

    public static final Colors DONE = new Colors("#51cf66", "#2b8a3e");
    public static final Colors IN_PROGRESS = new Colors("#fcc419", "#e67700");
    public static final Colors PENDING = new Colors("#e9ecef", "#adb5bd");
    public static final Colors NONE = new Colors("none", "#ced4da");

    private static final String FONT = "font-family=\"" + Brand.FONT_FAMILY + "\"";
    private static final List<WorkStage> POLE_STAGES = List.of(WorkStage.FOUNDATION, WorkStage.POLE, WorkStage.CANTILEVER);

    private ProductionMapDrawing() {
    }

    public static Colors colors(MapState state) {
        if (state == null) {
            return NONE;
        }
        return switch (state) {
            case DONE -> DONE;
            case IN_PROGRESS -> IN_PROGRESS;
            case PENDING -> PENDING;
            case UNKNOWN -> NONE;
        };
    }

    /** Lo que separa como poco dos postes con su codigo debajo: mas juntos, el segundo no lo lleva. */
    static final int LABEL_GAP = 58;
    /** El dibujo a escala de KP mas ancho que se pinta: mas alla, la escala se encoge. */
    static final int MAX_SCALED_WIDTH = 40000;

    /**
     * El marco comun de varias vias que se dibujan alineadas por su KP: donde empieza y acaba la kilometracion de
     * todas (sus postes y sus cantones) y cuantos pixeles es un metro. La escala sale del vano mas habitual, que
     * queda a la distancia de siempre entre dos postes, y se encoge si el dibujo saldria demasiado ancho.
     */
    public record Frame(double originKp, double endKp, double scale) {

        /** Nulo si ninguna via tiene un KP con el que medir. */
        public static Frame of(List<TrackMapDto> maps) {
            List<Double> kps = new ArrayList<>();
            List<Double> lengths = new ArrayList<>();
            for (TrackMapDto map : maps) {
                map.poles().forEach(pole -> add(kps, pole.kp()));
                for (TrackMapDto.WireRun run : map.wireRuns()) {
                    add(kps, run.startKp());
                    add(kps, run.endKp());
                }
                map.spans().stream().filter(span -> span.lengthM() != null && span.lengthM().signum() > 0)
                        .forEach(span -> lengths.add(span.lengthM().doubleValue()));
            }
            if (kps.isEmpty()) {
                return null;
            }
            double origin = kps.stream().mapToDouble(Double::doubleValue).min().orElse(0);
            double end = kps.stream().mapToDouble(Double::doubleValue).max().orElse(0);
            lengths.sort(Double::compare);
            double typical = lengths.isEmpty() ? 50 : lengths.get(lengths.size() / 2);
            double scale = STEP / typical;
            return new Frame(origin, end, end > origin ? Math.min(scale, MAX_SCALED_WIDTH / (end - origin)) : scale);
        }

        private static void add(List<Double> kps, BigDecimal kp) {
            if (kp != null) {
                kps.add(kp.doubleValue());
            }
        }

        double x(BigDecimal kp) {
            return MARGIN + (kp.doubleValue() - originKp) * scale;
        }
    }

    /**
     * El eje de un dibujo: donde va cada poste y cada cosa. Sin marco, los postes a distancia uniforme y todo en
     * la posicion que dio el servicio. Con marco (varias vias alineadas, o una via sin postes, que solo tiene los
     * KP de sus cantones), cada cosa en su KP, a la escala comun: un poste sin KP, a medio paso del anterior.
     */
    static final class Axis {
        final Frame frame;
        final double width;
        final double[] poleXs;

        Axis(TrackMapDto map, Frame given) {
            frame = given != null ? given : map.poles().isEmpty() ? Frame.of(List.of(map)) : null;
            poleXs = new double[map.poles().size()];
            for (int index = 0; index < poleXs.length; index++) {
                BigDecimal kp = map.poles().get(index).kp();
                poleXs[index] = frame == null ? x(index) : kp != null ? frame.x(kp) : index == 0 ? MARGIN : poleXs[index - 1] + STEP / 2.0;
            }
            width = frame == null ? MARGIN * 2 + Math.max(poleXs.length - 1, 0) * (double) STEP
                    : MARGIN * 2 + Math.max(frame.endKp() - frame.originKp(), 0) * frame.scale();
        }

        boolean byKp() {
            return frame != null;
        }

        /** Los dos extremos de la banda de un canton; nulo si no se puede situar. */
        double[] band(TrackMapDto.WireRun run) {
            if (frame != null) {
                return run.startKp() == null || run.endKp() == null ? null : new double[]{frame.x(run.startKp()), frame.x(run.endKp())};
            }
            return run.startPosition() == null || run.endPosition() == null ? null : new double[]{x(run.startPosition()), x(run.endPosition())};
        }

        /** Los dos extremos de un trozo tendido de un canton; nulo si no se puede situar. */
        double[] segment(TrackMapDto.Segment segment) {
            if (frame != null) {
                return segment.fromKp() == null || segment.toKp() == null ? null : new double[]{frame.x(segment.fromKp()), frame.x(segment.toKp())};
            }
            return segment.startPosition() == null || segment.endPosition() == null ? null
                    : new double[]{x(segment.startPosition()), x(segment.endPosition())};
        }

        /** Donde va un equipo: en su poste, o donde cae suelto sobre el eje; nulo si no se puede situar. */
        Double device(TrackMapDto.Device device, List<TrackMapDto.Pole> poles) {
            if (device.poleId() != null) {
                for (int index = 0; index < poles.size(); index++) {
                    if (device.poleId().equals(poles.get(index).id())) {
                        return poleXs[index];
                    }
                }
            }
            if (frame != null) {
                return device.kp() == null ? null : frame.x(device.kp());
            }
            return device.position() == null ? null : x(device.position());
        }
    }

    static int width(TrackMapDto map) {
        return (int) Math.ceil(new Axis(map, null).width);
    }

    static int poleTop(TrackMapDto map) {
        return BANDS_TOP + Math.max(map.lanes(), 1) * (LANE_HEIGHT + LANE_GAP) + 46;
    }

    static int height(TrackMapDto map) {
        return poleTop(map) + 96 + 72;
    }

    /** De una posicion del eje de los postes (la del servicio) a su x. */
    static double x(BigDecimal position) {
        return MARGIN + position.doubleValue() * STEP;
    }

    static double x(int index) {
        return MARGIN + (double) index * STEP;
    }

    public static String svg(String label, TrackMapDto map) {
        return svg(label, map, "production-map-sleepers");
    }

    /** @param patternId el id del patron de las traviesas, unico en la pagina: varias vias se dibujan juntas */
    public static String svg(String label, TrackMapDto map, String patternId) {
        return svg(label, map, patternId, null);
    }

    /** @param frame el marco comun de las vias alineadas por KP; nulo para el eje uniforme */
    public static String svg(String label, TrackMapDto map, String patternId, Frame frame) {
        Axis axis = new Axis(map, frame);
        int width = (int) Math.ceil(axis.width);
        int height = height(map);
        int poleTop = poleTop(map);
        int messengerY = poleTop + 10;
        int contactY = poleTop + 38;
        int groundY = poleTop + 96;
        StringBuilder svg = new StringBuilder(1024 + map.poles().size() * 1400);
        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" aria-label=\"").append(esc(label)).append("\" data-axis=\"")
                .append(axis.byKp() ? "kp" : "uniform").append("\" width=\"").append(width)
                .append("\" height=\"").append(height).append("\" viewBox=\"0 0 ").append(width).append(' ').append(height).append("\">")
                .append("<defs><pattern id=\"").append(esc(patternId)).append("\" width=\"14\" height=\"7\" patternUnits=\"userSpaceOnUse\">")
                .append("<rect width=\"14\" height=\"7\" fill=\"#dee2e6\"/><rect x=\"4\" width=\"6\" height=\"7\" fill=\"#adb5bd\"/></pattern></defs>")
                .append("<text x=\"8\" y=\"14\" ").append(FONT).append(" font-size=\"11\" fill=\"currentColor\" opacity=\"0.6\">")
                .append(map.wireRuns().isEmpty() ? "Sin cantones dados de alta en esta via" : "Cantones").append("</text>");
        for (TrackMapDto.WireRun run : map.wireRuns()) {
            band(svg, run, axis.band(run), messengerY, axis);
        }
        svg.append("<rect x=\"0\" y=\"").append(groundY + 2).append("\" width=\"").append(width)
                .append("\" height=\"7\" fill=\"url(#").append(esc(patternId)).append(")\"/><line x1=\"0\" y1=\"").append(groundY).append("\" x2=\"").append(width)
                .append("\" y2=\"").append(groundY).append("\" stroke=\"#495057\" stroke-width=\"3\"/>");
        for (TrackMapDto.Span span : map.spans()) {
            if (span.index() >= 0 && span.index() + 1 < map.poles().size()) {
                span(svg, span, map.poles().get(span.index()), map.poles().get(span.index() + 1), axis.poleXs[span.index()],
                        axis.poleXs[span.index() + 1], messengerY, contactY, groundY);
            }
        }
        // A escala de KP dos postes pueden quedar muy juntos: el segundo no lleva su codigo debajo, para no pisarse.
        double lastLabel = Double.NEGATIVE_INFINITY;
        for (int index = 0; index < map.poles().size(); index++) {
            boolean labelled = axis.poleXs[index] - lastLabel >= LABEL_GAP;
            if (labelled) {
                lastLabel = axis.poleXs[index];
            }
            pole(svg, map.poles().get(index), axis.poleXs[index], labelled, poleTop, messengerY, contactY, groundY);
        }
        List<Integer> slots = slots(map.devices());
        for (int index = 0; index < map.devices().size(); index++) {
            device(svg, map.devices().get(index), axis.device(map.devices().get(index), map.poles()), slots.get(index), poleTop, messengerY, contactY);
        }
        return svg.append("</svg>").toString();
    }

    private static void band(StringBuilder svg, TrackMapDto.WireRun run, double[] ends, int messengerY, Axis axis) {
        if (ends == null) {
            return;
        }
        double from = Math.min(ends[0], ends[1]);
        double bandWidth = Math.max(Math.max(ends[0], ends[1]) - from, 6);
        int y = BANDS_TOP + run.lane() * (LANE_HEIGHT + LANE_GAP);
        Colors colors = colors(run.state());
        double filled = bandWidth * ProductionFormats.fraction(run.ratio());
        svg.append("<g data-kind=\"wire-run\" data-state=\"").append(stateName(run.state())).append("\" opacity=\"").append(run.isEnabled() ? "1" : "0.45")
                .append("\"><title>").append(esc(wireRunTitle(run))).append("</title>");
        for (double edge : new double[]{from, from + bandWidth}) {
            svg.append("<line x1=\"").append(n(edge)).append("\" y1=\"").append(y + LANE_HEIGHT).append("\" x2=\"").append(n(edge)).append("\" y2=\"")
                    .append(messengerY).append("\" stroke=\"").append(colors.stroke()).append("\" stroke-width=\"1\" stroke-dasharray=\"2 3\"/>");
        }
        svg.append("<rect x=\"").append(n(from)).append("\" y=\"").append(y).append("\" width=\"").append(n(bandWidth)).append("\" height=\"")
                .append(LANE_HEIGHT).append("\" rx=\"6\" fill=\"#f1f3f5\" stroke=\"").append(colors.stroke()).append("\" stroke-width=\"1.5\"/>");
        if (run.segments() == null) {
            // Un servicio anterior no dice por donde va lo tendido: desde el inicio, por su avance.
            if (filled > 0) {
                svg.append("<rect x=\"").append(n(from)).append("\" y=\"").append(y).append("\" width=\"").append(n(filled)).append("\" height=\"")
                        .append(LANE_HEIGHT).append("\" rx=\"6\" fill=\"").append(colors.fill()).append("\"/>");
            }
        } else {
            for (TrackMapDto.Segment segment : run.segments()) {
                double[] piece = axis.segment(segment);
                if (piece == null) {
                    continue;
                }
                // Recortado a la banda: un trozo nunca se sale de su canton.
                double low = Math.max(Math.min(piece[0], piece[1]), from);
                double high = Math.min(Math.max(piece[0], piece[1]), from + bandWidth);
                if (high > low) {
                    svg.append("<rect data-kind=\"wire-run-segment\" data-state=\"").append(stateName(segment.state())).append("\" data-assumed=\"")
                            .append(segment.isAssumed()).append("\" x=\"").append(n(low)).append("\" y=\"").append(y + 1).append("\" width=\"")
                            .append(n(high - low)).append("\" height=\"").append(LANE_HEIGHT - 2).append("\" fill=\"")
                            .append(colors(segment.state()).fill()).append("\" opacity=\"").append(segment.isAssumed() ? "0.55" : "1").append("\"/>");
                }
            }
        }
        String text = bandWidth < 96 ? run.code() : ProductionFormats.join(run.code(), ProductionFormats.percent(run.ratio()));
        svg.append("<text x=\"").append(n(from + bandWidth / 2)).append("\" y=\"").append(y + 15).append("\" ").append(FONT)
                .append(" font-size=\"11\" font-weight=\"600\" fill=\"#212529\" text-anchor=\"middle\">").append(esc(text)).append("</text></g>");
    }

    private static void span(StringBuilder svg, TrackMapDto.Span span, TrackMapDto.Pole from, TrackMapDto.Pole to, double fromX, double toX,
                             int messengerY, int contactY, int groundY) {
        boolean none = span.state() == null;
        Colors colors = colors(span.state());
        String dash = none ? " stroke-dasharray=\"5 5\"" : "";
        // La catenaria como es: la rigida es una barra, la tranviaria no lleva sustentador ni pendolas.
        boolean rigid = span.system() == WireSystem.RIGID;
        boolean flexible = !rigid && span.system() != WireSystem.TRAMWAY;
        svg.append("<g data-kind=\"span\" data-state=\"").append(stateName(span.state())).append("\" data-system=\"")
                .append(span.system() == null ? "" : span.system().name()).append("\"><title>").append(esc(spanTitle(span, from, to))).append("</title>");
        if (flexible) {
            svg.append("<path d=\"M").append(n(fromX)).append(' ').append(messengerY).append(" Q").append(n((fromX + toX) / 2)).append(' ')
                    .append(messengerY + SAG * 2).append(' ').append(n(toX)).append(' ').append(messengerY).append("\" fill=\"none\" stroke=\"")
                    .append(colors.stroke()).append("\" stroke-width=\"2\"").append(dash).append("/>");
        }
        if (rigid) {
            svg.append("<rect data-kind=\"rigid-bar\" x=\"").append(n(Math.min(fromX, toX))).append("\" y=\"").append(contactY - 5).append("\" width=\"")
                    .append(n(Math.abs(toX - fromX))).append("\" height=\"7\" rx=\"1.5\" fill=\"")
                    .append("none".equals(colors.fill()) ? PENDING.fill() : colors.fill()).append("\" stroke=\"").append(colors.stroke())
                    .append("\" stroke-width=\"1.5\"/>");
        } else {
            svg.append("<line x1=\"").append(n(fromX)).append("\" y1=\"").append(contactY).append("\" x2=\"").append(n(toX)).append("\" y2=\"")
                    .append(contactY).append("\" stroke=\"").append(colors.stroke()).append("\" stroke-width=\"2.5\"").append(dash).append("/>");
        }
        if (!none && flexible) {
            // Las pendolas: a un cuarto, a la mitad y a tres cuartos, desde la altura del sustentador en ese punto de su curva.
            for (double fraction : new double[]{0.25, 0.5, 0.75}) {
                double dropperX = fromX + (toX - fromX) * fraction;
                svg.append("<line data-kind=\"dropper\" x1=\"").append(n(dropperX)).append("\" y1=\"").append(n(messengerY + SAG * 4 * fraction * (1 - fraction)))
                        .append("\" x2=\"").append(n(dropperX)).append("\" y2=\"").append(contactY).append("\" stroke=\"").append(colors.stroke())
                        .append("\" stroke-width=\"1\"/>");
            }
        }
        // Un rectangulo que no se ve, para que todo el vano diga su titulo y no solo sus hilos.
        svg.append("<rect x=\"").append(n(fromX)).append("\" y=\"").append(messengerY).append("\" width=\"").append(n(toX - fromX)).append("\" height=\"")
                .append(contactY - messengerY).append("\" fill=\"transparent\"/>");
        if (span.lengthM() != null && Math.abs(toX - fromX) >= 44) {
            svg.append("<text x=\"").append(n((fromX + toX) / 2)).append("\" y=\"").append(groundY + 62).append("\" ").append(FONT)
                    .append(" font-size=\"9\" fill=\"currentColor\" opacity=\"0.6\" text-anchor=\"middle\">")
                    .append(esc(ProductionFormats.quantity(span.lengthM(), WorkUnit.METRE))).append("</text>");
        }
        svg.append("</g>");
    }

    private static void pole(StringBuilder svg, TrackMapDto.Pole pole, double x, boolean labelled, int poleTop, int messengerY, int contactY,
                             int groundY) {
        double mast = x - MAST_OFFSET;
        TrackMapDto.Part foundation = pole.part(WorkStage.FOUNDATION);
        TrackMapDto.Part own = pole.part(WorkStage.POLE);
        Colors mastColors = colors(own == null ? null : own.state());
        String mastFill = "none".equals(mastColors.fill()) ? PENDING.fill() : mastColors.fill();
        if (pole.isRigid()) {
            // Un soporte de catenaria rigida cuelga del techo del tunel: ni poste ni mensula.
            svg.append("<g data-kind=\"pole\" data-rigid=\"true\" data-state=\"").append(stateName(pole.state())).append("\" opacity=\"")
                    .append(pole.isEnabled() ? "1" : "0.45").append("\"><title>").append(esc(poleTitle(pole))).append("</title><rect x=\"")
                    .append(n(x - 16)).append("\" y=\"").append(poleTop - 4).append("\" width=\"32\" height=\"5\" rx=\"1\" fill=\"#adb5bd\"/>")
                    .append("<rect data-part=\"POLE\" data-state=\"").append(stateName(own == null ? null : own.state())).append("\" x=\"")
                    .append(n(x - 3)).append("\" y=\"").append(poleTop + 1).append("\" width=\"6\" height=\"").append(contactY - poleTop - 6)
                    .append("\" rx=\"1\" fill=\"").append(mastFill).append("\" stroke=\"").append(mastColors.stroke()).append("\" stroke-width=\"1.5\"/>");
            if (labelled) {
                svg.append("<text x=\"").append(n(x)).append("\" y=\"").append(groundY + 30).append("\" ").append(FONT)
                        .append(" font-size=\"11\" font-weight=\"600\" fill=\"currentColor\" text-anchor=\"middle\">").append(esc(pole.code())).append("</text>");
            }
            if (labelled && pole.kp() != null) {
                svg.append("<text x=\"").append(n(x)).append("\" y=\"").append(groundY + 44)
                        .append("\" ").append(FONT).append(" font-size=\"10\" fill=\"currentColor\" opacity=\"0.75\" text-anchor=\"middle\">")
                        .append(esc(ProductionFormats.number(pole.kp()))).append("</text>");
            }
            svg.append("</g>");
            return;
        }
        svg.append("<g data-kind=\"pole\" data-state=\"").append(stateName(pole.state())).append("\" opacity=\"").append(pole.isEnabled() ? "1" : "0.45")
                .append("\"><title>").append(esc(poleTitle(pole))).append("</title>");
        if (pole.hasAnchorage()) {
            svg.append("<g data-kind=\"anchorage\"><line x1=\"").append(n(mast)).append("\" y1=\"").append(poleTop + 6).append("\" x2=\"")
                    .append(n(mast - 22)).append("\" y2=\"").append(groundY).append("\" stroke=\"#868e96\" stroke-width=\"1.5\"/><rect x=\"")
                    .append(n(mast - 27)).append("\" y=\"").append(groundY - 1).append("\" width=\"10\" height=\"8\" rx=\"1.5\" fill=\"#868e96\"/></g>");
        }
        if (foundation != null) {
            Colors colors = colors(foundation.state());
            svg.append("<rect data-part=\"FOUNDATION\" data-state=\"").append(stateName(foundation.state())).append("\" x=\"").append(n(mast - 10))
                    .append("\" y=\"").append(groundY - 2).append("\" width=\"20\" height=\"15\" rx=\"2\" fill=\"").append(colors.fill())
                    .append("\" stroke=\"").append(colors.stroke()).append("\" stroke-width=\"1.5\"/>");
        }
        svg.append("<rect data-part=\"POLE\" data-state=\"").append(stateName(own == null ? null : own.state())).append("\" x=\"").append(n(mast - 3))
                .append("\" y=\"").append(poleTop).append("\" width=\"6\" height=\"").append(groundY - poleTop - 2).append("\" rx=\"1\" fill=\"")
                .append(mastFill).append("\" stroke=\"").append(mastColors.stroke()).append("\" stroke-width=\"1.5\"/>");
        if (pole.hasPortal()) {
            svg.append("<rect data-kind=\"portal\" x=\"").append(n(mast - 6)).append("\" y=\"").append(poleTop - 7).append("\" width=\"")
                    .append(MAST_OFFSET + 22).append("\" height=\"5\" rx=\"1\" fill=\"").append(mastFill).append("\" stroke=\"").append(mastColors.stroke())
                    .append("\" stroke-width=\"1.5\"/>");
        }
        // Las mensulas de un mismo poste, una detras de otra a lo largo de la via: la primera en su eje.
        List<TrackMapDto.Cantilever> arms = pole.arms();
        for (int index = 0; index < arms.size(); index++) {
            TrackMapDto.Cantilever arm = arms.get(index);
            MapState state = arm.part() == null ? null : arm.part().state();
            double tip = x + index * CANTILEVER_STEP;
            svg.append("<g data-part=\"CANTILEVER\" data-state=\"").append(stateName(state)).append("\" fill=\"none\" stroke=\"")
                    .append(colors(state).stroke()).append("\" stroke-width=\"2.5\" stroke-linecap=\"round\" opacity=\"")
                    .append(arm.isEnabled() ? "1" : "0.45").append("\"><path d=\"M").append(n(mast))
                    .append(' ').append(messengerY + 4).append(" L").append(n(tip + 3)).append(' ').append(messengerY).append("\"/><path d=\"M")
                    .append(n(mast)).append(' ').append(contactY + 8).append(" L").append(n(tip - 1)).append(' ').append(messengerY + 1)
                    .append("\"/><path d=\"M").append(n(mast)).append(' ').append(contactY).append(" L").append(n(tip + 3)).append(' ').append(contactY)
                    .append("\"/>");
            if (index > 0) {
                svg.append("<circle cx=\"").append(n(tip)).append("\" cy=\"").append(messengerY).append("\" r=\"2\" fill=\"#495057\" stroke=\"none\"/>")
                        .append("<circle cx=\"").append(n(tip)).append("\" cy=\"").append(contactY).append("\" r=\"2\" fill=\"#495057\" stroke=\"none\"/>");
            }
            svg.append("</g>");
        }
        if (arms.size() > 1) {
            svg.append("<text data-kind=\"cantilever-count\" x=\"").append(n(x + (arms.size() - 1) * CANTILEVER_STEP + 7)).append("\" y=\"")
                    .append(messengerY - 7).append("\" ").append(FONT).append(" font-size=\"9\" font-weight=\"600\" fill=\"currentColor\">×")
                    .append(arms.size()).append("</text>");
        }
        svg.append("<circle cx=\"").append(n(x)).append("\" cy=\"").append(messengerY).append("\" r=\"2.5\" fill=\"#495057\"/><circle cx=\"").append(n(x))
                .append("\" cy=\"").append(contactY).append("\" r=\"2.5\" fill=\"#495057\"/>");
        if (labelled) {
            svg.append("<text x=\"").append(n(x - MAST_OFFSET / 2.0)).append("\" y=\"")
                    .append(groundY + 30).append("\" ").append(FONT).append(" font-size=\"11\" font-weight=\"600\" fill=\"currentColor\" text-anchor=\"middle\">")
                    .append(esc(pole.code())).append("</text>");
        }
        if (labelled && pole.kp() != null) {
            svg.append("<text x=\"").append(n(x - MAST_OFFSET / 2.0)).append("\" y=\"").append(groundY + 44)
                    .append("\" ").append(FONT).append(" font-size=\"10\" fill=\"currentColor\" opacity=\"0.75\" text-anchor=\"middle\">")
                    .append(esc(ProductionFormats.number(pole.kp()))).append("</text>");
        }
        svg.append("</g>");
    }

    private static void device(StringBuilder svg, TrackMapDto.Device device, Double at, int slot, int poleTop, int messengerY, int contactY) {
        if (at == null) {
            return;
        }
        Colors colors = colors(device.part() == null ? null : device.part().state());
        String fill = "none".equals(colors.fill()) ? PENDING.fill() : colors.fill();
        svg.append("<g data-kind=\"device\" data-type=\"").append(device.type() == null ? "" : device.type().name()).append("\" data-state=\"")
                .append(stateName(device.part() == null ? null : device.part().state())).append("\" opacity=\"").append(device.isEnabled() ? "1" : "0.45")
                .append("\"><title>").append(esc(deviceTitle(device))).append("</title>");
        String text = "\" " + FONT + " font-size=\"9\" font-weight=\"600\" fill=\"currentColor\" text-anchor=\"middle\">";
        if (device.type() == WorkElementType.SECTION_INSULATOR) {
            double x = at + slot * 14;
            svg.append("<rect x=\"").append(n(x - 5)).append("\" y=\"").append(contactY - 7).append("\" width=\"10\" height=\"14\" rx=\"2\" fill=\"")
                    .append(fill).append("\" stroke=\"").append(colors.stroke()).append("\" stroke-width=\"1.5\"/><text x=\"").append(n(x)).append("\" y=\"")
                    .append(contactY + 19).append(text).append(esc(device.code())).append("</text></g>");
            return;
        }
        // Un seccionador: un rombo encima de la catenaria, sobre su poste o donde cae su kp.
        double x = at + (device.poleId() == null ? 0 : 12);
        int y = poleTop - 14 - slot * 26;
        svg.append("<line x1=\"").append(n(x)).append("\" y1=\"").append(y + 7).append("\" x2=\"").append(n(x)).append("\" y2=\"").append(messengerY)
                .append("\" stroke=\"").append(colors.stroke()).append("\" stroke-width=\"1\"/><path d=\"M").append(n(x)).append(' ').append(y - 7)
                .append(" L").append(n(x + 7)).append(' ').append(y).append(" L").append(n(x)).append(' ').append(y + 7).append(" L").append(n(x - 7))
                .append(' ').append(y).append(" Z\" fill=\"").append(fill).append("\" stroke=\"").append(colors.stroke())
                .append("\" stroke-width=\"1.5\"/><text x=\"").append(n(x)).append("\" y=\"").append(y - 10).append(text).append(esc(device.code()))
                .append("</text></g>");
    }

    /**
     * El hueco de cada equipo sobre su punto, para que dos seccionadores del mismo poste no se pinten uno encima
     * de otro: el primero abajo y los demas encima, en el orden del servicio.
     */
    public static List<Integer> slots(List<TrackMapDto.Device> devices) {
        Map<String, Integer> taken = new HashMap<>();
        List<Integer> slots = new ArrayList<>();
        for (TrackMapDto.Device device : devices) {
            String key = device.type() + ":" + (device.position() == null ? null : device.position().stripTrailingZeros().toPlainString());
            slots.add(taken.merge(key, 1, Integer::sum) - 1);
        }
        return slots;
    }

    // ------------------------------------------------------------------------------------------ lo que dice

    /** «Cimentacion: 3 de 3» o «Poste: 1 de 3 (1 en borrador). Falta: Vestido de poste, Puesta a tierra». */
    static String partText(String label, TrackMapDto.Part part) {
        if (part == null) {
            return "";
        }
        String draft = part.draft() != null && part.draft() > 0 ? " (" + part.draft() + " en borrador)" : "";
        String pending = part.pending().isEmpty() ? "" : ". Falta: " + String.join(", ", part.pending());
        return label + ": " + count(part.done()) + " de " + count(part.total()) + draft + pending;
    }

    static String poleTitle(TrackMapDto.Pole pole) {
        int cantilevers = pole.cantilevers() == null ? 0 : pole.cantilevers();
        StringBuilder title = new StringBuilder(ProductionFormats.join(pole.code(), pole.kp() == null ? null : "KP " + ProductionFormats.number(pole.kp()),
                pole.state() == null ? "Nada que hacer" : pole.state().label(), pole.isRigid() ? "soporte de catenaria rigida" : null,
                pole.hasAnchorage() ? "anclaje de catenaria" : null,
                pole.hasPortal() ? "portico" : null, cantilevers == 0 ? null : cantilevers == 1 ? "1 mensula" : cantilevers + " mensulas",
                pole.isEnabled() ? null : "retirado en el origen"));
        for (WorkStage stage : POLE_STAGES) {
            String part = partText(stage.label(), pole.part(stage));
            if (!part.isEmpty()) {
                title.append('\n').append(part);
            }
        }
        // Con mas de una mensula, cada una dice lo suyo debajo de la suma.
        if (pole.cantileverParts().size() > 1) {
            for (TrackMapDto.Cantilever arm : pole.cantileverParts()) {
                String part = partText(("Mensula " + (arm.code() == null ? "" : arm.code())).trim(), arm.part());
                if (!part.isEmpty()) {
                    title.append('\n').append(part);
                }
            }
        }
        return title.toString();
    }

    static String spanTitle(TrackMapDto.Span span, TrackMapDto.Pole from, TrackMapDto.Pole to) {
        return ProductionFormats.join("Vano " + from.code() + " - " + to.code(),
                span.lengthM() == null ? null : ProductionFormats.quantity(span.lengthM(), WorkUnit.METRE),
                // La catenaria flexible es la de siempre y no se dice; la rigida y la tranviaria, si.
                span.system() == null || span.system() == WireSystem.FLEXIBLE ? null : span.system().label(),
                span.state() == null ? "Sin canton dado de alta" : "Tendido: " + span.state().label() + " (" + String.join(", ", span.wireRuns()) + ")");
    }

    static String deviceTitle(TrackMapDto.Device device) {
        String head = ProductionFormats.join(device.type() == null ? null : device.type().label(), device.code(),
                device.kp() == null ? null : "KP " + ProductionFormats.number(device.kp()),
                device.part() == null || device.part().state() == null ? "Nada que hacer" : device.part().state().label(),
                device.isEnabled() ? null : "retirado en el origen");
        String part = partText("Actividades", device.part());
        return part.isEmpty() ? head : head + "\n" + part;
    }

    public static String wireRunTitle(TrackMapDto.WireRun run) {
        StringBuilder title = new StringBuilder(ProductionFormats.join("Canton " + run.code(), run.systemLabel(),
                "KP " + ProductionFormats.number(run.startKp()) + " a " + ProductionFormats.number(run.endKp()),
                ProductionFormats.quantity(run.lengthM(), WorkUnit.METRE),
                run.state() == null ? null : run.state().label() + " (" + ProductionFormats.percent(run.ratio()) + ")",
                run.isEnabled() ? null : "desactivado"));
        for (TrackMapDto.WireActivity activity : run.activities()) {
            title.append('\n').append(activity.name()).append(": ").append(ProductionFormats.number(activity.done() == null ? BigDecimal.ZERO : activity.done()))
                    .append(" de ").append(ProductionFormats.quantity(run.lengthM(), WorkUnit.METRE)).append(" (")
                    .append(ProductionFormats.percent(activity.ratio())).append(')');
            if (activity.draft() != null && activity.draft().signum() > 0) {
                title.append(" · ").append(ProductionFormats.quantity(activity.draft(), WorkUnit.METRE)).append(" en borrador");
            }
        }
        if (run.segments() != null) {
            for (TrackMapDto.Segment segment : run.segments()) {
                title.append('\n').append(ProductionFormats.join("KP " + ProductionFormats.number(segment.fromKp()) + " a "
                        + ProductionFormats.number(segment.toKp()) + ": " + (segment.state() == null ? "" : segment.state().label().toLowerCase()),
                        segment.isAssumed() ? "sin tramo dicho, se supone desde el inicio" : null));
            }
        }
        return title.toString();
    }

    private static int count(Integer value) {
        return value == null ? 0 : value;
    }

    private static String stateName(MapState state) {
        return state == null ? "" : state.name();
    }

    /** Una coordenada sin decimales de mas, y siempre con punto. */
    private static String n(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.format(Locale.ROOT, "%.2f", value);
    }

    private static String esc(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value);
    }
}
