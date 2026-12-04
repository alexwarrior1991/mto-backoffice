package com.alejandro.mtobackoffice.client.dto.production;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.util.UUID;

/** El alta de un parte; lo vacio no viaja. El servicio copia la dotacion del equipo. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DailyReportRequest(LocalDate reportDate, WorkShift shift, UUID teamId, Long executionPackageId, String notes, String incidents) {
}
