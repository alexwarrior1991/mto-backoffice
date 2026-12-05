package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/** Como trabajo una persona en un parte. Tolera lo desconocido, como los demas enumerados que se leen de un servicio. */
public enum ReportPersonRole {
    LEADER("Jefe de equipo"),
    LINEMAN("Lineman"),
    REINFORCEMENT("Refuerzo"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    ReportPersonRole(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ReportPersonRole of(String value) {
        return ClientEnums.parse(ReportPersonRole.class, value, UNKNOWN);
    }

    public static List<ReportPersonRole> selectable() {
        return ClientEnums.selectable(ReportPersonRole.class, UNKNOWN);
    }
}
