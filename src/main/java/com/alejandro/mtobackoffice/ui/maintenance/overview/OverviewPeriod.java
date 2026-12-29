package com.alejandro.mtobackoffice.ui.maintenance.overview;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * El periodo del panel y del mapa. Uno de los de siempre viaja en la URL por su nombre ({@code period=LAST_YEAR}), para que el
 * enlace de «este mes» siga siendo el de este mes; uno a medida, con sus dos dias ({@code from}, {@code to}). Sin nada, este
 * ano. El mismo de {@code overviewPeriod.js} de mto-frontend.
 */
public record OverviewPeriod(Kind kind, LocalDate from, LocalDate to) {

    public static final OverviewPeriod THIS_YEAR = of(Kind.THIS_YEAR);

    static final String PERIOD_PARAMETER = "period";
    static final String FROM_PARAMETER = "from";
    static final String TO_PARAMETER = "to";

    public enum Kind {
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
    public static OverviewPeriod of(Kind kind) {
        return new OverviewPeriod(kind, null, null);
    }

    /** Dos dias a medida, los dos incluidos; uno que falta lo pone el servicio. */
    public static OverviewPeriod between(LocalDate from, LocalDate to) {
        return new OverviewPeriod(Kind.CUSTOM, from, to);
    }

    /** Lo que dice la URL; un nombre que no se conoce o un dia mal escrito es como no decirlo. */
    static OverviewPeriod read(QueryValues query) {
        Optional<LocalDate> from = query.date(FROM_PARAMETER);
        Optional<LocalDate> to = query.date(TO_PARAMETER);
        if (from.isPresent() || to.isPresent()) {
            return between(from.orElse(null), to.orElse(null));
        }
        return query.text(PERIOD_PARAMETER)
                .flatMap(name -> Arrays.stream(Kind.values()).filter(kind -> kind != Kind.CUSTOM && kind.name().equals(name)).findFirst())
                .map(OverviewPeriod::of).orElse(THIS_YEAR);
    }

    /** Lo que viaja en la URL. */
    Map<String, Object> parameters() {
        Map<String, Object> parameters = new LinkedHashMap<>();
        if (kind == Kind.CUSTOM) {
            parameters.put(FROM_PARAMETER, from);
            parameters.put(TO_PARAMETER, to);
        } else if (kind != Kind.THIS_YEAR) {
            parameters.put(PERIOD_PARAMETER, kind);
        }
        return parameters;
    }

    /** El mismo periodo con sus dos dias dichos, siendo hoy ese dia. */
    OverviewPeriod on(LocalDate today) {
        return switch (kind) {
            case CUSTOM -> this;
            case THIS_YEAR -> between(today.withDayOfYear(1), today);
            case THIS_MONTH -> between(today.withDayOfMonth(1), today);
            case LAST_3_MONTHS -> between(today.minusMonths(3).plusDays(1), today);
            case LAST_12_MONTHS -> between(today.minusYears(1).plusDays(1), today);
            case LAST_YEAR -> between(today.minusYears(1).withDayOfYear(1), today.withDayOfYear(1).minusDays(1));
        };
    }
}
