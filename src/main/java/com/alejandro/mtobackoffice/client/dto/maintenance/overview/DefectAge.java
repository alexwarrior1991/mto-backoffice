package com.alejandro.mtobackoffice.client.dto.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

/** El tiempo que lleva abierto un defecto. */
public enum DefectAge {
    UNDER_ONE_WEEK("Menos de 7 dias"),
    UNDER_ONE_MONTH("De 7 a 30 dias"),
    UNDER_THREE_MONTHS("De 1 a 3 meses"),
    OVER_THREE_MONTHS("Mas de 3 meses"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    DefectAge(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static DefectAge of(String value) {
        return ClientEnums.parse(DefectAge.class, value, UNKNOWN);
    }
}
