package com.alejandro.mtobackoffice.client.dto.resources;

import java.time.Instant;
import java.util.List;

/**
 * El informe de mto-resources que compara el perfil de puesto de Keycloak con la categoria de cada
 * persona. Lo calcula el servicio al pedirlo, leyendo Keycloak (503 {@code KCK-503} si no puede); aqui
 * no se cuenta nada. {@code withoutActiveUser} son las personas activas cuyo usuario no existe en el realm o
 * esta desactivado; se queda a {@code null} si el servicio no lo dice (uno anterior): esa seccion no se ensena.
 */
public record PositionDiscrepancyReportDto(Instant generatedAt, Integer peopleChecked, Integer usersWithPosition,
                                           List<PositionDiscrepancyDto> wrongProfile, List<PositionDiscrepancyDto> severalProfiles,
                                           List<PositionDiscrepancyDto> withoutProfile, List<PositionDiscrepancyDto> withoutRecord,
                                           List<UserDiscrepancyDto> withoutActiveUser) {

    /** Sin {@code withoutActiveUser}, como lo manda un servicio anterior. */
    public PositionDiscrepancyReportDto(Instant generatedAt, Integer peopleChecked, Integer usersWithPosition,
                                        List<PositionDiscrepancyDto> wrongProfile, List<PositionDiscrepancyDto> severalProfiles,
                                        List<PositionDiscrepancyDto> withoutProfile, List<PositionDiscrepancyDto> withoutRecord) {
        this(generatedAt, peopleChecked, usersWithPosition, wrongProfile, severalProfiles, withoutProfile, withoutRecord, null);
    }

    public PositionDiscrepancyReportDto {
        wrongProfile = wrongProfile == null ? List.of() : wrongProfile;
        severalProfiles = severalProfiles == null ? List.of() : severalProfiles;
        withoutProfile = withoutProfile == null ? List.of() : withoutProfile;
        withoutRecord = withoutRecord == null ? List.of() : withoutRecord;
    }
}
