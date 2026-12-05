package com.alejandro.mtobackoffice.client.dto.production;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.util.UUID;

/** El material gastado en un parte: los ids de mto-stock y cuanto. Lo vacio no viaja. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MaterialUsageRequest(UUID materialId, UUID warehouseId, BigDecimal quantity, String notes) {
}
