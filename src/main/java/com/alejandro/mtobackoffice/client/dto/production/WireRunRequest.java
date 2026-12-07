package com.alejandro.mtobackoffice.client.dto.production;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

/** El alta de un canton; sin longitud, el servicio pone la distancia entre sus dos kp. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record WireRunRequest(String code, Long trackId, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, String notes,
                             WireSystem system) {

    public WireRunRequest(String code, Long trackId, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, String notes) {
        this(code, trackId, startKp, endKp, lengthM, notes, null);
    }
}
