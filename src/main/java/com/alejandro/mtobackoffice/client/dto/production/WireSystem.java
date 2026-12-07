package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/**
 * Lo que se tiende en un tramo: de ello depende que actividades de tendido le aplican. El feeder y el retorno que
 * no siguen los cantones (en un metro) son tramos de su sistema. Tolera lo desconocido, como los demas enumerados
 * que se leen de un servicio.
 */
public enum WireSystem {
    FLEXIBLE("Catenaria flexible"),
    TRAMWAY("Catenaria tranviaria"),
    RIGID("Catenaria rigida"),
    FEEDER("Feeder"),
    RETURN("Retorno"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    WireSystem(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static WireSystem of(String value) {
        return ClientEnums.parse(WireSystem.class, value, UNKNOWN);
    }

    public static List<WireSystem> selectable() {
        return ClientEnums.selectable(WireSystem.class, UNKNOWN);
    }

    /** El de un tramo que no lo dice (un servicio anterior): catenaria flexible, que es lo que eran todos. */
    public static WireSystem orDefault(WireSystem system) {
        return system == null ? FLEXIBLE : system;
    }
}
