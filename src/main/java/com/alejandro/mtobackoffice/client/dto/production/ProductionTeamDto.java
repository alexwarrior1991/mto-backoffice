package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.maintenance.TeamVehicleRefDto;
import java.util.List;
import java.util.UUID;

/**
 * Un equipo de construccion, tal como llego de mto-resources, con su mismo id. {@code crew} es quien trabaja:
 * el jefe y sus linemen, de lo que parte un parte diario; {@code vehicles}, los suyos, uno el principal.
 */
public record ProductionTeamDto(UUID id, String code, String name, Boolean active, List<Long> executionPackageIds, TeamPersonDto leader,
                                List<TeamPersonDto> crew, List<TeamVehicleRefDto> vehicles) {

    public ProductionTeamDto {
        // Un servicio anterior no manda la clave: un equipo sin vehiculos conocidos.
        vehicles = vehicles == null ? List.of() : List.copyOf(vehicles);
        executionPackageIds = executionPackageIds == null ? List.of() : List.copyOf(executionPackageIds);
        crew = crew == null ? List.of() : List.copyOf(crew);
    }

    /** Como lo manda un servicio anterior: sin {@code vehicles}. */
    public ProductionTeamDto(UUID id, String code, String name, Boolean active, List<Long> executionPackageIds, TeamPersonDto leader,
                             List<TeamPersonDto> crew) {
        this(id, code, name, active, executionPackageIds, leader, crew, null);
    }

    public String label() {
        return name == null || name.isBlank() ? String.valueOf(code) : code + " · " + name;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ProductionTeamDto team && java.util.Objects.equals(id, team.id);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hashCode(id);
    }
}
