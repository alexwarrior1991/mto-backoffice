package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/** A que perfiles aplica una actividad de perfil. Tolera lo desconocido, como los demas enumerados que se leen de un servicio. */
public enum WorkApplicability {
    ALL("Todos"),
    WITH_FOUNDATION("Con cimentacion"),
    WITH_ANCHORAGE("Con macizo de anclaje"),
    WITH_PORTAL("Con portico"),
    WITH_TENSIONING("Donde se ancla la catenaria"),
    CONVENTIONAL("Apoyos con poste"),
    RIGID("Soportes de catenaria rigida"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    WorkApplicability(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static WorkApplicability of(String value) {
        return ClientEnums.parse(WorkApplicability.class, value, UNKNOWN);
    }

    public static List<WorkApplicability> selectable() {
        return ClientEnums.selectable(WorkApplicability.class, UNKNOWN);
    }
}
