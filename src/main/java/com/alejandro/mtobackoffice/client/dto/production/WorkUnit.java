package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/** La unidad en la que se mide una actividad. Tolera lo desconocido, como los demas enumerados que se leen de un servicio. */
public enum WorkUnit {
    UNIT("ud"),
    METRE("m"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    WorkUnit(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static WorkUnit of(String value) {
        return ClientEnums.parse(WorkUnit.class, value, UNKNOWN);
    }

    public static List<WorkUnit> selectable() {
        return ClientEnums.selectable(WorkUnit.class, UNKNOWN);
    }
}
