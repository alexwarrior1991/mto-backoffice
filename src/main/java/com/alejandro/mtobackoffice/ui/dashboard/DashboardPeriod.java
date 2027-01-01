package com.alejandro.mtobackoffice.ui.dashboard;

import com.alejandro.mtobackoffice.ui.support.QueryValues;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * El periodo de un panel. Uno de los de siempre viaja en la URL por su nombre ({@code period=LAST_YEAR}), para que el enlace de
 * «este mes» siga siendo el de este mes; uno a medida, con sus dos dias ({@code from}, {@code to}). Sin nada, el primero de los
 * que ofrece la pantalla ({@link PeriodOptions}). El mismo de {@code ui/dashboard/period.js} de mto-frontend.
 */
public record DashboardPeriod(Kind kind, LocalDate from, LocalDate to) {

    private static final String PERIOD_PARAMETER = "period";
    private static final String FROM_PARAMETER = "from";
    private static final String TO_PARAMETER = "to";

    public enum Kind {
        /** Sin dias: los pone el servicio, del primero al ultimo de la obra. */
        WHOLE("Toda la obra"),
        THIS_YEAR("Este ano"),
        THIS_MONTH("Este mes"),
        LAST_3_MONTHS("Ultimos 3 meses"),
        LAST_12_MONTHS("Ultimos 12 meses"),
        LAST_YEAR("El ano pasado"),
        CUSTOM("A medida");

        private final String label;

        Kind(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    /** Uno de los de siempre: sus dias salen de hoy. */
    public static DashboardPeriod of(Kind kind) {
        return new DashboardPeriod(kind, null, null);
    }

    /** Dos dias a medida, los dos incluidos; uno que falta lo pone el servicio. */
    public static DashboardPeriod between(LocalDate from, LocalDate to) {
        return new DashboardPeriod(Kind.CUSTOM, from, to);
    }

    /** Lo que dice la URL; un nombre que no se ofrece o un dia mal escrito es como no decirlo. */
    public static DashboardPeriod read(QueryValues query, PeriodOptions options) {
        Optional<LocalDate> from = query.date(FROM_PARAMETER);
        Optional<LocalDate> to = query.date(TO_PARAMETER);
        if (from.isPresent() || to.isPresent()) {
            return between(from.orElse(null), to.orElse(null));
        }
        return query.text(PERIOD_PARAMETER)
                .flatMap(name -> options.kinds().stream().filter(kind -> kind != Kind.CUSTOM && kind.name().equals(name)).findFirst())
                .map(DashboardPeriod::of).orElseGet(options::initial);
    }

    /** Lo que viaja en la URL. */
    public Map<String, Object> parameters(PeriodOptions options) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        if (kind == Kind.CUSTOM) {
            parameters.put(FROM_PARAMETER, from);
            parameters.put(TO_PARAMETER, to);
        } else if (kind != options.initial().kind()) {
            parameters.put(PERIOD_PARAMETER, kind);
        }
        return parameters;
    }

    /** El mismo periodo con sus dos dias dichos, siendo hoy ese dia; el de toda la obra no los sabe. */
    public DashboardPeriod on(LocalDate today) {
        return switch (kind) {
            case CUSTOM, WHOLE -> this;
            case THIS_YEAR -> between(today.withDayOfYear(1), today);
            case THIS_MONTH -> between(today.withDayOfMonth(1), today);
            case LAST_3_MONTHS -> between(today.minusMonths(3).plusDays(1), today);
            case LAST_12_MONTHS -> between(today.minusYears(1).plusDays(1), today);
            case LAST_YEAR -> between(today.minusYears(1).withDayOfYear(1), today.withDayOfYear(1).minusDays(1));
        };
    }
}
