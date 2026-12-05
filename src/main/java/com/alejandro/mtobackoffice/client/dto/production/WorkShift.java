package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/** El turno de un parte diario. Tolera lo desconocido, como los demas enumerados que se leen de un servicio. */
public enum WorkShift {
    DAY("Dia"),
    NIGHT("Noche"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    WorkShift(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static WorkShift of(String value) {
        return ClientEnums.parse(WorkShift.class, value, UNKNOWN);
    }

    public static List<WorkShift> selectable() {
        return ClientEnums.selectable(WorkShift.class, UNKNOWN);
    }
}
