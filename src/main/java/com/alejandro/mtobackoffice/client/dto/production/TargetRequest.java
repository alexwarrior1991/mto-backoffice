package com.alejandro.mtobackoffice.client.dto.production;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;

/** El objetivo de una actividad en un paquete; la version, solo al cambiar uno que ya existe. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TargetRequest(LocalDate plannedStart, LocalDate plannedEnd, Long version) {
}
