package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;
import com.alejandro.mtobackoffice.client.dto.master.KpFormat;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.alejandro.mtobackoffice.ui.dashboard.PlaceNames;

import java.math.BigDecimal;

/** Como se dice lo que solo es del mantenimiento; las cifras y los dias, {@link DashboardTexts}, y los nombres, {@link PlaceNames}. */
final class OverviewTexts {

    private OverviewTexts() {
    }

    static String trackOfPackage(Track track) {
        return PlaceNames.trackOfPackage(track.executionPackageId(), track.executionPackageName(), track.trackId(), track.trackName());
    }

    /** Los dias que se tardo, «24.8 dias»; una raya si no se resolvio ninguno. */
    static String days(BigDecimal days) {
        return days == null ? DashboardTexts.NONE : DashboardTexts.decimal(days) + " " + daysUnit(days);
    }

    static String daysUnit(BigDecimal days) {
        return days.compareTo(BigDecimal.ONE) == 0 ? "dia" : "dias";
    }

    static String days(long days) {
        return DashboardTexts.count(days, "dia", "dias");
    }

    static String kp(BigDecimal kp) {
        return kp == null ? "" : KpFormat.format(kp.toPlainString());
    }
}
