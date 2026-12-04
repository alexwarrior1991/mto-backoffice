package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;

/** Lo unico que cambia de una actividad, para un {@code MergePatch}. */
public record ActivityUpdateRequest(String name, Integer sortOrder, BigDecimal weight, Boolean active) {
}
