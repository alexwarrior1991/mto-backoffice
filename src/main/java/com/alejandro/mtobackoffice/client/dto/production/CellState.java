package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/** Como esta una actividad sobre un elemento en la tira de una via. Tolera lo desconocido, como los demas enumerados que se leen de un servicio. */
public enum CellState {
    DONE("Hecho"),
    DRAFT("En borrador"),
    PENDING("Pendiente"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    CellState(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static CellState of(String value) {
        return ClientEnums.parse(CellState.class, value, UNKNOWN);
    }

    public static List<CellState> selectable() {
        return ClientEnums.selectable(CellState.class, UNKNOWN);
    }
}
