package com.alejandro.mtobackoffice.client.dto.resources;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Una unidad del organigrama de mto-resources. Un equipo trae ademas sus linemen, si esta completo y
 * su supervisor y su jefe de supervisores (los jefes de las unidades de arriba mas cercanas), y sus
 * vehiculos ({@code vehicles}, con el principal marcado; {@code defaultVehicle} sigue siendo el principal).
 * {@code version} vuelve como se leyo en la modificacion: si otra persona guardo antes, 409
 * {@code CON-001}.
 */
public record OrganizationUnitDto(UUID id, String code, String name, OrganizationUnitKind kind, WorkDiscipline discipline,
                                  UnitSummaryDto parent, PersonSummaryDto head, Set<Long> executionPackageIds,
                                  VehicleSummaryDto defaultVehicle, List<TeamMemberDto> members, Integer linemen, Boolean complete,
                                  PersonSummaryDto supervisor, PersonSummaryDto chiefSupervisor, Boolean active, Long version,
                                  List<TeamVehicleDto> vehicles) {

    public OrganizationUnitDto {
        executionPackageIds = executionPackageIds == null ? Set.of() : Set.copyOf(executionPackageIds);
        members = members == null ? List.of() : List.copyOf(members);
        // null se queda null: es un servicio anterior (o una unidad que no es un equipo), que no dice los vehiculos.
        vehicles = vehicles == null ? null : List.copyOf(vehicles);
    }

    /** Sin {@code vehicles}, como la manda un servicio anterior. */
    public OrganizationUnitDto(UUID id, String code, String name, OrganizationUnitKind kind, WorkDiscipline discipline,
                               UnitSummaryDto parent, PersonSummaryDto head, Set<Long> executionPackageIds,
                               VehicleSummaryDto defaultVehicle, List<TeamMemberDto> members, Integer linemen, Boolean complete,
                               PersonSummaryDto supervisor, PersonSummaryDto chiefSupervisor, Boolean active, Long version) {
        this(id, code, name, kind, discipline, parent, head, executionPackageIds, defaultVehicle, members, linemen, complete, supervisor,
                chiefSupervisor, active, version, null);
    }

    /** Si el servicio dice los vehiculos del equipo; uno anterior solo dice el de por defecto. */
    public boolean saysVehicles() {
        return vehicles != null;
    }

    /**
     * Los vehiculos del equipo, por codigo como los da el servicio. De un servicio anterior, que no los dice,
     * el de por defecto como lista de uno, que es el principal.
     */
    public List<TeamVehicleDto> teamVehicles() {
        if (vehicles != null) {
            return vehicles;
        }
        return defaultVehicle == null ? List.of() : List.of(new TeamVehicleDto(defaultVehicle.id(), defaultVehicle.code(), defaultVehicle.name(), true));
    }

    /** El principal: el que dice {@code main}, o el de por defecto, que es el mismo. */
    public TeamVehicleDto mainVehicle() {
        return teamVehicles().stream().filter(TeamVehicleDto::isMain).findFirst()
                .orElse(defaultVehicle == null ? null : new TeamVehicleDto(defaultVehicle.id(), defaultVehicle.code(), defaultVehicle.name(), true));
    }

    public String label() {
        return name == null || name.isBlank() || name.equals(code) ? code : code + " · " + name;
    }

    public boolean isTeam() {
        return kind == OrganizationUnitKind.TEAM;
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }

    /** Los linemen de ahora, sin los que ya salieron. */
    public List<TeamMemberDto> currentMembers() {
        return members.stream().filter(TeamMemberDto::isCurrent).toList();
    }

    public UnitSummaryDto summary() {
        return new UnitSummaryDto(id, code, name, kind);
    }
}
