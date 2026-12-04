package com.alejandro.mtobackoffice.client.dto.production;

import java.util.List;
import java.util.UUID;

/**
 * Un equipo de construccion, tal como llego de mto-resources, con su mismo id. {@code crew} es quien trabaja:
 * el jefe y sus linemen, de lo que parte un parte diario.
 */
public record ProductionTeamDto(UUID id, String code, String name, Boolean active, List<Long> executionPackageIds, TeamPersonDto leader,
                                List<TeamPersonDto> crew) {

    public ProductionTeamDto {
        executionPackageIds = executionPackageIds == null ? List.of() : List.copyOf(executionPackageIds);
        crew = crew == null ? List.of() : List.copyOf(crew);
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
