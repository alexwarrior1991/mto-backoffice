package com.alejandro.mtobackoffice.client.dto.stock;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * De que viene una reserva o un movimiento: una orden de mantenimiento o un parte de produccion. Uno que
 * mto-stock estrene se lee como {@code UNKNOWN}: su codigo se ensena, sin enlace.
 */
public enum OriginType {
    MAINTENANCE_ORDER("Orden de mantenimiento"),
    PRODUCTION_REPORT("Parte de produccion"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    OriginType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static OriginType of(String value) {
        return ClientEnums.parse(OriginType.class, value, UNKNOWN);
    }
}
