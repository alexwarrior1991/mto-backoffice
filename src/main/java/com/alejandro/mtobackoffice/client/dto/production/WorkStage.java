package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/**
 * La fase de la obra a la que pertenece una actividad: lo que el mapa de produccion pinta de un poste (su
 * cimentacion, el poste y sus mensulas), de un canton (el tendido) y de un equipo. Tolera lo desconocido, como
 * los demas enumerados que se leen de un servicio.
 */
public enum WorkStage {
    FOUNDATION("Cimentacion"),
    POLE("Poste"),
    CANTILEVER("Mensulas"),
    WIRING("Tendido"),
    EQUIPMENT("Equipos"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    WorkStage(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static WorkStage of(String value) {
        return ClientEnums.parse(WorkStage.class, value, UNKNOWN);
    }

    public static List<WorkStage> selectable() {
        return ClientEnums.selectable(WorkStage.class, UNKNOWN);
    }
}
