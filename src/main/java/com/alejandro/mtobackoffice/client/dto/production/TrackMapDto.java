package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * El mapa de produccion de una via, tal como lo da mto-production ya calculado: sus postes en el orden fisico
 * con como esta cada parte, los vanos entre ellos con el tendido del canton que los cubre, sus seccionadores y
 * aisladores, y sus cantones con donde empiezan y acaban sobre el eje de los postes.
 *
 * <p>El poste {@code i} de la lista esta en la posicion {@code i} del eje, y toda {@code position} es del
 * servicio: aqui no se calcula ninguna.</p>
 */
public record TrackMapDto(Long trackId, Long executionPackageId, BigDecimal ratio, List<Stage> stages, List<Pole> poles, List<Span> spans,
                          List<Device> devices, List<WireRun> wireRuns) {

    public TrackMapDto {
        stages = stages == null ? List.of() : List.copyOf(stages);
        poles = poles == null ? List.of() : List.copyOf(poles);
        spans = spans == null ? List.of() : List.copyOf(spans);
        devices = devices == null ? List.of() : List.copyOf(devices);
        wireRuns = wireRuns == null ? List.of() : List.copyOf(wireRuns);
    }

    /** Cuantos carriles ocupan los cantones: el mayor que dio el servicio, mas uno. */
    public int lanes() {
        return wireRuns.stream().mapToInt(run -> run.lane() + 1).max().orElse(0);
    }

    /** El avance ponderado de una fase con algo que hacer en la via. */
    public record Stage(WorkStage stage, BigDecimal ratio, MapState state) {
    }

    /** Cuantas actividades le aplican a algo, cuantas cuentan, cuantas estan en un borrador y cuales faltan. */
    public record Part(MapState state, Integer total, Integer done, Integer draft, List<String> pending) {

        public Part {
            pending = pending == null ? List.of() : List.copyOf(pending);
        }
    }

    /**
     * Un poste. {@code parts} lleva solo las fases que le aplican, por su nombre tal como llego: una fase que
     * esta aplicacion no conoce no rompe la lectura, y simplemente no se pinta.
     */
    public record Pole(UUID id, String code, BigDecimal kp, Boolean enabled, Boolean anchorage, Boolean portal, Integer cantilevers,
                       MapState state, Map<String, Part> parts, List<Cantilever> cantileverParts, Boolean rigid) {

        public Pole {
            parts = parts == null ? Map.of() : Map.copyOf(parts);
            cantileverParts = cantileverParts == null ? List.of() : List.copyOf(cantileverParts);
        }

        /** Un poste de un servicio que no dice si es un soporte de catenaria rigida. */
        public Pole(UUID id, String code, BigDecimal kp, Boolean enabled, Boolean anchorage, Boolean portal, Integer cantilevers,
                    MapState state, Map<String, Part> parts, List<Cantilever> cantileverParts) {
            this(id, code, kp, enabled, anchorage, portal, cantilevers, state, parts, cantileverParts, null);
        }

        /** Un soporte de catenaria rigida: cuelga del techo, sin poste ni mensula. */
        public boolean isRigid() {
            return Boolean.TRUE.equals(rigid);
        }

        /**
         * Las mensulas que se pintan en el poste, una a una y en el orden del servicio: una doble son dos y una
         * triple, tres, cada una con su estado. De un servicio anterior, que solo da la suma, una sola con el
         * estado de todas.
         */
        public List<Cantilever> arms() {
            if (!cantileverParts.isEmpty()) {
                return cantileverParts;
            }
            Part all = part(WorkStage.CANTILEVER);
            return all == null ? List.of() : List.of(new Cantilever(null, null, true, all));
        }

        /** La parte de una fase; nula si no le aplica. */
        public Part part(WorkStage stage) {
            return parts.get(stage.name());
        }

        public boolean isEnabled() {
            return !Boolean.FALSE.equals(enabled);
        }

        public boolean hasAnchorage() {
            return Boolean.TRUE.equals(anchorage);
        }

        public boolean hasPortal() {
            return Boolean.TRUE.equals(portal);
        }
    }

    /** Una de las mensulas de un poste, con lo suyo. */
    public record Cantilever(UUID id, String code, Boolean enabled, Part part) {

        public boolean isEnabled() {
            return !Boolean.FALSE.equals(enabled);
        }
    }

    /** El vano entre el poste {@code index} y el siguiente; sin {@code state}, no lo cubre ningun canton. */
    public record Span(int index, BigDecimal lengthM, MapState state, List<String> wireRuns, WireSystem system) {

        public Span {
            wireRuns = wireRuns == null ? List.of() : List.copyOf(wireRuns);
        }

        /** Un vano de un servicio que no dice el sistema de su catenaria. */
        public Span(int index, BigDecimal lengthM, MapState state, List<String> wireRuns) {
            this(index, lengthM, state, wireRuns, null);
        }
    }

    /** Un seccionador o un aislador, en su posicion sobre el eje; {@code poleId}, el poste en el que esta. */
    public record Device(UUID id, WorkElementType type, String code, BigDecimal kp, BigDecimal position, UUID poleId, Boolean enabled, Part part) {

        public boolean isEnabled() {
            return !Boolean.FALSE.equals(enabled);
        }
    }

    /**
     * Un trozo de un canton con algo tendido: de que KP a que KP y entre que posiciones del eje, como esta, y si se
     * supone porque nadie dijo donde ({@code assumed}).
     */
    public record Segment(BigDecimal fromKp, BigDecimal toKp, BigDecimal startPosition, BigDecimal endPosition, MapState state,
                          Boolean assumed) {

        public boolean isAssumed() {
            return Boolean.TRUE.equals(assumed);
        }
    }

    /**
     * Un canton: de donde a donde va sobre el eje, su carril, su avance ponderado, sus actividades de tendido y,
     * en {@code segments}, por donde va lo tendido.
     */
    public record WireRun(UUID id, String code, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, BigDecimal startPosition,
                          BigDecimal endPosition, int lane, Boolean enabled, BigDecimal ratio, MapState state, List<WireActivity> activities,
                          List<Segment> segments, WireSystem system) {

        public WireRun {
            activities = activities == null ? List.of() : List.copyOf(activities);
            // Nulo es «el servicio no lo dice» (uno anterior): la banda se rellena entonces por su avance.
            segments = segments == null ? null : List.copyOf(segments);
        }

        /** Un canton de un servicio que no dice por donde va lo tendido. */
        public WireRun(UUID id, String code, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, BigDecimal startPosition,
                       BigDecimal endPosition, int lane, Boolean enabled, BigDecimal ratio, MapState state, List<WireActivity> activities) {
            this(id, code, startKp, endKp, lengthM, startPosition, endPosition, lane, enabled, ratio, state, activities, null, null);
        }

        /** Un canton de un servicio que no dice su sistema. */
        public WireRun(UUID id, String code, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, BigDecimal startPosition,
                       BigDecimal endPosition, int lane, Boolean enabled, BigDecimal ratio, MapState state, List<WireActivity> activities,
                       List<Segment> segments) {
            this(id, code, startKp, endKp, lengthM, startPosition, endPosition, lane, enabled, ratio, state, activities, segments, null);
        }

        /** Su sistema si no es el de siempre: la catenaria flexible no se dice. */
        public String systemLabel() {
            return system == null || system == WireSystem.FLEXIBLE ? null : system.label();
        }

        public boolean isEnabled() {
            return !Boolean.FALSE.equals(enabled);
        }

        /** Lo que le falta: las actividades de tendido que no estan hechas del todo, en su orden. */
        public List<String> pending() {
            return activities.stream().filter(activity -> activity.state() != MapState.DONE).map(WireActivity::name).toList();
        }
    }

    public record WireActivity(String code, String name, BigDecimal done, BigDecimal draft, BigDecimal ratio, MapState state) {
    }
}
