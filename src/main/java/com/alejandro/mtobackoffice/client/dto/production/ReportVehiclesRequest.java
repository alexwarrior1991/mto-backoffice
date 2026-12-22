package com.alejandro.mtobackoffice.client.dto.production;

import java.util.List;
import java.util.UUID;

/** Los vehiculos de un parte, la lista entera de ids: la que llega sustituye a la anterior, y puede ir vacia (20 como mucho). */
public record ReportVehiclesRequest(List<UUID> vehicleIds) {

    /** Los que caben en un parte, como mucho. */
    public static final int MAX = 20;

    public ReportVehiclesRequest {
        // Sin repetir (uno repetido es un 400) y nunca null: vacia es «ninguno».
        vehicleIds = vehicleIds == null ? List.of() : vehicleIds.stream().distinct().toList();
    }
}
