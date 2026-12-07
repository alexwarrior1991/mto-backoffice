package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;

/**
 * El avance de una fase de la obra tal como lo da mto-production: sus actividades con algo que hacer, ponderadas
 * por su peso, con lo previsto y su estado solo de las que tienen objetivo. Aqui no se suma nada.
 */
public record StageProgressDto(WorkStage stage, BigDecimal ratio, BigDecimal plannedRatio, ProgressStatus status, Integer activities) {
}
