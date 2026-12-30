package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;
import com.alejandro.mtobackoffice.client.dto.master.KpFormat;
import com.alejandro.mtobackoffice.ui.support.Formats;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/** Como se nombra y se cuenta lo del panel y el mapa: con su nombre ({@link OverviewNames} completa los que falten), o su id si no se sabe. */
final class OverviewTexts {

    private static final String NONE = "—";
    private static final List<String> MONTHS = List.of("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic");

    private OverviewTexts() {
    }

    static String packageName(Long id, String name) {
        if (name != null) {
            return name;
        }
        return id == null ? "Sin paquete" : "Paquete #" + id;
    }

    static String trackName(Long id, String name) {
        if (name != null) {
            return name;
        }
        return id == null ? "Sin via" : "Via #" + id;
    }

    /** «EP6 · TRACK 1». */
    static String trackOfPackage(Long packageId, String packageName, Long trackId, String trackName) {
        return packageName(packageId, packageName) + " · " + trackName(trackId, trackName);
    }

    static String trackOfPackage(Track track) {
        return trackOfPackage(track.executionPackageId(), track.executionPackageName(), track.trackId(), track.trackName());
    }

    static String period(LocalDate from, LocalDate to) {
        return "del " + Formats.date(from) + " al " + Formats.date(to);
    }

    /** «mar», y con su ano si el periodo pasa de uno. */
    static String month(YearMonth month, boolean withYear) {
        String name = MONTHS.get(month.getMonthValue() - 1);
        return withYear ? "%s %02d".formatted(name, month.getYear() % 100) : name;
    }

    /** Una fraccion como porcentaje sin decimales, «48 %»; una raya si no hay de que. */
    static String percent(BigDecimal ratio) {
        return ratio == null ? NONE : ratio.movePointRight(2).setScale(0, RoundingMode.HALF_UP).toPlainString() + " %";
    }

    /** Un numero con un decimal como mucho, «24.8»; una raya si no hay. */
    static String decimal(BigDecimal value) {
        return value == null ? NONE : Formats.quantity(value.setScale(1, RoundingMode.HALF_UP));
    }

    /** Los dias que se tardo, «24.8 dias»; una raya si no se resolvio ninguno. */
    static String days(BigDecimal days) {
        return days == null ? NONE : decimal(days) + " " + daysUnit(days);
    }

    static String daysUnit(BigDecimal days) {
        return days.compareTo(BigDecimal.ONE) == 0 ? "dia" : "dias";
    }

    static String days(long days) {
        return count(days, "dia", "dias");
    }

    static String count(long total, String singular, String plural) {
        return total + " " + (total == 1 ? singular : plural);
    }

    static String kp(BigDecimal kp) {
        return kp == null ? "" : KpFormat.format(kp.toPlainString());
    }
}
