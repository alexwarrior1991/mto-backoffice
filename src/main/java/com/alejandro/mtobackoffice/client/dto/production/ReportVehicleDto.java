package com.alejandro.mtobackoffice.client.dto.production;

import java.util.UUID;

/** Un vehiculo de un parte diario, tal como lo guarda mto-production de mto-resources; el nombre puede no venir. */
public record ReportVehicleDto(UUID vehicleId, String code, String name) {

    /** {@code V-01 · Dresina}, o {@code #V-01} si no se sabe su nombre. */
    public String label() {
        return FleetVehicleDto.label(code, name);
    }
}
