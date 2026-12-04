package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * El avance de una actividad: lo hecho de lo aplicable, su fraccion, lo previsto a hoy (si tiene objetivo) y
 * como va. Todas las cifras son de mto-production: aqui no se suma nada.
 */
public record ActivityProgressDto(String activityCode, String activityName, Integer sortOrder, WorkScope scope, WorkUnit unit,
                                  BigDecimal weight, BigDecimal total, BigDecimal done, BigDecimal pending, BigDecimal ratio,
                                  LocalDate plannedStart, LocalDate plannedEnd, BigDecimal plannedRatio, ProgressStatus status) {
}
