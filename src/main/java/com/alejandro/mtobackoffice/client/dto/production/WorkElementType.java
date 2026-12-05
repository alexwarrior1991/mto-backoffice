package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/** Que es un elemento que hay que construir (llega de mto-configuration). Tolera lo desconocido, como los demas enumerados que se leen de un servicio. */
public enum WorkElementType {
    PROFILE("Perfil"),
    CANTILEVER("Mensula"),
    DISCONNECTOR("Seccionador"),
    SECTION_INSULATOR("Aislador de seccion"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    WorkElementType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static WorkElementType of(String value) {
        return ClientEnums.parse(WorkElementType.class, value, UNKNOWN);
    }

    public static List<WorkElementType> selectable() {
        return ClientEnums.selectable(WorkElementType.class, UNKNOWN);
    }
}
