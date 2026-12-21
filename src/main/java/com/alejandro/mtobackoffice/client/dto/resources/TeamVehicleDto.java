package com.alejandro.mtobackoffice.client.dto.resources;

import java.util.UUID;

/**
 * Un vehiculo de un equipo, dentro de la respuesta de su unidad: {@code main} es el principal, el que
 * mto-resources sigue dando como {@code defaultVehicle}.
 */
public record TeamVehicleDto(UUID id, String code, String name, Boolean main) {

    public boolean isMain() {
        return Boolean.TRUE.equals(main);
    }

    public String label() {
        return name == null || name.isBlank() || name.equals(code) ? code : code + " · " + name;
    }

    /** Para un desplegable de vehiculos, que reconoce el leido por su id. */
    public VehicleSummaryDto summary() {
        return new VehicleSummaryDto(id, code, name, null, null);
    }
}
