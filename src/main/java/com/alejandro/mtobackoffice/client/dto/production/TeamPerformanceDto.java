package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.UUID;

/** Lo que hizo un equipo de una actividad entre dos fechas, por dia trabajado y por hora-persona. */
public record TeamPerformanceDto(UUID teamId, String teamCode, String teamName, String activityCode, String activityName, WorkUnit unit,
                                 BigDecimal quantity, Long days, BigDecimal perDay, BigDecimal personHours, BigDecimal perPersonHour) {
}
