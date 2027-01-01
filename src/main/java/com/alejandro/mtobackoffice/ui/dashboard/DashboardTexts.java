package com.alejandro.mtobackoffice.ui.dashboard;

import com.alejandro.mtobackoffice.ui.support.Formats;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/** Como se dicen las cifras y los dias de los paneles, igual que en mto-frontend ({@code chartMath.js} y {@code period.js}). */
public final class DashboardTexts {

    /** Lo que no hay. */
    public static final String NONE = "—";

    private static final List<String> MONTHS = List.of("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic");

    private DashboardTexts() {
    }

    public static String period(LocalDate from, LocalDate to) {
        return "del " + Formats.date(from) + " al " + Formats.date(to);
    }

    /** «mar», y con su ano si el periodo pasa de uno. */
    public static String month(YearMonth month, boolean withYear) {
        String name = MONTHS.get(month.getMonthValue() - 1);
        return withYear ? "%s %02d".formatted(name, month.getYear() % 100) : name;
    }

    /** Si unos meses pasan de un ano, y cada uno tiene que decir el suyo. */
    public static boolean spanYears(List<YearMonth> months) {
        return months.stream().map(YearMonth::getYear).distinct().count() > 1;
    }

    /** «jul 2027», el mes de un dia; una raya si no hay dia. */
    public static String monthOf(LocalDate day) {
        return day == null ? NONE : MONTHS.get(day.getMonthValue() - 1) + " " + day.getYear();
    }

    /** Una fraccion como porcentaje sin decimales, «48 %»; una raya si no hay de que. */
    public static String percent(BigDecimal ratio) {
        return ratio == null ? NONE : ratio.movePointRight(2).setScale(0, RoundingMode.HALF_UP).toPlainString() + " %";
    }

    /** Una diferencia entre dos fracciones en puntos y con su signo, «+6.2», «-8»; una raya si no hay. */
    public static String points(BigDecimal ratio, int decimals) {
        if (ratio == null) {
            return NONE;
        }
        BigDecimal points = ratio.movePointRight(2).setScale(decimals, RoundingMode.HALF_UP);
        return (points.signum() > 0 ? "+" : "") + Formats.quantity(points);
    }

    /** Un numero con un decimal como mucho, «24.8»; una raya si no hay. */
    public static String decimal(BigDecimal value) {
        return value == null ? NONE : Formats.quantity(value.setScale(1, RoundingMode.HALF_UP));
    }

    /** Un numero entero con sus miles separados, «6.980». */
    public static String grouped(BigDecimal value) {
        return grouped(value.setScale(0, RoundingMode.HALF_UP).longValueExact());
    }

    public static String grouped(long value) {
        return String.valueOf(value).replaceAll("\\B(?=(\\d{3})+$)", ".");
    }

    public static String count(long total, String singular, String plural) {
        return total + " " + (total == 1 ? singular : plural);
    }
}
