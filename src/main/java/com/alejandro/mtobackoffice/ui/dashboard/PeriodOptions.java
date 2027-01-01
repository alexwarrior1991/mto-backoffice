package com.alejandro.mtobackoffice.ui.dashboard;

import com.alejandro.mtobackoffice.ui.dashboard.DashboardPeriod.Kind;

import java.util.Arrays;
import java.util.List;

/** Los periodos que ofrece un panel; el primero es el que se mira sin decir ninguno, y el unico que no viaja en la URL. */
public enum PeriodOptions {

    /** Los de mantenimiento, que se cuenta por anos. */
    YEARLY(Kind.THIS_YEAR, Kind.THIS_MONTH, Kind.LAST_3_MONTHS, Kind.LAST_12_MONTHS, Kind.LAST_YEAR, Kind.CUSTOM),
    /** Los de una obra, que se mira entera si no se dice otra cosa. */
    WORKS(Kind.WHOLE, Kind.THIS_YEAR, Kind.THIS_MONTH, Kind.LAST_3_MONTHS, Kind.LAST_12_MONTHS, Kind.LAST_YEAR, Kind.CUSTOM);

    private final List<Kind> kinds;

    PeriodOptions(Kind... kinds) {
        this.kinds = List.copyOf(Arrays.asList(kinds));
    }

    public List<Kind> kinds() {
        return kinds;
    }

    public DashboardPeriod initial() {
        return DashboardPeriod.of(kinds.getFirst());
    }
}
