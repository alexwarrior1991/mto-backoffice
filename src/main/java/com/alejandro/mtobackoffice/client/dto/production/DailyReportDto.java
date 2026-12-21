package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Un parte diario entero: de un equipo de construccion, una fecha y un turno, con quien trabajo y lo que se
 * hizo, el material que se gasto y los vehiculos con los que se trabajo. Solo un borrador se edita; uno rechazado vuelve a borrador con su motivo.
 */
public record DailyReportDto(UUID id, String code, LocalDate reportDate, WorkShift shift, ReportStatus status, UUID teamId, String teamCode,
                             String teamName, Long executionPackageId, String notes, String incidents, List<ReportPersonDto> people,
                             BigDecimal personHours, List<ProgressEntryDto> entries, List<MaterialUsageDto> materials,
                             Instant submittedAt, String submittedBy,
                             Instant approvedAt, String approvedBy, Instant rejectedAt, String rejectedBy, String rejectionReason,
                             Long version, List<ReportVehicleDto> vehicles) {

    public DailyReportDto {
        // Un servicio anterior no manda la clave: un parte sin vehiculos.
        vehicles = vehicles == null ? List.of() : List.copyOf(vehicles);
        people = people == null ? List.of() : List.copyOf(people);
        entries = entries == null ? List.of() : List.copyOf(entries);
        // Un servicio anterior no manda la clave: un parte sin material.
        materials = materials == null ? List.of() : List.copyOf(materials);
    }

    /** Como lo manda un servicio anterior: sin {@code vehicles}. */
    public DailyReportDto(UUID id, String code, LocalDate reportDate, WorkShift shift, ReportStatus status, UUID teamId, String teamCode,
                          String teamName, Long executionPackageId, String notes, String incidents, List<ReportPersonDto> people,
                          BigDecimal personHours, List<ProgressEntryDto> entries, List<MaterialUsageDto> materials,
                          Instant submittedAt, String submittedBy,
                          Instant approvedAt, String approvedBy, Instant rejectedAt, String rejectedBy, String rejectionReason,
                          Long version) {
        this(id, code, reportDate, shift, status, teamId, teamCode, teamName, executionPackageId, notes, incidents, people, personHours,
                entries, materials, submittedAt, submittedBy, approvedAt, approvedBy, rejectedAt, rejectedBy, rejectionReason, version, null);
    }

    public boolean isDraft() {
        return status == ReportStatus.DRAFT;
    }

    /** Enviado o aprobado: su material ya se pide al almacen. Uno de un estado desconocido, no. */
    public boolean sendsMaterials() {
        return status == ReportStatus.SUBMITTED || status == ReportStatus.APPROVED;
    }

    public boolean isSubmitted() {
        return status == ReportStatus.SUBMITTED;
    }

    public String teamLabel() {
        return teamName == null || teamName.isBlank() ? String.valueOf(teamCode) : teamCode + " · " + teamName;
    }
}
