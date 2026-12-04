package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Un parte en la lista: sin sus lineas, con cuantas tiene, cuanta gente trabajo y cuantas horas. */
public record DailyReportSummaryDto(UUID id, String code, LocalDate reportDate, WorkShift shift, ReportStatus status, UUID teamId,
                                    String teamCode, String teamName, Long executionPackageId, Long entries, Long people,
                                    BigDecimal personHours, Long version) {

    public String teamLabel() {
        return teamName == null || teamName.isBlank() ? String.valueOf(teamCode) : teamCode + " · " + teamName;
    }
}
