package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/** Como va una actividad frente a lo previsto. Tolera lo desconocido, como los demas enumerados que se leen de un servicio. */
public enum ProgressStatus {
    AHEAD("Adelantada"),
    ON_TRACK("En plazo"),
    BEHIND("Atrasada"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    ProgressStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ProgressStatus of(String value) {
        return ClientEnums.parse(ProgressStatus.class, value, UNKNOWN);
    }

    public static List<ProgressStatus> selectable() {
        return ClientEnums.selectable(ProgressStatus.class, UNKNOWN);
    }
}
