package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/**
 * Como esta algo en el mapa de produccion: hecho del todo, empezado (algo cuenta, o esta en un borrador) o sin
 * empezar. Tolera lo desconocido, que se pinta como «sin nada».
 */
public enum MapState {
    DONE("Hecho"),
    IN_PROGRESS("En curso"),
    PENDING("Pendiente"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    MapState(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static MapState of(String value) {
        return ClientEnums.parse(MapState.class, value, UNKNOWN);
    }

    public static List<MapState> selectable() {
        return ClientEnums.selectable(MapState.class, UNKNOWN);
    }
}
