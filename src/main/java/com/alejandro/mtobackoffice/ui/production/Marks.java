package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.master.KpFormat;
import com.alejandro.mtobackoffice.client.dto.production.CellState;
import com.alejandro.mtobackoffice.client.dto.production.MarkingResultDto;
import com.alejandro.mtobackoffice.client.dto.production.MarkingStatusDto;
import com.alejandro.mtobackoffice.client.dto.production.TrackProgressDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkElementType;
import com.alejandro.mtobackoffice.client.dto.production.WorkScope;
import com.alejandro.mtobackoffice.client.dto.production.WorkUnit;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Las cuentas puras de «Marcar avance», las mismas que {@code marking.js} de mto-frontend: que se puede tocar en cada
 * casilla, que filas caen entre dos postes y como se dice lo que ha hecho el servicio. Que aplica, que falta y que
 * cuenta lo dice mto-production.
 */
public final class Marks {

    private Marks() {
    }

    /** Sobre que se marca uno a uno, en el orden de la obra, y como se nombra. */
    public enum Kind {
        PROFILE("Postes", "poste", "postes", "Del poste", "al poste"),
        CANTILEVER("Mensulas", "mensula", "mensulas", "De la mensula", "a la mensula"),
        DISCONNECTOR("Seccionadores", "seccionador", "seccionadores", "Del seccionador", "al seccionador"),
        SECTION_INSULATOR("Aisladores", "aislador", "aisladores", "Del aislador", "al aislador"),
        WIRE_RUN("Cantones", "canton", "cantones", "Del canton", "al canton");

        private final String label;
        private final String one;
        private final String many;
        private final String from;
        private final String to;

        Kind(String label, String one, String many, String from, String to) {
            this.label = label;
            this.one = one;
            this.many = many;
            this.from = from;
            this.to = to;
        }

        public String label() {
            return label;
        }

        public String one() {
            return one;
        }

        public String many() {
            return many;
        }

        public String from() {
            return from;
        }

        public String to() {
            return to;
        }

        public String count(int count) {
            return count + " " + (count == 1 ? one : many);
        }

        /** Lo de una actividad, por aquello sobre lo que se mide; nulo si no se conoce. */
        public static Kind of(WorkScope scope) {
            return Stream.of(values()).filter(kind -> scope != null && kind.name().equals(scope.name())).findFirst().orElse(null);
        }

        WorkScope scope() {
            return WorkScope.valueOf(name());
        }
    }

    /** Las actividades que se miden sobre eso y tienen algo que hacer en la via: las columnas. */
    static List<TrackProgressDto.Activity> activitiesOf(TrackProgressDto progress, Kind kind) {
        return progress.activities().stream().filter(activity -> activity.scope() == kind.scope()).toList();
    }

    /** Lo que se puede marcar de una vez sobre lo elegido: un poste vale tambien para sus mensulas y sus seccionadores. */
    static List<TrackProgressDto.Activity> bulkActivitiesOf(TrackProgressDto progress, Kind kind) {
        if (kind != Kind.PROFILE) {
            return activitiesOf(progress, kind);
        }
        return Stream.of(Kind.PROFILE, Kind.CANTILEVER, Kind.DISCONNECTOR).flatMap(each -> activitiesOf(progress, each).stream()).toList();
    }

    /** Una fila: un elemento activo o un canton activo, en el orden del servicio. */
    record Row(java.util.UUID id, String name, String kp, TrackProgressDto.Element element, TrackProgressDto.WireRun run) {

        String label() {
            return kp.isEmpty() ? name : name + " (" + kp + ")";
        }

