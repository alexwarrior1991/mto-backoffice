package com.alejandro.mtobackoffice.client.dto.production;

import java.util.Objects;
import java.util.UUID;

/**
 * Un vehiculo de la flota que mto-production guarda de mto-resources ({@code GET /vehicles}). El mismo si
 * es el mismo id, para que un desplegable reconozca como elegido el que ya lleva el parte. La movilidad y
 * el estado operativo son las cadenas de mto-resources: aqui solo se leen.
 */
public record FleetVehicleDto(UUID id, String code, String name, String typeCode, String typeName, String mobility, Boolean active,
                              Boolean available, String operationalStatus) {

    /** El de un parte, para ofrecerlo aunque ya no este en la flota activa. */
    public static FleetVehicleDto of(ReportVehicleDto vehicle) {
        return new FleetVehicleDto(vehicle.vehicleId(), vehicle.code(), vehicle.name(), null, null, null, null, null, null);
    }

    public String label() {
        return label(code, name);
    }

    static String label(String code, String name) {
        return name == null || name.isBlank() ? "#" + (code == null ? "" : code) : code + " · " + name.trim();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof FleetVehicleDto that && id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
