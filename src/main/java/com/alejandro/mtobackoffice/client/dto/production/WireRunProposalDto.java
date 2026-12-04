package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;

/** Un canton que saldria de dos perfiles con anclaje consecutivos de una via. El servicio no guarda nada. */
public record WireRunProposalDto(String code, Long trackId, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, String startProfile,
                                 String endProfile, Boolean exists) {

    public boolean alreadyExists() {
        return Boolean.TRUE.equals(exists);
    }

    public WireRunRequest toRequest() {
        return new WireRunRequest(code, trackId, startKp, endKp, lengthM, null);
    }
}
