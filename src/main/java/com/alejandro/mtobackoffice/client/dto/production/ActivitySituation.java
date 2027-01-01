package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Como esta una actividad en el panel de la obra, dicho de varias, que es como se cuentan. Tolera lo desconocido, como los demas
 * enumerados que se leen de un servicio.
 */
public enum ActivitySituation {
    FINISHED("Terminadas"),
    AHEAD("Adelantadas"),
    ON_TRACK("En plazo"),
    BEHIND("Atrasadas"),
    NOT_DUE("Aun no tocan"),
    UNPLANNED("Sin previsto"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    ActivitySituation(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ActivitySituation of(String value) {
        return ClientEnums.parse(ActivitySituation.class, value, UNKNOWN);
    }
}
