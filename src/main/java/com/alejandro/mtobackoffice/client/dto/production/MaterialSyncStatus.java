package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/** Como fue la salida de almacen de una linea de material de un parte. Tolera lo desconocido, que no abre nada. */
public enum MaterialSyncStatus {
    PENDING("Pendiente"),
    SYNCED("En el almacen"),
    FAILED("Sin respuesta"),
    REJECTED("Rechazada"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    MaterialSyncStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Aun no ha salido del almacen, y se sabe: lo unico que se puede volver a pedir. */
    public boolean isOutstanding() {
        return this == PENDING || this == FAILED || this == REJECTED;
    }

    /**
     * Seguro que no salio: la que aun no se pidio y la que el almacen rechazo. Es lo unico que se quita de un
     * borrador; la que se quedo sin respuesta pudo salir, y el servicio no deja quitarla (409).
     */
    public boolean isRemovable() {
        return this == PENDING || this == REJECTED;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static MaterialSyncStatus of(String value) {
        return ClientEnums.parse(MaterialSyncStatus.class, value, UNKNOWN);
    }

    public static List<MaterialSyncStatus> selectable() {
        return ClientEnums.selectable(MaterialSyncStatus.class, UNKNOWN);
    }
}
