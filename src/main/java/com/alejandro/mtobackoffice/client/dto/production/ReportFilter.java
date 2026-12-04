package com.alejandro.mtobackoffice.client.dto.production;

import java.time.LocalDate;
import java.util.UUID;

/** Los filtros de la lista de partes; lo que va a {@code null} no viaja. Las fechas, los dos extremos incluidos. */
public record ReportFilter(String search, UUID teamId, Long executionPackageId, ReportStatus status, WorkShift shift, LocalDate from,
                           LocalDate to) {

    public static final ReportFilter NONE = new ReportFilter(null, null, null, null, null, null, null);

    public ReportFilter {
        search = search == null || search.isBlank() ? null : search.trim();
    }
}