        /** La misma fila antes y despues de releer la via: lo que cambia son sus casillas. */
        @Override
        public boolean equals(Object other) {
            return other instanceof Row row && id.equals(row.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }

    static List<Row> rowsOf(TrackProgressDto progress, Kind kind) {
        if (kind == Kind.WIRE_RUN) {
            return progress.wireRuns().stream().filter(TrackProgressDto.WireRun::isEnabled)
                    .map(run -> new Row(run.id(), run.code(), KpFormat.format(run.startKp()) + " a " + KpFormat.format(run.endKp()), null, run)).toList();
        }
        // El codigo de una mensula se repite en cada poste: se nombra con el suyo.
        var poles = progress.elementsOf(WorkElementType.PROFILE).stream().filter(pole -> pole.sourceEntityId() != null)
                .collect(Collectors.toMap(TrackProgressDto.Element::sourceEntityId, Function.identity(), (first, repeated) -> first));
        return progress.elementsOf(WorkElementType.valueOf(kind.name())).stream().filter(TrackProgressDto.Element::isEnabled).map(element -> {
            TrackProgressDto.Element pole = kind == Kind.PROFILE || element.parentSourceId() == null ? null : poles.get(element.parentSourceId());
            return new Row(element.id(), pole == null ? element.code() : element.code() + " · poste " + pole.code(), KpFormat.format(element.kp()), element,
                    null);
        }).toList();
    }

    /** Lo que se puede marcar en la via: cada cosa con algo y con alguna actividad. */
    static List<Kind> kindsOf(TrackProgressDto progress) {
        return Stream.of(Kind.values()).filter(kind -> !rowsOf(progress, kind).isEmpty() && !activitiesOf(progress, kind).isEmpty()).toList();
    }

    /** Que hay en una casilla: lo que falta se marca, lo puesto a mano se quita, y lo de un parte se cambia en su parte. */
    enum Mark {
        NONE, PENDING, MANUAL, REPORT, DRAFT
    }

    static Mark markOf(TrackProgressDto.Cell cell) {
        if (cell == null) {
            return Mark.NONE;
        }
        if (cell.markingId() != null) {
            return Mark.MANUAL;
        }
        if (cell.state() == CellState.DONE) {
            return Mark.REPORT;
        }
        return cell.state() == CellState.DRAFT ? Mark.DRAFT : Mark.PENDING;
    }

    /** Los metros de una actividad en un canton: hechos, en un borrador, a mano, y los que faltan. */
    record RunCell(BigDecimal done, BigDecimal draft, BigDecimal manual, BigDecimal length, BigDecimal missing) {

        /** Con algo que falte, se marca; entero y con algo a mano, se quita; si no, es de los partes. */
        Mark mark() {
            if (missing.signum() > 0) {
                return Mark.PENDING;
            }
            if (manual.signum() > 0) {
                return Mark.MANUAL;
            }
            return draft.signum() > 0 ? Mark.DRAFT : Mark.REPORT;
        }
    }

    /** Nulo si la actividad no le aplica: el servicio no la da en sus metros. */
    static RunCell runCell(TrackProgressDto.WireRun run, String activityCode) {
        TrackProgressDto.Metres metres = run.metres().get(activityCode);
        if (metres == null) {
            return null;
        }
        BigDecimal done = orZero(metres.done());
        BigDecimal draft = orZero(metres.draft());
        BigDecimal length = orZero(run.lengthM());
        return new RunCell(done, draft, orZero(metres.manual()), length, length.subtract(done).subtract(draft).max(BigDecimal.ZERO));
    }

    /** Las filas de una a otra, las dos incluidas y en cualquier sentido. Con una sola dicha, esa. */
    public static <T> List<T> between(List<T> rows, T from, T to) {
        int first = from == null ? -1 : rows.indexOf(from);
        int last = to == null ? -1 : rows.indexOf(to);
        if (first < 0 && last < 0) {
            return List.of();
        }
        first = first < 0 ? last : first;
        last = last < 0 ? first : last;
        return rows.subList(Math.min(first, last), Math.max(first, last) + 1);
    }

    /** «72 ud y 6300 m»: lo que suma un dato de varias actividades, cada unidad por su lado; vacio si no hay nada. */
    private static <T> String amount(List<T> lines, Function<T, WorkUnit> unit, Function<T, BigDecimal> value) {
        List<String> parts = new ArrayList<>();
        for (WorkUnit each : List.of(WorkUnit.UNIT, WorkUnit.METRE)) {
            BigDecimal total = lines.stream().filter(line -> unit.apply(line) == each).map(value).map(Marks::orZero).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (total.signum() > 0) {
                parts.add(ProductionFormats.quantity(total, each));
            }
        }
        return String.join(" y ", parts);
    }

    static String pendingText(List<MarkingStatusDto.Activity> activities) {
        return amount(activities, MarkingStatusDto.Activity::unit, MarkingStatusDto.Activity::pending);
    }

    static String draftText(List<MarkingStatusDto.Activity> activities) {
        return amount(activities, MarkingStatusDto.Activity::unit, MarkingStatusDto.Activity::draft);
    }

    /** Lo que se dice al acabar; {@code done} es falso si no cambio nada, con el porque. */
    public record Outcome(boolean done, String message) {
    }

    public static Outcome marked(MarkingResultDto result) {
        String changed = amountOf(result, MarkingResultDto.Line::changed);
        String draft = amountOf(result, MarkingResultDto.Line::draft);
        if (changed.isEmpty()) {
            return new Outcome(false, !draft.isEmpty() ? "No habia nada que marcar: lo que falta esta en un parte en borrador."
                    : !amountOf(result, MarkingResultDto.Line::alreadyDone).isEmpty() ? "No habia nada que marcar: ya estaba hecho."
                    : "No habia nada que marcar: esa actividad no aplica ahi.");
        }
        return new Outcome(true, "Marcado como hecho: " + what(result, changed) + "."
                + (draft.isEmpty() ? "" : " En un parte en borrador hay " + draft + ", que no se tocan."));
    }

    public static Outcome cleared(MarkingResultDto result) {
        String changed = amountOf(result, MarkingResultDto.Line::changed);
        boolean ofReports = !amountOf(result, MarkingResultDto.Line::alreadyDone).isEmpty() || !amountOf(result, MarkingResultDto.Line::draft).isEmpty();
        if (changed.isEmpty()) {
            return new Outcome(false, ofReports ? "No se ha desmarcado nada: es de un parte diario, y se cambia en su parte."
                    : "No habia nada marcado a mano ahi.");
        }
        return new Outcome(true, "Desmarcado: " + what(result, changed) + "." + (ofReports ? " Lo de un parte diario sigue como estaba." : ""));
    }

    private static String amountOf(MarkingResultDto result, Function<MarkingResultDto.Line, BigDecimal> value) {
        return amount(result.lines(), MarkingResultDto.Line::unit, value);
    }

    private static String what(MarkingResultDto result, String changed) {
        List<MarkingResultDto.Line> lines = result.lines().stream().filter(line -> orZero(line.changed()).signum() > 0).toList();
        return lines.size() == 1 ? lines.getFirst().activityName() + ", " + changed : changed + " en " + lines.size() + " actividades";
    }

    static BigDecimal orZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
