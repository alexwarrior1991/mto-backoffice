package com.alejandro.mtobackoffice.client.dto.maintenance;

import com.alejandro.mtobackoffice.client.dto.AuditDto;
import com.alejandro.mtobackoffice.client.dto.resources.PersonSummaryDto;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Un equipo de mantenimiento, con los paquetes de ejecucion (ids de mto-configuration) en los que
 * trabaja. Uno sincronizado desde mto-resources ({@code synchronizedFromResources}) trae su unidad alli
 * ({@code sourceEntityId}), su jefe, su supervisor, sus linemen, sus vehiculos ({@code vehicles}, uno el principal, que es
 * tambien {@code defaultVehicleId}). Ningun equipo se edita aqui: {@code POST} y {@code PUT} son 409 {@code TEA-001}. Las personas son las de mto-resources, con su forma.
 */
public record TeamDto(UUID id, String code, String name, String baseName, String vehicle, Boolean active, Set<Long> executionPackageIds,
                      Boolean synchronizedFromResources, UUID sourceEntityId, PersonSummaryDto leader, PersonSummaryDto supervisor,
                      List<PersonSummaryDto> members, UUID defaultVehicleId, AuditDto audit, List<TeamVehicleRefDto> vehicles) {

    public TeamDto {
        // Sin la clave (un servicio anterior) se queda a null: el equipo solo dice su vehiculo por defecto.
        vehicles = vehicles == null ? null : List.copyOf(vehicles);
        executionPackageIds = executionPackageIds == null ? Set.of() : Set.copyOf(executionPackageIds);
        members = members == null ? List.of() : List.copyOf(members);
    }

    /** Como lo manda un servicio anterior: sin {@code vehicles}. */
    public TeamDto(UUID id, String code, String name, String baseName, String vehicle, Boolean active, Set<Long> executionPackageIds,
                   Boolean synchronizedFromResources, UUID sourceEntityId, PersonSummaryDto leader, PersonSummaryDto supervisor,
                   List<PersonSummaryDto> members, UUID defaultVehicleId, AuditDto audit) {
        this(id, code, name, baseName, vehicle, active, executionPackageIds, synchronizedFromResources, sourceEntityId, leader, supervisor,
                members, defaultVehicleId, audit, null);
    }

    /** Un equipo local, de antes de mto-resources. */
    public TeamDto(UUID id, String code, String name, String baseName, String vehicle, Boolean active, Set<Long> executionPackageIds,
                   AuditDto audit) {
        this(id, code, name, baseName, vehicle, active, executionPackageIds, false, null, null, null, List.of(), null, audit, null);
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }

    /** Es de mto-resources: aqui solo se lee. No es {@code isX()}: no es una propiedad que viaje. */
    public boolean fromResources() {
        return Boolean.TRUE.equals(synchronizedFromResources);
    }

    /** Se puede dar a una orden o a un turno nuevos: activo y de mto-resources (lo demas es 409 {@code TEA-001}). */
    public boolean assignable() {
        return isActive() && fromResources();
    }

    /**
     * Sus vehiculos, el principal primero y los demas por codigo. Sin {@code vehicles} (un servicio
     * anterior), el de por defecto, si lo tiene, como unico y principal, sin codigo.
     */
    public List<TeamVehicleRefDto> teamVehicles() {
        if (vehicles == null) {
            return defaultVehicleId == null ? List.of() : List.of(new TeamVehicleRefDto(defaultVehicleId, null, true));
        }
        return vehicles.stream()
                .sorted(java.util.Comparator.comparing((TeamVehicleRefDto vehicle) -> !vehicle.isMain())
                        .thenComparing(TeamVehicleRefDto::label))
                .toList();
    }

    /** Lo que llevan una orden o un turno. */
    public TeamSummaryDto summary() {
        return new TeamSummaryDto(id, code, name, baseName);
    }

    public String label() {
        return name == null || name.isBlank() ? code : code + " - " + name;
    }
}
