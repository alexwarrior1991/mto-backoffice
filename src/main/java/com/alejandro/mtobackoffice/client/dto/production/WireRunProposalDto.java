package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;

/**
 * Un canton que saldria de los anclajes de la catenaria de una via; el servicio lo calcula con el diseno del OCS y
 * no guarda nada. {@code warning}, lo que el diseno no admite tal cual (mas de 1.400 m): se propone igual.
 * {@code system}, el del tramo: el de rigida lo saca el servicio de sus soportes; sin el (un servicio anterior),
 * catenaria flexible.
 */
public record WireRunProposalDto(String code, Long trackId, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, String startProfile,
                                 String endProfile, Boolean exists, String warning, WireSystem system) {

    /** Uno de un servicio que no dice su sistema. */
    public WireRunProposalDto(String code, Long trackId, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, String startProfile,
                              String endProfile, Boolean exists, String warning) {
        this(code, trackId, startKp, endKp, lengthM, startProfile, endProfile, exists, warning, null);
    }

    public WireSystem systemOrDefault() {
        return WireSystem.orDefault(system);
    }

    public boolean alreadyExists() {
        return Boolean.TRUE.equals(exists);
    }

    public WireRunRequest toRequest() {
        // El de siempre lo pone el servicio; el de una propuesta de rigida o de tranviaria viaja.
        return new WireRunRequest(code, trackId, startKp, endKp, lengthM, null, system == null || system == WireSystem.FLEXIBLE ? null : system);
    }
}
