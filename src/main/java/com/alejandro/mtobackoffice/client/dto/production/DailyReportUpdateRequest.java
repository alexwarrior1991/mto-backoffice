package com.alejandro.mtobackoffice.client.dto.production;

import java.time.LocalDate;

/** Lo que se cambia de un borrador, para un {@code MergePatch}: su equipo y su paquete no cambian. */
public record DailyReportUpdateRequest(LocalDate reportDate, WorkShift shift, String notes, String incidents) {
}
