package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;

/** El avance de una via en la lista del panel. */
public record TrackProgressSummaryDto(Long trackId, Long executionPackageId, BigDecimal ratio) {
}
