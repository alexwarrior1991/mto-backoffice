package com.alejandro.mtobackoffice.client.dto.production;

import com.alejandro.mtobackoffice.client.dto.ClientEnums;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;

/** El estado de un parte diario de mto-production: solo un borrador se edita. Tolera lo desconocido, como los demas enumerados que se leen de un servicio. */
public enum ReportStatus {
    DRAFT("Borrador"),
    SUBMITTED("Enviado"),
    APPROVED("Aprobado"),
    UNKNOWN(ClientEnums.UNKNOWN_LABEL);

    private final String label;

    ReportStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ReportStatus of(String value) {
        return ClientEnums.parse(ReportStatus.class, value, UNKNOWN);
    }

    public static List<ReportStatus> selectable() {
        return ClientEnums.selectable(ReportStatus.class, UNKNOWN);
    }
}
