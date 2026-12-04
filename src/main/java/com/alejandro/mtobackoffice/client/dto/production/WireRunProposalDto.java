package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;

/**
 * Un canton que saldria de los anclajes de la catenaria de una via; el servicio lo calcula con el diseno del OCS y
 * no guarda nada. {@code warning}, lo que el diseno no admite tal cual (mas de 1.400 m): se propone igual.
 */
public record WireRunProposalDto(String code, Long trackId, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, String startProfile,
                                 String endProfile, Boolean exists, String warning) {

    public boolean alreadyExists() {
        return Boolean.TRUE.equals(exists);
    }

    public WireRunRequest toRequest() {
        return new WireRunRequest(code, trackId, startKp, endKp, lengthM, null);
    }
}
