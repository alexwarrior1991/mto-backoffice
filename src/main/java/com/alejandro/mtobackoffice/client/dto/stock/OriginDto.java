package com.alejandro.mtobackoffice.client.dto.stock;

import java.util.UUID;

/**
 * El origen de una reserva o de un movimiento: {@code {type, id, code}}, la orden de mantenimiento
 * (MO-000001) o el parte de produccion (PR-000001) del que viene. Un mto-stock anterior no manda la clave,
 * y lo de antes no lo tiene: entonces no hay origen. El {@code id} se guarda como llega: el de un tipo que
 * esta aplicacion no conoce puede no ser un UUID, y no debe romper la pagina.
 */
public record OriginDto(OriginType type, String id, String code) {

    /** El id como UUID, que es lo que llevan la ficha de una orden y la de un parte; {@code null} si no lo es. */
    public UUID uuid() {
        if (id == null) {
            return null;
        }
        try {
            return UUID.fromString(id.trim());
        } catch (IllegalArgumentException notAnId) {
            return null;
        }
    }

    /** El codigo que se ensena; en blanco es no tener origen que ensenar. */
    public String label() {
        return code == null ? "" : code.trim();
    }
}
