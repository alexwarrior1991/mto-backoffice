package com.alejandro.mtobackoffice.client.dto.maintenance;

import java.util.UUID;

/** Un vehiculo de un equipo tal como lo cuentan mto-maintenance y mto-production: su id, su codigo y si es el principal. */
public record TeamVehicleRefDto(UUID id, String code, Boolean main) {

    public boolean isMain() {
        return Boolean.TRUE.equals(main);
    }

    /** Su codigo, o {@code #id} recortado si aun no ha llegado con el. */
    public String label() {
        if (code != null && !code.isBlank()) {
            return code;
        }
        return id == null ? "" : "#" + id.toString().substring(0, 8);
    }
}
