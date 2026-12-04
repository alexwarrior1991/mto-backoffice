package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Un parte diario entero: de un equipo de construccion, una fecha y un turno, con quien trabajo y lo que se
 * hizo. Solo un borrador se edita; uno rechazado vuelve a borrador con su motivo.
 */
public record DailyReportDto(UUID id, String code, LocalDate reportDate, WorkShift shift, ReportStatus status, UUID teamId, String teamCode,
                             String teamName, Long executionPackageId, String notes, String incidents, List<ReportPersonDto> people,
                             BigDecimal personHours, List<ProgressEntryDto> entries, Instant submittedAt, String submittedBy,
                             Instant approvedAt, String approvedBy, Instant rejectedAt, String rejectedBy, String rejectionReason,
                             Long version) {

    public DailyReportDto {
        people = people == null ? List.of() : List.copyOf(people);
        entries = entries == null ? List.of() : List.copyOf(entries);
    }

    public boolean isDraft() {
        return status == ReportStatus.DRAFT;
    }

    public boolean isSubmitted() {
        return status == ReportStatus.SUBMITTED;
    }

    public String teamLabel() {
        return teamName == null || teamName.isBlank() ? String.valueOf(teamCode) : teamCode + " · " + teamName;
    }
}
