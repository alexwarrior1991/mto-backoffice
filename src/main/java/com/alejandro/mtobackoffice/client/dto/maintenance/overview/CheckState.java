package com.alejandro.mtobackoffice.client.dto.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/** Como va la revision de un activo en un periodo. */
public enum CheckState {
    CHECKED("Revisado"),
    IN_PROGRESS("En curso"),
    PENDING("Pendiente"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    CheckState(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static CheckState of(String value) {
        return ClientEnums.parse(CheckState.class, value, UNKNOWN);
    }

    public static List<CheckState> selectable() {
        return ClientEnums.selectable(CheckState.class, UNKNOWN);
    }
}
