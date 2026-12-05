package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/** Sobre que se mide una actividad de obra. Tolera lo desconocido, como los demas enumerados que se leen de un servicio. */
public enum WorkScope {
    PROFILE("Perfil"),
    CANTILEVER("Mensula"),
    WIRE_RUN("Canton"),
    DISCONNECTOR("Seccionador"),
    SECTION_INSULATOR("Aislador de seccion"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    WorkScope(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static WorkScope of(String value) {
        return ClientEnums.parse(WorkScope.class, value, UNKNOWN);
    }

    public static List<WorkScope> selectable() {
        return ClientEnums.selectable(WorkScope.class, UNKNOWN);
    }
}
